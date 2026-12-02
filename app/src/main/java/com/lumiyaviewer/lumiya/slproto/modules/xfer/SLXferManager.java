package com.lumiyaviewer.lumiya.slproto.modules.xfer;

import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.handler.SLMessageHandler;
import com.lumiyaviewer.lumiya.slproto.messages.SendXferPacket;
import com.lumiyaviewer.lumiya.slproto.modules.SLModule;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SLXferManager.kt */
/* JADX INFO: loaded from: classes20.dex */
@Metadata(d1 = {"\u0000R\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010%\n\u0002\u0010\u000e\n\u0002\u0010\t\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0000\n\u0000\b\u0016\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u0010\u0010\r\u001a\u00020\u000e2\u0006\u0010\u000f\u001a\u00020\u0010H\u0007J0\u0010\u0011\u001a\u00020\u000e2\u0006\u0010\u0012\u001a\u00020\u00072\u0006\u0010\u0013\u001a\u00020\u00142\u0006\u0010\u0015\u001a\u00020\u00162\u0006\u0010\u0017\u001a\u00020\u00182\b\u0010\u0019\u001a\u0004\u0018\u00010\u001aR\u001a\u0010\u0005\u001a\u000e\u0012\u0004\u0012\u00020\u0007\u0012\u0004\u0012\u00020\b0\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\t\u001a\u000e\u0012\u0004\u0012\u00020\b\u0012\u0004\u0012\u00020\n0\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\fX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u001b"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/xfer/SLXferManager;", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLModule;", "agentCircuit", "Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;", "(Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;)V", "activeTransferIDs", "", "", "", "activeTransfers", "Lcom/lumiyaviewer/lumiya/slproto/modules/xfer/SLXfer;", "nextID", "Ljava/util/concurrent/atomic/AtomicLong;", "HandleSendXferPacket", "", "sendXferPacket", "Lcom/lumiyaviewer/lumiya/slproto/messages/SendXferPacket;", "RequestXfer", "str", "ellPath", "Lcom/lumiyaviewer/lumiya/slproto/modules/xfer/ELLPath;", "z", "", "xferCompletionListener", "Lcom/lumiyaviewer/lumiya/slproto/modules/xfer/SLXfer$SLXferCompletionListener;", "obj", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SLXferManager extends SLModule {
    private final Map<String, Long> activeTransferIDs;
    private final Map<Long, SLXfer> activeTransfers;
    private final AtomicLong nextID;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public SLXferManager(SLAgentCircuit agentCircuit) {
        super(agentCircuit);
        Intrinsics.checkNotNullParameter(agentCircuit, "agentCircuit");
        Map<String, Long> mapSynchronizedMap = Collections.synchronizedMap(new HashMap());
        Intrinsics.checkNotNullExpressionValue(mapSynchronizedMap, "synchronizedMap(...)");
        this.activeTransferIDs = mapSynchronizedMap;
        Map<Long, SLXfer> mapSynchronizedMap2 = Collections.synchronizedMap(new HashMap());
        Intrinsics.checkNotNullExpressionValue(mapSynchronizedMap2, "synchronizedMap(...)");
        this.activeTransfers = mapSynchronizedMap2;
        this.nextID = new AtomicLong(1L);
    }

    @SLMessageHandler
    public final synchronized void HandleSendXferPacket(SendXferPacket sendXferPacket) {
        Intrinsics.checkNotNullParameter(sendXferPacket, "sendXferPacket");
        long valueOf = sendXferPacket.XferID_Field.ID;
        SLXfer xfer = this.activeTransfers.get(Long.valueOf(valueOf));
        if (xfer != null) {
            xfer.HandleDataPacket(this, sendXferPacket);
            if (xfer.getHasCompleted()) {
                this.activeTransfers.remove(Long.valueOf(valueOf));
                this.activeTransferIDs.remove(xfer.getFileName());
                xfer.invokeListeners();
            }
        }
    }

    public final synchronized void RequestXfer(String str, ELLPath ellPath, boolean z, SLXfer.SLXferCompletionListener xferCompletionListener, Object obj) {
        SLXfer xfer;
        Intrinsics.checkNotNullParameter(str, "str");
        Intrinsics.checkNotNullParameter(ellPath, "ellPath");
        Intrinsics.checkNotNullParameter(xferCompletionListener, "xferCompletionListener");
        Long l = this.activeTransferIDs.get(str);
        if (l != null && (xfer = this.activeTransfers.get(l)) != null) {
            xfer.addListener(xferCompletionListener, obj);
            return;
        }
        long valueOf = this.nextID.incrementAndGet();
        this.activeTransferIDs.put(str, Long.valueOf(valueOf));
        SLXfer xfer2 = new SLXfer(valueOf, str, ellPath, z);
        xfer2.addListener(xferCompletionListener, obj);
        this.activeTransfers.put(Long.valueOf(valueOf), xfer2);
        xfer2.StartTransfer(this);
    }
}
