package com.lumiyaviewer.lumiya.dao;

import kotlin.Metadata;

/* JADX INFO: compiled from: CachedResponse.kt */
/* JADX INFO: loaded from: classes18.dex */
@Metadata(d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\u0012\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0006\n\u0002\u0010\u0002\n\u0002\b\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0016¢\u0006\u0002\u0010\u0002B\u0011\b\u0016\u0012\b\u0010\u0003\u001a\u0004\u0018\u00010\u0004¢\u0006\u0002\u0010\u0005B#\b\u0016\u0012\b\u0010\u0003\u001a\u0004\u0018\u00010\u0004\u0012\b\u0010\u0006\u001a\u0004\u0018\u00010\u0007\u0012\u0006\u0010\b\u001a\u00020\t¢\u0006\u0002\u0010\nJ\b\u0010\f\u001a\u0004\u0018\u00010\u0007J\b\u0010\r\u001a\u0004\u0018\u00010\u0004J\u0006\u0010\u000e\u001a\u00020\tJ\u0010\u0010\u000f\u001a\u00020\u00102\b\u0010\u0006\u001a\u0004\u0018\u00010\u0007J\u0010\u0010\u0011\u001a\u00020\u00102\b\u0010\u0003\u001a\u0004\u0018\u00010\u0004J\u000e\u0010\u0012\u001a\u00020\u00102\u0006\u0010\b\u001a\u00020\tR\u0010\u0010\u000b\u001a\u0004\u0018\u00010\u0007X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0003\u001a\u0004\u0018\u00010\u0004X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\tX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u0013"}, d2 = {"Lcom/lumiyaviewer/lumiya/dao/CachedResponse;", "", "()V", "key", "", "(Ljava/lang/String;)V", "bytes", "", "mustRevalidate", "", "(Ljava/lang/String;[BZ)V", "data", "getData", "getKey", "getMustRevalidate", "setData", "", "setKey", "setMustRevalidate", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class CachedResponse {
    private byte[] data;
    private String key;
    private boolean mustRevalidate;

    public CachedResponse() {
    }

    public CachedResponse(String key) {
        this.key = key;
    }

    public CachedResponse(String key, byte[] bytes, boolean mustRevalidate) {
        this.key = key;
        this.data = bytes;
        this.mustRevalidate = mustRevalidate;
    }

    public final byte[] getData() {
        return this.data;
    }

    public final String getKey() {
        return this.key;
    }

    public final boolean getMustRevalidate() {
        return this.mustRevalidate;
    }

    public final void setData(byte[] bytes) {
        this.data = bytes;
    }

    public final void setKey(String key) {
        this.key = key;
    }

    public final void setMustRevalidate(boolean mustRevalidate) {
        this.mustRevalidate = mustRevalidate;
    }
}
