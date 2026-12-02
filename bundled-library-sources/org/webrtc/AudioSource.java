package org.webrtc;

/* JADX INFO: loaded from: classes22.dex */
public class AudioSource extends MediaSource {
    public AudioSource(long nativeSource) {
        super(nativeSource);
    }

    long getNativeAudioSource() {
        return getNativeMediaSource();
    }
}
