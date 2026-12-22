import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.nio.file.Files;
import java.nio.file.Paths;
import org.junit.Test;

/** BUILD 9.37: LaraX sheer onion layer depth-rejected by the
 * body skin it lies on (round-8 audits, larax-r8-scratch).
 * Nessa: making the body transparent then visible reveals the
 * tattoo layer for a split second, then it is erased -- the
 * layer draws whenever the body writes no depth and stops
 * exactly when the body resumes. Firestorm runs the whole
 * frame at GL_LEQUAL with depth write on (llviewerdisplay
 * LLGLDepthTest(GL_TRUE, GL_TRUE, GL_LEQUAL); rigged alpha
 * writes depth deliberately, lldrawpoolalpha forwardRender),
 * so a sheer layer authored coplanar with (or within one
 * depth quantum of) the opaque body surface passes at equal
 * depth and blends over the skin. Phoenix never set a depth
 * func for the world/rigged passes, inheriting the GL default
 * GL_LESS (513; every restore site writes 513), so the
 * coplanar layer's fragments fail strict LESS against the
 * pass-1 skin depth and are rejected wholesale. 9.37 scopes
 * glDepthFunc(515 LEQUAL) to the ordinary rigged pass 2 in
 * DrawableAttachments.Draw and restores 513 immediately
 * after; depth write stays on (Firestorm parity -- disabling
 * it would let far-side sheer geometry blend through), pass
 * 1, HUD pass 3, the 9.29 mipmap path and pass-2 list order
 * are untouched (one variable isolated: no sort, no
 * suppression change). */
public class Build937SeamsTest {

    static final int GL_LESS = 513;
    static final int GL_LEQUAL = 515;

    static String read(String rel) throws Exception {
        return new String(Files.readAllBytes(Paths.get("../" + rel)));
    }

    static String attachments() throws Exception {
        return read("app/src/main/java/com/lumiyaviewer/lumiya/"
                + "render/avatar/DrawableAttachments.java");
    }

    /** The depth func in force for the ordinary rigged pass-2
     * draw, read from production source: the last glDepthFunc
     * argument before DrawRigged30(..., 2) inside the pass-2
     * block, or the GL default LESS when none is set. */
    static int pass2DepthFunc(String src) {
        int pass2 = src.indexOf("setupRiggedMeshProgram(false)");
        int draw = src.indexOf("DrawRigged30(renderContext, 2)", pass2);
        int func = GL_LESS;
        int at = src.indexOf("glDepthFunc(", pass2);
        while (at >= 0 && at < draw) {
            int close = src.indexOf(')', at);
            func = Integer.parseInt(
                    src.substring(at + "glDepthFunc(".length(), close).trim());
            at = src.indexOf("glDepthFunc(", close);
        }
        return func;
    }

    /** One-pixel depth/blend model. Depth write always on
     * (both viewers). Returns the resulting colour after the
     * sheer layer fragment at depth layerDepth, alpha a, is
     * tested with func against the stored body depth. */
    static double blendSheer(int func, double storedDepth,
                             double layerDepth, double skin,
                             double layer, double a) {
        boolean pass;
        if (func == GL_LESS) {
            pass = layerDepth < storedDepth;
        } else if (func == GL_LEQUAL) {
            pass = layerDepth <= storedDepth;
        } else {
            throw new IllegalArgumentException("func " + func);
        }
        if (!pass) {
            return skin;
        }
        return a * layer + (1.0 - a) * skin;
    }

    @Test public void coplanarSheerOverOpaqueModel() throws Exception {
        double skin = 0.8, ink = 0.1, a = 0.35, depth = 0.5;
        // The convicted mechanism, both funcs named:
        assertEquals("LESS rejects the coplanar sheer layer",
                skin, blendSheer(GL_LESS, depth, depth, skin, ink, a), 1e-9);
        assertEquals("LEQUAL blends the coplanar sheer layer",
                a * ink + (1.0 - a) * skin,
                blendSheer(GL_LEQUAL, depth, depth, skin, ink, a), 1e-9);
        // Genuinely behind still fails; genuinely in front
        // passes under either func (no see-through added).
        assertEquals(skin,
                blendSheer(GL_LEQUAL, depth, depth + 0.01, skin, ink, a), 1e-9);
        assertEquals(a * ink + (1.0 - a) * skin,
                blendSheer(GL_LESS, depth, depth - 0.01, skin, ink, a), 1e-9);
        // Body depth removed (alpha toggle to 0): stored depth
        // is the cleared far value, the layer shows under LESS
        // too -- the split-second reveal.
        assertEquals(a * ink + (1.0 - a) * skin,
                blendSheer(GL_LESS, 1.0, depth, skin, ink, a), 1e-9);
        // Production pass 2 must run the func that admits the
        // coplanar layer. On clean 9.36 no func is set, the
        // model reads the GL default LESS, and this fails.
        int func = pass2DepthFunc(attachments());
        assertEquals("rigged pass 2 depth func", GL_LEQUAL, func);
        assertEquals("production func blends coplanar sheer over skin",
                a * ink + (1.0 - a) * skin,
                blendSheer(func, depth, depth, skin, ink, a), 1e-9);
    }

