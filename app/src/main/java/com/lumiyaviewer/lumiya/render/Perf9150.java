package com.lumiyaviewer.lumiya.render;

import android.opengl.GLES20;
import android.opengl.GLES30;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.UUID;

/* BUILD 9.150: flicker guards for the three suspects
 * in Nessa's 9.149-dev ElvenMyst scan (textures
 * flickering on objects; carrier NOT convicted --
 * these are bounded guards + discriminating counters,
 * her device verdict settles which, if any, was it).
 *
 * 1) HQ texture churn. The scan showed hqUpgraded
 * 117 -> 1053 in ~6 min with fetch drained and the
 * disk cache under cap: replacement churn, not
 * missing textures. Mechanism in code: a texture
 * whose GL/memory entry was evicted re-requests,
 * the decompress request runs the low-quality phase
 * again and delivers it as an intermediate, so a
 * face that was showing HQ drops to low and then
 * upgrades to HQ a second (third, ...) time -- two
 * visible swaps per cycle. Guard: once a texture
 * has completed HQ this session it never runs the
 * low phase again (skip straight to the HQ decode;
 * first display of a never-HQ texture is untouched,
 * fail-open), and a holder already showing a final
 * texture never replaces it with an intermediate
 * (visible residency pinning at the holder; the
 * existing 10 s recency touch keeps it MRU in the
 * GL cache). A manual texture refresh clears the
 * HQ-done mark, so refresh still shows low-then-HQ
 * progress instead of grey-until-HQ.
 *
 * 2) Occlusion toggling. OcclusionCull is stateless
 * per frame by design (9.126: invisible -> visible
 * must rez next frame), so an object on the
 * coverage boundary flips culled/drawn frame to
 * frame -- a pop each flip (scan: totalCulled
 * 0 -> 6397, last frame 10, 9 occluders). Guard:
 * entry hysteresis only. An object must test
 * culled OCC_ENTRY_FRAMES9150 frames in a row
 * before it is actually skipped; a single drawn
 * verdict (or becoming exempt: picked/worn/HUD/
 * animated/media/glow/...) draws immediately and
 * resets the streak, so invisible -> visible still
 * rezes on the very next frame check and every
 * fail-open doubt path still draws. Steady-state
 * culling is unchanged (proven culling kept, just
 * 2 frames later to engage).
 *
 * 3) Impostor capture GL state. 9.144 capture saved
 * only FBO/clear colour/blend+depth enable. The
 * full-avatar capture draw and the billboard draw
 * between them overwrite texture-unit bindings
 * (units 0-3 material maps, unit 0 billboard),
 * program, blend/depth/cull state, buffers/VAO --
 * and the staged-material cache can then skip a
 * rebind it believes is still in place, sampling
 * whatever the capture left bound (wrong texture
 * on blended-pass objects after the avatar pass).
 * Guard: full save/restore around capture AND
 * billboard (texture units 0-7 + active unit,
 * program, viewport, scissor, blend func/equation/
 * colour, depth func/mask/clear, cull, colour
 * mask, FBO/renderbuffer, array/element buffers,
 * VAO on GL30, attrib enables, polygon offset,
 * stencil enable/mask) plus explicit invalidation
 * of the staged-material/shader state caches and
 * face-texture bookkeeping. Capture cadence, alpha,
 * single buffer and the 9.144 flat depth-writing
 * billboard are NOT changed -- state restore only;
 * the 9.145-9.148 per-pixel-depth/alpha/double-
 * buffer work stays reverted. */
public final class Perf9150 {
    private Perf9150() {
    }

    /* ---- 1) HQ residency ---- */
    public static final int HQ_DONE_CAP9150 = 8192;
    private static final LinkedHashSet<UUID> HQ_DONE9150 =
            new LinkedHashSet<>();

    public static volatile long hqUpgrades9150;
    public static volatile long repeatHqSuppressed9150;
    public static volatile long downgradeSuppressed9150;
    public static volatile long finalReuploads9150;
    public static volatile long lowDelivered9150;

    public static boolean hqAlreadyDone9150(UUID uuid) {
        if (uuid == null) return false;
        synchronized (HQ_DONE9150) {
            return HQ_DONE9150.contains(uuid);
        }
    }

