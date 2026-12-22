import static org.junit.Assert.*;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import java.nio.file.*;
import com.lumiyaviewer.lumiya.ui.render.DevScan;

/* BUILD 9.103: dev tool restored again at Nessa's
 * direction (9.101 shape, removed clean 9.102) with
 * scan defects fixed, to scan kitchen cabinets.
 * Rig only; verdict pending. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, manifest = Config.NONE)
public class Build9101SeamsTest {
    private static String src(String p) throws Exception {
        return new String(Files.readAllBytes(Paths.get(
            "../app/src/main/java/com/lumiyaviewer/lumiya/" + p)), "UTF-8");
    }
    @Test public void devButtonVisibility() {
        assertTrue(DevScan.devButtonVisible(true, true, false));
        assertTrue(DevScan.devButtonVisible(false, true, false));
        assertFalse(DevScan.devButtonVisible(true, false, false));
        assertFalse(DevScan.devButtonVisible(true, true, true));
    }
    @Test public void doubleTapCap() {
        assertTrue(DevScan.tryBeginScan(100000L));
        assertFalse(DevScan.tryBeginScan(100500L));
        assertTrue(DevScan.tryBeginScan(102000L));
    }
    @Test public void scanAppendShape() throws Exception {
        String a = DevScan.buildScan(null, "build: 9.103\n");
        String b = DevScan.buildScan(null, "build: 9.103\n");
        assertTrue(a.contains("DEV SCAN"));
        assertTrue(a.contains("selected: (nothing)"));
        assertTrue(a.contains("rendering state:"));
        // Append semantics: two sections in one file body.
        String both = a + b;
        assertEquals(2, both.split("END DEV SCAN").length - 1);
        assertEquals("lumiya-dev-scans.txt", DevScan.FILE_NAME);
    }
    @Test public void cabinetFieldsPinned() throws Exception {
        String d = src("ui/render/DevScan.java");
        for (String needle : new String[]{
                "appendTextureCacheState", "etc2v2", "astc6v2",
                "appendDrawable", "materialByte", "noteTexture",
                "advancedRendering", "materialsEnabled",
                "highQualityTextures", "sculpt/meshID",
                "extendedMeshFlags", "faceMaterial",
                "getDefaultTexture", "RenderMaterialIDs=null",
                "lastDeliveryRoute", "extraParamsCensus",
                "appliedTier", "decodedOrdinal", "pickedExempt",
                "roles=", "etc2v1", "astc6v1", "meshCache",
                "normalStats", "stateSummary"}) {
            assertTrue("DevScan missing " + needle, d.contains(needle));
        }
        String w = src("ui/render/WorldViewActivity.java");
        for (String needle : new String[]{
                "setupDevScanButton", "onDevScanButton",
                "high_quality_textures", "advanced_rendering",
                "gl_texture_compression", "build: 9.103",
                "renderContext.materialsEnabled", "<absent>"}) {
            assertTrue("WVA missing " + needle, w.contains(needle));
        }
    }
}
