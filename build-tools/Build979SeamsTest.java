import static org.junit.Assert.*;
import org.junit.Test;
import java.nio.ByteBuffer;
import java.nio.file.*;
import com.lumiyaviewer.lumiya.render.glres.textures.AlphaMaskPolicy;
import com.lumiyaviewer.lumiya.render.glres.textures.Etc2AlphaEncoder;

/* BUILD 9.79 transparency round (desks transparency-desk/).
 * Gated fixes only:
 * 1. ASTC only when alphaOpaque (or no alpha layer);
 *    non-opaque alpha falls to ETC2. ETC2 gate gains
 *    alpha-specific terms (alpha MAE, alpha-err>40,
 *    cutoff-crossing 0.1/0.33, conditional visible/
 *    invisible, mip1+mip2 gated). Sidecars etc2v2/
 *    astc6v2, refresh deletes old+new.
 * 2. prim.fsh pass-2 discard floor 0.004 via staged
 *    uAlphaFloor (pass 3/HUD/system avatar keep 0.1
 *    exactly; prim_30 unchanged LaraX fence). Basic
 *    ES1 blended pass-2 alpha test lowered to 0.004
 *    with exact restore; pass 3 stays 0.4.
 * 3. 2-component textures report hasAlphaLayer.
 * 4. glTF doubleSided consumed: cull off per face with
 *    exact state restore, all tiers.
 * 5. CAV rigged pass 2 LEQUAL parity with worn.
 * Fences pinned unchanged: opaque alpha-1 (Holly),
 * HUD 0.1, prim_30 0.004/no emissive, auto-mask
 * rigged exclusion. */
public class Build979SeamsTest {

    private static String read(String rel) throws Exception {
        return new String(Files.readAllBytes(
            Paths.get("../" + rel)), "UTF-8");
    }
    private static final String JAVA =
        "app/src/main/java/com/lumiyaviewer/lumiya/";

    // ---- 1a. ASTC eligibility truth table ----
    @Test public void astcOnlyOpaqueOrNoAlphaLayer() {
        assertTrue(AlphaMaskPolicy.astcEligible(false, false));
        assertTrue(AlphaMaskPolicy.astcEligible(false, true));
        assertTrue(AlphaMaskPolicy.astcEligible(true, true));
        // Sheer/mask/makeup alpha: never ASTC.
        assertFalse(AlphaMaskPolicy.astcEligible(true, false));
    }

    @Test public void astcGateWiredAndSidecarsBumped()
            throws Exception {
        String glt = read(JAVA
            + "render/glres/textures/GLLoadedTexture.java");
        assertTrue(glt.contains(
            "AlphaMaskPolicy.astcEligible(this.hasAlphaLayer,"
            + " this.alphaOpaque)"));
        // ETC2 fallback retained after ASTC rejection/skip.
        assertTrue(glt.contains("loadOrEncodeEtc2"));
        String tc = read(JAVA + "res/textures/TextureCache.java");
        assertTrue(tc.contains("etc2v2/%02x/%s-%dx%d.etc2"));
        assertTrue(tc.contains("astc6v2/%02x/%s-%dx%d.astc"));
        // Refresh deletes BOTH generations.
        assertTrue(tc.contains("\"etc2v1\"")
            && tc.contains("\"etc2v2\""));
        assertTrue(tc.contains("\"astc6v1\"")
            && tc.contains("\"astc6v2\""));
    }

