import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.opengl.Matrix;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.lumiyaviewer.lumiya.render.animesh.ControlAvatar;
import com.lumiyaviewer.lumiya.render.animesh.ControlAvatars;
import com.lumiyaviewer.lumiya.render.avatar.AnimationSkeletonData;
import com.lumiyaviewer.lumiya.render.avatar.AvatarSkeleton;
import com.lumiyaviewer.lumiya.render.avatar.DrawableAvatar;
import com.lumiyaviewer.lumiya.render.avatar.DrawableAvatarStub;
import com.lumiyaviewer.lumiya.render.DrawableStore;
import com.lumiyaviewer.lumiya.render.RenderContext;
import com.lumiyaviewer.lumiya.render.spatial.SpatialIndex;
import com.lumiyaviewer.lumiya.render.spatial.SpatialObjectIndex;
import com.lumiyaviewer.lumiya.slproto.avatar.SLSkeletonBone;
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
 * BUILD 7.1 rig proof (pelvis-anchor-audit.md S18): Avatar
 * Center (point 40) Z placement for a worn animesh.
 *
 * Nessa's device report (2026-12-08 12:03 MST), of a large
 * dinosaur animesh worn at Avatar Center on build 6.9:
 * "Animesh on the avatar center doesn't do its z axis
 * correctly its centered the x and y axis are fine."
 *
 * The trace (S18): point 40 is the only boneless non-HUD
 * attachment point. AvatarSkeleton.updateAttachmentMatrix's
 * bone-null branch builds its frame as T(rootBone.position)
 * -- the root bone's bind height (0,0,1.067) measured from
 * the skeleton origin (the wearer's ground point). But the
 * frame Firestorm places a centre-attached control avatar
 * by is the avatar's own frame -- LLControlAvatar::
 * matchVolumeTransform's joint_pos for point 40 is the
 * mRoot joint's world position, getPositionAgent() itself
 * (llvoavatar.cpp:4772), with the point's own offset (0,0,0)
 * (avatar_lad.xml:451-456). In skeleton space the position
 * agent sits at rootBone.z - pelvisTerm, NOT at rootBone.z:
 * the place-frame translate both consumers compose under
 * (hostWorld * T(-rootBone.pos + pelvisTerm z)) already
 * accounts for the root bone position. So the composed
 * model for a centre-attached animesh comes out as
 * hostWorld * T(0,0,+pelvisTerm) * rootLocal -- pelvisTerm
 * (~0.135 m at default shape) ABOVE Firestorm's placement,
 * in z only (rootBone.x = rootBone.y = 0, so x/y are exact)
 * -- a ground-authored centre pet floats by exactly that
 * term. S17.6 measured this residue and called it
 * negligible; her device report reopens it.
 *
 * The fix (composeModelMatrix, attached branch only): when
 * the resolved point is boneless, the pelvis translate's z
 * drops the pelvisTerm as well (-rootBone.z, not
 * -rootBone.z + pelvisTerm), so the composed model is
 * hostWorld * rootLocal -- Firestorm's placement, exactly.
 * The correction subtracts pelvisTerm itself, so it is
 * self-conditioning: a seated host (parentID != 0) has
 * pelvisTerm == 0 in the same block and keeps today's
 * already-exact composition. Bone-bearing points take the
 * unchanged code path; this suite pins their composition to
 * its pre-fix closed form, element for element.
 *
 * Fixture: a centre-attached animesh root whose local
 * offset is authored the way ground pets are authored --
 * beside the wearer (x 1.20, y 0.25) and down by the
 * avatar-centre height (z = -(rootBone.z - pelvisTerm)) --
 * so under Firestorm's formula its base (the CAV skeleton
 * origin; the fixture geometry's top is 2.6 m above it)
 * lands exactly on the wearer's ground point, horizontally
 * offset. Under the pre-fix composition it floats by
 * pelvisTerm; under the fix it lands on the ground point.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, manifest = Config.NONE)
public class CavCenterPointTest {

