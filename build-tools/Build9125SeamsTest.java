import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;
import com.lumiyaviewer.lumiya.render.drawable.DrawBatching;
import com.lumiyaviewer.lumiya.render.drawable.DrawableGeometry;
import com.lumiyaviewer.lumiya.render.glres.buffers.GLLoadableBuffer;
import com.lumiyaviewer.rawbuffers.DirectByteBuffer;
import java.io.File;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Paths;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

/* BUILD 9.125 seams: draw-call batching. Pass-1
 * classic same-state faces of a prim submit as one
 * draw per group (auxiliary index buffer, mesh indices
 * rebased); everything else falls back to the exact
 * 9.124 per-face path. No far-object impostors (the
 * deleted 9.125/9.126 feature stays removed).
 * Rig only; device verdict pending. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, manifest = Config.NONE)
public class Build9125SeamsTest {
    private static final String J =
        "../app/src/main/java/com/lumiyaviewer/lumiya/";
    private static String src(String p) throws Exception {
        return new String(Files.readAllBytes(
            Paths.get(J + p)), "UTF-8");
    }
    private static void pin(String body, String needle) {
        assertTrue("missing: " + needle, body.contains(needle));
    }

    @Test public void eligibilityMatrix() {
        // baseline eligible
        assertTrue(DrawBatching.eligible(true, 1, false,
            false, false, false, false, false, 4, 100));
        // toggle off = exact 9.124 path
        assertFalse(DrawBatching.eligible(false, 1, false,
            false, false, false, false, false, 4, 100));
        // blended pass 2 ordering untouched
        assertFalse(DrawBatching.eligible(true, 2, false,
            false, false, false, false, false, 4, 100));
        // HUD/highlight pass 3 (9.29 fence)
        assertFalse(DrawBatching.eligible(true, 3, false,
            false, false, false, false, false, 4, 100));
        // rigged (LaraX/animesh), flexi, TextureAnim
        assertFalse(DrawBatching.eligible(true, 1, true,
            false, false, false, false, false, 4, 100));
        assertFalse(DrawBatching.eligible(true, 1, false,
            true, false, false, false, false, 4, 100));
        assertFalse(DrawBatching.eligible(true, 1, false,
            false, true, false, false, false, 4, 100));
        // glow-source / shadow-caster passes
        assertFalse(DrawBatching.eligible(true, 1, false,
            false, false, true, false, false, 4, 100));
        assertFalse(DrawBatching.eligible(true, 1, false,
            false, false, false, true, false, 4, 100));
        // single-face, too few faces, index-space bound
        assertFalse(DrawBatching.eligible(true, 1, false,
            false, false, false, false, true, 4, 100));
        assertFalse(DrawBatching.eligible(true, 1, false,
            false, false, false, false, false, 1, 100));
        assertTrue(DrawBatching.eligible(true, 1, false,
            false, false, false, false, false, 2, 65536));
        assertFalse(DrawBatching.eligible(true, 1, false,
            false, false, false, false, false, 2, 65537));
        assertFalse(DrawBatching.eligible(true, 1, false,
            false, false, false, false, false, 2, 0));
    }

    @Test public void partitionGroupsNonConsecutive() {
        // faces 0,2,4 same state; 1,3 same; 5 ineligible
        boolean[] elig = {true, true, true, true, true, false};
        boolean[][] same = new boolean[6][6];
        int[][] pairs = {{0,2},{0,4},{2,4},{1,3},{0,5},{1,5}};
        for (int[] p : pairs) {
            same[p[0]][p[1]] = true;
            same[p[1]][p[0]] = true;
        }
        int[][] g = DrawBatching.partition(elig, same);
        assertEquals(2, g.length);
        assertArrayEquals(new int[]{0, 2, 4}, g[0]);
        assertArrayEquals(new int[]{1, 3}, g[1]);
        // all distinct -> singletons only
        boolean[][] none = new boolean[3][3];
        int[][] g2 = DrawBatching.partition(
            new boolean[]{true, true, true}, none);
        assertEquals(3, g2.length);
        for (int[] grp : g2) assertEquals(1, grp.length);
        // empty / null safe
        assertEquals(0, DrawBatching.partition(
            new boolean[0], null).length);
        assertEquals(0, DrawBatching.partition(
            null, null).length);
    }

    private static DrawableGeometry geometry(
            boolean facesCombined) throws Exception {
        sun.misc.Unsafe u = null;
        for (Field f : sun.misc.Unsafe.class
                .getDeclaredFields()) {
            if (f.getType() == sun.misc.Unsafe.class) {
                f.setAccessible(true);
                u = (sun.misc.Unsafe) f.get(null);
            }
        }
        DrawableGeometry geo = (DrawableGeometry)
            u.allocateInstance(DrawableGeometry.class);
        // 3 faces: idx starts 0/3/6 counts 3/3/3,
        // vertex starts 0/10/20
        setField(geo, "FaceCount", 3);
        setField(geo, "FaceIndexStartsCounts",
            new int[]{0, 0, 3, 1, 3, 3, 2, 6, 3});
        setField(geo, "FaceVertexStartsCounts",
            new int[]{0, 10, 10, 10, 20, 10});
        setField(geo, "facesCombined", facesCombined);
        DirectByteBuffer raw = new DirectByteBuffer(18);
        raw.loadFromShortArray(0,
            new short[]{0, 1, 2, 0, 2, 3, 1, 2, 4}, 0, 9);
        raw.position(0);
        setField(geo, "IndexBuffer",
            new GLLoadableBuffer(raw));
        return geo;
    }
    private static void setField(Object o, String name,
            Object v) throws Exception {
        Field f = o.getClass().getDeclaredField(name);
        f.setAccessible(true);
        f.set(o, v);
    }

    @Test public void groupedIndexDataRebasesMesh()
            throws Exception {
        // mesh: face-relative indices + first vertex
        short[] mesh = geometry(false)
            .groupedIndexData(new int[]{0, 2});
        assertArrayEquals(new short[]{0, 1, 2, 21, 22, 24},
            mesh);
        // facesCombined: verbatim copy
        short[] comb = geometry(true)
            .groupedIndexData(new int[]{1, 2});
        assertArrayEquals(new short[]{0, 2, 3, 1, 2, 4},
            comb);
        // empty group
        assertEquals(0, geometry(false)
            .groupedIndexData(new int[0]).length);
    }

    @Test public void countersRotatePerFrame() {
        DrawBatching.beginFrame();
        DrawBatching.noteDraw(1);
        DrawBatching.noteDraw(3);      // 9.44 run
        DrawBatching.noteGroup(5);     // 9.125 group
        DrawBatching.noteFallback();
        DrawBatching.beginFrame();
        assertEquals(3, DrawBatching.lastFrameDraws);
        assertEquals(9, DrawBatching.lastFrameFaces);
        assertEquals(6, DrawBatching.lastFrameSaved());
        assertEquals(1, DrawBatching.lastFrameGroups);
        assertEquals(5, DrawBatching.lastFrameGroupFaces);
        assertEquals(1, DrawBatching.lastFrameFallbacks);
        long totalDraws = DrawBatching.totalDraws;
        DrawBatching.beginFrame();
        assertEquals(0, DrawBatching.lastFrameDraws);
        assertEquals(totalDraws, DrawBatching.totalDraws);
    }

    @Test public void wiringPins() throws Exception {
        String prim = src("render/drawable/DrawablePrim.java");
        pin(prim, "DrawBatching.eligible(");
        pin(prim, "drawBatchingEnabled");
        pin(prim, "renderContext.glowSourcePass");
        pin(prim, "renderContext.shadowCasterPass");
        pin(prim, "drawBatchedFast20(renderContext)");
        pin(prim, "tex.suppressPlaceholderDraw()");
        pin(prim, "tex.isLiveMediaFace()");
        pin(prim, "DrawBatching.noteFallback()");
        pin(prim, "DrawBatching.noteGroup(");
        // material faces never group (plan construction)
        pin(prim, "this.faceMaterialDraws[i] == null");
        String geo = src(
            "render/drawable/DrawableGeometry.java");
        pin(geo, "groupedIndexData(int[] faces)");
        pin(geo, "GLDrawGrouped20");
        pin(geo, "this.FaceCount + 1");
        pin(geo, "combinedVaoCaptured");
        String opts = src("GlobalOptions.java");
        pin(opts, "public boolean drawBatchingEnabled = true;");
        pin(opts, "\"gl_draw_batching\", true");
        String renderer = src("render/WorldViewRenderer.java");
        pin(renderer, "DrawBatching.beginFrame()");
        // deleted far-object impostor feature stays out
        for (String body : new String[]{prim, geo,
                src("render/drawable/DrawBatching.java")}) {
            assertFalse(body.contains("farObject"));
            assertFalse(body.contains("FarObject"));
            assertFalse(body.contains("far-object"));
        }
    }

    @Test public void settingsRowDefaultOn()
            throws Exception {
        Document doc = DocumentBuilderFactory.newInstance()
                .newDocumentBuilder().parse(new File(
                    "../app/src/main/res/xml/"
                    + "preferences_3d_perf.xml"));
        NodeList all = doc.getElementsByTagName("*");
        Element found = null;
        for (int i = 0; i < all.getLength(); i++) {
            Element e = (Element) all.item(i);
            if ("gl_draw_batching".equals(
                    e.getAttribute("android:key"))) {
                assertNull(found);
                found = e;
            }
        }
        assertNotNull(found);
        assertEquals("Draw-call batching",
            found.getAttribute("android:title"));
        assertEquals("true",
            found.getAttribute("android:defaultValue"));
    }
}
