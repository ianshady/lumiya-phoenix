import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.lumiyaviewer.lumiya.ui.render.WorldViewActivity;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/** BUILD 9.12: compact (75%) top bar and bottom
 * navigation-shelf removal seams. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class Build912SeamsTest {

    @Test
    public void compactTopBarHeightIs75Percent() {
        // 56dp portrait action bar at density 3 = 168px -> 126px (42dp).
        assertEquals(126, WorldViewActivity.compactTopBarHeight(168));
        // 48dp landscape action bar at density 3 = 144px -> 108px (36dp).
        assertEquals(108, WorldViewActivity.compactTopBarHeight(144));
        assertEquals(42, WorldViewActivity.compactTopBarHeight(56));
        assertEquals(1, WorldViewActivity.compactTopBarHeight(0));
    }

    @Test
    public void immersiveFlagsHideNavigationShelf() {
        int flags = WorldViewActivity.immersiveSystemUiVisibility();
        // Previous fullscreen set retained.
        assertTrue((flags & 4096) != 0); // IMMERSIVE_STICKY
        assertTrue((flags & 1024) != 0); // LAYOUT_FULLSCREEN
        assertTrue((flags & 4) != 0);    // FULLSCREEN
        // Bottom shelf removal.
        assertTrue((flags & 512) != 0);  // LAYOUT_HIDE_NAVIGATION
        assertTrue((flags & 2) != 0);    // HIDE_NAVIGATION
    }

    @Test
    public void imeSeamRetained() {
        assertEquals(0, WorldViewActivity.imeBottomPadding(0));
        assertEquals(812, WorldViewActivity.imeBottomPadding(812));
        assertEquals(0, WorldViewActivity.imeBottomPadding(-5));
    }

    @Test
    public void sourcePins() throws Exception {
        String wv = new String(Files.readAllBytes(Paths.get(
                "../app/src/main/java/com/lumiyaviewer/lumiya/ui/render/WorldViewActivity.java")),
                StandardCharsets.UTF_8);
        assertTrue(wv.contains("applyCompactTopBar(toolbar)"));
        assertTrue(wv.contains("postCompactTopBar()"));
        assertTrue(wv.contains("BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE"));
        assertTrue(wv.contains("WindowInsets.Type.navigationBars()"));
        // 9.3 full-screen and 9.10 IME state retained.
        assertTrue(wv.contains("setDecorFitsSystemWindows(false)"));
        assertTrue(wv.contains("neutralizeContentInsets(worldViewBinding.insetsBackground)"));
        assertTrue(wv.contains("installImeInsets(worldViewBinding)"));
        assertTrue(wv.contains("WindowInsetsCompat.Type.ime()"));
    }
}
