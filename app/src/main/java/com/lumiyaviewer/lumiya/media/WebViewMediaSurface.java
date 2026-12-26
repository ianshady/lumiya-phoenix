package com.lumiyaviewer.lumiya.media;

import android.annotation.SuppressLint;
import android.app.Presentation;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.PixelFormat;
import android.graphics.drawable.ColorDrawable;
import android.hardware.display.DisplayManager;
import android.hardware.display.VirtualDisplay;
import android.media.Image;
import android.media.ImageReader;
import android.os.Handler;
import android.os.Looper;
import android.view.Display;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import com.lumiyaviewer.lumiya.Debug;
import java.util.Locale;
import com.lumiyaviewer.lumiya.slproto.prims.SLMediaEntry;

/**
 * BUILD 8.0-diag (web-media-parity-study.md, Phase 1): the
 * production MediaSurface -- an off-screen Android WebView,
 * the study's chosen substrate (Phoenix's existing
 * TOSActivity already proves the pattern in-app). The view
 * is measured and laid out at the surface size and drawn
 * into a bitmap on a cadence (MediaPolicy: 10 fps MOAP,
 * ~15 fps parcel), and the GL side uploads that bitmap into
 * the face's dynamic texture.
 *
 * BUILD 8.3-diag (playback conviction, SS1): the 8.0 text
 * here said the view "is never attached to a window" -- that
 * was the convicted design point. A WebView with no
 * window-attached surface at its media size never gets
 * composited content from Chromium: view.draw() then paints
 * only its default white background, at full cadence,
 * forever, and the face shows white. The surface view now
 * joins the IME host AT ITS MEDIA SIZE, translated outside
 * the visible area, so the parent's layout pass keeps it at
 * media size and the compositor composites real content
 * into it. If that attachment fails, the surface publishes
 * nothing and reports the blocked state instead of white.
 *
 * BUILD 8.6-diag (FAULT 2, page zoom): 8.3's attachment made
 * the page composite, but at the wrong scale -- on device
 * the page rendered hugely zoomed-in (a giant digit filling
 * the 256x512 face). The WebView defines a CSS pixel as a
 * device pixel divided by the display density, so a view
 * laid out at the media size in device pixels hands the
 * page a layout width of media/density CSS px (about 85
 * CSS px across a 256-px face at density 3), and the page
 * scales its content up to fill. The reference's contract
 * is the opposite: Firestorm's CEF off-screen browser
 * window IS the media size, and in CEF one CSS pixel is one
 * window pixel. The view is therefore laid out at media
 * size x density DEVICE pixels (see layoutSize), which
 * makes the page's CSS layout size equal the media size
 * exactly; the capture transform scales the layout back
 * down onto the media-sized publish bitmap, and touch
 * injection converts surface px (== page CSS px) to view
 * px. The capture bitmap and everything downstream of it
 * (MediaTouch, the manager, the GL upload) stay in media
 * px, unchanged.
 *
 * Honest limits, per the study: there is no process
 * isolation on Android (the policy caps in
 * MediaSurfaceManager are the defence), and DRM/EME video
 * captures all-black. No-content captures are detected by
 * the NoContentGate (three consecutive all-black OR
 * uniform-any-colour captures after load) and reported
 * through isBlocked() so the face falls back to its
 * placeholder texture instead of showing black or white.
 * While blocked, capture slows to 1 Hz so a surface that
 * recovers (page navigated to real content) resumes on its
 * own.
 *
 * BUILD 9.4-diag (CRITICAL revert): 9.3's PixelCopy capture
 * Dialog window appeared ON Nessa's screen covering the app
 * and, being NOT_FOCUSABLE|NOT_TOUCHABLE, could not be
 * interacted with or dismissed -- she had to force-close.
 * Conviction: the off-display placement set negative x/y on
 * a separate window WITHOUT FLAG_LAYOUT_NO_LIMITS, so the
 * window manager clamped the window frame back inside the
 * display (that flag is precisely the permission to extend
 * outside the screen). The 8.3 idiom was safe for a holder
 * VIEW inside the activity window -- a view translation is
 * clipped by its parent/window and no window-manager layout
 * ever repositions it -- but transplanted to a window it
 * became placement arithmetic the WM silently overrode.
 * No PixelCopy arrangement met the safety hierarchy with
 * evidence (corrected placement is arithmetic alone; window
 * alpha 0 readback semantics are unestablishable and layer
 * alpha is part of composition; the activity window's buffer
 * clips/erases the off-screen WebView), so capture REVERTS
 * to the 9.2 arrangement whole: IME-host attachment at layout
 * size, translated outside the visible area, alpha 0.03,
 * software layer, view.draw. No media window is ever created
 * in this build -- media cannot cover her screen by
 * construction. The cost, stated plainly: <video> frames are
 * black again (page chrome, audio, interaction unaffected);
 * DRM/EME remains black by design, unchanged.
 *
 * BUILD 9.6-diag (video round 3): Nessa confirmed 9.3's
 * compositor capture DID contain the playing video; only
 * its physical capture window landing on-screen was the
 * failure. Capture therefore moves to a private
 * VirtualDisplay + Presentation + ImageReader: the WebView
 * is hosted on a display with no physical screen, so it
 * cannot cover or trap her by construction (not placement
 * arithmetic, not alpha). The display is own-content-only
 * and private (no PUBLIC/SECURE/AUTO_MIRROR, no capture
 * permission, no mirroring). Frames are read from the
 * ImageReader surface at the existing capture cadence and
 * published through the same uploadTransform/NoContentGate
 * tail. Any setup/show/readback failure tears the virtual
 * arrangement down whole and falls back to the 9.4 draw
 * arrangement, staged in the log. Alpha-0 physical windows
 * were rejected: PixelCopy alpha readback semantics remain
 * unestablished and a physical window is a weaker
 * construction guarantee than no physical display.
 *
 * Pause semantics for web content: capture stops (the face
 * freezes on the last frame) and the WebView is paused,
 * which stills its timers and media elements; play resumes
 * both. Audio muting is per-surface via a JS sweep over the
 * page's media elements -- WebView has no per-view mute.
 *
 * Every WebView call is confined to the main thread through
 * the handler; the captured frames are double-buffered so
 * the GL thread can read latestFrame() lock-free.
 */
public final class WebViewMediaSurface implements MediaSurface {
    private static final long BLOCKED_CAPTURE_MS = 1000;

    /** BUILD 8.3-diag: how far past the visible area the
     *  attached surface view is translated, beyond its own
     *  size (see attachOffset). */
    static final int ATTACH_MARGIN_PX = 16;

    /** BUILD 8.3-diag: the layout the surface view joins the
     *  IME host with -- its media size, NOT the Phase 2
     *  build's 1x1 (conviction SS1: at 1x1 the parent's layout
     *  pass supersedes the manual media-size layout and the
     *  compositor has no media-sized surface to composite
     *  into). Factored out for the rig.
     *  BUILD 8.6-diag: the size passed is now the LAYOUT size
     *  (media size x density, see layoutSize) -- the parent's
     *  layout pass must preserve the layout size, for the
     *  same reason it had to preserve the media size in 8.3. */
    static android.view.ViewGroup.LayoutParams attachLayoutParams(int w, int h) {
        return new android.view.ViewGroup.LayoutParams(w, h);
    }

    /** BUILD 8.3-diag: the off-screen translation for one
     *  axis -- negative, at least the view's own size, so
     *  the attached view sits wholly outside the visible
     *  area while staying window-attached and focusable
     *  (IME reach preserved). Factored out for the rig. */
    static int attachOffset(int size) {
        return -(size + ATTACH_MARGIN_PX);
    }

