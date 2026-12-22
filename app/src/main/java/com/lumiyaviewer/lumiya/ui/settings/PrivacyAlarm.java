package com.lumiyaviewer.lumiya.ui.settings;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.os.Handler;
import android.os.Looper;
import android.database.Cursor;
import android.preference.PreferenceManager;
import com.lumiyaviewer.lumiya.LumiyaApp;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.dao.Friend;
import com.lumiyaviewer.lumiya.orm.InventoryDB;
import com.lumiyaviewer.lumiya.dao.UserName;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.messages.DirPeopleReply;
import com.lumiyaviewer.lumiya.slproto.inventory.SLInventory;
import com.lumiyaviewer.lumiya.slproto.inventory.SLInventoryEntry;
import com.lumiyaviewer.lumiya.slproto.modules.SLModules;
import com.lumiyaviewer.lumiya.slproto.users.manager.FriendManager;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.common.ActivityUtils;
import com.lumiyaviewer.lumiya.ui.common.TeleportProgressDialog;
import com.lumiyaviewer.lumiya.ui.login.LogoutDialog;
import com.lumiyaviewer.lumiya.utils.UUIDPool;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/* BUILD 9.76: every Privacy setting below is stored
 * per account, keyed by the signed-in agent UUID (the
 * same identity 9.63 search history uses): the stored
 * key is "<base>_<agentUUID>". Before 9.76 the base
 * keys were global in the default preferences, so the
 * lists/toggles/favorite carried over to every other
 * account signed in on the device. Legacy global
 * values are claimed once -- copied to the first
 * account that touches Privacy (sign-in enforcement,
 * alarm/IM runtime, or opening the settings page) and
 * then deleted -- never duplicated into every account.
 * A null/zero account (signed out) reads and stores
 * nothing.
 *
 * BUILD 9.67: Privacy proximity alarm.
 *
 * The user keeps a list of avatars (Settings -> Privacy,
 * added from friends or by people search, persisted in
 * preferences). CoarseLocationUpdate carries every agent
 * in the current region, so SLMinimap hands the seen
 * agent UUIDs here on each update. A listed avatar who
 * was not in the previous update has arrived: the alarm
 * sounds (looping, alarm stream, capped) and a popup
 * names them with TP home / Stop alarm / Sign out.
 *
 * No repeat spam: an avatar alarms once per arrival
 * episode. They re-arm only after leaving the region,
 * and a per-avatar cooldown also covers leave/re-enter
 * flapping. Stop silences the current alarm without
 * removing anyone from the list. */
public final class PrivacyAlarm {

    public static final String KEY_ENABLED =
            "privacy_alarm_enabled";
    public static final String KEY_SOUND =
            "privacy_alarm_sound";
    public static final String KEY_LIST =
            "privacy_alarm_list";
    /* BUILD 9.73: Privacy higher alert. A second,
     * stronger list: a listed friend has show-online
     * (and, by Firestorm coupling, find-on-map) turned
     * off, their IMs get the standard offline reply,
     * and if they arrive in the same sim/region the
     * avatar auto-teleports to the selected favorite
     * landmark. */
    public static final String KEY_HIGHER_ENABLED =
            "privacy_higher_enabled";
    public static final String KEY_HIGHER_LIST =
            "privacy_higher_list";
    public static final String KEY_HIGHER_FAVORITE_UUID =
            "privacy_higher_favorite_uuid";
    public static final String KEY_HIGHER_FAVORITE_NAME =
            "privacy_higher_favorite_name";
    /* BUILD 9.96: per-account pre-enforcement rights
     * bits (online|map) per higher-listed friend, lines
     * "uuid\tbits". Restore puts back exactly those
     * bits -- previously restore always granted
     * show-online (even when it was off before listing,
     * and never removed) and never restored map. */
    public static final String KEY_HIGHER_PRE_RIGHTS =
            "privacy_higher_pre_rights";
    /* Firestorm not_online_msg, verbatim. */
    public static final String OFFLINE_REPLY_TEXT =
            "User not online - message will be stored "
            + "and delivered later.";
    /* Reply to every IM, coalescing only sub-second
     * bursts so a spammer cannot make the viewer flood
     * IMs back (dialog 20 never re-triggers). */
    static final long OFFLINE_REPLY_MIN_INTERVAL_MS =
            1000L;
    static final long COOLDOWN_MS = 60000L;
    static final long MAX_SOUND_MS = 120000L;

    public static final class Entry {
        public final UUID id;
        public final String name;
        /* BUILD 9.68: friend-picker only; the persisted
         * alarm list does not carry presence. */
        public final boolean online;
        public Entry(UUID id, String name) {
            this(id, name, false);
        }
        public Entry(UUID id, String name,
                boolean online) {
            this.id = id;
            this.name = name;
            this.online = online;
        }
    }

    public interface PeopleSearchCallback {
        void onResults(List<Entry> results);
    }

    private PrivacyAlarm() {
    }

    /* ---------- per-account storage (BUILD 9.76) -- */

    private static final String[] ALL_KEYS = {
            KEY_ENABLED, KEY_SOUND, KEY_LIST,
            KEY_HIGHER_ENABLED, KEY_HIGHER_LIST,
            KEY_HIGHER_FAVORITE_UUID,
            KEY_HIGHER_FAVORITE_NAME};
    private static final String[] TOGGLE_KEYS = {
            KEY_ENABLED, KEY_SOUND, KEY_HIGHER_ENABLED};
    private static final Object MIGRATION_LOCK =
            new Object();

    public static boolean isValidAccount(UUID account) {
        return account != null
                && !UUIDPool.ZeroUUID.equals(account);
    }

    /* Stored key for one account, or null when signed
     * out (null/zero account stores nothing). */
    public static String scopedKey(String baseKey,
            UUID account) {
        return isValidAccount(account)
                ? baseKey + "_" + account.toString()
                : null;
    }

