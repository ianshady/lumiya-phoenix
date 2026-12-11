package com.lumiyaviewer.lumiya.ui.login;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.eventbus.EventBus;
import com.lumiyaviewer.lumiya.eventbus.EventHandler;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.SLGridConnection;
import com.lumiyaviewer.lumiya.slproto.events.SLDisconnectEvent;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.common.ActivityUtils;
import com.lumiyaviewer.lumiya.utils.UUIDPool;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: LogoutDialog.kt */
/* JADX INFO: loaded from: classes18.dex */
@Metadata(d1 = {"\u0000N\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0007\b\u0016\u0018\u0000 \u001e2\u00020\u0001:\u0001\u001eB\u000f\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004B\u0017\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0006¢\u0006\u0002\u0010\u0007J\n\u0010\u0010\u001a\u0004\u0018\u00010\u0011H\u0002J\u0010\u0010\u0012\u001a\u00020\u00132\u0006\u0010\u0014\u001a\u00020\u0015H\u0007J\u0012\u0010\u0016\u001a\u00020\u00132\b\u0010\u0017\u001a\u0004\u0018\u00010\u0018H\u0014J\b\u0010\u000e\u001a\u00020\u0013H\u0002J\b\u0010\u0019\u001a\u00020\u0018H\u0016J\b\u0010\u001a\u001a\u00020\u0013H\u0016J\b\u0010\u001b\u001a\u00020\u0013H\u0014J\u0010\u0010\u001c\u001a\u00020\u00132\b\u0010\u001d\u001a\u0004\u0018\u00010\tR\u0010\u0010\b\u001a\u0004\u0018\u00010\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u000bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\rX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u000fX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u001f"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/login/LogoutDialog;", "Landroid/app/ProgressDialog;", "context", "Landroid/content/Context;", "(Landroid/content/Context;)V", "i", "", "(Landroid/content/Context;I)V", "agentUUID", "Ljava/util/UUID;", "eventBus", "Lcom/lumiyaviewer/lumiya/eventbus/EventBus;", "handler", "Landroid/os/Handler;", "onDisconnectTimeout", "Ljava/lang/Runnable;", "getUserManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "handleDisconnectEvent", "", "sLDisconnectEvent", "Lcom/lumiyaviewer/lumiya/slproto/events/SLDisconnectEvent;", "onCreate", "bundle", "Landroid/os/Bundle;", "onSaveInstanceState", "onStart", "onStop", "setAgentUUID", "uuid", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class LogoutDialog extends ProgressDialog {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final long DISCONNECT_TIMEOUT = 5000;
    private UUID agentUUID;
    private final EventBus eventBus;
    private final Handler handler;
    private final Runnable onDisconnectTimeout;

    @JvmStatic
    public static final void show(Activity activity) {
        INSTANCE.show(activity);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onDisconnectTimeout$lambda$0(LogoutDialog this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.onDisconnectTimeout();
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public LogoutDialog(Context context) {
        super(context);
        Intrinsics.checkNotNullParameter(context, "context");
        this.eventBus = EventBus.INSTANCE.getInstance();
        this.handler = new Handler(Looper.getMainLooper());
        this.onDisconnectTimeout = new Runnable() { // from class: com.lumiyaviewer.lumiya.ui.login.LogoutDialog$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                LogoutDialog.onDisconnectTimeout$lambda$0(LogoutDialog.this);
            }
        };
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public LogoutDialog(Context context, int i) {
        super(context, i);
        Intrinsics.checkNotNullParameter(context, "context");
        this.eventBus = EventBus.INSTANCE.getInstance();
        this.handler = new Handler(Looper.getMainLooper());
        this.onDisconnectTimeout = new Runnable() { // from class: com.lumiyaviewer.lumiya.ui.login.LogoutDialog$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                LogoutDialog.onDisconnectTimeout$lambda$0(LogoutDialog.this);
            }
        };
    }

    private final UserManager getUserManager() {
        if (this.agentUUID != null) {
            return UserManager.INSTANCE.getUserManager(this.agentUUID);
        }
        return null;
    }

    @EventHandler
    public final void handleDisconnectEvent(SLDisconnectEvent sLDisconnectEvent) {
        Intrinsics.checkNotNullParameter(sLDisconnectEvent, "sLDisconnectEvent");
        Debug.Printf("LogoutDialog: disconnect event", new Object[0]);
        dismiss();
    }

    private final void onDisconnectTimeout() {
        boolean z = true;
        UserManager userManager = getUserManager();
        SLAgentCircuit activeAgentCircuit = userManager != null ? userManager.getActiveAgentCircuit() : null;
        SLGridConnection gridConnection = activeAgentCircuit != null ? activeAgentCircuit.getGridConnection() : null;
        if (userManager == null || activeAgentCircuit == null || gridConnection == null) {
            z = false;
        } else {
            gridConnection.forceDisconnect(true);
        }
        if (z) {
            return;
        }
        dismiss();
    }

    @Override // android.app.ProgressDialog, android.app.AlertDialog, android.app.Dialog
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setProgressStyle(0);
        setMessage(getContext().getString(R.string.logging_out));
        if (bundle != null) {
            this.agentUUID = UUIDPool.INSTANCE.getUUID(bundle.getString("agentUUID"));
        }
    }

    @Override // android.app.Dialog
    public Bundle onSaveInstanceState() {
        Bundle onSaveInstanceState = super.onSaveInstanceState();
        Intrinsics.checkNotNullExpressionValue(onSaveInstanceState, "onSaveInstanceState(...)");
        if (this.agentUUID != null) {
            onSaveInstanceState.putString("agentUUID", String.valueOf(this.agentUUID));
        }
        return onSaveInstanceState;
    }

    @Override // android.app.ProgressDialog, android.app.Dialog
    public void onStart() {
        boolean z = false;
        super.onStart();
        this.eventBus.subscribe(this, null, this.handler);
        UserManager userManager = getUserManager();
        SLAgentCircuit activeAgentCircuit = userManager != null ? userManager.getActiveAgentCircuit() : null;
        SLGridConnection gridConnection = activeAgentCircuit != null ? activeAgentCircuit.getGridConnection() : null;
        if (userManager != null && activeAgentCircuit != null && gridConnection != null) {
            Debug.Printf("LogoutDialog: connection is not null", new Object[0]);
            this.handler.postDelayed(this.onDisconnectTimeout, DISCONNECT_TIMEOUT);
            // BUILD 9.7-diag: silence media at the sign-out tap,
            // before the logout handshake/timeout -- the surface
            // manager outlives the activities and nothing else
            // on this path stopped it.
            com.lumiyaviewer.lumiya.media.MediaSurfaceManager.INSTANCE
                    .stopAllSurfaces();
            gridConnection.Disconnect();
            z = true;
        }
        if (z) {
            return;
        }
        com.lumiyaviewer.lumiya.media.MediaSurfaceManager.INSTANCE
                .stopAllSurfaces();
        dismiss();
        EventBus.INSTANCE.getInstance().publish(new SLDisconnectEvent(true, "Disconnected"));
    }

    @Override // android.app.ProgressDialog, android.app.Dialog
    protected void onStop() {
        this.handler.removeCallbacks(this.onDisconnectTimeout);
        this.eventBus.unsubscribe(this);
        super.onStop();
    }

    public final void setAgentUUID(UUID uuid) {
        this.agentUUID = uuid;
    }

    /* JADX INFO: compiled from: LogoutDialog.kt */
    @Metadata(d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\t\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0010\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\bH\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000¨\u0006\t"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/login/LogoutDialog$Companion;", "", "()V", "DISCONNECT_TIMEOUT", "", "show", "", "activity", "Landroid/app/Activity;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final void show(Activity activity) {
            Intrinsics.checkNotNullParameter(activity, "activity");
            UUID activeAgentID = ActivityUtils.getActiveAgentID(activity.getIntent());
            if (activeAgentID != null) {
                LogoutDialog logoutDialog = new LogoutDialog(activity);
                logoutDialog.setAgentUUID(activeAgentID);
                logoutDialog.show();
            }
        }
    }
}
