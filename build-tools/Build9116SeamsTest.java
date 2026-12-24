import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;
import com.lumiyaviewer.lumiya.res.executors.StartingExecutor;
import com.lumiyaviewer.lumiya.res.textures.TextureCache;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectInfo;
import com.lumiyaviewer.lumiya.slproto.prims.GLTFMaterialStore;
import com.lumiyaviewer.lumiya.res.textures.TextureCompressedCache;
import com.lumiyaviewer.lumiya.ui.render.AdaptiveGraphics;
import com.lumiyaviewer.lumiya.render.spatial.SpatialObjectIndex;
import java.nio.file.Files;
import java.nio.file.Paths;

/* BUILD 9.116 seams (countertop red + decode backlog +
 * glTF re-exhaustion, from the 9.115-dev scans):
 * - Empty-but-present 128 + shiny + no legacy material
 *   + Materials on: tint desaturated to max channel,
 *   alpha exact. Countertop fixture stored 0x00d4d480
 *   actual (127,43,43,255) -> (127,127,127,255).
 *   Absent 128 / legacy material / shiny 0 / Materials
 *   off keep the authored tint.
 * - Decode: threads cores/2 cap 4; low phase skipped
 *   under deep backlog only with HQ on; aged unseen
 *   work bypass-eligible at effective priority 3;
 *   raw-hit loads queue on their own gate.
 * - glTF bounded clear: interval doubles per re-ask
 *   cycle, clear buys one probe attempt.
 * Rig only; countertop/cabinets not claimed fixed. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, manifest = Config.NONE)
public class Build9116SeamsTest {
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

    @Test public void countertopTintNeutralised() {
        // 9.115-dev countertop: stored 0xd4d480.
        assertEquals(0x00808080,
            SLObjectInfo.empty128FallbackTintRGBA(0x00d4d480));
        // Second cabinet prim: stored 0xd3d37f,
        // actual (128,44,44) -> (128,128,128).
        assertEquals(0x007f7f7f,
            SLObjectInfo.empty128FallbackTintRGBA(0x00d3d37f));
        // White and already-neutral are identity.
        assertEquals(0, SLObjectInfo
            .empty128FallbackTintRGBA(0));
        assertEquals(0x00808080, SLObjectInfo
            .empty128FallbackTintRGBA(0x00808080));
        // Alpha byte exact, incl. authored-hidden
        // (stored alpha 255 = actual 0) and partial.
        assertEquals(0xff808080, SLObjectInfo
            .empty128FallbackTintRGBA(0xffd4d480));
        assertEquals(0x40808080, SLObjectInfo
            .empty128FallbackTintRGBA(0x40d4d480));
        // Blue-dominant desaturates to blue's value,
        // no channel swap: actual (43,43,127) stored
        // low=R: r-inv d4, g-inv d4, b-inv 80.
        assertEquals(0x00808080, SLObjectInfo
            .empty128FallbackTintRGBA(0x0080d4d4));
    }

    @Test public void empty128GateTable() {
        assertTrue(SLObjectInfo.empty128FallbackFace(
            true, 1, false, true));
        assertTrue(SLObjectInfo.empty128FallbackFace(
            true, 3, false, true));
        // Absent 128: authored legacy colour stands.
        assertFalse(SLObjectInfo.empty128FallbackFace(
            false, 1, false, true));
        // Legacy material present: its fallback stands.
        assertFalse(SLObjectInfo.empty128FallbackFace(
            true, 1, true, true));
        // Shiny 0: no material intent signal.
        assertFalse(SLObjectInfo.empty128FallbackFace(
            true, 0, false, true));
        // Materials off: raw TE exactly.
        assertFalse(SLObjectInfo.empty128FallbackFace(
            true, 1, false, false));
    }

    @Test public void empty128Wiring() throws Exception {
        pin("slproto/objects/SLObjectInfo.java",
            "withEmpty128Fallback(raw,");
        pin("slproto/objects/SLObjectInfo.java",
            "empty128FallbackTintRGBA(stored)");
    }

    @Test public void decodeThreadsAndLowSkip() {
        assertEquals(4, TextureCache.decodeThreadsForCores(8));
        assertEquals(3, TextureCache.decodeThreadsForCores(6));
        assertEquals(2, TextureCache.decodeThreadsForCores(4));
        assertEquals(2, TextureCache.decodeThreadsForCores(1));
        assertEquals(4, TextureCache.decodeThreadsForCores(16));
        // Shallow queue: progressive low phase kept.
        assertFalse(TextureCache.shouldSkipLowPhase(
            true, 1024, 0));
        assertFalse(TextureCache.shouldSkipLowPhase(
            true, 1024,
            TextureCache.LOW_PHASE_SKIP_BACKLOG));
        // Deep backlog + HQ: decode once.
        assertTrue(TextureCache.shouldSkipLowPhase(
            true, 1024,
            TextureCache.LOW_PHASE_SKIP_BACKLOG + 1));
        assertTrue(TextureCache.shouldSkipLowPhase(
            true, 1024, 641));
        // HQ off never skips, however deep.
        assertFalse(TextureCache.shouldSkipLowPhase(
            false, 1024, 641));
        // Small-cap rule unchanged.
        assertTrue(TextureCache.shouldSkipLowPhase(
            true, 256, 0));
    }

    @Test public void agedBypass() {
        // Fresh unseen/close cannot bypass a full gate.
        assertFalse(StartingExecutor.bypassEligible(7, 0));
        assertFalse(StartingExecutor.bypassEligible(4, 0));
        // Selected always can.
        assertTrue(StartingExecutor.bypassEligible(3, 0));
        // Aged unseen (180 s) reaches effective 3.
        assertTrue(StartingExecutor.bypassEligible(
            7, 180_000L));
        assertTrue(StartingExecutor.bypassEligible(
            7, 191_000L));
        // Sculpt/baked untouched by aging.
        assertTrue(StartingExecutor.bypassEligible(
            1, 600_000L));
        assertEquals(3, StartingExecutor
            .effectivePriority(7, 600_000L));
    }

    @Test public void rawGateWiring() throws Exception {
        pin("res/textures/TextureCache.java",
            "rawLoadExecutor");
        pin("res/textures/TextureCache.java",
            "this.admittedGate =\n"
            + "                            this.this$0.getRawLoadExecutor()");
        pin("res/textures/TextureCache.java",
            "StartingExecutor phaseGate = this.admittedGate");
        pin("res/textures/TextureCache.java",
            "this.rawLoadExecutor.pause()");
        pin("res/textures/TextureCache.java",
            "rawGateWaiting=");
    }

    @Test public void gltfBoundedClearProbe() {
        // First cycle: 15 s bound unchanged.
        assertEquals(15_000L,
            GLTFMaterialStore.selectionClearMinMs(0));
        assertEquals(30_000L,
            GLTFMaterialStore.selectionClearMinMs(1));
        assertEquals(240_000L,
            GLTFMaterialStore.selectionClearMinMs(4));
        assertEquals(240_000L,
            GLTFMaterialStore.selectionClearMinMs(9));
        long t0 = 1_000_000L;
        assertTrue(GLTFMaterialStore
            .selectionClearAllowed(0L, t0, 3));
        assertFalse(GLTFMaterialStore
            .selectionClearAllowed(t0, t0 + 15_000L, 2));
        assertTrue(GLTFMaterialStore
            .selectionClearAllowed(t0, t0 + 60_000L, 2));
        // One probe: seeded retries at the cap, so the
        // next failure is terminal, not a fresh cycle.
        assertEquals(5,
            GLTFMaterialStore.retriesAfterBoundedClear());
    }

    @Test public void thermalFloorTable() {
        // Serena shape: severe status sheds hard even
        // with Adaptive off; unknown fails open.
        assertEquals(3, AdaptiveGraphics
            .thermalFloorFor(3, Float.NaN));
        assertEquals(4, AdaptiveGraphics
            .thermalFloorFor(4, Float.NaN));
        assertEquals(4, AdaptiveGraphics
            .thermalFloorFor(6, 0.5f));
        assertEquals(1, AdaptiveGraphics
            .thermalFloorFor(2, 0.5f));
        /* 9.117 intentional: moderate floors at 1
         * without FPS corroboration. */
        assertEquals(1, AdaptiveGraphics
            .thermalFloorFor(2, 0.92f));
        assertEquals(0, AdaptiveGraphics
            .thermalFloorFor(1, 0.5f));
        assertEquals(0, AdaptiveGraphics
            .thermalFloorFor(1, 0.97f));
        assertEquals(0, AdaptiveGraphics
            .thermalFloorFor(0, Float.NaN));
        assertEquals(0, AdaptiveGraphics
            .thermalFloorFor(-1, Float.NaN));
        // 9.120 intentional: thermal is standalone
        // opt-in; the 3-arg seam defaults thermal
        // OFF, so Adaptive-off still reads 0 there.
        assertEquals(0, AdaptiveGraphics
            .effectiveLevel(0, 3, false));
        assertEquals(0, AdaptiveGraphics
            .effectiveLevel(4, 0, false));
        assertEquals(4, AdaptiveGraphics
            .effectiveLevel(4, 3, true));
        assertEquals(1, AdaptiveGraphics
            .effectiveLevel(1, 3, true));
        assertEquals(3, AdaptiveGraphics
            .effectiveLevel(1, 3, true, true));
        // Visible shed at 100%/1024, Serena settings:
        // floor 3 -> scale 60, texture 256, avatars
        // graded but never below the 3 minimum.
        assertEquals(60, AdaptiveGraphics
            .renderScaleFor(100, 3));
        assertEquals(256, AdaptiveGraphics
            .textureCapFor(1024, 3));
        assertTrue(AdaptiveGraphics
            .avatarLimitFor(10, 4) >= 3);
    }

    @Test public void thermalRecoveryHysteresis() {
        AdaptiveGraphics ag = new AdaptiveGraphics();
        long t = 1_000_000L;
        assertTrue(ag.sampleThermal(3, Float.NaN, t));
        assertEquals(3, ag.thermalFloor());
        // Cool samples inside dwell: no release.
        for (int i = 0; i < 5; i++) {
            assertFalse(ag.sampleThermal(0,
                Float.NaN, t + 1000L * (i + 1)));
        }
        assertEquals(3, ag.thermalFloor());
        // Sustained cool past dwell: one step down.
        boolean changed = false;
        for (int i = 0; i < 5; i++) {
            changed |= ag.sampleThermal(0, Float.NaN,
                t + 20_000L + 1000L * i);
        }
        assertTrue(changed);
        assertEquals(2, ag.thermalFloor());
        // Re-heat raises immediately, no dwell.
        assertTrue(ag.sampleThermal(4, Float.NaN,
            t + 30_000L));
        assertEquals(4, ag.thermalFloor());
    }

    @Test public void thermalBackpressureCaps() {
        assertEquals(4, TextureCache
            .thermalGateSlots(4, 0));
        assertEquals(4, TextureCache
            .thermalGateSlots(4, 2));
        assertEquals(2, TextureCache
            .thermalGateSlots(4, 3));
        assertEquals(1, TextureCache
            .thermalGateSlots(4, 4));
        assertEquals(1, TextureCache
            .thermalGateSlots(2, 3));
        // Fetch cap: thermal term only tightens.
        assertEquals(32, TextureCompressedCache /* 9.119 intentional: concurrency ceiling */
            .effectiveDownloadCap(128, 0, false, false, 0));
        assertEquals(8, TextureCompressedCache
            .effectiveDownloadCap(128, 0, false, false, 3));
        assertEquals(4, TextureCompressedCache
            .effectiveDownloadCap(128, 0, false, false, 4));
        // Latched squeeze (9.120 intentional: 16).
        assertEquals(16, TextureCompressedCache
            .effectiveDownloadCap(128, 0, true, false, 0));
        // Old 4-arg seam unchanged at thermal 0.
        assertEquals(16, TextureCompressedCache
            .effectiveDownloadCap(128, 0, false, true));
    }

    @Test public void thermalWiring() throws Exception {
        pin("ui/render/WorldViewActivity.java",
            "sampleThermal(thermalStatusNow()");
        pin("ui/render/WorldViewActivity.java",
            "setThermalShedLevel(thermalFloor)");
        pin("res/textures/TextureCache.java",
            "thermalGateSlots(");
        pin("res/textures/TextureCompressedCache.java",
            "TextureCache.thermalShedLevel()");
    }

    @Test public void admissionStallFloor() {
        // Sandness: parked must age-admit as a bounded
        // trickle, never zero-admitted forever, never
        // a flood.
        /* 9.118 intentional: aged >=60 s, 1/drain,
         * near buckets only (see Build9118 seams). */
        assertFalse(TextureCompressedCache.agedAdmit(
            59_999L, 0));
        assertTrue(TextureCompressedCache.agedAdmit(
            60_000L, 0));
        assertFalse(TextureCompressedCache.agedAdmit(
            600_000L, 1));
        // Latched denial shape that caused the stall
        // is unchanged for fresh entries; bypass and
        // close-under-ceiling still admit at once.
        long cap = 805_306_368L;
        assertFalse(TextureCompressedCache.admitFetch(
            true, cap + 64L*1024*1024, cap, false, 0,
            false));
        assertTrue(TextureCompressedCache.admitFetch(
            true, cap + 64L*1024*1024, cap, true, 2,
            false));
        assertTrue(TextureCompressedCache.admitFetch(
            true, cap + 16L*1024*1024, cap, false, 0,
            false));
    }

    @Test public void admissionWiring() throws Exception {
        pin("res/textures/TextureCompressedCache.java",
            "deferredAgedAdmittedTotal");
        pin("res/textures/TextureCache.java",
            "drainDeferredFetches()");
        pin("ui/render/WorldViewActivity.java",
            "drainDeferredFetches();");
    }

    @Test public void spatialRebuildCoalesce() {
        assertTrue(SpatialObjectIndex.rebuildDue(
            1000L, 0L, false));
        assertFalse(SpatialObjectIndex.rebuildDue(
            1030L, 1000L, false));
        assertTrue(SpatialObjectIndex.rebuildDue(
            1050L, 1000L, false));
        // Forced (watchdog/pick/limit) never throttled.
        assertTrue(SpatialObjectIndex.rebuildDue(
            1001L, 1000L, true));
    }

    @Test public void thermalAtLowSettings() {
        // Sandness 50%/256 severe: scale floors at 40,
        // texture already at 256 floor, draw grades;
        // decode/fetch shed carries the rest.
        assertEquals(40, AdaptiveGraphics
            .renderScaleFor(50, 3));
        assertEquals(256, AdaptiveGraphics
            .textureCapFor(256, 3));
        assertEquals(48, AdaptiveGraphics
            .drawDistanceFor(96, 3));
        assertEquals(2, TextureCache
            .thermalGateSlots(4, 3));
        assertEquals(8, TextureCompressedCache
            .effectiveDownloadCap(128, 0, false, false, 3));
    }

    @Test public void gltfClearWiring() throws Exception {
        pin("slproto/prims/GLTFMaterialStore.java",
            "retriesAfterBoundedClear()");
        pin("slproto/prims/GLTFMaterialStore.java",
            "reaskCycles.getOrDefault(id, 0)");
    }
}
