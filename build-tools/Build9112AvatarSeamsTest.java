import static org.junit.Assert.*;
import org.junit.Test;
import java.nio.file.*;
import com.lumiyaviewer.lumiya.render.avatar.AvatarDistancePolicy;
import com.lumiyaviewer.lumiya.render.avatar.AvatarDistancePolicy.Result;

/* BUILD 9.112 avatar seams: hard avatar limit +
 * aggregate 900k complexity budget + priority bands
 * (desk build9112-desk/avatar.md section 6 cases).
 * Pure policy tests; device verdict pending. The
 * regression fence is case 1: the 9.111-dev ElvenMyst
 * scan rendered 9/7/6 full at limit 5 through the
 * unbounded 12 m near exemption. BUILD 9.114
 * INVERSION: Nessa ruled near avatars must never be
 * trim-demoted into the naked simplified tier, so
 * within 20 m full overflow is intentional again --
 * bounded by the 20 m radius, with the hard limit
 * intact for far avatars. Near cases below assert
 * the 9.114 outcomes. */
public class Build9112AvatarSeamsTest {
    private static final int FULL =
            AvatarDistancePolicy.TIER_FULL;
    private static final int SIMP =
            AvatarDistancePolicy.TIER_SIMPLIFIED;
    private static final int NAMES =
            AvatarDistancePolicy.TIER_NAMES_ONLY;
    private static final int IMP =
            AvatarDistancePolicy.TIER_IMPOSTOR;
    private static final long LIGHT = 10_000L;
    private static final long HEAVY = 200_000L;

    /* Candidate builder: index 0 is self at 0 m by
     * default, everyone else 30 m from self, light,
     * raw == score area descending by index. */
    private static final class B {
        final boolean[] self, picked, wasFull;
        final float[] dist;
        final double[] raw, score;
        final long[] cx;
        B(int n) {
            self = new boolean[n];
            picked = new boolean[n];
            /* BUILD 9.113: wasFull defaults false. */
            wasFull = new boolean[n];
            dist = new float[n];
            raw = new double[n];
            score = new double[n];
            cx = new long[n];
            for (int i = 0; i < n; i++) {
                dist[i] = 30f;
                raw[i] = score[i] = 1000.0 - 10.0 * i;
                cx[i] = LIGHT;
            }
            if (n > 0) {
                self[0] = true;
                dist[0] = 0f;
            }
        }
        B dist(int i, float d) { dist[i] = d; return this; }
        B cx(int i, long v) { cx[i] = v; return this; }
        B allCx(long v) {
            for (int i = 0; i < cx.length; i++) cx[i] = v;
            return this;
        }
        B picked(int i) { picked[i] = true; return this; }
        B noSelf() {
            for (int i = 0; i < self.length; i++) {
                self[i] = false;
            }
            return this;
        }
        B area(int i, double rawArea, double scoreArea) {
            raw[i] = rawArea;
            score[i] = scoreArea;
            return this;
        }
        Result go(int limit) {
            return go(limit, true, true);
        }
        Result go(int limit, boolean simplified,
                boolean complexity) {
            Result r = AvatarDistancePolicy.assignTiers(
                    self, picked, wasFull, dist, raw, score, cx,
                    limit, simplified, complexity,
                    AvatarDistancePolicy
                            .AGGREGATE_COMPLEXITY_BUDGET);
            /* 9.122 intentional: impostor allocation.
             * Protected = self/picked only; full <=
             * max(limit, protected) with impostors on;
             * off, near overflow stays full. Counts
             * sum incl. impostor; demoted always 0. */
            int protectedCount = 0;
            for (int i = 0; i < self.length; i++) {
                if (self[i] || picked[i]) protectedCount++;
                assertEquals(self[i] || picked[i],
                        r.budgetProtected[i]);
                assertFalse(r.budgetDemoted[i]);
                if (r.tiers[i] == SIMP) {
                    assertFalse(simplified);
                    assertTrue(dist[i] > 20f);
                }
            }
            assertEquals(0, r.budgetDemotedCount);
            if (simplified) {
                assertTrue(r.fullCount <= Math.max(
                        Math.max(1, limit),
                        protectedCount));
            }
            assertTrue(r.simplifiedCount
                    <= AvatarDistancePolicy
                            .SIMPLIFIED_EXTRA_CAP);
            assertTrue(r.impostorCount
                    <= AvatarDistancePolicy
                            .IMPOSTOR_EXTRA_CAP);
            assertEquals(self.length, r.fullCount
                    + r.impostorCount + r.simplifiedCount
                    + r.namesOnlyCount);
            return r;
        }
    }

