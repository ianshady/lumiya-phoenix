package com.lumiyaviewer.lumiya.render.avatar;

import java.util.UUID;

/**
 * BUILD 9.108: Firestorm avatar distance method, portable
 * subset (llvoavatar.cpp cullAvatarsByPixelArea /
 * computeUpdatePeriod / isTooComplex, scaled to mobile).
 *
 * Firestorm has no distance impostor switch: who degrades
 * is decided by screen pixel-area rank under a count cap
 * (RenderAvatarMaxNonImpostors, self counts), update work
 * is throttled by rank-band period, and over-complex
 * avatars jellydoll regardless of the cap. Phoenix's stub
 * (name only) is the cheap end of that spectrum; this
 * policy adds the missing middle: ranking instead of bin
 * order, a simplified system-body tier between full and
 * names-only, staggered animation periods, physics and
 * nametag distance gates, and a complexity estimate.
 *
 * Pure functions, no Android/GL, so the rig proves the
 * decision table directly. Adaptive grading (3-16) still
 * only moves the count cap; it never controls LOD
 * (Nessa's 9.94 rule) and this policy never touches the
 * LOD setting either -- tiers are avatar submission
 * grades, not geometry LOD.
 *
 * BUILD 9.112: the count cap is a hard invariant
 * (fullCount &lt;= max(1, limit), self counted) and an
 * aggregate complexity budget caps the full set.
 * Exemptions became priority bands + demotion
 * protection; nothing is exempt from the count.
 * See assignTiers.
 *
 * BUILD 9.113: protection is split by leg. The
 * per-avatar leg still protects everyone within 6 m
 * of self from slot-skipping, but aggregate-budget
 * protection is a bounded set -- self, picked, and
 * at most one nearest other avatar within 4 m.
 * 9.112 protected everyone within 6 m from the
 * budget while band 2 gave that same set first
 * claim on the full slots, so in a dense crowd the
 * full set was 100% protected and the budget had
 * no victim (9.112-dev scans: sum 36-38% over the
 * 900k budget, demoted 0). Bounded nearest-1
 * protection is a Phoenix mobile beside-me
 * concession, not Firestorm parity; Firestorm's
 * complexity exemption is self / friends /
 * always-render, with no near-radius exemption.
 *
 * BUILD 9.114: Nessa's ruling after the 9.113 crowd
 * run -- the complexity trim must not happen to near
 * avatars, because the simplified tier it demotes
 * into draws the system body only (every worn
 * linkset skipped, DrawableAvatar.drawParts), and a
 * modern outfit's mesh body and clothes ARE worn
 * linksets: simplified near = naked system body.
 * Firestorm can jellydoll at any distance because
 * its jellydoll is a solid-colour featureless body
 * (isTooComplex is distance-blind; exemptions self /
 * friends / always-render); Phoenix simplified shows
 * the real system body, so Phoenix needs the
 * distance gate Firestorm does not. No complexity
 * trim, budget demotion, count-limit overflow or
 * simplified assignment within
 * COMPLEXITY_DEMOTE_MIN_DIST_M of self; demotion
 * only beyond it. The hard count limit still bounds
 * the FAR full set exactly as 9.112/9.113.
 *
 * BUILD 9.122: Firestorm-parity impostors (Nessa:
 * "Do the same" after the Moore crowd scan -- 17
 * avatars all full within 16.3 m, complexity 3.04M
 * vs the 900k budget, Adaptive floored, 5.5 FPS).
 * Firestorm (llvoavatar.cpp): RenderAvatarMaxNon-
 * Impostors default 12, self rank 1, resort ~1 s,
 * ranked by screen pixel area, NO distance/near
 * protection; beyond the cap an impostor billboard
 * snapshot preserves appearance/clothing/worn
 * linksets, refreshed every 32/48/64 frames by rank
 * band (rank <= 3x cap / <= 4x cap / beyond);
 * complexity cap default 0 = unlimited, no aggregate
 * budget. Phoenix now matches: cap = user limit
 * (default 12) or the Adaptive-graded limit (3..16,
 * own counts); self + picked always full; overflow
 * is TIER_IMPOSTOR at ANY distance (an impostor is
 * clothed, so the 20 m no-naked rule is honoured by
 * construction -- the attachment-stripping simplified
 * tier is never assigned inside 20 m, and when no
 * snapshot is available DrawableAvatar draws full
 * rather than naked/names-only). The per-avatar
 * complexity slot-skip and the 900k aggregate budget
 * are retired from tier assignment (Firestorm has
 * neither by default; the estimate stays for the
 * scan). Simplified remains only as the far-overflow
 * presentation when impostors are toggled off; with
 * impostors off, near overflow stays full (the 9.120
 * fence) -- the user opt-out re-accepts that cost.
 *
 * BUILD 9.120: the protected-first pass no longer
 * depends on the simplified-tier toggle. Before,
 * simplified OFF fell back to one legacy hard-limit
 * pass for everyone, so a near crowd over the limit
 * (default 5) became names-only despite the 20 m
 * rule and the settings promise. Now self / picked /
 * within-20 m avatars are always full; the simplified
 * toggle only chooses the FAR overflow tier
 * (simplified body vs names-only). Complexity and
 * budget victims remain far-only.
 */
