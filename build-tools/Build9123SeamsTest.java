import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;
import com.lumiyaviewer.lumiya.ui.render.ScreenshotHud;
import java.nio.file.Files;
import java.nio.file.Paths;

/* BUILD 9.123 seams: screenshot photo mode. Camera
 * button pressed -> photo-icon button beside Save/Reset;
 * pressing it removes all other icons, opens screenshot
 * HUD (tools top + bottom); after shot, ask save locally
 * or upload. Rig only; device verdict pending. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, manifest = Config.NONE)
public class Build9123SeamsTest {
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

    @Test public void photoButtonOnlyInCameraMode() {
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

    @Test public void destinationToggleAsksByDefault() {
        assertEquals(ScreenshotHud.DEST_SAVE_LOCAL,
                ScreenshotHud.toggleDestination(
                        ScreenshotHud.DEST_ASK,
                        ScreenshotHud.DEST_SAVE_LOCAL));
        assertEquals(ScreenshotHud.DEST_ASK,
                ScreenshotHud.toggleDestination(
                        ScreenshotHud.DEST_SAVE_LOCAL,
                        ScreenshotHud.DEST_SAVE_LOCAL));
        assertEquals(ScreenshotHud.DEST_UPLOAD,
                ScreenshotHud.toggleDestination(
                        ScreenshotHud.DEST_SAVE_LOCAL,
                        ScreenshotHud.DEST_UPLOAD));
        assertEquals(ScreenshotHud.DEST_ASK,
                ScreenshotHud.toggleDestination(
                        ScreenshotHud.DEST_UPLOAD, 99));
    }

    @Test public void names() {
        assertEquals("Lumiya-2026-12-24-034929.jpg",
                ScreenshotHud.localFileName("2026-12-24-034929"));
        assertEquals("Snapshot 2026_12_24_034929",
                ScreenshotHud.uploadName("2026-12-24-034929"));
    }

    @Test public void layoutHasPhotoButtonAndHudTools()
            throws Exception {
        String layout = res("layout/world_view.xml");
        pin(layout, "@+id/button_cam_photo");
        pin(layout, "@drawable/icon_material_photo_camera");
        pin(layout, "@+id/screenshot_hud");
        pin(layout, "@+id/screenshot_close");
        pin(layout, "@+id/screenshot_grid_toggle");
        pin(layout, "@+id/screenshot_shutter");
        pin(layout, "@+id/screenshot_save_local");
        pin(layout, "@+id/screenshot_upload");
        /* top bar and bottom bar anchors */
        pin(layout, "android:layout_gravity=\"top\"");
        pin(layout, "android:layout_gravity=\"bottom\"");
        String strings = res("values/photo9123_values.xml");
        pin(strings, "Save locally");
        pin(strings, "upload it to your Second Life inventory");
    }

    @Test public void activityWiring() throws Exception {
        String a = src("ui/render/WorldViewActivity.java");
        pin(a, "setupScreenshotHud(); // BUILD 9.123");
        pin(a, "ScreenshotHud.photoButtonVisible(");
        pin(a, "enterScreenshotHud()");
        pin(a, "exitScreenshotHud()");
        /* all other icons removed, restored exactly */
        pin(a, "b.toolbar.setVisibility(View.GONE)");
        pin(a, "b.worldOverlaysLayout.setVisibility(View.GONE)");
        pin(a, "b.chatPanelView.setVisibility(View.GONE)");
        pin(a, "photoSavedToolbarVis");
        pin(a, "photoSavedOverlaysVis");
        /* ask after capture; preselect honoured */
        pin(a, "onPhotoCaptured(bitmap)");
        pin(a, "R.string.photo_ask_message");
        pin(a, "R.string.photo_save_locally");
        pin(a, "confirmPhotoUpload(bitmap)");
        /* local save + existing inventory upload + cost */
        pin(a, "DIRECTORY_PICTURES");
        pin(a, "new UploadImageAsyncTask(this, um.getUserID())");
        pin(a, "R.string.upload_confirm_question");
        pin(a, "findSpecialFolder(0)");
        /* menu screenshot share path untouched */
        pin(a, "export_screenshot_to");
    }
}
