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
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * BUILD 49 -- CAVSNAP rig check.
 *
 * Build 48's club capture excluded every auditable channel for
 * the full-body animesh deformation and named the blind spot: no
 * probe read the INSIDE of a control avatar's skeleton
 * (build48-club-analysis.md S5). Build 49 adds CAVSNAP, the
 * ATTSNAP analogue for control avatars, hosted in ControlAvatar.
 *
 * This suite drives the probe's production line builder
 * (diagCavSnapLine$app_debug -- the method drawPrim's consumption
 * points call) against a genuinely ANIMATED-flagged worn linkset
 * parsed from wire bytes, folded and built through the production
 * seams, and requires:
 *  - the line builder's null-skeleton form (built=0, root/wearer
 *    keyed), suppressed on an identical repeat (dedupe) -- BUILD
 *    53: retained in the builder for the asset-less path; no
 *    production state produces it now that the skeleton exists
 *    at creation;
 *  - a built line after the production reconciliation +
 *    composition, with
 *    the full core panel (pelvis/chest/head/spine1-4/kneeL/kneeR),
 *    translations AND scales, members=2 for the two-prim linkset;
 *  - sane composed values: finite, pelvis off the floor with the
 *    head above it (not the all-zero flat-fold palette), panel
 *    scales in a plausible bind-pose band around 1;
 *  - ATTSNAP-style dedupe: an identical repeat evaluation is
 *    suppressed, a flag-tuple change emits again.
 *
 * The file sink itself is the verbatim per-class MediaStore body
 * every build-43..48 probe carries (proven on device); under
 * Robolectric it no-ops by design (no Downloads provider), so the
 * observable surface here is the line builder, exactly the new
 * logic this build adds.
 *
 * Shape-rig gate: the skeleton build constructs a real
 * AvatarSkeleton from the avatar asset set (like
 * AnimeshControlAvatarTest / AnimeshDrawLivenessTest /
 * CavLateFoldTest).
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, manifest = Config.NONE)
public class CavSnapProbeTest {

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

    // BUILD 53 adaptation: the applied fold version (was
    // lastBuiltRiggedVersion in the gated-build lifecycle).
    static int lastReconciledVersion(ControlAvatar cav) throws Exception {
        Field f = ControlAvatar.class.getDeclaredField("lastReconciledVersion");
        f.setAccessible(true);
        return f.getInt(cav);
    }

    static void awaitSkeleton(ControlAvatar cav, int wantVersion) throws Exception {
        long deadline = System.currentTimeMillis() + 20000;
        while (System.currentTimeMillis() < deadline) {
            if (cav.getSkeleton() != null && lastReconciledVersion(cav) >= wantVersion) {
                return;
            }
            Thread.sleep(25);
        }
    }

    // ---------------- the probe seam ----------------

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

    // ---------------- the CAVSNAP composition ----------------

