package com.lumiyaviewer.lumiya.ui.inventory;

import com.lumiyaviewer.lumiya.slproto.inventory.SLInventoryEntry;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;

/**
 * Build 9.38 inventory overhaul Phase 1+2 seam (spec:
 * ~/workspace/inventory-overhaul/spec.md).
 *
 * Pure filter predicate + selection model + wear-list building for
 * InventoryFragment. No Android views, no DB, no wire ops here: the
 * fragment supplies entries, link resolution and worn state, and is
 * the only place that dispatches ChangeOutfit.
 *
 * Asset types: texture 0, sound 1, calling card 2, landmark 3,
 * script 4, clothing 5, object 6, notecard 7, category 8, lsl text
 * 10, lsl bytecode 11, texture tga 12, bodypart 13, sound wav 17,
 * image tga 18, image jpeg 19, animation 20, gesture 21, link 24,
 * link folder 25, widget 40, mesh 49.
 * Inventory types (what a link's invType carries): texture 0, sound
 * 1, calling card 2, landmark 3, object 6, notecard 7, category 8,
 * script 10, snapshot 15, attachment 17, wearable 18, animation 19,
 * gesture 20, mesh 22, widget 23.
 */
public final class InventoryFilterSelection {

    public static final int CAT_ALL = 0;
    public static final int CAT_CLOTHING = 1;
    public static final int CAT_BODY_PARTS = 2;
    public static final int CAT_OBJECTS = 3;
    public static final int CAT_GESTURES = 4;
    public static final int CAT_ANIMATIONS = 5;
    public static final int CAT_NOTECARDS = 6;
    public static final int CAT_LANDMARKS = 7;
    public static final int CAT_TEXTURES = 8;
    public static final int CAT_SOUNDS = 9;
    public static final int CAT_SCRIPTS = 10;
    public static final int CAT_CALLING_CARDS = 11;
    public static final int CAT_FOLDERS = 12;

    public static final String[] CATEGORY_LABELS = {
        "All", "Clothing", "Body Parts", "Attachments/Objects",
        "Gestures", "Animations", "Notecards", "Landmarks",
        "Textures", "Sounds", "Scripts", "Calling Cards", "Folders"
    };

    public static final int WORN_ANY = 0;
    public static final int WORN_ONLY = 1;
    public static final int WORN_NOT = 2;
    public static final String[] WORN_LABELS = {
        "Worn or not", "Worn only", "Not worn"
    };

    public static final int RECENT_ANY = 0;
    public static final int RECENT_DAY = 1;
    public static final int RECENT_WEEK = 2;
    public static final int RECENT_MONTH = 3;
    public static final String[] RECENT_LABELS = {
        "Any time", "Last 24 hours", "Last 7 days", "Last 30 days"
    };
    private static final long[] RECENT_WINDOW_SECONDS = {
        0L, 86400L, 7L * 86400L, 30L * 86400L
    };

    public static final int LINKS_SHOW = 0;
    public static final int LINKS_HIDE = 1;
    public static final int LINKS_ONLY = 2;
    public static final String[] LINKS_LABELS = {
        "Show links", "Hide links", "Links only"
    };

    private InventoryFilterSelection() {
    }

    /** One inventory list's filter state. Plain mutable fields; the
     * fragment owns the instance and its persistence. */
    public static final class Filter {
        public int category = CAT_ALL;
        public int worn = WORN_ANY;
        public int recent = RECENT_ANY;
        public int links = LINKS_SHOW;

        public boolean isActive() {
            return category != CAT_ALL || worn != WORN_ANY
                    || recent != RECENT_ANY || links != LINKS_SHOW;
        }

        public void clear() {
            category = CAT_ALL;
            worn = WORN_ANY;
            recent = RECENT_ANY;
            links = LINKS_SHOW;
        }

        public void copyFrom(Filter other) {
            category = other.category;
            worn = other.worn;
            recent = other.recent;
            links = other.links;
        }

