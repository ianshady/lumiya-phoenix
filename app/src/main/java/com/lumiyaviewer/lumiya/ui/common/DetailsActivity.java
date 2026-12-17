package com.lumiyaviewer.lumiya.ui.common;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Parcel;
import android.os.Parcelable;
import androidx.appcompat.app.ActionBar;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.phoenix.R;
import java.lang.ref.SoftReference;
import java.util.ArrayList;
import java.util.List;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: DetailsActivity.kt */
/* JADX INFO: loaded from: classes8.dex */
@Metadata(d1 = {"\u0000`\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\t\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0011\n\u0000\n\u0002\u0010\u0015\n\u0002\b\u000b\n\u0002\u0018\u0002\n\u0002\b\u0005\b\u0016\u0018\u0000 42\u00020\u0001:\u000245B\u0005¢\u0006\u0002\u0010\u0002J\u0018\u0010\t\u001a\u00020\n2\u000e\u0010\u000b\u001a\n\u0012\u0006\b\u0001\u0012\u00020\r0\fH\u0014J\u0010\u0010\u000e\u001a\u00020\u000f2\u0006\u0010\u0010\u001a\u00020\u0011H\u0014J\u0006\u0010\u0012\u001a\u00020\u000fJ\u0010\u0010\u0013\u001a\u00020\n2\u0006\u0010\u0014\u001a\u00020\rH\u0016J\n\u0010\u0015\u001a\u0004\u0018\u00010\rH\u0016J\u0010\u0010\u0016\u001a\u00020\n2\u0006\u0010\u0010\u001a\u00020\u0011H\u0002J\b\u0010\u0017\u001a\u00020\nH\u0014J\u0018\u0010\u0018\u001a\u00020\n2\u000e\u0010\u000b\u001a\n\u0012\u0006\b\u0001\u0012\u00020\r0\fH\u0014J\u0012\u0010\u0019\u001a\u00020\u000f2\b\u0010\u001a\u001a\u0004\u0018\u00010\u001bH\u0014J\b\u0010\u001c\u001a\u00020\nH\u0014J\u0006\u0010\u001d\u001a\u00020\u000fJ\u0012\u0010\u001e\u001a\u00020\u000f2\b\u0010\u001a\u001a\u0004\u0018\u00010\u001bH\u0014J+\u0010\u001f\u001a\u00020\u000f2\u0006\u0010 \u001a\u00020!2\f\u0010\"\u001a\b\u0012\u0004\u0012\u00020\u00040#2\u0006\u0010$\u001a\u00020%H\u0016¢\u0006\u0002\u0010&J\u0010\u0010'\u001a\u00020\u000f2\u0006\u0010\u001a\u001a\u00020\u001bH\u0014J\b\u0010(\u001a\u00020\u000fH\u0004J\u0018\u0010)\u001a\u00020\u000f2\u0006\u0010\u0010\u001a\u00020\u00112\u0006\u0010\u0014\u001a\u00020\rH\u0014J\u001c\u0010*\u001a\u00020\u000f2\b\u0010+\u001a\u0004\u0018\u00010\u00042\b\u0010,\u001a\u0004\u0018\u00010\u0004H\u0004J \u0010-\u001a\u00020\n2\u000e\u0010\u000b\u001a\n\u0012\u0006\b\u0001\u0012\u00020\r0\f2\u0006\u0010\u001a\u001a\u00020\u001bH\u0016J\u001a\u0010.\u001a\u00020\u000f2\b\u0010\u0005\u001a\u0004\u0018\u00010\u00042\b\u0010\u0003\u001a\u0004\u0018\u00010\u0004J*\u0010/\u001a\u0004\u0018\u00010\r2\u000e\u0010\u000b\u001a\n\u0012\u0006\b\u0001\u0012\u00020\r0\f2\u0006\u00100\u001a\u0002012\u0006\u0010\u001a\u001a\u00020\u001bH\u0016J\b\u00102\u001a\u00020\u000fH\u0014J\b\u00103\u001a\u00020\u000fH\u0014R\u0010\u0010\u0003\u001a\u0004\u0018\u00010\u0004X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0005\u001a\u0004\u0018\u00010\u0004X\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0006\u001a\b\u0012\u0004\u0012\u00020\b0\u0007X\u0082\u0004¢\u0006\u0002\n\u0000¨\u00066"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/common/DetailsActivity;", "Lcom/lumiyaviewer/lumiya/ui/common/ConnectedActivity;", "()V", "defaultSubTitle", "", "defaultTitle", "detailsStack", "Ljava/util/ArrayList;", "Lcom/lumiyaviewer/lumiya/ui/common/DetailsActivity$DetailsStackEntry;", "acceptsDetailFragment", "", "cls", "Ljava/lang/Class;", "Landroidx/fragment/app/Fragment;", "addDetailsToStack", "", "fragmentManager", "Landroidx/fragment/app/FragmentManager;", "clearDetailsStack", "closeDetailsFragment", "fragment", "getCurrentDetailsFragment", "goBack", "handleBackPressed", "isRootDetailsFragment", "onCreate", "bundle", "Landroid/os/Bundle;", "onDetailsStackEmpty", "onFragmentTitleUpdated", "onPostCreate", "onRequestPermissionsResult", "i", "", "strArr", "", "ints", "", "(I[Ljava/lang/String;[I)V", "onSaveInstanceState", "removeAllDetails", "replaceDetailsFragment", "setActivityTitle", "str", "str2", "setCurrentDetailsArguments", "setDefaultTitle", "showDetailsFragment", "intent", "Landroid/content/Intent;", "updateTitle", "updateTitleNoDetails", "Companion", "DetailsStackEntry", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class DetailsActivity extends ConnectedActivity {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    public static final String DEFAULT_DETAILS_FRAGMENT_TAG = "defaultDetails";
    private static final String DEFAULT_SUBTITLE_TAG = "DetailsActivity:defaultSubTitle";
    private static final String DEFAULT_TITLE_TAG = "DetailsActivity:defaultTitle";
    private static final String DETAILS_STACK_TAG = "DetailsActivity:DetailsStack";
    private String defaultSubTitle;
    private String defaultTitle;
    private final ArrayList<DetailsStackEntry> detailsStack = new ArrayList<>();

    @JvmStatic
    public static final void showDetails(Activity activity, FragmentActivityFactory fragmentActivityFactory, Bundle bundle) {
        INSTANCE.showDetails(activity, fragmentActivityFactory, bundle);
    }

    @JvmStatic
    public static final boolean showEmbeddedDetails(Activity activity, Class<? extends Fragment> cls, Bundle bundle) {
        return INSTANCE.showEmbeddedDetails(activity, cls, bundle);
    }

    /* JADX INFO: compiled from: DetailsActivity.kt */
    @Metadata(d1 = {"\u0000<\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0004\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\"\u0010\b\u001a\u00020\t2\b\u0010\n\u001a\u0004\u0018\u00010\u000b2\u0006\u0010\f\u001a\u00020\r2\u0006\u0010\u000e\u001a\u00020\u000fH\u0007J(\u0010\u0010\u001a\u00020\u00112\u0006\u0010\n\u001a\u00020\u000b2\u000e\u0010\u0012\u001a\n\u0012\u0006\b\u0001\u0012\u00020\u00140\u00132\u0006\u0010\u000e\u001a\u00020\u000fH\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000¨\u0006\u0015"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/common/DetailsActivity$Companion;", "", "()V", "DEFAULT_DETAILS_FRAGMENT_TAG", "", "DEFAULT_SUBTITLE_TAG", "DEFAULT_TITLE_TAG", "DETAILS_STACK_TAG", "showDetails", "", "activity", "Landroid/app/Activity;", "fragmentActivityFactory", "Lcom/lumiyaviewer/lumiya/ui/common/FragmentActivityFactory;", "bundle", "Landroid/os/Bundle;", "showEmbeddedDetails", "", "cls", "Ljava/lang/Class;", "Landroidx/fragment/app/Fragment;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final void showDetails(Activity activity, FragmentActivityFactory fragmentActivityFactory, Bundle bundle) {
            Intrinsics.checkNotNullParameter(fragmentActivityFactory, "fragmentActivityFactory");
            Intrinsics.checkNotNullParameter(bundle, "bundle");
            if (activity == null || showEmbeddedDetails(activity, fragmentActivityFactory.getFragmentClass(), bundle)) {
                return;
            }
            activity.startActivity(fragmentActivityFactory.createIntent(activity, bundle));
        }

        @JvmStatic
        public final boolean showEmbeddedDetails(Activity activity, Class<? extends Fragment> cls, Bundle bundle) {
            Intrinsics.checkNotNullParameter(activity, "activity");
            Intrinsics.checkNotNullParameter(cls, "cls");
            Intrinsics.checkNotNullParameter(bundle, "bundle");
            if (!(activity instanceof DetailsActivity) || !((DetailsActivity) activity).acceptsDetailFragment(cls)) {
                return false;
            }
            Intent intent = ((DetailsActivity) activity).getIntent();
            Intrinsics.checkNotNullExpressionValue(intent, "getIntent(...)");
            ((DetailsActivity) activity).showDetailsFragment(cls, intent, bundle);
            return true;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: compiled from: DetailsActivity.kt */
    @Metadata(d1 = {"\u0000N\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0003\b\u0002\u0018\u0000 \u001e2\u00020\u0001:\u0001\u001eB\u000f\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004B\u000f\b\u0016\u0012\u0006\u0010\u0005\u001a\u00020\u0006¢\u0006\u0002\u0010\u0007J\b\u0010\u0017\u001a\u00020\u0018H\u0016J\u000e\u0010\u0011\u001a\u00020\u00062\u0006\u0010\u0019\u001a\u00020\u001aJ\u0018\u0010\u001b\u001a\u00020\u001c2\u0006\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u001d\u001a\u00020\u0018H\u0016R\u0013\u0010\b\u001a\u0004\u0018\u00010\t¢\u0006\b\n\u0000\u001a\u0004\b\n\u0010\u000bR\u0011\u0010\f\u001a\u00020\r¢\u0006\b\n\u0000\u001a\u0004\b\u000e\u0010\u000fR\u0019\u0010\u0005\u001a\n\u0012\u0004\u0012\u00020\u0006\u0018\u00010\u0010¢\u0006\b\n\u0000\u001a\u0004\b\u0011\u0010\u0012R\u0013\u0010\u0013\u001a\u0004\u0018\u00010\u0014¢\u0006\b\n\u0000\u001a\u0004\b\u0015\u0010\u0016¨\u0006\u001f"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/common/DetailsActivity$DetailsStackEntry;", "Landroid/os/Parcelable;", "parcel", "Landroid/os/Parcel;", "(Landroid/os/Parcel;)V", "fragment", "Landroidx/fragment/app/Fragment;", "(Landroidx/fragment/app/Fragment;)V", "arguments", "Landroid/os/Bundle;", "getArguments", "()Landroid/os/Bundle;", "className", "", "getClassName", "()Ljava/lang/String;", "Ljava/lang/ref/SoftReference;", "getFragment", "()Ljava/lang/ref/SoftReference;", "savedState", "Landroidx/fragment/app/Fragment$SavedState;", "getSavedState", "()Landroidx/fragment/app/Fragment$SavedState;", "describeContents", "", "context", "Landroid/content/Context;", "writeToParcel", "", "i", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    static final class DetailsStackEntry implements Parcelable {
        private final Bundle arguments;
        private final String className;
        private final SoftReference<Fragment> fragment;
        private final Fragment.SavedState savedState;
        public static final Parcelable.Creator<DetailsStackEntry> CREATOR = new Parcelable.Creator<DetailsStackEntry>() { // from class: com.lumiyaviewer.lumiya.ui.common.DetailsActivity$DetailsStackEntry$Companion$CREATOR$1
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // android.os.Parcelable.Creator
            public DetailsActivity.DetailsStackEntry createFromParcel(Parcel parcel) {
                Intrinsics.checkNotNullParameter(parcel, "parcel");
                return new DetailsActivity.DetailsStackEntry(parcel);
            }

            /* JADX WARN: Can't rename method to resolve collision */
            @Override // android.os.Parcelable.Creator
            public DetailsActivity.DetailsStackEntry[] newArray(int i) {
                return new DetailsActivity.DetailsStackEntry[i];
            }
        };

        public final Bundle getArguments() {
            return this.arguments;
        }

        public final String getClassName() {
            return this.className;
        }

        public final SoftReference<Fragment> getFragment() {
            return this.fragment;
        }

        public final Fragment.SavedState getSavedState() {
            return this.savedState;
        }

        public DetailsStackEntry(Parcel parcel) {
            Bundle bundle;
            Bundle bundle2;
            Intrinsics.checkNotNullParameter(parcel, "parcel");
            Fragment.SavedState savedState = null;
            this.fragment = null;
            String string = parcel.readString();
            Intrinsics.checkNotNull(string);
            this.className = string;
            if (parcel.readByte() != 0) {
                bundle = parcel.readBundle(getClass().getClassLoader());
            } else {
                bundle = null;
            }
            this.arguments = bundle;
            if (parcel.readByte() != 0 && (bundle2 = parcel.readBundle(getClass().getClassLoader())) != null) {
                savedState = (Fragment.SavedState) bundle2.getParcelable("savedState");
            }
            this.savedState = savedState;
        }

        public DetailsStackEntry(Fragment fragment) {
            Fragment.SavedState savedStateSaveFragmentInstanceState;
            Intrinsics.checkNotNullParameter(fragment, "fragment");
            this.fragment = new SoftReference<>(fragment);
            String name = fragment.getClass().getName();
            Intrinsics.checkNotNullExpressionValue(name, "getName(...)");
            this.className = name;
            this.arguments = fragment.getArguments();
            FragmentManager fragmentManager = fragment.getFragmentManager();
            if (fragmentManager != null) {
                savedStateSaveFragmentInstanceState = fragmentManager.saveFragmentInstanceState(fragment);
            } else {
                savedStateSaveFragmentInstanceState = null;
            }
            this.savedState = savedStateSaveFragmentInstanceState;
        }

        @Override // android.os.Parcelable
        public int describeContents() {
            return 0;
        }

        public final Fragment getFragment(Context context) {
            Intrinsics.checkNotNullParameter(context, "context");
            SoftReference<Fragment> softReference = this.fragment;
            Fragment fragment = softReference != null ? softReference.get() : null;
            if (fragment == null) {
                fragment = Fragment.instantiate(context, this.className, this.arguments);
                if (this.savedState != null) {
                    fragment.setInitialSavedState(this.savedState);
                }
            }
            return fragment;
        }

        @Override // android.os.Parcelable
        public void writeToParcel(Parcel parcel, int i) {
            Intrinsics.checkNotNullParameter(parcel, "parcel");
            parcel.writeString(this.className);
            if (this.arguments != null) {
                parcel.writeByte((byte) 1);
                parcel.writeBundle(this.arguments);
            } else {
                parcel.writeByte((byte) 0);
            }
            if (this.savedState == null) {
                parcel.writeByte((byte) 0);
                return;
            }
            parcel.writeByte((byte) 1);
            Bundle bundle = new Bundle();
            bundle.putParcelable("savedState", this.savedState);
            parcel.writeBundle(bundle);
        }
    }

    // Build 9.58 (R4): latest details arguments that
    // could not be applied because a detail page (not
    // the list) was showing in split screen. Applied
    // to the list fragment when Back restores it, so
    // search/folder changes made under a detail are
    // not lost to a stale list.
    private Class<? extends Fragment> pendingDetailsClass;
    private Bundle pendingDetailsArguments;

    private final boolean goBack(FragmentManager fragmentManager) {
        Debug.Printf("DetailsActivity: goBack, detailsStack size %d", Integer.valueOf(this.detailsStack.size()));
        if (this.detailsStack.size() == 0) {
            boolean onDetailsStackEmpty = onDetailsStackEmpty();
            Debug.Printf("DetailsActivity: goBack, onDetailsStackEmpty: really empty: %b", Boolean.valueOf(onDetailsStackEmpty));
            return !onDetailsStackEmpty;
        }
        DetailsStackEntry detailsStackEntryRemove = this.detailsStack.remove(this.detailsStack.size() - 1);
        Intrinsics.checkNotNullExpressionValue(detailsStackEntryRemove, "removeAt(...)");
        DetailsStackEntry remove = detailsStackEntryRemove;
        FragmentTransaction beginTransaction = fragmentManager.beginTransaction();
        Intrinsics.checkNotNullExpressionValue(beginTransaction, "beginTransaction(...)");
        Fragment restored = remove.getFragment(this);
        beginTransaction.replace(R.id.details, restored);
        beginTransaction.commit();
        if (this.pendingDetailsArguments != null
                && this.pendingDetailsClass != null
                && this.pendingDetailsClass.isInstance(restored)
                && restored instanceof ReloadableFragment) {
            ((ReloadableFragment) restored).setFragmentArgs(
                    getIntent(), this.pendingDetailsArguments);
            this.pendingDetailsArguments = null;
            this.pendingDetailsClass = null;
        }
        updateTitle();
        return true;
    }

    protected boolean acceptsDetailFragment(Class<? extends Fragment> cls) {
        Intrinsics.checkNotNullParameter(cls, "cls");
        return true;
    }

    protected void addDetailsToStack(FragmentManager fragmentManager) {
        Intrinsics.checkNotNullParameter(fragmentManager, "fragmentManager");
        Fragment findFragmentById = fragmentManager.findFragmentById(R.id.details);
        if (findFragmentById != null) {
            this.detailsStack.add(new DetailsStackEntry(findFragmentById));
        }
    }

    public final void clearDetailsStack() {
        this.detailsStack.clear();
    }

    public boolean closeDetailsFragment(Fragment fragment) {
        Intrinsics.checkNotNullParameter(fragment, "fragment");
        FragmentManager supportFragmentManager = getSupportFragmentManager();
        Intrinsics.checkNotNullExpressionValue(supportFragmentManager, "getSupportFragmentManager(...)");
        if (supportFragmentManager.findFragmentById(R.id.details) == fragment) {
            return goBack(supportFragmentManager);
        }
        return false;
    }

    public Fragment getCurrentDetailsFragment() {
        FragmentManager supportFragmentManager = getSupportFragmentManager();
        Intrinsics.checkNotNullExpressionValue(supportFragmentManager, "getSupportFragmentManager(...)");
        Fragment findFragmentById = supportFragmentManager.findFragmentById(R.id.details);
        if (findFragmentById != null && findFragmentById.isAdded() && !findFragmentById.isDetached() && !findFragmentById.isHidden()) {
            return findFragmentById;
        }
        return null;
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // com.lumiyaviewer.lumiya.ui.common.ConnectedActivity
    protected boolean handleBackPressed() {
        FragmentManager supportFragmentManager = getSupportFragmentManager();
        Intrinsics.checkNotNullExpressionValue(supportFragmentManager, "getSupportFragmentManager(...)");
        Fragment fragmentFindFragmentById = supportFragmentManager.findFragmentById(R.id.details);
        if ((fragmentFindFragmentById instanceof BackButtonHandler) && fragmentFindFragmentById.isAdded() && !fragmentFindFragmentById.isDetached() && ((BackButtonHandler) fragmentFindFragmentById).onBackButtonPressed()) {
            return true;
        }
        // Build 9.58 (R1): the one-panel list lives in
        // the selector pane; its back layers (selection/
        // drill/search/filter) must get Back before the
        // activity finishes. Handlers refuse while a
        // detail page owns the screen.
        Fragment selectorFragment = supportFragmentManager.findFragmentById(R.id.selector);
        if ((selectorFragment instanceof BackButtonHandler) && selectorFragment.isAdded() && !selectorFragment.isDetached() && !selectorFragment.isHidden() && ((BackButtonHandler) selectorFragment).onBackButtonPressed()) {
            return true;
        }
        if (supportFragmentManager.getBackStackEntryCount() != 0) {
            return false;
        }
        return goBack(supportFragmentManager);
    }

    protected boolean isRootDetailsFragment(Class<? extends Fragment> cls) {
        Intrinsics.checkNotNullParameter(cls, "cls");
        return true;
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.ConnectedActivity, com.lumiyaviewer.lumiya.ui.common.ThemedActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        if (bundle != null) {
            ArrayList parcelableArrayList = bundle.getParcelableArrayList(DETAILS_STACK_TAG);
            if (parcelableArrayList != null) {
                this.detailsStack.addAll(parcelableArrayList);
            }
            this.defaultTitle = bundle.getString(DEFAULT_TITLE_TAG);
            this.defaultSubTitle = bundle.getString(DEFAULT_SUBTITLE_TAG);
        }
    }

    protected boolean onDetailsStackEmpty() {
        FragmentManager supportFragmentManager = getSupportFragmentManager();
        Intrinsics.checkNotNullExpressionValue(supportFragmentManager, "getSupportFragmentManager(...)");
        Fragment findFragmentById = supportFragmentManager.findFragmentById(R.id.details);
        if (findFragmentById == null) {
            return true;
        }
        FragmentTransaction beginTransaction = supportFragmentManager.beginTransaction();
        Intrinsics.checkNotNullExpressionValue(beginTransaction, "beginTransaction(...)");
        beginTransaction.remove(findFragmentById);
        beginTransaction.commit();
        updateTitle();
        return false;
    }

    public final void onFragmentTitleUpdated() {
        updateTitle();
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.ConnectedActivity, androidx.appcompat.app.AppCompatActivity, android.app.Activity
    protected void onPostCreate(Bundle bundle) {
        super.onPostCreate(bundle);
        updateTitle();
    }

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, android.app.Activity
    public void onRequestPermissionsResult(int i, String[] strArr, int[] ints) {
        Intrinsics.checkNotNullParameter(strArr, "strArr");
        Intrinsics.checkNotNullParameter(ints, "ints");
        super.onRequestPermissionsResult(i, strArr, ints);
        List<Fragment> fragments = getSupportFragmentManager().getFragments();
        Intrinsics.checkNotNullExpressionValue(fragments, "getFragments(...)");
        for (Fragment fragment : fragments) {
            fragment.onRequestPermissionsResult(i, strArr, ints);
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.ConnectedActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onSaveInstanceState(Bundle bundle) {
        Intrinsics.checkNotNullParameter(bundle, "bundle");
        bundle.putParcelableArrayList(DETAILS_STACK_TAG, this.detailsStack);
        bundle.putString(DEFAULT_TITLE_TAG, this.defaultTitle);
        bundle.putString(DEFAULT_SUBTITLE_TAG, this.defaultSubTitle);
        super.onSaveInstanceState(bundle);
    }

    protected final void removeAllDetails() {
        FragmentManager supportFragmentManager = getSupportFragmentManager();
        Intrinsics.checkNotNullExpressionValue(supportFragmentManager, "getSupportFragmentManager(...)");
        if (supportFragmentManager.findFragmentById(R.id.details) != null) {
            clearDetailsStack();
            goBack(supportFragmentManager);
        }
    }

    protected void replaceDetailsFragment(FragmentManager fragmentManager, Fragment fragment) {
        Intrinsics.checkNotNullParameter(fragmentManager, "fragmentManager");
        Intrinsics.checkNotNullParameter(fragment, "fragment");
        FragmentTransaction beginTransaction = fragmentManager.beginTransaction();
        Intrinsics.checkNotNullExpressionValue(beginTransaction, "beginTransaction(...)");
        beginTransaction.setCustomAnimations(R.anim.slide_from_right, 0, 0, R.anim.slide_to_right);
        beginTransaction.replace(R.id.details, fragment);
        beginTransaction.setTransition(FragmentTransaction.TRANSIT_FRAGMENT_OPEN);
        beginTransaction.commit();
        updateTitle();
    }

    protected final void setActivityTitle(String str, String str2) {
        ActionBar supportActionBar = getSupportActionBar();
        Debug.Printf("updateTitle: title '%s' actionBar %s", str, supportActionBar);
        if (supportActionBar != null) {
            supportActionBar.setTitle(str);
            supportActionBar.setSubtitle(str2);
        }
        setTitle(str);
    }

    /* JADX WARN: Multi-variable type inference failed */
    public boolean setCurrentDetailsArguments(Class<? extends Fragment> cls, Bundle bundle) {
        Intrinsics.checkNotNullParameter(cls, "cls");
        Intrinsics.checkNotNullParameter(bundle, "bundle");
        FragmentManager supportFragmentManager = getSupportFragmentManager();
        Intrinsics.checkNotNullExpressionValue(supportFragmentManager, "getSupportFragmentManager(...)");
        Fragment fragmentFindFragmentById = supportFragmentManager.findFragmentById(R.id.details);
        if (fragmentFindFragmentById == null || !cls.isInstance(fragmentFindFragmentById) || !(fragmentFindFragmentById instanceof ReloadableFragment) || fragmentFindFragmentById.getArguments() == null) {
            // Build 9.58 (R4): queue instead of dropping;
            // applied when Back restores the list.
            this.pendingDetailsClass = cls;
            this.pendingDetailsArguments = bundle;
            return false;
        }
        this.pendingDetailsClass = null;
        this.pendingDetailsArguments = null;
        ((ReloadableFragment) fragmentFindFragmentById).setFragmentArgs(getIntent(), bundle);
        return true;
    }

    public final void setDefaultTitle(String defaultTitle, String defaultSubTitle) {
        this.defaultTitle = defaultTitle;
        this.defaultSubTitle = defaultSubTitle;
        updateTitle();
    }

    /* JADX WARN: Multi-variable type inference failed */
    public Fragment showDetailsFragment(Class<? extends Fragment> cls, Intent intent, Bundle bundle) {
        Intrinsics.checkNotNullParameter(cls, "cls");
        Intrinsics.checkNotNullParameter(intent, "intent");
        Intrinsics.checkNotNullParameter(bundle, "bundle");
        Debug.Printf("DetailsActivity: fragmentClass %s, intent %s, arguments %s", cls.toString(), intent, bundle);
        FragmentManager supportFragmentManager = getSupportFragmentManager();
        Intrinsics.checkNotNullExpressionValue(supportFragmentManager, "getSupportFragmentManager(...)");
        boolean isRootDetailsFragment = isRootDetailsFragment(cls);
        Fragment fragmentFindFragmentById = supportFragmentManager.findFragmentById(R.id.details);
        Debug.Printf("DetailsActivity: isRootFragment %b existing fragment: %s", Boolean.valueOf(isRootDetailsFragment), fragmentFindFragmentById);
        if (fragmentFindFragmentById != null) {
            Debug.Printf("DetailsActivity: is good instance: %b", Boolean.valueOf(cls.isInstance(fragmentFindFragmentById)));
            Debug.Printf("DetailsActivity: is reloadable: %b", Boolean.valueOf(fragmentFindFragmentById instanceof ReloadableFragment));
            Debug.Printf("DetailsActivity: has arguments: %s", fragmentFindFragmentById.getArguments());
        }
        if (fragmentFindFragmentById != null && fragmentFindFragmentById.isVisible() && cls.isInstance(fragmentFindFragmentById) && (fragmentFindFragmentById instanceof ReloadableFragment) && fragmentFindFragmentById.getArguments() != null) {
            ((ReloadableFragment) fragmentFindFragmentById).setFragmentArgs(intent, bundle);
            invalidateOptionsMenu();
            return fragmentFindFragmentById;
        }
        if (isRootDetailsFragment) {
            clearDetailsStack();
        } else {
            addDetailsToStack(supportFragmentManager);
        }
        try {
            Fragment fragmentNewInstance = cls.getDeclaredConstructor(new Class[0]).newInstance(new Object[0]);
            if (fragmentNewInstance instanceof ReloadableFragment) {
                fragmentNewInstance.setArguments(new Bundle());
                ((ReloadableFragment) fragmentNewInstance).setFragmentArgs(intent, bundle);
            } else {
                fragmentNewInstance.setArguments(bundle);
            }
            Intrinsics.checkNotNull(fragmentNewInstance);
            replaceDetailsFragment(supportFragmentManager, fragmentNewInstance);
            return fragmentNewInstance;
        } catch (Exception e) {
            Debug.Warning(e);
            return fragmentFindFragmentById;
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    protected void updateTitle() {
        boolean handled = false;
        FragmentManager fragmentManager = getSupportFragmentManager();
        Intrinsics.checkNotNullExpressionValue(fragmentManager, "getSupportFragmentManager(...)");
        Fragment fragmentFindFragmentById = fragmentManager.findFragmentById(R.id.details);
        Debug.Printf("updateTitle: detailsFragment %s", fragmentFindFragmentById);
        if (fragmentFindFragmentById instanceof FragmentHasTitle) {
            Debug.Printf("updateTitle: detailsFragment added %b hidden %b detached %b", Boolean.valueOf(fragmentFindFragmentById.isAdded()), Boolean.valueOf(fragmentFindFragmentById.isHidden()), Boolean.valueOf(fragmentFindFragmentById.isDetached()));
            if (fragmentFindFragmentById.isAdded() && !fragmentFindFragmentById.isHidden() && !fragmentFindFragmentById.isDetached()) {
                String title = ((FragmentHasTitle) fragmentFindFragmentById).getTitle();
                String subTitle = ((FragmentHasTitle) fragmentFindFragmentById).getSubTitle();
                Debug.Printf("updateTitle: got title '%s', subtitle '%s'", title, subTitle);
                if (title != null) {
                    setActivityTitle(title, subTitle);
                    handled = true;
                }
            }
        }
        if (!handled) {
            updateTitleNoDetails();
        }
    }

    protected void updateTitleNoDetails() {
        if (this.defaultTitle != null) {
            setActivityTitle(this.defaultTitle, this.defaultSubTitle);
        }
    }
}
