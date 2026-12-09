import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import android.content.SharedPreferences;

import com.lumiyaviewer.lumiya.slproto.types.CameraParams;
import com.lumiyaviewer.lumiya.slproto.types.LLQuaternion;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import com.lumiyaviewer.lumiya.ui.render.CameraSavedOffset;

import static org.junit.Assert.*;

/**
 * BUILD 40 gate: camera save/reset state logic.
 * - CameraParams offset: default, set/get, nudge accumulation, clamps,
 *   reset to default.
 * - copyFrom composition: the composed eye position uses the SOURCE
 *   params' offset (the build-40 ownership change), so a saved offset
 *   on the control's params reaches the renderer unchanged;
 *   with default offsets on both sides the composition is the stock
 *   one (position + R(heading,tilt) * (-2,0,1)).
 * - CameraSavedOffset: save pins (round-trips through
 *   SharedPreferences), reset clears, persisted state re-applies to a
 *   fresh CameraParams (the world-entry path).
 * BUILD 43: the build 40/42 camera panel is gone (Save/Reset now sit
 * beside the pre-existing camera button); this gate covers the
 * surviving machinery only -- the panel's nudge step and its
 * panel-position persistence are removed with the panel.
 * BUILD 44 (released as build 35): Save captures the current composed
 * framing as the offset (captureOffsetFromCurrentFraming), and the
 * exit path adopts the saved offset. The last two tests prove the
 * enter/save/exit adoption logic at the params level: with a capture,
 * the stock exit re-seat + saved-offset adoption reproduces the
 * framed eye exactly; without one, the exit composition is stock.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class CameraOffsetTest {

    private static final float EPS = 1e-4f;

    @Test
    public void offsetDefaultsSetNudgeClampReset() {
        CameraParams p = new CameraParams();
        LLVector3 o = p.getOffset();
        assertEquals(-2.0f, o.getX(), EPS);
        assertEquals(0.0f, o.getY(), EPS);
        assertEquals(1.0f, o.getZ(), EPS);

        p.setOffset(-4.0f, 1.5f, 2.5f);
        o = p.getOffset();
        assertEquals(-4.0f, o.getX(), EPS);
        assertEquals(1.5f, o.getY(), EPS);
        assertEquals(2.5f, o.getZ(), EPS);

        // Small nudges accumulate.
        p.nudgeOffset(0.0f, 0.2f, 0.2f);
        p.nudgeOffset(0.0f, 0.2f, -0.2f);
        o = p.getOffset();
        assertEquals(-4.0f, o.getX(), EPS);
        assertEquals(1.9f, o.getY(), EPS);
        assertEquals(2.5f, o.getZ(), EPS);

        // Larger nudges accumulate the same way.
        p.nudgeOffset(0.0f, 0.5f, 0.5f);
        p.nudgeOffset(0.0f, 0.5f, -0.5f);
        o = p.getOffset();
        assertEquals(-4.0f, o.getX(), EPS);
        assertEquals(2.9f, o.getY(), EPS);
        assertEquals(2.5f, o.getZ(), EPS);

        // Clamps: x [-12, 2], y [-8, 8], z [-2, 8].
        p.setOffset(-100.0f, 100.0f, 100.0f);
        o = p.getOffset();
        assertEquals(-12.0f, o.getX(), EPS);
        assertEquals(8.0f, o.getY(), EPS);
        assertEquals(8.0f, o.getZ(), EPS);
        p.nudgeOffset(100.0f, -100.0f, -100.0f);
        o = p.getOffset();
        assertEquals(2.0f, o.getX(), EPS);
        assertEquals(-8.0f, o.getY(), EPS);
        assertEquals(-2.0f, o.getZ(), EPS);

        p.resetOffset();
        o = p.getOffset();
        assertEquals(-2.0f, o.getX(), EPS);
        assertEquals(0.0f, o.getY(), EPS);
        assertEquals(1.0f, o.getZ(), EPS);
    }

    @Test
    public void copyFromComposesWithSourceOffset() {
        // Source (control) params at a known focal point, heading/tilt 0.
        CameraParams src = new CameraParams();
        src.set(new LLVector3(10.0f, 20.0f, 30.0f), 0.0f, 0.0f);
        src.setPosition(new LLVector3(10.0f, 20.0f, 30.0f)); // useOffset = true, as per-frame

        // Default offset: eye = position + (-2, 0, 1) at heading 0.
        CameraParams dst = new CameraParams();
        dst.copyFrom(src);
        LLVector3 eye = dst.getPosition();
        assertEquals(8.0f, eye.getX(), 1e-3f);
        assertEquals(20.0f, eye.getY(), 1e-3f);
        assertEquals(31.0f, eye.getZ(), 1e-3f);

        // A custom offset on the SOURCE drives the composition even
        // though the destination still holds the default offset --
        // the build-40 ownership rule the camera save relies on.
        src.setOffset(-5.0f, 2.0f, 3.0f);
        CameraParams dst2 = new CameraParams();
        dst2.copyFrom(src);
        eye = dst2.getPosition();
        assertEquals(5.0f, eye.getX(), 1e-3f);
        assertEquals(22.0f, eye.getY(), 1e-3f);
        assertEquals(33.0f, eye.getZ(), 1e-3f);
    }

    @Test
    public void savePinsResetClearsAndPersistedStateReapplies() {
        SharedPreferences prefs = RuntimeEnvironment.getApplication()
                .getSharedPreferences("camera_offset_test", 0);
        prefs.edit().clear().commit();

        // Nothing saved: load is null (default behaviour).
        assertNull(CameraSavedOffset.load(prefs));

        // Save pins the exact offset.
        CameraSavedOffset.save(prefs, -4.5f, 1.0f, 2.5f);
        float[] loaded = CameraSavedOffset.load(prefs);
        assertNotNull(loaded);
        assertEquals(-4.5f, loaded[0], EPS);
        assertEquals(1.0f, loaded[1], EPS);
        assertEquals(2.5f, loaded[2], EPS);

        // Persisted state re-applies: a fresh params (new world entry)
        // takes the saved offset and composes with it.
        CameraParams fresh = new CameraParams();
        fresh.setOffset(loaded[0], loaded[1], loaded[2]);
        LLVector3 o = fresh.getOffset();
        assertEquals(-4.5f, o.getX(), EPS);
        assertEquals(1.0f, o.getY(), EPS);
        assertEquals(2.5f, o.getZ(), EPS);

        // Reset clears: load is null again and a reset params is default.
        CameraSavedOffset.clear(prefs);
        assertNull(CameraSavedOffset.load(prefs));
        fresh.resetOffset();
        o = fresh.getOffset();
        assertEquals(-2.0f, o.getX(), EPS);
        assertEquals(0.0f, o.getY(), EPS);
        assertEquals(1.0f, o.getZ(), EPS);
    }

    @Test
    public void captureKeepsFramingAcrossCameraModeExit() {
        SharedPreferences prefs = RuntimeEnvironment.getApplication()
                .getSharedPreferences("camera_offset_capture_test", 0);
        prefs.edit().clear().commit();

        LLVector3 agent = new LLVector3(100.0f, 100.0f, 50.0f);
        float agentHeading = 40.0f;

        // Follow state, then camera mode: the user turns the camera to
        // heading 40 / tilt 10 and moves the focal point off the agent
        // (manual-mode positioning writes position/heading/tilt, never
        // the offset -- the build 40-43 disconnect).
        CameraParams p = new CameraParams();
        p.setPosition(agent); // follow focal = agent, useOffset = true
        LLVector3 focalShift = new LLVector3(-1.5f, 0.5f, 0.3f);
        focalShift.mul(LLQuaternion.INSTANCE.mayaQ(0.0f, 0.0f, agentHeading, LLQuaternion.Order.YZX));
        LLVector3 focal = new LLVector3(agent);
        focal.add(focalShift);
        p.set(focal, agentHeading, 10.0f);
        p.setPosition(focal); // useOffset = true, as the manual-control flow leaves it

        // The composed eye the user framed (what copyFrom shows).
        CameraParams before = new CameraParams();
        before.copyFrom(p);
        LLVector3 eyeBefore = before.getPosition();

        // Save: capture the framing as the follow offset and persist it.
        float[] captured = p.captureOffsetFromCurrentFraming(agent, agentHeading);
        CameraSavedOffset.save(prefs, captured[0], captured[1], captured[2]);

        // The composed eye must not jump at the moment of Save.
        CameraParams afterSave = new CameraParams();
        afterSave.copyFrom(p);
        LLVector3 eyeAfterSave = afterSave.getPosition();
        assertEquals(eyeBefore.getX(), eyeAfterSave.getX(), 1e-3f);
        assertEquals(eyeBefore.getY(), eyeAfterSave.getY(), 1e-3f);
        assertEquals(eyeBefore.getZ(), eyeAfterSave.getZ(), 1e-3f);

        // Exit camera mode: the stock re-seat (position := agent,
        // heading := agentHeading, tilt := 0), then the exit path
        // adopts the saved offset.
        float[] saved = CameraSavedOffset.load(prefs);
        assertNotNull(saved);
        p.setPosition(agent, agentHeading);
        p.setOffset(saved[0], saved[1], saved[2]);

        // The follow camera now composes exactly the framed eye.
        CameraParams follow = new CameraParams();
        follow.copyFrom(p);
        LLVector3 eyeFollow = follow.getPosition();
        assertEquals(eyeBefore.getX(), eyeFollow.getX(), 1e-3f);
        assertEquals(eyeBefore.getY(), eyeFollow.getY(), 1e-3f);
        assertEquals(eyeBefore.getZ(), eyeFollow.getZ(), 1e-3f);
    }

    @Test
    public void noSavedOffsetExitIsStock() {
        SharedPreferences prefs = RuntimeEnvironment.getApplication()
                .getSharedPreferences("camera_offset_stock_test", 0);
        prefs.edit().clear().commit();
        // No Save ever happened: the exit path applies nothing.
        assertNull(CameraSavedOffset.load(prefs));

        LLVector3 agent = new LLVector3(100.0f, 100.0f, 50.0f);
        float agentHeading = 30.0f;

        // Stock exit re-seat on a params whose offset was never
        // captured: the follow eye is the stock composition,
        // agent + R(agentHeading, 0) * (-2, 0, 1).
        CameraParams p = new CameraParams();
        p.setPosition(agent, agentHeading);
        CameraParams dst = new CameraParams();
        dst.copyFrom(p);
        LLVector3 expected = new LLVector3(-2.0f, 0.0f, 1.0f);
        expected.mul(LLQuaternion.INSTANCE.mayaQ(0.0f, 0.0f, agentHeading, LLQuaternion.Order.YZX));
        expected.add(agent);
        LLVector3 eye = dst.getPosition();
        assertEquals(expected.getX(), eye.getX(), 1e-3f);
        assertEquals(expected.getY(), eye.getY(), 1e-3f);
        assertEquals(expected.getZ(), eye.getZ(), 1e-3f);
    }
}
