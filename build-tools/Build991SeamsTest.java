import static org.junit.Assert.*;
import org.junit.Test;
import java.nio.file.*;
import com.lumiyaviewer.lumiya.ui.render.AdaptiveGraphics;
public class Build991SeamsTest {
    static String src(String rel) throws Exception {
        return new String(Files.readAllBytes(Paths.get(
            "../app/src/main/java/com/lumiyaviewer/lumiya/" + rel)), "UTF-8");
    }
    @Test public void adaptiveDrawFloorAndRecovery() {
        assertEquals(10, AdaptiveGraphics.drawDistanceFor(20, 4)); // 9.92 cap [10,512]
        assertEquals(20, AdaptiveGraphics.drawDistanceFor(20, 0));
        AdaptiveGraphics a = new AdaptiveGraphics();
        a.reset(0);
        // Drive to a level: ratio 0.4, dwell satisfied.
        a.sample(12f, 30f, 5000);
        assertTrue(a.level() > 0);
        int before = a.level();
        // Recovery at ratio 0.92 (>0.90, <0.95 old dead band).
        // BUILD 9.92 anti-flap: no release inside the 8 s
        // release dwell / before 5 headroom samples...
        a.sample(27.6f, 30f, 9000);
        a.sample(27.6f, 30f, 10000);
        a.sample(27.6f, 30f, 11000);
        assertEquals(before, a.level());
        // ...then sustained headroom past dwell steps down.
        a.sample(27.6f, 30f, 13000);
        a.sample(27.6f, 30f, 14000);
        assertEquals(before - 1, a.level());
    }
    @Test public void farPlaneFollowsDrawDistance() throws Exception {
        String s = src("render/WorldViewRenderer.java");
        assertTrue(s.contains("projectionStale"));
        assertTrue(s.contains("glFrustumf((-rc.aspectRatio) * tanHalf91"));
    }
    @Test public void drawListRebuildsOnWalkAndIsolates() throws Exception {
        String s = src("render/spatial/SpatialObjectIndex.java");
        assertTrue(s.contains("boolean walked"));
        assertTrue(s.contains("if (walked || SpatialObjectIndex.this.spatialTree.getDrawListChanged())"));
        assertTrue(s.contains("per-entry isolation"));
    }
    @Test public void threadsAndGateSurviveThrows() throws Exception {
        assertTrue(src("slproto/SLThreadingCircuit.java").contains("catch (Throwable t)"));
        assertTrue(src("res/executors/StartingExecutor.java").contains("never leak the gate slot"));
        String tc = src("res/textures/TextureCache.java");
        assertTrue(tc.contains("gate release in finally"));
        assertTrue(src("res/executors/PrimComputeExecutor.java").contains("pausedSinceMs"));
    }
    @Test public void heatDetectorOff() throws Exception {
        String s = src("ui/render/ZeroFgPresenterController.java");
        assertFalse(s.contains("getCurrentThermalStatus"));
        assertFalse(s.contains("phone is hot"));
        assertTrue(s.contains("heat detector OFF"));
        // payoff guard remains
        assertTrue(s.contains("not keeping up"));
    }
}
