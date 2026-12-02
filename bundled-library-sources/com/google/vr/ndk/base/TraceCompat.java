package com.google.vr.ndk.base;

import android.os.Trace;

/* JADX INFO: loaded from: classes7.dex */
class TraceCompat {
    TraceCompat() {
    }

    static void beginSection(String str) {
        Trace.beginSection(str);
    }

    static void endSection() {
        Trace.endSection();
    }
}
