package com.lumiyaviewer.lumiya.render;

import android.content.res.AssetManager;
import android.opengl.GLES20;
import androidx.core.view.InputDeviceCompat;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.LumiyaApp;
import com.lumiyaviewer.lumiya.openjpeg.OpenJPEG;
import com.lumiyaviewer.lumiya.render.glres.buffers.GLBuffer;
import com.lumiyaviewer.lumiya.render.glres.textures.GLResourceTexture;
import com.lumiyaviewer.lumiya.render.shaders.SkyProgram;
import com.lumiyaviewer.lumiya.render.shaders.StarsProgram;
import com.lumiyaviewer.lumiya.slproto.types.LLQuaternion;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import java.io.IOException;
import java.io.InputStream;
import java.nio.FloatBuffer;
import java.nio.ShortBuffer;
import java.util.Arrays;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: WindlightSky.kt */
/* JADX INFO: loaded from: classes8.dex */
@Metadata(d1 = {"\u0000D\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0011\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0005\b\u0007\u0018\u0000 \u00182\u00020\u0001:\u0001\u0018B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u001e\u0010\u0011\u001a\u00020\u00122\u0006\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0013\u001a\u00020\u00142\u0006\u0010\u0015\u001a\u00020\u0014J\u0012\u0010\u0016\u001a\u0004\u0018\u00010\n2\u0006\u0010\u0002\u001a\u00020\u0003H\u0002J\u000e\u0010\u0017\u001a\u00020\u00122\u0006\u0010\u0002\u001a\u00020\u0003R\u0018\u0010\u0005\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\u00070\u0006X\u0082\u0004¢\u0006\u0004\n\u0002\u0010\bR\u0010\u0010\t\u001a\u0004\u0018\u00010\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u000b\u001a\u0004\u0018\u00010\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u000eX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\u0010X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0019"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/WindlightSky;", "", "renderContext", "Lcom/lumiyaviewer/lumiya/render/RenderContext;", "(Lcom/lumiyaviewer/lumiya/render/RenderContext;)V", "buffers", "", "Lcom/lumiyaviewer/lumiya/render/glres/buffers/GLBuffer;", "[Lcom/lumiyaviewer/lumiya/render/glres/buffers/GLBuffer;", "cloudsTexture", "Lcom/lumiyaviewer/lumiya/render/glres/textures/GLResourceTexture;", "skyMatrix", "Lcom/lumiyaviewer/lumiya/render/MatrixStack;", "starsCoords", "Ljava/nio/FloatBuffer;", "starsIndices", "Ljava/nio/ShortBuffer;", "GLDraw", "", "windDirection", "", "tilt", "loadClouds", "updateMatrix", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class WindlightSky {
    private static final int NUM_STARS = 500;
    private static final int SKY_INDEX_BUFFER = 1;
    private static final int SKY_VERTEX_BUFFER = 0;
    private static final int STARS_INDEX_BUFFER = 3;
    private static final int STARS_VERTEX_BUFFER = 2;
    private static final float StarsRadius = 0.8f;
    private static final short[] icosahedronIndices;
    private static final float[] icosahedronVertices;
    private final GLBuffer[] buffers;
    private final GLResourceTexture cloudsTexture;
    private MatrixStack skyMatrix;
    private final FloatBuffer starsCoords;
    private final ShortBuffer starsIndices;
    /* BUILD 9.69: custom sky texture holders
     * (cloud, sun, moon, bloom), Asset class so a
     * parcel MediaID collision can never substitute
     * video into the sky. Bound on units 1-4; the
     * cubemap stays unit 0 and the active unit is
     * restored to 0 (HUD fence). */
    private final com.lumiyaviewer.lumiya.render.drawable
            .DrawableFaceTexture[] skyTextures =
            new com.lumiyaviewer.lumiya.render.drawable
                    .DrawableFaceTexture[4];
    private final java.util.UUID[] skyTextureIds =
            new java.util.UUID[4];
    private float cloudScrollX;
    private float cloudScrollY;
    private long cloudScrollMs;

    private boolean bindSkyTexture(RenderContext rc,
            int slot, java.util.UUID id, int unit) {
        if (id == null) {
            this.skyTextures[slot] = null;
            this.skyTextureIds[slot] = null;
            return false;
        }
        if (!id.equals(this.skyTextureIds[slot])
                || this.skyTextures[slot] == null) {
            this.skyTextureIds[slot] = id;
            this.skyTextures[slot] = new com.lumiyaviewer
                    .lumiya.render.drawable
                    .DrawableFaceTexture(com.lumiyaviewer
                            .lumiya.render.tex
                            .DrawableTextureParams.INSTANCE
                            .create(id, com.lumiyaviewer
                                    .lumiya.render.tex
                                    .TextureClass.Asset));
        }
        GLES20.glActiveTexture(33984 + unit);
        boolean loaded = this.skyTextures[slot].GLDraw(rc);
        GLES20.glActiveTexture(33984);
        return loaded;
    }

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final float Q = (float) ((Math.sqrt(5.0d) + 1.0d) / 2.0d);
    private static final float icoRadius = (float) Math.sqrt((Q * Q) + 1.0f);
    private static final float ico1 = 1.0f / icoRadius;
    private static final float icoQ = Q / icoRadius;

    public static final float getIco1() {
        return INSTANCE.getIco1();
    }

    public static final float getIcoQ() {
        return INSTANCE.getIcoQ();
    }

    public static final float getIcoRadius() {
        return INSTANCE.getIcoRadius();
    }

    public static final short[] getIcosahedronIndices() {
        return INSTANCE.getIcosahedronIndices();
    }

    public static final float[] getIcosahedronVertices() {
        return INSTANCE.getIcosahedronVertices();
    }

    public static final float getQ() {
        return INSTANCE.getQ();
    }

    public WindlightSky(RenderContext renderContext) {
        GLResourceTexture gLResourceTextureLoadClouds;
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        this.buffers = new GLBuffer[4];
        FloatBuffer floatBufferAllocate = FloatBuffer.allocate(1500);
        Intrinsics.checkNotNullExpressionValue(floatBufferAllocate, "allocate(...)");
        this.starsCoords = floatBufferAllocate;
        ShortBuffer shortBufferAllocate = ShortBuffer.allocate(500);
        Intrinsics.checkNotNullExpressionValue(shortBufferAllocate, "allocate(...)");
        this.starsIndices = shortBufferAllocate;
        LLVector3 vector3 = new LLVector3();
        for (int i = 0; i < 500; i++) {
            vector3.set(StarsRadius, 0.0f, 0.0f);
            LLQuaternion quaternion = new LLQuaternion((((float) Math.random()) * 2.0f) - 1.0f, (((float) Math.random()) * 2.0f) - 1.0f, (((float) Math.random()) * 2.0f) - 1.0f, (((float) Math.random()) * 2.0f) - 1.0f);
            quaternion.normalize();
            vector3.mul(quaternion);
            this.starsCoords.put(vector3.getX());
            this.starsCoords.put(vector3.getY());
            this.starsCoords.put(vector3.getZ());
            this.starsIndices.put((short) i);
        }
        SkyProgram skyProgram = renderContext.getSkyProgram();
        Intrinsics.checkNotNull(skyProgram);
        if (skyProgram.hasCloudsTexture()) {
            gLResourceTextureLoadClouds = loadClouds(renderContext);
        } else {
            gLResourceTextureLoadClouds = null;
        }
        this.cloudsTexture = gLResourceTextureLoadClouds;
        FloatBuffer wrap = FloatBuffer.wrap(icosahedronVertices);
        ShortBuffer shortBuffer = ShortBuffer.wrap(icosahedronIndices);
        int length = this.buffers.length;
        for (int j = 0; j < length; j++) {
            this.buffers[j] = new GLBuffer(renderContext.getGlResourceManager(), null);
        }
        GLBuffer gLBuffer = this.buffers[0];
        Intrinsics.checkNotNull(gLBuffer);
        GLES20.glBindBuffer(34962, gLBuffer.handle);
        GLES20.glBufferData(34962, icosahedronVertices.length * 4, wrap.position(0), 35044);
        GLBuffer gLBuffer2 = this.buffers[1];
        Intrinsics.checkNotNull(gLBuffer2);
        GLES20.glBindBuffer(34963, gLBuffer2.handle);
        GLES20.glBufferData(34963, icosahedronIndices.length * 2, shortBuffer.position(0), 35044);
        SkyProgram skyProgram2 = renderContext.getSkyProgram();
        Intrinsics.checkNotNull(skyProgram2);
        GLES20.glUseProgram(skyProgram2.getHandle());
        SkyProgram skyProgram3 = renderContext.getSkyProgram();
        Intrinsics.checkNotNull(skyProgram3);
        GLES20.glEnableVertexAttribArray(skyProgram3.vPosition);
        SkyProgram skyProgram4 = renderContext.getSkyProgram();
        Intrinsics.checkNotNull(skyProgram4);
        GLES20.glVertexAttribPointer(skyProgram4.vPosition, 3, 5126, false, 12, 0);
        GLBuffer gLBuffer3 = this.buffers[2];
        Intrinsics.checkNotNull(gLBuffer3);
        GLES20.glBindBuffer(34962, gLBuffer3.handle);
        GLES20.glBufferData(34962, this.starsCoords.capacity() * 4, this.starsCoords.position(0), 35044);
        GLBuffer gLBuffer4 = this.buffers[3];
        Intrinsics.checkNotNull(gLBuffer4);
        GLES20.glBindBuffer(34963, gLBuffer4.handle);
        GLES20.glBufferData(34963, this.starsIndices.capacity() * 2, this.starsIndices.position(0), 35044);
        StarsProgram starsProgram = renderContext.getStarsProgram();
        Intrinsics.checkNotNull(starsProgram);
        GLES20.glUseProgram(starsProgram.getHandle());
        StarsProgram starsProgram2 = renderContext.getStarsProgram();
        Intrinsics.checkNotNull(starsProgram2);
        GLES20.glEnableVertexAttribArray(starsProgram2.vPosition);
        StarsProgram starsProgram3 = renderContext.getStarsProgram();
        Intrinsics.checkNotNull(starsProgram3);
        GLES20.glVertexAttribPointer(starsProgram3.vPosition, 3, 5126, false, 12, 0);
    }

    private final GLResourceTexture loadClouds(RenderContext renderContext) {
        try {
            AssetManager assetManager = LumiyaApp.INSTANCE.getAssetManager();
            Intrinsics.checkNotNull(assetManager);
            int[] targets = {34070, 34072, 34074, 34069, 34071, 34073};
            String[] fileNames = {"clouds_nx.tga", "clouds_py.tga", "clouds_nz.tga", "clouds_px.tga", "clouds_ny.tga", "clouds_pz.tga"};
            OpenJPEG[] openJPEGArr = new OpenJPEG[targets.length];
            int totalSize = 0;
            int length = targets.length;
            for (int i = 0; i < length; i++) {
                InputStream stream = assetManager.open("windlight/" + fileNames[i]);
                Intrinsics.checkNotNullExpressionValue(stream, "open(...)");
                OpenJPEG openJPEG = new OpenJPEG(stream, OpenJPEG.ImageFormat.TGA, false, false, 0.0f, 0.0f, true);
                stream.close();
                Debug.Printf("WindlightSky: texture %dx%d,  numcomps %d, bpp %d", Integer.valueOf(openJPEG.width), Integer.valueOf(openJPEG.height), Integer.valueOf(openJPEG.num_components), Integer.valueOf(openJPEG.bytes_per_pixel));
                openJPEGArr[i] = openJPEG;
                totalSize += openJPEG.getLoadedSize();
            }
            GLResourceTexture glResourceTexture = new GLResourceTexture(renderContext.getGlResourceManager(), totalSize);
            GLES20.glBindTexture(34067, glResourceTexture.handle);
            int length2 = targets.length;
            for (int j = 0; j < length2; j++) {
                OpenJPEG openJPEG2 = openJPEGArr[j];
                Intrinsics.checkNotNull(openJPEG2);
                openJPEG2.SetAsTextureTarget(targets[j]);
                openJPEGArr[j] = null;
            }
            GLES20.glTexParameteri(34067, 10240, 9729);
            GLES20.glTexParameteri(34067, 10241, 9729);
            GLES20.glTexParameteri(34067, 10242, 10497);
            GLES20.glTexParameteri(34067, 10243, 10497);
            return glResourceTexture;
        } catch (IOException e) {
            Debug.Warning(e);
            return null;
        }
    }

    public final void GLDraw(RenderContext renderContext, float windDirection, float tilt) {
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        MatrixStack matrix = this.skyMatrix;
        if (matrix == null) {
            return;
        }
        GLES20.glDisable(2884);
        GLES20.glDisable(3042);
        GLES20.glDepthFunc(515);
        matrix.glPushMatrix();
        if (!(tilt == 0.0f)) {
            matrix.glRotatef(tilt, 1.0f, 0.0f, 0.0f);
        }
        matrix.glRotatef((-windDirection) + 90.0f, 0.0f, 0.0f, 1.0f);
        SkyProgram skyProgram = renderContext.getSkyProgram();
        Intrinsics.checkNotNull(skyProgram);
        GLES20.glUseProgram(skyProgram.getHandle());
        SkyProgram skyProgram2 = renderContext.getSkyProgram();
        Intrinsics.checkNotNull(skyProgram2);
        skyProgram2.ApplyWindlight(renderContext);
        SkyProgram skyProgram3 = renderContext.getSkyProgram();
        Intrinsics.checkNotNull(skyProgram3);
        matrix.glApplyUniformMatrix(skyProgram3.uMVPMatrix);
        GLBuffer gLBuffer = this.buffers[0];
        Intrinsics.checkNotNull(gLBuffer);
        GLES20.glBindBuffer(34962, gLBuffer.handle);
        SkyProgram skyProgram4 = renderContext.getSkyProgram();
        Intrinsics.checkNotNull(skyProgram4);
        GLES20.glEnableVertexAttribArray(skyProgram4.vPosition);
        SkyProgram skyProgram5 = renderContext.getSkyProgram();
        Intrinsics.checkNotNull(skyProgram5);
        GLES20.glVertexAttribPointer(skyProgram5.vPosition, 3, 5126, false, 12, 0);
        GLBuffer gLBuffer2 = this.buffers[1];
        Intrinsics.checkNotNull(gLBuffer2);
        GLES20.glBindBuffer(34963, gLBuffer2.handle);
        SkyProgram skyProgram6 = renderContext.getSkyProgram();
        Intrinsics.checkNotNull(skyProgram6);
        GLES20.glActiveTexture(33984);
        if (skyProgram6.hasCloudsTexture()) {
            GLResourceTexture gLResourceTexture = this.cloudsTexture;
            Intrinsics.checkNotNull(gLResourceTexture);
            GLES20.glBindTexture(34067, gLResourceTexture.handle);
        }
        /* BUILD 9.69: custom cloud/sun/moon/bloom.
         * Unloaded or absent = procedural/bundled
         * fallback in the shader, never black. */
        {
            com.lumiyaviewer.lumiya.slproto.windlight
                    .WindlightPreset preset = renderContext
                    .getWindlightPreset();
            boolean useCloud = skyProgram6.hasCloudsTexture()
                    && bindSkyTexture(renderContext, 0,
                            preset.cloudTexture, 1);
            boolean useSun = bindSkyTexture(renderContext,
                    1, preset.sunTexture, 2);
            boolean useMoon = bindSkyTexture(renderContext,
                    2, preset.moonTexture, 3);
            boolean useBloom = bindSkyTexture(renderContext,
                    3, preset.bloomTexture, 4);
            float bloomStrength = Math.max(0.0f,
                    Math.min(1.0f,
                            preset.star_brightness * 0.1f));
            GLES20.glUniform4f(skyProgram6.texFlags,
                    useSun ? 1.0f : 0.0f,
                    useMoon ? 1.0f : 0.0f,
                    useBloom ? 1.0f : 0.0f,
                    bloomStrength);
            long nowMs = System.currentTimeMillis();
            if (this.cloudScrollMs != 0L) {
                float dt = (nowMs - this.cloudScrollMs)
                        / 1000.0f;
                if (dt > 0.0f && dt < 1.0f) {
                    /* Firestorm flips scroll for custom
                     * cloud textures (SL-13084). */
                    this.cloudScrollX -= preset
                            .cloudScrollRate[0] * dt * 0.1f;
                    this.cloudScrollY += preset
                            .cloudScrollRate[1] * dt * 0.1f;
                }
            }
            this.cloudScrollMs = nowMs;
            float cloudScale = preset.cloudScale > 0.001f
                    ? preset.cloudScale : 0.42f;
            GLES20.glUniform4f(skyProgram6.cloudParams,
                    useCloud ? 1.0f : 0.0f,
                    cloudScale * 0.5f,
                    this.cloudScrollX, this.cloudScrollY);
            GLES20.glActiveTexture(33984);
        }
        GLES20.glDrawElements(4, icosahedronIndices.length, 5123, 0);
        if (!(renderContext.getWindlightPreset().star_brightness == 0.0f)) {
            StarsProgram starsProgram = renderContext.getStarsProgram();
            Intrinsics.checkNotNull(starsProgram);
            GLES20.glUseProgram(starsProgram.getHandle());
            StarsProgram starsProgram2 = renderContext.getStarsProgram();
            Intrinsics.checkNotNull(starsProgram2);
            starsProgram2.ApplyWindlight(renderContext);
            StarsProgram starsProgram3 = renderContext.getStarsProgram();
            Intrinsics.checkNotNull(starsProgram3);
            matrix.glApplyUniformMatrix(starsProgram3.uMVPMatrix);
            GLBuffer gLBuffer3 = this.buffers[2];
            Intrinsics.checkNotNull(gLBuffer3);
            GLES20.glBindBuffer(34962, gLBuffer3.handle);
            StarsProgram starsProgram4 = renderContext.getStarsProgram();
            Intrinsics.checkNotNull(starsProgram4);
            GLES20.glEnableVertexAttribArray(starsProgram4.vPosition);
            StarsProgram starsProgram5 = renderContext.getStarsProgram();
            Intrinsics.checkNotNull(starsProgram5);
            GLES20.glVertexAttribPointer(starsProgram5.vPosition, 3, 5126, false, 12, 0);
            GLBuffer gLBuffer4 = this.buffers[3];
            Intrinsics.checkNotNull(gLBuffer4);
            GLES20.glBindBuffer(34963, gLBuffer4.handle);
            GLES20.glDrawElements(0, this.starsIndices.capacity(), 5123, 0);
        }
        GLES20.glEnable(2884);
        GLES20.glEnable(3042);
        GLES20.glDepthFunc(InputDeviceCompat.SOURCE_DPAD);
        matrix.glPopMatrix();
    }

    public final void updateMatrix(RenderContext renderContext) {
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        MatrixStack it = this.skyMatrix;
        if (it == null) {
            it = new MatrixStack(0, 1, null);
            this.skyMatrix = it;
        }
        float[] floats = new float[16];
        Arrays.fill(floats, 0.0f);
        float tan = 1.0f / ((float) Math.tan((((double) renderContext.FOVAngle) * 3.141592653589793d) / 360.0d));
        float f = 1.0f / renderContext.aspectRatio;
        floats[0] = tan;
        floats[5] = tan / f;
        floats[10] = -1.0f;
        floats[11] = -1.0f;
        floats[14] = -1.0f;
        it.reset();
        it.glLoadMatrixf(floats, 0);
        it.glRotatef(-90.0f, 1.0f, 0.0f, 0.0f);
    }

    /* JADX INFO: compiled from: WindlightSky.kt */
    @Metadata(d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0012\n\u0002\u0010\u0017\n\u0002\b\u0004\n\u0002\u0010\u0014\n\u0002\b\u0004\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u001c\u0010\u0005\u001a\u00020\u00068\u0006X\u0087\u0004¢\u0006\u000e\n\u0000\u0012\u0004\b\u0007\u0010\u0002\u001a\u0004\b\b\u0010\tR\u000e\u0010\n\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u0006X\u0082T¢\u0006\u0002\n\u0000R\u001c\u0010\u000f\u001a\u00020\u00068\u0006X\u0087\u0004¢\u0006\u000e\n\u0000\u0012\u0004\b\u0010\u0010\u0002\u001a\u0004\b\u0011\u0010\tR\u001c\u0010\u0012\u001a\u00020\u00068\u0006X\u0087\u0004¢\u0006\u000e\n\u0000\u0012\u0004\b\u0013\u0010\u0002\u001a\u0004\b\u0014\u0010\tR\u001c\u0010\u0015\u001a\u00020\u00068\u0006X\u0087\u0004¢\u0006\u000e\n\u0000\u0012\u0004\b\u0016\u0010\u0002\u001a\u0004\b\u0017\u0010\tR\u001c\u0010\u0018\u001a\u00020\u00198\u0006X\u0087\u0004¢\u0006\u000e\n\u0000\u0012\u0004\b\u001a\u0010\u0002\u001a\u0004\b\u001b\u0010\u001cR\u001c\u0010\u001d\u001a\u00020\u001e8\u0006X\u0087\u0004¢\u0006\u000e\n\u0000\u0012\u0004\b\u001f\u0010\u0002\u001a\u0004\b \u0010!¨\u0006\""}, d2 = {"Lcom/lumiyaviewer/lumiya/render/WindlightSky$Companion;", "", "()V", "NUM_STARS", "", "Q", "", "getQ$annotations", "getQ", "()F", "SKY_INDEX_BUFFER", "SKY_VERTEX_BUFFER", "STARS_INDEX_BUFFER", "STARS_VERTEX_BUFFER", "StarsRadius", "ico1", "getIco1$annotations", "getIco1", "icoQ", "getIcoQ$annotations", "getIcoQ", "icoRadius", "getIcoRadius$annotations", "getIcoRadius", "icosahedronIndices", "", "getIcosahedronIndices$annotations", "getIcosahedronIndices", "()[S", "icosahedronVertices", "", "getIcosahedronVertices$annotations", "getIcosahedronVertices", "()[F", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        @JvmStatic
        public static /* synthetic */ void getIco1$annotations() {
        }

        @JvmStatic
        public static /* synthetic */ void getIcoQ$annotations() {
        }

        @JvmStatic
        public static /* synthetic */ void getIcoRadius$annotations() {
        }

        @JvmStatic
        public static /* synthetic */ void getIcosahedronIndices$annotations() {
        }

        @JvmStatic
        public static /* synthetic */ void getIcosahedronVertices$annotations() {
        }

        @JvmStatic
        public static /* synthetic */ void getQ$annotations() {
        }

        private Companion() {
        }

        public final float getQ() {
            return WindlightSky.Q;
        }

        public final float getIcoRadius() {
            return WindlightSky.icoRadius;
        }

        public final float getIco1() {
            return WindlightSky.ico1;
        }

        public final float getIcoQ() {
            return WindlightSky.icoQ;
        }

        public final float[] getIcosahedronVertices() {
            return WindlightSky.icosahedronVertices;
        }

        public final short[] getIcosahedronIndices() {
            return WindlightSky.icosahedronIndices;
        }
    }

    static {
        float f = -ico1;
        float f2 = -ico1;
        float f3 = -icoQ;
        float f4 = -icoQ;
        float f5 = -icoQ;
        float f6 = -icoQ;
        float f7 = -ico1;
        float f8 = -ico1;
        float f9 = -icoQ;
        float f10 = -ico1;
        float f11 = -icoQ;
        float f12 = -ico1;
        float f13 = ico1;
        float f14 = icoQ;
        icosahedronVertices = new float[]{0.0f, f13, f14, 0.0f, f, f14, 0.0f, f2, f3, 0.0f, f13, f4, f14, 0.0f, f13, f5, 0.0f, f13, f6, 0.0f, f7, f14, 0.0f, f8, f13, f9, 0.0f, f10, f11, 0.0f, f12, f14, 0.0f, f13, f14, 0.0f};
        icosahedronIndices = new short[]{5, 0, 1, 10, 0, 5, 5, 1, 9, 10, 5, 6, 6, 5, 9, 11, 0, 10, 3, 11, 10, 3, 10, 6, 3, 6, 2, 7, 3, 2, 8, 7, 2, 4, 7, 8, 1, 4, 8, 9, 8, 2, 9, 2, 6, 11, 3, 7, 4, 0, 11, 4, 11, 7, 1, 0, 4, 1, 8, 9};
    }
}
