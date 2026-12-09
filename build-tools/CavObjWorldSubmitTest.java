import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.opengl.Matrix;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.lumiyaviewer.lumiya.render.MatrixStack;
import com.lumiyaviewer.lumiya.render.RenderContext;
import com.lumiyaviewer.lumiya.render.animesh.ControlAvatar;
import com.lumiyaviewer.lumiya.render.animesh.ControlAvatars;
import com.lumiyaviewer.lumiya.render.avatar.AnimationSkeletonData;
import com.lumiyaviewer.lumiya.render.avatar.AvatarSkeleton;
import com.lumiyaviewer.lumiya.render.avatar.DrawableAvatar;
import com.lumiyaviewer.lumiya.render.avatar.DrawableAvatarStub;
import com.lumiyaviewer.lumiya.render.DrawableStore;
import com.lumiyaviewer.lumiya.render.shaders.PrimProgram;
import com.lumiyaviewer.lumiya.render.shaders.RiggedMeshProgram30;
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
import java.lang.reflect.Field;
import java.util.UUID;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/**
 * BUILD 68 rig proof (pelvis-anchor-audit.md S17): the CAV
 * objWorld submission.
 *
 * The convicted fault, in one paragraph: on the GL30 path the
 * rigged program's uObjWorldMatrix is uploaded ONCE, by
 * RenderContext.setupRiggedMeshProgram, from the objWorld stack
 * top at setup time; DrawablePrim.DrawRigged30 never re-applies
 * it. ControlAvatar.drawPrim is the one caller that changes the
 * stack top between setup and draw -- it composes the attached
 * model (host world * pelvis translate * attachment matrix *
 * root local * scale fixup) and pushes it -- so until build 68
 * the shader skinned every control-avatar palette under the
 * setup-time frame. For a worn animesh that frame is the
 * wearer's pelvis-translated placement (DrawableAvatar.Draw
 * pushes the avatar's world matrix; drawParts translates the
 * stack top in place by the pelvis translate; the attachments
 * draw runs under the result -- the place frame), and the
 * composed model differs from it by exactly the attachment
 * matrix * root local: the attachment placement. Dropping that
 * factor roots the animesh's skeleton at the wearer's ground
 * point (the place origin) instead of hanging it on the
 * attachment point ~0.92 m above, so the whole body sits on
 * the ground between her feet -- Nessa's report of 2026-12-08
 * 10:31 MST, and her dating of it to the skeleton-separation
 * builds (45/46/51): the wearer-skeleton path's model genuinely
 * is the setup-time frame, so placement came for free before
 * the separation; the separated path kept the submit discipline
 * while its model became a different matrix that was composed
 * (and probed) but never submitted.
 *
 * This suite proves the fix at the seams the rig can drive:
 *
 *  (a) SUBMISSION SEQUENCE, replayed on a production MatrixStack
 *      with the production composition: push the wearer placement
 *      and apply drawParts' pelvis translate -> the setup-time
 *      capture is the place frame itself (the pre-fix submitted
 *      frame), under which the palette's pelvis lands ~a pelvis
 *      height below the wearer's anchor; push the composed model
 *      and call production's applyComposedModelToProgram$app_debug
 *      (drawPrim's build-68 step) -> the applied matrix is the
 *      composed model,
 *      element for element.
 *
 *  (b) CONSEQUENCE, on the twins-class worn fixture (the
 *      Kathryn class: pelvis point, converged palette pelvis at
 *      (-0.078, 0, 0.167)): under the pre-fix submitted frame the
 *      palette's pelvis lands ~a pelvis height below the
 *      wearer's pelvis anchor (the place-frame host pelvis) and
 *      the animesh's skeleton origin sits at the wearer's ground
 *      point; under the applied (composed) frame the pelvis
 *      lands within the attachment-frame local distance of the
 *      anchor, the PlacementTest budget, and the skeleton
 *      origin lifts by ~the attachment height.
 *
 * Fixture machinery mirrors PlacementTest (the twins variant).
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, manifest = Config.NONE)
public class CavObjWorldSubmitTest {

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
        for (Class<?> c = cls; c != null; c = c.getSuperclass()) {
            try {
                Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                f.set(target, value);
                return;
            } catch (NoSuchFieldException ignored) {
            }
        }
        throw new NoSuchFieldException(name);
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

    // ---------------- matrix helpers (mirror PlacementTest) ----------------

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

    // ---------------- the twins worn fixture (mirrors PlacementTest) ----------------

    static class WornFixture {
        AvatarSkeleton hostSkeleton;
        SLObjectAvatarInfo avatar;
        float[] hostWorld;
        int attachIndex;
        float[] attachMatrix;
        SLObjectPrimInfo root;
        ControlAvatar cav;
        RenderContext rc;
        Object holder;
        float[] hostJW;
        float[] cavJW;
        float[] place;
    }

    static WornFixture wornFixture() throws Exception {
        WornFixture fx = new WornFixture();
        fx.hostSkeleton = new AvatarSkeleton(
                ControlAvatar.defaultShapeParams(), new MeshJointTranslations(), false);
        fx.hostSkeleton.UpdateGlobalPositions(new AnimationSkeletonData());
        fx.hostJW = fx.hostSkeleton.getJointWorldMatrix();

        // The twins' class: worn on the PELVIS point (attachid 10).
        fx.attachIndex = 10;
        fx.attachMatrix = fx.hostSkeleton.getAttachmentMatrix$app_debug(10);
        assertNotNull("pelvis attachment point exists", fx.attachMatrix);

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

        // Worn linkset root on the pelvis point.
        fx.root = flaggedPrim(12001, 1);
        fx.root.setParentID(12010);
        fx.root.setAttachmentID(fx.attachIndex);
        fx.root.setIsAttachmentAll(true);
        fx.avatar.addChild(fx.root);
        fx.root.getObjectCoords().set(0, 0.02f, 0.0f, 0.05f);
        setRotation(fx.root, quat(0.2f, 1.0f, 0.0f, 0.0f));
        fx.root.updateWorldMatrix(false);
        assertNotNull("attached root has a local world matrix", fx.root.getWorldMatrix());

        fx.holder = installHostIndex(
                new SLObjectAvatarInfo[]{fx.avatar},
                new DrawableAvatar[]{host});
        fx.rc = (RenderContext) unsafe().allocateInstance(RenderContext.class);

        fx.cav = new ControlAvatar(fx.root);
        assertTrue("worn root is not standalone", !fx.cav.isStandalone());
        assertEquals("fixture sanity: no constraint scale fixup in play",
                1.0f, fx.cav.getScaleFixup(), 0.0f);

        // The twins' CONVERGED palette, through the production
        // fold machinery (as in PlacementTest): pelvis override
        // (-0.0782247, ~0, 0.167334) -- the admitted winner both
        // viewers compose on device.
        MeshJointTranslations translations = new MeshJointTranslations();
        java.util.Map<SLSkeletonBoneID, float[]> overrides =
                new java.util.EnumMap<>(SLSkeletonBoneID.class);
        overrides.put(SLSkeletonBoneID.mPelvis,
                new float[]{-0.0782247f, 0.0f, 0.167334f});
        translations.addMeshOverrides(
                UUID.fromString("44444444-4444-4444-4444-444444444444"),
                overrides, 0.0f);
        AvatarSkeleton cavSkel = new AvatarSkeleton(
                ControlAvatar.defaultShapeParams(), translations, false);
        setField(fx.cav, ControlAvatar.class, "skeleton", cavSkel);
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

    /** A RenderContext shell carrying a real objWorld stack and a
     *  rigged program shell with a sentinel uniform location, for
     *  the submission seam. */
    static RenderContext submitContext(MatrixStack stack) throws Exception {
        sun.misc.Unsafe u = unsafe();
        RenderContext rc = (RenderContext) u.allocateInstance(RenderContext.class);
        setField(rc, RenderContext.class, "objWorldMatrix", stack);
        setField(rc, RenderContext.class, "hasGL20", Boolean.TRUE);
        RiggedMeshProgram30 program =
                (RiggedMeshProgram30) u.allocateInstance(RiggedMeshProgram30.class);
        setField(program, PrimProgram.class, "uObjWorldMatrix", Integer.valueOf(7));
        setField(rc, RenderContext.class, "currentRiggedMeshProgram", program);
        return rc;
    }

    // ---------------- the proof ----------------

    @Test
    public void composedModelIsWhatTheDrawSubmits() throws Exception {
        WornFixture fx = wornFixture();
        try {
            // Fixture validity: the folded palette is the twins'
            // converged state -- pelvis at the skeleton origin,
            // NOT at a standing avatar's pelvis height.
            float[] palPelvis = jointT(fx.cavJW, SLSkeletonBoneID.mPelvis);
            assertVecClose("palette pelvis is the twins' converged value",
                    new float[]{-0.0782247f, 0.0f, 0.167334f}, palPelvis, 0.01f);

            // The production composition (the probe's matrix).
            float[] model = new float[16];
            fx.cav.composeModelMatrix(fx.rc, model);
            float[] hostPal = jointT(fx.hostJW, SLSkeletonBoneID.mPelvis);
            float[] anchorHw = land(fx.hostWorld, fx.hostJW, SLSkeletonBoneID.mPelvis);
            System.out.println("CAVSUBMIT diag hostJW pelvis=(" + hostPal[0] + "," + hostPal[1]
                    + "," + hostPal[2] + ") placeT=(" + fx.place[12] + "," + fx.place[13]
                    + "," + fx.place[14] + ") hostWorldT=(" + fx.hostWorld[12] + ","
                    + fx.hostWorld[13] + "," + fx.hostWorld[14] + ") anchorUnderHostWorld=("
                    + anchorHw[0] + "," + anchorHw[1] + "," + anchorHw[2] + ")");
            // (a) Replay the submission sequence on a production
            // MatrixStack, step for step as production runs it:
            // DrawableAvatar.Draw pushes the avatar's world
            // matrix; drawParts then translates the stack top IN
            // PLACE by the pelvis translate (glObjWorldTranslatef)
            // and DrawableAttachments.Draw runs under the result
            // -- the place frame; DrawableObject.Draw calls
            // drawPrim BEFORE pushing the object's own world
            // matrix, so setupRiggedMeshProgram captures the
            // place frame into uObjWorldMatrix at setup time.
            MatrixStack stack = new MatrixStack();
            stack.glPushAndMultMatrixf(fx.hostWorld, 0);
            com.lumiyaviewer.lumiya.slproto.avatar.SLSkeletonBone rootBone =
                    fx.hostSkeleton.getRootBone();
            float pelvisTerm = (-fx.hostSkeleton.getBodySize() / 2.0f)
                    + fx.hostSkeleton.getPelvisToFoot() + fx.hostSkeleton.getPelvisOffset();
            Matrix.translateM(stack.getMMatrix(), stack.getMTop(),
                    -rootBone.getPositionX(), -rootBone.getPositionY(),
                    -rootBone.getPositionZ() + pelvisTerm);
            float[] setupCapture = new float[16];
            stack.getMatrix(setupCapture, 0);
            assertMatrixEquals("setup-time capture is the place frame "
                    + "(host world * pelvis translate)", fx.place, setupCapture, 0.0001f);

            // The wearer's pelvis anchor: where the wearer's own
            // pelvis joint lands under that same submitted frame
            // (the wearer path's model IS the place frame) --
            // GEOM's hostjoint on device. The animesh's pelvis
            // must land here to read as attached.
            float[] wearerAnchor = land(setupCapture, fx.hostJW, SLSkeletonBoneID.mPelvis);

            // Under the pre-fix submitted frame, the palette's
            // pelvis lands ~a pelvis height BELOW the anchor:
            // the place frame carries no attachment factor, so
            // the animesh's skeleton origin sits at the wearer's
            // ground point (the place origin) instead of at the
            // attachment point -- the body on the ground between
            // her feet, exactly as reported since the skeleton
            // separation.
            float[] pelvisPreFix = land(setupCapture, fx.cavJW, SLSkeletonBoneID.mPelvis);
            float anchorDistPre = distance(pelvisPreFix, wearerAnchor);
            System.out.println("CAVSUBMIT pre-fix pelvis landed=(" + pelvisPreFix[0] + ","
                    + pelvisPreFix[1] + "," + pelvisPreFix[2]
                    + ") dist-to-wearer-anchor=" + anchorDistPre);
            assertTrue("pre-fix frame leaves the animesh pelvis ~a pelvis height "
                    + "below the wearer's anchor (" + anchorDistPre + " m)",
                    anchorDistPre > 0.7f);

            // drawPrim then pushes the composed model; build 68's
            // step applies the program's objWorld uniform from the
            // new stack top. The applied matrix is the composed
            // model, element for element.
            stack.glPushAndLoadMatrixf(model, 0);
            RenderContext rcSubmit = submitContext(stack);
            float[] applied = ControlAvatar.applyComposedModelToProgram$app_debug(rcSubmit);
            assertMatrixEquals("applied objWorld is the composed model",
                    model, applied, 0.0f);

            // (b) Consequence: under the applied frame the
            // palette's pelvis lands at the wearer's anchor,
            // within the PlacementTest budget for this class,
            // and the animesh's skeleton origin lifts from the
            // place origin (the wearer's ground point) to the
            // attachment point -- the ~0.92 m the attachment
            // matrix carries and the pre-fix submission dropped.
            float[] pelvisPostFix = land(applied, fx.cavJW, SLSkeletonBoneID.mPelvis);
            float anchorDistPost = distance(pelvisPostFix, wearerAnchor);
            float[] originPreFix = new float[]{setupCapture[12], setupCapture[13], setupCapture[14]};
            float[] originPostFix = new float[]{applied[12], applied[13], applied[14]};
            float originLift = distance(originPreFix, originPostFix);
            System.out.println("CAVSUBMIT post-fix pelvis landed=(" + pelvisPostFix[0] + ","
                    + pelvisPostFix[1] + "," + pelvisPostFix[2]
                    + ") dist-to-wearer-anchor=" + anchorDistPost
                    + " skeleton-origin-lift=" + originLift);
            assertTrue("post-fix frame lands the animesh pelvis at the wearer's "
                    + "anchor (" + anchorDistPost + " m)", anchorDistPost <= 0.30f);
            assertTrue("the submitted-frame change lifts the animesh's skeleton "
                    + "origin by ~the attachment height (" + originLift + " m)",
                    originLift > 0.7f);
        } finally {
            closeFixture(fx);
        }
        System.out.println("CAVSUBMIT composed model is what the draw submits OK");
    }
}
