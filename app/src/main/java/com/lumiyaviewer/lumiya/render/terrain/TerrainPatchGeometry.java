package com.lumiyaviewer.lumiya.render.terrain;

import android.opengl.GLES10;
import android.opengl.GLES11;
import android.opengl.GLES20;
import com.lumiyaviewer.lumiya.render.RenderContext;
import com.lumiyaviewer.lumiya.render.backend.LegacyGlesBackend;
import com.lumiyaviewer.lumiya.render.glres.buffers.GLLoadableBuffer;
import com.lumiyaviewer.lumiya.render.glres.textures.GLLoadedTexture;
import com.lumiyaviewer.lumiya.render.shaders.PrimProgram;
import com.lumiyaviewer.lumiya.render.shaders.WaterProgram;
import com.lumiyaviewer.lumiya.slproto.terrain.TerrainPatchHeightMap;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import com.lumiyaviewer.lumiya.utils.IdentityMatrix;
import com.lumiyaviewer.rawbuffers.DirectByteBuffer;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: TerrainPatchGeometry.kt */
/* JADX INFO: loaded from: classes17.dex */
@Metadata(d1 = {"\u0000:\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0005\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0014\n\u0000\n\u0002\u0018\u0002\n\u0002\b\b\u0018\u0000 \u001b2\u00020\u0001:\u0001\u001bB\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J \u0010\r\u001a\u00020\u000e2\u0006\u0010\u000f\u001a\u00020\u00102\u0006\u0010\u0011\u001a\u00020\u00122\b\u0010\u0013\u001a\u0004\u0018\u00010\u0014J\u001a\u0010\u0015\u001a\u00020\u000e2\u0006\u0010\u0016\u001a\u00020\u00102\b\u0010\u0013\u001a\u0004\u0018\u00010\u0014H\u0002J\"\u0010\u0017\u001a\u00020\u000e2\u0006\u0010\u0016\u001a\u00020\u00102\u0006\u0010\u0018\u001a\u00020\u00122\b\u0010\u0013\u001a\u0004\u0018\u00010\u0014H\u0002J\u0010\u0010\u0019\u001a\u00020\u000e2\u0006\u0010\u0016\u001a\u00020\u0010H\u0002J\u0018\u0010\u001a\u001a\u00020\u000e2\u0006\u0010\u0016\u001a\u00020\u00102\u0006\u0010\u0018\u001a\u00020\u0012H\u0002R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\u0006X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u001c"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/terrain/TerrainPatchGeometry;", "", "heightMap", "Lcom/lumiyaviewer/lumiya/slproto/terrain/TerrainPatchHeightMap;", "(Lcom/lumiyaviewer/lumiya/slproto/terrain/TerrainPatchHeightMap;)V", "indexBuffer", "Lcom/lumiyaviewer/lumiya/render/glres/buffers/GLLoadableBuffer;", "indexCount", "", "vertexBuffer", "waterIndexBuffer", "waterIndexCount", "waterVertexBuffer", "GLDraw", "", "renderContext", "Lcom/lumiyaviewer/lumiya/render/RenderContext;", "objectWorldMatrix", "", "texture", "Lcom/lumiyaviewer/lumiya/render/glres/textures/GLLoadedTexture;", "drawTerrain10", "context", "drawTerrain20", "matrix", "drawWater10", "drawWater20", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class TerrainPatchGeometry {
    private static final int DRAW_PATCH_SIZE = 16;
    public static final int DrawPatchSize = 16;
    private static final int FLOATS_PER_VERTEX = 8;
    private static final int INDEX_SIZE_BYTES = 3072;
    private static final int INDICES_PER_QUAD = 6;
    private static final int SAMPLES_PER_EDGE = 17;
    private static final int VERTEX_SIZE_BYTES = 9248;
    private static final int WATER_VERTEX_SIZE_BYTES = 3468;
    private final GLLoadableBuffer indexBuffer;
    private int indexCount;
    private final GLLoadableBuffer vertexBuffer;
    private final GLLoadableBuffer waterIndexBuffer;
    private int waterIndexCount;
    private final GLLoadableBuffer waterVertexBuffer;

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final float[] waterFrequency = {17.951958f, 12.566371f, 8.975979f, 15.707963f};
    private static final float[] waterPhase = {1.73f, 0.64f, 1.27f, 0.9f};
    private static final float[] waterAmplitude = {0.5f, 0.5f, 0.3f, 0.4f};
    private static final float[] waterDirection = {1.0f, 0.3f, 0.4f, 0.75f, -0.5f, 0.7f, 0.63f, -0.3f};

    @JvmStatic
    public static final void GLPrepare(RenderContext renderContext) {
        INSTANCE.GLPrepare(renderContext);
    }

    /* BUILD 9.73: retained bytes for TerrainGeometryCache. */
    public final int retainedBytes() {
        return VERTEX_SIZE_BYTES + WATER_VERTEX_SIZE_BYTES
                + INDEX_SIZE_BYTES * 2 + 256;
    }

    public TerrainPatchGeometry(TerrainPatchHeightMap heightMap) {
        Intrinsics.checkNotNullParameter(heightMap, "heightMap");
        DirectByteBuffer vertices = new DirectByteBuffer(VERTEX_SIZE_BYTES);
        vertices.position(0);
        DirectByteBuffer waterVertices = new DirectByteBuffer(WATER_VERTEX_SIZE_BYTES);
        waterVertices.position(0);
        DirectByteBuffer $this$_init__u24lambda_u242 = new DirectByteBuffer(INDEX_SIZE_BYTES);
        $this$_init__u24lambda_u242.position(0);
        DirectByteBuffer $this$_init__u24lambda_u243 = new DirectByteBuffer(INDEX_SIZE_BYTES);
        $this$_init__u24lambda_u243.position(0);
        LLVector3 normal = new LLVector3();
        float waterHeight = heightMap.getWaterHeight();
        float[] heights = heightMap.getHeightMap();
        float[] normals = heightMap.getNormalMap();
        int row = 0;
        int rowOffset = 0;
        while (true) {
            if (row >= 17) {
                break;
            }
            int column = 0;
            for (int rowOffset2 = 17; column < rowOffset2; rowOffset2 = 17) {
                int sample = rowOffset + column;
                vertices.putFloat(column);
                vertices.putFloat(row);
                vertices.putFloat(heights[sample]);
                normal.set(-normals[sample * 2], normals[(sample * 2) + 1], 2.0f);
                normal.normVec();
                vertices.putFloat(normal.getX());
                vertices.putFloat(normal.getY());
                vertices.putFloat(normal.getZ());
                vertices.putFloat(column / 16.0f);
                vertices.putFloat(row / 16.0f);
                waterVertices.putFloat(column);
                waterVertices.putFloat(row);
                waterVertices.putFloat(waterHeight);
                column++;
            }
            rowOffset += 17;
            row++;
        }
        int patchRowOffset = 0;
        int row2 = 0;
        while (true) {
            int i = 16;
            if (row2 >= 16) {
                this.vertexBuffer = new GLLoadableBuffer(vertices);
                this.indexBuffer = new GLLoadableBuffer($this$_init__u24lambda_u242);
                this.waterVertexBuffer = new GLLoadableBuffer(waterVertices);
                this.waterIndexBuffer = new GLLoadableBuffer($this$_init__u24lambda_u243);
                return;
            }
            int column2 = 0;
            while (column2 < i) {
                int topLeft = patchRowOffset + column2;
                int topRight = topLeft + 1;
                int bottomLeft = topLeft + 17;
                int bottomRight = bottomLeft + 1;
                int column3 = column2;
                int i2 = i;
                int row3 = row2;
                INSTANCE.putQuad($this$_init__u24lambda_u242, topLeft, topRight, bottomLeft, bottomRight);
                this.indexCount += 6;
                float minimumHeight = Math.min(Math.min(vertices.getFloat((topLeft * 8) + 2), vertices.getFloat((topRight * 8) + 2)), Math.min(vertices.getFloat((bottomLeft * 8) + 2), vertices.getFloat((bottomRight * 8) + 2)));
                if (minimumHeight <= waterHeight) {
                    INSTANCE.putQuad($this$_init__u24lambda_u243, topLeft, topRight, bottomLeft, bottomRight);
                    this.waterIndexCount += 6;
                }
                column2 = column3 + 1;
                i = i2;
                row2 = row3;
            }
            patchRowOffset += 17;
            row2++;
        }
    }

    public final void GLDraw(RenderContext renderContext, float[] objectWorldMatrix, GLLoadedTexture texture) {
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        Intrinsics.checkNotNullParameter(objectWorldMatrix, "objectWorldMatrix");
        if (this.indexCount == 0) {
            return;
        }
        if (!renderContext.getHasGL20()) {
            renderContext.glObjWorldPushAndMultMatrixf(objectWorldMatrix, 0);
        }
        if (renderContext.getHasGL20()) {
            drawTerrain20(renderContext, objectWorldMatrix, texture);
        } else {
            drawTerrain10(renderContext, texture);
        }
        /* BUILD 9.95: water never casts. */
        if (this.waterIndexCount != 0 && !renderContext.shadowCasterPass) {
            if (renderContext.getHasGL20()) {
                drawWater20(renderContext, objectWorldMatrix);
            } else {
                drawWater10(renderContext);
            }
        }
        if (!renderContext.getHasGL20()) {
            renderContext.glObjWorldPopMatrix();
        }
    }

    private final void drawTerrain20(RenderContext context, float[] matrix, GLLoadedTexture texture) {
        /* BUILD 9.112: terrain writes uMatMode/uAlphaCutoff/
         * vColor/uTexMatrix + dynamic lighting into the
         * shared prim program -- invalidate the staged
         * material cache so no later face skips a restage. */
        context.stagedMaterialCache.invalidate();
        /* BUILD 9.131: terrain binds the prim
         * program itself and writes its uniforms --
         * external writer for the shader cache. */
        context.invalidateShaderState9131();
        PrimProgram primProgram = context.getPrimProgram();
        Intrinsics.checkNotNull(primProgram);
        GLES20.glUseProgram(primProgram.getHandle());
        /* BUILD 7.1 (materials): terrain shares the prim
         * program with DrawablePrim but has no material stage;
         * clear any per-face material mode a prim left staged.
         * BUILD 7.3: location-guarded -- with the restored
         * pre-7.1 shaders the uniform does not exist (-1) and
         * there is no staged mode to clear. */
        if (primProgram.uMatMode != -1) {
            /* BUILD 9.95: terrain caster mode 5, else the
             * historical classic 0. Caster cutoff -1 so a
             * prim face's staged cutoff cannot discard
             * terrain depth. */
            /* BUILD 9.167: terrain is a cutoff -1
             * caster -- mode 6 (no diffuse sample)
             * with Shadow culling on, exact 9.166
             * mode 5 with it off (Perf9167). */
            GLES20.glUniform1i(primProgram.uMatMode,
                    com.lumiyaviewer.lumiya.render.Perf9167
                            .casterMode9167(
                                    context.shadowCasterPass,
                                    com.lumiyaviewer.lumiya
                                            .render.Perf9166
                                            .enabled9166()));
            if (context.shadowCasterPass
                    && primProgram.uAlphaCutoff != -1) {
                GLES20.glUniform1f(primProgram.uAlphaCutoff, -1.0f);
            }
        }
        primProgram.stageDynamicLighting(context, true);
        GLLoadableBuffer gLLoadableBuffer = this.vertexBuffer;
        PrimProgram primProgram2 = context.getPrimProgram();
        Intrinsics.checkNotNull(primProgram2);
        gLLoadableBuffer.Bind20(context, primProgram2.vPosition, 3, 5126, 32, 0);
        GLLoadableBuffer gLLoadableBuffer2 = this.vertexBuffer;
        PrimProgram primProgram3 = context.getPrimProgram();
        Intrinsics.checkNotNull(primProgram3);
        gLLoadableBuffer2.Bind20(context, primProgram3.vNormal, 3, 5126, 32, 12);
        PrimProgram primProgram4 = context.getPrimProgram();
        Intrinsics.checkNotNull(primProgram4);
        GLES20.glUniformMatrix4fv(primProgram4.uObjWorldMatrix, 1, false, matrix, 0);
        if (texture != null) {
            texture.GLDraw();
            GLLoadableBuffer gLLoadableBuffer3 = this.vertexBuffer;
            PrimProgram primProgram5 = context.getPrimProgram();
            Intrinsics.checkNotNull(primProgram5);
            gLLoadableBuffer3.Bind20(context, primProgram5.vTexCoord, 2, 5126, 32, 24);
            PrimProgram primProgram6 = context.getPrimProgram();
            Intrinsics.checkNotNull(primProgram6);
            GLES20.glUniform4f(primProgram6.vColor, 1.0f, 1.0f, 1.0f, 1.0f);
            PrimProgram primProgram7 = context.getPrimProgram();
            Intrinsics.checkNotNull(primProgram7);
            primProgram7.setTextureEnabled(true);
        } else {
            GLES20.glBindTexture(LegacyGlesBackend.GL_TEXTURE_2D, 0);
            PrimProgram primProgram8 = context.getPrimProgram();
            Intrinsics.checkNotNull(primProgram8);
            GLES20.glDisableVertexAttribArray(primProgram8.vTexCoord);
            PrimProgram primProgram9 = context.getPrimProgram();
            Intrinsics.checkNotNull(primProgram9);
            GLES20.glUniform4f(primProgram9.vColor, 0.1f, 0.5f, 0.1f, 1.0f);
            PrimProgram primProgram10 = context.getPrimProgram();
            Intrinsics.checkNotNull(primProgram10);
            primProgram10.setTextureEnabled(false);
        }
        PrimProgram primProgram11 = context.getPrimProgram();
        Intrinsics.checkNotNull(primProgram11);
        GLES20.glUniform1i(primProgram11.sTexture, 0);
        this.indexBuffer.BindElements20(context);
        this.indexBuffer.DrawElements20(4, this.indexCount, 5123, 0);
    }

    private final void drawTerrain10(RenderContext context, GLLoadedTexture texture) {
        GLES10.glDisableClientState(32885);
        if (texture != null) {
            GLES10.glEnable(LegacyGlesBackend.GL_TEXTURE_2D);
            texture.GLDraw();
            GLES10.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
            this.vertexBuffer.Bind(context, LegacyGlesBackend.GL_TEXTURE_COORD_ARRAY, 2, 5126, 32, 24);
        } else {
            GLES10.glDisableClientState(LegacyGlesBackend.GL_TEXTURE_COORD_ARRAY);
            GLES10.glDisable(LegacyGlesBackend.GL_TEXTURE_2D);
            GLES10.glColor4f(0.1f, 0.5f, 0.1f, 1.0f);
        }
        this.vertexBuffer.Bind(context, 32884, 3, 5126, 32, 0);
        this.indexBuffer.BindElements(context);
        this.indexBuffer.DrawElements(context, 4, this.indexCount, 5123, 0);
    }

    private final void drawWater20(RenderContext context, float[] matrix) {
        GLES20.glDisable(2884);
        WaterProgram waterProgram = context.getWaterProgram();
        Intrinsics.checkNotNull(waterProgram);
        GLES20.glUseProgram(waterProgram.getHandle());
        WaterProgram waterProgram2 = context.getWaterProgram();
        Intrinsics.checkNotNull(waterProgram2);
        GLES20.glUniformMatrix4fv(waterProgram2.uObjWorldMatrix, 1, false, matrix, 0);
        GLLoadableBuffer gLLoadableBuffer = this.waterVertexBuffer;
        WaterProgram waterProgram3 = context.getWaterProgram();
        Intrinsics.checkNotNull(waterProgram3);
        gLLoadableBuffer.Bind20(context, waterProgram3.vPosition, 3, 5126, 0, 0);
        this.waterIndexBuffer.BindElements20(context);
        this.waterIndexBuffer.DrawElements20(4, this.waterIndexCount, 5123, 0);
        GLES20.glEnable(2884);
    }

    private final void drawWater10(RenderContext context) {
        GLES10.glDisable(2884);
        GLES10.glDisableClientState(LegacyGlesBackend.GL_TEXTURE_COORD_ARRAY);
        GLES10.glDisable(LegacyGlesBackend.GL_TEXTURE_2D);
        GLES10.glColor4f(0.4f, 0.4f, 0.6f, 1.0f);
        this.waterVertexBuffer.Bind(context, 32884, 3, 5126, 0, 0);
        this.waterIndexBuffer.BindElements(context);
        this.waterIndexBuffer.DrawElements(context, 4, this.waterIndexCount, 5123, 0);
        GLES10.glEnable(2884);
    }

    /* JADX INFO: compiled from: TerrainPatchGeometry.kt */
    @Metadata(d1 = {"\u00002\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\b\n\u0002\u0010\u0014\n\u0002\b\u0004\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0010\u0010\u0011\u001a\u00020\u00122\u0006\u0010\u0013\u001a\u00020\u0014H\u0007J0\u0010\u0015\u001a\u00020\u00122\u0006\u0010\u0016\u001a\u00020\u00172\u0006\u0010\u0018\u001a\u00020\u00042\u0006\u0010\u0019\u001a\u00020\u00042\u0006\u0010\u001a\u001a\u00020\u00042\u0006\u0010\u001b\u001a\u00020\u0004H\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\rX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\rX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\rX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\rX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u001c"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/terrain/TerrainPatchGeometry$Companion;", "", "()V", "DRAW_PATCH_SIZE", "", "DrawPatchSize", "FLOATS_PER_VERTEX", "INDEX_SIZE_BYTES", "INDICES_PER_QUAD", "SAMPLES_PER_EDGE", "VERTEX_SIZE_BYTES", "WATER_VERTEX_SIZE_BYTES", "waterAmplitude", "", "waterDirection", "waterFrequency", "waterPhase", "GLPrepare", "", "context", "Lcom/lumiyaviewer/lumiya/render/RenderContext;", "putQuad", "buffer", "Lcom/lumiyaviewer/rawbuffers/DirectByteBuffer;", "topLeft", "topRight", "bottomLeft", "bottomRight", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        /* JADX INFO: Access modifiers changed from: private */
        public final void putQuad(DirectByteBuffer buffer, int topLeft, int topRight, int bottomLeft, int bottomRight) {
            buffer.putShort((short) topLeft);
            buffer.putShort((short) topRight);
            buffer.putShort((short) bottomLeft);
            buffer.putShort((short) topRight);
            buffer.putShort((short) bottomRight);
            buffer.putShort((short) bottomLeft);
        }

        @JvmStatic
        public final void GLPrepare(RenderContext context) {
            Intrinsics.checkNotNullParameter(context, "context");
            if (!context.getHasGL20()) {
                GLES11.glMatrixMode(LegacyGlesBackend.GL_TEXTURE);
                GLES11.glLoadMatrixf(IdentityMatrix.INSTANCE.getMatrix(), 0);
                GLES11.glMatrixMode(LegacyGlesBackend.GL_MODELVIEW);
                return;
            }
            /* BUILD 9.131: GLPrepare binds prim then
             * water and writes MVP/scale directly. */
            context.invalidateShaderState9131();
            PrimProgram primProgram = context.getPrimProgram();
            Intrinsics.checkNotNull(primProgram);
            GLES20.glUseProgram(primProgram.getHandle());
            PrimProgram primProgram2 = context.getPrimProgram();
            Intrinsics.checkNotNull(primProgram2);
            context.glModelApplyMatrix(primProgram2.uMVPMatrix);
            PrimProgram primProgram3 = context.getPrimProgram();
            Intrinsics.checkNotNull(primProgram3);
            primProgram3.SetupLighting(context, context.getWindlightPreset());
            PrimProgram primProgram4 = context.getPrimProgram();
            Intrinsics.checkNotNull(primProgram4);
            GLES20.glUniform4f(primProgram4.uObjCoordScale, 1.0f, 1.0f, 1.0f, 1.0f);
            PrimProgram primProgram5 = context.getPrimProgram();
            Intrinsics.checkNotNull(primProgram5);
            GLES20.glUniformMatrix4fv(primProgram5.uTexMatrix, 1, false, IdentityMatrix.INSTANCE.getMatrix(), 0);
            WaterProgram waterProgram = context.getWaterProgram();
            Intrinsics.checkNotNull(waterProgram);
            GLES20.glUseProgram(waterProgram.getHandle());
            WaterProgram waterProgram2 = context.getWaterProgram();
            Intrinsics.checkNotNull(waterProgram2);
            /* BUILD 9.65 (EEP water): region water fog
             * colour when set, legacy blue otherwise. */
            float[] waterFog = context.getWindlightPreset()
                    .waterFogColor;
            if (waterFog[3] > 0.0f) {
                GLES20.glUniform4f(waterProgram2.vColor,
                        waterFog[0], waterFog[1],
                        waterFog[2], 1.0f);
            } else {
                GLES20.glUniform4f(waterProgram2.vColor,
                        0.4f, 0.4f, 0.6f, 1.0f);
            }
            WaterProgram waterProgram3 = context.getWaterProgram();
            Intrinsics.checkNotNull(waterProgram3);
            context.glModelApplyMatrix(waterProgram3.uMVPMatrix);
            WaterProgram waterProgram4 = context.getWaterProgram();
            Intrinsics.checkNotNull(waterProgram4);
            GLES20.glUniform1f(waterProgram4.uTime, context.getWaterTime());
            WaterProgram waterProgram5 = context.getWaterProgram();
            Intrinsics.checkNotNull(waterProgram5);
            GLES20.glUniform1fv(waterProgram5.uFrequency, 4, TerrainPatchGeometry.waterFrequency, 0);
            WaterProgram waterProgram6 = context.getWaterProgram();
            Intrinsics.checkNotNull(waterProgram6);
            GLES20.glUniform1fv(waterProgram6.uPhase, 4, TerrainPatchGeometry.waterPhase, 0);
            WaterProgram waterProgram7 = context.getWaterProgram();
            Intrinsics.checkNotNull(waterProgram7);
            GLES20.glUniform1fv(waterProgram7.uAmplitude, 4, TerrainPatchGeometry.waterAmplitude, 0);
            WaterProgram waterProgram8 = context.getWaterProgram();
            Intrinsics.checkNotNull(waterProgram8);
            GLES20.glUniform2fv(waterProgram8.uDirection, 4, TerrainPatchGeometry.waterDirection, 0);
        }
    }
}
