package com.lumiyaviewer.lumiya.slproto.modules.texfetcher;

import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.render.tex.TexturePriority;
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

    private final synchronized void RunUDPQueue() {
        if (this.udpTransfers.size() < 2) {
            SLTextureFetchRequest sLTextureFetchRequestPoll = this.udpQueue.poll();
            SLTextureFetchRequest it = sLTextureFetchRequestPoll;
            if (sLTextureFetchRequestPoll != null) {
                Intrinsics.checkNotNull(it);
                TextureUDPTransfer textureUDPTransfer = new TextureUDPTransfer(it.destFile, it);
                Map<UUID, TextureUDPTransfer> map = this.udpTransfers;
                UUID uuid = it.textureID;
                Intrinsics.checkNotNull(uuid);
                map.put(uuid, textureUDPTransfer);
                textureUDPTransfer.StartTransfer(getAgentCircuit(), getCircuitInfoField());
            }
        }
    }

    public final void BeginFetch(SLTextureFetchRequest sLTextureFetchRequest) {
        Intrinsics.checkNotNullParameter(sLTextureFetchRequest, "sLTextureFetchRequest");
        SLTextureFetchRequest sLTextureFetchRequest2 = null;
        synchronized (this) {
            File file = sLTextureFetchRequest.destFile;
            if (file != null && file.exists()) {
                sLTextureFetchRequest.outputFile = file;
                sLTextureFetchRequest2 = sLTextureFetchRequest;
            } else {
                this.udpQueue.add(sLTextureFetchRequest);
                RunUDPQueue();
            }
            Unit unit = Unit.INSTANCE;
        }
        if (sLTextureFetchRequest2 == null || sLTextureFetchRequest2.onFetchComplete == null) {
            return;
        }
        SLTextureFetchRequest.TextureFetchCompleteListener textureFetchCompleteListener = sLTextureFetchRequest2.onFetchComplete;
        Intrinsics.checkNotNull(textureFetchCompleteListener);
        textureFetchCompleteListener.OnTextureFetchComplete(sLTextureFetchRequest);
    }

    public final synchronized void CancelFetch(SLTextureFetchRequest sLTextureFetchRequest) {
        Intrinsics.checkNotNullParameter(sLTextureFetchRequest, "sLTextureFetchRequest");
        this.udpQueue.remove(sLTextureFetchRequest);
        Map<UUID, TextureUDPTransfer> map = this.udpTransfers;
        UUID uuid = sLTextureFetchRequest.textureID;
        Intrinsics.checkNotNull(uuid);
        map.remove(uuid);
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
        SLTextureFetchRequest sLTextureFetchRequest = null;
        synchronized (this) {
            Map<UUID, TextureUDPTransfer> map = this.udpTransfers;
            UUID uuid = imageData.ImageID_Field.ID;
            Intrinsics.checkNotNull(uuid);
            TextureUDPTransfer textureUDPTransfer = map.get(uuid);
            if (textureUDPTransfer != null) {
                textureUDPTransfer.HandleImageData(imageData);
                if (textureUDPTransfer.getCompleted()) {
                    Map<UUID, TextureUDPTransfer> map2 = this.udpTransfers;
                    UUID uuid2 = imageData.ImageID_Field.ID;
                    Intrinsics.checkNotNull(uuid2);
                    map2.remove(uuid2);
                    sLTextureFetchRequest = textureUDPTransfer.fetchReq;
                    RunUDPQueue();
                }
            }
            Unit unit = Unit.INSTANCE;
        }
        if (sLTextureFetchRequest == null || sLTextureFetchRequest.onFetchComplete == null) {
            return;
        }
        SLTextureFetchRequest.TextureFetchCompleteListener textureFetchCompleteListener = sLTextureFetchRequest.onFetchComplete;
        Intrinsics.checkNotNull(textureFetchCompleteListener);
        textureFetchCompleteListener.OnTextureFetchComplete(sLTextureFetchRequest);
    }

    @SLMessageHandler
    public final void HandleImageNotInDatabase(ImageNotInDatabase imageNotInDatabase) {
        SLTextureFetchRequest sLTextureFetchRequest;
        Intrinsics.checkNotNullParameter(imageNotInDatabase, "imageNotInDatabase");
        synchronized (this) {
            Debug.Log("TextureUDP: Image not in database: " + imageNotInDatabase.ImageID_Field.ID);
            Map<UUID, TextureUDPTransfer> map = this.udpTransfers;
            UUID uuid = imageNotInDatabase.ImageID_Field.ID;
            Intrinsics.checkNotNull(uuid);
            TextureUDPTransfer remove = map.remove(uuid);
            sLTextureFetchRequest = remove != null ? remove.fetchReq : null;
            Unit unit = Unit.INSTANCE;
        }
        if (sLTextureFetchRequest != null && sLTextureFetchRequest.onFetchComplete != null) {
            SLTextureFetchRequest.TextureFetchCompleteListener textureFetchCompleteListener = sLTextureFetchRequest.onFetchComplete;
            Intrinsics.checkNotNull(textureFetchCompleteListener);
            textureFetchCompleteListener.OnTextureFetchComplete(sLTextureFetchRequest);
        }
        RunUDPQueue();
    }

    @SLMessageHandler
    public final void HandleImagePacket(ImagePacket imagePacket) {
        Intrinsics.checkNotNullParameter(imagePacket, "imagePacket");
        SLTextureFetchRequest sLTextureFetchRequest = null;
        synchronized (this) {
            Map<UUID, TextureUDPTransfer> map = this.udpTransfers;
            UUID uuid = imagePacket.ImageID_Field.ID;
            Intrinsics.checkNotNull(uuid);
            TextureUDPTransfer textureUDPTransfer = map.get(uuid);
            if (textureUDPTransfer != null) {
                textureUDPTransfer.HandleImagePacket(imagePacket);
                if (textureUDPTransfer.getCompleted()) {
                    Map<UUID, TextureUDPTransfer> map2 = this.udpTransfers;
                    UUID uuid2 = imagePacket.ImageID_Field.ID;
                    Intrinsics.checkNotNull(uuid2);
                    map2.remove(uuid2);
                    SLTextureFetchRequest sLTextureFetchRequest2 = textureUDPTransfer.fetchReq;
                    sLTextureFetchRequest2.outputFile = textureUDPTransfer.getOutputFile();
                    RunUDPQueue();
                    sLTextureFetchRequest = sLTextureFetchRequest2;
                }
            }
            Unit unit = Unit.INSTANCE;
        }
        if (sLTextureFetchRequest == null || sLTextureFetchRequest.onFetchComplete == null) {
            return;
        }
        SLTextureFetchRequest.TextureFetchCompleteListener textureFetchCompleteListener = sLTextureFetchRequest.onFetchComplete;
        Intrinsics.checkNotNull(textureFetchCompleteListener);
        textureFetchCompleteListener.OnTextureFetchComplete(sLTextureFetchRequest);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.modules.SLIdleHandler
    public void ProcessIdle() {
        Set<UUID> hashSet2 = null;
        long currentTimeMillis = System.currentTimeMillis();
        if (currentTimeMillis >= this.lastCheckForStalls + ((long) 1000)) {
            this.lastCheckForStalls = currentTimeMillis;
            try {
                for (Map.Entry<UUID, TextureUDPTransfer> entry : this.udpTransfers.entrySet()) {
                    if (entry.getValue().hasStalled() && !entry.getValue().RetryTransfer(getAgentCircuit(), getCircuitInfoField())) {
                        Debug.Printf("Cannot retry texture %s", entry.getKey().toString());
                        Set hashSet3 = hashSet2 == null ? new HashSet() : hashSet2;
                        hashSet3.add(entry.getKey());
                        hashSet2 = hashSet3;
                    }
                }
                if (hashSet2 != null) {
                    for (UUID uuid : hashSet2) {
                        TextureUDPTransfer remove = this.udpTransfers.remove(uuid);
                        if (remove != null) {
                            SLTextureFetchRequest sLTextureFetchRequest = remove.fetchReq;
                            sLTextureFetchRequest.outputFile = null;
                            if (sLTextureFetchRequest.onFetchComplete != null) {
                                SLTextureFetchRequest.TextureFetchCompleteListener textureFetchCompleteListener = sLTextureFetchRequest.onFetchComplete;
                                Intrinsics.checkNotNull(textureFetchCompleteListener);
                                textureFetchCompleteListener.OnTextureFetchComplete(sLTextureFetchRequest);
                            }
                        }
                    }
                    RunUDPQueue();
                }
            } catch (ConcurrentModificationException e) {
                Debug.Warning(e);
            }
        }
    }

    public final void StopFetching() {
        this.udpQueue.clear();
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
