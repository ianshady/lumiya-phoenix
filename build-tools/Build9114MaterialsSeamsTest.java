import org.junit.Test;
import static org.junit.Assert.*;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.messages.ObjectSelect;
import com.lumiyaviewer.lumiya.slproto.messages.RequestMultipleObjects;
import com.lumiyaviewer.lumiya.slproto.prims.GLTFMaterialStore;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.UUID;

/* BUILD 9.114 materials seams (lane B: cabinet PBR +
 * glTF):
 * - Cabinet probe: request shape was already Firestorm
 *   parity (LLViewerObject::requestObjectUpdate /
 *   LLViewerRegion::requestCacheMisses); the 39/39
 *   "unanswered" timeouts were the 9.113 P5 reply
 *   classification discarding compressed-route answers.
 *   Compressed no-128 now settles answered-no-128 after
 *   a grace; a single-prim ObjectSelect (LLSelectMgr
 *   selectObject shape) rides with the probe.
 * - glTF: re-ask timer no longer lost on a not-due fire
 *   or a re-add while failed; terminal failure clears
 *   (bounded per ID) on selection / newly registered
 *   delivery. */
public class Build9114MaterialsSeamsTest {
    private static String src(String p) throws Exception {
        return new String(Files.readAllBytes(Paths.get(
            "../app/src/main/java/com/lumiyaviewer/lumiya/"
            + p)), "UTF-8");
    }

    /* ---- compressed-reply settle (cabinet probe) ---- */

    @Test public void compressedReplyGraceSettle() {
        long t0 = 100000000L;
        long grace = SLAgentCircuit
                .PBR_COMPRESSED_REPLY_GRACE_MS;
        assertTrue(grace > 0L && grace < 30000L);
        // no compressed reply recorded: never settles
        assertFalse(SLAgentCircuit
                .pbrCompressedReplySettles(0L, t0 + 999999L));
        // inside grace: a racing full/128 reply can win
        assertFalse(SLAgentCircuit
                .pbrCompressedReplySettles(t0, t0));
        assertFalse(SLAgentCircuit
                .pbrCompressedReplySettles(t0, t0 + grace - 1));
        // grace elapsed: answered-no-128, not timeout
        assertTrue(SLAgentCircuit
                .pbrCompressedReplySettles(t0, t0 + grace));
        assertTrue(SLAgentCircuit
                .pbrCompressedReplySettles(t0, t0 + 30000L));
        // 9.113 classification itself is unchanged:
        // compressed-no128 stays awaiting (grace), full
        // no-128 terminal, 128 lands either route.
        assertEquals(1, SLAgentCircuit
                .pbrRecoveryStateAfterReply(false, false));
        assertEquals(4, SLAgentCircuit
                .pbrRecoveryStateAfterReply(false, true));
        assertEquals(3, SLAgentCircuit
                .pbrRecoveryStateAfterReply(true, false));
        assertEquals(3, SLAgentCircuit
                .pbrRecoveryStateAfterReply(true, true));
    }

    /* ---- wire shape: Firestorm parity, packed bytes ---- */

    private static final UUID AGENT = UUID.fromString(
            "11111111-2222-3333-4444-555555555555");
    private static final UUID SESSION = UUID.fromString(
            "aaaaaaaa-bbbb-cccc-dddd-eeeeeeeeeeee");

    private static byte[] pack(
            com.lumiyaviewer.lumiya.slproto.SLMessage m,
            int size) {
        ByteBuffer b = ByteBuffer.allocate(size)
                .order(ByteOrder.LITTLE_ENDIAN);
        m.PackPayload(b);
        byte[] out = new byte[b.position()];
        b.position(0);
        b.get(out);
        return out;
    }

    private static void assertUuidAt(byte[] wire, int off,
            UUID id) {
        ByteBuffer b = ByteBuffer.wrap(wire)
                .order(ByteOrder.BIG_ENDIAN);
        assertEquals(id.getMostSignificantBits(),
                b.getLong(off));
        assertEquals(id.getLeastSignificantBits(),
                b.getLong(off + 8));
    }

