package com.lumiyaviewer.lumiya.ui.inventory;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.os.Parcelable;
import android.text.Editable;
import android.text.Spanned;
import android.text.method.ArrowKeyMovementMethod;
import android.text.method.LinkMovementMethod;
import android.text.method.TextKeyListener;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import com.google.common.base.Objects;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.react.Subscribable;
import com.lumiyaviewer.lumiya.react.Subscription;
import com.lumiyaviewer.lumiya.react.SubscriptionData;
import com.lumiyaviewer.lumiya.react.UIThreadExecutor;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.assets.SLNotecard;
import com.lumiyaviewer.lumiya.slproto.inventory.SLAssetType;
import com.lumiyaviewer.lumiya.slproto.inventory.SLInventory;
import com.lumiyaviewer.lumiya.slproto.inventory.SLInventoryEntry;
import com.lumiyaviewer.lumiya.slproto.inventory.SLInventoryType;
import com.lumiyaviewer.lumiya.slproto.modules.SLModules;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.slproto.users.manager.assets.AssetData;
import com.lumiyaviewer.lumiya.slproto.users.manager.assets.AssetKey;
import com.lumiyaviewer.lumiya.ui.common.ActivityUtils;
import com.lumiyaviewer.lumiya.ui.common.TeleportProgressDialog;
import com.lumiyaviewer.lumiya.ui.common.ThemedActivity;
import com.lumiyaviewer.lumiya.ui.common.loadmon.Loadable;
import com.lumiyaviewer.lumiya.utils.SimpleStringParser;
import com.lumiyaviewer.lumiya.utils.UUIDPool;
import java.text.DateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: NotecardEditActivity.kt */
/* JADX INFO: loaded from: classes12.dex */
@Metadata(d1 = {"\u0000\u008c\u0001\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0007\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\r\b\u0016\u0018\u0000 E2\u00020\u00012\u00020\u00022\u00020\u0003:\u0001EB\u0005¢\u0006\u0002\u0010\u0004J\u0012\u0010 \u001a\u00020!2\b\u0010\"\u001a\u0004\u0018\u00010\u0012H\u0002J\b\u0010#\u001a\u00020!H\u0002J\b\u0010$\u001a\u00020!H\u0002J\"\u0010%\u001a\u00020!2\u0006\u0010&\u001a\u00020\u001c2\u0006\u0010'\u001a\u00020\u001c2\b\u0010(\u001a\u0004\u0018\u00010)H\u0014J\u0012\u0010*\u001a\u00020!2\b\u0010+\u001a\u0004\u0018\u00010\bH\u0002J \u0010,\u001a\u00020!2\u0006\u0010\"\u001a\u00020\u00122\u0006\u0010-\u001a\u00020.2\u0006\u0010/\u001a\u00020\u001cH\u0002J\u0010\u00100\u001a\u00020!2\u0006\u0010\"\u001a\u00020\u0012H\u0016J\u0010\u00101\u001a\u00020!2\u0006\u00102\u001a\u000203H\u0016J\u0012\u00104\u001a\u00020!2\b\u00105\u001a\u0004\u0018\u000106H\u0016J\u0010\u00107\u001a\u00020\n2\u0006\u00108\u001a\u000209H\u0016J \u0010:\u001a\u00020!2\u0006\u0010\"\u001a\u00020\u00122\u0006\u0010-\u001a\u00020.2\u0006\u0010/\u001a\u00020\u001cH\u0002J\u0010\u0010;\u001a\u00020!2\u0006\u0010<\u001a\u00020\u0017H\u0002J\u001c\u0010=\u001a\u00020!2\b\u0010\"\u001a\u0004\u0018\u00010\u00122\b\u0010>\u001a\u0004\u0018\u00010\u000eH\u0002J\u001c\u0010?\u001a\u00020!2\b\u0010\"\u001a\u0004\u0018\u00010\u00122\b\u0010>\u001a\u0004\u0018\u00010\u000eH\u0002J\u0010\u0010@\u001a\u00020\n2\u0006\u0010A\u001a\u00020\u0010H\u0016J\b\u0010B\u001a\u00020!H\u0002J\b\u0010C\u001a\u00020!H\u0002J\b\u0010D\u001a\u00020!H\u0002R\u001a\u0010\u0005\u001a\u000e\u0012\u0004\u0012\u00020\u0007\u0012\u0004\u0012\u00020\b0\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\r\u001a\u0004\u0018\u00010\u000eX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u000f\u001a\u0004\u0018\u00010\u0010X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0011\u001a\u0004\u0018\u00010\u0012X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0013\u001a\u0004\u0018\u00010\u0014X\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\u0015\u001a\u000e\u0012\u0004\u0012\u00020\u0016\u0012\u0004\u0012\u00020\u00170\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0018\u001a\u0004\u0018\u00010\u000eX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0019\u001a\u0004\u0018\u00010\u000eX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u001a\u001a\u0004\u0018\u00010\u0007X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001b\u001a\u00020\u001cX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u001d\u001a\u0004\u0018\u00010\u0007X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u001e\u001a\u0004\u0018\u00010\u001fX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006F"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/inventory/NotecardEditActivity;", "Lcom/lumiyaviewer/lumiya/ui/common/ThemedActivity;", "Lcom/lumiyaviewer/lumiya/slproto/assets/SLNotecard$OnAttachmentClickListener;", "Landroid/view/View$OnClickListener;", "()V", "agentCircuit", "Lcom/lumiyaviewer/lumiya/react/SubscriptionData;", "Ljava/util/UUID;", "Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;", "editMode", "", "isEditingScript", "isSaving", "lastErrorMessage", "", "menuItemNewAttachment", "Landroid/view/MenuItem;", "noteEntry", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryEntry;", "notecard", "Lcom/lumiyaviewer/lumiya/slproto/assets/SLNotecard;", "notecardAssetSubscription", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/assets/AssetKey;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/assets/AssetData;", "notecardDescription", "notecardTitle", NotecardEditActivity.PARENT_FOLDER_KEY, NotecardEditActivity.TASK_LOCAL_ID_KEY, "", NotecardEditActivity.TASK_UUID_KEY, "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "copyAttachmentToInventory", "", "sLInventoryEntry", "createNewAttachment", "discardChanges", "onActivityResult", "requestCode", "resultCode", "data", "Landroid/content/Intent;", "onAgentCircuit", "sLAgentCircuit", "onAttachmentAction", "dialogInterface", "Landroid/content/DialogInterface;", "i", "onAttachmentClick", "onClick", "view", "Landroid/view/View;", "onCreate", "bundle", "Landroid/os/Bundle;", "onCreateOptionsMenu", "menu", "Landroid/view/Menu;", "onLandmarkAttachmentAction", "onNotecardLoaded", "assetData", "onNotecardUpdatedCallback", "str", "onNotecardUpdatedOnUI", "onOptionsItemSelected", "menuItem", "saveChanges", "startEditing", "updateButtonsForMode", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class NotecardEditActivity extends ThemedActivity implements SLNotecard.OnAttachmentClickListener, View.OnClickListener {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final String INVENTORY_ENTRY_KEY = "inventoryEntry";
    private static final String IS_SCRIPT_KEY = "isScript";
    private static final int ITEM_FOR_ATTACHMENT_REQUEST = 1;
    public static final String PARENT_FOLDER_KEY = "parentFolderUUID";
    public static final String TASK_LOCAL_ID_KEY = "taskLocalID";
    public static final String TASK_UUID_KEY = "taskUUID";
    private boolean editMode;
    private boolean isEditingScript;
    private boolean isSaving;
    private String lastErrorMessage;
    private MenuItem menuItemNewAttachment;
    private SLInventoryEntry noteEntry;
    private SLNotecard notecard;
    private String notecardDescription;
    private String notecardTitle;
    private UUID parentFolderUUID;
    private int taskLocalID;
    private UUID taskUUID;
    private UserManager userManager;
    private final SubscriptionData<AssetKey, AssetData> notecardAssetSubscription = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.ui.inventory.NotecardEditActivity$$ExternalSyntheticLambda2
        @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
        public final void onData(Object obj) {
            NotecardEditActivity.notecardAssetSubscription$lambda$0(NotecardEditActivity.this, (AssetData) obj);
        }
    }, null, 4, null);
    private final SubscriptionData<UUID, SLAgentCircuit> agentCircuit = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.ui.inventory.NotecardEditActivity$$ExternalSyntheticLambda3
        @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
        public final void onData(Object obj) {
            NotecardEditActivity.agentCircuit$lambda$1(NotecardEditActivity.this, (SLAgentCircuit) obj);
        }
    }, null, 4, null);

    @JvmStatic
    public static final Intent createIntent(Context context, UUID uuid, UUID uuid2, SLInventoryEntry sLInventoryEntry, boolean z, UUID uuid3, int i) {
        return INSTANCE.createIntent(context, uuid, uuid2, sLInventoryEntry, z, uuid3, i);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void notecardAssetSubscription$lambda$0(NotecardEditActivity this$0, AssetData assetData) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(assetData, "assetData");
        this$0.onNotecardLoaded(assetData);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void agentCircuit$lambda$1(NotecardEditActivity this$0, SLAgentCircuit circuit) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(circuit, "circuit");
        this$0.onAgentCircuit(circuit);
    }

    private final void copyAttachmentToInventory(SLInventoryEntry sLInventoryEntry) {
        if (this.userManager == null || this.noteEntry == null || sLInventoryEntry == null) {
            return;
        }
        InventoryActivity.Companion companion = InventoryActivity.INSTANCE;
        NotecardEditActivity notecardEditActivity = this;
        UserManager userManager = this.userManager;
        Intrinsics.checkNotNull(userManager);
        UUID userID = userManager.getUserID();
        InventorySaveInfo.InventorySaveType inventorySaveType = InventorySaveInfo.InventorySaveType.NotecardItem;
        UUID uuid = sLInventoryEntry.uuid;
        String str = sLInventoryEntry.name;
        if (str == null) {
            str = "";
        }
        String str2 = str;
        SLInventoryEntry sLInventoryEntry2 = this.noteEntry;
        Intrinsics.checkNotNull(sLInventoryEntry2);
        UUID uuid2 = sLInventoryEntry2.uuid;
        SLAssetType.Companion companion2 = SLAssetType.INSTANCE;
        SLInventoryEntry sLInventoryEntry3 = this.noteEntry;
        Intrinsics.checkNotNull(sLInventoryEntry3);
        startActivity(companion.makeSaveItemIntent(notecardEditActivity, userID, new InventorySaveInfo(inventorySaveType, uuid, str2, uuid2, companion2.getByType(sLInventoryEntry3.assetType), 0L)));
    }

    private final void createNewAttachment() {
        if (!this.editMode || this.userManager == null) {
            return;
        }
        UserManager userManager = this.userManager;
        Intrinsics.checkNotNull(userManager);
        startActivityForResult(InventoryActivity.INSTANCE.makeSelectIntent(this, userManager.getUserID()), 1);
    }

    private final void discardChanges() {
        if (!this.editMode || this.notecard == null) {
            return;
        }
        this.editMode = false;
        ((EditText) findViewById(R.id.notecardEditTitle)).clearComposingText();
        ((EditText) findViewById(R.id.notecardEditTitle)).setText("");
        ((EditText) findViewById(R.id.notecardEditDescription)).clearComposingText();
        ((EditText) findViewById(R.id.notecardEditDescription)).setText("");
        ((EditText) findViewById(R.id.notecardEditContents)).clearComposingText();
        ((EditText) findViewById(R.id.notecardEditContents)).setText("");
        updateButtonsForMode();
        EditText editText = (EditText) findViewById(R.id.notecardEditContents);
        SLNotecard sLNotecard = this.notecard;
        Intrinsics.checkNotNull(sLNotecard);
        editText.setText(sLNotecard.toSpannableString(false, this));
        ((EditText) findViewById(R.id.notecardEditTitle)).setText(this.notecardTitle);
        ((EditText) findViewById(R.id.notecardEditDescription)).setText(this.notecardDescription);
    }

    private final void onAgentCircuit(SLAgentCircuit sLAgentCircuit) {
        if (sLAgentCircuit != null) {
            SLModules modules = sLAgentCircuit.getModules();
            Intrinsics.checkNotNull(modules);
            if (!modules.getRlvController().canViewNotecard()) {
                finish();
            }
        }
        updateButtonsForMode();
    }

    private final void onNotecardLoaded(AssetData assetData) {
        byte[] assetBytes = assetData.getData();
        if (assetData.getStatus() == 1 && assetBytes != null) {
            try {
                this.notecard = new SLNotecard(assetBytes, this.isEditingScript);
                EditText editText = (EditText) findViewById(R.id.notecardEditContents);
                SLNotecard sLNotecard = this.notecard;
                Intrinsics.checkNotNull(sLNotecard);
                editText.setText(sLNotecard.toSpannableString(false, this));
                ((EditText) findViewById(R.id.notecardEditContents)).setMovementMethod(LinkMovementMethod.getInstance());
                updateButtonsForMode();
            } catch (SimpleStringParser.StringParsingException e) {
                e.printStackTrace();
            }
        }
    }

    /* JADX WARN: Code duplicated, block: B:21:0x0096  */
    private final void saveChanges() {
        boolean z;
        boolean zEqual;
        byte[] bArr = null;
        if (this.editMode && this.notecard != null) {
            String editable = ((EditText) findViewById(R.id.notecardEditTitle)).getText().toString();
            String editable2 = ((EditText) findViewById(R.id.notecardEditDescription)).getText().toString();
            if (this.noteEntry == null) {
                z = true;
            } else {
                SLInventoryEntry sLInventoryEntry = this.noteEntry;
                Intrinsics.checkNotNull(sLInventoryEntry);
                if (Objects.equal(editable, sLInventoryEntry.name)) {
                    SLInventoryEntry sLInventoryEntry2 = this.noteEntry;
                    Intrinsics.checkNotNull(sLInventoryEntry2);
                    zEqual = Objects.equal(editable2, sLInventoryEntry2.description);
                } else {
                    zEqual = false;
                }
                boolean z2 = !zEqual;
                z = z2;
            }
            Editable text = ((EditText) findViewById(R.id.notecardEditContents)).getText();
            Intrinsics.checkNotNullExpressionValue(text, "getText(...)");
            SLNotecard sLNotecard = new SLNotecard(text, this.isEditingScript);
            byte[] lindenText = sLNotecard.toLindenText();
            SLNotecard sLNotecard2 = this.notecard;
            Intrinsics.checkNotNull(sLNotecard2);
            if (Arrays.equals(lindenText, sLNotecard2.toLindenText()) && this.noteEntry != null) {
                SLInventoryEntry sLInventoryEntry3 = this.noteEntry;
                Intrinsics.checkNotNull(sLInventoryEntry3);
                if (sLInventoryEntry3.get_id() == 0) {
                    this.notecard = sLNotecard;
                    bArr = lindenText;
                }
            } else {
                this.notecard = sLNotecard;
                bArr = lindenText;
            }
            if (bArr != null || this.noteEntry == null || z) {
                this.notecardTitle = editable;
                this.notecardDescription = editable2;
                Exception eShared = null;
                boolean saveStarted9179 = false;
                try {
                    com.lumiyaviewer.lumiya.render.Perf9179
                            .contentsSaveAttempts9179++;
                    SLModules modules = this.agentCircuit.get().getModules();
                    Intrinsics.checkNotNull(modules);
                    SLInventory sLInventory = modules.getInventory();
                    this.isSaving = true;
                    updateButtonsForMode();
                    SLInventoryEntry sLInventoryEntry4 = this.noteEntry;
                    /* BUILD 9.179: object-contents
                     * items have no parent folder
                     * (TaskInventoryFragment passes
                     * null); checkNotNull here crashed
                     * every contents save. The task
                     * branch of UpdateNotecard never
                     * reads the parent folder. */
                    UUID uuid = this.parentFolderUUID;
                    saveStarted9179 = true;
                    {
                        sLInventory.UpdateNotecard(sLInventoryEntry4, uuid, this.isEditingScript, editable, editable2, bArr, this.taskUUID, this.taskLocalID, new SLInventory.OnNotecardUpdatedListener() { // from class: com.lumiyaviewer.lumiya.ui.inventory.NotecardEditActivity.saveChanges.1
                            @Override // com.lumiyaviewer.lumiya.slproto.inventory.SLInventory.OnNotecardUpdatedListener
                            public void onNotecardUpdated(SLInventoryEntry sLInventoryEntry5, String str) {
                                NotecardEditActivity.this.onNotecardUpdatedCallback(sLInventoryEntry5, str);
                            }
                        });
                    }
                } catch (Throwable e2) {
                    /* BUILD 9.179: fail open, never
                     * crash the editor on save. */
                    eShared = e2 instanceof Exception
                            ? (Exception) e2 : null;
                    com.lumiyaviewer.lumiya.render.Perf9179
                            .contentsSaveFailures9179++;
                    Debug.Warning(e2);
                    this.isSaving = false;
                    this.lastErrorMessage =
                            "Failed to save contents";
                    updateButtonsForMode();
                }
                if (!saveStarted9179
                        || this.lastErrorMessage != null
                                && !this.isSaving) {
                    return;
                }
            }
            discardChanges();
        }
    }

    private final void startEditing() {
        if (this.editMode || this.notecard == null) {
            return;
        }
        this.editMode = true;
        ((EditText) findViewById(R.id.notecardEditTitle)).clearComposingText();
        ((EditText) findViewById(R.id.notecardEditTitle)).setText("");
        ((EditText) findViewById(R.id.notecardEditDescription)).clearComposingText();
        ((EditText) findViewById(R.id.notecardEditDescription)).setText("");
        ((EditText) findViewById(R.id.notecardEditContents)).clearComposingText();
        ((EditText) findViewById(R.id.notecardEditContents)).setText("");
        updateButtonsForMode();
        ((EditText) findViewById(R.id.notecardEditTitle)).setText(this.notecardTitle);
        ((EditText) findViewById(R.id.notecardEditDescription)).setText(this.notecardDescription);
        EditText editText = (EditText) findViewById(R.id.notecardEditContents);
        SLNotecard sLNotecard = this.notecard;
        Intrinsics.checkNotNull(sLNotecard);
        editText.setText(sLNotecard.toSpannableString(true, this));
    }

    private final void updateButtonsForMode() {
        int i;
        int i2;
        boolean z = true;
        int i3 = 0;
        boolean z2 = this.notecardAssetSubscription.getLoadableStatus() == Loadable.Status.Loading;
        if (this.noteEntry != null) {
            SLInventoryEntry sLInventoryEntry = this.noteEntry;
            Intrinsics.checkNotNull(sLInventoryEntry);
            if ((sLInventoryEntry.ownerMask & 16384) == 0) {
                z = false;
            }
        }
        if (this.menuItemNewAttachment != null) {
            MenuItem menuItem = this.menuItemNewAttachment;
            Intrinsics.checkNotNull(menuItem);
            menuItem.setVisible(this.editMode);
        }
        if (z && !z2 && !this.isSaving) {
            findViewById(R.id.notecardSaveButton).setVisibility(this.editMode ? 0 : 8);
            findViewById(R.id.notecardDiscardButton).setVisibility(this.editMode ? 0 : 8);
            findViewById(R.id.notecardEditButton).setVisibility(!this.editMode ? 0 : 8);
            i2 = -1;
        } else {
            findViewById(R.id.notecardSaveButton).setVisibility(8);
            findViewById(R.id.notecardDiscardButton).setVisibility(8);
            findViewById(R.id.notecardEditButton).setVisibility(4);
            if (z2) {
                i = R.string.notecard_loading_contents;
            } else if (this.isSaving) {
                i = R.string.notecard_saving_contents;
            } else {
                i = this.noteEntry != null ? R.string.notecard_read_only : -1;
            }
            i2 = i;
        }
        if (i2 != -1) {
            ((TextView) findViewById(R.id.notecardProgressText)).setText(i2);
        } else {
            ((TextView) findViewById(R.id.notecardProgressText)).setText((CharSequence) null);
        }
        if (this.lastErrorMessage != null) {
            findViewById(R.id.notecard_error_layout).setVisibility(0);
            ((TextView) findViewById(R.id.notecardErrorMessage)).setText(this.lastErrorMessage);
        } else {
            findViewById(R.id.notecard_error_layout).setVisibility(8);
        }
        View viewFindViewById = findViewById(R.id.notecardProgressIndicator);
        if (!z2 && !this.isSaving) {
            i3 = 8;
        }
        viewFindViewById.setVisibility(i3);
        ((EditText) findViewById(R.id.notecardEditContents)).setKeyListener(this.editMode ? TextKeyListener.getInstance() : null);
        ((EditText) findViewById(R.id.notecardEditTitle)).setKeyListener(this.editMode ? TextKeyListener.getInstance() : null);
        ((EditText) findViewById(R.id.notecardEditDescription)).setKeyListener(this.editMode ? TextKeyListener.getInstance() : null);
        ((EditText) findViewById(R.id.notecardEditContents)).setMovementMethod(this.editMode ? ArrowKeyMovementMethod.getInstance() : LinkMovementMethod.getInstance());
        ((EditText) findViewById(R.id.notecardEditTitle)).setMovementMethod(this.editMode ? ArrowKeyMovementMethod.getInstance() : LinkMovementMethod.getInstance());
        ((EditText) findViewById(R.id.notecardEditDescription)).setMovementMethod(this.editMode ? ArrowKeyMovementMethod.getInstance() : LinkMovementMethod.getInstance());
    }

    private final void onLandmarkAttachmentAction(SLInventoryEntry sLInventoryEntry, DialogInterface dialogInterface, int i) {
        switch (i) {
            case 0:
                if (this.userManager != null) {
                    UserManager userManager = this.userManager;
                    UUID uuid = sLInventoryEntry.assetUUID;
                    Intrinsics.checkNotNull(uuid);
                    TeleportProgressDialog.INSTANCE.TeleportToLandmark(this, userManager, uuid, false);
                }
                break;
            case 1:
                copyAttachmentToInventory(sLInventoryEntry);
                break;
        }
    }

    private final void onAttachmentAction(SLInventoryEntry sLInventoryEntry, DialogInterface dialogInterface, int i) {
        if (i == 0) {
            copyAttachmentToInventory(sLInventoryEntry);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void onNotecardUpdatedCallback(final SLInventoryEntry sLInventoryEntry, final String str) {
        UIThreadExecutor.INSTANCE.getInstance().execute(new Runnable() { // from class: com.lumiyaviewer.lumiya.ui.inventory.NotecardEditActivity$$ExternalSyntheticLambda4
            @Override // java.lang.Runnable
            public final void run() {
                NotecardEditActivity.onNotecardUpdatedCallback$lambda$2(NotecardEditActivity.this, sLInventoryEntry, str);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onNotecardUpdatedCallback$lambda$2(NotecardEditActivity this$0, SLInventoryEntry $sLInventoryEntry, String $str) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.onNotecardUpdatedOnUI($sLInventoryEntry, $str);
    }

    private final void onNotecardUpdatedOnUI(SLInventoryEntry sLInventoryEntry, String str) {
        this.noteEntry = sLInventoryEntry;
        this.lastErrorMessage = str;
        this.isSaving = false;
        updateButtonsForMode();
        /* BUILD 9.182: a failed save must not look
         * saved. saveChanges already swapped in the
         * edited text, so re-entering edit mode
         * shows the edits intact beside the error,
         * ready to save again -- never a silent
         * revert to the unedited file. */
        if (str != null && this.noteEntry != null
                && !this.editMode && this.notecard != null) {
            startEditing();
            updateButtonsForMode();
        }
    }

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, android.app.Activity
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode == 1 && resultCode == -1 && this.editMode) {
            SLInventoryEntry sLInventoryEntry = data != null ? (SLInventoryEntry) data.getParcelableExtra(InventoryFragment.SELECTED_INVENTORY_ENTRY) : null;
            SLInventoryEntry sLInventoryEntry2 = sLInventoryEntry instanceof SLInventoryEntry ? sLInventoryEntry : null;
            if (sLInventoryEntry2 != null) {
                Spanned createSingleEditableAttachment = SLNotecard.INSTANCE.createSingleEditableAttachment(sLInventoryEntry2);
                EditText editText = (EditText) findViewById(R.id.notecardEditContents);
                int selectionStart = editText.getSelectionStart();
                int selectionEnd = editText.getSelectionEnd();
                editText.getText().replace(Math.min(selectionStart, selectionEnd), Math.max(selectionStart, selectionEnd), createSingleEditableAttachment, 0, createSingleEditableAttachment.length());
            }
        }
    }

    @Override // com.lumiyaviewer.lumiya.slproto.assets.SLNotecard.OnAttachmentClickListener
    public void onAttachmentClick(final SLInventoryEntry sLInventoryEntry) {
        Intrinsics.checkNotNullParameter(sLInventoryEntry, "sLInventoryEntry");
        if (sLInventoryEntry.invType == SLInventoryType.IT_LANDMARK.getTypeCode()) {
            String string = getString(R.string.attachment_action_teleport);
            Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
            String string2 = getString(R.string.attachment_action_copy);
            Intrinsics.checkNotNullExpressionValue(string2, "getString(...)");
            CharSequence[] charSequenceArr = {string, string2};
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle(getString(R.string.attachment_action_title));
            builder.setItems(charSequenceArr, new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.inventory.NotecardEditActivity$$ExternalSyntheticLambda0
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i) {
                    NotecardEditActivity.onAttachmentClick$lambda$3(NotecardEditActivity.this, sLInventoryEntry, dialogInterface, i);
                }
            });
            builder.create().show();
            return;
        }
        String string3 = getString(R.string.attachment_action_copy);
        Intrinsics.checkNotNullExpressionValue(string3, "getString(...)");
        CharSequence[] charSequenceArr2 = {string3};
        AlertDialog.Builder builder2 = new AlertDialog.Builder(this);
        builder2.setTitle(getString(R.string.attachment_action_title));
        builder2.setItems(charSequenceArr2, new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.inventory.NotecardEditActivity$$ExternalSyntheticLambda1
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                NotecardEditActivity.onAttachmentClick$lambda$4(NotecardEditActivity.this, sLInventoryEntry, dialogInterface, i);
            }
        });
        builder2.create().show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onAttachmentClick$lambda$3(NotecardEditActivity this$0, SLInventoryEntry sLInventoryEntry, DialogInterface dialogInterface, int i) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(sLInventoryEntry, "$sLInventoryEntry");
        Intrinsics.checkNotNull(dialogInterface);
        this$0.onLandmarkAttachmentAction(sLInventoryEntry, dialogInterface, i);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onAttachmentClick$lambda$4(NotecardEditActivity this$0, SLInventoryEntry sLInventoryEntry, DialogInterface dialogInterface, int i) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(sLInventoryEntry, "$sLInventoryEntry");
        Intrinsics.checkNotNull(dialogInterface);
        this$0.onAttachmentAction(sLInventoryEntry, dialogInterface, i);
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        Intrinsics.checkNotNullParameter(view, "view");
        switch (view.getId()) {
            case R.id.notecardDiscardButton /* com.lumiyaviewer.lumiya.R.id.notecardDiscardButton */:
                discardChanges();
                break;
            case R.id.notecardEditButton /* com.lumiyaviewer.lumiya.R.id.notecardEditButton */:
                startEditing();
                break;
            case R.id.notecardErrorDiscard /* com.lumiyaviewer.lumiya.R.id.notecardErrorDiscard */:
                this.lastErrorMessage = null;
                updateButtonsForMode();
                break;
            case R.id.notecardSaveButton /* com.lumiyaviewer.lumiya.R.id.notecardSaveButton */:
                saveChanges();
                break;
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.ThemedActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle bundle) {
        String string;
        String string2;
        super.onCreate(bundle);
        Intent intent = getIntent();
        if (intent != null) {
            this.userManager = ActivityUtils.getUserManager(intent);
            this.isEditingScript = intent.getBooleanExtra(IS_SCRIPT_KEY, false);
            this.taskUUID = UUIDPool.INSTANCE.getUUID(intent.getStringExtra(TASK_UUID_KEY));
            this.taskLocalID = intent.getIntExtra(TASK_LOCAL_ID_KEY, 0);
            Parcelable parcelableExtra = intent.getParcelableExtra(INVENTORY_ENTRY_KEY);
            this.noteEntry = parcelableExtra instanceof SLInventoryEntry ? (SLInventoryEntry) parcelableExtra : null;
            this.parentFolderUUID = UUIDPool.INSTANCE.getUUID(intent.getStringExtra(PARENT_FOLDER_KEY));
        }
        if (this.userManager == null) {
            finish();
            return;
        }
        setTitle(getString(this.isEditingScript ? R.string.script_edit_title : R.string.notecard_edit_window_title));
        setContentView(R.layout.notecard_edit);
        findViewById(R.id.notecardSaveButton).setOnClickListener(this);
        findViewById(R.id.notecardDiscardButton).setOnClickListener(this);
        findViewById(R.id.notecardEditButton).setOnClickListener(this);
        findViewById(R.id.notecardErrorDiscard).setOnClickListener(this);
        this.editMode = false;
        if (this.noteEntry != null) {
            SLInventoryEntry sLInventoryEntry = this.noteEntry;
            Intrinsics.checkNotNull(sLInventoryEntry);
            string = sLInventoryEntry.name;
        } else {
            string = getString(R.string.new_notecard_title);
        }
        this.notecardTitle = string;
        if (this.noteEntry != null) {
            SLInventoryEntry sLInventoryEntry2 = this.noteEntry;
            Intrinsics.checkNotNull(sLInventoryEntry2);
            string2 = sLInventoryEntry2.description;
        } else {
            string2 = getString(R.string.new_notecard_description_format, new Object[]{DateFormat.getDateTimeInstance(3, 3).format(new Date())});
        }
        this.notecardDescription = string2;
        ((EditText) findViewById(R.id.notecardEditTitle)).setText(this.notecardTitle);
        ((EditText) findViewById(R.id.notecardEditDescription)).setText(this.notecardDescription);
        SubscriptionData<UUID, SLAgentCircuit> subscriptionData = this.agentCircuit;
        Subscribable<UUID, SLAgentCircuit> subscribableAgentCircuits = UserManager.INSTANCE.agentCircuits();
        UserManager userManager = this.userManager;
        Intrinsics.checkNotNull(userManager);
        subscriptionData.subscribe(subscribableAgentCircuits, userManager.getUserID());
        if (this.noteEntry != null) {
            SubscriptionData<AssetKey, AssetData> subscriptionData2 = this.notecardAssetSubscription;
            UserManager userManager2 = this.userManager;
            Intrinsics.checkNotNull(userManager2);
            Subscribable<AssetKey, AssetData> pool = userManager2.getAssetResponseCacher().getPool();
            AssetKey.Companion companion = AssetKey.INSTANCE;
            SLInventoryEntry sLInventoryEntry3 = this.noteEntry;
            Intrinsics.checkNotNull(sLInventoryEntry3);
            subscriptionData2.subscribe(pool, companion.createInventoryKey(sLInventoryEntry3, this.taskUUID));
            updateButtonsForMode();
            return;
        }
        this.notecard = new SLNotecard(this.isEditingScript);
        updateButtonsForMode();
        startEditing();
    }

    @Override // android.app.Activity
    public boolean onCreateOptionsMenu(Menu menu) {
        Intrinsics.checkNotNullParameter(menu, "menu");
        getMenuInflater().inflate(R.menu.notecard_menu, menu);
        this.menuItemNewAttachment = menu.findItem(R.id.item_new_attachment);
        if (this.menuItemNewAttachment == null) {
            return true;
        }
        MenuItem menuItem = this.menuItemNewAttachment;
        Intrinsics.checkNotNull(menuItem);
        menuItem.setVisible(this.editMode);
        return true;
    }

    @Override // android.app.Activity
    public boolean onOptionsItemSelected(MenuItem menuItem) {
        Intrinsics.checkNotNullParameter(menuItem, "menuItem");
        if (menuItem.getItemId() == R.id.item_new_attachment) {
            createNewAttachment();
            return true;
        }
        return super.onOptionsItemSelected(menuItem);
    }

    /* JADX INFO: compiled from: NotecardEditActivity.kt */
    @Metadata(d1 = {"\u0000>\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0003\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002JF\u0010\u000b\u001a\u00020\f2\u0006\u0010\r\u001a\u00020\u000e2\u0006\u0010\u000f\u001a\u00020\u00102\b\u0010\u0011\u001a\u0004\u0018\u00010\u00102\b\u0010\u0012\u001a\u0004\u0018\u00010\u00132\u0006\u0010\u0014\u001a\u00020\u00152\b\u0010\u0016\u001a\u0004\u0018\u00010\u00102\u0006\u0010\u0017\u001a\u00020\u0007H\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000¨\u0006\u0018"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/inventory/NotecardEditActivity$Companion;", "", "()V", "INVENTORY_ENTRY_KEY", "", "IS_SCRIPT_KEY", "ITEM_FOR_ATTACHMENT_REQUEST", "", "PARENT_FOLDER_KEY", "TASK_LOCAL_ID_KEY", "TASK_UUID_KEY", "createIntent", "Landroid/content/Intent;", "context", "Landroid/content/Context;", "uuid", "Ljava/util/UUID;", "uuid2", "sLInventoryEntry", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryEntry;", "z", "", "uuid3", "i", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final Intent createIntent(Context context, UUID uuid, UUID uuid2, SLInventoryEntry sLInventoryEntry, boolean z, UUID uuid3, int i) {
            Intrinsics.checkNotNullParameter(context, "context");
            Intrinsics.checkNotNullParameter(uuid, "uuid");
            Intent intent = new Intent(context, (Class<?>) NotecardEditActivity.class);
            intent.putExtra("activeAgentUUID", uuid.toString());
            if (uuid2 != null) {
                intent.putExtra(NotecardEditActivity.PARENT_FOLDER_KEY, uuid2.toString());
            }
            if (sLInventoryEntry != null) {
                intent.putExtra(NotecardEditActivity.INVENTORY_ENTRY_KEY, sLInventoryEntry);
            }
            if (uuid3 != null) {
                intent.putExtra(NotecardEditActivity.TASK_UUID_KEY, uuid3.toString());
            }
            intent.putExtra(NotecardEditActivity.TASK_LOCAL_ID_KEY, i);
            intent.putExtra(NotecardEditActivity.IS_SCRIPT_KEY, z);
            return intent;
        }
    }
}
