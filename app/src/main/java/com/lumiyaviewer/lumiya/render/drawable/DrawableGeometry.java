package com.lumiyaviewer.lumiya.render.drawable;

import android.opengl.GLES30;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.openjpeg.OpenJPEG;
import com.lumiyaviewer.lumiya.render.RenderContext;
import com.lumiyaviewer.lumiya.render.avatar.AvatarSkeleton;
import com.lumiyaviewer.lumiya.render.backend.LegacyGlesBackend;
import com.lumiyaviewer.lumiya.render.glres.GLCleanable;
import com.lumiyaviewer.lumiya.render.glres.buffers.GLLoadableBuffer;
import com.lumiyaviewer.lumiya.render.glres.buffers.GLVertexArrayObject;
import com.lumiyaviewer.lumiya.render.picking.GLRayTrace;
import com.lumiyaviewer.lumiya.render.picking.IntersectInfo;
import com.lumiyaviewer.lumiya.render.shaders.InstancedPrimProgram;
import com.lumiyaviewer.lumiya.render.shaders.PrimProgram;
import com.lumiyaviewer.lumiya.render.spatial.LodTier;
import com.lumiyaviewer.lumiya.render.shaders.RiggedMeshProgram;
import com.lumiyaviewer.lumiya.render.shaders.RiggedMeshProgram30;
import com.lumiyaviewer.lumiya.slproto.mesh.MeshData;
import com.lumiyaviewer.lumiya.slproto.mesh.MeshFace;
import com.lumiyaviewer.lumiya.slproto.mesh.MeshJointTranslations;
import com.lumiyaviewer.lumiya.slproto.prims.PrimFlexibleInfo;
import com.lumiyaviewer.lumiya.slproto.prims.PrimVolume;
import com.lumiyaviewer.lumiya.slproto.prims.PrimVolumeFace;
import com.lumiyaviewer.lumiya.slproto.prims.PrimVolumeParams;
import com.lumiyaviewer.lumiya.slproto.types.LLVector2;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import com.lumiyaviewer.lumiya.slproto.types.LLVector4;
import com.lumiyaviewer.lumiya.slproto.types.VertexArray;
import com.lumiyaviewer.lumiya.utils.CreateFailureException;
import com.lumiyaviewer.rawbuffers.DirectByteBuffer;
import kotlin.Metadata;
import kotlin.UShort;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: DrawableGeometry.kt */
/* JADX INFO: loaded from: classes8.dex */
@Metadata(d1 = {"\u0000v\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0015\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\t\n\u0002\u0010\u000b\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u000b\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\b\u0018\u00002\u00020\u0001B\u000f\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004B\u0019\b\u0016\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\b\u0010\u0007\u001a\u0004\u0018\u00010\b¢\u0006\u0002\u0010\tJ\u000e\u0010 \u001a\u00020!2\u0006\u0010\"\u001a\u00020#J\u0018\u0010$\u001a\u00020\u00102\u0006\u0010%\u001a\u00020&2\b\u0010'\u001a\u0004\u0018\u00010(J\u000e\u0010)\u001a\u00020\u00102\u0006\u0010%\u001a\u00020&J\u000e\u0010*\u001a\u00020!2\u0006\u0010%\u001a\u00020&J\b\u0010+\u001a\u00020!H\u0016J\u000e\u0010,\u001a\u00020!2\u0006\u0010%\u001a\u00020&J\u000e\u0010-\u001a\u00020!2\u0006\u0010%\u001a\u00020&J\u001e\u0010.\u001a\u00020!2\u0006\u0010%\u001a\u00020&2\u0006\u0010/\u001a\u00020\u000b2\u0006\u00100\u001a\u00020\u0010J\u0016\u00101\u001a\u00020!2\u0006\u0010%\u001a\u00020&2\u0006\u0010/\u001a\u00020\u000bJ\u0016\u00102\u001a\u00020!2\u0006\u0010%\u001a\u00020&2\u0006\u0010/\u001a\u00020\u000bJ\u0018\u00103\u001a\u0004\u0018\u0001042\u0006\u00105\u001a\u0002062\u0006\u00107\u001a\u000206J\u0016\u00108\u001a\u00020\u001a2\u0006\u0010%\u001a\u00020&2\u0006\u00109\u001a\u00020:J\u0006\u0010;\u001a\u00020\u000bJ\u000e\u0010<\u001a\u00020\u000b2\u0006\u0010/\u001a\u00020\u000bJ\u000e\u0010=\u001a\u00020\u000b2\u0006\u0010/\u001a\u00020\u000bJ\u000e\u0010>\u001a\u00020\u000b2\u0006\u0010/\u001a\u00020\u000bJ\u0006\u0010?\u001a\u00020\u000bJ\u0006\u0010@\u001a\u00020\u001aJ\u0006\u0010A\u001a\u00020\u001aR\u000e\u0010\n\u001a\u00020\u000bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\rX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\rX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\u0010X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0011\u001a\u00020\u000bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0012\u001a\u00020\u000bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0013\u001a\u00020\u0010X\u0082\u0004¢\u0006\u0002\n\u0000R\u0011\u0010\u0014\u001a\u00020\u0010¢\u0006\b\n\u0000\u001a\u0004\b\u0015\u0010\u0016R\u000e\u0010\u0017\u001a\u00020\u000bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0018\u001a\u00020\u000bX\u0082\u0004¢\u0006\u0002\n\u0000R\u0011\u0010\u0019\u001a\u00020\u001a¢\u0006\b\n\u0000\u001a\u0004\b\u001b\u0010\u001cR\u0011\u0010\u001d\u001a\u00020\u001a¢\u0006\b\n\u0000\u001a\u0004\b\u001d\u0010\u001cR\u0010\u0010\u0002\u001a\u0004\u0018\u00010\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u001e\u001a\u0004\u0018\u00010\u001fX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006B"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/drawable/DrawableGeometry;", "Lcom/lumiyaviewer/lumiya/render/glres/GLCleanable;", "meshData", "Lcom/lumiyaviewer/lumiya/slproto/mesh/MeshData;", "(Lcom/lumiyaviewer/lumiya/slproto/mesh/MeshData;)V", "primVolumeParams", "Lcom/lumiyaviewer/lumiya/slproto/prims/PrimVolumeParams;", "openJPEG", "Lcom/lumiyaviewer/lumiya/openjpeg/OpenJPEG;", "(Lcom/lumiyaviewer/lumiya/slproto/prims/PrimVolumeParams;Lcom/lumiyaviewer/lumiya/openjpeg/OpenJPEG;)V", "FaceCount", "", "FaceIndexStartsCounts", "", "FaceVertexStartsCounts", "IndexBuffer", "Lcom/lumiyaviewer/lumiya/render/glres/buffers/GLLoadableBuffer;", "IndexCount", "IndexSizeBytes", "TexCoordsBuffer", "VertexBuffer", "getVertexBuffer", "()Lcom/lumiyaviewer/lumiya/render/glres/buffers/GLLoadableBuffer;", "VertexCount", "VertexSizeBytes", "facesCombined", "", "getFacesCombined", "()Z", "isRiggedMesh", "vertexArrayObject", "Lcom/lumiyaviewer/lumiya/render/glres/buffers/GLVertexArrayObject;", "ApplyJointTranslations", "", "meshJointTranslations", "Lcom/lumiyaviewer/lumiya/slproto/mesh/MeshJointTranslations;", "GLBindBuffers10", "renderContext", "Lcom/lumiyaviewer/lumiya/render/RenderContext;", "primFlexibleInfo", "Lcom/lumiyaviewer/lumiya/slproto/prims/PrimFlexibleInfo;", "GLBindBuffers20", "GLBindBuffersRigged30", "GLCleanup", "GLDrawAll10", "GLDrawAll20", "GLDrawFace10", "i", "glLoadableBuffer", "GLDrawFace20", "GLDrawRiggedFace30", "IntersectRay", "Lcom/lumiyaviewer/lumiya/render/picking/IntersectInfo;", "vector3", "Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;", "vector33", "UpdateRigged", "avatarSkeleton", "Lcom/lumiyaviewer/lumiya/render/avatar/AvatarSkeleton;", "getFaceCount", "getFaceFirstVertex", "getFaceID", "getFaceVertexCount", "getVertexCount", "hasExtendedBones", "riggingFitsGL20", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class DrawableGeometry implements GLCleanable {
    private final int FaceCount;
    private final int[] FaceIndexStartsCounts;
    private final int[] FaceVertexStartsCounts;
    private final GLLoadableBuffer IndexBuffer;
    private final int IndexCount;
    private final int IndexSizeBytes;
    private final GLLoadableBuffer TexCoordsBuffer;
    private final GLLoadableBuffer VertexBuffer;
    private final int VertexCount;
    private final int VertexSizeBytes;
    private final boolean facesCombined;
    private final boolean isRiggedMesh;
    private final MeshData meshData;
    /* BUILD 9.103: LOD/normal provenance for the Dev
     * scan (behaviour-neutral): tier this geometry was
     * built at (mesh: from decoded ordinal; prim/
     * sculpt: the lodTier argument), mesh ordinal +
     * present mask, submeshes form, and per-face
     * normal-source mask (bit f set = synthesized). */
    public final int lodTierBuilt;
    public final int meshLodOrdinal;
    public final int meshLodPresentMask;
    public final boolean meshSubmeshesForm;
    public final long normalSourceMask;
    private GLVertexArrayObject vertexArrayObject;
    // UNIFIED11 (Fix 2): attribute-layout identity of the VAO set above --
    // see VaoLayoutGuard. The set is shared by the scene and rigged capture
    // routes; the guard records which layout it was captured under so a
    // bind under a different layout drops and recaptures it instead of
    // consuming foreign attribute state.
    private final VaoLayoutGuard vaoLayoutGuard = new VaoLayoutGuard();
    /* BUILD 9.125: the extra combined-attribute VAO slot
     * (index facesCombined ? 1 : FaceCount) used by
     * draw-call batching, captured lazily under the scene
     * layout. Reset whenever the VAO set is dropped. */
    private boolean combinedVaoCaptured;

    public final GLLoadableBuffer getVertexBuffer() {
        return this.VertexBuffer;
    }

    // ANIMESH (unified4): bind-shape matrix of the underlying mesh
    // asset, or null when this geometry has no rigged mesh data.
    public final float[] getBindShapeMatrix() {
        MeshData data = this.meshData;
        return data != null ? data.getBindShapeMatrix() : null;
    }


    /* BUILD 9.73: retained-byte estimate for the bounded
     * strong GeometryCache weigher (vertex + index +
     * texcoord buffers + overhead). Read-only final fields. */
    public final int retainedBytes() {
        long bytes = (long) this.VertexSizeBytes
                + this.IndexSizeBytes
                + (long) this.VertexCount * 8L + 256L;
        return bytes > Integer.MAX_VALUE
                ? Integer.MAX_VALUE : (int) Math.max(1L, bytes);
    }

    public final boolean getFacesCombined() {
        return this.facesCombined;
    }

    /* JADX INFO: renamed from: isRiggedMesh, reason: from getter */
    public final boolean getIsRiggedMesh() {
        return this.isRiggedMesh;
    }

    public DrawableGeometry(MeshData meshData) throws CreateFailureException {
        MeshData meshData2 = meshData;
        Intrinsics.checkNotNullParameter(meshData2, "meshData");
        this.isRiggedMesh = meshData.isRiggedMesh();
        this.FaceCount = meshData.getFaceCount();
        int i = 0;
        int i2 = 0;
        int i3 = this.FaceCount;
        for (int j = 0; j < i3; j++) {
            MeshFace face = meshData2.getFace(j);
            Intrinsics.checkNotNull(face);
            /* BUILD 9.33: a face contributes geometry only
             * with both vertices and indices. An empty /
             * NoGeometry submesh (0/0, null buffers -- a
             * legitimate SL mesh face, Firestorm draws
             * nothing for it) previously threw "Empty mesh"
             * and killed the whole prim, so e.g. a worn
             * onion layer with one empty submesh never
             * rendered at all. Empty faces are recorded
             * 0/0 below and excluded from the totals; a
             * mesh with no contributing face still throws
             * the zero-totals CreateFailureException. */
            if (face.getVertexBuffer() != null
                    && face.getNumVertices() > 0
                    && face.getNumIndices() > 0) {
                i += face.getNumVertices();
                i2 += face.getNumIndices();
            }
        }
        this.IndexCount = i2;
        this.VertexCount = i;
        if (i2 == 0 || i == 0) {
            throw new CreateFailureException("Mesh data has zero indices or vertices");
        }
        this.FaceIndexStartsCounts = new int[this.FaceCount * 3];
        this.FaceVertexStartsCounts = new int[this.FaceCount * 2];
        this.VertexSizeBytes = i * 4 * 6;
        this.IndexSizeBytes = i2 * 2;
        DirectByteBuffer directByteBuffer = new DirectByteBuffer(this.VertexSizeBytes);
        DirectByteBuffer directByteBuffer2 = new DirectByteBuffer(this.IndexSizeBytes);
        DirectByteBuffer directByteBuffer3 = new DirectByteBuffer(i * 4 * 2);
        int i4 = 0;
        int i5 = 0;
        int i6 = 0;
        int i7 = 0;
        this.facesCombined = false;
        int k = 0;
        for (int i8 = this.FaceCount; k < i8; i8 = i8) {
            MeshFace face2 = meshData2.getFace(k);
            Intrinsics.checkNotNull(face2);
            DirectByteBuffer vertices = face2.getVertexBuffer();
            DirectByteBuffer texCoords = face2.getTexCoordsBuffer();
            int numVertices = face2.getNumVertices();
            boolean emptyFace = vertices == null
                    || numVertices == 0 || face2.getNumIndices() == 0;
            int faceVertices = emptyFace ? 0 : numVertices;
            int faceIndices = emptyFace ? 0 : face2.getNumIndices();
            if (!emptyFace) {
                int i9 = i5 * 6;
                int i10 = numVertices * 6;
                directByteBuffer.copyFromFloat(i9, vertices, 0, i10);
                if (texCoords != null) {
                    directByteBuffer3.copyFromFloat(i5 * 2, texCoords, 0, numVertices * 2);
                } else {
                    /* BUILD 9.99 wedge: a face with no
                     * TexCoord0 left its texcoord region
                     * unwritten in a malloc buffer -- heap
                     * garbage UVs (streaked/single-texel
                     * triangles). Zero-fill explicitly. */
                    directByteBuffer3.loadFromFloatArray(i5 * 2,
                        new float[numVertices * 2], 0,
                        numVertices * 2);
                }
                DirectByteBuffer indices = face2.getIndexBuffer();
                Intrinsics.checkNotNull(indices);
                int numIndices = face2.getNumIndices();
                int m = 0;
                while (m < numIndices) {
                    DirectByteBuffer indices2 = indices;
                    if ((indices.getShort(m) & 0xFFFF) < numVertices) {
                        m++;
                        indices = indices2;
                    } else {
                        throw new CreateFailureException("Too many vertices");
                    }
                }
                DirectByteBuffer indices3 = face2.getIndexBuffer();
                Intrinsics.checkNotNull(indices3);
                directByteBuffer2.copyFromShort(i4, indices3, 0, face2.getNumIndices());
            }
            int i11 = i6 + 1;
            this.FaceIndexStartsCounts[i6] = k;
            int i12 = i11 + 1;
            this.FaceIndexStartsCounts[i11] = i4;
            i6 = i12 + 1;
            this.FaceIndexStartsCounts[i12] = faceIndices;
            int i13 = i7 + 1;
            this.FaceVertexStartsCounts[i7] = i5;
            i7 = i13 + 1;
            this.FaceVertexStartsCounts[i13] = faceVertices;
            i5 += faceVertices;
            i4 += faceIndices;
            k++;
            meshData2 = meshData;
            i = i;
            i2 = i2;
        }
        directByteBuffer.position(0);
        directByteBuffer2.position(0);
        directByteBuffer3.position(0);
        this.VertexBuffer = new GLLoadableBuffer(directByteBuffer);
        this.IndexBuffer = new GLLoadableBuffer(directByteBuffer2);
        this.TexCoordsBuffer = new GLLoadableBuffer(directByteBuffer3);
        Debug.Printf("Mesh drawable created,  index count %d, vertex count %d", Integer.valueOf(this.IndexCount), Integer.valueOf(this.VertexCount));
        this.meshData = this.isRiggedMesh ? meshData : null;
        this.meshLodOrdinal = meshData.lodOrdinalSelected;
        this.meshLodPresentMask = meshData.lodPresentMask;
        this.meshSubmeshesForm = meshData.lodSubmeshesForm;
        this.lodTierBuilt = meshData.lodOrdinalSelected >= 0
                ? Math.min(meshData.lodOrdinalSelected, 2)
                : LodTier.FULL;
        long nsm = 0L;
        for (int j = 0; j < this.FaceCount && j < 63; j++) {
            MeshFace f = meshData.getFace(j);
            if (f != null && f.normalSource == 1) {
                nsm |= (1L << j);
            }
        }
        this.normalSourceMask = nsm;
    }

    public DrawableGeometry(PrimVolumeParams primVolumeParams, OpenJPEG openJPEG) throws CreateFailureException {
        this(primVolumeParams, openJPEG,
                LodTier.FULL);
    }

    /* BUILD 9.45: tiered prim/sculpt geometry. Detail is
     * the only tier input: prim 4/2/1, sculpt 4/3/2
     * (32/16/8-side grid). The sculpt map handed in here
     * is the same uncapped decode at every tier (9.31
     * fence) -- only the grid sampling it coarsens. */
    public DrawableGeometry(PrimVolumeParams primVolumeParams, OpenJPEG openJPEG, int lodTier) throws CreateFailureException {
        Intrinsics.checkNotNullParameter(primVolumeParams, "primVolumeParams");
        float detail = primVolumeParams.isSculpt()
                ? LodTier.sculptDetail(lodTier)
                : LodTier.primDetail(lodTier);
        PrimVolume create = PrimVolume.INSTANCE.create(primVolumeParams, detail, false, false, openJPEG);
        if (create == null) {
            throw new CreateFailureException("Failed to create volume");
        }
        int i = 0;
        this.isRiggedMesh = false;
        this.meshData = null;
        this.lodTierBuilt = lodTier;
        this.meshLodOrdinal = -1;
        this.meshLodPresentMask = 0;
        this.meshSubmeshesForm = false;
        this.normalSourceMask = 0L;
        int i2 = 0;
        int i3 = 0;
        for (PrimVolumeFace primVolumeFace : create.VolumeFaces) {
            i3 += primVolumeFace.NumVertices;
            /* BUILD 9.71 (planes): true index total. The
             * recovered line doubled per face (i2 += NumIndices
             * + i2), inflating IndexCount/IndexSizeBytes; the
             * unwritten buffer tail is uninitialized heap and
             * GLDrawAll drew it as black spike planes on
             * single-TE faces. Diag log: 152 prim geometries
             * stored!=true, 130 with nonzero tails. */
            i2 += primVolumeFace.NumIndices;
        }
        this.IndexCount = i2;
        this.VertexCount = i3;
        if (i2 == 0 || i3 == 0) {
            throw new CreateFailureException("Prim data has zero indices or vertices");
        }
        this.FaceCount = create.VolumeFaces.size();
        this.FaceIndexStartsCounts = new int[this.FaceCount * 3];
        this.FaceVertexStartsCounts = new int[this.FaceCount * 2];
        this.VertexSizeBytes = i3 * 4 * 6;
        this.IndexSizeBytes = i2 * 2;
        DirectByteBuffer directByteBuffer = new DirectByteBuffer(this.VertexSizeBytes);
        DirectByteBuffer directByteBuffer2 = new DirectByteBuffer(this.IndexSizeBytes);
        DirectByteBuffer directByteBuffer3 = new DirectByteBuffer(i3 * 4 * 2);
        this.facesCombined = i3 < 32767 && i2 < 32767;
        if (this.facesCombined) {
            short s = 0;
            int i4 = 0;
            int i5 = 0;
            int i6 = 0;
            for (PrimVolumeFace primVolumeFace2 : create.VolumeFaces) {
                VertexArray vertexArray = primVolumeFace2.vertexArray;
                Intrinsics.checkNotNull(vertexArray);
                directByteBuffer.loadFromFloatArray(s * 6, vertexArray.getData(), i, primVolumeFace2.NumVertices * 6);
                VertexArray vertexArray2 = primVolumeFace2.vertexArray;
                Intrinsics.checkNotNull(vertexArray2);
                directByteBuffer3.loadFromFloatArray(s * 2, vertexArray2.getTexCoordsData(), i, primVolumeFace2.NumVertices * 2);
                directByteBuffer2.loadFromShortArrayOffset(i6, primVolumeFace2.Indices, 0, primVolumeFace2.NumIndices, s);
                int i7 = i5 + 1;
                this.FaceIndexStartsCounts[i5] = primVolumeFace2.ID;
                int i8 = i7 + 1;
                this.FaceIndexStartsCounts[i7] = i6;
                int i9 = i8 + 1;
                this.FaceIndexStartsCounts[i8] = primVolumeFace2.NumIndices;
                int i10 = i4 + 1;
                this.FaceVertexStartsCounts[i4] = s;
                this.FaceVertexStartsCounts[i10] = primVolumeFace2.NumVertices;
                short s2 = (short) (s + primVolumeFace2.NumVertices);
                i6 += primVolumeFace2.NumIndices;
                i4 = i10 + 1;
                i5 = i9;
                s = s2;
                i = 0;
            }
        } else {
            int i11 = 0;
            int i12 = 0;
            int i13 = 0;
            int i14 = 0;
            for (PrimVolumeFace primVolumeFace3 : create.VolumeFaces) {
                VertexArray vertexArray3 = primVolumeFace3.vertexArray;
                Intrinsics.checkNotNull(vertexArray3);
                PrimVolume create2 = create;
                int i15 = i2;
                directByteBuffer.loadFromFloatArray(i11 * 6, vertexArray3.getData(), 0, primVolumeFace3.NumVertices * 6);
                VertexArray vertexArray4 = primVolumeFace3.vertexArray;
                Intrinsics.checkNotNull(vertexArray4);
                directByteBuffer3.loadFromFloatArray(i11 * 2, vertexArray4.getTexCoordsData(), 0, primVolumeFace3.NumVertices * 2);
                directByteBuffer2.loadFromShortArray(i14, primVolumeFace3.Indices, 0, primVolumeFace3.NumIndices);
                int i16 = i13 + 1;
                this.FaceIndexStartsCounts[i13] = primVolumeFace3.ID;
                int i17 = i16 + 1;
                this.FaceIndexStartsCounts[i16] = i14;
                i13 = i17 + 1;
                this.FaceIndexStartsCounts[i17] = primVolumeFace3.NumIndices;
                int i18 = i12 + 1;
                this.FaceVertexStartsCounts[i12] = i11;
                i12 = i18 + 1;
                this.FaceVertexStartsCounts[i18] = primVolumeFace3.NumVertices;
                i11 += primVolumeFace3.NumVertices;
                i14 += primVolumeFace3.NumIndices;
                create = create2;
                i2 = i15;
            }
        }
        directByteBuffer.position(0);
        directByteBuffer2.position(0);
        directByteBuffer3.position(0);
        this.VertexBuffer = new GLLoadableBuffer(directByteBuffer);
        this.IndexBuffer = new GLLoadableBuffer(directByteBuffer2);
        this.TexCoordsBuffer = new GLLoadableBuffer(directByteBuffer3);
    }

    public final void ApplyJointTranslations(MeshJointTranslations meshJointTranslations) {
        Intrinsics.checkNotNullParameter(meshJointTranslations, "meshJointTranslations");
        if (this.isRiggedMesh && this.meshData != null && this.meshData.isRiggedMesh()) {
            this.meshData.ApplyJointTranslations(meshJointTranslations);
        }
    }

    public final GLLoadableBuffer GLBindBuffers10(RenderContext renderContext, PrimFlexibleInfo primFlexibleInfo) {
        GLLoadableBuffer flexedVertexBuffer;
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        if (primFlexibleInfo == null || (flexedVertexBuffer = primFlexibleInfo.getFlexedVertexBuffer(renderContext, this.VertexBuffer, this.VertexCount)) == null) {
            flexedVertexBuffer = this.VertexBuffer;
        }
        GLLoadableBuffer flexedVertexBuffer2 = flexedVertexBuffer;
        if (this.facesCombined) {
            flexedVertexBuffer2.Bind(renderContext, 32884, 3, 5126, 24, 0);
            flexedVertexBuffer2.Bind(renderContext, 32885, 3, 5126, 24, 12);
            this.TexCoordsBuffer.Bind(renderContext, LegacyGlesBackend.GL_TEXTURE_COORD_ARRAY, 2, 5126, 8, 0);
        }
        this.IndexBuffer.BindElements(renderContext);
        return flexedVertexBuffer2;
    }

    // UNIFIED11 (Fix 2): the attribute layout the scene route
    // (GLBindBuffers20 on a GL30 context) requires for this geometry's VAO
    // set, in VaoLayoutGuard key terms: the current scene program's
    // locations for position/normal/texcoord, plus -- for a rigged
    // geometry in the per-face structure -- the GL20 rigged program's
    // joint/weight locations with the joint attribute bound as a FLOAT
    // pointer (MeshData.PrepareInfluencesForFace). Returns -1L when no
    // program is current (unreachable on the paths that capture; -1L never
    // equals a real layout key).
    private long sceneVaoLayoutKey(RenderContext renderContext) {
        PrimProgram curPrimProgram = renderContext.getCurPrimProgram();
        if (curPrimProgram == null) {
            return -1L;
        }
        if (this.facesCombined) {
            return VaoLayoutGuard.layoutKey(VaoLayoutGuard.STRUCTURE_COMBINED, curPrimProgram.vPosition, curPrimProgram.vNormal, curPrimProgram.vTexCoord, -1, -1, VaoLayoutGuard.JOINT_NONE);
        }
        if (this.isRiggedMesh && this.meshData != null) {
            RiggedMeshProgram riggedMeshProgram = renderContext.getRiggedMeshProgram();
            if (riggedMeshProgram != null) {
                return VaoLayoutGuard.layoutKey(VaoLayoutGuard.STRUCTURE_PER_FACE, curPrimProgram.vPosition, curPrimProgram.vNormal, curPrimProgram.vTexCoord, riggedMeshProgram.vJoint, riggedMeshProgram.vWeight, VaoLayoutGuard.JOINT_FLOAT);
            }
        }
        return VaoLayoutGuard.layoutKey(VaoLayoutGuard.STRUCTURE_PER_FACE, curPrimProgram.vPosition, curPrimProgram.vNormal, curPrimProgram.vTexCoord, -1, -1, VaoLayoutGuard.JOINT_NONE);
    }

    // UNIFIED11 (Fix 2): the attribute layout the rigged route
    // (GLBindBuffersRigged30) requires: per-face structure, the current
    // program's position/normal/texcoord locations (during rigged draws
    // the current program IS the RiggedMeshProgram30 in use --
    // RenderContext.setupRiggedMeshProgram sets both), and that program's
    // joint/weight locations with the joint attribute bound as an INTEGER
    // pointer (MeshData.SetupFace30).
    private long riggedVaoLayoutKey(RenderContext renderContext) {
        PrimProgram curPrimProgram = renderContext.getCurPrimProgram();
        RiggedMeshProgram30 riggedMeshProgram30 = renderContext.currentRiggedMeshProgram;
        if (curPrimProgram == null || riggedMeshProgram30 == null) {
            return -1L;
        }
        return VaoLayoutGuard.layoutKey(VaoLayoutGuard.STRUCTURE_PER_FACE, curPrimProgram.vPosition, curPrimProgram.vNormal, curPrimProgram.vTexCoord, riggedMeshProgram30.vJoint, riggedMeshProgram30.vWeight, VaoLayoutGuard.JOINT_INTEGER);
    }

    public final GLLoadableBuffer GLBindBuffers20(RenderContext renderContext) {
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        if (!renderContext.getHasGL30()) {
            if (this.facesCombined) {
                GLLoadableBuffer gLLoadableBuffer = this.VertexBuffer;
                PrimProgram curPrimProgram = renderContext.getCurPrimProgram();
                Intrinsics.checkNotNull(curPrimProgram);
                gLLoadableBuffer.Bind20(renderContext, curPrimProgram.vPosition, 3, 5126, 24, 0);
                GLLoadableBuffer gLLoadableBuffer2 = this.VertexBuffer;
                PrimProgram curPrimProgram2 = renderContext.getCurPrimProgram();
                Intrinsics.checkNotNull(curPrimProgram2);
                gLLoadableBuffer2.Bind20(renderContext, curPrimProgram2.vNormal, 3, 5126, 24, 12);
                GLLoadableBuffer gLLoadableBuffer3 = this.TexCoordsBuffer;
                PrimProgram curPrimProgram3 = renderContext.getCurPrimProgram();
                Intrinsics.checkNotNull(curPrimProgram3);
                gLLoadableBuffer3.Bind20(renderContext, curPrimProgram3.vTexCoord, 2, 5126, 8, 0);
            }
            this.IndexBuffer.BindElements20(renderContext);
            return this.VertexBuffer;
        }
        long requiredLayout = sceneVaoLayoutKey(renderContext);
        if (this.vertexArrayObject != null && this.vaoLayoutGuard.needsCapture(requiredLayout)) {
            // UNIFIED11 (Fix 2): the existing VAO set was captured under a
            // different attribute layout (the rigged route, or another
            // program's locations). Never consume captured attribute state
            // under a different layout: drop the set and let the capture
            // below rebuild it fresh under the layout this bind requires --
            // a fresh VAO starts with every attribute array disabled, so
            // no stale enables or pointers survive into the new layout.
            this.vertexArrayObject = null;
            this.combinedVaoCaptured = false;
            this.vaoLayoutGuard.invalidate();
        }
        if (this.vertexArrayObject == null) {
            if (this.facesCombined) {
                this.vertexArrayObject = new GLVertexArrayObject(renderContext.getGlResourceManager(), 2);
                renderContext.getGlResourceManager().addCleanable(this);
                GLVertexArrayObject gLVertexArrayObject = this.vertexArrayObject;
                Intrinsics.checkNotNull(gLVertexArrayObject);
                gLVertexArrayObject.Bind(0);
                GLLoadableBuffer gLLoadableBuffer4 = this.VertexBuffer;
                PrimProgram curPrimProgram4 = renderContext.getCurPrimProgram();
                Intrinsics.checkNotNull(curPrimProgram4);
                gLLoadableBuffer4.Bind20(renderContext, curPrimProgram4.vPosition, 3, 5126, 24, 0);
                GLLoadableBuffer gLLoadableBuffer5 = this.VertexBuffer;
                PrimProgram curPrimProgram5 = renderContext.getCurPrimProgram();
                Intrinsics.checkNotNull(curPrimProgram5);
                gLLoadableBuffer5.Bind20(renderContext, curPrimProgram5.vNormal, 3, 5126, 24, 12);
                GLLoadableBuffer gLLoadableBuffer6 = this.TexCoordsBuffer;
                PrimProgram curPrimProgram6 = renderContext.getCurPrimProgram();
                Intrinsics.checkNotNull(curPrimProgram6);
                gLLoadableBuffer6.Bind20(renderContext, curPrimProgram6.vTexCoord, 2, 5126, 8, 0);
                this.IndexBuffer.BindElements20(renderContext);
                GLVertexArrayObject gLVertexArrayObject2 = this.vertexArrayObject;
                Intrinsics.checkNotNull(gLVertexArrayObject2);
                gLVertexArrayObject2.Unbind();
            } else {
                this.vertexArrayObject = new GLVertexArrayObject(renderContext.getGlResourceManager(), this.FaceCount + 1);
                renderContext.getGlResourceManager().addCleanable(this);
                for (int i2 = 0; i2 < this.FaceCount; i2++) {
                    GLVertexArrayObject gLVertexArrayObject3 = this.vertexArrayObject;
                    Intrinsics.checkNotNull(gLVertexArrayObject3);
                    gLVertexArrayObject3.Bind(i2);
                    GLLoadableBuffer gLLoadableBuffer7 = this.VertexBuffer;
                    PrimProgram curPrimProgram7 = renderContext.getCurPrimProgram();
                    Intrinsics.checkNotNull(curPrimProgram7);
                    gLLoadableBuffer7.Bind20(renderContext, curPrimProgram7.vPosition, 3, 5126, 24, this.FaceVertexStartsCounts[i2 * 2] * 24);
                    GLLoadableBuffer gLLoadableBuffer8 = this.VertexBuffer;
                    PrimProgram curPrimProgram8 = renderContext.getCurPrimProgram();
                    Intrinsics.checkNotNull(curPrimProgram8);
                    gLLoadableBuffer8.Bind20(renderContext, curPrimProgram8.vNormal, 3, 5126, 24, (this.FaceVertexStartsCounts[i2 * 2] * 24) + 12);
                    GLLoadableBuffer gLLoadableBuffer9 = this.TexCoordsBuffer;
                    PrimProgram curPrimProgram9 = renderContext.getCurPrimProgram();
                    Intrinsics.checkNotNull(curPrimProgram9);
                    gLLoadableBuffer9.Bind20(renderContext, curPrimProgram9.vTexCoord, 2, 5126, 8, this.FaceVertexStartsCounts[i2 * 2] * 4 * 2);
                    if (this.isRiggedMesh && this.meshData != null) {
                        this.meshData.PrepareInfluencesForFace(renderContext, this.FaceVertexStartsCounts[i2 * 2]);
                    }
                    this.IndexBuffer.BindElements20(renderContext);
                }
                GLVertexArrayObject gLVertexArrayObject4 = this.vertexArrayObject;
                Intrinsics.checkNotNull(gLVertexArrayObject4);
                gLVertexArrayObject4.Unbind();
            }
            this.vaoLayoutGuard.recordCapture(requiredLayout);
        }
        return this.VertexBuffer;
    }

    public final void GLBindBuffersRigged30(RenderContext renderContext) {
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        if (!this.isRiggedMesh || this.meshData == null) {
            return;
        }
        this.meshData.SetupBuffers30(renderContext);
        long requiredLayout = riggedVaoLayoutKey(renderContext);
        if (this.vertexArrayObject != null && this.vaoLayoutGuard.needsCapture(requiredLayout)) {
            // UNIFIED11 (Fix 2): the existing VAO set was captured under
            // the scene layout -- its position/normal/texcoord locations
            // are another program's, and its joint attribute, if any, is a
            // FLOAT pointer at the GL20 rigged program's locations rather
            // than the INTEGER pointer at this program's. Never consume it
            // here: drop the set and recapture fresh below.
            this.vertexArrayObject = null;
            this.combinedVaoCaptured = false;
            this.vaoLayoutGuard.invalidate();
        }
        if (this.vertexArrayObject != null) {
            return;
        }
        /* BUILD 9.173: +1 combined slot (index
         * FaceCount) for grouped rigged draw, the
         * same slot index the scene batch layout
         * uses; the layout guard drops/recaptures
         * the whole set on any layout change, so
         * the slot can never be consumed under a
         * foreign layout. */
        this.vertexArrayObject = new GLVertexArrayObject(renderContext.getGlResourceManager(), this.FaceCount + 1);
        renderContext.getGlResourceManager().addCleanable(this);
        for (int i2 = 0; i2 < this.FaceCount; i2++) {
            GLVertexArrayObject gLVertexArrayObject = this.vertexArrayObject;
            Intrinsics.checkNotNull(gLVertexArrayObject);
            gLVertexArrayObject.Bind(i2);
            GLLoadableBuffer gLLoadableBuffer = this.VertexBuffer;
            PrimProgram curPrimProgram = renderContext.getCurPrimProgram();
            Intrinsics.checkNotNull(curPrimProgram);
            gLLoadableBuffer.Bind20(renderContext, curPrimProgram.vPosition, 3, 5126, 24, this.FaceVertexStartsCounts[i2 * 2] * 24);
            GLLoadableBuffer gLLoadableBuffer2 = this.VertexBuffer;
            PrimProgram curPrimProgram2 = renderContext.getCurPrimProgram();
            Intrinsics.checkNotNull(curPrimProgram2);
            gLLoadableBuffer2.Bind20(renderContext, curPrimProgram2.vNormal, 3, 5126, 24, (this.FaceVertexStartsCounts[i2 * 2] * 24) + 12);
            GLLoadableBuffer gLLoadableBuffer3 = this.TexCoordsBuffer;
            PrimProgram curPrimProgram3 = renderContext.getCurPrimProgram();
            Intrinsics.checkNotNull(curPrimProgram3);
            gLLoadableBuffer3.Bind20(renderContext, curPrimProgram3.vTexCoord, 2, 5126, 8, this.FaceVertexStartsCounts[i2 * 2] * 4 * 2);
            this.meshData.SetupFace30(renderContext, this.FaceVertexStartsCounts[i2 * 2]);
            this.IndexBuffer.BindElements20(renderContext);
            GLVertexArrayObject gLVertexArrayObject2 = this.vertexArrayObject;
            Intrinsics.checkNotNull(gLVertexArrayObject2);
            gLVertexArrayObject2.Unbind();
        }
        this.vaoLayoutGuard.recordCapture(requiredLayout);
    }

    @Override // com.lumiyaviewer.lumiya.render.glres.GLCleanable
    public void GLCleanup() {
        this.vertexArrayObject = null;
        this.combinedVaoCaptured = false;
        this.vaoLayoutGuard.invalidate();
    }

    public final void GLDrawAll10(RenderContext renderContext) {
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        this.IndexBuffer.DrawElements(renderContext, 4, this.IndexCount, 5123, 0);
    }

    public final void GLDrawAll20(RenderContext renderContext) {
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        if (!renderContext.getHasGL30()) {
            this.IndexBuffer.DrawElements20(4, this.IndexCount, 5123, 0);
            return;
        }
        if (this.vertexArrayObject != null) {
            GLVertexArrayObject gLVertexArrayObject = this.vertexArrayObject;
            Intrinsics.checkNotNull(gLVertexArrayObject);
            gLVertexArrayObject.Bind(0);
            this.IndexBuffer.DrawElements20(4, this.IndexCount, 5123, 0);
            GLVertexArrayObject gLVertexArrayObject2 = this.vertexArrayObject;
            Intrinsics.checkNotNull(gLVertexArrayObject2);
            gLVertexArrayObject2.Unbind();
        }
    }

    public final void GLDrawFace10(RenderContext renderContext, int i, GLLoadableBuffer glLoadableBuffer) {
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        Intrinsics.checkNotNullParameter(glLoadableBuffer, "glLoadableBuffer");
        int i2 = i * 3;
        if (!this.facesCombined) {
            glLoadableBuffer.Bind(renderContext, 32884, 3, 5126, 24, this.FaceVertexStartsCounts[i * 2] * 24);
            glLoadableBuffer.Bind(renderContext, 32885, 3, 5126, 24, (this.FaceVertexStartsCounts[i * 2] * 24) + 12);
            this.TexCoordsBuffer.Bind(renderContext, LegacyGlesBackend.GL_TEXTURE_COORD_ARRAY, 2, 5126, 8, this.FaceVertexStartsCounts[i * 2] * 4 * 2);
        }
        this.IndexBuffer.DrawElements(renderContext, 4, this.FaceIndexStartsCounts[i2 + 2], 5123, this.FaceIndexStartsCounts[i2 + 1] * 2);
    }

    public final void GLDrawFace20(RenderContext renderContext, int i) {
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        int i2 = i * 3;
        if (renderContext.getHasGL30()) {
            if (this.vertexArrayObject != null) {
                GLVertexArrayObject vao = this.vertexArrayObject;
                Intrinsics.checkNotNull(vao);
                int bindIdx = this.facesCombined ? 0 : i;
                vao.Bind(bindIdx);
                this.IndexBuffer.DrawElements20(4, this.FaceIndexStartsCounts[i2 + 2], 5123, this.FaceIndexStartsCounts[i2 + 1] * 2);
                vao.Unbind();
                return;
            }
            return;
        }
        if (!this.facesCombined) {
            GLLoadableBuffer gLLoadableBuffer = this.VertexBuffer;
            PrimProgram curPrimProgram = renderContext.getCurPrimProgram();
            Intrinsics.checkNotNull(curPrimProgram);
            gLLoadableBuffer.Bind20(renderContext, curPrimProgram.vPosition, 3, 5126, 24, this.FaceVertexStartsCounts[i * 2] * 24);
            GLLoadableBuffer gLLoadableBuffer2 = this.VertexBuffer;
            PrimProgram curPrimProgram2 = renderContext.getCurPrimProgram();
            Intrinsics.checkNotNull(curPrimProgram2);
            gLLoadableBuffer2.Bind20(renderContext, curPrimProgram2.vNormal, 3, 5126, 24, (this.FaceVertexStartsCounts[i * 2] * 24) + 12);
            GLLoadableBuffer gLLoadableBuffer3 = this.TexCoordsBuffer;
            PrimProgram curPrimProgram3 = renderContext.getCurPrimProgram();
            Intrinsics.checkNotNull(curPrimProgram3);
            gLLoadableBuffer3.Bind20(renderContext, curPrimProgram3.vTexCoord, 2, 5126, 8, this.FaceVertexStartsCounts[i * 2] * 4 * 2);
            if (this.isRiggedMesh && this.meshData != null) {
                this.meshData.PrepareInfluencesForFace(renderContext, this.FaceVertexStartsCounts[i * 2]);
            }
        }
        this.IndexBuffer.DrawElements20(4, this.FaceIndexStartsCounts[i2 + 2], 5123, this.FaceIndexStartsCounts[i2 + 1] * 2);
    }

    /* BUILD 9.44 (FPS audit #4): a run of consecutive faces
     * [first, last] can be submitted as ONE draw when the
     * geometry is facesCombined (prim/sculpt: one VAO, indices
     * already rebased into the shared vertex buffer) and the
     * faces' index ranges are contiguous. Mesh geometry is
     * never facesCombined -- its per-face VAOs bake the vertex
     * offset and its indices are face-relative, so merging
     * there would need index rebasing (a geometry change);
     * rigged faces are likewise untouched. Submission-only:
     * same indices, same order, one DrawElements. */
    public final boolean canMergeFaceRange(int first, int last) {
        if (!this.facesCombined || first < 0 || last < first
                || last >= this.FaceCount) {
            return false;
        }
        for (int i = first; i < last; i++) {
            int start = this.FaceIndexStartsCounts[i * 3 + 1];
            int count = this.FaceIndexStartsCounts[i * 3 + 2];
            int nextStart = this.FaceIndexStartsCounts[(i + 1) * 3 + 1];
            if (start + count != nextStart) {
                return false;
            }
        }
        return true;
    }

    public final void GLDrawFaceRange20(RenderContext renderContext,
                                        int first, int last) {
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        int start = this.FaceIndexStartsCounts[first * 3 + 1];
        int end = this.FaceIndexStartsCounts[last * 3 + 1]
                + this.FaceIndexStartsCounts[last * 3 + 2];
        if (renderContext.getHasGL30()) {
            if (this.vertexArrayObject != null) {
                GLVertexArrayObject vao = this.vertexArrayObject;
                Intrinsics.checkNotNull(vao);
                vao.Bind(0);
                this.IndexBuffer.DrawElements20(4, end - start, 5123,
                        start * 2);
                vao.Unbind();
            }
            return;
        }
        this.IndexBuffer.DrawElements20(4, end - start, 5123, start * 2);
    }

    /* BUILD 9.125 draw-call batching: auxiliary index
     * data for a group of faces submitted as one draw.
     * facesCombined geometry indices already address the
     * shared vertex buffer and copy verbatim; mesh
     * geometry indices are face-relative and rebase by
     * the face's first vertex (the offset the per-face
     * VAO used to bake). Caller guarantees the total
     * vertex count fits 16 bits (DrawBatching.eligible),
     * so rebased indices cannot overflow. Pure over the
     * retained buffers; rig-tested. */
    public final short[] groupedIndexData(int[] faces) {
        int total = 0;
        for (int f : faces) {
            total += this.FaceIndexStartsCounts[f * 3 + 2];
        }
        short[] out = new short[total];
        int w = 0;
        for (int f : faces) {
            int start = this.FaceIndexStartsCounts[f * 3 + 1];
            int count = this.FaceIndexStartsCounts[f * 3 + 2];
            int base = this.facesCombined ? 0
                    : this.FaceVertexStartsCounts[f * 2];
            for (int k = 0; k < count; k++) {
                out[w++] = (short) ((this.IndexBuffer
                        .getShort(start + k) & 0xFFFF) + base);
            }
        }
        return out;
    }

    /* BUILD 9.125: submit one batched face group.
     * Attributes bind at offset 0 over the whole shared
     * vertex buffer (groupedIndexData rebased mesh
     * indices to match); the auxiliary buffer is the
     * element buffer. GL30 uses the extra VAO slot so
     * the per-face / combined slots keep their captured
     * element buffer untouched -- binding the auxiliary
     * buffer while the batch slot is bound only rewrites
     * that slot, and the next group rebinds its own.
     * GL20 (no VAO) binds attributes directly; the
     * element buffer is left bound, exactly as the
     * per-face path leaves the geometry index buffer
     * bound -- every prim's first drawn face rebinds
     * its geometry before drawing (fastGeometryBound),
     * so no later draw can consume the auxiliary one. */
    /* BUILD 9.164: 32-bit twin of groupedIndexData
     * for geometry beyond the 16-bit vertex space
     * (GL30 tier only at submission). Same rebasing. */
    public final int[] groupedIndexData32(int[] faces) {
        int total = 0;
        for (int f : faces) {
            total += this.FaceIndexStartsCounts[f * 3 + 2];
        }
        int[] out = new int[total];
        int w = 0;
        for (int f : faces) {
            int start = this.FaceIndexStartsCounts[f * 3 + 1];
            int count = this.FaceIndexStartsCounts[f * 3 + 2];
            int base = this.facesCombined ? 0
                    : this.FaceVertexStartsCounts[f * 2];
            for (int k = 0; k < count; k++) {
                out[w++] = (this.IndexBuffer
                        .getShort(start + k) & 0xFFFF) + base;
            }
        }
        return out;
    }

    public final void GLDrawGrouped20(RenderContext renderContext,
            GLLoadableBuffer auxIndexBuffer, int indexCount) {
        GLDrawGrouped20(renderContext, auxIndexBuffer,
                indexCount, 5123);
    }

    /* BUILD 9.164: indexType 5123 or 5125. */
    public final void GLDrawGrouped20(RenderContext renderContext,
            GLLoadableBuffer auxIndexBuffer, int indexCount,
            int indexType) {
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        if (indexCount <= 0) {
            return;
        }
        if (!renderContext.getHasGL30()) {
            PrimProgram prog = renderContext.getCurPrimProgram();
            Intrinsics.checkNotNull(prog);
            this.VertexBuffer.Bind20(renderContext, prog.vPosition, 3, 5126, 24, 0);
            this.VertexBuffer.Bind20(renderContext, prog.vNormal, 3, 5126, 24, 12);
            this.TexCoordsBuffer.Bind20(renderContext, prog.vTexCoord, 2, 5126, 8, 0);
            /* BUILD 9.173: grouped rigged draw on the
             * GL20 tier -- joint/weight influences at
             * offset 0 over the whole prim (the
             * influence buffers are face-order
             * concatenated, aligned with the vertex
             * starts; auxiliary indices are rebased
             * to match). Caller verified the buffers
             * exist (hasInfluenceBuffers9173). */
            if (this.isRiggedMesh && this.meshData != null) {
                this.meshData.PrepareInfluencesForFace(renderContext, 0);
            }
            auxIndexBuffer.BindElements20(renderContext);
            auxIndexBuffer.DrawElements20(4, indexCount, indexType, 0);
            return;
        }
        /* Ensure the VAO set exists under the scene
         * layout (captures per-face/combined slots as
         * GLBindBuffers20 always did), then capture the
         * batch slot lazily under the same layout. */
        GLBindBuffers20(renderContext);
        if (this.vertexArrayObject == null) {
            return;
        }
        int slot = this.facesCombined ? 1 : this.FaceCount;
        if (!this.combinedVaoCaptured) {
            PrimProgram prog = renderContext.getCurPrimProgram();
            Intrinsics.checkNotNull(prog);
            this.vertexArrayObject.Bind(slot);
            this.VertexBuffer.Bind20(renderContext, prog.vPosition, 3, 5126, 24, 0);
            this.VertexBuffer.Bind20(renderContext, prog.vNormal, 3, 5126, 24, 12);
            this.TexCoordsBuffer.Bind20(renderContext, prog.vTexCoord, 2, 5126, 8, 0);
            this.IndexBuffer.BindElements20(renderContext);
            this.vertexArrayObject.Unbind();
            this.combinedVaoCaptured = true;
        }
        this.vertexArrayObject.Bind(slot);
        auxIndexBuffer.BindElements20(renderContext);
        auxIndexBuffer.DrawElements20(4, indexCount, indexType, 0);
        this.vertexArrayObject.Unbind();
    }

    public final int getIndexCount() {
        return this.IndexCount;
    }

    /* BUILD 9.179: raw face ranges for static
     * merged batches (StaticCellMerge9179).
     * Vertex ranges partition the shared buffer
     * in every constructor; facesCombined
     * indices address the shared buffer, mesh /
     * non-combined indices are face-relative. */
    public final int faceVertexStart9179(int face) {
        return this.FaceVertexStartsCounts[face * 2];
    }

    public final int faceVertexCount9179(int face) {
        return this.FaceVertexStartsCounts[face * 2 + 1];
    }

    public final int faceIndexStart9179(int face) {
        return this.FaceIndexStartsCounts[face * 3 + 1];
    }

    public final int faceIndexCount9179(int face) {
        return this.FaceIndexStartsCounts[face * 3 + 2];
    }

    public final float vertexFloat9179(int index) {
        return this.VertexBuffer.getFloat(index);
    }

    public final float texFloat9179(int index) {
        return this.TexCoordsBuffer.getFloat(index);
    }

    public final int indexShort9179(int index) {
        return this.IndexBuffer.getShort(index) & 0xFFFF;
    }

    /* BUILD 9.191: mesh data for outfit compilation
     * (rigging, bind shape, influences). Read-only;
     * null for prim/sculpt geometry. */
    public final MeshData meshData9191() {
        return this.meshData;
    }



    /* BUILD 9.129 cross-object instancing submit
     * (GL30 tier only; caller guarantees the
     * instanced program is current and instance
     * data uploaded to instanceBufferId: 20 floats
     * per instance -- world matrix columns +
     * scale vec4). Attributes bind directly under
     * the default VAO, never the geometry VAO set
     * (captured under the scene program's layout;
     * the instanced program's locations may
     * differ, and VAO state must not be rewritten
     * behind the layout guard). Per-instance
     * attributes are disabled and their divisors
     * reset before returning, so no later draw --
     * VAO or direct -- can inherit instancing
     * state. auxIndexBuffer null draws the whole
     * geometry index buffer (single-face prims);
     * otherwise the auxiliary rebased buffer of
     * one face group (9.125 groupedIndexData). */
    /* BUILD 9.140: instanced attribs scratch. */
    private static final ThreadLocal<int[]>
            attribs9140 = new ThreadLocal<>();

    public static int[] attribsScratch9140() {
        int[] attribs = attribs9140.get();
        if (attribs == null) {
            attribs = new int[5];
            attribs9140.set(attribs);
        } else {
            com.lumiyaviewer.lumiya.render.Perf9140
                    .instancedAttribsReuse9140++;
        }
        return attribs;
    }

    public final void GLDrawInstanced30(
            RenderContext renderContext,
            InstancedPrimProgram prog,
            GLLoadableBuffer auxIndexBuffer,
            int indexCount, int instanceBufferId,
            int instanceCount) {
        GLDrawInstanced30(renderContext, prog,
                auxIndexBuffer, indexCount,
                instanceBufferId, instanceCount, 5123);
    }

    /* BUILD 9.164: indexType 5123 or 5125 (auxiliary
     * buffer only; the whole-geometry buffer stays
     * 16-bit and its prims stay size-gated). */
    public final void GLDrawInstanced30(
            RenderContext renderContext,
            InstancedPrimProgram prog,
            GLLoadableBuffer auxIndexBuffer,
            int indexCount, int instanceBufferId,
            int instanceCount, int indexType) {
        if (indexCount <= 0 || instanceCount <= 0
                || instanceBufferId == 0) {
            return;
        }
        GLES30.glBindVertexArray(0);
        this.VertexBuffer.Bind20(renderContext,
                prog.vPosition, 3, 5126, 24, 0);
        this.VertexBuffer.Bind20(renderContext,
                prog.vNormal, 3, 5126, 24, 12);
        this.TexCoordsBuffer.Bind20(renderContext,
                prog.vTexCoord, 2, 5126, 8, 0);
        /* BUILD 9.140: per-thread attribs scratch
         * when the GC toggle is on; OFF allocates
         * exactly as 9.139. */
        int[] attribs;
        if (com.lumiyaviewer.lumiya.render.Perf9131
                .gcEnabled()) {
            attribs = attribsScratch9140();
            attribs[0] = prog.iObjWorld0;
            attribs[1] = prog.iObjWorld1;
            attribs[2] = prog.iObjWorld2;
            attribs[3] = prog.iObjWorld3;
            attribs[4] = prog.iObjCoordScale;
        } else {
            attribs = new int[]{prog.iObjWorld0,
                    prog.iObjWorld1, prog.iObjWorld2,
                    prog.iObjWorld3, prog.iObjCoordScale};
        }
        GLES30.glBindBuffer(34962, instanceBufferId);
        try {
            for (int k = 0; k < attribs.length; k++) {
                GLES30.glEnableVertexAttribArray(
                        attribs[k]);
                GLES30.glVertexAttribPointer(attribs[k],
                        4, 5126, false, 80, k * 16);
                GLES30.glVertexAttribDivisor(
                        attribs[k], 1);
            }
            if (auxIndexBuffer != null) {
                auxIndexBuffer.BindElements20(
                        renderContext);
            } else {
                this.IndexBuffer.BindElements20(
                        renderContext);
            }
            GLES30.glDrawElementsInstanced(4,
                    indexCount, indexType, 0, instanceCount);
        } finally {
            for (int attrib : attribs) {
                GLES30.glVertexAttribDivisor(attrib, 0);
                GLES30.glDisableVertexAttribArray(attrib);
            }
            GLES30.glBindBuffer(34962, 0);
        }
    }

    public final void GLDrawRiggedFace30(RenderContext renderContext, int i) {
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        if (this.vertexArrayObject != null) {
            int i2 = i * 3;
            GLVertexArrayObject gLVertexArrayObject = this.vertexArrayObject;
            Intrinsics.checkNotNull(gLVertexArrayObject);
            gLVertexArrayObject.Bind(i);
            this.IndexBuffer.DrawElements20(4, this.FaceIndexStartsCounts[i2 + 2], 5123, this.FaceIndexStartsCounts[i2 + 1] * 2);
        }
    }

    /* BUILD 9.173: grouped rigged submission is
     * only offered when the influence buffers the
     * combined attribute set binds actually exist;
     * otherwise the caller keeps the exact
     * per-face path (fail-open). */
    public final boolean hasInfluenceBuffers9173() {
        return this.meshData != null
                && this.meshData.hasInfluenceBuffers9173();
    }

    /* BUILD 9.173: submit one same-state rigged
     * face group as ONE draw. Combined attributes
     * (position/normal/texcoord + integer joint /
     * weight influences) bind at offset 0 over the
     * whole prim in the extra VAO slot (index
     * FaceCount, captured lazily under the rigged
     * layout GLBindBuffersRigged30 just ensured);
     * the auxiliary buffer carries the group's
     * indices rebased by each face's first vertex
     * (groupedIndexData / groupedIndexData32).
     * Binding the auxiliary element buffer while
     * the combined slot is bound rewrites only that
     * slot; per-face slots keep their captured
     * element buffer untouched, exactly as the
     * 9.125 scene batch slot behaves. */
    public final void GLDrawGroupedRigged30(
            RenderContext renderContext,
            GLLoadableBuffer auxIndexBuffer,
            int indexCount, int indexType) {
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        if (indexCount <= 0) {
            return;
        }
        GLBindBuffersRigged30(renderContext);
        if (this.vertexArrayObject == null
                || this.meshData == null) {
            return;
        }
        int slot = this.FaceCount;
        if (!this.combinedVaoCaptured) {
            PrimProgram prog = renderContext.getCurPrimProgram();
            Intrinsics.checkNotNull(prog);
            this.vertexArrayObject.Bind(slot);
            this.VertexBuffer.Bind20(renderContext, prog.vPosition, 3, 5126, 24, 0);
            this.VertexBuffer.Bind20(renderContext, prog.vNormal, 3, 5126, 24, 12);
            this.TexCoordsBuffer.Bind20(renderContext, prog.vTexCoord, 2, 5126, 8, 0);
            this.meshData.SetupFace30(renderContext, 0);
            this.IndexBuffer.BindElements20(renderContext);
            this.vertexArrayObject.Unbind();
            this.combinedVaoCaptured = true;
        }
        this.vertexArrayObject.Bind(slot);
        auxIndexBuffer.BindElements20(renderContext);
        auxIndexBuffer.DrawElements20(4, indexCount, indexType, 0);
        this.vertexArrayObject.Unbind();
    }

    /* JADX WARN: Code duplicated, block: B:23:0x00bd  */
    public final IntersectInfo IntersectRay(LLVector3 vector3, LLVector3 vector33) {
        int i;
        Intrinsics.checkNotNullParameter(vector3, "vector3");
        Intrinsics.checkNotNullParameter(vector33, "vector33");
        GLRayTrace.RayIntersectInfo rayIntersectInfo = null;
        int hitFace = -1;
        int hitTri = 0;
        float f = 0.0f;
        int i2 = 3;
        LLVector3[] vector3s = new LLVector3[3];
        for (int i3 = 0; i3 < 3; i3++) {
            vector3s[i3] = new LLVector3();
        }
        int k = 0;
        int i4 = this.FaceCount;
        while (k < i4) {
            int i5 = k * 3;
            int i6 = this.FaceIndexStartsCounts[i5 + 1];
            int i7 = this.FaceIndexStartsCounts[i5 + 2];
            int m = 0;
            while (m < i7) {
                int i10 = 0;
                while (i10 < i2) {
                    if (this.facesCombined) {
                        int hitFace2 = i6 + m + i10;
                        i = this.IndexBuffer.getShort(hitFace2);
                    } else {
                        i = this.IndexBuffer.getShort(i6 + m + i10) + this.FaceVertexStartsCounts[k * 2];
                    }
                    int i11 = i * 6;
                    int i8 = i6;
                    int i9 = i11 + 2;
                    vector3s[i10].set(this.VertexBuffer.getFloat(i11), this.VertexBuffer.getFloat(i11 + 1), this.VertexBuffer.getFloat(i9));
                    i10++;
                    hitTri = hitTri;
                    hitFace = hitFace;
                    i4 = i4;
                    i5 = i5;
                    i6 = i8;
                    i2 = 3;
                }
                int hitFace3 = hitFace;
                int hitTri2 = hitTri;
                int i12 = i4;
                int i13 = i5;
                int i14 = i6;
                GLRayTrace.RayIntersectInfo intersect_RayTriangle = GLRayTrace.INSTANCE.intersect_RayTriangle(vector3, vector33, vector3s, 0);
                if (intersect_RayTriangle != null) {
                    float w = intersect_RayTriangle.intersectPoint.getW();
                    if (rayIntersectInfo == null || w < f) {
                        f = w;
                        int hitFace4 = k;
                        int hitTri3 = m;
                        rayIntersectInfo = intersect_RayTriangle;
                        hitFace3 = hitFace4;
                        hitTri = hitTri3;
                    } else {
                        hitTri = hitTri2;
                    }
                } else {
                    hitTri = hitTri2;
                }
                m += 3;
                hitFace = hitFace3;
                i4 = i12;
                i5 = i13;
                i6 = i14;
                i2 = 3;
            }
            k++;
            i2 = 3;
        }
        if (rayIntersectInfo == null) {
            return null;
        }
        int i15 = this.FaceIndexStartsCounts[(hitFace * 3) + 1];
        LLVector2[] vector2s = new LLVector2[3];
        int i16 = 0;
        for (int i17 = 3; i16 < i17; i17 = 3) {
            int i18 = (this.facesCombined ? this.IndexBuffer.getShort(i15 + hitTri + i16) : this.IndexBuffer.getShort(i15 + hitTri + i16) + this.FaceVertexStartsCounts[hitFace * 2]) * 2;
            vector2s[i16] = new LLVector2(this.TexCoordsBuffer.getFloat(i18), this.TexCoordsBuffer.getFloat(i18 + 1));
            i16++;
        }
        LLVector4 lLVector4 = rayIntersectInfo.intersectPoint;
        LLVector2 lLVector2 = vector2s[1];
        Intrinsics.checkNotNull(lLVector2);
        float x = lLVector2.getX();
        LLVector2 lLVector3 = vector2s[0];
        Intrinsics.checkNotNull(lLVector3);
        float x2 = (x - lLVector3.getX()) * rayIntersectInfo.s;
        LLVector2 lLVector5 = vector2s[2];
        Intrinsics.checkNotNull(lLVector5);
        float x3 = lLVector5.getX();
        LLVector2 lLVector6 = vector2s[0];
        Intrinsics.checkNotNull(lLVector6);
        float x4 = x2 + ((x3 - lLVector6.getX()) * rayIntersectInfo.t);
        LLVector2 lLVector7 = vector2s[0];
        Intrinsics.checkNotNull(lLVector7);
        float x5 = x4 + lLVector7.getX();
        LLVector2 lLVector8 = vector2s[1];
        Intrinsics.checkNotNull(lLVector8);
        float y = lLVector8.getY();
        LLVector2 lLVector9 = vector2s[0];
        Intrinsics.checkNotNull(lLVector9);
        float y2 = (y - lLVector9.getY()) * rayIntersectInfo.s;
        LLVector2 lLVector10 = vector2s[2];
        Intrinsics.checkNotNull(lLVector10);
        float y3 = lLVector10.getY();
        LLVector2 lLVector11 = vector2s[0];
        Intrinsics.checkNotNull(lLVector11);
        float y4 = y2 + ((y3 - lLVector11.getY()) * rayIntersectInfo.t);
        LLVector2 lLVector12 = vector2s[0];
        Intrinsics.checkNotNull(lLVector12);
        /* BUILD 9.32 (games touch): prim-local normal and
         * binormal of the hit triangle, Firestorm
         * LLPickInfo parity (normal from the intersect,
         * binormal from the surface tangent frame). Normal
         * is the triangle winding normal; binormal is the
         * dP/dt surface direction orthogonalised against
         * it. Degenerate UVs fall back to any perpendicular. */
        float[] hv = new float[9];
        for (int i19 = 0; i19 < 3; i19++) {
            int vi = (this.facesCombined ? this.IndexBuffer.getShort(i15 + hitTri + i19) : this.IndexBuffer.getShort(i15 + hitTri + i19) + this.FaceVertexStartsCounts[hitFace * 2]) * 6;
            hv[i19 * 3] = this.VertexBuffer.getFloat(vi);
            hv[i19 * 3 + 1] = this.VertexBuffer.getFloat(vi + 1);
            hv[i19 * 3 + 2] = this.VertexBuffer.getFloat(vi + 2);
        }
        float e1x = hv[3] - hv[0], e1y = hv[4] - hv[1], e1z = hv[5] - hv[2];
        float e2x = hv[6] - hv[0], e2y = hv[7] - hv[1], e2z = hv[8] - hv[2];
        float nnx = e1y * e2z - e1z * e2y;
        float nny = e1z * e2x - e1x * e2z;
        float nnz = e1x * e2y - e1y * e2x;
        float nl = (float) Math.sqrt(nnx * nnx + nny * nny + nnz * nnz);
        if (nl > 0.0f) { nnx /= nl; nny /= nl; nnz /= nl; }
        float ds1 = vector2s[1].getX() - vector2s[0].getX();
        float dt1 = vector2s[1].getY() - vector2s[0].getY();
        float ds2 = vector2s[2].getX() - vector2s[0].getX();
        float dt2 = vector2s[2].getY() - vector2s[0].getY();
        float det = ds1 * dt2 - ds2 * dt1;
        float bbx = 0.0f, bby = 0.0f, bbz = 0.0f;
        if (Math.abs(det) > 1.0e-12f) {
            bbx = (e2x * ds1 - e1x * ds2) / det;
            bby = (e2y * ds1 - e1y * ds2) / det;
            bbz = (e2z * ds1 - e1z * ds2) / det;
            float dot = bbx * nnx + bby * nny + bbz * nnz;
            bbx -= dot * nnx; bby -= dot * nny; bbz -= dot * nnz;
        }
        float bl = (float) Math.sqrt(bbx * bbx + bby * bby + bbz * bbz);
        if (bl <= 0.0f && nl > 0.0f) {
            float ax = Math.abs(nnx) < 0.9f ? 1.0f : 0.0f;
            float ay = Math.abs(nnx) < 0.9f ? 0.0f : 1.0f;
            bbx = nny * 0.0f - nnz * ay;
            bby = nnz * ax - nnx * 0.0f;
            bbz = nnx * ay - nny * ax;
            bl = (float) Math.sqrt(bbx * bbx + bby * bby + bbz * bbz);
        }
        if (bl > 0.0f) { bbx /= bl; bby /= bl; bbz /= bl; }
        return new IntersectInfo(lLVector4, hitFace, x5, y4 + lLVector12.getY(),
                nnx, nny, nnz, bbx, bby, bbz);
    }

    public final boolean UpdateRigged(RenderContext renderContext, AvatarSkeleton avatarSkeleton) {
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        Intrinsics.checkNotNullParameter(avatarSkeleton, "avatarSkeleton");
        if (!this.isRiggedMesh || this.meshData == null || !this.meshData.isRiggedMesh()) {
            return false;
        }
        this.meshData.UpdateRiggedMatrices(avatarSkeleton);
        if (renderContext.getHasGL20() && this.meshData.riggingFitsGL20()) {
            this.meshData.PrepareInfluenceBuffers(renderContext);
            return true;
        }
        DirectByteBuffer rawBuffer = this.VertexBuffer.getRawBuffer();
        int i = this.FaceCount;
        for (int i2 = 0; i2 < i; i2++) {
            this.meshData.UpdateRigged(i2, rawBuffer, this.FaceVertexStartsCounts[i2 * 2]);
        }
        this.VertexBuffer.Reload(renderContext);
        return false;
    }

    public final int getFaceCount() {
        return this.FaceCount;
    }

    public final int getFaceFirstVertex(int i) {
        return this.FaceVertexStartsCounts[i * 2];
    }

    public final int getFaceID(int i) {
        return this.FaceIndexStartsCounts[i * 3];
    }

    public final int getFaceVertexCount(int i) {
        return this.FaceVertexStartsCounts[(i * 2) + 1];
    }

    public final int getVertexCount() {
        return this.VertexCount;
    }

    public final boolean hasExtendedBones() {
        MeshData meshData = this.meshData;
        if (meshData != null) {
            return meshData.hasExtendedBones();
        }
        return false;
    }

    public final boolean riggingFitsGL20() {
        if (!this.isRiggedMesh || this.meshData == null) {
            return false;
        }
        return this.meshData.riggingFitsGL20();
    }

}
