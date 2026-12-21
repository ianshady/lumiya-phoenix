package com.lumiyaviewer.lumiya.render.spatial;

import kotlin.collections.KtCollectionsDefaults;


import com.lumiyaviewer.lumiya.render.terrain.DrawableTerrainPatch;
import com.lumiyaviewer.lumiya.slproto.terrain.TerrainPatchInfo;
import kotlin.Metadata;
import kotlin.collections.ArraysKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: DrawListTerrainEntry.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u00000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\u0018\u0000 \u00112\u00020\u0001:\u0001\u0011B\u001d\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0005¢\u0006\u0002\u0010\u0007J\u0010\u0010\u000b\u001a\u00020\f2\u0006\u0010\r\u001a\u00020\u000eH\u0016J\u000e\u0010\u000f\u001a\u00020\f2\u0006\u0010\u0010\u001a\u00020\u0003R\u0016\u0010\b\u001a\n\u0012\u0004\u0012\u00020\n\u0018\u00010\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0012"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/spatial/DrawListTerrainEntry;", "Lcom/lumiyaviewer/lumiya/render/spatial/DrawListEntry;", "patchInfo", "Lcom/lumiyaviewer/lumiya/slproto/terrain/TerrainPatchInfo;", "patchX", "", "patchY", "(Lcom/lumiyaviewer/lumiya/slproto/terrain/TerrainPatchInfo;II)V", "drawablePatch", "Ljava/lang/ref/WeakReference;", "Lcom/lumiyaviewer/lumiya/render/terrain/DrawableTerrainPatch;", "addToDrawList", "", "drawList", "Lcom/lumiyaviewer/lumiya/render/spatial/DrawList;", "updatePatchInfo", "terrainPatchInfo", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class DrawListTerrainEntry extends DrawListEntry {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final int PATCH_SIZE = 16;
    /* BUILD 9.93: strong hold (was WeakReference). The
     * draw list is discarded every frame and the resource
     * consumer maps are weak, so patches were GC-eligible
     * between frames and recreated/re-requested geometry
     * and texture. Bounded by the region patch count. */
    private volatile DrawableTerrainPatch drawablePatch;
    private TerrainPatchInfo patchInfo;
    private final int patchX;
    private final int patchY;

    @JvmStatic
    public static final float[] computeBoundingBox(int i, int i2, float f, float f2) {
        return INSTANCE.computeBoundingBox(i, i2, f, f2);
    }

    public DrawListTerrainEntry(TerrainPatchInfo patchInfo, int patchX, int patchY) {
        Intrinsics.checkNotNullParameter(patchInfo, "patchInfo");
        this.patchInfo = patchInfo;
        this.patchX = patchX;
        this.patchY = patchY;
        updatePatchInfo(this.patchInfo);
    }

    @Override // com.lumiyaviewer.lumiya.render.spatial.DrawListEntry
    public void addToDrawList(DrawList drawList) {
        Intrinsics.checkNotNullParameter(drawList, "drawList");
        DrawableTerrainPatch drawableTerrainPatch = this.drawablePatch;
        if (drawableTerrainPatch == null) {
            drawableTerrainPatch = new DrawableTerrainPatch(drawList.drawableStore.terrainGeometryCache, drawList.drawableStore.glTerrainTextureCache, this.patchInfo, this.patchX, this.patchY);
            this.drawablePatch = drawableTerrainPatch;
        }
        drawList.terrain.add(drawableTerrainPatch);
    }

    public final void updatePatchInfo(TerrainPatchInfo terrainPatchInfo) {
        Intrinsics.checkNotNullParameter(terrainPatchInfo, "terrainPatchInfo");
        this.patchInfo = terrainPatchInfo;
        float[] bounds = INSTANCE.computeBoundingBox(this.patchX, this.patchY, terrainPatchInfo.getMinHeight(), terrainPatchInfo.getMaxHeight());
        KtCollectionsDefaults.copyInto$default(bounds, this.boundingBox, 0, 0, 0, 14, (Object) null);
        this.drawablePatch = null;
    }

    /* JADX INFO: compiled from: DrawListTerrainEntry.kt */
    @Metadata(d1 = {"\u0000\"\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0014\n\u0002\b\u0003\n\u0002\u0010\u0007\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J(\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\u00042\u0006\u0010\b\u001a\u00020\u00042\u0006\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\nH\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000¨\u0006\f"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/spatial/DrawListTerrainEntry$Companion;", "", "()V", "PATCH_SIZE", "", "computeBoundingBox", "", "patchX", "patchY", "minHeight", "", "maxHeight", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final float[] computeBoundingBox(int patchX, int patchY, float minHeight, float maxHeight) {
            return new float[]{patchX * 16, patchY * 16, minHeight, (patchX + 1) * 16, (patchY + 1) * 16, maxHeight};
        }
    }
}
