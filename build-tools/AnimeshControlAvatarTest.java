import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

import android.opengl.Matrix;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;

import com.lumiyaviewer.lumiya.render.DrawableObject;
import com.lumiyaviewer.lumiya.render.DrawableStore;
import com.lumiyaviewer.lumiya.render.RenderContext;
import com.lumiyaviewer.lumiya.render.animesh.ControlAvatar;
import com.lumiyaviewer.lumiya.render.animesh.ControlAvatars;
import com.lumiyaviewer.lumiya.render.avatar.DrawableAttachments;
import com.lumiyaviewer.lumiya.render.avatar.DrawableAvatar;
import com.lumiyaviewer.lumiya.render.avatar.DrawableAvatarStub;
import com.lumiyaviewer.lumiya.render.spatial.SpatialIndex;
import com.lumiyaviewer.lumiya.render.spatial.SpatialObjectIndex;
import com.lumiyaviewer.lumiya.render.drawable.DrawablePrim;
import com.lumiyaviewer.lumiya.render.avatar.AnimationData;
import com.lumiyaviewer.lumiya.render.avatar.AnimationSequenceInfo;
import com.lumiyaviewer.lumiya.render.avatar.AnimationSkeletonData;
import com.lumiyaviewer.lumiya.render.avatar.AvatarSkeleton;
import com.lumiyaviewer.lumiya.res.anim.AnimationCache;
import com.lumiyaviewer.lumiya.render.avatar.AvatarVisualState;
import com.lumiyaviewer.lumiya.slproto.SLMessage;
import com.lumiyaviewer.lumiya.slproto.SLParcelInfo;
import com.lumiyaviewer.lumiya.slproto.avatar.SLSkeletonBone;
import com.lumiyaviewer.lumiya.slproto.avatar.SLSkeletonBoneID;
import com.lumiyaviewer.lumiya.slproto.mesh.MeshJointTranslations;
import com.lumiyaviewer.lumiya.slproto.messages.ObjectAnimation;
import com.lumiyaviewer.lumiya.slproto.messages.SLMessageFactory;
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

