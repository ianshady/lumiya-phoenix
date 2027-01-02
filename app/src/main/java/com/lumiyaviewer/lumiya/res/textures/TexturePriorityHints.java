package com.lumiyaviewer.lumiya.res.textures;

import com.lumiyaviewer.lumiya.GlobalOptions;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectInfo;
import com.lumiyaviewer.lumiya.slproto.prims.FaceMaterial;
import com.lumiyaviewer.lumiya.slproto.prims.PrimDrawParams;
import com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntry;
import com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntryFace;
import com.lumiyaviewer.lumiya.utils.LinkedTreeNode;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * BUILD 9.106: texture fetch priority wiring (Firestorm
 * A4 subset). Priority was class-only: visibleRangeCategory
 * was never set, UpdatePriority had no callers, and the
 * HTTP queue had three buckets, so the grey face being
 * stared at competed equally with hundreds of off-screen
 * prims. Holders now note view distance at bind/request
 * time (close/medium/far buckets), selection boosts the
 * picked linkset's textures, and both the HTTP queue
 * priority and the UDP fetch category read the hint.
 * Discard-level/Range progressive fetch is deferred
 * (cache-format change, own round).
 *
 * Hints expire after 60 s without a re-note; the map is
 * clear-on-overflow bounded. Selected boosts expire on
 * the same clock (re-selection re-notes).
 */
public final class TexturePriorityHints {
    private TexturePriorityHints() {
    }

    private static final long HINT_TTL_MS = 60_000L;
    private static final int CAP = 8192;
    /* packed: bucket (0 close,1 medium,2 far) in low
     * bits, selected flag bit 3, HUD flag bit 4
     * (BUILD 9.118), expiry ms above bit 5. */
    private static final ConcurrentHashMap<UUID, Long> hints =
            new ConcurrentHashMap<>();

    private static long pack(int bucket, boolean selected,
            long nowMs) {
        return pack(bucket, selected, false, nowMs);
    }
    private static long pack(int bucket, boolean selected,
            boolean hud, long nowMs) {
        return ((nowMs + HINT_TTL_MS) << 5)
                | (hud ? 16L : 0L)
                | (selected ? 8L : 0L) | (bucket & 7L);
    }
    private static boolean live(long v, long nowMs) {
        return (v >>> 5) > nowMs;
    }

    /* BUILD 9.130 cache churn guard (see
     * GlobalOptions.cacheChurnGuardEnabled). */
    public static boolean churnGuardEnabled() {
        try {
            return GlobalOptions.INSTANCE.getInstance()
                    .cacheChurnGuardEnabled;
        } catch (Throwable t) {
            return true;
        }
    }

    /* BUILD 9.132 cache refetch guard switch (live,
     * gl_cache_refetch_guard, default ON). */
    public static boolean refetchGuardEnabled() {
        try {
            return GlobalOptions.INSTANCE.getInstance()
                    .cacheRefetchGuardEnabled;
        } catch (Throwable t) {
            return true;
        }
    }

    /* BUILD 9.130: recently-seen protection registry.
     * Priority hints expire after 60 s, so a texture
     * drawn, then occluded / behind camera / on an
     * impostor-tier avatar for a minute, lost all
     * eviction protection while still in the scene's
     * working set -- pass 3 deleted it and the next
     * camera turn or avatar promotion refetched it
     * (ElvenMyst 9.129-dev: refetch-after-evict 708).
     * Guard ON: every visible/HUD/selected note also
     * stamps protection for RECENT_SEEN_TTL_MS;
     * protectedStems() includes unexpired stamps.
     * Priority/bucket reads are unchanged (60 s). */
    public static final long RECENT_SEEN_TTL_MS =
            5L * 60L * 1000L;
    /* BUILD 9.132: under the refetch guard the
     * recently-seen stamp lasts 15 min. At 5 min a
     * texture occluded / behind camera / on an
     * impostor-tier avatar / beyond the Adaptive-
     * floored draw distance lost protection while
     * still in the scene working set, and its only
     * copy was evicted (Dacham refetch 1813).
     * Protected stems stay deletable in pass 3
     * above cap+256 MiB, so the cap is still
     * enforceable; the map stays prune-bounded. */
    public static final long RECENT_SEEN_TTL_GUARD_MS =
            15L * 60L * 1000L;
    public static long recentSeenTtlMs(boolean guard) {
        return guard ? RECENT_SEEN_TTL_GUARD_MS
                : RECENT_SEEN_TTL_MS;
    }
    private static final ConcurrentHashMap<UUID, Long>
            recentSeen = new ConcurrentHashMap<>();

