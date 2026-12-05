package com.lumiyaviewer.lumiya.render.drawable;

// UNIFIED11 (Fix 2 -- VAO attribute-layout capture guard).
//
// DrawableGeometry owns ONE GLVertexArrayObject set per geometry, shared by
// the GL30 scene route (GLBindBuffers20) and the rigged route
// (GLBindBuffersRigged30). Historically the set was captured once, under
// whichever route and program happened to bind the geometry first, and the
// other route later consumed the captured attribute state as-is: attribute
// locations are per-program-instance queries, and the joint attribute is a
// FLOAT pointer at the GL20 rigged program's locations on the scene route
// but an INTEGER pointer (glVertexAttribIPointer) at RiggedMeshProgram30's
// locations on the rigged route -- so a cross-route capture feeds a draw
// foreign locations and a wrongly-typed joint attribute. Geometries are
// cache-shared by volume params, so the same geometry can be reached by
// both routes (register FS-F-1 / FS-C-30; downstream-fault-audit section 3).
//
// Firestorm guards exactly this in llvertexbuffer.cpp: every LLVertexBuffer
// carries an mAttributeLayoutID and a thread-local
// sConfiguredAttributeLayoutID records the layout the GL attribute state was
// last configured for; setBuffer() re-runs setupVertexBuffer() whenever the
// bound buffer's layout ID differs from the configured one -- captured
// attribute state is never consumed under a different layout.
//
// This class is the Lumiya analogue of that identity discipline, mapped to
// Lumiya's structure. The "layout identity" of a geometry's VAO set is the
// tuple of everything the capture baked into it: the VAO structure
// (combined vs per-face), the attribute locations of the program(s) that
// supplied them (position / normal / texcoord, plus joint / weight when the
// capture binds them), and the joint attribute's pointer kind. The guard
// remembers the key of the layout the current VAO set was captured under;
// a bind whose required key differs must drop the VAO set and recapture
// fresh (a fresh VAO starts with every attribute array disabled, so no
// stale enables or pointers can survive into the new layout). The guard
// itself is pure decision logic -- no GL, no Android -- so the harness can
// exercise it directly.
public final class VaoLayoutGuard {
    // VAO structure baked at capture: one VAO for the whole geometry
    // (facesCombined) vs one VAO per face.
    public static final int STRUCTURE_COMBINED = 0;
    public static final int STRUCTURE_PER_FACE = 1;

    // How the capture bound the joint attribute (the weight attribute is a
    // float pointer on both routes; only the joint pointer kind differs).
    public static final int JOINT_NONE = 0;    // no joint/weight attributes captured
    public static final int JOINT_FLOAT = 1;   // scene route: glVertexAttribPointer (Bind20)
    public static final int JOINT_INTEGER = 2; // rigged route: glVertexAttribIPointer (Bind30Integer)

    private boolean hasCapture;
    private long capturedKey;

    // Packs a layout tuple into one key. Attribute locations are stored as
    // (location + 1) in 6 bits each, so -1 (attribute absent) is distinct
    // from every real location and locations 0..62 are representable --
    // far beyond GL_MAX_VERTEX_ATTRIBS on any target device.
    public static long layoutKey(int structure, int vPosition, int vNormal, int vTexCoord,
                                 int vJoint, int vWeight, int jointKind) {
        long key = structure & 3L;
        key |= (jointKind & 3L) << 2;
        key |= ((vPosition + 1L) & 63L) << 4;
        key |= ((vNormal + 1L) & 63L) << 10;
        key |= ((vTexCoord + 1L) & 63L) << 16;
        key |= ((vJoint + 1L) & 63L) << 22;
        key |= ((vWeight + 1L) & 63L) << 28;
        return key;
    }

    // True when there is no usable capture for the required layout: either
    // nothing was captured yet, or the existing VAO set was captured under
    // a different layout and must be dropped and recaptured before use.
    public boolean needsCapture(long requiredKey) {
        return !this.hasCapture || this.capturedKey != requiredKey;
    }

    // Records that the VAO set now in place was captured under key.
    public void recordCapture(long key) {
        this.capturedKey = key;
        this.hasCapture = true;
    }

    // Forgets the captured layout (GLCleanup / Flush, or after dropping a
    // stale-layout VAO set): the next bind must capture, whatever it needs.
    public void invalidate() {
        this.hasCapture = false;
        this.capturedKey = 0L;
    }

    public boolean hasCapture() {
        return this.hasCapture;
    }

    public long getCapturedKey() {
        return this.capturedKey;
    }
}
