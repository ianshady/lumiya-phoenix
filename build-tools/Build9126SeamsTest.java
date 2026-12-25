import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;
import com.lumiyaviewer.lumiya.render.spatial.OcclusionCull;
import java.nio.file.Files;
import java.nio.file.Paths;

/* BUILD 9.126 seams: conservative software occlusion
 * culling. Per-frame recompute, no retained hidden
 * state: invisible -> visible rez on the next frame
 * check. Fail-open everywhere. No far-object
 * impostors (deleted feature stays removed).
 * Rig only; device verdict pending. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, manifest = Config.NONE)
public class Build9126SeamsTest {
    private static final String J =
        "../app/src/main/java/com/lumiyaviewer/lumiya/";
    private static String src(String p) throws Exception {
        return new String(Files.readAllBytes(
            Paths.get(J + p)), "UTF-8");
    }
    private static void pin(String body, String needle) {
        assertTrue("missing: " + needle, body.contains(needle));
    }

    /* Perspective MVP, camera at origin looking -Z,
     * near 0.5 far 100, column-major. */
    private static float[] mvp() {
        float[] m = new float[16];
        m[0] = 1.0f;
        m[5] = 1.0f;
        m[10] = -1.0101f;
        m[11] = -1.0f;
        m[14] = -1.005f;
        return m;
    }
    private static float[] box(float cx, float cy, float cz,
            float sx, float sy, float sz) {
        return new float[]{cx - sx / 2, cy - sy / 2,
            cz - sz / 2, cx + sx / 2, cy + sy / 2,
            cz + sz / 2};
    }
    private static float distSq(float[] b) {
        float cx = (b[0] + b[3]) / 2;
        float cy = (b[1] + b[4]) / 2;
        float cz = (b[2] + b[5]) / 2;
        return cx * cx + cy * cy + cz * cz;
    }
    private static boolean[] run(float[][] boxes,
            boolean[] exempt, boolean[] solid) {
        int n = boxes.length;
        float[] dist = new float[n];
        for (int i = 0; i < n; i++) dist[i] = distSq(boxes[i]);
        boolean[] culled = new boolean[n];
        OcclusionCull.compute(n, boxes, exempt, solid,
            dist, mvp(), culled, new float[n * 6],
            new boolean[n], new int[n]);
        return culled;
    }

    @Test public void eligibilityMatrix() {
        assertTrue(OcclusionCull.eligible(true, false));
        // toggle OFF = exact 9.125 path
        assertFalse(OcclusionCull.eligible(false, false));
        // exempt (picked/worn/media/anim/glow/...)
        assertFalse(OcclusionCull.eligible(true, true));
        assertFalse(OcclusionCull.eligible(false, true));
    }

    @Test public void fullyOccludedCulledPartialDrawn() {
        float[] wall = box(0, 0, -10, 10, 10, 0.5f);
        float[] behind = box(0, 0, -20, 2, 2, 2);
        float[] partial = box(9, 0, -20, 4, 2, 2);
        float[] inFront = box(0, 0, -5, 1, 1, 1);
        boolean[] culled = run(
            new float[][]{wall, behind, partial, inFront},
            new boolean[]{false, false, false, false},
            new boolean[]{true, false, false, false});
        assertFalse("occluder itself drawn", culled[0]);
        assertTrue("wholly behind wall culled", culled[1]);
        assertFalse("partially visible drawn", culled[2]);
        assertFalse("in front of wall drawn", culled[3]);
    }

    @Test public void immediateRezNextFrame() {
        float[] behind = box(0, 0, -20, 2, 2, 2);
        // frame 1: wall occludes
        boolean[] f1 = run(
            new float[][]{box(0, 0, -10, 10, 10, 0.5f),
                behind},
            new boolean[]{false, false},
            new boolean[]{true, false});
        assertTrue(f1[1]);
        // frame 2: occluder moved away -> drawn on
        // this very next check, no sticky state
        boolean[] f2 = run(
            new float[][]{box(60, 0, -10, 10, 10, 0.5f),
                behind},
            new boolean[]{false, false},
            new boolean[]{true, false});
        assertFalse("occluder moved: immediate rez",
            f2[1]);
        // frame 3: occluder turned non-solid (script
        // alpha / made invisible) -> drawn
        boolean[] f3 = run(
            new float[][]{box(0, 0, -10, 10, 10, 0.5f),
                behind},
            new boolean[]{false, false},
            new boolean[]{false, false});
        assertFalse("occluder invisible: rez", f3[1]);
        // frame 4: object itself moved into view
        boolean[] f4 = run(
            new float[][]{box(0, 0, -10, 10, 10, 0.5f),
                box(30, 0, -20, 2, 2, 2)},
            new boolean[]{false, false},
            new boolean[]{true, false});
        assertFalse("moved into view: rez", f4[1]);
        // frame 5: camera-side object exempt (picked)
        boolean[] f5 = run(
            new float[][]{box(0, 0, -10, 10, 10, 0.5f),
                behind},
            new boolean[]{false, true},
            new boolean[]{true, false});
        assertFalse("picked/exempt never culled", f5[1]);
    }

    @Test public void failOpenDoubtPaths() {
        float[] out = new float[6];
        // behind camera
        assertFalse(OcclusionCull.projectBox(
            box(0, 0, 10, 2, 2, 2), mvp(), out));
        // degenerate / inverted / null
        assertFalse(OcclusionCull.projectBox(
            new float[]{0, 0, -10, 0, 1, -9}, mvp(), out));
        assertFalse(OcclusionCull.projectBox(
            null, mvp(), out));
        assertFalse(OcclusionCull.projectBox(
            box(0, 0, -10, 2, 2, 2), null, out));
        // near-camera occludee never culled even
        // behind a nearer solid wall
        boolean[] culled = run(
            new float[][]{box(0, 0, -1.2f, 4, 4, 0.2f),
                box(0, 0, -1.8f, 0.5f, 0.5f, 0.5f)},
            new boolean[]{false, false},
            new boolean[]{true, false});
        assertFalse(culled[1]);
        // small occluder below area floor occludes
        // nothing
        boolean[] c2 = run(
            new float[][]{box(0, 0, -10, 0.5f, 0.5f, 0.5f),
                box(0, 0, -20, 0.4f, 0.4f, 0.4f)},
            new boolean[]{false, false},
            new boolean[]{true, false});
        assertFalse(c2[1]);
        // depth margin: coplanar-ish behind wall
        // (touching) is drawn, not culled
        boolean[] c3 = run(
            new float[][]{box(0, 0, -10, 10, 10, 0.5f),
                box(0, 0, -10.4f, 2, 2, 0.5f)},
            new boolean[]{false, false},
            new boolean[]{true, false});
        assertFalse("touching depth drawn", c3[1]);
    }

    @Test public void countersRotate() {
        OcclusionCull.beginFrame();
        long tested0 = OcclusionCull.totalTested;
        long culled0 = OcclusionCull.totalCulled;
        run(new float[][]{box(0, 0, -10, 10, 10, 0.5f),
                box(0, 0, -20, 2, 2, 2)},
            new boolean[]{false, false},
            new boolean[]{true, false});
        OcclusionCull.beginFrame();
        assertEquals(1, OcclusionCull.lastFrameCulled);
        assertTrue(OcclusionCull.lastFrameTested >= 1);
        assertEquals(1, OcclusionCull.lastFrameOccluders);
        assertEquals(culled0 + 1,
            OcclusionCull.totalCulled);
        assertTrue(OcclusionCull.totalTested > tested0);
    }

    @Test public void wiringPins() throws Exception {
        String occ = src("render/spatial/OcclusionCull.java");
        pin(occ, "retained hidden");
        pin(occ, "MAX_OCCLUDERS");
        pin(occ, "SHRINK");
        String renderer = src("render/WorldViewRenderer.java");
        pin(renderer, "computeOcclusionCulled");
        pin(renderer, "occlusionCulled9126");
        pin(renderer, "occlusionCulled9126b");
        pin(renderer, "OcclusionCull.beginFrame()");
        // toggle OFF = exact 9.125 path (null culled set)
        pin(renderer, ".occlusionCullingEnabled");
        String obj = src("render/DrawableObject.java");
        pin(obj, "occlusionExempt");
        pin(obj, "occlusionSolid");
        pin(obj, "occlusionBox");
        pin(obj, "isAnimatedLinkset()");
        pin(obj, "hasMediaFace()");
        pin(obj, "particleData");
        String prim = src("render/drawable/DrawablePrim.java");
        pin(prim, "solidOpaqueFaces");
        pin(prim, "isAlphaOpaque()");
        String opts = src("GlobalOptions.java");
        pin(opts, "occlusionCullingEnabled = true");
        pin(opts, "\"gl_occlusion_culling\", true");
        // deleted far-object impostors stay deleted
        for (String body : new String[]{occ, renderer,
                obj, prim, opts}) {
            assertFalse(body.contains("farObject"));
            assertFalse(body.contains("FarObject"));
        }
        // legacy sticky GPU occlusion stays uncalled
        assertFalse(renderer.contains("TestOcclusion("));
    }

    @Test public void settingsRowDefaultOn() throws Exception {
        String xml = new String(Files.readAllBytes(Paths.get(
            "../app/src/main/res/xml/preferences_3d_perf.xml")),
            "UTF-8");
        pin(xml, "Occlusion culling");
        pin(xml, "gl_occlusion_culling");
        int i = xml.indexOf("gl_occlusion_culling");
        assertTrue(xml.substring(i, i + 400)
            .contains("android:defaultValue=\"true\""));
        // beside draw-call batching in Scene detail
        assertTrue(xml.indexOf("gl_draw_batching") < i);
        assertTrue(i < xml.indexOf("max_particle_count"));
    }
}
