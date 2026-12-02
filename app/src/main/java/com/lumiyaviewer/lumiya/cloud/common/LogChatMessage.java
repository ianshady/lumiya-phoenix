package com.lumiyaviewer.lumiya.cloud.common;

import android.os.Bundle;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: LogChatMessage.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u0000,\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\t\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0004\u0018\u00002\u00020\u0001B1\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\b\u0010\u0004\u001a\u0004\u0018\u00010\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u0012\u0006\u0010\b\u001a\u00020\t\u0012\u0006\u0010\n\u001a\u00020\t¢\u0006\u0002\u0010\u000bB\u000f\b\u0016\u0012\u0006\u0010\f\u001a\u00020\r¢\u0006\u0002\u0010\u000eJ\b\u0010\u0010\u001a\u00020\rH\u0016R\u0010\u0010\b\u001a\u00020\t8\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0002\u001a\u00020\u00038\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0012\u0010\u000f\u001a\u0004\u0018\u00010\u00058\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0006\u001a\u00020\u00078\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\n\u001a\u00020\t8\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\u0011"}, d2 = {"Lcom/lumiyaviewer/lumiya/cloud/common/LogChatMessage;", "Lcom/lumiyaviewer/lumiya/cloud/common/Bundleable;", "chatterType", "", "uuid", "Ljava/util/UUID;", "messageID", "", "chatterName", "", "messageText", "(ILjava/util/UUID;JLjava/lang/String;Ljava/lang/String;)V", "bundle", "Landroid/os/Bundle;", "(Landroid/os/Bundle;)V", "chatterUUID", "toBundle", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class LogChatMessage implements Bundleable {
    public final String chatterName;
    public final int chatterType;
    public final UUID chatterUUID;
    public final long messageID;
    public final String messageText;

    public LogChatMessage(int chatterType, UUID uuid, long messageID, String chatterName, String messageText) {
        Intrinsics.checkNotNullParameter(chatterName, "chatterName");
        Intrinsics.checkNotNullParameter(messageText, "messageText");
        this.chatterType = chatterType;
        this.chatterUUID = uuid;
        this.messageID = messageID;
        this.chatterName = chatterName;
        this.messageText = messageText;
    }

    public LogChatMessage(Bundle bundle) {
        Intrinsics.checkNotNullParameter(bundle, "bundle");
        this.chatterType = bundle.getInt("chatterType");
        this.chatterUUID = !bundle.containsKey("chatterUUID") ? null : UUID.fromString(bundle.getString("chatterUUID"));
        this.messageID = bundle.getLong("messageID");
        String string = bundle.getString("chatterName");
        Intrinsics.checkNotNull(string);
        this.chatterName = string;
        String string2 = bundle.getString("messageText");
        Intrinsics.checkNotNull(string2);
        this.messageText = string2;
    }

    @Override // com.lumiyaviewer.lumiya.cloud.common.Bundleable
    public Bundle toBundle() {
        Bundle $this$toBundle_u24lambda_u241 = new Bundle();
        $this$toBundle_u24lambda_u241.putInt("chatterType", this.chatterType);
        UUID it = this.chatterUUID;
        if (it != null) {
            $this$toBundle_u24lambda_u241.putString("chatterUUID", it.toString());
        }
        $this$toBundle_u24lambda_u241.putLong("messageID", this.messageID);
        $this$toBundle_u24lambda_u241.putString("chatterName", this.chatterName);
        $this$toBundle_u24lambda_u241.putString("messageText", this.messageText);
        return $this$toBundle_u24lambda_u241;
    }
}
