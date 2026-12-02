package com.lumiyaviewer.lumiya.ui.chat;

import android.content.Context;
import android.graphics.PointF;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.LinearSmoothScroller;
import androidx.recyclerview.widget.RecyclerView;
import com.google.vr.vrcore.controller.api.AutomatedControllerConstants;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ChatLayoutManager.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u0000@\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\b\u0004\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004*\u0002\n\u000e\u0018\u0000 \u00182\u00020\u0001:\u0002\u0018\u0019B\u001d\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007¢\u0006\u0002\u0010\bJ\u000e\u0010\u0010\u001a\u00020\u00112\u0006\u0010\f\u001a\u00020\u0007J \u0010\u0012\u001a\u00020\u00112\u0006\u0010\u0013\u001a\u00020\u00142\u0006\u0010\u0015\u001a\u00020\u00162\u0006\u0010\u0017\u001a\u00020\u0005H\u0016R\u0010\u0010\t\u001a\u00020\nX\u0082\u0004¢\u0006\u0004\n\u0002\u0010\u000bR\u000e\u0010\f\u001a\u00020\u0007X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\r\u001a\u00020\u000eX\u0082\u0004¢\u0006\u0004\n\u0002\u0010\u000f¨\u0006\u001a"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/ChatLayoutManager;", "Landroidx/recyclerview/widget/LinearLayoutManager;", "context", "Landroid/content/Context;", AutomatedControllerConstants.OrientationEvent.TYPE, "", "reverseLayout", "", "(Landroid/content/Context;IZ)V", "fastSmoothScroller", "com/lumiyaviewer/lumiya/ui/chat/ChatLayoutManager$fastSmoothScroller$1", "Lcom/lumiyaviewer/lumiya/ui/chat/ChatLayoutManager$fastSmoothScroller$1;", "isFast", "smoothScroller", "com/lumiyaviewer/lumiya/ui/chat/ChatLayoutManager$smoothScroller$1", "Lcom/lumiyaviewer/lumiya/ui/chat/ChatLayoutManager$smoothScroller$1;", "setScrollMode", "", "smoothScrollToPosition", "recyclerView", "Landroidx/recyclerview/widget/RecyclerView;", "state", "Landroidx/recyclerview/widget/RecyclerView$State;", "position", "Companion", "SmoothScroller", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class ChatLayoutManager extends LinearLayoutManager {
    private static final float SMOOTH_SCROLL_FAST_SPEED = 20.0f;
    private static final float SMOOTH_SCROLL_SPEED = 1000.0f;
    private final SmoothScroller fastSmoothScroller;
    private boolean isFast;
    private final SmoothScroller smoothScroller;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    /* JADX WARN: Type inference failed for: r0v1, types: [com.lumiyaviewer.lumiya.ui.chat.ChatLayoutManager$smoothScroller$1] */
    /* JADX WARN: Type inference failed for: r0v2, types: [com.lumiyaviewer.lumiya.ui.chat.ChatLayoutManager$fastSmoothScroller$1] */
    public ChatLayoutManager(final Context context, int orientation, boolean reverseLayout) {
        super(context, orientation, reverseLayout);
        Intrinsics.checkNotNullParameter(context, "context");
        this.smoothScroller = new SmoothScroller(context) { // from class: com.lumiyaviewer.lumiya.ui.chat.ChatLayoutManager$smoothScroller$1
            @Override // com.lumiyaviewer.lumiya.ui.chat.ChatLayoutManager.SmoothScroller
            protected float getScrollMs() {
                return 1000.0f;
            }
        };
        this.fastSmoothScroller = new SmoothScroller(context) { // from class: com.lumiyaviewer.lumiya.ui.chat.ChatLayoutManager$fastSmoothScroller$1
            @Override // com.lumiyaviewer.lumiya.ui.chat.ChatLayoutManager.SmoothScroller
            protected float getScrollMs() {
                return 20.0f;
            }
        };
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: compiled from: ChatLayoutManager.kt */
    @Metadata(d1 = {"\u0000.\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\b¢\u0004\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u0010\u0010\u0007\u001a\u00020\u00062\u0006\u0010\b\u001a\u00020\tH\u0014J\u0012\u0010\n\u001a\u0004\u0018\u00010\u000b2\u0006\u0010\f\u001a\u00020\rH\u0016J\b\u0010\u000e\u001a\u00020\u0006H$R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082D¢\u0006\u0002\n\u0000¨\u0006\u000f"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/ChatLayoutManager$SmoothScroller;", "Landroidx/recyclerview/widget/LinearSmoothScroller;", "context", "Landroid/content/Context;", "(Lcom/lumiyaviewer/lumiya/ui/chat/ChatLayoutManager;Landroid/content/Context;)V", "scrollDp", "", "calculateSpeedPerPixel", "displayMetrics", "Landroid/util/DisplayMetrics;", "computeScrollVectorForPosition", "Landroid/graphics/PointF;", "targetPosition", "", "getScrollMs", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    abstract class SmoothScroller extends LinearSmoothScroller {
        private final float scrollDp;

        protected abstract float getScrollMs();

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public SmoothScroller(Context context) {
            super(context);
            Intrinsics.checkNotNullParameter(context, "context");
            this.scrollDp = 200.0f;
        }

        @Override // androidx.recyclerview.widget.LinearSmoothScroller
        protected float calculateSpeedPerPixel(DisplayMetrics displayMetrics) {
            Intrinsics.checkNotNullParameter(displayMetrics, "displayMetrics");
            return getScrollMs() / TypedValue.applyDimension(1, this.scrollDp, displayMetrics);
        }

        @Override // androidx.recyclerview.widget.RecyclerView.SmoothScroller
        public PointF computeScrollVectorForPosition(int targetPosition) {
            return ChatLayoutManager.this.computeScrollVectorForPosition(targetPosition);
        }
    }

    public final void setScrollMode(boolean isFast) {
        this.isFast = isFast;
    }

    @Override // androidx.recyclerview.widget.LinearLayoutManager, androidx.recyclerview.widget.RecyclerView.LayoutManager
    public void smoothScrollToPosition(RecyclerView recyclerView, RecyclerView.State state, int position) {
        Intrinsics.checkNotNullParameter(recyclerView, "recyclerView");
        Intrinsics.checkNotNullParameter(state, "state");
        SmoothScroller scroller = this.isFast ? this.fastSmoothScroller : this.smoothScroller;
        scroller.setTargetPosition(position);
        startSmoothScroll(scroller);
    }
}
