package com.lumiyaviewer.lumiya.ui.render;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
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
import java.util.function.Supplier;

/**
 * BUILD 9.46: the FPS counter -- a small floating box in the
 * 3D view (Nessa, 2026-12-15). Toggle on the 3D settings
 * page (key {@link #KEY_ENABLED}), OFF by default; when off
 * the box is GONE and its update loop is stopped, so it
 * costs nothing. When on, it shows the renderer's existing
 * 10-frame FPS estimate, refreshed twice a second.
 *
 * The box is draggable anywhere in the view and its position
 * persists across sessions as a fraction of the free travel
 * (parent size minus box size) per axis, so rotation and
 * resize keep it proportionally placed and always on screen.
 * It consumes touches only on itself: the touch listener is
 * on this view alone, the parent layout is untouched, and
 * HUD / media / voice / chat controls keep every touch that
 * does not land on the box. WorldViewActivity inserts it
 * below the chat panel in the root layout, so chat stays
 * above it.
 */
public final class FpsOverlay extends TextView {

    public static final String KEY_ENABLED = "show_fps_counter";
    public static final String KEY_X_FRACTION = "fps_counter_x_fraction";
    public static final String KEY_Y_FRACTION = "fps_counter_y_fraction";
    // Top-left, below the compact top bar and clear of the
    // top button rows' usual reach; draggable from there.
    public static final float DEFAULT_X_FRACTION = 0.02f;
    public static final float DEFAULT_Y_FRACTION = 0.10f;

    private static final long UPDATE_INTERVAL_MS = 500L;

    private final SharedPreferences prefs;
    private final Supplier<Float> fpsSupplier;
    private Supplier<String> textSupplier;  // BUILD 9.85 real->presented
    private final Handler handler = new Handler(Looper.getMainLooper());
    private float xFraction;
    private float yFraction;
    private boolean running;

    private final Runnable updater = new Runnable() {
        @Override
        public void run() {
            if (!running) {
                return;
            }
            String text;
            if (textSupplier != null) {
                text = textSupplier.get();
                if (text == null) text = formatFps(0.0f);
            } else {
                Float fps = fpsSupplier != null ? fpsSupplier.get() : null;
                text = formatFps(fps != null ? fps.floatValue() : 0.0f);
            }
            if (!text.contentEquals(getText())) {
                setText(text);
            }
            handler.postDelayed(this, UPDATE_INTERVAL_MS);
        }
    };

