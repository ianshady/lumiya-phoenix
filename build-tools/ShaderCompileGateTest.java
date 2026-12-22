import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// BUILD 7.2 -- the compile gate build 7.1 lacked.
//
// Build 7.1 shipped materials shaders that had only ever been
// checked as TEXT (MaterialShaderStageTest pins + a Java math
// mirror). On Nessa's Adreno 750 the 3D view bounced out with
// "Advanced rendering is not available on your hardware":
// RenderContext.compileShaders -> AvatarProgram.Compile threw a
// ShaderCompileException. The fault was a LINK error, not a
// syntax error: 7.1's prim.fsh statically uses four material
// varyings (vBaseColor, vWorldNormal, vWorldPosition,
// vTexCoordRaw); prim.vsh, prim_flexible.vsh and rigged_mesh.vsh
// were taught to write them, but avatar.vsh -- the fourth vertex
// shader paired with prim.fsh (AvatarProgram) -- was missed.
// A fragment shader input with no matching vertex shader output
// is a link-time error under the GLSL ES spec (ES 1.00 s4.3.5 /
// ES 3.00 s4.3.4), and strict drivers (Adreno) enforce it.
//
// This gate closes the hole three ways, over the EXACT sources
// the device compiler sees (the app's own ShaderPreprocessor
// semantics, ported below: Java-level #ifdef resolution against
// the RenderContext macro map + textual macro substitution):
//   1. glslangValidator (Khronos reference compiler, 16.7.0 at
//      ~/workspace/tools/glslang/bin/glslangValidator) compiles
//      every shader in assets/shaders, ESSL 1.00 and 300 es
//      profiles alike.
//   2. glslangValidator links every program pairing the app
//      constructs (RenderContext.compileShaders + Shaders30).
//   3. A varying-consistency check enforces the ES link rule
//      that glslangValidator does NOT: every fragment-shader
//      varying must be declared in the paired vertex shader
//      with the same type. (glslang passes the 7.1 avatar pair;
//      this check fails it -- that asymmetry is the lesson.)
//   4. A uniform-precision check enforces the OTHER link rule
//      glslangValidator does not (added in the PBR-rescue phase 3,
//      after the 7.4-diag ladder run): for 300 es programs, a
//      uniform declared in both stages must resolve to the SAME
//      precision in both -- explicit qualifier if present, else
//      the stage default for the type (vertex float defaults to
//      highp; the fragment default is whatever its
//      `precision ... float;` statement set). Build 7.2's ES3
//      rigged pair failed to link on Nessa's Adreno 750 with
//      "Uniform LightDiffuseDir precision mismatch with other
//      stage": rigged_mesh_30.vsh declares it unqualified
//      (=> highp by vertex default) while prim_30.fsh declares
//      it unqualified under `precision mediump float;`
//      (=> mediump). The check is enforced for 300 es pairs
//      ONLY: the identical textual pattern exists in the ES2
//      (ESSL 1.00) prim family and is device-proven harmless --
//      all 13 ES2 programs linked on the same Adreno in the
//      7.3-diag run -- so for 1.00 pairs the comparison is
//      reported as info lines, never failures.
// Two macro variants are exercised: the device variant
// (__ADRENO__ + __DERIVATIVES__, Nessa's S24 Ultra) and the
// bare floor (neither), so an #ifdef branch that only breaks
// on one class of device still trips the gate.
//
// A missing validator is a FAIL, not a skip: a gate that
// silently passes when its tool is absent is how 7.1 shipped.
//
// BUILD 7.4 addition -- the ES3 rigged trio pin. The 7.3-diag
// device run (lumiya-debug-log_26_gtro.txt) convicted the
// crash 7.2 shipped: every ES2 program compiled+linked on the
// device with the full materials shaders, then the process
// died inside RiggedMeshProgram30's compile/link -- the ES3
// rigged pair. Build 7.4 ships the split set (materials on
// the ES2 prim family only), so this gate also asserts that
// rigged_mesh_30.vsh, prim_30.fsh and prim_opaque_30.fsh are
// BYTE-IDENTICAL to the 7.0 sources (SHA-256 pins below) --
// the pair that has run on her device since long before 7.1.
// A future ES3 rescue build must change these pins
// deliberately, in the open, never as a side effect.
//
// BUILD 7.5 -- THE PIN CHANGE, MADE DELIBERATELY HERE. The
// PBR-rescue ladder convicted the real 7.2 fault on device:
// not a shader construct but check 4's defect class -- the
// unqualified LightDiffuseDir declaration resolving to highp
// in the vertex (ES 3.00 stage default) and mediump in the
// fragments (their `precision mediump float;` header), which
// Adreno's 300 es linker refuses (7.4-diag log
// lumiya-debug-log_28_2326.txt: every materials rung fails
// at link with exactly that message, catchably; no native
// death on any rung). The corrected pair -- 7.2's vertex
// verbatim, the two fragments with the single line changed
// to `uniform highp vec3 LightDiffuseDir;` -- then compiled
// AND linked on the same Adreno through both the raw GLES30
// path and the app's exact GLES20 call sequence (7.6-diag
// log lumiya-debug-log_30_ofxr.txt: 24 status=ok, 0 fail,
// "LADDER end highest=G-full72-fixed-appseq"). Build 7.5
// ships that corrected trio verbatim
// (pbr-rescue/ladder-fixed/rungG_full72), so the pins below
// now hold the CORRECTED sources' SHA-256 values, replacing
// the 7.0 values. Negative control for the ported check 4:
// this gate run against the UNCORRECTED 7.2 trio fails its
// shader-correctness checks with exactly the four
// LightDiffuseDir uniform-precision failures (two rigged
// programs x two macro variants) -- plus pin mismatches on
// the two fragments, which are the pins correctly rejecting
// the un-pinned 7.2 bytes (the vertex pin passes there: the
// correction never touched the vertex shader).
//
// BUILD 9.29 -- PIN CHANGE, DELIBERATE. The trio's transformed-
// UV varying goes mediump -> highp (sculpt trees round 5: a
// repeat=(4,-256) face interpolates |v| past 64, where fp16
// quantizes in whole-tile bands; fragment highp is guaranteed
// in ES3). Declaration + comment only, all three files, both
// stages matched. The ES2 family stays mediump (fragment
// highp not guaranteed there). Pins below are the 9.29 bytes.
//
// Main-method harness (MaterialShaderStageTest precedent).
// Arg 0, when given, is the tree root.
public class ShaderCompileGateTest {
    static int failures = 0;

