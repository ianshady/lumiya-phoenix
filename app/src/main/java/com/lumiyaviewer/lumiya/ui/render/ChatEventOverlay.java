package com.lumiyaviewer.lumiya.ui.render;

import android.widget.TextView;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ChatEventOverlay.kt */
/* JADX INFO: loaded from: classes16.dex */
@Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\t\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0000\u0018\u00002\u00020\u0001B\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006R\u0010\u0010\u0004\u001a\u00020\u00058\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0002\u001a\u00020\u00038\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/render/ChatEventOverlay;", "", "timestamp", "", "textView", "Landroid/widget/TextView;", "(JLandroid/widget/TextView;)V", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class ChatEventOverlay {
    public final TextView textView;
    public final long timestamp;

    public ChatEventOverlay(long timestamp, TextView textView) {
        Intrinsics.checkNotNullParameter(textView, "textView");
        this.timestamp = timestamp;
        this.textView = textView;
    }
}
