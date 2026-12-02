package com.lumiyaviewer.lumiya.slproto.users.chatsrc;

import com.lumiyaviewer.lumiya.GlobalOptions;
import com.lumiyaviewer.lumiya.dao.ChatMessage;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ChatMessageSourceUser.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000@\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0004\b\u0016\u0018\u00002\u00020\u0001B\u000f\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004B\u000f\b\u0016\u0012\u0006\u0010\u0005\u001a\u00020\u0006¢\u0006\u0002\u0010\u0007J\u0010\u0010\u000b\u001a\u00020\f2\u0006\u0010\u0005\u001a\u00020\u0006H\u0016J\u0012\u0010\r\u001a\u0004\u0018\u00010\t2\u0006\u0010\u000e\u001a\u00020\u000fH\u0016J\b\u0010\u0010\u001a\u00020\u0011H\u0016J\n\u0010\u0012\u001a\u0004\u0018\u00010\u0006H\u0016J\u0010\u0010\u0013\u001a\u00020\u00142\u0006\u0010\u0002\u001a\u00020\u0003H\u0016J\u0010\u0010\u0015\u001a\u00020\u00142\b\u0010\u0016\u001a\u0004\u0018\u00010\tJ\u0010\u0010\u0017\u001a\u00020\u00142\b\u0010\u0016\u001a\u0004\u0018\u00010\tR\u0010\u0010\b\u001a\u0004\u0018\u00010\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\n\u001a\u0004\u0018\u00010\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0005\u001a\u00020\u00068\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\u0018"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/chatsrc/ChatMessageSourceUser;", "Lcom/lumiyaviewer/lumiya/slproto/users/chatsrc/ChatMessageSource;", "chatMessage", "Lcom/lumiyaviewer/lumiya/dao/ChatMessage;", "(Lcom/lumiyaviewer/lumiya/dao/ChatMessage;)V", "uuid", "Ljava/util/UUID;", "(Ljava/util/UUID;)V", "displayName", "", "legacyName", "getDefaultChatter", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "getSourceName", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "getSourceType", "Lcom/lumiyaviewer/lumiya/slproto/users/chatsrc/ChatMessageSource$ChatMessageSourceType;", "getSourceUUID", "serializeTo", "", "setDisplayName", "str", "setLegacyName", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class ChatMessageSourceUser extends ChatMessageSource {
    private String displayName;
    private String legacyName;
    public final UUID uuid;

    public ChatMessageSourceUser(ChatMessage chatMessage) {
        Intrinsics.checkNotNullParameter(chatMessage, "chatMessage");
        UUID senderUUID = chatMessage.getSenderUUID();
        Intrinsics.checkNotNull(senderUUID);
        this.uuid = senderUUID;
        this.displayName = chatMessage.getSenderName();
        this.legacyName = chatMessage.getSenderLegacyName();
    }

    public ChatMessageSourceUser(UUID uuid) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        this.uuid = uuid;
        this.displayName = null;
        this.legacyName = null;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.users.chatsrc.ChatMessageSource
    public ChatterID getDefaultChatter(UUID uuid) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        return ChatterID.INSTANCE.getUserChatterID(uuid, this.uuid);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.users.chatsrc.ChatMessageSource
    public String getSourceName(UserManager userManager) {
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        if (GlobalOptions.INSTANCE.getInstance().getLegacyUserNames()) {
            return this.legacyName;
        }
        return this.displayName;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.users.chatsrc.ChatMessageSource
    public ChatMessageSource.ChatMessageSourceType getSourceType() {
        return ChatMessageSource.ChatMessageSourceType.User;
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
        chatMessage.setSenderName(this.displayName);
        chatMessage.setSenderLegacyName(this.legacyName);
    }

    public final void setDisplayName(String str) {
        this.displayName = str;
    }

    public final void setLegacyName(String str) {
        this.legacyName = str;
    }
}
