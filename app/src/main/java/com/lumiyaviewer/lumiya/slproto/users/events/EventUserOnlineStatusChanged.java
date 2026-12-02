package com.lumiyaviewer.lumiya.slproto.users.events;

import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: EventUserOnlineStatusChanged.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000\u001a\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0002\b\u0016\u0018\u00002\u00020\u0001B\u001d\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0006¢\u0006\u0002\u0010\u0007R\u0010\u0010\u0002\u001a\u00020\u00038\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0005\u001a\u00020\u00068\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0004\u001a\u00020\u00038\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\b"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/events/EventUserOnlineStatusChanged;", "", "agentUUID", "Ljava/util/UUID;", "userUUID", "isOnline", "", "(Ljava/util/UUID;Ljava/util/UUID;Z)V", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class EventUserOnlineStatusChanged {
    public final UUID agentUUID;
    public final boolean isOnline;
    public final UUID userUUID;

    public EventUserOnlineStatusChanged(UUID agentUUID, UUID userUUID, boolean isOnline) {
        Intrinsics.checkNotNullParameter(agentUUID, "agentUUID");
        Intrinsics.checkNotNullParameter(userUUID, "userUUID");
        this.agentUUID = agentUUID;
        this.userUUID = userUUID;
        this.isOnline = isOnline;
    }
}
