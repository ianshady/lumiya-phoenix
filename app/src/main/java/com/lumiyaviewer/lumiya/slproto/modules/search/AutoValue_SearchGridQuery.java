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

    public AutoValue_SearchGridQuery(UUID searchUUID, String searchText, SearchGridQuery.SearchType searchType) {
        Intrinsics.checkNotNullParameter(searchUUID, "searchUUID");
        Intrinsics.checkNotNullParameter(searchText, "searchText");
        Intrinsics.checkNotNullParameter(searchType, "searchType");
        this.searchUUID = searchUUID;
        this.searchText = searchText;
        this.searchType = searchType;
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

    public boolean equals(Object other) {
        return other == this || ((other instanceof SearchGridQuery) && Intrinsics.areEqual(this.searchUUID, ((SearchGridQuery) other).getSearchUUID()) && Intrinsics.areEqual(this.searchText, ((SearchGridQuery) other).getSearchText()) && this.searchType == ((SearchGridQuery) other).getSearchType());
    }

    public int hashCode() {
        int result = this.searchUUID.hashCode();
        return (((result * 31) + this.searchText.hashCode()) * 31) + this.searchType.hashCode();
    }

    public String toString() {
        return "SearchGridQuery{searchUUID=" + this.searchUUID + ", searchText=" + this.searchText + ", searchType=" + this.searchType + '}';
    }
}
