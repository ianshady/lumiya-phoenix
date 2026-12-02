package com.lumiyaviewer.lumiya.slproto.chat.generic;

import android.content.Context;
import android.text.format.DateUtils;
import android.view.View;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.render.avatar.AnimationSequenceInfo;
import com.lumiyaviewer.lumiya.ui.chat.ChatterPicView;
import com.lumiyaviewer.lumiya.ui.chat.HasUserPicClickHandler;
import java.lang.ref.WeakReference;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ChatEventViewHolder.kt */
/* JADX INFO: loaded from: classes20.dex */
@Metadata(d1 = {"\u0000D\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\t\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0016\u0018\u00002\u00020\u0001:\u0001 B\u0019\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\n\u0010\u0004\u001a\u0006\u0012\u0002\b\u00030\u0005¢\u0006\u0002\u0010\u0006J\u0006\u0010\u001b\u001a\u00020\u001cJ\u0016\u0010\u001d\u001a\u00020\u001c2\u0006\u0010\u001e\u001a\u00020\u001f2\u0006\u0010\u0019\u001a\u00020\u001aJ\u000e\u0010\u0019\u001a\u00020\u001c2\u0006\u0010\u001e\u001a\u00020\u001fR\u001e\u0010\u0004\u001a\f\u0012\b\u0012\u0006\u0012\u0002\b\u00030\u00050\u0007X\u0084\u0004¢\u0006\b\n\u0000\u001a\u0004\b\b\u0010\tR\u0013\u0010\n\u001a\u0004\u0018\u00010\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000b\u0010\fR\u0013\u0010\r\u001a\u0004\u0018\u00010\u000e¢\u0006\b\n\u0000\u001a\u0004\b\u000f\u0010\u0010R\u0013\u0010\u0011\u001a\u0004\u0018\u00010\u000e¢\u0006\b\n\u0000\u001a\u0004\b\u0012\u0010\u0010R\u0013\u0010\u0013\u001a\u0004\u0018\u00010\u0014¢\u0006\b\n\u0000\u001a\u0004\b\u0015\u0010\u0016R\u0013\u0010\u0017\u001a\u0004\u0018\u00010\u0014¢\u0006\b\n\u0000\u001a\u0004\b\u0018\u0010\u0016R\u000e\u0010\u0019\u001a\u00020\u001aX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006!"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/chat/generic/ChatEventViewHolder;", "Landroidx/recyclerview/widget/RecyclerView$ViewHolder;", "view", "Landroid/view/View;", "adapter", "Landroidx/recyclerview/widget/RecyclerView$Adapter;", "(Landroid/view/View;Landroidx/recyclerview/widget/RecyclerView$Adapter;)V", "Ljava/lang/ref/WeakReference;", "getAdapter", "()Ljava/lang/ref/WeakReference;", "bubbleView", "getBubbleView", "()Landroid/view/View;", "chatSourceIcon", "Lcom/lumiyaviewer/lumiya/ui/chat/ChatterPicView;", "getChatSourceIcon", "()Lcom/lumiyaviewer/lumiya/ui/chat/ChatterPicView;", "chatSourceIconRight", "getChatSourceIconRight", "textView", "Landroid/widget/TextView;", "getTextView", "()Landroid/widget/TextView;", "timestampView", "getTimestampView", "updateTimestamp", "", "requestAdapterUpdate", "", "setupTimestampUpdate", "context", "Landroid/content/Context;", "Factory", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class ChatEventViewHolder extends RecyclerView.ViewHolder {
    private final WeakReference<RecyclerView.Adapter<?>> adapter;
    private final View bubbleView;
    private final ChatterPicView chatSourceIcon;
    private final ChatterPicView chatSourceIconRight;
    private final TextView textView;
    private final TextView timestampView;
    private long updateTimestamp;

    /* JADX INFO: compiled from: ChatEventViewHolder.kt */
    @Metadata(d1 = {"\u0000\u001c\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\bæ\u0080\u0001\u0018\u00002\u00020\u0001J\u001c\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u00052\n\u0010\u0006\u001a\u0006\u0012\u0002\b\u00030\u0007H&¨\u0006\b"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/chat/generic/ChatEventViewHolder$Factory;", "", "createViewHolder", "Lcom/lumiyaviewer/lumiya/slproto/chat/generic/ChatEventViewHolder;", "view", "Landroid/view/View;", "adapter", "Landroidx/recyclerview/widget/RecyclerView$Adapter;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public interface Factory {
        ChatEventViewHolder createViewHolder(View view, RecyclerView.Adapter<?> adapter);
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    /* JADX WARN: Multi-variable type inference failed */
    public ChatEventViewHolder(View view, RecyclerView.Adapter<?> adapter) {
        super(view);
        Intrinsics.checkNotNullParameter(view, "view");
        Intrinsics.checkNotNullParameter(adapter, "adapter");
        this.updateTimestamp = 0L;
        this.adapter = new WeakReference<>(adapter);
        this.timestampView = (TextView) view.findViewById(R.id.chatMessageTimestamp);
        this.textView = (TextView) view.findViewById(R.id.chatMessageTextView);
        this.bubbleView = view.findViewById(R.id.chatMessageBubble);
        this.chatSourceIcon = (ChatterPicView) view.findViewById(R.id.chatMessageSourceIcon);
        this.chatSourceIconRight = (ChatterPicView) view.findViewById(R.id.chatMessageSourceIconRight);
        HasUserPicClickHandler hasUserPicClickHandler = adapter instanceof HasUserPicClickHandler ? (HasUserPicClickHandler) adapter : null;
        View.OnClickListener userPicClickListener = hasUserPicClickHandler != null ? hasUserPicClickHandler.getUserPicClickListener() : null;
        if (userPicClickListener == null) {
            return;
        }
        ChatterPicView chatterPicView = this.chatSourceIcon;
        if (chatterPicView != null) {
            chatterPicView.setOnClickListener(userPicClickListener);
        }
        ChatterPicView chatterPicView2 = this.chatSourceIconRight;
        if (chatterPicView2 != null) {
            chatterPicView2.setOnClickListener(userPicClickListener);
        }
    }

    protected final WeakReference<RecyclerView.Adapter<?>> getAdapter() {
        return this.adapter;
    }

    public final View getBubbleView() {
        return this.bubbleView;
    }

    public final ChatterPicView getChatSourceIcon() {
        return this.chatSourceIcon;
    }

    public final ChatterPicView getChatSourceIconRight() {
        return this.chatSourceIconRight;
    }

    public final TextView getTextView() {
        return this.textView;
    }

    public final TextView getTimestampView() {
        return this.timestampView;
    }

    public final void requestAdapterUpdate() {
        RecyclerView.Adapter<?> adapter = this.adapter.get();
        if (adapter != null) {
            adapter.notifyItemChanged(getAdapterPosition());
        }
    }

    public final void setupTimestampUpdate(Context context, long updateTimestamp) {
        Intrinsics.checkNotNullParameter(context, "context");
        this.updateTimestamp = updateTimestamp;
        updateTimestamp(context);
    }

    public final void updateTimestamp(Context context) {
        String relativeTimeSpanString;
        Intrinsics.checkNotNullParameter(context, "context");
        if (this.timestampView != null) {
            if (this.updateTimestamp == 0) {
                this.timestampView.setVisibility(8);
                return;
            }
            long currentTimeMillis = System.currentTimeMillis();
            TextView textView = this.timestampView;
            if (currentTimeMillis < this.updateTimestamp + AnimationSequenceInfo.MAX_ANIMATION_LENGTH) {
                relativeTimeSpanString = context.getString(R.string.now);
            } else {
                relativeTimeSpanString = DateUtils.getRelativeTimeSpanString(this.updateTimestamp, currentTimeMillis, AnimationSequenceInfo.MAX_ANIMATION_LENGTH, 262144).toString();
            }
            textView.setText(relativeTimeSpanString);
            this.timestampView.setVisibility(0);
        }
    }
}