    /* Claim the pre-9.76 global values for this
     * account, once: copy each legacy key that exists
     * to the account's scoped key (an existing scoped
     * value wins), delete every legacy key, and commit
     * atomically so no second account can inherit the
     * same lists. Returns true if legacy keys were
     * claimed. Safe to call on every access. */
    public static boolean migrateLegacy(Context context,
            UUID account) {
        if (context == null || !isValidAccount(account)) {
            return false;
        }
        synchronized (MIGRATION_LOCK) {
            SharedPreferences prefs = PreferenceManager
                    .getDefaultSharedPreferences(context);
            boolean anyLegacy = false;
            for (String key : ALL_KEYS) {
                if (prefs.contains(key)) {
                    anyLegacy = true;
                    break;
                }
            }
            if (!anyLegacy) {
                return false;
            }
            SharedPreferences.Editor editor =
                    prefs.edit();
            for (String key : TOGGLE_KEYS) {
                String scoped = scopedKey(key, account);
                if (prefs.contains(key)
                        && !prefs.contains(scoped)) {
                    editor.putBoolean(scoped, prefs
                            .getBoolean(key, true));
                }
            }
            for (String key : ALL_KEYS) {
                String scoped = scopedKey(key, account);
                boolean isToggle = KEY_ENABLED.equals(key)
                        || KEY_SOUND.equals(key)
                        || KEY_HIGHER_ENABLED.equals(key);
                if (!isToggle && prefs.contains(key)
                        && !prefs.contains(scoped)) {
                    editor.putString(scoped,
                            prefs.getString(key, ""));
                }
                editor.remove(key);
            }
            return editor.commit();
        }
    }

    /* ---------- persisted list ---------- */

    public static List<Entry> loadList(Context context,
            UUID account) {
        return loadList(context, account, KEY_LIST);
    }

    public static List<Entry> loadHigherList(
            Context context, UUID account) {
        return loadList(context, account,
                KEY_HIGHER_LIST);
    }

    static List<Entry> loadList(Context context,
            UUID account, String baseKey) {
        List<Entry> out = new ArrayList<Entry>();
        String key = scopedKey(baseKey, account);
        if (context == null || key == null) {
            return out;
        }
        migrateLegacy(context, account);
        String raw = PreferenceManager
                .getDefaultSharedPreferences(context)
                .getString(key, "");
        if (raw == null) {
            return out;
        }
        for (String line : raw.split("\n")) {
            int tab = line.indexOf('\t');
            if (tab <= 0) {
                continue;
            }
            try {
                out.add(new Entry(
                        UUID.fromString(
                                line.substring(0, tab)),
                        line.substring(tab + 1)));
            } catch (IllegalArgumentException ignored) {
            }
        }
        return out;
    }

    private static void saveList(Context context,
            UUID account, String baseKey,
            List<Entry> entries) {
        String key = scopedKey(baseKey, account);
        if (context == null || key == null) {
            return;
        }
        migrateLegacy(context, account);
        StringBuilder sb = new StringBuilder();
        for (Entry e : entries) {
            if (sb.length() > 0) {
                sb.append('\n');
            }
            sb.append(e.id.toString()).append('\t')
                    .append(e.name.replace('\n', ' ')
                            .replace('\t', ' '));
        }
        PreferenceManager
                .getDefaultSharedPreferences(context)
                .edit().putString(key, sb.toString())
                .apply();
    }

    /** Returns true if added (false if already listed
     * or signed out). */
    public static boolean addToList(Context context,
            UUID account, UUID id, String name) {
        return addToList(context, account, KEY_LIST,
                id, name);
    }

    public static boolean addToHigherList(Context context,
            UUID account, UUID id, String name) {
        return addToList(context, account,
                KEY_HIGHER_LIST, id, name);
    }

    private static boolean addToList(Context context,
            UUID account, String key, UUID id,
            String name) {
        if (context == null || id == null
                || !isValidAccount(account)) {
            return false;
        }
        List<Entry> entries = loadList(context, account,
                key);
        for (Entry e : entries) {
            if (e.id.equals(id)) {
                return false;
            }
        }
        entries.add(new Entry(id,
                name == null || name.trim().isEmpty()
                        ? id.toString() : name.trim()));
        saveList(context, account, key, entries);
        return true;
    }

    public static boolean removeFromList(Context context,
            UUID account, UUID id) {
        return removeFromList(context, account, KEY_LIST,
                id);
    }

    public static boolean removeFromHigherList(
            Context context, UUID account, UUID id) {
        boolean removed = removeFromList(context,
                account, KEY_HIGHER_LIST, id);
        if (removed) {
            synchronized (LOCK) {
                higherState.present.remove(id);
                higherState.lastAlarmedAt.remove(id);
                lastOfflineReplyAt.remove(id);
            }
        }
        return removed;
    }

    private static boolean removeFromList(Context context,
            UUID account, String key, UUID id) {
        if (context == null || id == null
                || !isValidAccount(account)) {
            return false;
        }
        List<Entry> entries = loadList(context, account,
                key);
        boolean removed = false;
        for (int i = entries.size() - 1; i >= 0; i--) {
            if (entries.get(i).id.equals(id)) {
                entries.remove(i);
                removed = true;
            }
        }
        if (removed) {
            saveList(context, account, key, entries);
            if (KEY_LIST.equals(key)) {
                synchronized (LOCK) {
                    alarmState.present.remove(id);
                    alarmState.lastAlarmedAt.remove(id);
                }
            }
        }
        return removed;
    }

    /* One account's toggle (default on, as before);
     * signed out reads false so nothing fires. */
    public static boolean isToggle(Context context,
            UUID account, String baseKey) {
        String key = scopedKey(baseKey, account);
        if (context == null || key == null) {
            return false;
        }
        migrateLegacy(context, account);
        return PreferenceManager
                .getDefaultSharedPreferences(context)
                .getBoolean(key, true);
    }

    public static void setToggle(Context context,
            UUID account, String baseKey,
            boolean value) {
        String key = scopedKey(baseKey, account);
        if (context == null || key == null) {
            return;
        }
        boolean known = false;
        for (String toggle : TOGGLE_KEYS) {
            if (toggle.equals(baseKey)) {
                known = true;
                break;
            }
        }
        if (!known) {
            return;
        }
        migrateLegacy(context, account);
        PreferenceManager
                .getDefaultSharedPreferences(context)
                .edit().putBoolean(key, value).apply();
    }

