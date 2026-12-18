import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.app.Dialog;
import android.content.Context;
import android.view.ContextThemeWrapper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;
import android.widget.TextView;
import androidx.cardview.widget.CardView;
import com.google.android.material.tabs.TabLayout;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.ui.common.ImageAssetView;
import com.lumiyaviewer.lumiya.ui.common.ProfileImageViewer;
import com.lumiyaviewer.lumiya.utils.UUIDPool;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.UUID;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowDialog;

/** BUILD 9.60: profile visual tidy + clickable profile
 * images. Every profile image (main, First Life, pick
 * detail, group insignia) opens full-screen; partner/founder
 * pictures open that profile. Layout: rounded cards, small
 * bold section captions, left-aligned header details, slimmer
 * tabs, tidy pick/group rows. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class Build960SeamsTest {

    static String read(String rel) throws Exception {
        return new String(Files.readAllBytes(Paths.get(
            "../app/src/main/java/com/lumiyaviewer/lumiya/" + rel)),
            "UTF-8");
    }

    static String readRes(String rel) throws Exception {
        return new String(Files.readAllBytes(Paths.get(
            "../app/src/main/res/" + rel)), "UTF-8");
    }

    static Context themed(int theme) {
        return new ContextThemeWrapper(
            RuntimeEnvironment.getApplication(), theme);
    }

    static final int[] THEMES = {
        R.style.Theme_Lumiya_Grey, R.style.Theme_Lumiya_Midnight,
        R.style.Theme_Lumiya_Blue, R.style.Theme_Lumiya_Warm,
        R.style.Theme_Lumiya_Teal, R.style.Theme_Lumiya_LightSoft,
        R.style.Theme_Lumiya_PinkSoft
    };

    @Test
    public void zoomMathClamps() {
        assertEquals(1.0f, ProfileImageViewer.clampScale(0.2f), 0.001f);
        assertEquals(5.0f, ProfileImageViewer.clampScale(99.0f), 0.001f);
        assertEquals(2.5f, ProfileImageViewer.clampScale(2.5f), 0.001f);
        // no pan at 1x, half-overflow bound while zoomed
        assertEquals(0.0f, ProfileImageViewer.clampPan(500f, 1000f, 1f), 0.001f);
        assertEquals(750f, ProfileImageViewer.clampPan(5000f, 1000f, 2.5f), 0.001f);
        assertEquals(-750f, ProfileImageViewer.clampPan(-5000f, 1000f, 2.5f), 0.001f);
        assertFalse(ProfileImageViewer.isViewable(null));
        assertFalse(ProfileImageViewer.isViewable(UUIDPool.ZeroUUID));
        assertTrue(ProfileImageViewer.isViewable(UUID.randomUUID()));
    }

    @Test
    public void tapOpensFullImageAndCloseDismisses() {
        Context ctx = themed(R.style.Theme_Lumiya_Grey);
        ImageAssetView image = new ImageAssetView(ctx);
        ProfileImageViewer.attach(image);
        assertTrue(image.isClickable());
        assertTrue(image.isFocusable());
        assertEquals(ctx.getString(R.string.profile_view_full_image),
            image.getContentDescription().toString());

        // no image yet: tap is a no-op, no empty viewer
        image.performClick();
        assertNull(ShadowDialog.getLatestDialog());

        UUID asset = UUID.randomUUID();
        image.setAssetID(asset);
        assertEquals(asset, image.getAssetID());
        image.performClick();
        Dialog dialog = ShadowDialog.getLatestDialog();
        assertNotNull("full image dialog", dialog);
        assertTrue(dialog.isShowing());
        // viewer shows the same asset full-screen with a close
        View decor = dialog.getWindow().getDecorView();
        ImageAssetView full = findImage(decor);
        assertNotNull(full);
        assertEquals(asset, full.getAssetID());
        View close = findByDescription(decor,
            ctx.getString(R.string.profile_image_close));
        assertNotNull("close button", close);
        close.performClick();
        assertFalse(dialog.isShowing());

        // asset read at tap time: changed picture, changed viewer
        UUID other = UUID.randomUUID();
        image.setAssetID(other);
        image.performClick();
        Dialog second = ShadowDialog.getLatestDialog();
        assertNotNull(second);
        assertEquals(other, findImage(second.getWindow().getDecorView())
            .getAssetID());
        second.dismiss();
    }

    static ImageAssetView findImage(View view) {
        if (view instanceof ImageAssetView) {
            return (ImageAssetView) view;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                ImageAssetView found = findImage(group.getChildAt(i));
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    static View findByDescription(View view, String description) {
        CharSequence cd = view.getContentDescription();
        if (cd != null && description.equals(cd.toString())) {
            return view;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                View found = findByDescription(group.getChildAt(i), description);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    @Test
    public void everyProfileImageIsWired() throws Exception {
        assertTrue(read("ui/chat/profiles/UserMainProfileTab.java")
            .contains("ProfileImageViewer.attach(binding.userPicView)"));
        assertTrue(read("ui/chat/profiles/UserFirstLifeProfileTab.java")
            .contains("ProfileImageViewer.attach(binding.userPicView)"));
        assertTrue(read("ui/chat/profiles/UserPickFragment.java")
            .contains("ProfileImageViewer.attach(b.userPickImageView)"));
        String group = read("ui/chat/profiles/GroupMainProfileTab.java");
        assertTrue(group.contains("ProfileImageViewer.attach("));
        assertTrue(group.contains("R.id.group_pic_view"));
        // partner / founder pictures open that profile
        assertTrue(read("ui/chat/profiles/UserMainProfileTab.java")
            .contains("binding.userProfilePartnerPic.setOnClickListener"));
        assertTrue(group.contains("founderPic.setOnClickListener"));
    }

    @Test
    public void profileHierarchyAllThemes() {
        int[] layouts = {
            R.layout.user_profile_tab_main,
            R.layout.user_profile_tab_first,
            R.layout.user_profile_tab_picks,
            R.layout.user_profile_tab_groups,
            R.layout.user_pick,
            R.layout.group_profile_tab_main,
            R.layout.user_profile_new,
            R.layout.group_profile_new
        };
        for (int theme : THEMES) {
            Context ctx = themed(theme);
            LayoutInflater inflater = LayoutInflater.from(ctx);
            for (int layout : layouts) {
                View root = inflater.inflate(layout, null, false);
                assertNotNull(root);
                // device-shaped measure: no zero-height collapse
                root.measure(
                    View.MeasureSpec.makeMeasureSpec(1080,
                        View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(2000,
                        View.MeasureSpec.AT_MOST));
                assertTrue("measured height layout " + layout
                    + " theme " + theme, root.getMeasuredHeight() > 0);
            }
            // main tab: image present, name left-aligned block,
            // cards rounded
            View main = inflater.inflate(
                R.layout.user_profile_tab_main, null, false);
            assertNotNull(main.findViewById(R.id.user_pic_view));
            TextView name = main.findViewById(
                R.id.text_profile_primary_name);
            assertNotNull(name);
            CardView card = main.findViewById(R.id.user_main_card_view);
            assertTrue("rounded card", card.getRadius() > 0);
            // tabs slimmer than the old action-bar height
            View tabsRoot = inflater.inflate(
                R.layout.user_profile_new, null, false);
            TabLayout tabs = tabsRoot.findViewById(R.id.user_profile_tabs);
            assertNotNull(tabs);
            assertEquals(52, Math.round(tabs.getLayoutParams().height
                / ctx.getResources().getDisplayMetrics().density));
            // pick detail image + description present
            View pick = inflater.inflate(R.layout.user_pick, null, false);
            assertNotNull(pick.findViewById(R.id.user_pick_image_view));
            assertNotNull(pick.findViewById(R.id.pick_description));
            // picks list present
            View picks = inflater.inflate(
                R.layout.user_profile_tab_picks, null, false);
            assertTrue(picks.findViewById(R.id.picks_list_view)
                instanceof ListView);
        }
    }

    @Test
    public void pickRowAndCaptionsTidy() throws Exception {
        Context ctx = themed(R.style.Theme_Lumiya_Grey);
        int rowId = ctx.getResources().getIdentifier(
            "profile_pick_list_item", "layout", ctx.getPackageName());
        assertTrue("pick row layout exists", rowId != 0);
        View row = LayoutInflater.from(ctx).inflate(rowId, null, false);
        TextView text = row.findViewById(android.R.id.text1);
        assertNotNull(text);
        row.measure(
            View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        assertTrue("56dp touch target",
            row.getMeasuredHeight() >= 56
                * ctx.getResources().getDisplayMetrics().density - 1);
        assertTrue(read("ui/chat/profiles/UserPicksProfileTab.java")
            .contains("phoenix.R.layout.profile_pick_list_item"));
        String styles = readRes("values/styles.xml");
        assertTrue(styles.contains("ProfileSectionCaption"));
        assertTrue(styles.contains("ProfileBodyText"));
        assertTrue(styles.contains("ProfileNameText"));
        String main = readRes("layout/user_profile_tab_main.xml");
        assertTrue(main.contains("@style/ProfileSectionCaption"));
        assertTrue(main.contains("@style/ProfileNameText"));
        assertFalse("name no longer right-aligned",
            main.contains("android:gravity=\"right\" "
                + "android:layout_gravity=\"right\" "
                + "android:id=\"@id/text_profile_primary_name\""));
        // friend permission rows are 48dp targets
        assertTrue(main.contains("android:minHeight=\"48.0dip\""));
    }
}
