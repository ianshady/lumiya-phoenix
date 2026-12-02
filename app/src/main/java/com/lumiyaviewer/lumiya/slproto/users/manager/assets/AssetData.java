package com.lumiyaviewer.lumiya.slproto.users.manager.assets;

import androidx.core.app.NotificationCompat;
import kotlin.Metadata;

/* JADX INFO: compiled from: AssetData.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0012\n\u0002\b\u0004\b\u0016\u0018\u00002\u00020\u0001B\u0017\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\b\u0010\u0004\u001a\u0004\u0018\u00010\u0005¢\u0006\u0002\u0010\u0006J\b\u0010\u0007\u001a\u0004\u0018\u00010\u0005J\u0006\u0010\b\u001a\u00020\u0003R\u0010\u0010\u0004\u001a\u0004\u0018\u00010\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\t"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/assets/AssetData;", "", NotificationCompat.CATEGORY_STATUS, "", "data", "", "(I[B)V", "getData", "getStatus", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class AssetData {
    private final byte[] data;
    private final int status;

    public AssetData(int status, byte[] data) {
        this.status = status;
        this.data = data;
    }

    public final byte[] getData() {
        return this.data;
    }

    public final int getStatus() {
        return this.status;
    }
}
