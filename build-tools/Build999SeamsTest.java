import static org.junit.Assert.*;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import java.lang.reflect.Field;
import java.nio.file.*;
import java.util.*;
import com.lumiyaviewer.lumiya.render.animesh.ControlAvatar;
import com.lumiyaviewer.lumiya.render.animesh.ControlAvatars;
import com.lumiyaviewer.lumiya.render.avatar.AvatarSkeleton;
import com.lumiyaviewer.lumiya.slproto.avatar.SLSkeletonBoneID;
import com.lumiyaviewer.lumiya.slproto.mesh.MeshJointTranslations;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectInfo;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectPrimInfo;
import com.lumiyaviewer.lumiya.slproto.prims.PrimDrawParams;
import com.lumiyaviewer.lumiya.slproto.prims.PrimVolumeParams;
import com.lumiyaviewer.lumiya.slproto.textures.MutableSLTextureEntryFace;
import com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntry;
import com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntryFace;

/* BUILD 9.99: placed animesh character float — pelvis POS key
 * replace parity (CAV-scoped) + placed pelvis_offset application.
 * Rig only; device verdict pending. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, manifest = Config.NONE)
public class Build999SeamsTest {
    @After public void tearDown() { ControlAvatars.clearAll(); }

    private static String src(String p) throws Exception {
        return new String(Files.readAllBytes(Paths.get(
            "../app/src/main/java/com/lumiyaviewer/lumiya/" + p)), "UTF-8");
    }

    static SLObjectPrimInfo prim(int localID, int flags) throws Exception {
        SLObjectPrimInfo obj = new SLObjectPrimInfo();
        Field uf = SLObjectInfo.class.getDeclaredField("uuid");
        uf.setAccessible(true);
        uf.set(obj, UUID.randomUUID());
        obj.setLocalID(localID);
        MutableSLTextureEntryFace m = new MutableSLTextureEntryFace(-1);
        m.setRGBA(0);
        m.setTextureID(UUID.randomUUID());
        m.setRepeatU(1.0f);
        m.setRepeatV(1.0f);
        SLTextureEntryFace f = SLTextureEntryFace.create(m);
        SLTextureEntryFace[] faces = new SLTextureEntryFace[32];
        for (int i = 0; i < 8; i++) faces[i] = f;
        PrimVolumeParams v = new PrimVolumeParams();
        v.ExtendedMeshFlags = flags;
        v.ExtendedMeshFlagsPresent = true;
        Field pf = SLObjectInfo.class.getDeclaredField("primDrawParams");
        pf.setAccessible(true);
        pf.set(obj, new PrimDrawParams(v, SLTextureEntry.create(f, faces)));
        Field af = SLObjectInfo.class.getDeclaredField("animatedObjectFlag");
        af.setAccessible(true);
        af.setBoolean(obj,
            (flags & PrimVolumeParams.EXTENDED_MESH_ANIMATED_FLAG) != 0);
        return obj;
    }

    @Test public void placedPelvisOffsetApplied() throws Exception {
        // Firestorm: getRenderPosition adds winning pelvis_offset
        // to placed CAV skeleton origin z (llviewerobject.cpp
        // 4963-4973 -> llcontrolavatar.cpp 207,246). Phoenix
        // folded it and never applied it: float = -p.
        SLObjectPrimInfo root = prim(9001, 1);
        float[] world = new float[16];
        world[0] = world[5] = world[10] = world[15] = 1.0f;
        world[12] = 10.0f; world[13] = 20.0f; world[14] = 30.0f;
        root.setWorldMatrix(world);
        ControlAvatar cav = new ControlAvatar(root);
        MeshJointTranslations fold = new MeshJointTranslations();
        fold.jointTranslations.put(SLSkeletonBoneID.mPelvis,
            new float[]{0f, 0f, 0.95f});
        fold.pelvisOffset = -0.8f;
        // AvatarSkeleton construction needs base-avatar assets
        // (known asset-failure class in this rig); compose only
        // reads getPelvisOffset(), so allocate + set the field.
        sun.misc.Unsafe unsafe = null;
        for (Field f : sun.misc.Unsafe.class.getDeclaredFields()) {
            if (f.getType() == sun.misc.Unsafe.class) {
                f.setAccessible(true);
                unsafe = (sun.misc.Unsafe) f.get(null);
            }
        }
        AvatarSkeleton skel =
            (AvatarSkeleton) unsafe.allocateInstance(AvatarSkeleton.class);
        Field pf2 = AvatarSkeleton.class.getDeclaredField("pelvisOffset");
        pf2.setAccessible(true);
        pf2.setFloat(skel, fold.pelvisOffset);
        Field sf = ControlAvatar.class.getDeclaredField("skeleton");
        sf.setAccessible(true);
        sf.set(cav, skel);
        float[] model = new float[16];
        cav.composeModelMatrix(null, model);
        assertEquals(10.0f, model[12], 1e-4);
        assertEquals(20.0f, model[13], 1e-4);
        assertEquals("placed pelvis_offset applied to model z",
            29.2f, model[14], 1e-4);
    }

    @Test public void pelvisKeyReplaceParity() {
        // Override P=0.95, idle pelvis key k=1.0 full claim:
        // producer animPos=k (mPelvis exempt), local was P+k.
        // Parity: animPos -= W*base => local = P+(k-P) = k.
        int idx = SLSkeletonBoneID.mPelvis.getAnimatedIndex();
        float[] off = new float[532];
        off[idx * 4 + 2] = 1.0f;
        off[idx * 4 + 3] = 1.0f;
        assertTrue(ControlAvatar.applyCavPelvisKeyParity(
            off, idx, 0f, 0f, 0.95f));
        assertEquals(0.05f, off[idx * 4 + 2], 1e-6);
        assertEquals("local = key", 1.0f, 0.95f + off[idx * 4 + 2], 1e-6);
        // Pelvis-zero base (machine): unchanged.
        float[] off2 = new float[532];
        off2[idx * 4 + 2] = 1.0f;
        off2[idx * 4 + 3] = 1.0f;
        assertTrue(ControlAvatar.applyCavPelvisKeyParity(
            off2, idx, 0f, 0f, 0f));
        assertEquals(1.0f, off2[idx * 4 + 2], 1e-6);
        // Partial claim W=0.5, animPos=0.5k: subtract 0.5*base,
        // matching non-pelvis producer algebra exactly.
        float[] off3 = new float[532];
        off3[idx * 4 + 2] = 0.5f;
        off3[idx * 4 + 3] = 0.5f;
        assertTrue(ControlAvatar.applyCavPelvisKeyParity(
            off3, idx, 0f, 0f, 0.95f));
        assertEquals(0.5f - 0.475f, off3[idx * 4 + 2], 1e-6);
        // No claim: no-op.
        float[] off4 = new float[532];
        assertFalse(ControlAvatar.applyCavPelvisKeyParity(
            off4, idx, 0f, 0f, 0.95f));
        assertEquals(0f, off4[idx * 4 + 2], 0f);
    }

    @Test public void sourcePins() throws Exception {
        String cav = src("render/animesh/ControlAvatar.java");
        assertTrue(cav.contains("applyCavPelvisKeyParity"));
        assertTrue(cav.contains("BUILD 9.99"));
        // Avatar producer exemption untouched (wearer fence):
        // mPelvis still exempt from base subtraction there; the
        // correction is CAV-scoped in composeSkeleton.
        String anim = src("render/avatar/AnimationData.java");
        assertTrue(anim.contains(
            "skeletonBone.getBoneID() != SLSkeletonBoneID.mPelvis"));
        // No dev tools re-added.
        assertFalse(cav.contains("DevScan"));
        assertFalse(cav.contains("lumiya-dev-scans"));
    }
}
