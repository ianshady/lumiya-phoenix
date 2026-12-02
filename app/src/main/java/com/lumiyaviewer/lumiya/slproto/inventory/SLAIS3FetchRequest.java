package com.lumiyaviewer.lumiya.slproto.inventory;

import kotlin.text.KtTextDefaults;

import android.database.sqlite.SQLiteStatement;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.orm.DBObject;
import com.lumiyaviewer.lumiya.orm.InventoryDB;
import com.lumiyaviewer.lumiya.slproto.https.GenericHTTPExecutor;
import com.lumiyaviewer.lumiya.slproto.https.LLSDStreamingXMLRequest;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDStreamingParser;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDXMLException;
import java.io.IOException;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.Future;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import kotlin.Metadata;
import kotlin.collections.MapsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: SLAIS3FetchRequest.kt */
/* JADX INFO: loaded from: classes17.dex */
@Metadata(d1 = {"\u0000B\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\n\b\u0016\u0018\u00002\u00020\u0001:\b\u0015\u0016\u0017\u0018\u0019\u001a\u001b\u001cB\u001d\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007¢\u0006\u0002\u0010\bJ\b\u0010\u0012\u001a\u00020\u0013H\u0016J\b\u0010\u0014\u001a\u00020\u0013H\u0016R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\t\u001a\u000e\u0012\n\u0012\b\u0012\u0002\b\u0003\u0018\u00010\u000b0\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\rX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u000fX\u0082\u0004¢\u0006\u0002\n\u0000R\u0016\u0010\u0010\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\u00110\nX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u001d"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/inventory/SLAIS3FetchRequest;", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryFetchRequest;", "inventory", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventory;", "uuid", "Ljava/util/UUID;", "capURL", "", "(Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventory;Ljava/util/UUID;Ljava/lang/String;)V", "futureRef", "Ljava/util/concurrent/atomic/AtomicReference;", "Ljava/util/concurrent/Future;", "httpRequest", "Ljava/lang/Runnable;", "isCancelled", "Ljava/util/concurrent/atomic/AtomicBoolean;", "streamingXmlReqRef", "Lcom/lumiyaviewer/lumiya/slproto/https/LLSDStreamingXMLRequest;", "cancel", "", "start", "DatabaseCommitThread", "FolderDataContentHandler", "FolderEntryContentHandler", "FolderValueKey", "ItemEntryContentHandler", "ItemValueKey", "PermissionsValueKey", "RootContentHandler", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SLAIS3FetchRequest extends SLInventoryFetchRequest {
    private final String capURL;
    private final AtomicReference<Future<?>> futureRef;
    private final Runnable httpRequest;
    private final AtomicBoolean isCancelled;
    private final AtomicReference<LLSDStreamingXMLRequest> streamingXmlReqRef;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public SLAIS3FetchRequest(SLInventory inventory, UUID uuid, String capURL) throws SLInventory.NoInventoryItemException {
        super(inventory, uuid);
        Intrinsics.checkNotNullParameter(inventory, "inventory");
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        Intrinsics.checkNotNullParameter(capURL, "capURL");
        this.capURL = capURL;
        this.futureRef = new AtomicReference<>(null);
        this.streamingXmlReqRef = new AtomicReference<>(null);
        this.isCancelled = new AtomicBoolean(false);
        this.httpRequest = new Runnable() { // from class: com.lumiyaviewer.lumiya.slproto.inventory.SLAIS3FetchRequest$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                SLAIS3FetchRequest.httpRequest$lambda$0(SLAIS3FetchRequest.this);
            }
        };
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: compiled from: SLAIS3FetchRequest.kt */
    @Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0005\b\u0082\u0004\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002J\u000e\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\u0007J\b\u0010\f\u001a\u00020\nH\u0016J\u000e\u0010\r\u001a\u00020\n2\u0006\u0010\u000e\u001a\u00020\u0004R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0005\u001a\b\u0012\u0004\u0012\u00020\u00070\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u000f"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/inventory/SLAIS3FetchRequest$DatabaseCommitThread;", "Ljava/lang/Thread;", "(Lcom/lumiyaviewer/lumiya/slproto/inventory/SLAIS3FetchRequest;)V", "aborted", "", "commitEntryQueue", "Ljava/util/concurrent/BlockingQueue;", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryEntry;", "stopEntry", "addEntry", "", "inventoryEntry", "run", "stopAndWait", "success", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    final class DatabaseCommitThread extends Thread {
        private volatile boolean aborted;
        private final BlockingQueue<SLInventoryEntry> commitEntryQueue = new LinkedBlockingQueue();
        private final SLInventoryEntry stopEntry = new SLInventoryEntry();

        public DatabaseCommitThread() {
        }

        public final void addEntry(SLInventoryEntry inventoryEntry) {
            Intrinsics.checkNotNullParameter(inventoryEntry, "inventoryEntry");
            try {
                this.commitEntryQueue.put(inventoryEntry);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        @Override // java.lang.Thread, java.lang.Runnable
        public void run() {
            boolean success;
            Set retainedChildren = new HashSet();
            SQLiteStatement insertStatement = null;
            SQLiteStatement updateStatement = null;
            boolean inTransaction = false;
            int uncommittedCount = 0;
            while (!Thread.interrupted()) {
                try {
                    SLInventoryEntry entry = this.commitEntryQueue.poll();
                    if (entry == null) {
                        if (inTransaction) {
                            SLAIS3FetchRequest.this.getDb().setTransactionSuccessful();
                            SLAIS3FetchRequest.this.getDb().endTransaction();
                            inTransaction = false;
                            uncommittedCount = 0;
                        }
                        entry = this.commitEntryQueue.take();
                    }
                    if (Intrinsics.areEqual(entry, this.stopEntry)) {
                        break;
                    }
                    if (!inTransaction) {
                        SLAIS3FetchRequest.this.getDb().beginTransaction();
                        inTransaction = true;
                    }
                    uncommittedCount++;
                    if (uncommittedCount >= 16) {
                        SLAIS3FetchRequest.this.getDb().yieldIfContendedSafely();
                        uncommittedCount = 0;
                    }
                    Intrinsics.checkNotNull(entry);
                    UUID it = entry.uuid;
                    if (it != null) {
                        retainedChildren.add(it);
                    }
                    if (insertStatement == null) {
                        insertStatement = SLInventoryEntry.INSTANCE.getInsertStatement(SLAIS3FetchRequest.this.getDb().getDb());
                    }
                    if (updateStatement == null) {
                        updateStatement = SLInventoryEntry.INSTANCE.getUpdateStatement(SLAIS3FetchRequest.this.getDb().getDb());
                    }
                    entry.updateOrInsert(updateStatement, insertStatement);
                } catch (DBObject.DatabaseBindingException e) {
                    Debug.Warning(e);
                    success = false;
                } catch (InterruptedException e2) {
                    Debug.Warning(e2);
                    success = false;
                }
            }
            success = !Thread.interrupted();
            if (inTransaction) {
                Debug.Printf("AIS3Fetch: commit thread ending transaction (success: %s, count %d).", success ? "true" : "false", Integer.valueOf(retainedChildren.size()));
                SLAIS3FetchRequest.this.getDb().setTransactionSuccessful();
                SLAIS3FetchRequest.this.getDb().endTransaction();
            }
            if (insertStatement != null) {
                insertStatement.close();
            }
            if (updateStatement != null) {
                updateStatement.close();
            }
            if (success && !this.aborted) {
                Debug.Printf("AIS3Fetch: commit thread successful, calling retainChildren.", new Object[0]);
                try {
                    SLAIS3FetchRequest.this.getDb().retainChildren(SLAIS3FetchRequest.this.getFolderId(), retainedChildren);
                } catch (Throwable th) {
                    throw new RuntimeException(th);
                }
            }
        }

        public final void stopAndWait(boolean success) throws InterruptedException {
            if (!success) {
                this.aborted = true;
            }
            this.commitEntryQueue.put(this.stopEntry);
            join();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: compiled from: SLAIS3FetchRequest.kt */
    @Metadata(d1 = {"\u0000<\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\b\u0082\u0004\u0018\u00002\u00020\u0001B\u0011\u0012\n\u0010\u0002\u001a\u00060\u0003R\u00020\u0004¢\u0006\u0002\u0010\u0005J\u0012\u0010\n\u001a\u00020\u000b2\b\u0010\f\u001a\u0004\u0018\u00010\rH\u0016J\u0012\u0010\u000e\u001a\u00020\u000f2\b\u0010\f\u001a\u0004\u0018\u00010\rH\u0016J\u001a\u0010\u0010\u001a\u00020\u000f2\b\u0010\f\u001a\u0004\u0018\u00010\r2\u0006\u0010\u0011\u001a\u00020\u0012H\u0016R\u0012\u0010\u0002\u001a\u00060\u0003R\u00020\u0004X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0006\u001a\u0004\u0018\u00010\u0007X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\tX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u0013"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/inventory/SLAIS3FetchRequest$FolderDataContentHandler;", "Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDStreamingParser$LLSDDefaultContentHandler;", "commitThread", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLAIS3FetchRequest$DatabaseCommitThread;", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLAIS3FetchRequest;", "(Lcom/lumiyaviewer/lumiya/slproto/inventory/SLAIS3FetchRequest;Lcom/lumiyaviewer/lumiya/slproto/inventory/SLAIS3FetchRequest$DatabaseCommitThread;)V", "gotUUID", "Ljava/util/UUID;", "gotVersion", "", "onArrayBegin", "Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDStreamingParser$LLSDContentHandler;", "str", "", "onMapEnd", "", "onPrimitiveValue", "lsdNode", "Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDNode;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    static final class FolderDataContentHandler extends LLSDStreamingParser.LLSDDefaultContentHandler {
        private final DatabaseCommitThread commitThread;
        private UUID gotUUID;
        private int gotVersion;
        final /* synthetic */ SLAIS3FetchRequest this$0;

        public FolderDataContentHandler(SLAIS3FetchRequest this$0, DatabaseCommitThread commitThread) {
            Intrinsics.checkNotNullParameter(commitThread, "commitThread");
            this.this$0 = this$0;
            this.commitThread = commitThread;
            this.gotVersion = -1;
        }

        @Override // com.lumiyaviewer.lumiya.slproto.llsd.LLSDStreamingParser.LLSDDefaultContentHandler, com.lumiyaviewer.lumiya.slproto.llsd.LLSDStreamingParser.LLSDContentHandler
        public LLSDStreamingParser.LLSDContentHandler onArrayBegin(String str) {
            if (Intrinsics.areEqual(str, "categories")) {
                final SLAIS3FetchRequest sLAIS3FetchRequest = this.this$0;
                return new LLSDStreamingParser.LLSDDefaultContentHandler() { // from class: com.lumiyaviewer.lumiya.slproto.inventory.SLAIS3FetchRequest$FolderDataContentHandler$onArrayBegin$1
                    @Override // com.lumiyaviewer.lumiya.slproto.llsd.LLSDStreamingParser.LLSDDefaultContentHandler, com.lumiyaviewer.lumiya.slproto.llsd.LLSDStreamingParser.LLSDContentHandler
                    public LLSDStreamingParser.LLSDContentHandler onMapBegin(String str2) {
                        return new FolderEntryContentHandler(sLAIS3FetchRequest, FolderDataContentHandler.this.commitThread);
                    }
                };
            }
            if (Intrinsics.areEqual(str, "items")) {
                final SLAIS3FetchRequest sLAIS3FetchRequest2 = this.this$0;
                return new LLSDStreamingParser.LLSDDefaultContentHandler() { // from class: com.lumiyaviewer.lumiya.slproto.inventory.SLAIS3FetchRequest$FolderDataContentHandler$onArrayBegin$2
                    @Override // com.lumiyaviewer.lumiya.slproto.llsd.LLSDStreamingParser.LLSDDefaultContentHandler, com.lumiyaviewer.lumiya.slproto.llsd.LLSDStreamingParser.LLSDContentHandler
                    public LLSDStreamingParser.LLSDContentHandler onMapBegin(String str2) {
                        return new ItemEntryContentHandler(sLAIS3FetchRequest2, FolderDataContentHandler.this.commitThread);
                    }
                };
            }
            return super.onArrayBegin(str);
        }

        @Override // com.lumiyaviewer.lumiya.slproto.llsd.LLSDStreamingParser.LLSDDefaultContentHandler, com.lumiyaviewer.lumiya.slproto.llsd.LLSDStreamingParser.LLSDContentHandler
        public void onMapEnd(String str) {
            if (this.gotUUID != null && Intrinsics.areEqual(this.gotUUID, this.this$0.getFolderUUID()) && this.gotVersion != this.this$0.getFolderEntry().version) {
                this.this$0.getFolderEntry().version = this.gotVersion;
                this.commitThread.addEntry(this.this$0.getFolderEntry());
            }
        }

        /* JADX WARN: Failed to restore switch over string. Please report as a decompilation issue */
        @Override // com.lumiyaviewer.lumiya.slproto.llsd.LLSDStreamingParser.LLSDDefaultContentHandler, com.lumiyaviewer.lumiya.slproto.llsd.LLSDStreamingParser.LLSDContentHandler
        public void onPrimitiveValue(String str, LLSDNode lsdNode) {
            Intrinsics.checkNotNullParameter(lsdNode, "lsdNode");
            Debug.Printf("AIS3Fetch: FolderDataContentHandler: key '%s' value '%s'", str, lsdNode);
            if (str != null) {
                switch (str.hashCode()) {
                    case 351608024:
                        if (str.equals("version")) {
                            this.gotVersion = lsdNode.asInt();
                            return;
                        }
                        return;
                    case 527488652:
                        if (!str.equals("folder_id")) {
                            return;
                        }
                        break;
                    case 1537780732:
                        if (!str.equals("category_id")) {
                            return;
                        }
                        break;
                    default:
                        return;
                }
                this.gotUUID = lsdNode.asUUID();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: compiled from: SLAIS3FetchRequest.kt */
    @Metadata(d1 = {"\u00000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\b\u0082\u0004\u0018\u00002\u00020\u0001B\u0011\u0012\n\u0010\u0002\u001a\u00060\u0003R\u00020\u0004¢\u0006\u0002\u0010\u0005J\u0012\u0010\b\u001a\u00020\t2\b\u0010\n\u001a\u0004\u0018\u00010\u000bH\u0016J\u001a\u0010\f\u001a\u00020\t2\b\u0010\n\u001a\u0004\u0018\u00010\u000b2\u0006\u0010\r\u001a\u00020\u000eH\u0016R\u0012\u0010\u0002\u001a\u00060\u0003R\u00020\u0004X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u000f"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/inventory/SLAIS3FetchRequest$FolderEntryContentHandler;", "Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDStreamingParser$LLSDDefaultContentHandler;", "commitThread", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLAIS3FetchRequest$DatabaseCommitThread;", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLAIS3FetchRequest;", "(Lcom/lumiyaviewer/lumiya/slproto/inventory/SLAIS3FetchRequest;Lcom/lumiyaviewer/lumiya/slproto/inventory/SLAIS3FetchRequest$DatabaseCommitThread;)V", "entry", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryEntry;", "onMapEnd", "", "str", "", "onPrimitiveValue", "lsdNode", "Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDNode;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    static final class FolderEntryContentHandler extends LLSDStreamingParser.LLSDDefaultContentHandler {
        private final DatabaseCommitThread commitThread;
        private final SLInventoryEntry entry;
        final /* synthetic */ SLAIS3FetchRequest this$0;

        /* JADX INFO: compiled from: SLAIS3FetchRequest.kt */
        @Metadata(k = 3, mv = {1, 9, 0}, xi = 48)
        public /* synthetic */ class WhenMappings {
            public static final /* synthetic */ int[] $EnumSwitchMapping$0;

            static {
                int[] iArr = new int[FolderValueKey.values().length];
                try {
                    iArr[FolderValueKey.agent_id.ordinal()] = 1;
                } catch (NoSuchFieldError e) {
                }
                try {
                    iArr[FolderValueKey.category_id.ordinal()] = 2;
                } catch (NoSuchFieldError e2) {
                }
                try {
                    iArr[FolderValueKey.folder_id.ordinal()] = 3;
                } catch (NoSuchFieldError e3) {
                }
                try {
                    iArr[FolderValueKey.NAME.ordinal()] = 4;
                } catch (NoSuchFieldError e4) {
                }
                try {
                    iArr[FolderValueKey.parent_id.ordinal()] = 5;
                } catch (NoSuchFieldError e5) {
                }
                try {
                    iArr[FolderValueKey.type.ordinal()] = 6;
                } catch (NoSuchFieldError e6) {
                }
                try {
                    iArr[FolderValueKey.type_default.ordinal()] = 7;
                } catch (NoSuchFieldError e7) {
                }
                try {
                    iArr[FolderValueKey.preferred_type.ordinal()] = 8;
                } catch (NoSuchFieldError e8) {
                }
                try {
                    iArr[FolderValueKey.version.ordinal()] = 9;
                } catch (NoSuchFieldError e9) {
                }
                $EnumSwitchMapping$0 = iArr;
            }
        }

        public FolderEntryContentHandler(SLAIS3FetchRequest this$0, DatabaseCommitThread commitThread) {
            Intrinsics.checkNotNullParameter(commitThread, "commitThread");
            this.this$0 = this$0;
            this.commitThread = commitThread;
            this.entry = new SLInventoryEntry();
            this.entry.isFolder = true;
        }

        @Override // com.lumiyaviewer.lumiya.slproto.llsd.LLSDStreamingParser.LLSDDefaultContentHandler, com.lumiyaviewer.lumiya.slproto.llsd.LLSDStreamingParser.LLSDContentHandler
        public void onMapEnd(String str) {
            if (this.entry.parentUUID == null) {
                this.entry.parentUUID = this.this$0.getFolderEntry().parentUUID;
                this.entry.parent_id = this.this$0.getFolderEntry().get_id();
            }
            if (this.entry.agentUUID == null) {
                this.entry.agentUUID = this.this$0.getFolderEntry().agentUUID;
            }
            this.commitThread.addEntry(this.entry);
        }

        @Override // com.lumiyaviewer.lumiya.slproto.llsd.LLSDStreamingParser.LLSDDefaultContentHandler, com.lumiyaviewer.lumiya.slproto.llsd.LLSDStreamingParser.LLSDContentHandler
        public void onPrimitiveValue(String str, LLSDNode lsdNode) {
            Intrinsics.checkNotNullParameter(lsdNode, "lsdNode");
            FolderValueKey key = FolderValueKey.INSTANCE.byTag(str == null ? "" : str);
            if (key == null) {
                Debug.Printf("AIS3Fetch: Folder unknown key '%s'", str);
            }
            switch (WhenMappings.$EnumSwitchMapping$0[key.ordinal()]) {
                case 1:
                    this.entry.agentUUID = lsdNode.asUUID();
                    break;
                case 2:
                case 3:
                    this.entry.uuid = lsdNode.asUUID();
                    break;
                case 4:
                    this.entry.name = lsdNode.asString();
                    break;
                case 5:
                    this.entry.parentUUID = lsdNode.asUUID();
                    if (!Intrinsics.areEqual(this.entry.parentUUID, this.this$0.getFolderUUID())) {
                        InventoryDB db = this.this$0.getDb();
                        UUID uuid = this.entry.parentUUID;
                        Intrinsics.checkNotNull(uuid);
                        SLInventoryEntry parentEntry = db.findEntry(uuid);
                        this.entry.parent_id = parentEntry != null ? parentEntry.get_id() : 0L;
                    } else {
                        this.entry.parent_id = this.this$0.getFolderEntry().get_id();
                    }
                    break;
                case 6:
                case 7:
                case 8:
                    if (!lsdNode.isInt()) {
                        SLAssetType assetType = SLAssetType.INSTANCE.getByString(lsdNode.asString());
                        if (assetType == SLAssetType.AT_UNKNOWN) {
                            this.entry.typeDefault = SLInventoryType.INSTANCE.getByString(lsdNode.asString()).getTypeCode();
                        } else {
                            this.entry.typeDefault = assetType.getInventoryType().getTypeCode();
                        }
                    } else {
                        this.entry.typeDefault = lsdNode.asInt();
                    }
                    break;
                case 9:
                    this.entry.version = lsdNode.asInt();
                    break;
            }
        }
    }

    /* JADX INFO: compiled from: SLAIS3FetchRequest.kt */
    @Metadata(d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0002\b\f\b\u0086\u0081\u0002\u0018\u0000 \f2\b\u0012\u0004\u0012\u00020\u00000\u0001:\u0001\fB\u0007\b\u0002¢\u0006\u0002\u0010\u0002j\u0002\b\u0003j\u0002\b\u0004j\u0002\b\u0005j\u0002\b\u0006j\u0002\b\u0007j\u0002\b\bj\u0002\b\tj\u0002\b\nj\u0002\b\u000b¨\u0006\r"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/inventory/SLAIS3FetchRequest$FolderValueKey;", "", "(Ljava/lang/String;I)V", "category_id", "folder_id", "agent_id", "NAME", "type_default", "type", "version", "parent_id", "preferred_type", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public enum FolderValueKey {
        category_id,
        folder_id,
        agent_id,
        NAME,
        type_default,
        type,
        version,
        parent_id,
        preferred_type;

        private static final Map<String, FolderValueKey> tagMap;
        private static final /* synthetic */ FolderValueKey[] $VALUES = values();
        private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

        /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
        public static final Companion INSTANCE = new Companion(null);

        public static EnumEntries<FolderValueKey> getEntries() {
            return $ENTRIES;
        }

        static {
            FolderValueKey[] folderValueKeyArrValues = values();
            int capacity$iv = RangesKt.coerceAtLeast(MapsKt.mapCapacity(folderValueKeyArrValues.length), 16);
            Map destination$iv$iv = new LinkedHashMap(capacity$iv);
            for (FolderValueKey folderValueKey : folderValueKeyArrValues) {
                String lowerCase = folderValueKey.name().toLowerCase(Locale.ROOT);
                Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
                destination$iv$iv.put(lowerCase, folderValueKey);
            }
            tagMap = destination$iv$iv;
        }

        /* JADX INFO: compiled from: SLAIS3FetchRequest.kt */
        @Metadata(d1 = {"\u0000\u001c\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010$\n\u0002\u0010\u000e\n\u0002\u0018\u0002\n\u0002\b\u0003\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0010\u0010\u0007\u001a\u0004\u0018\u00010\u00062\u0006\u0010\b\u001a\u00020\u0005R\u001a\u0010\u0003\u001a\u000e\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\u00060\u0004X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\t"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/inventory/SLAIS3FetchRequest$FolderValueKey$Companion;", "", "()V", "tagMap", "", "", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLAIS3FetchRequest$FolderValueKey;", "byTag", "tag", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
        public static final class Companion {
            public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
                this();
            }

            private Companion() {
            }

            public final FolderValueKey byTag(String tag) {
                Intrinsics.checkNotNullParameter(tag, "tag");
                return (FolderValueKey) FolderValueKey.tagMap.get(tag);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: compiled from: SLAIS3FetchRequest.kt */
    @Metadata(d1 = {"\u0000B\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\b\u0003\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000*\u0002\t\f\b\u0082\u0004\u0018\u00002\u00020\u0001B\u0011\u0012\n\u0010\u0002\u001a\u00060\u0003R\u00020\u0004¢\u0006\u0002\u0010\u0005J\u0012\u0010\u000e\u001a\u00020\u000f2\b\u0010\u0010\u001a\u0004\u0018\u00010\u0011H\u0016J\u0012\u0010\u0012\u001a\u00020\u00132\b\u0010\u0010\u001a\u0004\u0018\u00010\u0011H\u0016J\u001a\u0010\u0014\u001a\u00020\u00132\b\u0010\u0010\u001a\u0004\u0018\u00010\u00112\u0006\u0010\u0015\u001a\u00020\u0016H\u0016R\u0012\u0010\u0002\u001a\u00060\u0003R\u00020\u0004X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\b\u001a\u00020\tX\u0082\u0004¢\u0006\u0004\n\u0002\u0010\nR\u0010\u0010\u000b\u001a\u00020\fX\u0082\u0004¢\u0006\u0004\n\u0002\u0010\r¨\u0006\u0017"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/inventory/SLAIS3FetchRequest$ItemEntryContentHandler;", "Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDStreamingParser$LLSDDefaultContentHandler;", "commitThread", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLAIS3FetchRequest$DatabaseCommitThread;", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLAIS3FetchRequest;", "(Lcom/lumiyaviewer/lumiya/slproto/inventory/SLAIS3FetchRequest;Lcom/lumiyaviewer/lumiya/slproto/inventory/SLAIS3FetchRequest$DatabaseCommitThread;)V", "entry", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryEntry;", "permissionsHandler", "com/lumiyaviewer/lumiya/slproto/inventory/SLAIS3FetchRequest$ItemEntryContentHandler$permissionsHandler$1", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLAIS3FetchRequest$ItemEntryContentHandler$permissionsHandler$1;", "saleInfoHandler", "com/lumiyaviewer/lumiya/slproto/inventory/SLAIS3FetchRequest$ItemEntryContentHandler$saleInfoHandler$1", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLAIS3FetchRequest$ItemEntryContentHandler$saleInfoHandler$1;", "onMapBegin", "Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDStreamingParser$LLSDContentHandler;", "str", "", "onMapEnd", "", "onPrimitiveValue", "lsdNode", "Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDNode;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    static final class ItemEntryContentHandler extends LLSDStreamingParser.LLSDDefaultContentHandler {
        private final DatabaseCommitThread commitThread;
        private final SLInventoryEntry entry;
        private final LLSDStreamingParser.LLSDDefaultContentHandler permissionsHandler;
        private final LLSDStreamingParser.LLSDContentHandler saleInfoHandler;
        final /* synthetic */ SLAIS3FetchRequest this$0;

        /* JADX INFO: compiled from: SLAIS3FetchRequest.kt */
        @Metadata(k = 3, mv = {1, 9, 0}, xi = 48)
        public /* synthetic */ class WhenMappings {
            public static final /* synthetic */ int[] $EnumSwitchMapping$0;

            static {
                int[] iArr = new int[ItemValueKey.values().length];
                try {
                    iArr[ItemValueKey.agent_id.ordinal()] = 1;
                } catch (NoSuchFieldError e) {
                }
                try {
                    iArr[ItemValueKey.asset_id.ordinal()] = 2;
                } catch (NoSuchFieldError e2) {
                }
                try {
                    iArr[ItemValueKey.created_at.ordinal()] = 3;
                } catch (NoSuchFieldError e3) {
                }
                try {
                    iArr[ItemValueKey.desc.ordinal()] = 4;
                } catch (NoSuchFieldError e4) {
                }
                try {
                    iArr[ItemValueKey.flags.ordinal()] = 5;
                } catch (NoSuchFieldError e5) {
                }
                try {
                    iArr[ItemValueKey.inv_type.ordinal()] = 6;
                } catch (NoSuchFieldError e6) {
                }
                try {
                    iArr[ItemValueKey.item_id.ordinal()] = 7;
                } catch (NoSuchFieldError e7) {
                }
                try {
                    iArr[ItemValueKey.NAME.ordinal()] = 8;
                } catch (NoSuchFieldError e8) {
                }
                try {
                    iArr[ItemValueKey.parent_id.ordinal()] = 9;
                } catch (NoSuchFieldError e9) {
                }
                try {
                    iArr[ItemValueKey.type.ordinal()] = 10;
                } catch (NoSuchFieldError e10) {
                }
                $EnumSwitchMapping$0 = iArr;
            }
        }

        /* JADX WARN: Type inference failed for: r0v2, types: [com.lumiyaviewer.lumiya.slproto.inventory.SLAIS3FetchRequest$ItemEntryContentHandler$permissionsHandler$1] */
        /* JADX WARN: Type inference failed for: r0v3, types: [com.lumiyaviewer.lumiya.slproto.inventory.SLAIS3FetchRequest$ItemEntryContentHandler$saleInfoHandler$1] */
        public ItemEntryContentHandler(SLAIS3FetchRequest this$0, DatabaseCommitThread commitThread) {
            Intrinsics.checkNotNullParameter(commitThread, "commitThread");
            this.this$0 = this$0;
            this.commitThread = commitThread;
            this.entry = new SLInventoryEntry();
            this.permissionsHandler = new LLSDStreamingParser.LLSDDefaultContentHandler() { // from class: com.lumiyaviewer.lumiya.slproto.inventory.SLAIS3FetchRequest$ItemEntryContentHandler$permissionsHandler$1

                /* JADX INFO: compiled from: SLAIS3FetchRequest.kt */
                @Metadata(k = 3, mv = {1, 9, 0}, xi = 48)
                public /* synthetic */ class WhenMappings {
                    public static final /* synthetic */ int[] $EnumSwitchMapping$0;

                    static {
                        int[] iArr = new int[SLAIS3FetchRequest.PermissionsValueKey.values().length];
                        try {
                            iArr[SLAIS3FetchRequest.PermissionsValueKey.base_mask.ordinal()] = 1;
                        } catch (NoSuchFieldError e) {
                        }
                        try {
                            iArr[SLAIS3FetchRequest.PermissionsValueKey.creator_id.ordinal()] = 2;
                        } catch (NoSuchFieldError e2) {
                        }
                        try {
                            iArr[SLAIS3FetchRequest.PermissionsValueKey.everyone_mask.ordinal()] = 3;
                        } catch (NoSuchFieldError e3) {
                        }
                        try {
                            iArr[SLAIS3FetchRequest.PermissionsValueKey.group_id.ordinal()] = 4;
                        } catch (NoSuchFieldError e4) {
                        }
                        try {
                            iArr[SLAIS3FetchRequest.PermissionsValueKey.group_mask.ordinal()] = 5;
                        } catch (NoSuchFieldError e5) {
                        }
                        try {
                            iArr[SLAIS3FetchRequest.PermissionsValueKey.is_owner_group.ordinal()] = 6;
                        } catch (NoSuchFieldError e6) {
                        }
                        try {
                            iArr[SLAIS3FetchRequest.PermissionsValueKey.last_owner_id.ordinal()] = 7;
                        } catch (NoSuchFieldError e7) {
                        }
                        try {
                            iArr[SLAIS3FetchRequest.PermissionsValueKey.next_owner_mask.ordinal()] = 8;
                        } catch (NoSuchFieldError e8) {
                        }
                        try {
                            iArr[SLAIS3FetchRequest.PermissionsValueKey.owner_id.ordinal()] = 9;
                        } catch (NoSuchFieldError e9) {
                        }
                        try {
                            iArr[SLAIS3FetchRequest.PermissionsValueKey.owner_mask.ordinal()] = 10;
                        } catch (NoSuchFieldError e10) {
                        }
                        $EnumSwitchMapping$0 = iArr;
                    }
                }

                @Override // com.lumiyaviewer.lumiya.slproto.llsd.LLSDStreamingParser.LLSDDefaultContentHandler, com.lumiyaviewer.lumiya.slproto.llsd.LLSDStreamingParser.LLSDContentHandler
                public void onPrimitiveValue(String str, LLSDNode lsdNode) {
                    Intrinsics.checkNotNullParameter(lsdNode, "lsdNode");
                    SLAIS3FetchRequest.PermissionsValueKey key = SLAIS3FetchRequest.PermissionsValueKey.INSTANCE.byTag(str == null ? "" : str);
                    if (key != null) {
                        switch (WhenMappings.$EnumSwitchMapping$0[key.ordinal()]) {
                            case 1:
                                ItemEntryContentHandler.this.entry.baseMask = lsdNode.asInt();
                                break;
                            case 2:
                                ItemEntryContentHandler.this.entry.creatorUUID = lsdNode.asUUID();
                                break;
                            case 3:
                                ItemEntryContentHandler.this.entry.everyoneMask = lsdNode.asInt();
                                break;
                            case 4:
                                ItemEntryContentHandler.this.entry.groupUUID = lsdNode.asUUID();
                                break;
                            case 5:
                                ItemEntryContentHandler.this.entry.groupMask = lsdNode.asInt();
                                break;
                            case 6:
                                ItemEntryContentHandler.this.entry.isGroupOwned = lsdNode.asBoolean();
                                break;
                            case 7:
                                ItemEntryContentHandler.this.entry.lastOwnerUUID = lsdNode.asUUID();
                                break;
                            case 8:
                                ItemEntryContentHandler.this.entry.nextOwnerMask = lsdNode.asInt();
                                break;
                            case 9:
                                ItemEntryContentHandler.this.entry.ownerUUID = lsdNode.asUUID();
                                break;
                            case 10:
                                ItemEntryContentHandler.this.entry.ownerMask = lsdNode.asInt();
                                break;
                        }
                    }
                    Debug.Printf("AIS3Fetch: Permissions unknown key '%s'", str);
                }
            };
            this.saleInfoHandler = new LLSDStreamingParser.LLSDDefaultContentHandler() { // from class: com.lumiyaviewer.lumiya.slproto.inventory.SLAIS3FetchRequest$ItemEntryContentHandler$saleInfoHandler$1
                @Override // com.lumiyaviewer.lumiya.slproto.llsd.LLSDStreamingParser.LLSDDefaultContentHandler, com.lumiyaviewer.lumiya.slproto.llsd.LLSDStreamingParser.LLSDContentHandler
                public void onPrimitiveValue(String str, LLSDNode lsdNode) {
                    Intrinsics.checkNotNullParameter(lsdNode, "lsdNode");
                    if (Intrinsics.areEqual(str, "sale_type")) {
                        if (lsdNode.isString()) {
                            ItemEntryContentHandler.this.entry.saleType = SLSaleType.INSTANCE.getByString(lsdNode.asString()).getTypeCode();
                            return;
                        } else {
                            ItemEntryContentHandler.this.entry.saleType = lsdNode.asInt();
                            return;
                        }
                    }
                    if (Intrinsics.areEqual(str, "sale_price")) {
                        ItemEntryContentHandler.this.entry.salePrice = lsdNode.asInt();
                    } else {
                        Debug.Printf("AIS3Fetch: Sale info unknown key '%s'", str);
                    }
                }
            };
            this.entry.isFolder = false;
        }

        @Override // com.lumiyaviewer.lumiya.slproto.llsd.LLSDStreamingParser.LLSDDefaultContentHandler, com.lumiyaviewer.lumiya.slproto.llsd.LLSDStreamingParser.LLSDContentHandler
        public LLSDStreamingParser.LLSDContentHandler onMapBegin(String str) {
            if (Intrinsics.areEqual(str, "permissions")) {
                return this.permissionsHandler;
            }
            return Intrinsics.areEqual(str, "sale_info") ? this.saleInfoHandler : super.onMapBegin(str);
        }

        @Override // com.lumiyaviewer.lumiya.slproto.llsd.LLSDStreamingParser.LLSDDefaultContentHandler, com.lumiyaviewer.lumiya.slproto.llsd.LLSDStreamingParser.LLSDContentHandler
        public void onMapEnd(String str) {
            if (this.entry.parentUUID == null) {
                this.entry.parentUUID = this.this$0.getFolderEntry().parentUUID;
                this.entry.parent_id = this.this$0.getFolderEntry().get_id();
            }
            if (this.entry.agentUUID == null) {
                this.entry.agentUUID = this.this$0.getFolderEntry().agentUUID;
            }
            this.commitThread.addEntry(this.entry);
        }

        @Override // com.lumiyaviewer.lumiya.slproto.llsd.LLSDStreamingParser.LLSDDefaultContentHandler, com.lumiyaviewer.lumiya.slproto.llsd.LLSDStreamingParser.LLSDContentHandler
        public void onPrimitiveValue(String str, LLSDNode lsdNode) {
            Intrinsics.checkNotNullParameter(lsdNode, "lsdNode");
            ItemValueKey key = ItemValueKey.INSTANCE.byTag(str == null ? "" : str);
            if (key == null) {
                Debug.Printf("AIS3Fetch: Item unknown key '%s'", str);
            }
            switch (WhenMappings.$EnumSwitchMapping$0[key.ordinal()]) {
                case 1:
                    this.entry.agentUUID = lsdNode.asUUID();
                    break;
                case 2:
                    this.entry.assetUUID = lsdNode.asUUID();
                    break;
                case 3:
                    this.entry.creationDate = lsdNode.asInt();
                    break;
                case 4:
                    this.entry.description = lsdNode.asString();
                    break;
                case 5:
                    this.entry.flags = lsdNode.asInt();
                    break;
                case 6:
                    if (!lsdNode.isInt()) {
                        this.entry.invType = SLInventoryType.INSTANCE.getByString(lsdNode.asString()).getTypeCode();
                    } else {
                        this.entry.invType = lsdNode.asInt();
                    }
                    break;
                case 7:
                    this.entry.uuid = lsdNode.asUUID();
                    break;
                case 8:
                    this.entry.name = lsdNode.asString();
                    break;
                case 9:
                    this.entry.parentUUID = lsdNode.asUUID();
                    if (!Intrinsics.areEqual(this.entry.parentUUID, this.this$0.getFolderUUID())) {
                        InventoryDB db = this.this$0.getDb();
                        UUID uuid = this.entry.parentUUID;
                        Intrinsics.checkNotNull(uuid);
                        SLInventoryEntry parentEntry = db.findEntry(uuid);
                        this.entry.parent_id = parentEntry != null ? parentEntry.get_id() : 0L;
                    } else {
                        this.entry.parent_id = this.this$0.getFolderEntry().get_id();
                    }
                    break;
                case 10:
                    if (!lsdNode.isInt()) {
                        this.entry.assetType = SLAssetType.INSTANCE.getByString(lsdNode.asString()).getTypeCode();
                    } else {
                        this.entry.assetType = lsdNode.asInt();
                    }
                    break;
            }
        }
    }

    /* JADX INFO: compiled from: SLAIS3FetchRequest.kt */
    @Metadata(d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0002\b\r\b\u0086\u0081\u0002\u0018\u0000 \r2\b\u0012\u0004\u0012\u00020\u00000\u0001:\u0001\rB\u0007\b\u0002¢\u0006\u0002\u0010\u0002j\u0002\b\u0003j\u0002\b\u0004j\u0002\b\u0005j\u0002\b\u0006j\u0002\b\u0007j\u0002\b\bj\u0002\b\tj\u0002\b\nj\u0002\b\u000bj\u0002\b\f¨\u0006\u000e"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/inventory/SLAIS3FetchRequest$ItemValueKey;", "", "(Ljava/lang/String;I)V", "item_id", "NAME", "parent_id", "agent_id", "type", "inv_type", "desc", "flags", "created_at", "asset_id", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public enum ItemValueKey {
        item_id,
        NAME,
        parent_id,
        agent_id,
        type,
        inv_type,
        desc,
        flags,
        created_at,
        asset_id;

        private static final Map<String, ItemValueKey> tagMap;
        private static final /* synthetic */ ItemValueKey[] $VALUES = values();
        private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

        /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
        public static final Companion INSTANCE = new Companion(null);

        public static EnumEntries<ItemValueKey> getEntries() {
            return $ENTRIES;
        }

        static {
            ItemValueKey[] itemValueKeyArrValues = values();
            int capacity$iv = RangesKt.coerceAtLeast(MapsKt.mapCapacity(itemValueKeyArrValues.length), 16);
            Map destination$iv$iv = new LinkedHashMap(capacity$iv);
            for (ItemValueKey itemValueKey : itemValueKeyArrValues) {
                String lowerCase = itemValueKey.name().toLowerCase(Locale.ROOT);
                Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
                destination$iv$iv.put(lowerCase, itemValueKey);
            }
            tagMap = destination$iv$iv;
        }

        /* JADX INFO: compiled from: SLAIS3FetchRequest.kt */
        @Metadata(d1 = {"\u0000\u001c\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010$\n\u0002\u0010\u000e\n\u0002\u0018\u0002\n\u0002\b\u0003\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0010\u0010\u0007\u001a\u0004\u0018\u00010\u00062\u0006\u0010\b\u001a\u00020\u0005R\u001a\u0010\u0003\u001a\u000e\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\u00060\u0004X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\t"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/inventory/SLAIS3FetchRequest$ItemValueKey$Companion;", "", "()V", "tagMap", "", "", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLAIS3FetchRequest$ItemValueKey;", "byTag", "tag", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
        public static final class Companion {
            public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
                this();
            }

            private Companion() {
            }

            public final ItemValueKey byTag(String tag) {
                Intrinsics.checkNotNullParameter(tag, "tag");
                return (ItemValueKey) ItemValueKey.tagMap.get(tag);
            }
        }
    }

    /* JADX INFO: compiled from: SLAIS3FetchRequest.kt */
    @Metadata(d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0002\b\r\b\u0086\u0081\u0002\u0018\u0000 \r2\b\u0012\u0004\u0012\u00020\u00000\u0001:\u0001\rB\u0007\b\u0002¢\u0006\u0002\u0010\u0002j\u0002\b\u0003j\u0002\b\u0004j\u0002\b\u0005j\u0002\b\u0006j\u0002\b\u0007j\u0002\b\bj\u0002\b\tj\u0002\b\nj\u0002\b\u000bj\u0002\b\f¨\u0006\u000e"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/inventory/SLAIS3FetchRequest$PermissionsValueKey;", "", "(Ljava/lang/String;I)V", "creator_id", "group_id", "owner_id", "last_owner_id", "is_owner_group", "base_mask", "owner_mask", "next_owner_mask", "group_mask", "everyone_mask", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public enum PermissionsValueKey {
        creator_id,
        group_id,
        owner_id,
        last_owner_id,
        is_owner_group,
        base_mask,
        owner_mask,
        next_owner_mask,
        group_mask,
        everyone_mask;

        private static final Map<String, PermissionsValueKey> tagMap;
        private static final /* synthetic */ PermissionsValueKey[] $VALUES = values();
        private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

        /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
        public static final Companion INSTANCE = new Companion(null);

        public static EnumEntries<PermissionsValueKey> getEntries() {
            return $ENTRIES;
        }

        static {
            PermissionsValueKey[] permissionsValueKeyArrValues = values();
            int capacity$iv = RangesKt.coerceAtLeast(MapsKt.mapCapacity(permissionsValueKeyArrValues.length), 16);
            Map destination$iv$iv = new LinkedHashMap(capacity$iv);
            for (PermissionsValueKey permissionsValueKey : permissionsValueKeyArrValues) {
                destination$iv$iv.put(permissionsValueKey.name(), permissionsValueKey);
            }
            tagMap = destination$iv$iv;
        }

        /* JADX INFO: compiled from: SLAIS3FetchRequest.kt */
        @Metadata(d1 = {"\u0000\u001c\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010$\n\u0002\u0010\u000e\n\u0002\u0018\u0002\n\u0002\b\u0003\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0010\u0010\u0007\u001a\u0004\u0018\u00010\u00062\u0006\u0010\b\u001a\u00020\u0005R\u001a\u0010\u0003\u001a\u000e\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\u00060\u0004X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\t"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/inventory/SLAIS3FetchRequest$PermissionsValueKey$Companion;", "", "()V", "tagMap", "", "", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLAIS3FetchRequest$PermissionsValueKey;", "byTag", "tag", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
        public static final class Companion {
            public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
                this();
            }

            private Companion() {
            }

            public final PermissionsValueKey byTag(String tag) {
                Intrinsics.checkNotNullParameter(tag, "tag");
                return (PermissionsValueKey) PermissionsValueKey.tagMap.get(tag);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: compiled from: SLAIS3FetchRequest.kt */
    @Metadata(d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\b\u0082\u0004\u0018\u00002\u00020\u0001B\u0011\u0012\n\u0010\u0002\u001a\u00060\u0003R\u00020\u0004¢\u0006\u0002\u0010\u0005J\u0012\u0010\b\u001a\u00020\t2\b\u0010\n\u001a\u0004\u0018\u00010\u000bH\u0016R\u0012\u0010\u0002\u001a\u00060\u0003R\u00020\u0004X\u0082\u0004¢\u0006\u0002\n\u0000R\u0012\u0010\u0006\u001a\u00060\u0007R\u00020\u0004X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\f"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/inventory/SLAIS3FetchRequest$RootContentHandler;", "Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDStreamingParser$LLSDDefaultContentHandler;", "commitThread", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLAIS3FetchRequest$DatabaseCommitThread;", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLAIS3FetchRequest;", "(Lcom/lumiyaviewer/lumiya/slproto/inventory/SLAIS3FetchRequest;Lcom/lumiyaviewer/lumiya/slproto/inventory/SLAIS3FetchRequest$DatabaseCommitThread;)V", "folderDataContentHandler", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLAIS3FetchRequest$FolderDataContentHandler;", "onMapBegin", "Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDStreamingParser$LLSDContentHandler;", "str", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    static final class RootContentHandler extends LLSDStreamingParser.LLSDDefaultContentHandler {
        private final DatabaseCommitThread commitThread;
        private final FolderDataContentHandler folderDataContentHandler;
        final /* synthetic */ SLAIS3FetchRequest this$0;

        public RootContentHandler(SLAIS3FetchRequest this$0, DatabaseCommitThread commitThread) {
            Intrinsics.checkNotNullParameter(commitThread, "commitThread");
            this.this$0 = this$0;
            this.commitThread = commitThread;
            this.folderDataContentHandler = new FolderDataContentHandler(this.this$0, this.commitThread);
        }

        @Override // com.lumiyaviewer.lumiya.slproto.llsd.LLSDStreamingParser.LLSDDefaultContentHandler, com.lumiyaviewer.lumiya.slproto.llsd.LLSDStreamingParser.LLSDContentHandler
        public LLSDStreamingParser.LLSDContentHandler onMapBegin(String str) {
            final SLAIS3FetchRequest sLAIS3FetchRequest = this.this$0;
            return new LLSDStreamingParser.LLSDDefaultContentHandler() { // from class: com.lumiyaviewer.lumiya.slproto.inventory.SLAIS3FetchRequest$RootContentHandler$onMapBegin$1
                @Override // com.lumiyaviewer.lumiya.slproto.llsd.LLSDStreamingParser.LLSDDefaultContentHandler, com.lumiyaviewer.lumiya.slproto.llsd.LLSDStreamingParser.LLSDContentHandler
                public LLSDStreamingParser.LLSDContentHandler onArrayBegin(String str2) {
                    if (Intrinsics.areEqual(str2, "folders")) {
                        final SLAIS3FetchRequest sLAIS3FetchRequest2 = sLAIS3FetchRequest;
                        final SLAIS3FetchRequest.RootContentHandler rootContentHandler = RootContentHandler.this;
                        return new LLSDStreamingParser.LLSDDefaultContentHandler() { // from class: com.lumiyaviewer.lumiya.slproto.inventory.SLAIS3FetchRequest$RootContentHandler$onMapBegin$1$onArrayBegin$1
                            @Override // com.lumiyaviewer.lumiya.slproto.llsd.LLSDStreamingParser.LLSDDefaultContentHandler, com.lumiyaviewer.lumiya.slproto.llsd.LLSDStreamingParser.LLSDContentHandler
                            public LLSDStreamingParser.LLSDContentHandler onMapBegin(String str3) {
                                return new SLAIS3FetchRequest.FolderDataContentHandler(sLAIS3FetchRequest2, rootContentHandler.commitThread);
                            }
                        };
                    }
                    if (Intrinsics.areEqual(str2, "categories") || Intrinsics.areEqual(str2, "items")) {
                        return RootContentHandler.this.folderDataContentHandler.onArrayBegin(str2);
                    }
                    return super.onArrayBegin(str2);
                }

                @Override // com.lumiyaviewer.lumiya.slproto.llsd.LLSDStreamingParser.LLSDDefaultContentHandler, com.lumiyaviewer.lumiya.slproto.llsd.LLSDStreamingParser.LLSDContentHandler
                public void onPrimitiveValue(String str2, LLSDNode lsdNode) {
                    Intrinsics.checkNotNullParameter(lsdNode, "lsdNode");
                    RootContentHandler.this.folderDataContentHandler.onPrimitiveValue(str2, lsdNode);
                }

                @Override // com.lumiyaviewer.lumiya.slproto.llsd.LLSDStreamingParser.LLSDDefaultContentHandler, com.lumiyaviewer.lumiya.slproto.llsd.LLSDStreamingParser.LLSDContentHandler
                public void onMapEnd(String str2) {
                    RootContentHandler.this.folderDataContentHandler.onMapEnd(str2);
                }
            };
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void httpRequest$lambda$0(SLAIS3FetchRequest this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        boolean success = false;
        boolean cancelled = true;
        try {
            long startTime = System.currentTimeMillis();
            String requestUrl = (KtTextDefaults.endsWith$default(this$0.capURL, "/", false, 2, (Object) null) ? new StringBuilder().append(this$0.capURL).append("category/").append(this$0.getFolderUUID()) : new StringBuilder().append(this$0.capURL).append("/category/").append(this$0.getFolderUUID())).toString();
            Debug.Printf("AIS3Fetch: Going to fetch folder %s from %s", this$0.getFolderUUID(), requestUrl);
            LLSDStreamingXMLRequest request = new LLSDStreamingXMLRequest();
            this$0.streamingXmlReqRef.set(request);
            for (int attempt = 0; attempt < 3; attempt++) {
                DatabaseCommitThread commitThread = this$0.new DatabaseCommitThread();
                try {
                    try {
                        commitThread.start();
                        Debug.Printf("AIS3Fetch: Starting HTTP GET request for folder %s (attempt %d)", this$0.getFolderUUID(), Integer.valueOf(attempt));
                        request.PerformRequest(requestUrl, null, new RootContentHandler(this$0, commitThread));
                        Debug.Printf("AIS3Fetch: done parsing, waiting for commit thread", new Object[0]);
                        commitThread.stopAndWait(true);
                        Debug.Printf("AIS3Fetch: commit thread finished", new Object[0]);
                        success = true;
                    } catch (Exception e) {
                        Debug.Warning(e);
                        commitThread.stopAndWait(false);
                    }
                } catch (LLSDXMLException e2) {
                    Debug.Warning(e2);
                    commitThread.stopAndWait(false);
                }
                if (success || Thread.interrupted() || this$0.isCancelled.get()) {
                    break;
                }
            }
            Debug.Printf("AIS3Fetch: Fetched folder %s (fetch time = %d)", this$0.getFolderUUID(), Long.valueOf(System.currentTimeMillis() - startTime));
            this$0.streamingXmlReqRef.set(null);
        } catch (Exception e4) {
            Debug.Warning(e4);
        }
        if (!Thread.interrupted() && !this$0.isCancelled.get()) {
            cancelled = false;
        }
        Debug.Printf("AIS3Fetch: done processing folder %s: success %b cancelled %b", this$0.getFolderUUID(), Boolean.valueOf(success), Boolean.valueOf(cancelled));
        this$0.completeFetch(success, cancelled);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.inventory.SLInventoryFetchRequest
    public void cancel() {
        this.isCancelled.set(true);
        LLSDStreamingXMLRequest req = this.streamingXmlReqRef.get();
        if (req != null) {
            req.InterruptRequest();
        }
        Future<?> andSet = this.futureRef.getAndSet(null);
        if (andSet != null) {
            andSet.cancel(true);
        }
    }

    @Override // com.lumiyaviewer.lumiya.slproto.inventory.SLInventoryFetchRequest
    public void start() {
        if (this.isCancelled.get() || this.futureRef.get() != null) {
            return;
        }
        this.futureRef.set(GenericHTTPExecutor.INSTANCE.getInstance().submit(this.httpRequest));
    }
}
