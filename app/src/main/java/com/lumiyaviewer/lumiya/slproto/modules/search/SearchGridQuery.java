package com.lumiyaviewer.lumiya.slproto.modules.search;

import java.util.UUID;
import kotlin.Metadata;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SearchGridQuery.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\b&\u0018\u0000 \t2\u00020\u0001:\u0002\t\nB\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\u0003\u001a\u00020\u0004H&J\b\u0010\u0005\u001a\u00020\u0006H&J\b\u0010\u0007\u001a\u00020\bH&¨\u0006\u000b"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/search/SearchGridQuery;", "", "()V", "searchText", "", "searchType", "Lcom/lumiyaviewer/lumiya/slproto/modules/search/SearchGridQuery$SearchType;", "searchUUID", "Ljava/util/UUID;", "Companion", "SearchType", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public abstract class SearchGridQuery {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);

    /* JADX INFO: compiled from: SearchGridQuery.kt */
    @Metadata(d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0002\b\u0005\b\u0086\u0081\u0002\u0018\u00002\b\u0012\u0004\u0012\u00020\u00000\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002j\u0002\b\u0003j\u0002\b\u0004j\u0002\b\u0005¨\u0006\u0006"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/search/SearchGridQuery$SearchType;", "", "(Ljava/lang/String;I)V", "People", "Groups", "Places", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    // Build 9.58: Events appended last so the stored
    // ordinals of People/Groups/Places in SearchGridResult
    // rows do not move.
    public enum SearchType {
        People,
        Groups,
        Places,
        Events,
        // Build 9.63: appended after Events, ordinals
        // of existing types do not move.
        Land,
        Classifieds;

        private static final /* synthetic */ SearchType[] $VALUES = values();
        private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

        public static EnumEntries<SearchType> getEntries() {
            return $ENTRIES;
        }
    }

    /** Maturity filter levels (build 9.58): opt-in
     * narrowing only; the default is the widest level so
     * an overhaul build never silently narrows results. */
    public static final int MATURITY_GENERAL = 0;
    public static final int MATURITY_MODERATE = 1;
    public static final int MATURITY_ADULT = 2;

    /** Build 9.63 land sort modes (UI order; mapped
     * to DFQ_*_SORT bits in SLSearch). */
    public static final int LAND_SORT_PER_METER = 0;
    public static final int LAND_SORT_PRICE = 1;
    public static final int LAND_SORT_AREA = 2;
    public static final int LAND_SORT_NAME = 3;

    @JvmStatic
    public static final SearchGridQuery create(UUID uuid, String str, SearchType searchType) {
        return INSTANCE.create(uuid, str, searchType);
    }

    @JvmStatic
    public static final SearchGridQuery create(UUID uuid, String str,
            SearchType searchType, int queryStart, int maturity,
            boolean onlineOnly) {
        return INSTANCE.create(uuid, str, searchType, queryStart,
                maturity, onlineOnly);
    }

    /** Build 9.63 full form: category (classifieds /
     * events), land type+limits+sort, event day mode. */
    @JvmStatic
    public static final SearchGridQuery create(UUID uuid, String str,
            SearchType searchType, int queryStart, int maturity,
            boolean onlineOnly, int category, int landSearchType,
            int priceLimit, int areaLimit, int sortMode,
            boolean sortAscending, int eventDayOffset,
            boolean eventCurrentOnly) {
        return INSTANCE.create(uuid, str, searchType, queryStart,
                maturity, onlineOnly, category, landSearchType,
                priceLimit, areaLimit, sortMode, sortAscending,
                eventDayOffset, eventCurrentOnly);
    }

    /* JADX INFO: renamed from: searchText */
    public abstract String getSearchText();

    /* JADX INFO: renamed from: searchType */
    public abstract SearchType getSearchType();

    /* JADX INFO: renamed from: searchUUID */
    public abstract UUID getSearchUUID();

    /** Build 9.58: server page offset (Firestorm pages
     * at 100; load-more advances this). */
    public abstract int getQueryStart();

    /** Build 9.58: MATURITY_* level. */
    public abstract int getMaturity();

    /** Build 9.58: people online-only filter. */
    public abstract boolean getOnlineOnly();

    /** Build 9.63: classified category (0=any) /
     * event category id. */
    public abstract int getCategory();

    /** Build 9.63: DirLandQuery SearchType (ST_*). */
    public abstract int getLandSearchType();

    /** Build 9.63: land price ceiling, -1 = off. */
    public abstract int getPriceLimit();

    /** Build 9.63: land area floor, -1 = off. */
    public abstract int getAreaLimit();

    /** Build 9.63: LAND_SORT_* mode. */
    public abstract int getSortMode();

    public abstract boolean getSortAscending();

    /** Build 9.63: event day offset from SL today. */
    public abstract int getEventDayOffset();

    /** Build 9.63: events ongoing+upcoming ("u"). */
    public abstract boolean getEventCurrentOnly();

    /* JADX INFO: compiled from: SearchGridQuery.kt */
    @Metadata(d1 = {"\u0000$\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J \u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\nH\u0007¨\u0006\u000b"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/search/SearchGridQuery$Companion;", "", "()V", "create", "Lcom/lumiyaviewer/lumiya/slproto/modules/search/SearchGridQuery;", "uuid", "Ljava/util/UUID;", "searchText", "", "searchType", "Lcom/lumiyaviewer/lumiya/slproto/modules/search/SearchGridQuery$SearchType;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final SearchGridQuery create(UUID uuid, String searchText, SearchType searchType) {
            return create(uuid, searchText, searchType, 0,
                    MATURITY_ADULT, false);
        }

        @JvmStatic
        public final SearchGridQuery create(UUID uuid, String searchText,
                SearchType searchType, int queryStart, int maturity,
                boolean onlineOnly) {
            return create(uuid, searchText, searchType, queryStart,
                    maturity, onlineOnly, 0,
                    com.lumiyaviewer.lumiya.slproto.modules.search
                            .SLSearch.ST_ALL,
                    -1, -1, LAND_SORT_PER_METER, true, 0, true);
        }

        @JvmStatic
        public final SearchGridQuery create(UUID uuid, String searchText,
                SearchType searchType, int queryStart, int maturity,
                boolean onlineOnly, int category, int landSearchType,
                int priceLimit, int areaLimit, int sortMode,
                boolean sortAscending, int eventDayOffset,
                boolean eventCurrentOnly) {
            Intrinsics.checkNotNullParameter(uuid, "uuid");
            Intrinsics.checkNotNullParameter(searchText, "searchText");
            Intrinsics.checkNotNullParameter(searchType, "searchType");
            return new AutoValue_SearchGridQuery(uuid, searchText,
                    searchType, Math.max(0, queryStart),
                    Math.max(MATURITY_GENERAL,
                            Math.min(MATURITY_ADULT, maturity)),
                    onlineOnly, Math.max(0, category),
                    landSearchType, priceLimit, areaLimit,
                    Math.max(LAND_SORT_PER_METER,
                            Math.min(LAND_SORT_NAME, sortMode)),
                    sortAscending, eventDayOffset,
                    eventCurrentOnly);
        }
    }
}
