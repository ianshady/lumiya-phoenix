import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;
import com.lumiyaviewer.lumiya.render.DrawableObject;
import com.lumiyaviewer.lumiya.render.RenderContext;
import com.lumiyaviewer.lumiya.render.animesh.ControlAvatar;
import com.lumiyaviewer.lumiya.render.animesh.ControlAvatars;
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
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * BUILD 47 (F2) -- a control avatar's rigged fold must keep
 * collecting after the first collection (census-vs-build46-audit.md).
 *
 * Pre-47, ControlAvatar.runAnimations called refreshRiggedMeshes()
 * only while the collected set was empty (plus an animation
 * first-play leg), so the first NON-EMPTY collection was permanent:
 * a linkset prim whose mesh data landed afterwards -- the census
 * session's load-bearing pattern, 14,015 "mesh asset not loaded"
 * retries that later convert in Firestorm -- never folded into the
 * control skeleton, and its joint overrides never applied. This is
 * the channel Guysho's and Surfurry's full-body animesh deformations
 * live in (named-furries-resolved.md: zero own-skeleton overrides;
 * everything folds into their CAV skeletons).
 *
 * The fixture builds a worn animesh linkset (root + one child) from
 * wire bytes, collects and builds its control skeleton, then lands
 * a SECOND child late and drives runAnimations -- the production
 * per-frame entry -- and requires the late prim to fold: version
 * bumped, a new skeleton built from the enlarged set. A further
 * runAnimations must NOT bump the version again (the refresh stays
 * change-gated; the fix is the unconditional CALL, not a rebuild
 * every frame).
 *
 * Shape-rig gate: the skeleton build constructs a real
 * AvatarSkeleton from the avatar asset set (like
 * AnimeshControlAvatarTest / AnimeshDrawLivenessTest).
 *
 * BUILD 53 note: the F2 property this suite proves is unchanged
 * and is now the continuous-reconciliation property (change 3) --
 * the same unconditional per-frame re-collection, with the
 * "build" it schedules renamed a reconciliation (the composition
 * is identical; the skeleton it lands on exists from creation).
 * ReconciliationTest covers the wider lifecycle (linkset-wide
 * membership, detach); this suite remains the focused F2 proof.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, manifest = Config.NONE)
public class CavLateFoldTest {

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

    // ---------------- fixtures (mirroring AnimeshDrawLivenessTest) ----------------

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

    static SLObjectPrimInfo primFixture(int localID, int parentID) throws Exception {
        SLObjectPrimInfo prim = new SLObjectPrimInfo();
        prim.ApplyObjectUpdate(fullUpdate(UUID.randomUUID(), localID, parentID, 1));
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
    // in the live draw list, but the fixture's objects reference them
    // only weakly -- without this list the root/child1 entries are
    // GC'd during the (allocation-heavy) skeleton builds and the
    // second collection sees only the most recently wired prim.
    static final java.util.List<DrawListPrimEntry> WIRED_ENTRIES = new java.util.ArrayList<>();

    static void wireDrawListEntry(SLObjectInfo obj, DrawableObject drawable) throws Exception {
        DrawListPrimEntry entry = new DrawListPrimEntry(obj);
        WIRED_ENTRIES.add(entry);
        setField(entry, DrawListPrimEntry.class, "drawableObject",
                new java.lang.ref.WeakReference<>(drawable));
        setField(obj, SLObjectInfo.class, "drawListEntry",
                new java.lang.ref.WeakReference<DrawListObjectEntry>(entry));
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

    // BUILD 53 adaptation: the applied fold version (was
    // lastBuiltRiggedVersion in the gated-build lifecycle); the
    // await now waits for a reconciliation APPLICATION, since the
    // skeleton itself exists from creation.
    static int lastReconciledVersion(ControlAvatar cav) throws Exception {
        Field f = ControlAvatar.class.getDeclaredField("lastReconciledVersion");
        f.setAccessible(true);
        return f.getInt(cav);
    }

    static void awaitReconciled(ControlAvatar cav, int wantVersion) throws Exception {
        long deadline = System.currentTimeMillis() + 20000;
        while (System.currentTimeMillis() < deadline) {
            if (cav.getSkeleton() != null && lastReconciledVersion(cav) >= wantVersion) {
                return;
            }
            Thread.sleep(25);
        }
    }

    // ---------------- the late-fold composition ----------------

    @Test
    public void primLandingAfterFirstCollectionStillFolds() throws Exception {
        SLObjectAvatarInfo avatar = avatarFixture(9301);

        SLObjectPrimInfo root = primFixture(9302, 9301);
        SLObjectPrimInfo child1 = primFixture(9303, 9302);
        avatar.addChild(root);
        root.addChild(child1);
        assertTrue("fixture sanity: root records the ANIMATED flag", root.isAnimatedObject());
        assertTrue("fixture sanity: child records the ANIMATED flag", child1.isAnimatedObject());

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

        // First collection + reconciliation: root and child1 fold.
        cav.refreshRiggedMeshes();
        int v1 = version(cav);
        assertTrue("first collection found both prims", riggedMeshes(cav).size() == 2);
        awaitReconciled(cav, v1);
        assertNotNull("control skeleton exists", cav.getSkeleton());
        assertEquals("first reconciliation consumed the first version", v1, lastReconciledVersion(cav));

        // The second child lands LATE -- after the first collection
        // and build are complete (its mesh data arrived later, the
        // census's converting-retry pattern).
        SLObjectPrimInfo child2 = primFixture(9304, 9302);
        root.addChild(child2);
        DrawableObject child2Drawable = riggedDrawable(child2);
        wireDrawListEntry(child2, child2Drawable);

        // The production per-frame entry. Pre-47 this call did NOT
        // re-collect (the set was non-empty), so child2 never folded
        // and the version stayed at v1 forever.
        runAnimations(cav);

        int v2 = version(cav);
        assertTrue("runAnimations re-collected: version bumped " + v1 + " -> " + v2, v2 > v1);
        assertTrue("late prim folded into the rigged set",
                riggedMeshes(cav).contains(child2Drawable));
        assertEquals(3, riggedMeshes(cav).size());

        // The enlarged set actually reconciles a new control skeleton.
        awaitReconciled(cav, v2);
        assertEquals("reconciled skeleton consumed the new version", v2, lastReconciledVersion(cav));
        assertNotNull(cav.getSkeleton());

        // Steady state: another frame does not re-bump (the refresh
        // is change-gated; F2 is the unconditional call, not a
        // per-frame rebuild).
        runAnimations(cav);
        assertEquals("no change, no version bump", v2, version(cav));

        System.out.println("BUILD47 F2: late prim folded, version " + v1 + " -> " + v2
                + ", skeleton rebuilt, steady state stable");
    }
}