        /** Short human summary for the filter bar, e.g.
         * "Clothing · Worn only · Last 7 days · Hide links". */
        public String describe() {
            if (!isActive()) {
                return "All items";
            }
            StringBuilder sb = new StringBuilder();
            if (category != CAT_ALL) {
                append(sb, CATEGORY_LABELS[category]);
            }
            if (worn != WORN_ANY) {
                append(sb, WORN_LABELS[worn]);
            }
            if (recent != RECENT_ANY) {
                append(sb, RECENT_LABELS[recent]);
            }
            if (links != LINKS_SHOW) {
                append(sb, LINKS_LABELS[links]);
            }
            return sb.toString();
        }

        private static void append(StringBuilder sb, String part) {
            if (sb.length() > 0) {
                sb.append(" · ");
            }
            sb.append(part);
        }
    }

    public static boolean isFolderEntry(SLInventoryEntry e) {
        return e != null && (e.isFolder || e.assetType == 25);
    }

    public static boolean isLinkEntry(SLInventoryEntry e) {
        return e != null && (e.assetType == 24 || e.assetType == 25);
    }

    /**
     * The Phase 1 predicate. {@code resolved} is the link target when
     * the caller could resolve it (null otherwise, and for non-links);
     * {@code worn} is the caller's worn-pool verdict for this entry;
     * {@code nowSeconds} is wall-clock seconds for the recent window.
     * Same predicate in folder scope and global search scope.
     */
    public static boolean matches(Filter f, SLInventoryEntry e,
            SLInventoryEntry resolved, boolean worn, long nowSeconds) {
        if (e == null) {
            return false;
        }
        boolean link = isLinkEntry(e);
        if (f.links == LINKS_HIDE && link) {
            return false;
        }
        if (f.links == LINKS_ONLY && !link) {
            return false;
        }
        if (isFolderEntry(e)) {
            // Folders are containers, not matches: hidden under type
            // (other than All/Folders), worn and recent filters;
            // visible under link filters per the checks above so
            // navigation still works there.
            if (f.category != CAT_ALL && f.category != CAT_FOLDERS) {
                return false;
            }
            if (f.worn != WORN_ANY || f.recent != RECENT_ANY) {
                return false;
            }
            return true;
        }
        if (f.category == CAT_FOLDERS) {
            return false;
        }
        if (f.category != CAT_ALL && !categoryMatches(f.category, e, resolved)) {
            return false;
        }
        if (f.worn == WORN_ONLY && !worn) {
            return false;
        }
        if (f.worn == WORN_NOT && worn) {
            return false;
        }
        if (f.recent != RECENT_ANY) {
            if (e.creationDate <= 0) {
                return false;
            }
            long cutoff = nowSeconds - RECENT_WINDOW_SECONDS[f.recent];
            if (e.creationDate < cutoff) {
                return false;
            }
        }
        return true;
    }

    /**
     * Build 9.39: filter + explicit sort over a scope list. The
     * caller supplies ALL-inventory entries when a filter is active
     * (9.38 filtered one folder's direct children, so at root --
     * folders only, folders hidden under worn/recent/type -- every
     * filter returned 0, worn and unworn alike). Sort is explicit
     * here, not inherited from query ORDER BY (folders pinned
     * first): newest = creationDate desc, name tiebreak;
     * alphabetical = name asc (case-insensitive), newest tiebreak.
     * {@code resolver} may be null (only needed for category
     * classification of links); {@code wornPredicate} may be null
     * (nothing worn).
     */
    public static List<SLInventoryEntry> filterAndSort(Filter f,
            List<SLInventoryEntry> scope,
            Function<SLInventoryEntry, SLInventoryEntry> resolver,
            Function<SLInventoryEntry, Boolean> wornPredicate,
            long nowSeconds, boolean newestFirst) {
        List<SLInventoryEntry> out = new ArrayList<>();
        if (scope != null) {
            for (SLInventoryEntry e : scope) {
                if (e == null) {
                    continue;
                }
                SLInventoryEntry resolved = null;
                if (resolver != null && f.category != CAT_ALL
                        && e.assetType == 24) {
                    resolved = resolver.apply(e);
                }
                boolean worn = wornPredicate != null
                        && Boolean.TRUE.equals(wornPredicate.apply(e));
                if (matches(f, e, resolved, worn, nowSeconds)) {
                    out.add(e);
                }
            }
        }
        out.sort((a, b) -> {
            String an = a.name != null ? a.name : "";
            String bn = b.name != null ? b.name : "";
            if (newestFirst) {
                int byDate = Integer.compare(b.creationDate,
                        a.creationDate);
                return byDate != 0 ? byDate
                        : an.compareToIgnoreCase(bn);
            }
            int byName = an.compareToIgnoreCase(bn);
            return byName != 0 ? byName
                    : Integer.compare(b.creationDate, a.creationDate);
        });
        return out;
    }

