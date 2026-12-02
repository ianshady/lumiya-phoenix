package com.lumiyaviewer.lumiya.ui.common;

import android.app.Activity;
import android.content.DialogInterface;
import androidx.appcompat.app.AlertDialog;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.modules.SLModules;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.utils.UUIDPool;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: TeleportHomeDialog.kt */
/* JADX INFO: loaded from: classes8.dex */
@Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\bÆ\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0010\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u0006H\u0007¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/common/TeleportHomeDialog;", "", "()V", "show", "", "activity", "Landroid/app/Activity;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class TeleportHomeDialog {
    public static final TeleportHomeDialog INSTANCE = new TeleportHomeDialog();

    private TeleportHomeDialog() {
    }

    @JvmStatic
    public static final void show(final Activity activity) {
        final SLAgentCircuit activeAgentCircuit;
        Intrinsics.checkNotNullParameter(activity, "activity");
        final UserManager userManager = ActivityUtils.getUserManager(activity.getIntent());
        if (userManager == null || (activeAgentCircuit = userManager.getActiveAgentCircuit()) == null) {
            return;
        }
        SLModules modules = activeAgentCircuit.getModules();
        Intrinsics.checkNotNull(modules);
        if (!modules.getRlvController().canTeleportToLocation()) {
            return;
        }
        new AlertDialog.Builder(activity).setMessage(R.string.teleport_home_confirm_title).setPositiveButton("Yes", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.common.TeleportHomeDialog$$ExternalSyntheticLambda0
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                TeleportHomeDialog.show$lambda$0(activity, userManager, activeAgentCircuit, dialogInterface, i);
            }
        }).setNegativeButton("No", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.common.TeleportHomeDialog$$ExternalSyntheticLambda1
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                dialogInterface.cancel();
            }
        }).setCancelable(true).create().show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void show$lambda$0(Activity activity, UserManager userManager, SLAgentCircuit activeAgentCircuit, DialogInterface dialog, int i) {
        Intrinsics.checkNotNullParameter(activity, "$activity");
        Intrinsics.checkNotNullParameter(userManager, "$userManager");
        Intrinsics.checkNotNullParameter(activeAgentCircuit, "$activeAgentCircuit");
        new TeleportProgressDialog(activity, userManager, R.string.teleporting_progress_message).show();
        activeAgentCircuit.TeleportToLandmarkAsset(UUIDPool.ZeroUUID);
        dialog.dismiss();
    }
}
