package com.lumiyaviewer.lumiya.ui.render;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

/* BUILD 9.189: compact draggable Size panel.
 *
 * Nessa's 9.188 screenshot: the Size dialog was
 * nearly full-width and ~40% of the screen tall
 * (three-line explanation, tall default rows),
 * a fixed modal hiding the object and the side
 * selector behind it. She asked for compact
 * slightly + draggable.
 *
 * This is the same floating card family as the
 * 9.188 edit panel (280x246 dp): ~260 dp wide,
 * five short rows, draggable by its title with
 * the same on-screen clamp, non-modal so the
 * object and side chips stay visible and
 * tappable behind/around it. One-line header
 * carries the whole explanation. Layout/drag
 * only: X/Y/Z tap/hold steppers, typed values,
 * Cancel restore and Done keep the exact 9.188
 * semantics and wire (WorldViewActivity
 * applySize9188/flushSize9188 untouched).
 *
 *   [drag] Size (m) - whole object (160 prims)
 *   X [-] [ 1.000 ] [+]
 *   Y [-] [ 1.000 ] [+]
 *   Z [-] [ 1.000 ] [+]
 *   [Cancel]              [Done]
 */
public final class ObjectSizePanel9189 {
    public interface Listener {
        /* One stepper step (tap or hold repeat). */
        void onSizeStep9189(int axis, int dir,
                boolean hold);
        /* Stepper released: flush reliably. */
        void onSizeStepEnd9189();
        /* Done: apply typed field text. */
        void onSizeDone9189(String x, String y,
                String z);
        /* Cancel: restore opened size. */
        void onSizeCancel9189();
    }

    /* Compact metrics (9.189): 36 dp controls like
     * the edit panel, 260 dp content width. */
    public static final float WIDTH_DP9189 = 260.0f;
    public static final float ROW_DP9189 = 36.0f;

    private final LinearLayout root;
    private final TextView title;
    private final EditText[] fields =
            new EditText[3];
    private final Listener listener;
    private final Handler handler =
            new Handler(Looper.getMainLooper());
    private Runnable repeatRunnable;
    private boolean repeating;

    public ObjectSizePanel9189(Context context,
            final Listener listener) {
        this.listener = listener;
        root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setBackground(card9189(context));
        int pad = dp(context, 5.0f);
        root.setPadding(pad, pad, pad, pad);
        root.setVisibility(View.GONE);

        /* Header: drag handle + one-line note. */
        title = new TextView(context);
        title.setText("\u2261 Size (m)");
        title.setTextColor(0xFFFFFFFF);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP,
                12.0f);
        title.setSingleLine(true);
        title.setEllipsize(TextUtils.TruncateAt.END);
        title.setGravity(Gravity.CENTER_VERTICAL);
        title.setPadding(dp(context, 4.0f), 0,
                dp(context, 4.0f), 0);
        title.setContentDescription(
                "Drag to move size panel");
        title.setOnTouchListener(
                new View.OnTouchListener() {
                    private float downX;
                    private float downY;
                    private float startTx;
                    private float startTy;

                    @Override
                    public boolean onTouch(View v,
                            MotionEvent event) {
                        switch (event
                                .getActionMasked()) {
                            case MotionEvent.ACTION_DOWN:
                                downX = event.getRawX();
                                downY = event.getRawY();
                                startTx = root
                                        .getTranslationX();
                                startTy = root
                                        .getTranslationY();
                                return true;
                            case MotionEvent.ACTION_MOVE:
                                move9189(startTx
                                        + event.getRawX()
                                        - downX,
                                        startTy
                                        + event.getRawY()
                                        - downY);
                                return true;
                            default:
                                return true;
                        }
                    }
                });
        root.addView(title, rowLp9189(context,
                WIDTH_DP9189, ROW_DP9189));

