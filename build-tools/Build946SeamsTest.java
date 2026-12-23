import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.content.SharedPreferences;
import com.lumiyaviewer.lumiya.render.DrawableObject;
import com.lumiyaviewer.lumiya.render.RenderContext;
import com.lumiyaviewer.lumiya.render.WorldViewRenderer;
import com.lumiyaviewer.lumiya.render.animesh.ControlAvatar;
import com.lumiyaviewer.lumiya.render.animesh.ControlAvatars;
import com.lumiyaviewer.lumiya.render.drawable.DrawablePrim;
import com.lumiyaviewer.lumiya.render.spatial.DrawListObjectEntry;
import com.lumiyaviewer.lumiya.render.spatial.DrawListPrimEntry;
import com.lumiyaviewer.lumiya.slproto.messages.ObjectUpdate;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectInfo;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectPrimInfo;
import com.lumiyaviewer.lumiya.slproto.textures.MutableSLTextureEntryFace;
import com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntry;
import com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntryFace;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import com.lumiyaviewer.lumiya.ui.render.FpsOverlay;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/**
 * BUILD 9.46 -- three commissioned items, one build.
 *
 * (1) CAV polling reduction (FPS audit #8): a control avatar
 * evaluates (signaled-animation poll + rigged-mesh fold poll +
 * throttle/compose decision) ONCE per rendered frame per
 * linkset, however many prims/passes/eyes draw it that frame.
 * Before, drawPrim ran the whole evaluation per prim per pass:
 * two recursive linkset walks plus two HashSet constructions
 * before the throttle decision, every time. Behaviour is
 * unchanged except that mid-frame arrivals (a late mesh, a
 * signaled-set change, a reconciled skeleton) land on the next
 * frame's first prim instead of mid-frame -- the reconciliation
 * contract already allows exactly that delay. A null
 * RenderContext (off-render-thread callers, the rig) always
 * evaluates, the pre-9.46 behaviour.
 *
 * (2) 3D settings tidy: grouped/ordered categories on the 3D
 * page and its Performance options sub-page; every existing
 * key and default preserved exactly (census below), compact
 * top bar untouched (ThemedActivity, 9.41).
 *
 * (3) FPS counter: small draggable floating box in the 3D
 * view, toggle on the 3D settings page, OFF by default,
 * position persisted as a parent fraction across sessions.
 * The box consumes touches only on itself; hidden (GONE, no
 * update loop) when the toggle is off.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, manifest = Config.NONE)
public class Build946SeamsTest {

    @After
    public void tearDown() {
        ControlAvatars.clearAll();
    }

    static String read(String rel) throws Exception {
        return new String(Files.readAllBytes(Paths.get(
                "../app/src/main/java/com/lumiyaviewer/lumiya/" + rel)),
                "UTF-8");
    }

    static String readRes(String rel) throws Exception {
        return new String(Files.readAllBytes(Paths.get(
                "../app/src/main/res/" + rel)), "UTF-8");
    }

    // ---------------- CAV fixtures (CavLateFoldTest pattern) ----------------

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

    static SLObjectPrimInfo primFixture(int localID, int parentID) throws Exception {
        ObjectUpdate.ObjectData d = new ObjectUpdate.ObjectData();
        d.ID = localID;
        d.FullID = UUID.randomUUID();
        d.ParentID = parentID;
        d.UpdateFlags = 0;
        d.State = 0;
        d.Scale = new LLVector3(1.0f, 1.0f, 1.0f);
        d.Text = new byte[0];
        d.TextColor = new byte[4];
        d.NameValue = new byte[0];
        ByteBuffer blob = ByteBuffer.allocate(1 + 2 + 4 + 4);
        blob.order(ByteOrder.LITTLE_ENDIAN);
        blob.put((byte) 1);
        blob.putShort((short) 112);
        blob.putInt(4);
        blob.putInt(1); // ANIMATED flag
        d.ExtraParams = blob.array();
        d.ObjectData = new byte[60];
        d.TextureEntry = textureEntry().packByteArray();
        SLObjectPrimInfo prim = new SLObjectPrimInfo();
        prim.ApplyObjectUpdate(d);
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

    static final List<DrawListPrimEntry> WIRED = new ArrayList<>();

    static void wire(SLObjectInfo obj, DrawableObject drawable) throws Exception {
        DrawListPrimEntry entry = new DrawListPrimEntry(obj);
        WIRED.add(entry);
        setField(entry, DrawListPrimEntry.class, "drawableObject",
                new java.lang.ref.WeakReference<>(drawable));
        setField(obj, SLObjectInfo.class, "drawListEntry",
                new java.lang.ref.WeakReference<DrawListObjectEntry>(entry));
    }

    static void runAnimations(ControlAvatar cav, RenderContext rc) throws Exception {
        Method m = ControlAvatar.class.getDeclaredMethod("runAnimations", RenderContext.class);
        m.setAccessible(true);
        m.invoke(cav, rc);
    }

    @SuppressWarnings("unchecked")
    static List<DrawableObject> riggedMeshes(ControlAvatar cav) throws Exception {
        return (List<DrawableObject>) getField(cav, ControlAvatar.class, "riggedMeshes");
    }

    static RenderContext fakeContext(int frame) throws Exception {
        RenderContext rc = (RenderContext) unsafe().allocateInstance(RenderContext.class);
        rc.frameCount = frame;
        Field cam = RenderContext.class.getDeclaredField("frameCamera");
        unsafe().putObject(rc, unsafe().objectFieldOffset(cam), new LLVector3());
        return rc;
    }

    @Test
    public void cavEvaluatesOncePerFramePerLinkset() throws Exception {
        // Standalone animated linkset: root + one rigged child.
        SLObjectPrimInfo root = primFixture(94601, 0);
        SLObjectPrimInfo child1 = primFixture(94602, 94601);
        root.addChild(child1);
        assertTrue(root.isAnimatedObject());
        wire(root, riggedDrawable(root));
        wire(child1, riggedDrawable(child1));

        ControlAvatar cav = ControlAvatars.forObject(root);
        assertNotNull(cav);

        RenderContext rc = fakeContext(7);
        // Per prim x per pass x per eye, same frame: one evaluation.
        runAnimations(cav, rc);
        runAnimations(cav, rc);
        runAnimations(cav, rc);
        assertEquals("one evaluation for frame 7", 1, cav.evaluationCount());
        assertEquals("fold collected both prims", 2, riggedMeshes(cav).size());

        // A late child landing mid-frame is collected next frame,
        // not mid-frame (the stated one-frame deferral bound).
        SLObjectPrimInfo child2 = primFixture(94603, 94601);
        root.addChild(child2);
        DrawableObject child2Drawable = riggedDrawable(child2);
        wire(child2, child2Drawable);
        runAnimations(cav, rc);
        assertEquals(1, cav.evaluationCount());
        assertEquals("late prim not yet folded mid-frame", 2, riggedMeshes(cav).size());

        rc.frameCount = 8;
        runAnimations(cav, rc);
        runAnimations(cav, rc);
        assertEquals("one evaluation for frame 8", 2, cav.evaluationCount());
        assertEquals("late prim folded on the next frame", 3, riggedMeshes(cav).size());
        assertTrue(riggedMeshes(cav).contains(child2Drawable));

        // Null context always evaluates (pre-9.46 behaviour for
        // off-render-thread callers and the rig suites).
        runAnimations(cav, null);
        runAnimations(cav, null);
        assertEquals(4, cav.evaluationCount());

        // A different RenderContext is a different frame stream:
        // same frameCount still evaluates once there.
        RenderContext rc2 = fakeContext(8);
        runAnimations(cav, rc2);
        runAnimations(cav, rc2);
        assertEquals(5, cav.evaluationCount());

        // Steady state: further frames change nothing in the fold.
        rc.frameCount = 9;
        runAnimations(cav, rc);
        assertEquals(6, cav.evaluationCount());
        assertEquals(3, riggedMeshes(cav).size());
    }

    @Test
    public void cavPollingSourcePins() throws Exception {
        String cav = read("render/animesh/ControlAvatar.java");
        assertTrue(cav.contains("lastEvaluatedFrame"));
        assertFalse("no per-poll HashSet construction",
                cav.contains("new HashSet<>(found)"));
        String attach = read("render/avatar/DrawableAttachments.java");
        assertTrue("partition resolution reused in GL30 passes",
                attach.contains("wornCavs"));
        // Fences: pelvis composition and LEQUAL pass untouched
        // by construction -- the partition still routes CAV
        // prims to drawPrim, never the wearer palette.
        assertTrue(attach.contains("cav.drawPrim(renderContext, obj, 1)"));
        assertTrue(attach.contains("GLES30.glDepthFunc(515)"));
    }

    // ---------------- FPS counter ----------------

    static SharedPreferences fakePrefs(Map<String, Object> map) {
        return (SharedPreferences) Proxy.newProxyInstance(
                Build946SeamsTest.class.getClassLoader(),
                new Class<?>[]{SharedPreferences.class},
                (proxy, method, args) -> {
                    String n = method.getName();
                    if (n.equals("getBoolean")) {
                        Object v = map.get(args[0]);
                        return v != null ? v : args[1];
                    }
                    if (n.equals("getFloat")) {
                        Object v = map.get(args[0]);
                        return v != null ? v : args[1];
                    }
                    if (n.equals("edit")) {
                        return Proxy.newProxyInstance(
                                Build946SeamsTest.class.getClassLoader(),
                                new Class<?>[]{SharedPreferences.Editor.class},
                                (p2, m2, a2) -> {
                                    if (m2.getName().startsWith("put")) {
                                        map.put((String) a2[0], a2[1]);
                                        return p2;
                                    }
                                    if (m2.getName().equals("apply")) {
                                        return null;
                                    }
                                    if (m2.getName().equals("commit")) {
                                        return true;
                                    }
                                    return p2;
                                });
                    }
                    throw new UnsupportedOperationException(n);
                });
    }

    @Test
    public void fpsToggleDefaultOffAndPositionPersists() {
        Map<String, Object> map = new HashMap<>();
        SharedPreferences prefs = fakePrefs(map);
        assertFalse("FPS counter OFF by default", FpsOverlay.isEnabled(prefs));
        float[] def = FpsOverlay.loadPosition(prefs);
        assertEquals(FpsOverlay.DEFAULT_X_FRACTION, def[0], 0.0f);
        assertEquals(FpsOverlay.DEFAULT_Y_FRACTION, def[1], 0.0f);

        map.put(FpsOverlay.KEY_ENABLED, Boolean.TRUE);
        assertTrue(FpsOverlay.isEnabled(prefs));

        FpsOverlay.savePosition(prefs, 0.73f, 0.21f);
        float[] loaded = FpsOverlay.loadPosition(prefs);
        assertEquals(0.73f, loaded[0], 0.0001f);
        assertEquals(0.21f, loaded[1], 0.0001f);

        // Out-of-range stored values clamp back on screen.
        FpsOverlay.savePosition(prefs, 4.0f, -2.0f);
        float[] clamped = FpsOverlay.loadPosition(prefs);
        assertEquals(1.0f, clamped[0], 0.0f);
        assertEquals(0.0f, clamped[1], 0.0f);
    }

    @Test
    public void fpsDragMathClampsToParent() {
        // Fraction is of the free travel (parent minus box), so
        // 0 = flush left/top, 1 = flush right/bottom at any size.
        assertEquals(0, FpsOverlay.marginPx(0.0f, 1000, 100));
        assertEquals(900, FpsOverlay.marginPx(1.0f, 1000, 100));
        assertEquals(450, FpsOverlay.marginPx(0.5f, 1000, 100));
        assertEquals(0, FpsOverlay.marginPx(0.5f, 80, 100));

        // Dragging right/down increases the fraction; past the
        // edge it clamps instead of leaving the screen.
        assertEquals(0.6f, FpsOverlay.dragFraction(0.5f, 90.0f, 1000, 100), 0.0001f);
        assertEquals(1.0f, FpsOverlay.dragFraction(0.5f, 5000.0f, 1000, 100), 0.0f);
        assertEquals(0.0f, FpsOverlay.dragFraction(0.5f, -5000.0f, 1000, 100), 0.0f);
        // Degenerate parent: fraction unchanged, no divide-by-zero.
        assertEquals(0.5f, FpsOverlay.dragFraction(0.5f, 10.0f, 100, 100), 0.0f);
    }

    @Test
    public void fpsFormatAndRendererSeam() throws Exception {
        assertEquals("30 FPS", FpsOverlay.formatFps(29.6f));
        assertEquals("60 FPS", FpsOverlay.formatFps(60.0f));
        assertEquals("-- FPS", FpsOverlay.formatFps(0.0f));
        assertEquals("-- FPS", FpsOverlay.formatFps(Float.NaN));

        WorldViewRenderer renderer = (WorldViewRenderer) unsafe()
                .allocateInstance(WorldViewRenderer.class);
        assertEquals(0.0f, renderer.getCurrentFps(), 0.0f);
        setField(renderer, WorldViewRenderer.class, "currentFps", 42.5f);
        assertEquals(42.5f, renderer.getCurrentFps(), 0.0f);

        String activity = read("ui/render/WorldViewActivity.java");
        assertTrue(activity.contains("FpsOverlay"));
        String overlay = read("ui/render/FpsOverlay.java");
        assertTrue("touch listener on the box itself only",
                overlay.contains("setOnTouchListener"));
        assertTrue("hidden state stops the update loop",
                overlay.contains("removeCallbacks"));
    }

    // ---------------- settings tidy census ----------------

    static Map<String, String> keyDefaults(String xml) {
        Map<String, String> out = new LinkedHashMap<>();
        Matcher m = Pattern.compile(
                "android:key=\"([^\"]+)\"[^>]*?android:defaultValue=\"([^\"]*)\"")
                .matcher(xml);
        while (m.find()) {
            out.put(m.group(1), m.group(2));
        }
        // Keys with no defaultValue attribute (sub-pages, the
        // avatar limit carries one; record presence only).
        Matcher k = Pattern.compile("android:key=\"([^\"]+)\"").matcher(xml);
        while (k.find()) {
            if (!out.containsKey(k.group(1))) {
                out.put(k.group(1), null);
            }
        }
        return out;
    }

    @Test
    public void settingsKeysAndDefaultsPreserved() throws Exception {
        Map<String, String> main = keyDefaults(readRes("xml/preferences_3d.xml"));
        Map<String, String> expectedMain = new LinkedHashMap<>();
        expectedMain.put("advanced_rendering", "true");
        expectedMain.put("drawDistance", "20");
        expectedMain.put("chat_over_3d", "true");
        expectedMain.put("show_group_chat_bubbles", "false");
        expectedMain.put("show_group_titles", "true");
        expectedMain.put("cam_button_enabled", "false");
        expectedMain.put("arrows_rotate_avatar", "false");
        // The one new setting: FPS counter, OFF by default, on
        // the 3D settings page.
        expectedMain.put(FpsOverlay.KEY_ENABLED, "false");
        // BUILD 9.77: avatar physics toggle (default ON) +
        // strength selector (default 2) on the 3D root page,
        // not advanced-dependent.
        expectedMain.put("avatar_physics", "true");
        expectedMain.put("avatar_physics_strength", "2");
        assertEquals(expectedMain, main);

        Map<String, String> perf = keyDefaults(readRes("xml/preferences_3d_perf.xml"));
        Map<String, String> expectedPerf = new LinkedHashMap<>();
        expectedPerf.put("gl_frame_cap", "30");
        expectedPerf.put("gl_adaptive_graphics", "false");  // BUILD 9.86 default off
        expectedPerf.put("gl_thermal_floor", "false");  // BUILD 9.117 Thermal protection, default off
        expectedPerf.put("gl_thermal_floor", "false");  // BUILD 9.117 Thermal protection, default off
        expectedPerf.put("gl_render_scale", "75");
        // BUILD 9.92: presenter + generation moved to the new
        // Experimental category, both OFF by default
        // (multiplier selector removed in 9.88).
        expectedPerf.put("gl_zerofg_presenter", "false");
        expectedPerf.put("gl_zerofg_generation", "false");
        expectedPerf.put("avatarCountLimit", "5");
        // BUILD 9.108: avatar distance toggles, ON default.
        expectedPerf.put("gl_avatar_simplified", "true");
        expectedPerf.put("gl_avatar_complexity", "true");
        expectedPerf.put("gl_avatar_throttle", "true");
        expectedPerf.put("mesh_rendering", "high");
        expectedPerf.put("gl_dynamic_lod", "true");
        expectedPerf.put("max_particle_count", "4096");
        expectedPerf.put("hover_text", "huds");
        expectedPerf.put("terrain_textures", "true");
        expectedPerf.put("gl_materials", "false");
        expectedPerf.put("gl_dynamic_lighting", "false"); // 9.95
        expectedPerf.put("gl_shadows", "false"); // 9.95
        expectedPerf.put("high_quality_textures", "false");
        expectedPerf.put("gl_texture_size", "512");
        expectedPerf.put("compressed_textures", "true");
        // BUILD 9.75: texture compression selector, ETC2 default
        // preserves 9.47-9.74 behaviour.
        expectedPerf.put("gl_texture_compression", "etc2");
        expectedPerf.put("texture_memory_limit", "2048");
        expectedPerf.put("max_texture_downloads", "32");
        assertEquals("same keys/defaults, tidied order",
                expectedPerf, perf);
    }

    @Test
    public void settingsGroupedAndOrdered() throws Exception {
        String main = readRes("xml/preferences_3d.xml");
        String perf = readRes("xml/preferences_3d_perf.xml");
        assertTrue(main.contains("<PreferenceCategory"));
        assertTrue(perf.contains("<PreferenceCategory"));
        // Performance page order: frame rate first, then the
        // big levers, textures last.
        assertTrue(perf.indexOf("gl_frame_cap") < perf.indexOf("gl_render_scale"));
        assertTrue(perf.indexOf("gl_render_scale") < perf.indexOf("gl_dynamic_lod"));
        assertTrue(perf.indexOf("gl_dynamic_lod") < perf.indexOf("gl_texture_size"));
        assertTrue(perf.indexOf("gl_materials") < perf.indexOf("gl_texture_size"));
        // FPS toggle sits with the 3D view display options,
        // after draw distance.
        assertTrue(main.indexOf("drawDistance")
                < main.indexOf(FpsOverlay.KEY_ENABLED));
    }
}
