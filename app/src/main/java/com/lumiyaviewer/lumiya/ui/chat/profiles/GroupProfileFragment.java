package com.lumiyaviewer.lumiya.ui.chat.profiles;

import android.content.Intent;
import android.os.Bundle;
import android.os.Parcelable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.activity.result.ActivityResultCaller;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentStatePagerAdapter;
import androidx.viewpager.widget.ViewPager;
import com.google.android.material.tabs.TabLayout;
import com.google.common.base.Objects;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.react.SubscriptionData;
import com.lumiyaviewer.lumiya.react.UIThreadExecutor;
import com.lumiyaviewer.lumiya.slproto.modules.groups.AvatarGroupList;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.common.ChatterFragment;
import com.lumiyaviewer.lumiya.ui.common.ChatterReloadableFragment;
import com.lumiyaviewer.lumiya.ui.common.LoadingLayout;
import com.lumiyaviewer.lumiya.ui.common.ReloadableFragment;
import com.lumiyaviewer.lumiya.ui.common.loadmon.LoadableMonitor;
import java.lang.ref.WeakReference;
import java.util.EnumMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: GroupProfileFragment.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000l\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010%\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0007\b\u0016\u0018\u00002\u00020\u00012\u00020\u0002:\u0002%&B\u0005¢\u0006\u0002\u0010\u0003J\u0012\u0010\u0017\u001a\u00020\u00182\b\u0010\u0019\u001a\u0004\u0018\u00010\u001aH\u0016J&\u0010\u001b\u001a\u0004\u0018\u00010\u001c2\u0006\u0010\u001d\u001a\u00020\u001e2\b\u0010\u001f\u001a\u0004\u0018\u00010 2\b\u0010\u0019\u001a\u0004\u0018\u00010\u001aH\u0016J\b\u0010!\u001a\u00020\u0018H\u0016J\u0010\u0010\"\u001a\u00020\u00182\u0006\u0010\u0019\u001a\u00020\u001aH\u0016J\u0012\u0010#\u001a\u00020\u00182\b\u0010$\u001a\u0004\u0018\u00010\u000eH\u0014R \u0010\u0004\u001a\u0014\u0012\u0004\u0012\u00020\u0006\u0012\n\u0012\b\u0012\u0004\u0012\u00020\b0\u00070\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\t\u001a\b\u0018\u00010\nR\u00020\u0000X\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u000b\u001a\b\u0012\u0004\u0012\u00020\u00060\fX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\r\u001a\u0004\u0018\u00010\u000eX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u000f\u001a\u0004\u0018\u00010\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\u0011X\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u0012\u001a\u000e\u0012\u0004\u0012\u00020\u0014\u0012\u0004\u0012\u00020\u00150\u0013X\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u0016\u001a\b\u0012\u0004\u0012\u00020\u00060\fX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006'"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/profiles/GroupProfileFragment;", "Lcom/lumiyaviewer/lumiya/ui/common/ChatterReloadableFragment;", "Lcom/lumiyaviewer/lumiya/ui/common/loadmon/LoadableMonitor$OnLoadableDataChangedListener;", "()V", "activeFragments", "", "Lcom/lumiyaviewer/lumiya/ui/chat/profiles/GroupProfileFragment$ProfileTab;", "Ljava/lang/ref/WeakReference;", "Landroidx/fragment/app/Fragment;", "adapter", "Lcom/lumiyaviewer/lumiya/ui/chat/profiles/GroupProfileFragment$ProfilePagerAdapter;", "generalGroupTabs", "Lcom/google/common/collect/ImmutableList;", "lastSelectedChatterID", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "lastSelectedTab", "loadableMonitor", "Lcom/lumiyaviewer/lumiya/ui/common/loadmon/LoadableMonitor;", "myGroupList", "Lcom/lumiyaviewer/lumiya/react/SubscriptionData;", "Ljava/util/UUID;", "Lcom/lumiyaviewer/lumiya/slproto/modules/groups/AvatarGroupList;", "myGroupTabs", "onCreate", "", "bundle", "Landroid/os/Bundle;", "onCreateView", "Landroid/view/View;", "layoutInflater", "Landroid/view/LayoutInflater;", "viewGroup", "Landroid/view/ViewGroup;", "onLoadableDataChanged", "onSaveInstanceState", "onShowUser", ChatterFragment.CHATTER_ID_KEY, "ProfilePagerAdapter", "ProfileTab", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class GroupProfileFragment extends ChatterReloadableFragment implements LoadableMonitor.OnLoadableDataChangedListener {
    private final Map<ProfileTab, WeakReference<Fragment>> activeFragments = new EnumMap(ProfileTab.class);
    private ProfilePagerAdapter adapter;
    private final ImmutableList<ProfileTab> generalGroupTabs;
    private ChatterID lastSelectedChatterID;
    private ProfileTab lastSelectedTab;
    private final LoadableMonitor loadableMonitor;
    private final SubscriptionData<UUID, AvatarGroupList> myGroupList;
    private final ImmutableList<ProfileTab> myGroupTabs;

    public GroupProfileFragment() {
        ImmutableList<ProfileTab> immutableListOf = ImmutableList.of(ProfileTab.MainProfile, ProfileTab.Members);
        Intrinsics.checkNotNullExpressionValue(immutableListOf, "of(...)");
        this.generalGroupTabs = immutableListOf;
        ImmutableList<ProfileTab> immutableListOf2 = ImmutableList.of(ProfileTab.MainProfile, ProfileTab.Roles, ProfileTab.Members);
        Intrinsics.checkNotNullExpressionValue(immutableListOf2, "of(...)");
        this.myGroupTabs = immutableListOf2;
        this.myGroupList = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), null, null, 6, null);
        this.loadableMonitor = new LoadableMonitor(this.myGroupList).withDataChangedListener(this);
    }

    /* JADX INFO: compiled from: GroupProfileFragment.kt */
    @Metadata(d1 = {"\u0000L\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\r\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\b\u0082\u0004\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J \u0010\b\u001a\u00020\t2\u0006\u0010\n\u001a\u00020\u000b2\u0006\u0010\f\u001a\u00020\r2\u0006\u0010\u000e\u001a\u00020\u000fH\u0016J\b\u0010\u0010\u001a\u00020\rH\u0016J\u0010\u0010\u0011\u001a\u00020\u00122\u0006\u0010\f\u001a\u00020\rH\u0016J\u0012\u0010\u0013\u001a\u0004\u0018\u00010\u00142\u0006\u0010\f\u001a\u00020\rH\u0016J\u000e\u0010\u0015\u001a\n\u0012\u0004\u0012\u00020\u0007\u0018\u00010\u0006J\n\u0010\u0016\u001a\u0004\u0018\u00010\u0017H\u0016J\u0016\u0010\u0018\u001a\u00020\t2\u000e\u0010\u0019\u001a\n\u0012\u0004\u0012\u00020\u0007\u0018\u00010\u0006R\u0016\u0010\u0005\u001a\n\u0012\u0004\u0012\u00020\u0007\u0018\u00010\u0006X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u001a"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/profiles/GroupProfileFragment$ProfilePagerAdapter;", "Landroidx/fragment/app/FragmentStatePagerAdapter;", "fragmentManager", "Landroidx/fragment/app/FragmentManager;", "(Lcom/lumiyaviewer/lumiya/ui/chat/profiles/GroupProfileFragment;Landroidx/fragment/app/FragmentManager;)V", "tabs", "Lcom/google/common/collect/ImmutableList;", "Lcom/lumiyaviewer/lumiya/ui/chat/profiles/GroupProfileFragment$ProfileTab;", "destroyItem", "", "viewGroup", "Landroid/view/ViewGroup;", "i", "", "obj", "", "getCount", "getItem", "Landroidx/fragment/app/Fragment;", "getPageTitle", "", "getTabs", "saveState", "Landroid/os/Parcelable;", "setTabs", "immutableList", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private final class ProfilePagerAdapter extends FragmentStatePagerAdapter {
        private ImmutableList<ProfileTab> tabs;
        final /* synthetic */ GroupProfileFragment this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public ProfilePagerAdapter(GroupProfileFragment this$0, FragmentManager fragmentManager) {
            super(fragmentManager);
            Intrinsics.checkNotNullParameter(fragmentManager, "fragmentManager");
            this.this$0 = this$0;
        }

        @Override // androidx.fragment.app.FragmentStatePagerAdapter, androidx.viewpager.widget.PagerAdapter
        public void destroyItem(ViewGroup viewGroup, int i, Object obj) {
            ProfileTab profileTab;
            Intrinsics.checkNotNullParameter(viewGroup, "viewGroup");
            Intrinsics.checkNotNullParameter(obj, "obj");
            ImmutableList<ProfileTab> immutableList = this.tabs;
            if (immutableList != null && (profileTab = immutableList.get(i)) != null) {
                this.this$0.activeFragments.remove(profileTab);
            }
            super.destroyItem(viewGroup, i, obj);
        }

        @Override // androidx.viewpager.widget.PagerAdapter
        public int getCount() {
            ImmutableList<ProfileTab> immutableList = this.tabs;
            if (immutableList != null) {
                return immutableList.size();
            }
            return 0;
        }

        @Override // androidx.fragment.app.FragmentStatePagerAdapter
        public Fragment getItem(int i) {
            ImmutableList<ProfileTab> immutableList = this.tabs;
            if (immutableList == null) {
                return new Fragment();
            }
            ProfileTab profileTab = immutableList.get(i);
            try {
                Fragment fragment = profileTab.getTabClass().getDeclaredConstructor(new Class[0]).newInstance(new Object[0]);
                fragment.setArguments(ChatterReloadableFragment.INSTANCE.makeSelection(this.this$0.getChatterID()));
                Map map = this.this$0.activeFragments;
                Intrinsics.checkNotNull(profileTab);
                map.put(profileTab, new WeakReference(fragment));
                Intrinsics.checkNotNull(fragment);
                return fragment;
            } catch (ReflectiveOperationException e) {
                return new Fragment();
            }
        }

        @Override // androidx.viewpager.widget.PagerAdapter
        public CharSequence getPageTitle(int i) {
            ImmutableList<ProfileTab> immutableList = this.tabs;
            if (immutableList == null) {
                return null;
            }
            return this.this$0.getString(immutableList.get(i).getTabCaption());
        }

        public final ImmutableList<ProfileTab> getTabs() {
            return this.tabs;
        }

        @Override // androidx.fragment.app.FragmentStatePagerAdapter, androidx.viewpager.widget.PagerAdapter
        public Parcelable saveState() {
            return null;
        }

        public final void setTabs(ImmutableList<ProfileTab> immutableList) {
            if (this.tabs != immutableList) {
                this.tabs = immutableList;
                notifyDataSetChanged();
            }
        }
    }

    /* JADX INFO: compiled from: GroupProfileFragment.kt */
    @Metadata(d1 = {"\u0000\u001c\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\t\b\u0082\u0081\u0002\u0018\u00002\b\u0012\u0004\u0012\u00020\u00000\u0001B\u001f\b\u0002\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u000e\u0010\u0004\u001a\n\u0012\u0006\b\u0001\u0012\u00020\u00060\u0005¢\u0006\u0002\u0010\u0007R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\b\u0010\tR\u0019\u0010\u0004\u001a\n\u0012\u0006\b\u0001\u0012\u00020\u00060\u0005¢\u0006\b\n\u0000\u001a\u0004\b\n\u0010\u000bj\u0002\b\fj\u0002\b\rj\u0002\b\u000e¨\u0006\u000f"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/profiles/GroupProfileFragment$ProfileTab;", "", "tabCaption", "", "tabClass", "Ljava/lang/Class;", "Landroidx/fragment/app/Fragment;", "(Ljava/lang/String;IILjava/lang/Class;)V", "getTabCaption", "()I", "getTabClass", "()Ljava/lang/Class;", "MainProfile", "Roles", "Members", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private enum ProfileTab {
        MainProfile(R.string.profile_tab_caption, GroupMainProfileTab.class),
        Roles(R.string.group_profile_roles_caption, GroupRolesProfileTab.class),
        Members(R.string.group_members_page_title, GroupMembersProfileTab.class);

        private final int tabCaption;
        private final Class<? extends Fragment> tabClass;
        private static final /* synthetic */ ProfileTab[] $VALUES = values();
        private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

        public static EnumEntries<ProfileTab> getEntries() {
            return $ENTRIES;
        }

        ProfileTab(int tabCaption, Class tabClass) {
            this.tabCaption = tabCaption;
            this.tabClass = tabClass;
        }

        public final int getTabCaption() {
            return this.tabCaption;
        }

        public final Class<? extends Fragment> getTabClass() {
            return this.tabClass;
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.FragmentWithTitle, androidx.fragment.app.Fragment
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        Intrinsics.checkNotNullParameter(layoutInflater, "layoutInflater");
        super.onCreateView(layoutInflater, viewGroup, bundle);
        if (bundle != null) {
            if (bundle.containsKey("lastSelectedTab")) {
                this.lastSelectedTab = ProfileTab.values()[bundle.getInt("lastSelectedTab")];
            }
            if (bundle.containsKey("lastSelectedChatterID")) {
                this.lastSelectedChatterID = (ChatterID) bundle.getParcelable("lastSelectedChatterID");
            }
        }
        View inflate = layoutInflater.inflate(R.layout.group_profile_new, viewGroup, false);
        ViewPager viewPager = (ViewPager) inflate.findViewById(R.id.user_profile_pager);
        FragmentManager childFragmentManager = getChildFragmentManager();
        Intrinsics.checkNotNullExpressionValue(childFragmentManager, "getChildFragmentManager(...)");
        this.adapter = new ProfilePagerAdapter(this, childFragmentManager);
        viewPager.setAdapter(this.adapter);
        viewPager.addOnPageChangeListener(new ViewPager.OnPageChangeListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.GroupProfileFragment.onCreateView.1
            @Override // androidx.viewpager.widget.ViewPager.OnPageChangeListener
            public void onPageScrollStateChanged(int i) {
            }

            @Override // androidx.viewpager.widget.ViewPager.OnPageChangeListener
            public void onPageScrolled(int i, float f, int i2) {
            }

            @Override // androidx.viewpager.widget.ViewPager.OnPageChangeListener
            public void onPageSelected(int i) {
                ImmutableList<ProfileTab> tabs;
                ProfilePagerAdapter adapter = GroupProfileFragment.this.adapter;
                if (adapter != null && (tabs = adapter.getTabs()) != null && i >= 0 && i < tabs.size()) {
                    GroupProfileFragment.this.lastSelectedTab = tabs.get(i);
                    GroupProfileFragment.this.lastSelectedChatterID = GroupProfileFragment.this.getChatterID();
                }
            }
        });
        ((TabLayout) inflate.findViewById(R.id.user_profile_tabs)).setupWithViewPager(viewPager);
        this.loadableMonitor.setLoadingLayout((LoadingLayout) inflate.findViewById(R.id.loading_layout), getString(R.string.no_group_selected), getString(R.string.group_profile_fail));
        return inflate;
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.loadmon.LoadableMonitor.OnLoadableDataChangedListener
    public void onLoadableDataChanged() {
        AvatarGroupList.AvatarGroupEntry avatarGroupEntry;
        int i = 0;
        try {
            if (getChatterID() instanceof ChatterID.ChatterIDGroup) {
                ImmutableMap<UUID, AvatarGroupList.AvatarGroupEntry> immutableMap = this.myGroupList.get().Groups;
                ChatterID chatterID = getChatterID();
                Intrinsics.checkNotNull(chatterID, "null cannot be cast to non-null type com.lumiyaviewer.lumiya.slproto.users.ChatterID.ChatterIDGroup");
                avatarGroupEntry = immutableMap.get(((ChatterID.ChatterIDGroup) chatterID).getUuid());
            } else {
                avatarGroupEntry = null;
            }
            ImmutableList<ProfileTab> immutableList = avatarGroupEntry != null ? this.myGroupTabs : this.generalGroupTabs;
            if (this.adapter != null) {
                ProfilePagerAdapter profilePagerAdapter = this.adapter;
                Intrinsics.checkNotNull(profilePagerAdapter);
                profilePagerAdapter.setTabs(immutableList);
            }
            View view = getView();
            if (Objects.equal(this.lastSelectedChatterID, getChatterID()) && this.lastSelectedTab != null && view != null) {
                while (true) {
                    if (i >= immutableList.size()) {
                        i = -1;
                        break;
                    } else if (immutableList.get(i) == this.lastSelectedTab) {
                        break;
                    } else {
                        i++;
                    }
                }
                Debug.Printf("GroupProfile tabs: new tabIndex %d", Integer.valueOf(i));
                if (i != -1) {
                    ((ViewPager) view.findViewById(R.id.user_profile_pager)).setCurrentItem(i);
                }
            }
        } catch (SubscriptionData.DataNotReadyException e) {
            Debug.Warning(e);
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.FragmentWithTitle, androidx.fragment.app.Fragment
    public void onSaveInstanceState(Bundle bundle) {
        Intrinsics.checkNotNullParameter(bundle, "bundle");
        super.onSaveInstanceState(bundle);
        Debug.Printf("GroupProfile tabs: saving lastSelectedTab %s, lastSelectedChatterID %s", this.lastSelectedTab, this.lastSelectedChatterID);
        if (this.lastSelectedTab != null) {
            ProfileTab profileTab = this.lastSelectedTab;
            Intrinsics.checkNotNull(profileTab);
            bundle.putInt("lastSelectedTab", profileTab.ordinal());
        }
        if (this.lastSelectedChatterID != null) {
            bundle.putParcelable("lastSelectedChatterID", this.lastSelectedChatterID);
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.ChatterFragment
    protected void onShowUser(ChatterID chatterID) {
        Intent intent;
        this.myGroupList.unsubscribe();
        if (getUserManager() != null && (chatterID instanceof ChatterID.ChatterIDGroup)) {
            SubscriptionData<UUID, AvatarGroupList> subscriptionData = this.myGroupList;
            UserManager userManager = getUserManager();
            Intrinsics.checkNotNull(userManager);
            subscriptionData.subscribe(userManager.getAvatarGroupLists().getPool(), ((ChatterID.ChatterIDGroup) chatterID).getAgentUUID());
        } else if (this.adapter != null) {
            ProfilePagerAdapter profilePagerAdapter = this.adapter;
            Intrinsics.checkNotNull(profilePagerAdapter);
            profilePagerAdapter.setTabs(null);
        }
        Iterator<WeakReference<Fragment>> it = this.activeFragments.values().iterator();
        while (it.hasNext()) {
            ActivityResultCaller activityResultCaller = (Fragment) it.next().get();
            if (activityResultCaller instanceof ReloadableFragment) {
                ReloadableFragment reloadableFragment = (ReloadableFragment) activityResultCaller;
                if (getActivity() != null) {
                    FragmentActivity activity = getActivity();
                    Intrinsics.checkNotNull(activity);
                    intent = activity.getIntent();
                } else {
                    intent = null;
                }
                reloadableFragment.setFragmentArgs(intent, ChatterReloadableFragment.INSTANCE.makeSelection(chatterID));
            }
        }
    }
}
