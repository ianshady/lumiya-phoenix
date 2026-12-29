package com.lumiyaviewer.lumiya.render.drawable;

import android.opengl.GLES30;
import com.lumiyaviewer.lumiya.render.DrawableObject;
import com.lumiyaviewer.lumiya.render.Perf9179;
import com.lumiyaviewer.lumiya.render.RenderContext;
import com.lumiyaviewer.lumiya.render.glres.buffers.GLLoadableBuffer;
import com.lumiyaviewer.lumiya.render.shaders.PrimProgram;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectInfo;
import com.lumiyaviewer.rawbuffers.DirectByteBuffer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/* BUILD 9.179: static spatial-cell merged
 * batches, opaque pass first, default OFF.
 *
 * Classic pass-1-only faces of static world
 * objects group by 16 m cell + exact submission
 * state (DrawablePrim.mergeFaceKey9179 hash,
 * then exact representative comparison -- a hash
 * collision separates, never merges wrong).
 * Member geometry is baked to world space
 * (prim.vsh: world = uObjWorldMatrix *
 * (vPosition * uObjCoordScale); normal =
 * normalize(uObjWorldMatrix * (vNormal /
 * scale))) and submitted once per batch under
 * identity object matrix / unit scale with the
 * representative face's staged state. Member
 * faces are skipped in the per-object loop via
 * DrawableObject's merged-skip mask, set only
 * for batches actually submitted, so any group
 * failure fails open to the exact per-object
 * draw. Membership and the member signature are
 * rebuilt every frame: object update, move or
 * delete changes membership/signature and the
 * cached buffers rebuild next frame; unchanged
 * groups reuse their buffers.
 *
 * Scope: normal-view scene pass 1, GL20/GL30
 * fast path only. Shadow, glow, blended, HUD,
 * VR eye and impostor capture never enter.
 * Worn, animated linksets / true animesh,
 * rigged, flexi, TextureAnim, live media,
 * picked, far-proxy candidates, occlusion-
 * culled and already-instanced objects are
 * excluded; material/PBR and glow faces are
 * excluded per face. Toggle OFF returns before
 * any grouping, skip or GL work: exact prior
 * submission. Render-thread confined. */
public final class StaticCellMerge9179 {
    private static final int MAX_CACHE9179 = 4096;
    private static final int MAX_VERTS9179 = 262144;
    private static final int MAX_INDICES9179 = 786432;

    private static boolean wasOn9179;
    private static final ArrayList<DrawableObject>
            touched9179 = new ArrayList<>();
    private static final HashMap<Long, Cached9179>
            cache9179 = new HashMap<>();

    private StaticCellMerge9179() {
    }

    private static final class Member9179 {
        DrawableObject obj;
        DrawablePrim prim;
        int face;
    }

    private static final class Group9179 {
        long key;
        int cellX;
        int cellY;
        int cellZ;
        DrawablePrim repPrim;
        int repFace;
        final ArrayList<Member9179> members =
                new ArrayList<>();
    }

    private static final class Cached9179 {
        long signature;
        GLLoadableBuffer verts;
        GLLoadableBuffer tex;
        GLLoadableBuffer indices;
        int indexCount;
        int indexType;
    }

    private static void clearSkips9179() {
        for (DrawableObject obj : touched9179) {
            obj.clearMergedSkip9179();
        }
        touched9179.clear();
    }

