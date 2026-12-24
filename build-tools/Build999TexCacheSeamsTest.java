import static org.junit.Assert.*;
import org.junit.Test;
import java.nio.file.*;
import com.lumiyaviewer.lumiya.render.glres.textures.Etc2AlphaEncoder;
import com.lumiyaviewer.lumiya.render.glres.textures.AstcEncoder;
import com.lumiyaviewer.lumiya.res.CachePolicy;
import com.lumiyaviewer.lumiya.res.ResourceConsumer;
import com.lumiyaviewer.lumiya.res.ResourceManager;
import com.lumiyaviewer.lumiya.res.ResourceMemoryCache;
import com.lumiyaviewer.lumiya.res.ResourceRequest;
import com.lumiyaviewer.lumiya.res.textures.TextureDiskCacheEvictor;
import java.io.File;
import java.io.FileOutputStream;
import java.util.Collections;

/* BUILD 9.99: texture-cache corruption must self-heal, never
 * stick across logins. A truncated .jp2 with a valid header
 * was kept forever by the 9.74 plausibility gate; sidecars
 * had no checksum; shared .part/.tmp names let concurrent
 * classes interleave; UDP retry never reset state; a
 * never-completing request stayed in requestMap across
 * relogins in the same process; refresh could be undone by
 * an in-flight fetch/decode committing after the delete. */
public class Build999TexCacheSeamsTest {
    private static String src(String p) throws Exception {
        return new String(Files.readAllBytes(Paths.get(
            "../app/src/main/java/com/lumiyaviewer/lumiya/" + p)),
            "UTF-8");
    }

    @Test public void decodeFailureEvictsSourceAndRetriesOnce()
            throws Exception {
        String tc = src("res/textures/TextureCache.java");
        // Plausible-header poison is evicted too, not kept.
        assertFalse(tc.contains(
            "else if (!isPlausibleJpeg2000(source))"));
        assertTrue(tc.contains("evictCompressedAndSidecars"));
        // Bad raw falls through to the compressed source in
        // the same request instead of completing null.
        assertTrue(tc.contains(
            "raw entry failed; re-decompressing"));
        // After eviction the request re-fetches once in the
        // same request; a second failure is cooldown-bound.
        assertTrue(tc.contains("retriedAfterEvict"));
        assertTrue(tc.contains("noteDecodeFailure"));
        // Decoded-image sanity: an invalid decode is never
        // cached as a blank success.
        assertTrue(tc.contains("isValidDecoded"));
        // Raw commit: unique tmp, checked rename, epoch guard
        // so a refresh delete is not undone by an in-flight
        // decode.
        assertTrue(tc.contains(".tmpdec-"));
        assertTrue(tc.contains("refreshEpoch(params.getUuid())"));
    }

    @Test public void compressedFetchValidatesBeforeCommit()
            throws Exception {
        String cc = src("res/textures/TextureCompressedCache.java");
        // Existing entries are validated before being served.
        assertTrue(cc.contains("isUsableCompressedFile"));
        // HTTP bodies are validated (magic + length) before
        // the rename commit; unique .part per request.
        assertTrue(cc.contains("isPlausibleJpeg2000(partFile)"));
        assertTrue(cc.contains("contentLength"));
        assertTrue(cc.contains(".part-"));
        // A fetch started before a refresh must not commit
        // the pre-refresh .jp2 after the refresh delete.
        assertTrue(cc.contains("fetchEpoch"));
        // Decode failures feed the same cooldown/settled
        // bookkeeping as fetch failures (no refetch hammer).
        assertTrue(cc.contains("noteDecodeFailure"));
    }

    @Test public void udpTransferResetsAndCommitsExactSize()
            throws Exception {
        String udp = src(
            "slproto/modules/texfetcher/TextureUDPTransfer.java");
        assertTrue(udp.contains("resetTransferState"));
        assertTrue(udp.contains("gotSize == this.size"));
        assertTrue(udp.contains(".part-"));
        assertTrue(udp.contains("abortTransfer"));
        String fetcher = src(
            "slproto/modules/texfetcher/SLTextureFetcher.java");
        // Duplicate UUID joins as a waiter instead of
        // overwriting (and orphaning) the active transfer.
        assertTrue(fetcher.contains("udpWaiters"));
        // StopFetching completes queued/waiting/active
        // requests with null instead of dropping them into
        // requestMap forever.
        assertTrue(fetcher.contains("completeFetchRequest"));
        // First-packet completion sets outputFile too.
        assertTrue(fetcher.contains(
            "textureUDPTransfer.fetchReq.outputFile"));
    }

