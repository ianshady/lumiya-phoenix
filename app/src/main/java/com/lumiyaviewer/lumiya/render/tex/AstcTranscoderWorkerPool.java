package com.lumiyaviewer.lumiya.render.tex;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadPoolExecutor;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;

/* JADX INFO: compiled from: AstcTranscoderWorkerPool.kt */
/* JADX INFO: loaded from: classes16.dex */
@Metadata(d1 = {"\u0000D\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0012\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\bÆ\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0006\u0010\t\u001a\u00020\nJF\u0010\u000b\u001a\u0006\u0012\u0002\b\u00030\f2\u0006\u0010\r\u001a\u00020\u000e2\u0006\u0010\u000f\u001a\u00020\u00062\u0006\u0010\u0010\u001a\u00020\u00062\u0006\u0010\u0011\u001a\u00020\u00122\u0006\u0010\u0013\u001a\u00020\u00142\u0012\u0010\u0015\u001a\u000e\u0012\u0004\u0012\u00020\u000e\u0012\u0004\u0012\u00020\n0\u0016R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0017"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/tex/AstcTranscoderWorkerPool;", "", "()V", "executor", "Ljava/util/concurrent/ThreadPoolExecutor;", "threadCount", "", "transcoder", "Lcom/lumiyaviewer/lumiya/render/tex/AstcTranscoder;", "shutdown", "", "submitTranscodeTask", "Ljava/util/concurrent/Future;", "srcBytes", "", "width", "height", "srcFormat", "Lcom/lumiyaviewer/lumiya/render/tex/AstcTranscoder$SourceFormat;", "targetFormat", "Lcom/lumiyaviewer/lumiya/render/tex/AstcTranscoder$TargetAstcFormat;", "callback", "Lkotlin/Function1;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class AstcTranscoderWorkerPool {
    private static final ThreadPoolExecutor executor;
    private static final AstcTranscoder transcoder;
    public static final AstcTranscoderWorkerPool INSTANCE = new AstcTranscoderWorkerPool();
    private static final int threadCount = RangesKt.coerceIn(Runtime.getRuntime().availableProcessors(), 2, 8);

    private AstcTranscoderWorkerPool() {
    }

    static {
        ExecutorService executorServiceNewFixedThreadPool = Executors.newFixedThreadPool(threadCount);
        Intrinsics.checkNotNull(executorServiceNewFixedThreadPool, "null cannot be cast to non-null type java.util.concurrent.ThreadPoolExecutor");
        executor = (ThreadPoolExecutor) executorServiceNewFixedThreadPool;
        transcoder = new AstcTranscoder();
    }

    public final Future<?> submitTranscodeTask(final byte[] srcBytes, final int width, final int height, final AstcTranscoder.SourceFormat srcFormat, final AstcTranscoder.TargetAstcFormat targetFormat, final Function1<? super byte[], Unit> callback) {
        Intrinsics.checkNotNullParameter(srcBytes, "srcBytes");
        Intrinsics.checkNotNullParameter(srcFormat, "srcFormat");
        Intrinsics.checkNotNullParameter(targetFormat, "targetFormat");
        Intrinsics.checkNotNullParameter(callback, "callback");
        Future<?> futureSubmit = executor.submit(new Runnable() { // from class: com.lumiyaviewer.lumiya.render.tex.AstcTranscoderWorkerPool$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                AstcTranscoderWorkerPool.submitTranscodeTask$lambda$0(srcBytes, width, height, srcFormat, targetFormat, callback);
            }
        });
        Intrinsics.checkNotNullExpressionValue(futureSubmit, "submit(...)");
        return futureSubmit;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void submitTranscodeTask$lambda$0(byte[] srcBytes, int $width, int $height, AstcTranscoder.SourceFormat srcFormat, AstcTranscoder.TargetAstcFormat targetFormat, Function1 callback) {
        Intrinsics.checkNotNullParameter(srcBytes, "$srcBytes");
        Intrinsics.checkNotNullParameter(srcFormat, "$srcFormat");
        Intrinsics.checkNotNullParameter(targetFormat, "$targetFormat");
        Intrinsics.checkNotNullParameter(callback, "$callback");
        byte[] astcResult = transcoder.transcodeTexture(srcBytes, $width, $height, srcFormat, targetFormat);
        callback.invoke(astcResult);
    }

    public final void shutdown() {
        executor.shutdown();
    }
}
