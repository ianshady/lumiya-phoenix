package com.lumiyaviewer.lumiya.slproto.modules.rlv;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/* BUILD 9.202: remaining Firestorm RLV parity
 * state that does not fit the restriction map:
 * script-set distance/camera modifiers (per
 * issuer, Firestorm comparator semantics),
 * #RLV folder locks, overlay/sphere effects,
 * camera force state, standtp source, and the
 * strict-exception (@permissive) bookkeeping.
 * Everything here is cleared when RLV is
 * toggled off, and per-issuer state is dropped
 * when that issuer's restrictions are cleared,
 * matching Firestorm (restrictions do not
 * survive a toggle; objects re-send). */
public final class Rlv9202 {
    private Rlv9202() {
    }

    /* ---- modifiers ---- */
    /* key -> issuer -> value */
    private static final Map<String, Map<UUID, Float>>
            modifiers = new HashMap<>();
    /* vector modifiers (eye/focus offset) */
    private static final Map<String, Map<UUID, float[]>>
            vecModifiers = new HashMap<>();

    public static synchronized void setModifier(
            String key, UUID issuer, float value) {
        Map<UUID, Float> m = modifiers.get(key);
        if (m == null) {
            m = new HashMap<>();
            modifiers.put(key, m);
        }
        m.put(issuer, value);
    }

    public static synchronized void removeModifier(
            String key, UUID issuer) {
        Map<UUID, Float> m = modifiers.get(key);
        if (m != null) {
            m.remove(issuer);
            if (m.isEmpty()) {
                modifiers.remove(key);
            }
        }
    }

    public static synchronized boolean hasModifier(
            String key) {
        Map<UUID, Float> m = modifiers.get(key);
        return m != null && !m.isEmpty();
    }

    /* Firestorm RlvBehaviourModifierCompMin: the
     * smallest script-set value wins (most
     * restrictive upper bound). CompMax: largest
     * wins (most restrictive lower bound). The
     * default applies only when no issuer set a
     * value (auto-add-default behaviours pass
     * their default as the fallback here). */
    public static synchronized float modifierMin(
            String key, float fallback) {
        Map<UUID, Float> m = modifiers.get(key);
        if (m == null || m.isEmpty()) {
            return fallback;
        }
        float best = Float.MAX_VALUE;
        for (Float v : m.values()) {
            if (v != null && v < best) {
                best = v;
            }
        }
        return best == Float.MAX_VALUE ? fallback : best;
    }

    public static synchronized float modifierMax(
            String key, float fallback) {
        Map<UUID, Float> m = modifiers.get(key);
        if (m == null || m.isEmpty()) {
            return fallback;
        }
        float best = -Float.MAX_VALUE;
        for (Float v : m.values()) {
            if (v != null && v > best) {
                best = v;
            }
        }
        return best == -Float.MAX_VALUE ? fallback : best;
    }

    public static synchronized void setVecModifier(
            String key, UUID issuer, float[] value) {
        Map<UUID, float[]> m = vecModifiers.get(key);
        if (m == null) {
            m = new HashMap<>();
            vecModifiers.put(key, m);
        }
        m.put(issuer, value);
    }

    public static synchronized void removeVecModifier(
            String key, UUID issuer) {
        Map<UUID, float[]> m = vecModifiers.get(key);
        if (m != null) {
            m.remove(issuer);
            if (m.isEmpty()) {
                vecModifiers.remove(key);
            }
        }
    }

    /* Most recent issuer wins for vector offsets
     * (Firestorm primary-object rule). */
    public static synchronized float[] vecModifier(
            String key) {
        Map<UUID, float[]> m = vecModifiers.get(key);
        if (m == null || m.isEmpty()) {
            return null;
        }
        float[] last = null;
        for (float[] v : m.values()) {
            last = v;
        }
        return last;
    }

    /* ---- folder locks (#RLV) ---- */
    /* kind: 1 = lock ADD (wear), 2 = lock REMOVE
     * (unwear). allow=true is an _except entry.
     * source: "shared:<path-lower>" ("" = whole
     * #RLV tree), "root" (everything outside
     * #RLV), "point:<name>", "layer:<name>",
     * "item:<uuid>" (issuing attachment itself).
     * subtree=false locks only the named folder
     * node, not its subfolders. */
    public static final class FolderLock {
        public UUID issuer;
        public int kind;
        public boolean allow;
        public boolean subtree;
        public String source;
    }

    private static final List<FolderLock> folderLocks =
            new ArrayList<>();

    public static synchronized void addFolderLock(
            UUID issuer, int kind, boolean allow,
            boolean subtree, String source) {
        removeFolderLock(issuer, kind, allow, subtree,
                source);
        FolderLock lock = new FolderLock();
        lock.issuer = issuer;
        lock.kind = kind;
        lock.allow = allow;
        lock.subtree = subtree;
        lock.source = source;
        folderLocks.add(lock);
    }

