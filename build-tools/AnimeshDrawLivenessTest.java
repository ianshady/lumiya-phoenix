import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;
import com.lumiyaviewer.lumiya.render.DrawableObject;
import com.lumiyaviewer.lumiya.render.animesh.ControlAvatar;
import com.lumiyaviewer.lumiya.render.animesh.ControlAvatars;
import com.lumiyaviewer.lumiya.res.executors.PrimComputeExecutor;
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
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * BUILD 46 -- Draw-partition liveness for a first-worn animesh.
 *
 * The build-45 regression (build45-animesh-regression-audit.md):
 * build 45's SS6 fallback in DrawableAttachments.Draw routes a
 * CAV-classified prim to the wearer-skeleton passes while its
 * control skeleton is unbuilt -- but a control skeleton builds
 * ONLY inside ControlAvatar.runAnimations, reachable ONLY via
 * drawPrim, which the fallback never calls for an unbuilt CAV.
 * The trigger and its only consumer were mutually exclusive: a
 * first-worn animesh (never rezzed standalone, where the scene
 * draw reaches drawPrim directly) never built its skeleton and
 * never animated. Build 37 worked because it called drawPrim for
 * every CAV prim unconditionally.
 *
 * Build 46 restores the trigger inside the partition itself: both
 * Draw branches call ControlAvatar.ensureSkeletonBuild() whenever
 * they find an unbuilt CAV, leaving the fallback pixels for that
 * frame exactly as build 45 drew them.
 *
 * This test drives that composition through production code:
 *  - a genuinely ANIMATED-flagged worn linkset, parsed from wire
 *    bytes and attached (worn first, never rezzed standalone);
 *  - the production classification seams DrawableAttachments
 *    itself uses (isWornAnimesh / controlAvatarFor);
 *  - the control avatar's rigged set collected through the real
 *    draw-list wiring (DrawListPrimEntry -> DrawableObject), the
 *    same lookup ControlAvatar.drawableOf performs at Draw time;
 *  - the exact ensureSkeletonBuild() call the partition makes,
 *    in the exact state the partition finds (CAV exists, skeleton
 *    unbuilt, nothing scheduled);
 *  - the async build landing on PrimComputeExecutor, after which
 *    the partition predicate (controlAvatarFor != null &&
 *    isSkeletonBuilt) selects the CAV passes for the prim.
 *
 * The literal GL draw calls inside Draw are not executed here --
 * no suite in this rig has ever run them (they need a live
 * RenderContext/program fixture); the two ensureSkeletonBuild
 * call sites inside Draw are instead proven in the shipped dex
 * (see build46-notes.md dexcheck), the same structural-proof
 * standard build 36 used for its GL-adjacent change.
 *
 * The skeleton build constructs a real AvatarSkeleton from the
 * avatar asset set, so this suite is a shape-rig gate (like
 * AnimeshControlAvatarTest): on the standard rig it fails with
 * the known asset-fixture class.
 *
 * BUILD 52 addendum (2026-12-06): the build51 club capture
 * (build51-club-analysis.md) proved the trigger set was still
 * incomplete: an animated-flagged linkset with NO rigged prims
 * and no animation signal never satisfied any trigger (the
 * set-change fold, the non-empty-set draw/ensure path, firstPlay)
 * and floated rigid forever -- the build was never even attempted.
 * Build 52 makes the build unconditional: creation of a
 * ControlAvatar requests the build, and ensure/runAnimations
 * request it regardless of set emptiness (empty-fold builds are
 * legal -- the on-device twin built at foldver=0, members=0).
 * The middle of the test below is therefore inverted versus
 * build 46: creation itself must schedule the build, the build
 * must land with no trigger call at all, and the fold seam is
 * then driven explicitly to collect the drawable.
 *
 * BUILD 53 addendum: the gated build lifecycle this suite was
 * written against no longer exists. The skeleton is constructed
 * synchronously at ControlAvatar creation (change 2), so the
 * deadlock state -- CAV exists, skeleton unbuilt, nothing
 * scheduled -- is unrepresentable, and there is no build to
 * schedule or land. The test below is inverted once more: with
 * the executor PAUSED (no asynchronous work possible), the
 * just-created CAV must already report a built skeleton; the
 * fold seam is then driven to collect the drawable and the
 * reconciliation (change 3) must apply on top of the existing
 * skeleton; a no-change refresh must leave the skeleton instance
 * untouched.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, manifest = Config.NONE)
public class AnimeshDrawLivenessTest {