    static void check(String name, boolean ok, String detail) {
        System.out.println((ok ? "PASS " : "FAIL ") + name + " :: " + detail);
        if (!ok) failures++;
    }

    // ---------- ShaderPreprocessor port (mirrors the app) ----------
    static final class Pre {
        final List<String> lines;
        final Map<String, String> macros;
        int pos = 0;
        Pre(List<String> lines, Map<String, String> macros) {
            this.lines = lines; this.macros = macros;
        }
        // Returns the terminator line ("#else"/"#endif") or null at EOF,
        // appending emitted lines to out (or discarding when out == null).
        String run(List<String> out) {
            String last = null;
            while (pos < lines.size()) {
                String line = lines.get(pos++).trim();
                if (line.startsWith("#endif") || line.startsWith("#else")) {
                    return line;
                }
                if (line.startsWith("#ifdef") || line.startsWith("#ifndef")) {
                    boolean isIfdef = line.startsWith("#ifdef");
                    String macro = line.substring(line.indexOf(' ')).trim();
                    boolean defined = macros.containsKey(macro);
                    String branch = run(isIfdef == defined ? out : null);
                    if ("#else".equals(branch)) {
                        branch = run(isIfdef != defined ? out : null);
                    }
                    if (!"#endif".equals(branch)) {
                        throw new IllegalStateException("#endif expected");
                    }
                } else if (out != null) {
                    String s = line;
                    for (Map.Entry<String, String> e : macros.entrySet()) {
                        s = s.replace(e.getKey(), e.getValue());
                    }
                    out.add(s);
                }
                last = line;
            }
            return last;
        }
    }

    static String process(List<String> lines, Map<String, String> macros) {
        List<String> out = new ArrayList<>();
        new Pre(lines, macros).run(out);
        return String.join("\n", out) + "\n";
    }

