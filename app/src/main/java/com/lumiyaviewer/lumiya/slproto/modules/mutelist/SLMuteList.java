package com.lumiyaviewer.lumiya.slproto.modules.mutelist;

import com.google.common.collect.ImmutableList;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.dao.MuteListCachedData;
import com.lumiyaviewer.lumiya.dao.MuteListCachedDataDao;
import com.lumiyaviewer.lumiya.react.AsyncRequestHandler;
import com.lumiyaviewer.lumiya.react.RequestHandler;
import com.lumiyaviewer.lumiya.react.ResultHandler;
import com.lumiyaviewer.lumiya.react.SimpleRequestHandler;
import com.lumiyaviewer.lumiya.react.SubscriptionSingleKey;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.SLMessage;
import com.lumiyaviewer.lumiya.slproto.handler.SLMessageHandler;
import com.lumiyaviewer.lumiya.slproto.messages.MuteListRequest;
import com.lumiyaviewer.lumiya.slproto.messages.MuteListUpdate;
import com.lumiyaviewer.lumiya.slproto.messages.RemoveMuteListEntry;
import com.lumiyaviewer.lumiya.slproto.messages.UpdateMuteListEntry;
import com.lumiyaviewer.lumiya.slproto.messages.UseCachedMuteList;
import com.lumiyaviewer.lumiya.slproto.modules.SLModule;
import com.lumiyaviewer.lumiya.slproto.modules.SLModules;
import com.lumiyaviewer.lumiya.slproto.modules.xfer.ELLPath;
import com.lumiyaviewer.lumiya.slproto.modules.xfer.SLXfer;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import de.greenrobot.dao.query.LazyList;
import java.util.Iterator;
import java.util.UUID;
import java.util.zip.CRC32;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SLMuteList.kt */
/* JADX INFO: loaded from: classes14.dex */
@Metadata(d1 = {"\u0000\u0088\u0001\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0012\n\u0000\u0018\u00002\u00020\u00012\u00020\u0002B\r\u0012\u0006\u0010\u0003\u001a\u00020\u0004¢\u0006\u0002\u0010\u0005J\u000e\u0010\u0016\u001a\u00020\u00172\u0006\u0010\u0018\u001a\u00020\u0013J\b\u0010\u0019\u001a\u00020\u0017H\u0016J\b\u0010\u001a\u001a\u00020\u0017H\u0016J\u0010\u0010\u001b\u001a\u00020\u00172\u0006\u0010\u001c\u001a\u00020\u001dH\u0007J\u0010\u0010\u001e\u001a\u00020\u00172\u0006\u0010\u001f\u001a\u00020 H\u0007J\b\u0010!\u001a\u00020\u0017H\u0002J\u000e\u0010\"\u001a\u00020\u00172\u0006\u0010\u0018\u001a\u00020\u0013J\f\u0010#\u001a\b\u0012\u0004\u0012\u00020\u00130\u0012J\u0018\u0010$\u001a\u00020%2\b\u0010&\u001a\u0004\u0018\u00010'2\u0006\u0010(\u001a\u00020)J\u000e\u0010*\u001a\u00020%2\u0006\u0010+\u001a\u00020,J&\u0010-\u001a\u00020\u00172\b\u0010.\u001a\u0004\u0018\u00010/2\b\u0010+\u001a\u0004\u0018\u00010,2\b\u00100\u001a\u0004\u0018\u000101H\u0016R\u0012\u0010\u0006\u001a\u0004\u0018\u00010\u0007X\u0082\u000e¢\u0006\u0004\n\u0002\u0010\bR\u0010\u0010\t\u001a\u0004\u0018\u00010\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\r\u001a\b\u0012\u0004\u0012\u00020\u000f0\u000eX\u0082\u0004¢\u0006\u0002\n\u0000R\"\u0010\u0010\u001a\u0016\u0012\u0004\u0012\u00020\u000f\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00130\u0012\u0018\u00010\u0011X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0014\u001a\u0004\u0018\u00010\u0015X\u0082\u0004¢\u0006\u0002\n\u0000¨\u00062"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/mutelist/SLMuteList;", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLModule;", "Lcom/lumiyaviewer/lumiya/slproto/modules/xfer/SLXfer$SLXferCompletionListener;", "sLAgentCircuit", "Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;", "(Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;)V", "cachedCRC", "", "Ljava/lang/Integer;", "muteListCachedDataDao", "Lcom/lumiyaviewer/lumiya/dao/MuteListCachedDataDao;", "muteListData", "Lcom/lumiyaviewer/lumiya/slproto/modules/mutelist/MuteListData;", "muteListRequestHandler", "Lcom/lumiyaviewer/lumiya/react/RequestHandler;", "Lcom/lumiyaviewer/lumiya/react/SubscriptionSingleKey;", "muteListResultHandler", "Lcom/lumiyaviewer/lumiya/react/ResultHandler;", "Lcom/google/common/collect/ImmutableList;", "Lcom/lumiyaviewer/lumiya/slproto/modules/mutelist/MuteListEntry;", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "Block", "", "muteListEntry", "HandleCircuitReady", "HandleCloseCircuit", "HandleMuteListUpdate", "muteListUpdate", "Lcom/lumiyaviewer/lumiya/slproto/messages/MuteListUpdate;", "HandleUseCachedMuteList", "useCachedMuteList", "Lcom/lumiyaviewer/lumiya/slproto/messages/UseCachedMuteList;", "RequestMuteList", "Unblock", "getMuteList", "isMuted", "", "uuid", "Ljava/util/UUID;", "muteType", "Lcom/lumiyaviewer/lumiya/slproto/modules/mutelist/MuteType;", "isMutedByName", "str", "", "onXferComplete", "obj", "", "bArr", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class SLMuteList extends SLModule implements SLXfer.SLXferCompletionListener {
    private Integer cachedCRC;
    private final MuteListCachedDataDao muteListCachedDataDao;
    private volatile MuteListData muteListData;
    private final RequestHandler<SubscriptionSingleKey> muteListRequestHandler;
    private ResultHandler<SubscriptionSingleKey, ImmutableList<MuteListEntry>> muteListResultHandler;
    private final UserManager userManager;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public SLMuteList(SLAgentCircuit sLAgentCircuit) {
        super(sLAgentCircuit);
        Intrinsics.checkNotNullParameter(sLAgentCircuit, "sLAgentCircuit");
        this.muteListData = new MuteListData();
        this.muteListRequestHandler = new AsyncRequestHandler(getAgentCircuit(), new SimpleRequestHandler<SubscriptionSingleKey>() { // from class: com.lumiyaviewer.lumiya.slproto.modules.mutelist.SLMuteList.1
            @Override // com.lumiyaviewer.lumiya.react.RequestHandler
            public void onRequest(SubscriptionSingleKey subscriptionSingleKey) {
                Intrinsics.checkNotNullParameter(subscriptionSingleKey, "subscriptionSingleKey");
                ResultHandler resultHandler = SLMuteList.this.muteListResultHandler;
                if (resultHandler != null) {
                    resultHandler.onResultData(SubscriptionSingleKey.Value, SLMuteList.this.getMuteList());
                }
            }
        });
        this.userManager = UserManager.INSTANCE.getUserManager(sLAgentCircuit.getAgentUUID());
        if (this.userManager != null) {
            this.muteListCachedDataDao = this.userManager.getDaoSession().getMuteListCachedDataDao();
            this.muteListResultHandler = this.userManager.muteListPool().attachRequestHandler(this.muteListRequestHandler);
        } else {
            this.muteListCachedDataDao = null;
        }
    }

    private final void RequestMuteList() {
        MuteListRequest muteListRequest = new MuteListRequest();
        muteListRequest.AgentData_Field.AgentID = getCircuitInfoField().agentID;
        muteListRequest.AgentData_Field.SessionID = getCircuitInfoField().sessionID;
        MuteListRequest.MuteData muteData = muteListRequest.MuteData_Field;
        Integer num = this.cachedCRC;
        muteData.MuteCRC = num != null ? num.intValue() : 0;
        muteListRequest.setReliable(true);
        SendMessage(muteListRequest);
        Debug.Printf("MuteList: Requested mute list (CRC %08x)", Integer.valueOf(muteListRequest.MuteData_Field.MuteCRC));
    }

    public final void Block(MuteListEntry muteListEntry) {
        Intrinsics.checkNotNullParameter(muteListEntry, "muteListEntry");
        this.muteListData = this.muteListData.Block(muteListEntry);
        Debug.Printf("MuteList: adding entry %s '%s'", muteListEntry.uuid.toString(), muteListEntry.name);
        UpdateMuteListEntry updateMuteListEntry = new UpdateMuteListEntry();
        updateMuteListEntry.AgentData_Field.AgentID = getCircuitInfoField().agentID;
        updateMuteListEntry.AgentData_Field.SessionID = getCircuitInfoField().sessionID;
        updateMuteListEntry.MuteData_Field.MuteID = muteListEntry.uuid;
        updateMuteListEntry.MuteData_Field.MuteName = SLMessage.INSTANCE.stringToVariableOEM(muteListEntry.name);
        updateMuteListEntry.MuteData_Field.MuteType = muteListEntry.type.ordinal();
        updateMuteListEntry.MuteData_Field.MuteFlags = muteListEntry.flags;
        updateMuteListEntry.setReliable(true);
        SendMessage(updateMuteListEntry);
        UserManager userManager = this.userManager;
        Intrinsics.checkNotNull(userManager);
        userManager.muteListPool().requestUpdate(SubscriptionSingleKey.Value);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.modules.SLModule
    public void HandleCircuitReady() {
        super.HandleCircuitReady();
        if (this.muteListCachedDataDao != null) {
            LazyList<MuteListCachedData> lazyListListLazy = this.muteListCachedDataDao.queryBuilder().listLazy();
            Iterator<MuteListCachedData> it = lazyListListLazy.iterator();
            Intrinsics.checkNotNullExpressionValue(it, "iterator(...)");
            if (it.hasNext()) {
                MuteListCachedData next = it.next();
                this.muteListData = new MuteListData(next.getData());
                this.cachedCRC = Integer.valueOf(next.getCrc());
                UserManager userManager = this.userManager;
                Intrinsics.checkNotNull(userManager);
                userManager.muteListPool().requestUpdate(SubscriptionSingleKey.Value);
            }
            lazyListListLazy.close();
            RequestMuteList();
        }
    }

    @Override // com.lumiyaviewer.lumiya.slproto.modules.SLModule
    public void HandleCloseCircuit() {
        if (this.userManager != null) {
            this.userManager.muteListPool().detachRequestHandler(this.muteListRequestHandler);
        }
        super.HandleCloseCircuit();
    }

    @SLMessageHandler
    public final void HandleMuteListUpdate(MuteListUpdate muteListUpdate) {
        Intrinsics.checkNotNullParameter(muteListUpdate, "muteListUpdate");
        String stringFromVariableOEM = SLMessage.INSTANCE.stringFromVariableOEM(muteListUpdate.MuteData_Field.Filename);
        Debug.Printf("MuteList: fileName = '%s'", stringFromVariableOEM);
        if (Intrinsics.areEqual(stringFromVariableOEM, "")) {
            return;
        }
        SLModules modules = getAgentCircuit().getModules();
        Intrinsics.checkNotNull(modules);
        modules.getXferManager().RequestXfer(stringFromVariableOEM, ELLPath.LL_PATH_CACHE, true, this, null);
    }

    @SLMessageHandler
    public final void HandleUseCachedMuteList(UseCachedMuteList useCachedMuteList) {
        Intrinsics.checkNotNullParameter(useCachedMuteList, "useCachedMuteList");
        Debug.Printf("MuteList: Using cached mute list.", new Object[0]);
    }

    public final void Unblock(MuteListEntry muteListEntry) {
        Intrinsics.checkNotNullParameter(muteListEntry, "muteListEntry");
        this.muteListData = this.muteListData.Unblock(muteListEntry);
        Debug.Printf("MuteList: removing entry %s '%s'", muteListEntry.uuid.toString(), muteListEntry.name);
        RemoveMuteListEntry removeMuteListEntry = new RemoveMuteListEntry();
        removeMuteListEntry.AgentData_Field.AgentID = getCircuitInfoField().agentID;
        removeMuteListEntry.AgentData_Field.SessionID = getCircuitInfoField().sessionID;
        removeMuteListEntry.MuteData_Field.MuteID = muteListEntry.uuid;
        removeMuteListEntry.MuteData_Field.MuteName = SLMessage.INSTANCE.stringToVariableOEM(muteListEntry.name);
        removeMuteListEntry.setReliable(true);
        SendMessage(removeMuteListEntry);
        UserManager userManager = this.userManager;
        Intrinsics.checkNotNull(userManager);
        userManager.muteListPool().requestUpdate(SubscriptionSingleKey.Value);
    }

    public final ImmutableList<MuteListEntry> getMuteList() {
        return this.muteListData.getMuteList();
    }

    public final boolean isMuted(UUID uuid, MuteType muteType) {
        Intrinsics.checkNotNullParameter(muteType, "muteType");
        if (uuid != null) {
            return this.muteListData.isMuted(uuid, muteType);
        }
        return false;
    }

    public final boolean isMutedByName(String str) {
        Intrinsics.checkNotNullParameter(str, "str");
        return this.muteListData.isMutedByName(str);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.modules.xfer.SLXfer.SLXferCompletionListener
    public void onXferComplete(Object obj, String str, byte[] bArr) {
        if (bArr != null) {
            this.muteListData = new MuteListData(bArr);
            if (this.muteListCachedDataDao != null) {
                CRC32 crc32 = new CRC32();
                crc32.update(bArr);
                long value = crc32.getValue();
                this.muteListCachedDataDao.deleteAll();
                this.muteListCachedDataDao.insert(new MuteListCachedData(null, (int) value, bArr));
            }
            UserManager userManager = this.userManager;
            Intrinsics.checkNotNull(userManager);
            userManager.muteListPool().requestUpdate(SubscriptionSingleKey.Value);
        }
    }
}
