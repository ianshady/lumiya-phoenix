package com.lumiyaviewer.lumiya.slproto.chat;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/* BUILD 9.171: typing sound / animation / who-is-
 * typing / IM typing notification.
 *
 * Audit convictions (Firestorm is the reference):
 * (1) Nearby-chat typing was dropped whole:
 * handleChatFromSimulator9137 returned on
 * ChatType 4 (CHAT_TYPE_START) and 5
 * (CHAT_TYPE_STOP), so no typing state, sound or
 * who-typing label could ever happen. Firestorm
 * llviewermessage.cpp records speaker typing and
 * avatar startTyping/stopTyping on those types.
 * (2) Own nearby typing was never sent: both chat
 * UIs only notified ChatterIDUser (IM dialog
 * 41/42); the local chatter returned false, so
 * no CHAT_TYPE_START/STOP and no typing
 * animation request. Firestorm LLAgent::
 * startTyping sends both (PlayTypingAnim,
 * default on) and stopTyping clears both.
 * (3) Typing sound never played: Firestorm
 * LLVOAvatar::processSingleAnimationStateChange
 * plays UISndTyping spatialised at the avatar
 * when ANIM_AGENT_TYPE starts (PlayModeUISndTyping,
 * default on). Lumiya had neither UUID.
 * (4) IM typing existed (dialog 41/42 into a
 * 24x12dp icon over the input row) but was
 * easily missed and never expired if the stop
 * was lost. The label view now shows
 * "<name> is typing..." and this state expires.
 *
 * Group/conference typing: the current routing
 * does not distinguish session typing (dialog
 * 41/42 carries no session routing here), so it
 * is not faked; 1:1 IM and nearby chat only.
 *
 * Fail-open: every caller wraps this in
 * try/catch; typing state can never break chat
 * send/receive. Counters surfaced in the dev
 * Feature checks as check=typing9171. */
public final class Typing9171 {
    private Typing9171() {
    }

    /* Firestorm viewerart.xml avatar_type.bvh and
     * settings.xml UISndTyping. */
    public static final UUID TYPING_ANIM_UUID =
            UUID.fromString(
            "c541c47f-e0c0-058b-ad1a-d6ae3a4584d9");
    public static final UUID TYPING_SOUND_UUID =
            UUID.fromString(
            "5e191c7b-8996-9ced-a177-b2ac32bfea06");
    public static final int CHAT_TYPE_START = 4;
    public static final int CHAT_TYPE_STOP = 5;
    /* Senders refresh about every 5 s (Firestorm
     * TYPING_TIMEOUT_SECS); expire after two
     * missed refreshes so a lost stop cannot stick. */
    public static final long TYPING_EXPIRE_MS = 10000L;

    public enum Transition {
        STARTED, REFRESHED, STOPPED, NONE
    }

    private static final class Entry {
        volatile String name;
        volatile long atMs;

        Entry(String name, long atMs) {
            this.name = name;
            this.atMs = atMs;
        }
    }

    private static final Map<UUID, Entry> LOCAL =
            new ConcurrentHashMap<>();
    private static final Map<UUID, Entry> IM =
            new ConcurrentHashMap<>();

    private static Transition note(
            Map<UUID, Entry> map, UUID uuid,
            String name, boolean start, long nowMs) {
        if (uuid == null) {
            return Transition.NONE;
        }
        if (start) {
            Entry old = map.get(uuid);
            if (old != null
                    && nowMs - old.atMs
                            <= TYPING_EXPIRE_MS) {
                old.atMs = nowMs;
                if (name != null && !name.isEmpty()) {
                    old.name = name;
                }
                return Transition.REFRESHED;
            }
            map.put(uuid, new Entry(
                    name == null ? "" : name, nowMs));
            return Transition.STARTED;
        }
        return map.remove(uuid) != null
                ? Transition.STOPPED
                : Transition.NONE;
    }

