package com.lumiyaviewer.lumiya.render;

/* BUILD 9.174: audit-plan steps -- census probe,
 * per-face verdict cache, deferred-fetch
 * bookkeeping (the last lives in StartingExecutor).
 *
 * (1) Census probe (dev only): censusEnabled9174
 * defaults false and only the dev build's Dev
 * button setup turns it on, so the clean build
 * pays one boolean check per prim draw and
 * changes no behaviour. When on, DrawablePrim
 * reports each prim draw (faces, rigged prims/
 * faces, static-eligible faces and a Firestorm-
 * style merge key per eligible face: diffuse
 * texture params + colour/glow/fullbright + UV
 * matrix + material class -- the state a merged
 * batch would have to share here), classification
 * calls are counted per pass in getFaceRenderMask,
 * texture binds per frame in RenderContext, and
 * beginFrame9174 folds the frame's key map into
 * would-be merged batches / draws saved. Capture
 * triggers are read from Perf9172's existing
 * counters in the census summary. No draw,
 * classification or scheduling decision reads
 * any census counter.
 *
 * (2) Per-face verdict cache: classification
 * (render mask), auto-mask, classification
 * cutoff, solidity and batch-group verification
 * are memoised per face in DrawablePrim, keyed
 * by the face holder's texture epoch
 * (DrawableFaceTexture.verdictEpoch9174, bumped
 * on every verdict / loaded-state change) plus
 * this settings epoch (bumped when any toggle
 * that can change a verdict or a verification
 * outcome changes) plus the pass context.
 * Unknown is fail-open: a media-eligible holder
 * (live media can substitute asynchronously),
 * a missing face index, or any epoch mismatch
 * recomputes exactly as 9.173. Behind Face
 * verdict cache (gl_face_verdict_cache, default
 * ON, Graphics and performance -> Performance
 * optimisations -> Fast draw, live; OFF is exact
 * 9.173 classification everywhere).
 *
 * Fences untouched: HUD pass 3 classification
 * values are the same function, only memoised;
 * pure 9.144 impostors, grouped rigged draw,
 * Fast draws, far proxy default OFF, thermal /
 * Adaptive rules all unchanged. */
public final class Perf9174 {
    private Perf9174() {
    }

    public static boolean enabled9174() {
        try {
            return com.lumiyaviewer.lumiya.GlobalOptions
                    .INSTANCE.getInstance()
                    .faceVerdictCacheEnabled;
        } catch (Throwable t) {
            return true;
        }
    }

    /* Settings epoch: snapshot bits of every toggle
     * that can change a cached verdict or batch
     * verification outcome. Any change bumps the
     * epoch, invalidating every per-face entry by
     * key mismatch (fail-open recompute). */
    private static volatile long settingsEpoch9174 = 1L;
    private static volatile int settingsBits9174 = -1;

    public static long settingsEpoch9174() {
        int bits;
        try {
            com.lumiyaviewer.lumiya.GlobalOptions o =
                    com.lumiyaviewer.lumiya.GlobalOptions
                            .INSTANCE.getInstance();
            bits = (o.faceVerdictCacheEnabled ? 1 : 0)
                    | (o.materialsEnabled ? 2 : 0)
                    | (o.fullbrightEnabled ? 4 : 0)
                    | (o.drawBatchingEnabled ? 8 : 0)
                    | (o.fastOpaqueDrawEnabled ? 16 : 0)
                    | (o.riggedGroupDrawEnabled ? 32 : 0)
                    | (o.shadowCullingEnabled ? 64 : 0);
        } catch (Throwable t) {
            bits = 0;
        }
        if (bits != settingsBits9174) {
            settingsBits9174 = bits;
            settingsEpoch9174++;
        }
        return settingsEpoch9174;
    }

    /* Pure seam: may a cached per-face verdict be
     * reused? Toggle on, known face, not media-
     * eligible (live media substitutes outside the
     * texture epoch), and both epochs + context
     * exactly as stored. Any doubt recomputes. */
    public static boolean verdictReuse9174(
            boolean enabled, boolean knownFace,
            boolean mediaEligible,
            long storedTexEpoch, long texEpoch,
            long storedSettingsEpoch,
            long settingsEpoch,
            int storedContext, int context) {
        return enabled && knownFace && !mediaEligible
                && storedTexEpoch == texEpoch
                && storedSettingsEpoch == settingsEpoch
                && storedContext == context;
    }

    /* Pure seam: pack the classification context
     * (pass, GL tier, highlight/glow/shadow) into
     * one cache-key int. -1 = never cached. */
    public static int verdictContext9174(int passMask,
            boolean gl20, boolean highlight,
            boolean glowSource, boolean shadowCaster) {
        if (passMask < 1 || passMask > 3) {
            return -1;
        }
        return passMask
                | (gl20 ? 4 : 0)
                | (highlight ? 8 : 0)
                | (glowSource ? 16 : 0)
                | (shadowCaster ? 32 : 0);
    }

    /* Pure seam: would-be merged batches from a
     * frame key census: batches = distinct keys,
     * saved = eligible faces - batches (floor 0). */
    public static long censusSaved9174(
            long eligibleFaces, long distinctKeys) {
        return Math.max(0L, eligibleFaces - distinctKeys);
    }

