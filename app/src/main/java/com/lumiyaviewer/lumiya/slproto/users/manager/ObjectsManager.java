package com.lumiyaviewer.lumiya.slproto.users.manager;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.react.RequestSource;
import com.lumiyaviewer.lumiya.react.SimpleRequestHandler;
import com.lumiyaviewer.lumiya.react.Subscribable;
import com.lumiyaviewer.lumiya.react.SubscriptionPool;
import com.lumiyaviewer.lumiya.react.SubscriptionSingleDataPool;
import com.lumiyaviewer.lumiya.react.SubscriptionSingleKey;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.SLGridConnection;
import com.lumiyaviewer.lumiya.slproto.SLParcelInfo;
import com.lumiyaviewer.lumiya.slproto.inventory.SLTaskInventory;
import com.lumiyaviewer.lumiya.slproto.modules.SLAvatarControl;
import com.lumiyaviewer.lumiya.slproto.modules.SLModules;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectDisplayInfo;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectFilterInfo;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectInfo;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectProfileData;
import com.lumiyaviewer.lumiya.slproto.types.AgentPosition;
import com.lumiyaviewer.lumiya.slproto.types.ImmutableVector;
import com.lumiyaviewer.lumiya.slproto.users.MultipleChatterNameRetriever;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ObjectsManager.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000\u0094\u0001\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u000f\b\u0016\u0018\u00002\u00020\u0001:\u0002<=B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u0010\u0010'\u001a\u00020(2\b\u0010)\u001a\u0004\u0018\u00010\u0019J\u0012\u0010*\u001a\u000e\u0012\u0004\u0012\u00020\n\u0012\u0004\u0012\u00020\u000f0+J\u0012\u0010,\u001a\u000e\u0012\u0004\u0012\u00020\u0011\u0012\u0004\u0012\u00020\u00120+J\u0012\u0010-\u001a\u000e\u0012\u0004\u0012\u00020\u0011\u0012\u0004\u0012\u00020\u001f0+J\u0012\u0010.\u001a\u000e\u0012\u0004\u0012\u00020\u0011\u0012\u0004\u0012\u00020\u001f0/J\u0012\u00100\u001a\u000e\u0012\u0004\u0012\u00020\n\u0012\u0004\u0012\u00020\u000b0\tJ\u0006\u00101\u001a\u00020(J\u000e\u00102\u001a\u00020(2\u0006\u00103\u001a\u00020\u0011J\u000e\u00104\u001a\u00020(2\u0006\u00103\u001a\u00020\u0011J\u000e\u00105\u001a\u00020(2\u0006\u00106\u001a\u00020\u001dJ\u0012\u00107\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u001d0\u001c0\u001bJ\u000e\u00108\u001a\u00020(2\u0006\u00109\u001a\u00020\u0006J\u0010\u0010:\u001a\u00020(2\b\u0010)\u001a\u0004\u0018\u00010\u0019J\u0018\u0010;\u001a\u0014\u0012\u0004\u0012\u00020\u001d\u0012\n\u0012\b\u0012\u0004\u0012\u00020\"0!0+R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0001X\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\b\u001a\u000e\u0012\u0004\u0012\u00020\n\u0012\u0004\u0012\u00020\u000b0\tX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\rX\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u000e\u001a\u000e\u0012\u0004\u0012\u00020\n\u0012\u0004\u0012\u00020\u000f0\tX\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u0010\u001a\u000e\u0012\u0004\u0012\u00020\u0011\u0012\u0004\u0012\u00020\u00120\tX\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u0013\u001a\b\u0012\u0004\u0012\u00020\u00110\u0014X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0015\u001a\u00020\u0016X\u0082\u0004¢\u0006\u0002\n\u0000R\u0016\u0010\u0017\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\u00190\u0018X\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u001a\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u001d0\u001c0\u001bX\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u001e\u001a\u000e\u0012\u0004\u0012\u00020\u0011\u0012\u0004\u0012\u00020\u001f0\tX\u0082\u0004¢\u0006\u0002\n\u0000R \u0010 \u001a\u0014\u0012\u0004\u0012\u00020\u001d\u0012\n\u0012\b\u0012\u0004\u0012\u00020\"0!0\tX\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010#\u001a\b\u0012\u0004\u0012\u00020\u001d0\u0014X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010$\u001a\u00020%X\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010&\u001a\b\u0012\u0004\u0012\u00020\n0\u0014X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006>"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/ObjectsManager;", "", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "(Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;)V", "filterInfo", "Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectFilterInfo;", "filterLock", "myAvatarStatePool", "Lcom/lumiyaviewer/lumiya/react/SubscriptionPool;", "Lcom/lumiyaviewer/lumiya/react/SubscriptionSingleKey;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/MyAvatarState;", "nameRetriever", "Lcom/lumiyaviewer/lumiya/slproto/users/MultipleChatterNameRetriever;", "objectDisplayListPool", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/ObjectsManager$ObjectDisplayList;", "objectProfilePool", "", "Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectProfileData;", "objectProfileRequestHandler", "Lcom/lumiyaviewer/lumiya/react/SimpleRequestHandler;", "onChatterNameUpdated", "Lcom/lumiyaviewer/lumiya/slproto/users/MultipleChatterNameRetriever$OnChatterNameUpdated;", "parcelInfo", "Ljava/util/concurrent/atomic/AtomicReference;", "Lcom/lumiyaviewer/lumiya/slproto/SLParcelInfo;", "runningAnimationsPool", "Lcom/lumiyaviewer/lumiya/react/SubscriptionSingleDataPool;", "Lcom/google/common/collect/ImmutableSet;", "Ljava/util/UUID;", "taskInventoryPool", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLTaskInventory;", "touchableObjectsPool", "Lcom/google/common/collect/ImmutableList;", "Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectInfo;", "touchableObjectsRequestHandler", "updateObjectListRunnable", "Ljava/lang/Runnable;", "updateRequestHandler", "clearParcelInfo", "", "sLParcelInfo", "getObjectDisplayList", "Lcom/lumiyaviewer/lumiya/react/Subscribable;", "getObjectProfile", "getObjectTaskInventory", "getTaskInventoryRequestSource", "Lcom/lumiyaviewer/lumiya/react/RequestSource;", "myAvatarState", "requestObjectListUpdate", "requestObjectProfileUpdate", "i", "requestTaskInventoryUpdate", "requestTouchableChildrenUpdate", "uuid", "runningAnimations", "setFilter", "sLObjectFilterInfo", "setParcelInfo", "touchableObjects", "ObjectDisplayList", "ObjectDoesNotExistException", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class ObjectsManager {
    private SLObjectFilterInfo filterInfo;
    private final Object filterLock;
    private final SubscriptionPool<SubscriptionSingleKey, MyAvatarState> myAvatarStatePool;
    private final MultipleChatterNameRetriever nameRetriever;
    private final SubscriptionPool<SubscriptionSingleKey, ObjectDisplayList> objectDisplayListPool;
    public final SubscriptionPool<Integer, SLObjectProfileData> objectProfilePool;
    private final SimpleRequestHandler<Integer> objectProfileRequestHandler;
    private final MultipleChatterNameRetriever.OnChatterNameUpdated onChatterNameUpdated;
    private final AtomicReference<SLParcelInfo> parcelInfo;
    private final SubscriptionSingleDataPool<ImmutableSet<UUID>> runningAnimationsPool;
    private final SubscriptionPool<Integer, SLTaskInventory> taskInventoryPool;
    public final SubscriptionPool<UUID, ImmutableList<SLObjectInfo>> touchableObjectsPool;
    private final SimpleRequestHandler<UUID> touchableObjectsRequestHandler;
    private final Runnable updateObjectListRunnable;
    private final SimpleRequestHandler<SubscriptionSingleKey> updateRequestHandler;
    public final UserManager userManager;

    public ObjectsManager(UserManager userManager) {
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        this.userManager = userManager;
        this.parcelInfo = new AtomicReference<>(null);
        this.filterLock = new Object();
        this.filterInfo = SLObjectFilterInfo.INSTANCE.create();
        this.onChatterNameUpdated = new MultipleChatterNameRetriever.OnChatterNameUpdated() { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.ObjectsManager$$ExternalSyntheticLambda0
            @Override // com.lumiyaviewer.lumiya.slproto.users.MultipleChatterNameRetriever.OnChatterNameUpdated
            public final void onChatterNameUpdated(MultipleChatterNameRetriever multipleChatterNameRetriever) {
                ObjectsManager.onChatterNameUpdated$lambda$0(ObjectsManager.this, multipleChatterNameRetriever);
            }
        };
        this.nameRetriever = new MultipleChatterNameRetriever(this.userManager.getUserID(), this.onChatterNameUpdated, null);
        this.objectDisplayListPool = new SubscriptionPool<>(null, 1, null);
        this.objectProfilePool = new SubscriptionPool<>(null, 1, null);
        this.taskInventoryPool = new SubscriptionPool<>(null, 1, null);
        this.myAvatarStatePool = new SubscriptionPool<>(null, 1, null);
        this.runningAnimationsPool = new SubscriptionSingleDataPool<>();
        this.touchableObjectsPool = new SubscriptionPool<>(null, 1, null);
        this.updateObjectListRunnable = new Runnable() { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.ObjectsManager$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                ObjectsManager.updateObjectListRunnable$lambda$2(ObjectsManager.this);
            }
        };
        this.updateRequestHandler = new SimpleRequestHandler<SubscriptionSingleKey>() { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.ObjectsManager$updateRequestHandler$1
            @Override // com.lumiyaviewer.lumiya.react.RequestHandler
            public void onRequest(SubscriptionSingleKey key) {
                Intrinsics.checkNotNullParameter(key, "key");
                SLAgentCircuit activeAgentCircuit = ObjectsManager.this.userManager.getActiveAgentCircuit();
                if (activeAgentCircuit != null) {
                    activeAgentCircuit.execute(ObjectsManager.this.updateObjectListRunnable);
                } else {
                    ObjectsManager.this.objectDisplayListPool.onResultError(SubscriptionSingleKey.Value, new SLGridConnection.NotConnectedException());
                }
            }

            @Override // com.lumiyaviewer.lumiya.react.SimpleRequestHandler, com.lumiyaviewer.lumiya.react.RequestHandler
            public void onRequestCancelled(SubscriptionSingleKey key) {
                Intrinsics.checkNotNullParameter(key, "key");
                ObjectsManager.this.nameRetriever.clearChatters();
            }
        };
        this.objectProfileRequestHandler = new ObjectsManager$objectProfileRequestHandler$1(this);
        this.touchableObjectsRequestHandler = new ObjectsManager$touchableObjectsRequestHandler$1(this);
        this.objectDisplayListPool.attachRequestHandler(this.updateRequestHandler);
        this.objectProfilePool.attachRequestHandler(this.objectProfileRequestHandler);
        this.touchableObjectsPool.attachRequestHandler(this.touchableObjectsRequestHandler);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onChatterNameUpdated$lambda$0(ObjectsManager this$0, MultipleChatterNameRetriever it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(it, "it");
        this$0.requestObjectListUpdate();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void updateObjectListRunnable$lambda$2(ObjectsManager this$0) {
        SLObjectFilterInfo sLObjectFilterInfo;
        ObjectDisplayList objectDisplayList;
        SLModules modules;
        SLAvatarControl avatarControl;
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        synchronized (this$0.filterLock) {
            sLObjectFilterInfo = this$0.filterInfo;
            Unit unit = Unit.INSTANCE;
        }
        SLAgentCircuit activeAgentCircuit = this$0.userManager.getActiveAgentCircuit();
        AgentPosition agentPosition = (activeAgentCircuit == null || (modules = activeAgentCircuit.getModules()) == null || (avatarControl = modules.getAvatarControl()) == null) ? null : avatarControl.getAgentPosition();
        ImmutableVector immutablePosition = agentPosition != null ? agentPosition.getImmutablePosition() : null;
        SLParcelInfo currentParcelInfo = this$0.parcelInfo.get();
        Debug.Printf("ObjectList: updating object list, parcelInfo %s, agentPosVector %s", currentParcelInfo, immutablePosition);
        SubscriptionPool<SubscriptionSingleKey, ObjectDisplayList> subscriptionPool = this$0.objectDisplayListPool;
        SubscriptionSingleKey subscriptionSingleKey = SubscriptionSingleKey.Value;
        if (currentParcelInfo == null || immutablePosition == null) {
            ImmutableList immutableListOf = ImmutableList.of();
            Intrinsics.checkNotNullExpressionValue(immutableListOf, "of(...)");
            objectDisplayList = new ObjectDisplayList(immutableListOf, false);
        } else {
            objectDisplayList = currentParcelInfo.getDisplayObjects(immutablePosition, sLObjectFilterInfo, this$0.nameRetriever);
        }
        subscriptionPool.onResultData(subscriptionSingleKey, objectDisplayList);
    }

    /* JADX INFO: compiled from: ObjectsManager.kt */
    @Metadata(d1 = {"\u0000\u001c\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0002\u0018\u00002\u00020\u0001B\u001b\u0012\f\u0010\u0002\u001a\b\u0012\u0004\u0012\u00020\u00040\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0006¢\u0006\u0002\u0010\u0007R\u0010\u0010\u0005\u001a\u00020\u00068\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0016\u0010\u0002\u001a\b\u0012\u0004\u0012\u00020\u00040\u00038\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\b"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/ObjectsManager$ObjectDisplayList;", "", "objects", "Lcom/google/common/collect/ImmutableList;", "Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectDisplayInfo;", "isLoading", "", "(Lcom/google/common/collect/ImmutableList;Z)V", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class ObjectDisplayList {
        public final boolean isLoading;
        public final ImmutableList<SLObjectDisplayInfo> objects;

        public ObjectDisplayList(ImmutableList<SLObjectDisplayInfo> objects, boolean isLoading) {
            Intrinsics.checkNotNullParameter(objects, "objects");
            this.objects = objects;
            this.isLoading = isLoading;
        }
    }

    /* JADX INFO: compiled from: ObjectsManager.kt */
    @Metadata(d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\u0018\u00002\u00060\u0001j\u0002`\u0002B\u000f\b\u0016\u0012\u0006\u0010\u0003\u001a\u00020\u0004¢\u0006\u0002\u0010\u0005B\u0011\b\u0016\u0012\b\u0010\u0006\u001a\u0004\u0018\u00010\u0007¢\u0006\u0002\u0010\bJ\u0006\u0010\t\u001a\u00020\u0004R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0006\u001a\u0004\u0018\u00010\u0007X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\n"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/ObjectsManager$ObjectDoesNotExistException;", "Ljava/lang/Exception;", "Lkotlin/Exception;", "localID", "", "(I)V", "uuid", "Ljava/util/UUID;", "(Ljava/util/UUID;)V", "getLocalID", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class ObjectDoesNotExistException extends Exception {
        private final int localID;
        private final UUID uuid;

        public ObjectDoesNotExistException(int localID) {
            this.localID = localID;
            this.uuid = null;
        }

        public ObjectDoesNotExistException(UUID uuid) {
            this.localID = 0;
            this.uuid = uuid;
        }

        public final int getLocalID() {
            return this.localID;
        }
    }

    public final void clearParcelInfo(SLParcelInfo sLParcelInfo) {
        BalanceManager$$ExternalSyntheticBackportWithForwarding0.m(this.parcelInfo, sLParcelInfo, null);
    }

    public final Subscribable<SubscriptionSingleKey, ObjectDisplayList> getObjectDisplayList() {
        return this.objectDisplayListPool;
    }

    public final Subscribable<Integer, SLObjectProfileData> getObjectProfile() {
        return this.objectProfilePool;
    }

    public final Subscribable<Integer, SLTaskInventory> getObjectTaskInventory() {
        return this.taskInventoryPool;
    }

    public final RequestSource<Integer, SLTaskInventory> getTaskInventoryRequestSource() {
        return this.taskInventoryPool;
    }

    public final SubscriptionPool<SubscriptionSingleKey, MyAvatarState> myAvatarState() {
        return this.myAvatarStatePool;
    }

    public final void requestObjectListUpdate() {
        this.objectDisplayListPool.requestUpdate(SubscriptionSingleKey.Value);
    }

    public final void requestObjectProfileUpdate(int i) {
        this.objectProfilePool.requestUpdate(Integer.valueOf(i));
    }

    public final void requestTaskInventoryUpdate(int i) {
        this.taskInventoryPool.requestUpdate(Integer.valueOf(i));
    }

    public final void requestTouchableChildrenUpdate(UUID uuid) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        this.touchableObjectsPool.requestUpdate(uuid);
    }

    public final SubscriptionSingleDataPool<ImmutableSet<UUID>> runningAnimations() {
        return this.runningAnimationsPool;
    }

    public final void setFilter(SLObjectFilterInfo sLObjectFilterInfo) {
        Intrinsics.checkNotNullParameter(sLObjectFilterInfo, "sLObjectFilterInfo");
        boolean z = false;
        synchronized (this.filterLock) {
            if (!Intrinsics.areEqual(this.filterInfo, sLObjectFilterInfo)) {
                this.filterInfo = sLObjectFilterInfo;
                z = true;
            }
            Unit unit = Unit.INSTANCE;
        }
        if (z) {
            requestObjectListUpdate();
        }
    }

    public final void setParcelInfo(SLParcelInfo sLParcelInfo) {
        this.parcelInfo.set(sLParcelInfo);
        requestObjectListUpdate();
    }

    public final Subscribable<UUID, ImmutableList<SLObjectInfo>> touchableObjects() {
        return this.touchableObjectsPool;
    }
}
