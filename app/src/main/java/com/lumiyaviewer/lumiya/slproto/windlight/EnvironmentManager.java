package com.lumiyaviewer.lumiya.slproto.windlight;

import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.slproto.https.GenericHTTPExecutor;
import com.lumiyaviewer.lumiya.slproto.https.LLSDXMLRequest;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDArray;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDDouble;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDInt;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDMap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/* BUILD 9.65: region environment (EEP/Windlight).
 * BUILD 9.69: parcel environment layer over region,
 * altitude sky tracks 2-4, per-layer EEP clock
 * (day_length/day_offset), sun/moon/cloud/bloom
 * texture IDs (alias-parsed; exact Firestorm key
 * names unverified in the trimmed reference, so no
 * guessed default UUIDs), and EEP editing support
 * (apply current look by cloning the fetched raw
 * day, reset, timing/altitudes) over the same
 * ExtEnvironment capability. Firestorm
 * llenvironment.cpp is the parity reference:
 * ENV_PARCEL > ENV_REGION, GET ?parcelid=N, PUT /
 * DELETE with {success, message, environment}.
 *
 * Failure is silent for fetching: no cap (OpenSim),
 * HTTP error, or a malformed payload leaves the
 * legacy shared day cycle in charge. Editing
 * failures surface the server message to the UI. */
public final class EnvironmentManager {
    public static final EnvironmentManager INSTANCE =
            new EnvironmentManager();

    /* One sky or water keyframe, raw server values. */
    public static final class Frame {
        public float keyframe;
        public final float[] ambient = new float[4];
        public final float[] sunlight = new float[4];
        public final float[] lightnorm = new float[4];
        public final float[] blueDensity = new float[4];
        public final float[] blueHorizon = new float[4];
        public final float[] hazeDensity = new float[4];
        public final float[] hazeHorizon = new float[4];
        public final float[] cloudColor = new float[4];
        public final float[] cloudPos1 = new float[4];
        public final float[] cloudPos2 = new float[4];
        public final float[] cloudShadow = new float[4];
        public final float[] waterFogColor = new float[4];
        public float starBrightness;
        public float waterFogDensity;
        public boolean hasWater;
        /* BUILD 9.69 */
        public final float[] moonDir = new float[4];
        public boolean hasMoonDir;
        public float sunScale = 1.0f;
        public float moonScale = 1.0f;
        public float moonBrightness = 1.0f;
        public float cloudScale;
        public final float[] cloudScrollRate = new float[2];
        public float glow;
        public UUID sunTexture;
        public UUID moonTexture;
        public UUID cloudTexture;
        public UUID bloomTexture;
    }

    public static final class Day {
        /* tracks[0]=water, [1]=ground sky,
         * [2..4]=altitude sky. sky/water alias 1/0. */
        public final List<List<Frame>> tracks =
                new ArrayList<List<Frame>>();
        public final List<Frame> sky;
        public final List<Frame> water;
        public int dayLength;
        public int dayOffset;
        public boolean isDefault;
        public boolean hasDayCycle;
        public String name = "";
        /* BUILD 9.69 */
        public float[] trackAltitudes;
        public int parcelId = -1;
        public String regionId;
        public int envVersion;
        public int flags;
        public LLSDNode rawEnvironment;

        public Day() {
            for (int i = 0; i < 5; i++) {
                this.tracks.add(new ArrayList<Frame>());
            }
            this.water = this.tracks.get(0);
            this.sky = this.tracks.get(1);
        }
    }

    /* BUILD 9.69: result of a PUT/DELETE edit. */
    public static final class EditResult {
        public boolean success;
        public String message = "";
        public int httpCode;
        public Day environment;
    }

    public interface EditCallback {
        void onResult(EditResult result);
    }

    private volatile Day regionDay;
    private volatile Day parcelDay;
    private volatile String capUrl;
    private volatile int currentParcelId = -1;
    private volatile int parcelEnvVersion = -1;
    private volatile long lastRegionAttemptMs;
    private volatile long lastParcelAttemptMs;
    private volatile long parcelRecheckAfterMs;
    private volatile boolean regionFetchInFlight;
    private volatile boolean parcelFetchInFlight;
    /* Editing context, refreshed by the renderer. */
    private volatile boolean estateManager;
    private volatile UUID agentId;
    private volatile UUID parcelOwnerId;
    private volatile boolean parcelGroupOwned;
    private volatile Boolean regionAllowOverride;
    private volatile String parcelName = "";
    private final WindlightPreset currentLook =
            new WindlightPreset();
    private volatile long currentLookMs;
    private volatile String lastAppliedKey = "";
    /* BUILD 9.133: applied-key parts cache; the key
     * string was rebuilt by concatenation every
     * frame. Rebuilt only when a part changes. */
    private Day lastKeyDay9133;
    private boolean lastKeyParcel9133;
    private int lastKeyParcelId9133;
    private int lastKeyTrack9133;

    public EnvironmentManager() {
    }

    /* Rig constructor: isolated instance, no singleton
     * state shared with the live one. */
    public EnvironmentManager(boolean isolated) {
    }

    public Day getRegionDay() {
        return this.regionDay;
    }

    public Day getParcelDay() {
        return this.parcelDay;
    }

    public String getCapUrl() {
        return this.capUrl;
    }

    public int getCurrentParcelId() {
        return this.currentParcelId;
    }

    public boolean isEstateManager() {
        return this.estateManager;
    }

    public UUID getAgentId() {
        return this.agentId;
    }

    public UUID getParcelOwnerId() {
        return this.parcelOwnerId;
    }

    public boolean isParcelGroupOwned() {
        return this.parcelGroupOwned;
    }

    public Boolean getRegionAllowOverride() {
        return this.regionAllowOverride;
    }

    public String getParcelName() {
        return this.parcelName;
    }

    public String getLastAppliedKey() {
        return this.lastAppliedKey;
    }

    public WindlightPreset getCurrentLook() {
        WindlightPreset copy = new WindlightPreset();
        synchronized (this.currentLook) {
            copy.copyFrom(this.currentLook);
        }
        return copy;
    }

