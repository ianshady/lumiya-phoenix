import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.lumiyaviewer.lumiya.ui.render.RenderSettings;
import java.nio.file.Files;
import java.nio.file.Paths;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/**
 * BUILD 9.22 rig proof: frame-cap setting (30/60/display,
 * default 30) and occlusion pass removal.
 *
 * Occlusion conviction: BoundingBox.PrepareOcclusionQueries
 * disabled the depth test (glDisable 2929) for the whole
 * ANY_SAMPLES_PASSED box draw, so the query could never fail
 * against scene geometry -- it only culled boxes clipped
 * entirely off-screen, at a query + box draw per object per
 * frame. Removal A/B: DrawableObject.isInvisible (the Draw
 * gate) was only ever set inside TestOcclusion, whose only
 * call sites were the two removed renderer blocks; with the
 * pass gone it stays at its false initial value, so nothing
 * that was drawn can disappear.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class Build922SeamsTest {

    static String read(String rel) throws Exception {
        return new String(Files.readAllBytes(Paths.get(
                "../" + rel)), "UTF-8");
    }

    @Test
    public void frameCapSnapping() {
        assertEquals(30, RenderSettings.snapFrameCap(30));
        assertEquals(60, RenderSettings.snapFrameCap(60));
        assertEquals(0, RenderSettings.snapFrameCap(0));
        assertEquals(30, RenderSettings.snapFrameCap(45));
        assertEquals(30, RenderSettings.snapFrameCap(-1));
        assertEquals(30, RenderSettings.snapFrameCap(120));
    }

    @Test
    public void defaultPacingIsHistorical33() {
        assertEquals(33L, RenderSettings.frameIntervalMs(30));
        // The pre-9.22 expression: elapsed < 33 ? 33 - elapsed : 0
        for (long elapsed : new long[] {-5, 0, 1, 10, 32, 33, 34, 100, 1000}) {
            long historical = elapsed < 33 ? 33 - elapsed : 0;
            assertEquals("elapsed=" + elapsed, historical,
                    RenderSettings.frameSleepMs(elapsed, 30));
        }
        // BUILD 9.92: display-paced generation caps pace at
        // round(1000/cap); off-range caps pace as the default.
        assertEquals(22L, RenderSettings.frameIntervalMs(45));
        assertEquals(33L, RenderSettings.frameIntervalMs(121));
    }

    @Test
    public void cap60AndDisplayPacing() {
        assertEquals(16L, RenderSettings.frameIntervalMs(60));
        assertEquals(16L, RenderSettings.frameSleepMs(0, 60));
        assertEquals(6L, RenderSettings.frameSleepMs(10, 60));
        assertEquals(0L, RenderSettings.frameSleepMs(16, 60));
        assertEquals(0L, RenderSettings.frameSleepMs(40, 60));
        // Display rate: no sleep limiter at any elapsed.
        assertEquals(0L, RenderSettings.frameIntervalMs(0));
        assertEquals(0L, RenderSettings.frameSleepMs(0, 0));
        assertEquals(0L, RenderSettings.frameSleepMs(1, 0));
        assertEquals(0L, RenderSettings.frameSleepMs(100, 0));
    }

    @Test
    public void occlusionPassRemovedAndCannotHide() throws Exception {
        String renderer = read("app/src/main/java/com/lumiyaviewer/"
                + "lumiya/render/WorldViewRenderer.java");
        assertFalse(renderer.contains(".TestOcclusion("));
        assertFalse(renderer.contains("PrepareOcclusionQueries(renderContext)"));
        assertFalse(renderer.contains("EndOcclusionQueries(renderContext)"));
        assertFalse(renderer.contains("processOcclusionQueries$app_debug()"));
        // Conviction pin: the depth test really was disabled.
        String bbox = read("app/src/main/java/com/lumiyaviewer/"
                + "lumiya/render/BoundingBox.java");
        assertTrue(bbox.contains("glDisable(2929)"));
        // A/B: isInvisible's only setter was TestOcclusion.
        String drawable = read("app/src/main/java/com/lumiyaviewer/"
                + "lumiya/render/DrawableObject.java");
        int setters = drawable.split("this\\.isInvisible = true", -1).length - 1;
        assertEquals(1, setters);
        assertTrue(drawable.indexOf("this.isInvisible = true")
                > drawable.indexOf("void TestOcclusion"));
        assertTrue(drawable.contains("private boolean isInvisible;"));
    }

    @Test
    public void frameCapWiringPins() throws Exception {
        String settings = read("app/src/main/java/com/lumiyaviewer/"
                + "lumiya/ui/render/RenderSettings.java");
        assertTrue(settings.contains(
                "sharedPreferences.getString(\"gl_frame_cap\", \"30\")"));
        String prefs = read("app/src/main/res/xml/preferences_3d_perf.xml");
        assertTrue(prefs.contains("android:key=\"gl_frame_cap\""));
        assertTrue(prefs.contains("android:defaultValue=\"30\""));
        assertTrue(prefs.contains("@array/zzzz_pref_gl_frame_cap\""));
        String arrays = read("app/src/main/res/values/arrays.xml");
        assertTrue(arrays.contains("name=\"zzzz_pref_gl_frame_cap\""));
        assertTrue(arrays.contains("name=\"zzzz_pref_gl_frame_cap_values\""));
        String renderer = read("app/src/main/java/com/lumiyaviewer/"
                + "lumiya/render/WorldViewRenderer.java");
        assertTrue(renderer.contains(
                "RenderSettings.frameDeadlineNs("));
        assertTrue(renderer.contains("private volatile int frameCapFps = 30;"));
        String activity = read("app/src/main/java/com/lumiyaviewer/"
                + "lumiya/ui/render/WorldViewActivity.java");
        assertTrue(activity.contains("setFrameCap(renderSettings.effectiveFrameCap(displayRefreshHz()))"));  // BUILD 9.92 display-paced
    }
}
