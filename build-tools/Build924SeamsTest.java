import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.lumiyaviewer.lumiya.GlobalOptions;
import com.lumiyaviewer.lumiya.StreamingMediaService;
import com.lumiyaviewer.lumiya.media.MediaPlayerWrapper;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Paths;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/**
 * BUILD 9.24 rig proof.
 *
 * Land music pulsed normal/super-low while voice was active.
 * Desk conviction: nothing in the app toggles periodically;
 * the music focus request never set setWillPauseWhenDucked,
 * so Android auto-ducked the stream itself (no callback)
 * whenever a transient-may-duck requester appeared, and
 * voice activity cycling that requester oscillated the
 * volume. Firestorm has no voice ducking at all.
 *
 * Fix: opt out of system auto-duck (duck requests arrive as
 * callbacks), ignore duck requests while our own voice is
 * active, track one steady relative duck for external
 * requesters, and route every volume writer (options change
 * included) through the same applied-volume computation so
 * no writer can fight the duck state.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class Build924SeamsTest {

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

    static float volumeOf(MediaPlayerWrapper w) throws Exception {
        Field fld = MediaPlayerWrapper.class.getDeclaredField("currentVolume");
        fld.setAccessible(true);
        return fld.getFloat(w);
    }

    static class Fixture {
        StreamingMediaService service;
        MediaPlayerWrapper wrapper;
        GlobalOptions options;
        boolean savedVoice;
        boolean savedMusic;
        boolean savedMasterEnabled;
        float savedMedia;
        float savedMaster;

        Fixture() throws Exception {
            service = allocate(StreamingMediaService.class);
            wrapper = allocate(MediaPlayerWrapper.class);
            setField(service, StreamingMediaService.class,
                    "mediaWrapper", wrapper);
            options = GlobalOptions.INSTANCE.getInstance();
            savedVoice = options.voiceEnabled;
            savedMusic = options.musicEnabled;
            savedMasterEnabled = options.masterSoundEnabled;
            savedMedia = options.mediaVolume;
            savedMaster = options.masterSoundVolume;
            options.musicEnabled = true;
            options.masterSoundEnabled = true;
            options.mediaVolume = 0.8f;
            options.masterSoundVolume = 0.5f; // effective 0.4
            options.voiceEnabled = false;
        }

        void restore() {
            options.voiceEnabled = savedVoice;
            options.musicEnabled = savedMusic;
            options.masterSoundEnabled = savedMasterEnabled;
            options.mediaVolume = savedMedia;
            options.masterSoundVolume = savedMaster;
        }

        void optionsChanged() throws Exception {
            service.onGlobalOptionsChanged(allocate(
                    GlobalOptions.GlobalOptionsChangedEvent.class));
        }
    }

    @Test
    public void voiceActiveDuckRequestsNeverMoveVolume() throws Exception {
        Fixture f = new Fixture();
        try {
            f.options.voiceEnabled = true;
            f.optionsChanged();
            assertEquals(0.4f, volumeOf(f.wrapper), 0.0001f);
            // Voice activity cycling duck/gain: steady normal.
            for (int i = 0; i < 5; i++) {
                f.service.handleAudioFocusChange(-3);
                assertEquals(0.4f, volumeOf(f.wrapper), 0.0001f);
                f.service.handleAudioFocusChange(1);
                assertEquals(0.4f, volumeOf(f.wrapper), 0.0001f);
            }
            // Voice off: still normal, restored exactly once
            // (it never left normal).
            f.options.voiceEnabled = false;
            f.optionsChanged();
            assertEquals(0.4f, volumeOf(f.wrapper), 0.0001f);
        } finally {
            f.restore();
        }
    }

    @Test
    public void externalDuckIsSteadyRelativeAndRestoresOnce()
            throws Exception {
        Fixture f = new Fixture();
        try {
            f.optionsChanged();
            assertEquals(0.4f, volumeOf(f.wrapper), 0.0001f);
            // External duck: relative to slider volume
            // (0.4 x 0.2), not the old absolute 0.2.
            f.service.handleAudioFocusChange(-3);
            assertEquals(0.08f, volumeOf(f.wrapper), 0.0001f);
            // Repeated duck requests: no further movement.
            f.service.handleAudioFocusChange(-3);
            assertEquals(0.08f, volumeOf(f.wrapper), 0.0001f);
            // Options write mid-duck must not unduck; slider
            // change applies through the duck.
            f.options.mediaVolume = 1.0f; // effective 0.5
            f.optionsChanged();
            assertEquals(0.1f, volumeOf(f.wrapper), 0.0001f);
            // Focus gain restores once.
            f.service.handleAudioFocusChange(1);
            assertEquals(0.5f, volumeOf(f.wrapper), 0.0001f);
            f.service.handleAudioFocusChange(1);
            assertEquals(0.5f, volumeOf(f.wrapper), 0.0001f);
        } finally {
            f.restore();
        }
    }

    @Test
    public void voiceTurningOnEndsExternalDuck() throws Exception {
        Fixture f = new Fixture();
        try {
            f.optionsChanged();
            f.service.handleAudioFocusChange(-3);
            assertEquals(0.08f, volumeOf(f.wrapper), 0.0001f);
            // Voice on (pref write -> options event): duck ends.
            f.options.voiceEnabled = true;
            f.optionsChanged();
            assertEquals(0.4f, volumeOf(f.wrapper), 0.0001f);
            // And stays ended through duck cycling.
            f.service.handleAudioFocusChange(-3);
            assertEquals(0.4f, volumeOf(f.wrapper), 0.0001f);
        } finally {
            f.restore();
        }
    }

    @Test
    public void sourcePins() throws Exception {
        String base = "../app/src/main/java/"
                + "com/lumiyaviewer/lumiya/";
        String wrapper = new String(Files.readAllBytes(Paths.get(
                base + "media/AudioManagerWrapper.java")), "UTF-8");
        // Opt out of Android automatic ducking: the system
        // must not duck the stream behind the app's back.
        assertTrue(wrapper.contains("setWillPauseWhenDucked(true)"));
        String service = new String(Files.readAllBytes(Paths.get(
                base + "StreamingMediaService.java")), "UTF-8");
        assertTrue(service.contains("isDuckedForFocusLoss"));
        assertTrue(service.contains("appliedMusicVolume"));
        // The old absolute duck write is gone.
        assertTrue(!service.contains("setVolume(0.2f)"));
    }
}
