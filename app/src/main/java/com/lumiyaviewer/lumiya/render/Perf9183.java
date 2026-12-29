package com.lumiyaviewer.lumiya.render;

/* BUILD 9.183: Create / colour / texture /
 * Dev-button fixes after Nessa's 9.182 device
 * verdict (Create button unthemed, prim rez
 * "failed to place" repeated, colour and
 * texture applied nothing, Dev button missing
 * in the dev build).
 *
 * Diagnosis, against Firestorm and the working
 * Phoenix paths:
 * - Rez: createPrim9182 sent the ACTIVE group
 *   unconditionally. The working inventory rez
 *   (SLAgentCircuit.RezObject) instead sends
 *   the parcel group on group-owned land when
 *   the agent is a member -- building on group
 *   land with the object set to a different
 *   group is refused by the sim
 *   (FailedToPlaceObject) every attempt. It
 *   also sent RayEndIsIntersection=0 where the
 *   working rez sends true, and never clamped
 *   the rez point inside the region. 9.183
 *   matches the working rez shape, clamps and
 *   validates the point, allows one Create in
 *   flight, and dedupes identical sim alerts
 *   so a refusal shows once, not as spam.
 * - Colour/texture: 9.182 applied to the edit
 *   ROOT prim only -- on a linkset whose
 *   visible prims are children that is
 *   invisible ("apply nothing"). Firestorm's
 *   Texture tab acts on the whole selection.
 *   9.183 applies to every prim in the linkset
 *   (each rebuilt from its own texture entry),
 *   re-selects the linkset immediately before
 *   the ObjectImage (the sim acts on the
 *   selection; a pick change since Edit could
 *   have dropped it), sends MediaURL as the
 *   NUL-terminated variable string every other
 *   Phoenix sender uses (9.182 sent raw bytes,
 *   length 0 when empty), and predicts locally
 *   like Firestorm (setTE then send) so the
 *   change is visible at once; Cancel restores
 *   every prim's original entry locally and
 *   sim-side. PBR likewise applies per prim
 *   and now counts only sides whose
 *   ModifyMaterialParams reply says success
 *   (Firestorm modifyMaterialCoro checks it;
 *   9.182 counted any HTTP reply).
 * - Dev button: the dev-sync re-applied the
 *   fields, setup call and method, but not the
 *   visibility sync or fade gate inside clean
 *   methods, so the button was built GONE and
 *   never shown. The 9.183 dev-sync re-applies
 *   all five pieces and fails if any anchor or
 *   the compiled caller is missing.
 *
 * Pure rules + counters; wiring lives in
 * WorldViewActivity, SLAgentCircuit,
 * SLObjectInfo and SLInventory. */
public final class Perf9183 {
    public static volatile long createSent9183;
    public static volatile long createRefused9183;
    public static volatile long createBusy9183;
    public static volatile long alertDeduped9183;
    public static volatile long colourPrims9183;
    public static volatile long texturePrims9183;
    public static volatile long pbrPrims9183;
    public static volatile long localPredict9183;
    public static volatile long folderTrash9183;
    public static volatile long folderPermanent9183;
    public static volatile long folderProtected9183;
    public static volatile long folderCancel9183;
    public static volatile long hoverRebind9183;

    /* BUILD 9.183 theme-change hover blocks: a
     * hover drawable that survives activity
     * recreation (theme change recreates the
     * activity, surface and GL context; the
     * drawable is reachable through the retained
     * draw-list entry / attachment lists) kept
     * textureRequested=true and its old-context
     * GLLoadedTextTexture. It was never
     * registered as a GLCleanable, so nothing
     * reset it; the dead handle number, recycled
     * in the new context, sampled as a solid
     * block. Prims recover because their
     * geometry/face textures are cleanables.
     * Fix: DrawableHoverText rebinds to the
     * current RenderContext's text cache and
     * re-requests whenever the context identity
     * changes. Pure decision for the rig. */
    public static boolean hoverNeedsRebind9183(
            Object lastContext, Object context) {
        return lastContext != null
                && context != null
                && lastContext != context;
    }

    /* BUILD 9.183 folder long-touch Delete (Firestorm
     * parity, LLInventoryModel::removeCategory +
     * get_is_category_removable): a user folder
     * (preferred type FT_NONE = -1; Phoenix creates
     * folders with Type -1) moves to Trash; a user
     * folder already inside Trash deletes permanently
     * (RemoveInventoryFolder); any system/preferred
     * folder (Trash, Objects, Current Outfit, ...) is
     * protected and refused with a clear message,
     * never sent. */
    public static final int FOLDER_TRASH9183 = 0;
    public static final int FOLDER_PERMANENT9183 = 1;
    public static final int FOLDER_PROTECTED9183 = 2;

    public static int classifyFolderDelete9183(
            int typeDefault, boolean inTrash) {
        if (typeDefault != -1) {
            return FOLDER_PROTECTED9183;
        }
        return inTrash ? FOLDER_PERMANENT9183
                : FOLDER_TRASH9183;
    }
    public static volatile boolean dumpEnabled9183;

