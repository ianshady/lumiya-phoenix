package com.lumiyaviewer.lumiya.ui.minimap;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import androidx.core.app.NotificationCompat;
import com.google.common.logging.nano.Vr;
import com.lumiyaviewer.lumiya.slproto.modules.SLMinimap;
import java.util.Set;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;

/* JADX INFO: compiled from: SkeletonTileGridView.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u0000`\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0014\n\u0000\n\u0002\u0010\u0011\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0007\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0000\b\u0016\u0018\u00002\u00020\u0001B%\b\u0007\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\n\b\u0002\u0010\u0004\u001a\u0004\u0018\u00010\u0005\u0012\b\b\u0002\u0010\u0006\u001a\u00020\u0007¢\u0006\u0002\u0010\bJ\u0010\u0010\u0015\u001a\u00020\u00162\u0006\u0010\u0017\u001a\u00020\u0007H\u0002J\b\u0010\u0018\u001a\u00020\u0016H\u0014J\b\u0010\u0019\u001a\u00020\u0016H\u0014J\u0010\u0010\u001a\u001a\u00020\u00162\u0006\u0010\u001b\u001a\u00020\u001cH\u0014J\u0010\u0010\u001d\u001a\u00020\u001e2\u0006\u0010\u001f\u001a\u00020 H\u0016J\u0006\u0010!\u001a\u00020\u0016J\b\u0010\"\u001a\u00020\u0016H\u0002J\b\u0010#\u001a\u00020\u0016H\u0002J\u000e\u0010$\u001a\u00020\u00162\u0006\u0010%\u001a\u00020&R\u000e\u0010\t\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\rX\u0082\u0004¢\u0006\u0002\n\u0000R\u0018\u0010\u000e\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\u00100\u000fX\u0082\u0004¢\u0006\u0004\n\u0002\u0010\u0011R\u0010\u0010\u0012\u001a\u0004\u0018\u00010\u0010X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0013\u001a\u00020\u0014X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006'"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/minimap/SkeletonTileGridView;", "Landroid/view/View;", "context", "Landroid/content/Context;", "attrs", "Landroid/util/AttributeSet;", "defStyleAttr", "", "(Landroid/content/Context;Landroid/util/AttributeSet;I)V", "borderPaint", "Landroid/graphics/Paint;", "gridPaint", "sequenceAlphas", "", "sequenceAnimators", "", "Landroid/animation/ValueAnimator;", "[Landroid/animation/ValueAnimator;", "shimmerAnimator", "shimmerPhase", "", "crossFadeSequence", "", "sequenceId", "onAttachedToWindow", "onDetachedFromWindow", "onDraw", "canvas", "Landroid/graphics/Canvas;", "onTouchEvent", "", NotificationCompat.CATEGORY_EVENT, "Landroid/view/MotionEvent;", "resetGrid", "startShimmerAnimation", "stopShimmerAnimation", "updateProgress", "progress", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLMinimap$MapLoadingProgress;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SkeletonTileGridView extends View {
    private final Paint borderPaint;
    private final Paint gridPaint;
    private final float[] sequenceAlphas;
    private final ValueAnimator[] sequenceAnimators;
    private ValueAnimator shimmerAnimator;
    private float shimmerPhase;

    /* JADX WARN: 'this' call moved to the top of the method (can break code semantics) */
    public SkeletonTileGridView(Context context) {
        this(context, null, 0, 6, null);
        Intrinsics.checkNotNullParameter(context, "context");
    }

    /* JADX WARN: 'this' call moved to the top of the method (can break code semantics) */
    public SkeletonTileGridView(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0, 4, null);
        Intrinsics.checkNotNullParameter(context, "context");
    }

    public /* synthetic */ SkeletonTileGridView(Context context, AttributeSet attributeSet, int i, int i2, DefaultConstructorMarker defaultConstructorMarker) {
        this(context, (i2 & 2) != 0 ? null : attributeSet, (i2 & 4) != 0 ? 0 : i);
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public SkeletonTileGridView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        Intrinsics.checkNotNullParameter(context, "context");
        Paint $this$gridPaint_u24lambda_u240 = new Paint(1);
        $this$gridPaint_u24lambda_u240.setStyle(Paint.Style.FILL);
        this.gridPaint = $this$gridPaint_u24lambda_u240;
        Paint $this$borderPaint_u24lambda_u241 = new Paint(1);
        $this$borderPaint_u24lambda_u241.setStyle(Paint.Style.STROKE);
        $this$borderPaint_u24lambda_u241.setColor(Color.argb(60, 255, 255, 255));
        $this$borderPaint_u24lambda_u241.setStrokeWidth(2.0f);
        this.borderPaint = $this$borderPaint_u24lambda_u241;
        this.shimmerPhase = 0.3f;
        float[] fArr = new float[4];
        for (int i = 0; i < 4; i++) {
            fArr[i] = 1.0f;
        }
        this.sequenceAlphas = fArr;
        this.sequenceAnimators = new ValueAnimator[4];
        startShimmerAnimation();
    }

    private final void startShimmerAnimation() {
        ValueAnimator valueAnimator;
        if (this.shimmerAnimator == null) {
            ValueAnimator $this$startShimmerAnimation_u24lambda_u243 = ValueAnimator.ofFloat(0.25f, 0.7f);
            $this$startShimmerAnimation_u24lambda_u243.setDuration(1000L);
            $this$startShimmerAnimation_u24lambda_u243.setRepeatCount(-1);
            $this$startShimmerAnimation_u24lambda_u243.setRepeatMode(2);
            $this$startShimmerAnimation_u24lambda_u243.setInterpolator(new AccelerateDecelerateInterpolator());
            $this$startShimmerAnimation_u24lambda_u243.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.lumiyaviewer.lumiya.ui.minimap.SkeletonTileGridView$$ExternalSyntheticLambda0
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public final void onAnimationUpdate(ValueAnimator valueAnimator2) {
                    SkeletonTileGridView.startShimmerAnimation$lambda$3$lambda$2(SkeletonTileGridView.this, valueAnimator2);
                }
            });
            this.shimmerAnimator = $this$startShimmerAnimation_u24lambda_u243;
        }
        ValueAnimator valueAnimator2 = this.shimmerAnimator;
        boolean z = false;
        if (valueAnimator2 != null && valueAnimator2.isStarted()) {
            z = true;
        }
        if (z || (valueAnimator = this.shimmerAnimator) == null) {
            return;
        }
        valueAnimator.start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void startShimmerAnimation$lambda$3$lambda$2(SkeletonTileGridView this$0, ValueAnimator animator) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(animator, "animator");
        Object animatedValue = animator.getAnimatedValue();
        Intrinsics.checkNotNull(animatedValue, "null cannot be cast to non-null type kotlin.Float");
        this$0.shimmerPhase = ((Float) animatedValue).floatValue();
        this$0.postInvalidateOnAnimation();
    }

    private final void stopShimmerAnimation() {
        ValueAnimator valueAnimator = this.shimmerAnimator;
        if (valueAnimator != null) {
            valueAnimator.cancel();
        }
    }

    public final void updateProgress(SLMinimap.MapLoadingProgress progress) {
        Intrinsics.checkNotNullParameter(progress, "progress");
        Set<Integer> receivedSequences = progress.getReceivedSequences();
        for (int sequenceId = 0; sequenceId < 4; sequenceId++) {
            if (receivedSequences.contains(Integer.valueOf(sequenceId))) {
                crossFadeSequence(sequenceId);
            }
        }
        if (progress.isComplete()) {
            postDelayed(new Runnable() { // from class: com.lumiyaviewer.lumiya.ui.minimap.SkeletonTileGridView$$ExternalSyntheticLambda2
                @Override // java.lang.Runnable
                public final void run() {
                    SkeletonTileGridView.updateProgress$lambda$4(SkeletonTileGridView.this);
                }
            }, 350L);
        } else if (getVisibility() != 0) {
            setVisibility(0);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void updateProgress$lambda$4(SkeletonTileGridView this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.setVisibility(8);
    }

    public final void resetGrid() {
        for (int i = 0; i < 4; i++) {
            ValueAnimator valueAnimator = this.sequenceAnimators[i];
            if (valueAnimator != null) {
                valueAnimator.cancel();
            }
            this.sequenceAlphas[i] = 1.0f;
        }
        setVisibility(0);
        startShimmerAnimation();
        invalidate();
    }

    private final void crossFadeSequence(final int sequenceId) {
        if (sequenceId >= 0 && sequenceId < 4) {
            if (!(this.sequenceAlphas[sequenceId] == 0.0f)) {
                ValueAnimator valueAnimator = this.sequenceAnimators[sequenceId];
                if (valueAnimator != null && valueAnimator.isRunning()) {
                    return;
                }
                float startAlpha = this.sequenceAlphas[sequenceId];
                ValueAnimator animator = ValueAnimator.ofFloat(startAlpha, 0.0f);
                animator.setDuration(350L);
                animator.setInterpolator(new AccelerateDecelerateInterpolator());
                animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.lumiyaviewer.lumiya.ui.minimap.SkeletonTileGridView$$ExternalSyntheticLambda1
                    @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                    public final void onAnimationUpdate(ValueAnimator valueAnimator2) {
                        SkeletonTileGridView.crossFadeSequence$lambda$6$lambda$5(SkeletonTileGridView.this, sequenceId, valueAnimator2);
                    }
                });
                this.sequenceAnimators[sequenceId] = animator;
                animator.start();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void crossFadeSequence$lambda$6$lambda$5(SkeletonTileGridView this$0, int $sequenceId, ValueAnimator anim) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(anim, "anim");
        float[] fArr = this$0.sequenceAlphas;
        Object animatedValue = anim.getAnimatedValue();
        Intrinsics.checkNotNull(animatedValue, "null cannot be cast to non-null type kotlin.Float");
        fArr[$sequenceId] = ((Float) animatedValue).floatValue();
        this$0.postInvalidateOnAnimation();
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        Intrinsics.checkNotNullParameter(canvas, "canvas");
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();
        if (w > 0.0f && h > 0.0f) {
            float cellW = w / 4.0f;
            float cellH = h / 4.0f;
            int row = 0;
            while (row < 4) {
                int sequenceId = 3 - row;
                float seqAlpha = this.sequenceAlphas[sequenceId];
                if (seqAlpha > 0.001f) {
                    int combinedAlpha = RangesKt.coerceIn((int) (this.shimmerPhase * seqAlpha * 255.0f), 0, 255);
                    this.gridPaint.setColor(Color.argb(combinedAlpha, 100, 140, Vr.VREvent.VrCore.ErrorCode.DON_DAYDREAM_APP_NOT_PRESENT));
                    int borderAlpha = RangesKt.coerceIn((int) (60.0f * seqAlpha), 0, 255);
                    this.borderPaint.setColor(Color.argb(borderAlpha, 255, 255, 255));
                    int col = 0;
                    while (col < 4) {
                        float left = (col * cellW) + 3.0f;
                        float top = (row * cellH) + 3.0f;
                        float right = ((col + 1) * cellW) - 3.0f;
                        float w2 = w;
                        float bottom = ((row + 1) * cellH) - 3.0f;
                        float h2 = h;
                        RectF rect = new RectF(left, top, right, bottom);
                        canvas.drawRoundRect(rect, 8.0f, 8.0f, this.gridPaint);
                        canvas.drawRoundRect(rect, 8.0f, 8.0f, this.borderPaint);
                        col++;
                        w = w2;
                        h = h2;
                        cellH = cellH;
                    }
                }
                row++;
                w = w;
                h = h;
                cellH = cellH;
            }
        }
    }

    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent event) {
        Intrinsics.checkNotNullParameter(event, "event");
        return false;
    }

    @Override // android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        startShimmerAnimation();
    }

    @Override // android.view.View
    protected void onDetachedFromWindow() {
        stopShimmerAnimation();
        super.onDetachedFromWindow();
    }
}
