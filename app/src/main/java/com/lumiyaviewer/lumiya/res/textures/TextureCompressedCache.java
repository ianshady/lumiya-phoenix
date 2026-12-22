package com.lumiyaviewer.lumiya.res.textures;

import kotlin.text.KtTextDefaults;

import com.google.common.io.ByteStreams;
import com.google.common.net.HttpHeaders;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.GlobalOptions;
import com.lumiyaviewer.lumiya.render.tex.DrawableTextureParams;
import com.lumiyaviewer.lumiya.render.tex.TextureClass;
import com.lumiyaviewer.lumiya.res.ResourceConsumer;
import com.lumiyaviewer.lumiya.res.ResourceManager;
import com.lumiyaviewer.lumiya.res.ResourceRequest;
import com.lumiyaviewer.lumiya.res.executors.HTTPFetchExecutor;
import com.lumiyaviewer.lumiya.res.executors.Startable;
import com.lumiyaviewer.lumiya.res.executors.StartingExecutor;
import com.lumiyaviewer.lumiya.slproto.avatar.AvatarTextureFaceIndex;
import com.lumiyaviewer.lumiya.slproto.https.SLHTTPSConnection;
import com.lumiyaviewer.lumiya.slproto.modules.texfetcher.SLTextureFetchRequest;
import com.lumiyaviewer.lumiya.slproto.modules.texfetcher.SLTextureFetcher;
import com.lumiyaviewer.lumiya.ui.minimap.MinimapFragment;
import com.lumiyaviewer.lumiya.utils.HasPriority;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Future;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.io.CloseableKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

