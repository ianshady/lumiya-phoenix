import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.Intent;
import android.view.ContextThemeWrapper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import com.lumiyaviewer.lumiya.R;
import com.lumiyaviewer.lumiya.react.SubscriptionPool;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.SLCircuit;
import com.lumiyaviewer.lumiya.slproto.SLCircuitInfo;
import com.lumiyaviewer.lumiya.slproto.avatar.SLScriptPermissions;
import com.lumiyaviewer.lumiya.slproto.chat.SLChatPermissionRequestEvent;
import com.lumiyaviewer.lumiya.slproto.messages.ScriptAnswerYes;
import com.lumiyaviewer.lumiya.slproto.messages.ScriptQuestion;
import com.lumiyaviewer.lumiya.slproto.modules.SLAvatarControl;
import com.lumiyaviewer.lumiya.slproto.modules.SLModule;
import com.lumiyaviewer.lumiya.slproto.modules.SLModules;
import com.lumiyaviewer.lumiya.slproto.users.manager.ObjectPopupsManager;
import com.lumiyaviewer.lumiya.slproto.users.manager.UnreadNotificationManager;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.common.ConnectedActivity;
import com.lumiyaviewer.lumiya.ui.render.WorldViewActivity;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.channels.DatagramChannel;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.UUID;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;
import sun.misc.Unsafe;

