import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;
import com.lumiyaviewer.lumiya.render.avatar.AvatarDistancePolicy;
import com.lumiyaviewer.lumiya.render.spatial.SpatialObjectIndex;
import com.lumiyaviewer.lumiya.res.textures.TextureCache;
import com.lumiyaviewer.lumiya.ui.render.AdaptiveGraphics;
import java.nio.file.Files;
import java.nio.file.Paths;

/* BUILD 9.122 seams: Firestorm-parity avatar
 * impostors + all-FPS round (spatial rebuild rate,
 * GC/native, cache churn). Moore crowd: 17 avatars
 * all full within 16.3 m, 3.04M complexity vs 900k
 * budget, Adaptive floored, 5.5 FPS -- the 20 m
 * no-naked fence disabled degradation where crowds
 * hurt. Firestorm: RenderAvatarMaxNonImpostors
 * default 12, pixel-area rank, self rank 1, resort
 * ~1 Hz, overflow = clothed impostor refreshed
 * 32/48/64 frames by rank band, complexity cap
 * unlimited, no aggregate budget. Rig only. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, manifest = Config.NONE)
public class Build9122SeamsTest {
    private static final String J =
        "../app/src/main/java/com/lumiyaviewer/lumiya/";
    private static String src(String p) throws Exception {
        return new String(Files.readAllBytes(
            Paths.get(J + p)), "UTF-8");
    }
    private static void pin(String p, String needle)
            throws Exception {
        assertTrue(p + " missing: " + needle,
                src(p).contains(needle));
    }

    private static AvatarDistancePolicy.Result assign(
            int n, int cap, boolean impostors,
            int pickedIdx, float distM) {
        boolean[] self = new boolean[n];
        boolean[] picked = new boolean[n];
        boolean[] wasFull = new boolean[n];
        float[] dist = new float[n];
        double[] area = new double[n];
        long[] cx = new long[n];
        self[0] = true;
        if (pickedIdx >= 0) picked[pickedIdx] = true;
        for (int i = 0; i < n; i++) {
            dist[i] = distM;
            area[i] = 10000.0 - i * 100.0;
            cx[i] = 200000L;
        }
        area[0] = 1.0;
        if (pickedIdx >= 0) area[pickedIdx] = 1.0;
        return AvatarDistancePolicy.assignTiers(
                self, picked, wasFull, dist, area, area,
                cx, cap, impostors, true, 900000L);
    }

    @Test public void mooreCrowdCap12() {
        AvatarDistancePolicy.Result r =
                assign(17, 12, true, -1, 10.0f);
        assertEquals(12, r.fullCount);
        assertEquals(5, r.impostorCount);
        assertEquals(0, r.simplifiedCount);
        assertEquals(0, r.namesOnlyCount);
        assertEquals(AvatarDistancePolicy.TIER_FULL,
                r.tiers[0]);
        assertEquals(1, r.ranks[0]);
        for (int i = 0; i < 17; i++) {
            assertTrue("never naked near",
                    r.tiers[i] != AvatarDistancePolicy
                            .TIER_SIMPLIFIED);
        }
    }

    @Test public void adaptiveFlooredCap3() {
        assertEquals(12,
                AdaptiveGraphics.avatarLimitFor(12, 0));
        assertEquals(3,
                AdaptiveGraphics.avatarLimitFor(12, 4));
        AvatarDistancePolicy.Result r =
                assign(17, 3, true, -1, 10.0f);
        assertEquals(3, r.fullCount);
        assertEquals(14, r.impostorCount);
        assertEquals(AvatarDistancePolicy.TIER_FULL,
                r.tiers[0]);
    }

    @Test public void pickedProtectedFull() {
        AvatarDistancePolicy.Result r =
                assign(17, 3, true, 16, 10.0f);
        assertEquals(AvatarDistancePolicy.TIER_FULL,
                r.tiers[16]);
        assertEquals(2, r.ranks[16]);
        assertEquals(3, r.fullCount);
    }

    @Test public void pixelAreaOrder() {
        AvatarDistancePolicy.Result r =
                assign(17, 12, true, -1, 10.0f);
        /* area descends with index (self tiny but
         * rank 1); full set = self + idx 1..11. */
        for (int i = 1; i <= 11; i++) {
            assertEquals(AvatarDistancePolicy.TIER_FULL,
                    r.tiers[i]);
        }
        for (int i = 12; i < 17; i++) {
            assertEquals(
                    AvatarDistancePolicy.TIER_IMPOSTOR,
                    r.tiers[i]);
        }
    }

    @Test public void complexityNeverDemotes() {
        AvatarDistancePolicy.Result r =
                assign(17, 12, true, -1, 10.0f);
        assertEquals(0, r.budgetDemotedCount);
        for (boolean d : r.budgetDemoted) {
            assertFalse(d);
        }
        assertTrue(r.fullComplexitySum > 900000L);
    }

    @Test public void impostorsOffNearFullFarSimplified() {
        AvatarDistancePolicy.Result near =
                assign(17, 12, false, -1, 10.0f);
        assertEquals(17, near.fullCount);
        assertEquals(0, near.simplifiedCount);
        AvatarDistancePolicy.Result far =
                assign(17, 12, false, -1, 60.0f);
        assertEquals(12, far.fullCount);
        assertEquals(5, far.simplifiedCount);
        assertEquals(0, far.impostorCount);
    }

    @Test public void impostorExtraCapThenNamesOnly() {
        AvatarDistancePolicy.Result r =
                assign(80, 12, true, -1, 10.0f);
        assertEquals(12, r.fullCount);
        assertEquals(AvatarDistancePolicy
                .IMPOSTOR_EXTRA_CAP, r.impostorCount);
        assertEquals(80 - 12 - AvatarDistancePolicy
                .IMPOSTOR_EXTRA_CAP, r.namesOnlyCount);
    }

    @Test public void scratchTailNeverRanks() {
        boolean[] self = {true, false, false, true};
        boolean[] picked = new boolean[4];
        boolean[] wasFull = new boolean[4];
        float[] dist = {5, 5, 5, 5};
        double[] area = {1, 900, 800, 99999};
        long[] cx = new long[4];
        AvatarDistancePolicy.Result r =
                AvatarDistancePolicy.assignTiers(
                        self, picked, wasFull, dist,
                        area, area, cx, 12, true, true,
                        900000L, 3);
        assertEquals(3, r.tiers.length);
        assertEquals(3, r.fullCount);
    }

    @Test public void refreshBands() {
        assertEquals(32, AvatarDistancePolicy
                .impostorRefreshPeriodFrames(13, 12));
        assertEquals(32, AvatarDistancePolicy
                .impostorRefreshPeriodFrames(36, 12));
        assertEquals(48, AvatarDistancePolicy
                .impostorRefreshPeriodFrames(37, 12));
        assertEquals(48, AvatarDistancePolicy
                .impostorRefreshPeriodFrames(48, 12));
        assertEquals(64, AvatarDistancePolicy
                .impostorRefreshPeriodFrames(49, 12));
        assertTrue(AvatarDistancePolicy
                .impostorRefreshDue(100, -1, 13, 12, 0));
        assertFalse(AvatarDistancePolicy
                .impostorRefreshDue(110, 100, 13, 12, 0));
        assertTrue(AvatarDistancePolicy
                .impostorRefreshDue(200, 100, 13, 12, 0));
        assertEquals("impostor", AvatarDistancePolicy
                .tierName(AvatarDistancePolicy
                        .TIER_IMPOSTOR));
        assertEquals(12, AvatarDistancePolicy
                .DEFAULT_NON_IMPOSTORS);
    }

    @Test public void impostorNotNakedWiring()
            throws Exception {
        String da = "render/avatar/DrawableAvatar.java";
        pin(da, "isImpostorTier()");
        pin(da, "captureImpostor");
        pin(da, "AvatarDistancePolicy.TIER_FULL");
        pin(da, "impostorFallbacks++");
        pin(da, "shadowCasterPass");
        pin(da, "GL_FRAMEBUFFER_BINDING");
        String s = src(da);
        int draw = s.indexOf("public final void Draw(");
        int imp = s.indexOf("drawImpostor(renderContext)",
                draw);
        assertTrue(imp > draw);
        /* Capture draws full parts (linksets), never
         * the simplified branch. */
        int cap = s.indexOf("private boolean captureImpostor");
        assertTrue(s.indexOf("drawParts(rc)", cap) > cap);
        pin("render/spatial/DrawListAvatarEntry.java",
                "setDistanceCap");
        pin("ui/render/RenderSettings.java",
                "\"avatarCountLimit\", \"12\"");
    }

    @Test public void spatialSuppression() {
        float[] box = {0, 0, 0, 1, 1, 2};
        float[] moved2 = {2, 0, 0, 3, 1, 2};
        float[] moved9 = {9, 0, 0, 10, 1, 2};
        assertTrue(SpatialObjectIndex.visibleMovedNoOp(
                true, box, moved2, 7, 7, true, true,
                true, true));
        assertFalse("culled never suppresses",
                SpatialObjectIndex.visibleMovedNoOp(
                        true, box, moved2, 7, 7, true,
                        true, true, false));
        assertFalse("flag flip",
                SpatialObjectIndex.visibleMovedNoOp(
                        true, box, moved2, 7, 8, true,
                        true, true, true));
        assertFalse("beyond slop",
                SpatialObjectIndex.visibleMovedNoOp(
                        true, box, moved9, 7, 7, true,
                        true, true, true));
        assertFalse("node change",
                SpatialObjectIndex.visibleMovedNoOp(
                        true, box, moved2, 7, 7, false,
                        true, true, true));
        assertEquals(100L, SpatialObjectIndex
                .REBUILD_OBJECT_MIN_INTERVAL_MS);
        assertFalse(SpatialObjectIndex.rebuildDue(
                1050, 1000, false, 0));
        assertTrue(SpatialObjectIndex.rebuildDue(
                1100, 1000, false, 0));
        assertTrue(SpatialObjectIndex.rebuildDue(
                1050, 1000, false, 1));
        assertTrue(SpatialObjectIndex.rebuildDue(
                1001, 1000, true, 0));
    }

    @Test public void cacheChurnBounds() {
        long cap = 1610612736L;
        assertTrue(TextureCache.aboveEvictTarget(
                (long) (cap * 0.98), cap));
        assertFalse(TextureCache.aboveEvictTarget(
                (long) (cap * 0.80), cap));
        assertFalse(TextureCache.aboveEvictTarget(
                100, 0));
        assertEquals(20_000L, TextureCache
                .evictMinIntervalMs(true, cap, cap));
        assertEquals(30_000L, TextureCache
                .evictMinIntervalMs(false, cap, cap));
        assertEquals(0L, TextureCache
                .evictMinIntervalMs(true,
                        cap + 64L * 1024 * 1024, cap));
    }

    @Test public void cacheWiring() throws Exception {
        pin("res/textures/TextureCache.java",
                "96L * 1024L * 1024L");
        pin("res/textures/TextureCache.java",
                "derivedGatePressure()");
        pin("render/glres/textures/GLLoadedTexture.java",
                "derivedGatePressure()");
    }

    @Test public void nativeFloor() throws Exception {
        pin("GlobalOptions.java",
                "TEXTURE_MEMORY_FLOOR_MB = 384");
        pin("GlobalOptions.java",
                "\"texture_memory_limit\", \"1024\"");
    }

    @Test public void thermalNeverShedsMeshMaterials() {
        /* Thermal alone grades; extras ride FPS level
         * (9.120 shape, pinned here for 9.122). */
        assertEquals(4, AdaptiveGraphics.effectiveLevel(
                0, 4, false, true));
        assertEquals(0, AdaptiveGraphics.effectiveLevel(
                0, 4, false, false));
        assertEquals(2, AdaptiveGraphics.effectiveLevel(
                2, 4, true, false));
        assertEquals(4, AdaptiveGraphics.effectiveLevel(
                2, 4, true, true));
    }

    @Test public void settingsXml() throws Exception {
        String xml = new String(Files.readAllBytes(
                Paths.get("../app/src/main/res/xml/"
                        + "preferences_3d_perf.xml")),
                "UTF-8");
        assertTrue(xml.contains("Avatar impostors"));
        assertTrue(xml.contains(
                "android:key=\"avatarCountLimit\""));
        assertTrue(xml.contains("android:defaultValue=\"12\""));
        assertFalse(xml.contains("gl_avatar_complexity"));
        assertTrue(xml.contains(
                "android:key=\"gl_thermal_floor\""));
        assertTrue(xml.contains(
                "android:key=\"gl_materials\""));
    }
}
