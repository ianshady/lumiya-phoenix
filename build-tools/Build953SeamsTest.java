import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.lumiyaviewer.lumiya.render.drawable.DrawableFaceTexture;
import com.lumiyaviewer.lumiya.render.drawable.DrawableGeometry;
import com.lumiyaviewer.lumiya.render.drawable.DrawablePrim;
import com.lumiyaviewer.lumiya.render.glres.textures.AlphaMaskPolicy;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDInt;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDMap;
import com.lumiyaviewer.lumiya.slproto.mesh.MeshData;
import com.lumiyaviewer.lumiya.slproto.prims.FaceMaterial;
import com.lumiyaviewer.lumiya.slproto.prims.GLTFMaterial;
import com.lumiyaviewer.lumiya.slproto.prims.PrimDrawParams;
import com.lumiyaviewer.lumiya.slproto.prims.PrimVolumeParams;
import com.lumiyaviewer.lumiya.slproto.prims.SLMaterial;
import com.lumiyaviewer.lumiya.slproto.textures.MutableSLTextureEntryFace;
import com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntry;
import com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntryFace;
import java.io.File;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/** BUILD 9.53 -- Holly Solarian skin invisible with
 *  Advanced OFF (desks ~/workspace/holly953-scratch/
 *  gl20-desk.md + es1-desk.md). 9.52 fixed the GL30
 *  opaque shaders (alpha 1.0); the same legacy
 *  EMISSIVE (alphaMode 3, diffuse alpha = markings
 *  mask ~0 over skin) body still vanished on the
 *  GL20-only tier and in basic ES1.
 *
 *  GL20: worn rigged attachments drew once, pass 3,
 *  through the blended rigged program (prim.fsh
 *  discard < 0.1) -- no opaque GL20 rigged program
 *  existed and pass 3 bypasses the 9.34 material
 *  classification. Fix mirrors GL30: opaque rigged
 *  program, ordinary rigged pass 1 (flags OR-ed) +
 *  pass 2 under LEQUAL when flags&2, worn linkset
 *  drawPrim 1/2 (rigid Draw(3) fallback excluded
 *  from pass 2, no LEQUAL around CAV pass 2 -- the
 *  GL30 asymmetry), ControlAvatar GL20 drawPrim
 *  DrawRigged(pass) returning real flags. Pass 3
 *  semantics untouched (HUD 9.29 fence).
 *
 *  ES1: DrawFace ES1 arm only -- tint alpha 1,
 *  not highlight, materialAlphaClass == 0 (legacy
 *  NONE/MASK/EMISSIVE, glTF OPAQUE/MASK): save
 *  blend/alpha-test via glIsEnabled, disable blend,
 *  NONE/EMISSIVE/OPAQUE disable alpha test, MASK
 *  glAlphaFunc(GEQUAL, authored cutoff), restore
 *  GREATER 0.4 + saved enables. BLEND / no record /
 *  shiny / tint-partial / highlight untouched.
 *  Save/restore is load-bearing: pass 3 also draws
 *  in world pass 1 where both are off. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class Build953SeamsTest {

    static final String SLEEVES =
            "/home/hatch/workspace/lumiya-rebuild-work/harness/assets-probe/f22e8315-bf35-a90f-398a-7859f40305ac.mesh";
    static final int OPAQUE = 0x003A7BC2;
    static final int PARTIAL = 0x7F3A7BC2;
    static final String SRC = "../app/src/main/java/com/lumiyaviewer/lumiya/";

    static String read(String rel) throws Exception {
        return new String(Files.readAllBytes(Paths.get(SRC + rel)));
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

    static int mask(DrawablePrim prim, int color, boolean texAlpha,
                    FaceMaterial fm, int pass, boolean gl20) throws Exception {
        Field tf = DrawablePrim.class.getDeclaredField("FaceTextures");
        tf.setAccessible(true);
        DrawableFaceTexture tex = ((DrawableFaceTexture[]) tf.get(prim))[0];
        for (String[] nv : new String[][]{
                {"hasAlphaLayer", String.valueOf(texAlpha)},
                {"alphaMask", "false"}, {"alphaOpaque", "false"}}) {
            Field f = tex.getClass().getDeclaredField(nv[0]);
            f.setAccessible(true);
            f.setBoolean(tex, Boolean.parseBoolean(nv[1]));
        }
        Method m = DrawablePrim.class.getDeclaredMethod("getFaceRenderMask",
                int.class, DrawableFaceTexture.class,
                Class.forName("com.lumiyaviewer.lumiya.render.drawable.DrawablePrim$FaceMaterialDraw"),
                float.class, int.class, boolean.class);
        m.setAccessible(true);
        return (Integer) m.invoke(prim, color, tex, matDraw(fm), 0f, pass, gl20);
    }

    static float cutoff(FaceMaterial fm, int pass) throws Exception {
        Method m = DrawablePrim.class.getDeclaredMethod("classificationCutoff",
                Class.forName("com.lumiyaviewer.lumiya.render.drawable.DrawablePrim$FaceMaterialDraw"),
                int.class);
        m.setAccessible(true);
        return (Float) m.invoke(null, matDraw(fm), pass);
    }

    @Test public void classificationMatrix953() throws Exception {
        DrawablePrim p = prim();
        // GL20 pass 1/2 (9.34): opaque-class modes mask 1
        // at tint 1 even with alpha-channel texture.
        for (int mode : new int[]{0, 2, 3}) {
            assertEquals("legacy " + mode + " pass1", 1,
                    mask(p, OPAQUE, true, legacy(mode, 128), 1, true));
            assertEquals("legacy " + mode + " tint-partial", 2,
                    mask(p, PARTIAL, true, legacy(mode, 128), 2, true));
        }
        assertEquals("legacy BLEND", 2,
                mask(p, OPAQUE, true, legacy(1, 0), 2, true));
        assertEquals("glTF OPAQUE", 1,
                mask(p, OPAQUE, true, gltf(0, 0.5f), 1, true));
        assertEquals("glTF MASK", 1,
                mask(p, OPAQUE, true, gltf(1, 0.5f), 1, true));
        assertEquals("glTF BLEND", 2,
                mask(p, OPAQUE, true, gltf(2, 0.5f), 2, true));
        assertEquals("no material alpha hair", 2,
                mask(p, OPAQUE, true, null, 2, true));
        assertEquals("shiny alpha tex", 2,
                mask(p, OPAQUE, true, FaceMaterial.fromShiny(2), 2, true));
        // Pass 3 HUD fence pin: pre-9.34 rule, material
        // record never consulted -- byte-identical rows.
        assertEquals("pass3 legacy EMISSIVE alpha tex", 2,
                mask(p, OPAQUE, true, legacy(3, 0), 3, true));
        assertEquals("pass3 legacy NONE alpha tex", 2,
                mask(p, OPAQUE, true, legacy(0, 0), 3, true));
        assertEquals("pass3 no-material no-alpha", 1,
                mask(p, OPAQUE, false, null, 3, true));
        assertEquals("pass3 tint-partial", 2,
                mask(p, PARTIAL, false, legacy(0, 0), 3, true));
        // ES1 classification pin (!gl20): same legacy rule.
        assertEquals("es1 legacy EMISSIVE alpha tex", 2,
                mask(p, OPAQUE, true, legacy(3, 0), 3, false));
        assertEquals("es1 no-material no-alpha", 1,
                mask(p, OPAQUE, false, null, 1, false));
    }

    @Test public void classificationCutoff953() throws Exception {
        assertEquals("legacy MASK pass1", 128f / 255f,
                cutoff(legacy(2, 128), 1), 0.001f);
        assertEquals("legacy MASK pass2", -1f, cutoff(legacy(2, 128), 2), 0f);
        assertEquals("legacy MASK pass3 HUD", -1f, cutoff(legacy(2, 128), 3), 0f);
        assertEquals("glTF MASK pass1", 0.5f, cutoff(gltf(1, 0.5f), 1), 0f);
        assertEquals("glTF MASK pass3", -1f, cutoff(gltf(1, 0.5f), 3), 0f);
        assertEquals("legacy EMISSIVE", -1f, cutoff(legacy(3, 0), 1), 0f);
        assertEquals("legacy NONE", -1f, cutoff(legacy(0, 0), 1), 0f);
        assertEquals("no record", -1f, cutoff(null, 1), 0f);
    }

    @Test public void materialAlphaClassTable() {
        // ES1 gate predicate: 0 = act, 1/-1 = leave alone.
        assertEquals(0, AlphaMaskPolicy.materialAlphaClass(false, true, 0));
        assertEquals(1, AlphaMaskPolicy.materialAlphaClass(false, true, 1));
        assertEquals(0, AlphaMaskPolicy.materialAlphaClass(false, true, 2));
        assertEquals(0, AlphaMaskPolicy.materialAlphaClass(false, true, 3));
        assertEquals(0, AlphaMaskPolicy.materialAlphaClass(true, false, 0));
        assertEquals(0, AlphaMaskPolicy.materialAlphaClass(true, false, 1));
        assertEquals(1, AlphaMaskPolicy.materialAlphaClass(true, false, 2));
        assertEquals(-1, AlphaMaskPolicy.materialAlphaClass(false, false, 0));
    }

    @Test public void renderContextOpaqueRiggedProgram() throws Exception {
        String s = read("render/RenderContext.java");
        assertTrue("field", s.contains(
                "private final RiggedMeshProgram riggedMeshOpaqueProgram;"));
        assertTrue("construct opaque", s.contains(
                "this.riggedMeshOpaqueProgram = new RiggedMeshProgram(true);"));
        assertTrue("getter", s.contains(
                "public final RiggedMeshProgram getRiggedMeshOpaqueProgram()"));
        assertTrue("null in no-GL20 arm", s.contains(
                "this.riggedMeshOpaqueProgram = null;"));
        // Compiled + initialised beside the blended program.
        assertTrue("compile", s.contains("riggedMeshOpaqueProgram.Compile("));
        assertTrue("init", s.contains(
                "initPrimProgram(riggedMeshOpaqueProgram, useWindlight);"));
    }

    @Test public void drawFast20RiggedProgramSelection() throws Exception {
        String s = read("render/drawable/DrawablePrim.java");
        int i = s.indexOf("public final int DrawFast20");
        assertTrue(i >= 0);
        String body = s.substring(i, s.indexOf("public final int DrawRigged30", i));
        // Pass 1 rigged -> opaque program; pass 2/3 ->
        // blended (z2 is pass==1, so HUD/highlight pass 3
        // keeps prim.fsh exactly).
        assertTrue("opaque in pass1", body.contains(
                "z2 ? renderContext.getRiggedMeshOpaqueProgram()"));
        assertTrue("blended fallback", body.contains(
                ": renderContext.getRiggedMeshProgram()"));
        assertTrue("null opaque falls back, never worse",
                body.contains("riggedOpaqueProgram != null"));
    }

    @Test public void attachmentsGl20TwoPassScheduling() throws Exception {
        String s = read("render/avatar/DrawableAttachments.java");
        int gl30 = s.indexOf("if (renderContext.getHasGL30())");
        assertTrue(gl30 >= 0);
        String tail = s.substring(gl30);
        // GL20 ordinary rigged: pass 1 flags OR-ed, pass 2
        // only when flags&2, LEQUAL scoped, LESS restored.
        assertTrue("gl20 gate", tail.contains(
                "else if (renderContext.getHasGL20())"));
        assertTrue("ordinary pass1", tail.contains(
                "drawFlags20 |= obj20.DrawRigged(renderContext, avatarSkeleton, 1);"));
        assertTrue("pass2 gate", tail.contains("if ((drawFlags20 & 2) != 0 && !renderContext.glowSourcePass\n                        && !renderContext.shadowCasterPass)")); // 9.81 glow + 9.95 shadow caster suppress pass2; scene unchanged
        int lequal = tail.indexOf("GLES20.glDepthFunc(515);");
        int pass2 = tail.indexOf(
                "obj20b.DrawRigged(renderContext, avatarSkeleton, 2);");
        int less = tail.indexOf("GLES20.glDepthFunc(513);");
        assertTrue("LEQUAL < pass2 < LESS",
                lequal >= 0 && pass2 > lequal && less > pass2);
        // Worn linkset CAV: drawPrim 1, rigid Draw(3)
        // fallback excluded from pass 2, drawPrim 2 after.
        assertTrue("cav pass1", tail.contains(
                "int flags20 = cav20.drawPrim(renderContext, obj20c, 1);"));
        assertTrue("cav rigid fallback", tail.contains(
                "obj20c.Draw(renderContext, renderContext.shadowCasterPass ? 1 : 3);")); // 9.95 caster pass-1 classification; scene pass 3
        assertTrue("cav pass2", tail.contains(
                ".drawPrim(renderContext, cavDrawn20.get(ci20), 2);"));
        // ES1 keeps the single combined pass-3 loop.
        assertTrue("es1 pass3 loop kept", tail.contains(
                "obj3.DrawRigged(renderContext, avatarSkeleton, 3);"));
        // BUILD 9.110 pin update: non-rigged worn
        // attachments now draw pass 1 + blended pass 2
        // (descending root render order, LEQUAL scoped);
        // the single pass-3 shape remains only for
        // shadow-caster (pass 1) / glow-source branches.
        assertTrue("non-rigged pass1", tail.contains(
                "nonRiggedFlags |= drawableObject.Draw(\n                    renderContext, 1);"));
        assertTrue("non-rigged pass2", tail.contains(
                "drawableObject.Draw(renderContext, 2);"));
        assertTrue("non-rigged caster/glow single-pass kept",
                tail.contains(
                "drawableObject.Draw(renderContext,\n                        renderContext.shadowCasterPass\n                                ? 1 : 3);"));
    }

    @Test public void controlAvatarGl20DrawPrim() throws Exception {
        String s = read("render/animesh/ControlAvatar.java");
        int i = s.indexOf("public int drawPrim");
        assertTrue(i >= 0);
        String body = s.substring(i, s.indexOf("public float[] getRootWorldState", i));
        // GL20: real pass + real flags so callers schedule
        // pass 2. BUILD 9.79 pin update: CAV pass 2 now
        // scopes LEQUAL inside drawPrim (parity with worn
        // rigged, both tiers), superseding the mirrored
        // asymmetry this pin originally recorded.
        assertTrue("gl20 gate", body.contains(
                "if (renderContext.getHasGL20())"));
        assertTrue("DrawRigged(pass)", body.contains(
                "flags20 = drawable.DrawRigged(renderContext, skel, pass);"));
        assertTrue("returns flags", body.contains("return flags20;"));
        assertTrue("CAV pass-2 LEQUAL scoped in drawPrim (9.79)",
                body.contains("glDepthFunc(515)")
                && body.contains("glDepthFunc(513)"));
        // ES1: single combined pass-3 draw on pass 1, as
        // before (per-face ES1 state fix covers it).
        assertTrue("es1 pass3 kept", body.contains(
                "drawable.DrawRigged(renderContext, skel, 3);"));
    }

    @Test public void es1DrawFaceOpaqueState() throws Exception {
        String s = read("render/drawable/DrawablePrim.java");
        int i = s.indexOf("private final int DrawFace(");
        assertTrue(i >= 0);
        String body = s.substring(i, s.indexOf("private final int DrawFaceFast20", i));
        // Gate: not highlight, tint alpha 1, opaque-class
        // record only. BLEND/no-record/shiny/tint-partial
        // never enter (class 1/-1, tint check).
        assertTrue("gate", body.contains("boolean es1OpaqueClass = !z")
                && body.contains("((-16777216) & i2) == 0")
                && body.contains("AlphaMaskPolicy.materialAlphaClass(")
                && body.contains(") == 0;"));
        assertTrue("mask cutoff via classificationCutoff pass1",
                body.contains("classificationCutoff(matDraw, 1)"));
        // Save/restore via glIsEnabled -- never blind
        // re-enable (world pass 1 has both off).
        assertTrue("save blend", body.contains(
                "blendWasOn = GLES11.glIsEnabled(3042);"));
        assertTrue("save test", body.contains(
                "testWasOn = GLES11.glIsEnabled(3008);"));
        assertTrue("blend off", body.contains("GLES10.glDisable(3042);"));
        assertTrue("test off opaque", body.contains("GLES10.glDisable(3008);"));
        assertTrue("MASK GEQUAL authored cutoff clamped",
                body.contains("GLES10.glAlphaFunc(518,")
                && body.contains("Math.max(0.0f, Math.min(1.0f, es1MaskCutoff))"));
        assertTrue("restore GREATER 0.4", body.contains(
                "GLES10.glAlphaFunc(516, 0.4f);"));
        assertTrue("restore enables only if was on",
                body.contains("if (testWasOn) {")
                && body.contains("GLES10.glEnable(3008);")
                && body.contains("if (blendWasOn) {")
                && body.contains("GLES10.glEnable(3042);"));
        // Order: state set before geometry, restored after.
        int set = body.indexOf("GLES10.glDisable(3042);");
        int draw = body.indexOf("drawableGeometry.GLDrawAll10(renderContext);");
        int restore = body.indexOf("GLES10.glEnable(3042);");
        assertTrue("set < draw < restore",
                set >= 0 && draw > set && restore > draw);
    }

    @Test public void shaderAndHudPins() throws Exception {
        String opaque = new String(Files.readAllBytes(Paths.get(
                "../app/src/main/assets/shaders/prim_opaque.fsh")));
        // BUILD 9.63: alpha-1 via the emissive mix.
        assertTrue("9.52 opaque alpha1 kept",
                opaque.contains("mix(classicLit,") // 9.95 classicLit; alpha-1 kept
                && opaque.contains("vec4(rgb, 1.0)"));
        String blended = new String(Files.readAllBytes(Paths.get(
                "../app/src/main/assets/shaders/prim.fsh")));
        // BUILD 9.79 pin update: the blended floor is now
        // staged (uAlphaFloor; pass 2 = 0.004 parity,
        // pass 3/HUD = 0.1 exactly, unstaged sentinel
        // defaults to 0.1). The HUD/LaraX behaviour this
        // pin protected is preserved by the staging, and
        // Build979SeamsTest pins the truth table.
        assertTrue("blended discard floor staged (9.79)",
                blended.contains("uniform float uAlphaFloor;")
                && blended.contains(
                    "uAlphaFloor > 0.0 ? uAlphaFloor : 0.1"));
        String hud = read("render/avatar/DrawableHUD.java");
        assertTrue("HUD still pass 3 (9.29 fence)",
                hud.contains("drawableObject.Draw(renderContext, 3);"));
    }
}
