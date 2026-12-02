package com.lumiyaviewer.lumiya.slproto.chat;

import android.content.Context;
import com.lumiyaviewer.lumiya.dao.ChatMessage;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent;
import com.lumiyaviewer.lumiya.slproto.inventory.SLAssetType;
import com.lumiyaviewer.lumiya.slproto.messages.ImprovedInstantMessage;
import com.lumiyaviewer.lumiya.slproto.users.chatsrc.ChatMessageSource;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SLChatInventoryItemOfferedByGroupNoticeEvent.kt */
/* JADX INFO: loaded from: classes12.dex */
@Metadata(d1 = {"\u0000F\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\u0018\u00002\u00020\u0001B\u0017\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006B/\b\u0016\u0012\u0006\u0010\u0007\u001a\u00020\b\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\t\u001a\u00020\n\u0012\u0006\u0010\u000b\u001a\u00020\f\u0012\u0006\u0010\r\u001a\u00020\u000e¢\u0006\u0002\u0010\u000fJ\b\u0010\u0010\u001a\u00020\u0011H\u0014J\u0018\u0010\u0012\u001a\u00020\f2\u0006\u0010\u0013\u001a\u00020\u00142\u0006\u0010\u0015\u001a\u00020\u0016H\u0016¨\u0006\u0017"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/chat/SLChatInventoryItemOfferedByGroupNoticeEvent;", "Lcom/lumiyaviewer/lumiya/slproto/chat/SLChatInventoryItemOfferedEvent;", "chatMessage", "Lcom/lumiyaviewer/lumiya/dao/ChatMessage;", "uuid", "Ljava/util/UUID;", "(Lcom/lumiyaviewer/lumiya/dao/ChatMessage;Ljava/util/UUID;)V", "chatMessageSource", "Lcom/lumiyaviewer/lumiya/slproto/users/chatsrc/ChatMessageSource;", "improvedInstantMessage", "Lcom/lumiyaviewer/lumiya/slproto/messages/ImprovedInstantMessage;", "str", "", "assetType", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLAssetType;", "(Lcom/lumiyaviewer/lumiya/slproto/users/chatsrc/ChatMessageSource;Ljava/util/UUID;Lcom/lumiyaviewer/lumiya/slproto/messages/ImprovedInstantMessage;Ljava/lang/String;Lcom/lumiyaviewer/lumiya/slproto/inventory/SLAssetType;)V", "getMessageType", "Lcom/lumiyaviewer/lumiya/slproto/chat/generic/SLChatEvent$ChatMessageType;", "getText", "context", "Landroid/content/Context;", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class SLChatInventoryItemOfferedByGroupNoticeEvent extends SLChatInventoryItemOfferedEvent {
    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public SLChatInventoryItemOfferedByGroupNoticeEvent(ChatMessage chatMessage, UUID uuid) {
        super(chatMessage, uuid);
        Intrinsics.checkNotNullParameter(chatMessage, "chatMessage");
        Intrinsics.checkNotNullParameter(uuid, "uuid");
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public SLChatInventoryItemOfferedByGroupNoticeEvent(ChatMessageSource chatMessageSource, UUID uuid, ImprovedInstantMessage improvedInstantMessage, String str, SLAssetType assetType) {
        super(chatMessageSource, uuid, improvedInstantMessage, str, SLChatInventoryItemOfferedEvent.extractItemID(improvedInstantMessage), assetType);
        Intrinsics.checkNotNullParameter(chatMessageSource, "chatMessageSource");
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        Intrinsics.checkNotNullParameter(improvedInstantMessage, "improvedInstantMessage");
        Intrinsics.checkNotNullParameter(str, "str");
        Intrinsics.checkNotNullParameter(assetType, "assetType");
        SLChatInventoryItemOfferedEvent.Companion companion = SLChatInventoryItemOfferedEvent.INSTANCE;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.chat.SLChatInventoryItemOfferedEvent, com.lumiyaviewer.lumiya.slproto.chat.SLChatTextEvent, com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent
    protected SLChatEvent.ChatMessageType getMessageType() {
        return SLChatEvent.ChatMessageType.InventoryItemOfferedByGroupNotice;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.chat.SLChatInventoryItemOfferedEvent, com.lumiyaviewer.lumiya.slproto.chat.SLChatTextEvent, com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent
    public String getText(Context context, UserManager userManager) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        String string = context.getString(R.string.group_notice_attachment_format, getItemName());
        Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
        return string;
    }
}
