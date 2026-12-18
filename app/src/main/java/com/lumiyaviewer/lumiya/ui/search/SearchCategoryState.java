package com.lumiyaviewer.lumiya.ui.search;

import com.lumiyaviewer.lumiya.dao.SearchGridResult;
import com.lumiyaviewer.lumiya.slproto.modules.search.SLSearch;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Build 9.58: per-category search state (Firestorm keeps
 * each legacy-search tab's query/results; flipping chips
 * must not throw the previous category away). Pure state,
 * no views: the fragment owns one per SearchType, renders
 * {@link #results()} and pages with {@link #nextStart()}.
 *
 * Pagination follows Firestorm's rule: page size 100, a
 * reply with more than a page means more exist and the
 * extra row is a sentinel, not a result to display.
 *
 * Build 9.59: the grid answers one query in several
 * ~33-row packets and every delivery is the CUMULATIVE
 * DB row set for that query (33, 66, 99, 101...), not a
 * delta. acceptCumulative takes each cumulative list as
 * authoritative for its page; acceptPage remains the
 * single-reply form.
 */
public final class SearchCategoryState {
    private String query;
    private final List<SearchGridResult> results =
            new ArrayList<>();
    private int nextStart;
    private boolean hasMore;
    private boolean searched;

    /** Start a fresh query in this category: paging and
     * results reset, other categories untouched. */
    public void beginQuery(String text) {
        this.query = text;
        this.results.clear();
        this.nextStart = 0;
        this.hasMore = false;
        this.searched = true;
    }

    public void clear() {
        this.query = null;
        this.results.clear();
        this.nextStart = 0;
        this.hasMore = false;
        this.searched = false;
    }

    /** Accept one reply page. {@code replyCount} is the
     * raw reply size before sentinel trimming; rows are
     * appended in server order, duplicates (by item UUID,
     * or event ID for events) dropped so an overlapping
     * page cannot double-list or reorder under scroll. */
    public void acceptPage(List<SearchGridResult> page,
            int replyCount) {
        this.hasMore = SLSearch.hasMoreResults(replyCount);
        List<SearchGridResult> rows = page;
        if (rows == null) {
            rows = new ArrayList<>();
        }
        if (rows.size() > SLSearch.PAGE_SIZE) {
            rows = rows.subList(0, SLSearch.PAGE_SIZE);
        }
        Set<String> seen = new HashSet<>();
        for (SearchGridResult existing : this.results) {
            if (existing != null) {
                seen.add(keyOf(existing));
            }
        }
        for (SearchGridResult row : rows) {
            if (row != null && seen.add(keyOf(row))) {
                this.results.add(row);
            }
        }
        this.nextStart += SLSearch.PAGE_SIZE;
        this.searched = true;
    }

    /** Accept one cumulative delivery for the page that
     * started at {@code pageStart}. Re-accepting a later,
     * larger cumulative list for the same page is the
     * normal multi-packet path and must neither duplicate
     * rows nor advance the offset twice: nextStart is
     * always pageStart + PAGE_SIZE, hasMore is the raw
     * cumulative size passing a page (sentinel present),
     * and the sentinel row itself is trimmed.
     *
     * First page (append=false): the cumulative list
     * replaces results wholesale, so ordering applied by
     * the caller (exact-name pin) holds even when the
     * pinned row arrives in a later packet.
     * Append page: earlier pages stay put; this page's
     * rows append deduped in server order. */
    public void acceptCumulative(List<SearchGridResult> rows,
            boolean append, int pageStart) {
        List<SearchGridResult> clean = new ArrayList<>();
        if (rows != null) {
            for (SearchGridResult row : rows) {
                if (row != null) {
                    clean.add(row);
                }
            }
        }
        this.hasMore = SLSearch.hasMoreResults(clean.size());
        if (clean.size() > SLSearch.PAGE_SIZE) {
            clean = new ArrayList<>(
                    clean.subList(0, SLSearch.PAGE_SIZE));
        }
        if (!append) {
            this.results.clear();
        }
        Set<String> seen = new HashSet<>();
        for (SearchGridResult existing : this.results) {
            if (existing != null) {
                seen.add(keyOf(existing));
            }
        }
        for (SearchGridResult row : clean) {
            if (seen.add(keyOf(row))) {
                this.results.add(row);
            }
        }
        this.nextStart = pageStart + SLSearch.PAGE_SIZE;
        this.searched = true;
    }

    /** Build 9.63 land cumulative accept. Auction
     * rows all arrive on page 1 and do NOT count
     * toward the 100/page (Firestorm land panel):
     * hasMore is non-auction count passing a page,
     * display keeps every auction row plus the first
     * 100 non-auction rows in server order, and the
     * next offset still advances by one page. */
    public void acceptCumulativeLand(
            List<SearchGridResult> rows, boolean append,
            int pageStart) {
        List<SearchGridResult> clean = new ArrayList<>();
        if (rows != null) {
            for (SearchGridResult row : rows) {
                if (row != null) {
                    clean.add(row);
                }
            }
        }
        this.hasMore = nonAuctionCount(clean)
                > SLSearch.PAGE_SIZE;
        List<SearchGridResult> kept = new ArrayList<>();
        int nonAuction = 0;
        for (SearchGridResult row : clean) {
            if (row.getAuction()) {
                kept.add(row);
            } else if (nonAuction < SLSearch.PAGE_SIZE) {
                kept.add(row);
                nonAuction++;
            }
        }
        if (!append) {
            this.results.clear();
        }
        Set<String> seen = new HashSet<>();
        for (SearchGridResult existing : this.results) {
            if (existing != null) {
                seen.add(keyOf(existing));
            }
        }
        for (SearchGridResult row : kept) {
            if (seen.add(keyOf(row))) {
                this.results.add(row);
            }
        }
        this.nextStart = pageStart + SLSearch.PAGE_SIZE;
        this.searched = true;
    }

    public static int nonAuctionCount(
            List<SearchGridResult> rows) {
        int count = 0;
        if (rows != null) {
            for (SearchGridResult row : rows) {
                if (row != null && !row.getAuction()) {
                    count++;
                }
            }
        }
        return count;
    }

    private static String keyOf(SearchGridResult row) {
        if (row.getEventId() != 0) {
            return "event:" + row.getEventId();
        }
        UUID uuid = row.getItemUUID();
        return "item:" + (uuid != null ? uuid.toString()
                : String.valueOf(row.getItemName()));
    }

    public String query() {
        return this.query;
    }

    public List<SearchGridResult> results() {
        return this.results;
    }

    public boolean hasResults() {
        return !this.results.isEmpty();
    }

    public boolean hasSearched() {
        return this.searched;
    }

    public boolean hasMore() {
        return this.hasMore;
    }

    public int nextStart() {
        return this.nextStart;
    }
}
