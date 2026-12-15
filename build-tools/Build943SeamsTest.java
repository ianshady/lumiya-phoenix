import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.view.View;
import android.widget.Button;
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
 * BUILD 9.43 inventory-blank fix, convicted from the diag log
 * (lumiya-debug-log_7): adapterCount=392, monitor Loaded, data
 * fine, but filterBar measured full height (1080x2030), the
 * plain-View spacer 768x2018 with lp=0x-2 (0 x WRAP_CONTENT,
 * weight 1), summary height 0, weighted LoadingLayout 0.
 *
 * Cause: the 9.41 two-row filter bar introduced a plain
 * `new View(context)` spacer with height WRAP_CONTENT. Plain
 * View.onMeasure uses getDefaultSize, which returns the full
 * AT_MOST spec size, so the spacer expands to all available
 * height, the filter bar eats the screen and the weighted
 * list gets 0. (9.40 worked: the summary TextView was the
 * spacer and measures wrap properly. The 9.42 rig test used a
 * fixed-height TextView row and never included the spacer, so
 * it measured 204px and missed the device behaviour.)
 *
 * Fix: spacer height 0 (exact) instead of WRAP_CONTENT.
 * Audit: this was the only plain-View spacer in the app
 * (`new View(context)` occurs once); selectionSummary is a
 * TextView and the bar buttons are Buttons, both measure
 * wrap properly.
 *
 * Rig limitation, stated honestly: Robolectric runs the real
 * android-all View/LinearLayout measure code, so the
 * getDefaultSize mechanism and the hierarchy measure below do
 * exercise device AT_MOST semantics; what the rig cannot
 * reproduce is the exact device window insets/density that
 * gave 2030px on Nessa's phone, so heights here are asserted
 * structurally (spacer 0, filter bar = button row + summary,
 * list = remainder > 0), not against her exact pixels.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class Build943SeamsTest {

    static String read(String rel) throws Exception {
        return new String(Files.readAllBytes(Paths.get(
                "../app/src/main/java/com/lumiyaviewer/lumiya/" + rel)),
                "UTF-8");
    }

    @Test
    public void wiringSpacerHeightZeroExact() throws Exception {
        String frag = read("ui/inventory/InventoryFragment.java");
        int start = frag.indexOf("buildInventoryBars");
        int end = frag.indexOf("filterSpinner", start);
        String bars = frag.substring(start, end);
        // The plain-View spacer must be 0 x 0 with weight 1:
        // exact zero height, never WRAP_CONTENT (getDefaultSize
        // would return the full AT_MOST height on device).
        int spacer = bars.indexOf("filterRow.addView(new View(context),");
        assertTrue(spacer >= 0);
        String call = bars.substring(spacer,
                bars.indexOf("));", spacer) + 3);
        assertTrue(call, call.contains(
                "new LinearLayout.LayoutParams(0, 0, 1.0f)"));
        assertFalse(call, call.contains("WRAP_CONTENT"));
        // No other plain-View spacer in the inventory bars.
        assertEquals(1, bars.split("new View\\(context\\)").length - 1);
    }

    /**
     * Mechanism proof: a plain View measured with an AT_MOST
     * height spec (what WRAP_CONTENT produces) takes the full
     * spec size -- the device behaviour that ate the screen --
     * while an exact 0 height spec measures 0.
     */
    @Test
    public void plainViewWrapHeightTakesFullAtMost() {
        Context ctx = RuntimeEnvironment.getApplication();
        View spacer = new View(ctx);
        int w = View.MeasureSpec.makeMeasureSpec(768,
                View.MeasureSpec.AT_MOST);
        int hWrap = View.MeasureSpec.makeMeasureSpec(2018,
                View.MeasureSpec.AT_MOST);
        spacer.measure(w, hWrap);
        assertEquals(2018, spacer.getMeasuredHeight());

        View fixed = new View(ctx);
        int hZero = View.MeasureSpec.makeMeasureSpec(0,
                View.MeasureSpec.EXACTLY);
        fixed.measure(w, hZero);
        assertEquals(0, fixed.getMeasuredHeight());
    }

    /**
     * Measured hierarchy mirroring buildInventoryBars after the
     * fix: vertical root EXACTLY 1080x2072, two-row filter bar
     * (horizontal row: Filter button, 0x0 weight-1 spacer,
     * Clear button; summary TextView below), selection bar
     * GONE, weighted LoadingLayout stand-in 0dp + weight 1.
     * The spacer must measure 0 high, the filter bar only its
     * content, and the list the remainder.
     */
    @Test
    public void filterBarDoesNotEatScreen() {
        Context ctx = RuntimeEnvironment.getApplication();
        LinearLayout root = new LinearLayout(ctx);
        root.setOrientation(LinearLayout.VERTICAL);

        LinearLayout filter = new LinearLayout(ctx);
        filter.setOrientation(LinearLayout.VERTICAL);
        LinearLayout filterRow = new LinearLayout(ctx);
        filterRow.setOrientation(LinearLayout.HORIZONTAL);
        Button filterButton = new Button(ctx);
        filterButton.setText("Filter");
        filterRow.addView(filterButton);
        View spacer = new View(ctx);
        filterRow.addView(spacer,
                new LinearLayout.LayoutParams(0, 0, 1.0f));
        Button clearButton = new Button(ctx);
        clearButton.setText("Clear");
        filterRow.addView(clearButton);
        filter.addView(filterRow, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        TextView summary = new TextView(ctx);
        summary.setText("All items");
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
        int h = View.MeasureSpec.makeMeasureSpec(2072,
                View.MeasureSpec.EXACTLY);
        root.measure(w, h);
        root.layout(0, 0, 1080, 2072);

        assertEquals(0, spacer.getMeasuredHeight());
        assertTrue(spacer.getMeasuredWidth() > 0);
        int content = filterRow.getMeasuredHeight()
                + summary.getMeasuredHeight();
        assertEquals(content, filter.getMeasuredHeight());
        assertTrue(filter.getMeasuredHeight() < 2072 / 2);
        assertEquals(0, selection.getMeasuredHeight());
        assertEquals(2072 - filter.getMeasuredHeight(),
                loading.getMeasuredHeight());
        assertTrue(loading.getMeasuredHeight() > 0);
    }
}
