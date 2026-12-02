package com.lumiyaviewer.lumiya.slproto.users.chatsrc;

import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ChatMessageSourceSystem.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000,\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0000\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002J\u0010\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u0006H\u0016J\u0012\u0010\u0007\u001a\u0004\u0018\u00010\b2\u0006\u0010\t\u001a\u00020\nH\u0016J\b\u0010\u000b\u001a\u00020\fH\u0016J\n\u0010\r\u001a\u0004\u0018\u00010\u0006H\u0016¨\u0006\u000e"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/chatsrc/ChatMessageSourceSystem;", "Lcom/lumiyaviewer/lumiya/slproto/users/chatsrc/ChatMessageSource;", "()V", "getDefaultChatter", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "uuid", "Ljava/util/UUID;", "getSourceName", "", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "getSourceType", "Lcom/lumiyaviewer/lumiya/slproto/users/chatsrc/ChatMessageSource$ChatMessageSourceType;", "getSourceUUID", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class ChatMessageSourceSystem extends ChatMessageSource {
    @Override // com.lumiyaviewer.lumiya.slproto.users.chatsrc.ChatMessageSource
    public ChatterID getDefaultChatter(UUID uuid) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        return ChatterID.INSTANCE.getLocalChatterID(uuid);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.users.chatsrc.ChatMessageSource
    public String getSourceName(UserManager userManager) {
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        return null;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.users.chatsrc.ChatMessageSource
    public ChatMessageSource.ChatMessageSourceType getSourceType() {
        return ChatMessageSource.ChatMessageSourceType.System;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.users.chatsrc.ChatMessageSource
    /* JADX INFO: renamed from: getSourceUUID */
    public UUID getUuid() {
        return null;
    }
}
