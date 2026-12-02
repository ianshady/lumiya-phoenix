package com.lumiyaviewer.lumiya.slproto.modules.texfetcher;

import kotlin.Metadata;

/* JADX INFO: compiled from: TextureQueueController.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000\u001a\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0002\bf\u0018\u00002\u00020\u0001J\b\u0010\u0005\u001a\u00020\u0006H&J\b\u0010\u0007\u001a\u00020\u0006H&R\u0012\u0010\u0002\u001a\u00020\u0003X¦\u0004¢\u0006\u0006\u001a\u0004\b\u0002\u0010\u0004¨\u0006\b"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/texfetcher/TextureQueueController;", "", "isFetchingPaused", "", "()Z", "pauseFetching", "", "resumeFetching", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public interface TextureQueueController {
    boolean isFetchingPaused();

    void pauseFetching();

    void resumeFetching();
}