    /* Renderer refresh (throttled by caller): editing
     * context + the look currently on screen. */
    public void updateContext(String cap, int parcelId,
            int envVersion, boolean estate, UUID agent,
            UUID parcelOwner, boolean groupOwned,
            Boolean allowOverride, String name,
            WindlightPreset look) {
        this.estateManager = estate;
        this.agentId = agent;
        this.parcelOwnerId = parcelOwner;
        this.parcelGroupOwned = groupOwned;
        this.regionAllowOverride = allowOverride;
        this.parcelName = name != null ? name : "";
        if (look != null) {
            synchronized (this.currentLook) {
                this.currentLook.copyFrom(look);
            }
            this.currentLookMs = System.currentTimeMillis();
        }
        maybeFetch(cap, parcelId, envVersion);
    }

    public void maybeFetch(final String cap) {
        maybeFetch(cap, -1, -1);
    }

    /* Called from the render loop (cheap when idle).
     * Region: fetch once per cap URL, retry at most
     * every 30 s while no day has landed. Parcel:
     * fetch on parcel change (region shows through
     * meanwhile), on ParcelEnvironmentVersion change,
     * retry 30 s on failure, recheck a no-override
     * parcel after 60 s (someone may add one; the
     * version-change path is the fast route). Never
     * per-frame HTTP: change-only + in-flight guards. */
    public void maybeFetch(final String cap,
            final int parcelId, final int envVersion) {
        if (cap == null || cap.length() == 0) {
            return;
        }
        long now = System.currentTimeMillis();
        if (!cap.equals(this.capUrl)) {
            /* Region change: both layers belong to the
             * old region. */
            this.capUrl = cap;
            this.regionDay = null;
            this.parcelDay = null;
            this.currentParcelId = -1;
            this.parcelEnvVersion = -1;
            this.lastRegionAttemptMs = 0;
            this.lastParcelAttemptMs = 0;
            this.parcelRecheckAfterMs = 0;
        }
        if (parcelId != this.currentParcelId) {
            this.currentParcelId = parcelId;
            this.parcelDay = null;
            this.parcelEnvVersion = envVersion;
            this.lastParcelAttemptMs = 0;
            this.parcelRecheckAfterMs = 0;
        } else if (envVersion >= 0
                && this.parcelEnvVersion >= 0
                && envVersion != this.parcelEnvVersion) {
            /* Someone edited this parcel's environment. */
            this.parcelEnvVersion = envVersion;
            this.lastParcelAttemptMs = 0;
            this.parcelRecheckAfterMs = 0;
        } else if (envVersion >= 0) {
            this.parcelEnvVersion = envVersion;
        }
        if (this.regionDay == null
                && !this.regionFetchInFlight
                && now - this.lastRegionAttemptMs >= 30000L) {
            this.regionFetchInFlight = true;
            this.lastRegionAttemptMs = now;
            final String fetchCap = cap;
            GenericHTTPExecutor.getInstance()
                    .execute(new Runnable() {
                @Override public void run() {
                    try {
                        LLSDNode node = new LLSDXMLRequest()
                                .PerformRequest(fetchCap,
                                        null);
                        Day day = parseResponse(node);
                        if (day != null && day.hasDayCycle
                                && !day.sky.isEmpty()
                                && fetchCap.equals(capUrl)) {
                            regionDay = day;
                            Debug.Printf("Environment:"
                                    + " region day '%s'"
                                    + " sky=%d water=%d"
                                    + " length=%d offset=%d"
                                    + " default=%b",
                                    day.name, day.sky.size(),
                                    day.water.size(),
                                    day.dayLength,
                                    day.dayOffset,
                                    day.isDefault);
                        }
                    } catch (Exception e) {
                        Debug.Warning(e);
                    } finally {
                        regionFetchInFlight = false;
                    }
                }
            });
        }
        if (parcelId >= 0 && this.parcelDay == null
                && !this.parcelFetchInFlight
                && now >= this.parcelRecheckAfterMs
                && now - this.lastParcelAttemptMs >= 30000L) {
            this.parcelFetchInFlight = true;
            this.lastParcelAttemptMs = now;
            final String fetchCap = cap;
            final int fetchParcel = parcelId;
            GenericHTTPExecutor.getInstance()
                    .execute(new Runnable() {
                @Override public void run() {
                    try {
                        LLSDNode node = new LLSDXMLRequest()
                                .PerformRequest(
                                        capUrl(fetchCap,
                                                fetchParcel),
                                        null);
                        Day day = parseResponse(node);
                        if (!fetchCap.equals(capUrl)
                                || fetchParcel
                                        != currentParcelId) {
                            return; /* stale */
                        }
                        if (day != null
                                && acceptParcelResponse(
                                        day, fetchParcel)
                                && day.hasDayCycle
                                && !day.isDefault
                                && !day.sky.isEmpty()) {
                            parcelDay = day;
                            Debug.Printf("Environment:"
                                    + " parcel %d day '%s'",
                                    fetchParcel, day.name);
                        } else {
                            /* No override: region shows
                             * through; recheck later. */
                            parcelDay = null;
                            parcelRecheckAfterMs =
                                    System.currentTimeMillis()
                                            + 60000L;
                        }
                    } catch (Exception e) {
                        Debug.Warning(e);
                    } finally {
                        parcelFetchInFlight = false;
                    }
                }
            });
        }
    }

    /* Stale-response guard: a parcel response echoing
     * a different parcel_id is dropped. */
    public boolean acceptParcelResponse(Day day,
            int parcelId) {
        return day != null
                && (day.parcelId < 0
                        || day.parcelId == parcelId);
    }

    public void recordRegionDay(Day day, String cap) {
        this.regionDay = day;
        if (cap != null) {
            this.capUrl = cap;
        }
    }

    public void recordParcelDay(Day day, int parcelId) {
        this.parcelDay = day;
        this.currentParcelId = parcelId;
    }

    public static String capUrl(String cap, int parcelId) {
        if (parcelId < 0) {
            return cap;
        }
        return cap + (cap.contains("?") ? "&" : "?")
                + "parcelid=" + parcelId;
    }

