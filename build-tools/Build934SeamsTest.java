import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.lumiyaviewer.lumiya.GlobalOptions;
import com.lumiyaviewer.lumiya.render.drawable.DrawableFaceTexture;
import com.lumiyaviewer.lumiya.render.drawable.DrawableGeometry;
import com.lumiyaviewer.lumiya.render.drawable.DrawablePrim;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDInt;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDMap;
import com.lumiyaviewer.lumiya.slproto.mesh.MeshData;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectInfo;
import com.lumiyaviewer.lumiya.slproto.prims.FaceMaterial;
import com.lumiyaviewer.lumiya.slproto.prims.GLTFMaterial;
import com.lumiyaviewer.lumiya.slproto.prims.GLTFMaterialStore;
import com.lumiyaviewer.lumiya.slproto.prims.PrimDrawParams;
import com.lumiyaviewer.lumiya.slproto.prims.PrimVolumeParams;
import com.lumiyaviewer.lumiya.slproto.prims.SLMaterial;
import com.lumiyaviewer.lumiya.slproto.prims.SLMaterialStore;
import com.lumiyaviewer.lumiya.slproto.textures.MutableSLTextureEntryFace;
import com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntry;
import com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntryFace;
import java.io.File;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/** BUILD 9.34: LaraX sheer-layer skin erasure. Firestorm
 * classification parity: material alphaMode decides the
 * pool (legacy NONE/MASK/EMBOSS and glTF OPAQUE/MASK are
 * opaque/mask even with an alpha-channel texture; BLEND,
 * tint alpha < 1, and no-material + alpha texture are
 * blended), regardless of the Materials shading toggle;
 * an alpha channel that is 255 everywhere is not an alpha
 * layer. Opaque body therefore draws in pass 1, the sheer
 * layer blends over skin in pass 2, in either list order.
 * HUD pass 3 and basic ES1 classification unchanged;
 * prim_30 (rigged GL30 only) discard floor 0.004. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class Build934SeamsTest {

    static final String SLEEVES =
            "/home/hatch/workspace/lumiya-rebuild-work/harness/assets-probe/f22e8315-bf35-a90f-398a-7859f40305ac.mesh";
    // Stored (inverted) tint: alpha byte 0x00 = opaque,
    // 0x7F = partial, 0xFF = alpha 0.
    static final int OPAQUE = 0x003A7BC2;
    static final int PARTIAL = 0x7F3A7BC2;
    static final int ALPHA0 = 0xFF3A7BC2;

    static SLTextureEntryFace face(int rgba, UUID texID) {
        MutableSLTextureEntryFace m = new MutableSLTextureEntryFace(-1);
        m.setRGBA(rgba);
        m.setTextureID(texID);
        m.setRepeatU(1.0f);
        m.setRepeatV(1.0f);
        m.setOffsetU(0.0f);
        m.setOffsetV(0.0f);
        m.setRotation(0.0f);
        m.setGlow(0.0f);
        return SLTextureEntryFace.create(m);
    }

    static DrawablePrim prim() throws Exception {
        SLTextureEntryFace f = face(OPAQUE, UUID.randomUUID());
        SLTextureEntryFace[] faces = new SLTextureEntryFace[32];
        for (int i = 0; i < 8; i++) {
            faces[i] = f;
        }
        PrimVolumeParams volume = new PrimVolumeParams();
        volume.SculptType = PrimVolumeParams.LL_SCULPT_TYPE_MESH;
        PrimDrawParams params = new PrimDrawParams(volume,
                SLTextureEntry.create(f, faces));
        return new DrawablePrim(params,
                new DrawableGeometry(new MeshData(new File(SLEEVES))));
    }

    static void setBool(Object o, String name, boolean v) throws Exception {
        try {
            Field f = o.getClass().getDeclaredField(name);
            f.setAccessible(true);
            f.setBoolean(o, v);
        } catch (NoSuchFieldException e) {
            // Pre-fix tree: alphaOpaque plumbing absent; the
            // opaque-alpha cases below then fail as they must.
            if (!name.equals("alphaOpaque")) {
                throw e;
            }
        }
    }

    static Object matDraw(FaceMaterial fm) throws Exception {
        if (fm == null) {
            return null;
        }
        Class<?> cls = Class.forName(
                "com.lumiyaviewer.lumiya.render.drawable.DrawablePrim$FaceMaterialDraw");
        Constructor<?> c = cls.getDeclaredConstructor(FaceMaterial.class,
                com.lumiyaviewer.lumiya.slproto.prims.AvatarBakes.class);
        c.setAccessible(true);
        return c.newInstance(fm, null);
    }

    static FaceMaterial legacy(int mode, int cutoffByte) {
        Map<String, com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode> map =
                new HashMap<>();
        map.put("DiffuseAlphaMode", new LLSDInt(mode));
        map.put("AlphaMaskCutoff", new LLSDInt(cutoffByte));
        SLMaterial m = SLMaterial.fromLLSD(new LLSDMap(map));
        return FaceMaterial.fromLegacy(m,
                0);
    }

    static FaceMaterial gltf(int mode, float cutoff) {
        GLTFMaterial m = new GLTFMaterial();
        m.setAlphaMode(mode);
        m.setAlphaCutoff(cutoff);
        return FaceMaterial.fromPBR(m);
    }

    /** mask(color, texAlpha, texAlphaMask, texAlphaOpaque, material, pass, gl20) */
    static int mask(DrawablePrim prim, int color, boolean texAlpha,
                    boolean texMask, boolean texOpaque, FaceMaterial fm,
                    int pass, boolean gl20) throws Exception {
        Field tf = DrawablePrim.class.getDeclaredField("FaceTextures");
        tf.setAccessible(true);
        DrawableFaceTexture tex = ((DrawableFaceTexture[]) tf.get(prim))[0];
        setBool(tex, "hasAlphaLayer", texAlpha);
        setBool(tex, "alphaMask", texMask);
        setBool(tex, "alphaOpaque", texOpaque);
        Method m = DrawablePrim.class.getDeclaredMethod("getFaceRenderMask",
                int.class, DrawableFaceTexture.class,
                Class.forName("com.lumiyaviewer.lumiya.render.drawable.DrawablePrim$FaceMaterialDraw"),
                float.class, int.class, boolean.class);
        m.setAccessible(true);
        return (Integer) m.invoke(prim, color, tex, matDraw(fm), 0f, pass, gl20);
    }

    @Test public void classificationTable() throws Exception {
        DrawablePrim p = prim();
        // Body skin: alpha-channel texture, legacy NONE/MASK/
        // EMBOSS or glTF OPAQUE/MASK -> opaque pass (1).
        assertEquals("legacy NONE + alpha tex", 1,
                mask(p, OPAQUE, true, false, false, legacy(0, 0), 1, true));
        assertEquals("legacy MASK + alpha tex", 1,
                mask(p, OPAQUE, true, false, false, legacy(2, 128), 1, true));
        assertEquals("legacy EMBOSS + alpha tex", 1,
                mask(p, OPAQUE, true, false, false, legacy(3, 0), 1, true));
        assertEquals("glTF OPAQUE + alpha tex", 1,
                mask(p, OPAQUE, true, false, false, gltf(0, 0.5f), 1, true));
        assertEquals("glTF MASK + alpha tex", 1,
                mask(p, OPAQUE, true, false, false, gltf(1, 0.5f), 1, true));
        // Sheer layer: BLEND -> blended pass (2), even with a
        // 3-component texture.
        assertEquals("legacy BLEND + alpha tex", 2,
                mask(p, OPAQUE, true, false, false, legacy(1, 0), 2, true));
        assertEquals("glTF BLEND + alpha tex", 2,
                mask(p, OPAQUE, true, false, false, gltf(2, 0.5f), 2, true));
        // BUILD 9.115 intentional pin change: legacy
        // BLEND with no alpha to blend is Firestorm
        // POOL_MATERIALS (opaque, depth-write), not
        // POOL_ALPHA -- the cabinet triangle shape.
        // glTF BLEND stays blended unconditionally.
        assertEquals("legacy BLEND + no-alpha tex", 1,
                mask(p, OPAQUE, false, false, false, legacy(1, 0), 1, true));
        assertEquals("legacy BLEND + alpha-255 tex", 1,
                mask(p, OPAQUE, true, true, true, legacy(1, 0), 1, true));
        assertEquals("glTF BLEND + no-alpha tex", 2,
                mask(p, OPAQUE, false, false, false, gltf(2, 0.5f), 2, true));
        // No material: Firestorm alpha-texture rule stands,
        // except an all-255 alpha channel is not an alpha
        // layer (opaque skin guarantee with no/unresolved
        // material, Materials off included).
        assertEquals("no material + alpha tex", 2,
                mask(p, OPAQUE, true, false, false, null, 2, true));
        assertEquals("no material + alpha-255 tex", 1,
                mask(p, OPAQUE, true, true, true, null, 1, true));
        assertEquals("no material + no-alpha tex", 1,
                mask(p, OPAQUE, false, false, false, null, 1, true));
        // Shiny synthesis is not a material for classification.
        assertEquals("shiny + alpha tex", 2,
                mask(p, OPAQUE, true, false, false,
                        FaceMaterial.fromShiny(2), 2, true));
        // Tint alpha < 1 forces blended in Firestorm,
        // whatever the material mode.
        assertEquals("partial tint + legacy NONE", 2,
                mask(p, PARTIAL, true, false, false, legacy(0, 0), 2, true));
        assertEquals("partial tint + glTF OPAQUE", 2,
                mask(p, PARTIAL, false, false, false, gltf(0, 0.5f), 2, true));
        // Tint alpha 0 never draws.
        assertEquals("alpha0 + BLEND", 0,
                mask(p, ALPHA0, true, false, false, legacy(1, 0), 2, true));
        // HUD pass 3 and basic ES1: legacy classification,
        // byte-for-byte the pre-9.34 rule (fence).
        assertEquals("HUD pass3 legacy NONE + alpha tex", 2,
                mask(p, OPAQUE, true, false, false, legacy(0, 0), 3, true));
        assertEquals("HUD pass3 alpha-255 tex", 2,
                mask(p, OPAQUE, true, true, true, null, 3, true));
        assertEquals("ES1 legacy NONE + alpha tex", 2,
                mask(p, OPAQUE, true, false, false, legacy(0, 0), 1, false));
    }

    /** Concentric shells through the real pass structure:
     * pass 1 (mask 1) over the whole list, then pass 2
     * (mask 2), depth write on, SRC_ALPHA blending. Body
     * shell behind the sheer layer; floor behind both.
     * Either list order must end sheer-over-skin. */
    @Test public void concentricShellsBothOrders() throws Exception {
        DrawablePrim p = prim();
        int bodyMask = mask(p, OPAQUE, true, true, true, legacy(0, 0), 1, true);
        int layerMask = mask(p, OPAQUE, true, false, false, legacy(1, 0), 2, true);
        // name, mask, depth (smaller = closer), rgb, alpha
        Object[][] body = {{"body", bodyMask, 1.0, new double[]{0.9, 0.7, 0.6}, 1.0}};
        Object[][] layer = {{"layer", layerMask, 0.9, new double[]{0.0, 0.0, 0.0}, 0.4}};
        for (Object[][][] order : new Object[][][][]{{body, layer}, {layer, body}}) {
            double[] fb = {0.5, 0.4, 0.3}; // floor
            double depth = 2.0;
            for (int pass = 1; pass <= 2; pass++) {
                for (Object[][] shell : order) {
                    int m = (Integer) shell[0][1];
                    if ((m & pass) == 0) {
                        continue;
                    }
                    double d = (Double) shell[0][2];
                    if (d > depth) {
                        continue; // depth-rejected
                    }
                    double[] rgb = (double[]) shell[0][3];
                    double a = (Double) shell[0][4];
                    for (int c = 0; c < 3; c++) {
                        fb[c] = rgb[c] * a + fb[c] * (1.0 - a);
                    }
                    depth = d; // depth write on (parity)
                }
            }
            // Sheer (0.4 black) over skin (0.9,0.7,0.6):
            assertEquals(0.54, fb[0], 1e-9);
            assertEquals(0.42, fb[1], 1e-9);
            assertEquals(0.36, fb[2], 1e-9);
        }
    }

    @Test public void alphaOpaqueAnalysis() throws Exception {
        Class<?> policy = Class.forName(
                "com.lumiyaviewer.lumiya.render.glres.textures.AlphaMaskPolicy");
        Method analyze;
        try {
            analyze = policy.getMethod("analyzeAlpha",
                    ByteBuffer.class, int.class, int.class, int.class, int.class);
        } catch (NoSuchMethodException e) {
            fail("AlphaMaskPolicy.analyzeAlpha absent (pre-fix)");
            return;
        }
        Field opaqueFlag = policy.getField("ALPHA_OPAQUE");
        int opaque = opaqueFlag.getInt(null);
        // 2x2 RGBA, alpha 255 everywhere.
        ByteBuffer all = ByteBuffer.wrap(new byte[]{
                10, 20, 30, (byte) 255, 10, 20, 30, (byte) 255,
                10, 20, 30, (byte) 255, 10, 20, 30, (byte) 255});
        int r = (Integer) analyze.invoke(null, all, 2, 2, 3, 4);
        assertTrue("all-255 alpha is opaque", (r & opaque) != 0);
        // One sheer texel: not opaque.
        ByteBuffer sheer = ByteBuffer.wrap(new byte[]{
                10, 20, 30, (byte) 255, 10, 20, 30, 100,
                10, 20, 30, (byte) 255, 10, 20, 30, (byte) 255});
        r = (Integer) analyze.invoke(null, sheer, 2, 2, 3, 4);
        assertTrue("sheer texel defeats opaque", (r & opaque) == 0);
        // Alpha-cut (0/255) is not opaque either.
        ByteBuffer cut = ByteBuffer.wrap(new byte[]{
                10, 20, 30, 0, 10, 20, 30, (byte) 255,
                10, 20, 30, (byte) 255, 10, 20, 30, 0});
        r = (Integer) analyze.invoke(null, cut, 2, 2, 3, 4);
        assertTrue("alpha-cut defeats opaque", (r & opaque) == 0);
    }

    // ---------- Materials OFF: classification records ----------

    static void setField(Object t, Class<?> cls, String name, Object v)
            throws Exception {
        Field f = cls.getDeclaredField(name);
        f.setAccessible(true);
        f.set(t, v);
    }

    static SLObjectInfo bareObject() throws Exception {
        Field uf = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
        uf.setAccessible(true);
        sun.misc.Unsafe unsafe = (sun.misc.Unsafe) uf.get(null);
        SLObjectInfo obj = (SLObjectInfo) unsafe.allocateInstance(
                com.lumiyaviewer.lumiya.slproto.objects.SLObjectPrimInfo.class);
        setField(obj, SLObjectInfo.class, "uuid",
                UUID.fromString("99999999-8888-7777-6666-555555555555"));
        Field lf = SLObjectInfo.class.getDeclaredField("localID");
        lf.setAccessible(true);
        lf.setInt(obj, 4243);
        setField(obj, SLObjectInfo.class, "registeredMaterialIDs",
                Collections.emptySet());
        setField(obj, SLObjectInfo.class, "registeredLegacyMaterialIDs",
                Collections.emptySet());
        return obj;
    }

    @Test public void materialsOffRetainsClassificationRecord()
            throws Exception {
        UUID legacyID = UUID.fromString("cccccccc-0000-0000-0000-000000000009");
        UUID teTex = UUID.fromString("aaaaaaaa-0000-0000-0000-000000000009");
        // Seed a resolved legacy MASK material; hermetic stores.
        Field rf = SLMaterialStore.class.getDeclaredField("resolved");
        rf.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentHashMap<UUID, SLMaterial> resolved =
                (ConcurrentHashMap<UUID, SLMaterial>) rf.get(SLMaterialStore.INSTANCE);
        Map<String, com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode> map =
                new HashMap<>();
        map.put("DiffuseAlphaMode", new LLSDInt(2));
        map.put("AlphaMaskCutoff", new LLSDInt(64));
        resolved.put(legacyID, SLMaterial.fromLLSD(new LLSDMap(map)));
        Field uf = GLTFMaterialStore.class.getDeclaredField("userManager");
        uf.setAccessible(true);
        uf.set(GLTFMaterialStore.INSTANCE, null);

        MutableSLTextureEntryFace mf = new MutableSLTextureEntryFace(-1);
        mf.setRGBA(OPAQUE);
        mf.setTextureID(teTex);
        mf.setRepeatU(1f);
        mf.setRepeatV(1f);
        mf.setMaterialID(legacyID);
        SLTextureEntryFace f = SLTextureEntryFace.create(mf);
        SLTextureEntryFace[] faces = new SLTextureEntryFace[32];
        for (int i = 0; i < 32; i++) {
            faces[i] = f;
        }
        PrimDrawParams raw = new PrimDrawParams(new PrimVolumeParams(),
                SLTextureEntry.create(f, faces));
        boolean was = GlobalOptions.INSTANCE.getInstance().materialsEnabled;
        GlobalOptions.INSTANCE.getInstance().materialsEnabled = false;
        try {
            Method m = SLObjectInfo.class.getDeclaredMethod(
                    "withMaterials", PrimDrawParams.class);
            m.setAccessible(true);
            PrimDrawParams eff = (PrimDrawParams) m.invoke(bareObject(), raw);
            FaceMaterial fm = eff.faceMaterial(0);
            assertNotNull("Materials OFF still carries the "
                    + "classification record", fm);
            assertTrue(fm.fromLegacy);
            assertEquals(2, fm.alphaMode);
            assertEquals(64 / 255.0f, fm.alphaCutoff, 1e-6f);
            // No Materials rendering: TE untouched (no glTF
            // rewrite, diffuse texture still the TE texture).
            assertEquals(teTex, eff.getTextures().GetFace(0)
                    .getTextureID(eff.getTextures().getDefaultTexture()));
        } finally {
            GlobalOptions.INSTANCE.getInstance().materialsEnabled = was;
            resolved.remove(legacyID);
        }
    }

    static String read(String rel) throws Exception {
        return new String(Files.readAllBytes(Paths.get("../" + rel)));
    }

    @Test public void shaderAndFencePins() throws Exception {
        String prim30 = read("app/src/main/assets/shaders/prim_30.fsh");
        assertTrue("rigged GL30 discard floor 0.004",
                prim30.contains("max(0.004, uAlphaCutoff)"));
        assertTrue(prim30.contains("base.a < 0.004"));
        assertTrue("selection outline cut unchanged",
                prim30.contains("texel.a < 0.1"));
        String prim = read("app/src/main/assets/shaders/prim.fsh");
        // BUILD 9.79 pin update: HUD pass-3 floor is
        // staged 0.1 exactly; pass 2 stages 0.004.
        assertTrue("HUD floor staged 0.1, pass2 0.004 (9.79)",
                prim.contains("uAlphaFloor > 0.0 ? uAlphaFloor : 0.1"));
        String policy = read("app/src/main/java/com/lumiyaviewer/lumiya/"
                + "render/glres/textures/AlphaMaskPolicy.java");
        assertTrue("HUD never mask-qualifies (9.29 fence)",
                policy.contains("passMask != 3"));
        String primJava = read("app/src/main/java/com/lumiyaviewer/lumiya/"
                + "render/drawable/DrawablePrim.java");
        assertTrue("MASK cutoff staged for classification "
                + "when Materials shading is off",
                primJava.contains("classificationCutoff"));
    }
}
