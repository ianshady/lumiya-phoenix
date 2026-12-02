package com.lumiyaviewer.lumiya.slproto.chat.generic;

import android.content.Context;
import com.lumiyaviewer.lumiya.dao.ChatMessage;
import com.lumiyaviewer.lumiya.slproto.SLMessage;
import com.lumiyaviewer.lumiya.slproto.chat.SLChatTextEvent;
import com.lumiyaviewer.lumiya.slproto.messages.ScriptDialog;
import com.lumiyaviewer.lumiya.slproto.users.chatsrc.ChatMessageSourceObject;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import java.util.Objects;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SLChatDialogEvent.kt */
/* JADX INFO: loaded from: classes20.dex */
@Metadata(d1 = {"\u0000D\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0005\n\u0002\u0010\u000b\n\u0002\b\u0005\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\b&\u0018\u00002\u00020\u0001B\u0017\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006B\u0017\b\u0016\u0012\u0006\u0010\u0007\u001a\u00020\b\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\tJ\u0010\u0010\u0016\u001a\u00020\u00172\u0006\u0010\u0018\u001a\u00020\u0019H\u0014J\u0010\u0010\u001a\u001a\u00020\u00172\u0006\u0010\u0002\u001a\u00020\u0003H\u0016J\u0018\u0010\u001b\u001a\u00020\u00172\u0006\u0010\u001c\u001a\u00020\u001d2\u0006\u0010\u0018\u001a\u00020\u0019H&R\u001a\u0010\n\u001a\u00020\u000bX\u0084\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\f\u0010\r\"\u0004\b\u000e\u0010\u000fR\u001a\u0010\u0010\u001a\u00020\u0011X\u0084\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0012\u0010\u0013\"\u0004\b\u0014\u0010\u0015¨\u0006\u001e"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/chat/generic/SLChatDialogEvent;", "Lcom/lumiyaviewer/lumiya/slproto/chat/SLChatTextEvent;", "chatMessage", "Lcom/lumiyaviewer/lumiya/dao/ChatMessage;", "uuid", "Ljava/util/UUID;", "(Lcom/lumiyaviewer/lumiya/dao/ChatMessage;Ljava/util/UUID;)V", "scriptDialog", "Lcom/lumiyaviewer/lumiya/slproto/messages/ScriptDialog;", "(Lcom/lumiyaviewer/lumiya/slproto/messages/ScriptDialog;Ljava/util/UUID;)V", "chatChannel", "", "getChatChannel", "()I", "setChatChannel", "(I)V", "ignored", "", "getIgnored", "()Z", "setIgnored", "(Z)V", "onDialogIgnored", "", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "serializeToDatabaseObject", "showDialog", "context", "Landroid/content/Context;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public abstract class SLChatDialogEvent extends SLChatTextEvent {
    private int chatChannel;
    private boolean ignored;

    public abstract void showDialog(Context context, UserManager userManager);

    protected final int getChatChannel() {
        return this.chatChannel;
    }

    protected final void setChatChannel(int i) {
        this.chatChannel = i;
    }

    protected final boolean getIgnored() {
        return this.ignored;
    }

    protected final void setIgnored(boolean z) {
        this.ignored = z;
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public SLChatDialogEvent(ChatMessage chatMessage, UUID uuid) {
        super(chatMessage, uuid);
        Intrinsics.checkNotNullParameter(chatMessage, "chatMessage");
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        this.ignored = false;
        Integer chatChannel = chatMessage.getChatChannel();
        this.chatChannel = chatChannel != null ? chatChannel.intValue() : 0;
        Boolean dialogIgnored = chatMessage.getDialogIgnored();
        this.ignored = dialogIgnored != null ? dialogIgnored.booleanValue() : false;
    }

    /* JADX WARN: Illegal instructions before constructor call */
    public SLChatDialogEvent(ScriptDialog scriptDialog, UUID uuid) {
        super(new ChatMessageSourceObject(Objects.requireNonNull(scriptDialog.Data_Field.ObjectID), SLMessage.INSTANCE.stringFromVariableOEM(scriptDialog.Data_Field.ObjectName)), uuid, SLChatDialogEventKt.sanitizeDialogText(SLMessage.INSTANCE.stringFromVariableUTF(scriptDialog.Data_Field.Message)));
        Intrinsics.checkNotNullParameter(scriptDialog, "scriptDialog");
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        this.ignored = false;
        this.chatChannel = scriptDialog.Data_Field.ChatChannel;
    }

    protected void onDialogIgnored(UserManager userManager) {
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        this.ignored = true;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.chat.SLChatTextEvent, com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent
    public void serializeToDatabaseObject(ChatMessage chatMessage) {
        Intrinsics.checkNotNullParameter(chatMessage, "chatMessage");
        super.serializeToDatabaseObject(chatMessage);
        chatMessage.setChatChannel(Integer.valueOf(this.chatChannel));
        chatMessage.setDialogIgnored(Boolean.valueOf(this.ignored));
    }
}