    /* Parse an ExtEnvironment response. Returns a Day
     * even when there is no day_cycle (parcel with no
     * override: is_default / empty), null only on a
     * missing environment map. Never throws. */
    public static Day parseResponse(LLSDNode root) {
        try {
            if (root == null) {
                return null;
            }
            LLSDNode env = root.keyExists("environment")
                    ? root.byKey("environment") : root;
            if (env == null) {
                return null;
            }
            Day day = new Day();
            day.rawEnvironment = env;
            day.isDefault = env.keyExists("is_default")
                    && env.byKey("is_default").asBoolean();
            day.dayLength = env.keyExists("day_length")
                    ? env.byKey("day_length").asInt() : 0;
            day.dayOffset = env.keyExists("day_offset")
                    ? env.byKey("day_offset").asInt() : 0;
            day.parcelId = env.keyExists("parcel_id")
                    ? env.byKey("parcel_id").asInt() : -1;
            day.envVersion = env.keyExists("env_version")
                    ? env.byKey("env_version").asInt() : 0;
            day.flags = env.keyExists("flags")
                    ? env.byKey("flags").asInt() : 0;
            if (env.keyExists("region_id")) {
                try {
                    UUID rid = env.byKey("region_id")
                            .asUUID();
                    day.regionId = rid != null
                            ? rid.toString() : null;
                } catch (Exception e) {
                    day.regionId = env.byKey("region_id")
                            .asString();
                }
            }
            if (env.keyExists("track_altitudes")) {
                LLSDNode alts = env.byKey("track_altitudes");
                int n = alts.getCount();
                if (n >= 3) {
                    day.trackAltitudes = new float[3];
                    for (int i = 0; i < 3; i++) {
                        day.trackAltitudes[i] = (float) alts
                                .byIndex(i).asDouble();
                    }
                }
            }
            if (env.keyExists("day_name")) {
                day.name = env.byKey("day_name").asString();
            }
            if (!env.keyExists("day_cycle")) {
                return day;
            }
            day.hasDayCycle = true;
            LLSDNode cycle = env.byKey("day_cycle");
            if (cycle.keyExists("name")) {
                day.name = cycle.byKey("name").asString();
            }
            if (!cycle.keyExists("tracks")) {
                return day;
            }
            /* BUILD 9.66: real EEP day-cycle shape
             * (Firestorm llsettingsdaycycle.cpp):
             * tracks[0] is WATER, tracks[1] is ground
             * sky, 2-4 altitude sky. Track entries are
             * references {key_keyframe, key_name}; the
             * settings themselves live in the sibling
             * "frames" map keyed by key_name, each with
             * type sky/water. Inline settings on a
             * track entry are still accepted. */
            LLSDNode frames = cycle.keyExists("frames")
                    ? cycle.byKey("frames") : null;
            LLSDNode tracks = cycle.byKey("tracks");
            int trackCount = Math.min(tracks.getCount(), 5);
            for (int t = 0; t < trackCount; t++) {
                LLSDNode track = tracks.byIndex(t);
                boolean water = t == 0;
                List<Frame> dest = day.tracks.get(t);
                for (int i = 0; i < track.getCount(); i++) {
                    LLSDNode entry = track.byIndex(i);
                    LLSDNode settings = entry;
                    if (frames != null
                            && entry.keyExists("key_name")) {
                        String keyName = entry
                                .byKey("key_name").asString();
                        if (keyName == null
                                || !frames.keyExists(keyName)) {
                            continue;
                        }
                        settings = frames.byKey(keyName);
                        String type = settings
                                .keyExists("type")
                                ? settings.byKey("type")
                                        .asString() : null;
                        if (type != null && !type.equals(
                                water ? "water" : "sky")) {
                            continue;
                        }
                    }
                    Frame frame = parseFrame(settings, water);
                    if (frame == null) {
                        continue;
                    }
                    if (entry.keyExists("key_keyframe")) {
                        frame.keyframe = (float) entry
                                .byKey("key_keyframe")
                                .asDouble();
                    }
                    /* Never apply a black sky frame: a
                     * frame with no ambient and no
                     * sunlight is a parse failure, not a
                     * night sky. Dropping it keeps the
                     * fallback instead of black. */
                    if (!water && isZero(frame.ambient)
                            && isZero(frame.sunlight)) {
                        continue;
                    }
                    dest.add(frame);
                }
            }
            Comparator<Frame> byKey = new Comparator<Frame>() {
                @Override public int compare(Frame a, Frame b) {
                    return Float.compare(a.keyframe, b.keyframe);
                }
            };
            for (List<Frame> track : day.tracks) {
                Collections.sort(track, byKey);
            }
            return day;
        } catch (Exception e) {
            return null;
        }
    }

    /* Compat: null when no usable ground sky. */
    public static Day parseEnvironment(LLSDNode root) {
        Day day = parseResponse(root);
        return day == null || day.sky.isEmpty()
                ? null : day;
    }

