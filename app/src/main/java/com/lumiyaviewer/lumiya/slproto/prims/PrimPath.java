package com.lumiyaviewer.lumiya.slproto.prims;

import com.lumiyaviewer.lumiya.slproto.types.LLQuaternion;
import com.lumiyaviewer.lumiya.slproto.types.LLVector2;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import java.util.ArrayList;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: PrimPath.kt */
/* JADX INFO: loaded from: classes19.dex */
@Metadata(d1 = {"\u00008\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0007\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u000b\b\u0016\u0018\u0000 \u00192\u00020\u0001:\u0002\u0019\u001aB\u0005¢\u0006\u0002\u0010\u0002J0\u0010\r\u001a\u00020\u000e2\u0006\u0010\u000f\u001a\u00020\u00102\u0006\u0010\u0011\u001a\u00020\f2\u0006\u0010\u0012\u001a\u00020\n2\u0006\u0010\u0013\u001a\u00020\n2\u0006\u0010\u0014\u001a\u00020\nH\u0002J.\u0010\u0015\u001a\u00020\u00042\u0006\u0010\u000f\u001a\u00020\u00102\u0006\u0010\u0016\u001a\u00020\n2\u0006\u0010\u0011\u001a\u00020\f2\u0006\u0010\u0017\u001a\u00020\u00042\u0006\u0010\u0018\u001a\u00020\fR\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0005\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0018\u0010\u0006\u001a\b\u0012\u0004\u0012\u00020\b0\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\t\u001a\u00020\n8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u000b\u001a\u00020\f8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u001b"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/prims/PrimPath;", "", "()V", "Dirty", "", "Open", "Path", "Ljava/util/ArrayList;", "Lcom/lumiyaviewer/lumiya/slproto/prims/PrimPath$PathPoint;", "Step", "", "Total", "", "genNGon", "", "primPathParams", "Lcom/lumiyaviewer/lumiya/slproto/prims/PrimPathParams;", "i", "f", "f2", "f3", "generate", "fIn", "z", "i2", "Companion", "PathPoint", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class PrimPath {
    private static final int MIN_DETAIL_FACES = 6;
    public boolean Open;
    public int Total;
    private static float[] tableScale = {1.0f, 1.0f, 1.0f, 0.5f, 0.707107f, 0.53f, 0.525f, 0.5f};
    public boolean Dirty = true;
    public float Step = 1.0f;
    public ArrayList<PathPoint> Path = new ArrayList<>();

    /* JADX INFO: compiled from: PrimPath.kt */
    @Metadata(d1 = {"\u0000$\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0005\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0007\u001a\u00020\b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\t\u001a\u00020\n8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u000b"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/prims/PrimPath$PathPoint;", "", "()V", "TexT", "", "pos", "Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;", "rot", "Lcom/lumiyaviewer/lumiya/slproto/types/LLQuaternion;", "scale", "Lcom/lumiyaviewer/lumiya/slproto/types/LLVector2;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class PathPoint {
        public float TexT;
        public LLVector3 pos = new LLVector3();
        public LLVector2 scale = new LLVector2();
        public LLQuaternion rot = new LLQuaternion();
    }

    /* JADX WARN: Code duplicated, block: B:36:0x01ae A[LOOP:0: B:34:0x01a8->B:36:0x01ae, LOOP_END] */
    private final void genNGon(PrimPathParams primPathParams, int i, float f, float f2, float f3) {
        float f5;
        float f6;
        float f7;
        float f8;
        float f9;
        float f10;
        boolean z = true;
        float f18;
        float f20;
        float f11;
        float f4;
        float f12;
        float sin2;
        LLQuaternion lLQuaternion;
        LLQuaternion lLQuaternion2;
        LLVector3 lLVector3;
        float f23;
        float f13 = primPathParams.Revolutions;
        float f14 = primPathParams.Skew;
        float abs = Math.abs(f14);
        float f15 = primPathParams.ScaleX * (1.0f - abs);
        float f16 = primPathParams.ScaleY;
        float f17 = 1.0f - primPathParams.TaperX;
        float f19 = 1.0f - primPathParams.TaperY;
        if (f17 > 1.0f) {
            f5 = 2.0f - f17;
            f6 = 1.0f;
        } else {
            f5 = 1.0f;
            f6 = f17;
        }
        if (f19 > 1.0f) {
            f7 = 2.0f - f19;
            f8 = 1.0f;
        } else {
            f7 = 1.0f;
            f8 = f19;
        }
        float f110 = (i < 8 ? tableScale[i] : 0.5f) * (1.0f - f16);
        float f111 = primPathParams.RadiusOffset;
        if (f111 < 0.0f) {
            f9 = (f111 + 1.0f) * f110;
        } else {
            float f21 = 1.0f - f111;
            float f112 = f21 * f110;
            f9 = f110;
            f110 = f112;
        }
        float f22 = primPathParams.End * f2;
        float f113 = primPathParams.Begin;
        if (f22 - f113 >= 1.0f && abs <= 0.001f && Math.abs(f6 - f5) <= 0.001f) {
            f10 = f8;
            if (Math.abs(f10 - f7) <= 0.001f && Math.abs(f110 - f9) <= 0.001f) {
                z = false;
            }
            this.Open = z;
            LLQuaternion lLQuaternion3 = new LLQuaternion();
            LLQuaternion lLQuaternion4 = new LLQuaternion();
            LLVector3 lLVector4 = new LLVector3(1.0f, 0.0f, 0.0f);
            f18 = primPathParams.TwistBegin * f3;
            float f114 = primPathParams.TwistEnd * f3;
            f20 = 1.0f / i;
            float f24 = primPathParams.Begin;
            PathPoint pathPoint = new PathPoint();
            float f25 = f13 * 6.2831855f * f24;
            float sin = (float) (Math.sin(f25) * ((double) PrimMath.INSTANCE.lerp(f9, f110, f24)));
            f11 = f5;
            f4 = f6;
            f12 = f14;
            pathPoint.pos.set(PrimMath.INSTANCE.lerp(0.0f, primPathParams.ShearX, sin) + 0.0f + (PrimMath.INSTANCE.lerp(-f14, f14, f24) * 0.5f), ((float) (Math.cos(f25) * ((double) PrimMath.INSTANCE.lerp(f9, f110, f24)))) + PrimMath.INSTANCE.lerp(0.0f, primPathParams.ShearY, sin), sin);
            pathPoint.scale.setX(PrimMath.INSTANCE.lerp(f11, f4, f24) * f15);
            pathPoint.scale.setY(PrimMath.INSTANCE.lerp(f7, f10, f24) * f16);
            pathPoint.TexT = f24;
            sin2 = f114;
            lLQuaternion = lLQuaternion3;
            lLQuaternion.setQuat(((PrimMath.INSTANCE.lerp(f18, sin2, f24) * 2.0f) * 3.1415927f) - 3.1415927f, 0.0f, 0.0f, 1.0f);
            lLQuaternion2 = lLQuaternion4;
            lLVector3 = lLVector4;
            lLQuaternion2.setQuat(f25, lLVector3);
            pathPoint.rot.setMul(lLQuaternion, lLQuaternion2);
            this.Path.add(pathPoint);
            // BUILD 9.28: float division, as in the reference viewer
            // (LLPath::genNGon: (S32)((begin+step)*sides)/(F32)sides).
            // Recovered int/int division truncated the first interior
            // step to 0, duplicating the begin path point: every
            // circle-path sculpt grid was one S row taller than the
            // reference (plane tree 66x5 vs 65x5), so sampled sculpt
            // rows fell off the author's grid (0,3,7,... vs 0,4,8,...)
            // and connected profile points never meant to be adjacent
            // -- deformed sculpt trees/hair in normal view. Same
            // inherited integer-division class as the 9.13 sampling fix.
            f23 = ((int) ((f24 + f20) * i)) / (float) i;
            while (f23 < primPathParams.End) {
                PathPoint pathPoint2 = new PathPoint();
                float f26 = f13 * 6.2831855f * f23;
                LLVector3 lLVector5 = lLVector3;
                LLQuaternion lLQuaternion5 = lLQuaternion;
                LLQuaternion lLQuaternion6 = lLQuaternion2;
                float f115 = sin2;
                float cos = (float) (Math.cos(f26) * ((double) PrimMath.INSTANCE.lerp(f9, f110, f23)));
                float f27 = f7;
                float sin3 = (float) (Math.sin(f26) * ((double) PrimMath.INSTANCE.lerp(f9, f110, f23)));
                float f116 = f12;
                float f28 = -f116;
                pathPoint2.pos.set(PrimMath.INSTANCE.lerp(0.0f, primPathParams.ShearX, sin3) + 0.0f + (PrimMath.INSTANCE.lerp(f28, f116, f23) * 0.5f), PrimMath.INSTANCE.lerp(0.0f, primPathParams.ShearY, sin3) + cos, sin3);
                pathPoint2.scale.setX(PrimMath.INSTANCE.lerp(f11, f4, f23) * f15);
                pathPoint2.scale.setY(PrimMath.INSTANCE.lerp(f27, f10, f23) * f16);
                pathPoint2.TexT = f23;
                lLQuaternion = lLQuaternion5;
                lLQuaternion.setQuat(((PrimMath.INSTANCE.lerp(f18, f115, f23) * 2.0f) * 3.1415927f) - 3.1415927f, 0.0f, 0.0f, 1.0f);
                lLQuaternion2 = lLQuaternion6;
                lLQuaternion2.setQuat(f26, lLVector5);
                pathPoint2.rot.setMul(lLQuaternion, lLQuaternion2);
                this.Path.add(pathPoint2);
                f23 += f20;
                sin2 = f115;
                f9 = f9;
                f12 = f116;
                lLVector3 = lLVector5;
                f7 = f27;
            }
            float f29 = f9;
            float f117 = f12;
            float f30 = sin2;
            float f210 = primPathParams.End;
            PathPoint pathPoint3 = new PathPoint();
            float f211 = f13 * 6.2831855f * f210;
            LLQuaternion lLQuaternion7 = lLQuaternion2;
            float cos2 = (float) (Math.cos(f211) * ((double) PrimMath.INSTANCE.lerp(f29, f110, f210)));
            float lerp = (float) (((double) PrimMath.INSTANCE.lerp(f29, f110, f210)) * Math.sin(f211));
            float f31 = -f117;
            pathPoint3.pos.set((PrimMath.INSTANCE.lerp(f31, f117, f210) * 0.5f) + PrimMath.INSTANCE.lerp(0.0f, primPathParams.ShearX, lerp) + 0.0f, PrimMath.INSTANCE.lerp(0.0f, primPathParams.ShearY, lerp) + cos2, lerp);
            pathPoint3.scale.setX(PrimMath.INSTANCE.lerp(f11, f4, f210) * f15);
            pathPoint3.scale.setY(PrimMath.INSTANCE.lerp(f7, f10, f210) * f16);
            pathPoint3.TexT = f210;
            lLQuaternion.setQuat(((PrimMath.INSTANCE.lerp(f18, f30, f210) * 2.0f) * 3.1415927f) - 3.1415927f, 0.0f, 0.0f, 1.0f);
            lLQuaternion7.setQuat(f211, lLVector3);
            pathPoint3.rot.setMul(lLQuaternion, lLQuaternion7);
            this.Path.add(pathPoint3);
            this.Total = this.Path.size();
        } else {
        // BUILD 9.13: restore the else lost in decompilation. Without
        // it genNGon generated the path twice and forced Open=true,
        // doubling sculpt/torus/sphere shells and adding spurious caps.
        f10 = f8;
        z = true;
        this.Open = z;
        LLQuaternion lLQuaternion8 = new LLQuaternion();
        LLQuaternion lLQuaternion9 = new LLQuaternion();
        LLVector3 lLVector6 = new LLVector3(1.0f, 0.0f, 0.0f);
        f18 = primPathParams.TwistBegin * f3;
        float f118 = primPathParams.TwistEnd * f3;
        f20 = 1.0f / i;
        float f212 = primPathParams.Begin;
        PathPoint pathPoint4 = new PathPoint();
        float f213 = f13 * 6.2831855f * f212;
        float sin4 = (float) (Math.sin(f213) * ((double) PrimMath.INSTANCE.lerp(f9, f110, f212)));
        f11 = f5;
        f4 = f6;
        f12 = f14;
        pathPoint4.pos.set(PrimMath.INSTANCE.lerp(0.0f, primPathParams.ShearX, sin4) + 0.0f + (PrimMath.INSTANCE.lerp(-f14, f14, f212) * 0.5f), ((float) (Math.cos(f213) * ((double) PrimMath.INSTANCE.lerp(f9, f110, f212)))) + PrimMath.INSTANCE.lerp(0.0f, primPathParams.ShearY, sin4), sin4);
        pathPoint4.scale.setX(PrimMath.INSTANCE.lerp(f11, f4, f212) * f15);
        pathPoint4.scale.setY(PrimMath.INSTANCE.lerp(f7, f10, f212) * f16);
        pathPoint4.TexT = f212;
        sin2 = f118;
        lLQuaternion = lLQuaternion8;
        lLQuaternion.setQuat(((PrimMath.INSTANCE.lerp(f18, sin2, f212) * 2.0f) * 3.1415927f) - 3.1415927f, 0.0f, 0.0f, 1.0f);
        lLQuaternion2 = lLQuaternion9;
        lLVector3 = lLVector6;
        lLQuaternion2.setQuat(f213, lLVector3);
        pathPoint4.rot.setMul(lLQuaternion, lLQuaternion2);
        this.Path.add(pathPoint4);
        // BUILD 9.28: float division (see above).
        f23 = ((int) ((f212 + f20) * i)) / (float) i;
        while (f23 < primPathParams.End) {
            PathPoint pathPoint5 = new PathPoint();
            float f214 = f13 * 6.2831855f * f23;
            LLVector3 lLVector7 = lLVector3;
            LLQuaternion lLQuaternion10 = lLQuaternion;
            LLQuaternion lLQuaternion11 = lLQuaternion2;
            float f119 = sin2;
            float cos3 = (float) (Math.cos(f214) * ((double) PrimMath.INSTANCE.lerp(f9, f110, f23)));
            float f215 = f7;
            float sin5 = (float) (Math.sin(f214) * ((double) PrimMath.INSTANCE.lerp(f9, f110, f23)));
            float f1110 = f12;
            float f216 = -f1110;
            pathPoint5.pos.set(PrimMath.INSTANCE.lerp(0.0f, primPathParams.ShearX, sin5) + 0.0f + (PrimMath.INSTANCE.lerp(f216, f1110, f23) * 0.5f), PrimMath.INSTANCE.lerp(0.0f, primPathParams.ShearY, sin5) + cos3, sin5);
            pathPoint5.scale.setX(PrimMath.INSTANCE.lerp(f11, f4, f23) * f15);
            pathPoint5.scale.setY(PrimMath.INSTANCE.lerp(f215, f10, f23) * f16);
            pathPoint5.TexT = f23;
            lLQuaternion = lLQuaternion10;
            lLQuaternion.setQuat(((PrimMath.INSTANCE.lerp(f18, f119, f23) * 2.0f) * 3.1415927f) - 3.1415927f, 0.0f, 0.0f, 1.0f);
            lLQuaternion2 = lLQuaternion11;
            lLQuaternion2.setQuat(f214, lLVector7);
            pathPoint5.rot.setMul(lLQuaternion, lLQuaternion2);
            this.Path.add(pathPoint5);
            f23 += f20;
            sin2 = f119;
            f9 = f9;
            f12 = f1110;
            lLVector3 = lLVector7;
            f7 = f215;
        }
        float f217 = f9;
        float f1111 = f12;
        float f32 = sin2;
        float f218 = primPathParams.End;
        PathPoint pathPoint6 = new PathPoint();
        float f219 = f13 * 6.2831855f * f218;
        LLQuaternion lLQuaternion12 = lLQuaternion2;
        float cos4 = (float) (Math.cos(f219) * ((double) PrimMath.INSTANCE.lerp(f217, f110, f218)));
        float lerp2 = (float) (((double) PrimMath.INSTANCE.lerp(f217, f110, f218)) * Math.sin(f219));
        float f33 = -f1111;
        pathPoint6.pos.set((PrimMath.INSTANCE.lerp(f33, f1111, f218) * 0.5f) + PrimMath.INSTANCE.lerp(0.0f, primPathParams.ShearX, lerp2) + 0.0f, PrimMath.INSTANCE.lerp(0.0f, primPathParams.ShearY, lerp2) + cos4, lerp2);
        pathPoint6.scale.setX(PrimMath.INSTANCE.lerp(f11, f4, f218) * f15);
        pathPoint6.scale.setY(PrimMath.INSTANCE.lerp(f7, f10, f218) * f16);
        pathPoint6.TexT = f218;
        lLQuaternion.setQuat(((PrimMath.INSTANCE.lerp(f18, f32, f218) * 2.0f) * 3.1415927f) - 3.1415927f, 0.0f, 0.0f, 1.0f);
        lLQuaternion12.setQuat(f219, lLVector3);
        pathPoint6.rot.setMul(lLQuaternion, lLQuaternion12);
        this.Path.add(pathPoint6);
        this.Total = this.Path.size();
        }
    }

    public final boolean generate(PrimPathParams primPathParams, float fIn, int i, boolean z, int i2) {
        float f;
        int floor2;
        boolean z2;
        Intrinsics.checkNotNullParameter(primPathParams, "primPathParams");
        if (!this.Dirty && !z) {
            return false;
        }
        if (fIn >= 0.0f) {
            f = fIn;
        } else {
            f = 0.0f;
        }
        this.Dirty = false;
        this.Path.clear();
        this.Open = true;
        switch (primPathParams.CurveType & PrimProfileParams.LL_PCODE_HOLE_MASK) {
            case 32:
                float f2 = f;
                int floor3 = (int) Math.floor(((float) Math.floor((Math.abs(primPathParams.TwistBegin - primPathParams.TwistEnd) * 3.5f * (f2 - 0.5f)) + (f2 * 6.0f))) * primPathParams.Revolutions);
                if (!z) {
                    floor2 = floor3;
                } else {
                    floor2 = i2;
                }
                genNGon(primPathParams, floor2, 0.0f, 1.0f, 1.0f);
                break;
            case 48:
                float f3 = f;
                if (primPathParams.End - primPathParams.Begin < 0.99f || primPathParams.ScaleX < 0.99f) {
                    z2 = false;
                } else {
                    z2 = false;
                    this.Open = false;
                }
                genNGon(primPathParams, (int) Math.floor(f3 * 6.0f), 0.0f, 1.0f, 1.0f);
                float size = 1.0f / this.Path.size();
                float f4 = 0.5f;
                for (int i5 = 0; i5 < this.Path.size(); i5++) {
                    this.Path.get(i5).pos.setX(f4);
                    f4 = (f4 == 0.5f || z2) ? -0.5f : 0.5f;
                }
                break;
            case 64:
                this.Step = 0.25f;
                this.Path.ensureCapacity(5);
                int i6 = 0;
                while (i6 < 5) {
                    float f5 = i6 * this.Step;
                    PathPoint pathPoint2 = new PathPoint();
                    pathPoint2.pos.set(0.0f, PrimMath.INSTANCE.lerp(0.0f, (float) ((-Math.sin(primPathParams.TwistEnd * 3.1415927f * f5)) * 0.5d), f5), PrimMath.INSTANCE.lerp(-0.5f, (float) (Math.cos(primPathParams.TwistEnd * 3.1415927f * f5) * 0.5d), f5));
                    pathPoint2.scale.setX(PrimMath.INSTANCE.lerp(1.0f, primPathParams.ScaleX, f5));
                    pathPoint2.scale.setY(PrimMath.INSTANCE.lerp(1.0f, primPathParams.ScaleY, f5));
                    pathPoint2.TexT = f5;
                    pathPoint2.rot.setQuat(primPathParams.TwistEnd * f5 * 3.1415927f, 1.0f, 0.0f, 0.0f);
                    this.Path.add(pathPoint2);
                    i6++;
                    f = f;
                }
                break;
            default:
                int floor = ((int) Math.floor(Math.abs(primPathParams.TwistBegin - primPathParams.TwistEnd) * 3.5f * (f - 0.5f))) + 2;
                if (floor < i + 2) {
                    floor = i + 2;
                }
                this.Step = 1.0f / (floor - 1);
                this.Path.ensureCapacity(floor);
                LLVector2 beginScale = primPathParams.getBeginScale();
                LLVector2 endScale = primPathParams.getEndScale();
                for (int i3 = 0; i3 < floor; i3++) {
                    float lerp = PrimMath.INSTANCE.lerp(primPathParams.Begin, primPathParams.End, i3 * this.Step);
                    PathPoint pathPoint = new PathPoint();
                    pathPoint.pos.set(PrimMath.INSTANCE.lerp(0.0f, primPathParams.ShearX, lerp), PrimMath.INSTANCE.lerp(0.0f, primPathParams.ShearY, lerp), lerp - 0.5f);
                    pathPoint.rot.setQuat(PrimMath.INSTANCE.lerp(primPathParams.TwistBegin * 3.1415927f, primPathParams.TwistEnd * 3.1415927f, lerp), 0.0f, 0.0f, 1.0f);
                    pathPoint.scale.setX(PrimMath.INSTANCE.lerp(beginScale.getX(), endScale.getX(), lerp));
                    pathPoint.scale.setY(PrimMath.INSTANCE.lerp(beginScale.getY(), endScale.getY(), lerp));
                    pathPoint.TexT = lerp;
                    this.Path.add(pathPoint);
                }
                break;
        }
        if (primPathParams.TwistEnd == primPathParams.TwistBegin) {
            return true;
        }
        this.Open = true;
        return true;
    }
}
