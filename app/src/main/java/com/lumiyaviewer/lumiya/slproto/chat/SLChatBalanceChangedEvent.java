package com.lumiyaviewer.lumiya.slproto.chat;

import android.content.Context;
import com.lumiyaviewer.lumiya.dao.ChatMessage;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent;
import com.lumiyaviewer.lumiya.slproto.users.chatsrc.ChatMessageSource;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SLChatBalanceChangedEvent.kt */
/* JADX INFO: loaded from: classes12.dex */
@Metadata(d1 = {"\u0000V\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\b\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0000\b\u0016\u0018\u00002\u00020\u0001B\u0017\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006B/\b\u0016\u0012\u0006\u0010\u0007\u001a\u00020\b\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\t\u001a\u00020\n\u0012\u0006\u0010\u000b\u001a\u00020\f\u0012\u0006\u0010\r\u001a\u00020\f¢\u0006\u0002\u0010\u000eJ\b\u0010\u0012\u001a\u00020\u0013H\u0014J\u0006\u0010\u0014\u001a\u00020\fJ\u0018\u0010\u0015\u001a\u00020\u00162\u0006\u0010\u0017\u001a\u00020\u00182\u0006\u0010\u0019\u001a\u00020\u001aH\u0014J\u0006\u0010\u001b\u001a\u00020\fJ\u0006\u0010\u001c\u001a\u00020\nJ\b\u0010\u001d\u001a\u00020\u001eH\u0016J\u0010\u0010\u001f\u001a\u00020\n2\u0006\u0010\u0019\u001a\u00020\u001aH\u0014J\b\u0010 \u001a\u00020\nH\u0016J\u0010\u0010!\u001a\u00020\"2\u0006\u0010\u0002\u001a\u00020\u0003H\u0014R\u000e\u0010\u000f\u001a\u00020\fX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\fX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0011\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006#"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/chat/SLChatBalanceChangedEvent;", "Lcom/lumiyaviewer/lumiya/slproto/chat/generic/SLChatEvent;", "chatMessage", "Lcom/lumiyaviewer/lumiya/dao/ChatMessage;", "uuid", "Ljava/util/UUID;", "(Lcom/lumiyaviewer/lumiya/dao/ChatMessage;Ljava/util/UUID;)V", "chatMessageSource", "Lcom/lumiyaviewer/lumiya/slproto/users/chatsrc/ChatMessageSource;", "z", "", "i", "", "i2", "(Lcom/lumiyaviewer/lumiya/slproto/users/chatsrc/ChatMessageSource;Ljava/util/UUID;ZII)V", "newBalance", "transactionAmount", "transactionAmountValid", "getMessageType", "Lcom/lumiyaviewer/lumiya/slproto/chat/generic/SLChatEvent$ChatMessageType;", "getNewBalance", "getText", "", "context", "Landroid/content/Context;", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "getTransactionAmount", "getTransactionAmountValid", "getViewType", "Lcom/lumiyaviewer/lumiya/slproto/chat/generic/SLChatEvent$ChatMessageViewType;", "isActionMessage", "opensNewChatter", "serializeToDatabaseObject", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SLChatBalanceChangedEvent extends SLChatEvent {
    private final int newBalance;
    private final int transactionAmount;
    private final boolean transactionAmountValid;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public SLChatBalanceChangedEvent(ChatMessage chatMessage, UUID uuid) {
        super(chatMessage, uuid);
        Intrinsics.checkNotNullParameter(chatMessage, "chatMessage");
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        this.transactionAmountValid = chatMessage.getTransactionAmount() != null;
        Integer transactionAmount = chatMessage.getTransactionAmount();
        this.transactionAmount = transactionAmount != null ? transactionAmount.intValue() : 0;
        Integer newBalance = chatMessage.getNewBalance();
        Intrinsics.checkNotNull(newBalance);
        this.newBalance = newBalance.intValue();
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public SLChatBalanceChangedEvent(ChatMessageSource chatMessageSource, UUID uuid, boolean z, int i, int i2) {
        super(chatMessageSource, uuid);
        Intrinsics.checkNotNullParameter(chatMessageSource, "chatMessageSource");
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        this.transactionAmountValid = z;
        this.transactionAmount = i;
        this.newBalance = i2;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent
    protected SLChatEvent.ChatMessageType getMessageType() {
        return SLChatEvent.ChatMessageType.BalanceChanged;
    }

    public final int getNewBalance() {
        return this.newBalance;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent
    protected String getText(Context context, UserManager userManager) {
        String string;
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        if (!this.transactionAmountValid) {
            String string2 = context.getString(R.string.your_account_balance_is_now, Integer.valueOf(this.newBalance));
            Intrinsics.checkNotNullExpressionValue(string2, "getString(...)");
            return string2;
        }
        String sourceName = getSourceField().getSourceName(userManager);
        if (sourceName != null) {
            if (this.transactionAmount >= 0) {
                string = context.getString(R.string.you_were_paid_by_agent, Integer.valueOf(this.transactionAmount), Integer.valueOf(getNewBalance()));
            } else {
                string = context.getString(R.string.you_have_paid_to_agent, Integer.valueOf(-this.transactionAmount), sourceName, Integer.valueOf(getNewBalance()));
            }
            Intrinsics.checkNotNull(string);
        } else {
            if (this.transactionAmount >= 0) {
                string = context.getString(R.string.you_were_paid, Integer.valueOf(this.transactionAmount), Integer.valueOf(this.newBalance));
            } else {
                string = context.getString(R.string.you_have_paid, Integer.valueOf(-this.transactionAmount), Integer.valueOf(this.newBalance));
            }
            Intrinsics.checkNotNull(string);
        }
        return string;
    }

    public final int getTransactionAmount() {
        return this.transactionAmount;
    }

    public final boolean getTransactionAmountValid() {
        return this.transactionAmountValid;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent
    public SLChatEvent.ChatMessageViewType getViewType() {
        return SLChatEvent.ChatMessageViewType.VIEW_TYPE_NORMAL;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent
    protected boolean isActionMessage(UserManager userManager) {
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        return this.transactionAmountValid && getSourceField().getSourceName(userManager) != null && getTransactionAmount() >= 0;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent
    public boolean opensNewChatter() {
        return false;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent
    protected void serializeToDatabaseObject(ChatMessage chatMessage) {
        Intrinsics.checkNotNullParameter(chatMessage, "chatMessage");
        super.serializeToDatabaseObject(chatMessage);
        chatMessage.setTransactionAmount(this.transactionAmountValid ? Integer.valueOf(this.transactionAmount) : null);
        chatMessage.setNewBalance(Integer.valueOf(this.newBalance));
    }
}
