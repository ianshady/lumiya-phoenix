package com.lumiyaviewer.lumiya.ui.search;

import com.lumiyaviewer.lumiya.slproto.modules.search.SearchGridQuery;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Build 9.63 search history (Firestorm legacy search
 * keeps a search-history combo; Phoenix keeps it
 * on-device only, per account, clearable). Entries
 * carry text + category so a tap restores both --
 * a deliberate deviation from Firestorm's text-only
 * history, as is the 20-entry cap (Firestorm is
 * uncapped). Pure JSON codec: the fragment owns the
 * SharedPreferences read/write.
 */
public final class SearchHistoryStore {
    public static final int MAX_ENTRIES = 20;

    public static final class Entry {
        public final String text;
        public final SearchGridQuery.SearchType type;

        public Entry(String text,
                SearchGridQuery.SearchType type) {
            this.text = text;
            this.type = type;
        }
    }

    private SearchHistoryStore() {
    }

    /** Record an explicit search: trimmed, empty
     * ignored, case-insensitive dedupe on
     * (text, category) moving the entry to the
     * front, capped at MAX_ENTRIES. */
    public static List<Entry> record(List<Entry> history,
            String text, SearchGridQuery.SearchType type) {
        List<Entry> out = new ArrayList<>();
        String trimmed = text != null ? text.trim() : "";
        if (trimmed.isEmpty() || type == null) {
            if (history != null) {
                out.addAll(history);
            }
            return out;
        }
        out.add(new Entry(trimmed, type));
        if (history != null) {
            for (Entry entry : history) {
                if (entry == null || entry.text == null
                        || entry.type == null) {
                    continue;
                }
                if (entry.type == type && entry.text
                        .equalsIgnoreCase(trimmed)) {
                    continue;
                }
                out.add(entry);
                if (out.size() >= MAX_ENTRIES) {
                    break;
                }
            }
        }
        return out;
    }

    public static String encode(List<Entry> history) {
        JSONArray array = new JSONArray();
        if (history != null) {
            for (Entry entry : history) {
                if (entry == null || entry.text == null
                        || entry.type == null) {
                    continue;
                }
                try {
                    JSONObject object = new JSONObject();
                    object.put("t", entry.text);
                    object.put("c", entry.type.name());
                    array.put(object);
                } catch (JSONException ignored) {
                }
            }
        }
        return array.toString();
    }

    /** Corrupt or unknown data decodes to empty --
     * history must never crash search. */
    public static List<Entry> decode(String json) {
        List<Entry> out = new ArrayList<>();
        if (json == null || json.trim().isEmpty()) {
            return out;
        }
        try {
            JSONArray array = new JSONArray(json);
            for (int i = 0; i < array.length()
                    && out.size() < MAX_ENTRIES; i++) {
                JSONObject object = array.optJSONObject(i);
                if (object == null) {
                    continue;
                }
                String text = object.optString("t", "")
                        .trim();
                if (text.isEmpty()) {
                    continue;
                }
                try {
                    SearchGridQuery.SearchType type =
                            SearchGridQuery.SearchType
                                    .valueOf(object
                                            .optString("c",
                                                    ""));
                    out.add(new Entry(text, type));
                } catch (IllegalArgumentException ignored) {
                }
            }
        } catch (JSONException ignored) {
            return new ArrayList<>();
        }
        return out;
    }
}