    /** BUILD 9.2-diag (black-video fix): the layer type
     *  every media WebView runs with. Page content
     *  captures through View.draw(Canvas) into the
     *  capture bitmap, but a playing <video> composites
     *  through Chromium's hardware video layer, which the
     *  draw path never sees -- on device (9.1) the page
     *  chrome around a playing video captured perfectly
     *  while the video rectangle itself was pure black
     *  and only its audio played. A SOFTWARE layer forces
     *  Chromium to composite the whole page, video frames
     *  included, into the view's software canvas, which
     *  is exactly what the capture draws. Cost: CPU
     *  compositing of the page, bounded by the surface
     *  caps (<=1024 px, 10-15 fps capture cadence,
     *  off-screen view). Scoped to media surfaces only:
     *  this is applied to the surface's own WebView at
     *  creation and nowhere else. DRM/EME video still
     *  captures black (protected path; the NoContentGate
     *  keeps the placeholder, as before). Factored out
     *  for the rig. */
    static int captureLayerType() {
        return View.LAYER_TYPE_SOFTWARE;
    }

    /** BUILD 9.6-diag: capture modes. VIRTUAL is the
     *  private VirtualDisplay + Presentation + ImageReader
     *  arrangement (no physical display); DRAW is the 9.4
     *  host-translated view.draw arrangement, retained whole
     *  as the automatic fallback. */
    static final int CAPTURE_MODE_DRAW = 0;
    static final int CAPTURE_MODE_VIRTUAL = 1;

    static int captureModeFor(boolean virtualDisplaySupported,
                              boolean drawFallbackAvailable) {
        return virtualDisplaySupported
                ? CAPTURE_MODE_VIRTUAL : CAPTURE_MODE_DRAW;
    }

    static int captureLayerTypeForMode(int mode) {
        return mode == CAPTURE_MODE_VIRTUAL
                ? View.LAYER_TYPE_NONE : View.LAYER_TYPE_SOFTWARE;
    }

    /** BUILD 9.6-diag: private, own-content-only presentation
     *  display. Deliberately no PUBLIC (would need capture
     *  permission / could be enumerated), no SECURE and no
     *  AUTO_MIRROR (nothing mirrors her physical screen). */
    static int virtualDisplayFlags() {
        return DisplayManager.VIRTUAL_DISPLAY_FLAG_PRESENTATION
                | DisplayManager.VIRTUAL_DISPLAY_FLAG_OWN_CONTENT_ONLY;
    }

    static int virtualDensityDpi(float density) {
        return density > 0.0f ? Math.max(1, Math.round(density * 160.0f)) : 160;
    }

    static int paddedWidth(int layoutWidth, int rowStride, int pixelStride) {
        if (pixelStride <= 0 || rowStride <= 0) {
            return layoutWidth;
        }
        return Math.max(layoutWidth, rowStride / pixelStride);
    }

    /** BUILD 9.6-diag fallback decision: transparent readback
     *  (alpha baked / nothing composited) or no ImageReader
     *  frame at all well after page load means the virtual
     *  route failed. Opaque uniform/black frames do NOT fall
     *  back -- they can be real page content or DRM, and the
     *  NoContentGate placeholder behaviour is unchanged. */
    static boolean shouldFallbackVirtual(boolean imageSeen,
                                         long msSincePageLoaded,
                                         int transparentStreak) {
        return transparentStreak >= 3
                || (!imageSeen && msSincePageLoaded > 5000L);
    }

    /** BUILD 8.6-diag: the layout size for a surface of
     *  media size (w, h) on a display of the given density:
     *  media size x density DEVICE pixels, so the page's CSS
     *  layout size -- device pixels divided by density,
     *  which is how the WebView defines a CSS pixel -- equals
     *  the media size exactly (the CEF parity contract in
     *  the class header). A degenerate density falls back to
     *  the media size itself. Factored out for the rig. */
    static int[] layoutSize(int w, int h, float density) {
        if (!(density > 0.0f) || density == 1.0f) {
            return new int[]{w, h};
        }
        return new int[]{Math.max(w, Math.round(w * density)),
                Math.max(h, Math.round(h * density))};
    }

    /** BUILD 8.6-diag: surface (media) px -> view (layout)
     *  px scale for one axis. The manager and MediaTouch
     *  speak surface px (== page CSS px by the layout
     *  contract), while MotionEvents are in view px, so
     *  touch injection converts by this factor. Factored out
     *  for the rig. */
    static float viewScale(int surfacePx, int layoutPx) {
        return surfacePx > 0 ? layoutPx / (float) surfacePx : 1.0f;
    }

    private final Context context;
    // BUILD 9.133: non-final -- syncEntry9133 adopts a
    // fresh entry (URL/whitelist/home) on a live surface.
    private volatile SLMediaEntry entry;
    private final int width;
    private final int height;
    /** BUILD 8.6-diag: the size the WebView is measured,
     *  laid out and attached at -- media size x display
     *  density (see layoutSize). The capture bitmaps stay at
     *  the media size (width x height). */
    private final int layoutWidth;
    private final int layoutHeight;
    /* BUILD 9.134: padded publish-canvas size. The
     * page (width x height) occupies the corner
     * sub-rectangle of the bottom-up publish bitmap
     * that an AutoFix face transform crops to
     * (MediaPolicy.paddedCanvasSize9134); the rest
     * stays transparent padding, exactly Firestorm's
     * POT texture. getWidth/getHeight stay the PAGE
     * size (touch/scroll/manager semantics). */
    private final int canvasWidth9134;
    private final int canvasHeight9134;
    /* BUILD 9.134 allocation: capture Canvas/Matrix
     * reused across captures (main thread only) under
     * gl_gc_reduction; OFF allocates per capture as
     * 9.133. */
    private Canvas captureCanvas9134;
    private android.graphics.Matrix captureMatrix9134;
    private final long captureIntervalMs;
    private final float displayDensity;
    private int captureMode = CAPTURE_MODE_DRAW;
    private VirtualDisplay virtualDisplay;
    private Presentation presentation;
    private ImageReader imageReader;
    private Bitmap virtualFrameBitmap;
    private boolean virtualImageSeen = false;
    private boolean virtualVariedFrameSeen = false;
    private int virtualTransparentStreak = 0;
    private long pageLoadedAtMs = 0L;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private WebView webView;
    private Bitmap[] buffers;
    private volatile int frontIndex = -1;
    private volatile int frameSeq = 0;
    private volatile boolean started = false;
    private volatile boolean playing = false;
    private volatile boolean pageLoaded = false;
    private volatile boolean loadError = false;
    private volatile boolean blocked = false;
    private volatile boolean destroyed = false;
    private volatile boolean muted = true;
    // BUILD 9.23: Master x Music slider volume for this
    // surface's media elements (see MediaSurface.setVolume).
    private volatile float volume = 1.0f;
    private volatile String currentUrl;

    /** BUILD 8.3-diag: the IME-host attachment failed in
     *  start(). Without a window-attached, media-sized
     *  surface the compositor produces nothing, so the
     *  surface must not publish captures; the first capture
     *  attempt raises the blocked state (reason=attach) and
     *  the face keeps its placeholder. */
    private volatile boolean attachFailed = false;

    /** BUILD 8.3-diag: the no-content gate over captured
     *  frames (black streak + uniform-any-colour streak). */
    private final NoContentGate frameGate = new NoContentGate();

    private boolean capturing = false;

    // Phase 2 (BUILD 8.1-diag): interaction state.
    private volatile NavigationListener navigationListener;
    private volatile String lastReportedUrl;
    private android.view.ViewGroup attachedHost;
    private boolean scrollActive = false;
    private long scrollDownTime = 0;
    private float scrollAnchorX = 0;
    private float scrollAnchorY = 0;
    private float scrollFingerX = 0;
    private float scrollFingerY = 0;

    /** The host the activity offers so a surface's WebView
     *  is window-attached at its media size (off-screen) --
     *  the compositor composites into it, and the system IME
     *  can reach a focused surface's form fields. Set by
     *  MediaSurfaceManager.setFocusHost. */
    private static volatile android.view.ViewGroup imeHost;

    public static void setImeHost(android.view.ViewGroup host) {
        imeHost = host;
    }

