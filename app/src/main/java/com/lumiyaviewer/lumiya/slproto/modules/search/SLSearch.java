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
import com.lumiyaviewer.lumiya.slproto.messages.DirFindQuery;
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
import java.util.UUID;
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
    private final AtomicReference<SearchGridQuery> currentSearchQuery;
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
                }
            }
        });
        this.userManager = UserManager.INSTANCE.getUserManager(sLAgentCircuit.getAgentUUID());
        if (this.userManager != null) {
            this.searchResultHandler = this.userManager.getSearchManager().searchResults().attachRequestHandler(this.searchRequestHandler);
            this.parcelInfoResultHandler = this.userManager.parcelInfoData().getRequestSource().attachRequestHandler(this.parcelInfoRequestHandler);
        } else {
            this.searchResultHandler = null;
            this.parcelInfoResultHandler = null;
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
        dirFindQuery.QueryData_Field.QueryFlags = 117440528;
        dirFindQuery.QueryData_Field.QueryStart = 0;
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
        dirFindQuery.QueryData_Field.QueryFlags = 117440513;
        dirFindQuery.QueryData_Field.QueryStart = 0;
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
        dirPlacesQuery.QueryData_Field.QueryFlags = 117440516;
        dirPlacesQuery.QueryData_Field.QueryStart = 0;
        dirPlacesQuery.QueryData_Field.SimName = SLMessage.INSTANCE.stringToVariableOEM("");
        dirPlacesQuery.setReliable(true);
        SendMessage(dirPlacesQuery);
    }

    private final void updateSearchResults(SearchGridResultDao searchGridResultDao, SearchGridQuery searchGridQuery) {
        if (this.searchResultHandler != null) {
            ResultHandler<SearchGridQuery, LazyList<SearchGridResult>> resultHandler = this.searchResultHandler;
            LazyList<SearchGridResult> lazyListListLazyUncached = searchGridResultDao.queryBuilder().where(SearchGridResultDao.Properties.SearchUUID.eq(searchGridQuery.getSearchUUID()), new WhereCondition[0]).orderAsc(SearchGridResultDao.Properties.LevensteinDistance).listLazyUncached();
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
                searchGridResultDao.insert(new SearchGridResult(null, uuid, SearchGridQuery.SearchType.Groups.ordinal(), queryReplies.GroupID, stringFromVariableOEM, LevensteinDistance.computeLevensteinDistance(stringFromVariableOEM, searchGridQuery.getSearchText()), Integer.valueOf(queryReplies.Members)));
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
                searchGridResultDao.insert(new SearchGridResult(null, uuid, SearchGridQuery.SearchType.People.ordinal(), uuid2, str, LevensteinDistance.computeLevensteinDistance(str, searchGridQuery.getSearchText()), 0));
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
                        searchGridResultDao.insert(new SearchGridResult(null, uuid, SearchGridQuery.SearchType.Places.ordinal(), queryReplies.ParcelID, stringFromVariableOEM, LevensteinDistance.computeLevensteinDistance(stringFromVariableOEM, searchGridQuery.getSearchText()), 0));
                    }
                }
                updateSearchResults(searchGridResultDao, searchGridQuery);
            }
        }
    }

    @Override // com.lumiyaviewer.lumiya.slproto.modules.SLModule
    public void HandleCloseCircuit() {
        if (this.userManager != null) {
            this.userManager.getSearchManager().searchResults().detachRequestHandler(this.searchRequestHandler);
            this.userManager.parcelInfoData().getRequestSource().detachRequestHandler(this.parcelInfoRequestHandler);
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
