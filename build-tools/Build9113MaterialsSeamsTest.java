import org.junit.Test;
import static org.junit.Assert.*;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectInfo;
import com.lumiyaviewer.lumiya.slproto.prims.TextureAnimState;
import com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntry;
import com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntryFace;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

/* BUILD 9.113 materials seams (materials desk P1-P5):
 * P1 TE parse bound to teLength (TextureAnim/particle
 * trailing blocks no longer manufacture legacy material
 * IDs or overwrite real ones), P2 TextureAnim LE floats,
 * P3 background PBR sweep deleted, P4 selection probe
 * predicate/order/cooldown/terminal, P5 reply
 * classification full-route only for answered-no-128. */
public class Build9113MaterialsSeamsTest {
    private static String src(String p) throws Exception {
        return new String(Files.readAllBytes(Paths.get(
            "../app/src/main/java/com/lumiyaviewer/lumiya/"
            + p)), "UTF-8");
    }

    /* ---- TE fixture builder ----
     * Wire shape the parser reads: texture UUID (BE),
     * then LE fields each followed by a zero face
     * bitfield (RGBA, repeatU/V, offsetU/V, rotation,
     * material byte, media byte, glow), then optional
     * field 11 (default material UUID + per-face groups). */
    private static final UUID TEX = UUID.fromString(
            "11111111-2222-3333-4444-555555555555");
    private static final UUID MAT_A = UUID.fromString(
            "aaaaaaaa-1111-2222-3333-444444444444");
    private static final UUID MAT_B = UUID.fromString(
            "bbbbbbbb-1111-2222-3333-444444444444");

    private static void putUUID(ByteBuffer b, UUID id) {
        b.order(ByteOrder.BIG_ENDIAN);
        b.putLong(id.getMostSignificantBits());
        b.putLong(id.getLeastSignificantBits());
        b.order(ByteOrder.LITTLE_ENDIAN);
    }

    private static byte[] te(UUID defaultMat, int face,
            UUID faceMat) {
        ByteBuffer b = ByteBuffer.allocate(512)
                .order(ByteOrder.LITTLE_ENDIAN);
        putUUID(b, TEX);
        b.put((byte) 0);              // texture groups end
        b.putInt(0xFFFFFFFF);         // RGBA
        b.put((byte) 0);
        b.putFloat(1.0f);             // repeatU
        b.put((byte) 0);
        b.putFloat(1.0f);             // repeatV
        b.put((byte) 0);
        b.putShort((short) 0);        // offsetU
        b.put((byte) 0);
        b.putShort((short) 0);        // offsetV
        b.put((byte) 0);
        b.putShort((short) 0);        // rotation
        b.put((byte) 0);
        b.put((byte) 0);              // material byte
        b.put((byte) 0);
        b.put((byte) 0);              // media byte
        b.put((byte) 0);
        b.put((byte) 0);              // glow
        b.put((byte) 0);
        if (defaultMat != null) {
            putUUID(b, defaultMat);   // field 11 default
            if (faceMat != null) {
                b.put((byte) (1 << face));
                putUUID(b, faceMat);
            }
            b.put((byte) 0);
        }
        byte[] out = new byte[b.position()];
        b.position(0);
        b.get(out);
        return out;
    }

    /* Scan _21 texanim block: mode 3 (ON|LOOP), face -1,
     * 1x16, start 0, length 1.0, rate 2.0 -- LE f32.
     * Pre-9.113 the TE parser read this (shifted by the
     * TE tail zeros) as legacy ID
     * 00000003-ff01-1000-0000-000000803f00. */
    private static byte[] texAnimBlock() {
        ByteBuffer b = ByteBuffer.allocate(16)
                .order(ByteOrder.LITTLE_ENDIAN);
        b.put((byte) 3);
        b.put((byte) -1);
        b.put((byte) 1);
        b.put((byte) 16);
        b.putFloat(0.0f);
        b.putFloat(1.0f);
        b.putFloat(2.0f);
        return b.array();
    }

    private static byte[] concat(byte[] a, byte[] c) {
        byte[] out = Arrays.copyOf(a, a.length + c.length);
        System.arraycopy(c, 0, out, a.length, c.length);
        return out;
    }

    private static SLTextureEntry parseBounded(byte[] wire,
            int teLength) {
        ByteBuffer b = ByteBuffer.wrap(wire)
                .order(ByteOrder.LITTLE_ENDIAN);
        SLTextureEntry entry =
                SLTextureEntry.INSTANCE.create(b, teLength);
        // P1: original limit restored for the compressed
        // caller's extra-params rewind.
        assertEquals(wire.length, b.limit());
        return entry;
    }

