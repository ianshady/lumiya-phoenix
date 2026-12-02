package com.lumiyaviewer.lumiya.ui.chat;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import com.lumiyaviewer.lumiya.slproto.chat.generic.ChatEventViewHolder;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ChatEventTimestampUpdater.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u00006\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010#\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0004\u0018\u0000 \u00122\u00020\u0001:\u0001\u0012B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u000e\u0010\u000e\u001a\u00020\u000f2\u0006\u0010\u0010\u001a\u00020\rJ\u000e\u0010\u0011\u001a\u00020\u000f2\u0006\u0010\u0010\u001a\u00020\rR\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u000b\u001a\b\u0012\u0004\u0012\u00020\r0\fX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0013"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/ChatEventTimestampUpdater;", "", "context", "Landroid/content/Context;", "(Landroid/content/Context;)V", "mHandler", "Landroid/os/Handler;", "updateRunnable", "Ljava/lang/Runnable;", "updateRunnablePosted", "", "viewHolders", "", "Lcom/lumiyaviewer/lumiya/slproto/chat/generic/ChatEventViewHolder;", "addViewHolder", "", "chatEventViewHolder", "removeViewHolder", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class ChatEventTimestampUpdater {
    private static final long TIMESTAMP_UPDATE_INTERVAL = 60000;
    private final Context context;
    private final Handler mHandler;
    private Runnable updateRunnable;
    private boolean updateRunnablePosted;
    private final Set<ChatEventViewHolder> viewHolders;

    public ChatEventTimestampUpdater(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        this.context = context;
        this.mHandler = new Handler(Looper.getMainLooper());
        Set<ChatEventViewHolder> setNewSetFromMap = Collections.newSetFromMap(new WeakHashMap());
        Intrinsics.checkNotNullExpressionValue(setNewSetFromMap, "newSetFromMap(...)");
        this.viewHolders = setNewSetFromMap;
        this.updateRunnable = new Runnable() { // from class: com.lumiyaviewer.lumiya.ui.chat.ChatEventTimestampUpdater$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                ChatEventTimestampUpdater._init_$lambda$0(ChatEventTimestampUpdater.this);
            }
        };
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void _init_$lambda$0(ChatEventTimestampUpdater this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.updateRunnablePosted = false;
        for (ChatEventViewHolder chatEventViewHolder : this$0.viewHolders) {
            chatEventViewHolder.updateTimestamp(this$0.context);
        }
        if (!this$0.viewHolders.isEmpty()) {
            this$0.updateRunnablePosted = true;
            Handler handler = this$0.mHandler;
            Runnable runnable = this$0.updateRunnable;
            if (runnable == null) {
                Intrinsics.throwUninitializedPropertyAccessException("updateRunnable");
                runnable = null;
            }
            handler.postDelayed(runnable, 60000L);
        }
    }

    public final void addViewHolder(ChatEventViewHolder chatEventViewHolder) {
        Intrinsics.checkNotNullParameter(chatEventViewHolder, "chatEventViewHolder");
        this.viewHolders.add(chatEventViewHolder);
        if (this.updateRunnablePosted) {
            return;
        }
        this.updateRunnablePosted = true;
        Handler handler = this.mHandler;
        Runnable runnable = this.updateRunnable;
        if (runnable == null) {
            Intrinsics.throwUninitializedPropertyAccessException("updateRunnable");
            runnable = null;
        }
        handler.postDelayed(runnable, 60000L);
    }

    public final void removeViewHolder(ChatEventViewHolder chatEventViewHolder) {
        Intrinsics.checkNotNullParameter(chatEventViewHolder, "chatEventViewHolder");
        this.viewHolders.remove(chatEventViewHolder);
    }
}
