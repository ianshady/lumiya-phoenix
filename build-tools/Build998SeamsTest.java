import static org.junit.Assert.*;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.*;
import java.util.*;
import com.lumiyaviewer.lumiya.render.animesh.ControlAvatar;
import com.lumiyaviewer.lumiya.render.animesh.ControlAvatars;
import com.lumiyaviewer.lumiya.render.avatar.AnimationSequenceInfo;
import com.lumiyaviewer.lumiya.slproto.SLParcelInfo;
import com.lumiyaviewer.lumiya.slproto.avatar.SLSkeletonBoneID;
import com.lumiyaviewer.lumiya.slproto.mesh.MeshJointTranslations;
import com.lumiyaviewer.lumiya.slproto.messages.ObjectAnimation;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectInfo;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectPrimInfo;
import com.lumiyaviewer.lumiya.slproto.prims.PrimDrawParams;
import com.lumiyaviewer.lumiya.slproto.prims.PrimVolumeParams;
import com.lumiyaviewer.lumiya.slproto.textures.MutableSLTextureEntryFace;
import com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntry;
import com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntryFace;

/* BUILD 9.98: placed/rezzed animesh animation + placement seams.
 * Rig only; device verdict pending, nothing confirmed. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, manifest = Config.NONE)
public class Build998SeamsTest {
    @After public void tearDown() { ControlAvatars.clearAll(); }

    private static String src(String p) throws Exception {
        return new String(Files.readAllBytes(Paths.get(
            "../app/src/main/java/com/lumiyaviewer/lumiya/" + p)), "UTF-8");
    }

    static SLTextureEntry textureEntry() {
        MutableSLTextureEntryFace m = new MutableSLTextureEntryFace(-1);
        m.setRGBA(0);
        m.setTextureID(UUID.randomUUID());
        m.setRepeatU(1.0f);
        m.setRepeatV(1.0f);
        SLTextureEntryFace f = SLTextureEntryFace.create(m);
        SLTextureEntryFace[] faces = new SLTextureEntryFace[32];
        for (int i = 0; i < 8; i++) faces[i] = f;
        return SLTextureEntry.create(f, faces);
    }

    static SLObjectPrimInfo prim(int localID, int flags, UUID uuid)
            throws Exception {
        SLObjectPrimInfo obj = new SLObjectPrimInfo();
        Field uf = SLObjectInfo.class.getDeclaredField("uuid");
        uf.setAccessible(true);
        uf.set(obj, uuid != null ? uuid : UUID.randomUUID());
        obj.setLocalID(localID);
        PrimVolumeParams v = new PrimVolumeParams();
        v.ExtendedMeshFlags = flags;
        v.ExtendedMeshFlagsPresent = true;
        Field pf = SLObjectInfo.class.getDeclaredField("primDrawParams");
        pf.setAccessible(true);
        pf.set(obj, new PrimDrawParams(v, textureEntry()));
        Field af = SLObjectInfo.class.getDeclaredField("animatedObjectFlag");
        af.setAccessible(true);
        af.setBoolean(obj, (flags
            & PrimVolumeParams.EXTENDED_MESH_ANIMATED_FLAG) != 0);
        return obj;
    }

    static ObjectAnimation animMsg(UUID sender, UUID[] anims, int[] seqs) {
        ObjectAnimation msg = new ObjectAnimation();
        msg.Sender_Field.ID = sender;
        for (int i = 0; i < anims.length; i++) {
            ObjectAnimation.AnimationList e =
                new ObjectAnimation.AnimationList();
            e.AnimID = anims[i];
            e.AnimSequenceID = seqs[i];
            msg.AnimationList_Fields.add(e);
        }
        return msg;
    }

    @SuppressWarnings("unchecked")
    static void backdate(ControlAvatar cav, UUID anim, int seq, long since)
            throws Exception {
        Field f = ControlAvatar.class.getDeclaredField("sequenceInfos");
        f.setAccessible(true);
        Map<UUID, AnimationSequenceInfo> map =
            (Map<UUID, AnimationSequenceInfo>) f.get(cav);
        synchronized (map) {
            map.put(anim, AnimationSequenceInfo.newSequence(anim, since, seq));
        }
    }

    @Test public void seqChangeRestartsClock() throws Exception {
        SLObjectPrimInfo root = prim(1001, 1, null);
        ControlAvatar cav = ControlAvatars.forObject(root);
        assertNotNull(cav);
        UUID anim = UUID.randomUUID();
        root.ApplyObjectAnimation(animMsg(root.getId(),
            new UUID[]{anim}, new int[]{5}));
        cav.updateAnimations();
        long old = System.currentTimeMillis() - 60000L;
        backdate(cav, anim, 5, old);
        // Script restart: new sequence ID while tracked/live.
        // Firestorm startMotion on seq diff; resequence kept
        // runningSince forever (play once, T-pose forever).
        root.ApplyObjectAnimation(animMsg(root.getId(),
            new UUID[]{anim}, new int[]{6}));
        long before = System.currentTimeMillis();
        cav.updateAnimations();
        AnimationSequenceInfo info = cav.getSequenceInfos().get(anim);
        assertEquals(6, info.sequenceID);
        assertTrue("runningSince restarted to now: " + info.runningSince
            + " before=" + before, info.runningSince >= before - 1000L);
        assertEquals("previous sequence eases out", 5,
            info.stoppingSequenceID);
    }

    @Test public void sameSeqNoRestartAndCoalescedStopStart()
            throws Exception {
        SLObjectPrimInfo root = prim(1002, 1, null);
        ControlAvatar cav = ControlAvatars.forObject(root);
        UUID anim = UUID.randomUUID();
        root.ApplyObjectAnimation(animMsg(root.getId(),
            new UUID[]{anim}, new int[]{6}));
        cav.updateAnimations();
        long old = System.currentTimeMillis() - 60000L;
        backdate(cav, anim, 6, old);
        // Same-seq resend (finished + still signaled): no
        // restart, no invented looping of a non-loop asset.
        root.ApplyObjectAnimation(animMsg(root.getId(),
            new UUID[]{anim}, new int[]{6}));
        cav.updateAnimations();
        assertEquals(old, cav.getSequenceInfos().get(anim).runningSince);
        // Stop+start coalesced between frames: only the final
        // set is polled, seq diff must still restart.
        root.ApplyObjectAnimation(animMsg(root.getId(),
            new UUID[0], new int[0]));
        root.ApplyObjectAnimation(animMsg(root.getId(),
            new UUID[]{anim}, new int[]{7}));
        long before = System.currentTimeMillis();
        cav.updateAnimations();
        AnimationSequenceInfo info = cav.getSequenceInfos().get(anim);
        assertEquals(7, info.sequenceID);
        assertTrue(info.runningSince >= before - 1000L);
    }

    @Test public void earlyMessageStoredAndAppliedOnArrival()
            throws Exception {
        SLParcelInfo parcel = new SLParcelInfo();
        UUID sender = UUID.randomUUID();
        UUID anim = UUID.randomUUID();
        parcel.ApplyObjectAnimation$app_debug(
            animMsg(sender, new UUID[]{anim}, new int[]{3}));
        assertEquals(1, parcel.earlyObjectAnimationCount());
        assertTrue(parcel.hasEarlyObjectAnimation(sender));
        SLObjectPrimInfo obj = prim(5001, 1, sender);
        assertTrue(parcel.addObject$app_debug(obj));
        assertEquals(Integer.valueOf(3),
            obj.getSignaledObjectAnimations().get(anim));
        assertEquals(0, parcel.earlyObjectAnimationCount());
        // Bounded: cap 256, oldest evicted.
        UUID first = UUID.randomUUID();
        parcel.ApplyObjectAnimation$app_debug(
            animMsg(first, new UUID[]{anim}, new int[]{1}));
        for (int i = 0; i < 300; i++) {
            parcel.ApplyObjectAnimation$app_debug(animMsg(
                UUID.randomUUID(), new UUID[]{anim}, new int[]{1}));
        }
        assertEquals(256, parcel.earlyObjectAnimationCount());
        assertFalse(parcel.hasEarlyObjectAnimation(first));
    }

    @Test public void childSenderUnionAllLinksetVolumes()
            throws Exception {
        SLObjectPrimInfo root = prim(2001, 1, null);
        SLObjectPrimInfo plainChild = prim(2002, 0, null);
        root.getTreeNode().addChild(plainChild.getTreeNode());
        ControlAvatar cav = ControlAvatars.forObject(root);
        assertNotNull(cav);
        // Firestorm isAnimatedObject root-walks: every child of
        // a flagged root is an animated volume for signals.
        assertTrue(cav.managesPrim(plainChild));
        assertTrue(cav.getAnimatedVolumes().contains(plainChild));
        SLObjectPrimInfo unrelated = prim(2003, 0, null);
        assertFalse(cav.managesPrim(unrelated));
        UUID anim = UUID.randomUUID();
        plainChild.ApplyObjectAnimation(animMsg(plainChild.getId(),
            new UUID[]{anim}, new int[]{9}));
        cav.updateAnimations();
        assertEquals(9, cav.getSequenceInfos().get(anim).sequenceID);
        assertTrue(cav.isPlaying());
    }

    @Test public void standalonePelvisZeroParity() {
        MeshJointTranslations fold = new MeshJointTranslations();
        assertTrue(ControlAvatar.applyPelvisZeroParity(
            fold, 0, false, true, 2));
        float[] p = fold.jointTranslations.get(SLSkeletonBoneID.mPelvis);
        assertNotNull(p);
        assertEquals(0f, p[0], 0f);
        assertEquals(0f, p[1], 0f);
        assertEquals(0f, p[2], 0f);
        // Override present: strict no-op, standalone too.
        MeshJointTranslations over = new MeshJointTranslations();
        over.jointTranslations.put(SLSkeletonBoneID.mPelvis,
            new float[]{0.1f, 0f, 0.2f});
        assertFalse(ControlAvatar.applyPelvisZeroParity(
            over, 0, false, true, 2));
        assertEquals(0.2f, over.jointTranslations.get(
            SLSkeletonBoneID.mPelvis)[2], 0f);
        // Centre (40, parked) and HUD (35) excluded; nested
        // under a prim (neither attached nor standalone) too.
        assertFalse(ControlAvatar.applyPelvisZeroParity(
            new MeshJointTranslations(), 40, true, false, 2));
        assertFalse(ControlAvatar.applyPelvisZeroParity(
            new MeshJointTranslations(), 35, true, false, 2));
        assertFalse(ControlAvatar.applyPelvisZeroParity(
            new MeshJointTranslations(), 40, false, true, 2));
        assertFalse(ControlAvatar.applyPelvisZeroParity(
            new MeshJointTranslations(), 0, false, false, 2));
        // Attached bone point unchanged (build-68 fence shape).
        assertTrue(ControlAvatar.applyPelvisZeroParity(
            new MeshJointTranslations(), 10, true, false, 2));
        // No rigged members: does not engage.
        assertFalse(ControlAvatar.applyPelvisZeroParity(
            new MeshJointTranslations(), 0, false, true, 0));
    }

    @Test public void extraParamsExtendedMeshRoute() throws Exception {
        SLObjectPrimInfo obj = prim(3001, 0, null);
        assertFalse(obj.isAnimatedObject());
        obj.applyExtendedMeshExtraParams(new byte[]{1, 0, 0, 0}, true);
        assertTrue(obj.isAnimatedObject());
        obj.applyExtendedMeshExtraParams(new byte[]{0, 0, 0, 0}, true);
        assertFalse(obj.isAnimatedObject());
        obj.applyExtendedMeshExtraParams(new byte[]{1, 0, 0, 0}, true);
        assertTrue(obj.isAnimatedObject());
        obj.applyExtendedMeshExtraParams(null, false);
        assertFalse(obj.isAnimatedObject());
        String circuit = src("slproto/SLAgentCircuit.java");
        assertTrue(circuit.contains("applyExtendedMeshExtraParams"));
        assertTrue(circuit.contains("112"));
    }

    @Test public void seenVersionsKeyedByUuidNotLocalId()
            throws Exception {
        SLObjectPrimInfo root = prim(4001, 1, null);
        SLObjectPrimInfo child = prim(4002, 0, null);
        root.getTreeNode().addChild(child.getTreeNode());
        ControlAvatar cav = ControlAvatars.forObject(root);
        UUID anim = UUID.randomUUID();
        child.ApplyObjectAnimation(animMsg(child.getId(),
            new UUID[]{anim}, new int[]{1}));
        Method maybe = ControlAvatar.class.getDeclaredMethod(
            "maybeUpdateAnimations", List.class);
        maybe.setAccessible(true);
        List<SLObjectInfo> linkset = Arrays.asList(
            (SLObjectInfo) root, (SLObjectInfo) child);
        maybe.invoke(cav, linkset);
        assertEquals(1, cav.getSequenceInfos().get(anim).sequenceID);
        // Local-ID reuse: same localID, same version (1), new
        // object UUID signaling seq 2 must not be missed.
        Field uf = SLObjectInfo.class.getDeclaredField("uuid");
        uf.setAccessible(true);
        uf.set(child, UUID.randomUUID());
        child.ApplyObjectAnimation(animMsg(child.getId(),
            new UUID[]{anim}, new int[]{2}));
        Field vf = SLObjectInfo.class.getDeclaredField(
            "objectAnimationVersion");
        vf.setAccessible(true);
        vf.setInt(child, 1);
        maybe.invoke(cav, linkset);
        assertEquals(2, cav.getSequenceInfos().get(anim).sequenceID);
    }

    /* BUILD 9.103: dev tools RESTORED again at
     * Nessa's direction (removed clean 9.102) with
     * scan defects fixed. Presence pins replace the
     * 9.102 absence ones. */
    @Test public void devToolsRestored() throws Exception {
        assertNotNull(Class.forName(
            "com.lumiyaviewer.lumiya.ui.render.DevScan"));
        String wva = src("ui/render/WorldViewActivity.java");
        assertTrue(wva.contains("setupDevScanButton"));
        assertTrue(wva.contains("devScanSessionContext"));
        assertTrue(wva.contains("build: 9.103"));
    }

    @Test public void sourcePins() throws Exception {
        String cav = src("render/animesh/ControlAvatar.java");
        assertFalse("CAV no longer resequences",
            cav.contains("AnimationSequenceInfo.resequence"));
        String avatar = src("render/avatar/AvatarVisualState.java");
        assertTrue("avatar resequence semantics untouched",
            avatar.contains("resequence(existing"));
        String wva = src("ui/render/WorldViewActivity.java");
        assertTrue("dev tools restored 9.103",
            wva.contains("devScanSessionContext"));
    }
}
