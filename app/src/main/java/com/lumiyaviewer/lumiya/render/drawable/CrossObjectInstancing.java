package com.lumiyaviewer.lumiya.render.drawable;

import android.opengl.GLES20;
import android.opengl.GLES30;
import com.lumiyaviewer.lumiya.GlobalOptions;
import com.lumiyaviewer.lumiya.render.DrawableObject;
import com.lumiyaviewer.lumiya.render.RenderContext;
import com.lumiyaviewer.lumiya.render.shaders.InstancedPrimProgram;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectInfo;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;

/* BUILD 9.129: cross-object instancing, extending
 * the 9.125 intra-prim batching across objects.
 *
 * Grouping key is DrawablePrim identity: the prim
 * cache keys on (PrimDrawParams, LOD tier), so
 * objects sharing a DrawablePrim have identical
 * geometry, face colours/glow/fullbright, textures,
 * UV matrices and material state by construction;
 * only world matrix + scale differ, which ride
 * per-instance attributes (prim_instanced.vsh =
 * prim.vsh with those two uniforms as attributes).
 * Different prims with merely similar state never
 * group -- a deliberate safe subset.
 *
 * Scope: normal-view pass 1 (opaque/masked) only,
 * GL30 tier only. The GL20 tier has no instanced
 * entry points in the GLES20 API
 * (glDrawElementsInstanced / glVertexAttribDivisor
 * are ES3), so GL20 and basic ES1 keep the exact
 * 9.128 submission. Glow-source, shadow-caster,
 * blended, HUD/highlight (9.29 fence) and VR eye
 * passes never reach this code. Exclusions
 * (rigged/LaraX/true animesh/animated linksets,
 * flexi, TextureAnim, media, glow, material/PBR,
 * picked, worn attachments, hover, particles) are
 * DrawableObject.instanceCandidate +
 * DrawablePrim.instanceStaticCandidate, and every
 * group re-verifies per-frame face classification
 * before submission; any disagreement or failure
 * falls back to the per-object draw -- never
 * invisible. Toggle OFF (gl_cross_object_instancing)
 * is the exact 9.128 submission; the spatial fix
 * is controlled separately.
 *
 * Render-thread confined scratch; counters rotate
 * in beginFrame beside DrawBatching/OcclusionCull.
 * Draws saved counts submission units: a group of
 * N instances over U units submits U instanced
 * draws instead of N*U per-object unit draws. */
public final class CrossObjectInstancing {
    public static final int FLOATS_PER_INSTANCE = 20;

    private static long frameGroups;
    private static long frameInstances;
    private static long frameDraws;
    private static long frameSaved;
    private static long frameFallbacks;
    public static volatile long lastGroups;
    public static volatile long lastInstances;
    public static volatile long lastDraws;
    public static volatile long lastSaved;
    public static volatile long lastFallbacks;
    public static volatile long totalGroups;
    public static volatile long totalInstances;
    public static volatile long totalDraws;
    public static volatile long totalSaved;
    public static volatile long totalFallbacks;

    /* BUILD 9.133 allocation hunt: groups were
     * ArrayList<Integer> -- a list + backing array
     * per distinct candidate prim and a boxed
     * Integer per candidate index, every frame.
     * Primitive IntList9133 either way (insertion
     * order identical; this part is an ungated
     * order-identical conversion, so toggle OFF
     * is behaviour-identical but not allocation-
     * identical here); ON additionally pools the
     * lists and reuses the drawn-flag scratch. */
    private static final IdentityHashMap<DrawablePrim,
            com.lumiyaviewer.lumiya.utils.IntList9133>
            GROUPS = new IdentityHashMap<>();
    private static final ArrayList<
            com.lumiyaviewer.lumiya.utils.IntList9133>
            GROUP_POOL9133 = new ArrayList<>();
    private static boolean[] drawnScratch9133;
    private static float[] instanceData = new float[0];
    private static FloatBuffer instanceBuffer;
    private static int instanceBufferId;
    private static RenderContext instanceBufferContext;

    private CrossObjectInstancing() {
    }

    public static void beginFrame() {
        lastGroups = frameGroups;
        lastInstances = frameInstances;
        lastDraws = frameDraws;
        lastSaved = frameSaved;
        lastFallbacks = frameFallbacks;
        frameGroups = 0L;
        frameInstances = 0L;
        frameDraws = 0L;
        frameSaved = 0L;
        frameFallbacks = 0L;
    }

