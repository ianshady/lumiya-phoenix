import static org.junit.Assert.*;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import java.nio.file.*;
import com.lumiyaviewer.lumiya.ui.render.AdaptiveGraphics;
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, manifest = Config.NONE)
public class Build989SeamsTest {
    private static String read(String p) throws Exception {
        return new String(Files.readAllBytes(Paths.get(p)), "UTF-8");
    }
    @Test public void adaptiveVisibleDistinctSteps() {
        assertEquals(64, AdaptiveGraphics.renderScaleFor(75,1));
        assertEquals(54, AdaptiveGraphics.renderScaleFor(75,2));
        assertEquals(45, AdaptiveGraphics.renderScaleFor(75,3));
        assertEquals(40, AdaptiveGraphics.renderScaleFor(75,4));
        assertEquals(16, AdaptiveGraphics.drawDistanceFor(20,1));
        assertEquals(13, AdaptiveGraphics.drawDistanceFor(20,2));
        assertEquals(10, AdaptiveGraphics.drawDistanceFor(20,3)); // 9.92 cap [10,512]
        assertEquals(10, AdaptiveGraphics.drawDistanceFor(20,4));
        assertEquals(256, AdaptiveGraphics.textureCapFor(512,1));
        assertEquals(512, AdaptiveGraphics.textureCapFor(1024,1));
    }
    @Test public void adaptiveEngagesAt25of30() {
        AdaptiveGraphics a = new AdaptiveGraphics();
        a.reset(0);
        assertEquals(AdaptiveGraphics.NONE, a.sample(25,30,3000));
        assertEquals(AdaptiveGraphics.ENGAGE, a.sample(25,30,4000));
        assertEquals(1, a.level());
        a.resumeGrace(5000);
        assertEquals(1, a.level());
    }
    @Test public void generationNoCapAndSummaries() throws Exception {
        String rs = read("../app/src/main/java/com/lumiyaviewer/lumiya/ui/render/RenderSettings.java");
        assertTrue(rs.contains("generation is display-paced"));
        assertFalse(rs.contains("return zeroFgGenerationEnabled ? 60"));
        String sf = read("../app/src/main/java/com/lumiyaviewer/lumiya/ui/settings/SettingsFragment.java");
        assertTrue(sf.contains("Adaptive level "));
        assertTrue(sf.contains("gl_texture_compression"));
        String w = read("../app/src/main/java/com/lumiyaviewer/lumiya/ui/render/WorldViewActivity.java");
        assertTrue(w.contains("applyAdaptiveEffective"));
        assertFalse(w.contains("adaptiveGraphics.reset(System.currentTimeMillis())"));
    }
}