    private static UUID matOf(SLTextureEntry e, int face) {
        SLTextureEntryFace def = e.getDefaultTexture();
        return e.GetFace(face).getMaterialID(def);
    }

    /* ---- P1: TE bound ---- */

    @Test public void teNoMaterialPlusTexAnimBounded() {
        byte[] te = te(null, -1, null);
        byte[] wire = concat(te, texAnimBlock());
        SLTextureEntry e = parseBounded(wire, te.length);
        assertNull(e.getDefaultTexture()
                .getMaterialIDValue());
        assertNull(matOf(e, 0));
        assertNull(matOf(e, 1));
        // trailing texanim block untouched for the caller
        assertEquals(3, wire[te.length]);
        // identical to parsing the TE alone (full/terse)
        SLTextureEntry alone = parseBounded(te, te.length);
        assertEquals(alone, e);
        assertArrayEquals(alone.packByteArray(),
                e.packByteArray());
    }

    @Test public void teRealMaterialPlusTexAnimIntact() {
        // mode 3 pre-9.113 overwrote faces 0 and 1 with a
        // UUID read out of the texanim block.
        byte[] te = te(MAT_A, 1, MAT_B);
        byte[] wire = concat(te, texAnimBlock());
        SLTextureEntry e = parseBounded(wire, te.length);
        assertEquals(MAT_A, e.getDefaultTexture()
                .getMaterialIDValue());
        assertEquals(MAT_A, matOf(e, 0));
        assertEquals(MAT_B, matOf(e, 1));
        assertEquals(MAT_A, matOf(e, 2));
        assertEquals(parseBounded(te, te.length), e);
    }

    @Test public void tePlusParticlesOnlyBounded() {
        byte[] te = te(null, -1, null);
        byte[] particles = new byte[94];
        ByteBuffer.wrap(particles)
                .order(ByteOrder.LITTLE_ENDIAN).putInt(68);
        for (int i = 4; i < particles.length; i++) {
            particles[i] = (byte) (i * 37 + 11);
        }
        SLTextureEntry e = parseBounded(
                concat(te, particles), te.length);
        assertNull(e.getDefaultTexture()
                .getMaterialIDValue());
        assertNull(matOf(e, 0));
    }

    @Test public void teTruncatedField11Stops() {
        // <16 bytes of field 11 inside the bound: no
        // default ID, no throw.
        byte[] te = te(null, -1, null);
        byte[] wire = concat(te, new byte[]{
                1, 2, 3, 4, 5, 6, 7, 8});
        SLTextureEntry e = parseBounded(wire, wire.length);
        assertNull(e.getDefaultTexture()
                .getMaterialIDValue());
        // default UUID present, per-face group truncated:
        // default stands, face 1 not overwritten.
        byte[] teMat = te(MAT_A, -1, null);
        // strip the terminating zero, add bitfield + 8B
        byte[] trunc = concat(
                Arrays.copyOf(teMat, teMat.length - 1),
                new byte[]{0x02, 9, 9, 9, 9, 9, 9, 9, 9});
        SLTextureEntry e2 = parseBounded(trunc, trunc.length);
        assertEquals(MAT_A, e2.getDefaultTexture()
                .getMaterialIDValue());
        assertEquals(MAT_A, matOf(e2, 1));
    }

    @Test public void tePackRoundTrip() {
        byte[] te = te(MAT_A, 1, MAT_B);
        SLTextureEntry e = parseBounded(te, te.length);
        byte[] packed = e.packByteArray();
        SLTextureEntry back =
                parseBounded(packed, packed.length);
        assertEquals(MAT_A, back.getDefaultTexture()
                .getMaterialIDValue());
        assertEquals(MAT_B, matOf(back, 1));
        assertEquals(e, back);
        // material-less TE packs without field 11 and
        // reads back material-less (no fake ID written
        // back to the sim on an edit re-pack).
        byte[] teNone = te(null, -1, null);
        SLTextureEntry none =
                parseBounded(teNone, teNone.length);
        byte[] packedNone = none.packByteArray();
        SLTextureEntry backNone = parseBounded(
                packedNone, packedNone.length);
        assertNull(backNone.getDefaultTexture()
                .getMaterialIDValue());
        assertEquals(none, backNone);
    }

    /* ---- P2: TextureAnim LE ---- */

