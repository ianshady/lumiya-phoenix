package com.lumiyaviewer.lumiya.render.spatial;

import com.lumiyaviewer.lumiya.render.DrawableObject;
import com.lumiyaviewer.lumiya.render.DrawableStore;
import com.lumiyaviewer.lumiya.render.avatar.DrawableAvatar;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectInfo;
import java.lang.ref.WeakReference;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: DrawListPrimEntry.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u00008\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0016\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u0010\u0010\b\u001a\u00020\t2\u0006\u0010\n\u001a\u00020\u000bH\u0016J\u0018\u0010\f\u001a\u00020\u00072\u0006\u0010\r\u001a\u00020\u000e2\b\u0010\u000f\u001a\u0004\u0018\u00010\u0010J\b\u0010\u0011\u001a\u0004\u0018\u00010\u0007R\u0016\u0010\u0005\u001a\n\u0012\u0004\u0012\u00020\u0007\u0018\u00010\u0006X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u0012"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/spatial/DrawListPrimEntry;", "Lcom/lumiyaviewer/lumiya/render/spatial/DrawListObjectEntry;", "objectInfo", "Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectInfo;", "(Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectInfo;)V", "drawableObject", "Ljava/lang/ref/WeakReference;", "Lcom/lumiyaviewer/lumiya/render/DrawableObject;", "addToDrawList", "", "drawList", "Lcom/lumiyaviewer/lumiya/render/spatial/DrawList;", "getDrawableAttachment", "drawableStore", "Lcom/lumiyaviewer/lumiya/render/DrawableStore;", "drawableAvatar", "Lcom/lumiyaviewer/lumiya/render/avatar/DrawableAvatar;", "getDrawableObject", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class DrawListPrimEntry extends DrawListObjectEntry {
    private volatile WeakReference<DrawableObject> drawableObject;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public DrawListPrimEntry(SLObjectInfo objectInfo) {
        super(objectInfo);
        Intrinsics.checkNotNullParameter(objectInfo, "objectInfo");
    }

    @Override // com.lumiyaviewer.lumiya.render.spatial.DrawListEntry
    public void addToDrawList(DrawList drawList) {
        addToDrawList(drawList, LodTier.FULL,
                Float.POSITIVE_INFINITY, 0L);
    }

    /* BUILD 9.45: draw-list entry carrying the rebuild's
     * raw LOD decision (SpatialTreeNode, beside DrawCull).
     * The drawable applies hysteresis and re-requests only
     * on an applied-tier change; a freshly created drawable
     * requested FULL in its constructor and the tier
     * re-request supersedes it through the stale-landing
     * guards. Paths with no decision (own-avatar node)
     * delegate FULL above. */
    public final void addToDrawList(DrawList drawList, int rawTier,
                                    float tan, long nowMs) {
        Intrinsics.checkNotNullParameter(drawList, "drawList");
        WeakReference<DrawableObject> weakReference = this.drawableObject;
        DrawableObject drawableObject = weakReference != null ? weakReference.get() : null;
        if (drawableObject == null) {
            drawableObject = new DrawableObject(drawList.drawableStore, this.objectInfo, null);
            this.drawableObject = new WeakReference<>(drawableObject);
        }
        drawableObject.applyLodTier(rawTier, tan, nowMs);
        drawList.objects.add(drawableObject);
    }

    public final DrawableObject getDrawableAttachment(DrawableStore drawableStore, DrawableAvatar drawableAvatar) {
        Intrinsics.checkNotNullParameter(drawableStore, "drawableStore");
        WeakReference<DrawableObject> weakReference = this.drawableObject;
        DrawableObject existing = weakReference != null ? weakReference.get() : null;
        if (existing != null) {
            if (drawableAvatar != null) {
                // BUILD 9.14: claim the wearer -- an existing
                // drawable may have been created by addToDrawList
                // with attachedTo=null (or a previous wearer),
                // which silently kept its rigged overrides out
                // of the wearer's fold.
                existing.setAttachedTo(drawableAvatar);
                existing.rewearBakes();
            }
            return existing;
        }
        DrawableObject created = new DrawableObject(drawableStore, this.objectInfo, drawableAvatar);
        this.drawableObject = new WeakReference<>(created);
        return created;
    }

    public final DrawableObject getDrawableObject() {
        WeakReference<DrawableObject> weakReference = this.drawableObject;
        if (weakReference != null) {
            return weakReference.get();
        }
        return null;
    }
}
