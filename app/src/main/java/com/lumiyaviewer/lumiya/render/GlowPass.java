package com.lumiyaviewer.lumiya.render;

import android.opengl.GLES20;
import android.opengl.GLES30;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.render.avatar.DrawableAvatar;
import com.lumiyaviewer.lumiya.render.spatial.DrawList;
import com.lumiyaviewer.lumiya.render.shaders.GlowProgram;
import com.lumiyaviewer.lumiya.render.shaders.ShaderPreprocessor;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.Collections;

/* BUILD 9.77: TE-glow halo bloom (Firestorm RenderGlow
 * parity, glow-audit section 5). The 9.71 in-surface
 * term alone was mathematically invisible (typical TE
 * glow 0.2 x Firestorm per-pass strength 0.325 = 0.065
 * staged); the visible term Firestorm users mean by
 * "glow" is this halo. Advanced (GL20+) only, driven
 * by the existing Glow strength selector: Off disables
 * the pass entirely, Low/Default/High scale the
 * composite by 2 x RenderGlowStrength (0.32/0.65/1.30;
 * Firestorm applies 0.325 per blur pass to an unscaled
 * source, the selector values were already Firestorm's).
 *
 * Shape: glow faces (TE glow > 0, opaque/mask pool --
 * the alpha pool and HUD never enter, Firestorm parity)
 * redrawn into a full-res source FBO sharing the scene
 * depth renderbuffer when FXAA provides one (LEQUAL +
 * polygon offset -1, depth write off, additive), then
 * extract/downsample to a 512-wide ping-pong pair,
 * separable gaussian H/V x2, additive composite back
 * into the scene target before screenshot/nametags/HUD
 * so screenshots include the halo and overlays are not
 * haloed. Without FXAA there is no scene depth to
 * share: the source uses its own depth (glow faces
 * occlude each other; a glow behind a wall can bleed
 * through -- stated residual, FXAA default on).
 *
 * Fail-safe: any GL/program failure disables the halo
 * for the session; the scene draw is never touched.
 * All state the pass changes is restored exactly
 * (blend, depth func/mask, polygon offset, viewport,
 * FBO, program bookkeeping, face-texture binding). */
public final class GlowPass {
    private GlowProgram program;
    private boolean failed;
    private int sourceFbo;
    private int sourceTex;
    private int ownDepthRb;
    private final int[] blurFbo = new int[2];
    private final int[] blurTex = new int[2];
    private int quadVbo;
    private int sizedWidth;
    private int sizedHeight;
    private int blurWidth;
    private int blurHeight;

    /* BUILD 9.96: context recreation -- forget program,
     * handles, sizes and the failure latch WITHOUT
     * glDelete (old-context numbers may be recycled). */
    public void resetForNewContext() {
        program = null;
        failed = false;
        sourceFbo = 0;
        sourceTex = 0;
        ownDepthRb = 0;
        blurFbo[0] = 0; blurFbo[1] = 0;
        blurTex[0] = 0; blurTex[1] = 0;
        quadVbo = 0;
        sizedWidth = 0;
        sizedHeight = 0;
        blurWidth = 0;
        blurHeight = 0;
    }

    /* Pure sizing seam: blur target capped at 512 wide,
     * aspect preserved, never below 1. */
    public static int[] blurSize(int width, int height) {
        /* BUILD 9.81: cap the LONG axis at 512. The old
         * width-only cap made portrait blur 512x1109
         * (0.57 Mpx, ~4.7x landscape) at 50% scale, so
         * lowering resolution barely cut glow cost. */
        /* BUILD 9.94: blur cap scales with surface size
         * (long axis / 3, max 512). A flat 512 cap made blur
         * cost identical at 75% and 50% render scale, so
         * lowering resolution barely cut glow cost. */
        float cap = Math.min(512.0f, Math.max(320.0f,
                Math.max(width, height) / 3.0f));
        float scale = Math.min(1.0f,
                cap / Math.max(width, height));
        int w = Math.max(1, Math.round(width * scale));
        int h = Math.max(1, Math.round(height * scale));
        return new int[]{w, h};
    }

    /* Pure gain seam: selector strength -> composite. */
    public static float compositeGain(float strength) {
        return strength <= 0.0f ? 0.0f : 2.0f * strength;
    }