        String[] axisLabels = {"X", "Y", "Z"};
        for (int axis = 0; axis < 3; axis++) {
            final int ax = axis;
            LinearLayout row = row9189(context);
            TextView label = new TextView(context);
            label.setText(axisLabels[axis]);
            label.setTextColor(0xFFFFFFFF);
            label.setTextSize(
                    TypedValue.COMPLEX_UNIT_SP,
                    13.0f);
            label.setGravity(Gravity.CENTER);
            row.addView(label, rowLp9189(context,
                    20.0f, ROW_DP9189));
            Button minus = smallButton9189(context,
                    "-");
            minus.setContentDescription(
                    "Smaller " + axisLabels[axis]);
            row.addView(minus, rowLp9189(context,
                    44.0f, ROW_DP9189));
            EditText field = new EditText(context);
            field.setSingleLine(true);
            field.setInputType(
                    InputType.TYPE_CLASS_NUMBER
                            | InputType
                                    .TYPE_NUMBER_FLAG_DECIMAL);
            field.setTextColor(0xFFFFFFFF);
            field.setTextSize(
                    TypedValue.COMPLEX_UNIT_SP,
                    13.0f);
            field.setGravity(Gravity.CENTER);
            field.setPadding(dp(context, 4.0f), 0,
                    dp(context, 4.0f), 0);
            field.setBackground(buttonBg9189(context));
            field.setContentDescription(
                    "Size " + axisLabels[axis]
                            + " in metres");
            fields[axis] = field;
            LinearLayout.LayoutParams fieldLp =
                    new LinearLayout.LayoutParams(0,
                            dp(context, ROW_DP9189),
                            1.0f);
            fieldLp.leftMargin = dp(context, 4.0f);
            fieldLp.rightMargin = dp(context, 4.0f);
            fieldLp.topMargin = dp(context, 4.0f);
            row.addView(field, fieldLp);
            Button plus = smallButton9189(context,
                    "+");
            plus.setContentDescription(
                    "Bigger " + axisLabels[axis]);
            row.addView(plus, rowLp9189(context,
                    44.0f, ROW_DP9189));
            stepper9189(minus, ax, -1);
            stepper9189(plus, ax, 1);
            root.addView(row);
        }

