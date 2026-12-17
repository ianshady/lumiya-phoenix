import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import android.database.MatrixCursor;
import android.os.Bundle;
import android.view.ContextThemeWrapper;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import com.lumiyaviewer.lumiya.orm.InventoryEntryList;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.slproto.inventory.SLInventoryEntry;
import com.lumiyaviewer.lumiya.ui.inventory.InventoryFilterSelection;
import com.lumiyaviewer.lumiya.ui.inventory.InventoryFolderAdapter;
import com.lumiyaviewer.lumiya.ui.inventory.InventoryFragment;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

/** BUILD 9.56: inventory search preservation. Nessa: moving
 * up from a folder reset the search; it must survive folder
 * drill/Up (and keep its scroll) until explicitly cleared.
 * Search-only folder taps used to fall through to
 * navigateToFolder, which cleared search and collapsed the
 * SearchView; search+filter already drilled the pruned tree.
 * Red-first against clean 9.55. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class Build956SeamsTest {

    static String read(String rel) throws Exception {
        return new String(Files.readAllBytes(Paths.get(
            "../app/src/main/java/com/lumiyaviewer/lumiya/"
                + rel)));
    }

    static void setField(Object o, String name, Object v)
            throws Exception {
        Field f = o.getClass().getDeclaredField(name);
        f.setAccessible(true);
        f.set(o, v);
    }

    static Object getField(Object o, String name)
            throws Exception {
        Field f = o.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(o);
    }

    static Object call(Object o, String name) throws Exception {
        Method m = o.getClass().getDeclaredMethod(name);
        m.setAccessible(true);
        return m.invoke(o);
    }

    @Test
    public void scrollKeySeparatesSearchDrillLevels() {
        UUID folder = UUID.randomUUID();
        UUID sub = UUID.randomUUID();
        UUID deeper = UUID.randomUUID();
        String flat = InventoryFragment.inventoryScrollKey(
            folder.toString(), "dress", false, "All items", null);
        String drilled = InventoryFragment.inventoryScrollKey(
            folder.toString(), "dress", false, "All items",
            Arrays.asList(sub));
        String deeperKey = InventoryFragment.inventoryScrollKey(
            folder.toString(), "dress", false, "All items",
            Arrays.asList(sub, deeper));
        assertNotEquals("flat search vs drilled level",
            flat, drilled);
        assertNotEquals("drilled levels separate",
            drilled, deeperKey);
        assertEquals(drilled, InventoryFragment
            .inventoryScrollKey(folder.toString(), "dress",
                false, "All items", Arrays.asList(sub)));
    }

    static final String[] COLUMNS = {
        "_id", "parent_id", "uuid_high", "uuid_low",
        "parentUUID_high", "parentUUID_low", "name", "isFolder",
        "typeDefault", "version", "sessionID_high",
        "sessionID_low", "fetchFailed", "description", "flags",
        "invType", "assetType", "creationDate", "_blobField"};

    static long nextId = 1;

    static void addRow(MatrixCursor cursor, UUID uuid,
            UUID parent, String name, boolean folder) {
        cursor.addRow(new Object[] {
            nextId++, 0L,
            uuid.getMostSignificantBits(),
            uuid.getLeastSignificantBits(),
            parent.getMostSignificantBits(),
            parent.getLeastSignificantBits(),
            name, folder ? 1 : 0, -1, 1, 0L, 0L, 0, "", 0,
            folder ? 8 : 6, folder ? 8 : 6, 1700000000,
            new byte[125]});
    }

    static void layout(LinearLayout root) {
        root.measure(
            View.MeasureSpec.makeMeasureSpec(1080,
                View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(1920,
                View.MeasureSpec.EXACTLY));
        root.layout(0, 0, 1080, 1920);
    }

    static void click(InventoryFragment fragment, ListView list,
            int position) throws Exception {
        Method m = InventoryFragment.class.getDeclaredMethod(
            "onItemClicked", android.widget.AdapterView.class,
            View.class, int.class, long.class);
        m.setAccessible(true);
        try {
            m.invoke(fragment, list, null, position, 0L);
        } catch (InvocationTargetException e) {
            // Old code throws here (unattached fragment) only
            // after destroying the search state; the state
            // assertions below are the verdict either way.
            if (e.getCause() instanceof AssertionError) {
                throw (AssertionError) e.getCause();
            }
        }
    }

    static List<String> adapterNames(
            InventoryFolderAdapter adapter) {
        List<String> names = new ArrayList<>();
        for (int i = 0; i < adapter.getCount(); i++) {
            SLInventoryEntry e = adapter.getItem(i);
            names.add(e != null ? e.name : null);
        }
        return names;
    }

    /** Real hierarchy: flat search results, deep scroll,
     * folder drill, Up, scroll + search preserved; deeper
     * drill content; explicit clear is the only reset. */
    @Test
    public void searchDrillUpPreservesSearchAndScroll()
            throws Exception {
        UUID zero = new UUID(0, 0);
        UUID rootId = UUID.randomUUID();
        UUID clothing = UUID.randomUUID();
        UUID dresses = UUID.randomUUID();
        UUID evening = UUID.randomUUID();
        List<UUID> fillerFolders = new ArrayList<>();
        for (int i = 0; i < 80; i++) {
            fillerFolders.add(UUID.randomUUID());
        }

        // All-inventory scope for the pruned drilled levels.
        MatrixCursor global = new MatrixCursor(COLUMNS);
        addRow(global, rootId, zero, "My Inventory", true);
        addRow(global, clothing, rootId, "Clothing", true);
        addRow(global, dresses, clothing, "Dresses", true);
        addRow(global, evening, dresses, "Evening Dresses", true);
        addRow(global, UUID.randomUUID(), dresses,
            "Red Dress", false);
        addRow(global, UUID.randomUUID(), evening,
            "Blue Dress", false);
        addRow(global, UUID.randomUUID(), dresses,
            "Other Thing", false);
        for (int i = 0; i < fillerFolders.size(); i++) {
            addRow(global, fillerFolders.get(i), rootId,
                "Dress Folder " + i, true);
        }

        // Flat search results (name contains "dress").
        MatrixCursor flat = new MatrixCursor(COLUMNS);
        addRow(flat, dresses, clothing, "Dresses", true);
        addRow(flat, evening, dresses, "Evening Dresses", true);
        for (int i = 0; i < fillerFolders.size(); i++) {
            addRow(flat, fillerFolders.get(i), rootId,
                "Dress Folder " + i, true);
        }
        addRow(flat, UUID.randomUUID(), dresses,
            "Red Dress", false);
        addRow(flat, UUID.randomUUID(), evening,
            "Blue Dress", false);

        InventoryFragment fragment = new InventoryFragment();
        Bundle args = new Bundle();
        args.putString("folderID", rootId.toString());
        args.putBoolean("isMasterFragment", false);
        args.putBoolean("isSearching", true);
        args.putString("searchString", "dress");
        fragment.setArguments(args);

        android.content.Context ctx = new ContextThemeWrapper(
            RuntimeEnvironment.getApplication(),
            R.style.Theme_Lumiya_Grey);
        LinearLayout root = new LinearLayout(ctx);
        ListView list = new ListView(ctx);
        root.addView(list, new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.MATCH_PARENT));
        InventoryFolderAdapter adapter =
            new InventoryFolderAdapter(
                LayoutInflater.from(ctx), false);
        setField(fragment, "adapter", adapter);
        setField(fragment, "itemListView", list);
        setField(fragment, "filterBar", new LinearLayout(ctx));
        TextView summary = new TextView(ctx);
        setField(fragment, "filterSummary", summary);
        Button up = new Button(ctx);
        setField(fragment, "filterUpButton", up);
        setField(fragment, "filterClearButton", new Button(ctx));
        setField(fragment, "selectionBar", new LinearLayout(ctx));
        setField(fragment, "selectionSummary", new TextView(ctx));
        setField(fragment, "wearSelectedButton", new Button(ctx));
        setField(fragment, "addSelectedButton", new Button(ctx));
        setField(fragment, "detachSelectedButton", new Button(ctx));
        InventoryEntryList flatList =
            new InventoryEntryList(null, null, flat);
        setField(fragment, "lastEntryList", flatList);
        adapter.setData(flatList);
        setField(fragment, "lastGlobalEntryList",
            new InventoryEntryList(null, null, global));
        list.setAdapter(adapter);
        call(fragment, "applyFilterAndSelection");
        layout(root);
        assertTrue("flat search list populated",
            adapter.getCount() >= 80);

        // Scroll deep into the flat results, tap that folder.
        list.setSelectionFromTop(40, 0);
        layout(root);
        int before = list.getFirstVisiblePosition();
        assertTrue("scrolled deep, was " + before, before >= 35);
        click(fragment, list, before);
        layout(root);
        assertTrue("search survives folder drill",
            args.getBoolean("isSearching"));
        assertEquals("dress", args.getString("searchString"));
        List<?> stack = (List<?>) getField(fragment,
            "filteredFolderStack");
        assertEquals("drilled one level", 1, stack.size());
        assertEquals("Up visible while drilled in search",
            View.VISIBLE, up.getVisibility());
        assertTrue("summary shows search + path: "
                + summary.getText(),
            summary.getText().toString().contains("dress"));

        // Up: back to flat results, same scroll, search intact.
        Object popped = call(fragment, "navigateUpPrunedFolder");
        assertEquals(Boolean.TRUE, popped);
        layout(root);
        assertEquals(0, stack.size());
        assertTrue(args.getBoolean("isSearching"));
        assertEquals("dress", args.getString("searchString"));
        int after = list.getFirstVisiblePosition();
        assertTrue("scroll restored near " + before
                + ", was " + after,
            Math.abs(after - before) <= 1);
        assertTrue("flat results again",
            adapterNames(adapter).contains("Dress Folder 39"));

        // Up at search root must not reset the search.
        Object poppedRoot = call(fragment,
            "navigateUpPrunedFolder");
        assertEquals(Boolean.FALSE, poppedRoot);
        assertTrue(args.getBoolean("isSearching"));
        assertEquals("dress", args.getString("searchString"));

        // Drill into Dresses: matching contents only.
        list.setSelectionFromTop(0, 0);
        layout(root);
        click(fragment, list, 0);
        layout(root);
        List<String> names = adapterNames(adapter);
        assertTrue("subfolder shown: " + names,
            names.contains("Evening Dresses"));
        assertTrue("matching item shown: " + names,
            names.contains("Red Dress"));
        assertFalse("non-matching item hidden: " + names,
            names.contains("Other Thing"));
        assertTrue(args.getBoolean("isSearching"));

        // Re-dispatching the same query (rotation/background
        // echo) must not wipe the drilled stack.
        fragment.setSearchString("dress");
        assertEquals("same query keeps stack", 1, stack.size());
        assertTrue(args.getBoolean("isSearching"));

        // Deeper, then Up twice: search still intact.
        int eveningAt = names.indexOf("Evening Dresses");
        click(fragment, list, eveningAt);
        layout(root);
        assertEquals(2, stack.size());
        assertTrue(adapterNames(adapter).contains("Blue Dress"));
        assertEquals(Boolean.TRUE,
            call(fragment, "navigateUpPrunedFolder"));
        assertEquals(Boolean.TRUE,
            call(fragment, "navigateUpPrunedFolder"));
        layout(root);
        assertEquals(0, stack.size());
        assertTrue(args.getBoolean("isSearching"));
        assertEquals("dress", args.getString("searchString"));

        // Changing the query resets to the new search root.
        click(fragment, list, 0);
        assertEquals(1, stack.size());
        fragment.setSearchString("shoe");
        assertEquals(0, stack.size());
        assertEquals("shoe", args.getString("searchString"));

        // Explicit clear is the reset.
        fragment.setSearchString("dress");
        click(fragment, list, 0);
        fragment.setSearchString(null);
        assertEquals(0, stack.size());
        assertFalse(args.getBoolean("isSearching"));
        assertEquals(null, args.getString("searchString"));
    }

    /** Search+filter: Up pops the pruned stack and the
     * toolbar Up never falls through to a search reset. */
    @Test
    public void searchFilterUpAndActivityEchoes()
            throws Exception {
        String frag = read("ui/inventory/InventoryFragment.java");
        String act = read("ui/inventory/InventoryActivity.java");
        // Folder drill accepts search scope, not filter only.
        assertTrue(frag.contains("prunedNavActive()"));
        assertTrue(frag.contains("isSearchingScope()"));
        // Toolbar Up handled through the stack helper before
        // any navigateToFolder fall-through.
        int menu = frag.indexOf("inventory_go_up_item");
        assertTrue(menu > 0);
        String tail = frag.substring(menu);
        assertTrue(tail.contains("navigateUpPrunedFolder()"));
        // Global scope subscribed during search so the first
        // drill is not empty.
        // 9.58 R8: picker search drill also subscribes
        // the global scope (tools gate widened)
        assertTrue(frag.contains(
            "boolean want = (tools && (this.invFilter.isActive()\n                || isSearchingScope()))"));
        // Activity stop must not dispatch a search clear;
        // explicit collapse clears the retained query.
        assertTrue(act.contains("if (!this.activityStarted)"));
        assertTrue(act.contains("this.nameFilter = null;"));
    }

    @Test
    public void filterClearKeepsSearchState() throws Exception {
        InventoryFragment fragment = new InventoryFragment();
        Bundle args = new Bundle();
        args.putString("folderID", UUID.randomUUID().toString());
        args.putBoolean("isMasterFragment", false);
        args.putBoolean("isSearching", true);
        args.putString("searchString", "dress");
        fragment.setArguments(args);
        InventoryFilterSelection.Filter filter =
            (InventoryFilterSelection.Filter) getField(fragment,
                "invFilter");
        filter.category = InventoryFilterSelection.CAT_CLOTHING;
        assertTrue(filter.isActive());
        // The fragment-level contract: clearing the filter
        // object never touches the search arguments.
        filter.clear();
        assertFalse(filter.isActive());
        assertTrue(args.getBoolean("isSearching"));
        assertEquals("dress", args.getString("searchString"));
        String frag = read("ui/inventory/InventoryFragment.java");
        int clear = frag.indexOf("filterClearButton");
        assertTrue(clear > 0);
        String around = frag.substring(clear,
            Math.min(frag.length(), clear + 900));
        assertFalse("filter clear must not clear search",
            around.contains("clearSearchMode")
                || around.contains("setSearchString(null)"));
    }
}
