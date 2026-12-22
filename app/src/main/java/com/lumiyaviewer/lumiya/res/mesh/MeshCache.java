package com.lumiyaviewer.lumiya.res.mesh;

import com.google.common.io.ByteStreams;
import com.google.common.net.HttpHeaders;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.GlobalOptions;
import com.lumiyaviewer.lumiya.res.ResourceFileCache;
import com.lumiyaviewer.lumiya.res.ResourceManager;
import com.lumiyaviewer.lumiya.res.ResourceRequest;
import com.lumiyaviewer.lumiya.res.executors.HTTPFetchExecutor;
import com.lumiyaviewer.lumiya.slproto.https.SLHTTPSConnection;
import com.lumiyaviewer.lumiya.slproto.mesh.MeshData;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Arrays;
import java.util.UUID;
import java.util.concurrent.Future;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.io.CloseableKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.StringCompanionObject;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

/* JADX INFO: compiled from: MeshCache.kt */
/* JADX INFO: loaded from: classes19.dex */
@Metadata(d1 = {"\u0000@\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0004\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0004\u0018\u0000 \u00182\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00030\u0001:\u0002\u0018\u0019B\u0005¢\u0006\u0002\u0010\u0004J\u001a\u0010\f\u001a\u0004\u0018\u00010\u00032\u0006\u0010\r\u001a\u00020\u00022\u0006\u0010\u000e\u001a\u00020\u000fH\u0014J8\u0010\u0010\u001a\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00030\u00112\u0006\u0010\r\u001a\u00020\u00022\u0012\u0010\u0012\u001a\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00030\u00132\u0006\u0010\u000e\u001a\u00020\u000fH\u0014J\u0010\u0010\u0014\u001a\u00020\u000f2\u0006\u0010\r\u001a\u00020\u0002H\u0014J\u0010\u0010\u0015\u001a\u00020\u00162\b\u0010\u0017\u001a\u0004\u0018\u00010\u0006R\"\u0010\u0007\u001a\u0004\u0018\u00010\u00062\b\u0010\u0005\u001a\u0004\u0018\u00010\u0006@BX\u0086\u000e¢\u0006\b\n\u0000\u001a\u0004\b\b\u0010\tR\u000e\u0010\n\u001a\u00020\u000bX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u001a"}, d2 = {"Lcom/lumiyaviewer/lumiya/res/mesh/MeshCache;", "Lcom/lumiyaviewer/lumiya/res/ResourceFileCache;", "Ljava/util/UUID;", "Lcom/lumiyaviewer/lumiya/slproto/mesh/MeshData;", "()V", "<set-?>", "", "capURL", "getCapURL", "()Ljava/lang/String;", "capURLlock", "", "createResourceFromFile", "params", "file", "Ljava/io/File;", "createResourceGenRequest", "Lcom/lumiyaviewer/lumiya/res/ResourceRequest;", "manager", "Lcom/lumiyaviewer/lumiya/res/ResourceManager;", "getResourceFile", "setCapURL", "", "url", "Companion", "MeshDownloadRequest", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class MeshCache extends ResourceFileCache<MeshCache.Key, MeshData> {

    /* BUILD 9.96: mesh download cap (was unbounded
     * ByteStreams.copy into the .tmp file). */
    public static final long MAX_MESH_DOWNLOAD_BYTES =
            32L * 1024L * 1024L;

    public static long copyCapped(InputStream in, OutputStream out,
            long cap) throws IOException {
        byte[] buf = new byte[16384];
        long total = 0;
        int n;
        while ((n = in.read(buf)) >= 0) {
            total += n;
            if (total > cap) {
                throw new IOException(
                        "mesh download exceeds cap " + cap);
            }
            out.write(buf, 0, n);
        }
        return total;
    }

    public MeshCache() {
        super(com.lumiyaviewer.lumiya.res.CachePolicy.scaledBytes("MeshCache", 48, 512,
                new com.google.common.cache.Weigher<Key, MeshData>() {
                    @Override
                    public int weigh(Key k, MeshData v) {
                        return v == null ? 1 : v.retainedBytes();
                    }
                }));
    }

    /* BUILD 9.45: wrapper cache key -- mesh asset UUID
     * plus the requested MeshRendering ordinal (dynamic
     * LOD tier under the user ceiling). The on-disk file
     * is still keyed by UUID alone (getResourceFile
     * below): the asset carries every LOD block, so tiers
     * share one download and differ only in decode. */
    public static final class Key {
        public final UUID uuid;
        public final int lodOrdinal;

        public Key(UUID uuid, int lodOrdinal) {
            this.uuid = uuid;
            this.lodOrdinal = lodOrdinal;
        }

        @Override
        public boolean equals(Object other) {
            if (other == this) {
                return true;
            }
            if (!(other instanceof Key)) {
                return false;
            }
            Key that = (Key) other;
            return this.lodOrdinal == that.lodOrdinal
                    && (this.uuid == null ? that.uuid == null
                            : this.uuid.equals(that.uuid));
        }

        @Override
        public int hashCode() {
            return (this.uuid == null ? 0 : this.uuid.hashCode()) * 31
                    + this.lodOrdinal;
        }
    }

    /* BUILD 9.45: decode at the key's requested ordinal
     * under the current user ceiling. Ordinal is clamped
     * into the enum; disabled (4) throws inside MeshData
     * exactly as the global disabled setting did. */
    static MeshData decodeForKey(Key key, File file)
            throws java.io.IOException {
        GlobalOptions.MeshRendering[] values =
                GlobalOptions.MeshRendering.values();
        int ordinal = key.lodOrdinal;
        if (ordinal < 0) {
            ordinal = 0;
        }
        if (ordinal >= values.length) {
            ordinal = values.length - 1;
        }
        MeshData meshData = new MeshData(file, values[ordinal],
                GlobalOptions.INSTANCE.getInstance().meshRendering);
        meshData.setMeshId(key.uuid);
        return meshData;
    }

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final int MAX_ATTEMPTS = 2;
    private static volatile File baseDir;
    private volatile String capURL;
    private final Object capURLlock = new Object();

    @JvmStatic
    public static final void onCacheDirChanged() {
        INSTANCE.onCacheDirChanged();
    }

    public final String getCapURL() {
        return this.capURL;
    }

    /* JADX INFO: compiled from: MeshCache.kt */
    @Metadata(d1 = {"\u00004\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0003\b\u0082\u0004\u0018\u00002\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00030\u00012\u00020\u0004B)\u0012\u0006\u0010\u0005\u001a\u00020\u0002\u0012\u0012\u0010\u0006\u001a\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00030\u0007\u0012\u0006\u0010\b\u001a\u00020\t¢\u0006\u0002\u0010\nJ\b\u0010\r\u001a\u00020\u000eH\u0016J\b\u0010\u000f\u001a\u00020\u000eH\u0016J\b\u0010\u0010\u001a\u00020\u000eH\u0016R\u0014\u0010\u000b\u001a\b\u0012\u0002\b\u0003\u0018\u00010\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\tX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0011"}, d2 = {"Lcom/lumiyaviewer/lumiya/res/mesh/MeshCache$MeshDownloadRequest;", "Lcom/lumiyaviewer/lumiya/res/ResourceRequest;", "Ljava/util/UUID;", "Lcom/lumiyaviewer/lumiya/slproto/mesh/MeshData;", "Ljava/lang/Runnable;", "uuid", "manager", "Lcom/lumiyaviewer/lumiya/res/ResourceManager;", "outputFile", "Ljava/io/File;", "(Lcom/lumiyaviewer/lumiya/res/mesh/MeshCache;Ljava/util/UUID;Lcom/lumiyaviewer/lumiya/res/ResourceManager;Ljava/io/File;)V", "downloadTask", "Ljava/util/concurrent/Future;", "cancelRequest", "", "execute", "run", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private final class MeshDownloadRequest extends ResourceRequest<MeshCache.Key, MeshData> implements Runnable {
        private volatile Future<?> downloadTask;
        private final File outputFile;
        final /* synthetic */ MeshCache this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public MeshDownloadRequest(MeshCache this$0, MeshCache.Key uuid, ResourceManager<MeshCache.Key, MeshData> manager, File outputFile) {
            super(uuid, manager);
            Intrinsics.checkNotNullParameter(uuid, "uuid");
            Intrinsics.checkNotNullParameter(manager, "manager");
            Intrinsics.checkNotNullParameter(outputFile, "outputFile");
            this.this$0 = this$0;
            this.outputFile = outputFile;
        }

        @Override // com.lumiyaviewer.lumiya.res.ResourceRequest
        public void cancelRequest() {
            Future<?> future = this.downloadTask;
            if (future != null) {
                future.cancel(true);
            }
            super.cancelRequest();
        }

        @Override // com.lumiyaviewer.lumiya.res.ResourceRequest
        public void execute() {
            this.downloadTask = HTTPFetchExecutor.INSTANCE.getInstance().submit(this);
        }

        @Override // java.lang.Runnable
        public void run() {
            String str;
            Object obj = this.this$0.capURLlock;
            MeshCache meshCache = this.this$0;
            synchronized (obj) {
                String s = null;
                while (s == null) {
                    s = meshCache.getCapURL();
                    if (s == null) {
                        try {
                            Object obj2 = meshCache.capURLlock;
                            Intrinsics.checkNotNull(obj2, "null cannot be cast to non-null type java.lang.Object");
                            obj2.wait();
                        } catch (InterruptedException e) {
                            /* BUILD 9.96: honour interrupt
                             * (cancel) instead of waiting for
                             * a cap URL forever. */
                            Thread.currentThread().interrupt();
                            Future<?> f = this.downloadTask;
                            if (f == null || !f.isCancelled()) {
                                completeRequest(null);
                            }
                            return;
                        }
                    }
                }
                str = s;
                Unit unit = Unit.INSTANCE;
            }
            File partFile = new File(this.outputFile.getAbsolutePath() + ".tmp-" + java.util.UUID.randomUUID()); /* BUILD 9.100 unique temp */
            String url = str + "/?mesh_id=" + getParams$app_debug().uuid;
            Debug.Printf("Fetching mesh: %s", url);
            for (int attempt = 0; attempt < 2 && !Thread.currentThread().isInterrupted(); attempt++) {
                try {
                    Response response = SLHTTPSConnection.INSTANCE.getOkHttpClient().newCall(new Request.Builder().url(url).header(HttpHeaders.ACCEPT, "application/octet-stream").build()).execute();
                    try {
                        if (!response.isSuccessful()) {
                            throw new IOException("Error response code " + response.code());
                        }
                        File parentFile = partFile.getParentFile();
                        if (parentFile != null) {
                            parentFile.mkdirs();
                        }
                        BufferedOutputStream bufferedOutputStream = new BufferedOutputStream(new FileOutputStream(partFile));
                        try {
                            BufferedOutputStream output = bufferedOutputStream;
                            ResponseBody responseBodyBody = response.body();
                            Intrinsics.checkNotNull(responseBodyBody);
                            long copied = copyCapped(responseBodyBody.byteStream(), output, MAX_MESH_DOWNLOAD_BYTES);
                            /* BUILD 9.74: close (flush) BEFORE
                             * rename -- renaming first left a
                             * crash window where a truncated
                             * .mesh was committed as canonical. */
                            bufferedOutputStream.close();
                            File parentFile2 = this.outputFile.getParentFile();
                            if (parentFile2 != null) {
                                parentFile2.mkdirs();
                            }
                            boolean saved = partFile.renameTo(this.outputFile);
                            Debug.Printf("MeshFetch: Saved %d bytes to %s", Long.valueOf(copied), this.outputFile.toString());
                            Unit unit2 = Unit.INSTANCE;
                            CloseableKt.closeFinally(bufferedOutputStream, null);
                            response.close();
                            if (saved) {
                                // UNIFIED10 (Fix 1): carry the mesh asset
                                // UUID (this request's resource key) into
                                // MeshData for override provenance.
                                MeshData meshData;
                                try {
                                    meshData = decodeForKey(getParams$app_debug(), this.outputFile);
                                } catch (IOException | RuntimeException decodeFailure) {
                                    /* BUILD 9.74: freshly saved
                                     * file does not decode --
                                     * delete it rather than
                                     * poisoning the disk cache. */
                                    deletePoisonedMeshFile(this.outputFile);
                                    throw decodeFailure;
                                }
                                completeRequest(meshData);
                                return;
                            }
                            partFile.delete();
                        } catch (Throwable th) {
                            try {
                                throw th;
                            } catch (Throwable th2) {
                                CloseableKt.closeFinally(bufferedOutputStream, th);
                                throw th2;
                            }
                        }
                    } catch (Throwable th3) {
                        response.close();
                        throw th3;
                    }
                } catch (IOException e2) {
                    Debug.Warning(e2);
                    partFile.delete();
                }
            }
            Future<?> future = this.downloadTask;
            boolean z = false;
            if (future != null && future.isCancelled()) {
                z = true;
            }
            if (!z) {
                completeRequest(null);
            }
        }
    }

    /* JADX INFO: compiled from: MeshCache.kt */
    @Metadata(d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\b\u0010\u0007\u001a\u00020\u0006H\u0002J\b\u0010\b\u001a\u00020\tH\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u0010\u0010\u0005\u001a\u0004\u0018\u00010\u0006X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\n"}, d2 = {"Lcom/lumiyaviewer/lumiya/res/mesh/MeshCache$Companion;", "", "()V", "MAX_ATTEMPTS", "", "baseDir", "Ljava/io/File;", "getBaseDir", "onCacheDirChanged", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        /* JADX INFO: Access modifiers changed from: private */
        public final File getBaseDir() {
            File dir = MeshCache.baseDir;
            if (dir == null) {
                File dir2 = GlobalOptions.INSTANCE.getInstance().getCacheDir("mesh");
                MeshCache.baseDir = dir2;
                return dir2;
            }
            return dir;
        }

        @JvmStatic
        public final void onCacheDirChanged() {
            MeshCache.baseDir = null;
        }
    }

    /* BUILD 9.74 disk self-heal: a mesh file that fails
     * to decode is poisoned (truncated/corrupt); delete
     * it so the next request re-downloads instead of
     * serving the same failure forever (ResourceFileCache
     * prefers any existing file). The one non-poison
     * decode failure is mesh rendering disabled, which
     * must not purge the cache. */
    static boolean deletePoisonedMeshFile(File file) {
        try {
            if (GlobalOptions.INSTANCE.getInstance().meshRendering
                    == GlobalOptions.MeshRendering.disabled) {
                return false;
            }
        } catch (Throwable ignored) {
        }
        return file != null && file.delete();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.lumiyaviewer.lumiya.res.ResourceFileCache
    public MeshData createResourceFromFile(MeshCache.Key params, File file) {
        Intrinsics.checkNotNullParameter(params, "params");
        Intrinsics.checkNotNullParameter(file, "file");
        try {
            // UNIFIED10 (Fix 1): carry the mesh asset UUID (the resource
            // key) into MeshData for override provenance.
            // BUILD 9.45: decode at the key's LOD ordinal.
            return decodeForKey(params, file);
        } catch (IOException e) {
            deletePoisonedMeshFile(file);
            return null;
        } catch (RuntimeException e) {
            deletePoisonedMeshFile(file);
            return null;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.lumiyaviewer.lumiya.res.ResourceFileCache
    public ResourceRequest<MeshCache.Key, MeshData> createResourceGenRequest(MeshCache.Key params, ResourceManager<MeshCache.Key, MeshData> manager, File file) {
        Intrinsics.checkNotNullParameter(params, "params");
        Intrinsics.checkNotNullParameter(manager, "manager");
        Intrinsics.checkNotNullParameter(file, "file");
        return new MeshDownloadRequest(this, params, manager, file);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.lumiyaviewer.lumiya.res.ResourceFileCache
    public File getResourceFile(MeshCache.Key params) {
        Intrinsics.checkNotNullParameter(params, "params");
        int hashCode = params.uuid.hashCode();
        File baseDir2 = INSTANCE.getBaseDir();
        StringCompanionObject stringCompanionObject = StringCompanionObject.INSTANCE;
        String str = String.format("%02x/%s.mesh", Arrays.copyOf(new Object[]{Integer.valueOf(((hashCode >> 24) ^ (((hashCode >> 8) ^ hashCode) ^ (hashCode >> 16))) & 255), params.uuid.toString()}, 2));
        Intrinsics.checkNotNullExpressionValue(str, "format(...)");
        return new File(baseDir2, str);
    }

    public final void setCapURL(String url) {
        synchronized (this.capURLlock) {
            this.capURL = url;
            Object obj = this.capURLlock;
            Intrinsics.checkNotNull(obj, "null cannot be cast to non-null type java.lang.Object");
            obj.notifyAll();
            Unit unit = Unit.INSTANCE;
        }
    }
}
