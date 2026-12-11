package com.lumiyaviewer.lumiya.slproto.users.chatsrc;

import com.lumiyaviewer.lumiya.dao.ChatMessage;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import java.util.UUID;
import kotlin.jvm.internal.Intrinsics;

/**
 * BUILD 9.8-diag: conference-session message source, mirroring
 * ChatMessageSourceGroup. The UUID is the session id; used for
 * session system lines (joined/left/roster), while participant
 * text keeps its ChatMessageSourceUser sender.
 */
public final class ChatMessageSourceConference extends ChatMessageSource {
    public final String name;
    public final UUID uuid;

    public ChatMessageSourceConference(ChatMessage chatMessage) {
        Intrinsics.checkNotNullParameter(chatMessage, "chatMessage");
        String senderName = chatMessage.getSenderName();
        this.name = senderName != null ? senderName : "";
        UUID senderUUID = chatMessage.getSenderUUID();
        Intrinsics.checkNotNull(senderUUID);
        this.uuid = senderUUID;
    }

    public ChatMessageSourceConference(UUID uuid, String name) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        this.uuid = uuid;
        this.name = name != null ? name : "";
    }

    @Override
    public ChatterID getDefaultChatter(UUID uuid) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        return ChatterID.INSTANCE.getConferenceChatterID(uuid, this.uuid);
    }

    @Override
    public String getSourceName(UserManager userManager) {
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        return this.name;
    }

    @Override
    public ChatMessageSource.ChatMessageSourceType getSourceType() {
        return ChatMessageSource.ChatMessageSourceType.Conference;
    }

    @Override
    public UUID getUuid() {
        return this.uuid;
    }

    @Override
    public void serializeTo(ChatMessage chatMessage) {
        Intrinsics.checkNotNullParameter(chatMessage, "chatMessage");
        super.serializeTo(chatMessage);
        chatMessage.setSenderUUID(this.uuid);
        chatMessage.setSenderName(this.name);
    }
}
