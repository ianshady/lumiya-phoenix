import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;
import com.lumiyaviewer.lumiya.render.RenderContext;
import com.lumiyaviewer.lumiya.render.glres.GLLoadQueue;
import com.lumiyaviewer.lumiya.res.executors.Startable;
import com.lumiyaviewer.lumiya.res.textures.TextureCache;
import com.lumiyaviewer.lumiya.res.textures.TextureStreaming;
import com.lumiyaviewer.lumiya.utils.HasPriority;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/* BUILD 9.127 seams, updated for the 9.128
 * work-conserving redesign (see Build9128SeamsTest):
 * far cap applies only while near work waits, far
 * borrows idle slots, hook evaluated once per gate
 * pass, counters on transitions only. Toggle OFF =
 * exact 9.126 path. Decode size unchanged. No
 * far-object impostors. Rig only. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, manifest = Config.NONE)
public class Build9127SeamsTest {
    private static final String J =
        "../app/src/main/java/com/lumiyaviewer/lumiya/";
    private static String src(String p) throws Exception {
        return new String(Files.readAllBytes(
            Paths.get(J + p)), "UTF-8");
    }
    private static void pin(String body, String needle) {
        assertTrue("missing: " + needle,
            body.contains(needle));
    }

    private static final class Fake implements Startable,
            HasPriority {
        int priority;
        Fake(int p) { priority = p; }
        public void start() { }
        public int getPriority() { return priority; }
    }

    @Test public void farClassAndCapMatrix() {
        // sculpt1 baked2 picked3 close/HUD4 medium5
        // are never the deferred class
        for (int p = 1; p <= 5; p++) {
            assertFalse(TextureStreaming.isFar(p));
        }
        assertTrue(TextureStreaming.isFar(6)); // far
        assertTrue(TextureStreaming.isFar(7)); // unseen
        // base cap half the decode threads
        assertEquals(2, TextureStreaming.farCap(4, 0, 0));
        assertEquals(1, TextureStreaming.farCap(2, 0, 0));
        assertEquals(1, TextureStreaming.farCap(3, 0, 0));
        // Adaptive / thermal tighten, floor 1
        assertEquals(1, TextureStreaming.farCap(4, 2, 0));
        assertEquals(1, TextureStreaming.farCap(4, 0, 2));
        assertEquals(1, TextureStreaming.farCap(4, 9, 4));
        assertEquals(2, TextureStreaming.farCap(4, 1, 1));
    }

    @Test public void admissionNeverStarves() {
        // toggle OFF admits everything (exact 9.126)
        assertTrue(TextureStreaming.mayAdmitFar(
            false, 99, 1, 5, 0L, 0));
        // under cap admits even with near waiting
        assertTrue(TextureStreaming.mayAdmitFar(
            true, 0, 2, 3, 0L, 0));
        assertTrue(TextureStreaming.mayAdmitFar(
            true, 1, 2, 3, 0L, 0));
        // 9.128: at cap with NO near waiting, far
        // borrows the idle reserved slot (the 9.127
        // reservation-idle fault is gone)
        assertTrue(TextureStreaming.mayAdmitFar(
            true, 2, 2, 0, 0L, 0));
        // at cap with near waiting: held for near
        assertFalse(TextureStreaming.mayAdmitFar(
            true, 2, 2, 1, 0L, 0));
        assertFalse(TextureStreaming.mayAdmitFar(
            true, 5, 1, 1,
            TextureStreaming.AGED_ADMIT_MS - 1, 0));
        // aging floor admits over the cap, paced to
        // one concurrent aged admission: no stall,
        // no thundering batch
        assertTrue(TextureStreaming.mayAdmitFar(
            true, 5, 1, 1,
            TextureStreaming.AGED_ADMIT_MS, 0));
        assertFalse(TextureStreaming.mayAdmitFar(
            true, 5, 1, 1,
            TextureStreaming.AGED_ADMIT_MS, 1));
        assertTrue(TextureStreaming.agedAdmit(
            TextureStreaming.AGED_ADMIT_MS));
        assertFalse(TextureStreaming.agedAdmit(0L));
        // explicit pressure total cap, floor 1
        assertEquals(4, TextureStreaming.totalCap(4, 0, 0));
        assertEquals(3, TextureStreaming.totalCap(4, 2, 0));
        assertEquals(1, TextureStreaming.totalCap(1, 9, 4));
    }

    @Test public void gateHookPolicySnapshot() {
        TextureStreaming.clearForTest();
        assertTrue("toggle default ON",
            TextureStreaming.enabled());
        // one policy snapshot per gate pass, counted
        com.lumiyaviewer.lumiya.res.executors
            .StartingExecutor.AdmissionPolicy policy =
            TextureStreaming.GATE_HOOK
                .beginAdmission(4, 2);
        assertTrue(policy.enabled);
        assertEquals(TextureStreaming.FAR_PRIORITY,
            policy.lowPriorityThreshold);
        assertTrue(policy.lowPriorityCap >= 1);
        assertTrue(policy.totalCap >= 1);
        assertEquals(TextureStreaming.AGED_ADMIT_MS,
            policy.agedAdmitMs);
        assertEquals(1, TextureStreaming.hookEvals.get());
        // transition callbacks count distinct requests
        TextureStreaming.GATE_HOOK.onDeferred(new Fake(7));
        TextureStreaming.GATE_HOOK
            .onPressureHeld(new Fake(7));
        TextureStreaming.GATE_HOOK.onAdmitted(new Fake(6),
            com.lumiyaviewer.lumiya.res.executors
                .StartingExecutor.ADMIT_BORROWED);
        TextureStreaming.GATE_HOOK.onAdmitted(new Fake(6),
            com.lumiyaviewer.lumiya.res.executors
                .StartingExecutor.ADMIT_AGED);
        TextureStreaming.GATE_HOOK.onAdmitted(new Fake(4),
            com.lumiyaviewer.lumiya.res.executors
                .StartingExecutor.ADMIT_UPGRADED);
        assertEquals(1, TextureStreaming.deferred.get());
        assertEquals(1,
            TextureStreaming.pressureHeld.get());
        assertEquals(1, TextureStreaming.borrowed.get());
        assertEquals(1, TextureStreaming.starved.get());
        assertEquals(1, TextureStreaming.upgraded.get());
        String summary = TextureStreaming.summary();
        for (String needle : new String[]{
                "textureStreaming enabled=true",
                "queued=", "deferred=", "decoded=",
                "upgraded=", "starved=", "farCap=",
                "totalCap=", "borrowed="}) {
            pin(summary, needle);
        }
    }

    private static final class FakeLoad implements
            GLLoadQueue.GLLoadable {
        final int priority;
        FakeLoad(int p) { priority = p; }
        public void GLCompleteLoad() { }
        public int GLGetLoadSize() { return 1; }
        public int GLLoad(RenderContext rc,
                GLLoadQueue.GLLoadHandler h) { return 1; }
        public int loadPriority() { return priority; }
    }

    @Test public void uploadPicksHighestScreenNeed() {
        TextureStreaming.clearForTest();
        GLLoadQueue queue = new GLLoadQueue() {
            public void RunLoadQueue(RenderContext rc) { }
        };
        FakeLoad far = new FakeLoad(7);
        FakeLoad medium = new FakeLoad(5);
        FakeLoad picked = new FakeLoad(3);
        FakeLoad far2 = new FakeLoad(6);
        // queue head is far; picked uploads first
        queue.add(medium);
        queue.add(picked);
        queue.add(far2);
        GLLoadQueue.GLLoadable first =
            queue.pickStreamingFirst(far);
        assertSame(picked, first);
        assertEquals(1,
            TextureStreaming.uploadReordered.get());
        // the rest stay queued, none lost (WeakQueue
        // order is hash order, so assert the set):
        // next pick is medium (5) over far2 (6)/far (7)
        GLLoadQueue.GLLoadable head = queue.loadQueue.poll();
        assertNotNull(head);
        assertSame(medium, queue.pickStreamingFirst(head));
        java.util.Set<GLLoadQueue.GLLoadable> rest =
            new java.util.HashSet<>();
        GLLoadQueue.GLLoadable item;
        while ((item = queue.loadQueue.poll()) != null) {
            rest.add(item);
        }
        assertEquals(new java.util.HashSet<>(
            java.util.Arrays.asList(far, far2)), rest);
    }

    @Test public void completionBudgetMatrix() {
        // OFF / unpressured = exact 9.126 budget
        assertArrayEquals(new long[]{48L, 4_000_000L},
            TextureStreaming.completionBudget(
                false, false, 3, 4));
        assertArrayEquals(new long[]{48L, 4_000_000L},
            TextureStreaming.completionBudget(
                true, false, 0, 1));
        assertArrayEquals(new long[]{16L, 2_000_000L},
            TextureStreaming.completionBudget(
                true, true, 0, 0));
        // pressure tightens, never to zero (no stall)
        assertArrayEquals(new long[]{24L, 3_000_000L},
            TextureStreaming.completionBudget(
                true, false, 1, 0));
        assertArrayEquals(new long[]{24L, 3_000_000L},
            TextureStreaming.completionBudget(
                true, false, 0, 2));
        assertArrayEquals(new long[]{12L, 1_500_000L},
            TextureStreaming.completionBudget(
                true, true, 0, 4));
    }

    @Test public void wiringPins() throws Exception {
        String options = src("GlobalOptions.java");
        pin(options, "textureStreamingEnabled = true");
        pin(options, "\"gl_texture_streaming\", true");
        String cache = src("res/textures/TextureCache.java");
        // hook on both Prim gates, fetch gate untouched
        assertEquals(2, cache.split(
            "setAdmissionHook\\(\\s*TextureStreaming"
            + "\\.GATE_HOOK\\)", -1).length - 1);
        pin(cache, "TextureStreaming.noteQueued()");
        pin(cache, "TextureStreaming.noteDecoded()");
        pin(cache, "TextureStreaming.noteUpgraded()");
        // decode size path untouched: tier cap + sculpt
        // exemption exactly as 9.126 (no blurry-forever,
        // no cache artifact change)
        pin(cache, "int cap = decodeCapFor(");
        String gate = src(
            "res/executors/StartingExecutor.java");
        pin(gate, "interface AdmissionHook");
        pin(gate, "hook.beginAdmission(");
        String loadQueue = src(
            "render/glres/GLLoadQueue.java");
        pin(loadQueue, "pickStreamingFirst");
        pin(loadQueue, "default int loadPriority()");
        String resourceCache = src(
            "render/glres/GLResourceCache.java");
        pin(resourceCache, "public int loadPriority()");
        pin(resourceCache, ".decodePriority(");
        String async = src(
            "render/glres/GLAsyncLoadQueue.java");
        pin(async, "pickStreamingFirst(take)");
        String sync = src(
            "render/glres/GLSyncLoadQueue.java");
        pin(sync, "pickStreamingFirst(this.loadQueue.poll())");
        String context = src("render/RenderContext.java");
        pin(context, "TextureStreaming.completionBudget(");
        // ASTC/ETC2 alpha gate untouched (9.93 fence)
        String glCache = src(
            "render/glres/textures/GLTextureCache.java");
        pin(glCache,
            "Math.max(openJPEG.width, openJPEG.height) > 128");
        // deleted far-object impostors stay deleted
        for (String body : new String[]{options, cache,
                gate, loadQueue, resourceCache, context,
                src("res/textures/TextureStreaming.java")}) {
            assertFalse(body.contains("farObject"));
            assertFalse(body.contains("FarObject"));
        }
    }

    @Test public void settingsRowDefaultOn()
            throws Exception {
        String xml = new String(Files.readAllBytes(
            Paths.get("../app/src/main/res/xml/"
                + "preferences_3d_perf.xml")), "UTF-8");
        pin(xml, "Texture streaming");
        pin(xml, "android:key=\"gl_texture_streaming\"");
        int row = xml.indexOf("gl_texture_streaming");
        int end = xml.indexOf("/>", row);
        pin(xml.substring(row, end),
            "android:defaultValue=\"true\"");
    }
}
