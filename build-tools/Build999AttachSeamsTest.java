import static org.junit.Assert.*;
import org.junit.Test;
import java.nio.file.*;
import java.util.*;
import com.lumiyaviewer.lumiya.slproto.modules.CofLinkPolicy;

/* BUILD 9.99: attachments removed after multiple logins.
 * COF links may only be deleted on explicit detach /
 * take-off intent, never because local wanted/worn
 * bookkeeping is incomplete (partial or stale inventory
 * cache, unresolved link targets, failed wearable
 * downloads, multi-layer layers absent from the legacy
 * AgentWearablesUpdate). COF data from a failed fetch
 * or a previous session must not be acted on, and a
 * replace-all outfit change must not run on a stale or
 * failed outfit-folder fetch. Rig only; device verdict
 * pending, nothing confirmed. */
public class Build999AttachSeamsTest {

    private static String src(String p) throws Exception {
        return new String(Files.readAllBytes(Paths.get(
            "../app/src/main/java/com/lumiyaviewer/lumiya/"
            + p)), "UTF-8");
    }

    @Test public void attachmentInvTypes() {
        // Firestorm ATTACHMENT_MASK: IT_OBJECT | IT_ATTACHMENT.
        assertTrue(CofLinkPolicy.isAttachmentInvType(6));
        assertTrue(CofLinkPolicy.isAttachmentInvType(17));
        assertFalse(CofLinkPolicy.isAttachmentInvType(18));
        assertFalse(CofLinkPolicy.isAttachmentInvType(8));
        assertFalse(CofLinkPolicy.isAttachmentInvType(-1));
    }

    @Test public void killOnlyOnExplicitIntent() {
        UUID item = UUID.randomUUID();
        UUID other = UUID.randomUUID();
        Set<UUID> none = Collections.emptySet();
        Set<UUID> intent = new HashSet<UUID>(
            Collections.singletonList(item));
        // Unknown to local bookkeeping is NOT a reason to
        // delete a COF link (the relogin removal route).
        assertFalse(CofLinkPolicy.shouldKillAttachmentLink(
            item, none));
        assertFalse(CofLinkPolicy.shouldKillWearableLink(
            item, none));
        assertFalse(CofLinkPolicy.shouldKillAttachmentLink(
            other, intent));
        assertTrue(CofLinkPolicy.shouldKillAttachmentLink(
            item, intent));
        assertTrue(CofLinkPolicy.shouldKillWearableLink(
            item, intent));
        assertFalse(CofLinkPolicy.shouldKillAttachmentLink(
            null, intent));
        assertFalse(CofLinkPolicy.shouldKillAttachmentLink(
            item, null));
    }

    @Test public void cofDataCompletenessGate() {
        UUID session = UUID.randomUUID();
        UUID stale = UUID.randomUUID();
        assertTrue(CofLinkPolicy.cofDataUsable(
            session, session, false));
        assertFalse(CofLinkPolicy.cofDataUsable(
            stale, session, false));
        assertFalse(CofLinkPolicy.cofDataUsable(
            session, session, true));
        assertFalse(CofLinkPolicy.cofDataUsable(
            null, session, false));
        assertFalse(CofLinkPolicy.cofDataUsable(
            session, null, false));
    }

    @Test public void replaceAllGate() {
        UUID session = UUID.randomUUID();
        UUID stale = UUID.randomUUID();
        // Explicit selection (no outfit folder) is allowed.
        assertTrue(CofLinkPolicy.replaceAllAllowed(
            false, null, session, false));
        assertTrue(CofLinkPolicy.replaceAllAllowed(
            true, session, session, false));
        // Stale-cache or failed outfit folder: detach-all
        // on a partial list would strip attachments.
        assertFalse(CofLinkPolicy.replaceAllAllowed(
            true, stale, session, false));
        assertFalse(CofLinkPolicy.replaceAllAllowed(
            true, session, session, true));
        assertFalse(CofLinkPolicy.replaceAllAllowed(
            true, null, session, false));
    }

    @Test public void appearanceWiring() throws Exception {
        String s = src(
            "slproto/modules/SLAvatarAppearance.java");
        assertTrue(s.contains(
            "CofLinkPolicy.shouldKillAttachmentLink"));
        assertTrue(s.contains(
            "CofLinkPolicy.shouldKillWearableLink"));
        assertTrue(s.contains("takeOffIntentItems"));
        assertTrue(s.contains(
            "CofLinkPolicy.cofDataUsable"));
        assertTrue(s.contains(
            "CofLinkPolicy.isAttachmentInvType"));
        assertTrue(s.contains(
            "CofLinkPolicy.replaceAllAllowed"));
        // No kill merely for absence from wanted/worn sets.
        assertFalse(s.contains(
            "not found in wanted attachments"));
        // Rescue merge must not iterate a set it mutates.
        assertFalse(s.contains(
            "it = attachedNow.iterator();"));
        // Closed circuit must not write COF state.
        assertTrue(s.contains("circuitClosed"));
    }

    @Test public void wornItemIDsAreInventoryIDs() throws Exception {
        String s = src(
            "slproto/modules/SLAvatarAppearance.java");
        // Save-outfit links by WornItem id: it must be the
        // inventory item id, not the rezzed object id or
        // the wearable asset id, or saved outfits omit
        // attachments/clothing and wearing one strips them.
        assertTrue(s.contains("objectInfo.getAttachedToUUID() != null ? objectInfo.getAttachedToUUID() : objectInfo.getId()"));
        assertTrue(s.contains("wearable.getItemID() != null ? wearable.getItemID() : next.getColumnKey()"));
    }

    @Test public void inventoryWiring() throws Exception {
        String m = src(
            "slproto/users/manager/InventoryManager.java");
        // A failed folder fetch is not a complete result:
        // the next subscription must refetch, not serve
        // the partial cache as this session's truth.
        assertTrue(m.contains("!result.fetchFailed"));
    }
}
