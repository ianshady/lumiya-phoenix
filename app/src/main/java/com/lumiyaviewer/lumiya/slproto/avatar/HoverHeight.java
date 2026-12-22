package com.lumiyaviewer.lumiya.slproto.avatar;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * BUILD 9.99: hover height, Firestorm parity.
 *
 * Two distinct Firestorm terms raise an avatar, and both
 * were missing here:
 *
 * 1. The shape "Hover" visual param (avatar_lad.xml id
 *    11001, group 0, value -2..2): LLVOAvatar::
 *    updateRootPositionAndRotation adds its weight
 *    directly to the root Z (llvoavatar.cpp:5623), in
 *    metres, on top of the pelvis correction
 *    -(0.5*bodySize - pelvisToFoot) (:5645). It is the
 *    253rd transmitted visual param (index 252: the 218
 *    classic params in ascending-ID order, then physics
 *    10000-10032, then 11000, then 11001), which the
 *    218-param AvatarShapeParams array truncates away.
 *    Seated on an object it does NOT apply (the sitting
 *    branch, llvoavatar.cpp:5713-5719, slaves the root
 *    to the seat drawable); ground sit takes the first
 *    branch and does apply it.
 *
 * 2. The per-account hover offset (AvatarHoverOffsetZ,
 *    settings_per_account.xml, default 0, persisted per
 *    account -- not per outfit or shape): clamped to
 *    MIN_HOVER_Z..MAX_HOVER_Z = -3..3 m
 *    (llvoavatar.cpp:147-148), slider increment 0.001
 *    with 3 decimals (floater_edit_hover_height.xml),
 *    +/- buttons step 0.01 (llfloaterhoverheight.cpp:
 *    160-168). Applied as a plain +Z root offset in
 *    every posture: standing/flying (:5649), ground sit
 *    (:5888-5896), seated on an object rotated by the
 *    seat drawable (:5717). Sent to the sim as an
 *    AgentPreferences cap POST {hover_height: z}
 *    (llvoavatarself.cpp:3441-3460) on change and after
 *    login (llstartup.cpp:3523); other viewers receive
 *    it in AvatarAppearance's AppearanceHover block
 *    (llvoavatar.cpp:10885-10894, applied to non-self
 *    avatars only, zeroed when the block is absent,
 *    :11328-11342). Region-gated on the simulator
 *    feature AvatarHoverHeightEnabled
 *    (llviewerregion.cpp:4049-4053): where unsupported,
 *    Firestorm zeroes the applied offset and disables
 *    editing but keeps the stored preference
 *    (llvoavatarself.cpp:280-310).
 *
 * Camera: HoverHeightAffectsCamera defaults OFF
 * (settings.xml), so the follow camera anchors on the
 * un-hovered root (llagentcamera.cpp:2389-2392) --
 * Phoenix already anchors on the agent position, so no
 * camera change.
 *
 * This class is the pure seam (range/step/clamp, slider
 * mapping, persistence key, compose algebra, self-only
 * and region gates) plus the per-avatar registry the
 * draw path reads. Control avatars / animated linksets
 * never read it: their compose is untouched.
 */
public final class HoverHeight {

    /** Firestorm MIN_HOVER_Z / MAX_HOVER_Z, metres. */
    public static final float MIN_OFFSET_Z = -3.0f;
    public static final float MAX_OFFSET_Z = 3.0f;
    /** Floater slider increment, metres. */
    public static final float SLIDER_STEP = 0.001f;
    /** Floater +/- button step, metres. */
    public static final float BUTTON_STEP = 0.01f;
    /** SeekBar range: (MAX-MIN)/SLIDER_STEP. */
    public static final int SLIDER_MAX = 6000;

    /** Shape Hover param (avatar_lad id 11001), metres. */
    public static final int SHAPE_HOVER_PARAM_ID = 11001;
    public static final float SHAPE_HOVER_MIN = -2.0f;
    public static final float SHAPE_HOVER_MAX = 2.0f;
    /** Index in the transmitted visual-param list. */
    public static final int SHAPE_HOVER_PARAM_INDEX = 252;

    /** Per-account preference base key (Firestorm name). */
    public static final String PREF_KEY_BASE =
            "avatar_hover_offset_z";

    public static final int REGION_UNKNOWN = 0;
    public static final int REGION_ENABLED = 1;
    public static final int REGION_DISABLED = 2;

    private static final ConcurrentHashMap<UUID, Float>
            shapeHoverByAvatar =
            new ConcurrentHashMap<UUID, Float>();
    private static final ConcurrentHashMap<UUID, Float>
            hoverOffsetByAvatar =
            new ConcurrentHashMap<UUID, Float>();

    private HoverHeight() {
    }

    public static float clampOffset(float z) {
        if (Float.isNaN(z)) {
            return 0.0f;
        }
        return Math.max(MIN_OFFSET_Z,
                Math.min(MAX_OFFSET_Z, z));
    }

    public static float clampShapeHover(float z) {
        if (Float.isNaN(z)) {
            return 0.0f;
        }
        return Math.max(SHAPE_HOVER_MIN,
                Math.min(SHAPE_HOVER_MAX, z));
    }

