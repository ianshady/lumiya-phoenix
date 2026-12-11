package com.lumiyaviewer.lumiya.slproto.users;

import com.lumiyaviewer.lumiya.slproto.llsd.LLSDException;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDArray;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDMap;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDString;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDUUID;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * BUILD 9.8-diag -- ad-hoc conference IM session registry.
 *
 * One process-lifetime registry keyed by (agent, session) holding
 * what the persisted Chatter row cannot: the server session name,
 * the live roster, whether we have joined, and whether an invite
 * is awaiting accept/decline. The persisted side is the ordinary
 * Chatter row (type Conference, uuid = session id), exactly like
 * a group chat; this registry is the live-session side.
 *
 * Protocol shapes verified against Firestorm llimview.cpp /
 * llfloaterimsession.cpp / llspeakers.cpp:
 *  - start: ChatSessionRequest POST {method:"start conference",
 *    session-id:<temp uuid>, params:[agent uuid...],
 *    alt_params:{voice_server_type:...}} (startConferenceCoro).
 *  - invite more: {method:"invite", session-id, params:[...]}
 *    (LLFloaterIMSession::inviteToSession).
 *  - accept: {method:"accept invitation", session-id}
 *    (chatterBoxInvitationCoro); the POST reply carries the
 *    roster base (agent_info map / agents array, llspeakers
 *    setSpeakers).
 *  - decline: {method:"decline invitation", session-id}
 *    (LLIncomingCallDialog::processCallResponse case 1).
 *  - leave: UDP ImprovedInstantMessage dialog 18
 *    (IM_SESSION_LEAVE), ID = session id
 *    (LLIMModel::sendLeaveSession).
 *  - roster updates: ChatterBoxSessionAgentListUpdates body
 *    {session_id, agent_updates:{<uuid>:{transition:ENTER|LEAVE}}}
 *    with legacy {updates:{<uuid>:"ENTER"|"LEAVE"}}
 *    (llspeakers updateSpeakers).
 *  - start reply: ChatterBoxSessionStartReply body {success,
 *    temp_session_id, session_id, agent_info...}
 *    (LLViewerChatterBoxSessionStartReply).
 */
public final class ConferenceSessions {

    public enum Route {
        GROUP,
        CONFERENCE,
        UNKNOWN
    }

    public static final class Session {
        public final UUID agentUUID;
        public UUID sessionID;
        public String sessionName;
        public final LinkedHashSet<UUID> roster = new LinkedHashSet<>();
        public boolean joined;
        public boolean invitePending;
        public UUID inviterUUID;

        Session(UUID agentUUID, UUID sessionID) {
            this.agentUUID = agentUUID;
            this.sessionID = sessionID;
        }
    }

    public interface Listener {
        void onConferenceChanged(UUID agentUUID, UUID sessionID);
    }

    private static final Map<String, Session> SESSIONS = new HashMap<>();
    private static final Set<Listener> LISTENERS = new LinkedHashSet<>();

    private ConferenceSessions() {
    }

    private static String key(UUID agentUUID, UUID sessionID) {
        return agentUUID + ":" + sessionID;
    }

    public static synchronized void addListener(Listener listener) {
        if (listener != null) {
            LISTENERS.add(listener);
        }
    }

    public static synchronized void removeListener(Listener listener) {
        LISTENERS.remove(listener);
    }

    private static void notifyChanged(Session session) {
        List<Listener> copy;
        synchronized (ConferenceSessions.class) {
            copy = new ArrayList<>(LISTENERS);
        }
        for (Listener listener : copy) {
            listener.onConferenceChanged(session.agentUUID, session.sessionID);
        }
    }

    public static synchronized Session get(UUID agentUUID, UUID sessionID) {
        if (agentUUID == null || sessionID == null) {
            return null;
        }
        return SESSIONS.get(key(agentUUID, sessionID));
    }

    public static synchronized boolean isKnown(UUID agentUUID, UUID sessionID) {
        return get(agentUUID, sessionID) != null;
    }

