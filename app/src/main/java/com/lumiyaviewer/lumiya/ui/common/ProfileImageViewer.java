package com.lumiyaviewer.lumiya.ui.common;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.GestureDetector;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.TextView;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.utils.UUIDPool;
import java.util.UUID;

/* BUILD 9.60: full-screen profile image viewer.
 *
 * Every profile image (main profile, First Life, pick detail,
 * group insignia) is clickable and opens the image full-screen
 * here. The viewer reuses ImageAssetView, so the full image is
 * the same asset the profile shows, loaded through the same
 * cache. Pinch zooms (1x..5x), drag pans while zoomed,
 * double-tap toggles 1x/2.5x. Escape is by construction: the
 * close button and the Back key both dismiss; nothing here
 * can trap the user.
 */
public final class ProfileImageViewer {
    public static final float MIN_SCALE = 1.0f;
    public static final float MAX_SCALE = 5.0f;
    public static final float DOUBLE_TAP_SCALE = 2.5f;

    private ProfileImageViewer() {
    }

    public static float clampScale(float scale) {
        if (scale < MIN_SCALE) {
            return MIN_SCALE;
        }
        if (scale > MAX_SCALE) {
            return MAX_SCALE;
        }
        return scale;
    }

    /* Pan is clamped so the scaled image can never be dragged
     * fully off screen: at most half the overflow each way. */
    public static float clampPan(float pan, float viewSize, float scale) {
        float maxPan = Math.max(0.0f, (viewSize * scale - viewSize) / 2.0f);
        if (pan < -maxPan) {
            return -maxPan;
        }
        if (pan > maxPan) {
            return maxPan;
        }
        return pan;
    }

    public static boolean isViewable(UUID assetID) {
        return assetID != null && !UUIDPool.ZeroUUID.equals(assetID);
    }

