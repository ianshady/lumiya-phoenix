package com.lumiyaviewer.lumiya.slproto.baker;

import com.lumiyaviewer.lumiya.slproto.avatar.BakedTextureIndex;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: BakeLayerSet.kt */
/* JADX INFO: loaded from: classes13.dex */
@Metadata(d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0011\n\u0002\u0018\u0002\n\u0002\b\u0004\b\u0016\u0018\u00002\u00020\u0001BA\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0005\u0012\u0006\u0010\u0007\u001a\u00020\b\u0012\f\u0010\t\u001a\b\u0012\u0004\u0012\u00020\u000b0\n\u0012\f\u0010\f\u001a\b\u0012\u0004\u0012\u00020\u000b0\n¢\u0006\u0002\u0010\rR\u0012\u0010\u0002\u001a\u00020\u00038\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0007\u001a\u00020\b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0006\u001a\u00020\u00058\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\t\u001a\b\u0012\u0004\u0012\u00020\u000b0\n8\u0006@\u0006X\u0087\u000e¢\u0006\u0004\n\u0002\u0010\u000eR\u001a\u0010\f\u001a\b\u0012\u0004\u0012\u00020\u000b0\n8\u0006@\u0006X\u0087\u000e¢\u0006\u0004\n\u0002\u0010\u000eR\u0012\u0010\u0004\u001a\u00020\u00058\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u000f"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/baker/BakeLayerSet;", "", "bakedTextureIndex", "Lcom/lumiyaviewer/lumiya/slproto/avatar/BakedTextureIndex;", "width", "", "height", "clear_alpha", "", "layers", "", "Lcom/lumiyaviewer/lumiya/slproto/baker/BakeLayer;", "maskLayers", "(Lcom/lumiyaviewer/lumiya/slproto/avatar/BakedTextureIndex;IIZ[Lcom/lumiyaviewer/lumiya/slproto/baker/BakeLayer;[Lcom/lumiyaviewer/lumiya/slproto/baker/BakeLayer;)V", "[Lcom/lumiyaviewer/lumiya/slproto/baker/BakeLayer;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class BakeLayerSet {
    public BakedTextureIndex bakedTextureIndex;
    public boolean clear_alpha;
    public int height;
    public BakeLayer[] layers;
    public BakeLayer[] maskLayers;
    public int width;

    public BakeLayerSet(BakedTextureIndex bakedTextureIndex, int width, int height, boolean clear_alpha, BakeLayer[] layers, BakeLayer[] maskLayers) {
        Intrinsics.checkNotNullParameter(bakedTextureIndex, "bakedTextureIndex");
        Intrinsics.checkNotNullParameter(layers, "layers");
        Intrinsics.checkNotNullParameter(maskLayers, "maskLayers");
        this.bakedTextureIndex = bakedTextureIndex;
        this.width = width;
        this.height = height;
        this.clear_alpha = clear_alpha;
        this.layers = layers;
        this.maskLayers = maskLayers;
    }
}