    /* Called from the renderer opaque site after
     * occlusion culling and cross-object
     * instancing, before the per-object loop.
     * eyeView null is guaranteed by the caller. */
    public static void frame9179(RenderContext rc,
            List<DrawableObject> objects,
            int[] opaqueOrder,
            boolean[] occlusionCulled,
            boolean[] instancedDrawn,
            SLObjectInfo picked) {
        boolean on = Perf9179.mergeGate9179(
                Perf9179.enabled9179(), 1,
                rc.shadowCasterPass, rc.glowSourcePass,
                false, rc.getHasGL20());
        if (!on) {
            if (wasOn9179) {
                clearSkips9179();
                cache9179.clear();
                wasOn9179 = false;
            }
            return;
        }
        wasOn9179 = true;
        clearSkips9179();
        try {
            HashMap<Long, ArrayList<Group9179>>
                    buckets = new HashMap<>();
            ArrayList<Group9179> groups =
                    new ArrayList<>();
            long[] keyOut = new long[2];
            int size = objects.size();
            for (int k = 0; k < size; k++) {
                int i = opaqueOrder != null
                        && k < opaqueOrder.length
                        ? opaqueOrder[k] : k;
                if (i < 0 || i >= size) {
                    continue;
                }
                if (occlusionCulled != null
                        && i < occlusionCulled.length
                        && occlusionCulled[i]) {
                    continue;
                }
                if (instancedDrawn != null
                        && i < instancedDrawn.length
                        && instancedDrawn[i]) {
                    continue;
                }
                DrawableObject obj = objects.get(i);
                if (obj == null
                        || !obj.mergeCandidate9179(
                                picked)) {
                    continue;
                }
                DrawablePrim prim =
                        obj.getDrawablePrim();
                float[] wm = obj.getObjInfo()
                        .getWorldMatrix();
                int cx = Perf9179.cell9179(wm[12]);
                int cy = Perf9179.cell9179(wm[13]);
                int cz = Perf9179.cell9179(wm[14]);
                int faces = prim.mergeFaceCount9179();
                for (int f = 0; f < faces; f++) {
                    if (!prim.mergeFaceKey9179(rc, f,
                            keyOut)) {
                        continue;
                    }
                    long bucketKey = keyOut[0]
                            ^ (cx * 1000003L)
                            ^ (cy * 9176L)
                            ^ (cz * 131L);
                    ArrayList<Group9179> bucket =
                            buckets.get(bucketKey);
                    if (bucket == null) {
                        bucket = new ArrayList<>();
                        buckets.put(bucketKey, bucket);
                    }
                    Group9179 group = null;
                    for (Group9179 g : bucket) {
                        if (g.cellX == cx
                                && g.cellY == cy
                                && g.cellZ == cz
                                && g.key == keyOut[0]
                                && prim.sameMergeState9179(
                                        f, g.repPrim,
                                        g.repFace)) {
                            group = g;
                            break;
                        }
                    }
                    if (group == null) {
                        group = new Group9179();
                        group.key = keyOut[0];
                        group.cellX = cx;
                        group.cellY = cy;
                        group.cellZ = cz;
                        group.repPrim = prim;
                        group.repFace = f;
                        bucket.add(group);
                        groups.add(group);
                    }
                    Member9179 m = new Member9179();
                    m.obj = obj;
                    m.prim = prim;
                    m.face = f;
                    group.members.add(m);
                }
            }
            boolean anyDrawn = false;
            for (Group9179 group : groups) {
                Perf9179.noteGroup9179(
                        group.members.size());
                if (group.members.size() < 2) {
                    continue;
                }
                try {
                    if (drawGroup9179(rc, group)) {
                        anyDrawn = true;
                    }
                } catch (Throwable t) {
                    /* Fail open per group: no skip
                     * was set for an unsubmitted
                     * batch, so the per-object loop
                     * draws every member face. */
                    Perf9179.noteFallback9179();
                }
            }
            if (anyDrawn) {
                rc.clearFaceTexture();
                rc.stagedMaterialCache.invalidate();
            }
            if (cache9179.size() > MAX_CACHE9179) {
                cache9179.clear();
                Perf9179.noteFallback9179();
            }
        } catch (Throwable t) {
            clearSkips9179();
            Perf9179.noteFallback9179();
        }
    }

