import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.google.common.cache.Cache;
import com.lumiyaviewer.lumiya.GlobalOptions;
import com.lumiyaviewer.lumiya.render.DrawableObject;
import com.lumiyaviewer.lumiya.render.DrawableStore;
import com.lumiyaviewer.lumiya.render.drawable.DrawableGeometry;
import com.lumiyaviewer.lumiya.render.drawable.DrawablePrim;
import com.lumiyaviewer.lumiya.render.glres.GLSyncLoadQueue;
import com.lumiyaviewer.lumiya.render.spatial.DrawListPrimEntry;
import com.lumiyaviewer.lumiya.res.ResourceMemoryCache;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDArray;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDBinary;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDDouble;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDInt;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDMap;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDUUID;
import com.lumiyaviewer.lumiya.slproto.mesh.MeshData;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectInfo;
import com.lumiyaviewer.lumiya.slproto.prims.FaceMaterial;
import com.lumiyaviewer.lumiya.slproto.prims.GLTFMaterial;
import com.lumiyaviewer.lumiya.slproto.prims.GLTFMaterialStore;
import com.lumiyaviewer.lumiya.slproto.prims.PrimDrawParams;
import com.lumiyaviewer.lumiya.slproto.prims.PrimVolumeParams;
import com.lumiyaviewer.lumiya.slproto.prims.SLMaterialStore;
import com.lumiyaviewer.lumiya.slproto.textures.MutableSLTextureEntryFace;
import com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntry;
import com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntryFace;
import com.lumiyaviewer.lumiya.slproto.types.Vector3Array;
import com.lumiyaviewer.lumiya.utils.LinkedTreeNode;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import sun.misc.Unsafe;

