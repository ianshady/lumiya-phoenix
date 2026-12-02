package com.lumiyaviewer.lumiya.dao;

import androidx.core.app.NotificationCompat;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;

/* JADX INFO: compiled from: CachedAsset.kt */
/* JADX INFO: loaded from: classes18.dex */
@Metadata(d1 = {"\u0000$\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0012\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0012\u0018\u00002\u00020\u0001B3\b\u0007\u0012\n\b\u0002\u0010\u0002\u001a\u0004\u0018\u00010\u0003\u0012\b\b\u0002\u0010\u0004\u001a\u00020\u0005\u0012\n\b\u0002\u0010\u0006\u001a\u0004\u0018\u00010\u0007\u0012\b\b\u0002\u0010\b\u001a\u00020\t¢\u0006\u0002\u0010\nR\u001c\u0010\u0006\u001a\u0004\u0018\u00010\u0007X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u000b\u0010\f\"\u0004\b\r\u0010\u000eR\u001c\u0010\u0002\u001a\u0004\u0018\u00010\u0003X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u000f\u0010\u0010\"\u0004\b\u0011\u0010\u0012R\u001a\u0010\b\u001a\u00020\tX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0013\u0010\u0014\"\u0004\b\u0015\u0010\u0016R\u001a\u0010\u0004\u001a\u00020\u0005X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0017\u0010\u0018\"\u0004\b\u0019\u0010\u001a¨\u0006\u001b"}, d2 = {"Lcom/lumiyaviewer/lumiya/dao/CachedAsset;", "", "key", "", NotificationCompat.CATEGORY_STATUS, "", "data", "", "mustRevalidate", "", "(Ljava/lang/String;I[BZ)V", "getData", "()[B", "setData", "([B)V", "getKey", "()Ljava/lang/String;", "setKey", "(Ljava/lang/String;)V", "getMustRevalidate", "()Z", "setMustRevalidate", "(Z)V", "getStatus", "()I", "setStatus", "(I)V", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class CachedAsset {
    private byte[] data;
    private String key;
    private boolean mustRevalidate;
    private int status;

    public CachedAsset() {
        this(null, 0, null, false, 15, null);
    }

    public CachedAsset(String str) {
        this(str, 0, null, false, 14, null);
    }

    public CachedAsset(String str, int i) {
        this(str, i, null, false, 12, null);
    }

    public CachedAsset(String str, int i, byte[] bArr) {
        this(str, i, bArr, false, 8, null);
    }

    public CachedAsset(String key, int status, byte[] data, boolean mustRevalidate) {
        this.key = key;
        this.status = status;
        this.data = data;
        this.mustRevalidate = mustRevalidate;
    }

    public /* synthetic */ CachedAsset(String str, int i, byte[] bArr, boolean z, int i2, DefaultConstructorMarker defaultConstructorMarker) {
        this((i2 & 1) != 0 ? null : str, (i2 & 2) != 0 ? 0 : i, (i2 & 4) != 0 ? null : bArr, (i2 & 8) != 0 ? false : z);
    }

    public final String getKey() {
        return this.key;
    }

    public final void setKey(String str) {
        this.key = str;
    }

    public final int getStatus() {
        return this.status;
    }

    public final void setStatus(int i) {
        this.status = i;
    }

    public final byte[] getData() {
        return this.data;
    }

    public final void setData(byte[] bArr) {
        this.data = bArr;
    }

    public final boolean getMustRevalidate() {
        return this.mustRevalidate;
    }

    public final void setMustRevalidate(boolean z) {
        this.mustRevalidate = z;
    }
}
