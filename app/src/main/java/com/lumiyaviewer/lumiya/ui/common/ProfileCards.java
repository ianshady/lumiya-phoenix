package com.lumiyaviewer.lumiya.ui.common;

import java.util.UUID;

/* BUILD 9.69: empty profile card rules (picks-about
 * desk). Hide a card when its content trims empty
 * and hiding removes no affordance: About / First
 * Life About stay on self (the Edit button inside
 * is the only add entry); notes card always stays
 * (viewer-owned, editable for any profile) and is
 * not routed through here. Hero image hides only
 * on a known null/zero image ID from the reply. */
public final class ProfileCards {
    private ProfileCards() {
    }

    public static boolean isBlank(String text) {
        return text == null || text.trim().length() == 0;
    }

    public static boolean aboutVisible(String text,
            boolean self) {
        return self || !isBlank(text);
    }

    /* Pick description, group charter, parcel
     * description: no in-card affordance. */
    public static boolean textCardVisible(String text) {
        return !isBlank(text);
    }

    public static boolean heroVisible(UUID imageId) {
        return imageId != null
                && (imageId.getMostSignificantBits() != 0
                        || imageId.getLeastSignificantBits()
                                != 0);
    }

    public static int visibility(boolean visible) {
        return visible ? 0 : 8;
    }
}
