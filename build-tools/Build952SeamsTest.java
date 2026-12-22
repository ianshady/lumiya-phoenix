import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.view.ContextThemeWrapper;
import android.view.View;
import android.view.ViewGroup;
import com.lumiyaviewer.lumiya.R;
import com.lumiyaviewer.lumiya.ui.render.ChatPanelView;
import java.nio.file.Files;
import java.nio.file.Paths;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

/** BUILD 9.52 -- Holly Solarian invisible body
 *  (hollyheartless Issue #7; diag log
 *  lumiya-debug-log_1_r7hv.txt, desk
 *  ~/workspace/holly-meshbody-desk/desk.md).
 *
 *  Conviction: the body linkset's skin faces carry a
 *  legacy material with alphaMode 3
 *  (DIFFUSE_ALPHA_MODE_EMISSIVE), tint alpha 255, and
 *  diffuse textures whose alpha is ~0 over the skin
 *  (94-100% zero texels) with 255 only on the sparse
 *  mechanical markings. In Firestorm that diffuse
 *  alpha is an emissive mask, never opacity:
 *  pipeline.cpp getPoolTypeFromTE never sends mode 3
 *  (or NONE mode 0) to the alpha pool, and
 *  materialF.glsl getEmissive reads
 *  max(diffcol.a, emissive_brightness). MASK cuts,
 *  then draws opaque.
 *
 *  Phoenix classified the faces opaque pass 1
 *  correctly, but avatars/attachments draw after
 *  WorldViewRenderer re-enables GL_BLEND for the
 *  avatar section, and the opaque fragment shaders
 *  output the texel/base alpha (~0 over skin). So
 *  opaque-classified EMISSIVE/NONE/MASK/autoMask
 *  faces blended away invisibly while writing depth;
 *  only alpha-255 marking texels showed. That is the
 *  clean see-through body with crisp markings, broken
 *  with Materials on AND off (classic mode 0 and
 *  material modes 1/2 both emitted texel alpha).
 *
 *  Fix: prim_opaque.fsh + prim_opaque_30.fsh output
 *  alpha 1.0 in classic mode 0 and material modes
 *  1/2, after the existing cutoff discard. The
 *  selection rim (mode 3) is unchanged. The blended
 *  shaders prim.fsh / prim_30.fsh are untouched, so
 *  LaraX sheer pass-2 alpha and the HUD pass-3 path
 *  (9.29 fence) keep their exact behaviour.
 *
 *  Also in 9.52 (Nessa screenshot 2026-12-16): the
 *  chat window buttons (Float / move / close) move
 *  into their own slim row ABOVE the chat tabs at
 *  ~50% size (56dp fab diameter -> 28dp; Float a
 *  48x28dp pill), tabs taking the full-width row
 *  below. Programmatic, like the 9.51 Float/grip
 *  installation -- no layout/resource change. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class Build952SeamsTest {

    static final String SH = "../app/src/main/assets/shaders/";
    static final String[] OPAQUE = {
        "prim_opaque.fsh", "prim_opaque_30.fsh"};
    static final String[] BLENDED = {
        "prim.fsh", "prim_30.fsh"};

    static String read(String name) throws Exception {
        return new String(Files.readAllBytes(Paths.get(SH + name)));
    }

    static String outVar(String name) {
        return name.endsWith("_30.fsh")
            ? "fragmentColor" : "gl_FragColor";
    }

    @Test
    public void opaqueClassicOutputsAlphaOne() throws Exception {
        for (String name : OPAQUE) {
            String src = read(name);
            // Classic mode 0: RGB from the lit texel,
            // alpha forced opaque. The diffuse alpha of
            // an EMISSIVE/NONE face is not opacity.
            // BUILD 9.63: classic output is the emissive
            // mix, still alpha 1.0.
            assertTrue(name + " classic alpha 1.0",
                src.contains("vec4 classic = useTexture"
                    + " ? (vLightColor * texel) : vLightColor;")
                && src.contains("mix(classicLit,") // 9.95 classicLit = classic.rgb - shadowed sun + point lights; alpha still 1.0
                && src.contains(outVar(name)
                    + " = vec4(rgb, 1.0);"));
            // The pre-9.52 form that blended skin away.
            assertFalse(name + " no texel-alpha classic output",
                src.contains(outVar(name)
                    + " = useTexture ? (vLightColor * texel)"
                    + " : vLightColor;"));
            // Cutoff discard (MASK / autoMask 0.33) is
            // preserved ahead of the alpha-1 output.
            assertTrue(name + " classic cutoff discard kept",
                src.contains("if (uAlphaCutoff >= 0.0"
                    + " && vLightColor.a * texel.a < uAlphaCutoff)"));
        }
    }

    @Test
    public void opaqueMaterialOutputsAlphaOne() throws Exception {
        for (String name : OPAQUE) {
            String src = read(name);
            // BUILD 9.71: glow boost added before alpha 1.0.
            assertTrue(name + " material alpha 1.0",
                src.contains("+ base.rgb * uGlow * glowMask, 1.0)"));
            assertFalse(name + " no base-alpha material output",
                src.contains("vec4(toneMapMaterial(lit), base.a)"));
            // MASK cutoff discard still gates material
            // modes before shading.
            assertTrue(name + " material cutoff discard kept",
                src.contains("if (uAlphaCutoff >= 0.0"
                    + " && base.a < uAlphaCutoff)"));
        }
    }

    @Test
    public void selectionRimUnchanged() throws Exception {
        for (String name : OPAQUE) {
            String src = read(name);
            assertTrue(name + " rim alpha form kept",
                src.contains("float rimAlpha = 0.85 * rim;")
                && src.contains(outVar(name)
                    + " = vec4(1.0, 0.0, 0.0, rimAlpha);"));
        }
    }

    @Test
    public void blendedShadersKeepTexelAlpha() throws Exception {
        // LaraX sheer pass 2 and HUD pass 3 ride the
        // blended shaders: their alpha output must not
        // be forced opaque by this fix.
        for (String name : BLENDED) {
            String src = read(name);
            // BUILD 9.63: prim.fsh pass-3 arm gates alpha
            // on uLegacyEmissive (staged 0 in pass 2, so
            // LaraX sheer keeps base.a); prim_30.fsh is
            // byte-identical to 9.62.
            if (name.equals("prim.fsh")) {
                assertTrue(name + " blended alpha gated",
                    src.contains(
                        "uLegacyEmissive > 0.5 ? 1.0 : base.a"));
            } else {
                // BUILD 9.71: fullbright/glow mix, alpha base.a kept.
                assertTrue(name + " blended material alpha kept",
                    src.contains(
                        "+ base.rgb * uGlow, base.a)"));
                assertFalse(name + " no emissive uniform",
                    src.contains("uLegacyEmissive"));
            }
            assertFalse(name + " blended not forced alpha 1",
                src.contains("vec4(toneMapMaterial(lit), 1.0)")
                || src.contains("vec4(classic.rgb, 1.0)"));
            // BUILD 9.71: classic mix preserves color.a.
            assertTrue(name + " blended classic alpha kept",
                src.contains("+ vBaseColor.rgb * texel.rgb * uGlow, color.a)"));
        }
    }

    @Test
    public void blendMathMirrorSkinSurvives() {
        // Standard alpha blend over a background: with
        // the pre-9.52 fragment alpha (~0 over Solarian
        // skin) the skin contributes nothing; at alpha
        // 1.0 it replaces the background. Marking texels
        // (alpha 255) showed either way -- the reported
        // shape.
        double skin = 0.8, bg = 0.2;
        double before = skin * 0.0 + bg * (1.0 - 0.0);
        double after = skin * 1.0 + bg * (1.0 - 1.0);
        assertTrue(before == bg);
        assertTrue(after == skin);
    }

    static View findByDescription(View root, String desc) {
        if (desc.equals(String.valueOf(
                root.getContentDescription()))) {
            return root;
        }
        if (root instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) root;
            for (int i = 0; i < group.getChildCount(); i++) {
                View found = findByDescription(
                    group.getChildAt(i), desc);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    @Test
    public void chatWindowButtonsAboveTabsHalfSize() {
        Context base = RuntimeEnvironment.getApplication();
        Context ctx = new ContextThemeWrapper(base,
            R.style.Theme_Lumiya_Grey);
        ChatPanelView panel = new ChatPanelView(ctx);
        float density = ctx.getResources()
            .getDisplayMetrics().density;
        int dp28 = Math.round(28 * density);
        int dp48 = Math.round(48 * density);

        View toggle = findByDescription(panel,
            "Float chat window");
        assertNotNull("Float toggle present", toggle);
        View move = panel.binding.chatPanelMove;
        View close = panel.binding.chatPanelClose;
        View tabs = panel.binding.chatPanelTabs;

        // All three window buttons share one row, in
        // Float / move / close order, and the tabs are
        // NOT in that row.
        ViewGroup buttonRow = (ViewGroup) toggle.getParent();
        assertNotNull(buttonRow);
        assertEquals(buttonRow, move.getParent());
        assertEquals(buttonRow, close.getParent());
        assertFalse("tabs not in button row",
            tabs.getParent() == buttonRow);
        // BUILD 9.54: transparency label+slider sit at
        // the opposite (left) end. BUILD 9.55: slider is
        // half length, an equal spacer follows it, so the
        // window buttons start at index 3.
        assertEquals(3, buttonRow.indexOfChild(toggle));
        assertEquals(4, buttonRow.indexOfChild(move));
        assertEquals(5, buttonRow.indexOfChild(close));

        // The button row sits above the tab row in the
        // panel column (grip, when shown, stays topmost
        // and GONE while docked).
        ViewGroup column = (ViewGroup) buttonRow.getParent();
        ViewGroup tabRow = (ViewGroup) tabs.getParent();
        assertEquals(column, tabRow.getParent());
        assertTrue("button row above tab row",
            column.indexOfChild(buttonRow)
                < column.indexOfChild(tabRow));
        View grip = findByDescription(panel,
            "Drag to move chat window");
        assertNotNull("grip present", grip);
        assertEquals(View.GONE, grip.getVisibility());
        assertTrue("grip above button row",
            column.indexOfChild(grip)
                < column.indexOfChild(buttonRow));

        // ~50% smaller: 56dp fab diameter -> 28dp
        // circles; Float a 48x28dp pill.
        assertEquals(dp28, move.getLayoutParams().width);
        assertEquals(dp28, move.getLayoutParams().height);
        assertEquals(dp28, close.getLayoutParams().width);
        assertEquals(dp28, close.getLayoutParams().height);
        assertEquals(dp28, toggle.getLayoutParams().height);
        assertTrue("Float pill width <= 48dp",
            toggle.getLayoutParams().width <= dp48);
    }
}
