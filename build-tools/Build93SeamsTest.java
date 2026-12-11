import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.content.Context;
import android.os.Looper;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import com.lumiyaviewer.lumiya.media.WebViewMediaSurface;
import com.lumiyaviewer.lumiya.slproto.prims.SLMediaEntry;
import com.lumiyaviewer.lumiya.ui.render.InsetColoringLayout;
import com.lumiyaviewer.lumiya.ui.render.WorldViewActivity;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;

/**
 * BUILD 9.3-diag rig proof for the build's five scopes:
 *
 *  - Scope A (full-screen fill): the content column's
 *    fitsSystemWindows neutralization (the convicted
 *    source of the primary-dark bands in Nessa's 9.2
 *    screenshots: status-bar height at top in both
 *    orientations, cutout depth on the landscape left),
 *    the decor-fits API gate, and the WINDOW staging
 *    line. The actual edge-to-edge fill on her phone is
 *    device-graded.
 *  - Scope B (controls grid): the 2x4 grid seam, the
 *    per-cell visibility rule (MINI hides Reload/Stop/
 *    Zoom as INVISIBLE cells so the grid holds its shape
 *    and Keyboard keeps its cell -- the pre-9.3 single
 *    row overflowed portrait width and clipped Keyboard
 *    off the right edge), and the built panel tree:
 *    header, two rows of four, Done below, nothing
 *    overflowing a portrait-width measure.
 *  - Scope D (floating panel): the minimize body
 *    visibility, the drag clamp table, and the panel's
 *    callback routing. Drag/minimize on the glass is
 *    device-graded.
 *  - Scope C (video round 2): the capture-mode decision
 *    (PixelCopy needs the API and an Activity behind the
 *    host to own the capture window), the staging names,
 *    and the started-surface contract: an application-
 *    context host keeps the 9.2 draw arrangement whole
 *    (software layer, host attachment), while an
 *    activity host selects PixelCopy -- or, where the
 *    sandbox cannot show the capture dialog, the staged
 *    draw fallback. Whether PixelCopy delivers video
 *    pixels on her phone is device-graded.
 *  - Scope E's decision rule lives in TouchModelTest
 *    (the visibility table + the focus-release half of
 *    the button's end state).
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class Build93SeamsTest {

    // ---------- helpers (the tree's rig idiom) ----------

    static Object callStatic(Class<?> cls, String name, Class<?>[] types,
                             Object... args) throws Exception {
        Method m = cls.getDeclaredMethod(name, types);
        m.setAccessible(true);
        return m.invoke(null, args);
    }

    static Object getField(Object target, Class<?> cls, String name) throws Exception {
        Field f = cls.getDeclaredField(name);
        f.setAccessible(true);
        return f.get(target);
    }

    static void idleMain() {
        Shadows.shadowOf(Looper.getMainLooper()).idle();
    }

    @After
    public void resetHost() {
        WebViewMediaSurface.setImeHost(null);
    }

    // ---------- Scope B: the grid ----------

    @Test
    public void gridIsTwoRowsOfFourWithDoneBelow() {
        String[][] grid = WorldViewActivity.mediaBarGridLabels();
        assertEquals(2, grid.length);
        assertEquals(4, grid[0].length);
        assertEquals(4, grid[1].length);
        assertEquals("Play", grid[0][0]);
        assertEquals("Back", grid[0][1]);
        assertEquals("Fwd", grid[0][2]);
        assertEquals("Home", grid[0][3]);
        assertEquals("Reload", grid[1][0]);
        assertEquals("Stop", grid[1][1]);
        assertEquals("Zoom", grid[1][2]);
        assertEquals("Keyboard", grid[1][3]);
    }

    @Test
    public void cellVisibilityKeepsTheGridShapeInMiniMode() {
        int[] full = WorldViewActivity.mediaBarCellVisibility(false);
        assertEquals(8, full.length);
        for (int i = 0; i < 8; i++) {
            assertEquals("full mode: every cell visible (cell " + i + ")",
                    View.VISIBLE, full[i]);
        }
        int[] mini = WorldViewActivity.mediaBarCellVisibility(true);
        assertEquals(8, mini.length);
        for (int i = 0; i < 4; i++) {
            assertEquals("mini mode: row 1 stays visible (cell " + i + ")",
                    View.VISIBLE, mini[i]);
        }
        assertEquals("mini mode: Reload leaves an empty cell, not a collapse",
                View.INVISIBLE, mini[4]);
        assertEquals("mini mode: Stop leaves an empty cell",
                View.INVISIBLE, mini[5]);
        assertEquals("mini mode: Zoom leaves an empty cell",
                View.INVISIBLE, mini[6]);
        assertEquals("mini mode: Keyboard keeps its own cell (the 9.2 fault "
                + "was this button clipped off a single row's right edge)",
                View.VISIBLE, mini[7]);
    }

    @Test
    public void builtPanelTreeMatchesTheSpec() {
        Context context = RuntimeEnvironment.getApplication();
        final List<Integer> cells = new ArrayList<>();
        final boolean[] done = {false};
        final boolean[] minimize = {false};
        WorldViewActivity.MediaPanelViews views = WorldViewActivity.buildMediaPanel(
                context, new WorldViewActivity.MediaPanelCallbacks() {
                    @Override
                    public void onCell(int index) {
                        cells.add(index);
                    }

                    @Override
                    public void onDone() {
                        done[0] = true;
                    }

                    @Override
                    public void onToggleMinimize() {
                        minimize[0] = true;
                    }
                });
        LinearLayout panel = views.panel;
        assertEquals(LinearLayout.VERTICAL, panel.getOrientation());
        assertEquals("header, row1, row2, done", 4, panel.getChildCount());
        assertSame(panel.getChildAt(0), views.header);
        assertSame(panel.getChildAt(1), views.row1);
        assertSame(panel.getChildAt(2), views.row2);
        assertSame(panel.getChildAt(3), views.doneButton);
        assertEquals(4, views.row1.getChildCount());
        assertEquals(4, views.row2.getChildCount());
        assertEquals(8, views.cells.length);
        String[][] labels = WorldViewActivity.mediaBarGridLabels();
        for (int i = 0; i < 8; i++) {
            assertEquals(labels[i / 4][i % 4],
                    views.cells[i].getText().toString());
            assertFalse("panel buttons never take view focus (9.0 rule)",
                    views.cells[i].isFocusable());
        }
        assertEquals("Done", views.doneButton.getText().toString());

        // Portrait-width layout: nothing overflows, Done
        // sits below the grid, the header above it.
        int width = 720;
        panel.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        panel.layout(0, 0, width, panel.getMeasuredHeight());
        for (int i = 0; i < 8; i++) {
            View cell = views.cells[i];
            View row = (View) cell.getParent();
            assertTrue("cell " + i + " inside its row",
                    cell.getLeft() >= 0 && cell.getRight() <= row.getWidth());
            assertTrue("row inside the panel", row.getRight() <= width);
        }
        assertTrue("header above the grid",
                views.header.getBottom() <= views.row1.getTop());
        assertTrue("Done below the grid",
                views.doneButton.getTop() >= views.row2.getBottom());

        // Callback routing: grid index, Done, minimize.
        views.cells[7].performClick();
        assertEquals(1, cells.size());
        assertEquals(Integer.valueOf(7), cells.get(0));
        views.cells[0].performClick();
        assertEquals(Integer.valueOf(0), cells.get(1));
        views.doneButton.performClick();
        assertTrue(done[0]);
        views.minimizeButton.performClick();
        assertTrue(minimize[0]);
    }

    private static void assertSame(Object expected, Object actual) {
        assertTrue("expected the same view instance", expected == actual);
    }

    // ---------- Scope D: minimize + drag decisions ----------

    @Test
    public void minimizeBodyVisibility() {
        assertEquals(View.GONE, WorldViewActivity.mediaPanelBodyVisibility(true));
        assertEquals(View.VISIBLE, WorldViewActivity.mediaPanelBodyVisibility(false));
    }

    @Test
    public void dragClampKeepsThePanelInsideItsParent() {
        assertEquals(50, WorldViewActivity.clampPanelMargin(50, 1000, 300));
        assertEquals(0, WorldViewActivity.clampPanelMargin(-5, 1000, 300));
        assertEquals(700, WorldViewActivity.clampPanelMargin(900, 1000, 300));
        assertEquals(700, WorldViewActivity.clampPanelMargin(700, 1000, 300));
        assertEquals("panel wider than parent pins to 0",
                0, WorldViewActivity.clampPanelMargin(10, 200, 300));
        assertEquals("unmeasured parent pins to 0",
                0, WorldViewActivity.clampPanelMargin(10, 0, 300));
    }

    // ---------- Scope A: the window ----------

    @Test
    public void decorFitsCallIsApi30Plus() {
        assertFalse(WorldViewActivity.usesDecorFitsCall(26));
        assertFalse(WorldViewActivity.usesDecorFitsCall(29));
        assertTrue(WorldViewActivity.usesDecorFitsCall(30));
        assertTrue(WorldViewActivity.usesDecorFitsCall(34));
    }

    @Test
    public void neutralizeContentInsetsStripsTheColumnPadding() {
        Context context = RuntimeEnvironment.getApplication();
        InsetColoringLayout insets = new InsetColoringLayout(context);
        LinearLayout column = new LinearLayout(context);
        column.setFitsSystemWindows(true);
        column.setPadding(11, 84, 13, 42);
        insets.addView(column);
        assertTrue(WorldViewActivity.neutralizeContentInsets(insets));
        assertFalse("the flag that re-applies insets as padding is off",
                column.getFitsSystemWindows());
        assertEquals(0, column.getPaddingLeft());
        assertEquals(0, column.getPaddingTop());
        assertEquals(0, column.getPaddingRight());
        assertEquals(0, column.getPaddingBottom());
        assertFalse("no container, nothing to neutralize",
                WorldViewActivity.neutralizeContentInsets(null));
        assertFalse("no column, nothing to neutralize",
                WorldViewActivity.neutralizeContentInsets(
                        new InsetColoringLayout(context)));
    }

    // ---------- Scope C, as superseded by 9.6: virtual display, draw fallback ----------

    @Test
    public void captureModeDecisionTable() throws Exception {
        Class<?>[] sig = new Class<?>[]{boolean.class, boolean.class};
        // BUILD 9.6-diag: virtual display when supported,
        // 9.4 draw otherwise / as runtime fallback.
        assertEquals(1, (int) (Integer) callStatic(
                WebViewMediaSurface.class, "captureModeFor", sig, true, true));
        assertEquals(1, (int) (Integer) callStatic(
                WebViewMediaSurface.class, "captureModeFor", sig, true, false));
        assertEquals(0, (int) (Integer) callStatic(
                WebViewMediaSurface.class, "captureModeFor", sig, false, true));
        assertEquals("virtual path uses no software layer",
                View.LAYER_TYPE_NONE, (int) (Integer) callStatic(
                        WebViewMediaSurface.class, "captureLayerTypeForMode",
                        new Class<?>[]{int.class}, 1));
        assertEquals("draw fallback keeps 9.2's software layer",
                View.LAYER_TYPE_SOFTWARE, (int) (Integer) callStatic(
                        WebViewMediaSurface.class, "captureLayerTypeForMode",
                        new Class<?>[]{int.class}, 0));
    }

    @Test
    public void appContextHostKeepsTheDrawArrangement() throws Exception {
        Context context = RuntimeEnvironment.getApplication();
        FrameLayout host = new FrameLayout(context);
        WebViewMediaSurface.setImeHost(host);
        SLMediaEntry entry = new SLMediaEntry();
        entry.currentURL = "https://example.com/page";
        entry.homeURL = "https://example.com/page";
        WebViewMediaSurface surface =
                new WebViewMediaSurface(context, entry, 256, 512, false);
        surface.start();
        idleMain();
        android.webkit.WebView view = (android.webkit.WebView)
                getField(surface, WebViewMediaSurface.class, "webView");
        assertNotNull(view);
        Object presentation = getField(surface,
                WebViewMediaSurface.class, "presentation");
        if (presentation != null) {
            assertEquals("virtual path: nothing joins the physical host",
                    0, host.getChildCount());
            assertEquals(View.LAYER_TYPE_NONE, view.getLayerType());
            assertEquals(1.0f, view.getAlpha(), 0.0001f);
        } else {
            assertEquals("sandbox fallback: WebView joins the host",
                    1, host.getChildCount());
            assertEquals(View.LAYER_TYPE_SOFTWARE, view.getLayerType());
            assertEquals("host ghost alpha", 0.03f, view.getAlpha(), 0.0001f);
            assertTrue("translated outside the visible area",
                    view.getTranslationX() < 0 && view.getTranslationY() < 0);
        }
        surface.destroy();
        idleMain();
        assertEquals("destroy detaches the view from the host",
                0, host.getChildCount());
        assertNull(getField(surface, WebViewMediaSurface.class, "presentation"));
        assertNull(getField(surface, WebViewMediaSurface.class, "virtualDisplay"));
        assertNull(getField(surface, WebViewMediaSurface.class, "imageReader"));
        WebViewMediaSurface.setImeHost(null);
    }

    @Test
    public void activityHostUsesVirtualDisplayOrDrawFallback() throws Exception {
        ActivityController<Activity> controller =
                Robolectric.buildActivity(Activity.class).create().start().resume().visible();
        try {
            Activity activity = controller.get();
            FrameLayout host = new FrameLayout(activity);
            activity.setContentView(host);
            WebViewMediaSurface.setImeHost(host);
            SLMediaEntry entry = new SLMediaEntry();
            entry.currentURL = "https://example.com/page";
            entry.homeURL = "https://example.com/page";
            WebViewMediaSurface surface =
                    new WebViewMediaSurface(activity, entry, 256, 512, false);
            surface.start();
            idleMain();
            Object presentation = getField(surface,
                    WebViewMediaSurface.class, "presentation");
            assertEquals(presentation != null ? 0 : 1, host.getChildCount());
            surface.destroy();
            idleMain();
            assertEquals("destroy detaches; nothing left behind",
                    0, host.getChildCount());
        } finally {
            WebViewMediaSurface.setImeHost(null);
            controller.pause().stop().destroy();
        }
    }
}
