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
    public static void publish(int lvl,int scale,int draw,int tex,float fps,float target){publish(lvl,scale,draw,tex,fps,target,publishedAvatars);}
    public static void publish(int lvl,int scale,int draw,int tex,float fps,float target,int avatars){publishedLevel=lvl;publishedScale=scale;publishedDraw=draw;publishedTexture=tex;publishedFps=fps;publishedTarget=target;publishedAvatars=avatars;}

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
        double[] f = {1.0, 0.85, 0.72, 0.60, 0.50};
        int v = (int) Math.round(userScale * f[clamp(level)]);
        return Math.max(40, Math.min(userScale, v));
    }
    public static final int MIN_DRAW_DISTANCE = 10;
    public static final int MAX_DRAW_DISTANCE = 512;
    public static int drawDistanceFor(int userDraw, int level) {
        double[] f = {1.0, 0.80, 0.65, 0.50, 0.35};
        int v = (int) Math.round(userDraw * f[clamp(level)]);
        /* BUILD 9.92: effective Adaptive draw distance is
         * capped to [10, 512] m at every level. */
        return Math.max(MIN_DRAW_DISTANCE,
                Math.min(MAX_DRAW_DISTANCE, v));
    }
    public static int textureCapFor(int userCap, int level) {
        int cap = userCap;
        for (int i = 0; i < clamp(level) && cap > 256; i++) {
            cap = Math.max(256, cap / 2);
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