public final class AvatarDistancePolicy {

    public static final int TIER_FULL = 0;
    public static final int TIER_SIMPLIFIED = 1;
    public static final int TIER_NAMES_ONLY = 2;
    /** BUILD 9.122: Firestorm impostor tier. Value 3
     *  (not 1) so every existing tier>=TIER_SIMPLIFIED
     *  throttle/physics gate treats it as degraded,
     *  and old scan pins keep their tier numbers. */
    public static final int TIER_IMPOSTOR = 3;

    /** BUILD 9.122: Firestorm RenderAvatarMaxNon-
     *  Impostors default. The user avatar limit now
     *  defaults to this; Adaptive grades it 3..16. */
    public static final int DEFAULT_NON_IMPOSTORS = 12;

    /** BUILD 9.122: mobile bound on simultaneous
     *  impostor snapshots (each <= 256x512 RGBA =
     *  512 KiB GPU + depth). Firestorm impostors every
     *  avatar past the cap; Phoenix names-only beyond
     *  this many impostors instead of unbounded GPU
     *  residency. 48 x 512 KiB = 24 MiB worst case. */
    public static final int IMPOSTOR_EXTRA_CAP = 48;

    /** Simplified bodies allowed beyond the full cap.
     *  System body only (8 parts, no worn linksets), so
     *  each is a small fixed cost; bounded so a 60-avatar
     *  club does not become 60 skeleton composes. */
    public static final int SIMPLIFIED_EXTRA_CAP = 12;

    /** Complexity ceiling for the jellydoll leg. Phoenix
     *  estimate units (see complexityEstimate), roughly
     *  Firestorm's mobile-appropriate ARC band: a heavy
     *  mesh-body outfit (~170 rigged prims in Nessa's
     *  scan) estimates above it, ordinary outfits below. */
    public static final long COMPLEXITY_LIMIT = 150_000L;

    /** BUILD 9.112: 12 m priority band (distance to
     *  self), NOT an exemption. In 9.108-9.111 this was
     *  an unbounded near guard: every avatar inside it
     *  rendered full whatever the count limit (9.111-dev
     *  ElvenMyst scan: limit 5, full 9/7/6). Firestorm's
     *  impostor cap has no near exemption; near avatars
     *  now only outrank far ones for the bounded slots. */
    public static final float COMPLEXITY_NEAR_GUARD_M = 12.0f;

    /** BUILD 9.112: aggregate complexity budget over
     *  the full set (Phoenix mobile addition; Firestorm
     *  has only the per-avatar leg above). 900k in
     *  complexityEstimate units = 6x the per-avatar
     *  ceiling. BUILD 9.114: the trim-protected
     *  floor (self / picked / everyone within 20 m)
     * may exceed it; the excess is reported via
     * protectedComplexitySum, never compensated by
     * demoting the floor. Only far avatars are
     * budget victims. */
    public static final long AGGREGATE_COMPLEXITY_BUDGET
            = 900_000L;

    /** Band-2 priority radius (distance to self):
     *  ordering only. BUILD 9.114 demotion exemption
     *  is the separate 20 m isTrimProtected radius. */
    public static final float NEAR_PRIORITY_M = 6.0f;

    /** BUILD 9.114: minimum distance from self at
     *  which ANY avatar trim may apply -- per-avatar
     *  complexity slot-skip, aggregate-budget
     *  demotion, count-limit overflow into the
     *  simplified (system-body-only, i.e. naked for
     *  mesh-body outfits) tier. Inside this radius an
     *  avatar is always full however heavy and
     *  however many stand there (Nessa: near avatars
     *  must not render naked; distance increased
     *  from the 9.113 4 m / 6 m legs). 20 m matches
     *  Phoenix's existing near gates (physics max,
     *  full-rate animation band) and covers the
     *  conversation / club-floor radius where a
     *  stripped body is legible; beyond it the trim
     *  still bounds the far crowd inside a 96 m draw
     *  distance. Self and picked are protected at
     *  any distance. */
    public static final float COMPLEXITY_DEMOTE_MIN_DIST_M
            = 20.0f;

