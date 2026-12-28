package com.lumiyaviewer.lumiya.render;

import android.opengl.GLES20;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.render.avatar.DrawableAvatar;
import com.lumiyaviewer.lumiya.render.spatial.DrawList;
import com.lumiyaviewer.lumiya.render.terrain.DrawableTerrainPatch;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectInfo;
import com.lumiyaviewer.lumiya.slproto.prims.PrimDrawParams;
import com.lumiyaviewer.lumiya.slproto.prims.PrimVolumeParams;
import com.lumiyaviewer.lumiya.slproto.windlight.WindlightPreset;

/* BUILD 9.95: dynamic (local point) lighting + one sun
 * shadow map, beside GlowPass and with the same
 * discipline: Advanced (GL20 tier A/B) only, both
 * default OFF, early-out, fail-safe session disable,
 * exact GL-state restoration in finally.
 *
 * Dynamic lighting: nearest light prims (ExtraParams
 * PARAMS_LIGHT, parsed in PrimVolumeParams) to the
 * camera, cap from GlobalOptions (6, Adaptive-graded),
 * staged as uniform arrays by BasicPrimProgram.
 * HUD attachments never light (Firestorm parity);
 * worn non-HUD attachments do, via their world matrix.
 * Collection is from the camera draw list, so a light
 * prim far off-screen does not enter (stated limit).
 *
 * Shadows: one orthographic sun cascade, radius
 * SHADOW_RADIUS around the avatar/camera, texel-snapped,
 * packed-depth RGBA8 colour texture + depth renderbuffer
 * FBO (no depth-texture extension risk), caster fragment
 * mode 5, PCF receiver attenuating direct sun only.
 * Casters: world objects pass 1, terrain (water
 * suppressed), avatars (body + worn linksets, blended
 * pass suppressed). Camera draw-list casters only:
 * off-screen casters are absent and the factor fades
 * to lit at the map edge (stated limit). Sun only --
 * no moon/projector shadows, no cascades. */
public final class LightingPass {
    public static final float SHADOW_RADIUS = 56.0f;
    public static final int MAX_LIGHTS = 6;
    /* BUILD 9.96: shadow map on unit 5 -- unit 4 is the
     * sky bloom texture, bound before the scene pass and
     * clobbering the shadow map there. */
    public static final int SHADOW_TEXTURE_UNIT = 5;

    private boolean shadowFailed;
    private int shadowFbo;
    private int shadowTex;
    private int shadowDepthRb;
    private int shadowSize;

    /* BUILD 9.96: context recreation -- forget handles
     * and the failure latch WITHOUT glDelete (the old
     * context's handle numbers may be recycled in the
     * new one). */
    public void resetForNewContext() {
        shadowFailed = false;
        shadowFbo = 0;
        shadowTex = 0;
        shadowDepthRb = 0;
        shadowSize = 0;
    }

    /* Pure seams for the seam test. */
    public static int shadowMapSizeFor(boolean userOn, int adaptiveLevel) {
        if (!userOn || adaptiveLevel >= 2) return 0;
        return adaptiveLevel >= 1 ? 512 : 1024;
    }

    public static int lightCapFor(boolean userOn, int adaptiveLevel) {
        if (!userOn || adaptiveLevel >= 3) return 0;
        return adaptiveLevel >= 2 ? 3 : MAX_LIGHTS;
    }

    public static boolean shadowEligible(boolean hasGL20, int mapSize,
            float lightnormY, boolean underWater, float sunMagnitude) {
        return hasGL20 && mapSize > 0 && lightnormY > 0.12f
                && !underWater && sunMagnitude > 0.01f;
    }

