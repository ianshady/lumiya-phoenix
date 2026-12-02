package com.lumiyaviewer.lumiya.utils;

import com.google.common.base.Ascii;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import java.io.DataInput;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import kotlinx.coroutines.DebugKt;

/* JADX INFO: compiled from: LittleEndianDataInputStream.kt */
/* JADX INFO: loaded from: classes18.dex */
@Metadata(d1 = {"\u0000b\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0012\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0005\n\u0000\n\u0002\u0010\f\n\u0000\n\u0002\u0010\u0006\n\u0000\n\u0002\u0010\u0007\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\t\n\u0000\n\u0002\u0010\n\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0004\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\b\u0010\u0007\u001a\u00020\bH\u0016J\b\u0010\t\u001a\u00020\nH\u0016J\b\u0010\u000b\u001a\u00020\fH\u0016J\b\u0010\r\u001a\u00020\u000eH\u0016J\b\u0010\u000f\u001a\u00020\u0010H\u0016J\u0010\u0010\u0011\u001a\u00020\u00122\u0006\u0010\u0013\u001a\u00020\u0006H\u0016J \u0010\u0011\u001a\u00020\u00122\u0006\u0010\u0013\u001a\u00020\u00062\u0006\u0010\u0014\u001a\u00020\u00152\u0006\u0010\u0016\u001a\u00020\u0015H\u0016J\b\u0010\u0017\u001a\u00020\u0015H\u0016J\b\u0010\u0018\u001a\u00020\u0019H\u0016J\b\u0010\u001a\u001a\u00020\u001bH\u0016J\b\u0010\u001c\u001a\u00020\u001dH\u0016J\b\u0010\u001e\u001a\u00020\u0019H\u0016J\b\u0010\u001f\u001a\u00020\u0015H\u0016J\b\u0010 \u001a\u00020\u0015H\u0016J\u0006\u0010!\u001a\u00020\"J\u0006\u0010#\u001a\u00020\u0019J\u0010\u0010$\u001a\u00020\u00152\u0006\u0010%\u001a\u00020\u0015H\u0016R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006&"}, d2 = {"Lcom/lumiyaviewer/lumiya/utils/LittleEndianDataInputStream;", "Ljava/io/DataInput;", "inputStream", "Ljava/io/InputStream;", "(Ljava/io/InputStream;)V", "buf", "", "readBoolean", "", "readByte", "", "readChar", "", "readDouble", "", "readFloat", "", "readFully", "", "bytes", DebugKt.DEBUG_PROPERTY_VALUE_OFF, "", "len", "readInt", "readLine", "", "readLong", "", "readShort", "", "readUTF", "readUnsignedByte", "readUnsignedShort", "readVector3", "Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;", "readZeroTerminatedString", "skipBytes", "n", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class LittleEndianDataInputStream implements DataInput {
    private final byte[] buf;
    private final InputStream inputStream;

    public LittleEndianDataInputStream(InputStream inputStream) {
        Intrinsics.checkNotNullParameter(inputStream, "inputStream");
        this.inputStream = inputStream;
        this.buf = new byte[8];
    }

    @Override // java.io.DataInput
    public boolean readBoolean() throws IOException {
        int read = this.inputStream.read();
        if (read != -1) {
            return read != 0;
        }
        throw new EOFException("End of stream");
    }

    @Override // java.io.DataInput
    public byte readByte() throws IOException {
        int read = this.inputStream.read();
        if (read == -1) {
            throw new EOFException("End of stream");
        }
        return (byte) (read & 255);
    }

    @Override // java.io.DataInput
    public char readChar() throws IOException {
        int read = this.inputStream.read();
        if (read == -1) {
            throw new EOFException("End of stream");
        }
        return (char) (read & 255);
    }

    @Override // java.io.DataInput
    public double readDouble() throws IOException {
        return Double.longBitsToDouble(readLong());
    }

    @Override // java.io.DataInput
    public float readFloat() throws IOException {
        return Float.intBitsToFloat(readInt());
    }

    @Override // java.io.DataInput
    public void readFully(byte[] bytes) throws IOException {
        Intrinsics.checkNotNullParameter(bytes, "bytes");
        if (this.inputStream.read(bytes, 0, bytes.length) != bytes.length) {
            throw new EOFException("End of stream");
        }
    }

    @Override // java.io.DataInput
    public void readFully(byte[] bytes, int off, int len) throws IOException {
        Intrinsics.checkNotNullParameter(bytes, "bytes");
        if (this.inputStream.read(bytes, off, len) != len) {
            throw new EOFException("End of stream");
        }
    }

    @Override // java.io.DataInput
    public int readInt() throws IOException {
        if (this.inputStream.read(this.buf, 0, 4) == 4) {
            return (this.buf[3] << Ascii.CAN) | ((this.buf[2] & 255) << 16) | ((this.buf[1] & 255) << 8) | (this.buf[0] & 255);
        }
        throw new EOFException("End of stream");
    }

    @Override // java.io.DataInput
    public String readLine() throws IOException {
        StringBuilder sb = new StringBuilder();
        while (true) {
            char ch = readChar();
            if (ch == '\n' || ch == '\r') {
                break;
            }
            sb.append(ch);
        }
        String string = sb.toString();
        Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
        return string;
    }

    @Override // java.io.DataInput
    public long readLong() throws IOException {
        if (this.inputStream.read(this.buf, 0, 8) == 8) {
            return (((long) this.buf[7]) << 56) | ((((long) this.buf[6]) & 255) << 48) | ((((long) this.buf[5]) & 255) << 40) | ((((long) this.buf[4]) & 255) << 32) | ((((long) this.buf[3]) & 255) << 24) | ((((long) this.buf[2]) & 255) << 16) | ((((long) this.buf[1]) & 255) << 8) | (((long) this.buf[0]) & 255);
        }
        throw new EOFException("End of stream");
    }

    @Override // java.io.DataInput
    public short readShort() throws IOException {
        if (this.inputStream.read(this.buf, 0, 2) != 2) {
            throw new EOFException("End of stream");
        }
        return (short) (((this.buf[1] & 255) << 8) | (this.buf[0] & 255));
    }

    @Override // java.io.DataInput
    public String readUTF() throws IOException {
        return readLine();
    }

    @Override // java.io.DataInput
    public int readUnsignedByte() throws IOException {
        int read = this.inputStream.read();
        if (read == -1) {
            throw new EOFException("End of stream");
        }
        return read & 255;
    }

    @Override // java.io.DataInput
    public int readUnsignedShort() throws IOException {
        if (this.inputStream.read(this.buf, 0, 2) != 2) {
            throw new EOFException("End of stream");
        }
        return ((this.buf[1] & 255) << 8) | (this.buf[0] & 255);
    }

    public final LLVector3 readVector3() throws IOException {
        return new LLVector3(readFloat(), readFloat(), readFloat());
    }

    public final String readZeroTerminatedString() throws IOException {
        StringBuilder sb = new StringBuilder();
        while (true) {
            char ch = readChar();
            if (ch == 0) {
                String string = sb.toString();
                Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
                return string;
            }
            sb.append(ch);
        }
    }

    @Override // java.io.DataInput
    public int skipBytes(int n) throws IOException {
        return (int) this.inputStream.skip(n);
    }
}
