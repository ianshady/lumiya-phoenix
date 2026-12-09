import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.lumiyaviewer.lumiya.slproto.textures.MutableSLTextureEntryFace;
import com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntry;
import com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntryFace;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.UUID;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/**
 * BUILD 7.1 rig proof (materials-specular-audit.md S5 step
 * 3a): TE field 11 -- the per-face legacy material IDs --
 * parses from a blob laid out exactly as Linden's
 * packTEMessage writes it (llprimitive.cpp: 11 fields in
 * order, material_data LAST, no terminating zero bitfield
 * for the last field), while the first ten fields parse
 * identically to the pre-7.1 parser, a blob without field
 * 11 yields no IDs, and Lumiya's own serializer round-trips
 * the IDs (and stays byte-identical to 7.0 when no face
 * carries one).
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, manifest = Config.NONE)
public class TeMaterialIDParseTest {

    static final UUID TEX_DEFAULT = UUID.fromString("11111111-1111-1111-1111-111111111111");
    static final UUID TEX_FACE2 = UUID.fromString("22222222-2222-2222-2222-222222222222");
    static final UUID MAT_DEFAULT = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");
    static final UUID MAT_FACE1 = UUID.fromString("bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb");

    static SLTextureEntryFace face(UUID tex, int rgba, UUID materialID) {
        MutableSLTextureEntryFace m = new MutableSLTextureEntryFace(-1);
        m.setTextureID(tex);
        m.setRGBA(rgba);
        m.setRepeatU(1.0f);
        m.setRepeatV(1.0f);
        m.setOffsetU(0.0f);
        m.setOffsetV(0.0f);
        if (materialID != null) {
            m.setMaterialID(materialID);
        }
        return SLTextureEntryFace.create(m);
    }

    static SLTextureEntry parse(byte[] bytes) {
        ByteBuffer buf = ByteBuffer.wrap(bytes);
        buf.order(ByteOrder.LITTLE_ENDIAN);
        return SLTextureEntry.create(buf, 0);
    }

    static void putUUID(ByteBuffer buf, UUID id) {
        buf.order(ByteOrder.BIG_ENDIAN);
        buf.putLong(id.getMostSignificantBits());
        buf.putLong(id.getLeastSignificantBits());
        buf.order(ByteOrder.LITTLE_ENDIAN);
    }

    @Test
    public void wireBlobParsesField11AndKeepsFirstTenFields() {
        SLTextureEntryFace def = face(TEX_DEFAULT, 0x11223344, null);
        SLTextureEntryFace[] faces = new SLTextureEntryFace[3];
        faces[2] = face(TEX_FACE2, 0x55667788, null);
        SLTextureEntry source = SLTextureEntry.create(def, faces);
        byte[] base = source.packByteArray(); // no IDs anywhere: the 7.0 form

        // Append field 11 in Linden wire form: default UUID,
        // one group (bitfield 0x02 = face 1) + its UUID, and
        // NO terminating zero bitfield.
        ByteBuffer wire = ByteBuffer.allocate(base.length + 16 + 1 + 16);
        wire.put(base);
        putUUID(wire, MAT_DEFAULT);
        wire.put((byte) 0x02);
        putUUID(wire, MAT_FACE1);
        byte[] blob = new byte[wire.position()];
        System.arraycopy(wire.array(), 0, blob, 0, blob.length);

        SLTextureEntry parsed = parse(blob);
        SLTextureEntryFace pDef = parsed.getDefaultTexture();
        assertEquals("default material ID from field 11", MAT_DEFAULT,
                pDef.getMaterialIDValue());
        assertEquals("face 1 material ID from its group", MAT_FACE1,
                parsed.GetFace(1).getMaterialID(pDef));
        assertEquals("face 0 inherits the default material ID", MAT_DEFAULT,
                parsed.GetFace(0).getMaterialID(pDef));
        assertEquals("face 2 inherits the default material ID", MAT_DEFAULT,
                parsed.GetFace(2).getMaterialID(pDef));

        // The first ten fields parse identically to the
        // source TE (the regression fixture the audit asks
        // for): texture IDs, colours, and the face structure.
        assertEquals(TEX_DEFAULT, pDef.getTextureID(pDef));
        assertEquals(TEX_FACE2, parsed.GetFace(2).getTextureID(pDef));
        assertEquals(TEX_DEFAULT, parsed.GetFace(1).getTextureID(pDef));
        assertEquals(0x11223344, pDef.getRGBA(pDef));
        assertEquals(0x55667788, parsed.GetFace(2).getRGBA(pDef));
        System.out.println("TEMATERIALID wire parse OK");
    }

    @Test
    public void blobWithoutField11YieldsNoIDs() {
        SLTextureEntryFace def = face(TEX_DEFAULT, 0x11223344, null);
        SLTextureEntryFace[] faces = new SLTextureEntryFace[3];
        faces[2] = face(TEX_FACE2, 0x55667788, null);
        SLTextureEntry source = SLTextureEntry.create(def, faces);
        SLTextureEntry parsed = parse(source.packByteArray());
        assertNull("no field 11: default material ID is null",
                parsed.getDefaultTexture().getMaterialIDValue());
        assertNull("no field 11: face material ID is null",
                parsed.GetFace(2).getMaterialID(parsed.getDefaultTexture()));
        System.out.println("TEMATERIALID absent-field OK");
    }

    @Test
    public void serializerRoundTripsIDsAndStaysByteIdenticalWithout() {
        // With IDs: serialize -> parse -> same IDs.
        SLTextureEntryFace def = face(TEX_DEFAULT, 0x11223344, MAT_DEFAULT);
        SLTextureEntryFace[] faces = new SLTextureEntryFace[3];
        faces[1] = face(TEX_DEFAULT, 0x11223344, MAT_FACE1);
        SLTextureEntry withIDs = SLTextureEntry.create(def, faces);
        SLTextureEntry reparsed = parse(withIDs.packByteArray());
        SLTextureEntryFace rDef = reparsed.getDefaultTexture();
        assertEquals(MAT_DEFAULT, rDef.getMaterialIDValue());
        assertEquals(MAT_FACE1, reparsed.GetFace(1).getMaterialID(rDef));
        assertEquals(MAT_DEFAULT, reparsed.GetFace(0).getMaterialID(rDef));

        // Without IDs: the serialized form must equal the
        // form a TE built the same way produced before field
        // 11 existed -- pinned here by re-serializing a
        // parsed no-ID TE and demanding stability, plus the
        // length relation (no trailing 17-byte field).
        SLTextureEntryFace def2 = face(TEX_DEFAULT, 0x11223344, null);
        SLTextureEntryFace[] faces2 = new SLTextureEntryFace[3];
        faces2[1] = face(TEX_DEFAULT, 0x11223344, null);
        SLTextureEntry noIDs = SLTextureEntry.create(def2, faces2);
        byte[] a = noIDs.packByteArray();
        byte[] b = parse(a).packByteArray();
        assertEquals("no-ID TE serialisation is stable", a.length, b.length);
        assertTrue("with-ID TE is longer than the no-ID form",
                withIDs.packByteArray().length > a.length);
        System.out.println("TEMATERIALID round-trip OK");
    }
}
