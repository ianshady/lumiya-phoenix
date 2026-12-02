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
    public enum SearchType {
        People,
        Groups,
        Places;

        private static final /* synthetic */ SearchType[] $VALUES = values();
        private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

        public static EnumEntries<SearchType> getEntries() {
            return $ENTRIES;
        }
    }

    @JvmStatic
    public static final SearchGridQuery create(UUID uuid, String str, SearchType searchType) {
        return INSTANCE.create(uuid, str, searchType);
    }

    /* JADX INFO: renamed from: searchText */
    public abstract String getSearchText();

    /* JADX INFO: renamed from: searchType */
    public abstract SearchType getSearchType();

    /* JADX INFO: renamed from: searchUUID */
    public abstract UUID getSearchUUID();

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
            Intrinsics.checkNotNullParameter(uuid, "uuid");
            Intrinsics.checkNotNullParameter(searchText, "searchText");
            Intrinsics.checkNotNullParameter(searchType, "searchType");
            return new AutoValue_SearchGridQuery(uuid, searchText, searchType);
        }
    }
}