    /** BUILD 9.114: exit radius for an incumbent
     *  (wasFull) avatar: protection entered at
     *  COMPLEXITY_DEMOTE_MIN_DIST_M is kept until
     *  22 m, so +-2 m of drift at the boundary does
     *  not flicker an avatar between full and
     *  simplified-naked at the 1 Hz resort (Schmitt
     *  trigger, same shape as 9.113's 4.0/4.5 m).
     *  A simplified incumbent re-enters protection
     *  at 20 m. */
    public static final float COMPLEXITY_DEMOTE_EXIT_DIST_M
            = 22.0f;

    /** BUILD 9.114: per-avatar leg protection radius,
     *  raised 6 m -&gt; COMPLEXITY_DEMOTE_MIN_DIST_M
     *  (was the 9.112/9.113 value): a heavy avatar
     *  this close is never slot-skipped. Since 9.114
     *  the same radius also exempts from the
     *  aggregate budget and the count limit -- see
     *  isTrimProtected, the single predicate. */
    public static final float PER_AVATAR_PROTECT_M
            = COMPLEXITY_DEMOTE_MIN_DIST_M;

    /** BUILD 9.114: aggregate-budget protection
     *  radius, raised 4 m (9.113) -&gt;
     *  COMPLEXITY_DEMOTE_MIN_DIST_M and uncapped:
     *  EVERY avatar inside it is budget-protected,
     *  not just the nearest one. The 9.113 bounded
     *  set (self + picked + nearest-1 within 4 m)
     *  armed the budget by demoting the 2nd-nearest
     *  avatar beside her into the naked simplified
     *  tier; Nessa's 9.114 ruling removes that trade.
     *  The budget now sheds only far avatars, and
     *  the protected floor may exceed it by however
     *  much the near crowd weighs (reported via
     *  protectedComplexitySum, never compensated by
     *  demoting near). */
    public static final float BUDGET_PROTECT_M
            = COMPLEXITY_DEMOTE_MIN_DIST_M;

    /** BUILD 9.114: near budget-protection cap
     *  REMOVED (9.113: 1). -1 = uncapped. Retained
     *  as a named constant because the dev scan
     *  header prints it; nothing reads it as a cap. */
    public static final int BUDGET_PROTECT_NEAR_MAX = -1;

    /** BUILD 9.114: incumbent exit radius, raised
     *  4.5 m (9.113) -&gt; COMPLEXITY_DEMOTE_EXIT_DIST_M. */
    public static final float BUDGET_PROTECT_EXIT_M
            = COMPLEXITY_DEMOTE_EXIT_DIST_M;

    /** BUILD 9.113: incumbent effective-distance
     *  factor for near-protection ranking and band-2
     *  ordering: a challenger must be >15% closer
     *  than the incumbent to steal protection or the
     *  band-2 slot order. */
    public static final double NEAR_HYSTERESIS_FACTOR
            = 0.85;

    /** Resort at most once per second (Firestorm). */
    public static final long RESORT_MIN_INTERVAL_MS = 1000L;
    /** ...or sooner when an area moved more than this. */
    public static final double RESORT_AREA_CHANGE = 0.10;
    /** Incumbent full avatar's area is boosted by this
     *  factor in ranking, so a challenger must be >25%
     *  larger on screen to take the slot (no flicker at
     *  rank boundaries). */
    public static final double HYSTERESIS_FACTOR = 1.25;

    /** BUILD 9.198: near-impostor promotion radius
     *  (distance to self). Scan 67 (cap 3): impostor
     *  rank 4 at 1.579 m from self never rezzed while
     *  full rank 3 sat at 4.488 m -- hysteresis lifts
     *  the incumbent's score (2.217 x1.25 = 2.77)
     *  above the nearer challenger's 2.677. After
     *  the initial full selection, the nearest
     *  non-full avatar inside this radius swaps with
     *  a sufficiently farther full avatar (see
     *  NEAR_PROMOTE_MIN_GAP_M). Swap only: cap and
     *  fullCount unchanged, self/picked never
     *  challenger or victim, no swap at cap 1 or
     *  with impostors off (near overflow already
     *  stays full then). Approaching within 4 m
     *  therefore rezzes whenever a farther full
     *  slot exists to trade. */
    public static final float NEAR_PROMOTE_MAX_DIST_M
            = 4.0f;

    /** BUILD 9.198: the full avatar traded away
     *  must be at least this much farther from self
     *  than the promoted challenger, so avatars at
     *  similar range never churn slots. The victim
     *  is the lowest-ranked full avatar meeting
     *  the gap. */
    public static final float NEAR_PROMOTE_MIN_GAP_M
            = 1.5f;

    public static final float NAMETAG_FADE_START_M = 48.0f;
    public static final float NAMETAG_CUTOFF_M = 80.0f;
    public static final float PHYSICS_MAX_DIST_M = 20.0f;

