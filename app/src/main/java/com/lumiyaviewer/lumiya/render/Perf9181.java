package com.lumiyaviewer.lumiya.render;

/* BUILD 9.181: inventory multi-select tidy +
 * Delete to Trash, rezzed-object Delete, and
 * add-to-contents (Firestorm parity).
 *
 * Pure decision rules + counters; UI/protocol
 * wiring lives in InventoryFragment,
 * ObjectEditPanel9158, WorldViewActivity and
 * SLInventory.AddToTaskInventory9181.
 *
 * Delete classification mirrors the existing
 * single-item path (InventoryFragmentHelper):
 * an item that can move to Trash and is not a
 * link goes to the Trash folder (MoveInventoryItem
 * to special folder 14); links delete only the
 * link, and items already in Trash (or with no
 * Trash folder known) delete permanently
 * (RemoveInventoryItem) -- exactly as the
 * single-item confirmation already behaved.
 *
 * Contents eligibility mirrors Firestorm
 * LLToolDragAndDrop::willObjectAcceptInventory
 * (lltooldraganddrop.cpp): links never, calling
 * cards never (STORM-1117), folders never (the
 * picker lists items only; folder drop is a
 * separate Firestorm path not shipped here).
 * Worn items are excluded by the picker query
 * caller check. Object modify/allow-add and
 * transfer permission are enforced sim-side;
 * a refusal surfaces as the sim alert, nothing
 * is removed locally first. */
public final class Perf9181 {
    public static volatile long trash9181;
    public static volatile long permanent9181;
    public static volatile long objectDelete9181;
    public static volatile long contentsAdd9181;
    public static volatile long contentsNoCopy9181;
    public static volatile boolean dumpEnabled9181;

    public static final int DELETE_TRASH9181 = 0;
    public static final int DELETE_PERMANENT9181 = 1;

    /* SLAssetType codes (SLAssetType.java). */
    public static final int AT_CALLINGCARD9181 = 2;
    public static final int AT_LINK9181 = 24;
    public static final int AT_LINK_FOLDER9181 = 25;

    private Perf9181() {
    }

    public static int classifyDelete9181(
            boolean canMoveToTrash, boolean isLink) {
        return canMoveToTrash && !isLink
                ? DELETE_TRASH9181
                : DELETE_PERMANENT9181;
    }

    public static boolean contentsEligible9181(
            boolean isFolder, int assetType) {
        if (isFolder) {
            return false;
        }
        return assetType != AT_CALLINGCARD9181
                && assetType != AT_LINK9181
                && assetType != AT_LINK_FOLDER9181;
    }

    /* No-copy items move out of agent inventory
     * into the object (Firestorm removes the local
     * item; the sim does the real removal).
     * Copyable items stay and a copy is added. */
    public static boolean contentsMoves9181(
            boolean copyable) {
        return !copyable;
    }

    public static String summary9181() {
        return "trash=" + trash9181
                + " permanent=" + permanent9181
                + " objectDelete=" + objectDelete9181
                + " contentsAdd=" + contentsAdd9181
                + " contentsNoCopy="
                + contentsNoCopy9181;
    }
}