    /* Light-space matrices, column-major. Returns
     * {casterMvp[16], receiverMatrix[16]} where the
     * receiver matrix includes the 0.5 bias into
     * texture space. Centre is texel-snapped in light
     * space so the map does not shimmer while walking. */
    public static float[][] shadowMatrices(float cx, float cy, float cz,
            float toSunX, float toSunY, float toSunZ,
            float radius, int mapSize) {
        float len = (float) Math.sqrt(toSunX * toSunX
                + toSunY * toSunY + toSunZ * toSunZ);
        if (len < 1e-6f) {
            toSunX = 0.0f; toSunY = 0.0f; toSunZ = 1.0f; len = 1.0f;
        }
        float fx = -toSunX / len, fy = -toSunY / len, fz = -toSunZ / len;
        // Up hint: world Z unless the sun is near overhead.
        float ux = 0.0f, uy = 0.0f, uz = 1.0f;
        if (Math.abs(fz) > 0.9f) { ux = 0.0f; uy = 1.0f; uz = 0.0f; }
        // right = normalize(cross(forward, up))
        float rx = fy * uz - fz * uy;
        float ry = fz * ux - fx * uz;
        float rz = fx * uy - fy * ux;
        float rl = (float) Math.sqrt(rx * rx + ry * ry + rz * rz);
        rx /= rl; ry /= rl; rz /= rl;
        // trueUp = cross(right, forward)
        float tx = ry * fz - rz * fy;
        float ty = rz * fx - rx * fz;
        float tz = rx * fy - ry * fx;
        // Texel snap of the centre in light space.
        float texelWorld = (2.0f * radius) / Math.max(1, mapSize);
        float lx = rx * cx + ry * cy + rz * cz;
        float ly = tx * cx + ty * cy + tz * cz;
        float snapX = Math.round(lx / texelWorld) * texelWorld - lx;
        float snapY = Math.round(ly / texelWorld) * texelWorld - ly;
        cx += rx * snapX + tx * snapY;
        cy += ry * snapX + ty * snapY;
        cz += rz * snapX + tz * snapY;
        float eyeDist = radius + 40.0f;
        float ex = cx - fx * eyeDist;
        float ey = cy - fy * eyeDist;
        float ez = cz - fz * eyeDist;
        // View (lookAt): rows right/trueUp/-forward.
        float[] view = new float[16];
        view[0] = rx; view[4] = ry; view[8] = rz;
        view[12] = -(rx * ex + ry * ey + rz * ez);
        view[1] = tx; view[5] = ty; view[9] = tz;
        view[13] = -(tx * ex + ty * ey + tz * ez);
        view[2] = -fx; view[6] = -fy; view[10] = -fz;
        view[14] = fx * ex + fy * ey + fz * ez;
        view[15] = 1.0f;
        float near = 5.0f;
        float far = eyeDist + radius + 40.0f;
        float[] ortho = new float[16];
        ortho[0] = 1.0f / radius;
        ortho[5] = 1.0f / radius;
        ortho[10] = -2.0f / (far - near);
        ortho[14] = -(far + near) / (far - near);
        ortho[15] = 1.0f;
        float[] caster = multiply(ortho, view);
        float[] bias = new float[16];
        bias[0] = 0.5f; bias[5] = 0.5f; bias[10] = 0.5f;
        bias[12] = 0.5f; bias[13] = 0.5f; bias[14] = 0.5f;
        bias[15] = 1.0f;
        float[] receiver = multiply(bias, caster);
        return new float[][]{caster, receiver};
    }

    private static float[] multiply(float[] a, float[] b) {
        float[] out = new float[16];
        for (int col = 0; col < 4; col++) {
            for (int row = 0; row < 4; row++) {
                float sum = 0.0f;
                for (int k = 0; k < 4; k++) {
                    sum += a[k * 4 + row] * b[col * 4 + k];
                }
                out[col * 4 + row] = sum;
            }
        }
        return out;
    }

    /* Per-frame entry, called before initAllPrimPrograms
     * in both scene branches. Fills rc light uniforms
     * and, when eligible, renders the shadow map and
     * binds it on texture unit 5 for the scene passes.
     * Never throws into the frame. */
    public void prepare(RenderContext rc, DrawList drawList,
            boolean ownAvatarHidden, int sceneFbo,
            int[] viewport) {
        if (rc == null || drawList == null || !rc.getHasGL20()) {
            return;
        }
        rc.lightCount = 0;
        rc.shadowEnabledThisFrame = false;
        try {
            collectLights(rc, drawList);
        } catch (Throwable t) {
            Debug.Printf("LightingPass: light collect failed (%s)", t);
            rc.lightCount = 0;
        }
        WindlightPreset preset = rc.getWindlightPreset();
        float[] ln = preset != null ? preset.lightnorm : null;
        float sunMag = 0.0f;
        if (preset != null && preset.sunlight_color != null) {
            float[] sc = preset.sunlight_color;
            sunMag = Math.max(sc[0], Math.max(sc[1], sc[2]));
        }
        if (shadowFailed || ln == null
                || !shadowEligible(true, rc.shadowMapSize, ln[1],
                        rc.underWater, sunMag)) {
            return;
        }
        long t9166 = Perf9166.now9166();
        try {
            renderShadowMap(rc, drawList, ownAvatarHidden,
                    sceneFbo, viewport, ln);
            Perf9166.notePass9166(
                    Perf9166.PASS_SHADOW9166, t9166);
        } catch (Throwable t) {
            Debug.Printf("LightingPass: shadows disabled (%s)", t);
            shadowFailed = true;
            rc.shadowEnabledThisFrame = false;
            restoreAfterCaster(rc, sceneFbo, viewport, null);
        }
    }

