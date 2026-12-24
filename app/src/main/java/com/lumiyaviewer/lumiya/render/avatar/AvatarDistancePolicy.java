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

        Result(int n) {
            this.tiers = new int[n];
            this.ranks = new int[n];
            this.budgetProtected = new boolean[n];
            this.budgetDemoted = new boolean[n];
        }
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
     * BUILD 9.112: one pure allocation replaces the
     * sequential tierFor. BUILD 9.114/9.120 invariants:
     * every trim-protected avatar (self / picked /
     * within COMPLEXITY_DEMOTE_MIN_DIST_M of self,
     * incumbents to the 22 m exit radius) is FULL
     * regardless of the simplified-tier toggle --
     * no complexity slot-skip, no budget demotion,
     * no count-limit overflow, never simplified --
     * so fullCount may exceed fullLimit by the near
     * crowd alone: fullCount &lt;= max(limit,
     * protectedCount). The FAR full set keeps the
     * 9.112 hard limit exactly: far avatars fill
     * only the slots the protected set leaves
     * (max(0, limit - protectedCount)), are the
     * only complexity/budget victims, and are the
     * only simplified assignees
     * (simplifiedCount &lt;= SIMPLIFIED_EXTRA_CAP).
     * BUILD 9.120: with simplified off, protected
     * near avatars still draw full and only FAR
     * overflow is names-only; both complexity legs
     * remain inert on that path. The toggle chooses
     * the far overflow presentation, never whether
     * a near avatar draws.
     *
     * Priority: band, then band 2 closest-to-self
     * first (effective distance, incumbents
     * x NEAR_HYSTERESIS_FACTOR), then score area;
     * bands 3-4 score area (caller hysteresis-boosts
     * incumbents), ties by candidate index. Bands
     * order the far slots / simplified claim; they
     * no longer decide whether a near avatar is
     * full. distSelfM is distance to the self
     * avatar (caller falls back to camera distance
     * when self is not a candidate); camera distance
     * still drives pixel area/throttling elsewhere.
     * wasFull is last resort's full set (null/short
     * reads false) and drives the 20/22 m Schmitt
     * trigger plus victim stickiness.
     *
     * Far full slots fill in priority order,
     * skipping (slot passes on) candidates over the
     * per-avatar ceiling when both complexity legs
     * are on. Then the aggregate budget demotes
     * lowest victim key first (raw pixel area
     * x hysteresisBoost(wasFull) -- sticky victim;
     * tie: highest complexity, then lowest
     * priority) until the full-set sum fits or only
     * protected / zero-complexity avatars remain;
     * the protected near floor may exceed the
     * budget and is reported, never shed. No
     * backfill in the same resort. Simplified slots
     * go to remaining FAR candidates in priority
     * order; rest names-only. Complexity 0 (unbuilt
     * candidate) counts 0 and is never
     * budget-demoted: demoting it sheds nothing.
     *
     * All arrays parallel, length n; null/short
     * arrays read as false/0 so the render thread
     * cannot crash on a malformed candidate set.
     */
    public static Result assignTiers(
            boolean[] self, boolean[] picked,
            boolean[] wasFull,
            float[] distSelfM, double[] rawArea,
            double[] scoreArea, long[] complexity,
            int fullLimit, boolean simplifiedEnabled,
            boolean complexityEnabled,
            long aggregateBudget) {
        int n = self == null ? 0 : self.length;
        Result result = new Result(n);
        if (n == 0) return result;
        int limit = Math.max(1, fullLimit);
        boolean legsOn = simplifiedEnabled
                && complexityEnabled;

        Integer[] order = new Integer[n];
        for (int i = 0; i < n; i++) order[i] = i;
        final boolean[] selfF = self;
        final boolean[] pickedF = picked;
        final boolean[] wasFullF = wasFull;
        final float[] distF = distSelfM;
        final double[] scoreF = scoreArea;
        java.util.Arrays.sort(order,
                new java.util.Comparator<Integer>() {
            @Override public int compare(Integer a,
                    Integer b) {
                int bandA = priorityBand(flag(selfF, a),
                        flag(pickedF, a), dist(distF, a));
                int bandB = priorityBand(flag(selfF, b),
                        flag(pickedF, b), dist(distF, b));
                if (bandA != bandB) {
                    return Integer.compare(bandA, bandB);
                }
                if (bandA == 2) {
                    /* BUILD 9.113: effective distance
                     * (incumbent x0.85); membership
                     * above stays raw-distance. */
                    int c = Double.compare(
                            effectiveDist(distF, wasFullF, a),
                            effectiveDist(distF, wasFullF, b));
                    if (c != 0) return c;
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

        /* BUILD 9.114: trim-protection set, uncapped
         * within COMPLEXITY_DEMOTE_MIN_DIST_M (exit
         * 22 m for incumbents). Replaces the 9.113
         * bounded self + picked + nearest-1 set,
         * whose budget victims were the 2nd-nearest
         * avatar beside her, demoted into the naked
         * simplified tier. */
        for (int i = 0; i < n; i++) {
            result.budgetProtected[i] = isTrimProtected(
                    flag(self, i), flag(picked, i),
                    flag(wasFull, i), dist(distSelfM, i));
        }

        /* BUILD 9.120 full admission, always two
         * passes: every protected (near / self /
         * picked) avatar is full first, however many
         * there are, however heavy, and whether or
         * not simplified distant avatars are enabled;
         * far avatars then fill only the slots left
         * under the hard limit, with per-avatar
         * complexity slot-passing when those legs are
         * on. Simplified off changes only far
         * overflow (names-only below). */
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
            if (legsOn
                    && complexityAt(complexity, i)
                            > COMPLEXITY_LIMIT
                    && !isPerAvatarProtected(flag(self, i),
                            flag(picked, i),
                            dist(distSelfM, i))) {
                continue;
            }
            full[i] = true;
            fullUsed++;
        }

        /* Aggregate budget pass, no backfill. */
        long sum = 0L;
        for (int i = 0; i < n; i++) {
            if (full[i]) sum += complexityAt(complexity, i);
        }
        if (legsOn) {
            while (sum > aggregateBudget) {
                int victim = -1;
                for (int i = 0; i < n; i++) {
                    if (!full[i]
                            || complexityAt(complexity, i)
                                    <= 0L
                            || result.budgetProtected[i]) {
                        continue;
                    }
                    if (victim < 0
                            || budgetDemoteFirst(i, victim,
                                    rawArea, wasFull,
                                    complexity,
                                    result.ranks)) {
                        victim = i;
                    }
                }
                if (victim < 0) break;
                full[victim] = false;
                result.budgetDemoted[victim] = true;
                sum -= complexityAt(complexity, victim);
                result.budgetDemotedCount++;
            }
        }

        /* Simplified slots in priority order, FAR
         * candidates only (a protected avatar is
         * full above; the explicit guard keeps the
         * no-naked-near invariant even if admission
         * changes), then names-only. Counts/sums
         * from final tiers. */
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
            } else if (simplifiedEnabled
                    && !result.budgetProtected[i]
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
            default: return "names-only";
        }
    }
}
