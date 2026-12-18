import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.graphics.Rect;
import android.view.ContextThemeWrapper;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.ui.common.ImageAssetView;
import com.lumiyaviewer.lumiya.ui.common.ProfileTextExpander;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.shadows.ShadowLooper;

/** BUILD 9.61: profile overhaul. Aspect-preserving image fit
 * (9.60 stretched square images full-screen via integer
 * division), hero header, expandable long About text. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, qualifiers = "w411dp-h891dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class Build961SeamsTest {
    static final int[] THEMES = {
        R.style.Theme_Lumiya_Grey, R.style.Theme_Lumiya_Midnight,
        R.style.Theme_Lumiya_Blue, R.style.Theme_Lumiya_Warm,
        R.style.Theme_Lumiya_Teal, R.style.Theme_Lumiya_LightSoft,
        R.style.Theme_Lumiya_PinkSoft
    };

    @Test
    public void fitRectPreservesAspect() {
        // The reported fault: 512 square in 1080x2400 portrait.
        Rect r = ImageAssetView.fitRect(512, 512, 1080, 2400, false);
        assertEquals(1080, r.width());
        assertEquals(1080, r.height());
        assertEquals(660, r.top);
        // Wide image letterboxes vertically.
        r = ImageAssetView.fitRect(1024, 512, 1080, 2400, false);
        assertEquals(1080, r.width());
        assertEquals(540, r.height());
        // Tall image pillarboxes.
        r = ImageAssetView.fitRect(512, 1024, 1080, 2400, false);
        assertEquals(1080, r.width());
        assertEquals(2160, r.height());
        r = ImageAssetView.fitRect(256, 1024, 1080, 2400, false);
        assertEquals(600, r.width());
        assertEquals(2400, r.height());
        assertEquals(240, r.left);
        // Landscape view, square image.
        r = ImageAssetView.fitRect(512, 512, 2400, 1080, false);
        assertEquals(1080, r.width());
        assertEquals(1080, r.height());
        // alignTop pins to top.
        r = ImageAssetView.fitRect(512, 512, 1080, 2400, true);
        assertEquals(0, r.top);
    }

    @Test
    public void longTextExpandsAndCollapses() {
        Context ctx = new ContextThemeWrapper(
            RuntimeEnvironment.getApplication(), R.style.Theme_Lumiya_Grey);
        LinearLayout root = new LinearLayout(ctx);
        root.setOrientation(LinearLayout.VERTICAL);
        TextView text = new TextView(ctx);
        Button toggle = new Button(ctx);
        root.addView(text, new LinearLayout.LayoutParams(1000, -2));
        root.addView(toggle, new LinearLayout.LayoutParams(-2, -2));
        ProfileTextExpander.attach(text, toggle);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 40; i++) {
            sb.append("A long about line that wraps across the card. ");
        }
        text.setText(sb.toString());
        root.measure(View.MeasureSpec.makeMeasureSpec(1000, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(4000, View.MeasureSpec.AT_MOST));
        root.layout(0, 0, 1000, root.getMeasuredHeight());
        ShadowLooper.idleMainLooper();
        root.measure(View.MeasureSpec.makeMeasureSpec(1000, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(4000, View.MeasureSpec.AT_MOST));
        root.layout(0, 0, 1000, root.getMeasuredHeight());
        assertEquals(View.VISIBLE, toggle.getVisibility());
        // BUILD 9.62: collapsed cap is pixel height (maxHeight
        // mode), ellipsize never armed; expanded uncapped.
        assertTrue(text.getMaxHeight() < Integer.MAX_VALUE);
        assertEquals(null, text.getEllipsize());
        toggle.performClick();
        assertEquals(Integer.MAX_VALUE, text.getMaxHeight());
        toggle.performClick();
        assertTrue(text.getMaxHeight() < Integer.MAX_VALUE);
        // Short text: no button.
        text.setText("Short.");
        root.measure(View.MeasureSpec.makeMeasureSpec(1000, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(4000, View.MeasureSpec.AT_MOST));
        root.layout(0, 0, 1000, root.getMeasuredHeight());
        ShadowLooper.idleMainLooper();
        assertEquals(View.GONE, toggle.getVisibility());
    }

    @Test
    public void heroLayoutsAllThemes() {
        int[] layouts = {R.layout.user_profile_tab_main,
            R.layout.user_profile_tab_first, R.layout.user_pick,
            R.layout.group_profile_tab_main,
            R.layout.user_profile_tab_picks,
            R.layout.user_profile_tab_groups};
        int[] pics = {R.id.user_pic_view, R.id.user_pic_view,
            R.id.user_pick_image_view, R.id.group_pic_view, 0, 0};
        for (int theme : THEMES) {
            Context ctx = new ContextThemeWrapper(
                RuntimeEnvironment.getApplication(), theme);
            for (int i = 0; i < layouts.length; i++) {
                View root = LayoutInflater.from(ctx).inflate(layouts[i], null, false);
                root.measure(View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(2340, View.MeasureSpec.EXACTLY));
                root.layout(0, 0, 1080, 2340);
                assertTrue(root.getMeasuredHeight() > 0);
                if (pics[i] != 0) {
                    View pic = root.findViewById(pics[i]);
                    assertNotNull(pic);
                    // BUILD 9.62: hero height follows image aspect
                    // (wrap_content + verticalFit, as fragments set);
                    // no bitmap yet = placeholder, never taller
                    // than wide, not the old fixed 320dp blank.
                    ((ImageAssetView) pic).setVerticalFit(true);
                    root.measure(View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
                        View.MeasureSpec.makeMeasureSpec(2340, View.MeasureSpec.EXACTLY));
                    root.layout(0, 0, 1080, 2340);
                    assertTrue("hero width " + pic.getWidth(), pic.getWidth() > 350);
                    assertTrue("hero height " + pic.getHeight(),
                        pic.getHeight() > 0 && pic.getHeight() <= pic.getWidth());
                }
            }
            View main = LayoutInflater.from(ctx).inflate(
                R.layout.user_profile_tab_main, null, false);
            assertNotNull(main.findViewById(R.id.about_expand_button));
            assertNotNull(main.findViewById(R.id.notes_expand_button));
        }
    }
}