    @After
    public void tearDown() {
        ControlAvatars.clearAll();
    }

    // ---------------- fixture machinery (mirrors CavObjWorldSubmitTest) ----------------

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

    static SLObjectPrimInfo flaggedPrim(int localID, int attachIndex,
                                        float px, float py, float pz) throws Exception {
        SLObjectPrimInfo obj = new SLObjectPrimInfo();
        Field uuidField = SLObjectInfo.class.getDeclaredField("uuid");
        uuidField.setAccessible(true);
        uuidField.set(obj, UUID.randomUUID());
        obj.setLocalID(localID);
        PrimVolumeParams v = new PrimVolumeParams();
        v.ExtendedMeshFlags = 1;
        setParams(obj, v);
        obj.setAttachmentID(attachIndex);
        obj.setIsAttachmentAll(true);
        obj.getObjectCoords().set(0, px, py, pz);
        Field rf = SLObjectInfo.class.getDeclaredField("rotation");
        rf.setAccessible(true);
        rf.set(obj, new LLQuaternion(0.0f, 0.0f, 0.0f, 1.0f));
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

    static DrawableAvatar hostDrawable(SLObjectAvatarInfo avatar, AvatarSkeleton skeleton)
            throws Exception {
        sun.misc.Unsafe u = unsafe();
        DrawableAvatar host = (DrawableAvatar) u.allocateInstance(DrawableAvatar.class);
        setField(host, DrawableAvatarStub.class, "avatarObject", avatar);
        setField(host, DrawableAvatar.class, "skeleton", skeleton);
        return host;
    }

    static Object installHostIndex(SLObjectAvatarInfo avatar, DrawableAvatar host)
            throws Exception {
        sun.misc.Unsafe u = unsafe();
        LoadingCache<SLObjectAvatarInfo, DrawableAvatar> cache = CacheBuilder.newBuilder()
                .build(new CacheLoader<SLObjectAvatarInfo, DrawableAvatar>() {
                    @Override
                    public DrawableAvatar load(SLObjectAvatarInfo key) {
                        throw new UnsupportedOperationException("fixture cache");
                    }
                });
        cache.put(avatar, host);
        DrawableStore store = (DrawableStore) u.allocateInstance(DrawableStore.class);
        setField(store, DrawableStore.class, "drawableAvatarCache", cache);
        SpatialObjectIndex index = (SpatialObjectIndex) u.allocateInstance(SpatialObjectIndex.class);
        setField(index, SpatialObjectIndex.class, "drawableStore", store);
        Object holder = new Object();
        SpatialIndex.INSTANCE.getInstance().EnableObjectIndex(index, holder);
        return holder;
    }

    // ---------------- matrix helpers ----------------

    static float[] xform(float[] m, float x, float y, float z) {
        return new float[]{
                m[0] * x + m[4] * y + m[8] * z + m[12],
                m[1] * x + m[5] * y + m[9] * z + m[13],
                m[2] * x + m[6] * y + m[10] * z + m[14]};
    }

    static float[] mul(float[] a, float[] b) {
        float[] out = new float[16];
        Matrix.multiplyMM(out, 0, a, 0, b, 0);
        return out;
    }

    static float pelvisTermOf(AvatarSkeleton skel) {
        return (-skel.getBodySize() / 2.0f) + skel.getPelvisToFoot() + skel.getPelvisOffset();
    }

    static float[] wearerPlacement(float[] hostWorld, AvatarSkeleton skel) {
        float[] place = new float[16];
        System.arraycopy(hostWorld, 0, place, 0, 16);
        SLSkeletonBone rootBone = skel.getRootBone();
        Matrix.translateM(place, 0,
                -rootBone.getPositionX(), -rootBone.getPositionY(),
                -rootBone.getPositionZ() + pelvisTermOf(skel));
        return place;
    }

    static void assertMatrixEquals(String what, float[] expected, float[] actual, float tol) {
        for (int i = 0; i < 16; i++) {
            assertEquals(what + " element [" + i + "]", expected[i], actual[i], tol);
        }
    }

    static class Fixture {
        AvatarSkeleton hostSkeleton;
        SLObjectAvatarInfo avatar;
        float[] hostWorld;
        SLObjectPrimInfo root;
        ControlAvatar cav;
        RenderContext rc;
        Object holder;
        float pelvisTerm;
        SLSkeletonBone rootBone;
    }

    static Fixture fixture(int attachIndex, float px, float py, float pz) throws Exception {
        Fixture fx = new Fixture();
        fx.hostSkeleton = new AvatarSkeleton(
                ControlAvatar.defaultShapeParams(), new MeshJointTranslations(), false);
        fx.hostSkeleton.UpdateGlobalPositions(new AnimationSkeletonData());
        fx.pelvisTerm = pelvisTermOf(fx.hostSkeleton);
        fx.rootBone = fx.hostSkeleton.getRootBone();
        assertNotNull("host skeleton has a root bone", fx.rootBone);

        fx.avatar = avatarFixture(12010);
        LLQuaternion hostRot = new LLQuaternion();
        hostRot.setQuat(0.35f, new LLVector3(0.0f, 0.0f, 1.0f)); // yaw about up
        float[] hostWorld = new float[16];
        Matrix.setIdentityM(hostWorld, 0);
        Matrix.translateM(hostWorld, 0, 100.0f, 50.0f, 20.0f);
        fx.hostWorld = mul(hostWorld, hostRot.getInverseMatrix());
        fx.avatar.setWorldMatrix(fx.hostWorld);
        DrawableAvatar host = hostDrawable(fx.avatar, fx.hostSkeleton);

        fx.root = flaggedPrim(12001, attachIndex, px, py, pz);
        fx.root.setParentID(12010);
        fx.avatar.addChild(fx.root);
        fx.root.updateWorldMatrix(false);
        assertNotNull("attached root has a local world matrix", fx.root.getWorldMatrix());

        fx.holder = installHostIndex(fx.avatar, host);
        fx.rc = (RenderContext) unsafe().allocateInstance(RenderContext.class);
        fx.cav = new ControlAvatar(fx.root);
        assertTrue("worn root is not standalone", !fx.cav.isStandalone());
        assertEquals("fixture sanity: no constraint scale fixup in play",
                1.0f, fx.cav.getScaleFixup(), 0.0f);
        return fx;
    }

    static void closeFixture(Fixture fx) {
        if (fx != null && fx.holder != null) {
            SpatialIndex.INSTANCE.getInstance().DisableObjectIndex(fx.holder);
        }
    }

    // ---------------- the proof ----------------

    @Test
    public void centrePointLandsWhereFirestormPutsIt() throws Exception {
        // Authored local: beside the wearer, down by the
        // avatar-centre height (rootBone.z - pelvisTerm) --
        // the ground-pet authoring for Avatar Center.
        float centreHeight = 1.067f; // replaced below from the fixture skeleton
        Fixture probe = fixture(40, 0.0f, 0.0f, 0.0f);
        float rbZ = probe.rootBone.getPositionZ();
        float pt = probe.pelvisTerm;
        centreHeight = rbZ - pt;
        closeFixture(probe);
        System.out.println("CAVCENTER fixture values: rootBone=("
                + probe.rootBone.getPositionX() + "," + probe.rootBone.getPositionY()
                + "," + rbZ + ") pelvisTerm=" + pt + " centreHeight=" + centreHeight);

        Fixture fx = fixture(40, 1.20f, 0.25f, -centreHeight);
        try {
            // The production attachment matrix for point 40,
            // as the bone-null branch builds it today.
            float[] attachM = fx.hostSkeleton.getAttachmentMatrix$app_debug(40);
            assertNotNull("point 40 has an attachment matrix", attachM);
            System.out.println("CAVCENTER attachM(40) translation=(" + attachM[12] + ","
                    + attachM[13] + "," + attachM[14] + ")");

            // Firestorm's model for the same inputs:
            // mRoot world = position agent (hostWorld) with
            // the root local composed on it.
            float[] firestorm = mul(fx.hostWorld, fx.root.getWorldMatrix());

            // The production composition.
            float[] model = new float[16];
            fx.cav.composeModelMatrix(fx.rc, model);

            // The dinosaur fixture: base at the CAV skeleton
            // origin, top 2.6 m above it. Under Firestorm the
            // base lands on the wearer's ground point (the
            // place frame's origin), horizontally offset.
            float[] place = wearerPlacement(fx.hostWorld, fx.hostSkeleton);
            float[] ground = xform(place, 0.0f, 0.0f, 0.0f);
            float[] baseF = xform(firestorm, 0.0f, 0.0f, 0.0f);
            float[] baseP = xform(model, 0.0f, 0.0f, 0.0f);
            float[] topP = xform(model, 0.0f, 0.0f, 2.6f);
            float[] topF = xform(firestorm, 0.0f, 0.0f, 2.6f);
            System.out.println("CAVCENTER ground=(" + ground[0] + "," + ground[1] + ","
                    + ground[2] + ") baseFirestorm=(" + baseF[0] + "," + baseF[1] + ","
                    + baseF[2] + ") baseProduction=(" + baseP[0] + "," + baseP[1] + ","
                    + baseP[2] + ") delta=(" + (baseP[0] - baseF[0]) + ","
                    + (baseP[1] - baseF[1]) + "," + (baseP[2] - baseF[2]) + ")");

            // Sanity of the fixture itself: Firestorm's base
            // is at ground height (same world z as the ground
            // point under this Y-rotation host).
            assertEquals("fixture: Firestorm base sits at the wearer's ground height",
                    ground[2], baseF[2], 0.01f);

            // THE ASSERTIONS: production == Firestorm,
            // element for element -- no pelvisTerm lift.
            assertMatrixEquals("centre-attached composed model is Firestorm's "
                    + "hostWorld * rootLocal", firestorm, model, 0.0001f);
            assertEquals("base lands at ground height", baseF[2], baseP[2], 0.0001f);
            assertEquals("top lands at Firestorm's height", topF[2], topP[2], 0.0001f);
        } finally {
            closeFixture(fx);
        }
        System.out.println("CAVCENTER centre point lands where Firestorm puts it OK");
    }

    @Test
    public void centrePointSeatedHostUnchanged() throws Exception {
        Fixture fx = fixture(40, 1.20f, 0.25f, -1.0f);
        try {
            fx.avatar.setParentID(999); // seated: pelvisTerm block is off
            float[] firestorm = mul(fx.hostWorld, fx.root.getWorldMatrix());
            float[] model = new float[16];
            fx.cav.composeModelMatrix(fx.rc, model);
            assertMatrixEquals("seated host: centre composition stays "
                    + "hostWorld * rootLocal (as before the fix)", firestorm, model, 0.0001f);
        } finally {
            closeFixture(fx);
        }
        System.out.println("CAVCENTER seated host unchanged OK");
    }

    @Test
    public void pelvisPointCompositionBitIdentical() throws Exception {
        Fixture fx = fixture(10, 0.02f, 0.0f, 0.05f);
        try {
            float[] attachM = fx.hostSkeleton.getAttachmentMatrix$app_debug(10);
            assertNotNull("pelvis attachment matrix exists", attachM);
            // The pre-fix closed form, computed independently:
            // hostWorld * pelvisTranslate * attachM * rootLocal * scale(1).
            float[] expected = wearerPlacement(fx.hostWorld, fx.hostSkeleton);
            expected = mul(expected, attachM);
            expected = mul(expected, fx.root.getWorldMatrix());
            float[] model = new float[16];
            fx.cav.composeModelMatrix(fx.rc, model);
            assertMatrixEquals("pelvis-attached composed model is its pre-fix "
                    + "closed form, element for element", expected, model, 0.0001f);
        } finally {
            closeFixture(fx);
        }
        System.out.println("CAVCENTER pelvis composition bit-identical OK");
    }
}