    /* Make a profile image clickable-to-full-screen. The asset
     * ID is read at tap time, so late profile data, refresh and
     * Change Picture are all honoured; a missing image is a
     * no-op rather than an empty viewer. */
    public static void attach(final ImageAssetView imageView) {
        if (imageView == null) {
            return;
        }
        imageView.setClickable(true);
        imageView.setFocusable(true);
        imageView.setContentDescription(
                imageView.getContext().getString(R.string.profile_view_full_image));
        TypedValue ripple = new TypedValue();
        if (imageView.getContext().getTheme().resolveAttribute(
                android.R.attr.selectableItemBackground, ripple, true)
                && ripple.resourceId != 0) {
            imageView.setForeground(
                    imageView.getContext().getDrawable(ripple.resourceId));
        }
        imageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                show(view.getContext(), imageView.getAssetID(), null);
            }
        });
    }

    public static Dialog show(Context context, UUID assetID, String title) {
        if (context == null || !isViewable(assetID)) {
            return null;
        }
        final ViewerDialog dialog = new ViewerDialog(context, assetID, title);
        dialog.show();
        return dialog;
    }

    static final class ViewerDialog extends Dialog {
        private final UUID assetID;
        private final String title;
        private ImageAssetView imageView;
        private float scale = MIN_SCALE;
        private float panX = 0.0f;
        private float panY = 0.0f;
        private float lastTouchX;
        private float lastTouchY;
        private boolean dragging;

        ViewerDialog(Context context, UUID assetID, String title) {
            super(context, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
            this.assetID = assetID;
            this.title = title;
        }

        UUID getAssetID() {
            return this.assetID;
        }

        ImageAssetView getImageView() {
            return this.imageView;
        }

        float getZoomScale() {
            return this.scale;
        }

        @Override
        protected void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            Context context = getContext();
            float density = context.getResources().getDisplayMetrics().density;

            FrameLayout root = new FrameLayout(context);
            root.setBackgroundColor(0xFF0B0B0D);
            root.setLayoutParams(new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));

            this.imageView = new ImageAssetView(context);
            this.imageView.setAssetID(this.assetID);
            this.imageView.setContentDescription(
                    context.getString(R.string.profile_view_full_image));
            root.addView(this.imageView, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));

            TextView closeButton = new TextView(context);
            closeButton.setText("\u2715");
            closeButton.setTextColor(Color.WHITE);
            closeButton.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22.0f);
            closeButton.setGravity(Gravity.CENTER);
            closeButton.setContentDescription(
                    context.getString(R.string.profile_image_close));
            int closeSize = (int) (56.0f * density);
            FrameLayout.LayoutParams closeParams =
                    new FrameLayout.LayoutParams(closeSize, closeSize);
            closeParams.gravity = Gravity.TOP | Gravity.END;
            closeButton.setLayoutParams(closeParams);
            /* BUILD 9.61: letterboxed aspect fit (ImageAssetView
             * fitRect), close affordance as a visible chip. */
            GradientDrawable chip = new GradientDrawable();
            chip.setShape(GradientDrawable.OVAL);
            chip.setColor(0x66000000);
            closeButton.setBackground(chip);
            closeButton.setClickable(true);
            closeButton.setFocusable(true);
            closeButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    dismiss();
                }
            });
            root.addView(closeButton);

            if (this.title != null && !this.title.isEmpty()) {
                TextView titleView = new TextView(context);
                titleView.setText(this.title);
                titleView.setTextColor(Color.WHITE);
                titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16.0f);
                titleView.setGravity(Gravity.CENTER);
                titleView.setPadding(
                        (int) (16.0f * density), (int) (12.0f * density),
                        (int) (16.0f * density), (int) (16.0f * density));
                FrameLayout.LayoutParams titleParams = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT);
                titleParams.gravity = Gravity.BOTTOM;
                titleView.setLayoutParams(titleParams);
                root.addView(titleView);
            }

            installZoomGestures(root);
            setContentView(root);
            setCancelable(true);
            setCanceledOnTouchOutside(true);
            Window window = getWindow();
            if (window != null) {
                window.setBackgroundDrawable(new ColorDrawable(Color.BLACK));
                window.setLayout(WindowManager.LayoutParams.MATCH_PARENT,
                        WindowManager.LayoutParams.MATCH_PARENT);
            }
        }

        private void applyTransform() {
            if (this.imageView == null) {
                return;
            }
            this.panX = clampPan(this.panX, this.imageView.getWidth(), this.scale);
            this.panY = clampPan(this.panY, this.imageView.getHeight(), this.scale);
            this.imageView.setScaleX(this.scale);
            this.imageView.setScaleY(this.scale);
            this.imageView.setTranslationX(this.panX);
            this.imageView.setTranslationY(this.panY);
        }

        private void installZoomGestures(final View root) {
            final ScaleGestureDetector scaleDetector = new ScaleGestureDetector(
                    getContext(),
                    new ScaleGestureDetector.SimpleOnScaleGestureListener() {
                        @Override
                        public boolean onScale(ScaleGestureDetector detector) {
                            scale = clampScale(scale * detector.getScaleFactor());
                            if (scale <= MIN_SCALE) {
                                panX = 0.0f;
                                panY = 0.0f;
                            }
                            applyTransform();
                            return true;
                        }
                    });
            final GestureDetector tapDetector = new GestureDetector(getContext(),
                    new GestureDetector.SimpleOnGestureListener() {
                        @Override
                        public boolean onDoubleTap(MotionEvent event) {
                            if (scale > MIN_SCALE) {
                                scale = MIN_SCALE;
                                panX = 0.0f;
                                panY = 0.0f;
                            } else {
                                scale = DOUBLE_TAP_SCALE;
                            }
                            applyTransform();
                            return true;
                        }
                    });
            root.setOnTouchListener(new View.OnTouchListener() {
                @Override
                public boolean onTouch(View view, MotionEvent event) {
                    scaleDetector.onTouchEvent(event);
                    tapDetector.onTouchEvent(event);
                    switch (event.getActionMasked()) {
                        case MotionEvent.ACTION_DOWN:
                            lastTouchX = event.getX();
                            lastTouchY = event.getY();
                            dragging = false;
                            return true;
                        case MotionEvent.ACTION_MOVE:
                            if (scale > MIN_SCALE && event.getPointerCount() == 1) {
                                float dx = event.getX() - lastTouchX;
                                float dy = event.getY() - lastTouchY;
                                if (Math.abs(dx) > 2.0f || Math.abs(dy) > 2.0f) {
                                    dragging = true;
                                }
                                panX += dx;
                                panY += dy;
                                applyTransform();
                            }
                            lastTouchX = event.getX();
                            lastTouchY = event.getY();
                            return true;
                        case MotionEvent.ACTION_UP:
                        case MotionEvent.ACTION_CANCEL:
                            dragging = false;
                            return true;
                        default:
                            return true;
                    }
                }
            });
        }
    }
}
