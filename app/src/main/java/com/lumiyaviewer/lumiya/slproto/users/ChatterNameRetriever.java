package com.lumiyaviewer.lumiya.slproto.users;

import com.google.common.base.Objects;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.GlobalOptions;
import com.lumiyaviewer.lumiya.dao.UserName;
import com.lumiyaviewer.lumiya.react.Subscription;
import com.lumiyaviewer.lumiya.react.SubscriptionSingleDataPool;
import com.lumiyaviewer.lumiya.slproto.SLMessage;
import com.lumiyaviewer.lumiya.slproto.messages.GroupProfileReply;
import com.lumiyaviewer.lumiya.slproto.users.manager.CurrentLocationInfo;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.common.ChatterFragment;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.Executor;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ChatterNameRetriever.kt */
/* JADX INFO: loaded from: classes13.dex */
@Metadata(d1 = {"\u0000Z\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\b\u0016\u0018\u00002\u00020\u0001:\u0001'B+\u0012\b\u0010\u0002\u001a\u0004\u0018\u00010\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\b\u0010\u0006\u001a\u0004\u0018\u00010\u0007\u0012\b\b\u0002\u0010\b\u001a\u00020\t¢\u0006\u0002\u0010\nJ\u0006\u0010\u0019\u001a\u00020\u001aJ\b\u0010\u001b\u001a\u0004\u0018\u00010\u0011J\b\u0010\u001c\u001a\u0004\u0018\u00010\u0011J\u0010\u0010\u001d\u001a\u00020\u001a2\b\u0010\u001e\u001a\u0004\u0018\u00010\u001fJ\u000e\u0010 \u001a\u00020\u001a2\u0006\u0010!\u001a\u00020\"J\u000e\u0010#\u001a\u00020\u001a2\u0006\u0010$\u001a\u00020%J\u0006\u0010&\u001a\u00020\u001aR\u0013\u0010\u0002\u001a\u0004\u0018\u00010\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000b\u0010\fR\u0010\u0010\u0006\u001a\u0004\u0018\u00010\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u001c\u0010\r\u001a\u0010\u0012\f\u0012\n \u000f*\u0004\u0018\u00010\u00050\u00050\u000eX\u0082\u0004¢\u0006\u0002\n\u0000R$\u0010\u0012\u001a\u0004\u0018\u00010\u00112\b\u0010\u0010\u001a\u0004\u0018\u00010\u00118G@BX\u0086\u000e¢\u0006\b\n\u0000\u001a\u0004\b\u0013\u0010\u0014R$\u0010\u0015\u001a\u0004\u0018\u00010\u00112\b\u0010\u0010\u001a\u0004\u0018\u00010\u00118G@BX\u0086\u000e¢\u0006\b\n\u0000\u001a\u0004\b\u0016\u0010\u0014R\u0018\u0010\u0017\u001a\f\u0012\u0002\b\u0003\u0012\u0002\b\u0003\u0018\u00010\u0018X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006("}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/ChatterNameRetriever;", "", ChatterFragment.CHATTER_ID_KEY, "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "onChatterNameUpdated", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterNameRetriever$OnChatterNameUpdated;", "executor", "Ljava/util/concurrent/Executor;", "autoSubscribe", "", "(Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;Lcom/lumiyaviewer/lumiya/slproto/users/ChatterNameRetriever$OnChatterNameUpdated;Ljava/util/concurrent/Executor;Z)V", "getChatterID", "()Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "listener", "Ljava/lang/ref/WeakReference;", "kotlin.jvm.PlatformType", "<set-?>", "", "resolvedName", "getResolvedNameDirect", "()Ljava/lang/String;", "resolvedSecondaryName", "getResolvedSecondaryNameDirect", "subscription", "Lcom/lumiyaviewer/lumiya/react/Subscription;", "dispose", "", "getResolvedName", "getResolvedSecondaryName", "onCurrentLocation", "currentLocationInfo", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/CurrentLocationInfo;", "onGroupProfile", "groupProfileReply", "Lcom/lumiyaviewer/lumiya/slproto/messages/GroupProfileReply;", "onUserName", "userName", "Lcom/lumiyaviewer/lumiya/dao/UserName;", "subscribe", "OnChatterNameUpdated", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class ChatterNameRetriever {
    private final ChatterID chatterID;
    private final Executor executor;
    private final WeakReference<OnChatterNameUpdated> listener;
    private String resolvedName;
    private String resolvedSecondaryName;
    private Subscription<?, ?> subscription;

    /* JADX INFO: compiled from: ChatterNameRetriever.kt */
    @Metadata(d1 = {"\u0000\u0016\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\bæ\u0080\u0001\u0018\u00002\u00020\u0001J\u0010\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u0005H&¨\u0006\u0006"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/ChatterNameRetriever$OnChatterNameUpdated;", "", "onChatterNameUpdated", "", "chatterNameRetriever", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterNameRetriever;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public interface OnChatterNameUpdated {
        void onChatterNameUpdated(ChatterNameRetriever chatterNameRetriever);
    }

    public ChatterNameRetriever(ChatterID chatterID, OnChatterNameUpdated onChatterNameUpdated, Executor executor, boolean autoSubscribe) {
        Intrinsics.checkNotNullParameter(onChatterNameUpdated, "onChatterNameUpdated");
        this.chatterID = chatterID;
        this.executor = executor;
        this.listener = new WeakReference<>(onChatterNameUpdated);
        if (!autoSubscribe) {
            return;
        }
        subscribe();
    }

    public /* synthetic */ ChatterNameRetriever(ChatterID chatterID, OnChatterNameUpdated onChatterNameUpdated, Executor executor, boolean z, int i, DefaultConstructorMarker defaultConstructorMarker) {
        this(chatterID, onChatterNameUpdated, executor, (i & 8) != 0 ? true : z);
    }

    public final ChatterID getChatterID() {
        return this.chatterID;
    }

    public final String getResolvedNameDirect() {
        return this.resolvedName;
    }

    public final String getResolvedSecondaryNameDirect() {
        return this.resolvedSecondaryName;
    }

    public final void onCurrentLocation(CurrentLocationInfo currentLocationInfo) {
        ParcelData parcelData = currentLocationInfo != null ? currentLocationInfo.getParcelDataValue() : null;
        String name = parcelData != null ? parcelData.getName() : null;
        if (Objects.equal(this.resolvedName, name)) {
            return;
        }
        this.resolvedName = name;
        OnChatterNameUpdated onChatterNameUpdated = this.listener.get();
        if (onChatterNameUpdated != null) {
            onChatterNameUpdated.onChatterNameUpdated(this);
        }
    }

    public final void onGroupProfile(GroupProfileReply groupProfileReply) {
        Intrinsics.checkNotNullParameter(groupProfileReply, "groupProfileReply");
        SLMessage.Companion companion = SLMessage.INSTANCE;
        byte[] bArr = groupProfileReply.GroupData_Field.Name;
        Intrinsics.checkNotNull(bArr);
        this.resolvedName = companion.stringFromVariableOEM(bArr);
        SLMessage.Companion companion2 = SLMessage.INSTANCE;
        byte[] bArr2 = groupProfileReply.GroupData_Field.Name;
        Intrinsics.checkNotNull(bArr2);
        this.resolvedSecondaryName = companion2.stringFromVariableOEM(bArr2);
        OnChatterNameUpdated onChatterNameUpdated = this.listener.get();
        if (onChatterNameUpdated != null) {
            onChatterNameUpdated.onChatterNameUpdated(this);
        }
    }

    public final void onUserName(UserName userName) {
        Intrinsics.checkNotNullParameter(userName, "userName");
        Debug.Printf("Resolved name for %s", userName.getUuid());
        if (GlobalOptions.INSTANCE.getInstance().getLegacyUserNames()) {
            this.resolvedName = userName.getUserName();
            this.resolvedSecondaryName = userName.getDisplayName();
        } else {
            this.resolvedName = userName.getDisplayName();
            this.resolvedSecondaryName = userName.getUserName();
        }
        OnChatterNameUpdated onChatterNameUpdated = this.listener.get();
        if (onChatterNameUpdated != null) {
            onChatterNameUpdated.onChatterNameUpdated(this);
        }
    }

    public final void dispose() {
        Subscription<?, ?> subscription = this.subscription;
        if (subscription != null) {
            subscription.unsubscribe();
        }
        if (this.conferenceListener != null) {
            ConferenceSessions.removeListener(this.conferenceListener);
            this.conferenceListener = null;
        }
        List<Subscription<?, ?>> nameSubscriptions;
        synchronized (this.conferenceNameLock) {
            nameSubscriptions = new ArrayList<>(
                    this.conferenceNameSubscriptions.values());
            this.conferenceNameSubscriptions.clear();
            this.conferenceNameRequested.clear();
        }
        for (Subscription<?, ?> nameSubscription : nameSubscriptions) {
            if (nameSubscription != null) {
                nameSubscription.unsubscribe();
            }
        }
    }

    // BUILD 9.8-diag: conference display name comes from the
    // session registry (server session name, else roster names).
    private ConferenceSessions.Listener conferenceListener;

    // BUILD 9.9-diag freeze fix: participant-name subscriptions
    // are requested once per participant and retained until
    // dispose. In 9.8 every name build subscribed again and
    // discarded the Subscription; SubscriptionPool delivers a
    // cached name synchronously through UIThreadExecutor's
    // inline-on-main path, so onConferenceName re-entered
    // itself forever (the equality check sat after the name
    // build that recursed). Marking the request before
    // subscribing makes the synchronous callback terminate;
    // the in-progress guard bounds any other re-entrant call
    // to one coalesced re-run.
    private final Object conferenceNameLock = new Object();
    private final Set<UUID> conferenceNameRequested = new HashSet<>();
    private final Map<UUID, Subscription<?, ?>> conferenceNameSubscriptions =
            new HashMap<>();
    private boolean conferenceNameUpdating;
    private boolean conferenceNameUpdatePending;

    public final void onConferenceName() {
        if (!(this.chatterID instanceof ChatterID.ChatterIDConference)) {
            return;
        }
        synchronized (this.conferenceNameLock) {
            if (this.conferenceNameUpdating) {
                this.conferenceNameUpdatePending = true;
                return;
            }
            this.conferenceNameUpdating = true;
        }
        try {
            while (true) {
                synchronized (this.conferenceNameLock) {
                    this.conferenceNameUpdatePending = false;
                }
                UUID sessionID =
                        ((ChatterID.ChatterIDConference) this.chatterID).getUuid();
                List<UUID> roster = ConferenceSessions.roster(
                        this.chatterID.getAgentUUID(), sessionID);
                String name = ConferenceSessions.buildDisplayName(
                        ConferenceSessions.sessionName(
                                this.chatterID.getAgentUUID(), sessionID),
                        conferenceParticipantNames(roster));
                if (!Objects.equal(this.resolvedName, name)) {
                    this.resolvedName = name;
                    this.resolvedSecondaryName = name;
                    OnChatterNameUpdated onChatterNameUpdated = this.listener.get();
                    if (onChatterNameUpdated != null) {
                        onChatterNameUpdated.onChatterNameUpdated(this);
                    }
                }
                synchronized (this.conferenceNameLock) {
                    if (!this.conferenceNameUpdatePending) {
                        break;
                    }
                }
            }
        } finally {
            synchronized (this.conferenceNameLock) {
                this.conferenceNameUpdating = false;
                this.conferenceNameUpdatePending = false;
            }
        }
    }

    private final int conferenceNameSubscriptionCount() {
        synchronized (this.conferenceNameLock) {
            return this.conferenceNameRequested.size();
        }
    }

    /** Test seam: participant-name requests issued so far. */
    public final int conferenceNameRequestCountForTest() {
        return conferenceNameSubscriptionCount();
    }

    private final List<String> conferenceParticipantNames(List<UUID> roster) {
        List<String> names = new ArrayList<>();
        UserManager userManager = this.chatterID.getUserManager();
        for (UUID participant : roster) {
            if (participant.equals(this.chatterID.getAgentUUID())) {
                continue;
            }
            String name = null;
            if (userManager != null) {
                com.lumiyaviewer.lumiya.dao.UserName userName =
                        userManager.getDaoSession().getUserNameDao().load(participant);
                if (userName != null) {
                    name = userName.getDisplayName();
                    if (name == null || name.length() == 0) {
                        name = userName.getUserName();
                    }
                }
                // Ask for the name once so a later name update
                // can refine the title. The request is marked
                // before subscribing: a cached name is delivered
                // synchronously and re-enters onConferenceName,
                // which must find this participant already
                // requested instead of subscribing again.
                boolean firstRequest;
                synchronized (this.conferenceNameLock) {
                    firstRequest = this.conferenceNameRequested.add(participant);
                }
                if (firstRequest) {
                    Subscription<?, ?> nameSubscription =
                            userManager.getUserNames().subscribe(
                                    participant, this.executor,
                                    new Subscription.OnData() {
                                        @Override
                                        public final void onData(Object obj) {
                                            ChatterNameRetriever.this.onConferenceName();
                                        }
                                    });
                    synchronized (this.conferenceNameLock) {
                        if (this.conferenceNameRequested.contains(participant)) {
                            this.conferenceNameSubscriptions.put(
                                    participant, nameSubscription);
                        } else if (nameSubscription != null) {
                            // Disposed during synchronous delivery.
                            nameSubscription.unsubscribe();
                        }
                    }
                }
            }
            names.add(name != null && name.length() > 0
                    ? name : participant.toString().substring(0, 8));
        }
        return names;
    }

    public final String getResolvedName() {
        return this.resolvedName;
    }

    public final String getResolvedSecondaryName() {
        return this.resolvedSecondaryName;
    }

    public final void subscribe() {
        ChatterID chatterID = this.chatterID;
        UserManager userManager = chatterID != null ? chatterID.getUserManager() : null;
        if (userManager == null) {
            this.subscription = null;
            return;
        }
        ChatterID chatterID2 = this.chatterID;
        if ((chatterID2 != null ? chatterID2.getChatterType() : null) == ChatterID.ChatterType.Local) {
            this.subscription = userManager.getCurrentLocationInfo().subscribe(SubscriptionSingleDataPool.INSTANCE.getSingleDataKey(), this.executor, new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.slproto.users.ChatterNameRetriever$$ExternalSyntheticLambda0
                @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
                public final void onData(Object obj) {
                    ChatterNameRetriever.subscribe$lambda$0(ChatterNameRetriever.this, (CurrentLocationInfo) obj);
                }
            });
            return;
        }
        if (this.chatterID instanceof ChatterID.ChatterIDUser) {
            this.subscription = userManager.getUserNames().subscribe(((ChatterID.ChatterIDUser) this.chatterID).getUuid(), this.executor, new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.slproto.users.ChatterNameRetriever$$ExternalSyntheticLambda1
                @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
                public final void onData(Object obj) {
                    ChatterNameRetriever.subscribe$lambda$1(ChatterNameRetriever.this, (UserName) obj);
                }
            });
        } else if (this.chatterID instanceof ChatterID.ChatterIDConference) {
            final UUID sessionID = ((ChatterID.ChatterIDConference) this.chatterID).getUuid();
            final UUID agentUUID = this.chatterID.getAgentUUID();
            this.conferenceListener = new ConferenceSessions.Listener() {
                @Override
                public void onConferenceChanged(UUID agent, UUID session) {
                    if (agentUUID.equals(agent) && sessionID.equals(session)) {
                        Executor executor = ChatterNameRetriever.this.executor;
                        if (executor != null) {
                            executor.execute(new Runnable() {
                                @Override
                                public void run() {
                                    ChatterNameRetriever.this.onConferenceName();
                                }
                            });
                        } else {
                            ChatterNameRetriever.this.onConferenceName();
                        }
                    }
                }
            };
            ConferenceSessions.addListener(this.conferenceListener);
            this.subscription = null;
            onConferenceName();
        } else if (this.chatterID instanceof ChatterID.ChatterIDGroup) {
            this.subscription = userManager.getCachedGroupProfiles().getPool().subscribe(((ChatterID.ChatterIDGroup) this.chatterID).getUuid(), this.executor, new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.slproto.users.ChatterNameRetriever$$ExternalSyntheticLambda2
                @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
                public final void onData(Object obj) {
                    ChatterNameRetriever.subscribe$lambda$2(ChatterNameRetriever.this, (GroupProfileReply) obj);
                }
            });
        } else {
            this.subscription = null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void subscribe$lambda$0(ChatterNameRetriever this$0, CurrentLocationInfo currentLocationInfo) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(currentLocationInfo, "currentLocationInfo");
        this$0.onCurrentLocation(currentLocationInfo);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void subscribe$lambda$1(ChatterNameRetriever this$0, UserName userName) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(userName, "userName");
        this$0.onUserName(userName);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void subscribe$lambda$2(ChatterNameRetriever this$0, GroupProfileReply groupProfileReply) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(groupProfileReply, "groupProfileReply");
        this$0.onGroupProfile(groupProfileReply);
    }
}
