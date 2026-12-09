import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.UUID;

import com.lumiyaviewer.lumiya.render.DrawableObject;
import com.lumiyaviewer.lumiya.render.animesh.ControlAvatar;
import com.lumiyaviewer.lumiya.render.animesh.ControlAvatars;
import com.lumiyaviewer.lumiya.render.avatar.DrawableAttachments;
import com.lumiyaviewer.lumiya.render.drawable.DrawablePrim;
import com.lumiyaviewer.lumiya.slproto.messages.ObjectUpdate;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectAvatarInfo;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectInfo;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectPrimInfo;
import com.lumiyaviewer.lumiya.slproto.prims.PrimDrawParams;
import com.lumiyaviewer.lumiya.slproto.prims.PrimVolumeParams;
import com.lumiyaviewer.lumiya.slproto.textures.MutableSLTextureEntryFace;
import com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntry;
import com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntryFace;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;

/**
 * BUILD 53 (structural rebuild, change 1) -- LIVE ROOT-LEVEL
 * CLASSIFICATION.
 *
 * Firestorm answers "is this an animated object?" from the
 * LINKSET ROOT's current extended-mesh flags, every time it is
 * asked (LLVOVolume::isAnimatedObject walks to the root): one
 * answer per linkset, live, never stale, never disagreeing
 * within the linkset. Builds 45-52 recorded the flag per object
 * at parse time and then consumed it per prim -- the draw path
 * admitted children by their OWN flag (managesPrim) and the
 * attachments test OR-ed the prim's flag with the root's, so the
 * answer was a per-prim property that could split a linkset.
 *
 * Build 53 routes by SLObjectInfo.isAnimatedLinkset(): the root's
 * own recorded flag field, read at ask time. The recorded field
 * itself (builds 45/46) stays as the root's data -- it is the
 * root's own parsed volume state, updated exactly when the sim
 * re-parses the root with the extended-mesh block -- but no
 * routing decision reads a per-prim flag or a pooled params
 * object any more.
 *
 * Scenarios:
 *  (a) root flagged, child NOT flagged: the child classifies
 *      animated and resolves the root's control avatar (the
 *      linkset answer covers every prim).
 *  (b) root NOT flagged, child flagged: the child classifies
 *      NOT animated and resolves no control avatar -- a stray
 *      child bit cannot split or hijack the linkset. (Pre-53,
 *      isWornAnimesh answered true here.)
 *  (c) a root flag flip re-classifies the WHOLE linkset at the
 *      next ask, in both directions, with no rebuild in between.
 *  (d) primDrawParams churn cannot move the answer -- the
 *      build-45 freeze scenario, structurally: the live read
 *      consults the root's own flag field, never the pooled
 *      params whose wholesale replacement was the freeze
 *      mechanism.
 *  (e) consistency: at every step, every prim of the linkset
 *      reports the same answer.
 *
 * Standard rig: routing/classification only. (Control-avatar
 * construction on this asset-less board degrades through
 * ControlAvatar.createDefaultSkeleton's environment guard, which
 * is precisely what lets the routing properties be proven here;
 * skeleton existence itself is proven on the shape board by
 * SkeletonAtCreationTest.)
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class LiveClassificationTest {

    @After
    public void tearDown() {
        ControlAvatars.clearAll();
    }

    // ---------------- fixtures (mirroring AnimatedClassificationStabilityTest) ----------------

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

    static void setUuid(SLObjectInfo obj, UUID uuid) throws Exception {
        Field f = SLObjectInfo.class.getDeclaredField("uuid");
        f.setAccessible(true);
        f.set(obj, uuid);
    }

    /** Directly install draw params, bypassing any parse -- the
     *  pre-45 classification read whatever happened to be here. */
    static void installParams(SLObjectInfo obj, int flags) throws Exception {
        PrimVolumeParams v = new PrimVolumeParams();
        v.ExtendedMeshFlags = flags;
        Field f = SLObjectInfo.class.getDeclaredField("primDrawParams");
        f.setAccessible(true);
        f.set(obj, new PrimDrawParams(v, textureEntry()));
    }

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

    static DrawableObject riggedDrawable(SLObjectInfo objInfo) throws Exception {
        sun.misc.Unsafe u = unsafe();
        DrawablePrim prim = (DrawablePrim) u.allocateInstance(DrawablePrim.class);
        setField(prim, DrawablePrim.class, "isRiggedMesh", Boolean.TRUE);
        DrawableObject drawable = (DrawableObject) u.allocateInstance(DrawableObject.class);
        setField(drawable, DrawableObject.class, "objInfo", objInfo);
        setField(drawable, DrawableObject.class, "drawablePrim", prim);
        return drawable;
    }

    static boolean isWornAnimesh(DrawableObject drawable) throws Exception {
        Method m = DrawableAttachments.class.getDeclaredMethod("isWornAnimesh", DrawableObject.class);
        m.setAccessible(true);
        return (Boolean) m.invoke(null, drawable);
    }

    static ControlAvatar controlAvatarFor(DrawableObject drawable) throws Exception {
        Method m = DrawableAttachments.class.getDeclaredMethod("controlAvatarFor", DrawableObject.class);
        m.setAccessible(true);
        return (ControlAvatar) m.invoke(null, drawable);
    }

    /** A worn linkset: avatar -> root -> child, parsed from wire
     *  bytes with independent flag bits per volume. */
    static class Linkset {
        SLObjectPrimInfo root;
        SLObjectPrimInfo child;
        UUID rootUuid;
        UUID childUuid;
    }

    static Linkset linkset(int avatarLocal, int rootLocal, int rootFlags, int childFlags)
            throws Exception {
        SLObjectAvatarInfo avatar = new SLObjectAvatarInfo(
                UUID.randomUUID(), UUID.randomUUID(), false);
        UUID avatarUUID = UUID.randomUUID();
        // SLObjectAvatarInfo's own uuid is its constructor arg; the
        // stability suite's setUuid pattern is mirrored for safety.
        setUuid(avatar, avatarUUID);
        avatar.setLocalID(avatarLocal);
        Linkset ls = new Linkset();
        ls.rootUuid = UUID.randomUUID();
        ls.childUuid = UUID.randomUUID();
        ls.root = new SLObjectPrimInfo();
        ls.root.ApplyObjectUpdate(fullUpdate(ls.rootUuid, rootLocal, avatarLocal, rootFlags));
        ls.root.setIsAttachmentAll(true);
        ls.child = new SLObjectPrimInfo();
        ls.child.ApplyObjectUpdate(fullUpdate(ls.childUuid, rootLocal + 1, rootLocal, childFlags));
        ls.child.setIsAttachmentAll(true);
        avatar.addChild(ls.root);
        ls.root.addChild(ls.child);
        return ls;
    }

    // ---------------- (a) the root's answer covers unflagged children ----------------

    @Test
    public void unflaggedChildOfFlaggedRootClassifiesAnimated() throws Exception {
        Linkset ls = linkset(9701, 9702, 1, 0);
        assertTrue("root's own flag is set", ls.root.isAnimatedObject());
        assertFalse("child's own flag is clear (fixture)", ls.child.isAnimatedObject());

        assertTrue("child answers the linkset question: animated",
                ls.child.isAnimatedLinkset());
        assertTrue("child is classified worn-animesh by the partition test",
                isWornAnimesh(riggedDrawable(ls.child)));
        ControlAvatar cav = controlAvatarFor(riggedDrawable(ls.root));
        assertNotNull("the flagged root resolves its control avatar", cav);
        assertSame("the unflagged child resolves the SAME control avatar",
                cav, controlAvatarFor(riggedDrawable(ls.child)));
        System.out.println("BUILD53 live-class (a) unflagged child of flagged root OK");
    }

    // ---------------- (b) a stray child bit cannot hijack the linkset ----------------

    @Test
    public void flaggedChildOfUnflaggedRootClassifiesNotAnimated() throws Exception {
        Linkset ls = linkset(9711, 9712, 0, 1);
        assertFalse("root's own flag is clear (fixture)", ls.root.isAnimatedObject());
        assertTrue("child's own flag is set (fixture)", ls.child.isAnimatedObject());

        assertFalse("child answers the linkset question: NOT animated",
                ls.child.isAnimatedLinkset());
        assertFalse("the partition test does not class the child as worn animesh",
                isWornAnimesh(riggedDrawable(ls.child)));
        assertNull("no control avatar for the child",
                controlAvatarFor(riggedDrawable(ls.child)));
        assertNull("no control avatar for the root either",
                controlAvatarFor(riggedDrawable(ls.root)));
        assertNull("the registry agrees (direct resolution)",
                ControlAvatars.forObject(ls.child));
        System.out.println("BUILD53 live-class (b) stray child bit cannot hijack OK");
    }

    // ---------------- (c) a root flip re-classifies the whole linkset at once ----------------

    @Test
    public void rootFlipReclassifiesWholeLinksetAtNextAsk() throws Exception {
        Linkset ls = linkset(9721, 9722, 1, 0);
        ControlAvatar cav = controlAvatarFor(riggedDrawable(ls.child));
        assertNotNull("flagged: the linkset routes to its control avatar", cav);

        // The root's own data is re-parsed with the bit clear: a
        // genuine flag transition, the onSetExtendedMeshFlags
        // moment. No attachments rebuild, no re-attach -- the next
        // ask must already answer with the new classification, for
        // every prim at once.
        ls.root.ApplyObjectUpdate(fullUpdate(ls.rootUuid, 9722, 9721, 0));
        assertFalse("root answers not-animated after the flip", ls.root.isAnimatedLinkset());
        assertFalse("child answers not-animated after the flip", ls.child.isAnimatedLinkset());
        assertNull("child no longer resolves a control avatar",
                controlAvatarFor(riggedDrawable(ls.child)));
        assertNull("root no longer resolves a control avatar",
                controlAvatarFor(riggedDrawable(ls.root)));
        // The registry's own consultation (the standalone draw
        // path's seam) retires the stale entry on sight.
        assertNull("the registry resolves nothing for the unflagged root",
                ControlAvatars.forObject(ls.root));
        assertTrue("the stale control avatar was retired", cav.isDead());

        // And back: the flip is live in both directions.
        ls.root.ApplyObjectUpdate(fullUpdate(ls.rootUuid, 9722, 9721, 1));
        assertTrue("root answers animated again", ls.root.isAnimatedLinkset());
        assertTrue("child answers animated again", ls.child.isAnimatedLinkset());
        assertNotNull("the linkset routes to a control avatar again",
                controlAvatarFor(riggedDrawable(ls.child)));
        System.out.println("BUILD53 live-class (c) root flip re-classifies at once OK");
    }

    // ---------------- (d) params churn cannot move the answer (the freeze, structurally) ----------------

    @Test
    public void paramsChurnCannotMoveTheAnswer() throws Exception {
        Linkset ls = linkset(9731, 9732, 1, 0);
        // A foreign params install carrying flags=0 lands on the
        // ROOT (pooled-params replacement timing -- the pre-45
        // freeze mechanism, which re-read these params per check).
        installParams(ls.root, 0);
        assertTrue("foreign unflagged params on the root do not clear the answer",
                ls.root.isAnimatedLinkset());
        assertTrue("...for the child either", ls.child.isAnimatedLinkset());
        // Churn on the child is equally inert.
        installParams(ls.child, 0);
        assertTrue("child params churn does not move the answer",
                ls.child.isAnimatedLinkset());

        Linkset plain = linkset(9741, 9742, 0, 0);
        installParams(plain.root, 1);
        assertFalse("foreign flagged params cannot SET the answer",
                plain.root.isAnimatedLinkset());
        assertFalse("...for the child either", plain.child.isAnimatedLinkset());
        System.out.println("BUILD53 live-class (d) params churn inert (freeze scenario) OK");
    }

    // ---------------- (e) one answer per linkset, at every step ----------------

    @Test
    public void classificationIsConsistentWithinTheLinkset() throws Exception {
        Linkset ls = linkset(9751, 9752, 1, 1);
        SLObjectPrimInfo child2 = new SLObjectPrimInfo();
        child2.ApplyObjectUpdate(fullUpdate(UUID.randomUUID(), 9754, 9752, 0));
        child2.setIsAttachmentAll(true);
        ls.root.addChild(child2);

        assertTrue(ls.root.isAnimatedLinkset());
        assertEquals("root and flagged child agree",
                ls.root.isAnimatedLinkset(), ls.child.isAnimatedLinkset());
        assertEquals("root and unflagged child agree",
                ls.root.isAnimatedLinkset(), child2.isAnimatedLinkset());

        ls.root.ApplyObjectUpdate(fullUpdate(ls.rootUuid, 9752, 9751, 0));
        assertFalse(ls.root.isAnimatedLinkset());
        assertEquals("after the flip, root and flagged child still agree",
                ls.root.isAnimatedLinkset(), ls.child.isAnimatedLinkset());
        assertEquals("after the flip, root and unflagged child still agree",
                ls.root.isAnimatedLinkset(), child2.isAnimatedLinkset());
        System.out.println("BUILD53 live-class (e) per-linkset consistency OK");
    }
}
