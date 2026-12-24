package com.lumiyaviewer.lumiya.render.spatial;

import com.lumiyaviewer.lumiya.render.avatar.AvatarDistancePolicy;
import com.lumiyaviewer.lumiya.render.avatar.DrawableAvatar;
import com.lumiyaviewer.lumiya.render.avatar.DrawableAvatarStub;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectAvatarInfo;
import java.lang.ref.WeakReference;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: DrawListAvatarEntry.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u00000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u0010\u0010\n\u001a\u00020\u000b2\u0006\u0010\f\u001a\u00020\rH\u0016J\u0006\u0010\u000e\u001a\u00020\u0003R\u0016\u0010\u0005\u001a\n\u0012\u0004\u0012\u00020\u0007\u0018\u00010\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u0016\u0010\b\u001a\n\u0012\u0004\u0012\u00020\t\u0018\u00010\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u000f"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/spatial/DrawListAvatarEntry;", "Lcom/lumiyaviewer/lumiya/render/spatial/DrawListObjectEntry;", "objectAvatarInfo", "Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectAvatarInfo;", "(Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectAvatarInfo;)V", "drawableAvatar", "Ljava/lang/ref/WeakReference;", "Lcom/lumiyaviewer/lumiya/render/avatar/DrawableAvatar;", "drawableAvatarStub", "Lcom/lumiyaviewer/lumiya/render/avatar/DrawableAvatarStub;", "addToDrawList", "", "drawList", "Lcom/lumiyaviewer/lumiya/render/spatial/DrawList;", "getObjectAvatarInfo", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class DrawListAvatarEntry extends DrawListObjectEntry {
    private WeakReference<DrawableAvatar> drawableAvatar;
    private WeakReference<DrawableAvatarStub> drawableAvatarStub;
    private final SLObjectAvatarInfo objectAvatarInfo;
    /* BUILD 9.108: last assigned distance tier + pixel
     * area, for hysteresis and the 1 Hz resort throttle
     * in DrawList.finalizeAvatars. -1 = never assigned. */
    public int lastTier = -1;
    public double lastPixelArea;
    public int lastRank;
    /* BUILD 9.113: scan/state fields beside the
     * above. lastDistSelfM / lastComplexity refresh
     * every finalizeAvatars; lastBudgetProtected /
     * lastBudgetDemoted are the last resort's bounded
     * budget set (DrawList sets them; materialize
     * signature unchanged). Entry persists across
     * DrawList rebuilds, the lastTier precedent. */
    public float lastDistSelfM;
    public long lastComplexity;
    public boolean lastBudgetProtected;
    public boolean lastBudgetDemoted;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public DrawListAvatarEntry(SLObjectAvatarInfo objectAvatarInfo) {
        super(objectAvatarInfo);
        Intrinsics.checkNotNullParameter(objectAvatarInfo, "objectAvatarInfo");
        this.objectAvatarInfo = objectAvatarInfo;
    }

    /* BUILD 9.108: avatar entries no longer claim a
     * full slot first-come in bin order. They enqueue as
     * candidates; DrawList.finalizeAvatars ranks by
     * Firestorm pixel area (self first, near guard,
     * hysteresis) and materializes full / simplified /
     * names-only. SpatialTree.addDrawables always
     * finalizes, so no caller sees an unranked list. */
    @Override // com.lumiyaviewer.lumiya.render.spatial.DrawListEntry
    public void addToDrawList(DrawList drawList) {
        Intrinsics.checkNotNullParameter(drawList, "drawList");
        drawList.enqueueAvatar(this);
    }

    /* Materialize this entry at its assigned tier.
     * Names-only uses the stub cache exactly as before;
     * full and simplified share the avatar cache (the
     * tier flag on DrawableAvatar decides submission). */
    public void materialize(DrawList drawList, int tier,
            int rank, float distM, double area,
            long complexity) {
        this.lastTier = tier;
        this.lastRank = rank;
        this.lastPixelArea = area;
        if (tier == AvatarDistancePolicy.TIER_NAMES_ONLY
                && !this.objectAvatarInfo
                        .getIsMyAvatarField()) {
            DrawableAvatarStub drawableAvatarStub;
            WeakReference<DrawableAvatarStub> weakReference =
                    this.drawableAvatarStub;
            if (weakReference == null
                    || (drawableAvatarStub =
                            weakReference.get()) == null) {
                drawableAvatarStub = drawList.drawableStore
                        .drawableAvatarStubCache
                        .getUnchecked(this.objectAvatarInfo);
                this.drawableAvatarStub =
                        new WeakReference<>(drawableAvatarStub);
            } else {
                drawList.drawableStore
                        .drawableAvatarStubCache
                        .getIfPresent(this.objectAvatarInfo);
            }
            drawList.avatarStubs.add(drawableAvatarStub);
            return;
        }
        DrawableAvatar drawableAvatar;
        WeakReference<DrawableAvatar> weakReference2 =
                this.drawableAvatar;
        if (weakReference2 == null
                || (drawableAvatar = weakReference2.get())
                        == null) {
            drawableAvatar = drawList.drawableStore
                    .drawableAvatarCache
                    .getUnchecked(this.objectAvatarInfo);
            this.drawableAvatar =
                    new WeakReference<>(drawableAvatar);
        } else {
            /* BUILD 9.74: touch cache recency for a drawn
             * avatar, own avatar included. */
            drawList.drawableStore.drawableAvatarCache
                    .getIfPresent(this.objectAvatarInfo);
        }
        drawableAvatar.setDistanceTier(tier, rank, distM,
                area, complexity);
        /* BUILD 9.122: refresh rank bands key off the
         * live non-impostor cap. */
        drawableAvatar.setDistanceCap(
                drawList.avatarCountLimit);
        drawList.avatars.add(drawableAvatar);
        if (this.objectAvatarInfo.getIsMyAvatarField()) {
            drawList.myAvatar = drawableAvatar;
        }
    }

    /* Cached drawable without creating one (complexity
     * estimate must not force-build every candidate). */
    public DrawableAvatar peekDrawable(DrawList drawList) {
        WeakReference<DrawableAvatar> ref = this.drawableAvatar;
        DrawableAvatar avatar = ref == null ? null : ref.get();
        if (avatar != null) return avatar;
        try {
            return drawList.drawableStore.drawableAvatarCache
                    .getIfPresent(this.objectAvatarInfo);
        } catch (Throwable t) {
            return null;
        }
    }

    public final SLObjectAvatarInfo getObjectAvatarInfo() {
        return this.objectAvatarInfo;
    }
}
