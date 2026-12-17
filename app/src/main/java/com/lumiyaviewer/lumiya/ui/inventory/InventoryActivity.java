package com.lumiyaviewer.lumiya.ui.inventory;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.os.Parcelable;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import androidx.appcompat.widget.SearchView;
import androidx.core.view.MenuItemCompat;
import androidx.fragment.app.Fragment;
import com.google.common.base.Objects;
import com.google.common.base.Strings;
import com.lumiyaviewer.lumiya.eventbus.EventBus;
import com.lumiyaviewer.lumiya.orm.InventoryDB;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.react.SubscriptionData;
import com.lumiyaviewer.lumiya.react.SubscriptionSingleKey;
import com.lumiyaviewer.lumiya.react.UIThreadExecutor;
import com.lumiyaviewer.lumiya.slproto.inventory.SLAssetType;
import com.lumiyaviewer.lumiya.slproto.inventory.SLInventoryEntry;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.common.ActivityUtils;
import com.lumiyaviewer.lumiya.ui.common.FragmentActivityFactory;
import com.lumiyaviewer.lumiya.ui.common.MasterDetailsActivity;
import com.lumiyaviewer.lumiya.utils.UUIDPool;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: InventoryActivity.kt */
/* JADX INFO: loaded from: classes12.dex */
@Metadata(d1 = {"\u0000j\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\b\b\u0016\u0018\u0000 12\u00020\u0001:\u000212B\u0005¢\u0006\u0002\u0010\u0002J\r\u0010\u0010\u001a\u00020\u0011H\u0000¢\u0006\u0002\b\u0012J\b\u0010\u0013\u001a\u00020\u0004H\u0014J\u001e\u0010\u0014\u001a\u0004\u0018\u00010\u00152\b\u0010\u0016\u001a\u0004\u0018\u00010\u00152\b\u0010\u0017\u001a\u0004\u0018\u00010\u0015H\u0014J\u0018\u0010\u0018\u001a\u00020\u00062\u000e\u0010\u0019\u001a\n\u0012\u0006\b\u0001\u0012\u00020\u001b0\u001aH\u0014J\u0012\u0010\u001c\u001a\u00020\u00112\b\u0010\u0016\u001a\u0004\u0018\u00010\u0015H\u0014J\u001a\u0010\u001d\u001a\u00020\u001b2\u0006\u0010\u001e\u001a\u00020\u001f2\b\u0010 \u001a\u0004\u0018\u00010\u0015H\u0014J\u0010\u0010!\u001a\u00020\u00062\u0006\u0010\"\u001a\u00020#H\u0016J\u0010\u0010$\u001a\u00020\u00062\u0006\u0010%\u001a\u00020\fH\u0016J\u0010\u0010&\u001a\u00020\u00112\u0006\u0010\u0016\u001a\u00020\u0015H\u0014J \u0010'\u001a\u00020\u00112\u0006\u0010(\u001a\u00020)2\u0006\u0010*\u001a\u00020+2\u0006\u0010,\u001a\u00020)H\u0002J\b\u0010-\u001a\u00020\u0011H\u0014J\b\u0010.\u001a\u00020\u0011H\u0014J\b\u0010/\u001a\u00020\u0011H\u0002J\u0006\u00100\u001a\u00020\u0011R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0007\u001a\u0004\u0018\u00010\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\t\u001a\u0004\u0018\u00010\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u000b\u001a\u0004\u0018\u00010\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\r\u001a\u000e\u0012\u0004\u0012\u00020\u000f\u0012\u0004\u0012\u00020\u00060\u000eX\u0082\u0004¢\u0006\u0002\n\u0000¨\u00063"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/inventory/InventoryActivity;", "Lcom/lumiyaviewer/lumiya/ui/common/MasterDetailsActivity;", "()V", "InventoryDetailsFragmentFactory", "Lcom/lumiyaviewer/lumiya/ui/common/FragmentActivityFactory;", "activityStarted", "", "fragmentSearchString", "", InventoryActivity.NAME_FILTER_TAG, InventoryActivity.SEARCH_ACTIVE_TAG, "searchMenuItem", "Landroid/view/MenuItem;", "searchProcess", "Lcom/lumiyaviewer/lumiya/react/SubscriptionData;", "Lcom/lumiyaviewer/lumiya/react/SubscriptionSingleKey;", "clearSearchMode", "", "clearSearchMode$app_debug", "getDetailsFragmentFactory", "getNewDetailsFragmentArguments", "Landroid/os/Bundle;", "bundle", "bundle2", "isAlwaysImplicitFragment", "cls", "Ljava/lang/Class;", "Landroidx/fragment/app/Fragment;", "onCreate", "onCreateMasterFragment", "intent", "Landroid/content/Intent;", "bundleParam", "onCreateOptionsMenu", "menu", "Landroid/view/Menu;", "onOptionsItemSelected", "menuItem", "onSaveInstanceState", "onSortOrderClicked", "i", "", "dialogInterface", "Landroid/content/DialogInterface;", "i2", "onStart", "onStop", "selectSortOrder", "updateSearchAction", "Companion", "SelectAction", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class InventoryActivity extends MasterDetailsActivity {
    private static final String INITIAL_FOLDER_ID_TAG = "folderID";
    public static final String NAME_FILTER_TAG = "nameFilter";
    public static final String SEARCH_ACTIVE_TAG = "searchActive";
    private boolean activityStarted;
    private String fragmentSearchString;
    private String nameFilter;
    private boolean searchActive;
    private MenuItem searchMenuItem;

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    public static final String SAVE_INFO_INTENT_TAG = "forSaveInfo";
    public static final String SELECT_ACTION_ASSET_TYPE = "selectActionAssetType";
    public static final String SELECT_ACTION_INTENT_TAG = "selectAction";
    public static final String SELECT_ACTION_PARAMS_TAG = "selectActionParams";
    public static final String SELECT_ITEM_INTENT_TAG = "forSelectItem";
    public static final String TRANSFER_TO_INTENT_TAG = "transferToID";
    public static final String TRANSFER_TO_NAME_TAG = "transferToName";
    private final SubscriptionData<SubscriptionSingleKey, Boolean> searchProcess = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), null, null, 6, null);
    private final FragmentActivityFactory InventoryDetailsFragmentFactory = new FragmentActivityFactory() { // from class: com.lumiyaviewer.lumiya.ui.inventory.InventoryActivity$InventoryDetailsFragmentFactory$1
        @Override // com.lumiyaviewer.lumiya.ui.common.FragmentActivityFactory
        public Intent createIntent(Context context, Bundle bundle) {
            Intrinsics.checkNotNullParameter(context, "context");
            Intrinsics.checkNotNullParameter(bundle, "bundle");
            Intent intent = new Intent(context, (Class<?>) InventoryActivity.class);
            intent.putExtra(MasterDetailsActivity.INTENT_SELECTION_KEY, bundle);
            return intent;
        }

        @Override // com.lumiyaviewer.lumiya.ui.common.FragmentActivityFactory
        public Class<? extends Fragment> getFragmentClass() {
            return InventoryFragment.class;
        }
    };

    @JvmStatic
    public static final Intent makeFolderIntent(Context context, UUID uuid, UUID uuid2) {
        return INSTANCE.makeFolderIntent(context, uuid, uuid2);
    }

    @JvmStatic
    public static final Intent makeSaveItemIntent(Context context, UUID uuid, InventorySaveInfo inventorySaveInfo) {
        return INSTANCE.makeSaveItemIntent(context, uuid, inventorySaveInfo);
    }

    @JvmStatic
    public static final Intent makeSelectActionIntent(Context context, UUID uuid, SelectAction selectAction, Bundle bundle, SLAssetType sLAssetType) {
        return INSTANCE.makeSelectActionIntent(context, uuid, selectAction, bundle, sLAssetType);
    }

    @JvmStatic
    public static final Intent makeSelectIntent(Context context, UUID uuid) {
        return INSTANCE.makeSelectIntent(context, uuid);
    }

    @JvmStatic
    public static final Intent makeTransferIntent(Context context, UUID uuid, UUID uuid2, String str) {
        return INSTANCE.makeTransferIntent(context, uuid, uuid2, str);
    }

    /* JADX INFO: compiled from: InventoryActivity.kt */
    @Metadata(d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0000\n\u0002\u0010\b\n\u0002\b\b\b\u0086\u0081\u0002\u0018\u0000 \n2\b\u0012\u0004\u0012\u00020\u00000\u0001:\u0001\nB\u000f\b\u0002\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0005\u0010\u0006j\u0002\b\u0007j\u0002\b\bj\u0002\b\t¨\u0006\u000b"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/inventory/InventoryActivity$SelectAction;", "", "subtitleResourceId", "", "(Ljava/lang/String;II)V", "getSubtitleResourceId", "()I", "applyUserProfile", "applyFirstLife", "applyPickImage", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public enum SelectAction {
        applyUserProfile(R.string.select_picture_subtitle),
        applyFirstLife(R.string.select_picture_subtitle),
        applyPickImage(R.string.select_picture_subtitle);

        private final int subtitleResourceId;
        private static final /* synthetic */ SelectAction[] $VALUES = values();
        private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

        /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
        public static final Companion INSTANCE = new Companion(null);

        public static EnumEntries<SelectAction> getEntries() {
            return $ENTRIES;
        }

        @JvmStatic
        public static final SelectAction[] valuesCustom() {
            return INSTANCE.valuesCustom();
        }

        SelectAction(int subtitleResourceId) {
            this.subtitleResourceId = subtitleResourceId;
        }

        public final int getSubtitleResourceId() {
            return this.subtitleResourceId;
        }

        /* JADX INFO: compiled from: InventoryActivity.kt */
        @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0011\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0013\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u0004H\u0007¢\u0006\u0002\u0010\u0006¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/inventory/InventoryActivity$SelectAction$Companion;", "", "()V", "valuesCustom", "", "Lcom/lumiyaviewer/lumiya/ui/inventory/InventoryActivity$SelectAction;", "()[Lcom/lumiyaviewer/lumiya/ui/inventory/InventoryActivity$SelectAction;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
        public static final class Companion {
            public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
                this();
            }

            private Companion() {
            }

            @JvmStatic
            public final SelectAction[] valuesCustom() {
                return SelectAction.values();
            }
        }
    }

    /* JADX INFO: compiled from: InventoryActivity.kt */
    @Metadata(d1 = {"\u0000D\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\n\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J&\u0010\u000e\u001a\u00020\u000f2\b\u0010\u0010\u001a\u0004\u0018\u00010\u00112\b\u0010\u0012\u001a\u0004\u0018\u00010\u00132\b\u0010\u0014\u001a\u0004\u0018\u00010\u0013H\u0007J&\u0010\u0015\u001a\u00020\u000f2\b\u0010\u0010\u001a\u0004\u0018\u00010\u00112\b\u0010\u0012\u001a\u0004\u0018\u00010\u00132\b\u0010\u0016\u001a\u0004\u0018\u00010\u0017H\u0007J:\u0010\u0018\u001a\u00020\u000f2\b\u0010\u0010\u001a\u0004\u0018\u00010\u00112\b\u0010\u0012\u001a\u0004\u0018\u00010\u00132\b\u0010\u0019\u001a\u0004\u0018\u00010\u001a2\b\u0010\u001b\u001a\u0004\u0018\u00010\u001c2\b\u0010\u001d\u001a\u0004\u0018\u00010\u001eH\u0007J\u001c\u0010\u001f\u001a\u00020\u000f2\b\u0010\u0010\u001a\u0004\u0018\u00010\u00112\b\u0010\u0012\u001a\u0004\u0018\u00010\u0013H\u0007J0\u0010 \u001a\u00020\u000f2\b\u0010\u0010\u001a\u0004\u0018\u00010\u00112\b\u0010\u0012\u001a\u0004\u0018\u00010\u00132\b\u0010\u0014\u001a\u0004\u0018\u00010\u00132\b\u0010!\u001a\u0004\u0018\u00010\u0004H\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u0010\u0010\u0006\u001a\u00020\u00048\u0006X\u0087D¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u0010\u0010\b\u001a\u00020\u00048\u0006X\u0087D¢\u0006\u0002\n\u0000R\u0010\u0010\t\u001a\u00020\u00048\u0006X\u0087D¢\u0006\u0002\n\u0000R\u0010\u0010\n\u001a\u00020\u00048\u0006X\u0087D¢\u0006\u0002\n\u0000R\u0010\u0010\u000b\u001a\u00020\u00048\u0006X\u0087D¢\u0006\u0002\n\u0000R\u0010\u0010\f\u001a\u00020\u00048\u0006X\u0087D¢\u0006\u0002\n\u0000R\u0010\u0010\r\u001a\u00020\u00048\u0006X\u0087D¢\u0006\u0002\n\u0000¨\u0006\""}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/inventory/InventoryActivity$Companion;", "", "()V", "INITIAL_FOLDER_ID_TAG", "", "NAME_FILTER_TAG", "SAVE_INFO_INTENT_TAG", "SEARCH_ACTIVE_TAG", "SELECT_ACTION_ASSET_TYPE", "SELECT_ACTION_INTENT_TAG", "SELECT_ACTION_PARAMS_TAG", "SELECT_ITEM_INTENT_TAG", "TRANSFER_TO_INTENT_TAG", "TRANSFER_TO_NAME_TAG", "makeFolderIntent", "Landroid/content/Intent;", "context", "Landroid/content/Context;", "uuid", "Ljava/util/UUID;", "uuid2", "makeSaveItemIntent", "inventorySaveInfo", "Lcom/lumiyaviewer/lumiya/ui/inventory/InventorySaveInfo;", "makeSelectActionIntent", "selectAction", "Lcom/lumiyaviewer/lumiya/ui/inventory/InventoryActivity$SelectAction;", "bundle", "Landroid/os/Bundle;", "assetType", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLAssetType;", "makeSelectIntent", "makeTransferIntent", "str", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final Intent makeFolderIntent(Context context, UUID uuid, UUID uuid2) {
            Intent intent = new Intent(context, (Class<?>) InventoryActivity.class);
            intent.putExtra("activeAgentUUID", String.valueOf(uuid));
            intent.putExtra(InventoryActivity.INITIAL_FOLDER_ID_TAG, String.valueOf(uuid2));
            return intent;
        }

        @JvmStatic
        public final Intent makeSaveItemIntent(Context context, UUID uuid, InventorySaveInfo inventorySaveInfo) {
            Intent intent = new Intent(context, (Class<?>) InventoryActivity.class);
            intent.putExtra("activeAgentUUID", String.valueOf(uuid));
            intent.putExtra(InventoryActivity.SAVE_INFO_INTENT_TAG, inventorySaveInfo);
            return intent;
        }

        @JvmStatic
        public final Intent makeSelectActionIntent(Context context, UUID uuid, SelectAction selectAction, Bundle bundle, SLAssetType assetType) {
            Intent intent = new Intent(context, (Class<?>) InventoryActivity.class);
            intent.putExtra("activeAgentUUID", String.valueOf(uuid));
            intent.putExtra(InventoryActivity.SELECT_ITEM_INTENT_TAG, true);
            intent.putExtra(InventoryActivity.SELECT_ACTION_INTENT_TAG, String.valueOf(selectAction));
            intent.putExtra(InventoryActivity.SELECT_ACTION_PARAMS_TAG, bundle);
            if (assetType != null) {
                intent.putExtra(InventoryActivity.SELECT_ACTION_ASSET_TYPE, assetType.getTypeCode());
            }
            return intent;
        }

        @JvmStatic
        public final Intent makeSelectIntent(Context context, UUID uuid) {
            Intent intent = new Intent(context, (Class<?>) InventoryActivity.class);
            intent.putExtra("activeAgentUUID", String.valueOf(uuid));
            intent.putExtra(InventoryActivity.SELECT_ITEM_INTENT_TAG, true);
            return intent;
        }

        @JvmStatic
        public final Intent makeTransferIntent(Context context, UUID uuid, UUID uuid2, String str) {
            Intent intent = new Intent(context, (Class<?>) InventoryActivity.class);
            intent.putExtra("activeAgentUUID", String.valueOf(uuid));
            intent.putExtra(InventoryActivity.SELECT_ITEM_INTENT_TAG, true);
            intent.putExtra(InventoryActivity.TRANSFER_TO_INTENT_TAG, String.valueOf(uuid2));
            if (str != null) {
                intent.putExtra(InventoryActivity.TRANSFER_TO_NAME_TAG, str);
            }
            return intent;
        }
    }

    // Build 9.40: original sort menu/dialog removed (Nessa:
    // "still doesn't function but can also be removed");
    // sorting lives in the filter dialog, same pref/event.

    public final void updateSearchAction() {
        String str;
        // Build 9.56: stopping the activity must not
        // dispatch a search clear -- that wiped the drilled
        // folder stack on backgrounding/rotation. Search
        // state is saved/restored; only explicit collapse
        // or clearing the text resets it.
        if (!this.activityStarted) {
            this.searchProcess.unsubscribe();
            return;
        }
        if (this.searchActive) {
            UserManager userManager = ActivityUtils.getUserManager(getIntent());
            if (userManager != null) {
                this.searchProcess.subscribe(userManager.getInventoryManager().getSearchProcess(), SubscriptionSingleKey.Value);
            }
            String strNullToEmpty = Strings.nullToEmpty(this.nameFilter);
            Intrinsics.checkNotNullExpressionValue(strNullToEmpty, "nullToEmpty(...)");
            str = StringsKt.trim((CharSequence) strNullToEmpty).toString();
        } else {
            this.searchProcess.unsubscribe();
            str = "";
        }
        if (Objects.equal(this.fragmentSearchString, str)) {
            return;
        }
        this.fragmentSearchString = str;
        Fragment findFragmentById = getSupportFragmentManager().findFragmentById(R.id.selector);
        if (findFragmentById instanceof InventoryFragment) {
            ((InventoryFragment) findFragmentById).setSearchString(Strings.emptyToNull(str));
        }
    }

    public final void clearSearchMode$app_debug() {
        this.searchActive = false;
        this.nameFilter = null;
        if (this.searchMenuItem != null) {
            MenuItem menuItem = this.searchMenuItem;
            Intrinsics.checkNotNull(menuItem);
            MenuItemCompat.collapseActionView(menuItem);
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.MasterDetailsActivity
    /* JADX INFO: renamed from: getDetailsFragmentFactory, reason: from getter */
    protected FragmentActivityFactory getInventoryDetailsFragmentFactory() {
        return this.InventoryDetailsFragmentFactory;
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.MasterDetailsActivity
    protected Bundle getNewDetailsFragmentArguments(Bundle bundle, Bundle bundle2) {
        if (bundle != null) {
            return InventoryFragment.INSTANCE.makeDetailsArguments(bundle);
        }
        return super.getNewDetailsFragmentArguments(null, bundle2);
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.MasterDetailsActivity
    protected boolean isAlwaysImplicitFragment(Class<? extends Fragment> cls) {
        Intrinsics.checkNotNullParameter(cls, "cls");
        return Intrinsics.areEqual(cls, InventoryFragment.class);
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.MasterDetailsActivity, com.lumiyaviewer.lumiya.ui.common.DetailsActivity, com.lumiyaviewer.lumiya.ui.common.ConnectedActivity, com.lumiyaviewer.lumiya.ui.common.ThemedActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        if (bundle != null) {
            this.searchActive = bundle.getBoolean(SEARCH_ACTIVE_TAG);
            this.nameFilter = bundle.getString(NAME_FILTER_TAG);
        } else if (!getIntent().hasExtra(SELECT_ITEM_INTENT_TAG)
                && !getIntent().hasExtra(SAVE_INFO_INTENT_TAG)
                && !getIntent().hasExtra(INITIAL_FOLDER_ID_TAG)) {
            // Build 9.58 (R1): drawer re-entry restores
            // the retained search into the SearchView so
            // toolbar text matches the restored list.
            String retained = InventoryFragment
                    .retainedSearchText(ActivityUtils
                            .getActiveAgentID(getIntent()));
            if (retained != null && !retained.isEmpty()) {
                this.searchActive = true;
                this.nameFilter = retained;
                this.fragmentSearchString = retained;
            }
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.MasterDetailsActivity
    protected void onNewIntent(Intent intent) {
        // Build 9.58 (R7): drawer "Inventory" must not
        // resurrect a select/transfer/save picker
        // instance in picker mode. A plain drawer intent
        // (no picker/selection extras) landing on a
        // picker finishes it and opens normal browsing
        // (retained state applies there).
        boolean pickerInstance =
                getIntent().getBooleanExtra(
                        SELECT_ITEM_INTENT_TAG, false)
                || getIntent().hasExtra(SAVE_INFO_INTENT_TAG);
        boolean plainDrawerIntent = intent != null
                && !intent.getBooleanExtra(
                        SELECT_ITEM_INTENT_TAG, false)
                && !intent.hasExtra(SAVE_INFO_INTENT_TAG)
                && !intent.hasExtra(INITIAL_FOLDER_ID_TAG)
                && !intent.hasExtra(
                        MasterDetailsActivity
                                .INTENT_SELECTION_KEY);
        if (pickerInstance && plainDrawerIntent) {
            Intent normal = new Intent(this,
                    InventoryActivity.class);
            normal.putExtras(intent);
            finish();
            startActivity(normal);
            return;
        }
        super.onNewIntent(intent);
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.MasterDetailsActivity
    protected Fragment onCreateMasterFragment(Intent intent, Bundle bundleParam) {
        Intrinsics.checkNotNullParameter(intent, "intent");
        Bundle bundle = bundleParam;
        if (bundle == null || bundle.isEmpty()) {
            if (intent.hasExtra(INITIAL_FOLDER_ID_TAG)) {
                bundle = InventoryFragment.INSTANCE.makeSelection(UUIDPool.INSTANCE.getUUID(intent.getStringExtra(INITIAL_FOLDER_ID_TAG)), null);
            } else if (intent.hasExtra(SAVE_INFO_INTENT_TAG)) {
                Parcelable parcelableExtra = intent.getParcelableExtra(SAVE_INFO_INTENT_TAG);
                InventorySaveInfo inventorySaveInfo = parcelableExtra instanceof InventorySaveInfo ? (InventorySaveInfo) parcelableExtra : null;
                SLAssetType assetType = inventorySaveInfo != null ? inventorySaveInfo.assetType : null;
                if (inventorySaveInfo != null && assetType != null && assetType != SLAssetType.AT_UNKNOWN) {
                    int specialFolderType = assetType.getSpecialFolderType();
                    UserManager userManager = ActivityUtils.getUserManager(intent);
                    if (userManager != null) {
                        InventoryDB database = userManager.getInventoryManager().getDatabase();
                        UUID rootFolder = userManager.getInventoryManager().getRootFolder();
                        Intrinsics.checkNotNull(rootFolder);
                        SLInventoryEntry findSpecialFolder = database.findSpecialFolder(rootFolder, specialFolderType);
                        if (findSpecialFolder != null) {
                            bundle = InventoryFragment.INSTANCE.makeSelection(findSpecialFolder.uuid, null);
                        }
                    }
                }
            }
        }
        return InventoryFragment.INSTANCE.newInstance(bundle, true);
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.ConnectedActivity, android.app.Activity
    public boolean onCreateOptionsMenu(Menu menu) {
        Intrinsics.checkNotNullParameter(menu, "menu");
        getMenuInflater().inflate(R.menu.inventory_menu, menu);
        MenuItem searchItem = menu.findItem(R.id.inventory_search_item);
        this.searchMenuItem = searchItem;
        View actionView = MenuItemCompat.getActionView(searchItem);
        Intrinsics.checkNotNull(actionView, "null cannot be cast to non-null type androidx.appcompat.widget.SearchView");
        SearchView searchView = (SearchView) actionView;
        if (this.searchActive) {
            MenuItemCompat.expandActionView(searchItem);
            searchView.setQuery(this.nameFilter, false);
        }
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() { // from class: com.lumiyaviewer.lumiya.ui.inventory.InventoryActivity.onCreateOptionsMenu.1
            @Override // androidx.appcompat.widget.SearchView.OnQueryTextListener
            public boolean onQueryTextChange(String str) {
                Intrinsics.checkNotNullParameter(str, "str");
                InventoryActivity.this.nameFilter = str;
                InventoryActivity.this.updateSearchAction();
                return true;
            }

            @Override // androidx.appcompat.widget.SearchView.OnQueryTextListener
            public boolean onQueryTextSubmit(String str) {
                Intrinsics.checkNotNullParameter(str, "str");
                return true;
            }
        });
        MenuItemCompat.setOnActionExpandListener(searchItem, new MenuItemCompat.OnActionExpandListener() { // from class: com.lumiyaviewer.lumiya.ui.inventory.InventoryActivity.onCreateOptionsMenu.2
            @Override // androidx.core.view.MenuItemCompat.OnActionExpandListener
            public boolean onMenuItemActionCollapse(MenuItem menuItem) {
                Intrinsics.checkNotNullParameter(menuItem, "menuItem");
                InventoryActivity.this.searchActive = false;
                // Build 9.56: explicit clear drops the
                // retained query too, so reopening search
                // does not resurrect it.
                InventoryActivity.this.nameFilter = null;
                InventoryActivity.this.updateSearchAction();
                return true;
            }

            @Override // androidx.core.view.MenuItemCompat.OnActionExpandListener
            public boolean onMenuItemActionExpand(MenuItem menuItem) {
                Intrinsics.checkNotNullParameter(menuItem, "menuItem");
                InventoryActivity.this.searchActive = true;
                InventoryActivity.this.updateSearchAction();
                return true;
            }
        });
        return true;
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.MasterDetailsActivity, com.lumiyaviewer.lumiya.ui.common.DetailsActivity, com.lumiyaviewer.lumiya.ui.common.ConnectedActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onSaveInstanceState(Bundle bundle) {
        Intrinsics.checkNotNullParameter(bundle, "bundle");
        super.onSaveInstanceState(bundle);
        bundle.putBoolean(SEARCH_ACTIVE_TAG, this.searchActive);
        bundle.putString(NAME_FILTER_TAG, this.nameFilter);
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.ThemedActivity, androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onStart() {
        super.onStart();
        this.activityStarted = true;
        updateSearchAction();
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.ThemedActivity, androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onStop() {
        this.activityStarted = false;
        updateSearchAction();
        super.onStop();
    }
}
