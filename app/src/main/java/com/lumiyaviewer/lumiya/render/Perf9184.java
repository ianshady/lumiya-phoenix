package com.lumiyaviewer.lumiya.render;

/* BUILD 9.184: Create rez, colour persistence,
 * Create-button alignment -- after Nessa's
 * 9.183-dev verdict (still unable to rez,
 * colour changed then reverted once finished,
 * Create button not aligned with the other
 * left buttons).
 *
 * Scan evidence (lumiya-dev-scans_45):
 * create=4 refused=4 with alertDeduped=0 and
 * lastAlertText=null -- no sim alert at all in
 * that session, unlike 9.182's repeated
 * FailedToPlaceObject. "refused" there is the
 * watcher timeout, not proof of sim refusal.
 * The selected box was a default 0.5 m prim
 * owned/created by Nessa, ~2.9 m in front of
 * the avatar along camera forward, storedRgba
 * white -- consistent with a prim that did
 * rez (or pre-existed) and a colour the sim
 * never kept.
 *
 * Diagnosis / fixes:
 * - Rez wire shape: 9.183 copied
 *   RayEndIsIntersection=true from the
 *   inventory RezObject message. Firestorm's
 *   ObjectAdd senders (lltoolplacer addObject,
 *   chatbar rezplat) both send
 *   RayEndIsIntersection=false even with
 *   BypassRaycast=1 and RayEnd as the
 *   placement point. 9.184 matches the
 *   Firestorm ObjectAdd shape exactly.
 * - Watcher: required owner==agent and within
 *   3 m. A new prim's owner can still be
 *   unknown/zero when first seen, and the sim
 *   can snap/push placement (surface drop)
 *   beyond 3 m. 9.184 accepts owner me-or-
 *   unknown within 5 m and counts every
 *   rejection reason, plus records the rez
 *   group decision, so the next scan separates
 *   sim refusal, watcher miss and group land.
 * - Colour/texture Apply: live preview and
 *   Apply each re-selected then immediately
 *   sent ObjectImage; a selection still in
 *   flight (or dropped by a pick change) makes
 *   the sim silently drop the TE, and the
 *   local prediction then reverts on the next
 *   sim echo -- exactly "changed, reverted
 *   once finished". Apply now re-sends the
 *   same final TE once, 1.5 s later, with a
 *   fresh selection (idempotent), so the final
 *   value lands on a settled selection.
 *   Cancel restore is unchanged.
 * - Create button: left column buttons
 *   (anim-sync stack, gestures/volume/chat)
 *   sit flush at 0 dp left margin; Create (and
 *   photo) used 8 dp. Create now uses 0 dp,
 *   same 56 dp fab diameter, same column.
 *
 * Pure rules + counters; wiring lives in
 * WorldViewActivity and SLAgentCircuit. */
public final class Perf9184 {
    /* Firestorm ObjectAdd parity. */
    public static final int
            RAY_END_IS_INTERSECTION_9184 = 0;
    public static final int
            CREATE_LEFT_MARGIN_DP_9184 = 0;
    public static final float
            WATCHER_RADIUS_SQ_9184 = 25f;
    public static final long
            APPLY_RESEND_DELAY_MS_9184 = 1500L;

    public static volatile long
            watcherSeenNew9184;
    public static volatile long
            watcherRejectedOwner9184;
    public static volatile long
            watcherRejectedFar9184;
    public static volatile long
            watcherAcceptedUnknownOwner9184;
    public static volatile long
            watcherAccepted9184;
    public static volatile long
            colourResend9184;
    public static volatile long
            textureResend9184;
    /* Last rez group decision: choice per
     * Perf9183.rezGroupChoice9183 (0 none,
     * 1 parcel, 2 active), -1 = no attempt. */
    public static volatile int
            lastGroupChoice9184 = -1;
    public static volatile int
            lastParcelGroupOwned9184 = -1;
    public static volatile int
            lastParcelMember9184 = -1;
    public static volatile int
            lastActiveGroup9184 = -1;

    /* Watcher polls every 500 ms; count each
     * candidate local ID once per session. */
    private static final java.util.Set<Integer>
            counted9184 = java.util.Collections
                    .synchronizedSet(
                            new java.util.HashSet<>());

    public static boolean firstSeen9184(
            int localID) {
        return counted9184.add(
                Integer.valueOf(localID));
    }

    private Perf9184() {
    }

    /* Watcher acceptance: a brand-new root prim
     * near the rez point whose owner is the
     * agent or not yet known. A known other
     * owner is never accepted. */
    public static boolean watcherAccept9184(
            boolean ownerIsMe,
            boolean ownerUnknown,
            float distSq) {
        return (ownerIsMe || ownerUnknown)
                && distSq < WATCHER_RADIUS_SQ_9184;
    }

    public static String summary9184() {
        return "seenNew="
                + watcherSeenNew9184
                + " accepted=" + watcherAccepted9184
                + " acceptedUnknownOwner="
                + watcherAcceptedUnknownOwner9184
                + " rejectedOwner="
                + watcherRejectedOwner9184
                + " rejectedFar="
                + watcherRejectedFar9184
                + " colourResend="
                + colourResend9184
                + " textureResend="
                + textureResend9184
                + " lastGroupChoice="
                + lastGroupChoice9184
                + " parcelGroupOwned="
                + lastParcelGroupOwned9184
                + " parcelMember="
                + lastParcelMember9184
                + " activeGroup="
                + lastActiveGroup9184
                + " intersection="
                + RAY_END_IS_INTERSECTION_9184
                + " leftMarginDp="
                + CREATE_LEFT_MARGIN_DP_9184;
    }
}
