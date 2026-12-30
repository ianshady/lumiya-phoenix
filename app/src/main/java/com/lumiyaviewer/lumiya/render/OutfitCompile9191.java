package com.lumiyaviewer.lumiya.render;

import android.opengl.GLES20;
import android.opengl.GLES30;
import com.lumiyaviewer.lumiya.render.avatar.AvatarSkeleton;
import com.lumiyaviewer.lumiya.render.drawable.DrawableFaceTexture;
import com.lumiyaviewer.lumiya.render.drawable.DrawableGeometry;
import com.lumiyaviewer.lumiya.render.drawable.DrawablePrim;
import com.lumiyaviewer.lumiya.render.glres.GLCleanable;
import com.lumiyaviewer.lumiya.render.glres.GLResourceManager;
import com.lumiyaviewer.lumiya.render.glres.buffers.GLLoadableBuffer;
import com.lumiyaviewer.lumiya.render.glres.buffers.GLVertexArrayObject;
import com.lumiyaviewer.lumiya.render.shaders.PrimProgram;
import com.lumiyaviewer.lumiya.render.shaders.RiggedMeshProgram30;
import com.lumiyaviewer.lumiya.slproto.mesh.MeshData;
import com.lumiyaviewer.lumiya.slproto.mesh.MeshRiggingData;
import com.lumiyaviewer.lumiya.slproto.mesh.MeshWeightsBuffer;
import com.lumiyaviewer.lumiya.slproto.prims.TextureAnimState;
import com.lumiyaviewer.rawbuffers.DirectByteBuffer;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.WeakHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/* BUILD 9.191 Phase 2 outfit compilation: see
 * Perf9191 for the design. This class owns the
 * background compiler and the compiled pass-1
 * submission. Every failure mode fails open to
 * the exact 9.190 per-prim path: compilation in
 * flight, key mismatch, ineligible prim (drawn
 * exact alongside), group disagreement (per-face
 * range draws over the compiled buffers). */
public final class OutfitCompile9191 {
    private OutfitCompile9191() {
    }

    /* Per-avatar state, carried across
     * DrawableAttachments copies like the animation
     * buffer was. Render thread schedules and draws;
     * the compile thread installs under the lock. */
    public static final class State9191 {
        volatile Compiled9191 compiled;
        DrawablePrim[] compilingKey;
        DrawableObject[] pendingObjects;
        DrawablePrim[] pendingKey;
        DrawablePrim[] failedKey;
        boolean compileRunning;
        /* BUILD 9.194: reusable per-avatar
         * prim/object arrays (allocation reuse);
         * scheduling copies them, since compile
         * keys are retained. */
        DrawablePrim[] scratchPrims9194;
        DrawableObject[] scratchObjects9194;
        /* BUILD 9.195: compile throttle + LRU
         * eviction stamps (Perf9195). compiled is
         * volatile so render-thread eviction and
         * compile-thread install cannot tear. */
        volatile long lastScheduleMs9195;
        volatile long lastUsedMs9195;
        /* BUILD 9.196: negative-cache stamp + the
         * failed outfit's prim identity set, so a
         * near-identical key (prim-identity churn,
         * outfit not actually changed) does not
         * retry compilation under overload
         * (Perf9196). Cleared on success. */
        volatile long failedAtMs9196;
        volatile java.util.Set<DrawablePrim>
                failedSet9196;
    }

    static final class Face9191 {
        int primIndex;
        int face;
        int indexOffset;
        int indexCount;
    }

    static final class Group9191 {
        Face9191[] faces;
        int indexOffset;
        int indexCount;
        boolean material;
    }

    static final class Chunk9191 implements GLCleanable {
        @Override
        public void GLCleanup() {
            this.vao = null;
            this.vaoManager = null;
            this.vaoProgram = -1;
            this.paletteSkeleton = null;
            this.palettePose = -1;
            this.paletteBufferValid9193 = false;
        }

        byte[] vertexBytes;
        int[] indices;
        int[] paletteJoints;
        float[] paletteInverseBind;
        Group9191[] groups;
        int vertexCount;
        /* Render-thread GL state, created lazily. */
        GLLoadableBuffer vbo;
        GLLoadableBuffer ibo;
        GLLoadableBuffer paletteUbo;
        GLVertexArrayObject vao;
        GLResourceManager vaoManager;
        int vaoProgram = -1;
        float[] paletteFloats;
        AvatarSkeleton paletteSkeleton;
        int palettePose = -1;
        /* BUILD 9.193: last uploaded palette +
         * whether the GL buffer holds it, for
         * dirty-range uploads (Perf9193). */
        float[] palettePrevFloats9193;
        boolean paletteBufferValid9193;
        /* BUILD 9.194: dirty-run pairs scratch. */
        int[] paletteRuns9194;
        /* BUILD 9.195: index count survives the
         * CPU index copy being freed after GL
         * upload; uploaded/manager detect a dead
         * GL context (fail open, never draw stale
         * buffers). */
        int indexCount9195;
        boolean uploaded9195;
        GLResourceManager manager9195;
    }

    static final class Compiled9191 {
        DrawablePrim[] key;
        boolean[] primExcluded;
        Chunk9191[] chunks;
        int faceCount;
        int groupCount;
        /* BUILD 9.195: retained-byte accounting
         * (Perf9195.retainedBytes9195). */
        long bytes9195;
    }

    /* BUILD 9.195: retained compiled bytes are
     * HARD-bounded (Perf9195): 64 MB total across
     * avatars, 16 MB per outfit, idle outfits
     * evicted LRU with explicit GL release, and
     * replaced outfits queued for explicit GL
     * release on the render thread. The 9.191
     * schedule-time-only gate let installs and
     * stale outfits accumulate until the budget
     * froze compiled drawing entirely (scan 63).
     * Weak keys prune dead avatars. */
    private static final WeakHashMap<State9191, Long>
            BUDGET_9191 = new WeakHashMap<>();
    private static final java.util.concurrent
            .ConcurrentLinkedQueue<Compiled9191>
            PENDING_RELEASE_9195 =
            new java.util.concurrent
                    .ConcurrentLinkedQueue<>();
    private static final java.util.concurrent.atomic
            .AtomicInteger IN_FLIGHT_9195 =
            new java.util.concurrent.atomic
                    .AtomicInteger();

    private static long compiledBytes9195(
            Compiled9191 compiled) {
        long vertex = 0;
        long indices = 0;
        long palette = 0;
        for (Chunk9191 c : compiled.chunks) {
            vertex += c.vertexBytes.length;
            indices += c.indexCount9195;
            palette += c.paletteJoints.length;
        }
        return Perf9195.retainedBytes9195(
                vertex, indices, palette);
    }

    private static long othersBytes9195(
            State9191 state) {
        synchronized (BUDGET_9191) {
            long total = 0;
            for (java.util.Map.Entry<State9191, Long>
                    e : BUDGET_9191.entrySet()) {
                if (e.getKey() != state) {
                    total += e.getValue();
                }
            }
            Perf9195.budgetBytesNow9195 = total;
            Perf9195.budgetStates9195 =
                    BUDGET_9191.size();
            return total;
        }
    }

    /* Make budget room by evicting idle compiled
     * outfits (render thread: GL release is safe
     * here, no concurrent compiled draw). Returns
     * true when other avatars' retained bytes are
     * below the budget. */
    private static boolean budgetAllows9191(
            RenderContext rc, State9191 state) {
        long now = System.currentTimeMillis();
        for (int guard = 0; guard < 64; guard++) {
            if (othersBytes9195(state)
                    < Perf9195.BUDGET_BYTES_9195) {
                return true;
            }
            State9191 victim = null;
            Compiled9191 victimCompiled = null;
            long victimUsed = Long.MAX_VALUE;
            synchronized (BUDGET_9191) {
                for (State9191 other
                        : BUDGET_9191.keySet()) {
                    if (other == state
                            || other.compiled == null
                            || !Perf9195.evictable9195(
                                    now,
                                    other
                                    .lastUsedMs9195)) {
                        continue;
                    }
                    if (other.lastUsedMs9195
                            < victimUsed) {
                        victimUsed =
                                other.lastUsedMs9195;
                        victim = other;
                        victimCompiled =
                                other.compiled;
                    }
                }
                if (victim != null) {
                    BUDGET_9191.remove(victim);
                }
            }
            if (victim == null) {
                return false;
            }
            if (victim.compiled == victimCompiled) {
                victim.compiled = null;
            }
            Perf9195.evictions9195++;
            Perf9195.evictedBytes9195 +=
                    victimCompiled.bytes9195;
            releaseCompiled9195(rc, victimCompiled);
        }
        return othersBytes9195(state)
                < Perf9195.BUDGET_BYTES_9195;
    }

    private static void budgetRegister9191(
            State9191 state, Compiled9191 compiled) {
        synchronized (BUDGET_9191) {
            BUDGET_9191.put(state,
                    compiled.bytes9195);
        }
    }

    /* Explicit GL release (render thread only).
     * Each buffer/VAO deletes at most once: the
     * phantom-reference free and this explicit
     * free share one CAS guard (9195), so a
     * reused GL name can never be double-deleted. */
    private static void releaseCompiled9195(
            RenderContext rc, Compiled9191 compiled) {
        if (compiled == null) {
            return;
        }
        for (Chunk9191 c : compiled.chunks) {
            if (c.vao != null) {
                c.vao.release9195();
                c.vao = null;
            }
            if (c.vbo != null) {
                c.vbo.release9195();
                c.vbo = null;
            }
            if (c.ibo != null) {
                c.ibo.release9195();
                c.ibo = null;
            }
            if (c.paletteUbo != null) {
                c.paletteUbo.release9195();
                c.paletteUbo = null;
            }
            c.vertexBytes = new byte[0];
            c.indices = new int[0];
            c.paletteFloats = null;
            c.palettePrevFloats9193 = null;
            c.uploaded9195 = false;
        }
        Perf9195.releases9195++;
        Perf9195.releasedBytes9195 +=
                compiled.bytes9195;
    }

    private static void drainReleases9195(
            RenderContext rc) {
        Compiled9191 dead;
        int guard = 0;
        while ((dead = PENDING_RELEASE_9195.poll())
                != null && guard++ < 64) {
            releaseCompiled9195(rc, dead);
        }
    }

    private static final ExecutorService EXECUTOR =
            Executors.newSingleThreadExecutor(r -> {
                Thread t = new Thread(r,
                        "outfit-compile-9191");
                t.setDaemon(true);
                t.setPriority(Thread.NORM_PRIORITY - 1);
                return t;
            });

    /* BUILD 9.194: key compare against the
     * first n entries of a reusable scratch
     * array (which may be longer). */
    private static boolean keyEqualsN9194(
            DrawablePrim[] a, DrawablePrim[] b,
            int n) {
        if (a == null || b == null
                || a.length != n || b.length < n) {
            return false;
        }
        for (int i = 0; i < n; i++) {
            if (a[i] != b[i]) {
                return false;
            }
        }
        return true;
    }

