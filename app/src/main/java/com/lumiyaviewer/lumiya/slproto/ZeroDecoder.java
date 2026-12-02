package com.lumiyaviewer.lumiya.slproto;

import com.lumiyaviewer.rawbuffers.DirectByteBuffer;
import java.nio.ByteBuffer;
import java.util.Arrays;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ZeroDecoder.kt */
/* JADX INFO: loaded from: classes20.dex */
@Metadata(d1 = {"\u0000\"\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0012\n\u0002\b\u0004\bÆ\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0018\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\u0006H\u0007J.\u0010\b\u001a\u00020\t2\u0006\u0010\u0007\u001a\u00020\t2\b\b\u0002\u0010\n\u001a\u00020\u00042\b\b\u0002\u0010\u000b\u001a\u00020\u00042\b\b\u0002\u0010\f\u001a\u00020\u0004H\u0007¨\u0006\r"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/ZeroDecoder;", "", "()V", "decode", "", "dest", "Ljava/nio/ByteBuffer;", "src", "decodeByteArray", "", "srcOffset", "length", "maxDestSize", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class ZeroDecoder {
    public static final ZeroDecoder INSTANCE = new ZeroDecoder();

    private ZeroDecoder() {
    }

    @JvmStatic
    public static final int decode(ByteBuffer dest, ByteBuffer src) {
        Intrinsics.checkNotNullParameter(dest, "dest");
        Intrinsics.checkNotNullParameter(src, "src");
        int destWritten = DirectByteBuffer.zeroDecode(dest.array(), dest.position() + dest.arrayOffset(), dest.capacity() - dest.position(), src.array(), src.position() + src.arrayOffset(), src.remaining());
        dest.position(dest.position() + destWritten);
        return destWritten;
    }

    public static /* synthetic */ byte[] decodeByteArray$default(byte[] bArr, int i, int i2, int i3, int i4, Object obj) {
        if ((i4 & 2) != 0) {
            i = 0;
        }
        if ((i4 & 4) != 0) {
            i2 = bArr.length - i;
        }
        if ((i4 & 8) != 0) {
            i3 = 65536;
        }
        return decodeByteArray(bArr, i, i2, i3);
    }

    @JvmStatic
    public static final byte[] decodeByteArray(byte[] src, int srcOffset, int length, int maxDestSize) {
        Intrinsics.checkNotNullParameter(src, "src");
        byte[] dest = new byte[maxDestSize];
        int written = DirectByteBuffer.zeroDecode(dest, 0, maxDestSize, src, srcOffset, length);
        byte[] bArrCopyOf = Arrays.copyOf(dest, written);
        Intrinsics.checkNotNullExpressionValue(bArrCopyOf, "copyOf(...)");
        return bArrCopyOf;
    }
}
