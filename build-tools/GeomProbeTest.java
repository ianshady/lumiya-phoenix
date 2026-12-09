import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.google.common.collect.Maps;
import com.lumiyaviewer.lumiya.DiagLog;
import com.lumiyaviewer.lumiya.render.DiagGeom;
import com.lumiyaviewer.lumiya.render.DrawableObject;
import com.lumiyaviewer.lumiya.render.animesh.ControlAvatar;
import com.lumiyaviewer.lumiya.render.animesh.ControlAvatars;
import com.lumiyaviewer.lumiya.render.avatar.AvatarSkeleton;
import com.lumiyaviewer.lumiya.render.drawable.DrawablePrim;
import com.lumiyaviewer.lumiya.res.executors.PrimComputeExecutor;
import com.lumiyaviewer.lumiya.slproto.avatar.SLSkeletonBoneID;
import com.lumiyaviewer.lumiya.slproto.mesh.MeshData;
import com.lumiyaviewer.lumiya.slproto.mesh.MeshFace;
import com.lumiyaviewer.lumiya.slproto.mesh.MeshRiggingData;
import com.lumiyaviewer.lumiya.slproto.messages.ObjectUpdate;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectInfo;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectPrimInfo;
import com.lumiyaviewer.lumiya.slproto.textures.MutableSLTextureEntryFace;
import com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntry;
import com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntryFace;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import com.lumiyaviewer.rawbuffers.DirectByteBuffer;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.EnumMap;
import java.util.UUID;