    @Test public void depthFuncScopeAndRestorePins() throws Exception {
        String src = attachments();
        int pass1 = src.indexOf("setupRiggedMeshProgram(true)");
        int pass2 = src.indexOf("setupRiggedMeshProgram(false)");
        int draw2 = src.indexOf("DrawRigged30(renderContext, 2)", pass2);
        int clear = src.indexOf("clearRiggedMeshProgram()", draw2);
        assertTrue(pass1 >= 0 && pass2 > pass1 && draw2 > pass2 && clear > draw2);
        // Exactly two depth-func calls in the GL30 pass-2
        // block: LEQUAL before the draw, LESS restored after
        // it and before the program clear. BUILD 9.53 pin
        // update: the GL20-only tier now mirrors this
        // two-pass structure with its own LEQUAL/LESS pair
        // (GLES20) around ordinary rigged pass 2, so the
        // file carries four calls in two scoped pairs --
        // asserted below; no other depth-func state.
        assertEquals("glDepthFunc call count", 4,
                src.split("glDepthFunc\\(", -1).length - 1);
        int gl20 = src.indexOf("else if (renderContext.getHasGL20())");
        int gl20Set = src.indexOf("GLES20.glDepthFunc(515)", gl20);
        int gl20Draw2 = src.indexOf(
                "obj20b.DrawRigged(renderContext, avatarSkeleton, 2)", gl20);
        int gl20Restore = src.indexOf("GLES20.glDepthFunc(513)", gl20Draw2);
        assertTrue("GL20 LEQUAL scoped around pass 2 (9.53)",
                gl20 >= 0 && gl20Set > gl20 && gl20Draw2 > gl20Set
                        && gl20Restore > gl20Draw2);
        int set = src.indexOf("glDepthFunc(515)", pass2);
        int restore = src.indexOf("glDepthFunc(513)", draw2);
        assertTrue("LEQUAL set inside pass 2 before draw",
                set > pass2 && set < draw2);
        assertTrue("LESS restored after pass-2 draw, before clear",
                restore > draw2 && restore < clear);
        // Pass 1 runs at the inherited LESS, unchanged.
        assertFalse("no depth func in pass 1",
                src.substring(pass1, pass2).contains("glDepthFunc"));
        // Depth write untouched (Firestorm parity): no mask
        // call anywhere in the attachment draw.
        assertFalse("depth write never toggled",
                src.contains("glDepthMask"));
        // Pass-2 order isolated: same unsorted ordinary list,
        // no sort introduced this build.
        assertTrue(src.contains("for (DrawableObject obj2 : ordinary)"));
        assertFalse("no pass-2 sort this build",
                src.contains("Collections.sort") || src.contains(".sort("));
    }

    @Test public void hudAndMipmapFences() throws Exception {
        String src = attachments();
        int clear = src.indexOf("clearRiggedMeshProgram()");
        // HUD / non-rigged pass 3 is after the restore and
        // carries no depth-func state of its own.
        int hud = src.indexOf("drawableObject.Draw(renderContext,\n                                renderContext.shadowCasterPass ? 1 : 3)"); // 9.95 caster pass-1; scene HUD pass 3 unchanged
        assertTrue("HUD pass-3 draw present after rigged passes",
                hud > clear);
        // BUILD 9.53: the GL20 LEQUAL pair sits between the
        // GL30 clear and the HUD/non-rigged pass, scoped and
        // restored inside the GL20 branch (pinned above);
        // at/after the HUD pass itself still no depth func.
        assertFalse("no depth func at/after HUD pass",
                src.substring(hud).contains("glDepthFunc"));
        // 9.29 mipmap fence: generation site and policy remain.
        String tex = read("app/src/main/java/com/lumiyaviewer/lumiya/"
                + "render/glres/textures/GLLoadedTexture.java");
        assertTrue("9.29 mipmap generation retained",
                tex.contains("glGenerateMipmap")
                        || tex.contains("GenerateMipmap"));
        // 9.35/9.36 fences retained: 0.004 sheer floor in the
        // pass-2 shader, placeholder suppression in the prim.
        String fsh = read("app/src/main/assets/shaders/prim_30.fsh");
        assertTrue("0.004 discard floor retained",
                fsh.contains("max(0.004, uAlphaCutoff)"));
        String prim = read("app/src/main/java/com/lumiyaviewer/lumiya/"
                + "render/drawable/DrawablePrim.java");
        assertTrue("9.36 suppression retained",
                prim.contains("suppressPlaceholderDraw"));
    }
}