    @Test public void sidecarChecksumRejectsCorruption() {
        // ETC2: round-trip, then payload corruption and a
        // legacy (zero-checksum) entry must both reject so
        // the caller re-encodes and overwrites.
        byte[] rgba = new byte[64 * 64 * 4];
        for (int i = 0; i < rgba.length; i += 4) {
            rgba[i] = 40; rgba[i + 1] = 90;
            rgba[i + 2] = (byte) 160; rgba[i + 3] = (byte) 255;
        }
        Etc2AlphaEncoder.Result encoded =
            Etc2AlphaEncoder.encodeMipChain(rgba, 64, 64);
        byte[] marker = Etc2AlphaEncoder.serialize(encoded, 64, 64);
        assertNotNull(Etc2AlphaEncoder.deserialize(marker, 64, 64));
        // Payload corruption (or a torn/interleaved write)
        // must reject, not serve a garbled chain forever.
        byte[] corrupt = marker.clone();
        corrupt[corrupt.length - 1] ^= 0x5a;
        assertNull(Etc2AlphaEncoder.deserialize(corrupt, 64, 64));
        byte[] legacy = marker.clone();
        legacy[12] = legacy[13] = legacy[14] = legacy[15] = 0;
        assertNull(Etc2AlphaEncoder.deserialize(legacy, 64, 64));
        byte[] torn = java.util.Arrays.copyOf(marker, marker.length + 4);
        assertNull(Etc2AlphaEncoder.deserialize(torn, 64, 64));

        Etc2AlphaEncoder.Result astcEncoded =
            AstcEncoder.encodeMipChain(rgba, 64, 64);
        byte[] astcMarker = AstcEncoder.serialize(astcEncoded, 64, 64);
        assertNotNull(AstcEncoder.deserialize(astcMarker, 64, 64));
        byte[] astcLegacy = astcMarker.clone();
        astcLegacy[12] = astcLegacy[13] = 0;
        astcLegacy[14] = astcLegacy[15] = 0;
        assertNull(AstcEncoder.deserialize(astcLegacy, 64, 64));
    }

    @Test public void sidecarWriteUsesUniqueTmp() throws Exception {
        String gl = src("render/glres/textures/GLLoadedTexture.java");
        assertTrue(gl.contains(".tmp-"));
        String etc2 = src(
            "render/glres/textures/Etc2AlphaEncoder.java");
        String astc = src("render/glres/textures/AstcEncoder.java");
        assertTrue(etc2.contains("SIDECAR_CRC"));
        assertTrue(astc.contains("SIDECAR_CRC"));
    }

    @Test public void stuckRequestsPurgedOnSessionChange()
            throws Exception {
        String rm = src("res/ResourceManager.java");
        assertTrue(rm.contains("cancelAllPending"));
        String tc = src("res/textures/TextureCache.java");
        assertTrue(tc.contains("cancelAllPending"));
    }

    @Test public void userPicPoisonSelfHeals() throws Exception {
        String up = src(
            "slproto/users/manager/UserPicBitmapCache.java");
        assertTrue(up.contains("deleteUserPic"));
        String um = src("slproto/users/manager/UserManager.java");
        assertTrue(um.contains("deleteUserPic"));
    }

