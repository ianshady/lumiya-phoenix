import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.lumiyaviewer.lumiya.slproto.inventory.SLInventoryEntry;
import com.lumiyaviewer.lumiya.ui.inventory.InventoryFilterSelection;
import com.lumiyaviewer.lumiya.ui.inventory.InventoryFilterSelection.Filter;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.junit.Test;

/** BUILD 9.39: inventory filters dead on device (9.38 verdict:
 * "Filters are there but none work", worn 0 AND unworn 0, sort by
 * newest doesn't work). Conviction: scope. 9.38 post-filtered one
 * folder's direct children; at root those are (almost) all folders,
 * and matches() hides folders under worn/recent/type filters, so
 * every filter returned 0. Sort-newest was folder-scoped with
 * folders pinned first. Fix: active filter scopes to ALL inventory
 * (search-style global query + search-process fetch walk), explicit
 * newest/alphabetical sort of filtered results, Sort control in the
 * filter dialog. Fixture below is device-realistic: root direct
 * children = system/user folders only; worn/unworn/clothing/recent
 * items live in subfolders (global rows). */
public class Build939SeamsTest {

    static final long NOW = 1800000000L;

    static SLInventoryEntry entry(String name, int assetType, int invType,
            int creationDate, boolean folder) {
        SLInventoryEntry e = new SLInventoryEntry();
        e.uuid = UUID.randomUUID();
        e.assetUUID = UUID.randomUUID();
        e.name = name;
        e.assetType = assetType;
        e.invType = invType;
        e.creationDate = creationDate;
        e.isFolder = folder;
        return e;
    }

    static Filter filter(int cat, int worn, int recent, int links) {
        Filter f = new Filter();
        f.category = cat;
        f.worn = worn;
        f.recent = recent;
        f.links = links;
        return f;
    }

    /** Root direct children as on device: folders only. */
    static List<SLInventoryEntry> rootChildren() {
        List<SLInventoryEntry> root = new ArrayList<>();
        String[] names = {"Clothing", "Objects", "Current Outfit",
            "My Outfits", "Gestures", "Landmarks", "Notecards",
            "Textures", "Sounds", "Animations", "Body Parts",
            "Lost And Found", "Trash", "Received Items"};
        for (int i = 0; i < names.length; i++) {
            SLInventoryEntry f = entry(names[i], 8, 8, 0, true);
            f.typeDefault = i;
            root.add(f);
        }
        root.add(entry("My Stuff", 8, 8, (int) (NOW - 86400), true));
        return root;
    }

    static class Fixture {
        List<SLInventoryEntry> global = new ArrayList<>();
        Set<UUID> wornUuids = new HashSet<>();
        SLInventoryEntry wornShirt;
        SLInventoryEntry wornHair;
        SLInventoryEntry unwornDress;
        SLInventoryEntry recentNotecard;
        SLInventoryEntry oldGesture;

        Fixture() {
            global.addAll(rootChildren());
            wornShirt = entry("Worn Shirt", 5, 18, (int) (NOW - 7200), false);
            wornShirt.flags = 4;
            wornHair = entry("Worn Hair", 13, 18, (int) (NOW - 3600), false);
            wornHair.flags = 2;
            unwornDress = entry("Unworn Dress", 5, 18,
                    (int) (NOW - 30 * 86400), false);
            recentNotecard = entry("Recent Note", 7, 7,
                    (int) (NOW - 600), false);
            oldGesture = entry("Old Gesture", 21, 20,
                    (int) (NOW - 90 * 86400), false);
            global.addAll(Arrays.asList(wornShirt, wornHair,
                    unwornDress, recentNotecard, oldGesture));
            wornUuids.add(wornShirt.uuid);
            wornUuids.add(wornHair.uuid);
        }

        List<SLInventoryEntry> run(Filter f, List<SLInventoryEntry> scope,
                boolean newestFirst) {
            return InventoryFilterSelection.filterAndSort(f, scope,
                    e -> null, e -> wornUuids.contains(e.uuid),
                    NOW, newestFirst);
        }
    }

