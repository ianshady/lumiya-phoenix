package com.lumiyaviewer.lumiya.slproto.users.manager;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.openjpeg.OpenJPEG;
import com.lumiyaviewer.lumiya.render.tex.DrawableTextureParams;
import com.lumiyaviewer.lumiya.render.tex.TextureClass;
import com.lumiyaviewer.lumiya.res.ResourceConsumer;
import com.lumiyaviewer.lumiya.res.ResourceManager;
import com.lumiyaviewer.lumiya.res.ResourceMemoryCache;
import com.lumiyaviewer.lumiya.res.ResourceRequest;
import com.lumiyaviewer.lumiya.res.executors.LoaderExecutor;
import com.lumiyaviewer.lumiya.res.textures.TextureCache;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.UUID;
import java.util.concurrent.Future;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: UserPicBitmapCache.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\b\u0016\u0018\u0000 \f2\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00030\u0001:\u0002\f\rB\r\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006J0\u0010\u0007\u001a\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00030\b2\u0006\u0010\t\u001a\u00020\u00022\u0012\u0010\n\u001a\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00030\u000bH\u0014R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u000e"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserPicBitmapCache;", "Lcom/lumiyaviewer/lumiya/res/ResourceMemoryCache;", "Ljava/util/UUID;", "Landroid/graphics/Bitmap;", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "(Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;)V", "CreateNewRequest", "Lcom/lumiyaviewer/lumiya/res/ResourceRequest;", "params", "manager", "Lcom/lumiyaviewer/lumiya/res/ResourceManager;", "Companion", "UserPicBitmapRequest", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class UserPicBitmapCache extends ResourceMemoryCache<UUID, Bitmap> {
    private static final int MAX_USERPIC_HEIGHT = 128;
    private static final int MAX_USERPIC_WIDTH = 128;
    private final UserManager userManager;


    public UserPicBitmapCache(UserManager userManager) {
        super(com.lumiyaviewer.lumiya.res.CachePolicy.fixedBytes("UserPicBitmapCache", 8, 256,
                new com.google.common.cache.Weigher<UUID, Bitmap>() {
                    @Override
                    public int weigh(UUID k, Bitmap v) {
                        return v == null ? 1 : Math.max(1,
                                v.getRowBytes() * v.getHeight());
                    }
                }, true));
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        this.userManager = userManager;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: compiled from: UserPicBitmapCache.kt */
    @Metadata(d1 = {"\u0000H\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0003\b\u0082\u0004\u0018\u00002\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00030\u00012\u00020\u0004B!\u0012\u0006\u0010\u0005\u001a\u00020\u0002\u0012\u0012\u0010\u0006\u001a\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00030\u0007¢\u0006\u0002\u0010\bJ\u001a\u0010\u0011\u001a\u00020\u00122\b\u0010\u0013\u001a\u0004\u0018\u00010\u00142\u0006\u0010\u0015\u001a\u00020\u0016H\u0016J\b\u0010\u0017\u001a\u00020\u0012H\u0016J\b\u0010\u0018\u001a\u00020\u0012H\u0016R\u0010\u0010\t\u001a\u0004\u0018\u00010\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\fX\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\r\u001a\b\u0012\u0002\b\u0003\u0018\u00010\u000eX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\fX\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u0010\u001a\b\u0012\u0002\b\u0003\u0018\u00010\u000eX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u0019"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserPicBitmapCache$UserPicBitmapRequest;", "Lcom/lumiyaviewer/lumiya/res/ResourceRequest;", "Ljava/util/UUID;", "Landroid/graphics/Bitmap;", "Lcom/lumiyaviewer/lumiya/res/ResourceConsumer;", "uuid", "resourceManager", "Lcom/lumiyaviewer/lumiya/res/ResourceManager;", "(Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserPicBitmapCache;Ljava/util/UUID;Lcom/lumiyaviewer/lumiya/res/ResourceManager;)V", "compressedFile", "Ljava/io/File;", "decompressRunnable", "Ljava/lang/Runnable;", "decompressorFuture", "Ljava/util/concurrent/Future;", "loadRunnable", "loaderFuture", "OnResourceReady", "", "resource", "", "success", "", "cancelRequest", "execute", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    final class UserPicBitmapRequest extends ResourceRequest<UUID, Bitmap> implements ResourceConsumer {
        private volatile File compressedFile;
        private final Runnable decompressRunnable;
        private volatile Future<?> decompressorFuture;
        private final Runnable loadRunnable;
        private volatile Future<?> loaderFuture;
        final /* synthetic */ UserPicBitmapCache this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public UserPicBitmapRequest(UserPicBitmapCache this$0, UUID uuid, ResourceManager<UUID, Bitmap> resourceManager) {
            super(uuid, resourceManager);
            Intrinsics.checkNotNullParameter(uuid, "uuid");
            Intrinsics.checkNotNullParameter(resourceManager, "resourceManager");
            this.this$0 = this$0;
            final UserPicBitmapCache userPicBitmapCache = this.this$0;
            this.loadRunnable = new Runnable() { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.UserPicBitmapCache$UserPicBitmapRequest$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    UserPicBitmapCache.UserPicBitmapRequest.loadRunnable$lambda$0(userPicBitmapCache, UserPicBitmapRequest.this);
                }
            };
            final UserPicBitmapCache userPicBitmapCache2 = this.this$0;
            this.decompressRunnable = new Runnable() { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.UserPicBitmapCache$UserPicBitmapRequest$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    UserPicBitmapCache.UserPicBitmapRequest.decompressRunnable$lambda$1(UserPicBitmapRequest.this, userPicBitmapCache2);
                }
            };
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void loadRunnable$lambda$0(UserPicBitmapCache this$0, UserPicBitmapRequest this$1) {
            Intrinsics.checkNotNullParameter(this$0, "this$0");
            Intrinsics.checkNotNullParameter(this$1, "this$1");
            byte[] userPic = this$0.userManager.getUserPic(this$1.getParams$app_debug());
            Debug.Printf("UserPic: bitmap ID %s: got bitmap data %s", this$1.getParams$app_debug(), userPic != null ? Integer.toString(userPic.length) : "null");
            android.graphics.Bitmap stored = userPic != null
                    ? BitmapFactory.decodeByteArray(userPic, 0, userPic.length)
                    : null;
            if (stored != null) {
                this$1.completeRequest(stored);
            } else {
                /* BUILD 9.99: corrupt stored PNG bytes used to
                 * complete null on every login and never
                 * re-fetch. Drop them and fall through to the
                 * compressed-texture fetch below. */
                if (userPic != null) {
                    this$0.userManager.deleteUserPic(
                            this$1.getParams$app_debug());
                }
                TextureCache.INSTANCE.getInstance().getTextureCompressedCache().RequestResource(DrawableTextureParams.INSTANCE.create(this$1.getParams$app_debug(), TextureClass.Asset), (ResourceConsumer) this$1);
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void decompressRunnable$lambda$1(UserPicBitmapRequest this$0, UserPicBitmapCache this$1) {
            Intrinsics.checkNotNullParameter(this$0, "this$0");
            Intrinsics.checkNotNullParameter(this$1, "this$1");
            try {
                Bitmap asBitmap = new OpenJPEG(this$0.compressedFile, 128, 128, false).getAsBitmap();
                ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                Intrinsics.checkNotNull(asBitmap);
                asBitmap.compress(Bitmap.CompressFormat.PNG, 100, byteArrayOutputStream);
                byte[] byteArray = byteArrayOutputStream.toByteArray();
                Debug.Printf("UserPic: bitmap ID %s: storing bitmap data %d bytes", this$0.getParams$app_debug(), Integer.valueOf(byteArray.length));
                UserManager userManager = this$1.userManager;
                UUID params$app_debug = this$0.getParams$app_debug();
                Intrinsics.checkNotNull(byteArray);
                userManager.setUserPic(params$app_debug, byteArray);
                this$0.completeRequest(asBitmap);
            } catch (Throwable e) {
                /* BUILD 9.99: this path decodes the compressed
                 * file directly, bypassing TextureCache
                 * self-heal, and only caught IOException -- a
                 * null bitmap NPE left the request stuck and a
                 * poisoned .jp2 failed every login. Evict the
                 * entry (both paths + sidecars) and fail; the
                 * next request re-fetches. */
                try {
                    com.lumiyaviewer.lumiya.res.textures.TextureCache
                            .INSTANCE.getInstance()
                            .evictCompressedAndSidecars(
                                com.lumiyaviewer.lumiya.render.tex
                                    .DrawableTextureParams.INSTANCE
                                    .create(this$0.getParams$app_debug(),
                                        com.lumiyaviewer.lumiya.render
                                            .tex.TextureClass.Asset));
                } catch (Throwable ignored) {
                }
                this$0.completeRequest(null);
            }
        }

        @Override // com.lumiyaviewer.lumiya.res.ResourceConsumer
        public void OnResourceReady(Object resource, boolean success) {
            String string;
            UUID params$app_debug = getParams$app_debug();
            if (resource == null || (string = resource.toString()) == null) {
                string = "null";
            }
            Debug.Printf("UserPic: bitmap ID %s: got resource %s", params$app_debug, string);
            if (resource instanceof File) {
                this.compressedFile = (File) resource;
                this.decompressorFuture = TextureCache.INSTANCE.getInstance().getDecompressorExecutor().submit(this.decompressRunnable);
            } else if (resource == null) {
                completeRequest(null);
            }
        }

        @Override // com.lumiyaviewer.lumiya.res.ResourceRequest
        public void cancelRequest() {
            Debug.Printf("DecompressRequest: cancelled (%s)", getParams$app_debug().toString());
            Future<?> future = this.decompressorFuture;
            if (future != null) {
                future.cancel(false);
            }
            Future<?> future2 = this.loaderFuture;
            if (future2 != null) {
                future2.cancel(false);
            }
            TextureCache.INSTANCE.getInstance().getTextureCompressedCache().CancelRequest(this);
            super.cancelRequest();
        }

        @Override // com.lumiyaviewer.lumiya.res.ResourceRequest
        public void execute() {
            Debug.Printf("UserPic: Requesting load for %s", getParams$app_debug());
            this.loaderFuture = LoaderExecutor.INSTANCE.getInstance().submit(this.loadRunnable);
        }
    }

    protected ResourceRequest<UUID, Bitmap> CreateNewRequest(UUID params, ResourceManager<UUID, Bitmap> manager) {
        Intrinsics.checkNotNullParameter(params, "params");
        Intrinsics.checkNotNullParameter(manager, "manager");
        return new UserPicBitmapRequest(this, params, manager);
    }
}
