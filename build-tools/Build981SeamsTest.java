import static org.junit.Assert.*;
import org.junit.Test;
import java.nio.file.*;
import com.lumiyaviewer.lumiya.render.GlowPass;
import com.lumiyaviewer.lumiya.ui.render.RenderSettings;

/* BUILD 9.81 FPS round. Desks ~/workspace/fps-desk/.
 * Symptom: 25-40 FPS tex256/res50%, movement lower,
 * settings help less. CPU-bound plateau; fixes:
 * pacing deadline, glow blur long-axis + outfit filter,
 * physics compose skip, particle single draw, loader
 * glFlush + completion budget. Device verdict pending. */
public class Build981SeamsTest {
    private static String read(String rel) throws Exception {
        return new String(Files.readAllBytes(
            Paths.get("../" + rel)), "UTF-8");
    }
    private static final String JAVA =
        "app/src/main/java/com/lumiyaviewer/lumiya/";

    @Test public void pacingDeadlineIsMonotonic() {
        long ms = 1000000L;
        // cap30: deadline advances exactly 33ms/frame
        long d = RenderSettings.frameDeadlineNs(0, 1000*ms, 30);
        assertEquals(1000*ms, d); // first frame rebases
        d = RenderSettings.frameDeadlineNs(d, 1005*ms, 30);
        assertEquals(1033*ms, d);
        assertEquals(28*ms, RenderSettings.frameSleepNs(d, 1005*ms));
        // heavy frame past deadline: rebase, no catch-up burst
        d = RenderSettings.frameDeadlineNs(d, 1200*ms, 30);
        assertEquals(1200*ms, d);
        assertEquals(0L, RenderSettings.frameSleepNs(d, 1200*ms));
        // cap60 = 16ms, cap0 = no limiter
        assertEquals(1016*ms,
            RenderSettings.frameDeadlineNs(1000*ms, 1001*ms, 60));
        assertEquals(5000*ms,
            RenderSettings.frameDeadlineNs(1000*ms, 5000*ms, 0));
        // simulate 300 light frames at cap30: cadence
        // must be uniform 33ms (old code alternated
        // 33/16.7 -> ~40fps displayed)
        long prev = 0, now = 0;
        for (int i = 0; i < 300; i++) {
            long dl = RenderSettings.frameDeadlineNs(prev, now, 30);
            if (i > 0) assertEquals(33*ms, dl - prev);
            prev = dl; now = dl + 5*ms; // 5ms work
        }
    }

    @Test public void glowBlurCapsLongAxis() {
        // BUILD 9.94: cap scales with surface (long/3, 320..512)
        // so 50% render scale actually cuts blur vs 75%.
        int[] land = GlowPass.blurSize(1170, 540);
        assertEquals(390, land[0]);
        assertTrue(land[1] >= 179 && land[1] <= 181);
        int[] port = GlowPass.blurSize(540, 1170);
        assertEquals(390, port[1]);
        assertTrue(port[0] >= 179 && port[0] <= 181);
        int[] hi = GlowPass.blurSize(810, 1755);
        assertEquals(512, hi[1]);
        // portrait pixels now ~= landscape (was 4.7x)
        assertTrue(Math.abs(port[0]*port[1] - land[0]*land[1])
            < land[0]*land[1] / 10);
        int[] small = GlowPass.blurSize(320, 240);
        assertEquals(320, small[0]); assertEquals(240, small[1]);
    }

    @Test public void glowSourceFiltersOutfitAndPass2()
            throws Exception {
        String s = read(JAVA + "render/avatar/DrawableAttachments.java");
        assertTrue(s.contains("renderContext.glowSourcePass\n                        && !obj.hasGlowFace()"));
        assertTrue(s.contains("!renderContext.glowSourcePass) {\n                        renderContext.setupRiggedMeshProgram(false)") || s.contains("(drawFlags & 2) != 0 && !renderContext.glowSourcePass"));
        assertTrue(s.contains("(drawFlags20 & 2) != 0 && !renderContext.glowSourcePass"));
        String fsh = read("app/src/main/assets/shaders/glow.fsh");
        assertTrue(fsh.contains("uTexelStep.x == 0.0"));
    }

    @Test public void physicsSkipsUnchangedCompose()
            throws Exception {
        String s = read(JAVA + "render/avatar/DrawableAvatar.java");
        assertTrue(s.contains("offsetsChanged"));
        assertTrue(s.contains("physicsOffsetsBefore"));
        // second compose only inside offsetsChanged gate:
        int gate = s.indexOf("if (offsetsChanged) {");
        int compose = s.indexOf("skel.UpdateGlobalPositions", gate);
        assertTrue(gate > 0 && compose > gate);
    }

    @Test public void particleSingleDrawAndLoaderBudget()
            throws Exception {
        String p = read(JAVA + "render/ParticleRenderer.java");
        assertTrue(p.contains("BUILD 9.81: textured groups drew twice"));
        // exactly one main-range draw in GL20 path segment
        String seg = p.substring(p.indexOf("BUILD 9.81: textured"),
            p.indexOf("int gi2 = 0;"));
        assertEquals(1, seg.split("glDrawElements").length - 1);
        String q = read(JAVA + "render/glres/GLAsyncLoadQueue.java");
        assertTrue(q.contains("GLES10.glFlush();"));
        assertFalse(q.contains("GLES10.glFinish();"));
        assertTrue(q.contains("done >= maxDone"));
    }

    @Test public void rotationPopInSpatialThread()
            throws Exception {
        // Frustum rebuild must not sit on the pausable
        // PrimCompute thread (responsive mode pauses it
        // while rotating -> cached content pops late).
        String s = read(JAVA + "render/spatial/SpatialObjectIndex.java");
        assertTrue(s.contains("new WeakExecutor(\"SpatialIndex\", 1)"));
        assertTrue(s.contains("spatialExecutor.execute(this.drawListUpdateTask)"));
        assertTrue(s.contains("spatialExecutor.execute(this.objectsUpdateTask)"));
        assertFalse(s.contains("PrimComputeExecutor.INSTANCE"));
        String w = read(JAVA + "render/WorldViewRenderer.java");
        assertTrue(w.contains("MIN_DRAW_LIST_UPDATE_INTERVAL = 33"));
    }

    @Test public void pacingStampedAfterSleep() throws Exception {
        String s = read(JAVA + "render/WorldViewRenderer.java");
        int sleep = s.indexOf("Thread.sleep(sleepNs");
        int stamp = s.indexOf("this.previousFrameTime = currentTimeMillis;", sleep);
        assertTrue(sleep > 0 && stamp > sleep);
        assertFalse(s.contains("frameSleepMs(elapsed"));
    }
}
