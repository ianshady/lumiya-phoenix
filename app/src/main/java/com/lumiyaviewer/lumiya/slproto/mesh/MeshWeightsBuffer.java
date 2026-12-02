package com.lumiyaviewer.lumiya.slproto.mesh;

import com.lumiyaviewer.rawbuffers.DirectByteBuffer;
import kotlin.Metadata;

/* JADX INFO: compiled from: MeshWeightsBuffer.kt */
/* JADX INFO: loaded from: classes7.dex */
@Metadata(d1 = {"\u0000\u001a\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0016\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004R\u0010\u0010\u0005\u001a\u00020\u00068\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0007\u001a\u00020\u00068\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\b"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/mesh/MeshWeightsBuffer;", "", "size", "", "(I)V", "jointIndexBuffer", "Lcom/lumiyaviewer/rawbuffers/DirectByteBuffer;", "weightsBuffer", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class MeshWeightsBuffer {
    public final DirectByteBuffer jointIndexBuffer;
    public final DirectByteBuffer weightsBuffer;

    public MeshWeightsBuffer(int size) {
        this.jointIndexBuffer = new DirectByteBuffer(size * 4);
        this.weightsBuffer = new DirectByteBuffer(size * 4 * 4);
    }
}
