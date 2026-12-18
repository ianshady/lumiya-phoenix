package com.lumiyaviewer.lumiya.slproto.chat;

import android.content.Context;
import com.lumiyaviewer.lumiya.dao.ChatMessage;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.SLMessage;
import com.lumiyaviewer.lumiya.slproto.avatar.SLScriptPermissions;
import com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent;
import com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatYesNoEvent;
import com.lumiyaviewer.lumiya.slproto.messages.ScriptQuestion;
import com.lumiyaviewer.lumiya.slproto.modules.SLAvatarControl;
import com.lumiyaviewer.lumiya.slproto.modules.SLModules;
import com.lumiyaviewer.lumiya.slproto.users.chatsrc.ChatMessageSourceObject;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import java.util.Objects;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SLChatPermissionRequestEvent.kt */
/* JADX INFO: loaded from: classes12.dex */
@Metadata(d1 = {"\u0000R\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0003\u0018\u00002\u00020\u0001B\u0017\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006B\u0017\b\u0016\u0012\u0006\u0010\u0007\u001a\u00020\b\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\tJ\b\u0010\u000f\u001a\u00020\u0010H\u0014J\u0010\u0010\u0011\u001a\u00020\f2\u0006\u0010\u0012\u001a\u00020\u0013H\u0016J\u0010\u0010\u0014\u001a\u00020\f2\u0006\u0010\u0012\u001a\u00020\u0013H\u0016J\u0010\u0010\u0015\u001a\u00020\f2\u0006\u0010\u0012\u001a\u00020\u0013H\u0016J\u0006\u0010\u0016\u001a\u00020\u000eJ\u0018\u0010\u0017\u001a\u00020\f2\u0006\u0010\u0012\u001a\u00020\u00132\u0006\u0010\u0018\u001a\u00020\u0019H\u0016J\u0010\u0010\u001a\u001a\u00020\f2\u0006\u0010\u0012\u001a\u00020\u0013H\u0016J\u0010\u0010\u001b\u001a\u00020\f2\u0006\u0010\u0012\u001a\u00020\u0013H\u0016J\b\u0010\u001c\u001a\u00020\u001dH\u0016J\u0018\u0010\u001e\u001a\u00020\u001f2\u0006\u0010\u0012\u001a\u00020\u00132\u0006\u0010\u0018\u001a\u00020\u0019H\u0016J\u0018\u0010 \u001a\u00020\u001f2\u0006\u0010\u0012\u001a\u00020\u00132\u0006\u0010\u0018\u001a\u00020\u0019H\u0016J\u0010\u0010!\u001a\u00020\u001f2\u0006\u0010\u0002\u001a\u00020\u0003H\u0016R\u0010\u0010\n\u001a\u0004\u0018\u00010\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\fX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u000eX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\""}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/chat/SLChatPermissionRequestEvent;", "Lcom/lumiyaviewer/lumiya/slproto/chat/generic/SLChatYesNoEvent;", "chatMessage", "Lcom/lumiyaviewer/lumiya/dao/ChatMessage;", "uuid", "Ljava/util/UUID;", "(Lcom/lumiyaviewer/lumiya/dao/ChatMessage;Ljava/util/UUID;)V", "scriptQuestion", "Lcom/lumiyaviewer/lumiya/slproto/messages/ScriptQuestion;", "(Lcom/lumiyaviewer/lumiya/slproto/messages/ScriptQuestion;Ljava/util/UUID;)V", "ItemID", "ObjectOwner", "", "Questions", "", "getMessageType", "Lcom/lumiyaviewer/lumiya/slproto/chat/generic/SLChatEvent$ChatMessageType;", "getNoButton", "context", "Landroid/content/Context;", "getNoMessage", "getQuestion", "getQuestions", "getText", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "getYesButton", "getYesMessage", "isObjectPopup", "", "onNoAction", "", "onYesAction", "serializeToDatabaseObject", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class SLChatPermissionRequestEvent extends SLChatYesNoEvent {
    private final UUID ItemID;
    private final String ObjectOwner;
    private final int Questions;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public SLChatPermissionRequestEvent(ChatMessage chatMessage, UUID uuid) {
        super(chatMessage, uuid);
        Intrinsics.checkNotNullParameter(chatMessage, "chatMessage");
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        this.ItemID = chatMessage.getItemID();
        String itemName = chatMessage.getItemName();
        this.ObjectOwner = itemName == null ? "" : itemName;
        Integer questionMask = chatMessage.getQuestionMask();
        Intrinsics.checkNotNull(questionMask);
        // BUILD 9.64: known bits only (1..20), as below.
        this.Questions = questionMask.intValue() & 0x1FFFFE;
    }

    /* JADX WARN: Illegal instructions before constructor call */
    public SLChatPermissionRequestEvent(ScriptQuestion scriptQuestion, UUID uuid) {
        super(new ChatMessageSourceObject(Objects.requireNonNull(scriptQuestion.Data_Field.TaskID), SLMessage.INSTANCE.stringFromVariableOEM(scriptQuestion.Data_Field.ObjectName)), uuid, null);
        Intrinsics.checkNotNullParameter(scriptQuestion, "scriptQuestion");
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        this.ObjectOwner = SLMessage.INSTANCE.stringFromVariableOEM(scriptQuestion.Data_Field.ObjectOwner);
        this.ItemID = scriptQuestion.Data_Field.ItemID;
        // BUILD 9.64: Firestorm known-mask rule -- keep
        // every known bit (1..20, 0x1FFFFE) for display
        // and for the Allow answer; unknown bits are
        // dropped, never silently granted. The old enum
        // rebuild stopped at 2048, so high-bit-only
        // requests filtered to 0 and showed no dialog.
        this.Questions = scriptQuestion.Data_Field.Questions & 0x1FFFFE;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.chat.SLChatTextEvent, com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent
    protected SLChatEvent.ChatMessageType getMessageType() {
        return SLChatEvent.ChatMessageType.PermissionRequest;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatYesNoEvent
    public String getNoButton(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        String string = context.getString(R.string.permission_request_no);
        Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
        return string;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatYesNoEvent
    public String getNoMessage(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        String string = context.getString(R.string.permission_request_declined);
        Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
        return string;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatYesNoEvent
    public String getQuestion(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        String string = context.getString(R.string.permission_request_question);
        Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
        return string;
    }

    public final int getQuestions() {
        return this.Questions;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.chat.SLChatTextEvent, com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent
    public String getText(Context context, UserManager userManager) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        String str = "";
        for (SLScriptPermissions sLScriptPermissions : SLScriptPermissions.INSTANCE.valuesCustom()) {
            if ((this.Questions & sLScriptPermissions.getPermMask()) != 0) {
                if (!Intrinsics.areEqual(str, "")) {
                    str = str + ", ";
                }
                str = str + sLScriptPermissions.getMessage();
            }
        }
        String string = context.getString(R.string.permission_request_format, this.ObjectOwner, str);
        Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
        return string;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatYesNoEvent
    public String getYesButton(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        String string = context.getString(R.string.permission_request_yes);
        Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
        return string;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatYesNoEvent
    public String getYesMessage(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        String string = context.getString(R.string.permission_request_accepted);
        Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
        return string;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent
    public boolean isObjectPopup() {
        return true;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatYesNoEvent
    public void onNoAction(Context context, UserManager userManager) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        super.onNoAction(context, userManager);
        // BUILD 9.64: Firestorm deny -- answer with the
        // same ScriptAnswerYes (Low 132, reliable) and a
        // zero mask, so the script's run_time_permissions
        // fires with 0 instead of waiting forever. The
        // original sent nothing on Deny.
        SLAgentCircuit activeAgentCircuit = userManager.getActiveAgentCircuit();
        if (activeAgentCircuit != null) {
            SLModules modules = activeAgentCircuit.getModules();
            Intrinsics.checkNotNull(modules);
            SLAvatarControl avatarControl = modules.getAvatarControl();
            UUID uuid = this.ItemID;
            Intrinsics.checkNotNull(uuid);
            UUID sourceUUID = getSourceField().getUuid();
            Intrinsics.checkNotNull(sourceUUID);
            avatarControl.ScriptAnswerYes(uuid, sourceUUID, 0);
        }
        userManager.getObjectPopupsManager().cancelObjectPopup(this);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatYesNoEvent
    public void onYesAction(Context context, UserManager userManager) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        super.onYesAction(context, userManager);
        SLAgentCircuit activeAgentCircuit = userManager.getActiveAgentCircuit();
        if (activeAgentCircuit != null) {
            SLModules modules = activeAgentCircuit.getModules();
            Intrinsics.checkNotNull(modules);
            SLAvatarControl avatarControl = modules.getAvatarControl();
            UUID uuid = this.ItemID;
            Intrinsics.checkNotNull(uuid);
            UUID sourceUUID = getSourceField().getUuid();
            Intrinsics.checkNotNull(sourceUUID);
            avatarControl.ScriptAnswerYes(uuid, sourceUUID, this.Questions);
        }
        userManager.getObjectPopupsManager().cancelObjectPopup(this);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatYesNoEvent, com.lumiyaviewer.lumiya.slproto.chat.SLChatTextEvent, com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent
    public void serializeToDatabaseObject(ChatMessage chatMessage) {
        Intrinsics.checkNotNullParameter(chatMessage, "chatMessage");
        super.serializeToDatabaseObject(chatMessage);
        chatMessage.setItemID(this.ItemID);
        chatMessage.setItemName(this.ObjectOwner);
        chatMessage.setQuestionMask(Integer.valueOf(this.Questions));
    }
}
