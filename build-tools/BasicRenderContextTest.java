import com.lumiyaviewer.lumiya.render.caps.GpuCapabilities;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

// BUILD 7.9 -- rig proof for the basic-rendering context fix.
//
// Convicted fault (issue #4): WorldViewRenderer.createContext
// unconditionally created an OpenGL ES 3.0 EGL context and threw if
// that failed -- for basic-rendering sessions too. The basic (TIER_C)
// renderer is written entirely against the ES 1.x fixed-function
// pipeline: RenderContext.setActiveProjectionMatrix loads the
// projection with glMatrixMode(GL_PROJECTION)/glLoadMatrixf, the
// frame setup uses glTexEnvf/glAlphaFunc, geometry is submitted with
// client vertex arrays (DrawableGeometry.GLDrawFace10/GLDrawAll10 via
// GLLoadableBuffer.Bind, LegacyGlesBackend.submitMeshDraw). An ES 3.0
// context has no fixed-function pipeline, so none of those calls can
// submit geometry; only the calls that exist in both APIs
// (glClearColor/glClear) take effect -- a basic session showed the
// solid dark-blue clear colour and no world. (Nessa saw exactly this
// signature on the S24 in the 7.2 episode: "Advanced OFF showed only
// blue".) The ES3-forcing createContext is the original Phoenix code
// (smali-verified against the recovered APK); the intended decision
// seam, GpuCapabilities.shouldAttemptEs3Context(requestGl20) ==
// requestGl20, existed all along but was never consulted.
//
// Fix (7.9, createContext only): when shouldAttemptEs3Context is
// false, create an ES 1.x context first (createdGL30=false); if that
// attempt fails, fall through to the previous ES 3.0 attempt, so
// behaviour is never worse than before. The advanced path
// (requestGL20=true) is the pre-fix behaviour verbatim.
//
// Proof shape, honestly stated: createContext itself cannot be
// executed in this sandbox -- EGLContext's static initializer calls
// the native gles_jni library, which exists only on a device (the
// same reason WorldViewTest never reaches createContext under
// Robolectric). What the rig CAN prove, it does:
//   (1) the production decision seam's truth table, at runtime;
//   (2) the wiring of createContext, pinned on the production source
//       (MaterialShaderStageTest precedent): the seam is consulted
//       with this.requestGL20, the ES 1.x attempt (client version 1)
//       precedes the ES 3.0 attempt (client version 3) in the method
//       body, and the ES 1.x success path stores createdGL30=false.
// The remaining claim -- an ES 1.x context makes the fixed-function
// calls real -- is platform semantics and is device-graded.
public class BasicRenderContextTest {
    static int failures = 0;

    static void expect(String name, boolean ok, String detail) {
        System.out.println((ok ? "PASS " : "FAIL ") + name + " :: " + detail);
        if (!ok) failures++;
    }

    public static void main(String[] args) throws IOException {
        // (1) The decision seam, production code at runtime.
        expect("seam.advanced-attempts-es3",
                GpuCapabilities.shouldAttemptEs3Context(true),
                "shouldAttemptEs3Context(true) == true");
        expect("seam.basic-skips-es3",
                !GpuCapabilities.shouldAttemptEs3Context(false),
                "shouldAttemptEs3Context(false) == false");

        // (2) The createContext wiring, pinned on the production source.
        Path src = Paths.get(System.getProperty("user.dir"),
                "app/src/main/java/com/lumiyaviewer/lumiya/render/WorldViewRenderer.java");
        if (!Files.exists(src)) {
            // The board runs from build-tools/; the repo root is one up.
            src = Paths.get(System.getProperty("user.dir"), "..",
                    "app/src/main/java/com/lumiyaviewer/lumiya/render/WorldViewRenderer.java")
                    .normalize();
        }
        String source = new String(Files.readAllBytes(src), StandardCharsets.UTF_8);
        int methodStart = source.indexOf("public EGLContext createContext(");
        expect("wiring.method-found", methodStart >= 0, "createContext located");
        String body = methodStart >= 0
                ? source.substring(methodStart, source.indexOf("\n    }", methodStart))
                : "";

        expect("wiring.consults-seam",
                body.contains("GpuCapabilities.shouldAttemptEs3Context(this.requestGL20)"),
                "createContext gates on shouldAttemptEs3Context(requestGL20)");
        int es1 = body.indexOf("EGL_CONTEXT_CLIENT_VERSION, 1,");
        int es3 = body.indexOf("EGL_CONTEXT_CLIENT_VERSION, 3,");
        expect("wiring.es1-attempt-present", es1 >= 0,
                "an ES 1.x eglCreateContext attempt exists");
        expect("wiring.es1-before-es3", es1 >= 0 && es3 > es1,
                "the ES 1.x attempt precedes the ES 3.0 attempt (fall-through order)");
        int es1Created = body.indexOf("this.createdGL30 = false;", Math.max(es1, 0));
        expect("wiring.es1-success-not-gl30", es1 >= 0 && es1Created > es1 && es1Created < es3,
                "the ES 1.x success path stores createdGL30=false before the 3.0 attempt");
        expect("wiring.es3-still-required-for-advanced",
                body.contains("OpenGL ES 3.0 context creation failed"),
                "the pre-fix ES 3.0 failure throw is retained");

        System.out.println(failures == 0 ? "ALL PASS" : ("FAILURES: " + failures));
        if (failures != 0) System.exit(1);
    }
}
