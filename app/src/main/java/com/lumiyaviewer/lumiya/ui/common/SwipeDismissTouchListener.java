package com.lumiyaviewer.lumiya.ui.common;

import android.R;
import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import androidx.core.app.NotificationCompat;
import com.lumiyaviewer.lumiya.Debug;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SwipeDismissTouchListener.kt */
/* JADX INFO: loaded from: classes8.dex */
@Metadata(d1 = {"\u0000R\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0007\n\u0002\u0010\t\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\n\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0002\b\u0002\u0018\u00002\u00020\u0001:\u0001+B?\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\b\u0010\u0004\u001a\u0004\u0018\u00010\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u0012\u0006\u0010\b\u001a\u00020\t\u0012\u0006\u0010\n\u001a\u00020\t\u0012\u0006\u0010\u000b\u001a\u00020\t\u0012\u0006\u0010\f\u001a\u00020\t¢\u0006\u0002\u0010\rJ\u0010\u0010$\u001a\u00020\t2\u0006\u0010%\u001a\u00020&H\u0016J\u0010\u0010'\u001a\u00020\t2\u0006\u0010%\u001a\u00020&H\u0016J\u0010\u0010(\u001a\u00020\t2\u0006\u0010%\u001a\u00020&H\u0016J\u0006\u0010)\u001a\u00020*R\u000e\u0010\n\u001a\u00020\tX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\tX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\tX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\tX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\tX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\tX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\u0011X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0012\u001a\u00020\u0013X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0014\u001a\u00020\u0013X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0015\u001a\u00020\u0016X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0017\u001a\u00020\u0016X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0018\u001a\u00020\u0016X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0019\u001a\u00020\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001a\u001a\u00020\u0016X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001b\u001a\u00020\u0016X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001c\u001a\u00020\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001d\u001a\u00020\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0004\u001a\u0004\u0018\u00010\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u001e\u001a\u00020\u0013X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001f\u001a\u00020\u0013X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010 \u001a\u0004\u0018\u00010!X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\"\u001a\u00020\u0016X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010#\u001a\u00020\u0016X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006,"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/common/SwipeDismissTouchListener;", "Lcom/lumiyaviewer/lumiya/ui/common/OnInterceptTouchEventListener;", "mView", "Landroid/view/View;", "mToken", "", "mCallbacks", "Lcom/lumiyaviewer/lumiya/ui/common/SwipeDismissTouchListener$DismissCallbacks;", "canSwipeUp", "", "canSwipeDown", "canSwipeLeft", "canSwipeRight", "(Landroid/view/View;Ljava/lang/Object;Lcom/lumiyaviewer/lumiya/ui/common/SwipeDismissTouchListener$DismissCallbacks;ZZZZ)V", "canSwipeX", "canSwipeY", "mAnimationTime", "", "mDownX", "", "mDownY", "mMaxFlingVelocity", "", "mMinFlingVelocity", "mSlop", "mSwiping", "mSwipingSlopX", "mSwipingSlopY", "mSwipingX", "mSwipingY", "mTranslationX", "mTranslationY", "mVelocityTracker", "Landroid/view/VelocityTracker;", "mViewHeight", "mViewWidth", "dispatchTouchEvent", NotificationCompat.CATEGORY_EVENT, "Landroid/view/MotionEvent;", "onInterceptTouchEvent", "onTouchEvent", "performDismiss", "", "DismissCallbacks", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class SwipeDismissTouchListener implements OnInterceptTouchEventListener {
    private final boolean canSwipeDown;
    private final boolean canSwipeLeft;
    private final boolean canSwipeRight;
    private final boolean canSwipeUp;
    private final boolean canSwipeX;
    private final boolean canSwipeY;
    private final long mAnimationTime;
    private final DismissCallbacks mCallbacks;
    private float mDownX;
    private float mDownY;
    private final int mMaxFlingVelocity;
    private final int mMinFlingVelocity;
    private final int mSlop;
    private boolean mSwiping;
    private int mSwipingSlopX;
    private int mSwipingSlopY;
    private boolean mSwipingX;
    private boolean mSwipingY;
    private final Object mToken;
    private float mTranslationX;
    private float mTranslationY;
    private VelocityTracker mVelocityTracker;
    private final View mView;
    private int mViewHeight;
    private int mViewWidth;

    /* JADX INFO: compiled from: SwipeDismissTouchListener.kt */
    @Metadata(d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\bf\u0018\u00002\u00020\u0001J\u0012\u0010\u0002\u001a\u00020\u00032\b\u0010\u0004\u001a\u0004\u0018\u00010\u0001H&J\u001a\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\b2\b\u0010\u0004\u001a\u0004\u0018\u00010\u0001H&¨\u0006\t"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/common/SwipeDismissTouchListener$DismissCallbacks;", "", "canDismiss", "", "obj", "onDismiss", "", "view", "Landroid/view/View;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public interface DismissCallbacks {
        boolean canDismiss(Object obj);

        void onDismiss(View view, Object obj);
    }

    public SwipeDismissTouchListener(View mView, Object mToken, DismissCallbacks mCallbacks, boolean canSwipeUp, boolean canSwipeDown, boolean canSwipeLeft, boolean canSwipeRight) {
        Intrinsics.checkNotNullParameter(mView, "mView");
        Intrinsics.checkNotNullParameter(mCallbacks, "mCallbacks");
        this.mView = mView;
        this.mToken = mToken;
        this.mCallbacks = mCallbacks;
        this.canSwipeUp = canSwipeUp;
        this.canSwipeDown = canSwipeDown;
        this.canSwipeLeft = canSwipeLeft;
        this.canSwipeRight = canSwipeRight;
        this.canSwipeX = this.canSwipeLeft || this.canSwipeRight;
        this.canSwipeY = this.canSwipeUp || this.canSwipeDown;
        this.mViewWidth = 1;
        this.mViewHeight = 1;
        ViewConfiguration viewConfiguration = ViewConfiguration.get(this.mView.getContext());
        this.mSlop = viewConfiguration.getScaledTouchSlop();
        this.mMinFlingVelocity = viewConfiguration.getScaledMinimumFlingVelocity() * 16;
        this.mMaxFlingVelocity = viewConfiguration.getScaledMaximumFlingVelocity();
        this.mAnimationTime = this.mView.getContext().getResources().getInteger(R.integer.config_shortAnimTime);
    }

    public final void performDismiss() {
        final ViewGroup.LayoutParams layoutParams = this.mView.getLayoutParams();
        final int height = this.mView.getHeight();
        ValueAnimator duration = ValueAnimator.ofInt(height, 1).setDuration(this.mAnimationTime);
        duration.addListener(new AnimatorListenerAdapter() { // from class: com.lumiyaviewer.lumiya.ui.common.SwipeDismissTouchListener.performDismiss.1
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                Intrinsics.checkNotNullParameter(animator, "animator");
                SwipeDismissTouchListener.this.mCallbacks.onDismiss(SwipeDismissTouchListener.this.mView, SwipeDismissTouchListener.this.mToken);
                SwipeDismissTouchListener.this.mView.setAlpha(1.0f);
                SwipeDismissTouchListener.this.mView.setTranslationX(0.0f);
                SwipeDismissTouchListener.this.mView.setTranslationY(0.0f);
                layoutParams.height = height;
                SwipeDismissTouchListener.this.mView.setLayoutParams(layoutParams);
            }
        });
        duration.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.lumiyaviewer.lumiya.ui.common.SwipeDismissTouchListener$$ExternalSyntheticLambda0
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public final void onAnimationUpdate(ValueAnimator valueAnimator) {
                SwipeDismissTouchListener.performDismiss$lambda$0(layoutParams, SwipeDismissTouchListener.this, valueAnimator);
            }
        });
        duration.start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void performDismiss$lambda$0(ViewGroup.LayoutParams $layoutParams, SwipeDismissTouchListener this$0, ValueAnimator valueAnimator) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(valueAnimator, "valueAnimator");
        Object animatedValue = valueAnimator.getAnimatedValue();
        Intrinsics.checkNotNull(animatedValue, "null cannot be cast to non-null type kotlin.Int");
        $layoutParams.height = ((Integer) animatedValue).intValue();
        this$0.mView.setLayoutParams($layoutParams);
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.OnInterceptTouchEventListener
    public boolean dispatchTouchEvent(MotionEvent event) {
        Intrinsics.checkNotNullParameter(event, "event");
        return false;
    }

    /* JADX WARN: Code duplicated, block: B:173:0x02d5  */
    /* JADX WARN: Code duplicated, block: B:205:0x0321  */
    @Override // com.lumiyaviewer.lumiya.ui.common.OnInterceptTouchEventListener
    public boolean onInterceptTouchEvent(MotionEvent event) {
        float translateX;
        boolean dismiss;
        float translateX2;
        boolean z;
        boolean z2;
        VelocityTracker velocityTracker;
        boolean z3;
        boolean z4;
        int i;
        int i2;
        Intrinsics.checkNotNullParameter(event, "event");
        event.offsetLocation(this.mTranslationX, this.mTranslationY);
        if (this.mViewWidth < 2) {
            this.mViewWidth = this.mView.getWidth();
        }
        if (this.mViewHeight < 2) {
            this.mViewHeight = this.mView.getHeight();
        }
        switch (event.getActionMasked()) {
            case 0:
                this.mDownX = event.getRawX();
                this.mDownY = event.getRawY();
                Debug.Printf("SwipeSwipe: action down x %f y %f", Float.valueOf(this.mDownX), Float.valueOf(this.mDownY));
                if (this.mCallbacks.canDismiss(this.mToken)) {
                    this.mVelocityTracker = VelocityTracker.obtain();
                    VelocityTracker velocityTracker2 = this.mVelocityTracker;
                    if (velocityTracker2 != null) {
                        velocityTracker2.addMovement(event);
                        return true;
                    }
                    return true;
                }
                return true;
            case 1:
                VelocityTracker velocityTracker3 = this.mVelocityTracker;
                if (velocityTracker3 == null) {
                    return false;
                }
                float rawX = event.getRawX() - this.mDownX;
                float rawY = event.getRawY() - this.mDownY;
                velocityTracker3.addMovement(event);
                velocityTracker3.computeCurrentVelocity(1000);
                float xVelocity = velocityTracker3.getXVelocity();
                float yVelocity = velocityTracker3.getYVelocity();
                float abs = Math.abs(xVelocity);
                float abs2 = Math.abs(yVelocity);
                if (this.mSwiping && this.mSwipingX && this.canSwipeRight && rawX > this.mViewWidth / 2) {
                    dismiss = true;
                    translateX2 = this.mViewWidth;
                    translateX = 0.0f;
                } else if (this.mSwiping && this.mSwipingX && this.canSwipeLeft && rawX < (-(this.mViewWidth / 2))) {
                    dismiss = true;
                    translateX2 = -this.mViewWidth;
                    translateX = 0.0f;
                } else if (this.mSwiping && this.mSwipingY && this.canSwipeDown && rawY > this.mViewHeight / 2) {
                    dismiss = true;
                    float translateY = this.mViewHeight;
                    translateX = translateY;
                    translateX2 = 0.0f;
                } else if (this.mSwiping && this.mSwipingY && this.canSwipeUp && rawY < (-(this.mViewHeight / 2))) {
                    dismiss = true;
                    float translateY2 = -this.mViewHeight;
                    translateX = translateY2;
                    translateX2 = 0.0f;
                } else if (this.mMinFlingVelocity <= abs && abs <= this.mMaxFlingVelocity && abs2 < abs && this.mSwiping && this.mSwipingX) {
                    if ((xVelocity < 0.0f) != (rawX < 0.0f)) {
                        z2 = false;
                    } else {
                        if (xVelocity < 0.0f ? this.canSwipeLeft : this.canSwipeRight) {
                            z2 = true;
                        } else {
                            z2 = false;
                        }
                    }
                    dismiss = z2;
                    translateX2 = xVelocity < 0.0f ? -this.mViewWidth : this.mViewWidth;
                    translateX = 0.0f;
                } else if (this.mMinFlingVelocity <= abs2 && abs2 <= this.mMaxFlingVelocity && abs < abs2 && this.mSwiping && this.mSwipingY) {
                    if ((yVelocity < 0.0f) != (rawY < 0.0f)) {
                        z = false;
                    } else {
                        if (yVelocity < 0.0f ? this.canSwipeUp : this.canSwipeDown) {
                            z = true;
                        } else {
                            z = false;
                        }
                    }
                    dismiss = z;
                    float translateY3 = yVelocity < 0.0f ? -this.mViewHeight : this.mViewHeight;
                    translateX = translateY3;
                    translateX2 = 0.0f;
                } else {
                    translateX = 0.0f;
                    dismiss = false;
                    translateX2 = 0.0f;
                }
                if (dismiss) {
                    this.mView.animate().translationX(translateX2).translationY(translateX).alpha(0.0f).setDuration(this.mAnimationTime).setListener(new AnimatorListenerAdapter() { // from class: com.lumiyaviewer.lumiya.ui.common.SwipeDismissTouchListener.onInterceptTouchEvent.1
                        @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                        public void onAnimationEnd(Animator animator) {
                            Intrinsics.checkNotNullParameter(animator, "animator");
                            SwipeDismissTouchListener.this.performDismiss();
                        }
                    });
                    velocityTracker = null;
                } else if (this.mSwiping) {
                    velocityTracker = null;
                    this.mView.animate().translationX(0.0f).translationY(0.0f).alpha(1.0f).setDuration(this.mAnimationTime).setListener(null);
                } else {
                    velocityTracker = null;
                }
                velocityTracker3.recycle();
                this.mVelocityTracker = velocityTracker;
                this.mTranslationX = 0.0f;
                this.mTranslationY = 0.0f;
                this.mDownX = 0.0f;
                this.mDownY = 0.0f;
                this.mSwiping = false;
                this.mSwipingX = false;
                this.mSwipingY = false;
                return false;
            case 2:
                Debug.Printf("SwipeSwipe: action move x %f y %f", Float.valueOf(this.mDownX), Float.valueOf(this.mDownY));
                VelocityTracker velocityTracker4 = this.mVelocityTracker;
                if (velocityTracker4 != null) {
                    velocityTracker4.addMovement(event);
                    float rawX2 = event.getRawX() - this.mDownX;
                    float rawY2 = event.getRawY() - this.mDownY;
                    if (!this.mSwiping) {
                        boolean z5 = (rawX2 >= ((float) (-this.mSlop)) || Math.abs(rawY2) >= Math.abs(rawX2) / 2.0f) ? false : this.canSwipeLeft;
                        boolean z6 = (rawX2 <= ((float) this.mSlop) || Math.abs(rawY2) >= Math.abs(rawX2) / 2.0f) ? false : this.canSwipeRight;
                        boolean z7 = (rawY2 >= ((float) (-this.mSlop)) || Math.abs(rawX2) >= Math.abs(rawY2) / 2.0f) ? false : this.canSwipeUp;
                        boolean z8 = (rawY2 <= ((float) this.mSlop) || Math.abs(rawX2) >= Math.abs(rawY2) / 2.0f) ? false : this.canSwipeDown;
                        if (z5) {
                            z6 = true;
                        }
                        boolean z9 = !z7 ? z8 : true;
                        if (!z6) {
                            z3 = z6;
                            boolean z10 = z9;
                            z4 = z10;
                        } else if (!z9) {
                            z3 = z6;
                            boolean z11 = z9;
                            z4 = z11;
                        } else if (Math.abs(rawX2) >= Math.abs(rawY2)) {
                            z3 = z6;
                            z4 = false;
                        } else {
                            boolean z12 = z9;
                            z3 = false;
                            z4 = z12;
                        }
                        if (z3 || z4) {
                            this.mSwiping = true;
                            this.mSwipingX = z3;
                            this.mSwipingY = z4;
                            if (z3) {
                                i = this.mSlop;
                                if (rawX2 <= 0.0f) {
                                    i = -i;
                                }
                            } else {
                                i = 0;
                            }
                            this.mSwipingSlopX = i;
                            if (z4) {
                                i2 = rawY2 > 0.0f ? this.mSlop : -this.mSlop;
                            } else {
                                i2 = 0;
                            }
                            this.mSwipingSlopY = i2;
                            this.mView.getParent().requestDisallowInterceptTouchEvent(true);
                            MotionEvent obtain = MotionEvent.obtain(event);
                            obtain.setAction((event.getActionIndex() << 8) | 3);
                            this.mView.onTouchEvent(obtain);
                            obtain.recycle();
                        }
                    }
                    if (this.mSwiping) {
                        this.mTranslationX = this.mSwipingX ? rawX2 : 0.0f;
                        this.mTranslationY = this.mSwipingY ? rawY2 : 0.0f;
                        this.mView.setTranslationX(this.mSwipingX ? rawX2 - this.mSwipingSlopX : 0.0f);
                        this.mView.setTranslationY(this.mSwipingY ? rawY2 - this.mSwipingSlopY : 0.0f);
                        if (this.mSwipingX) {
                            this.mView.setAlpha(Math.max(0.0f, Math.min(1.0f, 1.0f - ((Math.abs(rawX2) * 2.0f) / this.mViewWidth))));
                            return true;
                        }
                        if (this.mSwipingY) {
                            this.mView.setAlpha(Math.max(0.0f, Math.min(1.0f, 1.0f - ((Math.abs(rawY2) * 2.0f) / this.mViewHeight))));
                            return true;
                        }
                        return true;
                    }
                    return false;
                }
                return false;
            case 3:
                if (this.mVelocityTracker != null) {
                    this.mView.animate().translationX(0.0f).translationY(0.0f).alpha(1.0f).setDuration(this.mAnimationTime).setListener(null);
                    VelocityTracker velocityTracker5 = this.mVelocityTracker;
                    if (velocityTracker5 != null) {
                        velocityTracker5.recycle();
                    }
                    this.mVelocityTracker = null;
                    this.mTranslationX = 0.0f;
                    this.mTranslationY = 0.0f;
                    this.mDownX = 0.0f;
                    this.mDownY = 0.0f;
                    this.mSwiping = false;
                    this.mSwipingX = false;
                    this.mSwipingY = false;
                }
                return false;
            default:
                return false;
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.OnInterceptTouchEventListener
    public boolean onTouchEvent(MotionEvent event) {
        Intrinsics.checkNotNullParameter(event, "event");
        return false;
    }
}
