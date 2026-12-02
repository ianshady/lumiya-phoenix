package com.lumiyaviewer.lumiya.ui.common;

import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.view.MotionEventCompat;
import androidx.core.view.ViewCompat;
import androidx.customview.widget.ViewDragHelper;
import androidx.exifinterface.media.ExifInterface;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SwipeDismissAdvancedBehavior.kt */
/* JADX INFO: loaded from: classes8.dex */
@Metadata(d1 = {"\u0000[\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0002\b\u0002\n\u0002\b\u0004\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0012*\u0001\t\u0018\u0000 1*\b\b\u0000\u0010\u0001*\u00020\u00022\b\u0012\u0004\u0012\u0002H\u00010\u0003:\u0003123B\u0005¢\u0006\u0002\u0010\u0004J\u0010\u0010\u0016\u001a\u00020\r2\b\b\u0001\u0010\u0017\u001a\u00020\u0002J\u0010\u0010\u0018\u001a\u00020\u00192\u0006\u0010\u001a\u001a\u00020\u001bH\u0002J\u0006\u0010\u001c\u001a\u00020\u0013J%\u0010\u001d\u001a\u00020\r2\u0006\u0010\u001e\u001a\u00020\u001f2\u0006\u0010 \u001a\u00028\u00002\u0006\u0010!\u001a\u00020\"H\u0016¢\u0006\u0002\u0010#J%\u0010$\u001a\u00020\r2\u0006\u0010\u001e\u001a\u00020\u001f2\u0006\u0010 \u001a\u00028\u00002\u0006\u0010!\u001a\u00020\"H\u0016¢\u0006\u0002\u0010#J\u000e\u0010%\u001a\u00020\u00192\u0006\u0010&\u001a\u00020\u0006J\u000e\u0010'\u001a\u00020\u00192\u0006\u0010(\u001a\u00020\u0006J\u0010\u0010)\u001a\u00020\u00192\b\u0010*\u001a\u0004\u0018\u00010\u000fJ\u000e\u0010+\u001a\u00020\u00192\u0006\u0010,\u001a\u00020\u0006J\u000e\u0010-\u001a\u00020\u00192\u0006\u0010.\u001a\u00020\u0006J\u000e\u0010/\u001a\u00020\u00192\u0006\u00100\u001a\u00020\u0013R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u0016\u0010\b\u001a\b\u0012\u0004\u0012\u00028\u00000\tX\u0082\u0004¢\u0006\u0004\n\u0002\u0010\nR\u000e\u0010\u000b\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\rX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u000e\u001a\u0004\u0018\u00010\u000fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0011\u001a\u00020\rX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0012\u001a\u00020\u0013X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0014\u001a\u0004\u0018\u00010\u0015X\u0082\u000e¢\u0006\u0002\n\u0000¨\u00064"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/common/SwipeDismissAdvancedBehavior;", ExifInterface.GPS_MEASUREMENT_INTERRUPTED, "Landroid/view/View;", "Landroidx/coordinatorlayout/widget/CoordinatorLayout$Behavior;", "()V", "mAlphaEndSwipeDistance", "", "mAlphaStartSwipeDistance", "mDragCallback", "com/lumiyaviewer/lumiya/ui/common/SwipeDismissAdvancedBehavior$mDragCallback$1", "Lcom/lumiyaviewer/lumiya/ui/common/SwipeDismissAdvancedBehavior$mDragCallback$1;", "mDragDismissThreshold", "mIgnoreEvents", "", "mListener", "Lcom/lumiyaviewer/lumiya/ui/common/SwipeDismissAdvancedBehavior$OnDismissListener;", "mSensitivity", "mSensitivitySet", "mSwipeDirection", "", "mViewDragHelper", "Landroidx/customview/widget/ViewDragHelper;", "canSwipeDismissView", "view", "ensureViewDragHelper", "", "viewGroup", "Landroid/view/ViewGroup;", "getDragState", "onInterceptTouchEvent", "coordinatorLayout", "Landroidx/coordinatorlayout/widget/CoordinatorLayout;", "v", "motionEvent", "Landroid/view/MotionEvent;", "(Landroidx/coordinatorlayout/widget/CoordinatorLayout;Landroid/view/View;Landroid/view/MotionEvent;)Z", "onTouchEvent", "setDragDismissDistance", "dragDismissDistance", "setEndAlphaSwipeDistance", "endAlphaSwipeDistance", "setListener", "onDismissListener", "setSensitivity", "sensitivity", "setStartAlphaSwipeDistance", "startAlphaSwipeDistance", "setSwipeDirection", "swipeDirection", "Companion", "OnDismissListener", "SettleRunnable", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class SwipeDismissAdvancedBehavior<V extends View> extends CoordinatorLayout.Behavior<V> {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final float DEFAULT_ALPHA_END_DISTANCE = 1.0f;
    private static final float DEFAULT_ALPHA_START_DISTANCE = 0.0f;
    private static final float DEFAULT_DRAG_DISMISS_THRESHOLD = 1.0f;
    public static final int STATE_DRAGGING = 1;
    public static final int STATE_IDLE = 0;
    public static final int STATE_SETTLING = 2;
    public static final int SWIPE_DIRECTION_ANY = 15;
    public static final int SWIPE_DIRECTION_DOWN = 8;
    public static final int SWIPE_DIRECTION_LEFT = 1;
    public static final int SWIPE_DIRECTION_RIGHT = 2;
    public static final int SWIPE_DIRECTION_UP = 4;
    public static final int SWIPE_DIRECTION_X = 3;
    public static final int SWIPE_DIRECTION_Y = 12;
    private float mAlphaStartSwipeDistance;
    private boolean mIgnoreEvents;
    private OnDismissListener mListener;
    private float mSensitivity;
    private boolean mSensitivitySet;
    private ViewDragHelper mViewDragHelper;
    private int mSwipeDirection = 15;
    private float mDragDismissThreshold = 1.0f;
    private float mAlphaEndSwipeDistance = 1.0f;
    private final ViewDragHelper.Callback mDragCallback = new ViewDragHelper.Callback() { // from class: com.lumiyaviewer.lumiya.ui.common.SwipeDismissAdvancedBehavior$mDragCallback$1
        private int mOriginalCapturedViewLeft;
        private int mOriginalCapturedViewTop;

        private final boolean shouldDismiss(View view, float f, float f2) {
            float scaledMinimumFlingVelocity = ViewConfiguration.get(view.getContext()).getScaledMinimumFlingVelocity();
            if (f < (-scaledMinimumFlingVelocity) && (((SwipeDismissAdvancedBehavior) SwipeDismissAdvancedBehavior.this).mSwipeDirection & 1) != 0) {
                return true;
            }
            if (f > scaledMinimumFlingVelocity && (((SwipeDismissAdvancedBehavior) SwipeDismissAdvancedBehavior.this).mSwipeDirection & 2) != 0) {
                return true;
            }
            if (f2 < (-scaledMinimumFlingVelocity) && (((SwipeDismissAdvancedBehavior) SwipeDismissAdvancedBehavior.this).mSwipeDirection & 4) != 0) {
                return true;
            }
            if (f2 > scaledMinimumFlingVelocity && (((SwipeDismissAdvancedBehavior) SwipeDismissAdvancedBehavior.this).mSwipeDirection & 8) != 0) {
                return true;
            }
            int left = view.getLeft() - this.mOriginalCapturedViewLeft;
            int round = Math.round(view.getWidth() * ((SwipeDismissAdvancedBehavior) SwipeDismissAdvancedBehavior.this).mDragDismissThreshold);
            if (left < (-round) && (((SwipeDismissAdvancedBehavior) SwipeDismissAdvancedBehavior.this).mSwipeDirection & 1) != 0) {
                return true;
            }
            if (left > round && (((SwipeDismissAdvancedBehavior) SwipeDismissAdvancedBehavior.this).mSwipeDirection & 2) != 0) {
                return true;
            }
            int top = view.getTop() - this.mOriginalCapturedViewTop;
            int round2 = Math.round(view.getHeight() * ((SwipeDismissAdvancedBehavior) SwipeDismissAdvancedBehavior.this).mDragDismissThreshold);
            if (top >= (-round2) || (((SwipeDismissAdvancedBehavior) SwipeDismissAdvancedBehavior.this).mSwipeDirection & 4) == 0) {
                return top > round2 && (((SwipeDismissAdvancedBehavior) SwipeDismissAdvancedBehavior.this).mSwipeDirection & 8) != 0;
            }
            return true;
        }

        @Override // androidx.customview.widget.ViewDragHelper.Callback
        public int clampViewPositionHorizontal(View view, int i, int i2) {
            Intrinsics.checkNotNullParameter(view, "view");
            if (view.getTop() != this.mOriginalCapturedViewTop) {
                return this.mOriginalCapturedViewLeft;
            }
            return SwipeDismissAdvancedBehavior.INSTANCE.clamp(this.mOriginalCapturedViewLeft - ((((SwipeDismissAdvancedBehavior) SwipeDismissAdvancedBehavior.this).mSwipeDirection & 1) != 0 ? view.getWidth() : 0), i, ((((SwipeDismissAdvancedBehavior) SwipeDismissAdvancedBehavior.this).mSwipeDirection & 2) != 0 ? view.getWidth() : 0) + this.mOriginalCapturedViewLeft);
        }

        @Override // androidx.customview.widget.ViewDragHelper.Callback
        public int clampViewPositionVertical(View view, int i, int i2) {
            Intrinsics.checkNotNullParameter(view, "view");
            if (view.getLeft() != this.mOriginalCapturedViewLeft) {
                return this.mOriginalCapturedViewTop;
            }
            return SwipeDismissAdvancedBehavior.INSTANCE.clamp(this.mOriginalCapturedViewTop - ((((SwipeDismissAdvancedBehavior) SwipeDismissAdvancedBehavior.this).mSwipeDirection & 4) != 0 ? view.getHeight() : 0), i, ((((SwipeDismissAdvancedBehavior) SwipeDismissAdvancedBehavior.this).mSwipeDirection & 8) != 0 ? view.getHeight() : 0) + this.mOriginalCapturedViewTop);
        }

        @Override // androidx.customview.widget.ViewDragHelper.Callback
        public int getViewHorizontalDragRange(View view) {
            Intrinsics.checkNotNullParameter(view, "view");
            if ((((SwipeDismissAdvancedBehavior) SwipeDismissAdvancedBehavior.this).mSwipeDirection & 3) != 0) {
                return view.getWidth();
            }
            return 0;
        }

        @Override // androidx.customview.widget.ViewDragHelper.Callback
        public int getViewVerticalDragRange(View view) {
            Intrinsics.checkNotNullParameter(view, "view");
            if ((((SwipeDismissAdvancedBehavior) SwipeDismissAdvancedBehavior.this).mSwipeDirection & 12) != 0) {
                return view.getWidth();
            }
            return 0;
        }

        @Override // androidx.customview.widget.ViewDragHelper.Callback
        public void onViewCaptured(View view, int i) {
            Intrinsics.checkNotNullParameter(view, "view");
            this.mOriginalCapturedViewLeft = view.getLeft();
            this.mOriginalCapturedViewTop = view.getTop();
        }

        @Override // androidx.customview.widget.ViewDragHelper.Callback
        public void onViewDragStateChanged(int i) {
            SwipeDismissAdvancedBehavior.OnDismissListener onDismissListener = ((SwipeDismissAdvancedBehavior) SwipeDismissAdvancedBehavior.this).mListener;
            if (onDismissListener != null) {
                onDismissListener.onDragStateChanged(i);
            }
        }

        @Override // androidx.customview.widget.ViewDragHelper.Callback
        public void onViewPositionChanged(View view, int i, int i2, int i3, int i4) {
            Intrinsics.checkNotNullParameter(view, "view");
            int abs = (((SwipeDismissAdvancedBehavior) SwipeDismissAdvancedBehavior.this).mSwipeDirection & 3) != 0 ? Math.abs(i - this.mOriginalCapturedViewLeft) : 0;
            int abs2 = (((SwipeDismissAdvancedBehavior) SwipeDismissAdvancedBehavior.this).mSwipeDirection & 12) != 0 ? Math.abs(i2 - this.mOriginalCapturedViewTop) : 0;
            if (abs == 0 && abs2 == 0) {
                ViewCompat.setAlpha(view, 1.0f);
            } else {
                ViewCompat.setAlpha(view, 1.0f - Math.max(SwipeDismissAdvancedBehavior.INSTANCE.clamp(0.0f, SwipeDismissAdvancedBehavior.INSTANCE.fraction(view.getWidth() * ((SwipeDismissAdvancedBehavior) SwipeDismissAdvancedBehavior.this).mAlphaStartSwipeDistance, view.getWidth() * ((SwipeDismissAdvancedBehavior) SwipeDismissAdvancedBehavior.this).mAlphaEndSwipeDistance, abs), 1.0f), SwipeDismissAdvancedBehavior.INSTANCE.clamp(0.0f, SwipeDismissAdvancedBehavior.INSTANCE.fraction(view.getHeight() * ((SwipeDismissAdvancedBehavior) SwipeDismissAdvancedBehavior.this).mAlphaStartSwipeDistance, view.getHeight() * ((SwipeDismissAdvancedBehavior) SwipeDismissAdvancedBehavior.this).mAlphaEndSwipeDistance, abs2), 1.0f)));
            }
        }

        @Override // androidx.customview.widget.ViewDragHelper.Callback
        public void onViewReleased(View view, float f, float f2) {
            int left2;
            int top2;
            boolean z;
            SwipeDismissAdvancedBehavior.OnDismissListener onDismissListener;
            Intrinsics.checkNotNullParameter(view, "view");
            int width = view.getWidth();
            int height = view.getHeight();
            int left = view.getLeft();
            int top = view.getTop();
            if (shouldDismiss(view, f, f2)) {
                float scaledMinimumFlingVelocity = ViewConfiguration.get(view.getContext()).getScaledMinimumFlingVelocity();
                if (f >= (-scaledMinimumFlingVelocity) || (((SwipeDismissAdvancedBehavior) SwipeDismissAdvancedBehavior.this).mSwipeDirection & 1) == 0) {
                    if (f <= scaledMinimumFlingVelocity || (((SwipeDismissAdvancedBehavior) SwipeDismissAdvancedBehavior.this).mSwipeDirection & 2) == 0) {
                        if (f2 >= (-scaledMinimumFlingVelocity) || (((SwipeDismissAdvancedBehavior) SwipeDismissAdvancedBehavior.this).mSwipeDirection & 4) == 0) {
                            if (f2 > scaledMinimumFlingVelocity && (((SwipeDismissAdvancedBehavior) SwipeDismissAdvancedBehavior.this).mSwipeDirection & 8) != 0) {
                                top = this.mOriginalCapturedViewTop + height;
                            }
                        } else {
                            top = this.mOriginalCapturedViewTop - height;
                        }
                    } else {
                        left = this.mOriginalCapturedViewLeft + width;
                    }
                } else {
                    left = this.mOriginalCapturedViewLeft - width;
                }
                left2 = left;
                top2 = top;
                z = true;
            } else {
                left2 = this.mOriginalCapturedViewLeft;
                top2 = this.mOriginalCapturedViewTop;
                z = false;
            }
            ViewDragHelper viewDragHelper = ((SwipeDismissAdvancedBehavior) SwipeDismissAdvancedBehavior.this).mViewDragHelper;
            if (viewDragHelper != null && viewDragHelper.settleCapturedViewAt(left2, top2)) {
                ViewCompat.postOnAnimation(view, new SwipeDismissAdvancedBehavior.SettleRunnable(SwipeDismissAdvancedBehavior.this, view, z));
            } else {
                if (!z || ((SwipeDismissAdvancedBehavior) SwipeDismissAdvancedBehavior.this).mListener == null || (onDismissListener = ((SwipeDismissAdvancedBehavior) SwipeDismissAdvancedBehavior.this).mListener) == null) {
                    return;
                }
                onDismissListener.onDismiss(view);
            }
        }

        @Override // androidx.customview.widget.ViewDragHelper.Callback
        public boolean tryCaptureView(View view, int i) {
            Intrinsics.checkNotNullParameter(view, "view");
            return SwipeDismissAdvancedBehavior.this.canSwipeDismissView(view);
        }
    };

    /* JADX INFO: compiled from: SwipeDismissAdvancedBehavior.kt */
    @Metadata(d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\bf\u0018\u00002\u00020\u0001J\u0010\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u0005H&J\u0010\u0010\u0006\u001a\u00020\u00032\u0006\u0010\u0007\u001a\u00020\bH&¨\u0006\t"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/common/SwipeDismissAdvancedBehavior$OnDismissListener;", "", "onDismiss", "", "view", "Landroid/view/View;", "onDragStateChanged", "i", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public interface OnDismissListener {
        void onDismiss(View view);

        void onDragStateChanged(int i);
    }

    @JvmStatic
    public static final float clamp(float f, float f2, float f3) {
        return INSTANCE.clamp(f, f2, f3);
    }

    @JvmStatic
    public static final int clamp(int i, int i2, int i3) {
        return INSTANCE.clamp(i, i2, i3);
    }

    @JvmStatic
    public static final float fraction(float f, float f2, float f3) {
        return INSTANCE.fraction(f, f2, f3);
    }

    /* JADX INFO: compiled from: SwipeDismissAdvancedBehavior.kt */
    @Metadata(d1 = {"\u0000\u001c\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0002\b\u0003\n\u0002\u0010\b\n\u0002\b\u0012\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J \u0010\u0012\u001a\u00020\u00042\u0006\u0010\u0013\u001a\u00020\u00042\u0006\u0010\u0014\u001a\u00020\u00042\u0006\u0010\u0015\u001a\u00020\u0004H\u0007J \u0010\u0012\u001a\u00020\b2\u0006\u0010\u0016\u001a\u00020\b2\u0006\u0010\u0017\u001a\u00020\b2\u0006\u0010\u0018\u001a\u00020\bH\u0007J \u0010\u0019\u001a\u00020\u00042\u0006\u0010\u0013\u001a\u00020\u00042\u0006\u0010\u0014\u001a\u00020\u00042\u0006\u0010\u0015\u001a\u00020\u0004H\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\bX\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\bX\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\bX\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\bX\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\bX\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\bX\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\bX\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\bX\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0011\u001a\u00020\bX\u0086T¢\u0006\u0002\n\u0000¨\u0006\u001a"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/common/SwipeDismissAdvancedBehavior$Companion;", "", "()V", "DEFAULT_ALPHA_END_DISTANCE", "", "DEFAULT_ALPHA_START_DISTANCE", "DEFAULT_DRAG_DISMISS_THRESHOLD", "STATE_DRAGGING", "", "STATE_IDLE", "STATE_SETTLING", "SWIPE_DIRECTION_ANY", "SWIPE_DIRECTION_DOWN", "SWIPE_DIRECTION_LEFT", "SWIPE_DIRECTION_RIGHT", "SWIPE_DIRECTION_UP", "SWIPE_DIRECTION_X", "SWIPE_DIRECTION_Y", "clamp", "f", "f2", "f3", "i", "i2", "i3", "fraction", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final float clamp(float f, float f2, float f3) {
            return Math.min(Math.max(f, f2), f3);
        }

        @JvmStatic
        public final int clamp(int i, int i2, int i3) {
            return Math.min(Math.max(i, i2), i3);
        }

        @JvmStatic
        public final float fraction(float f, float f2, float f3) {
            return (f3 - f) / (f2 - f);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: compiled from: SwipeDismissAdvancedBehavior.kt */
    @Metadata(d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\b\u0082\u0004\u0018\u00002\u00020\u0001B\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006J\b\u0010\u0007\u001a\u00020\bH\u0016R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\t"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/common/SwipeDismissAdvancedBehavior$SettleRunnable;", "Ljava/lang/Runnable;", "mView", "Landroid/view/View;", "mDismiss", "", "(Lcom/lumiyaviewer/lumiya/ui/common/SwipeDismissAdvancedBehavior;Landroid/view/View;Z)V", "run", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    final class SettleRunnable implements Runnable {
        private final boolean mDismiss;
        private final View mView;
        final /* synthetic */ SwipeDismissAdvancedBehavior<V> this$0;

        public SettleRunnable(SwipeDismissAdvancedBehavior this$0, View mView, boolean mDismiss) {
            Intrinsics.checkNotNullParameter(mView, "mView");
            this.this$0 = this$0;
            this.mView = mView;
            this.mDismiss = mDismiss;
        }

        @Override // java.lang.Runnable
        public void run() {
            OnDismissListener onDismissListener;
            ViewDragHelper viewDragHelper = ((SwipeDismissAdvancedBehavior) this.this$0).mViewDragHelper;
            if (viewDragHelper != null && viewDragHelper.continueSettling(true)) {
                ViewCompat.postOnAnimation(this.mView, this);
            } else {
                if (!this.mDismiss || ((SwipeDismissAdvancedBehavior) this.this$0).mListener == null || (onDismissListener = ((SwipeDismissAdvancedBehavior) this.this$0).mListener) == null) {
                    return;
                }
                onDismissListener.onDismiss(this.mView);
            }
        }
    }

    private final void ensureViewDragHelper(ViewGroup viewGroup) {
        if (this.mViewDragHelper == null) {
            this.mViewDragHelper = this.mSensitivitySet ? ViewDragHelper.create(viewGroup, this.mSensitivity, this.mDragCallback) : ViewDragHelper.create(viewGroup, this.mDragCallback);
        }
    }

    public final boolean canSwipeDismissView(View view) {
        Intrinsics.checkNotNullParameter(view, "view");
        return true;
    }

    public final int getDragState() {
        ViewDragHelper viewDragHelper = this.mViewDragHelper;
        if (viewDragHelper != null) {
            return viewDragHelper.getViewDragState();
        }
        return 0;
    }

    @Override // androidx.coordinatorlayout.widget.CoordinatorLayout.Behavior
    public boolean onInterceptTouchEvent(CoordinatorLayout coordinatorLayout, V v, MotionEvent motionEvent) {
        Intrinsics.checkNotNullParameter(coordinatorLayout, "coordinatorLayout");
        Intrinsics.checkNotNullParameter(v, "v");
        Intrinsics.checkNotNullParameter(motionEvent, "motionEvent");
        switch (MotionEventCompat.getActionMasked(motionEvent)) {
            case 1:
            case 3:
                if (this.mIgnoreEvents) {
                    this.mIgnoreEvents = false;
                    return false;
                }
                break;
            case 2:
            default:
                this.mIgnoreEvents = !coordinatorLayout.isPointInChildBounds(v, (int) motionEvent.getX(), (int) motionEvent.getY());
                break;
        }
        if (this.mIgnoreEvents) {
            return false;
        }
        ensureViewDragHelper(coordinatorLayout);
        ViewDragHelper viewDragHelper = this.mViewDragHelper;
        if (viewDragHelper != null) {
            return viewDragHelper.shouldInterceptTouchEvent(motionEvent);
        }
        return false;
    }

    @Override // androidx.coordinatorlayout.widget.CoordinatorLayout.Behavior
    public boolean onTouchEvent(CoordinatorLayout coordinatorLayout, V v, MotionEvent motionEvent) {
        Intrinsics.checkNotNullParameter(coordinatorLayout, "coordinatorLayout");
        Intrinsics.checkNotNullParameter(v, "v");
        Intrinsics.checkNotNullParameter(motionEvent, "motionEvent");
        ViewDragHelper viewDragHelper = this.mViewDragHelper;
        if (viewDragHelper == null) {
            return false;
        }
        viewDragHelper.processTouchEvent(motionEvent);
        return true;
    }

    public final void setDragDismissDistance(float dragDismissDistance) {
        this.mDragDismissThreshold = INSTANCE.clamp(0.0f, dragDismissDistance, 1.0f);
    }

    public final void setEndAlphaSwipeDistance(float endAlphaSwipeDistance) {
        this.mAlphaEndSwipeDistance = INSTANCE.clamp(0.0f, endAlphaSwipeDistance, 1.0f);
    }

    public final void setListener(OnDismissListener onDismissListener) {
        this.mListener = onDismissListener;
    }

    public final void setSensitivity(float sensitivity) {
        this.mSensitivity = sensitivity;
        this.mSensitivitySet = true;
    }

    public final void setStartAlphaSwipeDistance(float startAlphaSwipeDistance) {
        this.mAlphaStartSwipeDistance = INSTANCE.clamp(0.0f, startAlphaSwipeDistance, 1.0f);
    }

    public final void setSwipeDirection(int swipeDirection) {
        this.mSwipeDirection = swipeDirection;
    }
}
