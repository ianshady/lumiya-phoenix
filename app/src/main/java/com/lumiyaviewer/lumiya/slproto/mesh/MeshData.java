package com.lumiyaviewer.lumiya.slproto.mesh;

import android.opengl.GLES20;
import androidx.constraintlayout.core.motion.utils.TypedValues;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Maps;
import com.google.common.collect.UnmodifiableIterator;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.GlobalOptions;
import com.lumiyaviewer.lumiya.render.RenderContext;
import com.lumiyaviewer.lumiya.render.avatar.AvatarSkeleton;
import com.lumiyaviewer.lumiya.render.glres.buffers.GLLoadableBuffer;
import com.lumiyaviewer.lumiya.render.shaders.RiggedMeshProgram;
import com.lumiyaviewer.lumiya.render.shaders.RiggedMeshProgram30;
import com.lumiyaviewer.lumiya.slproto.avatar.SLAttachmentPoint;
import com.lumiyaviewer.lumiya.slproto.avatar.SLDefaultSkeleton;
import com.lumiyaviewer.lumiya.slproto.avatar.SLSkeletonBone;
import com.lumiyaviewer.lumiya.slproto.avatar.SLSkeletonBoneID;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDException;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDValueTypeException;
import com.lumiyaviewer.rawbuffers.DirectByteBuffer;
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.File;
import java.io.IOException;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.zip.InflaterInputStream;
import kotlin.Metadata;
import kotlin.io.FilesKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: MeshData.kt */
/* JADX INFO: loaded from: classes7.dex */
@Metadata(d1 = {"\u0000~\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0014\n\u0000\n\u0002\u0010\u0011\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0007\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0002\b\u0005\b\u0016\u0018\u0000 12\u00020\u0001:\u00011B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u000e\u0010\u0017\u001a\u00020\u00182\u0006\u0010\u0019\u001a\u00020\u001aJ\u000e\u0010\u001b\u001a\u00020\u00182\u0006\u0010\u001c\u001a\u00020\u001dJ\u0016\u0010\u001e\u001a\u00020\u00182\u0006\u0010\u001c\u001a\u00020\u001d2\u0006\u0010\u001f\u001a\u00020 J\u000e\u0010!\u001a\u00020\u00182\u0006\u0010\u001c\u001a\u00020\u001dJ\u0016\u0010\"\u001a\u00020\u00182\u0006\u0010\u001c\u001a\u00020\u001d2\u0006\u0010\u001f\u001a\u00020 J\u001e\u0010#\u001a\u00020\u00182\u0006\u0010\u001f\u001a\u00020 2\u0006\u0010$\u001a\u00020%2\u0006\u0010&\u001a\u00020 J\u000e\u0010'\u001a\u00020\u00182\u0006\u0010(\u001a\u00020)J\u0010\u0010*\u001a\u0004\u0018\u00010\t2\u0006\u0010\u001f\u001a\u00020 J\u0006\u0010+\u001a\u00020 J\u0006\u0010,\u001a\u00020-J\u0006\u0010.\u001a\u00020-J\b\u0010/\u001a\u00020\u0016H\u0002J\u0006\u00100\u001a\u00020-R\u0010\u0010\u0005\u001a\u0004\u0018\u00010\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\u0007\u001a\f\u0012\u0006\u0012\u0004\u0018\u00010\t\u0018\u00010\bX\u0082\u000e¢\u0006\u0004\n\u0002\u0010\nR\u0010\u0010\u000b\u001a\u0004\u0018\u00010\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\r\u001a\u0004\u0018\u00010\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u001c\u0010\u000e\u001a\u0010\u0012\u0004\u0012\u00020\u0010\u0012\u0004\u0012\u00020\u0006\u0018\u00010\u000fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0011\u001a\u00020\u0012X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0013\u001a\u0004\u0018\u00010\u0014X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0015\u001a\u0004\u0018\u00010\u0016X\u0082\u000e¢\u0006\u0002\n\u0000¨\u00062"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/mesh/MeshData;", "", "file", "Ljava/io/File;", "(Ljava/io/File;)V", "bindShapeMatrix", "", "faces", "", "Lcom/lumiyaviewer/lumiya/slproto/mesh/MeshFace;", "[Lcom/lumiyaviewer/lumiya/slproto/mesh/MeshFace;", "glJointIndexBuffer", "Lcom/lumiyaviewer/lumiya/render/glres/buffers/GLLoadableBuffer;", "glWeightsBuffer", "jointTranslations", "Lcom/google/common/collect/ImmutableMap;", "Lcom/lumiyaviewer/lumiya/slproto/avatar/SLSkeletonBoneID;", "pelvisOffset", "", "riggingData", "Lcom/lumiyaviewer/lumiya/slproto/mesh/MeshRiggingData;", "weightsBuffer", "Lcom/lumiyaviewer/lumiya/slproto/mesh/MeshWeightsBuffer;", "ApplyJointTranslations", "", "meshJointTranslations", "Lcom/lumiyaviewer/lumiya/slproto/mesh/MeshJointTranslations;", "PrepareInfluenceBuffers", "renderContext", "Lcom/lumiyaviewer/lumiya/render/RenderContext;", "PrepareInfluencesForFace", "i", "", "SetupBuffers30", "SetupFace30", "UpdateRigged", "directByteBuffer", "Lcom/lumiyaviewer/rawbuffers/DirectByteBuffer;", "i2", "UpdateRiggedMatrices", "avatarSkeleton", "Lcom/lumiyaviewer/lumiya/render/avatar/AvatarSkeleton;", "getFace", "getFaceCount", "hasExtendedBones", "", "isRiggedMesh", "makeInfluenceBuffers", "riggingFitsGL20", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class MeshData {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static int MAX_RIGGED_MESH_JOINTS = 256;
    /* BUILD 9.96: whole-file + inflated-block caps
     * (were unbounded readBytes / inflater reads). */
    public static final long MAX_MESH_FILE_BYTES =
            32L * 1024L * 1024L;
    public static final long MAX_INFLATED_BYTES =
            64L * 1024L * 1024L;

    public static final class CappedInputStream
            extends java.io.FilterInputStream {
        private final long cap;
        private long total;
        public CappedInputStream(java.io.InputStream in, long cap) {
            super(in);
            this.cap = cap;
        }
        private void account(long n) throws IOException {
            if (n > 0) {
                total += n;
                if (total > cap) {
                    throw new IOException(
                            "inflated mesh block exceeds cap");
                }
            }
        }
        @Override public int read() throws IOException {
            int r = super.read();
            if (r >= 0) account(1);
            return r;
        }
        @Override public int read(byte[] b, int off, int len)
                throws IOException {
            int r = super.read(b, off, len);
            account(r);
            return r;
        }
    }
    private float[] bindShapeMatrix;
    private MeshFace[] faces;
    /* BUILD 9.103: LOD provenance for the Dev scan --
     * ordinal actually decoded (after walk-down) and
     * present-block mask (bit per ordinal high..lowest);
     * submeshes assets: selected -1, mask 0.
     * Behaviour-neutral recording. */
    public int lodOrdinalSelected = -1;
    public int lodPresentMask = 0;
    public boolean lodSubmeshesForm = false;
    private GLLoadableBuffer glJointIndexBuffer;
    private GLLoadableBuffer glWeightsBuffer;
    private ImmutableMap<SLSkeletonBoneID, float[]> jointTranslations;
    // UNIFIED10 (Fix 1 -- override provenance alignment): the mesh asset
    // UUID this MeshData was loaded for. MeshData is constructed from a
    // cache File only, so the UUID is supplied by MeshCache (its resource
    // key) immediately after construction. The reference viewer keys every
    // joint override and pelvis fixup by this mesh UUID; Lumiya previously
    // never carried it here, which is what forced the flattened merge in
    // ApplyJointTranslations.
    private UUID meshId;
    // BUILD 47 (F1 -- lock-scale, census-vs-build46-audit.md): the skin
    // block's lock_scale_if_joint_position flag, parsed in the
    // constructor below. Verified key/format against the Linden source
    // in-tree (ll-viewer-ref/indra/llprimitive/llmodel.cpp,
    // LLMeshSkinInfo LLSD parse: skin["lock_scale_if_joint_position"]
    // .asBoolean(), absent key == false; serialization writes the key
    // only when true). Carried into the override accumulator by
    // ApplyJointTranslations.
    private boolean lockScaleIfJointPosition;
    // BUILD 9.70 (Holly Solarian ears/brows): this mesh's
    // attachment-point palette overrides (palette slot
    // >= 159 -> float[4] {localX, localY, localZ,
    // basisDivisor}), derived at parse time by
    // deriveAttachmentOverrides from the inverse bind
    // matrices (admitted alt-bind entries win). Null when
    // the mesh derives none -- the standard-rig case, in
    // which the LAD offsets stand bit-identically.
    private Map<Integer, float[]> attachmentOverrides;
    private float pelvisOffset;
    private MeshRiggingData riggingData;
    private MeshWeightsBuffer weightsBuffer;


    public static final int getMAX_RIGGED_MESH_JOINTS() {
        return INSTANCE.getMAX_RIGGED_MESH_JOINTS();
    }

    public static final void setMAX_RIGGED_MESH_JOINTS(int i) {
        INSTANCE.setMAX_RIGGED_MESH_JOINTS(i);
    }

    /* JADX WARN: Code duplicated, block: B:100:0x029f A[Catch: LLSDException -> 0x02b1, TryCatch #8 {LLSDException -> 0x02b1, blocks: (B:84:0x024b, B:86:0x0262, B:95:0x027b, B:97:0x0285, B:100:0x029f, B:103:0x02a8), top: B:220:0x024b }] */
    /* JADX WARN: Code duplicated, block: B:108:0x02c2  */
    /* JADX WARN: Code duplicated, block: B:112:0x02d2 A[ADDED_TO_REGION, REMOVE] */
    /* JADX WARN: Code duplicated, block: B:113:0x02da A[ADDED_TO_REGION] */
    /* JADX WARN: Code duplicated, block: B:116:0x02ed A[Catch: LLSDException -> 0x041c, TryCatch #13 {LLSDException -> 0x041c, blocks: (B:110:0x02cc, B:114:0x02dc, B:116:0x02ed, B:118:0x02f0, B:121:0x02fb), top: B:229:0x02cc }] */
    /* JADX WARN: Code duplicated, block: B:118:0x02f0 A[Catch: LLSDException -> 0x041c, TryCatch #13 {LLSDException -> 0x041c, blocks: (B:110:0x02cc, B:114:0x02dc, B:116:0x02ed, B:118:0x02f0, B:121:0x02fb), top: B:229:0x02cc }] */
    /* JADX WARN: Code duplicated, block: B:121:0x02fb A[Catch: LLSDException -> 0x041c, TRY_LEAVE, TryCatch #13 {LLSDException -> 0x041c, blocks: (B:110:0x02cc, B:114:0x02dc, B:116:0x02ed, B:118:0x02f0, B:121:0x02fb), top: B:229:0x02cc }] */
    /* JADX WARN: Code duplicated, block: B:124:0x031b  */
    /* JADX WARN: Code duplicated, block: B:131:0x034f A[Catch: LLSDException -> 0x0415, TryCatch #14 {LLSDException -> 0x0415, blocks: (B:129:0x0347, B:131:0x034f, B:133:0x0363, B:136:0x036c, B:137:0x0382, B:140:0x038b, B:142:0x0396, B:144:0x039a, B:146:0x039f, B:148:0x03ae, B:149:0x03bb, B:127:0x032f), top: B:231:0x032f }] */
    /* JADX WARN: Code duplicated, block: B:133:0x0363 A[Catch: LLSDException -> 0x0415, TryCatch #14 {LLSDException -> 0x0415, blocks: (B:129:0x0347, B:131:0x034f, B:133:0x0363, B:136:0x036c, B:137:0x0382, B:140:0x038b, B:142:0x0396, B:144:0x039a, B:146:0x039f, B:148:0x03ae, B:149:0x03bb, B:127:0x032f), top: B:231:0x032f }] */
    /* JADX WARN: Code duplicated, block: B:136:0x036c A[Catch: LLSDException -> 0x0415, LOOP:4: B:134:0x0368->B:136:0x036c, LOOP_END, TryCatch #14 {LLSDException -> 0x0415, blocks: (B:129:0x0347, B:131:0x034f, B:133:0x0363, B:136:0x036c, B:137:0x0382, B:140:0x038b, B:142:0x0396, B:144:0x039a, B:146:0x039f, B:148:0x03ae, B:149:0x03bb, B:127:0x032f), top: B:231:0x032f }] */
    /* JADX WARN: Code duplicated, block: B:140:0x038b A[Catch: LLSDException -> 0x0415, TryCatch #14 {LLSDException -> 0x0415, blocks: (B:129:0x0347, B:131:0x034f, B:133:0x0363, B:136:0x036c, B:137:0x0382, B:140:0x038b, B:142:0x0396, B:144:0x039a, B:146:0x039f, B:148:0x03ae, B:149:0x03bb, B:127:0x032f), top: B:231:0x032f }] */
    /* JADX WARN: Code duplicated, block: B:142:0x0396 A[Catch: LLSDException -> 0x0415, TryCatch #14 {LLSDException -> 0x0415, blocks: (B:129:0x0347, B:131:0x034f, B:133:0x0363, B:136:0x036c, B:137:0x0382, B:140:0x038b, B:142:0x0396, B:144:0x039a, B:146:0x039f, B:148:0x03ae, B:149:0x03bb, B:127:0x032f), top: B:231:0x032f }] */
    /* JADX WARN: Code duplicated, block: B:144:0x039a A[Catch: LLSDException -> 0x0415, TryCatch #14 {LLSDException -> 0x0415, blocks: (B:129:0x0347, B:131:0x034f, B:133:0x0363, B:136:0x036c, B:137:0x0382, B:140:0x038b, B:142:0x0396, B:144:0x039a, B:146:0x039f, B:148:0x03ae, B:149:0x03bb, B:127:0x032f), top: B:231:0x032f }] */
    /* JADX WARN: Code duplicated, block: B:151:0x03c2  */
    /* JADX WARN: Code duplicated, block: B:154:0x03cb  */
    /* JADX WARN: Code duplicated, block: B:156:0x03df  */
    /* JADX WARN: Code duplicated, block: B:159:0x03eb A[Catch: LLSDException -> 0x0410, TRY_LEAVE, TryCatch #10 {LLSDException -> 0x0410, blocks: (B:155:0x03cd, B:157:0x03e3, B:159:0x03eb), top: B:223:0x03cd }] */
    /* JADX WARN: Code duplicated, block: B:165:0x040b  */
    /* JADX WARN: Code duplicated, block: B:174:0x0432  */
    /* JADX WARN: Code duplicated, block: B:177:0x0447 A[ADDED_TO_REGION] */
    /* JADX WARN: Code duplicated, block: B:184:0x0462 A[Catch: LLSDException -> 0x046c, TryCatch #6 {LLSDException -> 0x046c, blocks: (B:180:0x044c, B:182:0x0458, B:183:0x045f, B:185:0x0468, B:184:0x0462), top: B:216:0x0445 }] */
    /* JADX WARN: Code duplicated, block: B:220:0x024b A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:246:0x00df A[EDGE_INSN: B:246:0x00df->B:36:0x00df BREAK  A[LOOP:9: B:28:0x00bf->B:35:0x00d9], SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:249:0x010c A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:27:0x00b1 A[Catch: LLSDException -> 0x018a, TRY_ENTER, TryCatch #5 {LLSDException -> 0x018a, blocks: (B:16:0x007a, B:19:0x008a, B:50:0x0115, B:27:0x00b1, B:28:0x00bf), top: B:214:0x007a }] */
    /* JADX WARN: Code duplicated, block: B:30:0x00c4 A[Catch: LLSDException -> 0x00a0, TRY_ENTER, TryCatch #1 {LLSDException -> 0x00a0, blocks: (B:21:0x0091, B:23:0x0097, B:30:0x00c4, B:32:0x00cc, B:34:0x00d2, B:35:0x00d9, B:37:0x00e1, B:39:0x00e9, B:41:0x00f7, B:43:0x00fd), top: B:207:0x0091 }] */
    /* JADX WARN: Code duplicated, block: B:37:0x00e1 A[Catch: LLSDException -> 0x00a0, TryCatch #1 {LLSDException -> 0x00a0, blocks: (B:21:0x0091, B:23:0x0097, B:30:0x00c4, B:32:0x00cc, B:34:0x00d2, B:35:0x00d9, B:37:0x00e1, B:39:0x00e9, B:41:0x00f7, B:43:0x00fd), top: B:207:0x0091 }] */
    /* JADX WARN: Code duplicated, block: B:39:0x00e9 A[Catch: LLSDException -> 0x00a0, TryCatch #1 {LLSDException -> 0x00a0, blocks: (B:21:0x0091, B:23:0x0097, B:30:0x00c4, B:32:0x00cc, B:34:0x00d2, B:35:0x00d9, B:37:0x00e1, B:39:0x00e9, B:41:0x00f7, B:43:0x00fd), top: B:207:0x0091 }] */
    /* JADX WARN: Code duplicated, block: B:47:0x010f  */
    /* JADX WARN: Code duplicated, block: B:50:0x0115 A[Catch: LLSDException -> 0x018a, TRY_ENTER, TRY_LEAVE, TryCatch #5 {LLSDException -> 0x018a, blocks: (B:16:0x007a, B:19:0x008a, B:50:0x0115, B:27:0x00b1, B:28:0x00bf), top: B:214:0x007a }] */
    /* JADX WARN: Code duplicated, block: B:54:0x015b A[Catch: LLSDException -> 0x0471, LOOP:11: B:53:0x0159->B:54:0x015b, LOOP_END, TryCatch #9 {LLSDException -> 0x0471, blocks: (B:61:0x01a3, B:63:0x01a9, B:65:0x01b2, B:67:0x01bb, B:68:0x01c9, B:69:0x01cb, B:71:0x01d1, B:73:0x020b, B:75:0x0214, B:64:0x01ae, B:52:0x0122, B:54:0x015b, B:55:0x0171, B:56:0x017e, B:57:0x0189), top: B:222:0x0078 }] */
    /* JADX WARN: Code duplicated, block: B:56:0x017e A[Catch: LLSDException -> 0x0471, TryCatch #9 {LLSDException -> 0x0471, blocks: (B:61:0x01a3, B:63:0x01a9, B:65:0x01b2, B:67:0x01bb, B:68:0x01c9, B:69:0x01cb, B:71:0x01d1, B:73:0x020b, B:75:0x0214, B:64:0x01ae, B:52:0x0122, B:54:0x015b, B:55:0x0171, B:56:0x017e, B:57:0x0189), top: B:222:0x0078 }] */
    /* JADX WARN: Code duplicated, block: B:71:0x01d1 A[Catch: LLSDException -> 0x0471, TryCatch #9 {LLSDException -> 0x0471, blocks: (B:61:0x01a3, B:63:0x01a9, B:65:0x01b2, B:67:0x01bb, B:68:0x01c9, B:69:0x01cb, B:71:0x01d1, B:73:0x020b, B:75:0x0214, B:64:0x01ae, B:52:0x0122, B:54:0x015b, B:55:0x0171, B:56:0x017e, B:57:0x0189), top: B:222:0x0078 }] */
    /* JADX WARN: Code duplicated, block: B:73:0x020b A[Catch: LLSDException -> 0x0471, TryCatch #9 {LLSDException -> 0x0471, blocks: (B:61:0x01a3, B:63:0x01a9, B:65:0x01b2, B:67:0x01bb, B:68:0x01c9, B:69:0x01cb, B:71:0x01d1, B:73:0x020b, B:75:0x0214, B:64:0x01ae, B:52:0x0122, B:54:0x015b, B:55:0x0171, B:56:0x017e, B:57:0x0189), top: B:222:0x0078 }] */
    /* JADX WARN: Code duplicated, block: B:75:0x0214 A[Catch: LLSDException -> 0x0471, TRY_LEAVE, TryCatch #9 {LLSDException -> 0x0471, blocks: (B:61:0x01a3, B:63:0x01a9, B:65:0x01b2, B:67:0x01bb, B:68:0x01c9, B:69:0x01cb, B:71:0x01d1, B:73:0x020b, B:75:0x0214, B:64:0x01ae, B:52:0x0122, B:54:0x015b, B:55:0x0171, B:56:0x017e, B:57:0x0189), top: B:222:0x0078 }] */
    /* JADX WARN: Code duplicated, block: B:78:0x022c  */
    /* JADX WARN: Code duplicated, block: B:81:0x0236 A[Catch: LLSDException -> 0x0425, TRY_LEAVE, TryCatch #7 {LLSDException -> 0x0425, blocks: (B:79:0x0230, B:81:0x0236), top: B:218:0x0230 }] */
    /* JADX WARN: Code duplicated, block: B:86:0x0262 A[Catch: LLSDException -> 0x02b1, TryCatch #8 {LLSDException -> 0x02b1, blocks: (B:84:0x024b, B:86:0x0262, B:95:0x027b, B:97:0x0285, B:100:0x029f, B:103:0x02a8), top: B:220:0x024b }] */
    /* JADX WARN: Code duplicated, block: B:87:0x0267  */
    /* JADX WARN: Code duplicated, block: B:90:0x026d  */
    /* JADX WARN: Code duplicated, block: B:92:0x0273  */
    /* JADX WARN: Code duplicated, block: B:93:0x0274  */
    /* JADX WARN: Code duplicated, block: B:94:0x0277  */
    /* JADX WARN: Code duplicated, block: B:97:0x0285 A[Catch: LLSDException -> 0x02b1, TryCatch #8 {LLSDException -> 0x02b1, blocks: (B:84:0x024b, B:86:0x0262, B:95:0x027b, B:97:0x0285, B:100:0x029f, B:103:0x02a8), top: B:220:0x024b }] */
    /* JADX WARN: Code duplicated, block: B:98:0x0299  */
    /* BUILD 9.45: pure LOD-block selection. Requested
     * ordinal first, then walk DOWN (lower detail) before
     * UP, Firestorm getActualMeshLOD order -- but the up
     * walk stops at the user's ceiling ordinal, so a
     * tiered request can never decode above the Mesh
     * rendering setting. present[] is indexed by ordinal
     * (high 0 .. lowest 3). Returns -1 when nothing at or
     * below the ceiling exists, or the ceiling is
     * disabled (4). */
    public static int selectLodOrdinal(int requestedOrdinal,
                                       int ceilingOrdinal,
                                       boolean[] present) {
        if (ceilingOrdinal >= 4 || present == null) {
            return -1;
        }
        int requested = requestedOrdinal;
        if (requested < ceilingOrdinal) {
            requested = ceilingOrdinal;
        }
        if (requested > 3) {
            requested = 3;
        }
        for (int ordinal = requested; ordinal <= 3; ordinal++) {
            if (ordinal < present.length && present[ordinal]) {
                return ordinal;
            }
        }
        for (int ordinal = requested - 1;
                ordinal >= ceilingOrdinal; ordinal--) {
            if (ordinal < present.length && present[ordinal]) {
                return ordinal;
            }
        }
        return -1;
    }

    public MeshData(File file) throws IOException, LLSDValueTypeException {
        this(file, GlobalOptions.INSTANCE.getInstance().meshRendering,
                GlobalOptions.INSTANCE.getInstance().meshRendering);
    }

    /* BUILD 9.45: decode at a requested LOD (dynamic LOD
     * tier) under the user's ceiling. The asset file
     * already carries every LOD block, so a tier decode is
     * local work only -- no extra fetch. glTF-style
     * submeshes assets have no LOD blocks and stay
     * tier-invariant below. */
    public MeshData(File file,
                    GlobalOptions.MeshRendering requested,
                    GlobalOptions.MeshRendering ceiling)
            throws IOException, LLSDValueTypeException {
        Intrinsics.checkNotNullParameter(file, "file");
        GlobalOptions.MeshRendering meshRendering = requested;
        if (meshRendering == GlobalOptions.MeshRendering.disabled
                || ceiling == GlobalOptions.MeshRendering.disabled) {
            throw new IOException("Mesh rendering is disabled");
        }
        Debug.Printf("loading file '%s'", file.toString());
        float[] floats = null;
        int[] ints = null;
        float[] floats2 = null;
        int boneIndex = 0;
        boolean hasExtendedBonesFlag = false;
        EnumMap<SLSkeletonBoneID, float[]> enumMap = null;
        float pelvisOff = 0.0f;
        // BUILD 47 (F1/F4): the skin block's lock-scale flag, and whether
        // this mesh's alt-bind block passes Firestorm's admission gate
        // (bindCnt > 0 && bindCnt == jointCnt) -- the pelvis fixup is
        // folded only for admitted meshes (see the assignment at the end
        // of this constructor).
        boolean lockScaleFlag = false;
        boolean altBindAdmitted = false;
        // BUILD 9.70: the admitted alt-bind matrices, kept
        // for the attachment-override derivation below
        // (null unless the alt block passes the same
        // admission gate as the bone overrides).
        float[] altFloats = null;
        try {
            if (file.length() > MAX_MESH_FILE_BYTES) {
                throw new IOException("mesh file too large: "
                        + file.length());
            }
            byte[] bytes = FilesKt.readBytes(file);
            ByteArrayInputStream bais = new ByteArrayInputStream(bytes);
            DataInputStream dataInputStream = new DataInputStream(bais);
            LLSDNode fromBinary = LLSDNode.INSTANCE.fromBinary(dataInputStream);
            long headerOffset = (long) (bytes.length - bais.available());
            if (fromBinary.keyExists("submeshes") || fromBinary.keyExists("submesh_materials")) {
                this.lodSubmeshesForm = true;
                LLSDNode subNode = fromBinary.keyExists("submeshes") ? fromBinary.byKey("submeshes") : fromBinary.byKey("submesh_materials");
                int count = subNode.getCount();
                MeshFace[] faceArr = new MeshFace[count];
                for (int j = 0; j < count; j++) {
                    faceArr[j] = new MeshFace(subNode.byIndex(j));
                }
                this.faces = faceArr;
            } else {
                LLSDNode lsdNode = null;
                GlobalOptions.MeshRendering[] valuesCustom = GlobalOptions.MeshRendering.values();
                boolean[] present = new boolean[4];
                for (int ordinal = 0; ordinal < 4; ordinal++) {
                    String lodName = valuesCustom[ordinal].getLodName();
                    present[ordinal] = lodName != null
                            && fromBinary.keyExists(lodName);
                }
                int selected = selectLodOrdinal(meshRendering.ordinal(),
                        ceiling.ordinal(), present);
                this.lodOrdinalSelected = selected;
                for (int o = 0; o < 4; o++) {
                    if (present[o]) {
                        this.lodPresentMask |= (1 << o);
                    }
                }
                if (selected >= 0) {
                    lsdNode = fromBinary.byKey(
                            valuesCustom[selected].getLodName());
                }
                if (lsdNode == null) {
                    throw new IOException("Mesh LOD not found");
                }
                int lodOffset = (int) (((long) lsdNode.byKey("offset").asInt()) + headerOffset);
                if (lodOffset < 0 || lodOffset >= bytes.length) {
                    throw new IOException("mesh LOD offset out of bounds");
                }
                ByteArrayInputStream lodBais = new ByteArrayInputStream(bytes, lodOffset, bytes.length - lodOffset);
                InflaterInputStream inflaterInputStream = new InflaterInputStream(lodBais);
                java.io.InputStream cappedLod = new CappedInputStream(inflaterInputStream, MAX_INFLATED_BYTES);
                DataInputStream dataInputStream2 = new DataInputStream(cappedLod);
                LLSDNode fromBinary2 = LLSDNode.INSTANCE.fromBinary(dataInputStream2);
                int count = fromBinary2.getCount();
                MeshFace[] faceArr = new MeshFace[count];
                for (int j = 0; j < count; j++) {
                    faceArr[j] = new MeshFace(fromBinary2.byIndex(j));
                }
                this.faces = faceArr;
                dataInputStream2.close();
                inflaterInputStream.close();
            }
            if (fromBinary.keyExists("skin")) {
                int skinOffset = (int) (((long) fromBinary.byKey("skin").byKey("offset").asInt()) + headerOffset);
                if (skinOffset < 0 || skinOffset >= bytes.length) {
                    throw new IOException("mesh skin offset out of bounds");
                }
                ByteArrayInputStream skinBais = new ByteArrayInputStream(bytes, skinOffset, bytes.length - skinOffset);
                InflaterInputStream inflaterInputStream2 = new InflaterInputStream(skinBais);
                java.io.InputStream cappedSkin = new CappedInputStream(inflaterInputStream2, MAX_INFLATED_BYTES);
                DataInputStream dataInputStream3 = new DataInputStream(cappedSkin);
                LLSDNode fromBinary3 = LLSDNode.INSTANCE.fromBinary(dataInputStream3);
                dataInputStream3.close();
                inflaterInputStream2.close();
                if (fromBinary3.keyExists("bind_shape_matrix")) {
                    LLSDNode bsmNode = fromBinary3.byKey("bind_shape_matrix");
                    float[] bsmFloats = new float[16];
                    for (int k = 0; k < 16; k++) {
                        bsmFloats[k] = (float) bsmNode.byIndex(k).asDouble();
                    }
                    floats = bsmFloats;
                }
                // BUILD 47 (F1): the lock-scale flag, same skin LLSD map
                // as bind_shape_matrix / joint_names / pelvis_offset.
                // Linden LLMeshSkinInfo reads it as a boolean and
                // defaults it to false when the key is absent (the
                // serializer omits the key when false), so absence here
                // is a genuine false, not missing data.
                if (fromBinary3.keyExists("lock_scale_if_joint_position")) {
                    lockScaleFlag = fromBinary3.byKey("lock_scale_if_joint_position").asBoolean();
                }
                if (fromBinary3.keyExists("joint_names")) {
                    LLSDNode jointNamesNode = fromBinary3.byKey("joint_names");
                    int min = Math.min(jointNamesNode.getCount(), MAX_RIGGED_MESH_JOINTS);
                    int[] ints2 = new int[min];
                    for (int m = 0; m < min; m++) {
                        String jointName = jointNamesNode.byIndex(m).asString();
                        SLSkeletonBoneID boneId = SLSkeletonBoneID.bones.get(jointName);
                        int ordinal3 = boneId != null ? boneId.ordinal() : -1;
                        if (boneId != null && ordinal3 != -1) {
                            boneIndex = ordinal3;
                        } else {
                            SLAttachmentPoint attachmentPoint = SLAttachmentPoint.pointsByName.get(jointName);
                            if (attachmentPoint != null) {
                                boneId = attachmentPoint.getBone();
                                boneIndex = attachmentPoint.getNonHUDindex() + SLSkeletonBoneID.VALUES.length;
                            } else {
                                boneIndex = ordinal3;
                            }
                        }
                        if (boneId != null && boneId.getIsExtended()) {
                            hasExtendedBonesFlag = true;
                        }
                        ints2[m] = boneIndex;
                    }
                    ints = ints2;
                }
                if (!fromBinary3.keyExists("inverse_bind_matrix")) {
                    floats2 = null;
                } else if (ints == null) {
                    floats2 = null;
                } else {
                    LLSDNode ibmNode = fromBinary3.byKey("inverse_bind_matrix");
                    float[] ibmFloats = new float[ints.length * 16];
                    int count2 = ibmNode.getCount();
                    for (int n = 0; n < count2; n++) {
                        if (n < ints.length) {
                            LLSDNode matrixNode = ibmNode.byIndex(n);
                            for (int i6 = 0; i6 < 16; i6++) {
                                ibmFloats[(n * 16) + i6] = (float) matrixNode.byIndex(i6).asDouble();
                            }
                        }
                    }
                    floats2 = ibmFloats;
                    Debug.Printf("inverseBindMatrix count %d", Integer.valueOf(ibmNode.getCount()));
                }
                if (fromBinary3.keyExists("alt_inverse_bind_matrix")) {
                    LLSDNode altIbmNode = fromBinary3.byKey("alt_inverse_bind_matrix");
                    float[] floats3 = new float[altIbmNode.getCount() * 16];
                    int count3 = altIbmNode.getCount();
                    for (int i7 = 0; i7 < count3; i7++) {
                        LLSDNode matrixNode2 = altIbmNode.byIndex(i7);
                        for (int i8 = 0; i8 < 16; i8++) {
                            floats3[(i7 * 16) + i8] = (float) matrixNode2.byIndex(i8).asDouble();
                        }
                    }
                    // Correction 29 (deliberate deviation, Firestorm rule):
                    // validity gate -- a mesh's alt-bind translations are
                    // admitted as joint-position overrides only when the alt
                    // matrix count equals the joint_names count, mirroring
                    // LLVOAvatar::addAttachmentOverridesForObject
                    // (indra/newview/llvoavatar.cpp:7836-7845: bindCnt > 0 &&
                    // bindCnt == jointCnt, else the mesh's overrides are
                    // ignored). Previously a short alt array was indexed out
                    // of bounds below and a long one silently truncated.
                    // (ints.length is joint_names capped at
                    // MAX_RIGGED_MESH_JOINTS, as everywhere in this parse.)
                    if (ints != null && count3 == ints.length) {
                        // BUILD 47 (F4): Firestorm's gate is bindCnt > 0
                        // && bindCnt == jointCnt; the count half is the
                        // C29 condition above, the > 0 half is recorded
                        // here for the pelvis-fixup fold.
                        altBindAdmitted = count3 > 0;
                        if (altBindAdmitted) {
                            altFloats = floats3;
                        }
                        EnumMap<SLSkeletonBoneID, float[]> map = new EnumMap<>(SLSkeletonBoneID.class);
                        for (int i9 = 0; i9 < ints.length; i9++) {
                            int idx = ints[i9];
                            if (idx >= 0 && idx < SLSkeletonBoneID.VALUES.length) {
                                SLSkeletonBoneID bone = SLSkeletonBoneID.VALUES[idx];
                                float[] floats4 = new float[3];
                                for (int i11 = 0; i11 < 3; i11++) {
                                    floats4[i11] = floats3[(i9 * 16) + 12 + i11];
                                }
                                // BUILD 47 (F3 -- per-mesh admission
                                // threshold, census-vs-build46-audit.md):
                                // Firestorm admits a mesh's joint-position
                                // override only when that mesh's own
                                // translation clears LLJoint::
                                // aboveJointPosThreshold against the bone
                                // default (llvoavatar.cpp ~7873). Lumiya
                                // applied the threshold only later, to the
                                // RESOLVED WINNER in SLSkeletonBone.
                                // setPositionOverride (Correction 29), so a
                                // sub-threshold entry from one mesh could
                                // still win provenance and shadow a
                                // legitimate override from another mesh.
                                // Admission now happens here, per mesh;
                                // the bone-level check stays as a backstop.
                                if (!aboveJointPosThreshold(bone, floats4)) {
                                    continue;
                                }
                                map.put(bone, floats4);
                            }
                        }
                        enumMap = map;
                    }
                    Debug.Printf("alt_inverse_bind_matrix count %d", Integer.valueOf(altIbmNode.getCount()));
                }
                if (fromBinary3.keyExists("pelvis_offset")) {
                    pelvisOff = (float) fromBinary3.byKey("pelvis_offset").asDouble();
                    Debug.Printf("Pelvis offset: %f", Float.valueOf(pelvisOff));
                }
            }
            if (ints == null || floats == null || floats2 == null) {
                this.riggingData = null;
                this.bindShapeMatrix = null;
                this.jointTranslations = null;
                this.attachmentOverrides = null;
            } else {
                this.riggingData = MeshRiggingData.INSTANCE.create(ints, floats2, hasExtendedBonesFlag);
                this.bindShapeMatrix = floats;
                this.jointTranslations = enumMap != null ? Maps.immutableEnumMap(enumMap) : null;
                // BUILD 9.70: derive attachment-point palette
                // overrides from the IBMs (admitted alt-bind
                // entries win). Mesh-level: a listed slot
                // derives whether or not any vertex weights
                // to it. Empty derivation stays null.
                Map<Integer, float[]> derived =
                        deriveAttachmentOverrides(ints, floats2, altFloats);
                this.attachmentOverrides =
                        derived.isEmpty() ? null : derived;
            }
            // BUILD 47 (F4 -- pelvis fixup gate, census-vs-build46-audit
            // .md): Firestorm calls addPelvisFixup only inside the
            // alt-bind admission gate (bindCnt > 0 && bindCnt ==
            // jointCnt, llvoavatar.cpp ~7836-7900); a mesh carrying a
            // pelvis_offset but no valid alt-bind block contributes NO
            // fixup there. The pre-47 code folded pelvisOff whenever the
            // key existed, so a stray offset on an unadmitted mesh
            // shifted its wearer's whole body. Gate the fold on the
            // admission recorded in the alt-bind parse above.
            this.pelvisOffset = altBindAdmitted ? pelvisOff : 0.0f;
            this.lockScaleIfJointPosition = lockScaleFlag;
        } catch (LLSDException e) {
            throw new IOException(e.getMessage(), e);
        }
    }

    // BUILD 9.70 (Holly Solarian ears/brows): derive
    // attachment-point palette overrides for one mesh.
    //
    // The fault (diag2 analysis, holly-brow-desk): some
    // assets rig features to attachment points placed at
    // the features themselves -- Holly's Mouth/Left Ear/
    // Right Ear/Nose IBMs are identity-basis (diag 1.0)
    // with authored positions centimetres from the
    // avatar_lad.xml offsets (ears 10.8 cm, on top of the
    // head). Phoenix had no attachment-point position
    // override at all and dropped alt-bind entries for
    // slots >= 159, so those slots always skinned from
    // the LAD offsets and the features were displaced by
    // exactly the authored-vs-LAD vector, in both tiers.
    //
    // Derivation, per listed slot >= VALUES.length (159)
    // whose attachment point has a parent bone also
    // listed in this mesh: both IBMs must be uniform-
    // scale identity-rotation (equal positive diag,
    // off-diagonals ~0) -- rotated/non-uniform IBMs are
    // explicitly out of this gated fix and derive
    // nothing. With diag d / parent diag pd:
    //   authoredPos   = -ibmTrans / d
    //   parentBindPos = -parentTrans / pd
    //   bindScale     = 1 / pd
    //   localOverride = (authoredPos - parentBindPos)
    //                   / bindScale
    //   basisDivisor  = bindScale * d
    // so AvatarSkeleton's palette (translation parent
    // global + R*(local*parentScale), basis norm
    // parentScale/basisDivisor) makes palette*IBM
    // identity at bind and rigid with the parent bone at
    // any shape scale. Admitted only when the local
    // position deviates from the LAD offset by > 0.01 m
    // (standard Firestorm-bind rigs derive local == LAD
    // and are untouched) and |local| < 0.35 m sanity
    // bound. An admitted alt-bind entry for the slot
    // (alt translation IS the authored local position,
    // the same reading as bone overrides) wins over the
    // IBM-derived value under the same threshold/bound,
    // with basisDivisor 0 (palette basis norm 1, as
    // today). A sub-threshold alt entry does not block
    // the IBM derivation. First listed entry per slot
    // wins within the mesh; cross-mesh winner selection
    // is the fold's greatest-UUID rule.
    public static Map<Integer, float[]> deriveAttachmentOverrides(
            int[] jointIndices, float[] inverseBindMatrices,
            float[] altInverseBindMatrices) {
        Map<Integer, float[]> out = new HashMap<>();
        if (jointIndices == null || inverseBindMatrices == null) {
            return out;
        }
        int count = Math.min(jointIndices.length,
                inverseBindMatrices.length / 16);
        for (int i = 0; i < count; i++) {
            int slot = jointIndices[i];
            if (slot < SLSkeletonBoneID.VALUES.length
                    || out.containsKey(Integer.valueOf(slot))) {
                continue;
            }
            SLAttachmentPoint point = attachmentPointForSlot(slot);
            if (point == null || point.getBone() == null) {
                continue;
            }
            LLVector3 lad = point.getPosition();
            // Alt-bind entry wins when admitted.
            if (altInverseBindMatrices != null
                    && altInverseBindMatrices.length >= (i + 1) * 16) {
                float ax = altInverseBindMatrices[i * 16 + 12];
                float ay = altInverseBindMatrices[i * 16 + 13];
                float az = altInverseBindMatrices[i * 16 + 14];
                if (isAdmissibleLocal(ax, ay, az, lad)) {
                    out.put(Integer.valueOf(slot),
                            new float[]{ax, ay, az, 0f});
                    continue;
                }
            }
            float diag = uniformScaleDiag(inverseBindMatrices, i * 16);
            if (!(diag > 0f)) {
                continue;
            }
            int parentIndex = -1;
            int parentOrdinal = point.getBone().ordinal();
            for (int j = 0; j < count; j++) {
                if (jointIndices[j] == parentOrdinal) {
                    parentIndex = j;
                    break;
                }
            }
            if (parentIndex < 0) {
                continue;
            }
            float parentDiag = uniformScaleDiag(
                    inverseBindMatrices, parentIndex * 16);
            if (!(parentDiag > 0f)) {
                continue;
            }
            float bindScale = 1f / parentDiag;
            float localX = (-inverseBindMatrices[i * 16 + 12] / diag
                    + inverseBindMatrices[parentIndex * 16 + 12]
                            / parentDiag) / bindScale;
            float localY = (-inverseBindMatrices[i * 16 + 13] / diag
                    + inverseBindMatrices[parentIndex * 16 + 13]
                            / parentDiag) / bindScale;
            float localZ = (-inverseBindMatrices[i * 16 + 14] / diag
                    + inverseBindMatrices[parentIndex * 16 + 14]
                            / parentDiag) / bindScale;
            if (!isAdmissibleLocal(localX, localY, localZ, lad)) {
                continue;
            }
            out.put(Integer.valueOf(slot), new float[]{
                    localX, localY, localZ, bindScale * diag});
        }
        return out;
    }

    // BUILD 9.70: admission gate shared by IBM-derived
    // and alt-bind locals: finite, deviates from the LAD
    // offset by > 0.01 m, and |local| < 0.35 m.
    private static boolean isAdmissibleLocal(float x, float y, float z,
            LLVector3 lad) {
        if (!Float.isFinite(x) || !Float.isFinite(y)
                || !Float.isFinite(z)) {
            return false;
        }
        float dx = x - lad.getX();
        float dy = y - lad.getY();
        float dz = z - lad.getZ();
        if ((dx * dx) + (dy * dy) + (dz * dz) <= 0.01f * 0.01f) {
            return false;
        }
        return (x * x) + (y * y) + (z * z) < 0.35f * 0.35f;
    }

    // BUILD 9.70: the uniform diag of a uniform-scale
    // identity-rotation IBM at the given offset, or -1
    // when the basis is anything else (rotated,
    // non-uniform, negative, non-finite, or a non-affine
    // bottom row). Tolerances are float32-export sized:
    // off-diagonals and diag spread within 1e-3.
    private static float uniformScaleDiag(float[] m, int off) {
        float d0 = m[off];
        float d1 = m[off + 5];
        float d2 = m[off + 10];
        if (!Float.isFinite(d0) || !(d0 > 0f)
                || Math.abs(d1 - d0) > 1e-3f
                || Math.abs(d2 - d0) > 1e-3f) {
            return -1f;
        }
        int[] offDiag = {1, 2, 4, 6, 8, 9};
        for (int k : offDiag) {
            if (!(Math.abs(m[off + k]) <= 1e-3f)) {
                return -1f;
            }
        }
        if (!(Math.abs(m[off + 3]) <= 1e-3f)
                || !(Math.abs(m[off + 7]) <= 1e-3f)
                || !(Math.abs(m[off + 11]) <= 1e-3f)
                || !(Math.abs(m[off + 15] - 1f) <= 1e-3f)) {
            return -1f;
        }
        return d0;
    }

    // BUILD 9.70: palette slot -> attachment point
    // (slot = VALUES.length + nonHUDindex; HUD points
    // have nonHUDindex -1 and never match a slot >= 159).
    private static SLAttachmentPoint attachmentPointForSlot(int slot) {
        int nonHUDindex = slot - SLSkeletonBoneID.VALUES.length;
        for (SLAttachmentPoint point : SLAttachmentPoint.attachmentPoints) {
            if (point != null && point.getNonHUDindex() == nonHUDindex) {
                return point;
            }
        }
        return null;
    }

    // BUILD 9.70: this mesh's derived attachment-point
    // palette overrides, or null when it derives none.
    public final Map<Integer, float[]> getAttachmentOverrides() {
        return this.attachmentOverrides;
    }

    // BUILD 47 (F3): the authored default position of every bone,
    // captured once from a fresh SLDefaultSkeleton (whose bones are
    // pristine: basePosition == the defaultBasePosition that
    // SLSkeletonBone.setPositionOverride's Correction-29 check compares
    // against). Used only for the per-mesh admission threshold below.
    private static volatile Map<SLSkeletonBoneID, float[]> DEFAULT_BONE_POSITIONS;

    private static float[] defaultBonePosition(SLSkeletonBoneID bone) {
        Map<SLSkeletonBoneID, float[]> table = DEFAULT_BONE_POSITIONS;
        if (table == null) {
            table = new EnumMap<>(SLSkeletonBoneID.class);
            SLDefaultSkeleton defaults = new SLDefaultSkeleton();
            for (Map.Entry<SLSkeletonBoneID, SLSkeletonBone> entry : defaults.getBones().entrySet()) {
                // BUILD 9.14: authored composed default -- for
                // collision volumes getBasePosition() is (0,0,0),
                // which admitted restated defaults as overrides.
                LLVector3 pos = entry.getValue().getDefaultPosition();
                table.put(entry.getKey(), new float[]{pos.getX(), pos.getY(), pos.getZ()});
            }
            DEFAULT_BONE_POSITIONS = table;
        }
        return table.get(bone);
    }

    // BUILD 47 (F3): LLJoint::aboveJointPosThreshold (lljoint.cpp:
    // 395-400): |pos - defaultPosition| > LL_JOINT_TRESHOLD_POS_OFFSET
    // = 0.0001f m, squared-length comparison -- the identical test
    // Correction 29 applies at the bone; here it runs per mesh at
    // admission, before provenance is recorded. A bone missing from the
    // default table admits (cannot happen for VALUES bones; defensive).
    private static boolean aboveJointPosThreshold(SLSkeletonBoneID bone, float[] pos) {
        float[] def = defaultBonePosition(bone);
        if (def == null) {
            return true;
        }
        // BUILD 9.15: reject poison entries before provenance
        // is recorded, so a zero/global-frame CV entry or a
        // zero extended-joint entry can never win the fold
        // and shadow a legitimate override (see
        // SLSkeletonBone.isAdmissibleOverride).
        if (!SLSkeletonBone.isAdmissibleOverride(bone,
                new LLVector3(def[0], def[1], def[2]),
                pos[0], pos[1], pos[2])) {
            return false;
        }
        float dx = pos[0] - def[0];
        float dy = pos[1] - def[1];
        float dz = pos[2] - def[2];
        return ((dx * dx) + (dy * dy)) + (dz * dz) > 0.0001f * 0.0001f;
    }

    private final MeshWeightsBuffer makeInfluenceBuffers() {
        int count = 0;
        MeshFace[] faceList = this.faces;
        if (faceList == null) {
            return new MeshWeightsBuffer(0);
        }
        /* BUILD 9.33: only contributing faces (vertices AND
         * indices, the DrawableGeometry rule) occupy the
         * influence buffers, so offsets stay aligned with
         * DrawableGeometry's per-face vertex starts when a
         * mesh carries an empty/NoGeometry submesh. */
        for (MeshFace meshFace : faceList) {
            if (meshFace != null && meshFace.getNumVertices() > 0
                    && meshFace.getNumIndices() > 0) {
                count += meshFace.getNumVertices();
            }
        }
        MeshWeightsBuffer meshWeightsBuffer = new MeshWeightsBuffer(count);
        int offset = 0;
        for (MeshFace meshFace2 : faceList) {
            if (meshFace2 != null && meshFace2.getNumVertices() > 0
                    && meshFace2.getNumIndices() > 0) {
                meshFace2.PrepareInfluenceBuffer$app_debug(meshWeightsBuffer, offset);
                offset += meshFace2.getNumVertices();
            }
        }
        return meshWeightsBuffer;
    }


    // UNIFIED10 (Fix 1): supplied by MeshCache (both construction sites)
    // from its UUID resource key, immediately after construction.
    public final void setMeshId(UUID meshId) {
        this.meshId = meshId;
    }

    public final UUID getMeshId() {
        return this.meshId;
    }

    public final void ApplyJointTranslations(MeshJointTranslations meshJointTranslations) {
        Intrinsics.checkNotNullParameter(meshJointTranslations, "meshJointTranslations");
        // UNIFIED10 (Fix 1 -- override provenance alignment): previously
        // this merged the mesh's entries into the accumulator's flat map
        // with plain put (last writer in riggedMeshes iteration order won)
        // and did pelvisOffset += (offsets SUMMED across meshes). It now
        // registers the mesh's overrides under its mesh UUID and lets the
        // accumulator resolve the reference viewer's winners: greatest
        // mesh UUID per joint, winning pelvis fixup instead of the sum
        // (Linden LLVector3OverrideMap / addPelvisFixup semantics).
        // BUILD 47 (F1): the mesh's lock-scale flag rides along; the
        // accumulator registers scale locks for exactly the joints in
        // jointTranslations (the F3-admitted set), under this mesh's
        // UUID, mirroring Firestorm's per-joint addAttachmentScale
        // Override inside the same admission loop.
        // BUILD 9.70: the mesh's attachment-point palette
        // overrides ride the same fold membership and
        // greatest-UUID provenance as its bone overrides.
        meshJointTranslations.addMeshOverrides(this.meshId, this.jointTranslations, this.pelvisOffset, this.lockScaleIfJointPosition, this.attachmentOverrides);
    }

    // BUILD 47 (F1): the skin block's lock_scale_if_joint_position flag
    // as parsed (false when the key is absent, per the Linden reader).
    public final boolean isLockScaleIfJointPosition() {
        return this.lockScaleIfJointPosition;
    }

    public final void PrepareInfluenceBuffers(RenderContext renderContext) {
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        MeshRiggingData rigging = this.riggingData;
        if (rigging != null) {
            if (this.glJointIndexBuffer == null || this.glWeightsBuffer == null) {
                if (this.weightsBuffer == null) {
                    this.weightsBuffer = makeInfluenceBuffers();
                }
                MeshWeightsBuffer weights = this.weightsBuffer;
                if (this.glJointIndexBuffer == null && weights != null) {
                    this.glJointIndexBuffer = new GLLoadableBuffer(weights.jointIndexBuffer);
                }
                if (this.glWeightsBuffer == null && weights != null) {
                    this.glWeightsBuffer = new GLLoadableBuffer(weights.weightsBuffer);
                }
            }
            float[] fArr = this.bindShapeMatrix;
            Intrinsics.checkNotNull(fArr);
            rigging.PrepareInfluenceBuffers$app_debug(renderContext, fArr);
        }
    }

    public final void PrepareInfluencesForFace(RenderContext renderContext, int i) {
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        GLLoadableBuffer jointBuf = this.glJointIndexBuffer;
        if (jointBuf != null) {
            RiggedMeshProgram riggedMeshProgram = renderContext.getRiggedMeshProgram();
            Intrinsics.checkNotNull(riggedMeshProgram);
            jointBuf.Bind20(renderContext, riggedMeshProgram.vJoint, 4, 5121, 4, i * 4);
        }
        GLLoadableBuffer weightsBuf = this.glWeightsBuffer;
        if (weightsBuf != null) {
            RiggedMeshProgram riggedMeshProgram2 = renderContext.getRiggedMeshProgram();
            Intrinsics.checkNotNull(riggedMeshProgram2);
            weightsBuf.Bind20(renderContext, riggedMeshProgram2.vWeight, 4, 5126, 16, i * 4 * 4);
        }
    }

    /* BUILD 9.173: are the joint/weight influence
     * buffers built? Grouped rigged draw binds them
     * at offset 0 over the whole prim; without them
     * it falls back to the exact per-face path. */
    public final boolean hasInfluenceBuffers9173() {
        return this.glJointIndexBuffer != null
                && this.glWeightsBuffer != null;
    }

    /* BUILD 9.191 outfit compilation: rigging data
     * view plus CPU influence buffers, built on the
     * calling (render) thread if absent so the
     * background compiler only ever reads them.
     * Returns null when this mesh is not rigged. */
    public final MeshRiggingData riggingData9191() {
        return this.riggingData;
    }

    public final MeshWeightsBuffer
            ensureInfluenceBuffers9191() {
        if (this.riggingData == null) {
            return null;
        }
        if (this.weightsBuffer == null) {
            this.weightsBuffer = makeInfluenceBuffers();
        }
        return this.weightsBuffer;
    }

    public final void SetupBuffers30(RenderContext renderContext) {
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        renderContext.bindRiggingMeshData(this.riggingData);
        RiggedMeshProgram30 riggedMeshProgram30 = renderContext.currentRiggedMeshProgram;
        Intrinsics.checkNotNull(riggedMeshProgram30);
        int i = riggedMeshProgram30.uBindShapeMatrix;
        float[] fArr = this.bindShapeMatrix;
        Intrinsics.checkNotNull(fArr);
        GLES20.glUniformMatrix4fv(i, 1, false, fArr, 0);
        /* BUILD 9.190: inverse-transpose of the
         * bind-shape matrix for palette normals;
         * cached per mesh (bind shape is asset
         * data), scratch-free after first draw. */
        if (riggedMeshProgram30.uBindNormalMatrix >= 0) {
            if (this.bindNormal9190 == null) {
                this.bindNormal9190 = new float[9];
                com.lumiyaviewer.lumiya.render.Perf9190
                        .normalMatrix9190(fArr, 0,
                                this.bindNormal9190);
            }
            GLES20.glUniformMatrix3fv(
                    riggedMeshProgram30.uBindNormalMatrix,
                    1, false, this.bindNormal9190, 0);
        }
    }

    private float[] bindNormal9190;

    public final void SetupFace30(RenderContext renderContext, int i) {
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        if (this.glJointIndexBuffer == null || this.glWeightsBuffer == null) {
            if (this.weightsBuffer == null) {
                this.weightsBuffer = makeInfluenceBuffers();
            }
            MeshWeightsBuffer weights = this.weightsBuffer;
            if (this.glJointIndexBuffer == null && weights != null) {
                this.glJointIndexBuffer = new GLLoadableBuffer(weights.jointIndexBuffer);
            }
            if (this.glWeightsBuffer == null && weights != null) {
                this.glWeightsBuffer = new GLLoadableBuffer(weights.weightsBuffer);
            }
        }
        GLLoadableBuffer jointBuf = this.glJointIndexBuffer;
        if (jointBuf != null) {
            RiggedMeshProgram30 riggedMeshProgram30 = renderContext.currentRiggedMeshProgram;
            Intrinsics.checkNotNull(riggedMeshProgram30);
            jointBuf.Bind30Integer(renderContext, riggedMeshProgram30.vJoint, 4, 5121, 0, i * 4);
        }
        GLLoadableBuffer weightsBuf = this.glWeightsBuffer;
        if (weightsBuf != null) {
            RiggedMeshProgram30 riggedMeshProgram31 = renderContext.currentRiggedMeshProgram;
            Intrinsics.checkNotNull(riggedMeshProgram31);
            weightsBuf.Bind20(renderContext, riggedMeshProgram31.vWeight, 4, 5126, 16, i * 4 * 4);
        }
    }

    public final void UpdateRigged(int i, DirectByteBuffer directByteBuffer, int i2) {
        MeshFace face;
        Intrinsics.checkNotNullParameter(directByteBuffer, "directByteBuffer");
        MeshRiggingData rigging = this.riggingData;
        MeshFace[] faceList = this.faces;
        if (rigging != null && faceList != null) {
            boolean z = false;
            if (i >= 0 && i < faceList.length) {
                z = true;
            }
            if (z && (face = faceList[i]) != null) {
                float[] fArr = this.bindShapeMatrix;
                Intrinsics.checkNotNull(fArr);
                rigging.UpdateRigged$app_debug(face, fArr, directByteBuffer, i2);
            }
        }
    }

    public final void UpdateRiggedMatrices(AvatarSkeleton avatarSkeleton) {
        Intrinsics.checkNotNullParameter(avatarSkeleton, "avatarSkeleton");
        MeshRiggingData rigging = this.riggingData;
        if (rigging != null) {
            rigging.UpdateRiggedMatrices$app_debug(avatarSkeleton);
        }
    }

    // ANIMESH (unified4): the skin info's bind-shape matrix (raw
    // asset-space float[16], may be null when unrigged). Consumed by
    // the control avatar's matchVolumeTransform (MAINT-8671 bind
    // rotation); the skinning shaders keep using it as before.
    public final float[] getBindShapeMatrix() {
        return this.bindShapeMatrix;
    }


    public final MeshFace getFace(int i) {
        MeshFace[] faceList = this.faces;
        if (faceList != null) {
            boolean z = false;
            if (i >= 0 && i < faceList.length) {
                z = true;
            }
            if (z) {
                return faceList[i];
            }
        }
        return null;
    }

    /* BUILD 9.73: retained-byte estimate for the bounded
     * strong MeshCache weigher (face vertex/texcoord/index
     * buffers). Pure read of parsed counts. */
    public final int retainedBytes() {
        long bytes = 256L;
        MeshFace[] faceList = this.faces;
        if (faceList != null) {
            for (MeshFace face : faceList) {
                if (face != null) {
                    bytes += (long) face.getNumVertices() * 32L
                            + (long) face.getNumIndices() * 2L;
                }
            }
        }
        return bytes > Integer.MAX_VALUE
                ? Integer.MAX_VALUE : (int) Math.max(1L, bytes);
    }

    public final int getFaceCount() {
        MeshFace[] meshFaceArr = this.faces;
        if (meshFaceArr != null) {
            return meshFaceArr.length;
        }
        return 0;
    }

    public final boolean hasExtendedBones() {
        MeshRiggingData meshRiggingData = this.riggingData;
        if (meshRiggingData != null) {
            return meshRiggingData.getHasExtendedBones();
        }
        return false;
    }

    public final boolean isRiggedMesh() {
        return this.riggingData != null;
    }

    public final boolean riggingFitsGL20() {
        MeshRiggingData meshRiggingData = this.riggingData;
        if (meshRiggingData != null) {
            return meshRiggingData.fitsGL20();
        }
        return false;
    }

    /* JADX INFO: compiled from: MeshData.kt */
    @Metadata(d1 = {"\u0000\u0014\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0006\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002R$\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0014\n\u0000\u0012\u0004\b\u0005\u0010\u0002\u001a\u0004\b\u0006\u0010\u0007\"\u0004\b\b\u0010\t¨\u0006\n"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/mesh/MeshData$Companion;", "", "()V", "MAX_RIGGED_MESH_JOINTS", "", "getMAX_RIGGED_MESH_JOINTS$annotations", "getMAX_RIGGED_MESH_JOINTS", "()I", "setMAX_RIGGED_MESH_JOINTS", "(I)V", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        @JvmStatic
        public static /* synthetic */ void getMAX_RIGGED_MESH_JOINTS$annotations() {
        }

        private Companion() {
        }

        public final int getMAX_RIGGED_MESH_JOINTS() {
            return MeshData.MAX_RIGGED_MESH_JOINTS;
        }

        public final void setMAX_RIGGED_MESH_JOINTS(int i) {
            MeshData.MAX_RIGGED_MESH_JOINTS = i;
        }
    }
}
