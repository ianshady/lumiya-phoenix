package com.lumiyaviewer.lumiya.slproto.modules.search;

import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: AutoValue_SearchGridQuery.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u00002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\u0018\u00002\u00020\u0001B\u001d\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007¢\u0006\u0002\u0010\bJ\u0013\u0010\t\u001a\u00020\n2\b\u0010\u000b\u001a\u0004\u0018\u00010\fH\u0096\u0002J\b\u0010\r\u001a\u00020\u000eH\u0016J\b\u0010\u0004\u001a\u00020\u0005H\u0016J\b\u0010\u0006\u001a\u00020\u0007H\u0016J\b\u0010\u0002\u001a\u00020\u0003H\u0016J\b\u0010\u000f\u001a\u00020\u0005H\u0016R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0010"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/search/AutoValue_SearchGridQuery;", "Lcom/lumiyaviewer/lumiya/slproto/modules/search/SearchGridQuery;", "searchUUID", "Ljava/util/UUID;", "searchText", "", "searchType", "Lcom/lumiyaviewer/lumiya/slproto/modules/search/SearchGridQuery$SearchType;", "(Ljava/util/UUID;Ljava/lang/String;Lcom/lumiyaviewer/lumiya/slproto/modules/search/SearchGridQuery$SearchType;)V", "equals", "", "other", "", "hashCode", "", "toString", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class AutoValue_SearchGridQuery extends SearchGridQuery {
    private final String searchText;
    private final SearchGridQuery.SearchType searchType;
    private final UUID searchUUID;
    private final int queryStart;
    private final int maturity;
    private final boolean onlineOnly;
    private final int category;
    private final int landSearchType;
    private final int priceLimit;
    private final int areaLimit;
    private final int sortMode;
    private final boolean sortAscending;
    private final int eventDayOffset;
    private final boolean eventCurrentOnly;

    public AutoValue_SearchGridQuery(UUID searchUUID, String searchText, SearchGridQuery.SearchType searchType) {
        this(searchUUID, searchText, searchType, 0,
                SearchGridQuery.MATURITY_ADULT, false);
    }

    public AutoValue_SearchGridQuery(UUID searchUUID, String searchText,
            SearchGridQuery.SearchType searchType, int queryStart,
            int maturity, boolean onlineOnly) {
        this(searchUUID, searchText, searchType, queryStart,
                maturity, onlineOnly, 0, SLSearch.ST_ALL, -1, -1,
                SearchGridQuery.LAND_SORT_PER_METER, true, 0,
                true);
    }

    public AutoValue_SearchGridQuery(UUID searchUUID, String searchText,
            SearchGridQuery.SearchType searchType, int queryStart,
            int maturity, boolean onlineOnly, int category,
            int landSearchType, int priceLimit, int areaLimit,
            int sortMode, boolean sortAscending,
            int eventDayOffset, boolean eventCurrentOnly) {
        Intrinsics.checkNotNullParameter(searchUUID, "searchUUID");
        Intrinsics.checkNotNullParameter(searchText, "searchText");
        Intrinsics.checkNotNullParameter(searchType, "searchType");
        this.searchUUID = searchUUID;
        this.searchText = searchText;
        this.searchType = searchType;
        this.queryStart = queryStart;
        this.maturity = maturity;
        this.onlineOnly = onlineOnly;
        this.category = category;
        this.landSearchType = landSearchType;
        this.priceLimit = priceLimit;
        this.areaLimit = areaLimit;
        this.sortMode = sortMode;
        this.sortAscending = sortAscending;
        this.eventDayOffset = eventDayOffset;
        this.eventCurrentOnly = eventCurrentOnly;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.modules.search.SearchGridQuery
    /* JADX INFO: renamed from: searchText, reason: from getter */
    public String getSearchText() {
        return this.searchText;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.modules.search.SearchGridQuery
    /* JADX INFO: renamed from: searchType, reason: from getter */
    public SearchGridQuery.SearchType getSearchType() {
        return this.searchType;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.modules.search.SearchGridQuery
    /* JADX INFO: renamed from: searchUUID, reason: from getter */
    public UUID getSearchUUID() {
        return this.searchUUID;
    }

    @Override
    public int getQueryStart() {
        return this.queryStart;
    }

    @Override
    public int getMaturity() {
        return this.maturity;
    }

    @Override
    public boolean getOnlineOnly() {
        return this.onlineOnly;
    }

    @Override
    public int getCategory() {
        return this.category;
    }

    @Override
    public int getLandSearchType() {
        return this.landSearchType;
    }

    @Override
    public int getPriceLimit() {
        return this.priceLimit;
    }

    @Override
    public int getAreaLimit() {
        return this.areaLimit;
    }

    @Override
    public int getSortMode() {
        return this.sortMode;
    }

    @Override
    public boolean getSortAscending() {
        return this.sortAscending;
    }

    @Override
    public int getEventDayOffset() {
        return this.eventDayOffset;
    }

    @Override
    public boolean getEventCurrentOnly() {
        return this.eventCurrentOnly;
    }

    public boolean equals(Object other) {
        return other == this || ((other instanceof SearchGridQuery) && Intrinsics.areEqual(this.searchUUID, ((SearchGridQuery) other).getSearchUUID()) && Intrinsics.areEqual(this.searchText, ((SearchGridQuery) other).getSearchText()) && this.searchType == ((SearchGridQuery) other).getSearchType() && this.queryStart == ((SearchGridQuery) other).getQueryStart() && this.maturity == ((SearchGridQuery) other).getMaturity() && this.onlineOnly == ((SearchGridQuery) other).getOnlineOnly() && this.category == ((SearchGridQuery) other).getCategory() && this.landSearchType == ((SearchGridQuery) other).getLandSearchType() && this.priceLimit == ((SearchGridQuery) other).getPriceLimit() && this.areaLimit == ((SearchGridQuery) other).getAreaLimit() && this.sortMode == ((SearchGridQuery) other).getSortMode() && this.sortAscending == ((SearchGridQuery) other).getSortAscending() && this.eventDayOffset == ((SearchGridQuery) other).getEventDayOffset() && this.eventCurrentOnly == ((SearchGridQuery) other).getEventCurrentOnly());
    }

    public int hashCode() {
        int result = this.searchUUID.hashCode();
        result = (((result * 31) + this.searchText.hashCode()) * 31) + this.searchType.hashCode();
        result = (result * 31) + this.queryStart;
        result = (result * 31) + this.maturity;
        result = (result * 31) + (this.onlineOnly ? 1 : 0);
        result = (result * 31) + this.category;
        result = (result * 31) + this.landSearchType;
        result = (result * 31) + this.priceLimit;
        result = (result * 31) + this.areaLimit;
        result = (result * 31) + this.sortMode;
        result = (result * 31) + (this.sortAscending ? 1 : 0);
        result = (result * 31) + this.eventDayOffset;
        return (result * 31)
                + (this.eventCurrentOnly ? 1 : 0);
    }

    public String toString() {
        return "SearchGridQuery{searchUUID=" + this.searchUUID + ", searchText=" + this.searchText + ", searchType=" + this.searchType + ", queryStart=" + this.queryStart + ", maturity=" + this.maturity + ", onlineOnly=" + this.onlineOnly + '}';
    }
}