    private static void noteRecentSeen(UUID uuid,
            long nowMs) {
        boolean guard = refetchGuardEnabled();
        /* BUILD 9.200 emergency floor: stamp even
         * with guards off, so the working set stays
         * protected through an emergency (5 min
         * TTL; the 15 min stamp stays
         * refetch-guard only). */
        /* Stamped always (bounded, prune-bounded
         * below) so the registry already holds the
         * working set when the latch engages;
         * honoured only under a guard or the
         * emergency floor (protectedStems). */
        if (!churnGuardEnabled() && !guard) {
            Perf9200.recentSeenStamped9200++;
        }
        if (recentSeen.size() > CAP * 2) {
            pruneExpiring(recentSeen, nowMs, CAP);
        }
        recentSeen.put(uuid,
                nowMs + recentSeenTtlMs(guard));
    }

    /* BUILD 9.130: prune, never clear. The old
     * clear-on-overflow wiped EVERY live hint --
     * selected and HUD included -- the moment a busy
     * scene noted its 8193rd texture, leaving the
     * whole on-screen working set eviction-eligible
     * in one pass. Guard ON: drop expired entries
     * first, then earliest-expiry entries down to
     * the target; selected/HUD hints (packed flag
     * bits) are dropped last. Values are expiry ms
     * (protectedClass/recentSeen) or packed hints
     * (expiry above bit 5); packed=true decodes. */
    static void pruneExpiring(
            ConcurrentHashMap<UUID, Long> map,
            long nowMs, int target) {
        pruneExpiring(map, nowMs, target, false);
    }
    static void pruneExpiring(
            ConcurrentHashMap<UUID, Long> map,
            long nowMs, int target, boolean packed) {
        java.util.List<java.util.Map.Entry<UUID, Long>>
                entries = new java.util.ArrayList<>(
                        map.entrySet());
        java.util.Collections.sort(entries,
                new java.util.Comparator<
                        java.util.Map.Entry<UUID, Long>>() {
            @Override public int compare(
                    java.util.Map.Entry<UUID, Long> a,
                    java.util.Map.Entry<UUID, Long> b) {
                long ea = packed ? (a.getValue() >>> 5)
                        : a.getValue();
                long eb = packed ? (b.getValue() >>> 5)
                        : b.getValue();
                boolean pa = packed
                        && (a.getValue() & 24L) != 0;
                boolean pb = packed
                        && (b.getValue() & 24L) != 0;
                if (pa != pb) return pa ? 1 : -1;
                return ea < eb ? -1 : (ea == eb ? 0 : 1);
            }
        });
        int excess = map.size() - target;
        for (java.util.Map.Entry<UUID, Long> e : entries) {
            long expiry = packed ? (e.getValue() >>> 5)
                    : e.getValue();
            if (expiry <= nowMs || excess > 0) {
                if (map.remove(e.getKey(),
                        e.getValue())) {
                    excess--;
                }
            }
        }
    }
    private static void boundHints(long nowMs) {
        if (hints.size() <= CAP) return;
        /* BUILD 9.200: prune, never clear, while
         * emergency-latched -- a clear wipes the whole
         * on-screen working set's protection at once. */
        if (churnGuardEnabled()
                || TextureCache.emergencyLatched) {
            if (!churnGuardEnabled()) {
                Perf9200.registryPruned9200++;
            }
            pruneExpiring(hints, nowMs, CAP * 3 / 4,
                    true);
        } else {
            hints.clear();
        }
    }

