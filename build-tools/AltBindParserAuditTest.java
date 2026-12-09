import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;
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
 * ALTBIND PARSER AUDIT (2026-12-06) -- desk-audit rig proof for the
 * mesh parser's alternate-bind handling (altbind-parser-audit.md).
 *
 * Question: does Lumiya's parser drop an alternate-bind block that a
 * served mesh asset carries, so the fold is offered nothing (the
 * build-57 admit lines' off='-' for the floater linksets)?
 *
 * Method: synthetic served-format assets (production LLSD binary
 * serializer; header map with a NoGeometry submesh and a skin offset,
 * plus the zlib-compressed skin block -- the same fixture machinery
 * as LockScaleAdmissionTest) parsed through the production
 * MeshData(File) constructor and folded through the production
 * accumulator (MeshData.ApplyJointTranslations into a fresh
 * MeshJointTranslations -- exactly the readback the build-57
 * evt=admit probe prints as "off", the accumulator applied to the
 * mesh alone).
 *
 * The planted anchor value is the Phase 0 report's p* for the
 * floaters: mPelvis alt translation (0,0,0.130) in place of the
 * template bind (0,0,1.067).
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class AltBindParserAuditTest {

    private static final float EPS = 1e-5f;
    private static final UUID MESH = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");

    // A floater-shaped joint set: pelvis anchor plus spine/chest,
    // face and tail/hind extended joints of the kind the build-57
    // zero-admission meshes enumerate (mFaceJaw, mFaceTeethLower,
    // mTail1, mHindLimbsRoot named there).
    private static final String[] FLOATER_JOINTS = {
            "mPelvis", "mSpine1", "mSpine2", "mSpine3", "mSpine4",
            "mChest", "mNeck", "mHead", "mFaceRoot", "mFaceJaw",
            "mFaceTeethLower", "mTail1", "mTail2", "mGroin",
            "mHindLimbsRoot", "mHindLimb1Left", "mHindLimb1Right",
    };

    // ---------------- fixture machinery (as LockScaleAdmissionTest) ----------------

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
     * A skin block: identity bind shape, the given joint names,
     * inverse-bind matrices with the given translations (null =
     * identity per joint), and an optional alt-bind array whose
     * length may deliberately differ from the joint count.
     */
    private static Map<String, LLSDNode> skin(String[] joints, double[][] ibmTranslations,
                                              double[][] altTranslations) {
        Map<String, LLSDNode> skin = new LinkedHashMap<>();
        skin.put("bind_shape_matrix", doubles(1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1));
        skin.put("joint_names", strings(joints));
        double[][] ibm = ibmTranslations != null ? ibmTranslations : new double[joints.length][3];
        skin.put("inverse_bind_matrix", matrixArray(ibm));
        if (altTranslations != null) {
            skin.put("alt_inverse_bind_matrix", matrixArray(altTranslations));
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
        File f = File.createTempFile("meshfixture-altbind", ".bin");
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

    /** Parse one asset and fold it alone; returns the resolved offer map. */
    private static Map<SLSkeletonBoneID, float[]> offeredAlone(Map<String, LLSDNode> skin) throws Exception {
        MeshData md = new MeshData(writeMeshAsset(skin));
        md.setMeshId(MESH);
        MeshJointTranslations acc = new MeshJointTranslations();
        md.ApplyJointTranslations(acc);
        return acc.jointTranslations;
    }

    private static void printOffered(String label, Map<SLSkeletonBoneID, float[]> offered) {
        StringBuilder sb = new StringBuilder();
        sb.append("ALTBIND-AUDIT ").append(label).append(": offered ").append(offered.size()).append(" entries");
        for (Map.Entry<SLSkeletonBoneID, float[]> e : new TreeMap<>(offered).entrySet()) {
            float[] v = e.getValue();
            sb.append(String.format(" %s=(%.3f,%.3f,%.3f)", e.getKey(), v[0], v[1], v[2]));
        }
        System.out.println(sb);
    }

    private static void assertVec(String what, float[] v, float x, float y, float z) {
        assertNotNull(what + ": missing", v);
        assertEquals(what + " x", x, v[0], EPS);
        assertEquals(what + " y", y, v[1], EPS);
        assertEquals(what + " z", z, v[2], EPS);
    }

    /** Alt translations: pelvis planted at p*, every other joint its default + 5 cm in x. */
    private static double[][] floaterAlt() {
        double[][] alt = new double[FLOATER_JOINTS.length][3];
        for (int i = 0; i < FLOATER_JOINTS.length; i++) {
            SLSkeletonBoneID bone = SLSkeletonBoneID.bones.get(FLOATER_JOINTS[i]);
            assertNotNull("fixture joint name must resolve: " + FLOATER_JOINTS[i], bone);
            float[] def = boneDefault(bone);
            alt[i] = new double[]{def[0] + 0.05, def[1], def[2]};
        }
        alt[0] = new double[]{0.0, 0.0, 0.130}; // mPelvis planted at the Phase 0 p*
        return alt;
    }

    // ---------------- the proof ----------------

    @Test
    public void plantedPelvisAnchorIsOfferedVerbatim() throws Exception {
        Map<SLSkeletonBoneID, float[]> offered = offeredAlone(skin(FLOATER_JOINTS, null, floaterAlt()));
        printOffered("well-formed alt block, floater-shaped joint set", offered);
        assertEquals("every joint offered", FLOATER_JOINTS.length, offered.size());
        assertVec("mPelvis offered at planted p*", offered.get(SLSkeletonBoneID.mPelvis), 0f, 0f, 0.130f);
    }

    @Test
    public void deviantBindAssetStillOffersItsAltBlock() throws Exception {
        // Inverse binds planted so A(mPelvis) = (0,0,1.496) -- the
        // e4c30720-class deviant bind -- with the same alt block.
        double[][] ibm = new double[FLOATER_JOINTS.length][3];
        ibm[0] = new double[]{0.0, 0.0, -1.496};
        Map<SLSkeletonBoneID, float[]> offered = offeredAlone(skin(FLOATER_JOINTS, ibm, floaterAlt()));
        printOffered("deviant bind A(mPelvis)=1.496 + alt block", offered);
        assertVec("mPelvis offered at planted p*", offered.get(SLSkeletonBoneID.mPelvis), 0f, 0f, 0.130f);
    }

    @Test
    public void absentAltBlockOffersNothing() throws Exception {
        Map<SLSkeletonBoneID, float[]> offered = offeredAlone(skin(FLOATER_JOINTS, null, null));
        printOffered("no alt block (control)", offered);
        assertTrue("asset-side absence reproduces off='-'", offered.isEmpty());
    }

    @Test
    public void countMismatchDropsTheWholeBlock() throws Exception {
        double[][] alt = floaterAlt();
        double[][] shortAlt = new double[FLOATER_JOINTS.length - 1][3];
        System.arraycopy(alt, 0, shortAlt, 0, shortAlt.length);
        Map<SLSkeletonBoneID, float[]> offered = offeredAlone(skin(FLOATER_JOINTS, null, shortAlt));
        printOffered("alt count 16 != joint count 17", offered);
        assertTrue("count gate drops the block (Firestorm-identical)", offered.isEmpty());
    }

    @Test
    public void nameResolutionCensus() {
        String[] probe = {
                "mPelvis", "mHead", "mFaceJaw", "mFaceTeethLower", "mTail1",
                "mHindLimbsRoot", "mGroin", "mSpine1",
                "avatar_mPelvis", "avatar_mHead",
                "avatar_mSpine1", "avatar_mTail1", "avatar_mFaceJaw", "avatar_mGroin",
        };
        for (String name : probe) {
            System.out.println("ALTBIND-AUDIT name " + name + " -> "
                    + (SLSkeletonBoneID.bones.get(name) != null ? "resolves" : "UNRESOLVED"));
        }
        // The standard names the recorded floater meshes enumerate all resolve.
        for (int i = 0; i < 8; i++) {
            assertNotNull(probe[i], SLSkeletonBoneID.bones.get(probe[i]));
        }
    }
}
