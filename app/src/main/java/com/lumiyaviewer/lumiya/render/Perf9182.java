package com.lumiyaviewer.lumiya.render;

/* BUILD 9.182: Contents dialog for a rezzed
 * object being edited (list + plus-add + Take /
 * Take all + notecard/script Edit) and the
 * contents save-revert fix.
 *
 * Pure decision rules + counters; UI/protocol
 * wiring lives in WorldViewActivity,
 * SLInventory and NotecardEditActivity.
 *
 * Save-revert diagnosis (two carriers, both
 * fixed in SLInventory):
 * (1) UploadNotecardContents treated any
 *     stage-2 reply whose state was not
 *     "complete" as success (returned null, the
 *     listener's success value), so a sim-side
 *     refusal looked saved and reverted on
 *     reopen. Firestorm llviewerassetupload.cpp
 *     only succeeds on state == "complete".
 * (2) A completed task save never updated the
 *     item's assetUUID to new_asset and never
 *     refreshed the task inventory, so reopening
 *     fetched the old asset (AssetKey carries
 *     assetUUID) and showed the unedited text
 *     even when the sim had saved. Firestorm
 *     finishTaskUpload sets the new asset id and
 *     refreshes from inventory.
 *
 * Take from contents is Firestorm
 * LLViewerObject::moveInventory: one reliable
 * MoveTaskInventory to an agent folder;
 * copyable items stay in the object (sim
 * copies), no-copy items move out. It is NOT
 * RemoveTaskInventory (that deletes from the
 * object). Take all reuses the existing
 * CopyObjectContents folder path. */
public final class Perf9182 {
    public static volatile long contentsOpen9182;
    public static volatile long contentsTake9182;
    public static volatile long contentsTakeAll9182;
    public static volatile long contentsEditOpen9182;
    public static volatile long saveStateFail9182;
    public static volatile long saveRefresh9182;
    public static volatile boolean dumpEnabled9182;

    /* SLAssetType codes (SLAssetType.java). */
    public static final int AT_NOTECARD9182 = 7;
    public static final int AT_LSL_TEXT9182 = 10;
    public static final int AT_SCRIPT9182 = 4;

    /* SLInventoryEntry permission bits. */
    public static final int PERM_COPY9182 = 32768;
    public static final int PERM_MODIFY9182 = 16384;
    public static final int PERM_TRANSFER9182 = 8192;

    private Perf9182() {
    }

    /* Notecards and scripts open in the existing
     * editor (TaskInventoryFragment parity:
     * AT_LSL_TEXT is a script, AT_NOTECARD a
     * notecard). AT_SCRIPT is the legacy script
     * asset code; treat it as a script too. */
    public static boolean isEditable9182(
            int assetType) {
        return assetType == AT_NOTECARD9182
                || assetType == AT_LSL_TEXT9182
                || assetType == AT_SCRIPT9182;
    }

    public static boolean isScript9182(
            int assetType) {
        return assetType == AT_LSL_TEXT9182
                || assetType == AT_SCRIPT9182;
    }

    /* Only state "complete" is a saved upload
     * (Firestorm llviewerassetupload.cpp). */
    public static boolean uploadComplete9182(
            String state) {
        return "complete".equals(state);
    }

    /* No-copy items move out of the object on
     * Take; copyable items stay and a copy lands
     * in inventory (Firestorm moveInventory). */
    public static boolean takeMoves9182(
            boolean copyable) {
        return !copyable;
    }

    /* Owner permissions as shown in the contents
     * list, e.g. "copy / modify / no transfer".
     * Copy follows SLInventoryEntry.isCopyable
     * (ownerMask & baseMask); modify/transfer
     * read ownerMask, as the existing contents
     * view does. */
    public static String permLabel9182(
            int ownerMask, int baseMask) {
        boolean copy = (ownerMask & baseMask
                & PERM_COPY9182) != 0;
        boolean modify = (ownerMask
                & PERM_MODIFY9182) != 0;
        boolean transfer = (ownerMask
                & PERM_TRANSFER9182) != 0;
        return (copy ? "copy" : "no copy")
                + " / " + (modify
                        ? "modify" : "no modify")
                + " / " + (transfer
                        ? "transfer" : "no transfer");
    }

