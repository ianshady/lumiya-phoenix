package com.lumiyaviewer.lumiya.media;

import com.lumiyaviewer.lumiya.GlobalOptions;
import com.lumiyaviewer.lumiya.slproto.prims.SLMediaEntry;

/**
 * BUILD 8.0-diag (web-media-parity-study.md Phase 1 + the
 * 2026-12-09 addendum): the media gate matrix, kept pure so
 * the rig can grade it without a WebView.
 *
 * The master toggle is Nessa's addendum: ONE preference
 * ("enableMedia", surfaced in the in-world sound panel and
 * the sound settings page, the Voice chat toggle's pattern).
 * Unticked, web media playing is disabled entirely -- the
 * gate sits at the surface-start seam, so no surface ever
 * starts, live surfaces stop, faces keep their placeholder
 * textures and parcel media is not applied. Ticked, media is
 * enabled UNDER the reference autoplay rules below; the
 * toggle is a master gate, not an autoplay override.
 *
 * Default: ON. Firestorm parity -- the reference's media
 * stack runs unless the user turns it off (its navigate
 * client gates on AudioStreamingMedia, default true), and
 * MOAP autoplay content is authored expecting to play.
 *
 * Autoplay rules (study SS4.3):
 *  - MOAP: the entry's own auto_play flag decides; nothing
 *    else starts a face (a tap starts it manually).
 *  - Parcel media: the reference's parcel autoplay setting
 *    (ask / autoplay / off). Phoenix has no such setting;
 *    the mobile adaptation in the study defaults to ASK,
 *    which on a touch viewer means tap-to-play -- the parcel
 *    surface registers but does not start until tapped.
 */
public final class MediaPolicy {
    public static final String PREF_KEY = "enableMedia";

    /** Live-surface cap (study SS4.4): at most this many
     *  WebView surfaces exist at once, parcel surface
     *  included. Device-tunable after Nessa's media-heavy-spot
     *  test. */
    public static final int MAX_LIVE_SURFACES = 4;

    /** Hard ceiling for a surface's long edge (study SS4.4). */
    public static final int MAX_SURFACE_DIMENSION = 1024;

    /** Frame capture cadence for MOAP faces: 10 fps. */
    public static final long CAPTURE_INTERVAL_MOAP_MS = 100;
    /** Frame capture cadence for the parcel surface: ~15 fps
     *  (it is usually the big screen). */
    public static final long CAPTURE_INTERVAL_PARCEL_MS = 66;

    public enum ParcelAutoplay {
        OFF, ASK, AUTOPLAY
    }

    /** Phoenix has no parcel-autoplay setting; the study's
     *  mobile default is ASK (tap-to-play). */
    public static final ParcelAutoplay PARCEL_AUTOPLAY = ParcelAutoplay.ASK;

    private MediaPolicy() {
    }

    /** The master toggle, read live from GlobalOptions (which
     *  reloads on every preference change). */
    public static boolean masterEnabled() {
        return GlobalOptions.INSTANCE.getInstance().mediaEnabled;
    }

    /** May a surface exist at all right now? Every surface
     *  start -- autoplay, tap, parcel -- passes this gate. */
    public static boolean mayStartSurface(boolean masterOn) {
        return masterOn;
    }

    /** MOAP autoplay: master on AND the entry's auto_play. */
    public static boolean shouldAutoStartMoap(boolean masterOn, SLMediaEntry entry) {
        return masterOn && entry != null && entry.autoPlay
                && entry.currentURL != null && !entry.currentURL.isEmpty();
    }

    /** Parcel autoplay under the reference's three-way
     *  setting. ASK and OFF both mean: do not start until the
     *  user taps the face. */
    public static boolean shouldAutoStartParcel(boolean masterOn, ParcelAutoplay setting,
                                                boolean hasMedia) {
        return masterOn && hasMedia && setting == ParcelAutoplay.AUTOPLAY;
    }

    // ---------------------------------------------------------------
    // Phase 2 gates (BUILD 8.1-diag)
    // ---------------------------------------------------------------

    /**
     * The reference's permission check for one PERM bit set
     * (perms_interact / perms_control): ANYONE passes for
     * everyone; OWNER only for the object's owner; GROUP for
     * the owner or a group member. The manager derives
     * isOwner exactly (object owner UUID vs the agent's);
     * group membership is not cheaply provable at tap time
     * in Phoenix, so the manager passes isGroup=true when
     * the object carries a group and membership is unknown
     * -- the matrix here is exact, the input derivation is
     * the documented approximation.
     */
    public static boolean mayUsePerms(int perms, boolean isOwner, boolean isGroup) {
        if ((perms & SLMediaEntry.PERM_ANYONE) != 0) {
            return true;
        }
        if (isOwner && (perms & SLMediaEntry.PERM_OWNER) != 0) {
            return true;
        }
        return isGroup && (perms & SLMediaEntry.PERM_GROUP) != 0;
    }

    /** May this agent click/scroll/type into the surface? */
    public static boolean mayInteract(SLMediaEntry entry, boolean isOwner, boolean isGroup) {
        return entry != null && mayUsePerms(entry.permsInteract, isOwner, isGroup);
    }

