package com.lumiyaviewer.lumiya.slproto.modules.texfetcher;

import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.render.tex.TexturePriority;
import com.lumiyaviewer.lumiya.res.textures.TextureCache;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.caps.SLCaps;
import com.lumiyaviewer.lumiya.slproto.handler.SLMessageHandler;
import com.lumiyaviewer.lumiya.slproto.messages.ImageData;
import com.lumiyaviewer.lumiya.slproto.messages.ImageNotInDatabase;
import com.lumiyaviewer.lumiya.slproto.messages.ImagePacket;
import com.lumiyaviewer.lumiya.slproto.modules.SLIdleHandler;
import com.lumiyaviewer.lumiya.slproto.modules.SLModule;
import com.lumiyaviewer.lumiya.utils.PriorityBinQueue;
import java.io.File;
import java.util.ConcurrentModificationException;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SLTextureFetcher.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000`\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0004\n\u0002\u0010\t\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010%\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\b\b\u0016\u0018\u0000 )2\u00020\u00012\u00020\u0002:\u0001)B\u001f\u0012\u0006\u0010\u0003\u001a\u00020\u0004\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\b\u0010\u0007\u001a\u0004\u0018\u00010\b¢\u0006\u0002\u0010\tJ\u000e\u0010\u0015\u001a\u00020\u00162\u0006\u0010\u0017\u001a\u00020\u0010J\u000e\u0010\u0018\u001a\u00020\u00162\u0006\u0010\u0017\u001a\u00020\u0010J\b\u0010\u0019\u001a\u00020\u0016H\u0016J\u0010\u0010\u001a\u001a\u00020\u00162\u0006\u0010\u001b\u001a\u00020\u001cH\u0007J\u0010\u0010\u001d\u001a\u00020\u00162\u0006\u0010\u001e\u001a\u00020\u001fH\u0007J\u0010\u0010 \u001a\u00020\u00162\u0006\u0010!\u001a\u00020\"H\u0007J\b\u0010#\u001a\u00020\u0016H\u0016J\b\u0010$\u001a\u00020\u0016H\u0002J\u0006\u0010%\u001a\u00020\u0016J\u000e\u0010&\u001a\u00020\u00162\u0006\u0010\u0017\u001a\u00020\u0010J\b\u0010'\u001a\u0004\u0018\u00010\bJ\b\u0010(\u001a\u0004\u0018\u00010\bR\u0010\u0010\n\u001a\u0004\u0018\u00010\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u000b\u001a\u0004\u0018\u00010\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\rX\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u000e\u001a\b\u0012\u0004\u0012\u00020\u00100\u000fX\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\u0011\u001a\u000e\u0012\u0004\u0012\u00020\u0013\u0012\u0004\u0012\u00020\u00140\u0012X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006*"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/texfetcher/SLTextureFetcher;", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLModule;", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLIdleHandler;", "sLAgentCircuit", "Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;", "sLCaps", "Lcom/lumiyaviewer/lumiya/slproto/caps/SLCaps;", "str", "", "(Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;Lcom/lumiyaviewer/lumiya/slproto/caps/SLCaps;Ljava/lang/String;)V", "agentAppearanceService", "capURL", "lastCheckForStalls", "", "udpQueue", "Lcom/lumiyaviewer/lumiya/utils/PriorityBinQueue;", "Lcom/lumiyaviewer/lumiya/slproto/modules/texfetcher/SLTextureFetchRequest;", "udpTransfers", "", "Ljava/util/UUID;", "Lcom/lumiyaviewer/lumiya/slproto/modules/texfetcher/TextureUDPTransfer;", "BeginFetch", "", "sLTextureFetchRequest", "CancelFetch", "HandleCloseCircuit", "HandleImageData", "imageData", "Lcom/lumiyaviewer/lumiya/slproto/messages/ImageData;", "HandleImageNotInDatabase", "imageNotInDatabase", "Lcom/lumiyaviewer/lumiya/slproto/messages/ImageNotInDatabase;", "HandleImagePacket", "imagePacket", "Lcom/lumiyaviewer/lumiya/slproto/messages/ImagePacket;", "ProcessIdle", "RunUDPQueue", "StopFetching", "UpdatePriority", "getAgentAppearanceService", "getCapURL", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SLTextureFetcher extends SLModule implements SLIdleHandler {
    private static final int MAX_UDP_TRANSFERS = 2;
    private String agentAppearanceService;
    private String capURL;
    private long lastCheckForStalls;
    private PriorityBinQueue<SLTextureFetchRequest> udpQueue;
    private Map<UUID, TextureUDPTransfer> udpTransfers;
    /* BUILD 9.99: requests for a UUID whose transfer is
     * already active wait here and complete with it.
     * Before this, RunUDPQueue put the second transfer
     * into udpTransfers over the first: the first request
     * never completed (its holders stuck, requestMap
     * joining them forever) and both wrote one .part. */
    private final Map<UUID, java.util.List<SLTextureFetchRequest>>
            udpWaiters = new ConcurrentHashMap<>();

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public SLTextureFetcher(SLAgentCircuit sLAgentCircuit, SLCaps sLCaps, String str) {
        super(sLAgentCircuit);
        Intrinsics.checkNotNullParameter(sLAgentCircuit, "sLAgentCircuit");
        Intrinsics.checkNotNullParameter(sLCaps, "sLCaps");
        this.udpQueue = new PriorityBinQueue<>(TexturePriority.INSTANCE.valuesCustom().length);
        this.udpTransfers = new ConcurrentHashMap();
        this.agentAppearanceService = str;
        this.capURL = sLCaps.getCapability(SLCaps.SLCapability.GetTexture);
        Debug.Log("TextureFetcher: capURL = " + this.capURL);
    }

    /* BUILD 9.99: deliver a fetch outcome. outputFile is
     * set on every path (first-packet completion used to
     * deliver null despite the committed file, costing a
     * cooldown cycle). */
    private void completeFetchRequest(
            SLTextureFetchRequest request, File outputFile) {
        if (request == null) {
            return;
        }
        request.outputFile = outputFile;
        if (request.onFetchComplete != null) {
            request.onFetchComplete.OnTextureFetchComplete(request);
        }
    }

    private void completeAll(
            java.util.List<SLTextureFetchRequest> requests,
            File outputFile) {
        for (SLTextureFetchRequest request : requests) {
            completeFetchRequest(request, outputFile);
        }
    }

    /* Remove a transfer and its waiters; returns everyone
     * to complete. Caller holds the fetcher lock. */
    private java.util.List<SLTextureFetchRequest> drainTransfer(
            UUID uuid, TextureUDPTransfer transfer) {
        java.util.List<SLTextureFetchRequest> out =
                new java.util.ArrayList<>();
        if (transfer != null) {
            out.add(transfer.fetchReq);
        }
        java.util.List<SLTextureFetchRequest> waiters =
                this.udpWaiters.remove(uuid);
        if (waiters != null) {
            out.addAll(waiters);
        }
        return out;
    }

    private final synchronized void RunUDPQueue() {
        while (this.udpTransfers.size() < MAX_UDP_TRANSFERS) {
            SLTextureFetchRequest request = this.udpQueue.poll();
            if (request == null) {
                return;
            }
            if (request.destFile != null
                    && TextureCache.isUsableCompressedFile(
                            request.destFile)) {
                completeFetchRequest(request, request.destFile);
                continue;
            }
            if (this.udpTransfers.containsKey(request.textureID)) {
                java.util.List<SLTextureFetchRequest> waiters =
                        this.udpWaiters.get(request.textureID);
                if (waiters == null) {
                    waiters = new java.util.ArrayList<>();
                    this.udpWaiters.put(request.textureID, waiters);
                }
                waiters.add(request);
                continue;
            }
            TextureUDPTransfer transfer =
                    new TextureUDPTransfer(request.destFile, request);
            this.udpTransfers.put(request.textureID, transfer);
            transfer.StartTransfer(getAgentCircuit(),
                    getCircuitInfoField());
        }
    }

    public final void BeginFetch(SLTextureFetchRequest sLTextureFetchRequest) {
        Intrinsics.checkNotNullParameter(sLTextureFetchRequest, "sLTextureFetchRequest");
        SLTextureFetchRequest immediate = null;
        synchronized (this) {
            File file = sLTextureFetchRequest.destFile;
            /* BUILD 9.99: validate before serving; delete an
             * unusable entry so this fetch re-downloads. */
            if (file != null
                    && TextureCache.isUsableCompressedFile(file)) {
                immediate = sLTextureFetchRequest;
            } else {
                if (file != null && file.exists()) {
                    file.delete();
                }
                this.udpQueue.add(sLTextureFetchRequest);
                RunUDPQueue();
            }
        }
        if (immediate != null) {
            completeFetchRequest(immediate, immediate.destFile);
        }
    }

    public final synchronized void CancelFetch(SLTextureFetchRequest sLTextureFetchRequest) {
        Intrinsics.checkNotNullParameter(sLTextureFetchRequest, "sLTextureFetchRequest");
        this.udpQueue.remove(sLTextureFetchRequest);
        java.util.List<SLTextureFetchRequest> waiters =
                this.udpWaiters.get(sLTextureFetchRequest.textureID);
        if (waiters != null) {
            waiters.remove(sLTextureFetchRequest);
            if (waiters.isEmpty()) {
                this.udpWaiters.remove(
                        sLTextureFetchRequest.textureID);
            }
        }
        TextureUDPTransfer transfer =
                this.udpTransfers.get(sLTextureFetchRequest.textureID);
        if (transfer != null
                && transfer.fetchReq == sLTextureFetchRequest) {
            this.udpTransfers.remove(
                    sLTextureFetchRequest.textureID);
            transfer.abortTransfer();
            /* Waiters still want the texture: requeue them;
             * RunUDPQueue starts one and parks the rest. */
            java.util.List<SLTextureFetchRequest> remaining =
                    this.udpWaiters.remove(
                            sLTextureFetchRequest.textureID);
            if (remaining != null) {
                for (SLTextureFetchRequest waiter : remaining) {
                    this.udpQueue.add(waiter);
                }
            }
        }
        RunUDPQueue();
    }

    @Override // com.lumiyaviewer.lumiya.slproto.modules.SLModule
    public void HandleCloseCircuit() {
        StopFetching();
        super.HandleCloseCircuit();
    }

    @SLMessageHandler
    public final void HandleImageData(ImageData imageData) {
        Intrinsics.checkNotNullParameter(imageData, "imageData");
        java.util.List<SLTextureFetchRequest> done = null;
        File output = null;
        synchronized (this) {
            UUID uuid = imageData.ImageID_Field.ID;
            TextureUDPTransfer textureUDPTransfer =
                    this.udpTransfers.get(uuid);
            if (textureUDPTransfer != null) {
                textureUDPTransfer.HandleImageData(imageData);
                if (textureUDPTransfer.getCompleted()) {
                    this.udpTransfers.remove(uuid);
                    output = textureUDPTransfer.isCommitted()
                            ? textureUDPTransfer.getOutputFile()
                            : null;
                    textureUDPTransfer.fetchReq.outputFile = output;
                    done = drainTransfer(uuid, textureUDPTransfer);
                    RunUDPQueue();
                }
            }
        }
        if (done != null) {
            completeAll(done, output);
        }
    }

    @SLMessageHandler
    public final void HandleImageNotInDatabase(ImageNotInDatabase imageNotInDatabase) {
        Intrinsics.checkNotNullParameter(imageNotInDatabase, "imageNotInDatabase");
        java.util.List<SLTextureFetchRequest> done;
        synchronized (this) {
            Debug.Log("TextureUDP: Image not in database: " + imageNotInDatabase.ImageID_Field.ID);
            UUID uuid = imageNotInDatabase.ImageID_Field.ID;
            TextureUDPTransfer remove = this.udpTransfers.remove(uuid);
            if (remove != null) {
                remove.abortTransfer();
            }
            done = drainTransfer(uuid, remove);
        }
        completeAll(done, null);
        synchronized (this) {
            RunUDPQueue();
        }
    }

    @SLMessageHandler
    public final void HandleImagePacket(ImagePacket imagePacket) {
        Intrinsics.checkNotNullParameter(imagePacket, "imagePacket");
        java.util.List<SLTextureFetchRequest> done = null;
        File output = null;
        synchronized (this) {
            UUID uuid = imagePacket.ImageID_Field.ID;
            TextureUDPTransfer textureUDPTransfer =
                    this.udpTransfers.get(uuid);
            if (textureUDPTransfer != null) {
                textureUDPTransfer.HandleImagePacket(imagePacket);
                if (textureUDPTransfer.getCompleted()) {
                    this.udpTransfers.remove(uuid);
                    output = textureUDPTransfer.isCommitted()
                            ? textureUDPTransfer.getOutputFile()
                            : null;
                    textureUDPTransfer.fetchReq.outputFile = output;
                    done = drainTransfer(uuid, textureUDPTransfer);
                    RunUDPQueue();
                }
            }
        }
        if (done != null) {
            completeAll(done, output);
        }
    }

    @Override // com.lumiyaviewer.lumiya.slproto.modules.SLIdleHandler
    public void ProcessIdle() {
        long currentTimeMillis = System.currentTimeMillis();
        if (currentTimeMillis < this.lastCheckForStalls + 1000L) {
            return;
        }
        this.lastCheckForStalls = currentTimeMillis;
        java.util.List<SLTextureFetchRequest> failed =
                new java.util.ArrayList<>();
        synchronized (this) {
            try {
                java.util.List<UUID> stalled =
                        new java.util.ArrayList<>();
                for (Map.Entry<UUID, TextureUDPTransfer> entry
                        : this.udpTransfers.entrySet()) {
                    if (entry.getValue().hasStalled()
                            && !entry.getValue().RetryTransfer(
                                    getAgentCircuit(),
                                    getCircuitInfoField())) {
                        Debug.Printf("Cannot retry texture %s",
                                entry.getKey().toString());
                        stalled.add(entry.getKey());
                    }
                }
                for (UUID uuid : stalled) {
                    TextureUDPTransfer remove =
                            this.udpTransfers.remove(uuid);
                    if (remove != null) {
                        remove.abortTransfer();
                    }
                    failed.addAll(drainTransfer(uuid, remove));
                }
                if (!stalled.isEmpty()) {
                    RunUDPQueue();
                }
            } catch (ConcurrentModificationException e) {
                Debug.Warning(e);
            }
        }
        completeAll(failed, null);
    }

    /* BUILD 9.99: complete everything with the ordinary
     * failure instead of dropping queued requests on the
     * floor (they stayed in requestMap forever, joining
     * every later request across relogins). */
    public final void StopFetching() {
        java.util.List<SLTextureFetchRequest> pending =
                new java.util.ArrayList<>();
        synchronized (this) {
            SLTextureFetchRequest queued;
            while ((queued = this.udpQueue.poll()) != null) {
                pending.add(queued);
            }
            for (TextureUDPTransfer transfer
                    : this.udpTransfers.values()) {
                transfer.abortTransfer();
                pending.add(transfer.fetchReq);
            }
            this.udpTransfers.clear();
            for (java.util.List<SLTextureFetchRequest> waiters
                    : this.udpWaiters.values()) {
                pending.addAll(waiters);
            }
            this.udpWaiters.clear();
        }
        completeAll(pending, null);
    }

    public final void UpdatePriority(SLTextureFetchRequest sLTextureFetchRequest) {
        Intrinsics.checkNotNullParameter(sLTextureFetchRequest, "sLTextureFetchRequest");
        this.udpQueue.updatePriority(sLTextureFetchRequest);
    }

    public final String getAgentAppearanceService() {
        return this.agentAppearanceService;
    }

    public final String getCapURL() {
        return this.capURL;
    }
}
