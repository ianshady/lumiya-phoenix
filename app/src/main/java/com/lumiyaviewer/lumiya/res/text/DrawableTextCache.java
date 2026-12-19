package com.lumiyaviewer.lumiya.res.text;

import com.lumiyaviewer.lumiya.res.ResourceManager;
import com.lumiyaviewer.lumiya.res.ResourceMemoryCache;
import com.lumiyaviewer.lumiya.res.ResourceRequest;
import com.lumiyaviewer.lumiya.res.executors.PrimComputeExecutor;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: DrawableTextCache.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\u0018\u00002\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00030\u0001:\u0001\fB\r\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006J0\u0010\u0007\u001a\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00030\b2\u0006\u0010\t\u001a\u00020\u00022\u0012\u0010\n\u001a\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00030\u000bH\u0014R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\r"}, d2 = {"Lcom/lumiyaviewer/lumiya/res/text/DrawableTextCache;", "Lcom/lumiyaviewer/lumiya/res/ResourceMemoryCache;", "Lcom/lumiyaviewer/lumiya/res/text/DrawableTextParams;", "Lcom/lumiyaviewer/lumiya/res/text/DrawableTextBitmap;", "fontSize", "", "(I)V", "CreateNewRequest", "Lcom/lumiyaviewer/lumiya/res/ResourceRequest;", "params", "manager", "Lcom/lumiyaviewer/lumiya/res/ResourceManager;", "TextGenRequest", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class DrawableTextCache extends ResourceMemoryCache<DrawableTextParams, DrawableTextBitmap> {
    private final int fontSize;


    public DrawableTextCache(int fontSize) {
        super(com.lumiyaviewer.lumiya.res.CachePolicy.fixedBytes("DrawableTextCache", 4, 512,
                new com.google.common.cache.Weigher<DrawableTextParams, DrawableTextBitmap>() {
                    @Override
                    public int weigh(DrawableTextParams k,
                            DrawableTextBitmap v) {
                        if (v == null || v.getBitmap() == null) {
                            return 1;
                        }
                        android.graphics.Bitmap b = v.getBitmap();
                        return Math.max(1,
                                b.getRowBytes() * b.getHeight());
                    }
                }, true));
        this.fontSize = fontSize;
    }

    /* JADX INFO: compiled from: DrawableTextCache.kt */
    @Metadata(d1 = {"\u0000.\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0002\b\u0002\u0018\u00002\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00030\u00012\u00020\u0004B)\u0012\u0006\u0010\u0005\u001a\u00020\u0002\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u0012\u0012\u0010\b\u001a\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00030\t¢\u0006\u0002\u0010\nJ\b\u0010\u000b\u001a\u00020\fH\u0016J\b\u0010\r\u001a\u00020\fH\u0016R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u000e"}, d2 = {"Lcom/lumiyaviewer/lumiya/res/text/DrawableTextCache$TextGenRequest;", "Lcom/lumiyaviewer/lumiya/res/ResourceRequest;", "Lcom/lumiyaviewer/lumiya/res/text/DrawableTextParams;", "Lcom/lumiyaviewer/lumiya/res/text/DrawableTextBitmap;", "Ljava/lang/Runnable;", "params", "fontSize", "", "manager", "Lcom/lumiyaviewer/lumiya/res/ResourceManager;", "(Lcom/lumiyaviewer/lumiya/res/text/DrawableTextParams;ILcom/lumiyaviewer/lumiya/res/ResourceManager;)V", "execute", "", "run", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final class TextGenRequest extends ResourceRequest<DrawableTextParams, DrawableTextBitmap> implements Runnable {
        private final int fontSize;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public TextGenRequest(DrawableTextParams params, int fontSize, ResourceManager<DrawableTextParams, DrawableTextBitmap> manager) {
            super(params, manager);
            Intrinsics.checkNotNullParameter(params, "params");
            Intrinsics.checkNotNullParameter(manager, "manager");
            this.fontSize = fontSize;
        }

        @Override // com.lumiyaviewer.lumiya.res.ResourceRequest
        public void execute() {
            PrimComputeExecutor.INSTANCE.getInstance().execute(this);
        }

        @Override // java.lang.Runnable
        public void run() {
            completeRequest(new DrawableTextBitmap(getParams$app_debug(), this.fontSize));
        }
    }

    protected ResourceRequest<DrawableTextParams, DrawableTextBitmap> CreateNewRequest(DrawableTextParams params, ResourceManager<DrawableTextParams, DrawableTextBitmap> manager) {
        Intrinsics.checkNotNullParameter(params, "params");
        Intrinsics.checkNotNullParameter(manager, "manager");
        return new TextGenRequest(params, this.fontSize, manager);
    }
}
