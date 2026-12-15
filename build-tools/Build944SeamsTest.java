import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.lumiyaviewer.lumiya.render.drawable.DrawableFaceTexture;
import com.lumiyaviewer.lumiya.render.spatial.DrawCull;
import com.lumiyaviewer.lumiya.render.spatial.FrustrumPlanes;
import com.lumiyaviewer.lumiya.render.tex.DrawableTextureParams;
import com.lumiyaviewer.lumiya.render.tex.TextureClass;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.UUID;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/**
 * BUILD 9.44 FPS optimizations (audit #3 + #4, submission-only
 * subset; dynamic LOD / CAV / ETC2 deferred as fence-risky).
 *
 * #3 per-object frustum + angular cull in draw-list build:
 * node-granularity culling kept every prim of a visible node
 * in the draw list. DrawCull is the pure decision (same
 * FrustrumPlanes predicate as the node walk, margin-expanded
 * box, near-camera keep, subpixel angular floor);
 * SpatialTreeNode applies it to prim entries only, with
 * exemptions for HUD/worn attachments, animesh linksets,
 * hover text, media faces, particle emitters and the picked
 * prim. Avatars and terrain are never culled here.
 *
 * #4 mesh-face merge / state cache, submission-only: in
 * DrawFast20 (passes 1/2 only -- HUD pass 3 and the ES1 /
 * highlight Draw path untouched, rigged30 untouched for the
 * LaraX fence), consecutive facesCombined faces with identical
 * submission state (colour, glow, texture params, UV matrix,
 * no material record, equal classification/suppression) are
 * submitted as one index-range draw; redundant vColor /
 * uTexMatrix / classic material staging uploads are skipped
 * within one prim draw. Mesh geometry is never facesCombined,
 * so no index rebasing and no geometry change anywhere.
 *
 * Rig limitation, honestly: no GL in the rig, so merge/cache
 * behaviour is pinned at source level plus the pure
 * sameTextureAs mechanism; draw-call counts and FPS are
 * device verdicts, not rig claims.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class Build944SeamsTest {

    static String read(String rel) throws Exception {
        return new String(Files.readAllBytes(Paths.get(
                "../app/src/main/java/com/lumiyaviewer/lumiya/" + rel)),
                "UTF-8");
    }

    /* Identity matrix: FrustrumPlanes planes are the
     * |coord| <= 1 box. */
    static FrustrumPlanes unitPlanes() {
        float[] m = new float[16];
        m[0] = m[5] = m[10] = m[15] = 1.0f;
        return new FrustrumPlanes(m);
    }

    /* |coord| <= 1000 box: frustum never culls test boxes, so
     * only the angular floor can. */
    static FrustrumPlanes widePlanes() {
        float[] m = new float[16];
        m[0] = m[5] = m[10] = 1.0f;
        m[15] = 1000.0f;
        return new FrustrumPlanes(m);
    }

    static float[] box(float x0, float y0, float z0,
                       float x1, float y1, float z1) {
        return new float[]{x0, y0, z0, x1, y1, z1};
    }

    @Test
    public void frustumCullsWhollyOutsidePrim() {
        float[] scratch = new float[6];
        // 1 m prim at x 10..11, camera at origin: outside the
        // unit frustum even after the 0.5 m margin.
        assertTrue(DrawCull.shouldCull(box(10, 0, 0, 11, 1, 1),
                unitPlanes(), 0, 0, 0, false, scratch));
        // Inside prim kept (camera 10 m back so near-keep and
        // angular do not decide it).
        assertFalse(DrawCull.shouldCull(box(0.2f, 0.2f, 0.2f,
                0.4f, 0.4f, 0.4f), unitPlanes(), 0, 0, -10,
                false, scratch));
        // Straddling the plane: margin expansion intersects,
        // kept -- geometry past the prim box must not pop.
        assertFalse(DrawCull.shouldCull(box(1.2f, 0, 0, 1.4f, 1, 1),
                unitPlanes(), 0, 0, -10, false, scratch));
    }

    @Test
    public void cullExemptionsAndGuards() {
        float[] scratch = new float[6];
        float[] outside = box(10, 0, 0, 11, 1, 1);
        // Exempt verdict wins over geometry.
        assertFalse(DrawCull.shouldCull(outside, unitPlanes(),
                0, 0, 0, true, scratch));
        // No walk yet (null planes): nothing culls.
        assertFalse(DrawCull.shouldCull(outside, null,
                0, 0, 0, false, scratch));
        // Near-camera keep: outside the frustum but centre
        // within NEAR_KEEP of the camera.
        assertFalse(DrawCull.shouldCull(box(2.5f, 0, 0, 2.6f, 0.1f, 0.1f),
                unitPlanes(), 2.0f, 0, 0, false, scratch));
        // Degenerate/inverted box kept.
        assertFalse(DrawCull.shouldCull(box(11, 0, 0, 10, 1, 1),
                unitPlanes(), 0, 0, 0, false, scratch));
    }

    @Test
    public void angularFloorDropsOnlySubpixelDistant() {
        float[] scratch = new float[6];
        // 1 cm prim 100 m away: radius/dist ~ 0.000087,
        // below the 0.0008 floor.
        assertTrue(DrawCull.shouldCull(
                box(-0.005f, -0.005f, -0.005f, 0.005f, 0.005f, 0.005f),
                widePlanes(), 0, 0, -100, false, scratch));
        // 20 cm prim at 100 m: ratio ~0.0017, kept.
        assertFalse(DrawCull.shouldCull(
                box(-0.1f, -0.1f, -0.1f, 0.1f, 0.1f, 0.1f),
                widePlanes(), 0, 0, -100, false, scratch));
        // Same 1 cm prim at 5 m: inside ANGULAR_MIN_DISTANCE,
        // kept however small.
        assertFalse(DrawCull.shouldCull(
                box(-0.005f, -0.005f, -0.005f, 0.005f, 0.005f, 0.005f),
                widePlanes(), 0, 0, -5, false, scratch));
    }

    @Test
    public void sameTextureAsByParams() {
        UUID a = UUID.randomUUID();
        UUID b = UUID.randomUUID();
        DrawableFaceTexture h1 = new DrawableFaceTexture(
                DrawableTextureParams.create(a, TextureClass.Prim));
        DrawableFaceTexture h2 = new DrawableFaceTexture(
                DrawableTextureParams.create(a, TextureClass.Prim));
        DrawableFaceTexture h3 = new DrawableFaceTexture(
                DrawableTextureParams.create(b, TextureClass.Prim));
        assertTrue(h1.sameTextureAs(h2));
        assertFalse(h1.sameTextureAs(h3));
        assertFalse(h1.sameTextureAs(null));
    }

    @Test
    public void wiringCullExemptions() throws Exception {
        String node = read("render/spatial/SpatialTreeNode.java");
        assertTrue(node.contains("DrawCull.shouldCull"));
        // Prim entries only: avatars/terrain never culled here.
        assertTrue(node.contains("instanceof DrawListPrimEntry"));
        // Exemption set: picked, worn/HUD, animesh linkset,
        // hover, media, particles.
        assertTrue(node.contains("getIsAttachment()"));
        assertTrue(node.contains("isAnimatedLinkset()"));
        assertTrue(node.contains("getHoverText() != null"));
        assertTrue(node.contains("hasMediaFace()"));
        assertTrue(node.contains("particleData != null"));
        assertTrue(node.contains("pickedObject"));
        // Own avatar node path untouched (no cull there).
        String myNode = read("render/spatial/MyAvatarTreeNode.java");
        assertFalse(myNode.contains("DrawCull"));
    }

    @Test
    public void wiringCullContextFlow() throws Exception {
        String tree = read("render/spatial/SpatialTree.java");
        assertTrue(tree.contains("cullPlanes"));
        assertTrue(tree.contains("setPickedObject"));
        String index = read("render/spatial/SpatialObjectIndex.java");
        assertTrue(index.contains("walkTree(fp, fi)"));
        assertTrue(index.contains("setPickedObject"));
        // Picked prim pushed from the renderer so a culled
        // picked prim re-enters the list for DrawIfPicked.
        String renderer = read("render/WorldViewRenderer.java");
        assertTrue(renderer.contains(
                "spatialObjectIndex.setPickedObject(this.drawPickedObject)"));
        String info = read("slproto/objects/SLObjectInfo.java");
        assertTrue(info.contains("public final boolean hasMediaFace()"));
    }

    @Test
    public void wiringFaceRunMergeAndUniformCache() throws Exception {
        String prim = read("render/drawable/DrawablePrim.java");
        assertTrue(prim.contains("canMergeFaceRange"));
        assertTrue(prim.contains("GLDrawFaceRange20"));
        assertTrue(prim.contains("sameTextureAs"));
        // Merge/cache confined to DrawFast20 passes 1/2: the
        // HUD/highlight Draw path and rigged30 stay as-is.
        int rigged = prim.indexOf("public final int DrawRigged30");
        int riggedEnd = prim.indexOf("public final IntersectInfo", rigged);
        String riggedBody = prim.substring(rigged, riggedEnd);
        assertFalse(riggedBody.contains("GLDrawFaceRange20"));
        assertFalse(riggedBody.contains("canMergeFaceRange"));
        String geom = read("render/drawable/DrawableGeometry.java");
        assertTrue(geom.contains("public final boolean canMergeFaceRange"));
        assertTrue(geom.contains("this.facesCombined"));
        // Contiguity is verified, never assumed.
        assertTrue(geom.contains("start + count != nextStart"));
    }

    @Test
    public void fencesIntact() throws Exception {
        // LaraX LEQUAL rigged blended pass untouched.
        String attachments = read("render/avatar/DrawableAttachments.java");
        assertTrue(attachments.contains("GLES30.glDepthFunc(515)"));
        // Sculpt decode store stays sculpt2 (uncapped decode).
        String texClass = read("render/tex/TextureClass.java");
        assertTrue(texClass.contains("Sculpt(\"sculpt2\")"));
        // No diag strings introduced by this build's files.
        String cull = read("render/spatial/DrawCull.java");
        assertFalse(cull.contains("DiagLog"));
        assertFalse(cull.contains("DIAG"));
    }
}
