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
 * when the per-avatar leg slot-skipped). */
public class Build9113AvatarSeamsTest {
    private static final int FULL =
            AvatarDistancePolicy.TIER_FULL;
    private static final int SIMP =
            AvatarDistancePolicy.TIER_SIMPLIFIED;
    private static final int NAMES =
            AvatarDistancePolicy.TIER_NAMES_ONLY;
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
            assertTrue("hard limit: full " + r.fullCount
                    + " > limit " + limit,
                    r.fullCount <= Math.max(1, limit));
            assertTrue(r.simplifiedCount
                    <= AvatarDistancePolicy
                            .SIMPLIFIED_EXTRA_CAP);
            assertEquals(self.length, r.fullCount
                    + r.simplifiedCount + r.namesOnlyCount);
            int demoted = 0;
            for (boolean d : r.budgetDemoted) {
                if (d) demoted++;
            }
            assertEquals(r.budgetDemotedCount, demoted);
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

    /* Case 1: scan replay (the missing 9.112 case).
     * Limit 5, 18 candidates, dense heavy near:
     * demote 2, full 3, simplified 12, names 3,
     * protected 500k (self + nearest). Demoted are
     * the two lowest victim keys among the demotable
     * near set (raw area descending by index, so
     * idx4 then idx3) and land simplified. */
    @Test public void scanReplayDenseHeavyNear() {
        Result r = denseHeavyNear(18).go(5);
        assertEquals(2, r.budgetDemotedCount);
        assertEquals(3, r.fullCount);
        assertEquals(12, r.simplifiedCount);
        assertEquals(3, r.namesOnlyCount);
        assertEquals(750_000L, r.fullComplexitySum);
        assertEquals(500_000L, r.protectedComplexitySum);
        assertEquals(FULL, r.tiers[0]);
        assertEquals(FULL, r.tiers[1]);
        assertEquals(FULL, r.tiers[2]);
        assertTrue(r.budgetProtected[0]);
        assertTrue(r.budgetProtected[1]);
        for (int i = 2; i < 18; i++) {
            assertFalse("protected idx " + i,
                    r.budgetProtected[i]);
        }
        for (int i : new int[]{3, 4}) {
            assertTrue("demoted idx " + i,
                    r.budgetDemoted[i]);
            assertEquals("demoted tier idx " + i,
                    SIMP, r.tiers[i]);
        }
        assertFalse(r.budgetDemoted[1]);
        assertFalse(r.budgetDemoted[2]);
        for (int i = 15; i < 18; i++) {
            assertEquals(NAMES, r.tiers[i]);
        }
    }

    /* Case 2: Adaptive floor. Limit 3, self + 2 near
     * (2 m, 3 m) at 350k each: sum 1.05M, demote the
     * 3 m avatar only, full 2, protected 700k. The
     * budget stays armed at the minimum Adaptive
     * grade; nearest-2 protection would fail this. */
    @Test public void adaptiveFloorCapOne() {
        B b = new B(3).allCx(350_000L)
                .dist(1, 2f).dist(2, 3f);
        Result r = b.go(3);
        assertEquals(1, r.budgetDemotedCount);
        assertEquals(2, r.fullCount);
        assertEquals(700_000L, r.fullComplexitySum);
        assertEquals(700_000L, r.protectedComplexitySum);
        assertEquals(FULL, r.tiers[0]);
        assertEquals(FULL, r.tiers[1]);
        assertEquals(SIMP, r.tiers[2]);
        assertTrue(r.budgetProtected[1]);
        assertFalse(r.budgetProtected[2]);
        assertTrue(r.budgetDemoted[2]);
    }

    /* Case 3: protected floor over budget. Self +
     * picked + nearest at 500k each, limit 5, plus
     * demotable full avatars: floor stays full, all
     * demotable demoted, protected = total = 1.5M.
     * The honest bound, asserted not hidden. */
    @Test public void protectedFloorOverBudget() {
        B b = new B(8);
        b.cx(0, 500_000L).picked(1).cx(1, 500_000L)
                .dist(2, 3f).cx(2, 500_000L);
        Result r = b.go(5);
        assertEquals(3, r.fullCount);
        assertEquals(2, r.budgetDemotedCount);
        assertEquals(1_500_000L, r.protectedComplexitySum);
        assertEquals(1_500_000L, r.fullComplexitySum);
        for (int i = 0; i < 3; i++) {
            assertEquals(FULL, r.tiers[i]);
            assertTrue(r.budgetProtected[i]);
            assertFalse(r.budgetDemoted[i]);
        }
        for (int i = 3; i < 8; i++) {
            assertEquals(SIMP, r.tiers[i]);
        }
        assertTrue(r.budgetDemoted[3]);
        assertTrue(r.budgetDemoted[4]);
    }

