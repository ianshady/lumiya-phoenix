package com.lumiyaviewer.lumiya.slproto.chat.generic;

import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.slproto.chat.SLChatScriptDialog;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ChatScriptDialogViewHolder.kt */
/* JADX INFO: loaded from: classes20.dex */
@Metadata(d1 = {"\u0000D\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0011\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0004\b\u0016\u0018\u0000 \u00182\u00020\u00012\u00020\u0002:\u0001\u0018B\u0019\u0012\u0006\u0010\u0003\u001a\u00020\u0004\u0012\n\u0010\u0005\u001a\u0006\u0012\u0002\b\u00030\u0006¢\u0006\u0002\u0010\u0007J\u0010\u0010\u0014\u001a\u00020\u00152\u0006\u0010\u0003\u001a\u00020\u0004H\u0016J\u0010\u0010\u0016\u001a\u00020\u00152\b\u0010\u0017\u001a\u0004\u0018\u00010\u0011R\u0012\u0010\b\u001a\u0004\u0018\u00010\t8\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0012\u0010\n\u001a\u0004\u0018\u00010\u000b8\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\f\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\u000b0\r8\u0006X\u0087\u0004¢\u0006\u0004\n\u0002\u0010\u000eR\u0012\u0010\u000f\u001a\u0004\u0018\u00010\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0010\u001a\u0004\u0018\u00010\u0011X\u0082\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0012\u001a\u0004\u0018\u00010\u00138\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\u0019"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/chat/generic/ChatScriptDialogViewHolder;", "Lcom/lumiyaviewer/lumiya/slproto/chat/generic/ChatEventViewHolder;", "Landroid/view/View$OnClickListener;", "view", "Landroid/view/View;", "adapter", "Landroidx/recyclerview/widget/RecyclerView$Adapter;", "(Landroid/view/View;Landroidx/recyclerview/widget/RecyclerView$Adapter;)V", "cardView", "Landroidx/cardview/widget/CardView;", "dialogButtonIgnore", "Landroid/widget/Button;", "dialogButtons", "", "[Landroid/widget/Button;", "dialogButtonsLayout", "dialogEvent", "Lcom/lumiyaviewer/lumiya/slproto/chat/SLChatScriptDialog;", "dialogResultTextView", "Landroid/widget/TextView;", "onClick", "", "setDialogEvent", "chatScriptDialog", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class ChatScriptDialogViewHolder extends ChatEventViewHolder implements View.OnClickListener {
    public static final int[] dialogButtonIds = {R.id.buttonDialog1, R.id.buttonDialog2, R.id.buttonDialog3, R.id.buttonDialog4, R.id.buttonDialog5, R.id.buttonDialog6, R.id.buttonDialog7, R.id.buttonDialog8, R.id.buttonDialog9, R.id.buttonDialog10, R.id.buttonDialog11, R.id.buttonDialog12};
    public final CardView cardView;
    public final Button dialogButtonIgnore;
    public final Button[] dialogButtons;
    public final View dialogButtonsLayout;
    private SLChatScriptDialog dialogEvent;
    public final TextView dialogResultTextView;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    /* JADX WARN: Multi-variable type inference failed */
    public ChatScriptDialogViewHolder(View view, RecyclerView.Adapter<?> adapter) {
        super(view, adapter);
        Button button;
        Intrinsics.checkNotNullParameter(view, "view");
        Intrinsics.checkNotNullParameter(adapter, "adapter");
        this.cardView = (CardView) view.findViewById(R.id.chatMessageCardView);
        this.dialogButtonIgnore = (Button) view.findViewById(R.id.buttonDialogIgnore);
        this.dialogButtons = new Button[dialogButtonIds.length];
        this.dialogButtonsLayout = view.findViewById(R.id.dialogButtonsLayout);
        this.dialogResultTextView = (TextView) view.findViewById(R.id.dialogResultTextView);
        int length = dialogButtonIds.length;
        for (int i = 0; i < length; i++) {
            this.dialogButtons[i] = view.findViewById(dialogButtonIds[i]);
            if (this.dialogButtons[i] != null && (button = this.dialogButtons[i]) != null) {
                button.setOnClickListener(this);
            }
        }
        Button button2 = this.dialogButtonIgnore;
        if (button2 != null) {
            button2.setOnClickListener(this);
        }
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        Intrinsics.checkNotNullParameter(view, "view");
        if (view.getId() == R.id.buttonDialogIgnore) {
            if (this.dialogEvent != null) {
                SLChatScriptDialog sLChatScriptDialog = this.dialogEvent;
                Intrinsics.checkNotNull(sLChatScriptDialog);
                UserManager.Companion companion = UserManager.INSTANCE;
                SLChatScriptDialog sLChatScriptDialog2 = this.dialogEvent;
                Intrinsics.checkNotNull(sLChatScriptDialog2);
                UserManager userManager = companion.getUserManager(sLChatScriptDialog2.getAgentUUIDField());
                Intrinsics.checkNotNull(userManager);
                sLChatScriptDialog.onDialogIgnored(userManager);
                requestAdapterUpdate();
                return;
            }
            return;
        }
        int length = dialogButtonIds.length;
        for (int i = 0; i < length; i++) {
            if (view.getId() == dialogButtonIds[i] && this.dialogEvent != null) {
                SLChatScriptDialog sLChatScriptDialog3 = this.dialogEvent;
                Intrinsics.checkNotNull(sLChatScriptDialog3);
                UserManager.Companion companion2 = UserManager.INSTANCE;
                SLChatScriptDialog sLChatScriptDialog4 = this.dialogEvent;
                Intrinsics.checkNotNull(sLChatScriptDialog4);
                UserManager userManager2 = companion2.getUserManager(sLChatScriptDialog4.getAgentUUIDField());
                Intrinsics.checkNotNull(userManager2);
                sLChatScriptDialog3.onDialogButton(userManager2, i);
                requestAdapterUpdate();
                return;
            }
        }
    }

    public final void setDialogEvent(SLChatScriptDialog chatScriptDialog) {
        this.dialogEvent = chatScriptDialog;
    }
}
