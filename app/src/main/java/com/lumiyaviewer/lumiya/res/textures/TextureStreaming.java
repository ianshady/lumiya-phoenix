package com.lumiyaviewer.lumiya.res.textures;

import com.lumiyaviewer.lumiya.GlobalOptions;
import com.lumiyaviewer.lumiya.res.executors.Startable;
import com.lumiyaviewer.lumiya.res.executors.StartingExecutor;
import java.util.concurrent.atomic.AtomicLong;

/**
 * BUILD 9.127: texture streaming / decode limits.
 * BUILD 9.128: work-conserving fix after Nessa's
 * 9.127 verdict (streaming did not help, FPS dropped)
 * and the ElvenMyst scan: gateActive=2 of 4 with 215
 * waiting (reserved slots idle while far work held,
 * halving decode throughput), deferred=544,787 and
 * starved=14,659 against queued=2,996 (counters on
 * speculative per-candidate hook evaluations under
 * the gate lock), uploadReordered=11/2756,
 * upgraded=0.
 *
 * 9.128 policy, evaluated ONCE per gate pass as an
 * immutable snapshot (StartingExecutor does the
 * selection with cheap arithmetic; no per-candidate
 * hook, no active-set rescan, no synchronized weak
 * set):
 * - Far/unseen (priority >= 6) concurrent work is
 *   capped at half the decode threads ONLY while
 *   near/high-need work is waiting. With no near
 *   demand waiting, far work borrows idle reserved
 *   slots (counted borrowed): a decode slot never
 *   idles solely due to reservation. Near work wins
 *   every contested slot and gets the next freed
 *   slot, never queues behind a far burst.
 * - Adaptive level >= 2 or thermal shed >= 2 caps
 *   TOTAL gate concurrency explicitly at
 *   maxConcurrent-1 (floor 1, counted pressureHeld
 *   for distinct far requests held by it) and the
 *   far cap at 1 -- pressure pacing without idle
 *   reservation. Thermal gate-slot shrinking
 *   (9.116) and mesh/Materials rules are untouched.
 * - Aging floor: far waiting >= AGED_ADMIT_MS may
 *   pass the far cap even with near waiting, paced
 *   to one concurrent aged admission per gate
 *   (counted starved on the actual admission), so
 *   it never starves and never thunders.
 * - Need growth: a request seen far while waiting
 *   and admitted after its live priority rose out
 *   of the far class counts upgraded (walk-up).
 *   The progressive low->HQ phase counts separately
 *   as hqUpgraded.
 * - Counters fire only on real transitions of
 *   distinct requests; hookEvals counts policy
 *   snapshots (one per gate pass) so scan inflation
 *   is visible if it ever returns.
 *
 * Decode size is NOT reduced: every admitted texture
 * decodes at the exact 9.126 tier, nothing is left
 * permanently blurry, no cache artifact changes, the
 * ETC2/ASTC alpha gate is untouched. Toggle
 * gl_texture_streaming, default ON, read live. OFF:
 * disabled policy = exact 9.126 gate selection,
 * upload queue order and completion budget.
 */
public final class TextureStreaming {
    private TextureStreaming() {
    }

    public static final int FAR_PRIORITY = 6;
    public static final long AGED_ADMIT_MS = 20_000L;

    public static final AtomicLong queued = new AtomicLong();
    public static final AtomicLong deferred = new AtomicLong();
    public static final AtomicLong decoded = new AtomicLong();
    public static final AtomicLong upgraded = new AtomicLong();
    public static final AtomicLong hqUpgraded =
            new AtomicLong();
    public static final AtomicLong starved = new AtomicLong();
    public static final AtomicLong borrowed = new AtomicLong();
    public static final AtomicLong pressureHeld =
            new AtomicLong();
    public static final AtomicLong hookEvals =
            new AtomicLong();
    public static final AtomicLong uploaded = new AtomicLong();
    public static final AtomicLong uploadReordered =
            new AtomicLong();