    @Test public void textureAnimLittleEndian() {
        TextureAnimState st = TextureAnimState.parse(
                texAnimBlock(), null, 1000000000L);
        assertNotNull(st);
        assertEquals(3, st.mode);
        assertEquals(-1, st.face);
        assertEquals(1, st.sizeX);
        assertEquals(16, st.sizeY);
        assertEquals(0.0f, st.start, 0.0f);
        assertEquals(1.0f, st.length, 0.0f);
        assertEquals(2.0f, st.rate, 0.0f);
        assertTrue(st.isOn());
        // scan _21 second family member: mode 19
        // (ON|LOOP|SMOOTH), face -1, 1x1, start/length 1.
        ByteBuffer b = ByteBuffer.allocate(16)
                .order(ByteOrder.LITTLE_ENDIAN);
        b.put((byte) 19).put((byte) -1)
                .put((byte) 1).put((byte) 1);
        b.putFloat(1.0f).putFloat(1.0f).putFloat(0.5f);
        TextureAnimState st2 = TextureAnimState.parse(
                b.array(), null, 1000000000L);
        assertEquals(19, st2.mode);
        assertEquals(1.0f, st2.start, 0.0f);
        assertEquals(1.0f, st2.length, 0.0f);
        assertEquals(0.5f, st2.rate, 0.0f);
        assertTrue(st2.isSmooth());
    }

    /* ---- P4: selection predicate / state / cooldown ---- */

    @Test public void selectionPredicateMapCensusOnly() {
        // pure-PBR signature (shiny 0, no legacy ID) is
        // probed: predicate inputs are map + census only.
        assertTrue(SLObjectInfo
                .needsRenderMaterialRecoveryForSelection(
                        null, null));
        assertTrue(SLObjectInfo
                .needsRenderMaterialRecoveryForSelection(
                        new HashMap<Integer, UUID>(),
                        "32:16;112:4;"));
        HashMap<Integer, UUID> held =
                new HashMap<>();
        held.put(0, MAT_A);
        assertFalse(SLObjectInfo
                .needsRenderMaterialRecoveryForSelection(
                        held, null));
        assertFalse(SLObjectInfo
                .needsRenderMaterialRecoveryForSelection(
                        null, "32:16;128:24;"));
    }

    @Test public void selectionTerminalAndCooldown() {
        // state codes: queued 0, awaiting 1,
        // answered-no-128 2, landed 3, terminal 4.
        assertEquals("awaiting-reply",
                SLAgentCircuit.pbrRecoveryStateName(1));
        assertEquals("answered-no-128-terminal",
                SLAgentCircuit.pbrRecoveryStateName(4));
        // terminal/attempt-exhausted never blocks (P4)
        assertTrue(SLAgentCircuit
                .pbrSelectionStateAllows(-1));
        assertTrue(SLAgentCircuit
                .pbrSelectionStateAllows(0));
        assertTrue(SLAgentCircuit
                .pbrSelectionStateAllows(2));
        assertTrue(SLAgentCircuit
                .pbrSelectionStateAllows(4));
        assertFalse(SLAgentCircuit
                .pbrSelectionStateAllows(1));
        assertFalse(SLAgentCircuit
                .pbrSelectionStateAllows(3));
        // 60 s cooldown is the only bound: first probe
        // and re-pick after cooldown fire, immediate
        // refire does not.
        long now = 100000000L;
        assertTrue(SLAgentCircuit
                .pbrSelectionProbeAllowed(0L, now));
        assertFalse(SLAgentCircuit
                .pbrSelectionProbeAllowed(now, now));
        assertFalse(SLAgentCircuit
                .pbrSelectionProbeAllowed(now, now + 59999L));
        assertTrue(SLAgentCircuit
                .pbrSelectionProbeAllowed(now, now + 60000L));
    }

    @Test public void pickedPrimFirstThenTreeCap() {
        List<String> tree = Arrays.asList(
                "root", "a", "cabinet", "b", "cabinet");
        assertEquals(Arrays.asList(
                "cabinet", "root", "a", "b"),
                SLAgentCircuit.pbrPickedFirst("cabinet", tree));
        assertEquals(Arrays.asList("root", "a", "cabinet", "b"),
                SLAgentCircuit.pbrPickedFirst(null, tree));
        assertEquals(Arrays.asList("picked", "root", "a"),
                SLAgentCircuit.pbrPickedFirst("picked",
                        Arrays.asList("root", "a")));
        // cap 32 retained, picked prim inside it even
        // when it is last in tree order.
        List<Integer> big = new ArrayList<>();
        for (int i = 0; i < 64; i++) big.add(i);
        List<Integer> ordered =
                SLAgentCircuit.pbrPickedFirst(63, big);
        assertEquals(64, ordered.size());
        assertEquals(Integer.valueOf(63), ordered.get(0));
        assertEquals(32, ordered.subList(0,
                SLAgentCircuit.PBR_SELECTION_MAX_PRIMS)
                .size());
        assertTrue(ordered.subList(0,
                SLAgentCircuit.PBR_SELECTION_MAX_PRIMS)
                .contains(63));
    }