    public static boolean enabled() {
        try {
            return GlobalOptions.INSTANCE.getInstance()
                    .crossObjectInstancingEnabled;
        } catch (Throwable t) {
            return true;
        }
    }

    /* Pure pass gate (rig-tested): instancing only
     * in the normal-view opaque pass on the GL30
     * tier with the program compiled, never in
     * glow/shadow source passes. */
    public static boolean passEligible(boolean enabled,
            boolean hasGL30, boolean programPresent,
            boolean glowSourcePass,
            boolean shadowCasterPass) {
        return enabled && hasGL30 && programPresent
                && !glowSourcePass && !shadowCasterPass;
    }

    /* Pure draws-saved arithmetic (rig-tested). */
    public static long drawsSaved(int instances,
            int units) {
        if (instances < 2 || units <= 0) {
            return 0L;
        }
        return (long) (instances - 1) * units;
    }

    /* Submit every repeat group in this frame's
     * opaque order as instanced draws. Returns the
     * per-index drawn flags (renderPasses already
     * set to 1 for drawn indices -- eligibility
     * requires every face pass-1 only), or null
     * when nothing was instanced and the caller
     * runs the exact 9.128 loop. Occlusion-culled
     * indices are excluded before grouping, so a
     * group can shrink to a singleton and draw
     * normally. Groups already submitted stay
     * drawn if a later group fails; the rest fall
     * back per-object. */
    public static boolean[] drawPass1(
            RenderContext rc,
            List<DrawableObject> objects,
            int[] opaqueOrder,
            boolean[] occlusionCulled,
            int[] renderPasses,
            SLObjectInfo pickedObject) {
        InstancedPrimProgram prog =
                rc.getInstancedPrimProgram();
        if (!passEligible(enabled(), rc.getHasGL30(),
                prog != null, rc.glowSourcePass,
                rc.shadowCasterPass)
                || objects == null || opaqueOrder == null
                || renderPasses == null) {
            return null;
        }
        final boolean gc9133 = com.lumiyaviewer.lumiya
                .render.Perf9131.gcEnabled();
        GROUPS.clear();
        for (int idx : opaqueOrder) {
            if (idx < 0 || idx >= objects.size()
                    || (occlusionCulled != null
                            && idx < occlusionCulled.length
                            && occlusionCulled[idx])) {
                continue;
            }
            DrawableObject obj = objects.get(idx);
            if (obj == null
                    || !obj.instanceCandidate(
                            pickedObject)) {
                continue;
            }
            /* BUILD 9.161: far-proxy candidates draw
             * merged per-object, not instanced full. */
            if (obj.farProxyWould9161(rc)) {
                continue;
            }
            DrawablePrim prim = obj.getDrawablePrim();
            com.lumiyaviewer.lumiya.utils.IntList9133
                    group = GROUPS.get(prim);
            if (group == null) {
                if (gc9133 && !GROUP_POOL9133.isEmpty()) {
                    group = GROUP_POOL9133.remove(
                            GROUP_POOL9133.size() - 1);
                    group.clear();
                    com.lumiyaviewer.lumiya.render
                            .Perf9133
                            .instanceListsPooled++;
                } else {
                    group = new com.lumiyaviewer.lumiya
                            .utils.IntList9133();
                }
                GROUPS.put(prim, group);
            }
            group.add(idx);
            if (gc9133) {
                com.lumiyaviewer.lumiya.render.Perf9133
                        .instanceBoxingAvoided++;
            }
        }
        boolean[] drawn = null;
        boolean programStaged = false;
        try {
            for (java.util.Map.Entry<DrawablePrim,
                    com.lumiyaviewer.lumiya.utils
                            .IntList9133> entry
                    : GROUPS.entrySet()) {
                com.lumiyaviewer.lumiya.utils
                        .IntList9133 group =
                        entry.getValue();
                if (group.size() < 2) {
                    continue;
                }
                DrawablePrim prim = entry.getKey();
                int units = prim.instanceUnitCount();
                if (units <= 0
                        || !prim.verifyInstanceFrame()) {
                    frameFallbacks++;
                    totalFallbacks++;
                    continue;
                }
                int count = group.size();
                ensureInstanceCapacity(count);
                for (int k = 0; k < count; k++) {
                    objects.get(group.get(k))
                            .packInstanceData(
                                    instanceData,
                                    k * FLOATS_PER_INSTANCE);
                }
                if (!programStaged) {
                    rc.setCurPrimProgram(prog);
                    GLES20.glUseProgram(prog.getHandle());
                    rc.glModelApplyMatrix(prog.uMVPMatrix);
                    programStaged = true;
                }
                uploadInstances(rc, count);
                for (int unit = 0; unit < units; unit++) {
                    prim.drawInstancedUnit(rc, unit,
                            instanceBufferId, count);
                }
                if (drawn == null) {
                    if (gc9133) {
                        if (drawnScratch9133 == null
                                || drawnScratch9133.length
                                        < objects.size()) {
                            drawnScratch9133 =
                                    new boolean[Math.max(
                                            objects.size(),
                                            1024)];
                        } else {
                            com.lumiyaviewer.lumiya
                                    .render.Perf9133
                                    .drawnScratchReused++;
                        }
                        java.util.Arrays.fill(
                                drawnScratch9133, 0,
                                objects.size(), false);
                        drawn = drawnScratch9133;
                    } else {
                        drawn = new boolean[
                                objects.size()];
                    }
                }
                for (int gi9133 = 0;
                        gi9133 < group.size();
                        gi9133++) {
                    int idx = group.get(gi9133);
                    drawn[idx] = true;
                    renderPasses[idx] = 1;
                }
                /* BUILD 9.164: prove wide engagement. */
                if (prim.hasMaterialFace9164()
                        || prim.hasGlowFace()
                        || prim.vertexCount9164() > 65536) {
                    com.lumiyaviewer.lumiya.render
                            .Perf9164.instWideGroups9164++;
                    com.lumiyaviewer.lumiya.render
                            .Perf9164
                            .instWideInstances9164 += count;
                }
                frameGroups++;
                frameInstances += count;
                frameDraws += units;
                frameSaved += drawsSaved(count, units);
                totalGroups++;
                totalInstances += count;
                totalDraws += units;
                totalSaved += drawsSaved(count, units);
            }
        } catch (Throwable t) {
            /* Whatever already submitted stays drawn;
             * everything else falls back to the
             * per-object loop. Never invisible. */
            frameFallbacks++;
            totalFallbacks++;
        } finally {
            if (gc9133) {
                for (com.lumiyaviewer.lumiya.utils
                        .IntList9133 group
                        : GROUPS.values()) {
                    group.clear();
                    GROUP_POOL9133.add(group);
                }
            }
            GROUPS.clear();
            if (programStaged) {
                /* Next normal prim restages program,
                 * matrices and face texture exactly. */
                rc.setCurPrimProgram(null);
                rc.clearFaceTexture();
                GLES30.glBindVertexArray(0);
            }
        }
        return drawn;
    }

