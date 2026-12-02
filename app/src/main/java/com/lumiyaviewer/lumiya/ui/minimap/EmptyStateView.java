package com.lumiyaviewer.lumiya.ui.minimap;

import android.content.Context;
import android.graphics.Color;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: EmptyStateView.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u0000@\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\b\u0016\u0018\u00002\u00020\u0001B%\b\u0007\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\n\b\u0002\u0010\u0004\u001a\u0004\u0018\u00010\u0005\u0012\b\b\u0002\u0010\u0006\u001a\u00020\u0007¢\u0006\u0002\u0010\bJ\u0016\u0010\u000e\u001a\u00020\u000f2\u0006\u0010\u0010\u001a\u00020\u00112\u0006\u0010\u0012\u001a\u00020\u0011J\u000e\u0010\u0013\u001a\u00020\u000f2\u0006\u0010\u0014\u001a\u00020\u0015R\u000e\u0010\t\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\fX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0016"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/minimap/EmptyStateView;", "Landroid/widget/LinearLayout;", "context", "Landroid/content/Context;", "attrs", "Landroid/util/AttributeSet;", "defStyleAttr", "", "(Landroid/content/Context;Landroid/util/AttributeSet;I)V", "messageView", "Landroid/widget/TextView;", "retryButton", "Landroid/widget/Button;", "titleView", "setMessage", "", "title", "", "message", "setOnRetryClickListener", "listener", "Landroid/view/View$OnClickListener;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class EmptyStateView extends LinearLayout {
    private final TextView messageView;
    private final Button retryButton;
    private final TextView titleView;

    /* JADX WARN: 'this' call moved to the top of the method (can break code semantics) */
    public EmptyStateView(Context context) {
        this(context, null, 0, 6, null);
        Intrinsics.checkNotNullParameter(context, "context");
    }

    /* JADX WARN: 'this' call moved to the top of the method (can break code semantics) */
    public EmptyStateView(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0, 4, null);
        Intrinsics.checkNotNullParameter(context, "context");
    }

    public /* synthetic */ EmptyStateView(Context context, AttributeSet attributeSet, int i, int i2, DefaultConstructorMarker defaultConstructorMarker) {
        this(context, (i2 & 2) != 0 ? null : attributeSet, (i2 & 4) != 0 ? 0 : i);
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public EmptyStateView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        Intrinsics.checkNotNullParameter(context, "context");
        setOrientation(1);
        setGravity(17);
        setBackgroundColor(Color.argb(220, 20, 24, 30));
        int paddingPx = (int) TypedValue.applyDimension(1, 24.0f, getResources().getDisplayMetrics());
        setPadding(paddingPx, paddingPx, paddingPx, paddingPx);
        TextView $this$_init__u24lambda_u240 = new TextView(context);
        $this$_init__u24lambda_u240.setId(LinearLayout.generateViewId());
        $this$_init__u24lambda_u240.setText("Map Tile Stalled / Unavailable");
        $this$_init__u24lambda_u240.setTextColor(-1);
        $this$_init__u24lambda_u240.setTextSize(2, 18.0f);
        $this$_init__u24lambda_u240.setTypeface(null, 1);
        $this$_init__u24lambda_u240.setGravity(17);
        this.titleView = $this$_init__u24lambda_u240;
        LinearLayout.LayoutParams $this$_init__u24lambda_u241 = new LinearLayout.LayoutParams(-2, -2);
        $this$_init__u24lambda_u241.bottomMargin = (int) TypedValue.applyDimension(1, 12.0f, getResources().getDisplayMetrics());
        addView(this.titleView, $this$_init__u24lambda_u241);
        TextView $this$_init__u24lambda_u242 = new TextView(context);
        $this$_init__u24lambda_u242.setId(LinearLayout.generateViewId());
        $this$_init__u24lambda_u242.setText("Map tile packets did not arrive within the timeout period. Please check your network connection and try again.");
        $this$_init__u24lambda_u242.setTextColor(-3355444);
        $this$_init__u24lambda_u242.setTextSize(2, 14.0f);
        $this$_init__u24lambda_u242.setGravity(17);
        this.messageView = $this$_init__u24lambda_u242;
        LinearLayout.LayoutParams $this$_init__u24lambda_u243 = new LinearLayout.LayoutParams(-2, -2);
        $this$_init__u24lambda_u243.bottomMargin = (int) TypedValue.applyDimension(1, 20.0f, getResources().getDisplayMetrics());
        addView(this.messageView, $this$_init__u24lambda_u243);
        Button $this$_init__u24lambda_u244 = new Button(context);
        $this$_init__u24lambda_u244.setId(LinearLayout.generateViewId());
        $this$_init__u24lambda_u244.setText("Retry");
        $this$_init__u24lambda_u244.setBackgroundColor(Color.rgb(0, 150, 136));
        $this$_init__u24lambda_u244.setTextColor(-1);
        $this$_init__u24lambda_u244.setAllCaps(false);
        this.retryButton = $this$_init__u24lambda_u244;
        LinearLayout.LayoutParams buttonParams = new LinearLayout.LayoutParams(-2, -2);
        addView(this.retryButton, buttonParams);
    }

    public final void setOnRetryClickListener(View.OnClickListener listener) {
        Intrinsics.checkNotNullParameter(listener, "listener");
        this.retryButton.setOnClickListener(listener);
    }

    public final void setMessage(String title, String message) {
        Intrinsics.checkNotNullParameter(title, "title");
        Intrinsics.checkNotNullParameter(message, "message");
        this.titleView.setText(title);
        this.messageView.setText(message);
    }
}
