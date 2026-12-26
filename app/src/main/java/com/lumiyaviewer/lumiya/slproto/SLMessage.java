package com.lumiyaviewer.lumiya.slproto;

import kotlin.text.KtTextDefaults;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.core.internal.view.SupportMenu;
import androidx.core.view.MotionEventCompat;
import androidx.core.view.ViewCompat;
import com.google.common.base.Ascii;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.slproto.messages.AvatarPropertiesReply;
import com.lumiyaviewer.lumiya.slproto.messages.SLMessageFactory;
import com.lumiyaviewer.lumiya.slproto.modules.AgentProfileOverlay;
import com.lumiyaviewer.lumiya.slproto.messages.SLMessageHandler;
import com.lumiyaviewer.lumiya.slproto.types.LLQuaternion;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3d;
import com.lumiyaviewer.lumiya.slproto.types.LLVector4;
import com.lumiyaviewer.rawbuffers.DirectByteBuffer;
import java.io.UnsupportedEncodingException;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.nio.BufferUnderflowException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.Charset;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: SLMessage.kt */
/* JADX INFO: loaded from: classes20.dex */
@Metadata(d1 = {"\u0000¦\u0001\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0005\n\u0002\u0010\t\n\u0002\b\f\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010!\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\r\n\u0002\u0010\u0005\n\u0002\b\u0002\n\u0002\u0010\u0006\n\u0002\b\u0002\n\u0002\u0010\u0012\n\u0002\b\u0003\n\u0002\u0010\u0007\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\n\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0014\n\u0002\u0018\u0002\n\u0002\b\u0002\b&\u0018\u0000 m2\u00020\u0001:\u0001mB\u0005¢\u0006\u0002\u0010\u0002J\u001c\u0010\u001e\u001a\u00020\r2\u0006\u0010\u001f\u001a\u00020 2\f\u0010!\u001a\b\u0012\u0004\u0012\u00020\r0\"J\b\u0010#\u001a\u00020\rH&J\u0010\u0010$\u001a\u00020%2\u0006\u0010&\u001a\u00020'H&J\u0016\u0010(\u001a\u00020%2\u0006\u0010\u001f\u001a\u00020 2\u0006\u0010)\u001a\u00020 J\u0010\u0010*\u001a\u00020%2\u0006\u0010\u001f\u001a\u00020 H&J\u0010\u0010+\u001a\u00020%2\u0006\u0010\u001f\u001a\u00020 H\u0002J\u0010\u0010,\u001a\u00020%2\u0006\u0010\u001f\u001a\u00020 H&J\u0010\u0010-\u001a\u00020%2\u0006\u0010\u001f\u001a\u00020 H\u0002J\b\u0010.\u001a\u00020\rH\u0016J\u0006\u0010/\u001a\u00020%J\u0006\u00100\u001a\u00020%J\u0018\u00101\u001a\u00020%2\u0006\u0010\u001f\u001a\u00020 2\u0006\u00102\u001a\u00020\u0004H\u0004J\u0018\u00103\u001a\u00020%2\u0006\u0010\u001f\u001a\u00020 2\u0006\u00104\u001a\u000205H\u0004J\u0018\u00106\u001a\u00020%2\u0006\u0010\u001f\u001a\u00020 2\u0006\u00107\u001a\u000208H\u0004J\"\u00109\u001a\u00020%2\u0006\u0010\u001f\u001a\u00020 2\b\u0010:\u001a\u0004\u0018\u00010;2\u0006\u0010<\u001a\u00020\rH\u0004J\u0018\u0010=\u001a\u00020%2\u0006\u0010\u001f\u001a\u00020 2\u0006\u0010>\u001a\u00020?H\u0004J\u001a\u0010@\u001a\u00020%2\u0006\u0010\u001f\u001a\u00020 2\b\u0010A\u001a\u0004\u0018\u00010BH\u0004J\u0018\u0010C\u001a\u00020%2\u0006\u0010\u001f\u001a\u00020 2\u0006\u0010<\u001a\u00020\rH\u0004J\u001a\u0010D\u001a\u00020%2\u0006\u0010\u001f\u001a\u00020 2\b\u0010E\u001a\u0004\u0018\u00010FH\u0004J\u001a\u0010G\u001a\u00020%2\u0006\u0010\u001f\u001a\u00020 2\b\u0010H\u001a\u0004\u0018\u00010IH\u0004J\u001a\u0010J\u001a\u00020%2\u0006\u0010\u001f\u001a\u00020 2\b\u0010K\u001a\u0004\u0018\u00010LH\u0004J\u001a\u0010M\u001a\u00020%2\u0006\u0010\u001f\u001a\u00020 2\b\u0010N\u001a\u0004\u0018\u00010OH\u0004J\u0018\u0010P\u001a\u00020%2\u0006\u0010\u001f\u001a\u00020 2\u0006\u0010Q\u001a\u00020\u0013H\u0004J\u0018\u0010R\u001a\u00020%2\u0006\u0010\u001f\u001a\u00020 2\u0006\u0010S\u001a\u00020TH\u0004J\u001a\u0010U\u001a\u00020%2\u0006\u0010\u001f\u001a\u00020 2\b\u0010V\u001a\u0004\u0018\u00010WH\u0004J\"\u0010X\u001a\u00020%2\u0006\u0010\u001f\u001a\u00020 2\b\u0010:\u001a\u0004\u0018\u00010;2\u0006\u0010<\u001a\u00020\rH\u0004J\u0010\u0010Y\u001a\u00020%2\b\u0010Z\u001a\u0004\u0018\u00010\u000bJ\u0010\u0010[\u001a\u00020\u00042\u0006\u0010\u001f\u001a\u00020 H\u0004J\u0010\u0010\\\u001a\u0002052\u0006\u0010\u001f\u001a\u00020 H\u0004J\u0010\u0010]\u001a\u0002082\u0006\u0010\u001f\u001a\u00020 H\u0004J\u0018\u0010^\u001a\u00020;2\u0006\u0010\u001f\u001a\u00020 2\u0006\u0010<\u001a\u00020\rH\u0004J\u0010\u0010_\u001a\u00020?2\u0006\u0010\u001f\u001a\u00020 H\u0004J\u0012\u0010`\u001a\u0004\u0018\u00010B2\u0006\u0010\u001f\u001a\u00020 H\u0004J\u0010\u0010a\u001a\u00020\r2\u0006\u0010\u001f\u001a\u00020 H\u0004J\u0010\u0010b\u001a\u00020F2\u0006\u0010\u001f\u001a\u00020 H\u0004J\u0010\u0010c\u001a\u00020I2\u0006\u0010\u001f\u001a\u00020 H\u0004J\u0010\u0010d\u001a\u00020L2\u0006\u0010\u001f\u001a\u00020 H\u0004J\u0010\u0010e\u001a\u00020O2\u0006\u0010\u001f\u001a\u00020 H\u0004J\u0010\u0010f\u001a\u00020\u00132\u0006\u0010\u001f\u001a\u00020 H\u0004J\u0010\u0010g\u001a\u00020T2\u0006\u0010\u001f\u001a\u00020 H\u0004J\u0010\u0010h\u001a\u00020W2\u0006\u0010\u001f\u001a\u00020 H\u0004J\u0018\u0010i\u001a\u00020;2\u0006\u0010\u001f\u001a\u00020 2\u0006\u0010<\u001a\u00020\rH\u0004J\u0018\u0010j\u001a\u00020%2\u0006\u0010k\u001a\u00020l2\u0006\u0010<\u001a\u00020\rH\u0016R\u001a\u0010\u0003\u001a\u00020\u0004X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0003\u0010\u0005\"\u0004\b\u0006\u0010\u0007R\u001a\u0010\b\u001a\u00020\u0004X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\b\u0010\u0005\"\u0004\b\t\u0010\u0007R\u0010\u0010\n\u001a\u0004\u0018\u00010\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\f\u001a\u00020\rX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u000e\u0010\u000f\"\u0004\b\u0010\u0010\u0011R\u001a\u0010\u0012\u001a\u00020\u0013X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0014\u0010\u0015\"\u0004\b\u0016\u0010\u0017R\u001a\u0010\u0018\u001a\u00020\rX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0019\u0010\u000f\"\u0004\b\u001a\u0010\u0011R\u001a\u0010\u001b\u001a\u00020\u0004X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u001c\u0010\u0005\"\u0004\b\u001d\u0010\u0007¨\u0006n"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/SLMessage;", "Landroid/os/Parcelable;", "()V", "isReliable", "", "()Z", "setReliable", "(Z)V", "isResent", "setResent", "listener", "Lcom/lumiyaviewer/lumiya/slproto/SLMessageEventListener;", "retries", "", "getRetries", "()I", "setRetries", "(I)V", "sentTimeMillis", "", "getSentTimeMillis", "()J", "setSentTimeMillis", "(J)V", "seqNum", "getSeqNum", "setSeqNum", "zeroCoded", "getZeroCoded", "setZeroCoded", "AppendPendingAcks", "byteBuffer", "Ljava/nio/ByteBuffer;", "list", "", "CalcPayloadSize", "Handle", "", "messageHandler", "Lcom/lumiyaviewer/lumiya/slproto/messages/SLMessageHandler;", "Pack", "byteBuffer2", "PackPayload", "PackPayloadLE", "UnpackPayload", "UnpackPayloadLE", "describeContents", "handleMessageAcknowledged", "handleMessageTimeout", "packBoolean", "z", "packByte", "b", "", "packDouble", "d", "", "packFixed", "bytesIn", "", "i", "packFloat", "f", "", "packIPAddress", "inet4Address", "Ljava/net/Inet4Address;", "packInt", "packLLQuaternion", "quaternionIn", "Lcom/lumiyaviewer/lumiya/slproto/types/LLQuaternion;", "packLLVector3", "vector3In", "Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;", "packLLVector3d", "vector3dIn", "Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3d;", "packLLVector4", "vector4In", "Lcom/lumiyaviewer/lumiya/slproto/types/LLVector4;", "packLong", "j", "packShort", "s", "", "packUUID", "uuidIn", "Ljava/util/UUID;", "packVariable", "setEventListener", "messageEventListener", "unpackBoolean", "unpackByte", "unpackDouble", "unpackFixed", "unpackFloat", "unpackIPAddress", "unpackInt", "unpackLLQuaternion", "unpackLLVector3", "unpackLLVector3d", "unpackLLVector4", "unpackLong", "unpackShort", "unpackUUID", "unpackVariable", "writeToParcel", "parcel", "Landroid/os/Parcel;", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public abstract class SLMessage implements Parcelable {
    private static final byte LL_ACK_FLAG = 16;
    private static final byte LL_RELIABLE_FLAG = 64;
    private static final byte LL_RESENT_FLAG = 32;
    public static final int MAX_MESSAGE_SIZE = 65536;
    public static final int MAX_PAYLOAD_SIZE = 1018;
    public static final int MAX_TRANSMIT_SIZE = 1024;
    private boolean isReliable;
    private boolean isResent;
    private SLMessageEventListener listener;
    private int retries;
    private long sentTimeMillis;
    private int seqNum;
    private boolean zeroCoded;

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    public static final Parcelable.Creator<SLMessage> CREATOR = new Parcelable.Creator<SLMessage>() { // from class: com.lumiyaviewer.lumiya.slproto.SLMessage$Companion$CREATOR$1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public SLMessage createFromParcel(Parcel parcel) {
            Intrinsics.checkNotNullParameter(parcel, "parcel");
            byte[] bytes = new byte[parcel.readInt()];
            parcel.readByteArray(bytes);
            /* BUILD 9.63: APR1 parcel (full profile text). */
            if (AgentProfileOverlay.hasMagic(bytes)) {
                return AgentProfileOverlay.fromCacheBytes(bytes);
            }
            ByteBuffer order = ByteBuffer.wrap(bytes).order(ByteOrder.nativeOrder());
            SLMessage.Companion companion = SLMessage.INSTANCE;
            Intrinsics.checkNotNull(order);
            SLMessage createByID = SLMessageFactory.CreateByID(companion.DecodeMessageIDGeneric(order));
            if (createByID == null) {
                return null;
            }
            createByID.UnpackPayload(order);
            return createByID;
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public SLMessage[] newArray(int i) {
            return new SLMessage[i];
        }
    };
    private static final byte LL_ZERO_CODE_FLAG = -128;

    @JvmStatic
    public static final int DecodeMessageID(ByteBuffer byteBuffer) {
        return INSTANCE.DecodeMessageID(byteBuffer);
    }

    @JvmStatic
    public static final int DecodeMessageIDGeneric(ByteBuffer byteBuffer) {
        return INSTANCE.DecodeMessageIDGeneric(byteBuffer);
    }

    @JvmStatic
    public static final SLMessage Unpack(ByteBuffer byteBuffer, ByteBuffer byteBuffer2, List<Integer> list) {
        return INSTANCE.Unpack(byteBuffer, byteBuffer2, list);
    }

    @JvmStatic
    public static final int flipBytes(int i) {
        return INSTANCE.flipBytes(i);
    }

    @JvmStatic
    public static final String stringFromVariableOEM(byte[] bArr) {
        return INSTANCE.stringFromVariableOEM(bArr);
    }

    @JvmStatic
    public static final String stringFromVariableUTF(byte[] bArr) {
        return INSTANCE.stringFromVariableUTF(bArr);
    }

    @JvmStatic
    public static final byte[] stringToVariableOEM(String str) {
        return INSTANCE.stringToVariableOEM(str);
    }

    @JvmStatic
    public static final byte[] stringToVariableUTF(String str) {
        return INSTANCE.stringToVariableUTF(str);
    }

    public abstract int CalcPayloadSize();

    public abstract void Handle(SLMessageHandler messageHandler);

    public abstract void PackPayload(ByteBuffer byteBuffer);

    public abstract void UnpackPayload(ByteBuffer byteBuffer);

    /* JADX INFO: renamed from: isReliable, reason: from getter */
    public final boolean getIsReliable() {
        return this.isReliable;
    }

    public final void setReliable(boolean z) {
        this.isReliable = z;
    }

    /* JADX INFO: renamed from: isResent, reason: from getter */
    public final boolean getIsResent() {
        return this.isResent;
    }

    public final void setResent(boolean z) {
        this.isResent = z;
    }

    public final int getRetries() {
        return this.retries;
    }

    public final void setRetries(int i) {
        this.retries = i;
    }

    public final long getSentTimeMillis() {
        return this.sentTimeMillis;
    }

    public final void setSentTimeMillis(long j) {
        this.sentTimeMillis = j;
    }

    public final int getSeqNum() {
        return this.seqNum;
    }

    public final void setSeqNum(int i) {
        this.seqNum = i;
    }

    public final boolean getZeroCoded() {
        return this.zeroCoded;
    }

    public final void setZeroCoded(boolean z) {
        this.zeroCoded = z;
    }

    private final void PackPayloadLE(ByteBuffer byteBuffer) {
        ByteOrder order = byteBuffer.order();
        byteBuffer.order(ByteOrder.LITTLE_ENDIAN);
        PackPayload(byteBuffer);
        byteBuffer.order(order);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void UnpackPayloadLE(ByteBuffer byteBuffer) {
        ByteOrder order = byteBuffer.order();
        byteBuffer.order(ByteOrder.LITTLE_ENDIAN);
        UnpackPayload(byteBuffer);
        byteBuffer.order(order);
    }

    public final int AppendPendingAcks(ByteBuffer byteBuffer, List<Integer> list) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        Intrinsics.checkNotNullParameter(list, "list");
        Iterator<Integer> it = list.iterator();
        int i = 0;
        while (it.hasNext() && byteBuffer.position() <= 1019) {
            byteBuffer.putInt(it.next().intValue());
            i++;
        }
        if (i != 0) {
            byteBuffer.put(0, (byte) (byteBuffer.get(0) | 16));
            byteBuffer.put((byte) i);
        }
        return i;
    }

    public final void Pack(ByteBuffer byteBuffer, ByteBuffer byteBuffer2) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        Intrinsics.checkNotNullParameter(byteBuffer2, "byteBuffer2");
        byteBuffer.clear();
        byteBuffer.order(ByteOrder.BIG_ENDIAN);
        byte b = this.isReliable ? (byte) 64 : (byte) 0;
        if (this.isResent) {
            b = (byte) (b | 32);
        }
        byteBuffer.put(b);
        byteBuffer.putInt(this.seqNum);
        byteBuffer.put((byte) 0);
        if (!this.zeroCoded) {
            PackPayloadLE(byteBuffer);
            return;
        }
        byteBuffer2.clear();
        byteBuffer2.order(ByteOrder.BIG_ENDIAN);
        PackPayloadLE(byteBuffer2);
        byteBuffer2.flip();
        int limit = byteBuffer2.limit();
        int position = byteBuffer.position();
        INSTANCE.ZeroEncode(byteBuffer2, byteBuffer);
        if (byteBuffer.position() - position < limit) {
            byteBuffer.put(0, (byte) (byteBuffer.get(0) | (-128)));
            return;
        }
        byteBuffer.position(position);
        byteBuffer2.rewind();
        byteBuffer.put(byteBuffer2);
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    public final void handleMessageAcknowledged() {
        SLMessageEventListener sLMessageEventListener = this.listener;
        if (sLMessageEventListener != null) {
            sLMessageEventListener.onMessageAcknowledged(this);
        }
    }

    public final void handleMessageTimeout() {
        SLMessageEventListener sLMessageEventListener = this.listener;
        if (sLMessageEventListener != null) {
            sLMessageEventListener.onMessageTimeout(this);
        }
    }

    protected final void packBoolean(ByteBuffer byteBuffer, boolean z) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        byteBuffer.put(z ? (byte) 1 : (byte) 0);
    }

    protected final void packByte(ByteBuffer byteBuffer, byte b) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        byteBuffer.put(b);
    }

    protected final void packDouble(ByteBuffer byteBuffer, double d) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        byteBuffer.putDouble(d);
    }

    protected final void packFixed(ByteBuffer byteBuffer, byte[] bytesIn, int i) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        Intrinsics.checkNotNull(bytesIn);
        if (bytesIn.length == i) {
            byteBuffer.put(bytesIn);
            return;
        }
        for (int j = 0; j < i; j++) {
            if (j < bytesIn.length) {
                byteBuffer.put(bytesIn[j]);
            } else {
                byteBuffer.put((byte) 0);
            }
        }
    }

    protected final void packFloat(ByteBuffer byteBuffer, float f) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        byteBuffer.putFloat(f);
    }

    protected final void packIPAddress(ByteBuffer byteBuffer, Inet4Address inet4Address) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        Intrinsics.checkNotNull(inet4Address);
        byteBuffer.put(inet4Address.getAddress());
    }

    protected final void packInt(ByteBuffer byteBuffer, int i) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        byteBuffer.putInt(i);
    }

    protected final void packLLQuaternion(ByteBuffer byteBuffer, LLQuaternion quaternionIn) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        Intrinsics.checkNotNull(quaternionIn);
        byteBuffer.putFloat(quaternionIn.getX());
        byteBuffer.putFloat(quaternionIn.getY());
        byteBuffer.putFloat(quaternionIn.getZ());
    }

    protected final void packLLVector3(ByteBuffer byteBuffer, LLVector3 vector3In) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        Intrinsics.checkNotNull(vector3In);
        byteBuffer.putFloat(vector3In.getX());
        byteBuffer.putFloat(vector3In.getY());
        byteBuffer.putFloat(vector3In.getZ());
    }

    protected final void packLLVector3d(ByteBuffer byteBuffer, LLVector3d vector3dIn) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        Intrinsics.checkNotNull(vector3dIn);
        byteBuffer.putDouble(vector3dIn.x);
        byteBuffer.putDouble(vector3dIn.y);
        byteBuffer.putDouble(vector3dIn.z);
    }

    protected final void packLLVector4(ByteBuffer byteBuffer, LLVector4 vector4In) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        Intrinsics.checkNotNull(vector4In);
        byteBuffer.putFloat(vector4In.getX());
        byteBuffer.putFloat(vector4In.getY());
        byteBuffer.putFloat(vector4In.getZ());
        byteBuffer.putFloat(vector4In.getW());
    }

    protected final void packLong(ByteBuffer byteBuffer, long j) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        byteBuffer.putLong(j);
    }

    protected final void packShort(ByteBuffer byteBuffer, short s) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        byteBuffer.putShort(s);
    }

    protected final void packUUID(ByteBuffer byteBuffer, UUID uuidIn) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        Intrinsics.checkNotNull(uuidIn);
        ByteOrder order = byteBuffer.order();
        byteBuffer.order(ByteOrder.BIG_ENDIAN);
        byteBuffer.putLong(uuidIn.getMostSignificantBits());
        byteBuffer.putLong(uuidIn.getLeastSignificantBits());
        byteBuffer.order(order);
    }

    protected final void packVariable(ByteBuffer byteBuffer, byte[] bytesIn, int i) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        Intrinsics.checkNotNull(bytesIn);
        /* BUILD 9.63: clamp to the length-prefix capacity.
         * A >255-byte variable-1 field (full First Life text
         * from the AgentProfile cap) previously wrote a
         * wrapped header plus ALL bytes, corrupting every
         * following field on re-parse. Header and payload
         * now agree; framing can never be corrupted. */
        int capacity = i == 1 ? 255 : 65535;
        int length = Math.min(bytesIn.length, capacity);
        if (i == 1) {
            byteBuffer.put((byte) length);
        } else {
            byteBuffer.put((byte) (length & 255));
            byteBuffer.put((byte) ((length >>> 8) & 255));
        }
        byteBuffer.put(bytesIn, 0, length);
    }

    public final void setEventListener(SLMessageEventListener messageEventListener) {
        this.listener = messageEventListener;
    }

    protected final boolean unpackBoolean(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        return byteBuffer.get() != 0;
    }

    protected final byte unpackByte(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        return byteBuffer.get();
    }

    protected final double unpackDouble(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        return byteBuffer.getDouble();
    }

    protected final byte[] unpackFixed(ByteBuffer byteBuffer, int i) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        byte[] bytes = new byte[i];
        byteBuffer.get(bytes);
        return bytes;
    }

    protected final float unpackFloat(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        return byteBuffer.getFloat();
    }

    protected final Inet4Address unpackIPAddress(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        byte[] bytes = new byte[4];
        byteBuffer.get(bytes);
        try {
            InetAddress byAddress = Inet4Address.getByAddress(bytes);
            Intrinsics.checkNotNull(byAddress, "null cannot be cast to non-null type java.net.Inet4Address");
            return (Inet4Address) byAddress;
        } catch (UnknownHostException e) {
            return null;
        }
    }

    protected final int unpackInt(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        return byteBuffer.getInt();
    }

    protected final LLQuaternion unpackLLQuaternion(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        LLQuaternion quaternion = new LLQuaternion();
        quaternion.setX(byteBuffer.getFloat());
        quaternion.setY(byteBuffer.getFloat());
        quaternion.setZ(byteBuffer.getFloat());
        return quaternion;
    }

    protected final LLVector3 unpackLLVector3(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        LLVector3 vector3 = new LLVector3();
        vector3.setX(byteBuffer.getFloat());
        vector3.setY(byteBuffer.getFloat());
        vector3.setZ(byteBuffer.getFloat());
        return vector3;
    }

    protected final LLVector3d unpackLLVector3d(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        LLVector3d vector3d = new LLVector3d();
        vector3d.x = byteBuffer.getDouble();
        vector3d.y = byteBuffer.getDouble();
        vector3d.z = byteBuffer.getDouble();
        return vector3d;
    }

    protected final LLVector4 unpackLLVector4(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        LLVector4 vector4 = new LLVector4();
        vector4.setX(byteBuffer.getFloat());
        vector4.setY(byteBuffer.getFloat());
        vector4.setZ(byteBuffer.getFloat());
        vector4.setW(byteBuffer.getFloat());
        return vector4;
    }

    protected final long unpackLong(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        return byteBuffer.getLong();
    }

    protected final short unpackShort(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        return byteBuffer.getShort();
    }

    protected final UUID unpackUUID(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        ByteOrder order = byteBuffer.order();
        byteBuffer.order(ByteOrder.BIG_ENDIAN);
        long j = byteBuffer.getLong();
        long j2 = byteBuffer.getLong();
        byteBuffer.order(order);
        return new UUID(j, j2);
    }

    protected final byte[] unpackVariable(ByteBuffer byteBuffer, int i) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        byte[] bytes = new byte[i == 1 ? byteBuffer.get() & 255 : (byteBuffer.get() & 255) | ((byteBuffer.get() & 255) << 8)];
        byteBuffer.get(bytes);
        return bytes;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        Intrinsics.checkNotNullParameter(parcel, "parcel");
        /* BUILD 9.63: a merged AvatarPropertiesReply can carry
         * >255-byte FL text, which the variable-1 wire field
         * cannot parcel; use the APR1 LLSD form instead. */
        if (this instanceof AvatarPropertiesReply) {
            byte[] apr = AgentProfileOverlay.toCacheBytes(
                    (AvatarPropertiesReply) this);
            if (apr != null) {
                parcel.writeInt(apr.length);
                parcel.writeByteArray(apr);
                return;
            }
        }
        int calcPayloadSize = CalcPayloadSize();
        byte[] bytes = new byte[calcPayloadSize];
        ByteBuffer byteBufferOrder = ByteBuffer.wrap(bytes).order(ByteOrder.nativeOrder());
        Intrinsics.checkNotNullExpressionValue(byteBufferOrder, "order(...)");
        PackPayload(byteBufferOrder);
        parcel.writeInt(calcPayloadSize);
        parcel.writeByteArray(bytes);
    }

    /* JADX INFO: compiled from: SLMessage.kt */
    @Metadata(d1 = {"\u0000J\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0005\n\u0002\b\u0004\n\u0002\u0010\b\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010!\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0005\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u0012\n\u0002\b\u0005\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0010\u0010\u000f\u001a\u00020\f2\u0006\u0010\u0010\u001a\u00020\u0011H\u0007J\u0010\u0010\u0012\u001a\u00020\f2\u0006\u0010\u0010\u001a\u00020\u0011H\u0007J(\u0010\u0013\u001a\u0004\u0018\u00010\u00052\u0006\u0010\u0010\u001a\u00020\u00112\u0006\u0010\u0014\u001a\u00020\u00112\f\u0010\u0015\u001a\b\u0012\u0004\u0012\u00020\f0\u0016H\u0007J\u0018\u0010\u0017\u001a\u00020\u00182\u0006\u0010\u0010\u001a\u00020\u00112\u0006\u0010\u0019\u001a\u00020\u0011H\u0002J\u0018\u0010\u001a\u001a\u00020\u00182\u0006\u0010\u0010\u001a\u00020\u00112\u0006\u0010\u0019\u001a\u00020\u0011H\u0002J\u0010\u0010\u001b\u001a\u00020\f2\u0006\u0010\u001c\u001a\u00020\fH\u0007J\u0012\u0010\u001d\u001a\u00020\u001e2\b\u0010\u001f\u001a\u0004\u0018\u00010 H\u0007J\u0012\u0010!\u001a\u00020\u001e2\b\u0010\u001f\u001a\u0004\u0018\u00010 H\u0007J\u0012\u0010\"\u001a\u00020 2\b\u0010#\u001a\u0004\u0018\u00010\u001eH\u0007J\u0012\u0010$\u001a\u00020 2\b\u0010#\u001a\u0004\u0018\u00010\u001eH\u0007R\u0016\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\u0007X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\u0007X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u0007X\u0082D¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\fX\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\fX\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\fX\u0086T¢\u0006\u0002\n\u0000¨\u0006%"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/SLMessage$Companion;", "", "()V", "CREATOR", "Landroid/os/Parcelable$Creator;", "Lcom/lumiyaviewer/lumiya/slproto/SLMessage;", "LL_ACK_FLAG", "", "LL_RELIABLE_FLAG", "LL_RESENT_FLAG", "LL_ZERO_CODE_FLAG", "MAX_MESSAGE_SIZE", "", "MAX_PAYLOAD_SIZE", "MAX_TRANSMIT_SIZE", "DecodeMessageID", "byteBuffer", "Ljava/nio/ByteBuffer;", "DecodeMessageIDGeneric", "Unpack", "byteBuffer2In", "list", "", "ZeroDecode", "", "byteBuffer2", "ZeroEncode", "flipBytes", "i", "stringFromVariableOEM", "", "bytes", "", "stringFromVariableUTF", "stringToVariableOEM", "str", "stringToVariableUTF", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final int DecodeMessageID(ByteBuffer byteBuffer) {
            Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
            byte b = byteBuffer.get();
            if (b != -1) {
                return b;
            }
            byte b2 = byteBuffer.get();
            return b2 != -1 ? 65280 | b2 : byteBuffer.getShort() | (-65536);
        }

        @JvmStatic
        public final int DecodeMessageIDGeneric(ByteBuffer byteBuffer) {
            Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
            byte b = byteBuffer.get();
            if (b != -1) {
                return b;
            }
            byte b2 = byteBuffer.get();
            if (b2 == -1) {
                return ((byteBuffer.get() << 8) & MotionEventCompat.ACTION_POINTER_INDEX_MASK) | SupportMenu.CATEGORY_MASK | (byteBuffer.get() & 255);
            }
            return b2 | 65280;
        }

        @JvmStatic
        public final SLMessage Unpack(ByteBuffer byteBuffer, ByteBuffer byteBuffer2In, List<Integer> list) {
            /* BUILD 9.137 sampling: packet decode +
             * payload unpack, outside the 9.136
             * object-update apply wrapper. */
            int sampleToken9137 =
                    com.lumiyaviewer.lumiya.render
                            .Perf9136.begin(
                            com.lumiyaviewer.lumiya.render
                                    .Perf9136
                                    .CAT_PACKET_DECODE);
            try {
                return unpack9137(byteBuffer,
                        byteBuffer2In, list);
            } finally {
                com.lumiyaviewer.lumiya.render
                        .Perf9136.end(sampleToken9137);
            }
        }

        private final SLMessage unpack9137(ByteBuffer byteBuffer, ByteBuffer byteBuffer2In, List<Integer> list) {
            Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
            Intrinsics.checkNotNullParameter(byteBuffer2In, "byteBuffer2In");
            Intrinsics.checkNotNullParameter(list, "list");
            ByteBuffer byteBuffer2 = byteBuffer2In;
            int limit = byteBuffer.limit();
            byte b;
            int i;
            SLMessage createByID;
            /* BUILD 9.96: header/extra-header/ack parse and
             * message-id decode were outside any try: a
             * malformed packet (negative ack count, extra
             * header past the end, truncated id) threw into
             * the selector thread. Validate and return null
             * (packet dropped) instead. */
            try {
                if (byteBuffer.remaining() < 6) {
                    return null;
                }
                b = byteBuffer.get();
                i = byteBuffer.getInt();
                int b2 = byteBuffer.get() & 255;
                if (b2 != 0) {
                    if (b2 > byteBuffer.remaining()) {
                        return null;
                    }
                    byteBuffer.position(byteBuffer.position() + b2);
                }
                if ((b & 16) != 0) {
                    if (byteBuffer.remaining() < 1) {
                        return null;
                    }
                    int b3 = byteBuffer.get(byteBuffer.limit() - 1) & 255;
                    int limit2 = (byteBuffer.limit() - 1) - (b3 * 4);
                    if (b3 > 64 || limit2 < byteBuffer.position()) {
                        return null;
                    }
                    for (int j = 0; j < b3; j++) {
                        list.add(Integer.valueOf(byteBuffer.getInt(limit2)));
                        limit2 += 4;
                    }
                    byteBuffer.limit(limit2);
                }
                if ((b & (-128)) != 0) {
                    byteBuffer2.clear();
                    byteBuffer2.order(ByteOrder.BIG_ENDIAN);
                    ZeroDecode(byteBuffer2, byteBuffer);
                    byteBuffer2.flip();
                } else {
                    byteBuffer2 = byteBuffer;
                }
                if (byteBuffer2.remaining() < 1) {
                    return null;
                }
                createByID = SLMessageFactory.CreateByID(DecodeMessageID(byteBuffer2));
            } catch (Throwable t) {
                Debug.Log("SLMessage: malformed packet dropped: " + t);
                return null;
            }
            if (createByID == null) {
                createByID = new SLDefaultMessage();
            }
            createByID.setSeqNum(i);
            createByID.setReliable((b & 64) != 0);
            createByID.setResent((b & 32) != 0);
            createByID.setZeroCoded((b & (-128)) != 0);
            try {
                createByID.UnpackPayloadLE(byteBuffer2);
            } catch (BufferUnderflowException e) {
                Debug.Log("Message too short: " + createByID.getClass().getSimpleName());
            } catch (Exception e2) {
                Debug.Log("Failed to unpack (" + createByID.getClass().getSimpleName() + "), zeroCoded = " + createByID.getZeroCoded());
                Debug.DumpBuffer("decodedPayload", byteBuffer2);
                Debug.DumpBuffer("origPacket w/o acks", byteBuffer);
                byteBuffer.limit(limit);
                Debug.DumpBuffer("origPacket", byteBuffer);
                e2.printStackTrace();
                return null;
            }
            return createByID;
        }

        private final void ZeroDecode(ByteBuffer byteBuffer, ByteBuffer byteBuffer2) {
            byteBuffer.position(DirectByteBuffer.zeroDecode(byteBuffer.array(), byteBuffer.arrayOffset() + byteBuffer.position(), byteBuffer.capacity() - byteBuffer.position(), byteBuffer2.array(), byteBuffer2.arrayOffset() + byteBuffer2.position(), byteBuffer2.remaining()) + byteBuffer.position());
        }

        /* JADX INFO: Access modifiers changed from: private */
        public final void ZeroEncode(ByteBuffer byteBuffer, ByteBuffer byteBuffer2) {
            int i = 0;
            boolean z = false;
            while (byteBuffer.hasRemaining()) {
                byte b = byteBuffer.get();
                if (b != 0) {
                    if (i != 0) {
                        byteBuffer2.put((byte) i);
                        i = 0;
                        z = false;
                    }
                    byteBuffer2.put(b);
                } else {
                    if (!z) {
                        byteBuffer2.put(b);
                        z = true;
                    }
                    i++;
                }
            }
            if (i != 0) {
                byteBuffer2.put((byte) i);
            }
        }

        @JvmStatic
        public final int flipBytes(int i) {
            return (((byte) (i >>> 24)) & 255) | ((((byte) (i >>> 16)) << 8) & MotionEventCompat.ACTION_POINTER_INDEX_MASK) | ((((byte) (i >>> 8)) << 16) & 16711680) | ((((byte) i) << Ascii.CAN) & ViewCompat.MEASURED_STATE_MASK);
        }

        @JvmStatic
        public final String stringFromVariableOEM(byte[] bytes) {
            String str;
            try {
                byte[] bArr = bytes == null ? new byte[0] : bytes;
                Charset charsetForName = Charset.forName("ISO-8859-1");
                Intrinsics.checkNotNullExpressionValue(charsetForName, "forName(...)");
                str = new String(bArr, charsetForName);
            } catch (RuntimeException e) {
                str = "";
            }
            if (!KtTextDefaults.endsWith$default(str, "\u0000", false, 2, (Object) null)) {
                return str;
            }
            String strSubstring = str.substring(0, str.length() - 1);
            Intrinsics.checkNotNullExpressionValue(strSubstring, "substring(...)");
            return strSubstring;
        }

        @JvmStatic
        public final String stringFromVariableUTF(byte[] bytes) {
            String str;
            try {
                byte[] bArr = bytes == null ? new byte[0] : bytes;
                Charset charsetForName = Charset.forName("UTF-8");
                Intrinsics.checkNotNullExpressionValue(charsetForName, "forName(...)");
                str = new String(bArr, charsetForName);
            } catch (RuntimeException e) {
                str = "";
            }
            if (!KtTextDefaults.endsWith$default(str, "\u0000", false, 2, (Object) null)) {
                return str;
            }
            String strSubstring = str.substring(0, str.length() - 1);
            Intrinsics.checkNotNullExpressionValue(strSubstring, "substring(...)");
            return strSubstring;
        }

        @JvmStatic
        public final byte[] stringToVariableOEM(String str) {
            try {
                String str2 = (str == null ? "" : str) + (char) 0;
                Charset charsetForName = Charset.forName("ISO-8859-1");
                Intrinsics.checkNotNullExpressionValue(charsetForName, "forName(...)");
                byte[] bytes = str2.getBytes(charsetForName);
                Intrinsics.checkNotNullExpressionValue(bytes, "getBytes(...)");
                return bytes;
            } catch (RuntimeException e) {
                return new byte[]{0};
            }
        }

        @JvmStatic
        public final byte[] stringToVariableUTF(String str) {
            try {
                String str2 = (str == null ? "" : str) + (char) 0;
                Charset charsetForName = Charset.forName("UTF-8");
                Intrinsics.checkNotNullExpressionValue(charsetForName, "forName(...)");
                byte[] bytes = str2.getBytes(charsetForName);
                Intrinsics.checkNotNullExpressionValue(bytes, "getBytes(...)");
                return bytes;
            } catch (RuntimeException e) {
                return new byte[]{0};
            }
        }
    }
}
