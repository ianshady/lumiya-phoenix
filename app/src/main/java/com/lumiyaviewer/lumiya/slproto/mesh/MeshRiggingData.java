package com.lumiyaviewer.lumiya.slproto.mesh;

import android.opengl.GLES20;
import android.opengl.Matrix;
import com.lumiyaviewer.lumiya.render.RenderContext;
import com.lumiyaviewer.lumiya.render.avatar.AvatarSkeleton;
import com.lumiyaviewer.lumiya.render.glres.buffers.GLLoadableBuffer;
import com.lumiyaviewer.lumiya.render.shaders.RiggedMeshProgram;
import com.lumiyaviewer.lumiya.render.shaders.RiggedMeshProgram30;
import com.lumiyaviewer.lumiya.utils.InternPool;
import com.lumiyaviewer.rawbuffers.DirectByteBuffer;
import java.util.Arrays;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: MeshRiggingData.kt */
/* JADX INFO: loaded from: classes7.dex */
@Metadata(d1 = {"\u0000R\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0015\n\u0000\n\u0002\u0010\u0014\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0007\b\u0016\u0018\u0000 &2\u00020\u0001:\u0001&B\u001f\b\u0002\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007¢\u0006\u0002\u0010\bJ\u001d\u0010\u000f\u001a\u00020\u00102\u0006\u0010\u0011\u001a\u00020\u00122\u0006\u0010\u0013\u001a\u00020\u0005H\u0000¢\u0006\u0002\b\u0014J\u0010\u0010\u0015\u001a\u00020\u00162\u0006\u0010\u0011\u001a\u00020\u0012H\u0002J\u000e\u0010\u0017\u001a\u00020\u00102\u0006\u0010\u0011\u001a\u00020\u0012J-\u0010\u0018\u001a\u00020\u00102\u0006\u0010\u0019\u001a\u00020\u001a2\u0006\u0010\u0013\u001a\u00020\u00052\u0006\u0010\u001b\u001a\u00020\u00162\u0006\u0010\u001c\u001a\u00020\fH\u0000¢\u0006\u0002\b\u001dJ\u0015\u0010\u001e\u001a\u00020\u00102\u0006\u0010\u001f\u001a\u00020 H\u0000¢\u0006\u0002\b!J\u0013\u0010\"\u001a\u00020\u00072\b\u0010#\u001a\u0004\u0018\u00010\u0001H\u0096\u0002J\u0006\u0010$\u001a\u00020\u0007J\u0006\u0010\u0006\u001a\u00020\u0007J\b\u0010%\u001a\u00020\fH\u0016R\u0010\u0010\t\u001a\u0004\u0018\u00010\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\fX\u0082D¢\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\r\u001a\u0004\u0018\u00010\u0005X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u000e\u001a\u0004\u0018\u00010\u0005X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006'"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/mesh/MeshRiggingData;", "", "joints", "", "jointMatrices", "", "hasExtendedBones", "", "([I[FZ)V", "glRiggingDataBuffer", "Lcom/lumiyaviewer/lumiya/render/glres/buffers/GLLoadableBuffer;", "hashCodeValue", "", "mappedJointMatrices", "mappedJointVectors", "PrepareInfluenceBuffers", "", "renderContext", "Lcom/lumiyaviewer/lumiya/render/RenderContext;", "fArr", "PrepareInfluenceBuffers$app_debug", "PrepareRiggingUniformBuffer", "Lcom/lumiyaviewer/rawbuffers/DirectByteBuffer;", "SetupBuffers30", "UpdateRigged", "meshFace", "Lcom/lumiyaviewer/lumiya/slproto/mesh/MeshFace;", "directByteBuffer", "i", "UpdateRigged$app_debug", "UpdateRiggedMatrices", "avatarSkeleton", "Lcom/lumiyaviewer/lumiya/render/avatar/AvatarSkeleton;", "UpdateRiggedMatrices$app_debug", "equals", "obj", "fitsGL20", "hashCode", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class MeshRiggingData {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final InternPool<MeshRiggingData> riggingDataPool = new InternPool<>();
    private GLLoadableBuffer glRiggingDataBuffer;
    private final boolean hasExtendedBones;
    private final int hashCodeValue;
    private final float[] jointMatrices;
    private final int[] joints;
    private float[] mappedJointMatrices;
    private float[] mappedJointVectors;

    public /* synthetic */ MeshRiggingData(int[] iArr, float[] fArr, boolean z, DefaultConstructorMarker defaultConstructorMarker) {
        this(iArr, fArr, z);
    }

    @JvmStatic
    public static final MeshRiggingData create(int[] iArr, float[] fArr, boolean z) {
        return INSTANCE.create(iArr, fArr, z);
    }

    private MeshRiggingData(int[] joints, float[] jointMatrices, boolean hasExtendedBones) {
        this.joints = joints;
        this.jointMatrices = jointMatrices;
        this.hasExtendedBones = hasExtendedBones;
        this.hashCodeValue = 0;
    }


    /* BUILD 9.190: skinning palette cache. Keyed
     * on (skeleton, poseVersion9190); palette
     * floats and the UBO staging buffer are reused
     * (no per-frame allocation). */
    private float[] palette9190;
    private AvatarSkeleton paletteSkeleton9190;
    private int palettePose9190 = -1;

    private final DirectByteBuffer PrepareRiggingUniformBuffer(RenderContext renderContext) {
        RiggedMeshProgram30 riggedMeshProgram30 = renderContext.currentRiggedMeshProgram;
        Intrinsics.checkNotNull(riggedMeshProgram30);
        int size = riggedMeshProgram30.uSkinPaletteBlockSize;
        if (size <= 0) {
            size = 256 * com.lumiyaviewer.lumiya.render
                    .Perf9190.BYTES_PER_JOINT_9190;
        }
        return new DirectByteBuffer(size);
    }

    public final void PrepareInfluenceBuffers$app_debug(RenderContext renderContext, float[] fArr) {
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        Intrinsics.checkNotNullParameter(fArr, "fArr");
        RiggedMeshProgram program = renderContext.getRiggedMeshProgram();
        Intrinsics.checkNotNull(program);
        GLES20.glUseProgram(program.getHandle());
        GLES20.glUniformMatrix4fv(program.uBindShapeMatrix, 1, false, fArr, 0);
        int i = program.uJointVectors;
        float[] fArr2 = this.mappedJointVectors;
        Intrinsics.checkNotNull(fArr2);
        GLES20.glUniform4fv(i, fArr2.length / 4, this.mappedJointVectors, 0);
    }

    public final void SetupBuffers30(RenderContext renderContext) {
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        if (this.glRiggingDataBuffer == null) {
            this.glRiggingDataBuffer = new GLLoadableBuffer(PrepareRiggingUniformBuffer(renderContext));
            this.palettePose9190 = -1;
            this.paletteSkeleton9190 = null;
        }
        AvatarSkeleton skeleton = renderContext.skinSkeleton9190;
        boolean recompute = skeleton != this.paletteSkeleton9190
                || skeleton == null
                || skeleton.poseVersion9190 != this.palettePose9190;
        int used = this.joints.length;
        if (recompute) {
            if (this.palette9190 == null
                    || this.palette9190.length
                            < used * com.lumiyaviewer.lumiya
                                    .render.Perf9190
                                    .FLOATS_PER_JOINT_9190) {
                this.palette9190 = new float[Math.max(1, used)
                        * com.lumiyaviewer.lumiya.render
                                .Perf9190
                                .FLOATS_PER_JOINT_9190];
            }
            if (skeleton == null) {
                com.lumiyaviewer.lumiya.render.Perf9190
                        .paletteNoSkeleton9190++;
            }
            com.lumiyaviewer.lumiya.render.Perf9190
                    .computePalette9190(
                            skeleton == null ? null
                                    : skeleton
                                            .getJointWorldMatrix(),
                            this.joints, this.jointMatrices,
                            this.palette9190);
            this.glRiggingDataBuffer.getRawBuffer()
                    .loadFromFloatArray(0, this.palette9190,
                            0, used * com.lumiyaviewer
                                    .lumiya.render.Perf9190
                                    .FLOATS_PER_JOINT_9190);
            this.paletteSkeleton9190 = skeleton;
            this.palettePose9190 = skeleton == null
                    ? -1 : skeleton.poseVersion9190;
            com.lumiyaviewer.lumiya.render.Perf9190
                    .paletteRecomputes9190++;
            com.lumiyaviewer.lumiya.render.Perf9190
                    .paletteJoints9190 += used;
            com.lumiyaviewer.lumiya.render.Perf9190
                    .paletteBytes9190 += (long) used
                    * com.lumiyaviewer.lumiya.render
                            .Perf9190.BYTES_PER_JOINT_9190;
            com.lumiyaviewer.lumiya.render.Perf9190
                    .lastJoints9190 = used;
            if (used > com.lumiyaviewer.lumiya.render
                    .Perf9190.maxJoints9190) {
                com.lumiyaviewer.lumiya.render.Perf9190
                        .maxJoints9190 = used;
            }
        } else {
            com.lumiyaviewer.lumiya.render.Perf9190
                    .paletteCacheHits9190++;
        }
        com.lumiyaviewer.lumiya.render.Perf9190
                .paletteBinds9190++;
        this.glRiggingDataBuffer.BindUniformDynamicRange9190(
                renderContext, 2,
                used * com.lumiyaviewer.lumiya.render
                        .Perf9190.BYTES_PER_JOINT_9190,
                recompute);
    }

    public final void UpdateRigged$app_debug(MeshFace meshFace, float[] fArr, DirectByteBuffer directByteBuffer, int i) {
        Intrinsics.checkNotNullParameter(meshFace, "meshFace");
        Intrinsics.checkNotNullParameter(fArr, "fArr");
        Intrinsics.checkNotNullParameter(directByteBuffer, "directByteBuffer");
        float[] fArr2 = this.mappedJointMatrices;
        Intrinsics.checkNotNull(fArr2);
        meshFace.UpdateRigged(directByteBuffer, i, fArr, fArr2);
    }

    public final void UpdateRiggedMatrices$app_debug(AvatarSkeleton avatarSkeleton) {
        Intrinsics.checkNotNullParameter(avatarSkeleton, "avatarSkeleton");
        if (this.mappedJointMatrices == null) {
            this.mappedJointMatrices = new float[this.joints.length * 16];
        }
        if (this.mappedJointVectors == null) {
            this.mappedJointVectors = new float[this.joints.length * 3 * 4];
        }
        float[] mappedMatrices = this.mappedJointMatrices;
        Intrinsics.checkNotNull(mappedMatrices);
        float[] mappedVectors = this.mappedJointVectors;
        Intrinsics.checkNotNull(mappedVectors);
        float[] fArr = avatarSkeleton.getJointWorldMatrix();
        int length = this.joints.length;
        for (int i = 0; i < length; i++) {
            if (this.joints[i] >= 0) {
                Matrix.multiplyMM(mappedMatrices, i * 16, fArr, this.joints[i] * 16, this.jointMatrices, i * 16);
            } else {
                Matrix.setIdentityM(mappedMatrices, i * 16);
            }
            for (int i2 = 0; i2 < 3; i2++) {
                mappedVectors[(i * 3 * 4) + (i2 * 4) + 0] = mappedMatrices[(i * 16) + i2 + 0];
                mappedVectors[(i * 3 * 4) + (i2 * 4) + 1] = mappedMatrices[(i * 16) + i2 + 4];
                mappedVectors[(i * 3 * 4) + (i2 * 4) + 2] = mappedMatrices[(i * 16) + i2 + 8];
                mappedVectors[(i * 3 * 4) + (i2 * 4) + 3] = mappedMatrices[(i * 16) + i2 + 12];
            }
        }
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || !Intrinsics.areEqual(getClass(), obj.getClass())) {
            return false;
        }
        MeshRiggingData meshRiggingData = (MeshRiggingData) obj;
        if (!Arrays.equals(this.joints, meshRiggingData.joints)) {
            return false;
        }
        if (!Arrays.equals(this.jointMatrices, meshRiggingData.jointMatrices)) {
            return false;
        }
        // UNIFIED6 (regression audit, B-2): hasExtendedBones is part of
        // identity. C31 restored the constant-0 hashCode, which made
        // interning live and governed by this equals alone; with the
        // flag omitted, an extended-bones rig could intern to an
        // earlier equal-arrays rig with flag=false, and an avatar whose
        // only extended mesh that was would build its AvatarSkeleton
        // WITHOUT extended bones (Bento ears/tail/wings/fingers lose
        // their bones), deterministically per outfit combination.
        return this.hasExtendedBones == meshRiggingData.hasExtendedBones;
    }

    public int hashCode() {
        return this.hashCodeValue;
    }

    /* BUILD 9.191 outfit compilation: read-only
     * views of the used-joint list and inverse-bind
     * matrices (16 floats per used joint). Callers
     * must not mutate; palette entries deduplicate
     * on exact float equality of these values. */
    public final int[] joints9191() {
        return this.joints;
    }

    public final float[] jointMatrices9191() {
        return this.jointMatrices;
    }

    public final boolean fitsGL20() {
        return this.joints.length <= 52;
    }

    /* JADX INFO: renamed from: hasExtendedBones, reason: from getter */
    public final boolean getHasExtendedBones() {
        return this.hasExtendedBones;
    }

    /* JADX INFO: renamed from: hashCode, reason: from getter */
    public int getHashCodeValue() {
        return this.hashCodeValue;
    }

    /* JADX INFO: compiled from: MeshRiggingData.kt */
    @Metadata(d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0015\n\u0000\n\u0002\u0010\u0014\n\u0000\n\u0002\u0010\u000b\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J \u0010\u0006\u001a\u00020\u00052\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\fH\u0007R\u0014\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u0004X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\r"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/mesh/MeshRiggingData$Companion;", "", "()V", "riggingDataPool", "Lcom/lumiyaviewer/lumiya/utils/InternPool;", "Lcom/lumiyaviewer/lumiya/slproto/mesh/MeshRiggingData;", "create", "iArr", "", "fArr", "", "z", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final MeshRiggingData create(int[] iArr, float[] fArr, boolean z) {
            Intrinsics.checkNotNullParameter(iArr, "iArr");
            Intrinsics.checkNotNullParameter(fArr, "fArr");
            return (MeshRiggingData) MeshRiggingData.riggingDataPool.intern(new MeshRiggingData(iArr, fArr, z, null));
        }
    }
}
