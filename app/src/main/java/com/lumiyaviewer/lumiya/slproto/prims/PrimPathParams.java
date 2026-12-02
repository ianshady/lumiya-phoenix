package com.lumiyaviewer.lumiya.slproto.prims;

import com.lumiyaviewer.lumiya.slproto.messages.ObjectUpdate;
import com.lumiyaviewer.lumiya.slproto.types.LLTersePacking;
import com.lumiyaviewer.lumiya.slproto.types.LLVector2;
import java.nio.ByteBuffer;
import java.util.Arrays;
import kotlin.Metadata;
import kotlin.UShort;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.StringCompanionObject;

/* JADX INFO: compiled from: PrimPathParams.kt */
/* JADX INFO: loaded from: classes19.dex */
@Metadata(d1 = {"\u0000F\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0005\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u000e\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0010\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u000e\n\u0002\b\u0002\b\u0016\u0018\u0000 32\u00020\u0001:\u00013Bw\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0005\u0012\u0006\u0010\u0007\u001a\u00020\u0005\u0012\u0006\u0010\b\u001a\u00020\u0005\u0012\u0006\u0010\t\u001a\u00020\u0005\u0012\u0006\u0010\n\u001a\u00020\u0005\u0012\u0006\u0010\u000b\u001a\u00020\u0005\u0012\u0006\u0010\f\u001a\u00020\u0005\u0012\u0006\u0010\r\u001a\u00020\u0005\u0012\u0006\u0010\u000e\u001a\u00020\u0005\u0012\u0006\u0010\u000f\u001a\u00020\u0005\u0012\u0006\u0010\u0010\u001a\u00020\u0005\u0012\u0006\u0010\u0011\u001a\u00020\u0005¢\u0006\u0002\u0010\u0012B\u000f\b\u0016\u0012\u0006\u0010\u0013\u001a\u00020\u0014¢\u0006\u0002\u0010\u0015B\u000f\b\u0016\u0012\u0006\u0010\u0016\u001a\u00020\u0017¢\u0006\u0002\u0010\u0018J\u0013\u0010)\u001a\u00020*2\b\u0010+\u001a\u0004\u0018\u00010\u0001H\u0096\u0002J\u0006\u0010,\u001a\u00020-J\u0006\u0010.\u001a\u00020-J\b\u0010/\u001a\u00020(H\u0002J\b\u00100\u001a\u00020(H\u0016J\b\u00101\u001a\u000202H\u0016R\u0012\u0010\u0019\u001a\u00020\u00058\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u001a\u001a\u00020\u00038\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u001b\u001a\u00020\u00058\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u001c\u001a\u00020\u00058\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u001d\u001a\u00020\u00058\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u001e\u001a\u00020\u00058\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u001f\u001a\u00020\u00058\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010 \u001a\u00020\u00058\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010!\u001a\u00020\u00058\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\"\u001a\u00020\u00058\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010#\u001a\u00020\u00058\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010$\u001a\u00020\u00058\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010%\u001a\u00020\u00058\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010&\u001a\u00020\u00058\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u000e\u0010'\u001a\u00020(X\u0082\u000e¢\u0006\u0002\n\u0000¨\u00064"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/prims/PrimPathParams;", "", "b", "", "f", "", "f2", "f3", "f4", "f5", "f6", "f7", "f8", "f9", "f10", "f11", "f12", "f13", "(BFFFFFFFFFFFFF)V", "objectData", "Lcom/lumiyaviewer/lumiya/slproto/messages/ObjectUpdate$ObjectData;", "(Lcom/lumiyaviewer/lumiya/slproto/messages/ObjectUpdate$ObjectData;)V", "byteBuffer", "Ljava/nio/ByteBuffer;", "(Ljava/nio/ByteBuffer;)V", "Begin", "CurveType", "End", "RadiusOffset", "Revolutions", "ScaleX", "ScaleY", "ShearX", "ShearY", "Skew", "TaperX", "TaperY", "TwistBegin", "TwistEnd", "hashValue", "", "equals", "", "other", "getBeginScale", "Lcom/lumiyaviewer/lumiya/slproto/types/LLVector2;", "getEndScale", "getHashValue", "hashCode", "toString", "", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class PrimPathParams {
    public static final float CUT_QUANTA = 2.0E-5f;
    public static final byte LL_PCODE_PATH_CIRCLE = 32;
    public static final byte LL_PCODE_PATH_CIRCLE2 = 48;
    public static final byte LL_PCODE_PATH_FLEXIBLE = -128;
    public static final byte LL_PCODE_PATH_LINE = 16;
    public static final byte LL_PCODE_PATH_TEST = 64;
    public static final float REV_QUANTA = 0.015f;
    public static final float SCALE_QUANTA = 0.01f;
    public static final float SHEAR_QUANTA = 0.01f;
    public static final float TAPER_QUANTA = 0.01f;
    public float Begin;
    public byte CurveType;
    public float End;
    public float RadiusOffset;
    public float Revolutions;
    public float ScaleX;
    public float ScaleY;
    public float ShearX;
    public float ShearY;
    public float Skew;
    public float TaperX;
    public float TaperY;
    public float TwistBegin;
    public float TwistEnd;
    private int hashValue;

    public PrimPathParams(byte b, float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, float f9, float f10, float f11, float f12, float f13) {
        this.hashValue = computeHashValue();
        this.CurveType = b;
        this.Begin = f;
        this.End = f2;
        this.ScaleX = f3;
        this.ScaleY = f4;
        this.ShearX = f5;
        this.ShearY = f6;
        this.TwistBegin = f7;
        this.TwistEnd = f8;
        this.RadiusOffset = f9;
        this.TaperX = f10;
        this.TaperY = f11;
        this.Revolutions = f12;
        this.Skew = f13;
    }

    public PrimPathParams(ObjectUpdate.ObjectData objectData) {
        Intrinsics.checkNotNullParameter(objectData, "objectData");
        this.hashValue = computeHashValue();
        this.CurveType = (byte) objectData.PathCurve;
        this.Begin = (objectData.PathBegin & 65535) * 2.0E-5f;
        this.End = (50000 - (objectData.PathEnd & 65535)) * 2.0E-5f;
        this.ScaleX = (200 - (objectData.PathScaleX & 255)) * 0.01f;
        this.ScaleY = (200 - (objectData.PathScaleY & 255)) * 0.01f;
        this.ShearX = LLTersePacking.getSignedByte(objectData.PathShearX) * 0.01f;
        this.ShearY = LLTersePacking.getSignedByte(objectData.PathShearY) * 0.01f;
        this.TwistEnd = LLTersePacking.getSignedByte(objectData.PathTwist) * 0.01f;
        this.TwistBegin = LLTersePacking.getSignedByte(objectData.PathTwistBegin) * 0.01f;
        this.RadiusOffset = LLTersePacking.getSignedByte(objectData.PathRadiusOffset) * 0.01f;
        this.TaperX = LLTersePacking.getSignedByte(objectData.PathTaperX) * 0.01f;
        this.TaperY = LLTersePacking.getSignedByte(objectData.PathTaperY) * 0.01f;
        this.Revolutions = ((objectData.PathRevolutions & 255) * 0.015f) + 1.0f;
        this.Skew = LLTersePacking.getSignedByte(objectData.PathSkew) * 0.01f;
    }

    public PrimPathParams(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        this.hashValue = computeHashValue();
        this.CurveType = byteBuffer.get();
        this.Begin = (byteBuffer.getShort() & 0xFFFF) * 2.0E-5f;
        this.End = (50000 - (byteBuffer.getShort() & 0xFFFF)) * 2.0E-5f;
        this.ScaleX = (200 - (byteBuffer.get() & 255)) * 0.01f;
        this.ScaleY = (200 - (byteBuffer.get() & 255)) * 0.01f;
        this.ShearX = LLTersePacking.getSignedByte(byteBuffer.get()) * 0.01f;
        this.ShearY = LLTersePacking.getSignedByte(byteBuffer.get()) * 0.01f;
        this.TwistEnd = LLTersePacking.getSignedByte(byteBuffer.get()) * 0.01f;
        this.TwistBegin = LLTersePacking.getSignedByte(byteBuffer.get()) * 0.01f;
        this.RadiusOffset = LLTersePacking.getSignedByte(byteBuffer.get()) * 0.01f;
        this.TaperX = LLTersePacking.getSignedByte(byteBuffer.get()) * 0.01f;
        this.TaperY = LLTersePacking.getSignedByte(byteBuffer.get()) * 0.01f;
        this.Revolutions = ((byteBuffer.get() & 255) * 0.015f) + 1.0f;
        this.Skew = LLTersePacking.getSignedByte(byteBuffer.get()) * 0.01f;
    }

    private final int computeHashValue() {
        return (this.CurveType * 17) + 0 + Float.floatToIntBits(this.Begin) + Float.floatToIntBits(this.End) + Float.floatToIntBits(this.ScaleX) + Float.floatToIntBits(this.ScaleY) + Float.floatToIntBits(this.ShearX) + Float.floatToIntBits(this.ShearY) + Float.floatToIntBits(this.TwistBegin) + Float.floatToIntBits(this.TwistEnd) + Float.floatToIntBits(this.RadiusOffset) + Float.floatToIntBits(this.TaperX) + Float.floatToIntBits(this.TaperY) + Float.floatToIntBits(this.Revolutions) + Float.floatToIntBits(this.Skew);
    }

    public boolean equals(Object other) {
        if (other == this) {
            return true;
        }
        if (!(other instanceof PrimPathParams)) {
            return false;
        }
        if (this.CurveType == ((PrimPathParams) other).CurveType) {
            if (this.Begin == ((PrimPathParams) other).Begin) {
                if (this.End == ((PrimPathParams) other).End) {
                    if (this.ScaleX == ((PrimPathParams) other).ScaleX) {
                        if (this.ScaleY == ((PrimPathParams) other).ScaleY) {
                            if (this.ShearX == ((PrimPathParams) other).ShearX) {
                                if (this.ShearY == ((PrimPathParams) other).ShearY) {
                                    if (this.TwistBegin == ((PrimPathParams) other).TwistBegin) {
                                        if (this.TwistEnd == ((PrimPathParams) other).TwistEnd) {
                                            if (this.RadiusOffset == ((PrimPathParams) other).RadiusOffset) {
                                                if (this.TaperX == ((PrimPathParams) other).TaperX) {
                                                    if (this.TaperY == ((PrimPathParams) other).TaperY) {
                                                        if (this.Revolutions == ((PrimPathParams) other).Revolutions) {
                                                            if (this.Skew == ((PrimPathParams) other).Skew) {
                                                                return true;
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        return false;
    }

    public final LLVector2 getBeginScale() {
        LLVector2 lLVector2 = new LLVector2(1.0f, 1.0f);
        if (this.ScaleX > 1.0f) {
            lLVector2.setX(2.0f - this.ScaleX);
        }
        if (this.ScaleY > 1.0f) {
            lLVector2.setY(2.0f - this.ScaleY);
        }
        return lLVector2;
    }

    public final LLVector2 getEndScale() {
        LLVector2 lLVector2 = new LLVector2(1.0f, 1.0f);
        if (this.ScaleX < 1.0f) {
            lLVector2.setX(this.ScaleX);
        }
        if (this.ScaleY < 1.0f) {
            lLVector2.setY(this.ScaleY);
        }
        return lLVector2;
    }

    /* JADX INFO: renamed from: hashCode, reason: from getter */
    public int getHashValue() {
        return this.hashValue;
    }

    public String toString() {
        StringCompanionObject stringCompanionObject = StringCompanionObject.INSTANCE;
        String str = String.format("CurveType: 0x%02x, Begin: %f, End: %f, Scale: (%f, %f), Shear: (%f, %f), TwistBegin: %f, TwistEnd: %f, RadiusOffset: %f, Taper: (%f, %f), Revolutions: %f, Skew: %f", Arrays.copyOf(new Object[]{Byte.valueOf(this.CurveType), Float.valueOf(this.Begin), Float.valueOf(this.End), Float.valueOf(this.ScaleX), Float.valueOf(this.ScaleY), Float.valueOf(this.ShearX), Float.valueOf(this.ShearY), Float.valueOf(this.TwistBegin), Float.valueOf(this.TwistEnd), Float.valueOf(this.RadiusOffset), Float.valueOf(this.TaperX), Float.valueOf(this.TaperY), Float.valueOf(this.Revolutions), Float.valueOf(this.Skew)}, 14));
        Intrinsics.checkNotNullExpressionValue(str, "format(...)");
        return str;
    }
}