    private static final int DECODE_THREADS =
            TextureCache.decodeThreadsForCores(Runtime
                    .getRuntime().availableProcessors());

    public static boolean enabled() {
        try {
            return GlobalOptions.INSTANCE.getInstance()
                    .textureStreamingEnabled;
        } catch (Throwable t) {
            return true;
        }
    }

    public static boolean isFar(int priority) {
        return priority >= FAR_PRIORITY;
    }

    public static boolean pressured(int adaptiveLevel,
            int thermalShedLevel) {
        return adaptiveLevel >= 2 || thermalShedLevel >= 2;
    }

    /** Far cap while near work waits: half the decode
     *  threads (S24: 2 of 4), 1 under pressure. Floor
     *  1: far work always progresses. With no near
     *  work waiting the cap does not idle slots --
     *  far work borrows (see mayAdmitFar). */
    public static int farCap(int decodeThreads,
            int adaptiveLevel, int thermalShedLevel) {
        if (pressured(adaptiveLevel, thermalShedLevel)) {
            return 1;
        }
        return Math.max(1, decodeThreads / 2);
    }

    /** Explicit TOTAL gate concurrency. Unpressured:
     *  every slot (work-conserving). Pressured: one
     *  slot held back deliberately to save FPS/heat,
     *  floor 1 -- never reservation-idle. */
    public static int totalCap(int maxConcurrent,
            int adaptiveLevel, int thermalShedLevel) {
        if (pressured(adaptiveLevel, thermalShedLevel)) {
            return Math.max(1, maxConcurrent - 1);
        }
        return Math.max(1, maxConcurrent);
    }

    public static boolean agedAdmit(long waitMs) {
        return waitMs >= AGED_ADMIT_MS;
    }

    /** Pure far-admission verdict mirroring the gate
     *  selection: within cap, or borrowing an idle
     *  slot with no near demand waiting, or the paced
     *  aging floor (one aged admission at a time). */
    public static boolean mayAdmitFar(boolean enabled,
            int farActive, int cap, int nearWaiting,
            long waitMs, int agedActive) {
        if (!enabled) return true;
        if (farActive < Math.max(1, cap)) return true;
        if (nearWaiting == 0) return true;
        return agedAdmit(waitMs) && agedActive < 1;
    }

    /** Per-frame GL completion budget tightening under
     *  pressure (Adaptive graded or thermal shed >=2).
     *  Returns {maxDone, maxNs}; unpressured and toggle
     *  OFF return the exact 9.126 budget. At least one
     *  completion always runs (GLAsyncLoadQueue), so
     *  this paces, never stalls. */
    public static long[] completionBudget(boolean enabled,
            boolean responsive, int adaptiveLevel,
            int thermalShedLevel) {
        boolean pressure = enabled
                && (adaptiveLevel > 0
                    || thermalShedLevel >= 2);
        if (responsive) {
            return pressure
                    ? new long[]{12L, 1_500_000L}
                    : new long[]{16L, 2_000_000L};
        }
        return pressure
                ? new long[]{24L, 3_000_000L}
                : new long[]{48L, 4_000_000L};
    }

    /* BUILD 9.137: same budget packed into one long
     * (count << 32 | nanos), no per-frame array.
     * Rig seam asserts equality with the array form
     * for every input combination. */
    public static long completionBudgetPacked9137(
            boolean enabled, boolean responsive,
            int adaptiveLevel, int thermalShedLevel) {
        boolean pressure = enabled
                && (adaptiveLevel > 0
                    || thermalShedLevel >= 2);
        if (responsive) {
            return pressure
                    ? (12L << 32) | 1_500_000L
                    : (16L << 32) | 2_000_000L;
        }
        return pressure
                ? (24L << 32) | 3_000_000L
                : (48L << 32) | 4_000_000L;
    }

