import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.content.Intent;
import android.view.View;
import android.view.ViewGroup;
import com.lumiyaviewer.lumiya.R;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.render.WorldViewActivity;
import java.lang.reflect.Method;
import java.util.UUID;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;

/** BUILD 9.65: bottom control row fits on-screen in
 * every state (voice Talk + sitting stand, object
 * selected deselect, standing movement). Root cause
 * on 9.64: move pad + run toggle went INVISIBLE when
 * sitting/selected, reserving 224dp of dead width and
 * pushing stand/deselect off the right edge.
 * Red-first against clean 9.64 classes. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class Build965SeamsTest {

    static final UUID AGENT = UUID.fromString(
        "12345678-1234-1234-1234-123456789965");

    static View findByDescription(View root, String desc) {
        if (desc.equals(root.getContentDescription())) {
            return root;
        }
        if (root instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) root;
            for (int i = 0; i < g.getChildCount(); i++) {
                View v = findByDescription(g.getChildAt(i), desc);
                if (v != null) {
                    return v;
                }
            }
        }
        return null;
    }

    /* Measure + layout the real bottom row at an exact
     * dp width (density from the activity) and assert
     * every VISIBLE descendant lies inside the row. */
    static void assertRowFits(WorldViewActivity activity,
            ViewGroup row, int widthDp, String state) {
        float density = activity.getResources()
            .getDisplayMetrics().density;
        int w = (int) (widthDp * density);
        int h = (int) (240 * density);
        row.measure(
            View.MeasureSpec.makeMeasureSpec(w,
                View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(h,
                View.MeasureSpec.AT_MOST));
        row.layout(0, 0, w, row.getMeasuredHeight());
        assertFits(row, row, w, state + "@" + widthDp + "dp");
    }

    static void assertFits(View root, View v, int width,
            String state) {
        if (v.getVisibility() == View.VISIBLE) {
            int[] loc = new int[2];
            int[] rootLoc = new int[2];
            v.getLocationOnScreen(loc);
            root.getLocationOnScreen(rootLoc);
            int left = loc[0] - rootLoc[0];
            int right = left + v.getWidth();
            assertTrue(state + ": " + v + " left=" + left
                    + " right=" + right + " width=" + width,
                left >= 0 && right <= width);
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                assertFits(root, g.getChildAt(i), width, state);
            }
        }
    }

    @Test
    public void bottomRowFitsAllStates() throws Exception {
        UserManager.INSTANCE.getUserManager(AGENT);
        Intent intent = new Intent();
        intent.putExtra("activeAgentUUID", AGENT.toString());
        ActivityController<WorldViewActivity> controller =
            Robolectric.buildActivity(
                WorldViewActivity.class, intent);
        WorldViewActivity activity = controller.get();
        controller.create().start().resume();
        ShadowLooper.idleMainLooper();

        ViewGroup row = (ViewGroup) activity.findViewById(
            R.id.bottom_button_controls_layout);
        View move = activity.findViewById(
            R.id.move_buttons_layout);
        View run = activity.findViewById(
            R.id.button_run_toggle);
        View talk = activity.findViewById(R.id.button_talk);
        View stand = activity.findViewById(
            R.id.button_stand_up);
        View groundSit = activity.findViewById(
            R.id.button_ground_sit);
        View deselect = findByDescription(row, "Deselect");
        assertNotNull(row);
        assertNotNull(move);
        assertNotNull(run);
        assertNotNull(talk);
        assertNotNull(stand);
        assertNotNull(groundSit);
        assertNotNull("deselect button built", deselect);

        /* Owner pass with no circuit: movement controls
         * are not shown -- they must free their width
         * (GONE), not reserve it (INVISIBLE). */
        Method update = WorldViewActivity.class
            .getDeclaredMethod("updateObjectPanel");
        update.setAccessible(true);
        update.invoke(activity);
        assertEquals("move pad frees width when hidden",
            View.GONE, move.getVisibility());
        assertEquals("run toggle frees width when hidden",
            View.GONE, run.getVisibility());

        int[] widths = {360, 384};
        for (int i = 0; i < widths.length; i++) {
            int w = widths[i];

            /* Voice active + sitting (screenshot state):
             * Talk + stand (+ ground-sit eject) visible,
             * movement hidden by the owner pass above. */
            talk.setVisibility(View.VISIBLE);
            stand.setVisibility(View.VISIBLE);
            groundSit.setVisibility(View.VISIBLE);
            deselect.setVisibility(View.GONE);
            move.setVisibility(View.GONE);
            run.setVisibility(View.GONE);
            assertRowFits(activity, row, w, "voice+sit");

            /* Voice + sitting + object selected. */
            deselect.setVisibility(View.VISIBLE);
            assertRowFits(activity, row, w,
                "voice+sit+selected");

            /* Voice + standing + object selected:
             * deselect + ground sit, movement hidden. */
            stand.setVisibility(View.GONE);
            assertRowFits(activity, row, w,
                "voice+selected");

            /* Voice + standing, movement shown. */
            deselect.setVisibility(View.GONE);
            move.setVisibility(View.VISIBLE);
            run.setVisibility(View.VISIBLE);
            assertRowFits(activity, row, w,
                "voice+standing+move");

            /* No voice + standing + movement. */
            talk.setVisibility(View.GONE);
            assertRowFits(activity, row, w, "standing+move");
        }
        controller.pause().stop().destroy();
    }
}
