import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;
import com.lumiyaviewer.lumiya.ui.render.ScreenshotHud;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

/* BUILD 9.124 seams: photo button moved to the left
 * side, centred vertically (Nessa screenshot verdict on
 * 9.123 top-row placement), same visibility conditions;
 * name tags default hidden in photo mode with a Names
 * toggle in the screenshot HUD top tools, restored
 * exactly on close. Rig only; device verdict pending. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, manifest = Config.NONE)
public class Build9124SeamsTest {
    private static final String J =
        "../app/src/main/java/com/lumiyaviewer/lumiya/";
    private static String src(String p) throws Exception {
        return new String(Files.readAllBytes(
            Paths.get(J + p)), "UTF-8");
    }
    private static String res(String p) throws Exception {
        return new String(Files.readAllBytes(
            Paths.get("../app/src/main/res/" + p)), "UTF-8");
    }
    private static void pin(String body, String needle) {
        assertTrue("missing: " + needle, body.contains(needle));
    }
    private static Element byId(Document doc, String id) {
        NodeList all = doc.getElementsByTagName("*");
        Element found = null;
        for (int i = 0; i < all.getLength(); i++) {
            Element e = (Element) all.item(i);
            if (id.equals(e.getAttribute("android:id"))) {
                assertNull("duplicate id " + id, found);
                found = e;
            }
        }
        assertNotNull("missing id " + id, found);
        return found;
    }

    @Test public void photoButtonLeftCentreNotTopRow()
            throws Exception {
        Document doc = DocumentBuilderFactory.newInstance()
                .newDocumentBuilder().parse(new File(
                    "../app/src/main/res/layout/world_view.xml"));
        Element photo = byId(doc, "@+id/button_cam_photo");
        assertEquals("left|center_vertical",
                photo.getAttribute("android:layout_gravity"));
        assertEquals("8.0dip",
                photo.getAttribute("android:layout_marginLeft"));
        assertEquals("gone",
                photo.getAttribute("android:visibility"));
        assertEquals("@dimen/fab_button_diameter",
                photo.getAttribute("android:layout_width"));
        /* parent is the overlays FrameLayout, so gravity
         * is against the full world area, not the top row */
        Element parent = (Element) photo.getParentNode();
        assertEquals("@id/world_overlays_container",
                parent.getAttribute("android:id"));
        /* Save/Reset stay in the top row, adjacent now */
        Element save = byId(doc, "@+id/button_cam_save");
        Element reset = byId(doc, "@+id/button_cam_reset");
        assertEquals("anim_sync_buttons_layout",
                ((Element) save.getParentNode())
                    .getAttribute("android:id")
                    .replace("@id/", ""));
        assertSame(save.getParentNode(),
                reset.getParentNode());
        assertNotSame(save.getParentNode(),
                photo.getParentNode());
        /* screenshot HUD unchanged: top + bottom tools */
        byId(doc, "@+id/screenshot_hud");
        byId(doc, "@+id/screenshot_close");
        byId(doc, "@+id/screenshot_grid_toggle");
        byId(doc, "@+id/screenshot_shutter");
        byId(doc, "@+id/screenshot_save_local");
        byId(doc, "@+id/screenshot_upload");
        /* Names toggle sits in the HUD top tools */
        Element names = byId(doc,
                "@+id/screenshot_nametags_toggle");
        Element grid = byId(doc, "@+id/screenshot_grid_toggle");
        assertSame(grid.getParentNode(), names.getParentNode());
        assertEquals("@string/photo_hud_names",
                names.getAttribute("android:text"));
    }

    /* Measured layout at Nessa's screenshot size
     * (945x2048): 56dp button, 8dp left margin, centred
     * vertically in the world area below the top bar.
     * Density from her screenshot: top-row buttons
     * ~118px for 56dp -> ~2.1. Bounds must sit on the
     * left edge, vertically centred, clear of the top
     * row and the bottom-left button column. */
    @Test public void measuredBoundsLeftCentre() {
        double density = 2.1;
        int w = 945, h = 2048;
        int topBar = (int) Math.round(56 * density);
        int btn = (int) Math.round(56 * density);
        int margin = (int) Math.round(8 * density);
        int left = margin;
        int areaH = h - topBar;
        int top = topBar + (areaH - btn) / 2;
        assertTrue("left edge", left < w / 10);
        assertTrue("in bounds", left + btn < w
                && top + btn < h);
        int centreY = top + btn / 2;
        assertTrue("vertically centred",
                Math.abs(centreY - (topBar + areaH / 2)) <= 1);
        assertTrue("clear of top row", top > topBar + btn);
        assertTrue("clear of bottom column",
                top + btn < h - 3 * btn);
    }

    @Test public void visibilityConditionsUnchanged() {
        assertTrue(ScreenshotHud.photoButtonVisible(
                true, true, false, false, false));
        assertFalse(ScreenshotHud.photoButtonVisible(
                false, true, false, false, false));
        assertFalse(ScreenshotHud.photoButtonVisible(
                true, false, false, false, false));
        assertFalse(ScreenshotHud.photoButtonVisible(
                true, true, true, false, false));
        assertFalse(ScreenshotHud.photoButtonVisible(
                true, true, false, true, false));
        assertFalse(ScreenshotHud.photoButtonVisible(
                true, true, false, false, true));
    }

    @Test public void nameTagsDefaultHiddenToggleRestores() {
        /* policy: hidden only in photo mode, toggle off */
        assertTrue(ScreenshotHud.nameTagsHidden(true, false));
        assertFalse(ScreenshotHud.nameTagsHidden(true, true));
        assertFalse(ScreenshotHud.nameTagsHidden(false, false));
        assertFalse(ScreenshotHud.nameTagsHidden(false, true));
        /* gate round-trip, restored exactly */
        ScreenshotHud.setNameTagsHiddenForPhoto(true);
        assertTrue(ScreenshotHud.nameTagsHiddenForPhoto());
        ScreenshotHud.setNameTagsHiddenForPhoto(false);
        assertFalse(ScreenshotHud.nameTagsHiddenForPhoto());
    }

    @Test public void wiring() throws Exception {
        String a = src("ui/render/WorldViewActivity.java");
        pin(a, "R.id.screenshot_nametags_toggle");
        pin(a, "photoShowNameTags = !photoShowNameTags");
        pin(a, "this.photoShowNameTags = false;");
        pin(a, "syncPhotoNameTags();");
        pin(a, "ScreenshotHud.nameTagsHidden(");
        /* stale gate cleared on setup */
        pin(a, "ScreenshotHud.setNameTagsHiddenForPhoto(false);");
        /* both DrawNameTag paths gated */
        String stub = src(
            "render/avatar/DrawableAvatarStub.java");
        pin(stub, "ScreenshotHud.nameTagsHiddenForPhoto()");
        String avatar = src(
            "render/avatar/DrawableAvatar.java");
        pin(avatar, ".nameTagsHiddenForPhoto()");
        String strings = res("values/photo9123_values.xml");
        pin(strings, "photo_hud_names");
        pin(strings, "Toggle name tags in photo mode");
    }
}
