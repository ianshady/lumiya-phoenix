import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;
import com.lumiyaviewer.lumiya.render.avatar.AvatarDistancePolicy;
import com.lumiyaviewer.lumiya.ui.render.AdaptiveGraphics;
import com.lumiyaviewer.lumiya.res.textures.TextureCache;
import com.lumiyaviewer.lumiya.res.textures.TextureCompressedCache;
import com.lumiyaviewer.lumiya.res.textures.TextureDiskCacheEvictor;
import java.io.File;
import java.io.RandomAccessFile;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/* BUILD 9.120 seams (Firestorm comparison first):
 * fetch stall scans _40/_41 (7 parked 58 s pool idle
 * at 101 FPS; ElvenMyst 1076 parked, pool 0/0,
 * in-system 0, aged 0, cache pinned at scaled cap,
 * latch on, download squeezed 8). Convicted:
 * latch clears only <=0.90xcap but only-copy floor
 * stopped at cap (permanent latch at full cache);
 * latched admission denies bucket>=1/unseen at
 * estimate>=cap; aged near-only floor + 60 s hint
 * TTL = aged threshold, parked bucket decayed to
 * unseen. In-system bound exonerated (0 of 32).
 * Firestorm: no cache-full admission gate, purge
 * LRU to 0.80, HTTP semaphore bounds concurrency,
 * waiters released in priority order.
 * Fix: stall floor fills idle pool slots to the
 * effective cap in priority order; parked bucket
 * captured; latched/headroom squeeze 8->16;
 * latched only-copy purge floor 0.90xcap.
 * Fold-ins: >5 near avatars not drawing (protected
 * pass was simplified-toggle-gated) and standalone
 * Thermal protection toggle. Cabinets untouched.
 * Rig only; no device claim. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, manifest = Config.NONE)
public class Build9120SeamsTest {
    private static final long MIB = 1024L * 1024L;
    private static String src(String p) throws Exception {
        return new String(Files.readAllBytes(Paths.get(
            "../app/src/main/java/com/lumiyaviewer/lumiya/"
            + p)), "UTF-8");
    }
    private static void pin(String p, String needle)
            throws Exception {
        assertTrue(p + " missing: " + needle,
                src(p).contains(needle));
    }
    private static File sparse(File dir, String name,
            long len, long mtime) throws Exception {
        File f = new File(dir, name);
        f.getParentFile().mkdirs();
        RandomAccessFile raf =
                new RandomAccessFile(f, "rw");
        raf.setLength(len);
        raf.close();
        assertTrue(f.setLastModified(mtime));
        return f;
    }
    private static String stem(int i) {
        return String.format(
            "55555555-0000-0000-0000-%012d", i);
    }

    @Test public void stallFloorNeverZeroWhenIdle() {
        // Scan shapes: pool idle, effective squeezed.
        assertEquals(8, TextureCompressedCache
            .stallFloorSlots(0, 8));
        assertEquals(16, TextureCompressedCache
            .stallFloorSlots(0, 16));
        assertTrue(TextureCompressedCache
            .stallFloorAdmit(0, 8));
        // Partially busy: fill only the idle slots.
        assertEquals(5, TextureCompressedCache
            .stallFloorSlots(3, 8));
        assertEquals(1, TextureCompressedCache
            .stallFloorSlots(15, 16));
        // Full / overfull: floor adds nothing (bound
        // and priority queue own the rest).
        assertEquals(0, TextureCompressedCache
            .stallFloorSlots(8, 8));
        assertEquals(0, TextureCompressedCache
            .stallFloorSlots(31, 8));
        assertFalse(TextureCompressedCache
            .stallFloorAdmit(16, 16));
        // Ceiling still binds a raw user cap.
        assertEquals(32, TextureCompressedCache
            .stallFloorSlots(0, 128));
        assertEquals(1, TextureCompressedCache
            .stallFloorSlots(0, 1));
    }

    @Test public void latchedAdmissionStallReproduced() {
        long cap = 1610612736L; // scan scaled cap
        long est = 1636081408L; // scan over-cap estimate
        // The stall: latched at/over cap denies every
        // non-close bucket; close only to cap+32MiB.
        assertFalse(TextureCompressedCache.admitFetch(
            true, est, cap, false, 1, false));
        assertFalse(TextureCompressedCache.admitFetch(
            true, est, cap, false, 2, false));
        assertFalse(TextureCompressedCache.admitFetch(
            true, est, cap, false, -1, false));
        assertTrue(TextureCompressedCache.admitFetch(
            true, est, cap, false, 0, false));
        assertFalse(TextureCompressedCache.admitFetch(
            true, cap + 32 * MIB, cap, false, 0, false));
        // Bypass unchanged.
        assertTrue(TextureCompressedCache.admitFetch(
            true, est, cap, true, -1, false));
        // Aged floor as-was: unseen (decayed bucket)
        // never ages in, however old.
        assertFalse(TextureCompressedCache.agedAdmit(
            170_000L, 0, -1, false, est, cap));
        assertTrue(TextureCompressedCache.agedAdmit(
            170_000L, 0, 1, false, est, cap));
    }

    @Test public void throughputUnderPressure() {
        // Latched / headroom squeeze 8 -> 16.
        assertEquals(16, TextureCompressedCache
            .effectiveDownloadCap(128, 0, true));
        assertEquals(16, TextureCompressedCache
            .effectiveDownloadCap(128, 0, true, true));
        long cap = 1610612736L;
        assertEquals(16, TextureCompressedCache
            .effectiveDownloadCap(128, 0, false, false,
                0, cap, cap));
        // Below headroom band: full ceiling.
        assertEquals(32, TextureCompressedCache
            .effectiveDownloadCap(128, 0, false, false,
                0, cap / 2, cap));
        // Decode depth still wins over the floor.
        assertEquals(8, TextureCompressedCache
            .effectiveDownloadCap(128, 200, true));
        assertEquals(8, TextureCompressedCache
            .effectiveDownloadCap(128, 100, true));
        // Thermal still wins (toggle rules untouched).
        assertEquals(8, TextureCompressedCache
            .effectiveDownloadCap(128, 0, true, false, 3));
        assertEquals(4, TextureCompressedCache
            .effectiveDownloadCap(128, 0, true, false, 4));
        // Lower user cap still wins.
        assertEquals(8, TextureCompressedCache
            .effectiveDownloadCap(8, 0, true));
    }

    @Test public void latchedPurgeFloorReachesLatchClear()
            throws Exception {
        long now = System.currentTimeMillis();
        long old = now - 3_600_000L; // grace-eligible
        // Only-copy jp2s, total 1000, cap 1000:
        // unlatched pass does not run / stops at cap;
        // latched purge deletes oldest only-copy down
        // to 0.90xcap = 900, the latch-clear line.
        File dir = Files.createTempDirectory("ev9120a")
            .toFile();
        File[] f = new File[10];
        for (int i = 0; i < 10; i++) {
            f[i] = sparse(dir, stem(i + 1) + ".jp2",
                100, old + i * 1000L);
        }
        TextureDiskCacheEvictor.Result r =
            TextureDiskCacheEvictor.evictIfNeeded(
                Arrays.asList(dir), 1000L, now,
                900_000L, true);
        assertEquals(900L, r.bytesAfter);
        assertFalse(f[0].exists()); // oldest first
        assertTrue(f[1].exists());
        assertEquals(1, r.onlyCopyDeleted);
        // Latch clear now reachable from that pass.
        assertFalse(TextureCache.nextEmergencyLatched(
            true, 1000L, r.bytesAfter, 0, 1000L));
        // As-was arithmetic: ending at cap kept latch.
        assertTrue(TextureCache.nextEmergencyLatched(
            true, 1000L, 1000L, 0, 1000L));

        // Over cap pinned shape: total 1100 cap 1000
        // latched -> purge to 900 (2 oldest), not
        // stop at 1000.
        dir = Files.createTempDirectory("ev9120b")
            .toFile();
        for (int i = 0; i < 11; i++) {
            f[i % 10] = sparse(dir, stem(i + 1) + ".jp2",
                100, old + i * 1000L);
        }
        r = TextureDiskCacheEvictor.evictIfNeeded(
            Arrays.asList(dir), 1000L, now, 900_000L,
            true);
        assertEquals(900L, r.bytesAfter);
        assertEquals(2, r.onlyCopyDeleted);

        // Unlatched: 9.118 floor kept (stop at cap).
        dir = Files.createTempDirectory("ev9120c")
            .toFile();
        for (int i = 0; i < 11; i++) {
            sparse(dir, stem(i + 1) + ".jp2", 100,
                old + i * 1000L);
        }
        r = TextureDiskCacheEvictor.evictIfNeeded(
            Arrays.asList(dir), 1000L, now, 900_000L,
            false);
        assertEquals(1000L, r.bytesAfter);
        assertEquals(1, r.onlyCopyDeleted);
    }

    @Test public void purgeFloorRespectsProtection()
            throws Exception {
        long now = System.currentTimeMillis();
        long fresh = now - 180_000L; // pass-3 pool
        File dir = Files.createTempDirectory("ev9120d")
            .toFile();
        File prot = sparse(dir, stem(1) + ".jp2",
            1000, fresh);
        File sel = sparse(dir, stem(2) + ".jp2",
            1000, fresh + 1000);
        File plain = sparse(dir, stem(3) + ".jp2",
            1000, fresh + 2000);
        Set<String> protectedSet = new HashSet<>(
            Arrays.asList(stem(1), stem(2)));
        Set<String> selectedSet = new HashSet<>(
            Arrays.asList(stem(2)));
        // Latched purge floor must not eat protected /
        // selected below the cap+128MiB ceiling.
        TextureDiskCacheEvictor.Result r =
            TextureDiskCacheEvictor.evictIfNeeded(
                Arrays.asList(dir), 1500L, now,
                900_000L, true, protectedSet,
                selectedSet);
        assertTrue(prot.exists());
        assertTrue(sel.exists());
        assertFalse(plain.exists());
        assertEquals(0, r.protectedDeleted);
    }

    @Test public void stallFloorWiring() throws Exception {
        String tcc = "res/textures/"
            + "TextureCompressedCache.java";
        pin(tcc, "stallFloorSlots(");
        pin(tcc, "stallFloorAdmittedTotal");
        pin(tcc, "stallFloorAdmittedTotal=");
        pin(tcc, "parkedBucket");
        pin(tcc, "stallFloorNow(true)");
        pin(tcc, "stallFloorNow(false)");
        pin("res/textures/TextureDiskCacheEvictor.java",
            "onlyCopyFloor");
        // Drain still stale-drops and bound-checks;
        // floor is priority-ordered inside the drain.
        String s = src(tcc);
        assertTrue(s.contains("isStaleDemand()"));
        assertTrue(s.contains("admitWithinBoundNow("));
        assertTrue(s.indexOf("boolean floor")
            > s.indexOf("public final void drainDeferred()"));
        // Fences: no thermal/Adaptive auto-enable, no
        // near-trim change in touched paths.
        assertFalse(s.contains("thermalFloorEnabled = true"));
        assertFalse(s.contains("adaptiveGraphicsEnabled = true"));
    }

    /* Fold-in 1: more than 5 avatars not drawing.
     * Self + 10 others within 20 m, heavy, manual
     * limit 5 and Adaptive-floored limit 3, simplified
     * on AND off: every near avatar full, none
     * simplified/naked/names-only. Far overflow keeps
     * the hard limit and follows the toggle. */
    @Test public void moreThanFiveNearAvatarsDraw() {
        int n = 11;
        boolean[] self = new boolean[n];
        boolean[] picked = new boolean[n];
        boolean[] wasFull = new boolean[n];
        float[] dist = new float[n];
        double[] raw = new double[n];
        double[] score = new double[n];
        long[] cx = new long[n];
        self[0] = true;
        for (int i = 0; i < n; i++) {
            dist[i] = i * 1.5f; // 0..15 m, all near
            raw[i] = score[i] = 1000.0 - i;
            cx[i] = 300_000L; // heavy: legs must not bite
        }
        for (int limit : new int[] {5, 3}) {
            for (boolean simplified
                    : new boolean[] {true, false}) {
                AvatarDistancePolicy.Result r =
                    AvatarDistancePolicy.assignTiers(
                        self, picked, wasFull, dist, raw,
                        score, cx, limit, simplified, true,
                        AvatarDistancePolicy
                            .AGGREGATE_COMPLEXITY_BUDGET);
                /* 9.122 intentional: simplified=true is
                 * the impostor toggle -- near overflow
                 * is clothed impostor, full = limit;
                 * off = near overflow full (no naked). */
                assertEquals("limit " + limit
                    + " simplified " + simplified,
                    simplified ? limit : n, r.fullCount);
                assertEquals(0, r.simplifiedCount);
                assertEquals(simplified ? n - limit : 0,
                        r.impostorCount);
                assertEquals(0, r.namesOnlyCount);
                assertEquals(0, r.budgetDemotedCount);
                for (int i = 0; i < n; i++) {
                    assertTrue(r.tiers[i]
                        != AvatarDistancePolicy
                            .TIER_SIMPLIFIED);
                }
            }
        }
        // Far crowd, limit 5: 5 full max; simplified on
        // -> next simplified; off -> names-only. Near
        // self still full either way.
        int m = 20;
        boolean[] self2 = new boolean[m];
        float[] dist2 = new float[m];
        double[] raw2 = new double[m];
        long[] cx2 = new long[m];
        self2[0] = true;
        for (int i = 0; i < m; i++) {
            dist2[i] = i == 0 ? 0f : 40f;
            raw2[i] = 1000.0 - i;
            cx2[i] = 10_000L;
        }
        AvatarDistancePolicy.Result on =
            AvatarDistancePolicy.assignTiers(self2,
                new boolean[m], new boolean[m], dist2,
                raw2, raw2, cx2, 5, true, true,
                AvatarDistancePolicy
                    .AGGREGATE_COMPLEXITY_BUDGET);
        /* 9.122 intentional: impostor overflow. */
        assertEquals(5, on.fullCount);
        assertEquals(0, on.simplifiedCount);
        assertEquals(15, on.impostorCount);
        assertEquals(0, on.namesOnlyCount);
        AvatarDistancePolicy.Result off =
            AvatarDistancePolicy.assignTiers(self2,
                new boolean[m], new boolean[m], dist2,
                raw2, raw2, cx2, 5, false, true,
                AvatarDistancePolicy
                    .AGGREGATE_COMPLEXITY_BUDGET);
        /* 9.122 intentional: impostors off, far
         * overflow simplified cap then names. */
        assertEquals(5, off.fullCount);
        assertEquals(12, off.simplifiedCount);
        assertEquals(3, off.namesOnlyCount);
        assertEquals(AvatarDistancePolicy.TIER_FULL,
            off.tiers[0]);
    }

    /* Fold-in 2: Thermal protection standalone.
     * Default OFF; toggle on works Adaptive off;
     * toggle off never sheds; both on = max; extras
     * (mesh/Materials) ride FPS level only. */
    @Test public void thermalStandaloneToggle()
            throws Exception {
        // Matrix.
        assertEquals(0, AdaptiveGraphics
            .effectiveLevel(0, 4, false, false));
        assertEquals(3, AdaptiveGraphics
            .effectiveLevel(0, 3, false, true));
        assertEquals(4, AdaptiveGraphics
            .effectiveLevel(4, 1, false, true)
                == 1 ? 4 : -1); // FPS ignored Adaptive off
        assertEquals(2, AdaptiveGraphics
            .effectiveLevel(2, 4, true, false));
        assertEquals(4, AdaptiveGraphics
            .effectiveLevel(2, 4, true, true));
        assertEquals(2, AdaptiveGraphics
            .effectiveLevel(2, 1, true, true));
        // Wiring: tick samples on toggle alone,
        // Adaptive-off hot path applies thermal level
        // with extras level 0, toggle-off clears.
        String wva = "ui/render/WorldViewActivity.java";
        pin(wva, "boolean thermalActive = rs.thermalFloorEnabled;");
        pin(wva, "applyAdaptiveEffective(rs, thermalFloor,");
        pin(wva, "opts.applyAdaptiveLevel(fpsLevel)");
        assertFalse(src(wva).contains(
            "opts.applyAdaptiveLevel(lvl)"));
        pin(wva, "adaptiveGraphics.clearThermalFloor()");
        pin("ui/render/RenderSettings.java",
            "getBoolean(\"gl_thermal_floor\", false)");
        // Settings row: default off, no Adaptive
        // dependency, standalone wording.
        String xml = new String(Files.readAllBytes(
            Paths.get("../app/src/main/res/xml/"
                + "preferences_3d_perf.xml")), "UTF-8");
        int t = xml.indexOf("gl_thermal_floor");
        assertTrue(t >= 0);
        String row = xml.substring(
            Math.max(0, t - 200),
            Math.min(xml.length(), t + 600));
        assertTrue(row.contains(
            "android:defaultValue=\"false\""));
        assertFalse(row.contains("android:dependency"));
        assertTrue(row.contains(
            "Works with or without Adaptive"));
        assertTrue(row.contains(
            "Never turns off Materials or mesh detail"));
    }

    /* Fold-in 1b (Nessa update): avatars drew after
     * restart; >5 not drawing happened after
     * Adaptive+thermal on then off -- restore path.
     * Restore must be ungated and force a fresh
     * avatar tier resort at the user limit; resume
     * must apply the effective (thermal-included)
     * level with extras on the FPS level only. */
    @Test public void restoreAfterAdaptiveThermalOff()
            throws Exception {
        String wva = "ui/render/WorldViewActivity.java";
        String w = src(wva);
        // No forceRelease/signature gate on restore.
        assertFalse(w.contains(
            "else if (adaptiveGraphics.forceRelease())"));
        assertTrue(w.contains("if (!adaptiveRestored)"));
        assertTrue(w.contains(
            "adaptiveRestored = false;"));
        // Full restore: level, thermal floor + shed,
        // extras, user setters, forced tier resort.
        pin(wva, "adaptiveGraphics.clearThermalFloor()");
        pin(wva, "setThermalShedLevel(0)");
        pin(wva, "opts.clearAdaptiveFloor()");
        pin(wva, "mGLView.setAvatarCountLimit(rs.avatarCountLimit)");
        pin(wva, "mGLView.forceAvatarTierRefresh()");
        // Resume: effective level, extras FPS-only;
        // standalone thermal kept when hot.
        pin(wva, "AdaptiveGraphics.effectiveLevel(");
        pin(wva, "adaptiveGraphics.thermalFloor(),");
        assertFalse(w.contains(
            "opts.applyAdaptiveLevel(lvl)"));
        // Forced resort chain reaches the tree and
        // forgets the last resort, so an unchanged
        // limit value cannot keep graded tiers.
        pin("render/spatial/SpatialTree.java",
            "invalidateAvatarTiers()");
        pin("render/spatial/SpatialTree.java",
            "this.lastAvatarLimit = -1;");
        pin("render/spatial/SpatialObjectIndex.java",
            "forceAvatarTierRefresh()");
        pin("render/spatial/SpatialObjectIndex.java",
            "this.spatialTree.invalidateAvatarTiers()");
        pin("render/spatial/SpatialIndex.java",
            "forceAvatarTierRefresh()");
        pin("render/WorldViewRenderer.java",
            "forceAvatarTierRefresh()");
        pin("ui/render/WorldSurfaceView.java",
            "forceAvatarTierRefresh()");
    }
}
