package com.lumiyaviewer.lumiya.render.avatar;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.opengl.GLES20;
import android.opengl.GLUtils;
import android.opengl.Matrix;
import com.lumiyaviewer.lumiya.render.MatrixStack;
import com.lumiyaviewer.lumiya.render.RenderContext;
import com.lumiyaviewer.lumiya.render.shaders.QuadProgram;

/* BUILD 9.0-diag (voice-indicator-spec.md SS3.3 / SS5.5):
   the GL side of the overhead voice indicator. Two
   procedural alpha textures stand in for the reference's
   voice_indicator + voice_waves image assets (Phoenix
   ships neither): a soft disc for the dot and two
   concentric stroked rings for the waves. Both ride the
   name-tag pass's existing QuadProgram in colorize mode
   (quad.fsh: gl_FragColor = uColor * texture.aaaa), so
   the bitmaps are pure alpha masks and all colour --
   the dot's white, the waves' grey/green/red ramp --
   comes from uColor.

   Placement replicates DrawableHoverText.DrawAtWorld's
   projection arithmetic exactly (same float[8] dance,
   same view-space yOffset, same GL20 arraycopy branch):
   the indicator must land where the name tag hangs.
   World-size extents come from projecting one world
   metre along the camera's right and up axes (the
   model-view matrix's first two rows) through the same
   transform, and the build-63 textScaleFactor render-
   scale compensation the name tags use is applied to
   the extents so the presented size tracks the tags at
   every render scale. GL20 only in v1; textures are
   created lazily on the GL thread and re-created if the
   context dies (glIsTexture guard). */
public final class VoiceIndicatorDraw {
    private static int dotTextureId;
    private static int ringsTextureId;

    private VoiceIndicatorDraw() {
    }

