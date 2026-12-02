package com.lumiyaviewer.lumiya.cloud.common;

import android.os.Bundle;
import com.google.common.base.Strings;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: LogFlushMessages.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0005\u0018\u00002\u00020\u0001B\u000f\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004B#\b\u0016\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\b\u0010\u0007\u001a\u0004\u0018\u00010\b\u0012\b\u0010\t\u001a\u0004\u0018\u00010\b¢\u0006\u0002\u0010\nJ\b\u0010\f\u001a\u00020\u0003H\u0016R\u0012\u0010\u0007\u001a\u0004\u0018\u00010\b8\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u000b\u001a\u00020\u00068\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0012\u0010\t\u001a\u0004\u0018\u00010\b8\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\r"}, d2 = {"Lcom/lumiyaviewer/lumiya/cloud/common/LogFlushMessages;", "Lcom/lumiyaviewer/lumiya/cloud/common/Bundleable;", "bundle", "Landroid/os/Bundle;", "(Landroid/os/Bundle;)V", "uuid", "Ljava/util/UUID;", "agentName", "", "chatterName", "(Ljava/util/UUID;Ljava/lang/String;Ljava/lang/String;)V", "agentUUID", "toBundle", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class LogFlushMessages implements Bundleable {
    public final String agentName;
    public final UUID agentUUID;
    public final String chatterName;

    public LogFlushMessages(Bundle bundle) {
        Intrinsics.checkNotNullParameter(bundle, "bundle");
        UUID uuidFromString = UUID.fromString(bundle.getString("agentUUID"));
        Intrinsics.checkNotNullExpressionValue(uuidFromString, "fromString(...)");
        this.agentUUID = uuidFromString;
        this.agentName = Strings.nullToEmpty(bundle.getString("agentName"));
        this.chatterName = bundle.getString("chatterName");
    }

    public LogFlushMessages(UUID uuid, String agentName, String chatterName) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        this.agentUUID = uuid;
        this.agentName = agentName;
        this.chatterName = chatterName;
    }

    @Override // com.lumiyaviewer.lumiya.cloud.common.Bundleable
    public Bundle toBundle() {
        Bundle $this$toBundle_u24lambda_u240 = new Bundle();
        $this$toBundle_u24lambda_u240.putString("agentUUID", this.agentUUID.toString());
        $this$toBundle_u24lambda_u240.putString("agentName", this.agentName);
        $this$toBundle_u24lambda_u240.putString("chatterName", this.chatterName);
        return $this$toBundle_u24lambda_u240;
    }
}
