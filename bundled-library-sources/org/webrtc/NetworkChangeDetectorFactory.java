package org.webrtc;

import android.content.Context;

/* JADX INFO: loaded from: classes22.dex */
public interface NetworkChangeDetectorFactory {
    NetworkChangeDetector create(NetworkChangeDetector.Observer observer, Context context);
}
