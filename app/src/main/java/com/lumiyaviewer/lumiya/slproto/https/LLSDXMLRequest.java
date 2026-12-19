package com.lumiyaviewer.lumiya.slproto.https;

import androidx.core.os.EnvironmentCompat;
import com.google.common.net.HttpHeaders;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDXMLException;
import java.io.IOException;
import java.io.InputStream;
import java.util.concurrent.atomic.AtomicReference;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import okhttp3.Call;
import okhttp3.MediaType;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.ResponseBody;

/* JADX INFO: compiled from: LLSDXMLRequest.kt */
/* JADX INFO: loaded from: classes12.dex */
@Metadata(d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0003\b\u0016\u0018\u0000 \r2\u00020\u0001:\u0001\rB\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\u0006\u001a\u00020\u0007H\u0016J\u001a\u0010\b\u001a\u00020\t2\u0006\u0010\n\u001a\u00020\u000b2\b\u0010\f\u001a\u0004\u0018\u00010\tH\u0016R\u0016\u0010\u0003\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\u00050\u0004X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u000e"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/https/LLSDXMLRequest;", "", "()V", "callRef", "Ljava/util/concurrent/atomic/AtomicReference;", "Lokhttp3/Call;", "InterruptRequest", "", "PerformRequest", "Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDNode;", "str", "", "lsdNode", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class LLSDXMLRequest {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final MediaType MEDIA_TYPE_LLSD_XML = MediaType.parse("application/llsd+xml");
    private AtomicReference<Call> callRef = new AtomicReference<>(null);

    public void InterruptRequest() {
        Call call = this.callRef.get();
        if (call != null) {
            try {
                call.cancel();
            } catch (Exception e) {
                Debug.Warning(e);
            }
        }
    }

    /* BUILD 9.63: AgentProfile save is a PUT (Firestorm
     * put_avatar_properties_coro). Same client/LLSD body. */
    public LLSDNode PerformPutRequest(String str, LLSDNode lsdNode) throws IOException, LLSDXMLException {
        return perform(str, lsdNode, true);
    }

    public LLSDNode PerformRequest(String str, LLSDNode lsdNode) throws IOException, LLSDXMLException {
        return perform(str, lsdNode, false);
    }

    /* BUILD 9.69: EEP editing needs DELETE and the
     * failure body ({success, message}) preserved
     * instead of thrown away as "Unexpected code N". */
    public static final class Result {
        public int code;
        public LLSDNode node;
    }

    public Result performWithResult(String str,
            LLSDNode lsdNode, String method)
            throws IOException {
        Result result = new Result();
        Request.Builder builder = new Request.Builder()
                .url(str);
        RequestBody body = lsdNode != null
                ? RequestBody.Companion.create(
                        lsdNode.serializeToXML(),
                        MEDIA_TYPE_LLSD_XML)
                : null;
        if ("PUT".equals(method)) {
            builder.put(body != null ? body
                    : RequestBody.Companion.create(
                            "", MEDIA_TYPE_LLSD_XML));
        } else if ("DELETE".equals(method)) {
            if (body != null) {
                builder.delete(body);
            } else {
                builder.delete();
            }
        } else if (body != null) {
            builder.post(body);
        }
        builder.header(HttpHeaders.ACCEPT,
                "application/llsd+binary;q=0.5,"
                + "application/llsd+xml;q=0.1");
        Call newCall = SLHTTPSConnection.INSTANCE
                .getOkHttpClient().newCall(builder.build());
        this.callRef.set(newCall);
        try {
            Response execute = newCall.execute();
            try {
                result.code = execute.code();
                ResponseBody responseBody = execute.body();
                if (responseBody != null) {
                    String contentType = execute.header(
                            HttpHeaders.CONTENT_TYPE,
                            EnvironmentCompat.MEDIA_UNKNOWN);
                    try {
                        result.node = LLSDNode.INSTANCE
                                .fromAny(responseBody
                                        .byteStream(),
                                        contentType != null
                                                ? contentType
                                                : EnvironmentCompat
                                                        .MEDIA_UNKNOWN);
                    } catch (Exception e) {
                        result.node = null;
                    }
                }
                execute.close();
                this.callRef.set(null);
                return result;
            } catch (Throwable th) {
                execute.close();
                throw th;
            }
        } catch (Throwable th2) {
            this.callRef.set(null);
            if (th2 instanceof IOException) {
                throw (IOException) th2;
            }
            throw new IOException(th2);
        }
    }

    public LLSDNode PerformDeleteRequest(String str)
            throws IOException, LLSDXMLException {
        Result result = performWithResult(str, null,
                "DELETE");
        if (result.code < 200 || result.code >= 300) {
            throw new IOException(
                    "Unexpected code " + result.code);
        }
        return result.node;
    }

    private LLSDNode perform(String str, LLSDNode lsdNode, boolean put) throws IOException, LLSDXMLException {
        String str2 = EnvironmentCompat.MEDIA_UNKNOWN;
        Intrinsics.checkNotNullParameter(str, "str");
        Request.Builder builder = new Request.Builder().url(str);
        if (lsdNode != null) {
            RequestBody body = RequestBody.Companion.create(lsdNode.serializeToXML(), MEDIA_TYPE_LLSD_XML);
            if (put) {
                builder.put(body);
            } else {
                builder.post(body);
            }
        }
        builder.header(HttpHeaders.ACCEPT, "application/llsd+binary;q=0.5,application/llsd+xml;q=0.1");
        Call newCall = SLHTTPSConnection.INSTANCE.getOkHttpClient().newCall(builder.build());
        this.callRef.set(newCall);
        try {
            Response execute = newCall.execute();
            try {
                if (!execute.isSuccessful()) {
                    throw new IOException("Unexpected code " + execute.code());
                }
                ResponseBody body = execute.body();
                if (body == null) {
                    throw new IOException("Null response body");
                }
                String contentType = execute.header(HttpHeaders.CONTENT_TYPE, EnvironmentCompat.MEDIA_UNKNOWN);
                LLSDNode.Companion companion = LLSDNode.INSTANCE;
                InputStream inputStreamByteStream = body.byteStream();
                if (contentType != null) {
                    str2 = contentType;
                }
                LLSDNode lLSDNodeFromAny = companion.fromAny(inputStreamByteStream, str2);
                execute.close();
                this.callRef.set(null);
                return lLSDNodeFromAny;
            } catch (Throwable th) {
                execute.close();
                throw th;
            }
        } catch (Throwable th2) {
            this.callRef.set(null);
            throw th2;
        }
    }

    /* JADX INFO: compiled from: LLSDXMLRequest.kt */
    @Metadata(d1 = {"\u0000\u0014\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002R\u0018\u0010\u0003\u001a\u0004\u0018\u00010\u00048\u0002X\u0083\u0004¢\u0006\b\n\u0000\u0012\u0004\b\u0005\u0010\u0002¨\u0006\u0006"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/https/LLSDXMLRequest$Companion;", "", "()V", "MEDIA_TYPE_LLSD_XML", "Lokhttp3/MediaType;", "getMEDIA_TYPE_LLSD_XML$annotations", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        @JvmStatic
        private static /* synthetic */ void getMEDIA_TYPE_LLSD_XML$annotations() {
        }

        private Companion() {
        }
    }
}
