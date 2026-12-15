import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.lumiyaviewer.lumiya.slproto.inventory.SLInventoryEntry;
import com.lumiyaviewer.lumiya.ui.inventory.InventoryFilterSelection;
import com.lumiyaviewer.lumiya.ui.inventory.InventoryFilterSelection.Filter;
import com.lumiyaviewer.lumiya.ui.inventory.InventoryFilterSelection.Selection;
import com.lumiyaviewer.lumiya.ui.inventory.InventoryFilterSelection.WearPlan;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import org.junit.Test;

/** BUILD 9.38: inventory overhaul Phase 1+2 (spec:
 * ~/workspace/inventory-overhaul/spec.md; desks firestorm-desk.md +
 * phoenix-desk.md). Phase 1: type/category + worn + recent + links
 * filter, link-aware, one predicate for folder and search scope.
 * Phase 2: long-press multi-select, Wear exactly this / Add to
 * outfit via a single ChangeOutfit(list, replaceAll, null).
 * The pure seam is InventoryFilterSelection; these tests pin its
 * predicate matrix and wear-list building, plus the fragment /
 * adapter wiring fences (disabled in select/transfer/save and the
 * split-screen master pane, outfits worn-checkbox untouched). */
public class Build938SeamsTest {

    static final long NOW = 1800000000L;

    static SLInventoryEntry entry(int assetType, int invType) {
        SLInventoryEntry e = new SLInventoryEntry();
        e.uuid = UUID.randomUUID();
        e.assetUUID = UUID.randomUUID();
        e.name = "item-" + assetType + "-" + invType;
        e.assetType = assetType;
        e.invType = invType;
        e.creationDate = (int) (NOW - 3600);
        return e;
    }