    public static Transition noteLocal9171(
            UUID uuid, String name, boolean start,
            long nowMs) {
        Transition t = note(LOCAL, uuid, name, start,
                nowMs);
        if (t == Transition.STARTED) {
            localStarts9171++;
        } else if (t == Transition.STOPPED) {
            localStops9171++;
        }
        return t;
    }

    public static Transition noteIm9171(
            UUID uuid, String name, boolean start,
            long nowMs) {
        Transition t = note(IM, uuid, name, start,
                nowMs);
        if (t == Transition.STARTED) {
            imStarts9171++;
        } else if (t == Transition.STOPPED) {
            imStops9171++;
        }
        return t;
    }

    /* A real message from the typist clears typing
     * even if the stop notification was lost. */
    public static void clearLocal9171(UUID uuid) {
        if (uuid != null) {
            LOCAL.remove(uuid);
        }
    }

    public static void clearIm9171(UUID uuid) {
        if (uuid != null) {
            IM.remove(uuid);
        }
    }

    private static List<String> names(
            Map<UUID, Entry> map, long nowMs) {
        List<String> out = new ArrayList<>();
        for (Map.Entry<UUID, Entry> e
                : map.entrySet()) {
            if (nowMs - e.getValue().atMs
                    > TYPING_EXPIRE_MS) {
                map.remove(e.getKey(), e.getValue());
            } else if (!e.getValue().name.isEmpty()) {
                out.add(e.getValue().name);
            } else {
                out.add("Someone");
            }
        }
        java.util.Collections.sort(out);
        return out;
    }

    public static List<String> localNames9171(
            long nowMs) {
        return names(LOCAL, nowMs);
    }

    public static boolean imTyping9171(
            UUID uuid, long nowMs) {
        if (uuid == null) {
            return false;
        }
        Entry e = IM.get(uuid);
        if (e == null) {
            return false;
        }
        if (nowMs - e.atMs > TYPING_EXPIRE_MS) {
            IM.remove(uuid, e);
            return false;
        }
        return true;
    }

    public static String imName9171(UUID uuid) {
        Entry e = uuid == null ? null : IM.get(uuid);
        return e == null ? "" : e.name;
    }

    /* Pure label seam. */
    public static String labelFor9171(
            List<String> names) {
        if (names == null || names.isEmpty()) {
            return "";
        }
        if (names.size() == 1) {
            return names.get(0) + " is typing\u2026";
        }
        if (names.size() == 2) {
            return names.get(0) + " and " + names.get(1)
                    + " are typing\u2026";
        }
        if (names.size() == 3) {
            return names.get(0) + ", " + names.get(1)
                    + " and " + names.get(2)
                    + " are typing\u2026";
        }
        return "Several people are typing\u2026";
    }

    public static void resetForTest9171() {
        LOCAL.clear();
        IM.clear();
        localStarts9171 = 0;
        localStops9171 = 0;
        imStarts9171 = 0;
        imStops9171 = 0;
        soundPlayed9171 = 0;
        animStarted9171 = 0;
        animStopped9171 = 0;
        indicatorShown9171 = 0;
    }

    /* ---- counters (any thread; scan read) ---- */
    public static volatile long localStarts9171;
    public static volatile long localStops9171;
    public static volatile long imStarts9171;
    public static volatile long imStops9171;
    public static volatile long soundPlayed9171;
    public static volatile long animStarted9171;
    public static volatile long animStopped9171;
    public static volatile long indicatorShown9171;

    public static String summary9171() {
        return "localStarts=" + localStarts9171
                + " localStops=" + localStops9171
                + " imStarts=" + imStarts9171
                + " imStops=" + imStops9171
                + " soundPlayed=" + soundPlayed9171
                + " animStarted=" + animStarted9171
                + " animStopped=" + animStopped9171
                + " indicatorShown=" + indicatorShown9171
                + " localNow="
                + localNames9171(
                        System.currentTimeMillis()).size();
    }
}
