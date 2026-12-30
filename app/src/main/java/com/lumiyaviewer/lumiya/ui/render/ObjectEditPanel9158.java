package com.lumiyaviewer.lumiya.ui.render;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import com.lumiyaviewer.lumiya.render.ObjectEdit9158;
import com.lumiyaviewer.lumiya.render.Perf9188;

/* BUILD 9.158 rezzed-object edit panel; 9.160
 * floating redesign; BUILD 9.188 compact
 * cleanup (Nessa screenshot: the panel covered
 * about half the screen height; wants it
 * cleaned up more compact, a Size button, and
 * choosing sides with an indicator showing
 * which side is selected).
 *
 * 9.187 layout was title + three arrow rows +
 * four button rows of 44 dp buttons (~372 dp
 * tall). 9.188 is six tidy rows of 36 dp
 * controls (~246 dp, Perf9188 metrics):
 *
 *   [drag] Edit: name            [Done]
 *   [<][>][^][v][In][Out]
 *   [Position][5 cm v][Size]
 *   Side: All  [All][0][1][2][3][4][5] ->
 *   [Colour][Texture][Contents]
 *   [Take][Reset position][Delete]
 *
 * The selected side chip is highlighted accent
 * and the label reads "Side: All" / "Side: 3";
 * Perf9188.selectedSide9188 is the single
 * source of truth the colour/texture dialogs
 * sync with. Delete stays at the opposite end
 * from Take, behind its confirmation. The
 * title is still the drag handle (clamps on
 * screen, recentres each session); Done
 * releases. Tap = selected increment; hold =
 * continuous repeats at twice it. */
public final class ObjectEditPanel9158 {
    public interface Listener {
        void onEditStep9158(int control, boolean hold);
        void onEditStepEnd9158();
        void onEditModeToggle9158();
        void onEditDone9158();
        void onEditTake9160();
        void onEditReset9163();
        void onEditDelete9181();
        void onEditContents9181();
        void onEditColour9182();
        void onEditTexture9182();
        void onEditSize9188();
        void onEditSide9188(int side);
    }

    /* Hold timing: first repeat after 350 ms (so a
     * tap never double-steps), then every 80 ms. */
    public static final long HOLD_DELAY_MS9158 = 350L;
    public static final long HOLD_REPEAT_MS9158 = 80L;
    /* BUILD 9.160 compact button size (superseded
     * by BUTTON_DP9188 in 9.188; kept for the
     * 9.160 seam pin). */
    public static final float BUTTON_DP9160 = 44.0f;
    /* BUILD 9.188 compact button height. */
    public static final float BUTTON_DP9188 = 36.0f;

    private final LinearLayout root;
    private final Button modeButton;
    private final TextView title;
    private final TextView sideLabel9188;
    private final LinearLayout sideChips9188;
    private final Spinner stepSpinner;
    private final Listener listener9188;
    private final Handler handler =
            new Handler(Looper.getMainLooper());
    private Runnable repeatRunnable;
    private boolean repeating;
    private boolean spinnerSync9160;
    private int mode9160 =
            ObjectEdit9158.MODE_POS9158;

