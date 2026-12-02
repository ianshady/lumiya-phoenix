package com.lumiyaviewer.lumiya.cloud.common;

import android.os.Bundle;
import androidx.core.app.NotificationCompat;
import kotlin.Metadata;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: LogSyncStatus.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\u0018\u00002\u00020\u0001:\u0001\rB!\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\b\u0010\u0006\u001a\u0004\u0018\u00010\u0007¢\u0006\u0002\u0010\bB\u000f\b\u0016\u0012\u0006\u0010\t\u001a\u00020\n¢\u0006\u0002\u0010\u000bJ\b\u0010\f\u001a\u00020\nH\u0016R\u0012\u0010\u0006\u001a\u0004\u0018\u00010\u00078\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0002\u001a\u00020\u00038\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0004\u001a\u00020\u00058\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\u000e"}, d2 = {"Lcom/lumiyaviewer/lumiya/cloud/common/LogSyncStatus;", "Lcom/lumiyaviewer/lumiya/cloud/common/Bundleable;", "pluginVersionCode", "", NotificationCompat.CATEGORY_STATUS, "Lcom/lumiyaviewer/lumiya/cloud/common/LogSyncStatus$Status;", "errorMessage", "", "(ILcom/lumiyaviewer/lumiya/cloud/common/LogSyncStatus$Status;Ljava/lang/String;)V", "bundle", "Landroid/os/Bundle;", "(Landroid/os/Bundle;)V", "toBundle", "Status", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class LogSyncStatus implements Bundleable {
    public final String errorMessage;
    public final int pluginVersionCode;
    public final Status status;

    /* JADX INFO: compiled from: LogSyncStatus.kt */
    @Metadata(d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0002\b\u0005\b\u0086\u0081\u0002\u0018\u00002\b\u0012\u0004\u0012\u00020\u00000\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002j\u0002\b\u0003j\u0002\b\u0004j\u0002\b\u0005¨\u0006\u0006"}, d2 = {"Lcom/lumiyaviewer/lumiya/cloud/common/LogSyncStatus$Status;", "", "(Ljava/lang/String;I)V", "Ready", "AppVersionRejected", "GoogleDriveError", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public enum Status {
        Ready,
        AppVersionRejected,
        GoogleDriveError;

        private static final /* synthetic */ Status[] $VALUES = values();
        private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

        public static EnumEntries<Status> getEntries() {
            return $ENTRIES;
        }
    }

    public LogSyncStatus(int pluginVersionCode, Status status, String errorMessage) {
        Intrinsics.checkNotNullParameter(status, "status");
        this.pluginVersionCode = pluginVersionCode;
        this.status = status;
        this.errorMessage = errorMessage;
    }

    public LogSyncStatus(Bundle bundle) {
        Intrinsics.checkNotNullParameter(bundle, "bundle");
        this.pluginVersionCode = bundle.getInt("pluginVersionCode");
        String string = bundle.getString(NotificationCompat.CATEGORY_STATUS);
        Intrinsics.checkNotNull(string);
        this.status = Status.valueOf(string);
        this.errorMessage = bundle.getString("errorMessage");
    }

    @Override // com.lumiyaviewer.lumiya.cloud.common.Bundleable
    public Bundle toBundle() {
        Bundle $this$toBundle_u24lambda_u240 = new Bundle();
        $this$toBundle_u24lambda_u240.putInt("pluginVersionCode", this.pluginVersionCode);
        $this$toBundle_u24lambda_u240.putString(NotificationCompat.CATEGORY_STATUS, this.status.toString());
        $this$toBundle_u24lambda_u240.putString("errorMessage", this.errorMessage);
        return $this$toBundle_u24lambda_u240;
    }
}
