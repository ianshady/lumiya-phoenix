package com.lumiyaviewer.lumiya.media;

import android.graphics.Bitmap;
import com.lumiyaviewer.lumiya.slproto.prims.SLMediaEntry;

/**
 * BUILD 8.0-diag (web-media-parity-study.md, Phase 1): one
 * live media surface. The production implementation is
 * WebViewMediaSurface (an off-screen Android WebView whose
 * frames are captured into a dynamic texture); the rig
 * substitutes stubs through MediaSurfaceManager's factory
 * seam, so the manager's gates, caps and audio focus are
 * graded without a WebView.
 *
 * Lifecycle: start() begins loading; play()/pause() toggle
 * capture (pause freezes the last frame on the face, the
 * reference's behaviour for a paused surface); stop()
 * unloads the page; destroy() releases everything. A surface
 * whose captured frames stay all-black after load is
 * "blocked" (DRM/EME content captures black on Android):
 * the manager then stops substituting it, so the face keeps
 * its placeholder texture -- never a black face.
 *
 * All methods are callable from any thread; implementations
 * confine WebView work to the main thread internally.
 */
public interface MediaSurface {
    void start();

    void play();

    void pause();

    void stop();

    void destroy();

    boolean isStarted();

    boolean isPlaying();

    /** True once a page has loaded far enough to capture. */
    boolean hasFrame();

    /** True when captures stay all-black (protected content
     *  or a blank page): substitute nothing, keep the
     *  placeholder. */
    boolean isBlocked();

    /** The latest captured frame (double-buffered; safe to
     *  read from the GL thread), or null before the first
     *  capture. */
    Bitmap latestFrame();

    /** Bumped on every captured frame. */
    int frameSeq();

    int getWidth();

    int getHeight();

    /* BUILD 9.134: padded capture-canvas size (page
     * occupies the [0,pageW]x[0,pageH] corner of the
     * bottom-up publish bitmap). Default = page size
     * (rig stubs, POT entries). */
    default int getCanvasWidth9134() {
        return getWidth();
    }

    default int getCanvasHeight9134() {
        return getHeight();
    }

    /* BUILD 9.134 diagnostics for the dev scan:
     * layout size, display density, capture mode.
     * Defaults describe a stub surface. */
    default int getLayoutWidth9134() {
        return getWidth();
    }

    default int getLayoutHeight9134() {
        return getHeight();
    }

    default float getDensity9134() {
        return 1.0f;
    }

    default String getCaptureMode9134() {
        return "stub";
    }

    void setMuted(boolean muted);

    boolean isMuted();

    /** BUILD 9.23: audible volume 0..1 for this surface's
     *  media elements (the Master x Music slider product,
     *  applied by the manager). Mute stays separate: a muted
     *  surface is silent at any volume. Default no-op so rig
     *  stubs need no change. */
    default void setVolume(float volume) {
    }

    String getCurrentUrl();

    /** BUILD 9.133 (webpage sync): a fresh media entry for
     *  this surface landed (ObjectMedia refetch after a
     *  MediaURL version change, or parcel media change).
     *  Adopt it (current/home URL, whitelist, perms source)
     *  and, when loadNow, navigate the live page to its
     *  current URL without reporting ObjectMediaNavigate
     *  back -- the change came from the sim, echoing it
     *  would loop. Default no-op for rig stubs. */
    default void syncEntry9133(SLMediaEntry entry, boolean loadNow) {
    }

    // ---------------------------------------------------------------
    // Phase 2 interaction (BUILD 8.1-diag)
    // ---------------------------------------------------------------

    /** A click at a surface pixel (already UV-mapped). */
    void dispatchTap(int pixelX, int pixelY);

    /** A scroll-gesture step: deltas in surface pixels,
     *  anchored at the gesture's surface pixel. Consecutive
     *  calls form one gesture until dispatchScrollEnd(). */
    void dispatchScrollDelta(float dxPx, float dyPx, int anchorXPx, int anchorYPx);

    /** The scroll gesture ended (finger up). */
    void dispatchScrollEnd();

    void goBack();

    void goForward();

    boolean canGoBack();

    boolean canGoForward();

    void goHome();

    void reload();

    void stopLoading();

    /** One page-zoom step in (the overlay's zoom control). */
    void zoomIn();

    /** Media focus gained/lost: the focused surface takes
     *  view focus so the system IME can reach its form
     *  fields. */
    void setFocused(boolean focused);

    /** BUILD 9.1-diag (floating media keyboard): one key
     *  press from the in-app keyboard panel, as an Android
     *  keycode + meta state (KeyEvent constants). The
     *  implementation dispatches a DOWN/UP KeyEvent pair
     *  into its WebView -- the hardware-keyboard path --
     *  because the system IME cannot be relied on under
     *  this app's off-screen WebView arrangement (see
     *  MediaKeyboard). With no editable field focused in
     *  the page the events are harmless. */
    void dispatchKeyboardKey(int keyCode, int metaState);

    /** Fired when the page navigates (link click, redirect,
     *  form submit): the manager reports ObjectMediaNavigate
     *  and keeps the entry's current URL in sync. */
    interface NavigationListener {
        void onNavigated(String url);
    }

    void setNavigationListener(NavigationListener listener);
}
