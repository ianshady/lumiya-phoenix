import static org.junit.Assert.*;
import org.junit.Test;
import java.nio.file.*;
import com.lumiyaviewer.lumiya.render.avatar.AvatarDistancePolicy;
import com.lumiyaviewer.lumiya.render.avatar.AvatarDistancePolicy.Result;

/* BUILD 9.113 avatar seams: bounded aggregate-budget
 * protection (desk build9113-desk/avatar.md section 7
 * cases). Pure policy tests; device verdict pending.
 * The regression fence is case 1: the 9.112-dev dense
 * scans exceeded the 900k budget by 36-38% with
 * demoted=0 because band 2 filled the full set with
 * exactly the <=6 m set that was 100% budget-protected.
 * Full reading 3-4 at limit 5 with demoted >= 1 and
 * sum <= 900k is the budget working, not a limit
 * regression (9.112 scan 3 already had full < limit
 * when the per-avatar leg slot-skipped). BUILD 9.114
 * INVERSION: Nessa ruled the trim must not happen
 * to near avatars (simplified = naked system body),
 * so bounded nearest-1 protection is superseded by
 * uncapped 20 m trim protection; the cases below
 * assert the 9.114 outcomes for the same crowds.
 * Far budget mechanics live in Build9112 cases 6-8
 * and Build9114 case 4. */
public class Build9113AvatarSeamsTest {
    private static final int FULL =
            AvatarDistancePolicy.TIER_FULL;
    private static final int SIMP =
            AvatarDistancePolicy.TIER_SIMPLIFIED;
    private static final int NAMES =
            AvatarDistancePolicy.TIER_NAMES_ONLY;
    private static final int IMP =
            AvatarDistancePolicy.TIER_IMPOSTOR;
    private static final long LIGHT = 10_000L;

