package com.lumiyaviewer.lumiya.render;

import com.lumiyaviewer.lumiya.render.avatar
        .AvatarDistancePolicy;

/* BUILD 9.198: near-impostor promotion (scan 67,
 * 9.197-dev vc469). Cap 3: self full rank 1, full
 * rank 2 at 4.102 m from self (pixelArea 3.151),
 * full rank 3 at 4.488 m (2.217); impostor rank 4
 * at 1.579 m (2.677), impostor rank 5 at 2.563 m
 * (2.221). Moving towards the rank-4 avatar never
 * rezzed them: the incumbent hysteresis boost
 * (wasFull x1.25 in DrawList.finalizeAvatars)
 * lifts rank 3's score to ~2.77, above rank 4's
 * 2.677, so the nearer avatar kept losing the
 * last full slot to a farther incumbent.
 *
 * ONE bounded change, in AvatarDistancePolicy
 * .assignTiers only: after the initial full
 * selection, if impostors are enabled, the
 * nearest non-full avatar within 4.0 m of self
 * swaps with the lowest-ranked full avatar at
 * least 1.5 m farther from self (self/picked
 * never challenger or victim; no swap at cap 1).
 * A swap only -- cap and fullCount unchanged, no
 * extra full avatar, no new toggle, hysteresis
 * and pure 9.144 impostor rendering untouched.
 * The demoted avatar becomes a clothed impostor,
 * never simplified/naked.
 *
 * Counters are plain longs, noted once per avatar
 * resort from DrawList; the summary is read only
 * by the dev tool. */
public final class Perf9198 {
    private Perf9198() {
    }

    public static volatile boolean dumpEnabled9198;

    public static volatile long resortsChecked9198;
    public static volatile long nearChallengers9198;
    public static volatile long nearPromotions9198;
    public static volatile int lastCap9198 = -1;
    public static volatile int lastPromotedDistMilli9198
            = -1;
    public static volatile int lastDemotedDistMilli9198
            = -1;

    /* One note per assignTiers resort (DrawList). */
    public static void note9198(
            AvatarDistancePolicy.Result result, int cap) {
        if (result == null) return;
        resortsChecked9198++;
        lastCap9198 = cap;
        if (result.nearChallengerIndex >= 0) {
            nearChallengers9198++;
        }
        if (result.nearPromotedCount > 0) {
            nearPromotions9198 += result.nearPromotedCount;
            lastPromotedDistMilli9198 = Math.round(
                    result.nearPromotedDistM * 1000.0f);
            lastDemotedDistMilli9198 = Math.round(
                    result.nearDemotedDistM * 1000.0f);
        }
    }

    public static String summary9198() {
        return "nearPromotions=" + nearPromotions9198
                + " nearChallengers=" + nearChallengers9198
                + " resortsChecked=" + resortsChecked9198
                + " lastCap=" + lastCap9198
                + " lastPromotedDistMilli="
                + lastPromotedDistMilli9198
                + " lastDemotedDistMilli="
                + lastDemotedDistMilli9198;
    }
}
