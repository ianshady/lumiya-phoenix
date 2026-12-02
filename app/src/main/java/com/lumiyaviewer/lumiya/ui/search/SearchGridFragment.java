package com.lumiyaviewer.lumiya.ui.search;

import android.content.Context;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.core.app.NotificationCompat;
import androidx.fragment.app.FragmentActivity;
import com.lumiyaviewer.lumiya.dao.SearchGridResult;
import com.lumiyaviewer.lumiya.databinding.SearchFragmentBinding;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.react.SubscriptionData;
import com.lumiyaviewer.lumiya.react.SubscriptionPool;
import com.lumiyaviewer.lumiya.react.UIThreadExecutor;
import com.lumiyaviewer.lumiya.slproto.modules.search.SearchGridQuery;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.chat.profiles.GroupProfileFragment;
import com.lumiyaviewer.lumiya.ui.chat.profiles.UserProfileFragment;
import com.lumiyaviewer.lumiya.ui.common.ActivityUtils;
import com.lumiyaviewer.lumiya.ui.common.ChatterReloadableFragment;
import com.lumiyaviewer.lumiya.ui.common.DetailsActivity;
import com.lumiyaviewer.lumiya.ui.common.FragmentWithTitle;
import com.lumiyaviewer.lumiya.ui.common.LoadingLayout;
import com.lumiyaviewer.lumiya.ui.common.loadmon.Loadable;
import com.lumiyaviewer.lumiya.ui.common.loadmon.LoadableMonitor;
import de.greenrobot.dao.query.LazyList;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: SearchGridFragment.kt */
/* JADX INFO: loaded from: classes12.dex */
@Metadata(d1 = {"\u0000l\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0016\u0018\u0000 %2\u00020\u00012\u00020\u00022\u00020\u0003:\u0001%B\u0005¢\u0006\u0002\u0010\u0004J\b\u0010\u0010\u001a\u00020\u0011H\u0002J$\u0010\u0012\u001a\u00020\u00132\u0006\u0010\u0014\u001a\u00020\u00152\b\u0010\u0016\u001a\u0004\u0018\u00010\u00172\b\u0010\u0018\u001a\u0004\u0018\u00010\u0019H\u0016J\b\u0010\u001a\u001a\u00020\u0011H\u0016J\b\u0010\u001b\u001a\u00020\u0011H\u0016J\b\u0010\u001c\u001a\u00020\u0011H\u0016J\u0010\u0010\u001d\u001a\u00020\u00112\u0006\u0010\u001e\u001a\u00020\u000fH\u0016J\u001a\u0010\u001f\u001a\u00020 2\u0006\u0010!\u001a\u00020\"2\b\u0010#\u001a\u0004\u0018\u00010$H\u0016R\u0010\u0010\u0005\u001a\u0004\u0018\u00010\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0007\u001a\u0004\u0018\u00010\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R \u0010\u000b\u001a\u0014\u0012\u0004\u0012\u00020\r\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u000f0\u000e0\fX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006&"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/search/SearchGridFragment;", "Lcom/lumiyaviewer/lumiya/ui/common/FragmentWithTitle;", "Lcom/lumiyaviewer/lumiya/ui/common/loadmon/LoadableMonitor$OnLoadableDataChangedListener;", "Lcom/lumiyaviewer/lumiya/ui/search/SearchGridAdapter$OnSearchResultClickListener;", "()V", "adapter", "Lcom/lumiyaviewer/lumiya/ui/search/SearchGridAdapter;", "binding", "Lcom/lumiyaviewer/lumiya/databinding/SearchFragmentBinding;", "loadableMonitor", "Lcom/lumiyaviewer/lumiya/ui/common/loadmon/LoadableMonitor;", "searchResults", "Lcom/lumiyaviewer/lumiya/react/SubscriptionData;", "Lcom/lumiyaviewer/lumiya/slproto/modules/search/SearchGridQuery;", "Lde/greenrobot/dao/query/LazyList;", "Lcom/lumiyaviewer/lumiya/dao/SearchGridResult;", "beginSearch", "", "onCreateView", "Landroid/view/View;", "inflater", "Landroid/view/LayoutInflater;", "container", "Landroid/view/ViewGroup;", "state", "Landroid/os/Bundle;", "onDestroyView", "onLoadableDataChanged", "onSearchButtonClicked", "onSearchResultClicked", "result", "onSearchTextAction", "", "actionId", "", NotificationCompat.CATEGORY_EVENT, "Landroid/view/KeyEvent;", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SearchGridFragment extends FragmentWithTitle implements LoadableMonitor.OnLoadableDataChangedListener, SearchGridAdapter.OnSearchResultClickListener {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private SearchGridAdapter adapter;
    private SearchFragmentBinding binding;
    private final SubscriptionData<SearchGridQuery, LazyList<SearchGridResult>> searchResults = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), null, null, 6, null);
    private final LoadableMonitor loadableMonitor = new LoadableMonitor(this.searchResults).withDataChangedListener(this);

    /* JADX INFO: compiled from: SearchGridFragment.kt */
    @Metadata(k = 3, mv = {1, 9, 0}, xi = 48)
    public /* synthetic */ class WhenMappings {
        public static final /* synthetic */ int[] $EnumSwitchMapping$0;

        static {
            int[] iArr = new int[SearchGridQuery.SearchType.values().length];
            try {
                iArr[SearchGridQuery.SearchType.Groups.ordinal()] = 1;
            } catch (NoSuchFieldError e) {
            }
            try {
                iArr[SearchGridQuery.SearchType.People.ordinal()] = 2;
            } catch (NoSuchFieldError e2) {
            }
            try {
                iArr[SearchGridQuery.SearchType.Places.ordinal()] = 3;
            } catch (NoSuchFieldError e3) {
            }
            $EnumSwitchMapping$0 = iArr;
        }
    }

    @JvmStatic
    public static final SearchGridFragment newInstance(UUID uuid) {
        return INSTANCE.newInstance(uuid);
    }

    private final void beginSearch() {
        SearchFragmentBinding currentBinding;
        SearchGridQuery.SearchType searchType;
        UserManager userManager = ActivityUtils.getUserManager(getArguments());
        if (userManager == null || (currentBinding = this.binding) == null) {
            return;
        }
        String searchText = StringsKt.trim((CharSequence) currentBinding.searchString.getText().toString()).toString();
        if (searchText.length() == 0) {
            return;
        }
        SearchGridAdapter searchGridAdapter = this.adapter;
        if (searchGridAdapter != null) {
            searchGridAdapter.setLoading(true);
        }
        switch (currentBinding.radiogroupSearchType.getCheckedRadioButtonId()) {
            case R.id.radio_groups /* com.lumiyaviewer.lumiya.R.id.radio_groups */:
                searchType = SearchGridQuery.SearchType.Groups;
                break;
            case R.id.radio_people /* com.lumiyaviewer.lumiya.R.id.radio_people */:
            default:
                searchType = SearchGridQuery.SearchType.People;
                break;
            case R.id.radio_places /* com.lumiyaviewer.lumiya.R.id.radio_places */:
                searchType = SearchGridQuery.SearchType.Places;
                break;
        }
        SubscriptionData<SearchGridQuery, LazyList<SearchGridResult>> subscriptionData = this.searchResults;
        SubscriptionPool<SearchGridQuery, LazyList<SearchGridResult>> subscriptionPoolSearchResults = userManager.getSearchManager().searchResults();
        SearchGridQuery.Companion companion = SearchGridQuery.INSTANCE;
        UUID uuidRandomUUID = UUID.randomUUID();
        Intrinsics.checkNotNullExpressionValue(uuidRandomUUID, "randomUUID(...)");
        subscriptionData.subscribe(subscriptionPoolSearchResults, companion.create(uuidRandomUUID, searchText, searchType));
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle state) {
        Intrinsics.checkNotNullParameter(inflater, "inflater");
        super.onCreateView(inflater, container, state);
        SearchFragmentBinding currentBinding = SearchFragmentBinding.inflate(inflater, container, false);
        Intrinsics.checkNotNullExpressionValue(currentBinding, "inflate(...)");
        UUID agentId = ActivityUtils.getActiveAgentID(getArguments());
        if (agentId == null) {
            throw new IllegalStateException("SearchGridFragment requires an active agent ID".toString());
        }
        this.binding = currentBinding;
        Context context = inflater.getContext();
        Intrinsics.checkNotNullExpressionValue(context, "getContext(...)");
        this.adapter = new SearchGridAdapter(context, agentId, this);
        currentBinding.searchResultsList.setAdapter(this.adapter);
        setTitle(getString(R.string.search), null);
        currentBinding.searchString.setOnEditorActionListener(new TextView.OnEditorActionListener() { // from class: com.lumiyaviewer.lumiya.ui.search.SearchGridFragment$$ExternalSyntheticLambda0
            @Override // android.widget.TextView.OnEditorActionListener
            public final boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                return SearchGridFragment.onCreateView$lambda$0(SearchGridFragment.this, textView, i, keyEvent);
            }
        });
        currentBinding.startSearchButton.setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.search.SearchGridFragment$$ExternalSyntheticLambda1
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                SearchGridFragment.onCreateView$lambda$1(SearchGridFragment.this, view);
            }
        });
        this.searchResults.addLoadableStatusListener(new Loadable.LoadableStatusListener() { // from class: com.lumiyaviewer.lumiya.ui.search.SearchGridFragment$$ExternalSyntheticLambda2
            @Override // com.lumiyaviewer.lumiya.ui.common.loadmon.Loadable.LoadableStatusListener
            public final void onLoadableStatusChange(Loadable loadable, Loadable.Status status) {
                SearchGridFragment.onCreateView$lambda$2(SearchGridFragment.this, loadable, status);
            }
        });
        this.loadableMonitor.setLoadingLayout((LoadingLayout) currentBinding.getRoot().findViewById(R.id.loading_layout), getString(R.string.enter_text_to_search), getString(R.string.search_fail));
        LinearLayout root = currentBinding.getRoot();
        Intrinsics.checkNotNullExpressionValue(root, "getRoot(...)");
        return root;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final boolean onCreateView$lambda$0(SearchGridFragment this$0, TextView textView, int actionId, KeyEvent event) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        return this$0.onSearchTextAction(actionId, event);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreateView$lambda$1(SearchGridFragment this$0, View it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.onSearchButtonClicked();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreateView$lambda$2(SearchGridFragment this$0, Loadable loadable, Loadable.Status status) {
        SearchGridAdapter searchGridAdapter;
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(loadable, "<anonymous parameter 0>");
        Intrinsics.checkNotNullParameter(status, "status");
        if ((status == Loadable.Status.Error || status == Loadable.Status.Idle) && (searchGridAdapter = this$0.adapter) != null) {
            searchGridAdapter.setLoading(false);
        }
    }

    @Override // androidx.fragment.app.Fragment
    public void onDestroyView() {
        this.adapter = null;
        this.binding = null;
        super.onDestroyView();
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.loadmon.LoadableMonitor.OnLoadableDataChangedListener
    public void onLoadableDataChanged() {
        LazyList<SearchGridResult> data = this.searchResults.getData();
        if (data != null) {
            SearchGridAdapter searchGridAdapter = this.adapter;
            if (searchGridAdapter != null) {
                searchGridAdapter.setData(data);
            }
            this.loadableMonitor.setEmptyMessage(data.size() == 0, getString(R.string.nothing_found));
            return;
        }
        SearchGridAdapter searchGridAdapter2 = this.adapter;
        if (searchGridAdapter2 != null) {
            searchGridAdapter2.setLoading(false);
        }
    }

    public void onSearchButtonClicked() {
        beginSearch();
    }

    @Override // com.lumiyaviewer.lumiya.ui.search.SearchGridAdapter.OnSearchResultClickListener
    public void onSearchResultClicked(SearchGridResult result) {
        FragmentActivity currentActivity;
        UUID itemId;
        Intrinsics.checkNotNullParameter(result, "result");
        UUID agentId = ActivityUtils.getActiveAgentID(getArguments());
        if (agentId == null || (currentActivity = getActivity()) == null || (itemId = result.getItemUUID()) == null) {
            return;
        }
        switch (WhenMappings.$EnumSwitchMapping$0[SearchGridQuery.SearchType.values()[result.getItemType()].ordinal()]) {
            case 1:
                DetailsActivity.INSTANCE.showEmbeddedDetails(currentActivity, GroupProfileFragment.class, ChatterReloadableFragment.INSTANCE.makeSelection(ChatterID.INSTANCE.getGroupChatterID(agentId, itemId)));
                break;
            case 2:
                DetailsActivity.INSTANCE.showEmbeddedDetails(currentActivity, UserProfileFragment.class, UserProfileFragment.INSTANCE.makeSelection(ChatterID.INSTANCE.getUserChatterID(agentId, itemId)));
                break;
            case 3:
                DetailsActivity.INSTANCE.showEmbeddedDetails(currentActivity, ParcelInfoFragment.class, ParcelInfoFragment.INSTANCE.makeSelection(agentId, itemId));
                break;
        }
    }

    public boolean onSearchTextAction(int actionId, KeyEvent event) {
        if (actionId != 3 && (event == null || event.getAction() != 0 || event.getKeyCode() != 66)) {
            return false;
        }
        beginSearch();
        return true;
    }

    /* JADX INFO: compiled from: SearchGridFragment.kt */
    @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0010\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u0006H\u0007¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/search/SearchGridFragment$Companion;", "", "()V", "newInstance", "Lcom/lumiyaviewer/lumiya/ui/search/SearchGridFragment;", "agentId", "Ljava/util/UUID;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final SearchGridFragment newInstance(UUID agentId) {
            Intrinsics.checkNotNullParameter(agentId, "agentId");
            SearchGridFragment $this$newInstance_u24lambda_u241 = new SearchGridFragment();
            Bundle it = new Bundle();
            ActivityUtils.setActiveAgentID(it, agentId);
            $this$newInstance_u24lambda_u241.setArguments(it);
            return $this$newInstance_u24lambda_u241;
        }
    }
}
