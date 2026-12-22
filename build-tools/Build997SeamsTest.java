import static org.junit.Assert.*;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import java.nio.*;
import java.nio.file.*;
import com.lumiyaviewer.lumiya.slproto.messages.ObjectUpdateCompressed;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectPrimInfo;

/* BUILD 9.97: floating placed-mesh seams. Rig only;
 * device verdict pending, nothing confirmed. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, manifest = Config.NONE)
public class Build997SeamsTest {
    private static String src(String p) throws Exception {
        return new String(Files.readAllBytes(Paths.get(
            "../app/src/main/java/com/lumiyaviewer/lumiya/" + p)), "UTF-8");
    }
    private static void pin(String p, String needle) throws Exception {
        assertTrue(p + " missing: " + needle, src(p).contains(needle));
    }

    /* Compressed fixture: scale/pos/rot, flags, owner,
     * optional parent, extra-param count 0, packed path(16)+
     * profile(7), TE length 0. Layout per Firestorm
     * OUT_FULL_COMPRESSED. */
    private static ObjectUpdateCompressed.ObjectData compressed(
            int flags, int parentID) {
        ByteBuffer b = ByteBuffer.allocate(256);
        b.order(ByteOrder.BIG_ENDIAN);
        b.putLong(0x1122334455667788L); b.putLong(0x99aabbccddeeff00L);
        b.order(ByteOrder.LITTLE_ENDIAN);
        b.putInt(4242);              // localID
        b.put((byte) 9);             // PCode prim
        b.put((byte) 0);             // state
        b.putInt(0); b.put((byte) 0); b.put((byte) 0); // crc/material/click
        b.putFloat(1f); b.putFloat(1f); b.putFloat(1f);   // scale
        b.putFloat(100f); b.putFloat(120f); b.putFloat(30f); // pos
        b.putFloat(0f); b.putFloat(0f); b.putFloat(0f);   // rot vec3
        b.putInt(flags);
        b.order(ByteOrder.BIG_ENDIAN);
        b.putLong(1L); b.putLong(2L); // owner
        b.order(ByteOrder.LITTLE_ENDIAN);
        if ((flags & 32) != 0) b.putInt(parentID);
        b.put((byte) 0);             // extra params count
        for (int i = 0; i < 16 + 7; i++) b.put((byte) 0); // path+profile
        b.putInt(0);                 // TE length
        byte[] data = new byte[b.position()];
        b.flip(); b.get(data);
        ObjectUpdateCompressed.ObjectData d =
            new ObjectUpdateCompressed.ObjectData();
        d.Data = data; d.UpdateFlags = 0;
        return d;
    }

    @Test public void compressedChildThenRootClearsParent() throws Exception {
        SLObjectPrimInfo obj = new SLObjectPrimInfo();
        obj.ApplyObjectUpdate(compressed(32, 777));
        assertEquals(777, obj.getParentID());
        // Child becomes root: flag 0x20 absent. Firestorm
        // defaults parent_id=0; retaining 777 composed the
        // region-absolute position under the old parent.
        obj.ApplyObjectUpdate(compressed(0, 0));
        assertEquals(0, obj.getParentID());
    }

    @Test public void orphanHasNoWorldMatrix() {
        SLObjectPrimInfo orphan = new SLObjectPrimInfo();
        orphan.setParentID(999);
        orphan.updateWorldMatrix(false);
        assertNull("orphan must not draw at local-as-world",
            orphan.getWorldMatrix());
        // Root (parentID 0) is unaffected by the orphan gate:
        // matrix may still be null pre-rotation, but the gate
        // itself is keyed on parentID, pinned in source below.
    }

    /* BUILD 9.103: dev tools RESTORED again at
     * Nessa's direction (removed clean 9.102) with
     * scan defects fixed. Presence pins replace the
     * 9.102 absence ones. */
    @Test public void devToolsRestored() throws Exception {
        assertNotNull(Class.forName(
            "com.lumiyaviewer.lumiya.ui.render.DevScan"));
        String wva = src("ui/render/WorldViewActivity.java");
        assertTrue(wva.contains("setupDevScanButton"));
        assertTrue(wva.contains("devScanSessionContext"));
        assertTrue(wva.contains("build: 9.103"));
    }

    @Test public void drawDistanceClamp() {
        assertEquals(10, com.lumiyaviewer.lumiya.ui.render
            .RenderSettings.clampDrawDistance(0));
        assertEquals(10, com.lumiyaviewer.lumiya.ui.render
            .RenderSettings.clampDrawDistance(-5));
        assertEquals(128, com.lumiyaviewer.lumiya.ui.render
            .RenderSettings.clampDrawDistance(128));
        assertEquals(512, com.lumiyaviewer.lumiya.ui.render
            .RenderSettings.clampDrawDistance(9999));
    }

    @Test public void worldStopsPins() throws Exception {
        pin("render/WorldViewRenderer.java",
            "fresh index must receive a viewport");
        pin("render/spatial/SpatialObjectIndex.java",
            "no viewport yet");
        pin("render/spatial/SpatialTreeNode.java",
            "entry in unbinned node");
    }

    @Test public void handlerGuardsAndLockPinned() throws Exception {
        pin("slproto/SLAgentCircuit.java",
            "BUILD 9.97: per-object guard + parcel lock");
        pin("slproto/SLAgentCircuit.java",
            "BUILD 9.97: parcel lock vs initSpatialIndex walk");
        pin("slproto/objects/SLObjectInfo.java",
            "BUILD 9.97: orphan (parentID set");
        pin("slproto/objects/SLObjectInfo.java",
            "this.parentID = 0;");
    }
}
