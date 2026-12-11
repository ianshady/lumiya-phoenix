import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.view.KeyEvent;
import android.view.View;
import android.webkit.WebView;
import android.widget.FrameLayout;
import com.lumiyaviewer.lumiya.media.MediaKeyboard;
import com.lumiyaviewer.lumiya.media.MediaSurfaceManager;
import com.lumiyaviewer.lumiya.media.WebViewMediaSurface;
import com.lumiyaviewer.lumiya.render.picking.IntersectInfo;
import com.lumiyaviewer.lumiya.render.picking.ObjectIntersectInfo;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectInfo;
import com.lumiyaviewer.lumiya.slproto.prims.SLMediaEntry;
import com.lumiyaviewer.lumiya.slproto.types.LLVector4;
import com.lumiyaviewer.lumiya.ui.render.WorldViewActivity;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;

/**
 * BUILD 9.1-diag rig proof for the touch model change, the
 * media selection removal and the floating keyboard.
 *
 * Desk (build9.1-diag-notes.md): through 9.0 a single tap
 * meant deselect for everything (WorldViewActivity
 * .onSingleTapUp's final branch called
 * handlePickedObject(null)); interaction came only from
 * long-press picks, whose result lands in
 * handlePickedObject -- selection, the object panel, the
 * media hook, the red highlight, the 6 s deselect timer.
 * 9.1 routes a single tap through a tap pick (renderer
 * message 6, always delivered, miss included) and
 * WorldViewActivity.handleTapPickResult applies the table:
 * object pick -> handlePickedObject(info) (the long-press
 * object interaction); avatar pick or miss ->
 * handlePickedObject(null) (the old tap). Long-press is
 * untouched. The red highlight (DrawableObject
 * .DrawIfPicked: every face flat RGBA(1,0,0,0.6), no
 * texture) is suppressed for media-bearing objects via
 * MediaSurfaceManager.shouldSuppressPickedHighlight. The
 * floating keyboard dispatches KeyEvent DOWN/UP pairs
 * (MediaKeyboard) into the focused surface's WebView --
 * the hardware-keyboard path -- because the system IME
 * never appeared on device for the off-screen,
 * app-context surface WebView despite proven view focus.
 *
 * Graded here: (i) the routing table predicate; (ii) the
 * suppression decision over the manager's binding state;
 * (iii) the keyboard mapping, the panel key set, the
 * dispatched event sequence for a typed string incl.
 * backspace + enter, the manager's focus gate, and the
 * surface's key dispatch. The GL
 * highlight itself and the page receiving the keys are
 * device-graded.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class TouchModelTest {

    static final UUID OBJECT_ID = UUID.fromString("aaaaaaaa-1111-2222-3333-444444444444");
    static final UUID OTHER_ID = UUID.fromString("bbbbbbbb-1111-2222-3333-444444444444");
    static final UUID TEX = UUID.fromString("cccccccc-1111-2222-3333-444444444444");

    static void idleMain() {
        ShadowLooper.idleMainLooper();
    }

    static SLObjectInfo bareAvatar(UUID id) throws Exception {
        SLObjectInfo obj = (SLObjectInfo) MediaPhase1Test.unsafe().allocateInstance(
                com.lumiyaviewer.lumiya.slproto.objects.SLObjectAvatarInfo.class);
        MediaPhase1Test.setField(obj, SLObjectInfo.class, "uuid", id);
        return obj;
    }

    static ObjectIntersectInfo pick(SLObjectInfo obj) {
        return new ObjectIntersectInfo(new IntersectInfo(new LLVector4()), obj, 1.0f);
    }

    // ---------- (i) the tap routing table ----------

    @Test
    public void tapRoutingTable() throws Exception {
        SLObjectInfo object = MediaPhase1Test.bareObject(OBJECT_ID);
        assertFalse(object.isAvatar());
        assertTrue("object tap interacts (the long-press object path)",
                WorldViewActivity.tapPickShouldInteract(pick(object)));

        SLObjectInfo avatar = bareAvatar(OTHER_ID);
        assertTrue(avatar.isAvatar());
        assertFalse("avatar tap does not interact: hold stays the avatar gesture",
                WorldViewActivity.tapPickShouldInteract(pick(avatar)));

        SLObjectInfo ownAvatar = bareAvatar(OBJECT_ID);
        assertFalse("own avatar tap does not interact either",
                WorldViewActivity.tapPickShouldInteract(pick(ownAvatar)));

        assertFalse("a miss (empty ground) deselects, as before",
                WorldViewActivity.tapPickShouldInteract(null));
    }

    // ---------- (ii) the selection-suppression decision ----------

    @Test
    public void highlightSuppressedOnlyForMediaBearingObjects() throws Exception {
        final List<MediaPhase1Test.StubSurface> made = new ArrayList<>();
        MediaSurfaceManager.INSTANCE.installForTest(MediaPhase1Test.stubFactory(made));
        MediaPhase1Test.setMasterToggle(true);
        SLObjectInfo mediaObject = MediaPhase1Test.bareObject(OBJECT_ID);
        SLObjectInfo plainObject = MediaPhase1Test.bareObject(OTHER_ID);
        SLMediaEntry entry = new SLMediaEntry();
        entry.currentURL = "https://media.example.com/screen";
        entry.permsInteract = SLMediaEntry.PERM_ANYONE;

        assertFalse("no binding yet: highlight stays",
                MediaSurfaceManager.INSTANCE.shouldSuppressPickedHighlight(mediaObject));
        MediaSurfaceManager.INSTANCE.registerFaceBinding(mediaObject, 2, TEX, entry);
        assertTrue("a media-bearing object gets no red overlay over its page",
                MediaSurfaceManager.INSTANCE.shouldSuppressPickedHighlight(mediaObject));
        assertFalse("a non-media object keeps its highlight",
                MediaSurfaceManager.INSTANCE.shouldSuppressPickedHighlight(plainObject));
        assertFalse("no object, no suppression",
                MediaSurfaceManager.INSTANCE.shouldSuppressPickedHighlight(null));

        MediaSurfaceManager.INSTANCE.unregisterObject(OBJECT_ID);
        assertFalse("binding gone: highlight returns",
                MediaSurfaceManager.INSTANCE.shouldSuppressPickedHighlight(mediaObject));
    }

    // ---------- (iii) the floating keyboard ----------

    @Test
    public void keyboardMappingCoversThePanelAlphabet() {
        int[] a = MediaKeyboard.keyForChar('a');
        assertNotNull(a);
        assertEquals(KeyEvent.KEYCODE_A, a[0]);
        assertEquals(0, a[1]);
        int[] bigA = MediaKeyboard.keyForChar('A');
        assertEquals(KeyEvent.KEYCODE_A, bigA[0]);
        assertEquals(KeyEvent.META_SHIFT_ON, bigA[1]);
        int[] nine = MediaKeyboard.keyForChar('9');
        assertEquals(KeyEvent.KEYCODE_9, nine[0]);
        assertEquals(0, nine[1]);
        int[] bang = MediaKeyboard.keyForChar('!');
        assertEquals(KeyEvent.KEYCODE_1, bang[0]);
        assertEquals(KeyEvent.META_SHIFT_ON, bang[1]);
        int[] at = MediaKeyboard.keyForChar('@');
        assertEquals(KeyEvent.KEYCODE_2, at[0]);
        assertEquals(KeyEvent.META_SHIFT_ON, at[1]);
        int[] space = MediaKeyboard.keyForChar(' ');
        assertEquals(KeyEvent.KEYCODE_SPACE, space[0]);
        assertNull("an unmapped character has no key",
                MediaKeyboard.keyForChar('€'));
    }

    @Test
    public void keyboardPanelKeySetIsComplete() {
        Set<Character> chars = new HashSet<>();
        Set<Integer> actions = new HashSet<>();
        for (MediaKeyboard.KeySpec[][] layer
                : new MediaKeyboard.KeySpec[][][]{
                        MediaKeyboard.LETTER_ROWS, MediaKeyboard.SYMBOL_ROWS}) {
            for (MediaKeyboard.KeySpec[] row : layer) {
                for (MediaKeyboard.KeySpec spec : row) {
                    if (spec.action == MediaKeyboard.ACTION_NONE) {
                        chars.add(spec.ch);
                        assertNotNull("every panel character must map to a key: '"
                                        + spec.ch + "'",
                                MediaKeyboard.keyForChar(spec.ch));
                    } else {
                        actions.add(spec.action);
                    }
                }
            }
        }
        for (char c = 'a'; c <= 'z'; c++) {
            assertTrue("letter on a panel: " + c, chars.contains(c));
        }
        for (char c = '0'; c <= '9'; c++) {
            assertTrue("digit on a panel: " + c, chars.contains(c));
        }
        assertTrue("space on a panel", chars.contains(' '));
        assertTrue("backspace on a panel",
                actions.contains(MediaKeyboard.ACTION_BACKSPACE));
        assertTrue("enter on a panel",
                actions.contains(MediaKeyboard.ACTION_ENTER));
        assertTrue("hide on a panel",
                actions.contains(MediaKeyboard.ACTION_HIDE));
        assertTrue("a symbols layer toggle",
                actions.contains(MediaKeyboard.ACTION_SYMBOLS));
        assertTrue("a letters layer toggle",
                actions.contains(MediaKeyboard.ACTION_LETTERS));
        assertTrue("a shift key",
                actions.contains(MediaKeyboard.ACTION_SHIFT));
    }

    /** A WebView that records the key events dispatched
     *  into it instead of consuming them. */
    static final class RecordingWebView extends WebView {
        final List<KeyEvent> events = new ArrayList<>();

        RecordingWebView(Context context) {
            super(context);
        }

        @Override
        public boolean dispatchKeyEvent(KeyEvent event) {
            events.add(new KeyEvent(event));
            return true;
        }
    }

    @Test
    public void typedStringProducesTheExpectedKeySequence() {
        RecordingWebView view = new RecordingWebView(RuntimeEnvironment.getApplication());
        String typed = "Hi 9!";
        for (int i = 0; i < typed.length(); i++) {
            int[] mapping = MediaKeyboard.keyForChar(typed.charAt(i));
            assertNotNull(mapping);
            MediaKeyboard.dispatchToView(view, mapping[0], mapping[1]);
        }
        MediaKeyboard.dispatchToView(view, KeyEvent.KEYCODE_DEL, 0);
        MediaKeyboard.dispatchToView(view, KeyEvent.KEYCODE_ENTER, 0);

        int[] expectedCodes = {
                KeyEvent.KEYCODE_H, KeyEvent.KEYCODE_I, KeyEvent.KEYCODE_SPACE,
                KeyEvent.KEYCODE_9, KeyEvent.KEYCODE_1,
                KeyEvent.KEYCODE_DEL, KeyEvent.KEYCODE_ENTER};
        int[] expectedMeta = {
                KeyEvent.META_SHIFT_ON, 0, 0, 0, KeyEvent.META_SHIFT_ON, 0, 0};
        assertEquals("one DOWN/UP pair per key", expectedCodes.length * 2,
                view.events.size());
        for (int k = 0; k < expectedCodes.length; k++) {
            KeyEvent down = view.events.get(2 * k);
            KeyEvent up = view.events.get(2 * k + 1);
            assertEquals("key " + k + " DOWN", KeyEvent.ACTION_DOWN, down.getAction());
            assertEquals("key " + k + " code", expectedCodes[k], down.getKeyCode());
            assertEquals("key " + k + " meta", expectedMeta[k], down.getMetaState());
            assertEquals("key " + k + " UP", KeyEvent.ACTION_UP, up.getAction());
            assertEquals("key " + k + " UP code", expectedCodes[k], up.getKeyCode());
            assertEquals("key " + k + " UP meta", expectedMeta[k], up.getMetaState());
            assertEquals("key " + k + " pair shares a downTime",
                    down.getDownTime(), up.getDownTime());
        }
    }

    @Test
    public void managerForwardsKeysOnlyToTheFocusedSurface() throws Exception {
        final List<MediaPhase1Test.StubSurface> made = new ArrayList<>();
        MediaSurfaceManager.INSTANCE.installForTest(MediaPhase1Test.stubFactory(made));
        MediaPhase1Test.setMasterToggle(true);
        SLObjectInfo obj = MediaPhase1Test.bareObject(OBJECT_ID);
        SLMediaEntry entry = new SLMediaEntry();
        entry.currentURL = "https://media.example.com/manual";
        entry.autoPlay = false;
        entry.permsInteract = SLMediaEntry.PERM_ANYONE;
        MediaSurfaceManager.INSTANCE.registerFaceBinding(obj, 2, TEX, entry);

        MediaSurfaceManager.INSTANCE.focusedKeyboardKey(KeyEvent.KEYCODE_A, 0);
        for (MediaPhase1Test.StubSurface s : made) {
            assertEquals("nothing focused: the key goes nowhere", 0, s.keyCount);
        }

        assertTrue(MediaSurfaceManager.INSTANCE.onFaceTapped(obj, 2, 0.5f, 0.5f));
        MediaPhase1Test.StubSurface stub = (MediaPhase1Test.StubSurface)
                MediaSurfaceManager.INSTANCE.focusedSurface();
        assertNotNull("the tapped face's surface holds the focus", stub);
        MediaSurfaceManager.INSTANCE.focusedKeyboardKey(KeyEvent.KEYCODE_A, 0);
        MediaSurfaceManager.INSTANCE.focusedKeyboardKey(
                KeyEvent.KEYCODE_2, KeyEvent.META_SHIFT_ON);
        assertEquals(2, stub.keyCount);
        assertEquals(KeyEvent.KEYCODE_2, stub.lastKeyCode);
        assertEquals(KeyEvent.META_SHIFT_ON, stub.lastKeyMeta);

        MediaSurfaceManager.INSTANCE.clearFocus();
        MediaSurfaceManager.INSTANCE.focusedKeyboardKey(KeyEvent.KEYCODE_B, 0);
        assertEquals("focus released: no further keys land",
                2, stub.keyCount);
    }

    // ---------- (iv) BUILD 9.3-diag: the explicit Deselect button ----------

    @Test
    public void deselectButtonVisibilityRule() {
        // Nessa's rule: the button exists only while
        // something is selected (left of the ground-sit
        // button in the bottom control row; its visibility
        // is refreshed in updateObjectPanel's cluster pass).
        assertTrue("a held pick shows the button",
                WorldViewActivity.deselectButtonVisible(true, true, false));
        assertFalse("no pick, no button",
                WorldViewActivity.deselectButtonVisible(false, true, false));
        assertFalse("no circuit, no button",
                WorldViewActivity.deselectButtonVisible(true, false, false));
        assertFalse("mid drag-selection, no button",
                WorldViewActivity.deselectButtonVisible(true, true, true));
    }

    @Test
    public void deselectButtonReleasesMediaFocus() throws Exception {
        // The button's handler is the null pick (the
        // activity-side end state: selection, highlight,
        // panel and timer basis clear in
        // handlePickedObject) plus the manager release a
        // non-media pick performs. The manager half is
        // graded here over the same stub state as (iii):
        // after the release, no surface holds focus.
        final List<MediaPhase1Test.StubSurface> made = new ArrayList<>();
        MediaSurfaceManager.INSTANCE.installForTest(MediaPhase1Test.stubFactory(made));
        MediaPhase1Test.setMasterToggle(true);
        SLObjectInfo obj = MediaPhase1Test.bareObject(OBJECT_ID);
        SLMediaEntry entry = new SLMediaEntry();
        entry.currentURL = "https://media.example.com/manual";
        entry.autoPlay = false;
        entry.permsInteract = SLMediaEntry.PERM_ANYONE;
        MediaSurfaceManager.INSTANCE.registerFaceBinding(obj, 2, TEX, entry);
        assertTrue(MediaSurfaceManager.INSTANCE.onFaceTapped(obj, 2, 0.5f, 0.5f));
        assertNotNull("the tapped face's surface holds the focus",
                MediaSurfaceManager.INSTANCE.focusedSurface());
        MediaSurfaceManager.INSTANCE.onNonMediaPicked();
        assertNull("the deselect release drops the media focus",
                MediaSurfaceManager.INSTANCE.focusedSurface());
        assertNull(MediaSurfaceManager.INSTANCE.focusedTextureID());
    }
}
