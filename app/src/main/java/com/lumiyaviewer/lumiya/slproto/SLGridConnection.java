package com.lumiyaviewer.lumiya.slproto;

import android.content.Context;
import com.google.common.collect.ImmutableList;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.GlobalOptions;
import com.lumiyaviewer.lumiya.LumiyaApp;
import com.lumiyaviewer.lumiya.StreamingMediaService;
import com.lumiyaviewer.lumiya.eventbus.EventBus;
import com.lumiyaviewer.lumiya.res.textures.TextureCache;
import com.lumiyaviewer.lumiya.slproto.auth.SLAuth;
import com.lumiyaviewer.lumiya.slproto.auth.SLAuthParams;
import com.lumiyaviewer.lumiya.slproto.auth.SLAuthReply;
import com.lumiyaviewer.lumiya.slproto.caps.SLCapEventQueue;
import com.lumiyaviewer.lumiya.slproto.caps.SLCaps;
import com.lumiyaviewer.lumiya.slproto.events.SLConnectionStateChangedEvent;
import com.lumiyaviewer.lumiya.slproto.events.SLDisconnectEvent;
import com.lumiyaviewer.lumiya.slproto.events.SLLoginResultEvent;
import com.lumiyaviewer.lumiya.slproto.events.SLReconnectingEvent;
import com.lumiyaviewer.lumiya.slproto.modules.SLModules;
import com.lumiyaviewer.lumiya.slproto.users.manager.ChatterList;
import com.lumiyaviewer.lumiya.slproto.users.manager.FriendManager;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import java.io.IOException;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.TypeIntrinsics;

