import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.lumiyaviewer.lumiya.render.avatar.AvatarTextures;
import com.lumiyaviewer.lumiya.render.drawable.DrawablePrim;
import com.lumiyaviewer.lumiya.render.tex.DrawableTextureParams;
import com.lumiyaviewer.lumiya.render.tex.TextureClass;
import com.lumiyaviewer.lumiya.slproto.avatar.AvatarTextureFaceIndex;
import com.lumiyaviewer.lumiya.slproto.avatar.BakedTextureIndex;
import com.lumiyaviewer.lumiya.slproto.baker.BakeLayers;
import com.lumiyaviewer.lumiya.slproto.prims.AvatarBakes;
import com.lumiyaviewer.lumiya.slproto.textures.MutableSLTextureEntryFace;
import com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntry;
import com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntryFace;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.UUID;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/**
 * BUILD 9.18 rig proof: EvoX BoM aux bake widening.
 *
 * EvoX skin rides the AUX1 bake channel (appearance face 42).
 * Phoenix capped every stage at 32 faces -- SLTextureEntry
 * storage/mask/GetFace, AvatarTextures.ApplyTextures ordinal
 * gate, BakedTextureIndex/baker production -- so aux bake
 * UUIDs were dropped at parse, substitution was withheld, and
 * the raw IMG_USE_BAKED_AUX1 placeholder was sampled as a prim
 * texture (log _18: tex=9742065b... texClass=Prim). Big bodies
 * use head/upper/lower (faces 8-10) and loaded fine. 9.18
 * widens to Linden's 45 indices, mirroring the Redux widening;
 * prim TE equals/hash and outgoing pack bytes for faces <32
 * are pinned unchanged.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class Build918SeamsTest {

    static final UUID IMG_USE_BAKED_AUX1 =
            UUID.fromString("9742065b-19b5-297c-858a-29711d539043");
    static final UUID AVATAR =
            UUID.fromString("99999999-9999-9999-9999-999999999999");

    static UUID id(int n) {
        return UUID.fromString(String.format(
                "%08d-0000-0000-0000-000000000000", n));
    }

    static SLTextureEntryFace face(UUID tex) {
        MutableSLTextureEntryFace m = new MutableSLTextureEntryFace(-1);
        m.setTextureID(tex);
        m.setRGBA(0xFFFFFFFF);
        m.setRepeatU(1.0f);
        m.setRepeatV(1.0f);
        m.setOffsetU(0.0f);
        m.setOffsetV(0.0f);
        return SLTextureEntryFace.create(m);
    }

    static SLTextureEntry parse(byte[] bytes) {
        ByteBuffer buf = ByteBuffer.wrap(bytes);
        buf.order(ByteOrder.LITTLE_ENDIAN);
        return SLTextureEntry.create(buf, 0);
    }

    // Synthetic AvatarAppearance TE: head bake (8) plus the
    // BoM-only slots 40-44, packed to wire form and re-parsed.
    static SLTextureEntry appearanceEntry() {
        SLTextureEntryFace[] faces = new SLTextureEntryFace[45];
        faces[AvatarTextureFaceIndex.TEX_HEAD_BAKED.ordinal()] = face(id(8));
        faces[40] = face(id(40));
        faces[41] = face(id(41));
        faces[42] = face(id(42));
        faces[43] = face(id(43));
        faces[44] = face(id(44));
        SLTextureEntry source = SLTextureEntry.create(face(id(1)), faces);
        return parse(source.packByteArray());
    }

    @Test
    public void appearanceFaces40To44SurviveParseAndApply() {
        SLTextureEntry entry = appearanceEntry();
        assertEquals(45, SLTextureEntry.MAX_FACES);
        assertTrue((entry.getFaceMask() & (1L << 42)) != 0);
        assertNotNull(entry.GetFace(44));
        assertEquals(id(42), entry.GetFace(42).getTextureID(
                entry.getDefaultTexture()));
        assertNull(entry.GetFace(45));

        AvatarTextures textures = new AvatarTextures();
        assertTrue(textures.ApplyTextures(entry, false));
        AvatarBakes bakes = textures.getBakes(AVATAR);
        assertEquals(id(8), bakes.getBake(
                AvatarTextureFaceIndex.TEX_HEAD_BAKED));
        assertEquals(id(40), bakes.getBake(
                AvatarTextureFaceIndex.TEX_LEFT_ARM_BAKED));
        assertEquals(id(41), bakes.getBake(
                AvatarTextureFaceIndex.TEX_LEFT_LEG_BAKED));
        assertEquals(id(42), bakes.getBake(
                AvatarTextureFaceIndex.TEX_AUX1_BAKED));
        assertEquals(id(43), bakes.getBake(
                AvatarTextureFaceIndex.TEX_AUX2_BAKED));
        assertEquals(id(44), bakes.getBake(
                AvatarTextureFaceIndex.TEX_AUX3_BAKED));
    }

    @Test
    public void evoxPlaceholderSubstitutesToBaked() {
        AvatarTextures textures = new AvatarTextures();
        textures.ApplyTextures(appearanceEntry(), false);
        AvatarBakes bakes = textures.getBakes(AVATAR);

        DrawableTextureParams params =
                DrawablePrim.faceTextureParams(IMG_USE_BAKED_AUX1, bakes);
        assertEquals(id(42), params.getUuid());
        assertEquals(TextureClass.Baked, params.getTextureClass());

        // Control: no bakes -> placeholder sampled as Prim,
        // the pre-9.18 log _18 behaviour.
        DrawableTextureParams withheld =
                DrawablePrim.faceTextureParams(IMG_USE_BAKED_AUX1, null);
        assertEquals(IMG_USE_BAKED_AUX1, withheld.getUuid());
        assertEquals(TextureClass.Prim, withheld.getTextureClass());
    }

    @Test
    public void primTeEqualsHashUnchanged() {
        SLTextureEntryFace[] faces = new SLTextureEntryFace[8];
        faces[2] = face(id(22));
        faces[7] = face(id(77));
        SLTextureEntry a = parse(SLTextureEntry.create(
                face(id(1)), faces).packByteArray());
        SLTextureEntry b = parse(a.packByteArray());
        assertEquals(a, b);
        assertEquals(a.getHashValue(), b.getHashValue());
        assertEquals((1L << 2) | (1L << 7), a.getFaceMask());

        // Old int-mask hash formula, replicated: the widened
        // fold (int)(mask ^ mask>>>32) must reproduce it for
        // faces <32, including the dense-32 withGLTFMaterials
        // shape (mask bits 0-31, old int -1).
        SLTextureEntryFace[] dense = new SLTextureEntryFace[32];
        for (int i = 0; i < 32; i++) {
            dense[i] = face(id(100 + i));
        }
        SLTextureEntry denseEntry =
                SLTextureEntry.create(face(id(1)), dense);
        assertEquals(0xFFFFFFFFL, denseEntry.getFaceMask());
        int expected = 32 + (-1) + denseEntry.getDefaultTexture().hashCode();
        for (int i = 0; i < 32; i++) {
            expected += denseEntry.GetFace(i).hashCode();
        }
        assertEquals(expected, denseEntry.getHashValue());
    }

    @Test
    public void outgoingBytesUnchangedBelow32() {
        // Prim TE, faces <32: pack -> parse -> pack is a fixed
        // point, and the face-30 bitfield group keeps its old
        // Linden encoding (1<<30 = five 7-bit groups).
        SLTextureEntryFace[] faces = new SLTextureEntryFace[31];
        faces[30] = face(id(30));
        SLTextureEntry source = SLTextureEntry.create(face(id(1)), faces);
        byte[] packed = source.packByteArray();
        assertArrayEquals(packed, parse(packed).packByteArray());
        // Default UUID (16) then bitfield for face 30:
        // 0x40000000 in 7-bit groups MSB-first with
        // continuation bits: 84 80 80 80 00.
        assertEquals((byte) 0x84, packed[16]);
        assertEquals((byte) 0x80, packed[17]);
        assertEquals((byte) 0x80, packed[18]);
        assertEquals((byte) 0x80, packed[19]);
        assertEquals((byte) 0x00, packed[20]);

        // Faces 32-44 newly encodable and round-trip.
        SLTextureEntry entry = appearanceEntry();
        assertArrayEquals(entry.packByteArray(),
                parse(entry.packByteArray()).packByteArray());
    }

    @Test
    public void bakerCoversAllElevenBakes() throws Exception {
        assertEquals(11, BakedTextureIndex.values().length);
        assertEquals(42, BakedTextureIndex.BAKED_AUX1
                .getFaceIndex().ordinal());
        for (BakedTextureIndex index : BakedTextureIndex.values()) {
            assertNotNull("layerSet " + index,
                    BakeLayers.layerSets.get(index));
        }
        String bakeProcess = source(
                "app/src/main/java/com/lumiyaviewer/lumiya/"
                + "slproto/baker/BakeProcess.java");
        assertTrue(bakeProcess.contains("new SLTextureEntryFace[45]"));
        assertTrue(bakeProcess.contains("shouldBake(bakedTextureIndex"));
        String avatarTextures = source(
                "app/src/main/java/com/lumiyaviewer/lumiya/"
                + "render/avatar/AvatarTextures.java");
        assertTrue(avatarTextures.contains("(1L << ordinal)"));
        assertTrue(!avatarTextures.contains("ordinal < 32"));
    }

    private static String source(String rel) throws Exception {
        return new String(Files.readAllBytes(Paths.get(
                System.getProperty("user.dir"), "..", rel)),
                StandardCharsets.UTF_8);
    }
}