    public static int bucketForDistance(float distMeters) {
        if (distMeters < 16.0f) return 0;
        if (distMeters < 48.0f) return 1;
        return 2;
    }

    public static void noteVisible(UUID uuid, float distMeters) {
        if (uuid == null) return;
        long now = System.currentTimeMillis();
        Long old = hints.get(uuid);
        boolean live = old != null && live(old, now);
        boolean selected = live && (old & 8L) != 0;
        boolean hud = live && (old & 16L) != 0;
        /* BUILD 9.110: keep the CLOSEST live bucket.
         * Last-writer-wins let any far prim sharing the
         * texture downgrade a near/worn face (Yoshidino
         * tail base colour noted bucket 2/far while the
         * avatar stood metres away, selected=true), and
         * a far re-note refreshed that far bucket's TTL
         * indefinitely. The best observed distance is
         * the demand that matters; walking away decays
         * by the 60 s expiry, not by downgrade. */
        int bucket = bucketForDistance(distMeters);
        if (live) {
            bucket = Math.min(bucket, (int) (old & 7L));
        }
        boundHints(now);
        hints.put(uuid, pack(bucket, selected, hud, now));
        noteRecentSeen(uuid, now);
    }

    /* BUILD 9.118: HUD textures are on screen by
     * construction; the flag keeps them in the
     * protected set even if a world-space note for
     * the same UUID carries a far bucket. Bucket 0
     * (close) for fetch/decode priority. */
    public static void noteHud(UUID uuid) {
        if (uuid == null) return;
        long now = System.currentTimeMillis();
        Long old = hints.get(uuid);
        boolean selected = old != null && live(old, now)
                && (old & 8L) != 0;
        boundHints(now);
        hints.put(uuid, pack(0, selected, true, now));
        noteRecentSeen(uuid, now);
    }
    public static boolean isHud(UUID uuid) {
        if (uuid == null) return false;
        Long v = hints.get(uuid);
        return v != null && (v & 16L) != 0
                && live(v, System.currentTimeMillis());
    }

    public static void noteSelected(UUID uuid) {
        if (uuid == null) return;
        long now = System.currentTimeMillis();
        /* BUILD 9.110: selection is close by
         * construction; do not preserve a stale far
         * bucket under the selected flag (the scan
         * read bucket=2 selected=true for the tail). */
        Long old = hints.get(uuid);
        boolean hud = old != null && live(old, now)
                && (old & 16L) != 0;
        boundHints(now);
        hints.put(uuid, pack(0, true, hud, now));
        noteRecentSeen(uuid, now);
    }

    /** -1 = no live hint (invisible/unknown), else 0/1/2. */
    public static int bucketFor(UUID uuid) {
        if (uuid == null) return -1;
        Long v = hints.get(uuid);
        if (v == null || !live(v,
                System.currentTimeMillis())) {
            return -1;
        }
        return (int) (v & 7L);
    }

    public static boolean isSelected(UUID uuid) {
        if (uuid == null) return false;
        Long v = hints.get(uuid);
        return v != null && (v & 8L) != 0
                && live(v, System.currentTimeMillis());
    }

    /* BUILD 9.206: the only textures admitted while
     * the 9.205 memory decode pause is engaged are
     * ones already flagged HUD (noteHud, bucket 0,
     * re-noted every 2 s while drawn/waiting) or
     * selected (noteSelectedObject). Own-avatar worn
     * textures are NOT in this set: they noteVisible
     * at close range / Baked class, with no HUD or
     * selected flag, and this round does not widen
     * the rule to them. Bucket 0 alone does not
     * qualify -- every close world texture is
     * bucket 0. */
    public static boolean pausedAdmission9206(
            boolean hud, boolean selected) {
        return hud || selected;
    }
    public static boolean pausedAdmission9206(UUID uuid) {
        return pausedAdmission9206(isHud(uuid),
                isSelected(uuid));
    }

