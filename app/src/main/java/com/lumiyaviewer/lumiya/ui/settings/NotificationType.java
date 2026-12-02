package com.lumiyaviewer.lumiya.ui.settings;

import com.google.common.collect.ImmutableList;
import kotlin.Metadata;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: NotificationType.kt */
/* JADX INFO: loaded from: classes8.dex */
@Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0012\b\u0086\u0081\u0002\u0018\u0000 \u00162\b\u0012\u0004\u0012\u00020\u00000\u0001:\u0001\u0016B?\b\u0002\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0005\u0012\u0006\u0010\u0007\u001a\u00020\u0005\u0012\u0006\u0010\b\u001a\u00020\u0005\u0012\u0006\u0010\t\u001a\u00020\u0005\u0012\u0006\u0010\n\u001a\u00020\u0005¢\u0006\u0002\u0010\u000bJ\u0006\u0010\f\u001a\u00020\u0005J\u0006\u0010\r\u001a\u00020\u0005J\u0006\u0010\u000e\u001a\u00020\u0005J\u0006\u0010\u000f\u001a\u00020\u0005J\u0006\u0010\u0010\u001a\u00020\u0005J\u0006\u0010\u0011\u001a\u00020\u0003J\u0006\u0010\u0012\u001a\u00020\u0005R\u000e\u0010\n\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000j\u0002\b\u0013j\u0002\b\u0014j\u0002\b\u0015¨\u0006\u0017"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/settings/NotificationType;", "", "priority", "", "prefScreenKey", "", "enableKey", "playSoundKey", "ringtoneKey", "blinkKey", "blinkColorKey", "(Ljava/lang/String;IILjava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V", "getBlinkColorKey", "getBlinkKey", "getEnableKey", "getPlaySoundKey", "getPrefScreenKey", "getPriority", "getRingtoneKey", "LocalChat", "Private", "Group", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public enum NotificationType {
    LocalChat(0, "notify_local_chat", "enableNotifyLocalChat", "soundOnLocalChat", "notifySoundLocalChat", "notifyLEDchatIMs", "notifyLEDColorChatIMs"),
    Private(2, "notify_private_im", "enableNotifyPrivateIM", "soundOnPrivateIM", "notifySoundPrivateIM", "notifyLEDprivateIMs", "notifyLEDColorPrivateIMs"),
    Group(1, "notify_group_messages", "enableNotifyGroupMessage", "soundOnGroupMessage", "notifySoundGroupMessage", "notifyLEDgroupMessages", "notifyLEDColorGroupMessages");

    public static final ImmutableList<NotificationType> VALUES;
    public static final ImmutableList<NotificationType> VALUES_BY_DESCENDING_PRIORITY;
    private final String blinkColorKey;
    private final String blinkKey;
    private final String enableKey;
    private final String playSoundKey;
    private final String prefScreenKey;
    private final int priority;
    private final String ringtoneKey;
    private static final /* synthetic */ NotificationType[] $VALUES = values();
    private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

    public static EnumEntries<NotificationType> getEntries() {
        return $ENTRIES;
    }

    NotificationType(int priority, String prefScreenKey, String enableKey, String playSoundKey, String ringtoneKey, String blinkKey, String blinkColorKey) {
        this.priority = priority;
        this.prefScreenKey = prefScreenKey;
        this.enableKey = enableKey;
        this.playSoundKey = playSoundKey;
        this.ringtoneKey = ringtoneKey;
        this.blinkKey = blinkKey;
        this.blinkColorKey = blinkColorKey;
    }

    static {
        ImmutableList<NotificationType> immutableListCopyOf = ImmutableList.copyOf(values());
        Intrinsics.checkNotNullExpressionValue(immutableListCopyOf, "copyOf(...)");
        VALUES = immutableListCopyOf;
        ImmutableList<NotificationType> immutableListOf = ImmutableList.of(Private, Group, LocalChat);
        Intrinsics.checkNotNullExpressionValue(immutableListOf, "of(...)");
        VALUES_BY_DESCENDING_PRIORITY = immutableListOf;
    }

    public final String getBlinkColorKey() {
        return this.blinkColorKey;
    }

    public final String getBlinkKey() {
        return this.blinkKey;
    }

    public final String getEnableKey() {
        return this.enableKey;
    }

    public final String getPlaySoundKey() {
        return this.playSoundKey;
    }

    public final String getPrefScreenKey() {
        return this.prefScreenKey;
    }

    public final int getPriority() {
        return this.priority;
    }

    public final String getRingtoneKey() {
        return this.ringtoneKey;
    }
}
