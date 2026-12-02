package com.lumiyaviewer.lumiya.react;

import java.util.concurrent.Executor;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: AsyncLimitsRequestHandler.kt */
/* JADX INFO: loaded from: classes14.dex */
@Metadata(d1 = {"\u00000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\t\n\u0002\b\u0005\u0018\u0000*\u0004\b\u0000\u0010\u00012\b\u0012\u0004\u0012\u0002H\u00010\u00022\u00020\u0003B3\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\f\u0010\u0006\u001a\b\u0012\u0004\u0012\u00028\u00000\u0007\u0012\u0006\u0010\b\u001a\u00020\t\u0012\u0006\u0010\n\u001a\u00020\u000b\u0012\u0006\u0010\f\u001a\u00020\r¢\u0006\u0002\u0010\u000eJ\b\u0010\u000f\u001a\u00020\u000bH\u0016J\b\u0010\u0010\u001a\u00020\rH\u0016J\b\u0010\u0011\u001a\u00020\tH\u0016R\u000e\u0010\b\u001a\u00020\tX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u000bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\rX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0012"}, d2 = {"Lcom/lumiyaviewer/lumiya/react/AsyncLimitsRequestHandler;", "K", "Lcom/lumiyaviewer/lumiya/react/AsyncRequestHandler;", "Lcom/lumiyaviewer/lumiya/react/RequestHandlerLimits;", "executor", "Ljava/util/concurrent/Executor;", "requestHandler", "Lcom/lumiyaviewer/lumiya/react/RequestHandler;", "isCancellable", "", "maxRequests", "", "requestTimeout", "", "(Ljava/util/concurrent/Executor;Lcom/lumiyaviewer/lumiya/react/RequestHandler;ZIJ)V", "getMaxRequestsInFlight", "getRequestTimeout", "isRequestCancellable", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class AsyncLimitsRequestHandler<K> extends AsyncRequestHandler<K> implements RequestHandlerLimits {
    private final boolean isCancellable;
    private final int maxRequests;
    private final long requestTimeout;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public AsyncLimitsRequestHandler(Executor executor, RequestHandler<K> requestHandler, boolean isCancellable, int maxRequests, long requestTimeout) {
        super(executor, requestHandler);
        Intrinsics.checkNotNullParameter(executor, "executor");
        Intrinsics.checkNotNullParameter(requestHandler, "requestHandler");
        this.isCancellable = isCancellable;
        this.maxRequests = maxRequests;
        this.requestTimeout = requestTimeout;
    }

    @Override // com.lumiyaviewer.lumiya.react.RequestHandlerLimits
    /* JADX INFO: renamed from: getMaxRequestsInFlight, reason: from getter */
    public int getMaxRequestsInFlight() {
        return this.maxRequests;
    }

    @Override // com.lumiyaviewer.lumiya.react.RequestHandlerLimits
    public long getRequestTimeout() {
        return this.requestTimeout;
    }

    @Override // com.lumiyaviewer.lumiya.react.RequestHandlerLimits
    /* JADX INFO: renamed from: isRequestCancellable, reason: from getter */
    public boolean isRequestCancellable() {
        return this.isCancellable;
    }
}