    private static Frame parseFrame(LLSDNode node,
            boolean water) {
        try {
            if (node == null) {
                return null;
            }
            Frame f = new Frame();
            f.keyframe = node.keyExists("key_keyframe")
                    ? (float) node.byKey("key_keyframe")
                            .asDouble()
                    : 0.0f;
            if (water) {
                f.hasWater = readArray(node, "fog_color",
                        f.waterFogColor);
                if (node.keyExists("fog_density")) {
                    f.waterFogDensity = (float) node
                            .byKey("fog_density").asDouble();
                    f.hasWater = true;
                }
                return f;
            }
            readArray(node, "ambient", f.ambient);
            readArray(node, "sunlight_color", f.sunlight);
            readArray(node, "blue_density", f.blueDensity);
            readArray(node, "blue_horizon", f.blueHorizon);
            /* EEP stores haze/cloud_shadow as a single
             * real; legacy presets as [v,0,0,1]. */
            readArrayOrReal(node, "haze_density",
                    f.hazeDensity);
            readArrayOrReal(node, "haze_horizon",
                    f.hazeHorizon);
            readArray(node, "cloud_color", f.cloudColor);
            readArray(node, "cloud_pos_density1", f.cloudPos1);
            readArray(node, "cloud_pos_density2", f.cloudPos2);
            readArrayOrReal(node, "cloud_shadow",
                    f.cloudShadow);
            if (node.keyExists("star_brightness")) {
                f.starBrightness = (float) node
                        .byKey("star_brightness").asDouble();
            }
            if (!readArray(node, "lightnorm", f.lightnorm)) {
                float[] quat = new float[4];
                if (readArray(node, "sun_rotation", quat)) {
                    sunDirection(quat, f.lightnorm);
                } else {
                    f.lightnorm[1] = 1.0f;
                }
            }
            /* BUILD 9.69: bodies + textures. Texture key
             * names are alias-parsed (exact Firestorm
             * SETTING_*_TEXTUREID strings unverified in
             * the trimmed reference); zero UUID = none. */
            float[] moonQuat = new float[4];
            if (readArray(node, "moon_rotation", moonQuat)) {
                sunDirection(moonQuat, f.moonDir);
                f.hasMoonDir = true;
            } else {
                f.moonDir[0] = -f.lightnorm[0];
                f.moonDir[1] = -f.lightnorm[1];
                f.moonDir[2] = -f.lightnorm[2];
                f.moonDir[3] = f.moonDir[1] < 0.0f
                        ? 1.0f : 0.0f;
            }
            f.sunScale = readReal(node, "sun_scale", 1.0f);
            f.moonScale = readReal(node, "moon_scale", 1.0f);
            f.moonBrightness = readReal(node,
                    "moon_brightness", 1.0f);
            f.cloudScale = readReal(node, "cloud_scale", 0.0f);
            float[] scroll = new float[4];
            if (readArray(node, "cloud_scroll_rate",
                    scroll)) {
                f.cloudScrollRate[0] = scroll[0];
                f.cloudScrollRate[1] = scroll[1];
            }
            float[] glow = new float[4];
            if (readArrayOrReal(node, "glow", glow)) {
                f.glow = glow[0];
            }
            f.sunTexture = readTextureId(node, "sun");
            f.moonTexture = readTextureId(node, "moon");
            f.cloudTexture = readTextureId(node, "cloud");
            f.bloomTexture = readTextureId(node, "bloom");
            return f;
        } catch (Exception e) {
            return null;
        }
    }

    private static UUID readTextureId(LLSDNode node,
            String base) {
        String[] keys = {base + "_texture_id",
                base + "_textureid", base + "_texture"};
        for (String key : keys) {
            try {
                if (!node.keyExists(key)) {
                    continue;
                }
                LLSDNode value = node.byKey(key);
                UUID id = null;
                if (value.isUUID()) {
                    id = value.asUUID();
                } else if (value.isString()) {
                    String text = value.asString();
                    if (text != null && text.length() > 0) {
                        id = UUID.fromString(text.trim());
                    }
                }
                if (id != null
                        && (id.getMostSignificantBits() != 0
                                || id.getLeastSignificantBits()
                                        != 0)) {
                    return id;
                }
                return null;
            } catch (Exception e) {
                return null;
            }
        }
        return null;
    }

    /* BUILD 9.96: reject non-finite EEP values --
     * a NaN/Infinity from the region poisoned every
     * downstream sky computation. */
    private static boolean isFinite(float v) {
        return !Float.isNaN(v) && !Float.isInfinite(v);
    }

    private static float readReal(LLSDNode node,
            String key, float fallback) {
        try {
            if (node.keyExists(key)) {
                LLSDNode value = node.byKey(key);
                if (value.isDouble() || value.isInt()
                        || value.isLong()) {
                    float v = (float) value.asDouble();
                    return isFinite(v) ? v : fallback;
                }
                float[] arr = new float[4];
                if (readArray(node, key, arr)) {
                    return arr[0];
                }
            }
        } catch (Exception e) {
            return fallback;
        }
        return fallback;
    }

    private static boolean isZero(float[] v) {
        return v[0] == 0.0f && v[1] == 0.0f
                && v[2] == 0.0f;
    }

    private static boolean readArrayOrReal(LLSDNode node,
            String key, float[] dest) {
        try {
            if (!node.keyExists(key)) {
                return false;
            }
            LLSDNode value = node.byKey(key);
            if (value.isDouble() || value.isInt()
                    || value.isLong()) {
                float v = (float) value.asDouble();
                if (!isFinite(v)) {
                    return false;
                }
                dest[0] = v;
                dest[1] = 0.0f;
                dest[2] = 0.0f;
                dest[3] = 1.0f;
                return true;
            }
        } catch (Exception e) {
            return false;
        }
        return readArray(node, key, dest);
    }

    private static boolean readArray(LLSDNode node,
            String key, float[] dest) {
        try {
            if (!node.keyExists(key)) {
                return false;
            }
            LLSDNode arr = node.byKey(key);
            int n = Math.min(dest.length, arr.getCount());
            float[] tmp = new float[n];
            for (int i = 0; i < n; i++) {
                tmp[i] = (float) arr.byIndex(i).asDouble();
                if (!isFinite(tmp[i])) {
                    return false;
                }
            }
            System.arraycopy(tmp, 0, dest, 0, n);
            return n > 0;
        } catch (Exception e) {
            return false;
        }
    }

    /* EEP sun_rotation is a quaternion rotating the sun
     * direction (Firestorm LLSettingsSky::getSunDirection
     * rotates +X). Phoenix lightnorm keeps the legacy
     * preset space: y up, w = night flag. */
    static void sunDirection(float[] quat, float[] out) {
        float x = quat[0], y = quat[1], z = quat[2],
                w = quat[3];
        float len = (float) Math.sqrt(x * x + y * y + z * z
                + w * w);
        if (len < 0.0001f) {
            out[0] = 0.0f; out[1] = 1.0f;
            out[2] = 0.0f; out[3] = 0.0f;
            return;
        }
        x /= len; y /= len; z /= len; w /= len;
        // rotate (1,0,0) by quat: v + 2*cross(q, cross(q,v)+w*v)
        float cx = y * 0.0f - z * 0.0f;
        float cy = z * 1.0f - x * 0.0f;
        float cz = x * 0.0f - y * 1.0f;
        float tx = cx + w * 1.0f;
        float ty = cy + w * 0.0f;
        float tz = cz + w * 0.0f;
        float dx = 1.0f + 2.0f * (y * tz - z * ty);
        float dy = 0.0f + 2.0f * (z * tx - x * tz);
        float dz = 0.0f + 2.0f * (x * ty - y * tx);
        // SL (x east, y north, z up) -> preset (x, up, -north)
        out[0] = dx;
        out[1] = dz;
        out[2] = -dy;
        out[3] = dz < 0.0f ? 1.0f : 0.0f;
    }

