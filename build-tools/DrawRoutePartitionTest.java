import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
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

/**
 * BUILD 51 -- the wrong-skeleton fallback fix, at the Draw
 * partition's seams.
 *
 * Build 45's DrawableAttachments partition sent a CAV-classified
 * prim to the WEARER-skeleton passes while its control skeleton
 * was unbuilt; build 46 kept those pixels. Skinning animesh
 * vertices with the wearer's palette smears them into sheets
 * whenever the two skeletons place joints differently, and for a
 * remote avatar whose control skeleton never builds in the
 * session the "temporary" fallback is permanent
 * (f1-regression-audit.md). Build 51 restores build 37's routing:
 * the partition decision (DrawableAttachments.drawRouteFor, the
 * seam Draw itself uses) depends only on controlAvatarFor; an
 * unbuilt CAV prim goes through drawPrim, which returns -1, and
 * takes the rigid draw -- never the wearer palette.
 *
 * This suite proves, through production seams:
 *  (a) a CAV prim routes CAV, not wearer, FROM ITS FIRST DRAW --
 *      at creation, the moment builds 45-52 called "unbuilt", the
 *      skeleton already exists and is the linkset's OWN default
 *      skeleton, so the DRAWSRC recorder (ControlAvatar.
 *      diagDrawPath, called by Draw at the draw sites) reports
 *      path=cav, built=1, fb:0. This is the Kathryn scenario
 *      (build 49's wrong-skeleton deformation): the state that
 *      used to invite a substitute palette no longer exists, and
 *      the executor is PAUSED for this leg to prove no
 *      asynchronous work is involved in the route or the
 *      skeleton's existence;
 *  (b) after the fold's reconciliation lands, the same prim
 *      still routes CAV with fb:0 (the route and the recorder's
 *      signature never change across the reconciliation);
 *  (c) an ordinary (non-flagged) rigged attachment still routes
 *      WEARER -- the build-45 freeze fix's population is
 *      untouched by the partition change;
 *  (d) a fallback record is never deduped away (the tripwire
 *      can't fire silently).
 *
 * BUILD 53 adaptation: the pre-53 leg (a) asserted the unbuilt
 * phase (built=0, rigid wait). That phase is unrepresentable now
 * -- the skeleton exists at creation (change 2) -- so the leg
 * asserts the build-53 contract instead: path=cav from the first
 * draw. The rigid DRAWSRC path remains in the recorder for the
 * dead-CAV case; Draw emits it only when drawPrim returns -1.
 *
 * The literal GL draw calls inside Draw are not executed here --
 * no suite in this rig runs them (they need a live RenderContext);
 * the routing seam Draw's partition calls, the recorder Draw
 * calls, and the in-dex call sites are the proof standard, the
 * same one builds 46-50 used. The skeleton construction constructs a
 * real AvatarSkeleton from the avatar asset set, so this suite is
 * a shape-rig gate (like AnimeshDrawLivenessTest).
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, manifest = Config.NONE)
public class DrawRoutePartitionTest {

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

    // ---------------- fixtures (mirroring the liveness suite) ----------------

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

    /** Extra-params blob with no blocks at all. */
    static byte[] emptyExtraParams() {
        return new byte[]{0};
    }

    static ObjectUpdate.ObjectData fullUpdate(UUID uuid, int localID, int parentID, byte[] extraParams) {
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
        d.ExtraParams = extraParams;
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
        Object geometry = u.allocateInstance(
                Class.forName("com.lumiyaviewer.lumiya.render.drawable.DrawableGeometry"));
        setField(prim, DrawablePrim.class, "volumeGeometry", geometry);
        DrawableObject drawable = (DrawableObject) u.allocateInstance(DrawableObject.class);
        setField(drawable, DrawableObject.class, "objInfo", objInfo);
        setField(drawable, DrawableObject.class, "drawablePrim", prim);
        return drawable;
    }

    static void wireDrawListEntry(SLObjectInfo obj, DrawableObject drawable) throws Exception {
        DrawListPrimEntry entry = new DrawListPrimEntry(obj);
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

    static int drawRouteFor(DrawableObject drawable) throws Exception {
        Method m = DrawableAttachments.class.getDeclaredMethod("drawRouteFor", DrawableObject.class);
        m.setAccessible(true);
        return (Integer) m.invoke(null, drawable);
    }

    static int routeConstant(String name) throws Exception {
        Field f = DrawableAttachments.class.getDeclaredField(name);
        f.setAccessible(true);
        return f.getInt(null);
    }

    @SuppressWarnings("unchecked")
    static List<String> drawSrcHistory(ControlAvatar cav) throws Exception {
        return (List<String>) getField(cav, ControlAvatar.class, "diagDrawSrcHistory");
    }

    /** A worn linkset root + its rigged drawable, worn first. */
    static class WornFixture {
        SLObjectPrimInfo root;
        DrawableObject drawable;
        ControlAvatar cav;
    }

    static WornFixture wornAnimeshFixture(int avatarLocal, int rootLocal) throws Exception {
        SLObjectAvatarInfo avatar = avatarFixture(avatarLocal);
        UUID rootUuid = UUID.randomUUID();
        SLObjectPrimInfo root = new SLObjectPrimInfo();
        root.ApplyObjectUpdate(fullUpdate(rootUuid, rootLocal, avatarLocal, extraParamsBlob(1)));
        root.setIsAttachmentAll(true);
        avatar.addChild(root);
        assertTrue("fixture sanity: root records the ANIMATED flag", root.isAnimatedObject());
        DrawableObject drawable = riggedDrawable(root);
        wireDrawListEntry(root, drawable);
        Multimap<Integer, DrawableObject> byPoint = ArrayListMultimap.create();
        byPoint.put(Integer.valueOf(10), drawable);
        new DrawableAttachments(byPoint);
        WornFixture fx = new WornFixture();
        fx.root = root;
        fx.drawable = drawable;
        fx.cav = controlAvatarFor(drawable);
        assertNotNull("a control avatar exists for the flagged linkset", fx.cav);
        return fx;
    }

    // ---------------- (a) + (b): the CAV route, at creation and after reconciliation ----------------

    static long drawCount(ControlAvatar cav, String field) throws Exception {
        Field f = ControlAvatar.class.getDeclaredField(field);
        f.setAccessible(true);
        return f.getLong(cav);
    }

    static int lastReconciledVersion(ControlAvatar cav) throws Exception {
        Field f = ControlAvatar.class.getDeclaredField("lastReconciledVersion");
        f.setAccessible(true);
        return f.getInt(cav);
    }

    @Test
    public void cavRoutesCavFromFirstDraw_noWearerSubstitution() throws Exception {
        int routeWearer = routeConstant("DRAW_ROUTE_WEARER");
        int routeCav = routeConstant("DRAW_ROUTE_CAV");
        // BUILD 53: gate the executor to prove the creation state
        // needs no asynchronous work at all -- while paused, no
        // reconciliation can land, yet the skeleton must already
        // exist and the route must already be CAV.
        PrimComputeExecutor.getInstance().pause();
        WornFixture fx = wornAnimeshFixture(9301, 9302);
        ControlAvatar cav = fx.cav;

        // (a) The moment builds 45-52 called "unbuilt": the CAV
        // was just created and nothing has been collected or
        // reconciled. Build 45's partition sent this prim to the
        // wearer palette (Kathryn's deformation); builds 51/52
        // sent it rigid to wait for a build that might never
        // come. Build 53: the skeleton EXISTS (the linkset's own
        // default skeleton), and the route is the CAV route.
        assertTrue("skeleton exists at creation, executor notwithstanding",
                cav.isSkeletonBuilt());
        assertNotNull(cav.getSkeleton());
        assertEquals("CAV prim must NOT route to the wearer passes",
                routeCav, drawRouteFor(fx.drawable));
        assertTrue(routeCav != routeWearer);

        // The draw-site record Draw makes for the first draw
        // (drawPrim consumed the prim on its own palette):
        // path=cav from the first draw, built=1, fb:0. Emission is
        // change-only, so the identical second draw is deduped --
        // but its count still lands in the cumulative counter.
        cav.diagDrawPath$app_debug(ControlAvatar.DIAG_DRAW_PATH_CAV);
        cav.diagDrawPath$app_debug(ControlAvatar.DIAG_DRAW_PATH_CAV);
        List<String> history = drawSrcHistory(cav);
        assertEquals("change-only emission: one line for two identical cav draws",
                1, history.size());
        String first = history.get(0);
        assertTrue(first, first.startsWith("DRAWSRC "));
        assertTrue(first, first.contains("path=cav"));
        assertTrue(first, first.contains("built=1"));
        assertTrue(first, first.contains("draws=cav:1,rigid:0,fb:0"));
        assertEquals("the deduped second draw still counted",
                2, drawCount(cav, "diagDrawSrcCavCount"));
        assertEquals("no rigid draws at all", 0, drawCount(cav, "diagDrawSrcRigidCount"));
        assertEquals("no fallback draws at all", 0, drawCount(cav, "diagDrawSrcFallbackCount"));

        // (b) The fold's reconciliation lands: ungate the executor
        // and drive the production fold seam. The route is
        // unchanged (CAV), and the recorder's signature is
        // unchanged too -- (path=cav, built=1) across the whole
        // life of this prim, so a further cav draw emits no new
        // line; only the cumulative counter moves.
        PrimComputeExecutor.getInstance().resume();
        cav.refreshRiggedMeshes();
        long deadline = System.currentTimeMillis() + 20000;
        while (lastReconciledVersion(cav) < 1 && System.currentTimeMillis() < deadline) {
            Thread.sleep(25);
        }
        assertTrue("the fold reconciliation applied",
                lastReconciledVersion(cav) >= 1);
        assertEquals("reconciled CAV prim routes to the CAV passes",
                routeCav, drawRouteFor(fx.drawable));
        cav.diagDrawPath$app_debug(ControlAvatar.DIAG_DRAW_PATH_CAV);
        history = drawSrcHistory(cav);
        assertEquals("no phase change, no new line", 1, history.size());
        assertEquals(3, drawCount(cav, "diagDrawSrcCavCount"));
        assertEquals("fallback count still zero across the whole life",
                0, drawCount(cav, "diagDrawSrcFallbackCount"));

        System.out.println("BUILD53 route: path=cav built=1 from first draw; "
                + "reconciliation changes neither route nor signature; fb:0 throughout OK");
    }

    // ---------------- (c): ordinary wearer items are untouched ----------------

    @Test
    public void ordinaryRiggedAttachmentStillRoutesWearer() throws Exception {
        SLObjectAvatarInfo avatar = avatarFixture(9401);
        UUID rootUuid = UUID.randomUUID();
        SLObjectPrimInfo root = new SLObjectPrimInfo();
        // No extended-mesh block at all: an ordinary rigged
        // attachment, the build-45 freeze fix's population.
        root.ApplyObjectUpdate(fullUpdate(rootUuid, 9402, 9401, emptyExtraParams()));
        root.setIsAttachmentAll(true);
        avatar.addChild(root);
        assertFalse("fixture sanity: root is not ANIMATED-flagged", root.isAnimatedObject());

        DrawableObject drawable = riggedDrawable(root);
        wireDrawListEntry(root, drawable);
        Multimap<Integer, DrawableObject> byPoint = ArrayListMultimap.create();
        byPoint.put(Integer.valueOf(10), drawable);
        new DrawableAttachments(byPoint);

        assertNull("no control avatar for an ordinary attachment", controlAvatarFor(drawable));
        assertEquals("ordinary rigged prim keeps the wearer route",
                routeConstant("DRAW_ROUTE_WEARER"), drawRouteFor(drawable));

        System.out.println("BUILD51 route: ordinary rigged attachment -> wearer route OK");
    }

    // ---------------- (d): the fallback tripwire cannot fire silently ----------------

    @Test
    public void fallbackRecordIsNeverDeduped() throws Exception {
        WornFixture fx = wornAnimeshFixture(9501, 9502);
        ControlAvatar cav = fx.cav;
        cav.diagDrawPath$app_debug(ControlAvatar.DIAG_DRAW_PATH_FALLBACK);
        cav.diagDrawPath$app_debug(ControlAvatar.DIAG_DRAW_PATH_FALLBACK);
        List<String> history = drawSrcHistory(cav);
        assertEquals("every fallback draw emits its own line", 2, history.size());
        assertTrue(history.get(0), history.get(0).contains("path=fallback"));
        assertTrue(history.get(0), history.get(0).contains("fb:1"));
        assertTrue(history.get(1), history.get(1).contains("path=fallback"));
        assertTrue(history.get(1), history.get(1).contains("fb:2"));

        System.out.println("BUILD51 drawsrc: fallback records are never deduped OK");
    }
}
