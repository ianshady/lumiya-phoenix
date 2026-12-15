import static org.junit.Assert.*;
import android.content.Context;
import com.lumiyaviewer.lumiya.LumiyaApp;
import com.lumiyaviewer.lumiya.slproto.modules.SLGesturePlayer;
import com.lumiyaviewer.lumiya.slproto.modules.SLGesturePlayer.ArmedGestureInfo;
import java.lang.reflect.Field;
import java.nio.file.*;
import java.util.*;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

/** BUILD 9.26: gesture window active-first + search; inventory toggle sync. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class Build926SeamsTest {
    static ArmedGestureInfo g(String n, boolean a) {
        return new ArmedGestureInfo(n, UUID.nameUUIDFromBytes(n.getBytes()), a);
    }
    @Before public void setUp() throws Exception {
        Context ctx = RuntimeEnvironment.getApplication();
        Field m = LumiyaApp.class.getDeclaredField("mContext"); m.setAccessible(true); m.set(null, ctx);
        Field p = LumiyaApp.class.getDeclaredField("prefs"); p.setAccessible(true); p.set(null, null);
        LumiyaApp.getDefaultSharedPreferences().edit().clear().commit();
    }
    @Test public void deactivatedShownBelowActive() {
        List<ArmedGestureInfo> in = Arrays.asList(
            g("Zebra", false), g("apple", true), g("Mango", false), g("Banana", true));
        List<ArmedGestureInfo> out = SLGesturePlayer.sortActiveFirst(in);
        assertEquals(4, out.size());
        assertEquals("apple", out.get(0).getName());
        assertEquals("Banana", out.get(1).getName());
        assertEquals("Mango", out.get(2).getName());
        assertEquals("Zebra", out.get(3).getName());
        assertFalse(out.get(2).isActive()); assertFalse(out.get(3).isActive());
    }
    @Test public void searchFiltersByNamePreservingOrder() {
        List<ArmedGestureInfo> in = SLGesturePlayer.sortActiveFirst(Arrays.asList(
            g("Wave Hello", true), g("wave bye", false), g("Dance", true)));
        List<ArmedGestureInfo> out = SLGesturePlayer.filterGestures(in, " WAVE ");
        assertEquals(2, out.size());
        assertEquals("Wave Hello", out.get(0).getName());
        assertEquals("wave bye", out.get(1).getName());
        assertEquals(3, SLGesturePlayer.filterGestures(in, "").size());
        assertEquals(3, SLGesturePlayer.filterGestures(in, null).size());
        assertEquals(0, SLGesturePlayer.filterGestures(in, "zzz").size());
    }
    @Test public void toggleSyncsThroughPersistedSet() {
        UUID asset = UUID.fromString("11111111-2222-3333-4444-555555555555");
        // Inventory-page toggle writes the same set the panel reads.
        SLGesturePlayer.setGestureActive(asset, false);
        assertFalse(SLGesturePlayer.isGestureActive(asset));
        assertTrue(LumiyaApp.getDefaultSharedPreferences()
            .getStringSet(SLGesturePlayer.PREF_INACTIVE_GESTURES, null).contains(asset.toString()));
        SLGesturePlayer.setGestureActive(asset, true);
        assertTrue(SLGesturePlayer.isGestureActive(asset));
    }
    @Test public void sourcePins() throws Exception {
        String panel = new String(Files.readAllBytes(Paths.get(
            "../app/src/main/java/com/lumiyaviewer/lumiya/ui/render/GesturePanelView.java")));
        assertTrue(panel.contains("Search gestures"));
        assertTrue(panel.contains("filterGestures"));
        assertTrue(panel.contains("No gestures match your search"));
        String inv = new String(Files.readAllBytes(Paths.get(
            "../app/src/main/java/com/lumiyaviewer/lumiya/ui/inventory/AssetInfoFragment.java")));
        assertTrue(inv.contains("insertGestureActiveToggle"));
        assertTrue(inv.contains("updateGestureActiveToggle"));
        assertTrue(inv.contains("SLGesturePlayer.setGestureActive(assetID, checked)"));
        assertFalse(panel.contains("DiagLog")); assertFalse(inv.contains("DiagLog"));
    }
}
