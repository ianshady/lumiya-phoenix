package com.lumiyaviewer.lumiya.slproto.modules;

import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.SLMessage;
import com.lumiyaviewer.lumiya.slproto.caps.SLCaps;
import com.lumiyaviewer.lumiya.slproto.handler.SLMessageHandler;
import com.lumiyaviewer.lumiya.slproto.https.LLSDXMLRequest;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDException;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDXMLException;
import com.lumiyaviewer.lumiya.slproto.messages.UUIDNameReply;
import com.lumiyaviewer.lumiya.slproto.messages.UUIDNameRequest;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.utils.reqset.RequestListener;
import com.lumiyaviewer.lumiya.utils.reqset.WeakPriorityRequestSet;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.Typography;

/* JADX INFO: compiled from: SLUserNameFetcher.kt */
/* JADX INFO: loaded from: classes20.dex */
@Metadata(d1 = {"\u0000|\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\t\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010 \n\u0000\n\u0002\u0010\b\n\u0002\b\u0003\b\u0016\u0018\u0000 +2\u00020\u00012\u00020\u0002:\u0001+B\u0017\b\u0016\u0012\u0006\u0010\u0003\u001a\u00020\u0004\u0012\u0006\u0010\u0005\u001a\u00020\u0006¢\u0006\u0002\u0010\u0007J\u0006\u0010\u001f\u001a\u00020\fJ\b\u0010 \u001a\u00020!H\u0002J\b\u0010\"\u001a\u00020!H\u0016J\u0010\u0010#\u001a\u00020!2\u0006\u0010$\u001a\u00020%H\u0007J\u0016\u0010&\u001a\b\u0012\u0004\u0012\u00020\u00180'2\u0006\u0010(\u001a\u00020)H\u0002J\b\u0010*\u001a\u00020!H\u0016R\u000e\u0010\b\u001a\u00020\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u000eX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\u0011X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0012\u001a\u00020\u0013X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0014\u001a\u0004\u0018\u00010\u0015X\u0082\u0004¢\u0006\u0002\n\u0000R\u0016\u0010\u0016\u001a\n\u0012\u0004\u0012\u00020\u0018\u0018\u00010\u0017X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0019\u001a\u00020\u001aX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u001b\u001a\u0004\u0018\u00010\u001cX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u001d\u001a\u0004\u0018\u00010\u001eX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006,"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/SLUserNameFetcher;", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLModule;", "Lcom/lumiyaviewer/lumiya/utils/reqset/RequestListener;", "sLAgentCircuit", "Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;", "sLCaps", "Lcom/lumiyaviewer/lumiya/slproto/caps/SLCaps;", "(Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;Lcom/lumiyaviewer/lumiya/slproto/caps/SLCaps;)V", "caps", "hasNamesToFetch", "Ljava/util/concurrent/locks/Condition;", "isWaitingReply", "", "lock", "Ljava/util/concurrent/locks/Lock;", "threadMustExit", "threadRunnable", "Ljava/lang/Runnable;", "udpLock", "", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "userNameRequests", "Lcom/lumiyaviewer/lumiya/utils/reqset/WeakPriorityRequestSet;", "Ljava/util/UUID;", "waitingReplySince", "", "workingThread", "Ljava/lang/Thread;", "xmlReq", "Lcom/lumiyaviewer/lumiya/slproto/https/LLSDXMLRequest;", "FetchSomeNamesOverHTTP", "FetchSomeNamesOverUDP", "", "HandleCloseCircuit", "HandleUUIDNameReply", "uUIDNameReply", "Lcom/lumiyaviewer/lumiya/slproto/messages/UUIDNameReply;", "getUUIDsToFetch", "", "i", "", "onNewRequest", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SLUserNameFetcher extends SLModule implements RequestListener {
    private static final int MAX_BATCH_SIZE = 4;
    private static final long REPLY_TIMEOUT = 10000;
    private final SLCaps caps;
    private final Condition hasNamesToFetch;
    private boolean isWaitingReply;
    private final Lock lock;
    private volatile boolean threadMustExit;
    private final Runnable threadRunnable;
    private final Object udpLock;
    private final UserManager userManager;
    private final WeakPriorityRequestSet<UUID> userNameRequests;
    private long waitingReplySince;
    private final Thread workingThread;
    private final LLSDXMLRequest xmlReq;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public SLUserNameFetcher(SLAgentCircuit sLAgentCircuit, SLCaps sLCaps) {
        super(sLAgentCircuit);
        Intrinsics.checkNotNullParameter(sLAgentCircuit, "sLAgentCircuit");
        Intrinsics.checkNotNullParameter(sLCaps, "sLCaps");
        this.udpLock = new Object();
        this.lock = new ReentrantLock();
        Condition conditionNewCondition = this.lock.newCondition();
        Intrinsics.checkNotNullExpressionValue(conditionNewCondition, "newCondition(...)");
        this.hasNamesToFetch = conditionNewCondition;
        this.threadRunnable = new Runnable() { // from class: com.lumiyaviewer.lumiya.slproto.modules.SLUserNameFetcher$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                SLUserNameFetcher._init_$lambda$0(SLUserNameFetcher.this);
            }
        };
        this.userManager = UserManager.INSTANCE.getUserManager(sLAgentCircuit.getCircuitInfo().agentID);
        this.caps = sLCaps;
        if (sLCaps.getCapability(SLCaps.SLCapability.GetDisplayNames) != null) {
            this.xmlReq = new LLSDXMLRequest();
            this.workingThread = new Thread(this.threadRunnable, "DisplayNameFetcher");
            this.workingThread.start();
        } else {
            this.workingThread = null;
            this.xmlReq = null;
        }
        if (this.userManager == null) {
            this.userNameRequests = null;
        } else {
            this.userNameRequests = this.userManager.getUserNameRequests();
            this.userNameRequests.addListener(this);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void _init_$lambda$0(SLUserNameFetcher this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        while (!this$0.threadMustExit) {
            try {
                while (this$0.FetchSomeNamesOverHTTP()) {
                }
            } catch (IOException | LLSDXMLException e) {
                throw new RuntimeException(e);
            }
            this$0.lock.lock();
            try {
                this$0.hasNamesToFetch.await();
                this$0.lock.unlock();
            } catch (InterruptedException e) {
                this$0.lock.unlock();
                return;
            } catch (Throwable th) {
                this$0.lock.unlock();
                throw th;
            }
        }
    }

    public final boolean FetchSomeNamesOverHTTP() throws IOException, LLSDXMLException {
        LLSDNode lLSDNode;
        StringBuilder sb;
        StringBuilder sbAppend;
        char c;
        List<UUID> uUIDsToFetch = getUUIDsToFetch(4);
        if (uUIDsToFetch.isEmpty()) {
            return false;
        }
        String str = this.caps.getCapability(SLCaps.SLCapability.GetDisplayNames) + '/';
        boolean z = true;
        for (UUID uuid : uUIDsToFetch) {
            StringBuilder sb2 = new StringBuilder();
            if (z) {
                sb = new StringBuilder();
                sbAppend = sb.append(str);
                c = '?';
            } else {
                sb = new StringBuilder();
                sbAppend = sb.append(str);
                c = Typography.amp;
            }
            str = sb2.append(sbAppend.append(c).toString()).append("ids=").append(uuid).toString();
            z = false;
        }
        try {
            LLSDXMLRequest lLSDXMLRequest = this.xmlReq;
            Intrinsics.checkNotNull(lLSDXMLRequest);
            lLSDNode = lLSDXMLRequest.PerformRequest(str, null);
        } catch (LLSDXMLException e) {
            e.printStackTrace();
            lLSDNode = null;
        } catch (IOException e2) {
            e2.printStackTrace();
            lLSDNode = null;
        }
        if (lLSDNode != null) {
            try {
                if (lLSDNode.keyExists("agents")) {
                    LLSDNode byKey = lLSDNode.byKey("agents");
                    int count = byKey.getCount();
                    for (int i = 0; i < count; i++) {
                        LLSDNode byIndex = byKey.byIndex(i);
                        UUID asUUID = byIndex.byKey("id").asUUID();
                        String asString = byIndex.byKey("display_name").asString();
                        String asString2 = byIndex.byKey("username").asString();
                        if (this.userManager != null) {
                            this.userManager.updateUserNames(asUUID, asString2, asString);
                            WeakPriorityRequestSet<UUID> weakPriorityRequestSet = this.userNameRequests;
                            Intrinsics.checkNotNull(weakPriorityRequestSet);
                            weakPriorityRequestSet.completeRequest(asUUID);
                        }
                    }
                }
                if (lLSDNode.keyExists("bad_ids")) {
                    LLSDNode byKey2 = lLSDNode.byKey("bad_ids");
                    int count2 = byKey2.getCount();
                    for (int i2 = 0; i2 < count2; i2++) {
                        UUID fromString = UUID.fromString(byKey2.byIndex(i2).asString());
                        if (this.userManager != null) {
                            UserManager userManager = this.userManager;
                            Intrinsics.checkNotNull(fromString);
                            userManager.setUserBadUUID(fromString);
                            WeakPriorityRequestSet<UUID> weakPriorityRequestSet2 = this.userNameRequests;
                            Intrinsics.checkNotNull(weakPriorityRequestSet2);
                            weakPriorityRequestSet2.completeRequest(fromString);
                        }
                    }
                    return true;
                }
                return true;
            } catch (LLSDException e3) {
                e3.printStackTrace();
                return true;
            }
        }
        return true;
    }

    private final void FetchSomeNamesOverUDP() {
        List<UUID> uUIDsToFetch = getUUIDsToFetch(4);
        if (uUIDsToFetch.isEmpty()) {
            this.isWaitingReply = false;
            return;
        }
        UUIDNameRequest uUIDNameRequest = new UUIDNameRequest();
        for (UUID uuid : uUIDsToFetch) {
            UUIDNameRequest.UUIDNameBlock uUIDNameBlock = new UUIDNameRequest.UUIDNameBlock();
            uUIDNameBlock.ID = uuid;
            uUIDNameRequest.UUIDNameBlock_Fields.add(uUIDNameBlock);
        }
        this.isWaitingReply = true;
        this.waitingReplySince = System.currentTimeMillis();
        uUIDNameRequest.setReliable(true);
        SendMessage(uUIDNameRequest);
    }

    private final List<UUID> getUUIDsToFetch(int i) {
        ArrayList arrayList = new ArrayList(i);
        if (this.userNameRequests != null) {
            while (arrayList.size() < i) {
                UUID request = this.userNameRequests.getRequest();
                UUID it = request;
                if (request == null) {
                    break;
                }
                Intrinsics.checkNotNull(it);
                arrayList.add(it);
            }
        }
        return arrayList;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.modules.SLModule
    public void HandleCloseCircuit() {
        this.threadMustExit = true;
        if (this.xmlReq != null) {
            this.xmlReq.InterruptRequest();
        }
        if (this.workingThread != null) {
            this.workingThread.interrupt();
        }
        if (this.userNameRequests != null) {
            this.userNameRequests.removeListener(this);
        }
    }

    @SLMessageHandler
    public final synchronized void HandleUUIDNameReply(UUIDNameReply uUIDNameReply) {
        Intrinsics.checkNotNullParameter(uUIDNameReply, "uUIDNameReply");
        for (UUIDNameReply.UUIDNameBlock uUIDNameBlock : uUIDNameReply.UUIDNameBlock_Fields) {
            UUID uuid = uUIDNameBlock.ID;
            String str = SLMessage.INSTANCE.stringFromVariableOEM(uUIDNameBlock.FirstName) + ' ' + SLMessage.INSTANCE.stringFromVariableOEM(uUIDNameBlock.LastName);
            if (this.userManager != null) {
                UserManager userManager = this.userManager;
                Intrinsics.checkNotNull(uuid);
                userManager.updateUserNames(uuid, str, str);
                WeakPriorityRequestSet<UUID> weakPriorityRequestSet = this.userNameRequests;
                Intrinsics.checkNotNull(weakPriorityRequestSet);
                weakPriorityRequestSet.completeRequest(uuid);
            }
        }
        synchronized (this.udpLock) {
            this.isWaitingReply = false;
            FetchSomeNamesOverUDP();
            Unit unit = Unit.INSTANCE;
        }
    }

    @Override // com.lumiyaviewer.lumiya.utils.reqset.RequestListener
    public void onNewRequest() {
        if (this.workingThread != null) {
            this.lock.lock();
            try {
                this.hasNamesToFetch.signal();
                return;
            } finally {
                this.lock.unlock();
            }
        }
        synchronized (this.udpLock) {
            if (!this.isWaitingReply || System.currentTimeMillis() > this.waitingReplySince + 10000) {
                FetchSomeNamesOverUDP();
            }
            Unit unit = Unit.INSTANCE;
        }
    }
}
