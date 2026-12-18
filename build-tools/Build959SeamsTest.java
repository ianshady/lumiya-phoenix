import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import android.content.Context;
import androidx.fragment.app.FragmentActivity;
import com.lumiyaviewer.lumiya.dao.DBOpenHelper;
import com.lumiyaviewer.lumiya.dao.DaoMaster;
import com.lumiyaviewer.lumiya.dao.SearchGridResult;
import com.lumiyaviewer.lumiya.dao.SearchGridResultDao;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.react.ResultHandler;
import com.lumiyaviewer.lumiya.react.SimpleRequestHandler;
import com.lumiyaviewer.lumiya.react.SubscriptionData;
import com.lumiyaviewer.lumiya.react.SubscriptionPool;
import com.lumiyaviewer.lumiya.slproto.modules.search.SLSearch;
import com.lumiyaviewer.lumiya.slproto.modules.search.SearchGridQuery;
import com.lumiyaviewer.lumiya.ui.search.SearchCategoryState;
import com.lumiyaviewer.lumiya.ui.search.SearchGridAdapter;
import com.lumiyaviewer.lumiya.ui.search.SearchGridFragment;
import de.greenrobot.dao.query.LazyList;
import de.greenrobot.dao.query.WhereCondition;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;

/** BUILD 9.59: search never populated on 9.58. Conviction
 * (diag log + code): updateSearchResults delivers an
 * UNCACHED greenDAO LazyList; the fragment copied it with
 * new ArrayList<>(data), whose toArray() -> loadRemaining()
 * -> checkCached() throws DaoException on an uncached list.
 * The throw escaped through SubscriptionData
 * .invokeLoadableListeners, leaving inLoadableListeners
 * true forever: no listener ever fired again, every later
 * search dead, skeletons stuck. Plus: multi-packet replies
 * (~33 rows/packet, cumulative DB deliveries) were accepted
 * first-packet-only; Events WhenMappings never mapped
 * Events; skeletons were set after runQuery.
 * Live-dispatch rig: real greenDAO DB -> listLazyUncached
 * exactly as updateSearchResults -> SubscriptionData ->
 * LoadableMonitor -> real attached fragment. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class Build959SeamsTest {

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

    static void setFieldIfPresent(Object o, String name, Object v) {
        try {
            setField(o, name, v);
        } catch (NoSuchFieldException ignored) {
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    static SearchGridResultDao newDao() {
        Context ctx = RuntimeEnvironment.getApplication();
        return new DaoMaster(new DBOpenHelper(ctx, null, null)
                .getWritableDatabase())
                .newSession().getSearchGridResultDao();
    }

    static void insertRows(SearchGridResultDao dao, UUID queryId,
            int from, int count, String prefix) {
        for (int i = from; i < from + count; i++) {
            dao.insert(new SearchGridResult(null, queryId,
                    SearchGridQuery.SearchType.People.ordinal(),
                    UUID.nameUUIDFromBytes(
                            (prefix + i).getBytes()),
                    prefix + " " + i, 0, Integer.valueOf(0)));
        }
    }

    /** Exactly updateSearchResults' delivery shape. */
    static LazyList<SearchGridResult> delivery(
            SearchGridResultDao dao, UUID queryId) {
        return dao.queryBuilder().where(
                SearchGridResultDao.Properties.SearchUUID
                        .eq(queryId), new WhereCondition[0])
                .orderAsc(SearchGridResultDao.Properties.Id)
                .listLazyUncached();
    }

    // ---------- 1. LazyList materialization ----------

    @Test
    public void uncachedLazyListMaterializes() {
        SearchGridResultDao dao = newDao();
        UUID q = UUID.randomUUID();
        insertRows(dao, q, 0, 33, "Sieyes");
        LazyList<SearchGridResult> lazy = delivery(dao, q);
        // conviction pin: the 9.58 copy throws on this shape
        try {
            new ArrayList<>(lazy);
            fail("ArrayList copy of uncached LazyList must throw");
        } catch (RuntimeException expected) {
            assertTrue(expected.getMessage(),
                    expected.getMessage().contains("cached"));
        }
        List<SearchGridResult> rows =
                SLSearch.materializeResults(lazy);
        assertEquals(33, rows.size());
        for (SearchGridResult row : rows) {
            assertNotNull(row);
            assertNotNull(row.getItemName());
        }
        assertEquals("Sieyes 0", rows.get(0).getItemName());
        assertEquals("Sieyes 32", rows.get(32).getItemName());
        // adapter overload had the same bug
        Context ctx = RuntimeEnvironment.getApplication();
        SearchGridAdapter adapter = new SearchGridAdapter(
                ctx, UUID.randomUUID(), null);
        adapter.setData(delivery(dao, q));
        assertEquals(33, adapter.getItemCount());
        // null / empty safety
        assertEquals(0, SLSearch.materializeResults(null).size());
        UUID empty = UUID.randomUUID();
        assertEquals(0, SLSearch.materializeResults(
                delivery(dao, empty)).size());
    }

    @Test
    public void nullRowsGuardedEverywhere() {
        SearchGridResult a = new SearchGridResult(null,
                UUID.randomUUID(), 0, UUID.randomUUID(),
                "club", 0, Integer.valueOf(1));
        List<SearchGridResult> withNulls =
                Arrays.asList(null, a, null);
        SLSearch.enrichResults(withNulls); // must not throw
        assertTrue(a.getOnline());
        List<SearchGridResult> ordered =
                SLSearch.orderResults(withNulls, "club");
        assertEquals(1, ordered.size());
        assertEquals(a, ordered.get(0));
        SearchCategoryState state = new SearchCategoryState();
        state.beginQuery("club");
        state.acceptPage(withNulls, 3); // must not throw
        assertEquals(1, state.results().size());
        state.acceptCumulative(withNulls, false, 0);
        assertEquals(1, state.results().size());
    }

    // ---------- 2. SubscriptionData flag death ----------

    @Test
    public void throwingListenerCannotKillDelivery() {
        SubscriptionData<String, String> data =
                new SubscriptionData<>(Runnable::run);
        AtomicInteger good = new AtomicInteger();
        AtomicInteger bad = new AtomicInteger();
        data.addLoadableStatusListener((loadable, status) -> {
            if (bad.incrementAndGet() == 1) {
                throw new RuntimeException("boom");
            }
        });
        data.addLoadableStatusListener((loadable, status) ->
                good.incrementAndGet());
        try {
            data.onData("first");
            fail("listener exception should propagate");
        } catch (RuntimeException expected) {
            assertEquals("boom", expected.getMessage());
        }
        // listener after the thrower still got the round
        assertEquals(1, good.get());
        // and delivery is not permanently dead (9.58: flag
        // stuck true, nothing ever fired again)
        data.onData("second");
        data.onData("third");
        assertEquals(3, bad.get());
        assertEquals(3, good.get());
    }

    @Test
    public void reentrantDeliveryStillCoalesces() {
        SubscriptionData<String, String> data =
                new SubscriptionData<>(Runnable::run);
        AtomicInteger seen = new AtomicInteger();
        data.addLoadableStatusListener((loadable, status) -> {
            if (seen.incrementAndGet() == 1) {
                data.onData("nested");
            }
        });
        data.onData("outer");
        // outer round + one coalesced re-invoke
        assertEquals(2, seen.get());
        data.onData("later");
        assertEquals(3, seen.get());
    }

    // ---------- 3. Multi-packet cumulative accumulation ----------

    static List<SearchGridResult> page(String prefix, int from,
            int count) {
        List<SearchGridResult> rows = new ArrayList<>();
        for (int i = from; i < from + count; i++) {
            rows.add(new SearchGridResult(null,
                    UUID.randomUUID(), 2,
                    UUID.nameUUIDFromBytes(
                            (prefix + i).getBytes()),
                    prefix + " " + i, 0, Integer.valueOf(0)));
        }
        return rows;
    }

    @Test
    public void cumulativePacketsAccumulateToFullPage() {
        // diag shape: 33 + 33 + 33 + 2 = 101 cumulative
        SearchCategoryState state = new SearchCategoryState();
        state.beginQuery("sieyes");
        List<SearchGridResult> all = page("Sieyes", 0, 101);
        state.acceptCumulative(all.subList(0, 33), false, 0);
        assertEquals(33, state.results().size());
        assertFalse(state.hasMore());
        state.acceptCumulative(all.subList(0, 66), false, 0);
        assertEquals(66, state.results().size());
        state.acceptCumulative(all.subList(0, 99), false, 0);
        assertEquals(99, state.results().size());
        state.acceptCumulative(all, false, 0);
        // sentinel trimmed, more available, offset correct
        assertEquals(100, state.results().size());
        assertTrue(state.hasMore());
        assertEquals(100, state.nextStart());
        // re-accepting the same cumulative list is a no-op
        state.acceptCumulative(all, false, 0);
        assertEquals(100, state.results().size());
        assertEquals(100, state.nextStart());
    }

    @Test
    public void appendPageCumulativeDedupesAndOffsets() {
        SearchCategoryState state = new SearchCategoryState();
        state.beginQuery("club");
        state.acceptCumulative(page("Place", 0, 101), false, 0);
        assertEquals(100, state.results().size());
        // load-more page (start=100) arrives in packets:
        // cumulative 20 then 41, one row overlaps page 1
        List<SearchGridResult> page2 = new ArrayList<>();
        page2.add(state.results().get(0));
        page2.addAll(page("Place", 100, 40));
        state.acceptCumulative(page2.subList(0, 20), true, 100);
        assertEquals(119, state.results().size());
        state.acceptCumulative(page2, true, 100);
        assertEquals(140, state.results().size());
        assertFalse(state.hasMore());
        assertEquals(200, state.nextStart());
        // order preserved, no duplicates
        assertEquals("Place 100",
                state.results().get(100).getItemName());
        assertEquals("Place 139",
                state.results().get(139).getItemName());
    }

    @Test
    public void exactMatchArrivingInLaterPacketPinsFirst() {
        SearchCategoryState state = new SearchCategoryState();
        state.beginQuery("club");
        List<SearchGridResult> rows = page("Clubhouse", 0, 40);
        state.acceptCumulative(
                SLSearch.orderResults(rows.subList(0, 33), "club"),
                false, 0);
        rows.set(39, new SearchGridResult(null,
                UUID.randomUUID(), 2, UUID.randomUUID(),
                "Club", 0, Integer.valueOf(0)));
        state.acceptCumulative(
                SLSearch.orderResults(rows, "club"), false, 0);
        assertEquals(40, state.results().size());
        assertEquals("Club",
                state.results().get(0).getItemName());
    }

    // ---------- 4. Events dispatch ----------

    @Test
    public void dispatchMapsAllFourTypes() throws Exception {
        Class<?> mappings = Class.forName(
                "com.lumiyaviewer.lumiya.slproto.modules.search"
                        + ".SLSearch$2$WhenMappings");
        Field f = mappings.getDeclaredField(
                "$EnumSwitchMapping$0");
        f.setAccessible(true);
        int[] map = (int[]) f.get(null);
        assertEquals(1, map[SearchGridQuery.SearchType.Groups
                .ordinal()]);
        assertEquals(2, map[SearchGridQuery.SearchType.People
                .ordinal()]);
        assertEquals(3, map[SearchGridQuery.SearchType.Places
                .ordinal()]);
        // 9.58: 0 here, SearchEvents never ran
        assertEquals(4, map[SearchGridQuery.SearchType.Events
                .ordinal()]);
        String src = new String(Files.readAllBytes(Paths.get(
                "../app/src/main/java/com/lumiyaviewer/lumiya"
                        + "/slproto/modules/search/SLSearch.java")));
        assertTrue(src.contains("case 4:"));
        assertTrue(src.contains("SearchEvents("));
    }

    // ---------- 5. Skeletons before query ----------

    @Test
    public void loadingSetBeforeRunQuery() throws Exception {
        String src = new String(Files.readAllBytes(Paths.get(
                "../app/src/main/java/com/lumiyaviewer/lumiya"
                        + "/ui/search/SearchGridFragment.java")));
        int begin = src.indexOf("private void beginSearch()");
        int end = src.indexOf("private void runQuery", begin);
        String body = src.substring(begin, end);
        int loading = body.indexOf("setLoading(true)");
        int run = body.indexOf("runQuery(");
        assertTrue(body, loading >= 0 && run >= 0
                && loading < run);
    }

    // ---------- Live dispatch through the real fragment ----------

    static SearchGridFragment attachFragment() {
        org.robolectric.android.controller.ActivityController
                <FragmentActivity> controller =
                Robolectric.buildActivity(FragmentActivity.class);
        FragmentActivity activity = controller.get();
        activity.setTheme(R.style.Theme_Lumiya_Grey);
        controller.create().start().resume();
        SearchGridFragment fragment = SearchGridFragment
                .newInstance(UUID.randomUUID());
        activity.getSupportFragmentManager().beginTransaction()
                .add(android.R.id.content, fragment)
                .commitNow();
        ShadowLooper.idleMainLooper();
        return fragment;
    }

    @SuppressWarnings("unchecked")
    static SubscriptionData<SearchGridQuery,
            LazyList<SearchGridResult>> resultsOf(
            SearchGridFragment fragment) throws Exception {
        return (SubscriptionData<SearchGridQuery,
                LazyList<SearchGridResult>>)
                getField(fragment, "searchResults");
    }

    static SearchCategoryState stateOf(
            SearchGridFragment fragment,
            SearchGridQuery.SearchType type) throws Exception {
        Method m = fragment.getClass()
                .getDeclaredMethod("stateFor",
                        SearchGridQuery.SearchType.class);
        m.setAccessible(true);
        return (SearchCategoryState) m.invoke(fragment, type);
    }

    /** Real routing shape: fragment subscribes its
     * SubscriptionData to a SubscriptionPool (as
     * SearchManager.searchResults) and replies arrive via
     * the pool's ResultHandler (as SLSearch
     * .updateSearchResults), delivered on the UI executor. */
    static final class Live {
        final SubscriptionPool<SearchGridQuery,
                LazyList<SearchGridResult>> pool =
                new SubscriptionPool<>();
        final ResultHandler<SearchGridQuery,
                LazyList<SearchGridResult>> replies =
                pool.attachRequestHandler(
                        new SimpleRequestHandler<SearchGridQuery>() {
                            @Override
                            public void onRequest(
                                    SearchGridQuery query) {
                            }
                        });
        final SearchGridFragment fragment;

        Live(SearchGridFragment fragment) {
            this.fragment = fragment;
        }

        SearchGridQuery arm(UUID queryId,
                SearchGridQuery.SearchType type,
                boolean append, int start) throws Exception {
            setField(fragment, "inFlightQueryId", queryId);
            setField(fragment, "inFlightType", type);
            setField(fragment, "inFlightAppend",
                    Boolean.valueOf(append));
            setFieldIfPresent(fragment, "inFlightStart",
                    Integer.valueOf(start));
            setFieldIfPresent(fragment, "lastQueryId", null);
            SearchGridQuery query = SearchGridQuery.create(
                    queryId, "q", type, start,
                    SearchGridQuery.MATURITY_ADULT, false);
            resultsOf(fragment).subscribe(pool, query);
            ShadowLooper.idleMainLooper();
            return query;
        }

        void deliver(SearchGridQuery query,
                LazyList<SearchGridResult> lazy) {
            replies.onResultData(query, lazy);
            ShadowLooper.idleMainLooper();
        }
    }

    @Test
    public void liveMultiPacketThenSecondSearch() throws Exception {
        SearchGridFragment fragment = attachFragment();
        SearchGridAdapter adapter = (SearchGridAdapter)
                getField(fragment, "adapter");
        SearchGridResultDao dao = newDao();
        Live live = new Live(fragment);
        // first search: sieyes, packets 33/33/33/2 cumulative
        UUID q1 = UUID.randomUUID();
        stateOf(fragment, SearchGridQuery.SearchType.People)
                .beginQuery("sieyes");
        SearchGridQuery query1 = live.arm(q1,
                SearchGridQuery.SearchType.People, false, 0);
        adapter.setLoading(true);
        insertRows(dao, q1, 0, 33, "Sieyes");
        live.deliver(query1, delivery(dao, q1));
        assertEquals(33, adapter.getItemCount());
        insertRows(dao, q1, 33, 33, "Sieyes");
        live.deliver(query1, delivery(dao, q1));
        assertEquals(66, adapter.getItemCount());
        insertRows(dao, q1, 66, 33, "Sieyes");
        live.deliver(query1, delivery(dao, q1));
        assertEquals(99, adapter.getItemCount());
        insertRows(dao, q1, 99, 2, "Sieyes");
        live.deliver(query1, delivery(dao, q1));
        // 100 shown + load-more footer; full page finalizes
        assertEquals(101, adapter.getItemCount());
        assertNull(getField(fragment, "inFlightQueryId"));
        SearchCategoryState people = stateOf(fragment,
                SearchGridQuery.SearchType.People);
        assertEquals(100, people.results().size());
        assertTrue(people.hasMore());
        assertEquals(100, people.nextStart());

        // second search after the first (9.58: dead forever)
        UUID q2 = UUID.randomUUID();
        people.beginQuery("club");
        SearchGridQuery query2 = live.arm(q2,
                SearchGridQuery.SearchType.People, false, 0);
        adapter.setLoading(true);
        insertRows(dao, q2, 0, 5, "Club");
        live.deliver(query2, delivery(dao, q2));
        assertEquals(5, adapter.getItemCount());
        // quiet period finalizes a short page
        ShadowLooper.idleMainLooper(3, TimeUnit.SECONDS);
        assertNull(getField(fragment, "inFlightQueryId"));
        assertEquals(5, adapter.getItemCount());
        assertFalse(people.hasMore());
    }

    @Test
    public void liveEmptyThenLatePacketAndStaleIgnored()
            throws Exception {
        SearchGridFragment fragment = attachFragment();
        SearchGridAdapter adapter = (SearchGridAdapter)
                getField(fragment, "adapter");
        SearchGridResultDao dao = newDao();
        Live live = new Live(fragment);
        UUID q = UUID.randomUUID();
        SearchCategoryState people = stateOf(fragment,
                SearchGridQuery.SearchType.People);
        people.beginQuery("nobodyhere");
        SearchGridQuery query = live.arm(q,
                SearchGridQuery.SearchType.People, false, 0);
        adapter.setLoading(true);
        // empty reply packet: still searching until quiet
        live.deliver(query, delivery(dao, q));
        assertEquals(6, adapter.getItemCount()); // skeletons
        ShadowLooper.idleMainLooper(3, TimeUnit.SECONDS);
        assertNull(getField(fragment, "inFlightQueryId"));
        assertEquals(0, adapter.getItemCount());
        // late packet for the same query still lands
        insertRows(dao, q, 0, 3, "Late");
        live.deliver(query, delivery(dao, q));
        assertEquals(3, adapter.getItemCount());

        // stale rows for another query never file under
        // the in-flight one
        UUID q2 = UUID.randomUUID();
        people.beginQuery("fresh");
        SearchGridQuery query2 = live.arm(q2,
                SearchGridQuery.SearchType.People, false, 0);
        UUID stale = UUID.randomUUID();
        insertRows(dao, stale, 0, 4, "Stale");
        // misrouted rows bearing another search UUID must
        // not file under the in-flight query
        live.deliver(query2, delivery(dao, stale));
        assertEquals(0, people.results().size());
        insertRows(dao, q2, 0, 2, "Fresh");
        live.deliver(query2, delivery(dao, q2));
        assertEquals(2, people.results().size());
        assertEquals(2, adapter.getItemCount());
    }
}
