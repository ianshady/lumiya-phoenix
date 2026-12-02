package com.lumiyaviewer.lumiya.dao;

import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;

/* JADX INFO: compiled from: Friend.kt */
/* JADX INFO: loaded from: classes18.dex */
@Metadata(d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\r\u0018\u0000 \u00142\u00020\u0001:\u0001\u0014B1\b\u0007\u0012\n\b\u0002\u0010\u0002\u001a\u0004\u0018\u00010\u0003\u0012\b\b\u0002\u0010\u0004\u001a\u00020\u0005\u0012\b\b\u0002\u0010\u0006\u001a\u00020\u0005\u0012\b\b\u0002\u0010\u0007\u001a\u00020\b¢\u0006\u0002\u0010\tR\u0012\u0010\u0007\u001a\u00020\b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\u0004\u001a\u00020\u0005X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\n\u0010\u000b\"\u0004\b\f\u0010\rR\u001a\u0010\u0006\u001a\u00020\u0005X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u000e\u0010\u000b\"\u0004\b\u000f\u0010\rR\u001c\u0010\u0002\u001a\u0004\u0018\u00010\u0003X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0010\u0010\u0011\"\u0004\b\u0012\u0010\u0013¨\u0006\u0015"}, d2 = {"Lcom/lumiyaviewer/lumiya/dao/Friend;", "", "uuid", "Ljava/util/UUID;", "rightsGiven", "", "rightsHas", "isOnline", "", "(Ljava/util/UUID;IIZ)V", "getRightsGiven", "()I", "setRightsGiven", "(I)V", "getRightsHas", "setRightsHas", "getUuid", "()Ljava/util/UUID;", "setUuid", "(Ljava/util/UUID;)V", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class Friend {
    public static final int GRANT_MAP_LOCATION = 2;
    public static final int GRANT_MODIFY_OBJECTS = 4;
    public static final int GRANT_ONLINE_STATUS = 1;
    public boolean isOnline;
    private int rightsGiven;
    private int rightsHas;
    private UUID uuid;

    public Friend() {
        this(null, 0, 0, false, 15, null);
    }

    public Friend(UUID uuid) {
        this(uuid, 0, 0, false, 14, null);
    }

    public Friend(UUID uuid, int i) {
        this(uuid, i, 0, false, 12, null);
    }

    public Friend(UUID uuid, int i, int i2) {
        this(uuid, i, i2, false, 8, null);
    }

    public Friend(UUID uuid, int rightsGiven, int rightsHas, boolean isOnline) {
        this.uuid = uuid;
        this.rightsGiven = rightsGiven;
        this.rightsHas = rightsHas;
        this.isOnline = isOnline;
    }

    public /* synthetic */ Friend(UUID uuid, int i, int i2, boolean z, int i3, DefaultConstructorMarker defaultConstructorMarker) {
        this((i3 & 1) != 0 ? null : uuid, (i3 & 2) != 0 ? 0 : i, (i3 & 4) != 0 ? 0 : i2, (i3 & 8) != 0 ? false : z);
    }

    public final UUID getUuid() {
        return this.uuid;
    }

    public final void setUuid(UUID uuid) {
        this.uuid = uuid;
    }

    public final int getRightsGiven() {
        return this.rightsGiven;
    }

    public final void setRightsGiven(int i) {
        this.rightsGiven = i;
    }

    public final int getRightsHas() {
        return this.rightsHas;
    }

    public final void setRightsHas(int i) {
        this.rightsHas = i;
    }
}
