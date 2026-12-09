import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.zip.Deflater;

import com.lumiyaviewer.lumiya.slproto.avatar.SLDefaultSkeleton;
import com.lumiyaviewer.lumiya.slproto.avatar.SLSkeletonBoneID;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDArray;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDBoolean;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDDouble;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDInt;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDMap;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDString;
import com.lumiyaviewer.lumiya.slproto.mesh.MeshData;
import com.lumiyaviewer.lumiya.slproto.mesh.MeshJointTranslations;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;

/**
 * BUILD 47 -- census fixes F1 (lock-scale), F3 (per-mesh admission
 * threshold) and F4 (pelvis fixup gate), proven at the parse and
 * accumulator level (census-vs-build46-audit.md).
 *
 * F1: the skin block's lock_scale_if_joint_position flag (key/format
 * verified against the Linden source in-tree, llmodel.cpp
 * LLMeshSkinInfo: boolean, absent == false) is parsed by MeshData,
 * carried through MeshJointTranslations under the mesh's UUID with
 * the reference's winner bookkeeping, and locks exactly the joints
 * the flagged mesh position-overrides.
 *
 * F3: a mesh's alt-bind translation is admitted only when THAT
 * mesh's translation clears LLJoint::aboveJointPosThreshold against
 * the bone default -- not merely when the resolved winner does. The
 * poisoning case is the point: a sub-threshold entry from the
 * greatest-UUID mesh must not shadow a legitimate override from a
 * lesser-UUID mesh (pre-47 it won provenance, then Correction 29's
 * bone-level check dropped it, and NO override applied at all).
 *
 * F4: the pelvis_offset fold is gated on Firestorm's alt-bind
 * admission (bindCnt > 0 && bindCnt == jointCnt); an offset on an
 * unadmitted mesh contributes nothing.
 *
 * Mesh fixtures are synthetic assets written with the production
 * LLSD binary serializer (header map with a NoGeometry submesh and
 * a skin offset, plus the zlib-compressed skin block) and parsed
 * back through the production MeshData(File) constructor.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class LockScaleAdmissionTest {

    private static final float EPS = 1e-5f;
    private static final UUID LO = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID HI = UUID.fromString("22222222-2222-2222-2222-222222222222");

    private static Map<SLSkeletonBoneID, float[]> one(SLSkeletonBoneID joint, float x, float y, float z) {
        Map<SLSkeletonBoneID, float[]> m = new EnumMap<>(SLSkeletonBoneID.class);
        m.put(joint, new float[]{x, y, z});
        return m;
    }

    private static void assertVec(String what, float[] v, float x, float y, float z) {
        assertNotNull(what + ": missing", v);
        assertEquals(what + " x", x, v[0], EPS);
        assertEquals(what + " y", y, v[1], EPS);
        assertEquals(what + " z", z, v[2], EPS);
    }

    // ---------------- F1: accumulator semantics ----------------

    @Test
    public void lockFollowsFlaggedMeshNotPositionWinner() {
        MeshJointTranslations acc = new MeshJointTranslations();
        // LO (lesser UUID) is flagged; HI wins the position contest.
        acc.addMeshOverrides(LO, one(SLSkeletonBoneID.mHead, 0.10f, 0f, 0f), 0f, true);
        acc.addMeshOverrides(HI, one(SLSkeletonBoneID.mHead, 0.20f, 0f, 0f), 0f, false);
        assertVec("position winner is HI", acc.jointTranslations.get(SLSkeletonBoneID.mHead), 0.20f, 0f, 0f);
        // The scale lock is its own override map (Firestorm adds the
        // scale override per flagged mesh, independently of which
        // mesh wins the position): the joint is locked while ANY
        // flagged mesh holds it.
        assertTrue("locked by the flagged mesh", acc.isScaleLocked(SLSkeletonBoneID.mHead));
        assertFalse("unrelated joint unlocked", acc.isScaleLocked(SLSkeletonBoneID.mNeck));

        // Removing the position winner does not unlock.
        acc.removeMeshOverrides(HI);
        assertVec("position falls back to LO", acc.jointTranslations.get(SLSkeletonBoneID.mHead), 0.10f, 0f, 0f);
        assertTrue("still locked", acc.isScaleLocked(SLSkeletonBoneID.mHead));

        // Removing the flagged mesh unlocks and restores.
        acc.removeMeshOverrides(LO);
        assertNull(acc.jointTranslations.get(SLSkeletonBoneID.mHead));
        assertFalse("unlocked after flagged mesh removed", acc.isScaleLocked(SLSkeletonBoneID.mHead));
    }

    @Test
    public void unflaggedMeshesNeverLock() {
        MeshJointTranslations acc = new MeshJointTranslations();
        acc.addMeshOverrides(LO, one(SLSkeletonBoneID.mHead, 0.10f, 0f, 0f), 0f, false);
        acc.addMeshOverrides(HI, one(SLSkeletonBoneID.mHead, 0.20f, 0f, 0f), 0f);
        assertFalse(acc.isScaleLocked(SLSkeletonBoneID.mHead));
    }

    @Test
    public void twoFlaggedMeshesLockUntilBothRemoved() {
        MeshJointTranslations acc = new MeshJointTranslations();
        acc.addMeshOverrides(LO, one(SLSkeletonBoneID.mTail1, 0.10f, 0f, 0f), 0f, true);
        acc.addMeshOverrides(HI, one(SLSkeletonBoneID.mTail1, 0.20f, 0f, 0f), 0f, true);
        assertTrue(acc.isScaleLocked(SLSkeletonBoneID.mTail1));
        acc.removeMeshOverrides(HI);
        assertTrue("one flagged holder remains", acc.isScaleLocked(SLSkeletonBoneID.mTail1));
        acc.removeMeshOverrides(LO);
        assertFalse(acc.isScaleLocked(SLSkeletonBoneID.mTail1));
    }

    // ---------------- synthetic mesh assets ----------------

    private static byte[] llsdBinary(LLSDNode node) throws Exception {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        DataOutputStream dos = new DataOutputStream(bos);
        node.toBinary(dos);
        dos.flush();
        return bos.toByteArray();
    }

    private static byte[] deflate(byte[] raw) {
        Deflater deflater = new Deflater();
        deflater.setInput(raw);
        deflater.finish();
        byte[] buf = new byte[raw.length + 1024];
        int n = deflater.deflate(buf);
        deflater.end();
        byte[] out = new byte[n];
        System.arraycopy(buf, 0, out, 0, n);
        return out;
    }

    private static LLSDNode matrix(double tx, double ty, double tz) {
        double[] m = {1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0, tx, ty, tz, 1};
        LLSDNode[] e = new LLSDNode[16];
        for (int i = 0; i < 16; i++) {
            e[i] = new LLSDDouble(m[i]);
        }
        return new LLSDArray(e);
    }

    private static LLSDNode matrixArray(double[][] translations) {
        LLSDNode[] e = new LLSDNode[translations.length];
        for (int i = 0; i < translations.length; i++) {
            e[i] = matrix(translations[i][0], translations[i][1], translations[i][2]);
        }
        return new LLSDArray(e);
    }

    private static LLSDNode doubles(double... values) {
        LLSDNode[] e = new LLSDNode[values.length];
        for (int i = 0; i < values.length; i++) {
            e[i] = new LLSDDouble(values[i]);
        }
        return new LLSDArray(e);
    }

    private static LLSDNode strings(String... values) {
        LLSDNode[] e = new LLSDNode[values.length];
        for (int i = 0; i < values.length; i++) {
            e[i] = new LLSDString(values[i]);
        }
        return new LLSDArray(e);
    }

    /**
     * A skin block: identity bind shape, the given joint names with
     * identity inverse-bind matrices, an optional alt-bind array
     * (its length may deliberately mismatch the joint count), an
     * optional pelvis offset and an optional lock-scale flag.
     */
    private static Map<String, LLSDNode> skin(String[] joints, double[][] altTranslations,
                                              Double pelvisOffset, Boolean lockScale) {
        Map<String, LLSDNode> skin = new LinkedHashMap<>();
        skin.put("bind_shape_matrix", doubles(1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1));
        skin.put("joint_names", strings(joints));
        double[][] identity = new double[joints.length][3];
        skin.put("inverse_bind_matrix", matrixArray(identity));
        if (altTranslations != null) {
            skin.put("alt_inverse_bind_matrix", matrixArray(altTranslations));
        }
        if (pelvisOffset != null) {
            skin.put("pelvis_offset", new LLSDDouble(pelvisOffset.doubleValue()));
        }
        if (lockScale != null) {
            skin.put("lock_scale_if_joint_position", new LLSDBoolean(lockScale.booleanValue()));
        }
        return skin;
    }

    private static File writeMeshAsset(Map<String, LLSDNode> skin) throws Exception {
        byte[] skinZ = deflate(llsdBinary(new LLSDMap(skin)));
        Map<String, LLSDNode> submesh = new LinkedHashMap<>();
        submesh.put("NoGeometry", new LLSDBoolean(true));
        Map<String, LLSDNode> skinRef = new LinkedHashMap<>();
        skinRef.put("offset", new LLSDInt(0));
        Map<String, LLSDNode> header = new LinkedHashMap<>();
        header.put("submeshes", new LLSDArray(new LLSDMap(submesh)));
        header.put("skin", new LLSDMap(skinRef));
        byte[] head = llsdBinary(new LLSDMap(header));
        File f = File.createTempFile("meshfixture47", ".bin");
        f.deleteOnExit();
        try (FileOutputStream out = new FileOutputStream(f)) {
            out.write(head);
            out.write(skinZ);
        }
        return f;
    }

    private static float[] boneDefault(SLSkeletonBoneID bone) {
        LLVector3 p = new SLDefaultSkeleton().getBones().get(bone).getBasePosition();
        return new float[]{p.getX(), p.getY(), p.getZ()};
    }

    // ---------------- F1: parse + end-to-end ----------------

    @Test
    public void lockScaleFlagParsesAndLocksThroughApply() throws Exception {
        float[] head = boneDefault(SLSkeletonBoneID.mHead);
        double[][] alt = {{head[0] + 0.05, head[1], head[2]}};
        MeshData flagged = new MeshData(writeMeshAsset(
                skin(new String[]{"mHead"}, alt, null, Boolean.TRUE)));
        assertTrue("flag parsed", flagged.isLockScaleIfJointPosition());
        flagged.setMeshId(LO);
        MeshJointTranslations acc = new MeshJointTranslations();
        flagged.ApplyJointTranslations(acc);
        assertVec("override admitted", acc.jointTranslations.get(SLSkeletonBoneID.mHead),
                head[0] + 0.05f, head[1], head[2]);
        assertTrue("joint locked end-to-end", acc.isScaleLocked(SLSkeletonBoneID.mHead));

        MeshData unflagged = new MeshData(writeMeshAsset(
                skin(new String[]{"mHead"}, alt, null, null)));
        assertFalse("absent key == false (Linden reader)", unflagged.isLockScaleIfJointPosition());
        unflagged.setMeshId(HI);
        MeshJointTranslations acc2 = new MeshJointTranslations();
        unflagged.ApplyJointTranslations(acc2);
        assertFalse("unflagged mesh does not lock", acc2.isScaleLocked(SLSkeletonBoneID.mHead));

        MeshData explicitFalse = new MeshData(writeMeshAsset(
                skin(new String[]{"mHead"}, alt, null, Boolean.FALSE)));
        assertFalse("explicit false parses false", explicitFalse.isLockScaleIfJointPosition());
    }

    // ---------------- F3: per-mesh admission ----------------

    @Test
    public void subThresholdEntryIsNotAdmitted() throws Exception {
        float[] head = boneDefault(SLSkeletonBoneID.mHead);
        // Alt translation restates the bone default exactly: below
        // the 0.1 mm threshold, so this mesh admits NOTHING.
        double[][] alt = {{head[0], head[1], head[2]}};
        MeshData md = new MeshData(writeMeshAsset(skin(new String[]{"mHead"}, alt, null, null)));
        md.setMeshId(LO);
        MeshJointTranslations acc = new MeshJointTranslations();
        md.ApplyJointTranslations(acc);
        assertNull("sub-threshold entry filtered at admission",
                acc.jointTranslations.get(SLSkeletonBoneID.mHead));
    }

    @Test
    public void admissionIsPerEntryNotPerMesh() throws Exception {
        float[] head = boneDefault(SLSkeletonBoneID.mHead);
        float[] neck = boneDefault(SLSkeletonBoneID.mNeck);
        double[][] alt = {
                {head[0], head[1], head[2]},              // sub-threshold: filtered
                {neck[0], neck[1] + 0.05, neck[2]},        // above threshold: admitted
        };
        MeshData md = new MeshData(writeMeshAsset(
                skin(new String[]{"mHead", "mNeck"}, alt, null, null)));
        md.setMeshId(LO);
        MeshJointTranslations acc = new MeshJointTranslations();
        md.ApplyJointTranslations(acc);
        assertNull(acc.jointTranslations.get(SLSkeletonBoneID.mHead));
        assertVec("above-threshold entry admitted", acc.jointTranslations.get(SLSkeletonBoneID.mNeck),
                neck[0], neck[1] + 0.05f, neck[2]);
    }

    @Test
    public void subThresholdEntryCannotPoisonTheWinner() throws Exception {
        float[] head = boneDefault(SLSkeletonBoneID.mHead);
        // HI (greatest UUID) restates the default; LO carries the
        // real override. Pre-47, HI's entry won provenance and was
        // then dropped by the bone-level threshold: NO override
        // applied. With per-mesh admission, LO's override wins.
        MeshData hi = new MeshData(writeMeshAsset(skin(new String[]{"mHead"},
                new double[][]{{head[0], head[1], head[2]}}, null, null)));
        hi.setMeshId(HI);
        MeshData lo = new MeshData(writeMeshAsset(skin(new String[]{"mHead"},
                new double[][]{{head[0] + 0.07, head[1], head[2]}}, null, null)));
        lo.setMeshId(LO);
        MeshJointTranslations acc = new MeshJointTranslations();
        hi.ApplyJointTranslations(acc);
        lo.ApplyJointTranslations(acc);
        assertVec("legitimate override survives", acc.jointTranslations.get(SLSkeletonBoneID.mHead),
                head[0] + 0.07f, head[1], head[2]);
    }

    // ---------------- F4: pelvis gate ----------------

    @Test
    public void pelvisFoldedOnlyWhenAltBindAdmitted() throws Exception {
        float[] head = boneDefault(SLSkeletonBoneID.mHead);
        double[][] altGood = {{head[0] + 0.05, head[1], head[2]}};

        // Control: admitted alt block -> fixup folds.
        MeshData admitted = new MeshData(writeMeshAsset(
                skin(new String[]{"mHead"}, altGood, Double.valueOf(0.25), null)));
        admitted.setMeshId(LO);
        MeshJointTranslations accA = new MeshJointTranslations();
        admitted.ApplyJointTranslations(accA);
        assertEquals("admitted mesh folds its fixup", 0.25f, accA.pelvisOffset, EPS);

        // Count mismatch (2 joints, 1 alt matrix): gate fails.
        MeshData mismatched = new MeshData(writeMeshAsset(
                skin(new String[]{"mHead", "mNeck"}, altGood, Double.valueOf(0.25), null)));
        mismatched.setMeshId(LO);
        MeshJointTranslations accB = new MeshJointTranslations();
        mismatched.ApplyJointTranslations(accB);
        assertEquals("count-mismatched mesh contributes no fixup", 0.0f, accB.pelvisOffset, EPS);

        // No alt block at all: gate fails.
        MeshData noAlt = new MeshData(writeMeshAsset(
                skin(new String[]{"mHead"}, null, Double.valueOf(0.25), null)));
        noAlt.setMeshId(LO);
        MeshJointTranslations accC = new MeshJointTranslations();
        noAlt.ApplyJointTranslations(accC);
        assertEquals("no alt block: no fixup", 0.0f, accC.pelvisOffset, EPS);

        // Empty alt block (bindCnt == 0): Firestorm's gate requires
        // bindCnt > 0, so this fails too.
        MeshData emptyAlt = new MeshData(writeMeshAsset(
                skin(new String[0], new double[0][], Double.valueOf(0.25), null)));
        emptyAlt.setMeshId(LO);
        MeshJointTranslations accD = new MeshJointTranslations();
        emptyAlt.ApplyJointTranslations(accD);
        assertEquals("empty alt block: no fixup", 0.0f, accD.pelvisOffset, EPS);
    }
}
