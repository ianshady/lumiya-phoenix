import com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode;
import com.lumiyaviewer.lumiya.slproto.windlight
        .EnvironmentManager;
import com.lumiyaviewer.lumiya.slproto.windlight
        .WindlightPreset;
import com.lumiyaviewer.lumiya.ui.common.ImageAssetView;
import com.lumiyaviewer.lumiya.ui.common.ProfileCards;
import java.io.ByteArrayInputStream;
import java.util.UUID;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

/* BUILD 9.69 seams: parcel environment + altitude
 * tracks + EEP clock + texture aliases, editing body
 * construction (clone+replace round-trip, timing /
 * altitudes only, query strings, success/message),
 * disc math, empty-card matrix, picks thumbnail
 * placeholder discipline helpers. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class Build969SeamsTest {

    private static String arr(String a, String b,
            String c, String d) {
        return "<array><real>" + a + "</real><real>" + b
                + "</real><real>" + c + "</real><real>"
                + d + "</real></array>";
    }

    private static String sky(String ambientR,
            String extra) {
        return "<map><key>type</key><string>sky</string>"
                + "<key>ambient</key>"
                + arr(ambientR, "0.3", "0.3", "0.3")
                + "<key>sunlight_color</key>"
                + arr("0.9", "0.6", "0.3", "0.3")
                + "<key>blue_density</key>"
                + arr("0.2", "0.3", "0.4", "0.5")
                + "<key>blue_horizon</key>"
                + arr("0.6", "0.7", "0.8", "0.9")
                + "<key>haze_density</key><real>0.7</real>"
                + "<key>haze_horizon</key><real>0.19</real>"
                + "<key>cloud_color</key>"
                + arr("1", "1", "1", "1")
                + "<key>cloud_pos_density1</key>"
                + arr("0", "0", "1", "0")
                + "<key>cloud_pos_density2</key>"
                + arr("0", "0", "0", "0")
                + "<key>cloud_shadow</key><real>0.27</real>"
                + "<key>sun_rotation</key>"
                + arr("0", "0", "0", "1")
                + extra + "</map>";
    }

    private static String ref(String kf, String name) {
        return "<map><key>key_keyframe</key><real>" + kf
                + "</real><key>key_name</key><string>"
                + name + "</string></map>";
    }

    /* Region day: water, ground (red ambient), empty
     * track2, altitude track3 (green-ish via ambient
     * 0.1), black track4 frame (must drop), altitudes
     * 100/200/300, texture aliases on ground frame. */
    private static final String REGION_XML =
            "<llsd><map><key>environment</key><map>"
            + "<key>day_length</key><integer>14400</integer>"
            + "<key>day_offset</key><integer>3600</integer>"
            + "<key>is_default</key><boolean>0</boolean>"
            + "<key>parcel_id</key><integer>-1</integer>"
            + "<key>env_version</key><integer>7</integer>"
            + "<key>track_altitudes</key><array>"
            + "<real>100</real><real>200</real>"
            + "<real>300</real></array>"
            + "<key>day_cycle</key><map>"
            + "<key>name</key><string>RegionDay</string>"
            + "<key>type</key><string>daycycle</string>"
            + "<key>tracks</key><array>"
            + "<array>" + ref("0", "w") + "</array>"
            + "<array>" + ref("0", "g") + "</array>"
            + "<array></array>"
            + "<array>" + ref("0", "a3") + "</array>"
            + "<array>" + ref("0", "black") + "</array>"
            + "</array>"
            + "<key>frames</key><map>"
            + "<key>w</key><map><key>type</key>"
            + "<string>water</string>"
            + "<key>fog_color</key>"
            + arr("0.1", "0.4", "0.2", "1")
            + "<key>fog_density</key><real>0.5</real>"
            + "</map>"
            + "<key>g</key>" + sky("0.9",
                "<key>sun_texture_id</key><uuid>"
                + "11111111-1111-1111-1111-111111111111"
                + "</uuid>"
                + "<key>moon_textureid</key><uuid>"
                + "22222222-2222-2222-2222-222222222222"
                + "</uuid>"
                + "<key>cloud_texture</key><uuid>"
                + "33333333-3333-3333-3333-333333333333"
                + "</uuid>"
                + "<key>bloom_texture_id</key><uuid>"
                + "44444444-4444-4444-4444-444444444444"
                + "</uuid>"
                + "<key>moon_rotation</key>"
                + arr("0", "1", "0", "0")
                + "<key>sun_scale</key><real>2</real>"
                + "<key>moon_scale</key><real>1.5</real>"
                + "<key>moon_brightness</key>"
                + "<real>0.8</real>"
                + "<key>cloud_scale</key><real>0.42</real>"
                + "<key>cloud_scroll_rate</key>"
                + arr("0.01", "-0.02", "0", "0")
                + "<key>glow</key>" + arr("5", "0.1", "0", "0")
                + "<key>star_brightness</key><real>10</real>"
                + "<key>unknown_key</key><string>keepme"
                + "</string>")
            + "<key>a3</key>" + sky("0.1", "")
            + "<key>black</key>" + sky("0", "")
                    .replace(arr("0", "0.3", "0.3", "0.3"),
                            arr("0", "0", "0", "0"))
                    .replace(arr("0.9", "0.6", "0.3", "0.3"),
                            arr("0", "0", "0", "0"))
            + "</map></map></map></map></llsd>";

    private static EnvironmentManager.Day parse(String xml)
            throws Exception {
        return EnvironmentManager.parseResponse(
                LLSDNode.parseXML(new ByteArrayInputStream(
                        xml.getBytes("UTF-8")), null));
    }

    @Test public void parsesAltitudeTracksAndTextures()
            throws Exception {
        EnvironmentManager.Day day = parse(REGION_XML);
        assertNotNull(day);
        assertEquals(5, day.tracks.size());
        assertEquals(1, day.tracks.get(1).size());
        assertEquals(0, day.tracks.get(2).size());
        assertEquals(1, day.tracks.get(3).size());
        assertEquals("black altitude frame dropped",
                0, day.tracks.get(4).size());
        assertArrayEquals(new float[]{100, 200, 300},
                day.trackAltitudes, 0.001f);
        assertEquals(-1, day.parcelId);
        assertEquals(7, day.envVersion);
        EnvironmentManager.Frame f = day.sky.get(0);
        assertEquals(UUID.fromString(
                "11111111-1111-1111-1111-111111111111"),
                f.sunTexture);
        assertEquals(UUID.fromString(
                "22222222-2222-2222-2222-222222222222"),
                f.moonTexture);
        assertEquals(UUID.fromString(
                "33333333-3333-3333-3333-333333333333"),
                f.cloudTexture);
        assertEquals(UUID.fromString(
                "44444444-4444-4444-4444-444444444444"),
                f.bloomTexture);
        assertEquals(2.0f, f.sunScale, 0.001f);
        assertEquals(1.5f, f.moonScale, 0.001f);
        assertEquals(0.8f, f.moonBrightness, 0.001f);
        assertEquals(0.42f, f.cloudScale, 0.001f);
        // moon_rotation (0,1,0,0) rotates +X to -X (SL):
        // preset space x=-1, up=0.
        assertEquals(-1.0f, f.moonDir[0], 0.001f);
        assertEquals(0.0f, f.moonDir[1], 0.001f);
    }

    @Test public void trackSelectionAndFallback()
            throws Exception {
        EnvironmentManager.Day day = parse(REGION_XML);
        float[] alts = day.trackAltitudes;
        assertEquals(1, EnvironmentManager.selectTrack(
                day, 50, alts));
        assertEquals(1, EnvironmentManager.selectTrack(
                day, 100, alts));
        // 150 wants track2 (empty) -> down to ground.
        assertEquals(1, EnvironmentManager.selectTrack(
                day, 150, alts));
        assertEquals(3, EnvironmentManager.selectTrack(
                day, 250, alts));
        assertEquals(3, EnvironmentManager.selectTrack(
                day, 300, alts));
        // 400 wants track4 (black-dropped) -> down to 3.
        assertEquals(3, EnvironmentManager.selectTrack(
                day, 400, alts));
        assertEquals(1, EnvironmentManager.selectTrack(
                day, 400, null));
        assertEquals(1, EnvironmentManager.selectTrack(
                day, 400, new float[]{0, 0, 0}));
    }

    @Test public void eepClock() throws Exception {
        EnvironmentManager.Day day = parse(REGION_XML);
        // length 14400 offset 3600: epoch 0 -> 0.25
        assertEquals(0.25f, EnvironmentManager.dayFraction(
                day, 0, 0.9f, Float.NaN), 0.0001f);
        assertEquals(0.5f, EnvironmentManager.dayFraction(
                day, 3600, 0.9f, Float.NaN), 0.0001f);
        // wrap
        assertEquals(0.25f, EnvironmentManager.dayFraction(
                day, 14400, 0.9f, Float.NaN), 0.0001f);
        // forced wins
        assertEquals(0.75f, EnvironmentManager.dayFraction(
                day, 0, 0.9f, 0.75f), 0.0001f);
        day.dayLength = 0;
        assertEquals(0.9f, EnvironmentManager.dayFraction(
                day, 0, 0.9f, Float.NaN), 0.0001f);
        day.dayLength = -5;
        assertEquals(0.9f, EnvironmentManager.dayFraction(
                day, 0, 0.9f, Float.NaN), 0.0001f);
    }

    @Test public void parcelLayerSelection()
            throws Exception {
        EnvironmentManager m =
                new EnvironmentManager(true);
        EnvironmentManager.Day region = parse(REGION_XML);
        m.recordRegionDay(region, "cap://x");
        WindlightPreset out = new WindlightPreset();
        assertTrue(m.applyShared(out, 0.5f, 0.0f, 10, 0));
        float regionAmbient = out.ambient[0];
        // parcel override with different ambient
        String parcelXml = REGION_XML
                .replace("<integer>-1</integer>",
                        "<integer>42</integer>")
                .replace("RegionDay", "ParcelDay");
        EnvironmentManager.Day parcel = parse(parcelXml);
        parcel.sky.get(0).ambient[0] = 0.15f;
        m.recordParcelDay(parcel, 42);
        assertTrue(m.applyShared(out, 0.5f, 0.0f, 10, 0));
        assertTrue("parcel wins",
                out.ambient[0] < regionAmbient);
        assertEquals(UUID.fromString(
                "11111111-1111-1111-1111-111111111111"),
                out.sunTexture);
        // default parcel -> region shows through
        parcel.isDefault = true;
        assertTrue(m.applyShared(out, 0.5f, 0.0f, 10, 0));
        assertEquals(regionAmbient, out.ambient[0], 0.001f);
        // altitude track applies within shared day
        parcel.isDefault = false;
        assertTrue(m.applyShared(out, 0.5f, 0.0f, 250, 0));
        float altAmbient = out.ambient[0];
        assertTrue(m.applyShared(out, 0.5f, 0.0f, 10, 0));
        assertTrue("altitude track differs",
                Math.abs(altAmbient - out.ambient[0]) > 0.01f);
        // stale parcel response dropped
        EnvironmentManager.Day stale = parse(parcelXml);
        assertFalse(m.acceptParcelResponse(stale, 99));
        assertTrue(m.acceptParcelResponse(stale, 42));
        // no-override parcel response: is_default, no cycle
        EnvironmentManager.Day none = parse(
                "<llsd><map><key>environment</key><map>"
                + "<key>is_default</key><boolean>1</boolean>"
                + "<key>parcel_id</key><integer>42</integer>"
                + "</map></map></llsd>");
        assertNotNull(none);
        assertTrue(none.isDefault);
        assertFalse(none.hasDayCycle);
    }

    @Test public void editingBodies() throws Exception {
        EnvironmentManager.Day day = parse(REGION_XML);
        WindlightPreset look = new WindlightPreset();
        // a known look: apply ground frame then edit body
        EnvironmentManager.applyDay(day, look, 0.0f, 1);
        LLSDNode body = EnvironmentManager.buildApplyBody(
                day, look, 14400, 3600);
        String xml = body.serializeToXML();
        assertTrue(xml.contains("day_cycle"));
        assertTrue(xml.contains("keepme"));
        assertTrue(xml.contains("11111111-1111"));
        // round-trip: parse the PUT body as a response
        // environment and re-apply; ambient must match.
        LLSDNode env = body.byKey("environment");
        assertEquals(14400, env.byKey("day_length").asInt());
        EnvironmentManager.Day back =
                EnvironmentManager.parseResponse(body);
        assertNotNull(back);
        WindlightPreset out = new WindlightPreset();
        EnvironmentManager.applyDay(back, out, 0.0f, 1);
        assertEquals(look.ambient[0], out.ambient[0],
                0.02f);
        assertEquals(look.sunlight_color[0],
                out.sunlight_color[0], 0.02f);
        assertEquals(look.blue_density[0],
                out.blue_density[0], 0.01f);
        // timing-only body has no day_cycle
        LLSDNode timing = EnvironmentManager
                .buildTimingBody(7200, 60, null);
        assertFalse(timing.byKey("environment")
                .keyExists("day_cycle"));
        assertEquals(7200, timing.byKey("environment")
                .byKey("day_length").asInt());
        // altitudes-only
        LLSDNode alts = EnvironmentManager.buildTimingBody(
                -1, -1, new float[]{1000, 2000, 3000});
        assertEquals(3, alts.byKey("environment")
                .byKey("track_altitudes").getCount());
        assertFalse(alts.byKey("environment")
                .keyExists("day_length"));
        // query strings
        assertEquals("cap://x?parcelid=42",
                EnvironmentManager.capUrl("cap://x", 42));
        assertEquals("cap://x",
                EnvironmentManager.capUrl("cap://x", -1));
        assertEquals("cap://x?a=b&parcelid=42",
                EnvironmentManager.capUrl("cap://x?a=b", 42));
        // success/message parsing
        EnvironmentManager.EditResult ok =
                EnvironmentManager.parseEditResult(200,
                        parseNode("<llsd><map>"
                        + "<key>success</key>"
                        + "<boolean>1</boolean>"
                        + "</map></llsd>"));
        assertTrue(ok.success);
        EnvironmentManager.EditResult fail =
                EnvironmentManager.parseEditResult(403,
                        parseNode("<llsd><map>"
                        + "<key>success</key>"
                        + "<boolean>0</boolean>"
                        + "<key>message</key><string>"
                        + "not allowed here</string>"
                        + "</map></llsd>"));
        assertFalse(fail.success);
        assertEquals("not allowed here", fail.message);
    }

    private static LLSDNode parseNode(String xml)
            throws Exception {
        return LLSDNode.parseXML(new ByteArrayInputStream(
                xml.getBytes("UTF-8")), null);
    }

    @Test public void discMath() {
        // horizon fade: moon clamp(z^2*4)
        assertEquals(0.0f, EnvironmentManager
                .discFade(0.0f, true), 0.001f);
        assertEquals(1.0f, EnvironmentManager
                .discFade(0.5f, true), 0.001f);
        assertEquals(0.0f, EnvironmentManager
                .discFade(-0.5f, false), 0.001f);
        assertTrue(EnvironmentManager.discFade(0.1f, false)
                > 0.0f);
        // radius grows with scale, clamped sane
        float r1 = EnvironmentManager.discRadius(1.0f);
        float r2 = EnvironmentManager.discRadius(2.0f);
        assertTrue(r2 > r1 && r1 > 0.01f && r2 < 0.6f);
        assertEquals(r1, EnvironmentManager.discRadius(0),
                0.001f);
    }

    @Test public void emptyCardMatrix() {
        assertTrue(ProfileCards.isBlank(null));
        assertTrue(ProfileCards.isBlank(""));
        assertTrue(ProfileCards.isBlank("  \n\t "));
        assertFalse(ProfileCards.isBlank(" hi "));
        // About: hide only when blank and not self
        assertFalse(ProfileCards.aboutVisible("", false));
        assertFalse(ProfileCards.aboutVisible(" \n", false));
        assertTrue(ProfileCards.aboutVisible("", true));
        assertTrue(ProfileCards.aboutVisible("x", false));
        assertTrue(ProfileCards.aboutVisible("x", true));
        // pick desc / charter / parcel desc: blank hides
        assertFalse(ProfileCards.textCardVisible(" "));
        assertTrue(ProfileCards.textCardVisible("x"));
        // hero image: hide only known zero/null
        assertFalse(ProfileCards.heroVisible(null));
        assertFalse(ProfileCards.heroVisible(new UUID(0, 0)));
        assertTrue(ProfileCards.heroVisible(
                UUID.randomUUID()));
    }

    @Test public void imageAssetViewGuards() {
        // placeholder text suppressed at thumbnail size,
        // shown at hero size (pure seam)
        assertFalse(ImageAssetView.showPlaceholderText(
                true, 168, 168));
        assertTrue(ImageAssetView.showPlaceholderText(
                true, 1080, 800));
        assertFalse(ImageAssetView.showPlaceholderText(
                false, 1080, 800));
    }
}