    private AvatarDistancePolicy() {
    }

    /**
     * Firestorm pixel area (pipeline.cpp calcPixelArea),
     * normalised to pixel-angle 1: circle area from the
     * apparent angle of the bounding sphere, with the
     * near-field ramp dist&lt;16m -&gt; dist=dist^2/16
     * inflating nearby areas so conversation partners
     * outrank a merely-large distant avatar.
     */
    public static double pixelArea(float radiusM,
            float distanceM) {
        double radius = Math.max(0.1, radiusM);
        double dist = Math.max(0.1, distanceM);
        if (dist < 16.0) {
            dist = (dist * dist) / 16.0;
        }
        double radiusPx = Math.atan(radius / dist);
        return Math.PI * radiusPx * radiusPx;
    }

    /** Sort key: self first, picked/focal next, then
     *  pixel area (hysteresis-boosted by the caller). */
    public static double rankScore(boolean self,
            boolean picked, double area) {
        if (self) return 1.0e18 + area;
        if (picked) return 1.0e15 + area;
        return area;
    }

    public static double hysteresisBoost(boolean wasFull) {
        return wasFull ? HYSTERESIS_FACTOR : 1.0;
    }

    public static boolean hysteresisKeepFull(boolean wasFull,
            double challengerArea, double incumbentArea) {
        return wasFull
                && challengerArea
                        <= incumbentArea * HYSTERESIS_FACTOR;
    }

    public static boolean shouldResort(long lastResortMs,
            long nowMs, double maxAreaChangeFrac,
            boolean force) {
        if (force || lastResortMs <= 0L) return true;
        if (maxAreaChangeFrac > RESORT_AREA_CHANGE) {
            return true;
        }
        return nowMs - lastResortMs
                >= RESORT_MIN_INTERVAL_MS;
    }

    /**
     * Animation/skeleton compose period by tier+distance
     * (Firestorm update periods 1/32/48/64 frames scaled
     * to ms at mobile frame rates). Self/focal always
     * 16 ms. Throttle off restores the legacy two-step
     * 16 ms inside 20 m / 66 ms beyond, exactly.
     */
    public static long updateIntervalMs(int tier,
            float distanceM, boolean selfOrFocal,
            boolean throttleEnabled) {
        if (selfOrFocal) return 16L;
        if (!throttleEnabled) {
            return distanceM <= 20.0f ? 16L : 66L;
        }
        if (tier >= TIER_SIMPLIFIED) {
            if (distanceM <= 20.0f) return 100L;
            if (distanceM <= 40.0f) return 166L;
            return 250L;
        }
        if (distanceM <= 8.0f) return 16L;
        if (distanceM <= 20.0f) return 33L;
        if (distanceM <= 40.0f) return 66L;
        return 132L;
    }

    /** Per-avatar phase from UUID (Firestorm staggers by
     *  uuid[0] so a tier does not tick in lockstep). */
    public static long phaseOffsetMs(UUID uuid,
            long intervalMs) {
        if (uuid == null || intervalMs <= 0L) return 0L;
        long h = uuid.getMostSignificantBits()
                ^ uuid.getLeastSignificantBits();
        return Math.floorMod(h, intervalMs);
    }

    /**
     * Due check with stagger: the effective interval is
     * shortened by a per-avatar phase slice (max 33 ms),
     * so avatars whose last tick landed on the same frame
     * spread across the following frames instead of
     * composing 159-bone skeletons in one spike.
     */
    public static boolean isDue(long nowMs, long lastMs,
            long intervalMs, long phaseMs) {
        if (intervalMs <= 16L) {
            return nowMs - lastMs >= intervalMs;
        }
        long slice = Math.min(33L,
                Math.floorMod(phaseMs, intervalMs));
        return nowMs - lastMs >= intervalMs - slice;
    }

    /** Avatar physics visual writeback gate (Firestorm
     *  pixel-area physics LOD, distance form): full tier
     *  inside 20 m, self always; simplified never. */
    public static boolean physicsAllowed(int tier,
            float distanceM, boolean self) {
        if (self) return true;
        return tier == TIER_FULL
                && distanceM <= PHYSICS_MAX_DIST_M;
    }

    /** Nametag fade 48 m -&gt; 80 m cutoff; self exempt.
     *  Names stay readable across a club; beyond 80 m a
     *  constant-size tag is clutter, not information. */
    public static float nametagAlpha(float distanceM,
            boolean self) {
        if (self || distanceM <= NAMETAG_FADE_START_M) {
            return 1.0f;
        }
        if (distanceM >= NAMETAG_CUTOFF_M) return 0.0f;
        return 1.0f - (distanceM - NAMETAG_FADE_START_M)
                / (NAMETAG_CUTOFF_M - NAMETAG_FADE_START_M);
    }

