package com.lumiyaviewer.lumiya.slproto.https;

import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDXMLException;
import java.io.IOException;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: LLSDXMLAsyncRequest.kt */
/* JADX INFO: loaded from: classes12.dex */
@Metadata(d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\b\u0016\u0018\u00002\u00020\u0001:\u0001\tB\u001d\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007¢\u0006\u0002\u0010\b¨\u0006\n"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/https/LLSDXMLAsyncRequest;", "", "url", "", "requestNode", "Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDNode;", "listener", "Lcom/lumiyaviewer/lumiya/slproto/https/LLSDXMLAsyncRequest$LLSDXMLResultListener;", "(Ljava/lang/String;Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDNode;Lcom/lumiyaviewer/lumiya/slproto/https/LLSDXMLAsyncRequest$LLSDXMLResultListener;)V", "LLSDXMLResultListener", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class LLSDXMLAsyncRequest {

    /* JADX INFO: compiled from: LLSDXMLAsyncRequest.kt */
    @Metadata(d1 = {"\u0000\u0016\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\bæ\u0080\u0001\u0018\u00002\u00020\u0001J\u0012\u0010\u0002\u001a\u00020\u00032\b\u0010\u0004\u001a\u0004\u0018\u00010\u0005H&¨\u0006\u0006"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/https/LLSDXMLAsyncRequest$LLSDXMLResultListener;", "", "onLLSDXMLResult", "", "result", "Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDNode;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public interface LLSDXMLResultListener {
        void onLLSDXMLResult(LLSDNode result);
    }

    public LLSDXMLAsyncRequest(final String url, final LLSDNode requestNode, final LLSDXMLResultListener listener) {
        Intrinsics.checkNotNullParameter(url, "url");
        Intrinsics.checkNotNullParameter(requestNode, "requestNode");
        Intrinsics.checkNotNullParameter(listener, "listener");
        new Thread(new Runnable() { // from class: com.lumiyaviewer.lumiya.slproto.https.LLSDXMLAsyncRequest$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                LLSDXMLAsyncRequest._init_$lambda$0(url, requestNode, listener);
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void _init_$lambda$0(String url, LLSDNode requestNode, LLSDXMLResultListener listener) {
        Intrinsics.checkNotNullParameter(url, "$url");
        Intrinsics.checkNotNullParameter(requestNode, "$requestNode");
        Intrinsics.checkNotNullParameter(listener, "$listener");
        LLSDNode result = null;
        try {
            result = new LLSDXMLRequest().PerformRequest(url, requestNode);
        } catch (LLSDXMLException e) {
            Debug.Warning(e);
        } catch (IOException e2) {
            Debug.Warning(e2);
        }
        listener.onLLSDXMLResult(result);
    }
}
