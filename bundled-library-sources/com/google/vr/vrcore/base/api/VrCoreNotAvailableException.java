package com.google.vr.vrcore.base.api;

/* JADX INFO: loaded from: classes19.dex */
public final class VrCoreNotAvailableException extends Exception {
    public final int errorCode;

    public VrCoreNotAvailableException(int errorCode) {
        super(VrCoreUtils.getConnectionResultString(errorCode));
        this.errorCode = errorCode;
    }
}
