package com.lumiyaviewer.lumiya.render;

/* BUILD 9.188: compact edit panel + Size +
 * Sides (Nessa screenshot: edit panel too big;
 * wants it cleaned up more compact, a Size
 * button, and choosing sides with an indicator
 * showing which side is selected, for colouring
 * and texturing).
 *
 * Pure seams + the single source of truth for
 * the selected side. The panel chips, the
 * colour/texture/PBR dialog face button and
 * the apply paths all read/write selectedSide
 * here, so they can never disagree. Side -1 =
 * All sides (the pre-9.188 whole-object
 * behaviour); 0..faceCount-1 = that face only.
 *
 * Size wire shape is Firestorm parity:
 * LLPanelObject::sendScale clamps each axis to
 * [MIN_PRIM_SCALE, region max prim scale] and
 * sends sendMultipleUpdate(UPD_SCALE |
 * UPD_POSITION); LLSelectMgr adds
 * UPD_LINKED_SETS when not editing linked
 * parts, so the root send stretches the whole
 * linkset. packMultipleUpdate order is
 * position, rotation, scale -- rotation absent
 * here, so data is position xyz then scale
 * xyz, little-endian floats. */
public final class Perf9188 {
    private Perf9188() {
    }

    /* SL prim scale limits (Firestorm
     * MIN_PRIM_SCALE 0.01, max prim scale 64). */
    public static final float MIN_SIZE_M9188 =
            0.01f;
    public static final float MAX_SIZE_M9188 =
            64.0f;
    /* MultipleObjectUpdate Type for a size send:
     * UPD_POSITION | UPD_SCALE | UPD_LINKED_SETS
     * (llselectmgr.h 0x01 | 0x04 | 0x08). */
    public static final int UPD_TYPE_SIZE9188 =
            0x01 | 0x04 | 0x08;
    public static final int MAX_FACES9188 = 45;

    /* Compact panel metrics (dp). The 9.187
     * panel was title + three 48dp arrow rows +
     * four 48dp button rows + padding, about
     * 372dp tall -- roughly half the screen in
     * her screenshot. 9.188: one arrow row,
     * 36dp buttons, six tidy rows. */
    public static final int PANEL_WIDTH_DP9188 =
            280;
    public static final int PANEL_HEIGHT_DP9188 =
            246;
    public static final int OLD_PANEL_HEIGHT_DP9188 =
            372;

    public static volatile long sizeSteps9188;
    public static volatile long sizeSends9188;
    public static volatile long sizeCoalesced9188;
    public static volatile long sideChanges9188;

    /* Selected side: -1 All, else face index.
     * faceCount9188 is the edit root's face
     * count for this session (0 = unknown). */
    public static volatile int selectedSide9188 =
            -1;
    public static volatile int faceCount9188;

    public static float clampSize9188(float v) {
        if (!Float.isFinite(v)) {
            return 0.5f;
        }
        return Math.max(MIN_SIZE_M9188,
                Math.min(MAX_SIZE_M9188, v));
    }

    /* One stepper step: tap moves by the panel
     * increment, hold repeats at twice it (the
     * same feel as move/rotate), clamped. */
    public static float sizeStep9188(float current,
            int dir, boolean hold, float increment) {
        float step = Math.abs(increment)
                * (hold ? 2.0f : 1.0f);
        return clampSize9188(current
                + (dir < 0 ? -step : step));
    }

    /* Position-then-scale data block for
     * MultipleObjectUpdate (24 bytes LE). */
    public static byte[] packSizeData9188(
            float px, float py, float pz,
            float sx, float sy, float sz) {
        java.nio.ByteBuffer data =
                java.nio.ByteBuffer.allocate(24);
        data.order(java.nio.ByteOrder
                .LITTLE_ENDIAN);
        data.putFloat(px);
        data.putFloat(py);
        data.putFloat(pz);
        data.putFloat(clampSize9188(sx));
        data.putFloat(clampSize9188(sy));
        data.putFloat(clampSize9188(sz));
        return data.array();
    }

    /* Face count from the evidence available:
     * the volume's own face count when known,
     * the texture entry's explicit-face mask,
     * and per-face material/media records --
     * whichever reaches furthest, at least 1,
     * capped at the TE face limit. (A box whose
     * sim entry is explicit faces 0-4 + default
     * face 5 has mask 0x1f; the volume count 6
     * is what makes side 5 choosable.) */
    public static int faceCount9188(int volumeFaces,
            long teFaceMask, int faceRecords) {
        int fromMask = 0;
        for (int i = 0; i < MAX_FACES9188; i++) {
            if ((teFaceMask & (1L << i)) != 0) {
                fromMask = i + 1;
            }
        }
        int n = Math.max(volumeFaces,
                Math.max(fromMask, faceRecords));
        return Math.max(1,
                Math.min(MAX_FACES9188, n));
    }

    public static int clampSide9188(int side,
            int faceCount) {
        if (side < 0 || faceCount <= 0) {
            return -1;
        }
        return Math.min(side, faceCount - 1);
    }

    /* Set the session face count and reset to
     * All sides (a new edit session never
     * inherits the last object's side). */
    public static void beginSides9188(int faceCount) {
        faceCount9188 = Math.max(0,
                Math.min(MAX_FACES9188, faceCount));
        selectedSide9188 = -1;
    }

    public static int setSide9188(int side) {
        int clamped = clampSide9188(side,
                faceCount9188);
        if (clamped != selectedSide9188) {
            selectedSide9188 = clamped;
            sideChanges9188++;
        }
        return selectedSide9188;
    }

    /* Next side in the dialog cycle:
     * All -> 0 -> 1 -> ... -> last -> All. */
    public static int nextSide9188(int side,
            int faceCount) {
        if (faceCount <= 0) {
            return -1;
        }
        return side >= faceCount - 1 ? -1 : side + 1;
    }

    public static String sideLabel9188(int side) {
        return side < 0 ? "Side: All"
                : "Side: " + side;
    }

    public static String chipLabel9188(int side) {
        return side < 0 ? "All"
                : String.valueOf(side);
    }

    /* Which faces an apply targets, as a mask:
     * All = every face, one side = that bit.
     * The TE rebuild itself takes the side
     * index (-1 / face) as before; this mask is
     * the testable statement of the targeting. */
    public static long targetMask9188(int side,
            int faceCount) {
        int n = Math.max(1,
                Math.min(MAX_FACES9188, faceCount));
        if (side < 0) {
            return n >= 64 ? -1L : (1L << n) - 1L;
        }
        return 1L << Math.min(side,
                MAX_FACES9188 - 1);
    }

    public static String summary9188() {
        return "edit9188 side=" + selectedSide9188
                + " faces=" + faceCount9188
                + " sizeSteps=" + sizeSteps9188
                + " sizeSends=" + sizeSends9188
                + " sizeCoalesced="
                + sizeCoalesced9188
                + " sideChanges=" + sideChanges9188;
    }

    public static void resetForTest() {
        sizeSteps9188 = 0L;
        sizeSends9188 = 0L;
        sizeCoalesced9188 = 0L;
        sideChanges9188 = 0L;
        selectedSide9188 = -1;
        faceCount9188 = 0;
    }
}
