import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.lumiyaviewer.lumiya.DiagLog;
import com.lumiyaviewer.lumiya.render.DiagCtrz2;
import com.lumiyaviewer.lumiya.slproto.avatar.SLSkeletonBoneID;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/**
 * BUILD 7.5-DIAG2 rig proof for the CTRZ2 / GEOMFOOT centre-Z
 * sampler (pelvis-anchor-audit.md S21.5). The device-side
 * gathering (reflection into the drawn mesh, the draw call
 * site) needs a live scene; what the rig proves here is the
 * instrument's mathematics and discipline, graded against
 * hand-computed values:
 *
 * (1) skin_<J>_t composition: palette o invBind is exactly
 *     (0,0,0) for an exact-inverse pair (full 16-element
 *     product checked), reads a planted +0.35 m bind error
 *     verbatim, and composes in the right order under rotation
 *     (a transposed product would read (1,0,0) or (0,-1,0)
 *     where the correct one reads (0,1,0)).
 * (2) bs_det / bs_rot on known bindShapes: identity,
 *     Rx(-90) (the S21.3 fixture rotation) and a scale-2.
 * (3) The foot-vertex chain: a four-vertex synthetic mesh
 *     whose lowest vertex blends ankle 0.75 / knee 0.25 over a
 *     bindShape of Rx(-90) + translation, with a planted
 *     +0.35 m ankle bind error; fv_bind and fv_land are
 *     hand-computed through model o (sum w * palette o
 *     invBind) o bindShape o v. A weightless vertex lower
 *     than the winner must be skipped, and an all-weightless
 *     mesh yields no foot vertex.
 * (4) The fold stash: the leg-chain entries record cloned,
 *     read back per joint, absent joints and unknown
 *     skeletons read as none, non-staged joints are not kept.
 * (5) The rate gate (CTRZ's discipline): per-CAV 1/s, global
 *     6/s, reset re-arms.
 * (6) The emission format: one sample lands in the DiagLog
 *     mirror as exactly the spec's single line, field order
 *     and none-rendering included.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, manifest = Config.NONE)
public class DiagCtrz2ProbeTest {

    private static final float EPS = 1e-4f;

    @Before
    public void setUp() {
        DiagLog.diagSetWriterEnabled$app_debug(false);
        DiagLog.diagMirrorClear$app_debug();
        DiagCtrz2.diagCtrz2Reset$app_debug();
    }

    /** Column-major translation matrix. */
    private static float[] translation(float x, float y, float z) {
        return new float[]{1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0, x, y, z, 1};
    }

    private static void putTranslation(float[] array, int jointOrdinal,
            float x, float y, float z) {
        float[] t = translation(x, y, z);
        System.arraycopy(t, 0, array, jointOrdinal * 16, 16);
    }

    // (1) skin composition --------------------------------------

    @Test
    public void skinTranslationZeroForExactInversePair() {
        // P = Rz(+90) then translate (1,2,3); B = P^-1 exactly
        // (integer entries, so the product is exact in float).
        float[] p = new float[]{0, 1, 0, 0, -1, 0, 0, 0, 0, 0, 1, 0, 1, 2, 3, 1};
        float[] b = new float[]{0, -1, 0, 0, 1, 0, 0, 0, 0, 0, 1, 0, -2, 1, -3, 1};
        float[] product = DiagCtrz2.mulMM$app_debug(p, 0, b, 0);
        float[] identity = translation(0, 0, 0);
        for (int i = 0; i < 16; i++) {
            assertEquals("element " + i, identity[i], product[i], 0.0f);
        }
        float[] skin = DiagCtrz2.skinTranslation$app_debug(p, 0, b, 0);
        assertEquals(0.0f, skin[0], 0.0f);
        assertEquals(0.0f, skin[1], 0.0f);
        assertEquals(0.0f, skin[2], 0.0f);
    }

    @Test
    public void skinTranslationReadsPlantedErrorAndOrder() {
        // Planted bind error: palette root at z=0.9, the asset's
        // invBind only removes 0.55 -> skin reads +0.35.
        float[] skin = DiagCtrz2.skinTranslation$app_debug(
                translation(0, 0, 0.9f), 0, translation(0, 0, -0.55f), 0);
        assertEquals(0.0f, skin[0], EPS);
        assertEquals(0.0f, skin[1], EPS);
        assertEquals(0.35f, skin[2], EPS);
        // Order: palette Rz(+90) (no translation) o invBind
        // T(1,0,0) rotates the invBind translation to (0,1,0);
        // the transposed product would read (1,0,0).
        float[] rz90 = new float[]{0, 1, 0, 0, -1, 0, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1};
        float[] t100 = translation(1, 0, 0);
        float[] ordered = DiagCtrz2.skinTranslation$app_debug(rz90, 0, t100, 0);
        assertEquals(0.0f, ordered[0], EPS);
        assertEquals(1.0f, ordered[1], EPS);
        assertEquals(0.0f, ordered[2], EPS);
        float[] transposed = DiagCtrz2.skinTranslation$app_debug(t100, 0, rz90, 0);
        assertEquals(1.0f, transposed[0], EPS);
        assertEquals(0.0f, transposed[1], EPS);
    }

    // (2) bindShape scalars -------------------------------------

    @Test
    public void bindShapeDetAndRotationFlag() {
        float[] identity = translation(0.1f, 0.2f, 0.3f);
        assertEquals(1.0f, DiagCtrz2.bindShapeDet$app_debug(identity), EPS);
        assertFalse(DiagCtrz2.bindShapeHasRotation$app_debug(identity));
        // Rx(-90): y -> -z, z -> y; det +1, rotation flagged.
        float[] rx = new float[]{1, 0, 0, 0, 0, 0, -1, 0, 0, 1, 0, 0, 0.1f, 0.2f, 0.3f, 1};
        assertEquals(1.0f, DiagCtrz2.bindShapeDet$app_debug(rx), EPS);
        assertTrue(DiagCtrz2.bindShapeHasRotation$app_debug(rx));
        // Uniform scale 2: det 8; the 3x3 differs from identity,
        // so the flag is 1 by the spec's wording.
        float[] scale = new float[]{2, 0, 0, 0, 0, 2, 0, 0, 0, 0, 2, 0, 1, 2, 3, 1};
        assertEquals(8.0f, DiagCtrz2.bindShapeDet$app_debug(scale), EPS);
        assertTrue(DiagCtrz2.bindShapeHasRotation$app_debug(scale));
    }

    // (3) foot-vertex chain -------------------------------------

    /** Rx(-90) + translation (0.1, 0.2, 0.3): (x,y,z) -> (x+0.1, z+0.2, -y+0.3). */
    private static float[] fixtureBindShape() {
        return new float[]{1, 0, 0, 0, 0, 0, -1, 0, 0, 1, 0, 0, 0.1f, 0.2f, 0.3f, 1};
    }

    /** Palette: hip T(0,0,1.0), knee T(0,0,0.5), ankle T(0,0,0.1). */
    private static float[] fixturePalette() {
        float[] jointWorld = new float[25 * 16];
        putTranslation(jointWorld, 21, 0, 0, 1.0f);
        putTranslation(jointWorld, 22, 0, 0, 0.5f);
        putTranslation(jointWorld, 23, 0, 0, 0.1f);
        return jointWorld;
    }

    /** invBind: hip/knee exact inverses; ankle planted +0.35 wrong. */
    private static float[] fixtureInvBind() {
        float[] invBind = new float[3 * 16];
        System.arraycopy(translation(0, 0, -1.0f), 0, invBind, 0, 16);
        System.arraycopy(translation(0, 0, -0.5f), 0, invBind, 16, 16);
        System.arraycopy(translation(0, 0, 0.25f), 0, invBind, 32, 16);
        return invBind;
    }

    private static final int[] FIXTURE_JOINT_MAP = {21, 22, 23};

    @Test
    public void footVertexLandsThroughTheFullChain() {
        float[] positions = {
                0, 0.5f, 0,      // v0: bs z = -0.2, hip
                0, 0.9f, 0.1f,   // v1: bs z = -0.6, ankle .75 / knee .25 <- winner
                0, 0.2f, 0,      // v2: bs z = +0.1, hip
                0, 2.0f, 0,      // v3: bs z = -1.7 but weightless -> skipped
        };
        int[] jointIdx = {
                0, 0, 0, 0,
                2, 1, 0, 0,
                0, 0, 0, 0,
                0, 0, 0, 0,
        };
        float[] weights = {
                1, 0, 0, 0,
                0.75f, 0.25f, 0, 0,
                1, 0, 0, 0,
                0, 0, 0, 0,
        };
        float[] foot = DiagCtrz2.footVertex$app_debug(positions, 4, jointIdx, weights,
                fixtureBindShape(), fixturePalette(), FIXTURE_JOINT_MAP,
                fixtureInvBind(), translation(10, 20, 21.5f));
        // Hand-computed: fv_bind = bs o (0,0.9,0.1) = (0.1, 0.3, -0.6);
        // S = .75*T(0,0,0.35) + .25*I -> translation z 0.2625;
        // fv_land = (10,20,21.5) + (0.1, 0.3, -0.6+0.2625).
        assertEquals(23, (int) foot[0]);
        assertEquals(0.75f, foot[1], EPS);
        assertEquals(0.1f, foot[2], EPS);
        assertEquals(0.3f, foot[3], EPS);
        assertEquals(-0.6f, foot[4], EPS);
        assertEquals(10.1f, foot[5], EPS);
        assertEquals(20.3f, foot[6], EPS);
        assertEquals(21.1625f, foot[7], EPS);
    }

    @Test
    public void footVertexBindExactSingleInfluence() {
        float[] positions = {0, 0.5f, 0};
        int[] jointIdx = {0, 0, 0, 0};
        float[] weights = {1, 0, 0, 0};
        float[] foot = DiagCtrz2.footVertex$app_debug(positions, 1, jointIdx, weights,
                fixtureBindShape(), fixturePalette(), FIXTURE_JOINT_MAP,
                fixtureInvBind(), translation(10, 20, 21.5f));
        // skin_hip = I exactly, so land = model o bs o v.
        assertEquals(21, (int) foot[0]);
        assertEquals(1.0f, foot[1], EPS);
        assertEquals(0.1f, foot[2], EPS);
        assertEquals(0.2f, foot[3], EPS);
        assertEquals(-0.2f, foot[4], EPS);
        assertEquals(10.1f, foot[5], EPS);
        assertEquals(20.2f, foot[6], EPS);
        assertEquals(21.3f, foot[7], EPS);
    }

    @Test
    public void footVertexNoneWhenAllWeightless() {
        float[] positions = {0, 0.5f, 0, 0, 0.9f, 0};
        int[] jointIdx = {0, 0, 0, 0, 0, 0, 0, 0};
        float[] weights = new float[8];
        assertNull(DiagCtrz2.footVertex$app_debug(positions, 2, jointIdx, weights,
                fixtureBindShape(), fixturePalette(), FIXTURE_JOINT_MAP,
                fixtureInvBind(), translation(10, 20, 21.5f)));
    }

    // (4) fold stash --------------------------------------------

    @Test
    public void foldStashRecordsLegChainClonesAndAbsence() {
        Object skel = new Object();
        Map<SLSkeletonBoneID, float[]> resolved =
                new EnumMap<>(SLSkeletonBoneID.class);
        float[] pelvis = new float[]{-0.092f, 0.0f, 0.4608f};
        resolved.put(SLSkeletonBoneID.mPelvis, pelvis);
        resolved.put(SLSkeletonBoneID.mHipLeft, new float[]{0.01f, 0.0f, 0.02f});
        resolved.put(SLSkeletonBoneID.mChest, new float[]{5.0f, 5.0f, 5.0f});
        DiagCtrz2.noteFold$app_debug(skel, resolved);
        pelvis[2] = 9.0f; // the accumulator's array is reused later
        float[] read = DiagCtrz2.foldOverride$app_debug(skel, SLSkeletonBoneID.mPelvis);
        assertEquals(-0.092f, read[0], 0.0f);
        assertEquals(0.4608f, read[2], 0.0f);
        assertEquals(0.02f, DiagCtrz2.foldOverride$app_debug(
                skel, SLSkeletonBoneID.mHipLeft)[2], 0.0f);
        assertNull("joint the fold did not admit reads as none",
                DiagCtrz2.foldOverride$app_debug(skel, SLSkeletonBoneID.mKneeLeft));
        assertNull("non-staged joints are not kept",
                DiagCtrz2.foldOverride$app_debug(skel, SLSkeletonBoneID.mChest));
        assertNull(DiagCtrz2.foldOverride$app_debug(new Object(), SLSkeletonBoneID.mPelvis));
        assertNull(DiagCtrz2.foldOverride$app_debug(null, SLSkeletonBoneID.mPelvis));
        DiagCtrz2.noteFold$app_debug(new Object(), null);
    }

    // (5) rate gate ----------------------------------------------

    @Test
    public void gateCapsPerCavAndGlobally() {
        Object cav1 = new Object();
        Object cav2 = new Object();
        assertTrue(DiagCtrz2.gate$app_debug(cav1));
        assertFalse("same CAV inside its second must be refused",
                DiagCtrz2.gate$app_debug(cav1));
        assertTrue(DiagCtrz2.gate$app_debug(cav2));
        for (int i = 0; i < 4; i++) {
            assertTrue(DiagCtrz2.gate$app_debug(new Object()));
        }
        assertFalse("seventh sample inside one second must be refused",
                DiagCtrz2.gate$app_debug(new Object()));
        assertEquals(6, DiagCtrz2.diagCtrz2Emitted$app_debug());
        DiagCtrz2.diagCtrz2Reset$app_debug();
        assertTrue("reset re-arms the gate", DiagCtrz2.gate$app_debug(cav1));
    }

    // (6) emission format ----------------------------------------

    @Test
    public void emitFormatsTheSpecLine() {
        float[][] ovr = new float[9][];
        ovr[0] = new float[]{-0.092f, 0.0f, 0.4608f};
        ovr[1] = new float[]{0.01f, 0.0f, 0.02f};
        float[][] pal = {
                {0.0f, 0.0f, 0.4608f},
                {0.09f, 0.0f, 0.42f},
                {0.09f, 0.0f, 0.21f},
                {0.09f, 0.0f, 0.05f},
                {0.09f, 0.0f, 0.02f},
                {-0.09f, 0.0f, 0.42f},
                {-0.09f, 0.0f, 0.21f},
                {-0.09f, 0.0f, 0.05f},
                {-0.09f, 0.0f, 0.02f},
        };
        float[][] ib = new float[9][];
        ib[0] = new float[]{0.092f, 0.0f, -0.4608f};
        ib[2] = new float[]{0.0f, 0.0f, -0.21f};
        ib[3] = new float[]{0.0f, 0.0f, 0.30f};
        ib[4] = new float[]{0.0f, 0.0f, -0.02f};
        ib[6] = new float[]{0.0f, 0.0f, -0.21f};
        ib[7] = new float[]{0.0f, 0.0f, -0.05f};
        ib[8] = new float[]{0.0f, 0.0f, -0.02f};
        float[][] skin = new float[9][];
        skin[0] = new float[]{0.0f, 0.0f, 0.0f};
        skin[2] = new float[]{0.0f, 0.0f, 0.0f};
        skin[3] = new float[]{0.0f, 0.0f, 0.35f};
        skin[4] = new float[]{0.0f, 0.0f, 0.0f};
        skin[6] = new float[]{0.0f, 0.0f, 0.0f};
        skin[7] = new float[]{0.0f, 0.0f, 0.0f};
        skin[8] = new float[]{0.0f, 0.0f, 0.0f};
        DiagCtrz2.emit$app_debug("cav-uuid", "mesh-uuid",
                new float[]{0.1f, 0.2f, 0.3f}, 1, 1.0f,
                ovr, pal, ib, skin,
                "mAnkleLeft", 0.75f,
                new float[]{0.1f, 0.3f, -0.6f},
                new float[]{10.1f, 20.3f, 21.1625f},
                21.0f, 0.1625f);
        List<String> mirror = DiagLog.diagMirror$app_debug();
        assertEquals(1, mirror.size());
        assertEquals(
                "CTRZ2 cav=cav-uuid mesh=mesh-uuid"
                + " bs_t=(0.1000,0.2000,0.3000) bs_rot=1 bs_det=1.0000"
                + " ovr_mPelvis=(-0.0920,0.0000,0.4608)"
                + " pal_mPelvis_t=(0.0000,0.0000,0.4608)"
                + " ib_mPelvis_t=(0.0920,0.0000,-0.4608)"
                + " skin_mPelvis_t=(0.0000,0.0000,0.0000)"
                + " ovr_mHipLeft=(0.0100,0.0000,0.0200)"
                + " pal_mHipLeft_t=(0.0900,0.0000,0.4200)"
                + " ib_mHipLeft_t=none"
                + " skin_mHipLeft_t=none"
                + " ovr_mKneeLeft=none"
                + " pal_mKneeLeft_t=(0.0900,0.0000,0.2100)"
                + " ib_mKneeLeft_t=(0.0000,0.0000,-0.2100)"
                + " skin_mKneeLeft_t=(0.0000,0.0000,0.0000)"
                + " ovr_mAnkleLeft=none"
                + " pal_mAnkleLeft_t=(0.0900,0.0000,0.0500)"
                + " ib_mAnkleLeft_t=(0.0000,0.0000,0.3000)"
                + " skin_mAnkleLeft_t=(0.0000,0.0000,0.3500)"
                + " ovr_mFootLeft=none"
                + " pal_mFootLeft_t=(0.0900,0.0000,0.0200)"
                + " ib_mFootLeft_t=(0.0000,0.0000,-0.0200)"
                + " skin_mFootLeft_t=(0.0000,0.0000,0.0000)"
                + " ovr_mHipRight=none"
                + " pal_mHipRight_t=(-0.0900,0.0000,0.4200)"
                + " ib_mHipRight_t=none"
                + " skin_mHipRight_t=none"
                + " ovr_mKneeRight=none"
                + " pal_mKneeRight_t=(-0.0900,0.0000,0.2100)"
                + " ib_mKneeRight_t=(0.0000,0.0000,-0.2100)"
                + " skin_mKneeRight_t=(0.0000,0.0000,0.0000)"
                + " ovr_mAnkleRight=none"
                + " pal_mAnkleRight_t=(-0.0900,0.0000,0.0500)"
                + " ib_mAnkleRight_t=(0.0000,0.0000,-0.0500)"
                + " skin_mAnkleRight_t=(0.0000,0.0000,0.0000)"
                + " ovr_mFootRight=none"
                + " pal_mFootRight_t=(-0.0900,0.0000,0.0200)"
                + " ib_mFootRight_t=(0.0000,0.0000,-0.0200)"
                + " skin_mFootRight_t=(0.0000,0.0000,0.0000)"
                + " fv_joint=mAnkleLeft fv_w=0.7500"
                + " fv_bind=(0.1000,0.3000,-0.6000)"
                + " fv_land=(10.1000,20.3000,21.1625)"
                + " ground_z=21.0000 fv_float=0.1625",
                mirror.get(0));
        assertEquals(mirror, DiagCtrz2.diagCtrz2History$app_debug());
    }
}
