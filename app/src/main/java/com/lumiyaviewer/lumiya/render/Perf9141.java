package com.lumiyaviewer.lumiya.render;

/* BUILD 9.141: avatar appearance / skin-layer
 * updates (Nessa 2026-12-25 21:27: "Skin layers
 * etc on my avatar aren't updating for me when I
 * change them, can you check into that and if
 * other avatars textures update for me too").
 *
 * Carrier (Firestorm comparison): the server-side
 * bake request. Firestorm
 * LLAppearanceMgr::serverAppearanceUpdateCoro
 * (llappearancemgr.cpp:4172) re-reads the COF
 * version every attempt and, when the sim replies
 * with an error carrying "expected", retries with
 * that expected cof_version (bounded, backoff).
 * Phoenix sent the cached COF folder version --
 * stale by construction right after an AIS link
 * create/delete for a worn skin/tattoo layer,
 * because the cached folder data predates the
 * change -- and performServerSideAppearanceUpdate
 * swallowed any "error" reply: it logged it, set
 * lastCofUpdateError=false and returned. With
 * cofRebakePending already cleared and
 * lastCofUpdatedVersion pinned to the stale
 * version, RequestServerRebake's guard then
 * refused later re-requests at that version, so
 * no rebake was ever requested for the new layer
 * set and the old bake stayed on her avatar (and
 * for everyone else) until relog / a later COF
 * version advance happened to rescue it.
 *
 * Fix: Firestorm parity in the bake request --
 * error+expected retries with the expected
 * version (bounded), a bare error leaves
 * lastCofUpdateError armed so the guard allows a
 * later re-request, success only on a non-error
 * reply. Plus, for other avatars: an
 * AvatarAppearance that beats the avatar object
 * (teleport-in / crowded streaming) is stored
 * early and applied when the avatar appears
 * (9.98 ObjectAnimation pattern; Firestorm keys
 * appearance by avatar id, the sim does not
 * resend an unchanged set), and a texture change
 * forces the clothed impostor snapshot to
 * recapture next draw instead of waiting out the
 * 32/48/64-frame cadence.
 *
 * Counters count real events, never evaluations.
 * Rig proof only; device verdict is Nessa's. */
public final class Perf9141 {
    private Perf9141() {
    }

    /* Bounded expected-version retries, Firestorm
     * BAKE_RETRY_MAX_COUNT shape. */
    public static final int MAX_EXPECTED_RETRIES = 5;

    public static volatile long rebakeRequests9141;
    public static volatile long rebakeOk9141;
    public static volatile long rebakeError9141;
    public static volatile long rebakeExpectedRetry9141;
    public static volatile long appearanceSelf9141;
    public static volatile long appearanceOther9141;
    public static volatile long appearanceTexChanged9141;
    public static volatile long appearanceEarlyStored9141;
    public static volatile long appearanceEarlyApplied9141;
    public static volatile long impostorTexStale9141;
    public static volatile int lastSentCof9141 = -1;
    public static volatile int lastExpectedCof9141 = -1;
    public static volatile int lastAppearanceCof9141 = -1;

    /* Decision seam: the cof_version to retry with
     * after an error reply, or -1 for no retry.
     * Retry only when the sim named an expected
     * version different from the one just sent and
     * the bounded retry budget remains. */
    public static int retryVersion9141(boolean hasError,
            boolean hasExpected, int expected,
            int sent, int retriesUsed) {
        if (!hasError || !hasExpected) return -1;
        if (expected < 0 || expected == sent) return -1;
        if (retriesUsed >= MAX_EXPECTED_RETRIES) {
            return -1;
        }
        return expected;
    }

    /* Decision seam: a reply counts as success only
     * when it carries no error. The pre-9.141 code
     * treated an error reply as success (cleared
     * lastCofUpdateError), which disarmed every
     * later rebake re-request. */
    public static boolean replyIsSuccess9141(
            boolean hasError) {
        return !hasError;
    }

    public static long totalEvents() {
        return rebakeRequests9141 + rebakeOk9141
                + rebakeError9141
                + rebakeExpectedRetry9141
                + appearanceSelf9141
                + appearanceOther9141
                + appearanceTexChanged9141
                + appearanceEarlyStored9141
                + appearanceEarlyApplied9141
                + impostorTexStale9141;
    }

    public static void resetForTest() {
        rebakeRequests9141 = 0L;
        rebakeOk9141 = 0L;
        rebakeError9141 = 0L;
        rebakeExpectedRetry9141 = 0L;
        appearanceSelf9141 = 0L;
        appearanceOther9141 = 0L;
        appearanceTexChanged9141 = 0L;
        appearanceEarlyStored9141 = 0L;
        appearanceEarlyApplied9141 = 0L;
        impostorTexStale9141 = 0L;
        lastSentCof9141 = -1;
        lastExpectedCof9141 = -1;
        lastAppearanceCof9141 = -1;
    }

    public static String fixSummary() {
        return "appearance9141 rebakeRequests="
                + rebakeRequests9141
                + " rebakeOk=" + rebakeOk9141
                + " rebakeError=" + rebakeError9141
                + " expectedRetry="
                + rebakeExpectedRetry9141
                + " appearanceSelf="
                + appearanceSelf9141
                + " appearanceOther="
                + appearanceOther9141
                + " texChanged="
                + appearanceTexChanged9141
                + " earlyStored="
                + appearanceEarlyStored9141
                + " earlyApplied="
                + appearanceEarlyApplied9141
                + " impostorTexStale="
                + impostorTexStale9141
                + " lastSentCof=" + lastSentCof9141
                + " lastExpectedCof="
                + lastExpectedCof9141
                + " lastAppearanceCof="
                + lastAppearanceCof9141;
    }
}
