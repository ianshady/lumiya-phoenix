package com.lumiyaviewer.lumiya.react;

import java.util.concurrent.Executor;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: RequestProcessor.kt */
/* JADX INFO: loaded from: classes14.dex */
@Metadata(d1 = {"\u0000:\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u000b\n\u0002\u0010\u0003\n\u0002\b\t\b&\u0018\u0000*\u0004\b\u0000\u0010\u0001*\u0004\b\u0001\u0010\u0002*\u0004\b\u0002\u0010\u00032\b\u0012\u0004\u0012\u0002H\u00010\u00042\u000e\u0012\u0004\u0012\u0002H\u0001\u0012\u0004\u0012\u0002H\u00030\u00052\u000e\u0012\u0004\u0012\u0002H\u0001\u0012\u0004\u0012\u0002H\u00030\u00062\b\u0012\u0004\u0012\u0002H\u00010\u0007B#\u0012\u0012\u0010\b\u001a\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010\u0005\u0012\b\u0010\t\u001a\u0004\u0018\u00010\n¢\u0006\u0002\u0010\u000bJ\"\u0010\u000e\u001a\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00020\u00062\f\u0010\f\u001a\b\u0012\u0004\u0012\u00028\u00000\u0004H\u0016J\u0016\u0010\u000f\u001a\u00020\u00102\f\u0010\f\u001a\b\u0012\u0004\u0012\u00028\u00000\u0004H\u0016J\u001f\u0010\u0011\u001a\u00020\u00122\u0006\u0010\u0013\u001a\u00028\u00002\b\u0010\u0014\u001a\u0004\u0018\u00018\u0001H\u0014¢\u0006\u0002\u0010\u0015J\u0015\u0010\u0016\u001a\u00020\u00102\u0006\u0010\u0013\u001a\u00028\u0000H\u0016¢\u0006\u0002\u0010\u0017J\u0015\u0010\u0018\u001a\u00020\u00102\u0006\u0010\u0013\u001a\u00028\u0000H\u0016¢\u0006\u0002\u0010\u0017J\u001d\u0010\u0019\u001a\u00020\u00102\u0006\u0010\u0013\u001a\u00028\u00002\u0006\u0010\u001a\u001a\u00028\u0002H\u0016¢\u0006\u0002\u0010\u001bJ\u001d\u0010\u001c\u001a\u00020\u00102\u0006\u0010\u0013\u001a\u00028\u00002\u0006\u0010\u001d\u001a\u00020\u001eH\u0016¢\u0006\u0002\u0010\u001fJ\u0017\u0010 \u001a\u0004\u0018\u00018\u00012\u0006\u0010\u0013\u001a\u00028\u0000H$¢\u0006\u0002\u0010!J\u0013\u0010\"\u001a\u00020\u00102\u0006\u0010\u0013\u001a\u00028\u0000¢\u0006\u0002\u0010\u0017J\u001d\u0010#\u001a\u00028\u00012\u0006\u0010\u0013\u001a\u00028\u00002\u0006\u0010\u001a\u001a\u00028\u0002H$¢\u0006\u0002\u0010$J\u0015\u0010%\u001a\u00020\u00102\u0006\u0010\u0013\u001a\u00028\u0000H\u0016¢\u0006\u0002\u0010\u0017J\u0013\u0010&\u001a\u00020\u00102\u0006\u0010\u0013\u001a\u00028\u0000¢\u0006\u0002\u0010\u0017R\u0010\u0010\t\u001a\u0004\u0018\u00010\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u0016\u0010\f\u001a\n\u0012\u0004\u0012\u00028\u0000\u0018\u00010\u0004X\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\r\u001a\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010\u0006X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006'"}, d2 = {"Lcom/lumiyaviewer/lumiya/react/RequestProcessor;", "K", "Tup", "Tdown", "Lcom/lumiyaviewer/lumiya/react/RequestHandler;", "Lcom/lumiyaviewer/lumiya/react/RequestSource;", "Lcom/lumiyaviewer/lumiya/react/ResultHandler;", "Lcom/lumiyaviewer/lumiya/react/Refreshable;", "requestSource", "executor", "Ljava/util/concurrent/Executor;", "(Lcom/lumiyaviewer/lumiya/react/RequestSource;Ljava/util/concurrent/Executor;)V", "requestHandler", "resultHandler", "attachRequestHandler", "detachRequestHandler", "", "isRequestComplete", "", "key", "result", "(Ljava/lang/Object;Ljava/lang/Object;)Z", "onRequest", "(Ljava/lang/Object;)V", "onRequestCancelled", "onResultData", "data", "(Ljava/lang/Object;Ljava/lang/Object;)V", "onResultError", "error", "", "(Ljava/lang/Object;Ljava/lang/Throwable;)V", "processRequest", "(Ljava/lang/Object;)Ljava/lang/Object;", "processRequestInternal", "processResult", "(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;", "requestUpdate", "requestUpdateInternal", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public abstract class RequestProcessor<K, Tup, Tdown> implements RequestHandler<K>, RequestSource<K, Tdown>, ResultHandler<K, Tdown>, Refreshable<K> {
    private final Executor executor;
    private RequestHandler<K> requestHandler;
    private final ResultHandler<K, Tup> resultHandler;

    protected abstract Tup processRequest(K key);

    protected abstract Tup processResult(K key, Tdown data);

    public RequestProcessor(RequestSource<K, Tup> requestSource, Executor executor) {
        Intrinsics.checkNotNullParameter(requestSource, "requestSource");
        this.executor = executor;
        this.resultHandler = requestSource.attachRequestHandler(this);
    }

    public final void processRequestInternal(K key) {
        Tup tupProcessRequest = processRequest(key);
        if (tupProcessRequest != null) {
            this.resultHandler.onResultData(key, tupProcessRequest);
        }
        if (isRequestComplete(key, tupProcessRequest) || this.requestHandler == null) {
            return;
        }
        RequestHandler<K> requestHandler = this.requestHandler;
        Intrinsics.checkNotNull(requestHandler);
        requestHandler.onRequest(key);
    }

    public final void requestUpdateInternal(K key) {
        RequestHandler<K> requestHandler = this.requestHandler;
        if (requestHandler != null) {
            requestHandler.onRequest(key);
        }
    }

    @Override // com.lumiyaviewer.lumiya.react.RequestSource
    public ResultHandler<K, Tdown> attachRequestHandler(RequestHandler<K> requestHandler) {
        Intrinsics.checkNotNullParameter(requestHandler, "requestHandler");
        this.requestHandler = requestHandler;
        return this;
    }

    @Override // com.lumiyaviewer.lumiya.react.RequestSource
    public void detachRequestHandler(RequestHandler<K> requestHandler) {
        Intrinsics.checkNotNullParameter(requestHandler, "requestHandler");
        if (this.requestHandler == requestHandler) {
            this.requestHandler = null;
        }
    }

    protected boolean isRequestComplete(K key, Tup result) {
        return result != null;
    }

    @Override // com.lumiyaviewer.lumiya.react.RequestHandler
    public void onRequest(final K key) {
        Executor exec = this.executor;
        if (exec != null) {
            exec.execute(new Runnable() { // from class: com.lumiyaviewer.lumiya.react.RequestProcessor$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    RequestProcessor.onRequest$lambda$0(RequestProcessor.this, key);
                }
            });
        } else {
            processRequestInternal(key);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onRequest$lambda$0(RequestProcessor this$0, Object $key) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.processRequestInternal($key);
    }

    @Override // com.lumiyaviewer.lumiya.react.RequestHandler
    public void onRequestCancelled(K key) {
        RequestHandler<K> requestHandler = this.requestHandler;
        if (requestHandler != null) {
            requestHandler.onRequestCancelled(key);
        }
    }

    @Override // com.lumiyaviewer.lumiya.react.ResultHandler
    public void onResultData(final K key, final Tdown data) {
        Executor exec = this.executor;
        if (exec != null) {
            exec.execute(new Runnable() { // from class: com.lumiyaviewer.lumiya.react.RequestProcessor$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    RequestProcessor.onResultData$lambda$1(RequestProcessor.this, key, data);
                }
            });
        } else {
            this.resultHandler.onResultData(key, processResult(key, data));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onResultData$lambda$1(RequestProcessor this$0, Object obj, Object obj2) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.resultHandler.onResultData(obj, this$0.processResult(obj, obj2));
    }

    @Override // com.lumiyaviewer.lumiya.react.ResultHandler
    public void onResultError(K key, Throwable error) {
        Intrinsics.checkNotNullParameter(error, "error");
        this.resultHandler.onResultError(key, error);
    }

    @Override // com.lumiyaviewer.lumiya.react.Refreshable
    public void requestUpdate(final K key) {
        Executor exec = this.executor;
        if (exec != null) {
            exec.execute(new Runnable() { // from class: com.lumiyaviewer.lumiya.react.RequestProcessor$$ExternalSyntheticLambda2
                @Override // java.lang.Runnable
                public final void run() {
                    RequestProcessor.requestUpdate$lambda$2(RequestProcessor.this, key);
                }
            });
        } else {
            requestUpdateInternal(key);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void requestUpdate$lambda$2(RequestProcessor this$0, Object $key) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.requestUpdateInternal($key);
    }
}
