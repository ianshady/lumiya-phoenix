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
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import com.lumiyaviewer.lumiya.render.ObjectEdit9158;

/* BUILD 9.158 rezzed-object edit panel; BUILD
 * 9.160 clean floating redesign (Nessa on 9.159:
 * "i dont like the little hud its not clean, also
 * need to be floating to move it around we also
 * need a pull down menu for movement increment
 * increases and decreases", plus a "Take" button
 * to retrieve the object into inventory).
 *
 * 9.159 screenshot faults fixed: the panel was a
 * big opaque slab of default 56 dp buttons with
 * default minimum sizes ("Out" wrapped, the slab
 * covered her avatar). Now: compact 44 dp
 * single-line buttons, rounded translucent card,
 * small ellipsised title that doubles as the drag
 * handle (drag it anywhere; it clamps on screen
 * and recentres on each new edit session so it
 * can never be lost), and a pull-down (Spinner)
 * for the movement increment -- position steps
 * 1 cm..1 m, rotation steps 0.1..45 degrees,
 * remembered per mode. Layout:
 *
 *   [drag] Edit: name
 *        [ ^ ]
 *   [ < ][In][Out][ > ]
 *        [ v ]
 *   [Position][5 cm v][Take][Done]
 *        [Reset position]
 *
 * Tap = selected increment; hold = continuous
 * repeats at twice it (ObjectEdit9158). Take asks
 * the activity to confirm, then retrieve the
 * object into inventory and release the HUD. */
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
    }

    /* Hold timing: first repeat after 350 ms (so a
     * tap never double-steps), then every 80 ms. */
    public static final long HOLD_DELAY_MS9158 = 350L;
    public static final long HOLD_REPEAT_MS9158 = 80L;
    /* BUILD 9.160 compact button size. */
    public static final float BUTTON_DP9160 = 44.0f;

    private final LinearLayout root;
    private final Button modeButton;
    private final TextView title;
    private final Spinner stepSpinner;
    private final Handler handler =
            new Handler(Looper.getMainLooper());
    private Runnable repeatRunnable;
    private boolean repeating;
    private boolean spinnerSync9160;
    private int mode9160 =
            ObjectEdit9158.MODE_POS9158;

    public ObjectEditPanel9158(Context context,
            final Listener listener) {
        root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setBackground(card9160(context));
        int pad = dp(context, 6.0f);
        root.setPadding(pad, pad, pad, pad);
        root.setVisibility(View.GONE);

        /* Drag handle + title, one clean row. */
        title = new TextView(context);
        title.setText("Edit object");
        title.setTextColor(0xFFFFFFFF);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP,
                12.0f);
        title.setSingleLine(true);
        title.setEllipsize(TextUtils.TruncateAt.END);
        title.setGravity(Gravity.CENTER);
        title.setPadding(pad, dp(context, 2.0f), pad,
                dp(context, 4.0f));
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
        root.addView(title, new LinearLayout
                .LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));

        LinearLayout rowUp = row(context);
        rowUp.addView(spacer(context));
        rowUp.addView(directionButton(context,
                "\u25B2", ObjectEdit9158.CTRL_UP9158,
                listener));
        rowUp.addView(spacer(context));
        root.addView(rowUp);

        LinearLayout rowMid = row(context);
        rowMid.addView(directionButton(context,
                "\u25C0", ObjectEdit9158.CTRL_LEFT9158,
                listener));
        rowMid.addView(directionButton(context,
                "In", ObjectEdit9158.CTRL_IN9158,
                listener));
        rowMid.addView(directionButton(context,
                "Out", ObjectEdit9158.CTRL_OUT9158,
                listener));
        rowMid.addView(directionButton(context,
                "\u25B6", ObjectEdit9158.CTRL_RIGHT9158,
                listener));
        root.addView(rowMid);

        LinearLayout rowDown = row(context);
        rowDown.addView(spacer(context));
        rowDown.addView(directionButton(context,
                "\u25BC", ObjectEdit9158.CTRL_DOWN9158,
                listener));
        rowDown.addView(spacer(context));
        root.addView(rowDown);

        /* Mode | increment pull-down | Take | Done,
         * one compact row. */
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
                new LinearLayout.LayoutParams(
                        dp(context, 76.0f),
                        dp(context, BUTTON_DP9160)));

        stepSpinner = new Spinner(context);
        stepSpinner.setContentDescription(
                "Movement increment");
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
        LinearLayout.LayoutParams spinLp =
                new LinearLayout.LayoutParams(
                        dp(context, 84.0f),
                        dp(context, BUTTON_DP9160));
        spinLp.leftMargin = dp(context, 4.0f);
        rowMode.addView(stepSpinner, spinLp);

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
        LinearLayout.LayoutParams takeLp =
                new LinearLayout.LayoutParams(
                        dp(context, 56.0f),
                        dp(context, BUTTON_DP9160));
        takeLp.leftMargin = dp(context, 4.0f);
        rowMode.addView(take, takeLp);

        Button done = smallButton(context, "Done");
        done.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        stopRepeat();
                        listener.onEditDone9158();
                    }
                });
        LinearLayout.LayoutParams doneLp =
                new LinearLayout.LayoutParams(
                        dp(context, 56.0f),
                        dp(context, BUTTON_DP9160));
        doneLp.leftMargin = dp(context, 4.0f);
        rowMode.addView(done, doneLp);
        root.addView(rowMode);

        /* BUILD 9.163 Reset position: restore the
         * transform captured at edit start, keep
         * editing. Own centred row so the compact
         * mode row never overflows narrow screens. */
        LinearLayout rowReset = row(context);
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
        LinearLayout.LayoutParams resetLp =
                new LinearLayout.LayoutParams(
                        dp(context, 140.0f),
                        dp(context, BUTTON_DP9160));
        resetLp.topMargin = dp(context, 4.0f);
        rowReset.addView(reset, resetLp);
        /* BUILD 9.181 Contents: add inventory items
         * into this rezzed object (Firestorm Contents
         * tab / drag-drop parity). */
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
        LinearLayout.LayoutParams contentsLp =
                new LinearLayout.LayoutParams(
                        dp(context, 96.0f),
                        dp(context, BUTTON_DP9160));
        contentsLp.topMargin = dp(context, 4.0f);
        contentsLp.leftMargin = dp(context, 4.0f);
        rowReset.addView(contents, contentsLp);
        root.addView(rowReset);
        /* BUILD 9.181 Delete: derez to Trash after
         * confirmation, own centred row so it is
         * never a fat-finger neighbour of Take. */
        LinearLayout rowDelete = row(context);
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
        LinearLayout.LayoutParams deleteLp =
                new LinearLayout.LayoutParams(
                        dp(context, 140.0f),
                        dp(context, BUTTON_DP9160));
        deleteLp.topMargin = dp(context, 4.0f);
        rowDelete.addView(delete, deleteLp);
        root.addView(rowDelete);
        /* BUILD 9.182 Colour / Texture: Firestorm
         * Texture tab parity for the edit root prim
         * (all faces or one face, chosen in the
         * picker dialogs). Own centred row under
         * Delete. */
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
        LinearLayout.LayoutParams colourLp =
                new LinearLayout.LayoutParams(
                        dp(context, 96.0f),
                        dp(context, BUTTON_DP9160));
        colourLp.topMargin = dp(context, 4.0f);
        rowAppearance.addView(colour, colourLp);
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
        LinearLayout.LayoutParams textureLp =
                new LinearLayout.LayoutParams(
                        dp(context, 96.0f),
                        dp(context, BUTTON_DP9160));
        textureLp.topMargin = dp(context, 4.0f);
        textureLp.leftMargin = dp(context, 4.0f);
        rowAppearance.addView(texture, textureLp);
        root.addView(rowAppearance);
        syncSpinner9160(context);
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
                                    13.0f);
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
        d.setCornerRadius(dp(context, 14.0f));
        d.setStroke(dp(context, 1.0f), 0x40FFFFFF);
        return d;
    }

    private static StateListDrawable buttonBg9160(
            Context context) {
        GradientDrawable normal =
                new GradientDrawable();
        normal.setColor(0xE62E3947);
        normal.setCornerRadius(dp(context, 10.0f));
        GradientDrawable pressed =
                new GradientDrawable();
        pressed.setColor(0xFF3E6FA3);
        pressed.setCornerRadius(dp(context, 10.0f));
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
                13.0f);
        b.setSingleLine(true);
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
        return row;
    }

    private View spacer(Context context) {
        View v = new View(context);
        int size = dp(context, BUTTON_DP9160);
        v.setLayoutParams(new LinearLayout
                .LayoutParams(size, size));
        return v;
    }

    private Button directionButton(Context context,
            String label, final int control,
            final Listener listener) {
        Button b = smallButton(context, label);
        int size = dp(context, BUTTON_DP9160);
        LinearLayout.LayoutParams lp =
                new LinearLayout.LayoutParams(size, size);
        lp.leftMargin = dp(context, 2.0f);
        lp.rightMargin = dp(context, 2.0f);
        lp.topMargin = dp(context, 2.0f);
        lp.bottomMargin = dp(context, 2.0f);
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