    private static synchronized Session getOrCreate(UUID agentUUID, UUID sessionID) {
        Session session = SESSIONS.get(key(agentUUID, sessionID));
        if (session == null) {
            session = new Session(agentUUID, sessionID);
            SESSIONS.put(key(agentUUID, sessionID), session);
        }
        return session;
    }

    /** We asked the server to start a conference under a temp id. */
    public static Session noteCreateRequested(UUID agentUUID, UUID tempSessionID,
            Collection<UUID> participants) {
        Session session = getOrCreate(agentUUID, tempSessionID);
        synchronized (session) {
            session.roster.add(agentUUID);
            if (participants != null) {
                session.roster.addAll(participants);
            }
            session.joined = false;
            session.invitePending = false;
        }
        notifyChanged(session);
        return session;
    }

    /**
     * ChatterBoxSessionStartReply: re-key a temp session to the
     * real session id. Returns the session, or null when neither
     * id was known (e.g. a group session start reply, which the
     * group path owns).
     */
    public static Session noteStartReply(UUID agentUUID, UUID tempSessionID,
            UUID realSessionID, boolean success) {
        Session session = tempSessionID != null ? get(agentUUID, tempSessionID) : null;
        if (session == null) {
            session = get(agentUUID, realSessionID);
        }
        if (session == null) {
            return null;
        }
        synchronized (ConferenceSessions.class) {
            SESSIONS.remove(key(agentUUID, session.sessionID));
            if (success && realSessionID != null) {
                session.sessionID = realSessionID;
                SESSIONS.put(key(agentUUID, realSessionID), session);
            }
        }
        synchronized (session) {
            session.joined = success;
        }
        notifyChanged(session);
        return session;
    }

    /** An invitation arrived for a session we are not in yet. */
    public static Session noteInvite(UUID agentUUID, UUID sessionID,
            UUID inviterUUID, String sessionName) {
        Session session = getOrCreate(agentUUID, sessionID);
        synchronized (session) {
            if (!session.joined) {
                session.invitePending = true;
            }
            session.inviterUUID = inviterUUID;
            if (sessionName != null && sessionName.length() > 0) {
                session.sessionName = sessionName;
            }
            if (inviterUUID != null) {
                session.roster.add(inviterUUID);
            }
        }
        notifyChanged(session);
        return session;
    }

    public static void noteAccepted(UUID agentUUID, UUID sessionID) {
        Session session = getOrCreate(agentUUID, sessionID);
        synchronized (session) {
            session.invitePending = false;
            session.joined = true;
            session.roster.add(agentUUID);
        }
        notifyChanged(session);
    }

    public static void noteDeclined(UUID agentUUID, UUID sessionID) {
        Session session = get(agentUUID, sessionID);
        if (session != null) {
            synchronized (session) {
                session.invitePending = false;
                session.joined = false;
            }
            notifyChanged(session);
        }
    }

    public static void noteLeft(UUID agentUUID, UUID sessionID) {
        Session session = get(agentUUID, sessionID);
        if (session != null) {
            synchronized (session) {
                session.joined = false;
                session.invitePending = false;
            }
            notifyChanged(session);
        }
    }

    public static void noteInviteSent(UUID agentUUID, UUID sessionID,
            Collection<UUID> invitees) {
        Session session = getOrCreate(agentUUID, sessionID);
        synchronized (session) {
            if (invitees != null) {
                session.roster.addAll(invitees);
            }
        }
        notifyChanged(session);
    }

    /** Roster base from a start/accept reply (setSpeakers shape). */
    public static void applyRosterBase(UUID agentUUID, UUID sessionID, LLSDNode body) {
        if (body == null) {
            return;
        }
        Session session = getOrCreate(agentUUID, sessionID);
        Set<UUID> agents = parseRosterBase(body);
        if (!agents.isEmpty()) {
            synchronized (session) {
                session.roster.clear();
                session.roster.addAll(agents);
            }
        }
        notifyChanged(session);
    }

