package org.webrtc;

import java.util.List;

/* JADX INFO: loaded from: classes22.dex */
public class SoftwareVideoDecoderFactory implements VideoDecoderFactory {
    private static final String TAG = "SoftwareVideoDecoderFactory";
    private final long nativeFactory = nativeCreateFactory();

    private static native long nativeCreateDecoder(long j, VideoCodecInfo videoCodecInfo);

    private static native long nativeCreateFactory();

    private static native List<VideoCodecInfo> nativeGetSupportedCodecs(long j);

    @Override // org.webrtc.VideoDecoderFactory
    public VideoDecoder createDecoder(VideoCodecInfo info) {
        final long nativeDecoder = nativeCreateDecoder(this.nativeFactory, info);
        if (nativeDecoder == 0) {
            Logging.w(TAG, "Trying to create decoder for unsupported format. " + info);
            return null;
        }
        return new WrappedNativeVideoDecoder() { // from class: org.webrtc.SoftwareVideoDecoderFactory.1
            @Override // org.webrtc.WrappedNativeVideoDecoder, org.webrtc.VideoDecoder
            public long createNativeVideoDecoder() {
                return nativeDecoder;
            }
        };
    }

    @Override // org.webrtc.VideoDecoderFactory
    public VideoCodecInfo[] getSupportedCodecs() {
        return (VideoCodecInfo[]) nativeGetSupportedCodecs(this.nativeFactory).toArray(new VideoCodecInfo[0]);
    }
}
