import static org.junit.Assert.*;
import org.junit.Test;
import java.nio.file.*;
import com.lumiyaviewer.lumiya.render.avatar.AvatarDistancePolicy;
import com.lumiyaviewer.lumiya.render.avatar.AvatarDistancePolicy.Result;

/* BUILD 9.114 avatar seams: no complexity trim near.
 * Nessa: "The complexity trim is floored, it happens
 * to near avatars rendering them naked which i dont
 * want, distance needs increasing." Simplified draws
 * the system body only (every worn linkset skipped,
 * mesh body and clothes included), so simplified
 * near = naked. 9.114: trim protection uncapped
 * within 20 m of self (22 m incumbent exit), near
 * always full; per-avatar slot-skip, aggregate
 * budget, count limit and simplified assignment
 * apply to far avatars only, hard limit intact
 * there. Supersedes the 9.113 bounded-protection
 * pins (self + picked + nearest-1 within 4 m). */
public class Build9114AvatarSeamsTest {
    private static final int FULL =
            AvatarDistancePolicy.TIER_FULL;
    private static final int SIMP =
            AvatarDistancePolicy.TIER_SIMPLIFIED;
    private static final int NAMES =
            AvatarDistancePolicy.TIER_NAMES_ONLY;
    private static final int IMP =
            AvatarDistancePolicy.TIER_IMPOSTOR;
    private static final long LIGHT = 10_000L;

