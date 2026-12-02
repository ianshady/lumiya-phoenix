package com.lumiyaviewer.lumiya.slproto.chat;

import android.content.Context;
import android.view.View;
import android.widget.TextView;
import com.lumiyaviewer.lumiya.dao.ChatMessage;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.chat.generic.ChatEventViewHolder;
import com.lumiyaviewer.lumiya.slproto.chat.generic.ChatTextBoxViewHolder;
import com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatDialogEvent;
import com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent;
import com.lumiyaviewer.lumiya.slproto.messages.ScriptDialog;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.chat.ChatEventTimestampUpdater;
import com.lumiyaviewer.lumiya.ui.common.TextFieldDialogBuilder;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SLChatTextBoxDialog.kt */
/* JADX INFO: loaded from: classes12.dex */
@Metadata(d1 = {"\u0000`\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0000\u0018\u00002\u00020\u0001B\u0017\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006B\u001f\b\u0016\u0012\u0006\u0010\u0007\u001a\u00020\b\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\t\u001a\u00020\n¢\u0006\u0002\u0010\u000bJ\"\u0010\u000f\u001a\u00020\u00102\u0006\u0010\u0011\u001a\u00020\u00122\u0006\u0010\u0013\u001a\u00020\u00142\b\u0010\u0015\u001a\u0004\u0018\u00010\u0016H\u0016J\b\u0010\u0017\u001a\u00020\u0018H\u0014J\b\u0010\u0019\u001a\u00020\u001aH\u0016J\b\u0010\u001b\u001a\u00020\u001cH\u0016J\u0010\u0010\u001d\u001a\u00020\u00102\u0006\u0010\u0013\u001a\u00020\u0014H\u0016J\u0016\u0010\u001e\u001a\u00020\u00102\u0006\u0010\u0013\u001a\u00020\u00142\u0006\u0010\u001f\u001a\u00020\rJ\u0010\u0010 \u001a\u00020\u00102\u0006\u0010\u0002\u001a\u00020\u0003H\u0016J\u0018\u0010!\u001a\u00020\u00102\u0006\u0010\"\u001a\u00020#2\u0006\u0010\u0013\u001a\u00020\u0014H\u0016R\u0010\u0010\f\u001a\u0004\u0018\u00010\rX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006$"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/chat/SLChatTextBoxDialog;", "Lcom/lumiyaviewer/lumiya/slproto/chat/generic/SLChatDialogEvent;", "chatMessage", "Lcom/lumiyaviewer/lumiya/dao/ChatMessage;", "uuid", "Ljava/util/UUID;", "(Lcom/lumiyaviewer/lumiya/dao/ChatMessage;Ljava/util/UUID;)V", "scriptDialog", "Lcom/lumiyaviewer/lumiya/slproto/messages/ScriptDialog;", "i", "", "(Lcom/lumiyaviewer/lumiya/slproto/messages/ScriptDialog;Ljava/util/UUID;I)V", "enteredValue", "", "textBoxButtonIndex", "bindViewHolder", "", "chatEventViewHolder", "Lcom/lumiyaviewer/lumiya/slproto/chat/generic/ChatEventViewHolder;", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "chatEventTimestampUpdater", "Lcom/lumiyaviewer/lumiya/ui/chat/ChatEventTimestampUpdater;", "getMessageType", "Lcom/lumiyaviewer/lumiya/slproto/chat/generic/SLChatEvent$ChatMessageType;", "getViewType", "Lcom/lumiyaviewer/lumiya/slproto/chat/generic/SLChatEvent$ChatMessageViewType;", "isObjectPopup", "", "onDialogIgnored", "onEnteredText", "str", "serializeToDatabaseObject", "showDialog", "context", "Landroid/content/Context;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class SLChatTextBoxDialog extends SLChatDialogEvent {
    private String enteredValue;
    private final int textBoxButtonIndex;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public SLChatTextBoxDialog(ChatMessage chatMessage, UUID uuid) {
        super(chatMessage, uuid);
        Intrinsics.checkNotNullParameter(chatMessage, "chatMessage");
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        Integer textBoxButtonIndex = chatMessage.getTextBoxButtonIndex();
        Intrinsics.checkNotNull(textBoxButtonIndex);
        this.textBoxButtonIndex = textBoxButtonIndex.intValue();
        this.enteredValue = chatMessage.getDialogSelectedOption();
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public SLChatTextBoxDialog(ScriptDialog scriptDialog, UUID uuid, int i) {
        super(scriptDialog, uuid);
        Intrinsics.checkNotNullParameter(scriptDialog, "scriptDialog");
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        this.textBoxButtonIndex = i;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent
    public void bindViewHolder(ChatEventViewHolder chatEventViewHolder, UserManager userManager, ChatEventTimestampUpdater chatEventTimestampUpdater) {
        Context context;
        Intrinsics.checkNotNullParameter(chatEventViewHolder, "chatEventViewHolder");
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        super.bindViewHolder(chatEventViewHolder, userManager, chatEventTimestampUpdater);
        if (chatEventViewHolder instanceof ChatTextBoxViewHolder) {
            if (this.enteredValue != null || getIgnored()) {
                if (getIgnored()) {
                    TextView textView = ((ChatTextBoxViewHolder) chatEventViewHolder).dialogResultTextView;
                    if (textView != null) {
                        textView.setText(R.string.dialog_ignored);
                    }
                } else {
                    TextView textView2 = ((ChatTextBoxViewHolder) chatEventViewHolder).dialogResultTextView;
                    if (textView2 != null) {
                        TextView textView3 = ((ChatTextBoxViewHolder) chatEventViewHolder).dialogResultTextView;
                        textView2.setText((textView3 == null || (context = textView3.getContext()) == null) ? null : context.getString(R.string.text_box_entered, this.enteredValue));
                    }
                }
                TextView textView4 = ((ChatTextBoxViewHolder) chatEventViewHolder).dialogResultTextView;
                if (textView4 != null) {
                    textView4.setVisibility(0);
                }
                View view = ((ChatTextBoxViewHolder) chatEventViewHolder).dialogButtonsLayout;
                if (view != null) {
                    view.setVisibility(8);
                }
            } else {
                TextView textView5 = ((ChatTextBoxViewHolder) chatEventViewHolder).dialogResultTextView;
                if (textView5 != null) {
                    textView5.setVisibility(8);
                }
                View view2 = ((ChatTextBoxViewHolder) chatEventViewHolder).dialogButtonsLayout;
                if (view2 != null) {
                    view2.setVisibility(0);
                }
            }
            ((ChatTextBoxViewHolder) chatEventViewHolder).setTextBoxEvent(this);
        }
    }

    @Override // com.lumiyaviewer.lumiya.slproto.chat.SLChatTextEvent, com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent
    protected SLChatEvent.ChatMessageType getMessageType() {
        return SLChatEvent.ChatMessageType.TextBoxDialog;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.chat.SLChatTextEvent, com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent
    public SLChatEvent.ChatMessageViewType getViewType() {
        return SLChatEvent.ChatMessageViewType.VIEW_TYPE_TEXTBOX;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent
    public boolean isObjectPopup() {
        return true;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatDialogEvent
    public void onDialogIgnored(UserManager userManager) {
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        super.onDialogIgnored(userManager);
        userManager.getObjectPopupsManager().cancelObjectPopup(this);
    }

    public final void onEnteredText(UserManager userManager, String str) {
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        Intrinsics.checkNotNullParameter(str, "str");
        this.enteredValue = str;
        UUID sourceUUID = getSourceField().getUuid();
        SLAgentCircuit activeAgentCircuit = userManager.getActiveAgentCircuit();
        if (sourceUUID != null && activeAgentCircuit != null) {
            activeAgentCircuit.SendScriptDialogReply(sourceUUID, getChatChannel(), this.textBoxButtonIndex, str);
        }
        userManager.getObjectPopupsManager().cancelObjectPopup(this);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatDialogEvent, com.lumiyaviewer.lumiya.slproto.chat.SLChatTextEvent, com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent
    public void serializeToDatabaseObject(ChatMessage chatMessage) {
        Intrinsics.checkNotNullParameter(chatMessage, "chatMessage");
        super.serializeToDatabaseObject(chatMessage);
        chatMessage.setTextBoxButtonIndex(Integer.valueOf(this.textBoxButtonIndex));
        chatMessage.setDialogSelectedOption(this.enteredValue);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatDialogEvent
    public void showDialog(Context context, final UserManager userManager) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        new TextFieldDialogBuilder(context).setTitle(getText()).setOnTextEnteredListener(new TextFieldDialogBuilder.OnTextEnteredListener() { // from class: com.lumiyaviewer.lumiya.slproto.chat.SLChatTextBoxDialog.showDialog.1
            @Override // com.lumiyaviewer.lumiya.ui.common.TextFieldDialogBuilder.OnTextEnteredListener
            public void onTextEntered(String str) {
                Intrinsics.checkNotNullParameter(str, "str");
                SLChatTextBoxDialog.this.onEnteredText(userManager, str);
            }
        }).setOnTextCancelledListener(new TextFieldDialogBuilder.OnTextCancelledListener() { // from class: com.lumiyaviewer.lumiya.slproto.chat.SLChatTextBoxDialog.showDialog.2
            @Override // com.lumiyaviewer.lumiya.ui.common.TextFieldDialogBuilder.OnTextCancelledListener
            public void onTextCancelled() {
                SLChatTextBoxDialog.this.onDialogIgnored(userManager);
            }
        }).show();
    }
}
