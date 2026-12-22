import static org.junit.Assert.*;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import java.nio.file.*;
import java.util.UUID;
import java.lang.reflect.Field;
import sun.misc.Unsafe;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.chat.SLURLLinkifier;

/* BUILD 9.104 seams: SLURLs in chat bubbles. The chat
 * window linkified (9.21) but plain-text surfaces (3D
 * bubbles via FadingTextViewLog -> getPlainTextMessage,
 * notifications, last-message rows) showed the raw
 * secondlife:///app/agent/<uuid>/about URL. Rig only;
 * device verdict pending. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, manifest = Config.NONE)
public class Build9104SeamsTest {
    static final UUID AGENT =
        UUID.fromString("bab42e1f-77de-4932-8759-d5c0b1372df7");
    static final UUID SELF =
        UUID.fromString("11111111-2222-3333-4444-555555555555");

    static UserManager bareUserManager() throws Exception {
        Field f = Unsafe.class.getDeclaredField("theUnsafe");
        f.setAccessible(true);
        return (UserManager) ((Unsafe) f.get(null))
            .allocateInstance(UserManager.class);
    }
    static String src(String p) throws Exception {
        return new String(Files.readAllBytes(Paths.get(
            "../app/src/main/java/com/lumiyaviewer/lumiya/" + p)),
            "UTF-8");
    }
    static String body(String text) throws Exception {
        return SLURLLinkifier.INSTANCE
            .processBody(text, SELF, bareUserManager())
            .getBody().toString();
    }

    @Test public void screenshotFormRendersName() throws Exception {
        String out = body("secondlife:///app/agent/" + AGENT
            + "/about: ADELE FOR THE AWESOME LOVEN");
        assertEquals("Resident: ADELE FOR THE AWESOME LOVEN", out);
        assertFalse(out.contains("secondlife://"));
    }

    @Test public void groupParcelChatLabelsNotRaw() throws Exception {
        assertEquals("see Group profile ok",
            body("see secondlife:///app/group/" + AGENT + "/about ok"));
        assertEquals("see Parcel info ok",
            body("see secondlife:///app/parcel/" + AGENT + "/about ok"));
        assertEquals("say hello",
            body("say secondlife:///app/chat/0/hello"));
    }

    @Test public void unknownAppBracketLabelShown() throws Exception {
        assertEquals("My Object here",
            body("[secondlife:///app/object/" + AGENT + " My Object] here"));
        assertEquals("Thing here",
            body("[secondlife:///app/inventory/" + AGENT + " Thing] here"));
        assertEquals("Exp here",
            body("[secondlife:///app/experience/" + AGENT + " Exp] here"));
    }

    @Test public void regionTeleportStillLabelled() throws Exception {
        assertTrue(body("meet secondlife://RockinRobin/128/128/25")
            .contains("RockinRobin (128,128,25)"));
        assertTrue(body("go secondlife:///app/region/RockinRobin/1/2/3")
            .contains("RockinRobin (1,2,3)"));
    }

    @Test public void skyOnlyWatchdogAndSpatialInit() throws Exception {
        String renderer = src("render/WorldViewRenderer.java");
        assertFalse(renderer.contains(
            "PrimComputeExecutor.INSTANCE.getInstance().execute(this.initSpatialIndexRunnable)"));
        assertTrue(renderer.contains("executeOnSpatialThread(this.initSpatialIndexRunnable)"));
        assertTrue(renderer.contains("BUILD 9.104 watchdog"));
        assertTrue(renderer.contains("queueInitSpatialIndex();"));
        String spatial = src("render/spatial/SpatialObjectIndex.java");
        assertTrue(spatial.contains("executeOnSpatialThread"));
        assertTrue(spatial.contains("requestDrawListRebuild"));
        String prim = src("res/executors/PrimComputeExecutor.java");
        assertTrue(prim.contains("pausedForMs > 4000L"));
        /* BUILD 9.104 clean: dev tool removed, 9.103 dev
         * release withdrawn at Nessa's direction. */
        assertFalse(Files.exists(Paths.get(
            "../app/src/main/java/com/lumiyaviewer/lumiya/ui/render/DevScan.java")));
        String activity = src("ui/render/WorldViewActivity.java");
        assertFalse(activity.contains("DevScan"));
        assertFalse(activity.contains("devScanButton"));
    }

    @Test public void chatBottomLineReanchorsOnResize() throws Exception {
        String chat = src("ui/chat/ChatFragment.java");
        assertTrue(chat.contains("setHasFixedSize(false)"));
        assertTrue(chat.contains("addOnLayoutChangeListener"));
        assertTrue(chat.contains("bottom line clipped until rotation"));
    }

    @Test public void plainAndBubblePathsLinkify() throws Exception {
        String event = src("slproto/chat/generic/SLChatEvent.java");
        int plain = event.indexOf("getPlainTextMessage(Context context, UserManager userManager, boolean z, String str, String str2)");
        assertTrue(plain > 0);
        String plainBody = event.substring(plain, plain + 2500);
        assertTrue(plainBody.contains("SLURLLinkifier.INSTANCE.processBody"));
        String bubble = src("ui/render/FadingTextViewLog.java");
        assertTrue(bubble.contains("BufferType.SPANNABLE"));
        assertTrue(bubble.contains("getMovementMethod()"));
        assertFalse(bubble.contains("\"[IM] \" + charSequence"));
    }
}