    /* Altitude track: thresholds [alt1,alt2,alt3]
     * (region response); track = first threshold
     * >= altitude, clamped 1..4, then downward
     * fallback to the nearest non-empty track
     * (Firestorm selectTrackNumber). Missing or
     * all-zero thresholds = ground track. */
    public static int selectTrack(Day day, float altitude,
            float[] altitudes) {
        if (day == null) {
            return 1;
        }
        int track = 1;
        if (altitudes != null && altitudes.length >= 3
                && (altitudes[0] > 0.0f
                        || altitudes[1] > 0.0f
                        || altitudes[2] > 0.0f)) {
            if (altitude <= altitudes[0]) {
                track = 1;
            } else if (altitude <= altitudes[1]) {
                track = 2;
            } else if (altitude <= altitudes[2]) {
                track = 3;
            } else {
                track = 4;
            }
        }
        while (track > 1
                && day.tracks.get(track).isEmpty()) {
            track--;
        }
        return track;
    }

    /* EEP clock: ((epoch + offset) mod length)/length
     * per layer; forced time wins; no/invalid length
     * falls back to sim SunHour. */
    public static float dayFraction(Day day,
            long epochSeconds, float sunHour,
            float forced) {
        if (!Float.isNaN(forced)) {
            return forced;
        }
        if (day != null && day.dayLength > 0) {
            long pos = (epochSeconds + day.dayOffset)
                    % day.dayLength;
            if (pos < 0) {
                pos += day.dayLength;
            }
            return (float) pos / (float) day.dayLength;
        }
        return sunHour;
    }

    /* Disc angular radius (radians) from EEP scale.
     * Firestorm: size = scale x 0.1 x disk radius;
     * Phoenix dome approximation, clamped sane. */
    public static float discRadius(float scale) {
        float s = scale > 0.0f ? scale : 1.0f;
        float r = 0.045f * s;
        return Math.max(0.012f, Math.min(0.55f, r));
    }

    /* Horizon fade by direction height (preset y):
     * moon clamp(z^2*4) (Firestorm), sun a softer
     * ramp so sunset stays visible to the horizon. */
    public static float discFade(float height,
            boolean moon) {
        if (height <= -0.05f) {
            return 0.0f;
        }
        if (moon) {
            if (height <= 0.0f) {
                return 0.0f;
            }
            return Math.min(1.0f, height * height * 4.0f);
        }
        float t = (height + 0.05f) / 0.15f;
        return Math.max(0.0f, Math.min(1.0f, t));
    }

    /* Shared environment: parcel override if present
     * and non-default, else region. */
    public Day sharedDay() {
        Day parcel = this.parcelDay;
        if (parcel != null && parcel.hasDayCycle
                && !parcel.isDefault
                && !parcel.sky.isEmpty()) {
            return parcel;
        }
        return this.regionDay;
    }

    public boolean applyShared(WindlightPreset out,
            float sunHour, float forced, float altitude,
            long epochSeconds) {
        Day day = sharedDay();
        if (day == null || day.sky.isEmpty()
                || out == null) {
            return false;
        }
        float[] alts = this.regionDay != null
                ? this.regionDay.trackAltitudes
                : day.trackAltitudes;
        int track = selectTrack(day, altitude, alts);
        float fraction = dayFraction(day, epochSeconds,
                sunHour, forced);
        applyDay(day, out, fraction, track);
        boolean parcel = day == this.parcelDay;
        if (com.lumiyaviewer.lumiya.render.Perf9131
                        .gcEnabled()
                && day == this.lastKeyDay9133
                && parcel == this.lastKeyParcel9133
                && this.currentParcelId
                        == this.lastKeyParcelId9133
                && track == this.lastKeyTrack9133) {
            com.lumiyaviewer.lumiya.render.Perf9133
                    .envKeyReused++;
        } else {
            this.lastAppliedKey = (parcel
                    ? "parcel:" + this.currentParcelId
                    : "region") + ":" + track + ":"
                    + System.identityHashCode(day);
            this.lastKeyDay9133 = day;
            this.lastKeyParcel9133 = parcel;
            this.lastKeyParcelId9133 =
                    this.currentParcelId;
            this.lastKeyTrack9133 = track;
        }
        return true;
    }

    /* Interpolate the region day at a day fraction
     * into the live preset (9.65 compat). */
    public boolean applyRegionDay(WindlightPreset out,
            float fraction) {
        Day day = this.regionDay;
        if (day == null || day.sky.isEmpty() || out == null) {
            return false;
        }
        applyDay(day, out, fraction, 1);
        return true;
    }

    public static void applyDay(Day day, WindlightPreset out,
            float fraction) {
        applyDay(day, out, fraction, 1);
    }

    /* BUILD 9.133 allocation hunt: per-thread lerp
     * scratch for applyDay. It allocated ~15
     * float[4]/float[2] plus two Frame[2] bracket
     * arrays per frame; applyEnvironmentFrameFull
     * copies every array into the preset, so none
     * is retained. ON: scratch arrays + bracket
     * written into a Frame[2] scratch (indexed
     * loop, same bracket/blend arithmetic). OFF:
     * exact 9.132 body below. */
    private static final ThreadLocal<float[][]>
            ENV_SCRATCH9133 =
            new ThreadLocal<float[][]>() {
                @Override
                protected float[][] initialValue() {
                    float[][] a = new float[14][];
                    for (int i = 0; i < 13; i++) {
                        a[i] = new float[4];
                    }
                    a[13] = new float[2];
                    return a;
                }
            };
    private static final ThreadLocal<Frame[]>
            ENV_BRACKET9133 =
            new ThreadLocal<Frame[]>() {
                @Override
                protected Frame[] initialValue() {
                    return new Frame[2];
                }
            };

    private static Frame[] bracket9133(
            List<Frame> frames, float frac,
            Frame[] out) {
        Frame prev = frames.get(frames.size() - 1);
        Frame next = frames.get(0);
        for (int i = 0; i < frames.size(); i++) {
            Frame f = frames.get(i);
            if (f.keyframe <= frac) {
                prev = f;
            }
            if (f.keyframe >= frac) {
                next = f;
                break;
            }
        }
        out[0] = prev;
        out[1] = next;
        return out;
    }