    /* BUILD 9.96: fixed top-cap selection (was: allocate
     * a candidate for every light in the draw list and
     * sort them all, every frame). Lights farther than
     * radius+20 from the camera are rejected before any
     * allocation; worn light prims are offset by the
     * wearer's world translation (their own world matrix
     * is avatar-parent identity, i.e. near the origin). */
    private final float[][] lightTop996 = new float[MAX_LIGHTS][9];
    /* BUILD 9.140: wearer-translation scratch +
     * lambda-free light collection state (render
     * thread). GC toggle gated; OFF exact 9.139. */
    private final float[] wearer9140 = new float[3];
    private float lightOx9140;
    private float lightOy9140;
    private float lightOz9140;
    private float lightCamX9140;
    private float lightCamY9140;
    private float lightCamZ9140;
    private final java.util.function.Consumer<
            com.lumiyaviewer.lumiya.render.DrawableObject>
            lightCollector9140 = obj -> addCandidate(obj,
                    this.lightOx9140, this.lightOy9140,
                    this.lightOz9140, this.lightCamX9140,
                    this.lightCamY9140, this.lightCamZ9140);
    private int lightTopCount996;
    private int lightCap996;

    private void collectLights(RenderContext rc, DrawList drawList) {
        int cap = Math.min(rc.dynamicLightCap, MAX_LIGHTS);
        if (cap <= 0) {
            return;
        }
        final float camX = rc.frameCamera.getX();
        final float camY = rc.frameCamera.getY();
        final float camZ = rc.frameCamera.getZ();
        this.lightCap996 = cap;
        this.lightTopCount996 = 0;
        /* BUILD 9.140: index loops + wearer scratch +
         * retained collector when the GC toggle is on
         * (identical candidate visit order); OFF
         * exact 9.139 iterators/lambda/array. */
        final boolean gc9140 = Perf9131.gcEnabled();
        if (gc9140) {
            Perf9140.glowLightIterAvoided9140 += 2;
            for (int i = 0; i < drawList.objects.size();
                    i++) {
                addCandidate(drawList.objects.get(i),
                        0.0f, 0.0f, 0.0f,
                        camX, camY, camZ);
            }
            float[] wearer = this.wearer9140;
            for (int i = 0; i < drawList.avatars.size();
                    i++) {
                DrawableAvatar avatar =
                        drawList.avatars.get(i);
                if (!avatar.getWearerWorldTranslation(
                        rc.myAviPosition, wearer)) {
                    continue;
                }
                this.lightOx9140 = wearer[0];
                this.lightOy9140 = wearer[1];
                this.lightOz9140 = wearer[2];
                this.lightCamX9140 = camX;
                this.lightCamY9140 = camY;
                this.lightCamZ9140 = camZ;
                avatar.forEachAttachmentObject(
                        this.lightCollector9140);
            }
        } else {
            for (DrawableObject obj : drawList.objects) {
                addCandidate(obj, 0.0f, 0.0f, 0.0f, camX, camY, camZ);
            }
            float[] wearer = new float[3];
            for (DrawableAvatar avatar : drawList.avatars) {
                if (!avatar.getWearerWorldTranslation(
                        rc.myAviPosition, wearer)) {
                    continue;
                }
                final float ox = wearer[0], oy = wearer[1], oz = wearer[2];
                avatar.forEachAttachmentObject(obj ->
                        addCandidate(obj, ox, oy, oz, camX, camY, camZ));
            }
        }
        int n = this.lightTopCount996;
        for (int i = 0; i < n; i++) {
            float[] c = this.lightTop996[i];
            System.arraycopy(c, 0, rc.lightPosRadius, i * 4, 4);
            System.arraycopy(c, 4, rc.lightColorFalloff, i * 4, 4);
        }
        rc.lightCount = n;
    }

