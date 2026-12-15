import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.chat.SLURLLinkifier;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.UUID;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import sun.misc.Unsafe;
import java.lang.reflect.Field;

/**
 * BUILD 9.21 rig proof: agent links in chat render as a name,
 * never the raw secondlife:///app/agent/<uuid>/about URL.
 * Object greeters ("<agent link>: Hello X") showed the raw link
 * because PROFILE classified with a null label and processBody
 * fell back to the URL text.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class Build921SeamsTest {

    static final UUID AGENT =
            UUID.fromString("9f1ec591-7202-4ed9-8e24-678ac44863ed");
    static final UUID SELF =
            UUID.fromString("11111111-2222-3333-4444-555555555555");

    /** UserManager with no dao session: name cache misses. */
    static UserManager bareUserManager() throws Exception {
        Field f = Unsafe.class.getDeclaredField("theUnsafe");
        f.setAccessible(true);
        Unsafe unsafe = (Unsafe) f.get(null);
        return (UserManager) unsafe.allocateInstance(UserManager.class);
    }

    @Test
    public void agentAboutLinkRendersNameNotRawUrl() throws Exception {
        String text = "secondlife:///app/agent/" + AGENT + "/about: Hello Nickobag";
        SLURLLinkifier.BodyResult r =
                SLURLLinkifier.INSTANCE.processBody(text, SELF, bareUserManager());
        assertTrue(r.getHasLinks());
        assertEquals("Resident: Hello Nickobag", r.getBody().toString());
        assertFalse(r.getBody().toString().contains("secondlife://"));
    }

    @Test
    public void agentMentionAndImLinksRenderName() throws Exception {
        for (String action : new String[] {"mention", "inspect", "im"}) {
            String text = "hi secondlife:///app/agent/" + AGENT + "/" + action + " there";
            SLURLLinkifier.BodyResult r =
                    SLURLLinkifier.INSTANCE.processBody(text, SELF, bareUserManager());
            assertEquals(action, "hi Resident there", r.getBody().toString());
            assertTrue(r.getHasLinks());
        }
    }

    @Test
    public void bracketLabelFormConsumed() throws Exception {
        String text = "[secondlife:///app/agent/" + AGENT + "/about Shyloh] good to have you";
        SLURLLinkifier.BodyResult r =
                SLURLLinkifier.INSTANCE.processBody(text, SELF, bareUserManager());
        assertEquals("Shyloh good to have you", r.getBody().toString());
        assertTrue(r.getHasLinks());
    }

    @Test
    public void teleportAndPlainTextUnchanged() throws Exception {
        SLURLLinkifier.BodyResult tp = SLURLLinkifier.INSTANCE.processBody(
                "meet at secondlife://RockinRobin/128/128/25 please",
                SELF, bareUserManager());
        assertTrue(tp.getBody().toString().contains("RockinRobin (128,128,25)"));
        SLURLLinkifier.BodyResult plain = SLURLLinkifier.INSTANCE.processBody(
                "just plain chat, no links", SELF, bareUserManager());
        assertEquals("just plain chat, no links", plain.getBody().toString());
        assertFalse(plain.getHasLinks());
    }

    @Test
    public void sourcePins() throws Exception {
        String src = new String(Files.readAllBytes(Paths.get(
                "../app/src/main/java/com/lumiyaviewer/lumiya/ui/chat/SLURLLinkifier.java")),
                "UTF-8");
        assertTrue(src.contains("resolveAgentLabel"));
        assertTrue(src.contains("getUserNameDao().load(uuid)"));
        assertTrue(src.contains("getLegacyUserNames()"));
        assertTrue(src.contains("getUserNames().subscribe(uuid"));
        assertTrue(src.contains("return \"Resident\";"));
    }
}
