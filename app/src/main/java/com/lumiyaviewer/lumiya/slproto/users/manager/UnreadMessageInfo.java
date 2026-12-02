package com.lumiyaviewer.lumiya.slproto.users.manager;

import androidx.core.app.NotificationCompat;
import com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;

/* JADX INFO: compiled from: UnreadMessageInfo.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000\u001a\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\b&\u0018\u0000 \u00072\u00020\u0001:\u0001\u0007B\u0005¢\u0006\u0002\u0010\u0002J\n\u0010\u0003\u001a\u0004\u0018\u00010\u0004H&J\b\u0010\u0005\u001a\u00020\u0006H&¨\u0006\b"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/UnreadMessageInfo;", "", "()V", "lastMessage", "Lcom/lumiyaviewer/lumiya/slproto/chat/generic/SLChatEvent;", "unreadCount", "", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public abstract class UnreadMessageInfo {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);

    @JvmStatic
    public static final UnreadMessageInfo create(int i, SLChatEvent sLChatEvent) {
        return INSTANCE.create(i, sLChatEvent);
    }

    /* JADX INFO: renamed from: lastMessage */
    public abstract SLChatEvent getLastMessage();

    /* JADX INFO: renamed from: unreadCount */
    public abstract int getUnreadCount();

    /* JADX INFO: compiled from: UnreadMessageInfo.kt */
    @Metadata(d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u001a\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00062\b\u0010\u0007\u001a\u0004\u0018\u00010\bH\u0007¨\u0006\t"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/UnreadMessageInfo$Companion;", "", "()V", "create", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UnreadMessageInfo;", "count", "", NotificationCompat.CATEGORY_EVENT, "Lcom/lumiyaviewer/lumiya/slproto/chat/generic/SLChatEvent;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final UnreadMessageInfo create(int count, SLChatEvent event) {
            return new AutoValue_UnreadMessageInfo(count, event);
        }
    }
}
