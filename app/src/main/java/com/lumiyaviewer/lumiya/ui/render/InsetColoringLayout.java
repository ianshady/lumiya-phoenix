package com.lumiyaviewer.lumiya.ui.render;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;
import android.widget.FrameLayout;
import com.lumiyaviewer.lumiya.R;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: InsetColoringLayout.kt */
/* JADX INFO: loaded from: classes16.dex */
@Metadata(d1 = {"\u0000B\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0003\b\u0016\u0018\u00002\u00020\u0001B\u000f\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004B\u0019\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\b\u0010\u0005\u001a\u0004\u0018\u00010\u0006¢\u0006\u0002\u0010\u0007B!\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\b\u0010\u0005\u001a\u0004\u0018\u00010\u0006\u0012\u0006\u0010\b\u001a\u00020\t¢\u0006\u0002\u0010\nB)\b\u0017\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\b\u0010\u0005\u001a\u0004\u0018\u00010\u0006\u0012\u0006\u0010\b\u001a\u00020\t\u0012\u0006\u0010\u000b\u001a\u00020\t¢\u0006\u0002\u0010\fJ*\u0010\u0014\u001a\u00020\u00152\u0006\u0010\u0002\u001a\u00020\u00032\b\u0010\u0005\u001a\u0004\u0018\u00010\u00062\u0006\u0010\b\u001a\u00020\t2\u0006\u0010\u000b\u001a\u00020\tH\u0002J\u0010\u0010\u0016\u001a\u00020\u00152\u0006\u0010\u0017\u001a\u00020\u0018H\u0014J0\u0010\u0019\u001a\u00020\u00152\u0006\u0010\u001a\u001a\u00020\u001b2\u0006\u0010\b\u001a\u00020\t2\u0006\u0010\u000b\u001a\u00020\t2\u0006\u0010\u001c\u001a\u00020\t2\u0006\u0010\u001d\u001a\u00020\tH\u0014R\u000e\u0010\r\u001a\u00020\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u000fX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0011\u001a\u00020\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0012\u001a\u00020\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0013\u001a\u00020\tX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u001e"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/render/InsetColoringLayout;", "Landroid/widget/FrameLayout;", "context", "Landroid/content/Context;", "(Landroid/content/Context;)V", "attributeSet", "Landroid/util/AttributeSet;", "(Landroid/content/Context;Landroid/util/AttributeSet;)V", "i", "", "(Landroid/content/Context;Landroid/util/AttributeSet;I)V", "i2", "(Landroid/content/Context;Landroid/util/AttributeSet;II)V", "backgroundColor", "backgroundPaint", "Landroid/graphics/Paint;", "childPaddingBottom", "childPaddingLeft", "childPaddingRight", "childPaddingTop", "applyAttributes", "", "onDraw", "canvas", "Landroid/graphics/Canvas;", "onLayout", "z", "", "i3", "i4", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class InsetColoringLayout extends FrameLayout {
    private int backgroundColor;
    private final Paint backgroundPaint;
    private int childPaddingBottom;
    private int childPaddingLeft;
    private int childPaddingRight;
    private int childPaddingTop;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public InsetColoringLayout(Context context) {
        super(context);
        Intrinsics.checkNotNullParameter(context, "context");
        this.backgroundPaint = new Paint();
        this.childPaddingBottom = 20;
        this.childPaddingLeft = 20;
        this.childPaddingRight = 20;
        this.childPaddingTop = 20;
        setWillNotDraw(false);
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public InsetColoringLayout(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        Intrinsics.checkNotNullParameter(context, "context");
        this.backgroundPaint = new Paint();
        this.childPaddingBottom = 20;
        this.childPaddingLeft = 20;
        this.childPaddingRight = 20;
        this.childPaddingTop = 20;
        applyAttributes(context, attributeSet, 0, 0);
        setWillNotDraw(false);
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public InsetColoringLayout(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        Intrinsics.checkNotNullParameter(context, "context");
        this.backgroundPaint = new Paint();
        this.childPaddingBottom = 20;
        this.childPaddingLeft = 20;
        this.childPaddingRight = 20;
        this.childPaddingTop = 20;
        applyAttributes(context, attributeSet, i, 0);
        setWillNotDraw(false);
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public InsetColoringLayout(Context context, AttributeSet attributeSet, int i, int i2) {
        super(context, attributeSet, i, i2);
        Intrinsics.checkNotNullParameter(context, "context");
        this.backgroundPaint = new Paint();
        this.childPaddingBottom = 20;
        this.childPaddingLeft = 20;
        this.childPaddingRight = 20;
        this.childPaddingTop = 20;
        applyAttributes(context, attributeSet, i, i2);
        setWillNotDraw(false);
    }

    private final void applyAttributes(Context context, AttributeSet attributeSet, int i, int i2) {
        TypedArray obtainStyledAttributes = context.getTheme().obtainStyledAttributes(attributeSet, R.styleable.InsetColoringLayout, i, i2);
        Intrinsics.checkNotNullExpressionValue(obtainStyledAttributes, "obtainStyledAttributes(...)");
        try {
            this.backgroundColor = obtainStyledAttributes.getColor(0, this.backgroundColor);
        } finally {
            obtainStyledAttributes.recycle();
        }
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        Intrinsics.checkNotNullParameter(canvas, "canvas");
        int width = getWidth();
        int height = getHeight();
        this.backgroundPaint.setColor(this.backgroundColor);
        if (this.childPaddingTop != 0) {
            canvas.drawRect(0.0f, 0.0f, width, this.childPaddingTop, this.backgroundPaint);
        }
        if (this.childPaddingBottom != 0) {
            canvas.drawRect(0.0f, height - this.childPaddingBottom, 0.0f, height, this.backgroundPaint);
        }
        if (this.childPaddingLeft != 0) {
            canvas.drawRect(0.0f, 0.0f, this.childPaddingLeft, height, this.backgroundPaint);
        }
        if (this.childPaddingRight != 0) {
            canvas.drawRect(width - this.childPaddingRight, 0.0f, width, height, this.backgroundPaint);
        }
    }

    @Override // android.widget.FrameLayout, android.view.ViewGroup, android.view.View
    protected void onLayout(boolean z, int i, int i2, int i3, int i4) {
        View childAt;
        super.onLayout(z, i, i2, i3, i4);
        if (getChildCount() > 0 && (childAt = getChildAt(0)) != null) {
            this.childPaddingLeft = childAt.getPaddingLeft();
            this.childPaddingRight = childAt.getPaddingRight();
            this.childPaddingTop = childAt.getPaddingTop();
            this.childPaddingBottom = childAt.getPaddingBottom();
        }
    }
}
