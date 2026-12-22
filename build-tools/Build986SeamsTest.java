import static org.junit.Assert.*;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import java.nio.file.*;

/* BUILD 9.86 ZeroFG shimmer tuning: full-quality Zero engine first,
 * ReallyZero fallback tiers, fp16/subgroup capabilities reported only
 * as enabled, deadline pacing with backlog catch-up, no interpolation
 * across stall/teleport gaps. Default OFF unchanged. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, manifest = Config.NONE)
public class Build986SeamsTest {
    private static String cpp() throws Exception {
        return new String(Files.readAllBytes(Paths.get(
            "../app/src/main/cpp/zerofg_presenter.cpp")), "UTF-8");
    }
    @Test public void qualityEngineFirstWithFallbacks() throws Exception {
        String c = cpp();
        // BUILD 9.87 superseded: full Zero watchdog-stopped on
        // device; proven ReallyZero tiers are the runtime order.
        assertFalse(c.contains("Mode::kZero,"));
        assertTrue(c.contains("Mode::kReallyZero,"));
    }
    @Test public void capabilitiesHonest() throws Exception {
        String c = cpp();
        // BUILD 9.87 superseded: fp16/subgroup reporting reverted
        // to the 9.85 proven state.
        assertFalse(c.contains("enable12")); // no Vulkan 1.2 chain (9.85 state)
        assertTrue(c.contains("shader_float16_enabled = false"));
    }
    @Test public void pacingAndGapSkip() throws Exception {
        String c = cpp();
        assertTrue(c.contains("frameIntervalMs > 100.0) gen = false"));
        assertTrue(c.contains("backlog = !p->frameQueue.empty()"));
        assertTrue(c.contains("p->intervalMsEma / mult, 6.0, 50.0")); // 9.88 spacing
        assertTrue(c.contains("seedPrev"));
    }
    @Test public void multiplierCapsAndPhases() throws Exception {
        String rs = new String(Files.readAllBytes(Paths.get(
            "../app/src/main/java/com/lumiyaviewer/lumiya/ui/render/RenderSettings.java")), "UTF-8");
        assertTrue(rs.contains("snapZeroFgMultiplier"));
        assertTrue(rs.contains("generation is display-paced")); // 9.92 heat fix
        assertTrue(rs.contains("if (cap == 20) return 50L"));
        assertTrue(rs.contains("if (cap == 15) return 66L"));
        String c = cpp();
        assertTrue(c.contains("(float)ph / (float)mult"));
        assertTrue(c.contains("acquireSem3"));
        assertTrue(c.contains("acquireSem4"));
        String perf = new String(Files.readAllBytes(Paths.get(
            "../app/src/main/res/xml/preferences_3d_perf.xml")), "UTF-8");
        assertFalse(perf.contains("gl_zerofg_multiplier")); // 9.88 x2 only
        assertTrue(perf.contains("Frame generation x2"));
    }
    @Test public void adaptiveHysteresis() throws Exception {
        // BUILD 9.88 graded levels replace binary floor.
        com.lumiyaviewer.lumiya.ui.render.AdaptiveGraphics a =
            new com.lumiyaviewer.lumiya.ui.render.AdaptiveGraphics();
        a.reset(0);
        assertEquals(1, a.sample(10f, 30f, 3000)); // 9.89 grace 2s, engage step2
        assertEquals(3, a.sample(10f, 30f, 6000)); // level changed step2
        assertEquals(4, a.level());
        assertTrue(a.isFloored());
        int r = 0;
        // BUILD 9.92 anti-flap release dwell: full release
        // from L4 takes ~4 x (5 samples + 8 s dwell).
        for (int i = 0; i < 45; i++) r = a.sample(30f, 30f, 11000 + i * 1000L);
        assertEquals(0, a.level());
        assertFalse(a.isFloored());
        a.reset(100000);
        for (int i = 0; i < 5; i++)
            assertEquals(0, a.sample(27f, 30f, 106000 + i * 1000L));
        String go = new String(Files.readAllBytes(Paths.get(
            "../app/src/main/java/com/lumiyaviewer/lumiya/GlobalOptions.java")), "UTF-8");
        assertTrue(go.contains("applyAdaptiveLevel"));
        assertTrue(go.contains("gl_adaptive_graphics"));
        assertFalse(go.contains("avatarCountLimit ="));
    }
    @Test public void defaultOffUnchanged() throws Exception {
        String perf = new String(Files.readAllBytes(Paths.get(
            "../app/src/main/res/xml/preferences_3d_perf.xml")), "UTF-8");
        assertTrue(perf.contains("android:key=\"gl_zerofg_generation\""));
        assertFalse(perf.contains("gl_zerofg_generation\" android:defaultValue=\"true\""));
    }
}