    @Test
    public void rootScopeReproducesBothEmpty() {
        Fixture fx = new Fixture();
        // 9.38 behaviour: filter over root direct children only.
        assertEquals(0, fx.run(filter(0,
                InventoryFilterSelection.WORN_ONLY, 0, 0),
                rootChildren(), true).size());
        assertEquals(0, fx.run(filter(0,
                InventoryFilterSelection.WORN_NOT, 0, 0),
                rootChildren(), true).size());
        assertEquals(0, fx.run(filter(
                InventoryFilterSelection.CAT_CLOTHING, 0, 0, 0),
                rootChildren(), true).size());
    }

    @Test
    public void globalScopeWornAndUnwornPartition() {
        Fixture fx = new Fixture();
        List<SLInventoryEntry> worn = fx.run(filter(0,
                InventoryFilterSelection.WORN_ONLY, 0, 0),
                fx.global, true);
        assertEquals(2, worn.size());
        assertTrue(worn.contains(fx.wornShirt));
        assertTrue(worn.contains(fx.wornHair));
        List<SLInventoryEntry> unworn = fx.run(filter(0,
                InventoryFilterSelection.WORN_NOT, 0, 0),
                fx.global, true);
        assertEquals(3, unworn.size());
        assertTrue(unworn.contains(fx.unwornDress));
        assertFalse(unworn.contains(fx.wornShirt));
    }

    @Test
    public void globalScopeTypeAndRecent() {
        Fixture fx = new Fixture();
        List<SLInventoryEntry> clothing = fx.run(filter(
                InventoryFilterSelection.CAT_CLOTHING, 0, 0, 0),
                fx.global, true);
        assertEquals(2, clothing.size());
        List<SLInventoryEntry> recent = fx.run(filter(0, 0,
                InventoryFilterSelection.RECENT_DAY, 0),
                fx.global, true);
        assertEquals(3, recent.size());
        assertEquals(fx.recentNotecard, recent.get(0));
    }

    @Test
    public void sortNewestAndAlphabetical() {
        Fixture fx = new Fixture();
        List<SLInventoryEntry> newest = fx.run(filter(0, 0, 0,
                InventoryFilterSelection.LINKS_SHOW), fx.global, true);
        // Items newest-first, no folders pinned above items when a
        // filter result is flat: first row is the newest item.
        assertEquals(fx.recentNotecard, newest.get(0));
        assertEquals(fx.wornHair, newest.get(1));
        assertEquals(fx.wornShirt, newest.get(2));
        List<SLInventoryEntry> alpha = fx.run(filter(
                InventoryFilterSelection.CAT_CLOTHING, 0, 0, 0),
                fx.global, false);
        assertEquals(fx.unwornDress, alpha.get(0));
        assertEquals(fx.wornShirt, alpha.get(1));
    }

    @Test
    public void wiringGlobalScopeAndSortControl() throws Exception {
        String frag = new String(Files.readAllBytes(Paths.get(
                "../app/src/main/java/com/lumiyaviewer/lumiya/ui/"
                + "inventory/InventoryFragment.java")), "UTF-8");
        // Global scope: search-style query (contains "") + fetch walk.
        assertTrue(frag.contains("globalEntryList"));
        assertTrue(frag.contains("getSearchProcess()"));
        // 9.40: flat filterAndSort view superseded by prunedView
        // (folders listed, Firestorm-style); global scope stands.
        assertTrue(frag.contains("prunedView"));
        assertTrue(frag.contains("in all inventory"));
        // Sort control in filter dialog, persisted via helper pref.
        assertTrue(frag.contains("\"Sort\""));
        assertTrue(frag.contains("setSortOrder$app_debug"));
        // No diag.
        assertFalse(frag.contains("DiagLog"));
    }
}
