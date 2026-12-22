import static org.junit.Assert.*;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import java.nio.file.*;
import java.util.*;
import com.lumiyaviewer.lumiya.render.spatial.LodTier;
import com.lumiyaviewer.lumiya.slproto.llsd.types.*;
import com.lumiyaviewer.lumiya.slproto.prims.*;

/* BUILD 9.102 seams: kitchen cabinet triangles.
 * Carrier located as code-proven divergences vs
 * Firestorm, NOT device-convicted: (1) LodTier.FACTOR
 * 1.0 vs Firestorm 2.0 dropped cabinet panels
 * (diag ~1.1-1.5) to MID/lowest LOD at 5-9 m;
 * (2) shiny synthesis exponent fixed 51 + raw spec
 * tint vs Firestorm LUT 368*intensity^2 and a
 * linearized tint. Dev tools removed (clean build).
 * Rig only; device verdict pending. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, manifest = Config.NONE)
public class Build9102SeamsTest {
    private static String src(String p) throws Exception {
        return new String(Files.readAllBytes(Paths.get(
            "../app/src/main/java/com/lumiyaviewer/lumiya/"
            + p)), "UTF-8");
    }

    @Test public void lodFactorFirestormParity() {
        assertEquals(2.0f, LodTier.FACTOR, 0.0f);
    }

    @Test public void cabinetPanelsStayFull() {
        // Scan scales/distances (kitchen9102 desk):
        // door overlay diag 1.10 at 8 m, grey panel
        // diag 1.22 at 8.9 m, column diag 1.54 at
        // 8.9 m. Factor 1.0 gave tan 0.146/0.145/
        // 0.184 (all MID); Firestorm factor 2.0
        // gives ~0.328/0.327/0.413 (all FULL).
        float[][] cases = {
            {1.10f, 8.0f}, {1.22f, 8.9f}, {1.54f, 8.9f}};
        for (float[] c : cases) {
            float tan = LodTier.tan(c[0], c[1]);
            assertTrue("diag " + c[0] + " @" + c[1]
                + " tan " + tan, tan >= LodTier.TAN_FULL);
            assertEquals(LodTier.FULL,
                LodTier.tierForTan(tan));
        }
        assertEquals(0.328f, LodTier.tan(1.10f, 8.0f), 0.002f);
        assertEquals(0.327f, LodTier.tan(1.22f, 8.9f), 0.002f);
        assertEquals(0.413f, LodTier.tan(1.54f, 8.9f), 0.002f);
    }

    @Test public void shinySynthesisFirestormLut() {
        assertNull(FaceMaterial.fromShiny(0));
        float[] exponents = {23.0f, 92.0f, 207.0f};
        for (int lvl = 1; lvl <= 3; lvl++) {
            float i = 0.25f * lvl;
            FaceMaterial fm = FaceMaterial.fromShiny(lvl);
            assertNotNull(fm);
            assertFalse(fm.pbr);
            assertFalse(fm.fromLegacy);
            // Firestorm specular LUT exponent:
            // 368 * intensity^2 (was fixed 51).
            assertEquals(exponents[lvl - 1],
                fm.specularExponent, 0.001f);
            assertEquals(368.0f * i * i,
                fm.specularExponent, 0.001f);
            // Spec tint linearized (was raw i).
            float lin = (float) Math.pow(i, 2.2);
            for (int ch = 0; ch < 3; ch++) {
                assertEquals(lin, fm.specularColor[ch],
                    0.0001f);
            }
            assertEquals(i, fm.envIntensity, 0.0f);
            assertEquals(i, fm.specularIntensity, 0.0f);
            assertNull(fm.specularTexture);
            assertNull(fm.normalTexture);
        }
    }

    private static SLMaterial legacy(boolean spec) {
        ArrayList<LLSDMap.LLSDMapEntry> e =
            new ArrayList<LLSDMap.LLSDMapEntry>();
        e.add(new LLSDMap.LLSDMapEntry("NormMap",
            new LLSDUUID(UUID.fromString(
                "cccccccc-0000-0000-0000-000000000002"))));
        if (spec) {
            e.add(new LLSDMap.LLSDMapEntry("SpecMap",
                new LLSDUUID(UUID.fromString(
                    "cccccccc-0000-0000-0000-000000000003"))));
        }
        e.add(new LLSDMap.LLSDMapEntry("SpecExp",
            new LLSDInt(200)));
        e.add(new LLSDMap.LLSDMapEntry("EnvIntensity",
            new LLSDInt(128)));
        return SLMaterial.fromLLSD(new LLSDMap(
            e.toArray(new LLSDMap.LLSDMapEntry[0])));
    }

    @Test public void legacyNoSpecShinySynthesis() {
        // No specular map: same synthesis as fromShiny
        // (was exponent i*255, raw tint).
        for (int lvl = 0; lvl <= 3; lvl++) {
            float i = 0.25f * lvl;
            FaceMaterial fm = FaceMaterial.fromLegacy(
                legacy(false), lvl);
            assertTrue(fm.fromLegacy);
            assertEquals(368.0f * i * i,
                fm.specularExponent, 0.001f);
            float lin = (float) Math.pow(i, 2.2);
            for (int ch = 0; ch < 3; ch++) {
                assertEquals(lin, fm.specularColor[ch],
                    0.0001f);
            }
            assertEquals(i, fm.envIntensity, 0.0f);
            assertNull(fm.specularTexture);
            assertNotNull(fm.normalTexture);
        }
    }

    @Test public void legacyWithSpecMapUntouched() {
        FaceMaterial fm = FaceMaterial.fromLegacy(
            legacy(true), 3);
        assertEquals(200f, fm.specularExponent, 0f);
        assertEquals(128f / 255f, fm.envIntensity, 1e-6f);
        assertEquals(1.0f, fm.specularColor[0], 0f);
        assertNotNull(fm.specularTexture);
    }

    /* BUILD 9.103: dev tools restored; presence form. */
    @Test public void devToolsRestored() throws Exception {
        assertNotNull(Class.forName(
            "com.lumiyaviewer.lumiya.ui.render.DevScan"));
        String wva = src("ui/render/WorldViewActivity.java");
        assertTrue(wva.contains("setupDevScanButton"));
        assertTrue(wva.contains("devScanSessionContext"));
        assertTrue(Files.exists(Paths.get(
            "../app/src/main/java/com/lumiyaviewer/"
            + "lumiya/ui/render/DevScan.java")));
    }
}
