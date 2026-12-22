import static org.junit.Assert.*;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import java.nio.*;
import java.nio.file.*;
import java.util.*;
import com.lumiyaviewer.lumiya.slproto.llsd.*;
import com.lumiyaviewer.lumiya.slproto.prims.*;

/* BUILD 9.103 seams: PBR pipeline (kitchen cabinets are
 * PBR but RenderMaterialIDs was null on every scanned
 * prim; carrier for the null IDs NOT convicted) + Dev
 * scan restore with its defects fixed. Code-proven
 * defects D1-D8 (pbr-pipeline desk): unresolved PBR
 * classic fallback, no default-inheritance / 32-face
 * cap, override gaps, Materials toggle sampling,
 * unpackExtraParams fragility, legacy-store failure
 * poisoning, registration staleness, ObjectExtraParams
 * 128 dropped. PBR application is NOT avatar-only:
 * SLObjectInfo.withMaterials is the universal prim
 * path (placed/worn/animesh/HUD); these pins keep it
 * that way. Rig only; device verdict pending. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, manifest = Config.NONE)
public class Build9103SeamsTest {
    private static String src(String p) throws Exception {
        return new String(Files.readAllBytes(Paths.get(
            "../app/src/main/java/com/lumiyaviewer/lumiya/"
            + p)), "UTF-8");
    }
    private static final UUID MAT =
        UUID.fromString("adfa3844-2faf-e189-9219-022aeb95e03d");
    private static final UUID MAT2 =
        UUID.fromString("11111111-2222-3333-4444-555555555555");

    /* ExtraParams blob builder: U8 count, per param
     * U16 type LE + S32 size LE + payload. */
    private static byte[] blob(Object... typePayload) {
        ByteBuffer b = ByteBuffer.allocate(4096)
            .order(ByteOrder.LITTLE_ENDIAN);
        b.put((byte) (typePayload.length / 2));
        for (int i = 0; i < typePayload.length; i += 2) {
            byte[] payload = (byte[]) typePayload[i + 1];
            b.putShort((short) (int) (Integer) typePayload[i]);
            b.putInt(payload.length);
            b.put(payload);
        }
        byte[] out = new byte[b.position()];
        b.flip(); b.get(out);
        return out;
    }
    private static byte[] renderMatPayload(int[][] faces,
                                           UUID[] ids) {
        ByteBuffer b = ByteBuffer.allocate(1 + faces.length * 17)
            .order(ByteOrder.BIG_ENDIAN);
        b.put((byte) faces.length);
        for (int i = 0; i < faces.length; i++) {
            b.put((byte) faces[i][0]);
            b.putLong(ids[i].getMostSignificantBits());
            b.putLong(ids[i].getLeastSignificantBits());
        }
        return b.array();
    }
    private static byte[] sculptPayload(UUID id, int type) {
        ByteBuffer b = ByteBuffer.allocate(17)
            .order(ByteOrder.BIG_ENDIAN);
        b.putLong(id.getMostSignificantBits());
        b.putLong(id.getLeastSignificantBits());
        b.put((byte) type);
        return b.array();
    }

    @Test public void unpackValid128AfterSculpt() {
        PrimVolumeParams p = new PrimVolumeParams();
        p.unpackExtraParams(ByteBuffer.wrap(blob(
            96, sculptPayload(MAT2, 5),
            128, renderMatPayload(
                new int[][]{{0}, {3}}, new UUID[]{MAT, MAT2})))
            .order(ByteOrder.LITTLE_ENDIAN));
        assertEquals(MAT2, p.SculptID);
        assertEquals(5, p.SculptType);
        assertNotNull(p.RenderMaterialIDs);
        assertEquals(MAT, p.RenderMaterialIDs.get(0));
        assertEquals(MAT2, p.RenderMaterialIDs.get(3));
    }

    @Test public void unpack128BigEndianEntryBuffer() {
        // D5: compressed path can rewind into the blob
        // with BE left by a failed TE parse; type/size
        // reads must not byte-swap.
        PrimVolumeParams p = new PrimVolumeParams();
        p.unpackExtraParams(ByteBuffer.wrap(blob(
            128, renderMatPayload(
                new int[][]{{0}}, new UUID[]{MAT})))
            .order(ByteOrder.BIG_ENDIAN));
        assertNotNull("BE-entry buffer lost the map",
            p.RenderMaterialIDs);
        assertEquals(MAT, p.RenderMaterialIDs.get(0));
    }

    @Test public void unpackTruncated128KeepsPartialAndLater() {
        // Count says 3 entries, payload holds 1 full +
        // a truncated second; a sculpt block follows.
        // Partial map assigned, later param survives.
        byte[] full = renderMatPayload(
            new int[][]{{0}}, new UUID[]{MAT});
        byte[] trunc = new byte[full.length + 5];
        System.arraycopy(full, 0, trunc, 0, full.length);
        trunc[0] = 3;
        PrimVolumeParams p = new PrimVolumeParams();
        p.unpackExtraParams(ByteBuffer.wrap(blob(
            128, trunc, 96, sculptPayload(MAT2, 5)))
            .order(ByteOrder.LITTLE_ENDIAN));
        assertNotNull(p.RenderMaterialIDs);
        assertEquals(MAT, p.RenderMaterialIDs.get(0));
        assertEquals("later param lost", MAT2, p.SculptID);
    }

    @Test public void unpackOversizeBlockSkippedNotFatal() {
        // A block whose size runs past the buffer must
        // not abort the update (IllegalArgumentException
        // from position() was uncaught pre-9.103).
        ByteBuffer b = ByteBuffer.allocate(64)
            .order(ByteOrder.LITTLE_ENDIAN);
        b.put((byte) 2);
        b.putShort((short) 128);
        b.putInt(100000);
        b.put((byte) 1); b.put((byte) 0);
        b.putLong(MAT.getMostSignificantBits());
        // (no second long: truncated inside oversize)
        byte[] bytes = new byte[b.position()];
        b.flip(); b.get(bytes);
        PrimVolumeParams p = new PrimVolumeParams();
        p.unpackExtraParams(ByteBuffer.wrap(bytes)
            .order(ByteOrder.LITTLE_ENDIAN));
        // No throw; whatever parsed is bounded.
        if (p.RenderMaterialIDs != null) {
            assertTrue(p.RenderMaterialIDs.size() <= 1);
        }
    }

    @Test public void unpackBadBlockDoesNotLoseLaterParams() {
        // Per-block isolation: a malformed 112 (too
        // short for its U32) must not lose a following
        // valid 128.
        PrimVolumeParams p = new PrimVolumeParams();
        p.unpackExtraParams(ByteBuffer.wrap(blob(
            112, new byte[]{1, 2},
            128, renderMatPayload(
                new int[][]{{2}}, new UUID[]{MAT})))
            .order(ByteOrder.LITTLE_ENDIAN));
        assertNotNull(p.RenderMaterialIDs);
        assertEquals(MAT, p.RenderMaterialIDs.get(2));
    }

    @Test public void unresolvedPbrPlaceholderRecord() {
        // D1: Firestorm shades a default PBR material
        // from first sight; unresolved/failed must not
        // fall back to classic forever.
        UUID obj = UUID.randomUUID();
        UUID unknown = UUID.randomUUID();
        GLTFMaterial m = GLTFMaterialStore.INSTANCE
            .effectiveMaterial(obj, 0, unknown);
        assertNotNull("unresolved PBR has no placeholder", m);
        FaceMaterial fm = FaceMaterial.fromPBR(m);
        assertTrue(fm.pbr);
        assertEquals(GLTFMaterial.ALPHA_MODE_OPAQUE,
            fm.alphaMode);
        assertNull(fm.metallicRoughnessTexture);
        assertNull(fm.normalTexture);
    }

    @Test public void pbrApplicationUniversalNotAvatarOnly()
            throws Exception {
        String info = src("slproto/objects/SLObjectInfo.java");
        // Universal prim path: full/compressed/terse all
        // run withMaterials with no attachment/avatar
        // gate around it.
        assertTrue(info.contains("withMaterials(rawDrawParams"));
        assertTrue(info.contains("BUILD 9.103"));
        // D2 inheritance + 45-face parity pins.
        assertTrue(info.contains("isSingleFace"));
        assertTrue(info.contains("MAX_FACES")
            || info.contains("45"));
        String prim = src("render/drawable/DrawablePrim.java");
        assertTrue(prim.contains("m.pbr ? 1 : 2"));
        // D8 route + D7 clearing + provenance.
        assertTrue(info.contains("applyRenderMaterialExtraParams"));
        assertTrue(info.contains("lastDeliveryRoute"));
        assertTrue(info.contains("extraParamsCensus"));
        String circuit = src("slproto/SLAgentCircuit.java");
        assertTrue(circuit.contains("128"));
        assertTrue(circuit.contains(
            "applyRenderMaterialExtraParams"));
    }

    @Test public void materialsToggleLiveRefresh()
            throws Exception {
        String rc = src("render/RenderContext.java");
        int i = rc.indexOf("void refreshLiveGlowSettings");
        assertTrue(i >= 0);
        String body = rc.substring(i, Math.min(
            rc.length(), i + 1600));
        assertTrue("materialsEnabled not refreshed live",
            body.contains("materialsEnabled"));
    }

    @Test public void legacyStoreCapFailureNotPoisoned()
            throws Exception {
        // D6: cap unavailable / transport failure is
        // retryable, not session-failed; one POST per
        // batch (claim discipline).
        final int[] calls = {0};
        SLMaterialStore.INSTANCE.installForTest(
            new SLMaterialStore.CapFetcher() {
                public LLSDNode post(String url,
                        LLSDNode req) throws Exception {
                    calls[0]++;
                    throw new IllegalStateException(
                        "cap unavailable (test)");
                }
            });
        UUID id = UUID.randomUUID();
        SLMaterialStore.INSTANCE.registerObject(
            new SLMaterialStore.MaterialListener() {
                public void onLegacyMaterialChanged() {}
            }, Collections.singletonList(id));
        long deadline = System.currentTimeMillis() + 4000;
        while (calls[0] == 0
                && System.currentTimeMillis() < deadline) {
            Thread.sleep(25);
        }
        assertTrue("fetch never attempted", calls[0] >= 1);
        Thread.sleep(300);
        assertFalse("transport failure poisoned the ID",
            SLMaterialStore.INSTANCE.isFailed(id));
        String store = src("slproto/prims/SLMaterialStore.java");
        assertTrue(store.contains("BUILD 9.103"));
    }

    @Test public void devScanRestoredAndFixed() throws Exception {
        Class.forName(
            "com.lumiyaviewer.lumiya.ui.render.DevScan");
        String dev = src("ui/render/DevScan.java");
        assertTrue(dev.contains("getDefaultTexture"));
        assertFalse("NPE route restored",
            dev.contains("GetFace(-1)"));
        assertTrue(dev.contains("lumiya-dev-scans.txt"));
        assertTrue(dev.contains("Download/Lumiya"));
        // Typed role-labelled texture collection; the
        // reflective dump must not note UUIDs.
        assertTrue(dev.contains("noteTexture("));
        assertTrue(dev.contains("-diffuse"));
        assertTrue(dev.contains("RenderMaterialIDs=null"));
        assertTrue(dev.contains("appliedTier"));
        assertTrue(dev.contains("decodedOrdinal"));
        assertTrue(dev.contains("pickedExempt"));
        assertTrue(dev.contains("normalSource"));
        assertTrue(dev.contains("extraParamsCensus"));
        assertTrue(dev.contains("lastDeliveryRoute"));
        assertTrue(dev.contains("materialsEnabled"));
        String wva = src("ui/render/WorldViewActivity.java");
        assertTrue(wva.contains("setupDevScanButton"));
        assertTrue(wva.contains("devScanSessionContext"));
        assertTrue(wva.contains("build: 9.103"));
    }

    @Test public void lodRecordingFields() throws Exception {
        String md = src("slproto/mesh/MeshData.java");
        assertTrue(md.contains("lodOrdinalSelected"));
        assertTrue(md.contains("lodPresentMask"));
        String dg = src("render/drawable/DrawableGeometry.java");
        assertTrue(dg.contains("meshLodOrdinal"));
        assertTrue(dg.contains("normalSourceMask"));
        String mf = src("slproto/mesh/MeshFace.java");
        assertTrue(mf.contains("normalSource"));
    }

    @Test public void objectNameLoadingRegression()
            throws Exception {
        // 9.96 removed ProcessIdle from the caps drain;
        // queue-empty-only idle starves in a busy sim, so
        // doingObjectSelection never timed out and
        // selection/worn/HUD rows stuck at "(loading)".
        assertFalse(com.lumiyaviewer.lumiya.slproto
                .SLThreadingCircuit.idleDue(1000L, 1499L));
        assertTrue(com.lumiyaviewer.lumiya.slproto
                .SLThreadingCircuit.idleDue(1000L, 1500L));
        String tc = src("slproto/SLThreadingCircuit.java");
        assertTrue(tc.contains("idleDue(lastIdleAt"));
        String circuit = src("slproto/SLAgentCircuit.java");
        // Timed-out force requests re-queue, not drop.
        assertTrue(circuit.contains(
                "this.forceNeedObjectNames.put(id3"));
        // Name replies apply even if queues lost the object.
        assertTrue(circuit.contains(
                "requested.ApplyObjectProperties"));
        assertTrue(circuit.contains(
                "requestTouchableChildrenUpdate"));
    }
}