    /* ---- BUILD 9.182 Create / colour / texture ---- */
    public static volatile long createOpen9182;
    public static volatile long createRez9182;
    public static volatile long createEditOpen9182;
    public static volatile long colourApply9182;
    public static volatile long textureApply9182;
    public static volatile long pbrApply9182;
    public static volatile long pbrReject9182;

    /* Firestorm lltoolplacer.cpp prim types.
     * Tube = hollow cylinder, Ring = thin torus
     * (the build floater's tube/ring shapes);
     * sculpt needs a sculpt-map asset and is not
     * offered. Profile/path curves are Lumiya's
     * PrimProfileParams/PrimPathParams codes:
     * profile circle 0, square 1, equaltri 3,
     * circle-half 5; path line 16, circle 32. */
    public static final String[] PRIM_NAMES9182 = {
            "Box", "Cylinder", "Prism", "Sphere",
            "Torus", "Cone", "Pyramid", "Tube",
            "Ring"};
    public static final int[] PRIM_PROFILE9182 = {
            1, 0, 1, 5, 0, 0, 1, 0, 0};
    public static final int[] PRIM_PATH9182 = {
            16, 16, 16, 32, 32, 16, 16, 16, 32};
    public static final float[] PRIM_RATIO_X9182 = {
            1f, 1f, 0f, 1f, 1f, 0f, 0f, 1f, 1f};
    public static final float[] PRIM_RATIO_Y9182 = {
            1f, 1f, 1f, 1f, 0.25f, 0f, 0f, 1f,
            0.1f};
    public static final float[] PRIM_SHEAR_X9182 = {
            0f, 0f, -0.5f, 0f, 0f, 0f, 0f, 0f, 0f};
    public static final float[] PRIM_HOLLOW9182 = {
            0f, 0f, 0f, 0f, 0f, 0f, 0f, 0.5f, 0f};
    /* Sphere/torus/ring rez rotated 90 degrees
     * about Y (Firestorm lltoolplacer). */
    public static final boolean[] PRIM_ROT_Y9182 = {
            false, false, false, true, true, false,
            false, false, true};

    /* ObjectAdd volume quantization, inverse of
     * PrimPathParams/PrimProfileParams decode:
     * scale = (200 - byte) * 0.01, shear and
     * friends = signed byte * 0.01, hollow =
     * short * 0.00002. */
    public static int pathScaleByte9182(
            float ratio) {
        return Math.round(200f - ratio * 100f);
    }

    public static int shearByte9182(float shear) {
        return Math.round(shear * 100f);
    }

    public static int hollowShort9182(
            float hollow) {
        return Math.round(hollow / 0.00002f);
    }

    /* TE colour: stored int channels are inverted
     * bytes, r low .. a high (SLObjectInfo
     * tintRGBA); stored 0 is white opaque. */
    public static int encodeColour9182(int r,
            int g, int b, int a) {
        return (255 - clamp2559182(r))
                | ((255 - clamp2559182(g)) << 8)
                | ((255 - clamp2559182(b)) << 16)
                | ((255 - clamp2559182(a)) << 24);
    }

    public static int decodeChannel9182(
            int stored, int shift) {
        return 255 - ((stored >> shift) & 255);
    }

    public static int clamp2559182(int v) {
        return v < 0 ? 0 : (v > 255 ? 255 : v);
    }

    /* Inventory asset types for the texture
     * picker: legacy diffuse textures and the
     * glTF PBR material asset (AT_MATERIAL). */
    public static final int AT_MATERIAL9182 = 57;

    public static boolean isNormalTexture9182(
            int assetType) {
        return assetType == 0 || assetType == 12
                || assetType == 18
                || assetType == 19;
    }

    public static boolean isPbrMaterial9182(
            int assetType) {
        return assetType == AT_MATERIAL9182;
    }

    public static boolean texturePickEligible9182(
            boolean isFolder, int assetType) {
        return !isFolder
                && (isNormalTexture9182(assetType)
                        || isPbrMaterial9182(
                                assetType));
    }

    public static String summary9182() {
        return "open=" + contentsOpen9182
                + " take=" + contentsTake9182
                + " takeAll=" + contentsTakeAll9182
                + " editOpen=" + contentsEditOpen9182
                + " saveStateFail="
                + saveStateFail9182
                + " saveRefresh=" + saveRefresh9182
                + " create=" + createRez9182
                + " colour=" + colourApply9182
                + " texture=" + textureApply9182
                + " pbr=" + pbrApply9182
                + " pbrReject=" + pbrReject9182;
    }
}
