import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import android.hardware.display.DisplayManager;
import android.view.View;
import com.lumiyaviewer.lumiya.media.WebViewMediaSurface;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/**
 * BUILD 9.4-diag rig proof, updated for 9.6-diag: 9.3's
 * PixelCopy capture Dialog window appeared on-screen and
 * trapped Nessa. 9.4 removed it whole. 9.6 restores
 * compositor capture only on a private VirtualDisplay
 * (Presentation + ImageReader) -- no physical display, no
 * Dialog/Window capture state, no PixelCopy -- with the
 * 9.4 draw arrangement as fallback. These tests
 * grade that safety arrangement by construction.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class Build94SeamsTest {

    private static Object callStatic(String name, Class<?>[] sig, Object... args)
            throws Exception {
        Method m = WebViewMediaSurface.class.getDeclaredMethod(name, sig);
        m.setAccessible(true);
        return m.invoke(null, args);
    }

    @Test
    public void captureIsVirtualWithDrawFallback() throws Exception {
        Class<?>[] sig = new Class<?>[]{boolean.class, boolean.class};
        assertEquals(1, (int) (Integer) callStatic(
                "captureModeFor", sig, true, true));
        assertEquals(0, (int) (Integer) callStatic(
                "captureModeFor", sig, false, true));
        assertEquals(View.LAYER_TYPE_NONE, (int) (Integer) callStatic(
                "captureLayerTypeForMode", new Class<?>[]{int.class}, 1));
        assertEquals(View.LAYER_TYPE_SOFTWARE, (int) (Integer) callStatic(
                "captureLayerTypeForMode", new Class<?>[]{int.class}, 0));
    }

    @Test
    public void noPhysicalCaptureWindowStateExistsOnTheSurface() {
        for (Field f : WebViewMediaSurface.class.getDeclaredFields()) {
            String type = f.getType().getName();
            if (type.equals("android.app.Dialog")
                    || type.equals("android.view.Window")) {
                fail("physical capture-window state must not exist: "
                        + f.getName());
            }
        }
        for (Method m : WebViewMediaSurface.class.getDeclaredMethods()) {
            assertTrue("no capture-dialog/pixelcopy method may remain: "
                    + m.getName(),
                    !m.getName().toLowerCase().contains("capturedialog")
                            && !m.getName().toLowerCase().contains("pixelcopy"));
        }
    }

    @Test
    public void virtualDisplayIsPrivateOwnContentOnly() throws Exception {
        int flags = (Integer) callStatic("virtualDisplayFlags", new Class<?>[0]);
        assertEquals(DisplayManager.VIRTUAL_DISPLAY_FLAG_PRESENTATION
                | DisplayManager.VIRTUAL_DISPLAY_FLAG_OWN_CONTENT_ONLY, flags);
        assertEquals(0, flags & DisplayManager.VIRTUAL_DISPLAY_FLAG_PUBLIC);
        assertEquals(0, flags & DisplayManager.VIRTUAL_DISPLAY_FLAG_SECURE);
        assertEquals(0, flags & DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR);
    }

    @Test
    public void drawFallbackTranslationOutsideVisibleArea() throws Exception {
        int offset = (int) (Integer) callStatic("attachOffset",
                new Class<?>[]{int.class}, 768);
        assertTrue("draw fallback translation puts the view wholly "
                + "outside the visible area", offset <= -768);
    }
}
