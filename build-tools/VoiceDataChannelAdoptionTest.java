import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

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
 * BUILD 8.5-DIAG rig proof: the data-channel ownership fix.
 *
 * Desk verdict (voice-parity-audit.md round 2 + the 8.5 desk
 * census): the reference's data channel is DELIVERED by the
 * llwebrtc library -- OnDataChannelReady stores it, registers
 * the connection as its data observer, gates sendJoin on it,
 * and every sendData writes to it; the client never creates a
 * channel. Phoenix created its own (label "voice",
 * negotiated=true, id=0) and its PeerConnection.Observer
 * .onDataChannel was an empty stub, so a server-delivered
 * channel was ignored. Log _39 killed the wrong-channel
 * branch (derivation=estate-by-equality, correct channel,
 * join sent, server silent, RTP 0) -- ownership is the
 * surviving candidate.
 *
 * These tests drive the REAL production seams: the peer
 * connection observer's onDataChannel (the delivery callback),
 * the adopted channel's registered observer, sendJoin /
 * sendMuteUser / sendUserVolume (the outbound funnel), and
 * onDataChannelMessage via the adopted observer (the inbound
 * funnel). The channels are FakeDataChannel subclasses of the
 * bundled org.webrtc.DataChannel with every native-backed
 * method overridden, so no native call is ever made.
 *
 * Asserted:
 *   - delivery adopts: observer registered on the delivered
 *     channel and the channel stored;
 *   - outbound traffic rides the adopted channel once it is
 *     open (join, mute, user-volume); before adoption (or
 *     before the adopted channel opens) the locally created
 *     channel carries it;
 *   - adoption completing after CONNECTED re-sends the join on
 *     the adopted channel;
 *   - an inbound message on the adopted channel reaches the
 *     participant dispatch (listener join event);
 *   - with no delivery at all, the pre-8.5 fallback behaviour
 *     is preserved exactly (join on the self-created channel).
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, manifest = Config.NONE)
public class VoiceDataChannelAdoptionTest {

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

    /** A DataChannel with no native side: state is settable,
     *  sends are recorded, the registered observer is captured. */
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

        boolean sentContaining(String substr) {
            for (String s : sent) {
                if (s.contains(substr)) {
                    return true;
                }
            }
            return false;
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

    @Test
    public void adoptionRegistersObserverAndStoresChannel() throws Exception {
        WebRTCVoiceConnection conn = newConnection(new RecordingListener());
        FakeDataChannel delivered = new FakeDataChannel("server-voice", 7);

        pcObserver(conn).onDataChannel(delivered);

        assertNotNull("adoption must register the observer on the delivered channel",
                delivered.observer);
        assertTrue("the delivered channel must be stored",
                getField(conn, "serverDataChannel") == delivered);
    }

    @Test
    public void trafficRidesAdoptedChannelOnceOpen() throws Exception {
        WebRTCVoiceConnection conn = newConnection(new RecordingListener());
        FakeDataChannel self = new FakeDataChannel("voice", 0);
        self.fakeState = DataChannel.State.OPEN;
        setField(conn, "dataChannel", self);

        // Pre-adoption: the locally created channel carries the
        // join on the self channel (the pre-8.5 behaviour).
        conn.sendJoin();
        assertTrue(self.sentContaining("{\"j\":{\"p\":true}}"));

        // Delivered but not yet open: traffic still rides self.
        FakeDataChannel adopted = new FakeDataChannel("server-voice", 7);
        pcObserver(conn).onDataChannel(adopted);
        conn.sendUserVolume(UUID.randomUUID(), 0.5f);
        assertTrue(self.sentContaining("\"ug\""));
        assertEquals(0, adopted.sent.size());

        // Adopted opens: join, mute and volume now ride it.
        adopted.fireOpen();
        conn.sendJoin();
        assertTrue(adopted.sentContaining("{\"j\":{\"p\":true}}"));
        UUID other = UUID.randomUUID();
        conn.sendMuteUser(other, true);
        assertTrue(adopted.sentContaining("\"m\""));
        conn.sendUserVolume(other, 0.5f);
        assertTrue(adopted.sentContaining("\"ug\""));
        assertTrue(adopted.sentContaining(":100"));
    }

    @Test
    public void adoptionAfterConnectedRejoinsOnAdopted() throws Exception {
        WebRTCVoiceConnection conn = newConnection(new RecordingListener());
        FakeDataChannel self = new FakeDataChannel("voice", 0);
        self.fakeState = DataChannel.State.OPEN;
        setField(conn, "dataChannel", self);
        conn.setState(VoiceConnectionState.CONNECTED);
        conn.sendJoin();
        assertEquals(1, self.sent.size());

        FakeDataChannel adopted = new FakeDataChannel("server-voice", 7);
        pcObserver(conn).onDataChannel(adopted);
        adopted.fireOpen();

        assertTrue("the join must be re-sent on the adopted channel once it opens",
                adopted.sentContaining("{\"j\":{\"p\":true}}"));
        assertEquals("the fallback channel must not receive a second join",
                1, self.sent.size());
    }

    @Test
    public void inboundOnAdoptedReachesParticipantDispatch() throws Exception {
        RecordingListener listener = new RecordingListener();
        WebRTCVoiceConnection conn = newConnection(listener);
        FakeDataChannel adopted = new FakeDataChannel("server-voice", 7);
        adopted.fakeState = DataChannel.State.OPEN;
        pcObserver(conn).onDataChannel(adopted);
        assertNotNull(adopted.observer);

        UUID other = UUID.randomUUID();
        String msg = "{\"" + other + "\":{\"j\":{\"p\":true}}}";
        adopted.fireMessage(msg);

        assertEquals("the participant dispatch must see the adopted channel's message",
                1, listener.joined.size());
        assertEquals(other, listener.joined.get(0));
        adopted.fireMessage("{\"" + other + "\":{\"p\":64,\"v\":true}}");
        assertEquals("second message does not re-join", 1, listener.joined.size());
    }

    @Test
    public void noDeliveryPreservesFallback() throws Exception {
        WebRTCVoiceConnection conn = newConnection(new RecordingListener());
        FakeDataChannel self = new FakeDataChannel("voice", 0);
        self.fakeState = DataChannel.State.OPEN;
        setField(conn, "dataChannel", self);

        conn.sendJoin();

        assertEquals(1, self.sent.size());
        assertTrue(self.sentContaining("{\"j\":{\"p\":true}}"));
        assertNull(getField(conn, "serverDataChannel"));
    }
}
