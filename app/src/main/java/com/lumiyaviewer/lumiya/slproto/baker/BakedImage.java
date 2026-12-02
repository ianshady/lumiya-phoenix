package com.lumiyaviewer.lumiya.slproto.baker;

import android.graphics.Bitmap;
import com.lumiyaviewer.lumiya.openjpeg.OpenJPEG;
import java.io.File;
import java.io.IOException;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: BakedImage.kt */
/* JADX INFO: loaded from: classes13.dex */
@Metadata(d1 = {"\u0000:\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\b\u0016\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u000e\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\fJ\u000e\u0010\r\u001a\u00020\n2\u0006\u0010\u000e\u001a\u00020\u000fJ\b\u0010\u0010\u001a\u0004\u0018\u00010\u0011J\u0006\u0010\u0012\u001a\u00020\u0006J\b\u0010\u0013\u001a\u0004\u0018\u00010\bJ\u0010\u0010\u0014\u001a\u00020\n2\b\u0010\u0015\u001a\u0004\u0018\u00010\bR\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0007\u001a\u0004\u0018\u00010\bX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u0016"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/baker/BakedImage;", "", "layerSet", "Lcom/lumiyaviewer/lumiya/slproto/baker/BakeLayerSet;", "(Lcom/lumiyaviewer/lumiya/slproto/baker/BakeLayerSet;)V", "resultImage", "Lcom/lumiyaviewer/lumiya/openjpeg/OpenJPEG;", "uploadedID", "Ljava/util/UUID;", "Bake", "", "bakeProcess", "Lcom/lumiyaviewer/lumiya/slproto/baker/BakeProcess;", "SaveToJPEG2K", "file", "Ljava/io/File;", "getAsBitmap", "Landroid/graphics/Bitmap;", "getBakedImage", "getUploadedID", "setUploadedID", "uuid", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class BakedImage {
    private final BakeLayerSet layerSet;
    private final OpenJPEG resultImage;
    private UUID uploadedID;

    public BakedImage(BakeLayerSet layerSet) {
        Intrinsics.checkNotNullParameter(layerSet, "layerSet");
        this.layerSet = layerSet;
        this.resultImage = new OpenJPEG(this.layerSet.width, this.layerSet.height, 4, 4, 1, -1);
        this.resultImage.setComponent(4, (byte) -1);
    }

    /* JADX WARN: Code duplicated, block: B:12:0x002a  */
    public final void Bake(BakeProcess bakeProcess) {
        Intrinsics.checkNotNullParameter(bakeProcess, "bakeProcess");
        for (BakeLayer bakeLayer : this.layerSet.layers) {
            bakeLayer.Bake(this.resultImage, bakeProcess);
        }
        if (this.layerSet.clear_alpha) {
            this.resultImage.setComponent(3, (byte) -1);
        } else if (!(this.layerSet.maskLayers.length == 0)) {
            this.resultImage.setComponent(3, (byte) -1);
        }
        for (BakeLayer bakeLayer2 : this.layerSet.maskLayers) {
            bakeLayer2.BakeAlpha(this.resultImage, bakeProcess);
        }
    }

    public final void SaveToJPEG2K(File file) throws IOException {
        Intrinsics.checkNotNullParameter(file, "file");
        this.resultImage.SaveJPEG2K(file);
    }

    public final Bitmap getAsBitmap() {
        return this.resultImage.getAsBitmap();
    }

    /* JADX INFO: renamed from: getBakedImage, reason: from getter */
    public final OpenJPEG getResultImage() {
        return this.resultImage;
    }

    public final UUID getUploadedID() {
        return this.uploadedID;
    }

    public final void setUploadedID(UUID uuid) {
        this.uploadedID = uuid;
    }
}
