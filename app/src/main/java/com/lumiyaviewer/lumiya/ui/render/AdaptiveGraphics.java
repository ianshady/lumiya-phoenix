package com.lumiyaviewer.lumiya.ui.render;

/**
 * BUILD 9.88 Adaptive graphics: dynamically GRADED levels 0..4 by
 * FPS (replaces 9.86 binary minimum floor). Steps down quality one
 * level at a time under sustained low FPS (faster when far below
 * target), steps back up one level at a time after sustained
 * headroom, with dwell between changes so it cannot flap.
 * BUILD 9.94: visible avatars are graded 3-16 (avatarLimitFor);
 * the LOD setting is NOT controlled. Pure state machine; the
 * activity polls once a second and applies the level profile
 * (render scale / draw distance / texture cap graded in
 * RenderSettings-free static helpers below).
 */
public final class AdaptiveGraphics {
    public static final int NONE = 0;
    public static final int ENGAGE = 1;   // level rose above 0
    public static final int RELEASE = 2;  // level returned to 0
    public static final int LEVEL_CHANGED = 3;
    public static final int MAX_LEVEL = 4;

    static final long GRACE_MS = 2000L;
    static final long DWELL_MS = 2500L;
    /* BUILD 9.92 anti-flap: stepping back UP is deliberately
     * slower than stepping down. Each level change resizes the
     * GL surface and, with the Vulkan presenter active, forces
     * presenter ring realloc + deviceWaitIdle + generation
     * re-create; engage/release flapping every few seconds in
     * a borderline scene was pure heat/hitch churn. Release
     * needs 5 sustained-headroom samples AND 8 s since the
     * last change; engage stays responsive. */
    static final long RELEASE_DWELL_MS = 8000L;
    static final int RELEASE_SAMPLES = 5;
    /* BUILD 9.89: published effective state for Settings/FPS overlay. */
    public static volatile int publishedLevel;
    public static volatile int publishedScale;
    public static volatile int publishedDraw;
    public static volatile int publishedTexture;
    public static volatile float publishedFps;
    public static volatile float publishedTarget;
    public static volatile int publishedAvatars;
    /* BUILD 9.116: thermal state published beside the
     * effective level (dev scan / settings visibility).
     * -1 status = unread/unknown, NaN headroom likewise. */
    public static volatile int publishedThermalStatus = -1;
    public static volatile float publishedThermalHeadroom =
            Float.NaN;
    public static volatile int publishedThermalFloor;
    public static void publish(int lvl,int scale,int draw,int tex,float fps,float target){publish(lvl,scale,draw,tex,fps,target,publishedAvatars);}
    public static void publish(int lvl,int scale,int draw,int tex,float fps,float target,int avatars){publishedLevel=lvl;publishedScale=scale;publishedDraw=draw;publishedTexture=tex;publishedFps=fps;publishedTarget=target;publishedAvatars=avatars;}

