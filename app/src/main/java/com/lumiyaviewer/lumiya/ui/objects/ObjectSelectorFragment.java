package com.lumiyaviewer.lumiya.ui.objects;

import android.content.Context;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.ExpandableListAdapter;
import android.widget.ExpandableListView;
import android.widget.FrameLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import androidx.appcompat.widget.SearchView;
import androidx.core.view.MenuItemCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.UnmodifiableIterator;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.react.Subscription;
import com.lumiyaviewer.lumiya.react.SubscriptionSingleKey;
import com.lumiyaviewer.lumiya.react.UIThreadExecutor;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.SLGridConnection;
import com.lumiyaviewer.lumiya.slproto.modules.SLModules;
import com.lumiyaviewer.lumiya.slproto.objects.SLAvatarObjectDisplayInfo;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectDisplayInfo;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectFilterInfo;
import com.lumiyaviewer.lumiya.slproto.objects.SLPrimObjectDisplayInfoWithChildren;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.manager.ObjectsManager;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.chat.profiles.UserProfileFragment;
import com.lumiyaviewer.lumiya.ui.common.ActivityUtils;
import com.lumiyaviewer.lumiya.ui.common.ButteryProgressBar;
import com.lumiyaviewer.lumiya.ui.common.DetailsActivity;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ObjectSelectorFragment.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000¸\u0001\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0003\n\u0002\u0010\u0003\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\t\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\b\u0003\b\u0016\u0018\u0000 D2\u00020\u00012\u00020\u00022\u00020\u00032\u00020\u00042\u00020\u0005:\u0001DB\u0005¢\u0006\u0002\u0010\u0006J\b\u0010\u0013\u001a\u00020\bH\u0002J\n\u0010\u0014\u001a\u0004\u0018\u00010\u0015H\u0002J\u0010\u0010\u0016\u001a\u00020\u00172\u0006\u0010\u0018\u001a\u00020\u000bH\u0002J\u0010\u0010\u0019\u001a\u00020\u00172\u0006\u0010\u001a\u001a\u00020\u001bH\u0002J\u0018\u0010\u001c\u001a\u00020\u00172\u0006\u0010\u001d\u001a\u00020\u001e2\u0006\u0010\u001f\u001a\u00020 H\u0016J0\u0010!\u001a\u00020 2\u0006\u0010\"\u001a\u00020#2\u0006\u0010$\u001a\u00020%2\u0006\u0010&\u001a\u00020'2\u0006\u0010(\u001a\u00020'2\u0006\u0010)\u001a\u00020*H\u0016J\u0012\u0010+\u001a\u00020\u00172\b\u0010,\u001a\u0004\u0018\u00010-H\u0016J\u0018\u0010.\u001a\u00020\u00172\u0006\u0010/\u001a\u0002002\u0006\u00101\u001a\u000202H\u0016J&\u00103\u001a\u0004\u0018\u00010%2\u0006\u00104\u001a\u0002052\b\u00106\u001a\u0004\u0018\u0001072\b\u0010,\u001a\u0004\u0018\u00010-H\u0016J(\u00108\u001a\u00020 2\u0006\u0010\"\u001a\u00020#2\u0006\u0010$\u001a\u00020%2\u0006\u0010&\u001a\u00020'2\u0006\u0010)\u001a\u00020*H\u0016J \u00109\u001a\u00020\u00172\u0006\u0010:\u001a\u00020;2\u0006\u0010&\u001a\u00020'2\u0006\u0010\u001f\u001a\u00020 H\u0016J\b\u0010<\u001a\u00020\u0017H\u0016J\u0010\u0010=\u001a\u00020\u00172\u0006\u0010:\u001a\u00020;H\u0016J\b\u0010>\u001a\u00020\u0017H\u0016J\u0010\u0010?\u001a\u00020\u00172\u0006\u0010:\u001a\u00020;H\u0016J\u0010\u0010@\u001a\u00020\u00172\u0006\u0010A\u001a\u00020BH\u0002J\u0006\u0010C\u001a\u00020\u0017R\u000e\u0010\u0007\u001a\u00020\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\t\u001a\b\u0012\u0004\u0012\u00020\u000b0\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\rX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u000e\u001a\u0004\u0018\u00010\u000fX\u0082\u000e¢\u0006\u0002\n\u0000R\u001c\u0010\u0010\u001a\u0010\u0012\u0004\u0012\u00020\u0012\u0012\u0004\u0012\u00020\u000b\u0018\u00010\u0011X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006E"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/objects/ObjectSelectorFragment;", "Landroidx/fragment/app/Fragment;", "Landroid/widget/SeekBar$OnSeekBarChangeListener;", "Landroid/widget/CompoundButton$OnCheckedChangeListener;", "Landroid/widget/ExpandableListView$OnGroupClickListener;", "Landroid/widget/ExpandableListView$OnChildClickListener;", "()V", "filterInfo", "Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectFilterInfo;", "onObjectListData", "Lcom/lumiyaviewer/lumiya/react/Subscription$OnData;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/ObjectsManager$ObjectDisplayList;", "onObjectListError", "Lcom/lumiyaviewer/lumiya/react/Subscription$OnError;", "searchView", "Landroidx/appcompat/widget/SearchView;", "subscription", "Lcom/lumiyaviewer/lumiya/react/Subscription;", "Lcom/lumiyaviewer/lumiya/react/SubscriptionSingleKey;", "getFilter", "getUserManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "handleObjectListData", "", "objectDisplayList", "handleObjectListError", "th", "", "onCheckedChanged", "compoundButton", "Landroid/widget/CompoundButton;", "z", "", "onChildClick", "expandableListView", "Landroid/widget/ExpandableListView;", "view", "Landroid/view/View;", "i", "", "i2", "j", "", "onCreate", "bundle", "Landroid/os/Bundle;", "onCreateOptionsMenu", "menu", "Landroid/view/Menu;", "menuInflater", "Landroid/view/MenuInflater;", "onCreateView", "layoutInflater", "Landroid/view/LayoutInflater;", "viewGroup", "Landroid/view/ViewGroup;", "onGroupClick", "onProgressChanged", "seekBar", "Landroid/widget/SeekBar;", "onStart", "onStartTrackingTouch", "onStop", "onStopTrackingTouch", "showObjectDetails", "sLObjectDisplayInfo", "Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectDisplayInfo;", "updateFilter", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class ObjectSelectorFragment extends Fragment implements SeekBar.OnSeekBarChangeListener, CompoundButton.OnCheckedChangeListener, ExpandableListView.OnGroupClickListener, ExpandableListView.OnChildClickListener {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final int MAX_FILTER_DISTANCE = 256;
    private static final int PROGRESS_BAR_SIZE_DIP = 4;
    private SearchView searchView;
    private Subscription<SubscriptionSingleKey, ObjectsManager.ObjectDisplayList> subscription;
    private SLObjectFilterInfo filterInfo = SLObjectFilterInfo.INSTANCE.create();
    private final Subscription.OnError onObjectListError = new Subscription.OnError() { // from class: com.lumiyaviewer.lumiya.ui.objects.ObjectSelectorFragment$$ExternalSyntheticLambda0
        @Override // com.lumiyaviewer.lumiya.react.Subscription.OnError
        public final void onError(Throwable th) {
            ObjectSelectorFragment.onObjectListError$lambda$0(ObjectSelectorFragment.this, th);
        }
    };
    private final Subscription.OnData<ObjectsManager.ObjectDisplayList> onObjectListData = new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.ui.objects.ObjectSelectorFragment$$ExternalSyntheticLambda1
        @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
        public final void onData(Object obj) {
            ObjectSelectorFragment.onObjectListData$lambda$1(ObjectSelectorFragment.this, (ObjectsManager.ObjectDisplayList) obj);
        }
    };

    @JvmStatic
    public static final ObjectSelectorFragment newInstance(Bundle bundle) {
        return INSTANCE.newInstance(bundle);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onObjectListError$lambda$0(ObjectSelectorFragment this$0, Throwable th) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(th, "th");
        this$0.handleObjectListError(th);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onObjectListData$lambda$1(ObjectSelectorFragment this$0, ObjectsManager.ObjectDisplayList objectDisplayList) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(objectDisplayList, "objectDisplayList");
        this$0.handleObjectListData(objectDisplayList);
    }

    private final SLObjectFilterInfo getFilter() {
        View view = getView();
        if (view != null && view.findViewById(R.id.filterPanel).getVisibility() == 0) {
            float progress = ((SeekBar) view.findViewById(R.id.objectListSeekBar)).getProgress();
            SLObjectFilterInfo.Companion companion = SLObjectFilterInfo.INSTANCE;
            SearchView searchView = this.searchView;
            Intrinsics.checkNotNull(searchView);
            return companion.create(searchView.getQuery().toString(), ((CheckBox) view.findViewById(R.id.includeAttachments)).isChecked(), ((CheckBox) view.findViewById(R.id.includeStubs)).isChecked(), ((CheckBox) view.findViewById(R.id.includeNonTouchable)).isChecked(), progress >= 1.0f ? progress : 1.0f);
        }
        return SLObjectFilterInfo.INSTANCE.create();
    }

    private final UserManager getUserManager() {
        return ActivityUtils.getUserManager(getArguments());
    }

    private final void showObjectDetails(SLObjectDisplayInfo sLObjectDisplayInfo) {
        UUID activeAgentID = ActivityUtils.getActiveAgentID(getArguments());
        if (activeAgentID != null) {
            if (!(sLObjectDisplayInfo instanceof SLAvatarObjectDisplayInfo)) {
                DetailsActivity.INSTANCE.showDetails(getActivity(), ObjectListNewActivity.ObjectDetailsActivityFactory.INSTANCE.getInstance(), ObjectDetailsFragment.INSTANCE.makeSelection(activeAgentID, sLObjectDisplayInfo.localID));
                return;
            }
            FragmentActivity act = getActivity();
            if (act != null) {
                DetailsActivity.INSTANCE.showEmbeddedDetails(act, UserProfileFragment.class, UserProfileFragment.INSTANCE.makeSelection(ChatterID.INSTANCE.getUserChatterID(activeAgentID, ((SLAvatarObjectDisplayInfo) sLObjectDisplayInfo).uuid)));
            }
        }
    }

    public final void updateFilter() {
        SLAgentCircuit activeAgentCircuit;
        SLModules modules;
        SLObjectFilterInfo filter = getFilter();
        if (Intrinsics.areEqual(filter, this.filterInfo)) {
            return;
        }
        this.filterInfo = filter;
        UserManager userManager = getUserManager();
        if (userManager != null) {
            userManager.getObjectsManager().setFilter(this.filterInfo);
            if ((this.filterInfo.getRange() == 0.0f) || (activeAgentCircuit = userManager.getActiveAgentCircuit()) == null || (modules = activeAgentCircuit.getModules()) == null) {
                return;
            }
            modules.getDrawDistance().setObjectSelectRange(this.filterInfo.getRange());
        }
    }

    private final void handleObjectListError(Throwable th) {
        View view;
        if ((th instanceof SLGridConnection.NotConnectedException) && (view = getView()) != null) {
            View findViewById = view.findViewById(R.id.object_progress_bar);
            if (findViewById != null) {
                findViewById.setVisibility(8);
            }
            view.findViewById(R.id.empty_object_list_progress).setVisibility(8);
            ((TextView) view.findViewById(R.id.empty_object_list_message)).setText(R.string.object_list_not_connected);
            view.findViewById(R.id.empty_object_list).setVisibility(0);
            view.findViewById(R.id.objectListView).setVisibility(8);
        }
    }

    private final void handleObjectListData(ObjectsManager.ObjectDisplayList objectDisplayList) {
        ImmutableList<SLObjectDisplayInfo> immutableList = objectDisplayList.objects;
        View view = getView();
        if (view != null) {
            View findViewById = view.findViewById(R.id.object_progress_bar);
            if (findViewById != null) {
                findViewById.setVisibility(objectDisplayList.isLoading ? 0 : 8);
            }
            view.findViewById(R.id.empty_object_list_progress).setVisibility(objectDisplayList.isLoading ? 0 : 8);
            ((TextView) view.findViewById(R.id.empty_object_list_message)).setText(objectDisplayList.isLoading ? R.string.object_list_loading : R.string.object_list_result_empty);
            view.findViewById(R.id.empty_object_list).setVisibility(immutableList.isEmpty() ? 0 : 8);
            view.findViewById(R.id.objectListView).setVisibility(immutableList.isEmpty() ? 8 : 0);
            ExpandableListView expandableListView = (ExpandableListView) view.findViewById(R.id.objectListView);
            ExpandableListAdapter expandableListAdapter = expandableListView.getExpandableListAdapter();
            if (expandableListAdapter instanceof ObjectListAdapter) {
                HashSet hashSet = new HashSet();
                UnmodifiableIterator<SLObjectDisplayInfo> it = ((ObjectListAdapter) expandableListAdapter).getData().iterator();
                while (it.hasNext()) {
                    SLObjectDisplayInfo sLObjectDisplayInfo = it.next();
                    if ((sLObjectDisplayInfo instanceof SLPrimObjectDisplayInfoWithChildren) && !((SLPrimObjectDisplayInfoWithChildren) sLObjectDisplayInfo).isImplicitlyAdded()) {
                        hashSet.add(Integer.valueOf(sLObjectDisplayInfo.localID));
                    }
                }
                ArrayList<Integer> arrayList = new ArrayList();
                int size = immutableList.size();
                for (int i = 0; i < size; i++) {
                    SLObjectDisplayInfo sLObjectDisplayInfo2 = immutableList.get(i);
                    if ((sLObjectDisplayInfo2 instanceof SLPrimObjectDisplayInfoWithChildren) && ((SLPrimObjectDisplayInfoWithChildren) sLObjectDisplayInfo2).isImplicitlyAdded() && !hashSet.contains(Integer.valueOf(sLObjectDisplayInfo2.localID))) {
                        arrayList.add(Integer.valueOf(i));
                    }
                }
                ((ObjectListAdapter) expandableListAdapter).setData(immutableList);
                for (Integer index : arrayList) {
                    Intrinsics.checkNotNull(index);
                    expandableListView.expandGroup(index.intValue());
                }
            }
        }
    }

    @Override // android.widget.CompoundButton.OnCheckedChangeListener
    public void onCheckedChanged(CompoundButton compoundButton, boolean z) {
        Intrinsics.checkNotNullParameter(compoundButton, "compoundButton");
        updateFilter();
    }

    @Override // android.widget.ExpandableListView.OnChildClickListener
    public boolean onChildClick(ExpandableListView expandableListView, View view, int i, int i2, long j) {
        SLObjectDisplayInfo child;
        Intrinsics.checkNotNullParameter(expandableListView, "expandableListView");
        Intrinsics.checkNotNullParameter(view, "view");
        ExpandableListAdapter expandableListAdapter = expandableListView.getExpandableListAdapter();
        if (!(expandableListAdapter instanceof ObjectListAdapter) || (child = ((ObjectListAdapter) expandableListAdapter).getChild(i, i2)) == null) {
            return true;
        }
        showObjectDetails(child);
        return true;
    }

    @Override // androidx.fragment.app.Fragment
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setHasOptionsMenu(true);
    }

    @Override // androidx.fragment.app.Fragment
    public void onCreateOptionsMenu(Menu menu, MenuInflater menuInflater) {
        Intrinsics.checkNotNullParameter(menu, "menu");
        Intrinsics.checkNotNullParameter(menuInflater, "menuInflater");
        super.onCreateOptionsMenu(menu, menuInflater);
        menuInflater.inflate(R.menu.menu_object_selector, menu);
        View actionView = MenuItemCompat.getActionView(menu.findItem(R.id.action_search));
        Intrinsics.checkNotNull(actionView, "null cannot be cast to non-null type androidx.appcompat.widget.SearchView");
        this.searchView = (SearchView) actionView;
        SearchView searchView = this.searchView;
        Intrinsics.checkNotNull(searchView);
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() { // from class: com.lumiyaviewer.lumiya.ui.objects.ObjectSelectorFragment.onCreateOptionsMenu.1
            @Override // androidx.appcompat.widget.SearchView.OnQueryTextListener
            public boolean onQueryTextChange(String str) {
                Intrinsics.checkNotNullParameter(str, "str");
                Debug.Printf("searchview: textchange", new Object[0]);
                ObjectSelectorFragment.this.updateFilter();
                return true;
            }

            @Override // androidx.appcompat.widget.SearchView.OnQueryTextListener
            public boolean onQueryTextSubmit(String str) {
                Intrinsics.checkNotNullParameter(str, "str");
                return true;
            }
        });
        MenuItemCompat.setOnActionExpandListener(menu.findItem(R.id.action_search), new MenuItemCompat.OnActionExpandListener() { // from class: com.lumiyaviewer.lumiya.ui.objects.ObjectSelectorFragment.onCreateOptionsMenu.2
            @Override // androidx.core.view.MenuItemCompat.OnActionExpandListener
            public boolean onMenuItemActionCollapse(MenuItem menuItem) {
                Intrinsics.checkNotNullParameter(menuItem, "menuItem");
                View view = ObjectSelectorFragment.this.getView();
                if (view != null) {
                    view.findViewById(R.id.filterPanel).setVisibility(8);
                    Animation animation = view.findViewById(R.id.filterPanel).getAnimation();
                    if (animation != null) {
                        animation.cancel();
                    }
                }
                ObjectSelectorFragment.this.updateFilter();
                return true;
            }

            @Override // androidx.core.view.MenuItemCompat.OnActionExpandListener
            public boolean onMenuItemActionExpand(MenuItem menuItem) {
                Intrinsics.checkNotNullParameter(menuItem, "menuItem");
                View view = ObjectSelectorFragment.this.getView();
                if (view != null) {
                    view.findViewById(R.id.filterPanel).setVisibility(0);
                    view.findViewById(R.id.filterPanel).startAnimation(AnimationUtils.loadAnimation(ObjectSelectorFragment.this.getContext(), R.anim.slide_from_above));
                }
                ObjectSelectorFragment.this.updateFilter();
                return true;
            }
        });
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        Intrinsics.checkNotNullParameter(layoutInflater, "layoutInflater");
        super.onCreateView(layoutInflater, viewGroup, bundle);
        View inflate = layoutInflater.inflate(R.layout.object_list, viewGroup, false);
        ExpandableListView expandableListView = (ExpandableListView) inflate.findViewById(R.id.objectListView);
        Context context = layoutInflater.getContext();
        Intrinsics.checkNotNullExpressionValue(context, "getContext(...)");
        expandableListView.setAdapter(new ObjectListAdapter(context));
        ((ExpandableListView) inflate.findViewById(R.id.objectListView)).setOnGroupClickListener(this);
        ((ExpandableListView) inflate.findViewById(R.id.objectListView)).setOnChildClickListener(this);
        ((SeekBar) inflate.findViewById(R.id.objectListSeekBar)).setMax(256);
        ((SeekBar) inflate.findViewById(R.id.objectListSeekBar)).setOnSeekBarChangeListener(this);
        ((CheckBox) inflate.findViewById(R.id.includeAttachments)).setOnCheckedChangeListener(this);
        ((CheckBox) inflate.findViewById(R.id.includeStubs)).setOnCheckedChangeListener(this);
        ((CheckBox) inflate.findViewById(R.id.includeNonTouchable)).setOnCheckedChangeListener(this);
        Context context2 = layoutInflater.getContext();
        Intrinsics.checkNotNullExpressionValue(context2, "getContext(...)");
        ButteryProgressBar butteryProgressBar = new ButteryProgressBar(context2, null, 2, null);
        butteryProgressBar.setId(R.id.object_progress_bar);
        ((FrameLayout) inflate.findViewById(R.id.object_list_root_layout)).addView(butteryProgressBar, new FrameLayout.LayoutParams(-1, (int) TypedValue.applyDimension(1, 4.0f, layoutInflater.getContext().getResources().getDisplayMetrics())));
        return inflate;
    }

    @Override // android.widget.ExpandableListView.OnGroupClickListener
    public boolean onGroupClick(ExpandableListView expandableListView, View view, int i, long j) {
        SLObjectDisplayInfo group;
        Intrinsics.checkNotNullParameter(expandableListView, "expandableListView");
        Intrinsics.checkNotNullParameter(view, "view");
        Debug.Printf("displayObjects: onGroupClick: view %s id %d", view, Integer.valueOf(view.getId()));
        ExpandableListAdapter expandableListAdapter = expandableListView.getExpandableListAdapter();
        if ((expandableListAdapter instanceof ObjectListAdapter) && (group = ((ObjectListAdapter) expandableListAdapter).getGroup(i)) != null) {
            showObjectDetails(group);
            return true;
        }
        return true;
    }

    @Override // android.widget.SeekBar.OnSeekBarChangeListener
    public void onProgressChanged(SeekBar seekBar, int i, boolean z) {
        Intrinsics.checkNotNullParameter(seekBar, "seekBar");
        View view = getView();
        if (view != null) {
            ((TextView) view.findViewById(R.id.objectListRangeDisplay)).setText(getString(R.string.object_range_format, Integer.valueOf(i)));
            if (z) {
                updateFilter();
            }
        }
    }

    @Override // androidx.fragment.app.Fragment
    public void onStart() {
        SLModules modules;
        int i = 256;
        super.onStart();
        UserManager userManager = getUserManager();
        if (userManager != null) {
            userManager.getObjectsManager().setFilter(this.filterInfo);
            this.subscription = userManager.getObjectsManager().getObjectDisplayList().subscribe(SubscriptionSingleKey.Value, UIThreadExecutor.INSTANCE.getInstance(), this.onObjectListData, this.onObjectListError);
            SLAgentCircuit activeAgentCircuit = userManager.getActiveAgentCircuit();
            if (activeAgentCircuit == null || (modules = activeAgentCircuit.getModules()) == null) {
                return;
            }
            modules.getDrawDistance().EnableObjectSelect();
            View view = getView();
            if (view != null) {
                int objectSelectRange = (int) modules.getDrawDistance().getObjectSelectRange();
                if (objectSelectRange < 1) {
                    i = 1;
                } else if (objectSelectRange <= 256) {
                    i = objectSelectRange;
                }
                ((SeekBar) view.findViewById(R.id.objectListSeekBar)).setProgress(i);
            }
        }
    }

    @Override // android.widget.SeekBar.OnSeekBarChangeListener
    public void onStartTrackingTouch(SeekBar seekBar) {
        Intrinsics.checkNotNullParameter(seekBar, "seekBar");
    }

    @Override // androidx.fragment.app.Fragment
    public void onStop() {
        SLAgentCircuit activeAgentCircuit;
        SLModules modules;
        if (this.subscription != null) {
            Subscription<SubscriptionSingleKey, ObjectsManager.ObjectDisplayList> subscription = this.subscription;
            Intrinsics.checkNotNull(subscription);
            subscription.unsubscribe();
            this.subscription = null;
        }
        UserManager userManager = getUserManager();
        if (userManager != null && (activeAgentCircuit = userManager.getActiveAgentCircuit()) != null && (modules = activeAgentCircuit.getModules()) != null) {
            modules.getDrawDistance().DisableObjectSelect();
        }
        super.onStop();
    }

    @Override // android.widget.SeekBar.OnSeekBarChangeListener
    public void onStopTrackingTouch(SeekBar seekBar) {
        Intrinsics.checkNotNullParameter(seekBar, "seekBar");
    }

    /* JADX INFO: compiled from: ObjectSelectorFragment.kt */
    @Metadata(d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0010\u0010\u0006\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\tH\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000¨\u0006\n"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/objects/ObjectSelectorFragment$Companion;", "", "()V", "MAX_FILTER_DISTANCE", "", "PROGRESS_BAR_SIZE_DIP", "newInstance", "Lcom/lumiyaviewer/lumiya/ui/objects/ObjectSelectorFragment;", "bundle", "Landroid/os/Bundle;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final ObjectSelectorFragment newInstance(Bundle bundle) {
            Intrinsics.checkNotNullParameter(bundle, "bundle");
            ObjectSelectorFragment objectSelectorFragment = new ObjectSelectorFragment();
            objectSelectorFragment.setArguments(bundle);
            return objectSelectorFragment;
        }
    }
}
