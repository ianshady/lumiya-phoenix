package com.lumiyaviewer.lumiya.res.terrain;

import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.openjpeg.OpenJPEG;
import com.lumiyaviewer.lumiya.render.tex.DrawableTextureParams;
import com.lumiyaviewer.lumiya.render.tex.TextureClass;
import com.lumiyaviewer.lumiya.res.ResourceConsumer;
import com.lumiyaviewer.lumiya.res.ResourceManager;
import com.lumiyaviewer.lumiya.res.ResourceMemoryCache;
import com.lumiyaviewer.lumiya.res.ResourceRequest;
import com.lumiyaviewer.lumiya.res.textures.TextureCache;
import com.lumiyaviewer.lumiya.slproto.terrain.TerrainPatchInfo;
import com.lumiyaviewer.lumiya.utils.HasPriority;
import java.util.UUID;
import java.util.concurrent.Future;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: TerrainTextureCache.kt */
/* JADX INFO: loaded from: classes9.dex */
@Metadata(d1 = {"\u0000$\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\u0018\u0000 \n2\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00030\u0001:\u0002\n\u000bB\u0005¢\u0006\u0002\u0010\u0004J0\u0010\u0005\u001a\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00030\u00062\u0006\u0010\u0007\u001a\u00020\u00022\u0012\u0010\b\u001a\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00030\tH\u0014¨\u0006\f"}, d2 = {"Lcom/lumiyaviewer/lumiya/res/terrain/TerrainTextureCache;", "Lcom/lumiyaviewer/lumiya/res/ResourceMemoryCache;", "Lcom/lumiyaviewer/lumiya/slproto/terrain/TerrainPatchInfo;", "Lcom/lumiyaviewer/lumiya/openjpeg/OpenJPEG;", "()V", "CreateNewRequest", "Lcom/lumiyaviewer/lumiya/res/ResourceRequest;", "params", "manager", "Lcom/lumiyaviewer/lumiya/res/ResourceManager;", "Companion", "TerrainTextureRequest", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class TerrainTextureCache extends ResourceMemoryCache<TerrainPatchInfo, OpenJPEG> {
    public static final int TextureResolution = 256;

    public TerrainTextureCache() {
        super(com.lumiyaviewer.lumiya.res.CachePolicy.fixedBytes("TerrainTextureCache", 16, 64,
                new com.google.common.cache.Weigher<TerrainPatchInfo, OpenJPEG>() {
                    @Override
                    public int weigh(TerrainPatchInfo k, OpenJPEG v) {
                        return v == null ? 1
                                : Math.max(1, v.getLoadedSize());
                    }
                }, true));
    }


    /* JADX INFO: compiled from: TerrainTextureCache.kt */
    @Metadata(d1 = {"\u0000F\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0005\n\u0002\u0010\u0011\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u0002\n\u0002\b\u0007\b\u0002\u0018\u00002\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00030\u00012\u00020\u00042\u00020\u0005:\u0001\u001fB!\u0012\u0006\u0010\u0006\u001a\u00020\u0002\u0012\u0012\u0010\u0007\u001a\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00030\b¢\u0006\u0002\u0010\tJ\b\u0010\u0018\u001a\u00020\u0019H\u0016J\b\u0010\u001a\u001a\u00020\u0019H\u0016J\u0018\u0010\u001b\u001a\u00020\u00192\u0006\u0010\u001c\u001a\u00020\r2\b\u0010\u001d\u001a\u0004\u0018\u00010\u0003J\b\u0010\u001e\u001a\u00020\u0019H\u0016R\u0014\u0010\n\u001a\b\u0012\u0002\b\u0003\u0018\u00010\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\rX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\rX\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u000f\u001a\u00020\rX\u0096D¢\u0006\b\n\u0000\u001a\u0004\b\u0010\u0010\u0011R\u001c\u0010\u0012\u001a\u000e\u0012\n\u0012\b\u0018\u00010\u0014R\u00020\u00000\u0013X\u0082\u0004¢\u0006\u0004\n\u0002\u0010\u0015R\u0018\u0010\u0016\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\u00030\u0013X\u0082\u0004¢\u0006\u0004\n\u0002\u0010\u0017¨\u0006 "}, d2 = {"Lcom/lumiyaviewer/lumiya/res/terrain/TerrainTextureCache$TerrainTextureRequest;", "Lcom/lumiyaviewer/lumiya/res/ResourceRequest;", "Lcom/lumiyaviewer/lumiya/slproto/terrain/TerrainPatchInfo;", "Lcom/lumiyaviewer/lumiya/openjpeg/OpenJPEG;", "Ljava/lang/Runnable;", "Lcom/lumiyaviewer/lumiya/utils/HasPriority;", "patchInfo", "manager", "Lcom/lumiyaviewer/lumiya/res/ResourceManager;", "(Lcom/lumiyaviewer/lumiya/slproto/terrain/TerrainPatchInfo;Lcom/lumiyaviewer/lumiya/res/ResourceManager;)V", "bakingFuture", "Ljava/util/concurrent/Future;", "layerNeededMask", "", "layerReadyMask", "priority", "getPriority", "()I", "rawRequests", "", "Lcom/lumiyaviewer/lumiya/res/terrain/TerrainTextureCache$TerrainTextureRequest$TerrainRawTextureRequest;", "[Lcom/lumiyaviewer/lumiya/res/terrain/TerrainTextureCache$TerrainTextureRequest$TerrainRawTextureRequest;", "rawTextures", "[Lcom/lumiyaviewer/lumiya/openjpeg/OpenJPEG;", "cancelRequest", "", "execute", "onLayerReady", "layer", "texture", "run", "TerrainRawTextureRequest", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final class TerrainTextureRequest extends ResourceRequest<TerrainPatchInfo, OpenJPEG> implements Runnable, HasPriority {
        private volatile Future<?> bakingFuture;
        private int layerNeededMask;
        private int layerReadyMask;
        private final int priority;
        private final TerrainRawTextureRequest[] rawRequests;
        private final OpenJPEG[] rawTextures;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public TerrainTextureRequest(TerrainPatchInfo patchInfo, ResourceManager<TerrainPatchInfo, OpenJPEG> manager) {
            super(patchInfo, manager);
            Intrinsics.checkNotNullParameter(patchInfo, "patchInfo");
            Intrinsics.checkNotNullParameter(manager, "manager");
            this.rawRequests = new TerrainRawTextureRequest[4];
            this.rawTextures = new OpenJPEG[4];
            this.priority = 0;
        }

        /* JADX INFO: compiled from: TerrainTextureCache.kt */
        @Metadata(d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000b\n\u0000\b\u0082\u0004\u0018\u00002\u00020\u0001B\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006J\u001a\u0010\u0007\u001a\u00020\b2\b\u0010\t\u001a\u0004\u0018\u00010\n2\u0006\u0010\u000b\u001a\u00020\fH\u0016R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\r"}, d2 = {"Lcom/lumiyaviewer/lumiya/res/terrain/TerrainTextureCache$TerrainTextureRequest$TerrainRawTextureRequest;", "Lcom/lumiyaviewer/lumiya/res/ResourceConsumer;", "uuid", "Ljava/util/UUID;", "layer", "", "(Lcom/lumiyaviewer/lumiya/res/terrain/TerrainTextureCache$TerrainTextureRequest;Ljava/util/UUID;I)V", "OnResourceReady", "", "resource", "", "success", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
        private final class TerrainRawTextureRequest implements ResourceConsumer {
            private final int layer;
            final /* synthetic */ TerrainTextureRequest this$0;

            public TerrainRawTextureRequest(TerrainTextureRequest this$0, UUID uuid, int layer) {
                Intrinsics.checkNotNullParameter(uuid, "uuid");
                this.this$0 = this$0;
                this.layer = layer;
                TextureCache.INSTANCE.getInstance().RequestResource(DrawableTextureParams.INSTANCE.create(uuid, TextureClass.Terrain), this);
            }

            @Override // com.lumiyaviewer.lumiya.res.ResourceConsumer
            public void OnResourceReady(Object resource, boolean success) {
                if (resource instanceof OpenJPEG) {
                    this.this$0.onLayerReady(this.layer, (OpenJPEG) resource);
                } else if (resource == null) {
                    this.this$0.onLayerReady(this.layer, null);
                }
            }
        }

        @Override // com.lumiyaviewer.lumiya.res.ResourceRequest
        public void cancelRequest() {
            synchronized (this) {
                for (int i = 0; i < 4; i++) {
                    this.rawRequests[i] = null;
                }
                Future<?> future = this.bakingFuture;
                if (future != null) {
                    Boolean.valueOf(future.cancel(false));
                }
            }
            super.cancelRequest();
        }

        @Override // com.lumiyaviewer.lumiya.res.ResourceRequest
        public void execute() {
            this.layerNeededMask = getParams$app_debug().getLayerMask();
            this.layerReadyMask = 0;
            if (this.layerNeededMask == 0) {
                this.bakingFuture = TextureCache.INSTANCE.getInstance().getDecompressorExecutor().submit(this);
                return;
            }
            synchronized (this) {
                for (int i = 0; i < 4; i++) {
                    if (this.rawRequests[i] == null && (this.layerNeededMask & (1 << i)) != 0) {
                        this.rawRequests[i] = new TerrainRawTextureRequest(this, getParams$app_debug().getTextures().getTextureUUID(i), i);
                    }
                }
                Unit unit = Unit.INSTANCE;
            }
        }

        @Override // com.lumiyaviewer.lumiya.utils.HasPriority
        public int getPriority() {
            return this.priority;
        }

        /* JADX WARN: Code duplicated, block: B:12:0x0020  */
        public final synchronized void onLayerReady(int layer, OpenJPEG texture) {
            String string;
            synchronized (this) {
                Throwable thShared = null;
                try {
                    this.rawTextures[layer] = texture;
                    this.layerReadyMask |= 1 << layer;
                    Integer numValueOf = Integer.valueOf(layer);
                    if (texture != null) {
                        try {
                            string = texture.toString();
                            if (string == null) {
                                string = "null";
                            }
                        } catch (Throwable th) {
                            th = th;
                            throw th;
                        }
                    } else {
                        string = "null";
                    }
                    Debug.Printf("Terrain: onLayerReady (%d), rawTexture %s, layerNeededMask %d, layerReadyMask %d", numValueOf, string, Integer.valueOf(this.layerNeededMask), Integer.valueOf(this.layerReadyMask));
                    if ((this.layerNeededMask & this.layerReadyMask) == this.layerNeededMask) {
                        boolean allReady = true;
                        for (int i = 0; i < 4; i++) {
                            if ((this.layerNeededMask & (1 << i)) != 0 && this.rawTextures[i] == null) {
                                Debug.Printf("Terrain: texture for layer %d is not ready", Integer.valueOf(i));
                                allReady = false;
                                break;
                            }
                        }
                        if (allReady) {
                            this.bakingFuture = TextureCache.INSTANCE.getInstance().getDecompressorExecutor().submit(this);
                        } else {
                            completeRequest(null);
                        }
                    }
                    Unit unit = Unit.INSTANCE;
                } catch (Throwable th2) {
                    thShared = th2;
                }
            }
        }

        @Override // java.lang.Runnable
        public void run() {
            try {
                TerrainPatchInfo params = getParams$app_debug();
                OpenJPEG bakedTexture = OpenJPEG.INSTANCE.bakeTerrain(256, 256, this.rawTextures, params.getTextureHeightMap(), params.getHeightMap().getMapWidth(), params.getHeightMap().getMapHeight());
                Debug.Printf("Terrain: Baked texture producer: produced baked texture", new Object[0]);
                completeRequest(bakedTexture);
            } catch (Exception e) {
                Debug.Warning(e);
                completeRequest(null);
            }
        }
    }

    protected ResourceRequest<TerrainPatchInfo, OpenJPEG> CreateNewRequest(TerrainPatchInfo params, ResourceManager<TerrainPatchInfo, OpenJPEG> manager) {
        Intrinsics.checkNotNullParameter(params, "params");
        Intrinsics.checkNotNullParameter(manager, "manager");
        return new TerrainTextureRequest(params, manager);
    }
}
