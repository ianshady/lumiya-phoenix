package com.lumiyaviewer.lumiya.ui.common;

import android.content.Context;
import android.content.res.TypedArray;
import android.util.AttributeSet;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import com.lumiyaviewer.lumiya.R;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: LoadingLayout.kt */
/* JADX INFO: loaded from: classes8.dex */
@Metadata(d1 = {"\u0000N\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\t\n\u0002\u0010\u000e\n\u0002\b\u0003\u0018\u00002\u00020\u0001B/\b\u0007\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\n\b\u0002\u0010\u0004\u001a\u0004\u0018\u00010\u0005\u0012\b\b\u0002\u0010\u0006\u001a\u00020\u0007\u0012\b\b\u0002\u0010\b\u001a\u00020\u0007¢\u0006\u0002\u0010\tJ\u0018\u0010\u0015\u001a\u00020\u00162\u0006\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u0005H\u0002J\u0010\u0010\u0017\u001a\u00020\u00162\u0006\u0010\u0002\u001a\u00020\u0003H\u0002J\u000e\u0010\u0018\u001a\u00020\u00162\u0006\u0010\n\u001a\u00020\u000bJ \u0010\u0019\u001a\u00020\u00162\u0006\u0010\u001a\u001a\u00020\u000b2\u0006\u0010\u001b\u001a\u00020\u000b2\u0006\u0010\u001c\u001a\u00020\u000bH\u0002J\u0010\u0010\u001d\u001a\u00020\u00162\b\u0010\u0010\u001a\u0004\u0018\u00010\u0011J\u0010\u0010\u001e\u001a\u00020\u00162\b\u0010\u001f\u001a\u0004\u0018\u00010 J\u0006\u0010!\u001a\u00020\u0016J\u000e\u0010\"\u001a\u00020\u00162\u0006\u0010\u001f\u001a\u00020 R\u000e\u0010\n\u001a\u00020\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\f\u001a\u0004\u0018\u00010\rX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u000fX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0010\u001a\u0004\u0018\u00010\u0011X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0012\u001a\u00020\u0013X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0014\u001a\u00020\u000bX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006#"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/common/LoadingLayout;", "Landroid/widget/FrameLayout;", "context", "Landroid/content/Context;", "attributeSet", "Landroid/util/AttributeSet;", "defStyleAttr", "", "defStyleRes", "(Landroid/content/Context;Landroid/util/AttributeSet;II)V", "butteryBarVisible", "", "butteryProgressBar", "Lcom/lumiyaviewer/lumiya/ui/common/ButteryProgressBar;", "progressBar", "Landroid/widget/ProgressBar;", "swipeRefreshLayout", "Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;", "textView", "Landroid/widget/TextView;", "withButteryProgressBar", "applyAttributes", "", "prepareViews", "setButteryProgressBar", "setMode", "z", "z2", "z3", "setSwipeRefreshLayout", "showContent", "str", "", "showLoading", "showMessage", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class LoadingLayout extends FrameLayout {
    private boolean butteryBarVisible;
    private ButteryProgressBar butteryProgressBar;
    private final ProgressBar progressBar;
    private SwipeRefreshLayout swipeRefreshLayout;
    private final TextView textView;
    private boolean withButteryProgressBar;

    /* JADX WARN: 'this' call moved to the top of the method (can break code semantics) */
    public LoadingLayout(Context context) {
        this(context, null, 0, 0, 14, null);
        Intrinsics.checkNotNullParameter(context, "context");
    }

    /* JADX WARN: 'this' call moved to the top of the method (can break code semantics) */
    public LoadingLayout(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0, 0, 12, null);
        Intrinsics.checkNotNullParameter(context, "context");
    }

    /* JADX WARN: 'this' call moved to the top of the method (can break code semantics) */
    public LoadingLayout(Context context, AttributeSet attributeSet, int i) {
        this(context, attributeSet, i, 0, 8, null);
        Intrinsics.checkNotNullParameter(context, "context");
    }

    public /* synthetic */ LoadingLayout(Context context, AttributeSet attributeSet, int i, int i2, int i3, DefaultConstructorMarker defaultConstructorMarker) {
        this(context, (i3 & 2) != 0 ? null : attributeSet, (i3 & 4) != 0 ? 0 : i, (i3 & 8) != 0 ? 0 : i2);
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public LoadingLayout(Context context, AttributeSet attributeSet, int defStyleAttr, int defStyleRes) {
        super(context, attributeSet, defStyleAttr, defStyleRes);
        Intrinsics.checkNotNullParameter(context, "context");
        if (attributeSet != null) {
            applyAttributes(context, attributeSet);
        }
        this.progressBar = new ProgressBar(context, attributeSet, defStyleAttr, defStyleRes);
        this.textView = new TextView(context, attributeSet, defStyleAttr, defStyleRes);
        prepareViews(context);
    }

    private final void applyAttributes(Context context, AttributeSet attributeSet) {
        TypedArray obtainStyledAttributes = context.getTheme().obtainStyledAttributes(attributeSet, R.styleable.LoadingLayout, 0, 0);
        Intrinsics.checkNotNullExpressionValue(obtainStyledAttributes, "obtainStyledAttributes(...)");
        try {
            this.withButteryProgressBar = obtainStyledAttributes.getBoolean(0, this.withButteryProgressBar);
        } finally {
            obtainStyledAttributes.recycle();
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    private final void prepareViews(Context context) {
        if (this.withButteryProgressBar) {
            ButteryProgressBar butteryProgressBar = new ButteryProgressBar(context, null, 2, null);
            this.butteryProgressBar = butteryProgressBar;
            butteryProgressBar.setId(com.lumiyaviewer.lumiya.phoenix.R.id.loading_layout_buttery_progress_bar_id);
            butteryProgressBar.setVisibility(8);
            addView(butteryProgressBar, new FrameLayout.LayoutParams(-1, -2, 48));
        }
        this.progressBar.setId(com.lumiyaviewer.lumiya.phoenix.R.id.loading_layout_progress_bar_id);
        this.progressBar.setVisibility(8);
        this.progressBar.setIndeterminate(true);
        addView(this.progressBar, new FrameLayout.LayoutParams(-2, -2, 17));
        this.textView.setId(com.lumiyaviewer.lumiya.phoenix.R.id.loading_layout_message_view_id);
        this.textView.setVisibility(8);
        addView(this.textView, new FrameLayout.LayoutParams(-2, -2, 17));
    }

    private final void setMode(boolean z, boolean z2, boolean z3) {
        int childCount = getChildCount();
        int i = 0;
        while (true) {
            if (i >= childCount) {
                break;
            }
            View childAt = getChildAt(i);
            if (Intrinsics.areEqual(childAt, this.progressBar)) {
                childAt.setVisibility(z ? 0 : 8);
            } else if (Intrinsics.areEqual(childAt, this.textView)) {
                childAt.setVisibility(z2 ? 0 : 8);
            } else if (childAt != this.butteryProgressBar || this.butteryProgressBar == null) {
                childAt.setVisibility(z3 ? 0 : 8);
            } else {
                ((ButteryProgressBar) childAt).setVisibility(this.butteryBarVisible ? 0 : 8);
            }
            i++;
        }
        SwipeRefreshLayout swipeRefreshLayout = this.swipeRefreshLayout;
        if (swipeRefreshLayout != null) {
            swipeRefreshLayout.setEnabled(z3);
            if (z3) {
                return;
            }
            swipeRefreshLayout.setRefreshing(false);
        }
    }

    public final void setButteryProgressBar(boolean butteryBarVisible) {
        this.butteryBarVisible = butteryBarVisible;
        ButteryProgressBar butteryProgressBar = this.butteryProgressBar;
        if (butteryProgressBar != null) {
            butteryProgressBar.setVisibility(butteryBarVisible ? 0 : 8);
        }
    }

    public final void setSwipeRefreshLayout(SwipeRefreshLayout swipeRefreshLayout) {
        this.swipeRefreshLayout = swipeRefreshLayout;
    }

    public final void showContent(String str) {
        setMode(false, str != null, true);
        this.textView.setText(str);
        SwipeRefreshLayout swipeRefreshLayout = this.swipeRefreshLayout;
        if (swipeRefreshLayout != null) {
            swipeRefreshLayout.setRefreshing(false);
        }
    }

    public final void showLoading() {
        setMode(true, false, false);
    }

    public final void showMessage(String str) {
        Intrinsics.checkNotNullParameter(str, "str");
        setMode(false, true, false);
        this.textView.setText(str);
    }
}
