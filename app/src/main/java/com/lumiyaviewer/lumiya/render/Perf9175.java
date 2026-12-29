package com.lumiyaviewer.lumiya.render;

/* BUILD 9.175 counters: HUD section stacking +
 * verdict-cache media narrowing. Counting only,
 * no behaviour. stalePrimLandings = superseded
 * DrawablePrim landings dropped by DrawableObject
 * (older TE/alpha completing after a newer one);
 * supersededDetach = pending requests a consumer
 * was synchronously detached from on cancel /
 * re-request; hudAlphaZeroDrawn = pass-3 faces
 * classified drawable despite TE alpha 0 (must
 * stay 0; a climb names a remaining HUD hide
 * leak); liveMediaFailOpen = verdict lookups
 * failed open for an actually-live media face
 * (9.174 failed open for every prim face). */
public final class Perf9175 {
    public static volatile long stalePrimLandings9175;
    public static volatile long supersededDetach9175;
    public static volatile long hudAlphaZeroDrawn9175;
    public static volatile long liveMediaFailOpen9175;

    private Perf9175() {
    }

    public static long totalEvents9175() {
        return stalePrimLandings9175
                + supersededDetach9175
                + hudAlphaZeroDrawn9175
                + liveMediaFailOpen9175;
    }

    public static String fixSummary9175() {
        return "stalePrimLandings="
                + stalePrimLandings9175
                + " supersededDetach="
                + supersededDetach9175
                + " hudAlphaZeroDrawn="
                + hudAlphaZeroDrawn9175
                + " liveMediaFailOpen="
                + liveMediaFailOpen9175;
    }
}
