package com.lumiyaviewer.lumiya.ui.render;

/* BUILD 9.95: frame-generation payoff guard, extracted
 * as a pure state machine so the rig can prove
 * sustain/pause/retry without flap.
 *
 * Why (Nessa, 9.94): "FG keeps timing out cant keep up"
 * -- the 9.88 guard paused generation after only 3
 * polls (6 s) under 15 real FPS, toasted LONG, retried
 * at full cost after 60 s, and repeated every ~66 s in
 * a busy place. That is flap, not protection: a rez
 * burst or Adaptive still grading down trips it, and
 * the retry re-adds the full generation cost that
 * helped drag the rate under.
 *
 * This guard keeps the protection (heat detector stays
 * OFF per 9.91; this is the only automatic FG pause)
 * but changes its shape:
 *  - longer sustain: 10 low polls (20 s at the 2 s
 *    poll) under 15 real FPS before pausing, so
 *    transients and Adaptive step-downs ride through;
 *  - hysteresis: 15-18 FPS decays the low count
 *    instead of resetting it, >= 18 resets it, so the
 *    boundary cannot flap either way;
 *  - startup/retry grace: 10 s after generation
 *    (re)starts, low readings are ignored while the
 *    1 s presented-FPS window refills (mis-measure
 *    guard: the window mixes paused 1:1 presents);
 *  - backoff: pauses escalate 60 s -> 180 s -> 300 s
 *    (cap), resetting only after 30 s sustained
 *    healthy (>= 20 FPS);
 *  - graded retry: resume at reduced generation
 *    resolution (native status 2, the old thermal
 *    "moderate" tier -- driven by this guard only,
 *    never by the Android thermal detector), stepping
 *    back to full (0) after 5 healthy polls; a relapse
 *    at reduced cost pauses with the next backoff;
 *  - quiet: toast at most once per 10 minutes;
 *    pauses/resumes otherwise only log.
 *
 * Status values are the native setThermalStatus tiers:
 * 0 full generation, 2 reduced resolution, 3 suspended
 * (1:1). Pure: no Android types, clock injected. */
public final class PayoffGuard {
    public static final int ACTION_NONE = 0;
    public static final int ACTION_PAUSED = 1;
    public static final int ACTION_RESUMED_REDUCED = 2;
    public static final int ACTION_BACK_TO_FULL = 3;

    static final float LOW_FPS = 15.0f;
    static final float CLEAR_FPS = 18.0f;
    static final float HEALTHY_FPS = 20.0f;
    static final int LOW_POLLS_TO_PAUSE = 10;
    static final int HEALTHY_POLLS_TO_FULL = 5;
    static final int HEALTHY_POLLS_TO_RESET_BACKOFF = 15;
    static final long GRACE_MS = 10000;
    static final long TOAST_QUIET_MS = 600000;
    static final long[] PAUSE_MS = {60000, 180000, 300000};

    private int status; // 0 full, 2 reduced, 3 suspended
    private int lowPolls;
    private int healthyPolls;
    private int pauseStage;
    private long graceUntilMs;
    private long pauseUntilMs;
    private long lastToastMs = Long.MIN_VALUE / 2;
    private boolean started;

    public int status() {
        return status;
    }

    public boolean suspended() {
        return status == 3;
    }

    /* Generation (re)started or config changed: fresh
     * sustain count + grace, backoff forgotten. */
    public void reset(long nowMs) {
        status = 0;
        lowPolls = 0;
        healthyPolls = 0;
        pauseStage = 0;
        graceUntilMs = nowMs + GRACE_MS;
        pauseUntilMs = 0;
        started = true;
    }

    /* One 2 s poll. Returns an ACTION_*; toastDue()
     * says whether a PAUSED action may toast. */
    public int sample(long nowMs, boolean activeGeneration,
            float realFps) {
        if (!activeGeneration) {
            started = false;
            status = 0;
            lowPolls = 0;
            healthyPolls = 0;
            return ACTION_NONE;
        }
        if (!started) {
            reset(nowMs);
            return ACTION_NONE;
        }
        if (status == 3) {
            if (nowMs >= pauseUntilMs) {
                status = 2;
                lowPolls = 0;
                healthyPolls = 0;
                graceUntilMs = nowMs + GRACE_MS;
                return ACTION_RESUMED_REDUCED;
            }
            return ACTION_NONE;
        }
        if (nowMs < graceUntilMs || !(realFps > 1.0f)) {
            return ACTION_NONE;
        }
        if (realFps < LOW_FPS) {
            healthyPolls = 0;
            if (++lowPolls >= LOW_POLLS_TO_PAUSE) {
                lowPolls = 0;
                status = 3;
                long pause = PAUSE_MS[Math.min(pauseStage,
                        PAUSE_MS.length - 1)];
                pauseStage = Math.min(pauseStage + 1,
                        PAUSE_MS.length - 1);
                pauseUntilMs = nowMs + pause;
                return ACTION_PAUSED;
            }
            return ACTION_NONE;
        }
        if (realFps >= CLEAR_FPS) {
            lowPolls = 0;
        } else {
            lowPolls = Math.max(0, lowPolls - 2);
        }
        if (realFps >= HEALTHY_FPS) {
            healthyPolls++;
            if (healthyPolls >= HEALTHY_POLLS_TO_RESET_BACKOFF) {
                pauseStage = 0;
            }
            if (status == 2
                    && healthyPolls >= HEALTHY_POLLS_TO_FULL) {
                status = 0;
                return ACTION_BACK_TO_FULL;
            }
        } else {
            healthyPolls = 0;
        }
        return ACTION_NONE;
    }

    /* Toast at most once per TOAST_QUIET_MS; the first
     * pause of a session always may toast. */
    public boolean toastDue(long nowMs) {
        if (nowMs - lastToastMs >= TOAST_QUIET_MS) {
            lastToastMs = nowMs;
            return true;
        }
        return false;
    }

    public long pauseUntilMs() {
        return pauseUntilMs;
    }
}
