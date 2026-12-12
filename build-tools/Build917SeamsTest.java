import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.lumiyaviewer.lumiya.render.animesh.ControlAvatar;
import com.lumiyaviewer.lumiya.render.avatar.AnimationSkeletonData;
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
 * BUILD 9.17 rig proof: pelvis-zero parity.
 *
 * A pelvis-attached animesh tail floated above the head on
 * 9.14-9.16 and seats in Firestorm (Nessa's decider). The
 * parity divergence: Linden/Firestorm initialise the pelvis
 * joint position to (0,0,0) (SL-315,
 * LLAvatarAppearance::buildCharacter) -- mRoot carries
 * placement, the pelvis local is the alt-bind override value
 * or zero. Lumiya's CAV skeleton kept template bind
 * (0,0,1.067) when the fold carried no mPelvis entry, adding
 * +0.94 m to every vertex. 9.17 writes the Firestorm zero
 * into the CAV fold for attached bone-point animesh with no
 * mPelvis entry; override-carrying linksets are a strict
 * no-op; standalone/Centre/HUD excluded.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class Build917SeamsTest {

    private static String source(String rel) throws Exception {
        return new String(Files.readAllBytes(Paths.get(
                System.getProperty("user.dir"), "..", rel)),
                StandardCharsets.UTF_8);
    }

    // Tail-class fold: tail-chain entries, no mPelvis entry.
    private static MeshJointTranslations tailFold() {
        MeshJointTranslations fold = new MeshJointTranslations();
        EnumMap<SLSkeletonBoneID, float[]> t =
                new EnumMap<>(SLSkeletonBoneID.class);
        t.put(SLSkeletonBoneID.mTail1,
                new float[]{-0.116f, 0f, 0.047f});
        t.put(SLSkeletonBoneID.mTail2,
                new float[]{-0.10f, 0f, 0.01f});
        fold.addMeshOverrides(UUID.randomUUID(), t, 0f);
        return fold;
    }

    // Kathryn-class fold: attachment-frame mPelvis winner.
    private static MeshJointTranslations kathrynFold() {
        MeshJointTranslations fold = new MeshJointTranslations();
        EnumMap<SLSkeletonBoneID, float[]> t =
                new EnumMap<>(SLSkeletonBoneID.class);
        t.put(SLSkeletonBoneID.mPelvis,
                new float[]{-0.078f, 0f, 0.167f});
        t.put(SLSkeletonBoneID.mTail1,
                new float[]{-0.116f, 0f, 0.047f});
        fold.addMeshOverrides(UUID.randomUUID(), t, 0f);
        return fold;
    }

    // Compose a template skeleton under a fold (plus optional
    // tail wag rotation) and read joint globals.
    private static float[] globals(MeshJointTranslations fold,
            SLSkeletonBoneID bone, float wagRadians) {
        SLDefaultSkeleton skel = new SLDefaultSkeleton();
        for (Map.Entry<SLSkeletonBoneID, float[]> e
                : fold.jointTranslations.entrySet()) {
            float[] v = e.getValue();
            SLSkeletonBone b = skel.getBones().get(e.getKey());
            if (b != null) {
                b.setPositionOverride(
                        new LLVector3(v[0], v[1], v[2]));
            }
        }
        SLSkeletonBone[] order =
                new SLSkeletonBone[SLSkeletonBoneID.VALUES.length];
        skel.getRootBone().prepareSkeleton(order, 0);
        AnimationSkeletonData anim = new AnimationSkeletonData();
        if (wagRadians != 0f) {
            // Yaw the tail chain about z at mTail1/mTail2, as a
            // wag animation's rotation channel would.
            float c = (float) Math.cos(wagRadians);
            float s = (float) Math.sin(wagRadians);
            for (SLSkeletonBoneID id : new SLSkeletonBoneID[]{
                    SLSkeletonBoneID.mTail1,
                    SLSkeletonBoneID.mTail2}) {
                int base = id.getAnimatedIndex() * 16;
                float[] m = anim.getAnimMatrix();
                m[base] = c; m[base + 1] = s;
                m[base + 4] = -s; m[base + 5] = c;
            }
        }
        float[] jointMatrix =
                new float[SLSkeletonBoneID.VALUES.length * 16];
        float[] jointWorld = new float[
                (SLSkeletonBoneID.VALUES.length + 47) * 16];
        for (SLSkeletonBone b : order) {
            if (b != null) {
                b.updateGlobalPos(anim, jointMatrix, jointWorld);
            }
        }
        int base = bone.ordinal() * 16;
        return new float[]{jointWorld[base + 12],
                jointWorld[base + 13], jointWorld[base + 14]};
    }

    @Test
    public void noEntryFoldSeatsAtFirestormZero() {
        MeshJointTranslations fold = tailFold();
        float[] before = globals(fold, SLSkeletonBoneID.mTail1, 0f);
        assertEquals(1.114f, before[2], 0.01f);
        assertTrue(ControlAvatar.applyPelvisZeroParity(
                fold, 10, true, 3));
        float[] p = fold.jointTranslations.get(
                SLSkeletonBoneID.mPelvis);
        assertEquals(0f, p[0], 0f);
        assertEquals(0f, p[1], 0f);
        assertEquals(0f, p[2], 0f);
        float[] pelvis = globals(fold, SLSkeletonBoneID.mPelvis, 0f);
        float[] tail = globals(fold, SLSkeletonBoneID.mTail1, 0f);
        assertEquals(0f, pelvis[2], 0.001f);
        // Tail base rides its local above the zeroed root:
        // frame (-0.15) + 0.047 seats at the wearer pelvis,
        // exactly Firestorm's composition.
        assertEquals(0.047f, tail[2], 0.01f);
        assertEquals(1.067f, before[2] - tail[2], 0.01f);
        // Sibling entries unchanged.
        assertEquals(-0.116f, fold.jointTranslations.get(
                SLSkeletonBoneID.mTail1)[0], 0f);
    }

    @Test
    public void overridePresentIsStrictNoOp() {
        MeshJointTranslations fold = kathrynFold();
        int sizeBefore = fold.jointTranslations.size();
        assertFalse(ControlAvatar.applyPelvisZeroParity(
                fold, 10, true, 3));
        assertEquals(sizeBefore, fold.jointTranslations.size());
        float[] p = fold.jointTranslations.get(
                SLSkeletonBoneID.mPelvis);
        assertEquals(-0.078f, p[0], 0f);
        assertEquals(0.167f, p[2], 0f);
        float[] pelvis = globals(fold, SLSkeletonBoneID.mPelvis, 0f);
        assertEquals(0.167f, pelvis[2], 0.01f);
    }

    @Test
    public void exclusionsDoNotEngage() {
        // Standalone.
        assertFalse(ControlAvatar.applyPelvisZeroParity(
                tailFold(), 10, false, 3));
        // Avatar Center (40, parked).
        assertFalse(ControlAvatar.applyPelvisZeroParity(
                tailFold(), 40, true, 3));
        // HUD point (35).
        assertFalse(ControlAvatar.applyPelvisZeroParity(
                tailFold(), 35, true, 3));
        // No rigged members collected yet.
        assertFalse(ControlAvatar.applyPelvisZeroParity(
                tailFold(), 10, true, 0));
        // Invalid point ids.
        assertFalse(ControlAvatar.applyPelvisZeroParity(
                tailFold(), -1, true, 3));
        assertFalse(ControlAvatar.applyPelvisZeroParity(
                tailFold(), 999, true, 3));
        // Tail Base point (43) is a bone point: engages.
        assertTrue(ControlAvatar.applyPelvisZeroParity(
                tailFold(), 43, true, 3));
    }

    @Test
    public void unverifiableFoldDoesNotEngage() {
        MeshJointTranslations fold = tailFold();
        fold.jointTranslations.put(SLSkeletonBoneID.mTail3,
                new float[]{Float.NaN, 0f, 0f});
        assertFalse(ControlAvatar.applyPelvisZeroParity(
                fold, 10, true, 3));
        assertFalse(fold.jointTranslations.containsKey(
                SLSkeletonBoneID.mPelvis));
    }

    @Test
    public void wagComposesThroughRebasedRoot() {
        MeshJointTranslations seated = tailFold();
        assertTrue(ControlAvatar.applyPelvisZeroParity(
                seated, 10, true, 3));
        MeshJointTranslations unseated = tailFold();
        float[] tipStill = globals(seated,
                SLSkeletonBoneID.mTail6, 0f);
        float[] tipWag = globals(seated,
                SLSkeletonBoneID.mTail6, 0.5f);
        float[] tipWagUnseated = globals(unseated,
                SLSkeletonBoneID.mTail6, 0.5f);
        float[] tipStillUnseated = globals(unseated,
                SLSkeletonBoneID.mTail6, 0f);
        // The wag moves the tip materially...
        double moved = Math.hypot(tipWag[0] - tipStill[0],
                tipWag[1] - tipStill[1]);
        assertTrue("wag moves tip: " + moved, moved > 0.02);
        // ...by exactly the same delta as through the
        // un-rebased root (animation composition unchanged,
        // only the root local translation differs)...
        assertEquals(tipWagUnseated[0] - tipStillUnseated[0],
                tipWag[0] - tipStill[0], 0.001f);
        assertEquals(tipWagUnseated[1] - tipStillUnseated[1],
                tipWag[1] - tipStill[1], 0.001f);
        // ...and the pelvis stays seated while wagging.
        float[] pelvisWag = globals(seated,
                SLSkeletonBoneID.mPelvis, 0.5f);
        assertEquals(0f, pelvisWag[2], 0.001f);
    }

    @Test
    public void sourcePins() throws Exception {
        String cav = source("app/src/main/java/com/lumiyaviewer/"
                + "lumiya/render/animesh/ControlAvatar.java");
        assertTrue(cav.contains("applyPelvisZeroParity(translations,"));
        assertTrue(cav.contains("SL-315"));
        // Pelvis fence: composeModelMatrix pelvis term present.
        assertTrue(cav.contains("pelvisTerm"));
        // Wearer fold never engages the CAV rule.
        String wearer = source("app/src/main/java/com/lumiyaviewer/"
                + "lumiya/render/avatar/DrawableAvatar.java");
        assertFalse(wearer.contains("applyPelvisZeroParity"));
    }
}
