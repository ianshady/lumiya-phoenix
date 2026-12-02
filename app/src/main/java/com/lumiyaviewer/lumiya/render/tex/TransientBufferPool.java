package com.lumiyaviewer.lumiya.render.tex;

import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.Supplier;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: TransientBufferPool.kt */
/* JADX INFO: loaded from: classes16.dex */
@Metadata(d1 = {"\u00000\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0010\u0012\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0002\b\b\bÆ\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0006\u0010\u000e\u001a\u00020\u000fJ\u0006\u0010\u0010\u001a\u00020\bJ\u0006\u0010\u0011\u001a\u00020\bJ\u0006\u0010\u0012\u001a\u00020\bJ\u0006\u0010\u0013\u001a\u00020\bJ\u000e\u0010\u0014\u001a\u00020\u000f2\u0006\u0010\u0015\u001a\u00020\bJ\u000e\u0010\u0016\u001a\u00020\u000f2\u0006\u0010\u0015\u001a\u00020\bR\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u0014\u0010\u0006\u001a\b\u0012\u0004\u0012\u00020\b0\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\t\u001a\b\u0012\u0004\u0012\u00020\b0\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R2\u0010\n\u001a&\u0012\f\u0012\n \f*\u0004\u0018\u00010\b0\b \f*\u0012\u0012\f\u0012\n \f*\u0004\u0018\u00010\b0\b\u0018\u00010\u000b0\u000bX\u0082\u0004¢\u0006\u0002\n\u0000R2\u0010\r\u001a&\u0012\f\u0012\n \f*\u0004\u0018\u00010\b0\b \f*\u0012\u0012\f\u0012\n \f*\u0004\u0018\u00010\b0\b\u0018\u00010\u000b0\u000bX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0017"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/tex/TransientBufferPool;", "", "()V", "DEFAULT_6X6_TEXEL_BUFFER_SIZE", "", "DEFAULT_BLOCK_TEXEL_BUFFER_SIZE", "pool4x4", "Ljava/util/concurrent/ConcurrentLinkedQueue;", "", "pool6x6", "threadLocalBuffer4x4", "Ljava/lang/ThreadLocal;", "kotlin.jvm.PlatformType", "threadLocalBuffer6x6", "clearPools", "", "getThreadLocal4x4TexelBuffer", "getThreadLocal6x6TexelBuffer", "obtain4x4TexelBuffer", "obtain6x6TexelBuffer", "release4x4TexelBuffer", "buffer", "release6x6TexelBuffer", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class TransientBufferPool {
    private static final int DEFAULT_6X6_TEXEL_BUFFER_SIZE = 144;
    private static final int DEFAULT_BLOCK_TEXEL_BUFFER_SIZE = 64;
    public static final TransientBufferPool INSTANCE = new TransientBufferPool();
    private static final ConcurrentLinkedQueue<byte[]> pool4x4 = new ConcurrentLinkedQueue<>();
    private static final ConcurrentLinkedQueue<byte[]> pool6x6 = new ConcurrentLinkedQueue<>();
    private static final ThreadLocal<byte[]> threadLocalBuffer4x4 = ThreadLocal.withInitial(new Supplier() { // from class: com.lumiyaviewer.lumiya.render.tex.TransientBufferPool$$ExternalSyntheticLambda0
        @Override // java.util.function.Supplier
        public final Object get() {
            return TransientBufferPool.threadLocalBuffer4x4$lambda$0();
        }
    });
    private static final ThreadLocal<byte[]> threadLocalBuffer6x6 = ThreadLocal.withInitial(new Supplier() { // from class: com.lumiyaviewer.lumiya.render.tex.TransientBufferPool$$ExternalSyntheticLambda1
        @Override // java.util.function.Supplier
        public final Object get() {
            return TransientBufferPool.threadLocalBuffer6x6$lambda$1();
        }
    });

    private TransientBufferPool() {
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final byte[] threadLocalBuffer4x4$lambda$0() {
        return new byte[64];
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final byte[] threadLocalBuffer6x6$lambda$1() {
        return new byte[DEFAULT_6X6_TEXEL_BUFFER_SIZE];
    }

    public final byte[] obtain4x4TexelBuffer() {
        byte[] bArrPoll = pool4x4.poll();
        return bArrPoll == null ? new byte[64] : bArrPoll;
    }

    public final void release4x4TexelBuffer(byte[] buffer) {
        Intrinsics.checkNotNullParameter(buffer, "buffer");
        if (buffer.length == 64 && pool4x4.size() < 256) {
            pool4x4.offer(buffer);
        }
    }

    public final byte[] obtain6x6TexelBuffer() {
        byte[] bArrPoll = pool6x6.poll();
        return bArrPoll == null ? new byte[DEFAULT_6X6_TEXEL_BUFFER_SIZE] : bArrPoll;
    }

    public final void release6x6TexelBuffer(byte[] buffer) {
        Intrinsics.checkNotNullParameter(buffer, "buffer");
        if (buffer.length == DEFAULT_6X6_TEXEL_BUFFER_SIZE && pool6x6.size() < 256) {
            pool6x6.offer(buffer);
        }
    }

    public final byte[] getThreadLocal4x4TexelBuffer() {
        byte[] bArr = threadLocalBuffer4x4.get();
        Intrinsics.checkNotNullExpressionValue(bArr, "get(...)");
        return bArr;
    }

    public final byte[] getThreadLocal6x6TexelBuffer() {
        byte[] bArr = threadLocalBuffer6x6.get();
        Intrinsics.checkNotNullExpressionValue(bArr, "get(...)");
        return bArr;
    }

    public final void clearPools() {
        pool4x4.clear();
        pool6x6.clear();
    }
}
