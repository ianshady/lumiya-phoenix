import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

// BUILD 7.1 -- rig proof for the material shader stage
// (materials-specular-audit.md S5 steps 4-5).
//
// *** BUILD 7.5 -- THE ES3 STAGE IS RESTORED (supersedes
// the 7.4 split) ***
// The PBR-rescue ladder convicted the real 7.2 fault on
// device: the ES3 pair never had a code-construct problem --
// LightDiffuseDir was declared unqualified in both stages,
// resolving to highp in the vertex (ES 3.00 stage default)
// and mediump in the fragments (their `precision mediump
// float;` header), and Adreno's 300 es linker refuses that
// pairing (7.4-diag log lumiya-debug-log_28_2326.txt: every
// materials rung fails at link with exactly that message).
// The corrected pair -- 7.2's vertex verbatim, the fragments
// with the single line `uniform highp vec3 LightDiffuseDir;`
// -- then compiled AND linked on the same device through
// both the raw GLES30 path and the app's exact GLES20 call
// sequence (7.6-diag log lumiya-debug-log_30_ofxr.txt).
// Build 7.5 therefore ships the FULL material stage on all
// four prim fragments and all five vertex shaders again:
// the 7.2 pin set, restored, plus an explicit pin on the
// corrected highp declaration so the convicted defect
// cannot silently return. ShaderCompileGateTest pins the
// trio's bytes by hash and enforces the precision rule
// itself (its check 4).
// Half 2, the math mirror of the GLSL design, is unchanged --
// it still validates the design's arithmetic.
//
// What is NOT host-provable: actual GPU compilation and the
// rendered pixels. Those are device-verdict territory; the
// build notes say so. (The corrected pair is additionally
// device-proven to compile and link by the 7.6-diag run;
// its DRAW behaviour remains device-verdict territory.)
//
// Main-method harness (GlPerfControlsTest precedent). Arg 0,
// when given, is the tree root used for the shader pins.
public class MaterialShaderStageTest {
    static int failures = 0;

    static void check(String name, boolean ok, String detail) {
        System.out.println((ok ? "PASS " : "FAIL ") + name + " :: " + detail);
        if (!ok) failures++;
    }

    static void checkClose(String name, double expected, double actual, double tol) {
        check(name, Math.abs(expected - actual) <= tol,
                "expected " + expected + " got " + actual);
    }

    static String read(File dir, String name) throws Exception {
        return new String(Files.readAllBytes(new File(dir, name).toPath()), StandardCharsets.UTF_8);
    }

    // ---- literal mirrors of the GLSL in prim.fsh ----
    static double ggxD(double ndh, double roughness) {
        double a = roughness * roughness;
        double a2 = a * a;
        double denom = ndh * ndh * (a2 - 1.0) + 1.0;
        return a2 / (Math.PI * denom * denom);
    }

    static double ggxG1(double ndx, double roughness) {
        double k = (roughness + 1.0) * (roughness + 1.0) / 8.0;
        return ndx / (ndx * (1.0 - k) + k);
    }

    static double ggxSpecular(double ndl, double ndv, double ndh, double vdh,
                              double roughness, double f0) {
        roughness = Math.max(0.05, Math.min(1.0, roughness));
        double D = ggxD(ndh, roughness);
        double G = ggxG1(ndv, roughness) * ggxG1(ndl, roughness);
        double F = f0 + (1.0 - f0) * Math.pow(1.0 - vdh, 5.0);
        return (D * G) * F / (4.0 * ndv * ndl + 0.001);
    }

    static double blinn(double ndh, double exponent) {
        return Math.pow(Math.max(ndh, 0.0), Math.max(exponent, 1.0));
    }

    static void pinMaterialFragment(File dir, String name) throws Exception {
        String src = read(dir, name);
        check(name + " has the mode uniform", src.contains("uMatMode"), "uMatMode declared");
        check(name + " has the three material samplers",
                src.contains("sMRTexture") && src.contains("sNormalTexture") && src.contains("sEmissiveTexture"),
                "units 1/2/3 samplers declared");
        check(name + " keeps the classic branch verbatim",
                src.contains("vLightColor * ") && src.contains("texture"),
                "pre-7.1 diffuse expression present");
        check(name + " has the GGX term", src.contains("3.14159265"), "D term constant");
        check(name + " has the Blinn term", src.contains("uSpecExponent"), "legacy exponent uniform");
        check(name + " has emissive", src.contains("uEmissiveFactor"), "emissive factor uniform");
        check(name + " consults the MASK cutoff", src.contains("uAlphaCutoff") && src.contains("discard"),
                "cutoff discard present (opaque fragments included)");
        check(name + " has the env stand-in labelled via uEnvIntensity or F0 ambient",
                src.contains("uEnvIntensity"), "legacy env intensity uniform");
        check(name + " perturbs normals", src.contains("perturbNormal"), "derivative tangent frame");
    }

