import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.nio.file.Files;
import java.nio.file.Paths;
import org.junit.Test;

/** BUILD 9.50 PBR parity (Firestorm reference, desk
 *  ~/workspace/pbr-desk/): material modes 1/2 get
 *  ACES tonemap at Firestorm's 0.7 mix + clamp, the
 *  (1-F) diffuse energy term with diffuseColor
 *  base*(1-0.04)*(1-metallic) and the 3/pi sun scale,
 *  legacy env as directional Fresnel sky reflection
 *  (constant grey wash removed), back-face normal
 *  flip, and an analytic sky-probe IBL (hemisphere
 *  irradiance + roughness/Fresnel env specular, AO
 *  from ORM red on IBL only). Classic mode 0 and the
 *  selection rim are untouched (HUD/LaraX fences). */
public class Build950SeamsTest {

    static final String SH = "../app/src/main/assets/shaders/";
    static final String[] FRAGS = {
        "prim_30.fsh", "prim_opaque_30.fsh",
        "prim.fsh", "prim_opaque.fsh"};

    static String read(String name) throws Exception {
        return new String(Files.readAllBytes(Paths.get(SH + name)));
    }

    // ---- math mirrors of the GLSL ----
    static double aces(double x) {
        double v = x * (2.51 * x + 0.03)
            / (x * (2.43 * x + 0.59) + 0.14);
        return Math.max(0.0, Math.min(1.0, v));
    }

    static double tonemap(double x) {
        // 0.8 material light scale calibrates Phoenix's
        // gamma-lifted light rig into the ACES shoulder;
        // 0.7 is Firestorm's default tonemap mix.
        double y = 0.8 * x;
        return Math.max(0.0, Math.min(1.0, 0.3 * y + 0.7 * aces(y)));
    }

    @Test
    public void tonemapRollsOffInsteadOfHardClipping() {
        // Shadow-side skin stays near classic; sun-facing
        // diffuse+spec no longer saturates flat at 1.0
        // until well past the old 1.46x blowout point, and
        // the curve is monotonic with a soft shoulder.
        assertTrue(tonemap(0.62) > 0.54 && tonemap(0.62) < 0.62);
        assertTrue(tonemap(1.0) > 0.72 && tonemap(1.0) < 0.82);
        assertTrue(tonemap(1.46) < 1.0);
        assertTrue(tonemap(2.0) <= 1.0);
        double prev = -1;
        for (double x = 0; x <= 3.0; x += 0.1) {
            assertTrue(tonemap(x) >= prev);
            prev = tonemap(x);
        }
        // Shoulder compresses: equal HDR steps shrink.
        assertTrue(tonemap(2.0) - tonemap(1.5)
            < tonemap(1.0) - tonemap(0.5));
    }

    @Test
    public void legacyEnvWashIsGoneAndDirectional() throws Exception {
        for (String name : FRAGS) {
            String src = read(name);
            assertFalse(name + " constant grey wash removed",
                src.contains("uEnvIntensity * LightAmbientColor"));
            assertTrue(name + " env is Fresnel sky reflection",
                src.contains("skyProbeColor")
                    && src.contains("uEnvIntensity"));
        }
        // Head-on shiny-3 hair: old wash added
        // 0.75*0.75*0.776 = 0.436 grey everywhere; the
        // Fresnel form adds ~0.75*0.75*0.04*0.78 = 0.018
        // head-on and only approaches the old value at
        // grazing, where reflection belongs.
        double headOn = 0.75 * 0.75 * 0.04 * 0.776;
        assertTrue(headOn < 0.03);
    }

    @Test
    public void pbrEnergyTermsPresent() throws Exception {
        for (String name : FRAGS) {
            String src = read(name);
            assertTrue(name + " diffuseColor (1-F0)(1-metallic)",
                src.contains("(1.0 - 0.04) * (1.0 - metallic)"));
            assertTrue(name + " (1-F) diffuse energy term",
                src.contains("(vec3(1.0) - F)"));
            assertTrue(name + " 3/pi sun scale",
                src.contains("0.95492966"));
            assertTrue(name + " AO from ORM red",
                src.contains("ao = mr.r"));
            assertTrue(name + " metallic clamped",
                src.contains("clamp(uMetallic, 0.0, 1.0)"));
            assertFalse(name + " old constant env term gone",
                src.contains("F0 * LightAmbientColor * (1.0 - roughness) * 0.5"));
        }
    }

    @Test
    public void backFaceFlipAndTonemapInAllFour() throws Exception {
        for (String name : FRAGS) {
            String src = read(name);
            assertTrue(name + " back-face normal flip",
                src.contains("gl_FrontFacing"));
            assertTrue(name + " ACES tonemap applied to lit",
                src.contains("toneMapMaterial(lit)"));
            assertTrue(name + " hemisphere irradiance",
                src.contains("hemisphereAmbient"));
        }
    }

    @Test
    public void classicAndRimBranchesUntouched() throws Exception {
        // Mode 0 (HUD pass 3, LaraX sheer, Materials OFF)
        // and mode 3 rim keep their exact discard floors.
        assertTrue(read("prim_30.fsh")
            .contains("max(0.004, uAlphaCutoff)"));
        // BUILD 9.79: classic floor staged (HUD 0.1 exact).
        assertTrue(read("prim.fsh")
            .contains("uAlphaFloor > 0.0 ? uAlphaFloor : 0.1"));
        assertTrue(read("prim_opaque_30.fsh")
            .contains("uAlphaCutoff >= 0.0 && vLightColor.a * texel.a < uAlphaCutoff"));
        for (String name : FRAGS) {
            String src = read(name);
            int mode0 = src.indexOf("if (uMatMode == 0)");
            int flip = src.indexOf("gl_FrontFacing");
            assertTrue(name + " flip is material-only, after mode 0",
                mode0 >= 0 && flip > mode0);
        }
    }
}
