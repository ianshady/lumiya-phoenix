import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertTrue;

import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;
import com.lumiyaviewer.lumiya.render.DrawableObject;
import com.lumiyaviewer.lumiya.render.RenderContext;
import com.lumiyaviewer.lumiya.render.animesh.ControlAvatar;
import com.lumiyaviewer.lumiya.render.animesh.ControlAvatars;
import com.lumiyaviewer.lumiya.render.avatar.AvatarSkeleton;
import com.lumiyaviewer.lumiya.render.avatar.DrawableAttachments;
import com.lumiyaviewer.lumiya.render.drawable.DrawablePrim;
import com.lumiyaviewer.lumiya.render.spatial.DrawListObjectEntry;
import com.lumiyaviewer.lumiya.render.spatial.DrawListPrimEntry;
import com.lumiyaviewer.lumiya.slproto.messages.ObjectUpdate;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectAvatarInfo;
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
import java.lang.reflect.Method;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * BUILD 53 (structural rebuild, change 3) -- CONTINUOUS
 * RECONCILIATION of joint overrides onto the existing skeleton.
 *
 * Builds 45-52 composed the control skeleton in a trigger-gated
 * build: the fold collected on a rigged-set change, a draw/ensure
 * call with a non-empty set, or an animation first play -- and
 * the collection itself admitted only the root and self-flagged
 * children (managesPrim), so a flagged root's unflagged rigged
 * children polled as an empty fold forever. Build 53 keeps the
 * composition identical (fresh MeshJointTranslations over the
 * collected set: per-mesh-UUID winners, F1 lock-scale provenance,
 * F3 admission, F4 pelvis gate -- all inside the accumulator and
 * AvatarSkeleton, untouched) but changes WHEN and HOW OFTEN it
 * runs: the collection is the whole linkset, it is re-polled on
 * every runAnimations (every drawn frame), and any change
 * requests a reconciliation pass that layers the fold onto the
 * skeleton state by replacement. A mesh arriving late starts
 * contributing late, with no trigger event; a mesh leaving takes
 * its overrides with it. Firestorm's shape: the walk plus the
 * mesh-loaded re-offers, converging continuously.
 *
 * This suite drives a worn animated linkset (root + child, the
 * child deliberately parsed WITHOUT its own flag bit -- the
 * pre-53 fold never collected such a prim at all) and requires:
 *  (a) the first frame-poll collects BOTH prims (membership is
 *      the linkset, not the per-prim flag) and the reconciliation
 *      applies: applied version advances, the skeleton instance
 *      is replaced by the reconciled one;
 *  (b) a second child whose mesh data lands LATE starts
 *      contributing after nothing but the next frame poll -- the
 *      test calls no build/reconcile trigger (none is public);
 *  (c) unwiring that child (its drawable leaves the draw list --
 *      the detach/swap case) re-reconciles: membership drops and
 *      the skeleton is replaced again;
 *  (d) the CAVEVT record shows the lifecycle: create, then
 *      applied events whose members= counts track the set
 *      2 -> 3 -> 2;
 *  (e) steady state: a further frame poll with no change bumps
 *      nothing and replaces nothing.
 *
 * Shape-rig gate: reconciliation constructs real AvatarSkeletons
 * (like CavLateFoldTest).
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, manifest = Config.NONE)
public class ReconciliationTest {

