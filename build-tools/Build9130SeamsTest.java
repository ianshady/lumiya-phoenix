import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;
import com.lumiyaviewer.lumiya.GlobalOptions;
import com.lumiyaviewer.lumiya.res.textures.TextureCache;
import com.lumiyaviewer.lumiya.res.textures.TextureCompressedCache;
import com.lumiyaviewer.lumiya.res.textures.TextureDiskCacheEvictor;
import com.lumiyaviewer.lumiya.res.textures.TexturePriorityHints;
import java.io.File;
import java.io.RandomAccessFile;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.UUID;

/* BUILD 9.130 seams: cache churn guard. ElvenMyst
 * 9.129-dev scans: estimate ~1.69->1.79 GB vs 1.61 GB
 * scaled cap / 1.37 GB target, emergency latched,
 * pressure active, download squeezed to 8, session
 * eviction 2865 files / ~717 MB, refetch-after-evict
 * 708 (was 0-7), decode pending 1142 oldest ~95 s.
 * Convicted loop: inflow at 8 outran decode+eviction,
 * estimate sat past the cap+128 MiB protected ceiling,
 * pass 3 deleted oldest live/queued bundles, refetch
 * refilled. Plus: 60 s hint TTL stripped protection
 * from in-scene textures, hint map clear-on-overflow
 * wiped all protection at 8193 notes, pending
 * fetch/decode stems had no eviction exemption, and
 * non-evictor deletions / raw rename-overs inflated
 * the estimate. Rig only; device verdict pending. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, manifest = Config.NONE)
public class Build9130SeamsTest {
    private static final long MIB = 1024L * 1024L;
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

    /* Pending (exempt) + protected survive pass 3 at
     * the guard ceiling; the same scene at the 9.129
     * ceiling deletes the protected bundle. */
    @Test public void exemptAndGuardCeiling()
            throws Exception {
        long now = System.currentTimeMillis();
        long fresh = now - 200_000L; // pass-3 pool
        for (int variant = 0; variant < 2; variant++) {
            File dir = Files.createTempDirectory(
                "ev9130a" + variant).toFile();
            File exempt = sparse(dir, stem(1) + ".jp2",
                600, fresh);
            File prot = sparse(dir, stem(2) + ".jp2",
                600, fresh + 1000);
            File plain = sparse(dir, stem(3) + ".jp2",
                600, fresh + 2000);
            long extra = variant == 0
                ? TextureDiskCacheEvictor
                    .GUARD_PROTECTED_CEILING_EXTRA_BYTES
                : 100L;
            TextureDiskCacheEvictor.Result r =
                TextureDiskCacheEvictor.evictIfNeeded(
                    Arrays.asList(dir), 1000L, now,
                    900_000L, true,
                    new HashSet<>(Arrays.asList(stem(2))),
                    Collections.<String>emptySet(),
                    new HashSet<>(Arrays.asList(stem(1))),
                    extra);
            assertTrue("exempt never deletes",
                exempt.exists());
            assertFalse("unprotected deletes to floor",
                plain.exists());
            if (variant == 0) {
                assertTrue("guard ceiling protects",
                    prot.exists());
                assertEquals(1200L, r.bytesAfter);
                assertEquals(0, r.protectedDeleted);
            } else {
                assertFalse("9.129 ceiling deletes "
                    + "protected", prot.exists());
                assertEquals(600L, r.bytesAfter);
            }
        }
        assertEquals(256L * MIB, TextureDiskCacheEvictor
            .GUARD_PROTECTED_CEILING_EXTRA_BYTES);
        assertEquals(128L * MIB, TextureDiskCacheEvictor
            .PROTECTED_CEILING_EXTRA_BYTES);
    }

    /* Exempt also holds in pass 1 (grace-eligible),
     * even when the cache stays over cap. */
    @Test public void exemptPass1() throws Exception {
        long now = System.currentTimeMillis();
        long old = now - 3_600_000L;
        File dir = Files.createTempDirectory("ev9130b")
            .toFile();
        File exempt = sparse(dir, stem(1) + ".jp2",
            900, old);
        File plain = sparse(dir, stem(2) + ".jp2",
            900, old + 1000);
        TextureDiskCacheEvictor.Result r =
            TextureDiskCacheEvictor.evictIfNeeded(
                Arrays.asList(dir), 1000L, now,
                900_000L, true,
                Collections.<String>emptySet(),
                Collections.<String>emptySet(),
                new HashSet<>(Arrays.asList(stem(1))),
                TextureDiskCacheEvictor
                    .GUARD_PROTECTED_CEILING_EXTRA_BYTES);
        assertTrue(exempt.exists());
        assertFalse(plain.exists());
        assertEquals(900L, r.bytesAfter);
    }

    /* Hint flood prunes instead of clearing: selected
     * survives 9000 far notes; map stays bounded. */
    @Test public void hintPruneNotClear() {
        TexturePriorityHints.clearForTest();
        UUID selected = UUID.randomUUID();
        TexturePriorityHints.noteSelected(selected);
        for (int i = 0; i < 9000; i++) {
            TexturePriorityHints.noteVisible(
                UUID.randomUUID(), 100.0f);
        }
        assertTrue("selected survives flood",
            TexturePriorityHints.isSelected(selected));
        assertTrue("bounded: "
            + TexturePriorityHints.hintCountForTest(),
            TexturePriorityHints.hintCountForTest()
                <= 8192);
        TexturePriorityHints.clearForTest();
    }

    /* Recently-seen protection: 5 min stamp, guard
     * OFF removes it from protectedStems (exact
     * 9.129 protection set). */
    @Test public void recentSeenProtection() {
        TexturePriorityHints.clearForTest();
        UUID id = UUID.randomUUID();
        TexturePriorityHints.noteVisible(id, 30.0f);
        String stem = id.toString().toLowerCase(
            java.util.Locale.US);
        assertTrue(TexturePriorityHints.protectedStems()
            .contains(stem));
        assertEquals(300_000L,
            TexturePriorityHints.RECENT_SEEN_TTL_MS);
        GlobalOptions opts = GlobalOptions.INSTANCE
            .getInstance();
        boolean prev = opts.cacheChurnGuardEnabled;
        try {
            opts.cacheChurnGuardEnabled = false;
            assertFalse(TexturePriorityHints
                .churnGuardEnabled());
            /* Live hint still protects (9.129), so
             * expire-by-construction is pinned in
             * source; here assert the guard read. */
        } finally {
            opts.cacheChurnGuardEnabled = prev;
        }
        assertTrue(opts.cacheChurnGuardEnabled);
        TexturePriorityHints.clearForTest();
    }

    /* Download brake matrix; guard OFF is exact
     * 9.129 (8 in the scanned state). */
    @Test public void downloadBrake() {
        long cap = 1536L * MIB;
        // Scanned state: latched+pressure, depth 200,
        // estimate cap+~180 MiB.
        assertEquals(8, TextureCompressedCache
            .effectiveDownloadCap(128, 200, true, true,
                0, cap + 180 * MIB, cap, false));
        assertEquals(2, TextureCompressedCache
            .effectiveDownloadCap(128, 200, true, true,
                0, cap + 180 * MIB, cap, true));
        // cap+100 MiB, deep backlog: 4.
        assertEquals(4, TextureCompressedCache
            .effectiveDownloadCap(128, 200, true, true,
                0, cap + 100 * MIB, cap, true));
        // Just over cap, very deep backlog: 4;
        // shallower backlog keeps 8.
        assertEquals(4, TextureCompressedCache
            .effectiveDownloadCap(128, 300, true, true,
                0, cap + 10 * MIB, cap, true));
        assertEquals(8, TextureCompressedCache
            .effectiveDownloadCap(128, 100, true, true,
                0, cap + 10 * MIB, cap, true));
        // Under cap: guard does not brake beyond the
        // existing decode-depth squeeze.
        assertEquals(8, TextureCompressedCache
            .effectiveDownloadCap(128, 200, false,
                false, 0, cap - 100 * MIB, cap, true));
        // Never zero (9.120 stall floor).
        assertTrue(TextureCompressedCache
            .effectiveDownloadCap(128, 5000, true, true,
                4, cap + 900 * MIB, cap, true) >= 1);
        // Lower user cap still wins.
        assertEquals(1, TextureCompressedCache
            .effectiveDownloadCap(1, 200, true, true,
                0, cap + 180 * MIB, cap, true));
    }

    /* Estimate accounting seams. */
    @Test public void accounting() {
        assertTrue(TextureCache.deleteNetsEstimate(
            "refresh"));
        assertTrue(TextureCache.deleteNetsEstimate(
            "decode-fail-evict"));
        assertTrue(TextureCache.deleteNetsEstimate(
            "unusable-compressed"));
        assertTrue(TextureCache.deleteNetsEstimate(
            "raw-invalid"));
        assertTrue(TextureCache.deleteNetsEstimate(
            "sidecar"));
        assertFalse(TextureCache.deleteNetsEstimate(
            "part-reject-io"));
        assertFalse(TextureCache.deleteNetsEstimate(
            "other"));
        assertFalse(TextureCache.deleteNetsEstimate(
            null));
        // Raw rename-over: net under guard, full
        // length on the exact 9.129 path.
        assertEquals(100L, TextureCache.derivedNetBytes(
            true, 1000L, 900L, true));
        assertEquals(0L, TextureCache.derivedNetBytes(
            true, 800L, 900L, true));
        assertEquals(1000L, TextureCache
            .derivedNetBytes(true, 1000L, 900L, false));
        assertEquals(0L, TextureCache.derivedNetBytes(
            false, 1000L, 0L, true));
    }

    /* Wiring pins + fences. */
    @Test public void wiring() throws Exception {
        String go = src("GlobalOptions.java");
        pin(go, "cacheChurnGuardEnabled = true");
        pin(go, "\"gl_cache_churn_guard\", true");
        String xml = new String(Files.readAllBytes(
            Paths.get("../app/src/main/res/xml/"
                + "preferences_3d_perf.xml")), "UTF-8");
        pin(xml, "gl_cache_churn_guard");
        pin(xml, "Cache churn guard");
        String tc = src("res/textures/TextureCache.java");
        pin(tc, "pendingStems(nowMs)");
        pin(tc, "GUARD_PROTECTED_CEILING_EXTRA_BYTES");
        pin(tc, "pendingProtected=");
        pin(tc, "churnGuard=");
        String hints = src(
            "res/textures/TexturePriorityHints.java");
        pin(hints, "pruneExpiring(hints, nowMs");
        pin(hints, "noteRecentSeen(uuid, now)");
        String cc = src(
            "res/textures/TextureCompressedCache.java");
        pin(cc, "TextureCache.churnGuardEnabled()");
        String rm = src("res/ResourceManager.java");
        pin(rm, "pendingParams(long maxAgeMs");
        // Far-object impostors stay deleted.
        for (String body : new String[]{go, tc, hints,
                cc, rm}) {
            assertFalse(body.contains("farObject"));
            assertFalse(body.contains("FarObject"));
        }
        // Thermal standalone default OFF untouched.
        pin(xml, "gl_thermal_floor");
    }
}