    /* Candidate builder: index 0 self at 0 m, everyone
     * else 30 m from self, light, raw == score area
     * descending by index, wasFull false unless set. */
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
        B picked(int i) { picked[i] = true; return this; }
        B wasFull(int i) { wasFull[i] = true; return this; }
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
             * incl. impostor, demoted always 0,
             * simplified far-only with impostors off. */
            assertEquals(self.length, r.fullCount
                    + r.impostorCount + r.simplifiedCount
                    + r.namesOnlyCount);
            assertTrue(r.simplifiedCount
                    <= AvatarDistancePolicy
                            .SIMPLIFIED_EXTRA_CAP);
            assertEquals(0, r.budgetDemotedCount);
            int protectedCount = 0;
            for (int i = 0; i < self.length; i++) {
                boolean prot = self[i] || picked[i];
                assertEquals("protected flag idx " + i,
                        prot, r.budgetProtected[i]);
                if (prot) protectedCount++;
                assertFalse(r.budgetDemoted[i]);
                if (prot) {
                    assertEquals("protected not full"
                            + " idx " + i,
                            FULL, r.tiers[i]);
                }
                if (r.tiers[i] == SIMP) {
                    assertFalse(simplified);
                    assertTrue("simplified near idx "
                            + i, dist[i] > 20f);
                }
            }
            if (simplified) {
                assertTrue(r.fullCount <= Math.max(
                        Math.max(1, limit),
                        protectedCount));
            }
            return r;
        }
    }

    /* Case 1: thresholds and predicate edges. */
    @Test public void thresholdsAndPredicate() {
        assertEquals(20.0f, AvatarDistancePolicy
                .COMPLEXITY_DEMOTE_MIN_DIST_M, 0.001f);
        assertEquals(22.0f, AvatarDistancePolicy
                .COMPLEXITY_DEMOTE_EXIT_DIST_M, 0.001f);
        assertEquals(20.0f, AvatarDistancePolicy
                .PER_AVATAR_PROTECT_M, 0.001f);
        assertEquals(20.0f, AvatarDistancePolicy
                .BUDGET_PROTECT_M, 0.001f);
        assertEquals(22.0f, AvatarDistancePolicy
                .BUDGET_PROTECT_EXIT_M, 0.001f);
        assertEquals(-1, AvatarDistancePolicy
                .BUDGET_PROTECT_NEAR_MAX);
        assertTrue(AvatarDistancePolicy.isTrimProtected(
                false, false, false, 20.0f));
        assertFalse(AvatarDistancePolicy.isTrimProtected(
                false, false, false, 20.1f));
        assertTrue(AvatarDistancePolicy.isTrimProtected(
                false, false, true, 22.0f));
        assertFalse(AvatarDistancePolicy.isTrimProtected(
                false, false, true, 22.1f));
        assertTrue(AvatarDistancePolicy.isTrimProtected(
                true, false, false, 500f));
        assertTrue(AvatarDistancePolicy.isTrimProtected(
                false, true, false, 500f));
        assertFalse(AvatarDistancePolicy.isTrimProtected(
                false, false, false, Float.MAX_VALUE));
        assertTrue(AvatarDistancePolicy
                .isPerAvatarProtected(false, false, 20f));
        assertFalse(AvatarDistancePolicy
                .isPerAvatarProtected(false, false, 20.1f));
    }

    /* Case 2: the reported crowd. Adaptive floored
     * (limit 3), close heavies 0.4 m / 328k and
     * 1.8 m / 186k plus two more near heavies, far
     * crowd behind. 9.113 budget-demoted / count-
     * overflowed near avatars into simplified-naked;
     * 9.114 every near avatar is full, demoted 0,
     * simplified far only, protected floor over the
     * 900k budget reported not shed. */
    @Test public void flooredAdaptiveNearCrowd() {
        B b = new B(10).cx(0, 200_000L)
                .dist(1, 0.4f).cx(1, 328_000L)
                .dist(2, 1.8f).cx(2, 186_000L)
                .dist(3, 3.0f).cx(3, 300_000L)
                .dist(4, 8.0f).cx(4, 250_000L);
        /* 9.122 intentional: floored cap 3 full,
         * rest clothed impostor. */
        Result r = b.go(3);
        assertEquals(3, r.fullCount);
        assertEquals(7, r.impostorCount);
        assertEquals(0, r.simplifiedCount);
        assertEquals(0, r.namesOnlyCount);
        assertEquals(0, r.budgetDemotedCount);
        assertEquals(714_000L, r.fullComplexitySum);
        assertEquals(200_000L,
                r.protectedComplexitySum);
        for (int i = 0; i <= 2; i++) {
            assertEquals("near idx " + i, FULL, r.tiers[i]);
        }
        assertTrue(r.budgetProtected[0]);
        for (int i = 3; i < 10; i++) {
            assertEquals("idx " + i, IMP, r.tiers[i]);
        }
    }

    /* Case 3: far hard limit unchanged. Self + one
     * near, ten far light, limit 5: far fill exactly
     * the 3 slots left, rest simplified. */
    @Test public void farHardLimitPreserved() {
        B b = new B(12).dist(1, 5f);
        Result r = b.go(5);
        assertEquals(5, r.fullCount);
        assertEquals(7, r.impostorCount);
        assertEquals(0, r.simplifiedCount);
        assertEquals(0, r.namesOnlyCount);
        assertEquals(0, r.budgetDemotedCount);
    }

    /* Case 4: far complexity legs still work.
     * Heavy far slot-skipped; budget demotes far
     * victims only while the near floor (800k of the
     * 900k budget) stays full. */
    @Test public void farComplexityLegs() {
        /* 9.122 intentional: no slot-skip/budget. */
        Result skip = new B(3).cx(1, 200_000L).go(2);
        assertEquals(FULL, skip.tiers[1]);
        assertEquals(IMP, skip.tiers[2]);
        assertEquals(0, skip.budgetDemotedCount);

        B b = new B(5).cx(0, 400_000L)
                .dist(1, 5f).cx(1, 400_000L)
                .cx(2, 100_000L).cx(3, 100_000L)
                .cx(4, 100_000L);
        Result r = b.go(5);
        assertEquals(0, r.budgetDemotedCount);
        assertEquals(5, r.fullCount);
        assertEquals(1_100_000L, r.fullComplexitySum);
        assertEquals(400_000L, r.protectedComplexitySum);
        assertEquals(FULL, r.tiers[1]);
        assertFalse(r.budgetDemoted[1]);
        assertFalse(r.budgetDemoted[3]);
        assertFalse(r.budgetDemoted[4]);
        assertEquals(FULL, r.tiers[2]);
    }

    /* Case 5: 20/22 m Schmitt trigger at limit 1
     * (self takes the only slot; protected overflow
     * is the only way in). Incumbent at 21 m stays
     * full, non-incumbent at 21 m simplified,
     * incumbent at 22.1 m demotable, entry at
     * exactly 20 m full, 20.1 m simplified. */
    @Test public void boundaryHysteresis() {
        B b = new B(6)
                .dist(1, 21f).wasFull(1)
                .dist(2, 21f)
                .dist(3, 22.1f).wasFull(3)
                .dist(4, 20.0f)
                .dist(5, 20.1f);
        /* 9.122 intentional: cap 1, impostor rest. */
        Result r = b.go(1);
        assertEquals(1, r.fullCount);
        assertEquals(5, r.impostorCount);
        assertEquals(0, r.simplifiedCount);
        assertEquals(IMP, r.tiers[1]);
        assertEquals(IMP, r.tiers[2]);
        assertEquals(IMP, r.tiers[3]);
        assertEquals(IMP, r.tiers[4]);
        assertEquals(IMP, r.tiers[5]);
    }

    /* Case 6 (9.120 intentional, supersedes the
     * 9.114 simplified-off legacy pin): simplified
     * off must not names-only a near crowd. Self +
     * 7 heavy avatars within 20 m at limit 3 all
     * draw full; the toggle only decides far
     * overflow presentation. */
    @Test public void simplifiedOffNearProtected() {
        B b = new B(8);
        for (int i = 1; i < 8; i++) {
            b.dist(i, 1f + i).cx(i, 300_000L);
        }
        Result r = b.go(3, false, true);
        assertEquals(8, r.fullCount);
        assertEquals(0, r.simplifiedCount);
        assertEquals(0, r.namesOnlyCount);
        assertEquals(0, r.budgetDemotedCount);
        for (int i = 0; i < 8; i++) {
            assertEquals(FULL, r.tiers[i]);
        }
    }

    /* Case 7: complexity off, simplified on: near
     * overflow still full (naked prevention is not
     * only the complexity leg -- count overflow
     * stripped near avatars too), far heavy not
     * slot-skipped when a slot remains. */
    @Test public void complexityOffNearStillFull() {
        B b = new B(6).cx(0, 300_000L)
                .dist(1, 2f).cx(1, 300_000L)
                .dist(2, 4f).cx(2, 300_000L)
                .dist(3, 6f).cx(3, 300_000L)
                .cx(4, 300_000L);
        Result r = b.go(3, true, false);
        assertEquals(3, r.fullCount);
        assertEquals(0, r.budgetDemotedCount);
        for (int i = 0; i <= 2; i++) {
            assertEquals(FULL, r.tiers[i]);
        }
        assertEquals(IMP, r.tiers[3]);
        assertEquals(IMP, r.tiers[4]);
        Result far = new B(3).cx(1, 300_000L)
                .go(3, true, false);
        assertEquals(FULL, far.tiers[1]);
    }

    /* Case 8: picked far heavy always full, even at
     * limit 1; unpicked far simplified. */
    @Test public void pickedFarProtected() {
        B b = new B(4).picked(1).dist(1, 60f)
                .cx(1, 500_000L);
        Result r = b.go(1);
        assertEquals(2, r.fullCount);
        assertEquals(FULL, r.tiers[1]);
        assertEquals(IMP, r.tiers[2]);
        assertEquals(IMP, r.tiers[3]);
        assertEquals(0, r.budgetDemotedCount);
    }

    /* Case 9: simplified cap binds on far only;
     * names-only is the far tail, never near. */
    @Test public void simplifiedCapFarTail() {
        B b = new B(22).dist(1, 5f);
        Result r = b.go(3);
        assertEquals(3, r.fullCount);
        assertEquals(19, r.impostorCount);
        assertEquals(0, r.simplifiedCount);
        assertEquals(0, r.namesOnlyCount);
        assertEquals(FULL, r.tiers[1]);
    }

    /* Case 10: wiring pins -- policy predicate and
     * radius, DrawList / DrawableAvatar comments
     * naming the far-only simplified tier, settings
     * summary telling the user the 20 m rule. */
    @Test public void wiringPins() throws Exception {
        String policy = src(
                "render/avatar/AvatarDistancePolicy.java");
        assertTrue(policy.contains("isTrimProtected"));
        assertTrue(policy.contains(
                "COMPLEXITY_DEMOTE_MIN_DIST_M"));
        /* 9.122 intentional: impostor wiring pins. */
        assertTrue(policy.contains("TIER_IMPOSTOR"));
        String drawList = src("render/spatial/DrawList.java");
        assertTrue(drawList.contains("impostor"));
        String drawable = src(
                "render/avatar/DrawableAvatar.java");
        assertTrue(drawable.contains("captureImpostor"));
        String prefs = new String(Files.readAllBytes(
            Paths.get("../app/src/main/res/xml/"
                    + "preferences_3d_perf.xml")), "UTF-8");
        assertTrue(prefs.contains("Avatar impostors"));
    }

    private static String src(String p) throws Exception {
        return new String(Files.readAllBytes(Paths.get(
            "../app/src/main/java/com/lumiyaviewer/lumiya/"
            + p)), "UTF-8");
    }
}
