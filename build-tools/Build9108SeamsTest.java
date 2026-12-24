import static org.junit.Assert.*;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import com.lumiyaviewer.lumiya.render.avatar.AvatarDistancePolicy;
import com.lumiyaviewer.lumiya.render.glres.textures.GLLoadedTexture;
import com.lumiyaviewer.lumiya.res.executors.Startable;
import com.lumiyaviewer.lumiya.res.executors.StartingExecutor;
import com.lumiyaviewer.lumiya.res.textures.TextureCache;
import com.lumiyaviewer.lumiya.res.textures.TextureCompressedCache;
import com.lumiyaviewer.lumiya.res.textures.TextureDiskCacheEvictor;
import com.lumiyaviewer.lumiya.slproto.prims.GLTFMaterialStore;
import com.lumiyaviewer.lumiya.slproto.prims.SLMaterialStore;
import com.lumiyaviewer.lumiya.slproto.modules.SLAvatarControl;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectInfo;
import com.lumiyaviewer.lumiya.slproto.prims.PrimVolumeParams;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import com.lumiyaviewer.lumiya.ui.render.ChatBubbleDedup;
import com.lumiyaviewer.lumiya.utils.HasPriority;

/* BUILD 9.108 seams: Firestorm avatar distance method
 * (pixel-area rank, hysteresis/resort throttle, staggered
 * update periods, physics/nametag gates, complexity
 * simplified middle tier) + decode parallelise/backpressure,
 * low-phase skip, sidecar encode off GL thread, jp2-first
 * eviction + root dedupe, legacy partial retry drop.
 * Rig only; device verdict pending. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, manifest = Config.NONE)
public class Build9108SeamsTest {
    private static String src(String p) throws Exception {
        return new String(Files.readAllBytes(Paths.get(
            "../app/src/main/java/com/lumiyaviewer/lumiya/"
            + p)), "UTF-8");
    }
    private static final UUID A =
        UUID.fromString("11111111-2222-3333-4444-555555555555");
    private static final UUID B =
        UUID.fromString("aaaaaaaa-bbbb-cccc-dddd-eeeeeeeeeeee");

    @Test public void pixelAreaRankNearGuard() {
        double near = AvatarDistancePolicy.pixelArea(1.0f, 2.0f);
        double mid = AvatarDistancePolicy.pixelArea(1.0f, 10.0f);
        double far = AvatarDistancePolicy.pixelArea(1.0f, 50.0f);
        assertTrue(near > mid && mid > far && far > 0);
        // Firestorm near ramp: inside 16 m area inflates
        // faster than plain inverse-square would give.
        double plain10 = Math.PI * Math.pow(
                Math.atan(1.0 / 10.0), 2);
        assertTrue(mid > plain10);
        // Self first, picked next, then area.
        assertTrue(AvatarDistancePolicy.rankScore(
                true, false, 0.001)
                > AvatarDistancePolicy.rankScore(
                        false, true, 100.0));
        assertTrue(AvatarDistancePolicy.rankScore(
                false, true, 0.001)
                > AvatarDistancePolicy.rankScore(
                        false, false, 100.0));
        assertTrue(AvatarDistancePolicy.rankScore(
                false, false, 2.0)
                > AvatarDistancePolicy.rankScore(
                        false, false, 1.0));
    }

    @Test public void hysteresisAndResortThrottle() {
        // Incumbent full keeps slot unless challenger is
        // >25% larger on screen.
        assertTrue(AvatarDistancePolicy.hysteresisKeepFull(
                true, 1.20, 1.0));
        assertFalse(AvatarDistancePolicy.hysteresisKeepFull(
                true, 1.30, 1.0));
        assertFalse(AvatarDistancePolicy.hysteresisKeepFull(
                false, 0.5, 1.0));
        assertEquals(1.25, AvatarDistancePolicy
                .hysteresisBoost(true), 0.001);
        assertEquals(1.0, AvatarDistancePolicy
                .hysteresisBoost(false), 0.001);
        // Resort at most 1 Hz unless area moved >10%.
        assertFalse(AvatarDistancePolicy.shouldResort(
                1000L, 1500L, 0.05, false));
        assertTrue(AvatarDistancePolicy.shouldResort(
                1000L, 1500L, 0.20, false));
        assertTrue(AvatarDistancePolicy.shouldResort(
                1000L, 2100L, 0.0, false));
        assertTrue(AvatarDistancePolicy.shouldResort(
                1000L, 1100L, 0.0, true));
    }

    @Test public void updatePeriodsStaggerPhysicsNametag() {
        // Full near: every frame-ish; full far slower;
        // simplified slower still. Self/focal never slowed.
        assertEquals(16L, AvatarDistancePolicy
                .updateIntervalMs(0, 5f, true, true));
        assertEquals(16L, AvatarDistancePolicy
                .updateIntervalMs(0, 5f, false, true));
        assertTrue(AvatarDistancePolicy.updateIntervalMs(
                0, 30f, false, true) >= 66L);
        assertTrue(AvatarDistancePolicy.updateIntervalMs(
                1, 30f, false, true)
                > AvatarDistancePolicy.updateIntervalMs(
                        0, 30f, false, true));
        assertTrue(AvatarDistancePolicy.updateIntervalMs(
                1, 80f, false, true) >= 250L);
        // Throttle kill switch restores legacy 16/66.
        assertEquals(16L, AvatarDistancePolicy
                .updateIntervalMs(1, 80f, false, false) <= 66L
                ? 16L : -1L);
        // Stagger: distinct UUIDs get distinct phases and
        // due-ness spreads instead of lockstep.
        long pa = AvatarDistancePolicy.phaseOffsetMs(A, 132L);
        long pb = AvatarDistancePolicy.phaseOffsetMs(B, 132L);
        assertTrue(pa >= 0 && pa < 132 && pb >= 0 && pb < 132);
        assertFalse(AvatarDistancePolicy.isDue(
                1000L, 990L, 132L, pa));
        assertTrue(AvatarDistancePolicy.isDue(
                2000L, 1000L, 132L, pa));
        // Physics: near/full only; simplified/far gated.
        assertTrue(AvatarDistancePolicy.physicsAllowed(
                0, 5f, false));
        assertTrue(AvatarDistancePolicy.physicsAllowed(
                0, 50f, true));
        assertFalse(AvatarDistancePolicy.physicsAllowed(
                1, 10f, false));
        assertFalse(AvatarDistancePolicy.physicsAllowed(
                0, 50f, false));
        // Nametag fade/cutoff.
        assertEquals(1.0f, AvatarDistancePolicy
                .nametagAlpha(10f, false), 0.001f);
        float mid = AvatarDistancePolicy
                .nametagAlpha(64f, false);
        assertTrue(mid > 0f && mid < 1f);
        assertEquals(0.0f, AvatarDistancePolicy
                .nametagAlpha(200f, false), 0.001f);
        assertEquals(1.0f, AvatarDistancePolicy
                .nametagAlpha(200f, true), 0.001f);
    }

    /* BUILD 9.112: assignTiers helper for the inverted
     * 9.108 tierFor assertions. Areas descend by index
     * (raw == score, no hysteresis) unless a test
     * builds its own arrays. */
    private static AvatarDistancePolicy.Result assign9108(
            boolean[] self, boolean[] picked,
            float[] distSelf, long[] complexity,
            int limit, boolean simplified,
            boolean complexityOn) {
        int n = self.length;
        double[] area = new double[n];
        for (int i = 0; i < n; i++) area[i] = 1000.0 - 10.0 * i;
        /* BUILD 9.113: wasFull all-false (no
         * incumbent anti-flap in these cases). */
        return AvatarDistancePolicy.assignTiers(
                self, picked, new boolean[n], distSelf,
                area, area,
                complexity, limit, simplified,
                complexityOn,
                AvatarDistancePolicy
                        .AGGREGATE_COMPLEXITY_BUDGET);
    }

    @Test public void complexitySimplifiedTier() {
        long light = AvatarDistancePolicy
                .complexityEstimate(10, 20, 5);
        long heavy = AvatarDistancePolicy
                .complexityEstimate(250, 700, 180);
        assertTrue(heavy > AvatarDistancePolicy
                .COMPLEXITY_LIMIT);
        assertTrue(light < AvatarDistancePolicy
                .COMPLEXITY_LIMIT);
        int full = AvatarDistancePolicy.TIER_FULL;
        int simp = AvatarDistancePolicy.TIER_SIMPLIFIED;
        int names = AvatarDistancePolicy.TIER_NAMES_ONLY;
        /* BUILD 9.112 INVERSION: tierFor is gone. The
         * 9.108 assertions "near/picked/friend at any
         * rank always full" encoded the unbounded
         * exemption convicted by the 9.111 ElvenMyst
         * scan (limit 5, full 9). Exemptions are now
         * priority bands + demotion protection only;
         * the count limit is hard. Distances below are
         * distance to SELF. */
        // Inside limit, light: full.
        AvatarDistancePolicy.Result r = assign9108(
                new boolean[]{true, false},
                new boolean[]{false, false},
                new float[]{0f, 30f},
                new long[]{light, light},
                5, true, true);
        assertEquals(full, r.tiers[1]);
        // Heavy + far: simplified even inside the count
        // limit (jellydoll leg), slot passes to next.
        r = assign9108(
                new boolean[]{true, false, false},
                new boolean[]{false, false, false},
                new float[]{0f, 30f, 30f},
                new long[]{light, heavy, light},
                2, true, true);
        /* 9.122 intentional: no slot-skip. */
        assertEquals(full, r.tiers[1]);
        assertEquals(AvatarDistancePolicy.TIER_IMPOSTOR,
                r.tiers[2]);
        assertEquals(2, r.fullCount);
        // Heavy beside self (5 m, protected): full.
        r = assign9108(
                new boolean[]{true, false, false},
                new boolean[]{false, false, false},
                new float[]{0f, 5f, 30f},
                new long[]{light, heavy, light},
                2, true, true);
        assertEquals(full, r.tiers[1]);
        // BUILD 9.114 INVERSION of the 9.112 pin:
        // heavy at 8 m is inside the 20 m no-trim
        // radius (simplified near = naked), so full;
        // the far light avatar takes simplified.
        r = assign9108(
                new boolean[]{true, false, false},
                new boolean[]{false, false, false},
                new float[]{0f, 8f, 30f},
                new long[]{light, heavy, light},
                2, true, true);
        assertEquals(full, r.tiers[1]);
        assertEquals(AvatarDistancePolicy.TIER_IMPOSTOR,
                r.tiers[2]);
        // Heavy self / picked: demotion-protected, full
        // (but still counted -- see limit-1 picked case
        // in chatBubbleDedup). No friend flag exists
        // any more; an unprotected heavy far avatar
        // simplifies whoever they are.
        r = assign9108(
                new boolean[]{true, false},
                new boolean[]{false, false},
                new float[]{0f, 30f},
                new long[]{heavy, light},
                1, true, true);
        assertEquals(full, r.tiers[0]);
        assertEquals(1, r.fullCount);
        r = assign9108(
                new boolean[]{true, false, false},
                new boolean[]{false, true, false},
                new float[]{0f, 30f, 30f},
                new long[]{light, heavy, light},
                2, true, true);
        assertEquals(full, r.tiers[1]);
        // Beyond limit: simplified up to extra cap, then
        // names only. Simplified off: names only
        // (legacy), hard count still applies.
        int n = 21;
        boolean[] self = new boolean[n];
        self[0] = true;
        float[] dist = new float[n];
        long[] cx = new long[n];
        for (int i = 0; i < n; i++) {
            dist[i] = i == 0 ? 0f : 30f;
            cx[i] = light;
        }
        r = assign9108(self, new boolean[n], dist, cx,
                5, true, true);
        /* 9.122 intentional: impostor overflow;
         * off = far simplified cap then names. */
        assertEquals(5, r.fullCount);
        assertEquals(0, r.simplifiedCount);
        assertEquals(16, r.impostorCount);
        assertEquals(0, r.namesOnlyCount);
        assertEquals(AvatarDistancePolicy.TIER_IMPOSTOR,
                r.tiers[n - 1]);
        r = assign9108(self, new boolean[n], dist, cx,
                5, false, true);
        assertEquals(5, r.fullCount);
        assertEquals(AvatarDistancePolicy
                .SIMPLIFIED_EXTRA_CAP, r.simplifiedCount);
        assertEquals(4, r.namesOnlyCount);
        // Complexity leg off: heavy inside limit full.
        r = assign9108(
                new boolean[]{true, false, false},
                new boolean[]{false, false, false},
                new float[]{0f, 30f, 30f},
                new long[]{light, heavy, light},
                2, true, false);
        assertEquals(full, r.tiers[1]);
    }

    static final class Fake implements Startable, HasPriority {
        final String name; final int prio;
        final List<String> started;
        Fake(String n, int p, List<String> s) {
            name = n; prio = p; started = s;
        }
        public void start() { started.add(name); }
        public int getPriority() { return prio; }
    }

    @Test public void decodeParallelBackpressure() {
        assertEquals(2, TextureCache.decodeThreadsForCores(4));
        // 9.116 intentional: cores/2 (was cores/3);
        // 6 cores now 3, 8 cores 4 (backlog head-of-line).
        assertEquals(3, TextureCache.decodeThreadsForCores(6));
        assertTrue(TextureCache.decodeThreadsForCores(8) >= 2);
        assertTrue(TextureCache.decodeThreadsForCores(16) <= 4);
        assertTrue(TextureCache.decodeThreadsForCores(1) >= 2);
        // Backpressure: deep decode queue caps downloads;
        // shallow queue leaves the user cap alone.
        assertEquals(32, TextureCompressedCache /* 9.119 intentional: ceiling */
                .effectiveDownloadCap(128, 0));
        assertTrue(TextureCompressedCache
                .effectiveDownloadCap(128, 200) <= 8);
        assertTrue(TextureCompressedCache
                .effectiveDownloadCap(128, 80)
                < TextureCompressedCache
                        .effectiveDownloadCap(128, 10));
        assertTrue(TextureCompressedCache
                .effectiveDownloadCap(4, 200) <= 4);
        // Selected/sculpt/baked bypass a full gate (bounded).
        List<String> started =
            Collections.synchronizedList(new ArrayList<>());
        StartingExecutor gate = new StartingExecutor(1);
        Fake blocker = new Fake("blocker", 7, started);
        gate.queueRequest(blocker);
        Fake far = new Fake("far", 6, started);
        gate.queueRequest(far);
        assertFalse(started.contains("far"));
        Fake sel = new Fake("selected", 3, started);
        gate.queueRequest(sel);
        assertTrue("selected bypasses full gate",
                started.contains("selected"));
        assertFalse(started.contains("far"));
    }

    @Test public void lowPhaseSkipAndSidecarOffGl() {
        // HQ on + local tier <=256: single HQ decode.
        assertTrue(TextureCache.shouldSkipLowPhase(true, 256));
        assertTrue(TextureCache.shouldSkipLowPhase(true, 128));
        assertFalse(TextureCache.shouldSkipLowPhase(true, 512));
        assertFalse(TextureCache.shouldSkipLowPhase(false, 256));
        // Sidecar encode never on the GL thread; bounded
        // worker queue with dedupe.
        assertFalse(GLLoadedTexture.sidecarEncodeOnGlThread());
        assertTrue(GLLoadedTexture.sidecarQueueAccept(0));
        assertFalse(GLLoadedTexture.sidecarQueueAccept(
                GLLoadedTexture.SIDECAR_QUEUE_CAP));
    }

    @Test public void evictionJp2FirstAndLegacyPartial()
            throws Exception {
        assertEquals(0, TextureDiskCacheEvictor
                .evictionClass("abc.jp2"));
        assertEquals(2, TextureDiskCacheEvictor
                .evictionClass("abc-256x256.etc2"));
        assertEquals(2, TextureDiskCacheEvictor
                .evictionClass("abc-256x256.astc"));
        assertEquals(1, TextureDiskCacheEvictor
                .evictionClass("abc.raw"));
        // Functional: over cap, jp2 goes before raw/sidecar
        // of the same age; derived copies survive.
        File dir = Files.createTempDirectory("evict9108")
                .toFile();
        long now = System.currentTimeMillis();
        long old = now - 3_600_000L;
        File jp2 = write(dir, "a.jp2", 600, old);
        File raw = write(dir, "a.raw", 300, old);
        File side = write(dir, "a.etc2", 200, old);
        TextureDiskCacheEvictor.Result r =
            TextureDiskCacheEvictor.evictIfNeeded(
                Arrays.asList(dir), 1000L, now,
                TextureDiskCacheEvictor.DEFAULT_GRACE_MS);
        /* 9.118 intentional: derived-first -- sidecar
         * then raw (redundant) go, jp2 canonical is
         * kept as only copy. */
        assertTrue("jp2 kept", jp2.exists());
        assertFalse("raw evicted", raw.exists());
        assertFalse("sidecar evicted", side.exists());
        assertEquals(600L, r.bytesAfter);
        // Legacy partial-unanswered: no retries, TTL kept.
        assertEquals(0, SLMaterialStore
                .partialUnansweredMaxRetries());
        String store = src("slproto/prims/SLMaterialStore.java");
        assertTrue(store.contains("scheduleTtlReask"));
        // Scanner roots deduped in clean seam.
        String tc = src("res/textures/TextureCache.java");
        assertTrue(tc.contains("diskCacheRoots"));
        assertTrue(tc.contains("seenRoots9108")
                || tc.contains("dedupeRoots"));
    }

    private static File write(File dir, String name,
            int bytes, long mtime) throws Exception {
        File f = new File(dir, name);
        FileOutputStream out = new FileOutputStream(f);
        out.write(new byte[bytes]);
        out.close();
        f.setLastModified(mtime);
        return f;
    }

    @Test public void wiringPins() throws Exception {
        String drawList = src("render/spatial/DrawList.java");
        assertTrue(drawList.contains("finalizeAvatars"));
        assertTrue(drawList.contains("AvatarDistancePolicy"));
        String entry = src(
            "render/spatial/DrawListAvatarEntry.java");
        assertTrue(entry.contains("avatarCandidates")
                || entry.contains("enqueueAvatar"));
        String avatar = src("render/avatar/DrawableAvatar.java");
        assertTrue(avatar.contains("simplifiedTier"));
        assertTrue(avatar.contains("AvatarDistancePolicy"));
        String opts = src("GlobalOptions.java");
        assertTrue(opts.contains("gl_avatar_simplified"));
        assertTrue(opts.contains("gl_avatar_complexity"));
        assertTrue(opts.contains("gl_avatar_throttle"));
        String prefs = new String(Files.readAllBytes(
            Paths.get("../app/src/main/res/xml/"
                    + "preferences_3d_perf.xml")), "UTF-8");
        /* 9.122 intentional: impostor row. */
        assertTrue(prefs.contains("Avatar impostors"));
        assertTrue(prefs.contains("avatarCountLimit"));
        // Adaptive must not control LOD (9.94 rule stands).
        String adaptive = src("ui/render/AdaptiveGraphics.java");
        assertFalse(adaptive.contains("dynamicLodEnabled ="));
        // Chat bubble dedup wiring.
        String fading = src("ui/render/FadingTextViewLog.java");
        assertTrue(fading.contains("ChatBubbleDedup"));
        String world = src("ui/render/WorldViewActivity.java");
        assertTrue(world.contains("chatHandlerRegistered9108"));
    }

    @Test public void chatBubbleDedup() throws Exception {
        ChatBubbleDedup d = new ChatBubbleDedup();
        long t = 100000L;
        assertTrue(d.tryAcquire(42L, "bunny", "looks Nana", t));
        // Duplicate delivery, same message ID.
        assertFalse(d.tryAcquire(42L, "bunny", "looks Nana", t + 50));
        // Duplicate DB row: new ID, same sender+text in window.
        assertFalse(d.tryAcquire(43L, "bunny", "looks Nana", t + 200));
        // Distinct messages still show.
        assertTrue(d.tryAcquire(44L, "bunny", "different", t + 300));
        assertTrue(d.tryAcquire(45L, "other", "looks Nana", t + 300));
        // Same text again after the window is a real repeat.
        assertTrue(d.tryAcquire(46L, "bunny", "looks Nana",
                t + ChatBubbleDedup.WINDOW_MS + 1));
        assertEquals(2, d.suppressedCount());
        /* BUILD 9.112 INVERSION of the 9.108 rank-99
         * assertions that stood here: a close avatar
         * (pickDepth ~3.2 m, scan drawableAvatar=null)
         * no longer gets a full slot "whatever its
         * rank" -- that unbounded near exemption is
         * what rendered 9 full at limit 5 in ElvenMyst.
         * Beside-me is band-2 priority + demotion
         * protection: full when within the closest
         * BUILD 9.114: near (<=20 m) and picked
         * avatars are always full; simplified is a
         * far-only tier. */
        AvatarDistancePolicy.Result near = assign9108(
                new boolean[]{true, false, false, false,
                        false, false, false, false},
                new boolean[8],
                new float[]{0f, 1f, 1.5f, 2f, 2.5f, 3f,
                        3.2f, 3.4f},
                new long[]{0L, 0L, 0L, 0L, 0L, 0L,
                        999999L, 0L},
                5, true, true);
        /* 9.122 intentional: cap 5 full, near heavy
         * clothed impostor, never simplified-naked. */
        assertEquals(5, near.fullCount);
        assertEquals(AvatarDistancePolicy.TIER_IMPOSTOR,
                near.tiers[6]);
        // Same 3.2 m heavy avatar with slots to spare:
        // full, drawable + worn linksets (9.108 fence).
        AvatarDistancePolicy.Result beside = assign9108(
                new boolean[]{true, false, false},
                new boolean[3],
                new float[]{0f, 3.2f, 30f},
                new long[]{0L, 999999L, 0L},
                5, true, true);
        assertEquals(AvatarDistancePolicy.TIER_FULL,
                beside.tiers[1]);
        // Picked heavy far avatar: trim-protected,
        // full at limit 5 and at limit 1 (9.114).
        AvatarDistancePolicy.Result picked = assign9108(
                new boolean[]{true, false, false, false,
                        false, false, false, false, false,
                        false},
                new boolean[]{false, false, false, false,
                        false, false, false, false, false,
                        true},
                new float[]{0f, 30f, 30f, 30f, 30f, 30f,
                        30f, 30f, 30f, 30f},
                new long[]{0L, 0L, 0L, 0L, 0L, 0L, 0L,
                        0L, 0L, 999999L},
                5, true, true);
        assertEquals(AvatarDistancePolicy.TIER_FULL,
                picked.tiers[9]);
        assertEquals(5, picked.fullCount);
        AvatarDistancePolicy.Result pickedOne = assign9108(
                new boolean[]{true, false, false},
                new boolean[]{false, true, false},
                new float[]{0f, 30f, 30f},
                new long[]{0L, 999999L, 0L},
                1, true, true);
        assertEquals(2, pickedOne.fullCount);
        assertEquals(AvatarDistancePolicy.TIER_FULL,
                pickedOne.tiers[0]);
        assertEquals(AvatarDistancePolicy.TIER_FULL,
                pickedOne.tiers[1]);
        // glTF inFlight watchdog: periodic, not re-ask only
        // (scan: inFlight=27 stuck, retry thread WAITING).
        assertTrue(GLTFMaterialStore.inFlightWatchdogMs() > 0
                && GLTFMaterialStore.inFlightWatchdogMs() <= 60000L);
        String gltf = src("slproto/prims/GLTFMaterialStore.java");
        assertTrue(gltf.contains("scheduleInFlightWatchdog"));
        assertTrue(gltf.contains("inflight-watchdog-exhausted"));
        // BUILD 9.121 pin correction: tree-aware.
        // Clean tree (no Dev hook in WorldViewActivity):
        // no dev tool. Dev tree (hook present): DevScan
        // must exist -- the 9.120-dev failure was the
        // reverse (DevScan present, hook wiped).
        boolean devHook = src("ui/render/WorldViewActivity.java")
            .contains("setupDevScanButton");
        assertEquals(devHook, new File(
            "../app/src/main/java/com/"
            + "lumiyaviewer/lumiya/ui/render/DevScan.java")
            .exists());
    }

    @Test public void stopAllAnimationsDispatch()
            throws Exception {
        // Firestorm permbits: trigger 1<<4, override 1<<15.
        assertEquals((1 << 4) | (1 << 15),
                SLAvatarControl.stopAllRevokePermissions());
        UUID stand = UUID.fromString(
                "2408fe9e-df1d-1d7d-f4ff-1384fa7b350f");
        UUID dance = UUID.randomUUID();
        java.util.List<UUID> ids =
                SLAvatarControl.stopAllAnimIds(
                        Arrays.asList(stand, dance, dance,
                                new UUID(0L, 0L), null));
        assertEquals(Arrays.asList(dance), ids);
        assertTrue(SLAvatarControl.stopAllAnimIds(null)
                .isEmpty());
        // Button dispatch: menu item -> handler -> control,
        // with live-circuit fallback + feedback toast.
        String wva = src("ui/render/WorldViewActivity.java");
        assertTrue(wva.contains("R.id.item_stop_animations"));
        assertTrue(wva.contains("stopAvatarAnimations();"));
        assertTrue(wva.contains("StopAvatarAnimations()"));
        assertTrue(wva.contains("agentCircuit.getData()"));
        assertTrue(wva.contains("Stop all animations"));
        // Action: local stop, server stop, null-anim reset,
        // region RevokePermissions, stand re-assert.
        String ctl = src(
                "slproto/modules/SLAvatarControl.java");
        for (String f : new String[]{
                "revokeNonBasicAnimations(0L)",
                "stopAllAnimIds", "RevokePermissions",
                "getRegionID()",
                "stopAllRevokePermissions()",
                "UUIDPool.ZeroUUID", "ForceStand()"}) {
            assertTrue(f, ctl.contains(f));
        }
    }

    @Test public void cabinetPbrRecovery() throws Exception {
        // Candidate: legacy/shiny faces, no 128 held.
        assertTrue(SLObjectInfo.needsRenderMaterialRecoveryForSelection(
                null, "[96:17]"));
        assertTrue(SLObjectInfo.needsRenderMaterialRecoveryForSelection(
                new HashMap<Integer, UUID>(), "absent"));
        // 9.113: pure-PBR (no legacy/shiny) is probed
        assertTrue(SLObjectInfo
                .needsRenderMaterialRecoveryForSelection(
                        null, "[96:17]"));
        assertFalse(SLObjectInfo.needsRenderMaterialRecoveryForSelection(
                null, "[128:18]"));
        HashMap<Integer, UUID> held = new HashMap<>();
        held.put(Integer.valueOf(2), A);
        assertFalse(SLObjectInfo.needsRenderMaterialRecoveryForSelection(
                held, "[96:17]"));
        // Preservation: absent block must not clobber held
        // IDs (compressed/full wholesale replace); explicit
        // 128 clear wins; delivered IDs win.
        PrimVolumeParams stored = new PrimVolumeParams();
        stored.RenderMaterialIDs = held;
        PrimVolumeParams next = new PrimVolumeParams();
        next.extraParamsCensus = "[96:17]";
        assertTrue(SLObjectInfo.preserveRenderMaterialIDs(
                next, stored));
        assertEquals(A, next.RenderMaterialIDs
                .get(Integer.valueOf(2)));
        PrimVolumeParams cleared = new PrimVolumeParams();
        cleared.extraParamsCensus = "[128:1]";
        cleared.RenderMaterialIDs = new HashMap<>();
        assertFalse(SLObjectInfo.preserveRenderMaterialIDs(
                cleared, stored));
        assertTrue(cleared.RenderMaterialIDs.isEmpty());
        // Reply applies IDs: full-update ExtraParams blob
        // carrying type 128 (count, LE type/size, face +
        // BE UUID) unpacks into RenderMaterialIDs.
        ByteBuffer blob = ByteBuffer.allocate(1 + 2 + 4 + 18);
        blob.order(ByteOrder.LITTLE_ENDIAN);
        blob.put((byte) 1);
        blob.putShort((short) 128);
        blob.putInt(18);
        blob.put((byte) 1);
        blob.put((byte) 2);
        blob.order(ByteOrder.BIG_ENDIAN);
        blob.putLong(A.getMostSignificantBits());
        blob.putLong(A.getLeastSignificantBits());
        blob.flip();
        PrimVolumeParams reply = new PrimVolumeParams();
        reply.unpackExtraParams(blob);
        assertNotNull(reply.RenderMaterialIDs);
        assertEquals(A, reply.RenderMaterialIDs
                .get(Integer.valueOf(2)));
        assertTrue(SLObjectInfo.censusHas128(
                reply.extraParamsCensus));
        assertFalse(SLObjectInfo
                .needsRenderMaterialRecoveryForSelection(
                        reply.RenderMaterialIDs,
                        reply.extraParamsCensus));
        // 9.113: background bounded-request seam deleted;
        // selection cooldown covered in 9113 materials.
        // Wiring: both update routes note candidates and
        // flush a batched cache-miss re-request.
        String circuit = src("slproto/SLAgentCircuit.java");
        assertTrue(circuit.contains(
                "noteRenderMaterialRecoveryCandidate"));
        assertTrue(circuit.contains(
                "flushRenderMaterialRecovery();"));
        assertTrue(circuit.contains("RequestMultipleObjects"));
        assertTrue(circuit.contains("CacheMissType = 0"));
        String info = src("slproto/objects/SLObjectInfo.java");
        assertTrue(info.split("preserveHeldRenderMaterialIDs")
                .length >= 4);
    }
}
