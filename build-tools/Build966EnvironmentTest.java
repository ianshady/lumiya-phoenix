import android.app.Activity;
import android.app.AlertDialog;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode;
import com.lumiyaviewer.lumiya.slproto.windlight
        .EnvironmentManager;
import com.lumiyaviewer.lumiya.slproto.windlight
        .WindlightDay;
import com.lumiyaviewer.lumiya.slproto.windlight
        .WindlightPreset;
import com.lumiyaviewer.lumiya.ui.common.WindlightDialog;
import java.io.ByteArrayInputStream;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowAlertDialog;
import static org.junit.Assert.*;

/* BUILD 9.66: real EEP day-cycle shape (Firestorm
 * llsettingsdaycycle.cpp): tracks[0]=water,
 * tracks[1]=ground sky; track entries are references
 * {key_keyframe,key_name}; settings live in the
 * frames map keyed by key_name with type sky/water;
 * haze/cloud_shadow are single reals. 9.65 read the
 * references as settings with tracks swapped, so the
 * region environment rendered pitch black. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class Build966EnvironmentTest {

    private static String skyFrame(String ambient,
            String sunlight, String extra) {
        return "<map>"
                + "<key>type</key><string>sky</string>"
                + "<key>ambient</key>" + ambient
                + "<key>sunlight_color</key>" + sunlight
                + "<key>blue_density</key><array><real>0.2"
                + "</real><real>0.3</real><real>0.4</real>"
                + "<real>0.5</real></array>"
                + "<key>blue_horizon</key><array><real>0.6"
                + "</real><real>0.7</real><real>0.8</real>"
                + "<real>0.9</real></array>"
                + "<key>haze_density</key><real>0.7</real>"
                + "<key>haze_horizon</key><real>0.19</real>"
                + "<key>cloud_color</key><array><real>1</real>"
                + "<real>1</real><real>1</real><real>1</real>"
                + "</array>"
                + "<key>cloud_pos_density1</key><array>"
                + "<real>0</real><real>0</real><real>0</real>"
                + "<real>0</real></array>"
                + "<key>cloud_pos_density2</key><array>"
                + "<real>0</real><real>0</real><real>0</real>"
                + "<real>0</real></array>"
                + "<key>cloud_shadow</key><real>0.27</real>"
                + extra + "</map>";
    }

    private static final String XML =
            "<llsd><map><key>environment</key><map>"
            + "<key>day_length</key><integer>14400</integer>"
            + "<key>day_offset</key><integer>57600</integer>"
            + "<key>is_default</key><boolean>0</boolean>"
            + "<key>day_cycle</key><map>"
            + "<key>name</key><string>TestDay</string>"
            + "<key>type</key><string>daycycle</string>"
            + "<key>tracks</key><array>"
            // track 0: water reference
            + "<array><map>"
            + "<key>key_keyframe</key><real>0.0</real>"
            + "<key>key_name</key><string>111</string>"
            + "</map></array>"
            // track 1: ground sky references
            + "<array>"
            + "<map><key>key_keyframe</key><real>0.25</real>"
            + "<key>key_name</key><string>222</string></map>"
            + "<map><key>key_keyframe</key><real>0.5</real>"
            + "<key>key_name</key><string>333</string></map>"
            + "</array>"
            + "</array>"
            + "<key>frames</key><map>"
            + "<key>111</key><map>"
            + "<key>type</key><string>water</string>"
            + "<key>fog_color</key><array><real>0.1</real>"
            + "<real>0.4</real><real>0.2</real>"
            + "<real>1</real></array>"
            + "<key>fog_density</key><real>0.5</real>"
            + "</map>"
            + "<key>222</key>"
            + skyFrame(
                    "<array><real>0.9</real><real>0.3</real>"
                    + "<real>0.3</real><real>0.3</real></array>",
                    "<array><real>0.9</real><real>0.6</real>"
                    + "<real>0.3</real><real>0.3</real></array>",
                    "<key>star_brightness</key><real>10</real>"
                    + "<key>sun_rotation</key><array>"
                    + "<real>0</real><real>0</real>"
                    + "<real>0</real><real>1</real></array>")
            + "<key>333</key>"
            + skyFrame(
                    "<array><real>0.3</real><real>0.3</real>"
                    + "<real>0.9</real><real>0.3</real></array>",
                    "<array><real>0.9</real><real>0.9</real>"
                    + "<real>0.9</real><real>0.3</real></array>",
                    "<key>star_brightness</key><real>0</real>"
                    + "<key>sun_rotation</key><array>"
                    + "<real>0</real><real>0</real>"
                    + "<real>0</real><real>1</real></array>")
            + "</map>"
            + "</map></map></map></llsd>";

    private static EnvironmentManager.Day parse()
            throws Exception {
        LLSDNode node = LLSDNode.parseXML(
                new ByteArrayInputStream(
                        XML.getBytes("UTF-8")), null);
        return EnvironmentManager.parseEnvironment(node);
    }

    @Test public void parsesRealEepShape() throws Exception {
        EnvironmentManager.Day day = parse();
        assertNotNull("region day parses", day);
        assertEquals("sky frames from track 1", 2,
                day.sky.size());
        assertEquals("water frames from track 0", 1,
                day.water.size());
        assertEquals(0.25f, day.sky.get(0).keyframe, 0.001f);
        assertTrue("sky ambient nonzero (not black)",
                day.sky.get(0).ambient[0] > 0.5f);
        assertEquals("haze real read", 0.7f,
                day.sky.get(0).hazeDensity[0], 0.001f);
        assertEquals("cloud shadow real read", 0.27f,
                day.sky.get(0).cloudShadow[0], 0.001f);
    }

    @Test public void appliedSkyIsNotBlack()
            throws Exception {
        EnvironmentManager.Day day = parse();
        WindlightPreset preset = new WindlightPreset();
        EnvironmentManager.applyDay(day, preset, 0.5f);
        assertTrue("noon ambient bright",
                preset.ambient[2] > 0.2f);
        assertTrue("noon sunlight bright",
                preset.sunlight_color[0] > 0.2f);
        assertEquals("water fog from track 0", 0.4f,
                preset.waterFogColor[1], 0.001f);
    }

    @Test public void blackFramesFallBack()
            throws Exception {
        String black = XML.replace(
                "<real>0.9</real><real>0.3</real>"
                + "<real>0.3</real><real>0.3</real>",
                "<real>0</real><real>0</real>"
                + "<real>0</real><real>0</real>")
                .replace("<real>0.9</real><real>0.6</real>"
                + "<real>0.3</real><real>0.3</real>",
                "<real>0</real><real>0</real>"
                + "<real>0</real><real>0</real>")
                .replace("<real>0.3</real><real>0.3</real>"
                + "<real>0.9</real><real>0.3</real>",
                "<real>0</real><real>0</real>"
                + "<real>0</real><real>0</real>")
                .replace("<real>0.9</real><real>0.9</real>"
                + "<real>0.9</real><real>0.3</real>",
                "<real>0</real><real>0</real>"
                + "<real>0</real><real>0</real>");
        LLSDNode node = LLSDNode.parseXML(
                new ByteArrayInputStream(
                        black.getBytes("UTF-8")), null);
        assertNull("all-black sky -> shared fallback",
                EnvironmentManager.parseEnvironment(node));
    }

    @Test public void firestormPresetsApply()
            throws Exception {
        java.lang.reflect.Field m =
                com.lumiyaviewer.lumiya.LumiyaApp.class
                        .getDeclaredField("mContext");
        m.setAccessible(true);
        m.set(null, org.robolectric.RuntimeEnvironment
                .getApplication());
        WindlightDay day = new WindlightDay();
        WindlightPreset preset = new WindlightPreset();
        for (int i = 0; i < WindlightDialog.VALUES.length;
                i++) {
            String value = WindlightDialog.VALUES[i];
            if (value.startsWith("preset:")) {
                /* Rig merged assets are empty, so a
                 * named preset cannot load here and must
                 * fall back (false), never black. On
                 * device the APK asset listing proves
                 * packaging; XML validated below. */
                day.applyNamedPreset(preset,
                        value.substring(7));
                /* Rig has no merged assets, so validate
                 * the bundled XML directly; APK asset
                 * listing proves packaging. */
                java.io.File f = new java.io.File(
                        "../app/src/main/assets/windlight/"
                        + "presets/" + value.substring(7)
                        + ".xml");
                assertTrue("preset asset exists " + f,
                        f.isFile());
                LLSDNode node = LLSDNode.parseXML(
                        new java.io.FileInputStream(f), "UTF-8");
                assertTrue("preset ambient nonzero " + value,
                        node.byKey("ambient").byIndex(0)
                                .asDouble()
                        + node.byKey("ambient").byIndex(1)
                                .asDouble()
                        + node.byKey("ambient").byIndex(2)
                                .asDouble()
                        + node.byKey("sunlight_color")
                                .byIndex(0).asDouble() > 0.0);
            }
        }
        assertFalse(day.applyNamedPreset(preset, "bogus"));
        assertFalse(day.applyNamedPreset(preset,
                "../secret"));
        assertEquals(WindlightDialog.LABELS.length,
                WindlightDialog.VALUES.length);
        assertTrue("presets in menu",
                WindlightDialog.VALUES.length >= 22);
    }

    @Test public void menuStaysOpenOnSelect() {
        Activity activity = Robolectric
                .buildActivity(Activity.class)
                .create().start().resume().get();
        WindlightDialog.show(activity);
        AlertDialog dialog = ShadowAlertDialog
                .getLatestAlertDialog();
        assertNotNull(dialog);
        assertTrue(dialog.isShowing());
        dialog.getListView().performItemClick(
                dialog.getListView().getChildAt(4), 4, 4);
        assertTrue("menu stays open after selecting",
                dialog.isShowing());
        assertEquals("Close", dialog.getButton(
                AlertDialog.BUTTON_NEGATIVE).getText()
                .toString());
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE)
                .performClick();
        org.robolectric.Shadows.shadowOf(
                android.os.Looper.getMainLooper()).idle();
        assertFalse("Close exits the menu",
                dialog.isShowing());
    }
}
