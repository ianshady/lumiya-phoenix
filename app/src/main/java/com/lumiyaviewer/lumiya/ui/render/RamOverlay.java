package com.lumiyaviewer.lumiya.ui.render;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Debug;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;
import java.util.Locale;

/**
 * BUILD 9.188: the RAM usage overlay, like the
 * FPS counter (FpsOverlay). Toggle beside
 * "Show FPS counter" in Settings > Graphics >
 * 3D view display (key {@link #KEY_ENABLED}),
 * OFF by default; when off the box is GONE and
 * its update loop is stopped, so it costs
 * nothing. When on, it shows total PSS with
 * Java heap and native heap, refreshed once a
 * second (not per frame) reusing one
 * MemoryInfo, so there is no allocation churn
 * beyond the once-a-second text.
 *
 * Draggable like the FPS box, position
 * persisted as fractions; defaults just below
 * the FPS box's default spot so the two stack
 * neatly when both are on. Touches land only
 * on the box itself. Screenshot HUD hides it
 * and restores it per the toggle, exactly as
 * the FPS box.
 */
public final class RamOverlay extends TextView {

    public static final String KEY_ENABLED =
            "show_ram_usage";
    public static final String KEY_X_FRACTION =
            "ram_usage_x_fraction";
    public static final String KEY_Y_FRACTION =
            "ram_usage_y_fraction";
    public static final float DEFAULT_X_FRACTION =
            0.02f;
    public static final float DEFAULT_Y_FRACTION =
            0.16f;
    public static final long UPDATE_INTERVAL_MS9188 =
            1000L;

    private final SharedPreferences prefs;
    private final Handler handler =
            new Handler(Looper.getMainLooper());
    private final Debug.MemoryInfo memoryInfo =
            new Debug.MemoryInfo();
    private float xFraction;
    private float yFraction;
    private boolean running;

    private final Runnable updater = new Runnable() {
        @Override
        public void run() {
            if (!running) {
                return;
            }
            String text = currentText9188();
            if (!text.contentEquals(getText())) {
                setText(text);
            }
            handler.postDelayed(this,
                    UPDATE_INTERVAL_MS9188);
        }
    };

