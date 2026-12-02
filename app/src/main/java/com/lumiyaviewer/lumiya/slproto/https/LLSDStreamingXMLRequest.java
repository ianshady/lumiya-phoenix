package com.lumiyaviewer.lumiya.slproto.https;

import androidx.core.os.EnvironmentCompat;
import com.google.common.net.HttpHeaders;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDStreamingParser;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDXMLException;
import java.io.IOException;
import java.util.concurrent.atomic.AtomicReference;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import okhttp3.Call;
import okhttp3.MediaType;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.ResponseBody;

/* JADX INFO: compiled from: LLSDStreamingXMLRequest.kt */
/* JADX INFO: loaded from: classes12.dex */
@Metadata(d1 = {"\u00002\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0016\u0018\u0000 \u000f2\u00020\u0001:\u0001\u000fB\u0005¢\u0006\u0002\u0010\u0002J\u0006\u0010\u0006\u001a\u00020\u0007J \u0010\b\u001a\u00020\u00072\u0006\u0010\t\u001a\u00020\n2\b\u0010\u000b\u001a\u0004\u0018\u00010\f2\u0006\u0010\r\u001a\u00020\u000eR\u0016\u0010\u0003\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\u00050\u0004X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0010"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/https/LLSDStreamingXMLRequest;", "", "()V", "callRef", "Ljava/util/concurrent/atomic/AtomicReference;", "Lokhttp3/Call;", "InterruptRequest", "", "PerformRequest", "str", "", "lLSDNode", "Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDNode;", "lLSDContentHandler", "Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDStreamingParser$LLSDContentHandler;", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class LLSDStreamingXMLRequest {
    private static final MediaType MEDIA_TYPE_LLSD_XML = MediaType.parse("application/llsd+xml");
    private final AtomicReference<Call> callRef = new AtomicReference<>(null);

    public final void InterruptRequest() {
        Call call = this.callRef.get();
        if (call != null) {
            try {
                call.cancel();
            } catch (Exception e) {
                Debug.Warning(e);
            }
        }
    }

    public final void PerformRequest(String str, LLSDNode lLSDNode, LLSDStreamingParser.LLSDContentHandler lLSDContentHandler) throws IOException {
        Intrinsics.checkNotNullParameter(str, "str");
        Intrinsics.checkNotNullParameter(lLSDContentHandler, "lLSDContentHandler");
        Request.Builder builder = new Request.Builder().url(str).header(HttpHeaders.ACCEPT, "application/llsd+binary;q=0.5,application/llsd+xml;q=0.1");
        if (lLSDNode != null) {
            builder.post(RequestBody.Companion.create(lLSDNode.serializeToXML(), MEDIA_TYPE_LLSD_XML));
        }
        Call newCall = SLHTTPSConnection.INSTANCE.getOkHttpClient().newCall(builder.build());
        this.callRef.set(newCall);
        try {
            Response execute = newCall.execute();
            try {
                if (!execute.isSuccessful()) {
                    throw new IOException("Error response: " + execute.code());
                }
                LLSDStreamingParser.Companion companion = LLSDStreamingParser.INSTANCE;
                ResponseBody responseBodyBody = execute.body();
                Intrinsics.checkNotNull(responseBodyBody);
                companion.parseAny(responseBodyBody.byteStream(), execute.header(HttpHeaders.CONTENT_TYPE, EnvironmentCompat.MEDIA_UNKNOWN), lLSDContentHandler);
                execute.close();
                this.callRef.set(null);
            } catch (Throwable th) {
                execute.close();
                this.callRef.set(null);
                throw th;
            }
        } catch (LLSDXMLException e) {
            this.callRef.set(null);
            throw e;
        } catch (IOException e2) {
            this.callRef.set(null);
            throw e2;
        } catch (Exception e3) {
            this.callRef.set(null);
            throw new IOException(e3.getMessage(), e3);
        }
    }
}