    /* BUILD 9.116 thermal floor (Serena capture: severe
     * thermals, 11 FPS render-bound at 100%/1024 with
     * Adaptive off -- FPS-only Adaptive never engaged
     * and the device throttled instead). Android
     * thermal status 0 none .. 3 severe .. 6 shutdown;
     * headroom 0..1+ (NaN unknown). The floor raises
     * immediately, lowers one step at a time after
     * sustained cooler samples, so recovery is visible
     * but cannot flap the GL surface. Effective level
     * is max(FPS level, thermal floor); at severe+
     * the floor applies even with Adaptive off (prefs
     * untouched, exact restore on cool) because the
     * alternative is uncontrolled device throttling.
     * Avatar grading rides the existing level profile
     * (min 3, hard limit and near-avatar no-trim
     * rules unchanged). */
    public static int thermalFloorFor(int status,
            float headroom) {
        return thermalFloorFor(status, headroom,
                Float.NaN);
    }
    /* BUILD 9.117 moderate-shed review (scan _33:
     * status 2 moderate, headroom hot, floor 2 shed
     * scale to 40, draw 62, avatars 6 and Materials
     * OFF -- level 2 kills materialsEnabled -- while
     * rendering 90 FPS at 8.4 ms; the shed was the
     * problem, not the thermals, and Materials-off
     * also disabled the countertop fallback).
     * Moderate (2) now floors at 1 unless BOTH
     * headroom >= 0.95 AND FPS corroborates distress
     * (fpsRatio < 0.85 of target; NaN = unknown =
     * not corroborated). Light (1) needs headroom
     * >= 0.97 plus the same FPS corroboration.
     * Severe (3) and critical (>=4) shed exactly as
     * 9.116, FPS or not -- that leg exists because
     * the device throttles uncontrolled otherwise. */
    public static int thermalFloorFor(int status,
            float headroom, float fpsRatio) {
        boolean fpsDistress = !Float.isNaN(fpsRatio)
                && fpsRatio < 0.85f;
        if (status >= 4) return 4;
        if (status == 3) return 3;
        if (status == 2) {
            return !Float.isNaN(headroom)
                    && headroom >= 0.95f && fpsDistress
                    ? 2 : 1;
        }
        if (status == 1) {
            return !Float.isNaN(headroom)
                    && headroom >= 0.97f && fpsDistress
                    ? 1 : 0;
        }
        return 0;
    }
    static final int THERMAL_RELEASE_SAMPLES = 5;
    static final long THERMAL_RELEASE_DWELL_MS = 10_000L;
    private int thermalFloor;
    private int thermalCoolSamples;
    private long thermalLastChangeMs;
    public int thermalFloor() { return thermalFloor; }
    /** Returns true when the floor changed. */
    public boolean sampleThermal(int status,
            float headroom, long nowMs) {
        return sampleThermal(status, headroom,
                Float.NaN, nowMs);
    }
    public boolean sampleThermal(int status,
            float headroom, float fpsRatio, long nowMs) {
        publishedThermalStatus = status;
        publishedThermalHeadroom = headroom;
        int target = thermalFloorFor(status, headroom,
                fpsRatio);
        if (target > thermalFloor) {
            thermalFloor = target;
            thermalCoolSamples = 0;
            thermalLastChangeMs = nowMs;
            publishedThermalFloor = thermalFloor;
            return true;
        }
        if (target < thermalFloor) {
            if (++thermalCoolSamples
                    >= THERMAL_RELEASE_SAMPLES
                    && nowMs - thermalLastChangeMs
                        >= THERMAL_RELEASE_DWELL_MS) {
                thermalFloor--;
                thermalCoolSamples = 0;
                thermalLastChangeMs = nowMs;
                publishedThermalFloor = thermalFloor;
                return true;
            }
            return false;
        }
        thermalCoolSamples = 0;
        publishedThermalFloor = thermalFloor;
        return false;
    }
    public static int effectiveLevel(int fpsLevel,
            int thermalFloor, boolean adaptiveEnabled) {
        return effectiveLevel(fpsLevel, thermalFloor,
                adaptiveEnabled, false);
    }
    /* BUILD 9.120 (Nessa fold-in, superseding the
     * 9.117 Adaptive-only rule): Thermal protection
     * is a standalone opt-in toggle
     * (gl_thermal_floor, default OFF). Toggle OFF:
     * no thermal shed of any kind, whatever Adaptive
     * does. Toggle ON + Adaptive OFF: the thermal
     * floor alone grades scale/draw/texture/avatars
     * and decode/fetch backpressure. Toggle ON +
     * Adaptive ON: effective level is max(FPS level,
     * thermal floor). In every combination the
     * GlobalOptions extras (mesh rendering, Materials,
     * glow, clouds, physics, terrain, FXAA, shadows,
     * dynamic lighting, particles, hover text) ride
     * the FPS level only (0 when Adaptive is off), so
     * thermal shed can never touch mesh LOD/detail
     * or the Materials toggle. Exact restore: toggle
     * off or a cool floor returns the FPS level
     * (0 with Adaptive off) and the tick restores
     * user settings. */
    public static int effectiveLevel(int fpsLevel,
            int thermalFloor, boolean adaptiveEnabled,
            boolean thermalEnabled) {
        int base = adaptiveEnabled
                ? clamp(fpsLevel) : 0;
        return thermalEnabled
                ? Math.max(base, clamp(thermalFloor))
                : base;
    }
    /* BUILD 9.117/9.120: immediate floor clear when
     * the Thermal protection toggle turns off -- no
     * hysteresis dwell on a user opt-out. Adaptive
     * state alone no longer clears it. */
    public void clearThermalFloor() {
        thermalFloor = 0;
        thermalCoolSamples = 0;
        publishedThermalFloor = 0;
    }

    private int level;
    private int lowSamples;
    private int highSamples;
    private long lastChangeMs;
    private long graceUntilMs;

    public void reset(long nowMs) {
        level = 0; lowSamples = 0; highSamples = 0;
        lastChangeMs = nowMs; graceUntilMs = nowMs + GRACE_MS;
    }
    public int level() { return level; }
    public void resumeGrace(long nowMs){graceUntilMs=nowMs+GRACE_MS;lowSamples=0;highSamples=0;lastChangeMs=nowMs;}
    public boolean isFloored() { return level > 0; }
    public boolean forceRelease() {
        boolean was = level > 0;
        level = 0; lowSamples = 0; highSamples = 0;
        return was;
    }

