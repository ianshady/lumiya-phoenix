package com.firestorm.abusereport.service;

import kotlin.text.KtTextDefaults;

import com.firestorm.abusereport.models.AbuseReportEndpointConfig;
import com.firestorm.abusereport.models.AbuseReportErrorState;
import com.firestorm.abusereport.models.AbuseReportRequest;
import com.firestorm.abusereport.models.AbuseReportResult;
import com.firestorm.abusereport.models.ReportCategory;
import com.firestorm.abusereport.net.AbuseCategoriesClient;
import com.firestorm.abusereport.net.AbuseReportNetworkClient;
import com.firestorm.abusereport.screenshot.ScreenshotProvider;
import java.io.File;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.DebugMetadata;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
import kotlinx.coroutines.BuildersKt;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.Dispatchers;

/* JADX INFO: compiled from: AbuseReportService.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u0000L\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\u0018\u00002\u00020\u0001B-\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\n\b\u0002\u0010\u0004\u001a\u0004\u0018\u00010\u0005\u0012\b\b\u0002\u0010\u0006\u001a\u00020\u0007\u0012\b\b\u0002\u0010\b\u001a\u00020\t¢\u0006\u0002\u0010\nJ\f\u0010\u000e\u001a\b\u0012\u0004\u0012\u00020\r0\fJ\u001e\u0010\u000f\u001a\b\u0012\u0004\u0012\u00020\r0\f2\b\b\u0002\u0010\u0010\u001a\u00020\u0011H\u0086@¢\u0006\u0002\u0010\u0012J\u0016\u0010\u0013\u001a\u00020\u00142\u0006\u0010\u0015\u001a\u00020\u0016H\u0086@¢\u0006\u0002\u0010\u0017J\u0010\u0010\u0018\u001a\u0004\u0018\u00010\u00192\u0006\u0010\u0015\u001a\u00020\u0016R\u0014\u0010\u000b\u001a\b\u0012\u0004\u0012\u00020\r0\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\tX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0004\u001a\u0004\u0018\u00010\u0005X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u001a"}, d2 = {"Lcom/firestorm/abusereport/service/AbuseReportService;", "", "endpointConfig", "Lcom/firestorm/abusereport/models/AbuseReportEndpointConfig;", "screenshotProvider", "Lcom/firestorm/abusereport/screenshot/ScreenshotProvider;", "categoriesClient", "Lcom/firestorm/abusereport/net/AbuseCategoriesClient;", "networkClient", "Lcom/firestorm/abusereport/net/AbuseReportNetworkClient;", "(Lcom/firestorm/abusereport/models/AbuseReportEndpointConfig;Lcom/firestorm/abusereport/screenshot/ScreenshotProvider;Lcom/firestorm/abusereport/net/AbuseCategoriesClient;Lcom/firestorm/abusereport/net/AbuseReportNetworkClient;)V", "cachedCategories", "", "Lcom/firestorm/abusereport/models/ReportCategory;", "getCategories", "loadCategories", "language", "", "(Ljava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "submitReport", "Lcom/firestorm/abusereport/models/AbuseReportResult;", "request", "Lcom/firestorm/abusereport/models/AbuseReportRequest;", "(Lcom/firestorm/abusereport/models/AbuseReportRequest;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "validateRequest", "Lcom/firestorm/abusereport/models/AbuseReportErrorState;", "abuse-report"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class AbuseReportService {
    private List<ReportCategory> cachedCategories;
    private final AbuseCategoriesClient categoriesClient;
    private final AbuseReportEndpointConfig endpointConfig;
    private final AbuseReportNetworkClient networkClient;
    private final ScreenshotProvider screenshotProvider;

    public AbuseReportService(AbuseReportEndpointConfig endpointConfig, ScreenshotProvider screenshotProvider, AbuseCategoriesClient categoriesClient, AbuseReportNetworkClient networkClient) {
        Intrinsics.checkNotNullParameter(endpointConfig, "endpointConfig");
        Intrinsics.checkNotNullParameter(categoriesClient, "categoriesClient");
        Intrinsics.checkNotNullParameter(networkClient, "networkClient");
        this.endpointConfig = endpointConfig;
        this.screenshotProvider = screenshotProvider;
        this.categoriesClient = categoriesClient;
        this.networkClient = networkClient;
        this.cachedCategories = CollectionsKt.emptyList();
    }

    public /* synthetic */ AbuseReportService(AbuseReportEndpointConfig abuseReportEndpointConfig, ScreenshotProvider screenshotProvider, AbuseCategoriesClient abuseCategoriesClient, AbuseReportNetworkClient abuseReportNetworkClient, int i, DefaultConstructorMarker defaultConstructorMarker) {
        this(abuseReportEndpointConfig, (i & 2) != 0 ? null : screenshotProvider, (i & 4) != 0 ? new AbuseCategoriesClient() : abuseCategoriesClient, (i & 8) != 0 ? new AbuseReportNetworkClient(null, 1, null) : abuseReportNetworkClient);
    }

    /* JADX INFO: renamed from: com.firestorm.abusereport.service.AbuseReportService$loadCategories$2, reason: invalid class name */
    /* JADX INFO: compiled from: AbuseReportService.kt */
    @Metadata(d1 = {"\u0000\u000e\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\u0018\u0002\u0010\u0000\u001a\b\u0012\u0004\u0012\u00020\u00020\u0001*\u00020\u0003H\u008a@"}, d2 = {"<anonymous>", "", "Lcom/firestorm/abusereport/models/ReportCategory;", "Lkotlinx/coroutines/CoroutineScope;"}, k = 3, mv = {1, 9, 0}, xi = 48)
    @DebugMetadata(c = "com.firestorm.abusereport.service.AbuseReportService$loadCategories$2", f = "AbuseReportService.kt", i = {}, l = {28}, m = "invokeSuspend", n = {}, s = {})
    static final class AnonymousClass2 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super List<? extends ReportCategory>>, Object> {
        final /* synthetic */ String $language;
        int label;
        final /* synthetic */ AbuseReportService this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        AnonymousClass2(AbuseReportService this$0, String str, Continuation<?> continuation) {
            super(2, (Continuation) continuation);
            this.this$0 = this$0;
            this.$language = str;
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
            return (Continuation<Unit>) (Continuation<?>) new AnonymousClass2(this.this$0, this.$language, continuation);
        }

        @Override // kotlin.jvm.functions.Function2
        public /* bridge */ /* synthetic */ Object invoke(CoroutineScope coroutineScope, Continuation<? super List<? extends ReportCategory>> continuation) {
            return invoke2(coroutineScope, (Continuation<? super List<ReportCategory>>) continuation);
        }

        /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
        public final Object invoke2(CoroutineScope coroutineScope, Continuation<? super List<ReportCategory>> continuation) {
            return ((AnonymousClass2) (Object) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object $result) {
            AnonymousClass2 anonymousClass2;
            Object coroutine_suspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch (this.label) {
                case 0:
                    ResultKt.throwOnFailure($result);
                    anonymousClass2 = this;
                    if (!this.this$0.cachedCategories.isEmpty()) {
                        return this.this$0.cachedCategories;
                    }
                    anonymousClass2.label = 1;
                    Object objFetchCategories = this.this$0.categoriesClient.fetchCategories(this.this$0.endpointConfig.getAbuseCategoriesUrl(), anonymousClass2.$language, anonymousClass2);
                    if (objFetchCategories == coroutine_suspended) {
                        return coroutine_suspended;
                    }
                    $result = objFetchCategories;
                    break;
                case 1:
                    ResultKt.throwOnFailure($result);
                    anonymousClass2 = this;
                    break;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            List cats = (List) $result;
            this.this$0.cachedCategories = cats;
            return cats;
        }
    }

    public static /* synthetic */ Object loadCategories$default(AbuseReportService abuseReportService, String str, Continuation continuation, int i, Object obj) {
        if ((i & 1) != 0) {
            str = "en";
        }
        return abuseReportService.loadCategories(str, continuation);
    }

    public final Object loadCategories(String language, Continuation<? super List<ReportCategory>> continuation) {
        return BuildersKt.withContext(Dispatchers.getIO(), new AnonymousClass2(this, language, null), (Continuation) continuation);
    }

    public final List<ReportCategory> getCategories() {
        return !this.cachedCategories.isEmpty() ? this.cachedCategories : this.categoriesClient.getDefaultCategories();
    }

    public final AbuseReportErrorState validateRequest(AbuseReportRequest request) {
        Intrinsics.checkNotNullParameter(request, "request");
        if (request.getCategoryId() == 0) {
            return new AbuseReportErrorState.ValidationError("categoryId", "Please select an abuse category");
        }
        if (StringsKt.isBlank(request.getSummary())) {
            return new AbuseReportErrorState.ValidationError("summary", "Summary field cannot be blank");
        }
        if (StringsKt.isBlank(request.getDetails()) || Intrinsics.areEqual(StringsKt.trim((CharSequence) request.getDetails()).toString(), StringsKt.trim((CharSequence) request.getDefaultDetailsText()).toString())) {
            return new AbuseReportErrorState.ValidationError("details", "Please provide details describing the issue");
        }
        String detailsLc = request.getDetails().toLowerCase(Locale.ROOT);
        Intrinsics.checkNotNullExpressionValue(detailsLc, "toLowerCase(...)");
        String summaryLc = request.getSummary().toLowerCase(Locale.ROOT);
        Intrinsics.checkNotNullExpressionValue(summaryLc, "toLowerCase(...)");
        boolean z = true;
        boolean isCopyrightCategory = request.getCategoryId() == 66 || request.getCategoryId() == 37;
        if (!KtTextDefaults.contains$default((CharSequence) detailsLc, (CharSequence) "copyright", false, 2, (Object) null) && !KtTextDefaults.contains$default((CharSequence) summaryLc, (CharSequence) "copyright", false, 2, (Object) null)) {
            z = false;
        }
        boolean mentionsCopyright = z;
        if ((isCopyrightCategory || mentionsCopyright) && !request.getCopyrightAcknowledged()) {
            return new AbuseReportErrorState.CopyrightWarning("Copyright / Intellectual Property reports require official filing instructions.", request.getCategoryId());
        }
        return null;
    }

    /* JADX INFO: renamed from: com.firestorm.abusereport.service.AbuseReportService$submitReport$2, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: AbuseReportService.kt */
    @Metadata(d1 = {"\u0000\n\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\u0010\u0000\u001a\u00020\u0001*\u00020\u0002H\u008a@"}, d2 = {"<anonymous>", "Lcom/firestorm/abusereport/models/AbuseReportResult;", "Lkotlinx/coroutines/CoroutineScope;"}, k = 3, mv = {1, 9, 0}, xi = 48)
    @DebugMetadata(c = "com.firestorm.abusereport.service.AbuseReportService$submitReport$2", f = "AbuseReportService.kt", i = {0}, l = {96}, m = "invokeSuspend", n = {"tempFile"}, s = {"L$0"})
    static final class C00592 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super AbuseReportResult>, Object> {
        final /* synthetic */ AbuseReportRequest $request;
        Object L$0;
        int label;
        final /* synthetic */ AbuseReportService this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        C00592(AbuseReportService this$0, AbuseReportRequest abuseReportRequest, Continuation<?> continuation) {
            super(2, (Continuation) continuation);
            this.this$0 = this$0;
            this.$request = abuseReportRequest;
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
            return (Continuation<Unit>) (Continuation<?>) new C00592(this.this$0, this.$request, continuation);
        }

        @Override // kotlin.jvm.functions.Function2
        public final Object invoke(CoroutineScope coroutineScope, Continuation<? super AbuseReportResult> continuation) {
            return ((C00592) (Object) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        /* JADX WARN: Code duplicated, block: B:25:0x0062 A[Catch: all -> 0x0023, TryCatch #0 {all -> 0x0023, blocks: (B:7:0x001c, B:16:0x0042, B:18:0x004b, B:20:0x0054, B:25:0x0062, B:27:0x006e, B:31:0x0074, B:33:0x009a, B:34:0x00a7, B:35:0x00c7), top: B:59:0x0008 }] */
        /* JADX WARN: Code duplicated, block: B:27:0x006e A[Catch: all -> 0x0023, TryCatch #0 {all -> 0x0023, blocks: (B:7:0x001c, B:16:0x0042, B:18:0x004b, B:20:0x0054, B:25:0x0062, B:27:0x006e, B:31:0x0074, B:33:0x009a, B:34:0x00a7, B:35:0x00c7), top: B:59:0x0008 }] */
        /* JADX WARN: Code duplicated, block: B:29:0x0071  */
        /* JADX WARN: Code duplicated, block: B:31:0x0074 A[Catch: all -> 0x0023, TryCatch #0 {all -> 0x0023, blocks: (B:7:0x001c, B:16:0x0042, B:18:0x004b, B:20:0x0054, B:25:0x0062, B:27:0x006e, B:31:0x0074, B:33:0x009a, B:34:0x00a7, B:35:0x00c7), top: B:59:0x0008 }] */
        /* JADX WARN: Code duplicated, block: B:33:0x009a A[Catch: all -> 0x0023, TryCatch #0 {all -> 0x0023, blocks: (B:7:0x001c, B:16:0x0042, B:18:0x004b, B:20:0x0054, B:25:0x0062, B:27:0x006e, B:31:0x0074, B:33:0x009a, B:34:0x00a7, B:35:0x00c7), top: B:59:0x0008 }] */
        /* JADX WARN: Not initialized variable reg: 4, insn: 0x0108: IF  (r4 I:??[int, boolean, OBJECT, ARRAY, byte, short, char] A[D('tempFile' java.io.File)]) == (0 ??[int, boolean, OBJECT, ARRAY, byte, short, char])  -> B:64:? (LINE:100), block:B:52:0x0108 */
        /* JADX WARN: Type inference failed for: r2v0, types: [com.firestorm.abusereport.service.AbuseReportService$submitReport$2, int] */
        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            C00592 c00592;
            File tempFile2 = null;
            Object $result;
            byte[] capturedBytes;
            String screenshotId;
            Object coroutine_suspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            int r2 = this.label;
            try {
                switch (r2) {
                    case 0:
                        ResultKt.throwOnFailure(obj);
                        c00592 = this;
                        AbuseReportErrorState validationError = this.this$0.validateRequest(c00592.$request);
                        if (validationError != null) {
                            return new AbuseReportResult.Failure(validationError);
                        }
                        File tempFile3 = null;
                        AbuseReportRequest processedRequest = c00592.$request;
                        if (this.this$0.screenshotProvider != null) {
                            if (c00592.$request.getScreenshotBytes() == null) {
                                capturedBytes = this.this$0.screenshotProvider.captureScreenshot();
                                if (capturedBytes != null) {
                                    if (!(capturedBytes.length == 0)) {
                                        File workingDir = new File(this.this$0.endpointConfig.getUserDataDir());
                                        tempFile3 = ScreenshotProvider.DefaultImpls.saveTemporaryScreenshot$default(this.this$0.screenshotProvider, capturedBytes, workingDir, null, 4, null);
                                        screenshotId = c00592.$request.getScreenshotId();
                                        if (screenshotId == null) {
                                            screenshotId = UUID.randomUUID().toString();
                                            Intrinsics.checkNotNullExpressionValue(screenshotId, "toString(...)");
                                        }
                                        String generatedSshotId = screenshotId;
                                        AbuseReportRequest abuseReportRequest = c00592.$request;
                                        processedRequest = abuseReportRequest.copy((6655 & 1) != 0 ? abuseReportRequest.getCategoryId() : 0, (6655 & 2) != 0 ? abuseReportRequest.getCategoryName() : null, (6655 & 4) != 0 ? abuseReportRequest.getAbuserTarget() : null, (6655 & 8) != 0 ? abuseReportRequest.getLocation() : null, (6655 & 16) != 0 ? abuseReportRequest.getSummary() : null, (6655 & 32) != 0 ? abuseReportRequest.getDetails() : null, (6655 & 64) != 0 ? abuseReportRequest.getVersionString() : null, (6655 & 128) != 0 ? abuseReportRequest.getReportType() : null, (6655 & 256) != 0 ? abuseReportRequest.getCheckFlags() : 0, (6655 & 512) != 0 ? abuseReportRequest.getScreenshotId() : generatedSshotId, (6655 & 1024) != 0 ? abuseReportRequest.getScreenshotBytes() : capturedBytes, (6655 & 2048) != 0 ? abuseReportRequest.getCopyrightAcknowledged() : false, (6655 & 4096) != 0 ? abuseReportRequest.getDefaultDetailsText() : null);
                                    }
                                }
                            } else {
                                if (c00592.$request.getScreenshotBytes().length == 0) {
                                    capturedBytes = this.this$0.screenshotProvider.captureScreenshot();
                                    if (capturedBytes != null) {
                                        if (!(capturedBytes.length == 0)) {
                                            File workingDir2 = new File(this.this$0.endpointConfig.getUserDataDir());
                                            tempFile3 = ScreenshotProvider.DefaultImpls.saveTemporaryScreenshot$default(this.this$0.screenshotProvider, capturedBytes, workingDir2, null, 4, null);
                                            screenshotId = c00592.$request.getScreenshotId();
                                            if (screenshotId == null) {
                                                screenshotId = UUID.randomUUID().toString();
                                                Intrinsics.checkNotNullExpressionValue(screenshotId, "toString(...)");
                                            }
                                            String generatedSshotId2 = screenshotId;
                                            AbuseReportRequest abuseReportRequest2 = c00592.$request;
                                            processedRequest = abuseReportRequest2.copy((6655 & 1) != 0 ? abuseReportRequest2.getCategoryId() : 0, (6655 & 2) != 0 ? abuseReportRequest2.getCategoryName() : null, (6655 & 4) != 0 ? abuseReportRequest2.getAbuserTarget() : null, (6655 & 8) != 0 ? abuseReportRequest2.getLocation() : null, (6655 & 16) != 0 ? abuseReportRequest2.getSummary() : null, (6655 & 32) != 0 ? abuseReportRequest2.getDetails() : null, (6655 & 64) != 0 ? abuseReportRequest2.getVersionString() : null, (6655 & 128) != 0 ? abuseReportRequest2.getReportType() : null, (6655 & 256) != 0 ? abuseReportRequest2.getCheckFlags() : 0, (6655 & 512) != 0 ? abuseReportRequest2.getScreenshotId() : generatedSshotId2, (6655 & 1024) != 0 ? abuseReportRequest2.getScreenshotBytes() : capturedBytes, (6655 & 2048) != 0 ? abuseReportRequest2.getCopyrightAcknowledged() : false, (6655 & 4096) != 0 ? abuseReportRequest2.getDefaultDetailsText() : null);
                                        }
                                    }
                                }
                            }
                        }
                        c00592.L$0 = tempFile3;
                        c00592.label = 1;
                        Object objSendReport = this.this$0.networkClient.sendReport(processedRequest, this.this$0.endpointConfig, c00592);
                        if (objSendReport == coroutine_suspended) {
                            return coroutine_suspended;
                        }
                        tempFile2 = tempFile3;
                        $result = objSendReport;
                        break;
                    case 1:
                        c00592 = this;
                        $result = obj;
                        File tempFile4 = (File) c00592.L$0;
                        ResultKt.throwOnFailure($result);
                        tempFile2 = tempFile4;
                        break;
                    default:
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                ScreenshotProvider screenshotProvider = this.this$0.screenshotProvider;
                if (screenshotProvider != null) {
                    screenshotProvider.cleanupTemporaryFiles();
                }
                if (tempFile2 != null && tempFile2.exists()) {
                    try {
                        tempFile2.delete();
                    } catch (Exception e) {
                    }
                }
                return $result;
            } catch (Throwable th) {
                ScreenshotProvider screenshotProvider2 = this.this$0.screenshotProvider;
                if (screenshotProvider2 != null) {
                    screenshotProvider2.cleanupTemporaryFiles();
                }
                if (tempFile2 == null || !tempFile2.exists()) {
                    throw th;
                }
                try {
                    tempFile2.delete();
                    throw th;
                } catch (Exception e2) {
                    throw th;
                }
            }
        }
    }

    public final Object submitReport(AbuseReportRequest request, Continuation<? super AbuseReportResult> continuation) {
        return BuildersKt.withContext(Dispatchers.getIO(), new C00592(this, request, null), (Continuation) continuation);
    }
}
