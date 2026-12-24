import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectInfo;
import com.lumiyaviewer.lumiya.slproto.prims.TextureAnimState;
import java.io.File;
import java.lang.reflect.Field;
import sun.misc.Unsafe;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;

/* BUILD 9.121 seams. Two convictions:
 * (1) Dev button missing in 9.120-dev: dex carried
 * DevScan/lumiya-dev-scans/9.120-dev but no caller --
 * the 9.120 devsync copied clean WorldViewActivity
 * over the dev tree, wiping the Dev button hook
 * (same overwrite as pre-9.116). 9.121 devsync
 * re-applies the hook after copying and verifies
 * it; this test pins hook presence in whichever
 * tree carries DevScan.java, and its absence in
 * the clean tree.
 * (2) Snow frozen TextureAnim (scan _43, '1 Prim
 * Mesh Snow by Felix'): compressed route read the
 * 16-byte block at teEnd, but the wire carries a
 * U32 length prefix (16) first, shifting every
 * field by 4: mode 0x10 (SMOOTH, no ON), face 0,
 * length 0 -- never animated. Fix validates the
 * prefix, reads the block at teEnd+4, and moves
 * the 0x400 particle offset +16 -> +20 when 0x40
 * is present (particle-only unchanged).
 * Rig only; no device claim. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, manifest = Config.NONE)
public class Build9121SeamsTest {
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

    /* Exact snow field from scan _43, length-prefixed:
     * 10 00 00 00 | 13 ff 00 00 | start 0.0 |
     * length 1.0 | rate. Rate was past the 16 bytes
     * the old read captured; 0.5 chosen here. */
    private static byte[] snowField() {
        return new byte[] {
            0x10, 0x00, 0x00, 0x00,
            0x13, (byte) 0xff, 0x00, 0x00,
            0x00, 0x00, 0x00, 0x00,
            0x00, 0x00, (byte) 0x80, 0x3f,
            0x00, 0x00, 0x00, 0x3f };
    }
    private static ByteBuffer atTeEnd(byte[] field,
            int teEnd, int tail) {
        ByteBuffer b = ByteBuffer.allocate(
                teEnd + field.length + tail);
        b.order(ByteOrder.LITTLE_ENDIAN);
        for (int k = 0; k < teEnd; k++) b.put(k, (byte) 0x5a);
        for (int k = 0; k < field.length; k++) {
            b.put(teEnd + k, field[k]);
        }
        return b;
    }

    @Test public void snowCompressedBlockParses() {
        byte[] field = snowField();
        int teEnd = 8;
        ByteBuffer b = atTeEnd(field, teEnd, 0);
        byte[] block = SLObjectInfo
            .compressedTextureAnimBlock(b, teEnd);
        assertNotNull(block);
        assertArrayEquals(
            Arrays.copyOfRange(field, 4, 20), block);
        TextureAnimState a = TextureAnimState.parse(
            block, null, 1_000_000_000L);
        assertNotNull(a);
        assertEquals(0x13, a.mode);
        assertTrue((a.mode & TextureAnimState.MODE_ON) != 0);
        assertTrue((a.mode & TextureAnimState.MODE_LOOP) != 0);
        assertTrue((a.mode
                & TextureAnimState.MODE_SMOOTH) != 0);
        assertTrue(a.isOn());
        assertEquals(-1, a.face);
        assertEquals(0, a.sizeX);
        assertEquals(0, a.sizeY);
        assertEquals(0f, a.start, 0f);
        assertEquals(1f, a.length, 0f);
        assertEquals(0.5f, a.rate, 0f);
        // It actually advances: SMOOTH counter after
        // 1 s at rate 0.5, length 1 looped.
        TextureAnimState.Frame f =
            a.evaluate(2_000_000_000L);
        assertEquals(TextureAnimState.RESULT_TRANSLATE,
                f.result);
        assertEquals(0.5f, f.frameCounter, 0.001f);
        // The old read (block at teEnd, prefix eaten
        // as mode/face/size) reproduces scan _43:
        // mode 16, face 0, length 0, rate 1.0, frozen.
        TextureAnimState old = TextureAnimState.parse(
            Arrays.copyOfRange(field, 0, 16), null,
            1_000_000_000L);
        assertEquals(16, old.mode);
        assertEquals(0, old.face);
        assertEquals(0f, old.length, 0f);
        assertEquals(1f, old.rate, 0f);
        assertFalse(old.isOn());
        assertEquals(0, old.evaluate(2_000_000_000L).result);
    }

    @Test public void malformedPrefixKeepsHeldState()
            throws Exception {
        int teEnd = 4;
        // Length != 16: malformed, never a misparse.
        for (int len : new int[] {0, 15, 17, -1}) {
            byte[] field = snowField();
            field[0] = (byte) len;
            field[1] = (byte) (len >> 8);
            field[2] = (byte) (len >> 16);
            field[3] = (byte) (len >> 24);
            assertNull("len=" + len, SLObjectInfo
                .compressedTextureAnimBlock(
                    atTeEnd(field, teEnd, 0), teEnd));
        }
        // Truncated / unlocatable.
        assertNull(SLObjectInfo.compressedTextureAnimBlock(
            atTeEnd(snowField(), teEnd, 0), -1));
        assertNull(SLObjectInfo.compressedTextureAnimBlock(
            null, teEnd));
        ByteBuffer shortBuf = ByteBuffer.allocate(teEnd + 10);
        assertNull(SLObjectInfo.compressedTextureAnimBlock(
            shortBuf, teEnd));
        // Held-state semantics: present-but-malformed
        // keeps the live anim and counts malformed;
        // absent clears (Firestorm parity).
        Field uf = Unsafe.class.getDeclaredField("theUnsafe");
        uf.setAccessible(true);
        SLObjectInfo o = (SLObjectInfo) ((Unsafe) uf.get(null))
            .allocateInstance(
                com.lumiyaviewer.lumiya.slproto.objects
                    .SLObjectPrimInfo.class);
        byte[] block = SLObjectInfo
            .compressedTextureAnimBlock(
                atTeEnd(snowField(), teEnd, 0), teEnd);
        o.applyCompressedTextureAnim(true, block);
        assertNotNull(o.textureAnim);
        assertEquals(0x13, o.textureAnim.mode);
        assertEquals("compressed", o.texAnimLastRoute);
        o.applyCompressedTextureAnim(true, null);
        assertNotNull(o.textureAnim);
        assertEquals(1, o.texAnimMalformed);
        assertEquals("compressed-malformed",
                o.texAnimLastRoute);
        o.applyCompressedTextureAnim(false, null);
        assertNull(o.textureAnim);
        assertEquals(1, o.texAnimClears);
    }

    @Test public void particleOffsetAfterAnim() {
        int teEnd = 12;
        // 0x40 present: particle block at teEnd+20
        // (U32 prefix + 16), not teEnd+16.
        assertEquals(teEnd + 20, SLObjectInfo
            .compressedParticleBlockOffset(teEnd, true));
        // Particle-only (no 0x40): unchanged.
        assertEquals(teEnd, SLObjectInfo
            .compressedParticleBlockOffset(teEnd, false));
        // Wire shape: snow field then a 94-byte
        // particle block headed by int 68 validates
        // at the new offset (remaining 94, getInt 68),
        // and would not at the old +16 offset.
        ByteBuffer b = atTeEnd(snowField(), teEnd, 94);
        int pos = SLObjectInfo
            .compressedParticleBlockOffset(teEnd, true);
        b.putInt(pos, 68);
        assertEquals(94, b.capacity() - pos);
        assertEquals(68, b.getInt(pos));
        assertTrue(b.getInt(teEnd + 16) != 68
                || b.capacity() - (teEnd + 16) > 98);
        // Particle-only shape still validates at teEnd.
        ByteBuffer p = ByteBuffer.allocate(teEnd + 94);
        p.order(ByteOrder.LITTLE_ENDIAN);
        int ppos = SLObjectInfo
            .compressedParticleBlockOffset(teEnd, false);
        p.putInt(ppos, 68);
        assertEquals(94, p.capacity() - ppos);
        assertEquals(68, p.getInt(ppos));
    }

    @Test public void snowWiringPinned() throws Exception {
        String p = "slproto/objects/SLObjectInfo.java";
        pin(p, "compressedTextureAnimBlock(\n"
                + "                        byteBuffer, teEnd)");
        pin(p, "compressedParticleBlockOffset(\n"
                + "                        teEnd, (i & 64) != 0)");
        pin(p, "len != TextureAnimState.WIRE_LENGTH");
        assertFalse(src(p).contains("pos += 16"));
        assertFalse(src(p).contains("teEnd + 16"));
    }

    @Test public void devHookPresencePin() throws Exception {
        String wva = "ui/render/WorldViewActivity.java";
        boolean devTree = new File(
            J + "ui/render/DevScan.java").exists();
        if (!devTree) {
            // Clean tree: no dev tool, no hook, ever.
            assertFalse(src(wva).contains("DevScan"));
            assertFalse(src(wva).contains("devScanButton"));
            assertFalse(src(wva)
                .contains("setupDevScanButton"));
            return;
        }
        // Dev tree: the hook must be wired, not just
        // DevScan.java present (9.120-dev failure:
        // class shipped, caller wiped by devsync).
        pin(wva, "private android.widget.Button devScanButton;");
        pin(wva, "setupDeselectButton();\n"
                + "        setupDevScanButton();");
        pin(wva, "gateView951(this.devScanButton, otherGated, invisible);");
        pin(wva, "DevScan.devButtonVisible(hasPicked, hasCircuit, this.isDragging)");
        pin(wva, "private void setupDevScanButton()");
        pin(wva, "button.setText(\"Dev\");");
        pin(wva, "\"Dev scan menu\"");
        pin(wva, "row.addView(button, row.indexOfChild(this.deselectButton));");
        pin(wva, "private void onDevScanButton()");
        pin(wva, "DevScan.SCAN_LABELS");
        pin(wva, "private void runDevScan(final int type,");
        pin(wva, "DevScan.buildScan(type, picked,");
        pin(wva, "DevScan.appendToFile(appCtx, text)");
        pin(wva, "private String devScanSessionContext()");
        // Exactly one hook (devsync must not stack it).
        String s = src(wva);
        assertEquals(1, s.split("setupDevScanButton\\(\\);", -1).length - 1);
        assertEquals(1, s.split("private void setupDevScanButton", -1).length - 1);
    }
}
