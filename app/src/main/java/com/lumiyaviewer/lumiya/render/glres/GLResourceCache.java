package com.lumiyaviewer.lumiya.render.glres;

import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.render.RenderContext;
import com.lumiyaviewer.lumiya.render.glres.GLSizedResource;
import com.lumiyaviewer.lumiya.res.ResourceConsumer;
import com.lumiyaviewer.lumiya.res.ResourceManager;
import com.lumiyaviewer.lumiya.res.ResourceMemoryCache;
import com.lumiyaviewer.lumiya.res.ResourceRequest;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: GLResourceCache.kt */
/* JADX INFO: loaded from: classes17.dex */
@Metadata(d1 = {"\u0000F\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0005\b&\u0018\u0000*\u0004\b\u0000\u0010\u0001*\u0004\b\u0001\u0010\u0002*\b\b\u0002\u0010\u0003*\u00020\u00042\u000e\u0012\u0004\u0012\u0002H\u0001\u0012\u0004\u0012\u0002H\u00030\u0005:\u0001\u001dB\r\u0012\u0006\u0010\u0006\u001a\u00020\u0007¢\u0006\u0002\u0010\bJ\u0010\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\fH$J5\u0010\r\u001a\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00020\u000e2\u0006\u0010\u000f\u001a\u00028\u00002\u0012\u0010\u0010\u001a\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00020\u0011H\u0014¢\u0006\u0002\u0010\u0012J\u0015\u0010\u0013\u001a\u00020\u00142\u0006\u0010\u0015\u001a\u00028\u0001H$¢\u0006\u0002\u0010\u0016J'\u0010\u0017\u001a\u0004\u0018\u00018\u00022\u0006\u0010\u000f\u001a\u00028\u00002\u0006\u0010\u0015\u001a\u00028\u00012\u0006\u0010\u0018\u001a\u00020\u0019H$¢\u0006\u0002\u0010\u001aJ\u001d\u0010\u001b\u001a\u00020\n2\u0006\u0010\u000f\u001a\u00028\u00002\u0006\u0010\u000b\u001a\u00020\fH$¢\u0006\u0002\u0010\u001cR\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u001e"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/glres/GLResourceCache;", "ResourceParams", "RawType", "ResourceType", "Lcom/lumiyaviewer/lumiya/render/glres/GLSizedResource;", "Lcom/lumiyaviewer/lumiya/res/ResourceMemoryCache;", "loadQueue", "Lcom/lumiyaviewer/lumiya/render/glres/GLLoadQueue;", "(Lcom/lumiyaviewer/lumiya/render/glres/GLLoadQueue;)V", "CancelRawResource", "", "resourceConsumer", "Lcom/lumiyaviewer/lumiya/res/ResourceConsumer;", "CreateNewRequest", "Lcom/lumiyaviewer/lumiya/res/ResourceRequest;", "resourceParams", "resourceManager", "Lcom/lumiyaviewer/lumiya/res/ResourceManager;", "(Ljava/lang/Object;Lcom/lumiyaviewer/lumiya/res/ResourceManager;)Lcom/lumiyaviewer/lumiya/res/ResourceRequest;", "GetResourceSize", "", "rawType", "(Ljava/lang/Object;)I", "LoadResource", "renderContext", "Lcom/lumiyaviewer/lumiya/render/RenderContext;", "(Ljava/lang/Object;Ljava/lang/Object;Lcom/lumiyaviewer/lumiya/render/RenderContext;)Lcom/lumiyaviewer/lumiya/render/glres/GLSizedResource;", "RequestRawResource", "(Ljava/lang/Object;Lcom/lumiyaviewer/lumiya/res/ResourceConsumer;)V", "LoadRequest", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public abstract class GLResourceCache<ResourceParams, RawType, ResourceType extends GLSizedResource> extends ResourceMemoryCache<ResourceParams, ResourceType> {
    private final GLLoadQueue loadQueue;

    protected abstract void CancelRawResource(ResourceConsumer resourceConsumer);

    protected abstract int GetResourceSize(RawType rawType);

    protected abstract ResourceType LoadResource(ResourceParams resourceParams, RawType rawType, RenderContext renderContext);

    protected abstract void RequestRawResource(ResourceParams resourceParams, ResourceConsumer resourceConsumer);

    /* BUILD 9.73: bounded strong cache policy pass-through.
     * Weigher for every GL cache: loadedSize x 4/3 (mip
     * chain; ETC2 charged at uncompressed size, the safe
     * direction). Generation stamp = load-queue identity
     * the cache was built under; per-store caches are
     * cleared on renderer shutdown before Flush, so a
     * hit can never deliver a dead-context handle. */
    protected static <P, T extends GLSizedResource>
            com.lumiyaviewer.lumiya.res.CachePolicy<P, T> glPolicy(
                    String name, long baseMiB, int entries,
                    long intermediateMiB, boolean tierScaled,
                    boolean clearFinalOnUiHidden) {
        com.google.common.cache.Weigher<P, T> weigher =
                new com.google.common.cache.Weigher<P, T>() {
            @Override
            public int weigh(P key, T value) {
                long size = value == null ? 0L : value.getLoadedSize();
                long w = size + size / 3;
                return w > Integer.MAX_VALUE
                        ? Integer.MAX_VALUE : (int) Math.max(1L, w);
            }
        };
        if (tierScaled) {
            return com.lumiyaviewer.lumiya.res.CachePolicy
                    .scaledTierBytes(name, baseMiB, entries,
                            intermediateMiB, weigher);
        }
        return com.lumiyaviewer.lumiya.res.CachePolicy
                .fixedBytes(name, baseMiB, entries, weigher,
                        clearFinalOnUiHidden);
    }

    private final Object generationStamp;

    public final Object generationStamp() {
        return this.generationStamp;
    }

    public GLResourceCache(GLLoadQueue loadQueue,
            com.lumiyaviewer.lumiya.res.CachePolicy<ResourceParams, ResourceType> policy) {
        super(policy);
        Intrinsics.checkNotNullParameter(loadQueue, "loadQueue");
        this.loadQueue = loadQueue;
        this.generationStamp = loadQueue;
    }

    /* JADX INFO: compiled from: GLResourceCache.kt */
    @Metadata(d1 = {"\u0000J\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0006\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0000\n\u0002\b\u0004\b\u0082\u0004\u0018\u0000*\b\b\u0003\u0010\u0001*\u00028\u00012\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00020\u00022\u00020\u00032\u00020\u0004B!\u0012\u0006\u0010\u0005\u001a\u00028\u0000\u0012\u0012\u0010\u0006\u001a\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00020\u0007¢\u0006\u0002\u0010\bJ\b\u0010\u0010\u001a\u00020\u0011H\u0016J\b\u0010\u0012\u001a\u00020\u0013H\u0016J\u0018\u0010\u0014\u001a\u00020\u00132\u0006\u0010\u0015\u001a\u00020\u00162\u0006\u0010\u0017\u001a\u00020\u0018H\u0016J\u001a\u0010\u0019\u001a\u00020\u00112\b\u0010\u001a\u001a\u0004\u0018\u00010\u001b2\u0006\u0010\u001c\u001a\u00020\nH\u0016J\b\u0010\u001d\u001a\u00020\u0011H\u0016J\b\u0010\u001e\u001a\u00020\u0011H\u0016R\u000e\u0010\t\u001a\u00020\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\f\u001a\u0004\u0018\u00018\u0002X\u0082\u000e¢\u0006\u0004\n\u0002\u0010\rR\u0012\u0010\u000e\u001a\u0004\u0018\u00018\u0003X\u0082\u000e¢\u0006\u0004\n\u0002\u0010\u000f¨\u0006\u001f"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/glres/GLResourceCache$LoadRequest;", "Raw", "Lcom/lumiyaviewer/lumiya/res/ResourceRequest;", "Lcom/lumiyaviewer/lumiya/render/glres/GLLoadQueue$GLLoadable;", "Lcom/lumiyaviewer/lumiya/res/ResourceConsumer;", "resourceParams", "resourceManager", "Lcom/lumiyaviewer/lumiya/res/ResourceManager;", "(Lcom/lumiyaviewer/lumiya/render/glres/GLResourceCache;Ljava/lang/Object;Lcom/lumiyaviewer/lumiya/res/ResourceManager;)V", "finalResult", "", "loadedFinal", "loadedResource", "Lcom/lumiyaviewer/lumiya/render/glres/GLSizedResource;", "rawResource", "Ljava/lang/Object;", "GLCompleteLoad", "", "GLGetLoadSize", "", "GLLoad", "renderContext", "Lcom/lumiyaviewer/lumiya/render/RenderContext;", "glLoadHandler", "Lcom/lumiyaviewer/lumiya/render/glres/GLLoadQueue$GLLoadHandler;", "OnResourceReady", "obj", "", "z", "cancelRequest", "execute", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private final class LoadRequest<Raw extends RawType> extends ResourceRequest<ResourceParams, ResourceType> implements GLLoadQueue.GLLoadable, ResourceConsumer {
        private volatile boolean finalResult;
        private volatile boolean loadedFinal;
        private volatile ResourceType loadedResource;
        private volatile Raw rawResource;
        final /* synthetic */ GLResourceCache<ResourceParams, RawType, ResourceType> this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public LoadRequest(GLResourceCache this$0, ResourceParams resourceparams, ResourceManager<ResourceParams, ResourceType> resourceManager) {
            super(resourceparams, resourceManager);
            Intrinsics.checkNotNullParameter(resourceManager, "resourceManager");
            this.this$0 = this$0;
        }

        @Override // com.lumiyaviewer.lumiya.render.glres.GLLoadQueue.GLLoadable
        public void GLCompleteLoad() {
            ResourceType resourcetype;
            boolean isLoadedFinal;
            synchronized (this) {
                resourcetype = this.loadedResource;
                isLoadedFinal = this.loadedFinal;
                Unit unit = Unit.INSTANCE;
            }
            if (isLoadedFinal || resourcetype == null) {
                // BUILD 9.77: a null load is a failure, never
                // an intermediate: delivering (null, true)
                // left holders with textureRequested stuck
                // true and no final ever coming.
                completeRequest(resourcetype);
            } else {
                intermediateResult(resourcetype);
            }
        }

        /* BUILD 9.105: queue-side failure (stop / context
         * failure / load throw): complete null once. An
         * intermediate already delivered stays drawn in the
         * holder (its final-null handling keeps it). */
        @Override
        public void GLFailLoad() {
            synchronized (this) {
                this.loadedResource = null;
                this.loadedFinal = true;
            }
            completeRequest(null);
        }

        /* BUILD 9.127: upload order by screen need.
         * Texture params ride the live hint priority
         * (picked/near/HUD first, far/unseen last);
         * sculpt/baked keep their decode standing;
         * every other resource stays medium. */
        @Override
        public int loadPriority() {
            Object params = getParams$app_debug();
            if (params instanceof com.lumiyaviewer.lumiya
                    .render.tex.DrawableTextureParams) {
                com.lumiyaviewer.lumiya.render.tex
                        .DrawableTextureParams tex =
                        (com.lumiyaviewer.lumiya.render.tex
                                .DrawableTextureParams) params;
                switch (tex.getTextureClass()) {
                    case Sculpt:
                        return 1;
                    case Baked:
                        return 2;
                    case Prim:
                        return com.lumiyaviewer.lumiya.res
                                .textures
                                .TexturePriorityHints
                                .decodePriority(
                                        tex.getUuid());
                    default:
                        return 5;
                }
            }
            return 5;
        }

        @Override // com.lumiyaviewer.lumiya.render.glres.GLLoadQueue.GLLoadable
        public int GLGetLoadSize() {
            Raw raw;
            synchronized (this) {
                raw = this.rawResource;
                Unit unit = Unit.INSTANCE;
            }
            if (raw != null) {
                return this.this$0.GetResourceSize(raw);
            }
            return 0;
        }

        @Override // com.lumiyaviewer.lumiya.render.glres.GLLoadQueue.GLLoadable
        public int GLLoad(RenderContext renderContext, GLLoadQueue.GLLoadHandler glLoadHandler) {
            Raw raw;
            boolean z;
            Intrinsics.checkNotNullParameter(renderContext, "renderContext");
            Intrinsics.checkNotNullParameter(glLoadHandler, "glLoadHandler");
            synchronized (this) {
                raw = this.rawResource;
                z = this.finalResult;
                Unit unit = Unit.INSTANCE;
            }
            ResourceType resourcetype;
            try {
                resourcetype = (ResourceType) this.this$0.LoadResource(getParams$app_debug(), raw, renderContext);
            } catch (Throwable t) {
                // BUILD 9.77: one bad texture (encode OOM,
                // native decode throw) must not kill the
                // sole GL load thread -- before this, the
                // throw escaped EGLLoadThread.run (only
                // InterruptedException was caught) and every
                // later texture simply never loaded. The
                // request completes as the ordinary failure;
                // holders re-request.
                com.lumiyaviewer.lumiya.Debug.Warning(t);
                resourcetype = null;
                synchronized (this) {
                    this.loadedResource = null;
                    this.loadedFinal = true;
                }
                glLoadHandler.GLResourceLoaded(this);
                return 0;
            }
            int loadedSize = resourcetype != null ? resourcetype.getLoadedSize() : 0;
            synchronized (this) {
                this.loadedResource = resourcetype;
                /* BUILD 9.96: a null load is final and must
                 * still complete -- before, GLResourceLoaded
                 * was skipped and the request hung forever. */
                this.loadedFinal = z || resourcetype == null;
                Unit unit2 = Unit.INSTANCE;
            }
            glLoadHandler.GLResourceLoaded(this);
            return loadedSize;
        }

        /* JADX WARN: Multi-variable type inference failed */
        @Override // com.lumiyaviewer.lumiya.res.ResourceConsumer
        public void OnResourceReady(Object obj, boolean z) {
            if (obj != null) {
                try {
                    synchronized (this) {
                        this.rawResource = (Raw) obj;
                        this.finalResult = !z;
                        Unit unit = Unit.INSTANCE;
                    }
                    ((GLResourceCache) this.this$0).loadQueue.add(this);
                } catch (ClassCastException e) {
                    Debug.Warning(e);
                    completeRequest(null);
                }
            } else {
                completeRequest(null);
            }
            this.this$0.collectReferences();
        }

        @Override // com.lumiyaviewer.lumiya.res.ResourceRequest
        public void cancelRequest() {
            ((GLResourceCache) this.this$0).loadQueue.remove(this);
            this.this$0.CancelRawResource(this);
            super.cancelRequest();
        }

        @Override // com.lumiyaviewer.lumiya.res.ResourceRequest
        public void execute() {
            this.this$0.RequestRawResource(getParams$app_debug(), this);
        }
    }

    @Override // com.lumiyaviewer.lumiya.res.ResourceManager
    protected ResourceRequest<ResourceParams, ResourceType> CreateNewRequest(ResourceParams resourceParams, ResourceManager<ResourceParams, ResourceType> resourceManager) {
        Intrinsics.checkNotNullParameter(resourceManager, "resourceManager");
        return new LoadRequest(this, resourceParams, resourceManager);
    }
}