    /* Case 1: scan replay, 9.114 inversion. All
     * distances <=20 m, so all 10 are full at limit
     * 5 (near overflow intentional, no naked
     * simplified near); far hard limit is case 3/6
     * territory and Build9114 case 3. */
    @Test public void scanReplayHardLimit() {
        B b = new B(10);
        float[] d = {0f, 2f, 4f, 7f, 9f, 11f, 3f, 13f,
                20f, 5f};
        for (int i = 0; i < 10; i++) b.dist(i, d[i]);
        /* 9.122 intentional: cap binds near too,
         * overflow clothed impostor. */
        Result r = b.go(5);
        assertEquals(5, r.fullCount);
        assertEquals(5, r.impostorCount);
        assertEquals(0, r.simplifiedCount);
        assertEquals(0, r.namesOnlyCount);
        for (int n : new int[]{8, 6}) {
            B v = new B(n);
            for (int i = 1; i < n; i++) v.dist(i, 3f + i);
            Result vr = v.go(5);
            assertEquals(5, vr.fullCount);
            assertEquals(n - 5, vr.impostorCount);
            assertEquals(0, vr.simplifiedCount);
        }
        B near = new B(10);
        for (int i = 1; i < 10; i++) near.dist(i, 8f + i * 0.4f);
        assertEquals(5, near.go(5).fullCount);
    }

    /* Case 2: self counts toward the limit. */
    @Test public void selfCounts() {
        Result r = new B(10).go(3);
        assertEquals(FULL, r.tiers[0]);
        assertEquals(1, r.ranks[0]);
        assertEquals(3, r.fullCount);
    }

    /* Case 3: picked priority, bounded by the limit. */
    @Test public void pickedPriority() {
        B b = new B(10).picked(9).area(9, 1.0, 1.0);
        Result r = b.go(5);
        assertEquals(FULL, r.tiers[9]);
        assertEquals(2, r.ranks[9]);
        assertEquals(5, r.fullCount);
        /* BUILD 9.114: picked is trim-protected at
         * any distance, full even at limit 1. */
        Result one = new B(10).picked(9).go(1);
        assertEquals(2, one.fullCount);
        assertEquals(FULL, one.tiers[0]);
        assertEquals(FULL, one.tiers[9]);
    }

    /* Case 4: 9.114 inversion -- near overflow
     * avatars are full, never simplified-naked. */
    @Test public void nearPriorityBounded() {
        B b = new B(9);
        for (int i = 1; i < 9; i++) b.dist(i, 0.5f * i);
        /* 9.122 intentional: near overflow impostor. */
        Result r = b.go(5);
        assertEquals(5, r.fullCount);
        assertEquals(4, r.impostorCount);
        assertEquals(0, r.simplifiedCount);
        assertEquals(0, r.namesOnlyCount);
    }

    /* Case 5: per-avatar complexity leg + protection. */
    @Test public void perAvatarLeg() {
        // BUILD 9.114: heavy at 8 m is inside the
        // 20 m no-trim radius: full. Heavy far
        // (30 m): simplified, slot passes on.
        Result nearHeavy = new B(3).dist(1, 8f)
                .cx(1, HEAVY).go(2);
        assertEquals(FULL, nearHeavy.tiers[1]);
        /* 9.122 intentional: no complexity slot-skip. */
        Result r = new B(3).cx(1, HEAVY).go(2);
        assertEquals(FULL, r.tiers[1]);
        assertEquals(IMP, r.tiers[2]);
        // Same heavy at 5 m / picked / self: full.
        assertEquals(FULL, new B(3).dist(1, 5f)
                .cx(1, HEAVY).go(2).tiers[1]);
        assertEquals(FULL, new B(3).picked(1)
                .cx(1, HEAVY).go(2).tiers[1]);
        assertEquals(FULL, new B(3).cx(0, HEAVY)
                .go(1).tiers[0]);
        assertEquals(900_000L, AvatarDistancePolicy
                .AGGREGATE_COMPLEXITY_BUDGET);
        /* BUILD 9.114 intentional change: trim
         * protection radius 20.0 uncapped (9.113:
         * 4.0 bounded nearest-1); band-2 radius
         * stays 6.0, priority bands unchanged. */
        assertEquals(20.0f, AvatarDistancePolicy
                .BUDGET_PROTECT_M, 0.001f);
        assertEquals(6.0f, AvatarDistancePolicy
                .NEAR_PRIORITY_M, 0.001f);
        assertEquals(20.0f, AvatarDistancePolicy
                .PER_AVATAR_PROTECT_M, 0.001f);
        assertEquals(2, AvatarDistancePolicy
                .priorityBand(false, false, 6f));
        assertEquals(3, AvatarDistancePolicy
                .priorityBand(false, false, 12f));
        assertEquals(4, AvatarDistancePolicy
                .priorityBand(false, false, 12.1f));
        assertTrue(AvatarDistancePolicy
                .isPerAvatarProtected(false, false, 20f));
        assertFalse(AvatarDistancePolicy
                .isPerAvatarProtected(false, false, 20.1f));
    }