    /**
     * Complexity estimate from counts Phoenix already
     * holds (worn prims / faces / rigged prims). Not
     * Firestorm ARC (that needs per-prim triangle and
     * texture costs; the scan fields added in 9.108-dev
     * are the path to it) -- a submission-cost proxy in
     * the same spirit: every worn prim/face is a per-frame
     * classify+uniform+bind+draw in the rigged path.
     */
    public static long complexityEstimate(int wornPrims,
            int wornFaces, int riggedPrims) {
        return Math.max(0, wornPrims) * 200L
                + Math.max(0, wornFaces) * 80L
                + Math.max(0, riggedPrims) * 300L;
    }

    /** BUILD 9.112 allocation result, per candidate
     *  index. Counts/sums describe the final tiers. */
    public static final class Result {
        public final int[] tiers;
        /** 1-based priority rank per candidate. */
        public final int[] ranks;
        /** BUILD 9.114: trim-protection set per
         *  candidate (self / picked / within
         *  COMPLEXITY_DEMOTE_MIN_DIST_M of self, exit
         *  22 m for incumbents; 9.113 bounded it to
         *  self + picked + nearest-1 within 4 m).
         *  Protected avatars are always full (whether
         *  or not the simplified tier is enabled) and never
         *  complexity/budget/count trimmed. Computed
         *  at resort time; DrawList stores it per
         *  entry because it cannot be re-derived per
         *  avatar between resorts. */
        public final boolean[] budgetProtected;
        /** BUILD 9.113: per candidate, held a full
         *  slot pre-budget and was removed by the
         *  aggregate budget pass. */
        public final boolean[] budgetDemoted;
        public int fullCount;
        public int simplifiedCount;
        public int namesOnlyCount;
        /** BUILD 9.122: impostor-tier count. */
        public int impostorCount;
        /** Known complexity summed over the full set,
         *  after any budget demotion. */
        public long fullComplexitySum;
        /** BUILD 9.114: complexity of trim-protected
         *  full avatars (self / picked / everyone
         *  within 20 m); the floor neither the budget
         *  nor the count limit can shed. It may
         *  exceed the aggregate budget in a dense
         *  near crowd -- that is Nessa's 9.114 trade,
         *  reported here, not hidden. */
        public long protectedComplexitySum;
        public int budgetDemotedCount;
        /** BUILD 9.198: near-impostor promotion.
         *  nearChallengerIndex is the nearest
         *  non-full non-self/non-picked candidate
         *  within NEAR_PROMOTE_MAX_DIST_M of self
         *  (-1: none); nearPromotedCount is 1 when
         *  it swapped into a full slot it did not
         *  already hold last resort, with the
         *  promoted/demoted candidate indices and
         *  their distances to self. Ranks are the
         *  pixel-area ranks and do not change. */
        public int nearChallengerIndex = -1;
        public int nearPromotedCount;
        public int nearPromotedIndex = -1;
        public int nearDemotedIndex = -1;
        public float nearPromotedDistM = -1.0f;
        public float nearDemotedDistM = -1.0f;

        Result(int n) {
            this.tiers = new int[n];
            this.ranks = new int[n];
            this.budgetProtected = new boolean[n];
            this.budgetDemoted = new boolean[n];
        }
    }

    /** BUILD 9.122: impostor snapshot refresh period
     *  in frames by rank band, Firestorm
     *  computeUpdatePeriod exactly: rank <= 3x cap
     *  -> 32, rank <= 4x cap -> 48, beyond -> 64.
     *  Rank is 1-based with self rank 1. */
    public static int impostorRefreshPeriodFrames(
            int rank, int cap) {
        int c = Math.max(1, cap);
        if (rank <= 3 * c) return 32;
        if (rank <= 4 * c) return 48;
        return 64;
    }

    /** BUILD 9.122: refresh due check. No snapshot
     *  yet (lastCaptureFrame < 0) is always due --
     *  DrawableAvatar falls back to a full draw until
     *  the first snapshot lands, never naked. The
     *  per-avatar phase (0..period-1, from UUID)
     *  staggers refreshes so a crowd tier does not
     *  recapture in lockstep on one frame. */
    public static boolean impostorRefreshDue(
            long frame, long lastCaptureFrame,
            int rank, int cap, int phase) {
        if (lastCaptureFrame < 0L) return true;
        int period = impostorRefreshPeriodFrames(rank, cap);
        long elapsed = frame - lastCaptureFrame;
        if (elapsed < 0L) return true;
        int ph = Math.floorMod(phase, period);
        /* Firestorm shape: refresh on the avatar's
         * phase frame of each period, once at least
         * one period has elapsed; the elapsed>=2x
         * escape covers frame-counter jumps (surface
         * recreation) so a snapshot cannot go stale
         * forever waiting for its phase. */
        return elapsed >= period
                && (Math.floorMod(frame + ph, period) == 0L
                        || elapsed >= 2L * period);
    }

