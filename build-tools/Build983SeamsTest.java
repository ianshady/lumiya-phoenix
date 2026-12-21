import static org.junit.Assert.*;
import org.junit.Test;
import java.nio.file.*;
import com.lumiyaviewer.lumiya.render.ZeroFgFrameSink;

/* BUILD 9.83 ZeroFG presenter pacing, superseded by 9.84.
 * 9.83 put the hidden GL surface at eglSwapInterval(0) with Vulkan
 * FIFO as single pacer; the device verdict was still 50% FPS drop,
 * and the 9.83-diag timing log convicted the synchronous native
 * submit on the GL thread (18.9 ms/frame, 61% of interval), not
 * the GL swap. BUILD 9.84 therefore removes the interval-0
 * machinery entirely: GL interval stays 1, a dedicated native
 * presenter thread owns FIFO pacing, ring absorbs phase. This
 * test pins the 9.84 invariant so interval-0 cannot creep back.
 * Rig-verified only; device verdict pending. */
public class Build983SeamsTest {
    private static String read(String rel) throws Exception {
        return new String(Files.readAllBytes(
            Paths.get("../" + rel)), "UTF-8");
    }
    private static final String JAVA =
        "app/src/main/java/com/lumiyaviewer/lumiya/";

    @Test public void glIntervalAlwaysOne() {
        assertEquals(1, ZeroFgFrameSink.glSwapInterval(true));
        assertEquals(1, ZeroFgFrameSink.glSwapInterval(false));
    }

    @Test public void intervalZeroMachineryRemoved() throws Exception {
        String sink = read(JAVA + "render/ZeroFgFrameSink.java");
        assertFalse(sink.contains("EGL14.eglSwapInterval"));
        assertFalse(sink.contains("disableGlSwapPacing"));
        assertFalse(sink.contains("restoreGlSwapPacing"));
        assertFalse(sink.contains("onSurfaceRecreated"));
        String r = read(JAVA + "render/WorldViewRenderer.java");
        assertFalse(r.contains("sink.onSurfaceRecreated();"));
    }

    @Test public void teardownAcksBeforeClose() throws Exception {
        String c = read(JAVA + "ui/render/ZeroFgPresenterController.java");
        int detach = c.indexOf("glView.setZeroFgFrameSink(null,");
        int close = c.indexOf("closePresenter(closing);");
        assertTrue(detach >= 0 && close > detach);
        String v = read(JAVA + "ui/render/WorldSurfaceView.java");
        assertTrue(v.contains("onDetached.run();"));
    }

    @Test public void failOpenAndDefaultOffUnchanged() throws Exception {
        assertTrue(ZeroFgFrameSink.gateOpen(true, true, true, true));
        assertFalse(ZeroFgFrameSink.gateOpen(false, true, true, true));
        String perf = read("app/src/main/res/xml/preferences_3d_perf.xml");
        assertTrue(perf.contains("android:key=\"gl_zerofg_presenter\""));
        assertTrue(perf.contains("android:defaultValue=\"false\""));
        String sink = read(JAVA + "render/ZeroFgFrameSink.java");
        assertTrue(sink.contains("catch (Throwable t)"));
        assertTrue(sink.contains("listener.onFailure"));
    }
}
