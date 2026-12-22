package com.lumiyaviewer.lumiya.render.terrain;

import android.opengl.Matrix;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.GlobalOptions;
import com.lumiyaviewer.lumiya.render.RenderContext;
import com.lumiyaviewer.lumiya.render.glres.textures.GLLoadedTexture;
import com.lumiyaviewer.lumiya.render.glres.textures.GLTerrainTextureCache;
import com.lumiyaviewer.lumiya.res.ResourceConsumer;
import com.lumiyaviewer.lumiya.res.terrain.TerrainGeometryCache;
import com.lumiyaviewer.lumiya.slproto.terrain.TerrainPatchInfo;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: DrawableTerrainPatch.kt */
/* JADX INFO: loaded from: classes17.dex */
@Metadata(d1 = {"\u0000R\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0014\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0002\u0018\u0000 \u001b2\u00020\u0001:\u0001\u001bB/\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\b\u0010\u0004\u001a\u0004\u0018\u00010\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u0012\u0006\u0010\b\u001a\u00020\t\u0012\u0006\u0010\n\u001a\u00020\t¢\u0006\u0002\u0010\u000bJ\u000e\u0010\u0012\u001a\u00020\u00132\u0006\u0010\u0014\u001a\u00020\u0015J\u001a\u0010\u0016\u001a\u00020\u00132\b\u0010\u0017\u001a\u0004\u0018\u00010\u00182\u0006\u0010\u0019\u001a\u00020\u001aH\u0016R\u0010\u0010\f\u001a\u0004\u0018\u00010\rX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u000fX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0010\u001a\u0004\u0018\u00010\u0011X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u001c"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/terrain/DrawableTerrainPatch;", "Lcom/lumiyaviewer/lumiya/res/ResourceConsumer;", "terrainGeometryCache", "Lcom/lumiyaviewer/lumiya/res/terrain/TerrainGeometryCache;", "glTerrainTextureCache", "Lcom/lumiyaviewer/lumiya/render/glres/textures/GLTerrainTextureCache;", "terrainPatchInfo", "Lcom/lumiyaviewer/lumiya/slproto/terrain/TerrainPatchInfo;", "patchX", "", "patchY", "(Lcom/lumiyaviewer/lumiya/res/terrain/TerrainGeometryCache;Lcom/lumiyaviewer/lumiya/render/glres/textures/GLTerrainTextureCache;Lcom/lumiyaviewer/lumiya/slproto/terrain/TerrainPatchInfo;II)V", "geometry", "Lcom/lumiyaviewer/lumiya/render/terrain/TerrainPatchGeometry;", "objWorldMatrix", "", "texture", "Lcom/lumiyaviewer/lumiya/render/glres/textures/GLLoadedTexture;", "GLDraw", "", "renderContext", "Lcom/lumiyaviewer/lumiya/render/RenderContext;", "OnResourceReady", "resource", "", "success", "", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class DrawableTerrainPatch implements ResourceConsumer {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final int PATCH_SIZE = 16;
    private volatile TerrainPatchGeometry geometry;
    private final float[] objWorldMatrix;
    private volatile GLLoadedTexture texture;
    /* BUILD 9.93: live terrain_textures gate. The cache and
     * patch info are retained so re-enabling (manual toggle
     * or Adaptive release) requests the baked texture
     * lazily on the next draw instead of requiring a new
     * RenderContext/DrawableStore. */
    private final GLTerrainTextureCache glTerrainTextureCache;
    private final TerrainPatchInfo terrainPatchInfo;
    private volatile boolean textureRequested;

    @JvmStatic
    public static final void GLPrepare(RenderContext renderContext) {
        INSTANCE.GLPrepare(renderContext);
    }

    public DrawableTerrainPatch(TerrainGeometryCache terrainGeometryCache, GLTerrainTextureCache glTerrainTextureCache, TerrainPatchInfo terrainPatchInfo, int patchX, int patchY) {
        Intrinsics.checkNotNullParameter(terrainGeometryCache, "terrainGeometryCache");
        Intrinsics.checkNotNullParameter(terrainPatchInfo, "terrainPatchInfo");
        this.objWorldMatrix = new float[16];
        Matrix.setIdentityM(this.objWorldMatrix, 0);
        Matrix.translateM(this.objWorldMatrix, 0, patchX * 16.0f, patchY * 16.0f, 0.0f);
        this.glTerrainTextureCache = glTerrainTextureCache;
        this.terrainPatchInfo = terrainPatchInfo;
        terrainGeometryCache.RequestResource(terrainPatchInfo.getHeightMap(), this);
        ensureTextureRequested();
    }

    /* BUILD 9.96: shadow-caster cull -- patch centre
     * (origin + 8,8) within radius + patch half-diagonal
     * in the ground plane. */
    public boolean shadowCasterNear(float cx, float cy,
            float radius) {
        float dx = (this.objWorldMatrix[12] + 8.0f) - cx;
        float dy = (this.objWorldMatrix[13] + 8.0f) - cy;
        float reach = radius + 12.0f;
        return dx * dx + dy * dy <= reach * reach;
    }

    private void ensureTextureRequested() {
        if (!this.textureRequested
                && this.glTerrainTextureCache != null
                && GlobalOptions.INSTANCE.getInstance().terrainTextures) {
            this.textureRequested = true;
            this.glTerrainTextureCache.RequestResource(
                    this.terrainPatchInfo, this);
        }
    }

    public final void GLDraw(RenderContext renderContext) {
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        TerrainPatchGeometry terrainPatchGeometry = this.geometry;
        if (terrainPatchGeometry != null) {
            boolean textured =
                    GlobalOptions.INSTANCE.getInstance().terrainTextures;
            if (textured) {
                ensureTextureRequested();
            }
            terrainPatchGeometry.GLDraw(renderContext,
                    this.objWorldMatrix,
                    textured ? this.texture : null);
        }
    }

    @Override // com.lumiyaviewer.lumiya.res.ResourceConsumer
    public void OnResourceReady(Object resource, boolean success) {
        String string;
        if (resource == null || (string = resource.toString()) == null) {
            string = "null";
        }
        Debug.Printf("DrawableTerrainPatch: got resource = %s", string);
        if (!(resource instanceof TerrainPatchGeometry)) {
            if (resource instanceof GLLoadedTexture) {
                this.texture = (GLLoadedTexture) resource;
                return;
            }
            /* BUILD 9.99: a failed texture load must clear
             * the requested flag or this patch never retries
             * (a poisoned terrain layer stayed blank for the
             * patch lifetime). The next draw re-requests;
             * fetch cooldown bounds the retry rate. */
            if (resource == null) {
                this.textureRequested = false;
            }
            return;
        }
        this.geometry = (TerrainPatchGeometry) resource;
    }

    /* JADX INFO: compiled from: DrawableTerrainPatch.kt */
    @Metadata(d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0010\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\bH\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000¨\u0006\t"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/terrain/DrawableTerrainPatch$Companion;", "", "()V", "PATCH_SIZE", "", "GLPrepare", "", "renderContext", "Lcom/lumiyaviewer/lumiya/render/RenderContext;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final void GLPrepare(RenderContext renderContext) {
            Intrinsics.checkNotNullParameter(renderContext, "renderContext");
            TerrainPatchGeometry.INSTANCE.GLPrepare(renderContext);
        }
    }
}