    private static boolean drawGroup9179(
            RenderContext rc, Group9179 group) {
        long[] parts = new long[
                group.members.size() * 8 + 4];
        int w = 0;
        parts[w++] = group.key;
        parts[w++] = group.cellX;
        parts[w++] = group.cellY;
        parts[w++] = group.cellZ;
        for (Member9179 m : group.members) {
            float[] wm = m.obj.getObjInfo()
                    .getWorldMatrix();
            float[] scale = m.obj.mergeScale9179();
            parts[w++] = System.identityHashCode(
                    m.obj);
            parts[w++] = System.identityHashCode(
                    m.prim);
            parts[w++] = m.face;
            long mh = 0L;
            for (int e = 0; e < 16; e++) {
                mh = mh * 31L
                        + Float.floatToIntBits(wm[e]);
            }
            parts[w++] = mh;
            parts[w++] = Float.floatToIntBits(
                    scale[0]) * 31L
                    + Float.floatToIntBits(scale[1]);
            parts[w++] = Float.floatToIntBits(
                    scale[2]);
            parts[w++] = m.prim.mergeTexEpoch9179(
                    m.face);
            parts[w++] = m.prim
                    .mergeSettingsEpoch9179();
        }
        long signature = Perf9179.signature9179(
                parts);
        long cacheKey = group.key
                ^ (group.cellX * 1000003L)
                ^ (group.cellY * 9176L)
                ^ (group.cellZ * 131L);
        Cached9179 cached = cache9179.get(cacheKey);
        if (cached != null
                && cached.signature == signature) {
            Perf9179.noteReuse9179();
        } else {
            cached = buildGroup9179(rc, group);
            if (cached == null) {
                Perf9179.noteFallback9179();
                return false;
            }
            cached.signature = signature;
            cache9179.put(cacheKey, cached);
            Perf9179.noteRebuild9179();
        }
        PrimProgram prog = rc.getPrimOpaqueProgram();
        if (prog == null) {
            Perf9179.noteFallback9179();
            return false;
        }
        rc.applyPrimProgram9131(prog, 1, false,
                false);
        rc.glObjWorldApplyMatrix(
                prog.uObjWorldMatrix);
        if (!group.repPrim.stageMergedFace9179(rc,
                group.repFace)) {
            Perf9179.noteFallback9179();
            return false;
        }
        if (rc.getHasGL30()) {
            GLES30.glBindVertexArray(0);
        }
        cached.verts.Bind20(rc, prog.vPosition, 3,
                5126, 24, 0);
        cached.verts.Bind20(rc, prog.vNormal, 3,
                5126, 24, 12);
        cached.tex.Bind20(rc, prog.vTexCoord, 2,
                5126, 8, 0);
        cached.indices.BindElements20(rc);
        cached.indices.DrawElements20(4,
                cached.indexCount, cached.indexType,
                0);
        /* Submitted: now skip member faces in the
         * per-object loop. */
        for (Member9179 m : group.members) {
            if (m.obj.setMergedSkip9179(m.face)) {
                touched9179.add(m.obj);
            }
        }
        Perf9179.noteBatch9179(group.members.size());
        return true;
    }

    private static Cached9179 buildGroup9179(
            RenderContext rc, Group9179 group) {
        ArrayList<Float> verts = new ArrayList<>();
        ArrayList<Float> tex = new ArrayList<>();
        ArrayList<Integer> indices =
                new ArrayList<>();
        int baseVertex = 0;
        for (Member9179 m : group.members) {
            float[] wm = m.obj.getObjInfo()
                    .getWorldMatrix();
            float[] scale = m.obj.mergeScale9179();
            int added = m.prim.bakeMergedFace9179(
                    m.face, wm, scale[0], scale[1],
                    scale[2], verts, tex, indices,
                    baseVertex);
            if (added < 0) {
                return null;
            }
            baseVertex += added;
            if (baseVertex > MAX_VERTS9179
                    || indices.size()
                            > MAX_INDICES9179) {
                return null;
            }
        }
        if (baseVertex == 0 || indices.isEmpty()) {
            return null;
        }
        boolean wide = baseVertex > 65536;
        if (wide && !rc.getHasGL30()) {
            return null;
        }
        Cached9179 cached = new Cached9179();
        DirectByteBuffer vb = new DirectByteBuffer(
                verts.size() * 4);
        float[] va = new float[verts.size()];
        for (int i = 0; i < va.length; i++) {
            va[i] = verts.get(i);
        }
        vb.loadFromFloatArray(0, va, 0, va.length);
        vb.position(0);
        cached.verts = new GLLoadableBuffer(vb);
        DirectByteBuffer tb = new DirectByteBuffer(
                tex.size() * 4);
        float[] ta = new float[tex.size()];
        for (int i = 0; i < ta.length; i++) {
            ta[i] = tex.get(i);
        }
        tb.loadFromFloatArray(0, ta, 0, ta.length);
        tb.position(0);
        cached.tex = new GLLoadableBuffer(tb);
        cached.indexCount = indices.size();
        cached.indexType = wide ? 5125 : 5123;
        if (wide) {
            int[] ia = new int[indices.size()];
            for (int i = 0; i < ia.length; i++) {
                ia[i] = indices.get(i);
            }
            DirectByteBuffer ib =
                    new DirectByteBuffer(ia.length * 4);
            ib.asIntBuffer().put(ia);
            ib.position(0);
            cached.indices = new GLLoadableBuffer(ib);
        } else {
            short[] sa = new short[indices.size()];
            for (int i = 0; i < sa.length; i++) {
                sa[i] = (short) (int) indices.get(i);
            }
            DirectByteBuffer ib =
                    new DirectByteBuffer(sa.length * 2);
            ib.loadFromShortArray(0, sa, 0,
                    sa.length);
            ib.position(0);
            cached.indices = new GLLoadableBuffer(ib);
        }
        return cached;
    }
}