    /** Build 9.40 pruned filtered view: one level of the
     * Firestorm-style pruned tree. {@code entries} is what the list
     * shows at the current filtered folder; {@code matchCount} is
     * the scope-wide number of matching entries (for the summary,
     * so it does not shrink as she drills in); {@code folderCount}
     * is the number of folder rows in this level. */
    public static final class PrunedView {
        public final List<SLInventoryEntry> entries = new ArrayList<>();
        public int matchCount;
        public int folderCount;
    }

    private static boolean isZeroUuid(UUID uuid) {
        return uuid == null
                || (uuid.getMostSignificantBits() == 0L
                        && uuid.getLeastSignificantBits() == 0L);
    }

    /** The inventory root folder row (typeDefault 8), never itself
     * a match or a row: its children are the top level. */
    private static boolean isRootFolder(SLInventoryEntry e) {
        return e != null && e.isFolder && e.typeDefault == 8;
    }

    /**
     * Build 9.40: Firestorm-style folder pruning over the
     * all-inventory scope (Nessa 2026-12-14: "In firestorm when
     * using a filter folders are listed not the actual item...
     * right now all items are being listed and its very messy").
     * Instead of the 9.39 flat dump of every match, one level is
     * listed: the child folders of {@code currentFolderUuid}
     * (null = inventory root) that contain a matching descendant
     * (or match themselves, e.g. Category=Folders), plus the
     * matching items that live directly in that folder. Tapping a
     * folder re-runs this one level deeper; the filter, worn state
     * and name search compose unchanged.
     *
     * {@code nameContains} (nullable) is the name-search text,
     * matched case-insensitively as a substring, so search+filter
     * prunes over the same global scope instead of the flat
     * name-query results (whose ancestor folders are not loaded).
     * A match whose parent row is not in scope (orphan, or a
     * parent cycle that never reaches the root) is listed at the
     * top level rather than lost. Folders sort first,
     * alphabetically (tree navigation); items follow the sort
     * preference exactly as {@link #filterAndSort}.
     */
    public static PrunedView prunedView(Filter f,
            List<SLInventoryEntry> scope,
            Function<SLInventoryEntry, SLInventoryEntry> resolver,
            Function<SLInventoryEntry, Boolean> wornPredicate,
            long nowSeconds, boolean newestFirst,
            UUID currentFolderUuid, String nameContains) {
        PrunedView view = new PrunedView();
        if (scope == null) {
            return view;
        }
        String needle = nameContains == null ? null
                : nameContains.trim().toLowerCase(Locale.ROOT);
        if (needle != null && needle.isEmpty()) {
            needle = null;
        }
        Map<UUID, SLInventoryEntry> byUuid = new HashMap<>();
        UUID rootUuid = null;
        for (SLInventoryEntry e : scope) {
            if (e == null || e.uuid == null) {
                continue;
            }
            byUuid.put(e.uuid, e);
            if (isRootFolder(e)) {
                rootUuid = e.uuid;
            }
        }
        // Matches, and every ancestor folder of a match.
        Set<UUID> matchUuids = new HashSet<>();
        Set<UUID> foldersWithMatches = new HashSet<>();
        List<SLInventoryEntry> matches = new ArrayList<>();
        for (SLInventoryEntry e : scope) {
            if (e == null || e.uuid == null || isRootFolder(e)) {
                continue;
            }
            if (needle != null && (e.name == null
                    || !e.name.toLowerCase(Locale.ROOT)
                            .contains(needle))) {
                continue;
            }
            SLInventoryEntry resolved = null;
            if (resolver != null && f.category != CAT_ALL
                    && e.assetType == 24) {
                resolved = resolver.apply(e);
            }
            boolean worn = wornPredicate != null
                    && Boolean.TRUE.equals(wornPredicate.apply(e));
            if (!matches(f, e, resolved, worn, nowSeconds)) {
                continue;
            }
            matches.add(e);
            matchUuids.add(e.uuid);
            // Walk the parent chain (cycle-guarded), marking each
            // ancestor folder as containing a match.
            Set<UUID> seen = new HashSet<>();
            UUID parent = e.parentUUID;
            while (!isZeroUuid(parent) && seen.add(parent)) {
                SLInventoryEntry parentEntry = byUuid.get(parent);
                if (parentEntry == null) {
                    break;
                }
                if (isFolderEntry(parentEntry)
                        && !isRootFolder(parentEntry)) {
                    foldersWithMatches.add(parent);
                }
                parent = parentEntry.parentUUID;
            }
        }
        view.matchCount = matches.size();

        boolean atRoot = currentFolderUuid == null
                || currentFolderUuid.equals(rootUuid);
        UUID levelParent = atRoot ? rootUuid : currentFolderUuid;

        List<SLInventoryEntry> folders = new ArrayList<>();
        List<SLInventoryEntry> items = new ArrayList<>();
        Set<UUID> listed = new HashSet<>();
        for (SLInventoryEntry e : scope) {
            if (e == null || e.uuid == null || isRootFolder(e)
                    || !listed.add(e.uuid)) {
                continue;
            }
            boolean directChild = levelParent != null
                    ? levelParent.equals(e.parentUUID)
                    : isZeroUuid(e.parentUUID)
                            || !byUuid.containsKey(e.parentUUID);
            if (!directChild) {
                continue;
            }
            if (isFolderEntry(e)) {
                if (foldersWithMatches.contains(e.uuid)
                        || matchUuids.contains(e.uuid)) {
                    folders.add(e);
                }
            } else if (matchUuids.contains(e.uuid)) {
                items.add(e);
            }
        }
        if (atRoot) {
            // Matches that cannot be reached by drilling down from
            // the root (parent row not loaded, or a parent cycle)
            // are listed at the top level rather than lost: the
            // match itself when its parent is unknown, otherwise
            // its highest loaded ancestor folder.
            for (SLInventoryEntry e : matches) {
                if (listed.contains(e.uuid)
                        && (folders.contains(e) || items.contains(e))) {
                    continue;
                }
                SLInventoryEntry top = null;
                Set<UUID> seen = new HashSet<>();
                UUID parent = e.parentUUID;
                boolean reachesRoot = isZeroUuid(parent)
                        || (rootUuid != null && rootUuid.equals(parent));
                while (!reachesRoot && !isZeroUuid(parent)
                        && seen.add(parent)) {
                    SLInventoryEntry parentEntry = byUuid.get(parent);
                    if (parentEntry == null) {
                        break;
                    }
                    if (isRootFolder(parentEntry)) {
                        reachesRoot = true;
                        break;
                    }
                    if (isFolderEntry(parentEntry)) {
                        top = parentEntry;
                    }
                    parent = parentEntry.parentUUID;
                    reachesRoot = isZeroUuid(parent)
                            || (rootUuid != null
                                    && rootUuid.equals(parent));
                }
                if (reachesRoot) {
                    continue;
                }
                SLInventoryEntry row = top != null ? top : e;
                if (folders.contains(row) || items.contains(row)) {
                    continue;
                }
                if (isFolderEntry(row)) {
                    folders.add(row);
                } else {
                    items.add(row);
                }
            }
        }
        folders.sort((a, b) -> {
            String an = a.name != null ? a.name : "";
            String bn = b.name != null ? b.name : "";
            int byName = an.compareToIgnoreCase(bn);
            return byName != 0 ? byName
                    : Integer.compare(b.creationDate, a.creationDate);
        });
        items.sort((a, b) -> {
            String an = a.name != null ? a.name : "";
            String bn = b.name != null ? b.name : "";
            if (newestFirst) {
                int byDate = Integer.compare(b.creationDate,
                        a.creationDate);
                return byDate != 0 ? byDate
                        : an.compareToIgnoreCase(bn);
            }
            int byName = an.compareToIgnoreCase(bn);
            return byName != 0 ? byName
                    : Integer.compare(b.creationDate, a.creationDate);
        });
        view.entries.addAll(folders);
        view.entries.addAll(items);
        view.folderCount = folders.size();
        return view;
    }