    private static float[] lerpInto9133(float[] out,
            float[] a, float[] b, float t) {
        lerp(out, a, b, t);
        return out;
    }

    public static void applyDay(Day day, WindlightPreset out,
            float fraction, int track) {
        if (com.lumiyaviewer.lumiya.render.Perf9131
                .gcEnabled()) {
            applyDay9133(day, out, fraction, track);
            return;
        }
        float frac = fraction - (float) Math.floor(fraction);
        List<Frame> skyFrames = day.tracks.get(
                Math.max(1, Math.min(4, track)));
        if (skyFrames.isEmpty()) {
            skyFrames = day.sky;
        }
        Frame[] sky = bracket(skyFrames, frac);
        float t = blend(skyFrames, sky, frac);
        Frame a = sky[0], b = sky[1];
        float[] waterFog = new float[4];
        float waterDensity = 0.0f;
        if (!day.water.isEmpty()) {
            Frame[] w = bracket(day.water, frac);
            float wt = blend(day.water, w, frac);
            lerp(waterFog, w[0].waterFogColor,
                    w[1].waterFogColor, wt);
            waterDensity = w[0].waterFogDensity * (1.0f - wt)
                    + w[1].waterFogDensity * wt;
        }
        /* Discrete texture IDs from the nearer bracket
         * frame (crossfade deferred). */
        Frame discrete = t < 0.5f ? a : b;
        out.applyEnvironmentFrameFull(
                lerpNew(a.ambient, b.ambient, t),
                lerpNew(a.sunlight, b.sunlight, t),
                lerpNew(a.lightnorm, b.lightnorm, t),
                lerpNew(a.blueDensity, b.blueDensity, t),
                lerpNew(a.blueHorizon, b.blueHorizon, t),
                lerpNew(a.hazeDensity, b.hazeDensity, t),
                lerpNew(a.hazeHorizon, b.hazeHorizon, t),
                lerpNew(a.cloudColor, b.cloudColor, t),
                lerpNew(a.cloudPos1, b.cloudPos1, t),
                lerpNew(a.cloudPos2, b.cloudPos2, t),
                lerpNew(a.cloudShadow, b.cloudShadow, t),
                a.starBrightness * (1.0f - t)
                        + b.starBrightness * t,
                waterFog, waterDensity,
                lerpNew(a.moonDir, b.moonDir, t),
                a.sunScale * (1.0f - t) + b.sunScale * t,
                a.moonScale * (1.0f - t) + b.moonScale * t,
                a.moonBrightness * (1.0f - t)
                        + b.moonBrightness * t,
                a.cloudScale * (1.0f - t) + b.cloudScale * t,
                new float[]{
                        a.cloudScrollRate[0] * (1.0f - t)
                                + b.cloudScrollRate[0] * t,
                        a.cloudScrollRate[1] * (1.0f - t)
                                + b.cloudScrollRate[1] * t},
                a.glow * (1.0f - t) + b.glow * t,
                discrete.sunTexture, discrete.moonTexture,
                discrete.cloudTexture, discrete.bloomTexture);
    }

    private static void applyDay9133(Day day,
            WindlightPreset out, float fraction,
            int track) {
        float frac = fraction
                - (float) Math.floor(fraction);
        List<Frame> skyFrames = day.tracks.get(
                Math.max(1, Math.min(4, track)));
        if (skyFrames.isEmpty()) {
            skyFrames = day.sky;
        }
        Frame[] sky = bracket9133(skyFrames, frac,
                ENV_BRACKET9133.get());
        float t = blend(skyFrames, sky, frac);
        Frame a = sky[0], b = sky[1];
        float[][] sc = ENV_SCRATCH9133.get();
        float[] waterFog = sc[12];
        waterFog[0] = 0.0f;
        waterFog[1] = 0.0f;
        waterFog[2] = 0.0f;
        waterFog[3] = 0.0f;
        float waterDensity = 0.0f;
        if (!day.water.isEmpty()) {
            /* a/b already extracted; bracket scratch
             * is free to reuse for water. */
            Frame[] w = bracket9133(day.water, frac,
                    ENV_BRACKET9133.get());
            float wt = blend(day.water, w, frac);
            lerp(waterFog, w[0].waterFogColor,
                    w[1].waterFogColor, wt);
            waterDensity = w[0].waterFogDensity
                    * (1.0f - wt)
                    + w[1].waterFogDensity * wt;
        }
        Frame discrete = t < 0.5f ? a : b;
        sc[13][0] = a.cloudScrollRate[0] * (1.0f - t)
                + b.cloudScrollRate[0] * t;
        sc[13][1] = a.cloudScrollRate[1] * (1.0f - t)
                + b.cloudScrollRate[1] * t;
        out.applyEnvironmentFrameFull(
                lerpInto9133(sc[0], a.ambient, b.ambient, t),
                lerpInto9133(sc[1], a.sunlight, b.sunlight, t),
                lerpInto9133(sc[2], a.lightnorm, b.lightnorm, t),
                lerpInto9133(sc[3], a.blueDensity, b.blueDensity, t),
                lerpInto9133(sc[4], a.blueHorizon, b.blueHorizon, t),
                lerpInto9133(sc[5], a.hazeDensity, b.hazeDensity, t),
                lerpInto9133(sc[6], a.hazeHorizon, b.hazeHorizon, t),
                lerpInto9133(sc[7], a.cloudColor, b.cloudColor, t),
                lerpInto9133(sc[8], a.cloudPos1, b.cloudPos1, t),
                lerpInto9133(sc[9], a.cloudPos2, b.cloudPos2, t),
                lerpInto9133(sc[10], a.cloudShadow, b.cloudShadow, t),
                a.starBrightness * (1.0f - t)
                        + b.starBrightness * t,
                waterFog, waterDensity,
                lerpInto9133(sc[11], a.moonDir, b.moonDir, t),
                a.sunScale * (1.0f - t) + b.sunScale * t,
                a.moonScale * (1.0f - t) + b.moonScale * t,
                a.moonBrightness * (1.0f - t)
                        + b.moonBrightness * t,
                a.cloudScale * (1.0f - t) + b.cloudScale * t,
                sc[13],
                a.glow * (1.0f - t) + b.glow * t,
                discrete.sunTexture, discrete.moonTexture,
                discrete.cloudTexture, discrete.bloomTexture);
        com.lumiyaviewer.lumiya.render.Perf9133
                .envScratchFrames++;
    }

