package com.lumiyaviewer.lumiya.ui.outfits;

import com.lumiyaviewer.lumiya.slproto.assets.SLWearableType;
import com.lumiyaviewer.lumiya.slproto.modules.SLAvatarAppearance;
import java.util.UUID;

/**
 * Removal dispatch for worn items, factored out of the decision logic the
 * regular outfit UI uses (CurrentOutfitAdapter.canDismiss / onDismiss) so the
 * in-world worn-items panel removes items through exactly the same checks and
 * exactly the same SLAvatarAppearance entry points as the Current Outfit
 * screen:
 *
 * - Attachment (WornItem.getWornOnValue() == null): removable iff
 *   appearance.canDetachItem(item); removal is appearance.DetachItem(item).
 * - Wearable: body parts are never removable; otherwise removable iff
 *   appearance.canTakeItemOff(wornOn); removal is
 *   appearance.TakeItemOff(item.getItemIDValue()).
 *
 * The Actions interface is the seam the rig tests fake; forAppearance wraps
 * the real SLAvatarAppearance module one-to-one.
 */
public final class WornItemRemover {

    public interface Actions {
        boolean canDetachItem(SLAvatarAppearance.WornItem item);

        boolean canTakeItemOff(SLWearableType wearableType);

        void detachItem(SLAvatarAppearance.WornItem item);

        void takeItemOff(UUID itemID);
    }

    public enum Decision {
        DETACH,
        TAKE_OFF,
        NOT_REMOVABLE_BODY_PART,
        NOT_REMOVABLE_RESTRICTED
    }

    private WornItemRemover() {
    }

    public static Actions forAppearance(final SLAvatarAppearance appearance) {
        return new Actions() {
            @Override
            public boolean canDetachItem(SLAvatarAppearance.WornItem item) {
                return appearance.canDetachItem(item);
            }

            @Override
            public boolean canTakeItemOff(SLWearableType wearableType) {
                return appearance.canTakeItemOff(wearableType);
            }

            @Override
            public void detachItem(SLAvatarAppearance.WornItem item) {
                appearance.DetachItem(item);
            }

            @Override
            public void takeItemOff(UUID itemID) {
                appearance.TakeItemOff(itemID);
            }
        };
    }

    /** Classifies a worn item exactly as CurrentOutfitAdapter.canDismiss does. */
    public static Decision decide(Actions actions, SLAvatarAppearance.WornItem item) {
        SLWearableType wornOn = item.getWornOnValue();
        if (wornOn == null) {
            return actions.canDetachItem(item) ? Decision.DETACH : Decision.NOT_REMOVABLE_RESTRICTED;
        }
        if (wornOn.isBodyPart()) {
            return Decision.NOT_REMOVABLE_BODY_PART;
        }
        return actions.canTakeItemOff(wornOn) ? Decision.TAKE_OFF : Decision.NOT_REMOVABLE_RESTRICTED;
    }

    /**
     * Performs the removal for a removable item via the same entry point the
     * outfit UI uses. Returns true if a removal was dispatched; false (and no
     * call made) for items that cannot be removed here.
     */
    public static boolean remove(Actions actions, SLAvatarAppearance.WornItem item) {
        Decision decision = decide(actions, item);
        switch (decision) {
            case DETACH:
                actions.detachItem(item);
                return true;
            case TAKE_OFF:
                actions.takeItemOff(item.getItemIDValue());
                return true;
            default:
                return false;
        }
    }
}