    /** Priority band: 0 self, 1 picked, 2 within
     *  NEAR_PRIORITY_M of self, 3 within the 12 m
     *  band of self, 4 everyone else. Bands order
     *  the far slots and simplified claim; BUILD
     *  9.114 trim exemption is isTrimProtected
     *  (20 m), not a band. */
    public static int priorityBand(boolean self,
            boolean picked, float distSelfM) {
        if (self) return 0;
        if (picked) return 1;
        if (distSelfM <= NEAR_PRIORITY_M) return 2;
        if (distSelfM <= COMPLEXITY_NEAR_GUARD_M) return 3;
        return 4;
    }

    /** Per-avatar leg protection: exempt from
     *  complexity slot-skipping during full-slot
     *  fill. BUILD 9.114 radius is
     *  COMPLEXITY_DEMOTE_MIN_DIST_M (20 m, was 6 m);
     *  entry radius only -- assignTiers uses
     *  isTrimProtected, which adds incumbent exit
     *  hysteresis. No friend flag: the only caller
     *  passed false, and Firestorm parity would be
     *  complexity-leg exemption only anyway. */
    public static boolean isPerAvatarProtected(boolean self,
            boolean picked, float distSelfM) {
        return self || picked
                || distSelfM <= PER_AVATAR_PROTECT_M;
    }

    /** BUILD 9.114: the single trim-protection
     *  predicate. Self / picked at any distance, or
     *  within COMPLEXITY_DEMOTE_MIN_DIST_M of self
     *  (incumbents, wasFull last resort, to the
     *  22 m exit radius). A protected avatar is
     *  never complexity slot-skipped, never
     *  aggregate-budget demoted, never count-limit
     *  overflowed, and never assigned the simplified
     *  tier -- inside 20 m there is no naked system
     *  body, however heavy the outfit or however
     *  floored Adaptive is. Unknown distance
     *  (Float.MAX_VALUE) is far, hence demotable,
     *  matching the existing dist() convention. */
    public static boolean isTrimProtected(boolean self,
            boolean picked, boolean wasFull,
            float distSelfM) {
        if (self || picked) return true;
        float radius = wasFull
                ? COMPLEXITY_DEMOTE_EXIT_DIST_M
                : COMPLEXITY_DEMOTE_MIN_DIST_M;
        return distSelfM <= radius;
    }

    /**
     * BUILD 9.122: Firestorm-parity allocation
     * (llvoavatar.cpp cullAvatarsByPixelArea +
     * computeUpdatePeriod). Ranking is screen pixel
     * area, largest first, with self rank 1 and the
     * picked avatar protected next (Phoenix pick
     * protection; Firestorm has no pick concept in
     * the cull). There is NO distance/near protection
     * in the cap: the first fullLimit avatars by rank
     * (self counted, picked counted when present)
     * draw full and everyone past the cap is an
     * impostor -- a clothed snapshot billboard -- at
     * any distance, inside 20 m included. That is
     * what lets Adaptive flooring to 3 actually shed
     * a near crowd (Moore: 17 full within 16.3 m at
     * 5.5 FPS) without rendering anyone naked: the
     * attachment-stripping simplified tier is never
     * assigned inside COMPLEXITY_DEMOTE_MIN_DIST_M
     * (22 m incumbent exit), and DrawableAvatar draws
     * full when no snapshot is available.
     *
     * Retired from assignment (Firestorm defaults:
     * complexity cap 0 = unlimited, no aggregate
     * budget): the per-avatar complexity slot-skip
     * and the 900k aggregate-budget demotion. The
     * complexity estimate is still summed for the
     * scan; budgetProtected now means self/picked
     * (the only protected set), budgetDemoted is
     * always false. complexityEnabled is retained in
     * the signature for caller compatibility and no
     * longer changes tiers.
     *
     * simplifiedEnabled is the impostor toggle
     * (settings "Avatar impostors", same pref key).
     * On: overflow -> impostor (bounded by
     * IMPOSTOR_EXTRA_CAP, then names-only). Off:
     * far overflow (>20 m, 22 m exit) -> simplified
     * (SIMPLIFIED_EXTRA_CAP) then names-only, and
     * near overflow stays FULL -- the 9.114/9.120
     * no-naked-near fence, at the cost the user
     * opted back into.
     *
     * Score area is caller hysteresis-boosted for
     * incumbents (wasFull x1.25), so rank boundaries
     * do not flicker at the 1 Hz resort. Ties by
     * candidate index. All arrays parallel, length
     * n; null/short arrays read as false/0.
     */
    public static Result assignTiers(
            boolean[] self, boolean[] picked,
            boolean[] wasFull,
            float[] distSelfM, double[] rawArea,
            double[] scoreArea, long[] complexity,
            int fullLimit, boolean simplifiedEnabled,
            boolean complexityEnabled,
            long aggregateBudget) {
        return assignTiers(self, picked, wasFull,
                distSelfM, rawArea, scoreArea, complexity,
                fullLimit, simplifiedEnabled,
                complexityEnabled, aggregateBudget,
                self == null ? 0 : self.length);
    }

