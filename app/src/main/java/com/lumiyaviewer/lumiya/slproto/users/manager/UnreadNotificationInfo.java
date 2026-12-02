package com.lumiyaviewer.lumiya.slproto.users.manager;

import com.google.common.base.Optional;
import com.google.common.base.Strings;
import com.google.common.collect.ImmutableList;
import com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.ui.common.ChatterFragment;
import com.lumiyaviewer.lumiya.ui.common.ConnectedActivity;
import com.lumiyaviewer.lumiya.ui.settings.NotificationType;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: UnreadNotificationInfo.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000:\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\b&\u0018\u0000 \u00122\u00020\u0001:\u0004\u0012\u0013\u0014\u0015B\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\u0003\u001a\u00020\u0004H&J\b\u0010\u0005\u001a\u00020\u0006H&J\u000e\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\t0\bH&J\u000e\u0010\n\u001a\b\u0012\u0004\u0012\u00020\t0\bH&J\b\u0010\u000b\u001a\u00020\fH&J\u000e\u0010\r\u001a\b\u0012\u0004\u0012\u00020\u000e0\bH&J\b\u0010\u000f\u001a\u00020\u0006H&J\u000e\u0010\u0010\u001a\b\u0012\u0004\u0012\u00020\u000e0\u0011H&¨\u0006\u0016"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/UnreadNotificationInfo;", "", "()V", "agentUUID", "Ljava/util/UUID;", "freshMessagesCount", "", "mostImportantFreshType", "Lcom/google/common/base/Optional;", "Lcom/lumiyaviewer/lumiya/ui/settings/NotificationType;", "mostImportantType", "objectPopupInfo", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UnreadNotificationInfo$ObjectPopupNotification;", "singleFreshSource", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UnreadNotificationInfo$UnreadMessageSource;", "totalUnreadCount", "unreadSources", "Lcom/google/common/collect/ImmutableList;", "Companion", "ObjectPopupMessage", "ObjectPopupNotification", "UnreadMessageSource", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public abstract class UnreadNotificationInfo {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);

    @JvmStatic
    public static final UnreadNotificationInfo create(UUID uuid, int i, List<? extends UnreadMessageSource> list, NotificationType notificationType, int i2, NotificationType notificationType2, UnreadMessageSource unreadMessageSource, ObjectPopupNotification objectPopupNotification) {
        return INSTANCE.create(uuid, i, list, notificationType, i2, notificationType2, unreadMessageSource, objectPopupNotification);
    }

    /* JADX INFO: renamed from: agentUUID */
    public abstract UUID getAgentUUID();

    /* JADX INFO: renamed from: freshMessagesCount */
    public abstract int getFreshMessagesCount();

    public abstract Optional<NotificationType> mostImportantFreshType();

    public abstract Optional<NotificationType> mostImportantType();

    /* JADX INFO: renamed from: objectPopupInfo */
    public abstract ObjectPopupNotification getObjectPopupInfo();

    public abstract Optional<UnreadMessageSource> singleFreshSource();

    /* JADX INFO: renamed from: totalUnreadCount */
    public abstract int getTotalUnreadCount();

    public abstract ImmutableList<UnreadMessageSource> unreadSources();

    /* JADX INFO: compiled from: UnreadNotificationInfo.kt */
    @Metadata(d1 = {"\u0000\u0014\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0003\b&\u0018\u0000 \u00062\u00020\u0001:\u0001\u0006B\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\u0003\u001a\u00020\u0004H&J\b\u0010\u0005\u001a\u00020\u0004H&¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/UnreadNotificationInfo$ObjectPopupMessage;", "", "()V", "message", "", "objectName", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static abstract class ObjectPopupMessage {

        /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
        public static final Companion INSTANCE = new Companion(null);

        @JvmStatic
        public static final ObjectPopupMessage create(String str, String str2) {
            return INSTANCE.create(str, str2);
        }

        /* JADX INFO: renamed from: message */
        public abstract String getMessage();

        /* JADX INFO: renamed from: objectName */
        public abstract String getObjectName();

        /* JADX INFO: compiled from: UnreadNotificationInfo.kt */
        @Metadata(d1 = {"\u0000\u001a\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u001c\u0010\u0003\u001a\u00020\u00042\b\u0010\u0005\u001a\u0004\u0018\u00010\u00062\b\u0010\u0007\u001a\u0004\u0018\u00010\u0006H\u0007¨\u0006\b"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/UnreadNotificationInfo$ObjectPopupMessage$Companion;", "", "()V", "create", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UnreadNotificationInfo$ObjectPopupMessage;", "str", "", "str2", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
        public static final class Companion {
            public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
                this();
            }

            private Companion() {
            }

            @JvmStatic
            public final ObjectPopupMessage create(String str, String str2) {
                String strNullToEmpty = Strings.nullToEmpty(str);
                Intrinsics.checkNotNullExpressionValue(strNullToEmpty, "nullToEmpty(...)");
                String strNullToEmpty2 = Strings.nullToEmpty(str2);
                Intrinsics.checkNotNullExpressionValue(strNullToEmpty2, "nullToEmpty(...)");
                return new AutoValue_UnreadNotificationInfo_ObjectPopupMessage(strNullToEmpty, strNullToEmpty2);
            }
        }
    }

    /* JADX INFO: compiled from: UnreadNotificationInfo.kt */
    @Metadata(d1 = {"\u0000$\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\b&\u0018\u0000 \u000b2\u00020\u0001:\u0001\u000bB\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\u0003\u001a\u00020\u0004H&J\u0006\u0010\u0005\u001a\u00020\u0006J\u000e\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\t0\bH&J\b\u0010\n\u001a\u00020\u0004H&¨\u0006\f"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/UnreadNotificationInfo$ObjectPopupNotification;", "", "()V", "freshObjectPopupsCount", "", "isEmpty", "", "lastObjectPopup", "Lcom/google/common/base/Optional;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UnreadNotificationInfo$ObjectPopupMessage;", "objectPopupsCount", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static abstract class ObjectPopupNotification {

        /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
        public static final Companion INSTANCE = new Companion(null);
        private static final ObjectPopupNotification empty;

        @JvmStatic
        public static final ObjectPopupNotification create(int i, int i2, ObjectPopupMessage objectPopupMessage) {
            return INSTANCE.create(i, i2, objectPopupMessage);
        }

        /* JADX INFO: renamed from: freshObjectPopupsCount */
        public abstract int getFreshObjectPopupsCount();

        public abstract Optional<ObjectPopupMessage> lastObjectPopup();

        /* JADX INFO: renamed from: objectPopupsCount */
        public abstract int getObjectPopupsCount();

        public final boolean isEmpty() {
            return equals(empty);
        }

        /* JADX INFO: compiled from: UnreadNotificationInfo.kt */
        @Metadata(d1 = {"\u0000\"\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\"\u0010\u0005\u001a\u00020\u00042\u0006\u0010\u0006\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\u00072\b\u0010\t\u001a\u0004\u0018\u00010\nH\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u000b"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/UnreadNotificationInfo$ObjectPopupNotification$Companion;", "", "()V", "empty", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UnreadNotificationInfo$ObjectPopupNotification;", "create", "i", "", "i2", "objectPopupMessage", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UnreadNotificationInfo$ObjectPopupMessage;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
        public static final class Companion {
            public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
                this();
            }

            private Companion() {
            }

            @JvmStatic
            public final ObjectPopupNotification create(int i, int i2, ObjectPopupMessage objectPopupMessage) {
                if (i == 0 && i2 == 0 && objectPopupMessage == null) {
                    return ObjectPopupNotification.empty;
                }
                Optional optionalFromNullable = Optional.fromNullable(objectPopupMessage);
                Intrinsics.checkNotNullExpressionValue(optionalFromNullable, "fromNullable(...)");
                return new AutoValue_UnreadNotificationInfo_ObjectPopupNotification(i, i2, optionalFromNullable);
            }
        }

        static {
            Optional optionalAbsent = Optional.absent();
            Intrinsics.checkNotNullExpressionValue(optionalAbsent, "absent(...)");
            empty = new AutoValue_UnreadNotificationInfo_ObjectPopupNotification(0, 0, optionalAbsent);
        }
    }

    /* JADX INFO: compiled from: UnreadNotificationInfo.kt */
    @Metadata(d1 = {"\u00006\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010 \n\u0002\b\u0002\b&\u0018\u0000 \u00102\u00020\u0001:\u0001\u0010B\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\u0003\u001a\u00020\u0004H&J\u000e\u0010\u0005\u001a\b\u0012\u0004\u0012\u00020\u00070\u0006H&J\u000e\u0010\b\u001a\b\u0012\u0004\u0012\u00020\n0\tH&J\b\u0010\u000b\u001a\u00020\fH&J\u0016\u0010\r\u001a\u00020\u00002\u000e\u0010\u000e\u001a\n\u0012\u0004\u0012\u00020\n\u0018\u00010\u000f¨\u0006\u0011"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/UnreadNotificationInfo$UnreadMessageSource;", "", "()V", ChatterFragment.CHATTER_ID_KEY, "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "chatterName", "Lcom/google/common/base/Optional;", "", "unreadMessages", "Lcom/google/common/collect/ImmutableList;", "Lcom/lumiyaviewer/lumiya/slproto/chat/generic/SLChatEvent;", "unreadMessagesCount", "", "withMessages", "list", "", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static abstract class UnreadMessageSource {

        /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
        public static final Companion INSTANCE = new Companion(null);

        @JvmStatic
        public static final UnreadMessageSource create(ChatterID chatterID, String str, List<? extends SLChatEvent> list, int i) {
            return INSTANCE.create(chatterID, str, list, i);
        }

        /* JADX INFO: renamed from: chatterID */
        public abstract ChatterID getChatterID();

        public abstract Optional<String> chatterName();

        public abstract ImmutableList<SLChatEvent> unreadMessages();

        /* JADX INFO: renamed from: unreadMessagesCount */
        public abstract int getUnreadMessagesCount();

        public final UnreadMessageSource withMessages(List<? extends SLChatEvent> list) {
            ChatterID chatterID = getChatterID();
            Optional<String> optionalChatterName = chatterName();
            ImmutableList immutableListCopyOf = list != null ? ImmutableList.copyOf((Collection) list) : ImmutableList.of();
            Intrinsics.checkNotNull(immutableListCopyOf);
            return new AutoValue_UnreadNotificationInfo_UnreadMessageSource(chatterID, optionalChatterName, immutableListCopyOf, getUnreadMessagesCount());
        }

        /* JADX INFO: compiled from: UnreadNotificationInfo.kt */
        @Metadata(d1 = {"\u0000.\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J2\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00062\b\u0010\u0007\u001a\u0004\u0018\u00010\b2\u000e\u0010\t\u001a\n\u0012\u0004\u0012\u00020\u000b\u0018\u00010\n2\u0006\u0010\f\u001a\u00020\rH\u0007¨\u0006\u000e"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/UnreadNotificationInfo$UnreadMessageSource$Companion;", "", "()V", "create", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UnreadNotificationInfo$UnreadMessageSource;", ChatterFragment.CHATTER_ID_KEY, "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "str", "", "list", "", "Lcom/lumiyaviewer/lumiya/slproto/chat/generic/SLChatEvent;", "i", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
        public static final class Companion {
            public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
                this();
            }

            private Companion() {
            }

            @JvmStatic
            public final UnreadMessageSource create(ChatterID chatterID, String str, List<? extends SLChatEvent> list, int i) {
                Intrinsics.checkNotNullParameter(chatterID, "chatterID");
                Optional optionalFromNullable = Optional.fromNullable(str);
                Intrinsics.checkNotNullExpressionValue(optionalFromNullable, "fromNullable(...)");
                ImmutableList immutableListCopyOf = list != null ? ImmutableList.copyOf((Collection) list) : ImmutableList.of();
                Intrinsics.checkNotNull(immutableListCopyOf);
                return new AutoValue_UnreadNotificationInfo_UnreadMessageSource(chatterID, optionalFromNullable, immutableListCopyOf, i);
            }
        }
    }

    /* JADX INFO: compiled from: UnreadNotificationInfo.kt */
    @Metadata(d1 = {"\u00006\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002JV\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\b2\u000e\u0010\t\u001a\n\u0012\u0004\u0012\u00020\u000b\u0018\u00010\n2\b\u0010\f\u001a\u0004\u0018\u00010\r2\u0006\u0010\u000e\u001a\u00020\b2\b\u0010\u000f\u001a\u0004\u0018\u00010\r2\b\u0010\u0010\u001a\u0004\u0018\u00010\u000b2\u0006\u0010\u0011\u001a\u00020\u0012H\u0007¨\u0006\u0013"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/UnreadNotificationInfo$Companion;", "", "()V", "create", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UnreadNotificationInfo;", "uuid", "Ljava/util/UUID;", "i", "", "list", "", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UnreadNotificationInfo$UnreadMessageSource;", "notificationType", "Lcom/lumiyaviewer/lumiya/ui/settings/NotificationType;", "i2", "notificationType2", "unreadMessageSource", ConnectedActivity.OBJECT_POPUP_NOTIFICATION, "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UnreadNotificationInfo$ObjectPopupNotification;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final UnreadNotificationInfo create(UUID uuid, int i, List<? extends UnreadMessageSource> list, NotificationType notificationType, int i2, NotificationType notificationType2, UnreadMessageSource unreadMessageSource, ObjectPopupNotification objectPopupNotification) {
            Intrinsics.checkNotNullParameter(uuid, "uuid");
            Intrinsics.checkNotNullParameter(objectPopupNotification, "objectPopupNotification");
            ImmutableList immutableListCopyOf = list != null ? ImmutableList.copyOf((Collection) list) : ImmutableList.of();
            Intrinsics.checkNotNull(immutableListCopyOf);
            Optional optionalFromNullable = Optional.fromNullable(notificationType);
            Intrinsics.checkNotNullExpressionValue(optionalFromNullable, "fromNullable(...)");
            Optional optionalFromNullable2 = Optional.fromNullable(notificationType2);
            Intrinsics.checkNotNullExpressionValue(optionalFromNullable2, "fromNullable(...)");
            Optional optionalFromNullable3 = Optional.fromNullable(unreadMessageSource);
            Intrinsics.checkNotNullExpressionValue(optionalFromNullable3, "fromNullable(...)");
            return new AutoValue_UnreadNotificationInfo(uuid, i, immutableListCopyOf, optionalFromNullable, i2, optionalFromNullable2, optionalFromNullable3, objectPopupNotification);
        }
    }
}
