package com.lumiyaviewer.lumiya.slproto.modules.texuploader;

import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.caps.SLCaps;
import com.lumiyaviewer.lumiya.slproto.modules.SLModule;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SLTextureUploader.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u00002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0016\u0018\u00002\u00020\u0001B\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006J\u000e\u0010\u000b\u001a\u00020\f2\u0006\u0010\r\u001a\u00020\u000eJ\b\u0010\u000f\u001a\u00020\fH\u0016R\u0010\u0010\u0007\u001a\u0004\u0018\u00010\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\t\u001a\u0004\u0018\u00010\nX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u0010"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/texuploader/SLTextureUploader;", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLModule;", "agentCircuit", "Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;", "caps", "Lcom/lumiyaviewer/lumiya/slproto/caps/SLCaps;", "(Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;Lcom/lumiyaviewer/lumiya/slproto/caps/SLCaps;)V", "capURL", "", "executor", "Ljava/util/concurrent/ExecutorService;", "BeginUpload", "", "textureUploadRequest", "Lcom/lumiyaviewer/lumiya/slproto/modules/texuploader/SLTextureUploadRequest;", "HandleCloseCircuit", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SLTextureUploader extends SLModule {
    private String capURL;
    private ExecutorService executor;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public SLTextureUploader(SLAgentCircuit agentCircuit, SLCaps caps) {
        super(agentCircuit);
        Intrinsics.checkNotNullParameter(agentCircuit, "agentCircuit");
        Intrinsics.checkNotNullParameter(caps, "caps");
        this.capURL = caps.getCapability(SLCaps.SLCapability.UploadBakedTexture);
        if (this.capURL == null) {
            return;
        }
        this.executor = Executors.newSingleThreadExecutor();
    }

    public final void BeginUpload(SLTextureUploadRequest textureUploadRequest) {
        Intrinsics.checkNotNullParameter(textureUploadRequest, "textureUploadRequest");
        ExecutorService executor = this.executor;
        String capURL = this.capURL;
        if (executor == null || capURL == null) {
            return;
        }
        textureUploadRequest.setCapURL(capURL);
        executor.execute(textureUploadRequest);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.modules.SLModule
    public void HandleCloseCircuit() {
        if (this.executor != null) {
            ExecutorService executorService = this.executor;
            Intrinsics.checkNotNull(executorService);
            executorService.shutdownNow();
            this.executor = null;
        }
        super.HandleCloseCircuit();
    }
}
