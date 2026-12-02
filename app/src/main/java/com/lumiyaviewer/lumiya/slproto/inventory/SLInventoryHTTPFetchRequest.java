package com.lumiyaviewer.lumiya.slproto.inventory;

import android.database.sqlite.SQLiteStatement;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.orm.DBObject;
import com.lumiyaviewer.lumiya.orm.InventoryDB;
import com.lumiyaviewer.lumiya.slproto.https.GenericHTTPExecutor;
import com.lumiyaviewer.lumiya.slproto.https.LLSDStreamingXMLRequest;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDStreamingParser;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDXMLException;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDArray;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDBoolean;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDMap;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDUUID;
import java.io.IOException;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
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
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;

/* JADX INFO: compiled from: SLInventoryHTTPFetchRequest.kt */
/* JADX INFO: loaded from: classes17.dex */
@Metadata(d1 = {"\u0000B\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u000b\u0018\u00002\u00020\u0001:\b\u0017\u0018\u0019\u001a\u001b\u001c\u001d\u001eB\u001f\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007¢\u0006\u0002\u0010\bJ\b\u0010\u0013\u001a\u00020\u0014H\u0016J\b\u0010\u0015\u001a\u00020\u0014H\u0002J\b\u0010\u0016\u001a\u00020\u0014H\u0016R\u000e\u0010\t\u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\n\u001a\u000e\u0012\n\u0012\b\u0012\u0002\b\u0003\u0018\u00010\f0\u000bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u000eX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\u0010X\u0082\u0004¢\u0006\u0002\n\u0000R\u0016\u0010\u0011\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\u00120\u000bX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u001f"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryHTTPFetchRequest;", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryFetchRequest;", "sLInventory", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventory;", "uuid", "Ljava/util/UUID;", "str", "", "(Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventory;Ljava/util/UUID;Ljava/lang/String;)V", "capURL", "futureRef", "Ljava/util/concurrent/atomic/AtomicReference;", "Ljava/util/concurrent/Future;", "httpRequest", "Ljava/lang/Runnable;", "isCancelled", "Ljava/util/concurrent/atomic/AtomicBoolean;", "streamingXmlReqRef", "Lcom/lumiyaviewer/lumiya/slproto/https/LLSDStreamingXMLRequest;", "cancel", "", "runHttpFetch", "start", "DatabaseCommitThread", "FolderDataContentHandler", "FolderEntryContentHandler", "FolderValueKey", "ItemEntryContentHandler", "ItemValueKey", "PermissionsValueKey", "RootContentHandler", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class SLInventoryHTTPFetchRequest extends SLInventoryFetchRequest {
    private final String capURL;
    private final AtomicReference<Future<?>> futureRef;
    private final Runnable httpRequest;
    private final AtomicBoolean isCancelled;
    private final AtomicReference<LLSDStreamingXMLRequest> streamingXmlReqRef;

    /* JADX INFO: Access modifiers changed from: private */
    public static final void httpRequest$lambda$0(SLInventoryHTTPFetchRequest this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.runHttpFetch();
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public SLInventoryHTTPFetchRequest(SLInventory sLInventory, UUID uuid, String str) throws SLInventory.NoInventoryItemException {
        super(sLInventory, uuid);
        Intrinsics.checkNotNullParameter(sLInventory, "sLInventory");
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        Intrinsics.checkNotNullParameter(str, "str");
        this.futureRef = new AtomicReference<>(null);
        this.isCancelled = new AtomicBoolean(false);
        this.streamingXmlReqRef = new AtomicReference<>(null);
        this.httpRequest = new Runnable() { // from class: com.lumiyaviewer.lumiya.slproto.inventory.SLInventoryHTTPFetchRequest$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                SLInventoryHTTPFetchRequest.httpRequest$lambda$0(SLInventoryHTTPFetchRequest.this);
            }
        };
        this.capURL = str;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: compiled from: SLInventoryHTTPFetchRequest.kt */
    @Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0005\b\u0082\u0004\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002J\u000e\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\u0007J\b\u0010\f\u001a\u00020\nH\u0016J\u000e\u0010\r\u001a\u00020\n2\u0006\u0010\u000e\u001a\u00020\u0004R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0005\u001a\b\u0012\u0004\u0012\u00020\u00070\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u000f"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryHTTPFetchRequest$DatabaseCommitThread;", "Ljava/lang/Thread;", "(Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryHTTPFetchRequest;)V", "aborted", "", "commitEntryQueue", "Ljava/util/concurrent/BlockingQueue;", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryEntry;", "stopEntry", "addEntry", "", "sLInventoryEntry", "run", "stopAndWait", "z", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    final class DatabaseCommitThread extends Thread {
        private volatile boolean aborted;
        private final BlockingQueue<SLInventoryEntry> commitEntryQueue = new LinkedBlockingQueue(100);
        private final SLInventoryEntry stopEntry = new SLInventoryEntry();

        public DatabaseCommitThread() {
        }

        public final void addEntry(SLInventoryEntry sLInventoryEntry) {
            Intrinsics.checkNotNullParameter(sLInventoryEntry, "sLInventoryEntry");
            try {
                this.commitEntryQueue.put(sLInventoryEntry);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        @Override // java.lang.Thread, java.lang.Runnable
        public void run() {
            boolean success;
            SQLiteStatement insertStatement = null;
            SQLiteStatement updateStatement = null;
            boolean inTransaction = false;
            int yieldCounter = 0;
            HashSet seenUUIDs = new HashSet();
            while (!Thread.interrupted()) {
                try {
                    SLInventoryEntry entry = this.commitEntryQueue.poll();
                    if (entry == null) {
                        if (inTransaction) {
                            SLInventoryHTTPFetchRequest.this.getDb().setTransactionSuccessful();
                            SLInventoryHTTPFetchRequest.this.getDb().endTransaction();
                            inTransaction = false;
                            yieldCounter = 0;
                        }
                        entry = this.commitEntryQueue.take();
                    }
                    if (entry == this.stopEntry) {
                        break;
                    }
                    if (!inTransaction) {
                        SLInventoryHTTPFetchRequest.this.getDb().beginTransaction();
                        inTransaction = true;
                    }
                    yieldCounter++;
                    if (yieldCounter >= 16) {
                        SLInventoryHTTPFetchRequest.this.getDb().yieldIfContendedSafely();
                        yieldCounter = 0;
                    }
                    seenUUIDs.add(entry.uuid);
                    if (insertStatement == null) {
                        insertStatement = SLInventoryEntry.INSTANCE.getInsertStatement(SLInventoryHTTPFetchRequest.this.getDb().getDb());
                    }
                    if (updateStatement == null) {
                        updateStatement = SLInventoryEntry.INSTANCE.getUpdateStatement(SLInventoryHTTPFetchRequest.this.getDb().getDb());
                    }
                    Intrinsics.checkNotNull(updateStatement);
                    Intrinsics.checkNotNull(insertStatement);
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
                Debug.Printf("InvFetch: commit thread ending transaction (success: %s, count %d).", success ? "true" : "false", Integer.valueOf(seenUUIDs.size()));
                SLInventoryHTTPFetchRequest.this.getDb().setTransactionSuccessful();
                SLInventoryHTTPFetchRequest.this.getDb().endTransaction();
            }
            if (insertStatement != null) {
                insertStatement.close();
            }
            if (updateStatement != null) {
                updateStatement.close();
            }
            if (success && !this.aborted) {
                Debug.Printf("InvFetch: commit thread successful, calling retainChildren.", new Object[0]);
                try {
                    SLInventoryHTTPFetchRequest.this.getDb().retainChildren(SLInventoryHTTPFetchRequest.this.getFolderId(), seenUUIDs);
                } catch (Throwable th) {
                    throw new RuntimeException(th);
                }
            }
        }

        public final void stopAndWait(boolean z) throws InterruptedException {
            if (!z) {
                this.aborted = true;
            }
            this.commitEntryQueue.put(this.stopEntry);
            join();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: compiled from: SLInventoryHTTPFetchRequest.kt */
    @Metadata(d1 = {"\u0000<\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\b\u0082\u0004\u0018\u00002\u00020\u0001B\u0011\u0012\n\u0010\u0002\u001a\u00060\u0003R\u00020\u0004¢\u0006\u0002\u0010\u0005J\u0012\u0010\n\u001a\u00020\u000b2\b\u0010\f\u001a\u0004\u0018\u00010\rH\u0016J\u0012\u0010\u000e\u001a\u00020\u000f2\b\u0010\f\u001a\u0004\u0018\u00010\rH\u0016J\u001a\u0010\u0010\u001a\u00020\u000f2\b\u0010\f\u001a\u0004\u0018\u00010\r2\u0006\u0010\u0011\u001a\u00020\u0012H\u0016R\u0012\u0010\u0002\u001a\u00060\u0003R\u00020\u0004X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0006\u001a\u0004\u0018\u00010\u0007X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\tX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u0013"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryHTTPFetchRequest$FolderDataContentHandler;", "Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDStreamingParser$LLSDDefaultContentHandler;", "commitThread", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryHTTPFetchRequest$DatabaseCommitThread;", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryHTTPFetchRequest;", "(Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryHTTPFetchRequest;Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryHTTPFetchRequest$DatabaseCommitThread;)V", "gotUUID", "Ljava/util/UUID;", "gotVersion", "", "onArrayBegin", "Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDStreamingParser$LLSDContentHandler;", "str", "", "onMapEnd", "", "onPrimitiveValue", "lLSDNode", "Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDNode;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    final class FolderDataContentHandler extends LLSDStreamingParser.LLSDDefaultContentHandler {
        private final DatabaseCommitThread commitThread;
        private UUID gotUUID;
        private int gotVersion;
        final /* synthetic */ SLInventoryHTTPFetchRequest this$0;

        public FolderDataContentHandler(SLInventoryHTTPFetchRequest this$0, DatabaseCommitThread commitThread) {
            Intrinsics.checkNotNullParameter(commitThread, "commitThread");
            this.this$0 = this$0;
            this.commitThread = commitThread;
        }

        @Override // com.lumiyaviewer.lumiya.slproto.llsd.LLSDStreamingParser.LLSDDefaultContentHandler, com.lumiyaviewer.lumiya.slproto.llsd.LLSDStreamingParser.LLSDContentHandler
        public LLSDStreamingParser.LLSDContentHandler onArrayBegin(String str) {
            if (Intrinsics.areEqual(str, "categories")) {
                final SLInventoryHTTPFetchRequest sLInventoryHTTPFetchRequest = this.this$0;
                return new LLSDStreamingParser.LLSDDefaultContentHandler() { // from class: com.lumiyaviewer.lumiya.slproto.inventory.SLInventoryHTTPFetchRequest$FolderDataContentHandler$onArrayBegin$1
                    @Override // com.lumiyaviewer.lumiya.slproto.llsd.LLSDStreamingParser.LLSDDefaultContentHandler, com.lumiyaviewer.lumiya.slproto.llsd.LLSDStreamingParser.LLSDContentHandler
                    public LLSDStreamingParser.LLSDContentHandler onMapBegin(String str2) {
                        return new FolderEntryContentHandler(sLInventoryHTTPFetchRequest, FolderDataContentHandler.this.commitThread);
                    }
                };
            }
            if (Intrinsics.areEqual(str, "items")) {
                final SLInventoryHTTPFetchRequest sLInventoryHTTPFetchRequest2 = this.this$0;
                return new LLSDStreamingParser.LLSDDefaultContentHandler() { // from class: com.lumiyaviewer.lumiya.slproto.inventory.SLInventoryHTTPFetchRequest$FolderDataContentHandler$onArrayBegin$2
                    @Override // com.lumiyaviewer.lumiya.slproto.llsd.LLSDStreamingParser.LLSDDefaultContentHandler, com.lumiyaviewer.lumiya.slproto.llsd.LLSDStreamingParser.LLSDContentHandler
                    public LLSDStreamingParser.LLSDContentHandler onMapBegin(String str2) {
                        return new ItemEntryContentHandler(sLInventoryHTTPFetchRequest2, FolderDataContentHandler.this.commitThread);
                    }
                };
            }
            return super.onArrayBegin(str);
        }

        @Override // com.lumiyaviewer.lumiya.slproto.llsd.LLSDStreamingParser.LLSDDefaultContentHandler, com.lumiyaviewer.lumiya.slproto.llsd.LLSDStreamingParser.LLSDContentHandler
        public void onMapEnd(String str) {
            if (this.gotUUID == null || !Intrinsics.areEqual(this.gotUUID, this.this$0.getFolderUUID()) || this.gotVersion == this.this$0.getFolderEntry().version) {
                return;
            }
            this.this$0.getFolderEntry().version = this.gotVersion;
            this.commitThread.addEntry(this.this$0.getFolderEntry());
        }

        @Override // com.lumiyaviewer.lumiya.slproto.llsd.LLSDStreamingParser.LLSDDefaultContentHandler, com.lumiyaviewer.lumiya.slproto.llsd.LLSDStreamingParser.LLSDContentHandler
        public void onPrimitiveValue(String str, LLSDNode lLSDNode) {
            Intrinsics.checkNotNullParameter(lLSDNode, "lLSDNode");
            Debug.Printf("InvFetch: FolderDataContentHandler: key '%s' value '%s'", str, lLSDNode);
            if (Intrinsics.areEqual(str, "version")) {
                this.gotVersion = lLSDNode.asInt();
            } else if (Intrinsics.areEqual(str, "folder_id")) {
                this.gotUUID = lLSDNode.asUUID();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: compiled from: SLInventoryHTTPFetchRequest.kt */
    @Metadata(d1 = {"\u00000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\b\u0082\u0004\u0018\u00002\u00020\u0001B\u0011\u0012\n\u0010\u0002\u001a\u00060\u0003R\u00020\u0004¢\u0006\u0002\u0010\u0005J\u0012\u0010\b\u001a\u00020\t2\b\u0010\n\u001a\u0004\u0018\u00010\u000bH\u0016J\u001a\u0010\f\u001a\u00020\t2\b\u0010\n\u001a\u0004\u0018\u00010\u000b2\u0006\u0010\r\u001a\u00020\u000eH\u0016R\u0012\u0010\u0002\u001a\u00060\u0003R\u00020\u0004X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u000f"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryHTTPFetchRequest$FolderEntryContentHandler;", "Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDStreamingParser$LLSDDefaultContentHandler;", "commitThread", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryHTTPFetchRequest$DatabaseCommitThread;", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryHTTPFetchRequest;", "(Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryHTTPFetchRequest;Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryHTTPFetchRequest$DatabaseCommitThread;)V", "entry", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryEntry;", "onMapEnd", "", "str", "", "onPrimitiveValue", "lLSDNode", "Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDNode;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    final class FolderEntryContentHandler extends LLSDStreamingParser.LLSDDefaultContentHandler {
        private final DatabaseCommitThread commitThread;
        private final SLInventoryEntry entry;
        final /* synthetic */ SLInventoryHTTPFetchRequest this$0;

        /* JADX INFO: compiled from: SLInventoryHTTPFetchRequest.kt */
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
                    iArr[FolderValueKey.name_.ordinal()] = 4;
                } catch (NoSuchFieldError e4) {
                }
                try {
                    iArr[FolderValueKey.parent_id.ordinal()] = 5;
                } catch (NoSuchFieldError e5) {
                }
                try {
                    iArr[FolderValueKey.preferred_type.ordinal()] = 6;
                } catch (NoSuchFieldError e6) {
                }
                try {
                    iArr[FolderValueKey.type.ordinal()] = 7;
                } catch (NoSuchFieldError e7) {
                }
                try {
                    iArr[FolderValueKey.type_default.ordinal()] = 8;
                } catch (NoSuchFieldError e8) {
                }
                try {
                    iArr[FolderValueKey.version.ordinal()] = 9;
                } catch (NoSuchFieldError e9) {
                }
                $EnumSwitchMapping$0 = iArr;
            }
        }

        public FolderEntryContentHandler(SLInventoryHTTPFetchRequest this$0, DatabaseCommitThread commitThread) {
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
        public void onPrimitiveValue(String str, LLSDNode lLSDNode) {
            Intrinsics.checkNotNullParameter(lLSDNode, "lLSDNode");
            FolderValueKey byTag = FolderValueKey.INSTANCE.byTag(str);
            if (byTag == null) {
                Debug.Printf("InvFetch: Folder unknown key '%s'", str);
            }
            switch (WhenMappings.$EnumSwitchMapping$0[byTag.ordinal()]) {
                case 1:
                    this.entry.agentUUID = lLSDNode.asUUID();
                    break;
                case 2:
                    this.entry.uuid = lLSDNode.asUUID();
                    break;
                case 3:
                    this.entry.uuid = lLSDNode.asUUID();
                    break;
                case 4:
                    this.entry.name = lLSDNode.asString();
                    break;
                case 5:
                    this.entry.parentUUID = lLSDNode.asUUID();
                    if (!Intrinsics.areEqual(this.entry.parentUUID, this.this$0.getFolderUUID())) {
                        InventoryDB db = this.this$0.getDb();
                        UUID uuid = this.entry.parentUUID;
                        Intrinsics.checkNotNull(uuid);
                        SLInventoryEntry findEntry = db.findEntry(uuid);
                        this.entry.parent_id = findEntry != null ? findEntry.get_id() : 0L;
                    } else {
                        this.entry.parent_id = this.this$0.getFolderEntry().get_id();
                    }
                    break;
                case 7:
                    if (!lLSDNode.isInt()) {
                        SLAssetType byString = SLAssetType.INSTANCE.getByString(lLSDNode.asString());
                        if (byString == SLAssetType.AT_UNKNOWN) {
                            this.entry.typeDefault = SLInventoryType.INSTANCE.getByString(lLSDNode.asString()).getTypeCode();
                        } else {
                            this.entry.typeDefault = byString.getInventoryType().getTypeCode();
                        }
                    } else {
                        this.entry.typeDefault = lLSDNode.asInt();
                    }
                    break;
                case 8:
                    this.entry.typeDefault = lLSDNode.asInt();
                    break;
                case 9:
                    this.entry.version = lLSDNode.asInt();
                    break;
            }
        }
    }

    /* JADX INFO: compiled from: SLInventoryHTTPFetchRequest.kt */
    @Metadata(d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u000e\b\u0082\u0081\u0002\u0018\u0000 \u00102\b\u0012\u0004\u0012\u00020\u00000\u0001:\u0001\u0010B\u000f\b\u0002\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0005\u0010\u0006j\u0002\b\u0007j\u0002\b\bj\u0002\b\tj\u0002\b\nj\u0002\b\u000bj\u0002\b\fj\u0002\b\rj\u0002\b\u000ej\u0002\b\u000f¨\u0006\u0011"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryHTTPFetchRequest$FolderValueKey;", "", "tag", "", "(Ljava/lang/String;ILjava/lang/String;)V", "getTag", "()Ljava/lang/String;", "category_id", "folder_id", "agent_id", "name_", "type_default", "type", "version", "parent_id", "preferred_type", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private enum FolderValueKey {
        category_id("category_id"),
        folder_id("folder_id"),
        agent_id("agent_id"),
        name_("name"),
        type_default("type_default"),
        type("type"),
        version("version"),
        parent_id("parent_id"),
        preferred_type("preferred_type");

        private static final Map<String, FolderValueKey> tagMap;
        private final String tag;
        private static final /* synthetic */ FolderValueKey[] $VALUES = values();
        private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

        /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
        public static final Companion INSTANCE = new Companion(null);

        @JvmStatic
        public static final FolderValueKey byTag(String str) {
            return INSTANCE.byTag(str);
        }

        public static EnumEntries<FolderValueKey> getEntries() {
            return $ENTRIES;
        }

        @JvmStatic
        public static final FolderValueKey[] valuesCustom() {
            return INSTANCE.valuesCustom();
        }

        FolderValueKey(String tag) {
            this.tag = tag;
        }

        public final String getTag() {
            return this.tag;
        }

        static {
            FolderValueKey[] folderValueKeyArrValuesCustom = INSTANCE.valuesCustom();
            int capacity$iv = RangesKt.coerceAtLeast(MapsKt.mapCapacity(folderValueKeyArrValuesCustom.length), 16);
            Map destination$iv$iv = new LinkedHashMap(capacity$iv);
            for (FolderValueKey folderValueKey : folderValueKeyArrValuesCustom) {
                destination$iv$iv.put(folderValueKey.tag, folderValueKey);
            }
            tagMap = destination$iv$iv;
        }

        /* JADX INFO: compiled from: SLInventoryHTTPFetchRequest.kt */
        @Metadata(d1 = {"\u0000$\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010$\n\u0002\u0010\u000e\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0011\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0014\u0010\u0007\u001a\u0004\u0018\u00010\u00062\b\u0010\b\u001a\u0004\u0018\u00010\u0005H\u0007J\u0013\u0010\t\u001a\b\u0012\u0004\u0012\u00020\u00060\nH\u0007¢\u0006\u0002\u0010\u000bR\u001a\u0010\u0003\u001a\u000e\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\u00060\u0004X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\f"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryHTTPFetchRequest$FolderValueKey$Companion;", "", "()V", "tagMap", "", "", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryHTTPFetchRequest$FolderValueKey;", "byTag", "str", "valuesCustom", "", "()[Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryHTTPFetchRequest$FolderValueKey;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
        public static final class Companion {
            public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
                this();
            }

            private Companion() {
            }

            @JvmStatic
            public final FolderValueKey byTag(String str) {
                return (FolderValueKey) FolderValueKey.tagMap.get(str);
            }

            @JvmStatic
            public final FolderValueKey[] valuesCustom() {
                return FolderValueKey.values();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: compiled from: SLInventoryHTTPFetchRequest.kt */
    @Metadata(d1 = {"\u00008\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\b\u0082\u0004\u0018\u00002\u00020\u0001B\u0011\u0012\n\u0010\u0002\u001a\u00060\u0003R\u00020\u0004¢\u0006\u0002\u0010\u0005J\u0012\u0010\u000b\u001a\u00020\t2\b\u0010\f\u001a\u0004\u0018\u00010\rH\u0016J\u0012\u0010\u000e\u001a\u00020\u000f2\b\u0010\f\u001a\u0004\u0018\u00010\rH\u0016J\u001a\u0010\u0010\u001a\u00020\u000f2\b\u0010\f\u001a\u0004\u0018\u00010\r2\u0006\u0010\u0011\u001a\u00020\u0012H\u0016R\u0012\u0010\u0002\u001a\u00060\u0003R\u00020\u0004X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\tX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\tX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0013"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryHTTPFetchRequest$ItemEntryContentHandler;", "Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDStreamingParser$LLSDDefaultContentHandler;", "commitThread", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryHTTPFetchRequest$DatabaseCommitThread;", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryHTTPFetchRequest;", "(Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryHTTPFetchRequest;Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryHTTPFetchRequest$DatabaseCommitThread;)V", "entry", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryEntry;", "permissionsHandler", "Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDStreamingParser$LLSDContentHandler;", "saleInfoHandler", "onMapBegin", "str", "", "onMapEnd", "", "onPrimitiveValue", "lLSDNode", "Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDNode;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    final class ItemEntryContentHandler extends LLSDStreamingParser.LLSDDefaultContentHandler {
        private final DatabaseCommitThread commitThread;
        private final SLInventoryEntry entry;
        private final LLSDStreamingParser.LLSDContentHandler permissionsHandler;
        private final LLSDStreamingParser.LLSDContentHandler saleInfoHandler;
        final /* synthetic */ SLInventoryHTTPFetchRequest this$0;

        /* JADX INFO: compiled from: SLInventoryHTTPFetchRequest.kt */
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
                    iArr[ItemValueKey.name_.ordinal()] = 8;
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

        public ItemEntryContentHandler(SLInventoryHTTPFetchRequest this$0, DatabaseCommitThread commitThread) {
            Intrinsics.checkNotNullParameter(commitThread, "commitThread");
            this.this$0 = this$0;
            this.commitThread = commitThread;
            this.entry = new SLInventoryEntry();
            this.permissionsHandler = new LLSDStreamingParser.LLSDDefaultContentHandler() { // from class: com.lumiyaviewer.lumiya.slproto.inventory.SLInventoryHTTPFetchRequest$ItemEntryContentHandler$permissionsHandler$1

                /* JADX INFO: compiled from: SLInventoryHTTPFetchRequest.kt */
                @Metadata(k = 3, mv = {1, 9, 0}, xi = 48)
                public /* synthetic */ class WhenMappings {
                    public static final /* synthetic */ int[] $EnumSwitchMapping$0;

                    static {
                        int[] iArr = new int[SLInventoryHTTPFetchRequest.PermissionsValueKey.values().length];
                        try {
                            iArr[SLInventoryHTTPFetchRequest.PermissionsValueKey.base_mask.ordinal()] = 1;
                        } catch (NoSuchFieldError e) {
                        }
                        try {
                            iArr[SLInventoryHTTPFetchRequest.PermissionsValueKey.creator_id.ordinal()] = 2;
                        } catch (NoSuchFieldError e2) {
                        }
                        try {
                            iArr[SLInventoryHTTPFetchRequest.PermissionsValueKey.everyone_mask.ordinal()] = 3;
                        } catch (NoSuchFieldError e3) {
                        }
                        try {
                            iArr[SLInventoryHTTPFetchRequest.PermissionsValueKey.group_id.ordinal()] = 4;
                        } catch (NoSuchFieldError e4) {
                        }
                        try {
                            iArr[SLInventoryHTTPFetchRequest.PermissionsValueKey.group_mask.ordinal()] = 5;
                        } catch (NoSuchFieldError e5) {
                        }
                        try {
                            iArr[SLInventoryHTTPFetchRequest.PermissionsValueKey.is_owner_group.ordinal()] = 6;
                        } catch (NoSuchFieldError e6) {
                        }
                        try {
                            iArr[SLInventoryHTTPFetchRequest.PermissionsValueKey.last_owner_id.ordinal()] = 7;
                        } catch (NoSuchFieldError e7) {
                        }
                        try {
                            iArr[SLInventoryHTTPFetchRequest.PermissionsValueKey.next_owner_mask.ordinal()] = 8;
                        } catch (NoSuchFieldError e8) {
                        }
                        try {
                            iArr[SLInventoryHTTPFetchRequest.PermissionsValueKey.owner_id.ordinal()] = 9;
                        } catch (NoSuchFieldError e9) {
                        }
                        try {
                            iArr[SLInventoryHTTPFetchRequest.PermissionsValueKey.owner_mask.ordinal()] = 10;
                        } catch (NoSuchFieldError e10) {
                        }
                        $EnumSwitchMapping$0 = iArr;
                    }
                }

                @Override // com.lumiyaviewer.lumiya.slproto.llsd.LLSDStreamingParser.LLSDDefaultContentHandler, com.lumiyaviewer.lumiya.slproto.llsd.LLSDStreamingParser.LLSDContentHandler
                public void onPrimitiveValue(String str, LLSDNode lLSDNode) {
                    Intrinsics.checkNotNullParameter(lLSDNode, "lLSDNode");
                    SLInventoryHTTPFetchRequest.PermissionsValueKey byTag = SLInventoryHTTPFetchRequest.PermissionsValueKey.INSTANCE.byTag(str);
                    if (byTag != null) {
                        switch (WhenMappings.$EnumSwitchMapping$0[byTag.ordinal()]) {
                            case 1:
                                ItemEntryContentHandler.this.entry.baseMask = lLSDNode.asInt();
                                break;
                            case 2:
                                ItemEntryContentHandler.this.entry.creatorUUID = lLSDNode.asUUID();
                                break;
                            case 3:
                                ItemEntryContentHandler.this.entry.everyoneMask = lLSDNode.asInt();
                                break;
                            case 4:
                                ItemEntryContentHandler.this.entry.groupUUID = lLSDNode.asUUID();
                                break;
                            case 5:
                                ItemEntryContentHandler.this.entry.groupMask = lLSDNode.asInt();
                                break;
                            case 6:
                                ItemEntryContentHandler.this.entry.isGroupOwned = lLSDNode.asBoolean();
                                break;
                            case 7:
                                ItemEntryContentHandler.this.entry.lastOwnerUUID = lLSDNode.asUUID();
                                break;
                            case 8:
                                ItemEntryContentHandler.this.entry.nextOwnerMask = lLSDNode.asInt();
                                break;
                            case 9:
                                ItemEntryContentHandler.this.entry.ownerUUID = lLSDNode.asUUID();
                                break;
                            case 10:
                                ItemEntryContentHandler.this.entry.ownerMask = lLSDNode.asInt();
                                break;
                        }
                    }
                    Debug.Printf("InvFetch: Permissions unknown key '%s'", str);
                }
            };
            this.saleInfoHandler = new LLSDStreamingParser.LLSDDefaultContentHandler() { // from class: com.lumiyaviewer.lumiya.slproto.inventory.SLInventoryHTTPFetchRequest$ItemEntryContentHandler$saleInfoHandler$1
                @Override // com.lumiyaviewer.lumiya.slproto.llsd.LLSDStreamingParser.LLSDDefaultContentHandler, com.lumiyaviewer.lumiya.slproto.llsd.LLSDStreamingParser.LLSDContentHandler
                public void onPrimitiveValue(String str, LLSDNode lLSDNode) {
                    Intrinsics.checkNotNullParameter(lLSDNode, "lLSDNode");
                    if (Intrinsics.areEqual(str, "sale_type")) {
                        if (lLSDNode.isString()) {
                            ItemEntryContentHandler.this.entry.saleType = SLSaleType.INSTANCE.getByString(lLSDNode.asString()).getTypeCode();
                            return;
                        } else {
                            ItemEntryContentHandler.this.entry.saleType = lLSDNode.asInt();
                            return;
                        }
                    }
                    if (Intrinsics.areEqual(str, "sale_price")) {
                        ItemEntryContentHandler.this.entry.salePrice = lLSDNode.asInt();
                    } else {
                        Debug.Printf("InvFetch: Sale info unknown key '%s'", str);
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
            if (Intrinsics.areEqual(str, "sale_info")) {
                return this.saleInfoHandler;
            }
            return super.onMapBegin(str);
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
        public void onPrimitiveValue(String str, LLSDNode lLSDNode) {
            Intrinsics.checkNotNullParameter(lLSDNode, "lLSDNode");
            ItemValueKey byTag = ItemValueKey.INSTANCE.byTag(str);
            if (byTag == null) {
                Debug.Printf("InvFetch: Item unknown key '%s'", str);
            }
            switch (WhenMappings.$EnumSwitchMapping$0[byTag.ordinal()]) {
                case 1:
                    this.entry.agentUUID = lLSDNode.asUUID();
                    break;
                case 2:
                    this.entry.assetUUID = lLSDNode.asUUID();
                    break;
                case 3:
                    this.entry.creationDate = lLSDNode.asInt();
                    break;
                case 4:
                    this.entry.description = lLSDNode.asString();
                    break;
                case 5:
                    this.entry.flags = lLSDNode.asInt();
                    break;
                case 6:
                    if (!lLSDNode.isInt()) {
                        this.entry.invType = SLInventoryType.INSTANCE.getByString(lLSDNode.asString()).getTypeCode();
                    } else {
                        this.entry.invType = lLSDNode.asInt();
                    }
                    break;
                case 7:
                    this.entry.uuid = lLSDNode.asUUID();
                    break;
                case 8:
                    this.entry.name = lLSDNode.asString();
                    break;
                case 9:
                    this.entry.parentUUID = lLSDNode.asUUID();
                    if (!Intrinsics.areEqual(this.entry.parentUUID, this.this$0.getFolderUUID())) {
                        InventoryDB db = this.this$0.getDb();
                        UUID uuid = this.entry.parentUUID;
                        Intrinsics.checkNotNull(uuid);
                        SLInventoryEntry findEntry = db.findEntry(uuid);
                        this.entry.parent_id = findEntry != null ? findEntry.get_id() : 0L;
                    } else {
                        this.entry.parent_id = this.this$0.getFolderEntry().get_id();
                    }
                    break;
                case 10:
                    if (!lLSDNode.isInt()) {
                        this.entry.assetType = SLAssetType.INSTANCE.getByString(lLSDNode.asString()).getTypeCode();
                    } else {
                        this.entry.assetType = lLSDNode.asInt();
                    }
                    break;
            }
        }
    }

    /* JADX INFO: compiled from: SLInventoryHTTPFetchRequest.kt */
    @Metadata(d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u000f\b\u0082\u0081\u0002\u0018\u0000 \u00112\b\u0012\u0004\u0012\u00020\u00000\u0001:\u0001\u0011B\u000f\b\u0002\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0005\u0010\u0006j\u0002\b\u0007j\u0002\b\bj\u0002\b\tj\u0002\b\nj\u0002\b\u000bj\u0002\b\fj\u0002\b\rj\u0002\b\u000ej\u0002\b\u000fj\u0002\b\u0010¨\u0006\u0012"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryHTTPFetchRequest$ItemValueKey;", "", "tag", "", "(Ljava/lang/String;ILjava/lang/String;)V", "getTag", "()Ljava/lang/String;", "item_id", "name_", "parent_id", "agent_id", "type", "inv_type", "desc", "flags", "created_at", "asset_id", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private enum ItemValueKey {
        item_id("item_id"),
        name_("name"),
        parent_id("parent_id"),
        agent_id("agent_id"),
        type("type"),
        inv_type("inv_type"),
        desc("desc"),
        flags("flags"),
        created_at("created_at"),
        asset_id("asset_id");

        private static final Map<String, ItemValueKey> tagMap;
        private final String tag;
        private static final /* synthetic */ ItemValueKey[] $VALUES = values();
        private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

        /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
        public static final Companion INSTANCE = new Companion(null);

        @JvmStatic
        public static final ItemValueKey byTag(String str) {
            return INSTANCE.byTag(str);
        }

        public static EnumEntries<ItemValueKey> getEntries() {
            return $ENTRIES;
        }

        @JvmStatic
        public static final ItemValueKey[] valuesCustom() {
            return INSTANCE.valuesCustom();
        }

        ItemValueKey(String tag) {
            this.tag = tag;
        }

        public final String getTag() {
            return this.tag;
        }

        static {
            ItemValueKey[] itemValueKeyArrValuesCustom = INSTANCE.valuesCustom();
            int capacity$iv = RangesKt.coerceAtLeast(MapsKt.mapCapacity(itemValueKeyArrValuesCustom.length), 16);
            Map destination$iv$iv = new LinkedHashMap(capacity$iv);
            for (ItemValueKey itemValueKey : itemValueKeyArrValuesCustom) {
                destination$iv$iv.put(itemValueKey.tag, itemValueKey);
            }
            tagMap = destination$iv$iv;
        }

        /* JADX INFO: compiled from: SLInventoryHTTPFetchRequest.kt */
        @Metadata(d1 = {"\u0000$\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010$\n\u0002\u0010\u000e\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0011\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0014\u0010\u0007\u001a\u0004\u0018\u00010\u00062\b\u0010\b\u001a\u0004\u0018\u00010\u0005H\u0007J\u0013\u0010\t\u001a\b\u0012\u0004\u0012\u00020\u00060\nH\u0007¢\u0006\u0002\u0010\u000bR\u001a\u0010\u0003\u001a\u000e\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\u00060\u0004X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\f"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryHTTPFetchRequest$ItemValueKey$Companion;", "", "()V", "tagMap", "", "", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryHTTPFetchRequest$ItemValueKey;", "byTag", "str", "valuesCustom", "", "()[Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryHTTPFetchRequest$ItemValueKey;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
        public static final class Companion {
            public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
                this();
            }

            private Companion() {
            }

            @JvmStatic
            public final ItemValueKey byTag(String str) {
                return (ItemValueKey) ItemValueKey.tagMap.get(str);
            }

            @JvmStatic
            public final ItemValueKey[] valuesCustom() {
                return ItemValueKey.values();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: compiled from: SLInventoryHTTPFetchRequest.kt */
    @Metadata(d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0002\b\r\b\u0082\u0081\u0002\u0018\u0000 \r2\b\u0012\u0004\u0012\u00020\u00000\u0001:\u0001\rB\u0007\b\u0002¢\u0006\u0002\u0010\u0002j\u0002\b\u0003j\u0002\b\u0004j\u0002\b\u0005j\u0002\b\u0006j\u0002\b\u0007j\u0002\b\bj\u0002\b\tj\u0002\b\nj\u0002\b\u000bj\u0002\b\f¨\u0006\u000e"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryHTTPFetchRequest$PermissionsValueKey;", "", "(Ljava/lang/String;I)V", "creator_id", "group_id", "owner_id", "last_owner_id", "is_owner_group", "base_mask", "owner_mask", "next_owner_mask", "group_mask", "everyone_mask", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    enum PermissionsValueKey {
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

        @JvmStatic
        public static final PermissionsValueKey byTag(String str) {
            return INSTANCE.byTag(str);
        }

        public static EnumEntries<PermissionsValueKey> getEntries() {
            return $ENTRIES;
        }

        @JvmStatic
        public static final PermissionsValueKey[] valuesCustom() {
            return INSTANCE.valuesCustom();
        }

        static {
            PermissionsValueKey[] permissionsValueKeyArrValuesCustom = INSTANCE.valuesCustom();
            int capacity$iv = RangesKt.coerceAtLeast(MapsKt.mapCapacity(permissionsValueKeyArrValuesCustom.length), 16);
            Map destination$iv$iv = new LinkedHashMap(capacity$iv);
            for (PermissionsValueKey permissionsValueKey : permissionsValueKeyArrValuesCustom) {
                destination$iv$iv.put(permissionsValueKey.toString(), permissionsValueKey);
            }
            tagMap = destination$iv$iv;
        }

        /* JADX INFO: compiled from: SLInventoryHTTPFetchRequest.kt */
        @Metadata(d1 = {"\u0000$\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010$\n\u0002\u0010\u000e\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0011\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0014\u0010\u0007\u001a\u0004\u0018\u00010\u00062\b\u0010\b\u001a\u0004\u0018\u00010\u0005H\u0007J\u0013\u0010\t\u001a\b\u0012\u0004\u0012\u00020\u00060\nH\u0007¢\u0006\u0002\u0010\u000bR\u001a\u0010\u0003\u001a\u000e\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\u00060\u0004X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\f"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryHTTPFetchRequest$PermissionsValueKey$Companion;", "", "()V", "tagMap", "", "", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryHTTPFetchRequest$PermissionsValueKey;", "byTag", "str", "valuesCustom", "", "()[Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryHTTPFetchRequest$PermissionsValueKey;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
        public static final class Companion {
            public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
                this();
            }

            private Companion() {
            }

            @JvmStatic
            public final PermissionsValueKey byTag(String str) {
                return (PermissionsValueKey) PermissionsValueKey.tagMap.get(str);
            }

            @JvmStatic
            public final PermissionsValueKey[] valuesCustom() {
                return PermissionsValueKey.values();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: compiled from: SLInventoryHTTPFetchRequest.kt */
    @Metadata(d1 = {"\u0000\"\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\b\u0082\u0004\u0018\u00002\u00020\u0001B\u0011\u0012\n\u0010\u0002\u001a\u00060\u0003R\u00020\u0004¢\u0006\u0002\u0010\u0005J\u0012\u0010\u0006\u001a\u00020\u00072\b\u0010\b\u001a\u0004\u0018\u00010\tH\u0016R\u0012\u0010\u0002\u001a\u00060\u0003R\u00020\u0004X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\n"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryHTTPFetchRequest$RootContentHandler;", "Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDStreamingParser$LLSDDefaultContentHandler;", "commitThread", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryHTTPFetchRequest$DatabaseCommitThread;", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryHTTPFetchRequest;", "(Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryHTTPFetchRequest;Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryHTTPFetchRequest$DatabaseCommitThread;)V", "onMapBegin", "Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDStreamingParser$LLSDContentHandler;", "str", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    final class RootContentHandler extends LLSDStreamingParser.LLSDDefaultContentHandler {
        private final DatabaseCommitThread commitThread;
        final /* synthetic */ SLInventoryHTTPFetchRequest this$0;

        public RootContentHandler(SLInventoryHTTPFetchRequest this$0, DatabaseCommitThread commitThread) {
            Intrinsics.checkNotNullParameter(commitThread, "commitThread");
            this.this$0 = this$0;
            this.commitThread = commitThread;
        }

        @Override // com.lumiyaviewer.lumiya.slproto.llsd.LLSDStreamingParser.LLSDDefaultContentHandler, com.lumiyaviewer.lumiya.slproto.llsd.LLSDStreamingParser.LLSDContentHandler
        public LLSDStreamingParser.LLSDContentHandler onMapBegin(String str) {
            final SLInventoryHTTPFetchRequest sLInventoryHTTPFetchRequest = this.this$0;
            return new LLSDStreamingParser.LLSDDefaultContentHandler() { // from class: com.lumiyaviewer.lumiya.slproto.inventory.SLInventoryHTTPFetchRequest$RootContentHandler$onMapBegin$1
                @Override // com.lumiyaviewer.lumiya.slproto.llsd.LLSDStreamingParser.LLSDDefaultContentHandler, com.lumiyaviewer.lumiya.slproto.llsd.LLSDStreamingParser.LLSDContentHandler
                public LLSDStreamingParser.LLSDContentHandler onArrayBegin(String str2) {
                    if (Intrinsics.areEqual(str2, "folders")) {
                        final SLInventoryHTTPFetchRequest sLInventoryHTTPFetchRequest2 = sLInventoryHTTPFetchRequest;
                        final SLInventoryHTTPFetchRequest.RootContentHandler rootContentHandler = SLInventoryHTTPFetchRequest.RootContentHandler.this;
                        return new LLSDStreamingParser.LLSDDefaultContentHandler() { // from class: com.lumiyaviewer.lumiya.slproto.inventory.SLInventoryHTTPFetchRequest$RootContentHandler$onMapBegin$1$onArrayBegin$1
                            @Override // com.lumiyaviewer.lumiya.slproto.llsd.LLSDStreamingParser.LLSDDefaultContentHandler, com.lumiyaviewer.lumiya.slproto.llsd.LLSDStreamingParser.LLSDContentHandler
                            public LLSDStreamingParser.LLSDContentHandler onMapBegin(String str3) {
                                return new SLInventoryHTTPFetchRequest.FolderDataContentHandler(sLInventoryHTTPFetchRequest2, rootContentHandler.commitThread);
                            }
                        };
                    }
                    return super.onArrayBegin(str2);
                }
            };
        }
    }

    private final void runHttpFetch() {
        boolean success = false;
        boolean success2 = false;
        boolean success3 = false;
        boolean z = true;
        Exception eShared = null;
        try {
            long startTime = System.currentTimeMillis();
            Debug.Printf("InventoryFetcher: Going to fetch folder: %s", getFolderUUID());
            LLSDStreamingXMLRequest streamingRequest = new LLSDStreamingXMLRequest();
            LLSDArray foldersArray = new LLSDArray();
            int i = 3;
            foldersArray.add(new LLSDMap(new LLSDMap.LLSDMapEntry("folder_id", new LLSDUUID(getFolderUUID())), new LLSDMap.LLSDMapEntry("fetch_folders", new LLSDBoolean(true)), new LLSDMap.LLSDMapEntry("fetch_items", new LLSDBoolean(true))));
            LLSDMap requestMap = new LLSDMap(new LLSDMap.LLSDMapEntry("folders", foldersArray));
            this.streamingXmlReqRef.set(streamingRequest);
            boolean aborted = false;
            boolean showFetchedLog = false;
            success = false;
            int attempt = 0;
            while (attempt < i) {
                try {
                    DatabaseCommitThread commitThread = new DatabaseCommitThread();
                    try {
                        commitThread.start();
                        Debug.Printf("InventoryFetcher: Starting HTTP request for folder: %s", getFolderUUID());
                        try {
                            streamingRequest.PerformRequest(this.capURL, requestMap, new RootContentHandler(this, commitThread));
                            Debug.Printf("InvFetch: done parsing,  waiting for commit thread", new Object[0]);
                            commitThread.stopAndWait(true);
                            Debug.Printf("InvFetch: commit thread finished", new Object[0]);
                            success = true;
                        } catch (LLSDXMLException e) {
                            e.printStackTrace();
                            try {
                                Debug.Log("InventoryFetcher: malformed xml after req = " + requestMap.serializeToXML());
                            } catch (Exception e2) {
                            }
                        } catch (IOException e3) {
                            e3.printStackTrace();
                        }
                        if (success) {
                            showFetchedLog = true;
                            break;
                        }
                        try {
                            commitThread.interrupt();
                            if (!Thread.interrupted() && !this.isCancelled.get()) {
                                attempt++;
                                if (attempt < 3) {
                                    i = 3;
                                } else {
                                    showFetchedLog = true;
                                    i = 3;
                                }
                            }
                            showFetchedLog = true;
                            break;
                        } catch (Exception e4) {
                            eShared = e4;
                            success2 = success;
                            success3 = showFetchedLog;
                            Debug.Warning(eShared);
                            success = success2;
                        }
                    } catch (Exception e5) {
                        Debug.Warning(e5);
                        aborted = true;
                    }
                } catch (Exception e6) {
                    Debug.Warning(e6);
                    aborted = true;
                }
            }
            if (attempt >= 3) {
                showFetchedLog = true;
            }
            if (showFetchedLog && !aborted) {
                try {
                    Debug.Printf("InventoryFetcher: Fetched folder: %s (fetch time = %d)", getFolderUUID().toString(), Long.valueOf(System.currentTimeMillis() - startTime));
                    this.streamingXmlReqRef.set(null);
                } catch (Exception e7) {
                    Debug.Warning(e7);
                }
            }
        } catch (Exception e8) {
            eShared = e8;
        }
        if (!Thread.interrupted()) {
            z = this.isCancelled.get();
        }
        boolean cancelled = z;
        Debug.Printf("InventoryFetcher: done processing folder %s: success %s cancelled %b", getFolderUUID().toString(), success ? "true" : "false", Boolean.valueOf(cancelled));
        completeFetch(success, cancelled);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.inventory.SLInventoryFetchRequest
    public void cancel() {
        this.isCancelled.set(true);
        LLSDStreamingXMLRequest streamingRequest = this.streamingXmlReqRef.get();
        if (streamingRequest != null) {
            streamingRequest.InterruptRequest();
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