/**
 * ANIMESH (unified4) rig tests: the Firestorm control-avatar port at
 * every boundary the rig can reach.
 *
 *  (a) Detection: an extra-params blob carrying the extended-mesh
 *      block (type 0x70) parses into PrimVolumeParams.ExtendedMeshFlags,
 *      a fixture object wearing those params reports
 *      SLObjectInfo.isAnimatedObject(), neighbouring blocks in the
 *      same blob are undisturbed, and the flags participate in
 *      params equality (they are pooled, so a flag change must break
 *      identity).
 *  (b) Message: SLMessageFactory.CreateByID(30) yields ObjectAnimation
 *      and its payload codec round-trips sender + animation list
 *      (receive-side layout: the dispatcher consumes the ID header,
 *      exactly as for AvatarAnimation).
 *  (c) Resolution: the linkset union with max sequence ID winning
 *      (Firestorm updateAnimations semantics), as a pure function.
 *  (d) Registry + diff lifecycle: control avatar creation keyed on
 *      the flagged root, animated-volume membership (root always,
 *      children only when flagged), start / resequence-by-max /
 *      stop transitions of ControlAvatar.updateAnimations, and
 *      teardown on root death and on flag clear.
 *  (e) Posed control skeleton (asset-complete rig): a synthetic
 *      animation seeded into the AnimationCache's strong results is
 *      delivered synchronously through the real AvatarAnimationState
 *      callback path; the control skeleton builds on the real
 *      PrimComputeExecutor; one production runAnimations pass poses
 *      mHead off its bind position while mPelvis stays put.
 *  (f) Quaternion pinning: getUnscaledQuaternion strips scale, and
 *      LLQuaternion.setMul(obj, bind) composes as bind*obj in matrix
 *      space -- the order composeModelMatrix relies on for
 *      Firestorm's bind_rot * obj_rot.
 *  (g) Standalone model matrix: translation = root world position
 *      (+ zero fixup), rotation = the root's world rotation when no
 *      bind shape is present.
 *  (h) BUILD 37 worn linkset: an animesh-flagged linkset attached
 *      to an avatar resolves its control avatar (root and flagged
 *      child, same instance), and ObjectAnimation messages routed
 *      through a real SLParcelInfo are STORED on the worn objects
 *      (animation versions move), consumed by the control avatar
 *      (it plays, union max-sequence), while the host avatar's own
 *      animation state stays byte-identical before/after -- the
 *      animesh is self-contained; the wearer contributes nothing.
 *  (i) BUILD 37 transitions: attach does NOT tear the control
 *      avatar down -- the SAME instance survives attach and detach
 *      (Firestorm keeps the LLControlAvatar across both).
 *  (j) BUILD 37 worn-animesh draw resolution: a worn animesh prim
 *      resolves exactly one draw path -- its linkset's control
 *      avatar, via the production routing seam
 *      (DrawableAttachments.controlAvatarFor) -- never the wearer's
 *      skeleton; an ordinary rigged attachment resolves null there
 *      (wearer path). Collection is unchanged: both land in
 *      DrawableAttachments' rigged list, which Draw partitions.
 *      A rezzed flagged root still resolves its control avatar.
 *  (k) BUILD 37 flat-fold fix: a skeleton swap with
 *      runningAnimations == null (animation stream not yet
 *      signaled) composes the fresh skeleton to bind pose in the
 *      swap's own runAnimations call -- the palette a first draw
 *      would upload equals the bind palette, never the all-zero
 *      array a fresh AvatarSkeleton is born with.
 *  (l) BUILD 39 attachment anchor: a WORN animesh's control-avatar
 *      model matrix must be the attachment point's world transform
 *      composed with the root's local transform --
 *      hostWorld * pelvisTranslate * attachmentMatrix * rootLocal,
 *      the same composition DrawableAvatar.drawParts +
 *      DrawableAttachments.Draw apply to ordinary attachments --
 *      for both a remote host avatar and the focal (own) avatar
 *      host-world path. Nessa's build-37 verdict: the worn animesh
 *      rendered at her FEET, i.e. the anchor resolved to the
 *      skeleton origin instead of the attachment point. After
 *      detach, the same control avatar must compose the standalone
 *      (rezzed) placement again.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class AnimeshControlAvatarTest {

    @After
    public void tearDown() {
        ControlAvatars.clearAll();
    }

    // ---------------- fixtures ----------------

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
        // BUILD 45: the fixture stands in for a parse of the object's
        // own update data carrying these params, so it must also
        // record the ANIMATED flag exactly as ApplyObjectUpdate's
        // recordAnimatedObjectFlag does -- isAnimatedObject() now
        // reads the recorded field, never the installed params.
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

    static ObjectAnimation animMsg(UUID sender, UUID[] anims, int[] seqs) {
        ObjectAnimation msg = new ObjectAnimation();
        msg.Sender_Field.ID = sender;
        for (int i = 0; i < anims.length; i++) {
            ObjectAnimation.AnimationList e = new ObjectAnimation.AnimationList();
            e.AnimID = anims[i];
            e.AnimSequenceID = seqs[i];
            msg.AnimationList_Fields.add(e);
        }
        return msg;
    }

    // ---------------- (a) detection ----------------

    @Test
    public void extendedMeshFlagDetection() throws Exception {
        // Blob: [sculpt block (type 48, 17-byte payload)] [extended
        // mesh block (type 112, 4-byte payload)], little-endian.
        UUID sculptID = UUID.randomUUID();
        ByteBuffer blob = ByteBuffer.allocate(1 + 2 + 4 + 17 + 2 + 4 + 4);
        blob.order(ByteOrder.LITTLE_ENDIAN);
        blob.put((byte) 2);
        blob.putShort((short) 48);
        blob.putInt(17);
        blob.order(ByteOrder.BIG_ENDIAN);
        blob.putLong(sculptID.getMostSignificantBits());
        blob.putLong(sculptID.getLeastSignificantBits());
        blob.order(ByteOrder.LITTLE_ENDIAN);
        blob.put((byte) 5); // sculpt type mesh
        blob.putShort((short) 112);
        blob.putInt(4);
        blob.putInt(1); // ANIMATED flag
        blob.flip();

        PrimVolumeParams volume = new PrimVolumeParams();
        volume.unpackExtraParams(blob);
        assertEquals("extended mesh flags parsed", 1, volume.ExtendedMeshFlags);
        assertEquals("neighbouring sculpt block undisturbed", sculptID, volume.SculptID);

        SLObjectPrimInfo obj = new SLObjectPrimInfo();
        setParams(obj, volume);
        assertTrue("flagged object is an animated object", obj.isAnimatedObject());

        SLObjectPrimInfo plain = new SLObjectPrimInfo();
        setParams(plain, volumeWithFlags(0));
        assertFalse("flags 0 is not an animated object", plain.isAnimatedObject());

        SLObjectPrimInfo bare = new SLObjectPrimInfo();
        assertFalse("no params is not an animated object", bare.isAnimatedObject());

        // Params are pooled: the flag must participate in identity.
        PrimVolumeParams a = volumeWithFlags(0);
        PrimVolumeParams b = volumeWithFlags(1);
        assertFalse("flag change must break params equality", a.equals(b));
        assertFalse("flag change must break params equality (symmetric)", b.equals(a));
        assertTrue("hashCodes must differ across the flag", a.hashCode() != b.hashCode());
        System.out.println("ANIMESH (a) flag detection OK");
    }

    // ---------------- (b) message routing ----------------

    @Test
    public void objectAnimationMessageRouting() throws Exception {
        SLMessage created = SLMessageFactory.CreateByID(30);
        assertNotNull("factory must know ID 30", created);
        assertTrue("factory ID 30 is ObjectAnimation", created instanceof ObjectAnimation);

        UUID sender = UUID.randomUUID();
        UUID animA = UUID.randomUUID();
        UUID animB = UUID.randomUUID();
        ObjectAnimation src = animMsg(sender, new UUID[]{animA, animB}, new int[]{7, 42});

        ByteBuffer packed = ByteBuffer.allocate(256);
        src.PackPayload(packed);
        packed.flip();
        assertEquals("payload carries the message ID byte", 30, packed.get(0) & 0xFF);
        assertEquals("payload size matches CalcPayloadSize", src.CalcPayloadSize() + 1, packed.remaining());

        // Receive-side layout: the dispatcher has already consumed the
        // ID header, so UnpackPayload starts at the sender UUID.
        packed.position(1);
        ObjectAnimation dst = (ObjectAnimation) SLMessageFactory.CreateByID(30);
        dst.UnpackPayload(packed);
        assertEquals("sender round-trips", sender, dst.Sender_Field.ID);
        assertEquals("two animations", 2, dst.AnimationList_Fields.size());
        assertEquals(animA, dst.AnimationList_Fields.get(0).AnimID);
        assertEquals(7, dst.AnimationList_Fields.get(0).AnimSequenceID);
        assertEquals(animB, dst.AnimationList_Fields.get(1).AnimID);
        assertEquals(42, dst.AnimationList_Fields.get(1).AnimSequenceID);
        System.out.println("ANIMESH (b) ObjectAnimation routing OK");
    }

    // ---------------- (c) signaled resolution ----------------

    @Test
    public void signaledResolutionMaxSeqWins() {
        UUID a = UUID.randomUUID();
        UUID b = UUID.randomUUID();
        UUID c = UUID.randomUUID();
        Map<UUID, Integer> v1 = new HashMap<>();
        v1.put(a, 5);
        v1.put(b, 1);
        Map<UUID, Integer> v2 = new HashMap<>();
        v2.put(a, 9);
        v2.put(c, 3);
        Map<UUID, Integer> out = ControlAvatar.resolveSignaledAnimations(Arrays.asList(v1, v2));
        assertEquals(3, out.size());
        assertEquals("max sequence ID wins", 9, out.get(a).intValue());
        assertEquals(1, out.get(b).intValue());
        assertEquals(3, out.get(c).intValue());
        assertTrue("empty union is empty",
                ControlAvatar.resolveSignaledAnimations(new ArrayList<Map<UUID, Integer>>()).isEmpty());
        System.out.println("ANIMESH (c) signaled resolution OK");
    }

    // ---------------- (d) registry + diff lifecycle ----------------

    @Test
    public void registryAndAnimationDiffLifecycle() throws Exception {
        SLObjectPrimInfo root = flaggedPrim(1001, 1);
        SLObjectPrimInfo flaggedChild = flaggedPrim(1002, 1);
        SLObjectPrimInfo plainChild = flaggedPrim(1003, 0);
        root.getTreeNode().addChild(flaggedChild.getTreeNode());
        root.getTreeNode().addChild(plainChild.getTreeNode());

        assertEquals(0, ControlAvatars.registrySize());
        ControlAvatar cav = ControlAvatars.forObject(root);
        assertNotNull("flagged root gets a control avatar", cav);
        assertEquals(1, ControlAvatars.registrySize());
        assertSame("flagged child resolves to the same control avatar", cav,
                ControlAvatars.forObject(flaggedChild));
        // BUILD 53 adaptation (change 1): routing membership is the
        // LINKSET -- the unflagged child now resolves the same
        // control avatar (Firestorm resolves getControlAvatar() for
        // every prim of an animated linkset).
        assertSame("unflagged child resolves by linkset membership (build 53)", cav,
                ControlAvatars.forObject(plainChild));
        assertTrue("root is standalone", cav.isStandalone());
        // BUILD 9.98: animation-signal membership is ALSO the
        // whole linkset when the root is flagged -- Firestorm
        // isAnimatedObject() root-walks, so the unflagged child
        // IS an animated volume (its ObjectAnimation is polled).
        // The pre-9.98 assertion here excluded it.
        assertTrue("animated volumes = whole flagged-root linkset",
                cav.getAnimatedVolumeIDs().contains(1001)
                        && cav.getAnimatedVolumeIDs().contains(1002)
                        && cav.getAnimatedVolumeIDs().contains(1003));

        UUID animA = UUID.randomUUID();
        UUID animB = UUID.randomUUID();

        root.ApplyObjectAnimation(animMsg(root.getId(), new UUID[]{animA}, new int[]{5}));
        cav.updateAnimations();
        Map<UUID, AnimationSequenceInfo> infos = cav.getSequenceInfos();
        assertEquals(1, infos.size());
        assertEquals(5, infos.get(animA).sequenceID);
        assertTrue("playing after first signal", cav.isPlaying());

        // The flagged child signals the same animation at a higher
        // sequence and a second animation: max wins across volumes.
        flaggedChild.ApplyObjectAnimation(animMsg(flaggedChild.getId(),
                new UUID[]{animA, animB}, new int[]{9, 1}));
        cav.updateAnimations();
        infos = cav.getSequenceInfos();
        assertEquals(2, infos.size());
        assertEquals("resequence to the max signaled ID", 9, infos.get(animA).sequenceID);
        assertEquals(1, infos.get(animB).sequenceID);

        // Both volumes go silent: everything stops (sequenceID 0).
        root.ApplyObjectAnimation(animMsg(root.getId(), new UUID[0], new int[0]));
        flaggedChild.ApplyObjectAnimation(animMsg(flaggedChild.getId(), new UUID[0], new int[0]));
        cav.updateAnimations();
        infos = cav.getSequenceInfos();
        for (AnimationSequenceInfo info : infos.values()) {
            assertEquals("unsignaled animations stop", 0, info.sequenceID);
        }
        assertFalse("not playing when nothing is signaled", cav.isPlaying());

        // Death of the root tears the control avatar down.
        root.setDead(true);
        assertNull("dead root yields no control avatar", ControlAvatars.forObject(root));
        assertEquals(0, ControlAvatars.registrySize());
        assertTrue("control avatar marked dead", cav.isDead());

        // Flag clear on a fresh root: no control avatar, ever.
        SLObjectPrimInfo root2 = flaggedPrim(2001, 1);
        ControlAvatar cav2 = ControlAvatars.forObject(root2);
        assertNotNull(cav2);
        setParams(root2, volumeWithFlags(0));
        assertNull("cleared flag yields no control avatar", ControlAvatars.forObject(root2));
        assertEquals(0, ControlAvatars.registrySize());
        assertTrue("cleared control avatar marked dead", cav2.isDead());
        System.out.println("ANIMESH (d) registry + diff lifecycle OK");
    }

    // ---------------- (e) posed control skeleton ----------------

    static final float DUR = 4.0f;

    static final class LE {
        final ByteArrayOutputStream out = new ByteArrayOutputStream();
        LE wInt(int v) { out.write(v & 0xFF); out.write((v >> 8) & 0xFF); out.write((v >> 16) & 0xFF); out.write((v >> 24) & 0xFF); return this; }
        LE wFloat(float f) { return wInt(Float.floatToIntBits(f)); }
        LE wU16(int v) { out.write(v & 0xFF); out.write((v >> 8) & 0xFF); return this; }
        LE wStr(String s) { for (int i = 0; i < s.length(); i++) out.write((byte) s.charAt(i)); out.write(0); return this; }
        byte[] bytes() { return out.toByteArray(); }
    }

    static int encTime(float t) { return Math.round(t / DUR * 65535.0f); }
    static int encPos(float v) { return Math.round((v + 5.0f) / 10.0f * 65535.0f); }

    static byte[] headPosAnim(float[] base, float dx) {
        LE header = new LE();
        header.wInt(1);            // skipped version word
        header.wInt(0);            // base priority
        header.wFloat(DUR);        // duration
        header.wStr("");           // expression name
        header.wFloat(0.0f);       // in point
        header.wFloat(DUR);        // out point
        header.wInt(1);            // loop
        header.wFloat(0.0f);       // ease in
        header.wFloat(0.0f);       // ease out
        header.wInt(0);            // hand pose
        header.wInt(1);            // num joints
        LE body = new LE();
        body.wStr("mHead");
        body.wInt(0);              // per-joint priority
        body.wInt(0);              // no rot keys
        body.wInt(2);              // two POS keys, constant track
        for (float t : new float[]{0.0f, DUR}) {
            body.wU16(encTime(t));
            body.wU16(encPos(base[0] + dx));
            body.wU16(encPos(base[1]));
            body.wU16(encPos(base[2]));
        }
        byte[] h = header.bytes();
        byte[] b = body.bytes();
        byte[] all = Arrays.copyOf(h, h.length + b.length);
        System.arraycopy(b, 0, all, h.length, b.length);
        return all;
    }

    @SuppressWarnings("unchecked")
    static Map<UUID, AnimationData> strongResults() throws Exception {
        Field f = AnimationCache.class.getDeclaredField("strongParsedResults");
        f.setAccessible(true);
        return (Map<UUID, AnimationData>) f.get(AnimationCache.INSTANCE.getInstance());
    }

    @Test
    public void posedControlSkeleton() throws Exception {
        // Bind reference: the same neutral construction the
        // control avatar performs at creation, with no animation.
        AvatarSkeleton bind = new AvatarSkeleton(
                ControlAvatar.defaultShapeParams(), new MeshJointTranslations(), false);
        bind.UpdateGlobalPositions(new AnimationSkeletonData());
        float[] bindJW = bind.getJointWorldMatrix().clone();
        SLSkeletonBone head = bind.getBones().get(SLSkeletonBoneID.mHead);
        assertNotNull(head);
        LLVector3 hb = head.getBasePosition();
        float[] headBase = new float[]{hb.getX(), hb.getY(), hb.getZ()};

        // Synthetic animation: constant +5 cm X track on mHead.
        UUID animID = UUID.randomUUID();
        AnimationData data = new AnimationData(animID,
                new ByteArrayInputStream(headPosAnim(headBase, 0.05f)));
        strongResults().put(animID, data);
        try {
            SLObjectPrimInfo root = flaggedPrim(3001, 1);
            root.ApplyObjectAnimation(animMsg(root.getId(), new UUID[]{animID}, new int[]{1}));
            ControlAvatar cav = ControlAvatars.forObject(root);
            assertNotNull(cav);
            cav.updateAnimations();
            assertTrue(cav.isPlaying());

            // BUILD 53: the control skeleton exists from creation
            // (it is the default skeleton this same evaluation now
            // poses). The poll is retained from the async-build era
            // as a null-guard; it returns on its first iteration.
            AvatarSkeleton skel = null;
            long deadline = System.currentTimeMillis() + 20000;
            while (System.currentTimeMillis() < deadline) {
                skel = cav.getSkeleton();
                if (skel != null) {
                    break;
                }
                Thread.sleep(50);
            }
            assertNotNull("control skeleton built", skel);

            // One production evaluation pass. Force is set exactly as
            // the data-ready path sets it when the skeleton exists;
            // with force set, runAnimations never touches the (null)
            // RenderContext on the standalone path.
            skel.setForceAnimate();
            Method run = ControlAvatar.class.getDeclaredMethod("runAnimations",
                    com.lumiyaviewer.lumiya.render.RenderContext.class);
            run.setAccessible(true);
            run.invoke(cav, new Object[]{null});

            float[] posedJW = skel.getJointWorldMatrix();
            int headBase16 = SLSkeletonBoneID.mHead.ordinal() * 16;
            int pelvisBase16 = SLSkeletonBoneID.mPelvis.ordinal() * 16;
            float headDx = posedJW[headBase16 + 12] - bindJW[headBase16 + 12];
            float pelvisDx = posedJW[pelvisBase16 + 12] - bindJW[pelvisBase16 + 12];
            float pelvisDy = posedJW[pelvisBase16 + 13] - bindJW[pelvisBase16 + 13];
            float pelvisDz = posedJW[pelvisBase16 + 14] - bindJW[pelvisBase16 + 14];
            System.out.println("ANIMESH (e) head dx=" + headDx + " pelvis d=("
                    + pelvisDx + "," + pelvisDy + "," + pelvisDz + ")");
            assertTrue("mHead posed off bind by the object's animation (dx=" + headDx + ")",
                    headDx > 0.02f && headDx < 0.08f);
            assertTrue("mPelvis unmoved", Math.abs(pelvisDx) < 1e-3f
                    && Math.abs(pelvisDy) < 1e-3f && Math.abs(pelvisDz) < 1e-3f);
        } finally {
            strongResults().remove(animID);
        }
        System.out.println("ANIMESH (e) posed control skeleton OK");
    }

    // ---------------- (f) quaternion pinning ----------------

    static LLQuaternion quat(float angle, float x, float y, float z) {
        LLQuaternion q = new LLQuaternion();
        q.setQuat(angle, new LLVector3(x, y, z));
        return q;
    }

    static float[] rotated(LLQuaternion q, float x, float y, float z) {
        LLVector3 v = new LLVector3(x, y, z);
        v.mul(q);
        return new float[]{v.getX(), v.getY(), v.getZ()};
    }

    // Math-space (LL order) 4x4 product: element (r,c) at [r*4+c].
    private static float[] mulMath(float[] A, float[] B) {
        float[] R = new float[16];
        for (int r = 0; r < 4; r++) {
            for (int c = 0; c < 4; c++) {
                float s = 0.0f;
                for (int k = 0; k < 4; k++) {
                    s += A[r * 4 + k] * B[k * 4 + c];
                }
                R[r * 4 + c] = s;
            }
        }
        return R;
    }

    private static float[] scaleM(float sx, float sy, float sz) {
        float[] S = new float[16];
        S[0] = sx;
        S[5] = sy;
        S[10] = sz;
        S[15] = 1.0f;
        return S;
    }

    @Test
    public void quaternionCompositionPinning() {
        // Firestorm's getUnscaledQuaternion port: a bind shape
        // B = R * S must yield a quaternion whose matrix is R.
        // Uniform baked scale: exact. Non-uniform: Firestorm's
        // row-normalize + invert algorithm carries its own small
        // approximation (measured ~0.02 for an extreme 2/3/4 scale);
        // the port reproduces the algorithm, so allow 0.05.
        LLQuaternion q0 = quat(0.9f, 1.0f, 0.0f, 0.0f);
        float[] rM = new float[16];
        q0.getInverseMatrix(rM, 0);

        float[] bUniform = mulMath(rM, scaleM(3.0f, 3.0f, 3.0f));
        float[] back = new float[16];
        ControlAvatar.getUnscaledQuaternion(bUniform).getInverseMatrix(back, 0);
        for (int i = 0; i < 16; i++) {
            assertEquals("uniform-scale extraction round trip at [" + i + "]",
                    rM[i], back[i], 1e-4);
        }

        float[] bNonUniform = mulMath(rM, scaleM(2.0f, 3.0f, 4.0f));
        ControlAvatar.getUnscaledQuaternion(bNonUniform).getInverseMatrix(back, 0);
        for (int i = 0; i < 16; i++) {
            assertEquals("non-uniform-scale extraction (FS approximation) at [" + i + "]",
                    rM[i], back[i], 0.05);
        }

        // setMul(a, b) is a clean homomorphism in LL matrix space:
        // G(setMul(a, b)) == G(a) * G(b). This is the identity the
        // bind composition in composeModelMatrix relies on (there
        // applied as a matrix product with the world rotation).
        LLQuaternion a = quat(0.35f, 0.0f, 0.0f, 1.0f);
        LLQuaternion b = quat(0.9f, 1.0f, 0.0f, 0.0f);
        LLQuaternion combined = new LLQuaternion();
        combined.setMul(a, b);
        float[] combinedM = new float[16];
        combined.getInverseMatrix(combinedM, 0);
        float[] aM = new float[16];
        a.getInverseMatrix(aM, 0);
        float[] bM = new float[16];
        b.getInverseMatrix(bM, 0);
        float[] product = mulMath(aM, bM);
        for (int i = 0; i < 16; i++) {
            assertEquals("setMul(a,b) == a*b in matrix space at [" + i + "]",
                    product[i], combinedM[i], 1e-4);
        }
        System.out.println("ANIMESH (f) quaternion pinning OK");
    }

    // ---------------- (g) standalone model matrix ----------------

    @Test
    public void standaloneModelMatrix() throws Exception {
        SLObjectPrimInfo root = flaggedPrim(4001, 1);
        LLQuaternion rot = quat((float) (Math.PI / 2.0), 0.0f, 1.0f, 0.0f);
        float[] world = new float[16];
        rot.getInverseMatrix(world, 0);
        world[12] = 10.0f;
        world[13] = 20.0f;
        world[14] = 30.0f;
        root.setWorldMatrix(world);

        ControlAvatar cav = new ControlAvatar(root);
        float[] model = new float[16];
        cav.composeModelMatrix(null, model);
        assertEquals(10.0f, model[12], 1e-4);
        assertEquals(20.0f, model[13], 1e-4);
        assertEquals(30.0f, model[14], 1e-4);
        // With no bind shape on the root (no drawable in the rig),
        // the model rotation must be the world rotation VERBATIM --
        // compared elementwise in matrix space, not through another
        // quaternion extraction (which does not round-trip in this
        // codebase's LL conventions and masked a transposition in an
        // earlier version of this test).
        for (int i = 0; i < 16; i++) {
            if (i == 12 || i == 13 || i == 14) {
                continue;
            }
            assertEquals("model matrix element [" + i + "]", world[i], model[i], 1e-5);
        }
        System.out.println("ANIMESH (g) standalone model matrix OK");
    }

    // ---------------- (h) BUILD 37: worn linkset keeps its control avatar ----------------

    static SLObjectAvatarInfo avatarFixture(int localID) throws Exception {
        UUID avatarUUID = UUID.randomUUID();
        SLObjectAvatarInfo avatar = new SLObjectAvatarInfo(avatarUUID, UUID.randomUUID(), false);
        Field uuidField = SLObjectInfo.class.getDeclaredField("uuid");
        uuidField.setAccessible(true);
        uuidField.set(avatar, avatarUUID);
        avatar.setLocalID(localID);
        return avatar;
    }

    /** Full serialization of the host avatar's signaled animation state. */
    static String hostAnimSnapshot(SLObjectAvatarInfo avatar) {
        AvatarVisualState vs = avatar.getAvatarVisualState();
        StringBuilder sb = new StringBuilder();
        for (AnimationSequenceInfo info : vs.getAnimationSequenceInfos()) {
            sb.append(info.animationID).append(':').append(info.sequenceID)
                    .append(':').append(info.runningSince)
                    .append(':').append(info.stoppingSequenceID)
                    .append(':').append(info.stoppingRunningSince)
                    .append(':').append(info.stoppingEasingOutSince)
                    .append(':').append(info.dontEaseIn).append(';');
        }
        sb.append('|');
        List<UUID> running = new ArrayList<>(vs.getRunningAnimations());
        running.sort(null);
        for (UUID u : running) {
            sb.append(u).append(';');
        }
        return sb.toString();
    }

    @Test
    public void wornLinksetKeepsControlAvatarAndPlays() throws Exception {
        SLObjectAvatarInfo avatar = avatarFixture(9001);
        SLObjectPrimInfo root = flaggedPrim(5001, 1);
        SLObjectPrimInfo child = flaggedPrim(5002, 1);
        // Production attach order: wire parentage + attachment flags
        // first, then the SLObjectInfo.addChild funnel.
        root.setParentID(9001);
        child.setParentID(5001);
        root.setIsAttachmentAll(true);
        child.setIsAttachmentAll(true);
        avatar.addChild(root);
        root.addChild(child);

        assertTrue("root resolves as an attached root", ControlAvatars.isAttachedRoot(root));
        ControlAvatar cav = ControlAvatars.forObject(root);
        assertNotNull("worn root gets a control avatar (build 37)", cav);
        assertSame("worn child resolves to the same control avatar", cav,
                ControlAvatars.forObject(child));
        assertEquals("one registry entry for the worn linkset", 1, ControlAvatars.registrySize());
        assertFalse("not standalone while worn", cav.isStandalone());
        assertTrue("attached state is a fact, not a gate", cav.isAttached());

        SLParcelInfo parcel = new SLParcelInfo();
        parcel.allObjectsNearby.put(avatar.getId(), avatar);
        parcel.allObjectsNearby.put(root.getId(), root);
        parcel.allObjectsNearby.put(child.getId(), child);

        String before = hostAnimSnapshot(avatar);
        UUID animX = UUID.randomUUID();
        parcel.ApplyObjectAnimation$app_debug(animMsg(root.getId(), new UUID[]{animX}, new int[]{3}));
        parcel.ApplyObjectAnimation$app_debug(animMsg(child.getId(), new UUID[]{animX}, new int[]{4}));

        assertEquals("worn root stored the signaled animation",
                Integer.valueOf(3), root.getSignaledObjectAnimations().get(animX));
        assertEquals("worn child stored the signaled animation",
                Integer.valueOf(4), child.getSignaledObjectAnimations().get(animX));
        assertTrue("worn root animation version moved", root.getObjectAnimationVersion() > 0);
        assertTrue("worn child animation version moved", child.getObjectAnimationVersion() > 0);

        // The worn control avatar consumes its OWN stream; the
        // wearer's animation state is untouched by any of it.
        cav.updateAnimations();
        assertTrue("worn control avatar plays its own stream", cav.isPlaying());
        assertEquals("union takes the max sequence across volumes",
                4, cav.getSequenceInfos().get(animX).sequenceID);
        assertEquals("host avatar animation state byte-identical", before, hostAnimSnapshot(avatar));
        assertFalse("control avatar not killed by consuming while worn", cav.isDead());
        System.out.println("ANIMESH (h) worn linkset control avatar + own stream OK");
    }

    // ---------------- (i) BUILD 37: attach/detach transitions ----------------

    @Test
    public void attachDetachTransitions() throws Exception {
        SLObjectAvatarInfo avatar = avatarFixture(9002);
        SLObjectPrimInfo root = flaggedPrim(6001, 1);

        ControlAvatar cav = ControlAvatars.forObject(root);
        assertNotNull("standalone flagged root gets a control avatar", cav);
        assertEquals(1, ControlAvatars.registrySize());
        assertTrue("standalone before attach", cav.isStandalone());

        // Attach through the production funnel: the control avatar
        // SURVIVES (Firestorm keeps the LLControlAvatar across
        // attach; only the model-matrix branch changes).
        root.setParentID(9002);
        root.setIsAttachmentAll(true);
        avatar.addChild(root);
        assertEquals("attach keeps the registry entry", 1, ControlAvatars.registrySize());
        assertFalse("control avatar not killed by attach", cav.isDead());
        assertSame("same control avatar while worn", cav, ControlAvatars.forObject(root));
        assertFalse("not standalone while worn", cav.isStandalone());

        // Detach: removeChild funnel + wire state cleared; the SAME
        // control avatar is still the linkset's afterwards.
        avatar.removeChild(root);
        root.setParentID(0);
        root.setIsAttachmentAll(false);
        assertSame("same control avatar after detach", cav, ControlAvatars.forObject(root));
        assertTrue("standalone again after detach", cav.isStandalone());
        assertEquals(1, ControlAvatars.registrySize());
        System.out.println("ANIMESH (i) attach/detach persistence OK");
    }

    // ---------------- (j) BUILD 37: worn animesh draw resolution ----------------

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

    /**
     * A DrawableObject over {@code objInfo} whose prim reports
     * rigged, built without the store/resource machinery (the rig
     * cannot load real meshes for arbitrary fixtures; the fields the
     * production classifier and the DrawableAttachments collection
     * split read are exactly objInfo + drawablePrim.isRiggedMesh).
     */
    static DrawableObject riggedDrawable(SLObjectInfo objInfo) throws Exception {
        sun.misc.Unsafe u = unsafe();
        DrawablePrim prim = (DrawablePrim) u.allocateInstance(DrawablePrim.class);
        setField(prim, DrawablePrim.class, "isRiggedMesh", Boolean.TRUE);
        DrawableObject drawable = (DrawableObject) u.allocateInstance(DrawableObject.class);
        setField(drawable, DrawableObject.class, "objInfo", objInfo);
        setField(drawable, DrawableObject.class, "drawablePrim", prim);
        return drawable;
    }

    /** The production classifier, package-private by design. */
    static boolean isWornAnimesh(DrawableObject drawable) throws Exception {
        java.lang.reflect.Method m = DrawableAttachments.class
                .getDeclaredMethod("isWornAnimesh", DrawableObject.class);
        m.setAccessible(true);
        return (Boolean) m.invoke(null, drawable);
    }

    /** The production routing seam, package-private by design. */
    static ControlAvatar controlAvatarFor(DrawableObject drawable) throws Exception {
        java.lang.reflect.Method m = DrawableAttachments.class
                .getDeclaredMethod("controlAvatarFor", DrawableObject.class);
        m.setAccessible(true);
        return (ControlAvatar) m.invoke(null, drawable);
    }

    @SuppressWarnings("unchecked")
    static List<DrawableObject> riggedList(DrawableAttachments attachments) throws Exception {
        Field f = DrawableAttachments.class.getDeclaredField("rigged");
        f.setAccessible(true);
        return (List<DrawableObject>) f.get(attachments);
    }

    @Test
    public void wornAnimeshDrawsWithOwnControlSkeleton() throws Exception {
        SLObjectAvatarInfo avatar = avatarFixture(9003);
        SLObjectPrimInfo root = flaggedPrim(7001, 1);
        SLObjectPrimInfo child = flaggedPrim(7002, 1);
        root.setParentID(9003);
        child.setParentID(7001);
        root.setIsAttachmentAll(true);
        child.setIsAttachmentAll(true);
        avatar.addChild(root);
        root.addChild(child);

        // Resolution: the worn linkset HAS a control avatar, and it
        // is the same one for root and child.
        ControlAvatar cav = ControlAvatars.forObject(root);
        assertNotNull("worn root resolves its control avatar", cav);
        assertSame("worn child resolves the same control avatar", cav,
                ControlAvatars.forObject(child));

        // The worn child is the worn-animesh population; the
        // production classifier still identifies it (and does not
        // identify an ordinary prim).
        DrawableObject wornDrawable = riggedDrawable(child);
        assertTrue("fixture drawable is rigged", wornDrawable.isRiggedMesh());
        assertTrue("worn animesh prim classified as worn animesh",
                isWornAnimesh(wornDrawable));
        SLObjectPrimInfo plainPrim = flaggedPrim(7003, 0);
        plainPrim.setParentID(9003);
        plainPrim.setIsAttachmentAll(true);
        avatar.addChild(plainPrim);
        DrawableObject plainDrawable = riggedDrawable(plainPrim);
        assertFalse("ordinary rigged attachment is not worn animesh",
                isWornAnimesh(plainDrawable));

        // Routing: exactly one draw path per prim. The worn prim
        // (child AND root) resolves its control avatar through the
        // production seam DrawableAttachments.Draw partitions on --
        // it is therefore held OUT of the wearer-skeleton passes and
        // drawn with the control skeleton. The ordinary attachment
        // resolves null: the wearer path, unchanged.
        assertSame("worn child routes to the control avatar",
                cav, controlAvatarFor(wornDrawable));
        assertSame("worn root routes to the control avatar",
                cav, controlAvatarFor(riggedDrawable(root)));
        assertNull("ordinary attachment stays on the wearer path",
                controlAvatarFor(plainDrawable));

        // Collection: both rigged drawables land in the rigged list
        // as before; the partition happens inside Draw, not at
        // collection time.
        com.google.common.collect.Multimap<Integer, DrawableObject> byPoint =
                com.google.common.collect.ArrayListMultimap.create();
        byPoint.put(Integer.valueOf(5), wornDrawable);
        byPoint.put(Integer.valueOf(5), plainDrawable);
        DrawableAttachments attachments = new DrawableAttachments(byPoint);
        List<DrawableObject> rigged = riggedList(attachments);
        assertEquals("both rigged attachments collected", 2, rigged.size());
        assertTrue("worn animesh prim collected into the rigged list",
                rigged.contains(wornDrawable));
        assertTrue("ordinary attachment collected as before",
                rigged.contains(plainDrawable));

        // A rezzed flagged root still resolves (and is driven by)
        // its control avatar -- the worn/rezzed split is now only
        // the model-matrix branch, not the skeleton.
        SLObjectPrimInfo rezzed = flaggedPrim(7004, 1);
        assertNotNull("rezzed animesh still control-driven",
                ControlAvatars.forObject(rezzed));
        System.out.println("ANIMESH (j) worn animesh draw resolution OK");
    }

    // ---------------- (k) BUILD 37: flat-fold fix ----------------

    @Test
    public void skeletonSwapWithoutStreamComposesBindPose() throws Exception {
        // Bind reference: the same neutral construction the
        // control avatar performs at creation, composed with a
        // fresh (identity) AnimationSkeletonData, exactly as in
        // (e). (BUILD 53: the leg's name is retained from the
        // swap era; the skeleton it exercises is now the creation
        // skeleton, composed on first use -- see the adaptation
        // note inside.)
        AvatarSkeleton bind = new AvatarSkeleton(
                ControlAvatar.defaultShapeParams(), new MeshJointTranslations(), false);
        bind.UpdateGlobalPositions(new AnimationSkeletonData());
        float[] bindJW = bind.getJointWorldMatrix().clone();
        boolean bindNonZero = false;
        for (float f : bindJW) {
            if (f != 0.0f) {
                bindNonZero = true;
                break;
            }
        }
        assertTrue("bind palette is not all-zero (test is meaningful)", bindNonZero);

        SLObjectPrimInfo root = flaggedPrim(8001, 1);
        ControlAvatar cav = ControlAvatars.forObject(root);
        assertNotNull(cav);
        // No animation is ever signaled: runningAnimations stays
        // null -- precisely the state in which the pre-fix swap
        // armed the upload and returned without composing.

        // BUILD 53 adaptation: there is no build to request -- the
        // skeleton exists from creation. The hazard this leg guards
        // is unchanged in shape: a never-composed skeleton's
        // palette is all zeros, and the first production evaluation
        // must compose it (compose-on-first-use in runAnimations)
        // before any draw can upload it.
        AvatarSkeleton pending = cav.getSkeleton();
        assertNotNull("control skeleton exists at creation", pending);

        // The hazard, proven present pre-swap: a fresh skeleton's
        // skinning palette is all zeros. The palette region is the
        // bone slots [0, VALUES.length * 16) of jointWorldMatrix --
        // the matrices the rigged shader indexes by skin joint ID.
        // (The +47 slots past them hold attachment-point matrices,
        // some constructor-prepared; they are not skin palette and
        // are outside this assertion by design.)
        int uploaded = SLSkeletonBoneID.VALUES.length * 16;
        float[] freshJW = pending.getJointWorldMatrix();
        for (int i = 0; i < uploaded; i++) {
            assertEquals("fresh skeleton palette is zero at [" + i + "]", 0.0f, freshJW[i], 0.0f);
        }

        // One production evaluation pass -- the swap happens here.
        Method run = ControlAvatar.class.getDeclaredMethod("runAnimations",
                com.lumiyaviewer.lumiya.render.RenderContext.class);
        run.setAccessible(true);
        run.invoke(cav, new Object[]{null});

        AvatarSkeleton skel = cav.getSkeleton();
        assertSame("evaluation composed the creation skeleton in place", pending, skel);
        float[] palette = skel.getJointWorldMatrix();
        for (int i = 0; i < uploaded; i++) {
            assertEquals("first palette after swap is the composed bind pose at [" + i + "]",
                    bindJW[i], palette[i], 1e-4f);
        }
        Field composed = ControlAvatar.class.getDeclaredField("composedSkeleton");
        composed.setAccessible(true);
        assertSame("swap composed the skeleton (draw defence marker)",
                skel, composed.get(cav));
        Field updated = ControlAvatar.class.getDeclaredField("jointMatrixUpdated");
        updated.setAccessible(true);
        assertTrue("upload armed by the composition, not the swap",
                updated.getBoolean(cav));
        System.out.println("ANIMESH (k) flat-fold compose-on-swap OK");
    }

    // ---------------- (l) BUILD 39: attachment anchor composition ----------------
    //
    // BUILD 55 adaptation (test-code only): the attached
    // composition this leg originally pinned -- host * pelvis
    // translate * attachment matrix * root local -- is restored
    // as production (moose-cross-comparison.md: Firestorm
    // composes the floating class's palettes identically and
    // places them by the attachment frame; build 54's removal of
    // the factor, on the audit's pre-convergence palette sample,
    // left the class's on-device offsets at 0.467-1.081 m). The
    // leg again pins the full composition on both host paths,
    // asserts the model translation is displaced FROM build 54's
    // wearer-placement anchor by the restored factor, and keeps
    // the detach/standalone leg unchanged. PlacementTest carries
    // the landed-joint form of the same assertions for both
    // palette classes.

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

    static void setRotation(SLObjectInfo obj, LLQuaternion rot) throws Exception {
        Field f = SLObjectInfo.class.getDeclaredField("rotation");
        f.setAccessible(true);
        f.set(obj, rot);
    }

    /** BUILD 54's reference composition (host world * host
     *  pelvis translate ONLY), retained so the leg can assert
     *  the production model is displaced from build 54's anchor
     *  by the restored attach * rootLocal factor. */
    static float[] build54AttachedModel(float[] hostWorld, AvatarSkeleton hostSkeleton) {
        float[] expected = new float[16];
        System.arraycopy(hostWorld, 0, expected, 0, 16);
        float pelvisTerm = (-hostSkeleton.getBodySize() / 2.0f)
                + hostSkeleton.getPelvisToFoot() + hostSkeleton.getPelvisOffset();
        SLSkeletonBone rootBone = hostSkeleton.getRootBone();
        assertNotNull(rootBone);
        Matrix.translateM(expected, 0,
                -rootBone.getPositionX(), -rootBone.getPositionY(),
                -rootBone.getPositionZ() + pelvisTerm);
        return expected;
    }

    /** The reference composition, computed independently from
     *  the same primitives drawParts/DrawableAttachments use.
     *  BUILD 55 (restored; builds 31-53 and Firestorm): host
     *  world * host pelvis translate * attachment matrix * root
     *  local transform. */
    static float[] expectedAttachedModel(float[] hostWorld, AvatarSkeleton hostSkeleton,
                                         float[] attachMatrix, float[] rootLocal) {
        float[] expected = build54AttachedModel(hostWorld, hostSkeleton);
        float[] tmp = new float[16];
        Matrix.multiplyMM(tmp, 0, expected, 0, attachMatrix, 0);
        Matrix.multiplyMM(expected, 0, tmp, 0, rootLocal, 0);
        return expected;
    }

    static float translationDistance(float[] a, float[] b) {
        float dx = a[12] - b[12];
        float dy = a[13] - b[13];
        float dz = a[14] - b[14];
        return (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    static void assertMatrixEquals(String what, float[] expected, float[] actual, float tol) {
        for (int i = 0; i < 16; i++) {
            assertEquals(what + " element [" + i + "]", expected[i], actual[i], tol);
        }
    }

    @Test
    public void attachedAnchorComposition() throws Exception {
        // Host skeleton at bind pose (asset-complete rig, as (e)/(k)).
        AvatarSkeleton hostSkeleton = new AvatarSkeleton(
                ControlAvatar.defaultShapeParams(), new MeshJointTranslations(), false);
        hostSkeleton.UpdateGlobalPositions(new AnimationSkeletonData());

        // Pick the attachment point whose matrix sits farthest from
        // the skeleton origin -- a body point (chest/head class),
        // unambiguously NOT the feet.
        int attachIndex = -1;
        float[] attachMatrix = null;
        float best = 0.0f;
        for (int i = 0; i < 56; i++) {
            float[] m = hostSkeleton.getAttachmentMatrix$app_debug(i);
            if (m == null) {
                continue;
            }
            float len = (float) Math.sqrt(m[12] * m[12] + m[13] * m[13] + m[14] * m[14]);
            if (len > best) {
                best = len;
                attachIndex = i;
                attachMatrix = m;
            }
        }
        assertTrue("a body attachment point exists (index " + attachIndex
                + ", |t|=" + best + ")", attachIndex >= 0 && best > 0.5f);
        System.out.println("ANIMESH (l) attachment point index=" + attachIndex
                + " matrix t=(" + attachMatrix[12] + "," + attachMatrix[13]
                + "," + attachMatrix[14] + ")");

        Object holder = null;
        try {
            // ---- remote host avatar (the avatarObject world path) ----
            SLObjectAvatarInfo avatar = avatarFixture(9010);
            LLQuaternion hostRot = quat(0.35f, 0.0f, 1.0f, 0.0f);
            float[] hostWorld = new float[16];
            Matrix.setIdentityM(hostWorld, 0);
            Matrix.translateM(hostWorld, 0, 100.0f, 50.0f, 20.0f);
            float[] hwTmp = new float[16];
            Matrix.multiplyMM(hwTmp, 0, hostWorld, 0, hostRot.getInverseMatrix(), 0);
            hostWorld = hwTmp;
            avatar.setWorldMatrix(hostWorld);
            DrawableAvatar host = hostDrawable(avatar, hostSkeleton);

            // ---- focal host avatar (the myAviPosition path) ----
            UUID focalUUID = UUID.randomUUID();
            SLObjectAvatarInfo focal = new SLObjectAvatarInfo(focalUUID, UUID.randomUUID(), true);
            Field uuidField = SLObjectInfo.class.getDeclaredField("uuid");
            uuidField.setAccessible(true);
            uuidField.set(focal, focalUUID);
            focal.setLocalID(9011);
            setRotation(focal, hostRot);
            DrawableAvatar focalHost = hostDrawable(focal, hostSkeleton);

            RenderContext rc = (RenderContext) unsafe().allocateInstance(RenderContext.class);

            // ---- worn root on the remote host ----
            // (Tree wiring happens BEFORE the host index is installed:
            // SLObjectInfo.addChild pokes DrawableAvatar.updateAttachments
            // through the index when it can resolve one.)
            SLObjectPrimInfo root = flaggedPrim(11001, 1);
            root.setParentID(9010);
            root.setAttachmentID(attachIndex);
            root.setIsAttachmentAll(true);
            avatar.addChild(root);
            // Production local-transform production: position +
            // rotation in objectCoords, world matrix computed by
            // SLObjectInfo.updateWorldMatrix against the avatar
            // parent (identity frame).
            root.getObjectCoords().set(0, 0.15f, -0.05f, 0.30f);
            setRotation(root, quat(0.5f, 1.0f, 0.0f, 0.0f));
            root.updateWorldMatrix(false);
            float[] rootLocal = root.getWorldMatrix();
            assertNotNull("attached root has a local (identity-frame) world matrix", rootLocal);
            assertEquals(0.15f, rootLocal[12], 1e-4);
            assertEquals(-0.05f, rootLocal[13], 1e-4);
            assertEquals(0.30f, rootLocal[14], 1e-4);

            // ---- worn root on the focal host: tree wiring ----
            SLObjectPrimInfo root2 = flaggedPrim(11002, 1);
            root2.setParentID(9011);
            root2.setAttachmentID(attachIndex);
            root2.setIsAttachmentAll(true);
            focal.addChild(root2);
            root2.getObjectCoords().set(0, 0.15f, -0.05f, 0.30f);
            setRotation(root2, quat(0.5f, 1.0f, 0.0f, 0.0f));
            root2.updateWorldMatrix(false);
            float[] rootLocal2 = root2.getWorldMatrix();
            assertNotNull(rootLocal2);

            holder = installHostIndex(
                    new SLObjectAvatarInfo[]{avatar, focal},
                    new DrawableAvatar[]{host, focalHost});
            assertSame("host resolves through the production index",
                    host, SpatialIndex.INSTANCE.getInstance().getDrawableAvatar(avatar));

            ControlAvatar cav = new ControlAvatar(root);
            assertFalse("worn root is not standalone", cav.isStandalone());
            float[] model = new float[16];
            cav.composeModelMatrix(rc, model);
            float[] expected = expectedAttachedModel(hostWorld, hostSkeleton, attachMatrix, rootLocal);
            System.out.println("ANIMESH (l) remote-host model t=(" + model[12] + ","
                    + model[13] + "," + model[14] + ") expected t=(" + expected[12] + ","
                    + expected[13] + "," + expected[14] + ")");
            assertMatrixEquals("attached model = host * pelvis * attach * rootLocal (build 55 restored)",
                    expected, model, 1e-4f);
            // BUILD 55: the anchor is the attachment frame again
            // (Firestorm's composition). Build 54's anchor was the
            // wearer placement alone; the production model must be
            // displaced from THAT anchor by the restored
            // attach * rootLocal factor (well over half a metre
            // for this body point).
            float[] anchor54 = build54AttachedModel(hostWorld, hostSkeleton);
            float anchorShift = translationDistance(model, anchor54);
            System.out.println("ANIMESH (l) anchor shift from build-54 anchor = " + anchorShift);
            assertTrue("model anchor displaced from the build-54 wearer anchor by "
                    + anchorShift, anchorShift > 0.5f);

            // ---- worn root on the focal host (myAviPosition path) ----
            RenderContext rcFocal = (RenderContext) unsafe().allocateInstance(RenderContext.class);
            setField(rcFocal, RenderContext.class, "myAviPosition", new LLVector3(100.0f, 50.0f, 20.0f));
            float[] focalWorld = new float[16];
            Matrix.setIdentityM(focalWorld, 0);
            Matrix.translateM(focalWorld, 0, 100.0f, 50.0f, 20.0f);
            float[] fwTmp = new float[16];
            Matrix.multiplyMM(fwTmp, 0, focalWorld, 0, hostRot.getInverseMatrix(), 0);
            focalWorld = fwTmp;

            ControlAvatar cav2 = new ControlAvatar(root2);
            assertFalse("focal worn root is not standalone", cav2.isStandalone());
            float[] model2 = new float[16];
            cav2.composeModelMatrix(rcFocal, model2);
            float[] expected2 = expectedAttachedModel(focalWorld, hostSkeleton, attachMatrix, rootLocal2);
            System.out.println("ANIMESH (l) focal-host model t=(" + model2[12] + ","
                    + model2[13] + "," + model2[14] + ") expected t=(" + expected2[12] + ","
                    + expected2[13] + "," + expected2[14] + ")");
            assertMatrixEquals("focal attached model = host * pelvis * attach * rootLocal (build 55 restored)",
                    expected2, model2, 1e-4f);
            // BUILD 55: same displacement from build 54's anchor
            // on the focal (myAviPosition) host path.
            float[] anchor54b = build54AttachedModel(focalWorld, hostSkeleton);
            float anchorShift2 = translationDistance(model2, anchor54b);
            System.out.println("ANIMESH (l) focal anchor shift from build-54 anchor = " + anchorShift2);
            assertTrue("focal model anchor displaced from the build-54 wearer anchor by "
                    + anchorShift2, anchorShift2 > 0.5f);

            // ---- detach: the same control avatar composes the
            // standalone (rezzed) placement again ----
            // Disable the index first: removeChild's funnel reaches
            // the fixture DrawableAvatar's updateAttachments, whose
            // executor is null in this Unsafe-allocated host (the
            // same reason the tree was wired before the index was
            // installed above). The detach assertions below use the
            // standalone branch, which never consults the index.
            SpatialIndex.INSTANCE.getInstance().DisableObjectIndex(holder);
            avatar.removeChild(root);
            root.setParentID(0);
            root.setIsAttachmentAll(false);
            LLQuaternion rot = quat((float) (Math.PI / 2.0), 0.0f, 1.0f, 0.0f);
            float[] world = new float[16];
            rot.getInverseMatrix(world, 0);
            world[12] = 7.0f;
            world[13] = 8.0f;
            world[14] = 9.0f;
            root.setWorldMatrix(world);
            assertTrue("standalone again after detach", cav.isStandalone());
            float[] modelDetached = new float[16];
            cav.composeModelMatrix(null, modelDetached);
            assertEquals(7.0f, modelDetached[12], 1e-4);
            assertEquals(8.0f, modelDetached[13], 1e-4);
            assertEquals(9.0f, modelDetached[14], 1e-4);
            for (int i = 0; i < 16; i++) {
                if (i == 12 || i == 13 || i == 14) {
                    continue;
                }
                assertEquals("detached model rotation element [" + i + "]",
                        world[i], modelDetached[i], 1e-5);
            }
        } finally {
            if (holder != null) {
                SpatialIndex.INSTANCE.getInstance().DisableObjectIndex(holder);
            }
        }
        System.out.println("ANIMESH (l) attached anchor composition OK");
    }
}
