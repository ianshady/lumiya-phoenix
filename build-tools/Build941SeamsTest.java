import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.lumiyaviewer.lumiya.ui.common.CompactTopBar;
import com.lumiyaviewer.lumiya.ui.render.WorldViewActivity;
import java.nio.file.Files;
import java.nio.file.Paths;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/**
 * BUILD 9.41 UI seams. Nessa: the filtered inventory view works
 * great, but the top bar is bigger in inventory than in the
 * world view -- the 75% compact top bar was supposed to apply
 * across the whole app -- and the filter summary text is ugly
 * and wraps badly squeezed between the buttons.
 *
 * Fix: WorldView's compact-bar code extracted verbatim to
 * ui/common/CompactTopBar (SearchView subtrees skipped so an
 * expanded search field is not crushed); ThemedActivity posts
 * it onto the AppCompat action_bar of every activity (no-op
 * for NoActionBar/dialog themes; WorldView's own toolbar has a
 * different id, so no double shrink); the inventory filter bar
 * becomes two rows -- buttons, then the summary full-width at
 * 13sp, max 2 lines ellipsized.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class Build941SeamsTest {

    @Test
    public void compactHeightIs75Percent() {
        assertEquals(42, CompactTopBar.height(56));
        assertEquals(36, CompactTopBar.height(48));
        assertEquals(126, CompactTopBar.height(168));
        assertEquals(1, CompactTopBar.height(0));
        // WorldView seam retained (9.12 pin) and delegates.
        assertEquals(42, WorldViewActivity.compactTopBarHeight(56));
        assertEquals(36, WorldViewActivity.compactTopBarHeight(48));
    }

    static String read(String rel) throws Exception {
        return new String(Files.readAllBytes(Paths.get(
                "../app/src/main/java/com/lumiyaviewer/lumiya/" + rel)),
                "UTF-8");
    }

    @Test
    public void wiringCompactBarAppWide() throws Exception {
        String themed = read("ui/common/ThemedActivity.java");
        assertTrue(themed.contains("postCompactTopBar"));
        assertTrue(themed.contains("androidx.appcompat.R.id.action_bar"));
        assertTrue(themed.contains("CompactTopBar.apply"));
        // Posted from both lifecycle points (idempotent recompute
        // from the theme actionBarSize, never from current height).
        assertTrue(themed.split("postCompactTopBar\\(\\)").length >= 3);

        String world = read("ui/render/WorldViewActivity.java");
        assertTrue(world.contains("CompactTopBar.apply(this, toolbar)"));
        assertTrue(world.contains("CompactTopBar.height"));
        // The moved implementation does not linger in WorldView.
        assertFalse(world.contains("compactTopBarChildren"));

        String bar = read("ui/common/CompactTopBar.java");
        assertTrue(bar.contains("SearchView"));
        assertTrue(bar.contains("0.75f"));
        assertFalse(bar.contains("DiagLog"));
    }

    @Test
    public void wiringFilterBarTwoRows() throws Exception {
        String frag = read("ui/inventory/InventoryFragment.java");
        int start = frag.indexOf("buildInventoryBars");
        int end = frag.indexOf("filterSpinner", start);
        String bars = frag.substring(start, end);
        // Filter bar vertical: button row, then summary row.
        assertTrue(bars.contains(
                "filter.setOrientation(LinearLayout.VERTICAL)"));
        assertTrue(bars.contains("filterSummary.setMaxLines(2)"));
        assertTrue(bars.contains("TextUtils.TruncateAt.END"));
        assertTrue(bars.contains("13.0f"));
        assertTrue(bars.contains("MATCH_PARENT"));
        // Same handlers and visibility machinery.
        assertTrue(bars.contains("showFilterDialog()"));
        assertTrue(bars.contains("filterUpButton"));
        assertTrue(bars.contains("filterClearButton"));
        assertFalse(bars.contains("DiagLog"));
    }
}