    /** One +/- button press, clamped to the FS range. */
    public static float stepped(float z, int direction) {
        return clampOffset(z + direction * BUTTON_STEP);
    }

    public static int sliderProgress(float z) {
        return Math.round((clampOffset(z) - MIN_OFFSET_Z)
                / SLIDER_STEP);
    }

    public static float offsetFromSlider(int progress) {
        int p = Math.max(0, Math.min(SLIDER_MAX, progress));
        /* Divide, not multiply by 0.001f, so 0 and the
         * endpoints land exact. */
        return clampOffset(MIN_OFFSET_Z + p / 1000.0f);
    }

    /** Transmitted byte -> shape Hover weight (metres),
     *  the U8_to_F32(value, -2, 2) of llvoavatar.cpp:
     *  10960. */
    public static float shapeWeightFromByte(int value) {
        return SHAPE_HOVER_MIN + (value & 255)
                * (SHAPE_HOVER_MAX - SHAPE_HOVER_MIN)
                / 255.0f;
    }

    /** Shape Hover weight from a transmitted visual-param
     *  list, or null when the list is too short to carry
     *  it (pre-hover appearance messages). */
    public static Float shapeWeightFromParams(
            java.util.List<Integer> paramValues) {
        if (paramValues == null
                || paramValues.size()
                        <= SHAPE_HOVER_PARAM_INDEX) {
            return null;
        }
        Integer v = paramValues.get(SHAPE_HOVER_PARAM_INDEX);
        return v == null ? null
                : Float.valueOf(shapeWeightFromByte(v));
    }

    /** Stored key for one account, or null when signed
     *  out (null/zero account stores nothing), matching
     *  the per-account scoping of PrivacyAlarm. */
    public static String prefKey(UUID account) {
        if (account == null
                || account.getMostSignificantBits() == 0L
                && account.getLeastSignificantBits() == 0L) {
            return null;
        }
        return PREF_KEY_BASE + "_" + account.toString();
    }

    /** The offset actually applied for a stored value in
     *  a region: zero where the region explicitly does
     *  not support hover height (the preference itself
     *  is kept). Unknown (features not yet fetched, or
     *  the fetch failed) applies the value -- Firestorm
     *  waits for the feature list; Phoenix has no
     *  simulator-features plumbing to wait on, and the
     *  AgentPreferences POST is simply skipped where
     *  the cap is absent. */
    public static float effectiveOffset(float storedZ,
            int regionState) {
        return regionState == REGION_DISABLED
                ? 0.0f : clampOffset(storedZ);
    }

    public static boolean editingEnabled(int regionState) {
        return regionState != REGION_DISABLED;
    }

    /** Self-only selection gate for the hover panel:
     *  exactly the own avatar (or an item worn by it,
     *  the long-press landing case) with a live circuit,
     *  outside a drag-selection. */
    public static boolean panelVisible(boolean hasPicked,
            boolean hasCircuit, boolean isDragging,
            boolean pickedIsOwnAvatarOrWornItem) {
        return hasPicked && hasCircuit && !isDragging
                && pickedIsOwnAvatarOrWornItem;
    }

    /** The Z term added to the pelvis translate.
     *  Unparented (standing, flying, ground sit): shape
     *  Hover weight + hover offset, both plain metres
     *  of root Z as in Firestorm. Parented (seated on
     *  an object): hover offset only -- the shape term
     *  does not apply in the sitting branch. The
     *  translate is avatar-local, so the seated term
     *  rotates with the seat exactly as Firestorm's
     *  hoverOffset * drawableRotation does. */
    public static float composeTermZ(boolean parented,
            float shapeHoverWeight, float hoverOffsetZ) {
        return parented
                ? clampOffset(hoverOffsetZ)
                : clampShapeHover(shapeHoverWeight)
                        + clampOffset(hoverOffsetZ);
    }

    /* ---------- per-avatar registry (draw path) ----- */

    public static void setShapeHover(UUID avatarID,
            float weight) {
        if (avatarID != null) {
            shapeHoverByAvatar.put(avatarID,
                    Float.valueOf(clampShapeHover(weight)));
        }
    }

    public static void setHoverOffset(UUID avatarID,
            float offsetZ) {
        if (avatarID != null) {
            hoverOffsetByAvatar.put(avatarID,
                    Float.valueOf(clampOffset(offsetZ)));
        }
    }

    public static float shapeHover(UUID avatarID) {
        Float v = avatarID == null ? null
                : shapeHoverByAvatar.get(avatarID);
        return v == null ? 0.0f : v.floatValue();
    }

    public static float hoverOffset(UUID avatarID) {
        Float v = avatarID == null ? null
                : hoverOffsetByAvatar.get(avatarID);
        return v == null ? 0.0f : v.floatValue();
    }

    /** Compose term for one avatar, by registry. */
    public static float composeTermZ(UUID avatarID,
            boolean parented) {
        return composeTermZ(parented, shapeHover(avatarID),
                hoverOffset(avatarID));
    }
}
