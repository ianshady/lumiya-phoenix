import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.lumiyaviewer.lumiya.DiagLog;
import com.lumiyaviewer.lumiya.render.DiagAlpha;
import com.lumiyaviewer.lumiya.render.DiagGeom;
import com.lumiyaviewer.lumiya.render.DrawableObject;
import com.lumiyaviewer.lumiya.render.animesh.ControlAvatars;
import com.lumiyaviewer.lumiya.render.avatar.AvatarSkeleton;
import com.lumiyaviewer.lumiya.render.drawable.DrawableFaceTexture;
import com.lumiyaviewer.lumiya.render.drawable.DrawablePrim;
import com.lumiyaviewer.lumiya.res.executors.PrimComputeExecutor;
import com.lumiyaviewer.lumiya.slproto.avatar.SLSkeletonBoneID;
import com.lumiyaviewer.lumiya.slproto.mesh.MeshData;
import com.lumiyaviewer.lumiya.slproto.mesh.MeshFace;
import com.lumiyaviewer.lumiya.slproto.mesh.MeshRiggingData;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectAvatarInfo;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectInfo;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectPrimInfo;
import com.lumiyaviewer.lumiya.slproto.prims.PrimDrawParams;
import com.lumiyaviewer.lumiya.slproto.prims.PrimVolumeParams;
import com.lumiyaviewer.rawbuffers.DirectByteBuffer;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.UUID;

