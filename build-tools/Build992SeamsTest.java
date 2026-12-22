import static org.junit.Assert.*;
import org.junit.Test;
import java.nio.file.*;
import com.lumiyaviewer.lumiya.ui.render.AdaptiveGraphics;
import com.lumiyaviewer.lumiya.ui.render.RenderSettings;
/* BUILD 9.92: Vulkan presenter + Frame generation x2 move to a new
 * Experimental category in Performance options (both default off);
 * Adaptive effective draw distance capped [10, 512] m; generation
 * summary no longer claims a heat pause (heat detector off 9.91). */
public class Build992SeamsTest {
    private static String read(String p) throws Exception {
        return new String(Files.readAllBytes(Paths.get(p)), "UTF-8");
    }
    @Test public void experimentalSectionAndDefaults() throws Exception {
        String xml = read("../app/src/main/res/xml/preferences_3d_perf.xml");
        int frameCat = xml.indexOf("android:title=\"Frame rate and resolution\"");
        int expCat = xml.indexOf("android:title=\"Experimental\"");
        int sceneCat = xml.indexOf("android:title=\"Scene detail\"");
        int presenter = xml.indexOf("android:key=\"gl_zerofg_presenter\"");
        int generation = xml.indexOf("android:key=\"gl_zerofg_generation\"");
        assertTrue(frameCat >= 0 && expCat > frameCat && sceneCat > expCat);
        // Both experimental toggles live inside the Experimental
        // category, not in Frame rate and resolution.
        assertTrue(presenter > expCat && presenter < sceneCat);
        assertTrue(generation > expCat && generation < sceneCat);
        String frameSection = xml.substring(frameCat, expCat);
        assertFalse(frameSection.contains("gl_zerofg_presenter"));
        assertFalse(frameSection.contains("gl_zerofg_generation"));
        // XML defaults off for both.
        for (int at : new int[]{presenter, generation}) {
            int end = xml.indexOf("/>", at);
            assertTrue(xml.substring(at, end)
                    .contains("android:defaultValue=\"false\""));
        }
        // Code defaults off for both.
        String rs = read("../app/src/main/java/com/lumiyaviewer/lumiya/"
                + "ui/render/RenderSettings.java");
        assertTrue(rs.contains(
                "getBoolean(\"gl_zerofg_presenter\", false)"));
        assertTrue(rs.contains(
                "getBoolean(\"gl_zerofg_generation\", false)"));
        // Stale heat-pause summary gone; cap stated on Adaptive.
        assertFalse(xml.contains("pauses if the phone gets hot"));
        assertTrue(xml.contains("draw distance capped 10-512 m"));
    }
    @Test public void adaptiveDrawClampBoundaries() {
        assertEquals(10, AdaptiveGraphics.MIN_DRAW_DISTANCE);
        assertEquals(512, AdaptiveGraphics.MAX_DRAW_DISTANCE);
        // Below 10 -> 10 at any level.
        assertEquals(10, AdaptiveGraphics.drawDistanceFor(0, 0));
        assertEquals(10, AdaptiveGraphics.drawDistanceFor(5, 0));
        assertEquals(10, AdaptiveGraphics.drawDistanceFor(9, 4));
        assertEquals(10, AdaptiveGraphics.drawDistanceFor(20, 3));
        assertEquals(10, AdaptiveGraphics.drawDistanceFor(20, 4));
        // Above 512 -> 512, including level 0.
        assertEquals(512, AdaptiveGraphics.drawDistanceFor(513, 0));
        assertEquals(512, AdaptiveGraphics.drawDistanceFor(700, 1));
        assertEquals(512, AdaptiveGraphics.drawDistanceFor(1024, 0));
        assertEquals(512, AdaptiveGraphics.drawDistanceFor(1024, 3));
        // Exact bounds pass through.
        assertEquals(10, AdaptiveGraphics.drawDistanceFor(10, 0));
        assertEquals(512, AdaptiveGraphics.drawDistanceFor(512, 0));
        // Graded levels inside the cap.
        assertEquals(128, AdaptiveGraphics.drawDistanceFor(128, 0));
        assertEquals(102, AdaptiveGraphics.drawDistanceFor(128, 1));
        assertEquals(83, AdaptiveGraphics.drawDistanceFor(128, 2));
        assertEquals(64, AdaptiveGraphics.drawDistanceFor(128, 3));
        assertEquals(45, AdaptiveGraphics.drawDistanceFor(128, 4));
        assertEquals(410, AdaptiveGraphics.drawDistanceFor(512, 1));
        assertEquals(333, AdaptiveGraphics.drawDistanceFor(512, 2));
        assertEquals(256, AdaptiveGraphics.drawDistanceFor(512, 3));
        assertEquals(179, AdaptiveGraphics.drawDistanceFor(512, 4));
        assertEquals(358, AdaptiveGraphics.drawDistanceFor(1024, 4));
    }

    @Test public void generationDisplayPacedNotUncapped() throws Exception {
        // Real cap = panel/2, presented x2 targets full panel.
        assertEquals(30, RenderSettings.generationRealCap(60.0f));
        assertEquals(45, RenderSettings.generationRealCap(90.0f));
        assertEquals(60, RenderSettings.generationRealCap(120.0f));
        assertEquals(72, RenderSettings.generationRealCap(144.0f));
        // Unknown refresh fails open to uncapped (0).
        assertEquals(0, RenderSettings.generationRealCap(0.0f));
        assertEquals(0, RenderSettings.generationRealCap(Float.NaN));
        // Pacing intervals for display-paced caps; tiers exact.
        assertEquals(22L, RenderSettings.frameIntervalMs(45));
        assertEquals(14L, RenderSettings.frameIntervalMs(72));
        assertEquals(33L, RenderSettings.frameIntervalMs(30));
        assertEquals(16L, RenderSettings.frameIntervalMs(60));
        assertEquals(45, RenderSettings.snapEffectiveFrameCap(45));
        assertEquals(72, RenderSettings.snapEffectiveFrameCap(72));
        assertEquals(30, RenderSettings.snapEffectiveFrameCap(121));
        // Heat detector stays OFF; payoff guard remains.
        String ctl = read("../app/src/main/java/com/lumiyaviewer/lumiya/"
                + "ui/render/ZeroFgPresenterController.java");
        assertFalse(ctl.contains("getCurrentThermalStatus"));
        assertTrue(ctl.contains("heat detector OFF"));
        assertTrue(ctl.contains("not keeping up"));
        // Adaptive summary cap text in code as well as XML;
        // unchanged-triple reapply guard present.
        String sf = read("../app/src/main/java/com/lumiyaviewer/lumiya/"
                + "ui/settings/SettingsFragment.java");
        assertTrue(sf.contains("draw distance capped 10-512 m"));
        String wa = read("../app/src/main/java/com/lumiyaviewer/lumiya/"
                + "ui/render/WorldViewActivity.java");
        assertTrue(wa.contains("lastAdaptiveSignature"));
        assertTrue(wa.contains("effectiveFrameCap(displayRefreshHz())"));
    }
}
