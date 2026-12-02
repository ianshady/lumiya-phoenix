package com.lumiyaviewer.lumiya.slproto.prims;

import com.google.common.base.Ascii;
import com.lumiyaviewer.lumiya.slproto.messages.ObjectUpdate;
import java.nio.ByteBuffer;
import java.util.Arrays;
import kotlin.Metadata;
import kotlin.UShort;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.StringCompanionObject;

/* JADX INFO: compiled from: PrimProfileParams.kt */
/* JADX INFO: loaded from: classes19.dex */
@Metadata(d1 = {"\u0000.\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0005\n\u0000\n\u0002\u0010\u0007\n\u0002\b\b\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0004\n\u0002\u0010\u000e\n\u0002\b\u0002\b\u0016\u0018\u0000 \u00162\u00020\u0001:\u0001\u0016B'\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0005\u0012\u0006\u0010\u0007\u001a\u00020\u0005¢\u0006\u0002\u0010\bJ\u0013\u0010\u000f\u001a\u00020\u00102\b\u0010\u0011\u001a\u0004\u0018\u00010\u0001H\u0096\u0002J\b\u0010\u0012\u001a\u00020\u000eH\u0002J\b\u0010\u0013\u001a\u00020\u000eH\u0016J\b\u0010\u0014\u001a\u00020\u0015H\u0016R\u0012\u0010\t\u001a\u00020\u00058\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\n\u001a\u00020\u00038\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u000b\u001a\u00020\u00058\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\f\u001a\u00020\u00058\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u000eX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u0017"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/prims/PrimProfileParams;", "", "b", "", "f", "", "f2", "f3", "(BFFF)V", "Begin", "CurveType", "End", "Hollow", "hashValue", "", "equals", "", "other", "getHashValue", "hashCode", "toString", "", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class PrimProfileParams {
    public static byte LL_PCODE_HOLE_SAME;
    public static byte LL_PCODE_PROFILE_CIRCLE;
    public float Begin;
    public byte CurveType;
    public float End;
    public float Hollow;
    private int hashValue = getHashValue();

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    public static float CUT_QUANTA = 2.0E-5f;
    public static float HOLLOW_QUANTA = 2.0E-5f;
    public static byte LL_PCODE_HOLE_CIRCLE = 16;
    public static byte LL_PCODE_HOLE_MASK = -16;
    public static byte LL_PCODE_HOLE_SQUARE = 32;
    public static byte LL_PCODE_HOLE_TRIANGLE = PrimPathParams.LL_PCODE_PATH_CIRCLE2;
    public static byte LL_PCODE_PROFILE_CIRCLE_HALF = 5;
    public static byte LL_PCODE_PROFILE_EQUALTRI = 3;
    public static byte LL_PCODE_PROFILE_ISOTRI = 2;
    public static byte LL_PCODE_PROFILE_MASK = Ascii.SI;
    public static byte LL_PCODE_PROFILE_RIGHTTRI = 4;
    public static byte LL_PCODE_PROFILE_SQUARE = 1;

    @JvmStatic
    public static final PrimProfileParams createFromObjectUpdate(ObjectUpdate.ObjectData objectData) {
        return INSTANCE.createFromObjectUpdate(objectData);
    }

    @JvmStatic
    public static final PrimProfileParams createFromPackedData(ByteBuffer byteBuffer) {
        return INSTANCE.createFromPackedData(byteBuffer);
    }

    public PrimProfileParams(byte b, float f, float f2, float f3) {
        this.CurveType = b;
        this.Begin = f;
        this.End = f2;
        this.Hollow = f3;
    }

    private final int computeHashValue() {
        return (this.CurveType * 17) + Float.floatToIntBits(this.Begin) + Float.floatToIntBits(this.End) + Float.floatToIntBits(this.Hollow);
    }

    public boolean equals(Object other) {
        if (other == this) {
            return true;
        }
        if (!(other instanceof PrimProfileParams)) {
            return false;
        }
        if (this.CurveType == ((PrimProfileParams) other).CurveType) {
            if (this.Begin == ((PrimProfileParams) other).Begin) {
                if (this.End == ((PrimProfileParams) other).End) {
                    if (this.Hollow == ((PrimProfileParams) other).Hollow) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    /* JADX INFO: renamed from: hashCode, reason: from getter */
    public int getHashValue() {
        return this.hashValue;
    }

    public String toString() {
        StringCompanionObject stringCompanionObject = StringCompanionObject.INSTANCE;
        String str = String.format("CurveType: 0x%02x, Begin: %f, End: %f, Hollow: %f", Arrays.copyOf(new Object[]{Byte.valueOf(this.CurveType), Float.valueOf(this.Begin), Float.valueOf(this.End), Float.valueOf(this.Hollow)}, 4));
        Intrinsics.checkNotNullExpressionValue(str, "format(...)");
        return str;
    }

    /* JADX INFO: compiled from: PrimProfileParams.kt */
    @Metadata(d1 = {"\u00000\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0002\b\u0002\n\u0002\u0010\u0005\n\u0002\b\f\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0010\u0010\u0013\u001a\u00020\u00142\u0006\u0010\u0015\u001a\u00020\u0016H\u0007J\u0010\u0010\u0017\u001a\u00020\u00142\u0006\u0010\u0018\u001a\u00020\u0019H\u0007R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0005\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0006\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\b\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\t\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\n\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u000b\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\f\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\r\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u000e\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u000f\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0010\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0011\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0012\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u001a"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/prims/PrimProfileParams$Companion;", "", "()V", "CUT_QUANTA", "", "HOLLOW_QUANTA", "LL_PCODE_HOLE_CIRCLE", "", "LL_PCODE_HOLE_MASK", "LL_PCODE_HOLE_SAME", "LL_PCODE_HOLE_SQUARE", "LL_PCODE_HOLE_TRIANGLE", "LL_PCODE_PROFILE_CIRCLE", "LL_PCODE_PROFILE_CIRCLE_HALF", "LL_PCODE_PROFILE_EQUALTRI", "LL_PCODE_PROFILE_ISOTRI", "LL_PCODE_PROFILE_MASK", "LL_PCODE_PROFILE_RIGHTTRI", "LL_PCODE_PROFILE_SQUARE", "createFromObjectUpdate", "Lcom/lumiyaviewer/lumiya/slproto/prims/PrimProfileParams;", "objectData", "Lcom/lumiyaviewer/lumiya/slproto/messages/ObjectUpdate$ObjectData;", "createFromPackedData", "byteBuffer", "Ljava/nio/ByteBuffer;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final PrimProfileParams createFromObjectUpdate(ObjectUpdate.ObjectData objectData) {
            Intrinsics.checkNotNullParameter(objectData, "objectData");
            return new PrimProfileParams((byte) objectData.ProfileCurve, (objectData.ProfileBegin & 65535) * 2.0E-5f, 1.0f - ((objectData.ProfileEnd & 65535) * 2.0E-5f), (65535 & objectData.ProfileHollow) * 2.0E-5f);
        }

        @JvmStatic
        public final PrimProfileParams createFromPackedData(ByteBuffer byteBuffer) {
            Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
            return new PrimProfileParams(byteBuffer.get(), (byteBuffer.getShort() & 0xFFFF) * 2.0E-5f, 1.0f - ((byteBuffer.getShort() & 0xFFFF) * 2.0E-5f), (65535 & byteBuffer.getShort()) * 2.0E-5f);
        }
    }
}
