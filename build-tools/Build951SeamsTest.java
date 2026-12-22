import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import android.content.Context;
import android.content.Intent;
import android.view.ContextThemeWrapper;
import android.view.View;
import android.view.ViewGroup;
import com.lumiyaviewer.lumiya.R;
import com.lumiyaviewer.lumiya.slproto.chat.SLChatOnlineOfflineEvent;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.chatsrc.ChatMessageSourceUser;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.render.ChatPanelView;
import com.lumiyaviewer.lumiya.ui.render.WorldViewActivity;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

/** BUILD 9.51: group-chat close stays closed (session),
 *  online notifications in chat (default OFF), offline IM
 *  indicator, 3D chat overlay gating (alpha-fade root
 *  cause), floating movable chat window. Red-first: every
 *  test here fails on the clean 9.50 classes. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class Build951SeamsTest {

    static String read(String rel) throws Exception {
        return new String(Files.readAllBytes(Paths.get(rel)));
    }

    static final String JAVA = "../app/src/main/java/com/lumiyaviewer/lumiya/";

    static Method seam(String cls, String name, Class<?>... params)
            throws Exception {
        return Class.forName(cls).getMethod(name, params);
    }

    @Test
    public void closedGroupSetIsGroupOnlyAndSessionScoped()
            throws Exception {
        String acm = "com.lumiyaviewer.lumiya.slproto.users.manager"
            + ".ActiveChattersManager";
        Method mark = seam(acm, "markClosedGroupChat",
            Set.class, ChatterID.class);
        Method clear = seam(acm, "clearClosedGroupChat",
            Set.class, ChatterID.class);
        Method isClosed = seam(acm, "isClosedGroupChat",
            Set.class, ChatterID.class);
        Method roll = seam(acm, "rollClosedGroupSession",
            Set.class, UUID.class, UUID.class);
        UUID agent = UUID.randomUUID();
        UUID group = UUID.randomUUID();
        Set<UUID> closed = new HashSet<>();
        ChatterID groupId = ChatterID.INSTANCE
            .getGroupChatterID(agent, group);
        ChatterID userId = ChatterID.INSTANCE
            .getUserChatterID(agent, group);
        ChatterID confId = ChatterID.INSTANCE
            .getConferenceChatterID(agent, group);
        ChatterID localId = ChatterID.INSTANCE
            .getLocalChatterID(agent);
        // only Group closes; user/conference/local untouched
        assertTrue((Boolean) mark.invoke(null, closed, groupId));
        assertFalse((Boolean) mark.invoke(null, closed, userId));
        assertFalse((Boolean) mark.invoke(null, closed, confId));
        assertFalse((Boolean) mark.invoke(null, closed, localId));
        assertEquals(1, closed.size());
        assertTrue((Boolean) isClosed.invoke(null, closed, groupId));
        assertFalse((Boolean) isClosed.invoke(null, closed, userId));
        assertFalse((Boolean) isClosed.invoke(null, closed, confId));
        // same session: closure survives (teleport/reconnect)
        UUID session = UUID.randomUUID();
        assertEquals(session,
            roll.invoke(null, closed, session, session));
        assertEquals(1, closed.size());
        // fresh login session: closure cleared, new id adopted
        UUID next = UUID.randomUUID();
        assertEquals(next, roll.invoke(null, closed, session, next));
        assertTrue(closed.isEmpty());
        // user reopen clears
        mark.invoke(null, closed, groupId);
        assertTrue((Boolean) clear.invoke(null, closed, groupId));
        assertFalse((Boolean) isClosed.invoke(null, closed, groupId));
        // wiring pins: funnel + incoming gate + reopen hooks,
        // no dialog-18 leave, mute semantics left separate
        String src = read(JAVA
            + "slproto/users/manager/ActiveChattersManager.java");
        assertTrue(src.contains("closedGroupChats"));
        assertTrue(src.contains("noteGroupChatOpened"));
        assertTrue(src.contains("markClosedGroupChat("));
        assertTrue(src.contains("isClosedGroupChat("));
        String circuit = read(JAVA + "slproto/SLAgentCircuit.java");
        assertTrue(circuit.contains("noteGroupChatOpened"));
    }

    @Test
    public void presenceTransitionsAndInitialSyncSuppression()
            throws Exception {
        String fm = "com.lumiyaviewer.lumiya.slproto.users.manager"
            + ".FriendManager";
        Method transition = seam(fm, "isPresenceTransition",
            Boolean.class, boolean.class);
        assertTrue((Boolean) transition.invoke(null,
            Boolean.FALSE, true));
        assertTrue((Boolean) transition.invoke(null,
            Boolean.TRUE, false));
        assertFalse((Boolean) transition.invoke(null,
            Boolean.TRUE, true));
        assertFalse((Boolean) transition.invoke(null,
            Boolean.FALSE, false));
        assertFalse((Boolean) transition.invoke(null, null, true));
        // decision bits: 1 suppress, 2 nextPending, 4 nextSeen
        Method decide = seam(fm, "presenceSyncDecision",
            boolean.class, boolean.class, long.class, long.class,
            boolean.class, boolean.class);
        // first online batch inside grace window: suppress, keep
        assertEquals(7, decide.invoke(null,
            true, false, 10000L, 1000L, true, true));
        // split packet still inside window: suppress, keep
        assertEquals(7, decide.invoke(null,
            true, true, 10000L, 5000L, true, true));
        // after window, sync was seen: announce, disarm
        assertEquals(0, decide.invoke(null,
            true, true, 10000L, 11000L, true, true));
        // first batch arrives late (after window): suppress once
        assertEquals(1, decide.invoke(null,
            true, false, 10000L, 11000L, true, true));
        // offline never suppressed, state preserved
        assertEquals(6, decide.invoke(null,
            true, true, 10000L, 1000L, false, true));
        // not pending: announce
        assertEquals(0, decide.invoke(null,
            false, false, 0L, 1000L, true, true));
        // empty batch does not disarm
        assertEquals(2, decide.invoke(null,
            true, false, 10000L, 1000L, true, false));
        // wiring: returns transitions, updateFriendList arms sync
        String src = read(JAVA
            + "slproto/users/manager/FriendManager.java");
        assertTrue(src.contains("List<UUID> setUsersOnline"));
        assertTrue(src.contains("presenceSyncPending"));
        String circuit = read(JAVA + "slproto/SLAgentCircuit.java");
        assertTrue(circuit.contains("getOnlineNotificationsInChat()"));
        assertTrue(circuit.contains("HandleChatterOnlineStatus("));
    }

    @Test
    public void onlineNotificationsOptionDefaultsOff()
            throws Exception {
        String prefs = read("../app/src/main/res/xml"
            + "/preferences_chat.xml");
        assertTrue(prefs.contains(
            "Show online notifications in chat"));
        assertTrue(prefs.contains(
            "android:key=\"online_notifications_in_chat\""));
        int at = prefs.indexOf("online_notifications_in_chat");
        assertTrue(prefs.substring(at, at + 300)
            .contains("android:defaultValue=\"false\""));
        String options = read(JAVA + "GlobalOptions.java");
        assertTrue(options.contains("onlineNotificationsInChat"));
        assertTrue(options.contains(
            // BUILD 9.96: safePrefBoolean, default still false.
            "\"online_notifications_in_chat\", false)"));
        // the event must never open/reactivate a chatter
        SLChatOnlineOfflineEvent event = new SLChatOnlineOfflineEvent(
            new ChatMessageSourceUser(UUID.randomUUID()),
            UUID.randomUUID(), true);
        assertFalse(event.opensNewChatter());
    }

    @Test
    public void offlineImWarningOncePerEpisode() throws Exception {
        String circuit = "com.lumiyaviewer.lumiya.slproto"
            + ".SLAgentCircuit";
        Method known = seam(circuit, "knownOfflineIm",
            boolean.class, boolean.class, int.class, int.class);
        // known friend, offline, online-status right granted (1)
        assertTrue((Boolean) known.invoke(null, true, false, 1, 0));
        assertTrue((Boolean) known.invoke(null, true, false, 7, 0));
        // no online-status right: presence unknown, no warning
        assertFalse((Boolean) known.invoke(null, true, false, 0, 0));
        assertFalse((Boolean) known.invoke(null, true, false, 6, 0));
        // online friend / non-friend: no warning
        assertFalse((Boolean) known.invoke(null, true, true, 1, 0));
        assertFalse((Boolean) known.invoke(null, false, false, 1, 0));
        // only real IM dialog 0 (not autoresponse/typing/lure)
        assertFalse((Boolean) known.invoke(null, true, false, 1, 20));
        assertFalse((Boolean) known.invoke(null, true, false, 1, 41));
        assertFalse((Boolean) known.invoke(null, true, false, 1, 42));
        assertFalse((Boolean) known.invoke(null, true, false, 1, 26));
        Method due = seam(circuit, "offlineWarningDue",
            Set.class, UUID.class, boolean.class);
        Set<UUID> warned = new HashSet<>();
        UUID friend = UUID.randomUUID();
        assertTrue((Boolean) due.invoke(null, warned, friend, true));
        assertFalse((Boolean) due.invoke(null, warned, friend, true));
        // episode reset on coming online is the caller's remove
        warned.remove(friend);
        assertTrue((Boolean) due.invoke(null, warned, friend, true));
        assertFalse((Boolean) due.invoke(null, warned,
            UUID.randomUUID(), false));
        // wiring: Offline=1 on the wire for known-offline only
        String src = read(JAVA + "slproto/SLAgentCircuit.java");
        assertTrue(src.contains("offlineWarned"));
        assertTrue(src.contains("knownOfflineIm("));
    }

    @Test
    public void overlayGateTable() throws Exception {
        String wva = "com.lumiyaviewer.lumiya.ui.render"
            + ".WorldViewActivity";
        Method gate = seam(wva, "overlayGateMask",
            boolean.class, boolean.class, boolean.class,
            float.class, boolean.class);
        // mask: 1 left, 2 other, 4 movement (gated = hidden+off)
        assertEquals(0, gate.invoke(null,
            false, false, false, 1.0f, false));
        assertEquals(0, gate.invoke(null,
            false, true, false, 0.45f, false));
        // idle fade alone gates everything (disabled, alpha 0)
        assertEquals(7, gate.invoke(null,
            false, false, false, 1.0f, true));
        // chat docked bottom: everything gated
        assertEquals(7, gate.invoke(null,
            true, false, false, 1.0f, false));
        // chat docked top: movement shows, left/other gated
        assertEquals(3, gate.invoke(null,
            true, true, false, 0.45f, false));
        // floating clear of the bottom row: movement shows
        assertEquals(3, gate.invoke(null,
            true, false, true, 0.50f, false));
        assertEquals(3, gate.invoke(null,
            true, false, true, 0.55f, false));
        // floating over the bottom row: movement gated
        assertEquals(7, gate.invoke(null,
            true, false, true, 0.90f, false));
        // wiring pins: no alpha fade while chat open, gating
        // re-applied in the owner functions, CANCEL stops motion
        String src = read(JAVA + "ui/render/WorldViewActivity.java");
        assertTrue(src.contains("applyOverlayGating"));
        int open = src.indexOf("private final void openChatPanel()");
        String openBody = src.substring(open, open + 1600);
        assertFalse(openBody.contains("startFadingButtons()"));
        assertTrue(openBody.contains("wornItemsPanelView"));
        assertTrue(src.contains("ACTION_CANCEL"));
        assertTrue(src.contains("LOCK_MODE_LOCKED_CLOSED"));
    }

    @Test
    public void floatGeometrySeams() throws Exception {
        String wva = "com.lumiyaviewer.lumiya.ui.render"
            + ".WorldViewActivity";
        Method bottom = seam(wva, "chatFloatBottomFraction",
            float.class, float.class);
        assertEquals(0.45f,
            (Float) bottom.invoke(null, 0.0f, 0.45f), 0.001f);
        assertEquals(1.0f,
            (Float) bottom.invoke(null, 1.0f, 0.45f), 0.001f);
        assertEquals(0.725f,
            (Float) bottom.invoke(null, 0.5f, 0.45f), 0.001f);
        Method defaults = seam(wva, "chatFloatDefaultFractions",
            boolean.class);
        float[] fromBottom = (float[]) defaults.invoke(null, false);
        float[] fromTop = (float[]) defaults.invoke(null, true);
        // {x, y, width, height} fractions
        assertEquals(0.5f, fromBottom[0], 0.001f);
        assertEquals(0.85f, fromBottom[2], 0.001f);
        assertEquals(0.45f, fromBottom[3], 0.001f);
        assertTrue(fromBottom[1] > 0.9f);
        assertTrue(fromTop[1] < 0.1f);
        assertEquals(fromBottom[2], fromTop[2], 0.001f);
        assertEquals(fromBottom[3], fromTop[3], 0.001f);
    }

    static View findByDescription(View root, String desc) {
        if (desc.equals(String.valueOf(root.getContentDescription()))) {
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

    @Test
    public void floatToggleButtonAndGrip() throws Exception {
        Context base = RuntimeEnvironment.getApplication();
        Context ctx = new ContextThemeWrapper(base,
            R.style.Theme_Lumiya_Grey);
        ChatPanelView panel = new ChatPanelView(ctx);
        View toggle = findByDescription(panel, "Float chat window");
        assertNotNull("Float toggle present docked", toggle);
        View grip = findByDescription(panel,
            "Drag to move chat window");
        assertNotNull("grip present", grip);
        assertEquals(View.GONE, grip.getVisibility());
        assertTrue(panel.binding.chatPanelMove.isEnabled());
        Method setFloating = ChatPanelView.class
            .getMethod("setFloating", boolean.class);
        setFloating.invoke(panel, true);
        assertEquals(View.VISIBLE, grip.getVisibility());
        assertNotNull(findByDescription(panel, "Dock chat window"));
        assertFalse("move disabled while floating",
            panel.binding.chatPanelMove.isEnabled());
        setFloating.invoke(panel, false);
        assertEquals(View.GONE, grip.getVisibility());
        assertNotNull(findByDescription(panel, "Float chat window"));
        assertTrue(panel.binding.chatPanelMove.isEnabled());
        // toggle reports through a listener like close/move
        ChatPanelView.class.getMethod("setFloatToggleListener",
            kotlin.jvm.functions.Function0.class);
        ChatPanelView.class.getMethod("setGripTouchListener",
            View.OnTouchListener.class);
    }

    /* Hierarchy proof (desk rig idea 3): real world_view,
     * chat open docked bottom gates left+movement, docked
     * top reveals movement only, float/dock preserves the
     * panel, close restores by owners. */
    @Test
    public void worldViewChatGatingHierarchy() throws Exception {
        UUID agent = UUID.fromString(
            "12345678-1234-1234-1234-1234567890ab");
        UserManager.INSTANCE.getUserManager(agent);
        Intent intent = new Intent();
        intent.putExtra("activeAgentUUID", agent.toString());
        // BUILD 9.54: default docked location is top and
        // position persists -- start from clean prefs so
        // the default is what this hierarchy exercises.
        androidx.preference.PreferenceManager
            .getDefaultSharedPreferences(
                RuntimeEnvironment.getApplication()).edit()
            .remove("chat_window_at_top")
            .remove("chat_window_floating")
            .remove("chat_window_saved_at_top")
            .commit();
        ActivityController<WorldViewActivity> controller =
            Robolectric.buildActivity(WorldViewActivity.class, intent);
        WorldViewActivity activity = controller.get();
        controller.create().start().resume(); View gestures = activity.findViewById(R.id.button_gestures);
        View chat = activity.findViewById(R.id.button_chat);
        View move = activity.findViewById(R.id.move_buttons_layout);
        View panel = activity.findViewById(R.id.chat_panel_view);
        assertNotNull(gestures);
        assertNotNull(move);
        assertNotNull(panel);
        Method open = WorldViewActivity.class
            .getDeclaredMethod("openChatPanel");
        open.setAccessible(true);
        open.invoke(activity); assertEquals(View.VISIBLE, panel.getVisibility());
        // left buttons hidden + inactive, alpha back at 1
        assertEquals(View.INVISIBLE, gestures.getVisibility());
        assertFalse(gestures.isEnabled());
        assertEquals(View.INVISIBLE, chat.getVisibility());
        assertFalse(chat.isEnabled());
        View insets = activity.findViewById(R.id.insets_background);
        assertEquals(1.0f, insets.getAlpha(), 0.001f);
        // BUILD 9.54 default is docked TOP: movement
        // clear once owner state says shown
        Field showMove = WorldViewActivity.class
            .getDeclaredField("lastShowMoveControls");
        showMove.setAccessible(true);
        showMove.setBoolean(activity, true);
        Method togglePos = WorldViewActivity.class
            .getDeclaredMethod("toggleChatPanelPosition");
        togglePos.setAccessible(true);
        // docked bottom: movement gated too
        // BUILD 9.65: GONE, not INVISIBLE -- gated
        // movement must free its bottom-row width so
        // stand/deselect are not pushed off-screen.
        togglePos.invoke(activity);
        assertEquals(View.GONE, move.getVisibility());
        // docked top: movement shows, left stays gated
        togglePos.invoke(activity); assertEquals(View.VISIBLE, move.getVisibility());
        assertTrue(move.isEnabled());
        assertEquals(View.INVISIBLE, gestures.getVisibility());
        assertFalse(gestures.isEnabled());
        // float: grip shows, content preserved (same panel,
        // still visible), dock restores top position
        Method toggleFloat = WorldViewActivity.class
            .getDeclaredMethod("toggleChatPanelFloat");
        toggleFloat.setAccessible(true);
        toggleFloat.invoke(activity); assertEquals(View.VISIBLE, panel.getVisibility());
        assertNotNull(findByDescription(panel, "Dock chat window"));
        View grip = findByDescription(panel,
            "Drag to move chat window");
        assertEquals(View.VISIBLE, grip.getVisibility());
        toggleFloat.invoke(activity); assertEquals(View.GONE, grip.getVisibility());
        assertNotNull(findByDescription(panel, "Float chat window"));
        assertEquals(View.VISIBLE, move.getVisibility());
        // close: owners restore
        Method close = WorldViewActivity.class
            .getDeclaredMethod("closeChatPanel");
        close.setAccessible(true);
        close.invoke(activity); assertEquals(View.VISIBLE, gestures.getVisibility());
        assertTrue(gestures.isEnabled());
        assertEquals(View.VISIBLE, chat.getVisibility());
        assertTrue(chat.isEnabled());
        controller.pause().stop().destroy();
        // leave no persisted chat state for other tests
        androidx.preference.PreferenceManager
            .getDefaultSharedPreferences(
                RuntimeEnvironment.getApplication()).edit()
            .remove("chat_window_at_top")
            .remove("chat_window_floating")
            .remove("chat_window_saved_at_top")
            .commit();
    }
}