    private void addCandidate(DrawableObject obj,
            float offX, float offY, float offZ,
            float camX, float camY, float camZ) {
        SLObjectInfo info = obj.getObjInfo();
        if (info == null) return;
        // HUD attachment points (31+) never light.
        if (info.getAttachmentID() >= 31) return;
        PrimDrawParams params = info.getPrimDrawParams();
        PrimVolumeParams volume = params != null
                ? params.getVolumeParams() : null;
        if (volume == null || volume.LightColor == null) return;
        float intensity = volume.LightColor[3];
        if (intensity <= 0.0f) return;
        float[] world = info.getWorldMatrix();
        if (world == null) return;
        float x = world[12] + offX;
        float y = world[13] + offY;
        float z = world[14] + offZ;
        float dx = x - camX, dy = y - camY, dz = z - camZ;
        float dist2 = dx * dx + dy * dy + dz * dz;
        float reach = volume.LightRadius + 20.0f;
        if (dist2 > reach * reach) return;
        int cap = this.lightCap996;
        int count = this.lightTopCount996;
        if (count >= cap
                && dist2 >= this.lightTop996[cap - 1][8]) {
            return;
        }
        int insert = Math.min(count, cap - 1);
        while (insert > 0
                && this.lightTop996[insert - 1][8] > dist2) {
            insert--;
        }
        int last = Math.min(count, cap - 1);
        float[] slot = this.lightTop996[last];
        for (int i = last; i > insert; i--) {
            this.lightTop996[i] = this.lightTop996[i - 1];
        }
        this.lightTop996[insert] = slot;
        slot[0] = x; slot[1] = y; slot[2] = z;
        slot[3] = volume.LightRadius;
        slot[4] = volume.LightColor[0] * intensity;
        slot[5] = volume.LightColor[1] * intensity;
        slot[6] = volume.LightColor[2] * intensity;
        slot[7] = volume.LightFalloff;
        slot[8] = dist2;
        if (count < cap) {
            this.lightTopCount996 = count + 1;
        }
    }

