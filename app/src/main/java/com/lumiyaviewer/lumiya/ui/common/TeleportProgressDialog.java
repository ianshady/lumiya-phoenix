package com.lumiyaviewer.lumiya.ui.common;

import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.eventbus.EventHandler;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.events.SLTeleportResultEvent;
import com.lumiyaviewer.lumiya.slproto.modules.SLModules;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.chat.ChatNewActivity;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: TeleportProgressDialog.kt */
/* JADX INFO: loaded from: classes8.dex */
@Metadata(d1 = {"\u0000>\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\b\u0016\u0018\u0000 \u00152\u00020\u00012\u00020\u0002:\u0001\u0015B\u001f\u0012\u0006\u0010\u0003\u001a\u00020\u0004\u0012\b\u0010\u0005\u001a\u0004\u0018\u00010\u0006\u0012\u0006\u0010\u0007\u001a\u00020\b¢\u0006\u0002\u0010\tJ\u0010\u0010\f\u001a\u00020\r2\u0006\u0010\u000e\u001a\u00020\u000fH\u0007J\u0010\u0010\u0010\u001a\u00020\r2\u0006\u0010\u0011\u001a\u00020\u0012H\u0016J\b\u0010\u0013\u001a\u00020\rH\u0016J\b\u0010\u0014\u001a\u00020\rH\u0014R\u000e\u0010\n\u001a\u00020\u000bX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0005\u001a\u0004\u0018\u00010\u0006X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0016"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/common/TeleportProgressDialog;", "Landroid/app/ProgressDialog;", "Landroid/content/DialogInterface$OnCancelListener;", "context", "Landroid/content/Context;", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "i", "", "(Landroid/content/Context;Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;I)V", "mHandler", "Landroid/os/Handler;", "handleTeleportResult", "", "teleportResultEvent", "Lcom/lumiyaviewer/lumiya/slproto/events/SLTeleportResultEvent;", "onCancel", "dialogInterface", "Landroid/content/DialogInterface;", "onStart", "onStop", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class TeleportProgressDialog extends ProgressDialog implements DialogInterface.OnCancelListener {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private final Handler mHandler;
    private final UserManager userManager;

    @JvmStatic
    public static final void TeleportToLandmark(Context context, UserManager userManager, UUID uuid, boolean z) {
        INSTANCE.TeleportToLandmark(context, userManager, uuid, z);
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public TeleportProgressDialog(Context context, UserManager userManager, int i) {
        super(context);
        Intrinsics.checkNotNullParameter(context, "context");
        this.userManager = userManager;
        this.mHandler = new Handler(Looper.getMainLooper());
        setMessage(context.getString(i));
        setCancelable(true);
        setIndeterminate(true);
        setOnCancelListener(this);
    }

    /* JADX INFO: compiled from: TeleportProgressDialog.kt */
    @Metadata(d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J*\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00062\b\u0010\u0007\u001a\u0004\u0018\u00010\b2\u0006\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\fH\u0007¨\u0006\r"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/common/TeleportProgressDialog$Companion;", "", "()V", "TeleportToLandmark", "", "context", "Landroid/content/Context;", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "uuid", "Ljava/util/UUID;", "z", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final void TeleportToLandmark(final Context context, final UserManager userManager, final UUID uuid, boolean z) {
            Intrinsics.checkNotNullParameter(context, "context");
            Intrinsics.checkNotNullParameter(uuid, "uuid");
            final SLAgentCircuit activeAgentCircuit = userManager != null ? userManager.getActiveAgentCircuit() : null;
            if (userManager == null || activeAgentCircuit == null) {
                return;
            }
            SLModules modules = activeAgentCircuit.getModules();
            Intrinsics.checkNotNull(modules);
            if (!modules.getRlvController().canTeleportToLandmark()) {
                return;
            }
            final Runnable runnable = new Runnable() { // from class: com.lumiyaviewer.lumiya.ui.common.TeleportProgressDialog$Companion$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    TeleportProgressDialog.Companion.TeleportToLandmark$lambda$0(activeAgentCircuit, uuid, context, userManager);
                }
            };
            if (!z) {
                runnable.run();
                return;
            }
            AlertDialog.Builder builder = new AlertDialog.Builder(context);
            builder.setMessage(context.getString(R.string.teleport_confirm_title)).setCancelable(true).setPositiveButton("Yes", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.common.TeleportProgressDialog$Companion$$ExternalSyntheticLambda1
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i) {
                    TeleportProgressDialog.Companion.TeleportToLandmark$lambda$1(runnable, dialogInterface, i);
                }
            }).setNegativeButton("No", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.common.TeleportProgressDialog$Companion$$ExternalSyntheticLambda2
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i) {
                    dialogInterface.cancel();
                }
            });
            builder.create().show();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void TeleportToLandmark$lambda$0(SLAgentCircuit $activeAgentCircuit, UUID uuid, Context context, UserManager $userManager) {
            Intrinsics.checkNotNullParameter(uuid, "$uuid");
            Intrinsics.checkNotNullParameter(context, "$context");
            SLModules modules = $activeAgentCircuit.getModules();
            Intrinsics.checkNotNull(modules);
            if (modules.getRlvController().canTeleportToLandmark()) {
                $activeAgentCircuit.TeleportToLandmarkAsset(uuid);
                new TeleportProgressDialog(context, $userManager, R.string.teleporting_progress_message).show();
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void TeleportToLandmark$lambda$1(Runnable runnable, DialogInterface dialogInterface, int i) {
            Intrinsics.checkNotNullParameter(runnable, "$runnable");
            dialogInterface.dismiss();
            runnable.run();
        }
    }

    @EventHandler
    public final void handleTeleportResult(SLTeleportResultEvent teleportResultEvent) {
        Intrinsics.checkNotNullParameter(teleportResultEvent, "teleportResultEvent");
        boolean isShowing = isShowing();
        Debug.Log("TeleportResult: success = " + teleportResultEvent.success);
        try {
            dismiss();
        } catch (Exception e) {
            Debug.Warning(e);
        }
        if (teleportResultEvent.success) {
            Intent intent = new Intent(getContext(), (Class<?>) ChatNewActivity.class);
            if (this.userManager != null) {
                ActivityUtils.setActiveAgentID(intent, this.userManager.getUserID());
            }
            intent.addFlags(335577088);
            getContext().startActivity(intent);
            return;
        }
        if (isShowing) {
            AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
            builder.setTitle(getContext().getString(R.string.teleport_failed_dialog_title));
            builder.setMessage(teleportResultEvent.message);
            builder.setCancelable(true);
            builder.create().show();
        }
    }

    @Override // android.content.DialogInterface.OnCancelListener
    public void onCancel(DialogInterface dialogInterface) {
        Intrinsics.checkNotNullParameter(dialogInterface, "dialogInterface");
        if (this.userManager != null) {
            try {
                SLAgentCircuit activeAgentCircuit = this.userManager.getActiveAgentCircuit();
                if (activeAgentCircuit != null) {
                    SLModules modules = activeAgentCircuit.getModules();
                    Intrinsics.checkNotNull(modules);
                    modules.getWorldMap().CancelPendingTeleports();
                }
            } catch (Exception e) {
                Debug.Warning(e);
            }
        }
    }

    @Override // android.app.ProgressDialog, android.app.Dialog
    public void onStart() {
        super.onStart();
        if (this.userManager != null) {
            this.userManager.getEventBus().subscribe(this, null, this.mHandler);
        }
    }

    @Override // android.app.ProgressDialog, android.app.Dialog
    protected void onStop() {
        if (this.userManager != null) {
            this.userManager.getEventBus().unsubscribe(this);
        }
        super.onStop();
    }
}