    /** ChatterBoxSessionAgentListUpdates body. */
    public static void applyRosterUpdate(UUID agentUUID, UUID sessionID, LLSDNode body) {
        if (body == null) {
            return;
        }
        Session session = getOrCreate(agentUUID, sessionID);
        Map<UUID, Boolean> transitions = parseRosterUpdate(body);
        synchronized (session) {
            for (Map.Entry<UUID, Boolean> entry : transitions.entrySet()) {
                if (entry.getValue()) {
                    session.roster.add(entry.getKey());
                } else {
                    session.roster.remove(entry.getKey());
                }
            }
        }
        notifyChanged(session);
    }

    public static List<UUID> roster(UUID agentUUID, UUID sessionID) {
        Session session = get(agentUUID, sessionID);
        if (session == null) {
            return new ArrayList<>();
        }
        synchronized (session) {
            return new ArrayList<>(session.roster);
        }
    }

    public static String sessionName(UUID agentUUID, UUID sessionID) {
        Session session = get(agentUUID, sessionID);
        if (session == null) {
            return null;
        }
        synchronized (session) {
            return session.sessionName;
        }
    }

    private static int rosterSize(Session session) {
        synchronized (session) {
            return session.roster.size();
        }
    }

    /**
     * Routing decision for a session-keyed message (dialog 17)
     * or invitation. A known/persisted group always wins, so
     * group IM cannot be stolen by the conference path; an
     * unknown session stays UNKNOWN and the caller keeps the
     * legacy group keying for dialog 17.
     */
    public static Route classify(boolean knownGroup, boolean persistedGroup,
            boolean knownConference, boolean persistedConference) {
        if (knownGroup || persistedGroup) {
            return Route.GROUP;
        }
        if (knownConference || persistedConference) {
            return Route.CONFERENCE;
        }
        return Route.UNKNOWN;
    }

    /** Display name: server session name, else participant names. */
    public static String buildDisplayName(String sessionName,
            List<String> participantNames) {
        if (sessionName != null && sessionName.trim().length() > 0) {
            return sessionName.trim();
        }
        if (participantNames != null && !participantNames.isEmpty()) {
            StringBuilder sb = new StringBuilder();
            for (String name : participantNames) {
                if (name == null || name.length() == 0) {
                    continue;
                }
                if (sb.length() > 0) {
                    sb.append(", ");
                }
                sb.append(name);
            }
            if (sb.length() > 0) {
                return sb.toString();
            }
        }
        return "Conference chat";
    }

    // ---- ChatSessionRequest POST bodies (Firestorm shapes) ----

    public static LLSDMap startConferenceBody(UUID tempSessionID,
            Collection<UUID> participants, String voiceServerType) {
        LLSDArray params = new LLSDArray();
        if (participants != null) {
            for (UUID participant : participants) {
                params.add(new LLSDUUID(participant));
            }
        }
        LLSDMap altParams = new LLSDMap(new LLSDMap.LLSDMapEntry(
                "voice_server_type",
                new LLSDString(voiceServerType != null ? voiceServerType : "")));
        return new LLSDMap(
                new LLSDMap.LLSDMapEntry("method", new LLSDString("start conference")),
                new LLSDMap.LLSDMapEntry("session-id", new LLSDUUID(tempSessionID)),
                new LLSDMap.LLSDMapEntry("params", params),
                new LLSDMap.LLSDMapEntry("alt_params", altParams));
    }

    public static LLSDMap inviteBody(UUID sessionID, Collection<UUID> invitees) {
        LLSDArray params = new LLSDArray();
        if (invitees != null) {
            for (UUID invitee : invitees) {
                params.add(new LLSDUUID(invitee));
            }
        }
        return new LLSDMap(
                new LLSDMap.LLSDMapEntry("method", new LLSDString("invite")),
                new LLSDMap.LLSDMapEntry("session-id", new LLSDUUID(sessionID)),
                new LLSDMap.LLSDMapEntry("params", params));
    }

