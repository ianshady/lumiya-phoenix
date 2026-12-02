package com.lumiyaviewer.lumiya.slproto.prims;

import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import java.nio.ByteBuffer;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: PrimFlexibleParams.kt */
/* JADX INFO: loaded from: classes19.dex */
@Metadata(d1 = {"\u00000\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0003\b\u0016\u0018\u00002\u00020\u0001B\u0017\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006J\u0013\u0010\u000f\u001a\u00020\u00102\b\u0010\u0011\u001a\u0004\u0018\u00010\u0001H\u0096\u0002J\b\u0010\u0012\u001a\u00020\u0005H\u0016R\u0012\u0010\u0007\u001a\u00020\b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\t\u001a\u00020\b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\n\u001a\u00020\u00058\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u000b\u001a\u00020\b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\f\u001a\u00020\r8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u000e\u001a\u00020\b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0013"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/prims/PrimFlexibleParams;", "", "byteBuffer", "Ljava/nio/ByteBuffer;", "i", "", "(Ljava/nio/ByteBuffer;I)V", "AirFriction", "", "Gravity", "NumFlexiSections", "Tension", "UserForce", "Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;", "WindSensitivity", "equals", "", "other", "hashCode", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class PrimFlexibleParams {
    public float AirFriction;
    public float Gravity;
    public int NumFlexiSections;
    public float Tension;
    public LLVector3 UserForce;
    public float WindSensitivity;

    public PrimFlexibleParams(ByteBuffer byteBuffer, int i) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        this.UserForce = LLVector3.Zero;
        byte b = byteBuffer.get();
        byte b2 = byteBuffer.get();
        this.Tension = (b & 127) / 10.0f;
        this.AirFriction = (b2 & 127) / 10.0f;
        int i2 = (b & 128) != 0 ? 2 : 0;
        this.NumFlexiSections = (1 << ((b2 & 128) != 0 ? i2 | 1 : i2)) + 1;
        this.Gravity = ((byteBuffer.get() & 255) / 10.0f) - 10.0f;
        this.WindSensitivity = (byteBuffer.get() & 255) / 10.0f;
        if (byteBuffer.position() < i) {
            this.UserForce = LLVector3.INSTANCE.parseFloatVec(byteBuffer);
        } else {
            this.UserForce = LLVector3.Zero;
        }
    }

    public boolean equals(Object other) {
        if (other == this) {
            return true;
        }
        if (!(other instanceof PrimFlexibleParams)) {
            return false;
        }
        if (this.Tension == ((PrimFlexibleParams) other).Tension) {
            if (this.AirFriction == ((PrimFlexibleParams) other).AirFriction) {
                if (this.Gravity == ((PrimFlexibleParams) other).Gravity) {
                    if ((this.WindSensitivity == ((PrimFlexibleParams) other).WindSensitivity) && this.NumFlexiSections == ((PrimFlexibleParams) other).NumFlexiSections && this.UserForce.equals(((PrimFlexibleParams) other).UserForce)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public int hashCode() {
        return Float.floatToRawIntBits(this.Tension) + 0 + Float.floatToRawIntBits(this.AirFriction) + Float.floatToRawIntBits(this.Gravity) + Float.floatToRawIntBits(this.WindSensitivity) + this.NumFlexiSections + this.UserForce.hashCode();
    }
}
