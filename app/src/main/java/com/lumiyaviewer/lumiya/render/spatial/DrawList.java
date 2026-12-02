package com.lumiyaviewer.lumiya.render.spatial;

import com.lumiyaviewer.lumiya.render.DrawableObject;
import com.lumiyaviewer.lumiya.render.DrawableStore;
import com.lumiyaviewer.lumiya.render.avatar.DrawableAvatar;
import com.lumiyaviewer.lumiya.render.avatar.DrawableAvatarStub;
import com.lumiyaviewer.lumiya.render.terrain.DrawableTerrainPatch;
import java.util.ArrayList;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: DrawList.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u0000F\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0010\u0015\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\u0018\u0000 \u00162\u00020\u0001:\u0001\u0016Bw\b\u0002\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0016\u0010\u0004\u001a\u0012\u0012\u0004\u0012\u00020\u00060\u0005j\b\u0012\u0004\u0012\u00020\u0006`\u0007\u0012\u0016\u0010\b\u001a\u0012\u0012\u0004\u0012\u00020\t0\u0005j\b\u0012\u0004\u0012\u00020\t`\u0007\u0012\u0016\u0010\n\u001a\u0012\u0012\u0004\u0012\u00020\u000b0\u0005j\b\u0012\u0004\u0012\u00020\u000b`\u0007\u0012\u0016\u0010\f\u001a\u0012\u0012\u0004\u0012\u00020\r0\u0005j\b\u0012\u0004\u0012\u00020\r`\u0007\u0012\u0006\u0010\u000e\u001a\u00020\u000f¢\u0006\u0002\u0010\u0010J\u0006\u0010\u0014\u001a\u00020\u0015R\u0010\u0010\u000e\u001a\u00020\u000f8\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R \u0010\n\u001a\u0012\u0012\u0004\u0012\u00020\u000b0\u0005j\b\u0012\u0004\u0012\u00020\u000b`\u00078\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R \u0010\b\u001a\u0012\u0012\u0004\u0012\u00020\t0\u0005j\b\u0012\u0004\u0012\u00020\t`\u00078\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0002\u001a\u00020\u00038\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u0011\u001a\u0004\u0018\u00010\t8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R \u0010\u0004\u001a\u0012\u0012\u0004\u0012\u00020\u00060\u0005j\b\u0012\u0004\u0012\u00020\u0006`\u00078\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u0012\u001a\u0004\u0018\u00010\u00138\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R \u0010\f\u001a\u0012\u0012\u0004\u0012\u00020\r0\u0005j\b\u0012\u0004\u0012\u00020\r`\u00078\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\u0017"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/spatial/DrawList;", "", "drawableStore", "Lcom/lumiyaviewer/lumiya/render/DrawableStore;", "objects", "Ljava/util/ArrayList;", "Lcom/lumiyaviewer/lumiya/render/DrawableObject;", "Lkotlin/collections/ArrayList;", "avatars", "Lcom/lumiyaviewer/lumiya/render/avatar/DrawableAvatar;", "avatarStubs", "Lcom/lumiyaviewer/lumiya/render/avatar/DrawableAvatarStub;", "terrain", "Lcom/lumiyaviewer/lumiya/render/terrain/DrawableTerrainPatch;", "avatarCountLimit", "", "(Lcom/lumiyaviewer/lumiya/render/DrawableStore;Ljava/util/ArrayList;Ljava/util/ArrayList;Ljava/util/ArrayList;Ljava/util/ArrayList;I)V", "myAvatar", "renderPasses", "", "initRenderPasses", "", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class DrawList {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    public final int avatarCountLimit;
    public final ArrayList<DrawableAvatarStub> avatarStubs;
    public final ArrayList<DrawableAvatar> avatars;
    public final DrawableStore drawableStore;
    public DrawableAvatar myAvatar;
    public final ArrayList<DrawableObject> objects;
    public int[] renderPasses;
    public final ArrayList<DrawableTerrainPatch> terrain;

    public /* synthetic */ DrawList(DrawableStore drawableStore, ArrayList arrayList, ArrayList arrayList2, ArrayList arrayList3, ArrayList arrayList4, int i, DefaultConstructorMarker defaultConstructorMarker) {
        this(drawableStore, arrayList, arrayList2, arrayList3, arrayList4, i);
    }

    @JvmStatic
    public static final DrawList create(DrawableStore drawableStore, DrawList drawList, int i) {
        return INSTANCE.create(drawableStore, drawList, i);
    }

    private DrawList(DrawableStore drawableStore, ArrayList<DrawableObject> arrayList, ArrayList<DrawableAvatar> arrayList2, ArrayList<DrawableAvatarStub> arrayList3, ArrayList<DrawableTerrainPatch> arrayList4, int avatarCountLimit) {
        this.drawableStore = drawableStore;
        this.objects = arrayList;
        this.avatars = arrayList2;
        this.avatarStubs = arrayList3;
        this.terrain = arrayList4;
        this.avatarCountLimit = avatarCountLimit;
    }

    public final void initRenderPasses() {
        this.renderPasses = new int[this.objects.size()];
    }

    /* JADX INFO: compiled from: DrawList.kt */
    @Metadata(d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\"\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00062\b\u0010\u0007\u001a\u0004\u0018\u00010\u00042\u0006\u0010\b\u001a\u00020\tH\u0007¨\u0006\n"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/spatial/DrawList$Companion;", "", "()V", "create", "Lcom/lumiyaviewer/lumiya/render/spatial/DrawList;", "drawableStore", "Lcom/lumiyaviewer/lumiya/render/DrawableStore;", "previous", "avatarCountLimit", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final DrawList create(DrawableStore drawableStore, DrawList previous, int avatarCountLimit) {
            Intrinsics.checkNotNullParameter(drawableStore, "drawableStore");
            if (previous == null) {
                return new DrawList(drawableStore, new ArrayList(), new ArrayList(), new ArrayList(), new ArrayList(), avatarCountLimit, null);
            }
            return new DrawList(drawableStore, new ArrayList((previous.objects.size() * 4) / 3), new ArrayList((previous.avatars.size() * 4) / 3), new ArrayList((previous.avatarStubs.size() * 4) / 3), new ArrayList((previous.terrain.size() * 4) / 3), avatarCountLimit, null);
        }
    }
}