    public static synchronized void removeFolderLock(
            UUID issuer, int kind, boolean allow,
            boolean subtree, String source) {
        for (int i = folderLocks.size() - 1; i >= 0; i--) {
            FolderLock lock = folderLocks.get(i);
            if (lock.issuer.equals(issuer)
                    && lock.kind == kind
                    && lock.allow == allow
                    && lock.subtree == subtree
                    && lock.source.equals(source)) {
                folderLocks.remove(i);
            }
        }
    }

    public static synchronized int folderLockCount() {
        return folderLocks.size();
    }

    /* Does a folder lock deny wearing/removing an
     * item whose shared path is sharedPathLower
     * (null = not under #RLV, "" = directly in
     * #RLV root folder's subtree root), at point
     * pointLower / layer layerLower (either may
     * be null), item UUID itemUuid?
     * An _except (allow) entry from any issuer
     * re-allows only against deny entries from
     * that same issuer (Firestorm folder locks
     * are per-object). */
    public static synchronized boolean folderLocked(
            int kind, String sharedPathLower,
            String pointLower, String layerLower,
            UUID itemUuid) {
        Set<UUID> deniedBy = new HashSet<>();
        Set<UUID> allowedBy = new HashSet<>();
        for (FolderLock lock : folderLocks) {
            if (lock.kind != kind) {
                continue;
            }
            if (!lockMatches(lock, sharedPathLower,
                    pointLower, layerLower, itemUuid)) {
                continue;
            }
            if (lock.allow) {
                allowedBy.add(lock.issuer);
            } else {
                deniedBy.add(lock.issuer);
            }
        }
        deniedBy.removeAll(allowedBy);
        return !deniedBy.isEmpty();
    }

    private static boolean lockMatches(FolderLock lock,
            String sharedPathLower, String pointLower,
            String layerLower, UUID itemUuid) {
        String src = lock.source;
        if (src.startsWith("shared:")) {
            if (sharedPathLower == null) {
                return false;
            }
            String path = src.substring(7);
            if (path.length() == 0) {
                return true;
            }
            if (sharedPathLower.equals(path)) {
                return true;
            }
            return lock.subtree
                    && sharedPathLower.startsWith(
                            path + "/");
        }
        if (src.equals("root")) {
            /* unsharedwear/unsharedunwear: everything
             * not under #RLV (the #RLV allow entry
             * is added separately by the handler). */
            return sharedPathLower == null;
        }
        if (src.startsWith("point:")) {
            return pointLower != null
                    && pointLower.equals(src.substring(6));
        }
        if (src.startsWith("layer:")) {
            return layerLower != null
                    && layerLower.equals(src.substring(6));
        }
        if (src.startsWith("item:")) {
            return itemUuid != null
                    && itemUuid.toString().equals(
                            src.substring(5));
        }
        return false;
    }

    /* ---- overlay / sphere effects ---- */
    public static final class Overlay {
        public UUID issuer;
        public float alpha = 1.0f;
        public float r = 0.0f;
        public float g = 0.0f;
        public float b = 0.0f;
        public String texture;
        public boolean blockTouch;
        /* tween: start values + start time + dur */
        public float tweenFromAlpha;
        public float tweenToAlpha;
        public float tweenFromR;
        public float tweenFromG;
        public float tweenFromB;
        public float tweenToR;
        public float tweenToG;
        public float tweenToB;
        public long tweenStartMs;
        public float tweenDurSec;
        public boolean tweening;
    }

    public static final class Sphere {
        public UUID issuer;
        public int mode;
        public int origin;
        public float r = 0.0f;
        public float g = 0.0f;
        public float b = 0.0f;
        public float distMin = 0.0f;
        public float distMax = 0.0f;
        public int distExtend;
        public float[] param = new float[4];
        public float tweenSec;
        public float valueMin;
        public float valueMax = 1.0f;
    }

    private static final Map<UUID, Overlay> overlays =
            new LinkedHashMap<>();
    private static final Map<UUID, Sphere> spheres =
            new LinkedHashMap<>();

    public static synchronized Overlay overlayFor(
            UUID issuer, boolean create) {
        Overlay o = overlays.get(issuer);
        if (o == null && create) {
            o = new Overlay();
            o.issuer = issuer;
            overlays.put(issuer, o);
        }
        return o;
    }

    public static synchronized void removeOverlay(
            UUID issuer) {
        overlays.remove(issuer);
    }

    /* Most recently added overlay is the active
     * one (Firestorm prioritises by linkset
     * hierarchy; Phoenix has no such ranking, so
     * last-issuer-wins is the honest rule). */
    public static synchronized Overlay activeOverlay() {
        Overlay last = null;
        for (Overlay o : overlays.values()) {
            last = o;
        }
        return last;
    }