    static SLInventoryEntry folder(boolean linkFolder) {
        SLInventoryEntry e = entry(linkFolder ? 25 : 8, 8);
        e.isFolder = !linkFolder;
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

    static boolean m(Filter f, SLInventoryEntry e) {
        return InventoryFilterSelection.matches(f, e, null, false, NOW);
    }

    @Test
    public void categoryMatrixDirectTypes() {
        // assetTypes: clothing 5, bodypart 13, object 6, mesh 49,
        // gesture 21, animation 20, notecard 7, landmark 3,
        // texture 0 (+jpeg 19), sound 1, script 10, calling card 2.
        assertTrue(m(filter(InventoryFilterSelection.CAT_CLOTHING, 0, 0, 0), entry(5, 18)));
        assertFalse(m(filter(InventoryFilterSelection.CAT_CLOTHING, 0, 0, 0), entry(13, 18)));
        assertTrue(m(filter(InventoryFilterSelection.CAT_BODY_PARTS, 0, 0, 0), entry(13, 18)));
        assertFalse(m(filter(InventoryFilterSelection.CAT_BODY_PARTS, 0, 0, 0), entry(5, 18)));
        assertTrue(m(filter(InventoryFilterSelection.CAT_OBJECTS, 0, 0, 0), entry(6, 6)));
        assertTrue(m(filter(InventoryFilterSelection.CAT_OBJECTS, 0, 0, 0), entry(49, 22)));
        assertTrue(m(filter(InventoryFilterSelection.CAT_GESTURES, 0, 0, 0), entry(21, 20)));
        assertTrue(m(filter(InventoryFilterSelection.CAT_ANIMATIONS, 0, 0, 0), entry(20, 19)));
        assertTrue(m(filter(InventoryFilterSelection.CAT_NOTECARDS, 0, 0, 0), entry(7, 7)));
        assertTrue(m(filter(InventoryFilterSelection.CAT_LANDMARKS, 0, 0, 0), entry(3, 3)));
        assertTrue(m(filter(InventoryFilterSelection.CAT_TEXTURES, 0, 0, 0), entry(0, 0)));
        assertTrue(m(filter(InventoryFilterSelection.CAT_TEXTURES, 0, 0, 0), entry(19, 0)));
        assertTrue(m(filter(InventoryFilterSelection.CAT_SOUNDS, 0, 0, 0), entry(1, 1)));
        assertTrue(m(filter(InventoryFilterSelection.CAT_SCRIPTS, 0, 0, 0), entry(10, 10)));
        assertTrue(m(filter(InventoryFilterSelection.CAT_CALLING_CARDS, 0, 0, 0), entry(2, 2)));
        // All matches everything, including unknown types.
        assertTrue(m(new Filter(), entry(-1, -1)));
        assertFalse(new Filter().isActive());
        // A gesture is not clothing, an object is not a gesture.
        assertFalse(m(filter(InventoryFilterSelection.CAT_CLOTHING, 0, 0, 0), entry(21, 20)));
        assertFalse(m(filter(InventoryFilterSelection.CAT_GESTURES, 0, 0, 0), entry(6, 6)));
    }

    @Test
    public void categoryLinkAware() {
        // Link (24) classified by invType when target unresolved.
        assertTrue(m(filter(InventoryFilterSelection.CAT_OBJECTS, 0, 0, 0), entry(24, 6)));
        assertTrue(m(filter(InventoryFilterSelection.CAT_OBJECTS, 0, 0, 0), entry(24, 17)));
        assertTrue(m(filter(InventoryFilterSelection.CAT_GESTURES, 0, 0, 0), entry(24, 20)));
        assertTrue(m(filter(InventoryFilterSelection.CAT_NOTECARDS, 0, 0, 0), entry(24, 7)));
        assertFalse(m(filter(InventoryFilterSelection.CAT_CLOTHING, 0, 0, 0), entry(24, 6)));
        // Unresolved wearable link (invType 18) matches both clothing
        // and body parts rather than vanishing from both.
        assertTrue(m(filter(InventoryFilterSelection.CAT_CLOTHING, 0, 0, 0), entry(24, 18)));
        assertTrue(m(filter(InventoryFilterSelection.CAT_BODY_PARTS, 0, 0, 0), entry(24, 18)));
        // Resolved target decides exactly.
        SLInventoryEntry link = entry(24, 18);
        SLInventoryEntry skin = entry(13, 18);
        skin.flags = 1;
        assertTrue(InventoryFilterSelection.matches(
                filter(InventoryFilterSelection.CAT_BODY_PARTS, 0, 0, 0), link, skin, false, NOW));
        assertFalse(InventoryFilterSelection.matches(
                filter(InventoryFilterSelection.CAT_CLOTHING, 0, 0, 0), link, skin, false, NOW));
        SLInventoryEntry shirt = entry(5, 18);
        shirt.flags = 4;
        assertTrue(InventoryFilterSelection.matches(
                filter(InventoryFilterSelection.CAT_CLOTHING, 0, 0, 0), link, shirt, false, NOW));
        assertFalse(InventoryFilterSelection.matches(
                filter(InventoryFilterSelection.CAT_BODY_PARTS, 0, 0, 0), link, shirt, false, NOW));
    }

    @Test
    public void wornRecentLinksDimensions() {
        SLInventoryEntry shirt = entry(5, 18);
        Filter wornOnly = filter(0, InventoryFilterSelection.WORN_ONLY, 0, 0);
        Filter notWorn = filter(0, InventoryFilterSelection.WORN_NOT, 0, 0);
        assertTrue(InventoryFilterSelection.matches(wornOnly, shirt, null, true, NOW));
        assertFalse(InventoryFilterSelection.matches(wornOnly, shirt, null, false, NOW));
        assertTrue(InventoryFilterSelection.matches(notWorn, shirt, null, false, NOW));
        assertFalse(InventoryFilterSelection.matches(notWorn, shirt, null, true, NOW));

        // Recent windows by creationDate; 0/unknown never recent.
        SLInventoryEntry old = entry(5, 18);
        old.creationDate = (int) (NOW - 8 * 86400);
        assertFalse(m(filter(0, 0, InventoryFilterSelection.RECENT_DAY, 0), old));
        assertFalse(m(filter(0, 0, InventoryFilterSelection.RECENT_WEEK, 0), old));
        assertTrue(m(filter(0, 0, InventoryFilterSelection.RECENT_MONTH, 0), old));
        assertTrue(m(filter(0, 0, InventoryFilterSelection.RECENT_DAY, 0), shirt));
        SLInventoryEntry undated = entry(5, 18);
        undated.creationDate = 0;
        assertFalse(m(filter(0, 0, InventoryFilterSelection.RECENT_MONTH, 0), undated));
        assertTrue(m(new Filter(), undated));

        // Links tri-state.
        SLInventoryEntry link = entry(24, 6);
        assertTrue(m(filter(0, 0, 0, InventoryFilterSelection.LINKS_SHOW), link));
        assertFalse(m(filter(0, 0, 0, InventoryFilterSelection.LINKS_HIDE), link));
        assertTrue(m(filter(0, 0, 0, InventoryFilterSelection.LINKS_ONLY), link));
        assertFalse(m(filter(0, 0, 0, InventoryFilterSelection.LINKS_ONLY), shirt));
        assertTrue(m(filter(0, 0, 0, InventoryFilterSelection.LINKS_HIDE), shirt));

        // Dimensions AND together.
        Filter combo = filter(InventoryFilterSelection.CAT_CLOTHING,
                InventoryFilterSelection.WORN_ONLY,
                InventoryFilterSelection.RECENT_DAY,
                InventoryFilterSelection.LINKS_HIDE);
        assertTrue(combo.isActive());
        assertTrue(InventoryFilterSelection.matches(combo, shirt, null, true, NOW));
        assertFalse(InventoryFilterSelection.matches(combo, shirt, null, false, NOW));
        assertFalse(InventoryFilterSelection.matches(combo, old, null, true, NOW));
    }

    @Test
    public void folderVisibilityRules() {
        SLInventoryEntry plain = folder(false);
        SLInventoryEntry linkFolder = folder(true);
        // No filter: folders show. Folders category: only folders.
        assertTrue(m(new Filter(), plain));
        assertTrue(m(filter(InventoryFilterSelection.CAT_FOLDERS, 0, 0, 0), plain));
        assertTrue(m(filter(InventoryFilterSelection.CAT_FOLDERS, 0, 0, 0), linkFolder));
        assertFalse(m(filter(InventoryFilterSelection.CAT_FOLDERS, 0, 0, 0), entry(5, 18)));
        // Type / worn / recent filters hide folders (containers, not
        // matches) even when the folder itself is recent.
        assertFalse(m(filter(InventoryFilterSelection.CAT_CLOTHING, 0, 0, 0), plain));
        assertFalse(InventoryFilterSelection.matches(
                filter(0, InventoryFilterSelection.WORN_ONLY, 0, 0), plain, null, true, NOW));
        assertFalse(m(filter(0, 0, InventoryFilterSelection.RECENT_MONTH, 0), plain));
        // Hide-links keeps plain folders for navigation, hides
        // link-folders; links-only shows link-folders only.
        assertTrue(m(filter(0, 0, 0, InventoryFilterSelection.LINKS_HIDE), plain));
        assertFalse(m(filter(0, 0, 0, InventoryFilterSelection.LINKS_HIDE), linkFolder));
        assertTrue(m(filter(0, 0, 0, InventoryFilterSelection.LINKS_ONLY), linkFolder));
        assertFalse(m(filter(0, 0, 0, InventoryFilterSelection.LINKS_ONLY), plain));
    }

    @Test
    public void selectionToggleAndSelectAllVisible() {
        Selection sel = new Selection();
        SLInventoryEntry a = entry(5, 18);
        SLInventoryEntry b = entry(6, 6);
        SLInventoryEntry f = folder(false);
        assertFalse(sel.active);
        sel.enter(a);
        assertTrue(sel.active);
        assertEquals(1, sel.count());
        sel.toggle(b);
        assertEquals(2, sel.count());
        sel.toggle(a);
        assertEquals(1, sel.count());
        assertFalse(sel.contains(a.uuid));
        assertTrue(sel.contains(b.uuid));
        // Folders never enter the selection, by toggle or select-all.
        sel.toggle(f);
        assertEquals(1, sel.count());
        sel.selectAllVisible(Arrays.asList(a, f, b, folder(true)));
        assertEquals(2, sel.count());
        sel.clear();
        assertEquals(0, sel.count());
        assertTrue(sel.active);
        sel.exit();
        assertFalse(sel.active);
        assertEquals(0, sel.count());
    }

    @Test
    public void wearPlanCountsOnlyWearableAndObject() {
        SLInventoryEntry shirt = entry(5, 18);
        shirt.flags = 4;
        SLInventoryEntry skin = entry(13, 18);
        skin.flags = 1;
        SLInventoryEntry object = entry(6, 6);
        SLInventoryEntry objectLink = entry(24, 6);
        objectLink.assetUUID = object.uuid; // link to the same object
        SLInventoryEntry gesture = entry(21, 20);
        SLInventoryEntry notecard = entry(7, 7);
        SLInventoryEntry wearableLink = entry(24, 18);
        Map<UUID, SLInventoryEntry> targets = new HashMap<>();
        targets.put(wearableLink.uuid, skin);
        Function<SLInventoryEntry, SLInventoryEntry> resolver =
                e -> targets.get(e.uuid);

        WearPlan plan = InventoryFilterSelection.buildWearPlan(
                Arrays.asList(shirt, skin, object, objectLink, gesture,
                        notecard, wearableLink, folder(false)),
                resolver);
        // shirt + skin + object; objectLink dedupes against object,
        // wearableLink dedupes against skin; gesture/notecard/folder
        // skipped and reported.
        assertEquals(3, plan.entries.size());
        assertEquals(1, plan.bodyParts);
        assertEquals(3, plan.skipped);
        assertEquals(2, plan.duplicates);
        assertTrue(plan.entries.contains(shirt));
        assertTrue(plan.entries.contains(skin));
        assertTrue(plan.entries.contains(object));

        // Nothing wearable -> empty plan (dispatch must be refused,
        // Wear must never strip the outfit on an empty list).
        WearPlan empty = InventoryFilterSelection.buildWearPlan(
                Arrays.asList(gesture, notecard), resolver);
        assertEquals(0, empty.entries.size());
        assertEquals(2, empty.skipped);

        // Unresolved wearable link is wearable and counts as a
        // possible body part for the warning.
        WearPlan unresolved = InventoryFilterSelection.buildWearPlan(
                Arrays.asList(entry(24, 18)), e -> null);
        assertEquals(1, unresolved.entries.size());
        assertEquals(1, unresolved.bodyParts);
    }

    static String read(String rel) throws Exception {
        return new String(Files.readAllBytes(Paths.get("../" + rel)));
    }

    @Test
    public void wiringFences() throws Exception {
        String base = "app/src/main/java/com/lumiyaviewer/lumiya/ui/inventory/";
        String fragment = read(base + "InventoryFragment.java");
        String adapter = read(base + "InventoryFolderAdapter.java");
        // One ChangeOutfit dispatch, outfit folder null (selection,
        // not a folder outfit); no loop of single wear/attach.
        assertEquals(1, fragment.split("ChangeOutfit\\(", -1).length - 1);
        assertTrue(fragment.contains("ChangeOutfit(plan.entries, replaceAll, null)"));
        assertFalse(fragment.contains("WearItem("));
        assertFalse(fragment.contains("AttachInventoryItem("));
        // Empty wear list refused before dispatch.
        assertTrue(fragment.contains("plan.entries.isEmpty()"));
        // Long-press entry + tap toggle; disabled in select/transfer
        // (isForSelectItem), save mode, and the master pane.
        assertTrue(fragment.contains("setOnItemLongClickListener"));
        assertTrue(fragment.contains("inventoryToolsEnabled()"));
        assertTrue(fragment.contains("isForSelectItem()"));
        assertTrue(fragment.contains("forSaveInfo"));
        // Rotation state + clear-on-navigate.
        assertTrue(fragment.contains("onSaveInstanceState"));
        assertTrue(fragment.contains("clearFilterAndSelection()"));
        // Adapter selection rendering must not fight the outfits
        // worn-checkbox: selection branch is gated on !wornCheckboxes.
        assertTrue(adapter.contains("setSelection("));
        assertTrue(adapter.contains("!this.wornCheckboxes"));
        // Outfits screen untouched by this build's selection.
        String outfits = read("app/src/main/java/com/lumiyaviewer/lumiya/"
                + "ui/outfits/OutfitsFragment.java");
        assertFalse(outfits.contains("InventoryFilterSelection"));
        // No diag.
        assertFalse(fragment.contains("DiagLog"));
        assertFalse(read(base + "InventoryFilterSelection.java").contains("DiagLog"));
    }
}
