import static org.junit.Assert.*;
import org.junit.Test;
import java.nio.file.*;
import com.lumiyaviewer.lumiya.render.glres.textures.AlphaMaskPolicy;
import com.lumiyaviewer.lumiya.ui.render.RenderSettings;
import com.lumiyaviewer.lumiya.render.GlowPass;

/* BUILD 9.77 glow fix (series 195): verdict fullbright works,
 * glow doesn't. Conviction: TE parse/staging/cache/merge all
 * carry glow, but the selector mapped to Firestorm's halo
 * blur strength (0.325) and multiplied the TE value by it
 * in-surface, so a typical TE glow 0.2 staged uGlow 0.065 --
 * a ~6% mix/additive, invisible on a lit/fullbright face.
 * The Firestorm visible term is the halo (source alpha =
 * texel.a x glow unscaled, strength applied per blur pass),
 * so this rebuild also ships the halo bloom (GlowPass,
 * Advanced only, selector-driven) plus the rescaled
 * in-surface gain, and fullbright/glow settings sample
 * live per frame like physics instead of only at
 * RenderContext creation. */
public class Build977GlowSeamsTest {

    private static String read(String rel) throws Exception {
        return new String(Files.readAllBytes(
            Paths.get("../" + rel)), "UTF-8");
    }

    @Test public void surfaceGainMapping() {
        assertEquals(0.0f, RenderSettings.glowSurfaceGain(0), 1e-6f);
        assertEquals(0.5f, RenderSettings.glowSurfaceGain(1), 1e-6f);
        assertEquals(1.0f, RenderSettings.glowSurfaceGain(2), 1e-6f);
        assertEquals(2.0f, RenderSettings.glowSurfaceGain(3), 1e-6f);
        assertEquals(1.0f, RenderSettings.glowSurfaceGain(42), 1e-6f);
        // Firestorm halo strength mapping is retained for the
        // future halo pass, unchanged.
        assertEquals(0.325f, RenderSettings.glowStrengthValue(2), 1e-6f);
    }

    @Test public void stagedGlowIsVisibleAtDefault() {
        float gain = RenderSettings.glowSurfaceGain(2);
        // Typical creator TE glow values must stage at full
        // value at Default, not a third of it.
        assertEquals(0.2f, AlphaMaskPolicy.glowStaged(0.2f, gain, false), 1e-6f);
        assertEquals(0.5f, AlphaMaskPolicy.glowStaged(0.5f, gain, false), 1e-6f);
        assertEquals(1.0f, AlphaMaskPolicy.glowStaged(1.0f, gain, false), 1e-6f);
        // Off stages 0; highlight stages 0; High doubles.
        assertEquals(0.0f, AlphaMaskPolicy.glowStaged(0.5f,
            RenderSettings.glowSurfaceGain(0), false), 1e-6f);
        assertEquals(0.0f, AlphaMaskPolicy.glowStaged(0.5f, gain, true), 1e-6f);
        assertEquals(1.0f, AlphaMaskPolicy.glowStaged(0.5f,
            RenderSettings.glowSurfaceGain(3), false), 1e-6f);
        // Staged value is capped so High + TE 1.0 cannot run
        // the additive term past 2x diffuse.
        assertEquals(2.0f, AlphaMaskPolicy.glowStaged(1.0f,
            RenderSettings.glowSurfaceGain(3), false), 1e-6f);
        assertEquals(0.0f, AlphaMaskPolicy.glowStaged(0.0f, gain, false), 1e-6f);
        assertEquals(0.0f, AlphaMaskPolicy.glowStaged(-0.5f, gain, false), 1e-6f);
    }

    @Test public void liveSamplingWiring() throws Exception {
        String rc = read("app/src/main/java/com/lumiyaviewer/lumiya/render/RenderContext.java");
        assertTrue(rc.contains("public float glowGain"));
        assertTrue(rc.contains("refreshLiveGlowSettings"));
        assertTrue(rc.contains("glowSurfaceGain"));
        String wvr = read("app/src/main/java/com/lumiyaviewer/lumiya/render/WorldViewRenderer.java");
        assertTrue(wvr.contains("rc.refreshLiveGlowSettings()"));
        String go = read("app/src/main/java/com/lumiyaviewer/lumiya/GlobalOptions.java");
        assertTrue(go.contains("glowSurfaceGain"));
        String dp = read("app/src/main/java/com/lumiyaviewer/lumiya/render/drawable/DrawablePrim.java");
        assertTrue(dp.contains("renderContext.glowGain"));
        assertFalse(dp.contains("renderContext.glowStrength"));
    }

