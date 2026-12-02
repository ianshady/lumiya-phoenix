package com.lumiyaviewer.lumiya.cloud.common;

import android.os.Bundle;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: LogMessagesCompleted.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\t\n\u0002\b\u0004\u0018\u00002\u00020\u0001B\u000f\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004B\u0017\b\u0016\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\u0006\u0010\u0007\u001a\u00020\b¢\u0006\u0002\u0010\tJ\b\u0010\u000b\u001a\u00020\u0003H\u0016R\u0010\u0010\n\u001a\u00020\u00068\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0007\u001a\u00020\b8\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\f"}, d2 = {"Lcom/lumiyaviewer/lumiya/cloud/common/LogMessagesCompleted;", "Lcom/lumiyaviewer/lumiya/cloud/common/Bundleable;", "bundle", "Landroid/os/Bundle;", "(Landroid/os/Bundle;)V", "uuid", "Ljava/util/UUID;", "lastWrittenMessageID", "", "(Ljava/util/UUID;J)V", "agentUUID", "toBundle", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class LogMessagesCompleted implements Bundleable {
    public final UUID agentUUID;
    public final long lastWrittenMessageID;

    public LogMessagesCompleted(Bundle bundle) {
        Intrinsics.checkNotNullParameter(bundle, "bundle");
        UUID uuidFromString = UUID.fromString(bundle.getString("agentUUID"));
        Intrinsics.checkNotNullExpressionValue(uuidFromString, "fromString(...)");
        this.agentUUID = uuidFromString;
        this.lastWrittenMessageID = bundle.getLong("lastWrittenMessageID");
    }

    public LogMessagesCompleted(UUID uuid, long lastWrittenMessageID) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        this.agentUUID = uuid;
        this.lastWrittenMessageID = lastWrittenMessageID;
    }

    @Override // com.lumiyaviewer.lumiya.cloud.common.Bundleable
    public Bundle toBundle() {
        Bundle $this$toBundle_u24lambda_u240 = new Bundle();
        $this$toBundle_u24lambda_u240.putString("agentUUID", this.agentUUID.toString());
        $this$toBundle_u24lambda_u240.putLong("lastWrittenMessageID", this.lastWrittenMessageID);
        return $this$toBundle_u24lambda_u240;
    }
}