    public FpsOverlay(Context context, SharedPreferences prefs,
                      Supplier<Float> fpsSupplier) {
        super(context);
        this.prefs = prefs;
        this.fpsSupplier = fpsSupplier;
        float[] pos = loadPosition(prefs);
        this.xFraction = pos[0];
        this.yFraction = pos[1];

        setText(formatFps(0.0f));
        setTextColor(Color.WHITE);
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.0f);
        setGravity(Gravity.CENTER);
        float density = context.getResources().getDisplayMetrics().density;
        int padH = Math.round(10.0f * density);
        int padV = Math.round(5.0f * density);
        setPadding(padH, padV, padH, padV);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0x99000000);
        bg.setCornerRadius(8.0f * density);
        setBackground(bg);
        setContentDescription("Frames per second. Drag to move.");
        setVisibility(GONE);

        // Drag: touches land only on this box. The parent
        // never sees a drag that starts here, and every
        // touch elsewhere is untouched by this view.
        setOnTouchListener(new OnTouchListener() {
            private float downRawX;
            private float downRawY;
            private float startXFraction;
            private float startYFraction;

            @Override
            public boolean onTouch(View view, MotionEvent event) {
                ViewGroup parent = (ViewGroup) getParent();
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
                        xFraction = dragFraction(startXFraction,
                                event.getRawX() - downRawX,
                                parent.getWidth(), getWidth());
                        yFraction = dragFraction(startYFraction,
                                event.getRawY() - downRawY,
                                parent.getHeight(), getHeight());
                        applyPosition();
                        return true;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        savePosition(prefs, xFraction, yFraction);
                        return true;
                    default:
                        return false;
                }
            }
        });
    }

    /** Show or hide per the toggle; hiding stops the loop. */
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

    @Override
    protected void onDetachedFromWindow() {
        running = false;
        handler.removeCallbacks(updater);
        super.onDetachedFromWindow();
    }

    /** Re-place after the parent (re)sizes, e.g. rotation. */
    public void applyPosition() {
        ViewGroup parent = (ViewGroup) getParent();
        if (parent == null || parent.getWidth() == 0 || parent.getHeight() == 0) {
            return;
        }
        // Measure first if the box has not been laid out yet,
        // so the free-travel math uses its real size.
        if (getWidth() == 0 || getHeight() == 0) {
            measure(MeasureSpec.makeMeasureSpec(parent.getWidth(), MeasureSpec.AT_MOST),
                    MeasureSpec.makeMeasureSpec(parent.getHeight(), MeasureSpec.AT_MOST));
        }
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.gravity = Gravity.TOP | Gravity.LEFT;
        lp.leftMargin = marginPx(xFraction, parent.getWidth(), getMeasuredWidth());
        lp.topMargin = marginPx(yFraction, parent.getHeight(), getMeasuredHeight());
        setLayoutParams(lp);
    }

    // ---- pure seams (rig-proven in Build946SeamsTest) ----

    public static boolean isEnabled(SharedPreferences prefs) {
        return prefs != null && prefs.getBoolean(KEY_ENABLED, false);
    }

    public static float[] loadPosition(SharedPreferences prefs) {
        if (prefs == null) {
            return new float[]{DEFAULT_X_FRACTION, DEFAULT_Y_FRACTION};
        }
        return new float[]{
                clampFraction(prefs.getFloat(KEY_X_FRACTION, DEFAULT_X_FRACTION)),
                clampFraction(prefs.getFloat(KEY_Y_FRACTION, DEFAULT_Y_FRACTION))};
    }

    public static void savePosition(SharedPreferences prefs, float x, float y) {
        if (prefs == null) {
            return;
        }
        prefs.edit()
                .putFloat(KEY_X_FRACTION, clampFraction(x))
                .putFloat(KEY_Y_FRACTION, clampFraction(y))
                .apply();
    }

    public static float clampFraction(float f) {
        if (Float.isNaN(f) || f < 0.0f) {
            return 0.0f;
        }
        return Math.min(f, 1.0f);
    }

    /** Margin for a fraction of the free travel (parent - box). */
    public static int marginPx(float fraction, int parentSize, int boxSize) {
        int travel = parentSize - boxSize;
        if (travel <= 0) {
            return 0;
        }
        return Math.round(clampFraction(fraction) * travel);
    }

    /** New fraction after dragging deltaPx from startFraction. */
    public static float dragFraction(float startFraction, float deltaPx,
                                     int parentSize, int boxSize) {
        int travel = parentSize - boxSize;
        if (travel <= 0) {
            return clampFraction(startFraction);
        }
        return clampFraction(startFraction + deltaPx / travel);
    }

    public void setTextSupplier(Supplier<String> supplier) {
        this.textSupplier = supplier;
    }

    /* BUILD 9.85: "30->60 FPS" while frame generation presents
     * generated frames; plain format when presented is unknown. */
    public static String formatFpsPair(float realFps, float presentedFps) {
        if (!(presentedFps > 0.0f) || Float.isInfinite(presentedFps)
                || !(realFps > 0.0f)) {
            return formatFps(realFps);
        }
        return String.format(Locale.US, "%d->%d FPS",
                Math.round(realFps), Math.round(presentedFps));
    }

    public static String formatFps(float fps) {
        if (!(fps > 0.0f) || Float.isInfinite(fps)) {
            return "-- FPS";
        }
        return String.format(Locale.US, "%d FPS", Math.round(fps));
    }
}
