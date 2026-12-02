package com.lumiyaviewer.lumiya.cloud.common;

import android.os.Bundle;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: LogSyncStart.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\u0018\u00002\u00020\u0001B\u0017\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006B\u000f\b\u0016\u0012\u0006\u0010\u0007\u001a\u00020\b¢\u0006\u0002\u0010\tJ\b\u0010\u000b\u001a\u00020\bH\u0016R\u0010\u0010\n\u001a\u00020\u00058\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0002\u001a\u00020\u00038\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\f"}, d2 = {"Lcom/lumiyaviewer/lumiya/cloud/common/LogSyncStart;", "Lcom/lumiyaviewer/lumiya/cloud/common/Bundleable;", "appVersionCode", "", "uuid", "Ljava/util/UUID;", "(ILjava/util/UUID;)V", "bundle", "Landroid/os/Bundle;", "(Landroid/os/Bundle;)V", "agentUUID", "toBundle", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class LogSyncStart implements Bundleable {
    public final UUID agentUUID;
    public final int appVersionCode;

    public LogSyncStart(int appVersionCode, UUID uuid) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        this.appVersionCode = appVersionCode;
        this.agentUUID = uuid;
    }

    public LogSyncStart(Bundle bundle) {
        Intrinsics.checkNotNullParameter(bundle, "bundle");
        this.appVersionCode = bundle.getInt("appVersionCode");
        UUID uuidFromString = UUID.fromString(bundle.getString("agentUUID"));
        Intrinsics.checkNotNullExpressionValue(uuidFromString, "fromString(...)");
        this.agentUUID = uuidFromString;
    }

    @Override // com.lumiyaviewer.lumiya.cloud.common.Bundleable
    public Bundle toBundle() {
        Bundle $this$toBundle_u24lambda_u240 = new Bundle();
        $this$toBundle_u24lambda_u240.putInt("appVersionCode", this.appVersionCode);
        $this$toBundle_u24lambda_u240.putString("agentUUID", this.agentUUID.toString());
        return $this$toBundle_u24lambda_u240;
    }
}
