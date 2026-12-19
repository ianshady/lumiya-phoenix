import com.lumiyaviewer.lumiya.ui.settings.PrivacyAlarm;
import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.UUID;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

/* BUILD 9.76: Privacy settings are per account (agent
 * UUID, same identity as 9.63 search history), legacy
 * global values are claimed once by the first account
 * to touch them, and removing a friend from the higher
 * alert list restores show-online. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class Build976SeamsTest {

    private Context ctx;
    private SharedPreferences prefs;
    private final UUID accountA = UUID.randomUUID();
    private final UUID accountB = UUID.randomUUID();
    private final UUID alice = UUID.randomUUID();
    private final UUID bob = UUID.randomUUID();

    @Before public void setUp() {
        ctx = RuntimeEnvironment.getApplication();
        prefs = PreferenceManager
                .getDefaultSharedPreferences(ctx);
        prefs.edit().clear().commit();
        PrivacyAlarm.resetStateForTest();
    }

    private static String read(String rel) throws Exception {
        return new String(Files.readAllBytes(
                new File("../" + rel).toPath()),
                StandardCharsets.UTF_8);
    }

    @Test public void listsTogglesFavoriteArePerAccount() {
        /* Account A configures everything. */
        assertTrue(PrivacyAlarm.addToList(ctx, accountA,
                alice, "Alice"));
        assertTrue(PrivacyAlarm.addToHigherList(ctx,
                accountA, bob, "Bob"));
        PrivacyAlarm.setToggle(ctx, accountA,
                PrivacyAlarm.KEY_ENABLED, false);
        PrivacyAlarm.setToggle(ctx, accountA,
                PrivacyAlarm.KEY_SOUND, false);
        PrivacyAlarm.setToggle(ctx, accountA,
                PrivacyAlarm.KEY_HIGHER_ENABLED, false);
        UUID favA = UUID.randomUUID();
        PrivacyAlarm.saveFavorite(ctx, accountA, favA,
                "A Safe Place");

        /* Account B sees none of it: empty lists,
         * default-on toggles, no favorite. */
        assertTrue(PrivacyAlarm.loadList(ctx, accountB)
                .isEmpty());
        assertTrue(PrivacyAlarm.loadHigherList(ctx,
                accountB).isEmpty());
        assertTrue(PrivacyAlarm.isEnabled(ctx, accountB));
        assertTrue(PrivacyAlarm.isSoundEnabled(ctx,
                accountB));
        assertTrue(PrivacyAlarm.isHigherEnabled(ctx,
                accountB));
        assertNull(PrivacyAlarm.loadFavorite(ctx,
                accountB));
        assertFalse(PrivacyAlarm.isHigherListed(ctx,
                accountB, bob));

        /* B configures its own; A is unchanged. */
        assertTrue(PrivacyAlarm.addToList(ctx, accountB,
                bob, "Bob"));
        assertTrue(PrivacyAlarm.addToHigherList(ctx,
                accountB, alice, "Alice"));
        UUID favB = UUID.randomUUID();
        PrivacyAlarm.saveFavorite(ctx, accountB, favB,
                "B Safe Place");
        assertEquals(1, PrivacyAlarm.loadList(ctx,
                accountA).size());
        assertEquals(alice, PrivacyAlarm.loadList(ctx,
                accountA).get(0).id);
        assertEquals(bob, PrivacyAlarm.loadHigherList(
                ctx, accountA).get(0).id);
        assertFalse(PrivacyAlarm.isEnabled(ctx,
                accountA));
        assertFalse(PrivacyAlarm.isHigherEnabled(ctx,
                accountA));
        assertEquals(favA, PrivacyAlarm.loadFavorite(ctx,
                accountA).id);
        assertEquals(favB, PrivacyAlarm.loadFavorite(ctx,
                accountB).id);
        assertTrue(PrivacyAlarm.isHigherListed(ctx,
                accountB, alice));

        /* Removal on B does not touch A. */
        assertTrue(PrivacyAlarm.removeFromHigherList(ctx,
                accountB, alice));
        assertEquals(1, PrivacyAlarm.loadHigherList(ctx,
                accountA).size());
        PrivacyAlarm.clearFavorite(ctx, accountB);
        assertNull(PrivacyAlarm.loadFavorite(ctx,
                accountB));
        assertNotNull(PrivacyAlarm.loadFavorite(ctx,
                accountA));

        /* No global keys were written. */
        for (String key : new String[] {
                PrivacyAlarm.KEY_ENABLED,
                PrivacyAlarm.KEY_SOUND,
                PrivacyAlarm.KEY_LIST,
                PrivacyAlarm.KEY_HIGHER_ENABLED,
                PrivacyAlarm.KEY_HIGHER_LIST,
                PrivacyAlarm.KEY_HIGHER_FAVORITE_UUID,
                PrivacyAlarm.KEY_HIGHER_FAVORITE_NAME}) {
            assertFalse("global key written: " + key,
                    prefs.contains(key));
        }
        /* Signed-out (null / zero account) stores and
         * reads nothing. */
        assertFalse(PrivacyAlarm.addToList(ctx, null,
                alice, "Alice"));
        assertTrue(PrivacyAlarm.loadList(ctx, null)
                .isEmpty());
        assertFalse(PrivacyAlarm.isEnabled(ctx, null));
        assertFalse(PrivacyAlarm.isHigherEnabled(ctx,
                new UUID(0, 0)));
    }

    @Test public void legacyClaimedOnceNotDuplicated() {
        UUID fav = UUID.randomUUID();
        /* 9.75 global state. */
        prefs.edit()
                .putBoolean(PrivacyAlarm.KEY_ENABLED,
                        false)
                .putBoolean(PrivacyAlarm.KEY_SOUND,
                        false)
                .putString(PrivacyAlarm.KEY_LIST,
                        alice + "\tAlice")
                .putBoolean(
                        PrivacyAlarm.KEY_HIGHER_ENABLED,
                        false)
                .putString(PrivacyAlarm.KEY_HIGHER_LIST,
                        bob + "\tBob")
                .putString(
                        PrivacyAlarm
                                .KEY_HIGHER_FAVORITE_UUID,
                        fav.toString())
                .putString(
                        PrivacyAlarm
                                .KEY_HIGHER_FAVORITE_NAME,
                        "Old Safe Place")
                .commit();

        /* First account to touch Privacy claims it. */
        assertEquals(1, PrivacyAlarm.loadList(ctx,
                accountA).size());
        assertEquals(alice, PrivacyAlarm.loadList(ctx,
                accountA).get(0).id);
        assertEquals(bob, PrivacyAlarm.loadHigherList(
                ctx, accountA).get(0).id);
        assertFalse(PrivacyAlarm.isEnabled(ctx,
                accountA));
        assertFalse(PrivacyAlarm.isSoundEnabled(ctx,
                accountA));
        assertFalse(PrivacyAlarm.isHigherEnabled(ctx,
                accountA));
        assertEquals(fav, PrivacyAlarm.loadFavorite(ctx,
                accountA).id);
        assertEquals("Old Safe Place",
                PrivacyAlarm.loadFavorite(ctx,
                        accountA).name);

        /* Legacy keys are gone (claimed, not copied). */
        for (String key : new String[] {
                PrivacyAlarm.KEY_ENABLED,
                PrivacyAlarm.KEY_SOUND,
                PrivacyAlarm.KEY_LIST,
                PrivacyAlarm.KEY_HIGHER_ENABLED,
                PrivacyAlarm.KEY_HIGHER_LIST,
                PrivacyAlarm.KEY_HIGHER_FAVORITE_UUID,
                PrivacyAlarm.KEY_HIGHER_FAVORITE_NAME}) {
            assertFalse("legacy key left: " + key,
                    prefs.contains(key));
        }

        /* Second account does NOT inherit the legacy
         * lists/toggles/favorite. */
        assertTrue(PrivacyAlarm.loadList(ctx, accountB)
                .isEmpty());
        assertTrue(PrivacyAlarm.loadHigherList(ctx,
                accountB).isEmpty());
        assertTrue(PrivacyAlarm.isEnabled(ctx, accountB));
        assertTrue(PrivacyAlarm.isHigherEnabled(ctx,
                accountB));
        assertNull(PrivacyAlarm.loadFavorite(ctx,
                accountB));

        /* Idempotent: re-touching changes nothing, and
         * a fresh legacy write is not re-claimed over
         * an account that already has scoped values
         * (scoped wins). */
        assertEquals(1, PrivacyAlarm.loadList(ctx,
                accountA).size());
        prefs.edit().putString(PrivacyAlarm.KEY_LIST,
                bob + "\tBob").commit();
        assertEquals(alice, PrivacyAlarm.loadList(ctx,
                accountA).get(0).id);
        assertFalse(prefs.contains(
                PrivacyAlarm.KEY_LIST));
    }

    @Test public void removalRestoresOnlineMask() {
        /* online=1, map=2, edit=4. Restoring online
         * sets bit 1 only: map stays as it is (the
         * Firestorm coupling is map=>online and
         * revoking online=>revoking map; granting
         * online does not grant map), edit-mine and
         * unknown bits are preserved. */
        assertEquals(1, PrivacyAlarm.restoreOnlineMask(0));
        assertEquals(1 | 4, PrivacyAlarm
                .restoreOnlineMask(4));
        assertEquals(1 | 4 | 8, PrivacyAlarm
                .restoreOnlineMask(4 | 8));
        assertEquals(1 | 2 | 4, PrivacyAlarm
                .restoreOnlineMask(2 | 4));
        /* Round trip with the 9.73 hide mask. */
        assertEquals(1 | 4, PrivacyAlarm
                .restoreOnlineMask(
                        PrivacyAlarm.hideOnlineMask(7)));

        /* Send decision: only when a friend row exists
         * (non-null current mask) and online is off. */
        assertEquals(-1, PrivacyAlarm
                .restoreOnlineMaskIfNeeded(null));
        assertEquals(-1, PrivacyAlarm
                .restoreOnlineMaskIfNeeded(
                        Integer.valueOf(1)));
        assertEquals(-1, PrivacyAlarm
                .restoreOnlineMaskIfNeeded(
                        Integer.valueOf(1 | 2 | 4)));
        assertEquals(1 | 4, PrivacyAlarm
                .restoreOnlineMaskIfNeeded(
                        Integer.valueOf(4)));
        assertEquals(1, PrivacyAlarm
                .restoreOnlineMaskIfNeeded(
                        Integer.valueOf(0)));
    }

    @Test public void wiringSourcePins() throws Exception {
        String alarm = read("app/src/main/java/com/"
                + "lumiyaviewer/lumiya/ui/settings/"
                + "PrivacyAlarm.java");
        /* Scoped storage + claim-once migration. */
        assertTrue(alarm.contains("scopedKey"));
        assertTrue(alarm.contains("migrateLegacy"));
        /* Removal + toggle-off restore paths exist and
         * send through GrantFriendRights. */
        assertTrue(alarm.contains(
                "removeFromHigherListAndRestore"));
        assertTrue(alarm.contains(
                "restoreAllHigherOnline"));
        assertTrue(alarm.contains("GrantFriendRights"));
        /* The old "removal does not restore" behaviour
         * is gone. */
        assertFalse(alarm.contains(
                "does NOT restore"));

        String settings = read("app/src/main/java/com/"
                + "lumiyaviewer/lumiya/ui/settings/"
                + "SettingsFragment.java");
        /* Toggles are non-persistent checkboxes writing
         * the scoped keys, not the global XML keys. */
        assertTrue(settings.contains("setPersistent(false)"));
        assertTrue(settings.contains("privacyAccountId"));
        assertTrue(settings.contains(
                "removeFromHigherListAndRestore"));
        assertTrue(settings.contains(
                "restoreAllHigherOnline"));
        assertFalse(settings.contains(
                "show-online \"\n"
                        + "                                                + \"stays off"));

        String circuit = read("app/src/main/java/com/"
                + "lumiyaviewer/lumiya/slproto/"
                + "SLAgentCircuit.java");
        /* Offline reply is scoped to this circuit's
         * account. */
        assertTrue(circuit.contains(
                "tryAcquireOfflineReply(\n"
                        + "                                        this.agentUUID,"));
    }
}