    static Map<String, String> macros(boolean adreno, boolean deriv) {
        Map<String, String> m = new LinkedHashMap<>();
        m.put("__NUM_BASE_JOINTS__", "26");
        m.put("__NUM_BASE_BONE_VECTORS__", "156");
        m.put("__MAX_RIGGED_MESH_BONES__", "180");
        m.put("__MAX_RIGGED_MESH_JOINTS__", "256");
        if (deriv) m.put("__DERIVATIVES__", "");
        if (adreno) m.put("__ADRENO__", "");
        return m;
    }

    // ---------- varying-consistency (the rule glslang skips) ----------
    static final Pattern DECL_V = Pattern.compile(
        "^\\s*(?:varying|out)\\s+(?:(lowp|mediump|highp)\\s+)?(\\w+)\\s+(\\w+)\\s*;");
    static final Pattern DECL_F = Pattern.compile(
        "^\\s*(?:varying|in)\\s+(?:(lowp|mediump|highp)\\s+)?(\\w+)\\s+(\\w+)\\s*;");

    static Map<String, String> decls(String src, Pattern rx) {
        Map<String, String> out = new LinkedHashMap<>();
        for (String line : src.split("\n")) {
            Matcher m = rx.matcher(line);
            if (m.find()) out.put(m.group(3), m.group(2));
        }
        return out;
    }

    // ---------- uniform-precision (the rule the ladder convicted) ----------
    static final Pattern PRECISION_STMT = Pattern.compile(
        "^\\s*precision\\s+(lowp|mediump|highp)\\s+(\\w+)\\s*;");
    static final Pattern UNIFORM_DECL = Pattern.compile(
        "^\\s*uniform\\s+(?:(lowp|mediump|highp)\\s+)?(\\w+)\\s+(\\w+)\\s*(?:\\[[^\\]]*\\])?\\s*;");
    static final Pattern UNIFORM_BLOCK = Pattern.compile(
        "uniform\\s+\\w+\\s*\\{\\s*$");

    static final java.util.Set<String> FLOAT_TYPES = java.util.Set.of(
        "float", "vec2", "vec3", "vec4", "mat2", "mat3", "mat4",
        "mat2x2", "mat2x3", "mat2x4", "mat3x2", "mat3x3", "mat3x4",
        "mat4x2", "mat4x3", "mat4x4");
    static final java.util.Set<String> INT_TYPES = java.util.Set.of(
        "int", "ivec2", "ivec3", "ivec4", "uint", "uvec2", "uvec3", "uvec4");
    static final java.util.Set<String> BOOL_TYPES = java.util.Set.of(
        "bool", "bvec2", "bvec3", "bvec4");

    static String precCategory(String type) {
        if (FLOAT_TYPES.contains(type)) return "float";
        if (INT_TYPES.contains(type)) return "int";
        if (BOOL_TYPES.contains(type)) return "bool";
        if (type.startsWith("sampler") || type.startsWith("usampler")
                || type.startsWith("isampler")) return "sampler";
        return null;
    }

    // name -> "type|resolvedPrecision|provenance"
    static Map<String, String> uniformDecls(String src, boolean vertex) {
        Map<String, String> out = new LinkedHashMap<>();
        String floatDef = vertex ? "highp" : null;   // fragment float: no predeclared default
        String intDef = vertex ? "highp" : "mediump";
        boolean inBlock = false;
        for (String raw : src.split("\n")) {
            String line = raw;
            int cmt = line.indexOf("//");
            if (cmt >= 0) line = line.substring(0, cmt);
            line = line.trim();
            if (line.isEmpty() || line.startsWith("#")) continue;
            if (inBlock) {
                if (line.contains("};")) inBlock = false;
                continue;
            }
            if (UNIFORM_BLOCK.matcher(line).find()) { inBlock = true; continue; }
            Matcher pm = PRECISION_STMT.matcher(line);
            if (pm.find()) {
                String cat = precCategory(pm.group(2));
                if ("float".equals(cat)) floatDef = pm.group(1);
                else if ("int".equals(cat)) intDef = pm.group(1);
                continue;
            }
            Matcher um = UNIFORM_DECL.matcher(line);
            if (um.find()) {
                String qual = um.group(1), type = um.group(2), name = um.group(3);
                String cat = precCategory(type);
                if (cat == null) continue;
                String resolved, prov;
                if ("bool".equals(cat)) { resolved = "n/a"; prov = "n/a"; }
                else if (qual != null) { resolved = qual; prov = "explicit"; }
                else if ("sampler".equals(cat)) { resolved = "lowp"; prov = "default(predeclared)"; }
                else {
                    String d = "float".equals(cat) ? floatDef : intDef;
                    resolved = d != null ? d : "UNSET";
                    prov = d != null ? "default" : "NO DEFAULT";
                }
                out.put(name, type + "|" + resolved + "|" + prov);
            }
        }
        return out;
    }


