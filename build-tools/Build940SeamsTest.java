import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.lumiyaviewer.lumiya.slproto.inventory.SLInventoryEntry;
import com.lumiyaviewer.lumiya.ui.inventory.InventoryFilterSelection;
import com.lumiyaviewer.lumiya.ui.inventory.InventoryFilterSelection.Filter;
import com.lumiyaviewer.lumiya.ui.inventory.InventoryFilterSelection.PrunedView;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.junit.Test;

/** BUILD 9.40: filtered view folder pruning. Nessa (2026-12-14
 * 23:36 MST): filters all work on 9.39, but "In firestorm when
 * using a filter folders are listed not the actual item it makes
 * finding things easier, right now all items are being listed and
 * its very messy". Also remove the original sort function in the
 * inventory UI (still doesn't function; filter-dialog sort stays).
 * Fixture is a device-shaped tree: root folder (typeDefault 8),
 * system/user folders under it, items nested 2-3 deep, a loose
 * root item, and an orphan whose parent row is not loaded. */
public class Build940SeamsTest {

    static final long NOW = 1800000000L;
    static final UUID ZERO = new UUID(0L, 0L);

    static SLInventoryEntry entry(String name, int assetType, int invType,
            int creationDate, boolean folder, UUID parent) {
        SLInventoryEntry e = new SLInventoryEntry();
        e.uuid = UUID.randomUUID();
        e.assetUUID = UUID.randomUUID();
        e.name = name;
        e.assetType = assetType;
        e.invType = invType;
        e.creationDate = creationDate;
        e.isFolder = folder;
        e.parentUUID = parent;
        e.typeDefault = -1;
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

    static class Fixture {
        List<SLInventoryEntry> global = new ArrayList<>();
        Set<UUID> wornUuids = new HashSet<>();
        SLInventoryEntry root;
        SLInventoryEntry clothing;
        SLInventoryEntry dresses;
        SLInventoryEntry formal;
        SLInventoryEntry hats;
        SLInventoryEntry objects;
        SLInventoryEntry gestures;
        SLInventoryEntry redDress;
        SLInventoryEntry blueDress;
        SLInventoryEntry gown;
        SLInventoryEntry cap;
        SLInventoryEntry looseShirt;
        SLInventoryEntry orphanDress;
        SLInventoryEntry chair;
        SLInventoryEntry wave;

        Fixture() {
            root = entry("My Inventory", 8, 8, 0, true, ZERO);
            root.typeDefault = 8;
            clothing = entry("Clothing", 8, 8, 0, true, root.uuid);
            clothing.typeDefault = 5;
            objects = entry("Objects", 8, 8, 0, true, root.uuid);
            gestures = entry("Gestures", 8, 8, 0, true, root.uuid);
            dresses = entry("Dresses", 8, 8, 0, true, clothing.uuid);
            hats = entry("Hats", 8, 8, 0, true, clothing.uuid);
            formal = entry("Formal", 8, 8, 0, true, dresses.uuid);
            redDress = entry("Red Dress", 5, 18,
                    (int) (NOW - 3600), false, dresses.uuid);
            blueDress = entry("Blue Dress", 5, 18,
                    (int) (NOW - 7200), false, dresses.uuid);
            gown = entry("Gown", 5, 18,
                    (int) (NOW - 1800), false, formal.uuid);
            cap = entry("Cap", 5, 18,
                    (int) (NOW - 900), false, hats.uuid);
            looseShirt = entry("Loose Shirt", 5, 18,
                    (int) (NOW - 600), false, root.uuid);
            orphanDress = entry("Orphan Dress", 5, 18,
                    (int) (NOW - 300), false, UUID.randomUUID());
            chair = entry("Chair", 6, 6,
                    (int) (NOW - 500), false, objects.uuid);
            wave = entry("Wave", 21, 20,
                    (int) (NOW - 400), false, gestures.uuid);
            global.addAll(Arrays.asList(root, clothing, objects,
                    gestures, dresses, hats, formal, redDress,
                    blueDress, gown, cap, looseShirt, orphanDress,
                    chair, wave));
            wornUuids.add(redDress.uuid);
        }

        PrunedView run(Filter f, UUID current, boolean newestFirst) {
            return run(f, current, newestFirst, null);
        }

        PrunedView run(Filter f, UUID current, boolean newestFirst,
                String nameContains) {
            return InventoryFilterSelection.prunedView(f, global,
                    e -> null, e -> wornUuids.contains(e.uuid),
                    NOW, newestFirst, current, nameContains);
        }
    }

    static List<String> names(PrunedView v) {
        List<String> out = new ArrayList<>();
        for (SLInventoryEntry e : v.entries) {
            out.add(e.name);
        }
        return out;
    }

    @Test
    public void rootListsFoldersNotFlatItems() {
        Fixture fx = new Fixture();
        PrunedView v = fx.run(filter(
                InventoryFilterSelection.CAT_CLOTHING, 0, 0, 0),
                null, true);
        // Only the folder containing clothing matches, plus items
        // that live at root / have no loaded parent. No Gestures,
        // Objects, and no nested dresses dumped flat.
        assertEquals(Arrays.asList("Clothing", "Orphan Dress",
                "Loose Shirt"), names(v));
        assertEquals(6, v.matchCount);
        assertEquals(1, v.folderCount);
    }

    @Test
    public void expandFolderShowsSubfoldersThenMatches() {
        Fixture fx = new Fixture();
        Filter clothing = filter(
                InventoryFilterSelection.CAT_CLOTHING, 0, 0, 0);
        PrunedView inClothing = fx.run(clothing, fx.clothing.uuid, true);
        assertEquals(Arrays.asList("Dresses", "Hats"),
                names(inClothing));
        PrunedView inDresses = fx.run(clothing, fx.dresses.uuid, true);
        // Subfolder with a match first, then direct matches newest.
        assertEquals(Arrays.asList("Formal", "Red Dress",
                "Blue Dress"), names(inDresses));
        PrunedView inFormal = fx.run(clothing, fx.formal.uuid, true);
        assertEquals(Arrays.asList("Gown"), names(inFormal));
        // A folder with no matches inside is an empty view, and the
        // total match count is scope-wide, not per-folder.
        PrunedView inGestures = fx.run(clothing, fx.gestures.uuid, true);
        assertEquals(0, inGestures.entries.size());
        assertEquals(6, inGestures.matchCount);
    }

    @Test
    public void wornOnlyPrunesToContainingFolder() {
        Fixture fx = new Fixture();
        Filter worn = filter(0, InventoryFilterSelection.WORN_ONLY, 0, 0);
        PrunedView v = fx.run(worn, null, true);
        assertEquals(Arrays.asList("Clothing"), names(v));
        assertEquals(1, v.matchCount);
        PrunedView inDresses = fx.run(worn, fx.dresses.uuid, true);
        assertEquals(Arrays.asList("Red Dress"), names(inDresses));
    }

    @Test
    public void alphabeticalSortWithinPrunedView() {
        Fixture fx = new Fixture();
        Filter clothing = filter(
                InventoryFilterSelection.CAT_CLOTHING, 0, 0, 0);
        PrunedView alpha = fx.run(clothing, fx.dresses.uuid, false);
        assertEquals(Arrays.asList("Formal", "Blue Dress",
                "Red Dress"), names(alpha));
        PrunedView alphaRoot = fx.run(clothing, null, false);
        assertEquals(Arrays.asList("Clothing", "Loose Shirt",
                "Orphan Dress"), names(alphaRoot));
    }

    @Test
    public void nameSearchComposesWithPruning() {
        Fixture fx = new Fixture();
        PrunedView v = fx.run(filter(0, 0, 0,
                InventoryFilterSelection.LINKS_HIDE),
                null, true, "dress");
        assertEquals(Arrays.asList("Clothing", "Orphan Dress"),
                names(v));
        // Red/Blue/Orphan Dress plus the Dresses folder itself,
        // whose name also contains the search text.
        assertEquals(4, v.matchCount);
    }

    @Test
    public void foldersCategoryShowsFolderTree() {
        Fixture fx = new Fixture();
        PrunedView v = fx.run(filter(
                InventoryFilterSelection.CAT_FOLDERS, 0, 0, 0),
                null, false);
        assertEquals(Arrays.asList("Clothing", "Gestures", "Objects"),
                names(v));
        // All folders except the inventory root itself.
        assertEquals(6, v.matchCount);
        PrunedView inClothing = fx.run(filter(
                InventoryFilterSelection.CAT_FOLDERS, 0, 0, 0),
                fx.clothing.uuid, false);
        assertEquals(Arrays.asList("Dresses", "Hats"),
                names(inClothing));
    }

    @Test
    public void parentCycleDoesNotHangOrLoseMatch() {
        Fixture fx = new Fixture();
        SLInventoryEntry a = entry("Cycle A", 8, 8, 0, true, null);
        SLInventoryEntry b = entry("Cycle B", 8, 8, 0, true, a.uuid);
        a.parentUUID = b.uuid;
        SLInventoryEntry item = entry("Cycle Dress", 5, 18,
                (int) (NOW - 100), false, a.uuid);
        fx.global.addAll(Arrays.asList(a, b, item));
        PrunedView v = fx.run(filter(
                InventoryFilterSelection.CAT_CLOTHING, 0, 0, 0),
                null, true);
        assertEquals(7, v.matchCount);
        assertTrue(names(v).contains("Cycle A")
                || names(v).contains("Cycle B")
                || names(v).contains("Cycle Dress"));
    }

    @Test
    public void wiringPrunedNavigationAndSortRemoval() throws Exception {
        String base = "../app/src/main/java/com/lumiyaviewer/lumiya/"
                + "ui/inventory/";
        String frag = new String(Files.readAllBytes(
                Paths.get(base + "InventoryFragment.java")), "UTF-8");
        // Pruned view + filtered folder navigation that keeps the
        // filter (and selection) instead of clearing on folder tap.
        assertTrue(frag.contains("prunedView"));
        assertTrue(frag.contains("filteredFolderStack"));
        // Filter-dialog sort retained.
        assertTrue(frag.contains("\"Sort\""));
        assertTrue(frag.contains("setSortOrder$app_debug"));
        assertFalse(frag.contains("DiagLog"));
        // Original sort UI removed: no menu item, no activity dialog.
        String menu = new String(Files.readAllBytes(Paths.get(
                "../app/src/main/res/menu/inventory_menu.xml")),
                "UTF-8");
        assertFalse(menu.contains("item_sort_order"));
        String activity = new String(Files.readAllBytes(
                Paths.get(base + "InventoryActivity.java")), "UTF-8");
        assertFalse(activity.contains("item_sort_order"));
        // (Kotlin @Metadata name table still mentions it; the code
        // must not.)
        assertFalse(activity.contains("selectSortOrder()"));
    }
}
