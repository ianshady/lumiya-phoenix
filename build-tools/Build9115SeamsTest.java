import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;
import com.lumiyaviewer.lumiya.render.glres.textures.AlphaMaskPolicy;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.messages.ObjectDeselect;
import com.lumiyaviewer.lumiya.slproto.messages.ObjectUpdateCompressed;
import com.lumiyaviewer.lumiya.slproto.messages.RegionHandshakeReply;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectPrimInfo;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.UUID;

/* BUILD 9.115 seams (cabinet PBR comparison follow-up):
 * - RegionHandshakeReply flags: Firestorm 0x4 self-
 *   appearance + 0x2 empty object cache; 0x1 culling
 *   deliberately unset (no VO cache to cull).
 * - ObjectDeselect: transient name selects end on
 *   answer/timeout, held pick deselects on change/
 *   clear; wire shape packed.
 * - Compressed unpack: scratchpad U32 size+data and
 *   hover colour consumed even for empty text, so
 *   extra-params/TE stay aligned.
 * - Legacy BLEND pool: no alpha to blend = opaque
 *   materials pool (Firestorm getPoolTypeFromTE);
 *   glTF BLEND unchanged.
 * Rig only; cabinets not claimed fixed. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, manifest = Config.NONE)
public class Build9115SeamsTest {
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
        b.flip(); b.get(out);
        return out;
    }

    @Test public void handshakeFlags() {
        int flags = SLAgentCircuit.regionHandshakeFlags();
        assertEquals(0x6, flags);
        assertTrue("self-appearance", (flags & 0x4) != 0);
        assertTrue("empty cache", (flags & 0x2) != 0);
        assertTrue("no culling lie", (flags & 0x1) == 0);
        RegionHandshakeReply reply =
                new RegionHandshakeReply();
        reply.AgentData_Field.AgentID = AGENT;
        reply.AgentData_Field.SessionID = SESSION;
        reply.RegionInfo_Field.Flags = flags;
        byte[] packed = pack(reply, 64);
        // Flags is the last U32 (LE) of the payload.
        int n = packed.length;
        int wire = (packed[n - 4] & 255)
                | ((packed[n - 3] & 255) << 8)
                | ((packed[n - 2] & 255) << 16)
                | ((packed[n - 1] & 255) << 24);
        assertEquals(0x6, wire);
    }

    @Test public void objectDeselectWireShape()
            throws Exception {
        ObjectDeselect d = new ObjectDeselect();
        d.AgentData_Field.AgentID = AGENT;
        d.AgentData_Field.SessionID = SESSION;
        for (int id : new int[] {4242, 777}) {
            ObjectDeselect.ObjectData data =
                    new ObjectDeselect.ObjectData();
            data.ObjectLocalID = id;
            d.ObjectData_Fields.add(data);
        }
        byte[] packed = pack(d, 128);
        // Tail: variable count + two U32 localIDs (LE),
        // or count interleaved per template; assert both
        // IDs present as LE U32 and payload sized.
        assertTrue(containsLe32(packed, 4242));
        assertTrue(containsLe32(packed, 777));
        assertEquals(d.CalcPayloadSize(), packed.length);
        // Wiring pins: every select site records, every
        // end site deselects, pick change deselects.
        pin("slproto/SLAgentCircuit.java",
                "simSelectedLocalIDs.add(");
        pin("slproto/SLAgentCircuit.java",
                "deselectTransient(answered)");
        pin("slproto/SLAgentCircuit.java",
                "public final void noteUserPickedLocalID");
        pin("slproto/SLAgentCircuit.java",
                "new ObjectDeselect()");
        pin("render/WorldViewRenderer.java",
                "circuit.noteUserPickedLocalID(");
        pin("slproto/SLAgentCircuit.java",
                "\" simSelected=\"");
        pin("slproto/SLAgentCircuit.java",
                "\" objectDeselects=\"");
    }

    private static boolean containsLe32(byte[] b, int v) {
        for (int i = 0; i + 4 <= b.length; i++) {
            int w = (b[i] & 255) | ((b[i + 1] & 255) << 8)
                    | ((b[i + 2] & 255) << 16)
                    | ((b[i + 3] & 255) << 24);
            if (w == v) return true;
        }
        return false;
    }

    /* Compressed fixture per Firestorm
     * OUT_FULL_COMPRESSED (Build997 shape) plus the
     * 9.115 fields: flags 0x1 scratchpad (U32 size +
     * data), 0x4 hover text + 4-byte colour, then
     * extra-param count 0, path+profile, TE length 0.
     * Misalignment shows as a throw or wrong parent/
     * hover on the aligned tail. */
    private static ObjectUpdateCompressed.ObjectData
            compressed(int flags, byte[] scratch,
                    String hover) {
        ByteBuffer b = ByteBuffer.allocate(512);
        b.order(ByteOrder.BIG_ENDIAN);
        b.putLong(0x1122334455667788L);
        b.putLong(0x99aabbccddeeff00L);
        b.order(ByteOrder.LITTLE_ENDIAN);
        b.putInt(4242);
        b.put((byte) 9);
        b.put((byte) 0);
        b.putInt(0); b.put((byte) 0); b.put((byte) 0);
        b.putFloat(1f); b.putFloat(1f); b.putFloat(1f);
        b.putFloat(100f); b.putFloat(120f); b.putFloat(30f);
        b.putFloat(0f); b.putFloat(0f); b.putFloat(0f);
        b.putInt(flags);
        b.order(ByteOrder.BIG_ENDIAN);
        b.putLong(1L); b.putLong(2L);
        b.order(ByteOrder.LITTLE_ENDIAN);
        if ((flags & 0x20) != 0) b.putInt(777);
        if ((flags & 0x2) != 0) {
            b.put((byte) 3); // tree data
        } else if ((flags & 0x1) != 0) {
            b.putInt(scratch.length);
            b.put(scratch);
        }
        if ((flags & 0x4) != 0) {
            byte[] text = hover.getBytes(
                    java.nio.charset.StandardCharsets
                            .ISO_8859_1);
            b.put(text);
            b.put((byte) 0);
            b.putInt(0x11223344); // colour, always
        }
        b.put((byte) 0); // extra params count
        for (int i = 0; i < 16 + 7; i++) b.put((byte) 0);
        b.putInt(0); // TE length
        byte[] data = new byte[b.position()];
        b.flip(); b.get(data);
        ObjectUpdateCompressed.ObjectData d =
                new ObjectUpdateCompressed.ObjectData();
        d.Data = data; d.UpdateFlags = 0;
        return d;
    }

    @Test public void compressedScratchpadAndHoverAlign()
            throws Exception {
        byte[] scratch = new byte[37];
        for (int i = 0; i < scratch.length; i++) {
            scratch[i] = (byte) (i + 1);
        }
        // Scratchpad + empty hover text + parent: the
        // two 9.115 misalignments together. Old code
        // skipped U8 and no colour, landing mid-scratch.
        SLObjectPrimInfo obj = new SLObjectPrimInfo();
        obj.ApplyObjectUpdate(compressed(
                0x20 | 0x1 | 0x4, scratch, ""));
        assertEquals(4242, obj.getLocalID());
        assertEquals(777, obj.getParentID());
        assertNull(obj.getHoverText());
        // Non-empty hover still reads text + colour and
        // the tail stays aligned.
        SLObjectPrimInfo obj2 = new SLObjectPrimInfo();
        obj2.ApplyObjectUpdate(compressed(
                0x1 | 0x4, scratch, "cabinet"));
        assertNotNull(obj2.getHoverText());
        assertEquals("cabinet",
                obj2.getHoverText().getTextValue());
        assertEquals(0x11223344,
                obj2.getHoverText().getColor());
        // Tree-data arm unchanged.
        SLObjectPrimInfo obj3 = new SLObjectPrimInfo();
        obj3.ApplyObjectUpdate(compressed(0x2 | 0x4,
                scratch, ""));
        assertEquals(4242, obj3.getLocalID());
        assertNull(obj3.getHoverText());
        pin("slproto/objects/SLObjectInfo.java",
                "int scratchSize = byteBuffer.getInt();");
        pin("slproto/objects/SLObjectInfo.java",
                "int hoverColor = byteBuffer.getInt();");
    }

    @Test public void legacyBlendOpaquePool()
            throws Exception {
        // Cabinet shape: legacy BLEND, diffuse no alpha
        // or alpha-opaque -> opaque materials pool.
        assertTrue(AlphaMaskPolicy.legacyBlendOpaque(
                false, true, 1, false, false));
        assertTrue(AlphaMaskPolicy.legacyBlendOpaque(
                false, true, 1, true, true));
        // Real alpha to blend -> stays blended.
        assertFalse(AlphaMaskPolicy.legacyBlendOpaque(
                false, true, 1, true, false));
        // glTF BLEND: Firestorm alpha-pools always.
        assertFalse(AlphaMaskPolicy.legacyBlendOpaque(
                true, false, 2, false, false));
        // Other legacy modes / shiny synthesis: no.
        assertFalse(AlphaMaskPolicy.legacyBlendOpaque(
                false, true, 0, false, false));
        assertFalse(AlphaMaskPolicy.legacyBlendOpaque(
                false, true, 2, false, false));
        assertFalse(AlphaMaskPolicy.legacyBlendOpaque(
                false, true, 3, false, false));
        assertFalse(AlphaMaskPolicy.legacyBlendOpaque(
                false, false, 1, false, false));
        // Depth consequence: opaque pass writes depth,
        // blended non-rigged does not (9.73 fence).
        assertTrue(AlphaMaskPolicy
                .alphaPoolDepthWrite(1, false));
        assertFalse(AlphaMaskPolicy
                .alphaPoolDepthWrite(2, false));
        assertTrue(AlphaMaskPolicy
                .alphaPoolDepthWrite(2, true));
        pin("render/drawable/DrawablePrim.java",
                "AlphaMaskPolicy.legacyBlendOpaque(");
    }
}
