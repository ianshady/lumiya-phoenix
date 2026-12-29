package com.lumiyaviewer.lumiya.ui.settings;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import androidx.preference.PreferenceManager;
import com.lumiyaviewer.lumiya.render.Perf9186;

/* BUILD 9.186: opt-in auto-clear memory.
 * Settings -> Storage and cache -> Memory
 * (RAM): "Auto-clear memory" toggle,
 * default OFF, interval 5/10/15/30/60
 * minutes (default 15). Persisted in
 * default SharedPreferences, live-applied
 * via preference listener (no relog),
 * timer runs only while the app is in the
 * foreground, and each run is the same
 * safe reclaimable-only clear as the
 * manual button (Perf9186.clearMemory9186:
 * RAM caches only, nothing deleted from
 * disk/settings/credentials/inventory/
 * chat, no disconnect). Coalesced with a
 * manual clear already running; fail-open.
 * Textures may reload briefly after a
 * clear and a small FPS hitch is possible,
 * so longer intervals are recommended. */
public final class AutoMemoryClear9186 {
    public static final String KEY_ENABLED =
            "auto_clear_memory9186";
    public static final String KEY_INTERVAL =
            "auto_clear_memory_interval9186";
    public static final int DEFAULT_MINUTES = 15;

    private static final Handler handler =
            new Handler(Looper.getMainLooper());
    private static SharedPreferences prefs;
    private static volatile boolean foreground;
    private static volatile boolean scheduled;

    private static final Runnable tick =
            new Runnable() {
        @Override public void run() {
            scheduled = false;
            if (!isEnabled() || !foreground) {
                return;
            }
            if (!Perf9186.isClearing9186()) {
                new Thread(new Runnable() {
                    @Override public void run() {
                        try {
                            Perf9186.clearMemory9186(
                                    true);
                        } catch (Throwable t) {
                            // Fail-open.
                        }
                    }
                }, "auto-clear-memory-9186").start();
            }
            schedule9186();
        }
    };

    private AutoMemoryClear9186() {
    }

    public static synchronized void init9186(
            Context context) {
        if (prefs != null || context == null) {
            return;
        }
        prefs = PreferenceManager
                .getDefaultSharedPreferences(context);
        prefs.registerOnSharedPreferenceChangeListener(
                new SharedPreferences
                        .OnSharedPreferenceChangeListener() {
            @Override public void
                    onSharedPreferenceChanged(
                            SharedPreferences p,
                            String key) {
                if (KEY_ENABLED.equals(key)
                        || KEY_INTERVAL.equals(key)) {
                    reschedule9186();
                }
            }
        });
        schedule9186();
    }

    public static boolean isEnabled() {
        return prefs != null
                && prefs.getBoolean(KEY_ENABLED, false);
    }

    public static int intervalMinutes9186() {
        int minutes = DEFAULT_MINUTES;
        if (prefs != null) {
            try {
                minutes = Integer.parseInt(prefs
                        .getString(KEY_INTERVAL,
                                String.valueOf(
                                        DEFAULT_MINUTES)));
            } catch (Throwable t) {
                minutes = DEFAULT_MINUTES;
            }
        }
        return clampMinutes9186(minutes);
    }

    /* Only the offered choices; anything
     * else falls back to the default. */
    public static int clampMinutes9186(int minutes) {
        switch (minutes) {
            case 5:
            case 10:
            case 15:
            case 30:
            case 60:
                return minutes;
            default:
                return DEFAULT_MINUTES;
        }
    }

    public static long nextDelayMs9186(
            boolean enabled, boolean foregroundNow,
            int minutes) {
        if (!enabled || !foregroundNow) {
            return -1L;
        }
        return clampMinutes9186(minutes) * 60000L;
    }

    public static void setForeground9186(
            boolean foregroundNow) {
        foreground = foregroundNow;
        if (foregroundNow) {
            schedule9186();
        } else {
            handler.removeCallbacks(tick);
            scheduled = false;
        }
    }

    private static synchronized void schedule9186() {
        long delay = nextDelayMs9186(isEnabled(),
                foreground, intervalMinutes9186());
        if (delay < 0 || scheduled) {
            return;
        }
        scheduled = true;
        handler.postDelayed(tick, delay);
    }

    private static synchronized void reschedule9186() {
        handler.removeCallbacks(tick);
        scheduled = false;
        schedule9186();
    }
}