        LinearLayout footer = row9189(context);
        Button cancel = smallButton9189(context,
                "Cancel");
        cancel.setContentDescription(
                "Cancel size change");
        cancel.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        stopRepeat9189();
                        listener.onSizeCancel9189();
                    }
                });
        LinearLayout.LayoutParams cancelLp =
                new LinearLayout.LayoutParams(0,
                        dp(context, ROW_DP9189), 1.0f);
        cancelLp.topMargin = dp(context, 4.0f);
        footer.addView(cancel, cancelLp);
        Button done = smallButton9189(context,
                "Done");
        done.setContentDescription(
                "Apply size");
        done.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        stopRepeat9189();
                        listener.onSizeDone9189(
                                fields[0].getText()
                                        .toString(),
                                fields[1].getText()
                                        .toString(),
                                fields[2].getText()
                                        .toString());
                    }
                });
        LinearLayout.LayoutParams doneLp =
                new LinearLayout.LayoutParams(0,
                        dp(context, ROW_DP9189), 1.0f);
        doneLp.leftMargin = dp(context, 4.0f);
        doneLp.topMargin = dp(context, 4.0f);
        footer.addView(done, doneLp);
        root.addView(footer);
    }

    /* Stepper touch: tap = one increment, hold
     * repeats (350 ms then every 80 ms, the edit
     * panel timing); release flushes reliably.
     * Same semantics as the 9.188 dialog. */
    private void stepper9189(Button button,
            final int axis, final int dir) {
        button.setOnTouchListener(
                new View.OnTouchListener() {
                    @Override
                    public boolean onTouch(View v,
                            MotionEvent event) {
                        switch (event
                                .getActionMasked()) {
                            case MotionEvent.ACTION_DOWN:
                                v.setPressed(true);
                                listener.onSizeStep9189(
                                        axis, dir,
                                        false);
                                startRepeat9189(axis,
                                        dir);
                                return true;
                            case MotionEvent.ACTION_UP:
                            case MotionEvent.ACTION_CANCEL:
                                v.setPressed(false);
                                stopRepeat9189();
                                listener
                                        .onSizeStepEnd9189();
                                return true;
                            default:
                                return true;
                        }
                    }
                });
    }

    private void startRepeat9189(final int axis,
            final int dir) {
        stopRepeat9189();
        repeating = true;
        repeatRunnable = new Runnable() {
            @Override
            public void run() {
                if (!repeating) {
                    return;
                }
                listener.onSizeStep9189(axis, dir,
                        true);
                handler.postDelayed(this,
                        ObjectEditPanel9158
                                .HOLD_REPEAT_MS9158);
            }
        };
        handler.postDelayed(repeatRunnable,
                ObjectEditPanel9158.HOLD_DELAY_MS9158);
    }

    public void stopRepeat9189() {
        repeating = false;
        if (repeatRunnable != null) {
            handler.removeCallbacks(repeatRunnable);
            repeatRunnable = null;
        }
    }

    /* Drag clamp: keep the whole card on screen
     * inside its parent (edit panel rule). */
    private void move9189(float tx, float ty) {
        View parent = (View) root.getParent();
        if (parent != null && root.getWidth() > 0) {
            float minTx = -root.getLeft();
            float maxTx = parent.getWidth()
                    - root.getRight();
            float minTy = -root.getTop();
            float maxTy = parent.getHeight()
                    - root.getBottom();
            tx = Math.max(minTx,
                    Math.min(maxTx, tx));
            ty = Math.max(minTy,
                    Math.min(maxTy, ty));
        }
        root.setTranslationX(tx);
        root.setTranslationY(ty);
    }

    /* Show with the one-line explanation and the
     * current size; recentre each open so it is
     * never lost off-screen after rotation. */
    public void show9189(int prims, String x,
            String y, String z) {
        title.setText(prims > 1
                ? "\u2261 Size (m) \u00b7 whole object ("
                        + prims + " prims)"
                : "\u2261 Size (m) \u00b7 own axes");
        setValues9189(x, y, z);
        root.setTranslationX(0.0f);
        root.setTranslationY(0.0f);
        root.setVisibility(View.VISIBLE);
    }

    public void setValues9189(String x, String y,
            String z) {
        fields[0].setText(x);
        fields[1].setText(y);
        fields[2].setText(z);
    }

    public void hide9189() {
        stopRepeat9189();
        root.setVisibility(View.GONE);
    }

    public boolean isShowing9189() {
        return root.getVisibility() == View.VISIBLE;
    }

    public View getRoot() {
        return root;
    }

    private LinearLayout row9189(Context context) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_HORIZONTAL);
        row.setLayoutParams(new LinearLayout
                .LayoutParams(dp(context,
                        WIDTH_DP9189),
                        LinearLayout.LayoutParams
                                .WRAP_CONTENT));
        return row;
    }

    private LinearLayout.LayoutParams rowLp9189(
            Context context, float widthDp,
            float heightDp) {
        LinearLayout.LayoutParams lp =
                new LinearLayout.LayoutParams(
                        dp(context, widthDp),
                        dp(context, heightDp));
        lp.topMargin = dp(context, 4.0f);
        return lp;
    }

    private Button smallButton9189(Context context,
            String label) {
        Button b = new Button(context);
        b.setText(label);
        b.setTextColor(0xFFFFFFFF);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP,
                13.0f);
        b.setSingleLine(true);
        b.setEllipsize(TextUtils.TruncateAt.END);
        b.setAllCaps(false);
        b.setMinWidth(0);
        b.setMinimumWidth(0);
        b.setMinHeight(0);
        b.setMinimumHeight(0);
        b.setPadding(0, 0, 0, 0);
        b.setBackground(buttonBg9189(context));
        b.setFocusable(false);
        return b;
    }

    private static GradientDrawable card9189(
            Context context) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(0xCC1E242B);
        d.setCornerRadius(dp(context, 12.0f));
        d.setStroke(dp(context, 1.0f), 0x40FFFFFF);
        return d;
    }

    private static StateListDrawable buttonBg9189(
            Context context) {
        GradientDrawable normal =
                new GradientDrawable();
        normal.setColor(0xE62E3947);
        normal.setCornerRadius(dp(context, 8.0f));
        GradientDrawable pressed =
                new GradientDrawable();
        pressed.setColor(0xFF3E6FA3);
        pressed.setCornerRadius(dp(context, 8.0f));
        StateListDrawable states =
                new StateListDrawable();
        states.addState(new int[]{
                android.R.attr.state_pressed},
                pressed);
        states.addState(new int[]{}, normal);
        return states;
    }

    private static int dp(Context context, float v) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, v,
                context.getResources()
                        .getDisplayMetrics());
    }
}