    public ObjectEditPanel9158(Context context,
            final Listener listener) {
        this.listener9188 = listener;
        root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setBackground(card9160(context));
        int pad = dp(context, 5.0f);
        root.setPadding(pad, pad, pad, pad);
        root.setVisibility(View.GONE);

        /* Header: drag handle + title, Done at the
         * right end of the same row. */
        LinearLayout header = row(context);
        title = new TextView(context);
        title.setText("Edit object");
        title.setTextColor(0xFFFFFFFF);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP,
                12.0f);
        title.setSingleLine(true);
        title.setEllipsize(TextUtils.TruncateAt.END);
        title.setGravity(Gravity.CENTER_VERTICAL);
        title.setPadding(dp(context, 4.0f), 0,
                dp(context, 4.0f), 0);
        title.setContentDescription(
                "Drag to move edit panel");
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
                                move9160(startTx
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
        header.addView(title, new LinearLayout
                .LayoutParams(0,
                dp(context, BUTTON_DP9188), 1.0f));
        Button done = smallButton(context, "Done");
        done.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        stopRepeat();
                        listener.onEditDone9158();
                    }
                });
        header.addView(done, lp9188(context, 56.0f,
                0.0f));
        root.addView(header);

        /* All six directions in ONE row (9.187
         * spent three rows on a cross). */
        LinearLayout rowArrows = row(context);
        rowArrows.addView(directionButton(context,
                "\u25C0", ObjectEdit9158.CTRL_LEFT9158,
                listener));
        rowArrows.addView(directionButton(context,
                "\u25B6", ObjectEdit9158.CTRL_RIGHT9158,
                listener));
        rowArrows.addView(directionButton(context,
                "\u25B2", ObjectEdit9158.CTRL_UP9158,
                listener));
        rowArrows.addView(directionButton(context,
                "\u25BC", ObjectEdit9158.CTRL_DOWN9158,
                listener));
        rowArrows.addView(directionButton(context,
                "In", ObjectEdit9158.CTRL_IN9158,
                listener));
        rowArrows.addView(directionButton(context,
                "Out", ObjectEdit9158.CTRL_OUT9158,
                listener));
        root.addView(rowArrows);

        /* Mode | increment pull-down | Size. */
        LinearLayout rowMode = row(context);
        modeButton = smallButton(context, "Position");
        modeButton.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        listener.onEditModeToggle9158();
                    }
                });
        rowMode.addView(modeButton,
                lp9188(context, 84.0f, 0.0f));

        stepSpinner = new Spinner(context);
        stepSpinner.setContentDescription(
                "Movement increment");
        stepSpinner.setBackground(
                buttonBg9160(context));
        stepSpinner.setPadding(dp(context, 8.0f),
                0, dp(context, 4.0f), 0);
        stepSpinner.setOnItemSelectedListener(
                new AdapterView
                        .OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent,
                            View view, int position,
                            long id) {
                        if (spinnerSync9160) return;
                        if (mode9160
                                == ObjectEdit9158
                                .MODE_ROT9158) {
                            ObjectEdit9158
                                    .rotStepIndex9160 =
                                    position;
                        } else {
                            ObjectEdit9158
                                    .posStepIndex9160 =
                                    position;
                        }
                    }

                    @Override
                    public void onNothingSelected(
                            AdapterView<?> parent) {
                    }
                });
        rowMode.addView(stepSpinner,
                lp9188(context, 84.0f, 4.0f));

        Button size = smallButton(context, "Size");
        size.setContentDescription(
                "Change object size");
        size.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        stopRepeat();
                        listener.onEditSize9188();
                    }
                });
        rowMode.addView(size,
                lp9188(context, 84.0f, 4.0f));
        root.addView(rowMode);

        /* Sides: label + All / face chips. The
         * selected chip is highlighted; chips
         * scroll sideways when a prim has more
         * faces than fit. */
        LinearLayout rowSides = row(context);
        sideLabel9188 = new TextView(context);
        sideLabel9188.setText(
                Perf9188.sideLabel9188(-1));
        sideLabel9188.setTextColor(0xFFFFFFFF);
        sideLabel9188.setTextSize(
                TypedValue.COMPLEX_UNIT_SP, 12.0f);
        sideLabel9188.setSingleLine(true);
        sideLabel9188.setGravity(
                Gravity.CENTER_VERTICAL);
        sideLabel9188.setContentDescription(
                "Selected side for colour and texture");
        rowSides.addView(sideLabel9188,
                new LinearLayout.LayoutParams(
                        dp(context, 58.0f),
                        dp(context, 32.0f)));
        HorizontalScrollView sideScroll =
                new HorizontalScrollView(context);
        sideScroll.setHorizontalScrollBarEnabled(
                false);
        sideChips9188 = new LinearLayout(context);
        sideChips9188.setOrientation(
                LinearLayout.HORIZONTAL);
        sideScroll.addView(sideChips9188);
        LinearLayout.LayoutParams scrollLp =
                new LinearLayout.LayoutParams(0,
                        dp(context, 32.0f), 1.0f);
        scrollLp.topMargin = dp(context, 4.0f);
        rowSides.addView(sideScroll, scrollLp);
        root.addView(rowSides);
        setSides9188(0, -1);

        /* Colour | Texture | Contents. */
        LinearLayout rowAppearance = row(context);
        Button colour = smallButton(context,
                "Colour");
        colour.setContentDescription(
                "Edit object colour");
        colour.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        stopRepeat();
                        listener.onEditColour9182();
                    }
                });
        rowAppearance.addView(colour,
                lp9188(context, 84.0f, 0.0f));
        Button texture = smallButton(context,
                "Texture");
        texture.setContentDescription(
                "Edit object texture");
        texture.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        stopRepeat();
                        listener.onEditTexture9182();
                    }
                });
        rowAppearance.addView(texture,
                lp9188(context, 84.0f, 4.0f));
        Button contents = smallButton(context,
                "Contents");
        contents.setContentDescription(
                "Add items to object contents");
        contents.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        stopRepeat();
                        listener.onEditContents9181();
                    }
                });
        rowAppearance.addView(contents,
                lp9188(context, 88.0f, 4.0f));
        root.addView(rowAppearance);

        /* Take | Reset position | Delete, Delete
         * at the far end from Take (9.181 rule),
         * still behind its confirmation. */
        LinearLayout rowBottom = row(context);
        Button take = smallButton(context, "Take");
        take.setContentDescription(
                "Take object into inventory");
        take.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        stopRepeat();
                        listener.onEditTake9160();
                    }
                });
        rowBottom.addView(take,
                lp9188(context, 64.0f, 0.0f));
        Button reset = smallButton(context,
                "Reset position");
        reset.setContentDescription(
                "Reset position to where editing started");
        reset.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        stopRepeat();
                        listener.onEditReset9163();
                    }
                });
        rowBottom.addView(reset,
                lp9188(context, 112.0f, 4.0f));
        Button delete = smallButton(context, "Delete");
        delete.setTextColor(0xFFFF9A9A);
        delete.setContentDescription(
                "Delete object to Trash");
        delete.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        stopRepeat();
                        listener.onEditDelete9181();
                    }
                });
        rowBottom.addView(delete,
                lp9188(context, 84.0f, 4.0f));
        root.addView(rowBottom);
        syncSpinner9160(context);
    }

    private LinearLayout.LayoutParams lp9188(
            Context context, float widthDp,
            float leftMarginDp) {
        LinearLayout.LayoutParams lp =
                new LinearLayout.LayoutParams(
                        dp(context, widthDp),
                        dp(context, BUTTON_DP9188));
        lp.leftMargin = dp(context, leftMarginDp);
        lp.topMargin = dp(context, 4.0f);
        return lp;
    }

    /* Rebuild the side chips for this prim and
     * highlight the selected one. Called at edit
     * start and whenever the side changes (panel
     * tap or dialog cycle), so the indicator is
     * always current. */
    public void setSides9188(int faceCount,
            int selectedSide) {
        Context context = root.getContext();
        sideLabel9188.setText(
                Perf9188.sideLabel9188(selectedSide));
        sideChips9188.removeAllViews();
        for (int side = -1; side < faceCount;
                side++) {
            final int chosen = side;
            Button chip = smallButton(context,
                    Perf9188.chipLabel9188(side));
            chip.setContentDescription(side < 0
                    ? "All sides"
                    : "Side " + side);
            boolean selected = side == selectedSide;
            chip.setBackground(selected
                    ? chipSelected9188(context)
                    : buttonBg9160(context));
            if (selected) {
                chip.setTextColor(0xFFFFFFFF);
            }
            chip.setOnClickListener(
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            stopRepeat();
                            listener9188
                                    .onEditSide9188(
                                            chosen);
                        }
                    });
            LinearLayout.LayoutParams lp =
                    new LinearLayout.LayoutParams(
                            dp(context,
                                    side < 0
                                            ? 36.0f
                                            : 25.0f),
                            dp(context, 32.0f));
            lp.leftMargin = dp(context, 2.0f);
            sideChips9188.addView(chip, lp);
        }
    }

    private static GradientDrawable
            chipSelected9188(Context context) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(0xFF3E6FA3);
        d.setCornerRadius(dp(context, 8.0f));
        d.setStroke(dp(context, 2.0f), 0xFFFFFFFF);
        return d;
    }

    /* Drag clamp: keep the whole card on screen
     * inside its parent, wherever she drops it. */
    private void move9160(float tx, float ty) {
        View parent = (View) root.getParent();
        if (parent != null && root.getWidth() > 0) {
            float minTx = -root.getLeft();
            float maxTx = parent.getWidth()
                    - root.getRight();
            float minTy = -root.getTop();
            float maxTy = parent.getHeight()
                    - root.getBottom();
            tx = Math.max(minTx, Math.min(maxTx, tx));
            ty = Math.max(minTy, Math.min(maxTy, ty));
        }
        root.setTranslationX(tx);
        root.setTranslationY(ty);
    }

    private void syncSpinner9160(Context context) {
        spinnerSync9160 = true;
        String[] labels = mode9160
                == ObjectEdit9158.MODE_ROT9158
                ? ObjectEdit9158.ROT_STEP_LABELS9160
                : ObjectEdit9158.POS_STEP_LABELS9160;
        ArrayAdapter<String> adapter =
                new ArrayAdapter<String>(context,
                        android.R.layout
                                .simple_spinner_item,
                        labels) {
                    @Override
                    public View getView(int position,
                            View convertView,
                            ViewGroup parent) {
                        View v = super.getView(position,
                                convertView, parent);
                        if (v instanceof TextView) {
                            TextView tv = (TextView) v;
                            tv.setTextColor(0xFFFFFFFF);
                            tv.setTextSize(
                                    TypedValue
                                            .COMPLEX_UNIT_SP,
                                    12.0f);
                            tv.setSingleLine(true);
                            tv.setGravity(Gravity.CENTER);
                            tv.setPadding(0, 0, 0, 0);
                        }
                        return v;
                    }
                };
        adapter.setDropDownViewResource(android.R
                .layout.simple_spinner_dropdown_item);
        stepSpinner.setAdapter(adapter);
        int index = mode9160
                == ObjectEdit9158.MODE_ROT9158
                ? ObjectEdit9158.rotStepIndex9160
                : ObjectEdit9158.posStepIndex9160;
        stepSpinner.setSelection(ObjectEdit9158
                .clampStepIndex9160(mode9160, index),
                false);
        spinnerSync9160 = false;
    }

    private static int dp(Context context, float v) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, v,
                context.getResources()
                        .getDisplayMetrics());
    }

    private static GradientDrawable card9160(
            Context context) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(0xCC1E242B);
        d.setCornerRadius(dp(context, 12.0f));
        d.setStroke(dp(context, 1.0f), 0x40FFFFFF);
        return d;
    }

    private static StateListDrawable buttonBg9160(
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
                android.R.attr.state_pressed}, pressed);
        states.addState(new int[]{}, normal);
        return states;
    }

    private Button smallButton(Context context,
            String label) {
        Button b = new Button(context);
        b.setText(label);
        b.setTextColor(0xFFFFFFFF);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP,
                12.0f);
        b.setSingleLine(true);
        b.setEllipsize(TextUtils.TruncateAt.END);
        b.setAllCaps(false);
        b.setMinWidth(0);
        b.setMinimumWidth(0);
        b.setMinHeight(0);
        b.setMinimumHeight(0);
        b.setPadding(0, 0, 0, 0);
        b.setBackground(buttonBg9160(context));
        b.setFocusable(false);
        return b;
    }

    private LinearLayout row(Context context) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_HORIZONTAL);
        /* Fixed content width (9.188): without it
         * the side-chip scroll row measures its
         * full chip strip and stretches the whole
         * panel to ~325 dp. */
        row.setLayoutParams(new LinearLayout
                .LayoutParams(dp(context, 270.0f),
                LinearLayout.LayoutParams
                        .WRAP_CONTENT));
        return row;
    }

    private Button directionButton(Context context,
            String label, final int control,
            final Listener listener) {
        Button b = smallButton(context, label);
        LinearLayout.LayoutParams lp =
                new LinearLayout.LayoutParams(
                        dp(context, 42.0f),
                        dp(context, BUTTON_DP9188));
        lp.leftMargin = dp(context, 1.5f);
        lp.rightMargin = dp(context, 1.5f);
        lp.topMargin = dp(context, 4.0f);
        b.setLayoutParams(lp);
        b.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v,
                    MotionEvent event) {
                switch (event.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        v.setPressed(true);
                        listener.onEditStep9158(
                                control, false);
                        startRepeat(control, listener);
                        return true;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        v.setPressed(false);
                        stopRepeat();
                        listener.onEditStepEnd9158();
                        return true;
                    default:
                        return true;
                }
            }
        });
        return b;
    }

    private void startRepeat(final int control,
            final Listener listener) {
        stopRepeat();
        repeating = true;
        repeatRunnable = new Runnable() {
            @Override
            public void run() {
                if (!repeating) {
                    return;
                }
                listener.onEditStep9158(control, true);
                handler.postDelayed(this,
                        HOLD_REPEAT_MS9158);
            }
        };
        handler.postDelayed(repeatRunnable,
                HOLD_DELAY_MS9158);
    }

    public void stopRepeat() {
        repeating = false;
        if (repeatRunnable != null) {
            handler.removeCallbacks(repeatRunnable);
            repeatRunnable = null;
        }
    }

    public View getRoot() {
        return root;
    }

    public void show9158(String objectName, int mode) {
        title.setText(objectName != null
                && !objectName.isEmpty()
                ? "\u2261 Edit: " + objectName
                : "\u2261 Edit object");
        /* Recentre each session: floating wherever
         * she dragged it last time must never leave
         * it lost off-screen after a rotation. */
        root.setTranslationX(0.0f);
        root.setTranslationY(0.0f);
        setMode9158(mode);
        root.setVisibility(View.VISIBLE);
    }

    public void hide9158() {
        stopRepeat();
        root.setVisibility(View.GONE);
    }

    public void setMode9158(int mode) {
        mode9160 = mode;
        modeButton.setText(mode
                == ObjectEdit9158.MODE_ROT9158
                ? "Rotation" : "Position");
        syncSpinner9160(root.getContext());
    }

    public boolean isShowing9158() {
        return root.getVisibility() == View.VISIBLE;
    }
}