    public void run(RenderContext rc, DrawList drawList,
                    int sceneFbo, int sceneDepthRb,
                    int width, int height) {
        if (failed || rc == null || drawList == null
                || !rc.getHasGL20() || rc.glowStrength <= 0.0f
                || width <= 0 || height <= 0) {
            return;
        }
        boolean anyGlow = false;
        /* BUILD 9.140: index loops when the GC toggle
         * is on (ArrayLists, identical order/scan);
         * OFF exact 9.139 iterators. */
        final boolean gc9140 = Perf9131.gcEnabled();
        if (gc9140) {
            Perf9140.glowLightIterAvoided9140++;
            for (int i = 0; i < drawList.objects.size();
                    i++) {
                if (drawList.objects.get(i)
                        .hasGlowFace()) {
                    anyGlow = true;
                    break;
                }
            }
        } else {
            for (DrawableObject obj : drawList.objects) {
                if (obj.hasGlowFace()) { anyGlow = true; break; }
            }
        }
        if (!anyGlow) {
            if (gc9140) {
                Perf9140.glowLightIterAvoided9140++;
                for (int i = 0;
                        i < drawList.avatars.size(); i++) {
                    if (drawList.avatars.get(i)
                            .hasGlowAttachments()) {
                        anyGlow = true;
                        break;
                    }
                }
            } else {
                for (DrawableAvatar avatar : drawList.avatars) {
                    if (avatar.hasGlowAttachments()) { anyGlow = true; break; }
                }
            }
        }
        if (!anyGlow) {
            return;
        }
        long t9166 = Perf9166.now9166();
        try {
            ensureResources(rc, width, height);
        } catch (Throwable t) {
            Debug.Printf("GlowPass: disabled (%s)", t);
            failed = true;
            return;
        }
        if (program == null || sourceFbo == 0) {
            return;
        }
        try {
            drawHalo(rc, drawList, sceneFbo, sceneDepthRb, width, height);
        } catch (Throwable t) {
            Debug.Printf("GlowPass: disabled mid-frame (%s)", t);
            failed = true;
            restoreState(rc, sceneFbo, width, height);
        }
        Perf9166.notePass9166(Perf9166.PASS_GLOW9166,
                t9166);
    }

