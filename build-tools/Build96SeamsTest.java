import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.graphics.Bitmap;
import android.os.Looper;
import android.widget.FrameLayout;
import com.lumiyaviewer.lumiya.media.WebViewMediaSurface;
import com.lumiyaviewer.lumiya.render.WorldViewRenderer;
import com.lumiyaviewer.lumiya.slproto.prims.SLMediaEntry;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

/**
 * BUILD 9.6-diag rig proof.
 *
 * Media video round 3: private VirtualDisplay +
 * Presentation + ImageReader (no physical display) with
 * the 9.4 draw arrangement as fallback. The rig
 * grades flags/density/stride/fallback decisions, the
 * started-surface arrangement (virtual in the sandbox or
 * the draw fallback), and pause/destroy teardown. Video pixels and nothing-on-screen remain
 * device-graded.
 *
 * Advanced-off crash: log _10 reaches ES1/TIER_C session
 * and surface-changed, then dies with no Java marker. The
 * first native call after that point was the unconditional
 * GLES20.glBindFramebuffer at the empty-first-frame return
 * -- an ES2 entry point in a true ES1 context (pre-9.5
 * basic still ran ES3, so it existed). 9.6 guards it to
 * GL20 sessions, fixes the basic viewport call to GLES10. Staying up in
 * basic remains device-graded.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class Build96SeamsTest {

    private static Object callStatic(Class<?> cls, String name,
                                     Class<?>[] sig, Object... args)
            throws Exception {
        Method m = cls.getDeclaredMethod(name, sig);
        m.setAccessible(true);
        return m.invoke(null, args);
    }

    private static Object getField(Object target, String name) throws Exception {
        Field f = WebViewMediaSurface.class.getDeclaredField(name);
        f.setAccessible(true);
        return f.get(target);
    }

    private static String source(String rel) throws Exception {
        return new String(Files.readAllBytes(Paths.get(
                System.getProperty("user.dir"), "..", rel)),
                StandardCharsets.UTF_8);
    }

    private static void idleMain() {
        Shadows.shadowOf(Looper.getMainLooper()).idle();
    }

    @After
    public void resetHost() {
        WebViewMediaSurface.setImeHost(null);
    }

    @Test
    public void virtualSeams() throws Exception {
        assertEquals(480, (int) (Integer) callStatic(
                WebViewMediaSurface.class, "virtualDensityDpi",
                new Class<?>[]{float.class}, 3.0f));
        assertEquals(160, (int) (Integer) callStatic(
                WebViewMediaSurface.class, "virtualDensityDpi",
                new Class<?>[]{float.class}, 0.0f));
        assertEquals(768, (int) (Integer) callStatic(
                WebViewMediaSurface.class, "paddedWidth",
                new Class<?>[]{int.class, int.class, int.class},
                768, 3072, 4));
        assertEquals(800, (int) (Integer) callStatic(
                WebViewMediaSurface.class, "paddedWidth",
                new Class<?>[]{int.class, int.class, int.class},
                768, 3200, 4));
        assertEquals(768, (int) (Integer) callStatic(
                WebViewMediaSurface.class, "paddedWidth",
                new Class<?>[]{int.class, int.class, int.class},
                768, 0, 0));
    }

    @Test
    public void fallbackDecisionTable() throws Exception {
        Class<?>[] sig = new Class<?>[]{boolean.class, long.class, int.class};
        assertFalse((Boolean) callStatic(WebViewMediaSurface.class,
                "shouldFallbackVirtual", sig, true, 60000L, 0));
        assertFalse((Boolean) callStatic(WebViewMediaSurface.class,
                "shouldFallbackVirtual", sig, false, 5000L, 0));
        assertTrue((Boolean) callStatic(WebViewMediaSurface.class,
                "shouldFallbackVirtual", sig, false, 5001L, 0));
        assertFalse((Boolean) callStatic(WebViewMediaSurface.class,
                "shouldFallbackVirtual", sig, true, 0L, 2));
        assertTrue((Boolean) callStatic(WebViewMediaSurface.class,
                "shouldFallbackVirtual", sig, true, 0L, 3));
    }

    @Test
    public void transparentSample() throws Exception {
        Bitmap transparent = Bitmap.createBitmap(64, 64,
                Bitmap.Config.ARGB_8888);
        assertTrue((Boolean) callStatic(WebViewMediaSurface.class,
                "isTransparentSample", new Class<?>[]{Bitmap.class},
                transparent));
        Bitmap opaqueBlack = Bitmap.createBitmap(64, 64,
                Bitmap.Config.ARGB_8888);
        opaqueBlack.eraseColor(0xFF000000);
        assertFalse("opaque black is DRM/content, not route failure",
                (Boolean) callStatic(WebViewMediaSurface.class,
                        "isTransparentSample", new Class<?>[]{Bitmap.class},
                        opaqueBlack));
    }

    @Test
    public void startedSurfaceArrangementAndTeardown() throws Exception {
        Context context = RuntimeEnvironment.getApplication();
        FrameLayout host = new FrameLayout(context);
        WebViewMediaSurface.setImeHost(host);
        SLMediaEntry entry = new SLMediaEntry();
        entry.currentURL = "https://example.com/page";
        entry.homeURL = "https://example.com/page";
        WebViewMediaSurface surface =
                new WebViewMediaSurface(context, entry, 256, 512, false);
        surface.start();
        idleMain();
        assertNotNull(getField(surface, "webView"));
        Object presentation = getField(surface, "presentation");
        if (presentation != null) {
            assertEquals("nothing on the physical host", 0,
                    host.getChildCount());
            assertNotNull(getField(surface, "virtualDisplay"));
            assertNotNull(getField(surface, "imageReader"));
            surface.pause();
            idleMain();
            assertFalse("background dismisses presentation",
                    ((android.app.Presentation) presentation).isShowing());
        } else {
            assertEquals("sandbox fallback joins host", 1,
                    host.getChildCount());
        }
        surface.destroy();
        idleMain();
        assertNull(getField(surface, "presentation"));
        assertNull(getField(surface, "virtualDisplay"));
        assertNull(getField(surface, "imageReader"));
        assertEquals(0, host.getChildCount());
    }

    @Test
    public void basicFramebufferRestoreGuard() throws Exception {
        assertTrue((Boolean) callStatic(WorldViewRenderer.class,
                "shouldRestoreFramebuffer", new Class<?>[]{boolean.class},
                true));
        assertFalse((Boolean) callStatic(WorldViewRenderer.class,
                "shouldRestoreFramebuffer", new Class<?>[]{boolean.class},
                false));
    }

    @Test
    public void crashFixPinned() throws Exception {
        String s = source("app/src/main/java/com/lumiyaviewer/lumiya"
                + "/render/WorldViewRenderer.java");
        int guard = s.indexOf(
                "if (shouldRestoreFramebuffer(renderContext.getHasGL20()))");
        int bind = s.indexOf("GLES20.glBindFramebuffer(36160, "
                + "this.systemFramebuffer[0]);", guard);
        assertTrue("guard present", guard >= 0);
        assertTrue("bind inside guard", bind > guard);
        assertTrue("basic viewport is GLES10",
                s.contains("GLES10.glViewport(viewport[0], viewport[1], "
                        + "viewport[2], viewport[3]);"));
    }

    @Test
    public void mediaTeardownPathsPinned() throws Exception {
        String s = source("app/src/main/java/com/lumiyaviewer/lumiya"
                + "/media/WebViewMediaSurface.java");
        assertTrue(s.contains("createVirtualDisplay("));
        assertTrue(s.contains("VIRTUAL_DISPLAY_FLAG_OWN_CONTENT_ONLY"));
        assertTrue(s.contains("acquireLatestImage()"));
        assertTrue(s.contains("presentation.dismiss()"));
        assertTrue(s.contains("virtualDisplay.release()"));
        assertTrue(s.contains("imageReader.close()"));
        assertFalse("no PixelCopy route", s.contains("PixelCopy.request") || s.contains("import android.view.PixelCopy"));
        assertFalse("no Dialog capture window",
                s.contains("new Dialog") || s.contains("android.app.Dialog"));
    }
}
