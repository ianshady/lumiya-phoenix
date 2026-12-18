package com.lumiyaviewer.lumiya.ui.search;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.FragmentActivity;
import com.lumiyaviewer.lumiya.dao.SearchGridResult;
import com.lumiyaviewer.lumiya.databinding.SearchFragmentBinding;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.react.SubscriptionData;
import com.lumiyaviewer.lumiya.react.UIThreadExecutor;
import com.lumiyaviewer.lumiya.slproto.modules.search.SLSearch;
import com.lumiyaviewer.lumiya.slproto.modules.search.SearchGridQuery;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.chat.ChatFragment;
import com.lumiyaviewer.lumiya.ui.chat.contacts.ChatFragmentActivityFactory;
import com.lumiyaviewer.lumiya.ui.common.ActivityUtils;
import com.lumiyaviewer.lumiya.ui.common.DetailsActivity;
import com.lumiyaviewer.lumiya.ui.common.FragmentWithTitle;
import com.lumiyaviewer.lumiya.ui.common.ReloadableFragment;
import com.lumiyaviewer.lumiya.ui.common.loadmon.LoadableMonitor;
import com.lumiyaviewer.lumiya.ui.chat.profiles.GroupProfileFragment;
import com.lumiyaviewer.lumiya.ui.chat.profiles.UserProfileFragment;
import com.lumiyaviewer.lumiya.ui.common.ChatterReloadableFragment;
import com.lumiyaviewer.lumiya.ui.common.LoadingLayout;
import com.lumiyaviewer.lumiya.ui.common.loadmon.Loadable;
import de.greenrobot.dao.query.LazyList;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.UUID;
import kotlin.jvm.internal.Intrinsics;

/**
 * Build 9.58 search overhaul (Firestorm legacy search
 * panel parity, Android-shaped): chip row
 * People/Places/Groups/Events with auto re-search on
 * switch, per-category retained query/results, clear,
 * result count, maturity opt-in (default widest,
 * never narrowed silently), people online-only,
 * pagination (load next 100), server-order results
 * with exact-name pin. Rows are copied out of the
 * greenDAO LazyList immediately because the next
 * search deletes other searches' rows.
 *
 * Build 9.59: search never populated on 9.58 -- the
 * copy was new ArrayList<>(lazyList), which throws on
 * the uncached LazyList search delivers, and the throw
 * permanently killed SubscriptionData delivery. Rows
 * are now materialized by index, and the multi-packet
 * reply stream (cumulative deliveries, ~33 rows per
 * packet) is accumulated until the page is full
 * (100 + sentinel) or goes quiet, instead of accepting
 * the first packet and dropping the rest.
 */
