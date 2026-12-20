import static org.junit.Assert.*;
import org.junit.Test;
import java.lang.ref.WeakReference;
import java.nio.file.*;
import java.util.*;
import com.lumiyaviewer.lumiya.media.SoundManager;
import com.lumiyaviewer.lumiya.react.UIThreadExecutor;
import com.lumiyaviewer.lumiya.render.ParticleRenderer;
import com.lumiyaviewer.lumiya.render.animesh.ControlAvatars;
import com.lumiyaviewer.lumiya.slproto.prims.GLTFMaterialStore;

/* BUILD 9.80: bounded/drain defects proven in code by the
 * marcus-lag desks (collections/memory/ui-thread/
 * threads-recent). Carrier NOT device-convicted; verdict
 * pending on Marcus A54 + Nessa S24. Fixes only:
 * 1. SoundManager SoundPool LRU unload (64), failed cap,
 *    pending-per-sound cap; attached/loop/pending/recent
 *    (possibly playing) sounds are never evicted.
 * 2. ParticleRenderer slot LRU (64); frame-used slots
 *    protected; eviction only drops the strong ref (the
 *    bounded GL cache / phantom GLFree path owns delete).
 * 3. ControlAvatars stale-only prune sweep; live flagged
 *    linksets are never evicted (animesh/linkset fences).
 * 4. UIThreadExecutor 8 ms drain slice + repost, order
 *    and serial semantics preserved.
 * 5. GLTFMaterialStore listener dedup + dead-ref prune on
 *    register, no listener for already-resolved material,
 *    failed set capped FIFO. Resolved map uncapped. */
public class Build980SeamsTest {

    private static String read(String rel) throws Exception {
        return new String(Files.readAllBytes(
            Paths.get("../" + rel)), "UTF-8");
    }
    private static final String JAVA =
        "app/src/main/java/com/lumiyaviewer/lumiya/";
    private static UUID id(int n) {
        return new UUID(0L, n);
    }

    // ---- 1. SoundManager bounds ----
    @Test public void soundCapsAreBounded() {
        assertEquals(64, SoundManager.MAX_LOADED_SOUNDS);
        assertTrue(SoundManager.MAX_FAILED_ASSETS > 0
            && SoundManager.MAX_FAILED_ASSETS <= 512);
        assertTrue(SoundManager.MAX_PENDING_PER_SOUND > 0
            && SoundManager.MAX_PENDING_PER_SOUND <= 8);
    }

    @Test public void soundEvictionIsLruAndSkipsPinned()
            throws Exception {
        // 200 distinct sounds, old logic retained all 200;
        // new policy must bring the eligible set to cap,
        // eldest first, never touching pinned/recent.
        LinkedHashMap<UUID, Long> lru = new LinkedHashMap<>();
        long now = 1000000L;
        for (int i = 0; i < 200; i++) {
            lru.put(id(i), now - 60000L + i);
        }
        Set<UUID> pinned = new HashSet<>(Arrays.asList(
            id(0), id(1), id(2))); // attached/loop/pending
        List<UUID> victims = SoundManager.soundEvictionVictims(
            lru, pinned, 64, now);
        // 200 - 64 = 136 victims, none pinned, eldest first.
        assertEquals(136, victims.size());
        assertEquals(id(3), victims.get(0));
        for (UUID v : victims) assertFalse(pinned.contains(v));
        // Recently played (possibly still playing) protected:
        LinkedHashMap<UUID, Long> recent = new LinkedHashMap<>();
        for (int i = 0; i < 100; i++) recent.put(id(i), now - i);
        assertTrue(SoundManager.soundEvictionVictims(
            recent, Collections.<UUID>emptySet(), 64, now)
            .isEmpty());
        // At/under cap: no victims.
        LinkedHashMap<UUID, Long> small = new LinkedHashMap<>();
        for (int i = 0; i < 64; i++) {
            small.put(id(i), now - 60000L);
        }
        assertTrue(SoundManager.soundEvictionVictims(
            small, Collections.<UUID>emptySet(), 64, now)
            .isEmpty());
        String sm = read(JAVA + "media/SoundManager.java");
        assertTrue(sm.contains(".unload("));
        assertTrue(sm.contains("soundEvictionVictims("));
        assertTrue(sm.contains("pendingAdmission("));
        assertTrue(sm.contains("addFailedAsset("));
    }

    @Test public void soundPendingAdmissionCapsPerSound() {
        int cap = SoundManager.MAX_PENDING_PER_SOUND;
        // Room: append (-1).
        assertEquals(-1, SoundManager.pendingAdmission(
            cap - 1, false, 0));
        // Full, incoming one-shot: drop incoming (-2).
        assertEquals(-2, SoundManager.pendingAdmission(
            cap, false, 0));
        // Full, incoming attached, oldest non-attached at 1:
        // evict index 1 to make room for the attached play.
        assertEquals(1, SoundManager.pendingAdmission(
            cap, true, 1));
        // Full of attached, incoming attached: drop incoming.
        assertEquals(-2, SoundManager.pendingAdmission(
            cap, true, -1));
    }