    private static boolean categoryMatches(int category,
            SLInventoryEntry e, SLInventoryEntry resolved) {
        // A resolved link target classifies exactly; an unresolved
        // link falls back to its invType.
        if (resolved != null && resolved != e) {
            return assetCategoryMatches(category, resolved.assetType);
        }
        if (e.assetType == 24) {
            return invCategoryMatches(category, e.invType);
        }
        return assetCategoryMatches(category, e.assetType);
    }

    private static boolean assetCategoryMatches(int category, int assetType) {
        switch (category) {
            case CAT_CLOTHING:
                return assetType == 5;
            case CAT_BODY_PARTS:
                return assetType == 13;
            case CAT_OBJECTS:
                return assetType == 6 || assetType == 49 || assetType == 40;
            case CAT_GESTURES:
                return assetType == 21;
            case CAT_ANIMATIONS:
                return assetType == 20;
            case CAT_NOTECARDS:
                return assetType == 7;
            case CAT_LANDMARKS:
                return assetType == 3;
            case CAT_TEXTURES:
                return assetType == 0 || assetType == 12
                        || assetType == 18 || assetType == 19;
            case CAT_SOUNDS:
                return assetType == 1 || assetType == 17;
            case CAT_SCRIPTS:
                return assetType == 4 || assetType == 10 || assetType == 11;
            case CAT_CALLING_CARDS:
                return assetType == 2;
            default:
                return false;
        }
    }

