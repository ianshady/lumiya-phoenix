import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.lumiyaviewer.lumiya.slproto.messages.ObjectUpdate;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectInfo;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectPrimInfo;
import com.lumiyaviewer.lumiya.slproto.prims.PrimVolumeParams;
import com.lumiyaviewer.lumiya.slproto.textures.MutableSLTextureEntryFace;
import com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntry;
import com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntryFace;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Map;
import java.util.UUID;

/**
 * BUILD 49 -- OBJSIZE extension rig check.
 *
 * Build 48's club log could not prove the giant static shells'
 * absolute position (their logged pos= is a shared group origin)
 * nor their prim profile (build48-static-blockers.md S2/S5).
 * Build 49 extends the WORLD-object OBJSIZE lines (only; worn
 * lines unchanged) with abs= (the production getAbsolutePosition()
 * parent-chain sum), prof=/path= (the raw profile/path curve
 * bytes), sculpt=/mid=/mesh= from the parsed volume params, with
 * the shape joining the dedupe state; both call sites pass the
 * freshly parsed PrimVolumeParams in.
 *
 * This suite parses a two-prim world linkset from wire bytes
 * (square profile + line path = a box), positions root and child,
 * and drives the production probe method reflectively (it returns
 * the emitted line; the MediaStore sink itself is the verbatim
 * build-43 body, a no-op under Robolectric by design):
 *  - the child world line carries abs= equal to the parent-chain
 *    sum (root pos + child pos), NOT the child's parsed coord
 *    alone;
 *  - the line carries the parsed shape: prof=1 (square),
 *    path=16 (line), sculpt=0;
 *  - BIG=1 still flags the 57 m child;
 *  - an identical repeat is deduped (null);
 *  - a worn line (attachmentID != 0) is byte-shaped like builds
 *    47/48: att= present, no abs=/prof= fields at all.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, manifest = Config.NONE)
public class ObjsizeProbeTest {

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

    static ObjectUpdate.ObjectData fullUpdate(UUID uuid, int localID, int parentID,
                                              float scale, int profileCurve, int pathCurve) {
        ObjectUpdate.ObjectData d = new ObjectUpdate.ObjectData();
        d.ID = localID;
        d.FullID = uuid;
        d.ParentID = parentID;
        d.UpdateFlags = 0;
        d.State = 0;
        d.Scale = new LLVector3(scale, scale, scale);
        d.Text = new byte[0];
        d.TextColor = new byte[4];
        d.NameValue = new byte[0];
        d.ExtraParams = extraParamsBlob(0);
        d.ObjectData = new byte[60];
        d.TextureEntry = textureEntry().packByteArray();
        d.ProfileCurve = profileCurve;
        d.PathCurve = pathCurve;
        return d;
    }

    @SuppressWarnings("unchecked")
    static void clearDedupe() throws Exception {
        Field f = SLObjectInfo.class.getDeclaredField("diagSizeLog");
        f.setAccessible(true);
        ((Map<Integer, String>) f.get(null)).clear();
    }

    static String diagLine(SLObjectInfo obj, LLVector3 scale) throws Exception {
        Method m = SLObjectInfo.class.getDeclaredMethod(
                "diagObjectSize$app_debug", LLVector3.class, PrimVolumeParams.class);
        m.setAccessible(true);
        return (String) m.invoke(obj, scale, null);
    }

    @Test
    public void worldLineCarriesAbsolutePositionAndProfile() throws Exception {
        SLObjectPrimInfo root = new SLObjectPrimInfo();
        root.ApplyObjectUpdate(fullUpdate(UUID.randomUUID(), 9501, 0, 60.0f, 1, 16));
        SLObjectPrimInfo child = new SLObjectPrimInfo();
        child.ApplyObjectUpdate(fullUpdate(UUID.randomUUID(), 9502, 9501, 57.0f, 1, 16));
        root.addChild(child);

        // Parsed positions: root in the sky over the club, child
        // offset from it -- the shells' configuration (a shared
        // group origin in pos=, real placement only via the chain).
        root.getObjectCoords().set(0, new LLVector3(100.0f, 50.0f, 1000.0f));
        child.getObjectCoords().set(0, new LLVector3(5.0f, 5.0f, 5.0f));

        clearDedupe();
        String line = diagLine(child, new LLVector3(57.0f, 57.0f, 57.0f));
        assertNotNull("OBJSIZE emits for the world child", line);
        assertTrue("line is an OBJSIZE line: " + line, line.startsWith("OBJSIZE "));
        assertTrue("abs= is the parent-chain sum, not the parsed coord: " + line,
                line.contains(" abs=105.0,55.0,1005.0"));
        assertTrue("prof= carries the parsed square profile: " + line,
                line.contains(" prof=1"));
        assertTrue("path= carries the parsed line path: " + line,
                line.contains(" path=16"));
        assertTrue("sculpt= carries the parsed sculpt type: " + line,
                line.contains(" sculpt=0"));
        assertTrue("BIG still flags the 57 m child: " + line, line.contains(" BIG=1"));
        assertTrue("world line has no att= marker: " + line, !line.contains(" att="));

        // Root: abs= is its own position (exact for roots).
        String rootLine = diagLine(root, new LLVector3(60.0f, 60.0f, 60.0f));
        assertNotNull("OBJSIZE emits for the world root", rootLine);
        assertTrue("root abs= is its own position: " + rootLine,
                rootLine.contains(" abs=100.0,50.0,1000.0"));

        // Dedupe: an identical repeat evaluation is suppressed.
        assertNull("identical repeat is deduped",
                diagLine(child, new LLVector3(57.0f, 57.0f, 57.0f)));

        // Worn line: byte-shaped like builds 47/48 -- att= marker,
        // none of the build-49 fields.
        child.setAttachmentID(10);
        String worn = diagLine(child, new LLVector3(57.0f, 57.0f, 57.0f));
        assertNotNull("OBJSIZE emits for the worn child", worn);
        assertTrue("worn line keeps the att= marker: " + worn, worn.contains(" att=10"));
        assertTrue("worn line has no abs= field: " + worn, !worn.contains(" abs="));
        assertTrue("worn line has no prof= field: " + worn, !worn.contains(" prof="));
        assertTrue("worn line has no sculpt= field: " + worn, !worn.contains(" sculpt="));

        System.out.println("BUILD49 OBJSIZE world: " + line);
        System.out.println("BUILD49 OBJSIZE worn:  " + worn);
    }
}
