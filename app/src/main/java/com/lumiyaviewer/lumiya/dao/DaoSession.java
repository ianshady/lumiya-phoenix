package com.lumiyaviewer.lumiya.dao;

import android.database.sqlite.SQLiteDatabase;
import de.greenrobot.dao.AbstractDao;
import de.greenrobot.dao.AbstractDaoSession;
import de.greenrobot.dao.identityscope.IdentityScopeType;
import de.greenrobot.dao.internal.DaoConfig;
import java.util.Map;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: DaoSession.kt */
/* JADX INFO: loaded from: classes18.dex */
@Metadata(d1 = {"\u0000¨\u0001\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010$\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u0002\n\u0000\u0018\u00002\u00020\u0001B9\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\"\u0010\u0006\u001a\u001e\u0012\u0014\u0012\u0012\u0012\u000e\b\u0001\u0012\n\u0012\u0002\b\u0003\u0012\u0002\b\u00030\t0\b\u0012\u0004\u0012\u00020\n0\u0007¢\u0006\u0002\u0010\u000bJ\u0006\u0010W\u001a\u00020XR\u0011\u0010\f\u001a\u00020\r¢\u0006\b\n\u0000\u001a\u0004\b\u000e\u0010\u000fR\u000e\u0010\u0010\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u0011\u0010\u0011\u001a\u00020\u0012¢\u0006\b\n\u0000\u001a\u0004\b\u0013\u0010\u0014R\u000e\u0010\u0015\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u0011\u0010\u0016\u001a\u00020\u0017¢\u0006\b\n\u0000\u001a\u0004\b\u0018\u0010\u0019R\u000e\u0010\u001a\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u0011\u0010\u001b\u001a\u00020\u001c¢\u0006\b\n\u0000\u001a\u0004\b\u001d\u0010\u001eR\u000e\u0010\u001f\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u0011\u0010 \u001a\u00020!¢\u0006\b\n\u0000\u001a\u0004\b\"\u0010#R\u000e\u0010$\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u0011\u0010%\u001a\u00020&¢\u0006\b\n\u0000\u001a\u0004\b'\u0010(R\u000e\u0010)\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u0011\u0010*\u001a\u00020+¢\u0006\b\n\u0000\u001a\u0004\b,\u0010-R\u000e\u0010.\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u0011\u0010/\u001a\u000200¢\u0006\b\n\u0000\u001a\u0004\b1\u00102R\u000e\u00103\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u0011\u00104\u001a\u000205¢\u0006\b\n\u0000\u001a\u0004\b6\u00107R\u000e\u00108\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u0011\u00109\u001a\u00020:¢\u0006\b\n\u0000\u001a\u0004\b;\u0010<R\u000e\u0010=\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u0011\u0010>\u001a\u00020?¢\u0006\b\n\u0000\u001a\u0004\b@\u0010AR\u000e\u0010B\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u0011\u0010C\u001a\u00020D¢\u0006\b\n\u0000\u001a\u0004\bE\u0010FR\u000e\u0010G\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u0011\u0010H\u001a\u00020I¢\u0006\b\n\u0000\u001a\u0004\bJ\u0010KR\u000e\u0010L\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u0011\u0010M\u001a\u00020N¢\u0006\b\n\u0000\u001a\u0004\bO\u0010PR\u000e\u0010Q\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u0011\u0010R\u001a\u00020S¢\u0006\b\n\u0000\u001a\u0004\bT\u0010UR\u000e\u0010V\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006Y"}, d2 = {"Lcom/lumiyaviewer/lumiya/dao/DaoSession;", "Lde/greenrobot/dao/AbstractDaoSession;", "sqLiteDatabase", "Landroid/database/sqlite/SQLiteDatabase;", "identityScopeType", "Lde/greenrobot/dao/identityscope/IdentityScopeType;", "map", "", "Ljava/lang/Class;", "Lde/greenrobot/dao/AbstractDao;", "Lde/greenrobot/dao/internal/DaoConfig;", "(Landroid/database/sqlite/SQLiteDatabase;Lde/greenrobot/dao/identityscope/IdentityScopeType;Ljava/util/Map;)V", "cachedAssetDao", "Lcom/lumiyaviewer/lumiya/dao/CachedAssetDao;", "getCachedAssetDao", "()Lcom/lumiyaviewer/lumiya/dao/CachedAssetDao;", "cachedAssetDaoConfig", "cachedResponseDao", "Lcom/lumiyaviewer/lumiya/dao/CachedResponseDao;", "getCachedResponseDao", "()Lcom/lumiyaviewer/lumiya/dao/CachedResponseDao;", "cachedResponseDaoConfig", "chatMessageDao", "Lcom/lumiyaviewer/lumiya/dao/ChatMessageDao;", "getChatMessageDao", "()Lcom/lumiyaviewer/lumiya/dao/ChatMessageDao;", "chatMessageDaoConfig", "chatterDao", "Lcom/lumiyaviewer/lumiya/dao/ChatterDao;", "getChatterDao", "()Lcom/lumiyaviewer/lumiya/dao/ChatterDao;", "chatterDaoConfig", "friendDao", "Lcom/lumiyaviewer/lumiya/dao/FriendDao;", "getFriendDao", "()Lcom/lumiyaviewer/lumiya/dao/FriendDao;", "friendDaoConfig", "groupMemberDao", "Lcom/lumiyaviewer/lumiya/dao/GroupMemberDao;", "getGroupMemberDao", "()Lcom/lumiyaviewer/lumiya/dao/GroupMemberDao;", "groupMemberDaoConfig", "groupMemberListDao", "Lcom/lumiyaviewer/lumiya/dao/GroupMemberListDao;", "getGroupMemberListDao", "()Lcom/lumiyaviewer/lumiya/dao/GroupMemberListDao;", "groupMemberListDaoConfig", "groupRoleMemberDao", "Lcom/lumiyaviewer/lumiya/dao/GroupRoleMemberDao;", "getGroupRoleMemberDao", "()Lcom/lumiyaviewer/lumiya/dao/GroupRoleMemberDao;", "groupRoleMemberDaoConfig", "groupRoleMemberListDao", "Lcom/lumiyaviewer/lumiya/dao/GroupRoleMemberListDao;", "getGroupRoleMemberListDao", "()Lcom/lumiyaviewer/lumiya/dao/GroupRoleMemberListDao;", "groupRoleMemberListDaoConfig", "moneyTransactionDao", "Lcom/lumiyaviewer/lumiya/dao/MoneyTransactionDao;", "getMoneyTransactionDao", "()Lcom/lumiyaviewer/lumiya/dao/MoneyTransactionDao;", "moneyTransactionDaoConfig", "muteListCachedDataDao", "Lcom/lumiyaviewer/lumiya/dao/MuteListCachedDataDao;", "getMuteListCachedDataDao", "()Lcom/lumiyaviewer/lumiya/dao/MuteListCachedDataDao;", "muteListCachedDataDaoConfig", "searchGridResultDao", "Lcom/lumiyaviewer/lumiya/dao/SearchGridResultDao;", "getSearchGridResultDao", "()Lcom/lumiyaviewer/lumiya/dao/SearchGridResultDao;", "searchGridResultDaoConfig", "userDao", "Lcom/lumiyaviewer/lumiya/dao/UserDao;", "getUserDao", "()Lcom/lumiyaviewer/lumiya/dao/UserDao;", "userDaoConfig", "userNameDao", "Lcom/lumiyaviewer/lumiya/dao/UserNameDao;", "getUserNameDao", "()Lcom/lumiyaviewer/lumiya/dao/UserNameDao;", "userNameDaoConfig", "userPicDao", "Lcom/lumiyaviewer/lumiya/dao/UserPicDao;", "getUserPicDao", "()Lcom/lumiyaviewer/lumiya/dao/UserPicDao;", "userPicDaoConfig", "clear", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class DaoSession extends AbstractDaoSession {
    private final CachedAssetDao cachedAssetDao;
    private final DaoConfig cachedAssetDaoConfig;
    private final CachedResponseDao cachedResponseDao;
    private final DaoConfig cachedResponseDaoConfig;
    private final ChatMessageDao chatMessageDao;
    private final DaoConfig chatMessageDaoConfig;
    private final ChatterDao chatterDao;
    private final DaoConfig chatterDaoConfig;
    private final FriendDao friendDao;
    private final DaoConfig friendDaoConfig;
    private final GroupMemberDao groupMemberDao;
    private final DaoConfig groupMemberDaoConfig;
    private final GroupMemberListDao groupMemberListDao;
    private final DaoConfig groupMemberListDaoConfig;
    private final GroupRoleMemberDao groupRoleMemberDao;
    private final DaoConfig groupRoleMemberDaoConfig;
    private final GroupRoleMemberListDao groupRoleMemberListDao;
    private final DaoConfig groupRoleMemberListDaoConfig;
    private final MoneyTransactionDao moneyTransactionDao;
    private final DaoConfig moneyTransactionDaoConfig;
    private final MuteListCachedDataDao muteListCachedDataDao;
    private final DaoConfig muteListCachedDataDaoConfig;
    private final SearchGridResultDao searchGridResultDao;
    private final DaoConfig searchGridResultDaoConfig;
    private final UserDao userDao;
    private final DaoConfig userDaoConfig;
    private final UserNameDao userNameDao;
    private final DaoConfig userNameDaoConfig;
    private final UserPicDao userPicDao;
    private final DaoConfig userPicDaoConfig;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public DaoSession(SQLiteDatabase sqLiteDatabase, IdentityScopeType identityScopeType, Map<Class<? extends AbstractDao<?, ?>>, DaoConfig> map) {
        super(sqLiteDatabase);
        Intrinsics.checkNotNullParameter(sqLiteDatabase, "sqLiteDatabase");
        Intrinsics.checkNotNullParameter(identityScopeType, "identityScopeType");
        Intrinsics.checkNotNullParameter(map, "map");
        DaoConfig daoConfig = map.get(CachedResponseDao.class);
        Intrinsics.checkNotNull(daoConfig);
        DaoConfig daoConfigM422clone = daoConfig.m422clone();
        Intrinsics.checkNotNullExpressionValue(daoConfigM422clone, "clone(...)");
        this.cachedResponseDaoConfig = daoConfigM422clone;
        this.cachedResponseDaoConfig.initIdentityScope(identityScopeType);
        DaoConfig daoConfig2 = map.get(CachedAssetDao.class);
        Intrinsics.checkNotNull(daoConfig2);
        DaoConfig daoConfigM422clone2 = daoConfig2.m422clone();
        Intrinsics.checkNotNullExpressionValue(daoConfigM422clone2, "clone(...)");
        this.cachedAssetDaoConfig = daoConfigM422clone2;
        this.cachedAssetDaoConfig.initIdentityScope(identityScopeType);
        DaoConfig daoConfig3 = map.get(MoneyTransactionDao.class);
        Intrinsics.checkNotNull(daoConfig3);
        DaoConfig daoConfigM422clone3 = daoConfig3.m422clone();
        Intrinsics.checkNotNullExpressionValue(daoConfigM422clone3, "clone(...)");
        this.moneyTransactionDaoConfig = daoConfigM422clone3;
        this.moneyTransactionDaoConfig.initIdentityScope(identityScopeType);
        DaoConfig daoConfig4 = map.get(MuteListCachedDataDao.class);
        Intrinsics.checkNotNull(daoConfig4);
        DaoConfig daoConfigM422clone4 = daoConfig4.m422clone();
        Intrinsics.checkNotNullExpressionValue(daoConfigM422clone4, "clone(...)");
        this.muteListCachedDataDaoConfig = daoConfigM422clone4;
        this.muteListCachedDataDaoConfig.initIdentityScope(identityScopeType);
        DaoConfig daoConfig5 = map.get(SearchGridResultDao.class);
        Intrinsics.checkNotNull(daoConfig5);
        DaoConfig daoConfigM422clone5 = daoConfig5.m422clone();
        Intrinsics.checkNotNullExpressionValue(daoConfigM422clone5, "clone(...)");
        this.searchGridResultDaoConfig = daoConfigM422clone5;
        this.searchGridResultDaoConfig.initIdentityScope(identityScopeType);
        DaoConfig daoConfig6 = map.get(GroupMemberDao.class);
        Intrinsics.checkNotNull(daoConfig6);
        DaoConfig daoConfigM422clone6 = daoConfig6.m422clone();
        Intrinsics.checkNotNullExpressionValue(daoConfigM422clone6, "clone(...)");
        this.groupMemberDaoConfig = daoConfigM422clone6;
        this.groupMemberDaoConfig.initIdentityScope(identityScopeType);
        DaoConfig daoConfig7 = map.get(GroupMemberListDao.class);
        Intrinsics.checkNotNull(daoConfig7);
        DaoConfig daoConfigM422clone7 = daoConfig7.m422clone();
        Intrinsics.checkNotNullExpressionValue(daoConfigM422clone7, "clone(...)");
        this.groupMemberListDaoConfig = daoConfigM422clone7;
        this.groupMemberListDaoConfig.initIdentityScope(identityScopeType);
        DaoConfig daoConfig8 = map.get(GroupRoleMemberDao.class);
        Intrinsics.checkNotNull(daoConfig8);
        DaoConfig daoConfigM422clone8 = daoConfig8.m422clone();
        Intrinsics.checkNotNullExpressionValue(daoConfigM422clone8, "clone(...)");
        this.groupRoleMemberDaoConfig = daoConfigM422clone8;
        this.groupRoleMemberDaoConfig.initIdentityScope(identityScopeType);
        DaoConfig daoConfig9 = map.get(GroupRoleMemberListDao.class);
        Intrinsics.checkNotNull(daoConfig9);
        DaoConfig daoConfigM422clone9 = daoConfig9.m422clone();
        Intrinsics.checkNotNullExpressionValue(daoConfigM422clone9, "clone(...)");
        this.groupRoleMemberListDaoConfig = daoConfigM422clone9;
        this.groupRoleMemberListDaoConfig.initIdentityScope(identityScopeType);
        DaoConfig daoConfig10 = map.get(UserDao.class);
        Intrinsics.checkNotNull(daoConfig10);
        DaoConfig daoConfigM422clone10 = daoConfig10.m422clone();
        Intrinsics.checkNotNullExpressionValue(daoConfigM422clone10, "clone(...)");
        this.userDaoConfig = daoConfigM422clone10;
        this.userDaoConfig.initIdentityScope(identityScopeType);
        DaoConfig daoConfig11 = map.get(FriendDao.class);
        Intrinsics.checkNotNull(daoConfig11);
        DaoConfig daoConfigM422clone11 = daoConfig11.m422clone();
        Intrinsics.checkNotNullExpressionValue(daoConfigM422clone11, "clone(...)");
        this.friendDaoConfig = daoConfigM422clone11;
        this.friendDaoConfig.initIdentityScope(identityScopeType);
        DaoConfig daoConfig12 = map.get(UserNameDao.class);
        Intrinsics.checkNotNull(daoConfig12);
        DaoConfig daoConfigM422clone12 = daoConfig12.m422clone();
        Intrinsics.checkNotNullExpressionValue(daoConfigM422clone12, "clone(...)");
        this.userNameDaoConfig = daoConfigM422clone12;
        this.userNameDaoConfig.initIdentityScope(identityScopeType);
        DaoConfig daoConfig13 = map.get(UserPicDao.class);
        Intrinsics.checkNotNull(daoConfig13);
        DaoConfig daoConfigM422clone13 = daoConfig13.m422clone();
        Intrinsics.checkNotNullExpressionValue(daoConfigM422clone13, "clone(...)");
        this.userPicDaoConfig = daoConfigM422clone13;
        this.userPicDaoConfig.initIdentityScope(identityScopeType);
        DaoConfig daoConfig14 = map.get(ChatMessageDao.class);
        Intrinsics.checkNotNull(daoConfig14);
        DaoConfig daoConfigM422clone14 = daoConfig14.m422clone();
        Intrinsics.checkNotNullExpressionValue(daoConfigM422clone14, "clone(...)");
        this.chatMessageDaoConfig = daoConfigM422clone14;
        this.chatMessageDaoConfig.initIdentityScope(identityScopeType);
        DaoConfig daoConfig15 = map.get(ChatterDao.class);
        Intrinsics.checkNotNull(daoConfig15);
        DaoConfig daoConfigM422clone15 = daoConfig15.m422clone();
        Intrinsics.checkNotNullExpressionValue(daoConfigM422clone15, "clone(...)");
        this.chatterDaoConfig = daoConfigM422clone15;
        this.chatterDaoConfig.initIdentityScope(identityScopeType);
        this.cachedResponseDao = new CachedResponseDao(this.cachedResponseDaoConfig, this);
        this.cachedAssetDao = new CachedAssetDao(this.cachedAssetDaoConfig, this);
        this.moneyTransactionDao = new MoneyTransactionDao(this.moneyTransactionDaoConfig, this);
        this.muteListCachedDataDao = new MuteListCachedDataDao(this.muteListCachedDataDaoConfig, this);
        this.searchGridResultDao = new SearchGridResultDao(this.searchGridResultDaoConfig, this);
        this.groupMemberDao = new GroupMemberDao(this.groupMemberDaoConfig, this);
        this.groupMemberListDao = new GroupMemberListDao(this.groupMemberListDaoConfig, this);
        this.groupRoleMemberDao = new GroupRoleMemberDao(this.groupRoleMemberDaoConfig, this);
        this.groupRoleMemberListDao = new GroupRoleMemberListDao(this.groupRoleMemberListDaoConfig, this);
        this.userDao = new UserDao(this.userDaoConfig, this);
        this.friendDao = new FriendDao(this.friendDaoConfig, this);
        this.userNameDao = new UserNameDao(this.userNameDaoConfig, this);
        this.userPicDao = new UserPicDao(this.userPicDaoConfig, this);
        this.chatMessageDao = new ChatMessageDao(this.chatMessageDaoConfig, this);
        this.chatterDao = new ChatterDao(this.chatterDaoConfig, this);
        registerDao(CachedResponse.class, this.cachedResponseDao);
        registerDao(CachedAsset.class, this.cachedAssetDao);
        registerDao(MoneyTransaction.class, this.moneyTransactionDao);
        registerDao(MuteListCachedData.class, this.muteListCachedDataDao);
        registerDao(SearchGridResult.class, this.searchGridResultDao);
        registerDao(GroupMember.class, this.groupMemberDao);
        registerDao(GroupMemberList.class, this.groupMemberListDao);
        registerDao(GroupRoleMember.class, this.groupRoleMemberDao);
        registerDao(GroupRoleMemberList.class, this.groupRoleMemberListDao);
        registerDao(User.class, this.userDao);
        registerDao(Friend.class, this.friendDao);
        registerDao(UserName.class, this.userNameDao);
        registerDao(UserPic.class, this.userPicDao);
        registerDao(ChatMessage.class, this.chatMessageDao);
        registerDao(Chatter.class, this.chatterDao);
    }

    public final CachedAssetDao getCachedAssetDao() {
        return this.cachedAssetDao;
    }

    public final CachedResponseDao getCachedResponseDao() {
        return this.cachedResponseDao;
    }

    public final ChatMessageDao getChatMessageDao() {
        return this.chatMessageDao;
    }

    public final ChatterDao getChatterDao() {
        return this.chatterDao;
    }

    public final FriendDao getFriendDao() {
        return this.friendDao;
    }

    public final GroupMemberDao getGroupMemberDao() {
        return this.groupMemberDao;
    }

    public final GroupMemberListDao getGroupMemberListDao() {
        return this.groupMemberListDao;
    }

    public final GroupRoleMemberDao getGroupRoleMemberDao() {
        return this.groupRoleMemberDao;
    }

    public final GroupRoleMemberListDao getGroupRoleMemberListDao() {
        return this.groupRoleMemberListDao;
    }

    public final MoneyTransactionDao getMoneyTransactionDao() {
        return this.moneyTransactionDao;
    }

    public final MuteListCachedDataDao getMuteListCachedDataDao() {
        return this.muteListCachedDataDao;
    }

    public final SearchGridResultDao getSearchGridResultDao() {
        return this.searchGridResultDao;
    }

    public final UserDao getUserDao() {
        return this.userDao;
    }

    public final UserNameDao getUserNameDao() {
        return this.userNameDao;
    }

    public final UserPicDao getUserPicDao() {
        return this.userPicDao;
    }

    public final void clear() {
        this.cachedResponseDaoConfig.getIdentityScope().clear();
        this.cachedAssetDaoConfig.getIdentityScope().clear();
        this.moneyTransactionDaoConfig.getIdentityScope().clear();
        this.muteListCachedDataDaoConfig.getIdentityScope().clear();
        this.searchGridResultDaoConfig.getIdentityScope().clear();
        this.groupMemberDaoConfig.getIdentityScope().clear();
        this.groupMemberListDaoConfig.getIdentityScope().clear();
        this.groupRoleMemberDaoConfig.getIdentityScope().clear();
        this.groupRoleMemberListDaoConfig.getIdentityScope().clear();
        this.userDaoConfig.getIdentityScope().clear();
        this.friendDaoConfig.getIdentityScope().clear();
        this.userNameDaoConfig.getIdentityScope().clear();
        this.userPicDaoConfig.getIdentityScope().clear();
        this.chatMessageDaoConfig.getIdentityScope().clear();
        this.chatterDaoConfig.getIdentityScope().clear();
    }
}