    static int runCmd(List<String> cmd) throws Exception {
        Process p = new ProcessBuilder(cmd).redirectErrorStream(true).start();
        String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        int rc = p.waitFor();
        if (rc != 0) {
            for (String l : out.strip().split("\n")) {
                if (!l.isBlank()) System.out.println("    | " + l);
            }
        }
        return rc;
    }

    // BUILD 7.5: SHA-256 of the CORRECTED ES3 rigged trio
    // (pbr-rescue/ladder-fixed/rungG_full72 -- device-proven,
    // see header). These replaced the 7.0-source pins in
    // build 7.5, deliberately; the shipped files must hash
    // to exactly these values. BUILD 9.29 replaced them again
    // for the highp vTexCoordOut change (see header).
    // BUILD 9.30 replaced the two fragment pins again for
    // the auto alpha-mask cutoff staging (mode-0 discard).
    // BUILD 9.34 replaced the prim_30 pin again for the
    // Firestorm 0.004 blended discard floor (rigged GL30
    // transparent program only; prim.fsh untouched).
    // BUILD 9.50 replaced both fragment pins again for
    // the PBR parity stage (ACES tonemap mix 0.7, (1-F)
    // diffuse, legacy env Fresnel sky reflection,
    // back-face flip, analytic sky-probe IBL; material
    // modes only, mode 0/rim untouched). Deliberate.
    // BUILD 9.52 replaced the prim_opaque_30 pin again
    // for the opaque alpha-1.0 output (classic mode 0
    // and material modes 1/2; rim and the blended
    // prim_30.fsh untouched -- Holly Solarian EMISSIVE
    // diffuse-alpha fix). Deliberate.
    // BUILD 9.63 replaced the prim_opaque_30 pin again for
    // uLegacyEmissive (legacy EMISSIVE glow mix); prim_30.fsh
    // and rigged_mesh_30.vsh pins MUST still match 9.62 --
    // that is the LaraX byte-identity proof. Deliberate.
    // BUILD 9.71 replaced both fragment pins for
    // uFullbright/uGlow; discard floors unchanged.
    // BUILD 9.95 replaced all three pins for dynamic
    // local lights + sun-shadow receiver/caster mode 5
    // (vSunColor/vShadowCoord varyings, matched highp;
    // discard floors and LEQUAL/alpha behaviour
    // unchanged -- LaraX fence). Deliberate.
    // BUILD 9.77 replaced both fragment pins for the
    // glow halo source mode 4 (opaque emits diffuse x
    // texel.a x glow; prim_30 discards -- alpha pool
    // excluded, no uLegacyEmissive added, discard
    // floors unchanged). Deliberate.
    static final String[][] ES3_TRIO_SHA256 = {
        {"rigged_mesh_30.vsh", "d598c307701ed1ff6896bcc2db686e5b8a2da80bd3ab6aa747b6cee715ae8852"},
        // BUILD 9.96: pins updated for the deliberate
        // highp packed-shadow-depth + unit-5 comment
        // change (audit fixes 9/10); compile/link below
        // still gate every program.
        // BUILD 9.99 wedge: pins updated for the deliberate
        // perturbNormal determinant-sign + degenerate-UV
        // guard (mirrored-UV normal-map relief inversion).
        {"prim_30.fsh", "f9e049d882fff28b6c12cab33543190f943f41a1b30a65c72cde88e12f4a8186"},
        {"prim_opaque_30.fsh", "56db33c131a5144baf42f454e9dcb0804817562987171dd163f1f16fd9e829e4"},
    };

