package com.lumiyaviewer.lumiya.render;

/* BUILD 9.206: HUD hover-text presence counters.
 * The 9.205-dev scan showed the HUD drawn every
 * frame with flat unloaded textures while the
 * memory decode pause was latched, and no counter
 * said whether any HUD prim even carries hover
 * text -- presence was unproven, so hover could
 * neither be claimed fixed nor convicted. These
 * counters separate the two: hudHoverPresent9206
 * is the number of prims in the drawn HUD cluster
 * carrying non-empty hover text on the last hover
 * pass; hudHoverDrawn9206 counts HUD hover texts
 * that actually reached DrawAtWorld (cumulative).
 * Present > 0 with drawn staying 0 means present
 * but not drawn; present = 0 means this HUD has
 * no hover text to draw. Counters only; the hover
 * draw path itself is unchanged. Read by the dev
 * tool (check=hud9206). */
public final class Perf9206 {
    private Perf9206() {
    }

    public static volatile int hudHoverPresent9206;
    public static volatile long hudHoverDrawn9206;
    public static volatile long hudHoverPasses9206;

    /* Pure seam: a hover text counts as present
     * only when it carries visible characters. */
    public static boolean hoverPresent9206(String text) {
        return text != null && !text.trim().isEmpty();
    }

    public static String summary9206() {
        return "hudHoverPresent=" + hudHoverPresent9206
                + " hudHoverDrawn=" + hudHoverDrawn9206
                + " hudHoverPasses=" + hudHoverPasses9206;
    }
}