    private void ensureShadowResources(int size) {
        if (shadowFbo != 0 && shadowSize == size) {
            return;
        }
        releaseShadowResources();
        int[] tex = new int[1];
        GLES20.glGenTextures(1, tex, 0);
        GLES20.glActiveTexture(GLES20.GL_TEXTURE5);
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, tex[0]);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D,
                GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_NEAREST);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D,
                GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_NEAREST);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D,
                GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D,
                GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE);
        GLES20.glTexImage2D(GLES20.GL_TEXTURE_2D, 0, GLES20.GL_RGBA,
                size, size, 0, GLES20.GL_RGBA,
                GLES20.GL_UNSIGNED_BYTE, null);
        int[] rb = new int[1];
        GLES20.glGenRenderbuffers(1, rb, 0);
        GLES20.glBindRenderbuffer(GLES20.GL_RENDERBUFFER, rb[0]);
        GLES20.glRenderbufferStorage(GLES20.GL_RENDERBUFFER,
                GLES20.GL_DEPTH_COMPONENT16, size, size);
        GLES20.glBindRenderbuffer(GLES20.GL_RENDERBUFFER, 0);
        int[] fbo = new int[1];
        GLES20.glGenFramebuffers(1, fbo, 0);
        GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, fbo[0]);
        GLES20.glFramebufferTexture2D(GLES20.GL_FRAMEBUFFER,
                GLES20.GL_COLOR_ATTACHMENT0, GLES20.GL_TEXTURE_2D,
                tex[0], 0);
        GLES20.glFramebufferRenderbuffer(GLES20.GL_FRAMEBUFFER,
                GLES20.GL_DEPTH_ATTACHMENT, GLES20.GL_RENDERBUFFER,
                rb[0]);
        int status = GLES20.glCheckFramebufferStatus(
                GLES20.GL_FRAMEBUFFER);
        GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, 0);
        GLES20.glActiveTexture(GLES20.GL_TEXTURE5);
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, 0);
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0);
        if (status != GLES20.GL_FRAMEBUFFER_COMPLETE) {
            /* BUILD 9.96: partial-ensure leak -- delete
             * what was generated before throwing. */
            GLES20.glDeleteFramebuffers(1, fbo, 0);
            GLES20.glDeleteTextures(1, tex, 0);
            GLES20.glDeleteRenderbuffers(1, rb, 0);
            throw new IllegalStateException(
                    "shadow FBO incomplete " + status);
        }
        shadowTex = tex[0];
        shadowDepthRb = rb[0];
        shadowFbo = fbo[0];
        shadowSize = size;
    }

    private void releaseShadowResources() {
        if (shadowFbo != 0) {
            GLES20.glDeleteFramebuffers(1, new int[]{shadowFbo}, 0);
            shadowFbo = 0;
        }
        if (shadowTex != 0) {
            GLES20.glDeleteTextures(1, new int[]{shadowTex}, 0);
            shadowTex = 0;
        }
        if (shadowDepthRb != 0) {
            GLES20.glDeleteRenderbuffers(1,
                    new int[]{shadowDepthRb}, 0);
            shadowDepthRb = 0;
        }
        shadowSize = 0;
    }

    /* BUILD 9.96 caster sphere cull, widened 9.166
     * (Perf9166.casterVerdict9166): unknown position
     * (no world matrix) draws -- never cull blind;
     * far sphere kept in both toggle states; the
     * sub-texel small cull applies only with shadow
     * culling on. Every tested caster is counted. */
    private boolean casterNear996(DrawableObject obj,
            float cx, float cy, float cz, int mapSize) {
        SLObjectInfo info = obj.getObjInfo();
        float[] world = info != null
                ? info.getWorldMatrix() : null;
        int verdict;
        if (info == null || world == null) {
            verdict = Perf9166.casterVerdict9166(
                    false, false, 0.0f, 0.0f, mapSize);
        } else {
            float dx = world[12] - cx;
            float dy = world[13] - cy;
            float dz = world[14] - cz;
            verdict = Perf9166.casterVerdict9166(
                    Perf9166.enabled9166(), true,
                    dx * dx + dy * dy + dz * dz,
                    info.getObjRadius(), mapSize);
        }
        Perf9166.noteCaster9166(verdict);
        return verdict == Perf9166.SUBMIT9166;
    }

    private void renderShadowMap(RenderContext rc, DrawList drawList,
            boolean ownAvatarHidden, int sceneFbo,
            int[] viewport, float[] ln) {
        int size = rc.shadowMapSize;
        Perf9166.beginShadowFrame9166();
        Perf9167.beginShadowFrame9167();
        ensureShadowResources(size);
        float cx = rc.myAviPosition.getX();
        float cy = rc.myAviPosition.getY();
        float cz = rc.myAviPosition.getZ();
        if (cx == 0.0f && cy == 0.0f && cz == 0.0f) {
            cx = rc.frameCamera.getX();
            cy = rc.frameCamera.getY();
            cz = rc.frameCamera.getZ();
        }
        // toSun in SL world coords (lightnorm: x east,
        // y up, z -north).
        float[][] mats = shadowMatrices(cx, cy, cz,
                ln[0], -ln[2], ln[1], SHADOW_RADIUS, size);
        float[] savedModelView = new float[16];
        rc.modelViewMatrix.getMatrix(savedModelView, 0);
        try {
            /* BUILD 9.96: unbind the shadow texture from
             * unit 5 before rendering into its FBO
             * (feedback loop otherwise). */
            GLES20.glActiveTexture(GLES20.GL_TEXTURE5);
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, 0);
            GLES20.glActiveTexture(GLES20.GL_TEXTURE0);
            GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, shadowFbo);
            GLES20.glViewport(0, 0, size, size);
            GLES20.glClearColor(1.0f, 1.0f, 1.0f, 1.0f);
            GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT
                    | GLES20.GL_DEPTH_BUFFER_BIT);
            GLES20.glEnable(GLES20.GL_DEPTH_TEST);
            GLES20.glDepthFunc(GLES20.GL_LESS);
            GLES20.glDepthMask(true);
            GLES20.glDisable(GLES20.GL_BLEND);
            GLES20.glEnable(GLES20.GL_CULL_FACE);
            GLES20.glEnable(GLES20.GL_POLYGON_OFFSET_FILL);
            GLES20.glPolygonOffset(1.0f, 1.0f);
            rc.modelViewMatrix.glLoadMatrixf(mats[0], 0);
            rc.shadowCasterPass = true;
            rc.setCurPrimProgram(null);
            rc.clearFaceTexture();
            /* BUILD 9.96: cull casters outside the shadow
             * radius (+ object radius) instead of redrawing
             * the whole draw list into the map. */
            if (Perf9131.gcEnabled()) {
                Perf9140.glowLightIterAvoided9140++;
                for (int i = 0;
                        i < drawList.objects.size(); i++) {
                    DrawableObject obj =
                            drawList.objects.get(i);
                    if (casterNear996(obj, cx, cy, cz,
                            size)) {
                        obj.Draw(rc, 1);
                    }
                }
            } else {
                for (DrawableObject obj : drawList.objects) {
                    if (casterNear996(obj, cx, cy, cz,
                            size)) {
                        obj.Draw(rc, 1);
                    }
                }
            }
            rc.setCurPrimProgram(null);
            rc.clearFaceTexture();
            DrawableTerrainPatch.INSTANCE.GLPrepare(rc);
            for (DrawableTerrainPatch patch : drawList.terrain) {
                if (patch.shadowCasterNear(cx, cy, SHADOW_RADIUS)) {
                    Perf9166.noteTerrainCaster9166();
                    patch.GLDraw(rc);
                }
            }
            rc.setCurPrimProgram(null);
            rc.clearFaceTexture();
            float[] wearer = Perf9131.gcEnabled()
                    ? this.wearer9140 : new float[3];
            java.util.Iterator<DrawableAvatar>
                    avIt9140 = Perf9131.gcEnabled()
                    ? null : drawList.avatars.iterator();
            if (avIt9140 == null) {
                Perf9140.glowLightIterAvoided9140++;
            }
            for (int avIdx9140 = 0;
                    avIt9140 == null
                            ? avIdx9140
                                    < drawList.avatars
                                            .size()
                            : avIt9140.hasNext();
                    avIdx9140++) {
                DrawableAvatar avatar = avIt9140 == null
                        ? drawList.avatars.get(avIdx9140)
                        : avIt9140.next();
                boolean hidden = avatar == drawList.myAvatar
                        && ownAvatarHidden;
                if (hidden) {
                    continue;
                }
                if (avatar.getWearerWorldTranslation(
                        rc.myAviPosition, wearer)) {
                    float dx = wearer[0] - cx;
                    float dy = wearer[1] - cy;
                    float dz = wearer[2] - cz;
                    float reach = SHADOW_RADIUS + 8.0f;
                    if (dx * dx + dy * dy + dz * dz
                            > reach * reach) {
                        continue;
                    }
                }
                Perf9166.noteAvatarCaster9166();
                avatar.drawShadowCaster(rc);
            }
        } finally {
            restoreAfterCaster(rc, sceneFbo, viewport,
                    savedModelView);
        }
        System.arraycopy(mats[1], 0, rc.shadowMatrix, 0, 16);
        rc.shadowTexel = 1.0f / size;
        GLES20.glActiveTexture(GLES20.GL_TEXTURE5);
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, shadowTex);
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0);
        rc.shadowEnabledThisFrame = true;
    }

    private void restoreAfterCaster(RenderContext rc, int sceneFbo,
            int[] viewport, float[] savedModelView) {
        rc.shadowCasterPass = false;
        if (savedModelView != null) {
            rc.modelViewMatrix.glLoadMatrixf(savedModelView, 0);
        }
        GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, sceneFbo);
        if (viewport != null && viewport[2] > 0 && viewport[3] > 0) {
            GLES20.glViewport(viewport[0], viewport[1],
                    viewport[2], viewport[3]);
        }
        GLES20.glEnable(GLES20.GL_DEPTH_TEST);
        GLES20.glDepthFunc(GLES20.GL_LESS);
        GLES20.glDepthMask(true);
        GLES20.glDisable(GLES20.GL_POLYGON_OFFSET_FILL);
        GLES20.glPolygonOffset(0.0f, 0.0f);
        GLES20.glDisable(GLES20.GL_BLEND);
        GLES20.glEnable(GLES20.GL_CULL_FACE);
        GLES20.glClearColor(0.1f, 0.1f, 0.5f, 1.0f);
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0);
        /* MVP-cache trap: the caster swapped modelView and
         * left light-MVP uniforms in prim programs; forget
         * the current program + face texture so the scene
         * pass re-stages both. */
        rc.setCurPrimProgram(null);
        rc.clearFaceTexture();
    }
}
