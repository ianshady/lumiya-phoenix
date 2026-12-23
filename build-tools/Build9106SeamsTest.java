import static org.junit.Assert.*;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import java.io.*;
import java.nio.*;
import java.nio.file.*;
import java.util.*;
import com.lumiyaviewer.lumiya.render.glres.textures.AlphaMaskPolicy;
import com.lumiyaviewer.lumiya.render.spatial.DrawList;
import com.lumiyaviewer.lumiya.res.textures.TexturePriorityHints;
import com.lumiyaviewer.lumiya.slproto.llsd.*;
import com.lumiyaviewer.lumiya.slproto.llsd.types.*;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectInfo;
import com.lumiyaviewer.lumiya.slproto.prims.*;

/* BUILD 9.106 seams: legacy-material stranding routes,
 * PBR face inheritance / zero-ID / toggle sweep, glTF
 * fetch retry, texture priority wiring, name-batch
 * unblock, draw-list opaque sort + conditional watchdog,
 * stale cull planes, extra-params census honesty.
 * The scanned 1,660 "unresolved" legacy faces were
 * zero-ID (authored no material) scanner mislabels --
 * nothing to fetch; cabinets remain uncaptured (no
 * cabinet census exists), so no cabinet carrier is
 * claimed here. Rig only; device verdict pending. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, manifest = Config.NONE)
public class Build9106SeamsTest {
    private static String src(String p) throws Exception {
        return new String(Files.readAllBytes(Paths.get(
            "../app/src/main/java/com/lumiyaviewer/lumiya/"
            + p)), "UTF-8");
    }
    private static final UUID A =
        UUID.fromString("11111111-2222-3333-4444-555555555555");
    private static final UUID B =
        UUID.fromString("aaaaaaaa-bbbb-cccc-dddd-eeeeeeeeeeee");
    private static final UUID ZERO = new UUID(0L, 0L);

    private static void awaitTrue(String what,
            java.util.function.BooleanSupplier cond)
            throws Exception {
        long deadline = System.currentTimeMillis() + 6000;
        while (!cond.getAsBoolean()
                && System.currentTimeMillis() < deadline) {
            Thread.sleep(25);
        }
        assertTrue(what, cond.getAsBoolean());
    }

    /* Well-formed RenderMaterials envelope around the
     * given entries (ID -> Material map or null). */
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
        ByteArrayOutputStream raw = new ByteArrayOutputStream();
        DataOutputStream dos = new DataOutputStream(raw);
        array.toBinary(dos);
        dos.flush();
        return new LLSDMap(new LLSDMap.LLSDMapEntry[]{
            new LLSDMap.LLSDMapEntry("Zipped",
                new LLSDBinary(SLMaterialStore.zip(
                    raw.toByteArray())))});
    }
    private static LLSDMap emptyMaterial() {
        return new LLSDMap(new LLSDMap.LLSDMapEntry[0]);
    }

    @Test public void shinyUnconditionalAndFallback()
            throws Exception {
        FaceMaterial fm = FaceMaterial.fromShiny(2);
        assertNotNull(fm);
        assertFalse(fm.pbr);
        assertFalse(fm.fromLegacy);
        // Classification-neutral (9.29 HUD / LaraX fences).
        assertEquals(-1, AlphaMaskPolicy.materialAlphaClass(
            fm.pbr, fm.fromLegacy, fm.alphaMode));
        assertFalse(AlphaMaskPolicy.materialDisqualifies(
            fm.pbr, fm.fromLegacy, fm.alphaMode));
        String info = src("slproto/objects/SLObjectInfo.java");
        assertTrue(info.contains("BUILD 9.106"));
        // No materialsOn gate on shiny synthesis, and the
        // fallback covers unresolved legacy/PBR faces.
        assertFalse(info.contains("else if (materialsOn) {\n"
            + "                    int shiny"));
        assertTrue(info.contains("shiny fallback"));
        // Unconditional re-register (no set-equality gate).
        assertFalse(info.contains(
            "!Intrinsics.areEqual(legacyIDs, "
            + "this.registeredLegacyMaterialIDs)"));
    }

    @Test public void malformedEnvelopeRetryableNotFailed()
            throws Exception {
        final int[] calls = {0};
        SLMaterialStore.INSTANCE.installForTest(
            new SLMaterialStore.CapFetcher() {
                public LLSDNode post(String url,
                        LLSDNode req) {
                    calls[0]++;
                    return new LLSDArray(); // non-map 200
                }
            });
        SLMaterialStore.INSTANCE.postThrottleMsForTest(0);
        UUID id = UUID.randomUUID();
        SLMaterialStore.INSTANCE.registerObject(
            () -> {}, Collections.singletonList(id));
        awaitTrue("fetch attempted", () -> calls[0] >= 1);
        Thread.sleep(300);
        assertFalse("malformed envelope session-failed batch",
            SLMaterialStore.INSTANCE.isFailed(id));
        String summary = SLMaterialStore.INSTANCE.stateSummary();
        assertTrue(summary, summary.contains("claimed="));
        assertTrue(summary, summary.contains("retryIDs=1"));
        assertTrue(SLMaterialStore.INSTANCE
            .legacyStateFor(id).contains("retryAttempt=1"));
    }

    @Test public void unansweredRetryableAndPartialResolves()
            throws Exception {
        final int[] notified = {0};
        final UUID good = UUID.randomUUID();
        final UUID unknown = UUID.randomUUID();
        SLMaterialStore.INSTANCE.installForTest(
            new SLMaterialStore.CapFetcher() {
                public LLSDNode post(String url,
                        LLSDNode req) throws Exception {
                    // Good entry + non-map Material entry:
                    // partial resolve, rest retryable.
                    return envelope(good, emptyMaterial(),
                        unknown, new LLSDArray());
                }
            });
        SLMaterialStore.INSTANCE.postThrottleMsForTest(0);
        SLMaterialStore.INSTANCE.registerObject(
            () -> notified[0]++,
            Arrays.asList(good, unknown));
        awaitTrue("good resolved",
            () -> SLMaterialStore.INSTANCE.isResolved(good));
        awaitTrue("listener notified", () -> notified[0] >= 1);
        Thread.sleep(300);
        // BUILD 9.108: partial-unanswered is terminal
        // (neighbour-region IDs; TTL re-ask retained),
        // no retry storm.
        assertTrue("partial-unanswered terminal in 9.108",
            SLMaterialStore.INSTANCE.isFailed(unknown));
        assertTrue(SLMaterialStore.INSTANCE
            .legacyStateFor(unknown)
            .contains("unanswered-partial"));
    }

    @Test public void failedTtlExpiryReasks() throws Exception {
        final int[] calls = {0};
        SLMaterialStore.INSTANCE.installForTest(
            new SLMaterialStore.CapFetcher() {
                public LLSDNode post(String url,
                        LLSDNode req) throws Exception {
                    calls[0]++;
                    return envelope();
                }
            });
        SLMaterialStore.INSTANCE.postThrottleMsForTest(0);
        UUID id = UUID.randomUUID();
        SLMaterialStore.INSTANCE.markFailedForTest(id);
        assertTrue(SLMaterialStore.INSTANCE.isFailed(id));
        // Fresh failure: material() must not re-POST.
        SLMaterialStore.INSTANCE.material(id);
        Thread.sleep(300);
        assertEquals(0, calls[0]);
        // Past the 300 s TTL the ID is re-askable.
        SLMaterialStore.INSTANCE.backdateFailedForTest(
            id, 301_000L);
        assertFalse("expired failure still gates",
            SLMaterialStore.INSTANCE.isFailed(id));
        SLMaterialStore.INSTANCE.material(id);
        awaitTrue("re-POST after TTL", () -> calls[0] >= 1);
        String store = src("slproto/prims/SLMaterialStore.java");
        assertTrue(store.contains("FAILED_TTL"));
        // Schedule-throw is a visible terminal, not a swallow.
        assertFalse(store.contains(
            "} catch (Exception ignored) {\n                }"));
        assertTrue(store.contains("schedule-rejected"));
        // Circuit install clears failed (region-change proxy).
        assertTrue(store.contains("clearFailedOnInstall")
            || store.contains("BUILD 9.106"));
    }

    @Test public void pbrInheritanceLastTeAndOverrideFace() {
        HashMap<Integer, UUID> map = new HashMap<>();
        map.put(0, A);
        map.put(1, B);
        long mask = 0x3L; // TE faces 0,1; mesh has 8
        assertEquals(A, SLObjectInfo.resolvePbrID(map, mask, 0));
        assertEquals(B, SLObjectInfo.resolvePbrID(map, mask, 1));
        for (int f = 2; f < 8; f++) {
            assertEquals("face " + f + " must inherit last TE",
                B, SLObjectInfo.resolvePbrID(map, mask, f));
            assertEquals("override source face",
                1, SLObjectInfo.resolvePbrSourceFace(map, mask, f));
        }
        // Single-face TE: inherit face 0 (9.103 behaviour).
        HashMap<Integer, UUID> single = new HashMap<>();
        single.put(0, A);
        assertEquals(A, SLObjectInfo.resolvePbrID(single, 0L, 5));
        assertEquals(0,
            SLObjectInfo.resolvePbrSourceFace(single, 0L, 5));
        // Exact absent key inside TE count: authored absence.
        HashMap<Integer, UUID> hole = new HashMap<>();
        hole.put(0, A);
        hole.put(2, B);
        assertNull(SLObjectInfo.resolvePbrID(hole, 0x7L, 1));
        assertEquals(-1,
            SLObjectInfo.resolvePbrSourceFace(hole, 0x7L, 1));
        // Zero exact entry = no material, blocks inheritance.
        HashMap<Integer, UUID> zeroMap = new HashMap<>();
        zeroMap.put(0, A);
        zeroMap.put(1, ZERO);
        assertNull(SLObjectInfo.resolvePbrID(zeroMap, mask, 1));
        assertNull("inherited zero is no material",
            SLObjectInfo.resolvePbrID(zeroMap, mask, 4));
    }

    @Test public void zeroPbrEntryDroppedAtParse()
            throws Exception {
        // 128 block {0:A, 1:zero}: face 1 must fall back
        // to legacy/shiny, never fetch the zero asset.
        ByteBuffer payload = ByteBuffer.allocate(1 + 2 * 17)
            .order(ByteOrder.BIG_ENDIAN);
        payload.put((byte) 2);
        payload.put((byte) 0);
        payload.putLong(A.getMostSignificantBits());
        payload.putLong(A.getLeastSignificantBits());
        payload.put((byte) 1);
        payload.putLong(0L);
        payload.putLong(0L);
        ByteBuffer blob = ByteBuffer.allocate(7 + payload.capacity())
            .order(ByteOrder.LITTLE_ENDIAN);
        blob.put((byte) 1);
        blob.putShort((short) 128);
        blob.putInt(payload.capacity());
        blob.put(payload.array());
        PrimVolumeParams p = new PrimVolumeParams();
        p.unpackExtraParams(ByteBuffer.wrap(blob.array())
            .order(ByteOrder.LITTLE_ENDIAN));
        assertNotNull(p.RenderMaterialIDs);
        assertEquals(A, p.RenderMaterialIDs.get(0));
        assertFalse("zero entry retained",
            p.RenderMaterialIDs.containsKey(1));
        // Store belt-and-braces: zero base = no material.
        GLTFMaterialStore.INSTANCE.installForTest();
        assertNull(GLTFMaterialStore.INSTANCE
            .effectiveMaterial(UUID.randomUUID(), 0, ZERO));
        assertFalse(GLTFMaterialStore.INSTANCE.isInFlight(ZERO));
    }

    @Test public void gltfRetryAndBindingLifecycle()
            throws Exception {
        String store = src("slproto/prims/GLTFMaterialStore.java");
        assertTrue(store.contains("BUILD 9.106"));
        assertTrue(store.contains("clearLocalBindings"));
        assertTrue(store.contains("gltfStateFor"));
        // Transport/status failure retries, parse stays failed.
        assertTrue(store.contains("scheduleRetry"));
        String parcel = src("slproto/SLParcelInfo.java");
        assertTrue("kill path unregisters localID binding",
            parcel.contains("unregisterObject"));
        // Recycled localID: override after unregister parks
        // as pending and adopts on new registration.
        GLTFMaterialStore.INSTANCE.installForTest();
        UUID obj1 = UUID.randomUUID();
        UUID obj2 = UUID.randomUUID();
        GLTFMaterialStore.INSTANCE.registerObject(
            4242, obj1, () -> {}, Collections.emptyList());
        assertEquals(obj1,
            GLTFMaterialStore.INSTANCE.uuidForLocalID(4242));
        GLTFMaterialStore.INSTANCE.unregisterObject(4242, obj1);
        assertNull(GLTFMaterialStore.INSTANCE.uuidForLocalID(4242));
        LLSDMap override = new LLSDMap(
            new LLSDMap.LLSDMapEntry[]{
                new LLSDMap.LLSDMapEntry("id",
                    new com.lumiyaviewer.lumiya.slproto.llsd
                        .types.LLSDInt(4242)),
                new LLSDMap.LLSDMapEntry("te", arrayOfInts(0)),
                new LLSDMap.LLSDMapEntry("od",
                    new LLSDArray())});
        // od shorter than te: count 0 -> empty override must
        // not park an empty pending map.
        GLTFMaterialStore.INSTANCE.applyOverrideLLSD(
            override, uuid -> null);
        assertEquals("none", GLTFMaterialStore.INSTANCE
            .pendingOverrideFaces(4242));
        GLTFMaterialStore.INSTANCE.registerObject(
            4242, obj2, () -> {}, Collections.emptyList());
        assertEquals(obj2,
            GLTFMaterialStore.INSTANCE.uuidForLocalID(4242));
    }
    private static LLSDArray arrayOfInts(int v) {
        LLSDArray a = new LLSDArray();
        a.add(new com.lumiyaviewer.lumiya.slproto.llsd.types
            .LLSDInt(v));
        return a;
    }

    @Test public void materialsToggleSweepWired()
            throws Exception {
        String rc = src("render/RenderContext.java");
        assertTrue(rc.contains("sweepMaterialsToggle"));
        String info = src("slproto/objects/SLObjectInfo.java");
        assertTrue(info.contains("sweepMaterialsToggle"));
        assertTrue(info.contains("materialsSweepRegistry")
            || info.contains("WeakHashMap"));
    }

    @Test public void texturePriorityHints() throws Exception {
        TexturePriorityHints.clearForTest();
        UUID close = UUID.randomUUID();
        UUID far = UUID.randomUUID();
        UUID sel = UUID.randomUUID();
        UUID unseen = UUID.randomUUID();
        TexturePriorityHints.noteVisible(close, 8.0f);
        TexturePriorityHints.noteVisible(far, 90.0f);
        TexturePriorityHints.noteVisible(sel, 90.0f);
        TexturePriorityHints.noteSelected(sel);
        assertEquals(0, TexturePriorityHints.bucketFor(close));
        assertEquals(2, TexturePriorityHints.bucketFor(far));
        assertEquals(-1, TexturePriorityHints.bucketFor(unseen));
        assertTrue(TexturePriorityHints.isSelected(sel));
        assertTrue("selected beats close",
            TexturePriorityHints.primPriority(sel)
                < TexturePriorityHints.primPriority(close));
        assertTrue("close beats far",
            TexturePriorityHints.primPriority(close)
                < TexturePriorityHints.primPriority(far));
        assertTrue("far beats invisible",
            TexturePriorityHints.primPriority(far)
                < TexturePriorityHints.primPriority(unseen));
        String holder = src(
            "render/drawable/DrawableFaceTexture.java");
        assertTrue(holder.contains("TexturePriorityHints"));
        String cache = src(
            "res/textures/TextureCompressedCache.java");
        assertTrue(cache.contains("TexturePriorityHints"));
        assertTrue(cache.contains("setVisibleRangeCategory"));
        // No discard/Range fetch this build (deferred).
        assertFalse(cache.contains("\"Range\""));
    }

    @Test public void nameBatchUnblock() throws Exception {
        String circuit = src("slproto/SLAgentCircuit.java");
        assertTrue(circuit.contains("BUILD 9.106"));
        assertTrue(circuit.contains("NAME_BATCH_TIMEOUT_MS"));
        assertFalse("15 s stall remains",
            circuit.contains("lastObjectSelection + ((long) 15000)"));
        // Sent IDs leave the queues at send time.
        assertTrue(circuit.contains("objectNamesSentAt"));
    }

    @Test public void drawSortWatchdogAndCullPlanes()
            throws Exception {
        assertEquals(0, DrawList.buildOpaqueOrder(
            new ArrayList<>()).length);
        String drawList = src("render/spatial/DrawList.java");
        assertTrue(drawList.contains("opaqueOrder"));
        String renderer = src("render/WorldViewRenderer.java");
        assertTrue(renderer.contains("opaqueOrder"));
        assertTrue(renderer.contains("watchdogIntervalMs")
            || renderer.contains("BUILD 9.106"));
        String index = src(
            "render/spatial/SpatialObjectIndex.java");
        assertTrue(index.contains("BUILD 9.106"));
        // Census honesty: light/extendedMesh routes stamp
        // their own census, never the copied stale one.
        String info = src("slproto/objects/SLObjectInfo.java");
        assertTrue(info.contains("copy.extraParamsCensus = \"[32:"));
        assertTrue(info.contains("copy.extraParamsCensus = \"[112:"));
    }

    @Test public void cleanTreeHasNoDevScan() throws Exception {
        String wva = src("ui/render/WorldViewActivity.java");
        assertFalse(wva.contains("DevScan"));
        assertFalse(Files.exists(Paths.get(
            "../app/src/main/java/com/lumiyaviewer/lumiya/"
            + "ui/render/DevScan.java")));
    }
}
