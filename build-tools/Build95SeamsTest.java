import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.lumiyaviewer.lumiya.render.caps.GpuCapabilities;
import com.lumiyaviewer.lumiya.render.spatial.SpatialIndex;
import com.lumiyaviewer.lumiya.ui.render.WorldSurfaceView;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/**
 * BUILD 9.5-diag rig proof for the Advanced-toggle faults
 * (Nessa 2026-12-10: Advanced OFF = blue/blank world;
 * Advanced back ON = shredded avatars).
 *
 * Desk A: the published 7.9 basic-context fix was ABSENT
 * from the diag line -- WorldViewRenderer.createContext
 * unconditionally created an ES 3.0 context, so the basic
 * ES 1.x fixed-function path drew into a context with no
 * fixed-function pipeline and only the clear colour
 * rendered. 9.5 ports the 7.9 fix exactly (basic sessions
 * attempt ES 1.x first via the shouldAttemptEs3Context
 * seam, fall through to ES3 on failure, Advanced path
 * unchanged).
 *
 * Desk B: SpatialIndex.DisableObjectIndex nulled the
 * singleton index routing unconditionally. A toggle
 * restarts the activity; the new surface enables its
 * index, then the superseded activity's renderer shutdown
 * nulled the LIVE session's routing, so object/avatar
 * updates stopped reaching the new draw list. 9.5
 * identity-guards the clear (TextureMemoryTracker
 * precedent), staged as disable-ignored for a superseded
 * renderer.
 *
 * Honest shape: createContext cannot execute in the
 * sandbox (native EGL), so the seam truth table runs at
 * runtime and the wiring is pinned on production source
 * (BasicRenderContextTest precedent). Actual basic-path
 * pixels and a clean scene after toggling are
 * device-graded.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class Build95SeamsTest {

    private static String source(String rel) throws Exception {
        return new String(Files.readAllBytes(Paths.get(
                System.getProperty("user.dir"), "..", rel)),
                StandardCharsets.UTF_8);
    }

    @Test
    public void contextSeamTruthTable() {
        assertTrue("advanced attempts ES3",
                GpuCapabilities.shouldAttemptEs3Context(true));
        assertFalse("basic does not attempt ES3 first",
                GpuCapabilities.shouldAttemptEs3Context(false));
    }

    @Test
    public void createContextWiringPinned() throws Exception {
        String s = source("app/src/main/java/com/lumiyaviewer/lumiya"
                + "/render/WorldViewRenderer.java");
        int seam = s.indexOf(
                "if (!GpuCapabilities.shouldAttemptEs3Context(this.requestGL20))");
        int es1 = s.indexOf("EGL_CONTEXT_CLIENT_VERSION, 1,");
        int es3 = s.indexOf("EGL_CONTEXT_CLIENT_VERSION, 3,");
        assertTrue("seam consulted with requestGL20", seam >= 0);
        assertTrue("ES1 attempt present", es1 > seam);
        assertTrue("ES1 precedes ES3 (fall-through retained)",
                es3 > es1);
        assertTrue("ES1 success stores createdGL30=false",
                s.substring(es1, es3).contains("this.createdGL30 = false;"));
    }

    @Test
    public void indexClearGuardTruthTable() throws Exception {
        Method m = SpatialIndex.class.getDeclaredMethod(
                "shouldClearIndex", Object.class, Object.class);
        m.setAccessible(true);
        Object live = new Object();
        Object superseded = new Object();
        assertEquals(Boolean.TRUE, m.invoke(null, live, live));
        assertEquals(Boolean.TRUE, m.invoke(null, null, superseded));
        assertEquals(Boolean.FALSE,
                m.invoke(null, live, superseded));
    }

    @Test
    public void basicConfigSeamTruthTable() throws Exception {
        Method m = WorldSurfaceView.class.getDeclaredMethod(
                "isBasicConfig", int.class, int.class, int.class);
        m.setAccessible(true);
        // ES1 bit + window bit + depth: accepted.
        assertEquals(Boolean.TRUE, m.invoke(null, 1, 4, 24));
        assertEquals(Boolean.TRUE, m.invoke(null, 1 | 4 | 64, 4, 16));
        // ES2/ES3-only renderable (the Mali-class default
        // config that defeats the 7.9 ES1 attempt): rejected.
        assertEquals(Boolean.FALSE, m.invoke(null, 4, 4, 24));
        assertEquals(Boolean.FALSE, m.invoke(null, 64, 4, 24));
        assertEquals(Boolean.FALSE, m.invoke(null, 0, 4, 24));
        // No window surface / no depth: rejected.
        assertEquals(Boolean.FALSE, m.invoke(null, 1, 1, 24));
        assertEquals(Boolean.FALSE, m.invoke(null, 1, 4, 0));
        Method score = WorldSurfaceView.class.getDeclaredMethod(
                "basicConfigScore", int.class, int.class, int.class,
                int.class, int.class, int.class);
        score.setAccessible(true);
        int full = (Integer) score.invoke(null, 8, 8, 8, 8, 24, 8);
        int lean = (Integer) score.invoke(null, 5, 6, 5, 0, 16, 0);
        assertTrue("RGBA8888/depth24/stencil preferred", full > lean);
    }

    @Test
    public void basicChooserPinned() throws Exception {
        String surf = source("app/src/main/java/com/lumiyaviewer/lumiya"
                + "/ui/render/WorldSurfaceView.java");
        assertTrue("chooser set only on basic path",
                surf.contains("if (!this.wantGL20) {\n            setEGLConfigChooser"));
    }

    @Test
    public void disableIndexGuardWiringPinned() throws Exception {
        String s = source("app/src/main/java/com/lumiyaviewer/lumiya"
                + "/render/spatial/SpatialIndex.java");
        int guard = s.indexOf("if (!shouldClearIndex(heldObject, obj))");
        int nulling = s.indexOf("this.objectIndex = null;");
        assertTrue("guard present", guard >= 0);
        assertTrue("guard precedes the nulling (early return)",
                nulling > guard
                        && s.substring(guard, nulling).contains("return;"));
    }
}
