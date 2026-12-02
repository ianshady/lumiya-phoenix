package com.lumiyaviewer.lumiya.ui.common.loadmon;

import androidx.core.app.NotificationCompat;
import kotlin.Metadata;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

/* JADX INFO: compiled from: Loadable.kt */
/* JADX INFO: loaded from: classes19.dex */
@Metadata(d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\bf\u0018\u00002\u00020\u0001:\u0002\b\tJ\u0010\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u0005H&J\b\u0010\u0006\u001a\u00020\u0007H&¨\u0006\n"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/common/loadmon/Loadable;", "", "addLoadableStatusListener", "", "loadableStatusListener", "Lcom/lumiyaviewer/lumiya/ui/common/loadmon/Loadable$LoadableStatusListener;", "getLoadableStatus", "Lcom/lumiyaviewer/lumiya/ui/common/loadmon/Loadable$Status;", "LoadableStatusListener", "Status", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public interface Loadable {

    /* JADX INFO: compiled from: Loadable.kt */
    @Metadata(d1 = {"\u0000\u001c\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\bæ\u0080\u0001\u0018\u00002\u00020\u0001J\u0018\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u0007H&¨\u0006\b"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/common/loadmon/Loadable$LoadableStatusListener;", "", "onLoadableStatusChange", "", "loadable", "Lcom/lumiyaviewer/lumiya/ui/common/loadmon/Loadable;", NotificationCompat.CATEGORY_STATUS, "Lcom/lumiyaviewer/lumiya/ui/common/loadmon/Loadable$Status;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public interface LoadableStatusListener {
        void onLoadableStatusChange(Loadable loadable, Status status);
    }

    /* JADX INFO: compiled from: Loadable.kt */
    @Metadata(d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0002\b\u0006\b\u0086\u0081\u0002\u0018\u00002\b\u0012\u0004\u0012\u00020\u00000\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002j\u0002\b\u0003j\u0002\b\u0004j\u0002\b\u0005j\u0002\b\u0006¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/common/loadmon/Loadable$Status;", "", "(Ljava/lang/String;I)V", "Idle", "Loading", "Loaded", "Error", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public enum Status {
        Idle,
        Loading,
        Loaded,
        Error;

        private static final /* synthetic */ Status[] $VALUES = values();
        private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

        public static EnumEntries<Status> getEntries() {
            return $ENTRIES;
        }
    }

    void addLoadableStatusListener(LoadableStatusListener loadableStatusListener);

    Status getLoadableStatus();
}
