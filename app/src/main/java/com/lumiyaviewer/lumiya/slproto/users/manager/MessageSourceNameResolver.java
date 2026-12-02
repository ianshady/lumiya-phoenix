package com.lumiyaviewer.lumiya.slproto.users.manager;

import com.lumiyaviewer.lumiya.dao.UserName;
import com.lumiyaviewer.lumiya.react.Subscription;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: MessageSourceNameResolver.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000H\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010%\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0010\t\n\u0002\b\u0003\b\u0016\u0018\u00002\u00020\u0001:\u0002\u0017\u0018B\u0017\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006J\u0016\u0010\u0012\u001a\u00020\u00132\u0006\u0010\u0014\u001a\u00020\u00102\u0006\u0010\u0015\u001a\u00020\u0016R\u000e\u0010\u0007\u001a\u00020\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\u0005X\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u0001X\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u000b\u001a\b\u0012\u0004\u0012\u00020\r0\fX\u0082\u0004¢\u0006\u0002\n\u0000R\u001e\u0010\u000e\u001a\u0012\u0012\u0004\u0012\u00020\u0010\u0012\b\u0012\u00060\u0011R\u00020\u00000\u000fX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u0019"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/MessageSourceNameResolver;", "", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "onMessageSourcesResolvedListener", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/MessageSourceNameResolver$OnMessageSourcesResolvedListener;", "(Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;Lcom/lumiyaviewer/lumiya/slproto/users/manager/MessageSourceNameResolver$OnMessageSourcesResolvedListener;)V", "dbExecutor", "Ljava/util/concurrent/Executor;", "listener", "lock", "onUserName", "Lcom/lumiyaviewer/lumiya/react/Subscription$OnData;", "Lcom/lumiyaviewer/lumiya/dao/UserName;", "requestEntryMap", "", "Ljava/util/UUID;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/MessageSourceNameResolver$NameRequestEntry;", "requestResolve", "", "uuid", "l", "", "NameRequestEntry", "OnMessageSourcesResolvedListener", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class MessageSourceNameResolver {
    private Executor dbExecutor;
    private OnMessageSourcesResolvedListener listener;
    private final Object lock;
    private final Subscription.OnData<UserName> onUserName;
    private final Map<UUID, NameRequestEntry> requestEntryMap;
    private UserManager userManager;

    /* JADX INFO: compiled from: MessageSourceNameResolver.kt */
    @Metadata(d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\"\n\u0002\u0010\t\n\u0000\n\u0002\u0018\u0002\n\u0000\bf\u0018\u00002\u00020\u0001J\u001e\u0010\u0002\u001a\u00020\u00032\f\u0010\u0004\u001a\b\u0012\u0004\u0012\u00020\u00060\u00052\u0006\u0010\u0007\u001a\u00020\bH&¨\u0006\t"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/MessageSourceNameResolver$OnMessageSourcesResolvedListener;", "", "onMessageSourcesResolved", "", "set", "", "", "userName", "Lcom/lumiyaviewer/lumiya/dao/UserName;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public interface OnMessageSourcesResolvedListener {
        void onMessageSourcesResolved(Set<Long> set, UserName userName);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onUserName$lambda$1(MessageSourceNameResolver this$0, UserName userName) {
        NameRequestEntry nameRequestEntry;
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(userName, "userName");
        Object hashSet = null;
        synchronized (this$0.lock) {
            UUID uuid = userName.getUuid();
            Intrinsics.checkNotNull(uuid);
            NameRequestEntry entry = this$0.requestEntryMap.get(uuid);
            if (entry != null) {
                Object hashSet2 = new HashSet(entry.getMessageIDs());
                if (userName.isComplete()) {
                    this$0.requestEntryMap.remove(uuid);
                    nameRequestEntry = entry;
                    hashSet = hashSet2;
                } else {
                    nameRequestEntry = null;
                    hashSet = hashSet2;
                }
            } else {
                nameRequestEntry = null;
            }
            Unit unit = Unit.INSTANCE;
        }
        NameRequestEntry resolvedEntry = nameRequestEntry;
        if (resolvedEntry != null) {
            resolvedEntry.unsubscribe();
        }
        Object resolvedSet = hashSet;
        if (resolvedSet != null) {
            OnMessageSourcesResolvedListener onMessageSourcesResolvedListener = this$0.listener;
            if (onMessageSourcesResolvedListener == null) {
                Intrinsics.throwUninitializedPropertyAccessException("listener");
                onMessageSourcesResolvedListener = null;
            }
            onMessageSourcesResolvedListener.onMessageSourcesResolved((Set) resolvedSet, userName);
        }
    }

    /* JADX INFO: compiled from: MessageSourceNameResolver.kt */
    @Metadata(d1 = {"\u00002\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\t\n\u0002\b\u0002\n\u0002\u0010#\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0004\b\u0082\u0004\u0018\u00002\u00020\u0001B\u0017\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006J\u000e\u0010\r\u001a\u00020\u000e2\u0006\u0010\u0004\u001a\u00020\u0005J\f\u0010\u000f\u001a\b\u0012\u0004\u0012\u00020\u00050\bJ\u0006\u0010\u0010\u001a\u00020\u000eJ\u0006\u0010\u0011\u001a\u00020\u000eR\u0014\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\u00050\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u001c\u0010\t\u001a\u0010\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u000b\u0018\u00010\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0012"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/MessageSourceNameResolver$NameRequestEntry;", "", "uuid", "Ljava/util/UUID;", "l", "", "(Lcom/lumiyaviewer/lumiya/slproto/users/manager/MessageSourceNameResolver;Ljava/util/UUID;J)V", "messageDatabaseIDs", "", "subscription", "Lcom/lumiyaviewer/lumiya/react/Subscription;", "Lcom/lumiyaviewer/lumiya/dao/UserName;", "userUUID", "addMessageID", "", "getMessageIDs", "subscribe", "unsubscribe", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private final class NameRequestEntry {
        private final Set<Long> messageDatabaseIDs;
        private Subscription<UUID, UserName> subscription;
        final /* synthetic */ MessageSourceNameResolver this$0;
        private final UUID userUUID;

        public NameRequestEntry(MessageSourceNameResolver this$0, UUID uuid, long l) {
            Intrinsics.checkNotNullParameter(uuid, "uuid");
            this.this$0 = this$0;
            this.messageDatabaseIDs = new HashSet();
            this.userUUID = uuid;
            this.messageDatabaseIDs.add(Long.valueOf(l));
        }

        public final void addMessageID(long l) {
            this.messageDatabaseIDs.add(Long.valueOf(l));
        }

        public final Set<Long> getMessageIDs() {
            return this.messageDatabaseIDs;
        }

        public final void subscribe() {
            this.subscription = this.this$0.userManager.getUserNames().subscribe(this.userUUID, this.this$0.dbExecutor, this.this$0.onUserName);
        }

        public final void unsubscribe() {
            Subscription<UUID, UserName> subscription = this.subscription;
            if (subscription != null) {
                subscription.unsubscribe();
            }
            this.subscription = null;
        }
    }

    public MessageSourceNameResolver(UserManager userManager, OnMessageSourcesResolvedListener onMessageSourcesResolvedListener) {
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        Intrinsics.checkNotNullParameter(onMessageSourcesResolvedListener, "onMessageSourcesResolvedListener");
        this.lock = new Object();
        this.requestEntryMap = new ConcurrentHashMap();
        this.onUserName = new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.MessageSourceNameResolver$$ExternalSyntheticLambda0
            @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
            public final void onData(Object obj) {
                MessageSourceNameResolver.onUserName$lambda$1(MessageSourceNameResolver.this, (UserName) obj);
            }
        };
        this.userManager = userManager;
        this.listener = onMessageSourcesResolvedListener;
        this.dbExecutor = userManager.getDatabaseExecutor();
    }

    public final void requestResolve(UUID uuid, long l) {
        NameRequestEntry nameRequestEntry;
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        boolean z = false;
        synchronized (this.lock) {
            NameRequestEntry entry = this.requestEntryMap.get(uuid);
            if (entry == null) {
                NameRequestEntry newEntry = new NameRequestEntry(this, uuid, l);
                nameRequestEntry = newEntry;
                z = true;
                this.requestEntryMap.put(uuid, newEntry);
            } else {
                entry.addMessageID(l);
                nameRequestEntry = entry;
            }
            Unit unit = Unit.INSTANCE;
        }
        if (z) {
            nameRequestEntry.subscribe();
        }
    }
}
