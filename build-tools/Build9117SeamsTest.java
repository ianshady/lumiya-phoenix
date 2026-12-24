import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;
import com.lumiyaviewer.lumiya.res.textures.TextureCache;
import com.lumiyaviewer.lumiya.res.textures.TextureCompressedCache;
import com.lumiyaviewer.lumiya.res.textures.TextureDiskCacheEvictor;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectInfo;
import com.lumiyaviewer.lumiya.ui.render.AdaptiveGraphics;
import java.nio.file.Files;
import java.nio.file.Paths;

/* BUILD 9.117 seams (scans _32/_33 on 9.116-dev):
 * - Counter base still red: prims arrive absent-128
 *   (census=[], RenderMaterialIDs=null), shiny=1, no
 *   legacy, tint red. Absent leg desaturates under
 *   guardrails (muted strongly chromatic, opaque,
 *   glow 0); vivid authored colour stands.
 * - Fetch/cache: aged trickle at 20 s (Sandness
 *   oldest 27 s, zero admits), download-cap floor 8
 *   (270 pending oldest 107 s behind cap 4), eviction
 *   above-target trigger + pending never forgotten,
 *   emergency floor 150 s past the 120 s touch gate
 *   (refetch-after-evict of the touched set).
 * - Thermal: opt-in Thermal protection toggle
 *   (default OFF), standalone since 9.120, never mesh/
 *   Materials; moderate status 2 floors at 1
 *   unless headroom+FPS corroborate (90 FPS shed
 *   to scale 40/Materials off in _33).
 * Rig only; nothing claimed fixed on device. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, manifest = Config.NONE)
public class Build9117SeamsTest {
    private static String src(String p) throws Exception {
        return new String(Files.readAllBytes(Paths.get(
            "../app/src/main/java/com/lumiyaviewer/lumiya/"
            + p)), "UTF-8");
    }
    private static void pin(String p, String needle)
            throws Exception {
        assertTrue(p + " missing: " + needle,
                src(p).contains(needle));
    }
    // Stored RGBA from actual channels (inverted).
    private static int stored(int r, int g, int b, int a) {
        return ((255 - a) << 24) | ((255 - b) << 16)
                | ((255 - g) << 8) | (255 - r);
    }

    @Test public void absent128CounterGate() {
        int counter = stored(127, 43, 43, 255);
        // Scan _33 actual: stored 0xd3d37f (128,44,44).
        assertTrue(SLObjectInfo.absent128FallbackFace(
            1, false, true, 0.0f, 0x00d3d37f));
        assertTrue(SLObjectInfo.absent128FallbackFace(
            1, false, true, 0.0f, counter));
        // Desaturation result is the 9.116 neutral.
        assertEquals(0x00808080, SLObjectInfo
            .empty128FallbackTintRGBA(counter));
        // Guardrails: legacy material, shiny 0,
        // Materials off, glow all stand authored.
        assertFalse(SLObjectInfo.absent128FallbackFace(
            1, true, true, 0.0f, counter));
        assertFalse(SLObjectInfo.absent128FallbackFace(
            0, false, true, 0.0f, counter));
        assertFalse(SLObjectInfo.absent128FallbackFace(
            1, false, false, 0.0f, counter));
        assertFalse(SLObjectInfo.absent128FallbackFace(
            1, false, true, 0.5f, counter));
        // Vivid authored red stands (max > 200).
        assertFalse(SLObjectInfo.absent128FallbackFace(
            1, false, true, 0.0f, stored(255, 0, 0, 255)));
        // Pale / weakly chromatic stands.
        assertFalse(SLObjectInfo.absent128FallbackFace(
            1, false, true, 0.0f,
            stored(200, 180, 180, 255)));
        assertFalse(SLObjectInfo.absent128FallbackFace(
            1, false, true, 0.0f,
            stored(150, 100, 100, 255)));
        // Translucent stands (alpha preserved cases
        // belong to the empty-128 leg only).
        assertFalse(SLObjectInfo.absent128FallbackFace(
            1, false, true, 0.0f, stored(127, 43, 43, 128)));
        // Muted olive/navy also gated -- the stated
        // tradeoff, pinned so it is never silent.
        assertTrue(SLObjectInfo.absent128FallbackFace(
            2, false, true, 0.0f, stored(43, 127, 43, 255)));
        assertTrue(SLObjectInfo.absent128FallbackFace(
            1, false, true, 0.0f, stored(43, 43, 127, 255)));
        // Empty-128 leg unchanged (no tint guardrail).
        assertTrue(SLObjectInfo.empty128FallbackFace(
            true, 1, false, true));
    }

    @Test public void absent128Wiring() throws Exception {
        pin("slproto/objects/SLObjectInfo.java",
            "withEmpty128Fallback(raw,\n                        map == null)");
        pin("slproto/objects/SLObjectInfo.java",
            "absent128FallbackFace(shiny,");
        pin("slproto/objects/SLObjectInfo.java",
            "face.getGlow(defaultFace)");
    }

    @Test public void agedTrickleEarlier() {
        /* 9.118 intentional: aged admission is now
         * near-only anti-deadlock (bucket0/1/selected,
         * 1/drain, >=60 s); the 20 s/4-per-drain
         * trickle was a turnstile for far/unseen. */
        assertFalse(TextureCompressedCache.agedAdmit(
            59_999L, 0));
        assertTrue(TextureCompressedCache.agedAdmit(
            60_000L, 0));
        assertFalse(TextureCompressedCache.agedAdmit(
            600_000L, 1));
    }

    @Test public void downloadCapFloor() {
        // 9.120 intentional: latched squeeze 16;
        // deep-decode floor stays 8.
        assertEquals(16, TextureCompressedCache
            .effectiveDownloadCap(128, 0, true, false, 0));
        assertEquals(8, TextureCompressedCache
            .effectiveDownloadCap(128, 200, false, false, 0));
        assertEquals(8, TextureCompressedCache
            .effectiveDownloadCap(128, 200, true, true, 3));
        // Pressure and mid-depth squeezes unchanged.
        assertEquals(16, TextureCompressedCache
            .effectiveDownloadCap(128, 0, false, true, 0));
        assertEquals(8, TextureCompressedCache
            .effectiveDownloadCap(128, 100, false, false, 0));
        assertEquals(16, TextureCompressedCache
            .effectiveDownloadCap(128, 40, false, false, 0));
        // Thermal critical still wins at 4 (heat).
        assertEquals(4, TextureCompressedCache
            .effectiveDownloadCap(128, 0, true, false, 4));
        // User cap below the floor is never raised.
        assertEquals(2, TextureCompressedCache
            .effectiveDownloadCap(2, 0, true, false, 0));
        assertEquals(32, TextureCompressedCache /* 9.119 intentional: concurrency ceiling */
            .effectiveDownloadCap(128, 0, false, false, 0));
    }

    @Test public void evictionTriggerAndFloor() {
        long cap = TextureDiskCacheEvictor.DEFAULT_CAP_BYTES;
        long target = (long) (cap
                * TextureDiskCacheEvictor.TARGET_FRACTION);
        assertFalse(TextureCache.evictAboveTarget(
            target, cap));
        assertTrue(TextureCache.evictAboveTarget(
            target + 1, cap));
        long last = 1_000_000L;
        // Above target + min interval: due even with
        // no force/byte trigger (the _32/_33 hole).
        assertTrue(TextureCache.evictTriggerDue(false,
            false, cap, cap, last + 30_000L, last)); // 9.122 floor 30s
        // Above target inside min interval: not due
        // (caller parks pending + schedules).
        assertFalse(TextureCache.evictTriggerDue(false,
            false, cap, cap, last + 5_000L, last));
        // Below target inside throttle: not due.
        assertFalse(TextureCache.evictTriggerDue(false,
            false, target - 1, cap, last + 30_000L, last));
        // Throttle elapsed / force / byte: due.
        assertTrue(TextureCache.evictTriggerDue(false,
            false, 0L, cap, last + 60_000L, last));
        assertTrue(TextureCache.evictTriggerDue(true,
            false, 0L, cap, last + 1L, last));
        assertTrue(TextureCache.evictTriggerDue(false,
            true, 0L, cap, last + 1L, last));
        // Emergency floor past the 120 s touch gate:
        // the touched working set is never pass-3
        // eligible mid-touch-cycle.
        assertEquals(150_000L,
            TextureDiskCacheEvictor.EMERGENCY_FLOOR_MS);
        assertTrue(TextureDiskCacheEvictor
            .EMERGENCY_FLOOR_MS > 120_000L);
        // Latched retry/eligibility clamps follow.
        assertEquals(160_000L, TextureCache
            .evictRetryDelayMs(last + 900_000L, last, true));
        assertEquals(last + 160_000L, TextureCache
            .evictEligibleAtMs(last + 900_000L, last, true));
        // Cap/emergency shape untouched.
        assertEquals(768L * 1024L * 1024L, cap);
        assertTrue(TextureDiskCacheEvictor
            .emergencyPass3Applies(cap + 1, cap, true));
    }

    @Test public void evictionWiring() throws Exception {
        pin("res/textures/TextureCache.java",
            "evictTriggerDue(force, byteTrigger,");
        pin("res/textures/TextureCache.java",
            "scheduleDiskEvictDelayed(\n                        Math.max(100L, waitMs))");
        pin("res/textures/TextureCompressedCache.java",
            "httpPoolActive=");
        pin("res/textures/TextureCompressedCache.java",
            "httpPoolQueued=");
    }

    @Test public void thermalModerateGentle() {
        // _33 shape: status 2, hot headroom, 90 FPS
        // healthy -> floor 1, not 2 (Materials stays
        // on at level 1; level 2 kills it).
        assertEquals(1, AdaptiveGraphics
            .thermalFloorFor(2, 0.92f, 1.5f));
        assertEquals(1, AdaptiveGraphics
            .thermalFloorFor(2, 0.99f, 1.5f));
        assertEquals(1, AdaptiveGraphics
            .thermalFloorFor(2, 0.99f, Float.NaN));
        // Corroborated distress still sheds to 2.
        assertEquals(2, AdaptiveGraphics
            .thermalFloorFor(2, 0.96f, 0.5f));
        assertEquals(1, AdaptiveGraphics
            .thermalFloorFor(2, 0.90f, 0.5f));
        // Light needs near-limit headroom + distress.
        assertEquals(0, AdaptiveGraphics
            .thermalFloorFor(1, 0.97f, 1.5f));
        assertEquals(1, AdaptiveGraphics
            .thermalFloorFor(1, 0.98f, 0.5f));
        assertEquals(0, AdaptiveGraphics
            .thermalFloorFor(1, 0.96f, 0.5f));
        // Severe/critical unchanged, FPS or not.
        assertEquals(3, AdaptiveGraphics
            .thermalFloorFor(3, Float.NaN, 1.5f));
        assertEquals(4, AdaptiveGraphics
            .thermalFloorFor(4, 0.5f, 1.5f));
        assertEquals(0, AdaptiveGraphics
            .thermalFloorFor(0, 0.99f, 0.1f));
        // Level-1 profile keeps scale/draw/avatars
        // gentle vs the _33 level-2 shed.
        assertEquals(85, AdaptiveGraphics
            .renderScaleFor(100, 1));
        assertTrue(AdaptiveGraphics
            .avatarLimitFor(16, 1) >= 12);
    }

    @Test public void thermalToggleStandalone() {
        // 9.120 intentional (supersedes 9.117
        // Adaptive-only): toggle default OFF; toggle
        // on engages standalone with Adaptive off,
        // toggle off never sheds.
        for (int floor = 0; floor <= 4; floor++) {
            assertEquals(floor, AdaptiveGraphics
                .effectiveLevel(0, floor, false, true));
            assertEquals(floor, AdaptiveGraphics
                .effectiveLevel(4, floor, false, true));
            assertEquals(0, AdaptiveGraphics
                .effectiveLevel(4, floor, false, false));
        }
        // Toggle off + Adaptive on: FPS level only.
        assertEquals(0, AdaptiveGraphics
            .effectiveLevel(0, 4, true, false));
        assertEquals(2, AdaptiveGraphics
            .effectiveLevel(2, 4, true, false));
        // Toggle on + Adaptive on: floor may raise.
        assertEquals(3, AdaptiveGraphics
            .effectiveLevel(0, 3, true, true));
        assertEquals(4, AdaptiveGraphics
            .effectiveLevel(4, 1, true, true));
        assertEquals(1, AdaptiveGraphics
            .effectiveLevel(0, 1, true, true));
        // 3-arg seam defaults thermal off.
        assertEquals(1, AdaptiveGraphics
            .effectiveLevel(1, 3, true));
    }

    @Test public void thermalToggleWiring()
            throws Exception {
        // Default OFF, device-global like Adaptive,
        // standalone since 9.120: no dependency on
        // the Adaptive toggle.
        String xml = new String(Files.readAllBytes(
            Paths.get("../app/src/main/res/xml/"
                + "preferences_3d_perf.xml")), "UTF-8");
        assertTrue(xml.contains(
            "android:title=\"Thermal protection\""));
        assertTrue(xml.contains(
            "android:key=\"gl_thermal_floor\""));
        assertFalse(xml.contains(
            "android:dependency=\"gl_adaptive_graphics\""));
        pin("ui/render/RenderSettings.java",
            "getBoolean(\"gl_thermal_floor\", false)");
        pin("ui/render/WorldViewActivity.java",
            "boolean thermalActive = rs.thermalFloorEnabled;");
        pin("ui/render/WorldViewActivity.java",
            "adaptiveGraphics.clearThermalFloor()");
        // Thermal raise never drives GlobalOptions
        // extras (mesh/Materials): FPS level only.
        pin("ui/render/WorldViewActivity.java",
            "opts.applyAdaptiveLevel(fpsLevel)");
        assertFalse(src("ui/render/WorldViewActivity.java")
            .contains("opts.applyAdaptiveLevel(lvl)"));
    }

    @Test public void thermalRecoveryAndWiring()
            throws Exception {
        AdaptiveGraphics ag = new AdaptiveGraphics();
        long t = 2_000_000L;
        // Moderate healthy raises only to 1.
        assertTrue(ag.sampleThermal(2, 0.92f, 1.5f, t));
        assertEquals(1, ag.thermalFloor());
        // Severe raises immediately to 3.
        assertTrue(ag.sampleThermal(3, Float.NaN, 1.5f,
            t + 1000L));
        assertEquals(3, ag.thermalFloor());
        // Sustained cool past dwell steps down (exact
        // restore path: level returns toward 0).
        boolean changed = false;
        for (int i = 0; i < 5; i++) {
            changed |= ag.sampleThermal(0, Float.NaN,
                1.5f, t + 20_000L + 1000L * i);
        }
        assertTrue(changed);
        assertEquals(2, ag.thermalFloor());
        pin("ui/render/WorldViewActivity.java",
            "thermalFpsRatio, nowMs)");
        pin("ui/render/AdaptiveGraphics.java",
            "int base = adaptiveEnabled");
    }
}
