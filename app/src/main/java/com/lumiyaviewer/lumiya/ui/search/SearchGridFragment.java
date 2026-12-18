package com.lumiyaviewer.lumiya.ui.search;

import android.app.Activity;
import android.app.AlertDialog;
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
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.RadioButton;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.FragmentActivity;
import com.lumiyaviewer.lumiya.dao.SearchGridResult;
import com.lumiyaviewer.lumiya.eventbus.EventBus;
import com.lumiyaviewer.lumiya.eventbus.EventHandler;
import com.lumiyaviewer.lumiya.databinding.SearchFragmentBinding;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.react.Subscription;
import com.lumiyaviewer.lumiya.react.SubscriptionData;
import com.lumiyaviewer.lumiya.react.UIThreadExecutor;
import com.lumiyaviewer.lumiya.slproto.modules.search.SLSearch;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.events.SLJoinLeaveGroupEvent;
import com.lumiyaviewer.lumiya.slproto.messages.GroupProfileReply;
import com.lumiyaviewer.lumiya.slproto.messages.ParcelInfoReply;
import com.lumiyaviewer.lumiya.slproto.modules.groups.AvatarGroupList;
import com.lumiyaviewer.lumiya.slproto.modules.search.SearchGridQuery;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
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
import com.lumiyaviewer.lumiya.ui.common.TeleportProgressDialog;
import com.lumiyaviewer.lumiya.ui.common.loadmon.Loadable;
import de.greenrobot.dao.query.LazyList;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;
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
    // Build 9.63 filter prefs (same search958 file).
    private static final String PREF_LAND_TYPE = "landType";
    private static final String PREF_LAND_SORT = "landSort";
    private static final String PREF_LAND_ASC = "landAsc";
    private static final String PREF_LAND_PRICE_ON =
            "landPriceOn";
    private static final String PREF_LAND_PRICE = "landPrice";
    private static final String PREF_LAND_AREA_ON =
            "landAreaOn";
    private static final String PREF_LAND_AREA = "landArea";
    private static final String PREF_CLASSIFIED_CAT =
            "classifiedCat";
    private static final String PREF_EVENT_CAT = "eventCat";
    private static final String PREF_EVENT_UPCOMING =
            "eventUpcoming";

    /** Firestorm event category ids, parallel to
     * EVENT_CATEGORY_NAMES. */
    public static final int[] EVENT_CATEGORY_IDS = {
            0, 18, 19, 20, 30, 22, 23, 24, 25, 26, 27,
            28, 29};
    public static final String[] EVENT_CATEGORY_NAMES = {
            "Any category", "Discussion", "Sports",
            "Live Music", "Live DJ", "Commercial",
            "Nightlife/Entertainment", "Games/Contests",
            "Pageants", "Education", "Arts and Culture",
            "Charity/Support Groups", "Miscellaneous"};
    private static final int[] LAND_TYPE_VALUES = {
            SLSearch.ST_ALL, SLSearch.ST_AUCTION,
            SLSearch.ST_MAINLAND, SLSearch.ST_ESTATE};
    private static final String[] LAND_TYPE_NAMES = {
            "All land", "Auction", "Mainland", "Estate"};
    private static final String[] LAND_SORT_NAMES = {
            "L$/m\u00b2", "Price", "Area", "Name"};

    /** SL-day label for the event date stepper
     * (America/Los_Angeles, today + offset). */
    public static String eventDateLabel(int dayOffset,
            long nowMillis) {
        Calendar calendar = Calendar.getInstance(
                TimeZone.getTimeZone("America/Los_Angeles"));
        calendar.setTimeInMillis(nowMillis);
        calendar.add(Calendar.DAY_OF_YEAR, dayOffset);
        SimpleDateFormat format = new SimpleDateFormat(
                "EEE MMM d", Locale.US);
        format.setTimeZone(
                TimeZone.getTimeZone("America/Los_Angeles"));
        return format.format(new Date(
                calendar.getTimeInMillis()));
    }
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
    // Build 9.63 filter state.
    private int landType = SLSearch.ST_ALL;
    private int landSort =
            SearchGridQuery.LAND_SORT_PER_METER;
    private boolean landAscending = true;
    private boolean landPriceOn;
    private int landPrice;
    private boolean landAreaOn;
    private int landArea;
    private int classifiedCategory;
    private int eventCategory;
    private boolean eventUpcoming = true;
    private int eventDayOffset;
    private View landFilters;
    private View classifiedFilters;
    private View eventFilters;
    private Spinner landTypeSpinner;
    private Spinner landSortSpinner;
    private CheckBox landAscendingBox;
    private CheckBox landPriceOnBox;
    private EditText landPriceEdit;
    private CheckBox landAreaOnBox;
    private EditText landAreaEdit;
    private Spinner classifiedCategorySpinner;
    private Spinner eventCategorySpinner;
    private CheckBox eventUpcomingBox;
    private TextView eventDateView;
    private View historyScroll;
    private LinearLayout historyRow;
    private List<SearchHistoryStore.Entry> history =
            new ArrayList<>();
    private UUID historyAgentId;
    // Join/teleport one-shot state.
    private final List<Subscription<?, ?>> pendingSubs =
            new ArrayList<>();
    private UUID joinInFlight;
    private UUID teleportInFlight;
    private Handler actionHandler;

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

        setupFiltersAndHistory(root, prefs, agentId);
        EventBus.INSTANCE.getInstance().subscribe(this);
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
                v -> beginSearch(true));
        this.clearButton.setOnClickListener(v -> clearSearch());
        inflate.searchString.setOnEditorActionListener(
                (view, actionId, event) -> {
                    if (actionId == EditorInfo.IME_ACTION_SEARCH
                            || actionId == EditorInfo.IME_ACTION_DONE
                            || (event != null
                            && event.getKeyCode()
                            == KeyEvent.KEYCODE_ENTER)) {
                        beginSearch(true);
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
                        updateHistoryVisibility();
                    }
                });
        updateCategoryChrome();
        updateClearVisibility();
        renderCurrentState();
        if (this.restoredSearched
                && stateFor(this.currentType).query() == null
                && (!currentText().isEmpty()
                        || this.currentType
                                == SearchGridQuery
                                        .SearchType.Land
                        || this.currentType
                                == SearchGridQuery
                                        .SearchType.Events)) {
            // rotation: re-run the visible query rather
            // than showing an empty list (land/events
            // browse with empty text)
            beginSearch(false);
        }
        Intrinsics.checkNotNullExpressionValue(root,
                "binding.getRoot()");
        return root;
    }

    @Override
    public void onDestroyView() {
        cancelQuietFinalize();
        EventBus.INSTANCE.getInstance().unsubscribe(this);
        for (Subscription<?, ?> sub : this.pendingSubs) {
            sub.unsubscribe();
        }
        this.pendingSubs.clear();
        this.joinInFlight = null;
        this.teleportInFlight = null;
        if (this.actionHandler != null) {
            this.actionHandler.removeCallbacksAndMessages(
                    null);
        }
        this.binding = null;
        this.adapter = null;
        this.resultCountView = null;
        this.clearButton = null;
        this.maturityRow = null;
        this.maturityGroup = null;
        this.onlineOnlyBox = null;
        this.landFilters = null;
        this.classifiedFilters = null;
        this.eventFilters = null;
        this.historyScroll = null;
        this.historyRow = null;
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
                .putInt(PREF_LAND_TYPE, this.landType)
                .putInt(PREF_LAND_SORT, this.landSort)
                .putBoolean(PREF_LAND_ASC,
                        this.landAscending)
                .putBoolean(PREF_LAND_PRICE_ON,
                        this.landPriceOn)
                .putInt(PREF_LAND_PRICE, this.landPrice)
                .putBoolean(PREF_LAND_AREA_ON,
                        this.landAreaOn)
                .putInt(PREF_LAND_AREA, this.landArea)
                .putInt(PREF_CLASSIFIED_CAT,
                        this.classifiedCategory)
                .putInt(PREF_EVENT_CAT, this.eventCategory)
                .putBoolean(PREF_EVENT_UPCOMING,
                        this.eventUpcoming)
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
            case Land: return R.id.radio_land;
            case Classifieds: return R.id.radio_classifieds;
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
        if (id == R.id.radio_land) {
            return SearchGridQuery.SearchType.Land;
        }
        if (id == R.id.radio_classifieds) {
            return SearchGridQuery.SearchType.Classifieds;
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
            case Land: return R.string.search_land_hint;
            case Classifieds:
                return R.string.search_classifieds_hint;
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
            case Land:
                return getString(R.string.search_category_land);
            case Classifieds:
                return getString(
                        R.string.search_category_classifieds);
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
                R.id.radio_groups, R.id.radio_events,
                R.id.radio_land, R.id.radio_classifieds};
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
        // maturity applies to every category but
        // people; online-only applies to people
        this.maturityGroup.setVisibility(people ? 8 : 0);
        this.onlineOnlyBox.setVisibility(people ? 0 : 8);
        if (this.landFilters != null) {
            this.landFilters.setVisibility(this.currentType
                    == SearchGridQuery.SearchType.Land
                    ? 0 : 8);
        }
        if (this.classifiedFilters != null) {
            this.classifiedFilters.setVisibility(
                    this.currentType == SearchGridQuery
                            .SearchType.Classifieds ? 0 : 8);
        }
        if (this.eventFilters != null) {
            this.eventFilters.setVisibility(
                    this.currentType == SearchGridQuery
                            .SearchType.Events ? 0 : 8);
        }
        updateHistoryVisibility();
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
        beginSearch(false);
    }

    private void reSearchCurrent() {
        // Filter changes re-run a searched category,
        // including empty-text land/events browse.
        if (stateFor(this.currentType).query() != null
                && (!currentText().isEmpty()
                        || this.currentType
                                == SearchGridQuery
                                        .SearchType.Land
                        || this.currentType
                                == SearchGridQuery
                                        .SearchType.Events)) {
            beginSearch(false);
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

    private void beginSearch(boolean explicit) {
        String text = currentText();
        dismissKeyboard();
        SearchGridQuery.SearchType type = this.currentType;
        // Land has no query text; events may browse
        // empty; classifieds need a surviving word.
        String effective = type
                == SearchGridQuery.SearchType.Land
                ? "" : text;
        if (effective.isEmpty()
                && type != SearchGridQuery.SearchType.Land
                && type != SearchGridQuery.SearchType.Events) {
            Toast.makeText(getContext(),
                    R.string.enter_text_to_search,
                    Toast.LENGTH_SHORT).show();
            return;
        }
        if (type == SearchGridQuery.SearchType.Classifieds
                && SLSearch.classifiedQueryText(effective)
                        .isEmpty()) {
            Toast.makeText(getContext(),
                    R.string.search_classified_too_short,
                    Toast.LENGTH_SHORT).show();
            return;
        }
        if (explicit && !effective.isEmpty()) {
            recordHistory(effective, type);
        }
        SearchCategoryState state = stateFor(type);
        state.beginQuery(effective);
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
        setResultCount(getString(R.string.searching) + "\u2026");
        runQuery(effective, type, 0, false);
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
        int category = type
                == SearchGridQuery.SearchType.Classifieds
                ? this.classifiedCategory
                : type == SearchGridQuery.SearchType.Events
                        ? this.eventCategory : 0;
        SearchGridQuery query = SearchGridQuery.create(
                queryId, text, type, queryStart,
                this.maturity, this.onlineOnly, category,
                this.landType,
                this.landPriceOn ? this.landPrice : -1,
                this.landAreaOn ? this.landArea : -1,
                this.landSort, this.landAscending,
                this.eventDayOffset, this.eventUpcoming);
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
        // Exact-name pin except land (no text, sort
        // order is the point) and classifieds (server
        // order is paid placement).
        if (!append
                && type != SearchGridQuery.SearchType.Land
                && type != SearchGridQuery.SearchType
                        .Classifieds) {
            rows = SLSearch.orderResults(rows, state.query());
        }
        // Cumulative delivery: each packet re-delivers
        // every row for this query so far. Accepting
        // progressively renders as packets land; the
        // state dedupes/replaces so re-accept is safe.
        // Land auctions do not count toward the page.
        if (type == SearchGridQuery.SearchType.Land) {
            state.acceptCumulativeLand(rows, append,
                    pageStart);
        } else {
            state.acceptCumulative(rows, append, pageStart);
        }
        if (inFlightMatch) {
            boolean fullPage = type
                    == SearchGridQuery.SearchType.Land
                    ? SearchCategoryState
                            .nonAuctionCount(rows)
                            > SLSearch.PAGE_SIZE
                    : rows.size() > SLSearch.PAGE_SIZE;
            if (fullPage) {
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
        boolean browse = state.query().isEmpty();
        if (state.results().isEmpty()) {
            setResultCount(browse ? getString(
                    R.string.search_nothing_browse_format,
                    categoryNoun(this.currentType))
                    : getString(
                            R.string.search_nothing_format,
                            categoryNoun(this.currentType),
                            state.query()));
        } else if (state.hasMore()) {
            setResultCount(browse ? getString(
                    R.string.search_result_browse_more_format,
                    Integer.valueOf(state.results().size()),
                    categoryNoun(this.currentType))
                    : getString(
                            R.string.search_result_more_format,
                            Integer.valueOf(
                                    state.results().size()),
                            categoryNoun(this.currentType),
                            state.query()));
        } else {
            setResultCount(browse ? getString(
                    R.string.search_result_browse_format,
                    Integer.valueOf(state.results().size()),
                    categoryNoun(this.currentType))
                    : getString(
                            R.string.search_result_count_format,
                            Integer.valueOf(
                                    state.results().size()),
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
        } else if (itemType
                == SearchGridQuery.SearchType.Land.ordinal()) {
            DetailsActivity.INSTANCE.showEmbeddedDetails(activity,
                    ParcelInfoFragment.class,
                    ParcelInfoFragment.INSTANCE.makeSelection(
                            agentId,
                            searchGridResult.getItemUUID()));
        } else if (itemType
                == SearchGridQuery.SearchType.Classifieds
                        .ordinal()) {
            DetailsActivity.INSTANCE.showEmbeddedDetails(activity,
                    ClassifiedInfoFragment.class,
                    ClassifiedInfoFragment.makeSelection(
                            agentId,
                            searchGridResult.getItemUUID(),
                            searchGridResult.getItemName()));
        }
    }

    // ---- Build 9.63 filters + history ----

    private void setupFiltersAndHistory(View root,
            SharedPreferences prefs, UUID agentId) {
        this.landType = prefs.getInt(PREF_LAND_TYPE,
                SLSearch.ST_ALL);
        this.landSort = prefs.getInt(PREF_LAND_SORT,
                SearchGridQuery.LAND_SORT_PER_METER);
        this.landAscending = prefs.getBoolean(
                PREF_LAND_ASC, true);
        this.landPriceOn = prefs.getBoolean(
                PREF_LAND_PRICE_ON, false);
        this.landPrice = prefs.getInt(PREF_LAND_PRICE, 0);
        this.landAreaOn = prefs.getBoolean(
                PREF_LAND_AREA_ON, false);
        this.landArea = prefs.getInt(PREF_LAND_AREA, 0);
        this.classifiedCategory = prefs.getInt(
                PREF_CLASSIFIED_CAT, 0);
        this.eventCategory = prefs.getInt(PREF_EVENT_CAT, 0);
        this.eventUpcoming = prefs.getBoolean(
                PREF_EVENT_UPCOMING, true);
        this.eventDayOffset = 0;
        this.historyAgentId = agentId;
        this.history = SearchHistoryStore.decode(
                prefs.getString(historyKey(), null));

        this.landFilters = root.findViewById(
                R.id.search_land_filters);
        this.classifiedFilters = root.findViewById(
                R.id.search_classified_filters);
        this.eventFilters = root.findViewById(
                R.id.search_event_filters);
        this.landTypeSpinner = root.findViewById(
                R.id.search_land_type);
        this.landSortSpinner = root.findViewById(
                R.id.search_land_sort);
        this.landAscendingBox = root.findViewById(
                R.id.search_land_ascending);
        this.landPriceOnBox = root.findViewById(
                R.id.search_land_price_on);
        this.landPriceEdit = root.findViewById(
                R.id.search_land_price);
        this.landAreaOnBox = root.findViewById(
                R.id.search_land_area_on);
        this.landAreaEdit = root.findViewById(
                R.id.search_land_area);
        this.classifiedCategorySpinner = root.findViewById(
                R.id.search_classified_category);
        this.eventCategorySpinner = root.findViewById(
                R.id.search_event_category);
        this.eventUpcomingBox = root.findViewById(
                R.id.search_event_upcoming);
        this.eventDateView = root.findViewById(
                R.id.search_event_date);
        this.historyScroll = root.findViewById(
                R.id.search_history_scroll);
        this.historyRow = root.findViewById(
                R.id.search_history_row);

        this.suppressChipEvents = true;
        setSpinnerItems(this.landTypeSpinner,
                LAND_TYPE_NAMES);
        this.landTypeSpinner.setSelection(
                indexOfLandType(this.landType));
        setSpinnerItems(this.landSortSpinner,
                LAND_SORT_NAMES);
        this.landSortSpinner.setSelection(
                Math.max(0, Math.min(LAND_SORT_NAMES.length - 1,
                        this.landSort)));
        this.landAscendingBox.setChecked(
                this.landAscending);
        this.landPriceOnBox.setChecked(this.landPriceOn);
        if (this.landPrice > 0) {
            this.landPriceEdit.setText(
                    String.valueOf(this.landPrice));
        }
        this.landAreaOnBox.setChecked(this.landAreaOn);
        if (this.landArea > 0) {
            this.landAreaEdit.setText(
                    String.valueOf(this.landArea));
        }
        setSpinnerItems(this.classifiedCategorySpinner,
                ClassifiedInfoFragment.CATEGORY_NAMES);
        this.classifiedCategorySpinner.setSelection(
                Math.max(0, Math.min(
                        ClassifiedInfoFragment
                                .CATEGORY_NAMES.length - 1,
                        this.classifiedCategory)));
        setSpinnerItems(this.eventCategorySpinner,
                EVENT_CATEGORY_NAMES);
        this.eventCategorySpinner.setSelection(
                indexOfEventCategory(this.eventCategory));
        this.eventUpcomingBox.setChecked(
                this.eventUpcoming);
        this.suppressChipEvents = false;
        updateEventDateLabel();
        renderHistory();

        this.landTypeSpinner.setOnItemSelectedListener(
                new SimpleItemSelectedListener() {
                    @Override
                    public void onItemSelected(int position) {
                        if (suppressChipEvents) {
                            return;
                        }
                        landType = LAND_TYPE_VALUES[position];
                        savePrefs();
                        reSearchCurrent();
                    }
                });
        this.landSortSpinner.setOnItemSelectedListener(
                new SimpleItemSelectedListener() {
                    @Override
                    public void onItemSelected(int position) {
                        if (suppressChipEvents) {
                            return;
                        }
                        landSort = position;
                        savePrefs();
                        reSearchCurrent();
                    }
                });
        this.landAscendingBox.setOnCheckedChangeListener(
                (button, checked) -> {
                    if (this.suppressChipEvents) {
                        return;
                    }
                    this.landAscending = checked;
                    savePrefs();
                    reSearchCurrent();
                });
        this.landPriceOnBox.setOnCheckedChangeListener(
                (button, checked) -> {
                    if (this.suppressChipEvents) {
                        return;
                    }
                    this.landPriceOn = checked;
                    this.landPrice = parseLimit(
                            this.landPriceEdit);
                    savePrefs();
                    reSearchCurrent();
                });
        this.landAreaOnBox.setOnCheckedChangeListener(
                (button, checked) -> {
                    if (this.suppressChipEvents) {
                        return;
                    }
                    this.landAreaOn = checked;
                    this.landArea = parseLimit(
                            this.landAreaEdit);
                    savePrefs();
                    reSearchCurrent();
                });
        TextWatcher limitWatcher = new TextWatcher() {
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
                landPrice = parseLimit(landPriceEdit);
                landArea = parseLimit(landAreaEdit);
                savePrefs();
            }
        };
        this.landPriceEdit.addTextChangedListener(
                limitWatcher);
        this.landAreaEdit.addTextChangedListener(
                limitWatcher);
        this.classifiedCategorySpinner
                .setOnItemSelectedListener(
                        new SimpleItemSelectedListener() {
                            @Override
                            public void onItemSelected(
                                    int position) {
                                if (suppressChipEvents) {
                                    return;
                                }
                                classifiedCategory = position;
                                savePrefs();
                                reSearchCurrent();
                            }
                        });
        this.eventCategorySpinner.setOnItemSelectedListener(
                new SimpleItemSelectedListener() {
                    @Override
                    public void onItemSelected(int position) {
                        if (suppressChipEvents) {
                            return;
                        }
                        eventCategory =
                                EVENT_CATEGORY_IDS[position];
                        savePrefs();
                        reSearchCurrent();
                    }
                });
        this.eventUpcomingBox.setOnCheckedChangeListener(
                (button, checked) -> {
                    if (this.suppressChipEvents) {
                        return;
                    }
                    this.eventUpcoming = checked;
                    savePrefs();
                    updateEventDateLabel();
                    reSearchCurrent();
                });
        root.findViewById(R.id.search_event_prev_day)
                .setOnClickListener(v -> {
                    this.eventDayOffset--;
                    this.eventUpcoming = false;
                    this.suppressChipEvents = true;
                    this.eventUpcomingBox.setChecked(false);
                    this.suppressChipEvents = false;
                    savePrefs();
                    updateEventDateLabel();
                    reSearchCurrent();
                });
        root.findViewById(R.id.search_event_next_day)
                .setOnClickListener(v -> {
                    this.eventDayOffset++;
                    this.eventUpcoming = false;
                    this.suppressChipEvents = true;
                    this.eventUpcomingBox.setChecked(false);
                    this.suppressChipEvents = false;
                    savePrefs();
                    updateEventDateLabel();
                    reSearchCurrent();
                });
        root.findViewById(R.id.search_event_today)
                .setOnClickListener(v -> {
                    this.eventDayOffset = 0;
                    updateEventDateLabel();
                    reSearchCurrent();
                });
        if (this.binding != null) {
            this.binding.searchString
                    .setOnFocusChangeListener(
                            (v, hasFocus) ->
                                    updateHistoryVisibility());
        }
    }

    private abstract static class SimpleItemSelectedListener
            implements android.widget.AdapterView
                    .OnItemSelectedListener {
        public abstract void onItemSelected(int position);

        @Override
        public void onItemSelected(
                android.widget.AdapterView<?> parent,
                View view, int position, long id) {
            onItemSelected(position);
        }

        @Override
        public void onNothingSelected(
                android.widget.AdapterView<?> parent) {
        }
    }

    private void setSpinnerItems(Spinner spinner,
            String[] items) {
        if (spinner == null || getContext() == null) {
            return;
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                getContext(),
                android.R.layout.simple_spinner_item, items);
        adapter.setDropDownViewResource(
                android.R.layout
                        .simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
    }

    private static int indexOfLandType(int value) {
        for (int i = 0; i < LAND_TYPE_VALUES.length; i++) {
            if (LAND_TYPE_VALUES[i] == value) {
                return i;
            }
        }
        return 0;
    }

    private static int indexOfEventCategory(int value) {
        for (int i = 0; i < EVENT_CATEGORY_IDS.length;
                i++) {
            if (EVENT_CATEGORY_IDS[i] == value) {
                return i;
            }
        }
        return 0;
    }

    private static int parseLimit(EditText edit) {
        if (edit == null) {
            return 0;
        }
        try {
            return Math.max(0, Integer.parseInt(
                    edit.getText().toString().trim()));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private void updateEventDateLabel() {
        if (this.eventDateView != null) {
            this.eventDateView.setText(eventDateLabel(
                    this.eventDayOffset,
                    System.currentTimeMillis()));
            this.eventDateView.setAlpha(
                    this.eventUpcoming ? 0.5f : 1.0f);
        }
    }

    private String historyKey() {
        return "history_" + (this.historyAgentId != null
                ? this.historyAgentId.toString() : "none");
    }

    private void recordHistory(String text,
            SearchGridQuery.SearchType type) {
        this.history = SearchHistoryStore.record(
                this.history, text, type);
        Context context = getContext();
        if (context != null) {
            context.getSharedPreferences(PREFS,
                    Context.MODE_PRIVATE).edit()
                    .putString(historyKey(),
                            SearchHistoryStore.encode(
                                    this.history))
                    .apply();
        }
        renderHistory();
    }

    private void renderHistory() {
        if (this.historyRow == null
                || getContext() == null) {
            return;
        }
        this.historyRow.removeAllViews();
        float density = getResources()
                .getDisplayMetrics().density;
        for (SearchHistoryStore.Entry entry : this.history) {
            Button chip = new Button(getContext());
            chip.setText(entry.text + " · "
                    + categoryNoun(entry.type));
            chip.setAllCaps(false);
            chip.setTextSize(12);
            chip.setMinHeight((int) (40 * density));
            LinearLayout.LayoutParams params =
                    new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT);
            params.rightMargin = (int) (6 * density);
            chip.setLayoutParams(params);
            chip.setOnClickListener(v -> {
                if (this.binding == null) {
                    return;
                }
                this.currentType = entry.type;
                this.suppressChipEvents = true;
                this.binding.radiogroupSearchType.check(
                        chipIdFor(entry.type));
                this.suppressChipEvents = false;
                this.binding.searchString.setText(entry.text);
                updateCategoryChrome();
                updateClearVisibility();
                beginSearch(true);
            });
            this.historyRow.addView(chip);
        }
        if (!this.history.isEmpty()) {
            Button clear = new Button(getContext());
            clear.setText(R.string.search_history_clear);
            clear.setAllCaps(false);
            clear.setTextSize(12);
            clear.setMinHeight((int) (40 * density));
            clear.setOnClickListener(v -> {
                this.history = new ArrayList<>();
                Context context = getContext();
                if (context != null) {
                    context.getSharedPreferences(PREFS,
                            Context.MODE_PRIVATE).edit()
                            .remove(historyKey()).apply();
                }
                renderHistory();
            });
            this.historyRow.addView(clear);
        }
        updateHistoryVisibility();
    }

    private void updateHistoryVisibility() {
        if (this.historyScroll == null) {
            return;
        }
        boolean focused = this.binding != null
                && this.binding.searchString.hasFocus();
        boolean show = !this.history.isEmpty()
                && (currentText().isEmpty() || focused);
        this.historyScroll.setVisibility(show ? 0 : 8);
    }

    // ---- Build 9.63 group Join quick action ----

    @Override
    public void onSearchResultJoinClicked(
            SearchGridResult result) {
        final UserManager userManager =
                ActivityUtils.getUserManager(getArguments());
        final UUID groupId = result.getItemUUID();
        final UUID agentId =
                ActivityUtils.getActiveAgentID(getArguments());
        if (userManager == null || groupId == null
                || agentId == null || this.adapter == null
                || groupId.equals(this.joinInFlight)
                || this.adapter.isGroupJoined(groupId)) {
            return;
        }
        // Never blind-join: fetch the group profile
        // (fee + open enrollment) and our group list
        // (membership) first, then confirm.
        this.joinInFlight = groupId;
        this.adapter.setRowBusy(groupId, true);
        final GroupProfileReply[] profile =
                new GroupProfileReply[1];
        final AvatarGroupList[] groupList =
                new AvatarGroupList[1];
        final boolean[] settled = {false};
        final Subscription<UUID, GroupProfileReply>
                profileSub = userManager
                        .getCachedGroupProfiles().getPool()
                        .subscribe(groupId,
                                UIThreadExecutor.INSTANCE
                                        .getInstance(),
                                data -> {
                                    profile[0] = data;
                                    maybeConfirmJoin(result,
                                            userManager,
                                            profile[0],
                                            groupList[0],
                                            settled);
                                });
        final Subscription<UUID, AvatarGroupList> listSub =
                userManager.getAvatarGroupLists().getPool()
                        .subscribe(agentId,
                                UIThreadExecutor.INSTANCE
                                        .getInstance(),
                                data -> {
                                    groupList[0] = data;
                                    maybeConfirmJoin(result,
                                            userManager,
                                            profile[0],
                                            groupList[0],
                                            settled);
                                });
        this.pendingSubs.add(profileSub);
        this.pendingSubs.add(listSub);
        scheduleActionTimeout(() -> {
            if (!settled[0]
                    && groupId.equals(this.joinInFlight)) {
                settled[0] = true;
                profileSub.unsubscribe();
                listSub.unsubscribe();
                this.joinInFlight = null;
                if (this.adapter != null) {
                    this.adapter.setRowBusy(groupId, false);
                }
                Toast.makeText(getContext(),
                        R.string.search_group_profile_failed,
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void maybeConfirmJoin(SearchGridResult result,
            UserManager userManager,
            GroupProfileReply profile,
            AvatarGroupList groupList, boolean[] settled) {
        UUID groupId = result.getItemUUID();
        if (settled[0] || profile == null
                || groupList == null
                || !groupId.equals(this.joinInFlight)
                || getActivity() == null) {
            return;
        }
        settled[0] = true;
        if (groupList.Groups != null
                && groupList.Groups.get(groupId) != null) {
            this.joinInFlight = null;
            if (this.adapter != null) {
                this.adapter.setRowBusy(groupId, false);
                this.adapter.setGroupJoined(groupId, true);
            }
            Toast.makeText(getContext(),
                    R.string.search_group_already_member,
                    Toast.LENGTH_SHORT).show();
            return;
        }
        if (!profile.GroupData_Field.OpenEnrollment) {
            this.joinInFlight = null;
            if (this.adapter != null) {
                this.adapter.setRowBusy(groupId, false);
            }
            Toast.makeText(getContext(),
                    R.string.search_group_closed,
                    Toast.LENGTH_SHORT).show();
            return;
        }
        int fee = profile.GroupData_Field.MembershipFee;
        AlertDialog.Builder builder =
                new AlertDialog.Builder(getActivity());
        builder.setTitle(R.string.join_group_dialog_title);
        if (fee == 0) {
            builder.setMessage(
                    R.string.join_group_question_message_free);
        } else {
            builder.setMessage(getString(
                    R.string.join_group_question_message_not_free,
                    Integer.valueOf(fee)));
        }
        builder.setPositiveButton(R.string.yes_join_button,
                (dialog, which) -> {
                    dialog.dismiss();
                    SLAgentCircuit circuit = userManager
                            .getActiveAgentCircuit();
                    if (circuit != null
                            && circuit.getModules() != null) {
                        circuit.getModules().getGroupManager()
                                .RequestJoinGroup(groupId);
                        // busy until the join reply event
                        // (or timeout) settles the row
                        scheduleActionTimeout(() -> {
                            if (groupId.equals(
                                    this.joinInFlight)) {
                                this.joinInFlight = null;
                                if (this.adapter != null) {
                                    this.adapter.setRowBusy(
                                            groupId, false);
                                }
                            }
                        });
                    } else {
                        this.joinInFlight = null;
                        if (this.adapter != null) {
                            this.adapter.setRowBusy(
                                    groupId, false);
                        }
                    }
                });
        builder.setNegativeButton(R.string.cancel,
                (dialog, which) -> {
                    dialog.cancel();
                    this.joinInFlight = null;
                    if (this.adapter != null) {
                        this.adapter.setRowBusy(groupId, false);
                    }
                });
        builder.setOnCancelListener(dialog -> {
            this.joinInFlight = null;
            if (this.adapter != null) {
                this.adapter.setRowBusy(groupId, false);
            }
        });
        builder.create().show();
    }

    @EventHandler
    public void onJoinLeaveGroup(
            SLJoinLeaveGroupEvent event) {
        if (event == null || !event.isJoin
                || event.groupID == null) {
            return;
        }
        if (event.groupID.equals(this.joinInFlight)) {
            this.joinInFlight = null;
        }
        if (this.adapter != null) {
            this.adapter.setRowBusy(event.groupID, false);
            if (event.success) {
                this.adapter.setGroupJoined(
                        event.groupID, true);
            }
        }
        if (getContext() != null) {
            if (event.success) {
                String name = groupNameFor(event.groupID);
                Toast.makeText(getContext(), name != null
                        ? getString(
                                R.string.search_group_joined_format,
                                name)
                        : getString(R.string.search_joined),
                        Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(getContext(),
                        R.string.search_group_join_failed,
                        Toast.LENGTH_SHORT).show();
            }
        }
    }

    private String groupNameFor(UUID groupId) {
        SearchCategoryState state = stateFor(
                SearchGridQuery.SearchType.Groups);
        for (SearchGridResult row : state.results()) {
            if (groupId.equals(row.getItemUUID())) {
                return row.getItemName();
            }
        }
        return null;
    }

    // ---- Build 9.63 place/land Teleport quick action ----

    @Override
    public void onSearchResultTeleportClicked(
            SearchGridResult result) {
        final UserManager userManager =
                ActivityUtils.getUserManager(getArguments());
        final UUID parcelId = result.getItemUUID();
        if (userManager == null || parcelId == null
                || this.adapter == null
                || this.teleportInFlight != null) {
            return;
        }
        this.teleportInFlight = parcelId;
        this.adapter.setRowBusy(parcelId, true);
        final boolean[] settled = {false};
        final Subscription<UUID, ParcelInfoReply> sub =
                userManager.parcelInfoData().getPool()
                        .subscribe(parcelId,
                                UIThreadExecutor.INSTANCE
                                        .getInstance(),
                                data -> {
                                    if (settled[0]) {
                                        return;
                                    }
                                    settled[0] = true;
                                    this.teleportInFlight = null;
                                    if (this.adapter != null) {
                                        this.adapter.setRowBusy(
                                                parcelId, false);
                                    }
                                    confirmTeleport(result,
                                            userManager, data);
                                });
        this.pendingSubs.add(sub);
        scheduleActionTimeout(() -> {
            if (!settled[0]
                    && parcelId.equals(
                            this.teleportInFlight)) {
                settled[0] = true;
                sub.unsubscribe();
                this.teleportInFlight = null;
                if (this.adapter != null) {
                    this.adapter.setRowBusy(parcelId, false);
                }
                Toast.makeText(getContext(),
                        R.string.search_teleport_failed,
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void confirmTeleport(SearchGridResult result,
            UserManager userManager, ParcelInfoReply data) {
        FragmentActivity activity = getActivity();
        if (activity == null || data == null
                || data.Data_Field == null) {
            return;
        }
        final LLVector3 pos = new LLVector3(
                data.Data_Field.GlobalX,
                data.Data_Field.GlobalY,
                data.Data_Field.GlobalZ);
        String name = result.getItemName() != null
                ? result.getItemName().trim() : "";
        new AlertDialog.Builder(activity)
                .setMessage(getString(
                        R.string.search_teleport_confirm_format,
                        name))
                .setCancelable(true)
                .setPositiveButton("Yes", (dialog, which) -> {
                    dialog.dismiss();
                    SLAgentCircuit circuit = userManager
                            .getActiveAgentCircuit();
                    if (circuit != null) {
                        new TeleportProgressDialog(activity,
                                userManager,
                                R.string.teleporting_progress_message)
                                .show();
                        circuit.TeleportToGlobalPosition(pos);
                    }
                })
                .setNegativeButton("No", null)
                .show();
    }

    private void scheduleActionTimeout(Runnable runnable) {
        if (this.actionHandler == null) {
            this.actionHandler =
                    new Handler(Looper.getMainLooper());
        }
        this.actionHandler.postDelayed(runnable, 15000L);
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
