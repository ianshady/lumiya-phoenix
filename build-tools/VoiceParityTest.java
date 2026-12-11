import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import android.widget.Button;
import com.google.common.collect.BiMap;
import com.lumiyaviewer.lumiya.GlobalOptions;
import com.lumiyaviewer.lumiya.GridConnectionService;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.SLCircuitInfo;
import com.lumiyaviewer.lumiya.slproto.SLGridConnection;
import com.lumiyaviewer.lumiya.slproto.auth.SLAuthReply;
import com.lumiyaviewer.lumiya.slproto.caps.SLCaps;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDArray;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDBoolean;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDMap;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDString;
import com.lumiyaviewer.lumiya.slproto.modules.voice.SLVoice;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.render.WorldViewActivity;
import com.lumiyaviewer.lumiya.voice.common.model.VoiceChannelInfo;
import com.lumiyaviewer.lumiya.voice.webrtc.VoiceConnectionListener;
import com.lumiyaviewer.lumiya.voice.webrtc.VoiceConnectionState;
import com.lumiyaviewer.lumiya.voice.webrtc.WebRTCVoiceClient;
import com.lumiyaviewer.lumiya.voice.webrtc.WebRTCVoiceConnection;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;
import org.webrtc.IceCandidate;
import org.webrtc.PeerConnection;
import sun.misc.Unsafe;