    private void ensureResources(RenderContext rc, int width, int height)
            throws Exception {
        if (program == null) {
            GlowProgram p = new GlowProgram();
            p.Compile(new ShaderPreprocessor(Collections.emptyMap()));
            program = p;
        }
        if (quadVbo == 0) {
            float[] tri = {-1f, -1f, 0f, 0f,
                            3f, -1f, 2f, 0f,
                           -1f,  3f, 0f, 2f};
            FloatBuffer buf = ByteBuffer.allocateDirect(tri.length * 4)
                    .order(ByteOrder.nativeOrder()).asFloatBuffer();
            buf.put(tri).position(0);
            int[] vbo = new int[1];
            GLES20.glGenBuffers(1, vbo, 0);
            GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, vbo[0]);
            GLES20.glBufferData(GLES20.GL_ARRAY_BUFFER, tri.length * 4,
                    buf, GLES20.GL_STATIC_DRAW);
            GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, 0);
            quadVbo = vbo[0];
        }
        if (sizedWidth == width && sizedHeight == height && sourceFbo != 0) {
            return;
        }
        releaseTargets();
        int[] size = blurSize(width, height);
        blurWidth = size[0];
        blurHeight = size[1];
        try {
            sourceTex = makeTexture(width, height);
            sourceFbo = makeFbo(sourceTex);
            ownDepthRb = makeDepthRb(width, height);
            for (int i = 0; i < 2; i++) {
                blurTex[i] = makeTexture(blurWidth, blurHeight);
                blurFbo[i] = makeFbo(blurTex[i]);
            }
        } catch (Throwable t) {
            /* BUILD 9.96: partial-ensure leak -- release
             * whatever was created before rethrowing. */
            releaseTargets();
            if (t instanceof Exception) {
                throw (Exception) t;
            }
            throw new IllegalStateException(t);
        }
        sizedWidth = width;
        sizedHeight = height;
    }

    private int makeTexture(int w, int h) {
        int[] tex = new int[1];
        GLES20.glGenTextures(1, tex, 0);
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, tex[0]);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D,
                GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D,
                GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D,
                GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D,
                GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE);
        GLES20.glTexImage2D(GLES20.GL_TEXTURE_2D, 0, GLES20.GL_RGBA,
                w, h, 0, GLES20.GL_RGBA, GLES20.GL_UNSIGNED_BYTE, null);
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, 0);
        return tex[0];
    }

    private int makeFbo(int colorTex) {
        int[] fbo = new int[1];
        GLES20.glGenFramebuffers(1, fbo, 0);
        GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, fbo[0]);
        GLES20.glFramebufferTexture2D(GLES20.GL_FRAMEBUFFER,
                GLES20.GL_COLOR_ATTACHMENT0, GLES20.GL_TEXTURE_2D,
                colorTex, 0);
        int status = GLES20.glCheckFramebufferStatus(GLES20.GL_FRAMEBUFFER);
        GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, 0);
        if (status != GLES20.GL_FRAMEBUFFER_COMPLETE) {
            GLES20.glDeleteFramebuffers(1, fbo, 0);
            throw new IllegalStateException("glow FBO incomplete " + status);
        }
        return fbo[0];
    }

    private int makeDepthRb(int w, int h) {
        int[] rb = new int[1];
        GLES20.glGenRenderbuffers(1, rb, 0);
        GLES20.glBindRenderbuffer(GLES20.GL_RENDERBUFFER, rb[0]);
        GLES20.glRenderbufferStorage(GLES20.GL_RENDERBUFFER,
                GLES20.GL_DEPTH_COMPONENT16, w, h);
        GLES20.glBindRenderbuffer(GLES20.GL_RENDERBUFFER, 0);
        return rb[0];
    }

    private void releaseTargets() {
        if (sourceFbo != 0) {
            GLES20.glDeleteFramebuffers(1, new int[]{sourceFbo}, 0);
            sourceFbo = 0;
        }
        if (sourceTex != 0) {
            GLES20.glDeleteTextures(1, new int[]{sourceTex}, 0);
            sourceTex = 0;
        }
        if (ownDepthRb != 0) {
            GLES20.glDeleteRenderbuffers(1, new int[]{ownDepthRb}, 0);
            ownDepthRb = 0;
        }
        for (int i = 0; i < 2; i++) {
            if (blurFbo[i] != 0) {
                GLES20.glDeleteFramebuffers(1, new int[]{blurFbo[i]}, 0);
                blurFbo[i] = 0;
            }
            if (blurTex[i] != 0) {
                GLES20.glDeleteTextures(1, new int[]{blurTex[i]}, 0);
                blurTex[i] = 0;
            }
        }
        sizedWidth = 0;
        sizedHeight = 0;
    }

    private void drawHalo(RenderContext rc, DrawList drawList,
                          int sceneFbo, int sceneDepthRb,
                          int width, int height) {
        /* ---- glow-source pass ---- */
        GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, sourceFbo);
        GLES20.glFramebufferRenderbuffer(GLES20.GL_FRAMEBUFFER,
                GLES20.GL_DEPTH_ATTACHMENT, GLES20.GL_RENDERBUFFER,
                sceneDepthRb != 0 ? sceneDepthRb : ownDepthRb);
        GLES20.glViewport(0, 0, width, height);
        GLES20.glClearColor(0.0f, 0.0f, 0.0f, 1.0f);
        if (sceneDepthRb != 0) {
            GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT);
        } else {
            GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT
                    | GLES20.GL_DEPTH_BUFFER_BIT);
        }
        GLES20.glEnable(GLES20.GL_DEPTH_TEST);
        GLES20.glDepthFunc(GLES20.GL_LEQUAL);
        GLES20.glDepthMask(false);
        GLES20.glEnable(GLES20.GL_POLYGON_OFFSET_FILL);
        GLES20.glPolygonOffset(-1.0f, -1.0f);
        GLES20.glEnable(GLES20.GL_BLEND);
        GLES20.glBlendFunc(GLES20.GL_ONE, GLES20.GL_ONE);
        rc.glowSourcePass = true;
        try {
            if (Perf9131.gcEnabled()) {
                Perf9140.glowLightIterAvoided9140 += 2;
                for (int i = 0;
                        i < drawList.objects.size(); i++) {
                    DrawableObject obj =
                            drawList.objects.get(i);
                    if (obj.hasGlowFace()) {
                        obj.Draw(rc, 1);
                    }
                }
                for (int i = 0;
                        i < drawList.avatars.size(); i++) {
                    DrawableAvatar avatar =
                            drawList.avatars.get(i);
                    if (avatar.hasGlowAttachments()) {
                        avatar.drawGlowAttachments(rc);
                    }
                }
            } else {
                for (DrawableObject obj : drawList.objects) {
                    if (obj.hasGlowFace()) {
                        obj.Draw(rc, 1);
                    }
                }
                for (DrawableAvatar avatar : drawList.avatars) {
                    if (avatar.hasGlowAttachments()) {
                        avatar.drawGlowAttachments(rc);
                    }
                }
            }
        } finally {
            rc.glowSourcePass = false;
        }
        GLES20.glDisable(GLES20.GL_POLYGON_OFFSET_FILL);
        GLES20.glPolygonOffset(0.0f, 0.0f);
        GLES20.glDepthMask(true);
        GLES20.glDepthFunc(GLES20.GL_LESS);

        /* ---- extract + blur ping-pong ---- */
        GLES20.glDisable(GLES20.GL_DEPTH_TEST);
        GLES20.glDisable(GLES20.GL_BLEND);
        GLES20.glDisable(GLES20.GL_CULL_FACE);
        if (rc.getHasGL30()) {
            GLES30.glBindVertexArray(0);
        }
        GLES20.glUseProgram(program.getHandle());
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0);
        GLES20.glUniform1i(program.sTexture, 0);
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, quadVbo);
        GLES20.glEnableVertexAttribArray(program.vPosition);
        GLES20.glVertexAttribPointer(program.vPosition, 2,
                GLES20.GL_FLOAT, false, 16, 0);
        GLES20.glEnableVertexAttribArray(program.vTexCoord);
        GLES20.glVertexAttribPointer(program.vTexCoord, 2,
                GLES20.GL_FLOAT, false, 16, 8);
        GLES20.glViewport(0, 0, blurWidth, blurHeight);
        // Extract/downsample source -> blur[0].
        blit(blurFbo[0], sourceTex, 0.0f, 0.0f, 1.0f);
        float stepX = 1.3f / blurWidth;
        float stepY = 1.3f / blurHeight;
        for (int iter = 0; iter < 2; iter++) {
            blit(blurFbo[1], blurTex[0], stepX, 0.0f, 1.0f);
            blit(blurFbo[0], blurTex[1], 0.0f, stepY, 1.0f);
        }

        /* ---- additive composite into the scene ---- */
        GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, sceneFbo);
        GLES20.glViewport(0, 0, width, height);
        GLES20.glEnable(GLES20.GL_BLEND);
        GLES20.glBlendFunc(GLES20.GL_ONE, GLES20.GL_ONE);
        blitNoBind(blurTex[0], 0.0f, 0.0f,
                compositeGain(rc.glowStrength));

        restoreState(rc, sceneFbo, width, height);
    }

    private void blit(int fbo, int tex, float stepX, float stepY, float gain) {
        GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, fbo);
        blitNoBind(tex, stepX, stepY, gain);
    }

    private void blitNoBind(int tex, float stepX, float stepY, float gain) {
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, tex);
        GLES20.glUniform2f(program.uTexelStep, stepX, stepY);
        GLES20.glUniform1f(program.uGain, gain);
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, 3);
    }

    private void restoreState(RenderContext rc, int sceneFbo,
                              int width, int height) {
        if (program != null) {
            GLES20.glDisableVertexAttribArray(program.vPosition);
            GLES20.glDisableVertexAttribArray(program.vTexCoord);
        }
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, 0);
        GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, sceneFbo);
        GLES20.glViewport(0, 0, width, height);
        GLES20.glEnable(GLES20.GL_DEPTH_TEST);
        GLES20.glDepthFunc(GLES20.GL_LESS);
        GLES20.glDepthMask(true);
        GLES20.glDisable(GLES20.GL_POLYGON_OFFSET_FILL);
        GLES20.glPolygonOffset(0.0f, 0.0f);
        GLES20.glEnable(GLES20.GL_BLEND);
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA,
                GLES20.GL_ONE_MINUS_SRC_ALPHA);
        GLES20.glEnable(GLES20.GL_CULL_FACE);
        /* BUILD 9.190: glow restaged cull behind the
         * shadow's back; next consumer re-queries. */
        rc.cullShadow9190.invalidate();
        GLES20.glClearColor(0.1f, 0.1f, 0.5f, 1.0f);
        /* The blur program replaced the GL program and
         * unit-0 binding behind the renderer's back:
         * forget both so the next scene draw re-stages. */
        rc.setCurPrimProgram(null);
        rc.clearFaceTexture();
        rc.glowSourcePass = false;
    }
}
