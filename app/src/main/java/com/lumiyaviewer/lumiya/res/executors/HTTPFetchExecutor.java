package com.lumiyaviewer.lumiya.res.executors;

import com.lumiyaviewer.lumiya.GlobalOptions;
import java.util.concurrent.PriorityBlockingQueue;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;

/* JADX INFO: compiled from: HTTPFetchExecutor.kt */
/* JADX INFO: loaded from: classes18.dex */
@Metadata(d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\u0018\u0000 \u00032\u00020\u0001:\u0002\u0003\u0004B\u0007\b\u0002¢\u0006\u0002\u0010\u0002¨\u0006\u0005"}, d2 = {"Lcom/lumiyaviewer/lumiya/res/executors/HTTPFetchExecutor;", "Lcom/lumiyaviewer/lumiya/res/executors/WeakExecutor;", "()V", "Companion", "InstanceHolder", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class HTTPFetchExecutor extends WeakExecutor {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);

    public /* synthetic */ HTTPFetchExecutor(DefaultConstructorMarker defaultConstructorMarker) {
        this();
    }

    @JvmStatic
    public static final HTTPFetchExecutor getInstance() {
        return INSTANCE.getInstance();
    }

    private HTTPFetchExecutor() {
        /* BUILD 9.119: construct at the bounded
         * concurrency, never the raw user cap (128
         * threads at login burst; shrinking a pool
         * cannot stop running fetches). resizeHttpPool
         * may grow it only to the same ceiling. */
        super("ResourceHTTPFetch", Math.max(1, Math.min(
                GlobalOptions.INSTANCE.getInstance()
                        .maxTextureDownloads,
                com.lumiyaviewer.lumiya.res.textures
                        .TextureCompressedCache
                        .MAX_HTTP_CONCURRENCY)),
                new PriorityBlockingQueue());
    }

    /* JADX INFO: compiled from: HTTPFetchExecutor.kt */
    @Metadata(d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\bÂ\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002R\u0010\u0010\u0003\u001a\u00020\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\u0005"}, d2 = {"Lcom/lumiyaviewer/lumiya/res/executors/HTTPFetchExecutor$InstanceHolder;", "", "()V", "Instance", "Lcom/lumiyaviewer/lumiya/res/executors/HTTPFetchExecutor;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final class InstanceHolder {
        public static final InstanceHolder INSTANCE = new InstanceHolder();
        public static final HTTPFetchExecutor Instance = new HTTPFetchExecutor(null);

        private InstanceHolder() {
        }
    }

    /* JADX INFO: compiled from: HTTPFetchExecutor.kt */
    @Metadata(d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\b\u0010\u0003\u001a\u00020\u0004H\u0007¨\u0006\u0005"}, d2 = {"Lcom/lumiyaviewer/lumiya/res/executors/HTTPFetchExecutor$Companion;", "", "()V", "getInstance", "Lcom/lumiyaviewer/lumiya/res/executors/HTTPFetchExecutor;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final HTTPFetchExecutor getInstance() {
            return InstanceHolder.Instance;
        }
    }
}
