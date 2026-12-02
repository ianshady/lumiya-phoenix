package com.lumiyaviewer.lumiya.slproto.users.manager;

import com.google.common.collect.ImmutableList;
import com.lumiyaviewer.lumiya.react.SimpleRequestHandler;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.SLGridConnection;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectInfo;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ObjectsManager.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000\u0017\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002*\u0001\u0000\b\n\u0018\u00002\b\u0012\u0004\u0012\u00020\u00020\u0001J\u0010\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u0002H\u0016¨\u0006\u0006"}, d2 = {"com/lumiyaviewer/lumiya/slproto/users/manager/ObjectsManager$touchableObjectsRequestHandler$1", "Lcom/lumiyaviewer/lumiya/react/SimpleRequestHandler;", "Ljava/util/UUID;", "onRequest", "", "key", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class ObjectsManager$touchableObjectsRequestHandler$1 extends SimpleRequestHandler<UUID> {
    final /* synthetic */ ObjectsManager this$0;

    ObjectsManager$touchableObjectsRequestHandler$1(ObjectsManager $receiver) {
        this.this$0 = $receiver;
    }

    @Override // com.lumiyaviewer.lumiya.react.RequestHandler
    public void onRequest(final UUID key) {
        Intrinsics.checkNotNullParameter(key, "key");
        final SLAgentCircuit activeAgentCircuit = this.this$0.userManager.getActiveAgentCircuit();
        if (activeAgentCircuit != null) {
            final ObjectsManager objectsManager = this.this$0;
            activeAgentCircuit.execute(new Runnable() { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.ObjectsManager$touchableObjectsRequestHandler$1$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    ObjectsManager$touchableObjectsRequestHandler$1.onRequest$lambda$0(activeAgentCircuit, key, objectsManager);
                }
            });
        } else {
            this.this$0.touchableObjectsPool.onResultError(key, new SLGridConnection.NotConnectedException());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onRequest$lambda$0(SLAgentCircuit $activeAgentCircuit, UUID key, ObjectsManager this$0) {
        Intrinsics.checkNotNullParameter(key, "$key");
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        ImmutableList<SLObjectInfo> userTouchableObjects = $activeAgentCircuit.getGridConnection().parcelInfo.getUserTouchableObjects($activeAgentCircuit, key);
        if (userTouchableObjects != null) {
            this$0.touchableObjectsPool.onResultData(key, userTouchableObjects);
        } else {
            this$0.touchableObjectsPool.onResultError(key, new ObjectsManager.ObjectDoesNotExistException(key));
        }
    }
}