    private static Frame[] bracket(List<Frame> frames,
            float frac) {
        Frame prev = frames.get(frames.size() - 1);
        Frame next = frames.get(0);
        for (Frame f : frames) {
            if (f.keyframe <= frac) {
                prev = f;
            }
            if (f.keyframe >= frac) {
                next = f;
                break;
            }
        }
        return new Frame[]{prev, next};
    }

    private static float blend(List<Frame> frames,
            Frame[] pair, float frac) {
        float start = pair[0].keyframe;
        float end = pair[1].keyframe;
        float f = frac;
        if (end < start) {
            end += 1.0f;
            if (f < start) {
                f += 1.0f;
            }
        }
        if (end - start < 0.0001f) {
            return 0.0f;
        }
        float t = (f - start) / (end - start);
        return Math.max(0.0f, Math.min(1.0f, t));
    }

    private static float[] lerpNew(float[] a, float[] b,
            float t) {
        float[] out = new float[4];
        lerp(out, a, b, t);
        return out;
    }

    private static void lerp(float[] out, float[] a,
            float[] b, float t) {
        for (int i = 0; i < out.length; i++) {
            out[i] = a[i] * (1.0f - t) + b[i] * t;
        }
    }

    /* ---- EEP editing (BUILD 9.69) ---- */

    /* Deep-copy an LLSD node (maps/arrays rebuilt,
     * scalar leaves shared - they are immutable). */
    public static LLSDNode deepCopy(LLSDNode node) {
        try {
            if (node instanceof LLSDMap) {
                Map<String, LLSDNode> copy =
                        new HashMap<String, LLSDNode>();
                for (Map.Entry<String, LLSDNode> e
                        : ((LLSDMap) node).entrySet()) {
                    copy.put(e.getKey(),
                            deepCopy(e.getValue()));
                }
                return new LLSDMap(copy);
            }
            if (node instanceof LLSDArray) {
                LLSDArray copy = new LLSDArray();
                for (int i = 0; i < node.getCount(); i++) {
                    copy.add(deepCopy(node.byIndex(i)));
                }
                return copy;
            }
        } catch (Exception e) {
            return node;
        }
        return node;
    }

    private static LLSDArray realArray(float[] values) {
        LLSDArray arr = new LLSDArray();
        for (float v : values) {
            arr.add(new LLSDDouble(v));
        }
        return arr;
    }

    /* Replace the known sky keys of one cloned frame
     * map with the current look, raw scale. Unknown
     * keys (textures, moisture, ...) stay untouched. */
    private static LLSDNode frameWithLook(LLSDNode frame,
            WindlightPreset look) {
        if (!(frame instanceof LLSDMap)) {
            return frame;
        }
        Map<String, LLSDNode> copy =
                new HashMap<String, LLSDNode>();
        for (Map.Entry<String, LLSDNode> e
                : ((LLSDMap) frame).entrySet()) {
            copy.put(e.getKey(), deepCopy(e.getValue()));
        }
        copy.put("ambient", realArray(
                WindlightPreset.rawColor(look.ambient, 3.0f)));
        copy.put("sunlight_color", realArray(
                WindlightPreset.rawColor(
                        look.sunlight_color, 3.0f)));
        copy.put("blue_density", realArray(
                WindlightPreset.rawScaled(
                        look.blue_density, 2.0f)));
        copy.put("blue_horizon", realArray(
                WindlightPreset.rawScaled(
                        look.blue_horizon, 2.0f)));
        copy.put("haze_density", new LLSDDouble(
                look.haze_density[0] * 5.0f));
        copy.put("haze_horizon", new LLSDDouble(
                look.haze_horizon[0] * 5.0f));
        copy.put("cloud_color", realArray(
                WindlightPreset.rawScaled(
                        look.cloud_color, 1.0f)));
        copy.put("cloud_pos_density1", realArray(
                WindlightPreset.rawScaled(
                        look.cloud_pos_density1, 3.0f)));
        copy.put("cloud_pos_density2", realArray(
                WindlightPreset.rawScaled(
                        look.cloud_pos_density2, 3.0f)));
        copy.put("cloud_shadow", new LLSDDouble(
                look.cloud_shadow[0]));
        copy.put("star_brightness", new LLSDDouble(
                look.star_brightness));
        /* sun_rotation from lightnorm: quaternion
         * rotating +X (SL) to the sun direction
         * (east, north, up) = (ln.x, -ln.z, ln.y). */
        float[] q = quatFromX(look.lightnorm[0],
                -look.lightnorm[2], look.lightnorm[1]);
        copy.put("sun_rotation", realArray(q));
        float[] mq = quatFromX(look.moonDir[0],
                -look.moonDir[2], look.moonDir[1]);
        copy.put("moon_rotation", realArray(mq));
        copy.put("sun_scale", new LLSDDouble(look.sunScale));
        copy.put("moon_scale",
                new LLSDDouble(look.moonScale));
        copy.put("moon_brightness",
                new LLSDDouble(look.moonBrightness));
        if (look.cloudScale > 0.0f) {
            copy.put("cloud_scale",
                    new LLSDDouble(look.cloudScale));
        }
        return new LLSDMap(copy);
    }

    /* Quaternion (x,y,z,w) rotating +X to unit dir. */
    static float[] quatFromX(float dx, float dy, float dz) {
        float len = (float) Math.sqrt(dx * dx + dy * dy
                + dz * dz);
        if (len < 0.0001f) {
            return new float[]{0, 0, 0, 1};
        }
        dx /= len; dy /= len; dz /= len;
        /* axis = cross(+X, dir) = (0, -dz, dy) */
        float ax = 0.0f, ay = -dz, az = dy;
        float axisLen = (float) Math.sqrt(ay * ay + az * az);
        if (axisLen < 0.0001f) {
            return dx > 0.0f
                    ? new float[]{0, 0, 0, 1}
                    : new float[]{0, 1, 0, 0};
        }
        float half = (float) Math.acos(
                Math.max(-1.0f, Math.min(1.0f, dx))) / 2.0f;
        float s = (float) Math.sin(half) / axisLen;
        return new float[]{ax * s, ay * s, az * s,
                (float) Math.cos(half)};
    }

