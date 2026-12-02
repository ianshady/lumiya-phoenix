package com.lumiyaviewer.lumiya.react;

import java.util.concurrent.Executor;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ResultOperator.kt */
/* JADX INFO: loaded from: classes14.dex */
@Metadata(d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\u0002\n\u0002\b\u0004\n\u0002\u0010\u0003\n\u0002\b\u0002\b&\u0018\u0000*\u0004\b\u0000\u0010\u0001*\u0004\b\u0001\u0010\u0002*\u0004\b\u0002\u0010\u00032\u000e\u0012\u0004\u0012\u0002H\u0001\u0012\u0004\u0012\u0002H\u00020\u0004B'\b\u0007\u0012\u0012\u0010\u0005\u001a\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00020\u0004\u0012\n\b\u0002\u0010\u0006\u001a\u0004\u0018\u00010\u0007¢\u0006\u0002\u0010\bJ\u0015\u0010\t\u001a\u00028\u00022\u0006\u0010\n\u001a\u00028\u0001H$¢\u0006\u0002\u0010\u000bJ\u001d\u0010\f\u001a\u00020\r2\u0006\u0010\u000e\u001a\u00028\u00002\u0006\u0010\n\u001a\u00028\u0001H\u0016¢\u0006\u0002\u0010\u000fJ\u001d\u0010\u0010\u001a\u00020\r2\u0006\u0010\u000e\u001a\u00028\u00002\u0006\u0010\u0011\u001a\u00020\u0012H\u0016¢\u0006\u0002\u0010\u0013R\u0010\u0010\u0006\u001a\u0004\u0018\u00010\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u0005\u001a\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00020\u0004X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0014"}, d2 = {"Lcom/lumiyaviewer/lumiya/react/ResultOperator;", "K", "Tin", "Tout", "Lcom/lumiyaviewer/lumiya/react/ResultHandler;", "toHandler", "executor", "Ljava/util/concurrent/Executor;", "(Lcom/lumiyaviewer/lumiya/react/ResultHandler;Ljava/util/concurrent/Executor;)V", "onData", "data", "(Ljava/lang/Object;)Ljava/lang/Object;", "onResultData", "", "key", "(Ljava/lang/Object;Ljava/lang/Object;)V", "onResultError", "error", "", "(Ljava/lang/Object;Ljava/lang/Throwable;)V", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public abstract class ResultOperator<K, Tin, Tout> implements ResultHandler<K, Tin> {
    private final Executor executor;
    private final ResultHandler<K, Tout> toHandler;

    /* JADX WARN: 'this' call moved to the top of the method (can break code semantics) */
    /* JADX WARN: Multi-variable type inference failed */
    public ResultOperator(ResultHandler<K, Tout> toHandler) {
        this(toHandler, null, 2, null);
        Intrinsics.checkNotNullParameter(toHandler, "toHandler");
    }

    protected abstract Tout onData(Tin data);

    public ResultOperator(ResultHandler<K, Tout> toHandler, Executor executor) {
        Intrinsics.checkNotNullParameter(toHandler, "toHandler");
        this.toHandler = toHandler;
        this.executor = executor;
    }

    public /* synthetic */ ResultOperator(ResultHandler resultHandler, Executor executor, int i, DefaultConstructorMarker defaultConstructorMarker) {
        this(resultHandler, (i & 2) != 0 ? null : executor);
    }

    @Override // com.lumiyaviewer.lumiya.react.ResultHandler
    public void onResultData(final K key, final Tin data) {
        Executor exec = this.executor;
        if (exec != null) {
            exec.execute(new Runnable() { // from class: com.lumiyaviewer.lumiya.react.ResultOperator$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    ResultOperator.onResultData$lambda$0(ResultOperator.this, key, data);
                }
            });
        } else {
            this.toHandler.onResultData(key, onData(data));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onResultData$lambda$0(ResultOperator this$0, Object obj, Object obj2) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.toHandler.onResultData(obj, this$0.onData(obj2));
    }

    @Override // com.lumiyaviewer.lumiya.react.ResultHandler
    public void onResultError(final K key, final Throwable error) {
        Intrinsics.checkNotNullParameter(error, "error");
        Executor exec = this.executor;
        if (exec != null) {
            exec.execute(new Runnable() { // from class: com.lumiyaviewer.lumiya.react.ResultOperator$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    ResultOperator.onResultError$lambda$1(ResultOperator.this, key, error);
                }
            });
        } else {
            this.toHandler.onResultError(key, error);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onResultError$lambda$1(ResultOperator this$0, Object $key, Throwable error) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(error, "$error");
        this$0.toHandler.onResultError($key, error);
    }
}
