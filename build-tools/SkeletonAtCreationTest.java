import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertTrue;

import com.lumiyaviewer.lumiya.render.animesh.ControlAvatar;
import com.lumiyaviewer.lumiya.render.animesh.ControlAvatars;
import com.lumiyaviewer.lumiya.res.executors.PrimComputeExecutor;
import com.lumiyaviewer.lumiya.render.avatar.AvatarSkeleton;
import com.lumiyaviewer.lumiya.slproto.avatar.SLSkeletonBoneID;
import com.lumiyaviewer.lumiya.slproto.messages.ObjectUpdate;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectInfo;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectPrimInfo;
import com.lumiyaviewer.lumiya.slproto.textures.MutableSLTextureEntryFace;
import com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntry;
import com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntryFace;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;

import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * BUILD 53 (structural rebuild, change 2) -- a control avatar's
 * skeleton exists at creation.
 *
 * Builds 45-52 manufactured the control skeleton out of a
 * trigger-gated fold: a ControlAvatar held NO skeleton until
 * buildSkeleton ran, and the build's triggers could all stay
 * silent for a linkset indefinitely (the never-build floating
 * fault, build51-club-analysis.md S3; the build-request audit
 * then showed the build task itself could be GC-lost while its
 * pending latch stayed set). Build 53 removes the state machine:
 * the constructor builds the complete default skeleton -- the
 * standard avatar skeleton, neutral shape, no overrides --
 * synchronously, as Firestorm's LLControlAvatar is a full
 * LLVOAvatar from creation. "Classified, attached, but no
 * skeleton exists" is unrepresentable.
 *
 * This suite proves it under the harshest scheduling condition:
 * the compute executor is PAUSED for the whole creation, so no
 * asynchronous work of any kind can have run. The skeleton must
 * be there anyway, complete, before any mesh data exists (the
 * fixture wires no drawables at all), with nothing pending: the
 * creation skeleton IS the reconciliation of fold version 0.
 *
 * The historical never-build scenario (build 52) is this suite's
 * reason to exist: pre-53, the same construction under a stalled
 * executor left getSkeleton() null forever.
 *
 * Shape-rig gate: constructing a real AvatarSkeleton needs the
 * avatar asset set (like CavSnapProbeTest).
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, manifest = Config.NONE)
public class SkeletonAtCreationTest {

    @After
    public void tearDown() {
        PrimComputeExecutor.getInstance().resume();
        ControlAvatars.clearAll();
    }

    static void setUuid(SLObjectInfo obj, UUID uuid) throws Exception {
        Field f = SLObjectInfo.class.getDeclaredField("uuid");
        f.setAccessible(true);
        f.set(obj, uuid);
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

    static byte[] extraParamsBlob(int flags) {
        ByteBuffer blob = ByteBuffer.allocate(1 + 2 + 4 + 4);
        blob.order(ByteOrder.LITTLE_ENDIAN);
        blob.put((byte) 1);
        blob.putShort((short) 112);
        blob.putInt(4);
        blob.putInt(flags);
        return blob.array();
    }

    static ObjectUpdate.ObjectData fullUpdate(UUID uuid, int localID, int parentID, int flags) {
        ObjectUpdate.ObjectData d = new ObjectUpdate.ObjectData();
        d.ID = localID;
        d.FullID = uuid;
        d.ParentID = parentID;
        d.UpdateFlags = 0;
        d.State = 0;
        d.Scale = new LLVector3(1.0f, 1.0f, 1.0f);
        d.Text = new byte[0];
        d.TextColor = new byte[4];
        d.NameValue = new byte[0];
        d.ExtraParams = extraParamsBlob(flags);
        d.ObjectData = new byte[60];
        d.TextureEntry = textureEntry().packByteArray();
        return d;
    }

    static SLObjectPrimInfo flaggedRoot(int localID) throws Exception {
        SLObjectPrimInfo root = new SLObjectPrimInfo();
        root.ApplyObjectUpdate(fullUpdate(UUID.randomUUID(), localID, 0, 1));
        assertTrue("fixture sanity: root records the ANIMATED flag", root.isAnimatedObject());
        return root;
    }

    static int intFieldOf(ControlAvatar cav, String name) throws Exception {
        Field f = ControlAvatar.class.getDeclaredField(name);
        f.setAccessible(true);
        if (f.getType() == AtomicInteger.class) {
            return ((AtomicInteger) f.get(cav)).get();
        }
        return f.getInt(cav);
    }

    @Test
    public void skeletonExistsAndIsCompleteAtConstruction() throws Exception {
        // No asynchronous work may run: if the skeleton depended
        // on an executor task in ANY way, it could not exist here.
        PrimComputeExecutor.getInstance().pause();
        try {
            SLObjectPrimInfo root = flaggedRoot(9601);
            ControlAvatar cav = ControlAvatars.forObject(root);
            assertNotNull("a control avatar exists for the flagged root", cav);

            AvatarSkeleton skel = cav.getSkeleton();
            assertNotNull("the skeleton exists at construction, before any mesh data",
                    skel);
            assertTrue("the built predicate agrees from the first ask",
                    cav.isSkeletonBuilt());

            // Complete: the standard avatar skeleton, not a stub.
            assertNotNull("pelvis bone present",
                    skel.getBones().get(SLSkeletonBoneID.mPelvis));
            assertNotNull("chest bone present",
                    skel.getBones().get(SLSkeletonBoneID.mChest));
            assertNotNull("head bone present",
                    skel.getBones().get(SLSkeletonBoneID.mHead));
            assertNotNull("pelvis is an animated (palette) bone",
                    skel.getAnimatedBone(SLSkeletonBoneID.mPelvis.getAnimatedIndex()));
            assertNotNull("head is an animated (palette) bone",
                    skel.getAnimatedBone(SLSkeletonBoneID.mHead.getAnimatedIndex()));
            assertTrue("pelvis-to-foot is a real avatar measurement: "
                    + skel.getPelvisToFoot(), skel.getPelvisToFoot() > 0.0f);
            assertTrue("body size is a real avatar measurement: "
                    + skel.getBodySize(), skel.getBodySize() > 0.0f);
            assertTrue("joint world matrix covers bones + attachment points",
                    skel.getJointWorldMatrix().length
                            >= (SLSkeletonBoneID.VALUES.length + 47) * 16);
            assertEquals("no joint overrides at creation (the default state)",
                    0.0f, skel.getPelvisOffset(), 0.0f);

            // Nothing is pending: the creation skeleton is the
            // applied reconciliation of the empty fold, version 0.
            assertEquals("fold version at creation", 0,
                    intFieldOf(cav, "riggedMeshesVersion"));
            assertEquals("applied version at creation", 0,
                    intFieldOf(cav, "lastReconciledVersion"));

            // A second linkset's control avatar gets its OWN
            // skeleton instance (no shared/static skeleton).
            SLObjectPrimInfo root2 = flaggedRoot(9602);
            ControlAvatar cav2 = ControlAvatars.forObject(root2);
            assertNotNull(cav2);
            assertNotNull(cav2.getSkeleton());
            assertNotSame("each control avatar owns its skeleton",
                    skel, cav2.getSkeleton());
        } finally {
            PrimComputeExecutor.getInstance().resume();
        }
        System.out.println("BUILD53 skeleton-at-creation: complete default skeleton "
                + "under a paused executor, nothing pending OK");
    }
}
