import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;
import com.lumiyaviewer.lumiya.render.DrawableObject;
import com.lumiyaviewer.lumiya.render.RenderContext;
import com.lumiyaviewer.lumiya.render.animesh.ControlAvatar;
import com.lumiyaviewer.lumiya.render.animesh.ControlAvatars;
import com.lumiyaviewer.lumiya.res.executors.PrimComputeExecutor;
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
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * BUILD 50 -- CAVEVT rig check.
 *
 * Build 49's CAVSNAP samples a control skeleton only at drawPrim
 * palette consumption, and the GYC capture's one full-body animesh
 * never reached a sample point (build49-club-analysis.md S1/S4):
 * 535 objects classified cav=1, two CAVs sampled, his not among
 * them. Build 50 widens the probe with CAVEVT lifecycle lines --
 * creation, fold runs (member counts), skeleton build
 * start/complete/skip -- plus a CAVSNAP emitted at the fold and
 * build-complete events, so a CAV that never draws through drawPrim
 * still appears in the log with its composition.
 *
 * This suite drives the same genuinely ANIMATED-flagged worn
 * linkset fixture as CavSnapProbeTest through the production seams
 * (registry creation, refreshRiggedMeshes, the executor
 * reconciliation, runAnimations) and requires:
 *  - a CAVEVT create line keyed by the linkset root at registry
 *    creation, observed via the probe's in-memory event mirror /
 *    history (the MediaStore sink no-ops under Robolectric by
 *    design, the build-43..49 pattern, so the mirror is the
 *    observable surface -- exactly the new state this build adds);
 *  - fold and applied lines in causal order, the fold line with
 *    members=2 and the new fold version, the applied line with
 *    the applied version and the joint-override count;
 *  - proof the applied event also emitted its CAVSNAP: the
 *    production line builder, re-evaluated against the fresh
 *    (applied, uncomposed) skeleton with the event's flags, is
 *    deduped to null -- the event's own emission already advanced
 *    the dedupe state with that exact tuple and zero panel;
 *  - after the production compose-on-swap, the line builder emits
 *    again with sane composed values (the composition the event
 *    snap could not yet show).
 *
 * BUILD 53 adaptation: the buildstart / builddone events are gone
 * with the gated build lifecycle they described; creation now
 * carries its skeleton (the create line's skel= names it,
 * appliedver=0), and the reconciliation application is the
 * evt=applied event. The build-52 executor pause gate is gone:
 * creation schedules nothing, so the creation state needs no
 * gating to be deterministic.
 *
 * Shape-rig gate: the skeleton construction constructs a real
 * AvatarSkeleton from the avatar asset set (like
 * CavSnapProbeTest / AnimeshControlAvatarTest).
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, manifest = Config.NONE)
public class CavEventProbeTest {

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

    static void setUuid(SLObjectInfo obj, UUID uuid) throws Exception {
        Field f = SLObjectInfo.class.getDeclaredField("uuid");
        f.setAccessible(true);
        f.set(obj, uuid);
    }

    // ---------------- fixtures (mirroring CavSnapProbeTest) ----------------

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

    // ---------------- the probe seams ----------------

    static String lastEvent(ControlAvatar cav) throws Exception {
        Field f = ControlAvatar.class.getDeclaredField("diagCavLastEvent");
        f.setAccessible(true);
        return (String) f.get(cav);
    }

    @SuppressWarnings("unchecked")
    static java.util.List<String> eventHistory(ControlAvatar cav) throws Exception {
        Field f = ControlAvatar.class.getDeclaredField("diagCavEventHistory");
        f.setAccessible(true);
        synchronized (cav) {
            return new java.util.ArrayList<>((java.util.List<String>) f.get(cav));
        }
    }

    static int indexOfEvent(java.util.List<String> history, String evt) {
        for (int i = 0; i < history.size(); i++) {
            if (history.get(i).contains(" evt=" + evt + " ")) {
                return i;
            }
        }
        return -1;
    }

