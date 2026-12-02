package com.lumiyaviewer.lumiya.ui.render;

import android.content.Context;
import android.graphics.Rect;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: CardboardControlsPlaceholder.kt */
/* JADX INFO: loaded from: classes16.dex */
@Metadata(d1 = {"\u0000H\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0015\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0007\b\u0016\u0018\u00002\u00020\u0001:\u0001 B\u000f\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004B\u0019\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\b\u0010\u0005\u001a\u0004\u0018\u00010\u0006¢\u0006\u0002\u0010\u0007B!\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\b\u0010\u0005\u001a\u0004\u0018\u00010\u0006\u0012\u0006\u0010\b\u001a\u00020\t¢\u0006\u0002\u0010\nB)\b\u0017\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\b\u0010\u0005\u001a\u0004\u0018\u00010\u0006\u0012\u0006\u0010\b\u001a\u00020\t\u0012\u0006\u0010\u000b\u001a\u00020\t¢\u0006\u0002\u0010\fJ\u0018\u0010\u0011\u001a\u00020\u00122\u0006\u0010\u0013\u001a\u00020\u00142\u0006\u0010\u0015\u001a\u00020\u0016H\u0016J0\u0010\u0017\u001a\u00020\u00182\u0006\u0010\u0019\u001a\u00020\u001a2\u0006\u0010\b\u001a\u00020\t2\u0006\u0010\u000b\u001a\u00020\t2\u0006\u0010\u001b\u001a\u00020\t2\u0006\u0010\u001c\u001a\u00020\tH\u0014J\u0018\u0010\u001d\u001a\u00020\u00182\u0006\u0010\b\u001a\u00020\t2\u0006\u0010\u000b\u001a\u00020\tH\u0014J\u0018\u0010\u001e\u001a\u00020\u00182\u0006\u0010\u000e\u001a\u00020\t2\u0006\u0010\r\u001a\u00020\tH\u0016J\u0012\u0010\u001f\u001a\u00020\u00182\b\u0010\u000f\u001a\u0004\u0018\u00010\u0010H\u0016R\u000e\u0010\r\u001a\u00020\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u000f\u001a\u0004\u0018\u00010\u0010X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006!"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/render/CardboardControlsPlaceholder;", "Landroid/view/ViewGroup;", "context", "Landroid/content/Context;", "(Landroid/content/Context;)V", "attributeSet", "Landroid/util/AttributeSet;", "(Landroid/content/Context;Landroid/util/AttributeSet;)V", "i", "", "(Landroid/content/Context;Landroid/util/AttributeSet;I)V", "i2", "(Landroid/content/Context;Landroid/util/AttributeSet;II)V", "fixedHeight", "fixedWidth", "onViewInvalidateListener", "Lcom/lumiyaviewer/lumiya/ui/render/CardboardControlsPlaceholder$OnViewInvalidateListener;", "invalidateChildInParent", "Landroid/view/ViewParent;", "ints", "", "rect", "Landroid/graphics/Rect;", "onLayout", "", "z", "", "i3", "i4", "onMeasure", "setFixedSize", "setOnViewInvalidateListener", "OnViewInvalidateListener", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class CardboardControlsPlaceholder extends ViewGroup {
    private int fixedHeight;
    private int fixedWidth;
    private OnViewInvalidateListener onViewInvalidateListener;

    /* JADX INFO: compiled from: CardboardControlsPlaceholder.kt */
    @Metadata(d1 = {"\u0000\u0010\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0000\bf\u0018\u00002\u00020\u0001J\b\u0010\u0002\u001a\u00020\u0003H&¨\u0006\u0004"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/render/CardboardControlsPlaceholder$OnViewInvalidateListener;", "", "onViewInvalidated", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public interface OnViewInvalidateListener {
        void onViewInvalidated();
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public CardboardControlsPlaceholder(Context context) {
        super(context);
        Intrinsics.checkNotNullParameter(context, "context");
        this.fixedWidth = 0;
        this.fixedHeight = 0;
        this.onViewInvalidateListener = null;
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public CardboardControlsPlaceholder(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        Intrinsics.checkNotNullParameter(context, "context");
        this.fixedWidth = 0;
        this.fixedHeight = 0;
        this.onViewInvalidateListener = null;
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public CardboardControlsPlaceholder(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        Intrinsics.checkNotNullParameter(context, "context");
        this.fixedWidth = 0;
        this.fixedHeight = 0;
        this.onViewInvalidateListener = null;
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public CardboardControlsPlaceholder(Context context, AttributeSet attributeSet, int i, int i2) {
        super(context, attributeSet, i, i2);
        Intrinsics.checkNotNullParameter(context, "context");
        this.fixedWidth = 0;
        this.fixedHeight = 0;
        this.onViewInvalidateListener = null;
    }

    @Override // android.view.ViewGroup, android.view.ViewParent
    public ViewParent invalidateChildInParent(int[] ints, Rect rect) {
        Intrinsics.checkNotNullParameter(ints, "ints");
        Intrinsics.checkNotNullParameter(rect, "rect");
        ViewParent invalidateChildInParent = super.invalidateChildInParent(ints, rect);
        if (this.onViewInvalidateListener != null) {
            OnViewInvalidateListener onViewInvalidateListener = this.onViewInvalidateListener;
            Intrinsics.checkNotNull(onViewInvalidateListener);
            onViewInvalidateListener.onViewInvalidated();
        }
        Intrinsics.checkNotNull(invalidateChildInParent);
        return invalidateChildInParent;
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onLayout(boolean z, int i, int i2, int i3, int i4) {
        int count = getChildCount();
        for (int j = 0; j < count; j++) {
            getChildAt(j).layout(0, 0, this.fixedWidth, this.fixedHeight);
        }
    }

    @Override // android.view.View
    protected void onMeasure(int i, int i2) {
        int count = getChildCount();
        for (int j = 0; j < count; j++) {
            View childAt = getChildAt(j);
            if (childAt.getVisibility() != 8) {
                measureChild(childAt, View.MeasureSpec.makeMeasureSpec(this.fixedWidth, 1073741824), View.MeasureSpec.makeMeasureSpec(this.fixedHeight, 1073741824));
            }
        }
        setMeasuredDimension(0, 0);
    }

    public void setFixedSize(int fixedWidth, int fixedHeight) {
        this.fixedWidth = fixedWidth;
        this.fixedHeight = fixedHeight;
        requestLayout();
    }

    public void setOnViewInvalidateListener(OnViewInvalidateListener onViewInvalidateListener) {
        this.onViewInvalidateListener = onViewInvalidateListener;
    }
}
