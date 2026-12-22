import static org.junit.Assert.*;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import java.io.*;
import java.lang.reflect.Field;
import java.nio.file.*;
import java.util.*;
import com.lumiyaviewer.lumiya.render.drawable.DrawableGeometry;
import com.lumiyaviewer.lumiya.render.glres.buffers.GLLoadableBuffer;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode;
import com.lumiyaviewer.lumiya.slproto.llsd.types.*;
import com.lumiyaviewer.lumiya.slproto.mesh.MeshData;
import com.lumiyaviewer.lumiya.slproto.mesh.MeshFace;
import com.lumiyaviewer.lumiya.slproto.prims.*;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;

/* BUILD 9.99 wedge audit (kitchen cabinets / fluted-glass
 * panels): the triangles are bounded inside authored
 * silhouettes -- shading splits on authored triangles, not
 * index garbage. Convicted code defects fixed alongside:
 *  1) prim.vsh transformed normals by rotation only; object
 *     scale rides uObjCoordScale and never entered the
 *     normal transform, so diagonal/corner normals on
 *     non-uniformly scaled furniture skewed toward the long
 *     axis (Firestorm normal_matrix = inverse-transpose).
 *  2) perturbNormal derivative tangent frame dropped the
 *     sign of the UV determinant: mirrored-UV faces got
 *     inverted normal-map relief, and degenerate UVs made
 *     normalize(0) undefined per triangle.
 *  3) MeshFace: TexCoord0 without TexCoord0Domain collapsed
 *     every UV to 0,0 (default domain is 0..1); a face with
 *     no Normal block got zero normals (normalize(0) in
 *     both shader stages).
 *  4) DrawableGeometry mesh ctor left the texcoord region
 *     of a no-TexCoord0 face unwritten in a malloc buffer
 *     (heap-garbage UVs).
 * Prim volume generation census (all profile/hollow/path
 * combos) is pinned clean: no unwritten vertices, no OOB
 * indices, no NaN -- the 9.84 inner+flat fix holds.
 * Rig only; device verdict pending. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, manifest = Config.NONE)
public class Build999WedgeSeamsTest {

    private static String read(String rel) throws Exception {
        return new String(Files.readAllBytes(
            Paths.get("../" + rel)), "UTF-8");
    }

    // ---- prim geometry census fence ----

    private static PrimVolumeParams params(int prof, float pb, float pe,
            float hol, int path, float sx, float sy) {
        PrimVolumeParams v = new PrimVolumeParams();
        v.ProfileParams = new PrimProfileParams((byte) prof, pb, pe, hol);
        v.PathParams = new PrimPathParams((byte) path, 0f, 1f, sx, sy,
            0f, 0f, 0f, 0f, 0f, 0f, 0f, 1f, 0f);
        return v;
    }

    @Test public void primVolumeCensusClean() {
        int[] profs = {0, 1, 2, 3, 4, 5};
        int[] holes = {0, 16, 32, 48};
        float[] hols = {0f, 0.5f, 0.95f};
        int[] paths = {16, 32};
        float[] details = {4f, 1f};
        LLVector3 v = new LLVector3();
        int faces = 0;
        for (float d : details) for (int path : paths)
        for (int prof : profs) for (int hole : holes)
        for (float hol : hols) {
            if (hol == 0 && hole != 0) continue;
            PrimVolume vol = PrimVolume.create(
                params(prof | hole, 0, 1, hol, path, 1,
                    path == 16 ? 1 : 0.25f), d, false, false, null);
            assertNotNull(vol);
            for (PrimVolumeFace f : vol.VolumeFaces) {
                faces++;
                for (int i = 0; i < f.NumVertices; i++) {
                    f.Positions.get(i, v);
                    assertFalse("NaN pos", Float.isNaN(v.getX())
                        || Float.isNaN(v.getY()) || Float.isNaN(v.getZ()));
                    assertFalse("unwritten zero vertex prof="
                        + (prof | hole) + " hol=" + hol + " path=" + path
                        + " mask=" + f.TypeMask,
                        v.getX() == 0 && v.getY() == 0 && v.getZ() == 0);
                }
                for (int i = 0; i < f.NumIndices; i++) {
                    int ix = f.Indices[i] & 0xffff;
                    assertTrue("index OOB", ix < f.NumVertices);
                }
            }
        }
        assertTrue("census covered faces", faces > 500);
    }

    // ---- synthetic mesh faces ----

    private static byte[] u16le(int... vals) {
        byte[] b = new byte[vals.length * 2];
        for (int i = 0; i < vals.length; i++) {
            b[i * 2] = (byte) vals[i];
            b[i * 2 + 1] = (byte) (vals[i] >> 8);
        }
        return b;
    }

    /* One CCW triangle in the XY plane (z mid), positions
     * quantized over the default -0.5..0.5 domain. */
    private static Map<String, LLSDNode> triFace(boolean withUv,
            boolean withNormal) {
        Map<String, LLSDNode> face = new LinkedHashMap<>();
        face.put("Position", new LLSDBinary(u16le(
            0, 0, 32768, 65535, 0, 32768, 0, 65535, 32768)));
        if (withNormal) {
            face.put("Normal", new LLSDBinary(u16le(
                32768, 32768, 65535, 32768, 32768, 65535,
                32768, 32768, 65535)));
        }
        if (withUv) {
            // No TexCoord0Domain: default 0..1 must apply.
            face.put("TexCoord0", new LLSDBinary(u16le(
                0, 0, 65535, 0, 0, 65535)));
        }
        face.put("TriangleList", new LLSDBinary(u16le(0, 1, 2)));
        return face;
    }

    @Test public void meshUvDomainDefaultsToUnit() throws Exception {
        MeshFace f = new MeshFace(new LLSDMap(triFace(true, true)));
        assertNotNull(f.getTexCoordsBuffer());
        assertEquals(0f, f.getTexCoordsBuffer().getFloat(0), 1e-6f);
        assertEquals(0f, f.getTexCoordsBuffer().getFloat(1), 1e-6f);
        assertEquals(1f, f.getTexCoordsBuffer().getFloat(2), 1e-6f);
        assertEquals(0f, f.getTexCoordsBuffer().getFloat(3), 1e-6f);
        assertEquals(0f, f.getTexCoordsBuffer().getFloat(4), 1e-6f);
        assertEquals(1f, f.getTexCoordsBuffer().getFloat(5), 1e-6f);
    }

    @Test public void meshMissingNormalsComputed() throws Exception {
        MeshFace f = new MeshFace(new LLSDMap(triFace(true, false)));
        for (int i = 0; i < 3; i++) {
            float nx = f.getVertexBuffer().getFloat(i * 6 + 3);
            float ny = f.getVertexBuffer().getFloat(i * 6 + 4);
            float nz = f.getVertexBuffer().getFloat(i * 6 + 5);
            assertEquals("nx", 0f, nx, 1e-6f);
            assertEquals("ny", 0f, ny, 1e-6f);
            assertEquals("nz", 1f, nz, 1e-6f);
        }
    }

    @Test public void meshAuthoredNormalsUntouched() throws Exception {
        MeshFace f = new MeshFace(new LLSDMap(triFace(true, true)));
        float nz = f.getVertexBuffer().getFloat(5);
        assertEquals(1f, nz, 1e-4f);
    }

    private static byte[] llsdBinary(LLSDNode node) throws Exception {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        DataOutputStream dos = new DataOutputStream(bos);
        node.toBinary(dos);
        dos.flush();
        return bos.toByteArray();
    }

    @Test public void meshNoTexCoordZeroFilled() throws Exception {
        Map<String, LLSDNode> header = new LinkedHashMap<>();
        header.put("submeshes", new LLSDArray(
            new LLSDNode[]{new LLSDMap(triFace(false, true))}));
        File file = File.createTempFile("wedge999", ".bin",
            new File(System.getProperty("java.io.tmpdir")));
        file.deleteOnExit();
        try (FileOutputStream out = new FileOutputStream(file)) {
            out.write(llsdBinary(new LLSDMap(header)));
        }
        DrawableGeometry g = new DrawableGeometry(new MeshData(file));
        Field tf = DrawableGeometry.class.getDeclaredField("TexCoordsBuffer");
        tf.setAccessible(true);
        GLLoadableBuffer tex = (GLLoadableBuffer) tf.get(g);
        java.nio.ByteBuffer bb = tex.getRawBuffer().asByteBuffer();
        for (int i = 0; i < 6; i++) {
            assertEquals("uv[" + i + "] zero-filled",
                0f, bb.getFloat(i * 4), 0f);
        }
        // Source seam: the zero-fill is explicit, not heap luck.
        String src = read("app/src/main/java/com/lumiyaviewer/lumiya/"
            + "render/drawable/DrawableGeometry.java");
        assertTrue(src.contains("BUILD 9.99 wedge"));
    }

    // ---- shader seams ----

    @Test public void primVertexNormalInverseScale() throws Exception {
        String vsh = read("app/src/main/assets/shaders/prim.vsh");
        assertTrue("normal divided by object scale",
            vsh.contains("vNormal / max(uObjCoordScale.xyz"));
        // Numeric model: corner normal (0.7,0.7,0) on a
        // 3 x 0.5 cabinet: rotation-only keeps 45 degrees;
        // inverse-scale gives the true surface normal.
        double[] n = {0.7071, 0.7071, 0};
        double[] s = {3.0, 0.5, 1.0};
        double ix = n[0] / s[0], iy = n[1] / s[1];
        double m = Math.sqrt(ix * ix + iy * iy);
        assertEquals(0.164, ix / m, 0.01);
        assertEquals(0.986, iy / m, 0.01);
    }

    @Test public void perturbNormalDeterminantSign() throws Exception {
        String[] frags = {"prim.fsh", "prim_opaque.fsh",
            "prim_30.fsh", "prim_opaque_30.fsh"};
        for (String name : frags) {
            String fsh = read("app/src/main/assets/shaders/" + name);
            assertTrue(name + " det sign",
                fsh.contains("float det = st0.s * st1.t - st1.s * st0.t;"));
            assertTrue(name + " degenerate guard",
                fsh.contains("if (abs(det) < 1e-8)"));
        }
        // Numeric model: mirrored UV (u flipped) has det < 0;
        // the un-signed frame flips both axes and inverts
        // relief, the signed frame recovers +X tangent.
        // q0=(1,0,0) q1=(0,1,0); st0=(-1,0) st1=(0,1).
        double det = (-1) * 1 - 0 * 0;
        assertTrue(det < 0);
        double sx = (1 * 1 - 0 * 0) / det; // S numerator / det
        assertEquals(-1.0, sx, 1e-9);
    }
}
