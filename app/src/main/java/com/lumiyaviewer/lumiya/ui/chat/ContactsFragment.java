package com.lumiyaviewer.lumiya.ui.chat;

import android.content.Context;
import android.os.Bundle;
import android.os.Parcelable;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentStatePagerAdapter;
import androidx.viewpager.widget.PagerAdapter;
import androidx.viewpager.widget.ViewPager;
import com.google.android.material.tabs.TabLayout;
import com.google.common.base.Strings;
import com.lumiyaviewer.lumiya.StreamingMediaService;
import com.lumiyaviewer.lumiya.dao.FriendDao;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.react.Subscription;
import com.lumiyaviewer.lumiya.react.SubscriptionSingleDataPool;
import com.lumiyaviewer.lumiya.react.SubscriptionSingleKey;
import com.lumiyaviewer.lumiya.react.UIThreadExecutor;
import com.lumiyaviewer.lumiya.slproto.users.ParcelData;
import com.lumiyaviewer.lumiya.slproto.users.manager.CurrentLocationInfo;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.chat.contacts.ActiveChattersFragment;
import com.lumiyaviewer.lumiya.ui.common.UserListFragment;
import com.lumiyaviewer.lumiya.ui.chat.contacts.FriendListFragment;
import com.lumiyaviewer.lumiya.ui.chat.contacts.GroupListFragment;
import com.lumiyaviewer.lumiya.ui.chat.contacts.NearbyUsersFragment;
import com.lumiyaviewer.lumiya.ui.chat.profiles.ParcelPropertiesFragment;
import com.lumiyaviewer.lumiya.ui.common.ActivityUtils;
import com.lumiyaviewer.lumiya.ui.common.DetailsActivity;
import com.lumiyaviewer.lumiya.ui.render.CardboardActivity;
import kotlin.Metadata;
import kotlin.NoWhenBranchMatchedException;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ContactsFragment.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u0000Z\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\t\b\u0016\u0018\u0000 \"2\u00020\u0001:\u0003\"#$B\u0005¢\u0006\u0002\u0010\u0002J\u0012\u0010\u000b\u001a\u00020\f2\b\u0010\r\u001a\u0004\u0018\u00010\u000eH\u0016J\u0018\u0010\u000f\u001a\u00020\f2\u0006\u0010\u0010\u001a\u00020\u00112\u0006\u0010\u0012\u001a\u00020\u0013H\u0016J$\u0010\u0014\u001a\u00020\u00152\u0006\u0010\u0016\u001a\u00020\u00172\b\u0010\u0018\u001a\u0004\u0018\u00010\u00192\b\u0010\r\u001a\u0004\u0018\u00010\u000eH\u0016J\u0010\u0010\u001a\u001a\u00020\f2\u0006\u0010\u0003\u001a\u00020\u0004H\u0016J\u0010\u0010\u001b\u001a\u00020\u001c2\u0006\u0010\u001d\u001a\u00020\u0006H\u0016J\u0010\u0010\u001e\u001a\u00020\f2\u0006\u0010\u0010\u001a\u00020\u0011H\u0016J\b\u0010\u001f\u001a\u00020\fH\u0016J\b\u0010 \u001a\u00020\fH\u0016J\b\u0010!\u001a\u00020\fH\u0002R\u0010\u0010\u0003\u001a\u0004\u0018\u00010\u0004X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0005\u001a\u0004\u0018\u00010\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0007\u001a\u0004\u0018\u00010\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u001c\u0010\b\u001a\u0010\u0012\u0004\u0012\u00020\n\u0012\u0004\u0012\u00020\u0004\u0018\u00010\tX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006%"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/ContactsFragment;", "Landroidx/fragment/app/Fragment;", "()V", "currentLocationInfo", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/CurrentLocationInfo;", "itemLocationDetails", "Landroid/view/MenuItem;", "itemPlayMedia", "subscription", "Lcom/lumiyaviewer/lumiya/react/Subscription;", "Lcom/lumiyaviewer/lumiya/react/SubscriptionSingleKey;", "onCreate", "", "bundle", "Landroid/os/Bundle;", "onCreateOptionsMenu", "menu", "Landroid/view/Menu;", "menuInflater", "Landroid/view/MenuInflater;", "onCreateView", "Landroid/view/View;", "layoutInflater", "Landroid/view/LayoutInflater;", "viewGroup", "Landroid/view/ViewGroup;", "onCurrentLocation", "onOptionsItemSelected", "", "menuItem", "onPrepareOptionsMenu", "onStart", "onStop", "updateOptionsMenu", "Companion", "ContactListType", "ContactsPagerAdapter", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class ContactsFragment extends Fragment {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private CurrentLocationInfo currentLocationInfo;
    private MenuItem itemLocationDetails;
    private MenuItem itemPlayMedia;
    private Subscription<SubscriptionSingleKey, CurrentLocationInfo> subscription;

    /* JADX INFO: compiled from: ContactsFragment.kt */
    @Metadata(d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0002\b\u0006\b\u0082\u0081\u0002\u0018\u00002\b\u0012\u0004\u0012\u00020\u00000\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002j\u0002\b\u0003j\u0002\b\u0004j\u0002\b\u0005j\u0002\b\u0006¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/ContactsFragment$ContactListType;", "", "(Ljava/lang/String;I)V", "Active", FriendDao.TABLENAME, "Groups", "Nearby", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private enum ContactListType {
        Active,
        Friends,
        Groups,
        Nearby;

        private static final /* synthetic */ ContactListType[] $VALUES = values();
        private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

        public static EnumEntries<ContactListType> getEntries() {
            return $ENTRIES;
        }
    }

    @JvmStatic
    public static final ContactsFragment newInstance(Bundle bundle) {
        return INSTANCE.newInstance(bundle);
    }

    /* JADX INFO: compiled from: ContactsFragment.kt */
    @Metadata(d1 = {"\u0000,\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\r\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0082\u0004\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\b\u0010\u0005\u001a\u00020\u0006H\u0016J\u0010\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\u0006H\u0016J\u0010\u0010\n\u001a\u00020\u000b2\u0006\u0010\t\u001a\u00020\u0006H\u0016J\n\u0010\f\u001a\u0004\u0018\u00010\rH\u0016¨\u0006\u000e"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/ContactsFragment$ContactsPagerAdapter;", "Landroidx/fragment/app/FragmentStatePagerAdapter;", "fragmentManager", "Landroidx/fragment/app/FragmentManager;", "(Lcom/lumiyaviewer/lumiya/ui/chat/ContactsFragment;Landroidx/fragment/app/FragmentManager;)V", "getCount", "", "getItem", "Landroidx/fragment/app/Fragment;", "i", "getPageTitle", "", "saveState", "Landroid/os/Parcelable;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private final class ContactsPagerAdapter extends FragmentStatePagerAdapter {
        final /* synthetic */ ContactsFragment this$0;

        /* JADX INFO: compiled from: ContactsFragment.kt */
        @Metadata(k = 3, mv = {1, 9, 0}, xi = 48)
        public /* synthetic */ class WhenMappings {
            public static final /* synthetic */ int[] $EnumSwitchMapping$0;

            static {
                int[] iArr = new int[ContactListType.values().length];
                try {
                    iArr[ContactListType.Active.ordinal()] = 1;
                } catch (NoSuchFieldError e) {
                }
                try {
                    iArr[ContactListType.Friends.ordinal()] = 2;
                } catch (NoSuchFieldError e2) {
                }
                try {
                    iArr[ContactListType.Groups.ordinal()] = 3;
                } catch (NoSuchFieldError e3) {
                }
                try {
                    iArr[ContactListType.Nearby.ordinal()] = 4;
                } catch (NoSuchFieldError e4) {
                }
                $EnumSwitchMapping$0 = iArr;
            }
        }

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public ContactsPagerAdapter(ContactsFragment this$0, FragmentManager fragmentManager) {
            super(fragmentManager, 1);
            Intrinsics.checkNotNullParameter(fragmentManager, "fragmentManager");
            this.this$0 = this$0;
        }

        @Override // androidx.viewpager.widget.PagerAdapter
        public int getCount() {
            return ContactListType.values().length;
        }

        @Override // androidx.fragment.app.FragmentStatePagerAdapter
        public Fragment getItem(int i) {
            UserListFragment nearbyUsersFragment;
            switch (WhenMappings.$EnumSwitchMapping$0[ContactListType.values()[i].ordinal()]) {
                case 1:
                    nearbyUsersFragment = new ActiveChattersFragment();
                    break;
                case 2:
                    nearbyUsersFragment = new FriendListFragment();
                    break;
                case 3:
                    nearbyUsersFragment = new GroupListFragment();
                    break;
                case 4:
                    nearbyUsersFragment = new NearbyUsersFragment();
                    break;
                default:
                    throw new NoWhenBranchMatchedException();
            }
            Bundle arguments = this.this$0.getArguments();
            Bundle makeFragmentArguments = ActivityUtils.makeFragmentArguments(ActivityUtils.getActiveAgentID(arguments), null);
            Intrinsics.checkNotNull(arguments);
            if (arguments.containsKey(CardboardActivity.VR_MODE_TAG)) {
                makeFragmentArguments.putBoolean(CardboardActivity.VR_MODE_TAG, arguments.getBoolean(CardboardActivity.VR_MODE_TAG));
            }
            nearbyUsersFragment.setArguments(makeFragmentArguments);
            return nearbyUsersFragment;
        }

        @Override // androidx.viewpager.widget.PagerAdapter
        public CharSequence getPageTitle(int i) {
            ContactListType contactListType = ContactListType.values()[i];
            String name = contactListType.name();
            CurrentLocationInfo locationInfo = this.this$0.currentLocationInfo;
            if (contactListType != ContactListType.Nearby || locationInfo == null || locationInfo.getNearbyUsers() == 0) {
                return name;
            }
            return name + " (" + Integer.toString(locationInfo.getNearbyUsers()) + ')';
        }

        @Override // androidx.fragment.app.FragmentStatePagerAdapter, androidx.viewpager.widget.PagerAdapter
        public Parcelable saveState() {
            return null;
        }
    }

    /* JADX INFO: compiled from: ContactsFragment.kt */
    @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0010\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u0006H\u0007¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/ContactsFragment$Companion;", "", "()V", "newInstance", "Lcom/lumiyaviewer/lumiya/ui/chat/ContactsFragment;", "bundle", "Landroid/os/Bundle;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final ContactsFragment newInstance(Bundle bundle) {
            Intrinsics.checkNotNullParameter(bundle, "bundle");
            ContactsFragment contactsFragment = new ContactsFragment();
            contactsFragment.setArguments(bundle);
            return contactsFragment;
        }
    }

    public void onCurrentLocation(CurrentLocationInfo currentLocationInfo) {
        Intrinsics.checkNotNullParameter(currentLocationInfo, "currentLocationInfo");
        this.currentLocationInfo = currentLocationInfo;
        View view = getView();
        if (view != null) {
            ViewPager viewPager = (ViewPager) view.findViewById(R.id.contact_list_pager);
            PagerAdapter adapter = viewPager != null ? viewPager.getAdapter() : null;
            if (adapter != null) {
                adapter.notifyDataSetChanged();
            }
        }
        updateOptionsMenu();
    }

    private final void updateOptionsMenu() {
        boolean z = false;
        CurrentLocationInfo locationInfo = this.currentLocationInfo;
        if (locationInfo != null) {
            FragmentActivity activity = getActivity();
            if (activity instanceof DetailsActivity) {
                Fragment currentDetailsFragment = ((DetailsActivity) activity).getCurrentDetailsFragment();
                z = currentDetailsFragment == null || Intrinsics.areEqual(currentDetailsFragment, this);
            }
        }
        if (!z) {
            if (this.itemLocationDetails != null) {
                MenuItem menuItem = this.itemLocationDetails;
                Intrinsics.checkNotNull(menuItem);
                menuItem.setVisible(false);
            }
            if (this.itemPlayMedia != null) {
                MenuItem menuItem2 = this.itemPlayMedia;
                Intrinsics.checkNotNull(menuItem2);
                menuItem2.setVisible(false);
                return;
            }
            return;
        }
        if (this.itemLocationDetails != null) {
            MenuItem menuItem3 = this.itemLocationDetails;
            Intrinsics.checkNotNull(menuItem3);
            menuItem3.setVisible(true);
        }
        Intrinsics.checkNotNull(locationInfo);
        ParcelData parcelData = locationInfo.getParcelDataValue();
        boolean z2 = (parcelData == null || Strings.isNullOrEmpty(parcelData.getMediaURL())) ? false : true;
        if (this.itemPlayMedia != null) {
            MenuItem menuItem4 = this.itemPlayMedia;
            Intrinsics.checkNotNull(menuItem4);
            menuItem4.setVisible(z2);
        }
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
        menuInflater.inflate(R.menu.contact_fragment_menu, menu);
        this.itemLocationDetails = menu.findItem(R.id.item_contacts_location_details);
        this.itemPlayMedia = menu.findItem(R.id.item_contacts_play_parcel_media);
        updateOptionsMenu();
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        Intrinsics.checkNotNullParameter(layoutInflater, "layoutInflater");
        super.onCreateView(layoutInflater, viewGroup, bundle);
        View inflate = layoutInflater.inflate(R.layout.contacts, viewGroup, false);
        ViewPager viewPager = (ViewPager) inflate.findViewById(R.id.contact_list_pager);
        FragmentManager childFragmentManager = getChildFragmentManager();
        Intrinsics.checkNotNullExpressionValue(childFragmentManager, "getChildFragmentManager(...)");
        viewPager.setAdapter(new ContactsPagerAdapter(this, childFragmentManager));
        ((TabLayout) inflate.findViewById(R.id.contact_list_tabs)).setupWithViewPager(viewPager);
        Intrinsics.checkNotNull(inflate);
        return inflate;
    }

    @Override // androidx.fragment.app.Fragment
    public boolean onOptionsItemSelected(MenuItem menuItem) {
        FragmentActivity activity;
        Intrinsics.checkNotNullParameter(menuItem, "menuItem");
        UserManager userManager = ActivityUtils.getUserManager(getArguments());
        switch (menuItem.getItemId()) {
            case R.id.item_contacts_location_details /* com.lumiyaviewer.lumiya.R.id.item_contacts_location_details */:
                if (userManager == null) {
                    return true;
                }
                CurrentLocationInfo currentLocationInfoSnapshot = userManager.getCurrentLocationInfoSnapshot();
                ParcelData parcelData = currentLocationInfoSnapshot != null ? currentLocationInfoSnapshot.getParcelDataValue() : null;
                if (currentLocationInfoSnapshot == null || parcelData == null || (activity = getActivity()) == null) {
                    return true;
                }
                DetailsActivity.INSTANCE.showEmbeddedDetails(activity, ParcelPropertiesFragment.class, ParcelPropertiesFragment.INSTANCE.makeSelection(userManager.getUserID(), parcelData));
                return true;
            case R.id.item_contacts_play_parcel_media /* com.lumiyaviewer.lumiya.R.id.item_contacts_play_parcel_media */:
                StreamingMediaService.Companion companion = StreamingMediaService.INSTANCE;
                Context contextRequireContext = requireContext();
                Intrinsics.checkNotNullExpressionValue(contextRequireContext, "requireContext(...)");
                companion.startStreamingMediaService(contextRequireContext, userManager);
                return true;
            default:
                return super.onOptionsItemSelected(menuItem);
        }
    }

    @Override // androidx.fragment.app.Fragment
    public void onPrepareOptionsMenu(Menu menu) {
        Intrinsics.checkNotNullParameter(menu, "menu");
        super.onPrepareOptionsMenu(menu);
        updateOptionsMenu();
    }

    @Override // androidx.fragment.app.Fragment
    public void onStart() {
        super.onStart();
        UserManager userManager = ActivityUtils.getUserManager(getArguments());
        if (userManager != null) {
            this.subscription = userManager.getCurrentLocationInfo().subscribe(SubscriptionSingleDataPool.INSTANCE.getSingleDataKey(), UIThreadExecutor.INSTANCE.getInstance(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.ui.chat.ContactsFragment$$ExternalSyntheticLambda0
                @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
                public final void onData(Object obj) {
                    ContactsFragment.onStart$lambda$0(ContactsFragment.this, (CurrentLocationInfo) obj);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onStart$lambda$0(ContactsFragment this$0, CurrentLocationInfo obj) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(obj, "obj");
        this$0.onCurrentLocation(obj);
    }

    @Override // androidx.fragment.app.Fragment
    public void onStop() {
        if (this.subscription != null) {
            Subscription<SubscriptionSingleKey, CurrentLocationInfo> subscription = this.subscription;
            Intrinsics.checkNotNull(subscription);
            subscription.unsubscribe();
            this.subscription = null;
        }
        super.onStop();
    }
}