    private static boolean invCategoryMatches(int category, int invType) {
        switch (category) {
            case CAT_CLOTHING:
            case CAT_BODY_PARTS:
                // invType 18 (wearable) covers both; without the
                // target row they are indistinguishable, so an
                // unresolved wearable link matches both rather than
                // vanishing from both.
                return invType == 18;
            case CAT_OBJECTS:
                return invType == 6 || invType == 17
                        || invType == 22 || invType == 23;
            case CAT_GESTURES:
                return invType == 20;
            case CAT_ANIMATIONS:
                return invType == 19;
            case CAT_NOTECARDS:
                return invType == 7;
            case CAT_LANDMARKS:
                return invType == 3;
            case CAT_TEXTURES:
                return invType == 0 || invType == 15;
            case CAT_SOUNDS:
                return invType == 1;
            case CAT_SCRIPTS:
                return invType == 10;
            case CAT_CALLING_CARDS:
                return invType == 2;
            default:
                return false;
        }
    }

    /** Wearable clothing/body part or attachable object, link-aware.
     * This is exactly the set ChangeOutfit acts on; everything else
     * (gestures, animations, notecards, folders...) is skipped. */
    public static boolean isWearableOrObject(SLInventoryEntry e,
            SLInventoryEntry resolved) {
        if (e == null || isFolderEntry(e)) {
            return false;
        }
        if (resolved != null && resolved != e) {
            return isWearableOrObject(resolved, null);
        }
        if (e.assetType == 24) {
            return e.invType == 18 || e.invType == 6
                    || e.invType == 17 || e.invType == 22;
        }
        return e.assetType == 5 || e.assetType == 13
                || e.assetType == 6 || e.assetType == 49
                || e.assetType == 40;
    }

    /** Body part (shape/skin/hair/eyes class), link-aware. An
     * unresolved wearable link counts: it might be one, and the
     * warning must not understate. */
    public static boolean isBodyPart(SLInventoryEntry e,
            SLInventoryEntry resolved) {
        if (e == null || isFolderEntry(e)) {
            return false;
        }
        if (resolved != null && resolved != e) {
            return resolved.assetType == 13;
        }
        if (e.assetType == 24) {
            return e.invType == 18;
        }
        return e.assetType == 13;
    }

    /** Multi-select state, keyed by entry UUID so list re-queries
     * (DB/worn updates) do not disturb it. Folders never enter. */
    public static final class Selection {
        public boolean active;
        private final LinkedHashMap<UUID, SLInventoryEntry> selected =
                new LinkedHashMap<>();

        public void enter(SLInventoryEntry e) {
            active = true;
            if (e != null && !isFolderEntry(e) && e.uuid != null) {
                selected.put(e.uuid, e);
            }
        }

        public void toggle(SLInventoryEntry e) {
            if (e == null || isFolderEntry(e) || e.uuid == null) {
                return;
            }
            if (selected.containsKey(e.uuid)) {
                selected.remove(e.uuid);
            } else {
                selected.put(e.uuid, e);
            }
        }

