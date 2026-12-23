import static org.junit.Assert.*;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import java.nio.file.*;
import com.lumiyaviewer.lumiya.render.avatar.DrawableAttachments;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectPrimInfo;
import com.lumiyaviewer.lumiya.slproto.prims.TextureAnimState;
import com.lumiyaviewer.lumiya.render.glres.textures.AlphaMaskPolicy;
import com.lumiyaviewer.lumiya.res.textures.TexturePriorityHints;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectInfo;
import com.lumiyaviewer.lumiya.slproto.prims.FaceMaterial;
import com.lumiyaviewer.lumiya.slproto.prims.GLTFMaterial;
import java.util.UUID;

/* BUILD 9.110 alpha seams: TextureAnim wire parse,
 * Firestorm animator port (grid/smooth/ping-pong/
 * reverse/rotate/scale/rate-0), reset semantics,
 * clear-on-absent, UV matrix TE fallback, stable
 * descending-root blend order. Rig only; device
 * verdict pending. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, manifest = Config.NONE)
public class Build9110AlphaSeamsTest {
    private static final long T0 = 1_000_000_000L;
    private static final long SEC = 1_000_000_000L;

    private static byte[] wire(int mode, int face,
            int sizeX, int sizeY, float start,
            float length, float rate) {
        byte[] d = new byte[16];
        d[0] = (byte) mode;
        d[1] = (byte) face;
        d[2] = (byte) sizeX;
        d[3] = (byte) sizeY;
        putLe(d, 4, start); // 9.113 LE wire floats
        putLe(d, 8, length);
        putLe(d, 12, rate);
        return d;
    }

    private static void putLe(byte[] d, int off, float v) {
        int bits = Float.floatToIntBits(v);
        d[off] = (byte) bits;
        d[off + 1] = (byte) (bits >>> 8);
        d[off + 2] = (byte) (bits >>> 16);
        d[off + 3] = (byte) (bits >>> 24);
    }

    private static TextureAnimState parse(int mode,
            int face, int sx, int sy, float start,
            float length, float rate) {
        return TextureAnimState.parse(
                wire(mode, face, sx, sy, start, length,
                        rate), null, T0);
    }

    private static String src(String p) throws Exception {
        return new String(Files.readAllBytes(Paths.get(
                "../app/src/main/java/com/lumiyaviewer/"
                + "lumiya/" + p)), "UTF-8");
    }

    @Test public void wireParse() {
        TextureAnimState a = parse(
                TextureAnimState.MODE_ON
                        | TextureAnimState.MODE_LOOP
                        | TextureAnimState.MODE_SMOOTH,
                -1, 4, 2, 1.5f, 8f, 2.25f);
        assertEquals(19, a.mode);
        assertEquals(-1, a.face);
        assertEquals(4, a.sizeX);
        assertEquals(2, a.sizeY);
        assertEquals(1.5f, a.start, 0f);
        assertEquals(8f, a.length, 0f);
        assertEquals(2.25f, a.rate, 0f);
        assertTrue(a.isOn());
        assertTrue(a.isSmooth());
        assertNull(TextureAnimState.parse(null, null, T0));
        assertNull(TextureAnimState.parse(
                new byte[15], null, T0));
        assertNull(TextureAnimState.parse(
                new byte[0], null, T0));
    }

    @Test public void gridTranslateAndLoop() {
        TextureAnimState a = parse(
                TextureAnimState.MODE_ON
                        | TextureAnimState.MODE_LOOP,
                -1, 4, 2, 0f, 0f, 1f);
        TextureAnimState.Frame f0 = a.evaluate(T0);
        assertEquals(TextureAnimState.RESULT_TRANSLATE
                | TextureAnimState.RESULT_SCALE,
                f0.result);
        assertEquals(-0.375f, f0.offS, 1e-6f);
        assertEquals(0.25f, f0.offT, 1e-6f);
        assertEquals(0.25f, f0.scaleS, 1e-6f);
        assertEquals(0.5f, f0.scaleT, 1e-6f);
        // frame 5: x=1, y=1
        TextureAnimState.Frame f5 =
                a.evaluate(T0 + 5 * SEC + SEC / 5);
        assertEquals(5f, f5.frameCounter, 1e-6f);
        assertEquals(-0.125f, f5.offS, 1e-6f);
        assertEquals(-0.25f, f5.offT, 1e-6f);
        // loop wraps at 8 frames
        TextureAnimState.Frame fw =
                a.evaluate(T0 + 8 * SEC + SEC / 10);
        assertEquals(0f, fw.frameCounter, 1e-6f);
    }

    @Test public void smoothScroll() {
        TextureAnimState a = parse(
                TextureAnimState.MODE_ON
                        | TextureAnimState.MODE_SMOOTH
                        | TextureAnimState.MODE_LOOP,
                -1, 1, 1, 0f, 1f, 0.5f);
        TextureAnimState.Frame f = a.evaluate(T0 + SEC);
        assertEquals(0.5f, f.frameCounter, 1e-6f);
        assertEquals(0.5f, f.offS, 1e-6f);
        assertEquals(0f, f.offT, 1e-6f);
    }

    @Test public void pingPongAndReverse() {
        TextureAnimState pp = parse(
                TextureAnimState.MODE_ON
                        | TextureAnimState.MODE_LOOP
                        | TextureAnimState.MODE_PING_PONG,
                -1, 4, 1, 0f, 4f, 1f);
        assertEquals(3f, pp.evaluate(T0 + 3 * SEC)
                .frameCounter, 1e-6f);
        assertEquals(2f, pp.evaluate(T0 + 4 * SEC)
                .frameCounter, 1e-6f);
        assertEquals(1f, pp.evaluate(T0 + 5 * SEC)
                .frameCounter, 1e-6f);
        assertEquals(0f, pp.evaluate(T0 + 6 * SEC)
                .frameCounter, 1e-6f);

        TextureAnimState rev = parse(
                TextureAnimState.MODE_ON
                        | TextureAnimState.MODE_REVERSE,
                -1, 4, 1, 0f, 4f, 1f);
        assertEquals(3f, rev.evaluate(T0).frameCounter,
                1e-6f);
        assertEquals(2f, rev.evaluate(T0 + SEC)
                .frameCounter, 1e-6f);
        // non-loop clamps at the end
        assertEquals(0f, rev.evaluate(T0 + 30 * SEC)
                .frameCounter, 1e-6f);
    }

    @Test public void rotateAndScale() {
        TextureAnimState rot = parse(
                TextureAnimState.MODE_ON
                        | TextureAnimState.MODE_SMOOTH
                        | TextureAnimState.MODE_ROTATE
                        | TextureAnimState.MODE_LOOP,
                -1, 1, 1, 0f, (float) (2 * Math.PI),
                (float) Math.PI);
        TextureAnimState.Frame fr =
                rot.evaluate(T0 + SEC / 2);
        assertEquals(TextureAnimState.RESULT_ROTATE,
                fr.result);
        assertEquals((float) (Math.PI / 2), fr.rot,
                1e-5f);

        TextureAnimState sc = parse(
                TextureAnimState.MODE_ON
                        | TextureAnimState.MODE_SMOOTH
                        | TextureAnimState.MODE_SCALE
                        | TextureAnimState.MODE_PING_PONG
                        | TextureAnimState.MODE_LOOP,
                -1, 1, 1, 1f, 2f, 1f);
        assertEquals(2f, sc.evaluate(T0 + SEC).scaleS,
                1e-6f);
        assertEquals(3f, sc.evaluate(T0 + 2 * SEC).scaleS,
                1e-6f);
        assertEquals(2f, sc.evaluate(T0 + 3 * SEC).scaleS,
                1e-6f);
    }

    @Test public void rateZeroAndOff() {
        TextureAnimState a = parse(
                TextureAnimState.MODE_ON,
                -1, 2, 2, 1f, 4f, 0f);
        TextureAnimState.Frame f =
                a.evaluate(T0 + 100 * SEC);
        assertEquals(1f, f.frameCounter, 1e-6f);
        assertEquals(0.25f, f.offS, 1e-6f);
        assertEquals(0.25f, f.offT, 1e-6f);

        TextureAnimState off = parse(
                TextureAnimState.MODE_LOOP,
                -1, 2, 2, 0f, 4f, 1f);
        assertEquals(0, off.evaluate(T0 + SEC).result);
    }

    @Test public void resetSemantics() {
        // prior non-SMOOTH: replacement resets timer
        TextureAnimState prior = parse(
                TextureAnimState.MODE_ON
                        | TextureAnimState.MODE_LOOP,
                -1, 4, 1, 0f, 4f, 1f);
        TextureAnimState next = TextureAnimState.parse(
                wire(TextureAnimState.MODE_ON
                        | TextureAnimState.MODE_LOOP,
                        -1, 4, 1, 0f, 4f, 1f),
                prior, T0 + 5 * SEC);
        assertEquals(T0 + 5 * SEC, next.timerStartNanos);
        assertEquals(0f, next.evaluate(T0 + 5 * SEC)
                .frameCounter, 1e-6f);

        // prior SMOOTH: counter carries, new rate
        // applies to increments only
        TextureAnimState smooth = parse(
                TextureAnimState.MODE_ON
                        | TextureAnimState.MODE_SMOOTH
                        | TextureAnimState.MODE_LOOP,
                -1, 1, 1, 0f, 100f, 1f);
        TextureAnimState carried = TextureAnimState.parse(
                wire(TextureAnimState.MODE_ON
                        | TextureAnimState.MODE_SMOOTH
                        | TextureAnimState.MODE_LOOP,
                        -1, 1, 1, 0f, 100f, 2f),
                smooth, T0 + 2 * SEC);
        assertEquals(T0, carried.timerStartNanos);
        assertEquals(2.0, carried.smoothBaseCounter,
                1e-9);
        assertEquals(4f, carried.evaluate(T0 + 3 * SEC)
                .frameCounter, 1e-6f);

        // prior SMOOTH -> non-SMOOTH keeps timer origin
        TextureAnimState toGrid = TextureAnimState.parse(
                wire(TextureAnimState.MODE_ON
                        | TextureAnimState.MODE_LOOP,
                        -1, 4, 1, 0f, 100f, 1f),
                smooth, T0 + 2 * SEC);
        assertEquals(T0, toGrid.timerStartNanos);
    }

    @Test public void faceScope() {
        TextureAnimState all = parse(
                TextureAnimState.MODE_ON, -1, 1, 1,
                0f, 1f, 1f);
        assertTrue(all.appliesToFace(0, 8));
        assertTrue(all.appliesToFace(7, 8));
        TextureAnimState f2 = parse(
                TextureAnimState.MODE_ON, 2, 1, 1,
                0f, 1f, 1f);
        assertTrue(f2.appliesToFace(2, 8));
        assertFalse(f2.appliesToFace(0, 8));
        // out of range face = all faces (Firestorm)
        assertTrue(f2.appliesToFace(0, 2));
        assertTrue(f2.appliesToFace(1, 2));
    }

    @Test public void uvMatrixTeFallback() {
        // ROTATE frame: offset/repeat fall back to TE
        TextureAnimState rot = parse(
                TextureAnimState.MODE_ON
                        | TextureAnimState.MODE_ROTATE,
                -1, 1, 1, 0f, 1f, 0f);
        float[] m = new float[16];
        TextureAnimState.buildUvMatrix(rot.evaluate(T0),
                0.25f, -0.1f, 2f, 3f, 9f, m, 0);
        assertEquals(2f, m[0], 1e-6f);
        assertEquals(3f, m[5], 1e-6f);
        assertEquals(-0.25f, m[12], 1e-6f);
        assertEquals(-1.1f, m[13], 1e-6f);
        assertEquals(1f, m[15], 0f);

        // grid frame 0 of 4x2, TE rotation 0 fallback:
        // u' = 0.25u, v' = 0.5v + 0.5 (top-left cell)
        TextureAnimState grid = parse(
                TextureAnimState.MODE_ON
                        | TextureAnimState.MODE_LOOP,
                -1, 4, 2, 0f, 0f, 1f);
        TextureAnimState.buildUvMatrix(grid.evaluate(T0),
                0.9f, 0.9f, 7f, 7f, 0f, m, 0);
        assertEquals(0.25f, m[0], 1e-6f);
        assertEquals(0.5f, m[5], 1e-6f);
        assertEquals(0f, m[12], 1e-6f);
        assertEquals(0.5f, m[13], 1e-6f);
    }

    @Test public void storageClearAndCounters() {
        SLObjectPrimInfo o = new SLObjectPrimInfo();
        byte[] block = wire(TextureAnimState.MODE_ON
                | TextureAnimState.MODE_LOOP
                | TextureAnimState.MODE_SMOOTH,
                -1, 4, 2, 0f, 8f, 1f);
        o.applyTextureAnim(block, "full");
        assertNotNull(o.getTextureAnim());
        assertEquals(1, o.texAnimDeliveries);
        // absent clears
        o.applyTextureAnim(null, "full");
        assertNull(o.getTextureAnim());
        assertEquals(1, o.texAnimClears);
        // compressed present applies
        o.applyCompressedTextureAnim(true, block);
        assertNotNull(o.getTextureAnim());
        // compressed malformed keeps held state
        o.applyCompressedTextureAnim(true, null);
        assertNotNull(o.getTextureAnim());
        assertEquals(1, o.texAnimMalformed);
        // compressed absent flag clears
        o.applyCompressedTextureAnim(false, null);
        assertNull(o.getTextureAnim());
        assertEquals(2, o.texAnimClears);
    }

    @Test public void blendOrderByRoot() {
        assertArrayEquals(new int[]{3, 4, 2, 5, 0, 1},
                DrawableAttachments.pass2OrderByRoot(
                        new int[]{0, 0, 1, 2, 2, 1}));
        // single root: stable, NOT reversed (9.109
        // reverse-whole-list flipped child order)
        assertArrayEquals(new int[]{0, 1, 2, 3},
                DrawableAttachments.pass2OrderByRoot(
                        new int[]{0, 0, 0, 0}));
        assertArrayEquals(new int[]{},
                DrawableAttachments.pass2OrderByRoot(
                        new int[]{}));
    }

    @Test public void wiringPins() throws Exception {
        String obj = src("slproto/objects/SLObjectInfo.java");
        assertTrue(obj.contains(
                "applyTextureAnim(objectData.TextureAnim"));
        assertTrue(obj.contains(
                "applyCompressedTextureAnim(true, animBlock)"));
        assertTrue(obj.contains(
                "applyCompressedTextureAnim(false, null)"));

        String prim = src("render/drawable/DrawablePrim.java");
        assertTrue(prim.contains("animMatrixFor"));
        assertTrue(prim.contains(
                "DrawRigged30(RenderContext renderContext, int i, TextureAnimState anim)"));
        assertTrue(prim.contains(
                "no face-run merge under a"));

        String dobj = src("render/DrawableObject.java");
        assertTrue(dobj.contains(
                "this.objInfo.getTextureAnim()"));

        String att = src(
                "render/avatar/DrawableAttachments.java");
        assertTrue(att.contains("sortedKeys(multimap)"));
        assertTrue(att.contains("pass2Order(ordinary, PASS2_SLOT_ORDINARY)"));
        assertTrue(att.contains("pass2Order(cavDrawn, PASS2_SLOT_CAV)"));
        assertTrue(att.contains(
                "non-rigged worn alpha gets a"));
        // LaraX LEQUAL fence intact
        assertTrue(att.contains("GLES30.glDepthFunc(515)"));
        assertTrue(att.contains("GLES20.glDepthFunc(515)"));

        // 9.29 HUD fence: HUD still draws pass 3
        String hud = src("render/avatar/DrawableHUD.java");
        assertTrue(hud.contains("Draw(renderContext, 3)"));
    }

    /* BUILD 9.110 worn-PBR (Yoshidino 19:18): TE alpha
     * 0 under a MASK glTF material must not kill the
     * face. baseColorFactor replaces TE colour
     * (Firestorm llface mBaseColor), PBR tint-0 pools
     * by alphaMode, priority hints keep the closest
     * bucket, and the record carries base colour /
     * asset identity for the dev scanner. */
    private static float tintChannel(int stored, int shift) {
        return (255 - ((stored >> shift) & 255)) / 255.0f;
    }

    @Test public void pbrTintReplacesTeColour() {
        float[] green = {0.2f, 0.8f, 0.1f, 1.0f};
        int mask = SLObjectInfo.pbrEffectiveTintRGBA(
                green, GLTFMaterial.ALPHA_MODE_MASK);
        assertEquals(0.2f, tintChannel(mask, 0), 0.01f);
        assertEquals(0.8f, tintChannel(mask, 8), 0.01f);
        assertEquals(0.1f, tintChannel(mask, 16), 0.01f);
        // factor alpha 1: NOT the TE-alpha-0 product
        assertEquals(1.0f, tintChannel(mask, 24), 0.01f);
        // OPAQUE ignores factor alpha (Correction 30),
        // without mutating the material's array
        float[] opaque = {1f, 1f, 1f, 0f};
        int op = SLObjectInfo.pbrEffectiveTintRGBA(
                opaque, GLTFMaterial.ALPHA_MODE_OPAQUE);
        assertEquals(1.0f, tintChannel(op, 24), 0.01f);
        assertEquals(0f, opaque[3], 0f);
        // BLEND/MASK keep factor alpha
        float[] blend = {1f, 1f, 1f, 0.5f};
        assertEquals(0.5f, tintChannel(
                SLObjectInfo.pbrEffectiveTintRGBA(blend,
                        GLTFMaterial.ALPHA_MODE_BLEND), 24),
                0.01f);
        assertEquals(0.5f, tintChannel(
                SLObjectInfo.pbrEffectiveTintRGBA(blend,
                        GLTFMaterial.ALPHA_MODE_MASK), 24),
                0.01f);
    }

    @Test public void pbrTintZeroPoolsByAlphaMode() {
        // Yoshidino shape: MASK cutoff 1.0, tintAlpha 0
        assertEquals(1, AlphaMaskPolicy.pbrTintAlphaZeroMask(
                GLTFMaterial.ALPHA_MODE_MASK,
                0f, 1, true, false, false, false));
        assertEquals(1, AlphaMaskPolicy.pbrTintAlphaZeroMask(
                GLTFMaterial.ALPHA_MODE_OPAQUE,
                0f, 1, true, false, false, false));
        assertEquals(2, AlphaMaskPolicy.pbrTintAlphaZeroMask(
                GLTFMaterial.ALPHA_MODE_BLEND,
                0f, 2, true, false, false, false));
        // highlight outline, shadow/glow-source keep
        // the 9.105 answers
        assertEquals(3, AlphaMaskPolicy.pbrTintAlphaZeroMask(
                1, 0f, 3, true, false, true, false));
        assertEquals(0, AlphaMaskPolicy.pbrTintAlphaZeroMask(
                1, 0f, 1, true, false, false, true));
        assertEquals(0, AlphaMaskPolicy.pbrTintAlphaZeroMask(
                1, 0f, 1, true, true, false, false));
        assertEquals(1, AlphaMaskPolicy.pbrTintAlphaZeroMask(
                1, 0.5f, 1, true, true, false, false));
        // non-PBR authored-hidden fence unchanged
        assertEquals(0, AlphaMaskPolicy.tintAlphaZeroMask(
                0f, 1, true, false, false, false));
    }

    @Test public void faceMaterialCarriesBaseColour() {
        GLTFMaterial m = new GLTFMaterial();
        m.setAlphaMode(GLTFMaterial.ALPHA_MODE_MASK);
        m.setAlphaCutoff(1.0f);
        m.getBaseColorFactor()[0] = 0.2f;
        m.getBaseColorFactor()[1] = 0.8f;
        UUID tex = UUID.randomUUID();
        UUID asset = UUID.randomUUID();
        m.setBaseColorTexture(tex);
        FaceMaterial fm = FaceMaterial.fromPBR(m, asset, true);
        assertTrue(fm.pbr);
        assertEquals(asset, fm.pbrMaterialID);
        assertTrue(fm.pbrResolved);
        assertEquals(tex, fm.baseColorTexture);
        assertEquals(0.2f, fm.baseColorFactor[0], 0f);
        assertEquals(0.8f, fm.baseColorFactor[1], 0f);
        // record owns a clone, not the material array
        m.getBaseColorFactor()[0] = 9f;
        assertEquals(0.2f, fm.baseColorFactor[0], 0f);
        // placeholder shape: unresolved, no asset state
        FaceMaterial ph = FaceMaterial.fromPBR(
                new GLTFMaterial(), asset, false);
        assertFalse(ph.pbrResolved);
        assertNull(ph.baseColorTexture);
        // shiny synthesis carries no PBR identity
        FaceMaterial shiny = FaceMaterial.fromShiny(1);
        assertNull(shiny.baseColorFactor);
        assertNull(shiny.pbrMaterialID);
        assertFalse(shiny.pbrResolved);
    }

    @Test public void priorityHintKeepsClosestBucket() {
        TexturePriorityHints.clearForTest();
        UUID tex = UUID.randomUUID();
        TexturePriorityHints.noteVisible(tex, 100f);
        assertEquals(2, TexturePriorityHints.bucketFor(tex));
        TexturePriorityHints.noteVisible(tex, 5f);
        assertEquals(0, TexturePriorityHints.bucketFor(tex));
        // a far prim sharing the texture cannot
        // downgrade the near/worn demand
        TexturePriorityHints.noteVisible(tex, 100f);
        assertEquals(0, TexturePriorityHints.bucketFor(tex));
        assertEquals(2,
                TexturePriorityHints.primPriority(tex));
        // selection is close by construction, even over
        // a stale far bucket
        UUID sel = UUID.randomUUID();
        TexturePriorityHints.noteVisible(sel, 100f);
        TexturePriorityHints.noteSelected(sel);
        assertEquals(0, TexturePriorityHints.bucketFor(sel));
        assertTrue(TexturePriorityHints.isSelected(sel));
        assertEquals(1,
                TexturePriorityHints.primPriority(sel));
        TexturePriorityHints.clearForTest();
    }

    @Test public void wiringPinsWornPbr() throws Exception {
        String obj = src("slproto/objects/SLObjectInfo.java");
        assertTrue(obj.contains("pbrEffectiveTintRGBA("));
        assertFalse(obj.contains(
                "tintRGBA(source.getRGBA(defaultFace)"));
        assertTrue(obj.contains(
                "FaceMaterial.fromPBR(m, pbrID,"));
        String prim = src("render/drawable/DrawablePrim.java");
        assertTrue(prim.contains("pbrTintAlphaZeroMask("));
        // dev scanner dump (dev tree only)
        java.nio.file.Path scan = Paths.get(
                "../app/src/main/java/com/lumiyaviewer/"
                + "lumiya/ui/render/DevScan.java");
        if (Files.exists(scan)) {
            String dev = new String(
                    Files.readAllBytes(scan), "UTF-8");
            assertTrue(dev.contains("pbrID="));
            assertTrue(dev.contains("baseColor="));
            assertTrue(dev.contains("pbrState="));
        }
    }
}
