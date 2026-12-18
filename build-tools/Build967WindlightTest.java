import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.preference.PreferenceManager;
import android.util.TypedValue;
import android.view.View;
import android.widget.CheckedTextView;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode;
import com.lumiyaviewer.lumiya.ui.common.WindlightDialog;
import java.io.File;
import java.io.FileOutputStream;
import java.util.HashSet;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.shadows.ShadowAlertDialog;
import static org.junit.Assert.*;

/* BUILD 9.67: compact Windlight menu at UI text size
 * (14sp rows, 40dp, window capped 320dp) plus 48 more
 * Firestorm sky presets (64 bundled). Menu still stays
 * open on select; Close exits. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, qualifiers = "w384dp-h800dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class Build967WindlightTest {

    @Test public void sixtyFourPresetsBundled()
            throws Exception {
        assertEquals(WindlightDialog.LABELS.length,
                WindlightDialog.VALUES.length);
        HashSet<String> seen = new HashSet<String>();
        int presets = 0;
        for (int i = 0; i < WindlightDialog.VALUES.length;
                i++) {
            String value = WindlightDialog.VALUES[i];
            assertTrue("unique value " + value,
                    seen.add(value));
            if (!value.startsWith("preset:")) {
                continue;
            }
            presets++;
            String slug = value.substring(7);
            assertTrue("slug shape " + slug,
                    slug.matches("[a-z0-9-]+"));
            File f = new File(
                    "../app/src/main/assets/windlight/"
                    + "presets/" + slug + ".xml");
            assertTrue("preset asset exists " + f,
                    f.isFile());
            LLSDNode node = LLSDNode.parseXML(
                    new java.io.FileInputStream(f), "UTF-8");
            double light = 0;
            for (int c = 0; c < 3; c++) {
                light += node.byKey("ambient")
                        .byIndex(c).asDouble();
                light += node.byKey("sunlight_color")
                        .byIndex(c).asDouble();
            }
            assertTrue("preset not black " + value,
                    light > 0.01);
            assertEquals(i, WindlightDialog
                    .checkedIndex(value));
        }
        assertEquals("64 Firestorm presets", 64, presets);
        assertEquals("74 menu entries", 74,
                WindlightDialog.VALUES.length);
    }

    @Test public void compactMenuAtUiTextSize()
            throws Exception {
        Activity activity = Robolectric
                .buildActivity(Activity.class)
                .create().start().resume().get();
        activity.setTheme(
                android.R.style.Theme_Material);
        WindlightDialog.show(activity);
        AlertDialog dialog = ShadowAlertDialog
                .getLatestAlertDialog();
        assertNotNull(dialog);
        assertTrue(dialog.isShowing());
        assertEquals(74, dialog.getListView()
                .getAdapter().getCount());

        float density = activity.getResources()
                .getDisplayMetrics().density;
        View row = dialog.getListView().getAdapter()
                .getView(10, null, dialog.getListView());
        assertTrue(row instanceof CheckedTextView);
        CheckedTextView text = (CheckedTextView) row;
        float expectedPx = TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_SP, 14.0f,
                activity.getResources()
                        .getDisplayMetrics());
        assertEquals("row text 14sp (UI body size)",
                expectedPx, text.getTextSize(), 0.01f);
        assertEquals("row min height 40dp",
                Math.round(40 * density),
                text.getMinHeight());

        int width = dialog.getWindow().getAttributes()
                .width;
        assertTrue("window width capped 320dp: " + width,
                width > 0
                && width <= Math.round(320 * density));

        /* Rig screenshot of the compact menu. */
        View decor = dialog.getWindow().getDecorView();
        int w = Math.round(384 * density);
        int h = Math.round(800 * density);
        decor.measure(
                View.MeasureSpec.makeMeasureSpec(
                        width, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(
                        h, View.MeasureSpec.AT_MOST));
        decor.layout(0, 0, decor.getMeasuredWidth(),
                decor.getMeasuredHeight());
        Bitmap shot = Bitmap.createBitmap(
                decor.getMeasuredWidth(),
                decor.getMeasuredHeight(),
                Bitmap.Config.ARGB_8888);
        decor.draw(new Canvas(shot));
        File out = new File(System.getProperty("user.home")
                + "/workspace/build967-screenshots/"
                + "windlight-menu.png");
        out.getParentFile().mkdirs();
        FileOutputStream fos = new FileOutputStream(out);
        shot.compress(Bitmap.CompressFormat.PNG, 100, fos);
        fos.close();
        assertTrue("screenshot written", out.length() > 0);
        System.out.println("screenshot " + out + " "
                + shot.getWidth() + "x" + shot.getHeight()
                + " windowWidthPx=" + width
                + " density=" + density);

        /* Stay open on selecting a new preset; Close
         * exits; choice persisted. */
        int idx = WindlightDialog.checkedIndex(
                "preset:tor-night-moony");
        dialog.getListView().performItemClick(
                dialog.getListView().getChildAt(0),
                idx, idx);
        assertTrue("menu stays open after selecting",
                dialog.isShowing());
        assertEquals("preset:tor-night-moony",
                PreferenceManager
                        .getDefaultSharedPreferences(
                                activity)
                        .getString("environment_mode", ""));
        assertEquals("Close", dialog.getButton(
                AlertDialog.BUTTON_NEGATIVE).getText()
                .toString());
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE)
                .performClick();
        Shadows.shadowOf(
                android.os.Looper.getMainLooper()).idle();
        assertFalse("Close exits the menu",
                dialog.isShowing());
    }
}
