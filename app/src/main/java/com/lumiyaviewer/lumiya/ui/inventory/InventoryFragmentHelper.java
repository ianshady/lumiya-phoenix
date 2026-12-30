package com.lumiyaviewer.lumiya.ui.inventory;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import com.google.common.base.Strings;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.inventory.SLAssetType;
import com.lumiyaviewer.lumiya.slproto.inventory.SLInventory;
import com.lumiyaviewer.lumiya.slproto.inventory.SLInventoryEntry;
import com.lumiyaviewer.lumiya.slproto.modules.SLModules;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.ParcelData;
import com.lumiyaviewer.lumiya.slproto.users.manager.CurrentLocationInfo;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.avapicker.AvatarPickerForShare;
import com.lumiyaviewer.lumiya.ui.common.ActivityUtils;
import com.lumiyaviewer.lumiya.ui.common.ChatterFragment;
import com.lumiyaviewer.lumiya.ui.common.DetailsActivity;
import com.lumiyaviewer.lumiya.ui.common.TeleportProgressDialog;
import java.util.Arrays;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.StringCompanionObject;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: InventoryFragmentHelper.kt */
/* JADX INFO: loaded from: classes12.dex */
@Metadata(d1 = {"\u0000x\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\b\b\n\u0002\u0010\b\n\u0002\b\u0007\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\t\b\u0016\u0018\u0000 =2\u00020\u0001:\u0001=B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J.\u0010\u0005\u001a\u00020\u00062\b\u0010\u0007\u001a\u0004\u0018\u00010\b2\b\u0010\t\u001a\u0004\u0018\u00010\n2\b\u0010\u000b\u001a\u0004\u0018\u00010\f2\b\u0010\r\u001a\u0004\u0018\u00010\u000eJ\u0015\u0010\u000f\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\bH\u0000¢\u0006\u0002\b\u0010J\u0015\u0010\u0011\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\bH\u0000¢\u0006\u0002\b\u0012J!\u0010\u0013\u001a\u00020\u00062\b\u0010\u0007\u001a\u0004\u0018\u00010\b2\b\u0010\r\u001a\u0004\u0018\u00010\u000eH\u0000¢\u0006\u0002\b\u0014J\u001d\u0010\u0015\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010\u0016\u001a\u00020\u0017H\u0000¢\u0006\u0002\b\u0018J\u0015\u0010\u0019\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\bH\u0000¢\u0006\u0002\b\u001aJ\u0015\u0010\u001b\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\bH\u0000¢\u0006\u0002\b\u001cJ\u0010\u0010\u001d\u001a\u00020\u00062\u0006\u0010\u001e\u001a\u00020\u001fH\u0002J\n\u0010 \u001a\u0004\u0018\u00010!H\u0002J\n\u0010\"\u001a\u0004\u0018\u00010#H\u0002J\u000f\u0010$\u001a\u0004\u0018\u00010%H\u0000¢\u0006\u0002\b&J\n\u0010'\u001a\u0004\u0018\u00010(H\u0002J\u001d\u0010)\u001a\u00020*2\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010\u0016\u001a\u00020\u0017H\u0000¢\u0006\u0002\b+J:\u0010,\u001a\u00020\u00062\u0006\u0010-\u001a\u00020*2\u0006\u0010.\u001a\u00020%2\u0006\u0010\u0007\u001a\u00020\b2\b\u0010\r\u001a\u0004\u0018\u00010\u000e2\u0006\u0010/\u001a\u0002002\u0006\u0010\u0016\u001a\u00020\u0017H\u0002J\"\u00101\u001a\u00020\u00062\u0006\u00102\u001a\u0002032\u0006\u0010\u0007\u001a\u00020\b2\b\u00104\u001a\u0004\u0018\u000105H\u0002J4\u00106\u001a\u00020\u00062\u0006\u00102\u001a\u0002032\u0006\u0010.\u001a\u00020%2\u0006\u0010\u0007\u001a\u00020\b2\b\u0010\u000b\u001a\u0004\u0018\u00010\f2\b\u00104\u001a\u0004\u0018\u000105H\u0002J\"\u00107\u001a\u00020\u00062\u0006\u00102\u001a\u0002032\u0006\u0010\u0007\u001a\u00020\b2\b\u00104\u001a\u0004\u0018\u000105H\u0002J\"\u00108\u001a\u00020\u00062\b\u0010\u0007\u001a\u0004\u0018\u00010\b2\u0006\u0010/\u001a\u0002002\u0006\u0010\u0016\u001a\u00020\u0017H\u0002J:\u00109\u001a\u00020\u00062\b\u0010\r\u001a\u0004\u0018\u00010\u000e2\u0006\u0010:\u001a\u00020!2\u0006\u0010\t\u001a\u00020\n2\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010/\u001a\u0002002\u0006\u0010\u0016\u001a\u00020\u0017H\u0002J\u0010\u0010;\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\bH\u0002J\u0012\u0010<\u001a\u00020\u00062\b\u0010\u0007\u001a\u0004\u0018\u00010\bH\u0002R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006>"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/inventory/InventoryFragmentHelper;", "", "fragment", "Landroidx/fragment/app/Fragment;", "(Landroidx/fragment/app/Fragment;)V", "ConfirmShareInventoryEntry", "", "sLInventoryEntry", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryEntry;", ChatterFragment.CHATTER_ID_KEY, "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "str", "", "runnable", "Ljava/lang/Runnable;", "CreateNewFolder", "CreateNewFolder$app_debug", "CreateNewLandmark", "CreateNewLandmark$app_debug", "DeleteInventoryEntry", "DeleteInventoryEntry$app_debug", "PerformInventoryAction", "i", "", "PerformInventoryAction$app_debug", "RenameInventoryEntry", "RenameInventoryEntry$app_debug", "ShareInventoryEntry", "ShareInventoryEntry$app_debug", "ViewTexture", "uuid", "Ljava/util/UUID;", "getActiveAgentCircuit", "Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;", "getContext", "Landroid/content/Context;", "getInventory", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventory;", "getInventory$app_debug", "getUserManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "isActionAllowed", "", "isActionAllowed$app_debug", "onDeleteConfirmed", "z", "sLInventory", "dialogInterface", "Landroid/content/DialogInterface;", "onFolderNameEntered", "dialog", "Landroid/app/Dialog;", "view", "Landroid/view/View;", "onLandmarkNameEntered", "onRenameEntered", "onRezConfirmed", "onShareConfirmed", "sLAgentCircuit", "showRezDialog", "showTeleportDialog", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class InventoryFragmentHelper {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    public static final int SORT_ORDER_ALPHA = 1;
    private static final String SORT_ORDER_KEY = "inventorySortOrder";
    public static final int SORT_ORDER_NEWEST_FIRST = 0;
    private final Fragment fragment;

    @JvmStatic
    public static final int getSortOrder(Context context) {
        return INSTANCE.getSortOrder(context);
    }

    public InventoryFragmentHelper(Fragment fragment) {
        Intrinsics.checkNotNullParameter(fragment, "fragment");
        this.fragment = fragment;
    }

    private final void ViewTexture(UUID uuid) {
        UserManager userManager = getUserManager();
        FragmentActivity activity = this.fragment.getActivity();
        if (activity == null || userManager == null) {
            return;
        }
        DetailsActivity.INSTANCE.showEmbeddedDetails(activity, TextureViewFragment.class, TextureViewFragment.INSTANCE.makeArguments(userManager.getUserID(), uuid));
    }

    private final SLAgentCircuit getActiveAgentCircuit() {
        UserManager userManager = getUserManager();
        if (userManager != null) {
            return userManager.getActiveAgentCircuit();
        }
        return null;
    }

    private final Context getContext() {
        return this.fragment.getContext();
    }

    private final UserManager getUserManager() {
        UserManager userManager = UserManager.INSTANCE.getUserManager(ActivityUtils.getActiveAgentID(this.fragment.getArguments()));
        if (userManager != null) {
            return userManager;
        }
        FragmentActivity activity = this.fragment.getActivity();
        if (activity != null) {
            return UserManager.INSTANCE.getUserManager(ActivityUtils.getActiveAgentID(activity.getIntent()));
        }
        return null;
    }

    private final void onLandmarkNameEntered(Dialog dialog, SLInventory sLInventory, SLInventoryEntry sLInventoryEntry, String str, View view) {
        View viewFindViewById = dialog.findViewById(R.id.itemNameText);
        Intrinsics.checkNotNull(viewFindViewById, "null cannot be cast to non-null type android.widget.EditText");
        String trim = StringsKt.trim((CharSequence) ((EditText) viewFindViewById).getText().toString()).toString();
        if (trim.length() > 0) {
            sLInventory.DoCreateNewLandmark(sLInventoryEntry, trim, str);
        }
        dialog.dismiss();
    }

    private final void onDeleteConfirmed(boolean z, SLInventory sLInventory, SLInventoryEntry sLInventoryEntry, Runnable runnable, DialogInterface dialogInterface, int i) {
        dialogInterface.dismiss();
        if (z) {
            sLInventory.DeleteInventoryItem(sLInventoryEntry);
        } else {
            sLInventory.TrashInventoryItem(sLInventoryEntry);
        }
        if (runnable != null) {
            runnable.run();
        }
    }

    private final void onShareConfirmed(Runnable runnable, SLAgentCircuit sLAgentCircuit, ChatterID chatterID, SLInventoryEntry sLInventoryEntry, DialogInterface dialogInterface, int i) {
        dialogInterface.dismiss();
        if (runnable != null) {
            runnable.run();
        }
        UUID optionalChatterUUID = chatterID.getOptionalChatterUUID();
        Intrinsics.checkNotNull(optionalChatterUUID);
        sLAgentCircuit.OfferInventoryItem(optionalChatterUUID, sLInventoryEntry);
    }

    private final void showRezDialog(final SLInventoryEntry sLInventoryEntry) {
        Context context = getContext();
        Intrinsics.checkNotNull(context);
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        Context context2 = getContext();
        Intrinsics.checkNotNull(context2);
        builder.setMessage(context2.getString(R.string.rez_confirm_title)).setCancelable(true).setPositiveButton("Yes", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.inventory.InventoryFragmentHelper$$ExternalSyntheticLambda8
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                InventoryFragmentHelper.showRezDialog$lambda$0(InventoryFragmentHelper.this, sLInventoryEntry, dialogInterface, i);
            }
        }).setNegativeButton("No", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.inventory.InventoryFragmentHelper$$ExternalSyntheticLambda9
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                dialogInterface.cancel();
            }
        });
        builder.create().show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void showRezDialog$lambda$0(InventoryFragmentHelper this$0, SLInventoryEntry sLInventoryEntry, DialogInterface dialogInterface, int i) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(sLInventoryEntry, "$sLInventoryEntry");
        Intrinsics.checkNotNull(dialogInterface);
        this$0.onRezConfirmed(sLInventoryEntry, dialogInterface, i);
    }

    private final void showTeleportDialog(SLInventoryEntry sLInventoryEntry) {
        if (getUserManager() == null || sLInventoryEntry == null) {
            return;
        }
        TeleportProgressDialog.Companion companion = TeleportProgressDialog.INSTANCE;
        Context context = getContext();
        Intrinsics.checkNotNull(context);
        UserManager userManager = getUserManager();
        UUID uuid = sLInventoryEntry.assetUUID;
        Intrinsics.checkNotNull(uuid);
        companion.TeleportToLandmark(context, userManager, uuid, true);
    }

    public final void ConfirmShareInventoryEntry(final SLInventoryEntry sLInventoryEntry, final ChatterID chatterID, String str, final Runnable runnable) {
        final SLAgentCircuit activeAgentCircuit = getActiveAgentCircuit();
        if (sLInventoryEntry == null || chatterID == null || activeAgentCircuit == null) {
            return;
        }
        Context context = getContext();
        Intrinsics.checkNotNull(context);
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        StringCompanionObject stringCompanionObject = StringCompanionObject.INSTANCE;
        Context context2 = getContext();
        Intrinsics.checkNotNull(context2);
        String string = context2.getString(R.string.share_inv_item_title);
        Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
        String str2 = String.format(string, Arrays.copyOf(new Object[]{sLInventoryEntry.name, str}, 2));
        Intrinsics.checkNotNullExpressionValue(str2, "format(...)");
        builder.setMessage(str2).setCancelable(true).setPositiveButton("Yes", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.inventory.InventoryFragmentHelper$$ExternalSyntheticLambda0
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                InventoryFragmentHelper.ConfirmShareInventoryEntry$lambda$2(InventoryFragmentHelper.this, runnable, activeAgentCircuit, chatterID, sLInventoryEntry, dialogInterface, i);
            }
        }).setNegativeButton("No", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.inventory.InventoryFragmentHelper$$ExternalSyntheticLambda3
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                dialogInterface.cancel();
            }
        });
        builder.create().show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void ConfirmShareInventoryEntry$lambda$2(InventoryFragmentHelper this$0, Runnable $runnable, SLAgentCircuit $activeAgentCircuit, ChatterID $chatterID, SLInventoryEntry $sLInventoryEntry, DialogInterface dialogInterface, int i) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNull(dialogInterface);
        this$0.onShareConfirmed($runnable, $activeAgentCircuit, $chatterID, $sLInventoryEntry, dialogInterface, i);
    }

    public final void CreateNewFolder$app_debug(final SLInventoryEntry sLInventoryEntry) {
        Intrinsics.checkNotNullParameter(sLInventoryEntry, "sLInventoryEntry");
        Context context = getContext();
        Intrinsics.checkNotNull(context);
        final Dialog dialog = new Dialog(context);
        dialog.setContentView(R.layout.inv_rename_dialog);
        dialog.setTitle(R.string.new_folder_dialog_title);
        View viewFindViewById = dialog.findViewById(R.id.okButton);
        Intrinsics.checkNotNull(viewFindViewById, "null cannot be cast to non-null type android.widget.Button");
        ((Button) viewFindViewById).setText(R.string.create_folder_button);
        dialog.findViewById(R.id.okButton).setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.inventory.InventoryFragmentHelper$$ExternalSyntheticLambda10
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                InventoryFragmentHelper.CreateNewFolder$lambda$4(InventoryFragmentHelper.this, dialog, sLInventoryEntry, view);
            }
        });
        dialog.findViewById(R.id.cancelButton).setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.inventory.InventoryFragmentHelper$$ExternalSyntheticLambda11
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                InventoryFragmentHelper.CreateNewFolder$lambda$5(dialog, view);
            }
        });
        dialog.show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void CreateNewFolder$lambda$4(InventoryFragmentHelper this$0, Dialog dialog, SLInventoryEntry sLInventoryEntry, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(dialog, "$dialog");
        Intrinsics.checkNotNullParameter(sLInventoryEntry, "$sLInventoryEntry");
        this$0.onFolderNameEntered(dialog, sLInventoryEntry, view);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void CreateNewFolder$lambda$5(Dialog dialog, View it) {
        Intrinsics.checkNotNullParameter(dialog, "$dialog");
        dialog.cancel();
    }

    public final void CreateNewLandmark$app_debug(final SLInventoryEntry sLInventoryEntry) {
        ParcelData parcelData;
        Intrinsics.checkNotNullParameter(sLInventoryEntry, "sLInventoryEntry");
        String str = null;
        UserManager userManager = getUserManager();
        SLAgentCircuit activeAgentCircuit = getActiveAgentCircuit();
        final SLInventory inventory = getInventory$app_debug();
        if (activeAgentCircuit == null || userManager == null || inventory == null) {
            return;
        }
        LLVector3 lLVector3 = new LLVector3();
        String regionName = activeAgentCircuit.getRegionName();
        String regionName2 = regionName == null ? "Simulator" : regionName;
        SLModules modules = activeAgentCircuit.getModules();
        Intrinsics.checkNotNull(modules);
        modules.getAvatarControl().getAgentPosition().getPosition(lLVector3);
        CurrentLocationInfo currentLocationInfoSnapshot = userManager.getCurrentLocationInfoSnapshot();
        if (currentLocationInfoSnapshot != null && (parcelData = currentLocationInfoSnapshot.getParcelDataValue()) != null) {
            str = parcelData.getName();
        }
        if (Strings.isNullOrEmpty(str)) {
            str = "Landmark";
        }
        StringCompanionObject stringCompanionObject = StringCompanionObject.INSTANCE;
        final String format = String.format("%s, %s (%d, %d, %d)", Arrays.copyOf(new Object[]{str, regionName2, Integer.valueOf((int) lLVector3.getX()), Integer.valueOf((int) lLVector3.getY()), Integer.valueOf((int) lLVector3.getZ())}, 5));
        Intrinsics.checkNotNullExpressionValue(format, "format(...)");
        Context context = getContext();
        Intrinsics.checkNotNull(context);
        final Dialog dialog = new Dialog(context);
        dialog.setContentView(R.layout.inv_rename_dialog);
        dialog.setTitle(R.string.new_landmark_dialog_title);
        View viewFindViewById = dialog.findViewById(R.id.okButton);
        Intrinsics.checkNotNull(viewFindViewById, "null cannot be cast to non-null type android.widget.Button");
        ((Button) viewFindViewById).setText(R.string.create_folder_button);
        View viewFindViewById2 = dialog.findViewById(R.id.itemNameText);
        Intrinsics.checkNotNull(viewFindViewById2, "null cannot be cast to non-null type android.widget.EditText");
        ((EditText) viewFindViewById2).setText(str);
        dialog.findViewById(R.id.okButton).setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.inventory.InventoryFragmentHelper$$ExternalSyntheticLambda4
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                InventoryFragmentHelper.CreateNewLandmark$lambda$6(InventoryFragmentHelper.this, dialog, inventory, sLInventoryEntry, format, view);
            }
        });
        dialog.findViewById(R.id.cancelButton).setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.inventory.InventoryFragmentHelper$$ExternalSyntheticLambda5
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                InventoryFragmentHelper.CreateNewLandmark$lambda$7(dialog, view);
            }
        });
        dialog.show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void CreateNewLandmark$lambda$6(InventoryFragmentHelper this$0, Dialog dialog, SLInventory $inventory, SLInventoryEntry sLInventoryEntry, String format, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(dialog, "$dialog");
        Intrinsics.checkNotNullParameter(sLInventoryEntry, "$sLInventoryEntry");
        Intrinsics.checkNotNullParameter(format, "$format");
        this$0.onLandmarkNameEntered(dialog, $inventory, sLInventoryEntry, format, view);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void CreateNewLandmark$lambda$7(Dialog dialog, View it) {
        Intrinsics.checkNotNullParameter(dialog, "$dialog");
        dialog.cancel();
    }

    public final void DeleteInventoryEntry$app_debug(final SLInventoryEntry sLInventoryEntry, final Runnable runnable) {
        boolean zIsLink;
        final SLInventory inventory = getInventory$app_debug();
        if (inventory == null || sLInventoryEntry == null) {
            return;
        }
        if (inventory.canMoveToTrash(sLInventoryEntry)) {
            zIsLink = sLInventoryEntry.isLink();
        } else {
            zIsLink = true;
        }
        final boolean isLink = zIsLink;
        Context context = getContext();
        Intrinsics.checkNotNull(context);
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        Context context2 = getContext();
        Intrinsics.checkNotNull(context2);
        builder.setMessage(context2.getString(isLink ? R.string.delete_inv_item_title : R.string.trash_inv_item_title)).setCancelable(true).setPositiveButton("Yes", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.inventory.InventoryFragmentHelper$$ExternalSyntheticLambda6
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                InventoryFragmentHelper.DeleteInventoryEntry$lambda$8(InventoryFragmentHelper.this, isLink, inventory, sLInventoryEntry, runnable, dialogInterface, i);
            }
        }).setNegativeButton("No", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.inventory.InventoryFragmentHelper$$ExternalSyntheticLambda7
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                dialogInterface.cancel();
            }
        });
        builder.create().show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void DeleteInventoryEntry$lambda$8(InventoryFragmentHelper this$0, boolean $isLink, SLInventory $inventory, SLInventoryEntry $sLInventoryEntry, Runnable $runnable, DialogInterface dialogInterface, int i) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNull(dialogInterface);
        this$0.onDeleteConfirmed($isLink, $inventory, $sLInventoryEntry, $runnable, dialogInterface, i);
    }

    public final void PerformInventoryAction$app_debug(SLInventoryEntry sLInventoryEntry, int i) {
        Intrinsics.checkNotNullParameter(sLInventoryEntry, "sLInventoryEntry");
        Debug.Log("PerformInventoryAction: entry = " + sLInventoryEntry);
        switch (i) {
            case R.string.asset_action_edit /* com.lumiyaviewer.lumiya.R.string.asset_action_edit */:
                UserManager userManager = getUserManager();
                if (userManager != null) {
                    Context context = getContext();
                    Intrinsics.checkNotNull(context);
                    NotecardEditActivity.Companion companion = NotecardEditActivity.INSTANCE;
                    Context context2 = getContext();
                    Intrinsics.checkNotNull(context2);
                    context.startActivity(companion.createIntent(context2, userManager.getUserID(), sLInventoryEntry.parentUUID, sLInventoryEntry, sLInventoryEntry.invType == 10, null, 0));
                }
                break;
            case R.string.asset_action_rez /* com.lumiyaviewer.lumiya.R.string.asset_action_rez */:
                showRezDialog(sLInventoryEntry);
                break;
            case R.string.asset_action_teleport /* com.lumiyaviewer.lumiya.R.string.asset_action_teleport */:
                showTeleportDialog(sLInventoryEntry);
                break;
            case R.string.asset_action_view /* com.lumiyaviewer.lumiya.R.string.asset_action_view */:
                Debug.Log("Inventory: view action for asset type = " + sLInventoryEntry.assetType);
                if (sLInventoryEntry.assetType == SLAssetType.AT_TEXTURE.getTypeCode()) {
                    UUID uuid = sLInventoryEntry.assetUUID;
                    Intrinsics.checkNotNull(uuid);
                    ViewTexture(uuid);
                }
                break;
        }
    }

    public final void RenameInventoryEntry$app_debug(final SLInventoryEntry sLInventoryEntry) {
        Intrinsics.checkNotNullParameter(sLInventoryEntry, "sLInventoryEntry");
        Context context = getContext();
        Intrinsics.checkNotNull(context);
        final Dialog dialog = new Dialog(context);
        dialog.setContentView(R.layout.inv_rename_dialog);
        dialog.setTitle(R.string.rename_inv_item_title);
        View viewFindViewById = dialog.findViewById(R.id.itemNameText);
        Intrinsics.checkNotNull(viewFindViewById, "null cannot be cast to non-null type android.widget.EditText");
        ((EditText) viewFindViewById).setText(sLInventoryEntry.name);
        dialog.findViewById(R.id.okButton).setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.inventory.InventoryFragmentHelper$$ExternalSyntheticLambda1
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                InventoryFragmentHelper.RenameInventoryEntry$lambda$10(InventoryFragmentHelper.this, dialog, sLInventoryEntry, view);
            }
        });
        dialog.findViewById(R.id.cancelButton).setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.inventory.InventoryFragmentHelper$$ExternalSyntheticLambda2
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                InventoryFragmentHelper.RenameInventoryEntry$lambda$11(dialog, view);
            }
        });
        dialog.show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void RenameInventoryEntry$lambda$10(InventoryFragmentHelper this$0, Dialog dialog, SLInventoryEntry sLInventoryEntry, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(dialog, "$dialog");
        Intrinsics.checkNotNullParameter(sLInventoryEntry, "$sLInventoryEntry");
        this$0.onRenameEntered(dialog, sLInventoryEntry, view);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void RenameInventoryEntry$lambda$11(Dialog dialog, View it) {
        Intrinsics.checkNotNullParameter(dialog, "$dialog");
        dialog.cancel();
    }

    public final void ShareInventoryEntry$app_debug(SLInventoryEntry sLInventoryEntry) {
        Intrinsics.checkNotNullParameter(sLInventoryEntry, "sLInventoryEntry");
        UserManager userManager = getUserManager();
        FragmentActivity activity = this.fragment.getActivity();
        if (activity == null || userManager == null) {
            return;
        }
        DetailsActivity.INSTANCE.showEmbeddedDetails(activity, AvatarPickerForShare.class, AvatarPickerForShare.INSTANCE.makeArguments(userManager.getUserID(), sLInventoryEntry));
    }

    public final SLInventory getInventory$app_debug() {
        SLModules modules;
        SLAgentCircuit activeAgentCircuit = getActiveAgentCircuit();
        if (activeAgentCircuit == null || (modules = activeAgentCircuit.getModules()) == null) {
            return null;
        }
        return modules.getInventory();
    }

    public final boolean isActionAllowed$app_debug(SLInventoryEntry sLInventoryEntry, int i) {
        Intrinsics.checkNotNullParameter(sLInventoryEntry, "sLInventoryEntry");
        SLAgentCircuit activeAgentCircuit = getActiveAgentCircuit();
        if (activeAgentCircuit == null) {
            return false;
        }
        if (i == R.string.asset_action_teleport) {
            SLModules modules = activeAgentCircuit.getModules();
            Intrinsics.checkNotNull(modules);
            return modules.getRlvController().canTeleportToLandmark();
        }
        /* BUILD 9.201: @viewscript / @viewtexture /
         * @rez hide their inventory actions. */
        if (i == R.string.asset_action_edit
                && sLInventoryEntry.invType == 10) {
            SLModules modules9201 = activeAgentCircuit
                    .getModules();
            if (modules9201 != null && !modules9201
                    .getRlvController()
                    .canViewScript9201()) {
                return false;
            }
        }
        if (i == R.string.asset_action_view
                && sLInventoryEntry.assetType
                        == SLAssetType.AT_TEXTURE
                                .getTypeCode()) {
            SLModules modules9201 = activeAgentCircuit
                    .getModules();
            if (modules9201 != null && !modules9201
                    .getRlvController()
                    .canViewTexture9201()) {
                return false;
            }
        }
        if (i == R.string.asset_action_rez) {
            SLModules modules9201 = activeAgentCircuit
                    .getModules();
            if (modules9201 != null && !modules9201
                    .getRlvController().canRez9201()) {
                return false;
            }
        }
        if (i == R.string.asset_action_edit && sLInventoryEntry.invType == 7) {
            SLModules modules2 = activeAgentCircuit.getModules();
            Intrinsics.checkNotNull(modules2);
            if (!modules2.getRlvController().canViewNotecard()) {
                return false;
            }
        }
        return true;
    }

    private final void onFolderNameEntered(Dialog dialog, SLInventoryEntry sLInventoryEntry, View view) {
        View viewFindViewById = dialog.findViewById(R.id.itemNameText);
        Intrinsics.checkNotNull(viewFindViewById, "null cannot be cast to non-null type android.widget.EditText");
        String trim = StringsKt.trim((CharSequence) ((EditText) viewFindViewById).getText().toString()).toString();
        if (trim.length() > 0) {
            UserManager userManager = getUserManager();
            SLAgentCircuit activeAgentCircuit = userManager != null ? userManager.getActiveAgentCircuit() : null;
            if (activeAgentCircuit != null) {
                SLModules modules = activeAgentCircuit.getModules();
                Intrinsics.checkNotNull(modules);
                modules.getInventory().DoCreateNewFolder(sLInventoryEntry, trim, false, null);
            }
        }
        dialog.dismiss();
    }

    private final void onRezConfirmed(SLInventoryEntry sLInventoryEntry, DialogInterface dialogInterface, int i) {
        SLAgentCircuit activeAgentCircuit;
        dialogInterface.dismiss();
        if (sLInventoryEntry == null || (activeAgentCircuit = getActiveAgentCircuit()) == null) {
            return;
        }
        activeAgentCircuit.RezObject(sLInventoryEntry);
    }

    private final void onRenameEntered(Dialog dialog, SLInventoryEntry sLInventoryEntry, View view) {
        SLInventory inventory;
        View viewFindViewById = dialog.findViewById(R.id.itemNameText);
        Intrinsics.checkNotNull(viewFindViewById, "null cannot be cast to non-null type android.widget.EditText");
        String trim = StringsKt.trim((CharSequence) ((EditText) viewFindViewById).getText().toString()).toString();
        if ((trim.length() > 0) && (inventory = getInventory$app_debug()) != null) {
            inventory.RenameInventoryItem(sLInventoryEntry, trim);
        }
        dialog.dismiss();
    }

    /* JADX INFO: compiled from: InventoryFragmentHelper.kt */
    @Metadata(d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0003\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0012\u0010\b\u001a\u00020\u00042\b\u0010\t\u001a\u0004\u0018\u00010\nH\u0007J\u001d\u0010\u000b\u001a\u00020\f2\u0006\u0010\t\u001a\u00020\n2\u0006\u0010\r\u001a\u00020\u0004H\u0001¢\u0006\u0002\b\u000eR\u000e\u0010\u0003\u001a\u00020\u0004X\u0080T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000¨\u0006\u000f"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/inventory/InventoryFragmentHelper$Companion;", "", "()V", "SORT_ORDER_ALPHA", "", "SORT_ORDER_KEY", "", "SORT_ORDER_NEWEST_FIRST", "getSortOrder", "context", "Landroid/content/Context;", "setSortOrder", "", "i", "setSortOrder$app_debug", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final int getSortOrder(Context context) {
            if (context != null) {
                return PreferenceManager.getDefaultSharedPreferences(context.getApplicationContext()).getInt(InventoryFragmentHelper.SORT_ORDER_KEY, 0);
            }
            return 0;
        }

        @JvmStatic
        public final void setSortOrder$app_debug(Context context, int i) {
            Intrinsics.checkNotNullParameter(context, "context");
            SharedPreferences.Editor edit = PreferenceManager.getDefaultSharedPreferences(context.getApplicationContext()).edit();
            edit.putInt(InventoryFragmentHelper.SORT_ORDER_KEY, i);
            edit.apply();
        }
    }
}