    public static synchronized Sphere sphereFor(
            UUID issuer, boolean create) {
        Sphere s = spheres.get(issuer);
        if (s == null && create) {
            s = new Sphere();
            s.issuer = issuer;
            spheres.put(issuer, s);
        }
        return s;
    }

    public static synchronized void removeSphere(
            UUID issuer) {
        spheres.remove(issuer);
    }

    public static synchronized Sphere activeSphere() {
        Sphere last = null;
        for (Sphere s : spheres.values()) {
            last = s;
        }
        return last;
    }

    /* Overlay alpha/tint with tween applied. */
    public static float[] overlayColour(Overlay o,
            long nowMs) {
        float a = o.alpha;
        float r = o.r;
        float g = o.g;
        float b = o.b;
        if (o.tweening && o.tweenDurSec > 0) {
            float t = (nowMs - o.tweenStartMs)
                    / (o.tweenDurSec * 1000.0f);
            if (t >= 1.0f) {
                t = 1.0f;
                o.tweening = false;
                o.alpha = o.tweenToAlpha;
                o.r = o.tweenToR;
                o.g = o.tweenToG;
                o.b = o.tweenToB;
            }
            a = o.tweenFromAlpha
                    + (o.tweenToAlpha - o.tweenFromAlpha)
                            * t;
            r = o.tweenFromR
                    + (o.tweenToR - o.tweenFromR) * t;
            g = o.tweenFromG
                    + (o.tweenToG - o.tweenFromG) * t;
            b = o.tweenFromB
                    + (o.tweenToB - o.tweenFromB) * t;
        }
        return new float[]{r, g, b, a};
    }

    /* Sphere blend factor at a distance from the
     * origin: 0 inside distMin, 1 beyond distMax,
     * lerped between; distExtend bit 0x01 keeps
     * full effect beyond distMax, 0x02 keeps it
     * inside distMin (Firestorm ESphereDistExtend
     * Max/Min/Both). valueMin/valueMax scale it. */
    public static float sphereFactor(Sphere s,
            float dist) {
        float f;
        if (s.distMax > s.distMin) {
            if (dist <= s.distMin) {
                f = (s.distExtend & 0x02) != 0 ? 1.0f
                        : 0.0f;
            } else if (dist >= s.distMax) {
                f = 1.0f;
            } else {
                f = (dist - s.distMin)
                        / (s.distMax - s.distMin);
            }
        } else {
            f = dist > s.distMax ? 1.0f : 0.0f;
            if (dist <= s.distMin
                    && (s.distExtend & 0x02) != 0) {
                f = 1.0f;
            }
        }
        return s.valueMin + (s.valueMax - s.valueMin) * f;
    }

    /* ---- camera force state ---- */
    public static volatile Float fovForce9202;
    public static volatile String camTexture9202;
    public static volatile UUID camTextureIssuer9202;
    /* setcam_focus target (region coords) */
    public static volatile float[] camFocus9202;
    public static volatile float camFocusDist9202;

    /* ---- standtp ---- */
    public static volatile float[] standTpSource9202;

    /* ---- strict exceptions (@permissive) ---- */
    /* behaviour name -> issuers who set it with
     * the _sec (strict) suffix. When @permissive
     * is restricted, an exception to a strict
     * behaviour only counts if every issuer who
     * restricted it also granted the exception;
     * Phoenix's restriction map stores exception
     * targets per issuer, so the controller can
     * check that directly. This set records which
     * behaviours have any strict issuer. */
    private static final Map<String, Set<UUID>>
            strictIssuers = new HashMap<>();

    public static synchronized void noteStrict(
            String behaviour, UUID issuer,
            boolean strict) {
        if (!strict) {
            return;
        }
        Set<UUID> set = strictIssuers.get(behaviour);
        if (set == null) {
            set = new HashSet<>();
            strictIssuers.put(behaviour, set);
        }
        set.add(issuer);
    }

    public static synchronized void dropStrict(
            String behaviour, UUID issuer) {
        Set<UUID> set = strictIssuers.get(behaviour);
        if (set != null) {
            set.remove(issuer);
            if (set.isEmpty()) {
                strictIssuers.remove(behaviour);
            }
        }
    }

    public static synchronized boolean hasStrict(
            String behaviour) {
        Set<UUID> set = strictIssuers.get(behaviour);
        return set != null && !set.isEmpty();
    }

    /* ---- counters ---- */
    public static volatile long folderWear9202;
    public static volatile long folderLockBlocked9202;
    public static volatile long camBlocked9202;
    public static volatile long effectFrames9202;
    public static volatile long chatVolumeBlocked9202;
    public static volatile long standTp9202;
    public static volatile long heightAdjust9202;

