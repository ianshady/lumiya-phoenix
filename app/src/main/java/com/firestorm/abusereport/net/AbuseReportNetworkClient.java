package com.firestorm.abusereport.net;

import kotlin.text.KtTextDefaults;

import com.firestorm.abusereport.models.AbuseReportEndpointConfig;
import com.firestorm.abusereport.models.AbuseReportErrorState;
import com.firestorm.abusereport.models.AbuseReportRequest;
import com.firestorm.abusereport.models.AbuseReportResult;
import com.firestorm.abusereport.models.DeliveryMethod;
import com.google.common.logging.nano.Vr;
import com.google.common.net.HttpHeaders;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLConnection;
import kotlin.Metadata;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.DebugMetadata;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.io.CloseableKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.Charsets;
import kotlin.text.StringsKt;
import kotlin.text.Typography;
import kotlinx.coroutines.BuildersKt;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.Dispatchers;

/* JADX INFO: compiled from: AbuseReportNetworkClient.kt */
/* JADX INFO: loaded from: classes3.dex */
@Metadata(d1 = {"\u0000>\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010\u0012\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0006\u0018\u00002\u00020\u0001:\u0001\u0018B\u001d\u0012\u0016\b\u0002\u0010\u0002\u001a\u0010\u0012\u0004\u0012\u00020\u0004\u0012\u0004\u0012\u00020\u0005\u0018\u00010\u0003¢\u0006\u0002\u0010\u0006J\u0010\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\bH\u0002J\u0018\u0010\n\u001a\u00020\u000b2\u0006\u0010\f\u001a\u00020\b2\u0006\u0010\r\u001a\u00020\bH\u0002J\u001e\u0010\u000e\u001a\u00020\u000f2\u0006\u0010\u0010\u001a\u00020\u00112\u0006\u0010\u0012\u001a\u00020\u0013H\u0086@¢\u0006\u0002\u0010\u0014J\u001d\u0010\u0015\u001a\u00020\b2\u0006\u0010\u0010\u001a\u00020\u00112\u0006\u0010\u0016\u001a\u00020\u0005H\u0000¢\u0006\u0002\b\u0017R\u001c\u0010\u0002\u001a\u0010\u0012\u0004\u0012\u00020\u0004\u0012\u0004\u0012\u00020\u0005\u0018\u00010\u0003X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0019"}, d2 = {"Lcom/firestorm/abusereport/net/AbuseReportNetworkClient;", "", "udpTransmitter", "Lkotlin/Function1;", "", "", "(Lkotlin/jvm/functions/Function1;)V", "jsonQuote", "", "s", "postJsonToCapability", "Lcom/firestorm/abusereport/net/AbuseReportNetworkClient$CapabilityPostResult;", "urlStr", "jsonBody", "sendReport", "Lcom/firestorm/abusereport/models/AbuseReportResult;", "request", "Lcom/firestorm/abusereport/models/AbuseReportRequest;", "config", "Lcom/firestorm/abusereport/models/AbuseReportEndpointConfig;", "(Lcom/firestorm/abusereport/models/AbuseReportRequest;Lcom/firestorm/abusereport/models/AbuseReportEndpointConfig;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "serializeReportToJson", "includeScreenshot", "serializeReportToJson$abuse_report", "CapabilityPostResult", "abuse-report"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class AbuseReportNetworkClient {
    private final Function1<? super byte[], Boolean> udpTransmitter;

    /* JADX WARN: Multi-variable type inference failed */
    public AbuseReportNetworkClient() {
        this(null, 1, null);
    }

    /* JADX WARN: Multi-variable type inference failed */
    public AbuseReportNetworkClient(Function1<? super byte[], Boolean> function1) {
        this.udpTransmitter = function1;
    }

    public /* synthetic */ AbuseReportNetworkClient(Function1 function1, int i, DefaultConstructorMarker defaultConstructorMarker) {
        this((i & 1) != 0 ? null : function1);
    }

    /* JADX INFO: renamed from: com.firestorm.abusereport.net.AbuseReportNetworkClient$sendReport$2, reason: invalid class name */
    /* JADX INFO: compiled from: AbuseReportNetworkClient.kt */
    @Metadata(d1 = {"\u0000\n\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\u0010\u0000\u001a\u00020\u0001*\u00020\u0002H\u008a@"}, d2 = {"<anonymous>", "Lcom/firestorm/abusereport/models/AbuseReportResult;", "Lkotlinx/coroutines/CoroutineScope;"}, k = 3, mv = {1, 9, 0}, xi = 48)
    @DebugMetadata(c = "com.firestorm.abusereport.net.AbuseReportNetworkClient$sendReport$2", f = "AbuseReportNetworkClient.kt", i = {}, l = {}, m = "invokeSuspend", n = {}, s = {})
    static final class AnonymousClass2 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super AbuseReportResult>, Object> {
        final /* synthetic */ AbuseReportEndpointConfig $config;
        final /* synthetic */ AbuseReportRequest $request;
        int label;
        final /* synthetic */ AbuseReportNetworkClient this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        AnonymousClass2(AbuseReportEndpointConfig abuseReportEndpointConfig, AbuseReportRequest abuseReportRequest, AbuseReportNetworkClient abuseReportNetworkClient, Continuation<?> continuation) {
            super(2, (Continuation) continuation);
            this.$config = abuseReportEndpointConfig;
            this.$request = abuseReportRequest;
            this.this$0 = abuseReportNetworkClient;
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
            return (Continuation<Unit>) (Continuation<?>) new AnonymousClass2(this.$config, this.$request, this.this$0, continuation);
        }

        @Override // kotlin.jvm.functions.Function2
        public final Object invoke(CoroutineScope coroutineScope, Continuation<? super AbuseReportResult> continuation) {
            return ((AnonymousClass2) (Object) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        /* JADX WARN: Code duplicated, block: B:13:0x0032  */
        /* JADX WARN: Code duplicated, block: B:19:0x0045  */
        /* JADX WARN: Code duplicated, block: B:23:0x0056  */
        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            String screenshotId;
            boolean z;
            boolean hasScreenshot;
            IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch (this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    String sshotUrl = this.$config.getSendUserReportWithScreenshotUrl();
                    if (this.$request.getScreenshotBytes() == null) {
                        screenshotId = this.$request.getScreenshotId();
                        if (screenshotId != null || StringsKt.isBlank(screenshotId)) {
                            z = true;
                        } else {
                            z = false;
                        }
                        if (!z || Intrinsics.areEqual(this.$request.getScreenshotId(), "00000000-0000-0000-0000-000000000000")) {
                            hasScreenshot = false;
                        } else {
                            hasScreenshot = true;
                        }
                    } else {
                        if (this.$request.getScreenshotBytes().length == 0) {
                            screenshotId = this.$request.getScreenshotId();
                            if (screenshotId != null) {
                                z = true;
                            } else {
                                z = true;
                            }
                            if (z) {
                            }
                            hasScreenshot = false;
                        } else {
                            hasScreenshot = true;
                        }
                    }
                    if (!StringsKt.isBlank(sshotUrl) && hasScreenshot) {
                        String jsonPayload = this.this$0.serializeReportToJson$abuse_report(this.$request, true);
                        CapabilityPostResult result = this.this$0.postJsonToCapability(sshotUrl, jsonPayload);
                        if (result instanceof CapabilityPostResult.Success) {
                            return new AbuseReportResult.Success("Report delivered via SendUserReportWithScreenshot capability", DeliveryMethod.CAPABILITY_WITH_SCREENSHOT, null, 4, null);
                        }
                    }
                    String sendUrl = this.$config.getSendUserReportUrl();
                    if (!StringsKt.isBlank(sendUrl)) {
                        String jsonPayload2 = this.this$0.serializeReportToJson$abuse_report(this.$request, false);
                        CapabilityPostResult result2 = this.this$0.postJsonToCapability(sendUrl, jsonPayload2);
                        if (result2 instanceof CapabilityPostResult.Success) {
                            return new AbuseReportResult.Success("Report delivered via SendUserReport capability", DeliveryMethod.CAPABILITY_STANDARD, null, 4, null);
                        }
                    }
                    try {
                        byte[] udpPacket = UserReportUdpEncoder.INSTANCE.encode(this.$request, this.$config);
                        Function1 function1 = this.this$0.udpTransmitter;
                        boolean transmitted = function1 != null ? ((Boolean) function1.invoke(udpPacket)).booleanValue() : true;
                        if (transmitted) {
                            return new AbuseReportResult.Success("Report delivered via UDP UserReport fallback", DeliveryMethod.UDP_FALLBACK, null, 4, null);
                        }
                        return new AbuseReportResult.Failure(new AbuseReportErrorState.UdpFailure("UDP transmission returned failure"));
                    } catch (Exception e) {
                        return new AbuseReportResult.Failure(new AbuseReportErrorState.UdpFailure("UDP encoding failed: " + e.getMessage()));
                    }
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }
    }

    public final Object sendReport(AbuseReportRequest request, AbuseReportEndpointConfig config, Continuation<? super AbuseReportResult> continuation) {
        return BuildersKt.withContext(Dispatchers.getIO(), new AnonymousClass2(config, request, this, null), continuation);
    }

    /* JADX INFO: compiled from: AbuseReportNetworkClient.kt */
    @Metadata(d1 = {"\u0000\u0016\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\b2\u0018\u00002\u00020\u0001:\u0002\u0003\u0004B\u0007\b\u0004¢\u0006\u0002\u0010\u0002\u0082\u0001\u0002\u0005\u0006¨\u0006\u0007"}, d2 = {"Lcom/firestorm/abusereport/net/AbuseReportNetworkClient$CapabilityPostResult;", "", "()V", "Error", "Success", "Lcom/firestorm/abusereport/net/AbuseReportNetworkClient$CapabilityPostResult$Error;", "Lcom/firestorm/abusereport/net/AbuseReportNetworkClient$CapabilityPostResult$Success;", "abuse-report"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static abstract class CapabilityPostResult {
        public /* synthetic */ CapabilityPostResult(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        /* JADX INFO: compiled from: AbuseReportNetworkClient.kt */
        @Metadata(d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\bÆ\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002¨\u0006\u0003"}, d2 = {"Lcom/firestorm/abusereport/net/AbuseReportNetworkClient$CapabilityPostResult$Success;", "Lcom/firestorm/abusereport/net/AbuseReportNetworkClient$CapabilityPostResult;", "()V", "abuse-report"}, k = 1, mv = {1, 9, 0}, xi = 48)
        public static final class Success extends CapabilityPostResult {
            public static final Success INSTANCE = new Success();

            private Success() {
                super(null);
            }
        }

        private CapabilityPostResult() {
        }

        /* JADX INFO: compiled from: AbuseReportNetworkClient.kt */
        @Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0002\b\t\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0000\n\u0002\b\u0003\b\u0086\b\u0018\u00002\u00020\u0001B\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006J\t\u0010\u000b\u001a\u00020\u0003HÆ\u0003J\t\u0010\f\u001a\u00020\u0005HÆ\u0003J\u001d\u0010\r\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u0005HÆ\u0001J\u0013\u0010\u000e\u001a\u00020\u000f2\b\u0010\u0010\u001a\u0004\u0018\u00010\u0011HÖ\u0003J\t\u0010\u0012\u001a\u00020\u0003HÖ\u0001J\t\u0010\u0013\u001a\u00020\u0005HÖ\u0001R\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u0007\u0010\bR\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\t\u0010\n¨\u0006\u0014"}, d2 = {"Lcom/firestorm/abusereport/net/AbuseReportNetworkClient$CapabilityPostResult$Error;", "Lcom/firestorm/abusereport/net/AbuseReportNetworkClient$CapabilityPostResult;", "statusCode", "", "message", "", "(ILjava/lang/String;)V", "getMessage", "()Ljava/lang/String;", "getStatusCode", "()I", "component1", "component2", "copy", "equals", "", "other", "", "hashCode", "toString", "abuse-report"}, k = 1, mv = {1, 9, 0}, xi = 48)
        public static final /* data */ class Error extends CapabilityPostResult {
            private final String message;
            private final int statusCode;

            public static /* synthetic */ Error copy$default(Error error, int i, String str, int i2, Object obj) {
                if ((i2 & 1) != 0) {
                    i = error.statusCode;
                }
                if ((i2 & 2) != 0) {
                    str = error.message;
                }
                return error.copy(i, str);
            }

            /* JADX INFO: renamed from: component1, reason: from getter */
            public final int component1() {
                return this.statusCode;
            }

            /* JADX INFO: renamed from: component2, reason: from getter */
            public final String component2() {
                return this.message;
            }

            public final Error copy(int statusCode, String message) {
                Intrinsics.checkNotNullParameter(message, "message");
                return new Error(statusCode, message);
            }

            public boolean equals(Object other) {
                if (this == other) {
                    return true;
                }
                if (!(other instanceof Error)) {
                    return false;
                }
                Error error = (Error) other;
                return this.statusCode == error.statusCode && Intrinsics.areEqual(this.message, error.message);
            }

            public int hashCode() {
                return (Integer.hashCode(this.statusCode) * 31) + this.message.hashCode();
            }

            public String toString() {
                return "Error(statusCode=" + this.statusCode + ", message=" + this.message + ')';
            }

            /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
            public Error(int statusCode, String message) {
                super(null);
                Intrinsics.checkNotNullParameter(message, "message");
                this.statusCode = statusCode;
                this.message = message;
            }

            public final String getMessage() {
                return this.message;
            }

            public final int getStatusCode() {
                return this.statusCode;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final CapabilityPostResult postJsonToCapability(String urlStr, String jsonBody) {
        try {
            URLConnection uRLConnectionOpenConnection = new URL(urlStr).openConnection();
            Intrinsics.checkNotNull(uRLConnectionOpenConnection, "null cannot be cast to non-null type java.net.HttpURLConnection");
            HttpURLConnection conn = (HttpURLConnection) uRLConnectionOpenConnection;
            conn.setRequestMethod("POST");
            boolean z = true;
            conn.setDoOutput(true);
            conn.setRequestProperty(HttpHeaders.CONTENT_TYPE, "application/json; charset=UTF-8");
            conn.setConnectTimeout(Vr.VREvent.EventType.LULLABY_MUTE);
            conn.setReadTimeout(Vr.VREvent.EventType.STREET_VIEW_COLLECTION);
            OutputStreamWriter outputStreamWriter = new OutputStreamWriter(conn.getOutputStream(), Charsets.UTF_8);
            try {
                OutputStreamWriter it = outputStreamWriter;
                it.write(jsonBody);
                Unit unit = Unit.INSTANCE;
                CloseableKt.closeFinally(outputStreamWriter, null);
                int status = conn.getResponseCode();
                if (200 > status || status >= 300) {
                    z = false;
                }
                if (z) {
                    return CapabilityPostResult.Success.INSTANCE;
                }
                return new CapabilityPostResult.Error(status, "HTTP " + status + ' ' + conn.getResponseMessage());
            } catch (Throwable th) {
                try {
                    throw th;
                } catch (Throwable th2) {
                    CloseableKt.closeFinally(outputStreamWriter, th);
                    throw th2;
                }
            }
        } catch (Exception e) {
            String message = e.getMessage();
            if (message == null) {
                message = "Network error";
            }
            return new CapabilityPostResult.Error(-1, message);
        }
    }

    public final String serializeReportToJson$abuse_report(AbuseReportRequest request, boolean includeScreenshot) {
        Intrinsics.checkNotNullParameter(request, "request");
        StringBuilder sb = new StringBuilder("{");
        sb.append("\"report-type\":").append(request.getReportType().getId()).append(",");
        sb.append("\"category\":").append(request.getCategoryId()).append(",");
        sb.append("\"category-name\":").append(jsonQuote(request.getCategoryName())).append(",");
        sb.append("\"check-flags\":").append(request.getCheckFlags()).append(",");
        sb.append("\"summary\":").append(jsonQuote(request.getSummary())).append(",");
        sb.append("\"details\":").append(jsonQuote(request.getDetails())).append(",");
        sb.append("\"version-string\":").append(jsonQuote(request.getVersionString())).append(",");
        sb.append("\"abuser-id\":").append(jsonQuote(request.getAbuserTarget().getId())).append(",");
        sb.append("\"abuser-name\":").append(jsonQuote(request.getAbuserTarget().getName())).append(",");
        sb.append("\"object-id\":").append(jsonQuote(request.getAbuserTarget().getObjectId())).append(",");
        sb.append("\"object-name\":").append(jsonQuote(request.getAbuserTarget().getObjectName())).append(",");
        sb.append("\"owner-name\":").append(jsonQuote(request.getAbuserTarget().getOwnerName())).append(",");
        sb.append("\"owner-id\":").append(jsonQuote(request.getAbuserTarget().getOwnerId())).append(",");
        sb.append("\"abuse-region-name\":").append(jsonQuote(request.getLocation().getRegionName())).append(",");
        sb.append("\"abuse-region-id\":").append(jsonQuote(request.getLocation().getRegionId())).append(",");
        sb.append("\"slurl\":").append(jsonQuote(request.getLocation().getSlurl())).append(",");
        sb.append("\"position\":[").append(request.getLocation().getPosition().getFirst().floatValue()).append(",").append(request.getLocation().getPosition().getSecond().floatValue()).append(",").append(request.getLocation().getPosition().getThird().floatValue()).append("]");
        if (includeScreenshot) {
            String screenshotId = request.getScreenshotId();
            if (!(screenshotId == null || StringsKt.isBlank(screenshotId))) {
                sb.append(",\"screenshot-id\":").append(jsonQuote(request.getScreenshotId()));
            }
        }
        sb.append("}");
        String string = sb.toString();
        Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
        return string;
    }

    private final String jsonQuote(String s) {
        return Typography.quote + KtTextDefaults.replace$default(KtTextDefaults.replace$default(KtTextDefaults.replace$default(KtTextDefaults.replace$default(s, "\\", "\\\\", false, 4, (Object) null), "\"", "\\\"", false, 4, (Object) null), "\n", "\\n", false, 4, (Object) null), "\r", "\\r", false, 4, (Object) null) + Typography.quote;
    }
}
