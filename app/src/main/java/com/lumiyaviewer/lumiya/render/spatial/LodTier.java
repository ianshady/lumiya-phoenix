package com.lumiyaviewer.lumiya.render.spatial;

/* BUILD 9.45 (FPS audit #6): dynamic angular LOD, smallest
 * safe scope. Non-exempt world prims only, one shared tier
 * mechanism across prim tessellation, sculpt grid and
 * unrigged mesh LOD:
 *
 *   tier   prim detail   sculpt detail   mesh LOD
 *   FULL   4.0           4.0 (32-side)   user ceiling
 *   MID    2.0           3.0 (16-side)   one below ceiling
 *   LOW    1.0           2.0 (8-side)    two below, floor lowest
 *
 * Selection is Firestorm's tan rule (llvovolume calcLOD):
 * tan = lod_factor * radius / adjusted_distance, thresholds
 * 0.24 / 0.06 / 0.03 for high/mid/low/lowest, with the
 * (1 - 0.1*factor) distance factor, the near quadratic ramp
 * and the pi/3 adjustment kept, because they are part of why
 * the thresholds feel right. One deliberate adaptation:
 *
 *  - BUILD 9.102: factor is Firestorm's desktop default
 *    2.0 (RenderVolumeLODFactor), raised from the 9.45
 *    mobile choice of 1.0. At 1.0, kitchen cabinet panels
 *    (diagonal ~1.1-1.5 m) dropped to MID -- and, where an
 *    asset ships no medium block, to lowest via the
 *    walk-down fallback -- at ordinary 5-9 m room
 *    distances, where Firestorm stays FULL; the decimated
 *    LOD's large flat triangles read as a facet grid.
 *    Perf cost, honestly: more prims/meshes hold FULL
 *    detail further out, so FPS/heat in crowds may worsen
 *    -- that is a device verdict to watch. Adaptive
 *    graphics and the dynamicLodEnabled kill switch are
 *    unchanged and remain the pressure valves.
 *  - radius is the bounding-box diagonal (Firestorm's
 *    radius is a bias-scaled scale-vector length, i.e. the
 *    same diagonal quantity, not a bounding-sphere radius).
 *    Phoenix's entry box is prim-scale, so the diagonal is
 *    the honest equivalent available at rebuild time.
 *
 * Phoenix's three tiers fold Firestorm's low/lowest boundary
 * (0.03) into LOW: below 0.06 everything is LOW, and the
 * 9.44 angular cull floor still removes the subpixel tail.
 *
 * Firestorm has NO hysteresis (its sLODSlopDistanceFactor is
 * dead code); desktop rebuild is cheap, mobile's single
 * PrimCompute thread is not, so Phoenix adds its own:
 * upgrades are immediate (walking toward something never
 * feels sticky), downgrades require tan below 0.87x the
 * tier threshold AND a 750 ms dwell at the lower raw tier.
 * The decision runs at draw-list rebuild beside DrawCull,
 * inheriting its cadence and one-rebuild lag; no per-frame
 * work. A tier change re-requests through PrimCache's
 * wrapper key, so the old tier keeps drawing until the new
 * geometry lands (Firestorm's keep-last-LOD rule) and the
 * 9.32/9.33 stale-landing guards order rapid changes.
 *
 * Exemptions (always FULL, decided by the caller and again
 * in DrawableObject): the DrawCull set -- picked, attached
 * (HUD included, 9.29 fence), animated linksets (pelvis
 * fence), hover text, media faces, particle emitters --
 * plus flexi prims (live flexed buffer is sized to the
 * built geometry) and rigged or not-yet-known-rigged mesh
 * (LaraX LEQUAL / joint-fold fences: no LOD-driven MeshData
 * identity for anything rigged). Sculpt tiering reduces
 * only the geometry grid sampled from the full-resolution
 * map; sculpt decode stays uncapped (9.31 tree fence).
 * Kill switch: GlobalOptions.dynamicLodEnabled, default ON;
 * OFF pins every tier FULL, the exact 9.44 geometry path.
 * The basic ES1 path draws the same DrawablePrim geometry,
 * so tiering applies there identically -- it is a geometry
 * choice, not a shader-path choice; Marcus's basic mode
 * gets the same detail steps and the same kill switch. */
public final class LodTier {

    public static final int FULL = 0;
    public static final int MID = 1;
    public static final int LOW = 2;

    /* BUILD 9.102: Firestorm parity factor 2.0
     * (RenderVolumeLODFactor default; LL default 1.25).
     * Was 1.0 from 9.45, which dropped room-scale mesh
     * panels to MID/lowest at 5-9 m. FULL now holds to
     * ~10x diagonal, as in Firestorm. */
    public static final float FACTOR = 2.0f;
    public static final float TAN_FULL = 0.24f;
    public static final float TAN_MID = 0.06f;
    public static final float TAN_LOWEST = 0.03f;

    /* Downgrade only below this fraction of the threshold
     * tan, and only after the dwell. Upgrades: immediate. */
    public static final float DOWNGRADE_BAND = 0.87f;
    public static final long DOWNGRADE_DWELL_MS = 750L;

    private LodTier() {
    }

    /* Firestorm tan for a diagonal at a centre distance. */
    public static float tan(float diagonal, float distance) {
        if (!(diagonal > 0.0f)) {
            return 0.0f;
        }
        if (!(distance > 0.0f)) {
            return Float.POSITIVE_INFINITY;
        }
        float adjusted = distance * (1.0f - 0.1f * FACTOR);
        if (adjusted < 2.0f * FACTOR) {
            adjusted = adjusted * adjusted / (2.0f * FACTOR);
        }
        adjusted *= (float) (Math.PI / 3.0);
        return FACTOR * diagonal / adjusted;
    }

