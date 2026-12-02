package com.lumiyaviewer.lumiya.slproto.users.manager;

import com.google.common.collect.ImmutableList;
import com.lumiyaviewer.lumiya.dao.DaoSession;
import com.lumiyaviewer.lumiya.react.RequestFinalProcessor;
import com.lumiyaviewer.lumiya.react.Subscribable;
import com.lumiyaviewer.lumiya.react.SubscriptionPool;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.modules.SLModules;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.NoWhenBranchMatchedException;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ChatterList.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000n\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010%\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010\u0007\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\u0002\n\u0002\b\u0007\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u0006\u0010\u001c\u001a\u00020\u0006J\u0018\u0010\u001d\u001a\u0014\u0012\u0004\u0012\u00020\t\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u000b0\n0\u001eJ\u0012\u0010\u001f\u001a\u000e\u0012\u0004\u0012\u00020\u0016\u0012\u0004\u0012\u00020\u00170\u001eJ\u0006\u0010 \u001a\u00020\u0012J\u0006\u0010!\u001a\u00020\u0014J\u0012\u0010\"\u001a\u000e\u0012\u0004\u0012\u00020\u0016\u0012\u0004\u0012\u00020\u001b0\u001eJ\u000e\u0010#\u001a\u00020$2\u0006\u0010%\u001a\u00020\tJ\u0006\u0010&\u001a\u00020$J\u000e\u0010'\u001a\u00020$2\u0006\u0010(\u001a\u00020\u0016J\u000e\u0010)\u001a\u00020$2\u0006\u0010%\u001a\u00020\tJ\u000e\u0010*\u001a\u00020$2\u0006\u0010(\u001a\u00020\u0016R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R \u0010\u0007\u001a\u0014\u0012\u0004\u0012\u00020\t\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u000b0\n0\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\f\u001a\u000e\u0012\u0004\u0012\u00020\t\u0012\u0004\u0012\u00020\u000e0\rX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\u0010X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0011\u001a\u00020\u0012X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0013\u001a\u00020\u0014X\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u0015\u001a\u000e\u0012\u0004\u0012\u00020\u0016\u0012\u0004\u0012\u00020\u00170\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0018\u001a\u00020\u0019X\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u001a\u001a\u000e\u0012\u0004\u0012\u00020\u0016\u0012\u0004\u0012\u00020\u001b0\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006+"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/ChatterList;", "", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "(Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;)V", "activeChattersManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/ActiveChattersManager;", "chatterListPool", "Lcom/lumiyaviewer/lumiya/react/SubscriptionPool;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/ChatterListType;", "Lcom/google/common/collect/ImmutableList;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/ChatterDisplayData;", "chatterLists", "", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/ChatterDisplayDataList;", "daoSession", "Lcom/lumiyaviewer/lumiya/dao/DaoSession;", "friendManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/FriendManager;", "groupManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/GroupManager;", "nearbyDistancePool", "Ljava/util/UUID;", "", "onNearbyListUpdated", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/OnListUpdated;", "typingUsersPool", "", "getActiveChattersManager", "getChatterList", "Lcom/lumiyaviewer/lumiya/react/Subscribable;", "getDistanceToUser", "getFriendManager", "getGroupManager", "getUserTypingStatus", "notifyListUpdated", "", "type", "updateDistanceToAllUsers", "updateDistanceToUser", "uuid", "updateList", "updateUserTypingStatus", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class ChatterList {
    private final ActiveChattersManager activeChattersManager;
    private final SubscriptionPool<ChatterListType, ImmutableList<ChatterDisplayData>> chatterListPool;
    private final Map<ChatterListType, ChatterDisplayDataList> chatterLists;
    private final DaoSession daoSession;
    private final FriendManager friendManager;
    private final GroupManager groupManager;
    private final SubscriptionPool<UUID, Float> nearbyDistancePool;
    private final OnListUpdated onNearbyListUpdated;
    private final SubscriptionPool<UUID, Boolean> typingUsersPool;
    private final UserManager userManager;

    /* JADX WARN: Multi-variable type inference failed */
    public ChatterList(UserManager userManager) {
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        this.userManager = userManager;
        this.daoSession = this.userManager.getDaoSession();
        int i = 1;
        this.chatterListPool = new SubscriptionPool<>(null, i, null);
        Map<ChatterListType, ChatterDisplayDataList> mapSynchronizedMap = Collections.synchronizedMap(new EnumMap(ChatterListType.class));
        Intrinsics.checkNotNullExpressionValue(mapSynchronizedMap, "synchronizedMap(...)");
        this.chatterLists = mapSynchronizedMap;
        this.nearbyDistancePool = new SubscriptionPool<>(null, i, null);
        this.typingUsersPool = new SubscriptionPool<>(null, i, null);
        this.onNearbyListUpdated = new OnListUpdated() { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.ChatterList$$ExternalSyntheticLambda0
            @Override // com.lumiyaviewer.lumiya.slproto.users.manager.OnListUpdated
            public final void onListUpdated() {
                ChatterList.onNearbyListUpdated$lambda$0(ChatterList.this);
            }
        };
        this.chatterListPool.setRequestOnce(true);
        this.friendManager = new FriendManager(this.userManager, this.daoSession, this);
        this.groupManager = new GroupManager(this.userManager, this.daoSession, this);
        this.activeChattersManager = new ActiveChattersManager(this.userManager, this.daoSession, this);
        new RequestFinalProcessor<UUID, Float>(this.nearbyDistancePool, this.userManager.getDatabaseExecutor()) { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.ChatterList.1
            /* JADX INFO: Access modifiers changed from: protected */
            @Override // com.lumiyaviewer.lumiya.react.RequestFinalProcessor
            public Float processRequest(UUID key) {
                SLModules modules;
                Intrinsics.checkNotNullParameter(key, "key");
                SLAgentCircuit circuit = ChatterList.this.userManager.getActiveAgentCircuit();
                if (circuit == null || (modules = circuit.getModules()) == null) {
                    return null;
                }
                return modules.getMinimap().getDistanceToUser(key);
            }
        };
        new RequestFinalProcessor<UUID, Boolean>(this.typingUsersPool, this.userManager.getDatabaseExecutor()) { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.ChatterList.2
            /* JADX INFO: Access modifiers changed from: protected */
            @Override // com.lumiyaviewer.lumiya.react.RequestFinalProcessor
            public Boolean processRequest(UUID key) {
                Intrinsics.checkNotNullParameter(key, "key");
                SLAgentCircuit circuit = ChatterList.this.userManager.getActiveAgentCircuit();
                return Boolean.valueOf(circuit != null ? circuit.isUserTyping(key) : false);
            }
        };
        new RequestFinalProcessor<ChatterListType, ImmutableList<ChatterDisplayData>>(this.chatterListPool, this.userManager.getDatabaseExecutor()) { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.ChatterList.3

            /* JADX INFO: renamed from: com.lumiyaviewer.lumiya.slproto.users.manager.ChatterList$3$WhenMappings */
            /* JADX INFO: compiled from: ChatterList.kt */
            @Metadata(k = 3, mv = {1, 9, 0}, xi = 48)
            public /* synthetic */ class WhenMappings {
                public static final /* synthetic */ int[] $EnumSwitchMapping$0;

                static {
                    int[] iArr = new int[ChatterListType.values().length];
                    try {
                        iArr[ChatterListType.Active.ordinal()] = 1;
                    } catch (NoSuchFieldError e) {
                    }
                    try {
                        iArr[ChatterListType.Friends.ordinal()] = 2;
                    } catch (NoSuchFieldError e2) {
                    }
                    try {
                        iArr[ChatterListType.FriendsOnline.ordinal()] = 3;
                    } catch (NoSuchFieldError e3) {
                    }
                    try {
                        iArr[ChatterListType.Groups.ordinal()] = 4;
                    } catch (NoSuchFieldError e4) {
                    }
                    try {
                        iArr[ChatterListType.Nearby.ordinal()] = 5;
                    } catch (NoSuchFieldError e5) {
                    }
                    $EnumSwitchMapping$0 = iArr;
                }
            }

            @Override // com.lumiyaviewer.lumiya.react.RequestFinalProcessor
            public void cancelRequest(ChatterListType key) {
                Intrinsics.checkNotNullParameter(key, "key");
                ChatterDisplayDataList list = (ChatterDisplayDataList) ChatterList.this.chatterLists.remove(key);
                if (list != null) {
                    list.dispose();
                }
            }

            /* JADX INFO: Access modifiers changed from: protected */
            @Override // com.lumiyaviewer.lumiya.react.RequestFinalProcessor
            public ImmutableList<ChatterDisplayData> processRequest(ChatterListType key) {
                ChatterDisplayDataList activeChattersList;
                Intrinsics.checkNotNullParameter(key, "key");
                ChatterDisplayDataList list = (ChatterDisplayDataList) ChatterList.this.chatterLists.get(key);
                if (list == null) {
                    switch (WhenMappings.$EnumSwitchMapping$0[key.ordinal()]) {
                        case 1:
                            activeChattersList = ChatterList.this.activeChattersManager.getActiveChattersList();
                            break;
                        case 2:
                            activeChattersList = ChatterList.this.friendManager.getFriendList();
                            break;
                        case 3:
                            activeChattersList = ChatterList.this.friendManager.getFriendsOnlineList();
                            break;
                        case 4:
                            activeChattersList = ChatterList.this.groupManager.getGroupList();
                            break;
                        case 5:
                            activeChattersList = new NearbyChattersDisplayDataList(ChatterList.this.userManager, ChatterList.this.onNearbyListUpdated);
                            break;
                        default:
                            throw new NoWhenBranchMatchedException();
                    }
                    list = activeChattersList;
                    list.requestRefresh(ChatterList.this.userManager.getDatabaseExecutor());
                    ChatterList.this.chatterLists.put(key, list);
                }
                return list.getChatterList();
            }
        };
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onNearbyListUpdated$lambda$0(ChatterList this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.notifyListUpdated(ChatterListType.Nearby);
    }

    public final ActiveChattersManager getActiveChattersManager() {
        return this.activeChattersManager;
    }

    public final Subscribable<ChatterListType, ImmutableList<ChatterDisplayData>> getChatterList() {
        return this.chatterListPool;
    }

    public final Subscribable<UUID, Float> getDistanceToUser() {
        return this.nearbyDistancePool;
    }

    public final FriendManager getFriendManager() {
        return this.friendManager;
    }

    public final GroupManager getGroupManager() {
        return this.groupManager;
    }

    public final Subscribable<UUID, Boolean> getUserTypingStatus() {
        return this.typingUsersPool;
    }

    public final void notifyListUpdated(ChatterListType type) {
        Intrinsics.checkNotNullParameter(type, "type");
        this.chatterListPool.requestUpdate(type);
    }

    public final void updateDistanceToAllUsers() {
        this.nearbyDistancePool.requestUpdateAll();
    }

    public final void updateDistanceToUser(UUID uuid) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        this.nearbyDistancePool.requestUpdate(uuid);
    }

    public final void updateList(ChatterListType type) {
        Intrinsics.checkNotNullParameter(type, "type");
        ChatterDisplayDataList list = this.chatterLists.get(type);
        if (list != null) {
            list.requestRefresh(this.userManager.getDatabaseExecutor());
        }
    }

    public final void updateUserTypingStatus(UUID uuid) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        this.typingUsersPool.requestUpdate(uuid);
    }
}
