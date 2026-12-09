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
import com.lumiyaviewer.lumiya.slproto.avatar.SLSkeletonBone;
import com.lumiyaviewer.lumiya.slproto.avatar.SLSkeletonBoneID;
import com.lumiyaviewer.lumiya.slproto.mesh.MeshJointTranslations;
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
import java.util.UUID;

/**
 * BUILD 55 -- the placement composition restored to Firestorm's
 * (moose-cross-comparison.md), at composeModelMatrix's seam.
 *
 * History in one paragraph: builds 31-53 composed the worn
 * model matrix as hostWorld * pelvisTranslate * attachMatrix *
 * rootLocal. The draw-consumption audit convicted that factor
 * on a pre-convergence palette sample (pelvis z=1.07 -- the
 * creation skeleton before the first fold) and build 54 removed
 * it. The same-room paired capture then proved Firestorm
 * composes the floating class's palettes IDENTICALLY to Phoenix
 * (five decimals) and places them by the attachment frame: the
 * converged palettes are attachment-frame-authored (pelvis at
 * the skeleton origin), rootLocal is authored placement data,
 * and build 54's removal left the class's on-device offsets at
 * 0.467-1.081 m. Build 55 restores the Firestorm composition.
 * Firestorm uses ONE composition for every worn linkset; a
 * palette's space is carried by its bind data (the skinning
 * product runs palette * invBind), not by a per-class placement
 * switch -- and this suite fixtures BOTH palette classes
 * against that one composition:
 *
 *  (i) attachment-frame-authored palette (the twins' class):
 *      the control skeleton's folded palette has its pelvis at
 *      the skeleton origin (z ~ 0.167, the converged on-device
 *      value), built here through the production accumulator
 *      (MeshJointTranslations.addMeshOverrides -> AvatarSkeleton)
 *      with the twins' winning pelvis override. Under the
 *      restored composition the landed pelvis sits within the
 *      attachment-frame local distance of the wearer's pelvis
 *      anchor (<= 0.30 m, the comparison's budget); under build
 *      54's composition (wearer placement alone) the SAME
 *      palette lands displaced by ~ the palette's own pelvis
 *      height -- the on-device 0.467-1.063 m signature.
 *  (ii) the audit's avatar-space fixture, retained: bind
 *      palette, pelvis at a standing avatar's height (z ~ 1.067).
 *      Its expected behaviour under the restored composition is
 *      stated and asserted as Firestorm's own net result: the
 *      production model equals the one composition elementwise,
 *      so at the JOINT level the landed pelvis/knee sit
 *      displaced from the wearer's joints by exactly the
 *      attach * rootLocal factor -- the same numbers build 54's
 *      suite measured as the pre-fix displacement. That is not
 *      a contradiction: for avatar-space-authored content the
 *      compensating frame lives in the mesh's bind data, and
 *      geometry placement (palette * invBind) is what no
 *      joint-level probe samples; no worn linkset in either
 *      capture holds this palette form at convergence, and no
 *      palette-class detection is introduced -- the composition
 *      is Firestorm's one composition for both classes.
 *  (c) the standalone branch's composition is unchanged from
 *      build 53, element for element (the leg-(g) contract).
 *
 * Shape-rig gate: real AvatarSkeleton construction from the
 * avatar asset set, like AnimeshControlAvatarTest (e)/(k)/(l).
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, manifest = Config.NONE)
public class PlacementTest {

    @After
    public void tearDown() {
        ControlAvatars.clearAll();
    }

    // ---------------- fixture machinery (mirrors AnimeshControlAvatarTest) ----------------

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

    static PrimVolumeParams volumeWithFlags(int flags) {
        PrimVolumeParams v = new PrimVolumeParams();
        v.ExtendedMeshFlags = flags;
        return v;
    }

    static SLObjectPrimInfo flaggedPrim(int localID, int flags) throws Exception {
        SLObjectPrimInfo obj = new SLObjectPrimInfo();
        Field uuidField = SLObjectInfo.class.getDeclaredField("uuid");
        uuidField.setAccessible(true);
        uuidField.set(obj, UUID.randomUUID());
        obj.setLocalID(localID);
        setParams(obj, volumeWithFlags(flags));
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

    /** Wires avatar -> host into the production SpatialIndex lookup. */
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

    /** The wearer placement of avatar space: hostWorld * pelvis
     *  translate, recomputed from drawParts' primitives. */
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

    /** The restored (Firestorm) attached composition, computed
     *  independently from the same primitives: wearer placement *
     *  attachMatrix * rootLocal (scale fixup is 1 in the
     *  fixtures). */
    static float[] restoredModel(WornFixture fx) {
        float[] out = new float[16];
        float[] tmp = new float[16];
        Matrix.multiplyMM(tmp, 0, fx.place, 0, fx.attachMatrix, 0);
        Matrix.multiplyMM(out, 0, tmp, 0, fx.rootLocal, 0);
        return out;
    }

    /** Landed translation of a palette joint under a model matrix. */
    static float[] land(float[] model, float[] jwm, SLSkeletonBoneID bone) {
        int base = bone.ordinal() * 16;
        float x = jwm[base + 12];
        float y = jwm[base + 13];
        float z = jwm[base + 14];
        return new float[]{
                model[0] * x + model[4] * y + model[8] * z + model[12],
                model[1] * x + model[5] * y + model[9] * z + model[13],
                model[2] * x + model[6] * y + model[10] * z + model[14]};
    }

    static float[] jointT(float[] jwm, SLSkeletonBoneID bone) {
        int base = bone.ordinal() * 16;
        return new float[]{jwm[base + 12], jwm[base + 13], jwm[base + 14]};
    }

    static void assertVecClose(String what, float[] expected, float[] actual, float tol) {
        for (int i = 0; i < 3; i++) {
            assertEquals(what + " component [" + i + "]", expected[i], actual[i], tol);
        }
    }

    static float distance(float[] a, float[] b) {
        float dx = a[0] - b[0];
        float dy = a[1] - b[1];
        float dz = a[2] - b[2];
        return (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    static void assertMatrixEquals(String what, float[] expected, float[] actual, float tol) {
        for (int i = 0; i < 16; i++) {
            assertEquals(what + " element [" + i + "]", expected[i], actual[i], tol);
        }
    }

    // ---------------- the worn fixture ----------------

    static class WornFixture {
        AvatarSkeleton hostSkeleton;
        SLObjectAvatarInfo avatar;
        float[] hostWorld;
        int attachIndex;
        float[] attachMatrix;
        SLObjectPrimInfo root;
        float[] rootLocal;
        ControlAvatar cav;
        RenderContext rc;
        Object holder;
        float[] hostJW;
        float[] cavJW;
        float[] place;
    }

    static WornFixture wornFixture() throws Exception {
        return wornFixture(false);
    }

    static WornFixture wornFixture(boolean twins) throws Exception {
        WornFixture fx = new WornFixture();
        // Host skeleton at bind pose (asset-complete rig).
        fx.hostSkeleton = new AvatarSkeleton(
                ControlAvatar.defaultShapeParams(), new MeshJointTranslations(), false);
        fx.hostSkeleton.UpdateGlobalPositions(new AnimationSkeletonData());
        fx.hostJW = fx.hostSkeleton.getJointWorldMatrix();

        if (twins) {
            // The twins' class: worn on the PELVIS point (their
            // on-device attachid is 10).
            fx.attachIndex = 10;
            fx.attachMatrix = fx.hostSkeleton.getAttachmentMatrix$app_debug(10);
            assertNotNull("pelvis attachment point exists", fx.attachMatrix);
        } else {
            // The attachment point whose matrix sits farthest from
            // the skeleton origin -- a body point (chest/head
            // class), so the attach * rootLocal factor displaces
            // unambiguously.
            fx.attachIndex = -1;
            fx.attachMatrix = null;
            float best = 0.0f;
            for (int i = 0; i < 56; i++) {
                float[] m = fx.hostSkeleton.getAttachmentMatrix$app_debug(i);
                if (m == null) {
                    continue;
                }
                float len = (float) Math.sqrt(m[12] * m[12] + m[13] * m[13] + m[14] * m[14]);
                if (len > best) {
                    best = len;
                    fx.attachIndex = i;
                    fx.attachMatrix = m;
                }
            }
            assertTrue("a body attachment point exists (index " + fx.attachIndex
                    + ", |t|=" + best + ")", fx.attachIndex >= 0 && best > 0.5f);
        }

        // Remote host avatar at a region position, rotated.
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

        // Worn linkset root on that point (tree wired BEFORE the
        // host index is installed, as in AnimeshControlAvatarTest
        // (l): addChild pokes the host's updateAttachments through
        // the index when it can resolve one).
        fx.root = flaggedPrim(12001, 1);
        fx.root.setParentID(12010);
        fx.root.setAttachmentID(fx.attachIndex);
        fx.root.setIsAttachmentAll(true);
        fx.avatar.addChild(fx.root);
        if (twins) {
            // A pelvis-worn root's authored local offset: small,
            // the scale of the twins' root placement.
            fx.root.getObjectCoords().set(0, 0.02f, 0.0f, 0.05f);
            setRotation(fx.root, quat(0.2f, 1.0f, 0.0f, 0.0f));
        } else {
            fx.root.getObjectCoords().set(0, 0.15f, -0.05f, 0.30f);
            setRotation(fx.root, quat(0.5f, 1.0f, 0.0f, 0.0f));
        }
        fx.root.updateWorldMatrix(false);
        fx.rootLocal = fx.root.getWorldMatrix();
        assertNotNull("attached root has a local (identity-frame) world matrix", fx.rootLocal);
        if (twins) {
            assertEquals(0.02f, fx.rootLocal[12], 1e-4);
            assertEquals(0.0f, fx.rootLocal[13], 1e-4);
            assertEquals(0.05f, fx.rootLocal[14], 1e-4);
        } else {
            assertEquals(0.15f, fx.rootLocal[12], 1e-4);
            assertEquals(-0.05f, fx.rootLocal[13], 1e-4);
            assertEquals(0.30f, fx.rootLocal[14], 1e-4);
        }

        fx.holder = installHostIndex(
                new SLObjectAvatarInfo[]{fx.avatar},
                new DrawableAvatar[]{host});
        fx.rc = (RenderContext) unsafe().allocateInstance(RenderContext.class);

        // The linkset's control avatar.
        fx.cav = new ControlAvatar(fx.root);
        assertFalse("worn root is not standalone", fx.cav.isStandalone());
        assertEquals("fixture sanity: no constraint scale fixup in play",
                1.0f, fx.cav.getScaleFixup(), 0.0f);
        AvatarSkeleton cavSkel;
        if (twins) {
            // The twins' CONVERGED palette, produced through the
            // production fold machinery: a fresh
            // MeshJointTranslations accumulated with the winning
            // mesh's pelvis override -- the exact values both
            // viewers compose on device (Phoenix CAVSNAP
            // (-0.078, 0, 0.167); Firestorm's override winner
            // {-0.0782247, ~0, 0.167334}) -- then an AvatarSkeleton
            // built from it, as reconcileSkeleton builds it, and
            // installed as the control avatar's skeleton.
            MeshJointTranslations translations = new MeshJointTranslations();
            java.util.Map<SLSkeletonBoneID, float[]> overrides =
                    new java.util.EnumMap<>(SLSkeletonBoneID.class);
            overrides.put(SLSkeletonBoneID.mPelvis,
                    new float[]{-0.0782247f, 0.0f, 0.167334f});
            translations.addMeshOverrides(
                    UUID.fromString("44444444-4444-4444-4444-444444444444"),
                    overrides, 0.0f);
            cavSkel = new AvatarSkeleton(
                    ControlAvatar.defaultShapeParams(), translations, false);
            setField(fx.cav, ControlAvatar.class, "skeleton", cavSkel);
        } else {
            // The avatar-space bind palette (the state build 53's
            // pre-convergence CAVSNAP sample showed: pelvis at a
            // standing avatar's pelvis height).
            cavSkel = fx.cav.getSkeleton();
        }
        assertNotNull(cavSkel);
        cavSkel.UpdateGlobalPositions(new AnimationSkeletonData());
        fx.cavJW = cavSkel.getJointWorldMatrix().clone();

        fx.place = wearerPlacement(fx.hostWorld, fx.hostSkeleton);
        return fx;
    }

    static void closeFixture(WornFixture fx) {
        if (fx != null && fx.holder != null) {
            SpatialIndex.INSTANCE.getInstance().DisableObjectIndex(fx.holder);
        }
    }

    // ---------------- (i) attachment-frame palette (the twins' class) ----------------

    @Test
    public void attachmentFramePaletteLandsAtWearerAnchor() throws Exception {
        WornFixture fx = wornFixture(true);
        try {
            // Fixture validity: the folded palette really is the
            // twins' converged state -- pelvis at the skeleton
            // origin, NOT at a standing avatar's pelvis height.
            float[] palPelvis = jointT(fx.cavJW, SLSkeletonBoneID.mPelvis);
            System.out.println("PLACEMENT (i) palette pelvis=(" + palPelvis[0] + ","
                    + palPelvis[1] + "," + palPelvis[2] + ")");
            assertVecClose("palette pelvis is the twins' converged value",
                    new float[]{-0.0782247f, 0.0f, 0.167334f}, palPelvis, 0.01f);

            // Production composes Firestorm's one composition.
            float[] model = new float[16];
            fx.cav.composeModelMatrix(fx.rc, model);
            assertMatrixEquals("attached model = host * pelvis * attach * rootLocal (restored)",
                    restoredModel(fx), model, 1e-4f);

            // The landed pelvis sits within the attachment-frame
            // local distance of the wearer's pelvis anchor -- the
            // comparison's <= 0.30 m budget for this class (their
            // pelvis locals are 0.167 / 0.083 m from their roots).
            float[] landed = land(model, fx.cavJW, SLSkeletonBoneID.mPelvis);
            float[] wearer = land(fx.place, fx.hostJW, SLSkeletonBoneID.mPelvis);
            float off = distance(landed, wearer);
            System.out.println("PLACEMENT (i) pelvis landed=(" + landed[0] + ","
                    + landed[1] + "," + landed[2] + ") wearer=(" + wearer[0] + ","
                    + wearer[1] + "," + wearer[2] + ") offset=" + off);
            assertTrue("landed pelvis within the attachment-frame local distance "
                    + "of the wearer anchor (" + off + " m)", off <= 0.30f);

            // Under build 54's composition (wearer placement
            // alone), the SAME palette lands displaced by ~ the
            // palette's own pelvis height -- the on-device
            // signature (settled offsets 0.467 / 1.063 m).
            float[] landed54 = land(fx.place, fx.cavJW, SLSkeletonBoneID.mPelvis);
            float off54 = distance(landed54, wearer);
            System.out.println("PLACEMENT (i) build-54 composition offset=" + off54);
            assertTrue("build-54 composition displaces this palette class ("
                    + off54 + " m)", off54 > 0.5f);
        } finally {
            closeFixture(fx);
        }
        System.out.println("PLACEMENT (i) attachment-frame palette lands at wearer anchor OK");
    }

    // ---------------- (ii) avatar-space palette under the restored composition ----------------

    @Test
    public void avatarSpacePaletteUnderRestoredComposition() throws Exception {
        WornFixture fx = wornFixture();
        try {
            // Fixture sanity: the CAV palette really is avatar
            // space -- its pelvis stands at a standing avatar's
            // pelvis height above the feet origin (the audit's
            // CAVSNAP sample: pelvis z ~ 1.07).
            float[] palPelvis = jointT(fx.cavJW, SLSkeletonBoneID.mPelvis);
            System.out.println("PLACEMENT (ii) palette pelvis=(" + palPelvis[0] + ","
                    + palPelvis[1] + "," + palPelvis[2] + ")");
            assertTrue("palette pelvis is at avatar-space pelvis height (z="
                    + palPelvis[2] + ")", palPelvis[2] > 0.9f && palPelvis[2] < 1.25f);

            // Firestorm's own net result for this palette class:
            // the ONE composition, applied unchanged -- production
            // equals it elementwise, and the landed joints are
            // exactly its product (no per-class switch exists to
            // assert anything else with).
            float[] model = new float[16];
            fx.cav.composeModelMatrix(fx.rc, model);
            float[] restored = restoredModel(fx);
            assertMatrixEquals("attached model = host * pelvis * attach * rootLocal (restored)",
                    restored, model, 1e-4f);

            for (SLSkeletonBoneID bone : new SLSkeletonBoneID[]{
                    SLSkeletonBoneID.mPelvis, SLSkeletonBoneID.mKneeLeft}) {
                float[] landed = land(model, fx.cavJW, bone);
                float[] expectedLanding = land(restored, fx.cavJW, bone);
                assertVecClose(bone + " landed = the one composition's product",
                        expectedLanding, landed, 1e-4f);
                // At the joint level that product sits displaced
                // from the wearer's joints by the attach *
                // rootLocal factor -- for this class the
                // compensating frame is carried by the mesh's
                // bind data (palette * invBind), which this
                // joint-level fixture does not sample; build 54's
                // suite measured the same factor from the other
                // side (1.84 / 1.97 m on this fixture).
                float[] wearer = land(fx.place, fx.hostJW, bone);
                float off = distance(landed, wearer);
                System.out.println("PLACEMENT (ii) " + bone + " joint-level offset "
                        + "from wearer under the restored composition = " + off);
                assertTrue(bone + " joint-level landing is the restored "
                        + "composition's product, displaced by the factor ("
                        + off + " m)", off > 0.3f);
                // And the contrast that convicted build 54's
                // premise: under build 54's composition (wearer
                // placement alone) this class lands ON the wearer
                // -- offset 0 -- which is exactly why the audit's
                // fixture read as it did.
                float[] landed54 = land(fx.place, fx.cavJW, bone);
                assertVecClose(bone + " under the build-54 composition lands "
                        + "on the wearer (the audit fixture's reading)",
                        wearer, landed54, 1e-3f);
            }
        } finally {
            closeFixture(fx);
        }
        System.out.println("PLACEMENT (ii) avatar-space palette under restored composition OK");
    }

    // ---------------- (c) the standalone branch is unchanged ----------------

    @Test
    public void standaloneCompositionUnchanged() throws Exception {
        SLObjectPrimInfo root = flaggedPrim(12051, 1);
        LLQuaternion rot = quat((float) (Math.PI / 2.0), 0.0f, 1.0f, 0.0f);
        float[] world = new float[16];
        rot.getInverseMatrix(world, 0);
        world[12] = 10.0f;
        world[13] = 20.0f;
        world[14] = 30.0f;
        root.setWorldMatrix(world);

        ControlAvatar cav = new ControlAvatar(root);
        assertTrue("unattached root is standalone", cav.isStandalone());
        float[] fixup = cav.getPositionFixup();
        assertEquals(0.0f, fixup[0], 0.0f);
        assertEquals(0.0f, fixup[1], 0.0f);
        assertEquals(0.0f, fixup[2], 0.0f);
        assertEquals(1.0f, cav.getScaleFixup(), 0.0f);

        float[] model = new float[16];
        cav.composeModelMatrix(null, model);
        // The build-53 standalone contract (AnimeshControlAvatarTest
        // (g)): translation = root world position (+ zero fixup),
        // rotation = the root's world rotation verbatim (no
        // drawable in the rig, hence no bind shape).
        assertEquals(10.0f, model[12], 1e-4);
        assertEquals(20.0f, model[13], 1e-4);
        assertEquals(30.0f, model[14], 1e-4);
        for (int i = 0; i < 16; i++) {
            if (i == 12 || i == 13 || i == 14) {
                continue;
            }
            assertEquals("standalone model element [" + i + "] unchanged",
                    world[i], model[i], 1e-5);
        }
        System.out.println("PLACEMENT (c) standalone composition unchanged OK");
    }
}
