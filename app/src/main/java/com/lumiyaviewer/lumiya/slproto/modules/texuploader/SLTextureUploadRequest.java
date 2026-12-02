package com.lumiyaviewer.lumiya.slproto.modules.texuploader;

import com.google.common.net.HttpHeaders;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.slproto.https.LLSDXMLRequest;
import com.lumiyaviewer.lumiya.slproto.https.SLHTTPSConnection;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDException;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDUndefined;
import java.io.File;
import java.io.IOException;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.ResponseBody;

/* JADX INFO: compiled from: SLTextureUploadRequest.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u00006\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0006\b\u0016\u0018\u0000 \u00142\u00020\u0001:\u0002\u0014\u0015B\u0017\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006J\b\u0010\u000e\u001a\u0004\u0018\u00010\rJ\b\u0010\u000f\u001a\u00020\u0010H\u0016J\u000e\u0010\u0011\u001a\u00020\u00102\u0006\u0010\u0007\u001a\u00020\bJ\u000e\u0010\u0012\u001a\u00020\u00102\u0006\u0010\u0013\u001a\u00020\nR\u000e\u0010\u0007\u001a\u00020\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\t\u001a\u0004\u0018\u00010\n8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u000b\u001a\u0004\u0018\u00010\u0003X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\f\u001a\u0004\u0018\u00010\rX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u0016"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/texuploader/SLTextureUploadRequest;", "Ljava/lang/Runnable;", "file", "Ljava/io/File;", "textureLayer", "", "(Ljava/io/File;I)V", "capURL", "", "onUploadComplete", "Lcom/lumiyaviewer/lumiya/slproto/modules/texuploader/SLTextureUploadRequest$TextureUploadCompleteListener;", "sourceFile", "textureID", "Ljava/util/UUID;", "getTextureID", "run", "", "setCapURL", "setOnUploadComplete", "textureUploadCompleteListener", "Companion", "TextureUploadCompleteListener", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SLTextureUploadRequest implements Runnable {
    private static final MediaType MEDIA_TYPE_JP2;
    private String capURL;
    public TextureUploadCompleteListener onUploadComplete;
    private File sourceFile;
    private UUID textureID;
    private int textureLayer;

    /* JADX INFO: compiled from: SLTextureUploadRequest.kt */
    @Metadata(d1 = {"\u0000\u0016\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\bf\u0018\u00002\u00020\u0001J\u0010\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u0005H&¨\u0006\u0006"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/texuploader/SLTextureUploadRequest$TextureUploadCompleteListener;", "", "OnTextureUploadComplete", "", "textureUploadRequest", "Lcom/lumiyaviewer/lumiya/slproto/modules/texuploader/SLTextureUploadRequest;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public interface TextureUploadCompleteListener {
        void OnTextureUploadComplete(SLTextureUploadRequest textureUploadRequest);
    }

    public SLTextureUploadRequest(File file, int textureLayer) {
        Intrinsics.checkNotNullParameter(file, "file");
        this.capURL = "";
        this.sourceFile = file;
        this.textureLayer = textureLayer;
    }

    public final UUID getTextureID() {
        return this.textureID;
    }

    @Override // java.lang.Runnable
    public void run() {
        try {
            String uploaderURL = new LLSDXMLRequest().PerformRequest(this.capURL, new LLSDUndefined()).byKey("uploader").asString();
            Debug.Log("TextureUploader: uploader URL = " + uploaderURL);
            OkHttpClient okHttpClient = SLHTTPSConnection.INSTANCE.getOkHttpClient();
            Request.Builder builderHeader = new Request.Builder().url(uploaderURL).header(HttpHeaders.ACCEPT, "application/llsd+xml");
            RequestBody.Companion companion = RequestBody.Companion;
            File file = this.sourceFile;
            Intrinsics.checkNotNull(file);
            Response response = okHttpClient.newCall(builderHeader.post(companion.create(file, MEDIA_TYPE_JP2)).build()).execute();
            try {
                if (!response.isSuccessful()) {
                    throw new IOException("Error code " + response.code());
                }
                LLSDNode.Companion companion2 = LLSDNode.INSTANCE;
                ResponseBody responseBodyBody = response.body();
                Intrinsics.checkNotNull(responseBodyBody);
                LLSDNode reply = companion2.parseXML(responseBodyBody.byteStream(), null);
                Debug.Log("TextureUploader: LLSD response = " + reply.serializeToXML());
                this.textureID = reply.byKey("new_asset").asUUID();
                response.close();
                TextureUploadCompleteListener listener = this.onUploadComplete;
                if (listener != null) {
                    listener.OnTextureUploadComplete(this);
                }
            } catch (Throwable th) {
                response.close();
                throw th;
            }
        } catch (LLSDException e) {
            Debug.Warning(e);
        } catch (IOException e2) {
            Debug.Warning(e2);
        }
    }

    public final void setCapURL(String capURL) {
        Intrinsics.checkNotNullParameter(capURL, "capURL");
        this.capURL = capURL;
    }

    public final void setOnUploadComplete(TextureUploadCompleteListener textureUploadCompleteListener) {
        Intrinsics.checkNotNullParameter(textureUploadCompleteListener, "textureUploadCompleteListener");
        this.onUploadComplete = textureUploadCompleteListener;
    }

    static {
        MediaType mediaType = MediaType.parse("image/x-j2c");
        Intrinsics.checkNotNull(mediaType);
        MEDIA_TYPE_JP2 = mediaType;
    }
}
