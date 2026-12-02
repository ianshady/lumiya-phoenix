package com.lumiyaviewer.lumiya.slproto.prims;

import com.google.common.base.Ascii;
import com.lumiyaviewer.lumiya.slproto.types.LLVector2;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import java.util.ArrayList;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: PrimProfile.kt */
/* JADX INFO: loaded from: classes19.dex */
@Metadata(d1 = {"\u0000Z\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\u0011\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0010\n\n\u0002\b\u0004\n\u0002\u0010\u0007\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u0002\n\u0002\b\u0007\b\u0016\u0018\u0000 +2\u00020\u0001:\u0002+,B\u0005¢\u0006\u0002\u0010\u0002J\u0010\u0010\u0016\u001a\u00020\r2\u0006\u0010\u0017\u001a\u00020\u0018H\u0002J0\u0010\u0019\u001a\u00020\r2\u0006\u0010\u001a\u001a\u00020\u00142\u0006\u0010\u001b\u001a\u00020\u00142\u0006\u0010\u001c\u001a\u00020\u001d2\u0006\u0010\u0017\u001a\u00020\u00182\u0006\u0010\u001e\u001a\u00020\u0004H\u0002J@\u0010\u001f\u001a\u00020\r2\u0006\u0010 \u001a\u00020!2\u0006\u0010\u001e\u001a\u00020\u00042\u0006\u0010\u001c\u001a\u00020\u001d2\u0006\u0010\"\u001a\u00020\u001d2\u0006\u0010#\u001a\u00020\u001d2\u0006\u0010$\u001a\u00020\u001d2\u0006\u0010\u001a\u001a\u00020\u0014H\u0002J8\u0010%\u001a\u00020&2\u0006\u0010 \u001a\u00020!2\u0006\u0010\u001a\u001a\u00020\u00142\u0006\u0010\u001c\u001a\u00020\u001d2\u0006\u0010\"\u001a\u00020\u001d2\u0006\u0010#\u001a\u00020\u001d2\u0006\u0010\u001b\u001a\u00020\u0014H\u0002J\u0010\u0010'\u001a\u00020&2\u0006\u0010 \u001a\u00020!H\u0004J6\u0010(\u001a\u00020\u00042\u0006\u0010 \u001a\u00020!2\u0006\u0010\u001e\u001a\u00020\u00042\u0006\u0010)\u001a\u00020\u001d2\u0006\u0010\u001a\u001a\u00020\u00142\u0006\u0010*\u001a\u00020\u00042\u0006\u0010\u001b\u001a\u00020\u0014R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0005\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u001c\u0010\u0006\u001a\n\u0012\u0004\u0012\u00020\b\u0018\u00010\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0004\n\u0002\u0010\tR\u001c\u0010\n\u001a\n\u0012\u0004\u0012\u00020\b\u0018\u00010\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0004\n\u0002\u0010\tR\u0018\u0010\u000b\u001a\b\u0012\u0004\u0012\u00020\r0\f8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u001c\u0010\u000e\u001a\n\u0012\u0004\u0012\u00020\u000f\u0018\u00010\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0004\n\u0002\u0010\u0010R\u0012\u0010\u0011\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0018\u0010\u0012\u001a\b\u0012\u0004\u0012\u00020\b0\f8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0013\u001a\u00020\u00148\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0015\u001a\u00020\u00148\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006-"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/prims/PrimProfile;", "", "()V", "Concave", "", "Dirty", "EdgeCenters", "", "Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;", "[Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;", "EdgeNormals", "Faces", "Ljava/util/ArrayList;", "Lcom/lumiyaviewer/lumiya/slproto/prims/PrimProfile$Face;", "Normals", "Lcom/lumiyaviewer/lumiya/slproto/types/LLVector2;", "[Lcom/lumiyaviewer/lumiya/slproto/types/LLVector2;", "Open", "Profile", "Total", "", "TotalOut", "addCap", "s", "", "addFace", "i", "i2", "f", "", "z", "addHole", "primProfileParams", "Lcom/lumiyaviewer/lumiya/slproto/prims/PrimProfileParams;", "f2", "f3", "f4", "genNGon", "", "genNormals", "generate", "fIn", "z2", "Companion", "Face", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class PrimProfile {
    public static final int MIN_DETAIL_FACES = 6;
    public boolean Concave;
    public LLVector3[] EdgeCenters;
    public LLVector3[] EdgeNormals;
    public LLVector2[] Normals;
    public boolean Open;
    public int TotalOut;

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final float[] tableScale = {1.0f, 1.0f, 1.0f, 0.5f, 0.707107f, 0.53f, 0.525f, 0.5f};
    public boolean Dirty = true;
    public int Total = 2;
    public ArrayList<LLVector3> Profile = new ArrayList<>();
    public ArrayList<Face> Faces = new ArrayList<>();

    /* JADX INFO: compiled from: PrimProfile.kt */
    @Metadata(d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\n\n\u0002\b\u0003\n\u0002\u0010\u0007\n\u0002\b\u0002\b\u0016\u0018\u0000 \r2\u00020\u0001:\u0001\rB\u0005¢\u0006\u0002\u0010\u0002R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0005\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0007\u001a\u00020\b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\t\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\n\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u000b\u001a\u00020\f8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u000e"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/prims/PrimProfile$Face;", "", "()V", "Cap", "", "Count", "", "FaceID", "", "Flat", "Index", "ScaleU", "", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class Face {
        public static final short LL_FACE_INNER_SIDE = 4;
        public static final short LL_FACE_OUTER_SIDE_0 = 32;
        public static final short LL_FACE_OUTER_SIDE_1 = 64;
        public static final short LL_FACE_OUTER_SIDE_2 = 128;
        public static final short LL_FACE_OUTER_SIDE_3 = 256;
        public static final short LL_FACE_PATH_BEGIN = 1;
        public static final short LL_FACE_PATH_END = 2;
        public static final short LL_FACE_PROFILE_BEGIN = 8;
        public static final short LL_FACE_PROFILE_END = 16;
        public boolean Cap;
        public int Count;
        public short FaceID;
        public boolean Flat;
        public int Index;
        public float ScaleU;
    }

    @JvmStatic
    public static final int getNumPoints(PrimProfileParams primProfileParams, boolean z, float f, int i, boolean z2, int i2) {
        return INSTANCE.getNumPoints(primProfileParams, z, f, i, z2, i2);
    }

    private final Face addCap(short s) {
        Face face = new Face();
        face.Index = 0;
        face.Count = this.Total;
        face.ScaleU = 1.0f;
        face.Cap = true;
        face.FaceID = s;
        this.Faces.add(face);
        return face;
    }

    private final Face addFace(int i, int i2, float f, short s, boolean z) {
        Face face = new Face();
        face.Index = i;
        face.Count = i2;
        face.ScaleU = f;
        face.Flat = z;
        face.Cap = false;
        face.FaceID = s;
        this.Faces.add(face);
        return face;
    }

    private final Face addHole(PrimProfileParams primProfileParams, boolean z, float f, float f2, float f3, float f4, int i) {
        this.TotalOut = this.Total;
        genNGon(primProfileParams, (int) Math.floor(f), f2, -1.0f, f4, i);
        Face addFace = addFace(this.TotalOut, this.Total - this.TotalOut, 0.0f, (short) 4, z);
        int i2 = this.Total;
        LLVector3[] vector3s = new LLVector3[i2];
        for (int i3 = 0; i3 < i2; i3++) {
            vector3s[i3] = new LLVector3();
        }
        for (int i4 = this.TotalOut; i4 < this.Total; i4++) {
            LLVector3 lLVector3 = this.Profile.get(i4);
            Intrinsics.checkNotNullExpressionValue(lLVector3, "get(...)");
            vector3s[i4] = new LLVector3(lLVector3);
            vector3s[i4].mul(f3);
        }
        int i5 = this.Total - 1;
        int i6 = this.TotalOut;
        while (i6 < this.Total) {
            this.Profile.set(i6, vector3s[i5]);
            i6++;
            i5--;
        }
        for (Face face : this.Faces) {
            if (face.Cap) {
                face.Count *= 2;
            }
        }
        return addFace;
    }

    private final void genNGon(PrimProfileParams primProfileParams, int i, float f, float f2, float f3, int i2) {
        float f6 = primProfileParams.Begin;
        float f7 = primProfileParams.End;
        float f8 = 1.0f / i;
        float f9 = f8 * 6.2831855f * f3;
        int round = Math.round(i / f3);
        float f10 = round < 8 ? tableScale[round] : 0.5f;
        float floor = (float) (Math.floor(i * f6) / ((double) i));
        float f11 = ((floor * f3) + f) * 6.2831855f;
        LLVector3 lLVector3 = new LLVector3(((float) Math.cos(f11)) * f10, ((float) Math.sin(f11)) * f10, floor);
        float f5 = floor + f8;
        float f4 = f11 + f9;
        float f14 = i * (f6 - floor);
        if (f14 < 0.9999f) {
            this.Profile.add(LLVector3.INSTANCE.lerp(lLVector3, new LLVector3(((float) Math.cos(f4)) * f10, ((float) Math.sin(f4)) * f10, f5), f14));
        }
        float f12 = f4;
        while (f5 < f7) {
            float f13 = f10;
            LLVector3 lLVector33 = new LLVector3(((float) Math.cos(f12)) * f10, ((float) Math.sin(f12)) * f13, f5);
            if (this.Profile.size() > 0) {
                LLVector3 lLVector4 = this.Profile.get(this.Profile.size() - 1);
                Intrinsics.checkNotNullExpressionValue(lLVector4, "get(...)");
                LLVector3 lLVector34 = lLVector4;
                int i3 = 0;
                while (i3 < i2) {
                    this.Profile.add(LLVector3.INSTANCE.lerp(lLVector34, lLVector33, (1.0f / (i2 + 1)) * (i3 + 1)));
                    i3++;
                    f6 = f6;
                    f14 = f14;
                }
            }
            this.Profile.add(lLVector33);
            f12 += f9;
            f5 += f8;
            lLVector3 = lLVector33;
            f10 = f13;
            f6 = f6;
            f14 = f14;
        }
        float f15 = f6;
        float f16 = f10;
        LLVector3 lLVector35 = new LLVector3(((float) Math.cos(f12)) * f16, f16 * ((float) Math.sin(f12)), f5);
        float f17 = (f7 - (f5 - f8)) * i;
        if (f17 > 1.0E-4f) {
            LLVector3 lerp = LLVector3.INSTANCE.lerp(lLVector3, lLVector35, f17);
            if (this.Profile.size() > 0) {
                LLVector3 lLVector5 = this.Profile.get(this.Profile.size() - 1);
                Intrinsics.checkNotNullExpressionValue(lLVector5, "get(...)");
                LLVector3 lLVector36 = lLVector5;
                int i4 = 0;
                while (i4 < i2) {
                    this.Profile.add(LLVector3.INSTANCE.lerp(lLVector36, lerp, (1.0f / (i2 + 1)) * (i4 + 1)));
                    i4++;
                    f12 = f12;
                    lLVector35 = lLVector35;
                    f17 = f17;
                }
            }
            this.Profile.add(lerp);
        }
        if ((f7 - f15) * f3 < 0.99f) {
            this.Open = true;
            this.Concave = (f7 - f15) * f3 > 0.5f;
            if (primProfileParams.Hollow <= 0.0f) {
                this.Profile.add(new LLVector3(0.0f, 0.0f, 0.0f));
            }
        } else {
            this.Open = false;
            this.Concave = false;
        }
        this.Total = this.Profile.size();
    }

    protected final void genNormals(PrimProfileParams primProfileParams) {
        LLVector3 lLVector3;
        Intrinsics.checkNotNullParameter(primProfileParams, "primProfileParams");
        int size = this.Profile.size();
        int i = this.TotalOut != 0 ? this.TotalOut : this.Total / 2;
        int i2 = size * 2;
        LLVector3[] lLVector3Arr = new LLVector3[i2];
        for (int i3 = 0; i3 < i2; i3++) {
            lLVector3Arr[i3] = new LLVector3();
        }
        this.EdgeNormals = lLVector3Arr;
        int i4 = size * 2;
        LLVector3[] lLVector3Arr2 = new LLVector3[i4];
        for (int i5 = 0; i5 < i4; i5++) {
            lLVector3Arr2[i5] = new LLVector3();
        }
        this.EdgeCenters = lLVector3Arr2;
        LLVector2[] lLVector2Arr = new LLVector2[size];
        for (int i6 = 0; i6 < size; i6++) {
            lLVector2Arr[i6] = new LLVector2();
        }
        this.Normals = lLVector2Arr;
        boolean z = primProfileParams.Hollow > 0.0f;
        for (int i7 = 0; i7 < size; i7++) {
            LLVector2[] lLVector2Arr2 = this.Normals;
            Intrinsics.checkNotNull(lLVector2Arr2);
            lLVector2Arr2[i7] = new LLVector2(this.Profile.get(i7).getX(), this.Profile.get(i7).getY());
            if (z && i7 >= i) {
                LLVector2[] lLVector2Arr3 = this.Normals;
                Intrinsics.checkNotNull(lLVector2Arr3);
                lLVector2Arr3[i7].mul(-1.0f);
            }
            LLVector2[] lLVector2Arr4 = this.Normals;
            Intrinsics.checkNotNull(lLVector2Arr4);
            if (lLVector2Arr4[i7].magVec() < 0.001f) {
                int i8 = i7 + (-1) >= 0 ? i7 - 1 : size - 1;
                int i9 = i8 + (-1) >= 0 ? i8 - 1 : size - 1;
                int i10 = i7 + 1 < size ? i7 + 1 : 0;
                int i11 = i10 + 1 < size ? i10 + 1 : 0;
                LLVector2[] lLVector2Arr5 = this.Normals;
                Intrinsics.checkNotNull(lLVector2Arr5);
                lLVector2Arr5[i7] = LLVector2.INSTANCE.sum(new LLVector2((this.Profile.get(i8).getX() + this.Profile.get(i8).getX()) - this.Profile.get(i9).getX(), (this.Profile.get(i8).getY() + this.Profile.get(i8).getY()) - this.Profile.get(i9).getY()), new LLVector2((this.Profile.get(i10).getX() + this.Profile.get(i10).getX()) - this.Profile.get(i11).getX(), (this.Profile.get(i10).getY() + this.Profile.get(i10).getY()) - this.Profile.get(i11).getY()));
                LLVector2[] lLVector2Arr6 = this.Normals;
                Intrinsics.checkNotNull(lLVector2Arr6);
                lLVector2Arr6[i7].mul(0.5f);
            }
            LLVector2[] lLVector2Arr7 = this.Normals;
            Intrinsics.checkNotNull(lLVector2Arr7);
            lLVector2Arr7[i7].normVec();
        }
        int i12 = this.Concave ? 2 : 1;
        for (int i13 = 0; i13 < i12; i13++) {
            int i14 = this.Total;
            for (int i15 = 0; i15 < i14; i15++) {
                LLVector3 lLVector4 = this.Profile.get(i15);
                Intrinsics.checkNotNullExpressionValue(lLVector4, "get(...)");
                LLVector3 lLVector32 = new LLVector3(lLVector4);
                lLVector32.setZ(0.0f);
                if (this.Concave && i13 == 0 && i15 == (this.Total - 1) / 2) {
                    LLVector3 lLVector5 = this.Profile.get(this.Total - 1);
                    Intrinsics.checkNotNullExpressionValue(lLVector5, "get(...)");
                    lLVector3 = lLVector5;
                } else if (this.Concave && i13 == 1 && i15 == this.Total - 1) {
                    LLVector3 lLVector6 = this.Profile.get((this.Total - 1) / 2);
                    Intrinsics.checkNotNullExpressionValue(lLVector6, "get(...)");
                    lLVector3 = lLVector6;
                } else {
                    lLVector3 = new LLVector3();
                    LLVector3 lLVector34 = new LLVector3();
                    int i16 = (i15 + 1) % this.Total;
                    while (lLVector34.magVecSquared() < 1.0E-4f) {
                        LLVector3 lLVector7 = this.Profile.get(i16);
                        Intrinsics.checkNotNullExpressionValue(lLVector7, "get(...)");
                        lLVector3 = lLVector7;
                        lLVector34.setSub(lLVector3, lLVector32);
                        i16 = (i16 + 1) % this.Total;
                        if (i16 == i15) {
                            break;
                        }
                    }
                }
                lLVector3.setZ(0.0f);
                LLVector3 sub = LLVector3.INSTANCE.sub(lLVector3, lLVector32);
                sub.setCross(LLVector3.z_axis);
                sub.normVec();
                LLVector3[] lLVector3Arr3 = this.EdgeNormals;
                Intrinsics.checkNotNull(lLVector3Arr3);
                lLVector3Arr3[(i13 * size) + i15] = sub;
                LLVector3[] lLVector3Arr4 = this.EdgeCenters;
                Intrinsics.checkNotNull(lLVector3Arr4);
                lLVector3Arr4[(i13 * size) + i15] = LLVector3.INSTANCE.lerp(lLVector32, lLVector3, 0.5f);
            }
        }
    }

    /* JADX WARN: Code duplicated, block: B:129:0x0334  */
    /* JADX WARN: Code duplicated, block: B:37:0x00bb  */
    public final boolean generate(PrimProfileParams primProfileParams, boolean z, float fIn, int i, boolean z2, int i2) {
        float f;
        boolean z3;
        int b2;
        float f3;
        int i4;
        boolean z4;
        int b;
        float f2;
        Intrinsics.checkNotNullParameter(primProfileParams, "primProfileParams");
        if (!this.Dirty && !z2) {
            return false;
        }
        this.Dirty = false;
        if (fIn >= 0.0f) {
            f = fIn;
        } else {
            f = 0.0f;
        }
        this.Profile.clear();
        this.Faces.clear();
        float f4 = primProfileParams.Begin;
        float f5 = primProfileParams.End;
        float f6 = primProfileParams.Hollow;
        if (f4 > f5 - 0.01f) {
            return false;
        }
        int i3 = 0;
        switch (primProfileParams.CurveType & Ascii.SI) {
            case 0:
                z3 = true;
                float f7 = 6.0f * f;
                if (f6 == 0.0f) {
                    b2 = 0;
                    f3 = f7;
                } else {
                    int b3 = primProfileParams.CurveType & PrimProfileParams.LL_PCODE_HOLE_MASK;
                    if (b3 != 32) {
                        b2 = b3;
                        f3 = f7;
                    } else {
                        b2 = b3;
                        f3 = (float) (Math.ceil(f7 / 4.0f) * 4.0d);
                    }
                }
                int b4 = (int) f3;
                if (!z2) {
                    i4 = b4;
                } else {
                    i4 = i2;
                }
                z4 = false;
                genNGon(primProfileParams, i4, 0.0f, 0.0f, 1.0f, 0);
                if (z) {
                    addCap((short) 1);
                }
                if (!this.Open) {
                    addFace(0, this.Total, 0.0f, (short) 32, false);
                } else if (f6 == 0.0f) {
                    addFace(0, this.Total - 1, 0.0f, (short) 32, false);
                } else {
                    addFace(0, this.Total, 0.0f, (short) 32, false);
                }
                if (!(f6 == 0.0f)) {
                    switch (b2) {
                        case 32:
                            addHole(primProfileParams, true, 4.0f, 0.0f, f6, 1.0f, i);
                            break;
                        case 48:
                            addHole(primProfileParams, true, 3.0f, 0.0f, f6, 1.0f, i);
                            break;
                        default:
                            addHole(primProfileParams, false, f3, 0.0f, f6, 1.0f, 0);
                            break;
                    }
                } else {
                    break;
                }
                break;
            case 1:
                z3 = true;
                genNGon(primProfileParams, 4, -0.375f, 0.0f, 1.0f, i);
                if (z) {
                    addCap((short) 1);
                }
                int floor = (int) Math.floor(f4 * 4.0f);
                int floor2 = floor;
                int i6 = 0;
                while (floor2 < ((int) Math.floor((f5 * 4.0f) + 0.999f))) {
                    addFace((i + 1) * i6, i + 2, 1.0f, (short) (32 << floor2), true);
                    floor2++;
                    i6++;
                }
                for (LLVector3 profilePoint : this.Profile) {
                    profilePoint.setZ(profilePoint.getZ() * 4.0f);
                }
                if (!(f6 == 0.0f)) {
                    switch (primProfileParams.CurveType & PrimProfileParams.LL_PCODE_HOLE_MASK) {
                        case 16:
                            addHole(primProfileParams, false, f * 6.0f, -0.375f, f6, 1.0f, 0);
                            break;
                        case 48:
                            addHole(primProfileParams, true, 3.0f, -0.375f, f6, 1.0f, i);
                            break;
                        default:
                            addHole(primProfileParams, true, 4.0f, -0.375f, f6, 1.0f, i);
                            break;
                    }
                }
                if (!z) {
                    z4 = false;
                } else {
                    this.Faces.get(0).Count = this.Total;
                    z4 = false;
                }
                break;
            case 2:
            case 3:
            case 4:
                z3 = true;
                genNGon(primProfileParams, 3, 0.0f, 0.0f, 1.0f, i);
                for (LLVector3 profilePoint2 : this.Profile) {
                    profilePoint2.setZ(profilePoint2.getZ() * 3.0f);
                }
                if (z) {
                    addCap((short) 1);
                }
                int floor3 = (int) Math.floor(f4 * 3.0f);
                while (floor3 < ((int) Math.floor((f5 * 3.0f) + 0.999f))) {
                    addFace(i3 * (i + 1), i + 2, 1.0f, (short) (32 << floor3), true);
                    floor3++;
                    i3++;
                }
                if (!(f6 == 0.0f)) {
                    float f8 = f6 / 2.0f;
                    switch (primProfileParams.CurveType & PrimProfileParams.LL_PCODE_HOLE_MASK) {
                        case 16:
                            addHole(primProfileParams, false, f * 6.0f, 0.0f, f8, 1.0f, 0);
                            break;
                        case 32:
                            addHole(primProfileParams, true, 4.0f, 0.0f, f8, 1.0f, i);
                            break;
                        default:
                            addHole(primProfileParams, true, 3.0f, 0.0f, f8, 1.0f, i);
                            break;
                    }
                }
                z4 = false;
                break;
            case 5:
                float f9 = 6.0f * f * 0.5f;
                if (f6 == 0.0f) {
                    b = 0;
                    f2 = f9;
                } else {
                    int b5 = primProfileParams.CurveType & PrimProfileParams.LL_PCODE_HOLE_MASK;
                    if (b5 != 32) {
                        b = b5;
                        f2 = f9;
                    } else {
                        b = b5;
                        f2 = (float) (Math.ceil(f9 / 2.0f) * 2.0d);
                    }
                }
                z3 = true;
                genNGon(primProfileParams, (int) Math.floor(f2), 0.5f, 0.0f, 0.5f, 0);
                if (z) {
                    addCap((short) 1);
                }
                if (!this.Open) {
                    addFace(0, this.Total, 0.0f, (short) 32, false);
                } else if (f6 == 0.0f) {
                    addFace(0, this.Total - 1, 0.0f, (short) 32, false);
                } else {
                    addFace(0, this.Total, 0.0f, (short) 32, false);
                }
                if (!(f6 == 0.0f)) {
                    switch (b) {
                        case 32:
                            addHole(primProfileParams, true, 2.0f, 0.5f, f6, 0.5f, i);
                            break;
                        case 48:
                            addHole(primProfileParams, true, 3.0f, 0.5f, f6, 0.5f, i);
                            break;
                        default:
                            addHole(primProfileParams, false, f2, 0.5f, f6, 0.5f, 0);
                            break;
                    }
                }
                if (f5 - f4 < 1.0f) {
                    this.Open = true;
                    z4 = false;
                } else if (!(f6 == 0.0f)) {
                    z4 = false;
                } else {
                    this.Open = false;
                    ArrayList<LLVector3> arrayList = this.Profile;
                    LLVector3 lLVector3 = this.Profile.get(0);
                    Intrinsics.checkNotNullExpressionValue(lLVector3, "get(...)");
                    arrayList.add(new LLVector3(lLVector3));
                    this.Total++;
                    z4 = false;
                }
                break;
            default:
                z4 = false;
                z3 = true;
                break;
        }
        if (z) {
            addCap((short) 2);
        }
        if (!this.Open) {
            return z3;
        }
        addFace(this.Total - 1, 2, 0.5f, (short) 8, true);
        if (f6 == 0.0f) {
            z4 = z3;
        }
        if (!z4) {
            addFace(this.TotalOut - 1, 2, 0.5f, (short) 16, true);
            return z3;
        }
        addFace(this.Total - 2, 2, 0.5f, (short) 16, true);
        return z3;
    }

    /* JADX INFO: compiled from: PrimProfile.kt */
    @Metadata(d1 = {"\u00002\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0014\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0002\b\u0005\n\u0002\u0010\u000b\n\u0002\b\u0003\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J8\u0010\u0007\u001a\u00020\u00042\u0006\u0010\b\u001a\u00020\t2\u0006\u0010\n\u001a\u00020\u00042\u0006\u0010\u000b\u001a\u00020\f2\u0006\u0010\r\u001a\u00020\f2\u0006\u0010\u000e\u001a\u00020\f2\u0006\u0010\u000f\u001a\u00020\u0004H\u0002J8\u0010\u0010\u001a\u00020\u00042\u0006\u0010\b\u001a\u00020\t2\u0006\u0010\u0011\u001a\u00020\u00122\u0006\u0010\u0013\u001a\u00020\f2\u0006\u0010\n\u001a\u00020\u00042\u0006\u0010\u0014\u001a\u00020\u00122\u0006\u0010\u000f\u001a\u00020\u0004H\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0015"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/prims/PrimProfile$Companion;", "", "()V", "MIN_DETAIL_FACES", "", "tableScale", "", "getNumNGonPoints", "primProfileParams", "Lcom/lumiyaviewer/lumiya/slproto/prims/PrimProfileParams;", "i", "f", "", "f2", "f3", "i2", "getNumPoints", "z", "", "fIn", "z2", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        private final int getNumNGonPoints(PrimProfileParams primProfileParams, int i, float f, float f2, float f3, int i2) {
            int i3;
            float f5 = primProfileParams.Begin;
            float f6 = primProfileParams.End;
            float f7 = 1.0f / i;
            float floor = (float) (Math.floor(i * f5) / ((double) i));
            float f4 = floor + f7;
            if ((f5 - floor) * i < 0.9999f) {
                i3 = 1;
            } else {
                i3 = 0;
            }
            while (f4 < f6) {
                f4 += f7;
                i3++;
            }
            if ((f6 - (f4 - f7)) * i > 1.0E-4f) {
                i3++;
            }
            if ((f6 - f5) * f3 >= 0.99f || primProfileParams.Hollow > 0.0f) {
                return i3;
            }
            return i3 + 1;
        }

        @JvmStatic
        public final int getNumPoints(PrimProfileParams primProfileParams, boolean z, float fIn, int i, boolean z2, int i2) {
            float f;
            float f3;
            int i3;
            float f4;
            Intrinsics.checkNotNullParameter(primProfileParams, "primProfileParams");
            if (fIn >= 0.0f) {
                f = fIn;
            } else {
                f = 0.0f;
            }
            float f2 = primProfileParams.Hollow;
            switch (primProfileParams.CurveType & Ascii.SI) {
                case 0:
                    float f5 = 6.0f * f;
                    if (!(f2 == 0.0f) && (primProfileParams.CurveType & PrimProfileParams.LL_PCODE_HOLE_MASK) == 32) {
                        f3 = (float) (Math.ceil(f5 / 4.0f) * 4.0d);
                    } else {
                        f3 = f5;
                    }
                    int i4 = (int) f3;
                    if (!z2) {
                        i3 = i4;
                    } else {
                        i3 = i2;
                    }
                    int numNGonPoints = getNumNGonPoints(primProfileParams, i3, 0.0f, 0.0f, 1.0f, 0);
                    return !(f2 == 0.0f) ? numNGonPoints * 2 : numNGonPoints;
                case 1:
                    int numNGonPoints2 = getNumNGonPoints(primProfileParams, 4, -0.375f, 0.0f, 1.0f, i);
                    return !(f2 == 0.0f) ? numNGonPoints2 * 2 : numNGonPoints2;
                case 2:
                case 3:
                case 4:
                    int numNGonPoints3 = getNumNGonPoints(primProfileParams, 3, 0.0f, 0.0f, 1.0f, i);
                    return !(f2 == 0.0f) ? numNGonPoints3 * 2 : numNGonPoints3;
                case 5:
                    float f6 = 6.0f * f * 0.5f;
                    if (!(f2 == 0.0f) && (primProfileParams.CurveType & PrimProfileParams.LL_PCODE_HOLE_MASK) == 32) {
                        f4 = (float) (Math.ceil(f6 / 2.0f) * 2.0d);
                    } else {
                        f4 = f6;
                    }
                    int numNGonPoints4 = getNumNGonPoints(primProfileParams, (int) Math.floor(f4), 0.5f, 0.0f, 0.5f, 0);
                    if (!(f2 == 0.0f)) {
                        numNGonPoints4 *= 2;
                    }
                    if (primProfileParams.End - primProfileParams.Begin >= 1.0f) {
                        if (f2 == 0.0f) {
                            return numNGonPoints4 + 1;
                        }
                    }
                    return numNGonPoints4;
                default:
                    return 0;
            }
        }
    }
}
