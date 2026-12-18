import com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode;
import com.lumiyaviewer.lumiya.slproto.windlight
        .EnvironmentManager;
import com.lumiyaviewer.lumiya.slproto.windlight
        .WindlightPreset;
import com.lumiyaviewer.lumiya.ui.common.WindlightDialog;
import java.io.ByteArrayInputStream;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

/* BUILD 9.65: EEP region environment parse/interpolate
 * + Windlight menu choices. Fixture mirrors the
 * ExtEnvironment response shape (Firestorm
 * llenvironment.cpp): environment/day_cycle/tracks,
 * track 0 sky, track 1 water, key_keyframe frames. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class Build965EnvironmentTest {

    private static String frame(double key, String ambient,
            String sunlight, String extra) {
        return "<map><key>type</key><string>sky</string>"
                + "<key>ambient</key>" + ambient
                + "<key>sunlight_color</key>" + sunlight
                + "<key>blue_density</key><array><real>0.2"
                + "</real><real>0.3</real><real>0.4</real>"
                + "<real>0.5</real></array>"
                + "<key>blue_horizon</key><array><real>0.6"
                + "</real><real>0.7</real><real>0.8</real>"
                + "<real>0.9</real></array>"
                + "<key>haze_density</key><array><real>0.1"
                + "</real><real>0.1</real><real>0.1</real>"
                + "<real>0.1</real></array>"
                + "<key>haze_horizon</key><array><real>0.2"
                + "</real><real>0.2</real><real>0.2</real>"
                + "<real>0.2</real></array>"
                + "<key>cloud_color</key><array><real>1</real>"
                + "<real>1</real><real>1</real><real>1</real>"
                + "</array>"
                + "<key>cloud_pos_density1</key><array>"
                + "<real>0</real><real>0</real><real>0</real>"
                + "<real>0</real></array>"
                + "<key>cloud_pos_density2</key><array>"
                + "<real>0</real><real>0</real><real>0</real>"
                + "<real>0</real></array>"
                + "<key>cloud_shadow</key><array><real>0"
                + "</real><real>0</real><real>0</real>"
                + "<real>0</real></array>"
                + extra + "</map>";
    }

    /* BUILD 9.66: fixture corrected to the real EEP
     * shape (tracks[0]=water refs, tracks[1]=sky refs,
     * frames map); the 9.65 invented shape was the
     * pitch-black fault. */
    private static final String XML =
            "<llsd><map><key>environment</key><map>"
            + "<key>day_length</key><integer>14400</integer>"
            + "<key>day_offset</key><integer>0</integer>"
            + "<key>is_default</key><boolean>0</boolean>"
            + "<key>day_cycle</key><map>"
            + "<key>name</key><string>TestDay</string>"
            + "<key>tracks</key><array>"
            + "<array><map>"
            + "<key>key_keyframe</key><real>0.0</real>"
            + "<key>key_name</key><string>111</string>"
            + "</map></array>"
            + "<array>"
            + "<map><key>key_keyframe</key><real>0.25</real>"
            + "<key>key_name</key><string>222</string></map>"
            + "<map><key>key_keyframe</key><real>0.5</real>"
            + "<key>key_name</key><string>333</string></map>"
            + "</array></array>"
            + "<key>frames</key><map>"
            + "<key>111</key><map>"
            + "<key>type</key><string>water</string>"
            + "<key>fog_color</key><array><real>0.1</real>"
            + "<real>0.4</real><real>0.2</real>"
            + "<real>1</real></array>"
            + "<key>fog_density</key><real>0.5</real>"
            + "</map>"
            + "<key>222</key>"
            + frame(0.25,
                    "<array><real>0.9</real><real>0.3</real>"
                    + "<real>0.3</real><real>0.3</real></array>",
                    "<array><real>0.9</real><real>0.6</real>"
                    + "<real>0.3</real><real>0.3</real></array>",
                    "<key>star_brightness</key><real>10</real>"
                    + "<key>sun_rotation</key><array>"
                    + "<real>0</real><real>0</real>"
                    + "<real>0</real><real>1</real></array>")
            + "<key>333</key>"
            + frame(0.5,
                    "<array><real>0.3</real><real>0.3</real>"
                    + "<real>0.9</real><real>0.3</real></array>",
                    "<array><real>0.9</real><real>0.9</real>"
                    + "<real>0.9</real><real>0.3</real></array>",
                    "<key>star_brightness</key><real>0</real>"
                    + "<key>sun_rotation</key><array>"
                    + "<real>0</real><real>0</real>"
                    + "<real>0</real><real>1</real></array>")
            + "</map></map></map></map></llsd>";

    @Test public void parsesRegionDay() throws Exception {
        LLSDNode node = LLSDNode.parseXML(
                new ByteArrayInputStream(
                        XML.getBytes("UTF-8")), null);
        EnvironmentManager.Day day =
                EnvironmentManager.parseEnvironment(node);
        assertNotNull("region day parses", day);
        assertEquals(2, day.sky.size());
        assertEquals(1, day.water.size());
        assertEquals(14400, day.dayLength);
        assertFalse(day.isDefault);
        assertEquals("TestDay", day.name);
    }

    @Test public void interpolatesSkyAndWater()
            throws Exception {
        LLSDNode node = LLSDNode.parseXML(
                new ByteArrayInputStream(
                        XML.getBytes("UTF-8")), null);
        EnvironmentManager.Day day =
                EnvironmentManager.parseEnvironment(node);
        WindlightPreset preset = new WindlightPreset();
        // midway dawn->noon: ambient red/blue equal-ish
        EnvironmentManager.applyDay(day, preset, 0.375f);
        assertTrue("ambient interpolated r~b",
                Math.abs(preset.ambient[0]
                        - preset.ambient[2]) < 0.05f);
        assertTrue("ambient scaled/gamma positive",
                preset.ambient[0] > 0.0f);
        assertEquals("star brightness midway", 5.0f,
                preset.star_brightness, 0.01f);
        assertEquals("water fog colour applied", 0.4f,
                preset.waterFogColor[1], 0.001f);
        assertEquals(1.0f, preset.waterFogColor[3], 0.0f);
        assertEquals(0.5f, preset.waterFogDensity, 0.001f);
        assertTrue("underwater tinted by fog",
                preset.ambientBelowWater[1] > 0.1f);
        // dawn frame: red ambient dominates
        EnvironmentManager.applyDay(day, preset, 0.25f);
        assertTrue("dawn ambient red > blue",
                preset.ambient[0] > preset.ambient[2]);
    }

    @Test public void malformedFallsBack() {
        assertNull(EnvironmentManager.parseEnvironment(null));
        WindlightPreset preset = new WindlightPreset();
        assertFalse("no region day loaded -> fallback",
                EnvironmentManager.INSTANCE.applyRegionDay(
                        preset, 0.5f));
    }

    @Test public void menuChoices() {
        assertEquals(0,
                WindlightDialog.checkedIndex("region"));
        assertEquals(1,
                WindlightDialog.checkedIndex("shared"));
        assertEquals(4,
                WindlightDialog.checkedIndex("0.5"));
        assertEquals(0,
                WindlightDialog.checkedIndex("bogus"));
        assertEquals(WindlightDialog.LABELS.length,
                WindlightDialog.VALUES.length);
    }
}
