package com.lumiyaviewer.lumiya.slproto.prims;

import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.render.GLTexture;
import com.lumiyaviewer.lumiya.slproto.types.LLQuaternion;
import com.lumiyaviewer.lumiya.slproto.types.LLVector2;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import com.lumiyaviewer.lumiya.slproto.types.Vector3Array;
import java.util.ArrayList;
import java.util.Iterator;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: PrimVolume.kt */
/* JADX INFO: loaded from: classes19.dex */
@Metadata(d1 = {"\u0000h\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0007\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\u0002\n\u0002\b\u0003\n\u0002\u0010\u0005\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\b\b\b\u0016\u0018\u0000 =2\u00020\u0001:\u0001=B\u0005¢\u0006\u0002\u0010\u0002J\b\u0010*\u001a\u00020+H\u0002J\b\u0010,\u001a\u00020\bH\u0002J\b\u0010-\u001a\u00020\u0006H\u0002J\u0006\u0010.\u001a\u00020/J\u0006\u00100\u001a\u00020/J2\u00101\u001a\u00020\b2\u0006\u00102\u001a\u00020\u00062\u0006\u00103\u001a\u00020\u00062\u0006\u00104\u001a\u00020\u00062\b\u00105\u001a\u0004\u0018\u0001062\u0006\u00107\u001a\u00020\u0006H\u0002J0\u00108\u001a\u00020+2\u0006\u00102\u001a\u00020\u00062\u0006\u00103\u001a\u00020\u00062\u0006\u00104\u001a\u00020\u00062\u0006\u00105\u001a\u0002062\u0006\u00109\u001a\u00020/H\u0002J \u0010:\u001a\u00020+2\u0006\u00102\u001a\u00020\u00062\u0006\u00103\u001a\u00020\u00062\u0006\u0010;\u001a\u00020\u0004H\u0002J\u0010\u0010<\u001a\u00020\u00062\u0006\u0010;\u001a\u00020\u0004H\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\t\u001a\u0004\u0018\u00010\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\u000b\u001a\u00020\fX\u0086.¢\u0006\u000e\n\u0000\u001a\u0004\b\r\u0010\u000e\"\u0004\b\u000f\u0010\u0010R\u001a\u0010\u0011\u001a\u00020\u0012X\u0086.¢\u0006\u000e\n\u0000\u001a\u0004\b\u0013\u0010\u0014\"\u0004\b\u0015\u0010\u0016R\u001a\u0010\u0017\u001a\u00020\u0018X\u0086.¢\u0006\u000e\n\u0000\u001a\u0004\b\u0019\u0010\u001a\"\u0004\b\u001b\u0010\u001cR\u000e\u0010\u001d\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001e\u001a\u00020\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u0018\u0010\u001f\u001a\b\u0012\u0004\u0012\u00020!0 8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\"\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010#\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010$\u001a\u00020%X\u0086.¢\u0006\u000e\n\u0000\u001a\u0004\b&\u0010'\"\u0004\b(\u0010)¨\u0006>"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/prims/PrimVolume;", "", "()V", "Detail", "", "FaceMask", "", "GenerateSingleFace", "", "LODScaleBias", "Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;", "Mesh", "Lcom/lumiyaviewer/lumiya/slproto/types/Vector3Array;", "getMesh", "()Lcom/lumiyaviewer/lumiya/slproto/types/Vector3Array;", "setMesh", "(Lcom/lumiyaviewer/lumiya/slproto/types/Vector3Array;)V", "Path", "Lcom/lumiyaviewer/lumiya/slproto/prims/PrimPath;", "getPath", "()Lcom/lumiyaviewer/lumiya/slproto/prims/PrimPath;", "setPath", "(Lcom/lumiyaviewer/lumiya/slproto/prims/PrimPath;)V", "Profile", "Lcom/lumiyaviewer/lumiya/slproto/prims/PrimProfile;", "getProfile", "()Lcom/lumiyaviewer/lumiya/slproto/prims/PrimProfile;", "setProfile", "(Lcom/lumiyaviewer/lumiya/slproto/prims/PrimProfile;)V", "SculptLevel", "Unique", "VolumeFaces", "Ljava/util/ArrayList;", "Lcom/lumiyaviewer/lumiya/slproto/prims/PrimVolumeFace;", "sculptRequestedS", "sculptRequestedT", "volumeParams", "Lcom/lumiyaviewer/lumiya/slproto/prims/PrimVolumeParams;", "getVolumeParams", "()Lcom/lumiyaviewer/lumiya/slproto/prims/PrimVolumeParams;", "setVolumeParams", "(Lcom/lumiyaviewer/lumiya/slproto/prims/PrimVolumeParams;)V", "createVolumeFaces", "", "generate", "getNumFaces", "getPathType", "", "getProfileType", "sculpt", "i", "i2", "i3", "gLTexture", "Lcom/lumiyaviewer/lumiya/render/GLTexture;", "i4In", "sculptGenerateMapVertices", "b", "sculpt_calc_mesh_resolution", "f", "sculpt_sides", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class PrimVolume {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final int FLEXI_PATH_REZ = 16;
    private static final int SCULPT_REZ_1 = 6;
    private static final int SCULPT_REZ_2 = 8;
    private static final int SCULPT_REZ_3 = 16;
    private static final int SCULPT_REZ_4 = 32;
    private float Detail;
    private int FaceMask;
    private boolean GenerateSingleFace;
    private LLVector3 LODScaleBias;
    public Vector3Array Mesh;
    public PrimPath Path;
    public PrimProfile Profile;
    private int SculptLevel;
    private boolean Unique;
    public ArrayList<PrimVolumeFace> VolumeFaces = new ArrayList<>();
    private int sculptRequestedS;
    private int sculptRequestedT;
    public PrimVolumeParams volumeParams;

    @JvmStatic
    public static final PrimVolume create(PrimVolumeParams primVolumeParams, float f, boolean z, boolean z2, GLTexture gLTexture) {
        return INSTANCE.create(primVolumeParams, f, z, z2, gLTexture);
    }

    public final Vector3Array getMesh() {
        Vector3Array vector3Array = this.Mesh;
        if (vector3Array != null) {
            return vector3Array;
        }
        Intrinsics.throwUninitializedPropertyAccessException("Mesh");
        return null;
    }

    public final void setMesh(Vector3Array vector3Array) {
        Intrinsics.checkNotNullParameter(vector3Array, "<set-?>");
        this.Mesh = vector3Array;
    }

    public final PrimPath getPath() {
        PrimPath primPath = this.Path;
        if (primPath != null) {
            return primPath;
        }
        Intrinsics.throwUninitializedPropertyAccessException("Path");
        return null;
    }

    public final void setPath(PrimPath primPath) {
        Intrinsics.checkNotNullParameter(primPath, "<set-?>");
        this.Path = primPath;
    }

    public final PrimProfile getProfile() {
        PrimProfile primProfile = this.Profile;
        if (primProfile != null) {
            return primProfile;
        }
        Intrinsics.throwUninitializedPropertyAccessException("Profile");
        return null;
    }

    public final void setProfile(PrimProfile primProfile) {
        Intrinsics.checkNotNullParameter(primProfile, "<set-?>");
        this.Profile = primProfile;
    }

    public final PrimVolumeParams getVolumeParams() {
        PrimVolumeParams primVolumeParams = this.volumeParams;
        if (primVolumeParams != null) {
            return primVolumeParams;
        }
        Intrinsics.throwUninitializedPropertyAccessException("volumeParams");
        return null;
    }

    public final void setVolumeParams(PrimVolumeParams primVolumeParams) {
        Intrinsics.checkNotNullParameter(primVolumeParams, "<set-?>");
        this.volumeParams = primVolumeParams;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void createVolumeFaces() {
        if (this.GenerateSingleFace) {
            return;
        }
        int numFaces = getNumFaces();
        this.VolumeFaces.ensureCapacity(numFaces);
        for (int i = 0; i < numFaces; i++) {
            PrimVolumeFace primVolumeFace = new PrimVolumeFace();
            PrimProfile.Face face = getProfile().Faces.get(i);
            Intrinsics.checkNotNullExpressionValue(face, "get(...)");
            PrimProfile.Face face2 = face;
            primVolumeFace.BeginS = face2.Index;
            primVolumeFace.NumS = face2.Count;
            primVolumeFace.BeginT = 0;
            primVolumeFace.NumT = getPath().Path.size();
            primVolumeFace.ID = i;
            PrimProfileParams primProfileParams = getVolumeParams().ProfileParams;
            Intrinsics.checkNotNull(primProfileParams);
            if (primProfileParams.Hollow > 0.0f) {
                primVolumeFace.TypeMask |= 64;
            }
            if (getProfile().Open) {
                primVolumeFace.TypeMask |= 128;
            }
            if (face2.Cap) {
                primVolumeFace.TypeMask |= 2;
                if (face2.FaceID == 1) {
                    primVolumeFace.TypeMask |= 512;
                } else {
                    primVolumeFace.TypeMask |= 1024;
                }
            } else if ((face2.FaceID & 24) != 0) {
                primVolumeFace.TypeMask |= 260;
            } else {
                primVolumeFace.TypeMask |= 8;
                if (face2.Flat) {
                    primVolumeFace.TypeMask |= 256;
                }
                if ((face2.FaceID & 4) != 0) {
                    primVolumeFace.TypeMask |= 16;
                    if (face2.Flat && primVolumeFace.NumS > 2) {
                        primVolumeFace.NumS *= 2;
                    }
                } else {
                    primVolumeFace.TypeMask |= 32;
                }
            }
            this.VolumeFaces.add(primVolumeFace);
        }
        Iterator<PrimVolumeFace> it = this.VolumeFaces.iterator();
        while (it.hasNext()) {
            it.next().create(this);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Code duplicated, block: B:14:0x0045  */
    /* JADX WARN: Code duplicated, block: B:16:0x0052  */
    /* JADX WARN: Code duplicated, block: B:18:0x005f  */
    /* JADX WARN: Code duplicated, block: B:20:0x006d  */
    /* JADX WARN: Code duplicated, block: B:22:0x007b  */
    public final boolean generate() {
        int i;
        PrimProfileParams primProfileParams;
        PrimProfileParams primProfileParams2;
        PrimProfileParams primProfileParams3;
        PrimProfileParams primProfileParams4;
        int i2 = (int) (this.Detail * 0.66f);
        PrimPathParams primPathParams = getVolumeParams().PathParams;
        Intrinsics.checkNotNull(primPathParams);
        if (primPathParams.CurveType == 16) {
            PrimPathParams primPathParams2 = getVolumeParams().PathParams;
            Intrinsics.checkNotNull(primPathParams2);
            if (primPathParams2.ScaleX == 1.0f) {
                PrimPathParams primPathParams3 = getVolumeParams().PathParams;
                Intrinsics.checkNotNull(primPathParams3);
                if (!(primPathParams3.ScaleY == 1.0f)) {
                    primProfileParams = getVolumeParams().ProfileParams;
                    Intrinsics.checkNotNull(primProfileParams);
                    if (primProfileParams.CurveType != 1) {
                        primProfileParams2 = getVolumeParams().ProfileParams;
                        Intrinsics.checkNotNull(primProfileParams2);
                        if (primProfileParams2.CurveType != 2) {
                            primProfileParams3 = getVolumeParams().ProfileParams;
                            Intrinsics.checkNotNull(primProfileParams3);
                            if (primProfileParams3.CurveType != 3) {
                                primProfileParams4 = getVolumeParams().ProfileParams;
                                Intrinsics.checkNotNull(primProfileParams4);
                                if (primProfileParams4.CurveType == 4) {
                                    i2 = 0;
                                }
                            } else {
                                i2 = 0;
                            }
                        } else {
                            i2 = 0;
                        }
                    } else {
                        i2 = 0;
                    }
                }
            } else {
                primProfileParams = getVolumeParams().ProfileParams;
                Intrinsics.checkNotNull(primProfileParams);
                if (primProfileParams.CurveType != 1) {
                    primProfileParams2 = getVolumeParams().ProfileParams;
                    Intrinsics.checkNotNull(primProfileParams2);
                    if (primProfileParams2.CurveType != 2) {
                        primProfileParams3 = getVolumeParams().ProfileParams;
                        Intrinsics.checkNotNull(primProfileParams3);
                        if (primProfileParams3.CurveType != 3) {
                            primProfileParams4 = getVolumeParams().ProfileParams;
                            Intrinsics.checkNotNull(primProfileParams4);
                            if (primProfileParams4.CurveType == 4) {
                                i2 = 0;
                            }
                        } else {
                            i2 = 0;
                        }
                    } else {
                        i2 = 0;
                    }
                } else {
                    i2 = 0;
                }
            }
        }
        LLVector3 lLVector3 = this.LODScaleBias;
        Intrinsics.checkNotNull(lLVector3);
        lLVector3.set(0.5f, 0.5f, 0.5f);
        float f = this.Detail;
        float f2 = this.Detail;
        PrimPathParams primPathParams4 = getVolumeParams().PathParams;
        Intrinsics.checkNotNull(primPathParams4);
        byte b = primPathParams4.CurveType;
        PrimProfileParams primProfileParams5 = getVolumeParams().ProfileParams;
        Intrinsics.checkNotNull(primProfileParams5);
        byte b2 = primProfileParams5.CurveType;
        if (b == 16 && b2 == 0) {
            LLVector3 lLVector4 = this.LODScaleBias;
            Intrinsics.checkNotNull(lLVector4);
            lLVector4.set(0.6f, 0.6f, 0.0f);
        } else if (b == 32) {
            LLVector3 lLVector5 = this.LODScaleBias;
            Intrinsics.checkNotNull(lLVector5);
            lLVector5.set(0.6f, 0.6f, 0.6f);
        }
        PrimPath path = getPath();
        PrimPathParams primPathParams5 = getVolumeParams().PathParams;
        Intrinsics.checkNotNull(primPathParams5);
        if (getVolumeParams().isFlexible()) {
            PrimFlexibleParams primFlexibleParams = getVolumeParams().FlexiParams;
            Intrinsics.checkNotNull(primFlexibleParams);
            i = primFlexibleParams.NumFlexiSections - 2;
        } else {
            i = i2;
        }
        float f3 = 0.0f;
        boolean generate = path.generate(primPathParams5, f2, i, false, 0);
        PrimProfile profile = getProfile();
        PrimProfileParams primProfileParams6 = getVolumeParams().ProfileParams;
        Intrinsics.checkNotNull(primProfileParams6);
        boolean generate2 = profile.generate(primProfileParams6, getPath().Open, f, i2, false, 0);
        if (!generate && !generate2) {
            return false;
        }
        int size = getPath().Path.size();
        int size2 = getProfile().Profile.size();
        setMesh(new Vector3Array(size2 * size));
        int i3 = 0;
        while (i3 < size) {
            LLVector2 lLVector2 = getPath().Path.get(i3).scale;
            LLQuaternion lLQuaternion = getPath().Path.get(i3).rot;
            int i4 = 0;
            while (i4 < size2) {
                int i5 = (i3 * size2) + i4;
                getMesh().set(i5, getProfile().Profile.get(i4).getX() * lLVector2.getX(), getProfile().Profile.get(i4).getY() * lLVector2.getY(), 0.0f);
                getMesh().mul(i5, lLQuaternion);
                getMesh().add(i5, getPath().Path.get(i3).pos);
                i4++;
                f3 = 0.0f;
                i2 = i2;
                f = f;
            }
            i3++;
            f = f;
        }
        for (PrimProfile.Face face : getProfile().Faces) {
            this.FaceMask = face.FaceID | this.FaceMask;
        }
        return true;
    }

    private final int getNumFaces() {
        return getProfile().Faces.size();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final boolean sculpt(int i, int i2, int i3, GLTexture gLTexture, int i4In) {
        int i4;
        boolean z;
        int size;
        byte b = getVolumeParams().SculptType;
        if (i != 0 && i2 != 0) {
            if (i3 >= 3 && gLTexture != null) {
                i4 = i4In;
                z = false;
            } else {
                i4 = -1;
                z = true;
            }
            sculpt_calc_mesh_resolution(i, i2, this.Detail);
            PrimPath path = getPath();
            PrimPathParams primPathParams = getVolumeParams().PathParams;
            Intrinsics.checkNotNull(primPathParams);
            path.generate(primPathParams, this.Detail, 0, true, this.sculptRequestedS);
            PrimProfile profile = getProfile();
            PrimProfileParams primProfileParams = getVolumeParams().ProfileParams;
            Intrinsics.checkNotNull(primProfileParams);
            profile.generate(primProfileParams, getPath().Open, this.Detail, 0, true, this.sculptRequestedT);
            size = getPath().Path.size();
            int size2 = getProfile().Profile.size();
            if (size != 0 && size2 != 0) {
                setMesh(new Vector3Array(size * size2));
                if (z) {
                    return false;
                }
                try {
                    Intrinsics.checkNotNull(gLTexture);
                    sculptGenerateMapVertices(i, i2, i3, gLTexture, b);
                    int i5 = 0;
                    while (true) {
                        int i6 = i5;
                        if (i6 < getProfile().Faces.size()) {
                            this.FaceMask = getProfile().Faces.get(i6).FaceID | this.FaceMask;
                            i5 = i6 + 1;
                        } else {
                            this.SculptLevel = i4;
                            this.VolumeFaces.clear();
                            createVolumeFaces();
                            return true;
                        }
                    }
                } catch (IndexOutOfBoundsException e) {
                    return false;
                }
            } else {
                return false;
            }
        }
        i4 = -1;
        z = true;
        sculpt_calc_mesh_resolution(i, i2, this.Detail);
        PrimPath path2 = getPath();
        PrimPathParams primPathParams2 = getVolumeParams().PathParams;
        Intrinsics.checkNotNull(primPathParams2);
        path2.generate(primPathParams2, this.Detail, 0, true, this.sculptRequestedS);
        PrimProfile profile2 = getProfile();
        PrimProfileParams primProfileParams2 = getVolumeParams().ProfileParams;
        Intrinsics.checkNotNull(primProfileParams2);
        profile2.generate(primProfileParams2, getPath().Open, this.Detail, 0, true, this.sculptRequestedT);
        size = getPath().Path.size();
        int size3 = getProfile().Profile.size();
        if (size == 0) {
        }
        return false;
    }

    private final void sculptGenerateMapVertices(int i, int i2, int i3, GLTexture gLTexture, byte b) {
        boolean z3;
        byte b2 = (byte) (b & 7);
        byte b3 = 1;
        boolean z = (b & 64) != 0;
        boolean z2 = (b & (-128)) != 0;
        if (z) {
            z3 = !z2;
        } else {
            z3 = z2;
        }
        int size = getPath().Path.size();
        int size2 = getProfile().Profile.size();
        int i4 = 0;
        int i5 = 0;
        while (i4 < size) {
            int i6 = 0;
            while (i6 < size2) {
                int i7 = i6 + i5;
                // BUILD 9.13: float sampling coordinates, as in the
                // reference viewer (LLVolume::sculptGenerateMapVertices:
                // (F32)reversed_t/(sizeT-1) * sculpt_width). The recovered
                // code divided ints first, so every column but the last
                // sampled sculpt-map x=0 and every row but the last y=0:
                // the whole sculpt collapsed onto one map column/row and
                // rendered as a degenerate sliver or nothing.
                int i8 = (int) (((float) (z3 ? (size2 - i6) - b3 : i6) / (float) (size2 - 1)) * (float) i);
                int i9 = (int) (((float) i4 / (float) (size - 1)) * (float) i2);
                if (i9 == 0 && b2 == b3) {
                    i8 = i / 2;
                }
                if (i9 == i2) {
                    i9 = b2 == 2 ? 0 : i2 - 1;
                    if (b2 == b3) {
                        i8 = i / 2;
                    }
                }
                if (i8 == i) {
                    i8 = (b2 == b3 || b2 == 2 || b2 == 4) ? 0 : i - 1;
                }
                if (i8 <= 0) {
                    i8 = 0;
                }
                if (i8 >= i) {
                    i8 = i - 1;
                }
                if (i9 <= 0) {
                    i9 = 0;
                }
                if (i9 >= i2) {
                    i9 = i2 - 1;
                }
                int rgb = gLTexture.getRGB(((i9 * i) + i8) * i3);
                float f = (((rgb >> 16) & 255) / 255.0f) - 0.5f;
                float f2 = (((rgb >> 8) & 255) / 255.0f) - 0.5f;
                byte b4 = b2;
                float f3 = ((rgb & 255) / 255.0f) - 0.5f;
                if (z2) {
                    f *= -1.0f;
                }
                getMesh().set(i7, f, f2, f3);
                i6++;
                i = i;
                i2 = i2;
                z = z;
                b2 = b4;
                b3 = 1;
            }
            i4++;
            i5 += size2;
            b3 = 1;
        }
    }

    private final void sculpt_calc_mesh_resolution(int i, int i2, float f) {
        int pow = (int) Math.pow(sculpt_sides(f), 2.0d);
        int i3 = (i * i2) / 4;
        int min = i3 > 0 ? Math.min(pow, i3) : pow;
        // BUILD 9.13: aspect ratio as float (reference
        // sculpt_calc_mesh_resolution: ratio = (F32)width/(F32)height);
        // integer i/i2 truncated non-integer aspects to 1.
        float ratio = (i == 0 || i2 == 0) ? 1.0f : (float) i / (float) i2;
        int max = Math.max(min / Math.max((int) Math.sqrt(min / ratio), 4), 4);
        this.sculptRequestedS = min / max;
        this.sculptRequestedT = max;
    }

    private final int sculpt_sides(float f) {
        if (f <= 1.0d) {
            return 6;
        }
        if (f <= 2.0d) {
            return 8;
        }
        return ((double) f) <= 3.0d ? 16 : 32;
    }

    public final byte getPathType() {
        PrimPathParams primPathParams = getVolumeParams().PathParams;
        Intrinsics.checkNotNull(primPathParams);
        return primPathParams.CurveType;
    }

    public final byte getProfileType() {
        PrimProfileParams primProfileParams = getVolumeParams().ProfileParams;
        Intrinsics.checkNotNull(primProfileParams);
        return primProfileParams.CurveType;
    }

    /* JADX INFO: compiled from: PrimVolume.kt */
    @Metadata(d1 = {"\u00004\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0007\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J4\u0010\t\u001a\u0004\u0018\u00010\n2\u0006\u0010\u000b\u001a\u00020\f2\u0006\u0010\r\u001a\u00020\u000e2\u0006\u0010\u000f\u001a\u00020\u00102\u0006\u0010\u0011\u001a\u00020\u00102\b\u0010\u0012\u001a\u0004\u0018\u00010\u0013H\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000¨\u0006\u0014"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/prims/PrimVolume$Companion;", "", "()V", "FLEXI_PATH_REZ", "", "SCULPT_REZ_1", "SCULPT_REZ_2", "SCULPT_REZ_3", "SCULPT_REZ_4", "create", "Lcom/lumiyaviewer/lumiya/slproto/prims/PrimVolume;", "primVolumeParams", "Lcom/lumiyaviewer/lumiya/slproto/prims/PrimVolumeParams;", "f", "", "z", "", "z2", "gLTexture", "Lcom/lumiyaviewer/lumiya/render/GLTexture;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final PrimVolume create(PrimVolumeParams primVolumeParams, float f, boolean z, boolean z2, GLTexture gLTexture) {
            Intrinsics.checkNotNullParameter(primVolumeParams, "primVolumeParams");
            if (primVolumeParams.isSculpt()) {
                if (gLTexture == null) {
                    return null;
                }
                Debug.Log("Sculpt: using sculpt texture " + primVolumeParams.SculptID);
            }
            PrimVolume primVolume = new PrimVolume();
            primVolume.setVolumeParams(primVolumeParams);
            primVolume.Detail = f;
            primVolume.GenerateSingleFace = z;
            primVolume.Unique = z2;
            primVolume.setPath(new PrimPath());
            primVolume.setProfile(new PrimProfile());
            primVolume.FaceMask = 0;
            primVolume.LODScaleBias = new LLVector3(1.0f, 1.0f, 1.0f);
            if (!primVolumeParams.isSculpt()) {
                primVolume.generate();
                primVolume.createVolumeFaces();
                return primVolume;
            }
            Intrinsics.checkNotNull(gLTexture);
            if (primVolume.sculpt(gLTexture.getWidth(), gLTexture.getHeight(), gLTexture.getNumComponents(), gLTexture, 1)) {
                return primVolume;
            }
            return null;
        }
    }
}
