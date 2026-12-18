import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.lumiyaviewer.lumiya.render.glres.textures.AlphaMaskPolicy;
import com.lumiyaviewer.lumiya.render.glres.textures.MipmapPolicy;
import com.lumiyaviewer.lumiya.render.tex.DrawableTextureParams;
import com.lumiyaviewer.lumiya.render.tex.TextureClass;
import com.lumiyaviewer.lumiya.res.textures.TextureCache;
import com.lumiyaviewer.lumiya.slproto.prims.FaceMaterial;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.UUID;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/** BUILD 9.31 (sculpt trees round 7): two Firestorm-parity
 *  fixes. (1) Sculpt-map decode exempt from the texture-size
 *  tier cap: sculpt maps are geometry input, Firestorm
 *  forces discard 0 and the user texture preference never
 *  discards sculpt geometry; Phoenix's build-62 gate capped
 *  sculpt too and the native cap loop halves BOTH axes, so
 *  an 8x512/16x1024 source at tier 256 decoded to 4x256
 *  (four position columns) and baked into the unversioned
 *  sculpt-raw cache. StorePath bumped to sculpt2 so cached
 *  cap-reduced raws regenerate. Prim face cap unchanged
 *  (9.29 HUD mipmap fence). (2) Auto alpha-mask material
 *  qualification narrowed to Firestorm canRenderAsMask:
 *  only glTF/PBR and legacy BLEND disqualify; shiny-only
 *  and legacy NONE/MASK records qualify, with the staged
 *  cutoff floored at 0.33 so they cannot draw solid in
 *  the opaque pass. HUD pass 3 / basic ES1 never qualify.
 *  Plus UDP texture fetch .part+rename. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class Build931SeamsTest {

    static String read(String rel) throws Exception {
        return new String(Files.readAllBytes(Paths.get(rel)));
    }

    /** Model of the native cap loop (disasm-verified round 7):
     *  cp_reduce=0; while (w>maxW || h>maxH) { w>>=1; h>>=1; }
     *  with maxW=maxH=cap; cap 0 is the uncapped constructor
     *  (native args 0,0 -> no reduction at all). */
    static int[] decodedDims(int w, int h, int cap) {
        if (cap == 0) {
            return new int[]{w, h};
        }
        while (w > cap || h > cap) {
            w >>= 1;
            h >>= 1;
        }
        return new int[]{w, h};
    }

    @Test public void sculptDecodeUncappedAtEveryTier() {
        for (int tier : new int[]{256, 512, 1024}) {
            assertEquals("sculpt tier " + tier, 0,
                    TextureCache.decodeCapFor(TextureClass.Sculpt, tier));
        }
        // The tree-pair shapes: uncapped decode keeps source
        // dims at tier 256 where the old gate collapsed them.
        int[][] sources = {{4, 256}, {8, 512}, {16, 1024}, {1024, 16}, {32, 2048}};
        for (int[] s : sources) {
            int[] d = decodedDims(s[0], s[1],
                    TextureCache.decodeCapFor(TextureClass.Sculpt, 256));
            assertEquals(s[0], d[0]);
            assertEquals(s[1], d[1]);
        }
        // What the old capped path did to the same sources
        // (the convicted mechanism, for the record):
        assertEquals(4, decodedDims(16, 1024, 256)[0]);
        assertEquals(256, decodedDims(16, 1024, 256)[1]);
        assertEquals(4, decodedDims(8, 512, 256)[0]);
    }

    @Test public void primAndOtherClassesStillCapped() {
        // HARD FENCE: prim face textures keep the tier cap
        // exactly (9.29 HUD mipmap fix rides this pipeline).
        for (int tier : new int[]{256, 512, 1024}) {
            assertEquals(tier, TextureCache.decodeCapFor(TextureClass.Prim, tier));
            assertEquals(tier, TextureCache.decodeCapFor(TextureClass.Baked, tier));
            assertEquals(tier, TextureCache.decodeCapFor(TextureClass.Asset, tier));
            assertEquals(tier, TextureClass.Terrain == null ? -1
                    : TextureCache.decodeCapFor(TextureClass.Terrain, tier));
        }
        int[] d = decodedDims(1024, 1024,
                TextureCache.decodeCapFor(TextureClass.Prim, 256));
        assertEquals(256, d[0]);
        assertEquals(256, d[1]);
    }

    @Test public void sculptRawPathBumpedPrimPathsUnchanged() {
        UUID id = UUID.fromString("a65cac9c-0000-4000-8000-000000000000");
        File dir = new File("/cache/tex2");
        String sculpt = DrawableTextureParams.create(id, TextureClass.Sculpt)
                .getTextureRawPath(dir, true).getPath();
        assertTrue(sculpt, sculpt.contains("sculpt2-raw/"));
        assertFalse(sculpt, sculpt.contains("/sculpt-raw/"));
        assertTrue(sculpt.endsWith(id + ".raw"));
        // No -hq split for sculpt, either quality flag.
        String sculptLow = DrawableTextureParams.create(id, TextureClass.Sculpt)
                .getTextureRawPath(dir, false).getPath();
        assertEquals(sculpt, sculptLow);
        assertEquals("sculpt2", TextureClass.Sculpt.getStorePath());
        // Prim paths byte-identical to 9.30.
        assertTrue(DrawableTextureParams.create(id, TextureClass.Prim)
                .getTextureRawPath(dir, true).getPath().contains("textures-hq-raw/"));
        assertTrue(DrawableTextureParams.create(id, TextureClass.Prim)
                .getTextureRawPath(dir, false).getPath().contains("textures-raw/"));
        assertEquals("textures", TextureClass.Prim.getStorePath());
    }

    @Test public void maskMaterialQualificationMatrix() {
        // Firestorm canRenderAsMask: glTF disqualifies,
        // legacy BLEND (1) disqualifies, nothing else does.
        assertTrue(AlphaMaskPolicy.materialDisqualifies(true, false, 0));  // PBR opaque
        assertTrue(AlphaMaskPolicy.materialDisqualifies(true, false, 1));  // PBR mask
        assertTrue(AlphaMaskPolicy.materialDisqualifies(true, false, 2));  // PBR blend
        assertFalse(AlphaMaskPolicy.materialDisqualifies(false, true, 0)); // legacy NONE
        assertTrue(AlphaMaskPolicy.materialDisqualifies(false, true, 1));  // legacy BLEND
        assertFalse(AlphaMaskPolicy.materialDisqualifies(false, true, 2)); // legacy MASK
        assertTrue(AlphaMaskPolicy.materialDisqualifies(false, true, 3)); // legacy EMISSIVE (9.63: auto-mask cutoff would discard skin)
        assertFalse(AlphaMaskPolicy.materialDisqualifies(false, false, 0)); // shiny
        // Real shiny-synthesised record (the convicted case):
        FaceMaterial shiny = FaceMaterial.fromShiny(2);
        assertTrue(shiny != null && !shiny.pbr && !shiny.fromLegacy);
        assertFalse(AlphaMaskPolicy.materialDisqualifies(
                shiny.pbr, shiny.fromLegacy, shiny.alphaMode));
        // End-to-end qualification with those verdicts:
        assertTrue(AlphaMaskPolicy.qualifies(true, true, 0f, false,
                AlphaMaskPolicy.materialDisqualifies(false, false, 0), 1, true));
        assertTrue(AlphaMaskPolicy.qualifies(true, true, 0f, false,
                AlphaMaskPolicy.materialDisqualifies(false, true, 0), 1, true));
        assertTrue(AlphaMaskPolicy.qualifies(true, true, 0f, false,
                AlphaMaskPolicy.materialDisqualifies(false, true, 2), 2, true));
        assertFalse(AlphaMaskPolicy.qualifies(true, true, 0f, false,
                AlphaMaskPolicy.materialDisqualifies(false, true, 1), 1, true));
        assertFalse(AlphaMaskPolicy.qualifies(true, true, 0f, false,
                AlphaMaskPolicy.materialDisqualifies(true, false, 0), 1, true));
        // No material at all still qualifies (9.30 case).
        assertTrue(AlphaMaskPolicy.qualifies(true, true, 0f, false, false, 1, true));
    }

    @Test public void hudAndEs1FenceAndStagedCutoff() {
        // HARD FENCE: HUD pass 3 and basic ES1 never qualify,
        // shiny record or not.
        assertFalse(AlphaMaskPolicy.qualifies(true, true, 0f, false,
                AlphaMaskPolicy.materialDisqualifies(false, false, 0), 3, true));
        assertFalse(AlphaMaskPolicy.qualifies(true, true, 0f, false, false, 3, true));
        assertFalse(AlphaMaskPolicy.qualifies(true, true, 0f, false,
                AlphaMaskPolicy.materialDisqualifies(false, false, 0), 1, false));
        assertEquals(0.33f, AlphaMaskPolicy.CUTOFF, 0.0f);
        // Staged cutoff: mask-routed shiny/NONE (-1) floors
        // at 0.33; legacy MASK keeps max(own, 0.33);
        // non-mask faces stage their material value as-is.
        assertEquals(0.33f, AlphaMaskPolicy.stagedCutoff(true, -1.0f), 0.0f);
        assertEquals(0.33f, AlphaMaskPolicy.stagedCutoff(true, 0.1f), 0.0f);
        assertEquals(0.5f, AlphaMaskPolicy.stagedCutoff(true, 0.5f), 0.0f);
        assertEquals(-1.0f, AlphaMaskPolicy.stagedCutoff(false, -1.0f), 0.0f);
        assertEquals(0.5f, AlphaMaskPolicy.stagedCutoff(false, 0.5f), 0.0f);
        // 9.29 mipmap matrix spot-pins (HUD fence).
        assertFalse(MipmapPolicy.eligible(192, 192, false, false));
        assertTrue(MipmapPolicy.eligible(192, 192, false, true));
        assertFalse(MipmapPolicy.eligible(256, 256, true, true));
        assertTrue(MipmapPolicy.eligible(256, 256, false, false));
    }

    @Test public void wiringSeams() throws Exception {
        String base = "../app/src/main/java/com/lumiyaviewer/lumiya/";
        String tc = read(base + "res/textures/TextureCache.java");
        assertTrue(tc.contains("decodeCapFor(params.getTextureClass()"));
        assertTrue(tc.contains("new OpenJPEG(source, params.getTextureClass(),"));
        assertTrue(tc.contains("OpenJPEG.ImageFormat.JPEG2000, true)"));
        // Prim capped ctor retained verbatim.
        assertTrue(tc.contains(
                "new OpenJPEG(source, cap, cap, params.getTextureClass() == TextureClass.Prim)"));
        // Sculpt still never ETC1 (Prim-only gate).
        assertTrue(tc.contains(
                "params.getTextureClass() == TextureClass.Prim && GlobalOptions.INSTANCE.getInstance().compressedTextures"));
        String prim = read(base + "render/drawable/DrawablePrim.java");
        assertTrue(prim.contains("AlphaMaskPolicy.materialDisqualifies("));
        assertTrue(prim.contains("AlphaMaskPolicy.stagedCutoff(autoMask,"));
        assertFalse(prim.contains("glow, this.isRiggedMesh, matDraw != null"));
        String udp = read(base + "slproto/modules/texfetcher/TextureUDPTransfer.java");
        assertTrue(udp.contains("\".part\""));
        assertTrue(udp.contains(".renameTo(this.outputFile)"));
        assertFalse(udp.contains("new FileOutputStream(this.outputFile)"));
    }
}