    // ---- 1b. ETC2 alpha gate: desk synthetics pass ----
    private static int clamp(double v) {
        return Math.max(0, Math.min(255, (int) Math.round(v)));
    }
    private static void set(byte[] img, int w, int x, int y,
            int r, int g, int b, int a) {
        int o = (y * w + x) * 4;
        img[o] = (byte) r; img[o + 1] = (byte) g;
        img[o + 2] = (byte) b; img[o + 3] = (byte) a;
    }
    private static byte[] makeup(int s) {
        byte[] img = new byte[s * s * 4];
        for (int i = 0; i < s * s; i++) {
            img[i * 4] = (byte) 255; img[i * 4 + 1] = (byte) 255;
            img[i * 4 + 2] = (byte) 255; img[i * 4 + 3] = 0;
        }
        for (int y = 0; y < s; y++) for (int x = 0; x < s; x++) {
            double brow = Math.exp(-Math.pow(
                (y - (120 + 40 * Math.sin(x / 90.0))) / 7.0, 2));
            double liner = Math.exp(-Math.pow(
                (y - (200 + 25 * Math.sin(x / 70.0))) / 3.5, 2));
            double a = Math.max(brow, liner);
            if (x > 40 && x < s - 40 && a > 0.02) {
                set(img, s, x, y, 35, 18, 14, clamp(255 * a));
            }
            if (x > s / 2 - 50 && x < s / 2 + 50
                    && y > 300 && y < 340) {
                set(img, s, x, y, 240, 150, 175, 235);
            }
        }
        return img;
    }
    private static byte[] lace(int s) {
        byte[] img = new byte[s * s * 4];
        for (int y = 0; y < s; y++) for (int x = 0; x < s; x++) {
            double dmin = 1e9;
            for (int cy = 64; cy < s; cy += 128) {
                for (int cx = 64; cx < s; cx += 128) {
                    dmin = Math.min(dmin, Math.hypot(x - cx, y - cy));
                }
            }
            double alpha = clamp((dmin - 26) / 4.0 * 255);
            int shade = (int) (20 * Math.sin(x / 3.0)
                + 15 * Math.sin(y / 17.0));
            if (dmin >= 30 && dmin < 36) {
                set(img, s, x, y, 235, 230, 225, 255);
            } else if (alpha <= 0) {
                set(img, s, x, y, 0, 0, 0, 0);
            } else {
                set(img, s, x, y, 110 + shade, 20, 34, (int) alpha);
            }
        }
        return img;
    }
    private static byte[] makeupMultihue(int s) {
        byte[] img = new byte[s * s * 4];
        for (int i = 0; i < s * s; i++) {
            img[i * 4] = (byte) 255; img[i * 4 + 1] = (byte) 255;
            img[i * 4 + 2] = (byte) 255; img[i * 4 + 3] = 0;
        }
        for (int y = 0; y < s; y++) for (int x = 0; x < s; x++) {
            double brow = Math.exp(-Math.pow(
                (y - (110 + 35 * Math.sin(x / 90.0))) / 6.0, 2));
            double shadow = Math.exp(-Math.pow(
                (y - (175 + 20 * Math.sin(x / 80.0))) / 22.0, 2));
            double pink = Math.exp(-Math.pow((y - 300) / 18.0, 2))
                * Math.exp(-Math.pow((x - s / 2) / 70.0, 2));
            double white = Math.exp(-Math.pow(
                (y - (150 + 20 * Math.sin(x / 80.0))) / 4.0, 2));
            double[] v = {brow, shadow * 0.75, pink, white};
            int bi = 0;
            for (int i = 1; i < 4; i++) if (v[i] > v[bi]) bi = i;
            if (x > 40 && x < s - 40 && v[bi] > 0.02) {
                if (bi == 0) set(img, s, x, y, 35, 18, 14,
                    clamp(255 * brow));
                else if (bi == 1) set(img, s, x, y, 120, 60, 160,
                    clamp(190 * shadow));
                else if (bi == 2) set(img, s, x, y, 245, 150, 175,
                    clamp(235 * pink));
                else set(img, s, x, y, 250, 250, 250,
                    clamp(255 * white));
            }
        }
        return img;
    }

    @Test public void etc2GatePassesDeskMakeupLace() {
        // Desk D measured ETC2 aMAE 0.19-0.25 base,
        // <=0.71 mip2 on these exact synthetics: the new
        // alpha gate must not reject them to uncompressed.
        assertTrue("makeup ETC2 accepted",
            Etc2AlphaEncoder.encodeMipChain(makeup(512), 512, 512)
                .accepted);
        assertTrue("lace ETC2 accepted",
            Etc2AlphaEncoder.encodeMipChain(lace(512), 512, 512)
                .accepted);
        assertTrue("multihue makeup ETC2 accepted",
            Etc2AlphaEncoder.encodeMipChain(
                makeupMultihue(512), 512, 512).accepted);
    }