    /* Case 4: eligibility edges. Nearest at 4.1 m:
     * no near protection, all non-self demotable.
     * Nearest 3.9 m protected, second 4.0 m
     * demotable (cap binds inside the radius).
     * Picked present does not consume the near slot. */
    @Test public void eligibilityEdges() {
        B far = new B(4).allCx(250_000L)
                .dist(1, 4.1f).dist(2, 5f).dist(3, 5.5f);
        Result fr = far.go(4);
        assertFalse(fr.budgetProtected[1]);
        assertEquals(250_000L, fr.protectedComplexitySum);
        assertEquals(1, fr.budgetDemotedCount);
        assertEquals(3, fr.fullCount);

        B near = new B(4).allCx(250_000L)
                .dist(1, 3.9f).dist(2, 4.0f).dist(3, 5f);
        Result nr = near.go(4);
        assertTrue(nr.budgetProtected[1]);
        assertFalse(nr.budgetProtected[2]);
        assertEquals(500_000L, nr.protectedComplexitySum);
        assertEquals(1, nr.budgetDemotedCount);
        assertEquals(FULL, nr.tiers[1]);
        assertEquals(FULL, nr.tiers[2]);

        B picked = new B(5).allCx(250_000L).picked(4)
                .dist(1, 3f).dist(2, 3.5f).dist(3, 4f);
        Result pr = picked.go(5);
        assertTrue(pr.budgetProtected[4]);
        assertTrue("picked must not consume near slot",
                pr.budgetProtected[1]);
        assertEquals(750_000L, pr.protectedComplexitySum);
        assertEquals(2, pr.budgetDemotedCount);
        assertEquals(3, pr.fullCount);
        assertEquals(FULL, pr.tiers[4]);
        assertEquals(FULL, pr.tiers[1]);
    }

    /* Case 5: leg split. Heavy (200k) at 5 m, not
     * nearest: per-avatar protected, so it gets a
     * full slot (not slot-skipped) but is
     * budget-demotable. Same heavy at 8 m:
     * slot-skipped to simplified exactly as 9.112. */
    @Test public void legSplit() {
        assertTrue(AvatarDistancePolicy
                .isPerAvatarProtected(false, false, 5f));
        assertFalse(AvatarDistancePolicy
                .isPerAvatarProtected(false, false, 6.1f));
        // No budget pressure: heavy at 5 m stays full.
        assertEquals(FULL, new B(3).dist(1, 5f)
                .cx(1, 200_000L).go(2).tiers[1]);
        // Budget pressure: it held a full slot
        // (budgetDemoted proves it) and demotes.
        B b = new B(4).cx(0, 400_000L)
                .dist(1, 2f).cx(1, 400_000L)
                .dist(2, 5f).cx(2, 200_000L);
        Result r = b.go(3);
        assertTrue(r.budgetProtected[1]);
        assertFalse(r.budgetProtected[2]);
        assertTrue(r.budgetDemoted[2]);
        assertEquals(SIMP, r.tiers[2]);
        assertEquals(2, r.fullCount);
        assertEquals(800_000L, r.fullComplexitySum);
        // Heavy at 8 m: slot passes on, never full.
        Result far = new B(3).dist(1, 8f)
                .cx(1, 200_000L).go(2);
        assertEquals(SIMP, far.tiers[1]);
        assertEquals(FULL, far.tiers[2]);
        assertFalse(far.budgetDemoted[1]);
        assertEquals(0, far.budgetDemotedCount);
    }

