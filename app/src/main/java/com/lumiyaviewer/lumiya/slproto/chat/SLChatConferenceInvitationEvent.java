package com.lumiyaviewer.lumiya.slproto.chat;

import android.content.Context;
import com.lumiyaviewer.lumiya.dao.ChatMessage;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent;
import com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatYesNoEvent;
import com.lumiyaviewer.lumiya.slproto.users.chatsrc.ChatMessageSource;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import java.util.UUID;
import kotlin.jvm.internal.Intrinsics;

/**
 * BUILD 9.8-diag: incoming ad-hoc conference invitation, shown
 * in the conference chat as a Yes/No card (the group-invitation
 * idiom). Accept/decline go through the circuit's
 * ChatSessionRequest POSTs ("accept invitation" /
 * "decline invitation", Firestorm llimview.cpp). The session id
 * persists in ChatMessage.sessionID, like the group invite.
 */
public final class SLChatConferenceInvitationEvent extends SLChatYesNoEvent {
    private final UUID sessionID;

    public SLChatConferenceInvitationEvent(ChatMessage chatMessage, UUID uuid) {
        super(chatMessage, uuid);
        Intrinsics.checkNotNullParameter(chatMessage, "chatMessage");
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        this.sessionID = chatMessage.getSessionID();
    }

    public SLChatConferenceInvitationEvent(ChatMessageSource chatMessageSource,
            UUID uuid, UUID sessionID, String text) {
        super(chatMessageSource, uuid, text);
        Intrinsics.checkNotNullParameter(chatMessageSource, "chatMessageSource");
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        this.sessionID = sessionID;
    }

    public final UUID getSessionID() {
        return this.sessionID;
    }

    private SLAgentCircuit circuit() {
        UserManager userManager = UserManager.INSTANCE.getUserManager(getAgentUUIDField());
        return userManager != null ? userManager.getActiveAgentCircuit() : null;
    }

    @Override
    protected SLChatEvent.ChatMessageType getMessageType() {
        return SLChatEvent.ChatMessageType.ConferenceInvitation;
    }

    @Override
    public String getNoButton(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        return "Decline";
    }

    @Override
    public String getNoMessage(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        return "You declined the group chat invitation.";
    }

    @Override
    public String getQuestion(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        return "Join this group chat?";
    }

    @Override
    public String getYesButton(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        return "Join";
    }

    @Override
    public String getYesMessage(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        return "You joined the group chat.";
    }

    @Override
    public void onNoAction(Context context, UserManager userManager) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        super.onNoAction(context, userManager);
        SLAgentCircuit circuit = circuit();
        if (circuit != null && this.sessionID != null) {
            circuit.declineConferenceInvitation(this.sessionID);
        }
    }

    @Override
    public void onYesAction(Context context, UserManager userManager) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        super.onYesAction(context, userManager);
        SLAgentCircuit circuit = circuit();
        if (circuit != null && this.sessionID != null) {
            circuit.acceptConferenceInvitation(this.sessionID);
        }
    }

    @Override
    public void serializeToDatabaseObject(ChatMessage chatMessage) {
        Intrinsics.checkNotNullParameter(chatMessage, "chatMessage");
        super.serializeToDatabaseObject(chatMessage);
        chatMessage.setSessionID(this.sessionID);
    }
}
