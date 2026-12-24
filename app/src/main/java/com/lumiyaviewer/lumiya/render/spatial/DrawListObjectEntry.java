package com.lumiyaviewer.lumiya.render.spatial;

import com.lumiyaviewer.lumiya.slproto.objects.SLObjectInfo;
import com.lumiyaviewer.lumiya.slproto.types.Vector3Array;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: DrawListObjectEntry.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0000\b&\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u0006\u0010\u0005\u001a\u00020\u0003J\u0006\u0010\u0006\u001a\u00020\u0007R\u0010\u0010\u0002\u001a\u00020\u00038\u0004X\u0085\u0004¢\u0006\u0002\n\u0000¨\u0006\b"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/spatial/DrawListObjectEntry;", "Lcom/lumiyaviewer/lumiya/render/spatial/DrawListEntry;", "objectInfo", "Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectInfo;", "(Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectInfo;)V", "getObjectInfo", "updateBoundingBox", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public abstract class DrawListObjectEntry extends DrawListEntry {
    protected final SLObjectInfo objectInfo;

    public DrawListObjectEntry(SLObjectInfo objectInfo) {
        Intrinsics.checkNotNullParameter(objectInfo, "objectInfo");
        this.objectInfo = objectInfo;
    }

    public final SLObjectInfo getObjectInfo() {
        return this.objectInfo;
    }

    /* BUILD 9.118 (Firestorm spatial comparison):
     * last-indexed snapshot for no-op suppression.
     * Firestorm culls per frame and only re-groups
     * on MOVED; Phoenix invalidated the persistent
     * DrawList on every object update, even when
     * nothing spatial changed. The snapshot is the
     * bbox + exemption flags at the last real index
     * update -- never refreshed by a suppressed
     * update, so slow drift accumulates against it
     * and crosses the epsilon instead of creeping
     * forever under it. */
    public final float[] indexedBoundingBox = new float[6];
    public int indexedExemptionFlags;
    public boolean indexedSnapshotValid;
    public void snapshotIndexed(int exemptionFlags) {
        System.arraycopy(this.boundingBox, 0,
                this.indexedBoundingBox, 0, 6);
        this.indexedExemptionFlags = exemptionFlags;
        this.indexedSnapshotValid = true;
    }
    public void clearIndexedSnapshot() {
        this.indexedSnapshotValid = false;
    }

    public final void updateBoundingBox() {
        float[] worldMatrix = this.objectInfo.getWorldMatrix();
        if (worldMatrix == null) {
            return;
        }
        Vector3Array objectCoords = this.objectInfo.getObjectCoords();
        float[] data = objectCoords.getData();
        int elementOffset = objectCoords.getElementOffset(1);
        for (int i = 0; i < 3; i++) {
            float f = worldMatrix[i + 12];
            this.boundingBox[i + 3] = f;
            this.boundingBox[i] = f;
        }
        for (int j = 0; j < 3; j++) {
            for (int k = 0; k < 3; k++) {
                float f2 = worldMatrix[(j * 4) + k] * ((-data[elementOffset + k]) / 2.0f);
                float f3 = worldMatrix[(j * 4) + k] * (data[elementOffset + k] / 2.0f);
                if (f2 < f3) {
                    float[] fArr = this.boundingBox;
                    fArr[j] = fArr[j] + f2;
                    float[] fArr2 = this.boundingBox;
                    int i2 = j + 3;
                    fArr2[i2] = fArr2[i2] + f3;
                } else {
                    float[] fArr3 = this.boundingBox;
                    fArr3[j] = fArr3[j] + f3;
                    float[] fArr4 = this.boundingBox;
                    int i3 = j + 3;
                    fArr4[i3] = fArr4[i3] + f2;
                }
            }
        }
        int i6 = 0;
        while (i6 < 3) {
            float f4 = i6 == 2 ? 4096.0f : 256.0f;
            this.boundingBox[i6] = Math.min(f4, Math.max(0.0f, this.boundingBox[i6]));
            this.boundingBox[i6 + 3] = Math.min(f4, Math.max(0.0f, this.boundingBox[i6 + 3]));
            i6++;
        }
    }
}
