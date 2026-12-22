import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.lumiyaviewer.lumiya.render.drawable.DrawableFaceTexture;
import com.lumiyaviewer.lumiya.render.drawable.DrawableGeometry;
import com.lumiyaviewer.lumiya.render.drawable.DrawablePrim;
import com.lumiyaviewer.lumiya.render.glres.textures.GLLoadedTexture;
import com.lumiyaviewer.lumiya.render.tex.DrawableTextureParams;
import com.lumiyaviewer.lumiya.render.tex.TextureClass;
import com.lumiyaviewer.lumiya.slproto.mesh.MeshData;
import com.lumiyaviewer.lumiya.slproto.prims.PrimDrawParams;
import com.lumiyaviewer.lumiya.slproto.prims.PrimVolumeParams;
import com.lumiyaviewer.lumiya.slproto.textures.MutableSLTextureEntryFace;
import com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntry;
import com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntryFace;
import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.UUID;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/** BUILD 9.36: LaraX layer vanishes seconds after re-wear
 * (9.35-diag2 log, desk larax-r7). The tattoo layer's 223
 * shown faces flipped renderMask 2 -> 1 at t=107s with no
 * TE change: the texture holders had unloaded
 * (loaded=false, hasAlphaLayer=false) and classification
 * reads the holder's volatile alpha verdicts, which
 * GLCleanup() and the null arm of OnResourceReady zeroed.
 * Unloaded + no material + tint 1 classified opaque, and
 * the unloaded face still drew its geometry solid white
 * (useTexture=false placeholder) in the opaque pass,
 * depth-erasing the skin beneath -- the sheer layer read
 * as vanished for the whole reload window. Firestorm
 * decides the pool from TE + image components, assigned
 * at drawable update and never reset by discard; bind
 * failure draws the default image in the alpha pool,
 * never as an opaque solid shell. 9.36 makes the verdicts
 * sticky (overwritten only when a new texture lands,
 * everLoaded recorded), suppresses the solid placeholder
 * geometry for ever-loaded known-alpha non-opaque faces
 * while unloaded (passes 1/2, GL20 only -- HUD pass 3 and
 * ES1 draw exactly as before, media substitution never
 * suppresses), and seeds fresh holders from a bounded
 * verdict cache keyed by texture UUID so TE-rebuild /
 * re-wear holders classify correctly before first load.
 * Body-skin alphaOpaque verdicts are sticky too, so the
 * 9.34 legs fence (skin pass 1, layer pass 2) now holds
 * through reload windows instead of collapsing. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class Build936SeamsTest {

    static final String SLEEVES =
            "/home/hatch/workspace/lumiya-rebuild-work/harness/assets-probe/f22e8315-bf35-a90f-398a-7859f40305ac.mesh";
    // Stored (inverted) tint: alpha byte 0x00 = opaque (t = 1).
    static final int OPAQUE = 0x003A7BC2;

    static DrawableFaceTexture holder(UUID uuid) {
        return new DrawableFaceTexture(
                DrawableTextureParams.create(uuid, TextureClass.Prim));
    }

    /** A loaded texture carrying only the alpha verdicts. */
    static GLLoadedTexture fakeTex(boolean hasAlpha, boolean mask,
                                   boolean opaque) throws Exception {
        Field uf = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
        uf.setAccessible(true);
        sun.misc.Unsafe unsafe = (sun.misc.Unsafe) uf.get(null);
        GLLoadedTexture tex = (GLLoadedTexture) unsafe.allocateInstance(
                GLLoadedTexture.class);
        setBool(tex, "hasAlphaLayer", hasAlpha);
        setBool(tex, "alphaMask", mask);
        setBool(tex, "alphaOpaque", opaque);
        return tex;
    }

    static void setBool(Object o, String name, boolean v) throws Exception {
        Field f = o.getClass().getDeclaredField(name);
        f.setAccessible(true);
        f.setBoolean(o, v);
    }

    static boolean getBool(Object o, String name) throws Exception {
        Field f = o.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.getBoolean(o);
    }

    static boolean everLoaded(DrawableFaceTexture h) throws Exception {
        try {
            return getBool(h, "everLoaded");
        } catch (NoSuchFieldException preFix) {
            fail("everLoaded absent (pre-9.36 holder)");
            return false;
        }
    }

    static boolean suppress(DrawableFaceTexture h) throws Exception {
        try {
            Method m = DrawableFaceTexture.class.getDeclaredMethod(
                    "suppressPlaceholderDraw");
            m.setAccessible(true);
            return (Boolean) m.invoke(h);
        } catch (NoSuchMethodException preFix) {
            fail("suppressPlaceholderDraw absent (pre-9.36 holder)");
            return false;
        }
    }

    static DrawablePrim prim() throws Exception {
        MutableSLTextureEntryFace m = new MutableSLTextureEntryFace(-1);
        m.setRGBA(OPAQUE);
        m.setTextureID(UUID.randomUUID());
        m.setRepeatU(1.0f);
        m.setRepeatV(1.0f);
        SLTextureEntryFace f = SLTextureEntryFace.create(m);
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

    static DrawableFaceTexture primHolder(DrawablePrim p) throws Exception {
        Field tf = DrawablePrim.class.getDeclaredField("FaceTextures");
        tf.setAccessible(true);
        return ((DrawableFaceTexture[]) tf.get(p))[0];
    }

    /** getFaceRenderMask(tint1, holder, no material, glow 0, pass, gl20) */
    static int mask(DrawablePrim p, DrawableFaceTexture h, int pass,
                    boolean gl20) throws Exception {
        Class<?> drawClass = Class.forName(
                "com.lumiyaviewer.lumiya.render.drawable.DrawablePrim$FaceMaterialDraw");
        Method m = DrawablePrim.class.getDeclaredMethod("getFaceRenderMask",
                int.class, DrawableFaceTexture.class, drawClass,
                float.class, int.class, boolean.class);
        m.setAccessible(true);
        return (Integer) m.invoke(p, OPAQUE, h, null, 0f, pass, gl20);
    }

    @Test public void stickyVerdictsAcrossCleanupAndNull() throws Exception {
        // Tattoo-layer shape: alpha layer, not mask, not opaque.
        DrawableFaceTexture h = holder(UUID.randomUUID());
        assertFalse("fresh holder never loaded", everLoaded(h));
        h.OnResourceReady(fakeTex(true, false, false), true);
        assertTrue(h.getHasAlphaLayer());
        assertFalse(h.isAlphaMask());
        assertFalse(h.isAlphaOpaque());
        assertTrue("landing records everLoaded", everLoaded(h));
        // The t=107s transition: unload must not zero verdicts.
        h.GLCleanup();
        assertTrue("hasAlphaLayer sticky across GLCleanup",
                h.getHasAlphaLayer());
        assertFalse(h.isAlphaOpaque());
        assertTrue(everLoaded(h));
        // Null deliveries (complete and failed) likewise.
        h.OnResourceReady(null, true);
        assertTrue("verdicts sticky across null/complete",
                h.getHasAlphaLayer());
        h.OnResourceReady(null, false);
        assertTrue("verdicts sticky across null/failed",
                h.getHasAlphaLayer());
        assertTrue(everLoaded(h));

        // Body-skin shape: alpha channel 255 everywhere.
        DrawableFaceTexture skin = holder(UUID.randomUUID());
        skin.OnResourceReady(fakeTex(true, true, true), true);
        skin.GLCleanup();
        assertTrue("alphaOpaque sticky (legs fence)", skin.isAlphaOpaque());
        assertTrue(skin.getHasAlphaLayer());
        skin.OnResourceReady(null, true);
        assertTrue(skin.isAlphaOpaque());
    }

    @Test public void verdictsOverwrittenOnLanding() throws Exception {
        DrawableFaceTexture h = holder(UUID.randomUUID());
        h.OnResourceReady(fakeTex(true, false, false), true);
        h.GLCleanup();
        // A genuinely different texture landing overwrites.
        h.OnResourceReady(fakeTex(false, false, false), true);
        assertFalse("opaque landing overwrites alpha verdict",
                h.getHasAlphaLayer());
        assertTrue(everLoaded(h));
        h.OnResourceReady(fakeTex(true, true, true), true);
        assertTrue(h.getHasAlphaLayer());
        assertTrue(h.isAlphaMask());
        assertTrue(h.isAlphaOpaque());
    }

    @Test public void classificationAfterUnload() throws Exception {
        DrawablePrim p = prim();
        DrawableFaceTexture h = primHolder(p);
        // Never loaded: today's placeholder classification.
        assertEquals("never-loaded -> opaque placeholder mask", 1,
                mask(p, h, 2, true));
        // Tattoo layer loaded, then unloaded (refresh/Flush):
        // stays in the blended pass, never flips opaque.
        h.OnResourceReady(fakeTex(true, false, false), true);
        assertEquals("loaded tattoo -> pass 2", 2, mask(p, h, 2, true));
        h.GLCleanup();
        assertEquals("unloaded tattoo stays pass 2", 2, mask(p, h, 2, true));
        assertEquals("unloaded tattoo mask in pass 1 query", 2,
                mask(p, h, 1, true));
        // Skin loaded then unloaded: stays opaque (legs fence).
        DrawableFaceTexture skin = holder(UUID.randomUUID());
        skin.OnResourceReady(fakeTex(true, true, true), true);
        skin.GLCleanup();
        assertEquals("unloaded skin stays pass 1", 1, mask(p, skin, 1, true));
        // HUD pass 3 / ES1 classification arm unchanged: same
        // verdict inputs give the 9.35 answers.
        assertEquals("HUD pass3 alpha verdict -> 2", 2, mask(p, h, 3, true));
        assertEquals("HUD pass3 no-alpha -> 1", 1,
                mask(p, holder(UUID.randomUUID()), 3, true));
        assertEquals("ES1 alpha verdict -> 2", 2, mask(p, h, 2, false));
        assertEquals("ES1 no-alpha -> 1", 1,
                mask(p, holder(UUID.randomUUID()), 2, false));
    }

    @Test public void suppressPlaceholderPredicate() throws Exception {
        // Known-alpha, ever loaded, currently unloaded: suppress.
        DrawableFaceTexture h = holder(UUID.randomUUID());
        assertFalse("never-loaded keeps placeholder", suppress(h));
        h.OnResourceReady(fakeTex(true, false, false), true);
        assertFalse("loaded draws", suppress(h));
        h.GLCleanup();
        assertTrue("known-alpha unloaded suppresses", suppress(h));
        h.OnResourceReady(null, true);
        assertTrue("still suppresses after null delivery", suppress(h));
        // Reload landing ends suppression.
        h.OnResourceReady(fakeTex(true, false, false), true);
        assertFalse("reloaded draws", suppress(h));

        // Auto-mask verdict alone (2-component texture) counts.
        DrawableFaceTexture maskOnly = holder(UUID.randomUUID());
        maskOnly.OnResourceReady(fakeTex(false, true, false), true);
        maskOnly.GLCleanup();
        assertTrue("alphaMask-only unloaded suppresses", suppress(maskOnly));

        // Skin / opaque / no-alpha: placeholder is correct, draw.
        DrawableFaceTexture skin = holder(UUID.randomUUID());
        skin.OnResourceReady(fakeTex(true, true, true), true);
        skin.GLCleanup();
        assertFalse("alphaOpaque skin never suppresses", suppress(skin));
        DrawableFaceTexture plain = holder(UUID.randomUUID());
        plain.OnResourceReady(fakeTex(false, false, false), true);
        plain.GLCleanup();
        assertFalse("no-alpha never suppresses", suppress(plain));
    }

    @Test public void verdictCacheSeedsFreshHolder() throws Exception {
        // Re-wear / TE-rebuild route (t=93s): a fresh holder for
        // a texture seen before classifies from the cached
        // verdict before its first load lands.
        UUID uuid = UUID.randomUUID();
        DrawableFaceTexture first = holder(uuid);
        first.OnResourceReady(fakeTex(true, false, false), true);
        DrawableFaceTexture fresh = holder(uuid);
        assertTrue("fresh holder seeded hasAlphaLayer",
                fresh.getHasAlphaLayer());
        assertFalse(fresh.isAlphaOpaque());
        assertTrue("seeded holder counts as everLoaded", everLoaded(fresh));
        assertTrue("seeded known-alpha suppresses placeholder",
                suppress(fresh));
        DrawablePrim p = prim();
        assertEquals("seeded tattoo classifies pass 2 pre-load", 2,
                mask(p, fresh, 2, true));

        UUID skinUuid = UUID.randomUUID();
        holder(skinUuid).OnResourceReady(fakeTex(true, true, true), true);
        DrawableFaceTexture freshSkin = holder(skinUuid);
        assertTrue("seeded skin alphaOpaque", freshSkin.isAlphaOpaque());
        assertFalse("seeded skin draws placeholder", suppress(freshSkin));
        assertEquals("seeded skin classifies pass 1 pre-load", 1,
                mask(p, freshSkin, 1, true));

        // Unknown UUID: untouched fresh-holder behaviour.
        DrawableFaceTexture unknown = holder(UUID.randomUUID());
        assertFalse(unknown.getHasAlphaLayer());
        assertFalse(everLoaded(unknown));
        assertFalse(suppress(unknown));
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

    @Test public void drawSiteAndFencePins() throws Exception {
        String holderJava = read("app/src/main/java/com/lumiyaviewer/lumiya/"
                + "render/drawable/DrawableFaceTexture.java");
        // Verdicts are never cleared on unload/null again.
        assertFalse(holderJava.contains("this.hasAlphaLayer = false"));
        assertFalse(holderJava.contains("this.alphaMask = false"));
        assertFalse(holderJava.contains("this.alphaOpaque = false"));
        assertTrue(holderJava.contains("everLoaded"));
        assertTrue(holderJava.contains("suppressPlaceholderDraw"));
        // Live media substitution disqualifies suppression,
        // exactly as it disqualifies the mask/opaque verdicts.
        assertTrue("media disqualifier shared by verdicts + suppress",
                count(holderJava, "hasLiveMediaSurface") >= 4);

        String primJava = read("app/src/main/java/com/lumiyaviewer/lumiya/"
                + "render/drawable/DrawablePrim.java");
        // All three draw paths (DrawFace, DrawFaceFast20,
        // DrawRigged30) guard the placeholder geometry, gated
        // off HUD pass 3; DrawFace also gates on GL20 and
        // leaves the selection highlight drawing.
        assertEquals("three placeholder guards", 3,
                count(primJava, "suppressPlaceholderDraw()"));
        assertTrue("HUD pass 3 gate", count(primJava, "!= 3") >= 3);
        // 9.35 staging pins retained (cutoff seam untouched).
        // 9.77: fourth staging is the glow-source arm
        // (pass 1 traversal, same classificationCutoff).
        assertEquals("five pass-gated cutoff stagings (9.95 caster arm)", 5,
                count(primJava, "classificationCutoff(draw, passMask)"));
        // Floors: prim_30 as shipped in 9.35; prim.fsh
        // floor staged since 9.79 (pass2 0.004/HUD 0.1).
        String prim30 = read("app/src/main/assets/shaders/prim_30.fsh");
        assertTrue(prim30.contains("max(0.004, uAlphaCutoff)"));
        String prim = read("app/src/main/assets/shaders/prim.fsh");
        assertTrue(prim.contains("uAlphaFloor > 0.0 ? uAlphaFloor : 0.1"));
    }
}