    public static int tierForTan(float tan) {
        if (tan >= TAN_FULL) {
            return FULL;
        }
        if (tan >= TAN_MID) {
            return MID;
        }
        return LOW;
    }

    /* Diagonal of an entry box, or -1 when the box is
     * degenerate/inverted/non-finite (never downgrade on
     * absence of evidence, same rule as DrawCull). */
    public static float diagonal(float[] bbox) {
        if (bbox == null) {
            return -1.0f;
        }
        float ex = bbox[3] - bbox[0];
        float ey = bbox[4] - bbox[1];
        float ez = bbox[5] - bbox[2];
        if (!(ex >= 0.0f) || !(ey >= 0.0f) || !(ez >= 0.0f)) {
            return -1.0f;
        }
        float diag = (float) Math.sqrt(ex * ex + ey * ey + ez * ez);
        return diag > 0.0f ? diag : -1.0f;
    }

    public static float tanForBox(float[] bbox,
                                  float camX, float camY, float camZ) {
        float diag = diagonal(bbox);
        if (diag < 0.0f) {
            return Float.POSITIVE_INFINITY;
        }
        float dx = (bbox[0] + bbox[3]) * 0.5f - camX;
        float dy = (bbox[1] + bbox[4]) * 0.5f - camY;
        float dz = (bbox[2] + bbox[5]) * 0.5f - camZ;
        float dist = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        return tan(diag, dist);
    }

    /* Raw desired tier before hysteresis. Exempt, kill
     * switch off, degenerate box and DrawCull's near keep
     * all pin FULL. */
    public static int rawTier(float[] bbox,
                              float camX, float camY, float camZ,
                              boolean exempt, boolean enabled) {
        if (exempt || !enabled || bbox == null) {
            return FULL;
        }
        float diag = diagonal(bbox);
        if (diag < 0.0f) {
            return FULL;
        }
        float dx = (bbox[0] + bbox[3]) * 0.5f - camX;
        float dy = (bbox[1] + bbox[4]) * 0.5f - camY;
        float dz = (bbox[2] + bbox[5]) * 0.5f - camZ;
        float distSq = dx * dx + dy * dy + dz * dz;
        if (distSq < DrawCull.NEAR_KEEP * DrawCull.NEAR_KEEP) {
            return FULL;
        }
        return tierForTan(tan(diag, (float) Math.sqrt(distSq)));
    }

    public static float primDetail(int tier) {
        return tier == FULL ? 4.0f : tier == MID ? 2.0f : 1.0f;
    }

    /* Sculpt detail steps are discontinuous (sculpt_sides:
     * >3 -> 32, >2 -> 16, >1 -> 8), hence 4/3/2. */
    public static float sculptDetail(int tier) {
        return tier == FULL ? 4.0f : tier == MID ? 3.0f : 2.0f;
    }

    /* MeshRendering ordinal for a tier under the user's
     * ceiling ordinal (high 0 .. lowest 3, disabled 4).
     * Never above the ceiling, floored at lowest. */
    public static int meshOrdinal(int ceilingOrdinal, int tier) {
        if (ceilingOrdinal >= 4) {
            return 4;
        }
        int ordinal = ceilingOrdinal + tier;
        return ordinal > 3 ? 3 : ordinal;
    }

    /* Per-object hysteresis state. Not thread-safe; the
     * owner (DrawableObject) serialises transitions. */
    public static final class State {
        private int tier = FULL;
        private boolean assigned = false;
        private int candidate = -1;
        private long candidateSinceMs = 0L;

        public int tier() {
            return this.tier;
        }

        public boolean isAssigned() {
            return this.assigned;
        }

        /* Feed the raw desired tier; returns true when the
         * applied tier changed and geometry must be
         * re-requested. initialDirect allows first-sight
         * assignment straight at the raw tier (prim/sculpt:
         * building low first is the saving; mesh passes
         * false until known non-rigged, and its raw tier is
         * FULL-gated by the caller meanwhile). */
        public boolean update(int rawTier, float tan,
                              long nowMs, boolean initialDirect) {
            if (!this.assigned) {
                this.assigned = true;
                this.candidate = -1;
                this.tier = initialDirect ? rawTier : FULL;
                return this.tier != FULL;
            }
            if (rawTier < this.tier) {
                this.tier = rawTier;
                this.candidate = -1;
                return true;
            }
            if (rawTier == this.tier) {
                this.candidate = -1;
                return false;
            }
            float threshold = this.tier == FULL ? TAN_FULL : TAN_MID;
            if (tan >= threshold * DOWNGRADE_BAND) {
                this.candidate = -1;
                return false;
            }
            if (this.candidate != rawTier) {
                this.candidate = rawTier;
                this.candidateSinceMs = nowMs;
                return false;
            }
            if (nowMs - this.candidateSinceMs >= DOWNGRADE_DWELL_MS) {
                this.tier = rawTier;
                this.candidate = -1;
                return true;
            }
            return false;
        }

        /* Exemption or kill switch: FULL now, no dwell. */
        public boolean forceFull() {
            this.assigned = true;
            this.candidate = -1;
            if (this.tier != FULL) {
                this.tier = FULL;
                return true;
            }
            return false;
        }
    }
}