    private final Runnable captureTask = new Runnable() {
        @Override
        public void run() {
            if (destroyed || !capturing) {
                return;
            }
            captureFrame();
            long delay = isBlocked() ? BLOCKED_CAPTURE_MS : captureIntervalMs;
            mainHandler.postDelayed(this, delay);
        }
    };

    public WebViewMediaSurface(Context context, SLMediaEntry entry, int width, int height,
                               boolean parcel) {
        this.context = context.getApplicationContext();
        this.entry = entry;
        this.width = Math.max(16, width);
        this.height = Math.max(16, height);
        this.displayDensity =
                this.context.getResources().getDisplayMetrics().density;
        int[] layout = layoutSize(this.width, this.height,
                this.displayDensity);
        this.layoutWidth = layout[0];
        this.layoutHeight = layout[1];
        int[] canvas9134 = MediaPolicy.paddedCanvasSize9134(
                entry != null ? entry.widthPixels : 0,
                entry != null ? entry.heightPixels : 0,
                this.width, this.height);
        this.canvasWidth9134 = canvas9134[0];
        this.canvasHeight9134 = canvas9134[1];
        this.captureIntervalMs = parcel
                ? MediaPolicy.CAPTURE_INTERVAL_PARCEL_MS
                : MediaPolicy.CAPTURE_INTERVAL_MOAP_MS;
        this.currentUrl = entry != null ? entry.currentURL : "";
    }

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    public void start() {
        if (this.started || this.destroyed) {
            return;
        }
        this.started = true;
        this.playing = true;
        mainHandler.post(new Runnable() {
            @Override
            public void run() {
                if (destroyed) {
                    return;
                }
                try {
                    // BUILD 9.6-diag: attempt the private
                    // virtual-display arrangement first; any
                    // setup failure falls back to 9.4 draw.
                    captureMode = captureModeFor(true, true);
                    Context viewContext = context;
                    if (captureMode == CAPTURE_MODE_VIRTUAL) {
                        Context virtualContext = setupVirtualDisplay();
                        if (virtualContext == null) {
                            captureMode = CAPTURE_MODE_DRAW;
                        } else {
                            viewContext = virtualContext;
                        }
                    }
                    WebView view = new WebView(viewContext);
                    view.setLayerType(
                            captureLayerTypeForMode(captureMode), null);
                    WebSettings settings = view.getSettings();
                    settings.setJavaScriptEnabled(true);
                    settings.setDomStorageEnabled(true);
                    settings.setMediaPlaybackRequiresUserGesture(false);
                    // BUILD 8.6-diag (FAULT 2): the viewport
                    // modes stay OFF, decoupled from the
                    // entry's autoScale. The layout-size
                    // contract (layoutSize) is what makes the
                    // page lay out at the media size in CSS
                    // px. A wide viewport would hand the page
                    // a 980-CSS-px layout -- or, for a page
                    // with a device-width meta viewport, the
                    // density-shrunken one -- and overview
                    // mode would rescale the result back
                    // down; neither is the reference's fixed
                    // media-sized window. autoScale no longer
                    // gates anything here: in the reference it
                    // scales the surface to the face, which
                    // MediaPolicy's surface sizing already
                    // does. The layout algorithm is pinned to
                    // NORMAL so no font-boosting layout mode
                    // can reinterpret the page (CEF has none).
                    settings.setLoadWithOverviewMode(false);
                    settings.setUseWideViewPort(false);
                    settings.setLayoutAlgorithm(WebSettings.LayoutAlgorithm.NORMAL);
                    settings.setBuiltInZoomControls(false);
                    settings.setDisplayZoomControls(false);
                    settings.setAllowFileAccess(false);
                    settings.setAllowContentAccess(false);
                    view.setWebViewClient(new WebViewClient() {
                        @Override
                        public boolean shouldOverrideUrlLoading(WebView v,
                                android.webkit.WebResourceRequest request) {
                            return handleNavigationGate(request.getUrl().toString());
                        }

                        @Override
                        @SuppressWarnings("deprecation")
                        public boolean shouldOverrideUrlLoading(WebView v, String url) {
                            return handleNavigationGate(url);
                        }

                        @Override
                        public void onPageFinished(WebView v, String url) {
                            currentUrl = url;
                            pageLoaded = true;
                            pageLoadedAtMs = System.currentTimeMillis();
                            loadError = false;
                            frameGate.onPageLoaded();
                            applyMute();
                            startCapture();
                            NavigationListener listener = navigationListener;
                            if (listener != null && url != null
                                    && !url.equals(lastReportedUrl)) {
                                lastReportedUrl = url;
                                listener.onNavigated(url);
                            }
                        }

                        @Override
                        public void onReceivedError(WebView v, WebResourceRequest request,
                                                      WebResourceError error) {
                            if (request.isForMainFrame()) {
                                loadError = true;
                                pageLoaded = false;
                            }
                        }
                    });
                    int w = width;
                    int h = height;
                    // BUILD 8.6-diag: the view is measured and
                    // laid out at the LAYOUT size (media size
                    // x density), not the media size -- that
                    // is what gives the page a media-sized CSS
                    // layout. The capture buffers below stay
                    // at the media size.
                    int lw = layoutWidth;
                    int lh = layoutHeight;
                    view.measure(
                            View.MeasureSpec.makeMeasureSpec(lw, View.MeasureSpec.EXACTLY),
                            View.MeasureSpec.makeMeasureSpec(lh, View.MeasureSpec.EXACTLY));
                    view.layout(0, 0, lw, lh);
                    webView = view;
                    // Phase 2 attached the view to the IME host
                    // at 1x1 so form focus and the system IME
                    // could reach it. BUILD 8.3-diag
                    // (conviction SS1): the view now joins the
                    // host AT ITS MEDIA SIZE, translated
                    // outside the visible area -- the parent's
                    // layout pass then keeps it at media size
                    // and the Chromium compositor composites
                    // real content into it, which is what the
                    // capture draws. At 1x1 (or detached) the
                    // compositor never produced page content
                    // and every capture was the default white
                    // background. The view stays attached and
                    // focusable, so IME reach is preserved.
                    // BUILD 8.6-diag: "its size" here is now
                    // the LAYOUT size (media size x density);
                    // the parent's layout pass must keep the
                    // view at layout size for the page's CSS
                    // layout to stay at the media size.
                    if (captureMode == CAPTURE_MODE_VIRTUAL) {
                        if (!attachVirtualDisplay(view)) {
                            fallbackToDraw();
                        }
                    } else {
                        attachDrawHost(view);
                    }
                    /* BUILD 9.134: publish buffers are
                     * the padded canvas, not the page
                     * size; capture draws the page into
                     * its corner (transform below). */
                    buffers = new Bitmap[]{
                            Bitmap.createBitmap(canvasWidth9134,
                                    canvasHeight9134,
                                    Bitmap.Config.ARGB_8888),
                            Bitmap.createBitmap(canvasWidth9134,
                                    canvasHeight9134,
                                    Bitmap.Config.ARGB_8888)};
                    // BUILD 9.2-diag staging, extended by 9.4:
                    // the log proves the capture arrangement --
                    // draw mode, software layer, and NO window
                    // (window=none, host-translated, alpha 0.03).
                    String url = entry != null ? entry.currentURL : "";
                    if (url == null || url.isEmpty()) {
                        url = entry != null ? entry.homeURL : "";
                    }
                    if (url != null && !url.isEmpty()) {
                        view.loadUrl(url);
                    }
                } catch (Exception e) {
                    Debug.Warning(e);
                    loadError = true;
                }
            }
        });
    }

