package com.lumiyaviewer.lumiya.slproto.dispnames;

import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.dao.UserName;
import com.lumiyaviewer.lumiya.react.AsyncLimitsRequestHandler;
import com.lumiyaviewer.lumiya.react.RequestHandler;
import com.lumiyaviewer.lumiya.react.RequestQueue;
import com.lumiyaviewer.lumiya.react.ResultHandler;
import com.lumiyaviewer.lumiya.react.SimpleRequestHandler;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.SLMessage;
import com.lumiyaviewer.lumiya.slproto.caps.SLCaps;
import com.lumiyaviewer.lumiya.slproto.handler.SLMessageHandler;
import com.lumiyaviewer.lumiya.slproto.https.LLSDXMLRequest;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDException;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode;
import com.lumiyaviewer.lumiya.slproto.messages.UUIDNameReply;
import com.lumiyaviewer.lumiya.slproto.messages.UUIDNameRequest;
import com.lumiyaviewer.lumiya.slproto.modules.SLModule;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import java.io.IOException;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.Typography;

/* JADX INFO: compiled from: SLDisplayNameFetcher.kt */
/* JADX INFO: loaded from: classes16.dex */
@Metadata(d1 = {"\u0000t\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010#\n\u0002\b\u0002\b\u0016\u0018\u0000 %2\u00020\u0001:\u0001%B\u0017\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006J\b\u0010\u001d\u001a\u00020\u001eH\u0016J\u0010\u0010\u001f\u001a\u00020\u001e2\u0006\u0010 \u001a\u00020!H\u0007J(\u0010\"\u001a\u00020\u001e2\f\u0010#\u001a\b\u0012\u0004\u0012\u00020\r0$2\u0012\u0010\u000e\u001a\u000e\u0012\u0004\u0012\u00020\r\u0012\u0004\u0012\u00020\u00100\u000fR\u0010\u0010\u0007\u001a\u0004\u0018\u00010\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u000b\u001a\b\u0012\u0004\u0012\u00020\r0\fX\u0082\u0004¢\u0006\u0002\n\u0000R\u001c\u0010\u000e\u001a\u0010\u0012\u0004\u0012\u00020\r\u0012\u0004\u0012\u00020\u0010\u0018\u00010\u000fX\u0082\u0004¢\u0006\u0002\n\u0000R\u001c\u0010\u0011\u001a\u0010\u0012\u0004\u0012\u00020\r\u0012\u0004\u0012\u00020\u0010\u0018\u00010\u0012X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0013\u001a\u00020\u0014X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0015\u001a\u00020\u0016X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0017\u001a\u0004\u0018\u00010\u0018X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0019\u001a\u0004\u0018\u00010\u001aX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u001b\u001a\u0004\u0018\u00010\u001cX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006&"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/dispnames/SLDisplayNameFetcher;", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLModule;", "sLAgentCircuit", "Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;", "sLCaps", "Lcom/lumiyaviewer/lumiya/slproto/caps/SLCaps;", "(Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;Lcom/lumiyaviewer/lumiya/slproto/caps/SLCaps;)V", "capsURL", "", "httpThreadRunnable", "Ljava/lang/Runnable;", "requestHandler", "Lcom/lumiyaviewer/lumiya/react/RequestHandler;", "Ljava/util/UUID;", "requestQueue", "Lcom/lumiyaviewer/lumiya/react/RequestQueue;", "Lcom/lumiyaviewer/lumiya/dao/UserName;", "resultHandler", "Lcom/lumiyaviewer/lumiya/react/ResultHandler;", "threadMustExit", "Ljava/util/concurrent/atomic/AtomicBoolean;", "useDisplayNames", "", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "workingThread", "Ljava/lang/Thread;", "xmlReq", "Lcom/lumiyaviewer/lumiya/slproto/https/LLSDXMLRequest;", "HandleCloseCircuit", "", "HandleUUIDNameReply", "uUIDNameReply", "Lcom/lumiyaviewer/lumiya/slproto/messages/UUIDNameReply;", "requestNamesHttp", "set", "", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SLDisplayNameFetcher extends SLModule {
    private static final int MAX_BATCH_SIZE = 4;
    private final String capsURL;
    private final Runnable httpThreadRunnable;
    private final RequestHandler<UUID> requestHandler;
    private final RequestQueue<UUID, UserName> requestQueue;
    private final ResultHandler<UUID, UserName> resultHandler;
    private final AtomicBoolean threadMustExit;
    private final boolean useDisplayNames;
    private final UserManager userManager;
    private final Thread workingThread;
    private final LLSDXMLRequest xmlReq;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public SLDisplayNameFetcher(SLAgentCircuit sLAgentCircuit, SLCaps sLCaps) {
        super(sLAgentCircuit);
        Intrinsics.checkNotNullParameter(sLAgentCircuit, "sLAgentCircuit");
        Intrinsics.checkNotNullParameter(sLCaps, "sLCaps");
        this.threadMustExit = new AtomicBoolean(false);
        this.userManager = UserManager.INSTANCE.getUserManager(sLAgentCircuit.getCircuitInfo().agentID);
        this.requestQueue = this.userManager != null ? this.userManager.getUserNameRequestQueue() : null;
        this.requestHandler = new AsyncLimitsRequestHandler(getAgentCircuit(), new SimpleRequestHandler<UUID>() { // from class: com.lumiyaviewer.lumiya.slproto.dispnames.SLDisplayNameFetcher.1
            @Override // com.lumiyaviewer.lumiya.react.RequestHandler
            public void onRequest(UUID uuid) {
                Intrinsics.checkNotNullParameter(uuid, "uuid");
                UUIDNameRequest uUIDNameRequest = new UUIDNameRequest();
                UUIDNameRequest.UUIDNameBlock uUIDNameBlock = new UUIDNameRequest.UUIDNameBlock();
                uUIDNameBlock.ID = uuid;
                uUIDNameRequest.UUIDNameBlock_Fields.add(uUIDNameBlock);
                while (uUIDNameRequest.UUIDNameBlock_Fields.size() < 4 && SLDisplayNameFetcher.this.requestQueue != null) {
                    RequestQueue requestQueue = SLDisplayNameFetcher.this.requestQueue;
                    Intrinsics.checkNotNull(requestQueue);
                    if (requestQueue.getNextRequest() == null) {
                        break;
                    }
                    UUIDNameRequest.UUIDNameBlock uUIDNameBlock2 = new UUIDNameRequest.UUIDNameBlock();
                    uUIDNameBlock2.ID = uuid;
                    uUIDNameRequest.UUIDNameBlock_Fields.add(uUIDNameBlock2);
                }
                uUIDNameRequest.setReliable(true);
                SLDisplayNameFetcher.this.SendMessage(uUIDNameRequest);
            }
        }, false, 3, 15000L);
        this.httpThreadRunnable = new Runnable() { // from class: com.lumiyaviewer.lumiya.slproto.dispnames.SLDisplayNameFetcher$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                SLDisplayNameFetcher._init_$lambda$1(SLDisplayNameFetcher.this);
            }
        };
        if (sLCaps.getCapability(SLCaps.SLCapability.GetDisplayNames) == null) {
            this.capsURL = null;
            this.workingThread = null;
            this.xmlReq = null;
            this.useDisplayNames = false;
            this.resultHandler = this.requestQueue != null ? this.requestQueue.attachRequestHandler(this.requestHandler) : null;
            return;
        }
        this.capsURL = sLCaps.getCapability(SLCaps.SLCapability.GetDisplayNames);
        this.useDisplayNames = true;
        this.resultHandler = this.requestQueue != null ? this.requestQueue.getResultHandler() : null;
        this.xmlReq = new LLSDXMLRequest();
        this.workingThread = new Thread(this.httpThreadRunnable, "DisplayNameFetcher");
        this.workingThread.start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Multi-variable type inference failed */
    public static final void _init_$lambda$1(SLDisplayNameFetcher this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        UserManager userManager = this$0.userManager;
        Intrinsics.checkNotNull(userManager);
        RequestQueue userNameRequestQueue = userManager.getUserNameRequestQueue();
        HashSet hashSet = new HashSet();
        while (!this$0.threadMustExit.get()) {
            hashSet.clear();
            try {
                Object objWaitForRequest = userNameRequestQueue.waitForRequest();
                Intrinsics.checkNotNull(objWaitForRequest);
                hashSet.add(objWaitForRequest);
                while (hashSet.size() < 4) {
                    Object nextRequest = userNameRequestQueue.getNextRequest();
                    UUID it = (UUID) nextRequest;
                    if (nextRequest == null) {
                        break;
                    }
                    Intrinsics.checkNotNull(it);
                    hashSet.add(it);
                }
                this$0.requestNamesHttp(hashSet, userNameRequestQueue);
                Iterator it2 = hashSet.iterator();
                Intrinsics.checkNotNullExpressionValue(it2, "iterator(...)");
                while (it2.hasNext()) {
                    Object next = it2.next();
                    Intrinsics.checkNotNullExpressionValue(next, "next(...)");
                    userNameRequestQueue.returnRequest(next);
                }
                hashSet.clear();
            } catch (InterruptedException e) {
                Debug.Warning(e);
            }
        }
        Iterator it3 = hashSet.iterator();
        Intrinsics.checkNotNullExpressionValue(it3, "iterator(...)");
        while (it3.hasNext()) {
            Object next2 = it3.next();
            Intrinsics.checkNotNullExpressionValue(next2, "next(...)");
            userNameRequestQueue.returnRequest(next2);
        }
    }

    public final void requestNamesHttp(Set<UUID> set, RequestQueue<UUID, UserName> requestQueue) {
        Intrinsics.checkNotNullParameter(set, "set");
        Intrinsics.checkNotNullParameter(requestQueue, "requestQueue");
        StringBuilder append = new StringBuilder(this.capsURL).append('/');
        boolean z = true;
        for (UUID uuid : set) {
            Debug.Printf("UserName: Requesting name for %s over HTTP", uuid);
            if (z) {
                append.append('?');
            } else {
                append.append(Typography.amp);
            }
            append.append("ids=").append(uuid.toString());
            z = false;
        }
        try {
            LLSDXMLRequest lLSDXMLRequest = this.xmlReq;
            Intrinsics.checkNotNull(lLSDXMLRequest);
            String string = append.toString();
            Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
            LLSDNode performRequest = lLSDXMLRequest.PerformRequest(string, null);
            if (performRequest.keyExists("agents")) {
                LLSDNode byKey = performRequest.byKey("agents");
                int count = byKey.getCount();
                for (int i = 0; i < count; i++) {
                    LLSDNode byIndex = byKey.byIndex(i);
                    UUID asUUID = byIndex.byKey("id").asUUID();
                    UserName userName = new UserName(asUUID, byIndex.byKey("username").asString(), byIndex.byKey("display_name").asString(), false);
                    if (this.resultHandler != null) {
                        this.resultHandler.onResultData(asUUID, userName);
                    }
                    set.remove(asUUID);
                }
            }
            if (performRequest.keyExists("bad_ids")) {
                LLSDNode byKey2 = performRequest.byKey("bad_ids");
                int count2 = byKey2.getCount();
                for (int i2 = 0; i2 < count2; i2++) {
                    UUID fromString = UUID.fromString(byKey2.byIndex(i2).asString());
                    UserName userName2 = new UserName(fromString, null, null, true);
                    if (this.resultHandler != null) {
                        ResultHandler<UUID, UserName> resultHandler = this.resultHandler;
                        Intrinsics.checkNotNull(fromString);
                        resultHandler.onResultData(fromString, userName2);
                    }
                    set.remove(fromString);
                }
            }
        } catch (LLSDException e) {
            e.printStackTrace();
        } catch (IOException e2) {
            e2.printStackTrace();
        }
    }

    @Override // com.lumiyaviewer.lumiya.slproto.modules.SLModule
    public void HandleCloseCircuit() {
        this.threadMustExit.set(true);
        if (this.xmlReq != null) {
            this.xmlReq.InterruptRequest();
        }
        if (this.workingThread != null) {
            this.workingThread.interrupt();
        }
        if (this.requestQueue != null) {
            this.requestQueue.detachRequestHandler(this.requestHandler);
        }
    }

    @SLMessageHandler
    public final void HandleUUIDNameReply(UUIDNameReply uUIDNameReply) {
        Intrinsics.checkNotNullParameter(uUIDNameReply, "uUIDNameReply");
        for (UUIDNameReply.UUIDNameBlock uUIDNameBlock : uUIDNameReply.UUIDNameBlock_Fields) {
            UUID uuid = uUIDNameBlock.ID;
            String str = SLMessage.INSTANCE.stringFromVariableOEM(uUIDNameBlock.FirstName) + ' ' + SLMessage.INSTANCE.stringFromVariableOEM(uUIDNameBlock.LastName);
            UserName userName = new UserName(uuid, str, str, false);
            if (this.resultHandler != null) {
                ResultHandler<UUID, UserName> resultHandler = this.resultHandler;
                Intrinsics.checkNotNull(uuid);
                resultHandler.onResultData(uuid, userName);
            }
        }
    }
}
