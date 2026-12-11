import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.lumiyaviewer.lumiya.dao.ChatMessage;
import com.lumiyaviewer.lumiya.dao.Chatter;
import com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDArray;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDMap;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDString;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDUUID;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.ConferenceSessions;
import com.lumiyaviewer.lumiya.slproto.users.chatsrc.ChatMessageSource;
import com.lumiyaviewer.lumiya.slproto.users.chatsrc.ChatMessageSourceConference;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/**
 * BUILD 9.8-diag rig proof: ad-hoc conference IM seams.
 *
 * Routing (dialog 17 / invitation classification), persisted
 * ordinal stability, temp->real session re-keying, invite /
 * accept / decline / leave registry state, roster base+update
 * parsing in both Firestorm shapes, ChatSessionRequest POST
 * body shapes, display-name building, and source pinning of
 * the circuit/UI wiring. Whether the server accepts the
 * session and messages flow on device is Nessa-graded.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class Build98SeamsTest {

    private final UUID agent = UUID.randomUUID();
    private final UUID alice = UUID.randomUUID();
    private final UUID bob = UUID.randomUUID();

    @Before
    public void setUp() {
        ConferenceSessions.clearAllForTest();
    }

    private static String source(String rel) throws Exception {
        return new String(Files.readAllBytes(Paths.get(
                System.getProperty("user.dir"), "..", rel)),
                StandardCharsets.UTF_8);
    }

    @Test
    public void routingTableGroupAlwaysWins() {
        // known/persisted group beats every conference signal:
        // group IM cannot be stolen by the conference path.
        assertEquals(ConferenceSessions.Route.GROUP,
                ConferenceSessions.classify(true, false, true, true));
        assertEquals(ConferenceSessions.Route.GROUP,
                ConferenceSessions.classify(false, true, true, false));
        assertEquals(ConferenceSessions.Route.CONFERENCE,
                ConferenceSessions.classify(false, false, true, false));
        assertEquals(ConferenceSessions.Route.CONFERENCE,
                ConferenceSessions.classify(false, false, false, true));
        // Unknown keeps the legacy group keying at the call site.
        assertEquals(ConferenceSessions.Route.UNKNOWN,
                ConferenceSessions.classify(false, false, false, false));
    }

    @Test
    public void persistedOrdinalsUnmoved() {
        assertEquals(0, ChatterID.ChatterType.Local.ordinal());
        assertEquals(1, ChatterID.ChatterType.User.ordinal());
        assertEquals(2, ChatterID.ChatterType.Group.ordinal());
        assertEquals(3, ChatterID.ChatterType.Conference.ordinal());
        assertEquals(0, ChatMessageSource.ChatMessageSourceType.Unknown.ordinal());
        assertEquals(4, ChatMessageSource.ChatMessageSourceType.Object.ordinal());
        assertEquals(5, ChatMessageSource.ChatMessageSourceType.Conference.ordinal());
        // ConferenceInvitation appended after MissedVoiceCall.
        assertEquals(SLChatEvent.ChatMessageType.MissedVoiceCall.ordinal() + 1,
                SLChatEvent.ChatMessageType.ConferenceInvitation.ordinal());
    }

    @Test
    public void conferenceChatterIdRoundTrips() {
        UUID session = UUID.randomUUID();
        ChatterID.ChatterIDConference id =
                ChatterID.INSTANCE.getConferenceChatterID(agent, session);
        assertEquals(ChatterID.ChatterType.Conference, id.getChatterType());
        assertEquals(session, id.getUuid());
        // Bundle round-trip.
        ChatterID fromBundle = ChatterID.INSTANCE.fromBundle(id.toBundle());
        assertEquals(id, fromBundle);
        // Database round-trip (persisted like a group chat).
        Chatter row = new Chatter(null);
        id.toDatabaseObject(row);
        assertEquals(ChatterID.ChatterType.Conference.ordinal(), row.getType());
        assertEquals(session, row.getUuid());
        assertEquals(id, ChatterID.INSTANCE.fromDatabaseObject(agent, row));
        // Not equal to a group chatter with the same uuid.
        assertFalse(id.equals(
                ChatterID.INSTANCE.getGroupChatterID(agent, session)));
    }

    @Test
    public void conferenceSourceRoundTrips() {
        UUID session = UUID.randomUUID();
        ChatMessageSourceConference source =
                new ChatMessageSourceConference(session, "Alice, Bob");
        ChatMessage row = new ChatMessage();
        source.serializeTo(row);
        ChatMessageSource loaded = ChatMessageSource.INSTANCE.loadFrom(row);
        assertTrue(loaded instanceof ChatMessageSourceConference);
        assertEquals(session, loaded.getUuid());
        assertEquals("Alice, Bob", ((ChatMessageSourceConference) loaded).name);
        assertEquals(ChatterID.INSTANCE.getConferenceChatterID(agent, session),
                loaded.getDefaultChatter(agent));
    }

    @Test
    public void tempSessionRekeysToRealOnStartReply() {
        UUID temp = UUID.randomUUID();
        UUID real = UUID.randomUUID();
        ConferenceSessions.noteCreateRequested(agent, temp, Arrays.asList(alice, bob));
        assertTrue(ConferenceSessions.isKnown(agent, temp));
        assertFalse(ConferenceSessions.get(agent, temp).joined);
        ConferenceSessions.Session session =
                ConferenceSessions.noteStartReply(agent, temp, real, true);
        assertNotNull(session);
        assertTrue(session.joined);
        assertFalse(ConferenceSessions.isKnown(agent, temp));
        assertTrue(ConferenceSessions.isKnown(agent, real));
        assertEquals(3, ConferenceSessions.roster(agent, real).size());
        // A group start reply (unknown temp) is not ours.
        assertNull(ConferenceSessions.noteStartReply(
                agent, UUID.randomUUID(), UUID.randomUUID(), true));
    }

    @Test
    public void inviteAcceptDeclineLeaveState() {
        UUID session = UUID.randomUUID();
        ConferenceSessions.noteInvite(agent, session, alice, "Alice's chat");
        ConferenceSessions.Session state = ConferenceSessions.get(agent, session);
        assertTrue(state.invitePending);
        assertFalse(state.joined);
        assertEquals("Alice's chat",
                ConferenceSessions.sessionName(agent, session));
        ConferenceSessions.noteAccepted(agent, session);
        assertFalse(state.invitePending);
        assertTrue(state.joined);
        assertTrue(ConferenceSessions.roster(agent, session).contains(agent));
        ConferenceSessions.noteLeft(agent, session);
        assertFalse(state.joined);

        UUID session2 = UUID.randomUUID();
        ConferenceSessions.noteInvite(agent, session2, bob, null);
        ConferenceSessions.noteDeclined(agent, session2);
        assertFalse(ConferenceSessions.get(agent, session2).invitePending);
        assertFalse(ConferenceSessions.get(agent, session2).joined);
    }

    @Test
    public void rosterBaseAndUpdateParsing() {
        // agent_info map shape (llspeakers setSpeakers).
        LLSDMap base = new LLSDMap(new LLSDMap.LLSDMapEntry("agent_info",
                new LLSDMap(
                        new LLSDMap.LLSDMapEntry(alice.toString(), new LLSDMap()),
                        new LLSDMap.LLSDMapEntry(bob.toString(), new LLSDMap()))));
        Set<UUID> agents = ConferenceSessions.parseRosterBase(base);
        assertEquals(2, agents.size());
        assertTrue(agents.contains(alice) && agents.contains(bob));
        // Legacy agents array shape.
        LLSDArray array = new LLSDArray();
        array.add(new LLSDUUID(alice));
        LLSDMap legacyBase = new LLSDMap(
                new LLSDMap.LLSDMapEntry("agents", array));
        assertEquals(Collections.singleton(alice),
                ConferenceSessions.parseRosterBase(legacyBase));

        // agent_updates transition shape (updateSpeakers).
        LLSDMap update = new LLSDMap(new LLSDMap.LLSDMapEntry("agent_updates",
                new LLSDMap(
                        new LLSDMap.LLSDMapEntry(alice.toString(),
                                new LLSDMap(new LLSDMap.LLSDMapEntry(
                                        "transition", new LLSDString("ENTER")))),
                        new LLSDMap.LLSDMapEntry(bob.toString(),
                                new LLSDMap(new LLSDMap.LLSDMapEntry(
                                        "transition", new LLSDString("LEAVE")))))));
        Map<UUID, Boolean> transitions = ConferenceSessions.parseRosterUpdate(update);
        assertEquals(Boolean.TRUE, transitions.get(alice));
        assertEquals(Boolean.FALSE, transitions.get(bob));
        // Legacy updates map shape.
        LLSDMap legacyUpdate = new LLSDMap(new LLSDMap.LLSDMapEntry("updates",
                new LLSDMap(new LLSDMap.LLSDMapEntry(
                        alice.toString(), new LLSDString("LEAVE")))));
        assertEquals(Boolean.FALSE,
                ConferenceSessions.parseRosterUpdate(legacyUpdate).get(alice));

        // Applied to the registry.
        UUID session = UUID.randomUUID();
        ConferenceSessions.applyRosterBase(agent, session, base);
        assertEquals(2, ConferenceSessions.roster(agent, session).size());
        ConferenceSessions.applyRosterUpdate(agent, session, update);
        List<UUID> roster = ConferenceSessions.roster(agent, session);
        assertTrue(roster.contains(alice));
        assertFalse(roster.contains(bob));
    }

    @Test
    public void chatSessionRequestBodyShapes() throws Exception {
        UUID temp = UUID.randomUUID();
        LLSDNode start = ConferenceSessions.startConferenceBody(
                temp, Arrays.asList(alice, bob), "webrtc");
        assertEquals("start conference", start.byKey("method").asString());
        assertEquals(temp, start.byKey("session-id").asUUID());
        assertEquals(2, start.byKey("params").getCount());
        assertEquals(alice, start.byKey("params").byIndex(0).asUUID());
        assertEquals("webrtc",
                start.byKey("alt_params").byKey("voice_server_type").asString());

        LLSDNode invite = ConferenceSessions.inviteBody(temp,
                Collections.singletonList(alice));
        assertEquals("invite", invite.byKey("method").asString());
        assertEquals(temp, invite.byKey("session-id").asUUID());
        assertEquals(1, invite.byKey("params").getCount());

        assertEquals("accept invitation",
                ConferenceSessions.acceptBody(temp).byKey("method").asString());
        assertEquals("decline invitation",
                ConferenceSessions.declineBody(temp).byKey("method").asString());
    }

    @Test
    public void displayNameBuilding() {
        assertEquals("My chat", ConferenceSessions.buildDisplayName(
                "My chat", Arrays.asList("Alice", "Bob")));
        assertEquals("Alice, Bob", ConferenceSessions.buildDisplayName(
                null, Arrays.asList("Alice", "Bob")));
        assertEquals("Alice", ConferenceSessions.buildDisplayName(
                "  ", Collections.singletonList("Alice")));
        assertEquals("Conference chat", ConferenceSessions.buildDisplayName(
                null, Collections.<String>emptyList()));
    }

    @Test
    public void wiringSourcePinning() throws Exception {
        String circuit = source(
                "app/src/main/java/com/lumiyaviewer/lumiya/slproto/SLAgentCircuit.java");
        // Leave is dialog 18; send is dialog 17; no dialog-15
        // session start on the conference send path.
        assertTrue(circuit.contains("leaveConferenceChat"));
        assertTrue(circuit.contains("MessageBlock_Field.Dialog = 18"));
        assertTrue(circuit.contains("SendConferenceInstantMessage"));
        assertTrue(circuit.contains("startConferenceChat"));
        assertTrue(circuit.contains("acceptConferenceInvitation"));
        assertTrue(circuit.contains("declineConferenceInvitation"));
        assertTrue(circuit.contains("HandleChatterBoxSessionAgentListUpdates"));
        assertTrue(circuit.contains("SLChatConferenceInvitationEvent"));
        String chatFragment = source(
                "app/src/main/java/com/lumiyaviewer/lumiya/ui/chat/ChatFragment.java");
        assertTrue(chatFragment.contains("980001"));
        assertTrue(chatFragment.contains("Add person to chat"));
        assertTrue(chatFragment.contains("Leave group chat"));
        String active = source(
                "app/src/main/java/com/lumiyaviewer/lumiya/ui/chat/contacts/ActiveChattersFragment.java");
        assertTrue(active.contains("New group chat"));
    }
}
