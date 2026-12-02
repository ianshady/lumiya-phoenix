package com.lumiyaviewer.lumiya.dao;

import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;

/* JADX INFO: compiled from: MuteListCachedData.kt */
/* JADX INFO: loaded from: classes18.dex */
@Metadata(d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\t\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0012\n\u0002\b\u000f\u0018\u00002\u00020\u0001B)\b\u0007\u0012\n\b\u0002\u0010\u0002\u001a\u0004\u0018\u00010\u0003\u0012\b\b\u0002\u0010\u0004\u001a\u00020\u0005\u0012\n\b\u0002\u0010\u0006\u001a\u0004\u0018\u00010\u0007¢\u0006\u0002\u0010\bR\u001e\u0010\u0004\u001a\u00020\u00058\u0007@\u0007X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\t\u0010\n\"\u0004\b\u000b\u0010\fR\u001c\u0010\u0006\u001a\u0004\u0018\u00010\u0007X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\r\u0010\u000e\"\u0004\b\u000f\u0010\u0010R\u001e\u0010\u0002\u001a\u0004\u0018\u00010\u0003X\u0086\u000e¢\u0006\u0010\n\u0002\u0010\u0015\u001a\u0004\b\u0011\u0010\u0012\"\u0004\b\u0013\u0010\u0014¨\u0006\u0016"}, d2 = {"Lcom/lumiyaviewer/lumiya/dao/MuteListCachedData;", "", "id", "", "crc", "", "data", "", "(Ljava/lang/Long;I[B)V", "getCRC", "()I", "setCRC", "(I)V", "getData", "()[B", "setData", "([B)V", "getId", "()Ljava/lang/Long;", "setId", "(Ljava/lang/Long;)V", "Ljava/lang/Long;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class MuteListCachedData {
    private int crc;
    private byte[] data;
    private Long id;

    public MuteListCachedData() {
        this(null, 0, null, 7, null);
    }

    public MuteListCachedData(Long l) {
        this(l, 0, null, 6, null);
    }

    public MuteListCachedData(Long l, int i) {
        this(l, i, null, 4, null);
    }

    public MuteListCachedData(Long id, int crc, byte[] data) {
        this.id = id;
        this.crc = crc;
        this.data = data;
    }

    public /* synthetic */ MuteListCachedData(Long l, int i, byte[] bArr, int i2, DefaultConstructorMarker defaultConstructorMarker) {
        this((i2 & 1) != 0 ? null : l, (i2 & 2) != 0 ? 0 : i, (i2 & 4) != 0 ? null : bArr);
    }

    public final Long getId() {
        return this.id;
    }

    public final void setId(Long l) {
        this.id = l;
    }

    /* JADX INFO: renamed from: getCRC, reason: from getter */
    public final int getCrc() {
        return this.crc;
    }

    public final void setCRC(int i) {
        this.crc = i;
    }

    public final byte[] getData() {
        return this.data;
    }

    public final void setData(byte[] bArr) {
        this.data = bArr;
    }
}