    private Perf9183() {
    }

    /* Rez point must stay inside the region
     * (a point past the edge is a guaranteed
     * FailedToPlaceObject) and above ground
     * level. Region is 256 m; keep a prim
     * half-width of margin. */
    public static float clampRezCoord9183(
            float v) {
        if (!Float.isFinite(v)) {
            return 128f;
        }
        return Math.max(1f, Math.min(255f, v));
    }

    public static float clampRezZ9183(float v) {
        if (!Float.isFinite(v)) {
            return 25f;
        }
        return Math.max(0.5f, Math.min(4096f, v));
    }

    public static boolean finitePoint9183(
            float x, float y, float z) {
        return Float.isFinite(x)
                && Float.isFinite(y)
                && Float.isFinite(z);
    }

    /* Identical sim alert inside the window is
     * the same refusal repeated (reliable
     * resend / repeated attempts), not new
     * information: show it once. A different
     * alert, or the same after the window,
     * shows normally. */
    public static final long ALERT_DEDUPE_MS9183 =
            15000L;

    public static boolean alertIsRepeat9183(
            String lastText, long lastMs,
            String text, long nowMs) {
        return text != null
                && text.equals(lastText)
                && nowMs - lastMs >= 0L
                && nowMs - lastMs
                        < ALERT_DEDUPE_MS9183;
    }

    /* Group to rez under, mirroring the working
     * inventory rez: parcel group on group-owned
     * land when a member, else the active group,
     * else none (zero UUID at the caller). Pure
     * decision over already-resolved inputs. */
    public static int rezGroupChoice9183(
            boolean parcelGroupOwned,
            boolean parcelGroupKnown,
            boolean memberOfParcelGroup,
            boolean activeGroupKnown) {
        if (parcelGroupOwned && parcelGroupKnown
                && memberOfParcelGroup) {
            return 1; /* parcel group */
        }
        if (parcelGroupOwned && parcelGroupKnown
                && !memberOfParcelGroup) {
            return 0; /* none: do not claim a
                         group we are not in */
        }
        return activeGroupKnown ? 2 : 0;
    }

    /* Hue drag (Nessa 9.182: "Hue slider not
     * working, colour preview changes" -- i.e.
     * the preview does not change correctly).
     * Two carriers: (1) a white/grey tint has
     * saturation 0 (black: value 0), so every
     * hue converts to the same RGB and the
     * preview and prim never change; (2) the
     * dialog re-synced the hue slider from the
     * recomputed RGB, whose hue is 0 at zero
     * saturation, snapping the thumb back while
     * dragging. Fix: hsv is the source of truth
     * for the hue slider, and a hue drag from
     * an achromatic colour raises saturation
     * (and value, from black) so the chosen hue
     * is actually visible; the SV area can then
     * soften it. */
    public static void applyHue9183(float[] hsv,
            float hueDegrees) {
        hsv[0] = ((hueDegrees % 360f) + 360f)
                % 360f;
        if (hsv[1] < 0.01f) {
            hsv[1] = 1f;
        }
        if (hsv[2] < 0.01f) {
            hsv[2] = 1f;
        }
    }

    /* Pure HSV->RGB, same result as
     * android.graphics.Color.HSVToColor, for
     * the rig hue sweep. Returns {r,g,b}
     * 0..255. */
    public static int[] hsvToRgb9183(float h,
            float s, float v) {
        float hue = ((h % 360f) + 360f) % 360f;
        float c = v * s;
        float x = c * (1f - Math.abs(
                (hue / 60f) % 2f - 1f));
        float m = v - c;
        float r;
        float g;
        float b;
        if (hue < 60f) {
            r = c; g = x; b = 0f;
        } else if (hue < 120f) {
            r = x; g = c; b = 0f;
        } else if (hue < 180f) {
            r = 0f; g = c; b = x;
        } else if (hue < 240f) {
            r = 0f; g = x; b = c;
        } else if (hue < 300f) {
            r = x; g = 0f; b = c;
        } else {
            r = c; g = 0f; b = x;
        }
        return new int[]{
                Math.round((r + m) * 255f),
                Math.round((g + m) * 255f),
                Math.round((b + m) * 255f)};
    }

    public static String summary9183() {
        return "create=" + createSent9183
                + " refused=" + createRefused9183
                + " busy=" + createBusy9183
                + " alertDeduped="
                + alertDeduped9183
                + " colourPrims=" + colourPrims9183
                + " texturePrims="
                + texturePrims9183
                + " pbrPrims=" + pbrPrims9183
                + " predict=" + localPredict9183
                + " folderTrash=" + folderTrash9183
                + " folderPerm=" + folderPermanent9183
                + " folderProt=" + folderProtected9183
                + " folderCancel=" + folderCancel9183
                + " hoverRebind=" + hoverRebind9183;
    }
}
