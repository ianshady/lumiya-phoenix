package com.lumiyaviewer.lumiya.render;

/* BUILD 9.185: Create rez refusal + colour /
 * texture apply clobbering each other, after
 * Nessa's 9.184-dev scans 46/47 (Segarra
 * skybox, avatar z 3751.46).
 *
 * Scan evidence: create=2 refused=1 busy=2,
 * watcher seenNew=0 (no new root prim ever
 * reached the watcher), group choice=1
 * (parcel group, member, no active group),
 * and a sim alert of length 64 about 8 s
 * before the full scan -- exactly the length
 * of "Failed to place object at specified
 * location.  Please try again." (two spaces
 * after the period). So the sim
 * refused placement; it was not a watcher
 * miss. The selected prim in scan 47 is a
 * 0.5 m box on the skybox floor with a
 * colour tint and the default plywood
 * texture: colour landed, texture did not
 * survive.
 *
 * Create divergences fixed:
 * - Ray geometry: 9.184 sent RayStart =
 *   avatar centre, RayEnd = 2 m in front at
 *   avatar height, BypassRaycast=1,
 *   RayEndIsIntersection=0. Firestorm's two
 *   bypass senders never do that: lltoolplacer
 *   starts the ray at the camera and ends it
 *   on the clicked surface; chatbar rezplat
 *   sends RayStart == RayEnd == placement
 *   point. A segment starting inside the
 *   avatar (body + worn linksets) and ending
 *   in mid-air inside a skybox can intersect
 *   the avatar, furniture or a wall, and the
 *   sim then refuses placement. 9.185 sends
 *   the rezplat shape: start == end == point.
 * - Refusal handling: the watcher waited the
 *   full 10 s even after the sim alert, so
 *   further taps counted busy=2 and nothing
 *   retried. Now a FailedToPlace alert ends
 *   the attempt at once and triggers ONE
 *   automatic retry at a nearer, higher point
 *   (1.2 m in front, +0.6 m) in case the
 *   first point was inside something; a
 *   second refusal stops and shows the alert.
 * - Watcher: 20 s deadline (a late object
 *   update no longer reads as refusal), and
 *   an owner==me prim is accepted within
 *   10 m (physics push/snap), unknown owner
 *   still within 5 m, other owner never.
 * - The dev scan now prints the actual last
 *   sim alert text and the last attempt
 *   (type, point, group decision, outcome),
 *   not just a redacted length.
 * Group choice, PCode, material, AddFlags,
 * volume params, scale, rotation and state
 * already matched Firestorm lltoolplacer /
 * FSCommon::getGroupForRezzing (parcel group
 * when group-owned + member, else active,
 * else none) and are unchanged.
 *
 * Colour/texture divergences fixed:
 * - The 9.184 final-apply re-send REBUILT
 *   the entry 1.5 s later from whatever the
 *   raw TE was then. If the other apply (or
 *   a stale sim echo of the first) landed in
 *   between, the re-send carried the older
 *   texture/colour and clobbered the newer
 *   change sim-side -- texture vanishes after
 *   a colour re-send, colour resets after a
 *   texture re-send. Now the re-send carries
 *   the EXACT bytes of its own apply, any
 *   newer colour/texture apply or Cancel
 *   restore cancels a pending re-send, and
 *   a second exact re-send at 4.5 s covers
 *   a slow selection/echo.
 * - Local prediction now also stores the
 *   predicted raw params explicitly, so the
 *   next build always starts from the latest
 *   predicted TE, never a pre-edit one.
 * - A texture pick whose asset UUID is
 *   missing/zero is refused with a message
 *   instead of sending a TE that can only
 *   vanish.
 *
 * Pure rules + counters; wiring lives in
 * WorldViewActivity, SLAgentCircuit and
 * SLObjectInfo. */
