package com.lumiyaviewer.lumiya.render.spatial;

import com.lumiyaviewer.lumiya.render.avatar.DrawableAvatar;
import com.lumiyaviewer.lumiya.render.avatar.DrawableAvatarStub;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectInfo;
import com.lumiyaviewer.lumiya.slproto.terrain.TerrainData;
import java.lang.ref.WeakReference;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SpatialIndex.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u0000>\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\b\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0003\u0018\u0000 \u00192\u00020\u0001:\u0002\u0019\u001aB\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0010\u0010\u0007\u001a\u00020\b2\b\u0010\t\u001a\u0004\u0018\u00010\u0001J\u0018\u0010\n\u001a\u00020\u00062\u0006\u0010\u000b\u001a\u00020\u00062\b\u0010\t\u001a\u0004\u0018\u00010\u0001J\u0010\u0010\f\u001a\u0004\u0018\u00010\r2\u0006\u0010\u000e\u001a\u00020\u000fJ\b\u0010\u0010\u001a\u0004\u0018\u00010\u0006J\u000e\u0010\u0011\u001a\u00020\b2\u0006\u0010\u0012\u001a\u00020\u0013J\u001e\u0010\u0014\u001a\u00020\b2\u0006\u0010\u0015\u001a\u00020\u00132\u0006\u0010\u0016\u001a\u00020\u00132\u0006\u0010\u0017\u001a\u00020\u0018R\u0016\u0010\u0003\u001a\n\u0012\u0004\u0012\u00020\u0001\u0018\u00010\u0004X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0005\u001a\u0004\u0018\u00010\u0006X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u001b"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/spatial/SpatialIndex;", "", "()V", "indexHolder", "Ljava/lang/ref/WeakReference;", "objectIndex", "Lcom/lumiyaviewer/lumiya/render/spatial/SpatialObjectIndex;", "DisableObjectIndex", "", "obj", "EnableObjectIndex", "spatialObjectIndex", "getDrawableAvatar", "Lcom/lumiyaviewer/lumiya/render/avatar/DrawableAvatar;", "objectInfo", "Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectInfo;", "getObjectIndex", "setAvatarCountLimit", "avatarCountLimit", "", "updateTerrainPatch", "x", "y", "terrainData", "Lcom/lumiyaviewer/lumiya/slproto/terrain/TerrainData;", "Companion", "InstanceHolder", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class SpatialIndex {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private volatile WeakReference<Object> indexHolder;
    private volatile SpatialObjectIndex objectIndex;

    public /* synthetic */ SpatialIndex(DefaultConstructorMarker defaultConstructorMarker) {
        this();
    }

    @JvmStatic
    public static final SpatialIndex getInstance() {
        return INSTANCE.getInstance();
    }

    private SpatialIndex() {
    }

    /* JADX INFO: compiled from: SpatialIndex.kt */
    @Metadata(d1 = {"\u0000\u0014\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\bÂ\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002R\u0011\u0010\u0003\u001a\u00020\u0004¢\u0006\b\n\u0000\u001a\u0004\b\u0005\u0010\u0006¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/spatial/SpatialIndex$InstanceHolder;", "", "()V", "instance", "Lcom/lumiyaviewer/lumiya/render/spatial/SpatialIndex;", "getInstance", "()Lcom/lumiyaviewer/lumiya/render/spatial/SpatialIndex;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final class InstanceHolder {
        public static final InstanceHolder INSTANCE = new InstanceHolder();
        private static final SpatialIndex instance = new SpatialIndex(null);

        private InstanceHolder() {
        }

        public final SpatialIndex getInstance() {
            return instance;
        }
    }

    /* BUILD 9.5-diag (Desk B): may a shutting-down renderer
     * clear the singleton index? Only when it is the current
     * holder (or the holder is already gone). Factored out
     * for the rig; mirrors TextureMemoryTracker
     * .clearActiveRenderer's identity guard. */
    static boolean shouldClearIndex(Object heldObject, Object caller) {
        return heldObject == caller || heldObject == null;
    }

    public final synchronized void DisableObjectIndex(Object obj) {
        SpatialObjectIndex currentObjectIndex = this.objectIndex;
        WeakReference<Object> weakReference = this.indexHolder;
        Object heldObject = weakReference != null ? weakReference.get() : null;
        /* BUILD 9.5-diag (Desk B conviction): this used to null
         * indexHolder/objectIndex UNCONDITIONALLY. An Advanced
         * toggle restarts the activity (finish + startActivity);
         * the new activity's surface enables its index, and only
         * afterwards is the superseded activity destroyed, whose
         * renderer shutdown then nulled the LIVE session's index
         * routing (SLObjectInfo.updateSpatialIndex reads
         * getObjectIndex()) while leaving the index itself
         * enabled -- object/avatar updates stopped reaching the
         * new session's draw list, the surviving-state fault
         * behind the shredded scene after re-enabling Advanced
         * (Nessa 2026-12-10). A superseded renderer's shutdown
         * must not touch the live index. */
        if (!shouldClearIndex(heldObject, obj)) {
            return;
        }
        if (currentObjectIndex != null) {
            currentObjectIndex.disableIndex();
        }
        this.indexHolder = null;
        this.objectIndex = null;
    }

    public final synchronized SpatialObjectIndex EnableObjectIndex(SpatialObjectIndex spatialObjectIndex, Object obj) {
        Intrinsics.checkNotNullParameter(spatialObjectIndex, "spatialObjectIndex");
        this.objectIndex = spatialObjectIndex;
        this.indexHolder = new WeakReference<>(obj);
        return spatialObjectIndex;
    }

    public final DrawableAvatar getDrawableAvatar(SLObjectInfo objectInfo) {
        Intrinsics.checkNotNullParameter(objectInfo, "objectInfo");
        SpatialObjectIndex spatialObjectIndex = this.objectIndex;
        if (spatialObjectIndex != null) {
            return spatialObjectIndex.getDrawableAvatar(objectInfo);
        }
        return null;
    }

    public final DrawableAvatarStub getDrawableAvatarStub(SLObjectInfo objectInfo) {
        Intrinsics.checkNotNullParameter(objectInfo, "objectInfo");
        SpatialObjectIndex spatialObjectIndex = this.objectIndex;
        if (spatialObjectIndex != null) {
            return spatialObjectIndex.getDrawableAvatarStub(objectInfo);
        }
        return null;
    }

    public final synchronized SpatialObjectIndex getObjectIndex() {
        return this.objectIndex;
    }

    public final void setAvatarCountLimit(int avatarCountLimit) {
        SpatialObjectIndex spatialObjectIndex = this.objectIndex;
        if (spatialObjectIndex != null) {
            spatialObjectIndex.setAvatarCountLimit(avatarCountLimit);
        }
    }

    /* BUILD 9.120 restore fix passthrough. */
    public final void forceAvatarTierRefresh() {
        SpatialObjectIndex spatialObjectIndex =
                this.objectIndex;
        if (spatialObjectIndex != null) {
            spatialObjectIndex.forceAvatarTierRefresh();
        }
    }

    public final void updateTerrainPatch(int x, int y, TerrainData terrainData) {
        Intrinsics.checkNotNullParameter(terrainData, "terrainData");
        SpatialObjectIndex spatialObjectIndex = this.objectIndex;
        if (spatialObjectIndex != null) {
            spatialObjectIndex.updateTerrainPatch(x, y, terrainData);
        }
    }

    /* JADX INFO: compiled from: SpatialIndex.kt */
    @Metadata(d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\b\u0010\u0003\u001a\u00020\u0004H\u0007¨\u0006\u0005"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/spatial/SpatialIndex$Companion;", "", "()V", "getInstance", "Lcom/lumiyaviewer/lumiya/render/spatial/SpatialIndex;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final SpatialIndex getInstance() {
            return InstanceHolder.INSTANCE.getInstance();
        }
    }
}
