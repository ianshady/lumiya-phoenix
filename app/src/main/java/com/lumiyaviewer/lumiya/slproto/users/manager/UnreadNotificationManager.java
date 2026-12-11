package com.lumiyaviewer.lumiya.slproto.users.manager;

import android.content.Intent;
import android.content.SharedPreferences;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.UnmodifiableIterator;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.GlobalOptions;
import com.lumiyaviewer.lumiya.LumiyaApp;
import com.lumiyaviewer.lumiya.dao.ChatMessage;
import com.lumiyaviewer.lumiya.dao.ChatMessageDao;
import com.lumiyaviewer.lumiya.dao.Chatter;
import com.lumiyaviewer.lumiya.dao.ChatterDao;
import com.lumiyaviewer.lumiya.dao.DaoSession;
import com.lumiyaviewer.lumiya.eventbus.EventBus;
import com.lumiyaviewer.lumiya.eventbus.EventHandler;
import com.lumiyaviewer.lumiya.react.SimpleRequestHandler;
import com.lumiyaviewer.lumiya.react.Subscribable;
import com.lumiyaviewer.lumiya.react.SubscriptionPool;
import com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.ChatterNameRetriever;
import com.lumiyaviewer.lumiya.ui.notify.NotificationChannels;
import com.lumiyaviewer.lumiya.ui.settings.NotificationType;
import de.greenrobot.dao.query.QueryBuilder;
import de.greenrobot.dao.query.WhereCondition;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: UnreadNotificationManager.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000®\u0001\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010%\n\u0002\u0010\t\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\u0010\u000b\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0005\b\u0016\u0018\u0000 E2\u00020\u0001:\u0002EFB\u0017\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006J\u000e\u0010+\u001a\u00020,2\u0006\u0010-\u001a\u00020.J\u0018\u0010/\u001a\u0004\u0018\u0001002\u0006\u00101\u001a\u00020\u00102\u0006\u00102\u001a\u000200J\u000e\u00103\u001a\u00020,2\u0006\u0010-\u001a\u00020.J\u0010\u00104\u001a\u00020,2\b\u0010\u001c\u001a\u0004\u0018\u00010\u001eJ\b\u00105\u001a\u00020%H\u0002J\u0012\u00106\u001a\u000e\u0012\u0004\u0012\u00020$\u0012\u0004\u0012\u00020%07J\u0010\u00108\u001a\u00020,2\u0006\u00109\u001a\u00020\u000eH\u0016J\u0010\u0010:\u001a\u00020,2\u0006\u0010;\u001a\u00020<H\u0007J\u0010\u0010=\u001a\u00020,2\u0006\u0010>\u001a\u00020\u0012H\u0002J\u0010\u0010?\u001a\u00020,2\b\u0010\u001c\u001a\u0004\u0018\u00010\u001eJ\u0010\u0010@\u001a\u00020,2\u0006\u0010A\u001a\u00020BH\u0002J\u0006\u0010C\u001a\u00020,J\u0006\u0010D\u001a\u00020,R\u000e\u0010\u0007\u001a\u00020\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\u000b\u001a\u000e\u0012\u0004\u0012\u00020\r\u0012\u0004\u0012\u00020\u000e0\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\u0010X\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\u0011\u001a\u000e\u0012\u0004\u0012\u00020\r\u0012\u0004\u0012\u00020\u00120\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0013\u001a\u00020\u0014X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0015\u001a\u00020\u0016X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0017\u001a\u00020\u0018X\u0082\u000e¢\u0006\u0002\n\u0000R\u0016\u0010\u0019\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\u001b0\u001aX\u0082\u000e¢\u0006\u0002\n\u0000R\u0016\u0010\u001c\u001a\n\u0012\u0004\u0012\u00020\u001e\u0018\u00010\u001dX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001f\u001a\u00020\u0014X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010 \u001a\u00020\u0018X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010!\u001a\u00020\u0018X\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\"\u001a\u000e\u0012\u0004\u0012\u00020$\u0012\u0004\u0012\u00020%0#X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010&\u001a\u00020'X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010(\u001a\u00020)X\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010*\u001a\u00020'X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006G"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/UnreadNotificationManager;", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterNameRetriever$OnChatterNameUpdated;", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "daoSession", "Lcom/lumiyaviewer/lumiya/dao/DaoSession;", "(Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;Lcom/lumiyaviewer/lumiya/dao/DaoSession;)V", "chatMessageDao", "Lcom/lumiyaviewer/lumiya/dao/ChatMessageDao;", "chatterDao", "Lcom/lumiyaviewer/lumiya/dao/ChatterDao;", "chatterSources", "", "", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterNameRetriever;", "emptyNotification", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UnreadNotificationInfo;", "freshMessageCounts", "", "freshMessageCountsLock", "", "lastFreshMessageNotification", "Ljava/util/concurrent/atomic/AtomicLong;", "maskEnabled", "Ljava/util/concurrent/atomic/AtomicInteger;", "mostImportantNotificationType", "Ljava/util/concurrent/atomic/AtomicReference;", "Lcom/lumiyaviewer/lumiya/ui/settings/NotificationType;", "notifyCapture", "Ljava/lang/ref/WeakReference;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UnreadNotificationManager$NotifyCapture;", "notifyCaptureLock", "totalSourcesCount", "totalUnreadCount", "unreadNotificationInfoPool", "Lcom/lumiyaviewer/lumiya/react/SubscriptionPool;", "", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UnreadNotifications;", "updateChatterDataRunnable", "Ljava/lang/Runnable;", "updateExecutor", "Ljava/util/concurrent/Executor;", "updateNotificationDataRunnable", "addFreshMessage", "", "chatter", "Lcom/lumiyaviewer/lumiya/dao/Chatter;", "captureNotify", "Landroid/content/Intent;", "unreadNotificationInfo", "intent", "clearFreshMessages", "clearNotifyCapture", "getUnreadNotification", "getUnreadNotifications", "Lcom/lumiyaviewer/lumiya/react/Subscribable;", "onChatterNameUpdated", "chatterNameRetriever", "onGlobalPreferencesChanged", "globalOptionsChangedEvent", "Lcom/lumiyaviewer/lumiya/GlobalOptions$GlobalOptionsChangedEvent;", "setEnabledMask", "enabledMask", "setNotifyCapture", "updateTypesFromPreferences", "sharedPreferences", "Landroid/content/SharedPreferences;", "updateUnreadChatterData", "updateUnreadNotifications", "Companion", "NotifyCapture", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class UnreadNotificationManager implements ChatterNameRetriever.OnChatterNameUpdated {
    private static final long FRESH_MESSAGES_NOTIFICATION_INTERVAL = 3000;
    private static final int MASK_ENABLED_ALL = 7;
    private static final int MASK_ENABLED_GROUP = 2;
    private static final int MASK_ENABLED_IM = 4;
    private static final int MASK_ENABLED_LOCAL = 1;
    private static final int MAX_CHATTERS_PER_NOTIFICATION = 3;
    private static final int MAX_MESSAGES_PER_NOTIFICATION = 3;
    public static final boolean unreadNotificationKey = false;
    private ChatMessageDao chatMessageDao;
    private ChatterDao chatterDao;
    private Map<Long, ChatterNameRetriever> chatterSources;
    private UnreadNotificationInfo emptyNotification;
    private Map<Long, Integer> freshMessageCounts;
    private Object freshMessageCountsLock;
    private AtomicLong lastFreshMessageNotification;
    private AtomicInteger maskEnabled;
    private AtomicReference<NotificationType> mostImportantNotificationType;
    private WeakReference<NotifyCapture> notifyCapture;
    private Object notifyCaptureLock;
    private AtomicInteger totalSourcesCount;
    private AtomicInteger totalUnreadCount;
    private SubscriptionPool<Boolean, UnreadNotifications> unreadNotificationInfoPool;
    private Runnable updateChatterDataRunnable;
    private Executor updateExecutor;
    private Runnable updateNotificationDataRunnable;
    private UserManager userManager;

    /* JADX INFO: compiled from: UnreadNotificationManager.kt */
    @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\bf\u0018\u00002\u00020\u0001J\u001a\u0010\u0002\u001a\u0004\u0018\u00010\u00032\u0006\u0010\u0004\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u0003H&¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/UnreadNotificationManager$NotifyCapture;", "", "onGetNotifyCaptureIntent", "Landroid/content/Intent;", "unreadNotificationInfo", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UnreadNotificationInfo;", "intent", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public interface NotifyCapture {
        Intent onGetNotifyCaptureIntent(UnreadNotificationInfo unreadNotificationInfo, Intent intent);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void updateChatterDataRunnable$lambda$0(UnreadNotificationManager this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.updateUnreadChatterData();
        Executor executor = this$0.updateExecutor;
        if (executor == null) {
            Intrinsics.throwUninitializedPropertyAccessException("updateExecutor");
            executor = null;
        }
        executor.execute(this$0.updateNotificationDataRunnable);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void updateNotificationDataRunnable$lambda$1(UnreadNotificationManager this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.unreadNotificationInfoPool.onResultData(Boolean.valueOf(unreadNotificationKey), this$0.getUnreadNotification());
    }

    public UnreadNotificationManager(UserManager userManager, DaoSession daoSession) {
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        Intrinsics.checkNotNullParameter(daoSession, "daoSession");
        this.chatterSources = new ConcurrentHashMap(4, 0.75f, 2);
        this.maskEnabled = new AtomicInteger(7);
        this.totalUnreadCount = new AtomicInteger(0);
        this.totalSourcesCount = new AtomicInteger(0);
        this.mostImportantNotificationType = new AtomicReference<>();
        this.freshMessageCounts = new HashMap();
        this.freshMessageCountsLock = new Object();
        this.lastFreshMessageNotification = new AtomicLong(0L);
        this.notifyCaptureLock = new Object();
        this.updateChatterDataRunnable = new Runnable() { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.UnreadNotificationManager$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                UnreadNotificationManager.updateChatterDataRunnable$lambda$0(UnreadNotificationManager.this);
            }
        };
        this.updateNotificationDataRunnable = new Runnable() { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.UnreadNotificationManager$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                UnreadNotificationManager.updateNotificationDataRunnable$lambda$1(UnreadNotificationManager.this);
            }
        };
        this.unreadNotificationInfoPool = new SubscriptionPool<>(null, 1, null);
        this.userManager = userManager;
        this.chatterDao = daoSession.getChatterDao();
        this.chatMessageDao = daoSession.getChatMessageDao();
        this.updateExecutor = userManager.getDatabaseRunOnceExecutor();
        this.emptyNotification = UnreadNotificationInfo.INSTANCE.create(userManager.getUserID(), 0, null, null, 0, null, null, UnreadNotificationInfo.ObjectPopupNotification.INSTANCE.create(0, 0, null));
        this.unreadNotificationInfoPool.attachRequestHandler(new SimpleRequestHandler<Boolean>() { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.UnreadNotificationManager.1
            @Override // com.lumiyaviewer.lumiya.react.RequestHandler
            public void onRequest(Boolean key) {
                Executor executor = UnreadNotificationManager.this.updateExecutor;
                if (executor == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("updateExecutor");
                    executor = null;
                }
                executor.execute(UnreadNotificationManager.this.updateChatterDataRunnable);
            }
        });
        updateTypesFromPreferences(LumiyaApp.INSTANCE.getDefaultSharedPreferences());
        EventBus.INSTANCE.getInstance().subscribe(this);
    }

    private final UnreadNotifications getUnreadNotification() {
        ImmutableMap.Builder builder;
        NotificationType notificationType4;
        boolean z;
        int i;
        UnmodifiableIterator<NotificationType> unmodifiableIterator;
        Iterator<Map.Entry<Long, ChatterNameRetriever>> it;
        Chatter load;
        int intValue;
        boolean z2 = System.currentTimeMillis() >= this.lastFreshMessageNotification.get() + FRESH_MESSAGES_NOTIFICATION_INTERVAL;
        ImmutableMap.Builder builder2 = ImmutableMap.builder();
        UnmodifiableIterator<NotificationType> it2 = NotificationType.VALUES.iterator();
        while (it2.hasNext()) {
            NotificationType notificationType5 = it2.next();
            int totalUnread = 0;
            int freshCount = 0;
            NotificationType mostImportantType = null;
            NotificationType mostImportantFreshType = null;
            Long singleFreshId = null;
            boolean multipleFresh = false;
            ArrayList arrayList = null;
            UnreadNotificationInfo.UnreadMessageSource singleFreshSource = null;
            if (this.chatterSources.isEmpty()) {
                it2 = it2;
                builder = builder2;
                notificationType4 = notificationType5;
                z = false;
            } else {
                HashMap hashMap = new HashMap();
                Iterator<Map.Entry<Long, ChatterNameRetriever>> it3 = this.chatterSources.entrySet().iterator();
                while (it3.hasNext()) {
                    Map.Entry<Long, ChatterNameRetriever> next = it3.next();
                    ChatterNameRetriever chatterNameRetriever = next.getValue();
                    ChatterID chatterID = chatterNameRetriever.getChatterID();
                    Intrinsics.checkNotNull(chatterID);
                    NotificationType notificationType7 = chatterID.getChatterType().getNotificationType();
                    if (notificationType7 != notificationType5) {
                        unmodifiableIterator = it2;
                        it = it3;
                    } else {
                        unmodifiableIterator = it2;
                        it = it3;
                        if ((chatterID.getChatterType() == ChatterID.ChatterType.Local || chatterNameRetriever.getResolvedName() != null) && (load = this.chatterDao.load(next.getKey())) != null) {
                            ArrayList arrayList2 = arrayList;
                            int unreadCount = load.getUnreadCount();
                            int totalUnread2 = totalUnread + unreadCount;
                            Long id = load.getId();
                            Intrinsics.checkNotNull(id);
                            UnreadNotificationInfo.UnreadMessageSource singleFreshSource2 = singleFreshSource;
                            ImmutableMap.Builder builder3 = builder2;
                            NotificationType notificationType6 = notificationType5;
                            HashMap hashMap2 = hashMap;
                            hashMap.put(id, UnreadNotificationInfo.UnreadMessageSource.INSTANCE.create(chatterID, chatterNameRetriever.getResolvedName(), null, unreadCount));
                            if (mostImportantType == null || notificationType7.compareTo(mostImportantType) > 0) {
                                mostImportantType = notificationType7;
                            }
                            if (!z2) {
                                it2 = unmodifiableIterator;
                                it3 = it;
                                arrayList = arrayList2;
                                totalUnread = totalUnread2;
                                singleFreshSource = singleFreshSource2;
                                builder2 = builder3;
                                notificationType5 = notificationType6;
                                hashMap = hashMap2;
                            } else {
                                synchronized (this.freshMessageCountsLock) {
                                    Map<Long, Integer> map = this.freshMessageCounts;
                                    Long id2 = load.getId();
                                    Intrinsics.checkNotNull(id2);
                                    Integer numRemove = map.remove(id2);
                                    intValue = numRemove != null ? numRemove.intValue() : 0;
                                    Unit unit = Unit.INSTANCE;
                                }
                                freshCount += intValue;
                                if (intValue == 0) {
                                    it2 = unmodifiableIterator;
                                    it3 = it;
                                    arrayList = arrayList2;
                                    totalUnread = totalUnread2;
                                    singleFreshSource = singleFreshSource2;
                                    builder2 = builder3;
                                    notificationType5 = notificationType6;
                                    hashMap = hashMap2;
                                } else {
                                    if (singleFreshId == null && !multipleFresh) {
                                        singleFreshId = load.getId();
                                    } else if (singleFreshId != null) {
                                        singleFreshId = null;
                                        multipleFresh = true;
                                    }
                                    if (mostImportantFreshType == null || notificationType7.compareTo(mostImportantFreshType) > 0) {
                                        mostImportantFreshType = notificationType7;
                                        it2 = unmodifiableIterator;
                                        it3 = it;
                                        arrayList = arrayList2;
                                        totalUnread = totalUnread2;
                                        singleFreshSource = singleFreshSource2;
                                        builder2 = builder3;
                                        notificationType5 = notificationType6;
                                        hashMap = hashMap2;
                                    } else {
                                        it2 = unmodifiableIterator;
                                        it3 = it;
                                        arrayList = arrayList2;
                                        totalUnread = totalUnread2;
                                        singleFreshSource = singleFreshSource2;
                                        builder2 = builder3;
                                        notificationType5 = notificationType6;
                                        hashMap = hashMap2;
                                    }
                                }
                            }
                        }
                    }
                    it2 = unmodifiableIterator;
                    it3 = it;
                    arrayList = arrayList;
                    singleFreshSource = singleFreshSource;
                    builder2 = builder2;
                    notificationType5 = notificationType5;
                    hashMap = hashMap;
                }
                it2 = it2;
                builder = builder2;
                notificationType4 = notificationType5;
                UnreadNotificationInfo.UnreadMessageSource singleFreshSource3 = singleFreshSource;
                HashMap hashMap3 = hashMap;
                if (hashMap3.size() <= 1) {
                    i = 3;
                } else {
                    i = 1;
                }
                int maxMessages = i;
                ArrayList arrayList3 = new ArrayList(hashMap3.size());
                Iterator it4 = hashMap3.entrySet().iterator();
                singleFreshSource = singleFreshSource3;
                while (it4.hasNext()) {
                    Map.Entry entry2 = (Map.Entry) it4.next();
                    LinkedList linkedList = new LinkedList();
                    int unreadMessagesCount = ((UnreadNotificationInfo.UnreadMessageSource) entry2.getValue()).getUnreadMessagesCount();
                    if (unreadMessagesCount > maxMessages) {
                        unreadMessagesCount = maxMessages;
                    }
                    int maxMessages2 = maxMessages;
                    Iterator it5 = it4;
                    int totalUnread3 = totalUnread;
                    List<ChatMessage> list = this.chatMessageDao.queryBuilder().where(ChatMessageDao.Properties.ChatterID.eq(entry2.getKey()), new WhereCondition[0]).orderDesc(ChatMessageDao.Properties.Id).limit(unreadMessagesCount).list();
                    for (ChatMessage message : list) {
                        list = list;
                        SLChatEvent loadFromDatabaseObject = SLChatEvent.INSTANCE.loadFromDatabaseObject(message, this.userManager.getUserID());
                        if (loadFromDatabaseObject != null) {
                            linkedList.add(0, loadFromDatabaseObject);
                        }
                    }
                    UnreadNotificationInfo.UnreadMessageSource withMessages = ((UnreadNotificationInfo.UnreadMessageSource) entry2.getValue()).withMessages(linkedList);
                    if (singleFreshId != null && Intrinsics.areEqual(entry2.getKey(), singleFreshId)) {
                        singleFreshSource = withMessages;
                    }
                    arrayList3.add(withMessages);
                    maxMessages = maxMessages2;
                    it4 = it5;
                    totalUnread = totalUnread3;
                }
                z = false;
                arrayList = arrayList3;
            }
            UnreadNotificationInfo.ObjectPopupNotification notification = this.userManager.getObjectPopupsManager().getNotification(z2);
            if (z2 && (freshCount != 0 || notification.getFreshObjectPopupsCount() != 0)) {
                this.lastFreshMessageNotification.set(System.currentTimeMillis());
            }
            boolean hasSources = (arrayList == null || arrayList.isEmpty()) ? z : true;
            if (totalUnread == 0 && hasSources && freshCount == 0 && notification.isEmpty()) {
                builder2 = builder;
            } else {
                builder2 = builder;
                builder2.put(notificationType4, UnreadNotificationInfo.INSTANCE.create(this.userManager.getUserID(), totalUnread, arrayList, mostImportantType, freshCount, mostImportantFreshType, singleFreshSource, notification));
            }
        }
        UnreadNotifications.Companion companion = UnreadNotifications.INSTANCE;
        UUID userID = this.userManager.getUserID();
        ImmutableMap<NotificationType, UnreadNotificationInfo> immutableMapBuild = builder2.build();
        Intrinsics.checkNotNullExpressionValue(immutableMapBuild, "build(...)");
        return companion.create(userID, immutableMapBuild);
    }

    private final void setEnabledMask(int enabledMask) {
        if (this.maskEnabled.getAndSet(enabledMask) != enabledMask) {
            updateUnreadNotifications();
        }
    }

    private final void updateTypesFromPreferences(SharedPreferences sharedPreferences) {
        int i;
        int i2;
        if (NotificationChannels.INSTANCE.getInstance().areNotificationsSystemControlled()) {
            i2 = 7;
        } else {
            if (sharedPreferences.getBoolean(NotificationType.LocalChat.getEnableKey(), true)) {
                i = 1;
            } else {
                i = 0;
            }
            i2 = i;
            if (sharedPreferences.getBoolean(NotificationType.Group.getEnableKey(), true)) {
                i2 |= 2;
            }
            if (sharedPreferences.getBoolean(NotificationType.Private.getEnableKey(), true)) {
                i2 |= 4;
            }
        }
        setEnabledMask(i2);
    }

    public final void updateUnreadChatterData() {
        int i = this.maskEnabled.get();
        if (i == 0) {
            this.totalUnreadCount.set(0);
            this.totalSourcesCount.set(0);
            Iterator<Map.Entry<Long, ChatterNameRetriever>> it = this.chatterSources.entrySet().iterator();
            while (it.hasNext()) {
                it.next().getValue().dispose();
                it.remove();
            }
            this.mostImportantNotificationType.set(null);
            return;
        }
        QueryBuilder<Chatter> queryBuilderWhere = this.chatterDao.queryBuilder().where(ChatterDao.Properties.UnreadCount.gt(0), ChatterDao.Properties.Muted.notEq(true));
        int i2 = 3;
        if (i != 7) {
            ArrayList arrayList = new ArrayList(3);
            if ((i & 1) != 0) {
                arrayList.add(Integer.valueOf(ChatterID.ChatterType.Local.ordinal()));
            }
            if ((i & 2) != 0) {
                arrayList.add(Integer.valueOf(ChatterID.ChatterType.Group.ordinal()));
                // BUILD 9.8-diag: conference notifications ride the
                // group settings, like ChatterType.Conference's
                // NotificationType.Group.
                arrayList.add(Integer.valueOf(ChatterID.ChatterType.Conference.ordinal()));
            }
            if ((i & 4) != 0) {
                arrayList.add(Integer.valueOf(ChatterID.ChatterType.User.ordinal()));
            }
            queryBuilderWhere = queryBuilderWhere.where(ChatterDao.Properties.Type.in(arrayList), new WhereCondition[0]);
        }
        HashSet hashSet = null;
        int i3 = 0;
        int i4 = 0;
        NotificationType notificationType = null;
        for (Chatter chatter : queryBuilderWhere.orderDesc(ChatterDao.Properties.LastMessageID).listLazy()) {
            ChatterID.Companion companion = ChatterID.INSTANCE;
            UUID userID = this.userManager.getUserID();
            Intrinsics.checkNotNull(chatter);
            ChatterID fromDatabaseObject = companion.fromDatabaseObject(userID, chatter);
            if (fromDatabaseObject != null) {
                if (hashSet == null) {
                    hashSet = new HashSet();
                }
                if (hashSet.size() < i2) {
                    Long id = chatter.getId();
                    Intrinsics.checkNotNull(id);
                    hashSet.add(id);
                    if (!this.chatterSources.containsKey(chatter.getId())) {
                        Map<Long, ChatterNameRetriever> map = this.chatterSources;
                        Long id2 = chatter.getId();
                        Intrinsics.checkNotNull(id2);
                        map.put(id2, new ChatterNameRetriever(fromDatabaseObject, this, null, false, 8, null));
                    }
                }
                NotificationType notificationType2 = fromDatabaseObject.getChatterType().getNotificationType();
                if (notificationType == null || notificationType2.compareTo(notificationType) > 0) {
                    notificationType = notificationType2;
                }
                i4 += chatter.getUnreadCount();
                i3++;
                i = i;
                i2 = 3;
            } else {
                i2 = 3;
            }
        }
        this.totalUnreadCount.set(i4);
        this.totalSourcesCount.set(i3);
        this.mostImportantNotificationType.set(notificationType);
        Iterator<Map.Entry<Long, ChatterNameRetriever>> it2 = this.chatterSources.entrySet().iterator();
        while (it2.hasNext()) {
            Map.Entry<Long, ChatterNameRetriever> next = it2.next();
            if (hashSet == null || !hashSet.contains(next.getKey())) {
                next.getValue().dispose();
                it2.remove();
            }
        }
    }

    public final void addFreshMessage(Chatter chatter) {
        ChatterID.ChatterType chatterType;
        Intrinsics.checkNotNullParameter(chatter, "chatter");
        boolean z = true;
        Long id = chatter.getId();
        if (id != null) {
            int i = this.maskEnabled.get();
            if (i == 0) {
                z = false;
            } else if (i != 7 && (((chatterType = ChatterID.ChatterType.VALUES[chatter.getType()]) != ChatterID.ChatterType.User || (i & 4) == 0) && (((chatterType != ChatterID.ChatterType.Group && chatterType != ChatterID.ChatterType.Conference) || (i & 2) == 0) && (chatterType != ChatterID.ChatterType.Local || (i & 1) == 0)))) {
                z = false;
            }
            if (!z) {
                synchronized (this.freshMessageCountsLock) {
                    this.freshMessageCounts.remove(id);
                }
            } else {
                synchronized (this.freshMessageCountsLock) {
                    Integer num = this.freshMessageCounts.get(id);
                    this.freshMessageCounts.put(id, Integer.valueOf((num != null ? num.intValue() : 0) + 1));
                    Unit unit = Unit.INSTANCE;
                }
            }
        }
    }

    public final Intent captureNotify(UnreadNotificationInfo unreadNotificationInfo, Intent intent) {
        NotifyCapture notifyCapture;
        NotifyCapture notifyCapture2;
        Intrinsics.checkNotNullParameter(unreadNotificationInfo, "unreadNotificationInfo");
        Intrinsics.checkNotNullParameter(intent, "intent");
        synchronized (this.notifyCaptureLock) {
            if (this.notifyCapture != null) {
                WeakReference<NotifyCapture> weakReference = this.notifyCapture;
                Intrinsics.checkNotNull(weakReference);
                notifyCapture = weakReference.get();
            } else {
                notifyCapture = null;
            }
            notifyCapture2 = notifyCapture;
            Unit unit = Unit.INSTANCE;
        }
        Debug.Printf("NotifyCapture: capture = %s", notifyCapture2);
        if (notifyCapture2 != null) {
            return notifyCapture2.onGetNotifyCaptureIntent(unreadNotificationInfo, intent);
        }
        return null;
    }

    public final void clearFreshMessages(Chatter chatter) {
        Intrinsics.checkNotNullParameter(chatter, "chatter");
        Long id = chatter.getId();
        if (id != null) {
            synchronized (this.freshMessageCountsLock) {
                this.freshMessageCounts.remove(id);
            }
        }
    }

    public final void clearNotifyCapture(NotifyCapture notifyCapture) {
        synchronized (this.notifyCaptureLock) {
            if (this.notifyCapture != null) {
                WeakReference<NotifyCapture> weakReference = this.notifyCapture;
                Intrinsics.checkNotNull(weakReference);
                if (Intrinsics.areEqual(weakReference.get(), notifyCapture)) {
                    this.notifyCapture = null;
                    updateUnreadNotifications();
                }
            }
            Unit unit = Unit.INSTANCE;
        }
    }

    public final Subscribable<Boolean, UnreadNotifications> getUnreadNotifications() {
        return this.unreadNotificationInfoPool;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.users.ChatterNameRetriever.OnChatterNameUpdated
    public void onChatterNameUpdated(ChatterNameRetriever chatterNameRetriever) {
        Intrinsics.checkNotNullParameter(chatterNameRetriever, "chatterNameRetriever");
        Executor executor = this.updateExecutor;
        if (executor == null) {
            Intrinsics.throwUninitializedPropertyAccessException("updateExecutor");
            executor = null;
        }
        executor.execute(this.updateNotificationDataRunnable);
    }

    @EventHandler
    public final void onGlobalPreferencesChanged(GlobalOptions.GlobalOptionsChangedEvent globalOptionsChangedEvent) {
        Intrinsics.checkNotNullParameter(globalOptionsChangedEvent, "globalOptionsChangedEvent");
        updateTypesFromPreferences(globalOptionsChangedEvent.preferences);
    }

    public final void setNotifyCapture(NotifyCapture notifyCapture) {
        synchronized (this.notifyCaptureLock) {
            this.notifyCapture = new WeakReference<>(notifyCapture);
            updateUnreadNotifications();
            Unit unit = Unit.INSTANCE;
        }
    }

    public final void updateUnreadNotifications() {
        this.unreadNotificationInfoPool.requestUpdate(Boolean.valueOf(unreadNotificationKey));
    }
}
