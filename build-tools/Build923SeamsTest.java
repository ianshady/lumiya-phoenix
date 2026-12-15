import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.SharedPreferences;
import androidx.preference.PreferenceManager;
import com.lumiyaviewer.lumiya.GlobalOptions;
import com.lumiyaviewer.lumiya.LumiyaApp;
import com.lumiyaviewer.lumiya.media.MediaSurfaceManager;
import com.lumiyaviewer.lumiya.media.SoundManager;
import com.lumiyaviewer.lumiya.slproto.SLGridConnection;
import com.lumiyaviewer.lumiya.slproto.SLParcelInfo;
import com.lumiyaviewer.lumiya.slproto.modules.SLModule;
import com.lumiyaviewer.lumiya.slproto.modules.SLParticleSim;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectInfo;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectPrimInfo;
import com.lumiyaviewer.lumiya.slproto.prims.PartSysData;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Random;
import java.util.UUID;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.concurrent.ConcurrentHashMap;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

/**
 * BUILD 9.23 rig proof.
 *
 * Particles running constantly (teleport effects): a finite
 * maxAge source expired in stepSource, was removed, and the
 * per-frame reconcile re-created it next frame from the
 * still-carried particleData -- forever. Firestorm only
 * (re)creates a source when a particle block is unpacked
 * (delivery), never on continued presence. Fix: every
 * delivered non-null block bumps SLObjectInfo
 * .particleBlockGeneration (even at the same CRC); expiry
 * tombstones that generation in SLParticleSim; reconcile
 * creates only for a newer generation. A script re-setting
 * the system delivers again and plays again; a cleared
 * system drops the tombstone; maxAge==0 continuous emitters
 * never expire.
 *
 * Sound slider: pin the live chain panel pref -> GlobalOptions
 * listener -> SoundManager.channelVolume for master/world/
 * ambient, so a slider write is audible on the next sound and
 * on attached-stream refresh.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class Build923SeamsTest {

    static sun.misc.Unsafe unsafe() throws Exception {
        Field f = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
        f.setAccessible(true);
        return (sun.misc.Unsafe) f.get(null);
    }

    static <T> T allocate(Class<T> cls) throws Exception {
        return (T) unsafe().allocateInstance(cls);
    }

    static void setField(Object target, Class<?> cls, String name,
            Object value) throws Exception {
        Field fld = cls.getDeclaredField(name);
        unsafe().putObject(target, unsafe().objectFieldOffset(fld), value);
    }

    static void setFloat(Object target, Class<?> cls, String name,
            float value) throws Exception {
        Field fld = cls.getDeclaredField(name);
        unsafe().putFloat(target, unsafe().objectFieldOffset(fld), value);
    }

    static PartSysData system(float maxAge, int crc) {
        PartSysData d = new PartSysData();
        d.crc = crc;
        d.pattern = PartSysData.PATTERN_EXPLODE;
        d.maxAge = maxAge;
        d.startAge = 0.0f;
        d.burstRate = 0.1f;
        d.burstPartCount = 2;
        d.burstSpeedMin = 1.0f;
        d.burstSpeedMax = 1.0f;
        d.partData.maxAge = 0.5f;
        return d;
    }

    static final class Fixture {
        SLParticleSim sim;
        SLObjectPrimInfo obj;
        HashMap<UUID, SLObjectInfo> nearby = new HashMap<>();
        java.util.Set<Integer> visible =
                Collections.singleton(Integer.valueOf(4242));

        Fixture(PartSysData data, int crc, int generation)
                throws Exception {
            obj = new SLObjectPrimInfo();
            obj.setLocalID(4242);
            setField(obj, SLObjectInfo.class, "uuid", UUID.randomUUID());
            obj.particleData = data;
            obj.particleBlockCRC = crc;
            obj.particleBlockGeneration = generation;
            nearby.put(obj.getId(), obj);

            SLParcelInfo parcel = allocate(SLParcelInfo.class);
            setField(parcel, SLParcelInfo.class, "allObjectsNearby",
                    new ConcurrentHashMap<>(nearby));
            SLGridConnection grid = allocate(SLGridConnection.class);
            setField(grid, SLGridConnection.class, "parcelInfo", parcel);

            sim = allocate(SLParticleSim.class);
            setField(sim, SLModule.class, "gridConn", grid);
            setField(sim, SLParticleSim.class, "sources", new HashMap<>());
            setField(sim, SLParticleSim.class, "expiredGenerations",
                    new HashMap<>());
            setField(sim, SLParticleSim.class, "pendingKills",
                    ConcurrentHashMap.newKeySet());
            setField(sim, SLParticleSim.class, "freeList",
                    new ArrayDeque<>());
            setField(sim, SLParticleSim.class, "particles",
                    new ArrayList<>());
            setField(sim, SLParticleSim.class, "random", new Random(7));
            setFloat(sim, SLParticleSim.class, "adaptiveRate", 0.0625f);
            setFloat(sim, SLParticleSim.class, "burstRateFactor", 0.5f);
            setFloat(sim, SLParticleSim.class, "fpsEstimate", 60.0f);
        }

        void step(float dt) {
            sim.step(dt, visible, new LLVector3(0f, 0f, 0f), 1000.0f);
        }

        void stepSeconds(float seconds) {
            float t = 0.0f;
            while (t < seconds) {
                step(0.05f);
                t += 0.05f;
            }
        }
    }

    @Test
    public void finiteSystemExpiresAndDoesNotResurrect()
            throws Exception {
        Fixture fx = new Fixture(system(1.0f, 111), 111, 1);
        fx.step(0.05f);
        assertEquals(1, fx.sim.sourceCount());
        assertTrue("emits while alive", fx.sim.particles.size() > 0);
        // Run well past maxAge with no new delivery: the source
        // dies once and reconcile must not re-create it from
        // the still-carried block (the constant tp effect).
        fx.stepSeconds(3.0f);
        assertEquals(0, fx.sim.sourceCount());
        int settled = fx.sim.particles.size();
        fx.stepSeconds(2.0f);
        assertEquals(0, fx.sim.sourceCount());
        assertTrue("no new particles after expiry",
                fx.sim.particles.size() <= settled);
    }

    @Test
    public void redeliveryPlaysAgain_clearDropsTombstone()
            throws Exception {
        Fixture fx = new Fixture(system(1.0f, 111), 111, 1);
        fx.stepSeconds(2.0f);
        assertEquals(0, fx.sim.sourceCount());
        // Script re-sets the same system: same CRC, new
        // delivery generation -> plays again.
        fx.obj.particleBlockGeneration = 2;
        fx.step(0.05f);
        assertEquals(1, fx.sim.sourceCount());
        fx.stepSeconds(2.0f);
        assertEquals(0, fx.sim.sourceCount());
        // Script clears, then re-sets: tombstone dropped on
        // clear, next delivery creates afresh.
        fx.obj.particleData = null;
        fx.obj.particleBlockCRC = 0;
        fx.step(0.05f);
        fx.obj.particleData = system(1.0f, 111);
        fx.obj.particleBlockCRC = 111;
        fx.obj.particleBlockGeneration = 3;
        fx.step(0.05f);
        assertEquals(1, fx.sim.sourceCount());
    }

    @Test
    public void continuousEmitterNeverExpires() throws Exception {
        Fixture fx = new Fixture(system(0.0f, 222), 222, 1);
        fx.stepSeconds(3.0f);
        assertEquals(1, fx.sim.sourceCount());
        assertTrue(fx.sim.particles.size() > 0);
    }

    @Test
    public void sameCrcDeliveryBumpsGeneration() throws Exception {
        SLObjectPrimInfo obj = new SLObjectPrimInfo();
        Method apply = SLObjectInfo.class.getDeclaredMethod(
                "applyParticleBlock", byte[].class);
        apply.setAccessible(true);
        byte[] block = legacyBlock(0x1234);
        apply.invoke(obj, block);
        assertEquals(1, obj.particleBlockGeneration);
        assertTrue(obj.particleData != null);
        // Identical block delivered again (script re-set, or a
        // steady-state compressed repeat): generation bumps
        // even though the CRC is unchanged.
        apply.invoke(obj, block);
        assertEquals(2, obj.particleBlockGeneration);
        // Null block clears data (delete-source semantics).
        apply.invoke(obj, new byte[0]);
        assertTrue(obj.particleData == null);
        assertEquals(0, obj.particleBlockCRC);
    }

    static byte[] legacyBlock(int crc) {
        ByteBuffer b = ByteBuffer.allocate(86);
        b.order(ByteOrder.LITTLE_ENDIAN);
        b.putInt(crc);
        b.putInt(1);
        b.put((byte) PartSysData.PATTERN_EXPLODE);
        b.putShort((short) 256); // maxAge 1s
        b.putShort((short) 0);
        b.put((byte) 0);
        b.put((byte) 32);
        b.putShort((short) 26);
        b.putShort((short) 0);
        b.putShort((short) 256);
        b.putShort((short) 256);
        b.put((byte) 2);
        for (int i = 0; i < 6; i++) {
            b.putShort((short) 0x8000);
        }
        b.putLong(0L);
        b.putLong(0L);
        b.putLong(0L);
        b.putLong(0L);
        b.putInt(0); // part flags
        b.putShort((short) 128); // part maxAge 0.5s
        b.put(new byte[]{(byte) 255, (byte) 255, (byte) 255, (byte) 255});
        b.put(new byte[]{(byte) 255, (byte) 255, (byte) 255, 0});
        b.put(new byte[]{16, 16, 16, 16});
        assertEquals(86, b.position());
        return b.array();
    }

    @Test
    public void volumeSliderChainIsLive() throws Exception {
        Context ctx = RuntimeEnvironment.getApplication();
        Field m = LumiyaApp.class.getDeclaredField("mContext");
        m.setAccessible(true);
        m.set(null, ctx);
        // Rig hygiene: drop any prefs instance cached against
        // an earlier test's context so initialize() registers
        // the listener on this test's preferences.
        Field pf = LumiyaApp.class.getDeclaredField("prefs");
        pf.setAccessible(true);
        pf.set(null, null);
        SharedPreferences p =
                PreferenceManager.getDefaultSharedPreferences(ctx);
        p.edit().clear()
                .putString("master_sound_volume", "100")
                .putString("world_sound_volume", "100")
                .putString("ambient_sound_volume", "100")
                .putString("media_volume", "100")
                .commit();
        GlobalOptions o = GlobalOptions.INSTANCE.getInstance();
        o.initialize();
        assertEquals(1.0f, SoundManager.INSTANCE.channelVolume(
                SoundManager.SoundClass.SOUNDS), 0.0001f);
        // Panel slider write (percent string): live immediately.
        p.edit().putString("master_sound_volume", "10").apply();
        assertEquals(0.1f, o.masterSoundVolume, 0.0001f);
        assertEquals(0.1f, SoundManager.INSTANCE.channelVolume(
                SoundManager.SoundClass.SOUNDS), 0.0001f);
        assertEquals(0.1f, SoundManager.INSTANCE.channelVolume(
                SoundManager.SoundClass.AMBIENT), 0.0001f);
        p.edit().putString("world_sound_volume", "0").apply();
        assertEquals(0.0f, SoundManager.INSTANCE.channelVolume(
                SoundManager.SoundClass.SOUNDS), 0.0001f);
        assertEquals(0.1f, SoundManager.INSTANCE.channelVolume(
                SoundManager.SoundClass.AMBIENT), 0.0001f);
        p.edit().putString("ambient_sound_volume", "50").apply();
        assertEquals(0.05f, SoundManager.INSTANCE.channelVolume(
                SoundManager.SoundClass.AMBIENT), 0.0001f);
        // Web media: Master x Music product (no slider reached
        // it before 9.23); master off silences it.
        p.edit().putString("master_sound_volume", "50")
                .putString("media_volume", "50").apply();
        assertEquals(0.25f,
                MediaSurfaceManager.effectiveMediaVolume(), 0.0001f);
        p.edit().putBoolean("master_sound_enabled", false).apply();
        assertEquals(0.0f,
                MediaSurfaceManager.effectiveMediaVolume(), 0.0001f);
        p.edit().putBoolean("master_sound_enabled", true).apply();
    }

    @Test
    public void voiceSlidersUseFloatDivision() throws Exception {
        // Int progress/max sent 0 below full scale in both
        // copies of the voice slider.
        String panel = read("app/src/main/java/com/lumiyaviewer/"
                + "lumiya/ui/render/VolumePanelView.java");
        String voice = read("app/src/main/java/com/lumiyaviewer/"
                + "lumiya/ui/voice/VoiceStatusView.java");
        assertTrue(panel.contains(
                "setSpeakerVolume(progress / (float) seekBar.getMax())"));
        assertTrue(voice.contains(
                "float volume = progress / (float) seekBar.getMax();"));
        // Web-media volume rides the mute JS sweep.
        String surface = read("app/src/main/java/com/lumiyaviewer/"
                + "lumiya/media/WebViewMediaSurface.java");
        assertTrue(surface.contains("es[i].volume="));
        String manager = read("app/src/main/java/com/lumiyaviewer/"
                + "lumiya/media/MediaSurfaceManager.java");
        assertTrue(manager.contains("setVolume(volume)"));
        assertTrue(manager.contains("effectiveMediaVolume()"));
    }

    static String read(String rel) throws Exception {
        return new String(Files.readAllBytes(Paths.get(
                "../" + rel)), "UTF-8");
    }
}
