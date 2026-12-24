package com.lumiyaviewer.lumiya.ui.render;

import android.content.SharedPreferences;
import com.google.vr.cardboard.VrSettingsProviderContract;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: RenderSettings.kt */
/* JADX INFO: loaded from: classes16.dex */
@Metadata(d1 = {"\u0000\u001a\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0003\u0018\u0000 \b2\u00020\u0001:\u0001\bB\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004R\u0010\u0010\u0005\u001a\u00020\u00068\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0007\u001a\u00020\u00068\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\t"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/render/RenderSettings;", "", "sharedPreferences", "Landroid/content/SharedPreferences;", "(Landroid/content/SharedPreferences;)V", "avatarCountLimit", "", "drawDistance", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class RenderSettings {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    public final int avatarCountLimit;
    public final int drawDistance;
    /* BUILD 62: the two FPS-lever controls ported from the Aurora
     * line (Nessa, 2026-12-07 23:06 MST), read from the same default
     * SharedPreferences as drawDistance / avatarCountLimit and
     * pushed into the GL view from WorldViewActivity.onResume, so
     * they take effect on entering the 3D view. textureSize is the
     * texture decode cap's tier (key gl_texture_size; 256 / 512 /
     * 1024, default 512) — TextureCache reads the same key through
     * GlobalOptions.textureSizeCap, snapped identically.
     * renderScale is the surface render resolution percent (key
     * gl_render_scale; 100 / 85 / 75 / 67 / 50, default 75). */
    public final int renderScale;
    public final int textureSize;
    /* BUILD 7.1: the materials toggle (key gl_materials,
     * default OFF since build 7.6), read from the same
     * preferences as the build-62 controls and pushed into
     * the GL view beside them. GlobalOptions.materialsEnabled
     * mirrors it for the slproto-side application gate. */
    public final boolean materialsEnabled;
    /* BUILD 9.22: the frame-cap control (key gl_frame_cap;
     * 30 / 60 / 0 = display rate, default 30). 30 is the
     * historical hard cap in WorldViewRenderer.onPrepareFrame,
     * so the default path is unchanged; 60 and display are
     * opt-in. Pushed into the GL view from
     * WorldViewActivity.onResume beside render scale. */
    public final int frameCap;
    /* BUILD 9.71: fullbright toggle + glow strength
     * selector (Advanced rendering options). */
    public final boolean fullbrightEnabled;
    public final int glowStrengthLevel;
    public final float glowStrength;
    public final float glowSurfaceGain;
    /* BUILD 9.77: avatar physics toggle + strength selector
     * (Settings -> 3D root, keys avatar_physics /
     * avatar_physics_strength; NOT advanced-dependent --
     * physics is CPU/palette work and runs on every tier).
     * Toggle default ON (Firestorm AvatarPhysics default);
     * strength 0 Off / 1 Low / 2 Default / 3 High scales
     * MaxEffect by 0 / 0.5 / 1 / 1.5. The live path reads
     * GlobalOptions (reloaded on pref change, so the toggle
     * applies immediately in the 3D view); this snapshot
     * mirrors it like fullbright/glow. */
    /* BUILD 9.82 ZeroFG phase 1 presenter toggle (key
     * gl_zerofg_presenter, default OFF). Experimental Vulkan
     * presentation of the same frames 1:1; no generation yet.
     * Pushed from WorldViewActivity.onResume like frame cap. */
    public final boolean zeroFgPresenterEnabled;
    /* BUILD 9.85 ZeroFG phase 2 generation toggle (key
     * gl_zerofg_generation, default OFF). Implies the presenter;
     * real rendering is display-paced while on (9.92). */
    public final boolean zeroFgGenerationEnabled;
    /* BUILD 9.86: generation multiplier selector (key
     * gl_zerofg_multiplier, 2/3/4, default x2) and Adaptive
     * graphics toggle (key gl_adaptive_graphics, default OFF). */
    public final int zeroFgMultiplier;
    public final boolean adaptiveGraphicsEnabled;
    /* BUILD 9.117/9.120: Thermal protection toggle
     * (key gl_thermal_floor, default OFF,
     * device-global like gl_adaptive_graphics).
     * Opt-in and standalone: works with Adaptive
     * on or off when the user enables it; no shed
     * at all while it is off. */
    public final boolean thermalFloorEnabled;
    public final boolean avatarPhysicsEnabled;
    public final int avatarPhysicsStrengthLevel;
    public final float avatarPhysicsStrength;

    /* BUILD 9.96: manual avatar draw limit clamped
     * 1..64. The settings UI is a free number field
     * (default 5, no stated range), so the historical
     * >16 manual values stay allowed; 0/negative/9999
     * no longer reach the draw list or avatar cache.
     * Adaptive grading remains 3..16 on top. */
    /* BUILD 9.97 */ public static int clampDrawDistance(int v) {
        return v < 10 ? 10 : (v > 512 ? 512 : v);
    }
    public static int clampAvatarCountLimit(int v) {
        return v < 1 ? 1 : (v > 64 ? 64 : v);
    }

    @JvmStatic
    public static final int parseIntSetting(String str, int i) {
        return INSTANCE.parseIntSetting(str, i);
    }

    public RenderSettings(SharedPreferences sharedPreferences) {
        Intrinsics.checkNotNullParameter(sharedPreferences, "sharedPreferences");
        this.drawDistance = clampDrawDistance(INSTANCE.parseIntSetting(sharedPreferences.getString("drawDistance", "20"), 20)); /* BUILD 9.97: unclamped pref could set 1m far plane */
        this.avatarCountLimit = clampAvatarCountLimit(INSTANCE.parseIntSetting(sharedPreferences.getString("avatarCountLimit", "12"), 12));
        this.textureSize = snapTextureSize(INSTANCE.parseIntSetting(sharedPreferences.getString("gl_texture_size", "512"), 512));
        this.renderScale = snapRenderScale(INSTANCE.parseIntSetting(sharedPreferences.getString("gl_render_scale", "75"), 75));
        this.materialsEnabled = sharedPreferences.getBoolean("gl_materials", false);
        this.frameCap = snapFrameCap(INSTANCE.parseIntSetting(sharedPreferences.getString("gl_frame_cap", "30"), 30));
        this.fullbrightEnabled = sharedPreferences.getBoolean("gl_fullbright", true);
        this.glowStrengthLevel = snapGlowStrength(INSTANCE.parseIntSetting(sharedPreferences.getString("gl_glow_strength", "2"), 2));
        this.glowStrength = glowStrengthValue(this.glowStrengthLevel);
        this.glowSurfaceGain = glowSurfaceGain(this.glowStrengthLevel);
        this.zeroFgPresenterEnabled = sharedPreferences.getBoolean("gl_zerofg_presenter", false);
        this.zeroFgGenerationEnabled = sharedPreferences.getBoolean("gl_zerofg_generation", false);
        this.zeroFgMultiplier = snapZeroFgMultiplier(INSTANCE.parseIntSetting(sharedPreferences.getString("gl_zerofg_multiplier", "2"), 2));
        this.adaptiveGraphicsEnabled = sharedPreferences.getBoolean("gl_adaptive_graphics", false);
        this.thermalFloorEnabled = sharedPreferences.getBoolean("gl_thermal_floor", false);
        this.avatarPhysicsEnabled = sharedPreferences.getBoolean("avatar_physics", true);
        this.avatarPhysicsStrengthLevel = snapPhysicsStrength(INSTANCE.parseIntSetting(sharedPreferences.getString("avatar_physics_strength", "2"), 2));
        this.avatarPhysicsStrength = physicsStrengthValue(this.avatarPhysicsStrengthLevel);
    }

    /* BUILD 62: snap a stored texture-size value to the control's
     * tiers; anything else (hand-edited prefs, older values) falls
     * back to the 512 default. Mirrors AuroraSceneFeed's
     * textureTierPref snapping on the Aurora line. */
    public static int snapTextureSize(int v) {
        return (v == 256 || v == 512 || v == 1024) ? v : 512;
    }

    /* BUILD 62: snap a stored render-scale value to the control's
     * steps; anything else falls back to the 75 default. Mirrors
     * AuroraSceneFeed's renderScalePref snapping. */
    public static int snapRenderScale(int v) {
        return (v == 50 || v == 67 || v == 75 || v == 85 || v == 100) ? v : 75;
    }

    /* BUILD 9.22: snap a stored frame-cap value to the
     * control's steps (30 / 60 / 0 = display rate); anything
     * else falls back to the 30 default. */
    /* BUILD 9.71: glow selector levels mirror the
     * Firestorm graphics glow control (0..3, default 2);
     * values are Firestorm RenderGlowStrength scale
     * (default 0.325 additive). */
    public static int snapGlowStrength(int v) {
        return (v >= 0 && v <= 3) ? v : 2;
    }

    public static float glowStrengthValue(int level) {
        switch (snapGlowStrength(level)) {
            case 0: return 0.0f;
            case 1: return 0.16f;
            case 3: return 0.65f;
            default: return 0.325f;
        }
    }

    /* BUILD 9.77 glow fix: in-surface gain for the same
     * selector. 9.71 staged uGlow = TE glow x
     * glowStrengthValue, but 0.325 is Firestorm's per-blur-
     * pass halo strength, applied there to an unscaled
     * glow source (alpha = texel.a x glow); multiplying
     * the TE value by it in-surface staged a typical
     * glow 0.2 face at 0.065 -- invisible, per her verdict
     * (fullbright works, glow doesn't). Until the halo
     * pass lands, the selector drives this surface gain:
     * Off 0 / Low 0.5 / Default 1.0 (TE value at full
     * strength) / High 2.0. glowStrengthValue above is
     * retained unchanged for the future halo blur. */
    public static float glowSurfaceGain(int level) {
        switch (snapGlowStrength(level)) {
            case 0: return 0.0f;
            case 1: return 0.5f;
            case 3: return 2.0f;
            default: return 1.0f;
        }
    }

    /* BUILD 9.77: physics strength selector levels
     * (0..3, default 2); values scale MaxEffect. */
    public static int snapPhysicsStrength(int v) {
        return (v >= 0 && v <= 3) ? v : 2;
    }

    public static float physicsStrengthValue(int level) {
        switch (snapPhysicsStrength(level)) {
            case 0: return 0.0f;
            case 1: return 0.5f;
            case 3: return 1.5f;
            default: return 1.0f;
        }
    }

    public static int snapFrameCap(int v) {
        return (v == 30 || v == 60 || v == 0) ? v : 30;
    }

    /* BUILD 9.87: effective cap includes generation real caps
     * 20 (x3) / 15 (x4). The renderer setter previously ran
     * effectiveFrameCap() through snapFrameCap, snapping 20/15
     * back to 30: x3/x4 rendered real 30 and attempted 90/120
     * presents/s, and the FPS counter read 30. Persisted pref
     * parsing still uses snapFrameCap (30/60/display only). */
    public static int snapEffectiveFrameCap(int v) {
        // BUILD 9.92: display-paced generation real caps are
        // displayHz/2 (45 at 90 Hz, 60 at 120 Hz, 72 at 144 Hz),
        // so any sane cap in [15, 120] survives the setter.
        return (v == 0 || (v >= 15 && v <= 120)) ? v : 30;
    }

    /* BUILD 9.92 heat fix: x2 generation real-rate pacing.
     * 9.89 uncapped generation entirely (her "as much FPS as
     * we can get"), so real rendering ran to the hidden GL
     * surface's vsync -- panel rate, up to 120/s on the S24 --
     * while the FIFO presenter can only consume real frames
     * at panel/2 when generating (gen+real pairs). The surplus
     * real frames were fully rendered, then dropped at the
     * ring: pure GPU/CPU heat, and with the heat detector off
     * (9.91) nothing throttled it. Pace real rendering to
     * displayHz/2 so presented x2 still targets the full
     * panel rate (max FPS) with no rendered-then-dropped
     * frames. Unknown refresh rate fails open to uncapped. */
    public static int generationRealCap(float displayHz) {
        if (!(displayHz >= 30.0f) || displayHz > 480.0f) return 0;
        return Math.max(15, Math.round(displayHz / 2.0f));
    }

    public static int snapZeroFgMultiplier(int v) {
        // BUILD 9.88: x3/x4 removed. On device they presented only
        // x2 (8->16) while halving the real rate and heating the
        // phone; x2 is the only supported multiplier. Stored x3/x4
        // prefs snap to x2.
        return 2;
    }

    /* BUILD 9.88 thermal guard seams. Android thermal status:
     * 0 none, 1 light, 2 moderate, 3 severe, 4 critical+.
     * Generation pixel cap bounds engine GPU cost (it previously
     * ran at full render resolution); moderate heat lowers it
     * further, severe suspends generation (1:1 presenter). */
    public static int generationPixelCap(int thermalStatus) {
        return thermalStatus >= 2 ? 450000 : 750000;
    }
    public static boolean thermalSuspendsGeneration(int thermalStatus) {
        return thermalStatus >= 3;
    }
    public static int[] generationDims(int w, int h, int thermalStatus) {
        long cap = generationPixelCap(thermalStatus);
        long px = (long) w * h;
        if (px <= cap) return new int[]{w, h};
        double s = Math.sqrt((double) cap / px);
        int gw = Math.max(64, (int) (w * s) & ~1);
        int gh = Math.max(64, (int) (h * s) & ~1);
        return new int[]{gw, gh};
    }

    /* BUILD 9.85/9.86: frame generation wants a stable real rate;
     * while generation is on the real cap is 60/multiplier
     * (x2=30, x3=20, x4=15) so presented targets ~60 regardless
     * of the frame-cap setting (restored when off). */
    /* Adaptive grading target is decoupled from the cap ceiling:
     * generation grades against 30 real FPS (9.88 semantics), not
     * the uncapped ceiling, or it would pin at max level. */
    public float adaptiveTargetFps() {
        if (zeroFgGenerationEnabled) return 30.0f;
        return frameCap == 0 ? 60.0f : (float) frameCap;
    }
    public int effectiveFrameCap(float displayHz) {
        // BUILD 9.92: generation is display-paced, not capped
        // below the panel: real cap = displayHz/2, presented
        // x2 targets the full panel rate (above 60 on capable
        // panels, per 9.89 direction) without rendering real
        // frames the presenter must drop.
        return zeroFgGenerationEnabled
                ? generationRealCap(displayHz) : frameCap;
    }

    /* BUILD 9.22: the minimum frame interval the render
     * thread paces to for a cap. 30 keeps the historical
     * 33 ms exactly; 60 paces to 16 ms and lets vsync at
     * swap time settle the true 60 Hz; 0 (display) imposes
     * no sleep limiter at all -- eglSwapBuffers vsync is
     * the only pacing, so high-refresh panels run at their
     * own rate. Sleep is only ever a limiter, never a
     * busy-wait. */
    public static long frameIntervalMs(int cap) {
        // Historical tiers exact: 30->33, 60->16, 20->50, 15->66.
        // BUILD 9.92: display-paced generation caps (45, 72, ...)
        // pace at round(1000/cap); off-range caps pace as 30.
        if (cap == 0) return 0L;
        if (cap == 30) return 33L;
        if (cap == 60) return 16L;
        if (cap == 20) return 50L;
        if (cap == 15) return 66L;
        if (cap > 15 && cap <= 120) return Math.round(1000.0 / cap);
        return 33L;
    }

    /* BUILD 9.22: how long onPrepareFrame sleeps given the
     * elapsed time since the previous frame start. At the
     * default cap this is the historical expression exactly
     * (elapsed < 33 ? 33 - elapsed : 0). */
    public static long frameSleepMs(long elapsedMs, int cap) {
        long interval = frameIntervalMs(cap);
        return elapsedMs < interval ? interval - elapsedMs : 0L;
    }

    /* BUILD 9.81: monotonic deadline pacing. The old
     * code slept to the cap then stamped the PRE-sleep
     * time, so at cap 30 presented intervals alternated
     * ~33/16.7 ms (~40 FPS displayed, uneven cadence)
     * and sagged through the 30s under load -- the
     * reported 25-40 bracket. Deadline = previous
     * deadline + interval; if we are already past it
     * (heavy frame / hitch), rebase to now instead of
     * bursting to catch up. Cap 0 = no limiter. */
    public static long frameDeadlineNs(long prevDeadlineNs,
            long nowNs, int cap) {
        long interval = frameIntervalMs(cap) * 1000000L;
        if (interval <= 0L) {
            return nowNs;
        }
        long next = prevDeadlineNs + interval;
        return next > nowNs ? next : nowNs;
    }

    public static long frameSleepNs(long deadlineNs, long nowNs) {
        return deadlineNs > nowNs ? deadlineNs - nowNs : 0L;
    }

    /* BUILD 62: one axis of the fixed surface size for a view
     * size at a render-scale percent (rounded, at least 1) — the
     * arithmetic WorldSurfaceView fixes the surface with. It
     * lives here, not in the view, so the rig can prove it
     * without loading the Android view hierarchy
     * (GlPerfControlsTest). */
    public static int scaledSurfaceSize(int viewSize, int percent) {
        return Math.max(1, Math.round(viewSize * percent / 100.0f));
    }

    /* BUILD 63: the compensation factor for text drawn into the
     * scaled surface (name tags, floating/hover text). At scale p%
     * the surface holds p% of the view's pixels per axis and the
     * compositor magnifies it by 100/p on presentation, so a text
     * quad's extent is multiplied by p/100 and its PRESENTED size
     * is unchanged. At 100 this is exactly 1.0f, so the 100% path
     * is bit-identical to builds 61/62. */
    public static float textScaleFactor(int percent) {
        return percent / 100.0f;
    }

    /* BUILD 63: one axis of a text quad's extent in the renderer's
     * -1..1 clip space for a texture of texSize px against a
     * viewport of viewportSize px, compensated by factor -- the
     * arithmetic DrawableHoverText.GLDraw uses, kept here so the
     * rig can prove it without the GL stack
     * (TextScaleCompensationTest). With factor 1.0f this is the
     * build 61/62 expression exactly (x * 1.0f == x in IEEE754). */
    public static float textExtent(int texSize, int viewportSize, float factor) {
        return (texSize * 2.0f * factor) / viewportSize;
    }

    /* JADX INFO: compiled from: RenderSettings.kt */
    @Metadata(d1 = {"\u0000\u001a\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u001a\u0010\u0003\u001a\u00020\u00042\b\u0010\u0005\u001a\u0004\u0018\u00010\u00062\u0006\u0010\u0007\u001a\u00020\u0004H\u0007¨\u0006\b"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/render/RenderSettings$Companion;", "", "()V", "parseIntSetting", "", VrSettingsProviderContract.SETTING_VALUE_KEY, "", "default", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final int parseIntSetting(String value, int i) {
            Integer intOrNull;
            return (value == null || (intOrNull = StringsKt.toIntOrNull(value)) == null) ? i : intOrNull.intValue();
        }
    }
}