    @Test public void alphaGateRejectsAstcStyleDamage() {
        // ASTC makeup damage class (desk D): aMAE ~2.3,
        // alpha-err>40 on ~2.3% of texels, ~0.95% cutoff
        // crossing. Model it directly on the gate: 10%
        // visible strokes, a quarter of them shifted by
        // 120 alpha (half down across 0.33, half up).
        Etc2AlphaEncoder.AlphaGate g =
            new Etc2AlphaEncoder.AlphaGate();
        int n = 512 * 512;
        for (int i = 0; i < n; i++) {
            int src, dec;
            if (i % 10 == 0) {          // visible stroke texel
                src = 200;
                dec = (i % 40 == 0) ? 60 : 200;  // 2.5% holes
            } else if (i % 10 == 1) {   // transparent texel
                src = 0;
                dec = (i % 40 == 1) ? 140 : 0;   // 2.5% ghosts
            } else {
                src = 0; dec = 0;
            }
            g.add(src, dec);
        }
        assertFalse("ASTC-style alpha damage rejected", g.passes());
        // ETC2-class error: small quantization only.
        Etc2AlphaEncoder.AlphaGate ok =
            new Etc2AlphaEncoder.AlphaGate();
        for (int i = 0; i < n; i++) {
            int src = (i % 10 == 0) ? 200 : 0;
            int dec = src == 0 ? 0 : 200 + ((i % 3) - 1) * 8;
            ok.add(src, dec);
        }
        assertTrue("ETC2-class alpha error passes", ok.passes());
        // Near-cutoff noise (desk: ETC2 aMAE 1.62,
        // cross-0.33 2.9%) must reject: crossing term.
        Etc2AlphaEncoder.AlphaGate noise =
            new Etc2AlphaEncoder.AlphaGate();
        java.util.Random rnd = new java.util.Random(42);
        for (int i = 0; i < n; i++) {
            int src = clamp(84 + (rnd.nextDouble() * 60 - 30));
            int dec = clamp(src + (rnd.nextDouble() * 24 - 12));
            noise.add(src, dec);
        }
        assertFalse("cutoff-crossing noise rejected", noise.passes());
    }

    // ---- 2. Blended discard floor parity ----
    @Test public void blendedFloorStaging() {
        assertEquals(0.004f,
            AlphaMaskPolicy.blendedAlphaFloor(2, false), 0.0f);
        assertEquals(0.1f,
            AlphaMaskPolicy.blendedAlphaFloor(3, false), 0.0f);
        assertEquals(0.1f,
            AlphaMaskPolicy.blendedAlphaFloor(1, false), 0.0f);
        assertEquals(0.1f,
            AlphaMaskPolicy.blendedAlphaFloor(2, true), 0.0f);
        // Basic ES1: pass 2 lowered, pass 3/HUD/highlight
        // and opaque-class faces keep the 0.4 staging.
        assertEquals(0.004f,
            AlphaMaskPolicy.es1BlendedAlphaTestRef(2, false, false),
            0.0f);
        assertEquals(-1.0f,
            AlphaMaskPolicy.es1BlendedAlphaTestRef(3, false, false),
            0.0f);
        assertEquals(-1.0f,
            AlphaMaskPolicy.es1BlendedAlphaTestRef(2, true, false),
            0.0f);
        assertEquals(-1.0f,
            AlphaMaskPolicy.es1BlendedAlphaTestRef(2, false, true),
            0.0f);
        assertEquals(-1.0f,
            AlphaMaskPolicy.es1BlendedAlphaTestRef(1, false, false),
            0.0f);
    }

    @Test public void floorShaderAndStagingPins() throws Exception {
        String prim = read("app/src/main/assets/shaders/prim.fsh");
        assertTrue(prim.contains("uniform float uAlphaFloor;"));
        // Unstaged (system avatar AvatarProgram) defaults
        // to the historical 0.1 exactly via the sentinel.
        assertTrue(prim.contains(
            "uAlphaFloor > 0.0 ? uAlphaFloor : 0.1"));
        assertFalse(prim.contains("max(0.1, uAlphaCutoff)"));
        // Selection rim cut unchanged.
        assertTrue(prim.contains("texel.a < 0.1"));
        // LaraX fence: prim_30 byte-shape untouched.
        String prim30 = read("app/src/main/assets/shaders/prim_30.fsh");
        assertTrue(prim30.contains("max(0.004, uAlphaCutoff)"));
        assertFalse(prim30.contains("uAlphaFloor"));
        assertFalse(prim30.contains("uLegacyEmissive"));
        // Opaque pair: no floor uniform (Holly alpha-1).
        String opaque = read(
            "app/src/main/assets/shaders/prim_opaque.fsh");
        assertFalse(opaque.contains("uAlphaFloor"));
        assertTrue(opaque.contains("vec4(rgb, 1.0)"));
        // Staging: every face, beside uLegacyEmissive.
        String dp = read(JAVA + "render/drawable/DrawablePrim.java");
        assertTrue(dp.contains("prog.uAlphaFloor"));
        assertTrue(dp.contains(
            "AlphaMaskPolicy.blendedAlphaFloor(passMask, highlight)"));
        String pp = read(JAVA + "render/shaders/PrimProgram.java");
        assertTrue(pp.contains("\"uAlphaFloor\""));
        // ES1 lowered test with exact 0.4 restore.
        assertTrue(dp.contains("es1BlendedAlphaTestRef"));
        assertTrue(dp.contains("GLES10.glAlphaFunc(516, 0.4f);"));
    }

