package com.lumiyaviewer.lumiya.slproto.users.manager;

import com.google.common.collect.ImmutableSet;
import com.lumiyaviewer.lumiya.dao.DaoSession;
import com.lumiyaviewer.lumiya.dao.GroupMember;
import com.lumiyaviewer.lumiya.dao.GroupMemberDao;
import com.lumiyaviewer.lumiya.dao.GroupMemberList;
import com.lumiyaviewer.lumiya.dao.GroupMemberListDao;
import com.lumiyaviewer.lumiya.dao.GroupRoleMember;
import com.lumiyaviewer.lumiya.dao.GroupRoleMemberDao;
import com.lumiyaviewer.lumiya.dao.GroupRoleMemberList;
import com.lumiyaviewer.lumiya.dao.GroupRoleMemberListDao;
import com.lumiyaviewer.lumiya.react.AsyncRequestHandler;
import com.lumiyaviewer.lumiya.react.DisposeHandler;
import com.lumiyaviewer.lumiya.react.RateLimitRequestHandler;
import com.lumiyaviewer.lumiya.react.RequestProcessor;
import com.lumiyaviewer.lumiya.react.RequestSource;
import com.lumiyaviewer.lumiya.react.SimpleRequestHandler;
import com.lumiyaviewer.lumiya.react.Subscribable;
import com.lumiyaviewer.lumiya.react.Subscription;
import com.lumiyaviewer.lumiya.react.SubscriptionPool;
import com.lumiyaviewer.lumiya.slproto.modules.groups.AvatarGroupList;
import de.greenrobot.dao.query.LazyList;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: GroupManager.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000\u009e\u0001\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010\"\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0010\u0002\n\u0002\b\t\b\u0016\u0018\u00002\u00020\u0001:\u0003<=>B\u001d\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007¢\u0006\u0002\u0010\bJ\b\u0010)\u001a\u0004\u0018\u00010\u000bJ\u0006\u0010*\u001a\u00020+J\u0012\u0010,\u001a\u000e\u0012\u0004\u0012\u00020\u0010\u0012\u0004\u0012\u00020\u00100-J\u0018\u0010.\u001a\u0014\u0012\u0004\u0012\u00020\u0016\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00100\u00170/J\u0012\u00100\u001a\u000e\u0012\u0004\u0012\u00020\u0010\u0012\u0004\u0012\u00020\u00100/J\u0018\u00101\u001a\u0014\u0012\u0004\u0012\u00020\u0019\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u001b0\u001a0/J\u0012\u00102\u001a\u000e\u0012\u0004\u0012\u00020\u0010\u0012\u0004\u0012\u00020\u00100-J\u0018\u00103\u001a\u0014\u0012\u0004\u0012\u00020#\u0012\n\u0012\b\u0012\u0004\u0012\u00020$0\u001a0/J\u0012\u00104\u001a\u000e\u0012\u0004\u0012\u00020\u0010\u0012\u0004\u0012\u00020\u00100/J\u0010\u00105\u001a\u0002062\u0006\u00107\u001a\u00020\u0010H\u0002J\u0010\u00108\u001a\u0002062\u0006\u00109\u001a\u00020\u000bH\u0002J\u000e\u0010:\u001a\u0002062\u0006\u00107\u001a\u00020\u0010J\u000e\u0010;\u001a\u0002062\u0006\u00107\u001a\u00020\u0010R\u0014\u0010\t\u001a\b\u0012\u0004\u0012\u00020\u000b0\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\rX\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u000e\u001a\u000e\u0012\u0004\u0012\u00020\u0010\u0012\u0004\u0012\u00020\u00100\u000fX\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u0011\u001a\u000e\u0012\u0004\u0012\u00020\u0010\u0012\u0004\u0012\u00020\u00100\u0012X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0013\u001a\u00020\u0014X\u0082\u0004¢\u0006\u0002\n\u0000R \u0010\u0015\u001a\u0014\u0012\u0004\u0012\u00020\u0016\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00100\u00170\u0012X\u0082\u0004¢\u0006\u0002\n\u0000R \u0010\u0018\u001a\u0014\u0012\u0004\u0012\u00020\u0019\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u001b0\u001a0\u0012X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u001c\u001a\u00020\u001dX\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u001e\u001a\u000e\u0012\u0004\u0012\u00020\u0010\u0012\u0004\u0012\u00020\u00100\u000fX\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u001f\u001a\u000e\u0012\u0004\u0012\u00020\u0010\u0012\u0004\u0012\u00020\u00100\u0012X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010 \u001a\u00020!X\u0082\u0004¢\u0006\u0002\n\u0000R \u0010\"\u001a\u0014\u0012\u0004\u0012\u00020#\u0012\n\u0012\b\u0012\u0004\u0012\u00020$0\u001a0\u0012X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010%\u001a\u00020&X\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010'\u001a\u000e\u0012\u0004\u0012\u00020\u0010\u0012\u0004\u0012\u00020\u000b0(X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006?"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/GroupManager;", "", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "daoSession", "Lcom/lumiyaviewer/lumiya/dao/DaoSession;", "chatterList", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/ChatterList;", "(Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;Lcom/lumiyaviewer/lumiya/dao/DaoSession;Lcom/lumiyaviewer/lumiya/slproto/users/manager/ChatterList;)V", "avatarGroupListRef", "Ljava/util/concurrent/atomic/AtomicReference;", "Lcom/lumiyaviewer/lumiya/slproto/modules/groups/AvatarGroupList;", "groupMemberDao", "Lcom/lumiyaviewer/lumiya/dao/GroupMemberDao;", "groupMemberDataSetHandler", "Lcom/lumiyaviewer/lumiya/react/RateLimitRequestHandler;", "Ljava/util/UUID;", "groupMemberDataSetPool", "Lcom/lumiyaviewer/lumiya/react/SubscriptionPool;", "groupMemberListDao", "Lcom/lumiyaviewer/lumiya/dao/GroupMemberListDao;", "groupMemberRolesSubscriptionPool", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/GroupManager$GroupMemberRolesQuery;", "", "groupMembersSubscriptionPool", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/GroupManager$GroupMembersQuery;", "Lde/greenrobot/dao/query/LazyList;", "Lcom/lumiyaviewer/lumiya/dao/GroupMember;", "groupRoleMemberDao", "Lcom/lumiyaviewer/lumiya/dao/GroupRoleMemberDao;", "groupRoleMemberDataSetHandler", "groupRoleMemberDataSetPool", "groupRoleMemberListDao", "Lcom/lumiyaviewer/lumiya/dao/GroupRoleMemberListDao;", "groupRoleMemberSubscriptionPool", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/GroupManager$GroupRoleMembersQuery;", "Lcom/lumiyaviewer/lumiya/dao/GroupRoleMember;", "onGroupListUpdated", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/OnListUpdated;", "subscription", "Lcom/lumiyaviewer/lumiya/react/Subscription;", "getAvatarGroupList", "getGroupList", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/ChatterDisplayDataList;", "getGroupMemberDataSetRequestSource", "Lcom/lumiyaviewer/lumiya/react/RequestSource;", "getGroupMemberRoleList", "Lcom/lumiyaviewer/lumiya/react/Subscribable;", "getGroupMembers", "getGroupMembersList", "getGroupRoleMemberDataSetRequestSource", "getGroupRoleMemberList", "getGroupRoleMembers", "markGroupRoleMembersRevalidate", "", "uuid", "onAvatarGroupListsReply", "avatarGroupList", "requestGroupRoleMembersRefresh", "requestRefreshMemberList", "GroupMemberRolesQuery", "GroupMembersQuery", "GroupRoleMembersQuery", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class GroupManager {
    private final AtomicReference<AvatarGroupList> avatarGroupListRef;
    private final ChatterList chatterList;
    private final GroupMemberDao groupMemberDao;
    private final RateLimitRequestHandler<UUID, UUID> groupMemberDataSetHandler;
    private final SubscriptionPool<UUID, UUID> groupMemberDataSetPool;
    private final GroupMemberListDao groupMemberListDao;
    private final SubscriptionPool<GroupMemberRolesQuery, Set<UUID>> groupMemberRolesSubscriptionPool;
    private final SubscriptionPool<GroupMembersQuery, LazyList<GroupMember>> groupMembersSubscriptionPool;
    private final GroupRoleMemberDao groupRoleMemberDao;
    private final RateLimitRequestHandler<UUID, UUID> groupRoleMemberDataSetHandler;
    private final SubscriptionPool<UUID, UUID> groupRoleMemberDataSetPool;
    private final GroupRoleMemberListDao groupRoleMemberListDao;
    private final SubscriptionPool<GroupRoleMembersQuery, LazyList<GroupRoleMember>> groupRoleMemberSubscriptionPool;
    private final OnListUpdated onGroupListUpdated;
    private final Subscription<UUID, AvatarGroupList> subscription;
    private final UserManager userManager;

    public GroupManager(UserManager userManager, DaoSession daoSession, ChatterList chatterList) {
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        Intrinsics.checkNotNullParameter(daoSession, "daoSession");
        Intrinsics.checkNotNullParameter(chatterList, "chatterList");
        this.userManager = userManager;
        this.chatterList = chatterList;
        this.groupMemberDao = daoSession.getGroupMemberDao();
        this.groupMemberListDao = daoSession.getGroupMemberListDao();
        this.groupRoleMemberDao = daoSession.getGroupRoleMemberDao();
        this.groupRoleMemberListDao = daoSession.getGroupRoleMemberListDao();
        this.avatarGroupListRef = new AtomicReference<>();
        this.groupMemberDataSetPool = new SubscriptionPool<>(null, 1, null);
        this.groupRoleMemberDataSetPool = new SubscriptionPool<>(null, 1, null);
        this.groupMembersSubscriptionPool = new SubscriptionPool<>(null, 1, null);
        this.groupRoleMemberSubscriptionPool = new SubscriptionPool<>(null, 1, null);
        this.groupMemberRolesSubscriptionPool = new SubscriptionPool<>(null, 1, null);
        this.onGroupListUpdated = new OnListUpdated() { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.GroupManager$$ExternalSyntheticLambda1
            @Override // com.lumiyaviewer.lumiya.slproto.users.manager.OnListUpdated
            public final void onListUpdated() {
                GroupManager.onGroupListUpdated$lambda$0(GroupManager.this);
            }
        };
        this.subscription = this.userManager.getAvatarGroupLists().getPool().subscribe(this.userManager.getUserID(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.GroupManager$$ExternalSyntheticLambda2
            @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
            public final void onData(Object obj) {
                GroupManager._init_$lambda$1(GroupManager.this, (AvatarGroupList) obj);
            }
        });
        this.groupMemberDataSetHandler = new RateLimitRequestHandler<>(new RequestProcessor<UUID, UUID, UUID>(this.groupMemberDataSetPool, this.userManager.getDatabaseExecutor()) { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.GroupManager.2
            /* JADX INFO: Access modifiers changed from: protected */
            @Override // com.lumiyaviewer.lumiya.react.RequestProcessor
            public UUID processRequest(UUID key) {
                Intrinsics.checkNotNullParameter(key, "key");
                GroupMemberList load = GroupManager.this.groupMemberListDao.load(key);
                if (load != null) {
                    return load.getRequestID();
                }
                return null;
            }

            /* JADX INFO: Access modifiers changed from: protected */
            @Override // com.lumiyaviewer.lumiya.react.RequestProcessor
            public UUID processResult(UUID key, UUID data) {
                Intrinsics.checkNotNullParameter(key, "key");
                Intrinsics.checkNotNullParameter(data, "data");
                GroupManager.this.groupMemberListDao.insertOrReplace(new GroupMemberList(key, data));
                return data;
            }
        });
        this.groupRoleMemberDataSetHandler = new RateLimitRequestHandler<>(new RequestProcessor<UUID, UUID, UUID>(this.groupRoleMemberDataSetPool, this.userManager.getDatabaseExecutor()) { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.GroupManager.3
            /* JADX INFO: Access modifiers changed from: protected */
            @Override // com.lumiyaviewer.lumiya.react.RequestProcessor
            public boolean isRequestComplete(UUID key, UUID result) {
                Intrinsics.checkNotNullParameter(key, "key");
                GroupRoleMemberList load = GroupManager.this.groupRoleMemberListDao.load(key);
                if (load != null) {
                    return !load.getMustRevalidate();
                }
                return false;
            }

            /* JADX INFO: Access modifiers changed from: protected */
            @Override // com.lumiyaviewer.lumiya.react.RequestProcessor
            public UUID processRequest(UUID key) {
                Intrinsics.checkNotNullParameter(key, "key");
                GroupRoleMemberList load = GroupManager.this.groupRoleMemberListDao.load(key);
                if (load != null) {
                    return load.getRequestID();
                }
                return null;
            }

            /* JADX INFO: Access modifiers changed from: protected */
            @Override // com.lumiyaviewer.lumiya.react.RequestProcessor
            public UUID processResult(UUID key, UUID data) {
                Intrinsics.checkNotNullParameter(key, "key");
                Intrinsics.checkNotNullParameter(data, "data");
                GroupManager.this.groupRoleMemberListDao.insertOrReplace(new GroupRoleMemberList(key, data, false));
                return data;
            }
        });
        this.groupRoleMemberSubscriptionPool.attachRequestHandler(new AsyncRequestHandler(this.userManager.getDatabaseExecutor(), new SimpleRequestHandler<GroupRoleMembersQuery>() { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.GroupManager.4
            @Override // com.lumiyaviewer.lumiya.react.RequestHandler
            public void onRequest(GroupRoleMembersQuery key) {
                Intrinsics.checkNotNullParameter(key, "key");
                SubscriptionPool subscriptionPool = GroupManager.this.groupRoleMemberSubscriptionPool;
                LazyList<GroupRoleMember> lazyListListLazyUncached = GroupManager.this.groupRoleMemberDao.queryBuilder().where(GroupRoleMemberDao.Properties.GroupID.eq(key.getGroupIDValue()), GroupRoleMemberDao.Properties.RoleID.eq(key.getRoleID()), GroupRoleMemberDao.Properties.RequestID.eq(key.getRequestID())).listLazyUncached();
                Intrinsics.checkNotNullExpressionValue(lazyListListLazyUncached, "listLazyUncached(...)");
                subscriptionPool.onResultData(key, lazyListListLazyUncached);
            }
        }));
        this.groupRoleMemberSubscriptionPool.setDisposeHandler(new DisposeHandler() { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.GroupManager$$ExternalSyntheticLambda3
            @Override // com.lumiyaviewer.lumiya.react.DisposeHandler
            public final void onDispose(Object obj) {
                GroupManager._init_$lambda$2((LazyList) obj);
            }
        }, this.userManager.getDatabaseExecutor());
        this.groupMembersSubscriptionPool.attachRequestHandler(new AsyncRequestHandler(this.userManager.getDatabaseExecutor(), new SimpleRequestHandler<GroupMembersQuery>() { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.GroupManager.6
            @Override // com.lumiyaviewer.lumiya.react.RequestHandler
            public void onRequest(GroupMembersQuery key) {
                Intrinsics.checkNotNullParameter(key, "key");
                SubscriptionPool subscriptionPool = GroupManager.this.groupMembersSubscriptionPool;
                LazyList<GroupMember> lazyListListLazyUncached = GroupManager.this.groupMemberDao.queryBuilder().where(GroupMemberDao.Properties.GroupID.eq(key.getGroupIDValue()), GroupMemberDao.Properties.RequestID.eq(key.getRequestID())).listLazyUncached();
                Intrinsics.checkNotNullExpressionValue(lazyListListLazyUncached, "listLazyUncached(...)");
                subscriptionPool.onResultData(key, lazyListListLazyUncached);
            }
        }));
        this.groupMembersSubscriptionPool.setDisposeHandler(new DisposeHandler() { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.GroupManager$$ExternalSyntheticLambda4
            @Override // com.lumiyaviewer.lumiya.react.DisposeHandler
            public final void onDispose(Object obj) {
                GroupManager._init_$lambda$3((LazyList) obj);
            }
        }, this.userManager.getDatabaseExecutor());
        this.groupMemberRolesSubscriptionPool.attachRequestHandler(new AsyncRequestHandler(this.userManager.getDatabaseExecutor(), new SimpleRequestHandler<GroupMemberRolesQuery>() { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.GroupManager.8
            @Override // com.lumiyaviewer.lumiya.react.RequestHandler
            public void onRequest(GroupMemberRolesQuery key) {
                Intrinsics.checkNotNullParameter(key, "key");
                LazyList<GroupRoleMember> lazyListListLazyUncached = GroupManager.this.groupRoleMemberDao.queryBuilder().where(GroupRoleMemberDao.Properties.GroupID.eq(key.getGroupIDValue()), GroupRoleMemberDao.Properties.UserID.eq(key.getMemberID()), GroupRoleMemberDao.Properties.RequestID.eq(key.getRequestID())).listLazyUncached();
                ImmutableSet.Builder builder = ImmutableSet.builder();
                for (GroupRoleMember groupRoleMember : lazyListListLazyUncached) {
                    UUID roleID = groupRoleMember.getRoleID();
                    Intrinsics.checkNotNull(roleID);
                    builder.add(roleID);
                }
                lazyListListLazyUncached.close();
                SubscriptionPool subscriptionPool = GroupManager.this.groupMemberRolesSubscriptionPool;
                ImmutableSet immutableSetBuild = builder.build();
                Intrinsics.checkNotNullExpressionValue(immutableSetBuild, "build(...)");
                subscriptionPool.onResultData(key, immutableSetBuild);
            }
        }));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onGroupListUpdated$lambda$0(GroupManager this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.chatterList.notifyListUpdated(ChatterListType.Groups);
    }

    /* JADX INFO: compiled from: GroupManager.kt */
    @Metadata(d1 = {"\u0000\u0014\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\b&\u0018\u0000 \u00072\u00020\u0001:\u0001\u0007B\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\u0003\u001a\u00020\u0004H&J\b\u0010\u0005\u001a\u00020\u0004H&J\b\u0010\u0006\u001a\u00020\u0004H&¨\u0006\b"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/GroupManager$GroupMemberRolesQuery;", "", "()V", "groupID", "Ljava/util/UUID;", "memberID", "requestID", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static abstract class GroupMemberRolesQuery {

        /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
        public static final Companion INSTANCE = new Companion(null);

        /* JADX INFO: renamed from: groupID */
        public abstract UUID getGroupIDValue();

        /* JADX INFO: renamed from: memberID */
        public abstract UUID getMemberID();

        /* JADX INFO: renamed from: requestID */
        public abstract UUID getRequestID();

        /* JADX INFO: compiled from: GroupManager.kt */
        @Metadata(d1 = {"\u0000\u001a\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u001e\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\u00062\u0006\u0010\b\u001a\u00020\u0006¨\u0006\t"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/GroupManager$GroupMemberRolesQuery$Companion;", "", "()V", "create", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/GroupManager$GroupMemberRolesQuery;", "uuid", "Ljava/util/UUID;", "uuid2", "uuid3", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
        public static final class Companion {
            public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
                this();
            }

            private Companion() {
            }

            public final GroupMemberRolesQuery create(UUID uuid, UUID uuid2, UUID uuid3) {
                Intrinsics.checkNotNullParameter(uuid, "uuid");
                Intrinsics.checkNotNullParameter(uuid2, "uuid2");
                Intrinsics.checkNotNullParameter(uuid3, "uuid3");
                return new AutoValue_GroupManager_GroupMemberRolesQuery(uuid, uuid2, uuid3);
            }
        }
    }

    /* JADX INFO: compiled from: GroupManager.kt */
    @Metadata(d1 = {"\u0000\u0014\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\b&\u0018\u0000 \u00062\u00020\u0001:\u0001\u0006B\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\u0003\u001a\u00020\u0004H&J\b\u0010\u0005\u001a\u00020\u0004H&¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/GroupManager$GroupMembersQuery;", "", "()V", "groupID", "Ljava/util/UUID;", "requestID", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static abstract class GroupMembersQuery {

        /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
        public static final Companion INSTANCE = new Companion(null);

        /* JADX INFO: renamed from: groupID */
        public abstract UUID getGroupIDValue();

        /* JADX INFO: renamed from: requestID */
        public abstract UUID getRequestID();

        /* JADX INFO: compiled from: GroupManager.kt */
        @Metadata(d1 = {"\u0000\u001a\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0016\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\u0006¨\u0006\b"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/GroupManager$GroupMembersQuery$Companion;", "", "()V", "create", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/GroupManager$GroupMembersQuery;", "uuid", "Ljava/util/UUID;", "uuid2", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
        public static final class Companion {
            public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
                this();
            }

            private Companion() {
            }

            public final GroupMembersQuery create(UUID uuid, UUID uuid2) {
                Intrinsics.checkNotNullParameter(uuid, "uuid");
                Intrinsics.checkNotNullParameter(uuid2, "uuid2");
                return new AutoValue_GroupManager_GroupMembersQuery(uuid, uuid2);
            }
        }
    }

    /* JADX INFO: compiled from: GroupManager.kt */
    @Metadata(d1 = {"\u0000\u0014\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\b&\u0018\u0000 \u00072\u00020\u0001:\u0001\u0007B\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\u0003\u001a\u00020\u0004H&J\b\u0010\u0005\u001a\u00020\u0004H&J\b\u0010\u0006\u001a\u00020\u0004H&¨\u0006\b"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/GroupManager$GroupRoleMembersQuery;", "", "()V", "groupID", "Ljava/util/UUID;", "requestID", "roleID", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static abstract class GroupRoleMembersQuery {

        /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
        public static final Companion INSTANCE = new Companion(null);

        /* JADX INFO: renamed from: groupID */
        public abstract UUID getGroupIDValue();

        /* JADX INFO: renamed from: requestID */
        public abstract UUID getRequestID();

        /* JADX INFO: renamed from: roleID */
        public abstract UUID getRoleID();

        /* JADX INFO: compiled from: GroupManager.kt */
        @Metadata(d1 = {"\u0000\u001a\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u001e\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\u00062\u0006\u0010\b\u001a\u00020\u0006¨\u0006\t"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/GroupManager$GroupRoleMembersQuery$Companion;", "", "()V", "create", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/GroupManager$GroupRoleMembersQuery;", "uuid", "Ljava/util/UUID;", "uuid2", "uuid3", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
        public static final class Companion {
            public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
                this();
            }

            private Companion() {
            }

            public final GroupRoleMembersQuery create(UUID uuid, UUID uuid2, UUID uuid3) {
                Intrinsics.checkNotNullParameter(uuid, "uuid");
                Intrinsics.checkNotNullParameter(uuid2, "uuid2");
                Intrinsics.checkNotNullParameter(uuid3, "uuid3");
                return new AutoValue_GroupManager_GroupRoleMembersQuery(uuid, uuid2, uuid3);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void _init_$lambda$1(GroupManager this$0, AvatarGroupList avatarGroupList) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(avatarGroupList, "avatarGroupList");
        this$0.onAvatarGroupListsReply(avatarGroupList);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void _init_$lambda$2(LazyList lazyList) {
        Intrinsics.checkNotNullParameter(lazyList, "lazyList");
        lazyList.close();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void _init_$lambda$3(LazyList lazyList) {
        Intrinsics.checkNotNullParameter(lazyList, "lazyList");
        lazyList.close();
    }

    private final void onAvatarGroupListsReply(AvatarGroupList avatarGroupList) {
        this.avatarGroupListRef.set(avatarGroupList);
        this.chatterList.notifyListUpdated(ChatterListType.Groups);
    }

    public final AvatarGroupList getAvatarGroupList() {
        return this.avatarGroupListRef.get();
    }

    public final ChatterDisplayDataList getGroupList() {
        return new GroupDisplayDataList(this.userManager, this.onGroupListUpdated);
    }

    public final RequestSource<UUID, UUID> getGroupMemberDataSetRequestSource() {
        return this.groupMemberDataSetHandler;
    }

    public final Subscribable<GroupMemberRolesQuery, Set<UUID>> getGroupMemberRoleList() {
        return this.groupMemberRolesSubscriptionPool;
    }

    public final Subscribable<UUID, UUID> getGroupMembers() {
        return this.groupMemberDataSetPool;
    }

    public final Subscribable<GroupMembersQuery, LazyList<GroupMember>> getGroupMembersList() {
        return this.groupMembersSubscriptionPool;
    }

    public final RequestSource<UUID, UUID> getGroupRoleMemberDataSetRequestSource() {
        return this.groupRoleMemberDataSetHandler;
    }

    public final Subscribable<GroupRoleMembersQuery, LazyList<GroupRoleMember>> getGroupRoleMemberList() {
        return this.groupRoleMemberSubscriptionPool;
    }

    public final Subscribable<UUID, UUID> getGroupRoleMembers() {
        return this.groupRoleMemberDataSetPool;
    }

    private final void markGroupRoleMembersRevalidate(UUID uuid) {
        GroupRoleMemberList load = this.groupRoleMemberListDao.load(uuid);
        if (load != null) {
            load.setMustRevalidate(true);
            this.groupRoleMemberListDao.update(load);
        }
        this.groupRoleMemberDataSetPool.requestUpdate(uuid);
    }

    public final void requestGroupRoleMembersRefresh(final UUID uuid) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        this.userManager.getDatabaseExecutor().execute(new Runnable() { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.GroupManager$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                GroupManager.requestGroupRoleMembersRefresh$lambda$4(GroupManager.this, uuid);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void requestGroupRoleMembersRefresh$lambda$4(GroupManager this$0, UUID uuid) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(uuid, "$uuid");
        this$0.markGroupRoleMembersRevalidate(uuid);
    }

    public final void requestRefreshMemberList(UUID uuid) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        this.groupMemberDataSetPool.requestUpdate(uuid);
    }
}
