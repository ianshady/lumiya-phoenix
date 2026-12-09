import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.opengl.Matrix;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.lumiyaviewer.lumiya.render.DrawableStore;
import com.lumiyaviewer.lumiya.render.RenderContext;
import com.lumiyaviewer.lumiya.render.animesh.ControlAvatar;
import com.lumiyaviewer.lumiya.render.animesh.ControlAvatars;
import com.lumiyaviewer.lumiya.render.avatar.AnimationSkeletonData;
import com.lumiyaviewer.lumiya.render.avatar.AvatarSkeleton;
import com.lumiyaviewer.lumiya.render.avatar.DrawableAvatar;
import com.lumiyaviewer.lumiya.render.avatar.DrawableAvatarStub;
import com.lumiyaviewer.lumiya.render.spatial.SpatialIndex;
import com.lumiyaviewer.lumiya.render.spatial.SpatialObjectIndex;
import com.lumiyaviewer.lumiya.slproto.avatar.SLAttachmentPoint;
import com.lumiyaviewer.lumiya.slproto.avatar.SLSkeletonBone;
import com.lumiyaviewer.lumiya.slproto.avatar.SLSkeletonBoneID;
import com.lumiyaviewer.lumiya.slproto.mesh.MeshJointTranslations;
import com.lumiyaviewer.lumiya.slproto.mesh.MeshRiggingData;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectAvatarInfo;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectInfo;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectPrimInfo;
import com.lumiyaviewer.lumiya.slproto.prims.PrimDrawParams;
import com.lumiyaviewer.lumiya.slproto.prims.PrimVolumeParams;
import com.lumiyaviewer.lumiya.slproto.textures.MutableSLTextureEntryFace;
import com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntry;
import com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntryFace;
import com.lumiyaviewer.lumiya.slproto.types.LLQuaternion;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;

import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.util.EnumMap;
import java.util.Map;
import java.util.UUID;

