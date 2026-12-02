package com.lumiyaviewer.lumiya.utils;

import androidx.core.view.MotionEventCompat;
import com.google.common.base.Ascii;
import java.nio.ByteBuffer;
import java.util.Arrays;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.FloatCompanionObject;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: BitBuffer.kt */
/* JADX INFO: loaded from: classes18.dex */
@Metadata(d1 = {"\u00000\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0012\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0002\b\u0005\n\u0002\u0010\u0007\n\u0002\b\u0002\u0018\u0000 \u00132\u00020\u0001:\u0001\u0013B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u000e\u0010\u000f\u001a\u00020\u00062\u0006\u0010\u0010\u001a\u00020\u0006J\u0006\u0010\u0011\u001a\u00020\u0012R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u0016\u0010\u0007\u001a\n \t*\u0004\u0018\u00010\b0\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u0011\u0010\u000b\u001a\u00020\f8F¢\u0006\u0006\u001a\u0004\b\u000b\u0010\rR\u000e\u0010\u000e\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0014"}, d2 = {"Lcom/lumiyaviewer/lumiya/utils/BitBuffer;", "", "bytes", "", "([B)V", "bitPos", "", "buffer", "Ljava/nio/ByteBuffer;", "kotlin.jvm.PlatformType", "bytePos", "isEOF", "", "()Z", "output", "getBits", "count", "getFloat", "", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class BitBuffer {

    @Deprecated
    public static final int BITS_PER_BYTE = 8;
    private static final Companion Companion = new Companion(null);
    private int bitPos;
    private final ByteBuffer buffer;
    private int bytePos;
    private final byte[] output;

    public BitBuffer(byte[] bytes) {
        Intrinsics.checkNotNullParameter(bytes, "bytes");
        this.buffer = ByteBuffer.wrap(bytes);
        this.output = new byte[4];
    }

    public final int getBits(int count) {
        Arrays.fill(this.output, (byte) 0);
        int outputBitPos = 0;
        int outputBytePos = 0;
        int bitsRemaining = count;
        while (bitsRemaining > 0) {
            int remainingAfterByte = bitsRemaining > 8 ? bitsRemaining - 8 : 0;
            int bitsRemaining2 = Math.min(bitsRemaining, 8);
            while (bitsRemaining2 > 0) {
                this.output[outputBytePos] = (byte) (this.output[outputBytePos] << 1);
                if ((this.buffer.get(this.bytePos) & (128 >> this.bitPos)) != 0) {
                    this.output[outputBytePos] = (byte) (this.output[outputBytePos] | 1);
                }
                this.bitPos++;
                bitsRemaining2--;
                outputBitPos++;
                if (this.bitPos >= 8) {
                    this.bitPos = 0;
                    this.bytePos++;
                }
                if (outputBitPos >= 8) {
                    outputBytePos++;
                    outputBitPos = 0;
                }
            }
            bitsRemaining = remainingAfterByte;
        }
        return (this.output[0] & 255) | ((this.output[1] << 8) & MotionEventCompat.ACTION_POINTER_INDEX_MASK) | ((this.output[2] << 16) & 16711680) | (this.output[3] << Ascii.CAN);
    }

    public final float getFloat() {
        FloatCompanionObject floatCompanionObject = FloatCompanionObject.INSTANCE;
        return Float.intBitsToFloat(getBits(32));
    }

    public final boolean isEOF() {
        return this.bytePos >= this.buffer.limit();
    }

    /* JADX INFO: compiled from: BitBuffer.kt */
    @Metadata(d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\b\u0082\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000¨\u0006\u0005"}, d2 = {"Lcom/lumiyaviewer/lumiya/utils/BitBuffer$Companion;", "", "()V", "BITS_PER_BYTE", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }
    }
}