    private static boolean keyEquals(
            DrawablePrim[] a, DrawablePrim[] b) {
        if (a == null || b == null
                || a.length != b.length) {
            return false;
        }
        for (int i = 0; i < a.length; i++) {
            if (a[i] != b[i]) {
                return false;
            }
        }
        return true;
    }

    /* Attempt the compiled pass-1 draw for one
     * avatar's ordinary rigged prims. Returns true
     * when the compiled outfit (plus exact draws
     * for excluded prims) submitted pass 1 and
     * primFlags holds each prim's render mask;
     * false means nothing was submitted and the
     * caller runs the exact 9.190 loop. Caller has
     * already staged the opaque rigged program and
     * the wearer skeleton (skinSkeleton9190). */
    public static boolean tryDrawPass1_9191(
            RenderContext rc, AvatarSkeleton skeleton,
            List<DrawableObject> ordinary,
            State9191 state, int[] primFlags) {
        if (!Perf9191.outfitEligible9191(
                Perf9173.enabled9173(), rc.getHasGL30(),
                rc.shadowCasterPass, rc.glowSourcePass,
                ordinary.size())) {
            if (rc.shadowCasterPass
                    || rc.glowSourcePass) {
                Perf9191.bypassPass9191++;
                Perf9192.p5MultiPassDraws9192++;
            } else if (!Perf9173.enabled9173()) {
                Perf9191.bypassToggle9191++;
            }
            return false;
        }
        if (skeleton == null
                || rc.currentRiggedMeshProgram == null) {
            return false;
        }
        /* BUILD 9.195: explicit GL release of
         * replaced outfits, render thread. */
        drainReleases9195(rc);
        int n = ordinary.size();
        /* BUILD 9.194: reuse per-avatar scratch
         * arrays instead of allocating per draw;
         * only a scheduling compile copies them
         * (its key is retained). */
        DrawablePrim[] prims;
        DrawableObject[] objects;
        synchronized (state) {
            if (state.scratchPrims9194 != null
                    && state.scratchPrims9194
                            .length >= n) {
                prims = state.scratchPrims9194;
                objects = state.scratchObjects9194;
                Perf9194.scratchReuse9194++;
            } else {
                prims = new DrawablePrim[n];
                objects = new DrawableObject[n];
                state.scratchPrims9194 = prims;
                state.scratchObjects9194 = objects;
                Perf9194.scratchGrow9194++;
            }
        }
        for (int i = 0; i < n; i++) {
            objects[i] = ordinary.get(i);
            prims[i] = objects[i].getDrawablePrim();
            if (prims[i] == null) {
                /* A prim is still loading; its
                 * identity will change the key when
                 * it lands. Exact path meanwhile. */
                return false;
            }
        }
        Compiled9191 compiled;
        boolean failedForKey;
        synchronized (state) {
            compiled = state.compiled;
            failedForKey = keyEqualsN9194(
                    state.failedKey, prims, n);
        }
        /* BUILD 9.195: a compiled outfit whose GL
         * context died (manager changed after
         * upload; CPU copies already freed) fails
         * open to exact + recompile -- stale GL
         * state must never draw (black avatar). */
        if (compiled != null
                && keyEqualsN9194(compiled.key,
                        prims, n)) {
            for (Chunk9191 c : compiled.chunks) {
                if (c.uploaded9195
                        && c.manager9195 != rc
                                .getGlResourceManager()) {
                    Perf9195.contextDead9195++;
                    synchronized (state) {
                        if (state.compiled
                                == compiled) {
                            state.compiled = null;
                        }
                    }
                    synchronized (BUDGET_9191) {
                        BUDGET_9191.remove(state);
                    }
                    compiled = null;
                    break;
                }
            }
        }
        if (compiled == null
                || !keyEqualsN9194(compiled.key,
                        prims, n)) {
            long now9195 =
                    System.currentTimeMillis();
            /* BUILD 9.196 governor: negative-cache
             * a failed/too-big outfit against
             * near-identical keys while engaged
             * (exact-key failure was already
             * cached; identity churn defeated it).
             * Not engaged = exact prior path. */
            boolean negBlocked9196 = false;
            if (!failedForKey
                    && Perf9196.engaged9196()
                    && state.failedSet9196 != null) {
                int same9196 = 0;
                java.util.Set<DrawablePrim> failed9196 =
                        state.failedSet9196;
                for (int i9196 = 0; i9196 < n;
                        i9196++) {
                    if (failed9196
                            .contains(prims[i9196])) {
                        same9196++;
                    }
                }
                int total9196 = Math.max(n,
                        failed9196.size());
                negBlocked9196 = Perf9196
                        .negCacheBlocks9196(true,
                                Perf9196
                                        .overlapPct9196(
                                                same9196,
                                                total9196),
                                now9195
                                        - state
                                                .failedAtMs9196);
                if (negBlocked9196) {
                    Perf9196.negCacheBlocked9196++;
                }
            }
            if (!failedForKey && !negBlocked9196
                    && budgetAllows9191(rc, state)) {
                if (!Perf9195.canSchedule9195(0,
                        IN_FLIGHT_9195.get(),
                        now9195,
                        state.lastScheduleMs9195)) {
                    if (IN_FLIGHT_9195.get()
                            >= Perf9195
                                    .MAX_IN_FLIGHT_9195) {
                        Perf9195
                                .compileQueueFull9195++;
                    } else {
                        Perf9195
                                .compileThrottled9195++;
                    }
                } else if (Perf9196
                        .compileToken9196(now9195)) {
                    /* BUILD 9.196: token always
                     * granted when not engaged;
                     * engaged serialises compile
                     * schedules globally. Deferred =
                     * exact draw this frame, retry
                     * on a later frame. */
                    schedule9191(state,
                            java.util.Arrays.copyOf(
                                    objects, n),
                            java.util.Arrays.copyOf(
                                    prims, n));
                }
            } else if (!failedForKey
                    && !negBlocked9196) {
                Perf9191.bypassBudget9191++;
            }
            Perf9191.bypassCompiling9191++;
            return false;
        }
        state.lastUsedMs9195 =
                System.currentTimeMillis();
        probeGpu9192();
        drawCompiled9191(rc, skeleton, objects, prims,
                n, compiled, primFlags);
        return true;
    }

    private static void schedule9191(State9191 state,
            DrawableObject[] objects,
            DrawablePrim[] prims) {
        synchronized (state) {
            if (state.compileRunning) {
                if (!keyEquals(state.compilingKey,
                        prims)) {
                    state.pendingObjects = objects;
                    state.pendingKey = prims;
                }
                return;
            }
            state.compileRunning = true;
            state.compilingKey = prims;
            state.lastScheduleMs9195 =
                    System.currentTimeMillis();
        }
        IN_FLIGHT_9195.incrementAndGet();
        /* Influence buffers are built here, on the
         * render thread, so the compiler only reads
         * immutable buffers. */
        MeshWeightsBuffer[] influences =
                new MeshWeightsBuffer[prims.length];
        for (int i = 0; i < prims.length; i++) {
            try {
                DrawableGeometry geo =
                        prims[i].outfitGeometry9191();
                MeshData mesh = geo == null ? null
                        : geo.meshData9191();
                influences[i] = mesh == null ? null
                        : mesh.ensureInfluenceBuffers9191();
            } catch (Throwable t) {
                influences[i] = null;
            }
        }
        EXECUTOR.execute(() -> {
            long start = System.nanoTime();
            Compiled9191 result = null;
            try {
                result = compile9191(objects, prims,
                        influences);
            } catch (Throwable t) {
                result = null;
            }
            long ms = (System.nanoTime() - start)
                    / 1000000L;
            DrawableObject[] nextObjects;
            DrawablePrim[] nextKey;
            synchronized (state) {
                if (result != null
                        && Perf9195.outfitFits9195(
                                result.bytes9195)) {
                    Compiled9191 replaced9195 =
                            state.compiled;
                    state.compiled = result;
                    state.lastUsedMs9195 =
                            System.currentTimeMillis();
                    budgetRegister9191(state, result);
                    if (replaced9195 != null
                            && replaced9195 != result) {
                        /* BUILD 9.195: explicit GL
                         * release on the render
                         * thread, never phantom-only. */
                        PENDING_RELEASE_9195
                                .offer(replaced9195);
                    }
                    Perf9191.rebuilds9191++;
                    Perf9191.rebuildMs9191 += ms;
                    Perf9191.lastRebuildMs9191 = ms;
                    /* BUILD 9.196: success clears
                     * the negative entry. */
                    state.failedSet9196 = null;
                    state.failedAtMs9196 = 0L;
                } else {
                    if (result != null) {
                        Perf9195.outfitTooBig9195++;
                    } else {
                        Perf9191.compileFails9191++;
                    }
                    state.failedKey = prims;
                    /* BUILD 9.196: stamp the
                     * negative entry with the
                     * failed outfit's identity set
                     * (bounded by outfit size,
                     * replaced on the next fail). */
                    java.util.Set<DrawablePrim>
                            failedSet9196 =
                            java.util.Collections
                                    .newSetFromMap(
                                            new java.util
                                                    .IdentityHashMap<>());
                    java.util.Collections.addAll(
                            failedSet9196, prims);
                    state.failedSet9196 =
                            failedSet9196;
                    state.failedAtMs9196 =
                            System.currentTimeMillis();
                }
                state.compileRunning = false;
                state.compilingKey = null;
                nextObjects = state.pendingObjects;
                nextKey = state.pendingKey;
                state.pendingObjects = null;
                state.pendingKey = null;
            }
            if (nextKey != null
                    && !keyEquals(nextKey, prims)) {
                /* BUILD 9.196: while engaged do not
                 * immediately reschedule the pending
                 * key (that bypassed throttle, budget
                 * and token); the next draw
                 * re-requests through the gates. */
                if (Perf9196.engaged9196()) {
                    Perf9196.pendingCoalesced9196++;
                } else {
                    schedule9191(state, nextObjects,
                            nextKey);
                }
            }
            IN_FLIGHT_9195.decrementAndGet();
        });
    }

    /* ---- compilation (background thread) ---- */

    private static final class PrimInput9191 {
        int index;
        DrawablePrim prim;
        DrawableGeometry geometry;
        MeshData mesh;
        MeshRiggingData rigging;
        MeshWeightsBuffer influences;
        float[] bindShape;
        float[] bindNormal;
        int vertexCount;
        int[] jointRemap;
    }

