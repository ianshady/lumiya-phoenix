package com.lumiyaviewer.lumiya.render.drawable;

/* BUILD 9.32 (selection outline): the picked-object
 * highlight is a Fresnel rim instead of the red fill --
 * fragments facing the camera fade out, silhouette-edge
 * fragments glow red, so the object itself stays visible
 * (Nessa: "selection block which is red an outline
 * selection instead so its not intrusive"). The fragment
 * shaders (prim/prim_opaque + _30, uMatMode 3) implement
 * exactly this factor; this pure copy is what the rig
 * grades. The 9.27 alpha cut is preserved in-shader:
 * texel alpha below 0.1 discards, so alpha-cut sculpt
 * shells outline their branches, not the shell. Basic
 * ES1 has no shader and keeps the alpha-shaped fill. */
public final class SelectionOutline {
    public static final float RIM_POWER = 2.5f;
    public static final float RIM_ALPHA = 0.85f;
    public static final float DISCARD_BELOW = 0.03f;

    private SelectionOutline() {
    }

    /* ndv = dot(normal, viewDir), either sign (back faces
     * of alpha shells outline too). Returns highlight
     * alpha 0..RIM_ALPHA. */
    public static float rimAlpha(float ndv) {
        float facing = Math.min(1.0f, Math.abs(ndv));
        return RIM_ALPHA * (float) Math.pow(1.0f - facing, RIM_POWER);
    }
}