    public static synchronized void clearIssuer(
            UUID issuer) {
        for (Map<UUID, Float> m : modifiers.values()) {
            m.remove(issuer);
        }
        for (Map<UUID, float[]> m
                : vecModifiers.values()) {
            m.remove(issuer);
        }
        for (int i = folderLocks.size() - 1; i >= 0; i--) {
            if (folderLocks.get(i).issuer.equals(issuer)) {
                folderLocks.remove(i);
            }
        }
        overlays.remove(issuer);
        spheres.remove(issuer);
        for (Set<UUID> set : strictIssuers.values()) {
            set.remove(issuer);
        }
        if (issuer.equals(camTextureIssuer9202)) {
            camTexture9202 = null;
            camTextureIssuer9202 = null;
        }
    }

    public static synchronized void clearAll() {
        modifiers.clear();
        vecModifiers.clear();
        folderLocks.clear();
        overlays.clear();
        spheres.clear();
        strictIssuers.clear();
        fovForce9202 = null;
        camTexture9202 = null;
        camTextureIssuer9202 = null;
        camFocus9202 = null;
        standTpSource9202 = null;
    }

    public static String summary() {
        return " folderLocks=" + folderLockCount()
                + " folderWear9202=" + folderWear9202
                + " folderLockBlocked9202="
                + folderLockBlocked9202
                + " camBlocked9202=" + camBlocked9202
                + " effectFrames9202=" + effectFrames9202
                + " chatVolumeBlocked9202="
                + chatVolumeBlocked9202
                + " standTp9202=" + standTp9202
                + " heightAdjust9202="
                + heightAdjust9202;
    }

    /* ---- pure helpers (seam-tested) ---- */

    /* Clamp a camera distance into [min, max]. */
    public static float clampCamDist(float dist,
            float min, float max) {
        if (dist < min) {
            return min;
        }
        if (dist > max) {
            return max;
        }
        return dist;
    }

    /* Effective FOV: forced value if set, else
     * base clamped into [fovMin, fovMax]. */
    public static float effectiveFov(float base,
            Float forced, float fovMin, float fovMax) {
        float fov = forced != null ? forced : base;
        if (fov < fovMin) {
            fov = fovMin;
        }
        if (fov > fovMax) {
            fov = fovMax;
        }
        if (fov < 1.0f) {
            fov = 1.0f;
        }
        if (fov > 170.0f) {
            fov = 170.0f;
        }
        return fov;
    }

    /* @adjustheight option -> hover offset metres.
     * One token: centimetres. Two/three tokens:
     * pelvisToFoot;deltaMult[;offset] with
     * (target-current)*mult+offset. Returns NaN
     * on a bad option. */
    public static float adjustHeightOffset(
            String option, float currentPelvisToFoot) {
        if (option == null) {
            return Float.NaN;
        }
        String[] tok = option.trim().split(";");
        try {
            if (tok.length == 1) {
                return Float.parseFloat(tok[0].trim())
                        / 100.0f;
            }
            if (tok.length == 2 || tok.length == 3) {
                float target = Float.parseFloat(
                        tok[0].trim());
                float mult = Float.parseFloat(
                        tok[1].trim());
                float offset = tok.length == 3
                        ? Float.parseFloat(tok[2].trim())
                        : 0.0f;
                return (target - currentPelvisToFoot)
                        * mult + offset;
            }
        } catch (NumberFormatException e) {
            return Float.NaN;
        }
        return Float.NaN;
    }

    /* Shared-folder path normalisation: split on
     * '/', drop empty segments, lower-case for
     * matching (Firestorm matches case-blind). */
    public static String normPath(String path) {
        if (path == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (String seg : path.split("/")) {
            String s = seg.trim();
            if (s.length() == 0) {
                continue;
            }
            if (sb.length() > 0) {
                sb.append('/');
            }
            sb.append(s.toLowerCase(Locale.ROOT));
        }
        return sb.toString();
    }

    /* getinvworn digit: 0 none, 1 none worn,
     * 2 some worn, 3 all worn. */
    public static int wornDigit(int worn, int total) {
        if (total == 0) {
            return 0;
        }
        if (worn == 0) {
            return 1;
        }
        return worn != total ? 2 : 3;
    }

    /* IM distance gate: allowed when the other
     * avatar is at least distMin away and no
     * further than distMax (Firestorm recvim /
     * sendim / startim modifiers; defaults are
     * effectively unbounded). Unknown distance
     * (not nearby) is treated as far. */
    public static boolean imDistanceAllowed(
            float dist, float distMin, float distMax) {
        if (dist < 0) {
            dist = Float.MAX_VALUE;
        }
        return dist >= distMin && dist <= distMax;
    }
}
