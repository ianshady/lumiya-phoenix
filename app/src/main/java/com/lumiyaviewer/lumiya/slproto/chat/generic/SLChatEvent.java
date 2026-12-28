package com.lumiyaviewer.lumiya.slproto.chat.generic;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.text.SpannableStringBuilder;
import android.text.style.StyleSpan;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.widget.PopupMenu;
import androidx.recyclerview.widget.RecyclerView;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.GlobalOptions;
import com.lumiyaviewer.lumiya.dao.ChatMessage;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.slproto.chat.SLChatBalanceChangedEvent;
import com.lumiyaviewer.lumiya.slproto.chat.SLChatConferenceInvitationEvent;
import com.lumiyaviewer.lumiya.slproto.chat.SLVoiceCallInvitationEvent;
import com.lumiyaviewer.lumiya.slproto.chat.SLChatFriendshipOfferedEvent;
import com.lumiyaviewer.lumiya.slproto.chat.SLChatFriendshipResultEvent;
import com.lumiyaviewer.lumiya.slproto.chat.SLChatGroupInvitationEvent;
import com.lumiyaviewer.lumiya.slproto.chat.SLChatGroupInvitationSentEvent;
import com.lumiyaviewer.lumiya.slproto.chat.SLChatInventoryItemOfferedByGroupNoticeEvent;
import com.lumiyaviewer.lumiya.slproto.chat.SLChatInventoryItemOfferedByYouEvent;
import com.lumiyaviewer.lumiya.slproto.chat.SLChatInventoryItemOfferedEvent;
import com.lumiyaviewer.lumiya.slproto.chat.SLChatLureEvent;
import com.lumiyaviewer.lumiya.slproto.chat.SLChatLureRequestEvent;
import com.lumiyaviewer.lumiya.slproto.chat.SLChatLureRequestedEvent;
import com.lumiyaviewer.lumiya.slproto.chat.SLChatOnlineOfflineEvent;
import com.lumiyaviewer.lumiya.slproto.chat.SLChatPermissionRequestEvent;
import com.lumiyaviewer.lumiya.slproto.chat.SLChatScriptDialog;
import com.lumiyaviewer.lumiya.slproto.chat.SLChatSessionMarkEvent;
import com.lumiyaviewer.lumiya.slproto.chat.SLChatSystemMessageEvent;
import com.lumiyaviewer.lumiya.slproto.chat.SLChatTextBoxDialog;
import com.lumiyaviewer.lumiya.slproto.chat.SLChatTextEvent;
import com.lumiyaviewer.lumiya.slproto.chat.SLEnableRLVOfferEvent;
import com.lumiyaviewer.lumiya.slproto.chat.SLMissedVoiceCallEvent;
import com.lumiyaviewer.lumiya.slproto.chat.SLVoiceUpgradeEvent;
import com.lumiyaviewer.lumiya.slproto.messages.ImprovedInstantMessage;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.chatsrc.ChatMessageSource;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.chat.ChatEventTimestampUpdater;
import com.lumiyaviewer.lumiya.ui.chat.ChatterPicView;
import com.lumiyaviewer.lumiya.ui.chat.SLURLLinkifier;
import java.text.DateFormat;
import java.util.Date;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.NoWhenBranchMatchedException;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SLChatEvent.kt */
/* JADX INFO: loaded from: classes20.dex */
@Metadata(d1 = {"\u0000\u0082\u0001\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0007\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\r\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0006\b&\u0018\u0000 =2\u00020\u0001:\u0003;<=B\u0017\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006B!\b\u0016\u0012\b\u0010\u0007\u001a\u0004\u0018\u00010\b\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\t\u001a\u00020\n¢\u0006\u0002\u0010\u000bB\u0017\b\u0016\u0012\u0006\u0010\t\u001a\u00020\n\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\fJ\"\u0010\u0017\u001a\u00020\u00182\u0006\u0010\u0019\u001a\u00020\u001a2\u0006\u0010\u001b\u001a\u00020\u001c2\b\u0010\u001d\u001a\u0004\u0018\u00010\u001eH\u0016J\u0006\u0010\u001f\u001a\u00020\u0005J\u0006\u0010 \u001a\u00020\u0003J\b\u0010!\u001a\u00020\"H$J\u001e\u0010#\u001a\u00020$2\u0006\u0010%\u001a\u00020&2\u0006\u0010\u001b\u001a\u00020\u001c2\u0006\u0010'\u001a\u00020\u0012J.\u0010#\u001a\u00020$2\u0006\u0010%\u001a\u00020&2\u0006\u0010\u001b\u001a\u00020\u001c2\u0006\u0010'\u001a\u00020\u00122\u0006\u0010(\u001a\u00020)2\u0006\u0010*\u001a\u00020)J\u0006\u0010+\u001a\u00020\nJ\u0018\u0010,\u001a\u00020)2\u0006\u0010%\u001a\u00020&2\u0006\u0010\u001b\u001a\u00020\u001cH$J\u0006\u0010-\u001a\u00020\u0014J\b\u0010.\u001a\u00020/H&J\u0010\u00100\u001a\u00020\u00122\u0006\u0010\u001b\u001a\u00020\u001cH$J\b\u00101\u001a\u00020\u0012H\u0016J\u0010\u00102\u001a\u00020\u00182\u0006\u0010\u001b\u001a\u00020\u001cH\u0014J\u000e\u00103\u001a\u00020\u00122\u0006\u00104\u001a\u000205J\u0018\u00106\u001a\u00020\u00122\u0006\u0010%\u001a\u00020&2\u0006\u00107\u001a\u000208H\u0002J\b\u00109\u001a\u00020\u0012H\u0016J\u0010\u0010:\u001a\u00020\u00182\u0006\u0010\u0002\u001a\u00020\u0003H\u0014R\u000e\u0010\r\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u0016\u0010\u000e\u001a\u0004\u0018\u00010\u0003X\u0084\u0004¢\u0006\b\n\u0000\u001a\u0004\b\u000f\u0010\u0010R\u000e\u0010\u0011\u001a\u00020\u0012X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0013\u001a\u00020\u0014X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0015\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0016\u001a\u00020\u0014X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006>"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/chat/generic/SLChatEvent;", "Landroid/view/View$OnLongClickListener;", "chatMessage", "Lcom/lumiyaviewer/lumiya/dao/ChatMessage;", "uuid", "Ljava/util/UUID;", "(Lcom/lumiyaviewer/lumiya/dao/ChatMessage;Ljava/util/UUID;)V", "improvedInstantMessage", "Lcom/lumiyaviewer/lumiya/slproto/messages/ImprovedInstantMessage;", "chatMessageSource", "Lcom/lumiyaviewer/lumiya/slproto/users/chatsrc/ChatMessageSource;", "(Lcom/lumiyaviewer/lumiya/slproto/messages/ImprovedInstantMessage;Ljava/util/UUID;Lcom/lumiyaviewer/lumiya/slproto/users/chatsrc/ChatMessageSource;)V", "(Lcom/lumiyaviewer/lumiya/slproto/users/chatsrc/ChatMessageSource;Ljava/util/UUID;)V", "agentUUIDField", "dbMessage", "getDbMessage", "()Lcom/lumiyaviewer/lumiya/dao/ChatMessage;", "isOffline", "", "originalTimestamp", "Ljava/util/Date;", "sourceField", "timestampField", "bindViewHolder", "", "chatEventViewHolder", "Lcom/lumiyaviewer/lumiya/slproto/chat/generic/ChatEventViewHolder;", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "chatEventTimestampUpdater", "Lcom/lumiyaviewer/lumiya/ui/chat/ChatEventTimestampUpdater;", "getAgentUUID", "getDatabaseObject", "getMessageType", "Lcom/lumiyaviewer/lumiya/slproto/chat/generic/SLChatEvent$ChatMessageType;", "getPlainTextMessage", "", "context", "Landroid/content/Context;", "z", "str", "", "str2", "getSource", "getText", "getTimestamp", "getViewType", "Lcom/lumiyaviewer/lumiya/slproto/chat/generic/SLChatEvent$ChatMessageViewType;", "isActionMessage", "isObjectPopup", "notifyEventUpdated", "onLongClick", "view", "Landroid/view/View;", "onMenuItemClicked", "menuItem", "Landroid/view/MenuItem;", "opensNewChatter", "serializeToDatabaseObject", "ChatMessageType", "ChatMessageViewType", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public abstract class SLChatEvent implements View.OnLongClickListener {
    public static final int CHAT_AUDIBLE_BARELY = 0;
    public static final int CHAT_AUDIBLE_FULLY = 1;
    public static final int CHAT_AUDIBLE_NOT = -1;
    public static final int CHAT_SOURCE_AGENT = 1;
    public static final int CHAT_SOURCE_OBJECT = 2;
    public static final int CHAT_SOURCE_SYSTEM = 0;
    public static final int CHAT_SOURCE_UNKNOWN = 3;
    public static final int CHAT_TYPE_DEBUG_MSG = 6;
    public static final int CHAT_TYPE_NORMAL = 1;
    public static final int CHAT_TYPE_OWNER = 8;
    public static final int CHAT_TYPE_REGION = 7;
    public static final int CHAT_TYPE_SHOUT = 2;
    public static final int CHAT_TYPE_START = 4;
    public static final int CHAT_TYPE_STOP = 5;
    public static final int CHAT_TYPE_WHISPER = 0;

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    public static final int IM_BUSY_AUTO_RESPONSE = 20;
    public static final int IM_CONSOLE_AND_CHAT_HISTORY = 21;
    public static final int IM_FRIENDSHIP_ACCEPTED = 39;
    public static final int IM_FRIENDSHIP_DECLINED = 40;
    public static final int IM_FRIENDSHIP_OFFERED = 38;
    public static final int IM_FROM_TASK = 19;
    public static final int IM_FROM_TASK_AS_ALERT = 31;
    public static final int IM_GODLIKE_LURE_USER = 25;
    public static final int IM_GOTO_URL = 28;
    public static final int IM_GROUP_ELECTION_DEPRECATED = 27;
    public static final int IM_GROUP_INVITATION = 3;
    public static final int IM_GROUP_INVITATION_ACCEPT = 35;
    public static final int IM_GROUP_INVITATION_DECLINE = 36;
    public static final int IM_GROUP_MESSAGE_DEPRECATED = 8;
    public static final int IM_GROUP_NOTICE = 32;
    public static final int IM_GROUP_NOTICE_INVENTORY_ACCEPTED = 33;
    public static final int IM_GROUP_NOTICE_INVENTORY_DECLINED = 34;
    public static final int IM_GROUP_NOTICE_REQUESTED = 37;
    public static final int IM_GROUP_VOTE = 7;
    public static final int IM_INVENTORY_ACCEPTED = 5;
    public static final int IM_INVENTORY_DECLINED = 6;
    public static final int IM_INVENTORY_OFFERED = 4;
    public static final int IM_LURE_ACCEPTED = 23;
    public static final int IM_LURE_DECLINED = 24;
    public static final int IM_LURE_USER = 22;
    public static final int IM_MESSAGEBOX = 1;
    public static final int IM_MESSAGEBOX_COUNTDOWN = 2;
    public static final int IM_NEW_USER_DEFAULT = 12;
    public static final int IM_NOTHING_SPECIAL = 0;
    public static final int IM_SESSION_CONFERENCE_START = 16;
    public static final int IM_SESSION_GROUP_START = 15;
    public static final int IM_SESSION_INVITE = 13;
    public static final int IM_SESSION_LEAVE = 18;
    public static final int IM_SESSION_P2P_INVITE = 14;
    public static final int IM_SESSION_SEND = 17;
    public static final int IM_TASK_INVENTORY_ACCEPTED = 10;
    public static final int IM_TASK_INVENTORY_DECLINED = 11;
    public static final int IM_TASK_INVENTORY_OFFERED = 9;
    public static final int IM_TELEPORT_REQUEST = 26;
    public static final int IM_TYPING_START = 41;
    public static final int IM_TYPING_STOP = 42;
    private final UUID agentUUIDField;
    private final ChatMessage dbMessage;
    private final boolean isOffline;
    private final Date originalTimestamp;
    private final ChatMessageSource sourceField;
    private final Date timestampField;

    /* JADX INFO: compiled from: SLChatEvent.kt */
    @Metadata(k = 3, mv = {1, 9, 0}, xi = 48)
    public /* synthetic */ class WhenMappings {
        public static final /* synthetic */ int[] $EnumSwitchMapping$0;

        static {
            int[] iArr = new int[ChatMessageSource.ChatMessageSourceType.values().length];
            try {
                iArr[ChatMessageSource.ChatMessageSourceType.Object.ordinal()] = 1;
            } catch (NoSuchFieldError e) {
            }
            try {
                iArr[ChatMessageSource.ChatMessageSourceType.User.ordinal()] = 2;
            } catch (NoSuchFieldError e2) {
            }
            $EnumSwitchMapping$0 = iArr;
        }
    }

    @JvmStatic
    public static final ChatEventViewHolder createViewHolder(LayoutInflater layoutInflater, int i, ViewGroup viewGroup, RecyclerView.Adapter<?> adapter) {
        return INSTANCE.createViewHolder(layoutInflater, i, viewGroup, adapter);
    }

    @JvmStatic
    public static final SLChatEvent loadFromDatabaseObject(ChatMessage chatMessage, UUID uuid) {
        return INSTANCE.loadFromDatabaseObject(chatMessage, uuid);
    }

    protected abstract ChatMessageType getMessageType();

    protected abstract String getText(Context context, UserManager userManager);

    public abstract ChatMessageViewType getViewType();

    protected abstract boolean isActionMessage(UserManager userManager);

    protected final ChatMessage getDbMessage() {
        return this.dbMessage;
    }

    /* JADX INFO: renamed from: getAgentUUID, reason: from getter */
    public final UUID getAgentUUIDField() {
        return this.agentUUIDField;
    }

    /* JADX INFO: renamed from: getSource, reason: from getter */
    public final ChatMessageSource getSourceField() {
        return this.sourceField;
    }

    /* JADX INFO: renamed from: getTimestamp, reason: from getter */
    public final Date getTimestampField() {
        return this.timestampField;
    }

    /* JADX INFO: compiled from: SLChatEvent.kt */
    @Metadata(d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0002\b\u0019\b\u0086\u0081\u0002\u0018\u0000 \u00192\b\u0012\u0004\u0012\u00020\u00000\u0001:\u0001\u0019B\u0007\b\u0002¢\u0006\u0002\u0010\u0002j\u0002\b\u0003j\u0002\b\u0004j\u0002\b\u0005j\u0002\b\u0006j\u0002\b\u0007j\u0002\b\bj\u0002\b\tj\u0002\b\nj\u0002\b\u000bj\u0002\b\fj\u0002\b\rj\u0002\b\u000ej\u0002\b\u000fj\u0002\b\u0010j\u0002\b\u0011j\u0002\b\u0012j\u0002\b\u0013j\u0002\b\u0014j\u0002\b\u0015j\u0002\b\u0016j\u0002\b\u0017j\u0002\b\u0018¨\u0006\u001a"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/chat/generic/SLChatEvent$ChatMessageType;", "", "(Ljava/lang/String;I)V", "Text", "BalanceChanged", "InventoryItemOffered", "InventoryItemOfferedByGroupNotice", "InventoryItemOfferedByYou", "FriendshipOffered", "FriendshipResult", "GroupInvitation", "GroupInvitationSent", "Lure", "LureRequested", "LureRequest", "WentOnline", "WentOffline", "PermissionRequest", "ScriptDialog", "TextBoxDialog", "EnableRLVOffer", "SessionMark", "SystemMessage", "VoiceUpgrade", "MissedVoiceCall", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public enum ChatMessageType {
        Text,
        BalanceChanged,
        InventoryItemOffered,
        InventoryItemOfferedByGroupNotice,
        InventoryItemOfferedByYou,
        FriendshipOffered,
        FriendshipResult,
        GroupInvitation,
        GroupInvitationSent,
        Lure,
        LureRequested,
        LureRequest,
        WentOnline,
        WentOffline,
        PermissionRequest,
        ScriptDialog,
        TextBoxDialog,
        EnableRLVOffer,
        SessionMark,
        SystemMessage,
        VoiceUpgrade,
        MissedVoiceCall,
        // BUILD 9.8-diag: appended last -- ChatMessageType ordinals
        // are persisted in ChatMessage.messageType.
        ConferenceInvitation,
        // BUILD 9.162: appended last, same ordinal rule.
        VoiceCallInvitation;

        private static final /* synthetic */ ChatMessageType[] $VALUES = values();
        private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

        /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
        public static final Companion INSTANCE = new Companion(null);
        public static final ChatMessageType[] VALUES = INSTANCE.valuesCustom();

        public static EnumEntries<ChatMessageType> getEntries() {
            return $ENTRIES;
        }

        /* JADX INFO: compiled from: SLChatEvent.kt */
        @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0011\n\u0002\u0018\u0002\n\u0002\b\u0004\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0011\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\u00050\u0004¢\u0006\u0002\u0010\bR\u0018\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u00048\u0006X\u0087\u0004¢\u0006\u0004\n\u0002\u0010\u0006¨\u0006\t"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/chat/generic/SLChatEvent$ChatMessageType$Companion;", "", "()V", "VALUES", "", "Lcom/lumiyaviewer/lumiya/slproto/chat/generic/SLChatEvent$ChatMessageType;", "[Lcom/lumiyaviewer/lumiya/slproto/chat/generic/SLChatEvent$ChatMessageType;", "valuesCustom", "()[Lcom/lumiyaviewer/lumiya/slproto/chat/generic/SLChatEvent$ChatMessageType;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
        public static final class Companion {
            public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
                this();
            }

            private Companion() {
            }

            public final ChatMessageType[] valuesCustom() {
                return ChatMessageType.values();
            }
        }
    }

    /* JADX INFO: compiled from: SLChatEvent.kt */
    @Metadata(d1 = {"\u00000\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0007\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\b\b\u0086\u0081\u0002\u0018\u0000 \u00192\b\u0012\u0004\u0012\u00020\u00000\u00012\u00020\u0002:\u0001\u0019B\u001f\b\u0002\u0012\u0006\u0010\u0003\u001a\u00020\u0004\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\u0006\u0010\u0007\u001a\u00020\u0002¢\u0006\u0002\u0010\bJ\u001c\u0010\r\u001a\u00020\u000e2\u0006\u0010\u000f\u001a\u00020\u00102\n\u0010\u0011\u001a\u0006\u0012\u0002\b\u00030\u0012H\u0016R\u0011\u0010\u0005\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\t\u0010\nR\u0011\u0010\u0003\u001a\u00020\u0004¢\u0006\b\n\u0000\u001a\u0004\b\u000b\u0010\fR\u000e\u0010\u0007\u001a\u00020\u0002X\u0082\u0004¢\u0006\u0002\n\u0000j\u0002\b\u0013j\u0002\b\u0014j\u0002\b\u0015j\u0002\b\u0016j\u0002\b\u0017j\u0002\b\u0018¨\u0006\u001a"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/chat/generic/SLChatEvent$ChatMessageViewType;", "", "Lcom/lumiyaviewer/lumiya/slproto/chat/generic/ChatEventViewHolder$Factory;", "resourceId", "", "alwaysInflate", "", "viewHolderFactory", "(Ljava/lang/String;IIZLcom/lumiyaviewer/lumiya/slproto/chat/generic/ChatEventViewHolder$Factory;)V", "getAlwaysInflate", "()Z", "getResourceId", "()I", "createViewHolder", "Lcom/lumiyaviewer/lumiya/slproto/chat/generic/ChatEventViewHolder;", "view", "Landroid/view/View;", "adapter", "Landroidx/recyclerview/widget/RecyclerView$Adapter;", "VIEW_TYPE_NORMAL", "VIEW_TYPE_YESNO", "VIEW_TYPE_DIALOG", "VIEW_TYPE_TEXTBOX", "VIEW_TYPE_SESSION_MARK", "VIEW_TYPE_PLAIN", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public enum ChatMessageViewType implements ChatEventViewHolder.Factory {
        VIEW_TYPE_NORMAL(R.layout.chat_message, false, new ChatEventViewHolder.Factory() { // from class: com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent$ChatMessageViewType$$ExternalSyntheticLambda0
            @Override // com.lumiyaviewer.lumiya.slproto.chat.generic.ChatEventViewHolder.Factory
            public final ChatEventViewHolder createViewHolder(View view, RecyclerView.Adapter adapter) {
                return SLChatEvent.ChatMessageViewType._init_$lambda$0(view, adapter);
            }
        }),
        VIEW_TYPE_YESNO(R.layout.chat_message_yesno, false, new ChatEventViewHolder.Factory() { // from class: com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent$ChatMessageViewType$$ExternalSyntheticLambda1
            @Override // com.lumiyaviewer.lumiya.slproto.chat.generic.ChatEventViewHolder.Factory
            public final ChatEventViewHolder createViewHolder(View view, RecyclerView.Adapter adapter) {
                return SLChatEvent.ChatMessageViewType._init_$lambda$1(view, adapter);
            }
        }),
        VIEW_TYPE_DIALOG(R.layout.chat_message_dialog, false, new ChatEventViewHolder.Factory() { // from class: com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent$ChatMessageViewType$$ExternalSyntheticLambda2
            @Override // com.lumiyaviewer.lumiya.slproto.chat.generic.ChatEventViewHolder.Factory
            public final ChatEventViewHolder createViewHolder(View view, RecyclerView.Adapter adapter) {
                return SLChatEvent.ChatMessageViewType._init_$lambda$2(view, adapter);
            }
        }),
        VIEW_TYPE_TEXTBOX(R.layout.chat_message_textbox, true, new ChatEventViewHolder.Factory() { // from class: com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent$ChatMessageViewType$$ExternalSyntheticLambda3
            @Override // com.lumiyaviewer.lumiya.slproto.chat.generic.ChatEventViewHolder.Factory
            public final ChatEventViewHolder createViewHolder(View view, RecyclerView.Adapter adapter) {
                return SLChatEvent.ChatMessageViewType._init_$lambda$3(view, adapter);
            }
        }),
        VIEW_TYPE_SESSION_MARK(R.layout.chat_message_session_mark, false, new ChatEventViewHolder.Factory() { // from class: com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent$ChatMessageViewType$$ExternalSyntheticLambda4
            @Override // com.lumiyaviewer.lumiya.slproto.chat.generic.ChatEventViewHolder.Factory
            public final ChatEventViewHolder createViewHolder(View view, RecyclerView.Adapter adapter) {
                return SLChatEvent.ChatMessageViewType._init_$lambda$4(view, adapter);
            }
        }),
        VIEW_TYPE_PLAIN(R.layout.chat_message_plain, false, new ChatEventViewHolder.Factory() { // from class: com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent$ChatMessageViewType$$ExternalSyntheticLambda5
            @Override // com.lumiyaviewer.lumiya.slproto.chat.generic.ChatEventViewHolder.Factory
            public final ChatEventViewHolder createViewHolder(View view, RecyclerView.Adapter adapter) {
                return SLChatEvent.ChatMessageViewType._init_$lambda$5(view, adapter);
            }
        });

        private final boolean alwaysInflate;
        private final int resourceId;
        private final ChatEventViewHolder.Factory viewHolderFactory;
        private static final /* synthetic */ ChatMessageViewType[] $VALUES = values();
        private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

        /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
        public static final Companion INSTANCE = new Companion(null);
        public static final ChatMessageViewType[] VALUES = INSTANCE.valuesCustom();

        public static EnumEntries<ChatMessageViewType> getEntries() {
            return $ENTRIES;
        }

        ChatMessageViewType(int resourceId, boolean alwaysInflate, ChatEventViewHolder.Factory viewHolderFactory) {
            this.resourceId = resourceId;
            this.alwaysInflate = alwaysInflate;
            this.viewHolderFactory = viewHolderFactory;
        }

        public final int getResourceId() {
            return this.resourceId;
        }

        public final boolean getAlwaysInflate() {
            return this.alwaysInflate;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final ChatEventViewHolder _init_$lambda$0(View view, RecyclerView.Adapter adapter) {
            Intrinsics.checkNotNullParameter(view, "view");
            Intrinsics.checkNotNullParameter(adapter, "adapter");
            return new ChatEventViewHolder(view, adapter);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final ChatEventViewHolder _init_$lambda$1(View view, RecyclerView.Adapter adapter) {
            Intrinsics.checkNotNullParameter(view, "view");
            Intrinsics.checkNotNullParameter(adapter, "adapter");
            return new ChatYesNoEventViewHolder(view, adapter);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final ChatEventViewHolder _init_$lambda$2(View view, RecyclerView.Adapter adapter) {
            Intrinsics.checkNotNullParameter(view, "view");
            Intrinsics.checkNotNullParameter(adapter, "adapter");
            return new ChatScriptDialogViewHolder(view, adapter);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final ChatEventViewHolder _init_$lambda$3(View view, RecyclerView.Adapter adapter) {
            Intrinsics.checkNotNullParameter(view, "view");
            Intrinsics.checkNotNullParameter(adapter, "adapter");
            return new ChatTextBoxViewHolder(view, adapter);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final ChatEventViewHolder _init_$lambda$4(View view, RecyclerView.Adapter adapter) {
            Intrinsics.checkNotNullParameter(view, "view");
            Intrinsics.checkNotNullParameter(adapter, "adapter");
            return new ChatEventViewHolder(view, adapter);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final ChatEventViewHolder _init_$lambda$5(View view, RecyclerView.Adapter adapter) {
            Intrinsics.checkNotNullParameter(view, "view");
            Intrinsics.checkNotNullParameter(adapter, "adapter");
            return new ChatEventViewHolder(view, adapter);
        }

        @Override // com.lumiyaviewer.lumiya.slproto.chat.generic.ChatEventViewHolder.Factory
        public ChatEventViewHolder createViewHolder(View view, RecyclerView.Adapter<?> adapter) {
            Intrinsics.checkNotNullParameter(view, "view");
            Intrinsics.checkNotNullParameter(adapter, "adapter");
            return this.viewHolderFactory.createViewHolder(view, adapter);
        }

        /* JADX INFO: compiled from: SLChatEvent.kt */
        @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0011\n\u0002\u0018\u0002\n\u0002\b\u0004\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0011\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\u00050\u0004¢\u0006\u0002\u0010\bR\u0018\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u00048\u0006X\u0087\u0004¢\u0006\u0004\n\u0002\u0010\u0006¨\u0006\t"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/chat/generic/SLChatEvent$ChatMessageViewType$Companion;", "", "()V", "VALUES", "", "Lcom/lumiyaviewer/lumiya/slproto/chat/generic/SLChatEvent$ChatMessageViewType;", "[Lcom/lumiyaviewer/lumiya/slproto/chat/generic/SLChatEvent$ChatMessageViewType;", "valuesCustom", "()[Lcom/lumiyaviewer/lumiya/slproto/chat/generic/SLChatEvent$ChatMessageViewType;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
        public static final class Companion {
            public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
                this();
            }

            private Companion() {
            }

            public final ChatMessageViewType[] valuesCustom() {
                return ChatMessageViewType.values();
            }
        }
    }

    public SLChatEvent(ChatMessage chatMessage, UUID uuid) {
        Intrinsics.checkNotNullParameter(chatMessage, "chatMessage");
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        this.dbMessage = chatMessage;
        Date timestamp = chatMessage.getTimestamp();
        Intrinsics.checkNotNull(timestamp);
        this.timestampField = timestamp;
        Boolean isOffline = chatMessage.getIsOffline();
        Intrinsics.checkNotNull(isOffline);
        this.isOffline = isOffline.booleanValue();
        Date origTimestamp = chatMessage.getOrigTimestamp();
        Intrinsics.checkNotNull(origTimestamp);
        this.originalTimestamp = origTimestamp;
        this.sourceField = ChatMessageSource.INSTANCE.loadFrom(chatMessage);
        this.agentUUIDField = uuid;
    }

    public SLChatEvent(ImprovedInstantMessage improvedInstantMessage, UUID uuid, ChatMessageSource chatMessageSource) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        Intrinsics.checkNotNullParameter(chatMessageSource, "chatMessageSource");
        this.timestampField = new Date();
        this.sourceField = chatMessageSource;
        this.agentUUIDField = uuid;
        if (improvedInstantMessage == null || improvedInstantMessage.MessageBlock_Field.Offline == 0 || improvedInstantMessage.MessageBlock_Field.Dialog == 9) {
            this.isOffline = false;
            this.originalTimestamp = this.timestampField;
        } else {
            this.isOffline = true;
            this.originalTimestamp = new Date(improvedInstantMessage.MessageBlock_Field.Timestamp * 1000L);
        }
        this.dbMessage = null;
    }

    public SLChatEvent(ChatMessageSource chatMessageSource, UUID uuid) {
        Intrinsics.checkNotNullParameter(chatMessageSource, "chatMessageSource");
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        this.timestampField = new Date();
        this.originalTimestamp = this.timestampField;
        this.isOffline = false;
        this.sourceField = chatMessageSource;
        this.agentUUIDField = uuid;
        this.dbMessage = null;
    }

    public void bindViewHolder(ChatEventViewHolder chatEventViewHolder, UserManager userManager, ChatEventTimestampUpdater chatEventTimestampUpdater) {
        boolean equal;
        ChatterPicView chatterPicView;
        SLURLLinkifier.BodyResult bodyResultProcessBody;
        SpannableStringBuilder spannableStringBuilder;
        Intrinsics.checkNotNullParameter(chatEventViewHolder, "chatEventViewHolder");
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        /* BUILD 9.48: chat font size, applied at bind time
         * (like timestamps below) on every bind so recycled
         * holders never keep a stale size. Base sizes are
         * the layout literals: body 16sp (plain 14sp),
         * timestamp 10sp, secondary lines 16sp. */
        float chatFontScale = GlobalOptions.INSTANCE.getInstance().getChatFontScale();
        float bodyBaseSp = getViewType() == ChatMessageViewType.VIEW_TYPE_PLAIN ? 14.0f : 16.0f;
        GlobalOptions.applyChatFontScale(chatEventViewHolder.getTextView(), bodyBaseSp, chatFontScale);
        GlobalOptions.applyChatFontScale(chatEventViewHolder.getTimestampView(), 10.0f, chatFontScale);
        if (chatEventViewHolder instanceof ChatScriptDialogViewHolder) {
            GlobalOptions.applyChatFontScale(((ChatScriptDialogViewHolder) chatEventViewHolder).dialogResultTextView, 16.0f, chatFontScale);
        } else if (chatEventViewHolder instanceof ChatTextBoxViewHolder) {
            GlobalOptions.applyChatFontScale(((ChatTextBoxViewHolder) chatEventViewHolder).dialogResultTextView, 16.0f, chatFontScale);
            GlobalOptions.applyChatFontScale((TextView) chatEventViewHolder.itemView.findViewById(R.id.llTextBoxEdit), 16.0f, chatFontScale);
        } else if (chatEventViewHolder instanceof ChatYesNoEventViewHolder) {
            GlobalOptions.applyChatFontScale(((ChatYesNoEventViewHolder) chatEventViewHolder).getQuestionMsg(), 16.0f, chatFontScale);
        }
        ChatterPicView chatterPicView2 = chatEventViewHolder.getChatSourceIcon();
        if (this.sourceField.getSourceType() == ChatMessageSource.ChatMessageSourceType.User) {
            equal = Intrinsics.areEqual(this.sourceField.getUuid(), this.agentUUIDField);
        } else {
            equal = false;
        }
        if (chatEventViewHolder.getChatSourceIconRight() != null && equal) {
            ChatterPicView chatterPicView3 = chatEventViewHolder.getChatSourceIconRight();
            chatterPicView = chatterPicView3;
        } else {
            chatterPicView = chatterPicView2;
        }
        ChatterPicView iconLeft = chatEventViewHolder.getChatSourceIcon();
        if (iconLeft != null && !Intrinsics.areEqual(iconLeft, chatterPicView)) {
            iconLeft.setChatterID(null, null);
            iconLeft.setDefaultIcon(-1, false);
            iconLeft.setForceIcon(-1);
            iconLeft.setVisibility(8);
            iconLeft.setAttachedMessageSource(null);
        }
        ChatterPicView iconRight = chatEventViewHolder.getChatSourceIconRight();
        if (iconRight != null && !Intrinsics.areEqual(iconRight, chatterPicView)) {
            iconRight.setChatterID(null, null);
            iconRight.setDefaultIcon(-1, false);
            iconRight.setForceIcon(-1);
            iconRight.setVisibility(8);
            iconRight.setAttachedMessageSource(null);
        }
        View bubble = chatEventViewHolder.getBubbleView();
        if (bubble != null) {
            if (equal) {
                bubble.setBackgroundResource(R.drawable.msg_bubble_right);
            } else {
                bubble.setBackgroundResource(R.drawable.msg_bubble_left);
            }
            TypedValue typedValue = new TypedValue();
            bubble.getContext().getTheme().resolveAttribute(equal ? R.attr.chatBubbleMyBackground : R.attr.chatBubbleBackground, typedValue, true);
            Drawable background = bubble.getBackground();
            if (background != null) {
                background.setColorFilter(typedValue.data, PorterDuff.Mode.MULTIPLY);
            }
            bubble.setOnLongClickListener(this);
        }
        if (chatterPicView != null) {
            switch (WhenMappings.$EnumSwitchMapping$0[this.sourceField.getSourceType().ordinal()]) {
                case 1:
                    chatterPicView.setChatterID(null, null);
                    chatterPicView.setForceIcon(R.drawable.inv_object);
                    chatterPicView.setVisibility(0);
                    chatterPicView.setAttachedMessageSource(this.sourceField);
                    break;
                case 2:
                    UUID sourceUUID = this.sourceField.getUuid();
                    if (sourceUUID == null) {
                        chatterPicView.setChatterID(null, null);
                        chatterPicView.setDefaultIcon(-1, false);
                        chatterPicView.setForceIcon(-1);
                        chatterPicView.setVisibility(8);
                    } else {
                        Debug.Printf("chatterBindPic: name %s, sourceUUID %s", this.sourceField.getSourceName(userManager), sourceUUID.toString());
                        chatterPicView.setChatterID(ChatterID.INSTANCE.getUserChatterID(userManager.getUserID(), sourceUUID), this.sourceField.getSourceName(userManager));
                        chatterPicView.setVisibility(0);
                        chatterPicView.setAttachedMessageSource(this.sourceField);
                    }
                    break;
                default:
                    chatterPicView.setChatterID(null, null);
                    chatterPicView.setDefaultIcon(-1, false);
                    chatterPicView.setForceIcon(-1);
                    chatterPicView.setVisibility(8);
                    chatterPicView.setAttachedMessageSource(null);
                    break;
            }
        }
        TextView textView = chatEventViewHolder.getTimestampView();
        if (textView != null) {
            if (GlobalOptions.INSTANCE.getInstance().getShowTimestamps()) {
                Context context = textView.getContext();
                Intrinsics.checkNotNullExpressionValue(context, "getContext(...)");
                chatEventViewHolder.setupTimestampUpdate(context, this.timestampField.getTime());
                if (chatEventTimestampUpdater != null) {
                    chatEventTimestampUpdater.addViewHolder(chatEventViewHolder);
                }
            } else {
                textView.setVisibility(8);
            }
        }
        TextView textView2 = chatEventViewHolder.getTextView();
        if (textView2 != null) {
            String sourceName = this.sourceField.getSourceName(userManager);
            Context context2 = textView2.getContext();
            Intrinsics.checkNotNullExpressionValue(context2, "getContext(...)");
            String text = getText(context2, userManager);
            SpannableStringBuilder spannableStringBuilder2 = new SpannableStringBuilder();
            String str = text;
            if (!(str == null || str.length() == 0)) {
                bodyResultProcessBody = SLURLLinkifier.INSTANCE.processBody(text, this.agentUUIDField, userManager);
            } else {
                bodyResultProcessBody = null;
            }
            SLURLLinkifier.BodyResult bodyResult = bodyResultProcessBody;
            String str2 = sourceName;
            if (!(str2 == null || str2.length() == 0)) {
                spannableStringBuilder = spannableStringBuilder2;
                spannableStringBuilder.append((CharSequence) sourceName);
                if (bodyResult != null) {
                    if (isActionMessage(userManager)) {
                        spannableStringBuilder.append((CharSequence) " ");
                    } else {
                        spannableStringBuilder.append((CharSequence) ": ");
                    }
                    spannableStringBuilder.append((CharSequence) bodyResult.getBody());
                }
                spannableStringBuilder.setSpan(new StyleSpan(1), 0, sourceName.length(), 33);
            } else {
                spannableStringBuilder = spannableStringBuilder2;
                if (bodyResult != null) {
                    spannableStringBuilder.append((CharSequence) bodyResult.getBody());
                }
            }
            if (this.isOffline) {
                String str3 = " (sent at " + DateFormat.getDateTimeInstance(2, 2).format(this.originalTimestamp) + ')';
                spannableStringBuilder.append((CharSequence) str3);
                spannableStringBuilder.setSpan(new StyleSpan(2), spannableStringBuilder.length() - str3.length(), spannableStringBuilder.length(), 33);
            }
            textView2.setMovementMethod(bodyResult != null && bodyResult.getHasLinks() ? SLURLLinkifier.INSTANCE.getMovementMethod() : null);
            try {
                textView2.setText(spannableStringBuilder, TextView.BufferType.SPANNABLE);
            } catch (Exception e) {
                textView2.setText(spannableStringBuilder.toString());
            }
        }
    }

    public final ChatMessage getDatabaseObject() {
        ChatMessage chatMessage = this.dbMessage;
        if (chatMessage == null) {
            chatMessage = new ChatMessage();
        }
        serializeToDatabaseObject(chatMessage);
        return chatMessage;
    }

    public final CharSequence getPlainTextMessage(Context context, UserManager userManager, boolean z) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        return getPlainTextMessage(context, userManager, z, ": ", " ");
    }

    public final CharSequence getPlainTextMessage(Context context, UserManager userManager, boolean z, String str, String str2) {
        String sourceName;
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        Intrinsics.checkNotNullParameter(str, "str");
        Intrinsics.checkNotNullParameter(str2, "str2");
        if (z && !isActionMessage(userManager)) {
            sourceName = null;
        } else {
            sourceName = this.sourceField.getSourceName(userManager);
        }
        String text = getText(context, userManager);
        // BUILD 9.104: plain-text surfaces (3D chat bubbles,
        // notifications, last-message rows) never ran the body
        // through SLURLLinkifier, so agent SLURLs showed raw
        // ("secondlife:///app/agent/<uuid>/about: ...") in bubbles
        // while the chat window rendered the name. Linkify here
        // too, same as bindViewHolder; toString() consumers get
        // the rendered label, span consumers get tappable links.
        CharSequence body = text;
        if (text != null && text.length() != 0) {
            try {
                body = SLURLLinkifier.INSTANCE.processBody(text, this.agentUUIDField, userManager).getBody();
            } catch (Exception e) {
                body = text;
            }
        }
        SpannableStringBuilder spannableStringBuilder = new SpannableStringBuilder();
        String str3 = sourceName;
        if (str3 == null || str3.length() == 0) {
            return body;
        }
        spannableStringBuilder.append((CharSequence) sourceName);
        String str4 = text;
        if (!(str4 == null || str4.length() == 0)) {
            if (isActionMessage(userManager)) {
                spannableStringBuilder.append((CharSequence) str2);
            } else {
                spannableStringBuilder.append((CharSequence) str);
            }
            spannableStringBuilder.append(body);
        }
        spannableStringBuilder.setSpan(new StyleSpan(1), 0, sourceName.length(), 33);
        return spannableStringBuilder;
    }

    public boolean isObjectPopup() {
        return false;
    }

    private final boolean onMenuItemClicked(Context context, MenuItem menuItem) {
        if (menuItem.getItemId() != R.id.item_copy_message_text) {
            return false;
        }
        UserManager userManager = UserManager.INSTANCE.getUserManager(this.agentUUIDField);
        if (userManager != null) {
            CharSequence plainTextMessage = getPlainTextMessage(context, userManager, true);
            Object systemService = context.getSystemService("clipboard");
            Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.content.ClipboardManager");
            ((ClipboardManager) systemService).setPrimaryClip(ClipData.newPlainText("Message", plainTextMessage));
            Toast.makeText(context, "Message copied to clipboard", 0).show();
        }
        return true;
    }

    protected void notifyEventUpdated(UserManager userManager) {
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        if (this.dbMessage != null) {
            userManager.getChatterList().getActiveChattersManager().notifyChatEventUpdated(this);
        }
    }

    @Override // android.view.View.OnLongClickListener
    public final boolean onLongClick(View view) {
        Intrinsics.checkNotNullParameter(view, "view");
        final Context context = view.getContext();
        if (context == null) {
            return false;
        }
        PopupMenu popupMenu = new PopupMenu(context, view);
        popupMenu.inflate(R.menu.chat_messages_context_menu);
        popupMenu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() { // from class: com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent$$ExternalSyntheticLambda0
            @Override // androidx.appcompat.widget.PopupMenu.OnMenuItemClickListener
            public final boolean onMenuItemClick(MenuItem menuItem) {
                return SLChatEvent.onLongClick$lambda$0(SLChatEvent.this, context, menuItem);
            }
        });
        popupMenu.show();
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final boolean onLongClick$lambda$0(SLChatEvent this$0, Context context, MenuItem menuItem) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(context, "$context");
        Intrinsics.checkNotNull(menuItem);
        return this$0.onMenuItemClicked(context, menuItem);
    }

    public boolean opensNewChatter() {
        return true;
    }

    protected void serializeToDatabaseObject(ChatMessage chatMessage) {
        Intrinsics.checkNotNullParameter(chatMessage, "chatMessage");
        chatMessage.setTimestamp(this.timestampField);
        chatMessage.setOffline(Boolean.valueOf(this.isOffline));
        chatMessage.setOrigTimestamp(this.originalTimestamp);
        chatMessage.setMessageType(getMessageType().ordinal());
        chatMessage.setViewType(getViewType().ordinal());
        this.sourceField.serializeTo(chatMessage);
    }

    /* JADX INFO: compiled from: SLChatEvent.kt */
    @Metadata(d1 = {"\u0000@\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b8\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J,\u0010<\u001a\u00020=2\u0006\u0010>\u001a\u00020?2\u0006\u0010@\u001a\u00020\u00042\u0006\u0010A\u001a\u00020B2\n\u0010C\u001a\u0006\u0012\u0002\b\u00030DH\u0007J\u001c\u0010E\u001a\u0004\u0018\u00010F2\b\u0010G\u001a\u0004\u0018\u00010H2\u0006\u0010I\u001a\u00020JH\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0011\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0012\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0013\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0014\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0015\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0016\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0017\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0018\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0019\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u001a\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u001b\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u001c\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u001d\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u001e\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u001f\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010 \u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010!\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\"\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010#\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010$\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010%\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010&\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010'\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010(\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010)\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010*\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010+\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010,\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010-\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010.\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010/\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u00100\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u00101\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u00102\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u00103\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u00104\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u00105\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u00106\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u00107\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u00108\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u00109\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010:\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010;\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000¨\u0006K"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/chat/generic/SLChatEvent$Companion;", "", "()V", "CHAT_AUDIBLE_BARELY", "", "CHAT_AUDIBLE_FULLY", "CHAT_AUDIBLE_NOT", "CHAT_SOURCE_AGENT", "CHAT_SOURCE_OBJECT", "CHAT_SOURCE_SYSTEM", "CHAT_SOURCE_UNKNOWN", "CHAT_TYPE_DEBUG_MSG", "CHAT_TYPE_NORMAL", "CHAT_TYPE_OWNER", "CHAT_TYPE_REGION", "CHAT_TYPE_SHOUT", "CHAT_TYPE_START", "CHAT_TYPE_STOP", "CHAT_TYPE_WHISPER", "IM_BUSY_AUTO_RESPONSE", "IM_CONSOLE_AND_CHAT_HISTORY", "IM_FRIENDSHIP_ACCEPTED", "IM_FRIENDSHIP_DECLINED", "IM_FRIENDSHIP_OFFERED", "IM_FROM_TASK", "IM_FROM_TASK_AS_ALERT", "IM_GODLIKE_LURE_USER", "IM_GOTO_URL", "IM_GROUP_ELECTION_DEPRECATED", "IM_GROUP_INVITATION", "IM_GROUP_INVITATION_ACCEPT", "IM_GROUP_INVITATION_DECLINE", "IM_GROUP_MESSAGE_DEPRECATED", "IM_GROUP_NOTICE", "IM_GROUP_NOTICE_INVENTORY_ACCEPTED", "IM_GROUP_NOTICE_INVENTORY_DECLINED", "IM_GROUP_NOTICE_REQUESTED", "IM_GROUP_VOTE", "IM_INVENTORY_ACCEPTED", "IM_INVENTORY_DECLINED", "IM_INVENTORY_OFFERED", "IM_LURE_ACCEPTED", "IM_LURE_DECLINED", "IM_LURE_USER", "IM_MESSAGEBOX", "IM_MESSAGEBOX_COUNTDOWN", "IM_NEW_USER_DEFAULT", "IM_NOTHING_SPECIAL", "IM_SESSION_CONFERENCE_START", "IM_SESSION_GROUP_START", "IM_SESSION_INVITE", "IM_SESSION_LEAVE", "IM_SESSION_P2P_INVITE", "IM_SESSION_SEND", "IM_TASK_INVENTORY_ACCEPTED", "IM_TASK_INVENTORY_DECLINED", "IM_TASK_INVENTORY_OFFERED", "IM_TELEPORT_REQUEST", "IM_TYPING_START", "IM_TYPING_STOP", "createViewHolder", "Lcom/lumiyaviewer/lumiya/slproto/chat/generic/ChatEventViewHolder;", "layoutInflater", "Landroid/view/LayoutInflater;", "i", "viewGroup", "Landroid/view/ViewGroup;", "adapter", "Landroidx/recyclerview/widget/RecyclerView$Adapter;", "loadFromDatabaseObject", "Lcom/lumiyaviewer/lumiya/slproto/chat/generic/SLChatEvent;", "chatMessage", "Lcom/lumiyaviewer/lumiya/dao/ChatMessage;", "uuid", "Ljava/util/UUID;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {

        /* JADX INFO: compiled from: SLChatEvent.kt */
        @Metadata(k = 3, mv = {1, 9, 0}, xi = 48)
        public /* synthetic */ class WhenMappings {
            public static final /* synthetic */ int[] $EnumSwitchMapping$0;

            static {
                int[] iArr = new int[ChatMessageType.values().length];
                try {
                    iArr[ChatMessageType.BalanceChanged.ordinal()] = 1;
                } catch (NoSuchFieldError e) {
                }
                try {
                    iArr[ChatMessageType.EnableRLVOffer.ordinal()] = 2;
                } catch (NoSuchFieldError e2) {
                }
                try {
                    iArr[ChatMessageType.FriendshipOffered.ordinal()] = 3;
                } catch (NoSuchFieldError e3) {
                }
                try {
                    iArr[ChatMessageType.FriendshipResult.ordinal()] = 4;
                } catch (NoSuchFieldError e4) {
                }
                try {
                    iArr[ChatMessageType.GroupInvitation.ordinal()] = 5;
                } catch (NoSuchFieldError e5) {
                }
                try {
                    iArr[ChatMessageType.GroupInvitationSent.ordinal()] = 6;
                } catch (NoSuchFieldError e6) {
                }
                try {
                    iArr[ChatMessageType.InventoryItemOffered.ordinal()] = 7;
                } catch (NoSuchFieldError e7) {
                }
                try {
                    iArr[ChatMessageType.InventoryItemOfferedByGroupNotice.ordinal()] = 8;
                } catch (NoSuchFieldError e8) {
                }
                try {
                    iArr[ChatMessageType.InventoryItemOfferedByYou.ordinal()] = 9;
                } catch (NoSuchFieldError e9) {
                }
                try {
                    iArr[ChatMessageType.Lure.ordinal()] = 10;
                } catch (NoSuchFieldError e10) {
                }
                try {
                    iArr[ChatMessageType.LureRequest.ordinal()] = 11;
                } catch (NoSuchFieldError e11) {
                }
                try {
                    iArr[ChatMessageType.LureRequested.ordinal()] = 12;
                } catch (NoSuchFieldError e12) {
                }
                try {
                    iArr[ChatMessageType.MissedVoiceCall.ordinal()] = 13;
                } catch (NoSuchFieldError e13) {
                }
                try {
                    iArr[ChatMessageType.PermissionRequest.ordinal()] = 14;
                } catch (NoSuchFieldError e14) {
                }
                try {
                    iArr[ChatMessageType.ScriptDialog.ordinal()] = 15;
                } catch (NoSuchFieldError e15) {
                }
                try {
                    iArr[ChatMessageType.SessionMark.ordinal()] = 16;
                } catch (NoSuchFieldError e16) {
                }
                try {
                    iArr[ChatMessageType.SystemMessage.ordinal()] = 17;
                } catch (NoSuchFieldError e17) {
                }
                try {
                    iArr[ChatMessageType.Text.ordinal()] = 18;
                } catch (NoSuchFieldError e18) {
                }
                try {
                    iArr[ChatMessageType.TextBoxDialog.ordinal()] = 19;
                } catch (NoSuchFieldError e19) {
                }
                try {
                    iArr[ChatMessageType.VoiceUpgrade.ordinal()] = 20;
                } catch (NoSuchFieldError e20) {
                }
                try {
                    iArr[ChatMessageType.WentOffline.ordinal()] = 21;
                } catch (NoSuchFieldError e21) {
                }
                try {
                    iArr[ChatMessageType.WentOnline.ordinal()] = 22;
                } catch (NoSuchFieldError e22) {
                }
                try {
                    iArr[ChatMessageType.ConferenceInvitation.ordinal()] = 23;
                } catch (NoSuchFieldError e23) {
                }
                try {
                    iArr[ChatMessageType.VoiceCallInvitation.ordinal()] = 24;
                } catch (NoSuchFieldError e24) {
                }
                $EnumSwitchMapping$0 = iArr;
            }
        }

        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final ChatEventViewHolder createViewHolder(LayoutInflater layoutInflater, int i, ViewGroup viewGroup, RecyclerView.Adapter<?> adapter) {
            Intrinsics.checkNotNullParameter(layoutInflater, "layoutInflater");
            Intrinsics.checkNotNullParameter(viewGroup, "viewGroup");
            Intrinsics.checkNotNullParameter(adapter, "adapter");
            ChatMessageViewType chatMessageViewType = ChatMessageViewType.VALUES[i];
            View viewInflate = layoutInflater.inflate(chatMessageViewType.getResourceId(), viewGroup, false);
            Intrinsics.checkNotNullExpressionValue(viewInflate, "inflate(...)");
            return chatMessageViewType.createViewHolder(viewInflate, adapter);
        }

        @JvmStatic
        public final SLChatEvent loadFromDatabaseObject(ChatMessage chatMessage, UUID uuid) {
            Intrinsics.checkNotNullParameter(uuid, "uuid");
            if (chatMessage == null) {
                return null;
            }
            switch (WhenMappings.$EnumSwitchMapping$0[ChatMessageType.VALUES[chatMessage.getMessageType()].ordinal()]) {
                case 1:
                    return new SLChatBalanceChangedEvent(chatMessage, uuid);
                case 2:
                    return new SLEnableRLVOfferEvent(chatMessage, uuid);
                case 3:
                    return new SLChatFriendshipOfferedEvent(chatMessage, uuid);
                case 4:
                    return new SLChatFriendshipResultEvent(chatMessage, uuid);
                case 5:
                    return new SLChatGroupInvitationEvent(chatMessage, uuid);
                case 6:
                    return new SLChatGroupInvitationSentEvent(chatMessage, uuid);
                case 7:
                    return new SLChatInventoryItemOfferedEvent(chatMessage, uuid);
                case 8:
                    return new SLChatInventoryItemOfferedByGroupNoticeEvent(chatMessage, uuid);
                case 9:
                    return new SLChatInventoryItemOfferedByYouEvent(chatMessage, uuid);
                case 10:
                    return new SLChatLureEvent(chatMessage, uuid);
                case 11:
                    return new SLChatLureRequestEvent(chatMessage, uuid);
                case 12:
                    return new SLChatLureRequestedEvent(chatMessage, uuid);
                case 13:
                    return new SLMissedVoiceCallEvent(chatMessage, uuid);
                case 14:
                    return new SLChatPermissionRequestEvent(chatMessage, uuid);
                case 15:
                    return new SLChatScriptDialog(chatMessage, uuid);
                case 16:
                    return new SLChatSessionMarkEvent(chatMessage, uuid);
                case 17:
                    return new SLChatSystemMessageEvent(chatMessage, uuid);
                case 18:
                    return new SLChatTextEvent(chatMessage, uuid);
                case 19:
                    return new SLChatTextBoxDialog(chatMessage, uuid);
                case 20:
                    return new SLVoiceUpgradeEvent(chatMessage, uuid);
                case 21:
                    return new SLChatOnlineOfflineEvent(chatMessage, uuid, false);
                case 22:
                    return new SLChatOnlineOfflineEvent(chatMessage, uuid, true);
                case 23:
                    return new SLChatConferenceInvitationEvent(chatMessage, uuid);
                case 24:
                    return new SLVoiceCallInvitationEvent(chatMessage, uuid);
                default:
                    throw new NoWhenBranchMatchedException();
            }
        }
    }
}