    /** Graded profile helpers (relative to user settings). */
    public static int renderScaleFor(int userScale, int level) {
        /* BUILD 9.177 Adaptive audit (scan _32: Adaptive
         * OFF there, level 0; her report is it "doesn't
         * make much difference not like used to"). At
         * her settings (scale 100, draw 64, texture 256,
         * avatars 3, shadows/dynamic lighting already
         * OFF) most levers were already at their floor:
         * textureCapFor floored at 256 = no change at
         * any level, avatarLimitFor at the 3 minimum =
         * no change, shadow/dynamic caps already 0, and
         * render scale is GPU-only while the frame is
         * CPU staging bound (avatar 11-14 ms + opaque
         * 6-14 ms of ~20-31 ms CPU in scan _32; 100->50%
         * scale gave no FPS change in 9.168). Mesh LOD
         * and texture cap sheds are also load-time only:
         * already-loaded meshes/textures keep their
         * tier, so a loaded scene barely changes. The
         * levels that can still bite are steepened:
         * scale L3 60->55, L4 50->40 (the existing 40
         * floor); draw L3 0.50->0.42, L4 0.35->0.28
         * (64 m -> 27/18 m, live frustum cull of opaque
         * staging); texture floor 128 from L3 (256 ->
         * 128 for new decodes). L1/L2 unchanged (9.117
         * moderate-shed lesson); avatars stay 3-16 with
         * the 3 minimum, LOD untouched, thermal extras
         * still ride the FPS level only so thermal can
         * never shed mesh/Materials. */
        double[] f = {1.0, 0.85, 0.72, 0.55, 0.40};
        int v = (int) Math.round(userScale * f[clamp(level)]);
        return Math.max(40, Math.min(userScale, v));
    }
    public static final int MIN_DRAW_DISTANCE = 10;
    public static final int MAX_DRAW_DISTANCE = 512;
    public static int drawDistanceFor(int userDraw, int level) {
        double[] f = {1.0, 0.80, 0.65, 0.42, 0.28}; // 9.177 L3/L4 steepened
        int v = (int) Math.round(userDraw * f[clamp(level)]);
        /* BUILD 9.92: effective Adaptive draw distance is
         * capped to [10, 512] m at every level. */
        return Math.max(MIN_DRAW_DISTANCE,
                Math.min(MAX_DRAW_DISTANCE, v));
    }
    public static int textureCapFor(int userCap, int level) {
        /* BUILD 9.177: floor 128 from level 3 (was 256
         * at every level, a no-op for a 256 user cap). */
        int floor = clamp(level) >= 3 ? 128 : 256;
        int cap = userCap;
        for (int i = 0; i < clamp(level) && cap > floor; i++) {
            cap = Math.max(floor, cap / 2);
        }
        return cap;
    }
    /* BUILD 9.94: Adaptive controls visible avatars instead of
     * LOD. Effective limit grades from the user's setting
     * clamped to [3, 16] at level 0 down to the 3 minimum at
     * level 4; never above the clamped user value, so the
     * creation-sized avatar cache stays valid. Own avatar
     * counts toward the limit (existing draw-list semantics),
     * so 3 = own + 2 full others; over-limit avatars stub. */
    public static final int MIN_AVATARS = 3;
    public static final int MAX_AVATARS = 16;
    public static int avatarLimitFor(int userLimit, int level) {
        int base = Math.max(MIN_AVATARS,
                Math.min(MAX_AVATARS, userLimit));
        double[] f = {1.0, 0.75, 0.50, 0.25, 0.0};
        return MIN_AVATARS + (int) Math.floor(
                (base - MIN_AVATARS) * f[clamp(level)]);
    }
    private static int clamp(int level) {
        return Math.max(0, Math.min(MAX_LEVEL, level));
    }

    public int sample(float realFps, float targetFps, long nowMs) {
        if (!(realFps > 0.0f) || !(targetFps > 0.0f)) return NONE;
        if (nowMs < graceUntilMs) { lowSamples = 0; return NONE; }
        double ratio = realFps / targetFps;
        if (ratio < 0.85 && level < MAX_LEVEL) {
            highSamples = 0;
            int need = ratio < 0.65 ? 1 : 2;
            if (++lowSamples >= need
                    && nowMs - lastChangeMs >= DWELL_MS) {
                int step = ratio < 0.45 ? 2 : 1;
                int before = level;
                level = Math.min(MAX_LEVEL, level + step);
                lowSamples = 0; lastChangeMs = nowMs;
                return before == 0 ? ENGAGE : LEVEL_CHANGED;
            }
            return NONE;
        }
        lowSamples = 0;
        /* BUILD 9.91: recovery >0.90 (was >0.95 = 95% of cap,
         * unreachable under presenter/generation overhead;
         * level pinned). 9.92: 5 samples + release dwell. */
        if (level > 0 && ratio > 0.90) {
            if (++highSamples >= RELEASE_SAMPLES
                    && nowMs - lastChangeMs >= RELEASE_DWELL_MS) {
                level--; highSamples = 0; lastChangeMs = nowMs;
                return level == 0 ? RELEASE : LEVEL_CHANGED;
            }
        } else {
            highSamples = 0;
        }
        return NONE;
    }
}
