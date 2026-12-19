package com.lumiyaviewer.lumiya.slproto.users.manager;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.UnmodifiableIterator;
import com.google.common.eventbus.EventBus;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.dao.ChatMessage;
import com.lumiyaviewer.lumiya.dao.ChatMessageDao;
import com.lumiyaviewer.lumiya.dao.Chatter;
import com.lumiyaviewer.lumiya.dao.ChatterDao;
import com.lumiyaviewer.lumiya.dao.DaoSession;
import com.lumiyaviewer.lumiya.dao.UserName;
import com.lumiyaviewer.lumiya.react.RequestFinalProcessor;
import com.lumiyaviewer.lumiya.react.SubscriptionPool;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.chat.SLChatSessionMarkEvent;
import com.lumiyaviewer.lumiya.slproto.chat.generic.OnChatEventListener;
import com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.chatsrc.ChatMessageSource;
import com.lumiyaviewer.lumiya.slproto.users.chatsrc.ChatMessageSourceUnknown;
import com.lumiyaviewer.lumiya.slproto.users.chatsrc.ChatMessageSourceUser;
import com.lumiyaviewer.lumiya.ui.common.ChatterFragment;
import com.lumiyaviewer.lumiya.utils.wlist.ChunkedListLoader;
import de.greenrobot.dao.query.LazyList;
import de.greenrobot.dao.query.Query;
import de.greenrobot.dao.query.WhereCondition;
import java.lang.ref.WeakReference;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.concurrent.Executor;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ActiveChattersManager.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000Ò\u0001\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010#\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010%\n\u0002\u0010!\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\b\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\t\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\n\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0010\"\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u000b\b\u0016\u0018\u0000 `2\u00020\u0001:\u0002_`B\u001f\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007¢\u0006\u0002\u0010\bJ\u001e\u0010*\u001a\u00020+2\u0006\u0010,\u001a\u00020\u00132\u0006\u0010-\u001a\u00020.2\u0006\u0010/\u001a\u000200J\u000e\u00101\u001a\u00020+2\u0006\u0010,\u001a\u00020\u0013J\u0018\u00102\u001a\u00020+2\u0006\u00103\u001a\u00020\"2\b\u00104\u001a\u0004\u0018\u00010#J\u000e\u00105\u001a\u00020+2\u0006\u0010,\u001a\u00020\u0013J\u0010\u00106\u001a\u00020+2\u0006\u0010,\u001a\u00020\u0013H\u0002J\u0010\u00107\u001a\u00020+2\u0006\u0010,\u001a\u00020\u0013H\u0002J\u0006\u00108\u001a\u000209J\u0006\u0010:\u001a\u00020\nJ\u0010\u0010;\u001a\u0004\u0018\u00010<2\u0006\u0010=\u001a\u00020>J\u0010\u0010?\u001a\u0004\u0018\u00010\u00162\u0006\u0010,\u001a\u00020\u0013J\u0018\u0010?\u001a\u0004\u0018\u00010\u00162\u0006\u0010,\u001a\u00020\u00132\u0006\u0010/\u001a\u000200J\u0018\u0010@\u001a\n\u0012\u0004\u0012\u00020\u001d\u0018\u00010\u001b2\u0006\u0010,\u001a\u00020\u0013H\u0002J\u0016\u0010A\u001a\u00020\u001d2\u0006\u0010,\u001a\u00020\u00132\u0006\u0010B\u001a\u00020CJ\u0016\u0010D\u001a\n\u0012\u0004\u0012\u00020<\u0018\u00010E2\u0006\u0010,\u001a\u00020\u0013J\u0012\u0010F\u001a\u000e\u0012\u0004\u0012\u00020\u0013\u0012\u0004\u0012\u00020)0(J \u0010G\u001a\u00020+2\u0006\u0010H\u001a\u00020\u00132\u0006\u0010-\u001a\u00020.2\u0006\u0010/\u001a\u000200H\u0002J\u0018\u0010I\u001a\u00020+2\u0006\u0010,\u001a\u00020\u00132\u0006\u0010=\u001a\u00020>H\u0002J\u0016\u0010J\u001a\u00020+2\u0006\u0010,\u001a\u00020\u00132\u0006\u0010/\u001a\u000200J\u0018\u0010K\u001a\u00020+2\u0006\u0010,\u001a\u00020\u00132\u0006\u0010/\u001a\u000200H\u0002J\u000e\u0010L\u001a\u00020+2\u0006\u0010-\u001a\u00020.J\u0010\u0010M\u001a\u00020+2\u0006\u0010-\u001a\u00020.H\u0002J\u000e\u0010N\u001a\u00020+2\u0006\u0010O\u001a\u00020PJ\u0010\u0010Q\u001a\u00020+2\u0006\u0010O\u001a\u00020PH\u0002J\u001e\u0010R\u001a\u00020+2\f\u0010S\u001a\b\u0012\u0004\u0012\u00020>0T2\u0006\u0010U\u001a\u00020VH\u0016J\u0010\u0010W\u001a\u00020+2\u0006\u0010X\u001a\u00020<H\u0002J\u0016\u0010Y\u001a\u00020+2\u0006\u0010,\u001a\u00020\u00132\u0006\u0010Z\u001a\u00020\u001dJ\u000e\u0010[\u001a\u00020+2\u0006\u0010,\u001a\u00020\u0013J\u000e\u0010\\\u001a\u00020+2\u0006\u00103\u001a\u00020\"J\u000e\u0010]\u001a\u00020+2\u0006\u0010,\u001a\u00020\u0013J\u0010\u0010^\u001a\u00020+2\u0006\u0010,\u001a\u00020\u0013H\u0002R\u000e\u0010\t\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\fX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u000eX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\u0010X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082.¢\u0006\u0002\n\u0000R\u0014\u0010\u0011\u001a\b\u0012\u0004\u0012\u00020\u00130\u0012X\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u0014\u001a\b\u0012\u0004\u0012\u00020\u00160\u0015X\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0017\u001a\b\u0012\u0004\u0012\u00020\u00160\u0015X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0018\u001a\u00020\u0013X\u0082\u000e¢\u0006\u0002\n\u0000R&\u0010\u0019\u001a\u001a\u0012\u0004\u0012\u00020\u0013\u0012\u0010\u0012\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u001d0\u001c0\u001b0\u001aX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u001e\u001a\u00020\fX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u001f\u001a\u00020 X\u0082\u000e¢\u0006\u0002\n\u0000R\u001c\u0010!\u001a\u0010\u0012\u0004\u0012\u00020\"\u0012\u0006\u0012\u0004\u0018\u00010#0\u001aX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010$\u001a\u00020\fX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010%\u001a\u00020&X\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010'\u001a\u000e\u0012\u0004\u0012\u00020\u0013\u0012\u0004\u0012\u00020)0(X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006a"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/ActiveChattersManager;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/MessageSourceNameResolver$OnMessageSourcesResolvedListener;", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "daoSession", "Lcom/lumiyaviewer/lumiya/dao/DaoSession;", "chatterList", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/ChatterList;", "(Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;Lcom/lumiyaviewer/lumiya/dao/DaoSession;Lcom/lumiyaviewer/lumiya/slproto/users/manager/ChatterList;)V", "chatEventBus", "Lcom/google/common/eventbus/EventBus;", "chatEventLock", "", "chatMessageDao", "Lcom/lumiyaviewer/lumiya/dao/ChatMessageDao;", "chatterDao", "Lcom/lumiyaviewer/lumiya/dao/ChatterDao;", "displayedChatters", "", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "findChatterQuery", "Lde/greenrobot/dao/query/Query;", "Lcom/lumiyaviewer/lumiya/dao/Chatter;", "findChatterQueryNullUUID", "localChatterID", "messageLoaders", "", "", "Ljava/lang/ref/WeakReference;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/ChatMessageLoader;", "messageLoadersLock", "messageSourceNameResolver", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/MessageSourceNameResolver;", "objectMessageListeners", "Lcom/lumiyaviewer/lumiya/slproto/chat/generic/OnChatEventListener;", "Ljava/util/concurrent/Executor;", "objectMessageListenersLock", "onListUpdated", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/OnListUpdated;", "unreadCountsPool", "Lcom/lumiyaviewer/lumiya/react/SubscriptionPool;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UnreadMessageInfo;", "HandleChatEvent", "", ChatterFragment.CHATTER_ID_KEY, "sLChatEvent", "Lcom/lumiyaviewer/lumiya/slproto/chat/generic/SLChatEvent;", "z", "", "addDisplayedChatter", "addObjectMessageListener", "onChatEventListener", "executor", "clearChatHistory", "clearChatHistoryInternal", "clearUnreadCount", "getActiveChattersList", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/ChatterDisplayDataList;", "getChatEventBus", "getChatMessage", "Lcom/lumiyaviewer/lumiya/dao/ChatMessage;", "j", "", "getChatter", "getLoaders", "getMessageLoader", "eventListener", "Lcom/lumiyaviewer/lumiya/utils/wlist/ChunkedListLoader$EventListener;", "getMessages", "Lde/greenrobot/dao/query/LazyList;", "getUnreadCounts", "handleChatEventInternal", "chatterIDParam", "makeSessionMark", "markChatterInactive", "markChatterInactiveInternal", "notifyChatEventUpdated", "notifyChatEventUpdatedInternal", "notifyTeleportComplete", "str", "", "notifyTeleportCompleteInternal", "onMessageSourcesResolved", "set", "", "userName", "Lcom/lumiyaviewer/lumiya/dao/UserName;", "onMessageUpdated", "chatMessage", "releaseMessageLoader", "chatMessageLoader", "removeDisplayedChatter", "removeObjectMessageListener", "unmuteChatter", "unmuteChatterInternal", "ChatMessageEvent", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class ActiveChattersManager implements MessageSourceNameResolver.OnMessageSourcesResolvedListener {
    private static final int CHAT_LOG_CHUNK_SIZE = 100;
    private final EventBus chatEventBus;
    private final Object chatEventLock;
    private ChatMessageDao chatMessageDao;
    private ChatterDao chatterDao;
    private ChatterList chatterList;
    private final Set<ChatterID> displayedChatters;
    /* BUILD 9.51 (item 1): group chats the user closed this
     * login session. Session-scoped, in-memory only: a closed
     * group stays out of Active/tabs and raises no
     * notification on new messages until the user opens or
     * sends to it again. Messages are still stored and unread
     * still counts, so reopening shows history + unread.
     * Separate from the persistent muted flag (Close-and-mute
     * / menu Close still mute exactly as before; opening
     * clears closure only, never an explicit mute). No
     * dialog-18 leave is sent, so group voice is untouched.
     * Conference and user IM never enter this set. */
    private final Set<UUID> closedGroupChats =
            Collections.synchronizedSet(new HashSet<UUID>());
    private UUID closedGroupSessionID;
    private Query<Chatter> findChatterQuery;
    private Query<Chatter> findChatterQueryNullUUID;
    private ChatterID localChatterID;
    private final Map<ChatterID, List<WeakReference<ChatMessageLoader>>> messageLoaders;
    private final Object messageLoadersLock;
    private MessageSourceNameResolver messageSourceNameResolver;
    private final Map<OnChatEventListener, Executor> objectMessageListeners;
    private final Object objectMessageListenersLock;
    private final OnListUpdated onListUpdated;
    private final SubscriptionPool<ChatterID, UnreadMessageInfo> unreadCountsPool;
    private UserManager userManager;

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onListUpdated$lambda$0(ActiveChattersManager this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        ChatterList chatterList = this$0.chatterList;
        if (chatterList == null) {
            Intrinsics.throwUninitializedPropertyAccessException("chatterList");
            chatterList = null;
        }
        chatterList.notifyListUpdated(ChatterListType.Active);
    }

    /* JADX INFO: compiled from: ActiveChattersManager.kt */
    @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0006\u0018\u00002\u00020\u0001B\u001d\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0005¢\u0006\u0002\u0010\u0007R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\b\u0010\tR\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u0004\u0010\nR\u0011\u0010\u0006\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u0006\u0010\n¨\u0006\u000b"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/ActiveChattersManager$ChatMessageEvent;", "", "chatMessage", "Lcom/lumiyaviewer/lumiya/dao/ChatMessage;", "isNewMessage", "", "isPrivate", "(Lcom/lumiyaviewer/lumiya/dao/ChatMessage;ZZ)V", "getChatMessage", "()Lcom/lumiyaviewer/lumiya/dao/ChatMessage;", "()Z", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class ChatMessageEvent {
        private final ChatMessage chatMessage;
        private final boolean isGroup;
        private final boolean isNewMessage;
        private final boolean isPrivate;

        public ChatMessageEvent(ChatMessage chatMessage, boolean isNewMessage, boolean isPrivate, boolean isGroup) {
            Intrinsics.checkNotNullParameter(chatMessage, "chatMessage");
            this.chatMessage = chatMessage;
            this.isNewMessage = isNewMessage;
            this.isPrivate = isPrivate;
            this.isGroup = isGroup;
        }

        public final ChatMessage getChatMessage() {
            return this.chatMessage;
        }

        /* JADX INFO: renamed from: isGroup, reason: from getter */
        public final boolean getIsGroup() {
            return this.isGroup;
        }

        /* JADX INFO: renamed from: isNewMessage, reason: from getter */
        public final boolean getIsNewMessage() {
            return this.isNewMessage;
        }

        /* JADX INFO: renamed from: isPrivate, reason: from getter */
        public final boolean getIsPrivate() {
            return this.isPrivate;
        }
    }

    public ActiveChattersManager(UserManager userManager, DaoSession daoSession, ChatterList chatterList) {
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        Intrinsics.checkNotNullParameter(daoSession, "daoSession");
        Intrinsics.checkNotNullParameter(chatterList, "chatterList");
        this.chatEventLock = new Object();
        this.messageLoadersLock = new Object();
        this.messageLoaders = new HashMap();
        Set<ChatterID> setSynchronizedSet = Collections.synchronizedSet(new HashSet());
        Intrinsics.checkNotNullExpressionValue(setSynchronizedSet, "synchronizedSet(...)");
        this.displayedChatters = setSynchronizedSet;
        this.objectMessageListenersLock = new Object();
        this.objectMessageListeners = new WeakHashMap();
        this.chatEventBus = new EventBus();
        this.unreadCountsPool = new SubscriptionPool<>(null, 1, null);
        this.onListUpdated = new OnListUpdated() { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.ActiveChattersManager$$ExternalSyntheticLambda9
            @Override // com.lumiyaviewer.lumiya.slproto.users.manager.OnListUpdated
            public final void onListUpdated() {
                ActiveChattersManager.onListUpdated$lambda$0(ActiveChattersManager.this);
            }
        };
        this.userManager = userManager;
        this.chatterList = chatterList;
        this.chatterDao = daoSession.getChatterDao();
        this.chatMessageDao = daoSession.getChatMessageDao();
        Query<Chatter> queryBuild = this.chatterDao.queryBuilder().where(ChatterDao.Properties.Type.eq(null), ChatterDao.Properties.Uuid.eq("")).build();
        Intrinsics.checkNotNullExpressionValue(queryBuild, "build(...)");
        this.findChatterQuery = queryBuild;
        Query<Chatter> queryBuild2 = this.chatterDao.queryBuilder().where(ChatterDao.Properties.Type.eq(null), ChatterDao.Properties.Uuid.isNull()).build();
        Intrinsics.checkNotNullExpressionValue(queryBuild2, "build(...)");
        this.findChatterQueryNullUUID = queryBuild2;
        this.localChatterID = ChatterID.INSTANCE.getLocalChatterID(userManager.getUserID());
        this.messageSourceNameResolver = new MessageSourceNameResolver(userManager, this);
        new RequestFinalProcessor<ChatterID, UnreadMessageInfo>(this.unreadCountsPool, userManager.getDatabaseExecutor()) { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.ActiveChattersManager.1

            /* JADX INFO: Access modifiers changed from: protected */
            @Override // com.lumiyaviewer.lumiya.react.RequestFinalProcessor
            public UnreadMessageInfo processRequest(ChatterID key) {
                ChatMessage load;
                Intrinsics.checkNotNullParameter(key, "key");
                Chatter chatter = ActiveChattersManager.this.getChatter(key);
                SLChatEvent sLChatEventLoadFromDatabaseObject = null;
                if (chatter == null) {
                    return UnreadMessageInfo.INSTANCE.create(0, null);
                }
                Long lastMessageID = chatter.getLastMessageID();
                if (lastMessageID != null) {
                    load = ActiveChattersManager.this.chatMessageDao.load(lastMessageID);
                } else {
                    load = null;
                }
                UnreadMessageInfo.Companion companion = UnreadMessageInfo.INSTANCE;
                int unreadCount = chatter.getUnreadCount();
                if (load != null) {
                    sLChatEventLoadFromDatabaseObject = SLChatEvent.INSTANCE.loadFromDatabaseObject(load, userManager.getUserID());
                }
                return companion.create(unreadCount, sLChatEventLoadFromDatabaseObject);
            }
        };
    }

    /* BUILD 9.51 (item 1) pure seams, rig-proven in
     * Build951SeamsTest. Group-only by construction. */
    public static boolean markClosedGroupChat(Set<UUID> closed,
            ChatterID chatterID) {
        if (closed == null || chatterID == null
                || chatterID.getChatterType()
                        != ChatterID.ChatterType.Group
                || chatterID.getOptionalChatterUUID() == null) {
            return false;
        }
        return closed.add(chatterID.getOptionalChatterUUID());
    }

    public static boolean clearClosedGroupChat(Set<UUID> closed,
            ChatterID chatterID) {
        if (closed == null || chatterID == null
                || chatterID.getChatterType()
                        != ChatterID.ChatterType.Group
                || chatterID.getOptionalChatterUUID() == null) {
            return false;
        }
        return closed.remove(chatterID.getOptionalChatterUUID());
    }

    public static boolean isClosedGroupChat(Set<UUID> closed,
            ChatterID chatterID) {
        return closed != null && chatterID != null
                && chatterID.getChatterType()
                        == ChatterID.ChatterType.Group
                && chatterID.getOptionalChatterUUID() != null
                && closed.contains(chatterID.getOptionalChatterUUID());
    }

    /* Session rollover: a different login session clears every
     * closure; the same session (teleport, reconnect) keeps
     * them. Returns the session id to store. */
    public static UUID rollClosedGroupSession(Set<UUID> closed,
            UUID storedSessionID, UUID currentSessionID) {
        if (currentSessionID == null) {
            return storedSessionID;
        }
        if (storedSessionID != null
                && !storedSessionID.equals(currentSessionID)
                && closed != null) {
            closed.clear();
        }
        return currentSessionID;
    }

    /* BUILD 9.51 (item 1): the user opened (or is sending to)
     * a group chat -- closure ends and, unless explicitly
     * muted, the group returns to Active/tabs immediately
     * rather than waiting for the next incoming message. An
     * explicit mute is NOT cleared here. Safe to call for any
     * chatter type; non-groups are a no-op. */
    public final void noteGroupChatOpened(final ChatterID chatterID) {
        if (chatterID == null
                || chatterID.getChatterType()
                        != ChatterID.ChatterType.Group) {
            return;
        }
        final boolean wasClosed =
                clearClosedGroupChat(this.closedGroupChats, chatterID);
        this.userManager.getDatabaseExecutor().execute(new Runnable() {
            @Override
            public void run() {
                boolean becameActive = false;
                synchronized (ActiveChattersManager.this.chatEventLock) {
                    Chatter chatter = ActiveChattersManager.this
                            .getChatter(chatterID);
                    if (chatter != null && !chatter.getActive()
                            && !chatter.getMuted()) {
                        chatter.setActive(true);
                        ActiveChattersManager.this.chatterDao
                                .update(chatter);
                        becameActive = true;
                    }
                }
                if (becameActive || wasClosed) {
                    ChatterList list =
                            ActiveChattersManager.this.chatterList;
                    if (list != null) {
                        list.updateList(ChatterListType.Active);
                    }
                }
            }
        });
    }

    private final void clearChatHistoryInternal(ChatterID chatterID) {
        Chatter c;
        synchronized (this.chatEventLock) {
            c = getChatter(chatterID);
            if (c != null) {
                this.chatMessageDao.queryBuilder().where(ChatMessageDao.Properties.ChatterID.eq(c.getId()), new WhereCondition[0]).buildDelete().executeDeleteWithoutDetachingEntities();
                /* BUILD 9.75: cleared history must not leave
                   stale unread / last-message pointers. */
                c.setUnreadCount(0);
                c.setLastMessageID(null);
                this.chatterDao.update(c);
            }
            Unit unit = Unit.INSTANCE;
        }
        if (c != null) {
            this.userManager.getNotificationManager().clearFreshMessages(c);
        }
        List<ChatMessageLoader> loaders = getLoaders(chatterID);
        if (loaders != null) {
            for (ChatMessageLoader loader : loaders) {
                loader.reload();
            }
        }
        this.unreadCountsPool.requestUpdate(chatterID);
        this.userManager.getNotificationManager().updateUnreadNotifications();
    }

    /* BUILD 9.75: clear chat/IM cache for this account
       only, live, no restart. Conversation rows keep
       active/muted/session state; only messages and
       unread/last pointers go. Other tables untouched. */
    public final void clearAllChatHistory(final Runnable done) {
        this.userManager.getDatabaseExecutor().execute(new Runnable() {
            @Override public void run() {
                java.util.List<Chatter> all;
                synchronized (ActiveChattersManager.this.chatEventLock) {
                    all = ActiveChattersManager.this.chatterDao.loadAll();
                    ActiveChattersManager.this.chatMessageDao.deleteAll();
                    for (Chatter c : all) {
                        c.setUnreadCount(0);
                        c.setLastMessageID(null);
                        ActiveChattersManager.this.chatterDao.update(c);
                    }
                }
                for (Chatter c : all) {
                    ActiveChattersManager.this.userManager
                            .getNotificationManager()
                            .clearFreshMessages(c);
                    try {
                        ActiveChattersManager.this.unreadCountsPool
                                .requestUpdate(ChatterID.fromDatabaseObject(
                                        ActiveChattersManager.this.userManager
                                                .getUserID(), c));
                    } catch (Exception ignored) {}
                }
                java.util.List<ChatMessageLoader> loaders =
                        new java.util.ArrayList<ChatMessageLoader>();
                synchronized (ActiveChattersManager.this.messageLoadersLock) {
                    for (java.util.List<java.lang.ref.WeakReference<ChatMessageLoader>> refs
                            : ActiveChattersManager.this.messageLoaders.values()) {
                        for (java.lang.ref.WeakReference<ChatMessageLoader> ref : refs) {
                            ChatMessageLoader loader = ref.get();
                            if (loader != null) loaders.add(loader);
                        }
                    }
                }
                for (ChatMessageLoader loader : loaders) loader.reload();
                if (ActiveChattersManager.this.chatterList != null) {
                    ActiveChattersManager.this.chatterList
                            .updateList(ChatterListType.Active);
                }
                ActiveChattersManager.this.userManager
                        .getNotificationManager()
                        .updateUnreadNotifications();
                if (done != null) done.run();
            }
        });
    }

    private final void clearUnreadCount(ChatterID chatterID) {
        Chatter c;
        Chatter chatter = null;
        boolean z = false;
        synchronized (this.chatEventLock) {
            if (this.displayedChatters.contains(chatterID) && (c = getChatter(chatterID)) != null && c.getUnreadCount() != 0) {
                z = true;
                c.setUnreadCount(0);
                this.chatterDao.update(c);
                chatter = c;
            }
            Unit unit = Unit.INSTANCE;
        }
        if (z) {
            UnreadNotificationManager notificationManager = this.userManager.getNotificationManager();
            Intrinsics.checkNotNull(chatter);
            notificationManager.clearFreshMessages(chatter);
            this.unreadCountsPool.requestUpdate(chatterID);
            this.userManager.getNotificationManager().updateUnreadNotifications();
        }
    }

    private final List<ChatMessageLoader> getLoaders(ChatterID chatterID) {
        LinkedList linkedList = null;
        synchronized (this.messageLoadersLock) {
            List<WeakReference<ChatMessageLoader>> list = this.messageLoaders.get(chatterID);
            if (list != null) {
                Iterator<WeakReference<ChatMessageLoader>> it = list.iterator();
                while (it.hasNext()) {
                    ChatMessageLoader chatMessageLoader = it.next().get();
                    if (chatMessageLoader == null) {
                        it.remove();
                    } else {
                        if (linkedList == null) {
                            linkedList = new LinkedList();
                        }
                        linkedList.add(chatMessageLoader);
                    }
                }
            }
            Unit unit = Unit.INSTANCE;
        }
        return linkedList;
    }

    private final void handleChatEventInternal(ChatterID chatterIDParam, final SLChatEvent sLChatEvent, boolean z) {
        ChatMessage dbo;
        ImmutableList immutableListCopyOf;
        ImmutableList immutableList;
        ChatterID chatterID = chatterIDParam;
        if (sLChatEvent.isObjectPopup()) {
            this.userManager.getObjectPopupsManager().addObjectPopup(sLChatEvent);
        } else {
            ChatMessageSource source = sLChatEvent.getSourceField();
            if (source.getSourceType() == ChatMessageSource.ChatMessageSourceType.Object) {
                synchronized (this.objectMessageListenersLock) {
                    if (!this.objectMessageListeners.isEmpty()) {
                        immutableListCopyOf = ImmutableList.copyOf((Collection) this.objectMessageListeners.entrySet());
                    } else {
                        immutableListCopyOf = null;
                    }
                    immutableList = immutableListCopyOf;
                    Unit unit = Unit.INSTANCE;
                }
                if (immutableList != null) {
                    UnmodifiableIterator it = immutableList.iterator();
                    while (it.hasNext()) {
                        Map.Entry entry = (Map.Entry) it.next();
                        final OnChatEventListener onChatEventListener = (OnChatEventListener) entry.getKey();
                        Executor executor = (Executor) entry.getValue();
                        if (executor != null) {
                            executor.execute(new Runnable() { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.ActiveChattersManager$$ExternalSyntheticLambda7
                                @Override // java.lang.Runnable
                                public final void run() {
                                    ActiveChattersManager.handleChatEventInternal$lambda$5(onChatEventListener, sLChatEvent);
                                }
                            });
                        } else {
                            onChatEventListener.onChatEvent(sLChatEvent);
                        }
                    }
                }
            }
            SLAgentCircuit activeAgentCircuit = this.userManager.getActiveAgentCircuit();
            UUID sessionID = activeAgentCircuit != null ? activeAgentCircuit.getSessionID() : null;
            // BUILD 9.51 (item 1): closures belong to one login
            // session; a fresh session starts with none.
            this.closedGroupSessionID = rollClosedGroupSession(
                    this.closedGroupChats, this.closedGroupSessionID,
                    sessionID);
            boolean closedGroup = false;
            UUID sourceUUID = null;
            Chatter chatter = null;
            boolean becameActive = false;
            boolean unreadIncremented = false;
            synchronized (this.chatEventLock) {
                if (source.getSourceType() == ChatMessageSource.ChatMessageSourceType.User && (source instanceof ChatMessageSourceUser)) {
                    boolean nameComplete = false;
                    UserName userNameLoad = this.userManager.getDaoSession().getUserNameDao().load(source.getUuid());
                    if (userNameLoad != null) {
                        String displayName = userNameLoad.getDisplayName();
                        if (displayName != null) {
                            ((ChatMessageSourceUser) source).setDisplayName(displayName);
                        }
                        String userName = userNameLoad.getUserName();
                        if (userName != null) {
                            ((ChatMessageSourceUser) source).setLegacyName(userName);
                        }
                        nameComplete = userNameLoad.isComplete();
                    }
                    if (!nameComplete) {
                        sourceUUID = source.getUuid();
                    }
                }
                if (!sLChatEvent.opensNewChatter() && chatterID.getChatterType() != ChatterID.ChatterType.Local) {
                    Chatter existing = getChatter(chatterID);
                    if (existing != null && existing.getActive()) {
                        chatter = existing;
                    } else {
                        chatterID = this.localChatterID;
                    }
                }
                // BUILD 9.51 (item 1): judged on the resolved
                // chatter, after any non-opening-event reroute.
                closedGroup = isClosedGroupChat(
                        this.closedGroupChats, chatterID);
                boolean displayedContains = this.displayedChatters.contains(chatterID);
                if (chatter == null && (chatter = getChatter(chatterID)) == null) {
                    Chatter newChatter = new Chatter(null);
                    chatterID.toDatabaseObject(newChatter);
                    this.chatterDao.insert(newChatter);
                    chatter = newChatter;
                }
                Chatter resolvedChatter = chatter;
                if (sessionID != null && !Intrinsics.areEqual(sessionID, resolvedChatter.getLastSessionID())) {
                    if (resolvedChatter.getLastSessionID() != null) {
                        Long id = resolvedChatter.getId();
                        Intrinsics.checkNotNull(id);
                        makeSessionMark(chatterID, id.longValue());
                    }
                    resolvedChatter.setLastSessionID(sessionID);
                }
                dbo = sLChatEvent.getDatabaseObject();
                Long id2 = resolvedChatter.getId();
                Intrinsics.checkNotNull(id2);
                dbo.setChatterID(id2.longValue());
                this.chatMessageDao.insert(dbo);
                if (!resolvedChatter.getActive() && !resolvedChatter.getMuted() && !closedGroup) {
                    resolvedChatter.setActive(true);
                    becameActive = true;
                }
                if (z && !displayedContains) {
                    resolvedChatter.setUnreadCount(resolvedChatter.getUnreadCount() + 1);
                    unreadIncremented = true;
                }
                resolvedChatter.setLastMessageID(dbo.getId());
                this.chatterDao.update(resolvedChatter);
                Unit unit2 = Unit.INSTANCE;
            }
            Chatter resolvedChatter2 = chatter;
            if (!resolvedChatter2.getMuted() && !closedGroup && unreadIncremented) {
                this.userManager.getNotificationManager().addFreshMessage(resolvedChatter2);
                EventBus eventBus = this.chatEventBus;
                Intrinsics.checkNotNull(dbo);
                eventBus.post(new ChatMessageEvent(dbo, true, resolvedChatter2.getType() == ChatterID.ChatterType.User.ordinal(), resolvedChatter2.getType() == ChatterID.ChatterType.Group.ordinal()));
            }
            UUID resolvedSourceUUID = sourceUUID;
            if (resolvedSourceUUID != null) {
                MessageSourceNameResolver messageSourceNameResolver = this.messageSourceNameResolver;
                Intrinsics.checkNotNull(dbo);
                Long id3 = dbo.getId();
                Intrinsics.checkNotNull(id3);
                messageSourceNameResolver.requestResolve(resolvedSourceUUID, id3.longValue());
            }
            this.unreadCountsPool.requestUpdate(chatterID);
            if (becameActive) {
                ChatterList chatterList = this.chatterList;
                if (chatterList == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("chatterList");
                    chatterList = null;
                }
                chatterList.updateList(ChatterListType.Active);
            }
            List<ChatMessageLoader> loaders = getLoaders(chatterID);
            if (loaders != null) {
                for (ChatMessageLoader loader : loaders) {
                    Intrinsics.checkNotNull(dbo);
                    loader.addElement(dbo);
                }
            }
        }
        this.userManager.getSyncManager().syncNewMessages();
        this.userManager.getNotificationManager().updateUnreadNotifications();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void handleChatEventInternal$lambda$5(OnChatEventListener onChatEventListener, SLChatEvent sLChatEvent) {
        Intrinsics.checkNotNullParameter(onChatEventListener, "$onChatEventListener");
        Intrinsics.checkNotNullParameter(sLChatEvent, "$sLChatEvent");
        onChatEventListener.onChatEvent(sLChatEvent);
    }

    private final void makeSessionMark(ChatterID chatterID, long j) {
        ChatMessage chatMessage2;
        ChatMessage chatMessage;
        boolean z = false;
        synchronized (this.chatEventLock) {
            List<ChatMessage> list = this.chatMessageDao.queryBuilder().where(ChatMessageDao.Properties.ChatterID.eq(Long.valueOf(j)), new WhereCondition[0]).orderDesc(ChatMessageDao.Properties.Id).limit(1).list();
            ChatMessage chatMessage3 = null;
            if (list != null && list.size() > 0) {
                ChatMessage first = list.get(0);
                if (first == null || first.getMessageType() != SLChatEvent.ChatMessageType.SessionMark.ordinal()) {
                    chatMessage = null;
                } else {
                    Integer chatChannel = first.getChatChannel();
                    int iOrdinal = SLChatSessionMarkEvent.SessionMarkType.NewSession.ordinal();
                    if (chatChannel != null && chatChannel.intValue() == iOrdinal) {
                        first.setTimestamp(new Date());
                        this.chatMessageDao.update(first);
                        z = true;
                        chatMessage = first;
                    } else {
                        chatMessage = null;
                    }
                }
                chatMessage3 = chatMessage;
            }
            if (chatMessage3 == null) {
                ChatMessage databaseObject = new SLChatSessionMarkEvent(ChatMessageSourceUnknown.INSTANCE.getInstance(), this.userManager.getUserID(), SLChatSessionMarkEvent.SessionMarkType.NewSession, null).getDatabaseObject();
                databaseObject.setChatterID(j);
                this.chatMessageDao.insert(databaseObject);
                chatMessage2 = databaseObject;
            } else {
                chatMessage2 = chatMessage3;
            }
            Debug.Printf("markNewSession: added session mark, chatterDbID %d", Long.valueOf(j));
            Unit unit = Unit.INSTANCE;
        }
        Intrinsics.checkNotNull(chatMessage2);
        ChatMessage mark = chatMessage2;
        List<ChatMessageLoader> loaders = getLoaders(chatterID);
        if (loaders != null) {
            for (ChatMessageLoader chatMessageLoader : loaders) {
                if (z) {
                    chatMessageLoader.updateElement(mark);
                } else {
                    chatMessageLoader.addElement(mark);
                }
            }
        }
    }

    private final void markChatterInactiveInternal(ChatterID chatterID, boolean z) {
        ChatterList chatterList;
        boolean z2 = false;
        boolean z3 = true;
        if (chatterID.getChatterType() == ChatterID.ChatterType.Local) {
            return;
        }
        synchronized (this.chatEventLock) {
            Chatter chatter = getChatter(chatterID);
            chatterList = null;
            if (chatter != null) {
                if (chatter.getActive()) {
                    chatter.setActive(false);
                    if (z && !chatter.getMuted()) {
                        chatter.setMuted(true);
                    }
                    if (chatter.getLastMessageID() != null) {
                        chatter.setLastMessageID(null);
                        z2 = true;
                    }
                } else {
                    z3 = false;
                }
                if (z3) {
                    this.chatterDao.update(chatter);
                }
            } else {
                z3 = false;
            }
            Unit unit = Unit.INSTANCE;
        }
        if (z3) {
            ChatterList chatterList2 = this.chatterList;
            if (chatterList2 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("chatterList");
            } else {
                chatterList = chatterList2;
            }
            chatterList.updateList(ChatterListType.Active);
        }
        if (z2) {
            this.unreadCountsPool.requestUpdate(chatterID);
        }
        this.userManager.getNotificationManager().updateUnreadNotifications();
        this.userManager.getSyncManager().flushChatter(chatterID);
    }

    private final void notifyChatEventUpdatedInternal(SLChatEvent sLChatEvent) {
        ChatMessage databaseObject;
        synchronized (this.chatEventLock) {
            databaseObject = sLChatEvent.getDatabaseObject();
            this.chatMessageDao.update(databaseObject);
            Unit unit = Unit.INSTANCE;
        }
        Intrinsics.checkNotNull(databaseObject);
        onMessageUpdated(databaseObject);
        this.userManager.getNotificationManager().updateUnreadNotifications();
    }

    private final void notifyTeleportCompleteInternal(String str) {
        Chatter chatter = getChatter(this.localChatterID);
        if (chatter != null) {
            ChatMessage databaseObject = new SLChatSessionMarkEvent(ChatMessageSourceUnknown.INSTANCE.getInstance(), this.userManager.getUserID(), SLChatSessionMarkEvent.SessionMarkType.Teleport, str).getDatabaseObject();
            synchronized (this.chatEventLock) {
                Long id = chatter.getId();
                Intrinsics.checkNotNull(id);
                databaseObject.setChatterID(id.longValue());
                this.chatMessageDao.insert(databaseObject);
            }
            List<ChatMessageLoader> loaders = getLoaders(this.localChatterID);
            if (loaders != null) {
                for (ChatMessageLoader loader : loaders) {
                    loader.addElement(databaseObject);
                }
            }
        }
    }

    private final void onMessageUpdated(ChatMessage chatMessage) {
        ChatterID fromDatabaseObject;
        Chatter load = this.chatterDao.load(Long.valueOf(chatMessage.getChatterID()));
        if (load != null) {
            fromDatabaseObject = ChatterID.INSTANCE.fromDatabaseObject(this.userManager.getUserID(), load);
        } else {
            fromDatabaseObject = null;
        }
        if (fromDatabaseObject != null) {
            List<ChatMessageLoader> loaders = getLoaders(fromDatabaseObject);
            if (loaders != null) {
                for (ChatMessageLoader loader : loaders) {
                    loader.updateElement(chatMessage);
                }
            }
            long jLongValue = chatMessage.getId().longValue();
            Intrinsics.checkNotNull(load);
            Long lastMessageID = load.getLastMessageID();
            if (lastMessageID != null && jLongValue == lastMessageID.longValue()) {
                this.unreadCountsPool.requestUpdate(fromDatabaseObject);
            }
            this.userManager.getNotificationManager().updateUnreadNotifications();
            this.chatEventBus.post(new ChatMessageEvent(chatMessage, false, fromDatabaseObject.getChatterType() == ChatterID.ChatterType.User, fromDatabaseObject.getChatterType() == ChatterID.ChatterType.Group));
        }
    }

    public final void HandleChatEvent(final ChatterID chatterID, final SLChatEvent sLChatEvent, final boolean z) {
        Intrinsics.checkNotNullParameter(chatterID, "chatterID");
        Intrinsics.checkNotNullParameter(sLChatEvent, "sLChatEvent");
        this.userManager.getDatabaseExecutor().execute(new Runnable() { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.ActiveChattersManager$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                ActiveChattersManager.HandleChatEvent$lambda$11(ActiveChattersManager.this, chatterID, sLChatEvent, z);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void HandleChatEvent$lambda$11(ActiveChattersManager this$0, ChatterID chatterID, SLChatEvent sLChatEvent, boolean $z) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(chatterID, "$chatterID");
        Intrinsics.checkNotNullParameter(sLChatEvent, "$sLChatEvent");
        this$0.handleChatEventInternal(chatterID, sLChatEvent, $z);
    }

    public final void addDisplayedChatter(final ChatterID chatterID) {
        Intrinsics.checkNotNullParameter(chatterID, "chatterID");
        // BUILD 9.51 (item 1): displaying a group chat is a
        // user reopen (ChatFragment.onResume from Groups /
        // profile / notification, or selecting its 3D tab).
        noteGroupChatOpened(chatterID);
        if (this.displayedChatters.add(chatterID)) {
            this.userManager.getDatabaseExecutor().execute(new Runnable() { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.ActiveChattersManager$$ExternalSyntheticLambda5
                @Override // java.lang.Runnable
                public final void run() {
                    ActiveChattersManager.addDisplayedChatter$lambda$12(ActiveChattersManager.this, chatterID);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void addDisplayedChatter$lambda$12(ActiveChattersManager this$0, ChatterID chatterID) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(chatterID, "$chatterID");
        this$0.clearUnreadCount(chatterID);
    }

    public final void addObjectMessageListener(OnChatEventListener onChatEventListener, Executor executor) {
        Intrinsics.checkNotNullParameter(onChatEventListener, "onChatEventListener");
        synchronized (this.objectMessageListenersLock) {
            this.objectMessageListeners.put(onChatEventListener, executor);
            Unit unit = Unit.INSTANCE;
        }
    }

    public final void clearChatHistory(final ChatterID chatterID) {
        Intrinsics.checkNotNullParameter(chatterID, "chatterID");
        this.userManager.getDatabaseExecutor().execute(new Runnable() { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.ActiveChattersManager$$ExternalSyntheticLambda8
            @Override // java.lang.Runnable
            public final void run() {
                ActiveChattersManager.clearChatHistory$lambda$14(ActiveChattersManager.this, chatterID);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void clearChatHistory$lambda$14(ActiveChattersManager this$0, ChatterID chatterID) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(chatterID, "$chatterID");
        this$0.clearChatHistoryInternal(chatterID);
    }

    public final ChatterDisplayDataList getActiveChattersList() {
        return new ActiveChattersDisplayDataList(this.userManager, this.onListUpdated);
    }

    public final EventBus getChatEventBus() {
        return this.chatEventBus;
    }

    public final ChatMessage getChatMessage(long j) {
        ChatMessage chatMessageLoad;
        synchronized (this.chatEventLock) {
            chatMessageLoad = this.chatMessageDao.load(Long.valueOf(j));
        }
        return chatMessageLoad;
    }

    public final Chatter getChatter(ChatterID chatterID) {
        Intrinsics.checkNotNullParameter(chatterID, "chatterID");
        return getChatter(chatterID, false);
    }

    public final Chatter getChatter(final ChatterID chatterID, boolean z) {
        Query<Chatter> query;
        Chatter chatterUnique;
        boolean z2;
        Intrinsics.checkNotNullParameter(chatterID, "chatterID");
        SLAgentCircuit activeAgentCircuit = this.userManager.getActiveAgentCircuit();
        UUID sessionID = activeAgentCircuit != null ? activeAgentCircuit.getSessionID() : null;
        synchronized (this.chatEventLock) {
            UUID optionalChatterUUID = chatterID.getOptionalChatterUUID();
            boolean z3 = true;
            boolean z4 = false;
            if (optionalChatterUUID != null) {
                Query<Chatter> queryForCurrentThread = this.findChatterQuery.forCurrentThread();
                Intrinsics.checkNotNullExpressionValue(queryForCurrentThread, "forCurrentThread(...)");
                query = queryForCurrentThread;
                query.setParameter(0, Integer.valueOf(chatterID.getChatterType().ordinal()));
                query.setParameter(1, optionalChatterUUID.toString());
            } else {
                Query<Chatter> queryForCurrentThread2 = this.findChatterQueryNullUUID.forCurrentThread();
                Intrinsics.checkNotNullExpressionValue(queryForCurrentThread2, "forCurrentThread(...)");
                query = queryForCurrentThread2;
                query.setParameter(0, Integer.valueOf(chatterID.getChatterType().ordinal()));
            }
            chatterUnique = query.unique();
            if (z) {
                Debug.Printf("markNewSession: result has %b, cur %s, last %s", Boolean.valueOf(chatterUnique != null), sessionID, chatterUnique != null ? chatterUnique.getLastSessionID() : null);
            }
            if (z && chatterUnique != null && sessionID != null && !Intrinsics.areEqual(sessionID, chatterUnique.getLastSessionID())) {
                if (chatterUnique.getLastSessionID() == null) {
                    z3 = false;
                }
                z4 = z3;
                chatterUnique.setLastSessionID(sessionID);
                this.chatterDao.update(chatterUnique);
            }
            z2 = z4;
            Unit unit = Unit.INSTANCE;
        }
        if (z2) {
            final Chatter capturedChatter = chatterUnique;
            this.userManager.getDatabaseExecutor().execute(new Runnable() { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.ActiveChattersManager$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    ActiveChattersManager.getChatter$lambda$17(ActiveChattersManager.this, chatterID, capturedChatter);
                }
            });
        }
        return chatterUnique;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void getChatter$lambda$17(ActiveChattersManager this$0, ChatterID chatterID, Chatter $capturedChatter) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(chatterID, "$chatterID");
        Intrinsics.checkNotNull($capturedChatter);
        Long id = $capturedChatter.getId();
        Intrinsics.checkNotNull(id);
        this$0.makeSessionMark(chatterID, id.longValue());
    }

    public final ChatMessageLoader getMessageLoader(ChatterID chatterID, ChunkedListLoader.EventListener eventListener) {
        Intrinsics.checkNotNullParameter(chatterID, "chatterID");
        Intrinsics.checkNotNullParameter(eventListener, "eventListener");
        ChatMessageLoader chatMessageLoader = new ChatMessageLoader(this.userManager, chatterID, 100, this.userManager.getDatabaseExecutor(), false, eventListener);
        synchronized (this.messageLoadersLock) {
            List<WeakReference<ChatMessageLoader>> list = this.messageLoaders.get(chatterID);
            if (list == null) {
                LinkedList linkedList = new LinkedList();
                this.messageLoaders.put(chatterID, linkedList);
                list = linkedList;
            }
            Iterator<WeakReference<ChatMessageLoader>> it = list.iterator();
            while (it.hasNext()) {
                if (it.next().get() == null) {
                    it.remove();
                }
            }
            list.add(new WeakReference<>(chatMessageLoader));
        }
        return chatMessageLoader;
    }

    public final LazyList<ChatMessage> getMessages(ChatterID chatterID) {
        Intrinsics.checkNotNullParameter(chatterID, "chatterID");
        Chatter chatter = getChatter(chatterID);
        if (chatter == null) {
            return null;
        }
        return this.chatMessageDao.queryBuilder().where(ChatMessageDao.Properties.ChatterID.eq(chatter.getId()), new WhereCondition[0]).orderAsc(ChatMessageDao.Properties.Id).listLazy();
    }

    public final SubscriptionPool<ChatterID, UnreadMessageInfo> getUnreadCounts() {
        return this.unreadCountsPool;
    }

    private final void unmuteChatterInternal(ChatterID chatterID) {
        boolean z = false;
        if (chatterID.getChatterType() == ChatterID.ChatterType.Local) {
            return;
        }
        synchronized (this.chatEventLock) {
            Chatter chatter = getChatter(chatterID);
            if (chatter != null && chatter.getMuted()) {
                chatter.setMuted(false);
                z = true;
            }
            if (z) {
                this.chatterDao.update(chatter);
            }
            Unit unit = Unit.INSTANCE;
        }
    }

    public final void markChatterInactive(final ChatterID chatterID, final boolean z) {
        Intrinsics.checkNotNullParameter(chatterID, "chatterID");
        // BUILD 9.51 (item 1): every group-close path (chat
        // menu, 3D tab X, swipe-dismiss) funnels through here.
        // Record closure synchronously, before posting to the
        // database executor, so a message already queued behind
        // the close cannot reactivate the group. Conference
        // decline/leave also pass through here and are excluded
        // by the Group type check in the seam.
        if (markClosedGroupChat(this.closedGroupChats, chatterID)) {
            SLAgentCircuit circuit =
                    this.userManager.getActiveAgentCircuit();
            if (circuit != null) {
                this.closedGroupSessionID = rollClosedGroupSession(
                        this.closedGroupChats,
                        this.closedGroupSessionID,
                        circuit.getSessionID());
                // rollover above may have cleared the set for a
                // stale session tag; the close just made belongs
                // to the current session either way.
                markClosedGroupChat(this.closedGroupChats, chatterID);
            }
        }
        this.userManager.getDatabaseExecutor().execute(new Runnable() { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.ActiveChattersManager$$ExternalSyntheticLambda4
            @Override // java.lang.Runnable
            public final void run() {
                ActiveChattersManager.markChatterInactive$lambda$20(ActiveChattersManager.this, chatterID, z);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void markChatterInactive$lambda$20(ActiveChattersManager this$0, ChatterID chatterID, boolean $z) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(chatterID, "$chatterID");
        this$0.markChatterInactiveInternal(chatterID, $z);
    }

    public final void notifyChatEventUpdated(final SLChatEvent sLChatEvent) {
        Intrinsics.checkNotNullParameter(sLChatEvent, "sLChatEvent");
        this.userManager.getDatabaseExecutor().execute(new Runnable() { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.ActiveChattersManager$$ExternalSyntheticLambda3
            @Override // java.lang.Runnable
            public final void run() {
                ActiveChattersManager.notifyChatEventUpdated$lambda$21(ActiveChattersManager.this, sLChatEvent);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void notifyChatEventUpdated$lambda$21(ActiveChattersManager this$0, SLChatEvent sLChatEvent) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(sLChatEvent, "$sLChatEvent");
        this$0.notifyChatEventUpdatedInternal(sLChatEvent);
    }

    public final void notifyTeleportComplete(final String str) {
        Intrinsics.checkNotNullParameter(str, "str");
        this.userManager.getDatabaseExecutor().execute(new Runnable() { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.ActiveChattersManager$$ExternalSyntheticLambda6
            @Override // java.lang.Runnable
            public final void run() {
                ActiveChattersManager.notifyTeleportComplete$lambda$22(ActiveChattersManager.this, str);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void notifyTeleportComplete$lambda$22(ActiveChattersManager this$0, String str) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(str, "$str");
        this$0.notifyTeleportCompleteInternal(str);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.users.manager.MessageSourceNameResolver.OnMessageSourcesResolvedListener
    public void onMessageSourcesResolved(Set<Long> set, UserName userName) {
        Intrinsics.checkNotNullParameter(set, "set");
        Intrinsics.checkNotNullParameter(userName, "userName");
        Iterator<Long> it = set.iterator();
        while (it.hasNext()) {
            long l = it.next().longValue();
            ChatMessage load = this.chatMessageDao.load(Long.valueOf(l));
            if (load != null) {
                load.setSenderName(userName.getDisplayName());
                load.setSenderLegacyName(userName.getUserName());
                this.chatMessageDao.update(load);
                onMessageUpdated(load);
            }
        }
    }

    public final void releaseMessageLoader(ChatterID chatterID, ChatMessageLoader chatMessageLoader) {
        Intrinsics.checkNotNullParameter(chatterID, "chatterID");
        Intrinsics.checkNotNullParameter(chatMessageLoader, "chatMessageLoader");
        synchronized (this.messageLoadersLock) {
            List<WeakReference<ChatMessageLoader>> list = this.messageLoaders.get(chatterID);
            if (list != null) {
                Iterator<WeakReference<ChatMessageLoader>> it = list.iterator();
                while (it.hasNext()) {
                    ChatMessageLoader chatMessageLoader2 = it.next().get();
                    if (chatMessageLoader2 == null || Intrinsics.areEqual(chatMessageLoader2, chatMessageLoader)) {
                        it.remove();
                    }
                }
            }
            Unit unit = Unit.INSTANCE;
        }
    }

    public final void removeDisplayedChatter(ChatterID chatterID) {
        Intrinsics.checkNotNullParameter(chatterID, "chatterID");
        this.displayedChatters.remove(chatterID);
    }

    public final void removeObjectMessageListener(OnChatEventListener onChatEventListener) {
        Intrinsics.checkNotNullParameter(onChatEventListener, "onChatEventListener");
        synchronized (this.objectMessageListenersLock) {
            this.objectMessageListeners.remove(onChatEventListener);
        }
    }

    public final void unmuteChatter(final ChatterID chatterID) {
        Intrinsics.checkNotNullParameter(chatterID, "chatterID");
        this.userManager.getDatabaseExecutor().execute(new Runnable() { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.ActiveChattersManager$$ExternalSyntheticLambda2
            @Override // java.lang.Runnable
            public final void run() {
                ActiveChattersManager.unmuteChatter$lambda$25(ActiveChattersManager.this, chatterID);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void unmuteChatter$lambda$25(ActiveChattersManager this$0, ChatterID chatterID) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(chatterID, "$chatterID");
        this$0.unmuteChatterInternal(chatterID);
    }
}
