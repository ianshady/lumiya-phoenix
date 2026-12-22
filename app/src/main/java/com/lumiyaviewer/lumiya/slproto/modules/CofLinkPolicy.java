package com.lumiyaviewer.lumiya.slproto.modules;

import java.util.Set;
import java.util.UUID;

/* BUILD 9.99: Current Outfit Folder link policy.
 *
 * The COF on the server is the record of what is worn.
 * A COF link is deleted only on explicit detach /
 * take-off intent recorded this session, never merely
 * because local wanted/worn bookkeeping does not know
 * the item: that bookkeeping is built from the local
 * inventory cache, which can be partial or stale
 * (failed folder fetch, unresolved link targets,
 * failed wearable downloads, multi-layer clothing
 * absent from the legacy wearables list), and deleting
 * on absence stripped attachments across relogins.
 * Firestorm likewise waits for the COF to load before
 * acting on it and removes links per item on detach.
 *
 * Pure decisions, no Android dependencies, so the rig
 * can pin them directly. */
public final class CofLinkPolicy {

    /* SLInventoryType codes: IT_OBJECT, IT_ATTACHMENT.
     * Firestorm's attachment mask covers both. */
    private static final int IT_OBJECT = 6;
    private static final int IT_ATTACHMENT = 17;

    private CofLinkPolicy() {
    }

    public static boolean isAttachmentInvType(int invType) {
        return invType == IT_OBJECT
                || invType == IT_ATTACHMENT;
    }

    public static boolean shouldKillAttachmentLink(
            UUID linkedItemID, Set<UUID> detachIntentItems) {
        return linkedItemID != null
                && detachIntentItems != null
                && detachIntentItems.contains(linkedItemID);
    }

    public static boolean shouldKillWearableLink(
            UUID linkedItemID, Set<UUID> takeOffIntentItems) {
        return linkedItemID != null
                && takeOffIntentItems != null
                && takeOffIntentItems.contains(linkedItemID);
    }

    /* COF contents may only be acted on when the folder
     * was fetched successfully in this session. A failed
     * fetch leaves a partial child list in the cache, and
     * a previous session's list may predate changes made
     * elsewhere; both look complete to a plain query. */
    public static boolean cofDataUsable(UUID folderSessionID,
            UUID circuitSessionID, boolean fetchFailed) {
        return !fetchFailed
                && folderSessionID != null
                && folderSessionID.equals(circuitSessionID);
    }

    /* Replace-all outfit wear detaches everything not in
     * the list, so the outfit folder list itself must be
     * this session's successful fetch. An explicit item
     * selection (no outfit folder) is the user's own
     * list and is allowed. */
    public static boolean replaceAllAllowed(
            boolean hasOutfitFolder, UUID folderSessionID,
            UUID circuitSessionID, boolean fetchFailed) {
        if (!hasOutfitFolder) {
            return true;
        }
        return cofDataUsable(folderSessionID,
                circuitSessionID, fetchFailed);
    }
}
