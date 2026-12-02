package com.lumiyaviewer.lumiya.react;

import androidx.exifinterface.media.ExifInterface;
import java.util.concurrent.Executor;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: RequestOperator.kt */
/* JADX INFO: loaded from: classes14.dex */
@Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0006\b&\u0018\u0000*\u0004\b\u0000\u0010\u0001*\u0004\b\u0001\u0010\u00022\b\u0012\u0004\u0012\u0002H\u00010\u0003B5\b\u0007\u0012\f\u0010\u0004\u001a\b\u0012\u0004\u0012\u00028\u00000\u0003\u0012\u0012\u0010\u0005\u001a\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010\u0006\u0012\n\b\u0002\u0010\u0007\u001a\u0004\u0018\u00010\b¢\u0006\u0002\u0010\tJ\u0015\u0010\n\u001a\u00020\u000b2\u0006\u0010\f\u001a\u00028\u0000H\u0016¢\u0006\u0002\u0010\rJ\u0015\u0010\u000e\u001a\u00020\u000b2\u0006\u0010\f\u001a\u00028\u0000H\u0016¢\u0006\u0002\u0010\rJ\u0017\u0010\u000f\u001a\u0004\u0018\u00018\u00012\u0006\u0010\f\u001a\u00028\u0000H$¢\u0006\u0002\u0010\u0010R\u0010\u0010\u0007\u001a\u0004\u0018\u00010\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u0005\u001a\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u0004\u001a\b\u0012\u0004\u0012\u00028\u00000\u0003X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0011"}, d2 = {"Lcom/lumiyaviewer/lumiya/react/RequestOperator;", "K", ExifInterface.GPS_DIRECTION_TRUE, "Lcom/lumiyaviewer/lumiya/react/RequestHandler;", "toHandler", "resultHandler", "Lcom/lumiyaviewer/lumiya/react/ResultHandler;", "executor", "Ljava/util/concurrent/Executor;", "(Lcom/lumiyaviewer/lumiya/react/RequestHandler;Lcom/lumiyaviewer/lumiya/react/ResultHandler;Ljava/util/concurrent/Executor;)V", "onRequest", "", "key", "(Ljava/lang/Object;)V", "onRequestCancelled", "processRequest", "(Ljava/lang/Object;)Ljava/lang/Object;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public abstract class RequestOperator<K, T> implements RequestHandler<K> {
    private final Executor executor;
    private final ResultHandler<K, T> resultHandler;
    private final RequestHandler<K> toHandler;

    /* JADX WARN: 'this' call moved to the top of the method (can break code semantics) */
    public RequestOperator(RequestHandler<K> toHandler, ResultHandler<K, T> resultHandler) {
        this(toHandler, resultHandler, null, 4, null);
        Intrinsics.checkNotNullParameter(toHandler, "toHandler");
        Intrinsics.checkNotNullParameter(resultHandler, "resultHandler");
    }

    protected abstract T processRequest(K key);

    public RequestOperator(RequestHandler<K> toHandler, ResultHandler<K, T> resultHandler, Executor executor) {
        Intrinsics.checkNotNullParameter(toHandler, "toHandler");
        Intrinsics.checkNotNullParameter(resultHandler, "resultHandler");
        this.toHandler = toHandler;
        this.resultHandler = resultHandler;
        this.executor = executor;
    }

    public /* synthetic */ RequestOperator(RequestHandler requestHandler, ResultHandler resultHandler, Executor executor, int i, DefaultConstructorMarker defaultConstructorMarker) {
        this(requestHandler, resultHandler, (i & 4) != 0 ? null : executor);
    }

    @Override // com.lumiyaviewer.lumiya.react.RequestHandler
    public void onRequest(final K key) {
        Executor exec = this.executor;
        if (exec != null) {
            exec.execute(new Runnable() { // from class: com.lumiyaviewer.lumiya.react.RequestOperator$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    RequestOperator.onRequest$lambda$0(RequestOperator.this, key);
                }
            });
            return;
        }
        T tProcessRequest = processRequest(key);
        if (tProcessRequest != null) {
            this.resultHandler.onResultData(key, tProcessRequest);
        } else {
            this.toHandler.onRequest(key);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onRequest$lambda$0(RequestOperator this$0, Object obj) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Object objProcessRequest = this$0.processRequest(obj);
        if (objProcessRequest != null) {
            this$0.resultHandler.onResultData(obj, objProcessRequest);
        } else {
            this$0.toHandler.onRequest(obj);
        }
    }

    @Override // com.lumiyaviewer.lumiya.react.RequestHandler
    public void onRequestCancelled(final K key) {
        Executor exec = this.executor;
        if (exec != null) {
            exec.execute(new Runnable() { // from class: com.lumiyaviewer.lumiya.react.RequestOperator$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    RequestOperator.onRequestCancelled$lambda$1(RequestOperator.this, key);
                }
            });
        } else {
            this.toHandler.onRequestCancelled(key);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onRequestCancelled$lambda$1(RequestOperator this$0, Object $key) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.toHandler.onRequestCancelled($key);
    }
}
