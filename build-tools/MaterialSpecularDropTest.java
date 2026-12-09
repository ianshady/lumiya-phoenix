import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import com.lumiyaviewer.lumiya.GlobalOptions;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectInfo;
import com.lumiyaviewer.lumiya.slproto.prims.GLTFMaterial;
import com.lumiyaviewer.lumiya.slproto.prims.GLTFMaterialStore;
import com.lumiyaviewer.lumiya.slproto.prims.PrimDrawParams;
import com.lumiyaviewer.lumiya.slproto.prims.PrimVolumeParams;
import com.lumiyaviewer.lumiya.slproto.textures.MutableSLTextureEntryFace;
import com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntry;
import com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntryFace;

/**
 * MATERIALS / SPECULAR -- INVERTED for BUILD 7.1 (2026-12-08).
 *
 * This test began as the audit demonstration of the 6.9 defect
 * (Nessa: "there is no shiny effects seen in the 3d view"): the
 * PBR quantities died at application and the shaders had no
 * specular term. Build 7.1 inverts every assertion, through the
 * REAL application path (SLObjectInfo.withMaterials +
 * GLTFMaterialStore):
 *
 *  1. The same fully specified PBR material is seeded as
 *     resolved: metallic 1.0, roughness 0.05, MR / normal /
 *     emissive textures + emissive factor, base colour.
 *  2. CONTROL (unchanged): the base-colour texture crosses.
 *  3. FIX: the quantities now land -- PrimDrawParams
 *     .faceMaterial(0) carries metallic, roughness, the MR /
 *     normal / emissive texture IDs and doubleSided.
 *  4. SHADER SIDE (inverted): the prim fragment shaders now
 *     carry the material stage (uMatMode, extra samplers, a
 *     specular term); water.fsh is no longer the tree's only
 *     specular-bearing shader.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class MaterialSpecularDropTest {

    /* BUILD 7.6: the materials toggle defaults OFF now (F2);
     * this suite exercises the ON application path, so it
     * enables the toggle explicitly instead of relying on the
     * pre-7.6 default. */
    @org.junit.Before
    public void enableMaterials() {
        GlobalOptions.INSTANCE.getInstance().materialsEnabled = true;
    }

    static final UUID MAT_ID = UUID.fromString("11111111-2222-3333-4444-555555555555");
    static final UUID BASE_TEX = UUID.fromString("aaaaaaaa-0000-0000-0000-000000000001");
    static final UUID MR_TEX = UUID.fromString("aaaaaaaa-0000-0000-0000-000000000002");
    static final UUID NORMAL_TEX = UUID.fromString("aaaaaaaa-0000-0000-0000-000000000003");
    static final UUID EMISSIVE_TEX = UUID.fromString("aaaaaaaa-0000-0000-0000-000000000004");
    static final UUID TE_TEX = UUID.fromString("aaaaaaaa-0000-0000-0000-000000000005");

    @SuppressWarnings("unchecked")
    static ConcurrentHashMap<UUID, GLTFMaterial> resolvedMap() throws Exception {
        Field f = GLTFMaterialStore.class.getDeclaredField("resolved");
        f.setAccessible(true);
        return (ConcurrentHashMap<UUID, GLTFMaterial>) f.get(GLTFMaterialStore.INSTANCE);
    }

    static void makeStoreHermetic() throws Exception {
        Field f = GLTFMaterialStore.class.getDeclaredField("userManager");
        f.setAccessible(true);
        f.set(GLTFMaterialStore.INSTANCE, null);
        resolvedMap().clear();
    }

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

    static PrimDrawParams rawParams() {
        SLTextureEntryFace f = face(0x00FFFFFF, TE_TEX); // stored alpha 0x00 == opaque, white
        SLTextureEntryFace[] faces = new SLTextureEntryFace[32];
        for (int i = 0; i < 32; i++) faces[i] = f;
        SLTextureEntry te = SLTextureEntry.create(f, faces);
        PrimVolumeParams volume = new PrimVolumeParams();
        HashMap<Integer, UUID> map = new HashMap<>();
        map.put(Integer.valueOf(0), MAT_ID);
        volume.RenderMaterialIDs = map;
        return new PrimDrawParams(volume, te);
    }

    static SLObjectInfo bareObject() throws Exception {
        sun.misc.Unsafe unsafe;
        Field uf = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
        uf.setAccessible(true);
        unsafe = (sun.misc.Unsafe) uf.get(null);
        SLObjectInfo obj = (SLObjectInfo) unsafe.allocateInstance(
                com.lumiyaviewer.lumiya.slproto.objects.SLObjectPrimInfo.class);
        Field ufld = SLObjectInfo.class.getDeclaredField("uuid");
        ufld.setAccessible(true);
        ufld.set(obj, UUID.fromString("99999999-8888-7777-6666-555555555555"));
        Field lf = SLObjectInfo.class.getDeclaredField("localID");
        lf.setAccessible(true);
        lf.setInt(obj, 4242);
        Field rf = SLObjectInfo.class.getDeclaredField("registeredMaterialIDs");
        rf.setAccessible(true);
        rf.set(obj, java.util.Collections.emptySet());
        return obj;
    }

    static PrimDrawParams applyMaterials(SLObjectInfo obj, PrimDrawParams raw) throws Exception {
        Method m = SLObjectInfo.class.getDeclaredMethod("withMaterials", PrimDrawParams.class);
        m.setAccessible(true);
        return (PrimDrawParams) m.invoke(obj, raw);
    }

    @Test
    public void pbrSpecularQuantitiesCarriedPastApplication() throws Exception {
        makeStoreHermetic();
        GLTFMaterial mat = new GLTFMaterial();
        mat.setBaseColorTexture(BASE_TEX);
        mat.setHasBaseColorTexture(true);
        float[] bcf = mat.getBaseColorFactor();
        bcf[0] = 0.9f; bcf[1] = 0.9f; bcf[2] = 0.9f; bcf[3] = 1.0f;
        mat.setHasBaseColorFactor(true);
        mat.setMetallicFactor(1.0f);
        mat.setHasMetallicFactor(true);
        mat.setRoughnessFactor(0.05f);
        mat.setHasRoughnessFactor(true);
        mat.setMetallicRoughnessTexture(MR_TEX);
        mat.setNormalTexture(NORMAL_TEX);
        mat.setEmissiveTexture(EMISSIVE_TEX);
        float[] ef = mat.getEmissiveFactor();
        ef[0] = 1.0f; ef[1] = 0.25f; ef[2] = 0.0f;
        mat.setHasEmissiveFactor(true);
        mat.setAlphaMode(GLTFMaterial.ALPHA_MODE_OPAQUE);
        mat.setHasAlphaMode(true);
        mat.setDoubleSided(true);
        mat.setHasDoubleSided(true);
        resolvedMap().put(MAT_ID, mat);

        PrimDrawParams effective = applyMaterials(bareObject(), rawParams());
        SLTextureEntryFace face0 = effective.getTextures().GetFace(0);
        assertNotNull("effective face 0", face0);
        SLTextureEntryFace dflt = effective.getTextures().getDefaultTexture();

        // CONTROL (unchanged from the audit test): base colour
        // crossed -- the application path ran.
        assertEquals("base-colour texture must cross (control)",
                BASE_TEX, face0.getTextureID(dflt));
        System.out.println("SPEC-FIX control: base colour crossed, face tex = " + face0.getTextureID(dflt));

        // FIX: the quantities land in the per-face record.
        com.lumiyaviewer.lumiya.slproto.prims.FaceMaterial fm = effective.faceMaterial(0);
        assertNotNull("faceMaterial(0) must exist after application", fm);
        assertTrue("record is PBR", fm.pbr);
        assertEquals("metallic lands", 1.0f, fm.metallicFactor, 0.0f);
        assertEquals("roughness lands", 0.05f, fm.roughnessFactor, 0.0f);
        assertEquals("MR texture lands", MR_TEX, fm.metallicRoughnessTexture);
        assertEquals("normal texture lands", NORMAL_TEX, fm.normalTexture);
        assertEquals("emissive texture lands", EMISSIVE_TEX, fm.emissiveTexture);
        assertEquals("emissive factor lands", 0.25f, fm.emissiveFactor[1], 0.0f);
        assertTrue("doubleSided lands", fm.doubleSided);
        System.out.println("SPEC-FIX: metallic/roughness/MR/normal/emissive all carried in faceMaterial(0)");

        // The TE face itself still names only the base texture --
        // the material maps travel in the record, not the TE.
        SLTextureEntry te = effective.getTextures();
        for (int i = 0; i < 32; i++) {
            SLTextureEntryFace fi = te.GetFace(i);
            if (fi == null) continue;
            UUID t = fi.getTextureID(dflt);
            assertFalse("MR texture must not leak into TE face " + i, MR_TEX.equals(t));
            assertFalse("normal texture must not leak into TE face " + i, NORMAL_TEX.equals(t));
            assertFalse("emissive texture must not leak into TE face " + i, EMISSIVE_TEX.equals(t));
        }
        System.out.println("SPEC-FIX: TE faces unchanged in shape; maps travel in the record only");
    }

    // BUILD 7.5 -- FULL STAGE ON ALL FOUR FRAGMENTS (was: 7.1
    // full-stage pin, 7.3 parked pin, 7.4 split pin). The
    // PBR-rescue ladder convicted the ES3 link failure as the
    // LightDiffuseDir precision defect, not a shader
    // construct; the corrected pair is device-proven to
    // compile and link (7.6-diag run), so build 7.5 ships the
    // material stage on the ES3 fragments again and this
    // assertion returns to its 7.1/7.2 shape. The Java-side
    // SPEC-FIX test above is unchanged and still proves the
    // quantities reach faceMaterial(0).
    @Test
    public void shippedShadersContainTheMaterialStage() throws Exception {
        File dir = new File("/home/hatch/workspace/lumiya-port-line/app/src/main/assets/shaders");
        String[] primShaders = {"prim.fsh", "prim_opaque.fsh",
                "prim_30.fsh", "prim_opaque_30.fsh"};
        for (String name : primShaders) {
            String src = new String(Files.readAllBytes(new File(dir, name).toPath()),
                    StandardCharsets.UTF_8).toLowerCase();
            assertTrue(name + " must carry the material stage (uMatMode)",
                    src.contains("umatmode"));
            assertTrue(name + " must sample the material maps",
                    src.contains("smrtexture") && src.contains("snormaltexture")
                            && src.contains("semissivetexture"));
            assertTrue(name + " must keep the classic branch",
                    src.contains("vlightcolor"));
            System.out.println("SPEC-FIX shader: " + name + " -- material stage present, classic branch kept");
        }
        // water.fsh keeps its own specular (unchanged).
        String water = new String(Files.readAllBytes(new File(dir, "water.fsh").toPath()),
                StandardCharsets.UTF_8).toLowerCase();
        assertTrue("water.fsh still has its specular", water.contains("specular"));
        System.out.println("SPEC-FIX shader: water.fsh specular intact");
    }
}
