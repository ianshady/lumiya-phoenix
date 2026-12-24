import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;
import com.lumiyaviewer.lumiya.render.drawable.DrawableFaceTexture;
import com.lumiyaviewer.lumiya.render.spatial.FrustrumInfo;
import com.lumiyaviewer.lumiya.render.spatial.SpatialObjectIndex;
import com.lumiyaviewer.lumiya.res.textures.TextureCache;
import com.lumiyaviewer.lumiya.res.textures.TextureCompressedCache;
import com.lumiyaviewer.lumiya.res.textures.TextureDiskCacheEvictor;
import com.lumiyaviewer.lumiya.res.textures.TexturePriorityHints;
import java.io.File;
import java.io.RandomAccessFile;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/* BUILD 9.118 seams (Firestorm cross-comparison):
 * Cache thrash: evictor rank redundant sidecar>raw>
 * jp2, only-copy derived, only-copy jp2 last;
 * only-copy deletions stop at cap; protected/live
 * exempt passes 1-2, pass 3 only above cap+128MiB
 * non-selected; protection = live buckets 0/1/2 +
 * selected + HUD + baked/sculpt; touch double
 * throttle 120x120 -> 30x30 (drawn age <75 s);
 * admission aged only bucket0/1/selected 1/drain
 * >=60 s estimate<cap+32MiB, pressure bands far/
 * unseen >=0.85 medium >=0.95, download cap <=8
 * while estimate>0.90, pressure refresh >32MiB /
 * ending <=target after over cap; cap scaling
 * min(1536,max(768,free/8)) reserve free-2GiB.
 * Spatial rebuild: object no-op vs indexed snapshot
 * (0.02 m, flags, same binned node, matrix),
 * frustum epsilon vs last walked (0.05 m / any
 * viewDistance / MVP 0.0005), 1 s heartbeat,
 * cause counters. Rig only; no device claim. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, manifest = Config.NONE)
public class Build9118SeamsTest {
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
            "44444444-0000-0000-0000-%012d", i);
    }

    @Test public void evictionRankOrder() {
        // cls: 0 jp2, 1 raw, 2 sidecar.
        assertEquals(0, TextureDiskCacheEvictor
            .evictionRank(2, 3));
        assertEquals(1, TextureDiskCacheEvictor
            .evictionRank(1, 3));
        assertEquals(2, TextureDiskCacheEvictor
            .evictionRank(0, 3));
        assertEquals(3, TextureDiskCacheEvictor
            .evictionRank(1, 1));
        assertEquals(3, TextureDiskCacheEvictor
            .evictionRank(2, 1));
        assertEquals(4, TextureDiskCacheEvictor
            .evictionRank(0, 1));
    }

    /* Redundant derived go before the canonical jp2,
     * and a jp2 that becomes only-copy mid-pass
     * demotes behind only-copy derived and stops at
     * cap (never deleted to the 0.85 target). */
    @Test public void evictorOrderAndOnlyCopyFloor()
            throws Exception {
        long now = System.currentTimeMillis();
        long old = now - 3_600_000L;
        File dir = Files.createTempDirectory("ev9118a")
            .toFile();
        // Bundle A: sidecar+raw+jp2, 100 each.
        File aSide = sparse(dir, stem(1) + "-256x256.etc2",
            100, old);
        File aRaw = sparse(dir, stem(1) + ".raw",
            100, old + 1000);
        File aJp2 = sparse(dir, stem(1) + ".jp2",
            100, old + 2000);
        // Bundle B: only-copy raw. Bundle C: only jp2.
        File bRaw = sparse(dir, stem(2) + ".raw",
            100, old + 3000);
        File cJp2 = sparse(dir, stem(3) + ".jp2",
            100, old + 4000);
        // Total 500, cap 400, target 340. Pass 1:
        // sidecar (400, at cap) then raw is redundant
        // -> deletes to 300 <= target. jp2s survive.
        TextureDiskCacheEvictor.Result r =
            TextureDiskCacheEvictor.evictIfNeeded(
                Arrays.asList(dir), 400L, now, 900_000L);
        assertFalse(aSide.exists());
        assertFalse(aRaw.exists());
        assertTrue(aJp2.exists());
        assertTrue(bRaw.exists());
        assertTrue(cJp2.exists());
        assertEquals(300L, r.bytesAfter);
        assertEquals(0, r.onlyCopyDeleted);

        // Only-copy floor: total 500, cap 450,
        // target 382. Redundant sidecar+raw delete
        // (to 300) -- still above target? No: 300 <
        // 382, so construct tighter: cap 290,
        // target 246. Redundant deletes to 300,
        // only-copy may delete only down to cap 290:
        // one only-copy derived (bRaw, rank 3)
        // deletes to 200; only-copy jp2s survive
        // even though 200 < target already. To prove
        // the floor itself, cap 350 target 297:
        // redundant to 300 (>297, <=cap): no
        // only-copy deletion at all.
        dir = Files.createTempDirectory("ev9118b")
            .toFile();
        aSide = sparse(dir, stem(1) + "-256x256.etc2",
            100, old);
        aRaw = sparse(dir, stem(1) + ".raw",
            100, old + 1000);
        aJp2 = sparse(dir, stem(1) + ".jp2",
            100, old + 2000);
        bRaw = sparse(dir, stem(2) + ".raw",
            100, old + 3000);
        cJp2 = sparse(dir, stem(3) + ".jp2",
            100, old + 4000);
        r = TextureDiskCacheEvictor.evictIfNeeded(
            Arrays.asList(dir), 350L, now, 900_000L);
        assertFalse(aSide.exists());
        assertFalse(aRaw.exists());
        assertTrue("only-copy floor at cap",
            aJp2.exists() && bRaw.exists()
                && cJp2.exists());
        assertEquals(300L, r.bytesAfter);
        assertEquals(0, r.onlyCopyDeleted);

        // Over cap with only only-copy files:
        // derived (rank 3) before jp2 (rank 4),
        // stop at cap.
        dir = Files.createTempDirectory("ev9118c")
            .toFile();
        bRaw = sparse(dir, stem(2) + ".raw", 100, old);
        cJp2 = sparse(dir, stem(3) + ".jp2",
            100, old + 1000);
        File dJp2 = sparse(dir, stem(4) + ".jp2",
            100, old + 2000);
        r = TextureDiskCacheEvictor.evictIfNeeded(
            Arrays.asList(dir), 250L, now, 900_000L);
        assertFalse(bRaw.exists());
        assertTrue(cJp2.exists() && dJp2.exists());
        assertEquals(200L, r.bytesAfter);
        assertEquals(1, r.onlyCopyDeleted);
    }

    /* Protected exempt passes 1-2; pass 3 deletes
     * protected non-selected only above cap+128MiB;
     * selected exempt always. Small-cap analogue:
     * ceiling = cap + 128MiB is huge vs fixture, so
     * protected survives pass 3 here; the ceiling
     * arithmetic is pinned via the constant and a
     * >128MiB sparse fixture below. */
    @Test public void evictorProtectedExempt()
            throws Exception {
        long now = System.currentTimeMillis();
        long fresh = now - 180_000L; // pass-3 pool
        File dir = Files.createTempDirectory("ev9118d")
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
        // Cap 1500, total 3000, latched: pass 3
        // deletes plain only-copy down to cap --
        // 3000->2000 still over cap, protected and
        // selected exempt below the hard ceiling.
        TextureDiskCacheEvictor.Result r =
            TextureDiskCacheEvictor.evictIfNeeded(
                Arrays.asList(dir), 1500L, now,
                900_000L, true, protectedSet,
                selectedSet);
        assertTrue(prot.exists());
        assertTrue(sel.exists());
        assertFalse(plain.exists());
        assertEquals(2000L, r.bytesAfter);
        assertEquals(0, r.protectedDeleted);
        assertEquals(128L * MIB,
            TextureDiskCacheEvictor
                .PROTECTED_CEILING_EXTRA_BYTES);

        // Above the hard ceiling pass 3 deletes
        // protected non-selected (oldest first),
        // selected still exempt. Sparse 140MiB
        // protected + 140MiB selected, cap 100MiB:
        // total 280 > ceiling 228MiB, protected
        // deletes, selected survives over cap.
        dir = Files.createTempDirectory("ev9118e")
            .toFile();
        prot = sparse(dir, stem(1) + ".jp2",
            140 * MIB, fresh);
        sel = sparse(dir, stem(2) + ".jp2",
            140 * MIB, fresh + 1000);
        r = TextureDiskCacheEvictor.evictIfNeeded(
            Arrays.asList(dir), 100 * MIB, now,
            900_000L, true, protectedSet, selectedSet);
        assertFalse(prot.exists());
        assertTrue(sel.exists());
        assertEquals(1, r.protectedDeleted);
    }

    @Test public void protectionExpansion() {
        TexturePriorityHints.clearForTest();
        UUID close = UUID.randomUUID();
        UUID medium = UUID.randomUUID();
        UUID far = UUID.randomUUID();
        UUID hud = UUID.randomUUID();
        UUID sel = UUID.randomUUID();
        UUID baked = UUID.randomUUID();
        TexturePriorityHints.noteVisible(close, 1.0f);
        TexturePriorityHints.noteVisible(medium, 30.0f);
        TexturePriorityHints.noteVisible(far, 100.0f);
        TexturePriorityHints.noteHud(hud);
        TexturePriorityHints.noteSelected(sel);
        TexturePriorityHints.noteProtectedClass(baked);
        Set<String> stems =
            TexturePriorityHints.protectedStems();
        for (UUID u : new UUID[]{close, medium, far,
                hud, sel, baked}) {
            assertTrue(u.toString(), stems.contains(
                u.toString().toLowerCase(Locale.US)));
        }
        assertTrue(TexturePriorityHints.isHud(hud));
        assertEquals(0, TexturePriorityHints
            .bucketFor(hud));
        Set<String> selected =
            TexturePriorityHints.selectedStems();
        assertTrue(selected.contains(
            sel.toString().toLowerCase(Locale.US)));
        assertFalse(selected.contains(
            far.toString().toLowerCase(Locale.US)));
        TexturePriorityHints.clearForTest();
    }

    @Test public void touchInvariant() throws Exception {
        assertEquals(30_000L,
            TextureCache.TOUCH_AGE_GATE_MS);
        assertEquals(30_000L,
            DrawableFaceTexture.DISK_TOUCH_THROTTLE_MS);
        // Holder throttle + file gate + 10 s draw
        // check cadence bounds drawn mtime age <75 s,
        // well under the 150 s emergency floor.
        assertTrue(DrawableFaceTexture
                .DISK_TOUCH_THROTTLE_MS
            + TextureCache.TOUCH_AGE_GATE_MS
            + 10_000L < 75_000L);
        assertTrue(75_000L < TextureDiskCacheEvictor
            .EMERGENCY_FLOOR_MS);
        // Behaviour: a 40 s-old file touches; a 10 s
        // file does not need to.
        File dir = Files.createTempDirectory("ev9118t")
            .toFile();
        long now = System.currentTimeMillis();
        File f = sparse(dir, stem(9) + ".jp2", 10,
            now - 40_000L);
        TextureCache.touchCacheFile(f);
        assertTrue(System.currentTimeMillis()
            - f.lastModified() < 5_000L);
        pin("render/drawable/DrawableFaceTexture.java",
            "noteHud(");
        pin("render/drawable/DrawableFaceTexture.java",
            "noteProtectedClass(");
    }

    @Test public void admissionMatrix() {
        long cap = 768 * MIB;
        // Aged: bucket0/1/selected, 1/drain, >=60 s,
        // estimate < cap+32MiB. Far/unseen never.
        assertFalse(TextureCompressedCache.agedAdmit(
            59_999L, 0, 0, false, cap, cap));
        assertTrue(TextureCompressedCache.agedAdmit(
            60_000L, 0, 0, false, cap, cap));
        assertTrue(TextureCompressedCache.agedAdmit(
            60_000L, 0, 1, false, cap + 31 * MIB, cap));
        assertFalse(TextureCompressedCache.agedAdmit(
            600_000L, 0, 2, false, cap, cap));
        assertFalse(TextureCompressedCache.agedAdmit(
            600_000L, 0, -1, false, cap, cap));
        assertTrue(TextureCompressedCache.agedAdmit(
            60_000L, 0, 2, true, cap, cap));
        assertFalse(TextureCompressedCache.agedAdmit(
            60_000L, 1, 0, false, cap, cap));
        assertFalse(TextureCompressedCache.agedAdmit(
            60_000L, 0, 0, false, cap + 32 * MIB, cap));
        // Pressure bands: far/unseen >=0.85, medium
        // >=0.95, close/bypass always.
        long at86 = (long) (cap * 0.86);
        long at84 = (long) (cap * 0.84);
        long at96 = (long) (cap * 0.96);
        long at94 = (long) (cap * 0.94);
        assertFalse(TextureCompressedCache.admitFetch(
            false, at86, cap, false, 2, true));
        assertFalse(TextureCompressedCache.admitFetch(
            false, at86, cap, false, -1, true));
        assertTrue(TextureCompressedCache.admitFetch(
            false, at84, cap, false, 2, true));
        assertTrue(TextureCompressedCache.admitFetch(
            false, at94, cap, false, 1, true));
        assertFalse(TextureCompressedCache.admitFetch(
            false, at96, cap, false, 1, true));
        assertTrue(TextureCompressedCache.admitFetch(
            false, at96, cap, false, 0, true));
        assertTrue(TextureCompressedCache.admitFetch(
            true, at96, cap, true, 2, true));
        // Bands apply latched too; no pressure, no band.
        assertFalse(TextureCompressedCache.admitFetch(
            true, at96, cap, false, 1, true));
        assertTrue(TextureCompressedCache.admitFetch(
            false, at96, cap, false, 2, false));
        // Latched ceiling rows unchanged.
        assertTrue(TextureCompressedCache.admitFetch(
            true, cap + 31 * MIB, cap, false, 0, false));
        assertFalse(TextureCompressedCache.admitFetch(
            true, cap + 33 * MIB, cap, false, 0, false));
        assertFalse(TextureCompressedCache.admitFetch(
            true, cap, cap, false, 1, false));
        // 9.120 intentional: cap <=16 while >0.90xcap.
        assertEquals(16, TextureCompressedCache
            .effectiveDownloadCap(128, 0, false, false,
                0, (long) (cap * 0.91), cap));
        assertEquals(32, TextureCompressedCache /* 9.119 intentional: ceiling */
            .effectiveDownloadCap(128, 0, false, false,
                0, (long) (cap * 0.90), cap));
        assertEquals(4, TextureCompressedCache
            .effectiveDownloadCap(128, 0, false, false,
                4, cap, cap));
        // Pressure refresh seams.
        assertTrue(TextureCache.pressureRefreshDue(
            cap, cap - 1, 33 * MIB, cap));
        assertFalse(TextureCache.pressureRefreshDue(
            cap, cap - 1, 32 * MIB, cap));
        assertTrue(TextureCache.pressureRefreshDue(
            cap + MIB, (long) (cap * 0.85), MIB, cap));
        assertFalse(TextureCache.pressureRefreshDue(
            cap + MIB, (long) (cap * 0.86), MIB, cap));
        assertFalse(TextureCache.pressureRefreshDue(
            cap - MIB, (long) (cap * 0.80), MIB, cap));
    }

    @Test public void capScaling() {
        long gib = 1024L * MIB;
        assertEquals(768 * MIB, TextureDiskCacheEvictor
            .scaledCapBytes(0L));
        assertEquals(768 * MIB, TextureDiskCacheEvictor
            .scaledCapBytes(4 * gib));
        assertEquals(1024 * MIB, TextureDiskCacheEvictor
            .scaledCapBytes(8 * gib));
        assertEquals(1536 * MIB, TextureDiskCacheEvictor
            .scaledCapBytes(64 * gib));
        // Reserve free-2GiB pulls below the base on a
        // nearly-full volume, floored at 256MiB.
        assertEquals(512 * MIB, TextureDiskCacheEvictor
            .scaledCapBytes(2560 * MIB));
        assertEquals(256 * MIB, TextureDiskCacheEvictor
            .scaledCapBytes(1 * gib));
    }

    @Test public void scanSeams() throws Exception {
        TextureCache.clearDiskEvictHistoryForTest();
        String summary =
            TextureCache.diskEvictHistorySummary();
        assertTrue(summary.contains("capBytes="));
        assertTrue(summary.contains("capFreeBytes="));
        assertTrue(summary.contains("pendingSinceMs="));
        assertTrue(summary.contains("nextWakeMs="));
        assertTrue(summary.contains(
            "suppressionActive="));
        pin("res/textures/TextureCache.java",
            "noteDiskEvictPending()");
        pin("res/textures/TextureCompressedCache.java",
            "agedAdmitNow(d, drainNowMs,");
    }

    /* Object no-op storm seam: identical updates
     * suppress; drift accumulates vs the snapshot;
     * exemption flip / first-add / unbinned /
     * removal (snapshot invalid) / null matrix all
     * take today's path. */
    @Test public void objectNoOpStorm() {
        float[] snap = {10, 10, 10, 12, 12, 12};
        float[] same = {10, 10, 10, 12, 12, 12};
        for (int i = 0; i < 1000; i++) {
            assertTrue(SpatialObjectIndex.objectNoOp(
                true, snap, same, 5, 5, true, true,
                true));
        }
        // Epsilon accumulation: 0.01 steps vs the
        // snapshot cross 0.02 on the third step.
        float[] step1 = {10.008f, 10, 10, 12, 12, 12};
        float[] step2 = {10.016f, 10, 10, 12, 12, 12};
        float[] step3 = {10.024f, 10, 10, 12, 12, 12};
        assertTrue(SpatialObjectIndex.objectNoOp(
            true, snap, step1, 0, 0, true, true, true));
        assertTrue(SpatialObjectIndex.objectNoOp(
            true, snap, step2, 0, 0, true, true, true));
        assertFalse(SpatialObjectIndex.objectNoOp(
            true, snap, step3, 0, 0, true, true, true));
        // Exemption flip.
        assertFalse(SpatialObjectIndex.objectNoOp(
            true, snap, same, 0, 4, true, true, true));
        // First-add / removal (no valid snapshot).
        assertFalse(SpatialObjectIndex.objectNoOp(
            false, snap, same, 0, 0, true, true, true));
        // Different node / unbinned / null matrix.
        assertFalse(SpatialObjectIndex.objectNoOp(
            true, snap, same, 0, 0, false, true, true));
        assertFalse(SpatialObjectIndex.objectNoOp(
            true, snap, same, 0, 0, true, false, true));
        assertFalse(SpatialObjectIndex.objectNoOp(
            true, snap, same, 0, 0, true, true, false));
    }

    private static FrustrumInfo frustum(float x,
            float dist, float mvpDelta) {
        float[] mvp = new float[16];
        mvp[0] = 1.0f + mvpDelta;
        return new FrustrumInfo(x, 0, 0, dist, mvp, 0);
    }

    @Test public void frustumEpsilon() {
        FrustrumInfo walked = frustum(100, 256, 0);
        // Jitter under every epsilon: suppressed.
        assertFalse(SpatialObjectIndex
            .frustumBeyondEpsilon(walked,
                frustum(100.04f, 256, 0.0004f)));
        // Drift accumulates vs last walked: two
        // 0.04 m steps cross 0.05 m.
        assertTrue(SpatialObjectIndex
            .frustumBeyondEpsilon(walked,
                frustum(100.08f, 256, 0)));
        // Turn: MVP delta alone crosses.
        assertTrue(SpatialObjectIndex
            .frustumBeyondEpsilon(walked,
                frustum(100, 256, 0.001f)));
        // Any viewDistance change crosses.
        assertTrue(SpatialObjectIndex
            .frustumBeyondEpsilon(walked,
                frustum(100, 255, 0)));
        // No walk yet: always beyond.
        assertTrue(SpatialObjectIndex
            .frustumBeyondEpsilon(null, walked));
        assertFalse(SpatialObjectIndex
            .frustumBeyondEpsilon(walked, null));
    }

    @Test public void heartbeatAndWiring()
            throws Exception {
        assertFalse(SpatialObjectIndex.heartbeatDue(
            5000, 4500, true, false));
        assertTrue(SpatialObjectIndex.heartbeatDue(
            5500, 4500, true, false));
        assertTrue(SpatialObjectIndex.heartbeatDue(
            5500, 4500, false, true));
        assertFalse(SpatialObjectIndex.heartbeatDue(
            5500, 4500, false, false));
        assertFalse(SpatialObjectIndex.heartbeatDue(
            5500, 0, true, true));
        // Coalesce interval unchanged; forced bypass.
        assertEquals(50L, SpatialObjectIndex
            .REBUILD_MIN_INTERVAL_MS);
        assertTrue(SpatialObjectIndex.rebuildDue(
            1001, 1000, true));
        pin("render/spatial/SpatialObjectIndex.java",
            "objectNoOpSuppressed++");
        pin("render/spatial/SpatialObjectIndex.java",
            "frustumSuppressed++");
        pin("render/spatial/SpatialObjectIndex.java",
            "lastWalkedFrustrum = fi;");
        pin("render/spatial/SpatialObjectIndex.java",
            "walkThrow++");
        pin("render/spatial/SpatialObjectIndex.java",
            "rebuildsHeartbeat++");
        // Watchdog still sets frustrumChanged
        // directly (epsilon bypass).
        pin("render/spatial/SpatialObjectIndex.java",
            "this.frustrumChanged.set(true);\n"
            + "            this.drawListUpdateRequested"
            + ".set(true);");
    }
}
