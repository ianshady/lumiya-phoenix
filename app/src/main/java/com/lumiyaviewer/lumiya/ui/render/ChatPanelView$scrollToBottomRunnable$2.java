package com.lumiyaviewer.lumiya.ui.render;

import androidx.recyclerview.widget.RecyclerView;
import com.lumiyaviewer.lumiya.ui.chat.ChatLayoutManager;
import com.lumiyaviewer.lumiya.ui.chat.ChatRecyclerAdapter;
import kotlin.Metadata;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Lambda;

/* JADX INFO: compiled from: ChatPanelView.kt */
/* JADX INFO: loaded from: classes16.dex */
@Metadata(d1 = {"\u0000\b\n\u0000\n\u0002\u0018\u0002\n\u0000\u0010\u0000\u001a\u00020\u0001H\n¢\u0006\u0002\b\u0002"}, d2 = {"<anonymous>", "Ljava/lang/Runnable;", "invoke"}, k = 3, mv = {1, 9, 0}, xi = 48)
final class ChatPanelView$scrollToBottomRunnable$2 extends Lambda<Runnable> implements Function0<Runnable> {
    final /* synthetic */ ChatPanelView this$0;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    ChatPanelView$scrollToBottomRunnable$2(ChatPanelView chatPanelView) {
        super(0);
        this.this$0 = chatPanelView;
    }

    @Override // kotlin.jvm.functions.Function0
    public final Runnable invoke() {
        final ChatPanelView chatPanelView = this.this$0;
        return new Runnable() { // from class: com.lumiyaviewer.lumiya.ui.render.ChatPanelView$scrollToBottomRunnable$2$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                ChatPanelView$scrollToBottomRunnable$2.invoke$lambda$0(chatPanelView);
            }
        };
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void invoke$lambda$0(ChatPanelView this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.scrollToBottomRunnablePosted = false;
        RecyclerView chatPanelLog = this$0.binding.chatPanelLog;
        Intrinsics.checkNotNullExpressionValue(chatPanelLog, "chatPanelLog");
        if (chatPanelLog.hasPendingAdapterUpdates()) {
            this$0.scrollToBottomRunnablePosted = true;
            this$0.mHandler.post(this$0.getScrollToBottomRunnable());
            return;
        }
        ChatRecyclerAdapter adapter = this$0.adapter;
        ChatLayoutManager layoutManager = this$0.layoutManager;
        if (adapter != null && layoutManager != null) {
            if (this$0.scrollToBottomForceDown && adapter.hasMoreItemsAtBottom()) {
                this$0.scrollToBottomNeeded = false;
                adapter.restartAtBottom();
            }
            int itemCount = adapter.getItemCount();
            if (itemCount > 0) {
                layoutManager.setScrollMode(this$0.scrollToBottomForceDown);
                chatPanelLog.smoothScrollToPosition(itemCount - 1);
                this$0.scrollToBottomNeeded = true;
                this$0.scrollToBottomForceDown = false;
            }
        }
    }
}
