package com.lumiyaviewer.lumiya.slproto;

import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SLMessageEventListener.kt */
/* JADX INFO: loaded from: classes20.dex */
@Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\bf\u0018\u00002\u00020\u0001:\u0001\u0007J\u0010\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u0005H&J\u0010\u0010\u0006\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u0005H&¨\u0006\b"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/SLMessageEventListener;", "", "onMessageAcknowledged", "", "message", "Lcom/lumiyaviewer/lumiya/slproto/SLMessage;", "onMessageTimeout", "SLMessageBaseEventListener", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public interface SLMessageEventListener {
    void onMessageAcknowledged(SLMessage message);

    void onMessageTimeout(SLMessage message);

    /* JADX INFO: compiled from: SLMessageEventListener.kt */
    @Metadata(d1 = {"\u0000\u001a\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\b&\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002J\u0010\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u0006H\u0016J\u0010\u0010\u0007\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u0006H\u0016¨\u0006\b"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/SLMessageEventListener$SLMessageBaseEventListener;", "Lcom/lumiyaviewer/lumiya/slproto/SLMessageEventListener;", "()V", "onMessageAcknowledged", "", "message", "Lcom/lumiyaviewer/lumiya/slproto/SLMessage;", "onMessageTimeout", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static abstract class SLMessageBaseEventListener implements SLMessageEventListener {
        @Override // com.lumiyaviewer.lumiya.slproto.SLMessageEventListener
        public void onMessageAcknowledged(SLMessage message) {
            Intrinsics.checkNotNullParameter(message, "message");
        }

        @Override // com.lumiyaviewer.lumiya.slproto.SLMessageEventListener
        public void onMessageTimeout(SLMessage message) {
            Intrinsics.checkNotNullParameter(message, "message");
        }
    }
}
