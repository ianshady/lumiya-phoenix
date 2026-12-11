package com.lumiyaviewer.lumiya.render.avatar;

/* BUILD 9.0-diag (voice-indicator-spec.md SS1.4 / SS5.3):
   the per-avatar speaking-wave state machine, a pure-Java
   port of LLVoiceVisualizer's wave bookkeeping
   (llvoicevisualizer.cpp, constants from
   llvoiceclient.cpp:48-53). No Android, no GL -- the rig
   drives it directly and VoiceIndicatorDraw reads it.

   The reference refreshes slots 0..level while speaking
   (slot 0 is the dot's own slot; its extents are zero, so
   only slots 1..6 ever show), sets each refreshed slot's
   opacity to 1 and restarts its fade clock, grows every
   live slot's expansion by (1 + EXPANSION_RATE * dt *
   amplitude * WAVE_MOTION_RATE) resetting past
   EXPANSION_MAX, and fades unrefreshed slots linearly to
   zero over FADE_OUT_DURATION. Stopping speech zeroes the
   amplitude (setStopSpeaking), so expansion freezes while
   the fade runs out.

   One deliberate deviation from the literal C++: the
   level fraction is clamped below at 0 as well as above
   at 1. The C++ clamps above only, which by truncation
   yields level 0 (no visible wave) for amplitude <= 0.1;
   the spec's worked fixtures (SS3.6, SS5.7) fix quiet
   speech at level 1, and clamping makes the boundary
   deterministic instead of float-truncation-dependent. */
public final class VoiceIndicatorState {
    public static final int NUM_WAVES = 7;
    public static final float DOT_HALF_EXTENT = 0.05f;
    public static final float DOT_OPACITY = 0.7f;
    public static final float HEIGHT_ABOVE_HEAD = 0.3f;
    public static final float WAVE_WIDTH_SCALE = 0.03f;
    public static final float WAVE_HEIGHT_SCALE = 0.02f;
    public static final float GREEN_THRESHOLD = 0.2f;
    public static final float OVERDRIVEN_LEVEL = 0.7f;
    public static final float BASE_BRIGHTNESS = 0.7f;
    private static final float FADE_OUT_DURATION = 0.4f;
    private static final float EXPANSION_RATE = 1.0f;
    private static final float EXPANSION_MAX = 1.5f;
    private static final float WAVE_MOTION_RATE = 1.5f;

    private boolean speaking;
    private float amplitude;
    private int level;
    private double timeSec;
    private final boolean[] waveActive = new boolean[NUM_WAVES];
    private final float[] waveOpacity = new float[NUM_WAVES];
    private final float[] waveExpansion = new float[NUM_WAVES];
    private final double[] waveFadeStart = new double[NUM_WAVES];

    public VoiceIndicatorState() {
        for (int i = 0; i < NUM_WAVES; i++) {
            this.waveExpansion[i] = 1.0f;
        }
    }

    /* The reference's level: 1 + (int)(fraction * 5) with
       fraction = (amp - 0.2) / (0.7 - 0.2) clamped to
       [0, 1] (see the class comment for the lower clamp). */
    public static int levelForAmplitude(float amp) {
        float fraction = (amp - GREEN_THRESHOLD) / (OVERDRIVEN_LEVEL - GREEN_THRESHOLD);
        if (fraction > 1.0f) {
            fraction = 1.0f;
        }
        if (fraction < 0.0f) {
            fraction = 0.0f;
        }
        return 1 + (int) (fraction * (NUM_WAVES - 2));
    }