    /** HTTP-queue priority for a Prim texture (lower =
     *  sooner; Sculpt 0 and Baked 1 keep their places in
     *  TextureCompressedCache, selected prims join 1). */
    public static int primPriority(UUID uuid) {
        if (isSelected(uuid)) return 1;
        switch (bucketFor(uuid)) {
            case 0: return 2;
            case 1: return 3;
            case 2: return 4;
            default: return 5;
        }
    }

    /** Boost every texture of the picked linkset (diffuse
     *  + material maps), capped so a huge linkset cannot
     *  flood the hint map. */
    public static void noteSelectedObject(SLObjectInfo root) {
        if (root == null) return;
        int[] budget = {256};
        noteSelectedPrim(root, budget);
        try {
            for (SLObjectInfo child : root.getTreeNode()) {
                if (budget[0] <= 0) break;
                noteSelectedPrim(child, budget);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void noteSelectedPrim(SLObjectInfo obj,
            int[] budget) {
        try {
            PrimDrawParams params = obj.getPrimDrawParams();
            if (params == null) return;
            SLTextureEntry textures = params.getTextures();
            if (textures != null) {
                SLTextureEntryFace def =
                        textures.getDefaultTexture();
                for (int f = 0; f < SLTextureEntry.MAX_FACES
                        && budget[0] > 0; f++) {
                    SLTextureEntryFace face = textures.GetFace(f);
                    if (face == null) continue;
                    UUID id = face.getTextureID(def);
                    if (id != null) {
                        noteSelected(id);
                        budget[0]--;
                    }
                }
            }
            FaceMaterial[] mats = params.getFaceMaterials();
            if (mats != null) {
                for (FaceMaterial m : mats) {
                    if (m == null || budget[0] <= 0) continue;
                    UUID[] maps = {m.specularTexture,
                            m.normalTexture, m.emissiveTexture,
                            m.metallicRoughnessTexture};
                    for (UUID id : maps) {
                        if (id != null && budget[0] > 0) {
                            noteSelected(id);
                            budget[0]--;
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
    }

    /** BUILD 9.107 F1: decode-side priority (lower =
     *  sooner). Sculpt 1 / Baked 2 keep their places in
     *  TextureCache.getPriority; Prim selected/close/
     *  medium/far/unseen = 3/4/5/6/7. Read live at gate
     *  poll time, so walking up to a grey face (holders
     *  re-note every 2 s) raises its decode standing --
     *  9.106 hints stopped at the fetch queue while the
     *  backlog sat in the gate/decompressor. */
    public static int decodePriority(UUID uuid) {
        if (isSelected(uuid)) return 3;
        switch (bucketFor(uuid)) {
            case 0: return 4;
            case 1: return 5;
            case 2: return 6;
            default: return 7;
        }
    }

    public static boolean hasLiveHint(UUID uuid) {
        return bucketFor(uuid) >= 0 || isSelected(uuid);
    }

    /** BUILD 9.107 F3 stale-demand expiry (Firestorm
     *  zero-priority analogue): a Prim request with no
     *  live hint (not re-noted for 60 s), not selected,
     *  no intermediate already delivered, and older than
     *  the bound is cancelled at gate poll instead of
     *  competing at full standing with the face being
     *  looked at. Holders re-request if drawn again.
     *  HUD/worn re-note while drawn, so they are exempt
     *  in practice; Sculpt/Baked never reach this (Prim
     *  gate only / class check at call site). */
    public static final long STALE_DEMAND_MS = 180_000L;
    public static boolean staleDemand(boolean hasLiveHint,
            boolean selected, long requestAgeMs,
            boolean intermediateDelivered) {
        return !hasLiveHint && !selected
                && !intermediateDelivered
                && requestAgeMs > STALE_DEMAND_MS;
    }
    public static boolean staleDemandFor(UUID uuid,
            long requestAgeMs, boolean intermediateDelivered) {
        return staleDemand(hasLiveHint(uuid),
                isSelected(uuid), requestAgeMs,
                intermediateDelivered);
    }

    /* BUILD 9.113 (cache desk D): protected stems for
     * eviction tiering. Selected/close come from live
     * hints (drawn textures now re-note, see
     * DrawableFaceTexture); baked/sculpt jp2 stems are
     * class-free by filename, so they register here
     * at fetch admit / decode with the same 60 s TTL
     * shape. Protection is best-effort if a map
     * clear-on-overflow fires (8192); sizing is a
     * follow-up, not this round. */
    private static final ConcurrentHashMap<UUID, Long>
            protectedClass = new ConcurrentHashMap<>();

    public static void noteProtectedClass(UUID uuid) {
        if (uuid == null) return;
        if (protectedClass.size() > CAP) {
            /* BUILD 9.200 emergency floor: prune. */
            if (churnGuardEnabled()
                    || TextureCache.emergencyLatched) {
                if (!churnGuardEnabled()) {
                    Perf9200.registryPruned9200++;
                }
                pruneExpiring(protectedClass,
                        System.currentTimeMillis(),
                        CAP * 3 / 4);
            } else {
                protectedClass.clear();
            }
        }
        protectedClass.put(uuid,
                System.currentTimeMillis() + HINT_TTL_MS);
    }

    /** BUILD 9.118: lowercase UUID stems with ANY live
     * hint (buckets 0/1/2, selected, HUD -- drawn
     * material maps ride the same DrawableFaceTexture
     * note path as diffuse) or a live baked/sculpt
     * registration. Was selected/close only, so a
     * drawn medium/far bundle was eviction-eligible
     * while on screen. */
    public static java.util.Set<String> protectedStems() {
        long now = System.currentTimeMillis();
        java.util.Set<String> out =
                new java.util.HashSet<>();
        for (java.util.Map.Entry<UUID, Long> e
                : hints.entrySet()) {
            if (live(e.getValue(), now)) {
                out.add(e.getKey().toString()
                        .toLowerCase(java.util.Locale.US));
            }
        }
        for (java.util.Map.Entry<UUID, Long> e
                : protectedClass.entrySet()) {
            if (e.getValue() > now) {
                out.add(e.getKey().toString()
                        .toLowerCase(java.util.Locale.US));
            }
        }
        /* BUILD 9.130: recently-seen stems (5 min)
         * stay protected under the churn guard.
         * BUILD 9.132: 15 min under the refetch
         * guard, which also keeps the registry live
         * if the churn guard alone is off. */
        /* BUILD 9.200: honoured while latched too. */
        if (churnGuardEnabled()
                || refetchGuardEnabled()
                || TextureCache.emergencyLatched) {
            for (java.util.Map.Entry<UUID, Long> e
                    : recentSeen.entrySet()) {
                if (e.getValue() > now) {
                    out.add(e.getKey().toString()
                            .toLowerCase(
                                    java.util.Locale.US));
                }
            }
        }
        return out;
    }

    /** BUILD 9.118: selected subset of protectedStems,
     * exempt even above the evictor's pass-3 hard
     * ceiling. */
    public static java.util.Set<String> selectedStems() {
        long now = System.currentTimeMillis();
        java.util.Set<String> out =
                new java.util.HashSet<>();
        for (java.util.Map.Entry<UUID, Long> e
                : hints.entrySet()) {
            long v = e.getValue();
            if (live(v, now) && (v & 8L) != 0) {
                out.add(e.getKey().toString()
                        .toLowerCase(java.util.Locale.US));
            }
        }
        return out;
    }

    public static void clearForTest() {
        hints.clear();
        protectedClass.clear();
        recentSeen.clear();
    }
    public static int recentSeenCount() {
        return recentSeen.size();
    }
    /* BUILD 9.130 rig seams. */
    public static int hintCountForTest() {
        return hints.size();
    }
    public static int recentSeenCountForTest() {
        return recentSeen.size();
    }
}