    /* PUT body applying the current look: clone the
     * raw fetched day_cycle, replace every sky frame's
     * known keys, keep water/textures/unknown keys.
     * Null when no raw day is available (never
     * fabricate a day_cycle from scratch). */
    public static LLSDNode buildApplyBody(Day source,
            WindlightPreset look, int dayLength,
            int dayOffset) {
        try {
            if (source == null
                    || source.rawEnvironment == null
                    || !source.rawEnvironment
                            .keyExists("day_cycle")
                    || look == null) {
                return null;
            }
            LLSDNode cycle = deepCopy(source.rawEnvironment
                    .byKey("day_cycle"));
            if (cycle.keyExists("frames")) {
                LLSDNode frames = cycle.byKey("frames");
                if (frames instanceof LLSDMap) {
                    Map<String, LLSDNode> newFrames =
                            new HashMap<String, LLSDNode>();
                    for (Map.Entry<String, LLSDNode> e
                            : ((LLSDMap) frames).entrySet()) {
                        LLSDNode frame = e.getValue();
                        String type = frame.keyExists("type")
                                ? frame.byKey("type")
                                        .asString() : null;
                        newFrames.put(e.getKey(),
                                "sky".equals(type)
                                        ? frameWithLook(frame,
                                                look)
                                        : frame);
                    }
                    Map<String, LLSDNode> newCycle =
                            new HashMap<String, LLSDNode>();
                    for (Map.Entry<String, LLSDNode> e
                            : ((LLSDMap) cycle).entrySet()) {
                        newCycle.put(e.getKey(),
                                "frames".equals(e.getKey())
                                        ? new LLSDMap(newFrames)
                                        : e.getValue());
                    }
                    cycle = new LLSDMap(newCycle);
                }
            }
            Map<String, LLSDNode> env =
                    new HashMap<String, LLSDNode>();
            env.put("day_cycle", cycle);
            if (dayLength > 0) {
                env.put("day_length", new LLSDInt(dayLength));
            }
            env.put("day_offset", new LLSDInt(dayOffset));
            env.put("flags", new LLSDInt(source.flags));
            Map<String, LLSDNode> root =
                    new HashMap<String, LLSDNode>();
            root.put("environment", new LLSDMap(env));
            return new LLSDMap(root);
        } catch (Exception e) {
            return null;
        }
    }

    /* Timing/altitudes-only PUT body. Negative length
     * or offset = omit; altitudes only when 3 values. */
    public static LLSDNode buildTimingBody(int dayLength,
            int dayOffset, float[] altitudes) {
        Map<String, LLSDNode> env =
                new HashMap<String, LLSDNode>();
        if (dayLength > 0) {
            env.put("day_length", new LLSDInt(dayLength));
        }
        if (dayOffset >= 0) {
            env.put("day_offset", new LLSDInt(dayOffset));
        }
        if (altitudes != null && altitudes.length == 3) {
            env.put("track_altitudes",
                    realArray(altitudes));
        }
        Map<String, LLSDNode> root =
                new HashMap<String, LLSDNode>();
        root.put("environment", new LLSDMap(env));
        return new LLSDMap(root);
    }

    public static EditResult parseEditResult(int httpCode,
            LLSDNode node) {
        EditResult result = new EditResult();
        result.httpCode = httpCode;
        try {
            if (node != null && node.keyExists("message")) {
                result.message = node.byKey("message")
                        .asString();
            }
            if (node != null && node.keyExists("success")) {
                result.success = node.byKey("success")
                        .asBoolean();
            } else {
                result.success = httpCode >= 200
                        && httpCode < 300;
            }
            if (node != null
                    && node.keyExists("environment")) {
                result.environment = parseResponse(node);
            }
        } catch (Exception e) {
            result.success = false;
            if (result.message == null
                    || result.message.length() == 0) {
                result.message = "HTTP " + httpCode;
            }
        }
        if (!result.success && (result.message == null
                || result.message.length() == 0)) {
            result.message = "HTTP " + httpCode;
        }
        return result;
    }

    /* PUT (body != null) or DELETE (body == null) an
     * edit; parcelId < 0 = region. On success the
     * returned environment is recorded immediately.
     * Callback runs on the HTTP thread. */
    public void performEdit(final int parcelId,
            final LLSDNode body,
            final EditCallback callback) {
        final String cap = this.capUrl;
        if (cap == null) {
            EditResult result = new EditResult();
            result.success = false;
            result.message = "No environment capability"
                    + " (not signed in, or this region"
                    + " does not support EEP editing)";
            callback.onResult(result);
            return;
        }
        GenericHTTPExecutor.getInstance()
                .execute(new Runnable() {
            @Override public void run() {
                EditResult result;
                try {
                    LLSDXMLRequest.Result http =
                            new LLSDXMLRequest()
                                    .performWithResult(
                                            capUrl(cap,
                                                    parcelId),
                                            body,
                                            body == null
                                                    ? "DELETE"
                                                    : "PUT");
                    result = parseEditResult(http.code,
                            http.node);
                } catch (Exception e) {
                    result = new EditResult();
                    result.success = false;
                    result.message = e.getMessage() != null
                            ? e.getMessage()
                            : "request failed";
                }
                if (result.success
                        && result.environment != null) {
                    if (parcelId >= 0) {
                        if (result.environment.hasDayCycle
                                && !result.environment
                                        .isDefault
                                && !result.environment.sky
                                        .isEmpty()) {
                            parcelDay = result.environment;
                        } else {
                            parcelDay = null;
                            parcelRecheckAfterMs =
                                    System.currentTimeMillis()
                                            + 60000L;
                        }
                        currentParcelId = parcelId;
                    } else if (result.environment.hasDayCycle
                            && !result.environment.sky
                                    .isEmpty()) {
                        regionDay = result.environment;
                    }
                } else if (result.success
                        && parcelId >= 0) {
                    /* Reset with no environment echoed:
                     * clear and refetch. */
                    parcelDay = null;
                    lastParcelAttemptMs = 0;
                    parcelRecheckAfterMs = 0;
                }
                callback.onResult(result);
            }
        });
    }
}
