package com.lumiyaviewer.lumiya.dao;

import java.util.UUID;
import kotlin.Metadata;

/* JADX INFO: compiled from: Chatter.kt */
/* JADX INFO: loaded from: classes18.dex */
@Metadata(d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\t\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b \u0018\u00002\u00020\u0001B\u0007\b\u0016¢\u0006\u0002\u0010\u0002B\u0011\b\u0016\u0012\b\u0010\u0003\u001a\u0004\u0018\u00010\u0004¢\u0006\u0002\u0010\u0005BO\b\u0016\u0012\b\u0010\u0003\u001a\u0004\u0018\u00010\u0004\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u0012\b\u0010\b\u001a\u0004\u0018\u00010\t\u0012\u0006\u0010\n\u001a\u00020\u000b\u0012\u0006\u0010\f\u001a\u00020\u000b\u0012\u0006\u0010\r\u001a\u00020\u0007\u0012\b\u0010\u000e\u001a\u0004\u0018\u00010\u0004\u0012\b\u0010\u000f\u001a\u0004\u0018\u00010\t¢\u0006\u0002\u0010\u0010J\u0006\u0010)\u001a\u00020\u000bJ\u0006\u0010*\u001a\u00020\u000bR\u001c\u0010\n\u001a\u00020\u000b8GX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0011\u0010\u0012\"\u0004\b\u0013\u0010\u0014R\u001e\u0010\u0003\u001a\u0004\u0018\u00010\u0004X\u0086\u000e¢\u0006\u0010\n\u0002\u0010\u0018\u001a\u0004\b\u0015\u0010\u0016\"\u0004\b\u0017\u0010\u0005R\u001e\u0010\u000e\u001a\u0004\u0018\u00010\u0004X\u0086\u000e¢\u0006\u0010\n\u0002\u0010\u0018\u001a\u0004\b\u0019\u0010\u0016\"\u0004\b\u001a\u0010\u0005R\u001c\u0010\u000f\u001a\u0004\u0018\u00010\tX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u001b\u0010\u001c\"\u0004\b\u001d\u0010\u001eR\u001c\u0010\f\u001a\u00020\u000b8GX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u001f\u0010\u0012\"\u0004\b \u0010\u0014R\u001a\u0010\u0006\u001a\u00020\u0007X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b!\u0010\"\"\u0004\b#\u0010$R\u001a\u0010\r\u001a\u00020\u0007X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b%\u0010\"\"\u0004\b&\u0010$R\u001c\u0010\b\u001a\u0004\u0018\u00010\tX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b'\u0010\u001c\"\u0004\b(\u0010\u001e¨\u0006+"}, d2 = {"Lcom/lumiyaviewer/lumiya/dao/Chatter;", "", "()V", "id", "", "(Ljava/lang/Long;)V", "type", "", "uuid", "Ljava/util/UUID;", "active", "", "muted", "unreadCount", "lastMessageID", "lastSessionID", "(Ljava/lang/Long;ILjava/util/UUID;ZZILjava/lang/Long;Ljava/util/UUID;)V", "getActiveField", "()Z", "setActive", "(Z)V", "getId", "()Ljava/lang/Long;", "setId", "Ljava/lang/Long;", "getLastMessageID", "setLastMessageID", "getLastSessionID", "()Ljava/util/UUID;", "setLastSessionID", "(Ljava/util/UUID;)V", "getMutedField", "setMuted", "getType", "()I", "setType", "(I)V", "getUnreadCount", "setUnreadCount", "getUuid", "setUuid", "getActive", "getMuted", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class Chatter {
    private boolean active;
    private Long id;
    private Long lastMessageID;
    private UUID lastSessionID;
    private boolean muted;
    private int type;
    private int unreadCount;
    private UUID uuid;

    public final Long getId() {
        return this.id;
    }

    public final void setId(Long l) {
        this.id = l;
    }

    public final int getType() {
        return this.type;
    }

    public final void setType(int i) {
        this.type = i;
    }

    public final UUID getUuid() {
        return this.uuid;
    }

    public final void setUuid(UUID uuid) {
        this.uuid = uuid;
    }

    public final boolean getActiveField() {
        return this.active;
    }

    public final void setActive(boolean z) {
        this.active = z;
    }

    public final boolean getMutedField() {
        return this.muted;
    }

    public final void setMuted(boolean z) {
        this.muted = z;
    }

    public final int getUnreadCount() {
        return this.unreadCount;
    }

    public final void setUnreadCount(int i) {
        this.unreadCount = i;
    }

    public final Long getLastMessageID() {
        return this.lastMessageID;
    }

    public final void setLastMessageID(Long l) {
        this.lastMessageID = l;
    }

    public final UUID getLastSessionID() {
        return this.lastSessionID;
    }

    public final void setLastSessionID(UUID uuid) {
        this.lastSessionID = uuid;
    }

    public Chatter() {
    }

    public Chatter(Long id) {
        this.id = id;
    }

    public Chatter(Long id, int type, UUID uuid, boolean active, boolean muted, int unreadCount, Long lastMessageID, UUID lastSessionID) {
        this.id = id;
        this.type = type;
        this.uuid = uuid;
        this.active = active;
        this.muted = muted;
        this.unreadCount = unreadCount;
        this.lastMessageID = lastMessageID;
        this.lastSessionID = lastSessionID;
    }

    public final boolean getActive() {
        return this.active;
    }

    public final boolean getMuted() {
        return this.muted;
    }
}
