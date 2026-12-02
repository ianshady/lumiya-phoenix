package com.lumiyaviewer.lumiya.slproto.users.manager;

import com.lumiyaviewer.lumiya.react.SimpleRequestHandler;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.SLGridConnection;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectProfileData;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ObjectsManager.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000\u0017\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002*\u0001\u0000\b\n\u0018\u00002\b\u0012\u0004\u0012\u00020\u00020\u0001J\u0010\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u0002H\u0016¨\u0006\u0006"}, d2 = {"com/lumiyaviewer/lumiya/slproto/users/manager/ObjectsManager$objectProfileRequestHandler$1", "Lcom/lumiyaviewer/lumiya/react/SimpleRequestHandler;", "", "onRequest", "", "key", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class ObjectsManager$objectProfileRequestHandler$1 extends SimpleRequestHandler<Integer> {
    final /* synthetic */ ObjectsManager this$0;

    ObjectsManager$objectProfileRequestHandler$1(ObjectsManager $receiver) {
        this.this$0 = $receiver;
    }

    @Override // com.lumiyaviewer.lumiya.react.RequestHandler
    public void onRequest(final Integer key) {
        final SLAgentCircuit activeAgentCircuit = this.this$0.userManager.getActiveAgentCircuit();
        if (activeAgentCircuit != null) {
            final ObjectsManager objectsManager = this.this$0;
            activeAgentCircuit.execute(new Runnable() { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.ObjectsManager$objectProfileRequestHandler$1$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    ObjectsManager$objectProfileRequestHandler$1.onRequest$lambda$0(activeAgentCircuit, key, objectsManager);
                }
            });
        } else {
            this.this$0.objectProfilePool.onResultError(Integer.valueOf(key), new SLGridConnection.NotConnectedException());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onRequest$lambda$0(SLAgentCircuit $activeAgentCircuit, int $key, ObjectsManager this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        SLObjectProfileData objectProfile = $activeAgentCircuit.getObjectProfile($key);
        if (objectProfile != null) {
            this$0.objectProfilePool.onResultData(Integer.valueOf($key), objectProfile);
        } else {
            this$0.objectProfilePool.onResultError(Integer.valueOf($key), new ObjectsManager.ObjectDoesNotExistException($key));
        }
    }
}