/**
 * BUILD 7.9 rig proof (voice-parity-audit.md ranks 1-6): the
 * Firestorm-parity voice fixes on the published 7.8 base.
 *
 * The headline defect (audit SS1): the reference viewer runs a
 * ~100 ms auto-join loop (llvoicewebrtc.cpp voiceConnectionCoro)
 * that keeps the agent joined to the current parcel's spatial
 * voice channel; Phoenix had no driver at all -- its
 * nearbyVoiceChatRequest was invoked only from two manual UI
 * buttons -- so with voice on and logged in (build 7.0's bridge),
 * the parcel channel was never joined and nothing was heard. Five
 * more convicted divergences sat behind it: the parcel local ID
 * string-parsed out of the channel URI (null for estate channels),
 * an empty ICE server list plus a trickle body in a shape the
 * server does not recognise (candidates as a JSON string, completed
 * as the string "true", response discarded), the {"j":true} join
 * message the server does not recognise as a join, voiceLoginInfo
 * never cleared so an off->on toggle killed voice until relog, and
 * a participant-message parser matching a shape the server never
 * sends.
 *
 * This suite drives the real SLVoice / WebRTCVoiceClient /
 * GridConnectionService.VoiceListenerBridge graph the same way
 * VoiceBridgeTest does, and asserts the new behaviour:
 *   (a) the auto-join driver: parcel known + voice enabled + login
 *       complete => the parcel channel is joined (registered with
 *       the client) exactly once; a parcel change leaves the old
 *       channel and joins the new one; an estate channel_uri joins
 *       the estate channel; an empty channel_uri leaves; disable
 *       clears voiceLoginInfo and the driver's join record;
 *       re-enable rebuilds voiceLoginInfo (the startVoice gate
 *       re-opens) and a fresh login rejoins;
 *   (b) channel construction: forParcel carries the known local ID
 *       on the info object, and SLVoice's production parcel-result
 *       path threads its requested parcel ID -- NOT a value parsed
 *       from the URI (proven by feeding a URI whose suffix
 *       disagrees with the requested ID);
 *   (c) the trickle body: a true LLSD array of candidate maps and
 *       a boolean completed, asserted structurally;
 *   (d) the join messages, byte-exact: {"j":{"p":true}} primary,
 *       {"j":{}} otherwise; per-user gain as the reference's int
 *       scaling (volume * 200);
 *   (e) a reference-format participant message (top-level keyed by
 *       participant UUID, j/p/v/m/l fields) parses to join /
 *       speaking (power 64 -> energy 0.5) / muted / leave events.
 *
 * As in VoiceBridgeTest, connectChannel itself no-ops in the rig
 * (no PeerConnectionFactory on the host JVM); addChannel
 * registration is the observable join invocation, and the driver's
 * own requestedSpatialChannel record is asserted alongside.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, manifest = Config.NONE)
public class VoiceParityTest {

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

    private static SLAuthReply fakeAuthReply(UUID agentId) throws Exception {
        SLAuthReply auth = (SLAuthReply) unsafe().allocateInstance(SLAuthReply.class);
        auth.agentID = agentId;
        auth.sessionID = UUID.randomUUID();
        auth.simAddress = "127.0.0.1";
        auth.simPort = 9000;
        auth.isTemporary = false;
        auth.inventoryRoot = UUID.randomUUID();
        return auth;
    }

    private interface Condition {
        boolean check() throws Exception;
    }

    private static void await(String what, Condition cond) throws Exception {
        long deadline = System.currentTimeMillis() + 10000;
        while (System.currentTimeMillis() < deadline) {
            ShadowLooper.idleMainLooper();
            if (cond.check()) {
                return;
            }
            Thread.sleep(25);
        }
        fail("timed out waiting for: " + what);
    }

    /** A ParcelVoiceInfoRequest result carrying the given channel_uri. */
    private static LLSDMap parcelResult(String channelUri) {
        return new LLSDMap(new LLSDMap.LLSDMapEntry("voice_credentials",
                new LLSDMap(new LLSDMap.LLSDMapEntry("channel_uri", new LLSDString(channelUri)))));
    }

    private static void invokeOnParcelVoiceResult(SLVoice voice, int parcelId, String channelUri) throws Exception {
        Method m = SLVoice.class.getDeclaredMethod("onParcelVoiceResult", int.class, LLSDNode.class);
        m.setAccessible(true);
        m.invoke(voice, parcelId, parcelResult(channelUri));
    }

    private static void invokeOnVoiceEnabled(SLVoice voice) throws Exception {
        Method m = SLVoice.class.getDeclaredMethod("onVoiceEnabled");
        m.setAccessible(true);
        m.invoke(voice);
    }

    // (b) Channel info construction: the local ID rides on the info.
    @Test
    public void channelInfoCarriesParcelLocalId() {
        UUID region = UUID.randomUUID();
        VoiceChannelInfo parcel = VoiceChannelInfo.forParcel(region, 42);
        assertEquals(region + "-42", parcel.getVoiceChannelURI());
        assertEquals(Integer.valueOf(42), parcel.getParcelLocalId());
        assertTrue(parcel.getIsSpatial());

        VoiceChannelInfo estate = VoiceChannelInfo.forEstate();
        assertEquals("Estate", estate.getVoiceChannelURI());
        assertNull(estate.getParcelLocalId());

        VoiceChannelInfo user = VoiceChannelInfo.forUser(UUID.randomUUID());
        assertNull(user.getParcelLocalId());

        // The 3-arg constructor (group/user/raw channels) carries none.
        assertNull(new VoiceChannelInfo("sip:whatever", true, false).getParcelLocalId());
    }

    // (a)+(b) The driver lifecycle, through production entry points.
    @Test
    public void autoJoinDriverLifecycle() throws Exception {
        UUID agentId = UUID.randomUUID();
        SLAuthReply auth = fakeAuthReply(agentId);
        SLGridConnection gridConnection = new SLGridConnection();
        gridConnection.authReply = auth;
        SLAgentCircuit circuit = new SLAgentCircuit(
                gridConnection, new SLCircuitInfo(auth), auth, new SLCaps(), null);
        UserManager um = UserManager.INSTANCE.getUserManager(agentId);
        SLVoice voice = circuit.getModules().getVoice();

        // Caps the rig's empty SLCaps does not hand out.
        setField(voice, "capURL", "https://provision.invalid/");
        setField(voice, "signalingCapURL", "https://signaling.invalid/");
        setField(voice, "parcelVoiceCapURL", "https://parcelvoice.invalid/");

        WebRTCVoiceClient client =
                new WebRTCVoiceClient(RuntimeEnvironment.getApplication());
        client.setUserManager(um);
        GridConnectionService.VoiceListenerBridge bridge =
                new GridConnectionService.VoiceListenerBridge(um);
        ChatterID local = ChatterID.INSTANCE.getLocalChatterID(um.getUserID());
        @SuppressWarnings("unchecked")
        BiMap<ChatterID, VoiceChannelInfo> channels =
                (BiMap<ChatterID, VoiceChannelInfo>) getField(client, "voiceChannels");

        UUID region = UUID.randomUUID();
        try {
            // Parcel becomes known BEFORE login: the production
            // parcel-result path builds the channel info. The URI
            // suffix (999) deliberately disagrees with the requested
            // parcel ID (42): the info must carry 42 -- the known ID
            // is threaded, never parsed out of the URI.
            invokeOnParcelVoiceResult(voice, 42, region + "-999");
            VoiceChannelInfo parcel42 = voice.getCurrentParcelVoiceChannel();
            assertEquals(VoiceChannelInfo.forParcel(region, 42), parcel42);
            assertEquals(Integer.valueOf(42), parcel42.getParcelLocalId());
            assertNull("no join before login", channels.get(local));

            // Enable voice: the startVoice gate builds voiceLoginInfo.
            GlobalOptions.getInstance().voiceEnabled = true;
            invokeOnVoiceEnabled(voice);
            assertTrue((Boolean) getField(voice, "voiceEnabled"));
            assertNotNull("enable must build voiceLoginInfo",
                    getField(voice, "voiceLoginInfo"));
            assertNull("no join before login completes", channels.get(local));

            // Login completes => the driver joins the parcel channel.
            bridge.onVoiceLoggedIn(client, true);
            await("auto-join on login completion",
                    () -> parcel42.equals(channels.get(local)));
            assertSame(parcel42, channels.get(local));
            assertEquals(parcel42, getField(voice, "requestedSpatialChannel"));

            // A re-evaluation with nothing changed joins nothing new:
            // the same single registration stands.
            voice.updateSpatialChannel();
            assertSame(parcel42, channels.get(local));
            assertEquals(1, channels.size());

            // Parcel change => leave the old channel, join the new.
            invokeOnParcelVoiceResult(voice, 77, region + "-77");
            VoiceChannelInfo parcel77 = voice.getCurrentParcelVoiceChannel();
            assertEquals(Integer.valueOf(77), parcel77.getParcelLocalId());
            await("re-join on parcel change",
                    () -> parcel77.equals(channels.get(local)));
            assertEquals(parcel77, getField(voice, "requestedSpatialChannel"));

            // Estate channel: a bare region UUID channel_uri.
            invokeOnParcelVoiceResult(voice, 77, region.toString());
            assertEquals(VoiceChannelInfo.forEstate(), voice.getCurrentParcelVoiceChannel());
            assertNull(voice.getCurrentParcelVoiceChannel().getParcelLocalId());
            await("estate join on estate channel_uri",
                    () -> VoiceChannelInfo.forEstate().equals(channels.get(local)));

            // Voice not allowed here: empty channel_uri => leave.
            invokeOnParcelVoiceResult(voice, 78, "");
            assertNull(voice.getCurrentParcelVoiceChannel());
            assertNull("driver must drop its join record when the parcel offers no channel",
                    getField(voice, "requestedSpatialChannel"));

            // Back to a voice parcel, then DISABLE: the login info
            // and the driver's join record are cleared (rank 5). (In
            // production the same disable path also stopVoice()s,
            // whose logout disconnects the channel; the rig has no
            // running service, so the state assertions are the
            // observable part here.)
            invokeOnParcelVoiceResult(voice, 42, region + "-42");
            await("re-join on returning to a voice parcel",
                    () -> parcel42.equals(channels.get(local)));
            GlobalOptions.getInstance().voiceEnabled = false;
            invokeOnVoiceEnabled(voice);
            assertNull("disable must clear voiceLoginInfo",
                    getField(voice, "voiceLoginInfo"));
            assertNull("disable must clear the driver's join record",
                    getField(voice, "requestedSpatialChannel"));

            // RE-ENABLE: the startVoice gate re-opens -- voiceLoginInfo
            // is rebuilt (pre-7.9 it survived disable, so this gate
            // never fired again and voice stayed dead until relog) --
            // and a fresh login completion rejoins the parcel channel.
            GlobalOptions.getInstance().voiceEnabled = true;
            invokeOnVoiceEnabled(voice);
            assertNotNull("re-enable must rebuild voiceLoginInfo",
                    getField(voice, "voiceLoginInfo"));
            bridge.onVoiceLoggedIn(client, true);
            await("re-join after re-enable + login",
                    () -> parcel42.equals(channels.get(local)));
        } finally {
            GlobalOptions.getInstance().voiceEnabled = false;
        }
    }

    // (c) The trickle body, structurally.
    @Test
    public void trickleBodyShape() throws Exception {
        List<IceCandidate> candidates = Arrays.asList(
                new IceCandidate("0", 0, "candidate:1 1 udp 2122260223 192.0.2.1 54321 typ host"),
                new IceCandidate("1", 1, "candidate:2 1 udp 1686052607 203.0.113.9 9 typ srflx"));
        LLSDMap body = WebRTCVoiceConnection.buildSignalingBody("session-xyz", candidates, false);
        assertEquals("session-xyz", body.byKey("viewer_session").asString());
        assertEquals("webrtc", body.byKey("voice_server_type").asString());
        LLSDNode candidatesNode = body.byKey("candidates");
        assertTrue("candidates must be a true LLSD array, not a string",
                candidatesNode instanceof LLSDArray);
        assertEquals(2, candidatesNode.getCount());
        LLSDNode first = candidatesNode.byIndex(0);
        assertTrue(first instanceof LLSDMap);
        assertEquals("0", first.byKey("sdpMid").asString());
        assertEquals(0, first.byKey("sdpMLineIndex").asInt());
        assertTrue(first.byKey("sdpMLineIndex").isInt());
        assertTrue(first.byKey("candidate").asString().startsWith("candidate:1"));
        LLSDNode second = candidatesNode.byIndex(1);
        assertEquals("1", second.byKey("sdpMid").asString());
        assertEquals(1, second.byKey("sdpMLineIndex").asInt());

        LLSDMap completedBody = WebRTCVoiceConnection.buildSignalingBody(
                "session-xyz", Collections.<IceCandidate>emptyList(), true);
        LLSDNode candidateNode = completedBody.byKey("candidate");
        assertTrue(candidateNode instanceof LLSDMap);
        LLSDNode completedNode = candidateNode.byKey("completed");
        assertTrue("completed must be an LLSD boolean, not the string \"true\"",
                completedNode instanceof LLSDBoolean);
        assertTrue(completedNode.isBoolean());
        assertTrue(completedNode.asBoolean());
    }

    // Rank 3, server set: the reference STUN set, grid-derived.
    @Test
    public void iceServersMatchReference() {
        List<PeerConnection.IceServer> agni = WebRTCVoiceConnection.buildIceServers(
                "https://sim1234.agni.lindenlab.com:12043/cap/00000000-0000-0000-0000-000000000000");
        assertEquals(3, agni.size());
        assertEquals("stun:stun1.agni.secondlife.io:3478", agni.get(0).urls.get(0));
        assertEquals("stun:stun2.agni.secondlife.io:3478", agni.get(1).urls.get(0));
        assertEquals("stun:stun3.agni.secondlife.io:3478", agni.get(2).urls.get(0));

        List<PeerConnection.IceServer> aditi = WebRTCVoiceConnection.buildIceServers(
                "https://sim5678.aditi.lindenlab.com:12043/cap/xyz");
        assertEquals(2, aditi.size());
        assertEquals("stun:stun1.aditi.secondlife.io:3478", aditi.get(0).urls.get(0));
        assertEquals("stun:stun2.aditi.secondlife.io:3478", aditi.get(1).urls.get(0));
    }

    // (d) Join message forms + per-user gain scaling, byte-exact.
    @Test
    public void joinAndVolumeMessageForms() {
        assertEquals("{\"j\":{\"p\":true}}", WebRTCVoiceConnection.buildJoinMessage(true));
        assertEquals("{\"j\":{}}", WebRTCVoiceConnection.buildJoinMessage(false));
        UUID user = UUID.fromString("11111111-2222-3333-4444-555555555555");
        assertEquals("{\"ug\":{\"11111111-2222-3333-4444-555555555555\":100}}",
                WebRTCVoiceConnection.buildUserVolumeMessage(user, 0.5f));
        assertEquals("{\"ug\":{\"11111111-2222-3333-4444-555555555555\":200}}",
                WebRTCVoiceConnection.buildUserVolumeMessage(user, 1.0f));
        assertEquals("{\"ug\":{\"11111111-2222-3333-4444-555555555555\":0}}",
                WebRTCVoiceConnection.buildUserVolumeMessage(user, 0.0f));
    }

    private static final class SpeakingEvent {
        final UUID uuid;
        final boolean speaking;
        final float energy;

        SpeakingEvent(UUID uuid, boolean speaking, float energy) {
            this.uuid = uuid;
            this.speaking = speaking;
            this.energy = energy;
        }
    }

    private static final class RecordingListener implements VoiceConnectionListener {
        final List<UUID> joined = new ArrayList<>();
        final List<UUID> left = new ArrayList<>();
        final List<SpeakingEvent> speakingEvents = new ArrayList<>();

        @Override
        public void onParticipantJoined(WebRTCVoiceConnection connection, UUID participantId) {
            joined.add(participantId);
        }

        @Override
        public void onParticipantLeft(WebRTCVoiceConnection connection, UUID participantId) {
            left.add(participantId);
        }

        @Override
        public void onParticipantSpeaking(WebRTCVoiceConnection connection, UUID participantId, boolean isSpeaking, float energy) {
            speakingEvents.add(new SpeakingEvent(participantId, isSpeaking, energy));
        }

        @Override
        public void onStateChanged(WebRTCVoiceConnection connection, VoiceConnectionState state) {
        }
    }

    // (e) Reference-format participant messages parse to state.
    @Test
    public void participantMessageParsing() {
        RecordingListener listener = new RecordingListener();
        UUID uuid1 = UUID.fromString("11111111-2222-3333-4444-555555555555");
        UUID uuid2 = UUID.fromString("aaaaaaaa-bbbb-cccc-dddd-eeeeeeeeeeee");

        WebRTCVoiceConnection.dispatchParticipantMessage(listener, null,
                "{\"" + uuid1 + "\":{\"j\":{\"p\":true}},"
                        + "\"" + uuid2 + "\":{\"l\":true},"
                        + "\"not-a-uuid\":{\"v\":true}}");
        assertEquals(Arrays.asList(uuid1), listener.joined);
        assertEquals(Arrays.asList(uuid2), listener.left);
        assertTrue("join/leave entries carry no speaking update",
                listener.speakingEvents.isEmpty());

        // Power is level * 128: p=64 -> energy 0.5, v=true -> speaking.
        WebRTCVoiceConnection.dispatchParticipantMessage(listener, null,
                "{\"" + uuid1 + "\":{\"p\":64,\"v\":true,\"m\":false}}");
        assertEquals(1, listener.speakingEvents.size());
        SpeakingEvent ev = listener.speakingEvents.get(0);
        assertEquals(uuid1, ev.uuid);
        assertTrue(ev.speaking);
        assertEquals(0.5f, ev.energy, 0.001f);

        // Moderator-muted: v=true but m=true -> not speaking.
        WebRTCVoiceConnection.dispatchParticipantMessage(listener, null,
                "{\"" + uuid1 + "\":{\"v\":true,\"m\":true}}");
        assertEquals(2, listener.speakingEvents.size());
        assertFalse(listener.speakingEvents.get(1).speaking);

        // Speaking stops: v=false -> a not-speaking update (the
        // pre-7.9 client dropped these, sticking the indicator).
        WebRTCVoiceConnection.dispatchParticipantMessage(listener, null,
                "{\"" + uuid1 + "\":{\"v\":false}}");
        assertEquals(3, listener.speakingEvents.size());
        assertFalse(listener.speakingEvents.get(2).speaking);
        assertEquals(0.0f, listener.speakingEvents.get(2).energy, 0.001f);
    }

    // Talk toggle, mic seam: the client holds the mic state (the
    // reference's client-level mute flag); the service seam the
    // activity uses delegates to it. Before 7.9 the state lived only
    // in the audio track's enabled flag -- with no track yet (client
    // not initialized) a toggle was silently lost.
    @Test
    public void micStateHeldByClient() throws Exception {
        WebRTCVoiceClient client =
                new WebRTCVoiceClient(RuntimeEnvironment.getApplication());
        assertFalse("mic starts muted", client.isMicEnabled());
        client.enableMic(true);
        assertTrue("enableMic latches the held state even with no live track",
                client.isMicEnabled());
        client.enableMic(false);
        assertFalse(client.isMicEnabled());

        // The exact seam WorldViewActivity.onTalkButton uses:
        // GridConnectionService.enableVoiceMic -> client.
        GridConnectionService service =
                (GridConnectionService) unsafe().allocateInstance(GridConnectionService.class);
        setField(service, "webRTCVoiceClient", client);
        service.enableVoiceMic(true);
        assertTrue(client.isMicEnabled());
        service.enableVoiceMic(false);
        assertFalse(client.isMicEnabled());
    }

    // Talk toggle, visibility gating + selected-state wiring, graded
    // at WorldViewActivity.updateTalkButton -- the single refresh
    // every Talk hook funnels through (initContentView, onResume,
    // the GlobalOptionsChangedEvent handler, updateObjectPanel, and
    // the click/permission paths). The activity is Unsafe-allocated
    // and handed a real Button: updateTalkButton reads only the
    // button field, the GlobalOptions flag and the service's client,
    // so the full activity machinery is not needed to grade it. The
    // permission flow itself (onTalkButton's request + the
    // onRequestPermissionsResult completion, which latches only on
    // grant) is Android-framework plumbing and is device-graded.
    @Test
    public void talkButtonGatingAndWiring() throws Exception {
        WorldViewActivity activity =
                (WorldViewActivity) unsafe().allocateInstance(WorldViewActivity.class);
        Button button = new Button(RuntimeEnvironment.getApplication());
        setField(activity, "talkButton", button);

        WebRTCVoiceClient client =
                new WebRTCVoiceClient(RuntimeEnvironment.getApplication());
        GridConnectionService service =
                (GridConnectionService) unsafe().allocateInstance(GridConnectionService.class);
        setField(service, "webRTCVoiceClient", client);
        Field instanceField = GridConnectionService.class.getDeclaredField("serviceInstance");
        instanceField.setAccessible(true);
        try {
            instanceField.set(null, new WeakReference<>(service));

            // Voice OFF: button gone, and a live mic is forced muted.
            GlobalOptions.getInstance().voiceEnabled = false;
            client.enableMic(true);
            activity.updateTalkButton();
            assertEquals("voice off hides the Talk button",
                    android.view.View.GONE, button.getVisibility());
            assertFalse("voice off forces the mic muted", client.isMicEnabled());
            assertFalse(button.isSelected());

            // Voice ON, mic off: visible, unselected.
            GlobalOptions.getInstance().voiceEnabled = true;
            activity.updateTalkButton();
            assertEquals("voice on shows the Talk button",
                    android.view.View.VISIBLE, button.getVisibility());
            assertFalse(button.isSelected());

            // Mic latched on (e.g. Talk tapped before the channel
            // auto-joined): the button shows the latched state.
            client.enableMic(true);
            activity.updateTalkButton();
            assertTrue("held mic state drives the selected highlight",
                    button.isSelected());
            client.enableMic(false);
            activity.updateTalkButton();
            assertFalse(button.isSelected());
        } finally {
            instanceField.set(null, null);
            GlobalOptions.getInstance().voiceEnabled = false;
        }
    }
}
