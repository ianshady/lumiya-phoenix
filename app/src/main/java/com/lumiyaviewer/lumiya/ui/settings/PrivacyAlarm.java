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
import android.preference.PreferenceManager;
import com.lumiyaviewer.lumiya.LumiyaApp;
import com.lumiyaviewer.lumiya.dao.Friend;
import com.lumiyaviewer.lumiya.dao.UserName;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.messages.DirPeopleReply;
import com.lumiyaviewer.lumiya.slproto.modules.SLModules;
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

/* BUILD 9.67: Privacy proximity alarm.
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

    /* ---------- persisted list ---------- */

    public static List<Entry> loadList(Context context) {
        List<Entry> out = new ArrayList<Entry>();
        if (context == null) {
            return out;
        }
        String raw = PreferenceManager
                .getDefaultSharedPreferences(context)
                .getString(KEY_LIST, "");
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
            List<Entry> entries) {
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
                .edit().putString(KEY_LIST, sb.toString())
                .apply();
    }

    /** Returns true if added (false if already listed). */
    public static boolean addToList(Context context,
            UUID id, String name) {
        if (context == null || id == null) {
            return false;
        }
        List<Entry> entries = loadList(context);
        for (Entry e : entries) {
            if (e.id.equals(id)) {
                return false;
            }
        }
        entries.add(new Entry(id,
                name == null || name.trim().isEmpty()
                        ? id.toString() : name.trim()));
        saveList(context, entries);
        return true;
    }

    public static boolean removeFromList(Context context,
            UUID id) {
        if (context == null || id == null) {
            return false;
        }
        List<Entry> entries = loadList(context);
        boolean removed = false;
        for (int i = entries.size() - 1; i >= 0; i--) {
            if (entries.get(i).id.equals(id)) {
                entries.remove(i);
                removed = true;
            }
        }
        if (removed) {
            saveList(context, entries);
            synchronized (LOCK) {
                present.remove(id);
                lastAlarmedAt.remove(id);
            }
        }
        return removed;
    }

    public static boolean isEnabled(Context context) {
        return context != null && PreferenceManager
                .getDefaultSharedPreferences(context)
                .getBoolean(KEY_ENABLED, true);
    }

    public static boolean isSoundEnabled(Context context) {
        return context != null && PreferenceManager
                .getDefaultSharedPreferences(context)
                .getBoolean(KEY_SOUND, true);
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
    private static final Set<UUID> present =
            new HashSet<UUID>();
    private static final Map<UUID, Long> lastAlarmedAt =
            new HashMap<UUID, Long>();

    /* Pure episode logic, seam-tested: given the listed
     * entries and the agents now in the region, returns
     * the entries that newly arrived and may alarm.
     * Updates present/cooldown state. */
    static List<Entry> arrivals(List<Entry> entries,
            Set<UUID> regionAgents, long nowMs) {
        List<Entry> out = new ArrayList<Entry>();
        synchronized (LOCK) {
            Set<UUID> listed = new HashSet<UUID>();
            for (Entry e : entries) {
                listed.add(e.id);
                if (regionAgents.contains(e.id)) {
                    if (!present.contains(e.id)) {
                        Long last = lastAlarmedAt.get(e.id);
                        if (last == null
                                || nowMs - last
                                        >= COOLDOWN_MS) {
                            out.add(e);
                            lastAlarmedAt.put(e.id, nowMs);
                        }
                    }
                }
            }
            /* Re-arm only after leaving the region. */
            present.retainAll(regionAgents);
            present.retainAll(listed);
            for (Entry e : entries) {
                if (regionAgents.contains(e.id)) {
                    present.add(e.id);
                }
            }
        }
        return out;
    }

    static void resetStateForTest() {
        synchronized (LOCK) {
            present.clear();
            lastAlarmedAt.clear();
        }
    }

    /** Called by SLMinimap on every CoarseLocationUpdate
     * with the other agents in the current region. */
    public static void onRegionAgents(
            Set<UUID> regionAgents) {
        Context context = LumiyaApp.getContext();
        if (context == null || regionAgents == null) {
            return;
        }
        if (!isEnabled(context)) {
            /* Enabling while they are already here should
             * alarm on the next update, so do not mark
             * anyone present while disabled. */
            synchronized (LOCK) {
                present.clear();
            }
            return;
        }
        List<Entry> entries = loadList(context);
        if (entries.isEmpty()) {
            return;
        }
        List<Entry> arrived = arrivals(entries,
                regionAgents, System.currentTimeMillis());
        if (!arrived.isEmpty()) {
            List<String> names = new ArrayList<String>();
            for (Entry e : arrived) {
                names.add(e.name);
            }
            raiseAlarm(names);
        }
    }

    public static void onDisconnect() {
        stopAlarmSound();
        synchronized (LOCK) {
            present.clear();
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

    private static void raiseAlarm(List<String> names) {
        synchronized (PENDING) {
            for (String name : names) {
                if (!pendingNames.contains(name)) {
                    pendingNames.add(name);
                }
            }
        }
        handler.post(new Runnable() {
            @Override public void run() {
                startAlarmSound();
                maybeShowPopup();
            }
        });
    }

    static void startAlarmSound() {
        Context context = LumiyaApp.getContext();
        if (context == null || !isSoundEnabled(context)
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
