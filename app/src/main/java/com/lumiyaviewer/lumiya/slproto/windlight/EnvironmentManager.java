package com.lumiyaviewer.lumiya.slproto.windlight;

import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.slproto.https.GenericHTTPExecutor;
import com.lumiyaviewer.lumiya.slproto.https.LLSDXMLRequest;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/* BUILD 9.65: region environment (EEP/Windlight).
 * Firestorm llenvironment.cpp: GET the ExtEnvironment
 * capability, response {environment:{day_cycle,
 * day_length, day_offset, track_alts, is_default}}.
 * Day-cycle tracks: 0 sky, 1 water, 2-4 altitude sky
 * (altitude tracks not applied yet). Frames are keyed
 * by key_keyframe (0..1 of the day). Sky frame keys
 * reuse the legacy Windlight names; water frames carry
 * fog_color/fog_density. Estate/parcel editing (PUT/
 * DELETE on the same cap) is out of scope.
 *
 * Failure is silent by design: no cap (OpenSim), HTTP
 * error, or a malformed payload leaves the legacy
 * shared day cycle in charge, exactly as before. */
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
    }

    public static final class Day {
        public final List<Frame> sky = new ArrayList<Frame>();
        public final List<Frame> water = new ArrayList<Frame>();
        public int dayLength;
        public int dayOffset;
        public boolean isDefault;
        public String name = "";
    }

    private volatile Day regionDay;
    private volatile String fetchedCapUrl;
    private volatile long lastFetchAttemptMs;
    private volatile boolean fetchInFlight;

    private EnvironmentManager() {
    }

    public Day getRegionDay() {
        return this.regionDay;
    }

    /* Called from the render loop (cheap when idle):
     * fetch once per capability URL, retry at most
     * every 30s while the cap is present but no day
     * has landed yet (caps populate asynchronously). */
    public void maybeFetch(final String capUrl) {
        if (capUrl == null || capUrl.length() == 0) {
            return;
        }
        long now = System.currentTimeMillis();
        if (capUrl.equals(this.fetchedCapUrl)
                && this.regionDay != null) {
            return;
        }
        if (this.fetchInFlight
                || now - this.lastFetchAttemptMs < 30000L) {
            return;
        }
        this.fetchInFlight = true;
        this.lastFetchAttemptMs = now;
        GenericHTTPExecutor.getInstance().execute(new Runnable() {
            @Override public void run() {
                try {
                    LLSDNode node = new LLSDXMLRequest()
                            .PerformRequest(capUrl, null);
                    Day day = parseEnvironment(node);
                    if (day != null && !day.sky.isEmpty()) {
                        regionDay = day;
                        fetchedCapUrl = capUrl;
                        Debug.Printf("Environment: region day"
                                + " '%s' sky=%d water=%d"
                                + " length=%d offset=%d"
                                + " default=%b",
                                day.name, day.sky.size(),
                                day.water.size(), day.dayLength,
                                day.dayOffset, day.isDefault);
                    }
                } catch (Exception e) {
                    Debug.Warning(e);
                } finally {
                    fetchInFlight = false;
                }
            }
        });
    }

    /* Parse the ExtEnvironment response. Null on any
     * malformation; never throws. */
    public static Day parseEnvironment(LLSDNode root) {
        try {
            if (root == null) {
                return null;
            }
            LLSDNode env = root.keyExists("environment")
                    ? root.byKey("environment") : root;
            if (env == null || !env.keyExists("day_cycle")) {
                return null;
            }
            Day day = new Day();
            day.isDefault = env.keyExists("is_default")
                    && env.byKey("is_default").asBoolean();
            day.dayLength = env.keyExists("day_length")
                    ? env.byKey("day_length").asInt() : 0;
            day.dayOffset = env.keyExists("day_offset")
                    ? env.byKey("day_offset").asInt() : 0;
            LLSDNode cycle = env.byKey("day_cycle");
            if (cycle.keyExists("name")) {
                day.name = cycle.byKey("name").asString();
            }
            if (!cycle.keyExists("tracks")) {
                return null;
            }
            /* BUILD 9.66: real EEP day-cycle shape
             * (Firestorm llsettingsdaycycle.cpp):
             * tracks[0] is WATER, tracks[1] is ground
             * sky, 2-4 altitude sky. Track entries are
             * references {key_keyframe, key_name}; the
             * settings themselves live in the sibling
             * "frames" map keyed by key_name, each with
             * type sky/water. 9.65 read the references
             * as settings (and swapped the tracks), so
             * every value was zero: pitch black. Inline
             * settings on a track entry are still
             * accepted as a fallback. */
            LLSDNode frames = cycle.keyExists("frames")
                    ? cycle.byKey("frames") : null;
            LLSDNode tracks = cycle.byKey("tracks");
            int trackCount = tracks.getCount();
            for (int t = 0; t < trackCount && t < 2; t++) {
                LLSDNode track = tracks.byIndex(t);
                boolean water = t == 0;
                List<Frame> dest = water ? day.water : day.sky;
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
                     * night sky (real night frames carry
                     * small but nonzero ambient). Dropping
                     * it keeps the shared day fallback
                     * instead of a black screen. */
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
            Collections.sort(day.sky, byKey);
            Collections.sort(day.water, byKey);
            return day.sky.isEmpty() ? null : day;
        } catch (Exception e) {
            return null;
        }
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
            return f;
        } catch (Exception e) {
            return null;
        }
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
                dest[0] = (float) value.asDouble();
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
            for (int i = 0; i < n; i++) {
                dest[i] = (float) arr.byIndex(i).asDouble();
            }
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

    /* Interpolate the region day at a day fraction
     * (0..1, same basis as sim SunHour) into the live
     * preset. False when no region day is loaded. */
    public boolean applyRegionDay(WindlightPreset out,
            float fraction) {
        Day day = this.regionDay;
        if (day == null || day.sky.isEmpty() || out == null) {
            return false;
        }
        applyDay(day, out, fraction);
        return true;
    }

    public static void applyDay(Day day, WindlightPreset out,
            float fraction) {
        float frac = fraction - (float) Math.floor(fraction);
        Frame[] sky = bracket(day.sky, frac);
        float t = blend(day.sky, sky, frac);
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
        out.applyEnvironmentFrame(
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
                waterFog, waterDensity);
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
}
