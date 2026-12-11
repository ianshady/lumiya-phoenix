import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.lumiyaviewer.lumiya.media.MediaPolicy;
import com.lumiyaviewer.lumiya.media.MediaSurfaceManager;
import com.lumiyaviewer.lumiya.media.MediaTouch;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDMap;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectInfo;
import com.lumiyaviewer.lumiya.slproto.prims.SLMediaDataClient;
import com.lumiyaviewer.lumiya.slproto.prims.SLMediaEntry;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/**
 * BUILD 8.1-diag rig proof for web media Phase 2
 * (web-media-parity-study.md, Phase 2):
 *
 *  - the UV -> surface-pixel mapping, including the
 *    render-scale composition step and repeating-face
 *    wraps (rotation/repeat themselves are applied by the
 *    pick's texture matrix, upstream of the mapping);
 *  - media focus: first-click-interact consumes the first
 *    tap, focus hands off between faces, a non-media pick
 *    releases it;
 *  - the permission matrix (interact gates taps, control
 *    gates the overlay actions);
 *  - modal scroll forwarding with view->surface scaling;
 *  - ObjectMediaNavigate reporting on a navigation, with
 *    the exact reference payload;
 *  - the whitelist load/handoff decision.
 *
 * Fixtures and stubs are MediaPhase1Test's (same package).
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class MediaPhase2Test {

    static final UUID OBJECT_ID = MediaPhase1Test.OBJECT_ID;
    static final UUID TEX_A = MediaPhase1Test.TEX_A;
    static final UUID TEX_B = MediaPhase1Test.TEX_B;

    static SLMediaEntry entry(String url, int permsInteract, int permsControl) {
        SLMediaEntry e = new SLMediaEntry();
        e.currentURL = url;
        e.homeURL = url;
        e.autoPlay = false;
        e.permsInteract = permsInteract;
        e.permsControl = permsControl;
        e.widthPixels = 640;
        e.heightPixels = 360;
        return e;
    }

    // ---------- UV -> pixel mapping ----------

    @Test
    public void uvMappingFixtures() {
        // Centre, and the V flip (SL V=1 is the TOP edge).
        assertPixel(320, 180, MediaTouch.toSurfacePixel(0.5f, 0.5f, 640, 360));
        assertPixel(0, 0, MediaTouch.toSurfacePixel(0.0f, 1.0f, 640, 360));
        assertPixel(0, 359, MediaTouch.toSurfacePixel(0.0f, 0.0f, 640, 360));
        assertPixel(639, 0, MediaTouch.toSurfacePixel(0.999f, 0.999f, 640, 360));
        // Repeating faces wrap: 1.25 -> 0.25, -0.25 -> 0.75.
        assertPixel(160, 90, MediaTouch.toSurfacePixel(1.25f, 0.75f, 640, 360));
        assertPixel(480, 270, MediaTouch.toSurfacePixel(-0.25f, 0.25f, 640, 360));
        assertEquals(0.25f, MediaTouch.wrapUnit(1.25f), 0.0001f);
        assertEquals(0.75f, MediaTouch.wrapUnit(-0.25f), 0.0001f);
        // Render scale composition: the pick divides raw
        // target-space UVs by the render scale (build 62);
        // at 75% a raw 0.375 is the face centre.
        assertEquals(0.5f, MediaTouch.correctForRenderScale(0.375f, 0.75f), 0.0001f);
        assertEquals(0.375f, MediaTouch.correctForRenderScale(0.375f, 1.0f), 0.0001f);
        float u = MediaTouch.correctForRenderScale(0.375f, 0.75f);
        float v = MediaTouch.correctForRenderScale(0.375f, 0.75f);
        assertPixel(320, 180, MediaTouch.toSurfacePixel(u, v, 640, 360));
    }

    static void assertPixel(int x, int y, int[] pixel) {
        assertEquals(x, pixel[0]);
        assertEquals(y, pixel[1]);
    }

    // ---------- focus ----------

    @Test
    public void focusHandoffAndFirstClickInteract() throws Exception {
        final List<MediaPhase1Test.StubSurface> made = new ArrayList<>();
        MediaSurfaceManager.INSTANCE.installForTest(MediaPhase1Test.stubFactory(made));
        MediaPhase1Test.setMasterToggle(true);
        SLObjectInfo obj = MediaPhase1Test.bareObject(OBJECT_ID);
        SLMediaEntry a = entry("https://a.example.com/", 7, 7);
        a.firstClickInteract = true;
        SLMediaEntry b = entry("https://b.example.com/", 7, 7);
        b.firstClickInteract = false;
        MediaSurfaceManager.INSTANCE.registerFaceBinding(obj, 1, TEX_A, a);
        MediaSurfaceManager.INSTANCE.registerFaceBinding(obj, 3, TEX_B, b);

        // First tap on A: starts + focuses, click consumed.
        assertTrue(MediaSurfaceManager.INSTANCE.onFaceTapped(obj, 1, 0.5f, 0.5f));
        MediaPhase1Test.StubSurface sa = made.get(0);
        assertEquals(TEX_A, MediaSurfaceManager.INSTANCE.focusedTextureID());
        assertTrue(sa.focusedFlag);
        assertEquals(0, sa.tapCount);
        // Second tap on A clicks through.
        assertTrue(MediaSurfaceManager.INSTANCE.onFaceTapped(obj, 1, 0.5f, 0.5f));
        assertEquals(1, sa.tapCount);

        // Tap on B: focus hands off; B starts (no click yet:
        // an unstarted surface's tap is its start tap).
        assertTrue(MediaSurfaceManager.INSTANCE.onFaceTapped(obj, 3, 0.5f, 0.5f));
        MediaPhase1Test.StubSurface sb = made.get(1);
        assertEquals(TEX_B, MediaSurfaceManager.INSTANCE.focusedTextureID());
        assertFalse(sa.focusedFlag);
        assertTrue(sb.focusedFlag);
        assertEquals(0, sb.tapCount);
        // B has no first-click-interact: the next tap clicks.
        assertTrue(MediaSurfaceManager.INSTANCE.onFaceTapped(obj, 3, 0.25f, 0.25f));
        assertEquals(1, sb.tapCount);

        // A non-media pick releases focus.
        MediaSurfaceManager.INSTANCE.onNonMediaPicked();
        assertNull(MediaSurfaceManager.INSTANCE.focusedTextureID());
        assertFalse(sb.focusedFlag);
    }

    @Test
    public void interactPermissionGatesTheTap() throws Exception {
        final List<MediaPhase1Test.StubSurface> made = new ArrayList<>();
        MediaSurfaceManager.INSTANCE.installForTest(MediaPhase1Test.stubFactory(made));
        MediaPhase1Test.setMasterToggle(true);
        SLObjectInfo obj = MediaPhase1Test.bareObject(OBJECT_ID);
        // OWNER-only interact; the bare object has no owner
        // (and the rig has no agent), so the gate denies.
        SLMediaEntry e = entry("https://owned.example.com/",
                SLMediaEntry.PERM_OWNER, SLMediaEntry.PERM_ANYONE);
        MediaSurfaceManager.INSTANCE.registerFaceBinding(obj, 1, TEX_A, e);
        assertTrue(MediaSurfaceManager.INSTANCE.onFaceTapped(obj, 1, 0.5f, 0.5f));
        assertEquals(0, MediaSurfaceManager.INSTANCE.surfaceCount());
        assertNull(MediaSurfaceManager.INSTANCE.focusedTextureID());
        // Open the entry to anyone: the same tap now starts.
        e.permsInteract = SLMediaEntry.PERM_ANYONE;
        assertTrue(MediaSurfaceManager.INSTANCE.onFaceTapped(obj, 1, 0.5f, 0.5f));
        assertEquals(1, MediaSurfaceManager.INSTANCE.surfaceCount());
        assertEquals(TEX_A, MediaSurfaceManager.INSTANCE.focusedTextureID());
    }

    @Test
    public void permsMatrix() {
        assertTrue(MediaPolicy.mayUsePerms(7, false, false));
        assertTrue(MediaPolicy.mayUsePerms(SLMediaEntry.PERM_ANYONE, false, false));
        assertTrue(MediaPolicy.mayUsePerms(SLMediaEntry.PERM_OWNER, true, false));
        assertFalse(MediaPolicy.mayUsePerms(SLMediaEntry.PERM_OWNER, false, false));
        assertFalse(MediaPolicy.mayUsePerms(SLMediaEntry.PERM_OWNER, false, true));
        assertTrue(MediaPolicy.mayUsePerms(SLMediaEntry.PERM_GROUP, false, true));
        assertFalse(MediaPolicy.mayUsePerms(SLMediaEntry.PERM_GROUP, true, false));
        assertFalse(MediaPolicy.mayUsePerms(0, true, true));
        SLMediaEntry e = entry("https://x.example.com/", 1, 2);
        assertTrue(MediaPolicy.mayInteract(e, true, false));
        assertFalse(MediaPolicy.mayInteract(e, false, false));
        assertTrue(MediaPolicy.mayControl(e, false, true));
        assertFalse(MediaPolicy.mayControl(e, true, false));
    }

    // ---------- controls ----------

    @Test
    public void controlsAreGatedByPermsControl() throws Exception {
        final List<MediaPhase1Test.StubSurface> made = new ArrayList<>();
        MediaSurfaceManager.INSTANCE.installForTest(MediaPhase1Test.stubFactory(made));
        MediaPhase1Test.setMasterToggle(true);
        SLObjectInfo obj = MediaPhase1Test.bareObject(OBJECT_ID);
        SLMediaEntry e = entry("https://ctl.example.com/",
                SLMediaEntry.PERM_ANYONE, 0);
        MediaSurfaceManager.INSTANCE.registerFaceBinding(obj, 1, TEX_A, e);
        assertTrue(MediaSurfaceManager.INSTANCE.onFaceTapped(obj, 1, 0.5f, 0.5f));
        MediaPhase1Test.StubSurface s = made.get(0);
        // Focused, but nobody may control: actions are no-ops.
        assertFalse(MediaSurfaceManager.INSTANCE.mayControlFocused());
        MediaSurfaceManager.INSTANCE.focusedBack();
        MediaSurfaceManager.INSTANCE.focusedReload();
        assertEquals(0, s.backCount);
        assertEquals(0, s.reloadCount);
        // Grant control to anyone: the overlay actions land.
        e.permsControl = SLMediaEntry.PERM_ANYONE;
        assertTrue(MediaSurfaceManager.INSTANCE.mayControlFocused());
        MediaSurfaceManager.INSTANCE.focusedBack();
        MediaSurfaceManager.INSTANCE.focusedForward();
        MediaSurfaceManager.INSTANCE.focusedHome();
        MediaSurfaceManager.INSTANCE.focusedReload();
        MediaSurfaceManager.INSTANCE.focusedStop();
        MediaSurfaceManager.INSTANCE.focusedZoom();
        assertEquals(1, s.backCount);
        assertEquals(1, s.forwardCount);
        assertEquals(1, s.homeCount);
        assertEquals(1, s.reloadCount);
        assertEquals(1, s.stopCount);
        assertEquals(1, s.zoomCount);
        // Play/pause from the overlay path.
        assertTrue(s.isPlaying());
        MediaSurfaceManager.INSTANCE.focusedPlayPause();
        assertFalse(s.isPlaying());
        MediaSurfaceManager.INSTANCE.focusedPlayPause();
        assertTrue(s.isPlaying());
        // Controls mode passes through for the overlay shape.
        assertEquals(SLMediaEntry.CONTROLS_STANDARD,
                MediaSurfaceManager.INSTANCE.focusedControlsMode());
        e.controls = SLMediaEntry.CONTROLS_MINI;
        assertEquals(SLMediaEntry.CONTROLS_MINI,
                MediaSurfaceManager.INSTANCE.focusedControlsMode());
    }

    // ---------- scroll ----------

    @Test
    public void scrollForwardsToTheFocusedSurfaceScaled() throws Exception {
        final List<MediaPhase1Test.StubSurface> made = new ArrayList<>();
        MediaSurfaceManager.INSTANCE.installForTest(MediaPhase1Test.stubFactory(made));
        MediaPhase1Test.setMasterToggle(true);
        SLObjectInfo obj = MediaPhase1Test.bareObject(OBJECT_ID);
        SLMediaEntry e = entry("https://scroll.example.com/", 7, 7);
        MediaSurfaceManager.INSTANCE.registerFaceBinding(obj, 1, TEX_A, e);
        // Nothing focused: the camera keeps the gesture.
        assertFalse(MediaSurfaceManager.INSTANCE.onFocusedScroll(10, 20, 1280, 720));
        assertTrue(MediaSurfaceManager.INSTANCE.onFaceTapped(obj, 1, 0.5f, 0.5f));
        MediaPhase1Test.StubSurface s = made.get(0);
        // Stub surface is 640x360; the view is 1280x720, so
        // view deltas halve into surface pixels.
        assertTrue(MediaSurfaceManager.INSTANCE.onFocusedScroll(10, 20, 1280, 720));
        assertEquals(5.0f, s.scrollDx, 0.001f);
        assertEquals(10.0f, s.scrollDy, 0.001f);
        MediaSurfaceManager.INSTANCE.onMediaGestureEnd();
        assertEquals(1, s.scrollEndCount);
        // Focus released: drags are the camera's again.
        MediaSurfaceManager.INSTANCE.clearFocus();
        assertFalse(MediaSurfaceManager.INSTANCE.onFocusedScroll(10, 20, 1280, 720));
        assertEquals(5.0f, s.scrollDx, 0.001f);
    }

    // ---------- navigate reporting ----------

    @Test
    public void navigatePayloadReportedOnNavigation() throws Exception {
        final List<MediaPhase1Test.StubSurface> made = new ArrayList<>();
        MediaSurfaceManager.INSTANCE.installForTest(MediaPhase1Test.stubFactory(made));
        MediaPhase1Test.setMasterToggle(true);
        final List<String> capURLs = new ArrayList<>();
        final List<LLSDNode> payloads = new ArrayList<>();
        SLMediaDataClient.INSTANCE.installForTest(
                new SLMediaDataClient.CapFetcher() {
                    @Override
                    public LLSDNode post(String capURL, LLSDNode request) {
                        capURLs.add(capURL);
                        payloads.add(request);
                        return new LLSDMap(new LLSDMap.LLSDMapEntry[0]);
                    }
                }, null);
        SLObjectInfo obj = MediaPhase1Test.bareObject(OBJECT_ID);
        SLMediaEntry e = entry("https://nav.example.com/start", 7, 7);
        MediaSurfaceManager.INSTANCE.registerFaceBinding(obj, 5, TEX_A, e);
        assertTrue(MediaSurfaceManager.INSTANCE.onFaceTapped(obj, 5, 0.5f, 0.5f));
        MediaPhase1Test.StubSurface s = made.get(0);
        assertNotNull(s.navListener);
        s.fireNavigate("https://nav.example.com/next");
        // The entry's current URL tracks the navigation.
        assertEquals("https://nav.example.com/next", e.currentURL);
        // The navigate cap fires with the reference payload.
        MediaPhase1Test.waitFor("navigate cap posted", new MediaPhase1Test.Condition() {
            @Override
            public boolean met() {
                return capURLs.contains("test://ObjectMediaNavigate");
            }
        });
        int idx = capURLs.indexOf("test://ObjectMediaNavigate");
        LLSDNode payload = payloads.get(idx);
        assertEquals(OBJECT_ID, payload.byKey("object_id").asUUID());
        assertEquals("https://nav.example.com/next", payload.byKey("current_url").asString());
        assertEquals(5, payload.byKey("texture_index").asInt());
    }

    // ---------- whitelist load decision ----------

    @Test
    public void whitelistLoadDecision() {
        SLMediaEntry e = entry("https://www.example.com/", 7, 7);
        e.whiteListEnable = true;
        e.whiteList.add("https://*.example.com/*");
        assertTrue(MediaPolicy.mayLoadInSurface(e, "https://www.example.com/page"));
        assertFalse(MediaPolicy.mayLoadInSurface(e, "https://other.example.org/page"));
        e.whiteListEnable = false;
        assertTrue(MediaPolicy.mayLoadInSurface(e, "https://other.example.org/page"));
        // Parcel media (no entry) has no whitelist.
        assertTrue(MediaPolicy.mayLoadInSurface(null, "https://anything.example.org/"));
    }
}