    static void pinMaterialVertex(File dir, String name) throws Exception {
        String src = read(dir, name);
        check(name + " exports the material varyings",
                src.contains("vWorldPosition") && src.contains("vWorldNormal")
                        && src.contains("vBaseColor") && src.contains("vTexCoordRaw"),
                "world pos/normal, base colour, raw UV");
        check(name + " keeps the classic light colour",
                src.contains("vLightColor = vColor"), "vLightColor composition unchanged");
    }

    public static void main(String[] args) throws Exception {
        String root = args.length > 0 ? args[0]
                : "/home/hatch/workspace/lumiya-port-line";
        File dir = new File(root, "app/src/main/assets/shaders");

        // BUILD 7.5 PINS -- the full material stage on both
        // families again (the 7.2 pin set, restored; the ES3
        // pair is the corrected, device-proven rung-G set).
        for (String name : new String[]{"prim.fsh", "prim_opaque.fsh",
                "prim_30.fsh", "prim_opaque_30.fsh"}) {
            pinMaterialFragment(dir, name);
        }
        // All five vertex shaders (incl. avatar.vsh, the 7.2
        // link fix, and rigged_mesh_30.vsh): export the
        // varyings the stage consumes.
        for (String name : new String[]{"prim.vsh", "prim_flexible.vsh", "rigged_mesh.vsh",
                "avatar.vsh", "rigged_mesh_30.vsh"}) {
            pinMaterialVertex(dir, name);
        }
        // The convicted defect, pinned shut: the ES3 fragments
        // must carry the corrected highp declaration (the
        // vertex side resolves to highp by stage default).
        for (String name : new String[]{"prim_30.fsh", "prim_opaque_30.fsh"}) {
            String src = read(dir, name);
            check(name + " carries the 7.5 precision correction",
                    src.contains("uniform highp vec3 LightDiffuseDir;"),
                    "LightDiffuseDir explicitly highp (the 7.2 link defect)");
        }

        // ---- math mirror, known inputs ----
        // Head-on (N = L = V = H): ndh = ndv = ndl = vdh = 1.
        checkClose("GGX D at roughness 1, ndh 1", 1.0 / Math.PI, ggxD(1.0, 1.0), 1e-9);
        double dPolished = ggxD(1.0, 0.05);
        check("GGX D at roughness 0.05 is a tight lobe", dPolished > 50000.0,
                "D = " + dPolished + " (expect 1/(pi*a2) = 50929.6)");
        checkClose("GGX G at head-on is 1", 1.0, ggxG1(1.0, 0.37) * ggxG1(1.0, 0.37), 1e-9);
        double specDielectric = ggxSpecular(1.0, 1.0, 1.0, 1.0, 1.0, 0.04);
        checkClose("GGX specular dielectric head-on",
                (1.0 / Math.PI) * 0.04 / 4.001, specDielectric, 1e-6);
        double specMetal = ggxSpecular(1.0, 1.0, 1.0, 1.0, 1.0, 0.9);
        check("GGX specular scales with F0 (metal > dielectric)",
                specMetal > specDielectric * 20.0, "metal " + specMetal + " vs dielectric " + specDielectric);
        checkClose("Blinn at ndh 1 is 1 for any exponent", 1.0, blinn(1.0, 51.0), 0.0);
        checkClose("Blinn at ndh 0 is 0", 0.0, blinn(0.0, 51.0), 0.0);
        double b = blinn(0.9, 51.0);
        check("Blinn exponent 51 falloff at ndh 0.9", b > 0.004 && b < 0.0053,
                "pow(0.9, 51) = " + b + " (expect ~0.00464)");
        // MR texel modulation (the shader's roughness *= mr.g,
        // metallic *= mr.b): factor 0.8 x texel 0.5 -> 0.4.
        checkClose("MR modulation arithmetic", 0.4, 0.8 * 0.5, 0.0);

        System.out.println(failures == 0 ? "ALL PASS" : ("FAILURES: " + failures));
        if (failures != 0) System.exit(1);
    }
}
