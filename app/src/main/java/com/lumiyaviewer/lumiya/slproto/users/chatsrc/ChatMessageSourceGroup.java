package com.lumiyaviewer.lumiya.slproto.users.chatsrc;

import com.lumiyaviewer.lumiya.dao.ChatMessage;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ChatMessageSourceGroup.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000:\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\b\u0000\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u0010\u0010\t\u001a\u00020\n2\u0006\u0010\u0007\u001a\u00020\bH\u0016J\u0012\u0010\u000b\u001a\u0004\u0018\u00010\u00062\u0006\u0010\f\u001a\u00020\rH\u0016J\b\u0010\u000e\u001a\u00020\u000fH\u0016J\n\u0010\u0010\u001a\u0004\u0018\u00010\bH\u0016J\u0010\u0010\u0011\u001a\u00020\u00122\u0006\u0010\u0002\u001a\u00020\u0003H\u0016R\u0010\u0010\u0005\u001a\u00020\u00068\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0007\u001a\u00020\b8\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\u0013"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/chatsrc/ChatMessageSourceGroup;", "Lcom/lumiyaviewer/lumiya/slproto/users/chatsrc/ChatMessageSource;", "chatMessage", "Lcom/lumiyaviewer/lumiya/dao/ChatMessage;", "(Lcom/lumiyaviewer/lumiya/dao/ChatMessage;)V", "name", "", "uuid", "Ljava/util/UUID;", "getDefaultChatter", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "getSourceName", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "getSourceType", "Lcom/lumiyaviewer/lumiya/slproto/users/chatsrc/ChatMessageSource$ChatMessageSourceType;", "getSourceUUID", "serializeTo", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class ChatMessageSourceGroup extends ChatMessageSource {
    public final String name;
    public final UUID uuid;

    public ChatMessageSourceGroup(ChatMessage chatMessage) {
        Intrinsics.checkNotNullParameter(chatMessage, "chatMessage");
        String senderName = chatMessage.getSenderName();
        Intrinsics.checkNotNull(senderName);
        this.name = senderName;
        UUID senderUUID = chatMessage.getSenderUUID();
        Intrinsics.checkNotNull(senderUUID);
        this.uuid = senderUUID;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.users.chatsrc.ChatMessageSource
    public ChatterID getDefaultChatter(UUID uuid) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        return ChatterID.INSTANCE.getGroupChatterID(uuid, this.uuid);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.users.chatsrc.ChatMessageSource
    public String getSourceName(UserManager userManager) {
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        return this.name;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.users.chatsrc.ChatMessageSource
    public ChatMessageSource.ChatMessageSourceType getSourceType() {
        return ChatMessageSource.ChatMessageSourceType.Group;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.users.chatsrc.ChatMessageSource
    /* JADX INFO: renamed from: getSourceUUID, reason: from getter */
    public UUID getUuid() {
        return this.uuid;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.users.chatsrc.ChatMessageSource
    public void serializeTo(ChatMessage chatMessage) {
        Intrinsics.checkNotNullParameter(chatMessage, "chatMessage");
        super.serializeTo(chatMessage);
        chatMessage.setSenderUUID(this.uuid);
        chatMessage.setSenderName(this.name);
    }
}