    @Test public void requestMultipleObjectsWireShape() {
        // Firestorm requestObjectUpdate/requestCacheMisses:
        // Low 3, AgentID, SessionID, then per object
        // CacheMissType U8 (=0 total miss) + ID U32 LE.
        RequestMultipleObjects req =
                new RequestMultipleObjects();
        req.AgentData_Field.AgentID = AGENT;
        req.AgentData_Field.SessionID = SESSION;
        RequestMultipleObjects.ObjectData d1 =
                new RequestMultipleObjects.ObjectData();
        d1.CacheMissType = 0;
        d1.ID = 0x01020304;
        req.ObjectData_Fields.add(d1);
        RequestMultipleObjects.ObjectData d2 =
                new RequestMultipleObjects.ObjectData();
        d2.CacheMissType = 0;
        d2.ID = 77;
        req.ObjectData_Fields.add(d2);
        byte[] wire = pack(req, 256);
        assertEquals(2 + 16 + 16 + 1 + 5 + 5, wire.length);
        assertEquals((byte) 0xFF, wire[0]);
        assertEquals(3, wire[1]);
        assertUuidAt(wire, 2, AGENT);
        assertUuidAt(wire, 18, SESSION);
        assertEquals(2, wire[34]);          // block count
        assertEquals(0, wire[35]);          // CacheMissType
        assertEquals(0x04, wire[36] & 255); // ID LE
        assertEquals(0x03, wire[37] & 255);
        assertEquals(0x02, wire[38] & 255);
        assertEquals(0x01, wire[39] & 255);
        assertEquals(0, wire[40]);
        assertEquals(77, wire[41]);
        assertEquals(req.CalcPayloadSize(), wire.length);
    }

    @Test public void objectSelectWireShape() {
        // Firestorm LLSelectMgr::selectObject: Low 110,
        // AgentID, SessionID, ObjectLocalID U32 LE,
        // single prim.
        ObjectSelect sel = new ObjectSelect();
        sel.AgentData_Field.AgentID = AGENT;
        sel.AgentData_Field.SessionID = SESSION;
        ObjectSelect.ObjectData d =
                new ObjectSelect.ObjectData();
        d.ObjectLocalID = 0x0A0B0C0D;
        sel.ObjectData_Fields.add(d);
        byte[] wire = pack(sel, 256);
        assertEquals(4 + 16 + 16 + 1 + 4, wire.length);
        assertEquals((byte) 0xFF, wire[0]);
        assertEquals((byte) 0xFF, wire[1]);
        assertEquals(0, wire[2]);
        assertEquals(110, wire[3] & 255);
        assertUuidAt(wire, 4, AGENT);
        assertUuidAt(wire, 20, SESSION);
        assertEquals(1, wire[36]);
        assertEquals(0x0D, wire[37] & 255);
        assertEquals(0x0C, wire[38] & 255);
        assertEquals(0x0B, wire[39] & 255);
        assertEquals(0x0A, wire[40] & 255);
    }

    /* ---- glTF re-ask / bounded clear ---- */

    @Test public void gltfReaskFireDecision() {
        // 0=drop, 1=fetch, 2=reschedule
        assertEquals(0, GLTFMaterialStore
                .reaskFireAction(false, true, true));
        assertEquals(0, GLTFMaterialStore
                .reaskFireAction(true, false, true));
        assertEquals(0, GLTFMaterialStore
                .reaskFireAction(true, false, false));
        assertEquals(1, GLTFMaterialStore
                .reaskFireAction(true, true, true));
        // the 9.113 lost-timer case: still failed, live
        // listeners, TTL not yet due at fire time
        assertEquals(2, GLTFMaterialStore
                .reaskFireAction(true, true, false));
        // remaining TTL math
        long t0 = 100000000L;
        assertEquals(60000L, GLTFMaterialStore
                .reaskRemainingMs(t0, 0, t0));
        assertEquals(30000L, GLTFMaterialStore
                .reaskRemainingMs(t0, 0, t0 + 30000L));
        assertEquals(0L, GLTFMaterialStore
                .reaskRemainingMs(t0, 0, t0 + 60000L));
        assertEquals(0L, GLTFMaterialStore
                .reaskRemainingMs(0L, 0, t0));
        // backoff still doubles to the 10 min cap
        assertEquals(60000L,
                GLTFMaterialStore.failedTtlMs(0));
        assertEquals(120000L,
                GLTFMaterialStore.failedTtlMs(1));
        assertEquals(600000L,
                GLTFMaterialStore.failedTtlMs(9));
    }

