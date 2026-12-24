import static org.junit.Assert.*;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import java.nio.file.*;
import com.lumiyaviewer.lumiya.ui.render.AdaptiveGraphics;
import com.lumiyaviewer.lumiya.render.GlowPass;
/* BUILD 9.94: Adaptive must not control the LOD setting; it
 * controls visible avatars 3 min / 16 max instead. Resolution
 * scaling audit: surface/viewport/FXAA/presenter all follow the
 * scaled size (no full-res downscale); the fixed-cost floors
 * that did not shrink were glow blur (flat 512 cap) and ZeroFG
 * generation (flat 750k cap), now scale-aware. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, manifest = Config.NONE)
public class Build994SeamsTest {
    private static String read(String p) throws Exception {
        return new String(Files.readAllBytes(Paths.get(p)), "UTF-8");
    }
    private static String src(String p) throws Exception {
        return read("../app/src/main/java/com/lumiyaviewer/lumiya/" + p);
    }
    @Test public void avatarGradingTable() {
        int[][] expect = {
            // user, L0, L1, L2, L3, L4
            {1, 3, 3, 3, 3, 3},
            {3, 3, 3, 3, 3, 3},
            {5, 5, 4, 4, 3, 3},
            {16, 16, 12, 9, 6, 3},
            {100, 16, 12, 9, 6, 3},
        };
        for (int[] row : expect) {
            int prev = Integer.MAX_VALUE;
            for (int lvl = 0; lvl <= 4; lvl++) {
                int v = AdaptiveGraphics.avatarLimitFor(row[0], lvl);
                assertEquals("user " + row[0] + " lvl " + lvl,
                        row[lvl + 1], v);
                assertTrue(v >= 3 && v <= 16);
                assertTrue(v <= prev);
                prev = v;
            }
        }
        assertEquals(3, AdaptiveGraphics.MIN_AVATARS);
        assertEquals(16, AdaptiveGraphics.MAX_AVATARS);
    }
    @Test public void lodNotControlledAvatarsGreyed()
            throws Exception {
        String go = src("GlobalOptions.java");
        assertFalse(go.contains("this.dynamicLodEnabled = true;"));
        assertTrue(go.contains("dynamicLodEnabled deliberately NOT forced"));
        String sf = src("ui/settings/SettingsFragment.java");
        int keys = sf.indexOf("ADAPTIVE_CONTROLLED_KEYS");
        String block = sf.substring(keys, keys + 600);
        assertTrue(block.contains("\"avatarCountLimit\""));
        assertFalse(block.contains("\"gl_dynamic_lod\""));
        assertTrue(sf.contains("avatarLimitFor(userAvatars, lvl)"));
        /* 9.122 intentional: impostor summary. */
        assertTrue(sf.contains(
                "avatarPref.setSummary(\"%s full avatars, largest on screen first (you count; picked avatar always full; past the limit clothed impostors, never naked)\")"));
        assertTrue(sf.contains("pref instanceof FriendlyEditTextPreference"));
        String perf = read("../app/src/main/res/xml/preferences_3d_perf.xml");
        assertTrue(perf.contains("full avatars (3-16, rest impostors)"));
        assertTrue(perf.contains("LOD not controlled"));
        assertFalse(perf.contains("avatar count unchanged"));
    }
    @Test public void avatarApplyAndRebuild() throws Exception {
        String act = src("ui/render/WorldViewActivity.java");
        assertTrue(act.contains("mGLView.setAvatarCountLimit(avatars);"));
        assertTrue(act.contains(
                "AdaptiveGraphics.avatarLimitFor(userAvatars, lvl)"));
        assertTrue(act.contains("* 131 + avatars;"));
        assertFalse(act.contains("avatar count unchanged"));
        String idx = src("render/spatial/SpatialObjectIndex.java");
        assertTrue(idx.contains(
                "if (avatarCountLimit == this.avatarCountLimit) return;"));
        assertTrue(idx.contains("this.spatialTree.setDrawListChanged();"));
    }
    @Test public void resolutionFixedCostsScale() throws Exception {
        // Glow blur: 75% portrait 810x1755 caps 512, 50% 540x1170
        // must be smaller (was also 512: identical blur cost).
        int[] hi = GlowPass.blurSize(810, 1755);
        int[] lo = GlowPass.blurSize(540, 1170);
        assertEquals(512, hi[1]);
        assertEquals(390, lo[1]);
        assertTrue(lo[0] * lo[1] < hi[0] * hi[1] * 3 / 4);
        int[] small = GlowPass.blurSize(320, 240);
        assertEquals(320, small[0]); assertEquals(240, small[1]);
        String cpp = read("../app/src/main/cpp/zerofg_presenter.cpp");
        assertTrue(cpp.contains("uint64_t scaled = px * 53ull / 100ull;"));
        assertTrue(cpp.contains("300000ull"));
        String ctl = src("ui/render/ZeroFgPresenterController.java");
        assertTrue(ctl.contains("BUILD 9.94: if a presenter already exists"));
    }
}
