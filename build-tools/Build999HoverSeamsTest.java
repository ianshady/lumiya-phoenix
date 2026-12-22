import static org.junit.Assert.*;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.*;
import java.util.*;
import com.lumiyaviewer.lumiya.slproto.avatar.HoverHeight;
import com.lumiyaviewer.lumiya.slproto.messages.AvatarAppearance;

/* BUILD 9.99: hover height seams (Firestorm parity).
 * Range/step/clamp, slider mapping, shape-param byte,
 * compose algebra (seated vs unseated), per-account
 * persistence key, region gate, self-only panel gate,
 * AppearanceHover wire round-trip, and source wiring.
 * Rig only; device verdict pending, nothing confirmed. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, manifest = Config.NONE)
public class Build999HoverSeamsTest {

    private static String src(String p) throws Exception {
        return new String(Files.readAllBytes(Paths.get(
            "../app/src/main/java/com/lumiyaviewer/lumiya/"
            + p)), "UTF-8");
    }

    @Test public void rangeStepClamp() {
        assertEquals(-3.0f, HoverHeight.MIN_OFFSET_Z, 0f);
        assertEquals(3.0f, HoverHeight.MAX_OFFSET_Z, 0f);
        assertEquals(0.001f, HoverHeight.SLIDER_STEP, 0f);
        assertEquals(0.01f, HoverHeight.BUTTON_STEP, 0f);
        assertEquals(3.0f, HoverHeight.clampOffset(9f), 0f);
        assertEquals(-3.0f, HoverHeight.clampOffset(-9f), 0f);
        assertEquals(0.25f, HoverHeight.clampOffset(0.25f), 0f);
        assertEquals(0f, HoverHeight.clampOffset(Float.NaN), 0f);
        assertEquals(0.01f, HoverHeight.stepped(0f, 1), 1e-6f);
        assertEquals(-0.01f, HoverHeight.stepped(0f, -1), 1e-6f);
        assertEquals(3.0f, HoverHeight.stepped(3f, 1), 0f);
        assertEquals(-3.0f, HoverHeight.stepped(-3f, -1), 0f);
    }

    @Test public void sliderMapping() {
        assertEquals(6000, HoverHeight.SLIDER_MAX);
        assertEquals(0, HoverHeight.sliderProgress(-3f));
        assertEquals(3000, HoverHeight.sliderProgress(0f));
        assertEquals(6000, HoverHeight.sliderProgress(3f));
        assertEquals(3250, HoverHeight.sliderProgress(0.25f));
        assertEquals(-3f, HoverHeight.offsetFromSlider(0), 0f);
        assertEquals(0f, HoverHeight.offsetFromSlider(3000), 0f);
        assertEquals(3f, HoverHeight.offsetFromSlider(6000), 0f);
        assertEquals(0.25f,
                HoverHeight.offsetFromSlider(3250), 1e-6f);
        assertEquals(-3f, HoverHeight.offsetFromSlider(-5), 0f);
        assertEquals(3f, HoverHeight.offsetFromSlider(9999), 0f);
        for (int p = 0; p <= 6000; p += 137) {
            assertEquals(p, HoverHeight.sliderProgress(
                    HoverHeight.offsetFromSlider(p)));
        }
    }

    @Test public void shapeParamByte() {
        assertEquals(11001, HoverHeight.SHAPE_HOVER_PARAM_ID);
        assertEquals(252, HoverHeight.SHAPE_HOVER_PARAM_INDEX);
        assertEquals(-2f, HoverHeight.shapeWeightFromByte(0), 0f);
        assertEquals(2f, HoverHeight.shapeWeightFromByte(255), 0f);
        assertEquals(-2f + 127f * 4f / 255f,
                HoverHeight.shapeWeightFromByte(127), 1e-6f);
        List<Integer> params = new ArrayList<Integer>();
        for (int i = 0; i < 253; i++) params.add(127);
        params.set(252, 191);
        assertEquals(-2f + 191f * 4f / 255f,
                HoverHeight.shapeWeightFromParams(params), 1e-6f);
        assertNull(HoverHeight.shapeWeightFromParams(
                params.subList(0, 218)));
        assertNull(HoverHeight.shapeWeightFromParams(null));
    }

    @Test public void composeAlgebra() {
        /* Unseated: shape weight + offset, plain metres. */
        assertEquals(0.75f, HoverHeight.composeTermZ(
                false, 0.5f, 0.25f), 1e-6f);
        assertEquals(-1.25f, HoverHeight.composeTermZ(
                false, -1.5f, 0.25f), 1e-6f);
        assertEquals(0f, HoverHeight.composeTermZ(
                false, 0f, 0f), 0f);
        /* Seated on an object: offset only, shape term
         * does not apply (Firestorm sitting branch). */
        assertEquals(0.25f, HoverHeight.composeTermZ(
                true, 0.5f, 0.25f), 1e-6f);
        assertEquals(0f, HoverHeight.composeTermZ(
                true, 2f, 0f), 0f);
        /* Both terms clamped to their Firestorm ranges. */
        assertEquals(5f, HoverHeight.composeTermZ(
                false, 9f, 9f), 0f);
        assertEquals(-3f, HoverHeight.composeTermZ(
                true, 0f, -9f), 0f);
    }

    @Test public void registryPerAvatar() {
        UUID a = UUID.randomUUID();
        UUID b = UUID.randomUUID();
        HoverHeight.setShapeHover(a, 0.5f);
        HoverHeight.setHoverOffset(a, 0.25f);
        assertEquals(0.75f,
                HoverHeight.composeTermZ(a, false), 1e-6f);
        assertEquals(0.25f,
                HoverHeight.composeTermZ(a, true), 1e-6f);
        assertEquals(0f,
                HoverHeight.composeTermZ(b, false), 0f);
        assertEquals(0f,
                HoverHeight.composeTermZ(null, false), 0f);
        HoverHeight.setHoverOffset(a, 0f);
        HoverHeight.setShapeHover(a, 0f);
    }

    @Test public void persistenceKeyPerAccount() {
        UUID a = UUID.randomUUID();
        UUID b = UUID.randomUUID();
        assertEquals("avatar_hover_offset_z_" + a,
                HoverHeight.prefKey(a));
        assertNotEquals(HoverHeight.prefKey(a),
                HoverHeight.prefKey(b));
        assertNull(HoverHeight.prefKey(null));
        assertNull(HoverHeight.prefKey(new UUID(0L, 0L)));
    }

    @Test public void regionGate() {
        assertEquals(0.25f, HoverHeight.effectiveOffset(
                0.25f, HoverHeight.REGION_ENABLED), 0f);
        assertEquals(0.25f, HoverHeight.effectiveOffset(
                0.25f, HoverHeight.REGION_UNKNOWN), 0f);
        assertEquals(0f, HoverHeight.effectiveOffset(
                0.25f, HoverHeight.REGION_DISABLED), 0f);
        assertTrue(HoverHeight.editingEnabled(
                HoverHeight.REGION_ENABLED));
        assertTrue(HoverHeight.editingEnabled(
                HoverHeight.REGION_UNKNOWN));
        assertFalse(HoverHeight.editingEnabled(
                HoverHeight.REGION_DISABLED));
    }

    @Test public void selfOnlyPanelGate() {
        assertTrue(HoverHeight.panelVisible(
                true, true, false, true));
        assertFalse(HoverHeight.panelVisible(
                true, true, false, false));
        assertFalse(HoverHeight.panelVisible(
                false, true, false, true));
        assertFalse(HoverHeight.panelVisible(
                true, false, false, true));
        assertFalse(HoverHeight.panelVisible(
                true, true, true, true));
    }

    @Test public void appearanceHoverWireRoundTrip()
            throws Exception {
        AvatarAppearance msg = new AvatarAppearance();
        msg.Sender_Field.ID = UUID.randomUUID();
        msg.Sender_Field.IsTrial = false;
        msg.ObjectData_Field.TextureEntry = new byte[0];
        for (int i = 0; i < 253; i++) {
            AvatarAppearance.VisualParam vp =
                    new AvatarAppearance.VisualParam();
            vp.ParamValue = i == 252 ? 191 : 127;
            msg.VisualParam_Fields.add(vp);
        }
        AvatarAppearance.AppearanceData ad =
                new AvatarAppearance.AppearanceData();
        ad.AppearanceVersion = 1;
        ad.CofVersion = 7;
        ad.Flags = 0;
        msg.AppearanceData_Fields.add(ad);
        AvatarAppearance.AppearanceHover hover =
                new AvatarAppearance.AppearanceHover();
        hover.HoverHeightX = 0f;
        hover.HoverHeightY = 0f;
        hover.HoverHeightZ = 0.25f;
        msg.AppearanceHover_Fields.add(hover);

        ByteBuffer buf = ByteBuffer.allocate(
                msg.CalcPayloadSize() + 16);
        buf.order(ByteOrder.LITTLE_ENDIAN);
        msg.PackPayload(buf);
        buf.flip();
        buf.position(4); /* message header PackPayload adds */
        AvatarAppearance back = new AvatarAppearance();
        back.UnpackPayload(buf);
        assertEquals(253, back.VisualParam_Fields.size());
        assertEquals(191,
                back.VisualParam_Fields.get(252).ParamValue);
        assertEquals(1, back.AppearanceHover_Fields.size());
        assertEquals(0.25f, back.AppearanceHover_Fields
                .get(0).HoverHeightZ, 0f);

        /* Absent block (old sender): empty, not a crash. */
        msg.AppearanceHover_Fields.clear();
        ByteBuffer buf2 = ByteBuffer.allocate(
                msg.CalcPayloadSize() + 16);
        buf2.order(ByteOrder.LITTLE_ENDIAN);
        msg.PackPayload(buf2);
        buf2.flip();
        buf2.position(4);
        /* Drop the trailing hover-count byte PackPayload
         * wrote, simulating a pre-hover sender. */
        buf2.limit(buf2.limit() - 1);
        AvatarAppearance back2 = new AvatarAppearance();
        back2.UnpackPayload(buf2);
        assertTrue(back2.AppearanceHover_Fields.isEmpty());
    }

    @Test public void wiringSeams() throws Exception {
        String drawable = src(
                "render/avatar/DrawableAvatar.java");
        assertTrue(drawable.contains(
                "HoverHeight.composeTermZ("));
        String visual = src(
                "render/avatar/AvatarVisualState.java");
        assertTrue(visual.contains(
                "getIsMyAvatarField()"));
        assertTrue(visual.contains(
                "HoverHeight.setHoverOffset("));
        assertTrue(visual.contains(
                "SHAPE_HOVER_PARAM_INDEX"));
        String appearance = src(
                "slproto/modules/SLAvatarAppearance.java");
        assertTrue(appearance.contains(
                "HoverHeight.setShapeHover("));
        String activity = src(
                "ui/render/WorldViewActivity.java");
        assertTrue(activity.contains(
                "HoverHeight.panelVisible("));
        assertTrue(activity.contains("setupHoverPanel()"));
        assertTrue(activity.contains("\"hover_height\""));
        assertTrue(activity.contains(
                "AvatarHoverHeightEnabled"));
        /* Hidden panel is GONE, never INVISIBLE. */
        assertTrue(activity.contains(
                "this.hoverPanel.setVisibility(8)"));
        assertFalse(activity.contains(
                "hoverPanel.setVisibility(View.INVISIBLE)"));
        assertFalse(activity.contains(
                "hoverPanel.setVisibility(4)"));
    }
}
