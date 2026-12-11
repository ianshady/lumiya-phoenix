import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.lumiyaviewer.lumiya.voice.common.model.Voice3DPosition;
import com.lumiyaviewer.lumiya.voice.common.model.Voice3DVector;
import com.lumiyaviewer.lumiya.voice.webrtc.VoiceConnectionListener;
import com.lumiyaviewer.lumiya.voice.webrtc.VoiceConnectionState;
import com.lumiyaviewer.lumiya.voice.webrtc.WebRTCVoiceConnection;
import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.webrtc.DataChannel;
import org.webrtc.PeerConnection;
import org.webrtc.PeerConnectionFactory;
import sun.misc.Unsafe;

/**
 * BUILD 8.8-DIAG rig proof: voice round 4 -- the listener
 * never gets established.
 *
 * Desk verdict (voice-parity-audit.md round 4): the post-join
 * send ROUTING in 8.7 is clean -- every send funnels through
 * sendDataChannelMessage -> sendChannel(), the current route.
 * The fault is cadence/coupling. The reference, on the
 * delivered channel, sends the join and then a FORCED position
 * update (llvoicewebrtc.cpp :3298-3304); the position payload
 * carries "lp", the listener position the server computes the
 * per-listener mix from (:1383-1389). Phoenix's one guaranteed
 * position send fires at the CONNECTED transition -- in the
 * 8.7 sequence that was the fallback, ~60 ms BEFORE delivery,
 * on the self route -- and adoption re-sent only the join, so
 * a stationary avatar's delivered channel could carry a bare
 * join all session: registered (own-entry "V") but never a
 * listener (no roster, no p/v, RTP 0; log _43). The timing
 * census also convicted the 8.7 gate: delivery follows the
 * self-channel join by 50-57 ms in 4/4 sessions, so readiness
 * no longer waits for delivery (VoiceOfferShapeTest grades the
 * gate/marker), and adoption re-runs join + cached position.
 *
 * These tests drive the REAL production seams with the
 * Adoption test's FakeDataChannel pattern and assert:
 *   - a position sent pre-adoption lands on self, is cached,
 *     and adoption re-sends join THEN position, in that order,
 *     on the adopted channel; self receives nothing more;
 *   - a position sent after adoption lands on adopted;
 *   - inbound roster messages grow the participant roster.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, manifest = Config.NONE)
public class VoiceListenerEstablishTest {

    private static Object getField(Object target, String name) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(target);
    }

    private static void setField(Object target, String name, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        f.set(target, value);
    }

    private static Unsafe unsafe() throws Exception {
        Field f = Unsafe.class.getDeclaredField("theUnsafe");
        f.setAccessible(true);
        return (Unsafe) f.get(null);
    }

    /** The Adoption test's fake: settable state, recorded
     *  sends, captured observer, no native side. */
    private static final class FakeDataChannel extends DataChannel {
        State fakeState = State.CONNECTING;
        Observer observer;
        final List<String> sent = new ArrayList<>();
        private final String fakeLabel;
        private final int fakeId;

        FakeDataChannel(String label, int id) {
            super(0L);
            this.fakeLabel = label;
            this.fakeId = id;
        }

        @Override
        public void registerObserver(Observer o) {
            this.observer = o;
        }

        @Override
        public void unregisterObserver() {
            this.observer = null;
        }

        @Override
        public String label() {
            return fakeLabel;
        }

        @Override
        public int id() {
            return fakeId;
        }

        @Override
        public State state() {
            return fakeState;
        }

        @Override
        public boolean send(Buffer buffer) {
            byte[] b = new byte[buffer.data.remaining()];
            buffer.data.get(b);
            sent.add(new String(b, StandardCharsets.UTF_8));
            return true;
        }

        @Override
        public void close() {
            fakeState = State.CLOSED;
        }

        @Override
        public void dispose() {
        }

        void fireOpen() {
            fakeState = State.OPEN;
            if (observer != null) {
                observer.onStateChange();
            }
        }

        void fireMessage(String json) {
            if (observer != null) {
                observer.onMessage(new Buffer(
                        ByteBuffer.wrap(json.getBytes(StandardCharsets.UTF_8)), false));
            }
        }
    }

    private static final class RecordingListener implements VoiceConnectionListener {
        final List<UUID> joined = new ArrayList<>();

        @Override
        public void onParticipantJoined(WebRTCVoiceConnection connection, UUID participantId) {
            joined.add(participantId);
        }

        @Override
        public void onParticipantLeft(WebRTCVoiceConnection connection, UUID participantId) {
        }

        @Override
        public void onParticipantSpeaking(WebRTCVoiceConnection connection, UUID participantId,
                boolean isSpeaking, float energy) {
        }

        @Override
        public void onStateChanged(WebRTCVoiceConnection connection, VoiceConnectionState state) {
        }
    }

    private WebRTCVoiceConnection newConnection(VoiceConnectionListener listener) throws Exception {
        PeerConnectionFactory factory =
                (PeerConnectionFactory) unsafe().allocateInstance(PeerConnectionFactory.class);
        return new WebRTCVoiceConnection(factory, null,
                "http://127.0.0.1:1/provision", "http://127.0.0.1:1/signaling",
                null, "local", Integer.valueOf(42), true, listener);
    }

    private static PeerConnection.Observer pcObserver(WebRTCVoiceConnection conn) throws Exception {
        return (PeerConnection.Observer) getField(conn, "peerConnectionObserver");
    }

    private static Voice3DPosition position() {
        return new Voice3DPosition(
                new Voice3DVector(100.0f, 200.0f, 30.0f),
                new Voice3DVector(0.0f, 0.0f, 0.0f),
                new Voice3DVector(0.0f, 1.0f, 0.0f),
                new Voice3DVector(0.0f, 0.0f, 1.0f),
                new Voice3DVector(-1.0f, 0.0f, 0.0f));
    }

    private static boolean sentContaining(FakeDataChannel dc, String substr) {
        for (String s : dc.sent) {
            if (s.contains(substr)) {
                return true;
            }
        }
        return false;
    }

    @Test
    public void adoptionResendsJoinThenCachedPositionInOrder() throws Exception {
        WebRTCVoiceConnection conn = newConnection(new RecordingListener());
        FakeDataChannel self = new FakeDataChannel("voice", 0);
        self.fakeState = DataChannel.State.OPEN;
        setField(conn, "dataChannel", self);
        conn.setState(VoiceConnectionState.CONNECTED);

        // The pre-adoption sequence (the 8.8 readiness shape):
        // join, then the guaranteed position send -- both ride
        // self, and the position is cached by the connection.
        conn.sendJoin();
        conn.sendPositionUpdate(position());
        assertEquals(2, self.sent.size());
        assertTrue(self.sent.get(0).contains("\"j\""));
        assertTrue(self.sent.get(1).contains("\"lp\""));

        // Delivery + adoption: the reference's post-join
        // sequence re-runs on the adopted channel -- join first,
        // then the position -- and self receives nothing more.
        FakeDataChannel adopted = new FakeDataChannel("JanusDataChannel", 2);
        pcObserver(conn).onDataChannel(adopted);
        adopted.fireOpen();

        assertEquals("adopted must receive join then position; got " + adopted.sent,
                2, adopted.sent.size());
        assertTrue("first the join", adopted.sent.get(0).contains("\"j\""));
        assertTrue("then the cached position (with lp)",
                adopted.sent.get(1).contains("\"lp\""));
        assertEquals("self must receive nothing after adoption", 2, self.sent.size());
    }

    @Test
    public void adoptionWithoutCachedPositionResendsJoinOnly() throws Exception {
        WebRTCVoiceConnection conn = newConnection(new RecordingListener());
        FakeDataChannel self = new FakeDataChannel("voice", 0);
        self.fakeState = DataChannel.State.OPEN;
        setField(conn, "dataChannel", self);
        conn.setState(VoiceConnectionState.CONNECTED);
        conn.sendJoin();

        FakeDataChannel adopted = new FakeDataChannel("JanusDataChannel", 2);
        pcObserver(conn).onDataChannel(adopted);
        adopted.fireOpen();

        assertEquals(1, adopted.sent.size());
        assertTrue(adopted.sent.get(0).contains("\"j\""));
    }

    @Test
    public void sendsAfterAdoptionLandOnAdopted() throws Exception {
        WebRTCVoiceConnection conn = newConnection(new RecordingListener());
        FakeDataChannel self = new FakeDataChannel("voice", 0);
        self.fakeState = DataChannel.State.OPEN;
        setField(conn, "dataChannel", self);
        conn.setState(VoiceConnectionState.CONNECTED);

        FakeDataChannel adopted = new FakeDataChannel("JanusDataChannel", 2);
        pcObserver(conn).onDataChannel(adopted);
        adopted.fireOpen();
        int selfCount = self.sent.size();
        int adoptedCount = adopted.sent.size();

        // A movement-driven position send after adoption (the
        // brief's "issued before adoption and repeated after"
        // case is covered above; this is the repeat).
        conn.sendPositionUpdate(position());
        assertEquals(selfCount, self.sent.size());
        assertEquals(adoptedCount + 1, adopted.sent.size());
        assertTrue(sentContaining(adopted, "\"lp\""));

        UUID other = UUID.randomUUID();
        conn.sendMuteUser(other, true);
        conn.sendUserVolume(other, 0.5f);
        assertTrue(sentContaining(adopted, "\"m\""));
        assertTrue(sentContaining(adopted, "\"ug\""));
        assertEquals(selfCount, self.sent.size());
    }

    @Test
    public void inboundRosterGrowth() throws Exception {
        RecordingListener listener = new RecordingListener();
        WebRTCVoiceConnection conn = newConnection(listener);
        FakeDataChannel adopted = new FakeDataChannel("JanusDataChannel", 2);
        adopted.fakeState = DataChannel.State.OPEN;
        pcObserver(conn).onDataChannel(adopted);

        UUID own = UUID.randomUUID();
        UUID other = UUID.randomUUID();
        UUID third = UUID.randomUUID();

        // 1: the own entry (the registration response) is not
        // a roster entry (it carries "V", not "j").
        adopted.fireMessage("{\"" + own + "\":{\"V\":\"1.3.2-test\"}}");
        assertEquals(0, listener.joined.size());

        // 2: a roster entry for another participant.
        adopted.fireMessage("{\"" + other + "\":{\"j\":{\"p\":true}}}");
        assertEquals(1, listener.joined.size());

        // 3: a speaking update for the same participant does
        // not grow the roster.
        adopted.fireMessage("{\"" + other + "\":{\"p\":96,\"v\":true}}");
        assertEquals(1, listener.joined.size());

        // 4: a second participant joins -- the roster grows.
        adopted.fireMessage("{\"" + third + "\":{\"j\":{\"p\":true}}}");
        assertEquals(2, listener.joined.size());
    }
}
