package com.lumiyaviewer.lumiya.ui.avapicker;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.FrameLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import androidx.viewpager.widget.PagerAdapter;
import androidx.viewpager.widget.ViewPager;
import com.google.android.material.tabs.TabLayout;
import com.google.common.base.Predicate;
import com.lumiyaviewer.lumiya.dao.FriendDao;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.manager.ChatterDisplayData;
import com.lumiyaviewer.lumiya.slproto.users.manager.ChatterListType;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.chat.ChatterDisplayInfo;
import com.lumiyaviewer.lumiya.ui.chat.contacts.ChatterListSubscriptionAdapter;
import com.lumiyaviewer.lumiya.ui.common.ActivityUtils;
import com.lumiyaviewer.lumiya.ui.common.ChatterFragment;
import com.lumiyaviewer.lumiya.ui.common.FragmentWithTitle;
import kotlin.Metadata;
import kotlin.NoWhenBranchMatchedException;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: AvatarPickerFragment.kt */
/* JADX INFO: loaded from: classes16.dex */
@Metadata(d1 = {"\u0000t\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\t\n\u0002\b\u0004\b&\u0018\u00002\u00020\u00012\u00020\u0002:\u0003&'(B\u0005¢\u0006\u0002\u0010\u0003J\u0018\u0010\u0004\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\tH\u0014J \u0010\n\u001a\u00020\u000b2\u0006\u0010\f\u001a\u00020\r2\u0006\u0010\u000e\u001a\u00020\u000f2\u0006\u0010\u0010\u001a\u00020\u0011H\u0002J\n\u0010\u0012\u001a\u0004\u0018\u00010\u0013H&J\u001a\u0010\u0014\u001a\u00020\u00052\u0006\u0010\u0015\u001a\u00020\u00162\b\u0010\u0017\u001a\u0004\u0018\u00010\u0013H$J$\u0010\u0018\u001a\u00020\u00192\u0006\u0010\u0006\u001a\u00020\u00072\b\u0010\u001a\u001a\u0004\u0018\u00010\u001b2\b\u0010\u001c\u001a\u0004\u0018\u00010\u001dH\u0016J,\u0010\u001e\u001a\u00020\u00052\n\u0010\u001f\u001a\u0006\u0012\u0002\b\u00030 2\u0006\u0010!\u001a\u00020\u00192\u0006\u0010\"\u001a\u00020#2\u0006\u0010$\u001a\u00020%H\u0016¨\u0006)"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/avapicker/AvatarPickerFragment;", "Lcom/lumiyaviewer/lumiya/ui/common/FragmentWithTitle;", "Landroid/widget/AdapterView$OnItemClickListener;", "()V", "createExtraView", "", "layoutInflater", "Landroid/view/LayoutInflater;", "frameLayout", "Landroid/widget/FrameLayout;", "createListAdapter", "Landroid/widget/ListAdapter;", "context", "Landroid/content/Context;", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "contactListType", "Lcom/lumiyaviewer/lumiya/ui/avapicker/AvatarPickerFragment$ContactListType;", "getTitle", "", "onAvatarSelected", ChatterFragment.CHATTER_ID_KEY, "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "str", "onCreateView", "Landroid/view/View;", "viewGroup", "Landroid/view/ViewGroup;", "bundle", "Landroid/os/Bundle;", "onItemClick", "adapterView", "Landroid/widget/AdapterView;", "view", "i", "", "j", "", "AvatarPickerPagerAdapter", "ContactListType", "UsersOnlyPredicate", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public abstract class AvatarPickerFragment extends FragmentWithTitle implements AdapterView.OnItemClickListener {

    /* JADX INFO: compiled from: AvatarPickerFragment.kt */
    @Metadata(k = 3, mv = {1, 9, 0}, xi = 48)
    public /* synthetic */ class WhenMappings {
        public static final /* synthetic */ int[] $EnumSwitchMapping$0;

        static {
            int[] iArr = new int[ContactListType.values().length];
            try {
                iArr[ContactListType.Friends.ordinal()] = 1;
            } catch (NoSuchFieldError e) {
            }
            try {
                iArr[ContactListType.Nearby.ordinal()] = 2;
            } catch (NoSuchFieldError e2) {
            }
            try {
                iArr[ContactListType.Recent.ordinal()] = 3;
            } catch (NoSuchFieldError e3) {
            }
            $EnumSwitchMapping$0 = iArr;
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.FragmentWithTitle, com.lumiyaviewer.lumiya.ui.common.FragmentHasTitle
    /* JADX INFO: renamed from: getTitle */
    public abstract String getTitle();

    protected abstract void onAvatarSelected(ChatterID chatterID, String str);

    /* JADX INFO: compiled from: AvatarPickerFragment.kt */
    @Metadata(d1 = {"\u0000@\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\r\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0086\u0004\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J \u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\fH\u0016J\b\u0010\r\u001a\u00020\nH\u0016J\u0012\u0010\u000e\u001a\u0004\u0018\u00010\u000f2\u0006\u0010\t\u001a\u00020\nH\u0016J\u0018\u0010\u0010\u001a\u00020\f2\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\nH\u0016J\u0018\u0010\u0011\u001a\u00020\u00122\u0006\u0010\u0013\u001a\u00020\u00142\u0006\u0010\u000b\u001a\u00020\fH\u0016R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0015"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/avapicker/AvatarPickerFragment$AvatarPickerPagerAdapter;", "Landroidx/viewpager/widget/PagerAdapter;", "context", "Landroid/content/Context;", "(Lcom/lumiyaviewer/lumiya/ui/avapicker/AvatarPickerFragment;Landroid/content/Context;)V", "destroyItem", "", "viewGroup", "Landroid/view/ViewGroup;", "i", "", "obj", "", "getCount", "getPageTitle", "", "instantiateItem", "isViewFromObject", "", "view", "Landroid/view/View;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public final class AvatarPickerPagerAdapter extends PagerAdapter {
        private final Context context;
        final /* synthetic */ AvatarPickerFragment this$0;

        public AvatarPickerPagerAdapter(AvatarPickerFragment this$0, Context context) {
            Intrinsics.checkNotNullParameter(context, "context");
            this.this$0 = this$0;
            this.context = context;
        }

        @Override // androidx.viewpager.widget.PagerAdapter
        public void destroyItem(ViewGroup viewGroup, int i, Object obj) {
            Intrinsics.checkNotNullParameter(viewGroup, "viewGroup");
            Intrinsics.checkNotNullParameter(obj, "obj");
            if (obj instanceof View) {
                if (obj instanceof ListView) {
                    ((ListView) obj).setAdapter((ListAdapter) null);
                }
                viewGroup.removeView((View) obj);
            }
        }

        @Override // androidx.viewpager.widget.PagerAdapter
        public int getCount() {
            return ContactListType.values().length;
        }

        @Override // androidx.viewpager.widget.PagerAdapter
        public CharSequence getPageTitle(int i) {
            if (i < 0 || i >= ContactListType.values().length) {
                return null;
            }
            return ContactListType.values()[i].toString();
        }

        @Override // androidx.viewpager.widget.PagerAdapter
        public Object instantiateItem(ViewGroup viewGroup, int i) {
            Intrinsics.checkNotNullParameter(viewGroup, "viewGroup");
            if (i < 0 || i >= ContactListType.values().length) {
                return viewGroup;
            }
            ContactListType contactListType = ContactListType.values()[i];
            ListView listView = new ListView(this.context);
            listView.setOnItemClickListener(this.this$0);
            AvatarPickerFragment avatarPickerFragment = this.this$0;
            Context context = this.this$0.getContext();
            Intrinsics.checkNotNull(context);
            UserManager userManager = ActivityUtils.getUserManager(this.this$0.getArguments());
            Intrinsics.checkNotNull(userManager);
            listView.setAdapter(avatarPickerFragment.createListAdapter(context, userManager, contactListType));
            viewGroup.addView(listView);
            return listView;
        }

        @Override // androidx.viewpager.widget.PagerAdapter
        public boolean isViewFromObject(View view, Object obj) {
            Intrinsics.checkNotNullParameter(view, "view");
            Intrinsics.checkNotNullParameter(obj, "obj");
            return Intrinsics.areEqual(view, obj);
        }
    }

    /* JADX INFO: compiled from: AvatarPickerFragment.kt */
    @Metadata(d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0000\n\u0002\u0010\b\n\u0002\b\u0007\b\u0082\u0081\u0002\u0018\u00002\b\u0012\u0004\u0012\u00020\u00000\u0001B\u000f\b\u0002\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0005\u0010\u0006j\u0002\b\u0007j\u0002\b\bj\u0002\b\t¨\u0006\n"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/avapicker/AvatarPickerFragment$ContactListType;", "", "drawableId", "", "(Ljava/lang/String;II)V", "getDrawableId", "()I", "Recent", FriendDao.TABLENAME, "Nearby", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private enum ContactListType {
        Recent(R.drawable.ic_tab_card),
        Friends(R.drawable.ic_tab_contacts),
        Nearby(R.drawable.ic_tab_target);

        private final int drawableId;
        private static final /* synthetic */ ContactListType[] $VALUES = values();
        private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

        public static EnumEntries<ContactListType> getEntries() {
            return $ENTRIES;
        }

        ContactListType(int drawableId) {
            this.drawableId = drawableId;
        }

        public final int getDrawableId() {
            return this.drawableId;
        }
    }

    /* JADX INFO: compiled from: AvatarPickerFragment.kt */
    @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0002\b\u0002\u0018\u00002\b\u0012\u0004\u0012\u00020\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0003J\u0012\u0010\u0004\u001a\u00020\u00052\b\u0010\u0006\u001a\u0004\u0018\u00010\u0002H\u0016¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/avapicker/AvatarPickerFragment$UsersOnlyPredicate;", "Lcom/google/common/base/Predicate;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/ChatterDisplayData;", "()V", "apply", "", "chatterDisplayData", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final class UsersOnlyPredicate implements Predicate<ChatterDisplayData> {
        @Override // com.google.common.base.Predicate
        public boolean apply(ChatterDisplayData chatterDisplayData) {
            return chatterDisplayData != null && (chatterDisplayData.getChatterID() instanceof ChatterID.ChatterIDUser) && chatterDisplayData.getChatterID().isValidUUID();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final ListAdapter createListAdapter(Context context, UserManager userManager, ContactListType contactListType) {
        switch (WhenMappings.$EnumSwitchMapping$0[contactListType.ordinal()]) {
            case 1:
                return new ChatterListSubscriptionAdapter(context, userManager, ChatterListType.Friends, null, 8, null);
            case 2:
                return new ChatterListSubscriptionAdapter(context, userManager, ChatterListType.Nearby, null, 8, null);
            case 3:
                return new ChatterListSubscriptionAdapter(context, userManager, ChatterListType.Active, new UsersOnlyPredicate());
            default:
                throw new NoWhenBranchMatchedException();
        }
    }

    protected void createExtraView(LayoutInflater layoutInflater, FrameLayout frameLayout) {
        Intrinsics.checkNotNullParameter(layoutInflater, "layoutInflater");
        Intrinsics.checkNotNullParameter(frameLayout, "frameLayout");
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        Intrinsics.checkNotNullParameter(layoutInflater, "layoutInflater");
        View inflate = layoutInflater.inflate(R.layout.avatar_picker, viewGroup, false);
        ViewPager viewPager = (ViewPager) inflate.findViewById(R.id.avatar_picker_pager);
        Context context = layoutInflater.getContext();
        Intrinsics.checkNotNullExpressionValue(context, "getContext(...)");
        viewPager.setAdapter(new AvatarPickerPagerAdapter(this, context));
        ((TabLayout) inflate.findViewById(R.id.avatar_picker_tabs)).setupWithViewPager(viewPager);
        View viewFindViewById = inflate.findViewById(R.id.avatar_picker_extra_content);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById, "findViewById(...)");
        createExtraView(layoutInflater, (FrameLayout) viewFindViewById);
        Intrinsics.checkNotNull(inflate);
        return inflate;
    }

    @Override // android.widget.AdapterView.OnItemClickListener
    public void onItemClick(AdapterView<?> adapterView, View view, int i, long j) {
        Intrinsics.checkNotNullParameter(adapterView, "adapterView");
        Intrinsics.checkNotNullParameter(view, "view");
        Object itemAtPosition = adapterView.getItemAtPosition(i);
        if (!(itemAtPosition instanceof ChatterDisplayInfo)) {
            return;
        }
        UserManager userManager = ActivityUtils.getUserManager(getArguments());
        Intrinsics.checkNotNull(userManager);
        ChatterID chatterID = ((ChatterDisplayInfo) itemAtPosition).getChatterID(userManager);
        onAvatarSelected(chatterID, ((ChatterDisplayInfo) itemAtPosition).getDisplayName());
    }
}