    // ---- 3. 2-component sheer classification ----
    @Test public void twoComponentAlphaLayer() throws Exception {
        String oj = read(JAVA + "openjpeg/OpenJPEG.java");
        assertTrue(oj.contains("this.num_components == 2"));
        // Verdict offsets already correct: alpha at +1,
        // stride 2 (checked, not changed).
        assertTrue(oj.contains(
            "int alphaOffset = this.num_components == 2 ? 1 : 3;"));
        // Sheer 2-comp alpha histogram: not mask, not opaque.
        int s = 64;
        ByteBuffer buf = ByteBuffer.allocate(s * s * 2);
        for (int i = 0; i < s * s; i++) {
            buf.put((byte) 180).put((byte) (i % 256));
        }
        buf.flip();
        int v = AlphaMaskPolicy.analyzeAlpha(buf, s, s, 1, 2);
        assertEquals(0, v & AlphaMaskPolicy.ALPHA_OPAQUE);
        assertEquals(0, v & AlphaMaskPolicy.ALPHA_MASK);
    }

    // ---- 4. doubleSided cull ----
    @Test public void doubleSidedCullPolicy() throws Exception {
        assertTrue(AlphaMaskPolicy.doubleSidedCullOff(
            true, true, true));
        assertFalse(AlphaMaskPolicy.doubleSidedCullOff(
            true, true, false));
        assertFalse(AlphaMaskPolicy.doubleSidedCullOff(
            true, false, true));   // legacy/shiny: never
        assertFalse(AlphaMaskPolicy.doubleSidedCullOff(
            false, true, true));
        String dp = read(JAVA + "render/drawable/DrawablePrim.java");
        // Exact state save/restore around the face draw,
        // in the GL20, ES1 and rigged-30 paths.
        assertTrue(dp.contains("doubleSidedCullOff"));
        assertTrue(dp.contains("glIsEnabled(2884)"));
        assertTrue(dp.contains("glDisable(2884)"));
        assertTrue(dp.contains("glEnable(2884)"));
    }

    // ---- 5. CAV pass-2 LEQUAL parity ----
    @Test public void cavLequalParity() throws Exception {
        assertTrue(AlphaMaskPolicy.riggedPass2Lequal(2));
        assertFalse(AlphaMaskPolicy.riggedPass2Lequal(1));
        assertFalse(AlphaMaskPolicy.riggedPass2Lequal(3));
        String cav = read(JAVA + "render/animesh/ControlAvatar.java");
        int i = cav.indexOf("public int drawPrim");
        String body = cav.substring(i,
            cav.indexOf("public float[] getRootWorldState", i));
        // Both tiers scope LEQUAL (515) around pass 2 and
        // restore LESS (513).
        assertTrue(body.contains("GLES30.glDepthFunc(515)"));
        assertTrue(body.contains("GLES30.glDepthFunc(513)"));
        assertTrue(body.contains("GLES20.glDepthFunc(515)"));
        assertTrue(body.contains("GLES20.glDepthFunc(513)"));
        assertTrue(body.contains("riggedPass2Lequal(pass)"));
    }

    // ---- Fences ----
    @Test public void fencesUnchanged() {
        // Auto-mask rigged exclusion (Firestorm parity).
        assertFalse(AlphaMaskPolicy.qualifies(
            true, true, 0.0f, true, false, 1, true));
        assertTrue(AlphaMaskPolicy.qualifies(
            true, true, 0.0f, false, false, 1, true));
        // Rigged blended depth-write (LaraX).
        assertTrue(AlphaMaskPolicy.alphaPoolDepthWrite(2, true));
        assertFalse(AlphaMaskPolicy.alphaPoolDepthWrite(2, false));
        // EMISSIVE pass-2 residual documented, not changed:
        // eligibility still pass 1/3 only.
        assertFalse(AlphaMaskPolicy.legacyEmissiveEligible(
            true, false, true, 3, true, 2, false));
        assertTrue(AlphaMaskPolicy.legacyEmissiveEligible(
            true, false, true, 3, true, 1, false));
    }
}
