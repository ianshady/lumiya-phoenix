import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;
import com.lumiyaviewer.lumiya.render.FrameStats;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDArray;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDBinary;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDMap;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode;
import com.lumiyaviewer.lumiya.slproto.prims.SLMaterialStore;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

/* BUILD 9.114 perf seams (lane C: degradation + dev
 * scan thermal/frame). FrameStats bucket/percentile/
 * fps seams + ring summary; legacy material listener
 * census no longer grows for resolved IDs and clears
 * on resolve-notify while failure notify retains;
 * reset/kill unregister wiring; dev scan thermal +
 * frame fields present (source pins, dev tree). */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, manifest = Config.NONE)
public class Build9114PerfSeamsTest {
    private static String src(String p) throws Exception {
        return new String(Files.readAllBytes(Paths.get(
            "../app/src/main/java/com/lumiyaviewer/lumiya/"
            + p)), "UTF-8");
    }
    private static String devSrc(String p) throws Exception {
        return new String(Files.readAllBytes(Paths.get(
            "../../lumiya-dev9104-line/app/src/main/java/"
            + "com/lumiyaviewer/lumiya/" + p)), "UTF-8");
    }

    @Test public void frameStatsSeams() {
        assertEquals(0, FrameStats.bucketIndex(-5L));
        assertEquals(0, FrameStats.bucketIndex(0L));
        assertEquals(0, FrameStats.bucketIndex(299999L));
        assertEquals(1, FrameStats.bucketIndex(300000L));
        assertEquals(47, FrameStats.bucketIndex(
                47L * 300000L));
        /* 48 = overflow bucket (240m+). */
        assertEquals(48, FrameStats.bucketIndex(
                48L * 300000L));
        assertEquals(48, FrameStats.bucketIndex(
                10000L * 300000L));
        int[] sorted = {10000, 20000, 30000, 40000};
        assertEquals(20000,
                FrameStats.percentileUs(sorted, 4, 50));
        assertEquals(40000,
                FrameStats.percentileUs(sorted, 4, 95));
        assertEquals(0, FrameStats.percentileUs(sorted, 0, 95));
        assertEquals(30.0f,
                FrameStats.fpsFromAvgIntervalUs(33333.0),
                0.1f);
        assertEquals(0.0f,
                FrameStats.fpsFromAvgIntervalUs(0.0), 0.0f);
    }

    @Test public void frameStatsRingSummary() {
        FrameStats fs = FrameStats.INSTANCE;
        long base = 1000000000L;
        /* 30 frames, 33.333ms interval, 10ms render,
         * 5ms pace wait. */
        for (int i = 0; i < 30; i++) {
            long pace = base + i * 33333000L;
            fs.paceStart(pace);
            fs.renderStart(pace + 5000000L);
            fs.frameEnd(pace + 15000000L, 120, 3, 1, 40);
        }
        StringBuilder sb = new StringBuilder();
        fs.appendSummary(sb);
        String s = sb.toString();
        assertTrue(s, s.contains("frameStats sessionUptimeMs="));
        assertTrue(s, s.contains("totalFrames=30"));
        assertTrue(s, s.contains(
                "lastDrawList objects=120 avatars=3"
                + " stubs=1 terrain=40"));
        assertTrue(s, s.contains("fpsAvg=30.0"));
        assertTrue(s, s.contains("renderMs avg=10.00"));
        assertTrue(s, s.contains("paceWaitMs avg=5.00"));
        /* interval 33.33 - render 10 - pace 5 = 18.33 */
        assertTrue(s, s.contains("waitOutsideMs avg=18.33"));
        assertTrue(s, s.contains("frameBucket 0-5m frames=30"));
    }

    private static LLSDNode envelope(Object... idMat)
            throws Exception {
        LLSDArray array = new LLSDArray();
        for (int i = 0; i < idMat.length; i += 2) {
            LLSDMap entry = new LLSDMap(
                new LLSDMap.LLSDMapEntry[]{
                    new LLSDMap.LLSDMapEntry("ID",
                        new LLSDBinary(SLMaterialStore
                            .uuidBytes((UUID) idMat[i]))),
                    new LLSDMap.LLSDMapEntry("Material",
                        (LLSDNode) idMat[i + 1])});
            array.add(entry);
        }
        ByteArrayOutputStream raw =
            new ByteArrayOutputStream();
        DataOutputStream dos = new DataOutputStream(raw);
        array.toBinary(dos); dos.flush();
        return new LLSDMap(new LLSDMap.LLSDMapEntry[]{
            new LLSDMap.LLSDMapEntry("Zipped",
                new LLSDBinary(SLMaterialStore.zip(
                    raw.toByteArray())))});
    }

    private static void awaitResolved(SLMaterialStore store,
            UUID id, long timeoutMs) throws Exception {
        long deadline =
            System.currentTimeMillis() + timeoutMs;
        while (System.currentTimeMillis() < deadline) {
            if (store.isResolved(id)) return;
            Thread.sleep(25);
        }
        fail("never resolved: " + store.stateSummary());
    }

