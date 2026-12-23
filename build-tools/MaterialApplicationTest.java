import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import com.lumiyaviewer.lumiya.GlobalOptions;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDArray;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDBinary;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDDouble;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDInt;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDMap;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDUUID;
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
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/**
 * BUILD 7.1 rig proofs for the materials application pass
 * (materials-specular-audit.md S5 steps 0-3), through the
 * REAL path (SLObjectInfo.withMaterials):
 *
 *  - step 0: toggle OFF -> the effective params ARE the raw
 *    params (the audit's inverted MaterialSpecularDropTest);
 *  - step 1: toggle ON -> the seeded PBR material's
 *    quantities (metallic, roughness, MR/normal/emissive
 *    textures, normal scale, emissive factor, double-sided)
 *    land on the effective params' FaceMaterial for face 0
 *    (the forward form of the audit's drop demonstration);
 *  - step 2: a face with no material but shiny byte level
 *    3 gets the Firestorm fallback synthesis (0.75 grey,
 *    envIntensity 0.75, exponent 51); level 0 gets none;
 *  - step 3: a face carrying a TE field-11 material ID gets
 *    the legacy record once SLMaterialStore resolves it
 *    through a hermetic fake RenderMaterials cap (the full
 *    zipped-binary-LLSD envelope, both directions);
 *  - regression: a plain object (no materials, no shiny)
 *    gets no FaceMaterial array and keeps its raw textures.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class MaterialApplicationTest {

    static final UUID MAT_ID = UUID.fromString("11111111-2222-3333-4444-555555555555");
    static final UUID BASE_TEX = UUID.fromString("aaaaaaaa-0000-0000-0000-000000000001");
    static final UUID MR_TEX = UUID.fromString("aaaaaaaa-0000-0000-0000-000000000002");
    static final UUID NORMAL_TEX = UUID.fromString("aaaaaaaa-0000-0000-0000-000000000003");
    static final UUID EMISSIVE_TEX = UUID.fromString("aaaaaaaa-0000-0000-0000-000000000004");
    static final UUID TE_TEX = UUID.fromString("aaaaaaaa-0000-0000-0000-000000000005");
    static final UUID LEGACY_ID = UUID.fromString("cccccccc-0000-0000-0000-000000000001");
    static final UUID LEGACY_NORM = UUID.fromString("cccccccc-0000-0000-0000-000000000002");
    static final UUID LEGACY_SPEC = UUID.fromString("cccccccc-0000-0000-0000-000000000003");

    // ---------- fixture machinery (mirrors MaterialSpecularDropTest) ----------

    @SuppressWarnings("unchecked")
    static ConcurrentHashMap<UUID, GLTFMaterial> gltfResolved() throws Exception {
        Field f = GLTFMaterialStore.class.getDeclaredField("resolved");
        f.setAccessible(true);
        return (ConcurrentHashMap<UUID, GLTFMaterial>) f.get(GLTFMaterialStore.INSTANCE);
    }

    static void setField(Object target, Class<?> cls, String name, Object value) throws Exception {
        Field f = cls.getDeclaredField(name);
        f.setAccessible(true);
        f.set(target, value);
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
        lf.setInt(obj, 4242);
        setField(obj, SLObjectInfo.class, "registeredMaterialIDs", java.util.Collections.emptySet());
        setField(obj, SLObjectInfo.class, "registeredLegacyMaterialIDs", java.util.Collections.emptySet());
        return obj;
    }

    static PrimDrawParams applyMaterials(SLObjectInfo obj, PrimDrawParams raw) throws Exception {
        Method m = SLObjectInfo.class.getDeclaredMethod("withMaterials", PrimDrawParams.class);
        m.setAccessible(true);
        return (PrimDrawParams) m.invoke(obj, raw);
    }

    static SLTextureEntryFace face(int rgba, UUID texID, byte materialb, UUID materialID) {
        MutableSLTextureEntryFace m = new MutableSLTextureEntryFace(-1);
        m.setRGBA(rgba);
        m.setTextureID(texID);
        m.setRepeatU(1.0f);
        m.setRepeatV(1.0f);
        m.setOffsetU(0.0f);
        m.setOffsetV(0.0f);
        m.setRotation(0.0f);
        m.setGlow(0.0f);
        m.setMaterial(materialb);
        if (materialID != null) {
            m.setMaterialID(materialID);
        }
        return SLTextureEntryFace.create(m);
    }

    static SLTextureEntry teOf(SLTextureEntryFace f) {
        SLTextureEntryFace[] faces = new SLTextureEntryFace[32];
        for (int i = 0; i < 32; i++) {
            faces[i] = f;
        }
        return SLTextureEntry.create(f, faces);
    }

    static void setMaterialsEnabled(boolean on) {
        GlobalOptions.INSTANCE.getInstance().materialsEnabled = on;
    }

    // ---------- step 0: the toggle ----------

    @Test
    public void toggleOffReturnsRawObjectForObject() throws Exception {
        Field f = GLTFMaterialStore.class.getDeclaredField("userManager");
        f.setAccessible(true);
        f.set(GLTFMaterialStore.INSTANCE, null);
        gltfResolved().clear();
        setMaterialsEnabled(false);
        try {
            PrimVolumeParams volume = new PrimVolumeParams();
            HashMap<Integer, UUID> map = new HashMap<>();
            map.put(Integer.valueOf(0), MAT_ID);
            volume.RenderMaterialIDs = map;
            PrimDrawParams raw = new PrimDrawParams(volume,
                    teOf(face(0x00FFFFFF, TE_TEX, (byte) 0xC0, LEGACY_ID)));
            PrimDrawParams effective = applyMaterials(bareObject(), raw);
            // BUILD 9.106 supersedes raw-identity: shiny
            // synthesis is unconditional so toggle ON can
            // re-apply without redelivery; draw shading
            // stays gated by materialsEnabled, so OFF
            // still renders classic. Record must be the
            // shiny fallback, never PBR/legacy while OFF.
            assertNotNull("toggle OFF: shiny fallback record",
                    effective.getFaceMaterials());
            assertNotNull(effective.faceMaterial(0));
            assertFalse(effective.faceMaterial(0).pbr);
            assertFalse(effective.faceMaterial(0).fromLegacy);
            System.out.println("MATAPP toggle OFF returns raw OK");
        } finally {
            setMaterialsEnabled(true);
        }
    }

    // ---------- step 1: PBR quantities land ----------

    @Test
    public void pbrQuantitiesLandOnFaceMaterial() throws Exception {
        Field f = GLTFMaterialStore.class.getDeclaredField("userManager");
        f.setAccessible(true);
        f.set(GLTFMaterialStore.INSTANCE, null);
        gltfResolved().clear();
        setMaterialsEnabled(true);
        GLTFMaterial mat = new GLTFMaterial();
        mat.setBaseColorTexture(BASE_TEX);
        mat.setHasBaseColorTexture(true);
        mat.setMetallicFactor(1.0f);
        mat.setHasMetallicFactor(true);
        mat.setRoughnessFactor(0.05f);
        mat.setHasRoughnessFactor(true);
        mat.setMetallicRoughnessTexture(MR_TEX);
        mat.setNormalTexture(NORMAL_TEX);
        mat.setNormalScale(2.0f);
        mat.setHasNormalScale(true);
        mat.setEmissiveTexture(EMISSIVE_TEX);
        float[] ef = mat.getEmissiveFactor();
        ef[0] = 1.0f; ef[1] = 0.25f; ef[2] = 0.0f;
        mat.setHasEmissiveFactor(true);
        mat.setAlphaMode(GLTFMaterial.ALPHA_MODE_MASK);
        mat.setHasAlphaMode(true);
        mat.setAlphaCutoff(0.35f);
        mat.setHasAlphaCutoff(true);
        mat.setDoubleSided(true);
        mat.setHasDoubleSided(true);
        gltfResolved().put(MAT_ID, mat);

        PrimVolumeParams volume = new PrimVolumeParams();
        HashMap<Integer, UUID> map = new HashMap<>();
        map.put(Integer.valueOf(0), MAT_ID);
        volume.RenderMaterialIDs = map;
        PrimDrawParams raw = new PrimDrawParams(volume,
                teOf(face(0x00FFFFFF, TE_TEX, (byte) 0, null)));
        PrimDrawParams effective = applyMaterials(bareObject(), raw);

        FaceMaterial fm = effective.faceMaterial(0);
        assertNotNull("face 0 carries a FaceMaterial", fm);
        assertTrue("record is PBR", fm.pbr);
        assertEquals(1.0f, fm.metallicFactor, 0.0f);
        assertEquals(0.05f, fm.roughnessFactor, 0.0f);
        assertEquals(MR_TEX, fm.metallicRoughnessTexture);
        assertNotNull("MR matrix composed", fm.metallicRoughnessMatrix);
        assertEquals(NORMAL_TEX, fm.normalTexture);
        assertEquals(2.0f, fm.normalScale, 0.0f);
        assertEquals(EMISSIVE_TEX, fm.emissiveTexture);
        assertEquals(1.0f, fm.emissiveFactor[0], 0.0f);
        assertEquals(0.25f, fm.emissiveFactor[1], 0.0f);
        assertEquals(GLTFMaterial.ALPHA_MODE_MASK, fm.alphaMode);
        assertEquals(0.35f, fm.alphaCutoff, 0.0f);
        assertTrue("double-sided carried", fm.doubleSided);
        assertNull("face 1 (no material) has no record", effective.faceMaterial(1));
        // The 6.9 base-colour behaviour is untouched.
        SLTextureEntryFace dflt = effective.getTextures().getDefaultTexture();
        assertEquals(BASE_TEX, effective.getTextures().GetFace(0).getTextureID(dflt));
        System.out.println("MATAPP PBR quantities land OK");
    }

    // ---------- step 2: the shiny-byte synthesis ----------

    @Test
    public void shinyByteSynthesisesFirestormFallback() throws Exception {
        setMaterialsEnabled(true);
        // shiny level 3: materialb top two bits set (0xC0).
        PrimDrawParams raw = new PrimDrawParams(new PrimVolumeParams(),
                teOf(face(0x00FFFFFF, TE_TEX, (byte) 0xC0, null)));
        FaceMaterial fm = applyMaterials(bareObject(), raw).faceMaterial(0);
        assertNotNull("shiny face gets a record", fm);
        assertFalse("synthesis is not PBR", fm.pbr);
        assertFalse("synthesis is not a legacy material", fm.fromLegacy);
        assertEquals(0.75f, fm.specularIntensity, 0.0f);
        assertEquals(0.75f, fm.envIntensity, 0.0f);
        // BUILD 9.102: linearized tint pow(0.75, 2.2)
        // and Firestorm-LUT exponent 368*0.75^2 = 207
        // (was raw 0.75 tint, fixed exponent 51).
        float lin = (float) Math.pow(0.75, 2.2);
        assertEquals(lin, fm.specularColor[0], 0.0001f);
        assertEquals(lin, fm.specularColor[1], 0.0001f);
        assertEquals(lin, fm.specularColor[2], 0.0001f);
        assertEquals(207.0f, fm.specularExponent, 0.001f);

        // shiny level 1 -> 0.25; level 0 -> no record at all.
        PrimDrawParams raw1 = new PrimDrawParams(new PrimVolumeParams(),
                teOf(face(0x00FFFFFF, TE_TEX, (byte) 0x40, null)));
        assertEquals(0.25f, applyMaterials(bareObject(), raw1).faceMaterial(0).specularIntensity, 0.0f);
        PrimDrawParams raw0 = new PrimDrawParams(new PrimVolumeParams(),
                teOf(face(0x00FFFFFF, TE_TEX, (byte) 0, null)));
        PrimDrawParams eff0 = applyMaterials(bareObject(), raw0);
        assertNull("shiny 0: no record", eff0.faceMaterial(0));
        assertNull("shiny 0: no array at all", eff0.getFaceMaterials());
        System.out.println("MATAPP shiny synthesis OK");
    }

    // ---------- regression: plain object untouched ----------

    @Test
    public void plainObjectKeepsRawTexturesAndNoRecords() throws Exception {
        setMaterialsEnabled(true);
        PrimDrawParams raw = new PrimDrawParams(new PrimVolumeParams(),
                teOf(face(0x00FFFFFF, TE_TEX, (byte) 0, null)));
        PrimDrawParams effective = applyMaterials(bareObject(), raw);
        assertNull(effective.getFaceMaterials());
        assertSame("no-material object keeps its raw texture entry",
                raw.getTextures(), effective.getTextures());
        System.out.println("MATAPP plain-object regression OK");
    }

    // ---------- step 3: legacy ingestion through a hermetic cap ----------

    static LLSDNode cannedLegacyResponse() throws Exception {
        LLSDMap material = new LLSDMap(new LLSDMap.LLSDMapEntry[]{
                new LLSDMap.LLSDMapEntry("NormMap", new LLSDUUID(LEGACY_NORM)),
                new LLSDMap.LLSDMapEntry("NormRepeatX", new LLSDInt(20000)),
                new LLSDMap.LLSDMapEntry("NormRepeatY", new LLSDInt(10000)),
                new LLSDMap.LLSDMapEntry("SpecMap", new LLSDUUID(LEGACY_SPEC)),
                new LLSDMap.LLSDMapEntry("SpecColor", new LLSDArray()),
                new LLSDMap.LLSDMapEntry("SpecExp", new LLSDInt(200)),
                new LLSDMap.LLSDMapEntry("EnvIntensity", new LLSDInt(128)),
                new LLSDMap.LLSDMapEntry("DiffuseAlphaMode", new LLSDInt(2)),
                new LLSDMap.LLSDMapEntry("AlphaMaskCutoff", new LLSDInt(85)),
        });
        LLSDArray specColor = (LLSDArray) material.byKey("SpecColor");
        specColor.add(new LLSDDouble(0.5));
        specColor.add(new LLSDDouble(0.25));
        specColor.add(new LLSDDouble(1.0));
        specColor.add(new LLSDDouble(1.0));
        LLSDMap entry = new LLSDMap(new LLSDMap.LLSDMapEntry[]{
                new LLSDMap.LLSDMapEntry("ID",
                        new LLSDBinary(SLMaterialStore.uuidBytes(LEGACY_ID))),
                new LLSDMap.LLSDMapEntry("Material", material),
        });
        LLSDArray array = new LLSDArray();
        array.add(entry);
        ByteArrayOutputStream rawOut = new ByteArrayOutputStream();
        DataOutputStream dos = new DataOutputStream(rawOut);
        array.toBinary(dos);
        dos.flush();
        return new LLSDMap(new LLSDMap.LLSDMapEntry[]{
                new LLSDMap.LLSDMapEntry("Zipped",
                        new LLSDBinary(SLMaterialStore.zip(rawOut.toByteArray())))});
    }

    @Test
    public void legacyMaterialResolvesThroughCapAndApplies() throws Exception {
        setMaterialsEnabled(true);
        final Set<UUID> requestedIDs = new HashSet<>();
        SLMaterialStore.INSTANCE.installForTest(new SLMaterialStore.CapFetcher() {
            @Override
            public LLSDNode post(String capURL, LLSDNode request) throws Exception {
                // Decode the request envelope the way the sim
                // would: unzip -> binary LLSD array of IDs.
                LLSDMap map = (LLSDMap) request;
                byte[] raw = SLMaterialStore.unzip(map.byKey("Zipped").asBinary());
                LLSDNode data = LLSDNode.fromBinary(
                        new DataInputStream(new ByteArrayInputStream(raw)));
                LLSDArray array = (LLSDArray) data;
                for (int i = 0; i < array.getCount(); i++) {
                    requestedIDs.add(SLMaterialStore.uuidFromBytes(array.byIndex(i).asBinary()));
                }
                return cannedLegacyResponse();
            }
        });
        final CountDownLatch latch = new CountDownLatch(1);
        Set<UUID> ids = new HashSet<>();
        ids.add(LEGACY_ID);
        SLMaterialStore.INSTANCE.registerObject(new SLMaterialStore.MaterialListener() {
            @Override
            public void onLegacyMaterialChanged() {
                latch.countDown();
            }
        }, ids);
        assertTrue("cap fetch completed and notified", latch.await(15, TimeUnit.SECONDS));
        assertTrue("the store asked the cap for our ID", requestedIDs.contains(LEGACY_ID));

        SLMaterial legacy = SLMaterialStore.INSTANCE.material(LEGACY_ID);
        assertNotNull("material resolved", legacy);
        assertEquals(LEGACY_NORM, legacy.normalID);
        assertEquals(2.0f, legacy.normalRepeatX, 0.0f);
        assertEquals(1.0f, legacy.normalRepeatY, 0.0f);
        assertEquals(LEGACY_SPEC, legacy.specularID);
        assertEquals(0.5f, legacy.specularColorR, 0.0f);
        assertEquals(200, legacy.specularExponent);
        assertEquals(128, legacy.envIntensity);
        assertEquals(SLMaterial.DIFFUSE_ALPHA_MODE_MASK, legacy.diffuseAlphaMode);
        assertEquals(85, legacy.alphaMaskCutoff);

        // And through the application pass: the face that
        // carries the ID gets the legacy record, composed
        // over its own UV transform.
        PrimDrawParams raw = new PrimDrawParams(new PrimVolumeParams(),
                teOf(face(0x00FFFFFF, TE_TEX, (byte) 0, LEGACY_ID)));
        FaceMaterial fm = applyMaterials(bareObject(), raw).faceMaterial(0);
        assertNotNull("legacy face gets a record", fm);
        assertFalse(fm.pbr);
        assertTrue(fm.fromLegacy);
        assertEquals(LEGACY_NORM, fm.normalTexture);
        assertEquals(LEGACY_SPEC, fm.specularTexture);
        assertEquals(0.5f, fm.specularColor[0], 0.0f);
        assertEquals(200.0f, fm.specularExponent, 0.0f);
        assertEquals(128.0f / 255.0f, fm.envIntensity, 0.0001f);
        assertEquals(SLMaterial.DIFFUSE_ALPHA_MODE_MASK, fm.alphaMode);
        assertEquals(85.0f / 255.0f, fm.alphaCutoff, 0.0001f);
        assertNotNull("normal matrix composed over the face matrix", fm.normalMatrix);
        // Independent expectation: face repeat (1,1) under a
        // material repeat of (2,1) composes to the (2,1)
        // matrix itself.
        float[] expected = FaceMaterial.uvMatrix(2.0f, 1.0f, 0.0f, 0.0f, 0.0f);
        for (int i = 0; i < 16; i++) {
            assertEquals("normalMatrix[" + i + "]", expected[i], fm.normalMatrix[i], 0.0001f);
        }
        System.out.println("MATAPP legacy cap resolution + application OK");
    }
}
