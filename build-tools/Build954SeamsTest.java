import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.view.ContextThemeWrapper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.SeekBar;
import androidx.preference.PreferenceManager;
import com.lumiyaviewer.lumiya.R;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.render.ChatPanelView;
import com.lumiyaviewer.lumiya.ui.render.WorldViewActivity;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.UUID;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;

/** BUILD 9.54: 3D chat window -- bottom anchor lifts above
 *  the keyboard (IME), default docked location is top,
 *  transparency slider opposite Float in the button row,
 *  and position/float/transparency persist across
 *  sessions. Red-first against clean 9.53 classes. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class Build954SeamsTest {

    static String read(String rel) throws Exception {
        return new String(Files.readAllBytes(Paths.get(rel)));
    }

    static final String JAVA =
        "../app/src/main/java/com/lumiyaviewer/lumiya/";

    static View findByDescription(View root, String desc) {
        if (desc.equals(String.valueOf(
                root.getContentDescription()))) {
            return root;
        }
        if (root instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) root;
            for (int i = 0; i < group.getChildCount(); i++) {
                View found = findByDescription(
                    group.getChildAt(i), desc);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    static SharedPreferences prefs() {
        return PreferenceManager.getDefaultSharedPreferences(
            RuntimeEnvironment.getApplication());
    }

    static void clearChatPrefs() {
        prefs().edit()
            .remove("chat_window_at_top")
            .remove("chat_window_floating")
            .remove("chat_window_saved_at_top")
            .remove("chat_window_float_x")
            .remove("chat_window_float_y")
            .remove("chat_window_float_width")
            .remove("chat_window_float_height")
            .remove("chat_window_opacity")
            .commit();
    }

    /* Pure seams: IME geometry + opacity mapping. */
    @Test
    public void imeGeometrySeams() throws Exception {
        Method margin = WorldViewActivity.class.getMethod(
            "chatImeBottomMarginPx",
            boolean.class, boolean.class, int.class);
        // docked bottom: whole IME height lifts the panel
        assertEquals(800, margin.invoke(null, false, false, 800));
        // docked top / floating: no bottom margin (floating
        // shift is separate), negative IME clamps to 0
        assertEquals(0, margin.invoke(null, true, false, 800));
        assertEquals(0, margin.invoke(null, false, true, 800));
        assertEquals(0, margin.invoke(null, false, false, -5));

        Method height = WorldViewActivity.class.getMethod(
            "chatDockedHeightPx",
            int.class, int.class, boolean.class);
        // no keyboard: 45% of parent either anchor
        assertEquals(900, height.invoke(null, 2000, 0, false));
        assertEquals(900, height.invoke(null, 2000, 0, true));
        // bottom + keyboard: panel fits above the keyboard
        // (2000-800=1200 available, 45% of that), never
        // taller than the space above the IME
        int h = (Integer) height.invoke(null, 2000, 800, false);
        assertEquals(540, h);
        assertTrue(h + 800 <= 2000);
        // top anchor ignores IME height
        assertEquals(900, height.invoke(null, 2000, 800, true));
        // degenerate parent stays sane
        assertEquals(0, height.invoke(null, 0, 800, false));

        Method shift = WorldViewActivity.class.getMethod(
            "chatFloatImeShiftPx",
            int.class, int.class, int.class, int.class);
        // floating window bottom at 1900, keyboard top at
        // 1200: shift up 700 so input clears the keyboard
        assertEquals(700, shift.invoke(null, 2000, 1900, 800, 900));
        // already clear: no shift; no keyboard: no shift
        assertEquals(0, shift.invoke(null, 2000, 1000, 800, 900));
        assertEquals(0, shift.invoke(null, 2000, 1900, 0, 900));
        // never shift the top off-screen
        assertEquals(100, shift.invoke(null, 2000, 1900, 800, 100));
    }

    @Test
    public void opacitySeams() throws Exception {
        Method clamp = ChatPanelView.class.getMethod(
            "clampChatOpacity", float.class);
        assertEquals(1.0f, (Float) clamp.invoke(null, 1.0f), 0.001f);
        assertEquals(1.0f, (Float) clamp.invoke(null, 2.0f), 0.001f);
        assertEquals(0.2f, (Float) clamp.invoke(null, 0.0f), 0.001f);
        assertEquals(0.2f, (Float) clamp.invoke(null, -1.0f), 0.001f);
        assertEquals(0.55f, (Float) clamp.invoke(null, 0.55f), 0.001f);
        assertEquals(1.0f,
            (Float) clamp.invoke(null, Float.NaN), 0.001f);

        Method alpha = ChatPanelView.class.getMethod(
            "chatOpacityAlpha", float.class, int.class);
        // scales the colour's own alpha, keeps RGB
        int c = (Integer) alpha.invoke(null, 0.5f, 0xFF336699);
        assertEquals(128, Color.alpha(c));
        assertEquals(0x336699, c & 0xFFFFFF);
        assertEquals(255, Color.alpha(
            (Integer) alpha.invoke(null, 1.0f, 0xFF336699)));
        assertEquals(51, Color.alpha(
            (Integer) alpha.invoke(null, 0.0f, 0xFF336699)));

        Method progress = ChatPanelView.class.getMethod(
            "chatOpacityProgress", float.class);
        Method fromProgress = ChatPanelView.class.getMethod(
            "chatOpacityFromProgress", int.class);
        assertEquals(100, progress.invoke(null, 1.0f));
        assertEquals(20, progress.invoke(null, 0.2f));
        assertEquals(1.0f,
            (Float) fromProgress.invoke(null, 100), 0.001f);
        assertEquals(0.2f,
            (Float) fromProgress.invoke(null, 0), 0.001f);
        assertEquals(0.6f,
            (Float) fromProgress.invoke(null, 60), 0.001f);
    }

    /* Hierarchy: slider sits opposite (left of) Float in
     * the button row, drives card background alpha only,
     * and the value persists in default prefs. */
    @Test
    public void transparencySliderHierarchy() throws Exception {
        clearChatPrefs();
        Context base = RuntimeEnvironment.getApplication();
        Context ctx = new ContextThemeWrapper(base,
            R.style.Theme_Lumiya_Grey);
        ChatPanelView panel = new ChatPanelView(ctx);
        View sliderView = findByDescription(panel,
            "Chat window transparency");
        assertNotNull("transparency slider present", sliderView);
        assertTrue(sliderView instanceof SeekBar);
        SeekBar slider = (SeekBar) sliderView;
        View toggle = findByDescription(panel, "Float chat window");
        assertNotNull(toggle);
        // same row, slider before (opposite end from) Float
        ViewGroup row = (ViewGroup) slider.getParent();
        assertEquals(row, toggle.getParent());
        assertTrue(row.indexOfChild(slider)
            < row.indexOfChild(toggle));
        // default fully opaque
        assertEquals(100, slider.getProgress());
        int opaque = panel.binding.chatPanelCardView
            .getCardBackgroundColor().getDefaultColor();
        assertEquals(255, Color.alpha(opaque));
        // drag to 50%: card alpha halves, text stays opaque
        slider.setProgress(50);
        int half = panel.binding.chatPanelCardView
            .getCardBackgroundColor().getDefaultColor();
        assertEquals(128, Color.alpha(half));
        assertEquals(opaque & 0xFFFFFF, half & 0xFFFFFF);
        assertEquals(1.0f, panel.getAlpha(), 0.001f);
        assertEquals(0.5f,
            prefs().getFloat("chat_window_opacity", -1f), 0.001f);
        // a fresh panel (next session) restores it
        ChatPanelView panel2 = new ChatPanelView(ctx);
        SeekBar slider2 = (SeekBar) findByDescription(panel2,
            "Chat window transparency");
        assertEquals(50, slider2.getProgress());
        assertEquals(128, Color.alpha(panel2.binding
            .chatPanelCardView.getCardBackgroundColor()
            .getDefaultColor()));
        clearChatPrefs();
    }

    /* Hierarchy: fresh install defaults to top; position,
     * float state and fractions persist across activity
     * recreation (session), close no longer resets float. */
    @Test
    public void defaultTopAndPersistenceHierarchy()
            throws Exception {
        clearChatPrefs();
        UUID agent = UUID.fromString(
            "12345678-1234-1234-1234-1234567890ab");
        UserManager.INSTANCE.getUserManager(agent);
        Intent intent = new Intent();
        intent.putExtra("activeAgentUUID", agent.toString());

        ActivityController<WorldViewActivity> controller =
            Robolectric.buildActivity(WorldViewActivity.class, intent);
        WorldViewActivity activity = controller.get();
        controller.create().start().resume();
        View panel = activity.findViewById(R.id.chat_panel_view);
        Method open = WorldViewActivity.class
            .getDeclaredMethod("openChatPanel");
        open.setAccessible(true);
        open.invoke(activity);
        FrameLayout.LayoutParams lp =
            (FrameLayout.LayoutParams) panel.getLayoutParams();
        assertEquals("default docked at top",
            48, lp.gravity & 0x70);
        // move to bottom: persisted
        Method togglePos = WorldViewActivity.class
            .getDeclaredMethod("toggleChatPanelPosition");
        togglePos.setAccessible(true);
        togglePos.invoke(activity);
        lp = (FrameLayout.LayoutParams) panel.getLayoutParams();
        assertEquals(80, lp.gravity & 0x70);
        assertFalse(prefs().getBoolean("chat_window_at_top", true));
        // float it: persisted with fractions
        Method toggleFloat = WorldViewActivity.class
            .getDeclaredMethod("toggleChatPanelFloat");
        toggleFloat.setAccessible(true);
        toggleFloat.invoke(activity);
        assertTrue(prefs().getBoolean(
            "chat_window_floating", false));
        assertTrue(prefs().contains("chat_window_float_x"));
        // close while floating keeps float for next open
        Method close = WorldViewActivity.class
            .getDeclaredMethod("closeChatPanel");
        close.setAccessible(true);
        close.invoke(activity);
        open.invoke(activity);
        assertNotNull(findByDescription(panel, "Dock chat window"));
        controller.pause().stop().destroy();

        // next session: still floating, dock returns to bottom
        ActivityController<WorldViewActivity> controller2 =
            Robolectric.buildActivity(WorldViewActivity.class, intent);
        WorldViewActivity activity2 = controller2.get();
        controller2.create().start().resume();
        View panel2 = activity2.findViewById(R.id.chat_panel_view);
        open.invoke(activity2);
        assertNotNull("float restored across sessions",
            findByDescription(panel2, "Dock chat window"));
        toggleFloat.invoke(activity2);
        FrameLayout.LayoutParams lp2 =
            (FrameLayout.LayoutParams) panel2.getLayoutParams();
        assertEquals("dock restores saved bottom",
            80, lp2.gravity & 0x70);
        assertFalse(prefs().getBoolean(
            "chat_window_floating", true));
        controller2.pause().stop().destroy();
        clearChatPrefs();
    }

    /* Source pins: IME listener feeds chat geometry (the
     * panel is a sibling of the padded column, which is
     * why the keyboard covered it), defaults/persist keys. */
    @Test
    public void sourcePins() throws Exception {
        String world = read(JAVA + "ui/render/WorldViewActivity.java");
        assertTrue(world.contains("chatImeBottomMarginPx"));
        assertTrue(world.contains("chatWindowImeBottomPx"));
        assertTrue(world.contains("chat_window_at_top"));
        assertTrue(world.contains("chat_window_floating"));
        String panel = read(JAVA + "ui/render/ChatPanelView.java");
        assertTrue(panel.contains("Chat window transparency"));
        assertTrue(panel.contains("chat_window_opacity"));
        // default top, not the old implicit bottom
        assertTrue(world.contains("chatPanelAtTop = true"));
    }
}
