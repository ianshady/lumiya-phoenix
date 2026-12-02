package com.lumiyaviewer.lumiya.ui.common;

import android.R;
import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.graphics.Rect;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewPropertyAnimator;
import android.widget.AbsListView;
import android.widget.ListView;
import java.util.ArrayList;
import java.util.List;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SwipeDismissListViewTouchListener.kt */
/* JADX INFO: loaded from: classes8.dex */
@Metadata(d1 = {"\u0000d\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\t\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0004\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010!\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0007\u0018\u0000 )2\u00020\u0001:\u0003)*+B\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006J\u0006\u0010\u001e\u001a\u00020\u001fJ\u0018\u0010 \u001a\u00020\u00142\u0006\u0010!\u001a\u00020\r2\u0006\u0010\"\u001a\u00020#H\u0016J\u0018\u0010$\u001a\u00020%2\b\u0010!\u001a\u0004\u0018\u00010\r2\u0006\u0010&\u001a\u00020\nJ\u000e\u0010'\u001a\u00020%2\u0006\u0010(\u001a\u00020\u0014R\u000e\u0010\u0007\u001a\u00020\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\f\u001a\u0004\u0018\u00010\rX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u000fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\u000fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0011\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0012\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0013\u001a\u00020\u0014X\u0082\u000e¢\u0006\u0002\n\u0000R\u0018\u0010\u0015\u001a\f\u0012\b\u0012\u00060\u0017R\u00020\u00000\u0016X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0018\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0019\u001a\u00020\u0014X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001a\u001a\u00020\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u001b\u001a\u0004\u0018\u00010\u001cX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001d\u001a\u00020\nX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006,"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/common/SwipeDismissListViewTouchListener;", "Landroid/view/View$OnTouchListener;", "mListView", "Landroid/widget/ListView;", "mCallbacks", "Lcom/lumiyaviewer/lumiya/ui/common/SwipeDismissListViewTouchListener$DismissCallbacks;", "(Landroid/widget/ListView;Lcom/lumiyaviewer/lumiya/ui/common/SwipeDismissListViewTouchListener$DismissCallbacks;)V", "mAnimationTime", "", "mDismissAnimationRefCount", "", "mDownPosition", "mDownView", "Landroid/view/View;", "mDownX", "", "mDownY", "mMaxFlingVelocity", "mMinFlingVelocity", "mPaused", "", "mPendingDismisses", "", "Lcom/lumiyaviewer/lumiya/ui/common/SwipeDismissListViewTouchListener$PendingDismissData;", "mSlop", "mSwiping", "mSwipingSlop", "mVelocityTracker", "Landroid/view/VelocityTracker;", "mViewWidth", "makeScrollListener", "Landroid/widget/AbsListView$OnScrollListener;", "onTouch", "view", "motionEvent", "Landroid/view/MotionEvent;", "performDismiss", "", "i", "setEnabled", "z", "Companion", "DismissCallbacks", "PendingDismissData", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class SwipeDismissListViewTouchListener implements View.OnTouchListener {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private final long mAnimationTime;
    private final DismissCallbacks mCallbacks;
    private int mDismissAnimationRefCount;
    private int mDownPosition;
    private View mDownView;
    private float mDownX;
    private float mDownY;
    private final ListView mListView;
    private final int mMaxFlingVelocity;
    private final int mMinFlingVelocity;
    private boolean mPaused;
    private final List<PendingDismissData> mPendingDismisses;
    private final int mSlop;
    private boolean mSwiping;
    private int mSwipingSlop;
    private VelocityTracker mVelocityTracker;
    private int mViewWidth;

    /* JADX INFO: compiled from: SwipeDismissListViewTouchListener.kt */
    @Metadata(d1 = {"\u0000\"\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0002\n\u0000\bf\u0018\u00002\u00020\u0001J\u0018\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u0007H&J\u0018\u0010\b\u001a\u00020\t2\u0006\u0010\u0004\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u0007H&¨\u0006\n"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/common/SwipeDismissListViewTouchListener$DismissCallbacks;", "", "canDismiss", "", "listView", "Landroid/widget/ListView;", "i", "", "onDismiss", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public interface DismissCallbacks {
        boolean canDismiss(ListView listView, int i);

        void onDismiss(ListView listView, int i);
    }

    @JvmStatic
    public static final void restoreViewState(View view) {
        INSTANCE.restoreViewState(view);
    }

    public SwipeDismissListViewTouchListener(ListView mListView, DismissCallbacks mCallbacks) {
        Intrinsics.checkNotNullParameter(mListView, "mListView");
        Intrinsics.checkNotNullParameter(mCallbacks, "mCallbacks");
        this.mListView = mListView;
        this.mCallbacks = mCallbacks;
        this.mAnimationTime = this.mListView.getContext().getResources().getInteger(R.integer.config_shortAnimTime);
        this.mViewWidth = 1;
        this.mPendingDismisses = new ArrayList();
        ViewConfiguration viewConfiguration = ViewConfiguration.get(this.mListView.getContext());
        this.mSlop = viewConfiguration.getScaledTouchSlop();
        this.mMinFlingVelocity = viewConfiguration.getScaledMinimumFlingVelocity() * 16;
        this.mMaxFlingVelocity = viewConfiguration.getScaledMaximumFlingVelocity();
    }

    /* JADX INFO: compiled from: SwipeDismissListViewTouchListener.kt */
    @Metadata(d1 = {"\u0000\u001c\n\u0002\u0018\u0002\n\u0002\u0010\u000f\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\f\b\u0086\u0004\u0018\u00002\f\u0012\b\u0012\u00060\u0000R\u00020\u00020\u0001B\u0015\u0012\u0006\u0010\u0003\u001a\u00020\u0004\u0012\u0006\u0010\u0005\u001a\u00020\u0006¢\u0006\u0002\u0010\u0007J\u0015\u0010\u0010\u001a\u00020\u00042\n\u0010\u0011\u001a\u00060\u0000R\u00020\u0002H\u0096\u0002R\u001a\u0010\u0003\u001a\u00020\u0004X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\b\u0010\t\"\u0004\b\n\u0010\u000bR\u001a\u0010\u0005\u001a\u00020\u0006X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\f\u0010\r\"\u0004\b\u000e\u0010\u000f¨\u0006\u0012"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/common/SwipeDismissListViewTouchListener$PendingDismissData;", "", "Lcom/lumiyaviewer/lumiya/ui/common/SwipeDismissListViewTouchListener;", "position", "", "view", "Landroid/view/View;", "(Lcom/lumiyaviewer/lumiya/ui/common/SwipeDismissListViewTouchListener;ILandroid/view/View;)V", "getPosition", "()I", "setPosition", "(I)V", "getView", "()Landroid/view/View;", "setView", "(Landroid/view/View;)V", "compareTo", "other", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public final class PendingDismissData implements Comparable<PendingDismissData> {
        private int position;
        final /* synthetic */ SwipeDismissListViewTouchListener this$0;
        private View view;

        public PendingDismissData(SwipeDismissListViewTouchListener this$0, int position, View view) {
            Intrinsics.checkNotNullParameter(view, "view");
            this.this$0 = this$0;
            this.position = position;
            this.view = view;
        }

        public final int getPosition() {
            return this.position;
        }

        public final View getView() {
            return this.view;
        }

        public final void setPosition(int i) {
            this.position = i;
        }

        public final void setView(View view) {
            Intrinsics.checkNotNullParameter(view, "<set-?>");
            this.view = view;
        }

        @Override // java.lang.Comparable
        public int compareTo(PendingDismissData other) {
            Intrinsics.checkNotNullParameter(other, "other");
            return other.position - this.position;
        }
    }

    public final void performDismiss(View view, int i) {
        this.mCallbacks.onDismiss(this.mListView, i);
    }

    public final AbsListView.OnScrollListener makeScrollListener() {
        return new AbsListView.OnScrollListener() { // from class: com.lumiyaviewer.lumiya.ui.common.SwipeDismissListViewTouchListener.makeScrollListener.1
            @Override // android.widget.AbsListView.OnScrollListener
            public void onScroll(AbsListView absListView, int i, int i2, int i3) {
            }

            @Override // android.widget.AbsListView.OnScrollListener
            public void onScrollStateChanged(AbsListView absListView, int i) {
                SwipeDismissListViewTouchListener.this.setEnabled(i != 1);
            }
        };
    }

    /* JADX WARN: Code duplicated, block: B:122:0x021d  */
    /* JADX WARN: Code duplicated, block: B:124:0x023d  */
    /* JADX WARN: Code duplicated, block: B:125:0x0247  */
    /* JADX WARN: Code duplicated, block: B:131:? A[RETURN, SYNTHETIC] */
    @Override // android.view.View.OnTouchListener
    public boolean onTouch(View view, MotionEvent motionEvent) {
        View downView;
        boolean z;
        ViewPropertyAnimator viewPropertyAnimatorAnimate;
        ViewPropertyAnimator viewPropertyAnimatorTranslationX;
        ViewPropertyAnimator viewPropertyAnimatorAlpha;
        ViewPropertyAnimator duration;
        View view2;
        ViewPropertyAnimator viewPropertyAnimatorAnimate2;
        ViewPropertyAnimator viewPropertyAnimatorTranslationX2;
        ViewPropertyAnimator viewPropertyAnimatorAlpha2;
        ViewPropertyAnimator duration2;
        Intrinsics.checkNotNullParameter(view, "view");
        Intrinsics.checkNotNullParameter(motionEvent, "motionEvent");
        boolean z2 = true;
        if (this.mViewWidth < 2) {
            this.mViewWidth = this.mListView.getWidth();
        }
        switch (motionEvent.getActionMasked()) {
            case 0:
                if (this.mPaused) {
                    return false;
                }
                Rect rect = new Rect();
                int childCount = this.mListView.getChildCount();
                int[] iArr = new int[2];
                this.mListView.getLocationOnScreen(iArr);
                int rawX = ((int) motionEvent.getRawX()) - iArr[0];
                int rawY = ((int) motionEvent.getRawY()) - iArr[1];
                for (int i = 0; i < childCount; i++) {
                    View childAt = this.mListView.getChildAt(i);
                    childAt.getHitRect(rect);
                    if (rect.contains(rawX, rawY)) {
                        this.mDownView = childAt;
                        downView = this.mDownView;
                        if (downView != null) {
                            this.mDownX = motionEvent.getRawX();
                            this.mDownY = motionEvent.getRawY();
                            this.mDownPosition = this.mListView.getPositionForView(downView);
                            if (this.mCallbacks.canDismiss(this.mListView, this.mDownPosition)) {
                                VelocityTracker tracker = VelocityTracker.obtain();
                                this.mVelocityTracker = tracker;
                                tracker.addMovement(motionEvent);
                                return false;
                            }
                            this.mDownView = null;
                            return false;
                        }
                        return false;
                    }
                }
                downView = this.mDownView;
                if (downView != null) {
                    this.mDownX = motionEvent.getRawX();
                    this.mDownY = motionEvent.getRawY();
                    this.mDownPosition = this.mListView.getPositionForView(downView);
                    if (this.mCallbacks.canDismiss(this.mListView, this.mDownPosition)) {
                        VelocityTracker tracker2 = VelocityTracker.obtain();
                        this.mVelocityTracker = tracker2;
                        tracker2.addMovement(motionEvent);
                        return false;
                    }
                    this.mDownView = null;
                    return false;
                }
                return false;
            case 1:
                VelocityTracker velocityTracker = this.mVelocityTracker;
                if (velocityTracker == null) {
                    return false;
                }
                float rawX2 = motionEvent.getRawX() - this.mDownX;
                velocityTracker.addMovement(motionEvent);
                velocityTracker.computeCurrentVelocity(1000);
                float xVelocity = velocityTracker.getXVelocity();
                float abs = Math.abs(xVelocity);
                float abs2 = Math.abs(velocityTracker.getYVelocity());
                if (Math.abs(rawX2) <= this.mViewWidth / 2 || !this.mSwiping) {
                    if (this.mMinFlingVelocity > abs || abs > this.mMaxFlingVelocity || abs2 >= abs || !this.mSwiping) {
                        z2 = false;
                        z = false;
                    } else {
                        z = ((xVelocity > 0.0f ? 1 : (xVelocity == 0.0f ? 0 : -1)) < 0) == ((rawX2 > 0.0f ? 1 : (rawX2 == 0.0f ? 0 : -1)) < 0);
                        if (velocityTracker.getXVelocity() <= 0.0f) {
                            z2 = false;
                        }
                    }
                } else if (rawX2 > 0.0f) {
                    z = true;
                } else {
                    z = true;
                    z2 = false;
                }
                final View downView2 = this.mDownView;
                if (z && this.mDownPosition != -1 && downView2 != null) {
                    final int i2 = this.mDownPosition;
                    this.mDismissAnimationRefCount++;
                    ViewPropertyAnimator viewPropertyAnimatorAnimate3 = downView2.animate();
                    int i3 = this.mViewWidth;
                    if (!z2) {
                        i3 = -i3;
                    }
                    viewPropertyAnimatorAnimate3.translationX(i3).alpha(0.0f).setDuration(this.mAnimationTime).setListener(new AnimatorListenerAdapter() { // from class: com.lumiyaviewer.lumiya.ui.common.SwipeDismissListViewTouchListener.onTouch.1
                        @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                        public void onAnimationEnd(Animator animator) {
                            Intrinsics.checkNotNullParameter(animator, "animator");
                            SwipeDismissListViewTouchListener.this.performDismiss(downView2, i2);
                        }
                    });
                } else if (downView2 != null && (viewPropertyAnimatorAnimate = downView2.animate()) != null && (viewPropertyAnimatorTranslationX = viewPropertyAnimatorAnimate.translationX(0.0f)) != null && (viewPropertyAnimatorAlpha = viewPropertyAnimatorTranslationX.alpha(1.0f)) != null && (duration = viewPropertyAnimatorAlpha.setDuration(this.mAnimationTime)) != null) {
                    duration.setListener(null);
                }
                velocityTracker.recycle();
                this.mVelocityTracker = null;
                this.mDownX = 0.0f;
                this.mDownY = 0.0f;
                this.mDownView = null;
                this.mDownPosition = -1;
                this.mSwiping = false;
                return false;
            case 2:
                VelocityTracker velocityTracker2 = this.mVelocityTracker;
                if (velocityTracker2 != null && !this.mPaused) {
                    velocityTracker2.addMovement(motionEvent);
                    float rawX3 = motionEvent.getRawX() - this.mDownX;
                    float rawY2 = motionEvent.getRawY() - this.mDownY;
                    if (Math.abs(rawX3) > this.mSlop && Math.abs(rawY2) < Math.abs(rawX3) / 2.0f) {
                        this.mSwiping = true;
                        this.mSwipingSlop = rawX3 > 0.0f ? this.mSlop : -this.mSlop;
                        this.mListView.requestDisallowInterceptTouchEvent(true);
                        MotionEvent obtain = MotionEvent.obtain(motionEvent);
                        obtain.setAction((motionEvent.getActionIndex() << 8) | 3);
                        this.mListView.onTouchEvent(obtain);
                        obtain.recycle();
                    }
                    if (this.mSwiping) {
                        View view3 = this.mDownView;
                        if (view3 != null) {
                            view3.setTranslationX(rawX3 - this.mSwipingSlop);
                        }
                        View view4 = this.mDownView;
                        if (view4 != null) {
                            view4.setAlpha(Math.max(0.0f, Math.min(1.0f, 1.0f - ((Math.abs(rawX3) * 2.0f) / this.mViewWidth))));
                        }
                        return true;
                    }
                }
                return false;
            case 3:
                VelocityTracker velocityTracker3 = this.mVelocityTracker;
                if (velocityTracker3 != null) {
                    if (this.mDownView != null && this.mSwiping && (view2 = this.mDownView) != null && (viewPropertyAnimatorAnimate2 = view2.animate()) != null && (viewPropertyAnimatorTranslationX2 = viewPropertyAnimatorAnimate2.translationX(0.0f)) != null && (viewPropertyAnimatorAlpha2 = viewPropertyAnimatorTranslationX2.alpha(1.0f)) != null && (duration2 = viewPropertyAnimatorAlpha2.setDuration(this.mAnimationTime)) != null) {
                        duration2.setListener(null);
                    }
                    velocityTracker3.recycle();
                    this.mVelocityTracker = null;
                    this.mDownX = 0.0f;
                    this.mDownY = 0.0f;
                    this.mDownView = null;
                    this.mDownPosition = -1;
                    this.mSwiping = false;
                }
                return false;
            default:
                return false;
        }
    }

    public final void setEnabled(boolean z) {
        this.mPaused = !z;
    }

    /* JADX INFO: compiled from: SwipeDismissListViewTouchListener.kt */
    @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0010\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u0006H\u0007¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/common/SwipeDismissListViewTouchListener$Companion;", "", "()V", "restoreViewState", "", "view", "Landroid/view/View;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final void restoreViewState(View view) {
            Intrinsics.checkNotNullParameter(view, "view");
            view.setAlpha(1.0f);
            view.setTranslationX(0.0f);
        }
    }
}
