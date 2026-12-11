import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import com.lumiyaviewer.lumiya.dao.DaoMaster;
import com.lumiyaviewer.lumiya.dao.DaoSession;
import com.lumiyaviewer.lumiya.dao.UserName;
import com.lumiyaviewer.lumiya.react.Subscription;
import com.lumiyaviewer.lumiya.react.SubscriptionPool;
import com.lumiyaviewer.lumiya.react.UIThreadExecutor;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.ChatterNameRetriever;
import com.lumiyaviewer.lumiya.slproto.users.ConferenceSessions;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.chat.ConferencePicker;
import java.io.File;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import sun.misc.Unsafe;

/**
 * BUILD 9.9-diag rig proof: conference-add freeze regression.
 *
 * 9.8 built the conference title by subscribing to every
 * participant's name on every name build and discarding the
 * Subscription. SubscriptionPool delivers cached data
 * immediately, and UIThreadExecutor runs inline on the main
 * thread, so a cached participant name re-entered
 * onConferenceName synchronously and subscribed again --
 * unbounded recursion on the UI thread after join/roster.
 * These tests seed cached names (the freezing condition) and
 * prove join, repeated roster updates, invite-more and the
 * incoming-invite path all terminate with one retained name
 * request per participant.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class Build99SeamsTest {

    private final UUID agent = UUID.randomUUID();
    private final UUID alice = UUID.randomUUID();
    private final UUID bob = UUID.randomUUID();
    private final UUID carol = UUID.randomUUID();
    private final List<Subscription<?, ?>> seeds = new ArrayList<>();
    private SubscriptionPool<UUID, UserName> namePool;
    private DaoSession daoSession;

    @Before
    public void setUp() throws Exception {
        ConferenceSessions.clearAllForTest();
        seeds.clear();

        Context ctx = RuntimeEnvironment.getApplication();
        File dbFile = new File(ctx.getFilesDir(),
                "build99-" + System.nanoTime() + ".db");
        SQLiteDatabase db = SQLiteDatabase.openOrCreateDatabase(dbFile, null);
        DaoMaster.createAllTables(db, true);
        daoSession = new DaoMaster(db).newSession();
        insertName(alice, "alice.resident", "Alice");
        insertName(bob, "bob.resident", "Bob");
        insertName(carol, "carol.resident", "Carol");

        namePool = new SubscriptionPool<>();
        seedCachedName(alice);
        seedCachedName(bob);
        seedCachedName(carol);

        // A UserManager shell carrying only what the conference
        // name path touches, registered where ChatterID looks.
        Unsafe unsafe = unsafe();
        UserManager userManager =
                (UserManager) unsafe.allocateInstance(UserManager.class);
        setField(userManager, "userID", agent);
        setField(userManager, "daoSession", daoSession);
        setField(userManager, "userNamesPool", namePool);
        Field managersField = UserManager.class.getDeclaredField("userManagers");
        managersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<UUID, UserManager> managers =
                (Map<UUID, UserManager>) managersField.get(null);
        synchronized (managers) {
            managers.put(agent, userManager);
        }
    }

    private void insertName(UUID uuid, String userName, String displayName) {
        daoSession.getUserNameDao().insert(
                new UserName(uuid, userName, displayName, false));
    }

    private void seedCachedName(final UUID uuid) {
        // Retain a seed subscription so the pool keeps the
        // cached value: later subscribes deliver synchronously,
        // exactly the 9.8 freeze condition.
        seeds.add(namePool.subscribe(uuid, new Subscription.OnData<UserName>() {
            @Override
            public void onData(UserName data) {
            }
        }));
        UserName row = daoSession.getUserNameDao().load(uuid);
        namePool.onResultData(uuid, row);
    }

    private ChatterNameRetriever retriever(UUID session, AtomicInteger updates) {
        return new ChatterNameRetriever(
                ChatterID.INSTANCE.getConferenceChatterID(agent, session),
                new ChatterNameRetriever.OnChatterNameUpdated() {
                    @Override
                    public void onChatterNameUpdated(
                            ChatterNameRetriever retriever) {
                        updates.incrementAndGet();
                    }
                },
                UIThreadExecutor.INSTANCE.getInstance(), false);
    }

    @Test(timeout = 30000)
    public void joinWithCachedNamesTerminatesAndDedupes() {
        UUID temp = UUID.randomUUID();
        UUID session = UUID.randomUUID();
        ConferenceSessions.noteCreateRequested(
                agent, temp, Arrays.asList(alice, bob));
        ConferenceSessions.noteStartReply(agent, temp, session, true);

        AtomicInteger updates = new AtomicInteger();
        ChatterNameRetriever retriever = retriever(session, updates);
        // subscribe() builds the title immediately; in 9.8 this
        // recursed forever on the cached names.
        retriever.subscribe();
        assertEquals("Alice, Bob", retriever.getResolvedName());
        assertEquals(2, retriever.conferenceNameRequestCountForTest());
        assertTrue("listener updates bounded, was " + updates.get(),
                updates.get() <= 3);

        // Repeated roster/name refreshes issue no new requests.
        for (int i = 0; i < 5; i++) {
            retriever.onConferenceName();
        }
        assertEquals(2, retriever.conferenceNameRequestCountForTest());
        assertEquals("Alice, Bob", retriever.getResolvedName());

        retriever.dispose();
        assertEquals(0, retriever.conferenceNameRequestCountForTest());
    }

    @Test(timeout = 30000)
    public void inviteMoreAndIncomingInviteTerminate() {
        UUID session = UUID.randomUUID();
        ConferenceSessions.noteCreateRequested(
                agent, session, Collections.singletonList(alice));
        ConferenceSessions.noteStartReply(agent, session, session, true);
        AtomicInteger updates = new AtomicInteger();
        ChatterNameRetriever retriever = retriever(session, updates);
        retriever.subscribe();
        assertEquals(1, retriever.conferenceNameRequestCountForTest());

        // Invite-more: roster grows, listener refreshes the
        // title; only the new participant is requested.
        ConferenceSessions.noteInviteSent(
                agent, session, Arrays.asList(bob, carol));
        assertEquals("Alice, Bob, Carol", retriever.getResolvedName());
        assertEquals(3, retriever.conferenceNameRequestCountForTest());
        retriever.dispose();

        // Incoming invite: roster holds the inviter before any
        // accept; building that title must also terminate.
        UUID invited = UUID.randomUUID();
        ConferenceSessions.noteInvite(agent, invited, alice, null);
        AtomicInteger inviteUpdates = new AtomicInteger();
        ChatterNameRetriever inviteRetriever = retriever(invited, inviteUpdates);
        inviteRetriever.subscribe();
        assertEquals("Alice", inviteRetriever.getResolvedName());
        assertEquals(1, inviteRetriever.conferenceNameRequestCountForTest());
        inviteRetriever.dispose();
    }

    @Test
    public void pickerOnlineFirstThenAlphabeticalAndSearchFilters() {
        UUID dave = UUID.randomUUID();
        List<ConferencePicker.PickerRow> rows = new ArrayList<>(Arrays.asList(
                new ConferencePicker.PickerRow(
                        bob, "Bob", "Bob bob.resident", false),
                new ConferencePicker.PickerRow(
                        carol, "Carol", "Carol carol.resident", true),
                new ConferencePicker.PickerRow(
                        alice, "Alice", "Alice alice.resident", true),
                new ConferencePicker.PickerRow(
                        dave, "Dave", "Dave dave.resident", false)));
        ConferencePicker.sortPickerRows(rows);
        assertEquals(alice, rows.get(0).uuid);
        assertEquals(carol, rows.get(1).uuid);
        assertEquals(bob, rows.get(2).uuid);
        assertEquals(dave, rows.get(3).uuid);

        // Search matches display and user names, case-insensitive,
        // preserving online-first order.
        List<ConferencePicker.PickerRow> byUser =
                ConferencePicker.filterPickerRows(rows, "RESIDENT");
        assertEquals(4, byUser.size());
        assertEquals(alice, byUser.get(0).uuid);
        List<ConferencePicker.PickerRow> byName =
                ConferencePicker.filterPickerRows(rows, "car");
        assertEquals(1, byName.size());
        assertEquals(carol, byName.get(0).uuid);
        assertEquals(4, ConferencePicker.filterPickerRows(rows, "  ").size());
        assertEquals(0, ConferencePicker.filterPickerRows(rows, "zzz").size());
    }

    @Test
    public void sourcePinsFreezeFixShape() throws Exception {
        String retriever = source(
                "app/src/main/java/com/lumiyaviewer/lumiya/slproto/users/"
                        + "ChatterNameRetriever.java");
        // Request marked before subscribing, retained, disposed.
        int mark = retriever.indexOf(
                "conferenceNameRequested.add(participant)");
        int subscribe = retriever.indexOf(
                "userManager.getUserNames().subscribe(", mark);
        assertTrue(mark >= 0 && subscribe > mark);
        assertTrue(retriever.contains("conferenceNameSubscriptions.put("));
        assertTrue(retriever.contains("nameSubscription.unsubscribe()"));
        assertTrue(retriever.contains("conferenceNameUpdatePending"));

        String picker = source(
                "app/src/main/java/com/lumiyaviewer/lumiya/ui/chat/"
                        + "ConferencePicker.java");
        assertTrue(picker.contains("NAME_REQUESTED.add(uuid)"));
        assertTrue(picker.contains("friend.isOnline"));
        assertTrue(picker.contains("Search friends"));
        assertTrue(picker.contains("userName == null && NAME_REQUESTED"));
    }

    private static String source(String rel) throws Exception {
        return new String(Files.readAllBytes(Paths.get(
                System.getProperty("user.dir"), "..", rel)),
                StandardCharsets.UTF_8);
    }

    private static Unsafe unsafe() throws Exception {
        Field field = Unsafe.class.getDeclaredField("theUnsafe");
        field.setAccessible(true);
        return (Unsafe) field.get(null);
    }

    private static void setField(Object target, String name, Object value)
            throws Exception {
        Field field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        field.set(target, value);
    }
}