    // ---- 2. ParticleRenderer slot bound ----
    @Test public void particleSlotsBoundedLru() throws Exception {
        assertEquals(64, ParticleRenderer.MAX_TEXTURE_SLOTS);
        LinkedHashMap<UUID, Object> slots = new LinkedHashMap<>();
        for (int i = 0; i < 150; i++) slots.put(id(i), new Object());
        Set<UUID> frameUsed = new HashSet<>(Arrays.asList(
            id(0), id(149)));
        List<UUID> victims = ParticleRenderer
            .slotEvictionVictims(slots, frameUsed, 64);
        assertEquals(86, victims.size());
        assertFalse(victims.contains(id(0)));
        assertFalse(victims.contains(id(149)));
        assertEquals(id(1), victims.get(0));
        String pr = read(JAVA + "render/ParticleRenderer.java");
        assertTrue(pr.contains("slotEvictionVictims("));
        // Eviction must not glDelete off the phantom path.
        String slotFor = pr.substring(pr.indexOf("slotFor("));
        assertFalse(slotFor.substring(0,
            Math.min(2000, slotFor.length()))
            .contains("glDelete"));
    }

    // ---- 3. ControlAvatars stale-only prune ----
    @Test public void controlAvatarPruneIsStaleOnly()
            throws Exception {
        // Live flagged linkset: never stale, whatever else.
        assertFalse(ControlAvatars.isStaleEntry(
            false, false, true));
        // Dead CAV, dead root, or flag cleared: stale.
        assertTrue(ControlAvatars.isStaleEntry(
            true, false, true));
        assertTrue(ControlAvatars.isStaleEntry(
            false, true, true));
        assertTrue(ControlAvatars.isStaleEntry(
            false, false, false));
        assertTrue(ControlAvatars.REGISTRY_SWEEP_THRESHOLD > 0);
        assertFalse(ControlAvatars.shouldSweepRegistry(
            ControlAvatars.REGISTRY_SWEEP_THRESHOLD - 1));
        assertTrue(ControlAvatars.shouldSweepRegistry(
            ControlAvatars.REGISTRY_SWEEP_THRESHOLD));
        String ca = read(JAVA
            + "render/animesh/ControlAvatars.java");
        assertTrue(ca.contains("pruneStale()"));
        // No hard eviction of live entries: prune gates on
        // isStaleEntry only.
        assertTrue(ca.contains("isStaleEntry(cav.isDead()"));
    }

    // ---- 4. UIThreadExecutor time slice ----
    @Test public void uiDrainYieldsAfterBudget() throws Exception {
        long budget = UIThreadExecutor.DRAIN_BUDGET_NS;
        assertTrue(budget >= 4000000L && budget <= 16000000L);
        long start = 1000000000L;
        // Nothing ran yet: never yield (progress guarantee),
        // even past budget.
        assertFalse(UIThreadExecutor.shouldYieldDrain(
            start, start + budget * 10, 0));
        // Ran some, inside budget: keep draining.
        assertFalse(UIThreadExecutor.shouldYieldDrain(
            start, start + budget / 2, 5));
        // Ran some, budget spent: yield + repost.
        assertTrue(UIThreadExecutor.shouldYieldDrain(
            start, start + budget, 5));
        String ui = read(JAVA + "react/UIThreadExecutor.java");
        assertTrue(ui.contains("shouldYieldDrain("));
        assertTrue(ui.contains("handler.post(this$0.queueRunnable)"));
    }

    // ---- 5. GLTFMaterialStore listeners ----
    @Test public void gltfListenerDedupAndPrune() throws Exception {
        final int[] calls = {0};
        GLTFMaterialStore.MaterialListener listener =
            new GLTFMaterialStore.MaterialListener() {
                public void onGLTFMaterialChanged() { calls[0]++; }
            };
        Set<WeakReference<GLTFMaterialStore.MaterialListener>> set =
            Collections.newSetFromMap(
                new java.util.concurrent.ConcurrentHashMap<
                    WeakReference<GLTFMaterialStore
                        .MaterialListener>, Boolean>());
        // Dead refs from departed objects.
        for (int i = 0; i < 50; i++) {
            WeakReference<GLTFMaterialStore.MaterialListener> dead =
                new WeakReference<
                    GLTFMaterialStore.MaterialListener>(null);
            set.add(dead);
        }
        // Same listener registered repeatedly (old logic
        // appended one ref per registration, unbounded):
        for (int i = 0; i < 100; i++) {
            GLTFMaterialStore.addListenerDedup(set, listener);
        }
        assertEquals(1, set.size());
        assertSame(listener, set.iterator().next().get());
        // A distinct live listener still registers.
        GLTFMaterialStore.MaterialListener other =
            new GLTFMaterialStore.MaterialListener() {
                public void onGLTFMaterialChanged() { }
            };
        assertTrue(GLTFMaterialStore.addListenerDedup(set, other));
        assertEquals(2, set.size());
        assertFalse(GLTFMaterialStore.addListenerDedup(
            set, listener));
        assertEquals(2, set.size());
        assertTrue(GLTFMaterialStore.MAX_FAILED_MATERIALS > 0);
        String g = read(JAVA + "slproto/prims/GLTFMaterialStore.java");
        assertTrue(g.contains("addListenerDedup(setComputeIfAbsent"));
        assertTrue(g.contains("addFailedMaterial("));
        // Already-resolved material takes no new listener.
        assertTrue(g.contains("resolved.containsKey(id)"));
    }
}
