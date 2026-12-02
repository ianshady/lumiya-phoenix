package com.lumiyaviewer.lumiya.react;

import java.util.concurrent.Executor;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: AsyncRequestHandler.kt */
/* JADX INFO: loaded from: classes14.dex */
@Metadata(d1 = {"\u0000\u001c\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0002\b\u0004\b\u0016\u0018\u0000*\u0004\b\u0000\u0010\u00012\b\u0012\u0004\u0012\u0002H\u00010\u0002B\u001b\u0012\u0006\u0010\u0003\u001a\u00020\u0004\u0012\f\u0010\u0005\u001a\b\u0012\u0004\u0012\u00028\u00000\u0002¢\u0006\u0002\u0010\u0006J\u0015\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00028\u0000H\u0016¢\u0006\u0002\u0010\nJ\u0015\u0010\u000b\u001a\u00020\b2\u0006\u0010\t\u001a\u00028\u0000H\u0016¢\u0006\u0002\u0010\nR\u0014\u0010\u0005\u001a\b\u0012\u0004\u0012\u00028\u00000\u0002X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\f"}, d2 = {"Lcom/lumiyaviewer/lumiya/react/AsyncRequestHandler;", "K", "Lcom/lumiyaviewer/lumiya/react/RequestHandler;", "executor", "Ljava/util/concurrent/Executor;", "baseHandler", "(Ljava/util/concurrent/Executor;Lcom/lumiyaviewer/lumiya/react/RequestHandler;)V", "onRequest", "", "key", "(Ljava/lang/Object;)V", "onRequestCancelled", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class AsyncRequestHandler<K> implements RequestHandler<K> {
    private final RequestHandler<K> baseHandler;
    private final Executor executor;

    public AsyncRequestHandler(Executor executor, RequestHandler<K> baseHandler) {
        Intrinsics.checkNotNullParameter(executor, "executor");
        Intrinsics.checkNotNullParameter(baseHandler, "baseHandler");
        this.executor = executor;
        this.baseHandler = baseHandler;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onRequest$lambda$0(AsyncRequestHandler this$0, Object $key) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.baseHandler.onRequest($key);
    }

    @Override // com.lumiyaviewer.lumiya.react.RequestHandler
    public void onRequest(final K key) {
        this.executor.execute(new Runnable() { // from class: com.lumiyaviewer.lumiya.react.AsyncRequestHandler$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                AsyncRequestHandler.onRequest$lambda$0(AsyncRequestHandler.this, key);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onRequestCancelled$lambda$1(AsyncRequestHandler this$0, Object $key) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.baseHandler.onRequestCancelled($key);
    }

    @Override // com.lumiyaviewer.lumiya.react.RequestHandler
    public void onRequestCancelled(final K key) {
        this.executor.execute(new Runnable() { // from class: com.lumiyaviewer.lumiya.react.AsyncRequestHandler$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                AsyncRequestHandler.onRequestCancelled$lambda$1(AsyncRequestHandler.this, key);
            }
        });
    }
}
