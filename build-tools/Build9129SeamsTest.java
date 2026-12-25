import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;
import com.lumiyaviewer.lumiya.GlobalOptions;
import com.lumiyaviewer.lumiya.render.DrawableObject;
import com.lumiyaviewer.lumiya.render.drawable.CrossObjectInstancing;
import com.lumiyaviewer.lumiya.render.spatial.DrawList;
import com.lumiyaviewer.lumiya.render.spatial.SpatialObjectIndex;
import com.lumiyaviewer.lumiya.render.spatial.SpatialTree;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/* BUILD 9.129 seams: (1) incremental spatial rebuild
 * after the ElvenMyst 9.128-dev scan (~5.7 rebuilds/s,
 * 1,020/178 s, object-cause dominant, ~120k object
 * updates -- every rebuild walked the whole tree and
 * recreated the whole visible list); (2) cross-object
 * instancing extending 9.125 batching across objects
 * (GL30 tier; GL20/basic exact prior path). Rig only;
 * device verdict pending. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, manifest = Config.NONE)
public class Build9129SeamsTest {
    private static final String J =
        "../app/src/main/java/com/lumiyaviewer/lumiya/";
    private static String src(String p) throws Exception {
        return new String(Files.readAllBytes(
            Paths.get(J + p)), "UTF-8");
    }
    private static void pin(String body, String needle) {
        assertTrue("missing: " + needle,
            body.contains(needle));
    }
    private static void noPin(String body, String needle) {
        assertFalse("must not contain: " + needle,
            body.contains(needle));
    }

    /* ---- spatial: incremental decision matrix ---- */
    @Test
    public void incrementalDecisionMatrix() {
        long now = 100_000L;
        /* Object cause, full 100 ms ago: incremental. */
        assertTrue(SpatialObjectIndex.incrementalDue(
            true, 0, false, now - 100, now));
        /* Forced (avatar limit/picked/tier) without a
         * frustum walk: incremental (finalize + picked
         * stamp keep it exact; Adaptive grading must
         * not force full rebuilds). */
        assertTrue(SpatialObjectIndex.incrementalDue(
            true, 2, false, now - 100, now));
        /* Toggle OFF: exact 9.128 full path. */
        assertFalse(SpatialObjectIndex.incrementalDue(
            false, 0, false, now - 100, now));
        /* Frustum / heartbeat causes: full. */
        assertFalse(SpatialObjectIndex.incrementalDue(
            true, 1, false, now - 100, now));
        assertFalse(SpatialObjectIndex.incrementalDue(
            true, 3, false, now - 100, now));
        /* Frustum walked/changed this task: full. */
        assertFalse(SpatialObjectIndex.incrementalDue(
            true, 0, true, now - 100, now));
        /* First rebuild (teleport/relogin repopulate):
         * full. */
        assertFalse(SpatialObjectIndex.incrementalDue(
            true, 0, false, 0L, now));
        /* 1 s self-healing bound (LOD dwell + segment
         * staleness): full at/after the interval. */
        assertEquals(1_000L, SpatialObjectIndex
            .FULL_REBUILD_MAX_INTERVAL_MS);
        assertTrue(SpatialObjectIndex.incrementalDue(
            true, 0, false, now - 999, now));
        assertFalse(SpatialObjectIndex.incrementalDue(
            true, 0, false, now - 1_000, now));
        assertFalse(SpatialObjectIndex.incrementalDue(
            true, 0, false, now - 60_000, now));
    }

    /* ---- spatial: old storm vs new, simulated at the
     * scanned rate. 1,020 object-cause rebuilds over
     * 178 s (5.7/s): 9.128 = 1,020 full walk+list
     * rebuilds. 9.129 = at most ~1 full/s, the rest
     * incremental dirty-segment rebuilds. ---- */
    @Test
    public void stormSimulation() {
        int rebuilds = 1020;
        long spanMs = 178_000L;
        long lastFull = 0L;
        int full = 0;
        int incremental = 0;
        for (int k = 0; k < rebuilds; k++) {
            long now = 1_000L + spanMs * k / rebuilds;
            if (SpatialObjectIndex.incrementalDue(
                    true, 0, false, lastFull, now)) {
                incremental++;
            } else {
                full++;
                lastFull = now;
            }
        }
        assertEquals(rebuilds, full + incremental);
        assertTrue("full rebuilds bounded ~1/s, was "
            + full, full <= 180);
        assertTrue("most rebuilds incremental, was "
            + incremental, incremental >= 840);
        /* Toggle OFF reproduces the 9.128 storm. */
        lastFull = 0L;
        int fullOff = 0;
        for (int k = 0; k < rebuilds; k++) {
            long now = 1_000L + spanMs * k / rebuilds;
            if (!SpatialObjectIndex.incrementalDue(
                    false, 0, false, lastFull, now)) {
                fullOff++;
                lastFull = now;
            }
        }
        assertEquals(rebuilds, fullOff);
    }

    /* ---- spatial: segment reuse fences ---- */
    @Test
    public void segmentReuseFences() {
        /* Clean node, captured segment, same stamp. */
        assertTrue(SpatialTree.canReuseSegment(
            true, false, true, 7, 7));
        /* Dirty node (entry moved/added/removed, bin
         * changed, bbox grew): rebuild segment --
         * invisible->visible stays immediate. */
        assertFalse(SpatialTree.canReuseSegment(
            true, true, true, 7, 7));
        /* Stamp change (frustum walk / picked / LOD
         * toggle): recapture. */
        assertFalse(SpatialTree.canReuseSegment(
            true, false, true, 6, 7));
        /* No captured segment yet: rebuild. */
        assertFalse(SpatialTree.canReuseSegment(
            true, false, false, 7, 7));
        /* Full rebuild: never reuse. */
        assertFalse(SpatialTree.canReuseSegment(
            false, false, true, 7, 7));
    }

    /* ---- spatial: opaque order reuse only on the
     * identical object sequence ---- */
    @Test
    public void opaqueOrderSequenceFence() {
        DrawableObject a = null;
        List<DrawableObject> x = Arrays.asList(a, null);
        List<DrawableObject> y = Arrays.asList(null, a);
        assertTrue(DrawList.sameObjectSequence(x, y));
        assertFalse(DrawList.sameObjectSequence(x,
            Arrays.asList(a)));
        assertFalse(DrawList.sameObjectSequence(x, null));
        assertFalse(DrawList.sameObjectSequence(null, y));
        List<DrawableObject> empty = new ArrayList<>();
        assertTrue(DrawList.sameObjectSequence(
            empty, new ArrayList<DrawableObject>()));
    }

    /* ---- spatial wiring pins ---- */
    @Test
    public void spatialWiring() throws Exception {
        String idx = src("render/spatial/"
            + "SpatialObjectIndex.java");
        pin(idx, "walkDirtyNodes()");
        pin(idx, "getObjectsInCells(SpatialObjectIndex"
            + ".this.avatarCountLimit, incremental)");
        pin(idx, "objectsTasksCoalesced");
        pin(idx, "terrainTasksCoalesced");
        pin(idx, "incrementalRebuilds");
        pin(idx, "gl_spatial_incremental");
        String tree = src("render/spatial/"
            + "SpatialTree.java");
        pin(tree, "canReuseSegment");
        pin(tree, "segStamp");
        pin(tree, "markDirty(spatialTreeNode)");
        pin(tree, "dirtyNodes.clear()");
        String node = src("render/spatial/"
            + "SpatialTreeNode.java");
        pin(node, "segObjects");
        pin(node, "includedOut.add(first)");
        /* Dirty marking at every mutation site. */
        int marks = 0;
        for (int i = node.indexOf("markDirty(this)");
                i >= 0;
                i = node.indexOf("markDirty(this)",
                        i + 1)) {
            marks++;
        }
        assertTrue("add/remove/enlarge/shrink all mark"
            + " dirty, found " + marks, marks >= 4);
        String opts = src("GlobalOptions.java");
        pin(opts, "spatialIncrementalEnabled = true");
        pin(opts, "\"gl_spatial_incremental\", true");
        String prefs = new String(Files.readAllBytes(
            Paths.get("../app/src/main/res/xml/"
                + "preferences_3d_perf.xml")), "UTF-8");
        pin(prefs, "gl_spatial_incremental");
        pin(prefs, "gl_cross_object_instancing");
    }

    /* ---- instancing: pass gate matrix ---- */
    @Test
    public void instancingPassGate() {
        assertTrue(CrossObjectInstancing.passEligible(
            true, true, true, false, false));
        /* Toggle OFF isolates instancing. */
        assertFalse(CrossObjectInstancing.passEligible(
            false, true, true, false, false));
        /* GL20 tier: no ES3 instanced entry points --
         * exact prior path. Basic ES1 likewise. */
        assertFalse(CrossObjectInstancing.passEligible(
            true, false, true, false, false));
        /* Program compile failed: exact prior path. */
        assertFalse(CrossObjectInstancing.passEligible(
            true, true, false, false, false));
        /* Glow-source / shadow-caster: never. */
        assertFalse(CrossObjectInstancing.passEligible(
            true, true, true, true, false));
        assertFalse(CrossObjectInstancing.passEligible(
            true, true, true, false, true));
    }

    @Test
    public void instancingDrawsSaved() {
        assertEquals(0L, CrossObjectInstancing
            .drawsSaved(1, 3));
        assertEquals(0L, CrossObjectInstancing
            .drawsSaved(5, 0));
        assertEquals(4L, CrossObjectInstancing
            .drawsSaved(5, 1));
        assertEquals(27L, CrossObjectInstancing
            .drawsSaved(10, 3));
        assertEquals(20, CrossObjectInstancing
            .FLOATS_PER_INSTANCE);
    }

    /* ---- instancing wiring/exclusion pins ---- */
    @Test
    public void instancingWiring() throws Exception {
        String obj = src("render/DrawableObject.java");
        pin(obj, "instanceCandidate");
        pin(obj, "occlusionExempt(pickedObject)");
        pin(obj, "packInstanceData");
        String prim = src("render/drawable/"
            + "DrawablePrim.java");
        pin(prim, "instanceStaticCandidate");
        pin(prim, "verifyInstanceFrame");
        pin(prim, "drawInstancedUnit");
        pin(prim, "hasGlowFace()");
        /* Per-frame verdict: pass-1 only, no
         * suppression, no live media. */
        pin(prim, "suppressPlaceholderDraw()");
        pin(prim, "isLiveMediaFace()");
        String geo = src("render/drawable/"
            + "DrawableGeometry.java");
        pin(geo, "glDrawElementsInstanced");
        pin(geo, "glVertexAttribDivisor");
        pin(geo, "glBindVertexArray(0)");
        String renderer = src("render/"
            + "WorldViewRenderer.java");
        pin(renderer, "CrossObjectInstancing");
        pin(renderer, "instancedDrawn9129");
        pin(renderer, "eyeView == null");
        String ctx = src("render/RenderContext.java");
        pin(ctx, "getInstancedPrimProgram");
        pin(ctx, "instancing program compiled");
        String opts = src("GlobalOptions.java");
        pin(opts, "crossObjectInstancingEnabled = true");
        pin(opts, "\"gl_cross_object_instancing\", true");
        /* Shader: per-instance attributes, prim.vsh
         * math preserved (9.99 normal wedge). */
        String vsh = new String(Files.readAllBytes(
            Paths.get("../app/src/main/assets/shaders/"
                + "prim_instanced.vsh")), "UTF-8");
        pin(vsh, "attribute vec4 iObjWorld0;");
        pin(vsh, "attribute vec4 iObjCoordScale;");
        pin(vsh, "vNormal / max(iObjCoordScale.xyz");
        pin(vsh, "varying highp vec2 vTexCoordOut;");
    }

    /* ---- fences: no far-object impostors anywhere,
     * toggles default ON ---- */
    @Test
    public void fences() throws Exception {
        String[] files = {
            "GlobalOptions.java",
            "render/spatial/SpatialObjectIndex.java",
            "render/spatial/SpatialTree.java",
            "render/spatial/SpatialTreeNode.java",
            "render/spatial/DrawList.java",
            "render/DrawableObject.java",
            "render/drawable/DrawablePrim.java",
            "render/drawable/DrawableGeometry.java",
            "render/drawable/CrossObjectInstancing.java",
            "render/WorldViewRenderer.java",
            "render/RenderContext.java",
        };
        for (String f : files) {
            String body = src(f);
            noPin(body, "farObject");
            noPin(body, "FarObject");
        }
        /* Defaults pinned in source above
         * (spatialIncrementalEnabled = true,
         * crossObjectInstancingEnabled = true) and
         * pref reads default true; fields exist. */
        assertNotNull(GlobalOptions.class.getField(
            "spatialIncrementalEnabled"));
        assertNotNull(GlobalOptions.class.getField(
            "crossObjectInstancingEnabled"));
    }
}