    @After
    public void tearDown() {
        // Never leak the build-52 pause gate into another suite.
        PrimComputeExecutor.getInstance().resume();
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

    // ---------------- fixtures (mirroring the stability suite) ----------------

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

    /** Extra-params blob: one extended-mesh block (type 112). */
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

    static DrawableObject riggedDrawable(SLObjectInfo objInfo) throws Exception {
        sun.misc.Unsafe u = unsafe();
        DrawablePrim prim = (DrawablePrim) u.allocateInstance(DrawablePrim.class);
        setField(prim, DrawablePrim.class, "isRiggedMesh", Boolean.TRUE);
        // buildSkeleton calls ApplyJointTranslations on every
        // collected drawable; DrawableGeometry's implementation
        // no-ops when its own isRiggedMesh is false, but the prim's
        // volumeGeometry reference itself must exist.
        Object geometry = u.allocateInstance(
                Class.forName("com.lumiyaviewer.lumiya.render.drawable.DrawableGeometry"));
        setField(prim, DrawablePrim.class, "volumeGeometry", geometry);
        DrawableObject drawable = (DrawableObject) u.allocateInstance(DrawableObject.class);
        setField(drawable, DrawableObject.class, "objInfo", objInfo);
        setField(drawable, DrawableObject.class, "drawablePrim", prim);
        return drawable;
    }

    /** Fixture keep-alive for draw-list entries: production holds a
     *  prim's DrawListPrimEntry strongly in the scene draw list for
     *  its in-view lifetime while the object references it only
     *  weakly; the fixture mirrors that strong hold defensively. */
    static final java.util.List<Object> ENTRY_KEEPALIVE = new java.util.ArrayList<>();

    /** Wires obj -> entry -> drawable through the production
     *  draw-list references ControlAvatar.drawableOf reads. */
    static void wireDrawListEntry(SLObjectInfo obj, DrawableObject drawable) throws Exception {
        DrawListPrimEntry entry = new DrawListPrimEntry(obj);
        ENTRY_KEEPALIVE.add(entry);
        setField(entry, DrawListPrimEntry.class, "drawableObject",
                new java.lang.ref.WeakReference<>(drawable));
        setField(obj, SLObjectInfo.class, "drawListEntry",
                new java.lang.ref.WeakReference<DrawListObjectEntry>(entry));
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

    // ---------------- the liveness composition ----------------

    static int lastReconciledVersion(ControlAvatar cav) throws Exception {
        Field f = ControlAvatar.class.getDeclaredField("lastReconciledVersion");
        f.setAccessible(true);
        return f.getInt(cav);
    }

    @Test
    public void cavAtPartitionAlreadyHasSkeleton_thenFoldReconciles() throws Exception {
        // Wearer + a genuinely ANIMATED-flagged worn root, parsed
        // from wire bytes -- worn FIRST, never rezzed standalone:
        // the exact attach order that deadlocked on build 45.
        SLObjectAvatarInfo avatar = avatarFixture(9201);

        UUID rootUuid = UUID.randomUUID();
        SLObjectPrimInfo root = new SLObjectPrimInfo();
        root.ApplyObjectUpdate(fullUpdate(rootUuid, 9202, 9201, 1));
        root.setIsAttachmentAll(true);
        avatar.addChild(root);
        assertTrue("fixture sanity: root records the ANIMATED flag", root.isAnimatedObject());

        DrawableObject drawable = riggedDrawable(root);
        wireDrawListEntry(root, drawable);

        // BUILD 53: gate the executor BEFORE the partition
        // construction -- its ATTCLASS probe calls controlAvatarFor,
        // which creates the CAV. While paused, NO asynchronous work
        // can run; the creation state below must already be
        // complete, because the skeleton is constructed
        // synchronously in the ControlAvatar constructor.
        PrimComputeExecutor.getInstance().pause();

        // The production attachments partition sees a worn animesh.
        Multimap<Integer, DrawableObject> byPoint = ArrayListMultimap.create();
        byPoint.put(Integer.valueOf(10), drawable);
        new DrawableAttachments(byPoint);
        assertTrue("partition classifies the prim as worn animesh",
                isWornAnimesh(drawable));

        ControlAvatar cav = controlAvatarFor(drawable);
        assertNotNull("a control avatar exists for the flagged linkset", cav);

        // The state build 45's partition found on EVERY frame --
        // CAV exists, skeleton unbuilt, nothing scheduled -- is
        // unrepresentable: the skeleton exists already, with the
        // executor still paused.
        assertTrue("skeleton built at creation, no async work involved",
                cav.isSkeletonBuilt());
        assertNotNull("the creation skeleton", cav.getSkeleton());
        Object creationSkeleton = cav.getSkeleton();

        // Drive the production fold seam (the same refresh
        // runAnimations/firstPlay call): it collects the linkset's
        // rigged drawable through the production draw-list wiring
        // and requests the reconciliation. (Refresh REPLACES the
        // riggedMeshes list object, so re-read the field below.)
        PrimComputeExecutor.getInstance().resume();
        cav.refreshRiggedMeshes();
        @SuppressWarnings("unchecked")
        List<DrawableObject> folded = (List<DrawableObject>) getField(
                cav, ControlAvatar.class, "riggedMeshes");
        assertTrue("the fold collected the worn drawable", folded.contains(drawable));
        long deadline = System.currentTimeMillis() + 20000;
        int appliedVersion = -1;
        while (System.currentTimeMillis() < deadline) {
            appliedVersion = lastReconciledVersion(cav);
            if (appliedVersion >= 1) {
                break;
            }
            Thread.sleep(25);
        }
        assertTrue("the fold reconciliation lands (applied version >= 1), was "
                + appliedVersion, appliedVersion >= 1);
        assertNotSame("reconciliation replaced the creation skeleton",
                creationSkeleton, cav.getSkeleton());

        // The partition predicate the next Draw evaluates selects
        // the CAV passes for this prim, as it already did at
        // creation.
        assertSame(cav, controlAvatarFor(drawable));
        assertTrue("next Draw partitions the prim to the CAV passes",
                controlAvatarFor(drawable) != null && cav.isSkeletonBuilt());

        // Idempotent in the steady state: a no-change refresh
        // requests nothing and the skeleton is untouched.
        Object skeleton = cav.getSkeleton();
        cav.refreshRiggedMeshes();
        Thread.sleep(300);
        assertSame(skeleton, cav.getSkeleton());

        System.out.println("BUILD53 liveness: skeleton at creation (executor paused) "
                + "-> fold reconciliation -> CAV passes OK");
    }
}