/* JADX INFO: compiled from: TextureCompressedCache.kt */
/* JADX INFO: loaded from: classes8.dex */
@Metadata(d1 = {"\u0000R\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010\u000e\n\u0002\u0010\t\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0007\u0018\u0000 \u001e2\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00030\u0001:\u0002\u001e\u001fB\u0005¢\u0006\u0002\u0010\u0004J0\u0010\u0012\u001a\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00030\u00132\u0006\u0010\u0014\u001a\u00020\u00022\u0012\u0010\u0015\u001a\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00030\u0001H\u0014J\u0018\u0010\u0016\u001a\u00020\u00172\u0006\u0010\u0014\u001a\u00020\u00022\u0006\u0010\u0018\u001a\u00020\u0019H\u0016J\u0010\u0010\u001a\u001a\u00020\u00172\b\u0010\u001b\u001a\u0004\u0018\u00010\u000eJ\u000e\u0010\u001c\u001a\u00020\u00172\u0006\u0010\u001d\u001a\u00020\fR\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u0007\u001a\u000e\u0012\u0004\u0012\u00020\t\u0012\u0004\u0012\u00020\n0\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u000b\u001a\u000e\u0012\u0004\u0012\u00020\t\u0012\u0004\u0012\u00020\f0\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\r\u001a\u0004\u0018\u00010\u000eX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\u0010X\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u0011\u001a\u000e\u0012\u0004\u0012\u00020\t\u0012\u0004\u0012\u00020\n0\bX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006 "}, d2 = {"Lcom/lumiyaviewer/lumiya/res/textures/TextureCompressedCache;", "Lcom/lumiyaviewer/lumiya/res/ResourceManager;", "Lcom/lumiyaviewer/lumiya/render/tex/DrawableTextureParams;", "Ljava/io/File;", "()V", "downloadExecutor", "Lcom/lumiyaviewer/lumiya/res/executors/StartingExecutor;", "fetchCooldownUntil", "Ljava/util/concurrent/ConcurrentHashMap;", "", "", "fetchFailureStreak", "", "fetcher", "Lcom/lumiyaviewer/lumiya/slproto/modules/texfetcher/SLTextureFetcher;", "lock", "", "settledFailed", "CreateNewRequest", "Lcom/lumiyaviewer/lumiya/res/ResourceRequest;", "params", "manager", "RequestResource", "", "consumer", "Lcom/lumiyaviewer/lumiya/res/ResourceConsumer;", "setFetcher", "textureFetcher", "setMaxTextureDownloads", "maxTextureDownloads", "Companion", "TextureFetchRequest", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class TextureCompressedCache extends ResourceManager<DrawableTextureParams, File> {
    private static final int SETTLED_FAILURE_STREAK = 3;
    private static final long SETTLED_RETRY_AFTER_MS = 60000;
    private volatile SLTextureFetcher fetcher;
    private final StartingExecutor downloadExecutor = new StartingExecutor(GlobalOptions.INSTANCE.getInstance().maxTextureDownloads);
    private final Object lock = new Object();
    private final ConcurrentHashMap<String, Long> fetchCooldownUntil = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Integer> fetchFailureStreak = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Long> settledFailed = new ConcurrentHashMap<>();

    /* JADX INFO: compiled from: TextureCompressedCache.kt */
    @Metadata(d1 = {"\u0000V\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0002\b\b\b\u0082\u0004\u0018\u00002\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00030\u00012\u00020\u00042\u00020\u00052\u00020\u00062\u00020\u0007B3\u0012\u0006\u0010\b\u001a\u00020\u0002\u0012\u0012\u0010\t\u001a\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00030\n\u0012\u0006\u0010\u000b\u001a\u00020\u0003\u0012\b\u0010\f\u001a\u0004\u0018\u00010\r¢\u0006\u0002\u0010\u000eJ\u0010\u0010\u0019\u001a\u00020\u001a2\u0006\u0010\u001b\u001a\u00020\u0012H\u0016J\b\u0010\u001c\u001a\u00020\u001aH\u0016J\u0012\u0010\u001d\u001a\u00020\u001a2\b\u0010\u001e\u001a\u0004\u0018\u00010\u0003H\u0016J\b\u0010\u001f\u001a\u00020\u001aH\u0016J\b\u0010 \u001a\u00020\u001aH\u0016J\b\u0010!\u001a\u00020\u001aH\u0016R\u000e\u0010\u000b\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\u0010X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0011\u001a\u0004\u0018\u00010\u0012X\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0013\u001a\b\u0012\u0002\b\u0003\u0018\u00010\u0014X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\f\u001a\u0004\u0018\u00010\rX\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u0015\u001a\u00020\u00168VX\u0096\u0004¢\u0006\u0006\u001a\u0004\b\u0017\u0010\u0018¨\u0006\""}, d2 = {"Lcom/lumiyaviewer/lumiya/res/textures/TextureCompressedCache$TextureFetchRequest;", "Lcom/lumiyaviewer/lumiya/res/ResourceRequest;", "Lcom/lumiyaviewer/lumiya/render/tex/DrawableTextureParams;", "Ljava/io/File;", "Lcom/lumiyaviewer/lumiya/res/executors/Startable;", "Lcom/lumiyaviewer/lumiya/slproto/modules/texfetcher/SLTextureFetchRequest$TextureFetchCompleteListener;", "Ljava/lang/Runnable;", "Lcom/lumiyaviewer/lumiya/utils/HasPriority;", "params", "manager", "Lcom/lumiyaviewer/lumiya/res/ResourceManager;", "compressedFile", "fetcher", "Lcom/lumiyaviewer/lumiya/slproto/modules/texfetcher/SLTextureFetcher;", "(Lcom/lumiyaviewer/lumiya/res/textures/TextureCompressedCache;Lcom/lumiyaviewer/lumiya/render/tex/DrawableTextureParams;Lcom/lumiyaviewer/lumiya/res/ResourceManager;Ljava/io/File;Lcom/lumiyaviewer/lumiya/slproto/modules/texfetcher/SLTextureFetcher;)V", "fetchAttempted", "", "fetchRequest", "Lcom/lumiyaviewer/lumiya/slproto/modules/texfetcher/SLTextureFetchRequest;", "fetchTask", "Ljava/util/concurrent/Future;", "priority", "", "getPriority", "()I", "OnTextureFetchComplete", "", "request", "cancelRequest", "completeRequest", "result", "execute", "run", "start", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private final class TextureFetchRequest extends ResourceRequest<DrawableTextureParams, File> implements Startable, SLTextureFetchRequest.TextureFetchCompleteListener, Runnable, HasPriority {
        private final File compressedFile;
        private volatile boolean fetchAttempted;
        /* BUILD 9.99: refresh epoch at request creation; a
         * fetch that started before a manual refresh must
         * not commit its pre-refresh .jp2 after the refresh
         * deleted it, nor cooldown the refresh re-fetch. */
        private final long fetchEpoch;
        private volatile SLTextureFetchRequest fetchRequest;
        private volatile Future<?> fetchTask;
        private final SLTextureFetcher fetcher;
        final /* synthetic */ TextureCompressedCache this$0;

        /* JADX INFO: compiled from: TextureCompressedCache.kt */
        @Metadata(k = 3, mv = {1, 9, 0}, xi = 48)
        public /* synthetic */ class WhenMappings {
            public static final /* synthetic */ int[] $EnumSwitchMapping$0;

            static {
                int[] iArr = new int[TextureClass.values().length];
                try {
                    iArr[TextureClass.Baked.ordinal()] = 1;
                } catch (NoSuchFieldError e) {
                }
                try {
                    iArr[TextureClass.Sculpt.ordinal()] = 2;
                } catch (NoSuchFieldError e2) {
                }
                $EnumSwitchMapping$0 = iArr;
            }
        }

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public TextureFetchRequest(TextureCompressedCache this$0, DrawableTextureParams params, ResourceManager<DrawableTextureParams, File> manager, File compressedFile, SLTextureFetcher fetcher) {
            super(params, manager);
            Intrinsics.checkNotNullParameter(params, "params");
            Intrinsics.checkNotNullParameter(manager, "manager");
            Intrinsics.checkNotNullParameter(compressedFile, "compressedFile");
            this.this$0 = this$0;
            this.compressedFile = compressedFile;
            this.fetcher = fetcher;
            this.fetchEpoch = TextureCache.refreshEpoch(
                    params.getUuid());
        }

        @Override // com.lumiyaviewer.lumiya.slproto.modules.texfetcher.SLTextureFetchRequest.TextureFetchCompleteListener
        public void OnTextureFetchComplete(SLTextureFetchRequest request) {
            Intrinsics.checkNotNullParameter(request, "request");
            completeRequest(request.outputFile);
        }

        @Override // com.lumiyaviewer.lumiya.res.ResourceRequest
        public void cancelRequest() {
            SLTextureFetchRequest sLTextureFetchRequest;
            SLTextureFetcher sLTextureFetcher;
            Future<?> future;
            Debug.Printf("TextureFetchRequest: cancelled (%s)", getParams$app_debug().getUuid().toString());
            synchronized (this) {
                sLTextureFetchRequest = this.fetchRequest;
                sLTextureFetcher = this.fetcher;
                future = this.fetchTask;
                Unit unit = Unit.INSTANCE;
            }
            if (sLTextureFetcher != null && sLTextureFetchRequest != null) {
                sLTextureFetcher.CancelFetch(sLTextureFetchRequest);
            }
            if (future != null) {
                future.cancel(true);
            }
            this.this$0.downloadExecutor.cancelRequest(this);
            super.cancelRequest();
        }

        @Override // com.lumiyaviewer.lumiya.res.ResourceRequest
        public void completeRequest(File result) {
            /* BUILD 9.99: never deliver an unusable entry as
             * success (zero-byte / error-page / torn commit
             * from any producer); evict it and fail so the
             * holder re-requests and re-fetches. */
            if (result != null && result.exists()
                    && !TextureCache.isUsableCompressedFile(result)) {
                TextureCache.deleteQuietly(result);
                result = null;
            }
            if (result == null || !result.exists()) {
                /* A pre-refresh completion must not cooldown
                 * the refresh's own re-fetch. */
                if (TextureCache.refreshEpoch(
                        getParams$app_debug().getUuid())
                        == this.fetchEpoch) {
                    this.this$0.recordFailure(
                            getParams$app_debug().getUuid(),
                            this.fetchAttempted);
                }
            } else {
                this.this$0.fetchCooldownUntil.remove(getParams$app_debug().getUuid().toString());
                this.this$0.fetchFailureStreak.remove(getParams$app_debug().getUuid().toString());
                this.this$0.settledFailed.remove(getParams$app_debug().getUuid().toString());
                TextureCache.touchCacheFile(result);
                TextureCache.INSTANCE.getInstance()
                        .maybeEvictDiskCache(false);
            }
            this.this$0.downloadExecutor.completeRequest(this);
            super.completeRequest(result);
        }

        @Override // com.lumiyaviewer.lumiya.res.ResourceRequest
        public void execute() {
            this.fetchTask = HTTPFetchExecutor.INSTANCE.getInstance().submit(this);
        }

        @Override // com.lumiyaviewer.lumiya.utils.HasPriority
        public int getPriority() {
            switch (WhenMappings.$EnumSwitchMapping$0[getParams$app_debug().getTextureClass().ordinal()]) {
                case 1:
                    return 1;
                case 2:
                    return 0;
                default:
                    return 2;
            }
        }

        /* JADX WARN: Code duplicated, block: B:135:0x0237 A[SYNTHETIC] */
        /* JADX WARN: Code duplicated, block: B:140:0x0259 A[SYNTHETIC] */
        /* JADX WARN: Code duplicated, block: B:83:0x0221  */
        /* JADX WARN: Code duplicated, block: B:85:0x0229  */
        /* JADX WARN: Code duplicated, block: B:91:0x023d  */
        /* JADX WARN: Unreachable blocks removed: 2, instructions: 4 */
        @Override // java.lang.Runnable
        public void run() {
            SLTextureFetcher currentFetcher = this.fetcher;
            if (currentFetcher == null) {
                completeRequest((File) null);
                return;
            }
            String capURL = currentFetcher.getCapURL();
            String appearanceService =
                    currentFetcher.getAgentAppearanceService();
            DrawableTextureParams params = getParams$app_debug();
            ArrayList<URL> httpUrls = new ArrayList<>(2);
            UUID avatarUUID = params.getAvatarUUID();
            AvatarTextureFaceIndex faceIndex =
                    params.getAvatarFaceIndex();
            if (appearanceService != null && avatarUUID != null
                    && faceIndex != null) {
                String serviceBase = KtTextDefaults
                        .endsWith$default(appearanceService, "/",
                                false, 2, (Object) null)
                        ? appearanceService
                        : appearanceService + '/';
                try {
                    httpUrls.add(new URL(serviceBase + "texture/"
                            + avatarUUID + '/'
                            + faceIndex.getBakedTextureName() + '/'
                            + params.getUuid()));
                } catch (MalformedURLException e) {
                    Debug.Warning(e);
                }
            }
            if (capURL != null) {
                try {
                    httpUrls.add(new URL(capURL
                            + "/?texture_id=" + params.getUuid()));
                } catch (MalformedURLException e2) {
                    Debug.Warning(e2);
                }
            }
            if (httpUrls.isEmpty()) {
                this.this$0.downloadExecutor.queueRequest(this);
                return;
            }
            this.fetchAttempted = true;
            /* BUILD 9.99: unique .part per request. The shared
             * fixed ".part" let concurrent requests for one
             * UUID under different params (and the UDP path,
             * same name) interleave writes and commit the
             * mixture as a plausible-header corrupt .jp2. */
            File partFile = new File(
                    this.compressedFile.getAbsolutePath() + ".part-"
                            + TextureCache.uniqueTmpSuffix());
            File tempOutputDir = partFile.getParentFile();
            if (tempOutputDir != null) {
                tempOutputDir.mkdirs();
            }
            for (URL url : httpUrls) {
                for (int attempt = 0; attempt < 2; attempt++) {
                    if (Thread.currentThread().isInterrupted()) {
                        break;
                    }
                    Debug.Log("TextureFetchRequest: Fetching texture "
                            + params.getUuid() + ", url = " + url);
                    try {
                        OkHttpClient okHttpClient =
                                SLHTTPSConnection.INSTANCE
                                        .getOkHttpClient();
                        Response response = okHttpClient.newCall(
                                new Request.Builder().url(url)
                                        .header(HttpHeaders.ACCEPT,
                                                "image/x-j2c")
                                        .build()).execute();
                        try {
                            if (!response.isSuccessful()) {
                                throw new IOException(
                                        "Response code "
                                                + response.code());
                            }
                            ResponseBody body = response.body();
                            Intrinsics.checkNotNull(body);
                            long contentLength = body.contentLength();
                            InputStream input = body.byteStream();
                            BufferedOutputStream output =
                                    new BufferedOutputStream(
                                            new FileOutputStream(
                                                    partFile));
                            try {
                                ByteStreams.copy(input, output);
                            } finally {
                                output.close();
                            }
                            /* BUILD 9.99: validate before commit.
                             * A 200 error page, an empty body, or
                             * a truncated chunked body used to be
                             * renamed into the cache as-is and
                             * served on every later request. */
                            if (partFile.length() <= 0
                                    || (contentLength > 0
                                        && partFile.length()
                                                != contentLength)
                                    || !TextureCache.isPlausibleJpeg2000(partFile)) {
                                Debug.Log("TextureFetchRequest: "
                                        + "rejecting unusable "
                                        + "texture body for "
                                        + params.getUuid());
                                partFile.delete();
                                continue;
                            }
                        } finally {
                            response.close();
                        }
                        if (TextureCache.refreshEpoch(
                                params.getUuid()) != this.fetchEpoch) {
                            /* Refresh deleted the entry while
                             * this fetch ran; do not resurrect
                             * the pre-refresh .jp2. */
                            partFile.delete();
                            completeRequest((File) null);
                            return;
                        }
                        boolean committed;
                        synchronized (this.this$0.lock) {
                            committed = partFile.renameTo(
                                    this.compressedFile);
                        }
                        if (committed) {
                            completeRequest(this.compressedFile);
                            return;
                        }
                        Debug.Log("TextureFetchRequest: cannot "
                                + "commit texture cache file "
                                + this.compressedFile);
                        partFile.delete();
                    } catch (IOException e) {
                        Debug.Warning(e);
                        partFile.delete();
                        /* A full disk is one cause; recycle
                         * oldest entries so the retry / UDP
                         * fallback has room. */
                        TextureCache.INSTANCE.getInstance()
                                .maybeEvictDiskCache(false);
                    }
                }
                if (Thread.currentThread().isInterrupted()) {
                    break;
                }
            }
            Future<?> future = this.fetchTask;
            if (!(future != null && future.isCancelled())) {
                Debug.Log("TextureFetchRequest: HTTP fetch "
                        + "unsuccessful. Trying UDP.");
                this.this$0.downloadExecutor.queueRequest(this);
            }
        }

        @Override // com.lumiyaviewer.lumiya.res.executors.Startable
        public void start() {
            SLTextureFetchRequest sLTextureFetchRequest;
            SLTextureFetcher currentFetcher = this.fetcher;
            if (currentFetcher == null) {
                TextureFetchRequest $this$start_u24lambda_u243 = this;
                $this$start_u24lambda_u243.completeRequest((File) null);
                return;
            }
            DrawableTextureParams params = getParams$app_debug();
            synchronized (this) {
                sLTextureFetchRequest = new SLTextureFetchRequest(params.getUuid(), 0, params.getTextureClass(), params.getAvatarFaceIndex(), params.getAvatarUUID(), this.compressedFile);
                sLTextureFetchRequest.setOnFetchComplete(this);
                this.fetchRequest = sLTextureFetchRequest;
                Unit unit = Unit.INSTANCE;
            }
            this.fetchAttempted = true;
            currentFetcher.BeginFetch(sLTextureFetchRequest);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.lumiyaviewer.lumiya.res.ResourceManager
    public ResourceRequest<DrawableTextureParams, File> CreateNewRequest(DrawableTextureParams params, ResourceManager<DrawableTextureParams, File> manager) {
        Intrinsics.checkNotNullParameter(params, "params");
        Intrinsics.checkNotNullParameter(manager, "manager");
        return new TextureFetchRequest(this, params, manager, TextureCache.INSTANCE.getInstance().getTextureCompressedFile(params), this.fetcher);
    }

    @Override // com.lumiyaviewer.lumiya.res.ResourceManager
    public void RequestResource(DrawableTextureParams params, ResourceConsumer consumer) {
        Intrinsics.checkNotNullParameter(params, "params");
        Intrinsics.checkNotNullParameter(consumer, "consumer");
        File oldFile = TextureCache.INSTANCE.getInstance().getTextureCompressedFileOld(params);
        File newFile = TextureCache.INSTANCE.getInstance().getTextureCompressedFile(params);
        /* BUILD 9.99: validate before serving, sharded path
         * first. Existence alone used to be enough, and the
         * legacy path shadowed the sharded one, so a
         * zero-byte / error-page / torn legacy entry was
         * served forever and hid any good sharded entry.
         * Unusable entries are deleted here so this request
         * re-fetches instead of failing on poison. */
        File existingFile = null;
        synchronized (this.lock) {
            if (TextureCache.isUsableCompressedFile(newFile)) {
                existingFile = newFile;
            } else {
                if (newFile.exists()) {
                    newFile.delete();
                }
                if (TextureCache.isUsableCompressedFile(oldFile)) {
                    existingFile = oldFile;
                } else if (oldFile.exists()) {
                    oldFile.delete();
                }
            }
        }
        if (existingFile != null) {
            TextureCache.touchCacheFile(existingFile);
            consumer.OnResourceReady(existingFile, false);
            return;
        }
        Long settledUntil = this.settledFailed.get(params.getUuid().toString());
        if (settledUntil != null) {
            if (System.currentTimeMillis() < settledUntil.longValue()) {
                consumer.OnResourceReady(null, false);
                return;
            }
            this.settledFailed.remove(params.getUuid().toString());
        }
        Long cooldownUntil = this.fetchCooldownUntil.get(params.getUuid().toString());
        if (cooldownUntil != null) {
            if (System.currentTimeMillis() < cooldownUntil.longValue()) {
                consumer.OnResourceReady(null, false);
                return;
            }
            this.fetchCooldownUntil.remove(params.getUuid().toString());
        }
        super.RequestResource(params, consumer);
    }

    /* BUILD 9.99: shared failure bookkeeping (10 s cooldown;
     * settled-failure 60 s after 3 counted failures).
     * In-memory only and cleared on session change, so it
     * can never stick across logins. */
    private void recordFailure(java.util.UUID uuid,
            boolean countStreak) {
        String key = uuid.toString();
        this.fetchCooldownUntil.put(key, Long.valueOf(
                System.currentTimeMillis()
                        + MinimapFragment.MAP_LOAD_TIMEOUT_MS));
        if (countStreak) {
            Integer num = this.fetchFailureStreak.get(key);
            int streak = (num == null ? 0 : num.intValue()) + 1;
            this.fetchFailureStreak.put(key,
                    Integer.valueOf(streak));
            if (streak >= 3) {
                this.settledFailed.put(key, Long.valueOf(
                        System.currentTimeMillis() + 60000));
                Debug.Printf("TextureCompressedCache: %s "
                        + "settled-failed after %d failures",
                        key, Integer.valueOf(streak));
            }
        }
    }

    /* BUILD 9.99: a decode failure of a freshly fetched
     * entry feeds the same cooldown as a fetch failure, so
     * evict-and-refetch self-heal cannot hammer the network
     * on a genuinely bad asset. */
    public final void noteDecodeFailure(java.util.UUID uuid) {
        if (uuid != null) {
            recordFailure(uuid, true);
        }
    }

    /* BUILD 39 (release line): drop the fetch-failure bookkeeping for one
       texture so a manual texture refresh re-fetches it immediately instead
       of being suppressed by a cooldown / settled-failure window. */
    public final void clearFetchState(java.util.UUID uuid) {
        if (uuid == null) {
            return;
        }
        String key = uuid.toString();
        this.fetchCooldownUntil.remove(key);
        this.fetchFailureStreak.remove(key);
        this.settledFailed.remove(key);
    }

    /* BUILD 9.75: texture-cache clear drops all fetch
       failure bookkeeping so cleared textures refetch. */
    public final void clearAllFetchState() {
        this.fetchCooldownUntil.clear();
        this.fetchFailureStreak.clear();
        this.settledFailed.clear();
    }

    public final void setFetcher(SLTextureFetcher textureFetcher) {
        if (textureFetcher != null && textureFetcher != this.fetcher) {
            this.fetchCooldownUntil.clear();
            this.fetchFailureStreak.clear();
            this.settledFailed.clear();
        }
        this.fetcher = textureFetcher;
    }

    public final void setMaxTextureDownloads(int maxTextureDownloads) {
        if (maxTextureDownloads > 0) {
            this.downloadExecutor.setMaxConcurrentTasks(maxTextureDownloads);
            HTTPFetchExecutor httpFetchExecutor = HTTPFetchExecutor.INSTANCE.getInstance();
            if (maxTextureDownloads > httpFetchExecutor.getMaximumPoolSize()) {
                httpFetchExecutor.setMaximumPoolSize(maxTextureDownloads);
                httpFetchExecutor.setCorePoolSize(maxTextureDownloads);
            } else {
                httpFetchExecutor.setCorePoolSize(maxTextureDownloads);
                httpFetchExecutor.setMaximumPoolSize(maxTextureDownloads);
            }
        }
    }
}
