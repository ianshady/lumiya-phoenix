import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.os.Looper;
import com.lumiyaviewer.lumiya.voice.webrtc.VoiceConnectionListener;
import com.lumiyaviewer.lumiya.voice.webrtc.VoiceConnectionState;
import com.lumiyaviewer.lumiya.voice.webrtc.WebRTCVoiceConnection;
import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.webrtc.DataChannel;
import org.webrtc.PeerConnection;
import org.webrtc.PeerConnectionFactory;
import sun.misc.Unsafe;

/**
 * BUILD 8.7-DIAG rig proof: voice round 3 -- the offer shape.
 *
 * Desk verdict (voice-parity-audit.md round 3): pre-8.7 Phoenix
 * created its data channel negotiated=true, id=0 BEFORE
 * createOffer, so the offer SDP declared the channel in-band
 * via a=dcmap:0 label="voice" -- terms the SL provision
 * protocol never negotiates out-of-band -- and the server
 * neither delivered its own channel nor read Phoenix's in six
 * 8.5 device sessions (log _42: zero dcserver lines, joins on
 * channel=self, zero server messages, zero inbound RTP, no
 * Firestorm voice indicator). The reference's channel is
 * DELIVERED (OnDataChannelReady); its client creates none.
 *
 * The fix keeps a local channel object before the offer (with
 * no channel at offer time libwebrtc emits no m=application
 * section at all and, per RFC 3264, the answer cannot add one)
 * but creates it IN-BAND (negotiated=false, id unset), so the
 * offer carries only the bare application section with no
 * dcmap. The join then waits for the delivered channel (the
 * reference's VOICE_STATE_WAIT_FOR_DATA_CHANNEL gate), with a
 * bounded no-delivery fallback onto the local channel.
 *
 * BUILD 8.8-DIAG (voice round 4) supersedes the gate and the
 * fallback semantics graded below: log _43 showed delivery
 * follows the self-channel join by ~50 ms (four of four
 * sessions), so the 8.7 wait was dead air and the fallback's
 * join the actual prod. Readiness is either-channel-open
 * again, and the timer is a no-delivery marker only.
 * The Init test is unchanged; the gate and
 * fallback tests below grade the 8.8 shape.
 *
 * connect() itself cannot run in the rig (native factory), and
 * the offer SDP text is produced inside libwebrtc, so the rig
 * grades the seams it can reach: the Init the offer is built
 * from, the join-route gate, and
 * the fallback timing/arming. Adoption-then-join ordering is
 * covered by VoiceDataChannelAdoptionTest, which stays green.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, manifest = Config.NONE)
public class VoiceOfferShapeTest {

    /** The application section a pre-8.7 offer carries: the
     *  negotiated channel declared in-band via dcmap. */
    private static final String OFFER_PRE87 =
            "v=0\r\n"
            + "o=- 4611733055431691336 2 IN IP4 127.0.0.1\r\n"
            + "s=-\r\n"
            + "t=0 0\r\n"
            + "a=group:BUNDLE 0 1\r\n"
            + "m=audio 9 UDP/TLS/RTP/SAVPF 111\r\n"
            + "c=IN IP4 0.0.0.0\r\n"
            + "a=rtpmap:111 opus/48000/2\r\n"
            + "a=mid:0\r\n"
            + "m=application 9 UDP/DTLS/SCTP webrtc-datachannel\r\n"
            + "c=IN IP4 0.0.0.0\r\n"
            + "a=ice-ufrag:AbCd\r\n"
            + "a=ice-pwd:efghijklmnopqrstuvwx\r\n"
            + "a=fingerprint:sha-256 AA:BB:CC\r\n"
            + "a=setup:actpass\r\n"
            + "a=mid:1\r\n"
            + "a=sctp-port:5000\r\n"
            + "a=max-message-size:262144\r\n"
            + "a=dcmap:0 label=\"voice\"\r\n";

    /** The application section an 8.7 offer carries: the bare
     *  section of an in-band (DCEP) channel -- no dcmap. */
    private static final String OFFER_87 =
            "v=0\r\n"
            + "o=- 4611733055431691336 2 IN IP4 127.0.0.1\r\n"
            + "s=-\r\n"
            + "t=0 0\r\n"
            + "a=group:BUNDLE 0 1\r\n"
            + "m=audio 9 UDP/TLS/RTP/SAVPF 111\r\n"
            + "c=IN IP4 0.0.0.0\r\n"
            + "a=rtpmap:111 opus/48000/2\r\n"
            + "a=mid:0\r\n"
            + "m=application 9 UDP/DTLS/SCTP webrtc-datachannel\r\n"
            + "c=IN IP4 0.0.0.0\r\n"
            + "a=ice-ufrag:AbCd\r\n"
            + "a=ice-pwd:efghijklmnopqrstuvwx\r\n"
            + "a=fingerprint:sha-256 AA:BB:CC\r\n"
            + "a=setup:actpass\r\n"
            + "a=mid:1\r\n"
            + "a=sctp-port:5000\r\n"
            + "a=max-message-size:262144\r\n";

    private static final String OFFER_NO_APP =
            "v=0\r\n"
            + "o=- 4611733055431691336 2 IN IP4 127.0.0.1\r\n"
            + "s=-\r\n"
            + "t=0 0\r\n"
            + "m=audio 9 UDP/TLS/RTP/SAVPF 111\r\n"
            + "c=IN IP4 0.0.0.0\r\n"
            + "a=rtpmap:111 opus/48000/2\r\n";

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

    /** A DataChannel with no native side (the Adoption test's
     *  fake pattern): settable state, recorded sends, captured
     *  observer. */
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
    }

    private static final class RecordingListener implements VoiceConnectionListener {
        @Override
        public void onParticipantJoined(WebRTCVoiceConnection connection, UUID participantId) {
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

    private WebRTCVoiceConnection newConnection() throws Exception {
        PeerConnectionFactory factory =
                (PeerConnectionFactory) unsafe().allocateInstance(PeerConnectionFactory.class);
        return new WebRTCVoiceConnection(factory, null,
                "http://127.0.0.1:1/provision", "http://127.0.0.1:1/signaling",
                null, "local", Integer.valueOf(42), true, new RecordingListener());
    }

    private static PeerConnection.Observer pcObserver(WebRTCVoiceConnection conn) throws Exception {
        return (PeerConnection.Observer) getField(conn, "peerConnectionObserver");
    }

    // ---- the offer's channel terms ------------------------------

    @Test
    public void localChannelInitIsInBandNotNegotiated() {
        DataChannel.Init init = WebRTCVoiceConnection.buildLocalChannelInit();
        assertFalse("the local channel must NOT be negotiated: a negotiated "
                + "channel is what put a=dcmap in the pre-8.7 offer",
                init.negotiated);
        assertTrue("the local channel stays ordered (pre-8.7 behaviour)",
                init.ordered);
        assertEquals("the stream id must stay unset for an in-band channel",
                -1, init.id);
    }

    // ---- the join gate ------------------------------------------

    @Test
    public void routeReadyTruthTable() {
        // 8.8 shape (round 4): either channel open completes
        // readiness. The delivered channel opening completes it
        // (the reference's route); the local channel opening
        // completes it too -- its join is what prods delivery
        // (~50 ms on device, log _43), so the 8.7 rule (local
        // open counts only after the fallback) is gone.
        assertTrue(WebRTCVoiceConnection.isRouteReady(true, false));
        assertTrue(WebRTCVoiceConnection.isRouteReady(true, true));
        assertTrue(WebRTCVoiceConnection.isRouteReady(false, true));
        // Nothing open is never ready.
        assertFalse(WebRTCVoiceConnection.isRouteReady(false, false));
    }

    // ---- the fallback -------------------------------------------

    @Test
    public void fallbackFiresOnlyAfterBoundWithNoDelivery() throws Exception {
        WebRTCVoiceConnection conn = newConnection();
        conn.setState(VoiceConnectionState.WAITING_FOR_DATA_CHANNEL);
        conn.armDataChannelFallback();
        // Arming twice must not double-post.
        conn.armDataChannelFallback();

        shadowOf(Looper.getMainLooper()).idleFor(9_999L, TimeUnit.MILLISECONDS);
        assertFalse("no fallback before the bound",
                conn.isDataChannelFallbackFired());

        shadowOf(Looper.getMainLooper()).idleFor(2L, TimeUnit.MILLISECONDS);
        assertTrue("the fallback fires at the bound",
                conn.isDataChannelFallbackFired());

        // A fired fallback never re-fires.
        conn.armDataChannelFallback();
        shadowOf(Looper.getMainLooper()).idleFor(30L, TimeUnit.SECONDS);
        assertTrue(conn.isDataChannelFallbackFired());
    }

    @Test
    public void fallbackDoesNotFireWhenAdoptedChannelOpens() throws Exception {
        WebRTCVoiceConnection conn = newConnection();
        conn.setState(VoiceConnectionState.WAITING_FOR_DATA_CHANNEL);
        conn.armDataChannelFallback();

        FakeDataChannel delivered = new FakeDataChannel("server-voice", 7);
        pcObserver(conn).onDataChannel(delivered);
        delivered.fireOpen();

        shadowOf(Looper.getMainLooper()).idleFor(30L, TimeUnit.SECONDS);
        assertFalse("delivery inside the window must disarm the fallback",
                conn.isDataChannelFallbackFired());
    }

    @Test
    public void fallbackDoesNotFireWhenDeliveredOrDead() throws Exception {
        // Connected WITH the adopted channel open (delivery
        // happened): a stray timeout is a no-op -- there is no
        // no-delivery to mark.
        WebRTCVoiceConnection connected = newConnection();
        FakeDataChannel delivered = new FakeDataChannel("server-voice", 7);
        delivered.fakeState = DataChannel.State.OPEN;
        pcObserver(connected).onDataChannel(delivered);
        connected.setState(VoiceConnectionState.CONNECTED);
        connected.onDataChannelFallbackTimeout();
        assertFalse(connected.isDataChannelFallbackFired());

        // Never entered the wait: arming is a no-op, and a stray
        // timeout on a dead (IDLE) connection stages nothing.
        WebRTCVoiceConnection idle = newConnection();
        idle.armDataChannelFallback();
        idle.onDataChannelFallbackTimeout();
        shadowOf(Looper.getMainLooper()).idleFor(30L, TimeUnit.SECONDS);
        assertFalse(idle.isDataChannelFallbackFired());
    }

    @Test
    public void fallbackFiresOnConnectedSessionWithoutDelivery() throws Exception {
        // 8.8 shape: the normal no-delivery case is a CONNECTED
        // session riding the local channel (readiness no longer
        // waits). The timeout only marks the fallback: it sends
        // nothing and changes no state.
        WebRTCVoiceConnection conn = newConnection();
        FakeDataChannel self = new FakeDataChannel("voice", 0);
        self.fakeState = DataChannel.State.OPEN;
        setField(conn, "dataChannel", self);
        conn.setState(VoiceConnectionState.CONNECTED);

        conn.onDataChannelFallbackTimeout();

        assertTrue("the no-delivery fallback must fire",
                conn.isDataChannelFallbackFired());
        assertTrue(conn.isDataChannelFallbackFired());
        assertEquals("the fallback must not send anything", 0, self.sent.size());
        assertEquals("the fallback must not change state",
                VoiceConnectionState.CONNECTED, conn.getState());
    }

    @Test
    public void disconnectCancelsArmedFallback() throws Exception {
        WebRTCVoiceConnection conn = newConnection();
        conn.setState(VoiceConnectionState.WAITING_FOR_DATA_CHANNEL);
        conn.armDataChannelFallback();
        conn.disconnect();

        shadowOf(Looper.getMainLooper()).idleFor(30L, TimeUnit.SECONDS);
        assertFalse(conn.isDataChannelFallbackFired());
    }
}