    static String sha256Hex(byte[] data) throws Exception {
        byte[] digest = java.security.MessageDigest.getInstance("SHA-256").digest(data);
        StringBuilder sb = new StringBuilder();
        for (byte b : digest) sb.append(String.format("%02x", b));
        return sb.toString();
    }

    static final String[][] PROGRAMS = {
        {"PrimProgram", "prim.vsh", "prim.fsh"},
        {"PrimProgramOpaque", "prim.vsh", "prim_opaque.fsh"},
        {"FlexiPrimProgram", "prim_flexible.vsh", "prim.fsh"},
        {"FlexiPrimProgramOpaque", "prim_flexible.vsh", "prim_opaque.fsh"},
        {"RiggedMeshProgram", "rigged_mesh.vsh", "prim.fsh"},
        {"RiggedMeshProgramOpaque", "rigged_mesh.vsh", "prim_opaque.fsh"},
        {"AvatarProgram", "avatar.vsh", "prim.fsh"},
        {"WaterProgram", "water.vsh", "water.fsh"},
        {"FXAAProgram", "fxaa.vsh", "fxaa.fsh"},
        {"SkyProgram", "sky.vsh", "sky_no_clouds.fsh"},
        {"SkyCloudsProgram", "sky.vsh", "sky.fsh"},
        {"StarsProgram", "stars.vsh", "stars.fsh"},
        {"QuadProgram", "quad.vsh", "quad.fsh"},
        {"ExtTextureProgram", "external_texture.vsh", "external_texture.fsh"},
        {"RawProgram", "raw.vsh", "raw.fsh"},
        {"RiggedMeshProgram30", "rigged_mesh_30.vsh", "prim_30.fsh"},
        {"RiggedMeshProgramOpaque30", "rigged_mesh_30.vsh", "prim_opaque_30.fsh"},
        {"BoundingBoxProgram", "bounding_box_30.vsh", "bounding_box_30.fsh"},
        {"GlowProgram", "glow.vsh", "glow.fsh"},
    };

