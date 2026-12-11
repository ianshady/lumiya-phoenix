import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.lumiyaviewer.lumiya.slproto.modules.voice.SLVoice;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3d;
import com.lumiyaviewer.lumiya.voice.common.model.Voice3DPosition;
import com.lumiyaviewer.lumiya.voice.webrtc.WebRTCVoiceConnection;

import org.json.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

/**
 * BUILD 8.9-diag (voice round 5): the position payload's
 * VALUES, decoded field by field against the reference's
 * construction (Firestorm llvoicewebrtc.cpp
 * updatePosition/sendPositionUpdate :1259-1429; the audit's
 * round-5 table). Round 4 proved the send TIMING and ROUTE;
 * log _45's staged tag ({"sp":{"x":17979176,"y":2219,
 * "z":-31535932}}) convicted the VALUES: Phoenix ran its
 * vectors through Voice3DVector.fromLLCoords, an (x, z, -y)
 * conversion, so the wire carried the height in "y" and the
 * NEGATED north coordinate in "z" -- the server read the
 * speaker (and listener: lp copies sp) ~315 km from the
 * parcel and its hearing-range enforcement mixed nothing.
 *
 * These tests pin the corrected construction:
 *  - sp = raw LL global components x100 (x east, y north,
 *    z up), the position carrying the reference's +1 m
 *    head-height bump;
 *  - sh = the avatar rotation as a QUATERNION x100 with a
 *    real w: (0, 0, sin(h/2), cos(h/2)) for heading h -- the
 *    same rotation SendAgentUpdate ships as BodyRotation
 *    (LLQuaternion.mayaQ(0, 0, heading)); NOT the heading
 *    unit vector with w = 0 the pre-8.9 code sent;
 *  - lp = sp, lh = sh (the reference's earLocAvatar
 *    listener source).
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, manifest = Config.NONE, application = android.app.Application.class)
public class VoicePositionValuesTest {

    static {
        RuntimeEnvironment.getApplication();
    }

    private static LLVector3d global(double x, double y, double z) {
        LLVector3d v = new LLVector3d();
        v.x = x;
        v.y = y;
        v.z = z;
        return v;
    }

    private static JSONObject payload(Voice3DPosition p) throws Exception {
        return new JSONObject(WebRTCVoiceConnection.buildPositionMessage(p));
    }

    private static void assertVec(JSONObject o, String key, int x, int y, int z)
            throws Exception {
        JSONObject v = o.getJSONObject(key);
        assertEquals(key + ".x", x, v.getInt("x"));
        assertEquals(key + ".y", y, v.getInt("y"));
        assertEquals(key + ".z", z, v.getInt("z"));
    }

    private static void assertQuat(JSONObject o, String key, int x, int y, int z, int w)
            throws Exception {
        JSONObject v = o.getJSONObject(key);
        assertEquals(key + ".x", x, v.getInt("x"));
        assertEquals(key + ".y", y, v.getInt("y"));
        assertEquals(key + ".z", z, v.getInt("z"));
        assertEquals(key + ".w", w, v.getInt("w"));
    }

    /** The _45 avatar: global (179791.76, 315359.32, 22.19)
     *  -- region corner (179712, 315136), local (79.76,
     *  223.32), height 22.19 m -- heading 0. Under the
     *  reference's construction the wire must read
     *  sp=(17979176, 31535932, 2319): north in y, height
     *  (+1 m bump) in z. The pre-8.9 wire read
     *  (17979176, 2219, -31535932) -- asserted GONE. */
    @Test
    public void log45AvatarDecodesToTheReferenceFrame() throws Exception {
        Voice3DPosition p = SLVoice.buildVoicePosition(
                global(179791.76, 315359.32, 22.19), 1.0f, 0.0f);
        // The position vector itself: raw components, head bump.
        assertEquals(179791.76f, p.getPosition().getX(), 0.01f);
        assertEquals(315359.32f, p.getPosition().getY(), 0.01f);
        assertEquals(23.19f, p.getPosition().getZ(), 0.01f);

        JSONObject o = payload(p);
        JSONObject sp = o.getJSONObject("sp");
        assertEquals(17979176, sp.getInt("x"));
        // Float rounding on the large north coordinate: the
        // exact int is within 1 of the decimal value.
        assertTrue("sp.y is the north coordinate x100, got " + sp.getInt("y"),
                Math.abs(sp.getInt("y") - 31535932) <= 1);
        assertEquals("sp.z is the bumped height x100", 2319, sp.getInt("z"));
        // The old failure mode, explicitly absent:
        assertTrue("sp.z must not be the negated north coordinate",
                sp.getInt("z") > 0 && sp.getInt("z") < 100000);
        assertTrue("sp.y must not be the height",
                sp.getInt("y") > 30000000);
        assertQuat(o, "sh", 0, 0, 0, 100);
        // lp = sp, lh = sh (earLocAvatar listener source).
        assertVec(o, "lp", sp.getInt("x"), sp.getInt("y"), sp.getInt("z"));
        assertQuat(o, "lh", 0, 0, 0, 100);
    }

    /** Raw components + the +1 m bump, exactly representable
     *  values: position (1000.5, 2000.25, 30.75) heading 0
     *  -> sp (100050, 200025, 3175); at/up/left in the raw
     *  LL frame; velocity zero. */
    @Test
    public void positionComponentsAreRawWithHeadBump() throws Exception {
        Voice3DPosition p = SLVoice.buildVoicePosition(
                global(1000.5, 2000.25, 30.75), 1.0f, 0.0f);
        assertEquals(1000.5f, p.getPosition().getX(), 0.0f);
        assertEquals(2000.25f, p.getPosition().getY(), 0.0f);
        assertEquals(31.75f, p.getPosition().getZ(), 0.0f);
        assertEquals(1.0f, p.getAtOrientation().getX(), 0.0f);
        assertEquals(0.0f, p.getAtOrientation().getY(), 0.0f);
        assertEquals(0.0f, p.getAtOrientation().getZ(), 0.0f);
        assertEquals(0.0f, p.getUpOrientation().getX(), 0.0f);
        assertEquals(0.0f, p.getUpOrientation().getY(), 0.0f);
        assertEquals(1.0f, p.getUpOrientation().getZ(), 0.0f);
        assertEquals(0.0f, p.getLeftOrientation().getX(), 0.0f);
        assertEquals(1.0f, p.getLeftOrientation().getY(), 0.0f);
        assertEquals(0.0f, p.getLeftOrientation().getZ(), 0.0f);
        assertEquals(0.0f, p.getVelocity().getX(), 0.0f);
        assertEquals(0.0f, p.getVelocity().getY(), 0.0f);
        assertEquals(0.0f, p.getVelocity().getZ(), 0.0f);

        JSONObject o = payload(p);
        assertVec(o, "sp", 100050, 200025, 3175);
        assertVec(o, "lp", 100050, 200025, 3175);
    }

    /** Heading 90 (at = (0, 1, 0)): the avatar quaternion is
     *  (0, 0, sin45, cos45) -> (0, 0, 70, 70); left = (-1, 0, 0). */
    @Test
    public void heading90Quaternion() throws Exception {
        Voice3DPosition p = SLVoice.buildVoicePosition(
                global(100.0, 200.0, 30.0), 0.0f, 1.0f);
        assertEquals(-1.0f, p.getLeftOrientation().getX(), 0.0f);
        assertEquals(0.0f, p.getLeftOrientation().getY(), 0.0f);
        JSONObject o = payload(p);
        assertVec(o, "sp", 10000, 20000, 3100);
        assertQuat(o, "sh", 0, 0, 70, 70);
        assertQuat(o, "lh", 0, 0, 70, 70);
    }

    /** Heading 180 (at = (-1, 0, 0)): (0, 0, sin90, cos90)
     *  -> (0, 0, 100, 0) -- a REAL 180-degree quaternion,
     *  not the pre-8.9 (at, w=0) shape, which for this
     *  heading claimed (-100, 0, 0, 0). */
    @Test
    public void heading180Quaternion() throws Exception {
        JSONObject o = payload(SLVoice.buildVoicePosition(
                global(100.0, 200.0, 30.0), -1.0f, 0.0f));
        assertQuat(o, "sh", 0, 0, 100, 0);
        assertQuat(o, "lh", 0, 0, 100, 0);
    }

    /** Heading 270 (at = (0, -1, 0)): (0, 0, -70, 70). */
    @Test
    public void heading270Quaternion() throws Exception {
        JSONObject o = payload(SLVoice.buildVoicePosition(
                global(100.0, 200.0, 30.0), 0.0f, -1.0f));
        assertQuat(o, "sh", 0, 0, -70, 70);
    }

    /** Heading 37 degrees: half-angle 18.5 -> z = (int)
     *  (sin(18.5 deg) * 100) = 31, w = (int)(cos(18.5 deg)
     *  * 100) = 94. */
    @Test
    public void heading37Quaternion() throws Exception {
        float rad = (float) Math.toRadians(37.0);
        JSONObject o = payload(SLVoice.buildVoicePosition(
                global(100.0, 200.0, 30.0),
                (float) Math.cos(rad), (float) Math.sin(rad)));
        assertQuat(o, "sh", 0, 0, 31, 94);
    }
}
