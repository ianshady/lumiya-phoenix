import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.lumiyaviewer.lumiya.render.drawable.DrawableGeometry;
import com.lumiyaviewer.lumiya.res.ResourceConsumer;
import com.lumiyaviewer.lumiya.res.ResourceManager;
import com.lumiyaviewer.lumiya.res.ResourceMemoryCache;
import com.lumiyaviewer.lumiya.res.ResourceRequest;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDArray;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDBinary;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDBoolean;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDMap;
import com.lumiyaviewer.lumiya.slproto.mesh.MeshData;
import com.lumiyaviewer.lumiya.slproto.mesh.MeshWeightsBuffer;
import com.lumiyaviewer.lumiya.utils.CreateFailureException;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/** BUILD 9.33 (clean): empty/NoGeometry submesh no longer
 * kills the whole prim; cache-miss stale-landing arm closed;
 * 9.32 LaraX diag removed, games touch + outline retained. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class Build933SeamsTest {

    static String read(String rel) throws Exception {
        return new String(Files.readAllBytes(Paths.get("../" + rel)));
    }

    // ---------- synthetic mesh assets ----------

    static byte[] llsdBinary(LLSDNode node) throws Exception {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        DataOutputStream dos = new DataOutputStream(bos);
        node.toBinary(dos);
        dos.flush();
        return bos.toByteArray();
    }

    static Map<String, LLSDNode> realFace(int verts, int... indices) {
        byte[] pos = new byte[verts * 6];
        for (int i = 0; i < verts; i++) {
            // u16 LE xyz, spread inside the default domain.
            int v = 1000 + i * 1000;
            pos[i * 6] = (byte) v;
            pos[i * 6 + 1] = (byte) (v >> 8);
            pos[i * 6 + 2] = (byte) v;
            pos[i * 6 + 3] = (byte) (v >> 8);
            pos[i * 6 + 4] = 0;
            pos[i * 6 + 5] = (byte) 0x80;
        }
        byte[] tri = new byte[indices.length * 2];
        for (int i = 0; i < indices.length; i++) {
            tri[i * 2] = (byte) indices[i];
            tri[i * 2 + 1] = (byte) (indices[i] >> 8);
        }
        Map<String, LLSDNode> face = new LinkedHashMap<>();
        face.put("Position", new LLSDBinary(pos));
        face.put("TriangleList", new LLSDBinary(tri));
        return face;
    }

    static Map<String, LLSDNode> noGeometry() {
        Map<String, LLSDNode> face = new LinkedHashMap<>();
        face.put("NoGeometry", new LLSDBoolean(true));
        return face;
    }

    @SafeVarargs
    static File writeMesh(Map<String, LLSDNode>... faces) throws Exception {
        LLSDNode[] arr = new LLSDNode[faces.length];
        for (int i = 0; i < faces.length; i++) {
            arr[i] = new LLSDMap(faces[i]);
        }
        Map<String, LLSDNode> header = new LinkedHashMap<>();
        header.put("submeshes", new LLSDArray(arr));
        File f = File.createTempFile("meshfixture933", ".bin",
                new File(System.getProperty("java.io.tmpdir")));
        f.deleteOnExit();
        try (FileOutputStream out = new FileOutputStream(f)) {
            out.write(llsdBinary(new LLSDMap(header)));
        }
        return f;
    }

    static int[] intField(Object o, String name) throws Exception {
        Field f = o.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return (int[]) f.get(o);
    }

    @Test public void emptyMiddleFaceDrawsNeighbours() throws Exception {
        MeshData md = new MeshData(writeMesh(
                realFace(3, 0, 1, 2),
                noGeometry(),
                realFace(4, 0, 1, 2, 0, 2, 3)));
        DrawableGeometry g = new DrawableGeometry(md);
        assertEquals(3, g.getFaceCount());
        assertEquals(7, g.getVertexCount());
        int[] idx = intField(g, "FaceIndexStartsCounts");
        // face 0: id 0, index start 0, 3 indices; verts 0..3
        assertEquals(0, g.getFaceID(0));
        assertEquals(0, idx[1]);
        assertEquals(3, idx[2]);
        assertEquals(0, g.getFaceFirstVertex(0));
        assertEquals(3, g.getFaceVertexCount(0));
        // face 1 (NoGeometry): id 1, 0 indices / 0 verts,
        // starts pinned at the running totals.
        assertEquals(1, g.getFaceID(1));
        assertEquals(3, idx[4]);
        assertEquals(0, idx[5]);
        assertEquals(3, g.getFaceFirstVertex(1));
        assertEquals(0, g.getFaceVertexCount(1));
        // face 2: id 2, index start 3, 6 indices; verts 3..7
        assertEquals(2, g.getFaceID(2));
        assertEquals(3, idx[7]);
        assertEquals(6, idx[8]);
        assertEquals(3, g.getFaceFirstVertex(2));
        assertEquals(4, g.getFaceVertexCount(2));
    }

    @Test public void partialEmptyFaceRecordedEmpty() throws Exception {
        // Vertices but zero indices: recorded 0/0, excluded
        // from totals, neighbours unshifted.
        MeshData md = new MeshData(writeMesh(
                realFace(3, 0, 1, 2),
                realFace(5),
                realFace(3, 0, 1, 2)));
        DrawableGeometry g = new DrawableGeometry(md);
        assertEquals(3, g.getFaceCount());
        assertEquals(6, g.getVertexCount());
        assertEquals(0, g.getFaceVertexCount(1));
        assertEquals(3, g.getFaceFirstVertex(2));
        int[] idx = intField(g, "FaceIndexStartsCounts");
        assertEquals(0, idx[5]);
        assertEquals(3, idx[7]);
        assertEquals(3, idx[8]);
    }

    @Test public void totalEmptyMeshStillThrows() throws Exception {
        try {
            new DrawableGeometry(new MeshData(writeMesh(noGeometry())));
            fail("single NoGeometry face must throw");
        } catch (CreateFailureException expected) {
        }
        try {
            new DrawableGeometry(new MeshData(writeMesh(
                    noGeometry(), noGeometry())));
            fail("all-empty mesh must throw");
        } catch (CreateFailureException expected) {
        }
    }

    @Test public void emptyFaceInfluencePrepTolerated() throws Exception {
        // Rigged path: makeInfluenceBuffers reaches every face;
        // a NoGeometry face has no weight buffer and must be a
        // no-op, not an NPE (MeshFace.UpdateRigged already is).
        MeshData md = new MeshData(writeMesh(
                realFace(3, 0, 1, 2), noGeometry()));
        md.getFace(1).PrepareInfluenceBuffer$app_debug(
                new MeshWeightsBuffer(3), 3);
        md.getFace(1).UpdateRigged(null, 0, new float[16], new float[16]);
    }

    // ---------- stale-landing cache-miss arm ----------

    static class ManualRequest extends ResourceRequest<String, String> {
        ManualRequest(String p, ResourceManager<String, String> m) {
            super(p, m);
        }
        @Override public void execute() {
        }
    }

    static class ManualCache extends ResourceMemoryCache<String, String> {
        final Map<String, ManualRequest> requests = new LinkedHashMap<>();
        int createCount;
        @Override protected ResourceRequest<String, String> CreateNewRequest(
                String params, ResourceManager<String, String> manager) {
            createCount++;
            ManualRequest r = new ManualRequest(params, manager);
            requests.put(params, r);
            return r;
        }
    }

    @Test public void cacheMissRerequestDetachesStale() {
        ManualCache cache = new ManualCache();
        List<Object> received = new ArrayList<>();
        ResourceConsumer consumer = (obj, intermediate) -> received.add(obj);
        cache.RequestResource("alpha0", consumer);
        // New params, cache miss: consumer must detach from
        // the still-pending alpha0 request.
        cache.RequestResource("alpha1", consumer);
        // Stale request completing first must neither land
        // nor (via consumerMap invalidation) detach the
        // consumer from the live alpha1 request.
        cache.requests.get("alpha0").completeRequest("alpha0-result");
        assertEquals(0, received.size());
        cache.requests.get("alpha1").completeRequest("alpha1-result");
        assertEquals(1, received.size());
        assertEquals("alpha1-result", received.get(0));
        // Equal-params re-request joins the in-flight
        // request instead of restarting it.
        ManualCache cache2 = new ManualCache();
        List<Object> received2 = new ArrayList<>();
        ResourceConsumer consumer2 = (obj, i) -> received2.add(obj);
        cache2.RequestResource("same", consumer2);
        cache2.RequestResource("same", consumer2);
        assertEquals(1, cache2.createCount);
        cache2.requests.get("same").completeRequest("same-result");
        assertEquals(1, received2.size());
    }

    // ---------- source pins ----------

    @Test public void diagRemovedTouchOutlineRetained() throws Exception {
        String base = "app/src/main/java/com/lumiyaviewer/lumiya/";
        assertFalse("DiagLog.java removed",
                Files.exists(Paths.get("../" + base + "DiagLog.java")));
        String info = read(base + "slproto/objects/SLObjectInfo.java");
        assertFalse(info.contains("LARAX"));
        assertFalse(info.contains("lastDiagSignature"));
        assertFalse(info.contains("DiagLog"));
        String geom = read(base + "render/drawable/DrawableGeometry.java");
        assertFalse(geom.contains("CreateFailureException(\"Empty mesh\")"));
        // Games touch + selection outline retained from 9.32.
        String activity = read(base + "ui/render/WorldViewActivity.java");
        assertTrue(activity.contains("TouchSurface.tapShouldTouch"));
        assertTrue(Files.exists(Paths.get(
                "../" + base + "render/picking/TouchSurface.java")));
        assertTrue(Files.exists(Paths.get(
                "../" + base + "render/drawable/SelectionOutline.java")));
        String shader = read("app/src/main/assets/shaders/prim.fsh");
        assertTrue(shader.contains("uMatMode == 3"));
    }
}