    @Test public void gltfSelectionClearBound() {
        long t0 = 100000000L;
        long min = GLTFMaterialStore
                .SELECTION_CLEAR_MIN_MS;
        assertTrue(min > 0L && min <= 60000L);
        assertTrue(GLTFMaterialStore
                .selectionClearAllowed(0L, t0));
        assertFalse(GLTFMaterialStore
                .selectionClearAllowed(t0, t0));
        assertFalse(GLTFMaterialStore
                .selectionClearAllowed(t0, t0 + min - 1));
        assertTrue(GLTFMaterialStore
                .selectionClearAllowed(t0, t0 + min));
    }

    /* ---- wiring fences ---- */

    @Test public void cabinetProbeWiringSourceShape()
            throws Exception {
        String circuit = src("slproto/SLAgentCircuit.java");
        // compressed reply recorded + settled in timer
        assertTrue(circuit.contains(
                "pbrCompressedReplyAt.putIfAbsent("));
        assertTrue(circuit.contains(
                "pbrCompressedReplySettles("));
        assertTrue(circuit.contains(
                "selectionCompressedReplies="));
        // timeout only when no delivery at all arrived
        assertTrue(circuit.contains(
                "&& compressedAt == null"));
        // ObjectSelect parity send, single picked prim,
        // reliable, inside the probe (cooldown-bound)
        assertTrue(circuit.contains(
                "ObjectSelect select = new ObjectSelect();"));
        assertTrue(circuit.contains(
                "selectData.ObjectLocalID =\n"
                        + "                            picked.getLocalID();"));
        assertTrue(circuit.contains(
                "selectionObjectSelects="));
        // cache-miss batch unchanged (already parity)
        assertTrue(circuit.contains("data.CacheMissType = 0;"));
        // glTF bounded clear on pick, before cooldown gate
        int clearAt = circuit.indexOf("clearFailedBounded(heldIDs)");
        int gateAt = circuit.indexOf(
                "if (!pbrSelectionProbeAllowed(");
        assertTrue(clearAt > 0 && gateAt > clearAt);
        assertTrue(circuit.contains("heldRenderMaterialIDs()"));
        // no background sweep resurrected
        assertFalse(circuit.contains("queuePbrRecovery("));
        String obj = src("slproto/objects/SLObjectInfo.java");
        assertTrue(obj.contains(
                "public final java.util.List<UUID> "
                        + "heldRenderMaterialIDs()"));
    }

    @Test public void gltfRecoveryWiringSourceShape()
            throws Exception {
        String store = src("slproto/prims/GLTFMaterialStore.java");
        // re-ask armed on every failure add, not first only
        assertTrue(store.contains(
                "if (failed.contains(assetID)) {\n"
                        + "            scheduleFailedReask(assetID);"));
        assertFalse(store.contains(
                "if (firstAdd && failed.contains(assetID))"));
        // not-due fire reschedules for the remainder
        assertTrue(store.contains("reaskFireAction("));
        assertTrue(store.contains("scheduleFailedReaskIn(assetID,"));
        assertTrue(store.contains("reaskRemainingMs("));
        // bounded clear: selection + new delivery routes
        assertTrue(store.contains(
                "public final int clearFailedBounded("));
        assertTrue(store.contains(
                "clearFailedBounded(addedIDs);"));
        // backoff memory kept across a bounded clear:
        // clearFailedBounded must not drop reaskCycles
        int start = store.indexOf(
                "public final int clearFailedBounded(");
        int end = store.indexOf("static void scheduleFailedReask",
                start);
        assertTrue(start > 0 && end > start);
        assertFalse(store.substring(start, end)
                .contains("reaskCycles.remove"));
    }
}