    /* BUILD 9.122: explicit candidate count -- the
     * caller reuses scratch arrays that may be longer
     * than the live candidate set; stale tail entries
     * must never rank. */
    public static Result assignTiers(
            boolean[] self, boolean[] picked,
            boolean[] wasFull,
            float[] distSelfM, double[] rawArea,
            double[] scoreArea, long[] complexity,
            int fullLimit, boolean simplifiedEnabled,
            boolean complexityEnabled,
            long aggregateBudget, int candidateCount) {
        int n = Math.max(0, Math.min(candidateCount,
                self == null ? 0 : self.length));
        Result result = new Result(n);
        if (n == 0) return result;
        int limit = Math.max(1, fullLimit);
        boolean impostorsEnabled = simplifiedEnabled;

        Integer[] order = new Integer[n];
        for (int i = 0; i < n; i++) order[i] = i;
        final boolean[] selfF = self;
        final boolean[] pickedF = picked;
        final double[] scoreF = scoreArea;
        java.util.Arrays.sort(order,
                new java.util.Comparator<Integer>() {
            @Override public int compare(Integer a,
                    Integer b) {
                int bandA = flag(selfF, a) ? 0
                        : flag(pickedF, a) ? 1 : 2;
                int bandB = flag(selfF, b) ? 0
                        : flag(pickedF, b) ? 1 : 2;
                if (bandA != bandB) {
                    return Integer.compare(bandA, bandB);
                }
                int c = Double.compare(area(scoreF, b),
                        area(scoreF, a));
                return c != 0 ? c
                        : Integer.compare(a, b);
            }
        });
        for (int r = 0; r < n; r++) {
            result.ranks[order[r]] = r + 1;
            result.tiers[order[r]] = TIER_NAMES_ONLY;
        }

        /* Protected set: self + picked only (Firestorm
         * self rank 1; Phoenix pick protection). Near
         * avatars are protected from the simplified
         * tier by isTrimProtected below, not from the
         * impostor cap. */
        for (int i = 0; i < n; i++) {
            result.budgetProtected[i] = flag(self, i)
                    || flag(picked, i);
        }

        boolean[] full = new boolean[n];
        int fullUsed = 0;
        for (int r = 0; r < n; r++) {
            int i = order[r];
            if (result.budgetProtected[i]) {
                full[i] = true;
                fullUsed++;
            }
        }
        for (int r = 0; r < n && fullUsed < limit; r++) {
            int i = order[r];
            if (full[i]) continue;
            full[i] = true;
            fullUsed++;
        }
        /* BUILD 9.198: near-impostor promotion (scan
         * 67). One bounded swap after the initial
         * full selection, impostors on only: the
         * nearest non-full avatar within
         * NEAR_PROMOTE_MAX_DIST_M of self takes the
         * slot of the lowest-ranked full avatar at
         * least NEAR_PROMOTE_MIN_GAP_M farther from
         * self. Self/picked are never challenger or
         * victim; cap 1 never swaps (the only slot
         * is self's). Cap/fullCount unchanged -- the
         * demoted avatar impostors, clothed, in the
         * materialization below. Next resort the
         * promoted avatar carries the wasFull
         * hysteresis boost and the demoted one does
         * not, so the swap is stable, not a flap. */
        if (impostorsEnabled && limit >= 2) {
            int challenger = -1;
            float challengerDist = Float.MAX_VALUE;
            for (int r = 0; r < n; r++) {
                int i = order[r];
                if (full[i] || flag(self, i)
                        || flag(picked, i)) {
                    continue;
                }
                float d = dist(distSelfM, i);
                if (d <= NEAR_PROMOTE_MAX_DIST_M
                        && d < challengerDist) {
                    challenger = i;
                    challengerDist = d;
                }
            }
            result.nearChallengerIndex = challenger;
            if (challenger >= 0) {
                int victim = -1;
                for (int r = n - 1; r >= 0; r--) {
                    int i = order[r];
                    if (!full[i] || flag(self, i)
                            || flag(picked, i)) {
                        continue;
                    }
                    if (dist(distSelfM, i)
                            >= challengerDist
                                    + NEAR_PROMOTE_MIN_GAP_M) {
                        victim = i;
                        break;
                    }
                }
                if (victim >= 0) {
                    full[challenger] = true;
                    full[victim] = false;
                    /* Count only a genuine new full
                     * entry: in a settled crowd the
                     * initial selection can flip the
                     * same pair each resort and the
                     * swap restores the same final
                     * tiers -- that is stability, not
                     * a new promotion to count. */
                    result.nearPromotedCount =
                            flag(wasFull, challenger)
                                    ? 0 : 1;
                    result.nearPromotedIndex = challenger;
                    result.nearDemotedIndex = victim;
                    result.nearPromotedDistM = challengerDist;
                    result.nearDemotedDistM =
                            dist(distSelfM, victim);
                }
            }
        }
        /* Impostors off: near overflow stays full
         * (never simplified/names-only inside 20 m).
         * With impostors on this pass does not run --
         * near overflow impostors, clothed. */
        if (!impostorsEnabled) {
            for (int i = 0; i < n; i++) {
                if (!full[i] && isTrimProtected(
                        flag(self, i), flag(picked, i),
                        flag(wasFull, i),
                        dist(distSelfM, i))) {
                    full[i] = true;
                }
            }
        }

        int impostorUsed = 0;
        int simplifiedUsed = 0;
        for (int r = 0; r < n; r++) {
            int i = order[r];
            if (full[i]) {
                result.tiers[i] = TIER_FULL;
                result.fullCount++;
                result.fullComplexitySum
                        += complexityAt(complexity, i);
                if (result.budgetProtected[i]) {
                    result.protectedComplexitySum
                            += complexityAt(complexity, i);
                }
            } else if (impostorsEnabled
                    && impostorUsed < IMPOSTOR_EXTRA_CAP) {
                result.tiers[i] = TIER_IMPOSTOR;
                result.impostorCount++;
                impostorUsed++;
            } else if (!impostorsEnabled
                    && !isTrimProtected(flag(self, i),
                            flag(picked, i),
                            flag(wasFull, i),
                            dist(distSelfM, i))
                    && simplifiedUsed
                            < SIMPLIFIED_EXTRA_CAP) {
                result.tiers[i] = TIER_SIMPLIFIED;
                result.simplifiedCount++;
                simplifiedUsed++;
            } else {
                result.tiers[i] = TIER_NAMES_ONLY;
                result.namesOnlyCount++;
            }
        }
        return result;
    }

