import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.lumiyaviewer.lumiya.slproto.avatar.SLDefaultSkeleton;
import com.lumiyaviewer.lumiya.slproto.avatar.SLSkeletonBone;
import com.lumiyaviewer.lumiya.slproto.avatar.SLSkeletonBoneID;
import com.lumiyaviewer.lumiya.slproto.mesh.MeshJointTranslations;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.EnumMap;
import java.util.Map;
import java.util.UUID;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/**
 * BUILD 9.16 rig proof: floating animesh tail.
 *
 * 9.14 made collision-volume overrides live everywhere,
 * including the control-avatar fold; a worn animesh tail
 * whose segments blend to BUTT/PELVIS floated on 9.14 and
 * still floated on 9.15 (its gate admits legitimate-looking
 * local CV entries). 9.16 strips CV entries from the CAV
 * fold only, restoring the pre-9.14 inert-CV control
 * skeleton the build-68 placement was verified with.
 * Wearer fold (9.14 deformer fix), true-joint entries
 * (mPelvis, tail chain), pelvis fixup and composeModelMatrix
 * are untouched.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class Build916SeamsTest {

    private static String source(String rel) throws Exception {
        return new String(Files.readAllBytes(Paths.get(
                System.getProperty("user.dir"), "..", rel)),
                StandardCharsets.UTF_8);
    }

    // A tail-class fold: CV entries that pass the 9.15 gate
    // (local, within 0.35 m of default), tail-chain and
    // pelvis true-joint entries, and a pelvis fixup.
    private static MeshJointTranslations tailFold(boolean lock) {
        MeshJointTranslations fold = new MeshJointTranslations();
        EnumMap<SLSkeletonBoneID, float[]> t =
                new EnumMap<>(SLSkeletonBoneID.class);
        t.put(SLSkeletonBoneID.BUTT,
                new float[]{-0.20f, 0f, 0.10f});
        t.put(SLSkeletonBoneID.PELVIS,
                new float[]{-0.15f, 0f, 0.12f});
        t.put(SLSkeletonBoneID.CHEST,
                new float[]{0.05f, 0f, 0.20f});
        t.put(SLSkeletonBoneID.mTail1,
                new float[]{-0.20f, 0f, 0.05f});
        t.put(SLSkeletonBoneID.mTail2,
                new float[]{-0.22f, 0f, 0f});
        t.put(SLSkeletonBoneID.mPelvis,
                new float[]{0f, 0f, 0.90f});
        fold.addMeshOverrides(UUID.randomUUID(), t, 0.05f, lock);
        return fold;
    }

    private static void applyTo(MeshJointTranslations fold,
            SLDefaultSkeleton skel) {
        for (Map.Entry<SLSkeletonBoneID, float[]> e
                : fold.jointTranslations.entrySet()) {
            float[] v = e.getValue();
            skel.getBones().get(e.getKey()).setPositionOverride(
                    new LLVector3(v[0], v[1], v[2]));
        }
    }

    @Test
    public void cavFoldStripsCollisionVolumesOnly() {
        MeshJointTranslations fold = tailFold(false);
        fold.removeCollisionVolumeOverrides();
        assertFalse(fold.jointTranslations.containsKey(
                SLSkeletonBoneID.BUTT));
        assertFalse(fold.jointTranslations.containsKey(
                SLSkeletonBoneID.PELVIS));
        assertFalse(fold.jointTranslations.containsKey(
                SLSkeletonBoneID.CHEST));
        // Tail chain and pelvis true joints survive verbatim.
        assertEquals(-0.20f, fold.jointTranslations
                .get(SLSkeletonBoneID.mTail1)[0], 1e-6f);
        assertEquals(-0.22f, fold.jointTranslations
                .get(SLSkeletonBoneID.mTail2)[0], 1e-6f);
        assertEquals(0.90f, fold.jointTranslations
                .get(SLSkeletonBoneID.mPelvis)[2], 1e-6f);
        // Pelvis fixup untouched (winner-take-all fence).
        assertEquals(0.05f, fold.pelvisOffset, 1e-6f);
    }

    @Test
    public void strippedFoldLeavesCvAtAuthoredDefault() {
        MeshJointTranslations fold = tailFold(false);
        fold.removeCollisionVolumeOverrides();
        SLDefaultSkeleton skel = new SLDefaultSkeleton();
        applyTo(fold, skel);
        // BUTT/PELVIS at authored defaults: the pre-9.14
        // inert-CV control skeleton.
        assertEquals(-0.06f, skel.getBones()
                .get(SLSkeletonBoneID.BUTT).getPositionX(), 1e-6f);
        assertEquals(-0.10f, skel.getBones()
                .get(SLSkeletonBoneID.BUTT).getPositionZ(), 1e-6f);
        assertEquals(-0.01f, skel.getBones()
                .get(SLSkeletonBoneID.PELVIS).getPositionX(), 1e-6f);
        // Tail chain still folds.
        assertEquals(-0.20f, skel.getBones()
                .get(SLSkeletonBoneID.mTail1).getPositionX(), 1e-6f);
        assertEquals(0.90f, skel.getBones()
                .get(SLSkeletonBoneID.mPelvis).getPositionZ(), 1e-6f);
    }

    @Test
    public void wearerFoldStillLandsCvOverride() {
        // 9.14 fence: without the CAV strip, the same fold's
        // CV entries land (deformer bodies).
        MeshJointTranslations fold = tailFold(false);
        SLDefaultSkeleton skel = new SLDefaultSkeleton();
        applyTo(fold, skel);
        assertEquals(-0.20f, skel.getBones()
                .get(SLSkeletonBoneID.BUTT).getPositionX(), 1e-6f);
        assertEquals(0.10f, skel.getBones()
                .get(SLSkeletonBoneID.BUTT).getPositionZ(), 1e-6f);
        assertEquals(0.20f, skel.getBones()
                .get(SLSkeletonBoneID.CHEST).getPositionZ(), 1e-6f);
    }

    @Test
    public void stripAlsoDropsCvScaleLocks() {
        MeshJointTranslations fold = tailFold(true);
        assertTrue(fold.isScaleLocked(SLSkeletonBoneID.BUTT));
        fold.removeCollisionVolumeOverrides();
        assertFalse(fold.isScaleLocked(SLSkeletonBoneID.BUTT));
        assertFalse(fold.isScaleLocked(SLSkeletonBoneID.CHEST));
        assertTrue(fold.isScaleLocked(SLSkeletonBoneID.mTail1));
        assertTrue(fold.isScaleLocked(SLSkeletonBoneID.mPelvis));
    }

    @Test
    public void stripIsIdempotentAndEmptySafe() {
        MeshJointTranslations empty = new MeshJointTranslations();
        empty.removeCollisionVolumeOverrides();
        assertTrue(empty.jointTranslations.isEmpty());
        MeshJointTranslations fold = tailFold(false);
        fold.removeCollisionVolumeOverrides();
        int n = fold.jointTranslations.size();
        fold.removeCollisionVolumeOverrides();
        assertEquals(n, fold.jointTranslations.size());
    }

    @Test
    public void tailBaseAnchorGate() {
        // mTail1 default (-0.116, 0, 0.047), Tail Base anchor.
        SLSkeletonBone tail = new SLDefaultSkeleton().getBones()
                .get(SLSkeletonBoneID.mTail1);
        LLVector3 def = tail.getDefaultPosition();
        // Global-frame entry (default + pelvis height):
        // rejected -- it floated the anchor ~+1.07 m.
        assertFalse(SLSkeletonBone.isAdmissibleOverride(
                SLSkeletonBoneID.mTail1, def,
                def.getX(), 0f, def.getZ() + 1.067f));
        // Epsilon filler: rejected.
        assertFalse(SLSkeletonBone.isAdmissibleOverride(
                SLSkeletonBoneID.mTail1, def, 0f, 0f, 0.001f));
        // Legitimate cm-scale deformer move: admitted.
        assertTrue(SLSkeletonBone.isAdmissibleOverride(
                SLSkeletonBoneID.mTail1, def,
                def.getX() - 0.05f, 0f, def.getZ() - 0.03f));
        // Segment joints keep no distance gate (long tail).
        SLSkeletonBone tail2 = new SLDefaultSkeleton().getBones()
                .get(SLSkeletonBoneID.mTail2);
        assertTrue(SLSkeletonBone.isAdmissibleOverride(
                SLSkeletonBoneID.mTail2, tail2.getDefaultPosition(),
                tail2.getDefaultPosition().getX() - 0.5f, 0f, 0f));
        // Applying the global-frame entry leaves anchor put.
        tail.setPositionOverride(new LLVector3(
                def.getX(), 0f, def.getZ() + 1.067f));
        assertEquals(def.getZ(), tail.getPositionZ(), 1e-6f);
    }

    @Test
    public void sourcePinning() throws Exception {
        String cav = source("app/src/main/java/com/lumiyaviewer/"
                + "lumiya/render/animesh/ControlAvatar.java");
        assertTrue(cav.contains(
                "translations.removeCollisionVolumeOverrides();"));
        // Build-68 pelvis fence: composition term present and
        // the strip is the only fold change.
        assertTrue(cav.contains(
                "float attachTranslateZ = -rootBone.getPositionZ() + pelvisTerm;"));
        assertTrue(cav.contains("applyComposedModelToProgram$app_debug"));

        String fold = source("app/src/main/java/com/lumiyaviewer/"
                + "lumiya/slproto/mesh/MeshJointTranslations.java");
        assertTrue(fold.contains(
                "public final void removeCollisionVolumeOverrides()"));

        // Wearer fold must NOT strip: 9.14 deformer fix.
        String avatar = source("app/src/main/java/com/lumiyaviewer/"
                + "lumiya/render/avatar/DrawableAvatar.java");
        assertFalse(avatar.contains("removeCollisionVolumeOverrides"));
    }
}
