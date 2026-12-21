import static org.junit.Assert.*;
import org.junit.Test;
import java.nio.file.*;
import com.lumiyaviewer.lumiya.render.ZeroFgFrameSink;

/* BUILD 9.82 ZeroFG phase 1 presenter. Probe GO/GO on S24.
 * GLES renders as today; finished frame blit-copied to AHB
 * ring; Vulkan presents 1:1 above GL surface. Default OFF,
 * capability-gated, fail-open. No generation yet.
 * Device verdict pending. */
public class Build982SeamsTest {
    private static String read(String rel) throws Exception {
        return new String(Files.readAllBytes(
            Paths.get("../" + rel)), "UTF-8");
    }
    private static final String JAVA =
        "app/src/main/java/com/lumiyaviewer/lumiya/";

    @Test public void gateNeedsEveryTerm() {
        assertTrue(ZeroFgFrameSink.gateOpen(true, true, true, true));
        assertFalse(ZeroFgFrameSink.gateOpen(false, true, true, true));
        assertFalse(ZeroFgFrameSink.gateOpen(true, false, true, true));
        assertFalse(ZeroFgFrameSink.gateOpen(true, true, false, true));
        assertFalse(ZeroFgFrameSink.gateOpen(true, true, true, false));
    }

    @Test public void defaultOffEverywhere() throws Exception {
        String perf = read("app/src/main/res/xml/preferences_3d_perf.xml");
        assertTrue(perf.contains("android:key=\"gl_zerofg_presenter\""));
        assertTrue(perf.contains("android:defaultValue=\"false\""));
        String rs = read(JAVA + "ui/render/RenderSettings.java");
        assertTrue(rs.contains(
            "getBoolean(\"gl_zerofg_presenter\", false)"));
    }

    @Test public void hookIsMonoOnlyAndNullGated() throws Exception {
        String r = read(JAVA + "render/WorldViewRenderer.java");
        assertTrue(r.contains(
            "ZeroFgFrameSink sink = this.zeroFgSink;\n"
            + "        if (sink != null && this.zeroFgFrameDrawn)"));
        assertTrue(r.contains("this.zeroFgFrameDrawn = true;"));
        assertTrue(r.contains("sink.onContextLost();"));
    }

    @Test public void failOpenWiring() throws Exception {
        String c = read(JAVA + "ui/render/ZeroFgPresenterController.java");
        assertTrue(c.contains("setZOrderMediaOverlay(true)"));
        assertTrue(c.contains("autoUncheck"));
        assertTrue(c.contains("MARKER_KEY"));
        // cheap gate before native capability probe
        int gate = c.indexOf("isWantGL20() || !isArm64()");
        int probe = c.indexOf("ZeroFgPresenter.isCapable()");
        assertTrue(gate >= 0 && probe > gate);
        String sink = read(JAVA + "render/ZeroFgFrameSink.java");
        assertTrue(sink.contains("glBlitFramebuffer"));
        assertTrue(sink.contains("catch (Throwable t)"));
    }

    @Test public void noGenerationYet() throws Exception {
        String c = read(JAVA + "ui/render/ZeroFgPresenterController.java");
        assertTrue(c.contains("No frame generation in phase 1"));
        String act = read(JAVA + "ui/render/WorldViewActivity.java");
        assertTrue(act.contains("applyDesiredState("));
        assertTrue(act.contains("zeroFgController.stop("));
    }
}
