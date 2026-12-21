import static org.junit.Assert.*;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import java.nio.file.*;

/* BUILD 9.87: 9.86 full-quality Zero engine watchdog-stopped the
 * presenter at x2/x3/x4 on device (9.85 ReallyZero ran). Engine
 * reverts to proven ReallyZero tiers with runtime fallback,
 * fp16/subgroup reporting back to 9.85 state, per-context outputs,
 * deeper swapchain, stale-view callback identity, watchdog
 * degrade stages. Default OFF unchanged. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, manifest = Config.NONE)
public class Build987SeamsTest {
    private static String read(String p) throws Exception {
        return new String(Files.readAllBytes(Paths.get(p)), "UTF-8");
    }
    private static String cpp() throws Exception {
        return read("../app/src/main/cpp/zerofg_presenter.cpp");
    }
    @Test public void provenEngineOnly() throws Exception {
        String c = cpp();
        assertFalse(c.contains("Mode::kZero,"));
        assertTrue(c.contains("Mode::kReallyZero,"));
        assertTrue(c.contains("p.genTier == 0 ? ::zerofg::Backend::kAuto"));
        assertTrue(c.contains("::zerofg::Backend::kCompat"));
        // fp16 neither enabled nor reported (9.85 proven state)
        assertFalse(c.contains("enable12")); // no Vulkan 1.2 chain (9.85 state)
        assertTrue(c.contains("shader_float16_enabled = false"));
        assertFalse(c.contains("subgroup_min_size ="));
    }
    @Test public void runtimeFallback() throws Exception {
        String c = cpp();
        assertTrue(c.contains("requestGenerationFallback(p)"));
        assertTrue(c.contains("genFallbackRequested.exchange(false)"));
        assertTrue(c.contains("ZeroFG engine fallback to ReallyZero Compat"));
        assertTrue(c.contains("nativeFallbackGeneration"));
        assertTrue(c.contains("nativeDisableGeneration"));
        String sink = read("../app/src/main/java/com/lumiyaviewer/lumiya/render/ZeroFgFrameSink.java");
        assertTrue(sink.contains("presenter.fallbackGeneration()"));
        assertTrue(sink.contains("presenter.disableGeneration()"));
        assertTrue(sink.contains("watchdogStage < 2"));
    }
    @Test public void phaseHardening() throws Exception {
        String c = cpp();
        assertTrue(c.contains("VkImage genOutput[5]"));
        assertTrue(c.contains("p.genOutput[ctx]"));
        assertFalse(c.contains("genMultiplier + 2")); // swapchain min+1 retained
        // x3/x4 phases and caps retained from 9.86
        assertTrue(c.contains("(float)ph / (float)mult"));
        assertTrue(c.contains("acquireSem3"));
        assertTrue(c.contains("acquireSem4"));
    }
    @Test public void staleViewCallbacksIgnored() throws Exception {
        String ctl = read("../app/src/main/java/com/lumiyaviewer/lumiya/ui/render/ZeroFgPresenterController.java");
        assertTrue(ctl.contains("if (view != vulkanView) return;"));
        assertTrue(ctl.contains("if (presenter != owner) return;"));
        // changed config clears prior session failure
        assertTrue(ctl.contains("sessionFailed = false;"));
    }
    @Test public void watchdogSeamUnchanged() {
        assertFalse(com.lumiyaviewer.lumiya.render.ZeroFgFrameSink
            .watchdogExpired(0, 1999, 5));
        assertTrue(com.lumiyaviewer.lumiya.render.ZeroFgFrameSink
            .watchdogExpired(0, 2000, 5));
        assertFalse(com.lumiyaviewer.lumiya.render.ZeroFgFrameSink
            .watchdogExpired(0, 5000, 0));
    }
    @Test public void capSnapAndFpsPair() throws Exception {
        // x3/x4 real caps survive the renderer setter
        assertEquals(20, com.lumiyaviewer.lumiya.ui.render.RenderSettings.snapEffectiveFrameCap(20));
        assertEquals(15, com.lumiyaviewer.lumiya.ui.render.RenderSettings.snapEffectiveFrameCap(15));
        assertEquals(30, com.lumiyaviewer.lumiya.ui.render.RenderSettings.snapFrameCap(20));
        String sink = read("../app/src/main/java/com/lumiyaviewer/lumiya/render/ZeroFgFrameSink.java");
        assertTrue(sink.contains("realPresentedFps"));
        assertTrue(sink.contains("generationRecentlyActive"));
        assertTrue(sink.contains("genInitInProgress"));
        String act = read("../app/src/main/java/com/lumiyaviewer/lumiya/ui/render/WorldViewActivity.java");
        assertTrue(act.contains("realPresentedFps()"));
    }
    @Test public void defaultOffUnchanged() throws Exception {
        String perf = read("../app/src/main/res/xml/preferences_3d_perf.xml");
        assertTrue(perf.contains("android:key=\"gl_zerofg_generation\""));
        assertFalse(perf.contains("gl_zerofg_generation\" android:defaultValue=\"true\""));
        assertFalse(perf.contains("gl_zerofg_multiplier")); // 9.88 x2 only
        assertTrue(perf.contains("gl_adaptive_graphics"));
    }
}