    private static Compiled9191 compile9191(
            DrawableObject[] objects,
            DrawablePrim[] prims,
            MeshWeightsBuffer[] influences) {
        int n = prims.length;
        boolean[] excluded = new boolean[n];
        List<PrimInput9191> inputs = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            PrimInput9191 in = validatePrim9191(i,
                    prims[i], influences[i]);
            if (in == null) {
                excluded[i] = true;
                Perf9191.excludedPrims9191++;
            } else {
                inputs.add(in);
            }
        }
        if (inputs.isEmpty()) {
            return null;
        }
        /* Greedy chunk packing in attachment order:
         * a prim joins the current chunk while the
         * deduplicated palette stays within the
         * declared 256-entry block and the vertex
         * cap holds. */
        List<Chunk9191> chunks = new ArrayList<>();
        List<PrimInput9191> chunkPrims =
                new ArrayList<>();
        PaletteBuilder9191 palette =
                new PaletteBuilder9191();
        int chunkVerts = 0;
        int totalFaces = 0;
        int totalGroups = 0;
        for (PrimInput9191 in : inputs) {
            int added = palette.newEntriesFor(in);
            boolean fits = chunkPrims.isEmpty()
                    || Perf9191.chunkFits9191(
                            palette.size() + added,
                            chunkVerts + in.vertexCount,
                            false);
            if (!fits) {
                Chunk9191 chunk = buildChunk9191(
                        chunkPrims, palette);
                chunks.add(chunk);
                totalFaces += countFaces(chunk);
                totalGroups += chunk.groups.length;
                chunkPrims = new ArrayList<>();
                palette = new PaletteBuilder9191();
                chunkVerts = 0;
            }
            in.jointRemap = palette.addPrim(in);
            chunkPrims.add(in);
            chunkVerts += in.vertexCount;
        }
        if (!chunkPrims.isEmpty()) {
            Chunk9191 chunk = buildChunk9191(
                    chunkPrims, palette);
            chunks.add(chunk);
            totalFaces += countFaces(chunk);
            totalGroups += chunk.groups.length;
        }
        Compiled9191 out = new Compiled9191();
        out.key = prims;
        out.primExcluded = excluded;
        out.chunks = chunks.toArray(new Chunk9191[0]);
        out.faceCount = totalFaces;
        out.groupCount = totalGroups;
        if (Perf9192.gpuCensusEnabled9192()
                || Perf9192.dumpEnabled9192) {
            for (Chunk9191 c : out.chunks) {
                if (Perf9192.rigidPalette9192(
                        c.paletteInverseBind,
                        c.paletteJoints.length, 0.01f)) {
                    Perf9192.p5RigidChunks9192++;
                } else {
                    Perf9192.p5NonRigidChunks9192++;
                }
            }
            for (PrimInput9191 in : inputs) {
                if (Perf9192.simplifyCandidate9192(
                        in.vertexCount, false, false)) {
                    Perf9192.p5SimplifyCandidates9192++;
                }
            }
        }
        out.bytes9195 = compiledBytes9195(out);
        if (!Perf9195.outfitFits9195(
                out.bytes9195)) {
            /* BUILD 9.195: over-cap outfit stays
             * exact; never retained. */
            Perf9195.outfitTooBig9195++;
            return null;
        }
        Perf9191.chunks9191 += out.chunks.length;
        for (Chunk9191 c : out.chunks) {
            Perf9191.paletteEntries9191 +=
                    c.paletteJoints.length;
            Perf9191.packedVerts9191 += c.vertexCount;
        }
        return out;
    }

    private static int countFaces(Chunk9191 chunk) {
        int total = 0;
        for (Group9191 g : chunk.groups) {
            total += g.faces.length;
        }
        return total;
    }

    /* Static eligibility + influence validation.
     * Anything doubtful excludes the prim to the
     * exact path; it never aborts the outfit. */
    private static PrimInput9191 validatePrim9191(
            int index, DrawablePrim prim,
            MeshWeightsBuffer influences) {
        if (!prim.outfitEligiblePrim9191()
                || influences == null) {
            return null;
        }
        DrawableGeometry geo = prim.outfitGeometry9191();
        MeshData mesh = geo.meshData9191();
        if (mesh == null) {
            return null;
        }
        MeshRiggingData rigging = mesh.riggingData9191();
        float[] bindShape = mesh.getBindShapeMatrix();
        if (rigging == null || bindShape == null
                || bindShape.length < 16) {
            return null;
        }
        /* Baked bind-shape position keeps w=1 in the
         * shader; a non-affine bind shape would scale
         * the palette translation column by bindPos.w.
         * Exclude those prims to the exact path. */
        if (bindShape[3] != 0.0f || bindShape[7] != 0.0f
                || bindShape[11] != 0.0f
                || bindShape[15] != 1.0f) {
            return null;
        }
        int[] joints = rigging.joints9191();
        float[] inverseBind = rigging.jointMatrices9191();
        if (joints.length == 0
                || joints.length
                        > Perf9191.MAX_PALETTE_9191
                || inverseBind.length
                        < joints.length * 16) {
            return null;
        }
        int verts = geo.getVertexCount();
        if (verts <= 0) {
            return null;
        }
        ByteBuffer jointBuf =
                influences.jointIndexBuffer.asByteBuffer();
        ByteBuffer weightBuf =
                influences.weightsBuffer.asByteBuffer();
        if (jointBuf.capacity() < verts * 4
                || weightBuf.capacity() < verts * 16) {
            return null;
        }
        for (int v = 0; v < verts; v++) {
            for (int k = 0; k < 4; k++) {
                int j = jointBuf.get(v * 4 + k) & 0xFF;
                if (j >= joints.length) {
                    return null;
                }
                float w = weightBuf.getFloat(
                        (v * 4 + k) * 4);
                if (!(w >= 0.0f && w <= 1.0f)) {
                    return null;
                }
            }
        }
        PrimInput9191 in = new PrimInput9191();
        in.index = index;
        in.prim = prim;
        in.geometry = geo;
        in.mesh = mesh;
        in.rigging = rigging;
        in.influences = influences;
        in.bindShape = bindShape;
        in.bindNormal = new float[9];
        Perf9190.normalMatrix9190(bindShape, 0,
                in.bindNormal);
        in.vertexCount = verts;
        return in;
    }

    /* Deduplicated (joint, inverse-bind) palette
     * entries for one chunk, exact float equality. */
    private static final class PaletteBuilder9191 {
        final List<Integer> joints = new ArrayList<>();
        final List<float[]> inverseBinds =
                new ArrayList<>();
        final HashMap<Long, List<Integer>> buckets =
                new HashMap<>();

        int size() {
            return joints.size();
        }

        private static long hash9191(int joint,
                float[] ib, int off) {
            long h = 1469598103934665603L ^ joint;
            for (int k = 0; k < 16; k++) {
                h = (h ^ Float.floatToIntBits(ib[off + k]))
                        * 1099511628211L;
            }
            return h;
        }

        private int find(int joint, float[] ib,
                int off) {
            List<Integer> bucket =
                    buckets.get(hash9191(joint, ib, off));
            if (bucket == null) {
                return -1;
            }
            for (int entry : bucket) {
                if (joints.get(entry) != joint) {
                    continue;
                }
                float[] existing = inverseBinds.get(entry);
                boolean same = true;
                for (int k = 0; k < 16; k++) {
                    if (Float.floatToIntBits(existing[k])
                            != Float.floatToIntBits(
                                    ib[off + k])) {
                        same = false;
                        break;
                    }
                }
                if (same) {
                    return entry;
                }
            }
            return -1;
        }

        /* Entries this prim would add, without
         * mutating the builder (duplicates within
         * the prim itself counted once). */
        int newEntriesFor(PrimInput9191 in) {
            int[] joints = in.rigging.joints9191();
            float[] ib = in.rigging.jointMatrices9191();
            int added = 0;
            for (int j = 0; j < joints.length; j++) {
                if (find(joints[j], ib, j * 16) >= 0) {
                    continue;
                }
                boolean dupInPrim = false;
                for (int q = 0; q < j; q++) {
                    if (joints[q] == joints[j]
                            && sameIb(ib, q * 16,
                                    ib, j * 16)) {
                        dupInPrim = true;
                        break;
                    }
                }
                if (!dupInPrim) {
                    added++;
                }
            }
            return added;
        }

        private static boolean sameIb(float[] a, int ao,
                float[] b, int bo) {
            for (int k = 0; k < 16; k++) {
                if (Float.floatToIntBits(a[ao + k])
                        != Float.floatToIntBits(b[bo + k])) {
                    return false;
                }
            }
            return true;
        }

        int[] addPrim(PrimInput9191 in) {
            int[] joints = in.rigging.joints9191();
            float[] ib = in.rigging.jointMatrices9191();
            int[] remap = new int[joints.length];
            for (int j = 0; j < joints.length; j++) {
                int entry = find(joints[j], ib, j * 16);
                if (entry < 0) {
                    entry = this.joints.size();
                    this.joints.add(joints[j]);
                    float[] copy = new float[16];
                    System.arraycopy(ib, j * 16, copy, 0,
                            16);
                    inverseBinds.add(copy);
                    buckets.computeIfAbsent(
                            hash9191(joints[j], ib, j * 16),
                            k -> new ArrayList<>())
                            .add(entry);
                }
                remap[j] = entry;
            }
            return remap;
        }
    }

    private static final class ByteKey9191 {
        final byte[] bytes;
        final int hash;

        ByteKey9191(byte[] src, int off) {
            bytes = new byte[Perf9191.BYTES_PER_VERTEX_9191];
            System.arraycopy(src, off, bytes, 0,
                    bytes.length);
            hash = Arrays.hashCode(bytes);
        }

        @Override
        public int hashCode() {
            return hash;
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof ByteKey9191
                    && Arrays.equals(bytes,
                            ((ByteKey9191) o).bytes);
        }
    }

    private static Chunk9191 buildChunk9191(
            List<PrimInput9191> prims,
            PaletteBuilder9191 palette) {
        /* Pack vertices face by face, welding exact
         * packed duplicates within each face. Face
         * vertex bases and weld remaps are retained
         * for index emission. */
        int totalVerts = 0;
        for (PrimInput9191 in : prims) {
            totalVerts += in.vertexCount;
        }
        byte[] packedAll = new byte[totalVerts
                * Perf9191.BYTES_PER_VERTEX_9191];
        /* Per prim, per face: chunk vertex base of
         * the face's welded vertices + remap from
         * face-local vertex to welded slot. */
        int[][] faceBases = new int[prims.size()][];
        int[][][] faceRemaps = new int[prims.size()][][];
        int vertexCursor = 0;
        byte[] scratch = new byte[
                Perf9191.BYTES_PER_VERTEX_9191];
        for (int pi = 0; pi < prims.size(); pi++) {
            PrimInput9191 in = prims.get(pi);
            int faces = in.prim.outfitFaceCount9191();
            faceBases[pi] = new int[faces];
            faceRemaps[pi] = new int[faces][];
            ByteBuffer jointBuf = in.influences
                    .jointIndexBuffer.asByteBuffer();
            ByteBuffer weightBuf = in.influences
                    .weightsBuffer.asByteBuffer();
            for (int f = 0; f < faces; f++) {
                int vStart = in.geometry
                        .faceVertexStart9179(f);
                int vCount = in.geometry
                        .faceVertexCount9179(f);
                faceBases[pi][f] = vertexCursor;
                int[] remap = new int[vCount];
                HashMap<ByteKey9191, Integer> weld =
                        new HashMap<>();
                int welded = 0;
                for (int v = 0; v < vCount; v++) {
                    packVertex9191(in, vStart + v,
                            jointBuf, weightBuf, scratch);
                    ByteKey9191 key =
                            new ByteKey9191(scratch, 0);
                    Integer slot = weld.get(key);
                    if (slot == null) {
                        slot = welded++;
                        weld.put(key, slot);
                        System.arraycopy(scratch, 0,
                                packedAll,
                                (vertexCursor + slot)
                                        * Perf9191
                                        .BYTES_PER_VERTEX_9191,
                                scratch.length);
                    } else {
                        Perf9191.weldedVerts9191++;
                    }
                    remap[v] = slot;
                }
                faceRemaps[pi][f] = remap;
                vertexCursor += welded;
            }
        }
        byte[] vertexBytes = Arrays.copyOf(packedAll,
                vertexCursor
                        * Perf9191.BYTES_PER_VERTEX_9191);

        /* Partition faces into material groups by
         * exact static submission state, across
         * prims. Representative comparison; faces
         * keep prim/face order inside a group. */
        List<List<int[]>> groupFaces = new ArrayList<>();
        for (int pi = 0; pi < prims.size(); pi++) {
            PrimInput9191 in = prims.get(pi);
            int faces = in.prim.outfitFaceCount9191();
            for (int f = 0; f < faces; f++) {
                if (in.geometry.faceIndexCount9179(f)
                        <= 0) {
                    continue;
                }
                List<int[]> home = null;
                for (List<int[]> group : groupFaces) {
                    int[] rep = group.get(0);
                    PrimInput9191 repIn =
                            prims.get(rep[0]);
                    if (repIn.prim.outfitSameStatic9191(
                            in.prim, rep[1], f)) {
                        home = group;
                        break;
                    }
                }
                if (home == null) {
                    home = new ArrayList<>();
                    groupFaces.add(home);
                }
                home.add(new int[]{pi, f});
            }
        }

        /* Emit indices group by group; each face's
         * range stays contiguous inside its group
         * for per-face fallback and identity. */
        int totalIndices = 0;
        for (PrimInput9191 in : prims) {
            int faces = in.prim.outfitFaceCount9191();
            for (int f = 0; f < faces; f++) {
                totalIndices += in.geometry
                        .faceIndexCount9179(f);
            }
        }
        int[] indices = new int[totalIndices];
        int indexCursor = 0;
        Group9191[] groups =
                new Group9191[groupFaces.size()];
        for (int gi = 0; gi < groupFaces.size(); gi++) {
            List<int[]> faces = groupFaces.get(gi);
            Group9191 group = new Group9191();
            group.faces = new Face9191[faces.size()];
            group.indexOffset = indexCursor;
            int[] rep = faces.get(0);
            group.material = prims.get(rep[0]).prim
                    .outfitFaceMaterial9191(rep[1]);
            for (int fi = 0; fi < faces.size(); fi++) {
                int pi = faces.get(fi)[0];
                int f = faces.get(fi)[1];
                PrimInput9191 in = prims.get(pi);
                Face9191 face = new Face9191();
                face.primIndex = in.index;
                face.face = f;
                face.indexOffset = indexCursor;
                int iStart = in.geometry
                        .faceIndexStart9179(f);
                int iCount = in.geometry
                        .faceIndexCount9179(f);
                int base = faceBases[pi][f];
                int[] remap = faceRemaps[pi][f];
                for (int t = 0; t + 2 < iCount; t += 3) {
                    int ia = in.geometry
                            .indexShort9179(iStart + t);
                    int ib = in.geometry
                            .indexShort9179(iStart + t + 1);
                    int ic = in.geometry
                            .indexShort9179(iStart + t + 2);
                    if (ia >= remap.length
                            || ib >= remap.length
                            || ic >= remap.length) {
                        throw new IllegalStateException(
                                "face index out of range");
                    }
                    int a = base + remap[ia];
                    int b = base + remap[ib];
                    int c = base + remap[ic];
                    if (a == b || b == c || a == c) {
                        Perf9191.degenerateTris9191++;
                        continue;
                    }
                    indices[indexCursor++] = a;
                    indices[indexCursor++] = b;
                    indices[indexCursor++] = c;
                }
                face.indexCount =
                        indexCursor - face.indexOffset;
                group.faces[fi] = face;
            }
            group.indexCount =
                    indexCursor - group.indexOffset;
            groups[gi] = group;
        }

        Chunk9191 chunk = new Chunk9191();
        chunk.vertexBytes = vertexBytes;
        chunk.vertexCount = vertexCursor;
        chunk.indices = Arrays.copyOf(indices,
                indexCursor);
        chunk.indexCount9195 = indexCursor;
        chunk.groups = groups;
        chunk.paletteJoints = new int[palette.size()];
        chunk.paletteInverseBind =
                new float[palette.size() * 16];
        for (int i = 0; i < palette.size(); i++) {
            chunk.paletteJoints[i] = palette.joints.get(i);
            System.arraycopy(palette.inverseBinds.get(i),
                    0, chunk.paletteInverseBind, i * 16,
                    16);
        }
        return chunk;
    }

    private static void packVertex9191(
            PrimInput9191 in, int vertex,
            ByteBuffer jointBuf, ByteBuffer weightBuf,
            byte[] out) {
        DrawableGeometry geo = in.geometry;
        float x = geo.vertexFloat9179(vertex * 6);
        float y = geo.vertexFloat9179(vertex * 6 + 1);
        float z = geo.vertexFloat9179(vertex * 6 + 2);
        float nx = geo.vertexFloat9179(vertex * 6 + 3);
        float ny = geo.vertexFloat9179(vertex * 6 + 4);
        float nz = geo.vertexFloat9179(vertex * 6 + 5);
        float[] m = in.bindShape;
        float px = m[0] * x + m[4] * y + m[8] * z + m[12];
        float py = m[1] * x + m[5] * y + m[9] * z + m[13];
        float pz = m[2] * x + m[6] * y + m[10] * z + m[14];
        putFloatLe9191(out, 0, px);
        putFloatLe9191(out, 4, py);
        putFloatLe9191(out, 8, pz);
        float[] nm = in.bindNormal;
        Perf9191.packNormal9191(
                nm[0] * nx + nm[3] * ny + nm[6] * nz,
                nm[1] * nx + nm[4] * ny + nm[7] * nz,
                nm[2] * nx + nm[5] * ny + nm[8] * nz,
                out, 12);
        putFloatLe9191(out, 16,
                geo.texFloat9179(vertex * 2));
        putFloatLe9191(out, 20,
                geo.texFloat9179(vertex * 2 + 1));
        for (int k = 0; k < 4; k++) {
            int j = jointBuf.get(vertex * 4 + k) & 0xFF;
            out[24 + k] = (byte) in.jointRemap[j];
        }
        /* BUILD 9.192: float4 weights (44 B vertex).
         * Ubyte quantisation shifted compiled
         * surfaces against coplanar alpha layers;
         * compiled geometry is position-exact now
         * (Perf9192). */
        for (int k = 0; k < 4; k++) {
            putFloatLe9191(out, 28 + k * 4,
                    weightBuf.getFloat(
                            (vertex * 4 + k) * 4));
        }
    }

    private static void putFloatLe9191(byte[] out,
            int off, float v) {
        int bits = Float.floatToIntBits(v);
        out[off] = (byte) bits;
        out[off + 1] = (byte) (bits >> 8);
        out[off + 2] = (byte) (bits >> 16);
        out[off + 3] = (byte) (bits >> 24);
    }

    /* ---- compiled submission (render thread) ---- */

    private static final float[] IDENTITY_4X4_9191 = {
            1, 0, 0, 0, 0, 1, 0, 0,
            0, 0, 1, 0, 0, 0, 0, 1};
    private static final float[] IDENTITY_3X3_9191 = {
            1, 0, 0, 0, 1, 0, 0, 0, 1};

    private static void bindChunk9191(
            RenderContext rc, AvatarSkeleton skeleton,
            RiggedMeshProgram30 riggedProg,
            PrimProgram prog, Chunk9191 chunk) {
        if (chunk.vbo == null) {
            DirectByteBuffer raw = new DirectByteBuffer(
                    Math.max(1, chunk.vertexBytes.length));
            if (chunk.vertexBytes.length > 0) {
                raw.loadFromByteArray(0,
                        chunk.vertexBytes, 0,
                        chunk.vertexBytes.length);
            }
            raw.position(0);
            chunk.vbo = new GLLoadableBuffer(raw);
            DirectByteBuffer iraw = new DirectByteBuffer(
                    Math.max(4, chunk.indices.length * 4));
            if (chunk.indices.length > 0) {
                iraw.asIntBuffer().put(chunk.indices);
            }
            iraw.position(0);
            chunk.ibo = new GLLoadableBuffer(iraw);
            chunk.paletteUbo = new GLLoadableBuffer(
                    new DirectByteBuffer(
                            Perf9191.MAX_PALETTE_9191
                                    * Perf9190
                                    .BYTES_PER_JOINT_9190));
            chunk.paletteFloats = new float[
                    Perf9191.MAX_PALETTE_9191
                            * Perf9190
                            .FLOATS_PER_JOINT_9190];
            chunk.paletteSkeleton = null;
            chunk.palettePose = -1;
        }
        int entries = chunk.paletteJoints.length;
        boolean sameSkeleton9193 =
                skeleton == chunk.paletteSkeleton;
        boolean recompute =
                !sameSkeleton9193
                        || skeleton.poseVersion9190
                                != chunk.palettePose;
        boolean dirtyPath9194 = false;
        boolean identical9193 = false;
        int runCount9194 = 0;
        int dirtyBytes9194 = 0;
        if (recompute) {
            Perf9190.computePalette9190(
                    skeleton.getJointWorldMatrix(),
                    chunk.paletteJoints,
                    chunk.paletteInverseBind,
                    chunk.paletteFloats);
            /* BUILD 9.194: dirty joint RUNS vs the
             * last uploaded palette (Perf9194).
             * Identical palettes upload nothing;
             * runs totalling at most half the
             * palette upload run-only without
             * orphaning (clean gaps skipped -- the
             * 9.193 single span covered nearly the
             * whole palette when an AO pose moved
             * joints at both ends); larger dirty
             * totals keep the exact orphan + full
             * upload. */
            if (chunk.paletteRuns9194 == null) {
                chunk.paletteRuns9194 = new int[
                        Perf9191.MAX_PALETTE_9191
                                * 2];
                Perf9194.scratchGrow9194++;
            } else {
                Perf9194.scratchReuse9194++;
            }
            int runs9194 = sameSkeleton9193
                    && chunk.paletteBufferValid9193
                    && chunk.palettePrevFloats9193
                            != null
                    ? Perf9194.dirtyRuns9194(
                            chunk
                            .palettePrevFloats9193,
                            chunk.paletteFloats,
                            entries,
                            Perf9190
                            .FLOATS_PER_JOINT_9190,
                            chunk.paletteRuns9194)
                    : -2;
            int dirtyJoints9194 = entries;
            if (runs9194 == -1) {
                identical9193 = true;
                dirtyJoints9194 = 0;
                Perf9194.paletteIdenticalSkips9194++;
            } else if (runs9194 > 0) {
                runCount9194 = runs9194;
                dirtyJoints9194 = Perf9194
                        .dirtyJointTotal9194(
                                chunk
                                .paletteRuns9194,
                                runs9194);
            }
            Perf9193.paletteDirtyJoints9193 +=
                    dirtyJoints9194;
            Perf9194.paletteDirtyJoints9194 +=
                    dirtyJoints9194;
            long totalBytes9193 = (long) entries
                    * Perf9190.BYTES_PER_JOINT_9190;
            long dirtyRunBytes9194 =
                    (long) dirtyJoints9194
                            * Perf9190
                            .BYTES_PER_JOINT_9190;
            dirtyPath9194 = !identical9193
                    && runCount9194 > 0
                    && Perf9194.useRunUpload9194(
                            dirtyRunBytes9194,
                            totalBytes9193,
                            chunk
                            .paletteBufferValid9193,
                            sameSkeleton9193);
            if (dirtyPath9194) {
                dirtyBytes9194 =
                        (int) dirtyRunBytes9194;
                for (int r = 0;
                        r < runCount9194; r++) {
                    int firstJoint = chunk
                            .paletteRuns9194[r * 2];
                    int jointCount = chunk
                            .paletteRuns9194[
                                    r * 2 + 1];
                    chunk.paletteUbo.getRawBuffer()
                            .loadFromFloatArray(
                                    firstJoint
                                            * Perf9190
                                            .FLOATS_PER_JOINT_9190,
                                    chunk
                                            .paletteFloats,
                                    firstJoint
                                            * Perf9190
                                            .FLOATS_PER_JOINT_9190,
                                    jointCount
                                            * Perf9190
                                            .FLOATS_PER_JOINT_9190);
                }
            } else if (!identical9193) {
                chunk.paletteUbo.getRawBuffer()
                        .loadFromFloatArray(0,
                                chunk.paletteFloats, 0,
                                entries * Perf9190
                                        .FLOATS_PER_JOINT_9190);
            }
            if (chunk.palettePrevFloats9193 == null) {
                chunk.palettePrevFloats9193 =
                        new float[Perf9191
                                .MAX_PALETTE_9191
                                * Perf9190
                                .FLOATS_PER_JOINT_9190];
            }
            if (!identical9193) {
                System.arraycopy(chunk.paletteFloats,
                        0,
                        chunk.palettePrevFloats9193,
                        0, entries * Perf9190
                                .FLOATS_PER_JOINT_9190);
            }
            chunk.paletteSkeleton = skeleton;
            chunk.palettePose = skeleton.poseVersion9190;
            long uploaded9193 = identical9193 ? 0
                    : dirtyPath9194 ? dirtyBytes9194
                            : totalBytes9193;
            Perf9191.paletteUploads9191++;
            Perf9191.paletteUploadBytes9191 +=
                    uploaded9193;
            Perf9193.paletteUploads9193++;
            Perf9193.paletteUploadBytes9193 +=
                    uploaded9193;
            if (dirtyPath9194) {
                Perf9193.paletteDirtyUploads9193++;
                Perf9193.paletteBytesSaved9193 +=
                        totalBytes9193
                                - dirtyBytes9194;
                Perf9194.paletteRunUploads9194++;
                Perf9194.paletteRuns9194 +=
                        runCount9194;
                Perf9194.paletteRunBytes9194 +=
                        dirtyBytes9194;
                Perf9194.paletteRunBytesSaved9194 +=
                        totalBytes9193
                                - dirtyBytes9194;
            } else if (!identical9193) {
                Perf9193.paletteFullUploads9193++;
            } else {
                Perf9193.paletteBytesSaved9193 +=
                        totalBytes9193;
            }
        } else {
            Perf9193.palettePoseSkips9193++;
        }
        Perf9191.paletteBinds9191++;
        Perf9193.paletteBinds9193++;
        if (dirtyPath9194) {
            boolean ran9194 = chunk.paletteUbo
                    .BindUniformRuns9194(rc, 2,
                            entries * Perf9190
                                    .BYTES_PER_JOINT_9190,
                            chunk.paletteRuns9194,
                            runCount9194,
                            Perf9190
                                    .BYTES_PER_JOINT_9190);
            if (!ran9194) {
                /* Buffer was recreated under us:
                 * the full upload already ran inside
                 * BindUniformRuns9194. */
                Perf9193.paletteDirtyUploads9193--;
                Perf9193.paletteFullUploads9193++;
                Perf9194.paletteRunUploads9194--;
            }
        } else {
            chunk.paletteUbo
                    .BindUniformDynamicRange9190(
                            rc, 2, entries
                                    * Perf9190
                                    .BYTES_PER_JOINT_9190,
                            recompute
                                    && !identical9193);
        }
        chunk.paletteBufferValid9193 = true;
        if (chunk.vao == null
                || chunk.vaoManager
                        != rc.getGlResourceManager()
                || chunk.vaoProgram != prog.getHandle()) {
            chunk.vao = new GLVertexArrayObject(
                    rc.getGlResourceManager(), 1);
            rc.getGlResourceManager()
                    .addCleanable(chunk);
            chunk.vaoManager = rc.getGlResourceManager();
            chunk.vaoProgram = prog.getHandle();
            chunk.vao.Bind(0);
            int stride = Perf9191.BYTES_PER_VERTEX_9191;
            if (prog.vPosition >= 0) {
                chunk.vbo.Bind20(rc, prog.vPosition, 3,
                        GLES20.GL_FLOAT, stride, 0);
            }
            if (prog.vNormal >= 0) {
                chunk.vbo.Bind20Normalized9191(rc,
                        prog.vNormal, 3, GLES20.GL_BYTE,
                        stride, 12);
            }
            if (prog.vTexCoord >= 0) {
                chunk.vbo.Bind20(rc, prog.vTexCoord, 2,
                        GLES20.GL_FLOAT, stride, 16);
            }
            if (riggedProg.vJoint >= 0) {
                chunk.vbo.Bind30Integer(rc,
                        riggedProg.vJoint, 4,
                        GLES20.GL_UNSIGNED_BYTE, stride,
                        24);
            }
            if (riggedProg.vWeight >= 0) {
                chunk.vbo.Bind20(rc, riggedProg.vWeight,
                        4, GLES20.GL_FLOAT, stride, 28);
            }
            chunk.ibo.BindElements20(rc);
            chunk.vao.Unbind();
        }
        chunk.vao.Bind(0);
        /* BUILD 9.195: GL buffers now hold the
         * geometry; free the CPU vertex/index
         * copies instead of retaining both. A dead
         * GL context is detected in tryDrawPass1
         * (manager identity) and fails open. */
        if (!chunk.uploaded9195) {
            chunk.uploaded9195 = true;
            chunk.manager9195 =
                    rc.getGlResourceManager();
            Perf9195.cpuBytesFreed9195 +=
                    chunk.vertexBytes.length
                    + (long) chunk.indices.length
                            * 4L;
            chunk.vertexBytes = new byte[0];
            chunk.indices = new int[0];
        }
    }

    /* BUILD 9.192 Phase 5 capability census:
     * once, render thread, only when the census
     * toggle or dev dump is on. Counters only;
     * no live compute/timer/multi-draw path. */
    private static void probeGpu9192() {
        if (Perf9192.p5Probes9192 > 0
                || !(Perf9192.gpuCensusEnabled9192()
                        || Perf9192.dumpEnabled9192)) {
            return;
        }
        Perf9192.p5Probes9192++;
        try {
            String version = GLES20.glGetString(
                    GLES20.GL_VERSION);
            String ext = GLES20.glGetString(
                    GLES20.GL_EXTENSIONS);
            if (version != null && (version.contains(
                    "OpenGL ES 3.1")
                    || version.contains(
                            "OpenGL ES 3.2"))) {
                Perf9192.p5Es319192++;
                Perf9192.p5Compute9192++;
            }
            if (ext != null) {
                if (ext.contains(
                        "EXT_disjoint_timer_query")) {
                    Perf9192.p5TimerQuery9192++;
                }
                if (ext.contains("EXT_multi_draw")
                        || ext.contains(
                                "GL_EXT_multi_draw")) {
                    Perf9192.p5MultiDraw9192++;
                }
            }
        } catch (Throwable t) {
            /* Census only; never fail a draw. */
        }
    }

    /* BUILD 9.192: verify -> packetise -> sort ->
     * execute. BUILD 9.194: alpha exclusion is
     * per FACE (Perf9194): opaque faces of an
     * alpha prim join the compiled opaque
     * packets; alpha-sensitive pass-1 faces
     * become ordered packets drawn after the
     * compiled opaque packets in exact prim/
     * face order, never sorted or merged across
     * a state change, with the exact compiled
     * staging (autoMask=false) that Nessa
     * device-confirmed in 9.192. Blended pass 2
     * + LEQUAL stays exact/ordered. */
    private static void drawCompiled9191(
            RenderContext rc, AvatarSkeleton skeleton,
            DrawableObject[] objects,
            DrawablePrim[] prims, int n,
            Compiled9191 compiled, int[] primFlags) {
        RiggedMeshProgram30 riggedProg =
                rc.currentRiggedMeshProgram;
        PrimProgram prog = rc.getCurPrimProgram();
        boolean wide = Perf9164.enabled9164();
        int totalFaces9194 = 0;
        for (int i = 0; i < n; i++) {
            totalFaces9194 += prims[i]
                    .outfitFaceCount9191();
        }
        /* Packet/flag arrays in reusable scratch
         * (one allocation per growth, not per
         * avatar draw); a re-entrant draw gets
         * its own. BUILD 9.194 extends the
         * scratch to the excluded/alpha flags. */
        int cap = Math.max(1, Math.max(
                compiled.faceCount,
                Math.max(totalFaces9194, n)));
        Scratch9193 sc = SCRATCH_9193.busy
                ? new Scratch9193() : SCRATCH_9193;
        sc.ensure9193(cap);
        sc.busy = true;
        try {
            boolean[] excludedNow = sc.excludedNow;
            boolean[] alphaFace = sc.alphaFace;
            int[] faceOffsets = sc.faceOffsets;
            for (int i = 0; i < totalFaces9194; i++) {
                alphaFace[i] = false;
                sc.aCountAt[i] = 0;
            }
            int faceCursor9194 = 0;
            for (int i = 0; i < n; i++) {
                prims[i].outfitBegin9191();
                primFlags[i] = 0;
                int faces = prims[i]
                        .outfitFaceCount9191();
                faceOffsets[i] = faceCursor9194;
                faceCursor9194 += faces;
                TextureAnimState anim = objects[i]
                        .getObjInfo() == null ? null
                        : objects[i].getObjInfo()
                                .getTextureAnim();
                boolean animated = anim != null
                        && anim.isOn();
                excludedNow[i] =
                        compiled.primExcluded[i]
                                || animated;
                if (!excludedNow[i]) {
                    /* Alpha pre-pass, per face. */
                    boolean alphaPrim = false;
                    boolean packetAlpha = false;
                    boolean liveMedia = false;
                    int opaqueFaces = 0;
                    for (int f = 0; f < faces; f++) {
                        int cls = prims[i]
                                .outfitFaceAlphaClass9192(
                                        f);
                        DrawableFaceTexture tex =
                                prims[i]
                                .outfitFaceTex9191(f);
                        if (tex != null && tex
                                .isLiveMediaFace()) {
                            liveMedia = true;
                        }
                        if (cls == 0) {
                            opaqueFaces++;
                        } else {
                            alphaPrim = true;
                            Perf9192.alphaFaces9192++;
                            if (cls == 1) {
                                Perf9192
                                .alphaAutoMaskFaces9192++;
                            } else if (cls == 2) {
                                Perf9192
                                .alphaCutoffFaces9192++;
                            } else {
                                Perf9192
                                .alphaBlendedFaces9192++;
                            }
                            if (Perf9194
                                    .alphaPacket9194(
                                            true,
                                            animated,
                                            false,
                                            cls)) {
                                packetAlpha = true;
                                alphaFace[
                                        faceOffsets[i]
                                                + f]
                                        = true;
                            }
                        }
                    }
                    if (alphaPrim && liveMedia) {
                        /* Live media keeps the whole
                         * prim on the exact path. */
                        excludedNow[i] = true;
                        for (int f = 0;
                                f < faces; f++) {
                            alphaFace[faceOffsets[i]
                                    + f] = false;
                        }
                        Perf9192.alphaPrimsExact9192++;
                        Perf9194
                        .alphaExactFallbackPrims9194++;
                    } else if (alphaPrim) {
                        Perf9194
                        .alphaPrimsPacketised9194++;
                        Perf9194
                        .alphaOpaqueFacesCompiled9194
                                += opaqueFaces;
                        Perf9192
                        .alphaCompiledFaces9192
                                += opaqueFaces;
                        if (!packetAlpha) {
                            /* Blended-only prim: its
                             * opaque faces compile,
                             * blended faces stay in
                             * exact pass 2. */
                        }
                    } else {
                        Perf9192
                        .alphaCompiledFaces9192
                                += faces;
                    }
                }
            }
            faceOffsets[n] = faceCursor9194;
            DrawablePrim.outfitEntryStage9191(rc);
            GLES20.glUniformMatrix4fv(
                    riggedProg.uBindShapeMatrix, 1,
                    false, IDENTITY_4X4_9191, 0);
            if (riggedProg.uBindNormalMatrix >= 0) {
                GLES20.glUniformMatrix3fv(
                        riggedProg.uBindNormalMatrix,
                        1, false,
                        IDENTITY_3X3_9191, 0);
            }
            Perf9191.compiledDraws9191++;
            Perf9191.compiledGroups9191 +=
                    compiled.groupCount;
            Perf9191.compiledFaces9191 +=
                    compiled.faceCount;
            Perf9192.p4Clusters9192 +=
                    compiled.groupCount;
            long[] keys = sc.keys;
            int[] pChunk = sc.pChunk;
            int[] pPrim = sc.pPrim;
            int[] pFace = sc.pFace;
            int[] pOffset = sc.pOffset;
            int[] pCount = sc.pCount;
            int[] pHash = sc.pHash;
            int packets = 0;
            for (int ci = 0;
                    ci < compiled.chunks.length;
                    ci++) {
                for (Group9191 group
                        : compiled.chunks[ci]
                                .groups) {
                    packets = verifyGroup9192(rc,
                            prims, excludedNow,
                            group, wide, primFlags,
                            ci, keys, pChunk, pPrim,
                            pFace, pOffset, pCount,
                            pHash, packets, sc);
                }
            }
            Perf9192.packets9192 += packets;
            Perf9193.packetsBefore9193 += packets;
            if (packets > 1) {
                java.util.Arrays.sort(keys, 0,
                        packets);
                Perf9192.packetSorts9192++;
            }
            /* BUILD 9.193 merge: adjacent sorted
             * packets with identical exact state,
             * same chunk, same cull and contiguous
             * ranges become one range draw. The
             * value-based sort hash (9193) lets
             * same-state fallback faces meet. */
            int[] mChunk = sc.mChunk;
            int[] mPrim = sc.mPrim;
            int[] mFace = sc.mFace;
            int[] mOffset = sc.mOffset;
            int[] mCount = sc.mCount;
            int[] mHash = sc.mHash;
            int merged = 0;
            for (int k = 0; k < packets; k++) {
                int seq = (int) (keys[k]
                        & 0xFFFFFFFFL);
                int ci = pChunk[seq];
                int pi = pPrim[seq];
                int fi = pFace[seq];
                if (merged > 0) {
                    int last = merged - 1;
                    boolean sameChunk =
                            mChunk[last] == ci;
                    boolean hashEqual =
                            mHash[last]
                                    == pHash[seq];
                    boolean contiguous =
                            mOffset[last]
                                    + mCount[last]
                                    == pOffset[seq];
                    boolean sameCull = prims[
                            mPrim[last]]
                            .outfitCullOff9191(
                                    mFace[last])
                            == prims[pi]
                                    .outfitCullOff9191(
                                            fi);
                    boolean exact = false;
                    boolean suppressed = true;
                    if (sameChunk && hashEqual
                            && contiguous
                            && sameCull) {
                        DrawableFaceTexture tA =
                                prims[mPrim[last]]
                                .outfitFaceTex9191(
                                        mFace[last]);
                        DrawableFaceTexture tB =
                                prims[pi]
                                .outfitFaceTex9191(
                                        fi);
                        suppressed = (tA != null
                                && tA
                                .suppressPlaceholderDraw())
                                || (tB != null
                                && tB
                                .suppressPlaceholderDraw());
                        exact = !suppressed
                                && prims[mPrim[last]]
                                .outfitSameStatic9191(
                                        prims[pi],
                                        mFace[last],
                                        fi)
                                && prims[mPrim[last]]
                                .outfitDiffuseLoaded9192(
                                        mFace[last])
                                        == prims[pi]
                                        .outfitDiffuseLoaded9192(
                                                fi)
                                && prims[mPrim[last]]
                                .outfitMapsAgree9191(
                                        mFace[last],
                                        prims[pi],
                                        fi);
                    }
                    if (Perf9193.mergeable9193(
                            sameChunk, hashEqual,
                            exact, sameCull,
                            contiguous,
                            suppressed)) {
                        mCount[last] += pCount[seq];
                        continue;
                    }
                }
                mChunk[merged] = ci;
                mPrim[merged] = pi;
                mFace[merged] = fi;
                mOffset[merged] = pOffset[seq];
                mCount[merged] = pCount[seq];
                mHash[merged] = pHash[seq];
                merged++;
            }
            Perf9193.packetsAfter9193 += merged;
            Perf9193.mergeDrawsSaved9193 +=
                    packets - merged;
            probe9193(rc);
            /* Batch executor: consecutive merged
             * packets sharing chunk, staged state
             * and cull submit as one batch (native
             * indirect/multi where available, exact
             * Java loop otherwise). State staging
             * and suppression semantics are 9.192's. */
            int boundChunk = -1;
            int prevPrim = -1;
            int prevFace = -1;
            int batchStart = -1;
            int batchEnd = -1;
            int batchChunk = -1;
            boolean batchCull = false;
            for (int k = 0; k < merged; k++) {
                int ci = mChunk[k];
                if (ci != boundChunk) {
                    flushBatch9193(rc, sc,
                            batchStart, batchEnd,
                            batchCull, compiled,
                            batchChunk);
                    batchStart = -1;
                    if (boundChunk >= 0) {
                        GLES30.glBindVertexArray(0);
                    }
                    bindChunk9191(rc, skeleton,
                            riggedProg, prog,
                            compiled.chunks[ci]);
                    boundChunk = ci;
                    Perf9192.packetChunkBinds9192++;
                    Perf9192.packetGlCalls9192++;
                } else {
                    Perf9192
                            .packetChunkBindsSaved9192++;
                    Perf9192.packetGlCallsSaved9192++;
                }
                DrawablePrim prim = prims[mPrim[k]];
                DrawableFaceTexture pTex = prim
                        .outfitFaceTex9191(mFace[k]);
                boolean stateSame = prevPrim >= 0
                        && !(pTex != null && pTex
                                .suppressPlaceholderDraw())
                        && prims[prevPrim]
                                .outfitSameStatic9191(
                                        prim, prevFace,
                                        mFace[k])
                        && prims[prevPrim]
                                .outfitDiffuseLoaded9192(
                                        prevFace)
                                == prim
                                .outfitDiffuseLoaded9192(
                                        mFace[k])
                        && prims[prevPrim]
                                .outfitMapsAgree9191(
                                        prevFace, prim,
                                        mFace[k]);
                if (stateSame) {
                    Perf9192.packetStateSkipped9192++;
                    Perf9192.packetGlCallsSaved9192++;
                    Perf9193.stateSkipped9193++;
                } else {
                    flushBatch9193(rc, sc,
                            batchStart, batchEnd,
                            batchCull, compiled,
                            batchChunk);
                    batchStart = -1;
                    if (prim.outfitStageFace9191(rc,
                            prog, mFace[k])) {
                        /* Suppression appeared
                         * between verify and
                         * execute: skip, fail-open. */
                        prevPrim = -1;
                        continue;
                    }
                    Perf9192.packetStateStaged9192++;
                    Perf9192.packetGlCalls9192++;
                    Perf9193.stateStaged9193++;
                    prevPrim = mPrim[k];
                    prevFace = mFace[k];
                }
                boolean cull = prim
                        .outfitCullOff9191(mFace[k]);
                if (batchStart >= 0
                        && (cull != batchCull
                                || ci != batchChunk)) {
                    flushBatch9193(rc, sc,
                            batchStart, batchEnd,
                            batchCull, compiled,
                            batchChunk);
                    batchStart = -1;
                }
                if (batchStart < 0) {
                    batchStart = k;
                    batchChunk = ci;
                    batchCull = cull;
                }
                batchEnd = k + 1;
            }
            flushBatch9193(rc, sc, batchStart,
                    batchEnd, batchCull, compiled,
                    batchChunk);
            if (boundChunk >= 0) {
                GLES30.glBindVertexArray(0);
            }
            /* BUILD 9.194: ordered alpha packets
             * after the compiled opaque packets
             * (body depth first, then layer), in
             * exact prim/face order. */
            drawAlphaPackets9194(rc, skeleton,
                    riggedProg, prog, prims, n,
                    compiled, sc);
            /* Exact excluded prims last, inside
             * the scratch guard so a re-entrant
             * compiled draw cannot overwrite the
             * excluded flags mid-loop (9.194). */
            rc.noteOutfitPaletteBound9191();
            for (int i = 0; i < n; i++) {
                if (excludedNow[i]) {
                    primFlags[i] = objects[i]
                            .DrawRigged30(rc, 1);
                    Perf9191
                    .exactExcludedDraws9191++;
                }
            }
        } finally {
            sc.busy = false;
        }
    }

    /* Verify one group exactly as 9.191 did and
     * emit packets instead of drawing. Returns the
     * new packet count. */
    private static int verifyGroup9192(
            RenderContext rc, DrawablePrim[] prims,
            boolean[] excludedNow, Group9191 group,
            boolean wide, int[] primFlags, int chunk,
            long[] keys, int[] pChunk, int[] pPrim,
            int[] pFace, int[] pOffset, int[] pCount,
            int[] pHash, int packets,
            Scratch9193 sc) {
        int faceCount = group.faces.length;
        /* BUILD 9.194: reusable verify masks. */
        int[] masks = sc.masks;
        Perf9194.scratchReuse9194++;
        boolean anyExcluded = false;
        boolean anyPass1 = false;
        boolean allPass1 = true;
        boolean masksAgree = true;
        boolean autoAgree = true;
        boolean anySuppressed = false;
        boolean anyLiveMedia = false;
        boolean mapsAgree = true;
        Face9191 head = group.faces[0];
        DrawablePrim headPrim = prims[head.primIndex];
        int headMask = 0;
        boolean headAuto = false;
        boolean headSeen = false;
        for (int i = 0; i < faceCount; i++) {
            Face9191 face = group.faces[i];
            if (excludedNow[face.primIndex]) {
                anyExcluded = true;
                masks[i] = 0;
                continue;
            }
            int alphaSlot9194 =
                    sc.faceOffsets[face.primIndex]
                            + face.face;
            if (sc.alphaFace[alphaSlot9194]) {
                /* BUILD 9.194: alpha-sensitive
                 * pass-1 face -- excluded from the
                 * sorted opaque packets, recorded
                 * for the ordered alpha packets.
                 * Mask recording matches the exact
                 * loop (pass-2 scheduling). */
                DrawablePrim alphaPrim =
                        prims[face.primIndex];
                int alphaMask = alphaPrim
                        .outfitFaceMask9191(
                                face.face);
                masks[i] = alphaMask;
                primFlags[face.primIndex]
                        |= alphaMask;
                alphaPrim.outfitRecordMask9191(rc,
                        face.face, alphaMask);
                sc.aChunkAt[alphaSlot9194] = chunk;
                sc.aOffsetAt[alphaSlot9194] =
                        face.indexOffset;
                sc.aCountAt[alphaSlot9194] =
                        face.indexCount;
                anyExcluded = true;
                continue;
            }
            DrawablePrim prim = prims[face.primIndex];
            int mask = prim.outfitFaceMask9191(face.face);
            boolean auto = prim.outfitFaceAuto9191(
                    face.face);
            masks[i] = mask;
            primFlags[face.primIndex] |= mask;
            prim.outfitRecordMask9191(rc, face.face,
                    mask);
            if (!headSeen) {
                headSeen = true;
                head = face;
                headPrim = prim;
                headMask = mask;
                headAuto = auto;
            } else {
                if (mask != headMask) {
                    masksAgree = false;
                }
                if (auto != headAuto) {
                    autoAgree = false;
                }
                if (!headPrim.outfitMapsAgree9191(
                        head.face, prim, face.face)) {
                    mapsAgree = false;
                }
            }
            if ((mask & 1) != 0) {
                anyPass1 = true;
            } else {
                allPass1 = false;
            }
            DrawableFaceTexture tex =
                    prim.outfitFaceTex9191(face.face);
            if (tex != null
                    && tex.suppressPlaceholderDraw()) {
                anySuppressed = true;
            }
            if (tex != null && tex.isLiveMediaFace()) {
                anyLiveMedia = true;
            }
        }
        if (!headSeen) {
            Perf9191.fallbackReasons9191[
                    Perf9191.FB_EXCLUDED_9191]++;
            return packets;
        }
        int outcome = anyExcluded
                ? (anyPass1
                        ? Perf9191.GROUP_FALLBACK_9191
                        : Perf9191.GROUP_SKIP_9191)
                : Perf9191.groupOutcome9191(allPass1,
                        anyPass1, masksAgree, autoAgree,
                        anySuppressed, anyLiveMedia,
                        mapsAgree, group.material, wide);
        if (outcome == Perf9191.GROUP_SKIP_9191) {
            Perf9191.skippedGroups9191++;
            Perf9191.skippedFaces9191 += faceCount;
            return packets;
        }
        if (outcome == Perf9191.GROUP_DRAW_9191
                && group.indexCount > 0) {
            packets = emitPacket9192(keys, pChunk,
                    pPrim, pFace, pOffset, pCount,
                    pHash, packets, chunk,
                    head.primIndex, head.face,
                    group.indexOffset,
                    group.indexCount,
                    headPrim.outfitStateHash9193(
                            head.face));
            Perf9191.groupDraws9191++;
            Perf9191.groupFaces9191 += faceCount;
            return packets;
        }
        int reason;
        if (anyExcluded) {
            reason = Perf9191.FB_EXCLUDED_9191;
        } else if (!allPass1) {
            reason = Perf9191.FB_MIXED_9191;
        } else if (!masksAgree) {
            reason = Perf9191.FB_MASK_9191;
        } else if (!autoAgree) {
            reason = Perf9191.FB_AUTO_9191;
        } else if (anySuppressed) {
            reason = Perf9191.FB_SUPPRESSED_9191;
        } else if (anyLiveMedia) {
            reason = Perf9191.FB_MEDIA_9191;
        } else if (!mapsAgree) {
            reason = Perf9191.FB_MAPS_9191;
        } else {
            reason = Perf9191.FB_WIDE_9191;
        }
        Perf9191.fallbackReasons9191[reason]++;
        for (int i = 0; i < faceCount; i++) {
            Face9191 face = group.faces[i];
            if (excludedNow[face.primIndex]
                    || sc.alphaFace[
                            sc.faceOffsets[
                                    face.primIndex]
                                    + face.face]
                    || (masks[i] & 1) == 0
                    || face.indexCount <= 0) {
                continue;
            }
            DrawablePrim prim = prims[face.primIndex];
            packets = emitPacket9192(keys, pChunk,
                    pPrim, pFace, pOffset, pCount,
                    pHash, packets, chunk,
                    face.primIndex, face.face,
                    face.indexOffset, face.indexCount,
                    prim.outfitStateHash9193(
                            face.face));
            Perf9191.faceFallbackDraws9191++;
        }
        return packets;
    }

    private static int emitPacket9192(long[] keys,
            int[] pChunk, int[] pPrim, int[] pFace,
            int[] pOffset, int[] pCount, int[] pHash,
            int packets, int chunk, int prim,
            int face, int offset, int count,
            int stateHash) {
        keys[packets] = Perf9192.packetKey9192(chunk,
                stateHash, packets);
        pChunk[packets] = chunk;
        pPrim[packets] = prim;
        pFace[packets] = face;
        pOffset[packets] = offset;
        pCount[packets] = count;
        pHash[packets] = stateHash;
        return packets + 1;
    }

    /* BUILD 9.193 reusable packet scratch +
     * batch submission (Perf9193). Render thread
     * only; the busy flag keeps a re-entrant
     * compiled draw on its own arrays. */
    static final class Scratch9193 {
        long[] keys = new long[0];
        int[] pChunk = new int[0];
        int[] pPrim = new int[0];
        int[] pFace = new int[0];
        int[] pOffset = new int[0];
        int[] pCount = new int[0];
        int[] pHash = new int[0];
        int[] mChunk = new int[0];
        int[] mPrim = new int[0];
        int[] mFace = new int[0];
        int[] mOffset = new int[0];
        int[] mCount = new int[0];
        int[] mHash = new int[0];
        int[] cmds = new int[0];
        java.nio.ByteBuffer cmdBuf;
        boolean busy;
        /* BUILD 9.194 scratch: excluded/alpha
         * flags, alpha packet ranges by
         * (prim,face) slot, verify masks. */
        boolean[] excludedNow = new boolean[0];
        boolean[] alphaFace = new boolean[0];
        int[] faceOffsets = new int[0];
        int[] aChunkAt = new int[0];
        int[] aOffsetAt = new int[0];
        int[] aCountAt = new int[0];
        int[] masks = new int[0];

        void ensure9193(int cap) {
            if (keys.length >= cap
                    && faceOffsets.length > cap) {
                Perf9194.scratchReuse9194++;
                return;
            }
            Perf9194.scratchGrow9194++;
            int n = Math.max(cap, keys.length * 2);
            keys = new long[n];
            pChunk = new int[n];
            pPrim = new int[n];
            pFace = new int[n];
            pOffset = new int[n];
            pCount = new int[n];
            pHash = new int[n];
            mChunk = new int[n];
            mPrim = new int[n];
            mFace = new int[n];
            mOffset = new int[n];
            mCount = new int[n];
            mHash = new int[n];
            cmds = new int[n * 5];
            cmdBuf = java.nio.ByteBuffer
                    .allocateDirect(n * 20)
                    .order(java.nio.ByteOrder
                            .nativeOrder());
            excludedNow = new boolean[n];
            alphaFace = new boolean[n];
            faceOffsets = new int[n + 1];
            aChunkAt = new int[n];
            aOffsetAt = new int[n];
            aCountAt = new int[n];
            masks = new int[n];
        }
    }

    private static final Scratch9193 SCRATCH_9193 =
            new Scratch9193();
    private static GLResourceManager probeManager9193;
    private static boolean es31_9193;
    private static boolean multiExt9193;
    private static int indirectBuffer9193;

    /* Capability probe once per GL context:
     * ES 3.1 from the version string, indirect /
     * multi-draw entry points from the native
     * resolver. Census counters mirror the live
     * state; multiExt=0 on Nessa's S24 Ultra is
     * the expected, honest result. */
    private static void probe9193(RenderContext rc) {
        if (probeManager9193
                == rc.getGlResourceManager()) {
            return;
        }
        probeManager9193 = rc.getGlResourceManager();
        indirectBuffer9193 = 0;
        DrawExec9193.resetForContext9193();
        Perf9193.probes9193++;
        try {
            String version = GLES20.glGetString(
                    GLES20.GL_VERSION);
            es31_9193 = version != null
                    && (version.contains(
                            "OpenGL ES 3.1")
                            || version.contains(
                                    "OpenGL ES 3.2"));
        } catch (Throwable t) {
            es31_9193 = false;
        }
        int bits = DrawExec9193.probeBits9193();
        /* BUILD 9.195: a resolved multi-draw entry
         * point is NOT proof the extension exists
         * (eglGetProcAddress returns a stub on the
         * S24 Ultra: scan 62/63 multiExt=1 while
         * the GL_EXTENSIONS census said absent,
         * and 8,595 alpha draws went to that stub
         * -- the black avatar). Multi-draw only
         * when GL_EXTENSIONS advertises it. */
        boolean multiAdvertised9195 = false;
        try {
            String ext9195 = GLES20.glGetString(
                    GLES20.GL_EXTENSIONS);
            multiAdvertised9195 = ext9195 != null
                    && ext9195.contains(
                            "GL_EXT_multi_draw_indirect");
        } catch (Throwable t) {
            multiAdvertised9195 = false;
        }
        multiExt9193 = Perf9195
                .multiDrawAllowed9195(
                        multiAdvertised9195,
                        (bits & 2) != 0);
        if ((bits & 2) != 0 && !multiExt9193) {
            Perf9195.multiBlocked9195++;
        }
        Perf9193.es31_9193 = es31_9193 ? 1 : 0;
        Perf9193.multiExt9193 =
                multiExt9193 ? 1 : 0;
    }

    private static int indirectBuffer9193() {
        if (indirectBuffer9193 == 0) {
            int[] id = new int[1];
            GLES30.glGenBuffers(1, id, 0);
            indirectBuffer9193 = id[0];
        }
        return indirectBuffer9193;
    }

    /* Submit one batch [start,end) of merged
     * packets sharing chunk/state/cull. Native
     * indirect/multi/direct in one JNI call when
     * available and the batch has 2+ draws; any
     * failure latches native off and redraws the
     * batch by the exact Java loop. */
    private static boolean flushBatch9193(
            RenderContext rc, Scratch9193 sc,
            int start, int end, boolean cullOff,
            Compiled9191 compiled, int chunk) {
        return flushBatch9195(rc, sc, start, end,
                cullOff, compiled, chunk, true);
    }

    /* BUILD 9.195: allowNative=false forces the
     * exact Java loop (alpha packets); opaque
     * packets keep the native/indirect path. */
    private static boolean flushBatch9195(
            RenderContext rc, Scratch9193 sc,
            int start, int end, boolean cullOff,
            Compiled9191 compiled, int chunk,
            boolean allowNative) {
        int n = end - start;
        if (start < 0 || n <= 0 || chunk < 0) {
            return false;
        }
        Perf9193.batches9193++;
        Perf9193.batchDraws9193 += n;
        boolean cullWasOn = cullOff
                && rc.cullWasOn9190(false);
        if (cullWasOn) {
            GLES20.glDisable(GLES20.GL_CULL_FACE);
            rc.noteCullSet9190(false);
        }
        try {
            int mode = n >= 2 && allowNative
                    ? Perf9193.batchMode9193(
                            DrawExec9193
                                    .available9193(),
                            es31_9193, multiExt9193)
                    : Perf9193.MODE_JAVA_9193;
            boolean done = false;
            if (mode != Perf9193.MODE_JAVA_9193) {
                for (int i = 0; i < n; i++) {
                    Perf9193.indirectCmd9193(
                            sc.cmds, i * 5,
                            sc.mCount[start + i],
                            sc.mOffset[start + i]);
                }
                if (Perf9193.validateCmds9193(
                        sc.cmds, n,
                        compiled.chunks[chunk]
                                .indexCount9195)) {
                    sc.cmdBuf.clear();
                    sc.cmdBuf.asIntBuffer().put(
                            sc.cmds, 0, n * 5);
                    int id = mode >= Perf9193
                            .MODE_INDIRECT_9193
                            ? indirectBuffer9193()
                            : 0;
                    int r = DrawExec9193
                            .execute9193(sc.cmdBuf,
                                    n, id, mode);
                    if (r == n) {
                        done = true;
                        Perf9193.nativeBatches9193++;
                        Perf9193.nativeDraws9193 += n;
                        if (mode >= Perf9193
                                .MODE_INDIRECT_9193) {
                            Perf9193
                                    .indirectDraws9193
                                    += n;
                        }
                        if (mode == Perf9193
                                .MODE_MULTI_9193) {
                            Perf9193.multiDraws9193
                                    += n;
                        }
                    }
                }
                if (!done) {
                    Perf9193.nativeFallbacks9193++;
                    DrawExec9193.latchOff9193();
                }
            }
            if (!done) {
                for (int i = 0; i < n; i++) {
                    GLES20.glDrawElements(
                            GLES20.GL_TRIANGLES,
                            sc.mCount[start + i],
                            GLES30.GL_UNSIGNED_INT,
                            sc.mOffset[start + i]
                                    * 4);
                }
                Perf9193.javaDraws9193 += n;
            }
            Perf9192.packetDraws9192 += n;
            Perf9192.packetGlCalls9192 +=
                    done ? 1 : n;
            return done;
        } finally {
            if (cullWasOn) {
                GLES20.glEnable(
                        GLES20.GL_CULL_FACE);
                rc.noteCullSet9190(true);
            }
        }
    }

    /* BUILD 9.194: ordered alpha packets. Exact
     * prim order then face order, after the
     * compiled opaque packets; never sorted,
     * never merged across a state change.
     * Consecutive packets sharing chunk, exact
     * state and cull batch through the 9.193
     * native/indirect executor (each packet
     * keeps its own range/command). Staging is
     * outfitStageFace9191 -- the exact compiled
     * staging, autoMask=false (Perf9192) -- so
     * sheer/lace/LaraX identity is the 9.192
     * device-confirmed look. Placeholder
     * suppression skips exactly as the exact
     * loop does. */
    private static void drawAlphaPackets9194(
            RenderContext rc, AvatarSkeleton skeleton,
            RiggedMeshProgram30 riggedProg,
            PrimProgram prog, DrawablePrim[] prims,
            int n, Compiled9191 compiled,
            Scratch9193 sc) {
        int boundChunk = -1;
        int prevPrim = -1;
        int prevFace = -1;
        int batchStart = -1;
        int batchEnd = 0;
        int batchChunk = -1;
        boolean batchCull = false;
        int cursor = 0;
        for (int i = 0; i < n; i++) {
            int faces = prims[i]
                    .outfitFaceCount9191();
            for (int f = 0; f < faces; f++) {
                int slot = sc.faceOffsets[i] + f;
                if (!sc.alphaFace[slot]
                        || sc.aCountAt[slot] <= 0) {
                    continue;
                }
                Perf9194.alphaPackets9194++;
                int ci = sc.aChunkAt[slot];
                if (ci != boundChunk) {
                    flushAlphaBatch9194(rc, sc,
                            batchStart, batchEnd,
                            batchCull, compiled,
                            batchChunk);
                    batchStart = -1;
                    if (boundChunk >= 0) {
                        GLES30.glBindVertexArray(0);
                    }
                    bindChunk9191(rc, skeleton,
                            riggedProg, prog,
                            compiled.chunks[ci]);
                    boundChunk = ci;
                    Perf9192.packetChunkBinds9192++;
                    Perf9192.packetGlCalls9192++;
                }
                DrawablePrim prim = prims[i];
                DrawableFaceTexture pTex = prim
                        .outfitFaceTex9191(f);
                boolean suppressed = pTex != null
                        && pTex
                        .suppressPlaceholderDraw();
                boolean cull = prim
                        .outfitCullOff9191(f);
                boolean exactSame = prevPrim >= 0
                        && prims[prevPrim]
                                .outfitSameStatic9191(
                                        prim, prevFace,
                                        f)
                        && prims[prevPrim]
                                .outfitDiffuseLoaded9192(
                                        prevFace)
                                == prim
                                .outfitDiffuseLoaded9192(
                                        f)
                        && prims[prevPrim]
                                .outfitMapsAgree9191(
                                        prevFace, prim,
                                        f);
                boolean batchable = batchStart >= 0
                        && Perf9194
                                .alphaBatchable9194(
                                        ci
                                                == batchChunk,
                                        exactSame,
                                        cull
                                                == batchCull,
                                        suppressed);
                if (!batchable) {
                    flushAlphaBatch9194(rc, sc,
                            batchStart, batchEnd,
                            batchCull, compiled,
                            batchChunk);
                    batchStart = -1;
                    if (prim.outfitStageFace9191(rc,
                            prog, f)) {
                        Perf9194
                        .alphaSuppressed9194++;
                        prevPrim = -1;
                        continue;
                    }
                    Perf9194.alphaStateStaged9194++;
                    Perf9192.packetStateStaged9192++;
                    prevPrim = i;
                    prevFace = f;
                    batchStart = cursor;
                    batchChunk = ci;
                    batchCull = cull;
                } else {
                    Perf9194.alphaStateSkipped9194++;
                    Perf9192
                    .packetStateSkipped9192++;
                }
                sc.mChunk[cursor] = ci;
                sc.mPrim[cursor] = i;
                sc.mFace[cursor] = f;
                sc.mOffset[cursor] =
                        sc.aOffsetAt[slot];
                sc.mCount[cursor] =
                        sc.aCountAt[slot];
                cursor++;
                batchEnd = cursor;
                Perf9194.alphaPacketDraws9194++;
            }
        }
        flushAlphaBatch9194(rc, sc, batchStart,
                batchEnd, batchCull, compiled,
                batchChunk);
        if (boundChunk >= 0) {
            GLES30.glBindVertexArray(0);
        }
    }

    private static void flushAlphaBatch9194(
            RenderContext rc, Scratch9193 sc,
            int start, int end, boolean cullOff,
            Compiled9191 compiled, int chunk) {
        if (start < 0 || end <= start
                || chunk < 0) {
            return;
        }
        /* BUILD 9.195: alpha packets draw by the
         * exact Java loop, never native -- the
         * 9.194 native alpha submission is what
         * turned the avatar black. */
        boolean nativeDone = Perf9195
                .alphaNativeAllowed9195()
                && flushBatch9195(rc, sc,
                        start, end, cullOff,
                        compiled, chunk, true);
        if (!nativeDone) {
            flushBatch9195(rc, sc, start, end,
                    cullOff, compiled, chunk,
                    false);
            Perf9195.alphaJavaForced9195 +=
                    end - start;
        }
        Perf9194.alphaBatches9194++;
        if (nativeDone) {
            Perf9194.alphaNativeDraws9194 +=
                    end - start;
        } else {
            Perf9194.alphaJavaDraws9194 +=
                    end - start;
        }
    }

    /* One compiled range draw with the exact cull
     * save/restore grouped rigged uses (9.190 cull
     * shadow). Index type is always 32-bit. */
    private static void drawRange9191(
            RenderContext rc, DrawablePrim prim,
            int face, int indexOffset, int indexCount) {
        boolean cullOff = prim.outfitCullOff9191(face);
        boolean cullWasOn = cullOff
                && rc.cullWasOn9190(false);
        if (cullWasOn) {
            GLES20.glDisable(GLES20.GL_CULL_FACE);
            rc.noteCullSet9190(false);
        }
        try {
            GLES20.glDrawElements(GLES20.GL_TRIANGLES,
                    indexCount, GLES30.GL_UNSIGNED_INT,
                    indexOffset * 4);
        } finally {
            if (cullWasOn) {
                GLES20.glEnable(GLES20.GL_CULL_FACE);
                rc.noteCullSet9190(true);
            }
        }
    }
}
