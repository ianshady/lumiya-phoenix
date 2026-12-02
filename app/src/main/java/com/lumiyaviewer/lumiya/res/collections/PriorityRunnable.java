package com.lumiyaviewer.lumiya.res.collections;

import com.lumiyaviewer.lumiya.utils.HasPriority;
import kotlin.Metadata;

/* JADX INFO: compiled from: PriorityRunnable.kt */
/* JADX INFO: loaded from: classes19.dex */
@Metadata(d1 = {"\u0000\u0016\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0004\b&\u0018\u00002\u00020\u00012\u00020\u0002B\r\u0012\u0006\u0010\u0003\u001a\u00020\u0004¢\u0006\u0002\u0010\u0005R\u0011\u0010\u0003\u001a\u00020\u0004¢\u0006\b\n\u0000\u001a\u0004\b\u0006\u0010\u0007¨\u0006\b"}, d2 = {"Lcom/lumiyaviewer/lumiya/res/collections/PriorityRunnable;", "Ljava/lang/Runnable;", "Lcom/lumiyaviewer/lumiya/utils/HasPriority;", "priority", "", "(I)V", "getPriority", "()I", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public abstract class PriorityRunnable implements Runnable, HasPriority {
    private final int priority;

    public PriorityRunnable(int priority) {
        this.priority = priority;
    }

    @Override // com.lumiyaviewer.lumiya.utils.HasPriority
    public final int getPriority() {
        return this.priority;
    }
}
