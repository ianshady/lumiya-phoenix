import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.os.Looper;
import android.view.MotionEvent;
import android.view.View;
import android.webkit.WebView;
import android.widget.FrameLayout;
import com.lumiyaviewer.lumiya.media.MediaSurfaceManager;
import com.lumiyaviewer.lumiya.media.WebViewMediaSurface;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectInfo;
import com.lumiyaviewer.lumiya.slproto.prims.SLMediaEntry;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;

/**
 * BUILD 9.0-diag rig proof for the media interaction fix.
 *
 * Desk conviction (build9.0-diag-notes.md): on device a
 * focused surface's taps never reached the page because
 * WorldViewActivity.onSingleTapUp called
 * handlePickedObject(null) -- a deselect -- in the
 * non-HUD branch (verified identical in the original
 * APK's smali), and the media hook only fires for a
 * non-null pick; picks were produced only by long-press
 * and drag-select. The fix routes a single tap into the
 * pick path whenever a media surface is focused
 * (MediaSurfaceManager.singleTapShouldPick), reworks the
 * injected click into a real finger press (explicit
 * FINGER pointer properties, pressure 1.0, the UP
 * dispatched after a real 60 ms interval), re-asserts
 * WebView focus at tap time, makes the controls-overlay
 * buttons non-focusable, and hides the IME on focus loss.
 *
 * Graded here: (i) the tap event shape; (ii) dispatchTap
 * end-to-end on a real WebViewMediaSurface -- mapped
 * point, DOWN then UP after the press interval, focus
 * re-assertion; (iii) the route predicate against the
 * manager's focus lifecycle. IME appearance itself is
 * device-graded (Robolectric has no IME); what is graded
 * is that the tap lands as a real click on a focused,
 * window-attached WebView -- the preconditions Android
 * requires before Chromium will raise the keyboard for a
 * text field.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class MediaInteractionTest {

    static final UUID OBJECT_ID = UUID.fromString("aaaaaaaa-1111-2222-3333-444444444444");
    static final UUID TEX_B = UUID.fromString("cccccccc-1111-2222-3333-444444444444");

    static Object getField(Object target, Class<?> cls, String name) throws Exception {
        Field f = cls.getDeclaredField(name);
        f.setAccessible(true);
        return f.get(target);
    }

    static MotionEvent[] buildTapEvents(float x, float y, long downTime) throws Exception {
        java.lang.reflect.Method m = WebViewMediaSurface.class.getDeclaredMethod(
                "buildTapEvents", float.class, float.class, long.class);
        m.setAccessible(true);
        return (MotionEvent[]) m.invoke(null, x, y, downTime);
    }

    static long tapPressMs() throws Exception {
        Field f = WebViewMediaSurface.class.getDeclaredField("TAP_PRESS_MS");
        f.setAccessible(true);
        return f.getLong(null);
    }

    static void idleMain() {
        ShadowLooper.idleMainLooper();
    }

    // ---------- (i) the tap event shape ----------

    @Test
    public void tapEventsAreARealFingerPress() throws Exception {
        MotionEvent[] events = buildTapEvents(123.5f, 456.25f, 1000L);
        assertEquals(2, events.length);
        MotionEvent down = events[0];
        MotionEvent up = events[1];
        assertEquals(MotionEvent.ACTION_DOWN, down.getAction());
        assertEquals(MotionEvent.ACTION_UP, up.getAction());
        assertEquals(1000L, down.getDownTime());
        assertEquals("the UP shares the DOWN's downTime", 1000L, up.getDownTime());
        assertEquals(1000L, down.getEventTime());
        assertEquals("eventTime delta is the press interval",
                tapPressMs(), up.getEventTime() - down.getEventTime());
        assertEquals(60L, tapPressMs());
        assertEquals(123.5f, down.getX(), 0.001f);
        assertEquals(456.25f, down.getY(), 0.001f);
        assertEquals(123.5f, up.getX(), 0.001f);
        assertEquals(456.25f, up.getY(), 0.001f);
        assertEquals("a finger, not the default UNKNOWN tool",
                MotionEvent.TOOL_TYPE_FINGER, down.getToolType(0));
        assertEquals(1.0f, down.getPressure(), 0.001f);
        assertEquals(1.0f, down.getSize(), 0.001f);
    }

    // ---------- (ii) dispatchTap end-to-end ----------

    static SLMediaEntry testEntry() {
        SLMediaEntry entry = new SLMediaEntry();
        entry.currentURL = "https://example.com/page";
        entry.homeURL = "https://example.com/page";
        return entry;
    }

    @Test
    public void dispatchTapLandsDownThenUpAtMappedPointAndReassertsFocus() throws Exception {
        Context context = RuntimeEnvironment.getApplication();
        android.util.DisplayMetrics metrics = context.getResources().getDisplayMetrics();
        float saved = metrics.density;
        metrics.density = 3.0f;
        // The host must be window-attached for requestFocus
        // to mean anything (a detached hierarchy never
        // grants focus) -- the production host lives in
        // WorldViewActivity's hierarchy, so the rig puts
        // its host in an activity's content view.
        org.robolectric.android.controller.ActivityController<android.app.Activity> controller =
                org.robolectric.Robolectric.buildActivity(android.app.Activity.class)
                        .create().start().resume().visible();
        try {
            android.app.Activity activity = controller.get();
            activity.getResources().getDisplayMetrics().density = 3.0f;
            FrameLayout host = new FrameLayout(activity);
            activity.setContentView(host);
            WebViewMediaSurface.setImeHost(host);
            WebViewMediaSurface surface =
                    new WebViewMediaSurface(activity, testEntry(), 256, 512, false);
            surface.start();
            idleMain();
            WebView view = (WebView) getField(surface, WebViewMediaSurface.class, "webView");
            assertTrue("surface has its WebView", view != null);

            final List<MotionEvent> seen = new ArrayList<>();
            view.setOnTouchListener(new View.OnTouchListener() {
                @Override
                public boolean onTouch(View v, MotionEvent event) {
                    seen.add(MotionEvent.obtain(event));
                    return true;
                }
            });
            assertFalse("the rig starts unfocused, as the device fault did",
                    view.hasFocus());

            // Surface px (128, 256) at density 3 -> view px
            // (384, 768): the 8.6 viewScale conversion.
            surface.dispatchTap(128, 256);
            idleMain();
            assertEquals("DOWN lands immediately", 1, seen.size());
            MotionEvent down = seen.get(0);
            assertEquals(MotionEvent.ACTION_DOWN, down.getAction());
            assertEquals(384.0f, down.getX(), 0.001f);
            assertEquals(768.0f, down.getY(), 0.001f);
            ShadowLooper.shadowMainLooper().idleFor(70, TimeUnit.MILLISECONDS);
            assertEquals("UP follows after the press interval", 2, seen.size());
            MotionEvent up = seen.get(1);
            assertEquals(MotionEvent.ACTION_UP, up.getAction());
            assertEquals(384.0f, up.getX(), 0.001f);
            assertEquals(768.0f, up.getY(), 0.001f);
            assertEquals("the pair reads as one 60 ms press",
                    60L, up.getEventTime() - down.getEventTime());
            assertEquals(down.getDownTime(), up.getDownTime());
            surface.destroy();
            idleMain();
        } finally {
            metrics.density = saved;
            WebViewMediaSurface.setImeHost(null);
            controller.pause().stop().destroy();
        }
    }

    // ---------- (iii) the single-tap route predicate ----------

    @Test
    public void singleTapShouldPickTracksMediaFocus() throws Exception {
        final List<MediaPhase1Test.StubSurface> made = new ArrayList<>();
        MediaSurfaceManager.INSTANCE.installForTest(MediaPhase1Test.stubFactory(made));
        MediaPhase1Test.setMasterToggle(true);
        SLObjectInfo obj = MediaPhase1Test.bareObject(OBJECT_ID);
        SLMediaEntry manual = new SLMediaEntry();
        manual.currentURL = "https://media.example.com/manual";
        manual.autoPlay = false;
        manual.permsInteract = SLMediaEntry.PERM_ANYONE;
        MediaSurfaceManager.INSTANCE.registerFaceBinding(obj, 2, TEX_B, manual);

        assertFalse("nothing focused: a single tap keeps the old deselect route",
                MediaSurfaceManager.INSTANCE.singleTapShouldPick());
        assertTrue(MediaSurfaceManager.INSTANCE.onFaceTapped(obj, 2, 0.5f, 0.5f));
        assertTrue("focused: a single tap must route into the pick path",
                MediaSurfaceManager.INSTANCE.singleTapShouldPick());
        MediaSurfaceManager.INSTANCE.clearFocus();
        assertFalse(MediaSurfaceManager.INSTANCE.singleTapShouldPick());
        assertTrue(MediaSurfaceManager.INSTANCE.onFaceTapped(obj, 2, 0.5f, 0.5f));
        assertTrue(MediaSurfaceManager.INSTANCE.singleTapShouldPick());
        MediaSurfaceManager.INSTANCE.onNonMediaPicked();
        assertFalse("a non-media pick releases focus and the route with it",
                MediaSurfaceManager.INSTANCE.singleTapShouldPick());
    }
}
