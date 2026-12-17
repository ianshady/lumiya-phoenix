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
        if (rows.size() > SLSearch.PAGE_SIZE) {
            rows = rows.subList(0, SLSearch.PAGE_SIZE);
        }
        Set<String> seen = new HashSet<>();
        for (SearchGridResult existing : this.results) {
            seen.add(keyOf(existing));
        }
        for (SearchGridResult row : rows) {
            if (row != null && seen.add(keyOf(row))) {
                this.results.add(row);
            }
        }
        this.nextStart += SLSearch.PAGE_SIZE;
        this.searched = true;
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
