package org.webrtc;

import androidx.constraintlayout.core.motion.utils.TypedValues;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Reflection;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: SimulcastAlignedVideoEncoderFactory.kt */
/* JADX INFO: loaded from: classes22.dex */
@Metadata(d1 = {"\u0000:\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0011\n\u0002\b\u0004\u0018\u00002\u00020\u0001:\u0002\u0016\u0017B-\u0012\b\u0010\u0002\u001a\u0004\u0018\u00010\u0003\u0012\b\b\u0002\u0010\u0004\u001a\u00020\u0005\u0012\b\b\u0002\u0010\u0006\u001a\u00020\u0005\u0012\u0006\u0010\u0007\u001a\u00020\b¢\u0006\u0004\b\t\u0010\nJ\u0014\u0010\u000f\u001a\u0004\u0018\u00010\u00102\b\u0010\u0011\u001a\u0004\u0018\u00010\u0012H\u0016J\u0013\u0010\u0013\u001a\b\u0012\u0004\u0012\u00020\u00120\u0014H\u0016¢\u0006\u0002\u0010\u0015R\u000e\u0010\u000b\u001a\u00020\u0001X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\f\u001a\u0004\u0018\u00010\u0001X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u000eX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0018"}, d2 = {"Lorg/webrtc/SimulcastAlignedVideoEncoderFactory;", "Lorg/webrtc/VideoEncoderFactory;", "sharedContext", "Lorg/webrtc/EglBase$Context;", "enableIntelVp8Encoder", "", "enableH264HighProfile", "resolutionAdjustment", "Lorg/webrtc/ResolutionAdjustment;", "<init>", "(Lorg/webrtc/EglBase$Context;ZZLorg/webrtc/ResolutionAdjustment;)V", "primary", "fallback", "nativeFactory", "Lorg/webrtc/SimulcastVideoEncoderFactory;", "createEncoder", "Lorg/webrtc/VideoEncoder;", "info", "Lorg/webrtc/VideoCodecInfo;", "getSupportedCodecs", "", "()[Lorg/webrtc/VideoCodecInfo;", "StreamEncoderWrapper", "StreamEncoderWrapperFactory", "stream-webrtc-android_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
public final class SimulcastAlignedVideoEncoderFactory implements VideoEncoderFactory {
    private final VideoEncoderFactory fallback;
    private final SimulcastVideoEncoderFactory nativeFactory;
    private final VideoEncoderFactory primary;

    public SimulcastAlignedVideoEncoderFactory(EglBase.Context sharedContext, boolean enableIntelVp8Encoder, boolean enableH264HighProfile, ResolutionAdjustment resolutionAdjustment) {
        VideoEncoderFactory encoderFactory;
        Intrinsics.checkNotNullParameter(resolutionAdjustment, "resolutionAdjustment");
        HardwareVideoEncoderFactory hardwareVideoEncoderFactory = new HardwareVideoEncoderFactory(sharedContext, enableIntelVp8Encoder, enableH264HighProfile);
        if (resolutionAdjustment == ResolutionAdjustment.NONE) {
            encoderFactory = hardwareVideoEncoderFactory;
        } else {
            encoderFactory = new HardwareVideoEncoderWrapperFactory(hardwareVideoEncoderFactory, resolutionAdjustment.getValue());
        }
        this.primary = new StreamEncoderWrapperFactory(encoderFactory);
        this.fallback = new SoftwareVideoEncoderFactory();
        this.nativeFactory = new SimulcastVideoEncoderFactory(this.primary, this.fallback);
    }

    public /* synthetic */ SimulcastAlignedVideoEncoderFactory(EglBase.Context context, boolean z, boolean z2, ResolutionAdjustment resolutionAdjustment, int i, DefaultConstructorMarker defaultConstructorMarker) {
        this(context, (i & 2) != 0 ? true : z, (i & 4) != 0 ? false : z2, resolutionAdjustment);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: compiled from: SimulcastAlignedVideoEncoderFactory.kt */
    @Metadata(d1 = {"\u0000P\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\b\u0002\u0018\u0000 \u001d2\u00020\u0001:\u0001\u001dB\u000f\u0012\u0006\u0010\u0002\u001a\u00020\u0001¢\u0006\u0004\b\u0003\u0010\u0004J\u001a\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\b2\b\u0010\f\u001a\u0004\u0018\u00010\rH\u0016J\b\u0010\u000e\u001a\u00020\nH\u0016J\u001a\u0010\u000f\u001a\u00020\n2\u0006\u0010\u0010\u001a\u00020\u00112\b\u0010\u0012\u001a\u0004\u0018\u00010\u0013H\u0016J\u001a\u0010\u0014\u001a\u00020\n2\b\u0010\u0015\u001a\u0004\u0018\u00010\u00162\u0006\u0010\u0017\u001a\u00020\u0018H\u0016J\b\u0010\u0019\u001a\u00020\u001aH\u0016J\b\u0010\u001b\u001a\u00020\u001cH\u0016R\u000e\u0010\u0002\u001a\u00020\u0001X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0007\u001a\u0004\u0018\u00010\bX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u001e"}, d2 = {"Lorg/webrtc/SimulcastAlignedVideoEncoderFactory$StreamEncoderWrapper;", "Lorg/webrtc/VideoEncoder;", "encoder", "<init>", "(Lorg/webrtc/VideoEncoder;)V", "executor", "Ljava/util/concurrent/ExecutorService;", "streamSettings", "Lorg/webrtc/VideoEncoder$Settings;", "initEncode", "Lorg/webrtc/VideoCodecStatus;", "settings", "callback", "Lorg/webrtc/VideoEncoder$Callback;", "release", "encode", TypedValues.AttributesType.S_FRAME, "Lorg/webrtc/VideoFrame;", "encodeInfo", "Lorg/webrtc/VideoEncoder$EncodeInfo;", "setRateAllocation", "allocation", "Lorg/webrtc/VideoEncoder$BitrateAllocation;", "frameRate", "", "getScalingSettings", "Lorg/webrtc/VideoEncoder$ScalingSettings;", "getImplementationName", "", "Companion", "stream-webrtc-android_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
    static final class StreamEncoderWrapper implements VideoEncoder {

        /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
        public static final Companion INSTANCE = new Companion(null);
        private static final String TAG = Reflection.getOrCreateKotlinClass(StreamEncoderWrapper.class).getSimpleName();
        private final VideoEncoder encoder;
        private final ExecutorService executor;
        private VideoEncoder.Settings streamSettings;

        public StreamEncoderWrapper(VideoEncoder encoder) {
            Intrinsics.checkNotNullParameter(encoder, "encoder");
            this.encoder = encoder;
            ExecutorService executorServiceNewSingleThreadExecutor = Executors.newSingleThreadExecutor();
            Intrinsics.checkNotNullExpressionValue(executorServiceNewSingleThreadExecutor, "newSingleThreadExecutor(...)");
            this.executor = executorServiceNewSingleThreadExecutor;
        }

        /* JADX INFO: compiled from: SimulcastAlignedVideoEncoderFactory.kt */
        @Metadata(d1 = {"\u0000\u0014\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0002\b\u0003\b\u0086\u0003\u0018\u00002\u00020\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003R\u0013\u0010\u0004\u001a\u0004\u0018\u00010\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u0006\u0010\u0007¨\u0006\b"}, d2 = {"Lorg/webrtc/SimulcastAlignedVideoEncoderFactory$StreamEncoderWrapper$Companion;", "", "<init>", "()V", "TAG", "", "getTAG", "()Ljava/lang/String;", "stream-webrtc-android_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
        public static final class Companion {
            public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
                this();
            }

            private Companion() {
            }

            public final String getTAG() {
                return StreamEncoderWrapper.TAG;
            }
        }

        @Override // org.webrtc.VideoEncoder
        public VideoCodecStatus initEncode(final VideoEncoder.Settings settings, final VideoEncoder.Callback callback) {
            Intrinsics.checkNotNullParameter(settings, "settings");
            this.streamSettings = settings;
            Future future = this.executor.submit(new Callable() { // from class: org.webrtc.SimulcastAlignedVideoEncoderFactory$StreamEncoderWrapper$$ExternalSyntheticLambda2
                @Override // java.util.concurrent.Callable
                public final Object call() {
                    return SimulcastAlignedVideoEncoderFactory.StreamEncoderWrapper.initEncode$lambda$0(StreamEncoderWrapper.this, settings, callback);
                }
            });
            Object obj;
            try {
                obj = future.get();
            } catch (ExecutionException | InterruptedException e) {
                throw new RuntimeException(e);
            }
            Intrinsics.checkNotNullExpressionValue(obj, "get(...)");
            return (VideoCodecStatus) obj;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final VideoCodecStatus initEncode$lambda$0(StreamEncoderWrapper this$0, VideoEncoder.Settings $settings, VideoEncoder.Callback $callback) {
            Logging.v(TAG, StringsKt.trimMargin("initEncode() thread=" + Thread.currentThread().getName() + " [" + Thread.currentThread().getId() + "]\n                        |  encoder=" + this$0.encoder.getImplementationName() + "\n                        |  streamSettings:\n                        |    numberOfCores=" + $settings.numberOfCores + "\n                        |    width=" + $settings.width + "\n                        |    height=" + $settings.height + "\n                        |    startBitrate=" + $settings.startBitrate + "\n                        |    maxFramerate=" + $settings.maxFramerate + "\n                        |    automaticResizeOn=" + $settings.automaticResizeOn + "\n                        |    numberOfSimulcastStreams=" + $settings.numberOfSimulcastStreams + "\n                        |    lossNotification=" + $settings.capabilities.lossNotification + "\n            ", "|"));
            return this$0.encoder.initEncode($settings, $callback);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final VideoCodecStatus release$lambda$1(StreamEncoderWrapper this$0) {
            return this$0.encoder.release();
        }

        @Override // org.webrtc.VideoEncoder
        public VideoCodecStatus release() {
            Future future = this.executor.submit(new Callable() { // from class: org.webrtc.SimulcastAlignedVideoEncoderFactory$StreamEncoderWrapper$$ExternalSyntheticLambda5
                @Override // java.util.concurrent.Callable
                public final Object call() {
                    return SimulcastAlignedVideoEncoderFactory.StreamEncoderWrapper.release$lambda$1(StreamEncoderWrapper.this);
                }
            });
            Object obj;
            try {
                obj = future.get();
            } catch (ExecutionException | InterruptedException e) {
                throw new RuntimeException(e);
            }
            Intrinsics.checkNotNullExpressionValue(obj, "get(...)");
            return (VideoCodecStatus) obj;
        }

        @Override // org.webrtc.VideoEncoder
        public VideoCodecStatus encode(final VideoFrame frame, final VideoEncoder.EncodeInfo encodeInfo) {
            Intrinsics.checkNotNullParameter(frame, "frame");
            Future future = this.executor.submit(new Callable() { // from class: org.webrtc.SimulcastAlignedVideoEncoderFactory$StreamEncoderWrapper$$ExternalSyntheticLambda4
                @Override // java.util.concurrent.Callable
                public final Object call() {
                    return SimulcastAlignedVideoEncoderFactory.StreamEncoderWrapper.encode$lambda$4(StreamEncoderWrapper.this, frame, encodeInfo);
                }
            });
            Object obj;
            try {
                obj = future.get();
            } catch (ExecutionException | InterruptedException e) {
                throw new RuntimeException(e);
            }
            Intrinsics.checkNotNullExpressionValue(obj, "get(...)");
            return (VideoCodecStatus) obj;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final VideoCodecStatus encode$lambda$4(StreamEncoderWrapper this$0, VideoFrame $frame, VideoEncoder.EncodeInfo $encodeInfo) {
            VideoCodecStatus videoCodecStatusEncode;
            VideoEncoder.Settings it = this$0.streamSettings;
            if (it != null) {
                if ($frame.getBuffer().getWidth() == it.width) {
                    videoCodecStatusEncode = this$0.encoder.encode($frame, $encodeInfo);
                } else {
                    int originalWidth = $frame.getBuffer().getWidth();
                    int originalHeight = $frame.getBuffer().getHeight();
                    VideoFrame.Buffer scaledBuffer = $frame.getBuffer().cropAndScale(0, 0, originalWidth, originalHeight, it.width, it.height);
                    VideoFrame scaledFrame = new VideoFrame(scaledBuffer, $frame.getRotation(), $frame.getTimestampNs());
                    VideoCodecStatus result = this$0.encoder.encode(scaledFrame, $encodeInfo);
                    scaledBuffer.release();
                    videoCodecStatusEncode = result;
                }
                if (videoCodecStatusEncode != null) {
                    return videoCodecStatusEncode;
                }
            }
            return VideoCodecStatus.ERROR;
        }

        @Override // org.webrtc.VideoEncoder
        public VideoCodecStatus setRateAllocation(final VideoEncoder.BitrateAllocation allocation, final int frameRate) {
            Future future = this.executor.submit(new Callable() { // from class: org.webrtc.SimulcastAlignedVideoEncoderFactory$StreamEncoderWrapper$$ExternalSyntheticLambda3
                @Override // java.util.concurrent.Callable
                public final Object call() {
                    return SimulcastAlignedVideoEncoderFactory.StreamEncoderWrapper.setRateAllocation$lambda$5(StreamEncoderWrapper.this, allocation, frameRate);
                }
            });
            Object obj;
            try {
                obj = future.get();
            } catch (ExecutionException | InterruptedException e) {
                throw new RuntimeException(e);
            }
            Intrinsics.checkNotNullExpressionValue(obj, "get(...)");
            return (VideoCodecStatus) obj;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final VideoCodecStatus setRateAllocation$lambda$5(StreamEncoderWrapper this$0, VideoEncoder.BitrateAllocation $allocation, int $frameRate) {
            return this$0.encoder.setRateAllocation($allocation, $frameRate);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final VideoEncoder.ScalingSettings getScalingSettings$lambda$6(StreamEncoderWrapper this$0) {
            return this$0.encoder.getScalingSettings();
        }

        @Override // org.webrtc.VideoEncoder
        public VideoEncoder.ScalingSettings getScalingSettings() {
            Future future = this.executor.submit(new Callable() { // from class: org.webrtc.SimulcastAlignedVideoEncoderFactory$StreamEncoderWrapper$$ExternalSyntheticLambda0
                @Override // java.util.concurrent.Callable
                public final Object call() {
                    return SimulcastAlignedVideoEncoderFactory.StreamEncoderWrapper.getScalingSettings$lambda$6(StreamEncoderWrapper.this);
                }
            });
            Object obj;
            try {
                obj = future.get();
            } catch (ExecutionException | InterruptedException e) {
                throw new RuntimeException(e);
            }
            Intrinsics.checkNotNullExpressionValue(obj, "get(...)");
            return (VideoEncoder.ScalingSettings) obj;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final String getImplementationName$lambda$7(StreamEncoderWrapper this$0) {
            return this$0.encoder.getImplementationName();
        }

        @Override // org.webrtc.VideoEncoder
        public String getImplementationName() {
            Future future = this.executor.submit(new Callable() { // from class: org.webrtc.SimulcastAlignedVideoEncoderFactory$StreamEncoderWrapper$$ExternalSyntheticLambda1
                @Override // java.util.concurrent.Callable
                public final Object call() {
                    return SimulcastAlignedVideoEncoderFactory.StreamEncoderWrapper.getImplementationName$lambda$7(StreamEncoderWrapper.this);
                }
            });
            Object obj;
            try {
                obj = future.get();
            } catch (ExecutionException | InterruptedException e) {
                throw new RuntimeException(e);
            }
            Intrinsics.checkNotNullExpressionValue(obj, "get(...)");
            return (String) obj;
        }
    }

    /* JADX INFO: compiled from: SimulcastAlignedVideoEncoderFactory.kt */
    @Metadata(d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0011\n\u0002\b\u0002\b\u0002\u0018\u00002\u00020\u0001B\u000f\u0012\u0006\u0010\u0002\u001a\u00020\u0001¢\u0006\u0004\b\u0003\u0010\u0004J\u0014\u0010\u0005\u001a\u0004\u0018\u00010\u00062\b\u0010\u0007\u001a\u0004\u0018\u00010\bH\u0016J\u0013\u0010\t\u001a\b\u0012\u0004\u0012\u00020\b0\nH\u0016¢\u0006\u0002\u0010\u000bR\u000e\u0010\u0002\u001a\u00020\u0001X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\f"}, d2 = {"Lorg/webrtc/SimulcastAlignedVideoEncoderFactory$StreamEncoderWrapperFactory;", "Lorg/webrtc/VideoEncoderFactory;", "factory", "<init>", "(Lorg/webrtc/VideoEncoderFactory;)V", "createEncoder", "Lorg/webrtc/VideoEncoder;", "videoCodecInfo", "Lorg/webrtc/VideoCodecInfo;", "getSupportedCodecs", "", "()[Lorg/webrtc/VideoCodecInfo;", "stream-webrtc-android_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
    private static final class StreamEncoderWrapperFactory implements VideoEncoderFactory {
        private final VideoEncoderFactory factory;

        public StreamEncoderWrapperFactory(VideoEncoderFactory factory) {
            Intrinsics.checkNotNullParameter(factory, "factory");
            this.factory = factory;
        }

        @Override // org.webrtc.VideoEncoderFactory
        public VideoEncoder createEncoder(VideoCodecInfo videoCodecInfo) {
            VideoEncoder encoder = this.factory.createEncoder(videoCodecInfo);
            if (encoder == null) {
                return null;
            }
            return new StreamEncoderWrapper(encoder);
        }

        @Override // org.webrtc.VideoEncoderFactory
        public VideoCodecInfo[] getSupportedCodecs() {
            VideoCodecInfo[] supportedCodecs = this.factory.getSupportedCodecs();
            Intrinsics.checkNotNullExpressionValue(supportedCodecs, "getSupportedCodecs(...)");
            return supportedCodecs;
        }
    }

    @Override // org.webrtc.VideoEncoderFactory
    public VideoEncoder createEncoder(VideoCodecInfo info) {
        return this.nativeFactory.createEncoder(info);
    }

    @Override // org.webrtc.VideoEncoderFactory
    public VideoCodecInfo[] getSupportedCodecs() {
        VideoCodecInfo[] supportedCodecs = this.nativeFactory.getSupportedCodecs();
        Intrinsics.checkNotNullExpressionValue(supportedCodecs, "getSupportedCodecs(...)");
        return supportedCodecs;
    }
}
