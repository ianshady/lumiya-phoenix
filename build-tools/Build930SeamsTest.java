import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.lumiyaviewer.lumiya.render.glres.textures.AlphaMaskPolicy;
import com.lumiyaviewer.lumiya.render.glres.textures.MipmapPolicy;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Paths;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/** BUILD 9.30 (sculpt trees round 6): Firestorm auto
 *  alpha-mask parity. Rounds 2-6 verified sculpt geometry,
 *  stitching, scale, mirror/invert, culling and UV
 *  Firestorm-exact; the remaining divergence was pass
 *  classification: Firestorm routes qualifying alpha faces
 *  to its opaque alpha-mask pool at cutoff 0.33
 *  (LLFace::canRenderAsMask + LLImageGL::analyzeAlphaData),
 *  Phoenix blended them unsorted at discard 0.1, so the
 *  mip-averaged wash of the (4,-256) foliage cards read as
 *  strands past the canopy. 9.30 ports the histogram and
 *  the qualifications, routes qualifying faces to the
 *  opaque pass, and stages 0.33 through the existing
 *  uAlphaCutoff. HUD FENCE (Nessa 2026-12-13): pass mask 3
 *  never qualifies, basic ES1 never qualifies, and the
 *  9.29 MipmapPolicy matrix is re-pinned unchanged. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class Build930SeamsTest {

    static String read(String rel) throws Exception {
        return new String(Files.readAllBytes(Paths.get(rel)));
    }

    static ByteBuffer rgba(int w, int h, int[] alpha) {
        ByteBuffer buf = ByteBuffer.allocate(w * h * 4);
        for (int i = 0; i < w * h; i++) {
            buf.put((byte) 200).put((byte) 30).put((byte) 30)
                    .put((byte) alpha[i % alpha.length]);
        }
        buf.flip();
        return buf;
    }

    @Test public void histogramMaskSpriteQualifies() {
        // Branch sprite: mostly transparent, solid strokes,
        // a few edge pixels. 64x64.
        int[] a = new int[64 * 64];
        for (int y = 0; y < 64; y++) {
            for (int x = 0; x < 64; x++) {
                // 4px-wide solid strokes on transparent:
                // blocky like a painted branch sprite. (A
                // 1px checkerboard disqualifies in Firestorm
                // too -- the 2x2 box sample lands mid-range;
                // that is the histogram working as designed.)
                a[y * 64 + x] = (x % 16 < 4) ? 255 : 0;
            }
        }
        assertTrue(AlphaMaskPolicy.analyzeAlphaMask(rgba(64, 64, a), 64, 64, 3, 4));
        // Fully opaque and fully transparent both qualify
        // (Firestorm: absolute extremes are masks).
        assertTrue(AlphaMaskPolicy.analyzeAlphaMask(rgba(64, 64, new int[]{255}), 64, 64, 3, 4));
        assertTrue(AlphaMaskPolicy.analyzeAlphaMask(rgba(64, 64, new int[]{0}), 64, 64, 3, 4));
    }

    @Test public void histogramGradientAndClumpDisqualify() {
        // Smooth gradient: mid bins overflow length/48.
        int[] grad = new int[64 * 64];
        for (int i = 0; i < grad.length; i++) {
            grad[i] = i % 256;
        }
        assertFalse(AlphaMaskPolicy.analyzeAlphaMask(rgba(64, 64, grad), 64, 64, 3, 4));
        // Uniform half alpha: mid-range and clumped.
        assertFalse(AlphaMaskPolicy.analyzeAlphaMask(rgba(64, 64, new int[]{128}), 64, 64, 3, 4));
        // Clumped low but not zero: intentional effect.
        assertFalse(AlphaMaskPolicy.analyzeAlphaMask(rgba(64, 64, new int[]{16}), 64, 64, 3, 4));
        // Clumped high but not 255.
        assertFalse(AlphaMaskPolicy.analyzeAlphaMask(rgba(64, 64, new int[]{240}), 64, 64, 3, 4));
    }

    @Test public void histogramGuardsAndTwoComponent() {
        assertFalse(AlphaMaskPolicy.analyzeAlphaMask(null, 64, 64, 3, 4));
        assertFalse(AlphaMaskPolicy.analyzeAlphaMask(rgba(64, 64, new int[]{255}), 0, 64, 3, 4));
        assertFalse(AlphaMaskPolicy.analyzeAlphaMask(rgba(8, 8, new int[]{255}), 64, 64, 3, 4));
        // 2-component LA: alpha at +1, stride 2.
        ByteBuffer la = ByteBuffer.allocate(64 * 64 * 2);
        for (int i = 0; i < 64 * 64; i++) {
            la.put((byte) 200).put((byte) ((i % 64) % 16 < 4 ? 255 : 0));
        }
        la.flip();
        assertTrue(AlphaMaskPolicy.analyzeAlphaMask(la, 64, 64, 1, 2));
        // Odd dims take the linear path, still exact.
        assertTrue(AlphaMaskPolicy.analyzeAlphaMask(rgba(63, 63, new int[]{255}), 63, 63, 3, 4));
    }

    @Test public void qualificationMatrixAndHudFence() {
        // Tree face: mask texture, tint 1, glow 0, unrigged,
        // no material, world opaque pass, GL20.
        assertTrue(AlphaMaskPolicy.qualifies(true, true, 0f, false, false, 1, true));
        assertTrue(AlphaMaskPolicy.qualifies(true, true, 0f, false, false, 2, true));
        // HARD FENCE: HUD pass (mask 3) never qualifies,
        // whatever else holds -- 9.29 HUD path unchanged.
        assertFalse(AlphaMaskPolicy.qualifies(true, true, 0f, false, false, 3, true));
        // Basic ES1 never qualifies (opaque pass has no
        // alpha test; ES1 transparent tests at 0.4 already).
        assertFalse(AlphaMaskPolicy.qualifies(true, true, 0f, false, false, 1, false));
        // Each Firestorm disqualifier independently.
        assertFalse(AlphaMaskPolicy.qualifies(false, true, 0f, false, false, 1, true));
        assertFalse(AlphaMaskPolicy.qualifies(true, false, 0f, false, false, 1, true));
        assertFalse(AlphaMaskPolicy.qualifies(true, true, 0.1f, false, false, 1, true));
        assertFalse(AlphaMaskPolicy.qualifies(true, true, 0f, true, false, 1, true));
        assertFalse(AlphaMaskPolicy.qualifies(true, true, 0f, false, true, 1, true));
        assertEquals(0.33f, AlphaMaskPolicy.CUTOFF, 0.0f);
    }

    @Test public void hudMipmapFenceUnchanged() {
        // 9.29 matrix spot-pins: NPOT HUD sprite stays
        // single-level in ES2/basic, ETC1 never mips.
        assertFalse(MipmapPolicy.eligible(192, 192, false, false));
        assertTrue(MipmapPolicy.eligible(192, 192, false, true));
        assertFalse(MipmapPolicy.eligible(256, 256, true, true));
        assertTrue(MipmapPolicy.eligible(256, 256, false, false));
    }

    @Test public void wiringSeams() throws Exception {
        String prim = read("../app/src/main/java/com/lumiyaviewer/lumiya/render/drawable/DrawablePrim.java");
        assertTrue(prim.contains("AlphaMaskPolicy.qualifies("));
        // BUILD 9.34: auto-mask cutoff staging retained; the
        // fallback is now the MASK classification cutoff.
        assertTrue(prim.contains("autoMask && !highlight ? AlphaMaskPolicy.CUTOFF"));
        String faceTex = read("../app/src/main/java/com/lumiyaviewer/lumiya/render/drawable/DrawableFaceTexture.java");
        assertTrue(faceTex.contains("hasLiveSurface("));
        String oj = read("../app/src/main/java/com/lumiyaviewer/lumiya/openjpeg/OpenJPEG.java");
        // BUILD 9.34: histogram verdict via analyzeAlpha bits.
        assertTrue(oj.contains("analyzeAlpha(this.rawBuffer"));
        for (String f : new String[]{"prim_opaque.fsh", "prim_opaque_30.fsh"}) {
            String sh = read("../app/src/main/assets/shaders/" + f);
            assertTrue(f, sh.contains("uAlphaCutoff >= 0.0 && vLightColor.a * texel.a < uAlphaCutoff"));
        }
        for (String f : new String[]{"prim.fsh", "prim_opaque.fsh"}) {
            String sh = read("../app/src/main/assets/shaders/" + f);
            assertTrue(f, sh.contains("GL_FRAGMENT_PRECISION_HIGH"));
            assertTrue(f, sh.contains("varying highp vec2 vTexCoordOut;"));
        }
        for (String f : new String[]{"prim.vsh", "prim_flexible.vsh",
                "rigged_mesh.vsh", "avatar.vsh"}) {
            String sh = read("../app/src/main/assets/shaders/" + f);
            assertTrue(f, sh.contains("varying highp vec2 vTexCoordOut;"));
        }
        // BUILD 9.34: prim_30 (rigged GL30) takes
        // Firestorm's 0.004 blended minimum alpha.
        // BUILD 9.79: prim.fsh pass 2 stages the same
        // 0.004 via uAlphaFloor; pass 3/HUD keep 0.1.
        assertTrue(read("../app/src/main/assets/shaders/prim.fsh")
                .contains("uAlphaFloor > 0.0 ? uAlphaFloor : 0.1"));
        assertTrue(read("../app/src/main/assets/shaders/prim_30.fsh")
                .contains("color.a < max(0.004, uAlphaCutoff)"));
    }
}