    public static boolean isEnabled(Context context,
            UUID account) {
        return isToggle(context, account, KEY_ENABLED);
    }

    public static boolean isHigherEnabled(
            Context context, UUID account) {
        return isToggle(context, account,
                KEY_HIGHER_ENABLED);
    }

    public static boolean isHigherListed(Context context,
            UUID account, UUID id) {
        if (context == null || id == null
                || !isHigherEnabled(context, account)) {
            return false;
        }
        for (Entry e : loadHigherList(context,
                account)) {
            if (e.id.equals(id)) {
                return true;
            }
        }
        return false;
    }

    public static boolean isSoundEnabled(Context context,
            UUID account) {
        return isToggle(context, account, KEY_SOUND);
    }

    /* ---------- friend picker load (BUILD 9.68) ---------- */

    /* Display name for a cached UserName row, or "" if
     * nothing usable is cached yet. Display name first
     * (as the friends list shows), legacy username as
     * the fallback so a row is never blank when either
     * is known. */
    public static String friendDisplayName(
            UserName userName) {
        if (userName == null) {
            return "";
        }
        String display = userName.getDisplayName();
        if (display != null
                && !display.trim().isEmpty()) {
            return display.trim();
        }
        String legacy = userName.getUserName();
        if (legacy != null
                && !legacy.trim().isEmpty()) {
            return legacy.trim();
        }
        return "";
    }

    /* BUILD 9.68: the friends for the picker, read from
     * the tables login already filled -- FriendDao holds
     * every friend UUID (online and offline, written by
     * updateFriendList) and UserNameDao the cached
     * names. The 9.67 picker instead read a brand-new
     * FriendDisplayDataList synchronously; that list
     * starts empty and only populates after
     * requestRefresh plus per-friend name subscriptions,
     * which the picker never started, so it always
     * reported "not loaded yet".
     *
     * Call off the UI thread (database reads). Entries
     * with an empty name have no cached name yet; the
     * caller subscribes to UserManager.getUserNames()
     * for those, which triggers resolution, and fills
     * the row in when the name arrives. Sorted online
     * first, then A-Z; unnamed last. */
    public static List<Entry> loadFriendEntries(
            UserManager userManager) {
        List<Entry> out = new ArrayList<Entry>();
        if (userManager == null
                || userManager.getDaoSession() == null) {
            return out;
        }
        List<Friend> friends = userManager
                .getDaoSession().getFriendDao().loadAll();
        if (friends == null) {
            return out;
        }
        Set<UUID> seen = new HashSet<UUID>();
        for (Friend friend : friends) {
            if (friend == null
                    || friend.getUuid() == null
                    || !seen.add(friend.getUuid())) {
                continue;
            }
            UserName cached = userManager.getDaoSession()
                    .getUserNameDao()
                    .load(friend.getUuid());
            out.add(new Entry(friend.getUuid(),
                    friendDisplayName(cached),
                    friend.isOnline));
        }
        Collections.sort(out, new Comparator<Entry>() {
            @Override public int compare(Entry a,
                    Entry b) {
                if (a.online != b.online) {
                    return a.online ? -1 : 1;
                }
                boolean aNamed = !a.name.isEmpty();
                boolean bNamed = !b.name.isEmpty();
                if (aNamed != bNamed) {
                    return aNamed ? -1 : 1;
                }
                return a.name.compareToIgnoreCase(b.name);
            }
        });
        return out;
    }

    /* ---------- episode detection ---------- */

    private static final Object LOCK = new Object();

    /* Per-list arrival-episode state (alarm and higher
     * alert track presence independently, so being on
     * both lists cannot consume the other's episode). */
    static final class EpisodeState {
        final Set<UUID> present = new HashSet<UUID>();
        final Map<UUID, Long> lastAlarmedAt =
                new HashMap<UUID, Long>();
    }

    private static final EpisodeState alarmState =
            new EpisodeState();
    private static final EpisodeState higherState =
            new EpisodeState();
    private static final Map<UUID, Long>
            lastOfflineReplyAt = new HashMap<UUID, Long>();
    /* BUILD 9.76: episode/reply state belongs to one
     * account; a switch resets it so the previous
     * account's presence cannot consume or trigger
     * the next account's episodes. */
    private static UUID stateAccount;

    private static void ensureStateAccount(UUID account) {
        synchronized (LOCK) {
            if (account == null
                    ? stateAccount != null
                    : !account.equals(stateAccount)) {
                alarmState.present.clear();
                alarmState.lastAlarmedAt.clear();
                higherState.present.clear();
                higherState.lastAlarmedAt.clear();
                lastOfflineReplyAt.clear();
                stateAccount = account;
            }
        }
    }

    /* Pure episode logic, seam-tested: given the listed
     * entries and the agents now in the region, returns
     * the entries that newly arrived and may alarm.
     * Updates present/cooldown state. */
    static List<Entry> arrivals(List<Entry> entries,
            Set<UUID> regionAgents, long nowMs) {
        return arrivals(alarmState, entries, regionAgents,
                nowMs);
    }

    public static List<Entry> higherArrivals(List<Entry> entries,
            Set<UUID> regionAgents, long nowMs) {
        return arrivals(higherState, entries, regionAgents,
                nowMs);
    }

    private static List<Entry> arrivals(EpisodeState state,
            List<Entry> entries, Set<UUID> regionAgents,
            long nowMs) {
        List<Entry> out = new ArrayList<Entry>();
        synchronized (LOCK) {
            Set<UUID> listed = new HashSet<UUID>();
            for (Entry e : entries) {
                listed.add(e.id);
                if (regionAgents.contains(e.id)) {
                    if (!state.present.contains(e.id)) {
                        Long last = state.lastAlarmedAt
                                .get(e.id);
                        if (last == null
                                || nowMs - last
                                        >= COOLDOWN_MS) {
                            out.add(e);
                            state.lastAlarmedAt.put(e.id,
                                    nowMs);
                        }
                    }
                }
            }
            /* Re-arm only after leaving the region. */
            state.present.retainAll(regionAgents);
            state.present.retainAll(listed);
            for (Entry e : entries) {
                if (regionAgents.contains(e.id)) {
                    state.present.add(e.id);
                }
            }
        }
        return out;
    }

