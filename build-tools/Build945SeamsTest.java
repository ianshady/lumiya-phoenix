import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.graphics.Bitmap;
import com.lumiyaviewer.lumiya.render.GLTexture;
import com.lumiyaviewer.lumiya.render.spatial.LodTier;
import com.lumiyaviewer.lumiya.render.tex.TextureClass;
import com.lumiyaviewer.lumiya.res.geometry.GeometryCache;
import com.lumiyaviewer.lumiya.res.geometry.PrimCache;
import com.lumiyaviewer.lumiya.res.mesh.MeshCache;
import com.lumiyaviewer.lumiya.res.textures.TextureCache;
import com.lumiyaviewer.lumiya.slproto.mesh.MeshData;
import com.lumiyaviewer.lumiya.slproto.prims.PrimDrawParams;
import com.lumiyaviewer.lumiya.slproto.prims.PrimPathParams;
import com.lumiyaviewer.lumiya.slproto.prims.PrimProfileParams;
import com.lumiyaviewer.lumiya.slproto.prims.PrimVolume;
import com.lumiyaviewer.lumiya.slproto.prims.PrimVolumeParams;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.UUID;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/**
 * BUILD 9.45 dynamic LOD (FPS audit #6, smallest safe scope).
 *
 * Angular tiering for non-exempt world prims only, through
 * one shared tier mechanism: prim detail 4/2/1, sculpt
 * detail 4/3/2 (32/16/8 sides; sculpt-map DECODE stays
 * uncapped, 9.31 fence), unrigged mesh LOD at / one below /
 * two below the user's Mesh rendering ceiling. Firestorm
 * tan thresholds (0.24 / 0.06 / 0.03); BUILD 9.102 raised
 * the factor from the 9.45 mobile 1.0 to Firestorm's
 * desktop default 2.0 (cabinet panels dropped to
 * MID/lowest at room distances), with the
 * Phoenix-added hysteresis Firestorm lacks: upgrades
 * immediate, downgrades only below 0.87x the threshold tan
 * and after a 750 ms dwell. Exempt, always FULL: the 9.44
 * DrawCull set (picked, attached/HUD, animated linksets,
 * hover text, media faces, particle emitters) plus flexi
 * and rigged/unknown-rigged mesh. Detail lives in wrapper
 * cache keys, never in PrimVolumeParams/PrimDrawParams
 * equals; swaps ride the existing DrawableObject request /
 * OnResourceReady stale guards, old tier drawing until the
 * new one lands. Kill switch "Distance detail (LOD)"
 * default ON; OFF is exactly the 9.44 geometry path.
 *
 * Rig limitation, honestly: no GL, so pop-in, FPS and the
 * threshold taste are device verdicts, not rig claims.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class Build945SeamsTest {

    static String read(String rel) throws Exception {
        return new String(Files.readAllBytes(Paths.get(
                "../app/src/main/java/com/lumiyaviewer/lumiya/" + rel)),
                "UTF-8");
    }

    static float[] box(float cx, float cy, float cz, float half) {
        return new float[]{cx - half, cy - half, cz - half,
                cx + half, cy + half, cz + half};
    }

    @Test
    public void tanThresholdsAtMobileFactor() {
        // Firestorm thresholds at Firestorm factor 2.0
        // (BUILD 9.102; was mobile factor 1.0 in 9.45).
        assertEquals(2.0f, LodTier.FACTOR, 0.0f);
        assertEquals(LodTier.FULL, LodTier.tierForTan(0.24f));
        assertEquals(LodTier.FULL, LodTier.tierForTan(1.0f));
        assertEquals(LodTier.MID, LodTier.tierForTan(0.239f));
        assertEquals(LodTier.MID, LodTier.tierForTan(0.06f));
        assertEquals(LodTier.LOW, LodTier.tierForTan(0.059f));
        // 0.03 is Firestorm's low->lowest boundary; Phoenix's
        // three tiers fold it into LOW (floor), never below.
        assertEquals(LodTier.LOW, LodTier.tierForTan(0.03f));
        assertEquals(LodTier.LOW, LodTier.tierForTan(0.001f));
        // tan = factor * diagonal / adjusted distance, with
        // Firestorm's (1 - 0.1*factor) and pi/3 adjustments:
        // diagonal 1.884 m at 10 m -> tan ~0.45 (FULL;
        // factor 1.0 gave ~0.20, MID).
        float tan = LodTier.tan(1.884f, 10.0f);
        assertTrue("tan " + tan, tan > 0.44f && tan < 0.46f);
        // Near ramp: very close objects boost quadratically.
        assertTrue(LodTier.tan(0.1f, 0.5f) > LodTier.tan(0.1f, 2.0f) * 4);
        // Degenerate inputs never produce a downgrade tan.
        assertEquals(0.0f, LodTier.tan(0.0f, 10.0f), 0.0f);
        assertTrue(LodTier.tan(1.0f, 0.0f) > 0.24f);
    }

    @Test
    public void rawTierGuardsAndExemptions() {
        // 20 cm cube (diagonal ~0.35 m) at 20 m: tan ~0.041,
        // LOW -- but above the 9.44 angular cull floor, so
        // LOD, not culling, is what applies to it.
        assertEquals(LodTier.LOW, LodTier.rawTier(
                box(0, 0, 20, 0.1f), 0, 0, 0, false, true));
        // Exempt verdict and kill switch both pin FULL.
        assertEquals(LodTier.FULL, LodTier.rawTier(
                box(0, 0, 20, 0.1f), 0, 0, 0, true, true));
        assertEquals(LodTier.FULL, LodTier.rawTier(
                box(0, 0, 20, 0.1f), 0, 0, 0, false, false));
        // Near keep (DrawCull's 2 m): tiny but at arm's
        // length stays FULL.
        assertEquals(LodTier.FULL, LodTier.rawTier(
                box(0, 0, 1.0f, 0.01f), 0, 0, 0, false, true));
        // Degenerate/inverted box: absence of evidence is
        // not downgrade evidence.
        assertEquals(LodTier.FULL, LodTier.rawTier(
                new float[]{1, 0, 20, 0, 1, 21}, 0, 0, 0,
                false, true));
        assertEquals(LodTier.FULL, LodTier.rawTier(
                null, 0, 0, 0, false, true));
        // Big architecture stays FULL at club distances:
        // 4 m cube at 10 m, tan ~1.65.
        assertEquals(LodTier.FULL, LodTier.rawTier(
                box(0, 0, 10, 2.0f), 0, 0, 0, false, true));
        // 1 m cube at 10 m: diagonal 1.73, tan ~0.41, FULL
        // at factor 2.0 (factor 1.0 gave ~0.18, MID).
        assertEquals(LodTier.FULL, LodTier.rawTier(
                box(0, 0, 10, 0.5f), 0, 0, 0, false, true));
        // 1 m cube at 25 m: tan ~0.165, MID.
        assertEquals(LodTier.MID, LodTier.rawTier(
                box(0, 0, 25, 0.5f), 0, 0, 0, false, true));
    }

    @Test
    public void hysteresisUpgradeImmediateDowngradeBandDwell() {
        LodTier.State s = new LodTier.State();
        // Initial direct assignment (prim/sculpt first sight
        // builds straight at the desired tier).
        assertTrue(s.update(LodTier.LOW, 0.01f, 0L, true));
        assertEquals(LodTier.LOW, s.tier());
        // Upgrade is immediate, no dwell, no band.
        assertTrue(s.update(LodTier.FULL, 0.25f, 10L, true));
        assertEquals(LodTier.FULL, s.tier());
        // Inside the downgrade band (tan 0.22 >= 0.87*0.24):
        // raw says MID forever, tier holds FULL.
        assertFalse(s.update(LodTier.MID, 0.22f, 100L, true));
        assertFalse(s.update(LodTier.MID, 0.22f, 5000L, true));
        assertEquals(LodTier.FULL, s.tier());
        // Below the band: dwell must elapse first.
        assertFalse(s.update(LodTier.MID, 0.20f, 5100L, true));
        assertFalse(s.update(LodTier.MID, 0.20f, 5800L, true));
        assertEquals(LodTier.FULL, s.tier());
        assertTrue(s.update(LodTier.MID, 0.20f, 5900L, true));
        assertEquals(LodTier.MID, s.tier());
        // Returning inside the band resets the candidate:
        // a fresh excursion needs a fresh dwell.
        assertFalse(s.update(LodTier.LOW, 0.04f, 6000L, true));
        assertFalse(s.update(LodTier.MID, 0.10f, 6100L, true));
        assertFalse(s.update(LodTier.LOW, 0.04f, 6200L, true));
        assertFalse(s.update(LodTier.LOW, 0.04f, 6900L, true));
        assertEquals(LodTier.MID, s.tier());
        assertTrue(s.update(LodTier.LOW, 0.04f, 7000L, true));
        assertEquals(LodTier.LOW, s.tier());
        // Force FULL (exemption/kill switch) is immediate.
        assertTrue(s.forceFull());
        assertEquals(LodTier.FULL, s.tier());
        assertFalse(s.forceFull());
    }

    @Test
    public void detailAndMeshOrdinalMapping() {
        assertEquals(4.0f, LodTier.primDetail(LodTier.FULL), 0.0f);
        assertEquals(2.0f, LodTier.primDetail(LodTier.MID), 0.0f);
        assertEquals(1.0f, LodTier.primDetail(LodTier.LOW), 0.0f);
        assertEquals(4.0f, LodTier.sculptDetail(LodTier.FULL), 0.0f);
        assertEquals(3.0f, LodTier.sculptDetail(LodTier.MID), 0.0f);
        assertEquals(2.0f, LodTier.sculptDetail(LodTier.LOW), 0.0f);
        // Mesh: ceiling is the user setting, tiers step down
        // from it, floored at lowest (3), disabled stays 4.
        assertEquals(0, LodTier.meshOrdinal(0, LodTier.FULL));
        assertEquals(1, LodTier.meshOrdinal(0, LodTier.MID));
        assertEquals(2, LodTier.meshOrdinal(0, LodTier.LOW));
        assertEquals(1, LodTier.meshOrdinal(1, LodTier.FULL));
        assertEquals(3, LodTier.meshOrdinal(1, LodTier.LOW));
        assertEquals(3, LodTier.meshOrdinal(2, LodTier.MID));
        assertEquals(3, LodTier.meshOrdinal(3, LodTier.LOW));
        assertEquals(4, LodTier.meshOrdinal(4, LodTier.LOW));
    }

    @Test
    public void wrapperKeyIdentity() {
        PrimVolumeParams v1 = new PrimVolumeParams();
        PrimVolumeParams v2 = new PrimVolumeParams();
        assertEquals(v1, v2);
        // Same params + same tier: same key (cache hit).
        assertEquals(new GeometryCache.Key(v1, LodTier.MID),
                new GeometryCache.Key(v2, LodTier.MID));
        assertEquals(new GeometryCache.Key(v1, LodTier.MID).hashCode(),
                new GeometryCache.Key(v2, LodTier.MID).hashCode());
        // Same params, different tier: distinct keys -- the
        // detail lives here, not in params equals.
        assertFalse(new GeometryCache.Key(v1, LodTier.FULL)
                .equals(new GeometryCache.Key(v1, LodTier.LOW)));
        PrimDrawParams d1 = new PrimDrawParams(v1, null);
        PrimDrawParams d2 = new PrimDrawParams(v2, null);
        assertEquals(new PrimCache.Key(d1, LodTier.LOW),
                new PrimCache.Key(d2, LodTier.LOW));
        assertFalse(new PrimCache.Key(d1, LodTier.FULL)
                .equals(new PrimCache.Key(d1, LodTier.MID)));
        UUID id = UUID.randomUUID();
        assertEquals(new MeshCache.Key(id, 1), new MeshCache.Key(id, 1));
        assertFalse(new MeshCache.Key(id, 0)
                .equals(new MeshCache.Key(id, 2)));
    }

    @Test
    public void meshLodFallbackRespectsCeiling() {
        // present[ordinal]: high, medium, low, lowest.
        boolean[] all = {true, true, true, true};
        assertEquals(2, MeshData.selectLodOrdinal(2, 0, all));
        // Missing requested: walk DOWN first (Firestorm
        // getActualMeshLOD), then up.
        boolean[] noLow = {true, true, false, true};
        assertEquals(3, MeshData.selectLodOrdinal(2, 0, noLow));
        boolean[] highOnly = {true, false, false, false};
        assertEquals(0, MeshData.selectLodOrdinal(2, 0, highOnly));
        // Ceiling respected: ceiling medium (1), requested
        // low (2) missing with only high present -> nothing
        // at or below the ceiling, never high.
        assertEquals(-1, MeshData.selectLodOrdinal(2, 1, highOnly));
        boolean[] medOnly = {false, true, false, false};
        assertEquals(1, MeshData.selectLodOrdinal(3, 1, medOnly));
        // Disabled ceiling selects nothing.
        assertEquals(-1, MeshData.selectLodOrdinal(4, 4, all));
        // Nothing present selects nothing.
        assertEquals(-1, MeshData.selectLodOrdinal(0, 0,
                new boolean[4]));
    }

    static class Map implements GLTexture {
        final int w, h, comp;
        final byte[] buf;
        Map(int w, int h, int comp) {
            this.w = w; this.h = h; this.comp = comp;
            this.buf = new byte[w * h * comp];
            for (int i = 0; i < buf.length; i++) {
                buf[i] = (byte) (i % 251);
            }
        }
        public int SetAsTexture() { return 0; }
        public Bitmap getAsBitmap() { return null; }
        public byte getByte(int i) { return buf[i]; }
        public ByteBuffer getExtraComponentsBuffer() { return null; }
        public int getHeight() { return h; }
        public int getNumComponents() { return comp; }
        public int getWidth() { return w; }
        public int getRGB(int i) {
            return ((buf[i] & 255) << 16) | ((buf[i + 1] & 255) << 8)
                    | (buf[i + 2] & 255);
        }
    }

    @Test
    public void primAndSculptDetailVertexCounts() {
        // Sphere prim at prim detail 4/2/1 strictly shrinks.
        int[] sphere = new int[3];
        int[] tiers = {LodTier.FULL, LodTier.MID, LodTier.LOW};
        for (int i = 0; i < 3; i++) {
            PrimVolumeParams p = new PrimVolumeParams();
            p.PathParams = new PrimPathParams((byte) 32, 0f, 1f, 1f, 1f,
                    0f, 0f, 0f, 0f, 0f, 0f, 0f, 1f, 0f);
            p.ProfileParams = new PrimProfileParams((byte) 5, 0f, 1f, 0f);
            PrimVolume v = PrimVolume.create(p,
                    LodTier.primDetail(tiers[i]), false, false, null);
            sphere[i] = v.getMesh().getLength();
        }
        assertEquals(375, sphere[0]);
        assertTrue(sphere[1] < sphere[0] && sphere[2] < sphere[1]);
        // Sculpt plane at sculpt detail 4/3/2: 32/16/8-side
        // grids (33/17/9 vertices per side) sampled from the
        // SAME full-size map -- grid reduction only, decode
        // untouched.
        int[] sculpt = new int[3];
        for (int i = 0; i < 3; i++) {
            PrimVolumeParams p = new PrimVolumeParams();
            p.SculptID = UUID.randomUUID();
            p.SculptType = 3;
            p.PathParams = new PrimPathParams((byte) 32, 0f, 1f, 1f, 0.5f,
                    0f, 0f, 0f, 0f, 0f, 0f, 0f, 1f, 0f);
            p.ProfileParams = new PrimProfileParams((byte) 0, 0f, 1f, 0f);
            PrimVolume v = PrimVolume.create(p,
                    LodTier.sculptDetail(tiers[i]), false, false,
                    new Map(64, 64, 3));
            sculpt[i] = v.getMesh().getLength();
        }
        assertEquals(33 * 33, sculpt[0]);
        assertEquals(17 * 17, sculpt[1]);
        assertEquals(9 * 9, sculpt[2]);
    }

    @Test
    public void wiringDecisionAndExemptions() throws Exception {
        String node = read("render/spatial/SpatialTreeNode.java");
        assertTrue(node.contains("LodTier.rawTier"));
        // DrawCull exemption set carried over, plus flexi.
        assertTrue(node.contains("getIsAttachment()"));
        assertTrue(node.contains("isAnimatedLinkset()"));
        assertTrue(node.contains("getHoverText() != null"));
        assertTrue(node.contains("hasMediaFace()"));
        assertTrue(node.contains("particleData != null"));
        assertTrue(node.contains("pickedObject"));
        assertTrue(node.contains("isFlexible()"));
        // Culled prims never reach the tier decision.
        assertTrue(node.indexOf("DrawCull.shouldCull")
                < node.indexOf("LodTier.rawTier"));
        String entry = read("render/spatial/DrawListPrimEntry.java");
        assertTrue(entry.contains("applyLodTier"));
        // Attachment claim forces FULL (HUD/worn fence).
        String obj = read("render/DrawableObject.java");
        assertTrue(obj.contains("applyLodTier"));
        assertTrue(obj.contains("isKnownNonRiggedMesh"));
        assertTrue(obj.contains("forceFull"));
    }

    @Test
    public void wiringWrapperKeysAndDetail() throws Exception {
        String prim = read("res/geometry/PrimCache.java");
        assertTrue(prim.contains("ResourceMemoryCache<PrimCache.Key"));
        assertTrue(prim.contains("new GeometryCache.Key"));
        String geom = read("res/geometry/GeometryCache.java");
        assertTrue(geom.contains("ResourceMemoryCache<GeometryCache.Key"));
        assertTrue(geom.contains("new MeshCache.Key"));
        assertTrue(geom.contains("isKnownNonRiggedMesh"));
        String mesh = read("res/mesh/MeshCache.java");
        assertTrue(mesh.contains("ResourceFileCache<MeshCache.Key"));
        // On-disk mesh file naming unchanged (uuid only).
        assertTrue(mesh.contains("%02x/%s.mesh"));
        // Detail reaches PrimVolume.create from the tier, the
        // literal 4.0f is gone from the tiered constructor.
        String dg = read("render/drawable/DrawableGeometry.java");
        assertTrue(dg.contains("LodTier.primDetail"));
        assertTrue(dg.contains("LodTier.sculptDetail"));
        // MeshData requested-LOD constructor + ceiling cap.
        String md = read("slproto/mesh/MeshData.java");
        assertTrue(md.contains("selectLodOrdinal"));
        // Params equals untouched by detail: no LodTier in
        // either params class.
        assertFalse(read("slproto/prims/PrimVolumeParams.java")
                .contains("LodTier"));
        assertFalse(read("slproto/prims/PrimDrawParams.java")
                .contains("LodTier"));
        // Material invalidation drops every tier's prim.
        String obj = read("render/DrawableObject.java");
        assertTrue(obj.contains("InvalidateCachedResult(\n                        new PrimCache.Key")
                || obj.contains("new PrimCache.Key(params, tier)"));
    }

    @Test
    public void wiringKillSwitchDefaultOn() throws Exception {
        String go = read("GlobalOptions.java");
        assertTrue(go.contains("dynamicLodEnabled"));
        assertTrue(go.contains(
                // BUILD 9.96: safePrefBoolean, default still true.
                "\"gl_dynamic_lod\", true)"));
        String pref = new String(Files.readAllBytes(Paths.get(
                "../app/src/main/res/xml/preferences_3d_perf.xml")),
                "UTF-8");
        assertTrue(pref.contains("Distance detail (LOD)"));
        assertTrue(pref.contains("android:key=\"gl_dynamic_lod\""));
        assertTrue(pref.contains("android:defaultValue=\"true\""));
        // Materials default OFF fence, same screen.
        // BUILD 9.96: safePrefBoolean, Materials still OFF.
        assertTrue(go.contains("\"gl_materials\", false)"));
    }

    @Test
    public void fencesIntact() throws Exception {
        // Sculpt decode uncapped at every tier (9.31 trees).
        assertEquals(0, TextureCache.decodeCapFor(
                TextureClass.Sculpt, 256));
        assertEquals(0, TextureCache.decodeCapFor(
                TextureClass.Sculpt, 1024));
        String texClass = read("render/tex/TextureClass.java");
        assertTrue(texClass.contains("Sculpt(\"sculpt2\")"));
        // LaraX LEQUAL rigged blended pass untouched, and no
        // LOD code in the rigged/HUD submission paths.
        String attachments = read("render/avatar/DrawableAttachments.java");
        assertTrue(attachments.contains("GLES30.glDepthFunc(515)"));
        assertFalse(read("render/drawable/DrawablePrim.java")
                .contains("LodTier"));
        // No diag strings in this build's new file.
        String lod = read("render/spatial/LodTier.java");
        assertFalse(lod.contains("DiagLog"));
        assertFalse(lod.contains("DIAG"));
    }
}
