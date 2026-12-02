package com.lumiyaviewer.lumiya.slproto.chat;

import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.res.Resources;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.cardview.widget.CardView;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.dao.ChatMessage;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.chat.generic.ChatEventViewHolder;
import com.lumiyaviewer.lumiya.slproto.chat.generic.ChatScriptDialogViewHolder;
import com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatDialogEvent;
import com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent;
import com.lumiyaviewer.lumiya.slproto.messages.ScriptDialog;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.chat.ChatEventTimestampUpdater;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SLChatScriptDialog.kt */
/* JADX INFO: loaded from: classes12.dex */
@Metadata(d1 = {"\u0000h\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0011\n\u0002\u0010\u000e\n\u0002\b\u0005\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0003\u0018\u0000 (2\u00020\u0001:\u0002()B\u0017\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006B'\b\u0016\u0012\u0006\u0010\u0007\u001a\u00020\b\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u000e\u0010\t\u001a\n\u0012\u0004\u0012\u00020\u000b\u0018\u00010\n¢\u0006\u0002\u0010\fJ\"\u0010\u0010\u001a\u00020\u00112\u0006\u0010\u0012\u001a\u00020\u00132\u0006\u0010\u0014\u001a\u00020\u00152\b\u0010\u0016\u001a\u0004\u0018\u00010\u0017H\u0016J\u0013\u0010\u0018\u001a\n\u0012\u0004\u0012\u00020\u000b\u0018\u00010\n¢\u0006\u0002\u0010\u0019J\b\u0010\u001a\u001a\u00020\u001bH\u0014J\b\u0010\u001c\u001a\u00020\u001dH\u0016J\b\u0010\u001e\u001a\u00020\u001fH\u0016J\u0016\u0010 \u001a\u00020\u00112\u0006\u0010\u0014\u001a\u00020\u00152\u0006\u0010!\u001a\u00020\"J\u0010\u0010#\u001a\u00020\u00112\u0006\u0010\u0014\u001a\u00020\u0015H\u0016J\u0010\u0010$\u001a\u00020\u00112\u0006\u0010\u0002\u001a\u00020\u0003H\u0016J\u0018\u0010%\u001a\u00020\u00112\u0006\u0010&\u001a\u00020'2\u0006\u0010\u0014\u001a\u00020\u0015H\u0016R\u0018\u0010\r\u001a\n\u0012\u0004\u0012\u00020\u000b\u0018\u00010\nX\u0082\u0004¢\u0006\u0004\n\u0002\u0010\u000eR\u0010\u0010\u000f\u001a\u0004\u0018\u00010\u000bX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006*"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/chat/SLChatScriptDialog;", "Lcom/lumiyaviewer/lumiya/slproto/chat/generic/SLChatDialogEvent;", "chatMessage", "Lcom/lumiyaviewer/lumiya/dao/ChatMessage;", "uuid", "Ljava/util/UUID;", "(Lcom/lumiyaviewer/lumiya/dao/ChatMessage;Ljava/util/UUID;)V", "scriptDialog", "Lcom/lumiyaviewer/lumiya/slproto/messages/ScriptDialog;", "strArr", "", "", "(Lcom/lumiyaviewer/lumiya/slproto/messages/ScriptDialog;Ljava/util/UUID;[Ljava/lang/String;)V", "buttons", "[Ljava/lang/String;", "selectedOption", "bindViewHolder", "", "chatEventViewHolder", "Lcom/lumiyaviewer/lumiya/slproto/chat/generic/ChatEventViewHolder;", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "chatEventTimestampUpdater", "Lcom/lumiyaviewer/lumiya/ui/chat/ChatEventTimestampUpdater;", "getButtons", "()[Ljava/lang/String;", "getMessageType", "Lcom/lumiyaviewer/lumiya/slproto/chat/generic/SLChatEvent$ChatMessageType;", "getViewType", "Lcom/lumiyaviewer/lumiya/slproto/chat/generic/SLChatEvent$ChatMessageViewType;", "isObjectPopup", "", "onDialogButton", "i", "", "onDialogIgnored", "serializeToDatabaseObject", "showDialog", "context", "Landroid/content/Context;", "Companion", "ScriptDialogDialog", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class SLChatScriptDialog extends SLChatDialogEvent {
    private static final int[] dialogButtonIds = {R.id.buttonDialog1, R.id.buttonDialog2, R.id.buttonDialog3, R.id.buttonDialog4, R.id.buttonDialog5, R.id.buttonDialog6, R.id.buttonDialog7, R.id.buttonDialog8, R.id.buttonDialog9, R.id.buttonDialog10, R.id.buttonDialog11, R.id.buttonDialog12};
    private final String[] buttons;
    private String selectedOption;

    /* JADX INFO: compiled from: SLChatScriptDialog.kt */
    @Metadata(d1 = {"\u0000:\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\b\u0086\u0004\u0018\u00002\u00020\u00012\u00020\u00022\u00020\u0003B'\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u0012\b\u0010\b\u001a\u0004\u0018\u00010\t\u0012\u0006\u0010\n\u001a\u00020\t¢\u0006\u0002\u0010\u000bJ\u0010\u0010\f\u001a\u00020\r2\u0006\u0010\u000e\u001a\u00020\u000fH\u0016J\u0010\u0010\u0010\u001a\u00020\r2\u0006\u0010\u0011\u001a\u00020\u0012H\u0016R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0013"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/chat/SLChatScriptDialog$ScriptDialogDialog;", "Landroid/app/Dialog;", "Landroid/view/View$OnClickListener;", "Landroid/content/DialogInterface$OnCancelListener;", "context", "Landroid/content/Context;", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "str", "", "str2", "(Lcom/lumiyaviewer/lumiya/slproto/chat/SLChatScriptDialog;Landroid/content/Context;Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;Ljava/lang/String;Ljava/lang/String;)V", "onCancel", "", "dialogInterface", "Landroid/content/DialogInterface;", "onClick", "view", "Landroid/view/View;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public final class ScriptDialogDialog extends Dialog implements View.OnClickListener, DialogInterface.OnCancelListener {
        final /* synthetic */ SLChatScriptDialog this$0;
        private final UserManager userManager;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public ScriptDialogDialog(SLChatScriptDialog this$0, Context context, UserManager userManager, String str, String str2) {
            super(context);
            Intrinsics.checkNotNullParameter(context, "context");
            Intrinsics.checkNotNullParameter(userManager, "userManager");
            Intrinsics.checkNotNullParameter(str2, "str2");
            this.this$0 = this$0;
            this.userManager = userManager;
            setContentView(R.layout.script_dialog);
            setCancelable(true);
            setTitle(str);
            ((TextView) findViewById(R.id.dialogQuestionText)).setText(str2);
            String[] btns = this.this$0.buttons;
            int length = SLChatScriptDialog.dialogButtonIds.length;
            for (int i = 0; i < length; i++) {
                if (btns == null || i >= btns.length) {
                    findViewById(SLChatScriptDialog.dialogButtonIds[i]).setVisibility(8);
                } else {
                    ((Button) findViewById(SLChatScriptDialog.dialogButtonIds[i])).setText(btns[i]);
                    findViewById(SLChatScriptDialog.dialogButtonIds[i]).setOnClickListener(this);
                    findViewById(SLChatScriptDialog.dialogButtonIds[i]).setVisibility(0);
                }
            }
            setOnCancelListener(this);
        }

        @Override // android.content.DialogInterface.OnCancelListener
        public void onCancel(DialogInterface dialogInterface) {
            Intrinsics.checkNotNullParameter(dialogInterface, "dialogInterface");
            this.this$0.onDialogIgnored(this.userManager);
            dismiss();
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            Intrinsics.checkNotNullParameter(view, "view");
            for (int i = 0; i < SLChatScriptDialog.dialogButtonIds.length; i++) {
                if (view.getId() == SLChatScriptDialog.dialogButtonIds[i]) {
                    this.this$0.onDialogButton(this.userManager, i);
                    break;
                }
            }
            dismiss();
        }
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public SLChatScriptDialog(ChatMessage chatMessage, UUID uuid) {
        super(chatMessage, uuid);
        Intrinsics.checkNotNullParameter(chatMessage, "chatMessage");
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        this.selectedOption = chatMessage.getDialogSelectedOption();
        String[] strArr = null;
        try {
            strArr = (String[]) new ObjectInputStream(new ByteArrayInputStream(chatMessage.getDialogButtons())).readObject();
        } catch (IOException e) {
            Debug.Warning(e);
        } catch (ClassNotFoundException e2) {
            Debug.Warning(e2);
        }
        this.buttons = strArr;
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public SLChatScriptDialog(ScriptDialog scriptDialog, UUID uuid, String[] strArr) {
        super(scriptDialog, uuid);
        Intrinsics.checkNotNullParameter(scriptDialog, "scriptDialog");
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        this.buttons = strArr;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent
    public void bindViewHolder(ChatEventViewHolder chatEventViewHolder, UserManager userManager, ChatEventTimestampUpdater chatEventTimestampUpdater) {
        Context context;
        Resources resources;
        Intrinsics.checkNotNullParameter(chatEventViewHolder, "chatEventViewHolder");
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        super.bindViewHolder(chatEventViewHolder, userManager, chatEventTimestampUpdater);
        if (chatEventViewHolder instanceof ChatScriptDialogViewHolder) {
            ((ChatScriptDialogViewHolder) chatEventViewHolder).setDialogEvent(this);
            String[] strArr = this.buttons;
            DisplayMetrics displayMetrics = null;
            if (this.selectedOption != null || getIgnored()) {
                if (getIgnored()) {
                    TextView textView = ((ChatScriptDialogViewHolder) chatEventViewHolder).dialogResultTextView;
                    if (textView != null) {
                        textView.setText(R.string.dialog_ignored);
                    }
                } else {
                    TextView textView2 = ((ChatScriptDialogViewHolder) chatEventViewHolder).dialogResultTextView;
                    if (textView2 != null) {
                        TextView textView3 = ((ChatScriptDialogViewHolder) chatEventViewHolder).dialogResultTextView;
                        textView2.setText((textView3 == null || (context = textView3.getContext()) == null) ? null : context.getString(R.string.dialog_selected_format, this.selectedOption));
                    }
                }
                TextView textView4 = ((ChatScriptDialogViewHolder) chatEventViewHolder).dialogResultTextView;
                View viewFindViewById = textView4 != null ? textView4.findViewById(R.id.dialogResultTextView) : null;
                if (viewFindViewById != null) {
                    viewFindViewById.setVisibility(0);
                }
                View view = ((ChatScriptDialogViewHolder) chatEventViewHolder).dialogButtonsLayout;
                View viewFindViewById2 = view != null ? view.findViewById(R.id.dialogButtonsLayout) : null;
                if (viewFindViewById2 != null) {
                    viewFindViewById2.setVisibility(8);
                }
                CardView cardView = ((ChatScriptDialogViewHolder) chatEventViewHolder).cardView;
                if (cardView == null) {
                    return;
                }
                cardView.setCardElevation(0.0f);
                return;
            }
            TextView textView5 = ((ChatScriptDialogViewHolder) chatEventViewHolder).dialogResultTextView;
            View viewFindViewById3 = textView5 != null ? textView5.findViewById(R.id.dialogResultTextView) : null;
            if (viewFindViewById3 != null) {
                viewFindViewById3.setVisibility(8);
            }
            Button[] buttonArr = ((ChatScriptDialogViewHolder) chatEventViewHolder).dialogButtons;
            if (buttonArr != null) {
                int length = buttonArr.length;
                for (int i = 0; i < length; i++) {
                    if (strArr != null && i < strArr.length) {
                        Button button = buttonArr[i];
                        if (button != null) {
                            button.setText(strArr[i]);
                        }
                        Button button2 = buttonArr[i];
                        if (button2 != null) {
                            button2.setVisibility(0);
                        }
                    } else {
                        Button button3 = buttonArr[i];
                        if (button3 != null) {
                            button3.setVisibility(8);
                        }
                    }
                }
            }
            View view2 = ((ChatScriptDialogViewHolder) chatEventViewHolder).dialogButtonsLayout;
            if (view2 != null) {
                view2.setVisibility(0);
            }
            CardView cardView2 = ((ChatScriptDialogViewHolder) chatEventViewHolder).cardView;
            if (cardView2 != null) {
                CardView cardView3 = ((ChatScriptDialogViewHolder) chatEventViewHolder).cardView;
                if (cardView3 != null && (resources = cardView3.getResources()) != null) {
                    displayMetrics = resources.getDisplayMetrics();
                }
                cardView2.setCardElevation(TypedValue.applyDimension(1, 4.0f, displayMetrics));
            }
        }
    }

    public final String[] getButtons() {
        return this.buttons;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.chat.SLChatTextEvent, com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent
    protected SLChatEvent.ChatMessageType getMessageType() {
        return SLChatEvent.ChatMessageType.ScriptDialog;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.chat.SLChatTextEvent, com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent
    public SLChatEvent.ChatMessageViewType getViewType() {
        return SLChatEvent.ChatMessageViewType.VIEW_TYPE_DIALOG;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent
    public boolean isObjectPopup() {
        return true;
    }

    public final void onDialogButton(UserManager userManager, int i) {
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        String[] btns = this.buttons;
        if (btns == null || i < 0 || i >= btns.length) {
            return;
        }
        this.selectedOption = btns[i];
        UUID sourceUUID = getSourceField().getUuid();
        SLAgentCircuit activeAgentCircuit = userManager.getActiveAgentCircuit();
        if (sourceUUID != null && activeAgentCircuit != null) {
            int chatChannel = getChatChannel();
            String str = this.selectedOption;
            Intrinsics.checkNotNull(str);
            activeAgentCircuit.SendScriptDialogReply(sourceUUID, chatChannel, i, str);
        }
        userManager.getObjectPopupsManager().cancelObjectPopup(this);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatDialogEvent
    public void onDialogIgnored(UserManager userManager) {
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        super.onDialogIgnored(userManager);
        userManager.getObjectPopupsManager().cancelObjectPopup(this);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatDialogEvent, com.lumiyaviewer.lumiya.slproto.chat.SLChatTextEvent, com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent
    public void serializeToDatabaseObject(ChatMessage chatMessage) {
        Intrinsics.checkNotNullParameter(chatMessage, "chatMessage");
        super.serializeToDatabaseObject(chatMessage);
        try {
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            new ObjectOutputStream(byteArrayOutputStream).writeObject(this.buttons);
            chatMessage.setDialogButtons(byteArrayOutputStream.toByteArray());
        } catch (IOException e) {
            Debug.Warning(e);
        }
        chatMessage.setDialogSelectedOption(this.selectedOption);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatDialogEvent
    public void showDialog(Context context, UserManager userManager) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        new ScriptDialogDialog(this, context, userManager, getSourceField().getSourceName(userManager), getText()).show();
    }
}
