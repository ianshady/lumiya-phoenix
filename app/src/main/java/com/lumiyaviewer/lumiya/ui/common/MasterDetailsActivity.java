package com.lumiyaviewer.lumiya.ui.common;

import android.content.Intent;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.LumiyaApp;
import com.lumiyaviewer.lumiya.phoenix.R;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: MasterDetailsActivity.kt */
/* JADX INFO: loaded from: classes8.dex */
@Metadata(d1 = {"\u0000D\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0005\b&\u0018\u0000 \u001e2\u00020\u0001:\u0001\u001eB\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\u0005\u001a\u00020\u0006H$J\u001e\u0010\u0007\u001a\u0004\u0018\u00010\b2\b\u0010\t\u001a\u0004\u0018\u00010\b2\b\u0010\n\u001a\u0004\u0018\u00010\bH\u0014J\u0018\u0010\u000b\u001a\u00020\u00042\u000e\u0010\f\u001a\n\u0012\u0006\b\u0001\u0012\u00020\u000e0\rH\u0014J\u0018\u0010\u000f\u001a\u00020\u00042\u000e\u0010\f\u001a\n\u0012\u0006\b\u0001\u0012\u00020\u000e0\rH\u0014J\u0006\u0010\u0003\u001a\u00020\u0004J\u0012\u0010\u0010\u001a\u00020\u00112\b\u0010\t\u001a\u0004\u0018\u00010\bH\u0014J\u001a\u0010\u0012\u001a\u00020\u000e2\u0006\u0010\u0013\u001a\u00020\u00142\b\u0010\t\u001a\u0004\u0018\u00010\bH$J\b\u0010\u0015\u001a\u00020\u0004H\u0014J\u0010\u0010\u0016\u001a\u00020\u00112\u0006\u0010\u0013\u001a\u00020\u0014H\u0014J\u0010\u0010\u0017\u001a\u00020\u00112\u0006\u0010\t\u001a\u00020\bH\u0014J\u0018\u0010\u0018\u001a\u00020\u00112\u0006\u0010\u0019\u001a\u00020\u001a2\u0006\u0010\u001b\u001a\u00020\u000eH\u0014J*\u0010\u001c\u001a\u0004\u0018\u00010\u000e2\u000e\u0010\f\u001a\n\u0012\u0006\b\u0001\u0012\u00020\u000e0\r2\u0006\u0010\u0013\u001a\u00020\u00142\u0006\u0010\t\u001a\u00020\bH\u0016J\b\u0010\u001d\u001a\u00020\u0011H\u0014R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u001f"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/common/MasterDetailsActivity;", "Lcom/lumiyaviewer/lumiya/ui/common/DetailsActivity;", "()V", "isSplitScreen", "", "getDetailsFragmentFactory", "Lcom/lumiyaviewer/lumiya/ui/common/FragmentActivityFactory;", "getNewDetailsFragmentArguments", "Landroid/os/Bundle;", "bundle", "bundle2", "isAlwaysImplicitFragment", "cls", "Ljava/lang/Class;", "Landroidx/fragment/app/Fragment;", "isRootDetailsFragment", "onCreate", "", "onCreateMasterFragment", "intent", "Landroid/content/Intent;", "onDetailsStackEmpty", "onNewIntent", "onSaveInstanceState", "replaceDetailsFragment", "fragmentManager", "Landroidx/fragment/app/FragmentManager;", "fragment", "showDetailsFragment", "updateTitleNoDetails", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public abstract class MasterDetailsActivity extends DetailsActivity {
    public static final String FROM_SAME_ACTIVITY = "fromSameActivity";
    private static final String IMPLICIT_DETAILS_TAG = "MasterDetailsActivityIsImplicitDetails";
    public static final String INTENT_SELECTION_KEY = "selection";
    public static final String WEAK_SELECTION_KEY = "weakSelection";
    private boolean isSplitScreen;

    /* JADX INFO: renamed from: getDetailsFragmentFactory */
    protected abstract FragmentActivityFactory getInventoryDetailsFragmentFactory();

    protected abstract Fragment onCreateMasterFragment(Intent intent, Bundle bundle);

    protected Bundle getNewDetailsFragmentArguments(Bundle bundle, Bundle bundle2) {
        return bundle2;
    }

    protected boolean isAlwaysImplicitFragment(Class<? extends Fragment> cls) {
        Intrinsics.checkNotNullParameter(cls, "cls");
        return false;
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.DetailsActivity
    protected boolean isRootDetailsFragment(Class<? extends Fragment> cls) {
        Intrinsics.checkNotNullParameter(cls, "cls");
        return getInventoryDetailsFragmentFactory().getFragmentClass().isAssignableFrom(cls);
    }

    /* JADX INFO: renamed from: isSplitScreen, reason: from getter */
    public final boolean getIsSplitScreen() {
        return this.isSplitScreen;
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // com.lumiyaviewer.lumiya.ui.common.DetailsActivity, com.lumiyaviewer.lumiya.ui.common.ConnectedActivity, com.lumiyaviewer.lumiya.ui.common.ThemedActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle bundle) {
        boolean hasExplicitDetails;
        boolean hasSelection;
        Bundle selectionArgs;
        Bundle arguments = null;
        Bundle detailsArguments;
        String string;
        Bundle weakExtra;
        Bundle extra;
        super.onCreate(bundle);
        this.isSplitScreen = LumiyaApp.INSTANCE.isSplitScreenNeeded(this);
        if (this.isSplitScreen) {
            setContentView(R.layout.split_two_panels);
        } else {
            setContentView(R.layout.split_one_panel);
        }
        Debug.Printf("MasterDetailsActivity: hasSelectorView = %b, sel fragment %b, hasDetailsView = %b, details fragment %b", Boolean.valueOf(findViewById(R.id.selector) != null), Boolean.valueOf(getSupportFragmentManager().findFragmentById(R.id.selector) != null), Boolean.valueOf(findViewById(R.id.details) != null), Boolean.valueOf(getSupportFragmentManager().findFragmentById(R.id.details) != null));
        Debug.Printf("MasterDetailsActivity: intent = %s", getIntent());
        FragmentTransaction fragmentTransactionBeginTransaction = getSupportFragmentManager().beginTransaction();
        Intrinsics.checkNotNullExpressionValue(fragmentTransactionBeginTransaction, "beginTransaction(...)");
        Fragment fragmentById = getSupportFragmentManager().findFragmentById(R.id.selector);
        Fragment fragmentById2 = getSupportFragmentManager().findFragmentById(R.id.details);
        Bundle arguments3 = fragmentById2 != null ? fragmentById2.getArguments() : null;
        if (fragmentById2 == null || arguments3 == null) {
            hasExplicitDetails = false;
        } else {
            Debug.Printf("MasterDetailsActivity: implicit details tag = %b", Boolean.valueOf(arguments3.getBoolean(IMPLICIT_DETAILS_TAG, false)));
            hasExplicitDetails = !arguments3.getBoolean(IMPLICIT_DETAILS_TAG, false);
        }
        Debug.Printf("MasterDetailsActivity: hasExplicitDetails = %b", Boolean.valueOf(hasExplicitDetails));
        Bundle strongSelection = null;
        if (!hasExplicitDetails && bundle == null && (extra = getIntent().getBundleExtra(INTENT_SELECTION_KEY)) != null) {
            strongSelection = extra;
            hasExplicitDetails = true;
        }
        if (hasExplicitDetails || bundle != null || !this.isSplitScreen || (weakExtra = getIntent().getBundleExtra(WEAK_SELECTION_KEY)) == null) {
            hasSelection = hasExplicitDetails;
            selectionArgs = strongSelection;
        } else {
            selectionArgs = weakExtra;
            hasSelection = true;
        }
        boolean selectorVisible = this.isSplitScreen || !hasSelection;
        if (selectorVisible) {
            if (fragmentById == null || (string = fragmentById.toString()) == null) {
                string = "null";
            }
            Debug.Printf("MasterDetailsActivity: existing fragment %s", string);
            if (fragmentById != null) {
                Debug.Printf("MasterDetailsActivity: existing fragment is %s", fragmentById.isVisible() ? "visible" : "not visible");
                if (fragmentById.isDetached()) {
                    fragmentTransactionBeginTransaction.attach(fragmentById);
                } else if (fragmentById.isHidden()) {
                    fragmentTransactionBeginTransaction.show(fragmentById);
                }
            } else {
                Intent intent = getIntent();
                Intrinsics.checkNotNullExpressionValue(intent, "getIntent(...)");
                fragmentTransactionBeginTransaction.add(R.id.selector, onCreateMasterFragment(intent, selectionArgs));
            }
        } else if (fragmentById != null && !fragmentById.isDetached()) {
            fragmentTransactionBeginTransaction.detach(fragmentById);
        }
        boolean detailsVisible = !this.isSplitScreen ? hasSelection : true;
        Debug.Printf("MasterDetailsActivity: selectorVisible %b, detailsVisible %b, hasExplicitDetails %b", Boolean.valueOf(selectorVisible), Boolean.valueOf(detailsVisible), Boolean.valueOf(hasSelection));
        if (detailsVisible) {
            if (fragmentById2 == null) {
                Debug.Printf("MasterDetailsActivity: creating new details fragment", new Object[0]);
                if (fragmentById != null) {
                    try {
                        arguments = fragmentById.getArguments();
                    } catch (Exception e) {
                        Debug.Warning(e);
                    }
                } else {
                    arguments = null;
                }
                Bundle masterArguments = arguments;
                Bundle newDetailsFragmentArguments = getNewDetailsFragmentArguments(masterArguments, selectionArgs);
                Fragment fragmentNewInstance;
                try {
                    fragmentNewInstance = getInventoryDetailsFragmentFactory().getFragmentClass().getDeclaredConstructor(new Class[0]).newInstance(new Object[0]);
                } catch (ReflectiveOperationException e) {
                    throw new RuntimeException(e);
                }
                if (fragmentNewInstance instanceof ReloadableFragment) {
                    fragmentNewInstance.setArguments(new Bundle());
                    ((ReloadableFragment) fragmentNewInstance).setFragmentArgs(getIntent(), newDetailsFragmentArguments);
                } else {
                    fragmentNewInstance.setArguments(newDetailsFragmentArguments);
                }
                if (!hasSelection && (detailsArguments = fragmentNewInstance.getArguments()) != null) {
                    detailsArguments.putBoolean(IMPLICIT_DETAILS_TAG, true);
                }
                Debug.Printf("MasterDetailsActivity: adding new details fragment: %s", fragmentNewInstance);
                fragmentTransactionBeginTransaction.add(R.id.details, fragmentNewInstance, DetailsActivity.DEFAULT_DETAILS_FRAGMENT_TAG);
            } else {
                Debug.Printf("MasterDetailsActivity: not creating new details fragment. existing is detached: %b (%s)", Boolean.valueOf(fragmentById2.isDetached()), fragmentById2);
                if (fragmentById2.isDetached()) {
                    fragmentTransactionBeginTransaction.attach(fragmentById2);
                }
            }
        } else if (fragmentById2 != null && !fragmentById2.isDetached()) {
            fragmentTransactionBeginTransaction.remove(fragmentById2);
        }
        if (fragmentTransactionBeginTransaction.isEmpty()) {
            return;
        }
        fragmentTransactionBeginTransaction.commit();
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.DetailsActivity
    protected boolean onDetailsStackEmpty() {
        if (this.isSplitScreen) {
            return true;
        }
        FragmentManager supportFragmentManager = getSupportFragmentManager();
        Intrinsics.checkNotNullExpressionValue(supportFragmentManager, "getSupportFragmentManager(...)");
        Fragment findFragmentById = supportFragmentManager.findFragmentById(R.id.details);
        if (findFragmentById == null || findFragmentById.isDetached()) {
            return true;
        }
        Debug.Printf("MasterDetailsFragment: onDetailsStackEmpty has detailsFragment (%s), detached: %b", findFragmentById, Boolean.valueOf(findFragmentById.isDetached()));
        FragmentTransaction beginTransaction = supportFragmentManager.beginTransaction();
        Intrinsics.checkNotNullExpressionValue(beginTransaction, "beginTransaction(...)");
        beginTransaction.setCustomAnimations(android.R.anim.fade_in, R.anim.slide_to_right, 0, android.R.anim.fade_out);
        beginTransaction.remove(findFragmentById);
        Fragment fragmentById = supportFragmentManager.findFragmentById(R.id.selector);
        Debug.Printf("MasterDetailsFragment: existing selector %b, detached %b, hidden %b", Boolean.valueOf(fragmentById != null), Boolean.valueOf(fragmentById != null ? fragmentById.isDetached() : false), Boolean.valueOf(fragmentById != null ? fragmentById.isHidden() : false));
        if (fragmentById == null) {
            Intent intent = getIntent();
            Intrinsics.checkNotNullExpressionValue(intent, "getIntent(...)");
            beginTransaction.add(R.id.selector, onCreateMasterFragment(intent, null));
        } else {
            if (fragmentById.isDetached()) {
                beginTransaction.attach(fragmentById);
            }
            if (fragmentById.isHidden()) {
                beginTransaction.show(fragmentById);
            }
        }
        beginTransaction.commit();
        updateTitle();
        return false;
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.ConnectedActivity, androidx.activity.ComponentActivity, android.app.Activity
    protected void onNewIntent(Intent intent) {
        Intrinsics.checkNotNullParameter(intent, "intent");
        super.onNewIntent(intent);
        // Build 9.58 (R7): keep the activity intent
        // current; mode/agent extras are read from it.
        setIntent(intent);
        Debug.Printf("MasterDetailsActivity: onNewIntent, intent = %s", intent);
        Bundle bundle = intent.hasExtra(INTENT_SELECTION_KEY) ? intent.getBundleExtra(INTENT_SELECTION_KEY) : null;
        Bundle bundle2 = intent.hasExtra(WEAK_SELECTION_KEY) ? intent.getBundleExtra(WEAK_SELECTION_KEY) : null;
        if (bundle != null) {
            DetailsActivity.INSTANCE.showDetails(this, getInventoryDetailsFragmentFactory(), bundle);
            return;
        }
        if (this.isSplitScreen && bundle2 != null) {
            DetailsActivity.INSTANCE.showDetails(this, getInventoryDetailsFragmentFactory(), bundle2);
            return;
        }
        if (this.isSplitScreen) {
            return;
        }
        if (getSupportFragmentManager().findFragmentById(R.id.details) == null && bundle2 != null && intent.getBooleanExtra(FROM_SAME_ACTIVITY, false)) {
            DetailsActivity.INSTANCE.showDetails(this, getInventoryDetailsFragmentFactory(), bundle2);
            return;
        }
        // Build 9.58 (R7): a plain reorder-to-front
        // (drawer re-entry, no selection extras) is a
        // no-op for the details stack. The old code
        // cleared the stack and removed an open detail
        // page when returning from another drawer
        // activity. Explicit selection intents above
        // still navigate.
        boolean plainReorder = bundle == null && bundle2 == null;
        if (!plainReorder) {
            clearDetailsStack();
            onDetailsStackEmpty();
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.DetailsActivity, com.lumiyaviewer.lumiya.ui.common.ConnectedActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onSaveInstanceState(Bundle bundle) {
        Intrinsics.checkNotNullParameter(bundle, "bundle");
        super.onSaveInstanceState(bundle);
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.DetailsActivity
    protected void replaceDetailsFragment(FragmentManager fragmentManager, Fragment fragment) {
        Fragment findFragmentById;
        Intrinsics.checkNotNullParameter(fragmentManager, "fragmentManager");
        Intrinsics.checkNotNullParameter(fragment, "fragment");
        FragmentTransaction beginTransaction = fragmentManager.beginTransaction();
        Intrinsics.checkNotNullExpressionValue(beginTransaction, "beginTransaction(...)");
        beginTransaction.setCustomAnimations(R.anim.slide_from_right, android.R.anim.fade_out, 0, android.R.anim.fade_out);
        if (!this.isSplitScreen && (findFragmentById = fragmentManager.findFragmentById(R.id.selector)) != null && findFragmentById.isVisible()) {
            beginTransaction.hide(findFragmentById);
        }
        beginTransaction.replace(R.id.details, fragment);
        beginTransaction.commit();
        updateTitle();
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.DetailsActivity
    public Fragment showDetailsFragment(Class<? extends Fragment> cls, Intent intent, Bundle bundle) {
        Intrinsics.checkNotNullParameter(cls, "cls");
        Intrinsics.checkNotNullParameter(intent, "intent");
        Intrinsics.checkNotNullParameter(bundle, "bundle");
        Fragment showDetailsFragment = super.showDetailsFragment(cls, intent, bundle);
        Bundle arguments = showDetailsFragment != null ? showDetailsFragment.getArguments() : null;
        if (showDetailsFragment != null && arguments != null) {
            arguments.putBoolean(IMPLICIT_DETAILS_TAG, isAlwaysImplicitFragment(cls));
        }
        return showDetailsFragment;
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // com.lumiyaviewer.lumiya.ui.common.DetailsActivity
    protected void updateTitleNoDetails() {
        boolean handled = false;
        Fragment fragmentFindFragmentById = getSupportFragmentManager().findFragmentById(R.id.selector);
        if (fragmentFindFragmentById != null && (fragmentFindFragmentById instanceof FragmentHasTitle) && fragmentFindFragmentById.isAdded() && !fragmentFindFragmentById.isDetached()) {
            String title = ((FragmentHasTitle) fragmentFindFragmentById).getTitle();
            String subTitle = ((FragmentHasTitle) fragmentFindFragmentById).getSubTitle();
            if (title != null) {
                setActivityTitle(title, subTitle);
                handled = true;
            }
        }
        if (!handled) {
            super.updateTitleNoDetails();
        }
    }
}
