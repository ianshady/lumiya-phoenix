package com.lumiyaviewer.lumiya.res;

import com.lumiyaviewer.lumiya.res.executors.LoaderExecutor;
import java.io.File;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ResourceFileCache.kt */
/* JADX INFO: loaded from: classes12.dex */
@Metadata(d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0007\b&\u0018\u0000*\u0004\b\u0000\u0010\u0001*\u0004\b\u0001\u0010\u00022\u000e\u0012\u0004\u0012\u0002H\u0001\u0012\u0004\u0012\u0002H\u00020\u0003:\u0001\u0013B\u0005¢\u0006\u0002\u0010\u0004J5\u0010\u0005\u001a\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010\u00062\u0006\u0010\u0007\u001a\u00028\u00002\u0012\u0010\b\u001a\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010\tH\u0014¢\u0006\u0002\u0010\nJ\u001f\u0010\u000b\u001a\u0004\u0018\u00018\u00012\u0006\u0010\u0007\u001a\u00028\u00002\u0006\u0010\f\u001a\u00020\rH$¢\u0006\u0002\u0010\u000eJ=\u0010\u000f\u001a\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010\u00062\u0006\u0010\u0007\u001a\u00028\u00002\u0012\u0010\b\u001a\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010\t2\u0006\u0010\f\u001a\u00020\rH$¢\u0006\u0002\u0010\u0010J\u0015\u0010\u0011\u001a\u00020\r2\u0006\u0010\u0007\u001a\u00028\u0000H$¢\u0006\u0002\u0010\u0012¨\u0006\u0014"}, d2 = {"Lcom/lumiyaviewer/lumiya/res/ResourceFileCache;", "ResourceParams", "ResourceType", "Lcom/lumiyaviewer/lumiya/res/ResourceMemoryCache;", "()V", "CreateNewRequest", "Lcom/lumiyaviewer/lumiya/res/ResourceRequest;", "params", "manager", "Lcom/lumiyaviewer/lumiya/res/ResourceManager;", "(Ljava/lang/Object;Lcom/lumiyaviewer/lumiya/res/ResourceManager;)Lcom/lumiyaviewer/lumiya/res/ResourceRequest;", "createResourceFromFile", "file", "Ljava/io/File;", "(Ljava/lang/Object;Ljava/io/File;)Ljava/lang/Object;", "createResourceGenRequest", "(Ljava/lang/Object;Lcom/lumiyaviewer/lumiya/res/ResourceManager;Ljava/io/File;)Lcom/lumiyaviewer/lumiya/res/ResourceRequest;", "getResourceFile", "(Ljava/lang/Object;)Ljava/io/File;", "ResourceLoadRequest", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public abstract class ResourceFileCache<ResourceParams, ResourceType> extends ResourceMemoryCache<ResourceParams, ResourceType> {
    protected ResourceFileCache(CachePolicy<ResourceParams, ResourceType> policy) {
        super(policy);
    }

    protected abstract ResourceType createResourceFromFile(ResourceParams params, File file);

    protected abstract ResourceRequest<ResourceParams, ResourceType> createResourceGenRequest(ResourceParams params, ResourceManager<ResourceParams, ResourceType> manager, File file);

    protected abstract File getResourceFile(ResourceParams params);

    /* JADX INFO: compiled from: ResourceFileCache.kt */
    @Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0003\b\u0082\u0004\u0018\u00002\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010\u00012\u00020\u0002B)\u0012\u0006\u0010\u0003\u001a\u00028\u0000\u0012\u0012\u0010\u0004\u001a\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007¢\u0006\u0002\u0010\bJ\b\u0010\t\u001a\u00020\nH\u0016J\b\u0010\u000b\u001a\u00020\nH\u0016J\b\u0010\f\u001a\u00020\nH\u0016R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\r"}, d2 = {"Lcom/lumiyaviewer/lumiya/res/ResourceFileCache$ResourceLoadRequest;", "Lcom/lumiyaviewer/lumiya/res/ResourceRequest;", "Ljava/lang/Runnable;", "params", "manager", "Lcom/lumiyaviewer/lumiya/res/ResourceManager;", "file", "Ljava/io/File;", "(Lcom/lumiyaviewer/lumiya/res/ResourceFileCache;Ljava/lang/Object;Lcom/lumiyaviewer/lumiya/res/ResourceManager;Ljava/io/File;)V", "cancelRequest", "", "execute", "run", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private final class ResourceLoadRequest extends ResourceRequest<ResourceParams, ResourceType> implements Runnable {
        private final File file;
        final /* synthetic */ ResourceFileCache<ResourceParams, ResourceType> this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public ResourceLoadRequest(ResourceFileCache this$0, ResourceParams resourceparams, ResourceManager<ResourceParams, ResourceType> manager, File file) {
            super(resourceparams, manager);
            Intrinsics.checkNotNullParameter(manager, "manager");
            Intrinsics.checkNotNullParameter(file, "file");
            this.this$0 = this$0;
            this.file = file;
        }

        @Override // com.lumiyaviewer.lumiya.res.ResourceRequest
        public void cancelRequest() {
            LoaderExecutor.INSTANCE.getInstance().remove(this);
            super.cancelRequest();
        }

        @Override // com.lumiyaviewer.lumiya.res.ResourceRequest
        public void execute() {
            LoaderExecutor.INSTANCE.getInstance().execute(this);
        }

        @Override // java.lang.Runnable
        public void run() {
            try {
                completeRequest(this.this$0.createResourceFromFile(getParams$app_debug(), this.file));
            } catch (Exception e) {
                completeRequest(null);
            }
        }
    }

    @Override // com.lumiyaviewer.lumiya.res.ResourceManager
    protected ResourceRequest<ResourceParams, ResourceType> CreateNewRequest(ResourceParams params, ResourceManager<ResourceParams, ResourceType> manager) {
        Intrinsics.checkNotNullParameter(manager, "manager");
        File resourceFile = getResourceFile(params);
        if (resourceFile.exists()) {
            return new ResourceLoadRequest(this, params, manager, resourceFile);
        }
        return createResourceGenRequest(params, manager, resourceFile);
    }
}
