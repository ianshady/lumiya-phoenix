package org.webrtc;

/* JADX INFO: loaded from: classes22.dex */
public interface VideoEncoderFactory {
    VideoEncoder createEncoder(VideoCodecInfo videoCodecInfo);

    VideoCodecInfo[] getSupportedCodecs();

    public interface VideoEncoderSelector {
        VideoCodecInfo onAvailableBitrate(int i);

        void onCurrentEncoder(VideoCodecInfo videoCodecInfo);

        VideoCodecInfo onEncoderBroken();

        default VideoCodecInfo onResolutionChange(int widht, int height) {
            return null;
        }
    }

    default VideoCodecInfo[] getImplementations() {
        return getSupportedCodecs();
    }

    default VideoEncoderSelector getEncoderSelector() {
        return null;
    }
}