    public RamOverlay(Context context,
            SharedPreferences prefs) {
        super(context);
        this.prefs = prefs;
        float[] pos = loadPosition(prefs);
        this.xFraction = pos[0];
        this.yFraction = pos[1];
        setText(formatRam9188(0L, 0L, 0L));
        setTextColor(Color.WHITE);
        setTextSize(TypedValue.COMPLEX_UNIT_SP,
                12.0f);
        setGravity(Gravity.CENTER);
        float density = context.getResources()
                .getDisplayMetrics().density;
        int padH = Math.round(10.0f * density);
        int padV = Math.round(5.0f * density);
        setPadding(padH, padV, padH, padV);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0x99000000);
        bg.setCornerRadius(8.0f * density);
        setBackground(bg);
        setContentDescription(
                "RAM usage. Drag to move.");
        setVisibility(GONE);
        setOnTouchListener(new OnTouchListener() {
            private float downRawX;
            private float downRawY;
            private float startXFraction;
            private float startYFraction;

            @Override
            public boolean onTouch(View view,
                    MotionEvent event) {
                ViewGroup parent =
                        (ViewGroup) getParent();
                if (parent == null) {
                    return false;
                }
                switch (event.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        downRawX = event.getRawX();
                        downRawY = event.getRawY();
                        startXFraction = xFraction;
                        startYFraction = yFraction;
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        xFraction = FpsOverlay
                                .dragFraction(
                                        startXFraction,
                                        event.getRawX()
                                                - downRawX,
                                        parent.getWidth(),
                                        getWidth());
                        yFraction = FpsOverlay
                                .dragFraction(
                                        startYFraction,
                                        event.getRawY()
                                                - downRawY,
                                        parent.getHeight(),
                                        getHeight());
                        applyPosition();
                        return true;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        savePosition(prefs, xFraction,
                                yFraction);
                        return true;
                    default:
                        return false;
                }
            }
        });
    }

    private String currentText9188() {
        try {
            Debug.getMemoryInfo(memoryInfo);
            long pssKb = memoryInfo.getTotalPss();
            Runtime runtime = Runtime.getRuntime();
            long heapBytes = runtime.totalMemory()
                    - runtime.freeMemory();
            long nativeBytes = Debug
                    .getNativeHeapAllocatedSize();
            return formatRam9188(pssKb, heapBytes,
                    nativeBytes);
        } catch (Throwable t) {
            return formatRam9188(0L, 0L, 0L);
        }
    }

    /** Show or hide per the toggle; hiding
     * stops the loop. Live: WorldViewActivity
     * calls this on resume and on the
     * preference changing. */
    public void setEnabledVisible(boolean enabled) {
        if (enabled) {
            setVisibility(VISIBLE);
            applyPosition();
            if (!running) {
                running = true;
                handler.post(updater);
            }
        } else {
            running = false;
            handler.removeCallbacks(updater);
            setVisibility(GONE);
        }
    }

    public boolean isRunning9188() {
        return running;
    }

    @Override
    protected void onDetachedFromWindow() {
        running = false;
        handler.removeCallbacks(updater);
        super.onDetachedFromWindow();
    }

    public void applyPosition() {
        ViewGroup parent = (ViewGroup) getParent();
        if (parent == null || parent.getWidth() == 0
                || parent.getHeight() == 0) {
            return;
        }
        if (getWidth() == 0 || getHeight() == 0) {
            measure(MeasureSpec.makeMeasureSpec(
                    parent.getWidth(),
                    MeasureSpec.AT_MOST),
                    MeasureSpec.makeMeasureSpec(
                            parent.getHeight(),
                            MeasureSpec.AT_MOST));
        }
        FrameLayout.LayoutParams lp =
                new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams
                                .WRAP_CONTENT,
                        ViewGroup.LayoutParams
                                .WRAP_CONTENT);
        lp.gravity = Gravity.TOP | Gravity.LEFT;
        lp.leftMargin = FpsOverlay.marginPx(
                xFraction, parent.getWidth(),
                getMeasuredWidth());
        lp.topMargin = FpsOverlay.marginPx(
                yFraction, parent.getHeight(),
                getMeasuredHeight());
        setLayoutParams(lp);
    }

    // ---- pure seams (rig-proven) ----

    public static boolean isEnabled(
            SharedPreferences prefs) {
        return prefs != null && prefs.getBoolean(
                KEY_ENABLED, false);
    }

    public static float[] loadPosition(
            SharedPreferences prefs) {
        if (prefs == null) {
            return new float[]{DEFAULT_X_FRACTION,
                    DEFAULT_Y_FRACTION};
        }
        return new float[]{
                FpsOverlay.clampFraction(prefs
                        .getFloat(KEY_X_FRACTION,
                                DEFAULT_X_FRACTION)),
                FpsOverlay.clampFraction(prefs
                        .getFloat(KEY_Y_FRACTION,
                                DEFAULT_Y_FRACTION))};
    }

    public static void savePosition(
            SharedPreferences prefs, float x,
            float y) {
        if (prefs == null) {
            return;
        }
        prefs.edit()
                .putFloat(KEY_X_FRACTION,
                        FpsOverlay.clampFraction(x))
                .putFloat(KEY_Y_FRACTION,
                        FpsOverlay.clampFraction(y))
                .apply();
    }

    /* "RAM 456 MB · heap 123 · nat 234"; PSS
     * unknown (0) falls back to heap+native so
     * the box never shows a misleading 0. */
    public static String formatRam9188(long pssKb,
            long heapBytes, long nativeBytes) {
        long heapMb = Math.max(0L,
                heapBytes) / (1024L * 1024L);
        long nativeMb = Math.max(0L,
                nativeBytes) / (1024L * 1024L);
        long totalMb = pssKb > 0L
                ? pssKb / 1024L
                : heapMb + nativeMb;
        if (totalMb <= 0L) {
            return "RAM -- MB";
        }
        return String.format(Locale.US,
                "RAM %d MB \u00B7 heap %d"
                        + " \u00B7 nat %d",
                totalMb, heapMb, nativeMb);
    }
}