    /* BUILD 9.113: effective distance for near
     * ranking / band-2 order. Incumbents (wasFull)
     * rank x NEAR_HYSTERESIS_FACTOR, so a challenger
     * must be >15% closer to steal protection or
     * band-2 order. */
    private static double effectiveDist(float[] distSelfM,
            boolean[] wasFull, int i) {
        return dist(distSelfM, i)
                * (flag(wasFull, i)
                        ? NEAR_HYSTERESIS_FACTOR : 1.0);
    }

    /* Budget victim order: lowest victim key first
     * (BUILD 9.113: raw pixel area x hysteresisBoost(
     * wasFull) -- last resort's victim, unboosted, is
     * re-demoted in preference to last resort's
     * survivor, x1.25 key, unless areas move >25%;
     * sticky victim), tie highest complexity, then
     * lowest priority (largest rank), then index. */
    private static boolean budgetDemoteFirst(int a, int b,
            double[] rawArea, boolean[] wasFull,
            long[] complexity, int[] ranks) {
        int c = Double.compare(
                area(rawArea, a)
                        * hysteresisBoost(flag(wasFull, a)),
                area(rawArea, b)
                        * hysteresisBoost(flag(wasFull, b)));
        if (c != 0) return c < 0;
        c = Long.compare(complexityAt(complexity, b),
                complexityAt(complexity, a));
        if (c != 0) return c < 0;
        if (ranks[a] != ranks[b]) {
            return ranks[a] > ranks[b];
        }
        return a < b;
    }

    private static boolean flag(boolean[] a, int i) {
        return a != null && i < a.length && a[i];
    }

    private static float dist(float[] a, int i) {
        return a == null || i >= a.length
                ? Float.MAX_VALUE : a[i];
    }

    private static double area(double[] a, int i) {
        return a == null || i >= a.length ? 0.0 : a[i];
    }

    private static long complexityAt(long[] a, int i) {
        if (a == null || i >= a.length) return 0L;
        return Math.max(0L, a[i]);
    }

    public static String tierName(int tier) {
        switch (tier) {
            case TIER_FULL: return "full";
            case TIER_SIMPLIFIED: return "simplified";
            case TIER_IMPOSTOR: return "impostor";
            default: return "names-only";
        }
    }
}