    /* ---- P5: reply classification route ---- */

    @Test public void replyClassificationRoute() {
        // landed 3 either route when 128 carried;
        // compressed-no128 stays awaiting 1;
        // full-no128 terminal 4.
        assertEquals(3, SLAgentCircuit
                .pbrRecoveryStateAfterReply(true, true));
        assertEquals(3, SLAgentCircuit
                .pbrRecoveryStateAfterReply(true, false));
        assertEquals(1, SLAgentCircuit
                .pbrRecoveryStateAfterReply(false, false));
        assertEquals(4, SLAgentCircuit
                .pbrRecoveryStateAfterReply(false, true));
        // desk sequence: compressed-no128 then
        // full-with128 -> landed (selectionReplies128
        // attribution is kept by the awaiting stay).
        int state = SLAgentCircuit
                .pbrRecoveryStateAfterReply(false, false);
        assertEquals(1, state);
        state = SLAgentCircuit
                .pbrRecoveryStateAfterReply(true, true);
        assertEquals(3, state);
        // compressed-no128 then full-no128 -> terminal
        // exactly once (the compressed delivery did not
        // classify).
        state = SLAgentCircuit
                .pbrRecoveryStateAfterReply(false, false);
        assertEquals(1, state);
        state = SLAgentCircuit
                .pbrRecoveryStateAfterReply(false, true);
        assertEquals(4, state);
    }

    /* ---- P3/P4/P5 wiring fences ---- */

    @Test public void backgroundSweepDeletedSourceShape()
            throws Exception {
        String circuit = src("slproto/SLAgentCircuit.java");
        // no background admission/queueing anywhere
        assertFalse(circuit.contains(
                "needsRenderMaterialRecoveryBackground"));
        assertFalse(circuit.contains("queuePbrRecovery("));
        assertFalse(circuit.contains("pbrAdmission("));
        assertFalse(circuit.contains("pbrRecoveryPending"));
        // flush is the documented no-op
        assertTrue(circuit.contains(
                "BUILD 9.113 (P3): no-op"));
        // route passed at both call sites (P5)
        assertTrue(circuit.contains(
                "noteRenderMaterialRecoveryCandidate(sLObjectInfo, true)"));
        assertTrue(circuit.contains(
                "noteRenderMaterialRecoveryCandidate(sLObjectInfo, false)"));
        // selection: picked-first + new predicate
        assertTrue(circuit.contains(
                "pbrPickedFirst(picked, tree)"));
        assertTrue(circuit.contains(
                ".needsRenderMaterialRecoveryForSelection()"));
        assertFalse(circuit.contains("probeMode"));
        // preservation defence untouched (P3)
        String obj = src("slproto/objects/SLObjectInfo.java");
        assertTrue(obj.contains("preserveRenderMaterialIDs(next,"));
        assertFalse(obj.contains("pbrBackgroundSignature"));
        assertFalse(obj.contains("legacyOrShiny"));
        // re-pick refires: no pick-change gate, picked
        // prim passed through (P4)
        String renderer = src("render/WorldViewRenderer.java");
        assertFalse(renderer.contains(
                "changed && objectInfo != null"));
        assertTrue(renderer.contains(
                "root != null ? root : objectInfo,\n"
                        + "                            objectInfo)"));
    }

    @Test public void teBoundAndTexAnimSourceShape()
            throws Exception {
        String te = src("slproto/textures/SLTextureEntry.java");
        assertTrue(te.contains(
                "private SLTextureEntry(ByteBuffer byteBuffer, int length)"));
        assertTrue(te.contains("byteBuffer.remaining() >= 16"));
        assertTrue(te.contains(
                "byteBuffer.limit(originalLimit);"));
        // no ID-pattern filter (desk: fix the bound);
        // the fake-ID family is named in the P1 comment
        // only, never matched against in code.
        assertFalse(te.contains("startsWith(\"0000"));
        assertFalse(te.contains("fromString(\"00000003"));
        String anim = src("slproto/prims/TextureAnimState.java");
        assertTrue(anim.contains("leFloat(raw, 4)"));
        assertFalse(anim.contains("beFloat"));
    }
}
