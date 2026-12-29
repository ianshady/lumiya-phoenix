package com.lumiyaviewer.lumiya.render;

/* BUILD 9.180: hover text full string + unicode,
 * HUD nothing-on-screen cluster fail-open.
 *
 * Hover junk: llSetText wire text is UTF-8, but
 * both delivery routes decoded it as ISO-8859-1
 * (full update stringFromVariableOEM, compressed
 * update explicit ISO-8859-1), so U+2665 heart
 * (E2 99 A5) arrived as three junk glyphs and
 * its U+FE0E selector as three more. Both routes
 * now decode UTF-8 (stringFromVariableUTF).
 *
 * Hover truncation: DrawableTextBitmap capped the
 * texture at 512x256 and drew centred, clipping
 * both ends of any longer line (and multi-line
 * text past 256). Bitmap is now sized to content
 * (pow2, caps 2048x1024, non-square), measured
 * by advance width, and shrunk to fit past the
 * caps instead of clipped. Variation selectors
 * U+FE0E/U+FE0F are stripped before rasterising
 * (presentation hint only; the base glyph, e.g.
 * the heart, remains) because symbol fonts that
 * lack the selector render it as junk/tofu.
 *
 * HUD blank: other-user scan (9.178-dev, Top
 * Left, portrait) chose a 55/138-prim cluster
 * whose viewport overlap was 0.027, centre
 * outside the rect, with a second 53-prim
 * visible cluster excluded -- nothing on
 * screen. Viewport selection with overlap under
 * 25% of the chosen cluster area while another
 * visible cluster exists is low-confidence:
 * fail open to ALL alpha-visible prims (whole
 * visible linkset extents, pickable) instead of
 * trusting the cluster. Maitreya sections sit
 * inside the viewport (high overlap ratio), so
 * the verdicted section behaviour is unchanged;
 * single-cluster HUDs keep their cluster. */
public final class Perf9180 {
    public static volatile long hoverUtf9180;
    public static volatile long hoverWide9180;
    public static volatile long hoverShrunk9180;
    public static volatile long hudFailOpen9180;
    public static volatile boolean dumpEnabled9180;

    private Perf9180() {
    }

    public static void noteHoverUtf9180(String s) {
        if (s == null) {
            return;
        }
        for (int i = 0; i < s.length(); i++) {
            if (s.charAt(i) > 127) {
                hoverUtf9180++;
                return;
            }
        }
    }

    /* Strip variation selectors (FE0E text
     * presentation, FE0F emoji presentation).
     * Null/empty pass through. */
    public static String stripVariation9180(
            String s) {
        if (s == null || s.isEmpty()) {
            return s;
        }
        StringBuilder sb = null;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\uFE0E' || c == '\uFE0F') {
                if (sb == null) {
                    sb = new StringBuilder(
                            s.length());
                    sb.append(s, 0, i);
                }
                continue;
            }
            if (sb != null) {
                sb.append(c);
            }
        }
        return sb == null ? s : sb.toString();
    }

    /* Smallest pow2 >= content, capped. */
    public static int pow2Cap9180(int content,
            int cap) {
        int size = 1;
        while (size < content && size < cap) {
            size <<= 1;
        }
        return size;
    }

    /* Bitmap dims for content+padding: pow2,
     * caps 2048 wide x 1024 high (was 512x256
     * square, clipping long hover lines). */
    public static int[] bitmapDims9180(
            int maxWidth, int totalHeight,
            int hPad, int vPad) {
        return new int[]{
            pow2Cap9180(maxWidth + hPad, 2048),
            pow2Cap9180(totalHeight + vPad, 1024)};
    }

    /* Font scale to fit content inside caps;
     * 1.0 when it already fits. Past-cap text
     * shrinks instead of clipping. */
    public static float fitScale9180(
            int maxWidth, int totalHeight,
            int hPad, int vPad) {
        float scale = 1.0f;
        int w = maxWidth + hPad;
        int h = totalHeight + vPad;
        if (w > 2048) {
            scale = Math.min(scale, 2048.0f / w);
        }
        if (h > 1024) {
            scale = Math.min(scale, 1024.0f / h);
        }
        return scale;
    }

    /* Low-confidence viewport cluster: overlap
     * under 25% of chosen area while another
     * visible cluster would be excluded. */
    public static boolean hudLowConfidence9180(
            float overlap, float area,
            int clusterCount) {
        return clusterCount > 1 && area > 0.0f
                && overlap < 0.25f * area;
    }

    public static String hoverSummary9180() {
        return "hoverUtf=" + hoverUtf9180
                + " hoverWide=" + hoverWide9180
                + " hoverShrunk=" + hoverShrunk9180;
    }

    public static String hudSummary9180() {
        return "hudFailOpen=" + hudFailOpen9180
                + " lowConfidence(last)="
                + Perf9177.lowConfidence9177
                + " chosenOverlapMilli="
                + Perf9177.chosenOverlapMilli9177
                + " chosenAreaMilli="
                + Perf9177.chosenAreaMilli9177;
    }
}
