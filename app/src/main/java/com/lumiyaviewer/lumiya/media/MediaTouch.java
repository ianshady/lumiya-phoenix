package com.lumiyaviewer.lumiya.media;

/**
 * BUILD 8.1-diag (Phase 2): UV -> surface-pixel mapping for
 * media touch, kept pure so the rig can fixture it.
 *
 * The pick path hands over face UVs that are already
 * texture-matrix-corrected (repeat/offset/rotation applied
 * by the pick, build 62's render-scale-aware composition):
 * what remains here is the wrap for repeating faces, the
 * V flip (SL's V origin is the texture's bottom edge; view
 * pixel rows run top-down), and the scale onto the
 * surface's own pixel size -- the surface size is
 * policy-chosen (entry size vs tier cap), NOT the render
 * target's size, so render scale enters the chain in the
 * pick, not here. correctForRenderScale is the pick-side
 * step, exposed so the composition is fixtureable end to
 * end: raw ray UVs are divided by the render scale before
 * they are face UVs.
 */
public final class MediaTouch {

    private MediaTouch() {
    }

    /** Wrap a texture coordinate into the face: repeating
     *  faces tile, so 1.25 -> 0.25 and -0.25 -> 0.75, but
     *  an exact positive integer stays at the far edge
     *  (1.0), so a plain face's v = 1.0 still names its top
     *  edge rather than wrapping to the bottom. */
    public static float wrapUnit(float x) {
        float f = x - (float) Math.floor(x);
        if (f == 0.0f && x != 0.0f) {
            return 1.0f;
        }
        return f >= 1.0f ? 0.0f : f;
    }

    /** The render-scale correction the pick applies (build
     *  62): a ray cast against the scaled render target
     *  yields UVs in target space; dividing by the render
     *  scale returns them to face space. Identity at 100%. */
    public static float correctForRenderScale(float raw, float renderScale) {
        if (renderScale <= 0.0f || renderScale == 1.0f) {
            return raw;
        }
        return raw / renderScale;
    }

    /**
     * Face UV -> surface pixel {x, y}. x grows right with U;
     * y grows DOWN from the texture's top edge, so V is
     * flipped. Results are clamped into the surface.
     */
    /* BUILD 9.134: tap mapping for the padded media
     * canvas. Pick u/v are texture coordinates (TE
     * matrix applied): on an AutoFix face they span
     * [0, entry/nextPow2(entry)] across the face, not
     * [0,1]. Page-local fraction is u * canvasW/pageW
     * (canvasW/pageW == nextPow2(entry)/entry up to
     * rounding), so face-left -> page x=0 and face-
     * right -> page x=pageW-1, matching what the
     * padded texture draws. V likewise (v=0 is the
     * face bottom = page bottom). Taps landing on
     * padding (non-AutoFix repeat) clamp to the page
     * edge, as Firestorm's plugin-coordinate clamp
     * does. POT entry (canvas==page) is exactly
     * toSurfacePixel. */
    public static int[] toSurfacePixelPadded9134(float u,
            float v, int pageW, int pageH,
            int canvasW, int canvasH) {
        if (pageW <= 0 || pageH <= 0) {
            return new int[]{0, 0};
        }
        float ratioU = canvasW > pageW
                ? (float) canvasW / pageW : 1.0f;
        float ratioV = canvasH > pageH
                ? (float) canvasH / pageH : 1.0f;
        float fu = wrapUnit(u) * ratioU;
        float fv = wrapUnit(v) * ratioV;
        int x = (int) (fu * pageW);
        int y = (int) ((1.0f - fv) * pageH);
        if (x < 0) x = 0;
        if (x > pageW - 1) x = pageW - 1;
        if (y < 0) y = 0;
        if (y > pageH - 1) y = pageH - 1;
        return new int[]{x, y};
    }

    public static int[] toSurfacePixel(float u, float v, int width, int height) {
        if (width <= 0 || height <= 0) {
            return new int[]{0, 0};
        }
        float uu = wrapUnit(u);
        float vv = wrapUnit(v);
        int x = (int) (uu * width);
        int y = (int) ((1.0f - vv) * height);
        if (x < 0) {
            x = 0;
        }
        if (x > width - 1) {
            x = width - 1;
        }
        if (y < 0) {
            y = 0;
        }
        if (y > height - 1) {
            y = height - 1;
        }
        return new int[]{x, y};
    }
}
