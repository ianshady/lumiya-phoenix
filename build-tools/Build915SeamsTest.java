import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.lumiyaviewer.lumiya.render.avatar.DrawableAvatar;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.avatar.SLDefaultSkeleton;
import com.lumiyaviewer.lumiya.slproto.avatar.SLSkeletonBone;
import com.lumiyaviewer.lumiya.slproto.avatar.SLSkeletonBoneID;
import com.lumiyaviewer.lumiya.slproto.mesh.MeshJointTranslations;
import com.lumiyaviewer.lumiya.slproto.messages.ViewerEffect;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.EnumMap;
import java.util.UUID;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/**
 * BUILD 9.15 rig proof: floating tail + Reset Skeleton.
 *
 * Tail: 9.14 made collision-volume overrides live; exact-zero
 * and global-frame CV entries (exporter filler a tail base
 * blends to) and exact-zero extended-joint entries must be
 * rejected, while legitimate local deformer moves still land
 * (9.14 fence) and base joints stay untouched.
 *
 * Reset: any avatar (Firestorm other-avatar parity), honest
 * accepted return, HUD-effect decision table, picked-avatar
 * button wiring pins, and the visible-state fold clearing.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class Build915SeamsTest {

    private static String source(String rel) throws Exception {
        return new String(Files.readAllBytes(Paths.get(
                System.getProperty("user.dir"), "..", rel)),
                StandardCharsets.UTF_8);
    }

    private static SLSkeletonBone bone(SLSkeletonBoneID id) {
        return new SLDefaultSkeleton().getBones().get(id);
    }

    @Test
    public void zeroCollisionVolumeEntryRejected() {
        // BUTT authored default (-0.06, 0, -0.1): a zero entry
        // admitted in 9.14 moved it to the pelvis origin,
        // floating a tail base weighted to BUTT.
        SLSkeletonBone butt = bone(SLSkeletonBoneID.BUTT);
        assertEquals(-0.06f, butt.getDefaultPosition().getX(), 1e-6f);
        assertEquals(-0.1f, butt.getDefaultPosition().getZ(), 1e-6f);
        assertFalse(SLSkeletonBone.isAdmissibleOverride(
                SLSkeletonBoneID.BUTT, butt.getDefaultPosition(),
                0f, 0f, 0f));
        butt.setPositionOverride(new LLVector3(0f, 0f, 0f));
        assertEquals(-0.06f, butt.getPositionX(), 1e-6f);
        assertEquals(-0.1f, butt.getPositionZ(), 1e-6f);
    }

    @Test
    public void globalFrameCollisionVolumeEntryRejected() {
        // Authored offset + pelvis height (~0.967 z): the
        // ~1 m float class.
        SLSkeletonBone butt = bone(SLSkeletonBoneID.BUTT);
        assertFalse(SLSkeletonBone.isAdmissibleOverride(
                SLSkeletonBoneID.BUTT, butt.getDefaultPosition(),
                -0.06f, 0f, 0.967f));
        butt.setPositionOverride(new LLVector3(-0.06f, 0f, 0.967f));
        assertEquals(-0.1f, butt.getPositionZ(), 1e-6f);
    }

    @Test
    public void legitimateLocalDeformerMovesStillLand() {
        // 9.14 fence: CHEST (0.05,0,0.20) vs default
        // (0.028,0,0.07) must still land, shape offset gone.
        SLSkeletonBone chest = bone(SLSkeletonBoneID.CHEST);
        assertTrue(SLSkeletonBone.isAdmissibleOverride(
                SLSkeletonBoneID.CHEST, chest.getDefaultPosition(),
                0.05f, 0f, 0.20f));
        chest.deform(new LLVector3(0f, 0f, 0.05f),
                new LLVector3(1f, 1f, 1f));
        chest.setPositionOverride(new LLVector3(0.05f, 0f, 0.20f));
        assertEquals(0.05f, chest.getPositionX(), 1e-6f);
        assertEquals(0.20f, chest.getPositionZ(), 1e-6f);
        // Legit local BUTT move (deformer) also lands.
        SLSkeletonBone butt = bone(SLSkeletonBoneID.BUTT);
        butt.setPositionOverride(new LLVector3(-0.10f, 0f, -0.14f));
        assertEquals(-0.10f, butt.getPositionX(), 1e-6f);
        assertEquals(-0.14f, butt.getPositionZ(), 1e-6f);
    }

    @Test
    public void zeroExtendedJointEntryRejected() {
        // mTail1 identity filler would collapse the tail chain
        // onto mPelvis and float a Tail Base attachment.
        SLSkeletonBone tail = bone(SLSkeletonBoneID.mTail1);
        float dx = tail.getDefaultPosition().getX();
        float dz = tail.getDefaultPosition().getZ();
        assertFalse(SLSkeletonBone.isAdmissibleOverride(
                SLSkeletonBoneID.mTail1, tail.getDefaultPosition(),
                0f, 0f, 0f));
        tail.setPositionOverride(new LLVector3(0f, 0f, 0f));
        assertEquals(dx, tail.getPositionX(), 1e-6f);
        assertEquals(dz, tail.getPositionZ(), 1e-6f);
        // A real moved tail SEGMENT bone (long-tail, >0.35
        // from default) is NOT distance-gated. (9.16 gates
        // mTail1 itself, the Tail Base anchor; see
        // Build916SeamsTest.)
        SLSkeletonBone tail2 = bone(SLSkeletonBoneID.mTail2);
        assertTrue(SLSkeletonBone.isAdmissibleOverride(
                SLSkeletonBoneID.mTail2, tail2.getDefaultPosition(),
                tail2.getDefaultPosition().getX() - 0.5f, 0f,
                tail2.getDefaultPosition().getZ()));
    }

    @Test
    public void baseJointEntriesUntouched() {
        // Pelvis fence: base joints admit as Firestorm does,
        // including zero.
        SLSkeletonBone pelvis = bone(SLSkeletonBoneID.mPelvis);
        assertTrue(SLSkeletonBone.isAdmissibleOverride(
                SLSkeletonBoneID.mPelvis,
                pelvis.getDefaultPosition(), 0f, 0f, 0f));
    }

    @Test
    public void foldPoisonDoesNotDisplaceTailBase() {
        // Fold carrying BUTT zero + mTail1 zero (the poison
        // set) leaves both at authored defaults; a legit
        // CHEST deformer entry in the same fold still lands.
        MeshJointTranslations fold = new MeshJointTranslations();
        EnumMap<SLSkeletonBoneID, float[]> t =
                new EnumMap<>(SLSkeletonBoneID.class);
        t.put(SLSkeletonBoneID.BUTT, new float[]{0f, 0f, 0f});
        t.put(SLSkeletonBoneID.mTail1, new float[]{0f, 0f, 0f});
        t.put(SLSkeletonBoneID.CHEST, new float[]{0.05f, 0f, 0.20f});
        fold.addMeshOverrides(UUID.randomUUID(), t, 0f, false);
        SLDefaultSkeleton skel = new SLDefaultSkeleton();
        for (java.util.Map.Entry<SLSkeletonBoneID, float[]> e
                : fold.jointTranslations.entrySet()) {
            float[] v = e.getValue();
            skel.getBones().get(e.getKey()).setPositionOverride(
                    new LLVector3(v[0], v[1], v[2]));
        }
        assertEquals(-0.06f, skel.getBones()
                .get(SLSkeletonBoneID.BUTT).getPositionX(), 1e-6f);
        assertEquals(-0.1f, skel.getBones()
                .get(SLSkeletonBoneID.BUTT).getPositionZ(), 1e-6f);
        assertEquals(0.20f, skel.getBones()
                .get(SLSkeletonBoneID.CHEST).getPositionZ(), 1e-6f);
    }

    @Test
    public void resetGateIsAppearanceOnly() {
        assertTrue(DrawableAvatar.shouldResetSkeleton(true));
        assertFalse(DrawableAvatar.shouldResetSkeleton(false));
    }

    private static ViewerEffect.Effect effect(int type,
            UUID source, UUID target, boolean animFlag) {
        ViewerEffect.Effect e = new ViewerEffect.Effect();
        e.ID = UUID.randomUUID();
        e.AgentID = source;
        e.Type = type;
        e.Duration = 1.0f;
        e.Color = new byte[4];
        ByteBuffer buf = ByteBuffer.allocate(17);
        buf.putLong(target.getMostSignificantBits());
        buf.putLong(target.getLeastSignificantBits());
        buf.put((byte) (animFlag ? 1 : 0));
        e.TypeData = buf.array();
        return e;
    }

    @Test
    public void hudEffectDecisionTable() {
        UUID me = UUID.randomUUID();
        UUID other = UUID.randomUUID();
        // Owner-issued: accepted.
        assertEquals(me, SLAgentCircuit.resetSkeletonTarget(
                effect(19, me, me, false)));
        assertTrue(SLAgentCircuit.resetSkeletonAnimationsFlag(
                effect(19, me, me, true)));
        assertFalse(SLAgentCircuit.resetSkeletonAnimationsFlag(
                effect(19, me, me, false)));
        // Someone else targeting me: ignored (owner-only).
        assertNull(SLAgentCircuit.resetSkeletonTarget(
                effect(19, other, me, false)));
        // Wrong type / malformed: ignored.
        assertNull(SLAgentCircuit.resetSkeletonTarget(
                effect(18, me, me, false)));
        ViewerEffect.Effect bad = effect(19, me, me, false);
        bad.TypeData = new byte[16];
        assertNull(SLAgentCircuit.resetSkeletonTarget(bad));
        assertNull(SLAgentCircuit.resetSkeletonTarget(null));
        // Null target means the source.
        assertEquals(me, SLAgentCircuit.resetSkeletonTarget(
                effect(19, me, new UUID(0L, 0L), false)));
    }

    @Test
    public void viewerEffectWireRoundtrip() throws Exception {
        UUID me = UUID.randomUUID();
        ViewerEffect msg = new ViewerEffect();
        msg.AgentData_Field.AgentID = me;
        msg.AgentData_Field.SessionID = UUID.randomUUID();
        msg.Effect_Fields.add(effect(19, me, me, true));
        ByteBuffer wire = ByteBuffer.allocate(msg.CalcPayloadSize());
        msg.PackPayload(wire);
        wire.flip();
        wire.position(2); // message-id bytes precede payload
        ViewerEffect back = new ViewerEffect();
        back.UnpackPayload(wire);
        assertEquals(1, back.Effect_Fields.size());
        ViewerEffect.Effect e = back.Effect_Fields.get(0);
        assertEquals(19, e.Type);
        assertEquals(me, SLAgentCircuit.resetSkeletonTarget(e));
        assertTrue(SLAgentCircuit.resetSkeletonAnimationsFlag(e));
    }

    @Test
    public void sourcePinning() throws Exception {
        String avatar = source("app/src/main/java/com/lumiyaviewer/"
                + "lumiya/render/avatar/DrawableAvatar.java");
        assertTrue(avatar.contains(
                "public final boolean resetSkeleton()"));
        assertTrue(avatar.contains(
                "shouldResetSkeleton(this.shapeParams != null)"));
        assertTrue(avatar.contains("updatedSkeleton.get()"));
        assertFalse(avatar.contains("isOwnAvatar"));

        String bone = source("app/src/main/java/com/lumiyaviewer/"
                + "lumiya/slproto/avatar/SLSkeletonBone.java");
        assertTrue(bone.contains("isAdmissibleOverride"));

        String mesh = source("app/src/main/java/com/lumiyaviewer/"
                + "lumiya/slproto/mesh/MeshData.java");
        assertTrue(mesh.contains(
                "SLSkeletonBone.isAdmissibleOverride"));

        String circuit = source("app/src/main/java/com/lumiyaviewer/"
                + "lumiya/slproto/SLAgentCircuit.java");
        assertTrue(circuit.contains("sendResetSkeletonEffect"));
        assertTrue(circuit.contains("HandleViewerEffect"));
        assertTrue(circuit.contains("HUD_EFFECT_RESET_SKELETON = 19"));

        String activity = source("app/src/main/java/com/lumiyaviewer/"
                + "lumiya/ui/render/WorldViewActivity.java");
        assertTrue(activity.contains("setupResetSkeletonButton()"));
        assertTrue(activity.contains("resetPickedSkeleton()"));
        assertTrue(activity.contains("sendResetSkeletonEffect(false)"));
        assertTrue(activity.contains(
                "Reset Skeleton: avatar not loaded"));
    }
}
