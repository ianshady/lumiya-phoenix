package com.lumiyaviewer.lumiya.slproto.caps;

import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.slproto.https.LLSDXMLRequest;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDException;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDXMLException;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDBoolean;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDInt;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDMap;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDUndefined;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import kotlin.Metadata;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: SLCapEventQueue.kt */
/* JADX INFO: loaded from: classes19.dex */
@Metadata(d1 = {"\u0000L\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010!\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0005\b\u0016\u0018\u00002\u00020\u0001:\u0003\u001a\u001b\u001cB\u001b\b\u0016\u0012\b\u0010\u0002\u001a\u0004\u0018\u00010\u0003\u0012\b\u0010\u0004\u001a\u0004\u0018\u00010\u0005¢\u0006\u0002\u0010\u0006J\b\u0010\u0017\u001a\u00020\u0018H\u0016J\u0006\u0010\u0019\u001a\u00020\u0018R\u0010\u0010\u0007\u001a\u0004\u0018\u00010\u0003X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\n\u001a\u0004\u0018\u00010\u0005X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\r\u001a\b\u0012\u0004\u0012\u00020\u000f0\u000eX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0011\u001a\u00020\u0012X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0013\u001a\u0004\u0018\u00010\u0014X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0015\u001a\u00020\u0016X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u001d"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/caps/SLCapEventQueue;", "Ljava/lang/Runnable;", "str", "", "iCapsEventHandler", "Lcom/lumiyaviewer/lumiya/slproto/caps/SLCapEventQueue$ICapsEventHandler;", "(Ljava/lang/String;Lcom/lumiyaviewer/lumiya/slproto/caps/SLCapEventQueue$ICapsEventHandler;)V", "capURL", "done", "", "eventHandler", "lastEventID", "", "nextQueue", "", "Lcom/lumiyaviewer/lumiya/slproto/caps/SLCapEventQueue$CapsEvent;", "threadMustExit", "willExitGracefully", "Ljava/util/concurrent/atomic/AtomicBoolean;", "workingThread", "Ljava/lang/Thread;", "xmlReq", "Lcom/lumiyaviewer/lumiya/slproto/https/LLSDXMLRequest;", "run", "", "stopQueue", "CapsEvent", "CapsEventType", "ICapsEventHandler", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SLCapEventQueue implements Runnable {
    private String capURL;
    private boolean done;
    private ICapsEventHandler eventHandler;
    private int lastEventID;
    private boolean threadMustExit;
    private AtomicBoolean willExitGracefully = new AtomicBoolean(false);
    private LLSDXMLRequest xmlReq = new LLSDXMLRequest();
    private List<CapsEvent> nextQueue = new LinkedList();
    private Thread workingThread = new Thread(this);

    /* JADX INFO: compiled from: SLCapEventQueue.kt */
    @Metadata(d1 = {"\u0000\u0016\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\bf\u0018\u00002\u00020\u0001J\u0010\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u0005H&¨\u0006\u0006"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/caps/SLCapEventQueue$ICapsEventHandler;", "", "OnCapsEvent", "", "capsEvent", "Lcom/lumiyaviewer/lumiya/slproto/caps/SLCapEventQueue$CapsEvent;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public interface ICapsEventHandler {
        void OnCapsEvent(CapsEvent capsEvent);
    }

    /* JADX INFO: compiled from: SLCapEventQueue.kt */
    @Metadata(d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\u0018\u00002\u00020\u0001B\u0017\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006R\u0012\u0010\u0007\u001a\u00020\u00058\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\b\u001a\u00020\t8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\n"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/caps/SLCapEventQueue$CapsEvent;", "", "str", "", "lLSDNode", "Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDNode;", "(Ljava/lang/String;Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDNode;)V", "eventBody", "eventType", "Lcom/lumiyaviewer/lumiya/slproto/caps/SLCapEventQueue$CapsEventType;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class CapsEvent {
        public LLSDNode eventBody;
        public CapsEventType eventType;

        public CapsEvent(String str, LLSDNode lLSDNode) {
            CapsEventType capsEventTypeValueOf;
            Intrinsics.checkNotNullParameter(str, "str");
            Intrinsics.checkNotNullParameter(lLSDNode, "lLSDNode");
            try {
                capsEventTypeValueOf = CapsEventType.valueOf(str);
            } catch (IllegalArgumentException e) {
                capsEventTypeValueOf = CapsEventType.UnknownCapsEvent;
            }
            this.eventType = capsEventTypeValueOf;
            this.eventBody = lLSDNode;
        }
    }

    /* JADX INFO: compiled from: SLCapEventQueue.kt */
    @Metadata(d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0002\b\r\b\u0086\u0081\u0002\u0018\u0000 \r2\b\u0012\u0004\u0012\u00020\u00000\u0001:\u0001\rB\u0007\b\u0002¢\u0006\u0002\u0010\u0002j\u0002\b\u0003j\u0002\b\u0004j\u0002\b\u0005j\u0002\b\u0006j\u0002\b\u0007j\u0002\b\bj\u0002\b\tj\u0002\b\nj\u0002\b\u000bj\u0002\b\f¨\u0006\u000e"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/caps/SLCapEventQueue$CapsEventType;", "", "(Ljava/lang/String;I)V", "AgentGroupDataUpdate", "AvatarGroupsReply", "ChatterBoxInvitation", "ChatterBoxSessionStartReply", "ParcelProperties", "TeleportFailed", "TeleportFinish", "BulkUpdateInventory", "EstablishAgentCommunication", "UnknownCapsEvent", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public enum CapsEventType {
        AgentGroupDataUpdate,
        AvatarGroupsReply,
        ChatterBoxInvitation,
        ChatterBoxSessionStartReply,
        ParcelProperties,
        TeleportFailed,
        TeleportFinish,
        BulkUpdateInventory,
        EstablishAgentCommunication,
        UnknownCapsEvent,
        // BUILD 9.8-diag: appended after UnknownCapsEvent so the
        // existing ordinals (used by SLAgentCircuit.WhenMappings)
        // do not move. Matched by name via CapsEventType.valueOf.
        ChatterBoxSessionAgentListUpdates;

        private static final /* synthetic */ CapsEventType[] $VALUES = values();
        private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

        /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
        public static final Companion INSTANCE = new Companion(null);

        public static EnumEntries<CapsEventType> getEntries() {
            return $ENTRIES;
        }

        @JvmStatic
        public static final CapsEventType[] valuesCustom() {
            return INSTANCE.valuesCustom();
        }

        /* JADX INFO: compiled from: SLCapEventQueue.kt */
        @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0011\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0013\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u0004H\u0007¢\u0006\u0002\u0010\u0006¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/caps/SLCapEventQueue$CapsEventType$Companion;", "", "()V", "valuesCustom", "", "Lcom/lumiyaviewer/lumiya/slproto/caps/SLCapEventQueue$CapsEventType;", "()[Lcom/lumiyaviewer/lumiya/slproto/caps/SLCapEventQueue$CapsEventType;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
        public static final class Companion {
            public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
                this();
            }

            private Companion() {
            }

            @JvmStatic
            public final CapsEventType[] valuesCustom() {
                return CapsEventType.values();
            }
        }
    }

    public SLCapEventQueue(String str, ICapsEventHandler iCapsEventHandler) {
        this.eventHandler = null;
        this.capURL = str;
        this.eventHandler = iCapsEventHandler;
        Thread thread = this.workingThread;
        Intrinsics.checkNotNull(thread);
        thread.start();
    }

    @Override // java.lang.Runnable
    public void run() {
        Debug.Log("CapEventQueue: working thread starting with capURL = " + this.capURL);
        boolean teleportFinishSeen = false;
        while (!this.threadMustExit) {
            LLSDNode performRequest = null;
            try {
                LLSDXMLRequest lLSDXMLRequest = this.xmlReq;
                String str = this.capURL;
                Intrinsics.checkNotNull(str);
                LLSDMap.LLSDMapEntry[] lLSDMapEntryArr = new LLSDMap.LLSDMapEntry[2];
                lLSDMapEntryArr[0] = new LLSDMap.LLSDMapEntry("ack", this.lastEventID != 0 ? new LLSDInt(this.lastEventID) : new LLSDUndefined());
                lLSDMapEntryArr[1] = new LLSDMap.LLSDMapEntry("done", new LLSDBoolean(this.done));
                performRequest = lLSDXMLRequest.PerformRequest(str, new LLSDMap(lLSDMapEntryArr));
            } catch (LLSDXMLException e) {
                Debug.Warning(e);
            } catch (FileNotFoundException e2) {
                Debug.Printf("CapEventQueue: Got file not found expection, cap queue closed?", new Object[0]);
            } catch (IOException e3) {
                Debug.Warning(e3);
            } catch (NullPointerException e4) {
                Debug.Warning(e4);
            } catch (Throwable t) {
                /* BUILD 9.96: an unlisted throw (LLSD parse
                 * Error, OOM in extraction) killed the caps
                 * thread silently. Back off and continue. */
                Debug.Log("CapEventQueue: request threw, backing off: " + t);
                backoff996();
            }
            if (this.done) {
                Debug.Log("CapEventQueue: Done sent and confirmed, exiting gracefully.");
                break;
            }
            if (performRequest != null) {
                try {
                    this.lastEventID = performRequest.byKey("id").asInt();
                    Debug.Log("CapEventQueue: new lastEventID = " + this.lastEventID);
                    int count = performRequest.byKey("events").getCount();
                    for (int i = 0; i < count; i++) {
                        LLSDNode byIndex = performRequest.byKey("events").byIndex(i);
                        String asString = byIndex.byKey("message").asString();
                        LLSDNode byKey = byIndex.byKey("body");
                        Debug.Log("CapEventQueue: event name = " + asString);
                        if (StringsKt.equals(asString, "TeleportFinish", true)) {
                            this.done = true;
                            this.willExitGracefully.set(true);
                        }
                        this.nextQueue.add(new CapsEvent(asString, byKey));
                    }
                } catch (LLSDException e5) {
                    String xml;
                    try {
                        xml = performRequest.serializeToXML();
                    } catch (IOException e6) {
                        xml = "<unserializable>";
                    }
                    Debug.Printf("CapEventQueue: failed to extract id. event was: %s" + xml, new Object[0]);
                    Debug.Warning(e5);
                } catch (Throwable t) {
                    Debug.Log("CapEventQueue: extraction threw: " + t);
                    backoff996();
                }
            }
            if (!this.threadMustExit) {
                boolean z = teleportFinishSeen;
                while (this.nextQueue.size() > 0) {
                    CapsEvent event = this.nextQueue.remove(0);
                    if (!z && this.eventHandler != null) {
                        if (event.eventType == CapsEventType.TeleportFinish) {
                            z = true;
                        }
                        ICapsEventHandler iCapsEventHandler = this.eventHandler;
                        Intrinsics.checkNotNull(iCapsEventHandler);
                        try {
                            iCapsEventHandler.OnCapsEvent(event);
                        } catch (Throwable t) {
                            Debug.Log("CapEventQueue: handler threw: " + t);
                        }
                    }
                }
                teleportFinishSeen = z;
                if (!z) {
                    try {
                        Thread.sleep(2500L);
                    } catch (InterruptedException e6) {
                        Debug.Log("Interrupted");
                        e6.printStackTrace();
                    }
                }
            }
        }
        Debug.Log("CapEventQueue: event queue thread exiting");
    }

    /* BUILD 9.96: bounded backoff after an unexpected
     * throw, honouring stop/interrupt. */
    private void backoff996() {
        if (this.threadMustExit) return;
        try {
            Thread.sleep(2500L);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public final synchronized void stopQueue() {
        if (!this.willExitGracefully.get()) {
            this.threadMustExit = true;
            if (this.workingThread != null) {
                this.xmlReq.InterruptRequest();
                Thread thread = this.workingThread;
                Intrinsics.checkNotNull(thread);
                thread.interrupt();
                this.workingThread = null;
            }
        }
    }
}
