package com.lumiyaviewer.lumiya.slproto.modules.transfer;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import com.google.common.collect.Maps;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.react.AsyncRequestHandler;
import com.lumiyaviewer.lumiya.react.RequestHandler;
import com.lumiyaviewer.lumiya.react.ResultHandler;
import com.lumiyaviewer.lumiya.res.anim.AnimationCache;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.caps.SLCaps;
import com.lumiyaviewer.lumiya.slproto.handler.SLMessageHandler;
import com.lumiyaviewer.lumiya.slproto.https.SLHTTPSConnection;
import com.lumiyaviewer.lumiya.slproto.messages.TransferAbort;
import com.lumiyaviewer.lumiya.slproto.messages.TransferInfo;
import com.lumiyaviewer.lumiya.slproto.messages.TransferPacket;
import com.lumiyaviewer.lumiya.slproto.modules.SLModule;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.slproto.users.manager.assets.AssetData;
import com.lumiyaviewer.lumiya.slproto.users.manager.assets.AssetKey;
import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.io.CloseableKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.StringCompanionObject;
import okhttp3.Call;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

/* JADX INFO: compiled from: SLTransferManager.kt */
/* JADX INFO: loaded from: classes13.dex */
@Metadata(d1 = {"\u0000z\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010%\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0007\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0003\b\u0016\u0018\u0000 ,2\u00020\u0001:\u0001,B\u000f\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u0010\u0010\u0018\u001a\u00020\u00192\u0006\u0010\u001a\u001a\u00020\u000bH\u0002J\u0010\u0010\u001b\u001a\u00020\u00192\u0006\u0010\u001a\u001a\u00020\u000bH\u0002J\u0015\u0010\u001c\u001a\u00020\u00192\u0006\u0010\u001a\u001a\u00020\u000bH\u0000¢\u0006\u0002\b\u001dJ\b\u0010\u001e\u001a\u00020\u0019H\u0016J\u0010\u0010\u001f\u001a\u00020\u00192\u0006\u0010 \u001a\u00020!H\u0007J\u0010\u0010\"\u001a\u00020\u00192\u0006\u0010#\u001a\u00020$H\u0007J\u0012\u0010%\u001a\u0004\u0018\u00010&2\u0006\u0010'\u001a\u00020(H\u0002J\u0010\u0010)\u001a\u00020*2\u0006\u0010+\u001a\u00020\u0007H\u0002R\u001a\u0010\u0005\u001a\u000e\u0012\u0004\u0012\u00020\u0007\u0012\u0004\u0012\u00020\b0\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\t\u001a\u000e\u0012\u0004\u0012\u00020\b\u0012\u0004\u0012\u00020\u000b0\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\f\u001a\b\u0012\u0004\u0012\u00020\u00070\rX\u0082\u0004¢\u0006\u0002\n\u0000R\u001c\u0010\u000e\u001a\u0010\u0012\u0004\u0012\u00020\u0007\u0012\u0004\u0012\u00020\u0010\u0018\u00010\u000fX\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u0011\u001a\u000e\u0012\u0004\u0012\u00020\u0007\u0012\u0004\u0012\u00020\u00130\u0012X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0014\u001a\u00020\u0015X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0016\u001a\u0004\u0018\u00010\u0017X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006-"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/transfer/SLTransferManager;", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLModule;", "agentCircuit", "Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;", "(Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;)V", "activeTransferIds", "Lcom/google/common/collect/BiMap;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/assets/AssetKey;", "Ljava/util/UUID;", "activeTransfers", "", "Lcom/lumiyaviewer/lumiya/slproto/modules/transfer/SLTransfer;", "assetRequestHandler", "Lcom/lumiyaviewer/lumiya/react/RequestHandler;", "assetResultHandler", "Lcom/lumiyaviewer/lumiya/react/ResultHandler;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/assets/AssetData;", "httpCalls", "Ljava/util/concurrent/ConcurrentHashMap;", "Lokhttp3/Call;", "httpFetchExecutor", "Ljava/util/concurrent/ExecutorService;", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "BeginTransfer", "", "transfer", "CancelTransfer", "EndTransfer", "EndTransfer$app_debug", "HandleCloseCircuit", "HandleTransferInfo", "transferInfo", "Lcom/lumiyaviewer/lumiya/slproto/messages/TransferInfo;", "HandleTransferPacket", "transferPacket", "Lcom/lumiyaviewer/lumiya/slproto/messages/TransferPacket;", "httpAssetParamName", "", "assetType", "", "tryStartHttpAssetFetch", "", "assetKey", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SLTransferManager extends SLModule {
    private static final int ASSET_TYPE_ANIMATION = 20;
    private static final int ASSET_TYPE_BODYPART = 13;
    private static final int ASSET_TYPE_CLOTHING = 5;
    private static final int ASSET_TYPE_GESTURE = 21;
    private static final int ASSET_TYPE_MATERIAL = 24;
    private static final int ASSET_TYPE_SOUND = 1;
    private static final int ASSET_TYPE_SOUND_WAV = 17;
    private static final float DEFAULT_PRIORITY = 10000.0f;
    private static final int TRANSFER_STATUS_DONE = 1;
    private static final int TRANSFER_STATUS_ERROR = -1;
    private final BiMap<AssetKey, UUID> activeTransferIds;
    private final Map<UUID, SLTransfer> activeTransfers;
    private final RequestHandler<AssetKey> assetRequestHandler;
    private final ResultHandler<AssetKey, AssetData> assetResultHandler;
    private final ConcurrentHashMap<AssetKey, Call> httpCalls;
    private final ExecutorService httpFetchExecutor;
    private final UserManager userManager;

    /* JADX INFO: Access modifiers changed from: private */
    public static final Thread httpFetchExecutor$lambda$1(Runnable runnable) {
        Thread $this$httpFetchExecutor_u24lambda_u241_u24lambda_u240 = new Thread(runnable, "AssetHttpFetch");
        $this$httpFetchExecutor_u24lambda_u241_u24lambda_u240.setDaemon(true);
        return $this$httpFetchExecutor_u24lambda_u241_u24lambda_u240;
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public SLTransferManager(SLAgentCircuit agentCircuit) {
        super(agentCircuit);
        ResultHandler<AssetKey, AssetData> resultHandlerAttachRequestHandler;
        Intrinsics.checkNotNullParameter(agentCircuit, "agentCircuit");
        ExecutorService executorServiceNewCachedThreadPool = Executors.newCachedThreadPool(new ThreadFactory() { // from class: com.lumiyaviewer.lumiya.slproto.modules.transfer.SLTransferManager$$ExternalSyntheticLambda0
            @Override // java.util.concurrent.ThreadFactory
            public final Thread newThread(Runnable runnable) {
                return SLTransferManager.httpFetchExecutor$lambda$1(runnable);
            }
        });
        Intrinsics.checkNotNullExpressionValue(executorServiceNewCachedThreadPool, "newCachedThreadPool(...)");
        this.httpFetchExecutor = executorServiceNewCachedThreadPool;
        this.httpCalls = new ConcurrentHashMap<>();
        Map<UUID, SLTransfer> mapSynchronizedMap = Collections.synchronizedMap(new HashMap());
        Intrinsics.checkNotNullExpressionValue(mapSynchronizedMap, "synchronizedMap(...)");
        this.activeTransfers = mapSynchronizedMap;
        BiMap<AssetKey, UUID> biMapSynchronizedBiMap = Maps.synchronizedBiMap(HashBiMap.create());
        Intrinsics.checkNotNullExpressionValue(biMapSynchronizedBiMap, "synchronizedBiMap(...)");
        this.activeTransferIds = biMapSynchronizedBiMap;
        this.assetRequestHandler = new AsyncRequestHandler(getAgentCircuit(), new RequestHandler<AssetKey>() { // from class: com.lumiyaviewer.lumiya.slproto.modules.transfer.SLTransferManager.1
            @Override // com.lumiyaviewer.lumiya.react.RequestHandler
            public void onRequest(AssetKey assetKey) {
                Intrinsics.checkNotNullParameter(assetKey, "assetKey");
                Debug.Printf("Transfer: Requested asset download for %s", assetKey);
                if (SLTransferManager.this.tryStartHttpAssetFetch(assetKey)) {
                    return;
                }
                SLTransfer sLTransfer = new SLTransfer(SLTransferManager.this.getCircuitInfoField().agentID, SLTransferManager.this.getCircuitInfoField().sessionID, assetKey, 10000.0f);
                SLTransferManager.this.activeTransferIds.forcePut(assetKey, sLTransfer.getTransferUUID());
                SLTransferManager.this.BeginTransfer(sLTransfer);
            }

            /* JADX WARN: Multi-variable type inference failed */
            @Override // com.lumiyaviewer.lumiya.react.RequestHandler
            public void onRequestCancelled(AssetKey assetKey) {
                SLTransfer sLTransfer;
                Intrinsics.checkNotNullParameter(assetKey, "assetKey");
                Call httpCall = (Call) SLTransferManager.this.httpCalls.remove(assetKey);
                if (httpCall == null) {
                    UUID uuid = (UUID) SLTransferManager.this.activeTransferIds.remove(assetKey);
                    if (uuid == null || (sLTransfer = (SLTransfer) SLTransferManager.this.activeTransfers.get(uuid)) == null) {
                        return;
                    }
                    SLTransferManager.this.CancelTransfer(sLTransfer);
                    return;
                }
                httpCall.cancel();
            }
        });
        this.userManager = UserManager.INSTANCE.getUserManager(getAgentCircuit().getCircuitInfo().agentID);
        if (this.userManager != null) {
            AnimationCache.INSTANCE.getInstance().setAssetResponseCacher(this.userManager.getAssetResponseCacher());
        }
        if (this.userManager != null) {
            resultHandlerAttachRequestHandler = this.userManager.getAssetResponseCacher().getRequestSource().attachRequestHandler(this.assetRequestHandler);
        } else {
            resultHandlerAttachRequestHandler = null;
        }
        this.assetResultHandler = resultHandlerAttachRequestHandler;
    }

    private final String httpAssetParamName(int assetType) {
        switch (assetType) {
            case 1:
                return "sound_id";
            case 5:
                return "clothing_id";
            case 13:
                return "bodypart_id";
            case 17:
                return "snd_wav_id";
            case 20:
                return "animatn_id";
            case 21:
                return "gesture_id";
            case 24:
                return "material_id";
            default:
                return null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final boolean tryStartHttpAssetFetch(final AssetKey assetKey) {
        final UUID assetUUID;
        String paramName = httpAssetParamName(assetKey.getAssetTypeValue());
        if (paramName == null || (assetUUID = assetKey.getAssetUUIDValue()) == null) {
            return false;
        }
        String capability = null;
        try {
            SLCaps caps = getAgentCircuit().getCaps();
            if (caps != null) {
                capability = caps.getCapability(SLCaps.SLCapability.ViewerAsset);
            }
        } catch (Exception e) {
        }
        if (capability == null) {
            return false;
        }
        String capURL = capability;
        final Call call = SLHTTPSConnection.INSTANCE.getOkHttpClient().newCall(new Request.Builder().url(capURL + "/?" + paramName + '=' + assetUUID).build());
        if (this.httpCalls.putIfAbsent(assetKey, call) != null) {
            return true;
        }
        this.httpFetchExecutor.execute(new Runnable() { // from class: com.lumiyaviewer.lumiya.slproto.modules.transfer.SLTransferManager$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                SLTransferManager.tryStartHttpAssetFetch$lambda$3(call, assetUUID, SLTransferManager.this, assetKey);
            }
        });
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    private final void tryStartUdpAssetFetch(AssetKey assetKey) {
        // Correction 16: same UDP sequence onRequest uses when HTTP cannot start
        // (Redux SLTransferManager.onRequest; Phoenix onRequest fallback branch).
        // BeginTransfer -> SendMessage is safe from the AssetHttpFetch executor
        // thread: SendMessage only touches an AtomicInteger seqnum, a
        // ConcurrentLinkedQueue and selector.wakeup(). Guarded against stacking
        // duplicate UDP transfers for one AssetKey: the check-and-put is atomic
        // under the (already synchronized) activeTransferIds BiMap, so a retry
        // cycle while a UDP transfer is in flight just re-fails the HTTP fetch
        // and waits for the transfer already running. Cancellation still works
        // through onRequestCancelled -> CancelTransfer, as for any UDP transfer.
        SLTransfer transfer;
        synchronized (this.activeTransferIds) {
            if (this.activeTransferIds.containsKey(assetKey)) {
                Debug.Printf("Transfer: UDP fallback skipped, transfer already active for %s", assetKey);
                return;
            }
            transfer = new SLTransfer(getCircuitInfoField().agentID, getCircuitInfoField().sessionID, assetKey, 10000.0f);
            this.activeTransferIds.forcePut(assetKey, transfer.getTransferUUID());
        }
        Debug.Printf("Transfer: HTTP asset fetch failed for %s, falling back to UDP transfer", assetKey);
        this.BeginTransfer(transfer);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Code duplicated, block: B:17:0x0053 A[Catch: all -> 0x0071, TryCatch #0 {all -> 0x0071, blocks: (B:4:0x001e, B:6:0x0028, B:8:0x002e, B:11:0x0036, B:16:0x003f, B:18:0x0069, B:17:0x0053), top: B:41:0x001e }] */
    public static final void tryStartHttpAssetFetch$lambda$3(Call call, UUID assetUUID, SLTransferManager this$0, AssetKey assetKey) {
        AssetData assetData;
        AssetData assetData2;
        ResponseBody responseBodyBody;
        Intrinsics.checkNotNullParameter(call, "$call");
        Intrinsics.checkNotNullParameter(assetUUID, "$assetUUID");
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(assetKey, "$assetKey");
        try {
            try {
                Response responseExecute = call.execute();
                try {
                    Response response = responseExecute;
                    byte[] body = (!response.isSuccessful() || (responseBodyBody = response.body()) == null) ? null : responseBodyBody.bytes();
                    if (body == null) {
                        Debug.Printf("Transfer: HTTP asset fetch failed for %s (code %d)", assetUUID, Integer.valueOf(response.code()));
                        assetData2 = new AssetData(-1, null);
                    } else {
                        if (!(body.length == 0)) {
                            Debug.Printf("Transfer: HTTP asset fetch ok for %s (%d bytes)", assetUUID, Integer.valueOf(body.length));
                            assetData2 = new AssetData(1, body);
                        } else {
                            Debug.Printf("Transfer: HTTP asset fetch failed for %s (code %d)", assetUUID, Integer.valueOf(response.code()));
                            assetData2 = new AssetData(-1, null);
                        }
                    }
                    assetData = assetData2;
                    Unit unit = Unit.INSTANCE;
                    CloseableKt.closeFinally(responseExecute, null);
                } catch (Throwable th) {
                    try {
                        throw th;
                    } catch (Throwable th2) {
                        CloseableKt.closeFinally(responseExecute, th);
                        throw th2;
                    }
                }
            } catch (IOException e) {
                Debug.Printf("Transfer: HTTP asset fetch error for %s: %s", assetUUID, e.getMessage());
                assetData = new AssetData(-1, null);
            }
            this$0.httpCalls.remove(assetKey, call);
            // Correction 16: HTTP could not serve this asset (e.g. the ViewerAsset
            // CDN 403s bodypart/clothing assets). Fall back to the classic UDP
            // transfer from the sim — the route stock Lumiya used for every asset —
            // instead of failing permanently. The -1 result is still reported
            // below, so the cacher's retry machinery keeps running; the UDP
            // completion delivers the real bytes through the same result handler
            // and subscribers stay subscribed, so a late success still lands.
            // Skipped when the call was cancelled: the requester is gone.
            if (assetData.getStatus() != 1 && !call.isCanceled()) {
                this$0.tryStartUdpAssetFetch(assetKey);
            }
            AssetData data = assetData;
            ResultHandler<AssetKey, AssetData> resultHandler = this$0.assetResultHandler;
            if (resultHandler != null && !call.isCanceled()) {
                resultHandler.onResultData(assetKey, data);
            } else if (resultHandler != null) {
                resultHandler.onResultError(assetKey, new IOException("HTTP asset fetch for " + assetUUID + " ended without a result"));
            }
        } catch (Throwable th3) {
            this$0.httpCalls.remove(assetKey, call);
            throw th3;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void BeginTransfer(SLTransfer transfer) {
        Debug.Printf("Transfer: Starting transfer: assetUUID %s, assetType %d", String.valueOf(transfer.getAssetUUID()), Integer.valueOf(transfer.getAssetType()));
        this.activeTransfers.put(transfer.getTransferUUID(), transfer);
        getAgentCircuit().SendMessage(transfer.makeTransferRequest$app_debug());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void CancelTransfer(SLTransfer transfer) {
        this.activeTransfers.remove(transfer.getTransferUUID());
        TransferAbort transferAbort = new TransferAbort();
        transferAbort.TransferInfo_Field.TransferID = transfer.getTransferUUID();
        transferAbort.TransferInfo_Field.ChannelType = transfer.getChannelType();
        transferAbort.setReliable(true);
        getAgentCircuit().SendMessage(transferAbort);
    }

    public final void EndTransfer$app_debug(SLTransfer transfer) {
        Intrinsics.checkNotNullParameter(transfer, "transfer");
        this.activeTransfers.remove(transfer.getTransferUUID());
        AssetKey remove = this.activeTransferIds.inverse().remove(transfer.getTransferUUID());
        ResultHandler<AssetKey, AssetData> resultHandler = this.assetResultHandler;
        if (remove == null || resultHandler == null) {
            return;
        }
        int status = transfer.getStatus();
        switch (status) {
            case 0:
            case 3:
                break;
            default:
                resultHandler.onResultData(remove, new AssetData(status, transfer.getData()));
                break;
        }
    }

    @Override // com.lumiyaviewer.lumiya.slproto.modules.SLModule
    public void HandleCloseCircuit() {
        for (Call call : this.httpCalls.values()) {
            call.cancel();
        }
        this.httpCalls.clear();
        this.httpFetchExecutor.shutdownNow();
        AnimationCache.INSTANCE.getInstance().setAssetResponseCacher(null);
        if (this.userManager != null) {
            this.userManager.getAssetResponseCacher().getRequestSource().detachRequestHandler(this.assetRequestHandler);
        }
        super.HandleCloseCircuit();
    }

    @SLMessageHandler
    public final void HandleTransferInfo(TransferInfo transferInfo) {
        Intrinsics.checkNotNullParameter(transferInfo, "transferInfo");
        Map<UUID, SLTransfer> map = this.activeTransfers;
        UUID uuid = transferInfo.TransferInfoData_Field.TransferID;
        Intrinsics.checkNotNull(uuid);
        SLTransfer transfer = map.get(uuid);
        if (transfer != null) {
            StringCompanionObject stringCompanionObject = StringCompanionObject.INSTANCE;
            String str = String.format("Transfer: Info recd, status %d, size %d", Arrays.copyOf(new Object[]{Integer.valueOf(transferInfo.TransferInfoData_Field.Status), Integer.valueOf(transferInfo.TransferInfoData_Field.Size)}, 2));
            Intrinsics.checkNotNullExpressionValue(str, "format(...)");
            Debug.Log(str);
            transfer.HandleTransferInfo$app_debug(this, transferInfo);
        }
    }

    @SLMessageHandler
    public final void HandleTransferPacket(TransferPacket transferPacket) {
        Intrinsics.checkNotNullParameter(transferPacket, "transferPacket");
        Map<UUID, SLTransfer> map = this.activeTransfers;
        UUID uuid = transferPacket.TransferData_Field.TransferID;
        Intrinsics.checkNotNull(uuid);
        SLTransfer transfer = map.get(uuid);
        if (transfer != null) {
            StringCompanionObject stringCompanionObject = StringCompanionObject.INSTANCE;
            Integer numValueOf = Integer.valueOf(transferPacket.TransferData_Field.Packet);
            Integer numValueOf2 = Integer.valueOf(transferPacket.TransferData_Field.Status);
            byte[] bArr = transferPacket.TransferData_Field.Data;
            Intrinsics.checkNotNull(bArr);
            String str = String.format("Transfer: data recd, packet %d, status %d, size %d.", Arrays.copyOf(new Object[]{numValueOf, numValueOf2, Integer.valueOf(bArr.length)}, 3));
            Intrinsics.checkNotNullExpressionValue(str, "format(...)");
            Debug.Log(str);
            transfer.HandleTransferPacket$app_debug(this, transferPacket);
        }
    }
}