public class SearchGridFragment extends FragmentWithTitle
        implements LoadableMonitor.OnLoadableDataChangedListener,
        SearchGridAdapter.OnSearchResultClickListener {

    private static final String PREFS = "search958";
    private static final String PREF_MATURITY = "maturity";
    private static final String PREF_ONLINE = "onlineOnly";
    private static final String STATE_TYPE = "searchType";
    private static final String STATE_TEXT = "searchText";
    private static final String STATE_SEARCHED = "searched";

    private SearchGridAdapter adapter;
    private SearchFragmentBinding binding;
    private final EnumMap<SearchGridQuery.SearchType,
            SearchCategoryState> categoryStates =
            new EnumMap<>(SearchGridQuery.SearchType.class);
    private SearchGridQuery.SearchType currentType =
            SearchGridQuery.SearchType.People;
    private int maturity = SearchGridQuery.MATURITY_ADULT;
    private boolean onlineOnly;
    private UUID inFlightQueryId;
    private SearchGridQuery.SearchType inFlightType;
    private boolean inFlightAppend;
    private int inFlightStart;
    // Last finalized query, kept so a packet arriving
    // after the quiet finalize still lands in its
    // category instead of being dropped. Cleared when a
    // new search starts or the category is cleared.
    private UUID lastQueryId;
    private SearchGridQuery.SearchType lastType;
    private boolean lastAppend;
    private int lastStart;
    private Handler quietHandler;
    private Runnable quietRunnable;
    // No end-of-reply marker exists for a short page:
    // packets arrive milliseconds apart, so a page is
    // declared done after this much silence (a full
    // 100+sentinel page finalizes immediately). Late
    // packets after finalize are still accepted via
    // lastQueryId, so the timer only settles UI state.
    private static final long QUIET_FINALIZE_MS = 1500L;
    private boolean suppressChipEvents;
    private TextView resultCountView;
    private ImageButton clearButton;
    private View maturityRow;
    private RadioGroup maturityGroup;
    private CheckBox onlineOnlyBox;
    private boolean restoredSearched;

    private final SubscriptionData<SearchGridQuery,
            LazyList<SearchGridResult>> searchResults =
            new SubscriptionData<>(
                    UIThreadExecutor.INSTANCE.getInstance(),
                    null, null, 6, null);
    private final LoadableMonitor loadableMonitor =
            new LoadableMonitor(this.searchResults)
                    .withDataChangedListener(this);

    private SearchCategoryState stateFor(
            SearchGridQuery.SearchType type) {
        SearchCategoryState state = this.categoryStates.get(type);
        if (state == null) {
            state = new SearchCategoryState();
            this.categoryStates.put(type, state);
        }
        return state;
    }


    @Override
    public View onCreateView(LayoutInflater layoutInflater,
            ViewGroup viewGroup, Bundle bundle) {
        Intrinsics.checkNotNullParameter(layoutInflater,
                "inflater");
        super.onCreateView(layoutInflater, viewGroup, bundle);
        setTitle(getString(R.string.search), null);
        SearchFragmentBinding inflate =
                SearchFragmentBinding.inflate(layoutInflater, viewGroup, false);
        this.binding = inflate;
        View root = inflate.getRoot();
        this.resultCountView = root.findViewById(
                R.id.search_result_count);
        this.clearButton = root.findViewById(
                R.id.search_clear_button);
        this.maturityRow = root.findViewById(
                R.id.search_maturity_row);
        this.maturityGroup = root.findViewById(
                R.id.radiogroup_maturity);
        this.onlineOnlyBox = root.findViewById(
                R.id.search_online_only);

        SharedPreferences prefs = root.getContext()
                .getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        this.maturity = prefs.getInt(PREF_MATURITY,
                SearchGridQuery.MATURITY_ADULT);
        this.onlineOnly = prefs.getBoolean(PREF_ONLINE, false);

        if (bundle != null) {
            String typeName = bundle.getString(STATE_TYPE);
            if (typeName != null) {
                try {
                    this.currentType = SearchGridQuery
                            .SearchType.valueOf(typeName);
                } catch (IllegalArgumentException ignored) {
                }
            }
            String text = bundle.getString(STATE_TEXT);
            if (text != null) {
                inflate.searchString.setText(text);
            }
            this.restoredSearched =
                    bundle.getBoolean(STATE_SEARCHED, false);
        }

        UserManager userManager =
                ActivityUtils.getUserManager(getArguments());
        UUID agentId = userManager != null
                ? ActivityUtils.getActiveAgentID(getArguments()) : null;
        if (agentId == null) {
            agentId = new UUID(0, 0);
        }
        SearchGridAdapter searchGridAdapter =
                new SearchGridAdapter(root.getContext(),
                        agentId, this);
        this.adapter = searchGridAdapter;
        inflate.searchResultsList.setAdapter(searchGridAdapter);
        this.searchResults.addLoadableStatusListener(
                (loadable, status) -> {
                    if ((status == Loadable.Status.Error
                            || status == Loadable.Status.Idle)
                            && this.adapter != null
                            && this.inFlightQueryId == null) {
                        this.adapter.setLoading(false);
                    }
                });
        this.loadableMonitor.setLoadingLayout(
                (LoadingLayout) root.findViewById(
                        R.id.loading_layout),
                getString(R.string.enter_text_to_search),
                getString(R.string.search_fail));

        styleChips(root);
        this.suppressChipEvents = true;
        inflate.radiogroupSearchType.check(
                chipIdFor(this.currentType));
        this.maturityGroup.check(maturityIdFor(this.maturity));
        this.onlineOnlyBox.setChecked(this.onlineOnly);
        this.suppressChipEvents = false;

        inflate.radiogroupSearchType
                .setOnCheckedChangeListener((group, checkedId) -> {
                    if (this.suppressChipEvents) {
                        return;
                    }
                    SearchGridQuery.SearchType type =
                            typeForChip(checkedId);
                    if (type != null) {
                        onCategorySwitched(type);
                    }
                });
        this.maturityGroup.setOnCheckedChangeListener(
                (group, checkedId) -> {
                    if (this.suppressChipEvents) {
                        return;
                    }
                    int value = maturityForId(checkedId);
                    if (value != this.maturity) {
                        this.maturity = value;
                        savePrefs();
                        reSearchCurrent();
                    }
                });
        this.onlineOnlyBox.setOnCheckedChangeListener(
                (button, checked) -> {
                    if (this.suppressChipEvents) {
                        return;
                    }
                    this.onlineOnly = checked;
                    savePrefs();
                    reSearchCurrent();
                });
        inflate.startSearchButton.setOnClickListener(
                v -> beginSearch());
        this.clearButton.setOnClickListener(v -> clearSearch());
        inflate.searchString.setOnEditorActionListener(
                (view, actionId, event) -> {
                    if (actionId == EditorInfo.IME_ACTION_SEARCH
                            || actionId == EditorInfo.IME_ACTION_DONE
                            || (event != null
                            && event.getKeyCode()
                            == KeyEvent.KEYCODE_ENTER)) {
                        beginSearch();
                        return true;
                    }
                    return false;
                });
        inflate.searchString.addTextChangedListener(
                new TextWatcher() {
                    @Override
                    public void beforeTextChanged(CharSequence s,
                            int start, int count, int after) {
                    }

                    @Override
                    public void onTextChanged(CharSequence s,
                            int start, int before, int count) {
                    }

                    @Override
                    public void afterTextChanged(Editable s) {
                        updateClearVisibility();
                    }
                });
        updateCategoryChrome();
        updateClearVisibility();
        renderCurrentState();
        if (this.restoredSearched
                && !currentText().isEmpty()
                && stateFor(this.currentType).query() == null) {
            // rotation: re-run the visible query rather
            // than showing an empty list
            beginSearch();
        }
        Intrinsics.checkNotNullExpressionValue(root,
                "binding.getRoot()");
        return root;
    }

    @Override
    public void onDestroyView() {
        cancelQuietFinalize();
        this.binding = null;
        this.adapter = null;
        this.resultCountView = null;
        this.clearButton = null;
        this.maturityRow = null;
        this.maturityGroup = null;
        this.onlineOnlyBox = null;
        super.onDestroyView();
    }

    @Override
    public void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(STATE_TYPE, this.currentType.name());
        outState.putString(STATE_TEXT, currentText());
        outState.putBoolean(STATE_SEARCHED,
                stateFor(this.currentType).query() != null);
    }

    private void savePrefs() {
        Context context = getContext();
        if (context == null) {
            return;
        }
        context.getSharedPreferences(PREFS,
                Context.MODE_PRIVATE).edit()
                .putInt(PREF_MATURITY, this.maturity)
                .putBoolean(PREF_ONLINE, this.onlineOnly)
                .apply();
    }

    private String currentText() {
        return this.binding != null
                ? this.binding.searchString.getText()
                        .toString().trim() : "";
    }

    private int chipIdFor(SearchGridQuery.SearchType type) {
        switch (type) {
            case Places: return R.id.radio_places;
            case Groups: return R.id.radio_groups;
            case Events: return R.id.radio_events;
            default: return R.id.radio_people;
        }
    }

    private SearchGridQuery.SearchType typeForChip(int id) {
        if (id == R.id.radio_places) {
            return SearchGridQuery.SearchType.Places;
        }
        if (id == R.id.radio_groups) {
            return SearchGridQuery.SearchType.Groups;
        }
        if (id == R.id.radio_events) {
            return SearchGridQuery.SearchType.Events;
        }
        if (id == R.id.radio_people) {
            return SearchGridQuery.SearchType.People;
        }
        return null;
    }

    private int maturityIdFor(int value) {
        if (value == SearchGridQuery.MATURITY_GENERAL) {
            return R.id.radio_maturity_general;
        }
        if (value == SearchGridQuery.MATURITY_MODERATE) {
            return R.id.radio_maturity_moderate;
        }
        return R.id.radio_maturity_adult;
    }

    private int maturityForId(int id) {
        if (id == R.id.radio_maturity_general) {
            return SearchGridQuery.MATURITY_GENERAL;
        }
        if (id == R.id.radio_maturity_moderate) {
            return SearchGridQuery.MATURITY_MODERATE;
        }
        return SearchGridQuery.MATURITY_ADULT;
    }

    private int hintFor(SearchGridQuery.SearchType type) {
        switch (type) {
            case Places: return R.string.search_places_hint;
            case Groups: return R.string.search_groups_hint;
            case Events: return R.string.search_events_hint;
            default: return R.string.search_people_hint;
        }
    }

    private String categoryNoun(
            SearchGridQuery.SearchType type) {
        switch (type) {
            case Places:
                return getString(R.string.search_category_places);
            case Groups:
                return getString(R.string.search_category_groups);
            case Events:
                return getString(R.string.search_category_events);
            default:
                return getString(R.string.search_category_people);
        }
    }

    /** Chip styling from theme attrs: selected = accent
     * fill with on-accent text, unselected = card surface.
     * Works across all seven GUI themes without new
     * drawables. */
    private void styleChips(View root) {
        int[] chipIds = {R.id.radio_people, R.id.radio_places,
                R.id.radio_groups, R.id.radio_events};
        TypedValue accentValue = new TypedValue();
        TypedValue surfaceValue = new TypedValue();
        TypedValue textValue = new TypedValue();
        android.content.res.Resources.Theme theme =
                root.getContext().getTheme();
        theme.resolveAttribute(R.attr.colorAccent,
                accentValue, true);
        theme.resolveAttribute(R.attr.CardViewDetailsBackground,
                surfaceValue, true);
        theme.resolveAttribute(android.R.attr.textColorPrimary,
                textValue, true);
        int accent = accentValue.type
                == TypedValue.TYPE_ATTRIBUTE
                ? ContextCompat.getColor(root.getContext(),
                        accentValue.resourceId)
                : accentValue.data;
        int surface = surfaceValue.type
                == TypedValue.TYPE_ATTRIBUTE
                ? ContextCompat.getColor(root.getContext(),
                        surfaceValue.resourceId)
                : surfaceValue.data;
        int text = textValue.type == TypedValue.TYPE_ATTRIBUTE
                ? ContextCompat.getColor(root.getContext(),
                        textValue.resourceId)
                : textValue.data;
        float density = root.getResources()
                .getDisplayMetrics().density;
        for (int chipId : chipIds) {
            RadioButton chip = root.findViewById(chipId);
            if (chip == null) {
                continue;
            }
            GradientDrawable selected = new GradientDrawable();
            selected.setShape(GradientDrawable.RECTANGLE);
            selected.setCornerRadius(18 * density);
            selected.setColor(accent);
            GradientDrawable unselected = new GradientDrawable();
            unselected.setShape(GradientDrawable.RECTANGLE);
            unselected.setCornerRadius(18 * density);
            unselected.setColor(surface);
            unselected.setStroke(Math.max(1,
                    (int) density), accent);
            StateListDrawable background = new StateListDrawable();
            background.addState(
                    new int[]{android.R.attr.state_checked},
                    selected);
            background.addState(new int[]{}, unselected);
            chip.setBackground(background);
            chip.setTextColor(new ColorStateList(
                    new int[][]{
                            {android.R.attr.state_checked}, {}},
                    new int[]{0xFFFFFFFF, text}));
        }
    }

    private void updateCategoryChrome() {
        if (this.binding == null) {
            return;
        }
        this.binding.searchString.setHint(
                hintFor(this.currentType));
        boolean people = this.currentType
                == SearchGridQuery.SearchType.People;
        // maturity applies to places/groups/events;
        // online-only applies to people
        this.maturityGroup.setVisibility(people ? 8 : 0);
        this.onlineOnlyBox.setVisibility(people ? 0 : 8);
    }

    private void updateClearVisibility() {
        if (this.clearButton != null) {
            this.clearButton.setVisibility(
                    currentText().isEmpty() ? 8 : 0);
        }
    }

    private void onCategorySwitched(
            SearchGridQuery.SearchType type) {
        this.currentType = type;
        updateCategoryChrome();
        SearchCategoryState state = stateFor(type);
        String text = currentText();
        if (text.isEmpty()) {
            renderCurrentState();
            return;
        }
        if (text.equals(state.query())
                && !state.results().isEmpty()) {
            // retained results for this exact query:
            // show them, no network round-trip
            renderCurrentState();
            return;
        }
        // auto re-search: never leave the previous
        // category's rows under the new chip
        renderCurrentState();
        beginSearch();
    }

    private void reSearchCurrent() {
        if (!currentText().isEmpty()
                && stateFor(this.currentType).query() != null) {
            beginSearch();
        }
    }

    private void clearSearch() {
        if (this.binding == null) {
            return;
        }
        this.binding.searchString.setText("");
        stateFor(this.currentType).clear();
        this.inFlightQueryId = null;
        this.lastQueryId = null;
        cancelQuietFinalize();
        renderCurrentState();
        updateClearVisibility();
    }

    private void beginSearch() {
        String text = currentText();
        dismissKeyboard();
        if (text.isEmpty()) {
            Toast.makeText(getContext(),
                    R.string.enter_text_to_search,
                    Toast.LENGTH_SHORT).show();
            return;
        }
        SearchCategoryState state = stateFor(this.currentType);
        state.beginQuery(text);
        this.lastQueryId = null;
        cancelQuietFinalize();
        // Build 9.59: skeletons/searching BEFORE the
        // query goes out. 9.58 set loading after
        // runQuery, so a fast delivery could render and
        // then be overwritten by skeletons.
        if (this.adapter != null) {
            this.adapter.setHasMore(false);
            this.adapter.setLoading(true);
        }
        setResultCount(getString(R.string.searching) + "…");
        runQuery(text, this.currentType, 0, false);
        if (this.inFlightQueryId == null
                && this.adapter != null) {
            // query could not be sent (no user manager):
            // do not leave skeletons spinning
            this.adapter.setLoading(false);
        }
    }

    private void runQuery(String text,
            SearchGridQuery.SearchType type, int queryStart,
            boolean append) {
        UserManager userManager =
                ActivityUtils.getUserManager(getArguments());
        if (userManager == null) {
            return;
        }
        UUID queryId = UUID.randomUUID();
        this.inFlightQueryId = queryId;
        this.inFlightType = type;
        this.inFlightAppend = append;
        this.inFlightStart = queryStart;
        cancelQuietFinalize();
        SearchGridQuery query = SearchGridQuery.create(
                queryId, text, type, queryStart,
                this.maturity, this.onlineOnly);
        this.searchResults.subscribe(
                userManager.getSearchManager()
                        .searchResults(), query);
    }

    @Override
    public void onLoadMoreClicked() {
        SearchCategoryState state = stateFor(this.currentType);
        if (!state.hasMore() || this.inFlightQueryId != null
                || state.query() == null) {
            return;
        }
        runQuery(state.query(), this.currentType,
                state.nextStart(), true);
    }

    @Override
    public void onLoadableDataChanged() {
        LazyList<SearchGridResult> data =
                this.searchResults.getData();
        if (data == null) {
            return;
        }
        // Copy out immediately, by index: the next search
        // deletes other searches' greenDAO rows, and
        // new ArrayList<>(data) throws on this uncached
        // LazyList (the 9.58 search-killer).
        List<SearchGridResult> rows =
                SLSearch.materializeResults(data);
        UUID deliveryId = rows.isEmpty() ? null
                : rows.get(0).getSearchUUID();
        boolean inFlightMatch = this.inFlightQueryId != null
                && (deliveryId == null
                        || deliveryId.equals(
                                this.inFlightQueryId));
        boolean lateMatch = !inFlightMatch
                && this.inFlightQueryId == null
                && this.lastQueryId != null
                && deliveryId != null
                && deliveryId.equals(this.lastQueryId);
        if (!inFlightMatch && !lateMatch) {
            // stale delivery for a superseded/cleared
            // query: never file it under the current one
            return;
        }
        SearchGridQuery.SearchType type = inFlightMatch
                ? this.inFlightType : this.lastType;
        boolean append = inFlightMatch
                ? this.inFlightAppend : this.lastAppend;
        int pageStart = inFlightMatch
                ? this.inFlightStart : this.lastStart;
        if (type == null) {
            return;
        }
        SLSearch.enrichResults(rows);
        SearchCategoryState state = stateFor(type);
        if (!append) {
            rows = SLSearch.orderResults(rows, state.query());
        }
        // Cumulative delivery: each packet re-delivers
        // every row for this query so far. Accepting
        // progressively renders as packets land; the
        // state dedupes/replaces so re-accept is safe.
        state.acceptCumulative(rows, append, pageStart);
        if (inFlightMatch) {
            if (rows.size() > SLSearch.PAGE_SIZE) {
                // full page + sentinel: reply complete
                finalizeInFlight();
            } else {
                // short so far: more packets may follow
                scheduleQuietFinalize(this.inFlightQueryId);
            }
        }
        if (type == this.currentType) {
            renderCurrentState();
        }
    }

    private void finalizeInFlight() {
        this.lastQueryId = this.inFlightQueryId;
        this.lastType = this.inFlightType;
        this.lastAppend = this.inFlightAppend;
        this.lastStart = this.inFlightStart;
        this.inFlightQueryId = null;
        cancelQuietFinalize();
    }

    private void scheduleQuietFinalize(final UUID queryId) {
        cancelQuietFinalize();
        if (this.quietHandler == null) {
            this.quietHandler =
                    new Handler(Looper.getMainLooper());
        }
        this.quietRunnable = () -> {
            if (queryId != null
                    && queryId.equals(this.inFlightQueryId)) {
                SearchGridQuery.SearchType type =
                        this.inFlightType;
                finalizeInFlight();
                if (type == this.currentType) {
                    renderCurrentState();
                }
            }
        };
        this.quietHandler.postDelayed(this.quietRunnable,
                QUIET_FINALIZE_MS);
    }

    private void cancelQuietFinalize() {
        if (this.quietHandler != null
                && this.quietRunnable != null) {
            this.quietHandler.removeCallbacks(
                    this.quietRunnable);
        }
        this.quietRunnable = null;
    }

    private void renderCurrentState() {
        if (this.adapter == null) {
            return;
        }
        SearchCategoryState state = stateFor(this.currentType);
        boolean searchingCurrent =
                this.inFlightQueryId != null
                        && this.inFlightType == this.currentType
                        && state.query() != null
                        && state.results().isEmpty();
        this.adapter.setData(state.results());
        this.adapter.setHasMore(state.hasMore());
        if (searchingCurrent) {
            // reply still streaming (or empty packet so
            // far): skeletons, not "nothing found"
            this.adapter.setLoading(true);
        }
        this.loadableMonitor.setEmptyMessage(
                !searchingCurrent
                        && state.query() != null
                        && state.results().isEmpty(),
                getString(R.string.nothing_found));
        if (searchingCurrent) {
            setResultCount(getString(R.string.searching)
                    + "…");
            return;
        }
        if (state.query() == null) {
            setResultCount(null);
            return;
        }
        if (state.results().isEmpty()) {
            setResultCount(getString(
                    R.string.search_nothing_format,
                    categoryNoun(this.currentType),
                    state.query()));
        } else if (state.hasMore()) {
            setResultCount(getString(
                    R.string.search_result_more_format,
                    Integer.valueOf(state.results().size()),
                    categoryNoun(this.currentType),
                    state.query()));
        } else {
            setResultCount(getString(
                    R.string.search_result_count_format,
                    Integer.valueOf(state.results().size()),
                    categoryNoun(this.currentType),
                    state.query()));
        }
    }

    private void setResultCount(String text) {
        if (this.resultCountView == null) {
            return;
        }
        if (text == null) {
            this.resultCountView.setVisibility(8);
        } else {
            this.resultCountView.setText(text);
            this.resultCountView.setVisibility(0);
        }
    }

    private void dismissKeyboard() {
        Activity activity = getActivity();
        if (activity == null || this.binding == null) {
            return;
        }
        InputMethodManager imm = (InputMethodManager)
                activity.getSystemService(
                        Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(
                    this.binding.searchString.getWindowToken(), 0);
        }
        this.binding.searchString.clearFocus();
    }

    @Override
    public void onSearchResultMessageClicked(
            SearchGridResult searchGridResult) {
        UserManager userManager =
                ActivityUtils.getUserManager(getArguments());
        FragmentActivity activity = getActivity();
        if (userManager == null || activity == null
                || searchGridResult.getItemUUID() == null) {
            return;
        }
        ChatterID chatterID = ChatterID.INSTANCE
                .getUserChatterID(ActivityUtils.getActiveAgentID(getArguments()),
                        searchGridResult.getItemUUID());
        DetailsActivity.INSTANCE.showDetails(activity,
                ChatFragmentActivityFactory.INSTANCE.getInstance(),
                ChatFragment.INSTANCE.makeSelection(chatterID));
    }

    @Override
    public void onSearchResultClicked(
            SearchGridResult searchGridResult) {
        Intrinsics.checkNotNullParameter(searchGridResult,
                "searchGridResult");
        UserManager userManager =
                ActivityUtils.getUserManager(getArguments());
        FragmentActivity activity = getActivity();
        if (userManager == null || activity == null) {
            return;
        }
        UUID agentId = ActivityUtils.getActiveAgentID(getArguments());
        if (agentId == null) {
            return;
        }
        int itemType = searchGridResult.getItemType();
        if (itemType == SearchGridQuery.SearchType.People.ordinal()) {
            DetailsActivity.INSTANCE.showEmbeddedDetails(activity,
                    UserProfileFragment.class,
                    UserProfileFragment.INSTANCE.makeSelection(
                            ChatterID.INSTANCE.getUserChatterID(agentId,
                                    searchGridResult.getItemUUID())));
        } else if (itemType
                == SearchGridQuery.SearchType.Groups.ordinal()) {
            DetailsActivity.INSTANCE.showEmbeddedDetails(activity,
                    GroupProfileFragment.class,
                    ChatterReloadableFragment.INSTANCE.makeSelection(
                            ChatterID.INSTANCE.getGroupChatterID(agentId,
                                    searchGridResult.getItemUUID())));
        } else if (itemType
                == SearchGridQuery.SearchType.Places.ordinal()) {
            DetailsActivity.INSTANCE.showEmbeddedDetails(activity,
                    ParcelInfoFragment.class,
                    ParcelInfoFragment.INSTANCE.makeSelection(
                            agentId,
                            searchGridResult.getItemUUID()));
        } else if (itemType
                == SearchGridQuery.SearchType.Events.ordinal()
                && searchGridResult.getEventId() != 0) {
            DetailsActivity.INSTANCE.showEmbeddedDetails(activity,
                    EventInfoFragment.class,
                    EventInfoFragment.makeSelection(
                            agentId,
                            searchGridResult.getEventId(),
                            searchGridResult.getItemName()));
        }
    }

    public static final Companion INSTANCE = new Companion();

    public static SearchGridFragment newInstance(UUID agentId) {
        return INSTANCE.newInstance(agentId);
    }

    public static final class Companion {
        public SearchGridFragment newInstance(UUID agentId) {
            SearchGridFragment fragment = new SearchGridFragment();
            Bundle bundle = new Bundle();
            ActivityUtils.setActiveAgentID(bundle, agentId);
            fragment.setArguments(bundle);
            return fragment;
        }
    }
}