    /* Pure verdict: may this request run the low
     * phase? Only if every pre-9.150 condition holds
     * AND HQ has not already completed this session. */
    public static boolean mayRunLowPhase9150(
            boolean lowPhaseEligible, boolean hqDone) {
        return lowPhaseEligible && !hqDone;
    }

    public static void noteHqDone9150(UUID uuid) {
        if (uuid == null) return;
        synchronized (HQ_DONE9150) {
            HQ_DONE9150.remove(uuid);
            HQ_DONE9150.add(uuid);
            while (HQ_DONE9150.size() > HQ_DONE_CAP9150) {
                Iterator<UUID> it =
                        HQ_DONE9150.iterator();
                it.next();
                it.remove();
            }
        }
    }

    /* Low intermediate -> HQ completion landed. */
    public static void noteHqUpgrade9150(UUID uuid) {
        hqUpgrades9150++;
        noteHqDone9150(uuid);
    }

    /* A request that would have run low->HQ again
     * was sent straight to HQ instead. */
    public static void noteRepeatHqSuppressed9150() {
        repeatHqSuppressed9150++;
    }

    public static void noteLowDelivered9150() {
        lowDelivered9150++;
    }

    /* Holder kept its final texture instead of
     * swapping down to an intermediate. */
    public static void noteDowngradeSuppressed9150() {
        downgradeSuppressed9150++;
    }

    /* A final texture replaced a final texture at a
     * holder (unload/re-upload made visible). */
    public static void noteFinalReupload9150() {
        finalReuploads9150++;
    }

    /* Manual refresh: the texture is being replaced
     * on purpose; low-then-HQ progress is wanted. */
    public static void clearHqDone9150(UUID uuid) {
        if (uuid == null) return;
        synchronized (HQ_DONE9150) {
            HQ_DONE9150.remove(uuid);
        }
    }

    public static void clearAllHqDone9150() {
        synchronized (HQ_DONE9150) {
            HQ_DONE9150.clear();
        }
    }

    public static int hqDoneSize9150() {
        synchronized (HQ_DONE9150) {
            return HQ_DONE9150.size();
        }
    }

    /* Pure holder verdict: suppress an intermediate
     * landing when a final is already showing for
     * the same refresh epoch. A different epoch
     * (manual refresh in flight) lets it land. */
    public static boolean suppressDowngrade9150(
            boolean hasLoaded, boolean loadedIntermediate,
            boolean landingIntermediate,
            boolean sameEpoch) {
        return hasLoaded && !loadedIntermediate
                && landingIntermediate && sameEpoch;
    }

    /* ---- 2) Occlusion entry hysteresis ---- */
    public static final int OCC_ENTRY_FRAMES9150 = 3;

    public static volatile long occTransitions9150;
    public static volatile long occHeldDrawn9150;
    public static volatile long occRawCulled9150;

    /* Packed per-object state: bit0 = actually
     * culled, bits1.. = consecutive raw-culled
     * streak (capped). Pure; rig-tested. */
    public static int nextOcclusionState9150(
            int packed, boolean rawCulled,
            boolean exempt) {
        if (exempt || !rawCulled) {
            return 0;
        }
        int streak = Math.min(OCC_ENTRY_FRAMES9150,
                (packed >>> 1) + 1);
        boolean culled =
                streak >= OCC_ENTRY_FRAMES9150;
        return (streak << 1) | (culled ? 1 : 0);
    }

    public static boolean occlusionCulled9150(
            int packed) {
        return (packed & 1) != 0;
    }

    /* Count one object's frame verdict. */
    public static void noteOcclusion9150(
            int prevPacked, int nextPacked,
            boolean rawCulled) {
        if (rawCulled) {
            occRawCulled9150++;
            if (!occlusionCulled9150(nextPacked)) {
                occHeldDrawn9150++;
            }
        }
        if (occlusionCulled9150(prevPacked)
                != occlusionCulled9150(nextPacked)) {
            occTransitions9150++;
        }
    }

    /* ---- 3) Impostor GL state save/restore ---- */
    public static final int TEX_UNITS9150 = 8;
    public static volatile long glStateSaves9150;
    public static volatile long glStateRestores9150;

