import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import android.content.Context;
import android.content.res.Configuration;
import android.os.Looper;
import android.view.View;
import android.widget.FrameLayout;
import com.lumiyaviewer.lumiya.media.WebViewMediaSurface;
import com.lumiyaviewer.lumiya.slproto.prims.SLMediaEntry;
import com.lumiyaviewer.lumiya.ui.render.WorldSurfaceView;
import com.lumiyaviewer.lumiya.ui.render.WorldViewActivity;
import java.io.File;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

/**
 * BUILD 9.2-diag rig proof for the three device faults
 * from Nessa's 9.1 session ("Keyboard button missing,
 * videos play but black and there is sound of it
 * playing, landscape view is broken"):
 *
 *  - Scope A (keyboard button): the controls bar's
 *    optional-button decision keeps Reload/Stop/Zoom
 *    hidden in MINI mode but the Keyboard button
 *    visible in BOTH modes -- the MINI bar is the one
 *    a focused surface actually presents (her portrait
 *    screenshot: Pause/Back/Fwd/Home, no Keyboard), and
 *    9.1 hid the button there.
 *  - Scope B (black video): the media WebView's
 *    capture layer type is SOFTWARE, and a started
 *    surface's WebView really carries it, so <video>
 *    frames composite into the canvas the capture
 *    draws. Whether Chromium then composites real
 *    video pixels on her phone is device-graded; the
 *    rig proves the seam and the applied layer.
 *  - Scope C (landscape): the orientation decision
 *    plus a guard
 *    that BOTH shipped manifests declare configChanges
 *    (orientation|screenSize) for WorldViewActivity --
 *    the declaration whose absence made rotation
 *    destroy/recreate the activity despite its
 *    onConfigurationChanged override.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class Build92SeamsTest {

    // ---------- reflection helpers (the tree's rig idiom) ----------

    static Object callStatic(Class<?> cls, String name, Class<?>[] types,
                             Object... args) throws Exception {
        Method m = cls.getDeclaredMethod(name, types);
        m.setAccessible(true);
        return m.invoke(null, args);
    }

    static void idleMain() {
        Shadows.shadowOf(Looper.getMainLooper()).idle();
    }

    @After
    public void resetHost() {
        WebViewMediaSurface.setImeHost(null);
    }

    // ---------- Scope A: the controls bar ----------

    @Test
    public void keyboardButtonVisibleInBothBarModes() throws Exception {
        boolean[] full = (boolean[]) callStatic(WorldViewActivity.class,
                "mediaBarOptionalButtons", new Class<?>[]{boolean.class}, false);
        assertEquals(4, full.length);
        assertTrue("full mode: reload visible", full[0]);
        assertTrue("full mode: stop visible", full[1]);
        assertTrue("full mode: zoom visible", full[2]);
        assertTrue("full mode: keyboard visible", full[3]);

        boolean[] mini = (boolean[]) callStatic(WorldViewActivity.class,
                "mediaBarOptionalButtons", new Class<?>[]{boolean.class}, true);
        assertEquals(4, mini.length);
        assertFalse("mini mode: reload stays hidden (9.1 behaviour)", mini[0]);
        assertFalse("mini mode: stop stays hidden (9.1 behaviour)", mini[1]);
        assertFalse("mini mode: zoom stays hidden (9.1 behaviour)", mini[2]);
        assertTrue("mini mode: keyboard MUST be visible -- the MINI bar "
                + "is the bar a focused surface actually gets", mini[3]);
    }

    // ---------- Scope B: the capture layer ----------

    @Test
    public void captureLayerTypeIsSoftware() throws Exception {
        int layer = (Integer) callStatic(WebViewMediaSurface.class,
                "captureLayerType", new Class<?>[0]);
        assertEquals(View.LAYER_TYPE_SOFTWARE, layer);
    }

    @Test
    public void startedSurfaceWebViewCarriesCaptureLayer() throws Exception {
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
        java.lang.reflect.Field wf = WebViewMediaSurface.class
                .getDeclaredField("webView");
        wf.setAccessible(true);
        View child = (View) wf.get(surface);
        java.lang.reflect.Field pf = WebViewMediaSurface.class
                .getDeclaredField("presentation");
        pf.setAccessible(true);
        if (pf.get(surface) != null) {
            assertEquals("9.6 virtual path: no physical host child",
                    0, host.getChildCount());
            assertEquals("virtual compositor capture must not use "
                    + "the software layer that hid <video>",
                    View.LAYER_TYPE_NONE, child.getLayerType());
        } else {
            assertEquals(1, host.getChildCount());
            assertEquals("draw fallback keeps the software layer",
                    View.LAYER_TYPE_SOFTWARE, child.getLayerType());
        }
        surface.destroy();
        idleMain();
    }

    @Test
    public void shippedManifestsHandleRotationByConfigChange() throws Exception {
        String[][] candidates = {
                {"manifest-50.xml", "../app/src/main/AndroidManifest.xml"},
                {"build-tools/manifest-50.xml", "app/src/main/AndroidManifest.xml"},
        };
        String linkManifest = null;
        String appManifest = null;
        for (String[] pair : candidates) {
            if (new File(pair[0]).isFile() && new File(pair[1]).isFile()) {
                linkManifest = pair[0];
                appManifest = pair[1];
                break;
            }
        }
        if (linkManifest == null) {
            fail("could not locate the shipped manifests from user.dir="
                    + System.getProperty("user.dir"));
        }
        assertWorldViewHandlesConfigChanges(linkManifest);
        assertWorldViewHandlesConfigChanges(appManifest);
    }

    static void assertWorldViewHandlesConfigChanges(String path) throws Exception {
        String xml = new String(Files.readAllBytes(new File(path).toPath()),
                StandardCharsets.UTF_8);
        int name = xml.indexOf("WorldViewActivity");
        assertTrue(path + ": WorldViewActivity activity present", name >= 0);
        int start = xml.lastIndexOf("<activity", name);
        int end = xml.indexOf('>', name);
        assertTrue(path + ": activity element bounds found",
                start >= 0 && end > name);
        String element = xml.substring(start, end);
        assertTrue(path + ": configChanges must cover orientation, or "
                + "rotation destroys and recreates the activity",
                element.contains("configChanges")
                        && element.contains("orientation"));
        assertTrue(path + ": configChanges must cover screenSize",
                element.contains("screenSize"));
    }
}
