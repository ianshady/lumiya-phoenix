import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.lumiyaviewer.lumiya.render.glres.textures.MipmapPolicy;
import java.nio.file.Files;
import java.nio.file.Paths;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/** BUILD 9.29: mipmaps for eligible static face textures
 *  (sculpt trees round 5). Conviction (te-audit.md): Phoenix
 *  sampled every face texture single-level (GL_LINEAR /
 *  basic GL_NEAREST, no mip chain, no anisotropy) while
 *  Firestorm generates mips and samples trilinear. At
 *  repeat=(4,-256) the V footprint is ~128 texels per screen
 *  pixel, so point sampling kept unaveraged saturated-alpha
 *  texels as coherent red strands. Fix: generated mip chain
 *  + LINEAR_MIPMAP_LINEAR + anisotropy cap 4 for eligible
 *  textures in the GLLoadedTexture funnel, guarded by
 *  MipmapPolicy (ETC1 never; NPOT only in an ES3 context;
 *  mipmap filter only where a chain exists). Auto-mask
 *  routing is deliberately NOT in this build (HUD fence,
 *  unproven histogram): averaged alpha may read as a faint
 *  wash where Firestorm's 0.33 auto-mask would discard it --
 *  the simulation below pins exactly that expectation.
 *  Also: highp transformed-UV varying in the ES3 _30 trio
 *  only (fragment highp guaranteed in ES3, not in ES2). */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class Build929SeamsTest {

    static String read(String rel) throws Exception {
        return new String(Files.readAllBytes(Paths.get(rel)));
    }

    @Test public void eligibilityMatrixPotNpotEs2Es3Etc1() {
        // POT RGBA: eligible everywhere (ES2, ES3, basic ES1
        // shares the !es3 column).
        assertTrue(MipmapPolicy.eligible(256, 256, false, false));
        assertTrue(MipmapPolicy.eligible(256, 256, false, true));
        assertTrue(MipmapPolicy.eligible(512, 128, false, false));
        assertTrue(MipmapPolicy.eligible(4, 256, false, false));
        assertTrue(MipmapPolicy.eligible(2, 2, false, false));
        assertTrue(MipmapPolicy.eligible(1, 256, false, false));
        // NPOT: ES3 only. ES2/basic NPOT + mips + REPEAT is an
        // incomplete texture (black) -- the HUD sprite hazard.
        assertFalse(MipmapPolicy.eligible(192, 192, false, false));
        assertTrue(MipmapPolicy.eligible(192, 192, false, true));
        assertFalse(MipmapPolicy.eligible(256, 192, false, false));
        assertTrue(MipmapPolicy.eligible(256, 192, false, true));
        assertFalse(MipmapPolicy.eligible(100, 100, false, false));
        assertTrue(MipmapPolicy.eligible(100, 100, false, true));
        // ETC1 compressed: never, any dims, any context.
        assertFalse(MipmapPolicy.eligible(256, 256, true, false));
        assertFalse(MipmapPolicy.eligible(256, 256, true, true));
        assertFalse(MipmapPolicy.eligible(192, 192, true, true));
        // Degenerate: no chain, filter must stay pre-9.29.
        assertFalse(MipmapPolicy.eligible(1, 1, false, true));
        assertFalse(MipmapPolicy.eligible(0, 256, false, true));
        assertFalse(MipmapPolicy.eligible(256, 0, false, true));
        assertFalse(MipmapPolicy.eligible(-4, 256, false, true));
    }

    @Test public void mipLevelCounts() {
        assertEquals(1, MipmapPolicy.mipLevels(1, 1));
        assertEquals(2, MipmapPolicy.mipLevels(2, 2));
        assertEquals(9, MipmapPolicy.mipLevels(256, 256));
        assertEquals(10, MipmapPolicy.mipLevels(512, 128));
        assertEquals(9, MipmapPolicy.mipLevels(4, 256));
        assertEquals(8, MipmapPolicy.mipLevels(192, 192));
        assertEquals(11, MipmapPolicy.mipLevels(1024, 1024));
        assertEquals(1, MipmapPolicy.mipLevels(0, 0));
        // Storage: full chain when eligible, single level else.
        assertEquals(9, MipmapPolicy.storageLevels(256, 256, false, true));
        assertEquals(9, MipmapPolicy.storageLevels(256, 256, false, false));
        assertEquals(8, MipmapPolicy.storageLevels(192, 192, false, true));
        assertEquals(1, MipmapPolicy.storageLevels(192, 192, false, false));
        assertEquals(1, MipmapPolicy.storageLevels(256, 256, true, true));
    }

    @Test public void filterSelection() {
        // Chain generated -> trilinear on both paths.
        assertEquals(9987, MipmapPolicy.minFilter(true, false));
        assertEquals(9987, MipmapPolicy.minFilter(true, true));
        // No chain -> exact pre-9.29 filters; never a mipmap
        // filter on a single-level texture (incomplete/black),
        // basic ES1 included.
        assertEquals(9729, MipmapPolicy.minFilter(false, false));
        assertEquals(9728, MipmapPolicy.minFilter(false, true));
        // Mag filter unchanged.
        assertEquals(9729, MipmapPolicy.magFilter(false));
        assertEquals(9728, MipmapPolicy.magFilter(true));
    }

    @Test public void anisotropySelection() {
        assertEquals(0.0f, MipmapPolicy.anisotropyLevel(0.0f), 0.0f);
        assertEquals(0.0f, MipmapPolicy.anisotropyLevel(1.0f), 0.0f);
        assertEquals(0.0f, MipmapPolicy.anisotropyLevel(Float.NaN), 0.0f);
        assertEquals(2.0f, MipmapPolicy.anisotropyLevel(2.0f), 0.0f);
        assertEquals(4.0f, MipmapPolicy.anisotropyLevel(4.0f), 0.0f);
        assertEquals(4.0f, MipmapPolicy.anisotropyLevel(16.0f), 0.0f);
    }

    /** Synthetic twig sprite + repeat (4,-256) sampling
     *  simulation. Sprite 256x256, alpha 1 on diagonal bands
     *  ((y + x/8) mod 32) < 4 (coverage 1/8), else 0 -- the
     *  sparse branch-card class. Face on screen 512x512:
     *  U tile = 128 px (footprint 2 texels/px), V tile = 2 px
     *  (footprint 128 texels/px), the convicted 64:1 case.
     *  Point sampling (pre-9.29) vs box mip chain sampled at
     *  the V-footprint level (lambda = log2(128) = 7). Box
     *  averaging approximates GPU mip generation; anisotropy
     *  would only sharpen U, not change the alpha conclusion. */
    @Test public void repeat4256AlphaAveraging() {
        int n = 256;
        float[][] alpha = new float[n][n];
        double coverage = 0;
        for (int y = 0; y < n; y++) {
            for (int x = 0; x < n; x++) {
                alpha[y][x] = (((y + x / 8) % 32) < 4) ? 1.0f : 0.0f;
                coverage += alpha[y][x];
            }
        }
        coverage /= (n * n);
        assertTrue("coverage " + coverage, coverage > 0.10 && coverage < 0.15);

        // Fragment grid over the face: u' in [-1,3], v' in
        // [-127,129] (TE matrix, te-audit section 2), sampled
        // at pixel centres with REPEAT wrap.
        int px = 512;
        int pointSurvivors = 0;
        double pointSum = 0;
        for (int j = 0; j < px; j++) {
            double v = (j + 0.5) / px;
            double vPrime = 129.0 - 256.0 * v;
            int ty = (int) Math.floor((vPrime - Math.floor(vPrime)) * n) % n;
            for (int i = 0; i < px; i++) {
                double u = (i + 0.5) / px;
                double uPrime = 4.0 * u - 1.0;
                int tx = (int) Math.floor((uPrime - Math.floor(uPrime)) * n) % n;
                float a = alpha[ty][tx];
                pointSum += a;
                if (a >= 0.1f) {
                    pointSurvivors++;
                    // Every survivor is a saturated texel:
                    // unaveraged alpha 1.0 over sky is the red
                    // strand, not a pale blend.
                    assertEquals(1.0f, a, 0.0f);
                }
            }
        }
        double pointFraction = (double) pointSurvivors / (px * px);
        assertTrue("point survivor fraction " + pointFraction,
                pointFraction > 0.05 && pointFraction < 0.25);
        assertEquals(coverage, pointSum / (px * px), 0.02);

        // Box mip chain to level 7 (2x2), the V-footprint level.
        float[][] level = alpha;
        int size = n;
        for (int l = 0; l < 7; l++) {
            int half = size / 2;
            float[][] next = new float[half][half];
            for (int y = 0; y < half; y++) {
                for (int x = 0; x < half; x++) {
                    next[y][x] = (level[2 * y][2 * x] + level[2 * y][2 * x + 1]
                            + level[2 * y + 1][2 * x] + level[2 * y + 1][2 * x + 1]) / 4.0f;
                }
            }
            level = next;
            size = half;
        }
        assertEquals(2, size);
        double mipSum = 0;
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                float a = level[y][x];
                mipSum += a;
                // Averaged alpha: no saturated texels remain,
                // and every texel sits under Firestorm's 0.33
                // auto-mask cutoff (it would discard there).
                assertTrue("mip alpha " + a, a > 0.05f && a < 0.25f);
                assertTrue("under auto-mask cutoff " + a, a < 0.33f);
            }
        }
        // Mean alpha is conserved (coverage); at Phoenix's 0.1
        // discard this sprite class reads as a faint wash, not
        // strands and not vanished -- the honest scope until
        // auto-mask routing is decided separately.
        assertEquals(coverage, mipSum / (size * size), 0.01);
        assertTrue("wash above Phoenix discard", mipSum / (size * size) > 0.1);
    }

    @Test public void sourcePins() throws Exception {
        String glt = read("../app/src/main/java/com/lumiyaviewer/lumiya/render/glres/textures/GLLoadedTexture.java");
        // Generation in the GL20 path, GENERATE_MIPMAP arming
        // before upload in the basic path, context-truth key.
        assertTrue(glt.contains("GLES20.glGenerateMipmap"));
        assertTrue(glt.contains("MipmapPolicy.PARAM_GENERATE_MIPMAP"));
        assertTrue(glt.contains("getSupportsEs3()"));
        assertTrue(glt.contains("openJPEG.isETC1Compressed()"));
        assertTrue(glt.contains("MipmapPolicy.PARAM_MAX_ANISOTROPY"));
        // No hard-coded single-level filter writes remain.
        assertFalse(glt.contains("10241, 9729"));
        assertFalse(glt.contains("10241, 9728"));

        String oj = read("../app/src/main/java/com/lumiyaviewer/lumiya/openjpeg/OpenJPEG.java");
        // Immutable storage allocates the policy chain; ETC1
        // branch stays single-level.
        assertTrue(oj.contains("MipmapPolicy.storageLevels(this.width, this.height, false, true)"));
        assertTrue(oj.contains("glTexStorage2D(LegacyGlesBackend.GL_TEXTURE_2D, 1, 37492"));
        assertTrue(oj.contains("public final boolean isETC1Compressed()"));

        // Media/dynamic surfaces are out of scope and untouched
        // by construction: no mip generation in their classes.
        String media = read("../app/src/main/java/com/lumiyaviewer/lumiya/render/glres/textures/GLMediaTexture.java");
        assertFalse(media.contains("GenerateMipmap"));
        assertFalse(media.contains("MipmapPolicy"));
        String external = read("../app/src/main/java/com/lumiyaviewer/lumiya/render/glres/textures/GLExternalTexture.java");
        assertFalse(external.contains("GenerateMipmap"));

        // highp transformed UV: ES3 trio only, both stages;
        // ES2 family stays mediump (fragment highp unguaranteed).
        assertTrue(read("../app/src/main/assets/shaders/rigged_mesh_30.vsh")
                .contains("out highp vec2 vTexCoordOut;"));
        assertTrue(read("../app/src/main/assets/shaders/prim_30.fsh")
                .contains("in highp vec2 vTexCoordOut;"));
        assertTrue(read("../app/src/main/assets/shaders/prim_opaque_30.fsh")
                .contains("in highp vec2 vTexCoordOut;"));
        // BUILD 9.30: non-rigged prims draw through the ES2
        // shader family even in ES3 contexts, so prim.vsh
        // went highp (vertex guaranteed) and prim.fsh highp
        // under GL_FRAGMENT_PRECISION_HIGH, mediump fallback.
        assertTrue(read("../app/src/main/assets/shaders/prim.vsh")
                .contains("varying highp vec2 vTexCoordOut;"));
        assertTrue(read("../app/src/main/assets/shaders/prim.fsh")
                .contains("varying highp vec2 vTexCoordOut;"));
        assertTrue(read("../app/src/main/assets/shaders/prim.fsh")
                .contains("varying mediump vec2 vTexCoordOut;"));
    }
}
