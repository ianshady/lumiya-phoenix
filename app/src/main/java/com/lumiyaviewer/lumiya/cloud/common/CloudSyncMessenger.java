package com.lumiyaviewer.lumiya.cloud.common;

import android.os.Bundle;
import android.os.Message;
import android.os.Messenger;
import android.os.RemoteException;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: CloudSyncMessenger.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\bÆ\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J,\u0010\u0003\u001a\u00020\u00042\b\u0010\u0005\u001a\u0004\u0018\u00010\u00062\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\n2\b\u0010\u000b\u001a\u0004\u0018\u00010\u0006H\u0007¨\u0006\f"}, d2 = {"Lcom/lumiyaviewer/lumiya/cloud/common/CloudSyncMessenger;", "", "()V", "sendMessage", "", "messenger", "Landroid/os/Messenger;", "messageType", "Lcom/lumiyaviewer/lumiya/cloud/common/MessageType;", "bundleable", "Lcom/lumiyaviewer/lumiya/cloud/common/Bundleable;", "replyTo", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class CloudSyncMessenger {
    public static final CloudSyncMessenger INSTANCE = new CloudSyncMessenger();

    private CloudSyncMessenger() {
    }

    @JvmStatic
    public static final boolean sendMessage(Messenger messenger, MessageType messageType, Bundleable bundleable, Messenger replyTo) {
        Intrinsics.checkNotNullParameter(messageType, "messageType");
        Intrinsics.checkNotNullParameter(bundleable, "bundleable");
        if (messenger == null) {
            return false;
        }
        Bundle $this$sendMessage_u24lambda_u240 = new Bundle();
        $this$sendMessage_u24lambda_u240.putString("messageType", messageType.toString());
        $this$sendMessage_u24lambda_u240.putBundle("message", bundleable.toBundle());
        Message msg = Message.obtain(null, 100, $this$sendMessage_u24lambda_u240);
        msg.replyTo = replyTo;
        try {
            messenger.send(msg);
            return true;
        } catch (RemoteException e) {
            return false;
        }
    }
}
