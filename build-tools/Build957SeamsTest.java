import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.view.ContextThemeWrapper;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.CheckBox;
import com.lumiyaviewer.lumiya.dao.DaoMaster;
import com.lumiyaviewer.lumiya.dao.DaoSession;
import com.lumiyaviewer.lumiya.dao.Friend;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.react.OpportunisticExecutor;
import com.lumiyaviewer.lumiya.react.Subscription;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.messages.GrantUserRights;
import com.lumiyaviewer.lumiya.slproto.users.manager.ChatterList;
import com.lumiyaviewer.lumiya.slproto.users.manager.FriendManager;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.chat.profiles.UserMainProfileTab;
import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import sun.misc.Unsafe;

/** BUILD 9.57: friend permissions (Firestorm rights).
 * Profile card with icon+short-label checkboxes editing
 * rightsGiven (1 online, 2 map, 4 modify), map coupled to
 * online, modify grant confirmed, GrantUserRights Low 320
 * complete-mask send (optimistic + DB persist), inbound
 * ChangeUserRights echo/from handling with the cached
 * online bit preserved on the from side. Red-first
 * against clean 9.56. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class Build957SeamsTest {

    static String read(String rel) throws Exception {
        return new String(Files.readAllBytes(Paths.get(
            "../app/src/main/java/com/lumiyaviewer/lumiya/"
                + rel)));
    }

    static String readRes(String rel) throws Exception {
        return new String(Files.readAllBytes(Paths.get(
            "../app/src/main/res/" + rel)));
    }

    @Test
    public void maskMergeAndCoupling() {
        // grant online on empty
        assertEquals(1, FriendManager.mergeFriendRights(0, 1, true));
        // grant map implies online (profile coupling)
        assertEquals(3, FriendManager.mergeFriendRights(0, 2, true));
        assertEquals(7, FriendManager.mergeFriendRights(5, 2, true));
        // revoke online clears map too, keeps modify
        assertEquals(4, FriendManager.mergeFriendRights(7, 1, false));
        assertEquals(0, FriendManager.mergeFriendRights(3, 1, false));
        // revoke map keeps online/modify
        assertEquals(5, FriendManager.mergeFriendRights(7, 2, false));
        // modify toggles alone
        assertEquals(7, FriendManager.mergeFriendRights(3, 4, true));
        assertEquals(3, FriendManager.mergeFriendRights(7, 4, false));
        // unknown bits preserved (complete-mask replacement
        // must not drop bits this UI does not know)
        assertEquals(0x11, FriendManager.mergeFriendRights(
            0x10, 1, true));
        assertEquals(0x10, FriendManager.mergeFriendRights(
            0x13, 1, false));
    }

    @Test
    public void modifyGrantNeedsConfirmationOnly() {
        assertTrue(FriendManager.needsModifyConfirmation(1, 5));
        assertTrue(FriendManager.needsModifyConfirmation(0, 4));
        // revoke is immediate (Firestorm people-list rule)
        assertFalse(FriendManager.needsModifyConfirmation(5, 1));
        // no modify change: no dialog
        assertFalse(FriendManager.needsModifyConfirmation(1, 3));
        assertFalse(FriendManager.needsModifyConfirmation(5, 7));
        // UI action decision mirrors it
        assertEquals(UserMainProfileTab.PERM_ACTION_CONFIRM_MODIFY,
            UserMainProfileTab.friendPermissionAction(1, 4, true));
        assertEquals(UserMainProfileTab.PERM_ACTION_APPLY,
            UserMainProfileTab.friendPermissionAction(5, 4, false));
        assertEquals(UserMainProfileTab.PERM_ACTION_APPLY,
            UserMainProfileTab.friendPermissionAction(1, 2, true));
        assertEquals(UserMainProfileTab.PERM_ACTION_APPLY,
            UserMainProfileTab.friendPermissionAction(3, 1, false));
    }

    @Test
    public void grantMessageConstruction() {
        UUID me = UUID.randomUUID();
        UUID session = UUID.randomUUID();
        UUID friend = UUID.randomUUID();
        GrantUserRights msg = SLAgentCircuit.buildGrantUserRights(
            me, session, friend, 5);
        assertEquals(me, msg.AgentData_Field.AgentID);
        assertEquals(session, msg.AgentData_Field.SessionID);
        assertEquals(1, msg.Rights_Fields.size());
        assertEquals(friend,
            msg.Rights_Fields.get(0).AgentRelated);
        assertEquals(5, msg.Rights_Fields.get(0).RelatedRights);
        assertTrue("reliable", msg.getIsReliable());
        // Low 320 on the wire: FFFF 01 40
        ByteBuffer buf = ByteBuffer.allocate(msg.CalcPayloadSize());
        msg.PackPayload(buf);
        byte[] bytes = buf.array();
        assertEquals((byte) 0xff, bytes[0]);
        assertEquals((byte) 0xff, bytes[1]);
        assertEquals((byte) 0x01, bytes[2]);
        assertEquals((byte) 0x40, bytes[3]);
        assertEquals(57, msg.CalcPayloadSize());
    }

    static Object allocate(Class<?> cls) throws Exception {
        Field f = Unsafe.class.getDeclaredField("theUnsafe");
        f.setAccessible(true);
        return ((Unsafe) f.get(null)).allocateInstance(cls);
    }

    static void setField(Object o, String name, Object v)
            throws Exception {
        Field f = o.getClass().getDeclaredField(name);
        f.setAccessible(true);
        f.set(o, v);
    }

    static FriendManager realManager(DaoSession session)
            throws Exception {
        UserManager um = (UserManager) allocate(UserManager.class);
        setField(um, "dbExecutor",
            new OpportunisticExecutor("test957-db"));
        ChatterList cl = (ChatterList) allocate(ChatterList.class);
        return new FriendManager(um, session, cl);
    }

    @Test
    public void changeUserRightsEchoAndFrom() throws Exception {
        SQLiteDatabase db = SQLiteDatabase.create(null);
        DaoMaster.createAllTables(db, true);
        DaoSession session = new DaoMaster(db).newSession();
        FriendManager fm = realManager(session);
        UUID me = UUID.randomUUID();
        UUID friend = UUID.randomUUID();
        session.getFriendDao().insert(
            new Friend(friend, 1, 1, true));

        // pool subscriber sees rights updates (open profile)
        AtomicInteger seen = new AtomicInteger(Integer.MIN_VALUE);
        Subscription<UUID, Integer> sub = fm.getFriendRights()
            .subscribe(friend, new Subscription.OnData<Integer>() {
                @Override public void onData(Integer data) {
                    seen.set(data.intValue());
                }
            });
        assertNotNull(sub);

        // echo: AgentID == me -> rightsGiven replaced whole
        assertTrue(fm.applyChangeUserRights(me, me, friend, 7));
        Friend row = session.getFriendDao().load(friend);
        assertEquals(7, row.getRightsGiven());
        assertEquals(1, row.getRightsHas());

        // from friend: AgentID == friend -> rightsHas, but
        // the cached online bit is preserved (Firestorm
        // quirk: ChangeUserRights omits it)
        assertTrue(fm.applyChangeUserRights(
            me, friend, me, 6));
        row = session.getFriendDao().load(friend);
        assertEquals(7, row.getRightsGiven());
        assertEquals("online bit preserved", 7,
            row.getRightsHas());

        // from friend revoking map/modify, online still kept
        assertTrue(fm.applyChangeUserRights(me, friend, me, 0));
        row = session.getFriendDao().load(friend);
        assertEquals(1, row.getRightsHas());

        // cached online bit off stays off even if wire sets it
        session.getFriendDao().insert(
            new Friend(UUID.randomUUID(), 0, 0, false));
        UUID friend2 = UUID.randomUUID();
        session.getFriendDao().insert(
            new Friend(friend2, 0, 0, false));
        assertTrue(fm.applyChangeUserRights(
            me, friend2, me, 3));
        assertEquals(2, session.getFriendDao().load(friend2)
            .getRightsHas());

        // unknown friend dropped, nothing created
        UUID stranger = UUID.randomUUID();
        assertFalse(fm.applyChangeUserRights(
            me, me, stranger, 7));
        assertFalse(fm.applyChangeUserRights(
            me, stranger, me, 7));
        assertEquals(null, session.getFriendDao().load(stranger));

        // optimistic local update persists (echo may drop)
        assertTrue(fm.updateRightsGiven(friend, 5));
        assertEquals(5, session.getFriendDao().load(friend)
            .getRightsGiven());
        assertFalse(fm.updateRightsGiven(stranger, 5));

        // pool delivered the encoded rights at least once
        long deadline = System.currentTimeMillis() + 5000;
        while (seen.get() == Integer.MIN_VALUE
                && System.currentTimeMillis() < deadline) {
            Thread.sleep(20);
        }
        assertTrue("pool notified, saw " + seen.get(),
            seen.get() != Integer.MIN_VALUE);
        assertEquals(5, FriendManager.decodeRightsGiven(
            FriendManager.encodeRights(5, 1)));
        sub.unsubscribe();
        db.close();
    }

    @Test
    public void rightsHasPreserveOnlineBitPure() {
        assertEquals(7, FriendManager.rightsHasAfterChange(1, 6));
        assertEquals(1, FriendManager.rightsHasAfterChange(1, 0));
        assertEquals(2, FriendManager.rightsHasAfterChange(0, 3));
        assertEquals(0, FriendManager.rightsHasAfterChange(0, 1));
        assertEquals(6, FriendManager.rightsHasAfterChange(4, 6));
    }

    /** Real hierarchy: inflate the profile main tab layout,
     * drive the permissions card state for friend /
     * non-friend / self. */
    @Test
    public void profileCardHierarchy() {
        Context ctx = new ContextThemeWrapper(
            RuntimeEnvironment.getApplication(),
            R.style.Theme_Lumiya_Grey);
        View root = LayoutInflater.from(ctx).inflate(
            R.layout.user_profile_tab_main, null, false);
        View card = root.findViewById(
            R.id.friend_permissions_card_view);
        CheckBox online = (CheckBox) root.findViewById(
            R.id.friend_perm_online_checkbox);
        CheckBox map = (CheckBox) root.findViewById(
            R.id.friend_perm_map_checkbox);
        CheckBox edit = (CheckBox) root.findViewById(
            R.id.friend_perm_edit_checkbox);
        assertNotNull(card);
        assertNotNull(online);
        assertNotNull(map);
        assertNotNull(edit);
        // icons present, short labels, full descriptions
        assertNotNull(root.findViewById(
            R.id.friend_perm_online_icon));
        assertNotNull(root.findViewById(
            R.id.friend_perm_map_icon));
        assertNotNull(root.findViewById(
            R.id.friend_perm_edit_icon));
        assertEquals("Online", online.getText().toString());
        assertEquals("Map", map.getText().toString());
        assertEquals("Edit mine", edit.getText().toString());
        assertEquals("See when I am online",
            online.getContentDescription().toString());
        assertEquals("Find me on the world map",
            map.getContentDescription().toString());
        assertEquals("Edit, delete or take my objects",
            edit.getContentDescription().toString());

        // friend, rightsGiven=1: online only, map disabled
        UserMainProfileTab.applyFriendPermissionsState(
            card, online, map, edit,
            FriendManager.encodeRights(1, 1), false);
        assertEquals(View.VISIBLE, card.getVisibility());
        assertTrue(online.isChecked());
        assertFalse(map.isChecked());
        assertTrue("map enabled while online checked",
            map.isEnabled());
        assertFalse(edit.isChecked());

        // friend, rightsGiven=6 (map+modify, no online):
        // map shown unchecked+disabled (coupling)
        UserMainProfileTab.applyFriendPermissionsState(
            card, online, map, edit,
            FriendManager.encodeRights(6, 0), false);
        assertEquals(View.VISIBLE, card.getVisibility());
        assertFalse(online.isChecked());
        assertFalse(map.isChecked());
        assertFalse(map.isEnabled());
        assertTrue(edit.isChecked());

        // friend, all granted
        UserMainProfileTab.applyFriendPermissionsState(
            card, online, map, edit,
            FriendManager.encodeRights(7, 7), false);
        assertTrue(online.isChecked());
        assertTrue(map.isChecked());
        assertTrue(map.isEnabled());
        assertTrue(edit.isChecked());

        // non-friend: hidden
        UserMainProfileTab.applyFriendPermissionsState(
            card, online, map, edit,
            FriendManager.NO_FRIEND_RIGHTS, false);
        assertEquals(View.GONE, card.getVisibility());

        // self: hidden even with an encoded value
        UserMainProfileTab.applyFriendPermissionsState(
            card, online, map, edit,
            FriendManager.encodeRights(7, 7), true);
        assertEquals(View.GONE, card.getVisibility());
    }

    @Test
    public void wiringSourcePins() throws Exception {
        String circuit = read("slproto/SLAgentCircuit.java");
        assertTrue(circuit.contains(
            "public void HandleChangeUserRights("));
        assertTrue(circuit.contains("applyChangeUserRights("));
        assertTrue(circuit.contains(
            "public final void GrantFriendRights("));
        assertTrue(circuit.contains("buildGrantUserRights("));
        assertTrue(circuit.contains("updateRightsGiven("));

        String tab = read(
            "ui/chat/profiles/UserMainProfileTab.java");
        assertTrue(tab.contains("getFriendRights()"));
        assertTrue(tab.contains("GrantFriendRights("));
        assertTrue(tab.contains("AlertDialog.Builder"));
        assertTrue(tab.contains(
            "PERM_ACTION_CONFIRM_MODIFY"));
        assertTrue(tab.contains(
            "applyFriendPermissionsState("));

        String layout = readRes(
            "layout/user_profile_tab_main.xml");
        assertTrue(layout.contains("friend_permissions_card_view"));
        assertTrue(layout.contains("@drawable/user_online"));
        assertTrue(layout.contains("@drawable/menu_pin_map_light"));
        assertTrue(layout.contains("@drawable/menu_edit_light"));

        String strings = readRes("values/strings.xml");
        assertTrue(strings.contains(
            "name=\"friend_perm_online\""));
        assertTrue(strings.contains(
            "See when I am online"));
        assertTrue(strings.contains(
            "Edit, delete or take my objects"));
    }
}
