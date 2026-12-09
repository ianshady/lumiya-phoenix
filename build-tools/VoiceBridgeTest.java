import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.google.common.collect.BiMap;
import com.lumiyaviewer.lumiya.GridConnectionService;
import com.lumiyaviewer.lumiya.react.SubscriptionSingleDataPool;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.SLCircuitInfo;
import com.lumiyaviewer.lumiya.slproto.SLGridConnection;
import com.lumiyaviewer.lumiya.slproto.auth.SLAuthReply;
import com.lumiyaviewer.lumiya.slproto.caps.SLCaps;
import com.lumiyaviewer.lumiya.slproto.modules.voice.SLVoice;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.voice.common.messages.VoiceChannelStatus;
import com.lumiyaviewer.lumiya.voice.common.model.VoiceChannelInfo;
import com.lumiyaviewer.lumiya.voice.common.model.VoiceChatInfo;
import com.lumiyaviewer.lumiya.voice.webrtc.WebRTCVoiceClient;
import java.lang.reflect.Field;
import java.util.UUID;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;
import sun.misc.Unsafe;

/**
 * BUILD 7.0 rig proof (voice-receive-audit.md SS5 step 2): the gate
 * that was dead in every build through 6.9 now opens.
 *
 * The defect, in one paragraph: WebRTCVoiceClient.login() reports
 * success only to a registered WebRTCVoiceClientListener; nothing
 * ever called setListener, and nothing ever called
 * UserManager.setVoiceLoggedIn. So SLVoice.voiceLoggedIn stayed
 * false, SLVoice.webRTCVoiceClient stayed null, and every
 * channel-join entry point (nearby / user / group) early-returned
 * forever -- the toggle worked, the client started, nothing could
 * ever be heard. Build 7.0 registers GridConnectionService's
 * VoiceListenerBridge in connectToWebRTC. This test drives that
 * exact bridge against a real UserManager, a real SLAgentCircuit
 * (whose SLModules contain the real SLVoice subscribed to that
 * UserManager's voiceLoggedIn pool) and a real WebRTCVoiceClient,
 * and asserts:
 *
 *   (a) bridge.onVoiceLoggedIn(client, true) sets the UserManager
 *       voiceLoggedIn pool to TRUE -- the value SLVoice subscribes
 *       to -- and SLVoice's own voiceLoggedIn flag follows;
 *   (b) the client reference is delivered to SLVoice
 *       (SLVoice.webRTCVoiceClient == client) via the circuit
 *       executor, so the third gate conjunct is satisfied;
 *   (c) with voiceEnabled set, SLVoice.nearbyVoiceChatRequest --
 *       the spatial/parcel hearing path -- now EXECUTES its body:
 *       the channel is registered with the client (addChannel).
 *       connectChannel then early-returns harmlessly because the
 *       rig never initializes the PeerConnectionFactory (no native
 *       engine on the host JVM); on device, login() initializes it
 *       and the same call constructs the WebRTCVoiceConnection.
 *   (d) the logout direction unwinds: onVoiceLoggedIn(client,
 *       false) clears the pool and SLVoice's client reference.
 *   (e) with no active circuit, the bridge still sets the flag and
 *       the forward is a silent no-op (region-hop safety).
 *
 * Against the 6.9 code shape this test cannot even be compiled --
 * VoiceListenerBridge does not exist there, and the invoke-site
 * census on the 6.9 dex shows setListener / setVoiceLoggedIn /
 * SLVoice.onVoiceLoggedIn with zero callers (voice-receive-audit
 * SS4). That absence IS the defect demonstration.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, manifest = Config.NONE)
public class VoiceBridgeTest {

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

    @SuppressWarnings("unchecked")
    private static Boolean voiceLoggedInPoolValue(UserManager um) throws Exception {
        SubscriptionSingleDataPool<Boolean> pool =
                (SubscriptionSingleDataPool<Boolean>) getField(um, "voiceLoggedInPool");
        return pool.getData();
    }

    @Test
    public void bridgeOpensTheVoiceGate() throws Exception {
        UUID agentId = UUID.randomUUID();
        SLAuthReply auth = fakeAuthReply(agentId);
        SLGridConnection gridConnection = new SLGridConnection();
        gridConnection.authReply = auth;
        SLAgentCircuit circuit = new SLAgentCircuit(
                gridConnection, new SLCircuitInfo(auth), auth, new SLCaps(), null);
        {
            UserManager um = UserManager.INSTANCE.getUserManager(agentId);
            assertSame("circuit ctor must register itself as the active circuit",
                    circuit, um.getActiveAgentCircuit());
            SLVoice voice = circuit.getModules().getVoice();

            WebRTCVoiceClient client =
                    new WebRTCVoiceClient(RuntimeEnvironment.getApplication());
            client.setUserManager(um);
            GridConnectionService.VoiceListenerBridge bridge =
                    new GridConnectionService.VoiceListenerBridge(um);

            // Gate closed at rest: no flag, no client on the module.
            assertTrue("pool must not start TRUE",
                    !Boolean.TRUE.equals(voiceLoggedInPoolValue(um)));
            assertNull(getField(voice, "webRTCVoiceClient"));

            // (a)+(b): login success propagates through the bridge.
            bridge.onVoiceLoggedIn(client, true);
            assertEquals(Boolean.TRUE, voiceLoggedInPoolValue(um));
            await("SLVoice.webRTCVoiceClient delivered",
                    () -> getField(voice, "webRTCVoiceClient") == client);
            await("SLVoice.voiceLoggedIn follows the pool",
                    () -> (Boolean) getField(voice, "voiceLoggedIn"));

            // Channel-status forwarding reaches the module without error.
            bridge.onVoiceChannelStatus(new VoiceChannelStatus(
                    new VoiceChannelInfo("sip:rig-test", true, false),
                    VoiceChatInfo.INSTANCE.empty(), null));
            ShadowLooper.idleMainLooper();

            // (c): the hearing path executes -- the channel registers
            // with the client. (connectChannel no-ops in the rig: the
            // PeerConnectionFactory is never initialized on the host.)
            setField(voice, "voiceEnabled", true);
            VoiceChannelInfo channel = new VoiceChannelInfo("sip:rig-test", true, false);
            voice.nearbyVoiceChatRequest(channel);
            BiMap<ChatterID, VoiceChannelInfo> channels =
                    (BiMap<ChatterID, VoiceChannelInfo>) getField(client, "voiceChannels");
            ChatterID local = ChatterID.INSTANCE.getLocalChatterID(um.getUserID());
            assertSame("addChannel must have registered the parcel channel",
                    channel, channels.get(local));

            // (d): logout unwinds both the flag and the client.
            bridge.onVoiceLoggedIn(client, false);
            assertEquals(Boolean.FALSE, voiceLoggedInPoolValue(um));
            await("SLVoice.webRTCVoiceClient cleared",
                    () -> getField(voice, "webRTCVoiceClient") == null);
        }
    }

    @Test
    public void bridgeWithoutCircuitStillSetsFlag() throws Exception {
        UUID agentId = UUID.randomUUID();
        UserManager um = UserManager.INSTANCE.getUserManager(agentId);
        assertNull(um.getActiveAgentCircuit());
        WebRTCVoiceClient client =
                new WebRTCVoiceClient(RuntimeEnvironment.getApplication());
        GridConnectionService.VoiceListenerBridge bridge =
                new GridConnectionService.VoiceListenerBridge(um);
        bridge.onVoiceLoggedIn(client, true);
        assertEquals(Boolean.TRUE, voiceLoggedInPoolValue(um));
        bridge.onVoiceChannelStatus(new VoiceChannelStatus(
                new VoiceChannelInfo("sip:rig-test", true, false),
                VoiceChatInfo.INSTANCE.empty(), null));
        bridge.onVoiceLoggedIn(client, false);
        assertEquals(Boolean.FALSE, voiceLoggedInPoolValue(um));
    }
}
