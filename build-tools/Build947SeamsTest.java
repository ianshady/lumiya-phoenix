import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import com.lumiyaviewer.lumiya.render.glres.textures.Etc2AlphaEncoder;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Random;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/** BUILD 9.47: ETC2 RGBA (GL_COMPRESSED_RGBA8_ETC2_EAC)
 *  for alpha Prim textures, ES3 immutable upload only.
 *  Desk facts pinned here: ETC1 is Prim-only/3-component and
 *  encoded into the raw cache (safe on basic ES1); alpha
 *  textures were uncompressed RGBA8 + 9.29 mip chain. ETC2
 *  must NOT enter the raw cache (basic/ES2 cannot decode
 *  it -- Marcus class), so encoding happens at ES3 upload
 *  from the unchanged source pixels, with a CPU mip chain
 *  encoded per level (compressed data cannot
 *  glGenerateMipmap) and an error-bound gate that falls
 *  back to the exact pre-9.47 upload for sharp HUD-like
 *  textures. Baked/Sculpt/Terrain/Asset/Bitmap/media never
 *  reach the encoder. The decoder below is written from
 *  the Khronos ETC2 spec independently of the encoder. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class Build947SeamsTest {

    static String read(String rel) throws Exception {
        return new String(Files.readAllBytes(Paths.get(rel)));
    }

    // ---- independent ETC2 RGBA decoder (spec) ----
    static final int[][] EAC = {
        {-3,-6,-9,-15,2,5,8,14},{-3,-7,-10,-13,2,6,9,12},
        {-2,-5,-8,-13,1,4,7,12},{-2,-4,-6,-13,1,3,5,12},
        {-3,-6,-8,-12,2,5,7,11},{-3,-7,-9,-11,2,6,8,10},
        {-4,-7,-8,-11,3,6,7,10},{-3,-5,-8,-11,2,4,7,10},
        {-2,-6,-8,-10,1,5,7,9},{-2,-5,-8,-10,1,4,7,9},
        {-2,-4,-8,-10,1,3,7,9},{-2,-5,-7,-10,1,4,6,9},
        {-3,-4,-7,-10,2,3,6,9},{-1,-2,-3,-10,0,1,2,9},
        {-4,-6,-8,-9,3,5,7,8},{-3,-5,-7,-9,2,4,6,8}};
    static final int[][] MOD = {{2,8},{5,17},{9,29},{13,42},
        {18,60},{24,80},{33,106},{47,183}};

    static int clamp(int v) { return v < 0 ? 0 : Math.min(v, 255); }
    static int ext4(int v) { return (v << 4) | v; }
    static int ext5(int v) { return (v << 3) | (v >> 2); }

    /** Decode one mip level to RGBA bytes (w*h*4). Only the
     *  individual/differential RGB modes the encoder emits
     *  are handled; anything else fails the test loudly. */
    static byte[] decodeLevel(byte[] data, int w, int h) {
        byte[] out = new byte[w * h * 4];
        int blocksX = (w + 3) / 4;
        for (int by = 0; by < (h + 3) / 4; by++) {
            for (int bx = 0; bx < blocksX; bx++) {
                int off = (by * blocksX + bx) * 16;
                long alpha = 0, color = 0;
                for (int i = 0; i < 8; i++) {
                    alpha = (alpha << 8) | (data[off + i] & 255L);
                    color = (color << 8) | (data[off + 8 + i] & 255L);
                }
                int baseA = (int) (alpha >>> 56);
                int mult = (int) (alpha >>> 52) & 15;
                int table = (int) (alpha >>> 48) & 15;
                boolean diff = ((color >>> 33) & 1) != 0;
                boolean flip = ((color >>> 32) & 1) != 0;
                int[] c1 = new int[3], c2 = new int[3];
                if (!diff) {
                    c1[0] = ext4((int) (color >>> 60) & 15);
                    c2[0] = ext4((int) (color >>> 56) & 15);
                    c1[1] = ext4((int) (color >>> 52) & 15);
                    c2[1] = ext4((int) (color >>> 48) & 15);
                    c1[2] = ext4((int) (color >>> 44) & 15);
                    c2[2] = ext4((int) (color >>> 40) & 15);
                } else {
                    int[] b = {(int) (color >>> 59) & 31,
                               (int) (color >>> 51) & 31,
                               (int) (color >>> 43) & 31};
                    int[] d = {(int) (color >>> 56) & 7,
                               (int) (color >>> 48) & 7,
                               (int) (color >>> 40) & 7};
                    for (int k = 0; k < 3; k++) {
                        if (d[k] >= 4) d[k] -= 8;
                        assertTrue("differential overflow = T/H/planar",
                                b[k] + d[k] >= 0 && b[k] + d[k] <= 31);
                        c1[k] = ext5(b[k]);
                        c2[k] = ext5(b[k] + d[k]);
                    }
                }
                int t1 = (int) (color >>> 37) & 7;
                int t2 = (int) (color >>> 34) & 7;
                for (int y = 0; y < 4; y++) {
                    for (int x = 0; x < 4; x++) {
                        int px = bx * 4 + x, py = by * 4 + y;
                        if (px >= w || py >= h) continue;
                        int i = x * 4 + y; // a..p column-major
                        int aIdx = (int) (alpha >>> (45 - 3 * i)) & 7;
                        int a = clamp(baseA + EAC[table][aIdx] * mult);
                        boolean second = flip ? y >= 2 : x >= 2;
                        int[] base = second ? c2 : c1;
                        int[] mod = MOD[second ? t2 : t1];
                        int msb = (int) (color >>> (16 + i)) & 1;
                        int lsb = (int) (color >>> i) & 1;
                        int m = msb == 0 ? (lsb == 0 ? mod[0] : mod[1])
                                         : (lsb == 0 ? -mod[0] : -mod[1]);
                        int o = (py * w + px) * 4;
                        out[o] = (byte) clamp(base[0] + m);
                        out[o + 1] = (byte) clamp(base[1] + m);
                        out[o + 2] = (byte) clamp(base[2] + m);
                        out[o + 3] = (byte) a;
                    }
                }
            }
        }
        return out;
    }

    static double[] visibleErrors(byte[] src, byte[] dec) {
        double sum = 0; int bad = 0, n = src.length / 4;
        for (int i = 0; i < n; i++) {
            int a = src[i * 4 + 3] & 255;
            double wgt = 0.03 + 0.97 * a / 255.0;
            double e = Math.abs(a - (dec[i * 4 + 3] & 255));
            for (int k = 0; k < 3; k++) {
                e += wgt * Math.abs((src[i * 4 + k] & 255)
                        - (dec[i * 4 + k] & 255));
            }
            sum += e / 4.0;
            if (e / 4.0 > 40) bad++;
        }
        return new double[]{sum / n, (double) bad / n};
    }

    @Test public void eligibilityMatrix() {
        // Prim alpha, compressed setting on, ES3 immutable.
        assertTrue(Etc2AlphaEncoder.eligible(512, 512, 4, 0, 4, true, true, true));
        assertTrue(Etc2AlphaEncoder.eligible(100, 50, 4, 0, 4, true, true, true));
        // Basic/ES2 (no immutable ES3): never -- Marcus fence.
        assertFalse(Etc2AlphaEncoder.eligible(512, 512, 4, 0, 4, true, true, false));
        // Compressed setting off: user opted out (ETC1 parity).
        assertFalse(Etc2AlphaEncoder.eligible(512, 512, 4, 0, 4, true, false, true));
        // Non-Prim classes (baked/sculpt/terrain/asset/bitmap).
        assertFalse(Etc2AlphaEncoder.eligible(512, 512, 4, 0, 4, false, true, true));
        // Component shapes: only plain RGBA8.
        assertFalse(Etc2AlphaEncoder.eligible(512, 512, 3, 0, 3, true, true, true));
        assertFalse(Etc2AlphaEncoder.eligible(512, 512, 2, 0, 2, true, true, true));
        assertFalse(Etc2AlphaEncoder.eligible(512, 512, 1, 0, 1, true, true, true));
        assertFalse(Etc2AlphaEncoder.eligible(512, 512, 5, 0, 5, true, true, true));
        assertFalse(Etc2AlphaEncoder.eligible(512, 512, 4, 1, 4, true, true, true));
        assertFalse(Etc2AlphaEncoder.eligible(512, 512, 4, 0, 2, true, true, true));
        // Tiny textures: negligible gain, stay uncompressed.
        assertFalse(Etc2AlphaEncoder.eligible(8, 512, 4, 0, 4, true, true, true));
        assertFalse(Etc2AlphaEncoder.eligible(512, 8, 4, 0, 4, true, true, true));
        assertEquals(37496, Etc2AlphaEncoder.GL_COMPRESSED_RGBA8_ETC2_EAC);
    }

    @Test public void flatSheerRoundTripsNearExact() {
        int w = 64, h = 64;
        byte[] src = new byte[w * h * 4];
        for (int i = 0; i < w * h; i++) {
            src[i * 4] = (byte) 200; src[i * 4 + 1] = 100;
            src[i * 4 + 2] = 50; src[i * 4 + 3] = 64; // sheer
        }
        Etc2AlphaEncoder.Result r = Etc2AlphaEncoder.encodeMipChain(src, w, h);
        assertNotNull(r);
        assertTrue("flat sheer accepted", r.accepted);
        byte[] dec = decodeLevel(r.levels[0], w, h);
        for (int i = 0; i < w * h; i++) {
            assertTrue(Math.abs((dec[i * 4 + 3] & 255) - 64) <= 2);
            assertTrue(Math.abs((dec[i * 4] & 255) - 200) <= 10);
        }
    }

    @Test public void gradientAndFoliageAccepted() {
        int w = 256, h = 256;
        byte[] grad = new byte[w * h * 4];
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
            int o = (y * w + x) * 4;
            grad[o] = (byte) x; grad[o + 1] = (byte) y;
            grad[o + 2] = (byte) ((x + y) / 2);
            grad[o + 3] = (byte) (40 + x * 200 / w);
        }
        Etc2AlphaEncoder.Result rg = Etc2AlphaEncoder.encodeMipChain(grad, w, h);
        assertTrue("gradient accepted mae=" + rg.meanAbsError, rg.accepted);
        double[] eg = visibleErrors(grad, decodeLevel(rg.levels[0], w, h));
        assertTrue("gradient mae " + eg[0], eg[0] < 8);

        // Foliage cutout: smooth green, alpha 0/255 leaf shapes,
        // garbage RGB under transparent texels.
        byte[] fol = new byte[w * h * 4];
        Random rnd = new Random(7);
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
            int o = (y * w + x) * 4;
            boolean leaf = Math.sin(x * 0.11) + Math.cos(y * 0.13) > 0.2;
            fol[o] = (byte) (leaf ? 40 + x / 4 : rnd.nextInt(256));
            fol[o + 1] = (byte) (leaf ? 120 + y / 4 : rnd.nextInt(256));
            fol[o + 2] = (byte) (leaf ? 30 : rnd.nextInt(256));
            fol[o + 3] = (byte) (leaf ? 255 : 0);
        }
        Etc2AlphaEncoder.Result rf = Etc2AlphaEncoder.encodeMipChain(fol, w, h);
        assertTrue("foliage accepted mae=" + rf.meanAbsError
                + " bad=" + rf.badTexelFraction, rf.accepted);
        byte[] dec = decodeLevel(rf.levels[0], w, h);
        int agree = 0;
        for (int i = 0; i < w * h; i++) {
            boolean srcLeaf = (fol[i * 4 + 3] & 255) > 127;
            boolean decLeaf = (dec[i * 4 + 3] & 255) > 127;
            if (srcLeaf == decLeaf) agree++;
        }
        assertTrue("cutout side preserved " + agree,
                agree > w * h * 0.98);
    }

    @Test public void sharpHudLikeRejectedToFallback() {
        int w = 256, h = 256;
        byte[] hud = new byte[w * h * 4];
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
            int o = (y * w + x) * 4;
            // Texel-scale multi-hue detail: saturated palette
            // chosen per texel (dense icon/texture detail
            // beyond ETC2 block resolution) -- the shape
            // the error gate must reject. (Coarser HUD art,
            // e.g. 2px black-on-white strokes, encodes
            // within the error bound and is accepted on
            // measured error, not on class; a 1px checker
            // is representable via modifier sign.)
            int pick = (x * 31 + y * 17 + ((x ^ y) * 13)) % 5;
            int[][] palette = {{255,0,0},{0,255,0},{0,0,255},
                               {0,0,0},{255,255,255}};
            hud[o] = (byte) palette[pick][0];
            hud[o + 1] = (byte) palette[pick][1];
            hud[o + 2] = (byte) palette[pick][2];
            hud[o + 3] = (byte) 255;
        }
        Etc2AlphaEncoder.Result r = Etc2AlphaEncoder.encodeMipChain(hud, w, h);
        assertFalse("sharp HUD-like must fall back mae=" + r.meanAbsError
                + " bad=" + r.badTexelFraction, r.accepted);
    }

    @Test public void mipChainShapeAndSizes() {
        int w = 100, h = 50; // NPOT, ES3-legal
        byte[] src = new byte[w * h * 4];
        for (int i = 0; i < w * h; i++) {
            src[i * 4] = 90; src[i * 4 + 1] = (byte) 140;
            src[i * 4 + 2] = 60; src[i * 4 + 3] = (byte) 200;
        }
        Etc2AlphaEncoder.Result r = Etc2AlphaEncoder.encodeMipChain(src, w, h);
        assertEquals(7, r.levels.length); // 100,50,25,12,6,3,1
        int[][] dims = {{100,50},{50,25},{25,12},{12,6},{6,3},{3,1},{1,1}};
        for (int l = 0; l < dims.length; l++) {
            assertEquals(dims[l][0], r.levelWidths[l]);
            assertEquals(dims[l][1], r.levelHeights[l]);
            assertEquals(((dims[l][0] + 3) / 4) * ((dims[l][1] + 3) / 4) * 16,
                    r.levels[l].length);
            decodeLevel(r.levels[l], dims[l][0], dims[l][1]);
        }
        // 512 RGBA8+mips = 1,398,101 B class; ETC2 chain 8bpp.
        assertEquals(128 * 128 * 16, Etc2AlphaEncoder.encodedSize(512, 512));
    }

    @Test public void sidecarRoundTripAndCorruption() {
        int w = 64, h = 32;
        byte[] src = new byte[w * h * 4];
        for (int i = 0; i < w * h; i++) {
            src[i * 4] = 120; src[i * 4 + 1] = 80;
            src[i * 4 + 2] = 40; src[i * 4 + 3] = (byte) 180;
        }
        Etc2AlphaEncoder.Result r = Etc2AlphaEncoder.encodeMipChain(src, w, h);
        assertTrue(r.accepted);
        byte[] data = Etc2AlphaEncoder.serialize(r, w, h);
        Etc2AlphaEncoder.Result back = Etc2AlphaEncoder.deserialize(data, w, h);
        assertNotNull(back);
        assertTrue(back.accepted);
        assertEquals(r.levels.length, back.levels.length);
        for (int l = 0; l < r.levels.length; l++) {
            assertTrue(java.util.Arrays.equals(r.levels[l], back.levels[l]));
        }
        // Wrong dimensions / truncation / corruption: null,
        // caller re-encodes from source pixels.
        assertTrue(Etc2AlphaEncoder.deserialize(data, 32, 32) == null);
        assertTrue(Etc2AlphaEncoder.deserialize(
                java.util.Arrays.copyOf(data, data.length - 1), w, h) == null);
        byte[] corrupt = data.clone();
        corrupt[0] = 0;
        assertTrue(Etc2AlphaEncoder.deserialize(corrupt, w, h) == null);
        // Rejected marker round-trips as rejected, no levels.
        byte[] noise = new byte[w * h * 4];
        new Random(3).nextBytes(noise);
        Etc2AlphaEncoder.Result rej = Etc2AlphaEncoder.encodeMipChain(noise, w, h);
        assertFalse(rej.accepted);
        Etc2AlphaEncoder.Result rejBack = Etc2AlphaEncoder.deserialize(
                Etc2AlphaEncoder.serialize(rej, w, h), w, h);
        assertNotNull(rejBack);
        assertFalse(rejBack.accepted);
        assertEquals(0, rejBack.levels.length);
    }

    @Test public void wiringPins() throws Exception {
        String base = "../app/src/main/java/com/lumiyaviewer/lumiya/";
        String gl = read(base + "render/glres/textures/GLLoadedTexture.java");
        assertTrue(gl.contains("Etc2AlphaEncoder"));
        assertTrue(gl.contains("getHasGL30()"));
        String cache = read(base + "render/glres/textures/GLTextureCache.java");
        assertTrue(cache.contains("TextureClass.Prim"));
        assertTrue(cache.contains("compressedTextures"));
        String terrain = read(base + "render/glres/textures/GLTerrainTextureCache.java");
        assertFalse(terrain.contains("Etc2"));
        String oj = read(base + "openjpeg/OpenJPEG.java");
        // Basic/mutable paths never see ETC2; histogram source
        // pixels untouched; ETC1 path unchanged.
        assertFalse(oj.contains("37496"));
        assertTrue(oj.contains("CompressETC1"));
        String tc = read(base + "res/textures/TextureCache.java");
        assertTrue(tc.contains("jpeg.CompressETC1()"));
        assertTrue(tc.contains("etc2v1"));
        assertTrue(tc.contains("deleteEtc2CacheFiles"));
        assertFalse(tc.contains("encodeMipChain"));
        String refresher = read(base + "res/textures/TextureRefresher.java");
        assertTrue(refresher.contains("deleteEtc2CacheFiles"));
        assertTrue(gl.contains("loadOrEncodeEtc2"));
        assertTrue(gl.contains("GL_COMPRESSED_RGBA8_ETC2_EAC"));
        // Sculpt storePath fence.
        String cls = read(base + "render/tex/TextureClass.java");
        assertTrue(cls.contains("Sculpt(\"sculpt2\")"));
        assertTrue(cls.contains("Prim(\"textures\")"));
    }
}
