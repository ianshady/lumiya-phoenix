package com.lumiyaviewer.lumiya.slproto.chat.generic;

import android.content.Context;
import android.widget.Button;
import android.widget.TextView;
import com.lumiyaviewer.lumiya.dao.ChatMessage;
import com.lumiyaviewer.lumiya.slproto.chat.SLChatTextEvent;
import com.lumiyaviewer.lumiya.slproto.messages.ImprovedInstantMessage;
import com.lumiyaviewer.lumiya.slproto.users.chatsrc.ChatMessageSource;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.chat.ChatEventTimestampUpdater;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SLChatYesNoEvent.kt */
/* JADX INFO: loaded from: classes20.dex */
@Metadata(d1 = {"\u0000\\\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0007\b&\u0018\u00002\u00020\u0001:\u0001&B\u0017\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006B+\b\u0016\u0012\u0006\u0010\u0007\u001a\u00020\b\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\b\u0010\t\u001a\u0004\u0018\u00010\n\u0012\b\u0010\u000b\u001a\u0004\u0018\u00010\f¢\u0006\u0002\u0010\rB!\b\u0016\u0012\u0006\u0010\u0007\u001a\u00020\b\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\b\u0010\u000b\u001a\u0004\u0018\u00010\f¢\u0006\u0002\u0010\u000eJ\"\u0010\u0011\u001a\u00020\u00122\u0006\u0010\u0013\u001a\u00020\u00142\u0006\u0010\u0015\u001a\u00020\u00162\b\u0010\u0017\u001a\u0004\u0018\u00010\u0018H\u0016J\u0006\u0010\u0019\u001a\u00020\u0010J\u0010\u0010\u001a\u001a\u00020\f2\u0006\u0010\u001b\u001a\u00020\u001cH$J\u0010\u0010\u001d\u001a\u00020\f2\u0006\u0010\u001b\u001a\u00020\u001cH$J\u0010\u0010\u001e\u001a\u00020\f2\u0006\u0010\u001b\u001a\u00020\u001cH$J\b\u0010\u001f\u001a\u00020 H\u0016J\u0010\u0010!\u001a\u00020\f2\u0006\u0010\u001b\u001a\u00020\u001cH$J\u0010\u0010\"\u001a\u00020\f2\u0006\u0010\u001b\u001a\u00020\u001cH$J\u0018\u0010#\u001a\u00020\u00122\u0006\u0010\u001b\u001a\u00020\u001c2\u0006\u0010\u0015\u001a\u00020\u0016H\u0016J\u0018\u0010$\u001a\u00020\u00122\u0006\u0010\u001b\u001a\u00020\u001c2\u0006\u0010\u0015\u001a\u00020\u0016H\u0016J\u0010\u0010%\u001a\u00020\u00122\u0006\u0010\u0002\u001a\u00020\u0003H\u0016R\u000e\u0010\u000f\u001a\u00020\u0010X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006'"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/chat/generic/SLChatYesNoEvent;", "Lcom/lumiyaviewer/lumiya/slproto/chat/SLChatTextEvent;", "chatMessage", "Lcom/lumiyaviewer/lumiya/dao/ChatMessage;", "uuid", "Ljava/util/UUID;", "(Lcom/lumiyaviewer/lumiya/dao/ChatMessage;Ljava/util/UUID;)V", "chatMessageSource", "Lcom/lumiyaviewer/lumiya/slproto/users/chatsrc/ChatMessageSource;", "improvedInstantMessage", "Lcom/lumiyaviewer/lumiya/slproto/messages/ImprovedInstantMessage;", "str", "", "(Lcom/lumiyaviewer/lumiya/slproto/users/chatsrc/ChatMessageSource;Ljava/util/UUID;Lcom/lumiyaviewer/lumiya/slproto/messages/ImprovedInstantMessage;Ljava/lang/String;)V", "(Lcom/lumiyaviewer/lumiya/slproto/users/chatsrc/ChatMessageSource;Ljava/util/UUID;Ljava/lang/String;)V", "eventState", "Lcom/lumiyaviewer/lumiya/slproto/chat/generic/SLChatYesNoEvent$EventState;", "bindViewHolder", "", "chatEventViewHolder", "Lcom/lumiyaviewer/lumiya/slproto/chat/generic/ChatEventViewHolder;", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "chatEventTimestampUpdater", "Lcom/lumiyaviewer/lumiya/ui/chat/ChatEventTimestampUpdater;", "getEventState", "getNoButton", "context", "Landroid/content/Context;", "getNoMessage", "getQuestion", "getViewType", "Lcom/lumiyaviewer/lumiya/slproto/chat/generic/SLChatEvent$ChatMessageViewType;", "getYesButton", "getYesMessage", "onNoAction", "onYesAction", "serializeToDatabaseObject", "EventState", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public abstract class SLChatYesNoEvent extends SLChatTextEvent {
    private EventState eventState;

    /* JADX INFO: compiled from: SLChatYesNoEvent.kt */
    @Metadata(k = 3, mv = {1, 9, 0}, xi = 48)
    public /* synthetic */ class WhenMappings {
        public static final /* synthetic */ int[] $EnumSwitchMapping$0;

        static {
            int[] iArr = new int[EventState.values().length];
            try {
                iArr[EventState.EventAccepted.ordinal()] = 1;
            } catch (NoSuchFieldError e) {
            }
            try {
                iArr[EventState.EventCancelled.ordinal()] = 2;
            } catch (NoSuchFieldError e2) {
            }
            try {
                iArr[EventState.EventNew.ordinal()] = 3;
            } catch (NoSuchFieldError e3) {
            }
            $EnumSwitchMapping$0 = iArr;
        }
    }

    protected abstract String getNoButton(Context context);

    protected abstract String getNoMessage(Context context);

    protected abstract String getQuestion(Context context);

    protected abstract String getYesButton(Context context);

    protected abstract String getYesMessage(Context context);

    /* JADX INFO: compiled from: SLChatYesNoEvent.kt */
    @Metadata(d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0002\b\u0006\b\u0086\u0081\u0002\u0018\u0000 \u00062\b\u0012\u0004\u0012\u00020\u00000\u0001:\u0001\u0006B\u0007\b\u0002¢\u0006\u0002\u0010\u0002j\u0002\b\u0003j\u0002\b\u0004j\u0002\b\u0005¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/chat/generic/SLChatYesNoEvent$EventState;", "", "(Ljava/lang/String;I)V", "EventNew", "EventAccepted", "EventCancelled", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public enum EventState {
        EventNew,
        EventAccepted,
        EventCancelled;

        private static final /* synthetic */ EventState[] $VALUES = values();
        private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

        /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
        public static final Companion INSTANCE = new Companion(null);
        public static final EventState[] VALUES = INSTANCE.valuesCustom();

        public static EnumEntries<EventState> getEntries() {
            return $ENTRIES;
        }

        @JvmStatic
        public static final EventState[] valuesCustom() {
            return INSTANCE.valuesCustom();
        }

        /* JADX INFO: compiled from: SLChatYesNoEvent.kt */
        @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0011\n\u0002\u0018\u0002\n\u0002\b\u0004\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0013\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\u00050\u0004H\u0007¢\u0006\u0002\u0010\bR\u0018\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u00048\u0006X\u0087\u0004¢\u0006\u0004\n\u0002\u0010\u0006¨\u0006\t"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/chat/generic/SLChatYesNoEvent$EventState$Companion;", "", "()V", "VALUES", "", "Lcom/lumiyaviewer/lumiya/slproto/chat/generic/SLChatYesNoEvent$EventState;", "[Lcom/lumiyaviewer/lumiya/slproto/chat/generic/SLChatYesNoEvent$EventState;", "valuesCustom", "()[Lcom/lumiyaviewer/lumiya/slproto/chat/generic/SLChatYesNoEvent$EventState;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
        public static final class Companion {
            public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
                this();
            }

            private Companion() {
            }

            @JvmStatic
            public final EventState[] valuesCustom() {
                return EventState.values();
            }
        }
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public SLChatYesNoEvent(ChatMessage chatMessage, UUID uuid) {
        super(chatMessage, uuid);
        Intrinsics.checkNotNullParameter(chatMessage, "chatMessage");
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        this.eventState = EventState.EventNew;
        EventState[] eventStateArr = EventState.VALUES;
        Integer eventState = chatMessage.getEventState();
        Intrinsics.checkNotNull(eventState);
        this.eventState = eventStateArr[eventState.intValue()];
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public SLChatYesNoEvent(ChatMessageSource chatMessageSource, UUID uuid, ImprovedInstantMessage improvedInstantMessage, String str) {
        super(chatMessageSource, uuid, improvedInstantMessage, str);
        Intrinsics.checkNotNullParameter(chatMessageSource, "chatMessageSource");
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        this.eventState = EventState.EventNew;
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public SLChatYesNoEvent(ChatMessageSource chatMessageSource, UUID uuid, String str) {
        super(chatMessageSource, uuid, str == null ? "" : str);
        Intrinsics.checkNotNullParameter(chatMessageSource, "chatMessageSource");
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        this.eventState = EventState.EventNew;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent
    public void bindViewHolder(ChatEventViewHolder chatEventViewHolder, UserManager userManager, ChatEventTimestampUpdater chatEventTimestampUpdater) {
        Intrinsics.checkNotNullParameter(chatEventViewHolder, "chatEventViewHolder");
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        super.bindViewHolder(chatEventViewHolder, userManager, chatEventTimestampUpdater);
        if (chatEventViewHolder instanceof ChatYesNoEventViewHolder) {
            ((ChatYesNoEventViewHolder) chatEventViewHolder).setEvent(this);
            TextView textView = ((ChatYesNoEventViewHolder) chatEventViewHolder).getQuestionMsg();
            Intrinsics.checkNotNull(textView);
            Button button = ((ChatYesNoEventViewHolder) chatEventViewHolder).getYesButton();
            Intrinsics.checkNotNull(button);
            Button button2 = ((ChatYesNoEventViewHolder) chatEventViewHolder).getNoButton();
            Intrinsics.checkNotNull(button2);
            switch (WhenMappings.$EnumSwitchMapping$0[this.eventState.ordinal()]) {
                case 1:
                    Context context = textView.getContext();
                    Intrinsics.checkNotNullExpressionValue(context, "getContext(...)");
                    textView.setText(getYesMessage(context));
                    button.setVisibility(8);
                    button2.setVisibility(8);
                    Context context2 = textView.getContext();
                    Intrinsics.checkNotNullExpressionValue(context2, "getContext(...)");
                    if (Intrinsics.areEqual(getYesMessage(context2), "")) {
                        textView.setVisibility(8);
                    } else {
                        textView.setVisibility(0);
                    }
                    ((ChatYesNoEventViewHolder) chatEventViewHolder).makeCardViewDisabled();
                    break;
                case 2:
                    Context context3 = textView.getContext();
                    Intrinsics.checkNotNullExpressionValue(context3, "getContext(...)");
                    textView.setText(getNoMessage(context3));
                    button.setVisibility(8);
                    button2.setVisibility(8);
                    Context context4 = textView.getContext();
                    Intrinsics.checkNotNullExpressionValue(context4, "getContext(...)");
                    if (Intrinsics.areEqual(getNoMessage(context4), "")) {
                        textView.setVisibility(8);
                    } else {
                        textView.setVisibility(0);
                    }
                    ((ChatYesNoEventViewHolder) chatEventViewHolder).makeCardViewDisabled();
                    break;
                case 3:
                    Context context5 = textView.getContext();
                    Intrinsics.checkNotNullExpressionValue(context5, "getContext(...)");
                    textView.setText(getQuestion(context5));
                    textView.setVisibility(0);
                    button.setVisibility(0);
                    button2.setVisibility(0);
                    Context context6 = button.getContext();
                    Intrinsics.checkNotNullExpressionValue(context6, "getContext(...)");
                    button.setText(getYesButton(context6));
                    Context context7 = button2.getContext();
                    Intrinsics.checkNotNullExpressionValue(context7, "getContext(...)");
                    button2.setText(getNoButton(context7));
                    ((ChatYesNoEventViewHolder) chatEventViewHolder).makeCardViewEnabled();
                    break;
            }
        }
    }

    public final EventState getEventState() {
        return this.eventState;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.chat.SLChatTextEvent, com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent
    public SLChatEvent.ChatMessageViewType getViewType() {
        return SLChatEvent.ChatMessageViewType.VIEW_TYPE_YESNO;
    }

    public void onNoAction(Context context, UserManager userManager) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        this.eventState = EventState.EventCancelled;
        notifyEventUpdated(userManager);
    }

    public void onYesAction(Context context, UserManager userManager) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        this.eventState = EventState.EventAccepted;
        notifyEventUpdated(userManager);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.chat.SLChatTextEvent, com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent
    public void serializeToDatabaseObject(ChatMessage chatMessage) {
        Intrinsics.checkNotNullParameter(chatMessage, "chatMessage");
        super.serializeToDatabaseObject(chatMessage);
        chatMessage.setEventState(Integer.valueOf(this.eventState.ordinal()));
    }
}