    public static void main(String[] args) throws Exception {
        String root = args.length > 0 ? args[0]
                : "/home/hatch/workspace/lumiya-port-line";
        File dir = new File(root, "app/src/main/assets/shaders");

        String validator = System.getProperty("glslang.validator");
        if (validator == null) validator = System.getenv("GLSLANG_VALIDATOR");
        if (validator == null || !new File(validator).canExecute()) {
            // NB: user.home is the passwd entry (/root on this VM),
            // not $HOME -- probe both, plus the known rig location.
            String[] candidates = {
                System.getenv("HOME") + "/workspace/tools/glslang/bin/glslangValidator",
                System.getProperty("user.home") + "/workspace/tools/glslang/bin/glslangValidator",
                "/home/hatch/workspace/tools/glslang/bin/glslangValidator",
            };
            validator = candidates[candidates.length - 1];
            for (String c : candidates) {
                if (new File(c).canExecute()) { validator = c; break; }
            }
        }
        check("validator-present", new File(validator).canExecute(),
                validator + " (a missing validator FAILS this gate by design)");

        String[] files = dir.list((d, n) -> n.endsWith(".vsh") || n.endsWith(".fsh"));
        java.util.Arrays.sort(files);

        // BUILD 7.5 (pins refreshed 9.29): the ES3 rigged trio
        // must be byte-identical to the pinned sources (see
        // header). Raw
        // shipped bytes, no preprocessing -- identity is a
        // byte property.
        for (String[] pin : ES3_TRIO_SHA256) {
            byte[] raw = Files.readAllBytes(new File(dir, pin[0]).toPath());
            String actual = sha256Hex(raw);
            check("es3-trio-identity " + pin[0], pin[1].equals(actual),
                    "sha256 " + actual + (pin[1].equals(actual)
                            ? " == pinned source (7.5 rung-G + 9.29 highp UV)" : " != pinned corrected sha256 " + pin[1]));
        }

        boolean[][] variants = {{true, true}, {false, false}};
        String[] variantNames = {"adreno+derivatives", "bare"};
        for (int vi = 0; vi < variants.length; vi++) {
            Map<String, String> macros = macros(variants[vi][0], variants[vi][1]);
            String vn = variantNames[vi];
            Map<String, String> processed = new LinkedHashMap<>();
            for (String name : files) {
                List<String> lines = Files.readAllLines(
                        new File(dir, name).toPath(), StandardCharsets.UTF_8);
                processed.put(name, process(lines, macros));
            }
            // (3) varying-consistency over the processed sources
            for (String[] prog : PROGRAMS) {
                Map<String, String> vv = decls(processed.get(prog[1]), DECL_V);
                Map<String, String> fv = decls(processed.get(prog[2]), DECL_F);
                for (Map.Entry<String, String> e : fv.entrySet()) {
                    check("varying[" + vn + "] " + prog[0] + " " + e.getKey(),
                            e.getValue().equals(vv.get(e.getKey())),
                            "fragment " + prog[2] + " declares " + e.getValue() + " "
                                    + e.getKey() + "; vertex " + prog[1] + " has "
                                    + vv.get(e.getKey()));
                }
            }
            // (4) uniform-precision consistency over the processed sources.
            // Enforced for 300 es pairs; reported-only for ESSL 1.00 pairs
            // (device-proven benign there -- see header, item 4).
            for (String[] prog : PROGRAMS) {
                String vsrc = processed.get(prog[1]);
                String fsrc = processed.get(prog[2]);
                boolean es300 = vsrc.contains("#version 300")
                        && fsrc.contains("#version 300");
                Map<String, String> vu = uniformDecls(vsrc, true);
                Map<String, String> fu = uniformDecls(fsrc, false);
                for (Map.Entry<String, String> e : fu.entrySet()) {
                    String v = vu.get(e.getKey());
                    if (v == null) continue;
                    String[] vp = v.split("\\|");
                    String[] fp = e.getValue().split("\\|");
                    boolean ok = vp[0].equals(fp[0]) && vp[1].equals(fp[1]);
                    String detail = "vertex " + prog[1] + " " + vp[0] + " " + vp[1]
                            + " (" + vp[2] + "); fragment " + prog[2] + " " + fp[0]
                            + " " + fp[1] + " (" + fp[2] + ")";
                    if (es300) {
                        check("uniform-precision[" + vn + "] " + prog[0] + " "
                                + e.getKey(), ok, detail);
                    } else {
                        System.out.println("INFO uniform-precision[" + vn + "] "
                                + prog[0] + " " + e.getKey() + " :: " + detail
                                + " (ESSL 1.00 pair: reported only)");
                    }
                }
            }
            if (!new File(validator).canExecute()) continue;
            // (1)+(2) glslang compile + link
            Path tmp = Files.createTempDirectory("shadergate-");
            Map<String, String> paths = new LinkedHashMap<>();
            for (String name : files) {
                String src = processed.get(name);
                if (!src.stripLeading().startsWith("#version")) {
                    // device semantics: no #version == ESSL 1.00;
                    // glslang needs it spelled out.
                    src = "#version 100\n" + src;
                }
                Path p = tmp.resolve(name + (name.endsWith(".vsh") ? ".vert" : ".frag"));
                Files.writeString(p, src, StandardCharsets.UTF_8);
                paths.put(name, p.toString());
            }
            for (String name : files) {
                int rc = runCmd(List.of(validator, paths.get(name)));
                check("glslang-compile[" + vn + "] " + name, rc == 0, "exit " + rc);
            }
            for (String[] prog : PROGRAMS) {
                int rc = runCmd(List.of(validator, paths.get(prog[1]), paths.get(prog[2])));
                check("glslang-link[" + vn + "] " + prog[0], rc == 0, "exit " + rc);
            }
        }
        System.out.println(failures == 0
                ? "ShaderCompileGateTest: ALL PASS"
                : "ShaderCompileGateTest: FAILURES: " + failures);
        System.exit(failures == 0 ? 0 : 1);
    }
}
