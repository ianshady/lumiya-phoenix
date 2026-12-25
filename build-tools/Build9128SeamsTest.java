import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;
import com.lumiyaviewer.lumiya.GlobalOptions;
import com.lumiyaviewer.lumiya.render.RenderContext;
import com.lumiyaviewer.lumiya.render.glres.GLLoadQueue;
import com.lumiyaviewer.lumiya.res.executors.Startable;
import com.lumiyaviewer.lumiya.res.executors.StartingExecutor;
import com.lumiyaviewer.lumiya.res.textures.TextureStreaming;
import com.lumiyaviewer.lumiya.utils.HasPriority;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/* BUILD 9.128 seams: texture streaming fix after the
 * 9.127 device verdict + ElvenMyst scan (gateActive
 * 2 of 4 with 215 waiting, deferred 544,787 /
 * starved 14,659 vs queued 2,996, uploadReordered
 * 11/2756, upgraded 0). Work-conserving far cap,
 * hook once per gate pass, counters on transitions
 * only, paced aging, need-growth upgrade, explicit
 * pressure total cap, toggle OFF = exact 9.126.
 * Rig only; device verdict pending. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, manifest = Config.NONE)
public class Build9128SeamsTest {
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
        boolean started;
        Fake(int p) { priority = p; }
        public void start() { started = true; }
        public int getPriority() { return priority; }
    }

    /* Fixed S24-shaped policy (farCap 2 of 4) so the
     * rig host core count cannot change the verdict;
     * transition counters delegate to the real hook. */
    private static final class FixedHook implements
            StartingExecutor.AdmissionHook {
        final boolean enabled;
        final int farCap;
        final int totalCap;
        int evals;
        FixedHook(boolean enabled, int farCap,
                int totalCap) {
            this.enabled = enabled;
            this.farCap = farCap;
            this.totalCap = totalCap;
        }
        public StartingExecutor.AdmissionPolicy
                beginAdmission(int max, int active) {
            evals++;
            return new StartingExecutor.AdmissionPolicy(
                    enabled, TextureStreaming.FAR_PRIORITY,
                    farCap, totalCap,
                    TextureStreaming.AGED_ADMIT_MS);
        }
        public void onDeferred(Startable s) {
            TextureStreaming.GATE_HOOK.onDeferred(s);
        }
        public void onPressureHeld(Startable s) {
            TextureStreaming.GATE_HOOK.onPressureHeld(s);
        }
        public void onAdmitted(Startable s, int kind) {
            TextureStreaming.GATE_HOOK.onAdmitted(s, kind);
        }
    }

    private static StartingExecutor gate(FixedHook hook) {
        StartingExecutor gate = new StartingExecutor(4);
        gate.setAdmissionHook(hook);
        return gate;
    }

    @Test public void farOnlyQueueFillsAllSlots() {
        TextureStreaming.clearForTest();
        FixedHook hook = new FixedHook(true, 2, 4);
        StartingExecutor gate = gate(hook);
        List<Fake> far = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            Fake f = new Fake(6 + (i % 2));
            far.add(f);
            gate.queueRequest(f);
        }
        // OLD FAULT: gateActive stuck at farCap=2 with
        // work waiting. Work-conserving: all 4 slots
        // run far work, 2 of them borrowed.
        assertEquals(4, gate.activeCount());
        assertEquals(6, gate.waitingCount());
        assertEquals(2, TextureStreaming.borrowed.get());
        assertEquals(0, TextureStreaming.deferred.get());
        // hook evaluated once per gate pass (one per
        // queueRequest here), never per candidate:
        // 10 passes, not 10 x waiting-list scans.
        assertEquals(10, hook.evals);
        // repeated scans do not inflate counters
        gate.queueRequest(far.get(9));
        gate.queueRequest(far.get(8));
        assertEquals(2, TextureStreaming.borrowed.get());
        assertEquals(0, TextureStreaming.deferred.get());
        assertEquals(0, TextureStreaming.starved.get());
    }

    @Test public void nearWaitingBlocksFarBeyondCap() {
        TextureStreaming.clearForTest();
        FixedHook hook = new FixedHook(true, 2, 4);
        StartingExecutor gate = gate(hook);
        Fake[] far = new Fake[4];
        for (int i = 0; i < 4; i++) {
            far[i] = new Fake(6);
            gate.queueRequest(far[i]);
        }
        assertEquals(4, gate.activeCount());
        Fake farWaiting = new Fake(7);
        Fake near = new Fake(4);
        gate.queueRequest(farWaiting);
        gate.queueRequest(near);
        // near arrives while far fills the gate: it
        // gets the next freed slot, ahead of the far
        // burst already waiting.
        gate.completeRequest(far[0]);
        assertTrue(near.started);
        assertFalse(farWaiting.started);
        // next freed slot: no near waiting, far borrows
        gate.completeRequest(far[1]);
        assertTrue(farWaiting.started);
        assertEquals(4, gate.activeCount());
    }

    @Test public void countersCountTransitionsOnly() {
        // pure verdict matrix
        assertTrue(TextureStreaming.mayAdmitFar(
            false, 99, 1, 5, 0L, 0)); // OFF admits all
        assertTrue(TextureStreaming.mayAdmitFar(
            true, 1, 2, 5, 0L, 0)); // within cap
        assertTrue(TextureStreaming.mayAdmitFar(
            true, 4, 2, 0, 0L, 0)); // borrow idle slot
        assertFalse(TextureStreaming.mayAdmitFar(
            true, 2, 2, 1, 0L, 0)); // near waiting: held
        assertTrue(TextureStreaming.mayAdmitFar(
            true, 2, 2, 1,
            TextureStreaming.AGED_ADMIT_MS, 0));
        assertFalse(TextureStreaming.mayAdmitFar(
            true, 2, 2, 1,
            TextureStreaming.AGED_ADMIT_MS, 1));
        // real hook: one eval per beginAdmission call
        TextureStreaming.clearForTest();
        TextureStreaming.GATE_HOOK.beginAdmission(4, 0);
        TextureStreaming.GATE_HOOK.beginAdmission(4, 2);
        assertEquals(2, TextureStreaming.hookEvals.get());
        String summary = TextureStreaming.summary();
        for (String needle : new String[]{
                "textureStreaming enabled=true",
                "deferred=", "upgraded=", "hqUpgraded=",
                "starved=", "borrowed=", "pressureHeld=",
                "hookEvals=", "farCap=", "totalCap=",
                "gateSlots="}) {
            pin(summary, needle);
        }
    }

    @Test public void pressureTotalCapExplicit() {
        // policy matrix: pressure caps TOTAL, floor 1
        assertEquals(4, TextureStreaming.totalCap(4, 0, 0));
        assertEquals(4, TextureStreaming.totalCap(4, 1, 1));
        assertEquals(3, TextureStreaming.totalCap(4, 2, 0));
        assertEquals(3, TextureStreaming.totalCap(4, 0, 2));
        assertEquals(1, TextureStreaming.totalCap(1, 9, 4));
        assertEquals(1, TextureStreaming.farCap(4, 2, 0));
        // gate behaviour under pressure: 3 of 4 slots
        // run (explicit cap, far borrowing within it),
        // distinct held far counted once however many
        // scans pass.
        TextureStreaming.clearForTest();
        FixedHook hook = new FixedHook(true, 1, 3);
        StartingExecutor gate = gate(hook);
        List<Fake> far = new ArrayList<>();
        for (int i = 0; i < 6; i++) {
            Fake f = new Fake(6);
            far.add(f);
            gate.queueRequest(f);
        }
        assertEquals(3, gate.activeCount());
        assertEquals(3, gate.waitingCount());
        assertEquals(3, TextureStreaming.deferred.get());
        assertEquals(3,
            TextureStreaming.pressureHeld.get());
        for (int i = 0; i < 5; i++) {
            gate.queueRequest(far.get(5));
        }
        assertEquals(3, TextureStreaming.deferred.get());
        assertEquals(3,
            TextureStreaming.pressureHeld.get());
        // a completion admits the next far at once
        // (paced, never stranded) without recounting
        gate.completeRequest(far.get(0));
        assertEquals(3, gate.activeCount());
        assertEquals(3, TextureStreaming.deferred.get());
    }

    private static void backdate(StartingExecutor gate,
            Startable target, long msAgo)
            throws Exception {
        Field f = StartingExecutor.class
            .getDeclaredField("waitingRequests");
        f.setAccessible(true);
        List<?> waiting = (List<?>) f.get(gate);
        for (Object w : waiting) {
            Field sf = w.getClass()
                .getDeclaredField("startable");
            sf.setAccessible(true);
            if (sf.get(w) == target) {
                Field ef = w.getClass()
                    .getDeclaredField("enqueuedAtMs");
                ef.setAccessible(true);
                ef.setLong(w,
                    System.currentTimeMillis() - msAgo);
                return;
            }
        }
        fail("waiting entry not found");
    }

    @Test public void agingPacedNotThundering()
            throws Exception {
        TextureStreaming.clearForTest();
        FixedHook hook = new FixedHook(true, 1, 4);
        StartingExecutor gate = gate(hook);
        Fake[] active = new Fake[4];
        for (int i = 0; i < 4; i++) {
            active[i] = new Fake(6);
            gate.queueRequest(active[i]);
        }
        Fake aged1 = new Fake(6);
        Fake aged2 = new Fake(6);
        Fake medium = new Fake(5);
        gate.queueRequest(aged1);
        gate.queueRequest(aged2);
        gate.queueRequest(medium);
        // both far requests aged past the floor and
        // promoted (eff 3) ahead of medium
        backdate(gate, aged1, 200_000L);
        backdate(gate, aged2, 190_000L);
        // one slot frees: exactly one aged admission
        gate.completeRequest(active[0]);
        assertTrue(aged1.started ^ aged2.started);
        assertEquals(1, TextureStreaming.starved.get());
        // next slot: aged pacing holds the second aged
        // far behind medium -- no thundering batch
        gate.completeRequest(active[1]);
        assertTrue(medium.started);
        assertEquals(1, TextureStreaming.starved.get());
        // aged admission completes: the remaining aged
        // far admits at once (never starves); with no
        // near work waiting it borrows, so starved
        // stays 1 -- pacing, not a second aged jump
        gate.completeRequest(aged1.started
            ? aged1 : aged2);
        assertTrue(aged1.started && aged2.started);
        assertEquals(1, TextureStreaming.starved.get());
    }

    @Test public void upgradeOnNeedGrowth() {
        TextureStreaming.clearForTest();
        FixedHook hook = new FixedHook(true, 2, 4);
        StartingExecutor gate = gate(hook);
        Fake[] active = new Fake[4];
        for (int i = 0; i < 4; i++) {
            active[i] = new Fake(6);
            gate.queueRequest(active[i]);
        }
        Fake walkUp = new Fake(7);
        gate.queueRequest(walkUp);
        assertFalse(walkUp.started);
        // walked up to it: live priority leaves far
        walkUp.priority = 4;
        gate.completeRequest(active[0]);
        assertTrue(walkUp.started);
        assertEquals(1, TextureStreaming.upgraded.get());
        // progressive HQ phase counts separately
        TextureStreaming.noteUpgraded();
        assertEquals(1, TextureStreaming.hqUpgraded.get());
        assertEquals(1, TextureStreaming.upgraded.get());
    }

    @Test public void toggleOffExactPriorPath() {
        TextureStreaming.clearForTest();
        // disabled policy: far fills every slot, no
        // streaming counters move, eff order as 9.126
        FixedHook hook = new FixedHook(false, 1, 1);
        StartingExecutor gate = gate(hook);
        Fake[] far = new Fake[6];
        for (int i = 0; i < 6; i++) {
            far[i] = new Fake(6);
            gate.queueRequest(far[i]);
        }
        assertEquals(4, gate.activeCount());
        Fake near = new Fake(4);
        gate.queueRequest(near);
        gate.completeRequest(far[0]);
        assertTrue(near.started);
        assertEquals(0, TextureStreaming.borrowed.get());
        assertEquals(0, TextureStreaming.deferred.get());
        assertEquals(0, TextureStreaming.starved.get());
        assertEquals(0, TextureStreaming.upgraded.get());
        // real toggle OFF: policy snapshot disabled,
        // upload pick returns head unchanged
        GlobalOptions.INSTANCE.getInstance()
            .textureStreamingEnabled = false;
        try {
            assertFalse(TextureStreaming.enabled());
            assertFalse(TextureStreaming.GATE_HOOK
                .beginAdmission(4, 0).enabled);
            GLLoadQueue queue = new GLLoadQueue() {
                public void RunLoadQueue(
                        RenderContext rc) { }
            };
            FakeLoad head = new FakeLoad(7);
            queue.add(new FakeLoad(1));
            assertSame(head,
                queue.pickStreamingFirst(head));
            assertEquals(0,
                TextureStreaming.uploadReordered.get());
        } finally {
            GlobalOptions.INSTANCE.getInstance()
                .textureStreamingEnabled = true;
        }
        assertTrue(TextureStreaming.enabled());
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

    @Test public void uploadReordersBySnapshot() {
        TextureStreaming.clearForTest();
        GLLoadQueue queue = new GLLoadQueue() {
            public void RunLoadQueue(RenderContext rc) { }
        };
        FakeLoad far = new FakeLoad(7);
        FakeLoad medium = new FakeLoad(5);
        FakeLoad picked = new FakeLoad(3);
        FakeLoad far2 = new FakeLoad(6);
        queue.add(medium);
        queue.add(picked);
        queue.add(far2);
        // strictly higher need swaps ahead, head is
        // re-queued, nothing lost, counted once
        assertSame(picked, queue.pickStreamingFirst(far));
        assertEquals(1,
            TextureStreaming.uploadReordered.get());
        assertEquals(3, queue.loadQueue.getSize());
        // head already best: no reorder, no churn count
        GLLoadQueue.GLLoadable head =
            queue.loadQueue.poll();
        GLLoadQueue.GLLoadable pick =
            queue.pickStreamingFirst(head);
        assertTrue(pick == medium || pick == head);
        java.util.Set<GLLoadQueue.GLLoadable> rest =
            new java.util.HashSet<>();
        rest.add(pick);
        GLLoadQueue.GLLoadable item;
        while ((item = queue.loadQueue.poll()) != null) {
            rest.add(item);
        }
        assertEquals(new java.util.HashSet<>(
            java.util.Arrays.asList(far, medium, far2)),
            rest);
        // uploaded counts actual loads via callers
        TextureStreaming.noteUploaded();
        assertEquals(1, TextureStreaming.uploaded.get());
    }

    @Test public void wiringPins() throws Exception {
        String gate = src(
            "res/executors/StartingExecutor.java");
        pin(gate, "AdmissionPolicy beginAdmission(");
        pin(gate, "ADMIT_BORROWED");
        pin(gate, "ADMIT_AGED");
        pin(gate, "ADMIT_UPGRADED");
        assertFalse("per-candidate hook is gone",
            gate.contains("hook.mayStart"));
        String streaming = src(
            "res/textures/TextureStreaming.java");
        pin(streaming, "beginAdmission(int maxConcurrent");
        pin(streaming, "totalCap(int maxConcurrent");
        assertFalse("weak deferred set is gone",
            streaming.contains("WeakHashMap"));
        String cache = src("res/textures/TextureCache.java");
        assertEquals(2, cache.split(
            "setAdmissionHook\\(\\s*TextureStreaming"
            + "\\.GATE_HOOK\\)", -1).length - 1);
        pin(cache, "int cap = decodeCapFor(");
        String loadQueue = src(
            "render/glres/GLLoadQueue.java");
        pin(loadQueue, "peekBatch(31)");
        pin(loadQueue, "noteUploadReordered()");
        String weak = src(
            "res/collections/WeakQueue.java");
        pin(weak, "peekBatch(int max)");
        String async = src(
            "render/glres/GLAsyncLoadQueue.java");
        pin(async, "pickStreamingFirst(take)");
        pin(async, ".noteUploaded();");
        String sync = src(
            "render/glres/GLSyncLoadQueue.java");
        pin(sync, "pickStreamingFirst(this.loadQueue.poll())");
        pin(sync, ".noteUploaded();");
        // ASTC/ETC2 alpha gate untouched (9.93 fence)
        String glCache = src(
            "render/glres/textures/GLTextureCache.java");
        pin(glCache,
            "Math.max(openJPEG.width, openJPEG.height) > 128");
        // deleted far-object impostors stay deleted
        for (String body : new String[]{gate, streaming,
                cache, loadQueue, weak}) {
            assertFalse(body.contains("farObject"));
            assertFalse(body.contains("FarObject"));
        }
    }
}