    /* Candidate builder: index 0 is self at 0 m by
     * default, everyone else 30 m from self, light,
     * raw == score area descending by index, wasFull
     * false unless set. */
    private static final class B {
        final boolean[] self, picked, wasFull;
        final float[] dist;
        final double[] raw, score;
        final long[] cx;
        B(int n) {
            self = new boolean[n];
            picked = new boolean[n];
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
        B wasFull(int i) { wasFull[i] = true; return this; }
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
                    self, picked, wasFull, dist, raw,
                    score, cx, limit, simplified,
                    complexity, AvatarDistancePolicy
                            .AGGREGATE_COMPLEXITY_BUDGET);
            /* 9.122 intentional: impostor allocation;
             * protected = self/picked only, counts sum
             * incl. impostor, demoted always 0. */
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
            assertEquals(self.length, r.fullCount
                    + r.impostorCount + r.simplifiedCount
                    + r.namesOnlyCount);
            return r;
        }
    }

    /* Dense heavy near crowd shared by cases 1 and 8:
     * self + 8 others at 1.0-5.5 m, all 250k; the
     * rest far and light. Pre-budget full (limit 5)
     * is self + idx1-4 = 1.25M. */
    private static B denseHeavyNear(int n) {
        B b = new B(n).cx(0, 250_000L);
        float[] d = {1.0f, 1.5f, 2.0f, 2.5f, 3.0f,
                3.5f, 4.5f, 5.5f};
        for (int i = 1; i <= 8; i++) {
            b.dist(i, d[i - 1]).cx(i, 250_000L);
        }
        return b;
    }

    /* Case 1: scan replay, 9.114 inversion. Same
     * dense heavy near crowd at limit 5: self + 8
     * near all full (protected, uncapped), demoted
     * 0, far 9 simplified, protected floor 2.25M
     * over budget reported, never shed near. */
    @Test public void scanReplayDenseHeavyNear() {
        /* 9.122 intentional: cap 5 full, rest
         * clothed impostor (Moore shape). */
        Result r = denseHeavyNear(18).go(5);
        assertEquals(0, r.budgetDemotedCount);
        assertEquals(5, r.fullCount);
        assertEquals(13, r.impostorCount);
        assertEquals(0, r.simplifiedCount);
        assertEquals(0, r.namesOnlyCount);
        assertEquals(1_250_000L, r.fullComplexitySum);
        assertEquals(250_000L,
                r.protectedComplexitySum);
        for (int i = 0; i <= 4; i++) {
            assertEquals("near idx " + i, FULL, r.tiers[i]);
        }
        assertTrue(r.budgetProtected[0]);
        for (int i = 5; i < 18; i++) {
            assertEquals("idx " + i, IMP, r.tiers[i]);
            assertFalse(r.budgetProtected[i]);
        }
    }

    /* Case 2: Adaptive floor, 9.114 inversion.
     * Limit 3, self + 2 near at 350k each: all
     * full, demoted 0 -- the budget no longer arms
     * itself by stripping the 2nd-nearest avatar
     * beside her. */
    @Test public void adaptiveFloorCapOne() {
        B b = new B(3).allCx(350_000L)
                .dist(1, 2f).dist(2, 3f);
        Result r = b.go(3);
        assertEquals(0, r.budgetDemotedCount);
        assertEquals(3, r.fullCount);
        assertEquals(1_050_000L, r.fullComplexitySum);
        /* 9.122 intentional: protected = self only. */
        assertEquals(350_000L,
                r.protectedComplexitySum);
        for (int i = 0; i < 3; i++) {
            assertEquals(FULL, r.tiers[i]);
            assertEquals(i == 0, r.budgetProtected[i]);
            assertFalse(r.budgetDemoted[i]);
        }
    }

    /* Case 3: protected floor over budget, 9.114.
     * Self + picked + near at 500k each stay full
     * (floor 1.5M reported, never shed); the budget
     * demotes both far light avatars who filled the
     * slots left under limit 5, trying to fit. */
    @Test public void protectedFloorOverBudget() {
        B b = new B(8);
        b.cx(0, 500_000L).picked(1).cx(1, 500_000L)
                .dist(2, 3f).cx(2, 500_000L);
        /* 9.122 intentional: budget retired. */
        Result r = b.go(5);
        assertEquals(5, r.fullCount);
        assertEquals(0, r.budgetDemotedCount);
        assertEquals(1_000_000L,
                r.protectedComplexitySum);
        assertEquals(1_520_000L, r.fullComplexitySum);
        for (int i = 0; i < 5; i++) {
            assertEquals(FULL, r.tiers[i]);
        }
        assertTrue(r.budgetProtected[0]);
        assertTrue(r.budgetProtected[1]);
        assertFalse(r.budgetProtected[2]);
        for (int i = 5; i < 8; i++) {
            assertEquals(IMP, r.tiers[i]);
        }
    }

    /* Case 4: eligibility edges, 9.114 radius.
     * Beyond 20 m nobody is near-protected (heavy
     * far slot-skipped); inside 20 m EVERYONE is
     * protected (cap removed); picked far does not
     * consume anything. */
    @Test public void eligibilityEdges() {
        B far = new B(4).allCx(250_000L)
                .dist(1, 20.1f).dist(2, 25f).dist(3, 26f);
        Result fr = far.go(4);
        assertFalse(fr.budgetProtected[1]);
        assertEquals(250_000L,
                fr.protectedComplexitySum);
        assertEquals(0, fr.budgetDemotedCount);
        /* 9.122 intentional: no slot-skip. */
        assertEquals(4, fr.fullCount);
        assertEquals(0, fr.simplifiedCount);

        B near = new B(4).allCx(250_000L)
                .dist(1, 19.9f).dist(2, 20.0f).dist(3, 25f);
        Result nr = near.go(4);
        /* 9.122 intentional: protected = self/picked. */
        assertFalse(nr.budgetProtected[1]);
        assertFalse(nr.budgetProtected[2]);
        assertEquals(250_000L,
                nr.protectedComplexitySum);
        assertEquals(0, nr.budgetDemotedCount);
        assertEquals(4, nr.fullCount);
        assertEquals(FULL, nr.tiers[1]);
        assertEquals(FULL, nr.tiers[2]);
        assertEquals(FULL, nr.tiers[3]);

        B picked = new B(5).allCx(250_000L).picked(4)
                .dist(1, 3f).dist(2, 3.5f).dist(3, 4f);
        Result pr = picked.go(5);
        assertTrue(pr.budgetProtected[4]);
        assertFalse(pr.budgetProtected[1]);
        assertEquals(500_000L,
                pr.protectedComplexitySum);
        assertEquals(0, pr.budgetDemotedCount);
        assertEquals(5, pr.fullCount);
    }

    /* Case 5: leg split, 9.114. Per-avatar radius
     * is 20 m; heavy at 5 m and at 8 m both full
     * and budget-undemotable; heavy far (30 m)
     * slot-skipped to simplified as before. */
    @Test public void legSplit() {
        assertTrue(AvatarDistancePolicy
                .isPerAvatarProtected(false, false, 5f));
        assertTrue(AvatarDistancePolicy
                .isPerAvatarProtected(false, false, 20f));
        assertFalse(AvatarDistancePolicy
                .isPerAvatarProtected(false, false, 20.1f));
        assertEquals(FULL, new B(3).dist(1, 5f)
                .cx(1, 200_000L).go(2).tiers[1]);
        B b = new B(4).cx(0, 400_000L)
                .dist(1, 2f).cx(1, 400_000L)
                .dist(2, 5f).cx(2, 200_000L);
        Result r = b.go(3);
        assertFalse(r.budgetProtected[1]);
        assertFalse(r.budgetProtected[2]);
        assertFalse(r.budgetDemoted[2]);
        assertEquals(FULL, r.tiers[2]);
        assertEquals(3, r.fullCount);
        assertEquals(1_000_000L, r.fullComplexitySum);
        Result far = new B(3).dist(1, 30f)
                .cx(1, 200_000L).go(2);
        /* 9.122 intentional: no slot-skip. */
        assertEquals(FULL, far.tiers[1]);
        assertEquals(IMP, far.tiers[2]);
        assertFalse(far.budgetDemoted[1]);
        assertEquals(0, far.budgetDemotedCount);
    }

    /* Case 6: protection hysteresis, 9.114 radii.
     * Entry 20 m, incumbent exit 22 m, cap removed;
     * near challengers no longer steal protection
     * from each other -- both are protected. */
    @Test public void protectionHysteresis() {
        assertEquals(20.0f, AvatarDistancePolicy
                .BUDGET_PROTECT_M, 0.001f);
        assertEquals(22.0f, AvatarDistancePolicy
                .BUDGET_PROTECT_EXIT_M, 0.001f);
        assertEquals(-1, AvatarDistancePolicy
                .BUDGET_PROTECT_NEAR_MAX);
        assertEquals(0.85, AvatarDistancePolicy
                .NEAR_HYSTERESIS_FACTOR, 0.0001);
        Result both = new B(3).dist(1, 3.0f).wasFull(1)
                .dist(2, 2.7f).go(3);
        /* 9.122 intentional: protected = self/picked. */
        assertFalse(both.budgetProtected[1]);
        assertFalse(both.budgetProtected[2]);
        Result exit = new B(2).dist(1, 21f).wasFull(1)
                .go(2);
        assertFalse(exit.budgetProtected[1]);
        assertEquals(FULL, exit.tiers[1]);
        Result entry = new B(2).dist(1, 21f).go(2);
        assertFalse(entry.budgetProtected[1]);
    }

    /* Case 7: no flap, 9.114. The old sticky-victim
     * crowd is all near, hence all full at both
     * resorts, tiers identical, demoted 0. Far
     * sticky-victim mechanics unchanged (victim key
     * in policy; Build9112 case 8 tie-breaks). */
    @Test public void stickyVictimNoFlap() {
        Result first = stickyCrowd(100.0, 110.0,
                false, false).go(4);
        assertEquals(4, first.fullCount);
        assertEquals(0, first.budgetDemotedCount);
        B second = stickyCrowd(110.0, 100.0,
                false, true);
        second.wasFull(0).wasFull(1);
        Result r2 = second.go(4);
        assertArrayEquals(first.tiers, r2.tiers);
        assertEquals(0, r2.budgetDemotedCount);
        assertEquals(1_200_000L, r2.fullComplexitySum);
    }

    /* Self + nearest protected at 300k, A (idx2) and
     * B (idx3) demotable at 300k: sum 1.2M at limit
     * 4, exactly one demotion to reach 900k. */
    private static B stickyCrowd(double rawA, double rawB,
            boolean wasFullA, boolean wasFullB) {
        B b = new B(4).allCx(300_000L)
                .dist(1, 2f).dist(2, 3f).dist(3, 3.5f)
                .area(2, rawA, rawA).area(3, rawB, rawB);
        if (wasFullA) b.wasFull(2);
        if (wasFullB) b.wasFull(3);
        return b;
    }

    /* Case 8: simplified eviction, 9.114. Dense
     * near crowd all full; simplified claim is far
     * only, names tail only beyond the far cap. */
    @Test public void simplifiedEviction() {
        /* 9.122 intentional: impostor overflow. */
        Result r = denseHeavyNear(19).go(5);
        assertEquals(0, r.budgetDemotedCount);
        assertEquals(5, r.fullCount);
        assertEquals(14, r.impostorCount);
        assertEquals(0, r.simplifiedCount);
        assertEquals(0, r.namesOnlyCount);
        for (int i = 0; i <= 4; i++) {
            assertEquals(FULL, r.tiers[i]);
        }
        for (int i = 5; i < 19; i++) {
            assertEquals(IMP, r.tiers[i]);
        }
    }

    /* Case 9: unchanged legs. Simplified off:
     * demoted 0, near crowd still full (9.120),
     * far overflow names-only. Complexity-0 avatar
     * never victim. wasFull=null (and short) behaves
     * as all-false. Degenerate n=0 / limit<=0 as
     * 9.112. Wiring pins folded in. */
    @Test public void unchangedLegs() throws Exception {
        B dense = denseHeavyNear(10);
        Result simpOff = denseHeavyNear(10).go(5, false, true);
        /* 9.122 intentional: impostors off, 9 near
         * full over limit 5, 1 far simplified. */
        assertEquals(9, simpOff.fullCount);
        assertEquals(1, simpOff.simplifiedCount);
        assertEquals(0, simpOff.namesOnlyCount);
        assertEquals(0, simpOff.budgetDemotedCount);
        /* BUILD 9.114: complexity off, simplified
         * on -- near crowd still all full. */
        Result cxOff = dense.go(5, true, false);
        assertEquals(5, cxOff.fullCount);
        assertEquals(5, cxOff.impostorCount);
        assertEquals(0, cxOff.simplifiedCount);
        assertEquals(0, cxOff.budgetDemotedCount);
        assertEquals(1_250_000L, cxOff.fullComplexitySum);

        /* Complexity 0 (unbuilt) near: full, never
         * a victim; 9.114 the whole near crowd is
         * protected, so nobody demotes. Far zero-
         * complexity victim rule unchanged in code
         * (complexityAt <= 0 skip in budget pass). */
        B z = new B(5).cx(0, 0L)
                .dist(1, 2f).cx(1, 0L).area(1, 1.0, 5000.0)
                .dist(2, 3f).cx(2, 400_000L)
                .dist(3, 3.5f).cx(3, 400_000L)
                .dist(4, 4f).cx(4, 400_000L);
        Result zr = z.go(5);
        assertEquals(0, zr.budgetDemotedCount);
        assertEquals(5, zr.fullCount);
        assertEquals(FULL, zr.tiers[1]);
        assertFalse(zr.budgetDemoted[1]);
        assertFalse(zr.budgetDemoted[4]);

        /* wasFull null / short reads all-false. */
        B ref = denseHeavyNear(18);
        Result expected = ref.go(5);
        Result nul = AvatarDistancePolicy.assignTiers(
                ref.self, ref.picked, null, ref.dist,
                ref.raw, ref.score, ref.cx, 5, true,
                true, AvatarDistancePolicy
                        .AGGREGATE_COMPLEXITY_BUDGET);
        assertArrayEquals(expected.tiers, nul.tiers);
        Result shortArr = AvatarDistancePolicy.assignTiers(
                ref.self, ref.picked, new boolean[1],
                ref.dist, ref.raw, ref.score, ref.cx,
                5, true, true, AvatarDistancePolicy
                        .AGGREGATE_COMPLEXITY_BUDGET);
        assertArrayEquals(expected.tiers, shortArr.tiers);

        Result empty = new B(0).go(5);
        assertEquals(0, empty.fullCount);
        assertEquals(0, empty.tiers.length);
        assertEquals(0, empty.budgetProtected.length);
        Result nulAll = AvatarDistancePolicy.assignTiers(
                null, null, null, null, null, null, null,
                5, true, true, 900_000L);
        assertEquals(0, nulAll.fullCount);
        for (int limit : new int[]{0, -3}) {
            Result lr = new B(5).go(limit);
            assertEquals(1, lr.fullCount);
            assertEquals(FULL, lr.tiers[0]);
        }

        /* Wiring pins: bounded set computed in the
         * policy, stored on the entry by DrawList,
         * non-resort path reads the stored flag, old
         * predicate gone. */
        String policy = src(
                "render/avatar/AvatarDistancePolicy.java");
        assertTrue(policy.contains("budgetProtected"));
        assertTrue(policy.contains("budgetDemoted"));
        assertTrue(policy.contains("isPerAvatarProtected"));
        assertFalse(policy.contains(
                "boolean isDemotionProtected"));
        String drawList = src("render/spatial/DrawList.java");
        assertTrue(drawList.contains("wasFull"));
        assertTrue(drawList.contains("lastBudgetProtected"));
        assertTrue(drawList.contains("lastBudgetDemoted"));
        assertTrue(drawList.contains("lastDistSelfM"));
        assertTrue(drawList.contains("lastComplexity"));
        assertFalse(drawList.contains("isDemotionProtected"));
        String entry = src(
                "render/spatial/DrawListAvatarEntry.java");
        assertTrue(entry.contains("lastBudgetProtected"));
        assertTrue(entry.contains("lastDistSelfM"));
    }

    private static String src(String p) throws Exception {
        return new String(Files.readAllBytes(Paths.get(
            "../app/src/main/java/com/lumiyaviewer/lumiya/"
            + p)), "UTF-8");
    }
}
