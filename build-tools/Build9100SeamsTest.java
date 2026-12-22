import static org.junit.Assert.*;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import java.nio.file.*;
import java.util.*;
import com.lumiyaviewer.lumiya.slproto.llsd.types.*;
import com.lumiyaviewer.lumiya.slproto.prims.*;

/* BUILD 9.100 seams: legacy material parity (kitchen),
 * hover send success-only dedup wiring, cache residuals. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, manifest = Config.NONE)
public class Build9100SeamsTest {
    static final UUID NORM = UUID.fromString(
        "cccccccc-0000-0000-0000-000000000002");
    static final UUID SPEC = UUID.fromString(
        "cccccccc-0000-0000-0000-000000000003");

    private static String src(String p) throws Exception {
        return new String(Files.readAllBytes(Paths.get(
            "../app/src/main/java/com/lumiyaviewer/lumiya/"
            + p)), "UTF-8");
    }
    private static String shader(String p) throws Exception {
        return new String(Files.readAllBytes(Paths.get(
            "../app/src/main/assets/shaders/" + p)), "UTF-8");
    }
    private static SLMaterial legacy(boolean spec) {
        ArrayList<LLSDMap.LLSDMapEntry> e =
            new ArrayList<LLSDMap.LLSDMapEntry>();
        e.add(new LLSDMap.LLSDMapEntry("NormMap",
            new LLSDUUID(NORM)));
        e.add(new LLSDMap.LLSDMapEntry("NormRepeatX",
            new LLSDInt(20000)));
        e.add(new LLSDMap.LLSDMapEntry("NormRepeatY",
            new LLSDInt(10000)));
        if (spec) {
            e.add(new LLSDMap.LLSDMapEntry("SpecMap",
                new LLSDUUID(SPEC)));
            e.add(new LLSDMap.LLSDMapEntry("SpecRepeatX",
                new LLSDInt(30000)));
        }
        e.add(new LLSDMap.LLSDMapEntry("SpecExp",
            new LLSDInt(200)));
        e.add(new LLSDMap.LLSDMapEntry("EnvIntensity",
            new LLSDInt(128)));
        return SLMaterial.fromLLSD(new LLSDMap(
            e.toArray(new LLSDMap.LLSDMapEntry[0])));
    }

    @Test public void legacyMapUvIndependentOfTe() {
        FaceMaterial fm = FaceMaterial.fromLegacy(
            legacy(true), 0);
        float[] expectN = FaceMaterial.uvMatrix(
            2f, 1f, 0f, 0f, 0f);
        float[] expectS = FaceMaterial.uvMatrix(
            3f, 1f, 0f, 0f, 0f);
        assertArrayEquals(expectN, fm.normalMatrix, 1e-6f);
        assertArrayEquals(expectS, fm.specularMatrix, 1e-6f);
        assertEquals(200f, fm.specularExponent, 0f);
        assertEquals(128f / 255f, fm.envIntensity, 1e-6f);
    }

    @Test public void normalOnlyKeepsShinySynthesis() {
        for (int lvl = 0; lvl <= 3; lvl++) {
            FaceMaterial fm = FaceMaterial.fromLegacy(
                legacy(false), lvl);
            float i = 0.25f * lvl;
            // BUILD 9.102: Firestorm-LUT synthesis
            // (exponent 368*i^2, linearized tint),
            // was raw tint / exponent i*255.
            assertEquals((float) Math.pow(i, 2.2),
                fm.specularColor[0], 1e-6f);
            assertEquals(i, fm.envIntensity, 0f);
            assertEquals(368f * i * i,
                fm.specularExponent, 1e-3f);
            assertNotNull(fm.normalMatrix);
            assertNull(fm.specularTexture);
        }
    }

    @Test public void shaderAlphaSemantics() throws Exception {
        for (String f : new String[]{"prim.fsh",
                "prim_30.fsh", "prim_opaque.fsh",
                "prim_opaque_30.fsh"}) {
            String s = shader(f);
            assertTrue(f, s.contains("envScale = sp.a"));
            assertTrue(f, s.contains(
                "uEnvIntensity * envScale * fres"));
            assertTrue(f, s.contains(
                "exponent = exponent *")
                && s.contains("sNormalTexture, nUv).a"));
            assertFalse(f, s.contains(
                "sp.a > 0.001 ? sp.a : 1.0"));
        }
    }

    @Test public void hoverSendWiring() throws Exception {
        String s = src("ui/render/WorldViewActivity.java");
        assertTrue(s.contains("performWithResult(url,"));
        assertTrue(s.contains("url == null || url.isEmpty()"));
        int send = s.indexOf("private void sendHoverHeight()");
        int dedup = s.indexOf("hoverLastSentZ = z;", send);
        int code = s.indexOf("result.code >= 200", send);
        assertTrue(dedup > code && code > send);
    }

    @Test public void cacheResiduals() throws Exception {
        String mesh = src("res/mesh/MeshCache.java");
        assertTrue(mesh.contains("\".tmp-\""));
        assertFalse(mesh.contains(
            "getAbsolutePath() + \".tmp\")"));
        String set = src(
            "ui/settings/SettingsFragment.java");
        int epoch = set.indexOf("bumpAllRefreshEpochs()");
        int del = set.indexOf("clearTextureDisk(");
        assertTrue(epoch >= 0 && del > epoch);
        String cap = src(
            "slproto/prims/PrimVolumeFace.java");
        assertTrue(cap.contains(
            "(float) i10 / size2, (float) i14 / size2"));
    }
}