    /* The reference's wave colour: grey below the green
       threshold, a grey-to-green ramp up to full scale
       (the ramp's denominator is 1.0 - GREEN_THRESHOLD,
       not the overdrive level -- llvoicevisualizer.cpp),
       solid red at and above the overdrive level. */
    public static float[] colorForAmplitude(float amp) {
        if (amp >= OVERDRIVEN_LEVEL) {
            return new float[]{1.0f, 0.2f, 0.2f};
        }
        if (amp < GREEN_THRESHOLD) {
            return new float[]{BASE_BRIGHTNESS, BASE_BRIGHTNESS, BASE_BRIGHTNESS};
        }
        float f = (amp - GREEN_THRESHOLD) / (1.0f - GREEN_THRESHOLD);
        return new float[]{
                BASE_BRIGHTNESS - f * BASE_BRIGHTNESS,
                BASE_BRIGHTNESS + f * (1.0f - BASE_BRIGHTNESS),
                BASE_BRIGHTNESS - f * BASE_BRIGHTNESS};
    }

    /* Feed one frame's voice state, then advance. Mirrors
       the reference's call pattern: start/amplitude/stop
       (stop zeroes the amplitude) followed by render(). */
    public void update(boolean speakingNow, float amp, float dtSeconds) {
        this.speaking = speakingNow;
        this.amplitude = speakingNow ? amp : 0.0f;
        if (dtSeconds < 0.0f) {
            dtSeconds = 0.0f;
        }
        if (dtSeconds > 0.25f) {
            dtSeconds = 0.25f;
        }
        this.timeSec += dtSeconds;
        if (this.speaking) {
            this.level = levelForAmplitude(this.amplitude);
            for (int i = 0; i <= this.level && i < NUM_WAVES; i++) {
                this.waveActive[i] = true;
                this.waveOpacity[i] = 1.0f;
                this.waveFadeStart[i] = this.timeSec;
            }
        }
        for (int i = 0; i < NUM_WAVES; i++) {
            if (!this.waveActive[i]) {
                continue;
            }
            float fade = (float) ((this.timeSec - this.waveFadeStart[i]) / FADE_OUT_DURATION);
            this.waveOpacity[i] = 1.0f - fade;
            if (this.waveOpacity[i] < 0.0f) {
                this.waveOpacity[i] = 0.0f;
                this.waveActive[i] = false;
                this.waveFadeStart[i] = this.timeSec;
            }
            this.waveExpansion[i] *= 1.0f + EXPANSION_RATE * dtSeconds * (this.amplitude * WAVE_MOTION_RATE);
            if (this.waveExpansion[i] > EXPANSION_MAX) {
                this.waveExpansion[i] = 1.0f;
            }
        }
    }

    public void reset() {
        this.speaking = false;
        this.amplitude = 0.0f;
        this.level = 0;
        for (int i = 0; i < NUM_WAVES; i++) {
            this.waveActive[i] = false;
            this.waveOpacity[i] = 0.0f;
            this.waveExpansion[i] = 1.0f;
            this.waveFadeStart[i] = this.timeSec;
        }
    }

    public boolean isSpeaking() {
        return this.speaking;
    }

    public float getAmplitude() {
        return this.amplitude;
    }

    public int getLevel() {
        return this.level;
    }

    public boolean isWaveActive(int slot) {
        return this.waveActive[slot];
    }

    public float getWaveOpacity(int slot) {
        return this.waveOpacity[slot];
    }

    public float getWaveExpansion(int slot) {
        return this.waveExpansion[slot];
    }

    /* Slots 1..6 currently worth a quad. */
    public int visibleWaveCount() {
        int n = 0;
        for (int i = 1; i < NUM_WAVES; i++) {
            if (this.waveActive[i] && this.waveOpacity[i] > 0.0f) {
                n++;
            }
        }
        return n;
    }

    /* The draw decision, pure: how many quads this state
       puts on screen for a present participant (the dot
       plus the live waves). DrawableAvatar.DrawVoiceIndicator
       applies the outer gates (pref, self, presence,
       GL20) before consulting the state; the rig grades
       the whole chain through this count. */
    public static int plannedQuads(boolean prefOn, boolean isSelf, boolean present, VoiceIndicatorState state) {
        if (!prefOn || isSelf || !present || state == null) {
            return 0;
        }
        return 1 + state.visibleWaveCount();
    }
}