    /* Case 6: aggregate budget demotes lowest raw
     * pixel area first, no backfill. 16 x 100k at
     * limit 16 -> 7 demoted, 9 full, sum exactly 900k. */
    @Test public void aggregateBudget() {
        B b = new B(16).allCx(100_000L);
        // Raw area ascending by index (idx1 smallest
        // demotable); score == raw.
        for (int i = 1; i < 16; i++) {
            b.area(i, 100.0 + i, 100.0 + i);
        }
        /* 9.122 intentional: no aggregate budget
         * (Firestorm cap unlimited). */
        Result r = b.go(16);
        assertEquals(0, r.budgetDemotedCount);
        assertEquals(16, r.fullCount);
        assertEquals(1_600_000L, r.fullComplexitySum);
        assertEquals(100_000L, r.protectedComplexitySum);
        for (int i = 0; i < 16; i++) {
            assertEquals(FULL, r.tiers[i]);
        }
        assertEquals(0, r.simplifiedCount);
    }

    /* Case 7: protected sum alone over budget stays;
     * every demotable full avatar is demoted and the
     * protected sum is reported. */
    @Test public void budgetProtection() {
        B b = new B(8);
        b.cx(0, 500_000L).picked(1).cx(1, 500_000L)
                .dist(2, 3f).cx(2, 500_000L);
        /* 9.122 intentional: budget retired. */
        Result r = b.go(5);
        assertEquals(5, r.fullCount);
        assertEquals(0, r.budgetDemotedCount);
        assertEquals(1_000_000L, r.protectedComplexitySum);
        assertEquals(1_520_000L, r.fullComplexitySum);
        for (int i = 0; i < 5; i++) {
            assertEquals(FULL, r.tiers[i]);
        }
        for (int i = 5; i < 8; i++) {
            assertEquals(IMP, r.tiers[i]);
        }
    }

    /* Case 8: budget tie-breaks. */
    @Test public void budgetTieBreak() {
        // Equal raw areas: highest complexity first.
        B b = new B(9).cx(0, 0L);
        long[] cx = {150_000L, 140_000L, 130_000L,
                120_000L, 110_000L, 100_000L, 90_000L,
                80_000L};
        for (int i = 1; i < 9; i++) {
            b.cx(i, cx[i - 1]).area(i, 100.0,
                    1000.0 - i);
        }
        /* 9.122 intentional: budget retired. */
        Result r = b.go(9);
        assertEquals(0, r.budgetDemotedCount);
        assertEquals(FULL, r.tiers[1]);
        assertEquals(920_000L, r.fullComplexitySum);
        // Equal area + complexity: lowest priority
        // (smallest score area) demoted first.
        B t = new B(11).cx(0, 0L);
        for (int i = 1; i < 11; i++) {
            t.cx(i, 100_000L).area(i, 100.0, 1000.0 - i);
        }
        Result tr = t.go(11);
        assertEquals(0, tr.budgetDemotedCount);
        assertEquals(FULL, tr.tiers[10]);
        assertEquals(FULL, tr.tiers[1]);
    }

    /* Case 9: simplified cap; picked/near never names
     * while a far avatar holds a simplified slot. */
    @Test public void simplifiedCap() {
        B b = new B(40).picked(39).dist(38, 3f);
        /* 9.122 intentional: impostor cap 48. */
        Result r = b.go(3);
        assertEquals(3, r.fullCount);
        assertEquals(0, r.simplifiedCount);
        assertEquals(37, r.impostorCount);
        assertEquals(0, r.namesOnlyCount);
        assertEquals(FULL, r.tiers[39]);
        assertEquals(IMP, r.tiers[38]);
        // BUILD 9.114: crowd of near avatars all
        // full; the one far avatar is simplified,
        // never the reverse.
        B crowd = new B(22);
        for (int i = 1; i <= 20; i++) {
            crowd.dist(i, 0.25f * i);
        }
        crowd.dist(21, 60f);
        /* 9.122 intentional: cap binds near crowd. */
        Result cr = crowd.go(3);
        assertEquals(3, cr.fullCount);
        assertEquals(19, cr.impostorCount);
        assertEquals(IMP, cr.tiers[21]);
        assertEquals(IMP, cr.tiers[14]);
    }

