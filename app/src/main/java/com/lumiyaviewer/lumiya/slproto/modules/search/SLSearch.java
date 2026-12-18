package com.lumiyaviewer.lumiya.slproto.modules.search;

import com.google.common.base.Objects;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.dao.SearchGridResult;
import com.lumiyaviewer.lumiya.dao.SearchGridResultDao;
import com.lumiyaviewer.lumiya.react.AsyncLimitsRequestHandler;
import com.lumiyaviewer.lumiya.react.AsyncRequestHandler;
import com.lumiyaviewer.lumiya.react.RequestHandler;
import com.lumiyaviewer.lumiya.react.ResultHandler;
import com.lumiyaviewer.lumiya.react.SimpleRequestHandler;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.SLMessage;
import com.lumiyaviewer.lumiya.slproto.handler.SLMessageHandler;
import com.lumiyaviewer.lumiya.slproto.messages.DirEventsReply;
import com.lumiyaviewer.lumiya.slproto.messages.DirFindQuery;
import com.lumiyaviewer.lumiya.slproto.messages.EventInfoReply;
import com.lumiyaviewer.lumiya.slproto.messages.EventInfoRequest;
import com.lumiyaviewer.lumiya.slproto.messages.EventNotificationAddRequest;
import com.lumiyaviewer.lumiya.slproto.messages.DirGroupsReply;
import com.lumiyaviewer.lumiya.slproto.messages.DirPeopleReply;
import com.lumiyaviewer.lumiya.slproto.messages.DirPlacesQuery;
import com.lumiyaviewer.lumiya.slproto.messages.DirPlacesReply;
import com.lumiyaviewer.lumiya.slproto.messages.ParcelInfoReply;
import com.lumiyaviewer.lumiya.slproto.messages.ParcelInfoRequest;
import com.lumiyaviewer.lumiya.slproto.modules.SLModule;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.utils.LevensteinDistance;
import com.lumiyaviewer.lumiya.utils.UUIDPool;
import de.greenrobot.dao.query.LazyList;
import de.greenrobot.dao.query.WhereCondition;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SLSearch.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u0000p\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\u000e\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0003\u0018\u0000 +2\u00020\u0001:\u0001+B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u0010\u0010\u0014\u001a\u00020\u00152\u0006\u0010\u0016\u001a\u00020\u0017H\u0007J\u0010\u0010\u0018\u001a\u00020\u00152\u0006\u0010\u0019\u001a\u00020\u001aH\u0007J\u0010\u0010\u001b\u001a\u00020\u00152\u0006\u0010\u001c\u001a\u00020\u001dH\u0007J\b\u0010\u001e\u001a\u00020\u0015H\u0016J\u0010\u0010\u001f\u001a\u00020\u00152\u0006\u0010 \u001a\u00020\rH\u0007J\u0016\u0010!\u001a\u00020\u00152\u0006\u0010\"\u001a\u00020#2\u0006\u0010$\u001a\u00020\nJ\u0016\u0010%\u001a\u00020\u00152\u0006\u0010\"\u001a\u00020#2\u0006\u0010$\u001a\u00020\nJ\u0016\u0010&\u001a\u00020\u00152\u0006\u0010\"\u001a\u00020#2\u0006\u0010$\u001a\u00020\nJ\u0018\u0010'\u001a\u00020\u00152\u0006\u0010(\u001a\u00020)2\u0006\u0010*\u001a\u00020\u0007H\u0002R\u0016\u0010\u0005\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\u00070\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\b\u001a\b\u0012\u0004\u0012\u00020\n0\tX\u0082\u0004¢\u0006\u0002\n\u0000R\u001c\u0010\u000b\u001a\u0010\u0012\u0004\u0012\u00020\n\u0012\u0004\u0012\u00020\r\u0018\u00010\fX\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u000e\u001a\b\u0012\u0004\u0012\u00020\u00070\tX\u0082\u0004¢\u0006\u0002\n\u0000R\"\u0010\u000f\u001a\u0016\u0012\u0004\u0012\u00020\u0007\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00110\u0010\u0018\u00010\fX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0012\u001a\u0004\u0018\u00010\u0013X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006,"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/search/SLSearch;", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLModule;", "sLAgentCircuit", "Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;", "(Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;)V", "currentSearchQuery", "Ljava/util/concurrent/atomic/AtomicReference;", "Lcom/lumiyaviewer/lumiya/slproto/modules/search/SearchGridQuery;", "parcelInfoRequestHandler", "Lcom/lumiyaviewer/lumiya/react/RequestHandler;", "Ljava/util/UUID;", "parcelInfoResultHandler", "Lcom/lumiyaviewer/lumiya/react/ResultHandler;", "Lcom/lumiyaviewer/lumiya/slproto/messages/ParcelInfoReply;", "searchRequestHandler", "searchResultHandler", "Lde/greenrobot/dao/query/LazyList;", "Lcom/lumiyaviewer/lumiya/dao/SearchGridResult;", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "DirGroupsReply", "", "dirGroupsReply", "Lcom/lumiyaviewer/lumiya/slproto/messages/DirGroupsReply;", "DirPeopleReply", "dirPeopleReply", "Lcom/lumiyaviewer/lumiya/slproto/messages/DirPeopleReply;", "DirPlacesReply", "dirPlacesReply", "Lcom/lumiyaviewer/lumiya/slproto/messages/DirPlacesReply;", "HandleCloseCircuit", "ParcelInfoReply", "parcelInfoReply", "SearchGroups", "str", "", "uuid", "SearchPeople", "SearchPlaces", "updateSearchResults", "searchGridResultDao", "Lcom/lumiyaviewer/lumiya/dao/SearchGridResultDao;", "searchGridQuery", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class SLSearch extends SLModule {
    private static final int DFQ_ADULT_SIMS_ONLY = 134217728;
    private static final int DFQ_AGENT_OWNED = 64;
    private static final int DFQ_AREA_SORT = 262144;
    private static final int DFQ_AUCTION = 512;
    private static final int DFQ_DATE_EVENTS = 32;
    private static final int DFQ_DWELL_SORT = 1024;
    private static final int DFQ_EVENTS = 8;
    private static final int DFQ_FILTER_MATURE = 4194304;
    private static final int DFQ_FOR_SALE = 128;
    private static final int DFQ_GROUPS = 16;
    private static final int DFQ_GROUP_OWNED = 256;
    private static final int DFQ_INC_ADULT = 67108864;
    private static final int DFQ_INC_MATURE = 33554432;
    private static final int DFQ_INC_NEW_VIEWER = 117440512;
    private static final int DFQ_INC_PG = 16777216;
    private static final int DFQ_LIMIT_BY_AREA = 2097152;
    private static final int DFQ_LIMIT_BY_PRICE = 1048576;
    private static final int DFQ_MATURE_SIMS_ONLY = 16384;
    private static final int DFQ_NAME_SORT = 524288;
    private static final int DFQ_ONLINE = 2;
    private static final int DFQ_PEOPLE = 1;
    private static final int DFQ_PER_METER_SORT = 131072;
    private static final int DFQ_PG_EVENTS_ONLY = 8192;
    private static final int DFQ_PG_PARCELS_ONLY = 8388608;
    private static final int DFQ_PG_SIMS_ONLY = 2048;
    private static final int DFQ_PICTURES_ONLY = 4096;
    private static final int DFQ_PLACES = 4;
    private static final int DFQ_PRICE_SORT = 65536;
    private static final int DFQ_SORT_ASC = 32768;
    /** Build 9.58: Firestorm RESULT_PAGE_SIZE. */
    public static final int PAGE_SIZE = 100;

    /** Build 9.58: transient card metadata registry,
     * keyed by search UUID then item key. Rows are
     * disposable and the DB schema is untouched (a
     * greenDAO schema bump drops every table), so the
     * fields the simulator already sends -- online,
     * group title, dwell, for-sale/auction, event
     * id/time/flags -- ride here and the fragment
     * enriches its copied rows from it. */
    private static final Map<UUID, Map<String, SearchGridResult>>
            RESULT_META = new ConcurrentHashMap<>();

    private static String metaKey(SearchGridResult row) {
        if (row.getEventId() != 0) {
            return "event:" + row.getEventId();
        }
        return "item:" + row.getItemUUID();
    }

    private static void registerMeta(SearchGridResult row) {
        Map<String, SearchGridResult> byKey = RESULT_META
                .computeIfAbsent(row.getSearchUUID(),
                        k -> new ConcurrentHashMap<>());
        byKey.put(metaKey(row), row);
    }

    /** Build 9.59: materialize a search LazyList by
     * index. updateSearchResults delivers listLazyUncached
     * (entities == null), and new ArrayList<>(lazyList)
     * routes through toArray() -> loadRemaining() ->
     * checkCached(), which throws DaoException on an
     * uncached list. That throw killed 9.58 search: it
     * escaped the fragment through SubscriptionData and
     * left its listener flag set forever. get(i) loads
     * each row on both cached and uncached lists. */
    public static List<SearchGridResult> materializeResults(
            LazyList<SearchGridResult> lazyList) {
        List<SearchGridResult> rows = new ArrayList<>();
        if (lazyList == null) {
            return rows;
        }
        try {
            for (int i = 0; i < lazyList.size(); i++) {
                SearchGridResult row = lazyList.get(i);
                if (row != null) {
                    rows.add(row);
                }
            }
        } finally {
            try {
                lazyList.close();
            } catch (RuntimeException ignored) {
            }
        }
        return rows;
    }

    /** Copy transient metadata onto rows read back from
     * the DB. Falls back to the memberCount encoding
     * (online / dwell / event ID by type) when the
     * registry has no entry, e.g. after process death. */
    public static void enrichResults(
            List<SearchGridResult> rows) {
        if (rows == null) {
            return;
        }
        for (SearchGridResult row : rows) {
            if (row == null) {
                continue;
            }
            Map<String, SearchGridResult> byKey =
                    RESULT_META.get(row.getSearchUUID());
            SearchGridResult meta = byKey != null
                    ? byKey.get(metaKey(row)) : null;
            if (meta == null && byKey != null
                    && row.getItemType()
                            == SearchGridQuery.SearchType.Events
                                    .ordinal()
                    && row.getMemberCount() != null) {
                meta = byKey.get("event:"
                        + row.getMemberCount());
            }
            if (meta != null) {
                row.setOnline(meta.getOnline());
                row.setSubtitle(meta.getSubtitle());
                row.setDwell(meta.getDwell());
                row.setForSale(meta.getForSale());
                row.setAuction(meta.getAuction());
                row.setEventId(meta.getEventId());
                row.setEventUnixTime(meta.getEventUnixTime());
                row.setEventFlags(meta.getEventFlags());
            } else if (row.getMemberCount() != null) {
                int encoded = row.getMemberCount();
                if (row.getItemType()
                        == SearchGridQuery.SearchType.People
                                .ordinal()) {
                    row.setOnline(encoded != 0);
                } else if (row.getItemType()
                        == SearchGridQuery.SearchType.Places
                                .ordinal()) {
                    row.setDwell(encoded);
                } else if (row.getItemType()
                        == SearchGridQuery.SearchType.Events
                                .ordinal()) {
                    row.setEventId(encoded);
                }
            }
        }
    }

    /** Firestorm pagination rule: a reply with more
     * than a page means more exist; the extra row is a
     * sentinel, trimmed by the category state. */
    public static boolean hasMoreResults(int replyCount) {
        return replyCount > PAGE_SIZE;
    }

    /** Server order is primary (build 9.58: pure
     * Levenshtein destroyed server relevance / dwell /
     * group score); an exact name match pins first. */
    public static List<SearchGridResult> orderResults(
            List<SearchGridResult> rows, String queryText) {
        List<SearchGridResult> ordered = new ArrayList<>();
        if (rows != null) {
            for (SearchGridResult row : rows) {
                if (row != null) {
                    ordered.add(row);
                }
            }
        }
        if (queryText == null) {
            return ordered;
        }
        String query = queryText.trim();
        for (int i = 0; i < ordered.size(); i++) {
            String name = ordered.get(i).getItemName();
            if (name != null
                    && name.trim().equalsIgnoreCase(query)) {
                if (i > 0) {
                    ordered.add(0, ordered.remove(i));
                }
                break;
            }
        }
        return ordered;
    }

    /** Query flags per category x maturity (build
     * 9.58). Widest maturity reproduces the legacy
     * hard-coded flags exactly, plus dwell sort for
     * places (Firestorm parity); narrowing only ever
     * drops inclusion bits at the user's request. */
    public static int queryFlagsFor(
            SearchGridQuery.SearchType type, int maturity,
            boolean onlineOnly) {
        int flags = DFQ_INC_PG;
        if (maturity >= SearchGridQuery.MATURITY_MODERATE) {
            flags |= DFQ_INC_MATURE;
        }
        if (maturity >= SearchGridQuery.MATURITY_ADULT) {
            flags |= DFQ_INC_ADULT;
        }
        switch (type) {
            case Groups:
                return flags | DFQ_GROUPS;
            case Places:
                return flags | DFQ_PLACES | DFQ_DWELL_SORT;
            case Events:
                return flags | DFQ_DATE_EVENTS;
            case People:
            default:
                return flags | DFQ_PEOPLE
                        | (onlineOnly ? DFQ_ONLINE : 0);
        }
    }

    /** Firestorm events query text: mode|category|text,
     * "u" = ongoing + upcoming, category 0 = any. */
    public static String eventsQueryText(String text) {
        return "u|0|" + (text != null ? text : "");
    }

    private final AtomicReference<SearchGridQuery> currentSearchQuery;
    private final RequestHandler<Integer> eventInfoRequestHandler;
    private final ResultHandler<Integer, EventInfoReply> eventInfoResultHandler;
    private final RequestHandler<UUID> parcelInfoRequestHandler;
    private final ResultHandler<UUID, ParcelInfoReply> parcelInfoResultHandler;
    private final RequestHandler<SearchGridQuery> searchRequestHandler;
    private final ResultHandler<SearchGridQuery, LazyList<SearchGridResult>> searchResultHandler;
    private final UserManager userManager;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public SLSearch(SLAgentCircuit sLAgentCircuit) {
        super(sLAgentCircuit);
        Intrinsics.checkNotNullParameter(sLAgentCircuit, "sLAgentCircuit");
        this.currentSearchQuery = new AtomicReference<>(null);
        this.parcelInfoRequestHandler = new AsyncLimitsRequestHandler(getAgentCircuit(), new SimpleRequestHandler<UUID>() { // from class: com.lumiyaviewer.lumiya.slproto.modules.search.SLSearch.1
            @Override // com.lumiyaviewer.lumiya.react.RequestHandler
            public void onRequest(UUID uuid) {
                Intrinsics.checkNotNullParameter(uuid, "uuid");
                Debug.Printf("ParcelInfo: Requesting for %s", uuid);
                ParcelInfoRequest parcelInfoRequest = new ParcelInfoRequest();
                parcelInfoRequest.AgentData_Field.AgentID = SLSearch.this.getCircuitInfoField().agentID;
                parcelInfoRequest.AgentData_Field.SessionID = SLSearch.this.getCircuitInfoField().sessionID;
                parcelInfoRequest.Data_Field.ParcelID = uuid;
                parcelInfoRequest.setReliable(true);
                SLSearch.this.SendMessage(parcelInfoRequest);
            }
        }, false, 3, 15000L);
        this.searchRequestHandler = new AsyncRequestHandler(getAgentCircuit(), new SimpleRequestHandler<SearchGridQuery>() { // from class: com.lumiyaviewer.lumiya.slproto.modules.search.SLSearch.2

            /* JADX INFO: renamed from: com.lumiyaviewer.lumiya.slproto.modules.search.SLSearch$2$WhenMappings */
            /* JADX INFO: compiled from: SLSearch.kt */
            @Metadata(k = 3, mv = {1, 9, 0}, xi = 48)
            public /* synthetic */ class WhenMappings {
                public static final /* synthetic */ int[] $EnumSwitchMapping$0;

                static {
                    int[] iArr = new int[SearchGridQuery.SearchType.values().length];
                    try {
                        iArr[SearchGridQuery.SearchType.Groups.ordinal()] = 1;
                    } catch (NoSuchFieldError e) {
                    }
                    try {
                        iArr[SearchGridQuery.SearchType.People.ordinal()] = 2;
                    } catch (NoSuchFieldError e2) {
                    }
                    try {
                        iArr[SearchGridQuery.SearchType.Places.ordinal()] = 3;
                    } catch (NoSuchFieldError e3) {
                    }
                    try {
                        // Build 9.59: 9.58 added case 4
                        // (SearchEvents) but never mapped
                        // Events here, so it mapped to 0 and
                        // events searches sent nothing.
                        iArr[SearchGridQuery.SearchType.Events.ordinal()] = 4;
                    } catch (NoSuchFieldError e4) {
                    }
                    $EnumSwitchMapping$0 = iArr;
                }
            }

            @Override // com.lumiyaviewer.lumiya.react.RequestHandler
            public void onRequest(SearchGridQuery searchGridQuery) {
                Intrinsics.checkNotNullParameter(searchGridQuery, "searchGridQuery");
                SLSearch.this.currentSearchQuery.set(searchGridQuery);
                switch (WhenMappings.$EnumSwitchMapping$0[searchGridQuery.getSearchType().ordinal()]) {
                    case 1:
                        SLSearch.this.SearchGroups(searchGridQuery.getSearchText(), searchGridQuery.getSearchUUID());
                        break;
                    case 2:
                        SLSearch.this.SearchPeople(searchGridQuery.getSearchText(), searchGridQuery.getSearchUUID());
                        break;
                    case 3:
                        SLSearch.this.SearchPlaces(searchGridQuery.getSearchText(), searchGridQuery.getSearchUUID());
                        break;
                    case 4:
                        SLSearch.this.SearchEvents(searchGridQuery.getSearchText(), searchGridQuery.getSearchUUID());
                        break;
                }
            }
        });
        this.eventInfoRequestHandler = new AsyncLimitsRequestHandler(getAgentCircuit(), new SimpleRequestHandler<Integer>() {
            @Override // com.lumiyaviewer.lumiya.react.RequestHandler
            public void onRequest(Integer eventId) {
                EventInfoRequest request = new EventInfoRequest();
                request.AgentData_Field.AgentID = SLSearch.this.getCircuitInfoField().agentID;
                request.AgentData_Field.SessionID = SLSearch.this.getCircuitInfoField().sessionID;
                request.EventData_Field.EventID = eventId.intValue();
                request.setReliable(true);
                SLSearch.this.SendMessage(request);
            }
        }, false, 3, 15000L);
        this.userManager = UserManager.INSTANCE.getUserManager(sLAgentCircuit.getAgentUUID());
        if (this.userManager != null) {
            this.searchResultHandler = this.userManager.getSearchManager().searchResults().attachRequestHandler(this.searchRequestHandler);
            this.parcelInfoResultHandler = this.userManager.parcelInfoData().getRequestSource().attachRequestHandler(this.parcelInfoRequestHandler);
            this.eventInfoResultHandler = this.userManager.getSearchManager().eventInfo().attachRequestHandler(this.eventInfoRequestHandler);
        } else {
            this.searchResultHandler = null;
            this.parcelInfoResultHandler = null;
            this.eventInfoResultHandler = null;
        }
    }

    public final void SearchGroups(String str, UUID uuid) {
        Intrinsics.checkNotNullParameter(str, "str");
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        DirFindQuery dirFindQuery = new DirFindQuery();
        dirFindQuery.AgentData_Field.AgentID = getCircuitInfoField().agentID;
        dirFindQuery.AgentData_Field.SessionID = getCircuitInfoField().sessionID;
        dirFindQuery.QueryData_Field.QueryID = uuid;
        dirFindQuery.QueryData_Field.QueryText = SLMessage.INSTANCE.stringToVariableUTF(str);
        dirFindQuery.QueryData_Field.QueryFlags = queryFlagsFor(SearchGridQuery.SearchType.Groups, currentMaturity(), false);
        dirFindQuery.QueryData_Field.QueryStart = currentQueryStart();
        dirFindQuery.setReliable(true);
        SendMessage(dirFindQuery);
    }

    public final void SearchPeople(String str, UUID uuid) {
        Intrinsics.checkNotNullParameter(str, "str");
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        DirFindQuery dirFindQuery = new DirFindQuery();
        dirFindQuery.AgentData_Field.AgentID = getCircuitInfoField().agentID;
        dirFindQuery.AgentData_Field.SessionID = getCircuitInfoField().sessionID;
        dirFindQuery.QueryData_Field.QueryID = uuid;
        dirFindQuery.QueryData_Field.QueryText = SLMessage.INSTANCE.stringToVariableUTF(str);
        dirFindQuery.QueryData_Field.QueryFlags = queryFlagsFor(SearchGridQuery.SearchType.People, currentMaturity(), currentOnlineOnly());
        dirFindQuery.QueryData_Field.QueryStart = currentQueryStart();
        dirFindQuery.setReliable(true);
        SendMessage(dirFindQuery);
    }

    public final void SearchPlaces(String str, UUID uuid) {
        Intrinsics.checkNotNullParameter(str, "str");
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        DirPlacesQuery dirPlacesQuery = new DirPlacesQuery();
        dirPlacesQuery.AgentData_Field.AgentID = getCircuitInfoField().agentID;
        dirPlacesQuery.AgentData_Field.SessionID = getCircuitInfoField().sessionID;
        dirPlacesQuery.QueryData_Field.QueryID = uuid;
        dirPlacesQuery.QueryData_Field.QueryText = SLMessage.INSTANCE.stringToVariableUTF(str);
        dirPlacesQuery.QueryData_Field.QueryFlags = queryFlagsFor(SearchGridQuery.SearchType.Places, currentMaturity(), false);
        dirPlacesQuery.QueryData_Field.QueryStart = currentQueryStart();
        dirPlacesQuery.QueryData_Field.SimName = SLMessage.INSTANCE.stringToVariableOEM("");
        dirPlacesQuery.setReliable(true);
        SendMessage(dirPlacesQuery);
    }

    private int currentQueryStart() {
        SearchGridQuery query = this.currentSearchQuery.get();
        return query != null ? query.getQueryStart() : 0;
    }

    private int currentMaturity() {
        SearchGridQuery query = this.currentSearchQuery.get();
        return query != null ? query.getMaturity()
                : SearchGridQuery.MATURITY_ADULT;
    }

    private boolean currentOnlineOnly() {
        SearchGridQuery query = this.currentSearchQuery.get();
        return query != null && query.getOnlineOnly();
    }

    /** Build 9.58: events category (Firestorm legacy
     * events panel: DirFindQuery, date-events scope,
     * "u|0|text" ongoing+upcoming, any category). */
    public final void SearchEvents(String str, UUID uuid) {
        Intrinsics.checkNotNullParameter(str, "str");
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        DirFindQuery dirFindQuery = new DirFindQuery();
        dirFindQuery.AgentData_Field.AgentID = getCircuitInfoField().agentID;
        dirFindQuery.AgentData_Field.SessionID = getCircuitInfoField().sessionID;
        dirFindQuery.QueryData_Field.QueryID = uuid;
        dirFindQuery.QueryData_Field.QueryText = SLMessage.INSTANCE.stringToVariableUTF(eventsQueryText(str));
        dirFindQuery.QueryData_Field.QueryFlags = queryFlagsFor(SearchGridQuery.SearchType.Events, currentMaturity(), false);
        dirFindQuery.QueryData_Field.QueryStart = currentQueryStart();
        dirFindQuery.setReliable(true);
        SendMessage(dirFindQuery);
    }

    /** Build 9.58: "Remind me" for an event, via the
     * existing EventNotificationAddRequest message. */
    public final void RequestEventReminder(int eventId) {
        EventNotificationAddRequest request =
                new EventNotificationAddRequest();
        request.AgentData_Field.AgentID =
                getCircuitInfoField().agentID;
        request.AgentData_Field.SessionID =
                getCircuitInfoField().sessionID;
        request.EventData_Field.EventID = eventId;
        request.setReliable(true);
        SendMessage(request);
    }

    private final void updateSearchResults(SearchGridResultDao searchGridResultDao, SearchGridQuery searchGridQuery) {
        if (this.searchResultHandler != null) {
            ResultHandler<SearchGridQuery, LazyList<SearchGridResult>> resultHandler = this.searchResultHandler;
            LazyList<SearchGridResult> lazyListListLazyUncached = searchGridResultDao.queryBuilder().where(SearchGridResultDao.Properties.SearchUUID.eq(searchGridQuery.getSearchUUID()), new WhereCondition[0]).orderAsc(SearchGridResultDao.Properties.Id).listLazyUncached();
            Intrinsics.checkNotNullExpressionValue(lazyListListLazyUncached, "listLazyUncached(...)");
            resultHandler.onResultData(searchGridQuery, lazyListListLazyUncached);
            searchGridResultDao.queryBuilder().where(SearchGridResultDao.Properties.SearchUUID.notEq(searchGridQuery.getSearchUUID()), new WhereCondition[0]).buildDelete().executeDeleteWithoutDetachingEntities();
        }
    }

    @SLMessageHandler
    public final void DirGroupsReply(DirGroupsReply dirGroupsReply) {
        Intrinsics.checkNotNullParameter(dirGroupsReply, "dirGroupsReply");
        UUID uuid = dirGroupsReply.QueryData_Field.QueryID;
        SearchGridQuery searchGridQuery = this.currentSearchQuery.get();
        if (!Objects.equal(searchGridQuery != null ? searchGridQuery.getSearchUUID() : null, uuid) || this.userManager == null || this.searchResultHandler == null) {
            return;
        }
        Intrinsics.checkNotNull(searchGridQuery);
        SearchGridResultDao searchGridResultDao = this.userManager.getSearchManager().getSearchGridResultDao();
        for (DirGroupsReply.QueryReplies queryReplies : dirGroupsReply.QueryReplies_Fields) {
            if (!Intrinsics.areEqual(queryReplies.GroupID, UUIDPool.ZeroUUID)) {
                String stringFromVariableOEM = SLMessage.INSTANCE.stringFromVariableOEM(queryReplies.GroupName);
                SearchGridResult row = new SearchGridResult(null, uuid, SearchGridQuery.SearchType.Groups.ordinal(), queryReplies.GroupID, stringFromVariableOEM, LevensteinDistance.computeLevensteinDistance(stringFromVariableOEM, searchGridQuery.getSearchText()), Integer.valueOf(queryReplies.Members));
                registerMeta(row);
                searchGridResultDao.insert(row);
            }
        }
        updateSearchResults(searchGridResultDao, searchGridQuery);
    }

    @SLMessageHandler
    public final void DirPeopleReply(DirPeopleReply dirPeopleReply) {
        Intrinsics.checkNotNullParameter(dirPeopleReply, "dirPeopleReply");
        SearchGridQuery searchGridQuery = this.currentSearchQuery.get();
        UUID uuid = dirPeopleReply.QueryData_Field.QueryID;
        if (!Objects.equal(searchGridQuery != null ? searchGridQuery.getSearchUUID() : null, uuid) || this.userManager == null || this.searchResultHandler == null) {
            return;
        }
        Intrinsics.checkNotNull(searchGridQuery);
        SearchGridResultDao searchGridResultDao = this.userManager.getSearchManager().getSearchGridResultDao();
        for (DirPeopleReply.QueryReplies queryReplies : dirPeopleReply.QueryReplies_Fields) {
            UUID uuid2 = queryReplies.AgentID;
            if (uuid2 != null && (uuid2.getLeastSignificantBits() != 0 || uuid2.getMostSignificantBits() != 0)) {
                String str = SLMessage.INSTANCE.stringFromVariableOEM(queryReplies.FirstName) + ' ' + SLMessage.INSTANCE.stringFromVariableOEM(queryReplies.LastName);
                // memberCount encodes online for people
                // (survives process death; see enrichResults)
                SearchGridResult row = new SearchGridResult(null, uuid, SearchGridQuery.SearchType.People.ordinal(), uuid2, str, LevensteinDistance.computeLevensteinDistance(str, searchGridQuery.getSearchText()), Integer.valueOf(queryReplies.Online ? 1 : 0));
                row.setOnline(queryReplies.Online);
                String groupTitle = SLMessage.INSTANCE.stringFromVariableOEM(queryReplies.Group);
                if (groupTitle != null && !groupTitle.trim().isEmpty()) {
                    row.setSubtitle(groupTitle.trim());
                }
                registerMeta(row);
                searchGridResultDao.insert(row);
            }
        }
        updateSearchResults(searchGridResultDao, searchGridQuery);
    }

    @SLMessageHandler
    public final void DirPlacesReply(DirPlacesReply dirPlacesReply) {
        Intrinsics.checkNotNullParameter(dirPlacesReply, "dirPlacesReply");
        SearchGridQuery searchGridQuery = this.currentSearchQuery.get();
        for (DirPlacesReply.QueryData queryData : dirPlacesReply.QueryData_Fields) {
            UUID uuid = queryData.QueryID;
            if (Objects.equal(searchGridQuery != null ? searchGridQuery.getSearchUUID() : null, uuid) && this.userManager != null && this.searchResultHandler != null) {
                Intrinsics.checkNotNull(searchGridQuery);
                SearchGridResultDao searchGridResultDao = this.userManager.getSearchManager().getSearchGridResultDao();
                for (DirPlacesReply.QueryReplies queryReplies : dirPlacesReply.QueryReplies_Fields) {
                    if (!Intrinsics.areEqual(queryReplies.ParcelID, UUIDPool.ZeroUUID)) {
                        String stringFromVariableOEM = SLMessage.INSTANCE.stringFromVariableOEM(queryReplies.Name);
                        // memberCount encodes dwell (traffic)
                        // for places; exact float in meta
                        SearchGridResult row = new SearchGridResult(null, uuid, SearchGridQuery.SearchType.Places.ordinal(), queryReplies.ParcelID, stringFromVariableOEM, LevensteinDistance.computeLevensteinDistance(stringFromVariableOEM, searchGridQuery.getSearchText()), Integer.valueOf(Math.round(queryReplies.Dwell)));
                        row.setDwell(queryReplies.Dwell);
                        row.setForSale(queryReplies.ForSale);
                        row.setAuction(queryReplies.Auction);
                        registerMeta(row);
                        searchGridResultDao.insert(row);
                    }
                }
                updateSearchResults(searchGridResultDao, searchGridQuery);
            }
        }
    }

    @SLMessageHandler
    public final void DirEventsReply(DirEventsReply dirEventsReply) {
        Intrinsics.checkNotNullParameter(dirEventsReply, "dirEventsReply");
        UUID uuid = dirEventsReply.QueryData_Field.QueryID;
        SearchGridQuery searchGridQuery = this.currentSearchQuery.get();
        if (!Objects.equal(searchGridQuery != null ? searchGridQuery.getSearchUUID() : null, uuid) || this.userManager == null || this.searchResultHandler == null) {
            return;
        }
        Intrinsics.checkNotNull(searchGridQuery);
        SearchGridResultDao searchGridResultDao = this.userManager.getSearchManager().getSearchGridResultDao();
        for (DirEventsReply.QueryReplies queryReplies : dirEventsReply.QueryReplies_Fields) {
            String name = SLMessage.INSTANCE.stringFromVariableOEM(queryReplies.Name);
            // EventID is an int, not a UUID: it rides in
            // memberCount (persisted) + meta (exact), and
            // itemUUID carries the owner for profile use.
            UUID owner = queryReplies.OwnerID != null
                    ? queryReplies.OwnerID : UUIDPool.ZeroUUID;
            SearchGridResult row = new SearchGridResult(null, uuid, SearchGridQuery.SearchType.Events.ordinal(), owner, name, LevensteinDistance.computeLevensteinDistance(name, searchGridQuery.getSearchText()), Integer.valueOf(queryReplies.EventID));
            row.setEventId(queryReplies.EventID);
            row.setEventUnixTime(queryReplies.UnixTime);
            row.setEventFlags(queryReplies.EventFlags);
            registerMeta(row);
            searchGridResultDao.insert(row);
        }
        updateSearchResults(searchGridResultDao, searchGridQuery);
    }

    @SLMessageHandler
    public final void EventInfoReply(EventInfoReply eventInfoReply) {
        Intrinsics.checkNotNullParameter(eventInfoReply, "eventInfoReply");
        if (this.eventInfoResultHandler != null) {
            this.eventInfoResultHandler.onResultData(
                    Integer.valueOf(eventInfoReply.EventData_Field.EventID),
                    eventInfoReply);
        }
    }

    @Override // com.lumiyaviewer.lumiya.slproto.modules.SLModule
    public void HandleCloseCircuit() {
        if (this.userManager != null) {
            this.userManager.getSearchManager().searchResults().detachRequestHandler(this.searchRequestHandler);
            this.userManager.parcelInfoData().getRequestSource().detachRequestHandler(this.parcelInfoRequestHandler);
            this.userManager.getSearchManager().eventInfo().detachRequestHandler(this.eventInfoRequestHandler);
        }
        super.HandleCloseCircuit();
    }

    @SLMessageHandler
    public final void ParcelInfoReply(ParcelInfoReply parcelInfoReply) {
        Intrinsics.checkNotNullParameter(parcelInfoReply, "parcelInfoReply");
        Debug.Printf("ParcelInfo: Got reply for %s", parcelInfoReply.Data_Field.ParcelID);
        if (this.parcelInfoResultHandler != null) {
            ResultHandler<UUID, ParcelInfoReply> resultHandler = this.parcelInfoResultHandler;
            UUID uuid = parcelInfoReply.Data_Field.ParcelID;
            Intrinsics.checkNotNull(uuid);
            resultHandler.onResultData(uuid, parcelInfoReply);
        }
    }
}