    public static final class GlState9150 {
        final int[] viewport = new int[4];
        final int[] scissorBox = new int[4];
        final int[] colorMask = new int[4];
        final int[] texBinding =
                new int[TEX_UNITS9150];
        final int[] attribEnabled = new int[16];
        final float[] clearColor = new float[4];
        final float[] blendColor = new float[4];
        final float[] polygonOffset = new float[2];
        final int[] one = new int[1];
        final float[] oneF = new float[1];
        int activeTexture;
        int program;
        int fbo;
        int renderbuffer;
        int arrayBuffer;
        int elementBuffer;
        int vao;
        int blendSrcRgb;
        int blendDstRgb;
        int blendSrcAlpha;
        int blendDstAlpha;
        int blendEqRgb;
        int blendEqAlpha;
        int depthFunc;
        int cullMode;
        int frontFace;
        int stencilMask;
        float clearDepth;
        boolean blend;
        boolean depthTest;
        boolean depthMask;
        boolean cull;
        boolean scissor;
        boolean stencil;
        boolean polygonOffsetFill;
        boolean hasGL30;
        boolean full9150 = true;
        int attribCount;
    }

    private static final ThreadLocal<GlState9150>
            GL_STATE9150 = new ThreadLocal<>();

    private static int getInt9150(GlState9150 s,
            int pname) {
        GLES20.glGetIntegerv(pname, s.one, 0);
        return s.one[0];
    }

    /* Save every piece of GL state the impostor
     * capture/billboard can disturb. Render thread
     * only; scratch reused, no per-capture alloc. */
    public static GlState9150 saveGlState9150(
            boolean hasGL30) {
        return saveGlState9150(hasGL30, true);
    }

