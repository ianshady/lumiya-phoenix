package com.lumiyaviewer.lumiya.ui.chat;

import android.view.View;
import androidx.recyclerview.widget.RecyclerView;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.phoenix.R;
import kotlin.Metadata;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Lambda;

/* JADX INFO: compiled from: ChatFragment.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u0000\b\n\u0000\n\u0002\u0018\u0002\n\u0000\u0010\u0000\u001a\u00020\u0001H\n¢\u0006\u0002\b\u0002"}, d2 = {"<anonymous>", "Ljava/lang/Runnable;", "invoke"}, k = 3, mv = {1, 9, 0}, xi = 48)
final class ChatFragment$updateVisibleRangeRunnable$2 extends Lambda<Runnable> implements Function0<Runnable> {
    final /* synthetic */ ChatFragment this$0;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    ChatFragment$updateVisibleRangeRunnable$2(ChatFragment chatFragment) {
        super(0);
        this.this$0 = chatFragment;
    }

    @Override // kotlin.jvm.functions.Function0
    public final Runnable invoke() {
        final ChatFragment chatFragment = this.this$0;
        return new Runnable() { // from class: com.lumiyaviewer.lumiya.ui.chat.ChatFragment$updateVisibleRangeRunnable$2$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                ChatFragment$updateVisibleRangeRunnable$2.invoke$lambda$0(chatFragment);
            }
        };
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void invoke$lambda$0(ChatFragment this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.updateRunnablePosted = false;
        View view = this$0.getView();
        ChatRecyclerAdapter adapter = this$0.adapter;
        ChatLayoutManager layoutManager = this$0.layoutManager;
        if (adapter == null || layoutManager == null || view == null) {
            return;
        }
        RecyclerView recyclerView = (RecyclerView) view.findViewById(R.id.chatLogView);
        Debug.Printf("UpdateVisibleRange: pending %b, first %d, last %d", Boolean.valueOf(recyclerView.hasPendingAdapterUpdates()), Integer.valueOf(layoutManager.findFirstVisibleItemPosition()), Integer.valueOf(layoutManager.findLastVisibleItemPosition()));
        if (recyclerView.hasPendingAdapterUpdates()) {
            this$0.updateRunnablePosted = true;
            this$0.mHandler.post(this$0.getUpdateVisibleRangeRunnable());
            return;
        }
        this$0.updateHasMoreItems();
        int findFirstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition();
        int findLastVisibleItemPosition = layoutManager.findLastVisibleItemPosition();
        if (this$0.scrollToBottomNeeded) {
            findLastVisibleItemPosition = adapter.getItemCount() - 1;
        }
        adapter.setVisibleRange(findFirstVisibleItemPosition, findLastVisibleItemPosition);
    }
}
