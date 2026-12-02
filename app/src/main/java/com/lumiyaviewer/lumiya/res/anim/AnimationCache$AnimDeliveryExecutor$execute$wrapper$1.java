package com.lumiyaviewer.lumiya.res.anim;

import com.lumiyaviewer.lumiya.res.collections.WeakQueue;
import kotlin.Metadata;

/* JADX INFO: compiled from: AnimationCache.kt */
/* JADX INFO: loaded from: classes13.dex */
@Metadata(d1 = {"\u0000\u0015\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000*\u0001\u0000\b\n\u0018\u00002\u00020\u00012\u00020\u0002J\b\u0010\u0003\u001a\u00020\u0004H\u0016¨\u0006\u0005"}, d2 = {"com/lumiyaviewer/lumiya/res/anim/AnimationCache$AnimDeliveryExecutor$execute$wrapper$1", "Ljava/lang/Runnable;", "Lcom/lumiyaviewer/lumiya/res/collections/WeakQueue$HighPriority;", "run", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class AnimationCache$AnimDeliveryExecutor$execute$wrapper$1 implements Runnable, WeakQueue.HighPriority {
    final /* synthetic */ Runnable $command;

    AnimationCache$AnimDeliveryExecutor$execute$wrapper$1(Runnable $command) {
        this.$command = $command;
    }

    @Override // java.lang.Runnable
    public void run() {
        try {
            this.$command.run();
        } finally {
            AnimationCache.AnimDeliveryExecutor.liveWrappers.remove(this);
        }
    }
}