/**
 * BUILD 7.6 rig proof for F1 (build7.5-draw-audit.md): material
 * DELIVERY. PrimDrawParams.equals/hashCode ignore faceMaterials,
 * so on build 7.5 a material that changed nothing else could
 * never reach a DrawablePrim: the store pokes gated on equals(),
 * the full-parse interning restored the material-less pooled
 * twin, and PrimCache served the first-built material-less
 * drawable for the equal key forever.
 *
 * Fixture: one object whose face 0 carries a legacy material ID
 * (TE field 11) and whose face 1 carries a base-colour-less PBR
 * material ID (RenderMaterialIDs) -- metallic/roughness only,
 * no base-colour texture or tint, so the gltfFace rewrite is
 * value-identical and the delivered params stay equals() to the
 * first-build params. That equality is the trap condition, and
 * every delivery below is asserted to happen DESPITE it.
 *
 * Sequence: first build with both stores empty (legacy record
 * absent, PBR placeholder record present since 9.103 D1, a
 * DrawablePrim built and cached); land the PBR
 * asset and fire the GLTF poke (delivery + cache invalidation
 * + record on face 1); land the legacy asset through the real
 * RenderMaterials cap path so the store itself fires the legacy
 * poke (delivery + invalidation + record on face 0); re-fire a
 * poke with nothing changed (no churn -- the field instance is
 * untouched); recreation case (a fresh DrawableObject created
 * from getPrimDrawParams() receives a record-carrying prim).
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class MaterialDeliveryTest {

    static final String SLEEVES =
            "/home/hatch/workspace/lumiya-rebuild-work/harness/assets-probe/f22e8315-bf35-a90f-398a-7859f40305ac.mesh";

    static final UUID PBR_ID = UUID.fromString("bbbbbbbb-0000-0000-0000-000000000001");
    static final UUID LEGACY_ID = UUID.fromString("cccccccc-0000-0000-0000-000000000001");
    static final UUID LEGACY_NORM = UUID.fromString("cccccccc-0000-0000-0000-000000000002");
    static final UUID LEGACY_SPEC = UUID.fromString("cccccccc-0000-0000-0000-000000000003");
    static final UUID TE_TEX = UUID.fromString("aaaaaaaa-0000-0000-0000-000000000005");

    // ---------- fixture machinery (MaterialApplicationTest idiom) ----------

    static Unsafe unsafe() throws Exception {
        Field f = Unsafe.class.getDeclaredField("theUnsafe");
        f.setAccessible(true);
        return (Unsafe) f.get(null);
    }

    static void setField(Object target, Class<?> cls, String name, Object value) throws Exception {
        Field f = cls.getDeclaredField(name);
        f.setAccessible(true);
        f.set(target, value);
    }

    static Object getField(Object target, Class<?> cls, String name) throws Exception {
        Field f = cls.getDeclaredField(name);
        f.setAccessible(true);
        return f.get(target);
    }

    @SuppressWarnings("unchecked")
    static ConcurrentHashMap<UUID, GLTFMaterial> gltfResolved() throws Exception {
        Field f = GLTFMaterialStore.class.getDeclaredField("resolved");
        f.setAccessible(true);
        return (ConcurrentHashMap<UUID, GLTFMaterial>) f.get(GLTFMaterialStore.INSTANCE);
    }

    @SuppressWarnings("unchecked")
    static Cache<Object, Object> finalResults(Object cache) throws Exception {
        Field f = ResourceMemoryCache.class.getDeclaredField("finalResults");
        f.setAccessible(true);
        return (Cache<Object, Object>) f.get(cache);
    }

    static SLObjectInfo bareObject() throws Exception {
        SLObjectInfo obj = (SLObjectInfo) unsafe().allocateInstance(
                com.lumiyaviewer.lumiya.slproto.objects.SLObjectPrimInfo.class);
        setField(obj, SLObjectInfo.class, "uuid",
                UUID.fromString("99999999-8888-7777-6666-555555555555"));
        Field lf = SLObjectInfo.class.getDeclaredField("localID");
        lf.setAccessible(true);
        lf.setInt(obj, 4243);
        setField(obj, SLObjectInfo.class, "registeredMaterialIDs", Collections.emptySet());
        setField(obj, SLObjectInfo.class, "registeredLegacyMaterialIDs", Collections.emptySet());
        // The fields DrawableObject's constructor and the bakes
        // resolver touch, which Unsafe allocation leaves null.
        setField(obj, SLObjectInfo.class, "objectCoords", new Vector3Array(4));
        setField(obj, SLObjectInfo.class, "treeNode", new LinkedTreeNode<SLObjectInfo>(obj));
        return obj;
    }

    static PrimDrawParams applyMaterials(SLObjectInfo obj, PrimDrawParams raw) throws Exception {
        Method m = SLObjectInfo.class.getDeclaredMethod("withMaterials", PrimDrawParams.class);
        m.setAccessible(true);
        return (PrimDrawParams) m.invoke(obj, raw);
    }

    static SLTextureEntryFace face(UUID texID, UUID materialID) {
        MutableSLTextureEntryFace m = new MutableSLTextureEntryFace(-1);
        m.setRGBA(0x00FFFFFF);
        m.setTextureID(texID);
        m.setRepeatU(1.0f);
        m.setRepeatV(1.0f);
        m.setOffsetU(0.0f);
        m.setOffsetV(0.0f);
        m.setRotation(0.0f);
        m.setGlow(0.0f);
        m.setMaterial((byte) 0);
        if (materialID != null) {
            m.setMaterialID(materialID);
        }
        return SLTextureEntryFace.create(m);
    }

    /** TE: face 0 carries the legacy ID; every other face plain. */
    static SLTextureEntry textureEntry() {
        SLTextureEntryFace plain = face(TE_TEX, null);
        SLTextureEntryFace[] faces = new SLTextureEntryFace[32];
        for (int i = 0; i < 32; i++) {
            faces[i] = plain;
        }
        faces[0] = face(TE_TEX, LEGACY_ID);
        return SLTextureEntry.create(plain, faces);
    }

    static PrimDrawParams rawParams() {
        PrimVolumeParams volume = new PrimVolumeParams();
        HashMap<Integer, UUID> map = new HashMap<>();
        map.put(Integer.valueOf(1), PBR_ID);
        volume.RenderMaterialIDs = map;
        return new PrimDrawParams(volume, textureEntry());
    }

    static DrawableStore newStore() {
        return new DrawableStore(new GLSyncLoadQueue(), true, 100, false, 100, new Object());
    }

    /** The FaceMaterial a built DrawablePrim holds for a TE face, or null. */
    static FaceMaterial primRecord(DrawablePrim prim, DrawableGeometry geometry, int teFace)
            throws Exception {
        Object single = getField(prim, DrawablePrim.class, "singleFaceMaterialDraw");
        if (single != null) {
            return (FaceMaterial) getField(single, single.getClass(), "material");
        }
        Object[] draws = (Object[]) getField(prim, DrawablePrim.class, "faceMaterialDraws");
        if (draws == null) {
            return null;
        }
        for (int j = 0; j < draws.length; j++) {
            if (geometry.getFaceID(j) == teFace) {
                return draws[j] == null ? null
                        : (FaceMaterial) getField(draws[j], draws[j].getClass(), "material");
            }
        }
        fail("geometry has no face with TE face id " + teFace);
        return null;
    }

    interface Condition {
        boolean met() throws Exception;
    }

    static void waitFor(String what, Condition c) throws Exception {
        long deadline = System.currentTimeMillis() + 15000;
        while (System.currentTimeMillis() < deadline) {
            if (c.met()) {
                return;
            }
            Thread.sleep(50);
        }
        fail("timed out waiting for: " + what);
    }

    // ---------- cap responses (MaterialApplicationTest's envelope) ----------

    static LLSDNode emptyLegacyResponse() throws Exception {
        LLSDArray array = new LLSDArray();
        ByteArrayOutputStream rawOut = new ByteArrayOutputStream();
        DataOutputStream dos = new DataOutputStream(rawOut);
        array.toBinary(dos);
        dos.flush();
        return new LLSDMap(new LLSDMap.LLSDMapEntry[]{
                new LLSDMap.LLSDMapEntry("Zipped",
                        new LLSDBinary(SLMaterialStore.zip(rawOut.toByteArray())))});
    }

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

    static GLTFMaterial baseColourlessPbr() {
        GLTFMaterial mat = new GLTFMaterial();
        mat.setMetallicFactor(1.0f);
        mat.setHasMetallicFactor(true);
        mat.setRoughnessFactor(0.05f);
        mat.setHasRoughnessFactor(true);
        // No base colour texture, no base colour factor: the
        // gltfFace rewrite is value-identical, so only the
        // faceMaterials record distinguishes the delivered
        // params from the first-build ones.
        return mat;
    }

    // ---------- the delivery sequence ----------

    @Test
    public void materialArrivalDeliversDespiteEquality() throws Exception {
        Field um = GLTFMaterialStore.class.getDeclaredField("userManager");
        um.setAccessible(true);
        um.set(GLTFMaterialStore.INSTANCE, null);
        gltfResolved().clear();
        GlobalOptions.INSTANCE.getInstance().materialsEnabled = true;

        // First build: the legacy cap answers for nothing yet
        // and the PBR store is empty.
        SLMaterialStore.INSTANCE.installForTest(new SLMaterialStore.CapFetcher() {
            @Override
            public LLSDNode post(String capURL, LLSDNode request) throws Exception {
                return emptyLegacyResponse();
            }
        });

        SLObjectInfo obj = bareObject();
        PrimDrawParams raw = rawParams();
        PrimDrawParams first = applyMaterials(obj, raw);
        assertNull("first build: no legacy record yet", first.faceMaterial(0));
        // BUILD 9.103 (D1): unresolved PBR shades with the
        // default-PBR placeholder instead of classic forever.
        FaceMaterial placeholder = first.faceMaterial(1);
        assertNotNull("first build: PBR placeholder record", placeholder);
        assertTrue("placeholder is PBR", placeholder.pbr);
        assertEquals(1.0f, placeholder.metallicFactor, 0.0f);
        assertEquals(1.0f, placeholder.roughnessFactor, 0.0f);
        setField(obj, SLObjectInfo.class, "primDrawParams", first);

        DrawableStore store = newStore();
        DrawableGeometry geometry = new DrawableGeometry(new MeshData(new File(SLEEVES)));
        DrawablePrim firstPrim = new DrawablePrim(first, geometry);
        assertNull("first build: built prim has no legacy draw record",
                primRecord(firstPrim, geometry, 0));
        assertNotNull("first build: built prim has placeholder draw record",
                primRecord(firstPrim, geometry, 1));
        store.primCache.CompleteRequest(new com.lumiyaviewer.lumiya.res.geometry.PrimCache.Key(first, 0), firstPrim, Collections.emptySet());
        assertSame("first build prim is the cached entry",
                firstPrim, finalResults(store.primCache).getIfPresent(new com.lumiyaviewer.lumiya.res.geometry.PrimCache.Key(first, 0)));

        DrawListPrimEntry entry = (DrawListPrimEntry) obj.getDrawListEntry();
        DrawableObject drawable = entry.getDrawableAttachment(store, null);
        assertSame("drawable holds the first-build prim",
                firstPrim, getField(drawable, DrawableObject.class, "drawablePrim"));

        // ---- land the PBR asset; fire the GLTF poke ----
        gltfResolved().put(PBR_ID, baseColourlessPbr());
        obj.onGLTFMaterialChanged();

        PrimDrawParams afterPbr = obj.getPrimDrawParams();
        assertNotSame("PBR poke delivered a new params instance", first, afterPbr);
        assertTrue("the trap condition: delivered params still equals() the first build",
                first.equals(afterPbr));
        assertNull("legacy still unresolved after the PBR poke", afterPbr.faceMaterial(0));
        FaceMaterial pbr = afterPbr.faceMaterial(1);
        assertNotNull("PBR record delivered on face 1", pbr);
        assertTrue("face 1 record is PBR", pbr.pbr);
        assertEquals(1.0f, pbr.metallicFactor, 0.0f);
        assertEquals(0.05f, pbr.roughnessFactor, 0.0f);
        assertNotSame("the stale material-less prim was invalidated",
                firstPrim, finalResults(store.primCache).getIfPresent(new com.lumiyaviewer.lumiya.res.geometry.PrimCache.Key(first, 0)));

        // The rebuild the invalidation makes room for, built the
        // way PrimCache.PrimRequest builds it.
        DrawablePrim pbrPrim = new DrawablePrim(afterPbr, geometry);
        assertNull("rebuilt prim: still no legacy record", primRecord(pbrPrim, geometry, 0));
        FaceMaterial pbrDraw = primRecord(pbrPrim, geometry, 1);
        assertNotNull("rebuilt prim carries the PBR record", pbrDraw);
        assertTrue(pbrDraw.pbr);
        store.primCache.CompleteRequest(new com.lumiyaviewer.lumiya.res.geometry.PrimCache.Key(afterPbr, 0), pbrPrim, Collections.emptySet());
        assertSame("rebuilt prim is now the cached entry",
                pbrPrim, finalResults(store.primCache).getIfPresent(new com.lumiyaviewer.lumiya.res.geometry.PrimCache.Key(first, 0)));

        // ---- land the legacy asset through the real cap path;
        // the store itself fires the object's legacy poke ----
        SLMaterialStore.INSTANCE.installForTest(new SLMaterialStore.CapFetcher() {
            @Override
            public LLSDNode post(String capURL, LLSDNode request) throws Exception {
                return cannedLegacyResponse();
            }
        });
        Set<UUID> ids = new HashSet<>();
        ids.add(LEGACY_ID);
        SLMaterialStore.INSTANCE.registerObject(obj, ids);
        waitFor("legacy poke delivery", new Condition() {
            @Override
            public boolean met() {
                return obj.getPrimDrawParams().faceMaterial(0) != null;
            }
        });

        PrimDrawParams afterLegacy = obj.getPrimDrawParams();
        assertTrue("legacy delivery also happened despite equals()",
                first.equals(afterLegacy));
        FaceMaterial legacy = afterLegacy.faceMaterial(0);
        assertNotNull("legacy record delivered on face 0", legacy);
        assertTrue("face 0 record is legacy", legacy.fromLegacy);
        assertFalse(legacy.pbr);
        assertEquals(LEGACY_SPEC, legacy.specularTexture);
        assertEquals(LEGACY_NORM, legacy.normalTexture);
        assertNotNull("the PBR record survived the legacy poke", afterLegacy.faceMaterial(1));
        assertNotSame("the PBR-era prim was invalidated by the legacy arrival",
                pbrPrim, finalResults(store.primCache).getIfPresent(new com.lumiyaviewer.lumiya.res.geometry.PrimCache.Key(first, 0)));

        DrawablePrim fullPrim = new DrawablePrim(afterLegacy, geometry);
        FaceMaterial legacyDraw = primRecord(fullPrim, geometry, 0);
        assertNotNull("rebuilt prim carries the legacy record", legacyDraw);
        assertTrue(legacyDraw.fromLegacy);
        assertNotNull("rebuilt prim still carries the PBR record",
                primRecord(fullPrim, geometry, 1));

        // ---- a poke with nothing changed must not churn ----
        PrimDrawParams before = obj.getPrimDrawParams();
        obj.onGLTFMaterialChanged();
        assertSame("no-change poke leaves the field instance untouched",
                before, obj.getPrimDrawParams());

        // ---- recreation: a fresh DrawableObject created from
        // getPrimDrawParams() receives a record-carrying prim ----
        DrawableStore store2 = newStore();
        store2.primCache.CompleteRequest(new com.lumiyaviewer.lumiya.res.geometry.PrimCache.Key(afterLegacy, 0), fullPrim, Collections.emptySet());
        DrawableObject recreated = new DrawableObject(store2, obj, null);
        assertSame("recreated drawable received the record-carrying prim",
                fullPrim, getField(recreated, DrawableObject.class, "drawablePrim"));
        System.out.println("MATDELIVERY legacy+PBR delivery despite equality OK");
    }
}
