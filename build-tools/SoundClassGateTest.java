import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.UUID;

import com.lumiyaviewer.lumiya.media.SoundManager;
import com.lumiyaviewer.lumiya.slproto.modules.SLAvatarControl;
import com.lumiyaviewer.lumiya.slproto.modules.SLSoundPlayer;
import com.lumiyaviewer.lumiya.slproto.types.AgentPosition;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;

/**
 * BUILD 38 -- ambient-sound bursts rig test.
 *
 * Two convicted defects (sound-bursts-audit.md):
 *  (1) Class assignment: sourceClassFor put free-standing-object one-shot
 *      triggers and non-loop attached bytes in SOUNDS (World) unless a
 *      cadence tracker promoted them, so the Ambient toggle never governed
 *      them. Nessa's rule (2026-12-04): any sound byte not connected to an
 *      avatar is AMBIENT; avatar-connected sources keep SOUNDS.
 *  (2) Null-distance full volume: distanceMeters() is null while the agent
 *      position is not yet established, and the start paths used to play
 *      positioned sources at falloff 1.0 in that window. Build 38's start
 *      paths gate on distanceMeters(...) == null (postpone attached starts,
 *      drop positioned one-shots); this test pins the decision logic those
 *      gates read: the classification function and the distance functions.
 *
 * Instances are allocated without constructors (Unsafe) because the
 * production constructors need a live circuit; the methods under test touch
 * only the fields set up here.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class SoundClassGateTest {

    private static <T> T allocate(Class<T> cls) throws Exception {
        Field f = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
        f.setAccessible(true);
        sun.misc.Unsafe unsafe = (sun.misc.Unsafe) f.get(null);
        return (T) unsafe.allocateInstance(cls);
    }

    private static void setField(Object target, String name, Object value) throws Exception {
        Field fld = target.getClass().getDeclaredField(name);
        fld.setAccessible(true);
        fld.set(target, value);
    }

    private static SoundManager.SoundClass classify(SLSoundPlayer player, UUID obj, boolean loop,
                                                      boolean attachmentSide, long now) throws Exception {
        Method m = SLSoundPlayer.class.getDeclaredMethod("sourceClassFor",
                UUID.class, boolean.class, boolean.class, long.class);
        m.setAccessible(true);
        return (SoundManager.SoundClass) m.invoke(player, obj, loop, attachmentSide, now);
    }

    @Test
    public void worldBytesAreAmbient_avatarConnectedStaySounds() throws Exception {
        SLSoundPlayer player = allocate(SLSoundPlayer.class);
        UUID obj = UUID.randomUUID();
        long now = System.currentTimeMillis();

        // Avatar-connected sources keep SOUNDS (attachments, avatars, gestures).
        assertEquals(SoundManager.SoundClass.SOUNDS, classify(player, obj, false, true, now));
        assertEquals(SoundManager.SoundClass.SOUNDS, classify(player, obj, true, true, now));

        // World/object bytes are AMBIENT -- one-shot (the build-38 change:
        // previously SOUNDS unless cadence-promoted) and looping alike.
        assertEquals(SoundManager.SoundClass.AMBIENT, classify(player, obj, false, false, now));
        assertEquals(SoundManager.SoundClass.AMBIENT, classify(player, obj, true, false, now));
        assertEquals(SoundManager.SoundClass.AMBIENT, classify(player, null, false, false, now));
    }

    @Test
    public void distanceIsNullUntilAgentPositionKnown_thenRealFalloff() throws Exception {
        SLAvatarControl control = allocate(SLAvatarControl.class);
        AgentPosition agentPos = new AgentPosition(); // invalid until set()
        setField(control, "agentPosition", agentPos);

        SLSoundPlayer player = allocate(SLSoundPlayer.class);
        setField(player, "avatarControl", control);

        Method dm = SLSoundPlayer.class.getDeclaredMethod("distanceMeters", LLVector3.class);
        dm.setAccessible(true);
        Method df = SLSoundPlayer.class.getDeclaredMethod("distanceFalloff", LLVector3.class);
        df.setAccessible(true);

        LLVector3 src = new LLVector3(10f, 0f, 0f);

        // Agent position not yet established: distance is null. This is the
        // exact value build 38's start paths gate on (postpone / drop) --
        // previously they fell through to distanceFalloff's null -> 1.0.
        assertNull(dm.invoke(player, src));

        // Establish the agent position at the origin: real distance appears.
        agentPos.set(new LLVector3(0f, 0f, 0f), null);
        Float d = (Float) dm.invoke(player, src);
        assertNotNull(d);
        assertEquals(10.0f, d.floatValue(), 0.001f);

        // Her distance rule's shape: full close, mild nearby, silent far.
        assertEquals(1.0f, (Float) df.invoke(player, new LLVector3(0.5f, 0f, 0f)), 0.0001f);
        float mid = (Float) df.invoke(player, new LLVector3(10f, 0f, 0f));
        assertTrue("nearby should be mild, was " + mid, mid > 0.0f && mid < 0.2f);
        assertEquals(0.0f, (Float) df.invoke(player, new LLVector3(500f, 0f, 0f)), 0.0001f);
    }
}
