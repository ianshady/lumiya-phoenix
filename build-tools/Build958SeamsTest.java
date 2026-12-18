import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.os.Bundle;
import android.view.ContextThemeWrapper;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.lumiyaviewer.lumiya.dao.SearchGridResult;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.slproto.inventory.SLInventoryEntry;
import com.lumiyaviewer.lumiya.slproto.modules.search.SLSearch;
import com.lumiyaviewer.lumiya.slproto.modules.search.SearchGridQuery;
import com.lumiyaviewer.lumiya.ui.inventory.InventoryFilterSelection;
import com.lumiyaviewer.lumiya.ui.inventory.InventoryFragment;
import com.lumiyaviewer.lumiya.ui.search.EventInfoFragment;
import com.lumiyaviewer.lumiya.ui.search.SearchCategoryState;
import com.lumiyaviewer.lumiya.ui.search.SearchGridAdapter;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

/** BUILD 9.58: inventory reset fixes (R1-R11 desks) +
 * search overhaul (chips People/Places/Groups/Events,
 * auto re-search, per-category state, cards/badges,
 * Message quick action, load-more 100, server order +
 * exact pin, maturity opt-in, event detail teleport/
 * remind). Red-first against clean 9.57. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class Build958SeamsTest {

    static String read(String rel) throws Exception {
        return new String(Files.readAllBytes(Paths.get(
            "../app/src/main/java/com/lumiyaviewer/lumiya/"
                + rel)));
    }

    static String readRes(String rel) throws Exception {
        return new String(Files.readAllBytes(Paths.get(
            "../app/src/main/res/" + rel)));
    }

    static Object getField(Object o, String name) throws Exception {
        Field f = o.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(o);
    }

    static void setField(Object o, String name, Object v)
            throws Exception {
        Field f = o.getClass().getDeclaredField(name);
        f.setAccessible(true);
        f.set(o, v);
    }

    static Object call(Object o, String name, Class<?>[] types,
            Object... args) throws Exception {
        Method m = o.getClass().getDeclaredMethod(name, types);
        m.setAccessible(true);
        return m.invoke(o, args);
    }

    static SLInventoryEntry entry(UUID uuid, String name,
            boolean folder) {
        SLInventoryEntry e = new SLInventoryEntry();
        e.uuid = uuid;
        e.name = name;
        e.isFolder = folder;
        e.assetType = folder ? 8 : 6;
        e.invType = folder ? 8 : 6;
        return e;
    }

    // ---------- Inventory R1: back layering ----------

    @Test
    public void backLayerDecisionOrder() {
        // normal, selection, drill, searching, filter, parent
        assertEquals(InventoryFragment.BACK_SELECTION,
            InventoryFragment.backLayerDecision(
                true, true, 2, true, true, true));
        assertEquals(InventoryFragment.BACK_DRILL,
            InventoryFragment.backLayerDecision(
                true, false, 2, true, true, true));
        assertEquals(InventoryFragment.BACK_SEARCH,
            InventoryFragment.backLayerDecision(
                true, false, 0, true, true, true));
        assertEquals(InventoryFragment.BACK_FILTER,
            InventoryFragment.backLayerDecision(
                true, false, 0, false, true, true));
        assertEquals(InventoryFragment.BACK_FOLDER_UP,
            InventoryFragment.backLayerDecision(
                true, false, 0, false, false, true));
        assertEquals(InventoryFragment.BACK_EXIT,
            InventoryFragment.backLayerDecision(
                true, false, 0, false, false, false));
        // picker/save modes never layer: back exits as before
        assertEquals(InventoryFragment.BACK_EXIT,
            InventoryFragment.backLayerDecision(
                false, true, 2, true, true, true));
    }

    @Test
    public void backPopsLayersInRealFragmentState()
            throws Exception {
        InventoryFragment fragment = new InventoryFragment();
        Bundle args = new Bundle();
        UUID folder = UUID.randomUUID();
        args.putString("folderID", folder.toString());
        args.putBoolean("isMasterFragment", true);
        args.putBoolean("isSearching", true);
        args.putString("searchString", "dress");
        fragment.setArguments(args);
        InventoryFilterSelection.Filter filter =
            (InventoryFilterSelection.Filter)
                getField(fragment, "invFilter");
        filter.category = InventoryFilterSelection.CAT_CLOTHING;
        InventoryFilterSelection.Selection selection =
            (InventoryFilterSelection.Selection)
                getField(fragment, "invSelection");
        selection.enter(entry(UUID.randomUUID(), "gown", false));
        @SuppressWarnings("unchecked")
        List<UUID> stack = (List<UUID>)
            getField(fragment, "filteredFolderStack");
        @SuppressWarnings("unchecked")
        List<String> names = (List<String>)
            getField(fragment, "filteredFolderNames");
        stack.add(UUID.randomUUID());
        names.add("Outfits");

        // 1: selection exits, everything else kept
        assertTrue(fragment.onBackButtonPressed());
        assertFalse(selection.active);
        assertEquals(1, stack.size());
        assertEquals("dress", args.getString("searchString"));
        assertTrue(filter.isActive());
        // 2: drill pops, search+filter kept
        assertTrue(fragment.onBackButtonPressed());
        assertEquals(0, stack.size());
        assertEquals("dress", args.getString("searchString"));
        assertTrue(filter.isActive());
        // 3: search clears, filter kept (Firestorm parity)
        assertTrue(fragment.onBackButtonPressed());
        assertFalse(args.getBoolean("isSearching"));
        assertTrue(filter.isActive());
        // 4: filter clears
        assertTrue(fragment.onBackButtonPressed());
        assertFalse(filter.isActive());
        // 5: nothing left (no parent known) -> exit
        assertFalse(fragment.onBackButtonPressed());
    }

    @Test
    public void retainedBrowsingStateRoundTrip()
            throws Exception {
        InventoryFragment.clearRetainedBrowsingState();
        UUID agent = UUID.randomUUID();
        InventoryFragment fragment = new InventoryFragment();
        Bundle args = new Bundle();
        UUID folder = UUID.randomUUID();
        args.putString("folderID", folder.toString());
        args.putBoolean("isMasterFragment", true);
        args.putBoolean("isSearching", true);
        args.putString("searchString", "boots");
        fragment.setArguments(args);
        InventoryFilterSelection.Filter filter =
            (InventoryFilterSelection.Filter)
                getField(fragment, "invFilter");
        filter.worn = InventoryFilterSelection.WORN_ONLY;
        InventoryFilterSelection.Selection selection =
            (InventoryFilterSelection.Selection)
                getField(fragment, "invSelection");
        UUID picked = UUID.randomUUID();
        selection.enter(entry(picked, "boot", false));
        @SuppressWarnings("unchecked")
        List<UUID> stack = (List<UUID>)
            getField(fragment, "filteredFolderStack");
        @SuppressWarnings("unchecked")
        List<String> names = (List<String>)
            getField(fragment, "filteredFolderNames");
        UUID drilled = UUID.randomUUID();
        stack.add(drilled);
        names.add("Shoes");
        call(fragment, "writeRetainedBrowsingState",
            new Class<?>[] {UUID.class}, agent);
        assertEquals("boots",
            InventoryFragment.retainedSearchText(agent));
        assertNull(InventoryFragment.retainedSearchText(
            UUID.randomUUID()));

        // fresh fragment (drawer re-entry) seeds from retained
        InventoryFragment fresh = new InventoryFragment();
        Bundle freshArgs = new Bundle();
        freshArgs.putBoolean("isMasterFragment", true);
        fresh.setArguments(freshArgs);
        Boolean seeded = (Boolean) call(fresh,
            "seedRetainedBrowsingState",
            new Class<?>[] {UUID.class, boolean.class},
            agent, true);
        assertTrue(seeded);
        assertEquals(folder.toString(),
            freshArgs.getString("folderID"));
        assertEquals("boots",
            freshArgs.getString("searchString"));
        InventoryFilterSelection.Filter freshFilter =
            (InventoryFilterSelection.Filter)
                getField(fresh, "invFilter");
        assertEquals(InventoryFilterSelection.WORN_ONLY,
            freshFilter.worn);
        @SuppressWarnings("unchecked")
        List<UUID> freshStack = (List<UUID>)
            getField(fresh, "filteredFolderStack");
        assertEquals(Arrays.asList(drilled), freshStack);
        @SuppressWarnings("unchecked")
        Set<UUID> restored = (Set<UUID>)
            getField(fresh, "restoredSelectionUuids");
        assertNotNull(restored);
        assertTrue(restored.contains(picked));
        InventoryFragment.clearRetainedBrowsingState();
        assertNull(InventoryFragment.retainedSearchText(agent));
    }

    // ---------- Inventory R3/R5/R11 selection ----------

    @Test
    public void selectionRebindReportsAdoptionAndPrunes() {
        InventoryFilterSelection.Selection selection =
            new InventoryFilterSelection.Selection();
        selection.active = true;
        UUID a = UUID.randomUUID();
        UUID b = UUID.randomUUID();
        UUID gone = UUID.randomUUID();
        Set<UUID> restored = new HashSet<>(Arrays.asList(a, b));
        // first (folder) list contains neither: nothing
        // adopted, restored set must survive (R3)
        int adopted = selection.rebind(
            Arrays.asList(entry(UUID.randomUUID(), "x", false)),
            restored);
        assertEquals(0, adopted);
        assertEquals(0, selection.count());
        adopted = selection.rebind(
            Arrays.asList(entry(a, "a", false)), restored);
        assertEquals(1, adopted);
        assertFalse(InventoryFragment
            .restoredSelectionComplete(restored, selection,
                false));
        adopted = selection.rebind(
            Arrays.asList(entry(b, "b", false)), restored);
        assertEquals(1, adopted);
        assertTrue(InventoryFragment
            .restoredSelectionComplete(restored, selection,
                false));
        // global-scope delivery completes even if some
        // restored items are confirmed gone (R3/R11)
        assertTrue(InventoryFragment
            .restoredSelectionComplete(
                new HashSet<>(Arrays.asList(gone)), selection,
                true));
        // prune: selected item absent from global list goes
        selection.enter(entry(gone, "gone", false));
        assertEquals(3, selection.count());
        int pruned = selection.pruneToGlobal(Arrays.asList(
            entry(a, "a", false), entry(b, "b", false)));
        assertEquals(1, pruned);
        assertEquals(2, selection.count());
        assertFalse(selection.contains(gone));
    }

    @Test
    public void searchAndFilterChangesKeepSelection()
            throws Exception {
        InventoryFragment fragment = new InventoryFragment();
        Bundle args = new Bundle();
        args.putBoolean("isMasterFragment", true);
        args.putBoolean("isSearching", true);
        args.putString("searchString", "dress");
        fragment.setArguments(args);
        InventoryFilterSelection.Selection selection =
            (InventoryFilterSelection.Selection)
                getField(fragment, "invSelection");
        UUID picked = UUID.randomUUID();
        selection.enter(entry(picked, "gown", false));
        // refining the search by one character (R5)
        fragment.setSearchString("dresses");
        assertTrue("selection survives search edit",
            selection.active && selection.contains(picked));
        // clearing the search (R5)
        fragment.setSearchString(null);
        assertTrue("selection survives search clear",
            selection.active && selection.contains(picked));
        // source pins: no selection exit on predicate paths
        String src = read("ui/inventory/InventoryFragment.java");
        int setSearch = src.indexOf("void setSearchString");
        assertTrue(setSearch > 0);
        assertFalse(src.substring(setSearch)
            .contains("invSelection.exit()"));
    }

    @Test
    public void inventoryHierarchyKeepsBlankSpacerFence()
            throws Exception {
        Context ctx = new ContextThemeWrapper(
            RuntimeEnvironment.getApplication(),
            R.style.Theme_Lumiya_Grey);
        LayoutInflater inflater = LayoutInflater.from(ctx);
        View root = inflater.inflate(
            R.layout.inventory_folder, null, false);
        assertTrue(root instanceof LinearLayout);
        ListView list = root.findViewById(R.id.item_list);
        assertNotNull(list);
        // 9.43 fence in source: spacer height exact 0
        String src = read("ui/inventory/InventoryFragment.java");
        assertTrue(src.contains(
            "new LinearLayout.LayoutParams(0, 0, 1.0f)"));
        // back handler + retained + queue wiring present
        assertTrue(src.contains("implements ReloadableFragment,"
            + " BackButtonHandler")
            || src.contains("BackButtonHandler"));
        String da = read("ui/common/DetailsActivity.java");
        assertTrue("selector back check",
            da.contains("R.id.selector"));
        assertTrue("queued details arguments (R4)",
            da.contains("pendingDetailsArguments"));
        String md = read("ui/common/MasterDetailsActivity.java");
        assertTrue("plain reorder keeps detail (R7)",
            md.contains("plainReorder"));
        assertTrue("setIntent on new intent (R7)",
            md.contains("setIntent(intent)"));
    }

    // ---------- Search query / flags / order ----------

    @Test
    public void searchQueryCarriesPagingAndFilters() {
        UUID id = UUID.randomUUID();
        SearchGridQuery q = SearchGridQuery.create(id, "club",
            SearchGridQuery.SearchType.Places, 200,
            SearchGridQuery.MATURITY_MODERATE, false);
        assertEquals(200, q.getQueryStart());
        assertEquals(SearchGridQuery.MATURITY_MODERATE,
            q.getMaturity());
        assertFalse(q.getOnlineOnly());
        SearchGridQuery legacy = SearchGridQuery.create(id,
            "club", SearchGridQuery.SearchType.People);
        assertEquals(0, legacy.getQueryStart());
        // default maturity is the widest (never narrow by
        // default in an overhaul build)
        assertEquals(SearchGridQuery.MATURITY_ADULT,
            legacy.getMaturity());
        // Events is a real fourth type, appended so stored
        // ordinals for People/Groups/Places do not move
        assertEquals(0, SearchGridQuery.SearchType.People
            .ordinal());
        assertEquals(1, SearchGridQuery.SearchType.Groups
            .ordinal());
        assertEquals(2, SearchGridQuery.SearchType.Places
            .ordinal());
        assertEquals(3, SearchGridQuery.SearchType.Events
            .ordinal());
    }

    @Test
    public void queryFlagsPerCategoryAndMaturity() {
        int incAll = 0x7000000;
        // People: legacy flags at widest maturity, +online
        assertEquals(incAll | 1, SLSearch.queryFlagsFor(
            SearchGridQuery.SearchType.People,
            SearchGridQuery.MATURITY_ADULT, false));
        assertEquals(incAll | 1 | 2, SLSearch.queryFlagsFor(
            SearchGridQuery.SearchType.People,
            SearchGridQuery.MATURITY_ADULT, true));
        // Groups narrowed to General drops M/A inclusion
        assertEquals(0x1000000 | 16, SLSearch.queryFlagsFor(
            SearchGridQuery.SearchType.Groups,
            SearchGridQuery.MATURITY_GENERAL, false));
        assertEquals(0x3000000 | 16, SLSearch.queryFlagsFor(
            SearchGridQuery.SearchType.Groups,
            SearchGridQuery.MATURITY_MODERATE, false));
        // Places: dwell sort (Firestorm parity)
        assertEquals(incAll | 4 | 1024, SLSearch.queryFlagsFor(
            SearchGridQuery.SearchType.Places,
            SearchGridQuery.MATURITY_ADULT, false));
        // Events: date-events scope
        assertEquals(incAll | 32, SLSearch.queryFlagsFor(
            SearchGridQuery.SearchType.Events,
            SearchGridQuery.MATURITY_ADULT, false));
        assertEquals("u|0|live music",
            SLSearch.eventsQueryText("live music"));
        assertEquals(100, SLSearch.PAGE_SIZE);
        assertTrue(SLSearch.hasMoreResults(101));
        assertFalse(SLSearch.hasMoreResults(100));
        assertFalse(SLSearch.hasMoreResults(3));
    }

    static SearchGridResult result(String name, int type) {
        SearchGridResult r = new SearchGridResult(null,
            UUID.randomUUID(), type, UUID.randomUUID(), name,
            0, 0);
        return r;
    }

    @Test
    public void serverOrderKeptExactMatchPinned() {
        SearchGridResult a = result("Club Zero", 2);
        SearchGridResult b = result("club", 2);
        SearchGridResult c = result("A Club", 2);
        List<SearchGridResult> ordered = SLSearch.orderResults(
            Arrays.asList(a, b, c), "Club");
        assertEquals(Arrays.asList(b, a, c), ordered);
        // no exact match: server order untouched
        List<SearchGridResult> plain = SLSearch.orderResults(
            Arrays.asList(a, c), "zzz");
        assertEquals(Arrays.asList(a, c), plain);
    }

    @Test
    public void perCategoryStateAndPagination() {
        SearchCategoryState state = new SearchCategoryState();
        assertFalse(state.hasResults());
        state.beginQuery("club");
        List<SearchGridResult> page1 = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            page1.add(result("Place " + i, 2));
        }
        // 101st row is the more-available sentinel, trimmed
        List<SearchGridResult> reply =
            new ArrayList<>(page1);
        reply.add(result("Sentinel", 2));
        state.acceptPage(reply, 101);
        assertEquals(100, state.results().size());
        assertTrue(state.hasMore());
        assertEquals(100, state.nextStart());
        // second page appends without duplicates/reorder
        List<SearchGridResult> page2 = Arrays.asList(
            page1.get(0), result("Place 100", 2));
        state.acceptPage(page2, 2);
        assertEquals(101, state.results().size());
        assertEquals("Place 100",
            state.results().get(100).getItemName());
        assertFalse(state.hasMore());
        assertEquals(200, state.nextStart());
        // flipping category and back: state retained;
        // a new query resets paging only for that category
        SearchCategoryState other = new SearchCategoryState();
        other.beginQuery("club");
        other.acceptPage(
            Arrays.asList(result("Person", 0)), 1);
        assertEquals(101, state.results().size());
        state.beginQuery("bar");
        assertEquals(0, state.results().size());
        assertEquals(0, state.nextStart());
        assertEquals("bar", state.query());
        assertEquals(1, other.results().size());
    }

    // ---------- Search hierarchy / cards ----------

    @Test
    public void searchHeaderHierarchy() throws Exception {
        Context ctx = new ContextThemeWrapper(
            RuntimeEnvironment.getApplication(),
            R.style.Theme_Lumiya_Grey);
        View root = LayoutInflater.from(ctx).inflate(
            R.layout.search_fragment, null, false);
        RadioGroup chips = root.findViewById(
            R.id.radiogroup_search_type);
        assertNotNull(chips);
        assertEquals(6, chips.getChildCount());
        RadioButton events = root.findViewById(R.id.radio_events);
        assertNotNull(events);
        assertEquals("Events", events.getText().toString());
        EditText box = root.findViewById(R.id.search_string);
        assertNotNull(box);
        assertNotNull(root.findViewById(R.id.search_clear_button));
        assertNotNull(root.findViewById(R.id.search_result_count));
        assertNotNull(root.findViewById(R.id.search_maturity_row));
        assertNotNull(root.findViewById(
            R.id.search_online_only));
        RecyclerView list = root.findViewById(
            R.id.search_results_list);
        assertNotNull(list);
        String layout = readRes("layout/search_fragment.xml");
        assertTrue("chip row scrolls horizontally",
            layout.contains("HorizontalScrollView"));
        assertTrue("themed header card kept",
            layout.contains("?CardViewDetailsBackground"));
    }

    @Test
    public void searchCardBindingBadgesAndActions()
            throws Exception {
        Context ctx = new ContextThemeWrapper(
            RuntimeEnvironment.getApplication(),
            R.style.Theme_Lumiya_Grey);
        final List<String> clicks = new ArrayList<>();
        SearchGridAdapter adapter = new SearchGridAdapter(
            ctx, UUID.randomUUID(),
            new SearchGridAdapter.OnSearchResultClickListener() {
                @Override
                public void onSearchResultClicked(
                        SearchGridResult r) {
                    clicks.add("open:" + r.getItemName());
                }
                @Override
                public void onSearchResultMessageClicked(
                        SearchGridResult r) {
                    clicks.add("msg:" + r.getItemName());
                }
                @Override
                public void onLoadMoreClicked() {
                    clicks.add("more");
                }
            });
        SearchGridResult person = result("Jane Resident", 0);
        person.setOnline(true);
        person.setSubtitle("DJ Jane");
        SearchGridResult group = result("Dragon Club", 1);
        group.setMemberCount(12345);
        SearchGridResult place = result("Club Zero", 2);
        place.setDwell(12345f);
        place.setForSale(true);
        SearchGridResult event = result("Live DJ Night", 3);
        event.setEventId(4242);
        event.setEventUnixTime(1799000000);
        event.setEventFlags(1);
        adapter.setData(Arrays.asList(person, group, place,
            event));
        adapter.setHasMore(true);
        // 4 cards + load-more footer
        assertEquals(5, adapter.getItemCount());
        RecyclerView parent = new RecyclerView(ctx);
        parent.setLayoutManager(
            new androidx.recyclerview.widget
                .LinearLayoutManager(ctx));

        RecyclerView.ViewHolder h0 = adapter.onCreateViewHolder(
            parent, adapter.getItemViewType(0));
        adapter.onBindViewHolder(h0, 0);
        TextView name0 = h0.itemView.findViewById(
            R.id.result_item_name);
        TextView sub0 = h0.itemView.findViewById(
            R.id.result_item_subtitle);
        View online = h0.itemView.findViewById(
            R.id.result_online_dot);
        Button message = h0.itemView.findViewById(
            R.id.result_message_button);
        assertEquals("Jane Resident", name0.getText().toString());
        assertEquals("DJ Jane", sub0.getText().toString());
        assertEquals(View.VISIBLE, online.getVisibility());
        assertEquals(View.VISIBLE, message.getVisibility());
        message.performClick();
        assertEquals(Arrays.asList("msg:Jane Resident"), clicks);
        h0.itemView.performClick();
        assertEquals("open:Jane Resident", clicks.get(1));

        RecyclerView.ViewHolder h1 = adapter.onCreateViewHolder(
            parent, adapter.getItemViewType(1));
        adapter.onBindViewHolder(h1, 1);
        TextView sub1 = h1.itemView.findViewById(
            R.id.result_item_subtitle);
        assertTrue(sub1.getText().toString().contains("12,345"));
        assertTrue(sub1.getText().toString()
            .contains("members"));

        RecyclerView.ViewHolder h2 = adapter.onCreateViewHolder(
            parent, adapter.getItemViewType(2));
        adapter.onBindViewHolder(h2, 2);
        TextView sub2 = h2.itemView.findViewById(
            R.id.result_item_subtitle);
        TextView badge2 = h2.itemView.findViewById(
            R.id.result_item_badge);
        assertTrue(sub2.getText().toString()
            .contains("Traffic"));
        assertTrue(sub2.getText().toString().contains("12,345"));
        assertEquals(View.VISIBLE, badge2.getVisibility());
        assertTrue(badge2.getText().toString()
            .contains("For sale"));
        // places keep a pic-slot glyph (rows align)
        assertEquals(View.VISIBLE, h2.itemView.findViewById(
            R.id.result_place_glyph).getVisibility());

        RecyclerView.ViewHolder h3 = adapter.onCreateViewHolder(
            parent, adapter.getItemViewType(3));
        adapter.onBindViewHolder(h3, 3);
        TextView sub3 = h3.itemView.findViewById(
            R.id.result_item_subtitle);
        assertFalse(sub3.getText().toString().isEmpty());

        RecyclerView.ViewHolder footer =
            adapter.onCreateViewHolder(parent,
                adapter.getItemViewType(4));
        adapter.onBindViewHolder(footer, 4);
        Button more = footer.itemView.findViewById(
            R.id.search_load_more_button);
        assertNotNull(more);
        more.performClick();
        assertEquals("more", clicks.get(clicks.size() - 1));

        String itemLayout = readRes(
            "layout/search_result_item.xml");
        assertTrue("themed cards",
            itemLayout.contains("?CardViewDetailsBackground"));
        assertTrue(itemLayout.contains("CardView"));
    }

    @Test
    public void eventDetailSelectionAndLabels()
            throws Exception {
        UUID agent = UUID.randomUUID();
        Bundle sel = EventInfoFragment.makeSelection(agent,
            4242, "Live DJ Night");
        assertEquals(4242, sel.getInt("eventID"));
        assertEquals("Live DJ Night",
            sel.getString("eventName"));
        assertEquals("General",
            EventInfoFragment.maturityLabel(0));
        assertEquals("Moderate",
            EventInfoFragment.maturityLabel(1));
        assertEquals("Adult",
            EventInfoFragment.maturityLabel(2));
        String src = read("ui/search/EventInfoFragment.java");
        assertTrue(src.contains("EventNotificationAddRequest"));
        assertTrue(src.contains("TeleportToGlobalPosition"));
        String activity = read(
            "ui/search/SearchGridActivity.java");
        assertTrue(activity.contains("EventInfoFragment"));
        // event detail layout inflates with actions
        Context ctx = new ContextThemeWrapper(
            RuntimeEnvironment.getApplication(),
            R.style.Theme_Lumiya_Grey);
        View root = LayoutInflater.from(ctx).inflate(
            R.layout.event_info, null, false);
        assertNotNull(root.findViewById(
            R.id.event_teleport_button));
        assertNotNull(root.findViewById(
            R.id.event_remind_button));
        assertNotNull(root.findViewById(R.id.event_details_name));
    }

    @Test
    public void searchFragmentWiringPins() throws Exception {
        String src = read("ui/search/SearchGridFragment.java");
        assertTrue("auto re-search on chip switch",
            src.contains("setOnCheckedChangeListener"));
        assertTrue("per-category state",
            src.contains("SearchCategoryState"));
        assertTrue("clear button",
            src.contains("search_clear_button")
                || src.contains("searchClearButton"));
        assertTrue("result count",
            src.contains("search_result_count")
                || src.contains("searchResultCount"));
        assertTrue("message quick action opens chat",
            src.contains("ChatFragment"));
        assertTrue("load more pages by 100",
            src.contains("PAGE_SIZE")
                || src.contains("nextStart"));
        String sl = read(
            "slproto/modules/search/SLSearch.java");
        assertTrue(sl.contains("DirEventsReply"));
        assertTrue(sl.contains("EventInfoReply"));
        assertTrue("server order, not levenstein",
            sl.contains("orderAsc(SearchGridResultDao"
                + ".Properties.Id)"));
    }
}
