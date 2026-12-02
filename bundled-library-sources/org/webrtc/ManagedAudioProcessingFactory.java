package org.webrtc;

/* JADX INFO: loaded from: classes22.dex */
public interface ManagedAudioProcessingFactory extends AudioProcessingFactory {
    void destroyNative();

    boolean isEnabled();

    void setEnabled(boolean z);
}
