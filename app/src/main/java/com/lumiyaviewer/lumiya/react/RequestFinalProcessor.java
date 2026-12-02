package com.lumiyaviewer.lumiya.react;

import androidx.exifinterface.media.ExifInterface;
import java.util.concurrent.Executor;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: RequestFinalProcessor.kt */
/* JADX INFO: loaded from: classes14.dex */
@Metadata(d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\n\b&\u0018\u0000*\u0004\b\u0000\u0010\u0001*\u0004\b\u0001\u0010\u00022\b\u0012\u0004\u0012\u0002H\u00010\u0003B#\u0012\u0012\u0010\u0004\u001a\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010\u0005\u0012\b\u0010\u0006\u001a\u0004\u0018\u00010\u0007¢\u0006\u0002\u0010\bJ\u0015\u0010\u000b\u001a\u00020\f2\u0006\u0010\r\u001a\u00028\u0000H\u0016¢\u0006\u0002\u0010\u000eJ\u001f\u0010\u000f\u001a\u00020\f2\u0006\u0010\r\u001a\u00028\u00002\b\u0010\u0010\u001a\u0004\u0018\u00018\u0001H\u0002¢\u0006\u0002\u0010\u0011J\u0015\u0010\u0012\u001a\u00020\f2\u0006\u0010\r\u001a\u00028\u0000H\u0016¢\u0006\u0002\u0010\u000eJ\u0015\u0010\u0013\u001a\u00020\f2\u0006\u0010\r\u001a\u00028\u0000H\u0016¢\u0006\u0002\u0010\u000eJ\u0017\u0010\u0014\u001a\u0004\u0018\u00018\u00012\u0006\u0010\r\u001a\u00028\u0000H$¢\u0006\u0002\u0010\u0015R\u0010\u0010\u0006\u001a\u0004\u0018\u00010\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\t\u001a\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010\nX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0016"}, d2 = {"Lcom/lumiyaviewer/lumiya/react/RequestFinalProcessor;", "K", ExifInterface.GPS_DIRECTION_TRUE, "Lcom/lumiyaviewer/lumiya/react/RequestHandler;", "requestSource", "Lcom/lumiyaviewer/lumiya/react/RequestSource;", "executor", "Ljava/util/concurrent/Executor;", "(Lcom/lumiyaviewer/lumiya/react/RequestSource;Ljava/util/concurrent/Executor;)V", "resultHandler", "Lcom/lumiyaviewer/lumiya/react/ResultHandler;", "cancelRequest", "", "key", "(Ljava/lang/Object;)V", "deliverResult", "result", "(Ljava/lang/Object;Ljava/lang/Object;)V", "onRequest", "onRequestCancelled", "processRequest", "(Ljava/lang/Object;)Ljava/lang/Object;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public abstract class RequestFinalProcessor<K, T> implements RequestHandler<K> {
    private final Executor executor;
    private final ResultHandler<K, T> resultHandler;

    protected abstract T processRequest(K key) throws Throwable;

    public RequestFinalProcessor(RequestSource<K, T> requestSource, Executor executor) {
        Intrinsics.checkNotNullParameter(requestSource, "requestSource");
        this.executor = executor;
        this.resultHandler = requestSource.attachRequestHandler(this);
    }

    public void cancelRequest(K key) {
    }

    @Override // com.lumiyaviewer.lumiya.react.RequestHandler
    public void onRequest(final K key) {
        Executor exec = this.executor;
        if (exec != null) {
            exec.execute(new Runnable() { // from class: com.lumiyaviewer.lumiya.react.RequestFinalProcessor$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    RequestFinalProcessor.onRequest$lambda$0(RequestFinalProcessor.this, key);
                }
            });
            return;
        }
        try {
            deliverResult(key, processRequest(key));
        } catch (Throwable th) {
            this.resultHandler.onResultError(key, th);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Multi-variable type inference failed */
    public static final void onRequest$lambda$0(RequestFinalProcessor this$0, Object $key) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        try {
            this$0.deliverResult($key, this$0.processRequest($key));
        } catch (Throwable th) {
            this$0.resultHandler.onResultError($key, th);
        }
    }

    @Override // com.lumiyaviewer.lumiya.react.RequestHandler
    public void onRequestCancelled(final K key) {
        Executor exec = this.executor;
        if (exec != null) {
            exec.execute(new Runnable() { // from class: com.lumiyaviewer.lumiya.react.RequestFinalProcessor$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    RequestFinalProcessor.onRequestCancelled$lambda$1(RequestFinalProcessor.this, key);
                }
            });
        } else {
            cancelRequest(key);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onRequestCancelled$lambda$1(RequestFinalProcessor this$0, Object $key) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.cancelRequest($key);
    }

    private final void deliverResult(K key, T result) {
        this.resultHandler.onResultData(key, result);
    }
}
