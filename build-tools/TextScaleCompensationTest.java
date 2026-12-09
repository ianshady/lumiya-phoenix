import com.lumiyaviewer.lumiya.ui.render.RenderSettings;

// BUILD 63 -- rig proof for Item A: name tags and floating text
// keep a constant PRESENTED size at every render-scale step.
//
// The mechanism (build63-notes.md): build 62's render scale fixes
// the EGL surface at p% of the view size per axis; the compositor
// presents that surface stretched over the full view, magnifying
// by 100/p. DrawableHoverText's quad extent was a fixed number of
// surface pixels (texture px * 2 / viewport px), so presented
// text grew by 100/p. Build 63 multiplies the extent by
// textScaleFactor(p) = p/100 at the single sizing point
// (DrawableHoverText.GLDraw, via RenderSettings.textExtent).
//
// What is proven here, against the production arithmetic:
//  - For every step {100, 85, 75, 67, 50} and representative view
//    sizes (including Nessa's 1080x2243 panel), the presented size
//    of a text texture -- surface extent x (view px / surface px)
//    -- equals the 100% presented size to within the surface
//    rounding bound (scaledSurfaceSize rounds to whole pixels;
//    the residual is bounded by half a surface pixel's presented
//    size, < 0.1% at these sizes).
//  - At 100% the compensated extent is EXACTLY the build 61/62
//    expression (texSize * 2.0f) / viewportSize, bit for bit:
//    textScaleFactor(100) == 1.0f and x * 1.0f == x in IEEE754.
//
// What is NOT host-provable (device-verdict territory, stated in
// the notes): the compositor's actual magnification on a real
// panel.
//
// Main-method harness (GlPerfControlsTest precedent).
public class TextScaleCompensationTest {
    static int failures = 0;
    static int checks = 0;

    static void check(String name, boolean ok, String detail) {
        checks++;
        System.out.println((ok ? "PASS " : "FAIL ") + name + " :: " + detail);
        if (!ok) failures++;
    }

    public static void main(String[] args) {
        int[] steps = {100, 85, 75, 67, 50};
        // Representative view sizes: Nessa's panel (FHD+ setting)
        // and the panel's full resolution, plus a small legacy size.
        int[][] views = {{1080, 2243}, {1440, 3120}, {720, 1280}};
        // Representative text texture sizes (name-tag textures are
        // rasterised at the text's pixel size).
        int[] texSizes = {64, 128, 200, 256};

        for (int[] view : views) {
            for (int axis = 0; axis < 2; axis++) {
                int viewSize = view[axis];
                for (int tex : texSizes) {
                    // The 100% presented size, in view pixels: the
                    // extent spans texSize of viewSize pixels.
                    double presented100 = tex;
                    for (int p : steps) {
                        int surface = RenderSettings.scaledSurfaceSize(viewSize, p);
                        float factor = RenderSettings.textScaleFactor(p);
                        float extent = RenderSettings.textExtent(tex, surface, factor);
                        // Presented size = fraction of the surface
                        // the quad spans, times the view size.
                        double presented = (extent / 2.0) * viewSize;
                        // Rounding bound: scaledSurfaceSize rounds
                        // the surface to whole pixels, so the
                        // presented size can drift by at most the
                        // presented size of one surface pixel.
                        double bound = presented100 * (1.0 / surface) + 1e-4;
                        check("presented-constant view=" + viewSize + " tex=" + tex + " p=" + p,
                                Math.abs(presented - presented100) <= bound,
                                "presented=" + presented + " want=" + presented100
                                        + " bound=" + bound + " surface=" + surface);
                    }
                }
            }
        }

        // 100% is the build 61/62 expression exactly.
        for (int tex : texSizes) {
            for (int vp : new int[]{810, 1080, 1682, 2243}) {
                float oldExpr = (tex * 2.0f) / vp;
                float newExpr = RenderSettings.textExtent(tex, vp, RenderSettings.textScaleFactor(100));
                check("exact-100 tex=" + tex + " vp=" + vp,
                        Float.floatToRawIntBits(oldExpr) == Float.floatToRawIntBits(newExpr),
                        "old=" + oldExpr + " new=" + newExpr);
            }
        }
        check("factor-100", RenderSettings.textScaleFactor(100) == 1.0f,
                "factor=" + RenderSettings.textScaleFactor(100));
        check("factor-75", RenderSettings.textScaleFactor(75) == 0.75f,
                "factor=" + RenderSettings.textScaleFactor(75));
        check("factor-50", RenderSettings.textScaleFactor(50) == 0.5f,
                "factor=" + RenderSettings.textScaleFactor(50));

        System.out.println("TextScaleCompensationTest: " + checks + " checks, "
                + failures + " failures");
        if (failures > 0) {
            System.exit(1);
        }
    }
}