/* JADX INFO: compiled from: SLGridConnection.kt */
/* JADX INFO: loaded from: classes20.dex */
@Metadata(d1 = {"\u0000\u0080\u0001\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010%\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0004\n\u0002\u0010\u000e\n\u0002\b&\u0018\u0000 Q2\u00020\u0001:\u0003QRSB\u0005¢\u0006\u0002\u0010\u0002J\u0006\u0010(\u001a\u00020)J\u000e\u0010*\u001a\u00020)2\u0006\u0010\f\u001a\u00020\rJ\u0006\u0010+\u001a\u00020)J\u0018\u0010,\u001a\u00020)2\u0006\u0010\f\u001a\u00020\r2\b\u0010-\u001a\u0004\u0018\u00010.J\u000e\u0010/\u001a\u00020)2\u0006\u0010\u000e\u001a\u00020\u000fJ\b\u00100\u001a\u00020\u0015H\u0002J\u000e\u00101\u001a\u00020)2\u0006\u0010\u000e\u001a\u00020\u000fJ\u0006\u00102\u001a\u00020)J\u0012\u00103\u001a\u00020)2\b\u00104\u001a\u0004\u0018\u00010.H\u0002J\u000e\u00105\u001a\u00020)2\u0006\u00106\u001a\u00020\u0015J\b\u00107\u001a\u0004\u0018\u00010\u0019J\u0006\u00108\u001a\u00020\u000bJ\u0006\u00109\u001a\u00020\u0004J\u0006\u0010:\u001a\u00020\u0015J\u0006\u0010;\u001a\u00020\u001dJ\u0006\u0010<\u001a\u00020!J\u0006\u0010=\u001a\u00020\u0015J\u0010\u0010>\u001a\u00020)2\b\u0010-\u001a\u0004\u0018\u00010.J\u0006\u0010?\u001a\u00020)J\u0006\u0010@\u001a\u00020)J\u0010\u0010A\u001a\u00020)2\b\u0010B\u001a\u0004\u0018\u00010\u0019J\u0018\u0010C\u001a\u00020)2\u0006\u0010D\u001a\u00020\u00152\b\u0010-\u001a\u0004\u0018\u00010.J\"\u0010E\u001a\u00020)2\u0006\u0010F\u001a\u00020\u00152\u0006\u0010D\u001a\u00020\u00152\b\u0010-\u001a\u0004\u0018\u00010.H\u0002J\u000e\u0010G\u001a\u00020)2\u0006\u0010H\u001a\u00020$J\u000e\u0010I\u001a\u00020)2\u0006\u0010J\u001a\u00020\u0015J\u0010\u0010K\u001a\u00020)2\u0006\u0010L\u001a\u00020\u0004H\u0002J\u001a\u0010M\u001a\u00020)2\u0006\u0010\u000e\u001a\u00020\u000f2\b\u0010H\u001a\u0004\u0018\u00010$H\u0002J\u001a\u0010N\u001a\u00020)2\u0006\u0010O\u001a\u00020\u00152\b\u0010-\u001a\u0004\u0018\u00010.H\u0002J\b\u0010P\u001a\u00020)H\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u000e¢\u0006\u0002\n\u0000R\"\u0010\u0007\u001a\u0004\u0018\u00010\u00062\b\u0010\u0005\u001a\u0004\u0018\u00010\u0006@BX\u0086\u000e¢\u0006\b\n\u0000\u001a\u0004\b\b\u0010\tR\u0010\u0010\n\u001a\u0004\u0018\u00010\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\f\u001a\u0004\u0018\u00010\rX\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u000e\u001a\u0004\u0018\u00010\u000f8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0010\u001a\u0004\u0018\u00010\u00118\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0012\u001a\u00020\u0013X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0014\u001a\u00020\u0015X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0016\u001a\u00020\u0015X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0017\u001a\u00020\u0015X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0018\u001a\u0004\u0018\u00010\u0019X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u001a\u001a\u0004\u0018\u00010\u001bX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u001c\u001a\u0004\u0018\u00010\u001dX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u001e\u001a\u00020\u001f8\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u000e\u0010 \u001a\u00020!X\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\"\u001a\u000e\u0012\u0004\u0012\u00020\u000f\u0012\u0004\u0012\u00020$0#X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010%\u001a\u0004\u0018\u00010&X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010'\u001a\u00020\u0015X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006T"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/SLGridConnection;", "Lcom/lumiyaviewer/lumiya/slproto/SLConnection;", "()V", "_connectionState", "Lcom/lumiyaviewer/lumiya/slproto/SLGridConnection$ConnectionState;", "<set-?>", "Ljava/util/UUID;", "activeAgentUUID", "getActiveAgentUUID", "()Ljava/util/UUID;", "agentCircuit", "Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;", "authParams", "Lcom/lumiyaviewer/lumiya/slproto/auth/SLAuthParams;", "authReply", "Lcom/lumiyaviewer/lumiya/slproto/auth/SLAuthReply;", "capEventQueue", "Lcom/lumiyaviewer/lumiya/slproto/caps/SLCapEventQueue;", "eventBus", "Lcom/lumiyaviewer/lumiya/eventbus/EventBus;", "firstConnect", "", "hadConnected", "isReconnecting", "lastReboundNetwork", "", "loginThread", "Ljava/lang/Thread;", "modules", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLModules;", "parcelInfo", "Lcom/lumiyaviewer/lumiya/slproto/SLParcelInfo;", "reconnectAttempts", "", "tempCircuits", "", "Lcom/lumiyaviewer/lumiya/slproto/SLTempCircuit;", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "userWantsConnected", "CancelConnect", "", "Connect", "Disconnect", "DoConnect", "str", "", "HandleTeleportFinish", "Reconnect", "addTempCircuit", "closeConnectionObjects", "dropForMfaChallenge", "message", "forceDisconnect", "fromLogoutRequest", "getActiveNetwork", "getAgentCircuit", "getConnectionState", "getIsReconnecting", "getModules", "getReconnectAttempt", "isFirstConnect", "notifyLoginError", "notifyLoginSuccess", "onNetworkLost", "onNetworkRebound", "network", "processDisconnect", "fromLogout", "reconnectOrDrop", "isLogin", "removeTempCircuit", "tempCircuit", "setBackgroundState", "inBackground", "setConnectionState", "state", "startCircuit", "startConnecting", "delay", "stopParcelMusicOnLogout", "Companion", "ConnectionState", "NotConnectedException", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class SLGridConnection extends SLConnection {
    private static final String DEFAULT_SYSTEM_ACCOUNT = "Second Life";
    private static boolean autoresponseEnabled;
    private UUID activeAgentUUID;
    private SLAgentCircuit agentCircuit;
    private SLAuthParams authParams;
    public SLAuthReply authReply;
    public SLCapEventQueue capEventQueue;
    private volatile boolean hadConnected;
    private volatile boolean isReconnecting;
    private volatile Object lastReboundNetwork;
    private volatile Thread loginThread;
    private SLModules modules;
    public final SLParcelInfo parcelInfo;
    private volatile int reconnectAttempts;
    private final Map<SLAuthReply, SLTempCircuit> tempCircuits;
    private UserManager userManager;
    private volatile boolean userWantsConnected;

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static String autoresponseText = "";
    private ConnectionState _connectionState = ConnectionState.Idle;
    private final EventBus eventBus = EventBus.INSTANCE.getInstance();
    private volatile boolean firstConnect = true;

    /* JADX INFO: compiled from: SLGridConnection.kt */
    @Metadata(k = 3, mv = {1, 9, 0}, xi = 48)
    public /* synthetic */ class WhenMappings {
        public static final /* synthetic */ int[] $EnumSwitchMapping$0;

        static {
            int[] iArr = new int[ConnectionState.values().length];
            try {
                iArr[ConnectionState.Connected.ordinal()] = 1;
            } catch (NoSuchFieldError e) {
            }
            try {
                iArr[ConnectionState.Connecting.ordinal()] = 2;
            } catch (NoSuchFieldError e2) {
            }
            try {
                iArr[ConnectionState.Idle.ordinal()] = 3;
            } catch (NoSuchFieldError e3) {
            }
            $EnumSwitchMapping$0 = iArr;
        }
    }

    @JvmStatic
    public static final String getAutoresponse() {
        return INSTANCE.getAutoresponse();
    }

    @JvmStatic
    public static final void setAutoresponseInfo(boolean z, String str) {
        INSTANCE.setAutoresponseInfo(z, str);
    }

    public SLGridConnection() {
        Map<SLAuthReply, SLTempCircuit> mapSynchronizedMap = Collections.synchronizedMap(new HashMap());
        Intrinsics.checkNotNullExpressionValue(mapSynchronizedMap, "synchronizedMap(...)");
        this.tempCircuits = mapSynchronizedMap;
        this.parcelInfo = new SLParcelInfo();
    }

    /* JADX INFO: compiled from: SLGridConnection.kt */
    @Metadata(d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0002\b\u0006\b\u0086\u0081\u0002\u0018\u0000 \u00062\b\u0012\u0004\u0012\u00020\u00000\u0001:\u0001\u0006B\u0007\b\u0002¢\u0006\u0002\u0010\u0002j\u0002\b\u0003j\u0002\b\u0004j\u0002\b\u0005¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/SLGridConnection$ConnectionState;", "", "(Ljava/lang/String;I)V", "Idle", "Connecting", "Connected", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public enum ConnectionState {
        Idle,
        Connecting,
        Connected;

        private static final /* synthetic */ ConnectionState[] $VALUES = values();
        private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

        /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
        public static final Companion INSTANCE = new Companion(null);

        public static EnumEntries<ConnectionState> getEntries() {
            return $ENTRIES;
        }

        @JvmStatic
        public static final ConnectionState[] valuesCustom() {
            return INSTANCE.valuesCustom();
        }

        /* JADX INFO: compiled from: SLGridConnection.kt */
        @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0011\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0013\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u0004H\u0007¢\u0006\u0002\u0010\u0006¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/SLGridConnection$ConnectionState$Companion;", "", "()V", "valuesCustom", "", "Lcom/lumiyaviewer/lumiya/slproto/SLGridConnection$ConnectionState;", "()[Lcom/lumiyaviewer/lumiya/slproto/SLGridConnection$ConnectionState;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
        public static final class Companion {
            public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
                this();
            }

            private Companion() {
            }

            @JvmStatic
            public final ConnectionState[] valuesCustom() {
                Collection $this$toTypedArray$iv = ConnectionState.getEntries();
                return (ConnectionState[]) $this$toTypedArray$iv.toArray(new ConnectionState[0]);
            }
        }
    }

    /* JADX INFO: compiled from: SLGridConnection.kt */
    @Metadata(d1 = {"\u0000\u0010\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\u0018\u0000 \u00042\u00060\u0001j\u0002`\u0002:\u0001\u0004B\u0005¢\u0006\u0002\u0010\u0003¨\u0006\u0005"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/SLGridConnection$NotConnectedException;", "Ljava/lang/Exception;", "Lkotlin/Exception;", "()V", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class NotConnectedException extends Exception {
        private static final long serialVersionUID = 2164121452714562470L;

        public NotConnectedException() {
            super("Grid not connected");
        }
    }

    public final UUID getActiveAgentUUID() {
        return this.activeAgentUUID;
    }

    public final void DoConnect(SLAuthParams authParams, String str) {
        ChatterList chatterList;
        FriendManager friendManager;
        Intrinsics.checkNotNullParameter(authParams, "authParams");
        try {
            SLAuthReply login = new SLAuth().Login(authParams.withLocation(str == null ? authParams.startLocation : str));
            if (authParams.mfaToken != null) {
                synchronized (this) {
                    if (this.authParams == authParams) {
                        this.authParams = authParams.withoutMfaToken();
                    }
                    Unit unit = Unit.INSTANCE;
                }
            }
            if (login.isMfaChallenge()) {
                setConnectionState(ConnectionState.Idle);
                dropForMfaChallenge(login.message);
                return;
            }
            if (!login.success) {
                setConnectionState(ConnectionState.Idle);
                reconnectOrDrop(true, false, login.message);
                return;
            }
            synchronized (this) {
                if (this._connectionState == ConnectionState.Idle) {
                    return;
                }
                this.authReply = login;
                this.activeAgentUUID = login.agentID;
                this.userManager = UserManager.INSTANCE.getUserManager(this.activeAgentUUID);
                UserManager userManager = this.userManager;
                if (userManager != null && (chatterList = userManager.getChatterList()) != null && (friendManager = chatterList.getFriendManager()) != null) {
                    ImmutableList<SLAuthReply.Friend> immutableList = login.friends;
                    Intrinsics.checkNotNull(immutableList);
                    friendManager.updateFriendList(immutableList);
                }
                this.parcelInfo.reset(this.userManager);
                startCircuit(login, null);
                Unit unit2 = Unit.INSTANCE;
            }
        } catch (SLAuth.CertificateVerificationException e) {
            setConnectionState(ConnectionState.Idle);
            reconnectOrDrop(true, false, e.getMessage());
        } catch (Exception e2) {
            setConnectionState(ConnectionState.Idle);
            reconnectOrDrop(true, false, "Failed to connect to login server.");
        }
    }

    private final void dropForMfaChallenge(String message) {
        synchronized (this) {
            this.userWantsConnected = false;
            this.isReconnecting = false;
            Unit unit = Unit.INSTANCE;
        }
        UUID it = this.activeAgentUUID;
        if (it != null) {
            GridConnectionManager.INSTANCE.removeConnection(it, this);
        }
        this.eventBus.publish(SLLoginResultEvent.INSTANCE.mfaChallenge(message, this.activeAgentUUID));
    }

    private final synchronized boolean Reconnect() {
        if (this.userWantsConnected && this.hadConnected && GlobalOptions.INSTANCE.getInstance().autoReconnect && this.reconnectAttempts < GlobalOptions.INSTANCE.getInstance().maxReconnectAttempts) {
            if (this._connectionState == ConnectionState.Idle && this.authParams != null) {
                this.reconnectAttempts++;
                this.isReconnecting = true;
                this.eventBus.publish(new SLReconnectingEvent(this.reconnectAttempts));
                startConnecting(true, "last");
            }
            return true;
        }
        this.isReconnecting = false;
        return false;
    }

    private final void reconnectOrDrop(boolean isLogin, boolean fromLogout, String str) {
        if (Reconnect()) {
            return;
        }
        UUID it = this.activeAgentUUID;
        if (it != null) {
            GridConnectionManager.INSTANCE.removeConnection(it, this);
        }
        if (isLogin) {
            this.eventBus.publish(new SLLoginResultEvent(false, str, this.activeAgentUUID));
        } else {
            this.eventBus.publish(new SLDisconnectEvent(fromLogout, str == null ? "Connection lost." : str));
        }
    }

    private final void setConnectionState(ConnectionState state) {
        if (this._connectionState != state) {
            this._connectionState = state;
            this.eventBus.publish(new SLConnectionStateChangedEvent(state));
        }
    }

    private final void startCircuit(SLAuthReply authReply, SLTempCircuit tempCircuit) {
        Debug.Log("login reply: ip = " + authReply.simAddress + ", port = " + authReply.simPort + ", ccode = " + authReply.circuitCode);
        if (authReply.inventoryRoot != null) {
            Debug.Log("inventory root: " + authReply.inventoryRoot);
        } else {
            Debug.Log("inventory root is null");
        }
        SLCaps caps = new SLCaps();
        SLAuthReply sLAuthReply = this.authReply;
        Intrinsics.checkNotNull(sLAuthReply);
        String str = sLAuthReply.loginURL;
        SLAuthReply sLAuthReply2 = this.authReply;
        Intrinsics.checkNotNull(sLAuthReply2);
        String str2 = sLAuthReply2.seedCapability;
        Intrinsics.checkNotNull(str2);
        caps.GetCapabilites(str, str2);
        try {
            this.agentCircuit = new SLAgentCircuit(this, new SLCircuitInfo(authReply), authReply, caps, tempCircuit);
            SLAgentCircuit sLAgentCircuit = this.agentCircuit;
            Intrinsics.checkNotNull(sLAgentCircuit);
            this.modules = sLAgentCircuit.getModules();
            try {
                this.capEventQueue = new SLCapEventQueue(caps.getCapabilityOrThrow(SLCaps.SLCapability.EventQueueGet), this.agentCircuit);
            } catch (SLCaps.NoSuchCapabilityException e) {
                e.printStackTrace();
            }
            this.parcelInfo.reset(this.userManager);
            TextureCache companion = TextureCache.INSTANCE.getInstance();
            SLModules sLModules = this.modules;
            Intrinsics.checkNotNull(sLModules);
            companion.setFetcher(sLModules.getTextureFetcher());
            SLAgentCircuit sLAgentCircuit2 = this.agentCircuit;
            Intrinsics.checkNotNull(sLAgentCircuit2);
            AddCircuit(sLAgentCircuit2);
            SLAgentCircuit sLAgentCircuit3 = this.agentCircuit;
            Intrinsics.checkNotNull(sLAgentCircuit3);
            sLAgentCircuit3.SendUseCode();
            this.firstConnect = false;
        } catch (IOException e2) {
            setConnectionState(ConnectionState.Idle);
            reconnectOrDrop(true, false, "Failed to connect to the simulator.");
        }
    }

    private final void startConnecting(final boolean delay, final String str) {
        this.loginThread = new Thread(new Runnable() { // from class: com.lumiyaviewer.lumiya.slproto.SLGridConnection$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                SLGridConnection.startConnecting$lambda$5(delay, SLGridConnection.this, str);
            }
        });
        setConnectionState(ConnectionState.Connecting);
        Thread thread = this.loginThread;
        Intrinsics.checkNotNull(thread);
        thread.start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void startConnecting$lambda$5(boolean $delay, SLGridConnection this$0, String $str) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        if ($delay) {
            try {
                Thread.sleep(3000L);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        SLAuthParams sLAuthParams = this$0.authParams;
        Intrinsics.checkNotNull(sLAuthParams);
        this$0.DoConnect(sLAuthParams, $str);
        this$0.loginThread = null;
    }

    public final synchronized void CancelConnect() {
        this.userWantsConnected = false;
        this.isReconnecting = false;
        this.hadConnected = false;
        closeConnectionObjects();
    }

    public final synchronized void Connect(SLAuthParams authParams) {
        Intrinsics.checkNotNullParameter(authParams, "authParams");
        if (this._connectionState == ConnectionState.Idle) {
            this.authParams = authParams;
            this.userWantsConnected = true;
            this.reconnectAttempts = 0;
            this.isReconnecting = false;
            this.hadConnected = false;
            this.firstConnect = true;
            startConnecting(false, authParams.startLocation);
        }
    }

    public final synchronized void Disconnect() {
        this.userWantsConnected = false;
        this.isReconnecting = false;
        this.hadConnected = false;
        stopParcelMusicOnLogout();
        if (this.agentCircuit != null) {
            SLAgentCircuit sLAgentCircuit = this.agentCircuit;
            Intrinsics.checkNotNull(sLAgentCircuit);
            sLAgentCircuit.SendLogoutRequest();
        } else {
            processDisconnect(true, "Logged out");
        }
    }

    private final void stopParcelMusicOnLogout() {
        Context context = LumiyaApp.INSTANCE.getContext();
        if (context == null) {
            return;
        }
        StreamingMediaService.INSTANCE.stopStreamingMediaService(context);
    }

    public final synchronized void HandleTeleportFinish(SLAuthReply authReply) {
        Intrinsics.checkNotNullParameter(authReply, "authReply");
        SLAgentCircuit sLAgentCircuit = this.agentCircuit;
        if (sLAgentCircuit != null) {
            sLAgentCircuit.CloseCircuit();
        }
        this.agentCircuit = null;
        SLCapEventQueue sLCapEventQueue = this.capEventQueue;
        if (sLCapEventQueue != null) {
            sLCapEventQueue.stopQueue();
        }
        this.capEventQueue = null;
        this.authReply = authReply;
        Map<SLAuthReply, SLTempCircuit> map = this.tempCircuits;
        startCircuit(authReply, (SLTempCircuit) TypeIntrinsics.asMutableMap(map).remove(this.authReply));
    }

    public final synchronized void addTempCircuit(SLAuthReply authReply) {
        Intrinsics.checkNotNullParameter(authReply, "authReply");
        if (!this.tempCircuits.containsKey(authReply)) {
            try {
                SLTempCircuit tempCircuit = new SLTempCircuit(this, new SLCircuitInfo(authReply), authReply);
                this.tempCircuits.put(authReply, tempCircuit);
                AddCircuit(tempCircuit);
                tempCircuit.SendUseCode();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public final synchronized void closeConnectionObjects() {
        Thread thread = this.loginThread;
        if (thread != null) {
            thread.interrupt();
        }
        this.loginThread = null;
        this.modules = null;
        SLAgentCircuit sLAgentCircuit = this.agentCircuit;
        if (sLAgentCircuit != null) {
            sLAgentCircuit.CloseCircuit();
        }
        this.agentCircuit = null;
        SLCapEventQueue sLCapEventQueue = this.capEventQueue;
        if (sLCapEventQueue != null) {
            sLCapEventQueue.stopQueue();
        }
        this.capEventQueue = null;
        TextureCache.INSTANCE.getInstance().setFetcher(null);
        for (SLTempCircuit circuit : this.tempCircuits.values()) {
            circuit.CloseCircuit();
        }
        this.tempCircuits.clear();
        setConnectionState(ConnectionState.Idle);
    }

    public final synchronized void forceDisconnect(boolean fromLogoutRequest) {
        if (fromLogoutRequest) {
            this.userWantsConnected = false;
            this.isReconnecting = false;
            this.hadConnected = false;
        }
        Debug.Log("GridConnection: forceDisconnect() called, fromLogoutRequest = " + fromLogoutRequest);
        switch (WhenMappings.$EnumSwitchMapping$0[this._connectionState.ordinal()]) {
            case 1:
                closeConnectionObjects();
                reconnectOrDrop(false, fromLogoutRequest, "Network connection lost.");
                break;
            case 2:
                closeConnectionObjects();
                reconnectOrDrop(true, fromLogoutRequest, "Network connection lost.");
                break;
        }
    }

    public final SLAgentCircuit getAgentCircuit() throws NotConnectedException {
        SLAgentCircuit sLAgentCircuit = this.agentCircuit;
        if (sLAgentCircuit != null) {
            return sLAgentCircuit;
        }
        throw new NotConnectedException();
    }

    public final synchronized ConnectionState getConnectionState() {
        return this._connectionState;
    }

    public final boolean getIsReconnecting() {
        return this.isReconnecting;
    }

    public final synchronized SLModules getModules() throws NotConnectedException {
        SLModules sLModules;
        sLModules = this.modules;
        if (sLModules == null) {
            throw new NotConnectedException();
        }
        return sLModules;
    }

    /* JADX INFO: renamed from: getReconnectAttempt, reason: from getter */
    public final int getReconnectAttempts() {
        return this.reconnectAttempts;
    }

    /* JADX INFO: renamed from: isFirstConnect, reason: from getter */
    public final boolean getFirstConnect() {
        return this.firstConnect;
    }

    public final synchronized void notifyLoginError(String str) {
        closeConnectionObjects();
        reconnectOrDrop(true, false, str);
    }

    public final synchronized void notifyLoginSuccess() {
        this.hadConnected = true;
        this.reconnectAttempts = 0;
        this.isReconnecting = false;
        setConnectionState(ConnectionState.Connected);
        UUID it = this.activeAgentUUID;
        if (it != null) {
            GridConnectionManager.INSTANCE.setConnection(it, this);
        }
        this.eventBus.publish(new SLLoginResultEvent(true, null, this.activeAgentUUID));
    }

    public final synchronized void processDisconnect(boolean fromLogout, String str) {
        if (this._connectionState != ConnectionState.Idle) {
            if (fromLogout || !this.userWantsConnected) {
                stopParcelMusicOnLogout();
            }
            closeConnectionObjects();
            reconnectOrDrop(false, fromLogout, str);
        }
    }

    /* JADX INFO: renamed from: getActiveNetwork, reason: from getter */
    public final Object getLastReboundNetwork() {
        return this.lastReboundNetwork;
    }

    public final synchronized void onNetworkRebound(Object network) {
        try {
            this.lastReboundNetwork = network;
            Debug.Log("SLGridConnection: onNetworkRebound called with network: " + network + ", connectionState = " + this._connectionState + ", userWantsConnected = " + this.userWantsConnected);
            switch (WhenMappings.$EnumSwitchMapping$0[this._connectionState.ordinal()]) {
                case 1:
                    try {
                        SLAgentCircuit sLAgentCircuit = this.agentCircuit;
                        if (sLAgentCircuit != null) {
                            sLAgentCircuit.onNetworkRebound();
                        }
                    } catch (Exception e) {
                        Debug.Warning(e);
                    }
                    break;
                case 2:
                default:
                    break;
                case 3:
                    if (this.userWantsConnected && this.authParams != null) {
                        Debug.Log("SLGridConnection: Network rebound while user wants connected, triggering auto-reconnect");
                        this.reconnectAttempts = 0;
                        Reconnect();
                    }
                    break;
            }
        } catch (Throwable th) {
            throw th;
        }
    }

    public final synchronized void onNetworkLost() {
        Debug.Log("SLGridConnection: onNetworkLost called, connectionState = " + this._connectionState);
    }

    public final synchronized void setBackgroundState(boolean inBackground) {
        SLAgentCircuit sLAgentCircuit = this.agentCircuit;
        if (sLAgentCircuit != null) {
            sLAgentCircuit.setBackgroundState(inBackground);
        }
        for (SLTempCircuit tempCircuit : this.tempCircuits.values()) {
            tempCircuit.setBackgroundState(inBackground);
        }
    }

    public final synchronized void removeTempCircuit(SLTempCircuit tempCircuit) {
        Intrinsics.checkNotNullParameter(tempCircuit, "tempCircuit");
        Iterator<Map.Entry<SLAuthReply, SLTempCircuit>> it = this.tempCircuits.entrySet().iterator();
        while (it.hasNext()) {
            if (it.next().getValue() == tempCircuit) {
                it.remove();
            }
        }
        tempCircuit.CloseCircuit();
    }

    /* JADX INFO: compiled from: SLGridConnection.kt */
    @Metadata(d1 = {"\u0000\"\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0002\b\u0003\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\n\u0010\b\u001a\u0004\u0018\u00010\u0004H\u0007J\u0018\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\u00062\u0006\u0010\f\u001a\u00020\u0004H\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0004X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\r"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/SLGridConnection$Companion;", "", "()V", "DEFAULT_SYSTEM_ACCOUNT", "", "autoresponseEnabled", "", "autoresponseText", "getAutoresponse", "setAutoresponseInfo", "", "enabled", "text", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final String getAutoresponse() {
            if (SLGridConnection.autoresponseEnabled) {
                return SLGridConnection.autoresponseText;
            }
            return null;
        }

        @JvmStatic
        public final void setAutoresponseInfo(boolean enabled, String text) {
            Intrinsics.checkNotNullParameter(text, "text");
            SLGridConnection.autoresponseEnabled = enabled;
            SLGridConnection.autoresponseText = text;
        }
    }
}
