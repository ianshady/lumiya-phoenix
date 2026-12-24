package com.lumiyaviewer.lumiya.ui.render;

/* BUILD 9.123: screenshot photo-mode policy, pure so the
 * seams test can pin it without Android views.
 * Flow (Nessa): camera button pressed -> a photo-icon
 * button appears on the left side, centred vertically
 * (BUILD 9.124; beside Save/Reset in 9.123); pressing
 * it removes
 * all other icons and opens the screenshot HUD with
 * tools at the top and bottom; after the shot the user
 * is asked whether to save locally or upload. */
public final class ScreenshotHud {
    public static final int DEST_ASK = 0;
    public static final int DEST_SAVE_LOCAL = 1;
    public static final int DEST_UPLOAD = 2;

    private ScreenshotHud() {
    }

    /* BUILD 9.124: name tags in photo mode (Nessa).
     * Default hidden while the screenshot HUD is open;
     * the top-tools Names toggle shows them. The gate is
     * read on the render thread in DrawNameTag (both the
     * full-avatar and stub paths, both renderer tiers),
     * so the captured image honours it too. Cleared on
     * HUD exit, restoring name tags exactly as before;
     * no stored setting is touched. */
    private static volatile boolean nameTagsHiddenForPhoto;

    public static void setNameTagsHiddenForPhoto(
            boolean hidden) {
        nameTagsHiddenForPhoto = hidden;
    }

    public static boolean nameTagsHiddenForPhoto() {
        return nameTagsHiddenForPhoto;
    }

    /* Pure policy for the seams test: hidden only inside
     * photo mode with the toggle off. */
    public static boolean nameTagsHidden(
            boolean photoMode, boolean showNameTags) {
        return photoMode && !showNameTags;
    }

    /* Photo button shows exactly when the camera-mode
     * Save/Reset pair shows, and never inside the HUD. */
    public static boolean photoButtonVisible(
            boolean camButtonEnabled, boolean manualCamMode,
            boolean dragging, boolean hasPicked,
            boolean photoMode) {
        return camButtonEnabled && manualCamMode
                && !dragging && !hasPicked && !photoMode;
    }

    /* Bottom-bar Save/Upload preselect a destination;
     * the shutter alone asks. Tapping the preselected
     * destination again clears back to ask. */
    public static int toggleDestination(int current, int tapped) {
        if (tapped != DEST_SAVE_LOCAL && tapped != DEST_UPLOAD) {
            return DEST_ASK;
        }
        return current == tapped ? DEST_ASK : tapped;
    }

    public static String localFileName(String stamp) {
        return "Lumiya-" + stamp + ".jpg";
    }

    /* Inventory upload name: same character discipline
     * as the inventory picture upload. */
    public static String uploadName(String stamp) {
        String raw = "Snapshot " + stamp;
        StringBuilder sb = new StringBuilder();
        boolean gap = false;
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            boolean ok = (c >= '0' && c <= '9')
                    || (c >= 'A' && c <= 'Z')
                    || (c >= 'a' && c <= 'z') || c == ' ';
            if (ok) {
                sb.append(c);
                gap = false;
            } else if (!gap) {
                sb.append('_');
                gap = true;
            }
        }
        String name = sb.toString().trim();
        return name.isEmpty() || name.equals("_")
                ? "Snapshot" : name;
    }
}