    public static void resetStateForTest() {
        synchronized (LOCK) {
            alarmState.present.clear();
            alarmState.lastAlarmedAt.clear();
            higherState.present.clear();
            higherState.lastAlarmedAt.clear();
            lastOfflineReplyAt.clear();
            stateAccount = null;
        }
    }

    /** Called by SLMinimap on every CoarseLocationUpdate
     * with the other agents in the current region. */
    public static void onRegionAgents(
            Set<UUID> regionAgents) {
        onRegionAgents(regionAgents, null);
    }

    public static void onRegionAgents(
            Set<UUID> regionAgents,
            SLAgentCircuit circuit) {
        Context context = LumiyaApp.getContext();
        /* BUILD 9.76: only the signed-in account's own
         * lists/toggles/favorite apply. */
        UUID account = circuit == null ? null
                : circuit.getAgentUUID();
        if (context == null || regionAgents == null
                || !isValidAccount(account)) {
            return;
        }
        ensureStateAccount(account);
        long now = System.currentTimeMillis();
        List<String> alarmNames = new ArrayList<String>();
        /* BUILD 9.73 higher alert first: an arrival with a
         * selected favorite auto-teleports (and does not
         * also raise the alarm popup for that avatar);
         * without a favorite it falls back to the alarm. */
        Set<UUID> teleportedFor = new HashSet<UUID>();
        if (isHigherEnabled(context, account)) {
            List<Entry> higher = loadHigherList(context,
                    account);
            if (!higher.isEmpty()) {
                List<Entry> arrived = higherArrivals(
                        higher, regionAgents, now);
                Entry favorite = loadFavorite(context,
                        account);
                for (Entry e : arrived) {
                    if (favorite != null
                            && circuit != null
                            && autoTeleport(circuit,
                                    favorite)) {
                        teleportedFor.add(e.id);
                        Debug.Log("Privacy higher alert: "
                                + e.name
                                + " in this sim/region; "
                                + "teleporting to favorite "
                                + favorite.name);
                    } else if (!alarmNames
                            .contains(e.name)) {
                        alarmNames.add(e.name);
                    }
                }
            }
        } else {
            synchronized (LOCK) {
                higherState.present.clear();
            }
        }
        if (!isEnabled(context, account)) {
            /* Enabling while they are already here should
             * alarm on the next update, so do not mark
             * anyone present while disabled. */
            synchronized (LOCK) {
                alarmState.present.clear();
            }
        } else {
            List<Entry> entries = loadList(context,
                    account);
            if (!entries.isEmpty()) {
                List<Entry> arrived = arrivals(entries,
                        regionAgents, now);
                for (Entry e : arrived) {
                    if (!teleportedFor.contains(e.id)
                            && !alarmNames
                                    .contains(e.name)) {
                        alarmNames.add(e.name);
                    }
                }
            }
        }
        if (!alarmNames.isEmpty()) {
            raiseAlarm(alarmNames, account);
        }
    }

    /* Auto-teleport to the selected favorite landmark.
     * RLV landmark restriction is honoured inside
     * TeleportToLandmarkAsset; the progress dialog is
     * shown when a foreground activity exists. */
    private static boolean autoTeleport(
            final SLAgentCircuit circuit,
            final Entry favorite) {
        try {
            SLModules modules = circuit.getModules();
            if (modules != null && !modules
                    .getRlvController()
                    .canTeleportToLandmark()) {
                return false;
            }
            circuit.TeleportToLandmarkAsset(favorite.id);
            final Activity activity = foreground == null
                    ? null : foreground.get();
            if (activity != null
                    && !activity.isFinishing()) {
                final UserManager userManager =
                        ActivityUtils.getUserManager(
                                activity.getIntent());
                if (userManager != null) {
                    handler.post(new Runnable() {
                        @Override public void run() {
                            try {
                                new TeleportProgressDialog(
                                        activity,
                                        userManager,
                                        R.string
                                        .teleporting_progress_message)
                                        .show();
                            } catch (Exception ignored) {
                            }
                        }
                    });
                }
            }
            return true;
        } catch (Exception ignored) {
            return false;
        }
    }

    /* ---------- higher alert: favorite landmark ------ */

