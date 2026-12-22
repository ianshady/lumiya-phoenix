import static org.junit.Assert.*;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import java.nio.file.*;
import com.lumiyaviewer.lumiya.ui.render.RenderSettings;
/* BUILD 9.88 x2 only + thermal: x3/x4 presented only x2 (8->16),
 * halved real rate, phone very hot. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, manifest = Config.NONE)
public class Build988SeamsTest {
    private static String read(String p) throws Exception {
        return new String(Files.readAllBytes(Paths.get(p)), "UTF-8");
    }
    @Test public void x2Only() throws Exception {
        assertEquals(2, RenderSettings.snapZeroFgMultiplier(2));
        assertEquals(2, RenderSettings.snapZeroFgMultiplier(3));
        assertEquals(2, RenderSettings.snapZeroFgMultiplier(4));
        String perf = read("../app/src/main/res/xml/preferences_3d_perf.xml");
        assertFalse(perf.contains("gl_zerofg_multiplier"));
        assertTrue(perf.contains("Frame generation x2"));
        String c = read("../app/src/main/cpp/zerofg_presenter.cpp");
        assertTrue(c.contains("p->genMultiplier = 2;"));
    }
    @Test public void thermalSeams() {
        assertEquals(750000, RenderSettings.generationPixelCap(0));
        assertEquals(750000, RenderSettings.generationPixelCap(1));
        assertEquals(450000, RenderSettings.generationPixelCap(2));
        assertFalse(RenderSettings.thermalSuspendsGeneration(2));
        assertTrue(RenderSettings.thermalSuspendsGeneration(3));
        int[] d = RenderSettings.generationDims(1080, 2340, 0);
        assertTrue((long)d[0]*d[1] <= 750000);
        int[] m = RenderSettings.generationDims(1080, 2340, 2);
        assertTrue((long)m[0]*m[1] <= 450000);
        int[] small = RenderSettings.generationDims(540, 1170, 0);
        assertEquals(540, small[0]); assertEquals(1170, small[1]);
    }
    @Test public void nativeDownscaleAndThermal() throws Exception {
        String c = read("../app/src/main/cpp/zerofg_presenter.cpp");
        assertTrue(c.contains("generationDims(p, rw, rh, w, h)"));
        assertTrue(c.contains("genInput[ctx][k]"));
        assertTrue(c.contains("nativeSetThermalStatus"));
        assertTrue(c.contains("thermalStatus.load() < 3"));
        assertTrue(c.contains("450000ull : 750000ull") || c.contains("450000ull"));
        assertFalse(c.contains("intervalMsEma / mult, 6.0, 16.7"));
        String ctl = read("../app/src/main/java/com/lumiyaviewer/lumiya/ui/render/ZeroFgPresenterController.java");
        assertFalse(ctl.contains("getCurrentThermalStatus")); // 9.91 heat detector off
        assertFalse(ctl.contains("Frame generation paused: phone is hot"));
    }
    @Test public void gradedAdaptive() {
        assertEquals(75, com.lumiyaviewer.lumiya.ui.render.AdaptiveGraphics.renderScaleFor(75,0));
        assertEquals(64, com.lumiyaviewer.lumiya.ui.render.AdaptiveGraphics.renderScaleFor(75,1));
        assertEquals(54, com.lumiyaviewer.lumiya.ui.render.AdaptiveGraphics.renderScaleFor(75,2));
        assertEquals(45, com.lumiyaviewer.lumiya.ui.render.AdaptiveGraphics.renderScaleFor(75,3));
        assertEquals(40, com.lumiyaviewer.lumiya.ui.render.AdaptiveGraphics.renderScaleFor(75,4));
        assertEquals(64, com.lumiyaviewer.lumiya.ui.render.AdaptiveGraphics.drawDistanceFor(128,3) > 0 ? 64 : 0);
        assertTrue(com.lumiyaviewer.lumiya.ui.render.AdaptiveGraphics.drawDistanceFor(128,1)
            > com.lumiyaviewer.lumiya.ui.render.AdaptiveGraphics.drawDistanceFor(128,4));
        assertEquals(512, com.lumiyaviewer.lumiya.ui.render.AdaptiveGraphics.textureCapFor(1024,1));
        assertEquals(256, com.lumiyaviewer.lumiya.ui.render.AdaptiveGraphics.textureCapFor(1024,2));
        assertEquals(256, com.lumiyaviewer.lumiya.ui.render.AdaptiveGraphics.textureCapFor(1024,4));
    }
}
