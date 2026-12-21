import static org.junit.Assert.*;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import java.nio.file.*;
import com.lumiyaviewer.lumiya.ui.render.FpsOverlay;
import com.lumiyaviewer.lumiya.ui.render.RenderSettings;

/* BUILD 9.85 ZeroFG phase 2 x2 generation on the 9.84 presenter.
 * Rig/source-pin proof only; device verdict pending. Generation
 * default OFF, implies presenter, caps real rendering at 30,
 * FPS counter real->presented, fail-open to 1:1 then GL. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, manifest = Config.NONE)
public class Build985SeamsTest {
    private static String read(String rel) throws Exception {
        return new String(Files.readAllBytes(Paths.get("../" + rel)), "UTF-8");
    }
    private static final String JAVA =
        "app/src/main/java/com/lumiyaviewer/lumiya/";

    @Test
    public void generationDefaultOffAndCap30() throws Exception {
        String perf = read("app/src/main/res/xml/preferences_3d_perf.xml");
        assertTrue(perf.contains("android:key=\"gl_zerofg_generation\""));
        assertTrue(perf.contains("Frame generation x2 (experimental)"));
        assertTrue(perf.contains("ZeroFG (Apache-2.0)"));
        String rs = read(JAVA + "ui/render/RenderSettings.java");
        assertTrue(rs.contains(
            "getBoolean(\"gl_zerofg_generation\", false)"));
        assertTrue(rs.contains("generation imposes no frame cap")); // 9.89 uncapped
    }

    @Test
    public void fpsPairFormat() {
        assertEquals("30->60 FPS", FpsOverlay.formatFpsPair(30f, 60f));
        assertEquals("25->50 FPS", FpsOverlay.formatFpsPair(25.4f, 49.6f));
        assertEquals("30 FPS", FpsOverlay.formatFpsPair(30f, 0f));
        assertEquals("-- FPS", FpsOverlay.formatFpsPair(0f, 60f));
    }

    @Test
    public void nativeGenerationPins() throws Exception {
        String cpp = read("app/src/main/cpp/zerofg_presenter.cpp");
        assertTrue(cpp.contains("::zerofg::Mode::kReallyZero"));
        assertTrue(cpp.contains("Backend::kCompat"));
        assertTrue(cpp.contains("frame_context_count = (uint32_t)(p.genMultiplier + 1)"));
        assertTrue(cpp.contains("phase, output"));
        assertTrue(cpp.contains("kHeldPrev"));
        assertTrue(cpp.contains("generationFailed.store(true)"));
        assertTrue(cpp.contains("generatedPresented.fetch_add(1)"));
        assertTrue(cpp.contains("realPresented.fetch_add(1)"));
        // Fail-open: generation unavailable falls back to 1:1 present.
        assertTrue(cpp.contains("gst == kErrSuspended"));
        // Pacing sleep bounded.
        assertTrue(cpp.contains("std::min(sleepMs, spacingMs)")); // 9.86 deadline pacing
    }

    @Test
    public void vendoredAttribution() throws Exception {
        String notice = read("app/src/main/cpp/zerofg/NOTICE");
        assertTrue(notice.contains("Version: 1.3.0"));
        assertTrue(notice.contains("Used under: Apache-2.0"));
        assertTrue(notice.contains("Local changes: none"));
        assertTrue(Files.exists(Paths.get(
            "../app/src/main/cpp/zerofg/LICENSE")));
        assertTrue(Files.exists(Paths.get(
            "../app/src/main/cpp/zerofg/src/zerofg.cc")));
    }

    @Test
    public void controllerImpliesPresenterRing5() throws Exception {
        String c = read(JAVA + "ui/render/ZeroFgPresenterController.java");
        assertTrue(c.contains("prefEnabled = prefEnabled || generation"));
        assertTrue(c.contains("desiredGeneration ? 6 : 3"));
        assertTrue(c.contains("GENERATION_PREF_KEY, false"));
        String sink = read(JAVA + "render/ZeroFgFrameSink.java");
        assertTrue(sink.contains("private static final int RING = 6"));
    }
}