/**
 * BUILD 63 -- rig proof for the restored GEOM + BINDCENSUS probes
 * and the redesigned DiagLog sink. Test-code only. (Build 59's
 * GeomProbeTest, adapted: the wearer-path control and the
 * CAVEVT/CAVDRAW/WTSUM classes are not restored in build 63 --
 * the probes are aimed at worn control-avatar linksets.)
 *
 * Fixtures (mirroring build 59's, which mirror
 * BindHeldProbeTest's construction patterns):
 *
 *  (a) STANDARD no-override linkset mesh: skins to mPelvis +
 *      mHead with the asset bind A(mPelvis) = (0,0,1.067) (the
 *      template bind). Its representative vertex sits AT the
 *      pelvis joint in bind space, fully weighted to mPelvis.
 *      At bind under an identity model matrix the full product
 *      must land it exactly on the wearer's pelvis joint:
 *      vland ~= hostjoint ~= jointland, delta ~= 0 -- and the
 *      line must carry branch= and modelorg= (the build-63
 *      fields the decider reads).
 *  (b) DEVIANT-bind mesh: A(mPelvis) = (0,0,1.496) planted (the
 *      floater assets' signature). The representative vertex sits
 *      at (0,0,1.496); the product must consume the ASSET's own
 *      inverse bind and land it on the skeleton's template
 *      pelvis (0,0,1.067). The same fixture's BINDCENSUS line
 *      must print the planted values (appelvis 1.496,
 *      invbindpelvis -1.496, resid ~ 0) AND the build-63 gate
 *      fields: altgate=absent, pelvisname=0, pelvisalt=absent.
 *  (c) CENSUS GATE TAXONOMY: planted captures for the remaining
 *      gate outcomes -- countmismatch (pelvisalt=rejected),
 *      admitted with an mPelvis override (pelvisalt=admitted +
 *      pelvisaltval), admitted without one
 *      (pelvisalt=subthreshold), and mPelvis not in joint_names
 *      (pelvisalt=notinames).
 *  (d) GATING DISCIPLINE: an unchanged second sample is sampled
 *      out; a state change inside the per-prim interval is
 *      debounced; the 1200-draw heartbeat fires only once the
 *      interval has also passed.
 *  (e) GLOBAL RATE CAP: first samples bypass the cap (bounded by
 *      distinct prims); a burst of state changes after the
 *      interval admits exactly 5 (the rolling-second cap).
 *  (f) ONE FILE + SINK DISCIPLINE: BINDCENSUS and GEOM land in
 *      DiagLog's single mirror stream (DiagLog.FILE_NAME ==
 *      "lumiya-debug-log.txt"); with the writer disabled, an
 *      over-cap burst drops newest with an exact counter
 *      (2048 queued, 500 dropped of 2548) and the mirror keeps
 *      every line.
 *  (g) BUILD 65 HOSTJOINT FROM THE ANCHOR: a mesh whose
 *      dominant joint is mGroin (not mPelvis/mKneeLeft/mHead --
 *      the misplaced-animesh case of pelvis-anchor-audit.md
 *      S9.5, where build 64 filled hostjoint 0 of 447 times)
 *      sampled on the attached branch with an anchor record:
 *      hostjoint is the host's ANCHOR landing verbatim, cavland
 *      is model o ajw, and hostdelta is their difference. With
 *      no anchor record the build-63/64 dominant-joint rule
 *      still applies (a head-dominant prim falls back to the
 *      host's head landing; a groin-dominant prim gets none).
 *
 * Shape-rig gate: control-avatar construction builds a real
 * AvatarSkeleton from the avatar asset set (like
 * BindHeldProbeTest).
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, manifest = Config.NONE)
public class GeomProbeTest {

    @Before
    public void setUp() {
        DiagLog.diagSetWriterEnabled$app_debug(true);
        DiagLog.diagMirrorClear$app_debug();
        DiagGeom.diagGeomReset$app_debug();
    }

    @After
    public void tearDown() {
        PrimComputeExecutor.getInstance().resume();
        ControlAvatars.clearAll();
    }

    static sun.misc.Unsafe unsafe() throws Exception {
        Field f = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
        f.setAccessible(true);
        return (sun.misc.Unsafe) f.get(null);
    }

    static void setField(Object target, Class<?> cls, String name, Object value) throws Exception {
        Field f = cls.getDeclaredField(name);
        f.setAccessible(true);
        f.set(target, value);
    }

    static Object getField(Object target, Class<?> cls, String name) throws Exception {
        Field f = cls.getDeclaredField(name);
        f.setAccessible(true);
        return f.get(target);
    }

    // ---------------- fixtures (mirroring BindHeldProbeTest) ----------------

    static SLTextureEntry textureEntry() {
        MutableSLTextureEntryFace m = new MutableSLTextureEntryFace(-1);
        m.setRGBA(0);
        m.setTextureID(UUID.randomUUID());
        m.setRepeatU(1.0f);
        m.setRepeatV(1.0f);
        SLTextureEntryFace f = SLTextureEntryFace.create(m);
        SLTextureEntryFace[] faces = new SLTextureEntryFace[32];
        for (int i = 0; i < 8; i++) {
            faces[i] = f;
        }
        return SLTextureEntry.create(f, faces);
    }

    static byte[] extraParamsBlob(int flags) {
        ByteBuffer blob = ByteBuffer.allocate(1 + 2 + 4 + 4);
        blob.order(ByteOrder.LITTLE_ENDIAN);
        blob.put((byte) 1);
        blob.putShort((short) 112);
        blob.putInt(4);
        blob.putInt(flags);
        return blob.array();
    }

    static ObjectUpdate.ObjectData fullUpdate(UUID uuid, int localID, int parentID, int flags) {
        ObjectUpdate.ObjectData d = new ObjectUpdate.ObjectData();
        d.ID = localID;
        d.FullID = uuid;
        d.ParentID = parentID;
        d.UpdateFlags = 0;
        d.State = 0;
        d.Scale = new LLVector3(1.0f, 1.0f, 1.0f);
        d.Text = new byte[0];
        d.TextColor = new byte[4];
        d.NameValue = new byte[0];
        d.ExtraParams = extraParamsBlob(flags);
        d.ObjectData = new byte[60];
        d.TextureEntry = textureEntry().packByteArray();
        return d;
    }

    /** Identity-rotation matrix with the given translation (column-major). */
    static void putTranslationMatrix(float[] out, int off, float tx, float ty, float tz) {
        float[] ident = new float[]{1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0, tx, ty, tz, 1};
        System.arraycopy(ident, 0, out, off, 16);
    }

    static float[] identityModel() {
        float[] m = new float[16];
        android.opengl.Matrix.setIdentityM(m, 0);
        return m;
    }

    /**
     * A two-vertex rigged mesh skinning to mPelvis (slot 0) and
     * mHead (slot 1), with asset bind A(mPelvis) = (0,0,pelvisZ).
     * Vertex 0 sits at the pelvis joint's bind position, weighted
     * 65535 to mPelvis; vertex 1 sits at the head joint's bind
     * position, weighted 30000 to mHead -- so the dominant joint
     * is mPelvis and vertex 0 is its representative vertex.
     */
    static MeshData geomMeshData(UUID meshId, float pelvisZ, boolean censusFields) throws Exception {
        int[] joints = new int[]{SLSkeletonBoneID.mPelvis.ordinal(), SLSkeletonBoneID.mHead.ordinal()};
        float[] invBinds = new float[32];
        putTranslationMatrix(invBinds, 0, 0.0f, 0.0f, -pelvisZ);
        putTranslationMatrix(invBinds, 16, 0.02f, 0.0f, -1.68f);
        MeshRiggingData rigging = MeshRiggingData.create(joints, invBinds, false);

        float[] verts = new float[]{
                0.0f, 0.0f, pelvisZ, 0.0f, 0.0f, 1.0f,
                -0.02f, 0.0f, 1.68f, 0.0f, 0.0f, 1.0f};
        DirectByteBuffer vertexBuffer = new DirectByteBuffer(verts.length * 4);
        vertexBuffer.loadFromFloatArray(0, verts, 0, verts.length);
        byte[] blob = new byte[]{
                0, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF,
                1, 0x30, 0x75, (byte) 0xFF};
        DirectByteBuffer weightBuffer = new DirectByteBuffer(blob.length);
        weightBuffer.loadFromByteArray(0, blob, 0, blob.length);

        sun.misc.Unsafe u = unsafe();
        MeshFace face = (MeshFace) u.allocateInstance(MeshFace.class);
        setField(face, MeshFace.class, "numVertices", Integer.valueOf(2));
        setField(face, MeshFace.class, "vertexBuffer", vertexBuffer);
        setField(face, MeshFace.class, "weightBuffer", weightBuffer);

        MeshData md = (MeshData) u.allocateInstance(MeshData.class);
        setField(md, MeshData.class, "riggingData", rigging);
        setField(md, MeshData.class, "pelvisOffset", Float.valueOf(0.0f));
        float[] bindShape = new float[16];
        putTranslationMatrix(bindShape, 0, 0.0f, 0.0f, 0.0f);
        setField(md, MeshData.class, "bindShapeMatrix", bindShape);
        setField(md, MeshData.class, "faces", new MeshFace[]{face});
        if (censusFields) {
            // The constructor's BINDCENSUS capture, planted as a
            // real parse of this asset would record it: a skin
            // block with 2 joint names, 2 inverse binds, no alt
            // block, no unresolved names, no pelvis offset;
            // mPelvis is joint_names[0].
            setField(md, MeshData.class, "diagSkinPresent", Boolean.TRUE);
            setField(md, MeshData.class, "diagJointNameCount", Integer.valueOf(2));
            setField(md, MeshData.class, "diagIbmCount", Integer.valueOf(2));
            setField(md, MeshData.class, "diagAltCount", Integer.valueOf(-1));
            setField(md, MeshData.class, "diagAltAdmitted", Boolean.FALSE);
            setField(md, MeshData.class, "diagAltGate", Integer.valueOf(0));
            setField(md, MeshData.class, "diagUnresCount", Integer.valueOf(0));
            setField(md, MeshData.class, "diagPelvisOffsetRaw", Float.valueOf(0.0f));
            setField(md, MeshData.class, "diagPelvisNameIndex", Integer.valueOf(0));
        }
        md.setMeshId(meshId);
        return md;
    }

    static DrawableObject riggedDrawable(SLObjectInfo objInfo, MeshData meshData) throws Exception {
        sun.misc.Unsafe u = unsafe();
        Object geometry = u.allocateInstance(
                Class.forName("com.lumiyaviewer.lumiya.render.drawable.DrawableGeometry"));
        setField(geometry, Class.forName("com.lumiyaviewer.lumiya.render.drawable.DrawableGeometry"),
                "meshData", meshData);
        setField(geometry, Class.forName("com.lumiyaviewer.lumiya.render.drawable.DrawableGeometry"),
                "isRiggedMesh", Boolean.TRUE);
        DrawablePrim prim = (DrawablePrim) u.allocateInstance(DrawablePrim.class);
        setField(prim, DrawablePrim.class, "isRiggedMesh", Boolean.TRUE);
        setField(prim, DrawablePrim.class, "volumeGeometry", geometry);
        DrawableObject drawable = (DrawableObject) u.allocateInstance(DrawableObject.class);
        setField(drawable, DrawableObject.class, "objInfo", objInfo);
        setField(drawable, DrawableObject.class, "drawablePrim", prim);
        return drawable;
    }

    /** A bind-composed skeleton from a fresh control avatar. */
    static AvatarSkeleton bindSkeleton(int localId) throws Exception {
        SLObjectPrimInfo hostRoot = new SLObjectPrimInfo();
        hostRoot.ApplyObjectUpdate(fullUpdate(UUID.randomUUID(), localId, 0, 1));
        ControlAvatar hostCav = new ControlAvatar(hostRoot);
        AvatarSkeleton skel = hostCav.getSkeleton();
        assertNotNull("the skeleton exists at creation", skel);
        Method compose = ControlAvatar.class.getDeclaredMethod("composeSkeleton",
                AvatarSkeleton.class,
                com.lumiyaviewer.lumiya.render.avatar.AvatarAnimationList.class);
        compose.setAccessible(true);
        compose.invoke(hostCav, skel, null);
        return skel;
    }

    static SLObjectPrimInfo primInfo(int localId) {
        SLObjectPrimInfo info = new SLObjectPrimInfo();
        info.ApplyObjectUpdate(fullUpdate(UUID.randomUUID(), localId, 0, 0));
        return info;
    }

    static float[] vec(String line, String key) {
        int i = line.indexOf(" " + key + "=");
        assertTrue("line carries " + key + ": " + line, i >= 0);
        int start = i + key.length() + 2;
        int end = line.indexOf(' ', start);
        String body = end < 0 ? line.substring(start) : line.substring(start, end);
        if (body.equals("-")) {
            return null;
        }
        String[] parts = body.split(",");
        float[] out = new float[parts.length];
        for (int k = 0; k < parts.length; k++) {
            out[k] = Float.parseFloat(parts[k]);
        }
        return out;
    }

    static void assertVecNear(String what, float[] v, float x, float y, float z, float tol) {
        assertNotNull(what + " is present", v);
        assertEquals(what + " x", x, v[0], tol);
        assertEquals(what + " y", y, v[1], tol);
        assertEquals(what + " z", z, v[2], tol);
    }

    // ---------------- (a) standard bind, cav path ----------------

    @Test
    public void geomStandardBindLandsOnWearerJoint() throws Exception {
        AvatarSkeleton skel = bindSkeleton(9801);
        // Fixture sanity: the rig skeleton's bind pelvis is the
        // template's (0,0,1.067).
        float[] jwm = skel.getJointWorldMatrix();
        int pb = SLSkeletonBoneID.mPelvis.ordinal() * 16;
        assertEquals("bind pelvis z", 1.067f, jwm[pb + 14], 0.01f);

        UUID meshId = UUID.randomUUID();
        MeshData md = geomMeshData(meshId, 1.067f, false);
        DrawableObject drawable = riggedDrawable(primInfo(9802), md);

        String line = DiagGeom.sample$app_debug("cav", "attached", UUID.randomUUID().toString(),
                drawable, skel, identityModel(), true, SLSkeletonBoneID.mPelvis,
                "state-a", new float[]{0.0f, 0.0f, 1.067f}, null, null, new float[]{0.0f, 0.0f, 1.067f});
        assertNotNull("the first sample emits", line);
        System.out.println("BUILD63 GEOM-A: " + line);
        assertTrue("GEOM line: " + line, line.startsWith("GEOM path=cav "));
        assertTrue("branch field: " + line, line.contains(" branch=attached "));
        assertTrue("GL30 product: " + line, line.contains(" gl=30 "));
        assertTrue("dominant joint is mPelvis: " + line, line.contains(" joint=mPelvis "));
        assertTrue("fully weighted: " + line, line.contains(" w=1.000 "));
        assertVecNear("modelorg", vec(line, "modelorg"), 0.0f, 0.0f, 0.0f, 0.001f);
        assertVecNear("vbind", vec(line, "vbind"), 0.0f, 0.0f, 1.067f, 0.001f);
        // The full product at bind: the vertex lands ON the
        // wearer's pelvis joint -- geometry level, not joint
        // level.
        assertVecNear("vland", vec(line, "vland"), 0.0f, 0.0f, 1.067f, 0.01f);
        assertVecNear("jointland", vec(line, "jointland"), 0.0f, 0.0f, 1.067f, 0.01f);
        assertVecNear("hostjoint", vec(line, "hostjoint"), 0.0f, 0.0f, 1.067f, 0.001f);
        // BUILD 65: the CAV's own anchor landing and the frame
        // delta ride along; at bind under an identity model the
        // two pelvis landings coincide, so the delta vanishes.
        assertVecNear("cavland", vec(line, "cavland"), 0.0f, 0.0f, 1.067f, 0.01f);
        assertVecNear("hostdelta", vec(line, "hostdelta"), 0.0f, 0.0f, 0.0f, 0.01f);
        assertVecNear("delta", vec(line, "delta"), 0.0f, 0.0f, 0.0f, 0.01f);
        assertVecNear("ajw", vec(line, "ajw"), 0.0f, 0.0f, 1.067f, 0.01f);
        assertVecNear("ainvbind", vec(line, "ainvbind"), 0.0f, 0.0f, -1.067f, 0.001f);
        assertVecNear("abind", vec(line, "abind"), 0.0f, 0.0f, 1.067f, 0.001f);

        // Sampling discipline: an unchanged second sample is
        // sampled out.
        String again = DiagGeom.sample$app_debug("cav", "attached", UUID.randomUUID().toString(),
                drawable, skel, identityModel(), true, SLSkeletonBoneID.mPelvis,
                "state-a", new float[]{0.0f, 0.0f, 1.067f}, null, null, new float[]{0.0f, 0.0f, 1.067f});
        assertNull("an unchanged draw does not re-emit", again);
    }

    // ---------------- (b) deviant bind + BINDCENSUS ----------------

    @Test
    public void geomDeviantBindConsumedAndCensused() throws Exception {
        AvatarSkeleton skel = bindSkeleton(9811);
        UUID meshId = UUID.randomUUID();
        MeshData md = geomMeshData(meshId, 1.496f, true);
        DrawableObject drawable = riggedDrawable(primInfo(9812), md);

        String line = DiagGeom.sample$app_debug("cav", "attached", UUID.randomUUID().toString(),
                drawable, skel, identityModel(), true, SLSkeletonBoneID.mPelvis,
                "state-b", new float[]{0.0f, 0.0f, 1.067f}, null, null, new float[]{0.0f, 0.0f, 1.067f});
        assertNotNull("the first sample emits", line);
        System.out.println("BUILD63 GEOM-B: " + line);
        assertVecNear("vbind", vec(line, "vbind"), 0.0f, 0.0f, 1.496f, 0.001f);
        // The asset's own inverse bind is consumed: the vertex
        // lands on the skeleton's template pelvis (1.067), NOT at
        // its deviant bind height (1.496).
        assertVecNear("vland", vec(line, "vland"), 0.0f, 0.0f, 1.067f, 0.01f);
        assertVecNear("abind", vec(line, "abind"), 0.0f, 0.0f, 1.496f, 0.001f);
        assertVecNear("ainvbind", vec(line, "ainvbind"), 0.0f, 0.0f, -1.496f, 0.001f);

        String census = md.diagBindCensusLine$app_debug();
        assertNotNull("the bind census fired on the mesh-id stamp", census);
        System.out.println("BUILD63 BINDCENSUS: " + census);
        assertTrue("census keys the mesh: " + census, census.startsWith("BINDCENSUS mesh=" + meshId));
        assertTrue("census joints: " + census, census.contains(" joints=2 "));
        assertTrue("census names: " + census, census.contains(" names=2 "));
        assertTrue("census ibm: " + census, census.contains(" ibm=2 "));
        assertTrue("census alt absent: " + census, census.contains(" alt=-1 "));
        assertTrue("census unres: " + census, census.contains(" unres=0 "));
        assertTrue("census appelvis is the planted deviant bind: " + census,
                census.contains(" appelvis=0.000,0.000,1.496"));
        assertTrue("census invbindpelvis is the stored matrix: " + census,
                census.contains(" invbindpelvis=0.000,0.000,-1.496"));
        assertTrue("census residual is zero: " + census, census.contains(" resid=0.000000"));
        // Build 63's gate fields: no alt block at all, mPelvis in
        // joint_names at index 0, so its alt entry is absent --
        // categorically distinct from present-but-rejected.
        assertTrue("census altgate: " + census, census.contains(" altgate=absent "));
        assertTrue("census pelvisname: " + census, census.contains(" pelvisname=0 "));
        assertTrue("census pelvisalt: " + census, census.contains(" pelvisalt=absent"));
    }

    // ---------------- (c) census gate taxonomy ----------------

    static MeshData censusVariant(int altCount, int altGate, boolean altAdmitted,
                                    int pelvisNameIndex, boolean withPelvisOverride) throws Exception {
        UUID meshId = UUID.randomUUID();
        MeshData md = geomMeshData(meshId, 1.067f, false);
        setField(md, MeshData.class, "diagSkinPresent", Boolean.TRUE);
        setField(md, MeshData.class, "diagJointNameCount", Integer.valueOf(2));
        setField(md, MeshData.class, "diagIbmCount", Integer.valueOf(2));
        setField(md, MeshData.class, "diagAltCount", Integer.valueOf(altCount));
        setField(md, MeshData.class, "diagAltAdmitted", Boolean.valueOf(altAdmitted));
        setField(md, MeshData.class, "diagAltGate", Integer.valueOf(altGate));
        setField(md, MeshData.class, "diagUnresCount", Integer.valueOf(0));
        setField(md, MeshData.class, "diagPelvisOffsetRaw", Float.valueOf(0.0f));
        setField(md, MeshData.class, "diagPelvisNameIndex", Integer.valueOf(pelvisNameIndex));
        if (withPelvisOverride) {
            EnumMap<SLSkeletonBoneID, float[]> map = new EnumMap<>(SLSkeletonBoneID.class);
            map.put(SLSkeletonBoneID.mPelvis, new float[]{0.01f, 0.0f, 1.2f});
            setField(md, MeshData.class, "jointTranslations", Maps.immutableEnumMap(map));
        }
        // The census fires on the stamp, now over the planted
        // capture (the fixture's own stamp was a no-op: no skin
        // capture was planted then).
        md.setMeshId(meshId);
        return md;
    }

    @Test
    public void censusGateTaxonomy() throws Exception {
        // Count mismatch: the block exists but the gate refuses
        // it, and the reason is named.
        String mismatch = censusVariant(3, 2, false, 0, false).diagBindCensusLine$app_debug();
        assertNotNull(mismatch);
        System.out.println("BUILD63 CENSUS-MISMATCH: " + mismatch);
        assertTrue("alt printed: " + mismatch, mismatch.contains(" alt=3 "));
        assertTrue("altadm 0: " + mismatch, mismatch.contains(" altadm=0 "));
        assertTrue("gate named: " + mismatch, mismatch.contains(" altgate=countmismatch "));
        assertTrue("pelvis rejected: " + mismatch, mismatch.contains(" pelvisalt=rejected"));

        // Admitted block carrying an mPelvis override: the stored
        // value is printed.
        String admitted = censusVariant(2, 4, true, 0, true).diagBindCensusLine$app_debug();
        assertNotNull(admitted);
        System.out.println("BUILD63 CENSUS-ADMITTED: " + admitted);
        assertTrue("gate admitted: " + admitted, admitted.contains(" altgate=admitted "));
        assertTrue("pelvis admitted: " + admitted, admitted.contains(" pelvisalt=admitted "));
        assertTrue("pelvis value: " + admitted, admitted.contains(" pelvisaltval=0.010,0.000,1.200"));

        // Admitted block whose mPelvis entry fell to the per-bone
        // threshold: no override in the mesh's final map.
        String sub = censusVariant(2, 4, true, 0, false).diagBindCensusLine$app_debug();
        assertNotNull(sub);
        System.out.println("BUILD63 CENSUS-SUBTHRESHOLD: " + sub);
        assertTrue("gate admitted: " + sub, sub.contains(" altgate=admitted "));
        assertTrue("pelvis subthreshold: " + sub, sub.contains(" pelvisalt=subthreshold"));

        // mPelvis not among the skin joints at all.
        String notin = censusVariant(-1, 0, false, -1, false).diagBindCensusLine$app_debug();
        assertNotNull(notin);
        System.out.println("BUILD63 CENSUS-NOTINNAMES: " + notin);
        assertTrue("pelvisname -1: " + notin, notin.contains(" pelvisname=-1 "));
        assertTrue("pelvis notinames: " + notin, notin.contains(" pelvisalt=notinames"));
    }

    // ---------------- (d) gating discipline ----------------

    @Test
    public void geomGatingDiscipline() throws Exception {
        AvatarSkeleton skel = bindSkeleton(9841);
        MeshData md = geomMeshData(UUID.randomUUID(), 1.067f, false);
        DrawableObject drawable = riggedDrawable(primInfo(9842), md);

        String first = DiagGeom.sample$app_debug("cav", "attached", "root-d",
                drawable, skel, identityModel(), true, SLSkeletonBoneID.mPelvis,
                "state-d", new float[]{0.0f, 0.0f, 1.067f}, null, null, new float[]{0.0f, 0.0f, 1.067f});
        assertNotNull("the first sample emits", first);
        // 1200 further draws inside the per-prim interval: the
        // heartbeat count is reached (at draw 1201) but the
        // interval still gates it out -- nothing emits, and the
        // pending heartbeat is not consumed.
        for (int i = 0; i < 1200; i++) {
            String s = DiagGeom.sample$app_debug("cav", "attached", "root-d",
                    drawable, skel, identityModel(), true, SLSkeletonBoneID.mPelvis,
                    "state-d", new float[]{0.0f, 0.0f, 1.067f}, null, null, new float[]{0.0f, 0.0f, 1.067f});
            assertNull("draw " + (i + 2) + " inside the interval is gated out", s);
        }
        assertEquals("one line so far", 1, DiagGeom.diagGeomHistory$app_debug().size());
        // Once the interval has passed, the pending heartbeat
        // fires on the next draw.
        Thread.sleep(1100);
        String beat = DiagGeom.sample$app_debug("cav", "attached", "root-d",
                drawable, skel, identityModel(), true, SLSkeletonBoneID.mPelvis,
                "state-d", new float[]{0.0f, 0.0f, 1.067f}, null, null, new float[]{0.0f, 0.0f, 1.067f});
        assertNotNull("the heartbeat emits after the interval", beat);
        assertEquals("two lines", 2, DiagGeom.diagGeomHistory$app_debug().size());
        assertEquals("emitted counter agrees", 2, DiagGeom.diagGeomEmitted$app_debug());
    }

    // ---------------- (e) global rate cap ----------------

    @Test
    public void geomGlobalRateCap() throws Exception {
        AvatarSkeleton skel = bindSkeleton(9851);
        DrawableObject[] drawables = new DrawableObject[8];
        for (int i = 0; i < drawables.length; i++) {
            MeshData md = geomMeshData(UUID.randomUUID(), 1.067f, false);
            drawables[i] = riggedDrawable(primInfo(9860 + i), md);
            String first = DiagGeom.sample$app_debug("cav", "attached", "root-e",
                    drawables[i], skel, identityModel(), true, SLSkeletonBoneID.mPelvis,
                    "k1", new float[]{0.0f, 0.0f, 1.067f}, null, null, new float[]{0.0f, 0.0f, 1.067f});
            assertNotNull("first sample for prim " + i + " bypasses the cap", first);
        }
        assertEquals("eight firsts", 8, DiagGeom.diagGeomEmitted$app_debug());
        // State changes inside the per-prim interval: debounced.
        for (int i = 0; i < drawables.length; i++) {
            String s = DiagGeom.sample$app_debug("cav", "attached", "root-e",
                    drawables[i], skel, identityModel(), true, SLSkeletonBoneID.mPelvis,
                    "k2", new float[]{0.0f, 0.0f, 1.067f}, null, null, new float[]{0.0f, 0.0f, 1.067f});
            assertNull("state change inside the interval is debounced (prim " + i + ")", s);
        }
        // After the interval, a burst of state changes admits
        // exactly the global cap (5 per rolling second).
        Thread.sleep(1100);
        int emitted = 0;
        for (int i = 0; i < drawables.length; i++) {
            String s = DiagGeom.sample$app_debug("cav", "attached", "root-e",
                    drawables[i], skel, identityModel(), true, SLSkeletonBoneID.mPelvis,
                    "k2", new float[]{0.0f, 0.0f, 1.067f}, null, null, new float[]{0.0f, 0.0f, 1.067f});
            if (s != null) {
                emitted++;
            }
        }
        assertEquals("the burst admits exactly the global cap", 5, emitted);
        assertEquals("emitted counter agrees", 13, DiagGeom.diagGeomEmitted$app_debug());
    }

    // ---------------- (f) one file + sink discipline ----------------

    @Test
    public void oneStreamAndSinkDiscipline() throws Exception {
        assertEquals("the one log file", "lumiya-debug-log.txt", DiagLog.FILE_NAME);

        // A censused mesh stamp and a GEOM sample land in the ONE
        // mirror stream -- the stream that drains to the one file.
        AvatarSkeleton skel = bindSkeleton(9871);
        MeshData md = geomMeshData(UUID.randomUUID(), 1.496f, true);
        DrawableObject drawable = riggedDrawable(primInfo(9872), md);
        assertNotNull(DiagGeom.sample$app_debug("cav", "attached", "root-f",
                drawable, skel, identityModel(), true, SLSkeletonBoneID.mPelvis,
                "state-f", new float[]{0.0f, 0.0f, 1.067f}, null, null, new float[]{0.0f, 0.0f, 1.067f}));
        boolean censusSeen = false;
        boolean geomSeen = false;
        for (String l : DiagLog.diagMirror$app_debug()) {
            if (l.startsWith("BINDCENSUS ")) {
                censusSeen = true;
            }
            if (l.startsWith("GEOM ")) {
                geomSeen = true;
            }
        }
        assertTrue("the one stream carries BINDCENSUS", censusSeen);
        assertTrue("the one stream carries GEOM", geomSeen);
        assertTrue("the file side is not latched off", DiagLog.diagFileEnabled$app_debug());

        // Sink discipline: with the writer disabled, write() is
        // mirror + bounded queue only. An over-cap burst drops
        // newest with an exact counter; the mirror keeps all.
        DiagLog.diagSetWriterEnabled$app_debug(false);
        long deadline = System.currentTimeMillis() + 5000;
        while (DiagLog.diagWriterRunning$app_debug()
                && System.currentTimeMillis() < deadline) {
            Thread.sleep(10);
        }
        assertTrue("the writer stopped", !DiagLog.diagWriterRunning$app_debug());
        DiagLog.diagQueueClear$app_debug();
        DiagLog.diagMirrorClear$app_debug();
        try {
            for (int i = 0; i < 2548; i++) {
                DiagLog.write("DROPTEST " + i);
            }
            assertEquals("queue holds exactly its cap", 2048, DiagLog.diagPending$app_debug());
            assertEquals("the overflow dropped newest, counted", 500L, DiagLog.diagDropped$app_debug());
            assertEquals("the mirror kept every line", 2548L, DiagLog.diagMirrorTotal$app_debug());
        } finally {
            DiagLog.diagSetWriterEnabled$app_debug(true);
            DiagLog.diagQueueClear$app_debug();
        }
    }

    // ---------------- (g) build 65: hostjoint from the anchor ----------------

    /**
     * A rigged mesh whose DOMINANT joint is mGroin -- not one of
     * the three joints build 64's hostjoint rule knew. Slots:
     * mPelvis (0), mGroin (1). Vertex 0 sits at the groin joint's
     * bind position (read from the fixture skeleton), weighted
     * 65535 to mGroin; vertex 1 sits at the pelvis bind position,
     * weighted 30000 to mPelvis. The groin inverse bind is the
     * exact inverse of the skeleton's groin joint-world matrix,
     * so the full product lands vertex 0 on the groin joint
     * itself.
     */
    static MeshData geomMeshDataGroinDominant(AvatarSkeleton skel) throws Exception {
        float[] jwm = skel.getJointWorldMatrix();
        int gb = SLSkeletonBoneID.mGroin.ordinal() * 16;
        assertTrue("the fixture skeleton carries mGroin",
                gb + 16 <= jwm.length);
        float gx = jwm[gb + 12], gy = jwm[gb + 13], gz = jwm[gb + 14];
        float[] groinInv = new float[16];
        assertTrue("the groin bind inverts",
                android.opengl.Matrix.invertM(groinInv, 0, jwm, gb));
        int[] joints = new int[]{SLSkeletonBoneID.mPelvis.ordinal(), SLSkeletonBoneID.mGroin.ordinal()};
        float[] invBinds = new float[32];
        putTranslationMatrix(invBinds, 0, 0.0f, 0.0f, -1.067f);
        System.arraycopy(groinInv, 0, invBinds, 16, 16);
        MeshRiggingData rigging = MeshRiggingData.create(joints, invBinds, false);

        float[] verts = new float[]{
                gx, gy, gz, 0.0f, 0.0f, 1.0f,
                0.0f, 0.0f, 1.067f, 0.0f, 0.0f, 1.0f};
        DirectByteBuffer vertexBuffer = new DirectByteBuffer(verts.length * 4);
        vertexBuffer.loadFromFloatArray(0, verts, 0, verts.length);
        byte[] blob = new byte[]{
                1, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF,
                0, 0x30, 0x75, (byte) 0xFF};
        DirectByteBuffer weightBuffer = new DirectByteBuffer(blob.length);
        weightBuffer.loadFromByteArray(0, blob, 0, blob.length);

        sun.misc.Unsafe u = unsafe();
        MeshFace face = (MeshFace) u.allocateInstance(MeshFace.class);
        setField(face, MeshFace.class, "numVertices", Integer.valueOf(2));
        setField(face, MeshFace.class, "vertexBuffer", vertexBuffer);
        setField(face, MeshFace.class, "weightBuffer", weightBuffer);

        MeshData md = (MeshData) u.allocateInstance(MeshData.class);
        setField(md, MeshData.class, "riggingData", rigging);
        setField(md, MeshData.class, "pelvisOffset", Float.valueOf(0.0f));
        float[] bindShape = new float[16];
        putTranslationMatrix(bindShape, 0, 0.0f, 0.0f, 0.0f);
        setField(md, MeshData.class, "bindShapeMatrix", bindShape);
        setField(md, MeshData.class, "faces", new MeshFace[]{face});
        md.setMeshId(UUID.randomUUID());
        return md;
    }

    /**
     * geomMeshData with the weights flipped: vertex 0 is the
     * head vertex, weighted 65535 to mHead, so mHead dominates;
     * vertex 1 is the pelvis vertex at 30000.
     */
    static MeshData geomMeshDataHeadDominant() throws Exception {
        int[] joints = new int[]{SLSkeletonBoneID.mPelvis.ordinal(), SLSkeletonBoneID.mHead.ordinal()};
        float[] invBinds = new float[32];
        putTranslationMatrix(invBinds, 0, 0.0f, 0.0f, -1.067f);
        putTranslationMatrix(invBinds, 16, 0.02f, 0.0f, -1.68f);
        MeshRiggingData rigging = MeshRiggingData.create(joints, invBinds, false);

        float[] verts = new float[]{
                -0.02f, 0.0f, 1.68f, 0.0f, 0.0f, 1.0f,
                0.0f, 0.0f, 1.067f, 0.0f, 0.0f, 1.0f};
        DirectByteBuffer vertexBuffer = new DirectByteBuffer(verts.length * 4);
        vertexBuffer.loadFromFloatArray(0, verts, 0, verts.length);
        byte[] blob = new byte[]{
                1, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF,
                0, 0x30, 0x75, (byte) 0xFF};
        DirectByteBuffer weightBuffer = new DirectByteBuffer(blob.length);
        weightBuffer.loadFromByteArray(0, blob, 0, blob.length);

        sun.misc.Unsafe u = unsafe();
        MeshFace face = (MeshFace) u.allocateInstance(MeshFace.class);
        setField(face, MeshFace.class, "numVertices", Integer.valueOf(2));
        setField(face, MeshFace.class, "vertexBuffer", vertexBuffer);
        setField(face, MeshFace.class, "weightBuffer", weightBuffer);

        MeshData md = (MeshData) u.allocateInstance(MeshData.class);
        setField(md, MeshData.class, "riggingData", rigging);
        setField(md, MeshData.class, "pelvisOffset", Float.valueOf(0.0f));
        float[] bindShape = new float[16];
        putTranslationMatrix(bindShape, 0, 0.0f, 0.0f, 0.0f);
        setField(md, MeshData.class, "bindShapeMatrix", bindShape);
        setField(md, MeshData.class, "faces", new MeshFace[]{face});
        md.setMeshId(UUID.randomUUID());
        return md;
    }

    @Test
    public void geomHostjointFromAnchor() throws Exception {
        AvatarSkeleton skel = bindSkeleton(9881);
        float[] jwm = skel.getJointWorldMatrix();
        int gb = SLSkeletonBoneID.mGroin.ordinal() * 16;
        float gx = jwm[gb + 12], gy = jwm[gb + 13], gz = jwm[gb + 14];

        float[] model = new float[16];
        putTranslationMatrix(model, 0, 100.0f, 200.0f, 300.0f);

        // The misplaced-animesh shape: dominant joint mGroin,
        // anchor mPelvis, an anchor record present. Build 64's
        // rule filled NOTHING for this prim (hostjoint=- in 447
        // of 447 device samples); build 65 fills it from the
        // anchor record.
        MeshData md = geomMeshDataGroinDominant(skel);
        DrawableObject drawable = riggedDrawable(primInfo(9882), md);
        String line = DiagGeom.sample$app_debug("cav", "attached", "root-g",
                drawable, skel, model, true, SLSkeletonBoneID.mPelvis,
                "state-g", null, null, null, new float[]{99.0f, 201.0f, 300.5f});
        assertNotNull("the first sample emits", line);
        System.out.println("BUILD65 GEOM-G: " + line);
        assertTrue("dominant joint is mGroin: " + line, line.contains(" joint=mGroin "));
        assertTrue("anchor is mPelvis: " + line, line.contains(" anchor=mPelvis "));
        // The product still lands the vertex on the groin joint,
        // under the model translation.
        assertVecNear("vland", vec(line, "vland"), gx + 100.0f, gy + 200.0f, gz + 300.0f, 0.01f);
        assertVecNear("jointland", vec(line, "jointland"), gx + 100.0f, gy + 200.0f, gz + 300.0f, 0.01f);
        // hostjoint is the anchor record verbatim -- the host
        // wearer's pelvis landing the compose hook recorded.
        assertVecNear("hostjoint", vec(line, "hostjoint"), 99.0f, 201.0f, 300.5f, 0.001f);
        // cavland = model o ajw: the CAV's own pelvis landing.
        assertVecNear("cavland", vec(line, "cavland"), 100.0f, 200.0f, 301.067f, 0.01f);
        // hostdelta states the frame displacement directly.
        assertVecNear("hostdelta", vec(line, "hostdelta"), 1.0f, -1.0f, 0.567f, 0.01f);

        // No anchor record: the groin-dominant prim gets no
        // hostjoint (the build-63/64 fallback knows only pelvis /
        // kneeL / head), and hostdelta stays empty with it --
        // while cavland is still stated.
        MeshData md2 = geomMeshDataGroinDominant(skel);
        DrawableObject drawable2 = riggedDrawable(primInfo(9883), md2);
        String line2 = DiagGeom.sample$app_debug("cav", "attached", "root-g",
                drawable2, skel, model, true, SLSkeletonBoneID.mPelvis,
                "state-g2", null, null, null, null);
        assertNotNull("the first sample emits", line2);
        System.out.println("BUILD65 GEOM-G2: " + line2);
        assertTrue("no hostjoint without an anchor record: " + line2,
                line2.contains(" hostjoint=- "));
        assertNull("hostdelta empty without hostjoint", vec(line2, "hostdelta"));
        assertVecNear("cavland", vec(line2, "cavland"), 100.0f, 200.0f, 301.067f, 0.01f);

        // The old dominant-joint cases do not regress: a
        // head-dominant prim WITH an anchor record takes the
        // anchor's landing (the build-65 rule); the SAME prim
        // shape WITHOUT one falls back to build 64's rule and
        // takes the host's head landing.
        MeshData md3 = geomMeshDataHeadDominant();
        DrawableObject drawable3 = riggedDrawable(primInfo(9884), md3);
        String line3 = DiagGeom.sample$app_debug("cav", "attached", "root-g",
                drawable3, skel, identityModel(), true, SLSkeletonBoneID.mPelvis,
                "state-g3", new float[]{7.0f, 8.0f, 9.0f}, null,
                new float[]{70.0f, 80.0f, 90.0f}, new float[]{7.0f, 8.0f, 9.0f});
        assertNotNull("the first sample emits", line3);
        System.out.println("BUILD65 GEOM-G3: " + line3);
        assertTrue("dominant joint is mHead: " + line3, line3.contains(" joint=mHead "));
        assertVecNear("hostjoint is the anchor's landing", vec(line3, "hostjoint"),
                7.0f, 8.0f, 9.0f, 0.001f);

        MeshData md4 = geomMeshDataHeadDominant();
        DrawableObject drawable4 = riggedDrawable(primInfo(9885), md4);
        String line4 = DiagGeom.sample$app_debug("cav", "attached", "root-g",
                drawable4, skel, identityModel(), true, SLSkeletonBoneID.mPelvis,
                "state-g4", new float[]{7.0f, 8.0f, 9.0f}, null,
                new float[]{70.0f, 80.0f, 90.0f}, null);
        assertNotNull("the first sample emits", line4);
        System.out.println("BUILD65 GEOM-G4: " + line4);
        assertVecNear("hostjoint falls back to the head landing", vec(line4, "hostjoint"),
                70.0f, 80.0f, 90.0f, 0.001f);
    }
}
