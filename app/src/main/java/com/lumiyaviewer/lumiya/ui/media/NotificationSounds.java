package com.lumiyaviewer.lumiya.ui.media;

import android.net.Uri;
import com.google.common.collect.ImmutableMap;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.ui.settings.NotificationType;
import kotlin.Metadata;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: NotificationSounds.kt */
/* JADX INFO: loaded from: classes9.dex */
@Metadata(d1 = {"\u0000\u001a\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0000\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0005\b\u0086\u0081\u0002\u0018\u0000 \u000b2\b\u0012\u0004\u0012\u00020\u00000\u0001:\u0001\u000bB\u000f\b\u0002\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u0006\u0010\u0005\u001a\u00020\u0003J\u0006\u0010\u0006\u001a\u00020\u0007R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000j\u0002\b\bj\u0002\b\tj\u0002\b\n¨\u0006\f"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/media/NotificationSounds;", "", "resourceId", "", "(Ljava/lang/String;II)V", "getResourceId", "getUri", "Landroid/net/Uri;", "LocalChat", "IM", "Group", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public enum NotificationSounds {
    LocalChat(R.raw.lumiya_local_chat_message),
    IM(R.raw.lumiya_private_message),
    Group(R.raw.lumiya_group_message);

    public static final ImmutableMap<NotificationType, NotificationSounds> defaultSounds;
    private final int resourceId;
    private static final /* synthetic */ NotificationSounds[] $VALUES = values();
    private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);

    public static EnumEntries<NotificationSounds> getEntries() {
        return $ENTRIES;
    }

    @JvmStatic
    public static final Uri getResourceUri(int i) {
        return INSTANCE.getResourceUri(i);
    }

    NotificationSounds(int resourceId) {
        this.resourceId = resourceId;
    }

    static {
        ImmutableMap<NotificationType, NotificationSounds> immutableMapOf = ImmutableMap.of(NotificationType.LocalChat, LocalChat, NotificationType.Private, IM, NotificationType.Group, Group);
        Intrinsics.checkNotNullExpressionValue(immutableMapOf, "of(...)");
        defaultSounds = immutableMapOf;
    }

    public final int getResourceId() {
        return this.resourceId;
    }

    public final Uri getUri() {
        return INSTANCE.getResourceUri(this.resourceId);
    }

    /* JADX INFO: compiled from: NotificationSounds.kt */
    @Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0010\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\nH\u0007R\u001c\u0010\u0003\u001a\u000e\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\u00060\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\u000b"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/media/NotificationSounds$Companion;", "", "()V", "defaultSounds", "Lcom/google/common/collect/ImmutableMap;", "Lcom/lumiyaviewer/lumiya/ui/settings/NotificationType;", "Lcom/lumiyaviewer/lumiya/ui/media/NotificationSounds;", "getResourceUri", "Landroid/net/Uri;", "resourceId", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final Uri getResourceUri(int resourceId) {
            Uri uri = Uri.parse("android.resource://com.lumiyaviewer.lumiya/" + resourceId);
            Intrinsics.checkNotNullExpressionValue(uri, "parse(...)");
            return uri;
        }
    }
}
