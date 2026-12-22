import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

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

/** BUILD 9.35: LaraX sheer layer invisible on 9.34.
 * 9.34 retained MASK material records for classification
 * with Materials OFF and staged their cutoff in EVERY
 * pass; a tint-partial MASK face classifies to the blended
 * pass 2, where prim_30 mode 0 discards t*a below
 * max(0.004, cutoff) -- a 0.5 cutoff deletes the whole
 * sheer band. Firestorm stages the mask cutoff only in
 * the alpha-mask (opaque) pass; its alpha pool discards
 * only below MINIMUM_ALPHA 0.004. 9.35 gates MASK cutoff
 * staging to pass 1 in both the Materials OFF
 * (classification) arm and the Materials ON material
 * arms. Tint-1 MASK faces still cut at their authored
 * cutoff in pass 1 (Firestorm parity, no deviation);
 * body-skin pass-1 classification (9.34 legs fence), HUD
 * pass 3 (9.29 fence) and BLEND / no-material sheer
 * visibility are pinned unchanged. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class Build935SeamsTest {

    static final String SLEEVES =
            "/home/hatch/workspace/lumiya-rebuild-work/harness/assets-probe/f22e8315-bf35-a90f-398a-7859f40305ac.mesh";
    // Stored (inverted) tint: alpha byte 0x00 = opaque
    // (t = 1), 0x7F = partial (t = 128/255), 0xFF = t 0.
    static final int OPAQUE = 0x003A7BC2;
    static final int PARTIAL = 0x7F3A7BC2;
    static final double T_PARTIAL = 128.0 / 255.0;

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
        Field f = o.getClass().getDeclaredField(name);
        f.setAccessible(true);
        f.setBoolean(o, v);
    }

    static Class<?> drawClass() throws Exception {
        return Class.forName(
                "com.lumiyaviewer.lumiya.render.drawable.DrawablePrim$FaceMaterialDraw");
    }

    static Object matDraw(FaceMaterial fm) throws Exception {
        if (fm == null) {
            return null;
        }
        Constructor<?> c = drawClass().getDeclaredConstructor(
                FaceMaterial.class,
                com.lumiyaviewer.lumiya.slproto.prims.AvatarBakes.class);
        c.setAccessible(true);
        return c.newInstance(fm, null);
    }

    static FaceMaterial legacy(int mode, int cutoffByte) {
        Map<String, com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode> map =
                new HashMap<>();
        map.put("DiffuseAlphaMode", new LLSDInt(mode));
        map.put("AlphaMaskCutoff", new LLSDInt(cutoffByte));
        return FaceMaterial.fromLegacy(SLMaterial.fromLLSD(new LLSDMap(map)),
                0);
    }

    static FaceMaterial gltf(int mode, float cutoff) {
        GLTFMaterial m = new GLTFMaterial();
        m.setAlphaMode(mode);
        m.setAlphaCutoff(cutoff);
        return FaceMaterial.fromPBR(m);
    }

    /** mask(color, texAlpha, texAlphaMask, texAlphaOpaque, material, pass) */
    static int mask(DrawablePrim prim, int color, boolean texAlpha,
                    boolean texMask, boolean texOpaque, FaceMaterial fm,
                    int pass) throws Exception {
        Field tf = DrawablePrim.class.getDeclaredField("FaceTextures");
        tf.setAccessible(true);
        DrawableFaceTexture tex = ((DrawableFaceTexture[]) tf.get(prim))[0];
        setBool(tex, "hasAlphaLayer", texAlpha);
        setBool(tex, "alphaMask", texMask);
        setBool(tex, "alphaOpaque", texOpaque);
        Method m = DrawablePrim.class.getDeclaredMethod("getFaceRenderMask",
                int.class, DrawableFaceTexture.class, drawClass(),
                float.class, int.class, boolean.class);
        m.setAccessible(true);
        return (Integer) m.invoke(prim, color, tex, matDraw(fm), 0f, pass, true);
    }

    /** The MASK cutoff DrawablePrim stages for a face in a
     * pass, via its classificationCutoff seam. Pre-9.35 the
     * seam took no pass and returned the cutoff for every
     * pass (the convicted staging); the fallback reproduces
     * that so this rig fails pre-fix for the right reason. */
    static float stagedMaskCutoff(FaceMaterial fm, int pass) throws Exception {
        Object draw = matDraw(fm);
        try {
            Method m = DrawablePrim.class.getDeclaredMethod(
                    "classificationCutoff", drawClass(), int.class);
            m.setAccessible(true);
            return (Float) m.invoke(null, draw, pass);
        } catch (NoSuchMethodException preFix) {
            Method m = DrawablePrim.class.getDeclaredMethod(
                    "classificationCutoff", drawClass());
            m.setAccessible(true);
            return (Float) m.invoke(null, draw);
        }
    }

    /** prim_30.fsh mode-0 / material-arm discard model:
     * blended pass discards t*a below max(0.004, staged)
     * (mode 0) or below staged / 0.004 (material arm) --
     * the same visible band either way. */
    static boolean sheerVisible(double tint, double texelAlpha, float staged) {
        return tint * texelAlpha >= Math.max(0.004, staged);
    }

    @Test public void tintPartialMaskSheerVisibleInPass2() throws Exception {
        DrawablePrim p = prim();
        FaceMaterial[] maskFaces = {
            legacy(2, 128),          // legacy MASK, cutoff 128/255
            gltf(1, 0.5f),           // glTF MASK, cutoff 0.5
        };
        for (FaceMaterial fm : maskFaces) {
            // Tint < 1 forces the blended pass, whatever the mode.
            assertEquals("tint-partial MASK -> pass 2", 2,
                    mask(p, PARTIAL, true, false, false, fm, 2));
            // The alpha pool stages NO mask cutoff (Firestorm:
            // MINIMUM_ALPHA 0.004 floor only), Materials OFF
            // classification arm and ON material arm alike --
            // both stage through this seam (source-pinned below).
            float staged = stagedMaskCutoff(fm, 2);
            assertEquals("pass 2 MASK cutoff staged -1", -1.0f, staged, 0.0f);
            // Whole sheer band blends: t*a for a in [0.05, 0.5]
            // is [0.025, 0.25], all above the 0.004 floor.
            for (double a : new double[]{0.05, 0.1, 0.2, 0.35, 0.5}) {
                assertTrue("sheer a=" + a + " visible at tint-partial",
                        sheerVisible(T_PARTIAL, a, staged));
            }
        }
        // glTF MASK with the cutoff absent defaults to 0.5
        // (Firestorm's default too) -- still not staged in pass 2.
        GLTFMaterial absent = new GLTFMaterial();
        absent.setAlphaMode(1);
        FaceMaterial fmAbsent = FaceMaterial.fromPBR(absent);
        assertEquals("glTF MASK absent cutoff defaults 0.5",
                0.5f, fmAbsent.alphaCutoff, 0.0f);
        assertEquals("absent-cutoff glTF MASK pass 2 stages -1",
                -1.0f, stagedMaskCutoff(fmAbsent, 2), 0.0f);
    }

    @Test public void tintOneMaskStillCutsInPass1() throws Exception {
        DrawablePrim p = prim();
        // Legacy cutoff byte scaling: k/255, exactly Firestorm's
        // getAlphaMaskCutoff() * (1/255). Absent byte = 0.
        assertEquals(128 / 255.0f, legacy(2, 128).alphaCutoff, 0.0f);
        Map<String, com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode> noCutoff =
                new HashMap<>();
        noCutoff.put("DiffuseAlphaMode", new LLSDInt(2));
        FaceMaterial legacyAbsent = FaceMaterial.fromLegacy(
                SLMaterial.fromLLSD(new LLSDMap(noCutoff)),
                0);
        assertEquals("legacy MASK absent cutoff = 0",
                0.0f, legacyAbsent.alphaCutoff, 0.0f);
        // Absent mode defaults BLEND with cutoff 0 (LLMaterial).
        FaceMaterial legacyDefault = FaceMaterial.fromLegacy(
                SLMaterial.fromLLSD(new LLSDMap(
                        new HashMap<String,
                                com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode>())),
                0);
        assertEquals("legacy absent mode = BLEND", 1, legacyDefault.alphaMode);
        assertEquals(0.0f, legacyDefault.alphaCutoff, 0.0f);

        // Tint 1 MASK: opaque/mask pass, authored cutoff staged,
        // sheer texels below it cut -- Firestorm parity, kept.
        assertEquals("tint-1 legacy MASK -> pass 1", 1,
                mask(p, OPAQUE, true, false, false, legacy(2, 128), 1));
        assertEquals("pass 1 legacy MASK cutoff staged",
                128 / 255.0f, stagedMaskCutoff(legacy(2, 128), 1), 0.0f);
        assertEquals("tint-1 glTF MASK -> pass 1", 1,
                mask(p, OPAQUE, true, false, false, gltf(1, 0.5f), 1));
        assertEquals("pass 1 glTF MASK cutoff staged",
                0.5f, stagedMaskCutoff(gltf(1, 0.5f), 1), 0.0f);
        assertFalse("tint-1 MASK sheer a=0.2 cut at 0.5 (parity)",
                sheerVisible(1.0, 0.2, stagedMaskCutoff(gltf(1, 0.5f), 1)));
        // Legacy MASK cutoff 0 stages 0 and discards nothing.
        assertEquals(0.0f, stagedMaskCutoff(legacyAbsent, 1), 0.0f);
        assertTrue("cutoff 0 discards nothing",
                sheerVisible(1.0, 0.05, stagedMaskCutoff(legacyAbsent, 1)));
    }

    @Test public void bodySkinPass1LegsFence() throws Exception {
        DrawablePrim p = prim();
        // 9.34 guarantee intact: skin draws pass 1, sheer layer
        // blends over it in pass 2, either list order.
        assertEquals("no-material all-255 skin -> pass 1", 1,
                mask(p, OPAQUE, true, true, true, null, 1));
        assertEquals("legacy NONE alpha-tex skin -> pass 1", 1,
                mask(p, OPAQUE, true, false, false, legacy(0, 0), 1));
        assertEquals("glTF OPAQUE alpha-tex skin -> pass 1", 1,
                mask(p, OPAQUE, true, false, false, gltf(0, 0.5f), 1));
        assertEquals("skin faces stage no cutoff", -1.0f,
                stagedMaskCutoff(legacy(0, 0), 1), 0.0f);
        assertEquals(-1.0f, stagedMaskCutoff(gltf(0, 0.5f), 1), 0.0f);
        assertEquals(-1.0f, stagedMaskCutoff(null, 1), 0.0f);
    }

    @Test public void hudPass3Fence() throws Exception {
        DrawablePrim p = prim();
        // HUD classification byte-identical to pre-9.34 (9.29 fence).
        assertEquals("HUD pass3 legacy NONE + alpha tex", 2,
                mask(p, OPAQUE, true, false, false, legacy(0, 0), 3));
        assertEquals("HUD pass3 MASK + alpha tex", 2,
                mask(p, OPAQUE, true, false, false, legacy(2, 128), 3));
        assertEquals("HUD pass3 all-255 tex", 2,
                mask(p, OPAQUE, true, true, true, null, 3));
        assertEquals("HUD pass3 no-alpha tex", 1,
                mask(p, OPAQUE, false, false, false, null, 3));
        // Materials OFF HUD staging was -1 before 9.35 and stays
        // -1: the pass-1 gate subsumes the old pass-3 exclusion
        // (source-pinned in stagingCallSiteAndShaderPins).
    }

    @Test public void blendAndNoMaterialSheerVisible() throws Exception {
        DrawablePrim p = prim();
        // BLEND records never stage a cutoff, whatever cutoff
        // value rides along (legacy authored byte, glTF 0.5
        // default): classificationCutoff is MASK-only.
        FaceMaterial[] blendFaces = {legacy(1, 200), gltf(2, 0.5f)};
        for (FaceMaterial fm : blendFaces) {
            assertEquals("BLEND sheer -> pass 2", 2,
                    mask(p, OPAQUE, true, false, false, fm, 2));
            assertEquals("BLEND pass 2 stages -1", -1.0f,
                    stagedMaskCutoff(fm, 2), 0.0f);
            assertEquals("BLEND pass 1 stages -1", -1.0f,
                    stagedMaskCutoff(fm, 1), 0.0f);
            for (double a : new double[]{0.05, 0.1, 0.2, 0.5}) {
                assertTrue("BLEND sheer a=" + a + " visible",
                        sheerVisible(1.0, a, stagedMaskCutoff(fm, 2)));
            }
        }
        // No material: sheer texture defeats all-255, pass 2,
        // no cutoff, 0.004 floor only.
        assertEquals("no-material sheer -> pass 2", 2,
                mask(p, OPAQUE, true, false, false, null, 2));
        assertEquals(-1.0f, stagedMaskCutoff(null, 2), 0.0f);
        assertTrue(sheerVisible(1.0, 0.05, stagedMaskCutoff(null, 2)));
        // Shiny synthesis (stored cutoff 0.5, mode 0) never stages.
        assertEquals(-1.0f,
                stagedMaskCutoff(FaceMaterial.fromShiny(2), 2), 0.0f);
        assertEquals(-1.0f,
                stagedMaskCutoff(FaceMaterial.fromShiny(2), 1), 0.0f);
    }

    // ---------- Materials OFF: BLEND record retention ----------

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
                UUID.fromString("99999999-8888-7777-6666-555555555554"));
        Field lf = SLObjectInfo.class.getDeclaredField("localID");
        lf.setAccessible(true);
        lf.setInt(obj, 4244);
        setField(obj, SLObjectInfo.class, "registeredMaterialIDs",
                Collections.emptySet());
        setField(obj, SLObjectInfo.class, "registeredLegacyMaterialIDs",
                Collections.emptySet());
        return obj;
    }

    @Test public void materialsOffBlendRetentionKeepsTE()
            throws Exception {
        UUID legacyID = UUID.fromString("cccccccc-0000-0000-0000-000000000010");
        UUID teTex = UUID.fromString("aaaaaaaa-0000-0000-0000-000000000010");
        Field rf = SLMaterialStore.class.getDeclaredField("resolved");
        rf.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentHashMap<UUID, SLMaterial> resolved =
                (ConcurrentHashMap<UUID, SLMaterial>) rf.get(SLMaterialStore.INSTANCE);
        Map<String, com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode> map =
                new HashMap<>();
        map.put("DiffuseAlphaMode", new LLSDInt(1)); // BLEND
        map.put("AlphaMaskCutoff", new LLSDInt(200));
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
            assertNotNull("Materials OFF retains BLEND record", fm);
            assertTrue(fm.fromLegacy);
            assertEquals(1, fm.alphaMode);
            // Retained for classification alone: TE diffuse and
            // tint untouched, and the record stages no cutoff.
            assertEquals(teTex, eff.getTextures().GetFace(0)
                    .getTextureID(eff.getTextures().getDefaultTexture()));
            assertEquals(-1.0f, stagedMaskCutoff(fm, 2), 0.0f);
        } finally {
            GlobalOptions.INSTANCE.getInstance().materialsEnabled = was;
            resolved.remove(legacyID);
        }
    }

    static String read(String rel) throws Exception {
        return new String(Files.readAllBytes(Paths.get("../" + rel)));
    }

    static int count(String haystack, String needle) {
        int n = 0;
        for (int i = haystack.indexOf(needle); i >= 0;
             i = haystack.indexOf(needle, i + needle.length())) {
            n++;
        }
        return n;
    }

    @Test public void stagingCallSiteAndShaderPins() throws Exception {
        String primJava = read("app/src/main/java/com/lumiyaviewer/lumiya/"
                + "render/drawable/DrawablePrim.java");
        // All three staging arms (Materials OFF classification,
        // ON glTF, ON legacy) stage through the pass-gated seam.
        // 9.77: fourth staging is the glow-source arm.
        assertEquals("five pass-gated cutoff stagings (9.95 caster arm)", 5,
                count(primJava, "classificationCutoff(draw, passMask)"));
        assertTrue("gate is pass 1 only",
                primJava.contains("passMask != 1"));
        // Auto-mask staging shape preserved (9.31 pin).
        assertTrue(primJava.contains("AlphaMaskPolicy.stagedCutoff(autoMask,"));
        String prim30 = read("app/src/main/assets/shaders/prim_30.fsh");
        assertTrue("rigged GL30 discard floor 0.004",
                prim30.contains("max(0.004, uAlphaCutoff)"));
        assertTrue(prim30.contains("base.a < 0.004"));
        String prim = read("app/src/main/assets/shaders/prim.fsh");
        // BUILD 9.79 pin update: HUD pass-3 floor is
        // staged 0.1 exactly; pass 2 stages 0.004.
        assertTrue("HUD floor staged 0.1, pass2 0.004 (9.79)",
                prim.contains("uAlphaFloor > 0.0 ? uAlphaFloor : 0.1"));
    }
}
