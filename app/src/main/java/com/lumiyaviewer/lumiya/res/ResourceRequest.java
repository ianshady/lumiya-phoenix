package com.lumiyaviewer.lumiya.res;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ResourceRequest.kt */
/* JADX INFO: loaded from: classes12.dex */
@Metadata(d1 = {"\u00002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010#\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0007\n\u0002\u0010\u0002\n\u0002\b\u000e\b&\u0018\u0000*\u0004\b\u0000\u0010\u0001*\u0004\b\u0001\u0010\u00022\u00020\u0003B!\u0012\u0006\u0010\u0004\u001a\u00028\u0000\u0012\u0012\u0010\u0005\u001a\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010\u0006¢\u0006\u0002\u0010\u0007J\u000e\u0010\u0013\u001a\u00020\u00142\u0006\u0010\u0015\u001a\u00020\nJ\b\u0010\u0016\u001a\u00020\u0014H\u0016J\u0017\u0010\u0017\u001a\u00020\u00142\b\u0010\u0018\u001a\u0004\u0018\u00018\u0001H\u0016¢\u0006\u0002\u0010\u0019J\b\u0010\u001a\u001a\u00020\u0014H&J\u000f\u0010\u001b\u001a\u00028\u0000H\u0000¢\u0006\u0004\b\u001c\u0010\u001dJ\u0015\u0010\u001e\u001a\u00020\u00142\b\u0010\u0018\u001a\u0004\u0018\u00018\u0001¢\u0006\u0002\u0010\u0019J\u0006\u0010\u0010\u001a\u00020\fJ\u0006\u0010\u001f\u001a\u00020\fJ\u000e\u0010 \u001a\u00020\f2\u0006\u0010\u0015\u001a\u00020\nJ\u0006\u0010!\u001a\u00020\fR\u0014\u0010\b\u001a\b\u0012\u0004\u0012\u00020\n0\tX\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u000b\u001a\u00020\fX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u000b\u0010\r\"\u0004\b\u000e\u0010\u000fR\u000e\u0010\u0010\u001a\u00020\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\u0005\u001a\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0004\u001a\u00028\u0000X\u0082\u0004¢\u0006\u0004\n\u0002\u0010\u0011R\u000e\u0010\u0012\u001a\u00020\fX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\""}, d2 = {"Lcom/lumiyaviewer/lumiya/res/ResourceRequest;", "ResourceParams", "ResourceType", "", "params", "manager", "Lcom/lumiyaviewer/lumiya/res/ResourceManager;", "(Ljava/lang/Object;Lcom/lumiyaviewer/lumiya/res/ResourceManager;)V", "consumers", "", "Lcom/lumiyaviewer/lumiya/res/ResourceConsumer;", "isCancelled", "", "()Z", "setCancelled", "(Z)V", "isCompleted", "Ljava/lang/Object;", "started", "addConsumer", "", "consumer", "cancelRequest", "completeRequest", "result", "(Ljava/lang/Object;)V", "execute", "getParams", "getParams$app_debug", "()Ljava/lang/Object;", "intermediateResult", "isStale", "removeConsumer", "willStart", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public abstract class ResourceRequest<ResourceParams, ResourceType> {
    private final Set<ResourceConsumer> consumers;
    private boolean isCancelled;
    private volatile boolean isCompleted;
    /* BUILD 9.96: once-only completion. */
    private final AtomicBoolean completed996 = new AtomicBoolean(false);
    private final ResourceManager<ResourceParams, ResourceType> manager;
    private final ResourceParams params;
    private boolean started;
    /* BUILD 9.77: invalidation epoch captured when the
     * request starts (ResourceManager.epochFor). A
     * texture refresh bumps the epoch; a completion
     * from before the bump must neither re-put the old
     * result nor deliver it (see completeRequest). */
    public long epochStamp;
    /* BUILD 9.105: wall-clock start stamp (willStart) for
     * stuck-request diagnostics/watchdog age. */
    public volatile long startedAtMs;

    public abstract void execute();

    public ResourceRequest(ResourceParams resourceparams, ResourceManager<ResourceParams, ResourceType> manager) {
        Intrinsics.checkNotNullParameter(manager, "manager");
        this.params = resourceparams;
        this.manager = manager;
        Set<ResourceConsumer> setNewSetFromMap = Collections.newSetFromMap(new WeakHashMap(4, 0.5f));
        Intrinsics.checkNotNullExpressionValue(setNewSetFromMap, "newSetFromMap(...)");
        this.consumers = setNewSetFromMap;
    }

    /* JADX INFO: renamed from: isCancelled, reason: from getter */
    public final boolean getIsCancelled() {
        return this.isCancelled;
    }

    public final void setCancelled(boolean z) {
        this.isCancelled = z;
    }

    public final void addConsumer(ResourceConsumer consumer) {
        Intrinsics.checkNotNullParameter(consumer, "consumer");
        this.consumers.add(consumer);
    }

    public void cancelRequest() {
    }

    public void completeRequest(ResourceType result) {
        if (!this.completed996.compareAndSet(false, true)) {
            return;
        }
        this.isCompleted = true;
        if (!this.manager.epochCurrent(this)) {
            /* BUILD 9.77: this load started before a
             * refresh invalidated the params. Since the
             * ETC2/ASTC layer, GLLoad can run for seconds
             * (CPU encode), so the old completion routinely
             * landed AFTER the refresh deleted the sidecars
             * and invalidated both caches -- re-putting the
             * old GL texture/decoded image and delivering
             * it to faces that had just re-requested, which
             * made refresh a no-op. Deliver the ordinary
             * failure instead: holders clear their requested
             * flag and re-request fresh next frame. */
            this.manager.CompleteRequest(this.params, null, this.consumers);
            return;
        }
        this.manager.CompleteRequest(this.params, result, this.consumers);
    }

    public final ResourceParams getParams$app_debug() {
        return this.params;
    }

    public final void intermediateResult(ResourceType result) {
        if (!this.manager.epochCurrent(this)) {
            /* BUILD 9.77: pre-refresh intermediate must not
             * re-put or deliver (see completeRequest); the
             * final completion delivers the failure. */
            return;
        }
        this.manager.IntermediateResult(this.params, result, this.consumers);
    }

    /* JADX INFO: renamed from: isCompleted, reason: from getter */
    public final boolean getIsCompleted() {
        return this.isCompleted;
    }

    public final boolean isStale() {
        return this.consumers.isEmpty();
    }

    public final boolean removeConsumer(ResourceConsumer consumer) {
        Intrinsics.checkNotNullParameter(consumer, "consumer");
        this.consumers.remove(consumer);
        return this.consumers.isEmpty();
    }

    public final boolean willStart() {
        if (this.started) {
            return false;
        }
        this.started = true;
        this.startedAtMs = System.currentTimeMillis();
        return true;
    }
}
