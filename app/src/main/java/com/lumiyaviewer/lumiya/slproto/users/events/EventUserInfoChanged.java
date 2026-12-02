package com.lumiyaviewer.lumiya.slproto.users.events;

import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: EventUserInfoChanged.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000\"\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0003\u0018\u0000 \u000b2\u00020\u0001:\u0001\u000bB\u001d\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0006¢\u0006\u0002\u0010\u0007J\u0006\u0010\b\u001a\u00020\tJ\u0006\u0010\n\u001a\u00020\tR\u0010\u0010\u0002\u001a\u00020\u00038\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0005\u001a\u00020\u00068\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0004\u001a\u00020\u00038\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\f"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/events/EventUserInfoChanged;", "", "agentUUID", "Ljava/util/UUID;", "userUUID", "changedMask", "", "(Ljava/util/UUID;Ljava/util/UUID;I)V", "isNameChanged", "", "isProfileChanged", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class EventUserInfoChanged {
    public static final int CHANGED_NAME = 2;
    public static final int CHANGED_PROFILE = 4;
    public final UUID agentUUID;
    public final int changedMask;
    public final UUID userUUID;

    public EventUserInfoChanged(UUID agentUUID, UUID userUUID, int changedMask) {
        Intrinsics.checkNotNullParameter(agentUUID, "agentUUID");
        Intrinsics.checkNotNullParameter(userUUID, "userUUID");
        this.agentUUID = agentUUID;
        this.userUUID = userUUID;
        this.changedMask = changedMask;
    }

    public final boolean isNameChanged() {
        return (this.changedMask & 2) != 0;
    }

    public final boolean isProfileChanged() {
        return (this.changedMask & 4) != 0;
    }
}