    static String snapLine(ControlAvatar cav, AvatarSkeleton skel,
                           boolean changed, boolean bufNew, boolean load) throws Exception {
        Method m = ControlAvatar.class.getDeclaredMethod(
                "diagCavSnapLine$app_debug", AvatarSkeleton.class,
                boolean.class, boolean.class, boolean.class);
        m.setAccessible(true);
        return (String) m.invoke(cav, skel, changed, bufNew, load);
    }

    static float[] vec(String line, String key) {
        int i = line.indexOf(" " + key + "=");
        assertTrue("line carries " + key + ": " + line, i >= 0);
        int start = i + key.length() + 2;
        int end = line.indexOf(' ', start);
        String body = end < 0 ? line.substring(start) : line.substring(start, end);
        String[] parts = body.split(",");
        float[] out = new float[parts.length];
        for (int k = 0; k < parts.length; k++) {
            out[k] = Float.parseFloat(parts[k]);
        }
        return out;
    }

    static int intField(String line, String key) {
        int i = line.indexOf(" " + key + "=");
        assertTrue("line carries " + key + ": " + line, i >= 0);
        int start = i + key.length() + 2;
        int end = line.indexOf(' ', start);
        return Integer.parseInt(end < 0 ? line.substring(start) : line.substring(start, end));
    }

    // ---------------- the CAVEVT lifecycle ----------------