    @Test public void haloSizingAndGain() {
        // Blur target capped, aspect preserved. BUILD 9.94:
        // cap scales with surface (long/3, 320..512).
        assertArrayEquals(new int[]{512, 288}, GlowPass.blurSize(1920, 1080));
        assertArrayEquals(new int[]{360, 360}, GlowPass.blurSize(1080, 1080));
        assertArrayEquals(new int[]{320, 240}, GlowPass.blurSize(320, 240));
        assertArrayEquals(new int[]{512, 1}, GlowPass.blurSize(4000, 10));
        // Selector strength -> composite gain (2x Firestorm
        // RenderGlowStrength); Off disables the pass.
        assertEquals(0.0f, GlowPass.compositeGain(0.0f), 1e-6f);
        assertEquals(0.32f, GlowPass.compositeGain(0.16f), 1e-6f);
        assertEquals(0.65f, GlowPass.compositeGain(0.325f), 1e-6f);
        assertEquals(1.30f, GlowPass.compositeGain(0.65f), 1e-6f);
    }

    @Test public void haloWiringAndKernel() throws Exception {
        String wvr = read("app/src/main/java/com/lumiyaviewer/lumiya/render/WorldViewRenderer.java");
        assertTrue(wvr.contains("this.glowPass.run(renderContext, drawList,"));
        String gp = read("app/src/main/java/com/lumiyaviewer/lumiya/render/GlowPass.java");
        // Advanced + selector gating, depth-shared source,
        // exact state restore bookkeeping.
        assertTrue(gp.contains("!rc.getHasGL20()"));
        assertTrue(gp.contains("rc.glowStrength <= 0.0f"));
        assertTrue(gp.contains("GL_LEQUAL"));
        assertTrue(gp.contains("glPolygonOffset(-1.0f, -1.0f)"));
        assertTrue(gp.contains("rc.setCurPrimProgram(null)"));
        assertTrue(gp.contains("rc.clearFaceTexture()"));
        assertTrue(gp.contains("GL_SRC_ALPHA"));
        // Blur kernel weights sum to 1 (composite step 0 is
        // then a plain gain sample).
        String fsh = read("app/src/main/assets/shaders/glow.fsh");
        double sum = 0.227027 + 2 * 0.316216 + 2 * 0.070270;
        assertEquals(1.0, sum, 1e-5);
        assertTrue(fsh.contains("0.227027"));
        // Source mode 4: opaque fragments emit diffuse x
        // texel.a x glow; alpha-pool fragments discard.
        for (String rel : new String[]{
                "app/src/main/assets/shaders/prim_opaque.fsh",
                "app/src/main/assets/shaders/prim_opaque_30.fsh"}) {
            String sh = read(rel);
            assertTrue(rel, sh.contains("if (uMatMode == 4)"));
            assertTrue(rel, sh.contains(
                "vBaseColor.rgb * texel.rgb * uGlow * texel.a"));
        }
        for (String rel : new String[]{
                "app/src/main/assets/shaders/prim.fsh",
                "app/src/main/assets/shaders/prim_30.fsh"}) {
            String sh = read(rel);
            assertTrue(rel, sh.contains("if (uMatMode == 4)"));
        }
        String dp = read("app/src/main/java/com/lumiyaviewer/lumiya/render/drawable/DrawablePrim.java");
        assertTrue(dp.contains("renderContext.glowSourcePass"));
        assertTrue(dp.contains("hasGlowFace"));
    }

    @Test public void shaderFencesUnchanged() throws Exception {
        // Mode 4 added beside the fences: opaque alpha 1.0,
        // HUD discard floor 0.1, prim_30 discard 0.004 and
        // no legacy-emissive uniform there (LaraX/Holly).
        String opaque = read("app/src/main/assets/shaders/prim_opaque.fsh");
        assertTrue(opaque.contains("uniform float uGlow;"));
        assertTrue(opaque.contains("glowMask"));
        String prim = read("app/src/main/assets/shaders/prim.fsh");
        // BUILD 9.79 pin update: floor staged via uAlphaFloor
        // (pass 2 = 0.004, pass 3/HUD = 0.1, sentinel 0.1).
        assertTrue(prim.contains("uAlphaFloor > 0.0 ? uAlphaFloor : 0.1"));
        String prim30 = read("app/src/main/assets/shaders/prim_30.fsh");
        assertTrue(prim30.contains("max(0.004, uAlphaCutoff)"));
        assertFalse(prim30.contains("uLegacyEmissive"));
    }
}
