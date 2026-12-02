package com.lumiyaviewer.lumiya.slproto.chat.generic;

import android.view.KeyEvent;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.slproto.chat.SLChatTextBoxDialog;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ChatTextBoxViewHolder.kt */
/* JADX INFO: loaded from: classes20.dex */
@Metadata(d1 = {"\u0000^\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\b\u0016\u0018\u00002\u00020\u00012\u00020\u00022\u00020\u00032\u00020\u0004B\u0019\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\n\u0010\u0007\u001a\u0006\u0012\u0002\b\u00030\b¢\u0006\u0002\u0010\tJ\u0010\u0010\u0014\u001a\u00020\u00152\u0006\u0010\u0005\u001a\u00020\u0006H\u0016J\u0018\u0010\u0016\u001a\u00020\u00152\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0017\u001a\u00020\u0018H\u0016J \u0010\u0019\u001a\u00020\u00182\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u001a\u001a\u00020\u001b2\u0006\u0010\u001c\u001a\u00020\u001dH\u0016J\u0010\u0010\u001e\u001a\u00020\u00152\b\u0010\u001f\u001a\u0004\u0018\u00010\u0012R\u0010\u0010\n\u001a\u0004\u0018\u00010\u000bX\u0082\u0004¢\u0006\u0002\n\u0000R\u0012\u0010\f\u001a\u0004\u0018\u00010\u00068\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0012\u0010\r\u001a\u0004\u0018\u00010\u000e8\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u000f\u001a\u0004\u0018\u00010\u0010X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0011\u001a\u0004\u0018\u00010\u0012X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0013\u001a\u0004\u0018\u00010\u000bX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006 "}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/chat/generic/ChatTextBoxViewHolder;", "Lcom/lumiyaviewer/lumiya/slproto/chat/generic/ChatEventViewHolder;", "Landroid/view/View$OnClickListener;", "Landroid/view/View$OnKeyListener;", "Landroid/view/View$OnFocusChangeListener;", "view", "Landroid/view/View;", "adapter", "Landroidx/recyclerview/widget/RecyclerView$Adapter;", "(Landroid/view/View;Landroidx/recyclerview/widget/RecyclerView$Adapter;)V", "dialogButtonIgnore", "Landroid/widget/Button;", "dialogButtonsLayout", "dialogResultTextView", "Landroid/widget/TextView;", "textBox", "Landroid/widget/EditText;", "textBoxEvent", "Lcom/lumiyaviewer/lumiya/slproto/chat/SLChatTextBoxDialog;", "textBoxSend", "onClick", "", "onFocusChange", "z", "", "onKey", "i", "", "keyEvent", "Landroid/view/KeyEvent;", "setTextBoxEvent", "chatTextBoxDialog", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class ChatTextBoxViewHolder extends ChatEventViewHolder implements View.OnClickListener, View.OnKeyListener, View.OnFocusChangeListener {
    private final Button dialogButtonIgnore;
    public final View dialogButtonsLayout;
    public final TextView dialogResultTextView;
    private final EditText textBox;
    private SLChatTextBoxDialog textBoxEvent;
    private final Button textBoxSend;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public ChatTextBoxViewHolder(View view, RecyclerView.Adapter<?> adapter) {
        super(view, adapter);
        Intrinsics.checkNotNullParameter(view, "view");
        Intrinsics.checkNotNullParameter(adapter, "adapter");
        this.dialogButtonIgnore = (Button) view.findViewById(R.id.buttonDialogIgnore);
        this.dialogButtonsLayout = view.findViewById(R.id.dialogButtonsLayout);
        this.dialogResultTextView = (TextView) view.findViewById(R.id.dialogResultTextView);
        this.textBox = (EditText) view.findViewById(R.id.llTextBoxEdit);
        this.textBoxSend = (Button) view.findViewById(R.id.buttonTextBoxSend);
        Button button = this.textBoxSend;
        if (button != null) {
            button.setOnClickListener(this);
        }
        Button button2 = this.dialogButtonIgnore;
        if (button2 != null) {
            button2.setOnClickListener(this);
        }
        if (this.textBox == null) {
            return;
        }
        EditText editText = this.textBox;
        if (editText != null) {
            editText.setOnKeyListener(this);
        }
        EditText editText2 = this.textBox;
        if (editText2 != null) {
            editText2.setOnFocusChangeListener(this);
        }
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        Intrinsics.checkNotNullParameter(view, "view");
        switch (view.getId()) {
            case R.id.buttonDialogIgnore /* com.lumiyaviewer.lumiya.R.id.buttonDialogIgnore */:
                if (this.textBoxEvent != null) {
                    SLChatTextBoxDialog sLChatTextBoxDialog = this.textBoxEvent;
                    Intrinsics.checkNotNull(sLChatTextBoxDialog);
                    UserManager.Companion companion = UserManager.INSTANCE;
                    SLChatTextBoxDialog sLChatTextBoxDialog2 = this.textBoxEvent;
                    Intrinsics.checkNotNull(sLChatTextBoxDialog2);
                    UserManager userManager = companion.getUserManager(sLChatTextBoxDialog2.getAgentUUIDField());
                    Intrinsics.checkNotNull(userManager);
                    sLChatTextBoxDialog.onDialogIgnored(userManager);
                    requestAdapterUpdate();
                }
                break;
            case R.id.buttonTextBoxSend /* com.lumiyaviewer.lumiya.R.id.buttonTextBoxSend */:
                EditText editText = this.textBox;
                Intrinsics.checkNotNull(editText);
                if (editText.getVisibility() != 0) {
                    EditText editText2 = this.textBox;
                    Intrinsics.checkNotNull(editText2);
                    editText2.setVisibility(0);
                    EditText editText3 = this.textBox;
                    Intrinsics.checkNotNull(editText3);
                    editText3.requestFocus();
                    Button button = this.textBoxSend;
                    Intrinsics.checkNotNull(button);
                    button.setText(R.string.textbox_send_caption);
                } else if (this.textBoxEvent != null) {
                    SLChatTextBoxDialog sLChatTextBoxDialog3 = this.textBoxEvent;
                    Intrinsics.checkNotNull(sLChatTextBoxDialog3);
                    UserManager.Companion companion2 = UserManager.INSTANCE;
                    SLChatTextBoxDialog sLChatTextBoxDialog4 = this.textBoxEvent;
                    Intrinsics.checkNotNull(sLChatTextBoxDialog4);
                    UserManager userManager2 = companion2.getUserManager(sLChatTextBoxDialog4.getAgentUUIDField());
                    Intrinsics.checkNotNull(userManager2);
                    EditText editText4 = this.textBox;
                    Intrinsics.checkNotNull(editText4);
                    sLChatTextBoxDialog3.onEnteredText(userManager2, editText4.getText().toString());
                    requestAdapterUpdate();
                }
                break;
        }
    }

    @Override // android.view.View.OnFocusChangeListener
    public void onFocusChange(View view, boolean z) {
        Intrinsics.checkNotNullParameter(view, "view");
        if (!Intrinsics.areEqual(view, this.textBox) || this.textBox == null || z) {
            return;
        }
        EditText editText = this.textBox;
        Intrinsics.checkNotNull(editText);
        editText.setVisibility(4);
        Button button = this.textBoxSend;
        Intrinsics.checkNotNull(button);
        button.setText(R.string.textbox_reply_caption);
    }

    @Override // android.view.View.OnKeyListener
    public boolean onKey(View view, int i, KeyEvent keyEvent) {
        Intrinsics.checkNotNullParameter(view, "view");
        Intrinsics.checkNotNullParameter(keyEvent, "keyEvent");
        if (keyEvent.getAction() != 0 || i != 66 || view.getId() != R.id.llTextBoxEdit) {
            return false;
        }
        if (this.textBoxEvent == null) {
            return true;
        }
        SLChatTextBoxDialog sLChatTextBoxDialog = this.textBoxEvent;
        Intrinsics.checkNotNull(sLChatTextBoxDialog);
        UserManager.Companion companion = UserManager.INSTANCE;
        SLChatTextBoxDialog sLChatTextBoxDialog2 = this.textBoxEvent;
        Intrinsics.checkNotNull(sLChatTextBoxDialog2);
        UserManager userManager = companion.getUserManager(sLChatTextBoxDialog2.getAgentUUIDField());
        Intrinsics.checkNotNull(userManager);
        EditText editText = this.textBox;
        Intrinsics.checkNotNull(editText);
        sLChatTextBoxDialog.onEnteredText(userManager, editText.getText().toString());
        requestAdapterUpdate();
        return true;
    }

    public final void setTextBoxEvent(SLChatTextBoxDialog chatTextBoxDialog) {
        if (!Intrinsics.areEqual(this.textBoxEvent, chatTextBoxDialog)) {
            this.textBoxEvent = chatTextBoxDialog;
            if (this.textBox != null) {
                EditText editText = this.textBox;
                if (editText != null) {
                    editText.clearFocus();
                }
                EditText editText2 = this.textBox;
                if (editText2 != null) {
                    editText2.setVisibility(4);
                }
                Button button = this.textBoxSend;
                Intrinsics.checkNotNull(button);
                button.setText(R.string.textbox_reply_caption);
                EditText editText3 = this.textBox;
                if (editText3 != null) {
                    editText3.setText((CharSequence) null);
                }
            }
        }
    }
}
