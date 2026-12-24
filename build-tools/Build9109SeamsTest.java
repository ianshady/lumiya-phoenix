import static org.junit.Assert.*;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import java.io.*;
import java.lang.reflect.Field;
import java.nio.file.*;
import java.util.*;
import com.lumiyaviewer.lumiya.render.avatar.DrawableAttachments;
import com.lumiyaviewer.lumiya.render.drawable.DrawableFaceTexture;
import com.lumiyaviewer.lumiya.render.glres.textures.GLLoadedTexture;
import com.lumiyaviewer.lumiya.render.spatial.DrawList;
import com.lumiyaviewer.lumiya.render.tex.DrawableTextureParams;
import com.lumiyaviewer.lumiya.render.tex.TextureClass;
import com.lumiyaviewer.lumiya.res.textures.TextureCache;
import com.lumiyaviewer.lumiya.res.textures.TextureDiskCacheEvictor;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDArray;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDBinary;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDMap;
import com.lumiyaviewer.lumiya.slproto.prims.SLMaterialStore;

/* BUILD 9.109 seams: alpha holder continuity + rigged
 * pass-2 descending order + world alpha depth order,
 * cabinet PBR recovery queue/terminal, evictor pass-2
 * to-cap + age-banded jp2, legacy coalesce/backoff.
 * Rig only; device verdict pending. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, manifest = Config.NONE)
public class Build9109SeamsTest {
    private static String src(String p) throws Exception {
        return new String(Files.readAllBytes(Paths.get(
            "../app/src/main/java/com/lumiyaviewer/lumiya/"
            + p)), "UTF-8");
    }
    private static final UUID A =
        UUID.fromString("11111111-2222-3333-4444-555555555555");
    private static final UUID B =
        UUID.fromString("aaaaaaaa-bbbb-cccc-dddd-eeeeeeeeeeee");

    private static void setField(Object o, String name,
            Object v) throws Exception {
        Field f = o.getClass().getDeclaredField(name);
        f.setAccessible(true);
        f.set(o, v);
    }

    @Test public void holderContinuityClosesVanishWindow()
            throws Exception {
        DrawableFaceTexture oldH = new DrawableFaceTexture(
            DrawableTextureParams.INSTANCE.create(
                A, TextureClass.Prim));
        // Simulate a loaded known-alpha black layer.
        sun.misc.Unsafe unsafe = null;
        for (Field f : sun.misc.Unsafe.class
                .getDeclaredFields()) {
            if (f.getType() == sun.misc.Unsafe.class) {
                f.setAccessible(true);
                unsafe = (sun.misc.Unsafe) f.get(null);
            }
        }
        Object tex = unsafe.allocateInstance(
            GLLoadedTexture.class);
        setField(oldH, "loadedTexture", tex);
        setField(oldH, "everLoaded", true);
        setField(oldH, "hasAlphaLayer", true);
        setField(oldH, "alphaOpaque", false);
        setField(oldH, "verdictDimension", 256);

        DrawableFaceTexture fresh = new DrawableFaceTexture(
            DrawableTextureParams.INSTANCE.create(
                A, TextureClass.Prim));
        DrawableFaceTexture other = new DrawableFaceTexture(
            DrawableTextureParams.INSTANCE.create(
                B, TextureClass.Prim));
        int loaded = DrawableFaceTexture.transferHolders(
            Arrays.asList(oldH), Arrays.asList(fresh, other));
        assertEquals(1, loaded);
        assertTrue("equal params inherit loaded texture",
            fresh.isLoaded());
        assertFalse("inherited layer does not suppress",
            fresh.suppressPlaceholderDraw());
        assertTrue(fresh.getHasAlphaLayer());
        assertFalse("unequal params start cold",
            other.isLoaded());
        // Wiring pins.
        String obj = src("render/DrawableObject.java");
        assertTrue(obj.contains("inheritHoldersFrom"));
        String prim = src("render/drawable/DrawablePrim.java");
        assertTrue(prim.contains("DrawInner"));
        assertTrue(prim.contains("alphaPoolDepthWrite"));
    }

    @Test public void riggedPass2DescendingOrder() {
        assertArrayEquals(new int[]{3, 2, 1, 0},
            DrawableAttachments.riggedPass2Order(4));
        assertArrayEquals(new int[]{0},
            DrawableAttachments.riggedPass2Order(1));
        assertEquals(0,
            DrawableAttachments.riggedPass2Order(0).length);
    }

    @Test public void worldAlphaDepthOrder() {
        float[] dist = {100f, 1f, 50f, 50f, 9f};
        int[] passes = {2, 2, 2, 2, 1};
        // Farthest first; equal depth reverse list order;
        // non-alpha-flagged excluded.
        assertArrayEquals(new int[]{0, 3, 2, 1},
            DrawList.alphaOrderFromDistances(dist, passes));
        assertEquals(0, DrawList.alphaOrderFromDistances(
            new float[0], new int[0]).length);
    }

    @Test public void cabinetRecoveryQueueAndTerminal() {
        // 9.113: background drain deleted; selection cap 32.
        assertEquals(32, SLAgentCircuit.PBR_SELECTION_MAX_PRIMS);
        assertEquals("landed", SLAgentCircuit
            .pbrRecoveryStateName(SLAgentCircuit
                .pbrRecoveryStateAfterReply(true, true)));
        assertEquals("answered-no-128-terminal",
            SLAgentCircuit.pbrRecoveryStateName(
                SLAgentCircuit
                    .pbrRecoveryStateAfterReply(false, true)));
        assertEquals("awaiting-reply",
            SLAgentCircuit.pbrRecoveryStateName(
                SLAgentCircuit
                    .pbrRecoveryStateAfterReply(false, false)));
    }

    @Test public void cabinetRecoveryWiring() throws Exception {
        String c = src("slproto/SLAgentCircuit.java");
        assertTrue(c.contains(
            "requestRenderMaterialRecoveryForSelection"));
        assertTrue(c.contains("pbrRecoveryTimerTick"));
        assertTrue(c.contains("pbrRecoverySummary"));
        assertTrue(c.contains("PBR_STATE_ANSWERED_NO128"));
        String r = src("render/WorldViewRenderer.java");
        assertTrue(r.contains(
            "requestRenderMaterialRecoveryForSelection"));
        assertTrue(r.contains("buildAlphaOrder"));
    }

    private static File write(File dir, String name,
            int bytes, long mtime) throws Exception {
        File f = new File(dir, name);
        Files.write(f.toPath(), new byte[bytes]);
        assertTrue(f.setLastModified(mtime));
        return f;
    }

    @Test public void evictorPass2DeletesToCapNotTarget()
            throws Exception {
        File base = Files.createTempDirectory("ev9109")
            .toFile();
        long now = System.currentTimeMillis();
        // All fresh (inside 15-min grace, beyond 5-min
        // hard floor): pass 2 territory. Cap 1000,
        // target 850, total 1200 in 4x300 files.
        // To-cap deletes 1 file (900 left); the old
        // to-target deleted 2 (600 left).
        for (int i = 0; i < 4; i++) {
            write(base, "f" + i + ".raw", 300,
                now - 10 * 60_000L - i * 1000L);
        }
        TextureDiskCacheEvictor.Result r =
            TextureDiskCacheEvictor.evictIfNeeded(
                Arrays.asList(base), 1000, now,
                15 * 60_000L);
        assertEquals(900, r.bytesAfter);
        assertEquals(1, r.pass2Deleted);
        assertEquals(0, r.pass1Deleted);
        assertEquals(1, r.deletedByClass[1]);
        assertEquals(5L * 60_000L,
            TextureDiskCacheEvictor.HARD_FLOOR_MS);
    }

    @Test public void evictorJp2AgeBandedAndBundleAware()
            throws Exception {
        File base = Files.createTempDirectory("ev9109b")
            .toFile();
        long now = System.currentTimeMillis();
        long grace = 15 * 60_000L;
        // Much older raw (3 h) vs fresh-ish jp2 with raw
        // sibling (20 min): age band wins, raw goes
        // first despite jp2 class priority.
        String uuid = A.toString();
        File oldRaw = write(base,
            B.toString() + ".raw", 600, now - 3 * 3600_000L);
        File jp2 = write(base, uuid + ".jp2", 600,
            now - 20 * 60_000L);
        File jp2Raw = write(base, uuid + ".raw", 100,
            now - 20 * 60_000L);
        TextureDiskCacheEvictor.Result r =
            TextureDiskCacheEvictor.evictIfNeeded(
                Arrays.asList(base), 1000, now, grace);
        /* 9.118 intentional: redundant raw goes
         * first, jp2 demotes to only-copy-last and
         * is kept; only-copy old raw goes before it
         * to reach cap. Canonical jp2 survives. */
        assertFalse("only-copy raw evicted",
            oldRaw.exists());
        assertTrue("jp2 canonical kept", jp2.exists());
        assertFalse("redundant raw evicted",
            jp2Raw.exists());
        assertEquals(2, r.deletedByClass[1]);
        assertEquals(0, r.deletedByClass[0]);
        assertEquals(600, r.bytesAfter);
        // Bundle stem parsing.
        assertEquals(uuid, TextureDiskCacheEvictor
            .bundleStem(uuid + ".jp2"));
        assertEquals(uuid, TextureDiskCacheEvictor
            .bundleStem(uuid + "-256x256.etc2"));
    }

    @Test public void touchAgeGateTwoMinutes()
            throws Exception {
        File f = File.createTempFile("touch9109", ".raw");
        long now = System.currentTimeMillis();
        assertTrue(f.setLastModified(now - 3 * 60_000L));
        TextureCache.touchCacheFile(f);
        assertTrue("3-min-old hot file touched (gate 2m)",
            now - f.lastModified() < 60_000L);
        f.delete();
        String cc = src(
            "res/textures/TextureCompressedCache.java");
        assertTrue(cc.contains("part-reject-invalid"));
        assertTrue(cc.contains("part-reject-epoch"));
        assertTrue(cc.contains("part-reject-rename"));
        assertTrue(cc.contains("part-reject-io"));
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

    @Test public void legacyCoalesceBackoffNoRenotify()
            throws Exception {
        // Pure backoff: doubling, cap, jitter bounds.
        assertEquals(300_000L, SLMaterialStore
            .reaskDelayMs(300_000L, 0, 0.0));
        assertEquals(600_000L, SLMaterialStore
            .reaskDelayMs(300_000L, 1, 0.0));
        assertEquals(1_200_000L, SLMaterialStore
            .reaskDelayMs(300_000L, 2, 0.0));
        assertEquals(1_800_000L, SLMaterialStore
            .reaskDelayMs(300_000L, 5, 0.0));
        long jittered = SLMaterialStore
            .reaskDelayMs(300_000L, 0, 0.2);
        assertTrue(jittered >= 300_000L
            && jittered <= 360_001L);
        assertTrue(SLMaterialStore.shouldNotifyOnFailure(0));
        assertFalse(SLMaterialStore.shouldNotifyOnFailure(1));

        // Coalesce: 10 IDs registered in a burst land in
        // far fewer POSTs than IDs (one batch here).
        SLMaterialStore store = SLMaterialStore.INSTANCE;
        final List<Integer> batchSizes =
            Collections.synchronizedList(new ArrayList<>());
        List<UUID> ids = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            ids.add(UUID.randomUUID());
        }
        final Object[] answerPairs = new Object[ids.size() * 2];
        for (int i = 0; i < ids.size(); i++) {
            answerPairs[i * 2] = ids.get(i);
            answerPairs[i * 2 + 1] =
                    new LLSDMap(new LLSDMap.LLSDMapEntry[0]);
        }
        store.installForTest((url, req) -> {
            batchSizes.add(1);
            // Answer every ID: unanswered-all would
            // schedule backoff retries and extra posts,
            // which is not what coalesce is measuring.
            return envelope(answerPairs);
        });
        store.postThrottleMsForTest(0L);
        store.coalesceWindowMsForTest(250L);
        SLMaterialStore.MaterialListener listener = () -> {};
        store.registerObject(listener, ids);
        long deadline = System.currentTimeMillis() + 6000;
        while (System.currentTimeMillis() < deadline
                && !store.stateSummary()
                    .contains("posts=1")) {
            Thread.sleep(25);
        }
        Thread.sleep(400);
        String summary = store.stateSummary();
        assertTrue(summary, summary.contains("posts=1"));
        assertTrue(summary,
            summary.contains("avgBatchSize=10.0"));
        store.installForTest(null);
    }

    @Test public void sidecarDropCountingWiring()
            throws Exception {
        String s = src(
            "render/glres/textures/GLLoadedTexture.java");
        assertTrue(s.contains("sidecarQueueDrops"));
        assertTrue(s.contains("SIDECAR_QUEUE_DROPS"));
    }
}
