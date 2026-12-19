import com.lumiyaviewer.lumiya.render.avatar.AvatarSkeleton;
import com.lumiyaviewer.lumiya.slproto.avatar.SLSkeletonBoneID;
import com.lumiyaviewer.lumiya.slproto.mesh.MeshData;
import com.lumiyaviewer.lumiya.slproto.mesh.MeshJointTranslations;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

/* BUILD 9.70 seams: gated attachment-point palette
 * override (Holly Solarian ears/brows). Attachment IBMs
 * authored at anatomical positions with identity basis
 * were skinned from the avatar_lad.xml default offsets
 * because Phoenix had no attachment-point override and
 * dropped alt-bind entries for slots >= 159. The fix
 * derives a per-slot local override from the IBM
 * (alt-bind entry wins when admitted), folds it with
 * greatest-mesh-UUID provenance, and applies it to the
 * jointWorldMatrix palette slot ONLY -- the rigid
 * getAttachmentMatrix path is unchanged. Standard
 * LAD-form rigs derive nothing and stay bit-identical. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class Build970SeamsTest {

    // Holly diag2 exact values (session B).
    private static final float HEAD_DIAG = 1.08108f;
    private static final float BIND_SCALE = 1.0f / HEAD_DIAG;
    private static final int MHEAD = SLSkeletonBoneID.mHead.ordinal();
    private static final int MOUTH = 169;
    private static final int LEFT_EAR = 171;
    private static final int RIGHT_EAR = 172;
    private static final int NOSE = 175;

    private static float[] ibm(float diag, float tx, float ty, float tz) {
        float[] m = new float[16];
        m[0] = diag; m[5] = diag; m[10] = diag; m[15] = 1f;
        m[12] = tx; m[13] = ty; m[14] = tz;
        return m;
    }

    private static float[] headIbm() {
        return ibm(HEAD_DIAG, 0.026789f, 0f, -1.819140f);
    }

    private static float[] concat(float[]... mats) {
        float[] out = new float[mats.length * 16];
        for (int i = 0; i < mats.length; i++) {
            System.arraycopy(mats[i], 0, out, i * 16, 16);
        }
        return out;
    }

    private static int[] hollyJoints() {
        return new int[]{MHEAD, MOUTH, LEFT_EAR, RIGHT_EAR, NOSE};
    }

    private static float[] hollyIbms() {
        return concat(headIbm(),
                ibm(1f, -0.102112f, 0f, -1.673230f),
                ibm(1f, 0.010905f, -0.043000f, -1.793000f),
                ibm(1f, 0.011000f, 0.043000f, -1.793000f),
                ibm(1f, -0.130961f, 0f, -1.703030f));
    }

    private static void assertLocal(float[] ov, float x, float y,
            float z, float divisor) {
        assertNotNull(ov);
        assertEquals(4, ov.length);
        assertEquals(x, ov[0], 2e-5f);
        assertEquals(y, ov[1], 2e-5f);
        assertEquals(z, ov[2], 2e-5f);
        assertEquals(divisor, ov[3], 2e-5f);
    }

    @Test
    public void hollyExactDerivation() {
        Map<Integer, float[]> ov = MeshData.deriveAttachmentOverrides(
                hollyJoints(), hollyIbms(), null);
        assertEquals(4, ov.size());
        // Authored locals from the diag2 analysis table;
        // basisDivisor = bindScale * diag = 0.925001.
        assertLocal(ov.get(MOUTH), 0.137180f, 0f, -0.010245f, BIND_SCALE);
        assertLocal(ov.get(LEFT_EAR), 0.015000f, 0.046486f, 0.119236f,
                BIND_SCALE);
        assertLocal(ov.get(RIGHT_EAR), 0.014897f, -0.046486f, 0.119236f,
                BIND_SCALE);
        assertLocal(ov.get(NOSE), 0.168368f, 0f, 0.021972f, BIND_SCALE);
        // No bone slot ever derives.
        assertFalse(ov.containsKey(MHEAD));
    }

    @Test
    public void standardLadIbmNoOverride() {
        // Firestorm-bind form: diag = parent diag, authored
        // position = parentBind + lad * bindScale, so the
        // derived local IS the LAD offset (diff ~ 0).
        float pbx = -0.026789f / HEAD_DIAG;
        float pbz = 1.819140f / HEAD_DIAG;
        float[] ear = ibm(HEAD_DIAG,
                -HEAD_DIAG * (pbx + 0.015f * BIND_SCALE),
                -HEAD_DIAG * (0.08f * BIND_SCALE),
                -HEAD_DIAG * (pbz + 0.017f * BIND_SCALE));
        float[] mouth = ibm(HEAD_DIAG,
                -HEAD_DIAG * (pbx + 0.12f * BIND_SCALE), 0f,
                -HEAD_DIAG * (pbz + 0.001f * BIND_SCALE));
        Map<Integer, float[]> ov = MeshData.deriveAttachmentOverrides(
                new int[]{MHEAD, LEFT_EAR, MOUTH},
                concat(headIbm(), ear, mouth), null);
        assertTrue("standard rig derives nothing: " + ov.keySet(),
                ov.isEmpty());
        // Sub-threshold deviation (5 mm) also derives nothing.
        float[] nearEar = ibm(1f, 0.010905f, -0.074f, -1.698431f - 0.005f);
        Map<Integer, float[]> ov2 = MeshData.deriveAttachmentOverrides(
                new int[]{MHEAD, LEFT_EAR},
                concat(headIbm(), nearEar), null);
        assertTrue(ov2.isEmpty());
    }

    @Test
    public void altWinsOverIbmDerived() {
        // Admitted alt block: ear alt translation is the
        // authored LOCAL position; mouth alt restates the
        // LAD offset (sub-threshold, must not block the
        // IBM-derived mouth override).
        float[] alt = concat(
                ibm(1f, 0f, 0f, 0f),
                ibm(1f, 0.12f, 0f, 0.001f),
                ibm(1f, 0.02f, 0.05f, 0.10f),
                ibm(1f, 0.015f, -0.08f, 0.017f),
                ibm(1f, 0.1f, 0f, 0.05f));
        Map<Integer, float[]> ov = MeshData.deriveAttachmentOverrides(
                hollyJoints(), hollyIbms(), alt);
        assertEquals(4, ov.size());
        float[] ear = ov.get(LEFT_EAR);
        assertNotNull(ear);
        assertEquals(0.02f, ear[0], 1e-6f);
        assertEquals(0.05f, ear[1], 1e-6f);
        assertEquals(0.10f, ear[2], 1e-6f);
        assertTrue("alt basis divisor <= 0 means basis norm 1",
                ear[3] <= 0f);
        // Mouth/nose/right-ear still IBM-derived.
        assertLocal(ov.get(MOUTH), 0.137180f, 0f, -0.010245f, BIND_SCALE);
        assertLocal(ov.get(NOSE), 0.168368f, 0f, 0.021972f, BIND_SCALE);
        assertLocal(ov.get(RIGHT_EAR), 0.014897f, -0.046486f, 0.119236f,
                BIND_SCALE);
    }

    @Test
    public void winnerContentionAndRemoveFallback() {
        MeshJointTranslations fold = new MeshJointTranslations();
        UUID small = new UUID(0L, 1L);
        UUID great = new UUID(-1L, -1L);
        Map<Integer, float[]> a = new HashMap<>();
        a.put(LEFT_EAR, new float[]{0.01f, 0.04f, 0.11f, BIND_SCALE});
        Map<Integer, float[]> b = new HashMap<>();
        b.put(LEFT_EAR, new float[]{0.02f, 0.05f, 0.12f, BIND_SCALE});
        // Greatest UUID wins regardless of add order.
        fold.addMeshOverrides(great, null, 0f, false, b);
        fold.addMeshOverrides(small, null, 0f, false, a);
        assertSame(b.get(LEFT_EAR), fold.attachmentOverrides.get(LEFT_EAR));
        // Removal falls back to the remaining mesh, then to
        // the un-overridden state.
        fold.removeMeshOverrides(great);
        assertSame(a.get(LEFT_EAR), fold.attachmentOverrides.get(LEFT_EAR));
        fold.removeMeshOverrides(small);
        assertTrue(fold.attachmentOverrides.isEmpty());
        // CAV safety: the control-avatar strip also clears
        // attachment overrides (pelvis-animesh fence).
        fold.addMeshOverrides(small, null, 0f, false, a);
        assertFalse(fold.attachmentOverrides.isEmpty());
        fold.removeCollisionVolumeOverrides();
        assertTrue(fold.attachmentOverrides.isEmpty());
        fold.removeMeshOverrides(small);
        assertTrue(fold.attachmentOverrides.isEmpty());
    }

    private static float[] mul(float[] a, float[] b) {
        float[] out = new float[16];
        for (int c = 0; c < 4; c++) {
            for (int r = 0; r < 4; r++) {
                float s = 0f;
                for (int k = 0; k < 4; k++) {
                    s += a[k * 4 + r] * b[c * 4 + k];
                }
                out[c * 4 + r] = s;
            }
        }
        return out;
    }

    private static float[] xform(float[] m, float x, float y, float z) {
        return new float[]{
            m[0] * x + m[4] * y + m[8] * z + m[12],
            m[1] * x + m[5] * y + m[9] * z + m[13],
            m[2] * x + m[6] * y + m[10] * z + m[14]};
    }

    private static float basisNorm(float[] m, int col) {
        float x = m[col * 4], y = m[col * 4 + 1], z = m[col * 4 + 2];
        return (float) Math.sqrt(x * x + y * y + z * z);
    }

    @Test
    public void paletteIdentityAtBindAndRigidAtShapeScale() {
        Map<Integer, float[]> ov = MeshData.deriveAttachmentOverrides(
                hollyJoints(), hollyIbms(), null);
        float[] earOv = ov.get(LEFT_EAR);
        float[] earIbm = ibm(1f, 0.010905f, -0.043f, -1.793f);
        float[] authored = {-0.010905f, 0.043f, 1.793f};
        float[] rotInv = ibm(1f, 0f, 0f, 0f);

        // Identity at bind: parent at its bind position,
        // parent scale = bind scale, no rotation. The
        // skinning product palette*IBM must be identity.
        float pbx = -0.026789f / HEAD_DIAG;
        float pbz = 1.819140f / HEAD_DIAG;
        float[] boneGlobal = ibm(1f, pbx, 0f, pbz);
        float[] palette = new float[16];
        AvatarSkeleton.buildAttachmentPaletteMatrix(boneGlobal,
                BIND_SCALE, BIND_SCALE, BIND_SCALE, rotInv, earOv, palette);
        float[] product = mul(palette, earIbm);
        float[] ident = ibm(1f, 0f, 0f, 0f);
        for (int i = 0; i < 16; i++) {
            assertEquals("identity-at-bind [" + i + "]",
                    ident[i], product[i], 2e-5f);
        }

        // Rigid with the head at parentScale 1.014902
        // (session-B shape), head rotated 30 deg about Z:
        // the ear-weighted authored vertex must land where
        // the mHead-weighted product puts it, and the
        // product basis norms must match the head's.
        float scale = 1.014902f;
        double th = Math.toRadians(30.0);
        float[] headGlobal = new float[16];
        headGlobal[0] = (float) Math.cos(th);
        headGlobal[1] = (float) Math.sin(th);
        headGlobal[4] = -(float) Math.sin(th);
        headGlobal[5] = (float) Math.cos(th);
        headGlobal[10] = 1f; headGlobal[15] = 1f;
        headGlobal[12] = 0.1f; headGlobal[13] = -0.2f;
        headGlobal[14] = 1.7f;
        AvatarSkeleton.buildAttachmentPaletteMatrix(headGlobal,
                scale, scale, scale, rotInv, earOv, palette);
        // Palette basis norm = parentScale / basisDivisor.
        assertEquals(scale / BIND_SCALE, basisNorm(palette, 0), 1e-5f);
        assertEquals(scale / BIND_SCALE, basisNorm(palette, 1), 1e-5f);
        assertEquals(scale / BIND_SCALE, basisNorm(palette, 2), 1e-5f);
        float[] earProduct = mul(palette, earIbm);
        // mHead jointWorld = scaleM(global, scale) (basis
        // R*scale, translation unchanged), times head IBM.
        float[] headWorld = headGlobal.clone();
        for (int c = 0; c < 3; c++) {
            for (int r = 0; r < 3; r++) {
                headWorld[c * 4 + r] *= scale;
            }
        }
        float[] headProduct = mul(headWorld, headIbm());
        float[] earPt = xform(earProduct,
                authored[0], authored[1], authored[2]);
        float[] headPt = xform(headProduct,
                authored[0], authored[1], authored[2]);
        for (int i = 0; i < 3; i++) {
            assertEquals("rigid vertex [" + i + "]",
                    headPt[i], earPt[i], 2e-5f);
        }
        for (int c = 0; c < 3; c++) {
            assertEquals("product basis [" + c + "]",
                    basisNorm(headProduct, c),
                    basisNorm(earProduct, c), 1e-5f);
        }
        // scaleM post-multiplies: palette translation is
        // boneTrans + R*(local*scale), unscaled by f.
        float[] expectTrans = xform(headGlobal,
                earOv[0] * scale, earOv[1] * scale, earOv[2] * scale);
        assertEquals(expectTrans[0], palette[12], 1e-6f);
        assertEquals(expectTrans[1], palette[13], 1e-6f);
        assertEquals(expectTrans[2], palette[14], 1e-6f);
    }

    @Test
    public void rigidAttachMatrixUnchangedPaletteOnlyScope()
            throws Exception {
        // Palette-only scope decision: the rigid
        // getAttachmentMatrix path must not move. Full
        // AvatarSkeleton construction is asset-dependent
        // in this rig (AnimeshControlAvatarTest is one of
        // the four known asset failures for exactly that
        // reason), so this pins the scope two ways:
        // (1) the palette helper with an alt override
        //     restating the LAD local and basis norm 1
        //     reproduces the rigid formula
        //     translate(boneGlobal, lad*scale)*rotInv
        //     exactly -- the override changes only the
        //     local position and basis factor it is fed;
        // (2) source pinning: updateAttachmentMatrix
        //     computes attachmentPoint.matrix (the rigid
        //     matrix getAttachmentMatrix returns) before
        //     and independently of the override branch,
        //     the override writes only the
        //     jointWorldMatrix slot, and the no-override
        //     branch copies the rigid matrix verbatim.
        float[] boneGlobal = ibm(1f, 0.1f, -0.2f, 1.7f);
        float[] rotInv = ibm(1f, 0f, 0f, 0f);
        float scale = 1.014902f;
        float[] ladLocal = {0.015f, 0.08f, 0.017f, 0f};
        float[] palette = new float[16];
        AvatarSkeleton.buildAttachmentPaletteMatrix(boneGlobal,
                scale, scale, scale, rotInv, ladLocal, palette);
        float[] rigid = ibm(1f,
                0.1f + 0.015f * scale, -0.2f + 0.08f * scale,
                1.7f + 0.017f * scale);
        for (int i = 0; i < 16; i++) {
            assertEquals("rigid formula [" + i + "]",
                    rigid[i], palette[i], 1e-6f);
        }
        String skel = source("app/src/main/java/com/lumiyaviewer/"
                + "lumiya/render/avatar/AvatarSkeleton.java");
        int rigidWrite = skel.indexOf(
                "Matrix.multiplyMM(attachmentPoint.getMatrix()");
        int overrideRead = skel.indexOf("attachmentOverrides");
        assertTrue(rigidWrite >= 0 && overrideRead > rigidWrite);
        assertTrue(skel.contains(
                "System.arraycopy(palette, 0, getJointWorldMatrix()"));
        assertTrue(skel.contains(
                "System.arraycopy(attachmentPoint.getMatrix(), 0, "
                        + "getJointWorldMatrix()"));
        // getAttachmentMatrix still returns the rigid
        // matrix, never the palette slot.
        assertTrue(skel.contains("return attachmentPoint.getMatrix();"));
    }

    @Test
    public void unweightedListedSlotStillDerives() {
        // Derivation is mesh-level from the joint list; a
        // listed-but-unweighted slot (diag mesh#1 pattern)
        // derives exactly like a weighted one. No weight
        // data is consulted anywhere in the derivation.
        Map<Integer, float[]> ov = MeshData.deriveAttachmentOverrides(
                new int[]{MHEAD, LEFT_EAR},
                concat(headIbm(),
                        ibm(1f, 0.010905f, -0.043f, -1.793f)), null);
        assertEquals(1, ov.size());
        assertLocal(ov.get(LEFT_EAR), 0.015f, 0.046486f, 0.119236f,
                BIND_SCALE);
        // Parent bone absent from the mesh: no derivation
        // (no bind frame to measure against).
        Map<Integer, float[]> noParent =
                MeshData.deriveAttachmentOverrides(
                        new int[]{LEFT_EAR},
                        ibm(1f, 0.010905f, -0.043f, -1.793f), null);
        assertTrue(noParent.isEmpty());
        // HUD/Avatar-Center slot 158 is below the gate.
        Map<Integer, float[]> hud = MeshData.deriveAttachmentOverrides(
                new int[]{MHEAD, 158},
                concat(headIbm(), ibm(1f, 0f, 0f, -1f)), null);
        assertTrue(hud.isEmpty());
    }

    @Test
    public void nonUniformOrRotatedIbmRejected() {
        float[] ear = ibm(1f, 0.010905f, -0.043f, -1.793f);
        // Non-uniform attachment diag.
        float[] nonUniform = ear.clone();
        nonUniform[5] = 1.2f;
        assertTrue(MeshData.deriveAttachmentOverrides(
                new int[]{MHEAD, LEFT_EAR},
                concat(headIbm(), nonUniform), null).isEmpty());
        // Rotated attachment IBM (off-diagonal).
        float[] rotated = ear.clone();
        rotated[1] = 0.5f; rotated[4] = -0.5f;
        rotated[0] = 0.866f; rotated[5] = 0.866f;
        assertTrue(MeshData.deriveAttachmentOverrides(
                new int[]{MHEAD, LEFT_EAR},
                concat(headIbm(), rotated), null).isEmpty());
        // Negative diag.
        assertTrue(MeshData.deriveAttachmentOverrides(
                new int[]{MHEAD, LEFT_EAR},
                concat(headIbm(),
                        ibm(-1f, -0.010905f, 0.043f, 1.793f)),
                null).isEmpty());
        // Non-uniform parent IBM: whole mesh derives nothing.
        float[] badHead = headIbm();
        badHead[5] = 1.3f;
        assertTrue(MeshData.deriveAttachmentOverrides(
                new int[]{MHEAD, LEFT_EAR},
                concat(badHead, ear), null).isEmpty());
    }

    @Test
    public void largeLocalRejected() {
        // Authored 0.5 m above the head: |local| >= 0.35.
        float[] far = ibm(1f, 0.010905f, -0.043f, -(1.793f + 0.5f));
        assertTrue(MeshData.deriveAttachmentOverrides(
                new int[]{MHEAD, LEFT_EAR},
                concat(headIbm(), far), null).isEmpty());
        // Alt local beyond the sanity bound is rejected too
        // (and the IBM-derived value then stands).
        float[] alt = concat(ibm(1f, 0f, 0f, 0f),
                ibm(1f, 0f, 0f, 0.9f));
        Map<Integer, float[]> ov = MeshData.deriveAttachmentOverrides(
                new int[]{MHEAD, LEFT_EAR},
                concat(headIbm(),
                        ibm(1f, 0.010905f, -0.043f, -1.793f)), alt);
        assertLocal(ov.get(LEFT_EAR), 0.015f, 0.046486f, 0.119236f,
                BIND_SCALE);
    }

    @Test
    public void basisGateNonUniformParentAndAlt() {
        float[] boneGlobal = ibm(1f, 0f, 0f, 1.7f);
        float[] rotInv = ibm(1f, 0f, 0f, 0f);
        float[] palette = new float[16];
        // Non-uniform parent scale: basis factor gated to 1,
        // translation still per-axis.
        float[] ov = {0.015f, 0.046486f, 0.119236f, BIND_SCALE};
        AvatarSkeleton.buildAttachmentPaletteMatrix(boneGlobal,
                1.0f, 1.2f, 1.0f, rotInv, ov, palette);
        assertEquals(1f, basisNorm(palette, 0), 1e-6f);
        assertEquals(0.046486f * 1.2f, palette[13], 1e-6f);
        // Alt override (divisor <= 0): basis norm 1 at any
        // uniform parent scale.
        float[] altOv = {0.02f, 0.05f, 0.10f, 0f};
        AvatarSkeleton.buildAttachmentPaletteMatrix(boneGlobal,
                1.014902f, 1.014902f, 1.014902f, rotInv, altOv, palette);
        assertEquals(1f, basisNorm(palette, 0), 1e-6f);
        assertEquals(0.10f * 1.014902f, palette[14] - 1.7f, 1e-6f);
    }

    private static String source(String rel) throws Exception {
        File f = new File("../" + rel);
        if (!f.exists()) {
            f = new File(rel);
        }
        return new String(Files.readAllBytes(f.toPath()),
                StandardCharsets.UTF_8);
    }

    @Test
    public void sourcePinning() throws Exception {
        String mesh = source("app/src/main/java/com/lumiyaviewer/"
                + "lumiya/slproto/mesh/MeshData.java");
        // Parse derives and ApplyJointTranslations passes
        // the attachment overrides into the fold.
        assertTrue(mesh.contains("deriveAttachmentOverrides("));
        assertTrue(mesh.contains("this.attachmentOverrides"));
        String skel = source("app/src/main/java/com/lumiyaviewer/"
                + "lumiya/render/avatar/AvatarSkeleton.java");
        assertTrue(skel.contains("buildAttachmentPaletteMatrix("));
        assertTrue(skel.contains("attachmentOverrides"));
        // Wearer fold must NOT strip (only the CAV fold
        // calls removeCollisionVolumeOverrides).
        String avatar = source("app/src/main/java/com/lumiyaviewer/"
                + "lumiya/render/avatar/DrawableAvatar.java");
        assertFalse(avatar.contains("removeCollisionVolumeOverrides"));
    }
}