    private static void ensureInstanceCapacity(
            int instances) {
        int floats = instances * FLOATS_PER_INSTANCE;
        if (instanceData.length < floats) {
            instanceData = new float[floats];
        }
        if (instanceBuffer == null
                || instanceBuffer.capacity() < floats) {
            ByteBuffer bytes = ByteBuffer.allocateDirect(
                    Math.max(floats, 1024) * 4);
            bytes.order(ByteOrder.nativeOrder());
            instanceBuffer = bytes.asFloatBuffer();
        }
    }

    private static void uploadInstances(
            RenderContext rc, int instances) {
        if (instanceBufferContext != rc
                || instanceBufferId == 0) {
            int[] ids = new int[1];
            GLES30.glGenBuffers(1, ids, 0);
            instanceBufferId = ids[0];
            instanceBufferContext = rc;
        }
        instanceBuffer.clear();
        instanceBuffer.put(instanceData, 0,
                instances * FLOATS_PER_INSTANCE);
        instanceBuffer.position(0);
        GLES30.glBindBuffer(34962, instanceBufferId);
        GLES30.glBufferData(34962,
                instances * FLOATS_PER_INSTANCE * 4,
                instanceBuffer, 35048 /* DYNAMIC_DRAW */);
        GLES30.glBindBuffer(34962, 0);
    }
}