    /* Convicted growth: registering for an already-
     * resolved legacy material added a permanent
     * listener ref, and resolve-notify kept refs.
     * Now: resolve clears, re-register adds none. */
    @Test public void legacyResolvedListenersDoNotAccumulate()
            throws Exception {
        SLMaterialStore store = SLMaterialStore.INSTANCE;
        UUID a = UUID.randomUUID();
        store.installForTest((url, req) -> envelope(
            a, new LLSDMap(new LLSDMap.LLSDMapEntry[0])));
        store.postThrottleMsForTest(0L);
        store.coalesceWindowMsForTest(0L);
        AtomicInteger notified = new AtomicInteger();
        SLMaterialStore.MaterialListener l1 =
            () -> notified.incrementAndGet();
        store.registerObject(l1, Arrays.asList(a));
        awaitResolved(store, a, 6000);
        /* Notify may land just after resolved flips. */
        long deadline = System.currentTimeMillis() + 6000;
        while (notified.get() == 0
                && System.currentTimeMillis() < deadline) {
            Thread.sleep(25);
        }
        assertEquals(1, notified.get());
        assertEquals("resolve-notify clears refs", 0,
                store.liveListenerCountFor(a));
        /* Re-registering (new objects, same material)
         * must not grow the census again. */
        for (int i = 0; i < 50; i++) {
            SLMaterialStore.MaterialListener l = () -> {};
            store.registerAddedObject(l, Arrays.asList(a));
            store.registerObject(l, Arrays.asList(a));
        }
        assertEquals(0, store.liveListenerCountFor(a));
        String s = store.stateSummary();
        assertTrue(s, s.contains("liveListeners=0"));
        store.installForTest(null);
    }

    /* Failure notify retains refs so the TTL re-ask
     * resolve can still notify. */
    @Test public void legacyFailureRetainsListeners()
            throws Exception {
        SLMaterialStore store = SLMaterialStore.INSTANCE;
        UUID unknown = UUID.randomUUID();
        store.installForTest((url, req) -> envelope());
        store.postThrottleMsForTest(0L);
        store.coalesceWindowMsForTest(0L);
        AtomicInteger notified = new AtomicInteger();
        SLMaterialStore.MaterialListener listener =
            () -> notified.incrementAndGet();
        store.registerObject(listener,
            Arrays.asList(unknown));
        long deadline = System.currentTimeMillis() + 6000;
        while (notified.get() == 0
                && System.currentTimeMillis() < deadline) {
            Thread.sleep(25);
        }
        assertEquals(1, notified.get());
        assertEquals(1,
                store.liveListenerCountFor(unknown));
        store.installForTest(null);
    }

    @Test public void wiringPins() throws Exception {
        String parcel = src("slproto/SLParcelInfo.java");
        /* reset + kill both drop both stores' refs. */
        assertTrue(parcel.contains(
                "sLObjectInfo.unregisterLegacyMaterials();"));
        assertTrue(parcel.contains(
                "sLObjectInfo.unregisterGLTFMaterials();"));
        assertTrue(parcel.contains(
                "obj.unregisterGLTFMaterials();"));
        String renderer = src("render/WorldViewRenderer.java");
        assertTrue(renderer.contains(
                "FrameStats.INSTANCE.paceStart(nowNs);"));
        assertTrue(renderer.contains(
                "FrameStats.INSTANCE.renderStart("));
        assertTrue(renderer.contains(
                "FrameStats.INSTANCE.frameEnd("));
        String spatial = src(
                "render/spatial/SpatialObjectIndex.java");
        assertTrue(spatial.contains("drawListRebuilds++"));
        assertTrue(spatial.contains("treeWalks++"));
        assertTrue(spatial.contains("objectsUpdateRuns++"));
        assertTrue(spatial.contains("terrainUpdateRuns++"));
        String gltf = src("slproto/prims/GLTFMaterialStore.java");
        assertTrue(gltf.contains(
                "notifyListeners(assetID, true);"));
    }

    @Test public void devScanThermalFramePins()
            throws Exception {
        String dev = devSrc("ui/render/DevScan.java");
        assertTrue(dev.contains("getCurrentThermalStatus()"));
        assertTrue(dev.contains("getThermalHeadroom(0)"));
        assertTrue(dev.contains("EXTRA_TEMPERATURE"));
        assertTrue(dev.contains("thermalStatus="));
        assertTrue(dev.contains("battery tempC="));
        assertTrue(dev.contains("FrameStats.INSTANCE"));
        assertTrue(dev.contains("spatialTasks drawListRebuilds="));
        assertTrue(dev.contains("art.gc.gc-count"));
        assertTrue(dev.contains("processUptimeMs="));
        assertTrue(dev.contains(
                "appendPerformance(b, appContext);"));
    }
}
