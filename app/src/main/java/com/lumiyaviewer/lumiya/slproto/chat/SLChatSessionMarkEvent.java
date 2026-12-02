package com.lumiyaviewer.lumiya.slproto.chat;

import android.content.Context;
import com.lumiyaviewer.lumiya.dao.ChatMessage;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent;
import com.lumiyaviewer.lumiya.slproto.users.chatsrc.ChatMessageSource;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import java.text.DateFormat;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SLChatSessionMarkEvent.kt */
/* JADX INFO: loaded from: classes12.dex */
@Metadata(d1 = {"\u0000T\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\b\u0016\u0018\u00002\u00020\u0001:\u0001\u001bB\u0017\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006B)\b\u0016\u0012\u0006\u0010\u0007\u001a\u00020\b\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\t\u001a\u00020\n\u0012\b\u0010\u000b\u001a\u0004\u0018\u00010\f¢\u0006\u0002\u0010\rJ\b\u0010\u000e\u001a\u00020\u000fH\u0014J\u0018\u0010\u0010\u001a\u00020\f2\u0006\u0010\u0011\u001a\u00020\u00122\u0006\u0010\u0013\u001a\u00020\u0014H\u0014J\b\u0010\u0015\u001a\u00020\u0016H\u0016J\u0010\u0010\u0017\u001a\u00020\u00182\u0006\u0010\u0013\u001a\u00020\u0014H\u0014J\u0010\u0010\u0019\u001a\u00020\u001a2\u0006\u0010\u0002\u001a\u00020\u0003H\u0014R\u0010\u0010\u000b\u001a\u0004\u0018\u00010\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\nX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u001c"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/chat/SLChatSessionMarkEvent;", "Lcom/lumiyaviewer/lumiya/slproto/chat/generic/SLChatEvent;", "chatMessage", "Lcom/lumiyaviewer/lumiya/dao/ChatMessage;", "uuid", "Ljava/util/UUID;", "(Lcom/lumiyaviewer/lumiya/dao/ChatMessage;Ljava/util/UUID;)V", "chatMessageSource", "Lcom/lumiyaviewer/lumiya/slproto/users/chatsrc/ChatMessageSource;", "sessionMarkType", "Lcom/lumiyaviewer/lumiya/slproto/chat/SLChatSessionMarkEvent$SessionMarkType;", "description", "", "(Lcom/lumiyaviewer/lumiya/slproto/users/chatsrc/ChatMessageSource;Ljava/util/UUID;Lcom/lumiyaviewer/lumiya/slproto/chat/SLChatSessionMarkEvent$SessionMarkType;Ljava/lang/String;)V", "getMessageType", "Lcom/lumiyaviewer/lumiya/slproto/chat/generic/SLChatEvent$ChatMessageType;", "getText", "context", "Landroid/content/Context;", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "getViewType", "Lcom/lumiyaviewer/lumiya/slproto/chat/generic/SLChatEvent$ChatMessageViewType;", "isActionMessage", "", "serializeToDatabaseObject", "", "SessionMarkType", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SLChatSessionMarkEvent extends SLChatEvent {
    private String description;
    private SessionMarkType sessionMarkType;

    /* JADX INFO: compiled from: SLChatSessionMarkEvent.kt */
    @Metadata(d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0002\b\u0005\b\u0086\u0081\u0002\u0018\u0000 \u00052\b\u0012\u0004\u0012\u00020\u00000\u0001:\u0001\u0005B\u0007\b\u0002¢\u0006\u0002\u0010\u0002j\u0002\b\u0003j\u0002\b\u0004¨\u0006\u0006"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/chat/SLChatSessionMarkEvent$SessionMarkType;", "", "(Ljava/lang/String;I)V", "NewSession", "Teleport", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public enum SessionMarkType {
        NewSession,
        Teleport;

        private static final /* synthetic */ SessionMarkType[] $VALUES = values();
        private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

        /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
        public static final Companion INSTANCE = new Companion(null);

        public static EnumEntries<SessionMarkType> getEntries() {
            return $ENTRIES;
        }

        /* JADX INFO: compiled from: SLChatSessionMarkEvent.kt */
        @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0011\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0011\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u0004¢\u0006\u0002\u0010\u0006¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/chat/SLChatSessionMarkEvent$SessionMarkType$Companion;", "", "()V", "valuesCustom", "", "Lcom/lumiyaviewer/lumiya/slproto/chat/SLChatSessionMarkEvent$SessionMarkType;", "()[Lcom/lumiyaviewer/lumiya/slproto/chat/SLChatSessionMarkEvent$SessionMarkType;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
        public static final class Companion {
            public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
                this();
            }

            private Companion() {
            }

            public final SessionMarkType[] valuesCustom() {
                return SessionMarkType.values();
            }
        }
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public SLChatSessionMarkEvent(ChatMessage chatMessage, UUID uuid) {
        super(chatMessage, uuid);
        Intrinsics.checkNotNullParameter(chatMessage, "chatMessage");
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        SessionMarkType[] sessionMarkTypeArrValuesCustom = SessionMarkType.INSTANCE.valuesCustom();
        Integer chatChannel = chatMessage.getChatChannel();
        Intrinsics.checkNotNull(chatChannel);
        this.sessionMarkType = sessionMarkTypeArrValuesCustom[chatChannel.intValue()];
        this.description = chatMessage.getMessageText();
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public SLChatSessionMarkEvent(ChatMessageSource chatMessageSource, UUID uuid, SessionMarkType sessionMarkType, String description) {
        super(chatMessageSource, uuid);
        Intrinsics.checkNotNullParameter(chatMessageSource, "chatMessageSource");
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        Intrinsics.checkNotNullParameter(sessionMarkType, "sessionMarkType");
        this.sessionMarkType = sessionMarkType;
        this.description = description;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent
    protected SLChatEvent.ChatMessageType getMessageType() {
        return SLChatEvent.ChatMessageType.SessionMark;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent
    protected String getText(Context context, UserManager userManager) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        if (this.sessionMarkType == SessionMarkType.Teleport) {
            String string = context.getString(R.string.teleport_complete_format, this.description);
            Intrinsics.checkNotNull(string);
            return string;
        }
        String string2 = context.getString(R.string.new_session_mark_format, DateFormat.getDateTimeInstance(3, 3).format(getTimestampField()));
        Intrinsics.checkNotNull(string2);
        return string2;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent
    public SLChatEvent.ChatMessageViewType getViewType() {
        return SLChatEvent.ChatMessageViewType.VIEW_TYPE_SESSION_MARK;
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
        chatMessage.setMessageText(this.description);
        chatMessage.setChatChannel(Integer.valueOf(this.sessionMarkType.ordinal()));
    }
}