    public static LLSDMap acceptBody(UUID sessionID) {
        return new LLSDMap(
                new LLSDMap.LLSDMapEntry("method", new LLSDString("accept invitation")),
                new LLSDMap.LLSDMapEntry("session-id", new LLSDUUID(sessionID)));
    }

    public static LLSDMap declineBody(UUID sessionID) {
        return new LLSDMap(
                new LLSDMap.LLSDMapEntry("method", new LLSDString("decline invitation")),
                new LLSDMap.LLSDMapEntry("session-id", new LLSDUUID(sessionID)));
    }

    // ---- Roster LLSD parsing (llspeakers shapes) ----

    /** agent_info map keys, or legacy agents array. */
    public static Set<UUID> parseRosterBase(LLSDNode body) {
        LinkedHashSet<UUID> agents = new LinkedHashSet<>();
        if (body == null) {
            return agents;
        }
        try {
            if (body.keyExists("agent_info")
                    && body.byKey("agent_info") instanceof LLSDMap) {
                for (Map.Entry<String, LLSDNode> entry
                        : ((LLSDMap) body.byKey("agent_info")).entrySet()) {
                    UUID agent = parseUUID(entry.getKey());
                    if (agent != null) {
                        agents.add(agent);
                    }
                }
            } else if (body.keyExists("agents")) {
                LLSDNode array = body.byKey("agents");
                for (int i = 0; i < array.getCount(); i++) {
                    try {
                        agents.add(array.byIndex(i).asUUID());
                    } catch (LLSDException e) {
                        // skip malformed entry
                    }
                }
            }
        } catch (LLSDException e) {
            // malformed body: empty base, updates still apply
        }
        return agents;
    }

    /**
     * agent_updates map of {transition:ENTER|LEAVE}, or legacy
     * updates map of uuid -> "ENTER"|"LEAVE". Value true = ENTER.
     */
    public static Map<UUID, Boolean> parseRosterUpdate(LLSDNode body) {
        LinkedHashMap<UUID, Boolean> transitions = new LinkedHashMap<>();
        if (body == null) {
            return transitions;
        }
        try {
            if (body.keyExists("agent_updates")
                    && body.byKey("agent_updates") instanceof LLSDMap) {
                for (Map.Entry<String, LLSDNode> entry
                        : ((LLSDMap) body.byKey("agent_updates")).entrySet()) {
                    UUID agent = parseUUID(entry.getKey());
                    if (agent == null) {
                        continue;
                    }
                    LLSDNode data = entry.getValue();
                    if (data != null && data.keyExists("transition")) {
                        String transition = data.byKey("transition").asString();
                        if ("ENTER".equals(transition)) {
                            transitions.put(agent, Boolean.TRUE);
                        } else if ("LEAVE".equals(transition)) {
                            transitions.put(agent, Boolean.FALSE);
                        }
                    }
                }
            } else if (body.keyExists("updates")
                    && body.byKey("updates") instanceof LLSDMap) {
                for (Map.Entry<String, LLSDNode> entry
                        : ((LLSDMap) body.byKey("updates")).entrySet()) {
                    UUID agent = parseUUID(entry.getKey());
                    if (agent == null || entry.getValue() == null) {
                        continue;
                    }
                    String transition = entry.getValue().asString();
                    if ("ENTER".equals(transition)) {
                        transitions.put(agent, Boolean.TRUE);
                    } else if ("LEAVE".equals(transition)) {
                        transitions.put(agent, Boolean.FALSE);
                    }
                }
            }
        } catch (LLSDException e) {
            // malformed body: no transitions
        }
        return transitions;
    }

    private static UUID parseUUID(String text) {
        try {
            return text != null ? UUID.fromString(text) : null;
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    /** Test seam: drop all registry state. */
    public static synchronized void clearAllForTest() {
        SESSIONS.clear();
        LISTENERS.clear();
    }
}
