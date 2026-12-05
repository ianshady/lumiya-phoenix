package com.lumiyaviewer.lumiya.render.avatar;

import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.openjpeg.OpenJPEG;
import com.lumiyaviewer.lumiya.render.GLTexture;
import com.lumiyaviewer.lumiya.render.RenderContext;
import com.lumiyaviewer.lumiya.render.drawable.DrawableFaceTexture;
import com.lumiyaviewer.lumiya.render.glres.textures.GLTextureCache;
import com.lumiyaviewer.lumiya.render.tex.DrawableTextureParams;
import com.lumiyaviewer.lumiya.res.ResourceConsumer;
import com.lumiyaviewer.lumiya.res.executors.PrimComputeExecutor;
import com.lumiyaviewer.lumiya.res.textures.TextureCache;
import com.lumiyaviewer.lumiya.slproto.avatar.AvatarTextureFaceIndex;
import com.lumiyaviewer.lumiya.slproto.avatar.SLAnimatedMeshData;
import com.lumiyaviewer.lumiya.slproto.avatar.SLPolyMesh;
import com.lumiyaviewer.lumiya.utils.UUIDPool;
import java.util.Arrays;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: DrawableAvatarPart.kt */
/* JADX INFO: loaded from: classes21.dex */
@Metadata(d1 = {"\u0000b\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0014\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\n\n\u0002\u0018\u0002\n\u0002\b\u0004\u0018\u0000 -2\u00020\u0001:\u0001-B%\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u0012\u0006\u0010\b\u001a\u00020\t¢\u0006\u0002\u0010\nJ \u0010\u001c\u001a\u00020\u001d2\u0006\u0010\u001e\u001a\u00020\u001f2\b\u0010 \u001a\u0004\u0018\u00010\u00132\u0006\u0010!\u001a\u00020\tJ\u001a\u0010\"\u001a\u00020\u001d2\b\u0010#\u001a\u0004\u0018\u00010\u001b2\u0006\u0010$\u001a\u00020\tH\u0016J\b\u0010%\u001a\u00020\u001dH\u0002J\u0015\u0010&\u001a\u00020\u001d2\u0006\u0010 \u001a\u00020\u0013H\u0000¢\u0006\u0002\b'J\u001f\u0010(\u001a\u00020\u001d2\u0006\u0010)\u001a\u00020*2\b\u0010+\u001a\u0004\u0018\u00010\u0003H\u0000¢\u0006\u0002\b,R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u000b\u0010\fR\u000e\u0010\b\u001a\u00020\tX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\r\u001a\u0004\u0018\u00010\u000eX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\u0011X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0012\u001a\u0004\u0018\u00010\u0013X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0014\u001a\u0004\u0018\u00010\u0015X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0016\u001a\u0004\u0018\u00010\u0017X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0018\u001a\u00020\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0019\u001a\u0004\u0018\u00010\u0003X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001a\u001a\u00020\u001bX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006."}, d2 = {"Lcom/lumiyaviewer/lumiya/render/avatar/DrawableAvatarPart;", "Lcom/lumiyaviewer/lumiya/res/ResourceConsumer;", "avatarUUID", "Ljava/util/UUID;", "faceIndex", "Lcom/lumiyaviewer/lumiya/slproto/avatar/AvatarTextureFaceIndex;", "referenceMeshData", "Lcom/lumiyaviewer/lumiya/slproto/avatar/SLPolyMesh;", "hasGL20", "", "(Ljava/util/UUID;Lcom/lumiyaviewer/lumiya/slproto/avatar/AvatarTextureFaceIndex;Lcom/lumiyaviewer/lumiya/slproto/avatar/SLPolyMesh;Z)V", "getFaceIndex", "()Lcom/lumiyaviewer/lumiya/slproto/avatar/AvatarTextureFaceIndex;", "meshData", "Lcom/lumiyaviewer/lumiya/slproto/avatar/SLAnimatedMeshData;", "meshDataUpdated", "meshUpdate", "Ljava/lang/Runnable;", "partMorphParams", "", "rawTexture", "Lcom/lumiyaviewer/lumiya/openjpeg/OpenJPEG;", "texture", "Lcom/lumiyaviewer/lumiya/render/drawable/DrawableFaceTexture;", "textureRequestFailed", "textureUUID", "updateLock", "", "GLDraw", "", "renderContext", "Lcom/lumiyaviewer/lumiya/render/RenderContext;", "floats", "forceUpdate", "OnResourceReady", "obj", "z", "RequestMeshUpdate", "setPartMorphParams", "setPartMorphParams$app_debug", "setTexture", "glTextureCache", "Lcom/lumiyaviewer/lumiya/render/glres/textures/GLTextureCache;", "uuid", "setTexture$app_debug", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class DrawableAvatarPart implements ResourceConsumer {
    public static final UUID DEFAULT_AVATAR_TEXTURE;
    private final UUID avatarUUID;
    private final AvatarTextureFaceIndex faceIndex;
    private final boolean hasGL20;
    private volatile SLAnimatedMeshData meshData;
    private volatile boolean meshDataUpdated;
    private final Runnable meshUpdate;
    private volatile float[] partMorphParams;
    private volatile OpenJPEG rawTexture;
    private final SLPolyMesh referenceMeshData;
    private volatile DrawableFaceTexture texture;
    private volatile boolean textureRequestFailed;
    private volatile UUID textureUUID;
    private final Object updateLock;

    public DrawableAvatarPart(UUID avatarUUID, AvatarTextureFaceIndex faceIndex, SLPolyMesh referenceMeshData, boolean hasGL20) {
        Intrinsics.checkNotNullParameter(avatarUUID, "avatarUUID");
        Intrinsics.checkNotNullParameter(faceIndex, "faceIndex");
        Intrinsics.checkNotNullParameter(referenceMeshData, "referenceMeshData");
        this.avatarUUID = avatarUUID;
        this.faceIndex = faceIndex;
        this.referenceMeshData = referenceMeshData;
        this.hasGL20 = hasGL20;
        this.updateLock = new Object();
        this.meshUpdate = new Runnable() { // from class: com.lumiyaviewer.lumiya.render.avatar.DrawableAvatarPart$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                DrawableAvatarPart.meshUpdate$lambda$2(DrawableAvatarPart.this);
            }
        };
    }

    public final AvatarTextureFaceIndex getFaceIndex() {
        return this.faceIndex;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void meshUpdate$lambda$2(DrawableAvatarPart this$0) {
        Object openJPEG;
        float[] fArr;
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Debug.Printf("Avatar: meshUpdate entered for part %s", this$0.faceIndex.toString());
        synchronized (this$0.updateLock) {
            openJPEG = this$0.rawTexture;
            fArr = this$0.partMorphParams;
            Unit unit = Unit.INSTANCE;
        }
        if (fArr == null || openJPEG == null) {
            return;
        }
        Debug.Printf("Avatar: meshUpdate: part %s params %s", this$0.faceIndex.toString(), Arrays.toString(fArr));
        SLAnimatedMeshData animatedMeshData = new SLAnimatedMeshData(this$0.referenceMeshData, this$0.hasGL20);
        this$0.referenceMeshData.applyMorphData(animatedMeshData, fArr, (GLTexture) openJPEG);
        synchronized (this$0.updateLock) {
            this$0.meshData = animatedMeshData;
            this$0.meshDataUpdated = true;
            Unit unit2 = Unit.INSTANCE;
        }
    }

    private final void RequestMeshUpdate() {
        PrimComputeExecutor.INSTANCE.getInstance().execute(this.meshUpdate);
    }

    /* BUILD 39 (release line): hand this part's face texture holder (the
       baked/system-body texture) to TextureRefresher's enumeration. */
    public final void collectFaceTexture(java.util.Collection<DrawableFaceTexture> out) {
        Intrinsics.checkNotNullParameter(out, "out");
        DrawableFaceTexture current = this.texture;
        if (current != null) {
            out.add(current);
        }
    }

    public final void GLDraw(RenderContext renderContext, float[] floats, boolean forceUpdate) {
        SLAnimatedMeshData sLAnimatedMeshData;
        DrawableFaceTexture drawableFaceTexture;
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        boolean needsUpdate = forceUpdate;
        if (renderContext.getHasGL20()) {
            needsUpdate = false;
        }
        synchronized (this.updateLock) {
            sLAnimatedMeshData = this.meshData;
            drawableFaceTexture = this.texture;
            if (sLAnimatedMeshData != null && this.meshDataUpdated && floats != null) {
                this.meshDataUpdated = false;
                needsUpdate = true;
            }
            Unit unit = Unit.INSTANCE;
        }
        if (sLAnimatedMeshData != null) {
            if (needsUpdate) {
                SLPolyMesh sLPolyMesh = this.referenceMeshData;
                Intrinsics.checkNotNull(floats);
                sLPolyMesh.applySkeleton(sLAnimatedMeshData, floats);
                sLAnimatedMeshData.setVerticesDirty();
            }
            sLAnimatedMeshData.GLDraw(renderContext, drawableFaceTexture);
        }
    }

    @Override // com.lumiyaviewer.lumiya.res.ResourceConsumer
    public void OnResourceReady(Object obj, boolean z) {
        String string;
        String string2 = this.faceIndex.toString();
        if (obj == null || (string = obj.toString()) == null) {
            string = "null";
        }
        Debug.Printf("Avatar: (requesting meshUpdate) face %s texture %s", string2, string);
        if (obj instanceof OpenJPEG) {
            synchronized (this.updateLock) {
                this.rawTexture = (OpenJPEG) obj;
                this.textureRequestFailed = false;
                Unit unit = Unit.INSTANCE;
            }
            RequestMeshUpdate();
            return;
        }
        if (obj == null && !z) {
            synchronized (this.updateLock) {
                this.textureRequestFailed = true;
                Unit unit2 = Unit.INSTANCE;
            }
        }
    }

    public final void setPartMorphParams$app_debug(float[] floats) {
        boolean changed;
        Intrinsics.checkNotNullParameter(floats, "floats");
        synchronized (this.updateLock) {
            changed = !Arrays.equals(this.partMorphParams, floats);
            if (changed) {
                this.partMorphParams = floats;
            }
            Unit unit = Unit.INSTANCE;
        }
        if (changed) {
            Debug.Printf("Avatar: (requesting meshUpdate) new morphParams for part %s", this.faceIndex.toString());
            RequestMeshUpdate();
        }
    }

    public final void setTexture$app_debug(GLTextureCache glTextureCache, UUID uuid) {
        String string;
        Intrinsics.checkNotNullParameter(glTextureCache, "glTextureCache");
        synchronized (this.updateLock) {
            String string2 = this.faceIndex.toString();
            if (uuid == null || (string = uuid.toString()) == null) {
                string = "null";
            }
            Debug.Printf("Avatar: face %s texture %s", string2, string);
            UUID effectiveUuid = uuid;
            if (effectiveUuid != null && (Intrinsics.areEqual(effectiveUuid, UUIDPool.ZeroUUID) || Intrinsics.areEqual(effectiveUuid, DEFAULT_AVATAR_TEXTURE))) {
                effectiveUuid = null;
            }
            UUID currentTextureUUID = this.textureUUID;
            if (currentTextureUUID != null) {
                if (effectiveUuid != null && Intrinsics.areEqual(currentTextureUUID, effectiveUuid) && !this.textureRequestFailed) {
                    return;
                }
            } else if (effectiveUuid == null) {
                return;
            }
            this.textureRequestFailed = false;
            this.textureUUID = effectiveUuid;
            if (effectiveUuid != null) {
                DrawableTextureParams create = DrawableTextureParams.INSTANCE.create(effectiveUuid, this.faceIndex, this.avatarUUID);
                TextureCache.INSTANCE.getInstance().RequestResource(create, this);
                this.texture = new DrawableFaceTexture(create);
            } else {
                this.texture = null;
                this.meshData = null;
                this.rawTexture = null;
            }
            Unit unit = Unit.INSTANCE;
        }
    }

    static {
        UUID uuidFromString = UUID.fromString("c228d1cf-4b5d-4ba8-84f4-899a0796aa97");
        Intrinsics.checkNotNullExpressionValue(uuidFromString, "fromString(...)");
        DEFAULT_AVATAR_TEXTURE = uuidFromString;
    }
}