    static Bitmap makeDotBitmap() {
        Bitmap bmp = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bmp);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setShader(new RadialGradient(32.0f, 32.0f, 30.0f,
                new int[]{0xFFFFFFFF, 0xFFFFFFFF, 0x00FFFFFF},
                new float[]{0.0f, 0.82f, 1.0f}, Shader.TileMode.CLAMP));
        canvas.drawRect(0.0f, 0.0f, 64.0f, 64.0f, paint);
        return bmp;
    }

    static Bitmap makeRingsBitmap() {
        Bitmap bmp = Bitmap.createBitmap(128, 128, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bmp);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(6.0f);
        paint.setColor(0xFFFFFFFF);
        canvas.drawCircle(64.0f, 64.0f, 44.0f, paint);
        canvas.drawCircle(64.0f, 64.0f, 57.0f, paint);
        return bmp;
    }

    private static int uploadTexture(Bitmap bmp) {
        int[] ids = new int[1];
        GLES20.glGenTextures(1, ids, 0);
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, ids[0]);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE);
        GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, bmp, 0);
        bmp.recycle();
        return ids[0];
    }

    private static void ensureTextures() {
        if (dotTextureId == 0 || !GLES20.glIsTexture(dotTextureId)) {
            dotTextureId = uploadTexture(makeDotBitmap());
        }
        if (ringsTextureId == 0 || !GLES20.glIsTexture(ringsTextureId)) {
            ringsTextureId = uploadTexture(makeRingsBitmap());
        }
    }

    /* DrawAtWorld's projection, verbatim in structure:
       model-view transform into floats[4..7], view-space
       yOffset on floats[5], then either the GL20 arraycopy
       (the pass's modelViewMatrix is the full transform)
       or the explicit projection multiply. Returns the
       NDC triple plus the clip w, or null on a degenerate
       w. */
    /* BUILD 9.140: per-thread projection scratch;
     * the caller consumes the result immediately.
     * GC toggle gated; OFF exact 9.139. */
    private static final ThreadLocal<float[]>
            project9140 = new ThreadLocal<>();
    private static final ThreadLocal<float[]>
            projectOut9140 = new ThreadLocal<>();

    private static float[] projectAnchor(RenderContext rc, MatrixStack projectionMatrix, float x, float y, float z, float yOffset) {
        final boolean gc9140 = com.lumiyaviewer.lumiya
                .render.Perf9131.gcEnabled();
        float[] f;
        if (gc9140) {
            f = project9140.get();
            if (f == null) {
                f = new float[8];
                project9140.set(f);
            } else {
                com.lumiyaviewer.lumiya.render.Perf9140
                        .hoverScratchReuse9140++;
            }
        } else {
            f = new float[8];
        }
        f[0] = x;
        f[1] = y;
        f[2] = z;
        f[3] = 1.0f;
        Matrix.multiplyMV(f, 4, rc.modelViewMatrix.getMMatrix(), rc.modelViewMatrix.getMTop(), f, 0);
        f[5] = f[5] + yOffset;
        if (rc.getHasGL20()) {
            System.arraycopy(f, 4, f, 0, 4);
        } else {
            Matrix.multiplyMV(f, 0, projectionMatrix.getMMatrix(), projectionMatrix.getMTop(), f, 4);
        }
        if (f[3] == 0.0f) {
            return null;
        }
        if (gc9140) {
            float[] out = projectOut9140.get();
            if (out == null) {
                out = new float[4];
                projectOut9140.set(out);
            }
            out[0] = f[0] / f[3];
            out[1] = f[1] / f[3];
            out[2] = f[2] / f[3];
            out[3] = f[3];
            return out;
        }
        return new float[]{f[0] / f[3], f[1] / f[3], f[2] / f[3], f[3]};
    }

    private static void drawQuad(RenderContext rc, int textureId, float cx, float cy, float cz, float halfW, float halfH, float r, float g, float b, float a) {
        QuadProgram quadProgram = rc.getQuadProgram();
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0);
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textureId);
        GLES20.glUniform3f(quadProgram.uPreTranslate, cx, cy, cz);
        GLES20.glUniform3f(quadProgram.uScale, halfW * 2.0f, halfH * 2.0f, 1.0f);
        GLES20.glUniform3f(quadProgram.uPostTranslate, 0.0f, 0.0f, 0.0f);
        GLES20.glUniform4f(quadProgram.uColor, r, g, b, a);
        GLES20.glUniform1i(quadProgram.uColorize, 1);
        rc.getQuad().DrawQuad(rc);
    }

    /* Draw the dot and the live waves for one avatar at
       the given world anchor. The state must already have
       been updated for this frame (DrawableAvatar feeds
       it). Returns the number of quads drawn. */
    public static int draw(RenderContext rc, VoiceIndicatorState state, float anchorX, float anchorY, float anchorZ, float yOffset) {
        MatrixStack projectionMatrix = rc.projectionMatrix;
        float[] center = projectAnchor(rc, projectionMatrix, anchorX, anchorY, anchorZ, yOffset);
        if (center == null || center[3] <= 0.0f) {
            return 0;
        }
        float[] mv = rc.modelViewMatrix.getMMatrix();
        int off = rc.modelViewMatrix.getMTop();
        float rx = mv[off], ry = mv[off + 4], rz = mv[off + 8];
        float rl = (float) Math.sqrt(rx * rx + ry * ry + rz * rz);
        float ux = mv[off + 1], uy = mv[off + 5], uz = mv[off + 9];
        float ul = (float) Math.sqrt(ux * ux + uy * uy + uz * uz);
        if (rl == 0.0f || ul == 0.0f) {
            return 0;
        }
        rx /= rl;
        ry /= rl;
        rz /= rl;
        ux /= ul;
        uy /= ul;
        uz /= ul;
        float[] rightPoint = projectAnchor(rc, projectionMatrix, anchorX + rx, anchorY + ry, anchorZ + rz, yOffset);
        float[] upPoint = projectAnchor(rc, projectionMatrix, anchorX + ux, anchorY + uy, anchorZ + uz, yOffset);
        if (rightPoint == null || upPoint == null) {
            return 0;
        }
        float unitW = Math.abs(rightPoint[0] - center[0]);
        float unitH = Math.abs(upPoint[1] - center[1]);
        float comp = rc.textScaleFactor;
        ensureTextures();
        int quads = 0;
        drawQuad(rc, dotTextureId, center[0], center[1], center[2],
                VoiceIndicatorState.DOT_HALF_EXTENT * unitW * comp,
                VoiceIndicatorState.DOT_HALF_EXTENT * unitH * comp,
                1.0f, 1.0f, 1.0f, VoiceIndicatorState.DOT_OPACITY);
        quads++;
        float[] color = VoiceIndicatorState.colorForAmplitude(state.getAmplitude());
        for (int i = 1; i < VoiceIndicatorState.NUM_WAVES; i++) {
            if (!state.isWaveActive(i) || state.getWaveOpacity(i) <= 0.0f) {
                continue;
            }
            float expansion = state.getWaveExpansion(i);
            drawQuad(rc, ringsTextureId, center[0], center[1], center[2],
                    i * VoiceIndicatorState.WAVE_WIDTH_SCALE * expansion * unitW * comp,
                    i * VoiceIndicatorState.WAVE_HEIGHT_SCALE * expansion * unitH * comp,
                    color[0], color[1], color[2], state.getWaveOpacity(i));
            quads++;
        }
        return quads;
    }
}
