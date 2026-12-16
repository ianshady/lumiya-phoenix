import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Looper;
import android.util.TypedValue;
import android.view.ContextThemeWrapper;
import android.view.View;
import android.widget.TextView;
import com.google.android.material.tabs.TabLayout;
import com.lumiyaviewer.lumiya.GlobalOptions;
import com.lumiyaviewer.lumiya.R;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.ui.render.ChatPanelView;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.UUID;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

/** BUILD 9.49 GUI round 2: run/talk toggle themed on
 *  every theme (was hardwired to the legacy blue selector),
 *  new Midnight theme (few shades darker than Graphite
 *  Grey), and the in-world chat panel tab flashing an
 *  accent shade for unselected tabs with unread messages. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class Build949SeamsTest {

    static String read(String rel) throws Exception {
        return new String(Files.readAllBytes(Paths.get(rel)));
    }

    static final String RES = "../app/src/main/res/";

    static int resolveAttr(Context ctx, int attr) {
        TypedValue v = new TypedValue();
        assertTrue(ctx.getTheme().resolveAttribute(attr, v, true));
        return v.resourceId;
    }

    @Test
    public void midnightMappingAndPicker() throws Exception {
        assertEquals(R.style.Theme_Lumiya_Midnight,
            GlobalOptions.themeResourceIdForName("midnight"));
        assertTrue(GlobalOptions.themeResourceIdForName("midnight")
            != GlobalOptions.themeResourceIdForName("grey"));
        String arrays = read(RES + "values/arrays.xml");
        assertTrue(arrays.contains("<item>Midnight</item>"));
        assertTrue(arrays.contains("<item>midnight</item>"));
        String wv = read("../app/src/main/java/com/lumiyaviewer"
            + "/lumiya/ui/render/WorldViewActivity.java");
        int at = wv.indexOf("public int mapThemeResourceId");
        String body = wv.substring(at, at + 1900);
        assertTrue(body.contains("Theme_Lumiya_Midnight"));
        assertTrue(body.contains("Theme_Lumiya_Midnight_NoActionBar"));
    }

    @Test
    public void midnightDarkerThanGraphite() {
        Context ctx = RuntimeEnvironment.getApplication();
        int[][] pairs = {
            {R.color.midnight_window_bg, R.color.grey_window_bg},
            {R.color.midnight_content_bg, R.color.grey_content_bg},
            {R.color.midnight_card_bg, R.color.grey_card_bg},
            {R.color.midnight_primary, R.color.grey_primary},
            {R.color.midnight_primary_dark, R.color.grey_primary_dark},
            {R.color.midnight_nav_bg, R.color.grey_nav_bg}};
        for (int[] p : pairs) {
            int m = ctx.getColor(p[0]);
            int g = ctx.getColor(p[1]);
            assertTrue("midnight darker", Color.red(m) < Color.red(g)
                && Color.green(m) < Color.green(g)
                && Color.blue(m) < Color.blue(g));
            // lifted off pure black, easy on the eyes
            assertTrue(Color.red(m) > 0x08);
        }
        // same readable text/accent as graphite
        assertEquals(ctx.getColor(R.color.grey_text_primary),
            ctx.getColor(R.color.midnight_text_primary));
        assertEquals(ctx.getColor(R.color.grey_accent),
            ctx.getColor(R.color.midnight_accent));
    }

    @Test
    public void runToggleThemedEveryTheme() throws Exception {
        Context base = RuntimeEnvironment.getApplication();
        int[][] themes = {
            {R.style.Theme_Lumiya_Grey,
                R.drawable.fab_shape_move_control_run_grey},
            {R.style.Theme_Lumiya_Midnight,
                R.drawable.fab_shape_move_control_run_midnight},
            {R.style.Theme_Lumiya_Blue,
                R.drawable.fab_shape_move_control_run_blue},
            {R.style.Theme_Lumiya_Warm,
                R.drawable.fab_shape_move_control_run_warm},
            {R.style.Theme_Lumiya_Teal,
                R.drawable.fab_shape_move_control_run_teal},
            {R.style.Theme_Lumiya_LightSoft,
                R.drawable.fab_shape_move_control_run_lightsoft},
            {R.style.Theme_Lumiya_PinkSoft,
                R.drawable.fab_shape_move_control_run_pinksoft}};
        for (int[] t : themes) {
            Context ctx = new ContextThemeWrapper(base, t[0]);
            assertEquals(t[1],
                resolveAttr(ctx, R.attr.buttonShapeMoveControlRun));
            assertTrue(t[1] != R.drawable.fab_shape_move_control_run);
            // normal move control still themed alongside
            assertTrue(resolveAttr(ctx, R.attr.buttonShapeMoveControl)
                != 0);
        }
        String layout = read(RES + "layout/world_view.xml");
        assertFalse(layout.contains(
            "@drawable/fab_shape_move_control_run\""));
        assertEquals(2, layout.split(
            "\\?buttonShapeMoveControlRun").length - 1);
        // variants carry theme solids, not legacy blue
        String[] suffix = {"grey", "midnight", "blue", "warm",
            "teal", "lightsoft", "pinksoft"};
        for (String suf : suffix) {
            String d = read(RES + "drawable/"
                + "fab_shape_move_control_run_" + suf + ".xml");
            assertTrue(d.contains("@color/" + suf + "_primary"));
            assertTrue(d.contains("@color/" + suf + "_accent"));
            assertTrue(d.contains("state_selected"));
            assertFalse(d.contains("\"@color/primary\""));
            assertFalse(d.contains("\"@color/accent\""));
        }
    }

    @SuppressWarnings("unchecked")
    @Test
    public void chatTabFlashesForUnreadUnselected() throws Exception {
        Context base = RuntimeEnvironment.getApplication();
        Context ctx = new ContextThemeWrapper(base,
            R.style.Theme_Lumiya_Midnight_NoActionBar);
        ChatPanelView panel = new ChatPanelView(ctx);
        panel.setVisibility(View.VISIBLE);
        ChatterID local = ChatterID.getLocalChatterID(
            UUID.randomUUID());
        ChatterID other = ChatterID.getUserChatterID(
            UUID.randomUUID(), UUID.randomUUID());
        Field fChatters = ChatPanelView.class
            .getDeclaredField("tabChatters");
        fChatters.setAccessible(true);
        ArrayList<ChatterID> chatters =
            (ArrayList<ChatterID>) fChatters.get(panel);
        chatters.add(local);
        chatters.add(other);
        Field fTitles = ChatPanelView.class
            .getDeclaredField("tabTitles");
        fTitles.setAccessible(true);
        HashMap<ChatterID, String> titles =
            (HashMap<ChatterID, String>) fTitles.get(panel);
        titles.put(local, "Chat");
        titles.put(other, "Other");
        Field fUnread = ChatPanelView.class
            .getDeclaredField("tabUnread");
        fUnread.setAccessible(true);
        HashMap<ChatterID, Integer> unread =
            (HashMap<ChatterID, Integer>) fUnread.get(panel);
        unread.put(other, Integer.valueOf(2));
        Field fActive = ChatPanelView.class
            .getDeclaredField("activeChatterID");
        fActive.setAccessible(true);
        fActive.set(panel, local);
        Method rebuild = ChatPanelView.class
            .getDeclaredMethod("rebuildTabs");
        rebuild.setAccessible(true);
        rebuild.invoke(panel);
        Method update = ChatPanelView.class
            .getDeclaredMethod("updateUnreadFlash");
        update.setAccessible(true);
        update.invoke(panel);
        TabLayout tabs = panel.binding.chatPanelTabs;
        assertEquals(2, tabs.getTabCount());
        View otherView = tabs.getTabAt(1).getCustomView();
        assertNotNull(otherView);
        // phase on: accent-shade background, bold title
        assertTrue(otherView.getBackground()
            instanceof GradientDrawable);
        int fill = ((GradientDrawable) otherView.getBackground())
            .getColor().getDefaultColor();
        assertEquals(base.getColor(R.color.midnight_accent), fill);
        TextView title = (TextView) otherView
            .findViewById(R.id.chat_panel_tab_title);
        assertTrue(title.getTypeface().getStyle()
            == Typeface.BOLD);
        // selected local tab does not flash
        assertNull(tabs.getTabAt(0).getCustomView().getBackground());
        // 600 ms later phase off: background cleared, still bold
        Shadows.shadowOf(Looper.getMainLooper())
            .idleFor(601, java.util.concurrent.TimeUnit.MILLISECONDS);
        assertNull(otherView.getBackground());
        assertTrue(title.getTypeface().getStyle()
            == Typeface.BOLD);
        // selecting the tab clears unread + flash
        Method select = ChatPanelView.class
            .getDeclaredMethod("selectChatter", ChatterID.class);
        select.setAccessible(true);
        select.invoke(panel, other);
        assertEquals(Integer.valueOf(0), unread.get(other));
        Shadows.shadowOf(Looper.getMainLooper())
            .idleFor(1300, java.util.concurrent.TimeUnit.MILLISECONDS);
        assertNull(otherView.getBackground());
        // hide stops the flasher
        unread.put(local, Integer.valueOf(1));
        update.invoke(panel);
        panel.hidePanel();
        Field fPosted = ChatPanelView.class
            .getDeclaredField("unreadFlashPosted");
        fPosted.setAccessible(true);
        assertFalse(fPosted.getBoolean(panel));
    }
}
