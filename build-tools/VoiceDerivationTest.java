import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDInvalidKeyException;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDMap;
import com.lumiyaviewer.lumiya.slproto.modules.voice.SLVoice;
import com.lumiyaviewer.lumiya.voice.common.model.VoiceChannelInfo;
import com.lumiyaviewer.lumiya.voice.webrtc.WebRTCVoiceConnection;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.UUID;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import sun.misc.Unsafe;

/**
 * BUILD 8.2-DIAG rig proof (voice-parity-audit.md round 2, SS1+SS4):
 * the spatial channel derivation implements the reference's test.
 *
 * Round 2 convicted the 7.9 derivation as code: it treated ANY
 * bare-UUID channel_uri as the estate channel. The reference
 * (llvoicewebrtc.cpp setSpatialChannel :1684-1711) flags estate
 * exactly when channel_uri-as-UUID EQUALS the region ID; a bare
 * UUID not equal to the region ID is the sim's encoding of a
 * parcel-voice parcel, where the reference joins
 * forParcel(regionID, parcel_local_id) and provisions with
 * parcel_local_id in the body (:3091-3099). The 7.9-diag device
 * log showed a fully established session the server never spoke
 * to -- zero participant messages, zero inbound RTP.
 *
 * This suite drives the real SLVoice.buildSpatialChannelInfo
 * (reflectively; it is a private static) and the real
 * WebRTCVoiceConnection.buildProvisionBody -- the same builder
 * sendSdpOfferToServer sends -- and asserts:
 *   (a) URI == regionID => estate info; the provision body is
 *       field-for-field the reference's estate body (jsep,
 *       channel_type "local", voice_server_type "webrtc";
 *       parcel_local_id ABSENT; no channel field, no credentials);
 *   (b) URI != regionID (bare UUID, region R, parcel 1) =>
 *       forParcel(R, 1), channel key "R-1", and the body gains
 *       parcel_local_id 1 -- the reference's parcel body;
 *   (c) empty URI => null (no channel);
 *   (d) "<R>-7" with currentParcelID 1 => forParcel(R, 1): the
 *       ID comes from module state, never parsed out of the URI;
 *   (e) the pin: a bare UUID != regionID NEVER yields forEstate;
 *   (f) SLAgentCircuit.getRegionID returns the RegionHandshake
 *       field it names.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, manifest = Config.NONE)
public class VoiceDerivationTest {

    private static final UUID REGION =
            UUID.fromString("aaaaaaaa-bbbb-cccc-dddd-eeeeeeeeeeee");
    private static final UUID OTHER =
            UUID.fromString("921a2d0a-a218-f856-5d59-63920d2d2ba9");

    private static VoiceChannelInfo derive(String channelUri, int parcelId, UUID regionId)
            throws Exception {
        Method m = SLVoice.class.getDeclaredMethod(
                "buildSpatialChannelInfo", String.class, int.class, UUID.class);
        m.setAccessible(true);
        return (VoiceChannelInfo) m.invoke(null, channelUri, parcelId, regionId);
    }

    /** The body sendSdpOfferToServer would send for this info. */
    private static LLSDMap provisionBodyFor(VoiceChannelInfo info) {
        return WebRTCVoiceConnection.buildProvisionBody(
                "v=0\r\nsdp-fixture", "local", null, info.getParcelLocalId());
    }

    private static boolean hasKey(LLSDMap body, String key) {
        try {
            body.byKey(key);
            return true;
        } catch (LLSDInvalidKeyException e) {
            return false;
        }
    }

    private static void assertReferenceSpatialBody(LLSDMap body, boolean parcel) {
        assertEquals("webrtc", body.byKey("voice_server_type").asString());
        assertEquals("local", body.byKey("channel_type").asString());
        LLSDNode jsep = body.byKey("jsep");
        assertEquals("offer", jsep.byKey("type").asString());
        assertEquals("v=0\r\nsdp-fixture", jsep.byKey("sdp").asString());
        assertFalse("the reference body carries no channel field",
                hasKey(body, "channel"));
        assertFalse("spatial joins carry no credentials",
                hasKey(body, "channel_credentials"));
        if (parcel) {
            assertEquals(4, body.entrySet().size());
            LLSDNode id = body.byKey("parcel_local_id");
            assertTrue("parcel_local_id must be an LLSD int", id.isInt());
            assertEquals(1, id.asInt());
        } else {
            assertEquals(3, body.entrySet().size());
            assertFalse("estate body must NOT carry parcel_local_id",
                    hasKey(body, "parcel_local_id"));
        }
    }

    // (a) URI == regionID => estate, reference estate body.
    @Test
    public void uriEqualRegionIdIsEstate() throws Exception {
        VoiceChannelInfo info = derive(REGION.toString(), 1, REGION);
        assertEquals("Estate", info.getVoiceChannelURI());
        assertNull(info.getParcelLocalId());
        assertTrue(info.getIsSpatial());
        assertReferenceSpatialBody(provisionBodyFor(info), false);
    }

    // (b) URI != regionID => parcel of the current region, ID from
    // module state; the body gains parcel_local_id.
    @Test
    public void uriDifferentFromRegionIdIsParcel() throws Exception {
        VoiceChannelInfo info = derive(OTHER.toString(), 1, REGION);
        assertEquals(REGION + "-1", info.getVoiceChannelURI());
        assertEquals(Integer.valueOf(1), info.getParcelLocalId());
        assertTrue(info.getIsSpatial());
        assertReferenceSpatialBody(provisionBodyFor(info), true);
    }

    // (c) Empty URI => no channel.
    @Test
    public void emptyUriIsNoChannel() throws Exception {
        assertNull(derive("", 1, REGION));
        assertNull(derive(null, 1, REGION));
    }

    // (d) "<R>-7" with currentParcelID 1 => forParcel(R, 1): the
    // threaded ID is module state, not the URI's suffix.
    @Test
    public void dashedUriUsesModuleParcelId() throws Exception {
        VoiceChannelInfo info = derive(REGION + "-7", 1, REGION);
        assertEquals(REGION + "-1", info.getVoiceChannelURI());
        assertEquals(Integer.valueOf(1), info.getParcelLocalId());
    }

    // (e) The pin: no bare UUID other than the region ID itself
    // may ever derive the estate channel.
    @Test
    public void bareUuidNotRegionIdNeverEstate() throws Exception {
        String[] others = {
            OTHER.toString(),
            "00000000-0000-0000-0000-000000000000",
            "ffffffff-ffff-ffff-ffff-ffffffffffff",
            UUID.randomUUID().toString(),
            UUID.randomUUID().toString(),
        };
        for (String uri : others) {
            if (uri.equals(REGION.toString())) {
                continue;
            }
            VoiceChannelInfo info = derive(uri, 1, REGION);
            assertFalse("bare UUID " + uri + " must not yield estate",
                    "Estate".equals(info.getVoiceChannelURI()));
            assertEquals(REGION + "-1", info.getVoiceChannelURI());
        }
    }

    // (f) The accessor returns the field RegionHandshake sets.
    @Test
    public void regionIdAccessorReturnsField() throws Exception {
        Field unsafeField = Unsafe.class.getDeclaredField("theUnsafe");
        unsafeField.setAccessible(true);
        Unsafe unsafe = (Unsafe) unsafeField.get(null);
        SLAgentCircuit circuit =
                (SLAgentCircuit) unsafe.allocateInstance(SLAgentCircuit.class);
        Field regionID = SLAgentCircuit.class.getDeclaredField("regionID");
        regionID.setAccessible(true);
        assertNull(circuit.getRegionID());
        regionID.set(circuit, REGION);
        assertEquals(REGION, circuit.getRegionID());
    }

}
