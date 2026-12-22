package com.lumiyaviewer.lumiya.slproto.prims;

import com.google.common.base.Ascii;
import com.lumiyaviewer.lumiya.slproto.types.LLVector2;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import com.lumiyaviewer.lumiya.slproto.types.Vector2Array;
import com.lumiyaviewer.lumiya.slproto.types.Vector3Array;
import com.lumiyaviewer.lumiya.slproto.types.VertexArray;
import java.util.ArrayList;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: PrimVolumeFace.kt */
/* JADX INFO: loaded from: classes19.dex */
@Metadata(d1 = {"\u0000b\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0015\n\u0000\n\u0002\u0010\u0011\n\u0002\b\u0003\n\u0002\u0010\u0017\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u0002\n\u0002\b\u0004\b\u0016\u0018\u0000 *2\u00020\u0001:\u0001*B\u0005¢\u0006\u0002\u0010\u0002J\u000e\u0010\u001f\u001a\u00020 2\u0006\u0010!\u001a\u00020\"J\u0010\u0010#\u001a\u00020 2\u0006\u0010!\u001a\u00020\"H\u0002J\u0010\u0010$\u001a\u00020 2\u0006\u0010!\u001a\u00020\"H\u0002J\u0010\u0010%\u001a\u00020 2\u0006\u0010!\u001a\u00020\"H\u0002J\u0010\u0010&\u001a\u00020'2\u0006\u0010(\u001a\u00020\u0004H\u0002J\u0010\u0010)\u001a\u00020'2\u0006\u0010(\u001a\u00020\u0004H\u0002R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0005\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0006\u001a\u0004\u0018\u00010\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\b\u001a\u0004\u0018\u00010\t8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\n\u001a\b\u0012\u0004\u0012\u00020\u00070\u000b8\u0006@\u0006X\u0087\u000e¢\u0006\u0004\n\u0002\u0010\fR\u0012\u0010\r\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u000e\u001a\u0004\u0018\u00010\u000f8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0010\u001a\u0004\u0018\u00010\u00118\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0012\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0013\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0014\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0015\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0016\u001a\u0004\u0018\u00010\u00118\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\u0017\u001a\b\u0012\u0004\u0012\u00020\u00180\u000b8\u0006@\u0006X\u0087\u000e¢\u0006\u0004\n\u0002\u0010\u0019R\u0014\u0010\u001a\u001a\u0004\u0018\u00010\u001b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u001c\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u001d\u001a\u0004\u0018\u00010\u001e8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006+"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/prims/PrimVolumeFace;", "", "()V", "BeginS", "", "BeginT", "Center", "Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;", "Edge", "", "Extents", "", "[Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;", "ID", "Indices", "", "Normals", "Lcom/lumiyaviewer/lumiya/slproto/types/Vector3Array;", "NumIndices", "NumS", "NumT", "NumVertices", "Positions", "TexCoordExtents", "Lcom/lumiyaviewer/lumiya/slproto/types/LLVector2;", "[Lcom/lumiyaviewer/lumiya/slproto/types/LLVector2;", "TexCoords", "Lcom/lumiyaviewer/lumiya/slproto/types/Vector2Array;", "TypeMask", "vertexArray", "Lcom/lumiyaviewer/lumiya/slproto/types/VertexArray;", "create", "", "primVolume", "Lcom/lumiyaviewer/lumiya/slproto/prims/PrimVolume;", "createCap", "createSide", "createUnCutCubeCap", "resizeIndices", "", "i", "resizeVertices", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class PrimVolumeFace {
    public static final int BOTTOM_MASK = 1024;
    public static final int CAP_MASK = 2;
    public static final int END_MASK = 4;
    public static final int FLAT_MASK = 256;
    public static final int HOLLOW_MASK = 64;
    public static final int INNER_MASK = 16;
    public static final int OPEN_MASK = 128;
    public static final int OUTER_MASK = 32;
    public static final int SIDE_MASK = 8;
    public static final int SINGLE_MASK = 1;
    public static final int TOP_MASK = 512;
    public int BeginS;
    public int BeginT;
    public LLVector3 Center;
    public int[] Edge;
    public int ID;
    public short[] Indices;
    public Vector3Array Normals;
    public int NumIndices;
    public int NumS;
    public int NumT;
    public int NumVertices;
    public Vector3Array Positions;
    public Vector2Array TexCoords;
    public int TypeMask;
    public VertexArray vertexArray;
    public LLVector2[] TexCoordExtents = {new LLVector2(), new LLVector2()};
    public LLVector3[] Extents = {new LLVector3(), new LLVector3()};

    private final boolean createCap(PrimVolume primVolume) {
        int size3;
        LLVector3 cross;
        int i;
        boolean z;
        boolean z2;
        if ((this.TypeMask & 64) == 0 && (this.TypeMask & 128) == 0) {
            PrimPathParams primPathParams = primVolume.getVolumeParams().PathParams;
            Intrinsics.checkNotNull(primPathParams);
            if (primPathParams.Begin == 0.0f) {
                PrimPathParams primPathParams2 = primVolume.getVolumeParams().PathParams;
                Intrinsics.checkNotNull(primPathParams2);
                if ((primPathParams2.End == 1.0f) && primVolume.getProfileType() == 1 && primVolume.getPathType() == 16) {
                    return createUnCutCubeCap(primVolume);
                }
            }
        }
        Vector3Array vector3Array = primVolume.getMesh();
        ArrayList<LLVector3> arrayList = primVolume.getProfile().Profile;
        int size = arrayList.size();
        int size2 = (arrayList.size() - 2) * 3;
        if ((this.TypeMask & 64) == 0 && (this.TypeMask & 128) == 0) {
            resizeVertices(size + 1);
            resizeIndices(size2 + 3);
        } else {
            resizeVertices(size);
            resizeIndices(size2);
        }
        if ((this.TypeMask & 512) != 0) {
            size3 = primVolume.getProfile().Total * (primVolume.getPath().Path.size() - 1);
        } else {
            size3 = this.BeginS;
        }
        LLVector2 lLVector2 = new LLVector2();
        LLVector2 lLVector22 = new LLVector2();
        LLVector3 lLVector3 = this.Extents[0];
        LLVector3 lLVector32 = this.Extents[1];
        Vector2Array vector2Array = this.TexCoords;
        Intrinsics.checkNotNull(vector2Array);
        Vector3Array vector3Array2 = this.Positions;
        Intrinsics.checkNotNull(vector3Array2);
        Vector3Array vector3Array3 = this.Normals;
        Intrinsics.checkNotNull(vector3Array3);
        for (int i2 = 0; i2 < size; i2++) {
            if ((this.TypeMask & 512) != 0) {
                vector2Array.set(i2, arrayList.get(i2).getX() + 0.5f, arrayList.get(i2).getY() + 0.5f);
            } else {
                vector2Array.set(i2, arrayList.get(i2).getX() + 0.5f, 0.5f - arrayList.get(i2).getY());
            }
            vector3Array2.set(i2, vector3Array, i2 + size3);
            if (i2 == 0) {
                vector3Array2.get(i2, lLVector3);
                vector3Array2.get(i2, lLVector32);
                vector2Array.get(i2, lLVector2);
                vector2Array.get(i2, lLVector22);
            } else {
                vector3Array2.minMaxVector(i2, lLVector3, lLVector32);
                vector2Array.minMaxVector(i2, lLVector2, lLVector22);
            }
        }
        this.Center = new LLVector3(lLVector3);
        LLVector3 lLVector4 = this.Center;
        Intrinsics.checkNotNull(lLVector4);
        lLVector4.add(lLVector32);
        LLVector3 lLVector5 = this.Center;
        Intrinsics.checkNotNull(lLVector5);
        lLVector5.mul(0.5f);
        LLVector2 sum = LLVector2.INSTANCE.sum(lLVector2, lLVector22);
        sum.mul(0.5f);
        LLVector3 lLVector6 = this.Center;
        Intrinsics.checkNotNull(lLVector6);
        LLVector3 lLVector33 = new LLVector3(lLVector6);
        LLVector3 lLVector7 = this.Center;
        Intrinsics.checkNotNull(lLVector7);
        LLVector3 lLVector34 = new LLVector3(lLVector7);
        vector3Array2.subFromVector(lLVector33, 0);
        vector3Array2.subFromVector(lLVector34, 1);
        if ((this.TypeMask & 512) != 0) {
            cross = LLVector3.INSTANCE.cross(lLVector33, lLVector34);
        } else {
            cross = LLVector3.INSTANCE.cross(lLVector34, lLVector33);
        }
        cross.normVec();
        if ((this.TypeMask & 64) == 0 && (this.TypeMask & 128) == 0) {
            LLVector3 lLVector8 = this.Center;
            Intrinsics.checkNotNull(lLVector8);
            vector3Array2.set(size, lLVector8);
            vector2Array.set(size, sum.getX(), sum.getY());
            i = size + 1;
        } else {
            i = size;
        }
        vector3Array3.fill(0, i, cross);
        if ((this.TypeMask & 64) != 0) {
            short[] indices = this.Indices;
            Intrinsics.checkNotNull(indices);
            String str = "get(...)";
            if ((this.TypeMask & 512) != 0) {
                int i6 = 0;
                int i7 = i - 1;
                int i8 = 0;
                while (true) {
                    int i9 = i8;
                    size2 = size2;
                    if (i7 - i6 <= 1) {
                        return true;
                    }
                    LLVector3 lLVector9 = arrayList.get(i6);
                    Intrinsics.checkNotNullExpressionValue(lLVector9, "get(...)");
                    LLVector3 lLVector35 = new LLVector3(lLVector9);
                    size3 = size3;
                    LLVector3 lLVector10 = arrayList.get(i7);
                    Intrinsics.checkNotNullExpressionValue(lLVector10, "get(...)");
                    LLVector3 lLVector36 = new LLVector3(lLVector10);
                    lLVector2 = lLVector2;
                    LLVector3 lLVector11 = arrayList.get(i6 + 1);
                    Intrinsics.checkNotNullExpressionValue(lLVector11, "get(...)");
                    LLVector3 lLVector37 = new LLVector3(lLVector11);
                    lLVector22 = lLVector22;
                    LLVector3 lLVector12 = arrayList.get(i7 - 1);
                    Intrinsics.checkNotNullExpressionValue(lLVector12, "get(...)");
                    LLVector3 lLVector38 = new LLVector3(lLVector12);
                    lLVector35.setZ(0.0f);
                    lLVector36.setZ(0.0f);
                    lLVector37.setZ(0.0f);
                    lLVector38.setZ(0.0f);
                    float f = ((lLVector35.getX() * lLVector37.getY()) - (lLVector37.getX() * lLVector35.getY())) + ((lLVector37.getX() * lLVector36.getY()) - (lLVector36.getX() * lLVector37.getY())) + ((lLVector36.getX() * lLVector35.getY()) - (lLVector35.getX() * lLVector36.getY()));
                    float f2 = ((lLVector35.getX() * lLVector38.getY()) - (lLVector38.getX() * lLVector35.getY())) + ((lLVector38.getX() * lLVector37.getY()) - (lLVector37.getX() * lLVector38.getY())) + ((lLVector37.getX() * lLVector35.getY()) - (lLVector35.getX() * lLVector37.getY()));
                    float f3 = ((lLVector36.getX() * lLVector35.getY()) - (lLVector35.getX() * lLVector36.getY())) + ((lLVector35.getX() * lLVector38.getY()) - (lLVector38.getX() * lLVector35.getY())) + ((lLVector38.getX() * lLVector36.getY()) - (lLVector36.getX() * lLVector38.getY()));
                    float f4 = ((lLVector36.getX() * lLVector37.getY()) - (lLVector37.getX() * lLVector36.getY())) + ((lLVector37.getX() * lLVector38.getY()) - (lLVector38.getX() * lLVector37.getY())) + ((lLVector38.getX() * lLVector36.getY()) - (lLVector36.getX() * lLVector38.getY()));
                    boolean z3 = f >= 0.0f;
                    if (f4 < 0.0f) {
                        z3 = false;
                    }
                    boolean z4 = f3 >= 0.0f;
                    if (f2 < 0.0f) {
                        z4 = false;
                    }
                    if (!z3) {
                        z2 = false;
                    } else if (z4) {
                        z2 = LLVector3.INSTANCE.sub(lLVector35, lLVector37).magVecSquared() < LLVector3.INSTANCE.sub(lLVector36, lLVector38).magVecSquared();
                    } else {
                        z2 = true;
                    }
                    if (z2) {
                        int i10 = i9 + 1;
                        indices[i9] = (short) i6;
                        int i11 = i10 + 1;
                        indices[i10] = (short) (i6 + 1);
                        i8 = i11 + 1;
                        indices[i11] = (short) i7;
                        i6++;
                    } else {
                        int i12 = i9 + 1;
                        indices[i9] = (short) i6;
                        int i13 = i12 + 1;
                        indices[i12] = (short) (i7 - 1);
                        i8 = i13 + 1;
                        indices[i13] = (short) i7;
                        i7--;
                    }
                }
            } else {
                int i14 = 0;
                int i15 = i - 1;
                int i16 = 0;
                while (true) {
                    int i17 = i16;
                    if (i15 - i14 <= 1) {
                        return true;
                    }
                    LLVector3 lLVector13 = arrayList.get(i14);
                    Intrinsics.checkNotNullExpressionValue(lLVector13, str);
                    LLVector3 lLVector39 = new LLVector3(lLVector13);
                    LLVector3 lLVector14 = arrayList.get(i15);
                    Intrinsics.checkNotNullExpressionValue(lLVector14, str);
                    LLVector3 lLVector310 = new LLVector3(lLVector14);
                    i = i;
                    int i3 = i14 + 1;
                    LLVector3 lLVector15 = arrayList.get(i3);
                    Intrinsics.checkNotNullExpressionValue(lLVector15, str);
                    LLVector3 lLVector311 = new LLVector3(lLVector15);
                    int i18 = i15 - 1;
                    LLVector3 lLVector16 = arrayList.get(i18);
                    Intrinsics.checkNotNullExpressionValue(lLVector16, str);
                    LLVector3 lLVector312 = new LLVector3(lLVector16);
                    lLVector39.setZ(0.0f);
                    lLVector310.setZ(0.0f);
                    lLVector311.setZ(0.0f);
                    lLVector312.setZ(0.0f);
                    float f5 = ((lLVector39.getX() * lLVector311.getY()) - (lLVector311.getX() * lLVector39.getY())) + ((lLVector311.getX() * lLVector310.getY()) - (lLVector310.getX() * lLVector311.getY())) + ((lLVector310.getX() * lLVector39.getY()) - (lLVector39.getX() * lLVector310.getY()));
                    float f6 = ((lLVector39.getX() * lLVector312.getY()) - (lLVector312.getX() * lLVector39.getY())) + ((lLVector312.getX() * lLVector311.getY()) - (lLVector311.getX() * lLVector312.getY())) + ((lLVector311.getX() * lLVector39.getY()) - (lLVector39.getX() * lLVector311.getY()));
                    float f7 = ((lLVector310.getX() * lLVector39.getY()) - (lLVector39.getX() * lLVector310.getY())) + ((lLVector39.getX() * lLVector312.getY()) - (lLVector312.getX() * lLVector39.getY())) + ((lLVector312.getX() * lLVector310.getY()) - (lLVector310.getX() * lLVector312.getY()));
                    float f8 = ((lLVector310.getX() * lLVector311.getY()) - (lLVector311.getX() * lLVector310.getY())) + ((lLVector311.getX() * lLVector312.getY()) - (lLVector312.getX() * lLVector311.getY())) + ((lLVector312.getX() * lLVector310.getY()) - (lLVector310.getX() * lLVector312.getY()));
                    boolean z5 = f5 >= 0.0f;
                    if (f8 < 0.0f) {
                        z5 = false;
                    }
                    boolean z6 = f7 >= 0.0f;
                    if (f6 < 0.0f) {
                        z6 = false;
                    }
                    if (!z5) {
                        z = false;
                    } else if (z6) {
                        z = LLVector3.INSTANCE.sub(lLVector39, lLVector311).magVecSquared() < LLVector3.INSTANCE.sub(lLVector310, lLVector312).magVecSquared();
                    } else {
                        z = true;
                    }
                    if (z) {
                        int i19 = i17 + 1;
                        indices[i17] = (short) i14;
                        int i110 = i19 + 1;
                        ArrayList<LLVector3> arrayList2 = arrayList;
                        indices[i19] = (short) i15;
                        int i111 = i110 + 1;
                        indices[i110] = (short) (i14 + 1);
                        i14++;
                        i16 = i111;
                        arrayList = arrayList2;
                    } else {
                        ArrayList<LLVector3> arrayList3 = arrayList;
                        int i20 = i17 + 1;
                        indices[i17] = (short) i14;
                        int i21 = i20 + 1;
                        indices[i20] = (short) i15;
                        int i112 = i21 + 1;
                        int i113 = i14;
                        int i114 = i15 - 1;
                        indices[i21] = (short) i114;
                        i15--;
                        i16 = i112;
                        i14 = i113;
                        arrayList = arrayList3;
                    }
                }
            }
        } else {
            int i4 = 2;
            int i5 = 1;
            if ((this.TypeMask & 512) != 0) {
                i4 = 1;
                i5 = 2;
            }
            short[] indices2 = this.Indices;
            Intrinsics.checkNotNull(indices2);
            int size4 = 0;
            for (int i22 = i - 2; size4 < i22; i22 = i22) {
                indices2[size4 * 3] = (short) (i - 1);
                indices2[(size4 * 3) + i4] = (short) size4;
                indices2[(size4 * 3) + i5] = (short) (size4 + 1);
                size4++;
                i4 = i4;
            }
            return true;
        }
    }

    private final boolean createSide(PrimVolume primVolume) {
        int i8;
        int i;
        int i2;
        int i3;
        int i4;
        float f2;
        int i14;
        boolean z = (this.TypeMask & 256) != 0;
        byte b = primVolume.getVolumeParams().SculptType;
        int i15 = (byte) (b & 7);
        boolean z2 = (b & 64) != 0;
        boolean z3 = (b & (-128)) != 0;
        boolean z4 = z2 ? !z3 : z3;
        Vector3Array vector3Array = primVolume.getMesh();
        ArrayList<LLVector3> arrayList = primVolume.getProfile().Profile;
        ArrayList<PrimPath.PathPoint> arrayList2 = primVolume.getPath().Path;
        int i6 = primVolume.getProfile().Total;
        int i5 = this.NumS;
        int i7 = this.NumT;
        int i9 = (i5 - 1) * (i7 - 1) * 6;
        resizeVertices(this.NumS * this.NumT);
        resizeIndices(i9);
        this.Edge = new int[i9];
        int[] edge = this.Edge;
        Intrinsics.checkNotNull(edge);
        short[] indices = this.Indices;
        Intrinsics.checkNotNull(indices);
        Vector3Array vector3Array2 = this.Positions;
        Intrinsics.checkNotNull(vector3Array2);
        Vector3Array vector3Array3 = this.Normals;
        Intrinsics.checkNotNull(vector3Array3);
        Vector2Array vector2Array = this.TexCoords;
        Intrinsics.checkNotNull(vector2Array);
        int i12 = (int) Math.floor(arrayList.get(this.BeginS).getZ());
        if ((this.TypeMask & 16) == 0 || (this.TypeMask & 256) == 0 || this.NumS <= 2) {
            i8 = this.NumS;
        } else {
            i8 = this.NumS / 2;
        }
        int i10 = this.BeginT;
        int i11 = 0;
        while (true) {
            int i13 = i10;
            int i16 = this.BeginT;
            Vector2Array vector2Array2 = vector2Array;
            if (i13 >= i16 + this.NumT) {
                break;
            }
            int[] edge2 = edge;
            int i17 = i6;
            short[] indices2 = indices;
            int floor = i12;
            boolean z5 = z4;
            Vector3Array vector3Array4 = vector3Array;
            float f = arrayList2.get(i13).TexT;
            int i18 = 0;
            int i19 = i11;
            while (i18 < i8) {
                if ((this.TypeMask & 4) != 0 || this.BeginS + i18 >= arrayList.size()) {
                    f2 = i18 != 0 ? 1.0f : 0.0f;
                } else if (!z) {
                    f2 = arrayList.get(this.BeginS + i18).getZ();
                    floor = floor;
                } else {
                    floor = floor;
                    f2 = arrayList.get(this.BeginS + i18).getZ() - floor;
                }
                float f2v = f2;
                if (z5) {
                    f2v = 1.0f - f2v;
                }
                int i20 = i17;
                if (this.BeginS + i18 >= i20) {
                    i14 = this.BeginS + i18 + ((i13 - 1) * i20);
                } else {
                    i14 = this.BeginS + i18 + (i20 * i13);
                }
                Vector3Array vector3Array5 = vector3Array3;
                Vector3Array vector3Array6 = vector3Array4;
                vector3Array2.set(i19, vector3Array6, i14);
                boolean z6 = z;
                Vector2Array vector2Array3 = vector2Array2;
                vector2Array3.set(i19, f2v, f);
                int b2 = i15;
                ArrayList<PrimPath.PathPoint> arrayList3 = arrayList2;
                /* BUILD 9.84 wedge fix: inner+flat faces duplicate
                 * each profile point (except the first) for flat
                 * shading, Firestorm LLVolumeFace::createSide. The
                 * recovered loop incremented the profile index i18
                 * twice and reset the write cursor i19 to i19+1,
                 * discarding the duplicate advance: each row wrote
                 * ~1/3 of its vertices compressed into the first
                 * slots, the full-width index grid then connected
                 * rows and the never-written zero tail, producing
                 * the diagonal wedge/fan triangles on hollow
                 * square/triangle-hole prims. Advance each counter
                 * exactly once: i18 by 1, i19 by 1 plus 1 more when
                 * the duplicate is written. Non-inner+flat faces
                 * take the same single advances as before. */
                i19++;
                if ((this.TypeMask & 16) != 0 && (this.TypeMask & 256) != 0
                        && this.NumS > 2 && i18 > 0) {
                    vector3Array2.set(i19, vector3Array6, i14);
                    vector2Array3.set(i19, f2v, f);
                    i19++;
                }
                i18++;
                i17 = i20;
                floor = floor;
                i15 = b2;
                arrayList2 = arrayList3;
                vector2Array2 = vector2Array3;
                z = z6;
                vector3Array4 = vector3Array6;
                vector3Array3 = vector3Array5;
            }
            Vector3Array vector3Array7 = vector3Array3;
            ArrayList<PrimPath.PathPoint> arrayList4 = arrayList2;
            Vector3Array vector3Array8 = vector3Array4;
            int i21 = i17;
            int floor2 = floor;
            float z7 = 1.0f;
            boolean z8 = z;
            int i22 = i19;
            Vector2Array vector2Array4 = vector2Array2;
            int b3 = i15;
            if ((this.TypeMask & 16) == 0 || (this.TypeMask & 256) == 0 || this.NumS <= 2) {
                i11 = i22;
            } else {
                int i111 = (this.TypeMask & 128) != 0 ? i8 - 1 : 0;
                int i112 = this.BeginS + i111 + (i21 * i13);
                if (this.BeginS + i111 < arrayList.size()) {
                    z7 = arrayList.get(this.BeginS + i111).getZ() - floor2;
                } else if (i111 == 0) {
                    z7 = 0.0f;
                }
                float f3 = z7;
                vector3Array2.set(i22, vector3Array8, i112);
                vector2Array4.set(i22, f3, f);
                i11 = i22 + 1;
            }
            i10 = i13 + 1;
            i6 = i21;
            vector3Array = vector3Array8;
            vector2Array = vector2Array4;
            i12 = floor2;
            z = z8;
            i15 = b3;
            vector3Array3 = vector3Array7;
            arrayList2 = arrayList4;
            edge = edge2;
            z4 = z5;
            indices = indices2;
        }
        LLVector3 lLVector3 = this.Extents[0];
        LLVector3 lLVector32 = this.Extents[1];
        vector3Array2.get(0, lLVector3);
        vector3Array2.get(0, lLVector32);
        vector3Array2.minMaxVector(lLVector3, lLVector32);
        this.Center = new LLVector3(lLVector3);
        LLVector3 lLVector4 = this.Center;
        Intrinsics.checkNotNull(lLVector4);
        lLVector4.add(lLVector32);
        LLVector3 lLVector5 = this.Center;
        Intrinsics.checkNotNull(lLVector5);
        lLVector5.mul(0.5f);
        int i113 = 0;
        int i114 = this.TypeMask;
        boolean z9 = (i114 & 256) != 0;
        int i23 = this.NumT - 1;
        int i115 = 0;
        int i116 = 0;
        while (true) {
            int i24 = i6;
            if (i116 >= i23) {
                break;
            }
            int i25 = this.NumS - 1;
            int i26 = i23;
            int i27 = 0;
            while (i27 < i25) {
                int i28 = i113 + 1;
                int i29 = i25;
                indices[i113] = (short) ((this.NumS * i116) + i27);
                int i210 = i28 + 1;
                boolean z10 = z4;
                indices[i28] = (short) (i27 + 1 + (this.NumS * (i116 + 1)));
                int i211 = i210 + 1;
                int floor3 = i12;
                int floor4 = this.NumS;
                indices[i210] = (short) ((floor4 * (i116 + 1)) + i27);
                int i212 = i211 + 1;
                indices[i211] = (short) ((this.NumS * i116) + i27);
                int i213 = i212 + 1;
                indices[i212] = (short) (i27 + 1 + (this.NumS * i116));
                i113 = i213 + 1;
                indices[i213] = (short) (i27 + 1 + (this.NumS * (i116 + 1)));
                int i214 = i115 + 1;
                edge[i115] = ((this.NumS - 1) * 2 * i116) + (i27 * 2) + 1;
                if (i116 < this.NumT - 2) {
                    edge[i214] = ((this.NumS - 1) * 2 * (i116 + 1)) + (i27 * 2) + 1;
                    i = i214 + 1;
                } else {
                    int i30 = this.NumT;
                    if (i30 <= 3 || primVolume.getPath().Open) {
                        edge[i214] = -1;
                        i = i214 + 1;
                    } else {
                        edge[i214] = (i27 * 2) + 1;
                        i = i214 + 1;
                    }
                }
                if (i27 > 0) {
                    edge[i] = ((((this.NumS - 1) * 2) * i116) + (i27 * 2)) - 1;
                    i2 = i + 1;
                } else if (!z9 && !primVolume.getPath().Open) {
                    edge[i] = ((this.NumS - 1) * 2 * i116) + ((this.NumS - 2) * 2) + 1;
                    i2 = i + 1;
                } else {
                    edge[i] = -1;
                    i2 = i + 1;
                }
                if (i116 > 0) {
                    int i31 = i2 + 1;
                    edge[i2] = ((this.NumS - 1) * 2 * (i116 - 1)) + (i27 * 2);
                    i3 = i31;
                } else {
                    int i32 = this.NumT;
                    if (i32 <= 3 || primVolume.getPath().Open) {
                        int i33 = i2 + 1;
                        edge[i2] = -1;
                        i3 = i33;
                    } else {
                        int i34 = i2 + 1;
                        int i35 = (this.NumS - 1) * 2;
                        int i36 = this.NumT;
                        edge[i2] = (i35 * (i36 - 2)) + (i27 * 2);
                        i3 = i34;
                    }
                }
                int i37 = this.NumS;
                if (i27 < i37 - 2) {
                    int i38 = i3 + 1;
                    i4 = i38;
                    int i39 = this.NumS;
                    edge[i3] = ((i39 - 1) * 2 * i116) + ((i27 + 1) * 2);
                } else if (z9 || primVolume.getPath().Open) {
                    int i40 = i3 + 1;
                    edge[i3] = -1;
                    i4 = i40;
                } else {
                    int i41 = i3 + 1;
                    edge[i3] = (this.NumS - 1) * 2 * i116;
                    i4 = i41;
                }
                i115 = i4 + 1;
                edge[i4] = ((this.NumS - 1) * 2 * i116) + (i27 * 2);
                i27++;
                i25 = i29;
                i12 = floor3;
                z4 = z10;
            }
            i116++;
            i6 = i24;
            i23 = i26;
        }
        Vector3Array vector3Array9 = this.Normals;
        Intrinsics.checkNotNull(vector3Array9);
        vector3Array9.clear();
        LLVector3[] lLVector3Arr = new LLVector3[3];
        for (int i42 = 0; i42 < 3; i42++) {
            lLVector3Arr[i42] = new LLVector3();
        }
        short[] sArr = new short[3];
        LLVector3 lLVector33 = new LLVector3();
        LLVector3 lLVector34 = new LLVector3();
        int i215 = 0;
        int i43 = 3;
        int i44 = this.NumIndices / 3;
        while (i215 < i44) {
            int i45 = i44;
            int i310 = 0;
            while (i310 < i43) {
                sArr[i310] = indices[(i215 * 3) + i310];
                vector3Array2.get(sArr[i310], lLVector3Arr[i310]);
                i310++;
                indices = indices;
                i43 = 3;
            }
            short[] indices3 = indices;
            lLVector33.setSub(lLVector3Arr[0], lLVector3Arr[1]);
            lLVector34.setSub(lLVector3Arr[0], lLVector3Arr[2]);
            lLVector33.setCross(lLVector34);
            for (int i311 = 0; i311 < 3; i311++) {
                Vector3Array vector3Array10 = this.Normals;
                Intrinsics.checkNotNull(vector3Array10);
                vector3Array10.add(sArr[i311], lLVector33);
            }
            Vector3Array vector3Array11 = this.Normals;
            Intrinsics.checkNotNull(vector3Array11);
            vector3Array11.add(sArr[(i215 & 1) + 1], lLVector33);
            i215++;
            i44 = i45;
            indices = indices3;
            i43 = 3;
        }
        LLVector3 lLVector35 = new LLVector3();
        LLVector3 lLVector36 = new LLVector3();
        LLVector3 lLVector37 = new LLVector3();
        vector3Array2.get(0, lLVector36);
        vector3Array2.get(this.NumS * (this.NumT - 2), lLVector37);
        lLVector35.setSub(lLVector36, lLVector37);
        boolean z11 = lLVector35.dot(lLVector35) < 1.0E-6f;
        vector3Array2.get(this.NumS - 1, lLVector36);
        vector3Array2.get(((this.NumS * (this.NumT - 2)) + this.NumS) - 1, lLVector37);
        lLVector35.setSub(lLVector36, lLVector37);
        boolean z12 = lLVector35.dot(lLVector35) < 1.0E-6f;
        if (i15 == 0) {
            if (!primVolume.getPath().Open) {
                int i312 = 0;
                int i46 = this.NumS;
                while (i312 < i46) {
                    vector3Array3.setAdd(i312, (this.NumS * (this.NumT - 1)) + i312);
                    i312++;
                    i46 = i46;
                    lLVector36 = lLVector36;
                }
            }
            if (!primVolume.getPath().Open && !z11) {
                int i313 = 0;
                int i47 = this.NumT;
                while (i313 < i47) {
                    vector3Array3.setAdd(this.NumS * i313, ((this.NumS * i313) + this.NumS) - 1);
                    i313++;
                    i47 = i47;
                    lLVector37 = lLVector37;
                }
            }
            if (primVolume.getPathType() != 32 || (primVolume.getProfileType() & Ascii.SI) != 5) {
                return true;
            }
            if (z11) {
                int i314 = 0;
                for (int i48 = this.NumT; i314 < i48; i48 = i48) {
                    vector3Array3.set(this.NumS * i314, 1.0f, 0.0f, 0.0f);
                    i314++;
                }
            }
            if (!z12) {
                return true;
            }
            int i315 = 0;
            for (int i49 = this.NumT; i315 < i49; i49 = i49) {
                vector3Array3.set(((this.NumS * i315) + this.NumS) - 1, -1.0f, 0.0f, 0.0f);
                i315++;
            }
            return true;
        }
        boolean z13 = i15 == 1;
        boolean z14 = i15 == 1 || i15 == 2 || i15 == 4;
        boolean z15 = i15 == 2;
        if (z13) {
            LLVector3 lLVector38 = new LLVector3();
            int i50 = this.NumS;
            for (int i316 = 0; i316 < i50; i316++) {
                vector3Array3.addToVector(i316, lLVector38);
            }
            int i51 = this.NumS;
            for (int i317 = 0; i317 < i51; i317++) {
                vector3Array3.set(i317, lLVector38);
            }
            lLVector38.set(0.0f, 0.0f, 0.0f);
            int i318 = 0;
            int i52 = this.NumS;
            while (i318 < i52) {
                vector3Array3.addToVector((this.NumS * (this.NumT - 1)) + i318, lLVector38);
                i318++;
                i52 = i52;
                z12 = z12;
            }
            int i319 = 0;
            for (int i53 = this.NumS; i319 < i53; i53 = i53) {
                vector3Array3.set((this.NumS * (this.NumT - 1)) + i319, lLVector38);
                i319++;
            }
        }
        if (z14) {
            int i410 = 0;
            int i54 = this.NumT;
            while (i410 < i54) {
                vector3Array3.setAdd(this.NumS * i410, ((this.NumS * i410) + this.NumS) - 1);
                i410++;
                z14 = z14;
            }
        }
        if (z15) {
            int i55 = this.NumS;
            for (int i411 = 0; i411 < i55; i411++) {
                vector3Array3.setAdd(i411, (this.NumS * (this.NumT - 1)) + i411);
            }
            return true;
        }
        return true;
    }

    private final boolean createUnCutCubeCap(PrimVolume primVolume) {
        Vector2Array texCoords;
        int i;
        int i2 = 0;
        Vector3Array vector3Array = primVolume.getMesh();
        ArrayList<LLVector3> arrayList = primVolume.getProfile().Profile;
        int i3 = primVolume.getProfile().Total;
        int size = primVolume.getPath().Path.size();
        int i4 = 4;
        int size2 = (arrayList.size() - 1) / 4;
        LLVector3 lLVector3 = this.Extents[0];
        LLVector3 lLVector32 = this.Extents[1];
        int i5 = (this.TypeMask & 512) != 0 ? (size - 1) * i3 : this.BeginS;
        VertexArray vertexArray = new VertexArray(4);
        LLVector3 lLVector33 = new LLVector3();
        Vector3Array vertices = vertexArray.getVertices();
        Vector2Array texCoords2 = vertexArray.getTexCoords();
        int i6 = 0;
        while (true) {
            int i7 = i6;
            if (i7 >= i4) {
                break;
            }
            ArrayList<LLVector3> arrayList2 = arrayList;
            Vector2Array texCoords3 = texCoords2;
            vertices.set(i7, vector3Array, (size2 * i7) + i5);
            texCoords3.set(i7, arrayList2.get(size2 * i7).getX() + 0.5f, 0.5f - arrayList2.get(size2 * i7).getY());
            i6 = i7 + 1;
            arrayList = arrayList2;
            texCoords2 = texCoords3;
            i2 = i2;
            i3 = i3;
            size = size;
            i4 = 4;
        }
        LLVector3 lLVector34 = new LLVector3();
        vertices.getSub(1, 0, lLVector33);
        vertices.getSub(2, 1, lLVector34);
        lLVector33.setCross(lLVector34);
        lLVector33.normVec();
        if ((this.TypeMask & 512) == 0) {
            lLVector33.mul(-1.0f);
        } else {
            texCoords2.swap(0, 3);
            texCoords2.swap(1, 2);
        }
        resizeVertices((size2 + 1) * (size2 + 1));
        Vector3Array vector3Array2 = this.Positions;
        Intrinsics.checkNotNull(vector3Array2);
        int i8 = 0;
        LLVector3 lLVector35 = new LLVector3();
        LLVector3 lLVector36 = new LLVector3();
        LLVector2 lLVector2 = new LLVector2();
        LLVector2 lLVector22 = new LLVector2();
        int i9 = 0;
        while (true) {
            int i10 = i9;
            int i11 = i3;
            int size3 = size;
            if (i10 >= size2 + 1) {
                break;
            }
            Vector2Array texCoords4 = texCoords2;
            LLVector3 lLVector37 = lLVector34;
            Vector3Array vertices2 = vertices;
            LLVector3 lLVector38 = lLVector33;
            int i12 = 0;
            int i13 = i8;
            while (i12 < size2 + 1) {
                int i14 = i12;
                VertexArray vertexArray2 = this.vertexArray;
                Intrinsics.checkNotNull(vertexArray2);
                Vector3Array vertices3 = vertices2;
                ArrayList<LLVector3> arrayList3 = arrayList;
                LLVector3 lLVector39 = lLVector38;
                vertexArray2.LerpPlanarVertex(i13, vertexArray, 0, vertexArray, 1, vertexArray, 3, (float) i10 / size2, (float) i14 / size2, lLVector35, lLVector36, lLVector2, lLVector22);
                VertexArray vertexArray3 = this.vertexArray;
                Intrinsics.checkNotNull(vertexArray3);
                vertexArray3.getNormals().set(i13, lLVector39);
                if (i10 == 0 && i14 == 0) {
                    vector3Array2.get(i13, lLVector3);
                    vector3Array2.get(i13, lLVector32);
                } else {
                    vector3Array2.minMaxVector(i13, lLVector3, lLVector32);
                }
                i13++;
                lLVector38 = lLVector39;
                vertices2 = vertices3;
                i12 = i14 + 1;
                arrayList = arrayList3;
            }
            i9 = i10 + 1;
            lLVector33 = lLVector38;
            vertices = vertices2;
            i8 = i13;
            texCoords2 = texCoords4;
            lLVector34 = lLVector37;
            i3 = i11;
            size = size3;
            arrayList = arrayList;
        }
        this.Center = new LLVector3(lLVector3);
        LLVector3 lLVector4 = this.Center;
        Intrinsics.checkNotNull(lLVector4);
        lLVector4.add(lLVector32);
        LLVector3 lLVector5 = this.Center;
        Intrinsics.checkNotNull(lLVector5);
        lLVector5.mul(0.5f);
        resizeIndices(size2 * size2 * 6);
        short[] sArr = this.Indices;
        Intrinsics.checkNotNull(sArr);
        int i15 = size2 + 1 + 1;
        short[] sArr2 = {0, 1, (short) (size2 + 1 + 1), (short) i15, (short) (size2 + 1), 0};
        int i16 = 0;
        int i17 = 0;
        while (true) {
            int i18 = i17;
            if (i18 >= size2) {
                return true;
            }
            int i19 = 0;
            while (i19 < size2) {
                int i110 = i17;
                int i111 = this.TypeMask;
                if ((i111 & 512) != 0) {
                    int i20 = i16;
                    int i112 = 5;
                    while (i112 >= 0) {
                        sArr[i20] = (short) (((size2 + 1) * i19) + i18 + sArr2[i112]);
                        i112--;
                        i20++;
                        texCoords2 = texCoords2;
                    }
                    texCoords = texCoords2;
                    i = i20;
                } else {
                    texCoords = texCoords2;
                    int i21 = i16;
                    int i113 = 0;
                    while (true) {
                        int i114 = i16;
                        if (i113 >= 6) {
                            break;
                        }
                        sArr[i21] = (short) (((size2 + 1) * i19) + i18 + sArr2[i113]);
                        i113++;
                        i21++;
                        i16 = i114;
                    }
                    i = i21;
                }
                i19++;
                i16 = i;
                i17 = i110;
                texCoords2 = texCoords;
            }
            i17 = i18 + 1;
        }
    }

    private final void resizeIndices(int i) {
        if (i != this.NumIndices) {
            if (i != 0) {
                this.Indices = new short[i];
            } else {
                this.Indices = null;
            }
            this.NumIndices = i;
        }
    }

    private final void resizeVertices(int i) {
        if (this.NumVertices != i) {
            if (i != 0) {
                this.vertexArray = new VertexArray(i);
                VertexArray vertexArray = this.vertexArray;
                Intrinsics.checkNotNull(vertexArray);
                this.Positions = vertexArray.getVertices();
                VertexArray vertexArray2 = this.vertexArray;
                Intrinsics.checkNotNull(vertexArray2);
                this.Normals = vertexArray2.getNormals();
                VertexArray vertexArray3 = this.vertexArray;
                Intrinsics.checkNotNull(vertexArray3);
                this.TexCoords = vertexArray3.getTexCoords();
            } else {
                this.Positions = null;
                this.Normals = null;
                this.TexCoords = null;
                this.vertexArray = null;
            }
            this.NumVertices = i;
        }
    }

    public final boolean create(PrimVolume primVolume) {
        boolean created;
        Intrinsics.checkNotNullParameter(primVolume, "primVolume");
        if ((this.TypeMask & 2) != 0) {
            created = createCap(primVolume);
        } else if ((this.TypeMask & 4) == 0 && (this.TypeMask & 8) == 0) {
            created = false;
        } else {
            created = createSide(primVolume);
        }
        if (created) {
            this.TexCoordExtents[0] = new LLVector2(1.0f, 1.0f);
            this.TexCoordExtents[1] = new LLVector2(0.0f, 0.0f);
            Vector2Array vector2Array = this.TexCoords;
            Intrinsics.checkNotNull(vector2Array);
            vector2Array.minMaxVector(this.TexCoordExtents[0], this.TexCoordExtents[1]);
            this.TexCoordExtents[0].setX(Math.max(0.0f, this.TexCoordExtents[0].getX()));
            this.TexCoordExtents[0].setY(Math.max(0.0f, this.TexCoordExtents[0].getY()));
            this.TexCoordExtents[1].setX(Math.min(1.0f, this.TexCoordExtents[1].getX()));
            this.TexCoordExtents[1].setY(Math.min(1.0f, this.TexCoordExtents[1].getY()));
        }
        return created;
    }
}