    /* BUILD 9.133 (webpage sync): adopt the fresh entry
     * and optionally navigate now. lastReportedUrl is set
     * to the target so onPageFinished does not report this
     * sim-driven navigation back as ObjectMediaNavigate.
     * A blocked/errored surface gets a fresh chance on the
     * new page: loadError clears here, the frame gate
     * resets in onPageFinished as usual. If start()'s
     * posted runnable has not run yet it reads the adopted
     * entry, so it loads the new URL directly. */
    @Override
    public void syncEntry9133(SLMediaEntry newEntry, boolean loadNow) {
        if (newEntry != null) {
            this.entry = newEntry;
        }
        String url = newEntry != null ? newEntry.currentURL : "";
        if (url == null || url.isEmpty()) {
            url = newEntry != null ? newEntry.homeURL : "";
        }
        if (url == null) {
            url = "";
        }
        this.currentUrl = url;
        this.lastReportedUrl = url;
        this.loadError = false;
        if (loadNow && this.started && !this.destroyed && !url.isEmpty()) {
            final String load = url;
            mainHandler.post(new Runnable() {
                @Override
                public void run() {
                    if (!destroyed && webView != null) {
                        webView.loadUrl(load);
                    }
                }
            });
        }
    }

    @Override
    public void play() {
        if (this.destroyed) {
            return;
        }
        if (!this.started) {
            start();
            return;
        }
        this.playing = true;
        mainHandler.post(new Runnable() {
            @Override
            public void run() {
                if (destroyed || webView == null) {
                    return;
                }
                if (captureMode == CAPTURE_MODE_VIRTUAL
                        && presentation != null
                        && !presentation.isShowing()) {
                    try {
                        presentation.show();
                    } catch (Exception e) {
                        Debug.Warning(e);
                        fallbackToDraw();
                    }
                }
                if (loadError) {
                    loadError = false;
                    String url = currentUrl;
                    if (url != null && !url.isEmpty()) {
                        webView.loadUrl(url);
                    }
                    return;
                }
                webView.onResume();
                startCapture();
            }
        });
    }

    @Override
    public void pause() {
        this.playing = false;
        mainHandler.post(new Runnable() {
            @Override
            public void run() {
                stopCapture();
                if (captureMode == CAPTURE_MODE_VIRTUAL
                        && presentation != null
                        && presentation.isShowing()) {
                    try {
                        presentation.dismiss();
                    } catch (Exception e) {
                        Debug.Warning(e);
                    }
                }
                if (!destroyed && webView != null) {
                    webView.onPause();
                }
            }
        });
    }

    @Override
    public void stop() {
        this.playing = false;
        this.started = false;
        mainHandler.post(new Runnable() {
            @Override
            public void run() {
                stopCapture();
                pageLoaded = false;
                frontIndex = -1;
                if (!destroyed && webView != null) {
                    webView.loadUrl("about:blank");
                }
            }
        });
    }

    @Override
    public void destroy() {
        this.destroyed = true;
        this.playing = false;
        mainHandler.post(new Runnable() {
            @Override
            public void run() {
                stopCapture();
                int modeBeforeDestroy = captureMode;
                teardownVirtualDisplay();
                if (webView != null) {
                    try {
                        if (attachedHost != null) {
                            attachedHost.removeView(webView);
                            attachedHost = null;
                        }
                        webView.destroy();
                    } catch (Exception e) {
                        Debug.Warning(e);
                    }
                    webView = null;
                }
                if (buffers != null) {
                    for (Bitmap b : buffers) {
                        if (b != null) {
                            b.recycle();
                        }
                    }
                    buffers = null;
                }
                frontIndex = -1;
                // BUILD 9.4-diag teardown staging: every end
                // path (Done/deselect focus loss leaves the
                // surface on its face; toggle-off, eviction,
                // unregister and stop-all destroy it) ends here
                // with the view detached from the host and --
                // by construction -- no window to remove.
                if (modeBeforeDestroy == CAPTURE_MODE_VIRTUAL) {
                } else {
                }
            }
        });
    }


    /* BUILD 9.6-diag: create the private virtual display,
     * ImageReader and Presentation. Returns the presentation
     * (display) context for the WebView, or null on any
     * failure after tearing the partial arrangement down. */
    private Context setupVirtualDisplay() {
        try {
            DisplayManager dm = (DisplayManager) context.getSystemService(
                    Context.DISPLAY_SERVICE);
            if (dm == null) {
                return null;
            }
            imageReader = ImageReader.newInstance(layoutWidth, layoutHeight,
                    PixelFormat.RGBA_8888, 2);
            virtualDisplay = dm.createVirtualDisplay(
                    "LumiyaMedia-" + System.identityHashCode(this),
                    layoutWidth, layoutHeight,
                    virtualDensityDpi(displayDensity),
                    imageReader.getSurface(), virtualDisplayFlags());
            if (virtualDisplay == null) {
                teardownVirtualDisplay();
                return null;
            }
            Display display = virtualDisplay.getDisplay();
            if (display == null) {
                teardownVirtualDisplay();
                return null;
            }
            presentation = new Presentation(context, display,
                    android.R.style.Theme_Translucent_NoTitleBar);
            return presentation.getContext();
        } catch (Exception e) {
            Debug.Warning(e);
            teardownVirtualDisplay();
            return null;
        }
    }