    @Test
    public void cavEventsFireAcrossTheLifecycle() throws Exception {
        UUID avatarUUID = UUID.randomUUID();
        SLObjectAvatarInfo avatar = new SLObjectAvatarInfo(avatarUUID, UUID.randomUUID(), false);
        setUuid(avatar, avatarUUID);
        avatar.setLocalID(9501);

        UUID rootUuid = UUID.randomUUID();
        SLObjectPrimInfo root = new SLObjectPrimInfo();
        root.ApplyObjectUpdate(fullUpdate(rootUuid, 9502, 9501, 1));
        root.setIsAttachmentAll(true);
        SLObjectPrimInfo child1 = new SLObjectPrimInfo();
        child1.ApplyObjectUpdate(fullUpdate(UUID.randomUUID(), 9503, 9502, 1));
        child1.setIsAttachmentAll(true);
        avatar.addChild(root);
        root.addChild(child1);
        assertTrue("fixture sanity: root records the ANIMATED flag", root.isAnimatedObject());
        assertTrue("fixture sanity: child records the ANIMATED flag", child1.isAnimatedObject());

        DrawableObject rootDrawable = riggedDrawable(root);
        wireDrawListEntry(root, rootDrawable);
        DrawableObject child1Drawable = riggedDrawable(child1);
        wireDrawListEntry(child1, child1Drawable);

        // BUILD 53: no executor gate -- creation schedules nothing
        // (the skeleton is constructed synchronously), so the
        // creation state below is deterministic as it stands.
        Multimap<Integer, DrawableObject> byPoint = ArrayListMultimap.create();
        byPoint.put(Integer.valueOf(10), rootDrawable);
        byPoint.put(Integer.valueOf(10), child1Drawable);
        new DrawableAttachments(byPoint);

        // (1) Creation: the registry seam constructs the CAV and
        // the constructor's event is the last one recorded.
        ControlAvatar cav = controlAvatarFor(rootDrawable);
        assertNotNull("a control avatar exists for the flagged linkset", cav);
        String created = lastEvent(cav);
        assertNotNull("a CAVEVT line was recorded at creation", created);
        assertTrue("create line is a CAVEVT line: " + created, created.startsWith("CAVEVT "));
        assertTrue("create line keys the linkset root: " + created,
                created.contains("root=" + rootUuid));
        assertTrue("create line keys the wearer: " + created,
                created.contains("wearer=" + avatarUUID));
        assertTrue("create line is the creation event: " + created,
                created.contains(" evt=create "));
        assertEquals("no members before the first fold", 0, intField(created, "members"));
        assertTrue("create line records creation WITH its skeleton: " + created,
                created.contains(" skel=") && !created.contains(" skel=0 "));
        assertEquals("the creation skeleton is the applied empty fold",
                0, intField(created, "appliedver"));
        assertNotNull("the skeleton exists at creation", cav.getSkeleton());

        // (2) Production fold + reconciliation: wait for the
        // reconciliation to be applied on the executor, then read
        // the full recorded event history (the fold line cannot be
        // lost to the reconciliation it requested -- the history
        // is the observable surface).
        cav.refreshRiggedMeshes();
        int version = ((AtomicInteger) getFieldValue(cav, "riggedMeshesVersion")).get();
        java.util.List<String> history = eventHistory(cav);
        long deadline = System.currentTimeMillis() + 20000;
        while (indexOfEvent(history, "applied") < 0 && System.currentTimeMillis() < deadline) {
            Thread.sleep(10);
            history = eventHistory(cav);
        }
        int iCreate = indexOfEvent(history, "create");
        int iFold = indexOfEvent(history, "fold");
        int iApplied = indexOfEvent(history, "applied");
        assertTrue("history records creation: " + history, iCreate >= 0);
        assertTrue("history records the production fold: " + history, iFold >= 0);
        assertTrue("history records the reconciliation application: " + history, iApplied >= 0);
        assertTrue("events are in causal order (create < fold < applied): " + history,
                iCreate < iFold && iFold < iApplied);
        for (String e : history) {
            assertTrue("every event line keys the linkset root: " + e,
                    e.startsWith("CAVEVT ") && e.contains("root=" + rootUuid));
        }
        String foldLine = history.get(iFold);
        assertEquals("fold line counts both rigged prims", 2, intField(foldLine, "members"));
        assertEquals("fold line carries the new fold version", version, intField(foldLine, "foldver"));
        String appliedLine = history.get(iApplied);
        assertEquals("applied line counts both rigged prims", 2, intField(appliedLine, "members"));
        assertEquals("applied line carries the applied version", version, intField(appliedLine, "appliedver"));
        assertTrue("applied line carries the joint-override count: " + appliedLine,
                intField(appliedLine, "joints") >= 0);
        assertNotNull("the control skeleton exists", cav.getSkeleton());

        // (3) The applied event emitted its CAVSNAP too:
        // re-evaluating the production line builder against the
        // fresh skeleton with the event's flags is deduped to
        // null -- the event's emission already recorded that exact
        // tuple and the (still uncomposed) zero panel.
        AvatarSkeleton skel = cav.getSkeleton();
        assertNull("the applied event's CAVSNAP already recorded this state",
                snapLine(cav, skel, false, false, false));

        // (4) After the production compose-on-swap, the builder
        // emits the composed state the event snap could not show.
        runAnimations(cav);
        String line = snapLine(cav, skel, true, false, true);
        assertNotNull("CAVSNAP emits after composition", line);
        assertEquals("both linkset prims are rigged members", 2, intField(line, "members"));
        float[] pelvis = vec(line, "pelvis");
        float[] head = vec(line, "head");
        double pelvisLen = Math.sqrt(pelvis[0] * pelvis[0] + pelvis[1] * pelvis[1] + pelvis[2] * pelvis[2]);
        assertTrue("pelvis is composed, not the all-zero flat-fold palette: " + line,
                pelvisLen > 0.1);
        assertTrue("head composes above the pelvis: " + line, head[2] > pelvis[2]);

        System.out.println("BUILD50 CAVEVT create:    " + created);
        for (String e : history) {
            System.out.println("BUILD50 CAVEVT history:   " + e);
        }
        System.out.println("BUILD50 CAVSNAP composed: " + line);
    }

    static Object getFieldValue(Object target, String name) throws Exception {
        Field f = ControlAvatar.class.getDeclaredField(name);
        f.setAccessible(true);
        return f.get(target);
    }
}