    /** Selected favorite (landmark asset UUID + name),
     * or null when none is selected. */
    public static Entry loadFavorite(Context context,
            UUID account) {
        String uuidKey = scopedKey(
                KEY_HIGHER_FAVORITE_UUID, account);
        if (context == null || uuidKey == null) {
            return null;
        }
        migrateLegacy(context, account);
        SharedPreferences prefs = PreferenceManager
                .getDefaultSharedPreferences(context);
        String raw = prefs.getString(uuidKey, "");
        if (raw == null || raw.isEmpty()) {
            return null;
        }
        try {
            UUID id = UUID.fromString(raw);
            if (UUIDPool.ZeroUUID.equals(id)) {
                return null;
            }
            String name = prefs.getString(scopedKey(
                    KEY_HIGHER_FAVORITE_NAME, account),
                    "");
            return new Entry(id, name == null
                    || name.trim().isEmpty()
                    ? "Favorite landmark" : name.trim());
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    public static void saveFavorite(Context context,
            UUID account, UUID landmarkAssetId,
            String name) {
        if (context == null || landmarkAssetId == null
                || !isValidAccount(account)) {
            return;
        }
        migrateLegacy(context, account);
        PreferenceManager
                .getDefaultSharedPreferences(context)
                .edit()
                .putString(scopedKey(
                                KEY_HIGHER_FAVORITE_UUID,
                                account),
                        landmarkAssetId.toString())
                .putString(scopedKey(
                                KEY_HIGHER_FAVORITE_NAME,
                                account),
                        name == null ? "" : name.trim())
                .apply();
    }

    public static void clearFavorite(Context context,
            UUID account) {
        if (context == null
                || !isValidAccount(account)) {
            return;
        }
        migrateLegacy(context, account);
        PreferenceManager
                .getDefaultSharedPreferences(context)
                .edit()
                .remove(scopedKey(
                        KEY_HIGHER_FAVORITE_UUID,
                        account))
                .remove(scopedKey(
                        KEY_HIGHER_FAVORITE_NAME,
                        account))
                .apply();
    }

    public static boolean isLandmarkEntry(int invType,
            UUID assetId) {
        return invType == SLInventoryEntry.IT_LANDMARK
                && assetId != null
                && !UUIDPool.ZeroUUID.equals(assetId);
    }

    /* Favorite landmarks from the inventory Favorites
     * folder (FT_FAVORITE), links resolved to the real
     * landmark item; Entry.id is the landmark ASSET
     * uuid TeleportToLandmarkAsset expects (same id the
     * inventory Teleport action passes). Call off the
     * UI thread. Requests a folder refresh so a retry
     * can pick up a not-yet-fetched Favorites folder. */
    public static List<Entry> loadFavoriteLandmarks(
            UserManager userManager) {
        List<Entry> out = new ArrayList<Entry>();
        if (userManager == null) {
            return out;
        }
        SLAgentCircuit circuit = userManager
                .getActiveAgentCircuit();
        if (circuit == null || circuit.getModules() == null) {
            return out;
        }
        SLInventory inventory = circuit.getModules()
                .getInventory();
        if (inventory == null) {
            return out;
        }
        InventoryDB db;
        try {
            db = inventory.getDatabase();
        } catch (Exception ignored) {
            return out;
        }
        if (db == null) {
            return out;
        }
        SLInventoryEntry root = inventory.rootFolder;
        if (root == null && userManager
                .getInventoryManager() != null
                && userManager.getInventoryManager()
                        .getRootFolder() != null) {
            root = db.findEntry(userManager
                    .getInventoryManager().getRootFolder());
        }
        if (root == null) {
            return out;
        }
        SLInventoryEntry favorites = db.findSpecialFolder(
                root.get_id(),
                SLInventoryEntry.FT_FAVORITE);
        if (favorites == null) {
            return out;
        }
        if (userManager.getInventoryManager() != null
                && favorites.uuid != null) {
            userManager.getInventoryManager()
                    .requestFolderUpdate(favorites.uuid);
        }
        Cursor cursor = SLInventoryEntry.INSTANCE.query(
                db.getDb(), "parent_id = ?",
                new String[] {String.valueOf(
                        favorites.get_id())}, null);
        if (cursor == null) {
            return out;
        }
        Set<UUID> seen = new HashSet<UUID>();
        try {
            while (cursor.moveToNext()) {
                SLInventoryEntry item =
                        new SLInventoryEntry(cursor);
                SLInventoryEntry resolved =
                        db.resolveLink(item);
                if (resolved == null) {
                    continue;
                }
                if (!isLandmarkEntry(resolved.invType,
                        resolved.assetUUID)
                        || !seen.add(resolved.assetUUID)) {
                    continue;
                }
                String name = item.name != null
                        && !item.name.trim().isEmpty()
                        ? item.name.trim()
                        : (resolved.name == null
                                ? "Landmark"
                                : resolved.name.trim());
                out.add(new Entry(resolved.assetUUID,
                        name));
            }
        } finally {
            cursor.close();
        }
        Collections.sort(out, new Comparator<Entry>() {
            @Override public int compare(Entry a,
                    Entry b) {
                return a.name.compareToIgnoreCase(b.name);
            }
        });
        return out;
    }

    /* ---------- higher alert: friend rights ---------- */

    /* Complete GrantUserRights mask with show-online
     * off; FriendManager.mergeFriendRights applies the
     * Firestorm coupling (revoking online also revokes
     * find-on-map) and preserves edit-my-objects and
     * any unknown bits. */
    public static int hideOnlineMask(int currentMask) {
        return FriendManager.mergeFriendRights(
                currentMask, Friend.GRANT_ONLINE_STATUS,
                false);
    }

    public static boolean needsHideOnline(int currentMask) {
        return (currentMask & (Friend.GRANT_ONLINE_STATUS
                | Friend.GRANT_MAP_LOCATION)) != 0;
    }

    /* Complete GrantUserRights mask with show-online
     * back on. Granting online does not grant
     * find-on-map (the Firestorm coupling runs the
     * other way: map implies online, revoking online
     * revokes map), so map stays as it is; edit-mine
     * and unknown bits are preserved. */
    public static int restoreOnlineMask(int currentMask) {
        return FriendManager.mergeFriendRights(
                currentMask, Friend.GRANT_ONLINE_STATUS,
                true);
    }

    /* Mask to send to restore show-online, or -1 when
     * nothing should be sent: not a friend (no current
     * mask) or online already granted. */
    public static int restoreOnlineMaskIfNeeded(
            Integer currentMask) {
        if (currentMask == null
                || (currentMask.intValue()
                        & Friend.GRANT_ONLINE_STATUS)
                        != 0) {
            return -1;
        }
        return restoreOnlineMask(currentMask.intValue());
    }

    /* BUILD 9.96: the online/map bits worth recording
     * before enforcement hides them. Map implies
     * online (Firestorm coupling). */
    public static int preEnforcementBits(int currentMask) {
        int bits = currentMask & (Friend.GRANT_ONLINE_STATUS
                | Friend.GRANT_MAP_LOCATION);
        if ((bits & Friend.GRANT_MAP_LOCATION) != 0) {
            bits |= Friend.GRANT_ONLINE_STATUS;
        }
        return bits;
    }

    /* BUILD 9.96: mask to send on restore, or -1 when
     * nothing should be sent: non-friend (no current
     * mask), no pre-enforcement record (legacy listing
     * enforced before 9.96 -- privacy-safe: invent
     * nothing, the user re-grants manually), or the
     * online/map bits already match the record.
     * Edit-my-objects and unknown bits are preserved. */
    public static int restoreMaskIfNeeded(
            Integer currentMask, Integer preBits) {
        if (currentMask == null || preBits == null) {
            return -1;
        }
        int current = currentMask.intValue();
        int target = (current & ~(Friend.GRANT_ONLINE_STATUS
                | Friend.GRANT_MAP_LOCATION))
                | preEnforcementBits(preBits.intValue());
        return target == current ? -1 : target;
    }

    private static final Object PRE_RIGHTS_LOCK =
            new Object();

    private static Map<UUID, Integer> loadPreRights(
            Context context, UUID account) {
        Map<UUID, Integer> out =
                new HashMap<UUID, Integer>();
        String key = scopedKey(KEY_HIGHER_PRE_RIGHTS,
                account);
        if (context == null || key == null) {
            return out;
        }
        String raw;
        try {
            raw = PreferenceManager
                    .getDefaultSharedPreferences(context)
                    .getString(key, "");
        } catch (ClassCastException e) {
            return out;
        }
        if (raw == null) {
            return out;
        }
        for (String line : raw.split("\n")) {
            int tab = line.indexOf('\t');
            if (tab <= 0) {
                continue;
            }
            try {
                out.put(UUID.fromString(
                                line.substring(0, tab)),
                        Integer.valueOf(Integer.parseInt(
                                line.substring(tab + 1))));
            } catch (RuntimeException ignored) {
            }
        }
        return out;
    }

    private static void savePreRights(Context context,
            UUID account, Map<UUID, Integer> map) {
        String key = scopedKey(KEY_HIGHER_PRE_RIGHTS,
                account);
        if (context == null || key == null) {
            return;
        }
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<UUID, Integer> e : map.entrySet()) {
            if (sb.length() > 0) {
                sb.append('\n');
            }
            sb.append(e.getKey().toString()).append('\t')
                    .append(e.getValue().intValue());
        }
        PreferenceManager
                .getDefaultSharedPreferences(context)
                .edit().putString(key, sb.toString())
                .apply();
    }

    /* Record the pre-enforcement bits once; repeated
     * enforcement never overwrites the original. */
    static void recordPreRightsIfAbsent(Context context,
            UUID account, UUID friendId, int currentMask) {
        if (context == null || friendId == null
                || !isValidAccount(account)) {
            return;
        }
        synchronized (PRE_RIGHTS_LOCK) {
            Map<UUID, Integer> map =
                    loadPreRights(context, account);
            if (!map.containsKey(friendId)) {
                map.put(friendId, Integer.valueOf(
                        preEnforcementBits(currentMask)));
                savePreRights(context, account, map);
            }
        }
    }

    static Integer loadPreRightsBits(Context context,
            UUID account, UUID friendId) {
        if (context == null || friendId == null) {
            return null;
        }
        synchronized (PRE_RIGHTS_LOCK) {
            return loadPreRights(context, account)
                    .get(friendId);
        }
    }

    static void clearPreRights(Context context,
            UUID account, UUID friendId) {
        if (context == null || friendId == null
                || !isValidAccount(account)) {
            return;
        }
        synchronized (PRE_RIGHTS_LOCK) {
            Map<UUID, Integer> map =
                    loadPreRights(context, account);
            if (map.remove(friendId) != null) {
                savePreRights(context, account, map);
            }
        }
    }

    private static FriendManager friendManagerOf(
            UserManager userManager) {
        if (userManager == null
                || userManager.getChatterList() == null) {
            return null;
        }
        return userManager.getChatterList()
                .getFriendManager();
    }

    /* The circuit's account must be the user manager's
     * account, so one account's list can never be
     * enforced (or restored) against another's
     * friends. */
    private static UUID circuitAccount(
            SLAgentCircuit circuit,
            UserManager userManager) {
        if (circuit == null || userManager == null) {
            return null;
        }
        UUID account = circuit.getAgentUUID();
        if (!isValidAccount(account)
                || (userManager.getUserID() != null
                        && !account.equals(
                                userManager.getUserID()))) {
            return null;
        }
        return account;
    }

    /* BUILD 9.76: turn show-online back on for one
     * friend (removal from the higher list, or the
     * master toggle going off). Sends nothing for a
     * non-friend or when online is already granted.
     * Returns true if a GrantUserRights was sent. */
    public static boolean restoreShowOnline(
            SLAgentCircuit circuit,
            UserManager userManager, UUID friendId) {
        UUID account = circuitAccount(circuit,
                userManager);
        if (account == null || friendId == null) {
            return false;
        }
        FriendManager friends =
                friendManagerOf(userManager);
        Context context = LumiyaApp.getContext();
        if (friends == null || context == null) {
            /* Keep the record: restore was not evaluated. */
            return false;
        }
        Friend friend = friends.getFriend(friendId);
        Integer pre = loadPreRightsBits(context, account,
                friendId);
        int mask = restoreMaskIfNeeded(friend == null
                ? null
                : Integer.valueOf(
                        friend.getRightsGiven()), pre);
        if (mask >= 0) {
            circuit.GrantFriendRights(friendId, mask);
        }
        /* Evaluated against a valid account: the record
         * has done its job (sent, unchanged, non-friend,
         * or legacy no-record). */
        clearPreRights(context, account, friendId);
        return mask >= 0;
    }

    /* Restore show-online for everyone on this
     * account's higher list (master toggle turned
     * off). Returns how many GrantUserRights were
     * sent. */
    public static int restoreAllHigherOnline(
            SLAgentCircuit circuit,
            UserManager userManager) {
        Context context = LumiyaApp.getContext();
        UUID account = circuitAccount(circuit,
                userManager);
        if (context == null || account == null) {
            return 0;
        }
        int sent = 0;
        for (Entry e : loadHigherList(context,
                account)) {
            if (restoreShowOnline(circuit, userManager,
                    e.id)) {
                sent++;
            }
        }
        return sent;
    }

    /* Remove from this account's higher list and, if
     * they are a friend, restore their show-online.
     * Returns 0 = was not listed, 1 = removed (no
     * rights send: non-friend, already online, or not
     * signed in), 2 = removed and show-online
     * restored. */
    public static int removeFromHigherListAndRestore(
            Context context, UUID account, UUID id,
            SLAgentCircuit circuit,
            UserManager userManager) {
        if (!removeFromHigherList(context, account,
                id)) {
            return 0;
        }
        return restoreShowOnline(circuit, userManager,
                id) ? 2 : 1;
    }

    /* Turn show-online off for every higher-listed
     * friend whose mask still grants online/map.
     * Idempotent: sends nothing when already off, so it
     * is safe on login, on add, and on re-enable.
     * Only the circuit account's own list is enforced.
     * Returns how many GrantUserRights were sent. */
    public static int enforceHigherAlertRights(
            SLAgentCircuit circuit,
            UserManager userManager) {
        Context context = LumiyaApp.getContext();
        UUID account = circuitAccount(circuit,
                userManager);
        if (context == null || account == null
                || !isHigherEnabled(context, account)
                || friendManagerOf(userManager) == null) {
            return 0;
        }
        FriendManager friends =
                friendManagerOf(userManager);
        int sent = 0;
        for (Entry e : loadHigherList(context,
                account)) {
            Friend friend = friends.getFriend(e.id);
            if (friend == null) {
                continue;
            }
            int current = friend.getRightsGiven();
            /* BUILD 9.96: record pre-enforcement bits
             * (including 0 when already off) before
             * hiding, once only. */
            recordPreRightsIfAbsent(context, account,
                    e.id, current);
            if (needsHideOnline(current)) {
                circuit.GrantFriendRights(e.id,
                        hideOnlineMask(current));
                sent++;
            }
        }
        return sent;
    }

    /* ---------- higher alert: offline IM reply ------- */

    /* Pure decision, seam-tested: reply to every plain
     * IM (dialog 0) from a higher-listed sender, never
     * to an autoresponse (dialog 20, loop), never for
     * stored offline IMs, empty messages, or self, and
     * coalesce sub-second bursts only. */
    public static boolean shouldOfflineReply(boolean enabled,
            boolean listed, int dialog, int offline,
            int messageLength, boolean senderIsSelf,
            long lastReplyMs, long nowMs) {
        if (!enabled || !listed || senderIsSelf
                || dialog != 0 || offline != 0
                || messageLength <= 0) {
            return false;
        }
        return lastReplyMs <= 0
                || nowMs - lastReplyMs
                        >= OFFLINE_REPLY_MIN_INTERVAL_MS;
    }

    /** True (and records the reply time) when this IM
     * from sender should get the offline reply now. */
    public static boolean tryAcquireOfflineReply(
            UUID account, UUID sender, int dialog,
            int offline, int messageLength,
            boolean senderIsSelf) {
        Context context = LumiyaApp.getContext();
        if (context == null || sender == null
                || !isValidAccount(account)) {
            return false;
        }
        ensureStateAccount(account);
        long now = System.currentTimeMillis();
        synchronized (LOCK) {
            Long last = lastOfflineReplyAt.get(sender);
            if (!shouldOfflineReply(
                    isHigherEnabled(context, account),
                    isHigherListed(context, account,
                            sender),
                    dialog, offline, messageLength,
                    senderIsSelf,
                    last == null ? 0L : last.longValue(),
                    now)) {
                return false;
            }
            lastOfflineReplyAt.put(sender, now);
            return true;
        }
    }

    public static void onDisconnect() {
        stopAlarmSound();
        synchronized (LOCK) {
            alarmState.present.clear();
            higherState.present.clear();
            stateAccount = null;
        }
        synchronized (PENDING) {
            pendingNames.clear();
        }
    }

    /* ---------- alarm sound + popup ---------- */

    private static final List<String> pendingNames =
            new ArrayList<String>();
    private static final Object PENDING = new Object();
    private static WeakReference<Activity> foreground;
    private static AlertDialog showing;
    private static MediaPlayer player;
    private static final Handler handler =
            new Handler(Looper.getMainLooper());
    private static final Runnable stopSoundRunnable =
            new Runnable() {
                @Override public void run() {
                    stopAlarmSound();
                }
            };

    public static void setForegroundActivity(
            Activity activity) {
        foreground = activity == null ? null
                : new WeakReference<Activity>(activity);
        if (activity != null) {
            maybeShowPopup();
        }
    }

    public static void clearForegroundActivity(
            Activity activity) {
        if (foreground != null
                && foreground.get() == activity) {
            foreground = null;
        }
    }

    private static void raiseAlarm(List<String> names,
            final UUID account) {
        synchronized (PENDING) {
            for (String name : names) {
                if (!pendingNames.contains(name)) {
                    pendingNames.add(name);
                }
            }
        }
        handler.post(new Runnable() {
            @Override public void run() {
                startAlarmSound(account);
                maybeShowPopup();
            }
        });
    }

    static void startAlarmSound(UUID account) {
        Context context = LumiyaApp.getContext();
        if (context == null
                || !isSoundEnabled(context, account)
                || player != null) {
            return;
        }
        try {
            MediaPlayer mp = MediaPlayer.create(context,
                    R.raw.lumiya_private_message);
            if (mp == null) {
                return;
            }
            mp.setAudioAttributes(new AudioAttributes
                    .Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes
                            .CONTENT_TYPE_SONIFICATION)
                    .build());
            mp.setLooping(true);
            mp.setVolume(1.0f, 1.0f);
            mp.start();
            player = mp;
            handler.removeCallbacks(stopSoundRunnable);
            handler.postDelayed(stopSoundRunnable,
                    MAX_SOUND_MS);
        } catch (Exception ignored) {
            player = null;
        }
    }