    public static void noteQueued() {
        if (enabled()) queued.incrementAndGet();
    }
    public static void noteDecoded() {
        if (enabled()) decoded.incrementAndGet();
    }
    /** Low-quality intermediate upgraded to the HQ
     *  decode (existing progressive phase completing).
     *  Separate from need-growth upgraded. */
    public static void noteUpgraded() {
        if (enabled()) hqUpgraded.incrementAndGet();
    }
    /** One texture actually GL-loaded (callers fire
     *  after GLLoad, not on a speculative pick). */
    public static void noteUploaded() {
        if (enabled()) uploaded.incrementAndGet();
    }
    public static void noteUploadReordered() {
        if (enabled()) uploadReordered.incrementAndGet();
    }

    private static int adaptiveLevel() {
        try {
            return GlobalOptions.INSTANCE.getInstance()
                    .adaptiveLevel;
        } catch (Throwable ignored) {
            return 0;
        }
    }

    public static String summary() {
        int adaptive = adaptiveLevel();
        int thermal = TextureCache.thermalShedLevel();
        int gateSlots = TextureCache.thermalGateSlots(
                DECODE_THREADS, thermal);
        return "textureStreaming enabled=" + enabled()
                + " queued=" + queued.get()
                + " deferred=" + deferred.get()
                + " decoded=" + decoded.get()
                + " upgraded=" + upgraded.get()
                + " hqUpgraded=" + hqUpgraded.get()
                + " starved=" + starved.get()
                + " borrowed=" + borrowed.get()
                + " pressureHeld=" + pressureHeld.get()
                + " hookEvals=" + hookEvals.get()
                + " uploaded=" + uploaded.get()
                + " uploadReordered="
                + uploadReordered.get()
                + " farCap=" + farCap(DECODE_THREADS,
                        adaptive, thermal)
                + " totalCap=" + totalCap(gateSlots,
                        adaptive, thermal)
                + " gateSlots=" + gateSlots
                + " adaptiveLevel=" + adaptive
                + " thermalShed=" + thermal;
    }

    /** Gate hook installed on TextureCache's decode and
     *  raw gates only (fetch gate untouched). Consulted
     *  once per gate pass for a policy snapshot;
     *  transition callbacks count distinct requests. */
    public static final StartingExecutor.AdmissionHook
            GATE_HOOK =
            new StartingExecutor.AdmissionHook() {
        @Override
        public StartingExecutor.AdmissionPolicy
                beginAdmission(int maxConcurrent,
                        int activeCount) {
            hookEvals.incrementAndGet();
            if (!enabled()) {
                return new StartingExecutor
                        .AdmissionPolicy(false,
                                FAR_PRIORITY, 1,
                                Math.max(1, maxConcurrent),
                                AGED_ADMIT_MS);
            }
            int adaptive = adaptiveLevel();
            int thermal = TextureCache.thermalShedLevel();
            return new StartingExecutor.AdmissionPolicy(
                    true, FAR_PRIORITY,
                    farCap(DECODE_THREADS, adaptive,
                            thermal),
                    totalCap(maxConcurrent, adaptive,
                            thermal),
                    AGED_ADMIT_MS);
        }
        @Override
        public void onDeferred(Startable startable) {
            deferred.incrementAndGet();
        }
        @Override
        public void onPressureHeld(Startable startable) {
            pressureHeld.incrementAndGet();
        }
        @Override
        public void onAdmitted(Startable startable,
                int admissionKind) {
            if (admissionKind
                    == StartingExecutor.ADMIT_BORROWED) {
                borrowed.incrementAndGet();
            } else if (admissionKind
                    == StartingExecutor.ADMIT_AGED) {
                starved.incrementAndGet();
            } else if (admissionKind
                    == StartingExecutor.ADMIT_UPGRADED) {
                upgraded.incrementAndGet();
            }
        }
    };

    public static void clearForTest() {
        queued.set(0);
        deferred.set(0);
        decoded.set(0);
        upgraded.set(0);
        hqUpgraded.set(0);
        starved.set(0);
        borrowed.set(0);
        pressureHeld.set(0);
        hookEvals.set(0);
        uploaded.set(0);
        uploadReordered.set(0);
    }
}
