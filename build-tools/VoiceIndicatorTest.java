import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import com.google.common.collect.BiMap;
import com.lumiyaviewer.lumiya.render.avatar.VoiceIndicatorState;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.voice.common.model.VoiceChannelInfo;
import com.lumiyaviewer.lumiya.voice.webrtc.VoiceConnectionState;
import com.lumiyaviewer.lumiya.voice.webrtc.VoiceParticipantRegistry;
import com.lumiyaviewer.lumiya.voice.webrtc.WebRTCVoiceClient;
import com.lumiyaviewer.lumiya.voice.webrtc.WebRTCVoiceConnection;
import java.lang.reflect.Field;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import sun.misc.Unsafe;

/**
 * BUILD 9.0-diag rig proof for the Firestorm-style voice
 * indicator (voice-indicator-spec.md SS5).
 *
 * Three layers:
 *  (1) the participant registry's lifecycle, driven
 *      through the REAL WebRTCVoiceClient overrides with
 *      the parser fed log _49's verbatim message shapes
 *      (alt 190a7726-...: join {"j":{"p":true},"m":false},
 *      energy {"p":66,"v":true} = 0.515625, stop
 *      {"v":false,"p":0}, leave {"l":true}); the feed is
 *      gated to the spatial channel, proven with a second,
 *      non-spatial connection whose joins never register;
 *  (2) the VoiceIndicatorState wave machine against
 *      SS1.4's arithmetic (energy 0.5156 -> level 4 and
 *      colour (0.42, 0.82, 0.42); 0.1 -> level 1 grey;
 *      0.8 -> level 6 red; fade complete within 0.4 s of
 *      the last refresh; expansion grows with amplitude
 *      and resets past 1.5);
 *  (3) the draw decision (plannedQuads): absent -> 0,
 *      present quiet -> 1 (the dot), speaking -> 1 +
 *      waves, self -> 0, pref off -> 0.
 *
 * Self-insertion rides WebRTCVoiceClient.onStateChanged,
 * which needs a full client session (user manager,
 * listener) and is graded on device; the GL draw
 * itself is likewise device-graded -- the rig grades the
 * state and the counts it produces.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class VoiceIndicatorTest {

    static final UUID ALT = UUID.fromString("190a7726-06e3-463c-b726-c7b2397308dd");
    static final UUID ALT2 = UUID.fromString("22222222-3333-4444-5555-666666666666");
    static final UUID SELF = UUID.fromString("036bf7ae-fdde-45a8-a3f7-6ea76815319c");
    static final String SPATIAL_URI = "test://spatial-channel";
    static final String GROUP_URI = "test://group-channel";

    static Unsafe unsafe() throws Exception {
        Field f = Unsafe.class.getDeclaredField("theUnsafe");
        f.setAccessible(true);
        return (Unsafe) f.get(null);
    }

    static Object getField(Object target, Class<?> cls, String name) throws Exception {
        Field f = cls.getDeclaredField(name);
        f.setAccessible(true);
        return f.get(target);
    }

    static void setField(Object target, Class<?> cls, String name, Object value) throws Exception {
        Field f = cls.getDeclaredField(name);
        f.setAccessible(true);
        f.set(target, value);
    }

    /** A client whose connections/voiceChannels maps hold
     *  one connection per URI given, each resolving to a
     *  VoiceChannelInfo with the matching spatial flag.
     *  The connections are bare allocations: the client's
     *  registry feed only ever compares their identity
     *  against the map, and the parser only passes them
     *  through to the listener. */
    static final class Harness {
        final WebRTCVoiceClient client;
        final WebRTCVoiceConnection spatialConn;
        final WebRTCVoiceConnection groupConn;

        Harness() throws Exception {
            Context context = RuntimeEnvironment.getApplication();
            this.client = new WebRTCVoiceClient(context);
            this.spatialConn = (WebRTCVoiceConnection) unsafe()
                    .allocateInstance(WebRTCVoiceConnection.class);
            this.groupConn = (WebRTCVoiceConnection) unsafe()
                    .allocateInstance(WebRTCVoiceConnection.class);
            // The bare allocations skip the constructor, so
            // seed the fields disconnect() touches: the
            // listener (setState notifies it), the state,
            // and the pending-ICE list it clears.
            for (WebRTCVoiceConnection conn : new WebRTCVoiceConnection[]{spatialConn, groupConn}) {
                setField(conn, WebRTCVoiceConnection.class, "listener", client);
                setField(conn, WebRTCVoiceConnection.class, "state", VoiceConnectionState.IDLE);
                setField(conn, WebRTCVoiceConnection.class, "pendingIceCandidates",
                        new CopyOnWriteArrayList<>());
            }
            @SuppressWarnings("unchecked")
            ConcurrentHashMap<String, WebRTCVoiceConnection> connections =
                    (ConcurrentHashMap<String, WebRTCVoiceConnection>)
                            getField(client, WebRTCVoiceClient.class, "connections");
            connections.put(SPATIAL_URI, spatialConn);
            connections.put(GROUP_URI, groupConn);
            @SuppressWarnings("unchecked")
            BiMap<ChatterID, VoiceChannelInfo> channels =
                    (BiMap<ChatterID, VoiceChannelInfo>)
                            getField(client, WebRTCVoiceClient.class, "voiceChannels");
            channels.put(ChatterID.INSTANCE.getUserChatterID(SELF, UUID.randomUUID()),
                    new VoiceChannelInfo(SPATIAL_URI, true, false));
            channels.put(ChatterID.INSTANCE.getUserChatterID(ALT2, UUID.randomUUID()),
                    new VoiceChannelInfo(GROUP_URI, false, true));
        }

        void dispatch(WebRTCVoiceConnection conn, String json) {
            WebRTCVoiceConnection.dispatchParticipantMessage(client, conn, json);
        }
    }

    // ---------- (1) registry lifecycle via the real client ----------

    @Test
    public void registryFollowsLog49MessageShapes() throws Exception {
        Harness h = new Harness();
        VoiceParticipantRegistry registry = h.client.getParticipantRegistry();
        assertEquals(0, registry.size());
        assertFalse(h.client.isVoiceParticipant(ALT));

        // The alt's join, verbatim from log _49.
        h.dispatch(h.spatialConn,
                "{\"" + ALT + "\":{\"j\":{\"p\":true},\"m\":false}}");
        assertTrue("join registers the participant", h.client.isVoiceParticipant(ALT));
        assertEquals(1, registry.size());
        assertFalse(h.client.isParticipantSpeaking(ALT));

        // Speaking at energy 66/128 = 0.515625, verbatim.
        h.dispatch(h.spatialConn, "{\"" + ALT + "\":{\"p\":66,\"v\":true}}");
        assertTrue(h.client.isParticipantSpeaking(ALT));
        assertEquals(0.515625f, h.client.participantEnergy(ALT), 1e-4f);

        // A second participant speaks independently.
        h.dispatch(h.spatialConn,
                "{\"" + ALT2 + "\":{\"j\":{\"p\":true},\"m\":false}}");
        h.dispatch(h.spatialConn, "{\"" + ALT2 + "\":{\"p\":32,\"v\":true}}");
        assertEquals(2, registry.size());
        assertTrue(h.client.isParticipantSpeaking(ALT2));
        assertEquals(0.25f, h.client.participantEnergy(ALT2), 1e-4f);
        assertTrue("the first speaker is undisturbed",
                h.client.isParticipantSpeaking(ALT));

        // The alt stops: still present, no longer speaking,
        // energy reads 0 (the reference's getCurrentPower).
        h.dispatch(h.spatialConn, "{\"" + ALT + "\":{\"v\":false,\"p\":0}}");
        assertTrue(h.client.isVoiceParticipant(ALT));
        assertFalse(h.client.isParticipantSpeaking(ALT));
        assertEquals(0.0f, h.client.participantEnergy(ALT), 0.0f);

        // Moderator mute folds into speaking: a muted "v"
        // entry never reads as speaking.
        h.dispatch(h.spatialConn, "{\"" + ALT + "\":{\"v\":true,\"m\":true}}");
        assertTrue(h.client.isVoiceParticipant(ALT));
        assertFalse("moderator-muted is not speaking", h.client.isParticipantSpeaking(ALT));

        // Leave removes.
        h.dispatch(h.spatialConn, "{\"" + ALT + "\":{\"l\":true}}");
        assertFalse(h.client.isVoiceParticipant(ALT));
        assertEquals(1, registry.size());

        // The non-spatial gate: the same shapes on the
        // group connection never register.
        h.dispatch(h.groupConn,
                "{\"" + ALT + "\":{\"j\":{\"p\":true},\"m\":false}}");
        h.dispatch(h.groupConn, "{\"" + ALT + "\":{\"p\":66,\"v\":true}}");
        assertFalse("group-channel participants are not in the spatial registry",
                h.client.isVoiceParticipant(ALT));
        assertEquals(1, registry.size());

        // disconnectAll clears the registry.
        h.client.disconnectAll();
        assertEquals(0, registry.size());
    }

    @Test
    public void registryUnitLifecycle() {
        VoiceParticipantRegistry registry = new VoiceParticipantRegistry();
        assertNull(registry.get(ALT));
        registry.join(ALT);
        assertNotNull(registry.get(ALT));
        assertFalse(registry.get(ALT).speaking);
        registry.setSpeaking(ALT, true, 0.5f);
        assertTrue(registry.get(ALT).speaking);
        assertEquals(0.5f, registry.get(ALT).energy, 1e-6f);
        registry.setSpeaking(ALT, false, 0.5f);
        assertFalse(registry.get(ALT).speaking);
        assertEquals("energy is zeroed when not speaking",
                0.0f, registry.get(ALT).energy, 0.0f);
        // setSpeaking upserts an unknown UUID (a speaking
        // update can precede the join in the stream).
        registry.setSpeaking(ALT2, true, 0.25f);
        assertEquals(2, registry.size());
        registry.leave(ALT);
        assertNull(registry.get(ALT));
        registry.clear();
        assertEquals(0, registry.size());
    }

    // ---------- (2) the wave state machine ----------

    @Test
    public void waveLevelAndColourMatchTheReference() {
        assertEquals(4, VoiceIndicatorState.levelForAmplitude(0.5156f));
        float[] colour = VoiceIndicatorState.colorForAmplitude(0.5156f);
        assertEquals(0.42f, colour[0], 0.01f);
        assertEquals(0.82f, colour[1], 0.01f);
        assertEquals(0.42f, colour[2], 0.01f);

        assertEquals(1, VoiceIndicatorState.levelForAmplitude(0.1f));
        colour = VoiceIndicatorState.colorForAmplitude(0.1f);
        assertEquals(0.7f, colour[0], 1e-4f);
        assertEquals(0.7f, colour[1], 1e-4f);
        assertEquals(0.7f, colour[2], 1e-4f);

        assertEquals(6, VoiceIndicatorState.levelForAmplitude(0.8f));
        colour = VoiceIndicatorState.colorForAmplitude(0.8f);
        assertEquals(1.0f, colour[0], 1e-4f);
        assertEquals(0.2f, colour[1], 1e-4f);
        assertEquals(0.2f, colour[2], 1e-4f);
    }

    @Test
    public void wavesRefreshWhileSpeakingAndFadeOutOnStop() {
        VoiceIndicatorState state = new VoiceIndicatorState();
        state.update(true, 0.5156f, 0.016f);
        assertEquals(4, state.getLevel());
        assertEquals("slots 1..4 refreshed", 4, state.visibleWaveCount());
        for (int i = 1; i <= 4; i++) {
            assertEquals(1.0f, state.getWaveOpacity(i), 1e-4f);
        }
        // Speaking continues: refresh keeps every slot at 1.
        for (int i = 0; i < 10; i++) {
            state.update(true, 0.5156f, 0.03f);
        }
        assertEquals(4, state.visibleWaveCount());
        assertEquals(1.0f, state.getWaveOpacity(4), 1e-4f);
        // Stop: the fade runs 0.4 s, then nothing is visible.
        state.update(false, 0.0f, 0.1f);
        assertTrue("mid-fade the waves are still partly visible",
                state.visibleWaveCount() > 0);
        assertTrue(state.getWaveOpacity(1) < 1.0f);
        for (int i = 0; i < 5; i++) {
            state.update(false, 0.0f, 0.1f);
        }
        assertEquals("0.4 s after the last refresh every slot is dark",
                0, state.visibleWaveCount());
        for (int i = 0; i < VoiceIndicatorState.NUM_WAVES; i++) {
            assertEquals(0.0f, state.getWaveOpacity(i), 1e-4f);
        }
    }

    @Test
    public void expansionGrowsWithAmplitudeAndResetsPastMax() {
        VoiceIndicatorState state = new VoiceIndicatorState();
        state.update(true, 1.0f, 0.1f);
        float first = state.getWaveExpansion(1);
        assertEquals("1 + 1.0 * dt * (amp * 1.5)", 1.15f, first, 1e-3f);
        boolean resetSeen = false;
        float previous = first;
        for (int i = 0; i < 40; i++) {
            state.update(true, 1.0f, 0.1f);
            float e = state.getWaveExpansion(1);
            assertTrue("expansion never exceeds the max", e <= 1.5f);
            assertTrue("expansion never drops below 1", e >= 1.0f);
            if (e < previous) {
                resetSeen = true;
            }
            previous = e;
        }
        assertTrue("expansion resets to 1.0 past EXPANSION_MAX", resetSeen);
        // While silent the amplitude is zeroed (setStopSpeaking),
        // so expansion freezes during the fade.
        state.update(false, 0.0f, 0.1f);
        float frozen = state.getWaveExpansion(1);
        state.update(false, 0.0f, 0.1f);
        assertEquals(frozen, state.getWaveExpansion(1), 1e-6f);
    }

    // ---------- (3) the draw decision ----------

    @Test
    public void plannedQuadsGradesTheGates() {
        VoiceIndicatorState quiet = new VoiceIndicatorState();
        assertEquals("present and quiet: the dot only",
                1, VoiceIndicatorState.plannedQuads(true, false, true, quiet));
        VoiceIndicatorState speaking = new VoiceIndicatorState();
        speaking.update(true, 0.5156f, 0.016f);
        assertEquals("speaking at level 4: dot + 4 waves",
                5, VoiceIndicatorState.plannedQuads(true, false, true, speaking));
        assertEquals("absent: nothing",
                0, VoiceIndicatorState.plannedQuads(true, false, false, speaking));
        assertEquals("self: nothing (v1)",
                0, VoiceIndicatorState.plannedQuads(true, true, true, speaking));
        assertEquals("pref off: nothing",
                0, VoiceIndicatorState.plannedQuads(false, false, true, speaking));
        assertEquals("no state: nothing",
                0, VoiceIndicatorState.plannedQuads(true, false, true, null));
    }
}
