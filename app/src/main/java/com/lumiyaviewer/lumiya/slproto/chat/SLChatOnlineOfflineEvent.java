package com.lumiyaviewer.lumiya.slproto.chat;

import android.content.Context;
import com.lumiyaviewer.lumiya.dao.ChatMessage;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent;
import com.lumiyaviewer.lumiya.slproto.users.chatsrc.ChatMessageSource;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SLChatOnlineOfflineEvent.kt */
/* JADX INFO: loaded from: classes12.dex */
@Metadata(d1 = {"\u0000L\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\u0018\u00002\u00020\u0001B\u001f\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007¢\u0006\u0002\u0010\bB\u001f\b\u0016\u0012\u0006\u0010\t\u001a\u00020\n\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007¢\u0006\u0002\u0010\u000bJ\b\u0010\r\u001a\u00020\u000eH\u0014J\u0018\u0010\u000f\u001a\u00020\u00102\u0006\u0010\u0011\u001a\u00020\u00122\u0006\u0010\u0013\u001a\u00020\u0014H\u0014J\b\u0010\u0015\u001a\u00020\u0016H\u0016J\u0010\u0010\u0017\u001a\u00020\u00072\u0006\u0010\u0013\u001a\u00020\u0014H\u0014J\u0010\u0010\u0018\u001a\u00020\u00192\u0006\u0010\u0002\u001a\u00020\u0003H\u0014R\u000e\u0010\f\u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u001a"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/chat/SLChatOnlineOfflineEvent;", "Lcom/lumiyaviewer/lumiya/slproto/chat/generic/SLChatEvent;", "chatMessage", "Lcom/lumiyaviewer/lumiya/dao/ChatMessage;", "uuid", "Ljava/util/UUID;", "z", "", "(Lcom/lumiyaviewer/lumiya/dao/ChatMessage;Ljava/util/UUID;Z)V", "chatMessageSource", "Lcom/lumiyaviewer/lumiya/slproto/users/chatsrc/ChatMessageSource;", "(Lcom/lumiyaviewer/lumiya/slproto/users/chatsrc/ChatMessageSource;Ljava/util/UUID;Z)V", "wentOnline", "getMessageType", "Lcom/lumiyaviewer/lumiya/slproto/chat/generic/SLChatEvent$ChatMessageType;", "getText", "", "context", "Landroid/content/Context;", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "getViewType", "Lcom/lumiyaviewer/lumiya/slproto/chat/generic/SLChatEvent$ChatMessageViewType;", "isActionMessage", "serializeToDatabaseObject", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class SLChatOnlineOfflineEvent extends SLChatEvent {
    private final boolean wentOnline;
    private final boolean opensChatter;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public SLChatOnlineOfflineEvent(ChatMessage chatMessage, UUID uuid, boolean z) {
        super(chatMessage, uuid);
        Intrinsics.checkNotNullParameter(chatMessage, "chatMessage");
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        this.wentOnline = z;
        this.opensChatter = false;
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public SLChatOnlineOfflineEvent(ChatMessageSource chatMessageSource, UUID uuid, boolean z) {
        super(chatMessageSource, uuid);
        Intrinsics.checkNotNullParameter(chatMessageSource, "chatMessageSource");
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        this.wentOnline = z;
        this.opensChatter = false;
    }

    /* BUILD 9.51 (item 3): the send-time offline warning is
     * part of the user's own send, so it opens/keeps the IM
     * exactly like the message echo that follows it --
     * otherwise a not-yet-active IM would reroute the warning
     * to local chat. Presence lines (item 2) use the
     * constructor above and never open anything. */
    public SLChatOnlineOfflineEvent(ChatMessageSource chatMessageSource,
            UUID uuid, boolean z, boolean opensChatter) {
        super(chatMessageSource, uuid);
        Intrinsics.checkNotNullParameter(chatMessageSource, "chatMessageSource");
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        this.wentOnline = z;
        this.opensChatter = opensChatter;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent
    protected SLChatEvent.ChatMessageType getMessageType() {
        return this.wentOnline ? SLChatEvent.ChatMessageType.WentOnline : SLChatEvent.ChatMessageType.WentOffline;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent
    protected String getText(Context context, UserManager userManager) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        String string = context.getString(this.wentOnline ? R.string.went_online : R.string.went_offline);
        Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
        return string;
    }

    /* BUILD 9.51 (items 2-3): a presence line must never
     * create or reactivate a chatter. In local chat it lands
     * as-is; in a friend's IM it is inserted only when that
     * IM is already active, and this closes the race where
     * the IM closes between the active check and the insert
     * (the manager reroutes non-opening events for inactive
     * non-local chatters to local chat). */
    @Override // com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent
    public boolean opensNewChatter() {
        return this.opensChatter;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent
    public SLChatEvent.ChatMessageViewType getViewType() {
        return SLChatEvent.ChatMessageViewType.VIEW_TYPE_NORMAL;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent
    protected boolean isActionMessage(UserManager userManager) {
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        return true;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent
    protected void serializeToDatabaseObject(ChatMessage chatMessage) {
        Intrinsics.checkNotNullParameter(chatMessage, "chatMessage");
        super.serializeToDatabaseObject(chatMessage);
    }
}
