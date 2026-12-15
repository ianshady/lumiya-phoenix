import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.nio.file.Files;
import java.nio.file.Paths;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

/**
 * BUILD 9.42 inventory-blank hardening seams. Nessa (2026-12-15):
 * inventory blank on 9.41, no screenshot. Two desk angles (layout/
 * top-bar; fragment/adapter/data) convicted nothing in the 9.41
 * delta -- every failure state is labelled, and the two-row filter
 * bar cannot collapse the weighted list. This build therefore does
 * NOT claim a convicted fix; it hardens the plausible blank paths:
 *
 *  - explicit MATCH_PARENT x WRAP_CONTENT layout params for the
 *    filter/selection bars (and filter row) instead of relying on
 *    LinearLayout.generateDefaultLayoutParams;
 *  - inventory_folder.xml LoadingLayout height 0dp + weight 1
 *    (canonical weighted child) instead of fill_parent + weight;
 *  - onCreateView redelivers lastEntryList to the fresh adapter
 *    and refreshes loading status, so a recreated view never sits
 *    on a fresh empty adapter waiting for redelivery;
 *  - applyFilterAndSelection refreshes loading status at its tail,
 *    closing apply-only paths (e.g. worn-set change under a worn
 *    filter) that could empty the view while the empty message
 *    stayed null -- a truly blank list area.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class Build942SeamsTest {

    static String read(String rel) throws Exception {
        return new String(Files.readAllBytes(Paths.get(
                "../app/src/main/java/com/lumiyaviewer/lumiya/" + rel)),
                "UTF-8");
    }

    static String readRes(String rel) throws Exception {
        return new String(Files.readAllBytes(Paths.get(
                "../app/src/main/res/" + rel)), "UTF-8");
    }

    @Test
    public void wiringExplicitBarLayoutParams() throws Exception {
        String frag = read("ui/inventory/InventoryFragment.java");
        int start = frag.indexOf("buildInventoryBars");
        int end = frag.indexOf("filterSpinner", start);
        String bars = frag.substring(start, end);
        // Filter and selection bars inserted with explicit
        // MATCH_PARENT x WRAP_CONTENT params, never bare addView.
        assertTrue(bars.contains("layout.addView(filter, 0,"));
        assertTrue(bars.contains("layout.addView(selection, 1,"));
        assertFalse(bars.contains("layout.addView(filter, 0);"));
        assertFalse(bars.contains("layout.addView(selection, 1);"));
        assertTrue(bars.split("MATCH_PARENT").length >= 4);
        // Filter row inside the vertical filter bar likewise.
        assertTrue(bars.contains("filter.addView(filterRow,"));
        assertFalse(bars.contains("filter.addView(filterRow);"));
    }

    @Test
    public void wiringRecreatedViewRedelivers() throws Exception {
        String frag = read("ui/inventory/InventoryFragment.java");
        int start = frag.indexOf("public View onCreateView");
        int end = frag.indexOf("onInventorySortOrderChanged", start);
        String create = frag.substring(start, end);
        // Fresh adapter is seeded from the retained entry list
        // before the filter pass, and loading status is refreshed
        // so the recreated view is never blank-empty.
        int seed = create.indexOf("setData(this.lastEntryList)");
        int apply = create.indexOf("applyFilterAndSelection()");
        assertTrue(seed >= 0);
        assertTrue(apply > seed);
        assertTrue(create.contains("updateLoadingStatus()"));
    }

    @Test
    public void wiringApplyRefreshesLoadingStatus() throws Exception {
        String frag = read("ui/inventory/InventoryFragment.java");
        int start = frag.indexOf("private void applyFilterAndSelection()");
        int end = frag.indexOf("private void updateInventoryBars", start);
        String apply = frag.substring(start, end);
        // Tail refresh, guarded so a detached/arg-less fragment
        // cannot crash in updateLoadingStatus.
        assertTrue(apply.contains("updateLoadingStatus()"));
        assertTrue(apply.contains("getArguments() != null"));
    }

    @Test
    public void wiringLoadingLayoutCanonicalWeight() throws Exception {
        String xml = readRes("layout/inventory_folder.xml");
        assertTrue(xml.contains("LoadingLayout"));
        assertTrue(xml.contains("android:layout_height=\"0dp\""));
        assertTrue(xml.contains("android:layout_weight=\"1.0\""));
        // The fill_parent height + weight combination is gone
        // from the LoadingLayout element.
        int start = xml.indexOf("LoadingLayout");
        int end = xml.indexOf(">", start);
        assertFalse(xml.substring(start, end)
                .contains("layout_height=\"fill_parent\""));
    }

    /**
     * Layout-params proof: root vertical MATCH x MATCH, two-row
     * filter bar MATCH x WRAP (~72dp of content), LoadingLayout
     * stand-in 0dp + weight 1 takes exactly the remainder and can
     * never be zeroed by the taller bar.
     */
    @Test
    public void weightedListTakesRemainder() {
        Context ctx = RuntimeEnvironment.getApplication();
        LinearLayout root = new LinearLayout(ctx);
        root.setOrientation(LinearLayout.VERTICAL);

        LinearLayout filter = new LinearLayout(ctx);
        filter.setOrientation(LinearLayout.VERTICAL);
        TextView row = new TextView(ctx);
        row.setText("Filter");
        row.setHeight(144); // ~48dp at xhdpi-ish scale, px here
        filter.addView(row, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        TextView summary = new TextView(ctx);
        summary.setText("All items");
        summary.setHeight(60);
        filter.addView(summary, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        root.addView(filter, 0, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));

        LinearLayout selection = new LinearLayout(ctx);
        selection.setVisibility(View.GONE);
        root.addView(selection, 1, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));

        View loading = new View(ctx);
        root.addView(loading, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1.0f));

        int w = View.MeasureSpec.makeMeasureSpec(1080,
                View.MeasureSpec.EXACTLY);
        int h = View.MeasureSpec.makeMeasureSpec(1920,
                View.MeasureSpec.EXACTLY);
        root.measure(w, h);
        root.layout(0, 0, 1080, 1920);

        assertEquals(204, filter.getMeasuredHeight());
        assertEquals(0, selection.getMeasuredHeight());
        assertEquals(1920 - 204, loading.getMeasuredHeight());
        assertTrue(loading.getMeasuredHeight() > 0);
        // Explicit params survived insertion unchanged.
        LinearLayout.LayoutParams lp =
                (LinearLayout.LayoutParams) filter.getLayoutParams();
        assertEquals(LinearLayout.LayoutParams.MATCH_PARENT, lp.width);
        assertEquals(LinearLayout.LayoutParams.WRAP_CONTENT, lp.height);
        LinearLayout.LayoutParams llp =
                (LinearLayout.LayoutParams) loading.getLayoutParams();
        assertEquals(0, llp.height);
        assertEquals(1.0f, llp.weight, 0.0f);
    }
}
