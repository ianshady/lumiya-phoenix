package com.lumiyaviewer.lumiya.slproto.users.manager;

import android.content.Context;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.UnmodifiableIterator;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.LumiyaApp;
import com.lumiyaviewer.lumiya.cloud.common.LogChatMessage;
import com.lumiyaviewer.lumiya.cloud.common.LogFlushMessages;
import com.lumiyaviewer.lumiya.cloud.common.LogMessageBatch;
import com.lumiyaviewer.lumiya.cloud.common.MessageType;
import com.lumiyaviewer.lumiya.dao.ChatMessage;
import com.lumiyaviewer.lumiya.dao.ChatMessageDao;
import com.lumiyaviewer.lumiya.dao.Chatter;
import com.lumiyaviewer.lumiya.dao.ChatterDao;
import com.lumiyaviewer.lumiya.dao.DaoSession;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.ChatterNameRetriever;
import com.lumiyaviewer.lumiya.sync.CloudSyncServiceConnection;
import com.lumiyaviewer.lumiya.ui.common.ChatterFragment;
import de.greenrobot.dao.query.LazyList;
import de.greenrobot.dao.query.Query;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SyncManager.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000\u008a\u0001\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010#\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010%\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\t\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\b\u0007\b\u0016\u0018\u0000 :2\u00020\u0001:\u0001:B\u000f\b\u0017\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u000e\u0010%\u001a\u00020&2\u0006\u0010'\u001a\u00020\u0016J\u0010\u0010(\u001a\u00020&2\u0006\u0010'\u001a\u00020\u0016H\u0002J\u0010\u0010)\u001a\u00020&2\u0006\u0010\t\u001a\u00020\nH\u0002J\u0010\u0010*\u001a\u00020&2\u0006\u0010\t\u001a\u00020\nH\u0002J\u0014\u0010+\u001a\u00020&2\f\u0010,\u001a\b\u0012\u0004\u0012\u00020\u00180-J\u000e\u0010.\u001a\u00020&2\u0006\u0010/\u001a\u00020\u0018J\u0010\u00100\u001a\u00020&2\u0006\u0010\t\u001a\u00020\nH\u0002J\u0016\u00101\u001a\u00020&2\f\u0010,\u001a\b\u0012\u0004\u0012\u00020\u00180-H\u0002J\u0012\u00102\u001a\u0004\u0018\u00010\u00132\u0006\u00103\u001a\u000204H\u0002J\u000e\u00105\u001a\u00020&2\u0006\u00106\u001a\u00020#J\u0006\u00107\u001a\u00020&J\b\u00108\u001a\u00020&H\u0002J\u0006\u00109\u001a\u00020&R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\t\u001a\u0004\u0018\u00010\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u000eX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\u0010X\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0011\u001a\b\u0012\u0004\u0012\u00020\u00130\u0012X\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\u0014\u001a\u000e\u0012\u0004\u0012\u00020\u0016\u0012\u0004\u0012\u00020\n0\u0015X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0017\u001a\u00020\u0018X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0019\u001a\u00020\u0013X\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u001a\u001a\b\u0012\u0004\u0012\u00020\u001c0\u001bX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u001d\u001a\u0004\u0018\u00010\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001e\u001a\u00020\u001fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010 \u001a\u00020\u001fX\u0082\u000e¢\u0006\u0002\n\u0000R\u0016\u0010!\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010#0\"X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010$\u001a\u00020\u001fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006;"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/SyncManager;", "", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "(Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;)V", "chatMessageDao", "Lcom/lumiyaviewer/lumiya/dao/ChatMessageDao;", "chatterDao", "Lcom/lumiyaviewer/lumiya/dao/ChatterDao;", "chatterNameRetriever", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterNameRetriever;", "context", "Landroid/content/Context;", "dateFormat", "Ljava/text/DateFormat;", "dbExecutor", "Ljava/util/concurrent/Executor;", "flushChatterNames", "", "", "flushChatters", "", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "lastConfirmedMessageID", "", "localChatName", "messagesQuery", "Lde/greenrobot/dao/query/Query;", "Lcom/lumiyaviewer/lumiya/dao/ChatMessage;", "myNameRetriever", "needsStopSyncing", "Ljava/util/concurrent/atomic/AtomicBoolean;", "syncMessageSent", "syncServiceConnection", "Ljava/util/concurrent/atomic/AtomicReference;", "Lcom/lumiyaviewer/lumiya/sync/CloudSyncServiceConnection;", "syncingEnabled", "flushChatter", "", ChatterFragment.CHATTER_ID_KEY, "flushChatterInternal", "onChatterNameRetrieved", "onFlushChatterNameRetrieved", "onMessagesFlushed", "immutableList", "Lcom/google/common/collect/ImmutableList;", "onMessagesWritten", "j", "onMyNameRetrieved", "processMessagesFlushed", "resolveChatterName", "chatter", "Lcom/lumiyaviewer/lumiya/dao/Chatter;", "startSyncing", "cloudSyncServiceConnection", "stopSyncing", "syncMoreMessages", "syncNewMessages", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SyncManager {
    private static final int MAX_MESSAGES_PER_BATCH = 100;
    private ChatMessageDao chatMessageDao;
    private ChatterDao chatterDao;
    private ChatterNameRetriever chatterNameRetriever;
    private Context context;
    private DateFormat dateFormat;
    private Executor dbExecutor;
    private Set<String> flushChatterNames;
    private Map<ChatterID, ChatterNameRetriever> flushChatters;
    private long lastConfirmedMessageID;
    private String localChatName;
    private Query<ChatMessage> messagesQuery;
    private ChatterNameRetriever myNameRetriever;
    private AtomicBoolean needsStopSyncing;
    private AtomicBoolean syncMessageSent;
    private AtomicReference<CloudSyncServiceConnection> syncServiceConnection;
    private AtomicBoolean syncingEnabled;
    private UserManager userManager;

    /* JADX INFO: compiled from: SyncManager.kt */
    @Metadata(k = 3, mv = {1, 9, 0}, xi = 48)
    public /* synthetic */ class WhenMappings {
        public static final /* synthetic */ int[] $EnumSwitchMapping$0;

        static {
            int[] iArr = new int[ChatterID.ChatterType.values().length];
            try {
                iArr[ChatterID.ChatterType.Group.ordinal()] = 1;
            } catch (NoSuchFieldError e) {
            }
            try {
                iArr[ChatterID.ChatterType.User.ordinal()] = 2;
            } catch (NoSuchFieldError e2) {
            }
            try {
                iArr[ChatterID.ChatterType.Local.ordinal()] = 3;
            } catch (NoSuchFieldError e3) {
            }
            $EnumSwitchMapping$0 = iArr;
        }
    }

    public SyncManager(UserManager userManager) {
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        this.syncingEnabled = new AtomicBoolean(false);
        this.syncServiceConnection = new AtomicReference<>();
        this.syncMessageSent = new AtomicBoolean(false);
        this.needsStopSyncing = new AtomicBoolean(false);
        this.flushChatters = new ConcurrentHashMap();
        Set<String> setNewSetFromMap = Collections.newSetFromMap(new ConcurrentHashMap());
        Intrinsics.checkNotNullExpressionValue(setNewSetFromMap, "newSetFromMap(...)");
        this.flushChatterNames = setNewSetFromMap;
        this.userManager = userManager;
        this.dbExecutor = userManager.getDatabaseExecutor();
        DaoSession daoSession = userManager.getDaoSession();
        this.chatMessageDao = daoSession.getChatMessageDao();
        this.chatterDao = daoSession.getChatterDao();
        this.context = LumiyaApp.INSTANCE.getContext();
        String string = this.context.getString(R.string.local_chat_title);
        Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
        this.localChatName = string;
        this.dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Query<ChatMessage> queryBuild = this.chatMessageDao.queryBuilder().where(ChatMessageDao.Properties.Id.gt(null), ChatMessageDao.Properties.SyncedToGoogleDrive.eq(false)).orderAsc(ChatMessageDao.Properties.Id).limit(100).build();
        Intrinsics.checkNotNullExpressionValue(queryBuild, "build(...)");
        this.messagesQuery = queryBuild;
    }

    private final void onChatterNameRetrieved(ChatterNameRetriever chatterNameRetriever) {
        this.dbExecutor.execute(new Runnable() { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.SyncManager$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                SyncManager.onChatterNameRetrieved$lambda$0(SyncManager.this);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onChatterNameRetrieved$lambda$0(SyncManager this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.syncMoreMessages();
    }

    private final void onFlushChatterNameRetrieved(ChatterNameRetriever chatterNameRetriever) {
        String resolvedName = chatterNameRetriever.getResolvedName();
        ChatterID it = chatterNameRetriever.getChatterID();
        if (it != null) {
            this.flushChatters.remove(it);
        }
        chatterNameRetriever.dispose();
        String str = resolvedName;
        if ((str == null || str.length() == 0) || !this.flushChatterNames.add(resolvedName)) {
            return;
        }
        syncMoreMessages();
    }

    private final void onMyNameRetrieved(ChatterNameRetriever chatterNameRetriever) {
        this.dbExecutor.execute(new Runnable() { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.SyncManager$$ExternalSyntheticLambda3
            @Override // java.lang.Runnable
            public final void run() {
                SyncManager.onMyNameRetrieved$lambda$2(SyncManager.this);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onMyNameRetrieved$lambda$2(SyncManager this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.syncMoreMessages();
    }

    private final void processMessagesFlushed(ImmutableList<Long> immutableList) {
        UnmodifiableIterator<Long> it = immutableList.iterator();
        while (it.hasNext()) {
            Long id = it.next();
            ChatMessage load = this.chatMessageDao.load(id);
            if (load != null && !load.getSyncedToGoogleDrive()) {
                load.setSyncedToGoogleDrive(true);
                this.chatMessageDao.update(load);
            }
        }
    }

    /* JADX WARN: Code duplicated, block: B:12:0x003a  */
    /* JADX WARN: Code duplicated, block: B:14:0x003e  */
    private final String resolveChatterName(Chatter chatter) {
        if (chatter.getType() != ChatterID.ChatterType.User.ordinal() && chatter.getType() != ChatterID.ChatterType.Group.ordinal() && chatter.getType() != ChatterID.ChatterType.Conference.ordinal()) {
            return this.localChatName;
        }
        ChatterID fromDatabaseObject = ChatterID.INSTANCE.fromDatabaseObject(this.userManager.getUserID(), chatter);
        if (this.chatterNameRetriever != null) {
            ChatterNameRetriever chatterNameRetriever = this.chatterNameRetriever;
            Intrinsics.checkNotNull(chatterNameRetriever);
            if (!Intrinsics.areEqual(chatterNameRetriever.getChatterID(), fromDatabaseObject)) {
                if (this.chatterNameRetriever != null) {
                    ChatterNameRetriever chatterNameRetriever2 = this.chatterNameRetriever;
                    Intrinsics.checkNotNull(chatterNameRetriever2);
                    chatterNameRetriever2.dispose();
                }
                this.chatterNameRetriever = new ChatterNameRetriever(fromDatabaseObject, new ChatterNameRetriever.OnChatterNameUpdated() { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.SyncManager$$ExternalSyntheticLambda10
                    @Override // com.lumiyaviewer.lumiya.slproto.users.ChatterNameRetriever.OnChatterNameUpdated
                    public final void onChatterNameUpdated(ChatterNameRetriever chatterNameRetriever3) {
                        SyncManager.resolveChatterName$lambda$3(SyncManager.this, chatterNameRetriever3);
                    }
                }, this.dbExecutor, true);
            }
        } else {
            if (this.chatterNameRetriever != null) {
                ChatterNameRetriever chatterNameRetriever3 = this.chatterNameRetriever;
                Intrinsics.checkNotNull(chatterNameRetriever3);
                chatterNameRetriever3.dispose();
            }
            this.chatterNameRetriever = new ChatterNameRetriever(fromDatabaseObject, new ChatterNameRetriever.OnChatterNameUpdated() { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.SyncManager$$ExternalSyntheticLambda10
                @Override // com.lumiyaviewer.lumiya.slproto.users.ChatterNameRetriever.OnChatterNameUpdated
                public final void onChatterNameUpdated(ChatterNameRetriever chatterNameRetriever4) {
                    SyncManager.resolveChatterName$lambda$3(SyncManager.this, chatterNameRetriever4);
                }
            }, this.dbExecutor, true);
        }
        ChatterNameRetriever chatterNameRetriever4 = this.chatterNameRetriever;
        Intrinsics.checkNotNull(chatterNameRetriever4);
        return chatterNameRetriever4.getResolvedName();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void resolveChatterName$lambda$3(SyncManager this$0, ChatterNameRetriever retriever) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(retriever, "retriever");
        this$0.onChatterNameRetrieved(retriever);
    }

    /* JADX WARN: Code duplicated, block: B:43:0x0155  */
    private final void syncMoreMessages() {
        int i;
        CloudSyncServiceConnection connection;
        Chatter chatter;
        boolean zSendMessage = false;
        if (!this.syncMessageSent.getAndSet(true)) {
            if (this.myNameRetriever == null) {
                this.myNameRetriever = new ChatterNameRetriever(ChatterID.INSTANCE.getUserChatterID(this.userManager.getUserID(), this.userManager.getUserID()), new ChatterNameRetriever.OnChatterNameUpdated() { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.SyncManager$$ExternalSyntheticLambda0
                    @Override // com.lumiyaviewer.lumiya.slproto.users.ChatterNameRetriever.OnChatterNameUpdated
                    public final void onChatterNameUpdated(ChatterNameRetriever chatterNameRetriever) {
                        SyncManager.syncMoreMessages$lambda$4(SyncManager.this, chatterNameRetriever);
                    }
                }, this.dbExecutor, true);
            }
            ChatterNameRetriever chatterNameRetriever = this.myNameRetriever;
            Intrinsics.checkNotNull(chatterNameRetriever);
            String resolvedName = chatterNameRetriever.getResolvedName();
            if (resolvedName != null) {
                Query<ChatMessage> queryForCurrentThread = this.messagesQuery.forCurrentThread();
                queryForCurrentThread.setParameter(0, Long.valueOf(this.lastConfirmedMessageID));
                LazyList<ChatMessage> lazyListListLazy = queryForCurrentThread.listLazy();
                ImmutableList.Builder builder = ImmutableList.builder();
                int i2 = 0;
                long j = 0;
                Throwable thShared = null;
                try {
                    Iterator<ChatMessage> it = lazyListListLazy.iterator();
                    Intrinsics.checkNotNullExpressionValue(it, "iterator(...)");
                    while (true) {
                        try {
                            if (it.hasNext()) {
                                ChatMessage next = it.next();
                                SLChatEvent event = SLChatEvent.INSTANCE.loadFromDatabaseObject(next, this.userManager.getUserID());
                                if (event == null || (chatter = this.chatterDao.load(Long.valueOf(next.getChatterID()))) == null) {
                                    j = j;
                                    it = it;
                                    zSendMessage = zSendMessage;
                                } else {
                                    String chatterName = resolveChatterName(chatter);
                                    if (chatterName != null) {
                                        Iterator<ChatMessage> it2 = it;
                                        zSendMessage = zSendMessage;
                                        try {
                                            LogChatMessage logChatMessage = new LogChatMessage(chatter.getType(), chatter.getUuid(), next.getId().longValue(), chatterName, '[' + this.dateFormat.format(next.getTimestamp()) + "] " + ((Object) event.getPlainTextMessage(this.context, this.userManager, false)));
                                            builder.add(logChatMessage);
                                            try {
                                                j = logChatMessage.messageID;
                                                i2++;
                                                if (i2 < 100) {
                                                    it = it2;
                                                    zSendMessage = zSendMessage;
                                                } else {
                                                    i = i2;
                                                    j = j;
                                                    break;
                                                }
                                            } catch (Throwable th) {
                                                th = th;
                                                lazyListListLazy.close();
                                                throw th;
                                            }
                                        } catch (Throwable th2) {
                                            thShared = th2;
                                        }
                                    }
                                }
                            }
                            i = i2;
                            break;
                        } catch (Throwable th3) {
                            thShared = th3;
                        }
                    }
                    lazyListListLazy.close();
                    if (i != 0) {
                        UUID userID = this.userManager.getUserID();
                        ImmutableList immutableListBuild = builder.build();
                        Intrinsics.checkNotNullExpressionValue(immutableListBuild, "build(...)");
                        LogMessageBatch logMessageBatch = new LogMessageBatch(userID, resolvedName, immutableListBuild, j);
                        CloudSyncServiceConnection connection2 = this.syncServiceConnection.get();
                        if (connection2 != null) {
                            zSendMessage = connection2.sendMessage(MessageType.LogMessageBatch, logMessageBatch);
                        } else {
                            zSendMessage = zSendMessage;
                        }
                    } else {
                        zSendMessage = zSendMessage;
                    }
                    if (!this.flushChatterNames.isEmpty() && (connection = this.syncServiceConnection.get()) != null) {
                        Iterator<String> it3 = this.flushChatterNames.iterator();
                        if (it3.hasNext()) {
                            String next2 = it3.next();
                            it3.remove();
                            connection.sendMessage(MessageType.LogFlushMessages, new LogFlushMessages(this.userManager.getUserID(), resolvedName, next2));
                        }
                    }
                } catch (Throwable th4) {
                    thShared = th4;
                }
            }
            this.syncMessageSent.set(zSendMessage);
        }
        if (this.needsStopSyncing.getAndSet(false)) {
            this.syncingEnabled.set(false);
            CloudSyncServiceConnection connection3 = this.syncServiceConnection.getAndSet(null);
            this.syncMessageSent.set(false);
            if (connection3 != null) {
                connection3.sendMessage(MessageType.LogFlushMessages, new LogFlushMessages(this.userManager.getUserID(), null, null));
                connection3.disconnect();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void syncMoreMessages$lambda$4(SyncManager this$0, ChatterNameRetriever retriever) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(retriever, "retriever");
        this$0.onMyNameRetrieved(retriever);
    }

    public final void flushChatter(final ChatterID chatterID) {
        Intrinsics.checkNotNullParameter(chatterID, "chatterID");
        if (this.syncingEnabled.get()) {
            this.dbExecutor.execute(new Runnable() { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.SyncManager$$ExternalSyntheticLambda8
                @Override // java.lang.Runnable
                public final void run() {
                    SyncManager.flushChatter$lambda$5(SyncManager.this, chatterID);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void flushChatter$lambda$5(SyncManager this$0, ChatterID chatterID) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(chatterID, "$chatterID");
        this$0.flushChatterInternal(chatterID);
    }

    private final void flushChatterInternal(ChatterID chatterID) {
        switch (WhenMappings.$EnumSwitchMapping$0[chatterID.getChatterType().ordinal()]) {
            case 1:
            case 2:
                if (!this.flushChatters.containsKey(chatterID)) {
                    new ChatterNameRetriever(chatterID, new ChatterNameRetriever.OnChatterNameUpdated() { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.SyncManager$$ExternalSyntheticLambda4
                        @Override // com.lumiyaviewer.lumiya.slproto.users.ChatterNameRetriever.OnChatterNameUpdated
                        public final void onChatterNameUpdated(ChatterNameRetriever chatterNameRetriever) {
                            SyncManager.flushChatterInternal$lambda$6(SyncManager.this, chatterNameRetriever);
                        }
                    }, this.dbExecutor, false).subscribe();
                }
                break;
            case 3:
                if (this.flushChatterNames.add(this.localChatName)) {
                    syncMoreMessages();
                }
                break;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void flushChatterInternal$lambda$6(SyncManager this$0, ChatterNameRetriever retriever) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(retriever, "retriever");
        this$0.onFlushChatterNameRetrieved(retriever);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onMessagesFlushed$lambda$7(SyncManager this$0, ImmutableList immutableList) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(immutableList, "$immutableList");
        this$0.processMessagesFlushed(immutableList);
    }

    public final void onMessagesFlushed(final ImmutableList<Long> immutableList) {
        Intrinsics.checkNotNullParameter(immutableList, "immutableList");
        this.dbExecutor.execute(new Runnable() { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.SyncManager$$ExternalSyntheticLambda7
            @Override // java.lang.Runnable
            public final void run() {
                SyncManager.onMessagesFlushed$lambda$7(SyncManager.this, immutableList);
            }
        });
    }

    public final void onMessagesWritten(final long j) {
        this.dbExecutor.execute(new Runnable() { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.SyncManager$$ExternalSyntheticLambda6
            @Override // java.lang.Runnable
            public final void run() {
                SyncManager.onMessagesWritten$lambda$8(SyncManager.this, j);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onMessagesWritten$lambda$8(SyncManager this$0, long $j) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.lastConfirmedMessageID = $j;
        this$0.syncMessageSent.set(false);
        this$0.syncMoreMessages();
    }

    public final void startSyncing(CloudSyncServiceConnection cloudSyncServiceConnection) {
        Intrinsics.checkNotNullParameter(cloudSyncServiceConnection, "cloudSyncServiceConnection");
        this.syncServiceConnection.set(cloudSyncServiceConnection);
        this.syncingEnabled.set(true);
        this.needsStopSyncing.set(false);
        this.dbExecutor.execute(new Runnable() { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.SyncManager$$ExternalSyntheticLambda5
            @Override // java.lang.Runnable
            public final void run() {
                SyncManager.startSyncing$lambda$9(SyncManager.this);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void startSyncing$lambda$9(SyncManager this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.syncMoreMessages();
    }

    public final void stopSyncing() {
        Debug.Printf("SyncManager: requested to stop syncing", new Object[0]);
        this.dbExecutor.execute(new Runnable() { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.SyncManager$$ExternalSyntheticLambda9
            @Override // java.lang.Runnable
            public final void run() {
                SyncManager.stopSyncing$lambda$10(SyncManager.this);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void stopSyncing$lambda$10(SyncManager this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.needsStopSyncing.set(true);
        this$0.syncMoreMessages();
    }

    public final void syncNewMessages() {
        if (this.syncingEnabled.get()) {
            this.dbExecutor.execute(new Runnable() { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.SyncManager$$ExternalSyntheticLambda2
                @Override // java.lang.Runnable
                public final void run() {
                    SyncManager.syncNewMessages$lambda$11(SyncManager.this);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void syncNewMessages$lambda$11(SyncManager this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.syncMoreMessages();
    }
}
