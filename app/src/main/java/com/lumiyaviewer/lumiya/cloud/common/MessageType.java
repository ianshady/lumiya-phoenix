package com.lumiyaviewer.lumiya.cloud.common;

import kotlin.Metadata;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

/* JADX INFO: compiled from: MessageType.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0002\b\t\b\u0086\u0081\u0002\u0018\u0000 \t2\b\u0012\u0004\u0012\u00020\u00000\u0001:\u0001\tB\u0007\b\u0002¢\u0006\u0002\u0010\u0002j\u0002\b\u0003j\u0002\b\u0004j\u0002\b\u0005j\u0002\b\u0006j\u0002\b\u0007j\u0002\b\b¨\u0006\n"}, d2 = {"Lcom/lumiyaviewer/lumiya/cloud/common/MessageType;", "", "(Ljava/lang/String;I)V", "LogSyncStart", "LogSyncStatus", "LogMessageBatch", "LogMessagesCompleted", "LogFlushMessages", "LogMessagesFlushed", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public enum MessageType {
    LogSyncStart,
    LogSyncStatus,
    LogMessageBatch,
    LogMessagesCompleted,
    LogFlushMessages,
    LogMessagesFlushed;

    public static final int CLOUD_PLUGIN_MESSAGE = 100;
    public static final int CLOUD_PLUGIN_NO_USER_RESOLUTION = 102;
    public static final int CLOUD_PLUGIN_RETRY_CONNECT = 101;
    private static final /* synthetic */ MessageType[] $VALUES = values();
    private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

    public static EnumEntries<MessageType> getEntries() {
        return $ENTRIES;
    }
}