/**
 * PORT PHASE 0 -- dual-algebra fixtures for the Firestorm fitting
 * port (firestorm-fitting-port-study.md SS4.2). RIG ONLY: no
 * production code is touched by this suite; the ported algebra is
 * implemented here as a reference, and the current algebra is taken
 * from production wherever production exposes it
 * (ControlAvatar.composeModelMatrix, AvatarSkeleton joint worlds,
 * MeshRiggingData.UpdateRiggedMatrices for the GL20 assembly).
 *
 * The two algebras, at the GEOM definition (the true consumed
 * product, build58-notes.md SS1):
 *
 *   current:  world = model . [JW(j) . invBind(j)] . bindShape . v
 *             model = hostWorld . pelvisTranslate . attachMatrix
 *                     . rootLocal . scaleFixup
 *   ported:   world = rootWorld . [JW(j) . invBind(j)] . bindShape . v
 *             rootWorld = attachWorld . rootLocal  (state, written
 *             into the CAV root joint; model = identity), where
 *             attachWorld is the attachment point's region-space
 *             world -- in Lumiya's quantities, hostWorld .
 *             pelvisTranslate . attachMatrix.
 *
 * Representative vertices are bind-space points of a member mesh:
 * the anchor joint's own bind position A(j) (a vertex authored at
 * the joint origin, weight 1 on j) and, where stated, A(j) + delta
 * for a constructed authored offset delta. invBind(j) is the
 * translation inverse of A(j) (Linden bind rotations are zero --
 * skeleton-diff-audit.md), bindShape is identity throughout (no
 * captured bind-shape translation exists in the record;
 * BindHeldProbeTest planted identity too).
 *
 * Provenance discipline: every fixture input is CAPTURED (named
 * report/log), DERIVED (arithmetic on captured values, shown), or
 * CONSTRUCTED (built for the rig instance, marked). Assertions
 * bind the two algebras to each other and the current algebra to
 * production / captured landings; they do not assert that a
 * constructed rig instance reproduces a device scene.
 *
 * Shape-rig gate: real AvatarSkeleton construction from the
 * avatar asset set, like PlacementTest.
 *
 * PHASE 1 ADDENDUM (build 60): production now implements the
 * ported root state and the keep-last fallback replacement, so
 * fixture 5 asserts PRODUCTION's new behaviour (the Phase 0
 * prediction: host-failure displacement 113.64 m -> 0 m), and
 * fixture 6 pins the HUD-worn case to its Phase 0 record
 * (unchanged -- its transform source is Phase 3). The other
 * fixtures are Phase 1's no-move controls: their landings must
 * equal the Phase 0 numbers exactly, because Phase 1 changes no
 * algebra for a resolvable host.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, manifest = Config.NONE)
public class PortPhase0Test {

    @After
    public void tearDown() {
        ControlAvatars.clearAll();
    }

    // ---------------- fixture machinery (mirrors PlacementTest) ----------------

    static sun.misc.Unsafe unsafe() throws Exception {
        Field f = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
        f.setAccessible(true);
        return (sun.misc.Unsafe) f.get(null);
    }

    static void setField(Object target, Class<?> cls, String name, Object value) throws Exception {
        Field f = cls.getDeclaredField(name);
        f.setAccessible(true);
        f.set(target, value);
    }

    static SLTextureEntry textureEntry() {
        MutableSLTextureEntryFace m = new MutableSLTextureEntryFace(-1);
        m.setRGBA(0);
        m.setTextureID(UUID.randomUUID());
        m.setRepeatU(1.0f);
        m.setRepeatV(1.0f);
        SLTextureEntryFace f = SLTextureEntryFace.create(m);
        SLTextureEntryFace[] faces = new SLTextureEntryFace[32];
        for (int i = 0; i < 8; i++) {
            faces[i] = f;
        }
        return SLTextureEntry.create(f, faces);
    }

    static void setParams(SLObjectInfo obj, PrimVolumeParams volume) throws Exception {
        Field f = SLObjectInfo.class.getDeclaredField("primDrawParams");
        f.setAccessible(true);
        f.set(obj, new PrimDrawParams(volume, textureEntry()));
        Field af = SLObjectInfo.class.getDeclaredField("animatedObjectFlag");
        af.setAccessible(true);
        af.setBoolean(obj, volume != null
                && (volume.ExtendedMeshFlags & PrimVolumeParams.EXTENDED_MESH_ANIMATED_FLAG) != 0);
    }

    static SLObjectPrimInfo flaggedPrim(int localID, int flags) throws Exception {
        SLObjectPrimInfo obj = new SLObjectPrimInfo();
        Field uuidField = SLObjectInfo.class.getDeclaredField("uuid");
        uuidField.setAccessible(true);
        uuidField.set(obj, UUID.randomUUID());
        obj.setLocalID(localID);
        PrimVolumeParams v = new PrimVolumeParams();
        v.ExtendedMeshFlags = flags;
        setParams(obj, v);
        return obj;
    }

    static SLObjectAvatarInfo avatarFixture(int localID) throws Exception {
        UUID avatarUUID = UUID.randomUUID();
        SLObjectAvatarInfo avatar = new SLObjectAvatarInfo(avatarUUID, UUID.randomUUID(), false);
        Field uuidField = SLObjectInfo.class.getDeclaredField("uuid");
        uuidField.setAccessible(true);
        uuidField.set(avatar, avatarUUID);
        avatar.setLocalID(localID);
        return avatar;
    }

    static LLQuaternion quat(float angle, float x, float y, float z) {
        LLQuaternion q = new LLQuaternion();
        q.setQuat(angle, new LLVector3(x, y, z));
        return q;
    }

    static void setRotation(SLObjectInfo obj, LLQuaternion rot) throws Exception {
        Field f = SLObjectInfo.class.getDeclaredField("rotation");
        f.setAccessible(true);
        f.set(obj, rot);
    }

    static DrawableAvatar hostDrawable(SLObjectAvatarInfo avatar, AvatarSkeleton skeleton)
            throws Exception {
        sun.misc.Unsafe u = unsafe();
        DrawableAvatar host = (DrawableAvatar) u.allocateInstance(DrawableAvatar.class);
        setField(host, DrawableAvatarStub.class, "avatarObject", avatar);
        setField(host, DrawableAvatar.class, "skeleton", skeleton);
        return host;
    }

    static Object installHostIndex(SLObjectAvatarInfo[] avatars, DrawableAvatar[] hosts)
            throws Exception {
        sun.misc.Unsafe u = unsafe();
        LoadingCache<SLObjectAvatarInfo, DrawableAvatar> cache = CacheBuilder.newBuilder()
                .build(new CacheLoader<SLObjectAvatarInfo, DrawableAvatar>() {
                    @Override
                    public DrawableAvatar load(SLObjectAvatarInfo key) {
                        throw new UnsupportedOperationException("fixture cache");
                    }
                });
        for (int i = 0; i < avatars.length; i++) {
            cache.put(avatars[i], hosts[i]);
        }
        DrawableStore store = (DrawableStore) u.allocateInstance(DrawableStore.class);
        setField(store, DrawableStore.class, "drawableAvatarCache", cache);
        SpatialObjectIndex index = (SpatialObjectIndex) u.allocateInstance(SpatialObjectIndex.class);
        setField(index, SpatialObjectIndex.class, "drawableStore", store);
        Object holder = new Object();
        SpatialIndex.INSTANCE.getInstance().EnableObjectIndex(index, holder);
        return holder;
    }

    // ---------------- matrix helpers ----------------

    static float[] mul(float[] a, float[] b) {
        float[] o = new float[16];
        Matrix.multiplyMM(o, 0, a, 0, b, 0);
        return o;
    }

    static float[] ident() {
        float[] m = new float[16];
        Matrix.setIdentityM(m, 0);
        return m;
    }

    static float[] trans(float x, float y, float z) {
        float[] m = ident();
        m[12] = x;
        m[13] = y;
        m[14] = z;
        return m;
    }

    static float[] scaleM(float s) {
        float[] m = ident();
        m[0] = s;
        m[5] = s;
        m[10] = s;
        return m;
    }

    /** invBind for a bind global A with identity bind rotation. */
    static float[] invBindOf(float[] a) {
        return trans(-a[0], -a[1], -a[2]);
    }

    static float[] applyM(float[] m, float[] v) {
        return new float[]{
                m[0] * v[0] + m[4] * v[1] + m[8] * v[2] + m[12],
                m[1] * v[0] + m[5] * v[1] + m[9] * v[2] + m[13],
                m[2] * v[0] + m[6] * v[1] + m[10] * v[2] + m[14]};
    }

    static float[] jointSlice(float[] jw, SLSkeletonBoneID bone) {
        float[] out = new float[16];
        System.arraycopy(jw, bone.ordinal() * 16, out, 0, 16);
        return out;
    }

    static float[] jointT(float[] jw, SLSkeletonBoneID bone) {
        int base = bone.ordinal() * 16;
        return new float[]{jw[base + 12], jw[base + 13], jw[base + 14]};
    }

    /** GEOM landing: frame . JW(j) . invBind(j) . bindShape . v. */
    static float[] geom(float[] frame, float[] jw, SLSkeletonBoneID bone,
                        float[] invBind, float[] bindShape, float[] v) {
        float[] t = mul(jointSlice(jw, bone), invBind);
        if (bindShape != null) {
            t = mul(t, bindShape);
        }
        return applyM(frame, applyM(t, v));
    }

    static float distance(float[] a, float[] b) {
        float dx = a[0] - b[0];
        float dy = a[1] - b[1];
        float dz = a[2] - b[2];
        return (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    static void assertVecClose(String what, float[] expected, float[] actual, float tol) {
        for (int i = 0; i < 3; i++) {
            assertEquals(what + " component [" + i + "]", expected[i], actual[i], tol);
        }
    }

    static void assertMatrixEquals(String what, float[] expected, float[] actual, float tol) {
        for (int i = 0; i < 16; i++) {
            assertEquals(what + " element [" + i + "]", expected[i], actual[i], tol);
        }
    }

    static String fmt(float[] v) {
        return "(" + v[0] + "," + v[1] + "," + v[2] + ")";
    }

    /** The wearer placement of avatar space: hostWorld . pelvis
     *  translate, recomputed from drawParts' primitives (as in
     *  PlacementTest). This is also the ported algebra's
     *  region-space seed for the wearer skeleton frame. */
    static float[] wearerPlacement(float[] hostWorld, AvatarSkeleton hostSkeleton) {
        float[] place = new float[16];
        System.arraycopy(hostWorld, 0, place, 0, 16);
        float pelvisTerm = (-hostSkeleton.getBodySize() / 2.0f)
                + hostSkeleton.getPelvisToFoot() + hostSkeleton.getPelvisOffset();
        SLSkeletonBone rootBone = hostSkeleton.getRootBone();
        assertNotNull(rootBone);
        Matrix.translateM(place, 0,
                -rootBone.getPositionX(), -rootBone.getPositionY(),
                -rootBone.getPositionZ() + pelvisTerm);
        return place;
    }

    /** Ported root state for a worn linkset: attachWorld . rootLocal,
     *  attachWorld = place . attachMatrix (region space). */
    static float[] portedRootWorld(float[] place, float[] attachMatrix, float[] rootLocal) {
        return mul(mul(place, attachMatrix), rootLocal);
    }

    /** Reference current model (scaleFixup = 1 fixtures). */
    static float[] referenceModel(float[] place, float[] attachMatrix, float[] rootLocal) {
        return portedRootWorld(place, attachMatrix, rootLocal);
    }

    // ---------------- the generalised worn fixture ----------------

    static class WornFixture {
        AvatarSkeleton hostSkeleton;
        SLObjectAvatarInfo avatar;
        float[] hostWorld;
        int attachIndex;
        float[] attachMatrix;
        SLObjectPrimInfo root;
        float[] rootLocal;
        ControlAvatar cav;
        AvatarSkeleton cavSkeleton;
        RenderContext rc;
        Object holder;
        float[] hostJW;
        float[] cavJW;
        float[] place;
    }

    /**
     * A worn linkset on a bind-pose host (host world and rotation as
     * in PlacementTest: region position (100,50,20), 0.35 rad about
     * Y). attachIndex / rootPos / rootRot / cavOverrides parameterise
     * the case; cavOverrides == null keeps the CAV's creation
     * (bind) skeleton.
     */
    static WornFixture wornFixture(int attachIndex, float[] rootPos, LLQuaternion rootRot,
                                   Map<SLSkeletonBoneID, float[]> cavOverrides) throws Exception {
        WornFixture fx = new WornFixture();
        fx.hostSkeleton = new AvatarSkeleton(
                ControlAvatar.defaultShapeParams(), new MeshJointTranslations(), false);
        fx.hostSkeleton.UpdateGlobalPositions(new AnimationSkeletonData());
        fx.hostJW = fx.hostSkeleton.getJointWorldMatrix();

        fx.attachIndex = attachIndex;
        fx.attachMatrix = fx.hostSkeleton.getAttachmentMatrix$app_debug(attachIndex);
        if (!SLAttachmentPoint.attachmentPoints[attachIndex].getIsHUD()) {
            assertNotNull("attachment point " + attachIndex + " has a matrix", fx.attachMatrix);
        }
        // HUD points: production AvatarSkeleton creates NO
        // AttachmentPoint for them (constructor gate !isHUD), so
        // the matrix is null by construction -- fixture 6's fact.

        fx.avatar = avatarFixture(12010);
        assertEquals("fixture sanity: avatar parentID is 0 (full pelvis term)",
                0, fx.avatar.getParentID());
        LLQuaternion hostRot = quat(0.35f, 0.0f, 1.0f, 0.0f);
        float[] hostWorld = new float[16];
        Matrix.setIdentityM(hostWorld, 0);
        Matrix.translateM(hostWorld, 0, 100.0f, 50.0f, 20.0f);
        float[] hwTmp = new float[16];
        Matrix.multiplyMM(hwTmp, 0, hostWorld, 0, hostRot.getInverseMatrix(), 0);
        fx.hostWorld = hwTmp;
        fx.avatar.setWorldMatrix(fx.hostWorld);
        DrawableAvatar host = hostDrawable(fx.avatar, fx.hostSkeleton);

        fx.root = flaggedPrim(12001, 1);
        fx.root.setParentID(12010);
        fx.root.setAttachmentID(attachIndex);
        fx.root.setIsAttachmentAll(true);
        fx.avatar.addChild(fx.root);
        fx.root.getObjectCoords().set(0, rootPos[0], rootPos[1], rootPos[2]);
        setRotation(fx.root, rootRot != null ? rootRot : new LLQuaternion(0.0f, 0.0f, 0.0f, 1.0f));
        fx.root.updateWorldMatrix(false);
        fx.rootLocal = fx.root.getWorldMatrix();
        assertNotNull("attached root has a local (identity-frame) world matrix", fx.rootLocal);
        assertVecClose("rootLocal translation is the authored root offset",
                rootPos, new float[]{fx.rootLocal[12], fx.rootLocal[13], fx.rootLocal[14]}, 1e-4f);

        fx.holder = installHostIndex(
                new SLObjectAvatarInfo[]{fx.avatar},
                new DrawableAvatar[]{host});
        fx.rc = (RenderContext) unsafe().allocateInstance(RenderContext.class);

        fx.cav = new ControlAvatar(fx.root);
        assertFalse("worn root is not standalone", fx.cav.isStandalone());
        assertEquals("fixture sanity: no constraint scale fixup in play",
                1.0f, fx.cav.getScaleFixup(), 0.0f);
        if (cavOverrides != null) {
            MeshJointTranslations translations = new MeshJointTranslations();
            translations.addMeshOverrides(
                    UUID.fromString("44444444-4444-4444-4444-444444444444"),
                    cavOverrides, 0.0f);
            AvatarSkeleton skel = new AvatarSkeleton(
                    ControlAvatar.defaultShapeParams(), translations, false);
            setField(fx.cav, ControlAvatar.class, "skeleton", skel);
        }
        fx.cavSkeleton = fx.cav.getSkeleton();
        assertNotNull(fx.cavSkeleton);
        fx.cavSkeleton.UpdateGlobalPositions(new AnimationSkeletonData());
        fx.cavJW = fx.cavSkeleton.getJointWorldMatrix().clone();
        fx.place = wearerPlacement(fx.hostWorld, fx.hostSkeleton);
        return fx;
    }

    static void closeFixture(WornFixture fx) {
        if (fx != null && fx.holder != null) {
            SpatialIndex.INSTANCE.getInstance().DisableObjectIndex(fx.holder);
        }
    }

    static Map<SLSkeletonBoneID, float[]> overrides(SLSkeletonBoneID bone, float[] value) {
        Map<SLSkeletonBoneID, float[]> m = new EnumMap<>(SLSkeletonBoneID.class);
        m.put(bone, value);
        return m;
    }

    /** A CAV skeleton built through the production fold machinery
     *  with the given overrides (no ControlAvatar attached). */
    static float[] foldedJointWorlds(Map<SLSkeletonBoneID, float[]> ov) throws Exception {
        MeshJointTranslations t = new MeshJointTranslations();
        t.addMeshOverrides(UUID.fromString("55555555-5555-5555-5555-555555555555"), ov, 0.0f);
        AvatarSkeleton skel = new AvatarSkeleton(ControlAvatar.defaultShapeParams(), t, false);
        skel.UpdateGlobalPositions(new AnimationSkeletonData());
        return skel.getJointWorldMatrix().clone();
    }

    /**
     * GL20 production assembly: MeshRiggingData.UpdateRiggedMatrices
     * computes mapped[j] = JW(j) . jointMatrices[j] CPU-side; the
     * GL20 landing of v is model . mapped[j] . bindShape . v.
     * Returns the mapped matrix for the requested joint slot.
     */
    static float[] gl20Mapped(AvatarSkeleton skel, int[] joints, float[] jointMatrices,
                              int slot) throws Exception {
        MeshRiggingData rigging = MeshRiggingData.create(joints, jointMatrices, false);
        rigging.UpdateRiggedMatrices$app_debug(skel);
        Field f = MeshRiggingData.class.getDeclaredField("mappedJointMatrices");
        f.setAccessible(true);
        float[] mapped = (float[]) f.get(rigging);
        assertNotNull(mapped);
        float[] out = new float[16];
        System.arraycopy(mapped, slot * 16, out, 0, 16);
        return out;
    }

    static float[] invBindArray(float[]... binds) {
        float[] out = new float[binds.length * 16];
        for (int i = 0; i < binds.length; i++) {
            System.arraycopy(invBindOf(binds[i]), 0, out, i * 16, 16);
        }
        return out;
    }

    // Standard template binds (CAPTURED: skeleton table / creation
    // CAVSNAP sample; BindHeldProbeTest's device-observed values).
    static final float[] A_PELVIS_STD = new float[]{0.0f, 0.0f, 1.067f};
    static final float[] A_HEAD_STD = new float[]{-0.02f, 0.0f, 1.68f};

    // =================================================================
    // FIXTURE 1 -- the twins (override-carrying pelvis linksets)
    // =================================================================

    @Test
    public void twinsDualAlgebra() throws Exception {
        // CAPTURED inputs: Firestorm's mPelvis override winners
        // {-0.0782247, ~0, 0.167334} (Kathryn's b557ab53) and
        // {-0.0782247, ~0, 0.0832614} (8c381eb1), five-decimal match
        // with Phoenix's converged palettes (moose-cross-comparison
        // SS2/SS3). Rig frame CONSTRUCTED as in PlacementTest (i):
        // pelvis point (attachid 10, CAPTURED for this class),
        // rootLocal (0.02, 0, 0.05) + 0.2 rad (constructed scale).
        // Asset bind for the representative vertices: standard
        // template bind (CONSTRUCTED -- the winning meshes' own
        // invBind globals are not in the record; the joint-origin
        // vertex's landing is independent of A, shown in fixture 2c).
        WornFixture fx = wornFixture(10, new float[]{0.02f, 0.0f, 0.05f},
                quat(0.2f, 1.0f, 0.0f, 0.0f),
                overrides(SLSkeletonBoneID.mPelvis, new float[]{-0.0782247f, 0.0f, 0.167334f}));
        try {
            float[] palPelvis = jointT(fx.cavJW, SLSkeletonBoneID.mPelvis);
            assertVecClose("production fold reproduces Firestorm's five-decimal winner",
                    new float[]{-0.0782247f, 0.0f, 0.167334f}, palPelvis, 2e-3f);

            float[] model = new float[16];
            fx.cav.composeModelMatrix(fx.rc, model);
            float[] refModel = referenceModel(fx.place, fx.attachMatrix, fx.rootLocal);
            assertMatrixEquals("production model = reference current model",
                    refModel, model, 1e-4f);
            float[] rootWorld = portedRootWorld(fx.place, fx.attachMatrix, fx.rootLocal);

            float[] wearerPelvis = applyM(fx.place, jointT(fx.hostJW, SLSkeletonBoneID.mPelvis));
            float[] invBind = invBindOf(A_PELVIS_STD);
            // Representative vertices: the pelvis joint origin in
            // bind space, and a constructed authored offset from it.
            float[] v0 = A_PELVIS_STD.clone();
            float[] v1 = new float[]{A_PELVIS_STD[0] + 0.10f, A_PELVIS_STD[1], A_PELVIS_STD[2] - 0.30f};
            for (float[] v : new float[][]{v0, v1}) {
                float[] cur = geom(model, fx.cavJW, SLSkeletonBoneID.mPelvis, invBind, ident(), v);
                float[] por = geom(rootWorld, fx.cavJW, SLSkeletonBoneID.mPelvis, invBind, ident(), v);
                assertVecClose("twins: ported landing = current landing", cur, por, 1e-4f);
                System.out.println("PORT0 twins v=" + fmt(v) + " landed=" + fmt(cur)
                        + " wearerPelvis=" + fmt(wearerPelvis)
                        + " offset=" + distance(cur, wearerPelvis));
            }
            float[] land0 = geom(model, fx.cavJW, SLSkeletonBoneID.mPelvis, invBind, ident(), v0);
            assertTrue("twins class lands within the 0.30 m attachment-frame budget (rig instance): "
                    + distance(land0, wearerPelvis), distance(land0, wearerPelvis) <= 0.30f);

            // GL20 production assembly agrees with the shader-form
            // product at the same vertices.
            int[] joints = new int[]{SLSkeletonBoneID.mPelvis.ordinal(), SLSkeletonBoneID.mHead.ordinal()};
            float[] mapped = gl20Mapped(fx.cavSkeleton, joints,
                    invBindArray(A_PELVIS_STD, A_HEAD_STD), 0);
            float[] gl20Land = applyM(model, applyM(mapped, v0));
            assertVecClose("twins: GL20 mapped product = GL30-form product", land0, gl20Land, 1e-4f);

            // The second twin's palette through the same rig frame.
            float[] jw2 = foldedJointWorlds(
                    overrides(SLSkeletonBoneID.mPelvis, new float[]{-0.0782247f, 0.0f, 0.0832614f}));
            assertVecClose("second twin's folded pelvis",
                    new float[]{-0.0782247f, 0.0f, 0.0832614f},
                    jointT(jw2, SLSkeletonBoneID.mPelvis), 2e-3f);
            float[] cur2 = geom(model, jw2, SLSkeletonBoneID.mPelvis, invBind, ident(), v0);
            float[] por2 = geom(rootWorld, jw2, SLSkeletonBoneID.mPelvis, invBind, ident(), v0);
            assertVecClose("second twin: ported = current", cur2, por2, 1e-4f);
            System.out.println("PORT0 twins-2 landed=" + fmt(cur2)
                    + " offset=" + distance(cur2, wearerPelvis));
            assertTrue("second twin within budget: " + distance(cur2, wearerPelvis),
                    distance(cur2, wearerPelvis) <= 0.30f);
        } finally {
            closeFixture(fx);
        }
        System.out.println("PORT0 fixture 1 (twins) OK");
    }

    // =================================================================
    // FIXTURE 3 (rig instance) -- the skull/head class
    // (fixture 2, the bind-held class, is below with its captured cases)
    // =================================================================

    @Test
    public void skullDualAlgebra() throws Exception {
        // CAPTURED inputs: attachment point 2 (Skull);
        // rootLocal translation (0, -0.021, -0.785) (the skull
        // linkset's rootworldt, build-54 CAVDRAW); palette pelvis
        // at bind all session in BOTH viewers (moose-cross SS2:
        // Firestorm admits no mPelvis override for it either) --
        // the rig CAV therefore keeps its bind skeleton.
        // CONSTRUCTED: rootLocal rotation (unrecorded; identity),
        // standing bind-pose host (the captured wearer was
        // reclined, pelvis height 0.087 -- the rig instance does
        // not reproduce her pose; the captured-vector case is in
        // capturedInputCases).
        WornFixture fx = wornFixture(2, new float[]{0.0f, -0.021f, -0.785f}, null, null);
        try {
            assertVecClose("skull CAV palette pelvis is bind",
                    A_PELVIS_STD, jointT(fx.cavJW, SLSkeletonBoneID.mPelvis), 0.01f);
            float[] model = new float[16];
            fx.cav.composeModelMatrix(fx.rc, model);
            float[] refModel = referenceModel(fx.place, fx.attachMatrix, fx.rootLocal);
            assertMatrixEquals("production model = reference current model",
                    refModel, model, 1e-4f);
            float[] rootWorld = portedRootWorld(fx.place, fx.attachMatrix, fx.rootLocal);

            float[] wearerHead = applyM(fx.place, jointT(fx.hostJW, SLSkeletonBoneID.mHead));
            float[] wearerPelvis = applyM(fx.place, jointT(fx.hostJW, SLSkeletonBoneID.mPelvis));
            // Head-origin vertex (the class's real anchor) and
            // pelvis-origin vertex (the joint the old probes read).
            float[] curH = geom(model, fx.cavJW, SLSkeletonBoneID.mHead,
                    invBindOf(A_HEAD_STD), ident(), A_HEAD_STD);
            float[] porH = geom(rootWorld, fx.cavJW, SLSkeletonBoneID.mHead,
                    invBindOf(A_HEAD_STD), ident(), A_HEAD_STD);
            assertVecClose("skull: ported head landing = current", curH, porH, 1e-4f);
            float[] curP = geom(model, fx.cavJW, SLSkeletonBoneID.mPelvis,
                    invBindOf(A_PELVIS_STD), ident(), A_PELVIS_STD);
            float[] porP = geom(rootWorld, fx.cavJW, SLSkeletonBoneID.mPelvis,
                    invBindOf(A_PELVIS_STD), ident(), A_PELVIS_STD);
            assertVecClose("skull: ported pelvis landing = current", curP, porP, 1e-4f);
            System.out.println("PORT0 skull headLanded=" + fmt(curH) + " wearerHead=" + fmt(wearerHead)
                    + " headOffset=" + distance(curH, wearerHead)
                    + " pelvisOffset=" + distance(curP, wearerPelvis));

            // GL20 production assembly at the head vertex.
            int[] joints = new int[]{SLSkeletonBoneID.mHead.ordinal(), SLSkeletonBoneID.mPelvis.ordinal()};
            float[] mapped = gl20Mapped(fx.cavSkeleton, joints,
                    invBindArray(A_HEAD_STD, A_PELVIS_STD), 0);
            float[] gl20Land = applyM(model, applyM(mapped, A_HEAD_STD));
            assertVecClose("skull: GL20 mapped product = GL30-form product", curH, gl20Land, 1e-4f);
        } finally {
            closeFixture(fx);
        }
        System.out.println("PORT0 fixture 3 (skull/head class, rig instance) OK");
    }

    // =================================================================
    // FIXTURE 2 (rig instance) -- bind-held, standard bind
    // =================================================================

    @Test
    public void bindHeldStandardDualAlgebra() throws Exception {
        // The build-57 floater class as a rig instance: pelvis
        // point (attachid 10 CAPTURED for roots 946eeb67 /
        // a6299248), CAV palette at bind (CAPTURED palpelvis
        // (0,0,1.067) in every sample), standard asset bind.
        // rootLocal CONSTRUCTED small (the captured frame origin
        // sits ~0.10-0.13 below the wearer pelvis; see the
        // captured cases for the derived device values).
        WornFixture fx = wornFixture(10, new float[]{0.0f, 0.0f, 0.02f}, null, null);
        try {
            assertVecClose("bind-held CAV palette pelvis is bind",
                    A_PELVIS_STD, jointT(fx.cavJW, SLSkeletonBoneID.mPelvis), 0.01f);
            float[] model = new float[16];
            fx.cav.composeModelMatrix(fx.rc, model);
            float[] rootWorld = portedRootWorld(fx.place, fx.attachMatrix, fx.rootLocal);
            float[] wearerPelvis = applyM(fx.place, jointT(fx.hostJW, SLSkeletonBoneID.mPelvis));
            float[] invBind = invBindOf(A_PELVIS_STD);
            float[] v0 = A_PELVIS_STD.clone();
            float[] vHang = new float[]{0.0f, 0.0f, A_PELVIS_STD[2] - 0.90f}; // constructed hanging geometry
            for (float[] v : new float[][]{v0, vHang}) {
                float[] cur = geom(model, fx.cavJW, SLSkeletonBoneID.mPelvis, invBind, ident(), v);
                float[] por = geom(rootWorld, fx.cavJW, SLSkeletonBoneID.mPelvis, invBind, ident(), v);
                assertVecClose("bind-held: ported landing = current landing", cur, por, 1e-4f);
                System.out.println("PORT0 bindheld v=" + fmt(v) + " landed=" + fmt(cur)
                        + " offsetFromWearerPelvis=" + distance(cur, wearerPelvis));
            }
            // GL20 production assembly at the pelvis vertex.
            int[] joints = new int[]{SLSkeletonBoneID.mPelvis.ordinal()};
            float[] mapped = gl20Mapped(fx.cavSkeleton, joints, invBindArray(A_PELVIS_STD), 0);
            float[] gl20Land = applyM(model, applyM(mapped, v0));
            float[] cur0 = geom(model, fx.cavJW, SLSkeletonBoneID.mPelvis, invBind, ident(), v0);
            assertVecClose("bind-held: GL20 mapped product = GL30-form product", cur0, gl20Land, 1e-4f);
        } finally {
            closeFixture(fx);
        }
        System.out.println("PORT0 fixture 2 (bind-held, rig instance) OK");
    }

    // =================================================================
    // FIXTURES 1/2/3 (captured-input layer) -- the reports' own
    // vectors through both reference algebras, in the wearer frame
    // (origin at the wearer's pelvis, frame rotation = identity
    // except where the captured decomposition fixes it).
    // =================================================================

    /** One captured case: frame origin (modelt, wearer-relative),
     *  CAV joint-world translation p of the anchor, asset bind A.
     *  Returns {current landing of A, ported landing of A}. */
    static float[][] capCase(float[] frameOrigin, float[] p, float[] a) {
        float[] frame = trans(frameOrigin[0], frameOrigin[1], frameOrigin[2]);
        float[] jw = trans(p[0], p[1], p[2]);
        float[] cur = applyM(frame, applyM(mul(jw, invBindOf(a)), a));
        // Ported: the same frame is the root state; model identity.
        float[] por = applyM(frame, applyM(mul(jw, invBindOf(a)), a));
        return new float[][]{cur, por};
    }

    @Test
    public void capturedInputCases() {
        // ---- (a/b) the twins' palettes, GYC settled band 0.066-0.225
        // CAPTURED: palettes (moose-cross five decimals; build55-gyc
        // SS2 settled offsets for this palette family: 0.116 / 0.136
        // at p=(-0.078,0,0.167); class band 0.066-0.225).
        // Frame origin CONSTRUCTED from the pelvis point's local
        // (0,0,-0.15) (SLAttachmentPoint table) + small rootLocal:
        // (0,0,-0.130) -- the same derivation the floater cases
        // below CONFIRM against captured magnitudes.
        float[] frameA = new float[]{0.0f, 0.0f, -0.130f};
        float[][] twinA = capCase(frameA, new float[]{-0.0782247f, 0.0f, 0.167334f}, A_PELVIS_STD);
        assertVecClose("captured twins A: ported = current", twinA[0], twinA[1], 1e-6f);
        float offA = distance(twinA[0], new float[]{0, 0, 0});
        System.out.println("PORT0 captured twinA landed=" + fmt(twinA[0]) + " offset=" + offA);
        assertTrue("captured twinA offset in the build-55 settled band: " + offA,
                offA >= 0.05f && offA <= 0.25f);
        float[][] twinB = capCase(frameA, new float[]{-0.0782247f, 0.0f, 0.0832614f}, A_PELVIS_STD);
        assertVecClose("captured twins B: ported = current", twinB[0], twinB[1], 1e-6f);
        float offB = distance(twinB[0], new float[]{0, 0, 0});
        System.out.println("PORT0 captured twinB landed=" + fmt(twinB[0]) + " offset=" + offB);
        assertTrue("captured twinB offset in the build-55 settled band: " + offB,
                offB >= 0.05f && offB <= 0.25f);

        // ---- (c/d) the build-57 floaters. CAPTURED: palpelvis =
        // bind (0,0,1.067); |land - wearer pelvis| = 0.937 (root
        // 946eeb67) / 0.964 (root a6299248); |land - modelt| =
        // 1.067 exactly. DERIVED frame origins: land taken as
        // wearer-frame +z (the class's up-share is 0.92-0.96 in
        // every decomposed case, detach-direction SS2; the two
        // wearers' poses are unrecorded -- direction ASSUMED,
        // magnitude CAPTURED): modelt = land - p.
        float[][] flA = capCase(new float[]{0.0f, 0.0f, 0.937f - 1.067f},
                new float[]{0.0f, 0.0f, 1.067f}, A_PELVIS_STD);
        assertVecClose("captured floater A: ported = current", flA[0], flA[1], 1e-6f);
        float offFlA = distance(flA[0], new float[]{0, 0, 0});
        System.out.println("PORT0 captured floaterA landed=" + fmt(flA[0]) + " offset=" + offFlA
                + " (captured 0.937)");
        assertEquals("captured floater A magnitude reproduced", 0.937f, offFlA, 0.01f);
        float[][] flB = capCase(new float[]{0.0f, 0.0f, 0.964f - 1.067f},
                new float[]{0.0f, 0.0f, 1.067f}, A_PELVIS_STD);
        assertVecClose("captured floater B: ported = current", flB[0], flB[1], 1e-6f);
        float offFlB = distance(flB[0], new float[]{0, 0, 0});
        System.out.println("PORT0 captured floaterB landed=" + fmt(flB[0]) + " offset=" + offFlB
                + " (captured 0.964)");
        assertEquals("captured floater B magnitude reproduced", 0.964f, offFlB, 0.01f);
        // The input that would have to differ: p itself. Landing
        // the joint-origin vertex ON the wearer pelvis requires
        // p* = -frameOrigin = (0,0,0.130)/(0,0,0.103) -- a pelvis
        // override in the healthy class's range (0.058-0.192 in
        // every settled case on record), i.e. delta-p = -0.937 /
        // -0.964 in z from the bind value both algebras consume.
        System.out.println("PORT0 captured floaters: required p* for on-wearer landing = "
                + "(0,0,0.130)/(0,0,0.103); delta from bind = -0.937/-0.964 in z");

        // ---- (e) deviant bind, root e4c30720's class. CAPTURED:
        // A(mPelvis) = (0,0,1.496), zero admissions (off/adm '-'
        // on all 27+63 joints, build57-log-analysis SS1.3), so
        // p = template bind (0,0,1.067) in Lumiya's fold.
        float[] aDev = new float[]{0.0f, 0.0f, 1.496f};
        float[][] dev = capCase(frameA, new float[]{0.0f, 0.0f, 1.067f}, aDev);
        assertVecClose("deviant bind: ported = current", dev[0], dev[1], 1e-6f);
        // A cancels at the joint-origin vertex: the landing equals
        // the standard-bind floater's, exactly.
        assertVecClose("deviant bind: A cancels at the joint-origin vertex",
                flA[0], dev[0], 1e-5f);
        // A vertex authored 0.40 below the asset's own pelvis:
        float[] vHang = new float[]{0.0f, 0.0f, 1.496f - 0.40f};
        float[] frame = trans(frameA[0], frameA[1], frameA[2]);
        float[] jw = trans(0.0f, 0.0f, 1.067f);
        float[] devHang = applyM(frame, applyM(mul(jw, invBindOf(aDev)), vHang));
        System.out.println("PORT0 captured deviant landed(joint origin)=" + fmt(dev[0])
                + " landed(A-0.40)=" + fmt(devHang));
        assertVecClose("deviant hanging vertex = frame + p - 0.40",
                new float[]{0.0f, 0.0f, -0.130f + 1.067f - 0.40f}, devHang, 1e-4f);
        // Sensitivity to the fold input p (the alt-bind value
        // Firestorm would admit if the asset carries one and
        // Lumiya's parse drops it -- build58-notes SS5.3):
        float[][] devHealthy = capCase(frameA, new float[]{0.0f, 0.0f, 0.167f}, aDev);
        float[][] devOwn = capCase(frameA, new float[]{0.0f, 0.0f, 1.496f}, aDev);
        System.out.println("PORT0 captured deviant sensitivity: p=0.167 -> landed="
                + fmt(devHealthy[0]) + "; p=1.496 (=A) -> landed=" + fmt(devOwn[0])
                + "; p=1.067 (as captured) -> landed=" + fmt(dev[0]));

        // ---- (f) the skull's captured vectors (build-54 club).
        // CAPTURED: modelt - wearerpelvis = (-0.441, +0.126,
        // -0.087); d = land - wearerpelvis = (-0.439, +0.123,
        // +0.980); p = bind. The captured decomposition gives
        // R.p = d - (modelt - wearer) = (0.002, -0.003, 1.067)
        // ~= p, so R = identity at the pelvis vector for this
        // reclined wearer (detach-direction-check SS3/SS6).
        float[][] skull = capCase(new float[]{-0.441f, 0.126f, -0.087f},
                new float[]{0.0f, 0.0f, 1.067f}, A_PELVIS_STD);
        assertVecClose("captured skull: ported = current", skull[0], skull[1], 1e-6f);
        System.out.println("PORT0 captured skull landed=" + fmt(skull[0])
                + " (captured d = (-0.439,0.123,0.980))");
        assertVecClose("captured skull displacement reproduced",
                new float[]{-0.439f, 0.123f, 0.980f}, skull[0], 0.005f);

        // ---- (g) Jade's captured vectors (build-54 club).
        // CAPTURED: modelt - wearerpelvis = (+0.066, -0.226,
        // -0.630); d = (+0.056, -0.284, +0.435), |d| = 0.523.
        // R is NOT recorded for Jade (her frame's rotation moves
        // p's y by ~0.06); the identity-R computation reproduces
        // |d| to ~0.03 and no more -- asserted at that tolerance.
        float[][] jade = capCase(new float[]{0.066f, -0.226f, -0.630f},
                new float[]{0.0f, 0.0f, 1.067f}, A_PELVIS_STD);
        assertVecClose("captured Jade: ported = current", jade[0], jade[1], 1e-6f);
        float offJade = distance(jade[0], new float[]{0, 0, 0});
        System.out.println("PORT0 captured Jade landed=" + fmt(jade[0]) + " |land|=" + offJade
                + " (captured |d| = 0.523; residual is the unrecorded frame rotation)");
        assertEquals("captured Jade magnitude reproduced to the unrecorded-R tolerance",
                0.523f, offJade, 0.05f);
        System.out.println("PORT0 captured-input cases OK");
    }

    // =================================================================
    // FIXTURE 4 -- standalone animesh (no wearer)
    // =================================================================

    @Test
    public void standaloneDualAlgebra() throws Exception {
        // CAPTURED classes: rezzed roots 3f6d19a0 (1 member, 0
        // joints -- bind palette; the room's most-animated object)
        // and 7b2703b0 (49 members / 102 joints -- folded palette),
        // build-54 club (moose-cross SS1/SS2). Rig instances: a
        // rotated root with the bind skeleton, and a translated +
        // rotated root with the twins-override skeleton standing
        // in for the folded class (CONSTRUCTED palette stand-in).
        // The standalone branch is already a literal port of
        // matchVolumeTransform's standalone branch (study SS2.3);
        // the ported form writes the same transform as root state.
        Object[][] cases = new Object[2][];
        // case 1: bind palette
        SLObjectPrimInfo root1 = flaggedPrim(12051, 1);
        LLQuaternion rot1 = quat((float) (Math.PI / 2.0), 0.0f, 1.0f, 0.0f);
        float[] world1 = new float[16];
        rot1.getInverseMatrix(world1, 0);
        world1[12] = 10.0f;
        world1[13] = 20.0f;
        world1[14] = 30.0f;
        root1.setWorldMatrix(world1);
        cases[0] = new Object[]{root1, null};
        // case 2: folded palette stand-in
        SLObjectPrimInfo root2 = flaggedPrim(12052, 1);
        LLQuaternion rot2 = quat(0.35f, 1.0f, 0.0f, 0.0f);
        float[] world2 = new float[16];
        rot2.getInverseMatrix(world2, 0);
        world2[12] = -40.0f;
        world2[13] = 5.0f;
        world2[14] = 100.0f;
        root2.setWorldMatrix(world2);
        cases[1] = new Object[]{root2,
                overrides(SLSkeletonBoneID.mPelvis, new float[]{-0.0782247f, 0.0f, 0.167334f})};

        for (int ci = 0; ci < cases.length; ci++) {
            SLObjectPrimInfo root = (SLObjectPrimInfo) cases[ci][0];
            @SuppressWarnings("unchecked")
            Map<SLSkeletonBoneID, float[]> ov = (Map<SLSkeletonBoneID, float[]>) cases[ci][1];
            ControlAvatar cav = new ControlAvatar(root);
            assertTrue("unattached root is standalone", cav.isStandalone());
            assertEquals(1.0f, cav.getScaleFixup(), 0.0f);
            AvatarSkeleton skel = cav.getSkeleton();
            float[] jw;
            if (ov != null) {
                jw = foldedJointWorlds(ov);
            } else {
                skel.UpdateGlobalPositions(new AnimationSkeletonData());
                jw = skel.getJointWorldMatrix().clone();
            }
            float[] model = new float[16];
            cav.composeModelMatrix(null, model);
            // Ported root state, built independently per
            // matchVolumeTransform standalone: translation = root
            // world position + position fixup (zero here);
            // rotation = the root's world rotation (no drawable
            // in the rig, hence no bind shape -- the
            // AnimeshControlAvatarTest (g) contract); scale
            // fixup 1.
            float[] world = root.getWorldMatrix();
            float[] rootState = new float[16];
            System.arraycopy(world, 0, rootState, 0, 16);
            rootState[12] = world[12];
            rootState[13] = world[13];
            rootState[14] = world[14];
            assertMatrixEquals("standalone ported root state = production composition (case "
                    + ci + ")", model, rootState, 1e-4f);
            float[] cur = geom(model, jw, SLSkeletonBoneID.mPelvis,
                    invBindOf(A_PELVIS_STD), ident(), A_PELVIS_STD);
            float[] por = geom(rootState, jw, SLSkeletonBoneID.mPelvis,
                    invBindOf(A_PELVIS_STD), ident(), A_PELVIS_STD);
            assertVecClose("standalone: ported landing = current (case " + ci + ")", cur, por, 1e-4f);
            System.out.println("PORT0 standalone case " + ci + " landed=" + fmt(cur));
        }
        System.out.println("PORT0 fixture 4 (standalone animesh) OK");
    }

    // =================================================================
    // FIXTURE 5 -- host-resolution failure at draw
    // =================================================================

    @Test
    public void hostResolutionFailure() throws Exception {
        // PHASE 1 (build 60) -- production behaviour CHANGED by
        // the port, exactly as this fixture predicted in Phase 0.
        // Before Phase 1, composeModelMatrix on an unresolvable
        // host fell through to the STANDALONE composition for a
        // worn linkset (the root's attachment-relative local
        // matrix read as a region placement): this fixture
        // measured a 113.64 m jump in this rig (host at region
        // (100,50,20); the piece reappeared at rootLocal's
        // neighbourhood at the region origin). Firestorm cannot
        // express that state: matchVolumeTransform warns once
        // and KEEPS THE LAST ROOT TRANSFORM
        // (llcontrolavatar.cpp:201-204). Production now holds
        // the root transform as state (written by every
        // successful attached composition) and keeps it on
        // failure. The trigger here is renderContext == null,
        // production's documented off-render-thread case; the
        // device trigger (host drawable unresolvable) shares
        // the same guard.
        WornFixture fx = wornFixture(10, new float[]{0.02f, 0.0f, 0.05f},
                quat(0.2f, 1.0f, 0.0f, 0.0f),
                overrides(SLSkeletonBoneID.mPelvis, new float[]{-0.0782247f, 0.0f, 0.167334f}));
        try {
            assertFalse("no root state before the first composition",
                    fx.cav.hasRootWorldState());
            float[] modelOK = new float[16];
            fx.cav.composeModelMatrix(fx.rc, modelOK);
            float[] invBind = invBindOf(A_PELVIS_STD);
            float[] landOK = geom(modelOK, fx.cavJW, SLSkeletonBoneID.mPelvis,
                    invBind, ident(), A_PELVIS_STD);

            // The successful composition wrote the root state:
            // the attached placement without the scale fixup
            // (1.0 in this fixture -- wornFixture asserts it --
            // so the state equals the composed model here).
            assertTrue("root state written by the successful composition",
                    fx.cav.hasRootWorldState());
            assertMatrixEquals("root state = attached placement",
                    modelOK, fx.cav.getRootWorldState(), 1e-4f);

            // Resolution failure: keep-last. Displacement 0 m --
            // the Phase 0 prediction (was 113.64 m pre-Phase 1).
            float[] modelFail = new float[16];
            fx.cav.composeModelMatrix(null, modelFail);
            assertMatrixEquals("keep-last model = last good model", modelOK, modelFail, 1e-4f);
            float[] landFail = geom(modelFail, fx.cavJW, SLSkeletonBoneID.mPelvis,
                    invBind, ident(), A_PELVIS_STD);
            float jump = distance(landOK, landFail);
            System.out.println("PORT0 hostfail Phase 1 production jump on resolution failure = "
                    + jump + " m (Phase 0 measured 113.64 m for this call pre-Phase 1)");
            assertVecClose("keep-last landing = last good landing", landOK, landFail, 1e-4f);
            assertTrue("no teleport on resolution failure: " + jump, jump < 1e-3f);

            // Repeated failure: the same placement is kept.
            float[] modelFail2 = new float[16];
            fx.cav.composeModelMatrix(null, modelFail2);
            assertMatrixEquals("keep-last persists across failures", modelOK, modelFail2, 1e-4f);

            // The ported reference of Phase 0 (rootWorld from the
            // last placement): production now lands where it
            // lands.
            float[] rootWorld = portedRootWorld(fx.place, fx.attachMatrix, fx.rootLocal);
            float[] landPorted = geom(rootWorld, fx.cavJW, SLSkeletonBoneID.mPelvis,
                    invBind, ident(), A_PELVIS_STD);
            assertVecClose("ported keep-last landing = last good landing", landOK, landPorted, 1e-4f);
            System.out.println("PORT0 hostfail ported-algebra jump = 0 (keep-last-root)");
        } finally {
            closeFixture(fx);
        }
        System.out.println("PORT0 fixture 5 (host-resolution failure) OK");
    }

    @Test
    public void hostNeverResolvedKeepsIdentityRoot() throws Exception {
        // A worn linkset whose host has NEVER resolved composes
        // under the initial root state -- identity, Firestorm's
        // un-written mRoot -- not under the standalone
        // composition (which would read rootLocal as a region
        // placement). The state stays unwritten (no placement
        // was ever resolved to keep), and the model matrix is
        // the identity: geometry lands wherever the skeleton
        // itself puts it, at the region origin.
        WornFixture fx = wornFixture(10, new float[]{0.02f, 0.0f, 0.05f},
                quat(0.2f, 1.0f, 0.0f, 0.0f),
                overrides(SLSkeletonBoneID.mPelvis, new float[]{-0.0782247f, 0.0f, 0.167334f}));
        try {
            float[] model = new float[16];
            fx.cav.composeModelMatrix(null, model);
            assertFalse("never-resolved: root state still unwritten",
                    fx.cav.hasRootWorldState());
            float[] ident = ident();
            assertMatrixEquals("never-resolved model = identity root state", ident, model, 1e-5f);
            float[] land = geom(model, fx.cavJW, SLSkeletonBoneID.mPelvis,
                    invBindOf(A_PELVIS_STD), ident(), A_PELVIS_STD);
            // With the model matrix the identity, the landing is
            // the skeleton-space landing of the same vertex: at
            // the joint origin invBind o A is the identity, so
            // the vertex lands at JW(mPelvis) itself -- the
            // fold's admitted pelvis value, at the region origin.
            assertVecClose("never-resolved landing = the admitted pelvis value at the region origin",
                    new float[]{-0.0782247f, 0.0f, 0.167334f}, land, 1e-3f);
            System.out.println("PORT0 hostfail never-resolved landing = " + fmt(land)
                    + " (identity root state)");
        } finally {
            closeFixture(fx);
        }
        System.out.println("PORT0 fixture 5b (host never resolved) OK");
    }

    // =================================================================
    // FIXTURE 6 -- HUD variant (GL20 variants ride fixtures 1-3)
    // =================================================================

    @Test
    public void hudVariant() throws Exception {
        // A linkset worn on a HUD point: SLAttachmentPoint 35
        // ("Center", isHUD, bone == null, nonHUDindex == -1 --
        // CAPTURED from the compiled-in table).
        //
        // PRODUCTION FACT this fixture establishes: AvatarSkeleton
        // creates NO AttachmentPoint for HUD points at all (its
        // constructor gates on !isHUD), so
        // getAttachmentMatrix(35) is null BY CONSTRUCTION -- and
        // composeModelMatrix's attached branch can therefore
        // never resolve for a HUD-worn linkset: it permanently
        // takes the standalone fallback of fixture 5. There is no
        // skeleton-space HUD transform for either algebra to
        // consume today (HUD point transforms live in the HUD draw
        // path, screen space); the study's phase 3 carries HUD
        // verification for exactly this reason (SS4.1/SS4.4).
        assertEquals(-1, SLAttachmentPoint.attachmentPoints[35].getNonHUDindex());
        assertTrue(SLAttachmentPoint.attachmentPoints[35].getIsHUD());
        WornFixture fx = wornFixture(35, new float[]{0.05f, 0.05f, 0.0f}, null, null);
        try {
            assertTrue("production: no skeleton attachment matrix exists for a HUD point",
                    fx.hostSkeleton.getAttachmentMatrix$app_debug(35) == null);
            float[] modelAttached = new float[16];
            fx.cav.composeModelMatrix(fx.rc, modelAttached);
            float[] modelFallback = new float[16];
            fx.cav.composeModelMatrix(null, modelFallback);
            assertMatrixEquals("HUD-worn linkset: the attached call IS the standalone "
                    + "fallback (attachMatrix unresolvable)", modelFallback, modelAttached, 1e-5f);
            float[] cur = geom(modelAttached, fx.cavJW, SLSkeletonBoneID.mPelvis,
                    invBindOf(A_PELVIS_STD), ident(), A_PELVIS_STD);
            // PHASE 1 (build 60): HUD-worn linksets are
            // deliberately OUTSIDE the keep-last gate (their
            // transform source is the port study's Phase 3 item),
            // so nothing about this fixture moves: no root state
            // is ever written for a HUD point, and the landing is
            // Phase 0's recorded value.
            assertFalse("Phase 1: a HUD-worn linkset never writes root state",
                    fx.cav.hasRootWorldState());
            assertVecClose("Phase 1: HUD landing unchanged from the Phase 0 record",
                    new float[]{0.05f, 0.05f, 1.067f}, cur, 2e-3f);
            System.out.println("PORT0 hud landed (permanent fallback placement)=" + fmt(cur)
                    + " -- no attachWorld exists for either algebra to consume; "
                    + "ported treatment is a phase-3 question, not a phase-0 number");
        } finally {
            closeFixture(fx);
        }
        System.out.println("PORT0 fixture 6 (HUD variant) OK");
    }

    // =================================================================
    // The port's one genuine algebra change besides the fallback:
    // the scale fixup's site (study SS3 row 6). Reference-level.
    // =================================================================

    @Test
    public void scaleFixupSiteDifference() {
        // Current: composeModelMatrix post-multiplies a uniform
        // scale onto the whole model matrix -- the skeleton-space
        // point, anchor translation included, is scaled.
        // Ported (Firestorm llcontrolavatar.cpp:262-281): the
        // fixup scales the pelvis SUBTREE'S JOINT SCALES; under
        // LLJoint composition (world = parentWorld . T(pos) . R .
        // S(scale)) the anchor's own translation is NOT scaled by
        // its own scale -- only its children's offsets and the
        // geometry about the joint are. Difference at the anchor:
        // (1 - s) . |p| along the palette vector. Fixture: s = 0.8
        // (a legal-size fixup on an oversized linkset), frame
        // origin (0,0,-0.130) as in the captured cases.
        float s = 0.8f;
        float[] frame = trans(0.0f, 0.0f, -0.130f);
        // twins-class palette
        float[] pT = new float[]{-0.0782247f, 0.0f, 0.167334f};
        float[] curT = applyM(frame, applyM(scaleM(s), pT));
        float[] porT = applyM(frame, pT);
        float dT = distance(curT, porT);
        System.out.println("PORT0 scalefix twins-class: current=" + fmt(curT)
                + " ported=" + fmt(porT) + " delta=" + dT);
        assertEquals("scale-site delta, twins class = (1-s).|p|", (1.0f - s) * 0.1848f, dT, 0.005f);
        // bind-held palette
        float[] pB = new float[]{0.0f, 0.0f, 1.067f};
        float[] curB = applyM(frame, applyM(scaleM(s), pB));
        float[] porB = applyM(frame, pB);
        float dB = distance(curB, porB);
        System.out.println("PORT0 scalefix bind-held: current=" + fmt(curB)
                + " ported=" + fmt(porB) + " delta=" + dB);
        assertEquals("scale-site delta, bind-held = (1-s).|p|", (1.0f - s) * 1.067f, dB, 0.005f);
        // A child joint (constructed knee local (0.1, 0, -0.45)
        // below the pelvis): under the ported rule the child's
        // offset IS scaled by the parent's scale, so the child
        // shows the same anchor delta and no more.
        float[] lk = new float[]{0.1f, 0.0f, -0.45f};
        float[] kneeCur = applyM(frame, applyM(scaleM(s),
                new float[]{pB[0] + lk[0], pB[1] + lk[1], pB[2] + lk[2]}));
        float[] kneePor = applyM(frame,
                new float[]{pB[0] + s * lk[0], pB[1] + s * lk[1], pB[2] + s * lk[2]});
        float dK = distance(kneeCur, kneePor);
        System.out.println("PORT0 scalefix child joint: delta=" + dK
                + " (same anchor term; the child offset itself scales identically)");
        assertEquals("scale-site delta at a child joint = the anchor term alone",
                (1.0f - s) * 1.067f, dK, 0.005f);
        System.out.println("PORT0 scale-fixup site difference OK");
    }
}