    /* Case 10: toggles. Simplified off: over-limit
     * names-only, both complexity legs inert, hard
     * count stands. Complexity off: heavy stays full
     * within limit, budget inert. */
    @Test public void toggles() {
        B b = new B(10).allCx(HEAVY);
        /* 9.122 intentional: impostors off, far
         * overflow simplified. */
        Result off = b.go(5, false, true);
        assertEquals(5, off.fullCount);
        assertEquals(5, off.simplifiedCount);
        assertEquals(0, off.namesOnlyCount);
        assertEquals(0, off.budgetDemotedCount);
        Result noCx = new B(16).allCx(100_000L)
                .go(16, true, false);
        assertEquals(16, noCx.fullCount);
        assertEquals(0, noCx.budgetDemotedCount);
        assertEquals(1_600_000L, noCx.fullComplexitySum);
        Result heavy = new B(3).cx(1, HEAVY)
                .go(2, true, false);
        assertEquals(FULL, heavy.tiers[1]);
    }

    /* Case 11: degenerate inputs. */
    @Test public void degenerate() {
        Result empty = new B(0).go(5);
        assertEquals(0, empty.fullCount);
        assertEquals(0, empty.tiers.length);
        Result nul = AvatarDistancePolicy.assignTiers(
                null, null, null, null, null, null, null,
                5, true, true, 900_000L);
        assertEquals(0, nul.fullCount);
        // Self absent: caller supplies camera-distance
        // fallback in distSelf; bands still allocate.
        B b = new B(6).noSelf();
        for (int i = 0; i < 6; i++) b.dist(i, 2f + i);
        /* 9.122 intentional: cap binds, impostor
         * overflow at any distance. */
        Result r = b.go(2);
        assertEquals(2, r.fullCount);
        assertEquals(4, r.impostorCount);
        assertEquals(FULL, r.tiers[0]);
        assertEquals(FULL, r.tiers[1]);
        // Limit 0 / negative treated as 1, self full.
        for (int limit : new int[]{0, -3}) {
            Result lr = new B(5).go(limit);
            assertEquals(1, lr.fullCount);
            assertEquals(FULL, lr.tiers[0]);
        }
        // Complexity 0 (unbuilt) counts 0 and is never
        // budget-demoted ahead of a positive-complexity
        // avatar, even with the lowest raw area.
        B z = new B(12).cx(0, 0L).cx(1, 0L)
                .area(1, 1.0, 5000.0);
        for (int i = 2; i < 12; i++) {
            z.cx(i, 100_000L).area(i, 100.0 + i,
                    1000.0 - i);
        }
        /* 9.122 intentional: budget retired. */
        Result zr = z.go(12);
        assertEquals(0, zr.budgetDemotedCount);
        assertEquals(FULL, zr.tiers[1]);
        assertEquals(FULL, zr.tiers[2]);
        assertEquals(1_000_000L, zr.fullComplexitySum);
    }

    /* Case 12: hysteresis preserved in band 4. The
     * caller boosts an incumbent's score area 1.25x;
     * a challenger <=25% larger raw keeps losing. */
    @Test public void hysteresisPreserved() {
        B b = new B(3);
        b.area(1, 100.0, 100.0
                * AvatarDistancePolicy.HYSTERESIS_FACTOR);
        b.area(2, 120.0, 120.0);
        Result r = b.go(2);
        assertEquals(FULL, r.tiers[1]);
        assertEquals(IMP, r.tiers[2]);
        // Challenger >25% larger takes the slot.
        B c = new B(3);
        c.area(1, 100.0, 125.0);
        c.area(2, 130.0, 130.0);
        Result cr = c.go(2);
        assertEquals(IMP, cr.tiers[1]);
        assertEquals(FULL, cr.tiers[2]);
    }

    /* Wiring pins: allocation seam, force-resort on
     * limit/pick change, scan counters on DrawList,
     * tierFor gone. */
    @Test public void wiringPins() throws Exception {
        String policy = src(
                "render/avatar/AvatarDistancePolicy.java");
        assertTrue(policy.contains("assignTiers"));
        assertTrue(policy.contains(
                "AGGREGATE_COMPLEXITY_BUDGET"));
        assertTrue(policy.contains("900_000L"));
        assertFalse(policy.contains("int tierFor("));
        String drawList = src("render/spatial/DrawList.java");
        assertTrue(drawList.contains("assignTiers"));
        assertTrue(drawList.contains("forceResort"));
        assertTrue(drawList.contains("distSelf"));
        assertTrue(drawList.contains("avatarComplexitySum"));
        assertTrue(drawList.contains(
                "avatarProtectedComplexitySum"));
        assertTrue(drawList.contains(
                "avatarBudgetDemotedCount"));
        assertFalse(drawList.contains(".tierFor("));
        String tree = src("render/spatial/SpatialTree.java");
        assertTrue(tree.contains("lastAvatarLimit"));
        assertTrue(tree.contains("lastPickedForAvatars"));
        assertTrue(tree.contains("forceResort"));
    }

    private static String src(String p) throws Exception {
        return new String(Files.readAllBytes(Paths.get(
            "../app/src/main/java/com/lumiyaviewer/lumiya/"
            + p)), "UTF-8");
    }
}
