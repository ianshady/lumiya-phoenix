package com.lumiyaviewer.lumiya.slproto.users.manager;

import com.lumiyaviewer.lumiya.render.tex.AutoValue_DrawableTextureParams;
import com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: AutoValue_UnreadMessageInfo.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000,\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\u0018\u00002\u00020\u0001B\u0017\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\b\u0010\u0004\u001a\u0004\u0018\u00010\u0005¢\u0006\u0002\u0010\u0006J\u0013\u0010\u0007\u001a\u00020\b2\b\u0010\t\u001a\u0004\u0018\u00010\nH\u0096\u0002J\b\u0010\u000b\u001a\u00020\u0003H\u0016J\n\u0010\u0004\u001a\u0004\u0018\u00010\u0005H\u0016J\b\u0010\f\u001a\u00020\rH\u0016J\b\u0010\u0002\u001a\u00020\u0003H\u0016R\u0010\u0010\u0004\u001a\u0004\u0018\u00010\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u000e"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/AutoValue_UnreadMessageInfo;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UnreadMessageInfo;", "unreadCount", "", "lastMessage", "Lcom/lumiyaviewer/lumiya/slproto/chat/generic/SLChatEvent;", "(ILcom/lumiyaviewer/lumiya/slproto/chat/generic/SLChatEvent;)V", "equals", "", "other", "", "hashCode", "toString", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class AutoValue_UnreadMessageInfo extends UnreadMessageInfo {
    private final SLChatEvent lastMessage;
    private final int unreadCount;

    public AutoValue_UnreadMessageInfo(int unreadCount, SLChatEvent lastMessage) {
        this.unreadCount = unreadCount;
        this.lastMessage = lastMessage;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.users.manager.UnreadMessageInfo
    /* JADX INFO: renamed from: lastMessage, reason: from getter */
    public SLChatEvent getLastMessage() {
        return this.lastMessage;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.users.manager.UnreadMessageInfo
    /* JADX INFO: renamed from: unreadCount, reason: from getter */
    public int getUnreadCount() {
        return this.unreadCount;
    }

    public boolean equals(Object other) {
        if (other == this) {
            return true;
        }
        if (other instanceof UnreadMessageInfo) {
            return this.unreadCount == ((UnreadMessageInfo) other).getUnreadCount() && Intrinsics.areEqual(this.lastMessage, ((UnreadMessageInfo) other).getLastMessage());
        }
        return false;
    }

    public int hashCode() {
        SLChatEvent sLChatEvent = this.lastMessage;
        return (sLChatEvent != null ? sLChatEvent.hashCode() : 0) ^ ((this.unreadCount ^ AutoValue_DrawableTextureParams.HASH_SEED) * AutoValue_DrawableTextureParams.HASH_SEED);
    }

    public String toString() {
        return "UnreadMessageInfo{unreadCount=" + this.unreadCount + ", lastMessage=" + this.lastMessage + '}';
    }
}