    private boolean attachVirtualDisplay(WebView view) {
        try {
            if (presentation == null) {
                return false;
            }
            Window window = presentation.getWindow();
            if (window != null) {
                window.setBackgroundDrawable(new ColorDrawable(0xFFFFFFFF));
                WindowManager.LayoutParams attrs = window.getAttributes();
                attrs.width = layoutWidth;
                attrs.height = layoutHeight;
                attrs.gravity = Gravity.TOP | Gravity.START;
                attrs.dimAmount = 0.0f;
                attrs.alpha = 1.0f;
                attrs.flags |= WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;
                window.setAttributes(attrs);
                window.addFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);
                window.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            }
            view.setAlpha(1.0f);
            view.setTranslationX(0.0f);
            view.setTranslationY(0.0f);
            view.setBackgroundColor(0xFFFFFFFF);
            presentation.setContentView(view,
                    new ViewGroup.LayoutParams(layoutWidth, layoutHeight));
            presentation.show();
            return presentation.isShowing();
        } catch (Exception e) {
            Debug.Warning(e);
            return false;
        }
    }

    private void attachDrawHost(WebView view) {
        ViewGroup host = imeHost;
        if (host == null) {
            return;
        }
        try {
            view.setTranslationX(attachOffset(layoutWidth));
            view.setTranslationY(attachOffset(layoutHeight));
            host.addView(view, attachLayoutParams(layoutWidth, layoutHeight));
            view.setAlpha(0.03f);
            attachedHost = host;
            attachFailed = false;
        } catch (Exception e) {
            attachFailed = true;
            Debug.Warning(e);
        }
    }

    private void teardownVirtualDisplay() {
        WebView view = webView;
        if (view != null && view.getParent() instanceof ViewGroup
                && view.getParent() != attachedHost) {
            try {
                ((ViewGroup) view.getParent()).removeView(view);
            } catch (Exception e) {
                Debug.Warning(e);
            }
        }
        if (presentation != null) {
            try {
                presentation.dismiss();
            } catch (Exception e) {
                Debug.Warning(e);
            }
            presentation = null;
        }
        if (virtualDisplay != null) {
            try {
                virtualDisplay.release();
            } catch (Exception e) {
                Debug.Warning(e);
            }
            virtualDisplay = null;
        }
        if (imageReader != null) {
            try {
                imageReader.close();
            } catch (Exception e) {
                Debug.Warning(e);
            }
            imageReader = null;
        }
        if (virtualFrameBitmap != null) {
            virtualFrameBitmap.recycle();
            virtualFrameBitmap = null;
        }
    }

    /* BUILD 9.6-diag: automatic fallback to the exact
     * 9.4 draw arrangement. The virtual arrangement is torn
     * down whole first; nothing physical-display remains. */
    private void fallbackToDraw() {
        if (captureMode != CAPTURE_MODE_VIRTUAL) {
            return;
        }
        teardownVirtualDisplay();
        captureMode = CAPTURE_MODE_DRAW;
        WebView view = webView;
        if (view != null) {
            view.setLayerType(View.LAYER_TYPE_SOFTWARE, null);
            attachDrawHost(view);
            if (attachedHost == null) {
                attachFailed = true;
            }
        }
    }

    /* BUILD 9.134: capture Canvas for target, reused
     * under gl_gc_reduction (main thread only, setBitmap
     * rebinds; transform reset by concat from identity
     * via setMatrix in captureTransform9134). */
    private Canvas captureCanvasFor9134(Bitmap target) {
        if (com.lumiyaviewer.lumiya.render.Perf9131
                .gcEnabled()) {
            if (this.captureCanvas9134 == null) {
                this.captureCanvas9134 = new Canvas();
            } else {
                com.lumiyaviewer.lumiya.render.Perf9134
                        .mediaCaptureReuse++;
            }
            this.captureCanvas9134.setBitmap(target);
            return this.captureCanvas9134;
        }
        return new Canvas(target);
    }

    /* BUILD 9.134: upload transform into the PAGE
     * corner of the padded canvas: page dims, not
     * target dims, so the page lands at bitmap
     * x[0,width], rows[0,height] (bottom-up) and the
     * padding stays transparent. Matrix reused under
     * the GC toggle. */
    private android.graphics.Matrix captureTransform9134() {
        if (com.lumiyaviewer.lumiya.render.Perf9131
                .gcEnabled()) {
            if (this.captureMatrix9134 == null) {
                this.captureMatrix9134 =
                        new android.graphics.Matrix();
            }
            android.graphics.Matrix m =
                    this.captureMatrix9134;
            m.setTranslate(0f, (float) this.height);
            m.preScale(this.width / (float) layoutWidth,
                    -(this.height / (float) layoutHeight));
            return m;
        }
        return uploadTransform(this.width, this.height,
                layoutWidth, layoutHeight);
    }

    private void captureFrameVirtual(WebView view, Bitmap[] bufs) {
        ImageReader reader = imageReader;
        if (reader == null) {
            fallbackToDraw();
            return;
        }
        Image image = null;
        try {
            image = reader.acquireLatestImage();
        } catch (Exception e) {
            Debug.Warning(e);
            fallbackToDraw();
            return;
        }
        if (image == null) {
            long elapsed = pageLoadedAtMs > 0L
                    ? System.currentTimeMillis() - pageLoadedAtMs : 0L;
            if (shouldFallbackVirtual(virtualImageSeen, elapsed,
                    virtualTransparentStreak)) {
                fallbackToDraw();
            }
            return;
        }
        virtualImageSeen = true;
        int back = this.frontIndex == 0 ? 1 : 0;
        Bitmap target = bufs[back];
        try {
            Image.Plane[] planes = image.getPlanes();
            if (planes == null || planes.length == 0
                    || image.getWidth() != layoutWidth
                    || image.getHeight() != layoutHeight) {
                fallbackToDraw();
                return;
            }
            Image.Plane plane = planes[0];
            int pw = paddedWidth(layoutWidth, plane.getRowStride(),
                    plane.getPixelStride());
            if (virtualFrameBitmap == null
                    || virtualFrameBitmap.getWidth() != pw
                    || virtualFrameBitmap.getHeight() != layoutHeight) {
                if (virtualFrameBitmap != null) {
                    virtualFrameBitmap.recycle();
                }
                virtualFrameBitmap = Bitmap.createBitmap(pw, layoutHeight,
                        Bitmap.Config.ARGB_8888);
            }
            java.nio.ByteBuffer buffer = plane.getBuffer();
            buffer.rewind();
            virtualFrameBitmap.copyPixelsFromBuffer(buffer);
            target.eraseColor(0);
            Canvas canvas = captureCanvasFor9134(target);
            canvas.setMatrix(captureTransform9134());
            canvas.drawBitmap(virtualFrameBitmap, 0.0f, 0.0f, null);
        } catch (Exception e) {
            Debug.Warning(e);
            fallbackToDraw();
            return;
        } finally {
            try {
                image.close();
            } catch (Exception ignored) {
            }
        }
        if (isTransparentSample9134(target, this.width,
                this.height)) {
            virtualTransparentStreak++;
            if (shouldFallbackVirtual(virtualImageSeen, 0L,
                    virtualTransparentStreak)) {
                fallbackToDraw();
            }
            return;
        }
        virtualTransparentStreak = 0;
        if (!isAllBlack9134(target, this.width, this.height)
                && uniformSample9134(target, this.width,
                        this.height) == null) {
            virtualVariedFrameSeen = true;
        }
        publishFrame(target, back);
    }

    static boolean isTransparentSample(Bitmap bitmap) {
        return isTransparentSample9134(bitmap,
                bitmap.getWidth(), bitmap.getHeight());
    }

    /* BUILD 9.134: bounded to the page corner;
     * padding is transparent by construction and
     * must not read as a transparent capture. */
    static boolean isTransparentSample9134(Bitmap bitmap,
            int boundW, int boundH) {
        int w = Math.min(bitmap.getWidth(),
                Math.max(1, boundW));
        int h = Math.min(bitmap.getHeight(),
                Math.max(1, boundH));
        int stepX = Math.max(1, w / 32);
        int stepY = Math.max(1, h / 32);
        for (int y = stepY / 2; y < h; y += stepY) {
            for (int x = stepX / 2; x < w; x += stepX) {
                if ((bitmap.getPixel(x, y) >>> 24) != 0) {
                    return false;
                }
            }
        }
        return true;
    }

    private void startCapture() {
        if (this.capturing || this.destroyed || !this.playing) {
            return;
        }
        this.capturing = true;
        mainHandler.removeCallbacks(captureTask);
        mainHandler.post(captureTask);
    }

    private void stopCapture() {
        this.capturing = false;
        mainHandler.removeCallbacks(captureTask);
    }

    /** Main thread only. Captures one frame into the back
     *  buffer by the surface's mode, runs the no-content
     *  checks, then publishes the frame if the gate allows. */
    private void captureFrame() {
        WebView view = this.webView;
        Bitmap[] bufs = this.buffers;
        if (view == null || bufs == null || !this.pageLoaded) {
            return;
        }
        if (this.captureMode != CAPTURE_MODE_VIRTUAL
                && this.attachFailed) {
            // No window-attached, media-sized surface: the
            // compositor has nothing to composite, so captures
            // would be the default white background forever.
            // Publish nothing; raise the blocked state once
            // (the face keeps its placeholder) and say so in
            // the log.
            if (!this.blocked) {
                this.blocked = true;
            }
            return;
        }
        if (this.captureMode == CAPTURE_MODE_VIRTUAL) {
            captureFrameVirtual(view, bufs);
        } else {
            captureFrameDraw(view, bufs);
        }
    }

    /** BUILD 9.3-diag: the draw capture (the 8.3-9.2 path,
     *  restored whole by 9.4): draw the view into the back buffer under
     *  the upload transform, then the shared gate/publish. */
    private void captureFrameDraw(WebView view, Bitmap[] bufs) {
        int back = this.frontIndex == 0 ? 1 : 0;
        Bitmap target = bufs[back];
        try {
            // BUILD 8.3-diag hygiene: erase the target first,
            // so a partial draw cannot leave stale content in
            // the reused double buffers.
            target.eraseColor(0);
            Canvas canvas = captureCanvasFor9134(target);
            // BUILD 8.4-diag (orientation fix): flip the
            // captured frame vertically into the publish
            // buffer, so the publish bitmap follows the
            // regular texture path's buffer convention --
            // row 0 = the image's BOTTOM row. The regular
            // path's OpenJPEG buffer is bottom-up (proven by
            // UploadImageAsyncTask, which writes Android
            // bitmap row y to encoder row (height-1)-y) and
            // is uploaded verbatim by SetAsTexture, so GL
            // row 0 (v=0, the face's bottom under the TE
            // texture matrix both paths share) holds the
            // image's bottom row. A WebView capture bitmap
            // is top-down (row 0 = page top); uploaded via
            // GLUtils.texImage2D exactly as the static
            // bitmap path uploads, its top row landed at
            // v=0 and the page rendered upside down on the
            // face (8.3 device screenshot: a pure vertical
            // flip -- flipping the screenshot top-to-bottom
            // makes the page text read perfectly). Flipping
            // at capture makes the media buffer bottom-up
            // like the regular path's, so media and
            // placeholder can never disagree again. The
            // touch mapping (MediaTouch: page y = (1-v)*h)
            // was already written for this orientation.
            // BUILD 8.6-diag: the flip is now composed with
            // the layout->bitmap scale (uploadTransform): the
            // view draws at layout size, the publish bitmap
            // stays at media size.
            canvas.setMatrix(captureTransform9134());
            view.draw(canvas);
        } catch (Exception e) {
            Debug.Warning(e);
            return;
        }
        publishFrame(target, back);
    }

    /** The shared capture tail (both modes): run the
     *  no-content gate over the back buffer and publish it
     *  as the front frame when the gate allows. */
    private void publishFrame(Bitmap target, int back) {
        /* BUILD 9.134: no-content sampling is bounded
         * to the page corner; transparent padding must
         * not make a uniform page look varied (or a
         * varied page uniform). */
        int verdict = this.frameGate.onFrame(
                isAllBlack9134(target, this.width, this.height),
                uniformSample9134(target, this.width,
                        this.height) != null);
        if (verdict != NoContentGate.PUBLISH) {
            // No-content frames never publish: the face keeps
            // whatever it last had (placeholder or a good
            // frame), never a black or blank-white frame.
            return;
        }
        this.frontIndex = back;
        this.frameSeq++;
    }

    /** BUILD 8.4-diag: the capture-time vertical flip (see
     *  captureFrame): the matrix the capture canvas is
     *  pre-concatenated with, so a top-down view draw lands
     *  bottom-up in the target bitmap -- publish-buffer
     *  row r receives page row (height-1-r), the regular
     *  texture path's buffer convention. Returned as a
     *  Matrix (rather than applied to a Canvas here) so
     *  the rig can grade the exact transform the capture
     *  path applies: Robolectric's shadow canvas neither
     *  rasterizes transforms nor reports them back.
     *  BUILD 8.6-diag: kept as the density-1 case of
     *  uploadTransform, which captureFrame now calls. */
    public static android.graphics.Matrix uploadFlipMatrix(int height) {
        return uploadTransform(1, height, 1, height);
    }

    /** BUILD 8.6-diag: the capture transform generalised
     *  over the layout size: a view point (x, y) in layout
     *  px lands at (x * width/layoutWidth,
     *  height - y * height/layoutHeight) in the publish
     *  bitmap -- the 8.4 vertical flip composed with the
     *  scale that maps the density-sized layout back onto
     *  the media-sized bitmap. At density 1 the layout size
     *  equals the media size and this is exactly
     *  uploadFlipMatrix. NB: preScale, not postScale --
     *  Android's post* matrix ops compose on the other side
     *  (the new transform applies BEFORE the existing one to
     *  points), which would negate the translation as well
     *  and push the flipped image a full height out of the
     *  bitmap. The wanted point map is scale first, then
     *  translate -- M = T * S, i.e. setTranslate + preScale.
     *  (The 8.4 rig's first run caught exactly this: with
     *  postScale, page row 0 mapped to publish row
     *  -height-1.) */
    public static android.graphics.Matrix uploadTransform(int width, int height,
                                                          int layoutWidth, int layoutHeight) {
        android.graphics.Matrix m = new android.graphics.Matrix();
        m.setTranslate(0f, (float) height);
        m.preScale(width / (float) layoutWidth, -(height / (float) layoutHeight));
        return m;
    }

    /** Cheap all-black sample: a strided grid over the frame.
     *  Transparent (never-painted) pixels count as black --
     *  an unpainted capture is not content. */
    public static boolean isAllBlack(Bitmap bitmap) {
        return isAllBlack9134(bitmap, bitmap.getWidth(),
                bitmap.getHeight());
    }

    /* BUILD 9.134: isAllBlack bounded to the page
     * corner [0,boundW]x[0,boundH] of a padded
     * publish bitmap. */
    public static boolean isAllBlack9134(Bitmap bitmap,
            int boundW, int boundH) {
        int w = Math.min(bitmap.getWidth(),
                Math.max(1, boundW));
        int h = Math.min(bitmap.getHeight(),
                Math.max(1, boundH));
        int stepX = Math.max(1, w / 32);
        int stepY = Math.max(1, h / 32);
        for (int y = stepY / 2; y < h; y += stepY) {
            for (int x = stepX / 2; x < w; x += stepX) {
                int pixel = bitmap.getPixel(x, y);
                if ((pixel & 0x00FFFFFF) != 0 && (pixel >>> 24) != 0) {
                    return false;
                }
            }
        }
        return true;
    }

    /** BUILD 8.3-diag: the uniform-frame sample, over the
     *  same strided grid as isAllBlack -- the one sampled
     *  colour when every sampled pixel is identical (any
     *  colour, white included), else null. The two checks
     *  are complementary: a frame can be all-black without
     *  being uniform (transparent mixed with opaque black),
     *  and a uniform frame of any single colour -- the
     *  never-composited white background above all -- is not
     *  content even though the black check reads it as such. */
    public static Integer uniformSample(Bitmap bitmap) {
        return uniformSample9134(bitmap, bitmap.getWidth(),
                bitmap.getHeight());
    }

    /* BUILD 9.134: uniformSample bounded to the page
     * corner (see isAllBlack9134). */
    public static Integer uniformSample9134(Bitmap bitmap,
            int boundW, int boundH) {
        int w = Math.min(bitmap.getWidth(),
                Math.max(1, boundW));
        int h = Math.min(bitmap.getHeight(),
                Math.max(1, boundH));
        int stepX = Math.max(1, w / 32);
        int stepY = Math.max(1, h / 32);
        int first = 0;
        boolean seen = false;
        for (int y = stepY / 2; y < h; y += stepY) {
            for (int x = stepX / 2; x < w; x += stepX) {
                int pixel = bitmap.getPixel(x, y);
                if (!seen) {
                    first = pixel;
                    seen = true;
                } else if (pixel != first) {
                    return null;
                }
            }
        }
        return seen ? Integer.valueOf(first) : null;
    }

    /**
     * BUILD 8.3-diag: the no-content gate over captured
     * frames -- conviction SS1's backstop, beside the 8.0
     * all-black guard it generalises. Two streaks feed one
     * blocked state:
     *
     *  - all-black frames: the DRM/EME case the 8.0 guard was
     *    built for (transparent counts as black there, so a
     *    black frame need not be a single colour);
     *  - uniform frames of ANY colour: the convicted case --
     *    a never-composited WebView captures as its default
     *    white background, which the black check alone reads
     *    as content.
     *
     * Three consecutive post-load frames of either kind block
     * the surface: nothing further publishes, capture drops
     * to the blocked cadence (via isBlocked), and the face
     * keeps its placeholder. A varied, non-black frame clears
     * the block, so a surface whose page navigates to real
     * content recovers on its own. A single uniform frame
     * between content frames never trips the gate (uniform
     * captures are expected transiently before the first
     * composite). Pure state machine over frame
     * classifications -- the rig drives it directly.
     */
    public static final class NoContentGate {
        public static final int PUBLISH = 0;
        public static final int SUPPRESS = 1;
        public static final int BLOCKED_NOW = 2;
        public static final int STREAK_LIMIT = 3;

        private int blackStreak = 0;
        private int uniformStreak = 0;
        private boolean blocked = false;
        private String blockedReason = null;

        /** Feed one captured frame's classification; returns
         *  PUBLISH, SUPPRESS, or BLOCKED_NOW (the frame that
         *  tripped the gate -- also suppressed, and the one
         *  the caller logs). */
        public int onFrame(boolean allBlack, boolean uniform) {
            this.blackStreak = allBlack ? this.blackStreak + 1 : 0;
            this.uniformStreak = uniform ? this.uniformStreak + 1 : 0;
            if (this.blocked) {
                if (!allBlack && !uniform) {
                    this.blocked = false;
                    this.blockedReason = null;
                    this.blackStreak = 0;
                    this.uniformStreak = 0;
                    return PUBLISH;
                }
                return SUPPRESS;
            }
            if (this.blackStreak >= STREAK_LIMIT
                    || this.uniformStreak >= STREAK_LIMIT) {
                this.blocked = true;
                this.blockedReason = this.blackStreak >= STREAK_LIMIT
                        ? "black" : "uniform";
                return BLOCKED_NOW;
            }
            return PUBLISH;
        }

        /** A page finished loading: the streaks restart (the
         *  blocked state itself persists until a varied,
         *  non-black frame arrives -- the 8.0 semantics). */
        public void onPageLoaded() {
            this.blackStreak = 0;
            this.uniformStreak = 0;
        }

        public boolean isBlocked() {
            return this.blocked;
        }

        public String blockedReason() {
            return this.blockedReason;
        }
    }

    private void applyMute() {
        WebView view = this.webView;
        if (view == null) {
            return;
        }
        // BUILD 9.23: volume rides the same sweep as mute, so
        // page loads and slider moves both land on every
        // media element. Locale.US: a comma decimal separator
        // would break the script.
        String js = "javascript:(function(){try{var es=document.querySelectorAll('video,audio');"
                + "for(var i=0;i<es.length;i++){es[i].muted=" + (this.muted ? "true" : "false")
                + ";es[i].volume=" + String.format(Locale.US, "%.3f", this.volume)
                + ";}}catch(e){}})()";
        try {
            view.evaluateJavascript(js.substring("javascript:".length()), null);
        } catch (Exception e) {
            Debug.Warning(e);
        }
    }

    @Override
    public boolean isStarted() {
        return this.started;
    }

    @Override
    public boolean isPlaying() {
        return this.playing && this.started;
    }

    @Override
    public boolean hasFrame() {
        return this.frontIndex >= 0 && !this.loadError;
    }

    @Override
    public boolean isBlocked() {
        // `blocked` is the attach-failure state; the frame
        // gate owns the black/uniform state. Either one holds
        // the face at its placeholder.
        return this.blocked || this.frameGate.isBlocked();
    }

    /** BUILD 8.3-diag rig surface: whether the IME-host
     *  attachment failed in start(). */
    boolean attachFailed() {
        return this.attachFailed;
    }

    @Override
    public Bitmap latestFrame() {
        Bitmap[] bufs = this.buffers;
        int idx = this.frontIndex;
        if (bufs == null || idx < 0) {
            return null;
        }
        return bufs[idx];
    }

    @Override
    public int frameSeq() {
        return this.frameSeq;
    }

    @Override
    public int getWidth() {
        return this.width;
    }

    @Override
    public int getHeight() {
        return this.height;
    }

    @Override
    public int getCanvasWidth9134() {
        return this.canvasWidth9134;
    }

    @Override
    public int getCanvasHeight9134() {
        return this.canvasHeight9134;
    }

    @Override
    public int getLayoutWidth9134() {
        return this.layoutWidth;
    }

    @Override
    public int getLayoutHeight9134() {
        return this.layoutHeight;
    }

    @Override
    public float getDensity9134() {
        return this.displayDensity;
    }

    @Override
    public String getCaptureMode9134() {
        return this.captureMode == CAPTURE_MODE_VIRTUAL
                ? "virtual" : "draw";
    }

    @Override
    public void setMuted(boolean muted) {
        if (this.muted == muted) {
            return;
        }
        this.muted = muted;
        mainHandler.post(new Runnable() {
            @Override
            public void run() {
                if (!destroyed) {
                    applyMute();
                }
            }
        });
    }

    @Override
    public boolean isMuted() {
        return this.muted;
    }

    @Override
    public void setVolume(float volume) {
        float clamped = Math.max(0.0f, Math.min(1.0f, volume));
        if (this.volume == clamped) {
            return;
        }
        this.volume = clamped;
        mainHandler.post(new Runnable() {
            @Override
            public void run() {
                if (!destroyed) {
                    applyMute();
                }
            }
        });
    }

    @Override
    public String getCurrentUrl() {
        return this.currentUrl;
    }

    /** Phase 2 seam: the underlying WebView, for focus,
     *  touch injection and the controls overlay. Main-thread
     *  confined like everything else here. */
    public WebView getWebView() {
        return this.webView;
    }

    public SLMediaEntry getEntry() {
        return this.entry;
    }

    // ---------------------------------------------------------------
    // Phase 2 interaction (BUILD 8.1-diag)
    // ---------------------------------------------------------------

    /**
     * The whitelist gate for in-surface navigation (the
     * reference's behaviour: a navigation the whitelist
     * rejects leaves the surface and opens in the external
     * browser instead). Returns true when the WebView must
     * NOT load the URL itself.
     */
    private boolean handleNavigationGate(String url) {
        if (url == null || url.isEmpty()) {
            return false;
        }
        if (url.startsWith("about:") || url.startsWith("javascript:")
                || url.startsWith("data:")) {
            return false;
        }
        if (MediaPolicy.mayLoadInSurface(this.entry, url)) {
            return false;
        }
        try {
            android.content.Intent intent = new android.content.Intent(
                    android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url));
            intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK);
            this.context.startActivity(intent);
        } catch (Exception e) {
            Debug.Warning(e);
        }
        return true;
    }

    @Override
    public void setNavigationListener(NavigationListener listener) {
        this.navigationListener = listener;
    }

    private void postToWebView(final java.util.function.Consumer<WebView> action) {
        mainHandler.post(new Runnable() {
            @Override
            public void run() {
                WebView view = webView;
                if (view != null && !destroyed) {
                    action.accept(view);
                }
            }
        });
    }

    /* BUILD 9.0-diag (media interaction fix): the press
     * duration of an injected click, in ms. The DOWN and UP
     * carry timestamps this far apart AND are dispatched
     * this far apart in real time, so the pair reads as a
     * genuine short press to Chromium's gesture recogniser.
     * The pre-9.0 code stamped the UP +60 ms but dispatched
     * both events back-to-back in the same main-thread turn,
     * with default pointer properties (tool type UNKNOWN,
     * pressure 0) -- a shape no real finger produces. */
    static final long TAP_PRESS_MS = 60L;

    /** BUILD 9.0-diag: the DOWN/UP pair for one injected
     *  click at a VIEW-pixel point, built with explicit
     *  finger pointer properties (tool type FINGER,
     *  pressure/size 1.0, touchscreen source). Factored
     *  static so the rig can grade the event shape without
     *  a WebView. */
    static android.view.MotionEvent[] buildTapEvents(float viewX, float viewY, long downTime) {
        android.view.MotionEvent.PointerProperties[] props =
                new android.view.MotionEvent.PointerProperties[1];
        android.view.MotionEvent.PointerProperties prop =
                new android.view.MotionEvent.PointerProperties();
        prop.id = 0;
        prop.toolType = android.view.MotionEvent.TOOL_TYPE_FINGER;
        props[0] = prop;
        android.view.MotionEvent.PointerCoords[] coords =
                new android.view.MotionEvent.PointerCoords[1];
        android.view.MotionEvent.PointerCoords coord =
                new android.view.MotionEvent.PointerCoords();
        coord.x = viewX;
        coord.y = viewY;
        coord.pressure = 1.0f;
        coord.size = 1.0f;
        coords[0] = coord;
        android.view.MotionEvent down = android.view.MotionEvent.obtain(
                downTime, downTime, android.view.MotionEvent.ACTION_DOWN,
                1, props, coords, 0, 0, 1.0f, 1.0f, 0, 0,
                android.view.InputDevice.SOURCE_TOUCHSCREEN, 0);
        android.view.MotionEvent up = android.view.MotionEvent.obtain(
                downTime, downTime + TAP_PRESS_MS, android.view.MotionEvent.ACTION_UP,
                1, props, coords, 0, 0, 1.0f, 1.0f, 0, 0,
                android.view.InputDevice.SOURCE_TOUCHSCREEN, 0);
        return new android.view.MotionEvent[]{down, up};
    }

    @Override
    public void dispatchTap(final int pixelX, final int pixelY) {
        // BUILD 8.6-diag: callers speak surface px (== page
        // CSS px by the layout contract); MotionEvents are in
        // view px, and the view is laid out at layout size --
        // convert at injection. At density 1 the scales are 1
        // and this is the pre-8.6 behaviour exactly.
        final float viewX = pixelX * viewScale(width, layoutWidth);
        final float viewY = pixelY * viewScale(height, layoutHeight);
        postToWebView(new java.util.function.Consumer<WebView>() {
            @Override
            public void accept(WebView view) {
                // BUILD 9.0-diag (media interaction fix):
                // re-assert view focus at tap time, before
                // the click lands. setFocused(true) asked
                // for focus once, at focus time; anything
                // since (an overlay press, a panel) may have
                // taken it, and a WebView without view focus
                // holds no input connection -- a click into
                // a text field then raises no keyboard. The
                // staged line records the state the tap
                // found, so the next device log shows
                // whether focus had been lost.
                boolean hadFocus = view.hasFocus();
                if (!hadFocus) {
                    view.requestFocus();
                }
                long now = android.os.SystemClock.uptimeMillis();
                final android.view.MotionEvent[] events = buildTapEvents(viewX, viewY, now);
                view.dispatchTouchEvent(events[0]);
                events[0].recycle();
                // The UP follows after a real press interval
                // (its timestamp matches -- see TAP_PRESS_MS).
                // If the surface dies inside the interval the
                // UP is dropped, never sent to a dead view.
                mainHandler.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        WebView live = webView;
                        if (live != null && !destroyed) {
                            live.dispatchTouchEvent(events[1]);
                        }
                        events[1].recycle();
                    }
                }, TAP_PRESS_MS);
            }
        });
    }

    @Override
    public void dispatchScrollDelta(final float dxPx, final float dyPx,
                                    final int anchorXPx, final int anchorYPx) {
        // BUILD 8.6-diag: deltas and anchor arrive in surface
        // px (the manager scales screen drags into surface
        // px); the gesture state below lives in view px, so
        // convert all of it at injection, as in dispatchTap.
        final float viewDx = dxPx * viewScale(width, layoutWidth);
        final float viewDy = dyPx * viewScale(height, layoutHeight);
        final float viewAnchorX = anchorXPx * viewScale(width, layoutWidth);
        final float viewAnchorY = anchorYPx * viewScale(height, layoutHeight);
        postToWebView(new java.util.function.Consumer<WebView>() {
            @Override
            public void accept(WebView view) {
                long now = android.os.SystemClock.uptimeMillis();
                if (!scrollActive) {
                    scrollActive = true;
                    scrollDownTime = now;
                    scrollAnchorX = viewAnchorX;
                    scrollAnchorY = viewAnchorY;
                    scrollFingerX = viewAnchorX;
                    scrollFingerY = viewAnchorY;
                    dispatchScrollEvent(view, android.view.MotionEvent.ACTION_DOWN,
                            scrollFingerX, scrollFingerY, now);
                }
                // GestureDetector distances are (previous -
                // current) finger positions: the finger point
                // moves opposite to the distance.
                scrollFingerX -= viewDx;
                scrollFingerY -= viewDy;
                dispatchScrollEvent(view, android.view.MotionEvent.ACTION_MOVE,
                        scrollFingerX, scrollFingerY, now);
            }
        });
    }

    @Override
    public void dispatchScrollEnd() {
        postToWebView(new java.util.function.Consumer<WebView>() {
            @Override
            public void accept(WebView view) {
                if (scrollActive) {
                    scrollActive = false;
                    dispatchScrollEvent(view, android.view.MotionEvent.ACTION_UP,
                            scrollFingerX, scrollFingerY,
                            android.os.SystemClock.uptimeMillis());
                }
            }
        });
    }

    private void dispatchScrollEvent(WebView view, int action, float x, float y, long when) {
        android.view.MotionEvent event = android.view.MotionEvent.obtain(
                scrollDownTime, when, action, x, y, 0);
        view.dispatchTouchEvent(event);
        event.recycle();
    }

    @Override
    public void goBack() {
        postToWebView(new java.util.function.Consumer<WebView>() {
            @Override
            public void accept(WebView view) {
                if (view.canGoBack()) {
                    view.goBack();
                }
            }
        });
    }

    @Override
    public void goForward() {
        postToWebView(new java.util.function.Consumer<WebView>() {
            @Override
            public void accept(WebView view) {
                if (view.canGoForward()) {
                    view.goForward();
                }
            }
        });
    }

    @Override
    public boolean canGoBack() {
        WebView view = this.webView;
        return view != null && view.canGoBack();
    }

    @Override
    public boolean canGoForward() {
        WebView view = this.webView;
        return view != null && view.canGoForward();
    }

    @Override
    public void goHome() {
        postToWebView(new java.util.function.Consumer<WebView>() {
            @Override
            public void accept(WebView view) {
                String home = entry != null ? entry.homeURL : "";
                if (home != null && !home.isEmpty()) {
                    view.loadUrl(home);
                }
            }
        });
    }

    @Override
    public void reload() {
        postToWebView(new java.util.function.Consumer<WebView>() {
            @Override
            public void accept(WebView view) {
                view.reload();
            }
        });
    }

    @Override
    public void stopLoading() {
        postToWebView(new java.util.function.Consumer<WebView>() {
            @Override
            public void accept(WebView view) {
                view.stopLoading();
            }
        });
    }

    @Override
    public void zoomIn() {
        postToWebView(new java.util.function.Consumer<WebView>() {
            @Override
            public void accept(WebView view) {
                view.zoomIn();
            }
        });
    }

    /* BUILD 9.1-diag (floating media keyboard): dispatch
     * one panel key into the WebView as a KeyEvent DOWN/UP
     * pair (MediaKeyboard) -- the hardware-keyboard path,
     * chosen because the system IME never appeared on
     * device for this surface's off-screen, app-context
     * WebView despite proven view focus (9.0 log: clicktap
     * focus=y). Focus is re-asserted first, exactly as
     * dispatchTap does: without view focus the key events
     * have no target. */
    @Override
    public void dispatchKeyboardKey(final int keyCode, final int metaState) {
        postToWebView(new java.util.function.Consumer<WebView>() {
            @Override
            public void accept(WebView view) {
                if (!view.hasFocus()) {
                    view.requestFocus();
                }
                MediaKeyboard.dispatchToView(view, keyCode, metaState);
            }
        });
    }

    @Override
    public void setFocused(final boolean focused) {
        postToWebView(new java.util.function.Consumer<WebView>() {
            @Override
            public void accept(WebView view) {
                if (focused) {
                    view.setFocusable(true);
                    view.setFocusableInTouchMode(true);
                    view.requestFocus();
                } else {
                    view.clearFocus();
                    // BUILD 9.0-diag (media interaction fix):
                    // focus loss also drops the soft keyboard
                    // the page raised -- clearFocus alone can
                    // leave the IME standing over the 3D view
                    // after media focus is released.
                    try {
                        android.view.inputmethod.InputMethodManager imm =
                                (android.view.inputmethod.InputMethodManager)
                                        view.getContext().getSystemService(
                                                Context.INPUT_METHOD_SERVICE);
                        if (imm != null && view.getWindowToken() != null) {
                            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
                        }
                    } catch (Exception ignored) {
                    }
                }
            }
        });
    }
}