public final class Perf9185 {
    public static final long
            WATCHER_DEADLINE_MS9185 = 20000L;
    public static final float
            RETRY_DIST_M9185 = 1.2f;
    public static final float
            RETRY_Z_LIFT_M9185 = 0.6f;
    public static final long
            TE_RESEND2_DELAY_MS9185 = 4500L;

    public static volatile long attempts9185;
    public static volatile long retries9185;
    public static volatile long alertRefusals9185;
    public static volatile long watcherTimeouts9185;
    public static volatile long found9185;
    public static volatile int lastType9185 = -1;
    public static volatile int lastEndXMilli9185;
    public static volatile int lastEndYMilli9185;
    public static volatile int lastEndZMilli9185;
    public static volatile int lastOutcome9185;
    /* outcome: 0 none, 1 sent, 2 alert-refused,
     * 3 retry-sent, 4 found, 5 timeout */
    public static volatile String lastAlertText9185;
    public static volatile long lastAlertMs9185;

    public static volatile long teColour9185;
    public static volatile long teTexture9185;
    public static volatile long teExactResends9185;
    public static volatile long teResendCancelled9185;
    public static volatile long teAssetMissing9185;
    public static volatile long tePredictRaw9185;
    public static volatile int lastTeKind9185;
    /* kind: 0 none, 1 colour, 2 texture */
    public static volatile int lastTeBytes9185;
    public static volatile int lastTeHash9185;

    /* Monotonic TE apply sequence: a scheduled
     * re-send only fires while its token is
     * still the latest apply. */
    public static final java.util.concurrent
            .atomic.AtomicLong teSeq9185 =
            new java.util.concurrent.atomic
                    .AtomicLong();

    private Perf9185() {
    }

    public static boolean failedPlaceAlert9185(
            String text) {
        return text != null && text.startsWith(
                "Failed to place object");
    }

    /* Watcher acceptance 9.185: own prim
     * within 10 m (sim snap/physics push),
     * unknown-owner within 5 m, known other
     * owner never. */
    public static boolean watcherAccept9185(
            boolean ownerIsMe,
            boolean ownerUnknown,
            float distSq) {
        if (ownerIsMe) {
            return distSq < 100f;
        }
        return ownerUnknown && distSq < 25f;
    }

    public static boolean teTokenCurrent9185(
            long token) {
        return token == teSeq9185.get();
    }

    public static String alertForScan9185() {
        String t = lastAlertText9185;
        if (t == null) {
            return "none";
        }
        String s = t.replace('\n', ' ')
                .replace('\r', ' ').trim();
        if (s.length() > 160) {
            s = s.substring(0, 160);
        }
        return "\"" + s + "\"";
    }

    public static String summary9185() {
        return "attempts=" + attempts9185
                + " retries=" + retries9185
                + " alertRefusals="
                + alertRefusals9185
                + " timeouts=" + watcherTimeouts9185
                + " found=" + found9185
                + " lastType=" + lastType9185
                + " lastEndMilli=("
                + lastEndXMilli9185 + ","
                + lastEndYMilli9185 + ","
                + lastEndZMilli9185 + ")"
                + " outcome=" + lastOutcome9185
                + " groupChoice="
                + Perf9184.lastGroupChoice9184
                + " parcelGroupOwned="
                + Perf9184.lastParcelGroupOwned9184
                + " parcelMember="
                + Perf9184.lastParcelMember9184
                + " activeGroup="
                + Perf9184.lastActiveGroup9184
                + " rayStartEqEnd=1"
                + " teColour=" + teColour9185
                + " teTexture=" + teTexture9185
                + " teExactResends="
                + teExactResends9185
                + " teResendCancelled="
                + teResendCancelled9185
                + " teAssetMissing="
                + teAssetMissing9185
                + " tePredictRaw=" + tePredictRaw9185
                + " lastTeKind=" + lastTeKind9185
                + " lastTeBytes=" + lastTeBytes9185
                + " lastTeHash=" + lastTeHash9185
                + " lastAlert=" + alertForScan9185();
    }
}