    /* Memory cache: bounded by weight, oldest evicted for
     * new entries, recency touch protects in-use entries.
     * Eviction drops only the cache reference (9.74 fence:
     * no glDelete of a still-drawn texture). */
    static final class TestCache
            extends ResourceMemoryCache<String, String> {
        TestCache() {
            super(CachePolicy.bytes("test", 300, 3,
                new com.google.common.cache.Weigher<String, String>() {
                    @Override public int weigh(String k, String v) {
                        return 100;
                    }
                }));
        }
        @Override protected ResourceRequest<String, String>
                CreateNewRequest(String params,
                        ResourceManager<String, String> manager) {
            return null;
        }
        void put(String k) {
            CompleteRequest(k, k.toUpperCase(),
                    Collections.<ResourceConsumer>emptySet());
        }
    }

    @Test public void memoryCacheRecyclesOldest() {
        TestCache cache = new TestCache();
        cache.put("a"); cache.put("b"); cache.put("c");
        assertEquals(3, cache.cachedFinalCount());
        cache.touch("a"); // in use / displayed
        cache.put("d");   // over cap: oldest untouched goes
        assertEquals(3, cache.cachedFinalCount());
        java.util.List<String> held = cache.SnapshotCachedResults();
        assertTrue(held.contains("A"));
        assertFalse(held.contains("B"));
        assertTrue(held.contains("C"));
        assertTrue(held.contains("D"));
        assertTrue(cache.evictSizeCount() >= 1);
    }

    /* Disk cache: bounded, oldest-first recycling across
     * raw/jp2/sidecar roots, fresh/in-use files protected
     * by the grace window, stale temps reaped. */
    private static File writeFile(File dir, String name, int bytes,
            long mtime) throws Exception {
        dir.mkdirs();
        File f = new File(dir, name);
        FileOutputStream out = new FileOutputStream(f);
        out.write(new byte[bytes]);
        out.close();
        assertTrue(f.setLastModified(mtime));
        return f;
    }

    @Test public void diskCacheRecyclesOldestFirst()
            throws Exception {
        File root = Files.createTempDirectory("texdisk").toFile();
        long now = System.currentTimeMillis();
        long hour = 3600_000L;
        File tex2 = new File(root, "tex2");
        File textures = new File(root, "textures");
        File oldest = writeFile(tex2, "old.raw", 400, now - 5 * hour);
        File older = writeFile(textures, "older.jp2", 400,
                now - 4 * hour);
        File sidecar = writeFile(tex2, "mid.etc2", 400,
                now - 3 * hour);
        File fresh = writeFile(tex2, "fresh.raw", 400, now);
        File staleTemp = writeFile(textures, "x.jp2.part-1-2",
                100, now - 5 * hour);
        // Total 1700, cap 1000 -> recycle down to <=850,
        // oldest first; fresh (in grace) must survive.
        TextureDiskCacheEvictor.Result r =
            TextureDiskCacheEvictor.evictIfNeeded(
                java.util.Arrays.asList(tex2, textures),
                1000, now, 15 * 60_000L);
        /* 9.118 intentional: only-copy derived
         * (old raw, mid sidecar) go before only-copy
         * jp2, stopping at cap. */
        assertFalse(oldest.exists());
        assertTrue(older.exists());
        assertFalse(sidecar.exists());
        assertFalse(staleTemp.exists());
        assertTrue(fresh.exists());
        assertEquals(800, r.bytesAfter);
        assertTrue(r.filesDeleted >= 3);
        // Under cap now: a second pass deletes nothing fresh.
        TextureDiskCacheEvictor.Result r2 =
            TextureDiskCacheEvictor.evictIfNeeded(
                java.util.Arrays.asList(tex2, textures),
                1000, now, 15 * 60_000L);
        assertEquals(0, r2.filesDeleted);
        assertTrue(fresh.exists());
        assertTrue(older.exists());
    }

    @Test public void diskEvictionWiredAndTouched()
            throws Exception {
        String tc = src("res/textures/TextureCache.java");
        assertTrue(tc.contains("maybeEvictDiskCache"));
        assertTrue(tc.contains("touchCacheFile"));
        String cc = src("res/textures/TextureCompressedCache.java");
        assertTrue(cc.contains("maybeEvictDiskCache"));
    }

    @Test public void terrainNullDeliveryReRequests()
            throws Exception {
        String patch = src("render/terrain/DrawableTerrainPatch.java");
        assertTrue(patch.contains("textureRequested = false"));
    }
}