    public static void stopAlarmSound() {
        handler.removeCallbacks(stopSoundRunnable);
        MediaPlayer mp = player;
        player = null;
        if (mp != null) {
            try {
                mp.stop();
            } catch (Exception ignored) {
            }
            mp.release();
        }
    }

    static boolean isSoundingForTest() {
        return player != null;
    }

    private static void maybeShowPopup() {
        if (showing != null && showing.isShowing()) {
            return;
        }
        final Activity activity = foreground == null
                ? null : foreground.get();
        if (activity == null || activity.isFinishing()) {
            return;
        }
        final List<String> names;
        synchronized (PENDING) {
            if (pendingNames.isEmpty()) {
                return;
            }
            names = new ArrayList<String>(pendingNames);
            pendingNames.clear();
        }
        showPopup(activity, names);
    }

    static String alarmMessage(List<String> names) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < names.size(); i++) {
            if (i > 0) {
                sb.append(i == names.size() - 1
                        ? " and " : ", ");
            }
            sb.append(names.get(i));
        }
        sb.append(names.size() == 1
                ? " is in this sim/region."
                : " are in this sim/region.");
        return sb.toString();
    }

    /* Popup with the three commissioned actions. Each
     * stops the alarm sound; Stop alarm alone leaves the
     * list and the session untouched. */
    public static AlertDialog showPopup(
            final Activity activity, List<String> names) {
        AlertDialog dialog = new AlertDialog.Builder(
                activity)
                .setTitle("Privacy alarm")
                .setMessage(alarmMessage(names))
                .setCancelable(false)
                .setPositiveButton("TP home",
                        new DialogInterface
                                .OnClickListener() {
                    @Override public void onClick(
                            DialogInterface d, int which) {
                        stopAlarmSound();
                        teleportHome(activity);
                    }
                })
                .setNeutralButton("Stop alarm",
                        new DialogInterface
                                .OnClickListener() {
                    @Override public void onClick(
                            DialogInterface d, int which) {
                        stopAlarmSound();
                    }
                })
                .setNegativeButton("Sign out",
                        new DialogInterface
                                .OnClickListener() {
                    @Override public void onClick(
                            DialogInterface d, int which) {
                        stopAlarmSound();
                        LogoutDialog.show(activity);
                    }
                })
                .create();
        dialog.setOnDismissListener(
                new DialogInterface.OnDismissListener() {
            @Override public void onDismiss(
                    DialogInterface d) {
                if (showing == d) {
                    showing = null;
                }
                /* A different arrival queued while this
                 * popup was up gets its own popup. */
                maybeShowPopup();
            }
        });
        showing = dialog;
        dialog.show();
        return dialog;
    }

    /* Existing home-teleport path (TeleportHomeDialog),
     * without its confirm step: the popup button is the
     * confirmation. */
    static void teleportHome(Activity activity) {
        UserManager userManager = ActivityUtils
                .getUserManager(activity.getIntent());
        if (userManager == null) {
            return;
        }
        SLAgentCircuit circuit = userManager
                .getActiveAgentCircuit();
        if (circuit == null) {
            return;
        }
        SLModules modules = circuit.getModules();
        if (modules != null && !modules.getRlvController()
                .canTeleportToLocation()) {
            return;
        }
        new TeleportProgressDialog(activity, userManager,
                R.string.teleporting_progress_message)
                .show();
        circuit.TeleportToLandmarkAsset(
                UUIDPool.ZeroUUID);
    }

    /* ---------- people search (add by name) ---------- */

    private static final Map<UUID, PeopleSearchCallback>
            pendingSearches =
                    new LinkedHashMap<UUID,
                            PeopleSearchCallback>();

    /** Sends a people search through the existing
     * SLSearch DirFindQuery path; the reply is diverted
     * here by query id so it never disturbs the search
     * screen. Returns false when not logged in. */
    public static boolean searchPeople(Activity activity,
            String text, PeopleSearchCallback callback) {
        UserManager userManager = ActivityUtils
                .getUserManager(activity.getIntent());
        if (userManager == null) {
            return false;
        }
        SLAgentCircuit circuit = userManager
                .getActiveAgentCircuit();
        if (circuit == null || circuit.getModules() == null
                || circuit.getModules().getGridSearch()
                        == null) {
            return false;
        }
        final UUID queryId = UUID.randomUUID();
        synchronized (pendingSearches) {
            pendingSearches.put(queryId, callback);
        }
        circuit.getModules().getGridSearch()
                .SearchPeople(text, queryId);
        handler.postDelayed(new Runnable() {
            @Override public void run() {
                PeopleSearchCallback cb;
                synchronized (pendingSearches) {
                    cb = pendingSearches.remove(queryId);
                }
                if (cb != null) {
                    cb.onResults(new ArrayList<Entry>());
                }
            }
        }, 20000L);
        return true;
    }

    /** Called from SLSearch.DirPeopleReply before the
     * normal search-screen handling. True if the reply
     * belonged to a Privacy add-by-name search. */
    public static boolean consumePeopleReply(
            DirPeopleReply reply) {
        if (reply == null || reply.QueryData_Field == null) {
            return false;
        }
        PeopleSearchCallback cb;
        synchronized (pendingSearches) {
            cb = pendingSearches.remove(
                    reply.QueryData_Field.QueryID);
        }
        if (cb == null) {
            return false;
        }
        final List<Entry> results = new ArrayList<Entry>();
        for (DirPeopleReply.QueryReplies row
                : reply.QueryReplies_Fields) {
            if (row.AgentID == null
                    || UUIDPool.ZeroUUID.equals(
                            row.AgentID)) {
                continue;
            }
            String name = (com.lumiyaviewer.lumiya.slproto
                    .SLMessage.INSTANCE
                    .stringFromVariableOEM(row.FirstName)
                    + " " + com.lumiyaviewer.lumiya.slproto
                    .SLMessage.INSTANCE
                    .stringFromVariableOEM(row.LastName))
                    .trim();
            results.add(new Entry(row.AgentID, name));
        }
        final PeopleSearchCallback callback = cb;
        handler.post(new Runnable() {
            @Override public void run() {
                callback.onResults(results);
            }
        });
        return true;
    }
}