/** BUILD 9.64: object-permission popup vs idle fade,
 * full known script-permission mask (bits 1..20),
 * Firestorm deny (ScriptAnswerYes mask 0).
 * Red-first against clean 9.63 classes. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class Build964SeamsTest {

    static final String JAVA =
        "../app/src/main/java/com/lumiyaviewer/lumiya/";
    static final UUID AGENT = UUID.fromString(
        "12345678-1234-1234-1234-123456789964");
    static final UUID TASK = UUID.fromString(
        "22345678-1234-1234-1234-123456789964");
    static final UUID ITEM = UUID.fromString(
        "32345678-1234-1234-1234-123456789964");

    static String read(String rel) throws Exception {
        return new String(Files.readAllBytes(
            Paths.get(JAVA + rel)), StandardCharsets.UTF_8);
    }

    static Context ctx() {
        return new ContextThemeWrapper(
            RuntimeEnvironment.getApplication(),
            R.style.Theme_Lumiya_Grey);
    }

    @SuppressWarnings("unchecked")
    static <T> T alloc(Class<T> cls) throws Exception {
        Field f = Unsafe.class.getDeclaredField("theUnsafe");
        f.setAccessible(true);
        return (T) ((Unsafe) f.get(null)).allocateInstance(cls);
    }

    static void setField(Object target, Class<?> cls, String name,
            Object value) throws Exception {
        Field f = cls.getDeclaredField(name);
        f.setAccessible(true);
        f.set(target, value);
    }

    static Object getField(Object target, Class<?> cls, String name)
            throws Exception {
        Field f = cls.getDeclaredField(name);
        f.setAccessible(true);
        return f.get(target);
    }

    static SLChatPermissionRequestEvent event(int questions) {
        ScriptQuestion q = new ScriptQuestion();
        q.Data_Field.TaskID = TASK;
        q.Data_Field.ItemID = ITEM;
        q.Data_Field.ObjectName =
            "NEW CLUB ENTRANCE".getBytes(StandardCharsets.UTF_8);
        q.Data_Field.ObjectOwner =
            "Owner".getBytes(StandardCharsets.UTF_8);
        q.Data_Field.Questions = questions;
        return new SLChatPermissionRequestEvent(q, AGENT);
    }

    // ---- permission mask / text ----

    @Test
    public void knownMaskBits1To20WithText() {
        SLScriptPermissions[] values = SLScriptPermissions.values();
        assertEquals(20, values.length);
        int union = 0;
        for (int i = 0; i < values.length; i++) {
            assertEquals("bit " + (i + 1),
                1 << (i + 1), values[i].getPermMask());
            assertNotNull(values[i].getMessage());
            assertFalse(values[i].getMessage().isEmpty());
            union |= values[i].getPermMask();
        }
        assertEquals(0x1FFFFE, union);
        // new high bits carry display text
        String all = event(0x1FFFFE).getText(ctx(),
            allocQuiet(UserManager.class));
        String[] fragments = {
            "teleport", "experience", "estate", "override",
            "return objects", "sit", "environment",
            "privileged land", "game control"};
        for (String fragment : fragments) {
            assertTrue("text contains: " + fragment,
                all.toLowerCase().contains(fragment));
        }
    }

    static <T> T allocQuiet(Class<T> cls) {
        try {
            return alloc(cls);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void entranceMaskKeepsTeleport() {
        // screenshot shape 3124 plus PERMISSION_TELEPORT
        SLChatPermissionRequestEvent e = event(3124 | 4096);
        assertEquals(7220, e.getQuestions());
        String text = e.getText(ctx(), allocQuiet(UserManager.class));
        assertTrue(text.toLowerCase().contains("teleport"));
        assertTrue(text.contains("control your camera"));
        assertTrue(text.contains("animate your avatar"));
    }

    @Test
    public void highBitOnlyStillDialogs() throws Exception {
        SLChatPermissionRequestEvent e = event(4096);
        assertEquals(4096, e.getQuestions());
        assertTrue("HandleScriptQuestion gate questions!=0",
            e.getQuestions() != 0);
        assertTrue(e.getText(ctx(), allocQuiet(UserManager.class))
            .toLowerCase().contains("teleport"));
        // every new bit alone survives
        for (int bit = 4096; bit <= 1048576; bit <<= 1) {
            assertEquals(bit, event(bit).getQuestions());
        }
        String src = read("slproto/modules/SLAvatarControl.java");
        assertTrue(src.contains("getQuestions() != 0"));
    }

    @Test
    public void unknownBitsDroppedNotGranted() {
        assertEquals(7220,
            event(7220 | (1 << 21) | 1).getQuestions());
        assertEquals(0, event((1 << 21) | 1).getQuestions());
        assertEquals(0x1FFFFE,
            event(0x1FFFFE | (1 << 21) | (1 << 30) | 1)
                .getQuestions());
    }

    // ---- Allow / Deny wire answer, captured in the
    // real outgoing queue of an allocated circuit ----

    static class Harness {
        UserManager userManager;
        ConcurrentLinkedQueue<?> queue;
        Selector selector;
        DatagramChannel channel;
        void close() throws Exception {
            if (channel != null) channel.close();
            if (selector != null) selector.close();
        }
    }

    static Harness harness() throws Exception {
        Harness h = new Harness();
        SLAgentCircuit circuit = alloc(SLAgentCircuit.class);
        h.queue = new ConcurrentLinkedQueue<>();
        setField(circuit, SLCircuit.class, "lastSeqNum",
            new AtomicInteger(0));
        setField(circuit, SLCircuit.class, "outgoingQueue", h.queue);
        setField(circuit, SLCircuit.class, "pendingAcks",
            new java.util.ArrayList<>());
        h.selector = Selector.open();
        h.channel = DatagramChannel.open();
        h.channel.configureBlocking(false);
        SelectionKey key = h.channel.register(
            h.selector, SelectionKey.OP_READ);
        setField(circuit, SLCircuit.class, "selectionKey", key);
        setField(circuit, SLCircuit.class, "selector", h.selector);

        SLCircuitInfo info = alloc(SLCircuitInfo.class);
        setField(info, SLCircuitInfo.class, "agentID", AGENT);
        setField(info, SLCircuitInfo.class, "sessionID", TASK);

        SLAvatarControl control = alloc(SLAvatarControl.class);
        setField(control, SLModule.class, "agentCircuit", circuit);
        setField(control, SLModule.class, "circuitInfo", info);

        SLModules modules = alloc(SLModules.class);
        setField(modules, SLModules.class, "avatarControl", control);
        setField(circuit, SLAgentCircuit.class, "modules", modules);

        UserManager um = alloc(UserManager.class);
        setField(um, UserManager.class, "activeAgentCircuit",
            new AtomicReference<>(circuit));
        setField(um, UserManager.class, "objectPopupsManager",
            new ObjectPopupsManager(um));
        UnreadNotificationManager unread =
            alloc(UnreadNotificationManager.class);
        setField(unread, UnreadNotificationManager.class,
            "unreadNotificationInfoPool",
            new SubscriptionPool<>());
        setField(um, UserManager.class, "notificationManager",
            unread);
        h.userManager = um;
        return h;
    }

    @Test
    public void allowSendsFullKnownMask() throws Exception {
        Harness h = harness();
        try {
            event(3124 | 4096).onYesAction(ctx(), h.userManager);
            assertEquals(1, h.queue.size());
            ScriptAnswerYes msg =
                (ScriptAnswerYes) h.queue.peek();
            assertEquals(7220, msg.Data_Field.Questions);
            assertEquals(TASK, msg.Data_Field.TaskID);
            assertEquals(ITEM, msg.Data_Field.ItemID);
            assertEquals(AGENT, msg.AgentData_Field.AgentID);
            assertTrue(msg.getIsReliable());
        } finally {
            h.close();
        }
    }

    @Test
    public void denySendsMaskZero() throws Exception {
        Harness h = harness();
        try {
            event(3124 | 4096).onNoAction(ctx(), h.userManager);
            assertEquals("deny still answers (Firestorm)",
                1, h.queue.size());
            ScriptAnswerYes msg =
                (ScriptAnswerYes) h.queue.peek();
            assertEquals(0, msg.Data_Field.Questions);
            assertEquals(TASK, msg.Data_Field.TaskID);
            assertEquals(ITEM, msg.Data_Field.ItemID);
            assertTrue(msg.getIsReliable());
        } finally {
            h.close();
        }
    }

    // ---- popup vs idle fade: real world_view hierarchy ----

    @Test
    public void popupNeverGatedAndFadeSuppressed()
            throws Exception {
        UserManager.INSTANCE.getUserManager(AGENT);
        Intent intent = new Intent();
        intent.putExtra("activeAgentUUID", AGENT.toString());
        ActivityController<WorldViewActivity> controller =
            Robolectric.buildActivity(
                WorldViewActivity.class, intent);
        WorldViewActivity activity = controller.get();
        controller.create().start().resume();
        ShadowLooper.idleMainLooper();

        ViewGroup container = (ViewGroup) activity.findViewById(
            R.id.object_popups_container);
        assertNotNull(container);
        Button allow = new Button(activity);
        allow.setId(R.id.buttonYesNoAccept);
        allow.setText("Allow");
        container.addView(allow);
        View insets = activity.findViewById(R.id.insets_background);
        Method gating = WorldViewActivity.class
            .getDeclaredMethod("applyOverlayGating");
        gating.setAccessible(true);
        Field faded = WorldViewActivity.class
            .getDeclaredField("overlayIdleFaded");
        faded.setAccessible(true);

        // idle-faded, no popup flag: container + Allow are
        // never gated (9.63 disabled both here)
        faded.setBoolean(activity, true);
        insets.setAlpha(0.0f);
        gating.invoke(activity);
        assertTrue("container enabled while idle-faded",
            container.isEnabled());
        assertTrue("Allow enabled while idle-faded",
            allow.isEnabled());

        // popup displayed while faded: gating pass itself
        // restores visibility (alpha + faded flag)
        setField(activity, ConnectedActivity.class,
            "singleObjectPopupsDisplayed", true);
        gating.invoke(activity);
        assertFalse(faded.getBoolean(activity));
        assertEquals(1.0f, insets.getAlpha(), 0.001f);
        assertTrue(allow.isEnabled());
        assertEquals(View.VISIBLE, container.getVisibility());

        // fade start is suppressed while popup displayed
        activity.startFadingButtons();
        ShadowLooper.idleMainLooper();
        assertFalse("fade suppressed with popup up",
            faded.getBoolean(activity));
        assertEquals(1.0f, insets.getAlpha(), 0.001f);
        assertTrue(allow.isEnabled());

        // arrival while faded wakes the GUI
        faded.setBoolean(activity, true);
        insets.setAlpha(0.0f);
        allow.setEnabled(false);
        activity.onNewObjectPopup(event(7220));
        ShadowLooper.idleMainLooper();
        assertFalse("popup arrival clears idle fade",
            faded.getBoolean(activity));
        assertEquals(1.0f, insets.getAlpha(), 0.001f);
        assertTrue(container.isEnabled());

        controller.pause().stop().destroy();
    }

    @Test
    public void wiringPins() throws Exception {
        String wva = read("ui/render/WorldViewActivity.java");
        assertFalse("popup container never idle-gated",
            wva.contains(
                "b.objectPopupsContainer, idleOnly"));
        assertTrue(wva.contains("onNewObjectPopup"));
        assertTrue(wva.contains("hasObjectPopupDisplayed"));
        String event = read(
            "slproto/chat/SLChatPermissionRequestEvent.java");
        assertTrue(event.contains("0x1FFFFE"));
    }
}