    /* full=false: billboard subset (program, unit 0
     * binding + active unit, buffers/VAO, attrib
     * enables, blend/depth/cull enables, depth
     * mask) -- everything the quad draw disturbs,
     * at a fraction of the glGet cost, since the
     * billboard runs every frame per impostor and
     * glGet can stall the pipeline. Capture keeps
     * the full save. */
    public static GlState9150 saveGlState9150(
            boolean hasGL30, boolean full) {
        GlState9150 s = GL_STATE9150.get();
        if (s == null) {
            s = new GlState9150();
            GL_STATE9150.set(s);
        }
        s.hasGL30 = hasGL30;
        s.full9150 = full;
        if (!full) {
            s.activeTexture = getInt9150(s,
                    GLES20.GL_ACTIVE_TEXTURE);
            GLES20.glActiveTexture(GLES20.GL_TEXTURE0);
            s.texBinding[0] = getInt9150(s,
                    GLES20.GL_TEXTURE_BINDING_2D);
            GLES20.glActiveTexture(s.activeTexture);
            s.program = getInt9150(s,
                    GLES20.GL_CURRENT_PROGRAM);
            s.arrayBuffer = getInt9150(s,
                    GLES20.GL_ARRAY_BUFFER_BINDING);
            s.elementBuffer = getInt9150(s,
                    GLES20.GL_ELEMENT_ARRAY_BUFFER_BINDING);
            s.vao = hasGL30
                    ? getInt9150(s, 0x85B5) : 0;
            s.blend = GLES20.glIsEnabled(
                    GLES20.GL_BLEND);
            s.depthTest = GLES20.glIsEnabled(
                    GLES20.GL_DEPTH_TEST);
            s.cull = GLES20.glIsEnabled(
                    GLES20.GL_CULL_FACE);
            GLES20.glGetBooleanv(
                    GLES20.GL_DEPTH_WRITEMASK,
                    boolScratch9150, 0);
            s.depthMask = boolScratch9150[0];
            s.attribCount = Math.min(16, getInt9150(s,
                    GLES20.GL_MAX_VERTEX_ATTRIBS));
            for (int i = 0; i < s.attribCount; i++) {
                GLES20.glGetVertexAttribiv(i,
                        GLES20
                            .GL_VERTEX_ATTRIB_ARRAY_ENABLED,
                        s.attribEnabled, i);
            }
            glStateSaves9150++;
            return s;
        }
        GLES20.glGetIntegerv(GLES20.GL_VIEWPORT,
                s.viewport, 0);
        GLES20.glGetIntegerv(GLES20.GL_SCISSOR_BOX,
                s.scissorBox, 0);
        GLES20.glGetBooleanv(GLES20.GL_COLOR_WRITEMASK,
                boolScratch9150, 0);
        for (int i = 0; i < 4; i++) {
            s.colorMask[i] = boolScratch9150[i] ? 1 : 0;
        }
        GLES20.glGetFloatv(GLES20.GL_COLOR_CLEAR_VALUE,
                s.clearColor, 0);
        GLES20.glGetFloatv(GLES20.GL_BLEND_COLOR,
                s.blendColor, 0);
        GLES20.glGetFloatv(GLES20.GL_POLYGON_OFFSET_FACTOR,
                s.polygonOffset, 0);
        GLES20.glGetFloatv(GLES20.GL_POLYGON_OFFSET_UNITS,
                s.polygonOffset, 1);
        GLES20.glGetFloatv(GLES20.GL_DEPTH_CLEAR_VALUE,
                s.oneF, 0);
        s.clearDepth = s.oneF[0];
        s.activeTexture =
                getInt9150(s, GLES20.GL_ACTIVE_TEXTURE);
        for (int u = 0; u < TEX_UNITS9150; u++) {
            GLES20.glActiveTexture(
                    GLES20.GL_TEXTURE0 + u);
            s.texBinding[u] = getInt9150(s,
                    GLES20.GL_TEXTURE_BINDING_2D);
        }
        GLES20.glActiveTexture(s.activeTexture);
        s.program =
                getInt9150(s, GLES20.GL_CURRENT_PROGRAM);
        s.fbo = getInt9150(s,
                GLES20.GL_FRAMEBUFFER_BINDING);
        s.renderbuffer = getInt9150(s,
                GLES20.GL_RENDERBUFFER_BINDING);
        s.arrayBuffer = getInt9150(s,
                GLES20.GL_ARRAY_BUFFER_BINDING);
        s.elementBuffer = getInt9150(s,
                GLES20.GL_ELEMENT_ARRAY_BUFFER_BINDING);
        s.vao = hasGL30
                ? getInt9150(s, 0x85B5 /* VAO binding */)
                : 0;
        s.blendSrcRgb =
                getInt9150(s, GLES20.GL_BLEND_SRC_RGB);
        s.blendDstRgb =
                getInt9150(s, GLES20.GL_BLEND_DST_RGB);
        s.blendSrcAlpha =
                getInt9150(s, GLES20.GL_BLEND_SRC_ALPHA);
        s.blendDstAlpha =
                getInt9150(s, GLES20.GL_BLEND_DST_ALPHA);
        s.blendEqRgb = getInt9150(s,
                GLES20.GL_BLEND_EQUATION_RGB);
        s.blendEqAlpha = getInt9150(s,
                GLES20.GL_BLEND_EQUATION_ALPHA);
        s.depthFunc =
                getInt9150(s, GLES20.GL_DEPTH_FUNC);
        s.cullMode =
                getInt9150(s, GLES20.GL_CULL_FACE_MODE);
        s.frontFace =
                getInt9150(s, GLES20.GL_FRONT_FACE);
        s.stencilMask = getInt9150(s,
                GLES20.GL_STENCIL_WRITEMASK);
        s.blend = GLES20.glIsEnabled(GLES20.GL_BLEND);
        s.depthTest =
                GLES20.glIsEnabled(GLES20.GL_DEPTH_TEST);
        s.cull =
                GLES20.glIsEnabled(GLES20.GL_CULL_FACE);
        s.scissor =
                GLES20.glIsEnabled(GLES20.GL_SCISSOR_TEST);
        s.stencil =
                GLES20.glIsEnabled(GLES20.GL_STENCIL_TEST);
        s.polygonOffsetFill = GLES20.glIsEnabled(
                GLES20.GL_POLYGON_OFFSET_FILL);
        GLES20.glGetBooleanv(GLES20.GL_DEPTH_WRITEMASK,
                boolScratch9150, 0);
        s.depthMask = boolScratch9150[0];
        s.attribCount = Math.min(16, getInt9150(s,
                GLES20.GL_MAX_VERTEX_ATTRIBS));
        for (int i = 0; i < s.attribCount; i++) {
            GLES20.glGetVertexAttribiv(i,
                    GLES20.GL_VERTEX_ATTRIB_ARRAY_ENABLED,
                    s.attribEnabled, i);
        }
        glStateSaves9150++;
        return s;
    }

