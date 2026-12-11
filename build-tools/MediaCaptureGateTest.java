import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import android.content.Context;
import android.graphics.Bitmap;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import com.lumiyaviewer.lumiya.media.WebViewMediaSurface;
import com.lumiyaviewer.lumiya.slproto.prims.SLMediaEntry;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

/**
 * BUILD 8.3-diag rig proof for the media playback fix
 * (web-media-parity-study.md, "Playback conviction (8.1
 * device report)"):
 *
 *  - The NoContentGate: uniform frames of ANY colour trip
 *    the blocked state after 3 consecutive post-load
 *    captures (the 8.0 all-black guard was structurally
 *    blind to the never-composited white capture); black
 *    still trips as before; varied content publishes; a
 *    single uniform frame between content frames does not
 *    trip; a varied frame clears the block (recovery).
 *  - The frame classifiers on real bitmaps: uniform white /
 *    uniform black / uniform colour are uniform; a
 *    transparent+black mix is all-black but NOT uniform;
 *    varied content is neither.
 *  - The attach seam: the surface view joins the IME host
 *    with LayoutParams carrying the media width/height and
 *    an off-screen translation of at least its own size;
 *    when attachment fails the surface publishes nothing
 *    and raises the blocked state.
 *  - BUILD 8.6-diag: the page-zoom parity geometry -- the
 *    layout size is the media size x density, the capture
 *    transform maps the layout back onto the media-sized
 *    bitmap with the 8.4 flip composed in, and the touch
 *    chain (UV -> surface px -> view px -> CSS px) composes
 *    to identity at the face across densities; at density 3
 *    the surface attaches at the layout size while its own
 *    size stays the media size.
 *
 * WebView compositing itself is device-graded, not
 * rig-graded: the rig proves the gate, the classifiers and
 * the attach geometry/failure contract; only Nessa's run
 * proves Chromium composites into the attached view.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class MediaCaptureGateTest {

    // ---------- reflection helpers (the tree's rig idiom) ----------

    static Object getField(Object target, Class<?> cls, String name) throws Exception {
        Field f = cls.getDeclaredField(name);
        f.setAccessible(true);
        return f.get(target);
    }

    static void setField(Object target, Class<?> cls, String name, Object value) throws Exception {
        Field f = cls.getDeclaredField(name);
        f.setAccessible(true);
        f.set(target, value);
    }

    static void idleMain() {
        Shadows.shadowOf(Looper.getMainLooper()).idle();
    }

    @After
    public void resetHost() {
        WebViewMediaSurface.setImeHost(null);
    }

    // ---------- the gate ----------

    @Test
    public void uniformWhiteTripsAfterThree() {
        WebViewMediaSurface.NoContentGate gate = new WebViewMediaSurface.NoContentGate();
        // Uniform white is NOT all-black: the 8.0 guard alone
        // published these forever.
        assertEquals(WebViewMediaSurface.NoContentGate.PUBLISH, gate.onFrame(false, true));
        assertEquals(WebViewMediaSurface.NoContentGate.PUBLISH, gate.onFrame(false, true));
        assertFalse(gate.isBlocked());
        assertEquals(WebViewMediaSurface.NoContentGate.BLOCKED_NOW, gate.onFrame(false, true));
        assertTrue(gate.isBlocked());
        assertEquals("uniform", gate.blockedReason());
        // While blocked, further uniform frames are suppressed.
        assertEquals(WebViewMediaSurface.NoContentGate.SUPPRESS, gate.onFrame(false, true));
    }

    @Test
    public void uniformColourTripsAfterThree() {
        WebViewMediaSurface.NoContentGate gate = new WebViewMediaSurface.NoContentGate();
        // Any single colour (here: a solid page colour, fed as
        // uniform + not black) behaves exactly like white.
        gate.onFrame(false, true);
        gate.onFrame(false, true);
        assertEquals(WebViewMediaSurface.NoContentGate.BLOCKED_NOW, gate.onFrame(false, true));
        assertEquals("uniform", gate.blockedReason());
    }

    @Test
    public void blackStillTripsAsBefore() {
        WebViewMediaSurface.NoContentGate gate = new WebViewMediaSurface.NoContentGate();
        // Opaque black is uniform too; the black streak is
        // the one named (black is the special case).
        assertEquals(WebViewMediaSurface.NoContentGate.PUBLISH, gate.onFrame(true, true));
        assertEquals(WebViewMediaSurface.NoContentGate.PUBLISH, gate.onFrame(true, true));
        assertEquals(WebViewMediaSurface.NoContentGate.BLOCKED_NOW, gate.onFrame(true, true));
        assertEquals("black", gate.blockedReason());
        // Mixed transparent/black frames are all-black but
        // not uniform; they trip on the black streak alone.
        WebViewMediaSurface.NoContentGate gate2 = new WebViewMediaSurface.NoContentGate();
        gate2.onFrame(true, false);
        gate2.onFrame(true, false);
        assertEquals(WebViewMediaSurface.NoContentGate.BLOCKED_NOW, gate2.onFrame(true, false));
        assertEquals("black", gate2.blockedReason());
    }

    @Test
    public void variedContentPublishesAndSingleUniformDoesNotTrip() {
        WebViewMediaSurface.NoContentGate gate = new WebViewMediaSurface.NoContentGate();
        for (int i = 0; i < 5; i++) {
            assertEquals(WebViewMediaSurface.NoContentGate.PUBLISH, gate.onFrame(false, false));
        }
        // One uniform frame between content frames (the
        // transient pre-composite capture): no trip.
        assertEquals(WebViewMediaSurface.NoContentGate.PUBLISH, gate.onFrame(false, true));
        assertEquals(WebViewMediaSurface.NoContentGate.PUBLISH, gate.onFrame(false, false));
        assertEquals(WebViewMediaSurface.NoContentGate.PUBLISH, gate.onFrame(false, true));
        assertEquals(WebViewMediaSurface.NoContentGate.PUBLISH, gate.onFrame(false, true));
        assertFalse(gate.isBlocked());
        // ...but the third consecutive one does.
        assertEquals(WebViewMediaSurface.NoContentGate.BLOCKED_NOW, gate.onFrame(false, true));
        assertTrue(gate.isBlocked());
    }

    @Test
    public void variedFrameClearsTheBlock() {
        WebViewMediaSurface.NoContentGate gate = new WebViewMediaSurface.NoContentGate();
        gate.onFrame(false, true);
        gate.onFrame(false, true);
        gate.onFrame(false, true);
        assertTrue(gate.isBlocked());
        // The page navigates to real content: the first
        // varied frame publishes and clears the block, and
        // capture returns to the normal cadence.
        assertEquals(WebViewMediaSurface.NoContentGate.PUBLISH, gate.onFrame(false, false));
        assertFalse(gate.isBlocked());
        assertNull(gate.blockedReason());
        assertEquals(WebViewMediaSurface.NoContentGate.PUBLISH, gate.onFrame(false, false));
    }

    @Test
    public void pageLoadRestartsStreaksButNotTheBlock() {
        WebViewMediaSurface.NoContentGate gate = new WebViewMediaSurface.NoContentGate();
        gate.onFrame(true, true);
        gate.onFrame(true, true);
        gate.onPageLoaded();
        // Streak restarted: two more black frames do not trip.
        assertEquals(WebViewMediaSurface.NoContentGate.PUBLISH, gate.onFrame(true, true));
        assertEquals(WebViewMediaSurface.NoContentGate.PUBLISH, gate.onFrame(true, true));
        assertFalse(gate.isBlocked());
        assertEquals(WebViewMediaSurface.NoContentGate.BLOCKED_NOW, gate.onFrame(true, true));
        // A fresh page load does not clear an active block by
        // itself (the 8.0 semantics): only content does.
        gate.onPageLoaded();
        assertTrue(gate.isBlocked());
        assertEquals(WebViewMediaSurface.NoContentGate.SUPPRESS, gate.onFrame(true, true));
        assertEquals(WebViewMediaSurface.NoContentGate.PUBLISH, gate.onFrame(false, false));
        assertFalse(gate.isBlocked());
    }

    // ---------- the classifiers ----------

    static Bitmap filledBitmap(int w, int h, int argb) {
        Bitmap b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        b.eraseColor(argb);
        return b;
    }

    @Test
    public void classifiersOnRealBitmaps() {
        Bitmap white = filledBitmap(64, 64, 0xFFFFFFFF);
        assertFalse(WebViewMediaSurface.isAllBlack(white));
        assertEquals(Integer.valueOf(0xFFFFFFFF), WebViewMediaSurface.uniformSample(white));

        Bitmap black = filledBitmap(64, 64, 0xFF000000);
        assertTrue(WebViewMediaSurface.isAllBlack(black));
        assertEquals(Integer.valueOf(0xFF000000), WebViewMediaSurface.uniformSample(black));

        Bitmap colour = filledBitmap(64, 64, 0xFF336699);
        assertFalse(WebViewMediaSurface.isAllBlack(colour));
        assertEquals(Integer.valueOf(0xFF336699), WebViewMediaSurface.uniformSample(colour));

        // Transparent counts as black for the black check but
        // is a different pixel from opaque black: a mix is
        // all-black yet NOT uniform. (Left half transparent,
        // right half opaque black, so the strided sample grid
        // -- odd coordinates at this size -- sees both.)
        Bitmap mixed = filledBitmap(64, 64, 0xFF000000);
        for (int y = 0; y < 64; y++) {
            for (int x = 0; x < 32; x++) {
                mixed.setPixel(x, y, 0x00000000);
            }
        }
        assertTrue(WebViewMediaSurface.isAllBlack(mixed));
        assertNull(WebViewMediaSurface.uniformSample(mixed));

        // Varied content: neither. (Odd coordinates: the
        // strided sample grid starts at step/2.)
        Bitmap varied = filledBitmap(64, 64, 0xFFFFFFFF);
        varied.setPixel(17, 17, 0xFF000000);
        varied.setPixel(49, 49, 0xFFFF0000);
        assertFalse(WebViewMediaSurface.isAllBlack(varied));
        assertNull(WebViewMediaSurface.uniformSample(varied));
    }

    // ---------- BUILD 8.4-diag: the orientation transform ----------

    /** The regular texture path's buffer convention, from
     *  the code: UploadImageAsyncTask writes Android bitmap
     *  row y (row 0 = image top) to OpenJPEG encoder row
     *  (height-1)-y, so the OpenJPEG buffer's row 0 is the
     *  image's BOTTOM row; SetAsTexture uploads that buffer
     *  verbatim, so GL row r (v = r/height from the face's
     *  bottom, under the TE texture matrix both paths
     *  share) holds image row (height-1-r) counting from
     *  the top. The media publish bitmap must put the same
     *  page row in the same GL row: publish row r must be
     *  page row (height-1-r). */
    @Test
    public void uploadFlipMatchesRegularPathTexelPositions() {
        final int w = 8, h = 6;
        // Graded at the transform level: Robolectric's
        // shadow canvas neither rasterizes matrix
        // transforms into bitmaps nor reports them back
        // through getMatrix, so the assertion grades the
        // Matrix object the capture path concatenates --
        // mapping every page texel centre forward to the
        // publish texel it must land in. (On device, Canvas
        // honours the concatenated matrix in view.draw;
        // the 8.3 screenshot's upside-down page is the
        // un-transformed behaviour.)
        android.graphics.Matrix m = WebViewMediaSurface.uploadFlipMatrix(h);
        float[] pt = new float[2];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                pt[0] = x + 0.5f;
                pt[1] = y + 0.5f;
                m.mapPoints(pt);
                // Page row y lands at publish row (h-1-y):
                // the regular path's buffer convention (GL
                // row r holds image row h-1-r from the top,
                // so both paths put the same image pixel in
                // the same GL row), and columns are
                // untouched (no horizontal flip -- the
                // screenshot's mirror reading was the
                // vertical flip of the glyphs, proven by
                // the flip-top-to-bottom readability check
                // in the build notes).
                assertEquals("page row " + y + " lands at publish row " + (h - 1 - y),
                        h - 1 - y, (int) Math.floor(pt[1]));
                assertEquals("column " + x + " unmoved", x, (int) Math.floor(pt[0]));
            }
        }
    }

    // ---------- BUILD 8.6-diag: the page-zoom parity geometry ----------

    static java.lang.reflect.Method layoutSizeMethod() throws Exception {
        java.lang.reflect.Method m = WebViewMediaSurface.class.getDeclaredMethod(
                "layoutSize", int.class, int.class, float.class);
        m.setAccessible(true);
        return m;
    }

    static java.lang.reflect.Method viewScaleMethod() throws Exception {
        java.lang.reflect.Method m = WebViewMediaSurface.class.getDeclaredMethod(
                "viewScale", int.class, int.class);
        m.setAccessible(true);
        return m;
    }

    @Test
    public void layoutSizeIsMediaSizeTimesDensity() throws Exception {
        java.lang.reflect.Method ls = layoutSizeMethod();
        int[] a = (int[]) ls.invoke(null, 256, 512, 1.0f);
        assertEquals(256, a[0]);
        assertEquals(512, a[1]);
        int[] b = (int[]) ls.invoke(null, 256, 512, 3.0f);
        assertEquals(768, b[0]);
        assertEquals(1536, b[1]);
        int[] c = (int[]) ls.invoke(null, 256, 512, 2.625f);
        assertEquals(672, c[0]);
        assertEquals(1344, c[1]);
        // A degenerate density falls back to the media size.
        int[] d = (int[]) ls.invoke(null, 256, 512, 0.0f);
        assertEquals(256, d[0]);
        assertEquals(512, d[1]);
    }

    /** The capture transform at density 3 (media 8x6 laid
     *  out at 24x18 view px): every view texel lands in the
     *  publish texel the 8.4 flip assigns its page row --
     *  view row 0 (page top) at publish row height-1, columns
     *  scaled by exactly the density -- and at density 1 the
     *  transform IS uploadFlipMatrix. */
    @Test
    public void uploadTransformScalesLayoutBackToBitmapWithFlip() {
        android.graphics.Matrix m = WebViewMediaSurface.uploadTransform(8, 6, 24, 18);
        float[] pt = new float[2];
        for (int vy = 0; vy < 18; vy++) {
            for (int vx = 0; vx < 24; vx++) {
                pt[0] = vx + 0.5f;
                pt[1] = vy + 0.5f;
                m.mapPoints(pt);
                assertEquals("view col " + vx, vx / 3, (int) Math.floor(pt[0]));
                assertEquals("view row " + vy, 6 - 1 - vy / 3, (int) Math.floor(pt[1]));
            }
        }
        android.graphics.Matrix one = WebViewMediaSurface.uploadTransform(8, 6, 8, 6);
        android.graphics.Matrix flip = WebViewMediaSurface.uploadFlipMatrix(6);
        float[] p1 = new float[]{3.5f, 2.5f};
        float[] p2 = new float[]{3.5f, 2.5f};
        one.mapPoints(p1);
        flip.mapPoints(p2);
        assertEquals(p2[0], p1[0], 0.001f);
        assertEquals(p2[1], p1[1], 0.001f);
    }

    /** The identity the device test rests on: the whole
     *  chain composes to identity at the face. Face UV ->
     *  surface px (MediaTouch; == page CSS px) -> view px
     *  (x viewScale, the dispatchTap conversion) -> CSS px
     *  (/ density, the WebView's own definition) must return
     *  the surface px the UV named; and a page CSS texel
     *  centre -> view px (x density) -> the capture
     *  transform must land on the publish texel the
     *  regular-path convention assigns it, (cx, height-1-cy).
     *  Graded across densities, including fractional ones. */
    @Test
    public void touchAndCaptureComposeToIdentityAtTheFace() throws Exception {
        java.lang.reflect.Method ls = layoutSizeMethod();
        java.lang.reflect.Method vs = viewScaleMethod();
        final int W = 256, H = 512;
        float[] densities = {1.0f, 2.0f, 2.625f, 3.0f, 3.5f};
        float[] us = {0.0f, 0.25f, 0.5f, 0.9f, 1.0f};
        float[] vvs = {0.0f, 0.3f, 0.5f, 0.85f, 1.0f};
        for (float d : densities) {
            int[] l = (int[]) ls.invoke(null, W, H, d);
            float sx = (Float) vs.invoke(null, W, l[0]);
            float sy = (Float) vs.invoke(null, H, l[1]);
            android.graphics.Matrix cap =
                    WebViewMediaSurface.uploadTransform(W, H, l[0], l[1]);
            for (float u : us) {
                for (float v : vvs) {
                    int[] px = com.lumiyaviewer.lumiya.media.MediaTouch
                            .toSurfacePixel(u, v, W, H);
                    assertEquals("touch x u=" + u + " d=" + d,
                            px[0], Math.round(px[0] * sx / d));
                    assertEquals("touch y v=" + v + " d=" + d,
                            px[1], Math.round(px[1] * sy / d));
                    float[] pt = new float[]{(px[0] + 0.5f) * d, (px[1] + 0.5f) * d};
                    cap.mapPoints(pt);
                    assertEquals("capture x u=" + u + " d=" + d,
                            px[0], (int) Math.floor(pt[0]));
                    assertEquals("capture y v=" + v + " d=" + d,
                            H - 1 - px[1], (int) Math.floor(pt[1]));
                }
            }
        }
    }

    /** At density 3 the surface attaches at the LAYOUT size
     *  (768x1536 for a 256x512 face) while its own size --
     *  the capture bitmap size, the size MediaTouch and the
     *  manager speak -- stays the media size. */
    @Test
    public void surfaceAttachesAtLayoutSizeAtDensity3() throws Exception {
        Context context = RuntimeEnvironment.getApplication();
        android.util.DisplayMetrics metrics = context.getResources().getDisplayMetrics();
        float saved = metrics.density;
        metrics.density = 3.0f;
        try {
            FrameLayout host = new FrameLayout(context);
            WebViewMediaSurface.setImeHost(host);
            WebViewMediaSurface surface =
                    new WebViewMediaSurface(context, testEntry(), 256, 512, false);
            surface.start();
            idleMain();
            assertFalse((Boolean) getField(surface, WebViewMediaSurface.class, "attachFailed"));
            View child = (View) getField(surface, WebViewMediaSurface.class, "webView");
            assertEquals(768, child.getLayoutParams().width);
            assertEquals(1536, child.getLayoutParams().height);
            if (getField(surface, WebViewMediaSurface.class, "presentation") != null) {
                assertEquals("virtual display: no physical host child",
                        0, host.getChildCount());
                assertEquals(1.0f, child.getAlpha(), 0.0001f);
            } else {
                assertEquals(1, host.getChildCount());
                assertTrue(child.getTranslationX() <= -768);
                assertTrue(child.getTranslationY() <= -1536);
            }
            assertEquals(256, surface.getWidth());
            assertEquals(512, surface.getHeight());
            surface.destroy();
            idleMain();
            assertEquals(0, host.getChildCount());
        } finally {
            metrics.density = saved;
        }
    }

    // ---------- the attach seam ----------

    static SLMediaEntry testEntry() {
        SLMediaEntry entry = new SLMediaEntry();
        entry.currentURL = "https://example.com/page";
        entry.homeURL = "https://example.com/page";
        return entry;
    }

    @Test
    public void attachGeometryCarriesMediaSizeAndOffscreenOffset() throws Exception {
        Method lp = WebViewMediaSurface.class.getDeclaredMethod(
                "attachLayoutParams", int.class, int.class);
        lp.setAccessible(true);
        ViewGroup.LayoutParams params =
                (ViewGroup.LayoutParams) lp.invoke(null, 256, 512);
        assertEquals(256, params.width);
        assertEquals(512, params.height);

        Method off = WebViewMediaSurface.class.getDeclaredMethod(
                "attachOffset", int.class);
        off.setAccessible(true);
        int ox = (Integer) off.invoke(null, 256);
        int oy = (Integer) off.invoke(null, 512);
        assertTrue("offset must hide the view's own width", ox <= -256);
        assertTrue("offset must hide the view's own height", oy <= -512);
    }

    @Test
    public void surfaceAttachesAtMediaSizeOffScreen() throws Exception {
        Context context = RuntimeEnvironment.getApplication();
        FrameLayout host = new FrameLayout(context);
        WebViewMediaSurface.setImeHost(host);
        WebViewMediaSurface surface =
                new WebViewMediaSurface(context, testEntry(), 256, 512, false);
        surface.start();
        idleMain();
        assertFalse((Boolean) getField(surface, WebViewMediaSurface.class, "attachFailed"));
        View child = (View) getField(surface, WebViewMediaSurface.class, "webView");
        assertEquals(256, child.getLayoutParams().width);
        assertEquals(512, child.getLayoutParams().height);
        if (getField(surface, WebViewMediaSurface.class, "presentation") != null) {
            assertEquals(0, host.getChildCount());
            assertEquals(1.0f, child.getAlpha(), 0.0001f);
        } else {
            assertEquals(1, host.getChildCount());
            assertTrue(child.getTranslationX() <= -256);
            assertTrue(child.getTranslationY() <= -512);
        }
        surface.destroy();
        idleMain();
        assertEquals(0, host.getChildCount());
    }

    /** A host whose addView always throws (the production
     *  failure the conviction's fix must not swallow). */
    static final class ThrowingHost extends FrameLayout {
        ThrowingHost(Context context) {
            super(context);
        }

        @Override
        public void addView(View child, ViewGroup.LayoutParams params) {
            throw new IllegalStateException("rig: host refuses children");
        }
    }

    @Test
    public void attachFailurePublishesNothingAndRaisesBlockedState() throws Exception {
        Context context = RuntimeEnvironment.getApplication();
        WebViewMediaSurface.setImeHost(new ThrowingHost(context));
        WebViewMediaSurface surface =
                new WebViewMediaSurface(context, testEntry(), 256, 512, false);
        surface.start();
        idleMain();
        if (getField(surface, WebViewMediaSurface.class, "presentation") != null) {
            // 9.6: virtual capture bypasses the physical host;
            // drive the draw fallback into the throwing
            // host to grade the fallback attach failure.
            Method fallback = WebViewMediaSurface.class
                    .getDeclaredMethod("fallbackToDraw");
            fallback.setAccessible(true);
            fallback.invoke(surface);
        }
        assertTrue((Boolean) getField(surface, WebViewMediaSurface.class, "attachFailed"));

        // Drive a capture attempt with the page "loaded":
        // nothing may publish, the surface must report the
        // blocked state.
        setField(surface, WebViewMediaSurface.class, "pageLoaded", true);
        Method capture = WebViewMediaSurface.class.getDeclaredMethod("captureFrame");
        capture.setAccessible(true);
        capture.invoke(surface);
        assertEquals(0, surface.frameSeq());
        assertNull(surface.latestFrame());
        assertFalse(surface.hasFrame());
        assertTrue(surface.isBlocked());
        surface.destroy();
        idleMain();
    }
}