    /** May this agent use the controls overlay? */
    public static boolean mayControl(SLMediaEntry entry, boolean isOwner, boolean isGroup) {
        return entry != null && mayUsePerms(entry.permsControl, isOwner, isGroup);
    }

    /**
     * May this URL load inside the surface (vs being handed
     * to the external browser)? The entry's own whitelist
     * decision; a null entry (parcel media) has no whitelist
     * and always loads.
     */
    public static boolean mayLoadInSurface(SLMediaEntry entry, String url) {
        return entry == null || entry.checkCandidateUrl(url);
    }

    /* BUILD 9.133 (webpage sync): Firestorm's
     * LLViewerObject::checkMediaURL marks MEDIA_URL_ADDED /
     * UPDATED / REMOVED on any change of the object update's
     * MediaURL version string, and LLVOVolume then refetches
     * ObjectMedia. Phoenix discarded that field (full update
     * unread, compressed 0x200 skipped), so a script or
     * another viewer navigating/changing the page never
     * refetched and the face kept the old page. */
    public static boolean mediaUrlVersionChanged9133(String prev, String next) {
        String p = prev == null ? "" : prev;
        String n = next == null ? "" : next;
        return !p.equals(n);
    }

    /* BUILD 9.133: Firestorm LLViewerMedia::updateMediaImpl
     * navigates a live impl when the entry current URL
     * changed and (was loaded or autoplay) and the update
     * was not from self. Self-echo is excluded here by
     * construction: onSurfaceNavigated already wrote the
     * navigated URL into the binding entry, so the echo
     * fetch compares equal and does not reload. */
    public static boolean shouldSyncNavigate9133(String prevUrl, String newUrl,
            boolean hasSurface, boolean surfaceStarted, boolean autoPlay,
            boolean masterOn) {
        return masterOn && hasSurface && newUrl != null && !newUrl.isEmpty()
                && !newUrl.equals(prevUrl == null ? "" : prevUrl)
                && (surfaceStarted || autoPlay);
    }

    /* BUILD 9.133: entry current URL cleared -> unload
     * (Firestorm updateMediaImpl), placeholder returns. */
    public static boolean shouldUnloadOnSync9133(String prevUrl, String newUrl,
            boolean hasSurface) {
        return hasSurface && (newUrl == null || newUrl.isEmpty())
                && prevUrl != null && !prevUrl.isEmpty();
    }

    /* BUILD 9.134 (MOAP texture-padding crop, convicted
     * Joseki Soosboard 1200x800): Firestorm renders the
     * page into a power-of-two texture (2048x1024), page
     * in the corner sub-rectangle, and the creator's
     * AutoFix face repeat/offset (1200/2048=0.5859375,
     * 800/1024=0.78125, offset=-(1-repeat)/2) crops the
     * face to that sub-rectangle. Phoenix uploaded the
     * page filling the whole texture, so the same face
     * transform cropped into the left ~58.6% / bottom
     * ~78.1% of an already-full page and stretched it.
     * Fix: pad the capture canvas so page/canvas keeps
     * the entry/nextPow2(entry) ratio at ANY tier cap:
     * canvas = round(page * nextPow2(entry)/entry).
     * Padding to nextPow2(page) instead would change
     * the ratio under a tier cap (512x341 -> 1024x512
     * is 0.50/0.67, not 0.586/0.781) and still crop.
     * Entry 0 (wire default) means 512, as surfaceSize.
     * POT entry: canvas == page, exact prior path.
     * Applies to MOAP, parcel and HUD media alike --
     * all share this surface/texture seam, and
     * Firestorm pads every media texture the same way;
     * autoScale does not change texture geometry. */
    public static int nextPow2_9134(int v) {
        int p = 16;
        while (p < v && p < 8192) p <<= 1;
        return p;
    }

    public static int[] paddedCanvasSize9134(int entryW,
            int entryH, int pageW, int pageH) {
        int ew = entryW > 0 ? entryW : 512;
        int eh = entryH > 0 ? entryH : 512;
        int pw = Math.max(16, pageW);
        int ph = Math.max(16, pageH);
        int cw = Math.max(pw, Math.round(
                pw * (float) nextPow2_9134(ew) / ew));
        int ch = Math.max(ph, Math.round(
                ph * (float) nextPow2_9134(eh) / eh));
        return new int[]{cw, ch};
    }

    /** Effective surface pixel size for an entry under the
     *  texture tier (GlobalOptions.textureSizeCap, the
     *  build-62 tiers 256/512/1024): the long edge is capped
     *  at min(1024, max(512, tier)) so the 256 tier still
     *  leaves page text legible; an entry dimension of 0 (the
     *  wire default) means 512. Aspect is preserved. */
    public static int[] surfaceSize(int requestedW, int requestedH, int textureTierCap) {
        int w = requestedW > 0 ? requestedW : 512;
        int h = requestedH > 0 ? requestedH : 512;
        int cap = Math.min(MAX_SURFACE_DIMENSION, Math.max(512, textureTierCap));
        int longest = Math.max(w, h);
        if (longest > cap) {
            float scale = (float) cap / (float) longest;
            w = Math.max(16, Math.round(w * scale));
            h = Math.max(16, Math.round(h * scale));
        }
        return new int[]{w, h};
    }
}
