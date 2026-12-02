package com.lumiyaviewer.lumiya.ui.common;

import kotlin.Metadata;

/* JADX INFO: compiled from: DismissableAdapter.kt */
/* JADX INFO: loaded from: classes8.dex */
@Metadata(d1 = {"\u0000\u001c\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0002\n\u0000\bf\u0018\u00002\u00020\u0001J\u0010\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u0005H&J\u0010\u0010\u0006\u001a\u00020\u00072\u0006\u0010\u0004\u001a\u00020\u0005H&¨\u0006\b"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/common/DismissableAdapter;", "", "canDismiss", "", "position", "", "onDismiss", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public interface DismissableAdapter {
    boolean canDismiss(int position);

    void onDismiss(int position);
}
