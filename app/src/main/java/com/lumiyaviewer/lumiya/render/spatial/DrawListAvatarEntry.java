package com.lumiyaviewer.lumiya.render.spatial;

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

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public DrawListAvatarEntry(SLObjectAvatarInfo objectAvatarInfo) {
        super(objectAvatarInfo);
        Intrinsics.checkNotNullParameter(objectAvatarInfo, "objectAvatarInfo");
        this.objectAvatarInfo = objectAvatarInfo;
    }

    @Override // com.lumiyaviewer.lumiya.render.spatial.DrawListEntry
    public void addToDrawList(DrawList drawList) {
        DrawableAvatar drawableAvatar;
        DrawableAvatarStub drawableAvatarStub;
        Intrinsics.checkNotNullParameter(drawList, "drawList");
        if (drawList.avatars.size() >= drawList.avatarCountLimit && !this.objectAvatarInfo.getIsMyAvatarField()) {
            WeakReference<DrawableAvatarStub> weakReference = this.drawableAvatarStub;
            if (weakReference == null || (drawableAvatarStub = weakReference.get()) == null) {
                DrawableAvatarStub unchecked = drawList.drawableStore.drawableAvatarStubCache.getUnchecked(this.objectAvatarInfo);
                DrawableAvatarStub it = unchecked;
                this.drawableAvatarStub = new WeakReference<>(it);
                drawableAvatarStub = unchecked;
            } else {
                /* BUILD 9.74 (desk-b rank 1): touch cache
                 * recency for a drawn stub. Without this the
                 * strong cap's LRU is creation-time and can
                 * evict a live entry. Harmless in weak mode. */
                drawList.drawableStore.drawableAvatarStubCache.getIfPresent(this.objectAvatarInfo);
            }
            drawList.avatarStubs.add(drawableAvatarStub);
            return;
        }
        WeakReference<DrawableAvatar> weakReference2 = this.drawableAvatar;
        if (weakReference2 == null || (drawableAvatar = weakReference2.get()) == null) {
            DrawableAvatar unchecked2 = drawList.drawableStore.drawableAvatarCache.getUnchecked(this.objectAvatarInfo);
            DrawableAvatar it2 = unchecked2;
            this.drawableAvatar = new WeakReference<>(it2);
            drawableAvatar = unchecked2;
        } else {
            /* BUILD 9.74 (desk-b rank 1): touch cache
             * recency for a drawn avatar, own avatar
             * included -- it is created first at login and
             * was a prime LRU eviction candidate under the
             * 9.73 strong cap. Harmless in weak mode. */
            drawList.drawableStore.drawableAvatarCache.getIfPresent(this.objectAvatarInfo);
        }
        drawList.avatars.add(drawableAvatar);
        if (this.objectAvatarInfo.getIsMyAvatarField()) {
            drawList.myAvatar = drawableAvatar;
        }
    }

    public final SLObjectAvatarInfo getObjectAvatarInfo() {
        return this.objectAvatarInfo;
    }
}
