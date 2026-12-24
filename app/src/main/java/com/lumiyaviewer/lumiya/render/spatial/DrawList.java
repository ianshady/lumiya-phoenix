package com.lumiyaviewer.lumiya.render.spatial;

import com.lumiyaviewer.lumiya.GlobalOptions;
import com.lumiyaviewer.lumiya.render.DrawableObject;
import com.lumiyaviewer.lumiya.render.avatar.AvatarDistancePolicy;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectInfo;
import com.lumiyaviewer.lumiya.render.DrawableStore;
import com.lumiyaviewer.lumiya.render.avatar.DrawableAvatar;
import com.lumiyaviewer.lumiya.render.avatar.DrawableAvatarStub;
import com.lumiyaviewer.lumiya.render.terrain.DrawableTerrainPatch;
import java.util.ArrayList;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: DrawList.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u0000F\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0010\u0015\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\u0018\u0000 \u00162\u00020\u0001:\u0001\u0016Bw\b\u0002\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0016\u0010\u0004\u001a\u0012\u0012\u0004\u0012\u00020\u00060\u0005j\b\u0012\u0004\u0012\u00020\u0006`\u0007\u0012\u0016\u0010\b\u001a\u0012\u0012\u0004\u0012\u00020\t0\u0005j\b\u0012\u0004\u0012\u00020\t`\u0007\u0012\u0016\u0010\n\u001a\u0012\u0012\u0004\u0012\u00020\u000b0\u0005j\b\u0012\u0004\u0012\u00020\u000b`\u0007\u0012\u0016\u0010\f\u001a\u0012\u0012\u0004\u0012\u00020\r0\u0005j\b\u0012\u0004\u0012\u00020\r`\u0007\u0012\u0006\u0010\u000e\u001a\u00020\u000f¢\u0006\u0002\u0010\u0010J\u0006\u0010\u0014\u001a\u00020\u0015R\u0010\u0010\u000e\u001a\u00020\u000f8\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R \u0010\n\u001a\u0012\u0012\u0004\u0012\u00020\u000b0\u0005j\b\u0012\u0004\u0012\u00020\u000b`\u00078\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R \u0010\b\u001a\u0012\u0012\u0004\u0012\u00020\t0\u0005j\b\u0012\u0004\u0012\u00020\t`\u00078\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0002\u001a\u00020\u00038\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u0011\u001a\u0004\u0018\u00010\t8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R \u0010\u0004\u001a\u0012\u0012\u0004\u0012\u00020\u00060\u0005j\b\u0012\u0004\u0012\u00020\u0006`\u00078\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u0012\u001a\u0004\u0018\u00010\u00138\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R \u0010\f\u001a\u0012\u0012\u0004\u0012\u00020\r0\u0005j\b\u0012\u0004\u0012\u00020\r`\u00078\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\u0017"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/spatial/DrawList;", "", "drawableStore", "Lcom/lumiyaviewer/lumiya/render/DrawableStore;", "objects", "Ljava/util/ArrayList;", "Lcom/lumiyaviewer/lumiya/render/DrawableObject;", "Lkotlin/collections/ArrayList;", "avatars", "Lcom/lumiyaviewer/lumiya/render/avatar/DrawableAvatar;", "avatarStubs", "Lcom/lumiyaviewer/lumiya/render/avatar/DrawableAvatarStub;", "terrain", "Lcom/lumiyaviewer/lumiya/render/terrain/DrawableTerrainPatch;", "avatarCountLimit", "", "(Lcom/lumiyaviewer/lumiya/render/DrawableStore;Ljava/util/ArrayList;Ljava/util/ArrayList;Ljava/util/ArrayList;Ljava/util/ArrayList;I)V", "myAvatar", "renderPasses", "", "initRenderPasses", "", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class DrawList {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    public final int avatarCountLimit;
    public final ArrayList<DrawableAvatarStub> avatarStubs;
    public final ArrayList<DrawableAvatar> avatars;
    public final DrawableStore drawableStore;
    public DrawableAvatar myAvatar;
    public final ArrayList<DrawableObject> objects;
    public int[] renderPasses;
    /* BUILD 9.106: pass-1 (opaque/masked) submission
     * order, sorted at build by material-record/program
     * bucket + primary texture to cut state changes
     * (Firestorm stateSort subset; draw pools deferred).
     * Indices into objects; renderPasses stays indexed
     * by the original position and pass 2 keeps reverse
     * depth order, so blended ordering is untouched.
     * Opaque/masked is depth-tested: order is state-safe,
     * and the stable sort preserves depth order within
     * a key (equal-depth surfaces do not reshuffle). */
    public int[] opaqueOrder;
    public final ArrayList<DrawableTerrainPatch> terrain;
    /* BUILD 9.108: avatar candidates awaiting pixel-area
     * ranking in finalizeAvatars (Firestorm
     * cullAvatarsByPixelArea). Counts for the dev scan. */
    public final ArrayList<DrawListAvatarEntry>
            avatarCandidates = new ArrayList<>();
    public int avatarFullCount;
    public int avatarSimplifiedCount;
    public int avatarNamesOnlyCount;
    /* BUILD 9.112 scan counters: known complexity of
     * the full set, the trim-protected part of it
     * (BUILD 9.114: self / picked / everyone within
     * 20 m of self, uncapped -- the floor neither
     * budget nor count limit can shed),
     * and how many the 900k aggregate budget demoted
     * at the last resort (SpatialTree restores the
     * demoted count across the 1 Hz throttle, since
     * DrawList is recreated per rebuild). */
    public long avatarComplexitySum;
    public long avatarProtectedComplexitySum;
    public int avatarBudgetDemotedCount;

    public /* synthetic */ DrawList(DrawableStore drawableStore, ArrayList arrayList, ArrayList arrayList2, ArrayList arrayList3, ArrayList arrayList4, int i, DefaultConstructorMarker defaultConstructorMarker) {
        this(drawableStore, arrayList, arrayList2, arrayList3, arrayList4, i);
    }

    @JvmStatic
    public static final DrawList create(DrawableStore drawableStore, DrawList drawList, int i) {
        return INSTANCE.create(drawableStore, drawList, i);
    }

    private DrawList(DrawableStore drawableStore, ArrayList<DrawableObject> arrayList, ArrayList<DrawableAvatar> arrayList2, ArrayList<DrawableAvatarStub> arrayList3, ArrayList<DrawableTerrainPatch> arrayList4, int avatarCountLimit) {
        this.drawableStore = drawableStore;
        this.objects = arrayList;
        this.avatars = arrayList2;
        this.avatarStubs = arrayList3;
        this.terrain = arrayList4;
        this.avatarCountLimit = avatarCountLimit;
    }

    public void enqueueAvatar(DrawListAvatarEntry entry) {
        if (!this.avatarCandidates.contains(entry)) {
            this.avatarCandidates.add(entry);
        }
    }

    /**
     * BUILD 9.108: Firestorm avatar ranking, hardened
     * in 9.112, near-trim removed in 9.114.
     * Candidates are allocated by
     * AvatarDistancePolicy.assignTiers: priority bands
     * (self, picked, <=6 m of self, <=12 m of self,
     * pixel area with incumbent hysteresis) order the
     * far slots. BUILD 9.114 (Nessa): no trim within
     * 20 m of self (incumbents 22 m) -- near avatars
     * are always full, never complexity slot-skipped,
     * budget-demoted, count-overflowed or simplified
     * (simplified draws the system body only, i.e.
     * naked for mesh-body outfits). The HARD full
     * count limit (self counts) bounds the FAR full
     * set exactly as 9.112; per-avatar complexity
     * slot-passing and the 900k aggregate budget
     * victimise far avatars only. Simplified is the
     * far system-body middle tier (extra cap), then
     * names-only.
     * Resort is throttled to 1 Hz unless an area moved
     * >10%, the candidate set changed, or forceResort
     * (limit or picked avatar changed, SpatialTree);
     * between resorts the previous tiers are kept, so
     * the hard limit holds across the throttle window.
     * Returns true when a resort ran.
     */
    public boolean finalizeAvatars(float camX, float camY,
            float camZ, SLObjectInfo pickedObject,
            long lastResortMs, long nowMs,
            boolean forceResort) {
        int n = this.avatarCandidates.size();
        final float[] dist = new float[n];
        final float[] distSelf = new float[n];
        final double[] area = new double[n];
        final long[] complexity = new long[n];
        final boolean[] self = new boolean[n];
        final boolean[] picked = new boolean[n];
        /* BUILD 9.113: last resort's full set, for
         * near-protection / victim anti-flap. */
        final boolean[] wasFull = new boolean[n];
        final float[] centre = new float[n * 3];
        int selfIndex = -1;
        double maxChange = 0.0;
        boolean setChanged = false;
        for (int i = 0; i < n; i++) {
            DrawListAvatarEntry e =
                    this.avatarCandidates.get(i);
            float[] bb = e.boundingBox;
            float cx = (bb[0] + bb[3]) * 0.5f;
            float cy = (bb[1] + bb[4]) * 0.5f;
            float cz = (bb[2] + bb[5]) * 0.5f;
            centre[i * 3] = cx;
            centre[i * 3 + 1] = cy;
            centre[i * 3 + 2] = cz;
            self[i] = e.getObjectAvatarInfo()
                    .getIsMyAvatarField();
            if (self[i] && selfIndex < 0) selfIndex = i;
            picked[i] = pickedObject != null
                    && e.getObjectAvatarInfo() == pickedObject;
            wasFull[i] = e.lastTier
                    == AvatarDistancePolicy.TIER_FULL;
            float dx = cx - camX;
            float dy = cy - camY;
            float dz = cz - camZ;
            dist[i] = (float) Math.sqrt(dx * dx + dy * dy
                    + dz * dz);
            float hx = (bb[3] - bb[0]) * 0.5f;
            float hy = (bb[4] - bb[1]) * 0.5f;
            float hz = (bb[5] - bb[2]) * 0.5f;
            float radius = (float) Math.sqrt(hx * hx
                    + hy * hy + hz * hz);
            if (radius < 0.5f) radius = 0.5f;
            if (radius > 2.0f) radius = 2.0f;
            area[i] = AvatarDistancePolicy.pixelArea(
                    radius, dist[i]);
            if (e.lastTier < 0) {
                setChanged = true;
            } else if (e.lastPixelArea > 0) {
                double change = Math.abs(area[i]
                        - e.lastPixelArea) / e.lastPixelArea;
                if (change > maxChange) maxChange = change;
            }
            DrawableAvatar cached = e.peekDrawable(this);
            complexity[i] = cached == null ? 0L
                    : cached.computeComplexityEstimate();
        }
        /* BUILD 9.112: beside-me distance is to the
         * self avatar's centre, not the camera (the
         * camera can be zoomed far out). Self absent
         * from candidates: fall back to camera
         * distance for bands/protection. */
        for (int i = 0; i < n; i++) {
            if (selfIndex < 0) {
                distSelf[i] = dist[i];
            } else {
                float dx = centre[i * 3]
                        - centre[selfIndex * 3];
                float dy = centre[i * 3 + 1]
                        - centre[selfIndex * 3 + 1];
                float dz = centre[i * 3 + 2]
                        - centre[selfIndex * 3 + 2];
                distSelf[i] = (float) Math.sqrt(
                        dx * dx + dy * dy + dz * dz);
            }
            /* BUILD 9.113: scan fields, refreshed every
             * finalize (resort or not). */
            DrawListAvatarEntry e =
                    this.avatarCandidates.get(i);
            e.lastDistSelfM = distSelf[i];
            e.lastComplexity = complexity[i];
        }
        boolean resort = forceResort
                || AvatarDistancePolicy.shouldResort(
                        lastResortMs, nowMs, maxChange,
                        setChanged);
        GlobalOptions opts =
                GlobalOptions.INSTANCE.getInstance();
        if (!resort) {
            for (int i = 0; i < n; i++) {
                DrawListAvatarEntry e =
                        this.avatarCandidates.get(i);
                int tier = e.lastTier < 0
                        ? AvatarDistancePolicy.TIER_NAMES_ONLY
                        : e.lastTier;
                countTier(tier);
                if (tier == AvatarDistancePolicy.TIER_FULL) {
                    long c = Math.max(0L, complexity[i]);
                    this.avatarComplexitySum += c;
                    /* BUILD 9.114: trim protection is
                     * a set computed at resort time and
                     * cannot be re-derived per avatar
                     * between resorts; use the stored
                     * flag. It stays valid across the
                     * throttle: candidate-set change
                     * forces resort (lastTier < 0), as
                     * do limit/pick changes
                     * (SpatialTree). */
                    if (e.lastBudgetProtected) {
                        this.avatarProtectedComplexitySum
                                += c;
                    }
                }
                e.materialize(this, tier, e.lastRank,
                        dist[i], area[i], complexity[i]);
            }
            /* avatarBudgetDemotedCount describes the
             * last resort's allocation; SpatialTree
             * restores it onto this fresh DrawList. */
            return false;
        }
        final double[] scoreArea = new double[n];
        for (int i = 0; i < n; i++) {
            DrawListAvatarEntry e =
                    this.avatarCandidates.get(i);
            scoreArea[i] = area[i]
                    * AvatarDistancePolicy.hysteresisBoost(
                            e.lastTier
                            == AvatarDistancePolicy
                                    .TIER_FULL);
        }
        AvatarDistancePolicy.Result result =
                AvatarDistancePolicy.assignTiers(
                        self, picked, wasFull, distSelf, area,
                        scoreArea, complexity,
                        this.avatarCountLimit,
                        opts.avatarSimplifiedEnabled,
                        opts.avatarComplexityEnabled,
                        AvatarDistancePolicy
                                .AGGREGATE_COMPLEXITY_BUDGET);
        this.avatarFullCount = result.fullCount;
        this.avatarSimplifiedCount = result.simplifiedCount;
        this.avatarNamesOnlyCount = result.namesOnlyCount;
        this.avatarComplexitySum = result.fullComplexitySum;
        this.avatarProtectedComplexitySum =
                result.protectedComplexitySum;
        this.avatarBudgetDemotedCount =
                result.budgetDemotedCount;
        /* Materialize in priority-rank order, as the
         * sequential allocation did. */
        Integer[] order = new Integer[n];
        for (int i = 0; i < n; i++) order[i] = i;
        final int[] ranks = result.ranks;
        java.util.Arrays.sort(order,
                new java.util.Comparator<Integer>() {
            @Override public int compare(Integer a,
                    Integer b) {
                return Integer.compare(ranks[a], ranks[b]);
            }
        });
        for (int r = 0; r < n; r++) {
            int i = order[r];
            DrawListAvatarEntry e =
                    this.avatarCandidates.get(i);
            /* BUILD 9.114: store the resort's trim-
             * protection set on the entry (non-resort
             * finalize and
             * the dev scan read it from there). */
            e.lastBudgetProtected =
                    result.budgetProtected[i];
            e.lastBudgetDemoted = result.budgetDemoted[i];
            e.materialize(this, result.tiers[i],
                    result.ranks[i], dist[i], area[i],
                    complexity[i]);
        }
        return true;
    }

    private void countTier(int tier) {
        if (tier == AvatarDistancePolicy.TIER_FULL) {
            this.avatarFullCount++;
        } else if (tier
                == AvatarDistancePolicy.TIER_SIMPLIFIED) {
            this.avatarSimplifiedCount++;
        } else {
            this.avatarNamesOnlyCount++;
        }
    }

    public final void initRenderPasses() {
        this.renderPasses = new int[this.objects.size()];
        this.opaqueOrder = buildOpaqueOrder(this.objects);
    }

    public static int[] buildOpaqueOrder(
            java.util.List<DrawableObject> objects) {
        int n = objects.size();
        Integer[] idx = new Integer[n];
        final long[] keys = new long[n];
        for (int i = 0; i < n; i++) {
            idx[i] = i;
            keys[i] = opaqueSortKey(objects.get(i));
        }
        java.util.Arrays.sort(idx,
                new java.util.Comparator<Integer>() {
            @Override public int compare(Integer a, Integer b) {
                int c = Long.compare(keys[a], keys[b]);
                return c != 0 ? c : Integer.compare(a, b);
            }
        });
        int[] order = new int[n];
        for (int i = 0; i < n; i++) {
            order[i] = idx[i];
        }
        return order;
    }

    /* BUILD 9.109: world blended pass-2 order --
     * per-object camera-distance descending for the
     * alpha-flagged subset only (Firestorm
     * CompareDepthGreater), replacing coarse
     * depth-bin reverse order (cabinets alpha clash:
     * legacy BLEND faces blended in bin order and
     * flipped as the list rebuilt). Pass 1 state
     * sort untouched. Equal depth keeps reverse
     * list order (the old submission), so coplanar
     * equal-depth surfaces do not reshuffle.
     * Pure over (distSq, flagged) for the rig. */
    public static int[] alphaOrderFromDistances(
            float[] distSq, int[] renderPasses) {
        /* BUILD 9.112 (F4, allocation-only): primitive
         * packed-key sort replacing the boxed Integer
         * sort; output identical, including equal-depth
         * reverse-list order and Float.compare edge
         * semantics (NaN greatest, -0.0 < +0.0). The
         * float bits are mapped to a sortable int
         * (flip sign bit, or all bits when negative),
         * packed above the index; ascending sort then
         * reverse readout gives distance descending
         * with index descending on ties. */
        int n = distSq == null ? 0 : distSq.length;
        long[] keys = new long[n];
        int m = 0;
        for (int i = 0; i < n; i++) {
            if (renderPasses != null
                    && i < renderPasses.length
                    && (renderPasses[i] & 2) != 0) {
                int bits = Float.floatToIntBits(distSq[i]);
                int sortable = bits ^ ((bits >> 31)
                        & 0x7fffffff);
                keys[m++] = ((long) sortable << 32)
                        | (i & 0xffffffffL);
            }
        }
        java.util.Arrays.sort(keys, 0, m);
        int[] order = new int[m];
        for (int i = 0; i < m; i++) {
            order[i] = (int) keys[m - 1 - i];
        }
        return order;
    }

    /* BUILD 9.119 crowd frame cost: reusable alpha
     * scratch. buildAlphaOrder allocated distSq +
     * keys + order arrays every frame over the whole
     * object list (703 in scan) and computed distances
     * for unflagged objects too. alphaOrderInto reuses
     * instance buffers, distances only for flagged,
     * identical output order (same packed-key sort,
     * equal-depth reverse list). Render-thread only,
     * like the draw pass that consumes it. */
    private long[] alphaScratchKeys;
    private int[] alphaScratchOrder;
    public int[] alphaScratchOrder() {
        return this.alphaScratchOrder;
    }
    public int alphaOrderInto(
            java.util.List<DrawableObject> objects,
            int[] renderPasses,
            float camX, float camY, float camZ) {
        int n = objects == null ? 0 : objects.size();
        if (this.alphaScratchKeys == null
                || this.alphaScratchKeys.length < n) {
            this.alphaScratchKeys = new long[n];
            this.alphaScratchOrder = new int[n];
        }
        long[] keys = this.alphaScratchKeys;
        int m = 0;
        for (int i = 0; i < n; i++) {
            if (renderPasses == null
                    || i >= renderPasses.length
                    || (renderPasses[i] & 2) == 0) {
                continue;
            }
            float d = 0.0f;
            try {
                float[] wm = objects.get(i).getObjInfo()
                        .getWorldMatrix();
                if (wm != null && wm.length >= 15) {
                    float dx = wm[12] - camX;
                    float dy = wm[13] - camY;
                    float dz = wm[14] - camZ;
                    d = dx * dx + dy * dy + dz * dz;
                }
            } catch (Throwable ignored) {
            }
            int bits = Float.floatToIntBits(d);
            int sortable = bits ^ ((bits >> 31)
                    & 0x7fffffff);
            keys[m++] = ((long) sortable << 32)
                    | (i & 0xffffffffL);
        }
        java.util.Arrays.sort(keys, 0, m);
        for (int i = 0; i < m; i++) {
            this.alphaScratchOrder[i] =
                    (int) keys[m - 1 - i];
        }
        return m;
    }

    public static int[] buildAlphaOrder(
            java.util.List<DrawableObject> objects,
            int[] renderPasses,
            float camX, float camY, float camZ) {
        int n = objects == null ? 0 : objects.size();
        float[] distSq = new float[n];
        for (int i = 0; i < n; i++) {
            float d = 0.0f;
            try {
                float[] wm = objects.get(i).getObjInfo()
                        .getWorldMatrix();
                if (wm != null && wm.length >= 15) {
                    float dx = wm[12] - camX;
                    float dy = wm[13] - camY;
                    float dz = wm[14] - camZ;
                    d = dx * dx + dy * dy + dz * dz;
                }
            } catch (Throwable ignored) {
            }
            distSq[i] = d;
        }
        return alphaOrderFromDistances(distSq,
                renderPasses);
    }

    /* Program bucket first (material records stage a
     * different uMatMode/program path), then primary
     * diffuse texture identity for bind reuse. Cheap
     * field reads only; no drawable construction. */
    static long opaqueSortKey(DrawableObject obj) {
        try {
            com.lumiyaviewer.lumiya.slproto.prims.PrimDrawParams
                    params = obj.getObjInfo() == null ? null
                    : obj.getObjInfo().getPrimDrawParams();
            if (params == null) return 0L;
            long bucket = params.getFaceMaterials() != null
                    ? 1L : 0L;
            long texHash = 0L;
            if (params.getTextures() != null
                    && params.getTextures()
                            .getDefaultTexture() != null) {
                java.util.UUID id = params.getTextures()
                        .getDefaultTexture()
                        .getTextureID(params.getTextures()
                                .getDefaultTexture());
                if (id != null) {
                    texHash = id.getMostSignificantBits()
                            ^ id.getLeastSignificantBits();
                }
            }
            return (bucket << 62) ^ (texHash & 0x3fffffffffffffffL);
        } catch (Throwable t) {
            return 0L;
        }
    }

    /* JADX INFO: compiled from: DrawList.kt */
    @Metadata(d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\"\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00062\b\u0010\u0007\u001a\u0004\u0018\u00010\u00042\u0006\u0010\b\u001a\u00020\tH\u0007¨\u0006\n"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/spatial/DrawList$Companion;", "", "()V", "create", "Lcom/lumiyaviewer/lumiya/render/spatial/DrawList;", "drawableStore", "Lcom/lumiyaviewer/lumiya/render/DrawableStore;", "previous", "avatarCountLimit", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final DrawList create(DrawableStore drawableStore, DrawList previous, int avatarCountLimit) {
            Intrinsics.checkNotNullParameter(drawableStore, "drawableStore");
            if (previous == null) {
                return new DrawList(drawableStore, new ArrayList(), new ArrayList(), new ArrayList(), new ArrayList(), avatarCountLimit, null);
            }
            return new DrawList(drawableStore, new ArrayList((previous.objects.size() * 4) / 3), new ArrayList((previous.avatars.size() * 4) / 3), new ArrayList((previous.avatarStubs.size() * 4) / 3), new ArrayList((previous.terrain.size() * 4) / 3), avatarCountLimit, null);
        }
    }
}