        public void selectAllVisible(List<SLInventoryEntry> visible) {
            if (visible == null) {
                return;
            }
            for (SLInventoryEntry e : visible) {
                if (e != null && !isFolderEntry(e) && e.uuid != null) {
                    selected.put(e.uuid, e);
                }
            }
        }

        public boolean contains(UUID uuid) {
            return uuid != null && selected.containsKey(uuid);
        }

        public int count() {
            return selected.size();
        }

        public List<SLInventoryEntry> entries() {
            return new ArrayList<>(selected.values());
        }

        public List<UUID> uuids() {
            return new ArrayList<>(selected.keySet());
        }

        /** Refresh stored entry objects from a re-queried list and
         * adopt any restored UUIDs found in it. Build 9.58
         * (R3): returns how many restored UUIDs this list
         * actually adopted, so the caller keeps the restored
         * set alive until every UUID is adopted or the
         * global-scope list has delivered -- the old code
         * dropped it after the first non-empty (folder) list,
         * which usually contains none of a filtered
         * selection. */
        public int rebind(List<SLInventoryEntry> visible,
                Collection<UUID> restoredUuids) {
            int adopted = 0;
            if (visible == null) {
                return 0;
            }
            for (SLInventoryEntry e : visible) {
                if (e == null || e.uuid == null || isFolderEntry(e)) {
                    continue;
                }
                boolean restored = restoredUuids != null
                        && restoredUuids.contains(e.uuid)
                        && !selected.containsKey(e.uuid);
                if (selected.containsKey(e.uuid) || restored) {
                    selected.put(e.uuid, e);
                    if (restored) {
                        adopted++;
                    }
                }
            }
            return adopted;
        }

        /** Build 9.58 (R11): drop selected entries that are
         * confirmed gone from the all-inventory (global)
         * list. Caller must only invoke this once loading
         * has settled, or unfetched items would prune.
         * Returns how many were pruned. */
        public int pruneToGlobal(List<SLInventoryEntry> global) {
            if (global == null || global.isEmpty()
                    || selected.isEmpty()) {
                return 0;
            }
            java.util.Set<UUID> present = new HashSet<>();
            for (SLInventoryEntry e : global) {
                if (e != null && e.uuid != null) {
                    present.add(e.uuid);
                }
            }
            int before = selected.size();
            selected.keySet().retainAll(present);
            return before - selected.size();
        }

        public void clear() {
            selected.clear();
        }

        public void exit() {
            active = false;
            selected.clear();
        }
    }

    /** Result of building a ChangeOutfit list from a selection. */
    public static final class WearPlan {
        public final List<SLInventoryEntry> entries = new ArrayList<>();
        public int bodyParts;
        public int skipped;
        public int duplicates;
    }

    /**
     * Build the single ChangeOutfit list: wearable/object entries
     * only, an item and its link deduped to the first occurrence
     * (by target UUID), body parts counted for the warning,
     * everything else counted as skipped. {@code resolver} maps a
     * link entry to its target or null; it may be null itself.
     */
    public static WearPlan buildWearPlan(
            Collection<SLInventoryEntry> selection,
            Function<SLInventoryEntry, SLInventoryEntry> resolver) {
        WearPlan plan = new WearPlan();
        if (selection == null) {
            return plan;
        }
        LinkedHashMap<UUID, Boolean> seenTargets = new LinkedHashMap<>();
        for (SLInventoryEntry e : selection) {
            if (e == null) {
                continue;
            }
            SLInventoryEntry resolved = null;
            if (resolver != null && e.assetType == 24) {
                resolved = resolver.apply(e);
            }
            if (!isWearableOrObject(e, resolved)) {
                plan.skipped++;
                continue;
            }
            UUID target = resolved != null && resolved.uuid != null
                    ? resolved.uuid
                    : (e.assetType == 24 ? e.assetUUID : e.uuid);
            if (target != null && seenTargets.containsKey(target)) {
                plan.duplicates++;
                continue;
            }
            if (target != null) {
                seenTargets.put(target, Boolean.TRUE);
            }
            if (isBodyPart(e, resolved)) {
                plan.bodyParts++;
            }
            plan.entries.add(e);
        }
        return plan;
    }
}