    @Test
    public void cavSnapEmitsForWornAnimeshFixture() throws Exception {
        UUID avatarUUID = UUID.randomUUID();
        SLObjectAvatarInfo avatar = new SLObjectAvatarInfo(avatarUUID, UUID.randomUUID(), false);
        setUuid(avatar, avatarUUID);
        avatar.setLocalID(9401);

        UUID rootUuid = UUID.randomUUID();
        SLObjectPrimInfo root = new SLObjectPrimInfo();
        root.ApplyObjectUpdate(fullUpdate(rootUuid, 9402, 9401, 1));
        root.setIsAttachmentAll(true);
        SLObjectPrimInfo child1 = new SLObjectPrimInfo();
        child1.ApplyObjectUpdate(fullUpdate(UUID.randomUUID(), 9403, 9402, 1));
        child1.setIsAttachmentAll(true);
        avatar.addChild(root);
        root.addChild(child1);
        assertTrue("fixture sanity: root records the ANIMATED flag", root.isAnimatedObject());
        assertTrue("fixture sanity: child records the ANIMATED flag", child1.isAnimatedObject());

        DrawableObject rootDrawable = riggedDrawable(root);
        wireDrawListEntry(root, rootDrawable);
        DrawableObject child1Drawable = riggedDrawable(child1);
        wireDrawListEntry(child1, child1Drawable);

        // BUILD 53: no executor gate -- creation schedules nothing,
        // so no queued work can consume dedupe state before step
        // (1). (Builds 50-52 gated the executor here because
        // creation scheduled a build whose builddone CAVSNAP could
        // land first; that lifecycle is gone.)
        Multimap<Integer, DrawableObject> byPoint = ArrayListMultimap.create();
        byPoint.put(Integer.valueOf(10), rootDrawable);
        byPoint.put(Integer.valueOf(10), child1Drawable);
        new DrawableAttachments(byPoint);

        ControlAvatar cav = controlAvatarFor(rootDrawable);
        assertNotNull("a control avatar exists for the flagged linkset", cav);

        // (1) The line builder's null-skeleton form. BUILD 53: no
        // production state produces it any more (the skeleton
        // exists from construction), but the builder retains it --
        // it is the form the asset-less construction-failure path
        // emits -- and its dedupe discipline is still the probe's
        // contract, so it is still exercised here directly.
        String unbuilt = snapLine(cav, null, false, false, false);
        assertNotNull("CAVSNAP emits for the null-skeleton form", unbuilt);
        assertTrue("unbuilt line is a CAVSNAP line: " + unbuilt, unbuilt.startsWith("CAVSNAP "));
        assertTrue("unbuilt line keys the linkset root: " + unbuilt,
                unbuilt.contains("root=" + rootUuid));
        assertTrue("unbuilt line keys the wearer: " + unbuilt,
                unbuilt.contains("wearer=" + avatarUUID));
        assertEquals("unbuilt line reports built=0", 0, intField(unbuilt, "built"));
        // Dedupe: an identical repeat evaluation is suppressed.
        assertNull("identical unbuilt repeat is deduped",
                snapLine(cav, null, false, false, false));

        // (2) Production fold + reconciliation + composition.
        cav.refreshRiggedMeshes();
        int v = ((AtomicInteger) getField(cav, ControlAvatar.class, "riggedMeshesVersion")).get();
        awaitSkeleton(cav, v);
        runAnimations(cav);
        AvatarSkeleton skel = cav.getSkeleton();
        assertNotNull("the control skeleton builds", skel);

        String line = snapLine(cav, skel, true, true, true);
        assertNotNull("CAVSNAP emits for the built CAV", line);
        assertTrue("built line is a CAVSNAP line: " + line, line.startsWith("CAVSNAP "));
        assertEquals("built=1", 1, intField(line, "built"));
        assertEquals("both linkset prims are rigged members", 2, intField(line, "members"));
        assertEquals("changed flag carried through", 1, intField(line, "changed"));
        assertEquals("bufnew flag carried through", 1, intField(line, "bufnew"));
        assertEquals("load flag carried through", 1, intField(line, "load"));
        assertTrue("the skeleton was composed at least once (comp>=1): " + line,
                intField(line, "comp") >= 1);
        assertTrue("built line keys the linkset root: " + line,
                line.contains("root=" + rootUuid));
        assertTrue("built line keys the wearer: " + line,
                line.contains("wearer=" + avatarUUID));

        // (3) Sane composed values across the core panel.
        for (String key : new String[]{"pelvis", "chest", "head",
                "spine1", "spine2", "spine3", "spine4", "kneeL", "kneeR"}) {
            float[] t = vec(line, key);
            float[] s = vec(line, key + "S");
            assertEquals(key + " translation is a vec3", 3, t.length);
            assertEquals(key + " scale is a vec3", 3, s.length);
            for (int k = 0; k < 3; k++) {
                assertTrue(key + " translation finite: " + line,
                        !Float.isNaN(t[k]) && !Float.isInfinite(t[k]));
                assertTrue(key + " scale sane (0.3..3.0): " + line,
                        s[k] > 0.3f && s[k] < 3.0f);
            }
        }
        float[] pelvis = vec(line, "pelvis");
        float[] head = vec(line, "head");
        double pelvisLen = Math.sqrt(pelvis[0] * pelvis[0] + pelvis[1] * pelvis[1] + pelvis[2] * pelvis[2]);
        assertTrue("pelvis is composed, not the all-zero flat-fold palette: " + line,
                pelvisLen > 0.1);
        assertTrue("pelvis sits at a plausible height (0.4..2.0): " + line,
                pelvis[2] > 0.4f && pelvis[2] < 2.0f);
        assertTrue("head composes above the pelvis: " + line, head[2] > pelvis[2]);

        // (4) ATTSNAP-style dedupe on the built state, then a flag
        // change emits again.
        assertNull("identical built repeat is deduped",
                snapLine(cav, skel, true, true, true));
        assertNotNull("a flag-tuple change emits again",
                snapLine(cav, skel, false, false, false));

        System.out.println("BUILD49 CAVSNAP unbuilt: " + unbuilt);
        System.out.println("BUILD49 CAVSNAP built:   " + line);
    }
}
