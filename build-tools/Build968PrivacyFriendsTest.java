package com.lumiyaviewer.lumiya.ui.settings;

import android.app.AlertDialog;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.widget.FrameLayout;
import androidx.fragment.app.FragmentActivity;
import com.lumiyaviewer.lumiya.LumiyaApp;
import com.lumiyaviewer.lumiya.dao.DaoMaster;
import com.lumiyaviewer.lumiya.dao.DaoSession;
import com.lumiyaviewer.lumiya.dao.Friend;
import com.lumiyaviewer.lumiya.dao.UserName;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.react.OpportunisticExecutor;
import com.lumiyaviewer.lumiya.react.SubscriptionPool;
import com.lumiyaviewer.lumiya.slproto.users.manager.ChatterList;
import com.lumiyaviewer.lumiya.slproto.users.manager.FriendManager;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import java.util.UUID;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowAlertDialog;
import sun.misc.Unsafe;
import static org.junit.Assert.*;

/* BUILD 9.68: Privacy friend picker load. The 9.67
 * picker read a brand-new FriendDisplayDataList
 * synchronously -- always empty, hence "not loaded
 * yet". The picker now loads FriendDao + UserNameDao
 * rows login already wrote. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, qualifiers = "w384dp-h800dp")
public class Build968PrivacyFriendsTest {

    private Context context;
    private DaoSession session;
    private UserManager userManager;
    private SubscriptionPool<UUID, UserName> namePool;
    private final UUID zoe = UUID.randomUUID();
    private final UUID alice = UUID.randomUUID();
    private final UUID bob = UUID.randomUUID();
    private final UUID unnamed = UUID.randomUUID();

    static Object allocate(Class<?> cls) throws Exception {
        Field f = Unsafe.class
                .getDeclaredField("theUnsafe");
        f.setAccessible(true);
        return ((Unsafe) f.get(null))
                .allocateInstance(cls);
    }

    static void setField(Object o, String name, Object v)
            throws Exception {
        Field f = o.getClass().getDeclaredField(name);
        f.setAccessible(true);
        f.set(o, v);
    }

    @Before public void setUp() throws Exception {
        context = RuntimeEnvironment.getApplication();
        PreferenceManager
                .getDefaultSharedPreferences(context)
                .edit().clear().commit();
        Field m = LumiyaApp.class
                .getDeclaredField("mContext");
        m.setAccessible(true);
        m.set(null, context);

        SQLiteDatabase db = SQLiteDatabase.create(null);
        DaoMaster.createAllTables(db, true);
        session = new DaoMaster(db).newSession();
        /* Online + offline friends, as updateFriendList
         * leaves them after login. */
        session.getFriendDao().insert(
                new Friend(zoe, 1, 1, true));
        session.getFriendDao().insert(
                new Friend(alice, 1, 1, false));
        session.getFriendDao().insert(
                new Friend(bob, 1, 1, false));
        session.getFriendDao().insert(
                new Friend(unnamed, 1, 1, false));
        session.getUserNameDao().insert(new UserName(
                zoe, "zoe.resident", "Zoe Example",
                false));
        session.getUserNameDao().insert(new UserName(
                alice, "alice.resident", "Alice Example",
                false));
        /* Username cached, display name not yet. */
        session.getUserNameDao().insert(new UserName(
                bob, "bob.resident", null, false));
        /* unnamed: no UserName row at all. */

        userManager = (UserManager) allocate(
                UserManager.class);
        setField(userManager, "dbExecutor",
                new OpportunisticExecutor("test968-db"));
        setField(userManager, "daoSession", session);
        setField(userManager, "userID",
                UUID.randomUUID());
        namePool = new SubscriptionPool<UUID, UserName>();
        setField(userManager, "userNamesPool", namePool);
    }

    @Test public void freshFriendListIsEmptyBug()
            throws Exception {
        /* The 9.67 conviction: a fresh list, read
         * synchronously with no requestRefresh and no
         * subscription, is empty even though the
         * friend rows exist. */
        ChatterList cl = (ChatterList) allocate(
                ChatterList.class);
        FriendManager fm = new FriendManager(
                userManager, session, cl);
        assertEquals(4, session.getFriendDao()
                .loadAll().size());
        assertTrue("fresh list empty (the 9.67 bug)",
                fm.getFriendList().getChatterList()
                        .isEmpty());
    }

    @Test public void pickerLoadPopulatesFromDao() {
        List<PrivacyAlarm.Entry> friends = PrivacyAlarm
                .loadFriendEntries(userManager);
        assertEquals(4, friends.size());
        /* Online first, then A-Z, unnamed last. */
        assertEquals(zoe, friends.get(0).id);
        assertEquals("Zoe Example", friends.get(0).name);
        assertTrue(friends.get(0).online);
        assertEquals(alice, friends.get(1).id);
        assertEquals("Alice Example",
                friends.get(1).name);
        assertFalse(friends.get(1).online);
        /* Legacy username fallback, never blank. */
        assertEquals(bob, friends.get(2).id);
        assertEquals("bob.resident", friends.get(2).name);
        /* No cached name: empty marker for the caller
         * to resolve, not a UUID. */
        assertEquals(unnamed, friends.get(3).id);
        assertEquals("", friends.get(3).name);
        for (PrivacyAlarm.Entry e : friends) {
            assertFalse(e.name.equals(e.id.toString()));
        }
        /* Honest empty cases. */
        assertTrue(PrivacyAlarm.loadFriendEntries(null)
                .isEmpty());
        assertEquals("", PrivacyAlarm
                .friendDisplayName(null));
        assertEquals("", PrivacyAlarm.friendDisplayName(
                new UserName(unnamed, " ", null, false)));
    }

    @Test public void pickerDialogListsAndAdds()
            throws Exception {
        org.robolectric.android.controller
                .ActivityController<FragmentActivity>
                controller = Robolectric
                .buildActivity(FragmentActivity.class);
        FragmentActivity activity = controller.get();
        activity.setTheme(
                R.style.Theme_Lumiya_Grey_NoActionBar);
        /* BUILD 9.76: signed in as the picker's
         * account, so adds land in its list. */
        activity.getIntent().putExtra(
                "activeAgentUUID",
                userManager.getUserID().toString());
        controller.create().start().resume();
        FrameLayout container = new FrameLayout(activity);
        container.setId(0x7f0f0002);
        activity.setContentView(container);
        SettingsFragment fragment = new SettingsFragment();
        Bundle args = SettingsFragment.INSTANCE
                .makeSelection(
                        R.xml.preferences_privacy);
        fragment.setArguments(args);
        activity.getSupportFragmentManager()
                .beginTransaction()
                .replace(container.getId(), fragment)
                .commitNow();
        Shadows.shadowOf(
                android.os.Looper.getMainLooper()).idle();

        List<PrivacyAlarm.Entry> friends = PrivacyAlarm
                .loadFriendEntries(userManager);
        setField(fragment, "privacyFriendPickerActive",
                Boolean.TRUE);
        Method loaded = SettingsFragment.class
                .getDeclaredMethod(
                        "showPrivacyFriendPickerLoaded",
                        UserManager.class, List.class);
        loaded.setAccessible(true);
        loaded.invoke(fragment, userManager, friends);
        Shadows.shadowOf(
                android.os.Looper.getMainLooper()).idle();

        AlertDialog dialog = ShadowAlertDialog
                .getLatestAlertDialog();
        assertNotNull(dialog);
        assertTrue(dialog.isShowing());
        assertEquals(4, dialog.getListView().getAdapter()
                .getCount());
        assertEquals("Zoe Example (online)",
                dialog.getListView().getAdapter()
                        .getItem(0).toString());
        assertEquals("Alice Example",
                dialog.getListView().getAdapter()
                        .getItem(1).toString());
        assertEquals("Loading name...",
                dialog.getListView().getAdapter()
                        .getItem(3).toString());

        /* The missing name resolves live into its row. */
        namePool.onResultData(unnamed, new UserName(
                unnamed, "carol.resident",
                "Carol Example", false));
        Shadows.shadowOf(
                android.os.Looper.getMainLooper()).idle();
        assertEquals("Carol Example",
                dialog.getListView().getAdapter()
                        .getItem(3).toString());

        /* Picking Alice adds her, persisted. */
        dialog.getListView().performItemClick(
                dialog.getListView().getChildAt(1), 1, 1);
        Shadows.shadowOf(
                android.os.Looper.getMainLooper()).idle();
        assertFalse(dialog.isShowing());
        List<PrivacyAlarm.Entry> listed = PrivacyAlarm
                .loadList(context,
                        userManager.getUserID());
        assertEquals(1, listed.size());
        assertEquals(alice, listed.get(0).id);
        assertEquals("Alice Example", listed.get(0).name);
        Field guard = SettingsFragment.class
                .getDeclaredField(
                        "privacyFriendPickerActive");
        guard.setAccessible(true);
        assertFalse("guard reset on dismiss",
                guard.getBoolean(fragment));
    }
}
