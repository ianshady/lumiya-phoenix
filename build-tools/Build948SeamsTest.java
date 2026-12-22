import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.util.TypedValue;
import android.widget.TextView;
import com.lumiyaviewer.lumiya.GlobalOptions;
import com.lumiyaviewer.lumiya.R;
import java.nio.file.Files;
import java.nio.file.Paths;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

/** BUILD 9.48: GUI overhaul. Six selectable low-glare
 *  themes (Graphite Grey new default for unset/new,
 *  Legacy Blue soft on the preserved "dark" key, Warm
 *  Dark, Deep Teal, Soft Light on "light", Soft Pink on
 *  "pink"), gradient top bar + primary buttons, rounded
 *  10-12dp shapes, explicit text/control colours, and a
 *  chat font-size setting (85/100/115/130%). Stored theme
 *  choices are untouched; only unset/unknown resolves to
 *  grey. The WorldView mapper and isLightTheme traps from
 *  the desk audit are pinned here. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class Build948SeamsTest {

    static String read(String rel) throws Exception {
        return new String(Files.readAllBytes(Paths.get(rel)));
    }

    static final String JAVA =
        "../app/src/main/java/com/lumiyaviewer/lumiya/";
    static final String RES = "../app/src/main/res/";

    @Test
    public void themeMappingDefaultGreyStoredPreserved() {
        // unset / unknown / null -> Graphite Grey (new default)
        assertEquals(R.style.Theme_Lumiya_Grey,
            GlobalOptions.themeResourceIdForName(null));
        assertEquals(R.style.Theme_Lumiya_Grey,
            GlobalOptions.themeResourceIdForName(""));
        assertEquals(R.style.Theme_Lumiya_Grey,
            GlobalOptions.themeResourceIdForName("grey"));
        assertEquals(R.style.Theme_Lumiya_Grey,
            GlobalOptions.themeResourceIdForName("bogus"));
        // stored choices keep their keys, softened styles
        assertEquals(R.style.Theme_Lumiya_Blue,
            GlobalOptions.themeResourceIdForName("dark"));
        assertEquals(R.style.Theme_Lumiya_LightSoft,
            GlobalOptions.themeResourceIdForName("light"));
        assertEquals(R.style.Theme_Lumiya_PinkSoft,
            GlobalOptions.themeResourceIdForName("pink"));
        // new choices
        assertEquals(R.style.Theme_Lumiya_Warm,
            GlobalOptions.themeResourceIdForName("warm"));
        assertEquals(R.style.Theme_Lumiya_Teal,
            GlobalOptions.themeResourceIdForName("teal"));
        // all six distinct
        int[] ids = {
            GlobalOptions.themeResourceIdForName("grey"),
            GlobalOptions.themeResourceIdForName("dark"),
            GlobalOptions.themeResourceIdForName("warm"),
            GlobalOptions.themeResourceIdForName("teal"),
            GlobalOptions.themeResourceIdForName("light"),
            GlobalOptions.themeResourceIdForName("pink")};
        for (int i = 0; i < ids.length; i++) {
            for (int j = i + 1; j < ids.length; j++) {
                assertTrue(ids[i] != ids[j]);
            }
        }
    }

    @Test
    public void worldViewMapperCases() throws Exception {
        String wv = read(JAVA + "ui/render/WorldViewActivity.java");
        String[] pairs = {
            "Theme_Lumiya_Grey", "Theme_Lumiya_Grey_NoActionBar",
            "Theme_Lumiya_Blue", "Theme_Lumiya_Blue_NoActionBar",
            "Theme_Lumiya_Warm", "Theme_Lumiya_Warm_NoActionBar",
            "Theme_Lumiya_Teal", "Theme_Lumiya_Teal_NoActionBar",
            "Theme_Lumiya_LightSoft",
            "Theme_Lumiya_LightSoft_NoActionBar",
            "Theme_Lumiya_PinkSoft",
            "Theme_Lumiya_PinkSoft_NoActionBar"};
        int at = wv.indexOf("public int mapThemeResourceId");
        assertTrue(at >= 0);
        String body = wv.substring(at, at + 1600);
        for (String p : pairs) {
            assertTrue("mapper missing " + p, body.contains(p));
        }
        // default must be grey NoActionBar, never the old blue
        assertFalse(body.contains("return com.lumiyaviewer.lumiya"
            + ".R.style.Theme_Lumiya_NoActionBar;"));
    }

    @Test
    public void isLightThemeExplicit() throws Exception {
        String ta = read(JAVA + "ui/common/ThemedActivity.java");
        int at = ta.indexOf("boolean isLightTheme()");
        assertTrue(at >= 0);
        String body = ta.substring(at, at + 700);
        assertTrue(body.contains("Theme_Lumiya_LightSoft"));
        assertTrue(body.contains("Theme_Lumiya_PinkSoft"));
        // the old trap: anything-not-blue counts as light
        assertFalse(body.contains("!= com.lumiyaviewer.lumiya"
            + ".R.style.Theme_Lumiya;"));
        // TOS soft colours, no pure white/black
        String tos = read(JAVA + "ui/login/TOSActivity.java");
        assertFalse(tos.contains("#FFFFFF"));
        assertFalse(tos.contains("#000000"));
    }

    @Test
    public void chatFontScaleParse() {
        assertEquals(0.85f,
            GlobalOptions.parseChatFontScale("85"), 0.001f);
        assertEquals(1.0f,
            GlobalOptions.parseChatFontScale("100"), 0.001f);
        assertEquals(1.15f,
            GlobalOptions.parseChatFontScale("115"), 0.001f);
        assertEquals(1.30f,
            GlobalOptions.parseChatFontScale("130"), 0.001f);
        assertEquals(1.0f,
            GlobalOptions.parseChatFontScale(null), 0.001f);
        assertEquals(1.0f,
            GlobalOptions.parseChatFontScale(""), 0.001f);
        assertEquals(1.0f,
            GlobalOptions.parseChatFontScale("999"), 0.001f);
        assertEquals(1.0f,
            GlobalOptions.parseChatFontScale("large"), 0.001f);
    }

    @Test
    public void chatFontScaleApplyBindTime() throws Exception {
        // apply helper scales base sp, every bind (recycled
        // holders), body + timestamp + secondary lines
        Context ctx = RuntimeEnvironment.getApplication();
        TextView tv = new TextView(ctx);
        GlobalOptions.applyChatFontScale(tv, 16.0f, 1.30f);
        float px = tv.getTextSize();
        float expect = TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_SP, 20.8f,
            ctx.getResources().getDisplayMetrics());
        assertEquals(expect, px, 0.6f);
        GlobalOptions.applyChatFontScale(tv, 16.0f, 0.85f);
        float expectSmall = TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_SP, 13.6f,
            ctx.getResources().getDisplayMetrics());
        assertEquals(expectSmall, tv.getTextSize(), 0.6f);
        GlobalOptions.applyChatFontScale(null, 16.0f, 1.3f);

        String ev = read(JAVA
            + "slproto/chat/generic/SLChatEvent.java");
        assertTrue(ev.contains("applyChatFontScale"));
        assertTrue(ev.contains("getChatFontScale()"));
        // secondary lines: dialog / textbox / yesno holders
        assertTrue(ev.contains("ChatScriptDialogViewHolder"));
        assertTrue(ev.contains("ChatTextBoxViewHolder"));
        assertTrue(ev.contains("ChatYesNoEventViewHolder"));
        // rebind on resume + panel/input/tab/overlay
        String cf = read(JAVA + "ui/chat/ChatFragment.java");
        assertTrue(cf.contains("notifyDataSetChanged"));
        assertTrue(cf.contains("applyChatFontScale"));
        String panel = read(JAVA + "ui/render/ChatPanelView.java");
        assertTrue(panel.contains("applyChatFontScale"));
        String fading = read(JAVA
            + "ui/render/FadingTextViewLog.java");
        assertTrue(fading.contains("getChatFontScale()"));
    }

    @Test
    public void settingsRowsAndArrays() throws Exception {
        String app = read(RES + "xml/preferences_appearance.xml");
        assertTrue(app.contains("zzzzz_pref_theme_entries"));
        assertTrue(app.contains("zzzzz_pref_theme_values"));
        assertTrue(app.contains("android:defaultValue=\"grey\""));
        String chat = read(RES + "xml/preferences_chat.xml");
        assertTrue(chat.contains("chat_font_size"));
        assertTrue(chat.contains("zzzzz_pref_chat_font_size"));
        assertTrue(chat.contains("android:defaultValue=\"100\""));
        String arrays = read(RES + "values/arrays.xml");
        for (String s : new String[] {
                "Graphite Grey", "Legacy Blue", "Warm Dark",
                "Deep Teal", "Soft Light", "Soft Pink",
                "<item>grey</item>", "<item>dark</item>",
                "<item>warm</item>", "<item>teal</item>",
                "<item>light</item>", "<item>pink</item>",
                "<item>85</item>", "<item>115</item>",
                "<item>130</item>"}) {
            assertTrue("arrays missing " + s, arrays.contains(s));
        }
    }

    @Test
    public void palettesLowGlareNoPure() throws Exception {
        String colors = read(RES + "values/colors.xml");
        // desk palette anchors
        for (String s : new String[] {
                "grey_window_bg\">#ff212529",
                "grey_text_primary\">#ffe7eaec",
                "blue_primary\">#ff3366b3",
                "warm_window_bg\">#ff27211c",
                "teal_window_bg\">#ff202b2b",
                "lightsoft_window_bg\">#ffece9e2",
                "pinksoft_primary\">#ffa95a7a"}) {
            assertTrue("colors missing " + s, colors.contains(s));
        }
        String styles = read(RES + "values/styles.xml");
        for (String s : new String[] {
                "Theme.LumiyaBase.Grey", "Theme.Lumiya.Grey",
                "Theme.LumiyaBase.Blue", "Theme.Lumiya.Warm",
                "Theme.Lumiya.Teal", "Theme.Lumiya.LightSoft",
                "Theme.Lumiya.PinkSoft", "topBarBackground",
                "primaryButtonBackground", "actionBarStyle",
                "android:textColorPrimary",
                "android:fontFamily\">sans-serif"}) {
            assertTrue("styles missing " + s, styles.contains(s));
        }
        // dark-family parents Icons.Dark, light Icons.Light
        assertTrue(styles.contains(
            "Theme.LumiyaBase.Grey\" parent="
            + "\"@style/Theme.Lumiya.Icons.Dark\""));
        assertTrue(styles.contains(
            "Theme.LumiyaBase.LightSoft\" parent="
            + "\"@style/Theme.Lumiya.Icons.Light\""));
        // gradients + rounded shapes exist per theme
        for (String t : new String[] {
                "grey", "blue", "warm", "teal",
                "lightsoft", "pinksoft"}) {
            String top = read(RES + "drawable/topbar_bg_"
                + t + ".xml");
            assertTrue(top.contains("<gradient"));
            String btn = read(RES
                + "drawable/btn_primary_background_" + t + ".xml");
            assertTrue(btn.contains("<gradient"));
            assertTrue(btn.contains("10.0dip"));
            String rr = read(RES + "drawable/round_rect_shape_"
                + t + ".xml");
            assertTrue(rr.contains("12.0dip"));
        }
        // world toolbar gradient, split drawer themed,
        // dialog chat text themed (dark-card readable)
        String world = read(RES + "layout/world_view.xml");
        assertTrue(world.contains("?topBarBackground"));
        assertFalse(world.contains("ThemeOverlay.Lumiya.PopupMenu\""));
        for (String f : new String[] {
                "split_details.xml", "split_selector.xml"}) {
            String split = read(RES + "layout/" + f);
            assertTrue(split.contains("?navDrawerBackgroundColor"));
            assertFalse(split.contains("#ff111111"));
        }
        String dlg = read(RES + "layout/chat_message_dialog.xml");
        assertFalse(dlg.contains("primary_material_dark"));
        assertTrue(dlg.contains("?CardViewDefaultText"));
    }

    @Test
    public void fencesUntouched() throws Exception {
        // CompactTopBar 75% geometry unchanged
        String bar = read(JAVA + "ui/common/CompactTopBar.java");
        assertTrue(bar.contains("0.75"));
        // GlobalOptions default field is grey, stored read
        // goes through the mapper with grey default
        String go = read(JAVA + "GlobalOptions.java");
        assertTrue(go.contains("Theme_Lumiya_Grey"));
        // BUILD 9.96: safePrefString, grey default kept.
        assertTrue(go.contains("\"theme\", \"grey\""));
        assertTrue(go.contains("chat_font_size"));
    }
}
