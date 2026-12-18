import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.graphics.Bitmap;
import android.view.ContextThemeWrapper;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.ui.common.ImageAssetView;
import com.lumiyaviewer.lumiya.ui.common.ProfileTextExpander;
import java.lang.reflect.Field;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.shadows.ShadowLooper;

/** BUILD 9.62: device screenshots 2026-12-17 — expanded About
 * still cut off (Read less showing, text ending early with a
 * blank gap), group page hero followed by a huge blank card.
 * Group inner container had no orientation (horizontal default):
 * the details column beside the full-width image was squeezed to
 * ~0 width and its text wrapped into a huge height. Hero height
 * was fixed 320dp regardless of image aspect. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, qualifiers = "w411dp-h891dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class Build962SeamsTest {

    static Context ctx() {
        return new ContextThemeWrapper(
            RuntimeEnvironment.getApplication(), R.style.Theme_Lumiya_Grey);
    }

    static void measureLayout(View root) {
        root.measure(View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(2340, View.MeasureSpec.EXACTLY));
        root.layout(0, 0, 1080, 2340);
        ShadowLooper.idleMainLooper();
    }

    static String longAbout() {
        StringBuilder sb = new StringBuilder();
        sb.append("Meet Princess Joy.\n\n");
        for (int i = 0; i < 40; i++) {
            sb.append("Line ").append(i)
              .append(" of a very long about section that keeps going ")
              .append("with enough words to wrap across the card width.\n");
        }
        sb.append("\n\n--------------Introduction--------------\n\n\n\n");
        for (int i = 0; i < 20; i++) {
            sb.append("After the divider, line ").append(i)
              .append(" must still be readable when expanded.\n");
        }
        sb.append("END-OF-ABOUT-MARKER");
        return sb.toString();
    }

    @Test
    public void expandedAboutShowsFullText() {
        View root = LayoutInflater.from(ctx()).inflate(
            R.layout.user_profile_tab_main, null, false);
        TextView about = root.findViewById(R.id.user_profile_about_text);
        Button toggle = root.findViewById(R.id.about_expand_button);
        assertNotNull(about);
        assertNotNull(toggle);
        ProfileTextExpander.attach(about, toggle);
        String full = longAbout();
        about.setText(full);
        measureLayout(root);
        measureLayout(root);
        assertEquals(View.VISIBLE, toggle.getVisibility());
        int collapsedHeight = about.getHeight();
        assertTrue("collapsed preview height " + collapsedHeight,
            collapsedHeight > 0 && collapsedHeight < 1200);

        toggle.performClick(); // Read more
        measureLayout(root);
        measureLayout(root);
        // Full text present, laid out, and inside the view bounds.
        assertTrue(about.getText().toString().contains("END-OF-ABOUT-MARKER"));
        assertNotNull(about.getLayout());
        int lines = about.getLayout().getLineCount();
        assertTrue("expanded line count " + lines, lines > 50);
        int lastBottom = about.getLayout().getLineBottom(lines - 1)
            + about.getPaddingTop();
        assertTrue("last line bottom " + lastBottom
                + " within text height " + about.getHeight(),
            lastBottom <= about.getHeight());
        assertTrue("expanded height " + about.getHeight()
                + " > collapsed " + collapsedHeight,
            about.getHeight() > collapsedHeight * 2);
        // No ellipsize truncation machinery left armed when expanded.
        assertEquals(null, about.getEllipsize());
        assertEquals(Integer.MAX_VALUE, about.getMaxHeight());

        // Profile data re-delivery with identical text must not
        // collapse what she is reading.
        about.setText(new String(full));
        measureLayout(root);
        measureLayout(root);
        assertEquals(Integer.MAX_VALUE, about.getMaxHeight());
        assertTrue("still expanded after re-delivery, height "
            + about.getHeight(), about.getHeight() > collapsedHeight * 2);
        assertTrue(toggle.getText().toString().toLowerCase().contains("less"));

        // Collapse again works.
        toggle.performClick();
        measureLayout(root);
        assertTrue("re-collapsed height " + about.getHeight(),
            about.getHeight() <= collapsedHeight + 4);
    }

    @Test
    public void trailingBlankLinesDoNotLeaveGap() {
        View root = LayoutInflater.from(ctx()).inflate(
            R.layout.user_profile_tab_main, null, false);
        TextView about = root.findViewById(R.id.user_profile_about_text);
        Button toggle = root.findViewById(R.id.about_expand_button);
        ProfileTextExpander.attach(about, toggle);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 20; i++) {
            sb.append("About line ").append(i).append(" with some text.\n");
        }
        sb.append("Last real line.\n\n\n\n\n\n\n\n");
        about.setText(sb.toString());
        measureLayout(root);
        measureLayout(root);
        toggle.performClick();
        measureLayout(root);
        measureLayout(root);
        assertTrue(about.getText().toString().trim().endsWith("Last real line."));
        int lines = about.getLayout().getLineCount();
        int lastBottom = about.getLayout().getLineBottom(lines - 1)
            + about.getPaddingTop();
        // View height hugs the last line: no multi-line blank gap.
        assertTrue("gap below last line: height " + about.getHeight()
                + " lastBottom " + lastBottom,
            about.getHeight() - lastBottom <= about.getLineHeight());
    }

    static int absTop(View view) {
        int top = 0;
        View v = view;
        while (v != null) {
            top += v.getTop();
            android.view.ViewParent parent = v.getParent();
            v = parent instanceof View ? (View) parent : null;
        }
        return top;
    }

    static void setBitmap(ImageAssetView view, int w, int h) throws Exception {
        Field f = ImageAssetView.class.getDeclaredField("imageBitmap");
        f.setAccessible(true);
        f.set(view, Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888));
        view.setVerticalFit(true);
        view.requestLayout();
    }

    @Test
    public void heroHeightFollowsImageAspect() throws Exception {
        int[] layouts = {R.layout.user_profile_tab_main,
            R.layout.user_profile_tab_first, R.layout.user_pick,
            R.layout.group_profile_tab_main};
        int[] pics = {R.id.user_pic_view, R.id.user_pic_view,
            R.id.user_pick_image_view, R.id.group_pic_view};
        for (int i = 0; i < layouts.length; i++) {
            View root = LayoutInflater.from(ctx()).inflate(layouts[i], null, false);
            ImageAssetView pic = root.findViewById(pics[i]);
            assertNotNull(pic);
            float density = pic.getResources()
                .getDisplayMetrics().density;
            int cap = Math.round(420.0f * density);
            // Wide image: hero is short, no fixed-height blank.
            setBitmap(pic, 1024, 512);
            measureLayout(root);
            assertEquals("layout " + i + " wide hero " + pic.getWidth()
                    + "x" + pic.getHeight(),
                Math.min(pic.getWidth() / 2, cap), pic.getHeight());
            // Square image: hero height equals its width (or cap).
            setBitmap(pic, 512, 512);
            measureLayout(root);
            assertEquals("layout " + i + " square hero " + pic.getWidth()
                    + "x" + pic.getHeight(),
                Math.min(pic.getWidth(), cap), pic.getHeight());
        }
    }

    @Test
    public void groupCardHasNoBlankStretch() throws Exception {
        View root = LayoutInflater.from(ctx()).inflate(
            R.layout.group_profile_tab_main, null, false);
        ImageAssetView pic = root.findViewById(R.id.group_pic_view);
        setBitmap(pic, 512, 512);
        TextView members = root.findViewById(R.id.text_profile_member_count);
        members.setText("Members: 1234");
        ((TextView) root.findViewById(R.id.text_profile_join_fee))
            .setText("Join fee: L$0");
        ((TextView) root.findViewById(R.id.text_profile_open_enrollment))
            .setText("Open enrollment");
        ((TextView) root.findViewById(R.id.text_profile_show_in_search))
            .setText("Show in search");
        measureLayout(root);
        measureLayout(root);
        View card = root.findViewById(R.id.group_main_card_view);
        // Details sit below the image at full width, not squeezed
        // beside it wrapping into a huge blank height.
        assertTrue("members width " + members.getWidth(),
            members.getWidth() > 80);
        assertTrue("members single line height " + members.getHeight(),
            members.getHeight() < 80);
        int cardTop = absTop(card);
        int memberTop = absTop(members);
        int picTop = absTop(pic);
        assertTrue("members below pic: member y " + memberTop
                + " pic bottom " + (picTop + pic.getHeight()),
            memberTop >= picTop + pic.getHeight() - 4);
        assertTrue("card height " + card.getHeight()
                + " pic height " + pic.getHeight(),
            card.getHeight() < pic.getHeight() + 700);
        assertTrue("members inside card",
            memberTop + members.getHeight()
                <= cardTop + card.getHeight() + 4);
    }
}