    /* Case 6: protection hysteresis. Incumbent
     * wasFull at 3.0 m vs challenger 2.7 m keeps
     * protection (effective 2.55 < 2.7); challenger
     * 2.4 m steals it. Incumbent at 4.4 m eligible
     * (exit radius), non-incumbent at 4.4 m not. */
    @Test public void protectionHysteresis() {
        assertEquals(4.0f, AvatarDistancePolicy
                .BUDGET_PROTECT_M, 0.001f);
        assertEquals(4.5f, AvatarDistancePolicy
                .BUDGET_PROTECT_EXIT_M, 0.001f);
        assertEquals(1, AvatarDistancePolicy
                .BUDGET_PROTECT_NEAR_MAX);
        assertEquals(0.85, AvatarDistancePolicy
                .NEAR_HYSTERESIS_FACTOR, 0.0001);
        Result keep = new B(3).dist(1, 3.0f).wasFull(1)
                .dist(2, 2.7f).go(3);
        assertTrue(keep.budgetProtected[1]);
        assertFalse(keep.budgetProtected[2]);
        Result steal = new B(3).dist(1, 3.0f).wasFull(1)
                .dist(2, 2.4f).go(3);
        assertFalse(steal.budgetProtected[1]);
        assertTrue(steal.budgetProtected[2]);
        Result exit = new B(2).dist(1, 4.4f).wasFull(1)
                .go(2);
        assertTrue(exit.budgetProtected[1]);
        Result entry = new B(2).dist(1, 4.4f).go(2);
        assertFalse(entry.budgetProtected[1]);
    }

    /* Case 7: sticky victim / no flap. Two simulated
     * resorts, same crowd: resort 1 demotes A;
     * resort 2 with A wasFull=false, B wasFull=true
     * and raw areas swapped by 10% re-demotes A
     * (victim keys 110 vs 100 x 1.25 = 125), tier
     * arrays identical across resorts. */
    @Test public void stickyVictimNoFlap() {
        Result first = stickyCrowd(100.0, 110.0,
                false, false).go(4);
        assertTrue(first.budgetDemoted[2]);
        assertEquals(FULL, first.tiers[3]);
        B second = stickyCrowd(110.0, 100.0,
                false, true);
        second.wasFull(0).wasFull(1);
        Result r2 = second.go(4);
        assertTrue("sticky victim A re-demoted",
                r2.budgetDemoted[2]);
        assertFalse(r2.budgetDemoted[3]);
        assertArrayEquals(first.tiers, r2.tiers);
        assertEquals(1, r2.budgetDemotedCount);
        assertEquals(900_000L, r2.fullComplexitySum);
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

    /* Case 8: simplified eviction. Limit 5, 19
     * candidates, budget demotes 2: full 3,
     * simplified 12, names 4. Demoted near avatars
     * are simplified (band 2 holds first simplified
     * claim); names are the lowest-priority tail. */
    @Test public void simplifiedEviction() {
        Result r = denseHeavyNear(19).go(5);
        assertEquals(2, r.budgetDemotedCount);
        assertEquals(3, r.fullCount);
        assertEquals(12, r.simplifiedCount);
        assertEquals(4, r.namesOnlyCount);
        for (int i : new int[]{3, 4}) {
            assertTrue(r.budgetDemoted[i]);
            assertEquals(SIMP, r.tiers[i]);
        }
        for (int i = 15; i < 19; i++) {
            assertEquals("names idx " + i,
                    NAMES, r.tiers[i]);
            assertTrue(r.ranks[i] >= 16);
        }
        assertEquals(SIMP, r.tiers[14]);
    }

    /* Case 9: unchanged legs. Toggles off: demoted
     * 0, hard limit stands. Complexity-0 full avatar
     * never victim. wasFull=null (and short) behaves
     * as all-false. Degenerate n=0 / limit<=0 as
     * 9.112. Wiring pins folded in. */
    @Test public void unchangedLegs() throws Exception {
        B dense = denseHeavyNear(10);
        Result simpOff = denseHeavyNear(10).go(5, false, true);
        assertEquals(5, simpOff.fullCount);
        assertEquals(0, simpOff.simplifiedCount);
        assertEquals(5, simpOff.namesOnlyCount);
        assertEquals(0, simpOff.budgetDemotedCount);
        Result cxOff = dense.go(5, true, false);
        assertEquals(5, cxOff.fullCount);
        assertEquals(0, cxOff.budgetDemotedCount);
        assertEquals(1_250_000L, cxOff.fullComplexitySum);

        /* Complexity 0 (unbuilt) full, lowest raw
         * area: never the victim; a positive-
         * complexity demotable avatar demotes. */
        B z = new B(5).cx(0, 0L)
                .dist(1, 2f).cx(1, 0L).area(1, 1.0, 5000.0)
                .dist(2, 3f).cx(2, 400_000L)
                .dist(3, 3.5f).cx(3, 400_000L)
                .dist(4, 4f).cx(4, 400_000L);
        Result zr = z.go(5);
        assertEquals(1, zr.budgetDemotedCount);
        assertEquals(FULL, zr.tiers[1]);
        assertFalse(zr.budgetDemoted[1]);
        assertTrue(zr.budgetDemoted[4]);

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
