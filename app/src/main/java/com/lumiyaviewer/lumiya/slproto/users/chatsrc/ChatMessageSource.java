package com.lumiyaviewer.lumiya.slproto.users.chatsrc;

import com.lumiyaviewer.lumiya.dao.ChatMessage;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.NoWhenBranchMatchedException;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ChatMessageSource.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000:\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\b&\u0018\u0000 \u00132\u00020\u0001:\u0002\u0012\u0013B\u0005¢\u0006\u0002\u0010\u0002J\u0010\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u0006H&J\u0012\u0010\u0007\u001a\u0004\u0018\u00010\b2\u0006\u0010\t\u001a\u00020\nH&J\b\u0010\u000b\u001a\u00020\fH&J\n\u0010\r\u001a\u0004\u0018\u00010\u0006H&J\u0010\u0010\u000e\u001a\u00020\u000f2\u0006\u0010\u0010\u001a\u00020\u0011H\u0016¨\u0006\u0014"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/chatsrc/ChatMessageSource;", "", "()V", "getDefaultChatter", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "uuid", "Ljava/util/UUID;", "getSourceName", "", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "getSourceType", "Lcom/lumiyaviewer/lumiya/slproto/users/chatsrc/ChatMessageSource$ChatMessageSourceType;", "getSourceUUID", "serializeTo", "", "chatMessage", "Lcom/lumiyaviewer/lumiya/dao/ChatMessage;", "ChatMessageSourceType", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public abstract class ChatMessageSource {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);

    @JvmStatic
    public static final ChatMessageSource loadFrom(ChatMessage chatMessage) {
        return INSTANCE.loadFrom(chatMessage);
    }

    public abstract ChatterID getDefaultChatter(UUID uuid);

    public abstract String getSourceName(UserManager userManager);

    public abstract ChatMessageSourceType getSourceType();

    /* JADX INFO: renamed from: getSourceUUID */
    public abstract UUID getUuid();

    /* JADX INFO: compiled from: ChatMessageSource.kt */
    @Metadata(d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0002\b\b\b\u0086\u0081\u0002\u0018\u0000 \b2\b\u0012\u0004\u0012\u00020\u00000\u0001:\u0001\bB\u0007\b\u0002¢\u0006\u0002\u0010\u0002j\u0002\b\u0003j\u0002\b\u0004j\u0002\b\u0005j\u0002\b\u0006j\u0002\b\u0007¨\u0006\t"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/chatsrc/ChatMessageSource$ChatMessageSourceType;", "", "(Ljava/lang/String;I)V", "Unknown", "System", "User", "Group", "Object", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public enum ChatMessageSourceType {
        Unknown,
        System,
        User,
        Group,
        Object,
        // BUILD 9.8-diag: appended last -- source-type ordinals are
        // persisted in ChatMessage.senderType.
        Conference;

        private static final /* synthetic */ ChatMessageSourceType[] $VALUES = values();
        private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

        /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
        public static final Companion INSTANCE = new Companion(null);
        public static final ChatMessageSourceType[] VALUES = INSTANCE.valuesCustom();

        public static EnumEntries<ChatMessageSourceType> getEntries() {
            return $ENTRIES;
        }

        /* JADX INFO: compiled from: ChatMessageSource.kt */
        @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0011\n\u0002\u0018\u0002\n\u0002\b\u0004\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0011\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\u00050\u0004¢\u0006\u0002\u0010\bR\u0018\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u00048\u0006X\u0087\u0004¢\u0006\u0004\n\u0002\u0010\u0006¨\u0006\t"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/chatsrc/ChatMessageSource$ChatMessageSourceType$Companion;", "", "()V", "VALUES", "", "Lcom/lumiyaviewer/lumiya/slproto/users/chatsrc/ChatMessageSource$ChatMessageSourceType;", "[Lcom/lumiyaviewer/lumiya/slproto/users/chatsrc/ChatMessageSource$ChatMessageSourceType;", "valuesCustom", "()[Lcom/lumiyaviewer/lumiya/slproto/users/chatsrc/ChatMessageSource$ChatMessageSourceType;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
        public static final class Companion {
            public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
                this();
            }

            private Companion() {
            }

            public final ChatMessageSourceType[] valuesCustom() {
                return ChatMessageSourceType.values();
            }
        }
    }

    public void serializeTo(ChatMessage chatMessage) {
        Intrinsics.checkNotNullParameter(chatMessage, "chatMessage");
        chatMessage.setSenderType(Integer.valueOf(getSourceType().ordinal()));
    }

    /* JADX INFO: compiled from: ChatMessageSource.kt */
    @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0010\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u0006H\u0007¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/chatsrc/ChatMessageSource$Companion;", "", "()V", "loadFrom", "Lcom/lumiyaviewer/lumiya/slproto/users/chatsrc/ChatMessageSource;", "chatMessage", "Lcom/lumiyaviewer/lumiya/dao/ChatMessage;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {

        /* JADX INFO: compiled from: ChatMessageSource.kt */
        @Metadata(k = 3, mv = {1, 9, 0}, xi = 48)
        public /* synthetic */ class WhenMappings {
            public static final /* synthetic */ int[] $EnumSwitchMapping$0;

            static {
                int[] iArr = new int[ChatMessageSourceType.values().length];
                try {
                    iArr[ChatMessageSourceType.Group.ordinal()] = 1;
                } catch (NoSuchFieldError e) {
                }
                try {
                    iArr[ChatMessageSourceType.Object.ordinal()] = 2;
                } catch (NoSuchFieldError e2) {
                }
                try {
                    iArr[ChatMessageSourceType.System.ordinal()] = 3;
                } catch (NoSuchFieldError e3) {
                }
                try {
                    iArr[ChatMessageSourceType.Unknown.ordinal()] = 4;
                } catch (NoSuchFieldError e4) {
                }
                try {
                    iArr[ChatMessageSourceType.User.ordinal()] = 5;
                } catch (NoSuchFieldError e5) {
                }
                try {
                    iArr[ChatMessageSourceType.Conference.ordinal()] = 6;
                } catch (NoSuchFieldError e6) {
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
        public final ChatMessageSource loadFrom(ChatMessage chatMessage) {
            Intrinsics.checkNotNullParameter(chatMessage, "chatMessage");
            ChatMessageSourceType[] chatMessageSourceTypeArr = ChatMessageSourceType.VALUES;
            Integer senderType = chatMessage.getSenderType();
            Intrinsics.checkNotNull(senderType);
            switch (WhenMappings.$EnumSwitchMapping$0[chatMessageSourceTypeArr[senderType.intValue()].ordinal()]) {
                case 1:
                    return new ChatMessageSourceGroup(chatMessage);
                case 2:
                    return new ChatMessageSourceObject(chatMessage);
                case 3:
                    return new ChatMessageSourceSystem();
                case 4:
                    return ChatMessageSourceUnknown.INSTANCE.getInstance();
                case 5:
                    return new ChatMessageSourceUser(chatMessage);
                case 6:
                    return new ChatMessageSourceConference(chatMessage);
                default:
                    throw new NoWhenBranchMatchedException();
            }
        }
    }
}
