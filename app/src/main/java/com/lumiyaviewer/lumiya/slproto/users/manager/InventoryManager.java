package com.lumiyaviewer.lumiya.slproto.users.manager;

import com.google.common.base.Objects;
import com.google.common.base.Predicate;
import com.google.common.base.Strings;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.orm.DBObject;
import com.lumiyaviewer.lumiya.orm.InventoryDB;
import com.lumiyaviewer.lumiya.orm.InventoryDBManager;
import com.lumiyaviewer.lumiya.orm.InventoryEntryList;
import com.lumiyaviewer.lumiya.orm.InventoryQuery;
import com.lumiyaviewer.lumiya.react.AsyncRequestHandler;
import com.lumiyaviewer.lumiya.react.DisposeHandler;
import com.lumiyaviewer.lumiya.react.OpportunisticExecutor;
import com.lumiyaviewer.lumiya.react.Refreshable;
import com.lumiyaviewer.lumiya.react.RequestHandler;
import com.lumiyaviewer.lumiya.react.RequestProcessor;
import com.lumiyaviewer.lumiya.react.RequestSource;
import com.lumiyaviewer.lumiya.react.Subscribable;
import com.lumiyaviewer.lumiya.react.Subscription;
import com.lumiyaviewer.lumiya.react.SubscriptionPool;
import com.lumiyaviewer.lumiya.react.SubscriptionSingleDataPool;
import com.lumiyaviewer.lumiya.react.SubscriptionSingleKey;
import com.lumiyaviewer.lumiya.react.UnsubscribableOne;
import com.lumiyaviewer.lumiya.slproto.inventory.SLInventoryEntry;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicReference;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: InventoryManager.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000~\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u000e\b\u0016\u0018\u0000 42\u00020\u0001:\u0003456B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u0010\u0010\u001e\u001a\u00020\u001f2\b\u0010 \u001a\u0004\u0018\u00010\u0007J\u0012\u0010!\u001a\u000e\u0012\u0004\u0012\u00020\u001c\u0012\u0004\u0012\u00020\u00070\"J\u0006\u0010#\u001a\u00020\u0015J\u0006\u0010$\u001a\u00020%J\u0012\u0010&\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u000f0\"J\u0012\u0010'\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u00110\"J\u0012\u0010(\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u00110)J\u0012\u0010*\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u000f0)J\u0012\u0010+\u001a\u000e\u0012\u0004\u0012\u00020\f\u0012\u0004\u0012\u00020\r0\"J\b\u0010,\u001a\u0004\u0018\u00010\u0003J\u0012\u0010-\u001a\u000e\u0012\u0004\u0012\u00020\u001c\u0012\u0004\u0012\u00020\u00110\"J\u0012\u0010.\u001a\u000e\u0012\u0004\u0012\u00020\u001c\u0012\u0004\u0012\u00020\u00110)J\u0012\u0010/\u001a\u000e\u0012\u0004\u0012\u00020\u001c\u0012\u0004\u0012\u00020\u00110\u000bJ\u000e\u00100\u001a\u00020\u001f2\u0006\u0010\u0002\u001a\u00020\u0003J\u0010\u00101\u001a\u00020\u001f2\b\u0010\u0002\u001a\u0004\u0018\u00010\u0003J\u0010\u00102\u001a\u00020\u001f2\b\u0010\u0002\u001a\u0004\u0018\u00010\u0003J\b\u00103\u001a\u00020\u001fH\u0002R\u0014\u0010\u0005\u001a\b\u0012\u0004\u0012\u00020\u00070\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u0016\u0010\b\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\u00030\tX\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\n\u001a\u000e\u0012\u0004\u0012\u00020\f\u0012\u0004\u0012\u00020\r0\u000bX\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u000e\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u000f0\u000bX\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u0010\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u00110\u000bX\u0082\u0004¢\u0006\u0002\n\u0000R \u0010\u0012\u001a\u0014\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u000f\u0012\u0004\u0012\u00020\u000f0\u0013X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0014\u001a\u00020\u0015X\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010\u0016\u001a\u00020\u0017X\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u0018\u001a\b\u0012\u0004\u0012\u00020\f0\u0019X\u0082\u0004¢\u0006\u0002\n\u0000R\u0016\u0010\u001a\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\u00030\tX\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u001b\u001a\u000e\u0012\u0004\u0012\u00020\u001c\u0012\u0004\u0012\u00020\u00110\u000bX\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u001d\u001a\u000e\u0012\u0004\u0012\u00020\u001c\u0012\u0004\u0012\u00020\u00110\u000bX\u0082\u0004¢\u0006\u0002\n\u0000¨\u00067"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/InventoryManager;", "", "uuid", "Ljava/util/UUID;", "(Ljava/util/UUID;)V", "clipboardPool", "Lcom/lumiyaviewer/lumiya/react/SubscriptionSingleDataPool;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/InventoryManager$InventoryClipboardEntry;", "currentSessionID", "Ljava/util/concurrent/atomic/AtomicReference;", "entryListPool", "Lcom/lumiyaviewer/lumiya/react/SubscriptionPool;", "Lcom/lumiyaviewer/lumiya/orm/InventoryQuery;", "Lcom/lumiyaviewer/lumiya/orm/InventoryEntryList;", "folderEntryPool", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryEntry;", "folderLoadingPool", "", "folderRequestProcessor", "Lcom/lumiyaviewer/lumiya/react/RequestProcessor;", "inventoryDB", "Lcom/lumiyaviewer/lumiya/orm/InventoryDB;", "inventoryDbExecutor", "Lcom/lumiyaviewer/lumiya/react/OpportunisticExecutor;", "queryRequestHandler", "Lcom/lumiyaviewer/lumiya/react/RequestHandler;", "rootFolderID", "searchProcessPool", "Lcom/lumiyaviewer/lumiya/react/SubscriptionSingleKey;", "searchRunningPool", "copyToClipboard", "", "inventoryClipboardEntry", "getClipboard", "Lcom/lumiyaviewer/lumiya/react/Subscribable;", "getDatabase", "getExecutor", "Ljava/util/concurrent/Executor;", "getFolderEntryPool", "getFolderLoading", "getFolderLoadingRequestSource", "Lcom/lumiyaviewer/lumiya/react/RequestSource;", "getFolderRequestSource", "getInventoryEntries", "getRootFolder", "getSearchProcess", "getSearchProcessRequestSource", "getSearchRunning", "requestFolderUpdate", "setCurrentSessionID", "setRootFolder", "updateSearchResults", "Companion", "FolderSubscription", "InventoryClipboardEntry", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class InventoryManager {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private final SubscriptionSingleDataPool<InventoryClipboardEntry> clipboardPool;
    private final AtomicReference<UUID> currentSessionID;
    private final SubscriptionPool<InventoryQuery, InventoryEntryList> entryListPool;
    private final SubscriptionPool<UUID, SLInventoryEntry> folderEntryPool;
    private final SubscriptionPool<UUID, Boolean> folderLoadingPool;
    private final RequestProcessor<UUID, SLInventoryEntry, SLInventoryEntry> folderRequestProcessor;
    private InventoryDB inventoryDB;
    private final OpportunisticExecutor inventoryDbExecutor;
    private final RequestHandler<InventoryQuery> queryRequestHandler;
    private final AtomicReference<UUID> rootFolderID;
    private final SubscriptionPool<SubscriptionSingleKey, Boolean> searchProcessPool;
    private final SubscriptionPool<SubscriptionSingleKey, Boolean> searchRunningPool;

    public InventoryManager(UUID uuid) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        this.inventoryDbExecutor = new OpportunisticExecutor("InventoryDB");
        this.folderLoadingPool = new SubscriptionPool<>(null, 1, null);
        this.folderEntryPool = new SubscriptionPool<>(null, 1, null);
        this.entryListPool = new SubscriptionPool<>(null, 1, null);
        this.rootFolderID = new AtomicReference<>(null);
        this.currentSessionID = new AtomicReference<>(null);
        this.searchProcessPool = new SubscriptionPool<>(null, 1, null);
        this.searchRunningPool = new SubscriptionPool<>(null, 1, null);
        this.clipboardPool = new SubscriptionSingleDataPool<>();
        this.queryRequestHandler = new RequestHandler<InventoryQuery>() { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.InventoryManager$queryRequestHandler$1
            private final Map<InventoryQuery, InventoryManager.FolderSubscription> folderQueries = new ConcurrentHashMap();

            @Override // com.lumiyaviewer.lumiya.react.RequestHandler
            public void onRequest(InventoryQuery key) {
                InventoryManager.FolderSubscription put;
                Intrinsics.checkNotNullParameter(key, "key");
                if (key.getContainsString() != null) {
                    SubscriptionPool subscriptionPool = InventoryManager.this.entryListPool;
                    InventoryDB inventoryDB = InventoryManager.this.inventoryDB;
                    if (inventoryDB == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("inventoryDB");
                        inventoryDB = null;
                    }
                    subscriptionPool.onResultData(key, key.query(null, inventoryDB));
                    return;
                }
                UUID folderId = key.getFolderId();
                if (folderId == null) {
                    folderId = (UUID) InventoryManager.this.rootFolderID.get();
                }
                Debug.Printf("Inventory: queryRequestHandler: folderId = '%s'", folderId);
                if (folderId == null || (put = this.folderQueries.put(key, new InventoryManager.FolderSubscription(InventoryManager.this, key, folderId))) == null) {
                    return;
                }
                put.unsubscribe();
            }

            @Override // com.lumiyaviewer.lumiya.react.RequestHandler
            public void onRequestCancelled(InventoryQuery key) {
                Intrinsics.checkNotNullParameter(key, "key");
                InventoryManager.FolderSubscription folderSubscription = this.folderQueries.get(key);
                if (folderSubscription != null) {
                    folderSubscription.unsubscribe();
                }
            }
        };
        final InventoryDB userInventoryDB = InventoryDBManager.getUserInventoryDB(uuid);
        if (userInventoryDB == null) {
            throw new IllegalArgumentException("Null inventory database");
        }
        this.inventoryDB = userInventoryDB;
        this.folderRequestProcessor = new RequestProcessor<UUID, SLInventoryEntry, SLInventoryEntry>(this.folderEntryPool, this.inventoryDbExecutor) { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.InventoryManager.1

            /* JADX INFO: Access modifiers changed from: protected */
            @Override // com.lumiyaviewer.lumiya.react.RequestProcessor
            public boolean isRequestComplete(UUID key, SLInventoryEntry result) {
                Intrinsics.checkNotNullParameter(key, "key");
                return result != null && !result.fetchFailed && Objects.equal(result.sessionID, InventoryManager.this.currentSessionID.get());
            }

            /* JADX INFO: Access modifiers changed from: protected */
            @Override // com.lumiyaviewer.lumiya.react.RequestProcessor
            public SLInventoryEntry processRequest(UUID key) {
                Intrinsics.checkNotNullParameter(key, "key");
                return userInventoryDB.findEntry(key);
            }

            /* JADX INFO: Access modifiers changed from: protected */
            @Override // com.lumiyaviewer.lumiya.react.RequestProcessor
            public SLInventoryEntry processResult(UUID key, SLInventoryEntry data) {
                Intrinsics.checkNotNullParameter(key, "key");
                Intrinsics.checkNotNullParameter(data, "data");
                Debug.Printf("Inventory: entry subscription got name: %s with folderId = '%s'", data.name, data.uuid);
                InventoryManager.this.updateSearchResults();
                return data;
            }
        };
        this.folderEntryPool.setCacheInvalidateHandler(new Refreshable() { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.InventoryManager$$ExternalSyntheticLambda0
            @Override // com.lumiyaviewer.lumiya.react.Refreshable
            public final void requestUpdate(Object obj) {
                InventoryManager._init_$lambda$0(userInventoryDB, (UUID) obj);
            }
        }, this.inventoryDbExecutor);
        this.entryListPool.attachRequestHandler(new AsyncRequestHandler(this.inventoryDbExecutor, this.queryRequestHandler));
        this.entryListPool.setDisposeHandler(new DisposeHandler() { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.InventoryManager$$ExternalSyntheticLambda1
            @Override // com.lumiyaviewer.lumiya.react.DisposeHandler
            public final void onDispose(Object obj) {
                InventoryManager._init_$lambda$1((InventoryEntryList) obj);
            }
        }, this.inventoryDbExecutor);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: compiled from: InventoryManager.kt */
    @Metadata(d1 = {"\u0000:\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0003\n\u0002\u0010\u0003\n\u0002\b\u0002\b\u0082\u0004\u0018\u00002\b\u0012\u0004\u0012\u00020\u00020\u00012\u00020\u00032\u00020\u0004B\u0015\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\u0006\u0010\u0007\u001a\u00020\b¢\u0006\u0002\u0010\tJ\u0010\u0010\f\u001a\u00020\r2\u0006\u0010\u000e\u001a\u00020\u0002H\u0016J\u0010\u0010\u000f\u001a\u00020\r2\u0006\u0010\u0010\u001a\u00020\u0011H\u0016J\b\u0010\u0012\u001a\u00020\rH\u0016R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\n\u001a\u000e\u0012\u0004\u0012\u00020\b\u0012\u0004\u0012\u00020\u00020\u000bX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0013"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/InventoryManager$FolderSubscription;", "Lcom/lumiyaviewer/lumiya/react/Subscription$OnData;", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryEntry;", "Lcom/lumiyaviewer/lumiya/react/Subscription$OnError;", "Lcom/lumiyaviewer/lumiya/react/UnsubscribableOne;", "query", "Lcom/lumiyaviewer/lumiya/orm/InventoryQuery;", "uuid", "Ljava/util/UUID;", "(Lcom/lumiyaviewer/lumiya/slproto/users/manager/InventoryManager;Lcom/lumiyaviewer/lumiya/orm/InventoryQuery;Ljava/util/UUID;)V", "subscription", "Lcom/lumiyaviewer/lumiya/react/Subscription;", "onData", "", "data", "onError", "th", "", "unsubscribe", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    final class FolderSubscription implements Subscription.OnData<SLInventoryEntry>, Subscription.OnError, UnsubscribableOne {
        private final InventoryQuery query;
        private final Subscription<UUID, SLInventoryEntry> subscription;
        final /* synthetic */ InventoryManager this$0;

        public FolderSubscription(InventoryManager this$0, InventoryQuery query, UUID uuid) {
            Intrinsics.checkNotNullParameter(query, "query");
            Intrinsics.checkNotNullParameter(uuid, "uuid");
            this.this$0 = this$0;
            this.query = query;
            Debug.Printf("Inventory: folder subscription: folderId = '%s'", uuid);
            this.subscription = this.this$0.folderEntryPool.subscribe(uuid, this.this$0.inventoryDbExecutor, this, this);
        }

        @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
        public void onData(SLInventoryEntry data) {
            Intrinsics.checkNotNullParameter(data, "data");
            Debug.Printf("Inventory: folder subscription got name: %s with folderId = '%s'", data.name, data.uuid);
            SubscriptionPool subscriptionPool = this.this$0.entryListPool;
            InventoryQuery inventoryQuery = this.query;
            InventoryQuery inventoryQuery2 = this.query;
            InventoryDB inventoryDB = this.this$0.inventoryDB;
            if (inventoryDB == null) {
                Intrinsics.throwUninitializedPropertyAccessException("inventoryDB");
                inventoryDB = null;
            }
            subscriptionPool.onResultData(inventoryQuery, inventoryQuery2.query(data, inventoryDB));
        }

        @Override // com.lumiyaviewer.lumiya.react.Subscription.OnError
        public void onError(Throwable th) {
            Intrinsics.checkNotNullParameter(th, "th");
            Debug.Printf("Inventory: subscription error: %s", th);
            Debug.Warning(th);
            this.this$0.entryListPool.onResultError(this.query, th);
        }

        @Override // com.lumiyaviewer.lumiya.react.UnsubscribableOne
        public void unsubscribe() {
            this.subscription.unsubscribe();
        }
    }

    /* JADX INFO: compiled from: InventoryManager.kt */
    @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\u0018\u00002\u00020\u0001B\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006R\u0010\u0010\u0004\u001a\u00020\u00058\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0002\u001a\u00020\u00038\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/InventoryManager$InventoryClipboardEntry;", "", "isCut", "", "inventoryEntry", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryEntry;", "(ZLcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryEntry;)V", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class InventoryClipboardEntry {
        public final SLInventoryEntry inventoryEntry;
        public final boolean isCut;

        public InventoryClipboardEntry(boolean isCut, SLInventoryEntry inventoryEntry) {
            Intrinsics.checkNotNullParameter(inventoryEntry, "inventoryEntry");
            this.isCut = isCut;
            this.inventoryEntry = inventoryEntry;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void _init_$lambda$0(InventoryDB userInventoryDB, UUID key) {
        Intrinsics.checkNotNullParameter(userInventoryDB, "$userInventoryDB");
        Intrinsics.checkNotNullParameter(key, "key");
        INSTANCE.onCacheInvalidate(userInventoryDB, key);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void _init_$lambda$1(InventoryEntryList entryList) {
        Intrinsics.checkNotNullParameter(entryList, "entryList");
        entryList.close();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void updateSearchResults() {
        this.entryListPool.requestUpdateSome(new Predicate() { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.InventoryManager$$ExternalSyntheticLambda2
            @Override // com.google.common.base.Predicate
            public final boolean apply(Object obj) {
                return InventoryManager.updateSearchResults$lambda$2((InventoryQuery) obj);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final boolean updateSearchResults$lambda$2(InventoryQuery inventoryQuery) {
        return (inventoryQuery == null || Strings.isNullOrEmpty(inventoryQuery.getContainsString())) ? false : true;
    }

    public final void copyToClipboard(InventoryClipboardEntry inventoryClipboardEntry) {
        this.clipboardPool.setData(SubscriptionSingleKey.Value, inventoryClipboardEntry);
    }

    public final Subscribable<SubscriptionSingleKey, InventoryClipboardEntry> getClipboard() {
        return this.clipboardPool;
    }

    public final InventoryDB getDatabase() {
        InventoryDB inventoryDB = this.inventoryDB;
        if (inventoryDB != null) {
            return inventoryDB;
        }
        Intrinsics.throwUninitializedPropertyAccessException("inventoryDB");
        return null;
    }

    public final Executor getExecutor() {
        return this.inventoryDbExecutor;
    }

    public final Subscribable<UUID, SLInventoryEntry> getFolderEntryPool() {
        return this.folderEntryPool;
    }

    public final Subscribable<UUID, Boolean> getFolderLoading() {
        return this.folderLoadingPool;
    }

    public final RequestSource<UUID, Boolean> getFolderLoadingRequestSource() {
        return this.folderLoadingPool;
    }

    public final RequestSource<UUID, SLInventoryEntry> getFolderRequestSource() {
        return this.folderRequestProcessor;
    }

    public final Subscribable<InventoryQuery, InventoryEntryList> getInventoryEntries() {
        return this.entryListPool;
    }

    public final UUID getRootFolder() {
        return this.rootFolderID.get();
    }

    public final Subscribable<SubscriptionSingleKey, Boolean> getSearchProcess() {
        return this.searchProcessPool;
    }

    public final RequestSource<SubscriptionSingleKey, Boolean> getSearchProcessRequestSource() {
        return this.searchProcessPool;
    }

    public final SubscriptionPool<SubscriptionSingleKey, Boolean> getSearchRunning() {
        return this.searchRunningPool;
    }

    public final void requestFolderUpdate(UUID uuid) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        this.folderEntryPool.requestUpdate(uuid);
    }

    public final void setCurrentSessionID(UUID uuid) {
        this.currentSessionID.set(uuid);
    }

    public final void setRootFolder(UUID uuid) {
        this.rootFolderID.set(uuid);
    }

    /* JADX INFO: compiled from: InventoryManager.kt */
    @Metadata(d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0018\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\bH\u0002¨\u0006\t"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/InventoryManager$Companion;", "", "()V", "onCacheInvalidate", "", "inventoryDB", "Lcom/lumiyaviewer/lumiya/orm/InventoryDB;", "uuid", "Ljava/util/UUID;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        /* JADX INFO: Access modifiers changed from: private */
        public final void onCacheInvalidate(InventoryDB inventoryDB, UUID uuid) {
            SLInventoryEntry findEntry = inventoryDB.findEntry(uuid);
            if (findEntry != null) {
                findEntry.sessionID = null;
                try {
                    inventoryDB.saveEntry(findEntry);
                } catch (DBObject.DatabaseBindingException e) {
                    Debug.Warning(e);
                }
            }
        }
    }
}
