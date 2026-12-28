package com.lumiyaviewer.lumiya.slproto.chat;

import android.content.Context;
import com.lumiyaviewer.lumiya.dao.ChatMessage;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent;
import com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatYesNoEvent;
import com.lumiyaviewer.lumiya.slproto.modules.SLModules;
import com.lumiyaviewer.lumiya.slproto.modules.voice.SLVoice;
import com.lumiyaviewer.lumiya.slproto.users.chatsrc.ChatMessageSource;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import java.util.UUID;
import kotlin.jvm.internal.Intrinsics;

/**
 * BUILD 9.162: incoming IM voice call, shown in the caller's
 * IM as an Answer/Reject card. Channel credentials live only
 * in SLVoice's in-memory pending map keyed by session id
 * (persisted here); a card tapped after a restart finds no
 * pending call and says so instead of joining blind.
 * Accept joins the invitation channel; reject POSTs
 * "decline p2p voice" (Firestorm llimview.cpp).
 */
public final class SLVoiceCallInvitationEvent
        extends SLChatYesNoEvent {
    private final UUID sessionID;

    public SLVoiceCallInvitationEvent(ChatMessage chatMessage,
            UUID uuid) {
        super(chatMessage, uuid);
        Intrinsics.checkNotNullParameter(chatMessage, "chatMessage");
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        this.sessionID = chatMessage.getSessionID();
    }

    public SLVoiceCallInvitationEvent(ChatMessageSource source,
            UUID uuid, UUID sessionID, String text) {
        super(source, uuid, text);
        Intrinsics.checkNotNullParameter(source, "source");
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        this.sessionID = sessionID;
    }

    public final UUID getSessionID() {
        return this.sessionID;
    }

    private SLVoice voice() {
        UserManager userManager = UserManager.INSTANCE
                .getUserManager(getAgentUUIDField());
        SLAgentCircuit circuit = userManager != null
                ? userManager.getActiveAgentCircuit() : null;
        SLModules modules = circuit != null
                ? circuit.getModules() : null;
        return modules != null ? modules.getVoice() : null;
    }

    @Override
    protected SLChatEvent.ChatMessageType getMessageType() {
        return SLChatEvent.ChatMessageType.VoiceCallInvitation;
    }

    @Override
    public String getNoButton(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        return "Reject";
    }

    @Override
    public String getNoMessage(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        return "You declined the voice call.";
    }

    @Override
    public String getQuestion(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        return "Answer this voice call?";
    }

    @Override
    public String getYesButton(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        return "Answer";
    }

    @Override
    public String getYesMessage(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        return "Answering voice call...";
    }

    @Override
    public void onNoAction(Context context,
            UserManager userManager) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        super.onNoAction(context, userManager);
        SLVoice voice = voice();
        if (voice != null && this.sessionID != null) {
            voice.declineIncomingVoiceCall9162(this.sessionID);
        }
    }

    @Override
    public void onYesAction(Context context,
            UserManager userManager) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        super.onYesAction(context, userManager);
        SLVoice voice = voice();
        boolean accepted = voice != null && this.sessionID != null
                && voice.acceptIncomingVoiceCall9162(this.sessionID);
        if (!accepted && voice != null) {
            /* Pending call gone (restart / already handled):
               fail safe, never join without credentials. */
            android.widget.Toast.makeText(context,
                    "That call is no longer ringing. "
                    + "Use Voice call to call back.",
                    android.widget.Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void serializeToDatabaseObject(ChatMessage chatMessage) {
        Intrinsics.checkNotNullParameter(chatMessage, "chatMessage");
        super.serializeToDatabaseObject(chatMessage);
        chatMessage.setSessionID(this.sessionID);
    }
}