    @After
    public void tearDown() {
        ControlAvatars.clearAll();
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

    static Object getField(Object target, Class<?> cls, String name) throws Exception {
        Field f = cls.getDeclaredField(name);
        f.setAccessible(true);
        return f.get(target);
    }

    static void setUuid(SLObjectInfo obj, UUID uuid) throws Exception {
        Field f = SLObjectInfo.class.getDeclaredField("uuid");
        f.setAccessible(true);
        f.set(obj, uuid);
    }

    // ---------------- fixtures (mirroring CavLateFoldTest) ----------------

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

    static SLObjectAvatarInfo avatarFixture(int localID) throws Exception {
        UUID avatarUUID = UUID.randomUUID();
        SLObjectAvatarInfo avatar = new SLObjectAvatarInfo(avatarUUID, UUID.randomUUID(), false);
        setUuid(avatar, avatarUUID);
        avatar.setLocalID(localID);
        return avatar;
    }

    static SLObjectPrimInfo primFixture(int localID, int parentID, int flags) throws Exception {
        SLObjectPrimInfo prim = new SLObjectPrimInfo();
        prim.ApplyObjectUpdate(fullUpdate(UUID.randomUUID(), localID, parentID, flags));
        prim.setIsAttachmentAll(true);
        return prim;
    }

    static DrawableObject riggedDrawable(SLObjectInfo objInfo) throws Exception {
        sun.misc.Unsafe u = unsafe();
        DrawablePrim prim = (DrawablePrim) u.allocateInstance(DrawablePrim.class);
        setField(prim, DrawablePrim.class, "isRiggedMesh", Boolean.TRUE);
        Object geometry = u.allocateInstance(
                Class.forName("com.lumiyaviewer.lumiya.render.drawable.DrawableGeometry"));
        setField(prim, DrawablePrim.class, "volumeGeometry", geometry);
        DrawableObject drawable = (DrawableObject) u.allocateInstance(DrawableObject.class);
        setField(drawable, DrawableObject.class, "objInfo", objInfo);
        setField(drawable, DrawableObject.class, "drawablePrim", prim);
        return drawable;
    }

    // Strong references to the wired entries: production holds them
    // in the live draw list, but the fixture's objects reference
    // them only weakly (the CavLateFoldTest pattern).
    static final List<DrawListPrimEntry> WIRED_ENTRIES = new ArrayList<>();

    static void wireDrawListEntry(SLObjectInfo obj, DrawableObject drawable) throws Exception {
        DrawListPrimEntry entry = new DrawListPrimEntry(obj);
        WIRED_ENTRIES.add(entry);
        setField(entry, DrawListPrimEntry.class, "drawableObject",
                new java.lang.ref.WeakReference<>(drawable));
        setField(obj, SLObjectInfo.class, "drawListEntry",
                new java.lang.ref.WeakReference<DrawListObjectEntry>(entry));
    }

    static void unwireDrawListEntry(SLObjectInfo obj) throws Exception {
        setField(obj, SLObjectInfo.class, "drawListEntry", null);
    }

    static ControlAvatar controlAvatarFor(DrawableObject drawable) throws Exception {
        Method m = DrawableAttachments.class.getDeclaredMethod("controlAvatarFor", DrawableObject.class);
        m.setAccessible(true);
        return (ControlAvatar) m.invoke(null, drawable);
    }

    static void runAnimations(ControlAvatar cav) throws Exception {
        Method m = ControlAvatar.class.getDeclaredMethod("runAnimations", RenderContext.class);
        m.setAccessible(true);
        m.invoke(cav, (RenderContext) null);
    }

    @SuppressWarnings("unchecked")
    static List<DrawableObject> riggedMeshes(ControlAvatar cav) throws Exception {
        return (List<DrawableObject>) getField(cav, ControlAvatar.class, "riggedMeshes");
    }

    static int version(ControlAvatar cav) throws Exception {
        return ((AtomicInteger) getField(cav, ControlAvatar.class, "riggedMeshesVersion")).get();
    }

    static int lastReconciledVersion(ControlAvatar cav) throws Exception {
        Field f = ControlAvatar.class.getDeclaredField("lastReconciledVersion");
        f.setAccessible(true);
        return f.getInt(cav);
    }

    static void awaitReconciled(ControlAvatar cav, int wantVersion) throws Exception {
        long deadline = System.currentTimeMillis() + 20000;
        while (System.currentTimeMillis() < deadline) {
            if (lastReconciledVersion(cav) >= wantVersion) {
                return;
            }
            Thread.sleep(25);
        }
    }

    @SuppressWarnings("unchecked")
    static List<String> eventHistory(ControlAvatar cav) throws Exception {
        Field f = ControlAvatar.class.getDeclaredField("diagCavEventHistory");
        f.setAccessible(true);
        synchronized (cav) {
            return new ArrayList<>((List<String>) f.get(cav));
        }
    }

    static List<Integer> appliedMemberCounts(ControlAvatar cav) throws Exception {
        List<Integer> out = new ArrayList<>();
        for (String e : eventHistory(cav)) {
            if (e.contains(" evt=applied ")) {
                int i = e.indexOf(" members=");
                assertTrue("applied line carries members=: " + e, i >= 0);
                int start = i + " members=".length();
                int end = e.indexOf(' ', start);
                out.add(Integer.valueOf(e.substring(start, end < 0 ? e.length() : end)));
            }
        }
        return out;
    }

    // ---------------- the reconciliation lifecycle ----------------

    @Test
    public void lateMeshContributesAndDetachRemovesWithoutTriggers() throws Exception {
        SLObjectAvatarInfo avatar = avatarFixture(9801);

        // The root carries the ANIMATED flag; child1 deliberately
        // does NOT -- the pre-53 fold's managesPrim filter never
        // collected such a prim, so this fixture's first collection
        // is itself the change-3 membership proof.
        SLObjectPrimInfo root = primFixture(9802, 9801, 1);
        SLObjectPrimInfo child1 = primFixture(9803, 9802, 0);
        avatar.addChild(root);
        root.addChild(child1);
        assertTrue("fixture sanity: root records the ANIMATED flag", root.isAnimatedObject());
        assertFalse("fixture sanity: child1 carries no flag of its own", child1.isAnimatedObject());

        DrawableObject rootDrawable = riggedDrawable(root);
        wireDrawListEntry(root, rootDrawable);
        DrawableObject child1Drawable = riggedDrawable(child1);
        wireDrawListEntry(child1, child1Drawable);

        Multimap<Integer, DrawableObject> byPoint = ArrayListMultimap.create();
        byPoint.put(Integer.valueOf(10), rootDrawable);
        byPoint.put(Integer.valueOf(10), child1Drawable);
        new DrawableAttachments(byPoint);

        ControlAvatar cav = controlAvatarFor(rootDrawable);
        assertNotNull("a control avatar exists for the flagged linkset", cav);
        AvatarSkeleton creationSkeleton = cav.getSkeleton();
        assertNotNull("the skeleton exists at creation (change 2)", creationSkeleton);

        // (a) First collection + reconciliation. refreshRiggedMeshes
        // is called directly here to make the first fold
        // deterministic; from (b) on, only the frame poll runs it.
        cav.refreshRiggedMeshes();
        int v1 = version(cav);
        assertEquals("first collection found BOTH prims (linkset membership)",
                2, riggedMeshes(cav).size());
        assertTrue("the unflagged rigged child was collected",
                riggedMeshes(cav).contains(child1Drawable));
        awaitReconciled(cav, v1);
        assertEquals("first reconciliation applied the first version",
                v1, lastReconciledVersion(cav));
        runAnimations(cav); // swap the reconciled skeleton in
        AvatarSkeleton skelA = cav.getSkeleton();
        assertNotSame("reconciliation replaced the creation skeleton",
                creationSkeleton, skelA);

        // (b) A second child lands LATE. Nothing calls any build or
        // reconcile trigger -- there is none to call. The next
        // frame poll (runAnimations, the production per-frame
        // entry) collects it and its overrides start contributing.
        SLObjectPrimInfo child2 = primFixture(9804, 9802, 0);
        root.addChild(child2);
        DrawableObject child2Drawable = riggedDrawable(child2);
        wireDrawListEntry(child2, child2Drawable);
        runAnimations(cav);
        int v2 = version(cav);
        assertTrue("frame poll re-collected: version bumped " + v1 + " -> " + v2, v2 > v1);
        assertTrue("late prim folded into the rigged set",
                riggedMeshes(cav).contains(child2Drawable));
        assertEquals(3, riggedMeshes(cav).size());
        awaitReconciled(cav, v2);
        runAnimations(cav);
        AvatarSkeleton skelB = cav.getSkeleton();
        assertNotSame("the enlarged fold reconciled a new skeleton", skelA, skelB);

        // (c) The late child leaves the draw list (detach/swap):
        // the next poll drops it and the reconciliation removes
        // its contribution.
        unwireDrawListEntry(child2);
        runAnimations(cav);
        int v3 = version(cav);
        assertTrue("detach poll re-collected: version bumped " + v2 + " -> " + v3, v3 > v2);
        assertEquals("detached prim left the rigged set", 2, riggedMeshes(cav).size());
        assertFalse(riggedMeshes(cav).contains(child2Drawable));
        awaitReconciled(cav, v3);
        runAnimations(cav);
        AvatarSkeleton skelC = cav.getSkeleton();
        assertNotSame("the shrunken fold reconciled a new skeleton", skelB, skelC);

        // (d) The CAVEVT record: create, then applied events whose
        // member counts track the set 2 -> 3 -> 2.
        List<Integer> applied = appliedMemberCounts(cav);
        assertEquals("three reconciliations applied (2, 3, then 2 members)",
                java.util.Arrays.asList(2, 3, 2), applied);

        // (e) Steady state: another frame poll changes nothing.
        runAnimations(cav);
        assertEquals("no change, no version bump", v3, version(cav));
        assertEquals("no change, no new reconciliation", v3, lastReconciledVersion(cav));

        System.out.println("BUILD53 reconciliation: linkset membership, late mesh "
                + "contributes via frame poll, detach removes, applied members 2->3->2 OK");
    }
}