/**
 * BUILD 66 -- rig proof for the two widened diag instruments of
 * pelvis-anchor-audit.md S10.3/S10.4: GEOMW (wearer-path landing
 * samples for pelvis-attached prims) and ALPHA (the worn-prim
 * alpha census). Test-code only.
 *
 * GEOMW fixtures:
 *  (a) RIGGED, KNOWN OFFSET: a pelvis-weighted vertex planted
 *      0.25 m off the pelvis joint in bind space must read back
 *      delta = anchordelta = (0.25, 0, 0) under a translated
 *      model -- the probe states the offset, it does not absorb
 *      it.
 *  (b) RIGID, FLOOR CASE: a rigid prim whose world placement
 *      puts it at the wearer's ground level (z = 0 under a model
 *      origin at the ground, pelvis at 1.067) must read
 *      anchordelta z = -1.067 -- a floor landing as a number,
 *      exactly the reading build 65's session could not produce
 *      for a non-CAV pelvis piece.
 *  (c) DISCIPLINE: an unchanged second sample is gated out;
 *      GEOMW lands in DiagLog's one mirror stream; the GEOM
 *      counters do not move.
 *
 * ALPHA fixtures (the sleeves mesh + FaceMaterialMaskTest's
 * material seeding, driven through the REAL withGLTFMaterials
 * pass so wire and effective params are production-shaped):
 *  (d) WIRE ALPHA 0 + MATERIAL FACTOR, PER MODE: BLEND fa=0,
 *      MASK fa=1, OPAQUE fa=0 -- the wire decides in all three:
 *      ea=0, cls=cull, and the line still states mode and fa.
 *  (e) MODE DISCRIMINATION AT WIRE ALPHA 1: OPAQUE fa=0 is
 *      rescued by Correction 30 (ea=1, cls=opaque); BLEND fa=0
 *      zeroes the face (ea=0, cls=cull); MASK fa=0.5 halves it
 *      (ea=0.502, cls=blend). Every line's cls is cross-checked
 *      against DrawablePrim's own getFaceRenderMask on the real
 *      stored colour.
 *  (f) NO MATERIAL (partial wire alpha passes through, no mat=
 *      field) and UNRESOLVED MATERIAL (mode=unresolved, ea=wa).
 *  (g) PATHS: wearer (rigged), rigid (planted non-rigged prim),
 *      cav (animated-flagged root resolving a control avatar);
 *      an unattached object is never censused.
 *  (h) CHANGE RE-EMIT: an unchanged repeat stays silent; a
 *      classification change inside the per-prim interval is
 *      debounced; after the interval it re-emits with the new
 *      classification.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, manifest = Config.NONE)
public class DiagWornProbeTest {

    @Before
    public void setUp() throws Exception {
        DiagLog.diagSetWriterEnabled$app_debug(true);
        DiagLog.diagMirrorClear$app_debug();
        DiagGeom.diagGeomReset$app_debug();
        DiagAlpha.diagAlphaReset$app_debug();
        FaceMaterialMaskTest.makeStoreHermetic();
    }

    @After
    public void tearDown() throws Exception {
        PrimComputeExecutor.getInstance().resume();
        ControlAvatars.clearAll();
        FaceMaterialMaskTest.makeStoreHermetic();
    }

    // ---------------- GEOMW fixtures ----------------

    /**
     * GeomProbeTest.geomMeshData with vertex 0 moved 0.25 m in
     * +x from the pelvis joint's bind position (still fully
     * weighted to mPelvis): the known offset the sample must
     * read back.
     */
    static MeshData offsetVertexMesh(UUID meshId) throws Exception {
        int[] joints = new int[]{SLSkeletonBoneID.mPelvis.ordinal(), SLSkeletonBoneID.mHead.ordinal()};
        float[] invBinds = new float[32];
        GeomProbeTest.putTranslationMatrix(invBinds, 0, 0.0f, 0.0f, -1.067f);
        GeomProbeTest.putTranslationMatrix(invBinds, 16, 0.02f, 0.0f, -1.68f);
        MeshRiggingData rigging = MeshRiggingData.create(joints, invBinds, false);

        float[] verts = new float[]{
                0.25f, 0.0f, 1.067f, 0.0f, 0.0f, 1.0f,
                -0.02f, 0.0f, 1.68f, 0.0f, 0.0f, 1.0f};
        DirectByteBuffer vertexBuffer = new DirectByteBuffer(verts.length * 4);
        vertexBuffer.loadFromFloatArray(0, verts, 0, verts.length);
        byte[] blob = new byte[]{
                0, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF,
                1, 0x30, 0x75, (byte) 0xFF};
        DirectByteBuffer weightBuffer = new DirectByteBuffer(blob.length);
        weightBuffer.loadFromByteArray(0, blob, 0, blob.length);

        sun.misc.Unsafe u = GeomProbeTest.unsafe();
        MeshFace face = (MeshFace) u.allocateInstance(MeshFace.class);
        GeomProbeTest.setField(face, MeshFace.class, "numVertices", Integer.valueOf(2));
        GeomProbeTest.setField(face, MeshFace.class, "vertexBuffer", vertexBuffer);
        GeomProbeTest.setField(face, MeshFace.class, "weightBuffer", weightBuffer);

        MeshData md = (MeshData) u.allocateInstance(MeshData.class);
        GeomProbeTest.setField(md, MeshData.class, "riggingData", rigging);
        GeomProbeTest.setField(md, MeshData.class, "pelvisOffset", Float.valueOf(0.0f));
        float[] bindShape = new float[16];
        GeomProbeTest.putTranslationMatrix(bindShape, 0, 0.0f, 0.0f, 0.0f);
        GeomProbeTest.setField(md, MeshData.class, "bindShapeMatrix", bindShape);
        GeomProbeTest.setField(md, MeshData.class, "faces", new MeshFace[]{face});
        md.setMeshId(meshId);
        return md;
    }

    // ---------------- (a) GEOMW rigged, known offset ----------------

    @Test
    public void geomwRiggedKnownOffsetReadsBack() throws Exception {
        AvatarSkeleton skel = GeomProbeTest.bindSkeleton(9901);
        UUID meshId = UUID.randomUUID();
        MeshData md = offsetVertexMesh(meshId);
        DrawableObject drawable = GeomProbeTest.riggedDrawable(GeomProbeTest.primInfo(9902), md);
        float[] model = new float[16];
        GeomProbeTest.putTranslationMatrix(model, 0, 10.0f, 20.0f, 30.0f);
        String wearer = UUID.randomUUID().toString();

        String line = DiagGeom.sampleWearer$app_debug("rigged30", wearer, 10, "Pelvis",
                drawable, skel, model, true, SLSkeletonBoneID.mPelvis, "state-w1");
        assertNotNull("the first wearer sample emits", line);
        System.out.println("BUILD66 GEOMW-A: " + line);
        assertTrue("GEOMW line: " + line, line.startsWith("GEOMW path=wearer branch=rigged30 "));
        assertTrue("wearer key: " + line, line.contains(" wearer=" + wearer + " "));
        assertTrue("point key: " + line, line.contains(" point=Pelvis pointid=10 "));
        assertTrue("mesh key: " + line, line.contains(" mesh=" + meshId + " "));
        assertTrue("gl: " + line, line.contains(" gl=30 "));
        assertTrue("dominant joint: " + line, line.contains(" joint=mPelvis "));
        // The vertex rides 0.25 m off the joint; under the model
        // translation both landings shift together and the offset
        // survives verbatim in delta and anchordelta.
        GeomProbeTest.assertVecNear("vland", GeomProbeTest.vec(line, "vland"),
                10.25f, 20.0f, 31.067f, 0.01f);
        GeomProbeTest.assertVecNear("jointland", GeomProbeTest.vec(line, "jointland"),
                10.0f, 20.0f, 31.067f, 0.01f);
        GeomProbeTest.assertVecNear("anchorland", GeomProbeTest.vec(line, "anchorland"),
                10.0f, 20.0f, 31.067f, 0.01f);
        GeomProbeTest.assertVecNear("delta", GeomProbeTest.vec(line, "delta"),
                0.25f, 0.0f, 0.0f, 0.01f);
        GeomProbeTest.assertVecNear("anchordelta", GeomProbeTest.vec(line, "anchordelta"),
                0.25f, 0.0f, 0.0f, 0.01f);
        GeomProbeTest.assertVecNear("ajw", GeomProbeTest.vec(line, "ajw"),
                0.0f, 0.0f, 1.067f, 0.01f);
        GeomProbeTest.assertVecNear("abind", GeomProbeTest.vec(line, "abind"),
                0.0f, 0.0f, 1.067f, 0.001f);

        // (c) discipline: unchanged repeat gated out; the line is
        // in the one mirror stream; GEOM's counters never moved.
        String again = DiagGeom.sampleWearer$app_debug("rigged30", wearer, 10, "Pelvis",
                drawable, skel, model, true, SLSkeletonBoneID.mPelvis, "state-w1");
        assertNull("an unchanged wearer sample is gated out", again);
        assertEquals("one GEOMW line", 1, DiagGeom.diagGeomWEmitted$app_debug());
        assertEquals("one GEOMW history line", 1, DiagGeom.diagGeomWHistory$app_debug().size());
        assertEquals("GEOM untouched", 0, DiagGeom.diagGeomEmitted$app_debug());
        boolean inMirror = false;
        for (String l : DiagLog.diagMirror$app_debug()) {
            if (l.startsWith("GEOMW ")) {
                inMirror = true;
            }
        }
        assertTrue("GEOMW lands in the one DiagLog stream", inMirror);
    }

    // ---------------- (b) GEOMW rigid, floor case ----------------

    @Test
    public void geomwRigidFloorReadsAsNegativePelvisHeight() throws Exception {
        AvatarSkeleton skel = GeomProbeTest.bindSkeleton(9950);
        SLObjectPrimInfo info = GeomProbeTest.primInfo(9951);
        float[] primWorld = new float[16];
        GeomProbeTest.putTranslationMatrix(primWorld, 0, 0.0f, 0.0f, 0.0f);
        GeomProbeTest.setField(info, SLObjectInfo.class, "worldMatrix", primWorld);
        sun.misc.Unsafe u = GeomProbeTest.unsafe();
        DrawableObject drawable = (DrawableObject) u.allocateInstance(DrawableObject.class);
        GeomProbeTest.setField(drawable, DrawableObject.class, "objInfo", info);

        float[] model = new float[16];
        GeomProbeTest.putTranslationMatrix(model, 0, 100.0f, 0.0f, 0.0f);
        float[] attach = new float[16];
        GeomProbeTest.putTranslationMatrix(attach, 0, 0.0f, 0.0f, 0.0f);
        String wearer = UUID.randomUUID().toString();

        String line = DiagGeom.sampleWearerRigid$app_debug(wearer, 10, "Pelvis",
                drawable, skel, model, attach, SLSkeletonBoneID.mPelvis, "state-r1");
        assertNotNull("the first rigid sample emits", line);
        System.out.println("BUILD66 GEOMW-B: " + line);
        assertTrue("GEOMW rigid line: " + line,
                line.startsWith("GEOMW path=wearer branch=rigid "));
        assertTrue("skinning fields empty: " + line, line.contains(" joint=- slot=-1 "));
        assertTrue("vbind empty: " + line, line.contains(" vbind=- "));
        // The piece sits at the wearer's ground level; the anchor
        // joint rides at pelvis height. The floor landing reads
        // as anchordelta z = -1.067 -- minus the pelvis height.
        GeomProbeTest.assertVecNear("vland", GeomProbeTest.vec(line, "vland"),
                100.0f, 0.0f, 0.0f, 0.01f);
        GeomProbeTest.assertVecNear("jointland", GeomProbeTest.vec(line, "jointland"),
                100.0f, 0.0f, 0.0f, 0.01f);
        GeomProbeTest.assertVecNear("anchorland", GeomProbeTest.vec(line, "anchorland"),
                100.0f, 0.0f, 1.067f, 0.01f);
        GeomProbeTest.assertVecNear("anchordelta", GeomProbeTest.vec(line, "anchordelta"),
                0.0f, 0.0f, -1.067f, 0.01f);
    }

    // ---------------- ALPHA fixtures ----------------

    static final class WornFixture {
        DrawableObject drawable;
        SLObjectPrimInfo child;
        DrawablePrim prim;
        UUID avatarUUID;
    }

    /**
     * A worn child prim (avatar -> root -> child) whose params
     * went through the REAL withGLTFMaterials pass, with a real
     * DrawablePrim built from the effective params over the
     * sleeves geometry. The store-registration step is pre-empted
     * by planting the registered material set, exactly the state
     * a second parse of the same object would see.
     */
    static WornFixture wornSleeves(int rootLocal, int childLocal, PrimDrawParams raw,
                                   boolean flaggedRoot) throws Exception {
        WornFixture fx = new WornFixture();
        fx.avatarUUID = UUID.randomUUID();
        SLObjectAvatarInfo avatar = new SLObjectAvatarInfo(fx.avatarUUID, UUID.randomUUID(), false);
        // SLObjectAvatarInfo keeps its constructor uuid in its own
        // field; the base SLObjectInfo.uuid that getId() reads is
        // planted as AnimeshControlAvatarTest's fixtures plant it.
        GeomProbeTest.setField(avatar, SLObjectInfo.class, "uuid", fx.avatarUUID);
        SLObjectPrimInfo root = GeomProbeTest.primInfo(rootLocal);
        SLObjectPrimInfo child = GeomProbeTest.primInfo(childLocal);
        avatar.addChild(root);
        root.addChild(child);
        if (flaggedRoot) {
            GeomProbeTest.setField(root, SLObjectInfo.class, "animatedObjectFlag", Boolean.TRUE);
        }
        PrimVolumeParams volume = raw.getVolumeParams();
        if (volume != null && volume.RenderMaterialIDs != null) {
            GeomProbeTest.setField(child, SLObjectInfo.class, "registeredMaterialIDs",
                    new HashSet<>(volume.RenderMaterialIDs.values()));
        }
        Method m = SLObjectInfo.class.getDeclaredMethod("withGLTFMaterials", PrimDrawParams.class);
        m.setAccessible(true);
        PrimDrawParams eff = (PrimDrawParams) m.invoke(child, raw);
        GeomProbeTest.setField(child, SLObjectInfo.class, "primDrawParams", eff);
        fx.child = child;
        fx.prim = new DrawablePrim(eff, FaceMaterialMaskTest.sleevesGeometry());
        sun.misc.Unsafe u = GeomProbeTest.unsafe();
        fx.drawable = (DrawableObject) u.allocateInstance(DrawableObject.class);
        GeomProbeTest.setField(fx.drawable, DrawableObject.class, "objInfo", child);
        GeomProbeTest.setField(fx.drawable, DrawableObject.class, "drawablePrim", fx.prim);
        return fx;
    }

    /** The gate's own verdict for the fixture prim's face 0. */
    static String gateCls(DrawablePrim prim) throws Exception {
        int stored = FaceMaterialMaskTest.faceColors(prim)[0];
        int mask = FaceMaterialMaskTest.mask(prim, stored, null);
        return mask == 0 ? "cull" : mask == 2 ? "blend" : "opaque";
    }

    static void assertFace0(String line, String wa, String mode, String fa,
                            String ea, String cls) {
        assertTrue("f0 wa: " + line, line.contains("f0{wa=" + wa));
        if (mode != null) {
            assertTrue("f0 mode: " + line, line.contains(" mode=" + mode));
        }
        if (fa != null) {
            assertTrue("f0 fa: " + line, line.contains(" fa=" + fa));
        }
        assertTrue("f0 ea: " + line, line.contains(" ea=" + ea));
        assertTrue("f0 cls: " + line, line.contains(" cls=" + cls));
        assertTrue("f0 txa: " + line, line.contains(" txa=0}"));
    }

    // ---------------- (d) wire alpha 0 + factor, per mode ----------------

    @Test
    public void alphaWireZeroPerMode() throws Exception {
        // BLEND, factor 0: the wire already decided.
        UUID blendID = UUID.randomUUID();
        FaceMaterialMaskTest.seedResolvedFactor(blendID,
                com.lumiyaviewer.lumiya.slproto.prims.GLTFMaterial.ALPHA_MODE_BLEND, 0.0f);
        WornFixture fx = wornSleeves(9960, 9961,
                FaceMaterialMaskTest.params(FaceMaterialMaskTest.ALPHA0_RGB, blendID,
                        UUID.randomUUID()), false);
        String line = DiagAlpha.sample$app_debug(fx.drawable);
        assertNotNull("the first census emits", line);
        System.out.println("BUILD66 ALPHA-D1: " + line);
        assertTrue("header: " + line, line.startsWith("ALPHA path=wearer "));
        assertTrue("wearer: " + line, line.contains(" wearer=" + fx.avatarUUID + " "));
        assertTrue("prim: " + line, line.contains(" prim=" + fx.child.getId() + " "));
        assertTrue("nf: " + line, line.contains(" nf=8 "));
        assertFace0(line, "0.000", "BLEND", "0.000", "0.000", "cull");
        assertEquals("cls is the gate's own verdict", "cull", gateCls(fx.prim));

        // MASK, factor 1: full factor cannot rescue a wire-zero face.
        UUID maskID = UUID.randomUUID();
        FaceMaterialMaskTest.seedResolvedFactor(maskID,
                com.lumiyaviewer.lumiya.slproto.prims.GLTFMaterial.ALPHA_MODE_MASK, 1.0f);
        WornFixture fx2 = wornSleeves(9962, 9963,
                FaceMaterialMaskTest.params(FaceMaterialMaskTest.ALPHA0_RGB, maskID,
                        UUID.randomUUID()), false);
        String line2 = DiagAlpha.sample$app_debug(fx2.drawable);
        assertNotNull(line2);
        System.out.println("BUILD66 ALPHA-D2: " + line2);
        assertFace0(line2, "0.000", "MASK", "1.000", "0.000", "cull");
        assertEquals("cull", gateCls(fx2.prim));

        // OPAQUE, factor 0: Correction 30 forces the factor to 1,
        // but 0 x 1 is still 0 -- the wire decides.
        UUID opaqueID = UUID.randomUUID();
        FaceMaterialMaskTest.seedResolvedFactor(opaqueID,
                com.lumiyaviewer.lumiya.slproto.prims.GLTFMaterial.ALPHA_MODE_OPAQUE, 0.0f);
        WornFixture fx3 = wornSleeves(9964, 9965,
                FaceMaterialMaskTest.params(FaceMaterialMaskTest.ALPHA0_RGB, opaqueID,
                        UUID.randomUUID()), false);
        String line3 = DiagAlpha.sample$app_debug(fx3.drawable);
        assertNotNull(line3);
        System.out.println("BUILD66 ALPHA-D3: " + line3);
        assertFace0(line3, "0.000", "OPAQUE", "0.000", "0.000", "cull");
        assertEquals("cull", gateCls(fx3.prim));
    }

    // ---------------- (e) mode discrimination at wire alpha 1 ----------------

    @Test
    public void alphaModesDiscriminateAtWireOne() throws Exception {
        // OPAQUE, factor 0: Correction 30 rescues the face.
        UUID opaqueID = UUID.randomUUID();
        FaceMaterialMaskTest.seedResolvedFactor(opaqueID,
                com.lumiyaviewer.lumiya.slproto.prims.GLTFMaterial.ALPHA_MODE_OPAQUE, 0.0f);
        WornFixture fx = wornSleeves(9970, 9971,
                FaceMaterialMaskTest.params(FaceMaterialMaskTest.OPAQUE_RGB, opaqueID,
                        UUID.randomUUID()), false);
        String line = DiagAlpha.sample$app_debug(fx.drawable);
        assertNotNull(line);
        System.out.println("BUILD66 ALPHA-E1: " + line);
        assertFace0(line, "1.000", "OPAQUE", "0.000", "1.000", "opaque");
        assertEquals("opaque", gateCls(fx.prim));

        // BLEND, factor 0: the material zeroes a live wire.
        UUID blendID = UUID.randomUUID();
        FaceMaterialMaskTest.seedResolvedFactor(blendID,
                com.lumiyaviewer.lumiya.slproto.prims.GLTFMaterial.ALPHA_MODE_BLEND, 0.0f);
        WornFixture fx2 = wornSleeves(9972, 9973,
                FaceMaterialMaskTest.params(FaceMaterialMaskTest.OPAQUE_RGB, blendID,
                        UUID.randomUUID()), false);
        String line2 = DiagAlpha.sample$app_debug(fx2.drawable);
        assertNotNull(line2);
        System.out.println("BUILD66 ALPHA-E2: " + line2);
        assertFace0(line2, "1.000", "BLEND", "0.000", "0.000", "cull");
        assertEquals("cull", gateCls(fx2.prim));

        // MASK, factor 0.5: the face lands at half alpha, blend pass.
        UUID maskID = UUID.randomUUID();
        FaceMaterialMaskTest.seedResolvedFactor(maskID,
                com.lumiyaviewer.lumiya.slproto.prims.GLTFMaterial.ALPHA_MODE_MASK, 0.5f);
        WornFixture fx3 = wornSleeves(9974, 9975,
                FaceMaterialMaskTest.params(FaceMaterialMaskTest.OPAQUE_RGB, maskID,
                        UUID.randomUUID()), false);
        String line3 = DiagAlpha.sample$app_debug(fx3.drawable);
        assertNotNull(line3);
        System.out.println("BUILD66 ALPHA-E3: " + line3);
        assertFace0(line3, "1.000", "MASK", "0.500", "0.502", "blend");
        assertEquals("blend", gateCls(fx3.prim));
    }

    // ---------------- (f) no material / unresolved ----------------

    @Test
    public void alphaNoMaterialAndUnresolved() throws Exception {
        // No material entry at all: the wire passes through.
        WornFixture fx = wornSleeves(9980, 9981,
                FaceMaterialMaskTest.params(FaceMaterialMaskTest.PARTIAL_RGB, null,
                        UUID.randomUUID()), false);
        String line = DiagAlpha.sample$app_debug(fx.drawable);
        assertNotNull(line);
        System.out.println("BUILD66 ALPHA-F1: " + line);
        assertTrue("no mat field: " + line, !line.contains(" mat="));
        assertFace0(line, "0.502", null, null, "0.502", "blend");
        assertEquals("blend", gateCls(fx.prim));

        // Material entry whose asset never resolved: the census
        // says so, and the effective alpha is the wire's.
        UUID unresolvedID = UUID.randomUUID();
        WornFixture fx2 = wornSleeves(9982, 9983,
                FaceMaterialMaskTest.params(FaceMaterialMaskTest.OPAQUE_RGB, unresolvedID,
                        UUID.randomUUID()), false);
        String line2 = DiagAlpha.sample$app_debug(fx2.drawable);
        assertNotNull(line2);
        System.out.println("BUILD66 ALPHA-F2: " + line2);
        assertTrue("mat field: " + line2, line2.contains(" mat=" + unresolvedID));
        assertFace0(line2, "1.000", "unresolved", null, "1.000", "opaque");
        assertEquals("opaque", gateCls(fx2.prim));
    }

    // ---------------- (g) paths ----------------

    @Test
    public void alphaPaths() throws Exception {
        // CAV: an animated-flagged worn root resolves a control
        // avatar, and the census names the path.
        WornFixture fx = wornSleeves(9990, 9991,
                FaceMaterialMaskTest.params(FaceMaterialMaskTest.OPAQUE_RGB, null,
                        UUID.randomUUID()), true);
        String line = DiagAlpha.sample$app_debug(fx.drawable);
        assertNotNull(line);
        System.out.println("BUILD66 ALPHA-G1: " + line);
        assertTrue("cav path: " + line, line.startsWith("ALPHA path=cav "));

        // RIGID: a planted non-rigged prim on a worn object.
        WornFixture fx2 = wornSleeves(9992, 9993,
                FaceMaterialMaskTest.params(FaceMaterialMaskTest.OPAQUE_RGB, null,
                        UUID.randomUUID()), false);
        sun.misc.Unsafe u = GeomProbeTest.unsafe();
        DrawablePrim rigidPrim = (DrawablePrim) u.allocateInstance(DrawablePrim.class);
        GeomProbeTest.setField(rigidPrim, DrawablePrim.class, "isRiggedMesh", Boolean.FALSE);
        GeomProbeTest.setField(rigidPrim, DrawablePrim.class, "isSingleFace", Boolean.FALSE);
        GeomProbeTest.setField(rigidPrim, DrawablePrim.class, "FaceCount", Integer.valueOf(1));
        GeomProbeTest.setField(rigidPrim, DrawablePrim.class, "FaceColorsIDs",
                new int[]{FaceMaterialMaskTest.OPAQUE_RGB, 0});
        GeomProbeTest.setField(rigidPrim, DrawablePrim.class, "FaceTextures",
                new DrawableFaceTexture[1]);
        GeomProbeTest.setField(rigidPrim, DrawablePrim.class, "volumeGeometry",
                FaceMaterialMaskTest.sleevesGeometry());
        GeomProbeTest.setField(fx2.drawable, DrawableObject.class, "drawablePrim", rigidPrim);
        String line2 = DiagAlpha.sample$app_debug(fx2.drawable);
        assertNotNull(line2);
        System.out.println("BUILD66 ALPHA-G2: " + line2);
        assertTrue("rigid path: " + line2, line2.startsWith("ALPHA path=rigid "));
        assertTrue("nf=1: " + line2, line2.contains(" nf=1 "));
        assertFace0(line2, "1.000", null, null, "1.000", "opaque");

        // UNATTACHED: a world prim is never censused.
        SLObjectPrimInfo solo = GeomProbeTest.primInfo(9994);
        DrawableObject soloDrawable = GeomProbeTest.riggedDrawable(solo,
                GeomProbeTest.geomMeshData(UUID.randomUUID(), 1.067f, false));
        assertNull("unattached objects are not censused",
                DiagAlpha.sample$app_debug(soloDrawable));
    }

    // ---------------- (h) change re-emit ----------------

    @Test
    public void alphaChangeReemit() throws Exception {
        UUID blendID = UUID.randomUUID();
        FaceMaterialMaskTest.seedResolvedFactor(blendID,
                com.lumiyaviewer.lumiya.slproto.prims.GLTFMaterial.ALPHA_MODE_BLEND, 0.0f);
        WornFixture fx = wornSleeves(9995, 9996,
                FaceMaterialMaskTest.params(FaceMaterialMaskTest.OPAQUE_RGB, blendID,
                        UUID.randomUUID()), false);
        String first = DiagAlpha.sample$app_debug(fx.drawable);
        assertNotNull(first);
        assertTrue("first is the material-zeroed cull: " + first,
                first.contains(" cls=cull"));
        assertNull("an unchanged repeat stays silent", DiagAlpha.sample$app_debug(fx.drawable));

        // The classification changes (a fresh params build with
        // no material): the change is debounced inside the
        // per-prim interval...
        PrimDrawParams raw2 = FaceMaterialMaskTest.params(
                FaceMaterialMaskTest.OPAQUE_RGB, null, UUID.randomUUID());
        Method m = SLObjectInfo.class.getDeclaredMethod("withGLTFMaterials", PrimDrawParams.class);
        m.setAccessible(true);
        PrimDrawParams eff2 = (PrimDrawParams) m.invoke(fx.child, raw2);
        GeomProbeTest.setField(fx.child, SLObjectInfo.class, "primDrawParams", eff2);
        DrawablePrim prim2 = new DrawablePrim(eff2, FaceMaterialMaskTest.sleevesGeometry());
        GeomProbeTest.setField(fx.drawable, DrawableObject.class, "drawablePrim", prim2);
        assertNull("a change inside the interval is debounced",
                DiagAlpha.sample$app_debug(fx.drawable));

        // ...and re-emits with the new classification once the
        // interval has passed.
        Thread.sleep(1100);
        String second = DiagAlpha.sample$app_debug(fx.drawable);
        assertNotNull("the change re-emits after the interval", second);
        System.out.println("BUILD66 ALPHA-H: " + second);
        assertTrue("now opaque: " + second, second.contains(" cls=opaque"));
        assertTrue("no mat field now: " + second, !second.contains(" mat="));
        assertEquals("two ALPHA lines", 2, DiagAlpha.diagAlphaEmitted$app_debug());
    }
}
