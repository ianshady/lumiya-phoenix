import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import com.lumiyaviewer.lumiya.render.avatar.DrawableAttachments;
import com.lumiyaviewer.lumiya.render.drawable.DrawableFaceTexture;
import com.lumiyaviewer.lumiya.render.drawable.DrawableGeometry;
import com.lumiyaviewer.lumiya.render.drawable.DrawablePrim;
import com.lumiyaviewer.lumiya.slproto.mesh.MeshData;
import com.lumiyaviewer.lumiya.slproto.prims.GLTFMaterial;
import com.lumiyaviewer.lumiya.slproto.prims.GLTFMaterialStore;
import com.lumiyaviewer.lumiya.slproto.prims.PrimDrawParams;
import com.lumiyaviewer.lumiya.slproto.prims.PrimVolumeParams;
import com.lumiyaviewer.lumiya.slproto.textures.MutableSLTextureEntryFace;
import com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntry;
import com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntryFace;

/**
 * RELEASE 38: build-32 transparency restoration, pinned.
 *
 * Nessa's direction (2026-12-05): transparent textures behaved on
 * build 32; restore that behaviour for the whole transparent-face
 * path. On build 32 (ec7efdd) DrawablePrim's constructor stores the
 * params TE colour byte VERBATIM -- no construction rule intervenes
 * -- and the only mask computation is the legacy 2-arg
 * getFaceRenderMask: 0 iff the stored top byte is exactly 0xFF
 * (effective alpha 0), else 2 if the byte is partial or the texture
 * has an alpha layer, else 1. The unified line's construction rules
 * (FIX1-1 classifyFaceMaterialOpaque + 3-arg mask promotion, the
 * NOID applyNoidMeshAlphaRule with its FIX2/FIX3/FIX4 exemptions,
 * unified12's restoreMaterialFaceAlpha, build 37's authored-alpha
 * provenance gate) and the GLTFMaterialStore.resolvedMaterial lookup
 * they consulted are all REMOVED by this build, as are build 36's
 * pass-2 depth-mask bracket and build 37's pass-2 sort.
 *
 * This test replaces the shared robo/tests/FaceMaterialMaskTest.java
 * for this build: every one of that file's seven tests encoded the
 * removed post-32 rules (and its HUD/authored sections no longer
 * compile against the restored 2/3-arg PrimDrawParams). The shared
 * file is left untouched as the record of the unified line; this
 * local copy drives the same REAL fixtures (the sleeves MeshData
 * f22e8315, 8 rigged faces) and asserts build-32 outcomes:
 *  - the stored byte is the params byte, bit for bit, for material
 *    faces (OPAQUE / MASK / BLEND, resolved or not, any factor
 *    alpha), NOID mesh faces, BOM-placeholder faces and plain faces;
 *  - the mask is the legacy computation alone: alpha-0 culls in
 *    every population above; partial classifies 2; opaque classifies
 *    1 (2 with an alpha-layer texture);
 *  - the removed symbols are absent from the compiled classes.
 *
 * Stored colour convention (inverted components): actual alpha
 * (255 - storedByte) / 255, so stored alpha byte 0xFF == alpha 0 and
 * 0x00 == opaque.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class FaceMaterialMaskTest {

    static final String SLEEVES =
            "/home/hatch/workspace/lumiya-rebuild-work/harness/assets-probe/f22e8315-bf35-a90f-398a-7859f40305ac.mesh";
    static final UUID SLEEVES_ID =
            UUID.fromString("f22e8315-bf35-a90f-398a-7859f40305ac");
    static final UUID HEAD_BAKED_TEX =
            UUID.fromString("5a9f4a74-30f2-821c-b88d-70499d3e7183");
    static final int ALPHA0_RGB = 0xFF3A7BC2;   // stored alpha 0xFF, distinctive RGB
    static final int PARTIAL_RGB = 0x7F3A7BC2;  // stored alpha 0x7F, same RGB
    static final int OPAQUE_RGB = 0x003A7BC2;   // stored alpha 0x00, same RGB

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

    static SLTextureEntry textureEntry(int rgba, UUID texID) {
        SLTextureEntryFace f = face(rgba, texID);
        SLTextureEntryFace[] faces = new SLTextureEntryFace[32];
        for (int i = 0; i < 8; i++) {
            faces[i] = f;
        }
        return SLTextureEntry.create(f, faces);
    }

    static DrawableGeometry sleevesGeometry() throws Exception {
        return new DrawableGeometry(new MeshData(new File(SLEEVES)));
    }

    /** Mesh volume params (sleeves sculpt), optional material IDs on TE faces 0..7. */
    static PrimDrawParams params(int rgba, UUID materialID, UUID texID) {
        PrimVolumeParams volume = new PrimVolumeParams();
        volume.SculptID = SLEEVES_ID;
        volume.SculptType = PrimVolumeParams.LL_SCULPT_TYPE_MESH;
        if (materialID != null) {
            HashMap<Integer, UUID> map = new HashMap<>();
            for (int i = 0; i < 8; i++) {
                map.put(Integer.valueOf(i), materialID);
            }
            volume.RenderMaterialIDs = map;
        }
        return new PrimDrawParams(volume, textureEntry(rgba, texID));
    }

    @SuppressWarnings("unchecked")
    static ConcurrentHashMap<UUID, GLTFMaterial> resolvedMap() throws Exception {
        Field f = GLTFMaterialStore.class.getDeclaredField("resolved");
        f.setAccessible(true);
        return (ConcurrentHashMap<UUID, GLTFMaterial>) f.get(null);
    }

    static void seedResolvedFactor(UUID id, int alphaMode, float factorAlpha) throws Exception {
        GLTFMaterial mat = new GLTFMaterial();
        mat.setAlphaMode(alphaMode);
        mat.getBaseColorFactor()[3] = factorAlpha;
        mat.setHasBaseColorFactor(true);
        resolvedMap().put(id, mat);
    }

    static void makeStoreHermetic() throws Exception {
        Field f = GLTFMaterialStore.class.getDeclaredField("userManager");
        f.setAccessible(true);
        f.set(null, null);
        resolvedMap().clear();
    }

    static int[] faceColors(DrawablePrim prim) throws Exception {
        Field f = DrawablePrim.class.getDeclaredField("FaceColorsIDs");
        f.setAccessible(true);
        return (int[]) f.get(prim);
    }

    static DrawableFaceTexture[] faceTextures(DrawablePrim prim) throws Exception {
        Field f = DrawablePrim.class.getDeclaredField("FaceTextures");
        f.setAccessible(true);
        return (DrawableFaceTexture[]) f.get(prim);
    }

    static void setHasAlphaLayer(DrawableFaceTexture tex, boolean value) throws Exception {
        Field f = DrawableFaceTexture.class.getDeclaredField("hasAlphaLayer");
        f.setAccessible(true);
        f.setBoolean(tex, value);
    }

    static int mask(DrawablePrim prim, int color, DrawableFaceTexture tex) throws Exception {
        // BUILD 9.30: classification gained material/glow/
        // pass/GL20 inputs (auto alpha-mask); this helper
        // passes no material, glow 0, world pass, GL20.
        Method m = DrawablePrim.class.getDeclaredMethod("getFaceRenderMask",
                int.class, DrawableFaceTexture.class,
                Class.forName("com.lumiyaviewer.lumiya.render.drawable.DrawablePrim$FaceMaterialDraw"),
                float.class, int.class, boolean.class);
        m.setAccessible(true);
        return (Integer) m.invoke(prim, color, tex, null, 0f, 1, true);
    }

    /** Construct a prim and assert face 0's stored byte and mask. */
    static void runCase(String label, PrimDrawParams params, int expectStored,
                        int expectMaskNullTex) throws Exception {
        DrawablePrim prim = new DrawablePrim(params, sleevesGeometry());
        int[] colors = faceColors(prim);
        assertNotNull(label + ": FaceColorsIDs", colors);
        assertEquals(label + ": sleeves face count", 8, colors.length / 2);
        int stored = colors[0];
        int m = mask(prim, stored, null);
        System.out.println("B38 " + label + ": stored=0x" + Integer.toHexString(stored)
                + " mask=" + m);
        assertEquals(label + ": stored byte must be the params byte verbatim", expectStored, stored);
        assertEquals(label + ": mask", expectMaskNullTex, m);
    }

    @Test
    public void materialFacesStoreVerbatim() throws Exception {
        makeStoreHermetic();
        DrawableGeometry probe = sleevesGeometry();
        assertEquals("sleeves geometry face count", 8, probe.getFaceCount());
        assertTrue("sleeves geometry is rigged", probe.getIsRiggedMesh());

        // (a) alpha-0 + resolved OPAQUE: build 32 culls (FIX1-1's
        // promotion is gone).
        UUID opaqueID = UUID.randomUUID();
        seedResolvedFactor(opaqueID, GLTFMaterial.ALPHA_MODE_OPAQUE, 1.0f);
        runCase("(a) alpha0 + resolved OPAQUE", params(ALPHA0_RGB, opaqueID, UUID.randomUUID()),
                ALPHA0_RGB, 0);

        // (a2) alpha-0 + unresolved material: same.
        runCase("(a2) alpha0 + unresolved", params(ALPHA0_RGB, UUID.randomUUID(), UUID.randomUUID()),
                ALPHA0_RGB, 0);

        // (b2) alpha-0 + resolved BLEND factor 1: build 32 culls.
        UUID blendID = UUID.randomUUID();
        seedResolvedFactor(blendID, GLTFMaterial.ALPHA_MODE_BLEND, 1.0f);
        runCase("(b2) alpha0 + resolved BLEND f1", params(ALPHA0_RGB, blendID, UUID.randomUUID()),
                ALPHA0_RGB, 0);

        // (b3) alpha-0 + resolved MASK factor 1: the fix-4 population
        // (log_42 [ff,1,MASK,0,0]) -- absent on build 32, absent here.
        UUID maskID = UUID.randomUUID();
        seedResolvedFactor(maskID, GLTFMaterial.ALPHA_MODE_MASK, 1.0f);
        runCase("(b3) alpha0 + resolved MASK f1", params(ALPHA0_RGB, maskID, UUID.randomUUID()),
                ALPHA0_RGB, 0);

        // (b4) alpha-0 + resolved MASK factor 0.5: fix 4 restored the
        // byte to the factor value; build 32 keeps the wire byte.
        UUID maskHalfID = UUID.randomUUID();
        seedResolvedFactor(maskHalfID, GLTFMaterial.ALPHA_MODE_MASK, 0.5f);
        runCase("(b4) alpha0 + resolved MASK f0.5", params(ALPHA0_RGB, maskHalfID, UUID.randomUUID()),
                ALPHA0_RGB, 0);

        // (b5) alpha-0 + resolved BLEND factor 0.5: same.
        UUID blendHalfID = UUID.randomUUID();
        seedResolvedFactor(blendHalfID, GLTFMaterial.ALPHA_MODE_BLEND, 0.5f);
        runCase("(b5) alpha0 + resolved BLEND f0.5", params(ALPHA0_RGB, blendHalfID, UUID.randomUUID()),
                ALPHA0_RGB, 0);

        // (c) partial alpha + resolved OPAQUE: verbatim, alpha pass.
        runCase("(c) partial + resolved OPAQUE", params(PARTIAL_RGB, opaqueID, UUID.randomUUID()),
                PARTIAL_RGB, 2);

        // (d) opaque + resolved MASK: verbatim, opaque pass.
        runCase("(d) opaque + resolved MASK", params(OPAQUE_RGB, maskID, UUID.randomUUID()),
                OPAQUE_RGB, 1);
    }

    @Test
    public void noidAndPlaceholderFacesStoreVerbatim() throws Exception {
        makeStoreHermetic();

        // (a) NOID rigged mesh, alpha 0, real texture: the pet-fix
        // population (Karasu's accessories) -- build 32 stored the
        // byte and culled; no promotion, whatever the texture state.
        {
            DrawablePrim prim = new DrawablePrim(
                    params(ALPHA0_RGB, null, UUID.randomUUID()), sleevesGeometry());
            int stored = faceColors(prim)[0];
            DrawableFaceTexture tex = faceTextures(prim)[0];
            assertNotNull("(a) face texture", tex);
            setHasAlphaLayer(tex, false);
            int maskOpaqueTex = mask(prim, stored, tex);
            setHasAlphaLayer(tex, true);
            int maskAlphaTex = mask(prim, stored, tex);
            System.out.println("B38 (a) NOID alpha0: stored=0x" + Integer.toHexString(stored)
                    + " maskOpaqueTex=" + maskOpaqueTex + " maskAlphaTex=" + maskAlphaTex);
            assertEquals("(a) stored byte verbatim (no NOID promotion)", ALPHA0_RGB, stored);
            assertEquals("(a) mask culls, opaque texture", 0, maskOpaqueTex);
            assertEquals("(a) mask culls, alpha-layer texture", 0, maskAlphaTex);
        }

        // (b) NOID rigged mesh, alpha 0, BOM bake-placeholder texture:
        // verbatim and culled (on build 32 the FIX4 exemption was
        // unnecessary -- nothing promoted the face in the first place).
        runCase("(b) alpha0 + TEX_HEAD_BAKED", params(ALPHA0_RGB, null, HEAD_BAKED_TEX),
                ALPHA0_RGB, 0);

        // (c) NOID rigged mesh, partial alpha: verbatim, alpha pass.
        runCase("(c) NOID partial", params(PARTIAL_RGB, null, UUID.randomUUID()),
                PARTIAL_RGB, 2);

        // (d) NOID rigged mesh, opaque: verbatim; texture decides
        // pass 1 vs 2 exactly as the legacy computation always did.
        {
            DrawablePrim prim = new DrawablePrim(
                    params(OPAQUE_RGB, null, UUID.randomUUID()), sleevesGeometry());
            int stored = faceColors(prim)[0];
            DrawableFaceTexture tex = faceTextures(prim)[0];
            assertNotNull("(d) face texture", tex);
            setHasAlphaLayer(tex, false);
            int maskOpaqueTex = mask(prim, stored, tex);
            setHasAlphaLayer(tex, true);
            int maskAlphaTex = mask(prim, stored, tex);
            System.out.println("B38 (d) NOID opaque: stored=0x" + Integer.toHexString(stored)
                    + " maskOpaqueTex=" + maskOpaqueTex + " maskAlphaTex=" + maskAlphaTex);
            assertEquals("(d) stored byte verbatim", OPAQUE_RGB, stored);
            assertEquals("(d) mask, opaque texture", 1, maskOpaqueTex);
            assertEquals("(d) mask, alpha-layer texture", 2, maskAlphaTex);
        }

        // (e) Non-mesh volume params, alpha 0: verbatim, culled
        // (unchanged in every build -- authored transparency).
        {
            PrimVolumeParams volume = new PrimVolumeParams();
            PrimDrawParams p = new PrimDrawParams(volume,
                    textureEntry(ALPHA0_RGB, UUID.randomUUID()));
            runCase("(e) non-mesh alpha0", p, ALPHA0_RGB, 0);
        }
    }

    @Test
    public void unifiedTransparencyRulesAbsent() throws Exception {
        // DrawablePrim: the classification/promotion layer is gone.
        assertNoMethod(DrawablePrim.class, "classifyFaceMaterialOpaque");
        assertNoMethod(DrawablePrim.class, "restoreMaterialFaceAlpha");
        assertNoMethod(DrawablePrim.class, "applyNoidMeshAlphaRule");
        assertNoField(DrawablePrim.class, "faceMaterialOpaque");
        assertNoField(DrawablePrim.class, "singleFaceMaterialOpaque");
        try {
            DrawablePrim.class.getDeclaredMethod("getFaceRenderMask",
                    int.class, DrawableFaceTexture.class, boolean.class);
            fail("3-arg getFaceRenderMask must not exist (build 32 has only the 2-arg form)");
        } catch (NoSuchMethodException expected) {
            // build-32 shape
        }
        // PrimDrawParams: build 32's fields only.
        assertNoField(PrimDrawParams.class, "authoredAlphaFaceMask");
        assertNoField(PrimDrawParams.class, "rootAttachmentIsHUD");
        // GLTFMaterialStore: the lookup the removed rules consulted.
        assertNoMethod(GLTFMaterialStore.class, "resolvedMaterial");
        // DrawableAttachments: build 37's pass-2 sort is gone.
        assertNoMethod(DrawableAttachments.class, "sortedBackToFront");
    }

    static void assertNoMethod(Class<?> cls, String name) throws Exception {
        for (Method m : cls.getDeclaredMethods()) {
            if (m.getName().equals(name)) {
                fail(cls.getSimpleName() + "." + name + " must not exist in build 38");
            }
        }
    }

    static void assertNoField(Class<?> cls, String name) throws Exception {
        try {
            cls.getDeclaredField(name);
            fail(cls.getSimpleName() + "." + name + " must not exist in build 38");
        } catch (NoSuchFieldException expected) {
            // absent as required
        }
    }
}