    private static final boolean[] boolScratch9150 =
            new boolean[4];

    /* Restore exactly what saveGlState9150 read,
     * then invalidate the CPU-side state caches so
     * no later draw skips a bind on the assumption
     * capture/billboard left it in place. */
    public static void restoreGlState9150(
            RenderContext rc, GlState9150 s) {
        if (s == null) return;
        /* Attrib enables first: on GL30 they are VAO
         * state, so this edits the capture VAO and
         * the restored VAO below brings back the
         * caller's enables untouched. */
        for (int i = 0; i < s.attribCount; i++) {
            if (s.attribEnabled[i] != 0) {
                GLES20.glEnableVertexAttribArray(i);
            } else {
                GLES20.glDisableVertexAttribArray(i);
            }
        }
        if (s.hasGL30) {
            GLES30.glBindVertexArray(s.vao);
        }
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER,
                s.arrayBuffer);
        GLES20.glBindBuffer(
                GLES20.GL_ELEMENT_ARRAY_BUFFER,
                s.elementBuffer);
        if (!s.full9150) {
            GLES20.glActiveTexture(GLES20.GL_TEXTURE0);
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D,
                    s.texBinding[0]);
            GLES20.glActiveTexture(s.activeTexture);
            GLES20.glUseProgram(s.program);
            setEnabled9150(GLES20.GL_BLEND, s.blend);
            setEnabled9150(GLES20.GL_DEPTH_TEST,
                    s.depthTest);
            GLES20.glDepthMask(s.depthMask);
            setEnabled9150(GLES20.GL_CULL_FACE, s.cull);
            if (rc != null) {
                rc.stagedMaterialCache.invalidate();
                rc.shaderStateCache9131.invalidate();
                rc.setCurPrimProgram(null);
                rc.clearFaceTexture();
                rc.currentRiggedMeshProgram = null;
            }
            glStateRestores9150++;
            return;
        }
        for (int u = 0; u < TEX_UNITS9150; u++) {
            GLES20.glActiveTexture(
                    GLES20.GL_TEXTURE0 + u);
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D,
                    s.texBinding[u]);
        }
        GLES20.glActiveTexture(s.activeTexture);
        GLES20.glUseProgram(s.program);
        GLES20.glBindFramebuffer(
                GLES20.GL_FRAMEBUFFER, s.fbo);
        GLES20.glBindRenderbuffer(
                GLES20.GL_RENDERBUFFER, s.renderbuffer);
        GLES20.glViewport(s.viewport[0], s.viewport[1],
                s.viewport[2], s.viewport[3]);
        GLES20.glScissor(s.scissorBox[0],
                s.scissorBox[1], s.scissorBox[2],
                s.scissorBox[3]);
        setEnabled9150(GLES20.GL_SCISSOR_TEST, s.scissor);
        setEnabled9150(GLES20.GL_BLEND, s.blend);
        GLES20.glBlendFuncSeparate(s.blendSrcRgb,
                s.blendDstRgb, s.blendSrcAlpha,
                s.blendDstAlpha);
        GLES20.glBlendEquationSeparate(s.blendEqRgb,
                s.blendEqAlpha);
        GLES20.glBlendColor(s.blendColor[0],
                s.blendColor[1], s.blendColor[2],
                s.blendColor[3]);
        setEnabled9150(GLES20.GL_DEPTH_TEST, s.depthTest);
        GLES20.glDepthFunc(s.depthFunc);
        GLES20.glDepthMask(s.depthMask);
        GLES20.glClearDepthf(s.clearDepth);
        setEnabled9150(GLES20.GL_CULL_FACE, s.cull);
        GLES20.glCullFace(s.cullMode);
        GLES20.glFrontFace(s.frontFace);
        GLES20.glColorMask(s.colorMask[0] != 0,
                s.colorMask[1] != 0,
                s.colorMask[2] != 0,
                s.colorMask[3] != 0);
        GLES20.glClearColor(s.clearColor[0],
                s.clearColor[1], s.clearColor[2],
                s.clearColor[3]);
        setEnabled9150(GLES20.GL_STENCIL_TEST, s.stencil);
        GLES20.glStencilMask(s.stencilMask);
        setEnabled9150(GLES20.GL_POLYGON_OFFSET_FILL,
                s.polygonOffsetFill);
        GLES20.glPolygonOffset(s.polygonOffset[0],
                s.polygonOffset[1]);
        if (rc != null) {
            rc.stagedMaterialCache.invalidate();
            rc.shaderStateCache9131.invalidate();
            rc.setCurPrimProgram(null);
            rc.clearFaceTexture();
            rc.currentRiggedMeshProgram = null;
        }
        glStateRestores9150++;
    }

    private static void setEnabled9150(int cap,
            boolean enabled) {
        if (enabled) {
            GLES20.glEnable(cap);
        } else {
            GLES20.glDisable(cap);
        }
    }

    /* ---- 4) Stall / keepalive / capture cost ----
     * BUILD 9.150 additions (Nessa: 5 min crowded
     * -> 2 FPS and kicked from online status; no
     * FPS boost with impostors on). Carrier not
     * convicted: network threads are separate from
     * render, but the StartPingCheck reply queued
     * FIFO behind an unbounded circuit message
     * queue, and close impostors recaptured full
     * avatars every 2 frames (budget 2/frame) at
     * 19 FPS -- up to 2 full FBO draws + mipmap
     * generation per frame, negating much of the
     * impostor saving while skeleton compose still
     * ran at 16 ms. Guards below bound both. */
    public static volatile long lastFrameIntervalMs9150;
    public static volatile long maxFrameIntervalMs9150;
    public static volatile long maxRenderMs9150;
    public static volatile long framesOver100Ms9150;
    public static volatile long framesOver500Ms9150;
    public static volatile long pingBypass9150;
    public static volatile long pingQueueDepthMax9150;
    public static volatile long circuitQueueDepthMax9150;
    public static volatile long captureMsTotal9150;
    public static volatile long captureMsMax9150;
    public static volatile long capturesTimed9150;
    public static volatile long captureDeferredMs9150;
    public static volatile int lastPeriodFloor9150;

    public static void noteFrame9150(int intervalUs,
            int renderUs) {
        long intervalMs = intervalUs / 1000L;
        long renderMs = renderUs / 1000L;
        if (intervalMs > 0L) {
            lastFrameIntervalMs9150 = intervalMs;
            if (intervalMs > maxFrameIntervalMs9150) {
                maxFrameIntervalMs9150 = intervalMs;
            }
            if (intervalMs > 100L) framesOver100Ms9150++;
            if (intervalMs > 500L) framesOver500Ms9150++;
        }
        if (renderMs > maxRenderMs9150) {
            maxRenderMs9150 = renderMs;
        }
    }

    public static void notePingBypass9150(int depth) {
        pingBypass9150++;
        if (depth > pingQueueDepthMax9150) {
            pingQueueDepthMax9150 = depth;
        }
        noteCircuitQueueDepth9150(depth);
    }

    public static void noteCircuitQueueDepth9150(
            int depth) {
        if (depth > circuitQueueDepthMax9150) {
            circuitQueueDepthMax9150 = depth;
        }
    }

    /* Capture period floor by frame interval.
     * Healthy FPS: no floor (9.143 close smoothness
     * exactly). As frame time grows the floor
     * grades to Firestorm's 32-frame far cadence;
     * thermal shed >= 2 floors at 16. Pure. */
    public static int capturePeriodFloor9150(
            long frameIntervalMs, int thermalShed) {
        int floor;
        if (frameIntervalMs <= 20L) floor = 1;
        else if (frameIntervalMs <= 33L) floor = 4;
        else if (frameIntervalMs <= 50L) floor = 8;
        else if (frameIntervalMs <= 100L) floor = 16;
        else floor = 32;
        if (thermalShed >= 2) {
            floor = Math.max(floor, 16);
        }
        return floor;
    }

    public static int effectivePeriod9150(int basePeriod,
            long frameIntervalMs, int thermalShed) {
        int floor = capturePeriodFloor9150(
                frameIntervalMs, thermalShed);
        lastPeriodFloor9150 = floor;
        return Math.max(Math.max(1, basePeriod), floor);
    }

    /* Per-frame capture time budget: recaptures
     * defer (existing clothed snapshot keeps
     * showing) once this frame has already spent
     * CAPTURE_BUDGET_MS9150 capturing. First
     * captures never defer (caller bypass). */
    public static final long CAPTURE_BUDGET_MS9150 = 4L;
    private static long captureBudgetFrame9150 =
            Long.MIN_VALUE;
    private static long captureFrameNs9150;

    public static boolean tryAcquireCaptureMs9150(
            long frame) {
        if (frame != captureBudgetFrame9150) {
            captureBudgetFrame9150 = frame;
            captureFrameNs9150 = 0L;
        }
        if (captureFrameNs9150
                >= CAPTURE_BUDGET_MS9150 * 1_000_000L) {
            captureDeferredMs9150++;
            return false;
        }
        return true;
    }

    public static void noteCaptureMs9150(long frame,
            long ns) {
        if (frame != captureBudgetFrame9150) {
            captureBudgetFrame9150 = frame;
            captureFrameNs9150 = 0L;
        }
        captureFrameNs9150 += Math.max(0L, ns);
        long ms = Math.max(0L, ns) / 1_000_000L;
        captureMsTotal9150 += ms;
        if (ms > captureMsMax9150) {
            captureMsMax9150 = ms;
        }
        capturesTimed9150++;
    }

    public static long totalEvents9150() {
        return hqUpgrades9150
                + repeatHqSuppressed9150
                + downgradeSuppressed9150
                + finalReuploads9150
                + occTransitions9150
                + occHeldDrawn9150
                + glStateRestores9150;
    }

    public static String summary9150() {
        return "flicker9150 hqDone=" + hqDoneSize9150()
                + " hqUpgrades=" + hqUpgrades9150
                + " repeatHqSuppressed="
                + repeatHqSuppressed9150
                + " lowDelivered=" + lowDelivered9150
                + " downgradeSuppressed="
                + downgradeSuppressed9150
                + " finalReuploads=" + finalReuploads9150
                + " occRawCulled=" + occRawCulled9150
                + " occHeldDrawn=" + occHeldDrawn9150
                + " occTransitions=" + occTransitions9150
                + " occEntryFrames="
                + OCC_ENTRY_FRAMES9150
                + " glStateSaves=" + glStateSaves9150
                + " glStateRestores=" + glStateRestores9150
                + " frameIntervalMs="
                + lastFrameIntervalMs9150
                + " maxFrameIntervalMs="
                + maxFrameIntervalMs9150
                + " maxRenderMs=" + maxRenderMs9150
                + " framesOver100Ms=" + framesOver100Ms9150
                + " framesOver500Ms=" + framesOver500Ms9150
                + " pingBypass=" + pingBypass9150
                + " pingQueueDepthMax="
                + pingQueueDepthMax9150
                + " circuitQueueDepthMax="
                + circuitQueueDepthMax9150
                + " captureMsTotal=" + captureMsTotal9150
                + " captureMsMax=" + captureMsMax9150
                + " capturesTimed=" + capturesTimed9150
                + " captureDeferredMs="
                + captureDeferredMs9150
                + " periodFloor=" + lastPeriodFloor9150;
    }

    public static void resetForTest9150() {
        clearAllHqDone9150();
        hqUpgrades9150 = 0L;
        repeatHqSuppressed9150 = 0L;
        downgradeSuppressed9150 = 0L;
        finalReuploads9150 = 0L;
        lowDelivered9150 = 0L;
        occTransitions9150 = 0L;
        occHeldDrawn9150 = 0L;
        occRawCulled9150 = 0L;
        glStateSaves9150 = 0L;
        glStateRestores9150 = 0L;
        lastFrameIntervalMs9150 = 0L;
        maxFrameIntervalMs9150 = 0L;
        maxRenderMs9150 = 0L;
        framesOver100Ms9150 = 0L;
        framesOver500Ms9150 = 0L;
        pingBypass9150 = 0L;
        pingQueueDepthMax9150 = 0L;
        circuitQueueDepthMax9150 = 0L;
        captureMsTotal9150 = 0L;
        captureMsMax9150 = 0L;
        capturesTimed9150 = 0L;
        captureDeferredMs9150 = 0L;
        lastPeriodFloor9150 = 0;
        captureBudgetFrame9150 = Long.MIN_VALUE;
        captureFrameNs9150 = 0L;
    }
}