    /* ---- verdict-cache counters ---- */
    public static volatile long verdictHits9174;
    public static volatile long verdictMisses9174;
    public static volatile long verdictFailOpen9174;
    public static volatile long solidHits9174;
    public static volatile long solidMisses9174;
    public static volatile long batchVerifyHits9174;
    public static volatile long batchVerifyMisses9174;

    public static String summary9174() {
        return "enabled=" + (enabled9174() ? 1 : 0)
                + " hits=" + verdictHits9174
                + " misses=" + verdictMisses9174
                + " failOpen=" + verdictFailOpen9174
                + " solidHits=" + solidHits9174
                + " solidMisses=" + solidMisses9174
                + " batchVerifyHits="
                + batchVerifyHits9174
                + " batchVerifyMisses="
                + batchVerifyMisses9174
                + " settingsEpoch="
                + settingsEpoch9174();
    }

    /* ---- census probe (dev only) ---- */
    public static volatile boolean censusEnabled9174;

    private static final java.util.HashMap<Long, Integer>
            censusKeys9174 = new java.util.HashMap<>();
    private static long frameCensusPrims;
    private static long frameCensusFaces;
    private static long frameCensusRiggedPrims;
    private static long frameCensusRiggedFaces;
    private static long frameCensusEligible;
    private static long frameCensusBinds;
    private static final long[] frameClassify9174 =
            new long[4];
    public static volatile long lastCensusPrims9174;
    public static volatile long lastCensusFaces9174;
    public static volatile long
            lastCensusRiggedPrims9174;
    public static volatile long
            lastCensusRiggedFaces9174;
    public static volatile long
            lastCensusEligible9174;
    public static volatile long lastCensusBatches9174;
    public static volatile long lastCensusSaved9174;
    public static volatile long lastCensusBinds9174;
    public static volatile long lastClassifyPass1_9174;
    public static volatile long lastClassifyPass2_9174;
    public static volatile long lastClassifyPass3_9174;
    public static volatile long totalCensusFrames9174;

    /* One prim draw in scene pass 1 (caller gates
     * shadow/glow/capture labelling by pass counts;
     * keys are only fed for static-eligible faces
     * by DrawablePrim). */
    public static void noteCensusPrim9174(int faces,
            boolean rigged, int eligibleFaces) {
        frameCensusPrims++;
        frameCensusFaces += Math.max(0, faces);
        if (rigged) {
            frameCensusRiggedPrims++;
            frameCensusRiggedFaces
                    += Math.max(0, faces);
        }
        frameCensusEligible
                += Math.max(0, eligibleFaces);
    }

    public static void noteCensusKey9174(long key) {
        Integer n = censusKeys9174.get(key);
        censusKeys9174.put(key,
                n == null ? 1 : n + 1);
    }

    public static void noteCensusClassify9174(
            int passMask) {
        if (passMask >= 1 && passMask <= 3) {
            frameClassify9174[passMask]++;
        }
    }

    public static void noteCensusBind9174() {
        frameCensusBinds++;
    }

    public static void beginFrame9174() {
        if (censusEnabled9174) {
            lastCensusPrims9174 = frameCensusPrims;
            lastCensusFaces9174 = frameCensusFaces;
            lastCensusRiggedPrims9174
                    = frameCensusRiggedPrims;
            lastCensusRiggedFaces9174
                    = frameCensusRiggedFaces;
            lastCensusEligible9174
                    = frameCensusEligible;
            lastCensusBatches9174
                    = censusKeys9174.size();
            lastCensusSaved9174 = censusSaved9174(
                    frameCensusEligible,
                    censusKeys9174.size());
            lastCensusBinds9174 = frameCensusBinds;
            lastClassifyPass1_9174
                    = frameClassify9174[1];
            lastClassifyPass2_9174
                    = frameClassify9174[2];
            lastClassifyPass3_9174
                    = frameClassify9174[3];
            totalCensusFrames9174++;
        }
        censusKeys9174.clear();
        frameCensusPrims = 0;
        frameCensusFaces = 0;
        frameCensusRiggedPrims = 0;
        frameCensusRiggedFaces = 0;
        frameCensusEligible = 0;
        frameCensusBinds = 0;
        frameClassify9174[1] = 0;
        frameClassify9174[2] = 0;
        frameClassify9174[3] = 0;
    }

    public static String censusSummary9174() {
        return "census=" + (censusEnabled9174 ? 1 : 0)
                + " frames=" + totalCensusFrames9174
                + " lastPrims=" + lastCensusPrims9174
                + " lastFaces=" + lastCensusFaces9174
                + " lastRiggedPrims="
                + lastCensusRiggedPrims9174
                + " lastRiggedFaces="
                + lastCensusRiggedFaces9174
                + " lastStaticEligible="
                + lastCensusEligible9174
                + " lastWouldBeBatches="
                + lastCensusBatches9174
                + " lastDrawsSaved="
                + lastCensusSaved9174
                + " lastBinds=" + lastCensusBinds9174
                + " lastClassify1="
                + lastClassifyPass1_9174
                + " lastClassify2="
                + lastClassifyPass2_9174
                + " lastClassify3="
                + lastClassifyPass3_9174
                + " capturesByTrigger["
                + Perf9172.summary9172() + "]";
    }
}
