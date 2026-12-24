import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import com.lumiyaviewer.lumiya.GlobalOptions;
import com.lumiyaviewer.lumiya.render.BasicSky;
import com.lumiyaviewer.lumiya.render.RenderContext;
import com.lumiyaviewer.lumiya.slproto.messages.ObjectUpdateCompressed;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectPrimInfo;
import com.lumiyaviewer.lumiya.slproto.prims.PartSysData;
import com.lumiyaviewer.lumiya.slproto.textures.MutableSLTextureEntryFace;
import com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntry;
import com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntryFace;
import com.lumiyaviewer.lumiya.slproto.windlight.WindlightPreset;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.UUID;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/**
 * BUILD 9.20 rig proof: compressed-update particle delivery
 * plus basic (ES1) sky/particles.
 *
 * Particles: the compressed path skipped the legacy 86-byte
 * particle block unread and ignored the new-format block
 * after the TE, so emitters in the steady-state compressed
 * stream never created a source. Basic rendering also
 * returned before drawing particles and had no sky dome at
 * all (clear colour only).
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class Build920SeamsTest {

    static final UUID OBJECT_ID =
            UUID.fromString("92092092-0920-9209-2092-092092092092");
    static final UUID IMAGE_ID =
            UUID.fromString("11111111-2222-3333-4444-555555555555");

    static byte[] textureEntryBytes() {
        MutableSLTextureEntryFace m = new MutableSLTextureEntryFace(-1);
        m.setTextureID(IMAGE_ID);
        m.setRGBA(0xFFFFFFFF);
        m.setRepeatU(1.0f);
        m.setRepeatV(1.0f);
        SLTextureEntryFace face = SLTextureEntryFace.create(m);
        return SLTextureEntry.create(face, new SLTextureEntryFace[0])
                .packByteArray();
    }

    static void putSystem(ByteBuffer b, int crc) {
        b.putInt(crc);
        b.putInt(1); // flags: object-relative
        b.put((byte) PartSysData.PATTERN_EXPLODE);
        b.putShort((short) 2560); // maxAge 10s, fixed 8.8
        b.putShort((short) 0); // startAge
        b.put((byte) 0); // inner angle
        b.put((byte) 32); // outer angle 1.0, fixed 3.5
        b.putShort((short) 26); // burst rate ~0.1s
        b.putShort((short) 0); // burst radius
        b.putShort((short) 256); // speed min 1.0
        b.putShort((short) 512); // speed max 2.0
        b.put((byte) 4); // burst part count
        for (int i = 0; i < 6; i++) {
            b.putShort((short) 0x8000); // fixed 8.7 signed zero
        }
        b.order(ByteOrder.BIG_ENDIAN);
        b.putLong(IMAGE_ID.getMostSignificantBits());
        b.putLong(IMAGE_ID.getLeastSignificantBits());
        b.putLong(0L);
        b.putLong(0L);
        b.order(ByteOrder.LITTLE_ENDIAN);
    }

    static void putPart(ByteBuffer b) {
        b.putInt(0); // part flags
        b.putShort((short) 512); // maxAge 2s
        b.put(new byte[]{(byte) 255, (byte) 128, 0, (byte) 255});
        b.put(new byte[]{0, 0, (byte) 255, 0});
        b.put(new byte[]{16, 16, 8, 8}); // scales, fixed 3.5
    }

    static byte[] legacyBlock(int crc) {
        ByteBuffer b = ByteBuffer.allocate(86);
        b.order(ByteOrder.LITTLE_ENDIAN);
        putSystem(b, crc);
        putPart(b);
        assertEquals(86, b.position());
        return b.array();
    }

    static byte[] newBlock(int crc) {
        ByteBuffer b = ByteBuffer.allocate(94);
        b.order(ByteOrder.LITTLE_ENDIAN);
        b.putInt(68); // system size
        putSystem(b, crc);
        b.putInt(18); // part size
        putPart(b);
        assertEquals(94, b.position());
        return b.array();
    }

    static ObjectUpdateCompressed.ObjectData compressed(
            int flags, byte[] legacy, byte[] trailing) {
        byte[] te = textureEntryBytes();
        int size = 84 + (legacy == null ? 0 : legacy.length)
                + 1 + 23 + 4 + te.length
                + (trailing == null ? 0 : trailing.length);
        ByteBuffer b = ByteBuffer.allocate(size);
        b.order(ByteOrder.BIG_ENDIAN);
        b.putLong(OBJECT_ID.getMostSignificantBits());
        b.putLong(OBJECT_ID.getLeastSignificantBits());
        b.order(ByteOrder.LITTLE_ENDIAN);
        b.putInt(92020);
        b.put((byte) 9); // prim
        b.put((byte) 0); // state
        b.position(b.position() + 6);
        b.position(b.position() + 36); // scale/position/rotation
        b.putInt(flags);
        b.order(ByteOrder.BIG_ENDIAN);
        b.putLong(0L);
        b.putLong(0L); // owner
        b.order(ByteOrder.LITTLE_ENDIAN);
        if (legacy != null) {
            b.put(legacy);
        }
        b.put((byte) 0); // extra-params count
        b.position(b.position() + 23); // packed path + profile
        b.putInt(te.length);
        b.put(te);
        if (trailing != null) {
            b.put(trailing);
        }
        assertEquals(size, b.position());
        ObjectUpdateCompressed.ObjectData d =
                new ObjectUpdateCompressed.ObjectData();
        d.Data = b.array();
        d.UpdateFlags = 0;
        return d;
    }

    static void assertParticles(SLObjectPrimInfo obj, int crc) {
        assertNotNull(obj.particleData);
        assertEquals(crc, obj.particleBlockCRC);
        assertEquals(crc, obj.particleData.crc);
        assertEquals(PartSysData.PATTERN_EXPLODE, obj.particleData.pattern);
        assertEquals(4, obj.particleData.burstPartCount);
        assertEquals(IMAGE_ID, obj.particleData.partImageID);
        assertEquals(2.0f, obj.particleData.partData.maxAge, 0.001f);
        assertEquals(1.0f, obj.particleData.partData.startColor[0], 0.001f);
        assertEquals(0.5f, obj.particleData.partData.startScale[0], 0.001f);
    }

    @Test
    public void compressedLegacyParticlesParseAndClear() throws Exception {
        SLObjectPrimInfo obj = new SLObjectPrimInfo();
        obj.ApplyObjectUpdate(compressed(0x8, legacyBlock(0x12345678), null));
        assertParticles(obj, 0x12345678);

        // Neither legacy nor new flag: Firestorm deletes the
        // source; a stale system must not keep emitting.
        obj.ApplyObjectUpdate(compressed(0, null, null));
        assertNull(obj.particleData);
        assertEquals(0, obj.particleBlockCRC);
    }

    @Test
    public void compressedNewParticlesAfterTeParse() throws Exception {
        SLObjectPrimInfo obj = new SLObjectPrimInfo();
        obj.ApplyObjectUpdate(compressed(0x400, null, newBlock(0x23456789)));
        assertParticles(obj, 0x23456789);

        // BUILD 9.121 fixture correction: the texture-
        // anim field preceding the new particle block
        // is U32 length (16) + 16-byte block (snow scan
        // _43), not 16 raw bytes. This fixture encoded
        // the old misread shape, which froze TextureAnim
        // and landed the particle read 4 bytes early.
        byte[] trailing = new byte[20 + 94];
        trailing[0] = 16; // U32 length, little-endian
        trailing[4] = 1; // mode ON
        trailing[5] = -1; // face
        trailing[6] = 4;
        trailing[7] = 4;
        System.arraycopy(newBlock(0x3456789A), 0, trailing, 20, 94);
        obj.ApplyObjectUpdate(compressed(0x40 | 0x400, null, trailing));
        assertParticles(obj, 0x3456789A);
        assertNotNull(obj.textureAnim);
        assertEquals(1, obj.textureAnim.mode);
        assertEquals(-1, obj.textureAnim.face);
        assertEquals("compressed", obj.texAnimLastRoute);
    }

    @Test
    public void malformedNewParticlesDoNotPoisonLiveSystem()
            throws Exception {
        SLObjectPrimInfo obj = new SLObjectPrimInfo();
        obj.ApplyObjectUpdate(compressed(0x400, null, newBlock(0x456789AB)));
        assertParticles(obj, 0x456789AB);
        PartSysData live = obj.particleData;

        byte[] wrongSize = newBlock(0x56789ABC);
        wrongSize[0] = 67; // sysSize must be 68
        obj.ApplyObjectUpdate(compressed(0x400, null, wrongSize));
        assertSame(live, obj.particleData);
        assertEquals(0x456789AB, obj.particleBlockCRC);

        obj.ApplyObjectUpdate(compressed(
                0x400, null, Arrays.copyOf(newBlock(0x6789ABCD), 90)));
        assertSame(live, obj.particleData);
        assertEquals(0x456789AB, obj.particleBlockCRC);

        obj.ApplyObjectUpdate(compressed(0x400, null, new byte[10]));
        assertSame(live, obj.particleData);
        assertEquals(0x456789AB, obj.particleBlockCRC);
    }

    @Test
    public void basicSkyGeometryAndCloudFaces() throws Exception {
        BasicSky sky = new BasicSky();
        float[] positions = (float[]) getField(sky, "positions");
        float[] colors = (float[]) getField(sky, "colors");
        assertEquals(1280 * 9, positions.length);
        assertEquals(1280 * 12, colors.length);
        for (int i = 0; i < positions.length; i += 3) {
            double len = Math.sqrt(
                    positions[i] * positions[i]
                    + positions[i + 1] * positions[i + 1]
                    + positions[i + 2] * positions[i + 2]);
            assertEquals(1.0d, len, 0.001d);
        }

        byte[][] faces = new byte[6][128 * 128];
        for (int i = 0; i < faces.length; i++) {
            Arrays.fill(faces[i], (byte) (i * 40));
        }
        setField(sky, "cloudFaces", faces);
        assertEquals(120 / 255.0f, cloudNoise(sky, 1, 0, 0), 0.001f);
        assertEquals(0.0f, cloudNoise(sky, -1, 0, 0), 0.001f);
        assertEquals(40 / 255.0f, cloudNoise(sky, 0, 1, 0), 0.001f);
        assertEquals(160 / 255.0f, cloudNoise(sky, 0, -1, 0), 0.001f);
        assertEquals(200 / 255.0f, cloudNoise(sky, 0, 0, 1), 0.001f);
        assertEquals(80 / 255.0f, cloudNoise(sky, 0, 0, -1), 0.001f);
    }

    @Test
    public void basicSkyColorsFollowShaderFormula() throws Exception {
        BasicSky sky = new BasicSky();
        byte[][] faces = new byte[6][128 * 128];
        for (byte[] face : faces) {
            Arrays.fill(face, (byte) 255);
        }
        setField(sky, "cloudFaces", faces);

        WindlightPreset preset = allocate(WindlightPreset.class);
        preset.blue_horizon = new float[]{0.1f, 0.2f, 0.3f, 0};
        preset.sunlight_color = new float[]{0.2f, 0.1f, 0.0f, 0};
        preset.ambient = new float[]{0.1f, 0.1f, 0.1f, 0};
        preset.blue_density = new float[]{0.5f, 0.5f, 0.5f, 0};
        preset.haze_density = new float[]{0.4f, 0, 0, 0};
        preset.haze_horizon = new float[]{0.25f, 0, 0, 0};
        preset.cloud_color = new float[]{0.3f, 0.2f, 0.1f, 0};
        preset.cloud_pos_density1 = new float[]{0, 0, 1.0f, 0};
        preset.cloud_shadow = new float[]{0.5f, 0, 0, 0};
        preset.star_brightness = 0.0f;

        RenderContext rc = allocate(RenderContext.class);
        setField(rc, "windlightPreset", preset);

        GlobalOptions options = GlobalOptions.INSTANCE.getInstance();
        boolean oldClouds = options.renderClouds;
        try {
            options.renderClouds = false;
            computeColors(sky, rc);
            float[] noCloud = ((float[]) getField(sky, "colors")).clone();
            assertSkyColor(sky, noCloud, 0.0f);

            options.renderClouds = true;
            computeColors(sky, rc);
            float[] cloud = (float[]) getField(sky, "colors");
            // Noise 1 + cloudAdd 0, gamma 1 -> cloud term 1.
            assertSkyColor(sky, cloud, 1.0f);
        } finally {
            options.renderClouds = oldClouds;
        }
    }

    static void assertSkyColor(BasicSky sky, float[] colors, float cloud)
            throws Exception {
        float[] positions = (float[]) getField(sky, "positions");
        float[] skyColor = {0.2f, 0.2f, 0.2f};
        float[] hazeColor = {0.04f, 0.04f, 0.04f};
        float[] cloudColor = {0.3f, 0.2f, 0.1f};
        for (int i = 0; i < positions.length / 3; i++) {
            float z = positions[i * 3 + 2];
            float haze = Math.max(0.0f, Math.min(1.0f,
                    (0.25f - z) * 2.0f));
            for (int c = 0; c < 3; c++) {
                float expected = Math.max(0.0f, Math.min(1.0f,
                        skyColor[c] + hazeColor[c] * haze
                        + cloudColor[c] * cloud));
                assertEquals(expected, colors[i * 4 + c], 0.001f);
            }
            assertEquals(1.0f, colors[i * 4 + 3], 0.001f);
        }
    }

    @Test
    public void basicPathsAreWiredAndEs1Only() throws Exception {
        String basicSky = source("app/src/main/java/com/lumiyaviewer/"
                + "lumiya/render/BasicSky.java");
        assertTrue(!basicSky.contains("GLES20."));
        assertTrue(basicSky.contains("GLES10.glDepthFunc(515)"));
        assertTrue(basicSky.contains("proj[14] = 0.0f;"));
        assertTrue(basicSky.contains("renderClouds"));

        String particles = source("app/src/main/java/com/lumiyaviewer/"
                + "lumiya/render/ParticleRenderer.java");
        int start = particles.indexOf("private final void drawBasic");
        int end = particles.indexOf("private final void writeQuad", start);
        assertTrue(start >= 0 && end > start);
        String drawBasic = particles.substring(start, end);
        assertTrue(!drawBasic.contains("GLES20."));
        assertTrue(drawBasic.contains("GLES10.glDrawElements"));
        assertTrue(particles.contains(
                "if (rc.getHasGL20() && !ensureProgram())"));
        assertTrue(particles.contains("drawBasic(rc, groups"));

        String world = source("app/src/main/java/com/lumiyaviewer/"
                + "lumiya/render/WorldViewRenderer.java");
        assertEquals(2, count(world, "getBasicSky().draw"));
        String context = source("app/src/main/java/com/lumiyaviewer/"
                + "lumiya/render/RenderContext.java");
        assertTrue(context.contains(
                "this.basicSky = this.hasGL20 ? null : new BasicSky();"));

        String object = source("app/src/main/java/com/lumiyaviewer/"
                + "lumiya/slproto/objects/SLObjectInfo.java");
        assertTrue(object.contains("byte[] psBlock = new byte[86];"));
        assertTrue(object.contains("remaining >= 94"));
        assertTrue(object.contains("byteBuffer.getInt(pos) == 68"));
    }

    static int count(String s, String needle) {
        int n = 0;
        int i = 0;
        while ((i = s.indexOf(needle, i)) >= 0) {
            n++;
            i += needle.length();
        }
        return n;
    }

    static float cloudNoise(BasicSky sky, float x, float y, float z)
            throws Exception {
        Method m = BasicSky.class.getDeclaredMethod(
                "cloudNoise", float.class, float.class, float.class);
        m.setAccessible(true);
        return (Float) m.invoke(sky, x, y, z);
    }

    static void computeColors(BasicSky sky, RenderContext rc)
            throws Exception {
        Method m = BasicSky.class.getDeclaredMethod(
                "computeColors", RenderContext.class);
        m.setAccessible(true);
        m.invoke(sky, rc);
    }

    static Object getField(Object target, String name) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(target);
    }

    static void setField(Object target, String name, Object value)
            throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        f.set(target, value);
    }

    @SuppressWarnings("unchecked")
    static <T> T allocate(Class<T> cls) throws Exception {
        Field f = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
        f.setAccessible(true);
        sun.misc.Unsafe unsafe = (sun.misc.Unsafe) f.get(null);
        return (T) unsafe.allocateInstance(cls);
    }

    private static String source(String rel) throws Exception {
        return new String(Files.readAllBytes(Paths.get(
                System.getProperty("user.dir"), "..", rel)),
                StandardCharsets.UTF_8);
    }
}
