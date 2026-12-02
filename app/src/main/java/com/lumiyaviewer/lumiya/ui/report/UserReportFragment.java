package com.lumiyaviewer.lumiya.ui.report;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.SpinnerAdapter;
import android.widget.Toast;
import androidx.fragment.app.Fragment;
import com.firestorm.abusereport.models.AbuseReportEndpointConfig;
import com.firestorm.abusereport.models.AbuseReportErrorState;
import com.firestorm.abusereport.models.AbuseReportRequest;
import com.firestorm.abusereport.models.AbuseReportResult;
import com.firestorm.abusereport.models.AbuserTarget;
import com.firestorm.abusereport.models.ReportCategory;
import com.firestorm.abusereport.models.ReportLocation;
import com.firestorm.abusereport.screenshot.DefaultScreenshotProvider;
import com.firestorm.abusereport.service.AbuseReportService;
import com.lumiyaviewer.lumiya.phoenix.R;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.Metadata;
import kotlin.ResultKt;
import kotlin.Triple;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.DebugMetadata;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Intrinsics;
import kotlinx.coroutines.BuildersKt;
import kotlin.coroutines.EmptyCoroutineContext;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.CoroutineStart;
import kotlinx.coroutines.CoroutineScopeKt;
import kotlinx.coroutines.Dispatchers;

/* JADX INFO: compiled from: UserReportFragment.kt */
/* JADX INFO: loaded from: classes18.dex */
@Metadata(d1 = {"\u0000j\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\u0010\u0007\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\u001d\u001a\u00020\u001eH\u0002J\u0006\u0010\u001f\u001a\u00020\u001eJ&\u0010 \u001a\u0004\u0018\u00010!2\u0006\u0010\"\u001a\u00020#2\b\u0010$\u001a\u0004\u0018\u00010%2\b\u0010&\u001a\u0004\u0018\u00010'H\u0016J\u0006\u0010(\u001a\u00020\u001eJ\u001a\u0010)\u001a\u00020\u001e2\u0006\u0010*\u001a\u00020!2\b\u0010&\u001a\u0004\u0018\u00010'H\u0016R\u001b\u0010\u0003\u001a\u00020\u00048BX\u0082\u0084\u0002¢\u0006\f\n\u0004\b\u0007\u0010\b\u001a\u0004\b\u0005\u0010\u0006R\u000e\u0010\t\u001a\u00020\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\fX\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u000eX\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\u0010X\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010\u0011\u001a\u00020\u0012X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0013\u001a\u00020\fX\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010\u0014\u001a\u00020\nX\u0082\u000e¢\u0006\u0002\n\u0000R \u0010\u0015\u001a\u0014\u0012\u0004\u0012\u00020\u0017\u0012\u0004\u0012\u00020\u0017\u0012\u0004\u0012\u00020\u00170\u0016X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0018\u001a\u00020\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0019\u001a\u00020\u001aX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u001b\u001a\u00020\u000eX\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010\u001c\u001a\u00020\fX\u0082.¢\u0006\u0002\n\u0000¨\u0006+"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/report/UserReportFragment;", "Landroidx/fragment/app/Fragment;", "()V", "abuseReportService", "Lcom/firestorm/abusereport/service/AbuseReportService;", "getAbuseReportService", "()Lcom/firestorm/abusereport/service/AbuseReportService;", "abuseReportService$delegate", "Lkotlin/Lazy;", "abuserId", "", "abuserNameEdit", "Landroid/widget/EditText;", "cancelButton", "Landroid/widget/Button;", "categorySpinner", "Landroid/widget/Spinner;", "copyrightWarningSeen", "", "detailsEdit", "objectId", "position", "Lkotlin/Triple;", "", "regionName", "screenshotProvider", "Lcom/firestorm/abusereport/screenshot/DefaultScreenshotProvider;", "sendButton", "summaryEdit", "loadCategories", "", "onCancelReport", "onCreateView", "Landroid/view/View;", "inflater", "Landroid/view/LayoutInflater;", "container", "Landroid/view/ViewGroup;", "savedInstanceState", "Landroid/os/Bundle;", "onSubmitReport", "onViewCreated", "view", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class UserReportFragment extends Fragment {

    /* JADX INFO: renamed from: abuseReportService$delegate, reason: from kotlin metadata */
    private final Lazy abuseReportService;
    private EditText abuserNameEdit;
    private Button cancelButton;
    private Spinner categorySpinner;
    private boolean copyrightWarningSeen;
    private EditText detailsEdit;
    private Triple<Float, Float, Float> position;
    private final DefaultScreenshotProvider screenshotProvider;
    private Button sendButton;
    private EditText summaryEdit;
    private String abuserId = "";
    private String objectId = "";
    private String regionName = "";

    public UserReportFragment() {
        Float fValueOf = Float.valueOf(0.0f);
        this.position = new Triple<>(fValueOf, fValueOf, fValueOf);
        this.screenshotProvider = new DefaultScreenshotProvider(null, null, 3, null);
        this.abuseReportService = LazyKt.lazy(new Function0<AbuseReportService>() { // from class: com.lumiyaviewer.lumiya.ui.report.UserReportFragment$abuseReportService$2
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // kotlin.jvm.functions.Function0
            public final AbuseReportService invoke() {
                String property = System.getProperty("lumiya.cap.AbuseCategories", "");
                Intrinsics.checkNotNullExpressionValue(property, "getProperty(...)");
                String property2 = System.getProperty("lumiya.cap.SendUserReportWithScreenshot", "");
                Intrinsics.checkNotNullExpressionValue(property2, "getProperty(...)");
                String property3 = System.getProperty("lumiya.cap.SendUserReport", "");
                Intrinsics.checkNotNullExpressionValue(property3, "getProperty(...)");
                String property4 = System.getProperty("lumiya.legacy.reportEndpoint", "");
                Intrinsics.checkNotNullExpressionValue(property4, "getProperty(...)");
                String property5 = System.getProperty("lumiya.agent.id", "00000000-0000-0000-0000-000000000000");
                Intrinsics.checkNotNullExpressionValue(property5, "getProperty(...)");
                String absolutePath = UserReportFragment.this.requireContext().getCacheDir().getAbsolutePath();
                Intrinsics.checkNotNullExpressionValue(absolutePath, "getAbsolutePath(...)");
                AbuseReportEndpointConfig endpointConfig = new AbuseReportEndpointConfig(property, property2, property3, property4, property5, null, absolutePath, 32, null);
                return new AbuseReportService(endpointConfig, UserReportFragment.this.screenshotProvider, null, null, 12, null);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final AbuseReportService getAbuseReportService() {
        return (AbuseReportService) this.abuseReportService.getValue();
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        Intrinsics.checkNotNullParameter(inflater, "inflater");
        return inflater.inflate(R.layout.voice_status, container, false);
    }

    @Override // androidx.fragment.app.Fragment
    public void onViewCreated(View view, Bundle savedInstanceState) {
        Intrinsics.checkNotNullParameter(view, "view");
        super.onViewCreated(view, savedInstanceState);
        loadCategories();
    }

    /* JADX INFO: renamed from: com.lumiyaviewer.lumiya.ui.report.UserReportFragment$loadCategories$1, reason: invalid class name */
    /* JADX INFO: compiled from: UserReportFragment.kt */
    @Metadata(d1 = {"\u0000\n\n\u0000\n\u0002\u0010\u0002\n\u0002\u0018\u0002\u0010\u0000\u001a\u00020\u0001*\u00020\u0002H\u008a@"}, d2 = {"<anonymous>", "", "Lkotlinx/coroutines/CoroutineScope;"}, k = 3, mv = {1, 9, 0}, xi = 48)
    @DebugMetadata(c = "com.lumiyaviewer.lumiya.ui.report.UserReportFragment$loadCategories$1", f = "UserReportFragment.kt", i = {}, l = {73, 74}, m = "invokeSuspend", n = {}, s = {})
    static final class AnonymousClass1 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super Unit>, Object> {
        int label;
        final /* synthetic */ UserReportFragment this$0;

        AnonymousClass1(UserReportFragment this$0, Continuation<?> continuation) {
            super(2, (Continuation) continuation);
            this.this$0 = this$0;
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
            return (Continuation<Unit>) (Continuation<?>) new AnonymousClass1(this.this$0, continuation);
        }

        @Override // kotlin.jvm.functions.Function2
        public final Object invoke(CoroutineScope coroutineScope, Continuation<? super Unit> continuation) {
            return ((AnonymousClass1) (Object) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        /* JADX WARN: Code duplicated, block: B:14:0x0056 A[RETURN] */
        /* JADX WARN: Code duplicated, block: B:15:0x0057  */
        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object $result) {
            AnonymousClass1 anonymousClass1;
            List categories;
            Object coroutine_suspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch (this.label) {
                case 0:
                    ResultKt.throwOnFailure($result);
                    this.label = 1;
                    Object objLoadCategories$default = AbuseReportService.loadCategories$default(this.this$0.getAbuseReportService(), null, this, 1, null);
                    if (objLoadCategories$default == coroutine_suspended) {
                        return coroutine_suspended;
                    }
                    $result = objLoadCategories$default;
                    anonymousClass1 = this;
                    categories = (List) $result;
                    anonymousClass1.label = 2;
                    if (BuildersKt.withContext(Dispatchers.getMain(), new C00251(this.this$0, categories, null), anonymousClass1) == coroutine_suspended) {
                        return coroutine_suspended;
                    }
                    return Unit.INSTANCE;
                case 1:
                    ResultKt.throwOnFailure($result);
                    anonymousClass1 = this;
                    categories = (List) $result;
                    anonymousClass1.label = 2;
                    if (BuildersKt.withContext(Dispatchers.getMain(), new C00251(this.this$0, categories, null), anonymousClass1) == coroutine_suspended) {
                        return coroutine_suspended;
                    }
                    return Unit.INSTANCE;
                case 2:
                    ResultKt.throwOnFailure($result);
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }

        /* JADX INFO: renamed from: com.lumiyaviewer.lumiya.ui.report.UserReportFragment$loadCategories$1$1, reason: invalid class name and collision with other inner class name */
        /* JADX INFO: compiled from: UserReportFragment.kt */
        @Metadata(d1 = {"\u0000\n\n\u0000\n\u0002\u0010\u0002\n\u0002\u0018\u0002\u0010\u0000\u001a\u00020\u0001*\u00020\u0002H\u008a@"}, d2 = {"<anonymous>", "", "Lkotlinx/coroutines/CoroutineScope;"}, k = 3, mv = {1, 9, 0}, xi = 48)
        @DebugMetadata(c = "com.lumiyaviewer.lumiya.ui.report.UserReportFragment$loadCategories$1$1", f = "UserReportFragment.kt", i = {}, l = {}, m = "invokeSuspend", n = {}, s = {})
        static final class C00251 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super Unit>, Object> {
            final /* synthetic */ List<ReportCategory> $categories;
            int label;
            final /* synthetic */ UserReportFragment this$0;

            /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
            C00251(UserReportFragment userReportFragment, List<ReportCategory> list, Continuation<?> continuation) {
                super(2, (Continuation) continuation);
                this.this$0 = userReportFragment;
                this.$categories = list;
            }

            @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
            public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
                return (Continuation<Unit>) (Continuation<?>) new C00251(this.this$0, this.$categories, continuation);
            }

            @Override // kotlin.jvm.functions.Function2
            public final Object invoke(CoroutineScope coroutineScope, Continuation<? super Unit> continuation) {
                return ((C00251) (Object) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
            }

            @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
            public final Object invokeSuspend(Object obj) {
                IntrinsicsKt.getCOROUTINE_SUSPENDED();
                switch (this.label) {
                    case 0:
                        ResultKt.throwOnFailure(obj);
                        if (this.this$0.isAdded() && this.this$0.categorySpinner != null) {
                            Iterable $this$map$iv = this.$categories;
                            Collection destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
                            for (Object item$iv$iv : $this$map$iv) {
                                ReportCategory it = (ReportCategory) item$iv$iv;
                                destination$iv$iv.add(it.getName());
                            }
                            List categoryNames = (List) destination$iv$iv;
                            ArrayAdapter adapter = new ArrayAdapter(this.this$0.requireContext(), android.R.layout.simple_spinner_item, categoryNames);
                            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                            Spinner spinner = this.this$0.categorySpinner;
                            if (spinner == null) {
                                Intrinsics.throwUninitializedPropertyAccessException("categorySpinner");
                                spinner = null;
                            }
                            spinner.setAdapter((SpinnerAdapter) adapter);
                        }
                        return Unit.INSTANCE;
                    default:
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
            }
        }
    }

    private final void loadCategories() {
        BuildersKt.launch(CoroutineScopeKt.CoroutineScope(Dispatchers.getIO()), EmptyCoroutineContext.INSTANCE, CoroutineStart.DEFAULT, new AnonymousClass1(this, null));
    }

    public final void onSubmitReport() {
        int selectedCategoryPosition;
        String string;
        String string2;
        String string3;
        if (this.categorySpinner != null) {
            Spinner spinner = this.categorySpinner;
            if (spinner == null) {
                Intrinsics.throwUninitializedPropertyAccessException("categorySpinner");
                spinner = null;
            }
            selectedCategoryPosition = spinner.getSelectedItemPosition();
        } else {
            selectedCategoryPosition = 1;
        }
        List<ReportCategory> categories = getAbuseReportService().getCategories();
        ReportCategory category = (ReportCategory) (selectedCategoryPosition >= 0 && selectedCategoryPosition < categories.size() ? categories.get(selectedCategoryPosition) : CollectionsKt.first((List) categories));
        if (this.summaryEdit != null) {
            EditText editText = this.summaryEdit;
            if (editText == null) {
                Intrinsics.throwUninitializedPropertyAccessException("summaryEdit");
                editText = null;
            }
            string = editText.getText().toString();
        } else {
            string = "Report";
        }
        String summaryText = string;
        if (this.detailsEdit != null) {
            EditText editText2 = this.detailsEdit;
            if (editText2 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("detailsEdit");
                editText2 = null;
            }
            string2 = editText2.getText().toString();
        } else {
            string2 = "Details";
        }
        String detailsText = string2;
        if (this.abuserNameEdit != null) {
            EditText editText3 = this.abuserNameEdit;
            if (editText3 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("abuserNameEdit");
                editText3 = null;
            }
            string3 = editText3.getText().toString();
        } else {
            string3 = "";
        }
        String abuserNameText = string3;
        AbuseReportRequest request = new AbuseReportRequest(category.getId(), category.getName(), new AbuserTarget(this.abuserId, abuserNameText, this.objectId, null, null, null, 56, null), new ReportLocation(this.regionName, null, this.position, null, 10, null), summaryText, detailsText, null, null, 0, null, null, this.copyrightWarningSeen, null, 6080, null);
        AbuseReportErrorState validationError = getAbuseReportService().validateRequest(request);
        if (validationError == null) {
            BuildersKt.launch(CoroutineScopeKt.CoroutineScope(Dispatchers.getIO()), EmptyCoroutineContext.INSTANCE, CoroutineStart.DEFAULT, new C01001(this, request, null));
            return;
        }
        if (validationError instanceof AbuseReportErrorState.CopyrightWarning) {
            this.copyrightWarningSeen = true;
            Toast.makeText(getContext(), ((AbuseReportErrorState.CopyrightWarning) validationError).getMessage(), 1).show();
        } else if (validationError instanceof AbuseReportErrorState.ValidationError) {
            Toast.makeText(getContext(), ((AbuseReportErrorState.ValidationError) validationError).getMessage(), 0).show();
        } else {
            Toast.makeText(getContext(), "Validation failed", 0).show();
        }
    }

    /* JADX INFO: renamed from: com.lumiyaviewer.lumiya.ui.report.UserReportFragment$onSubmitReport$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: UserReportFragment.kt */
    @Metadata(d1 = {"\u0000\n\n\u0000\n\u0002\u0010\u0002\n\u0002\u0018\u0002\u0010\u0000\u001a\u00020\u0001*\u00020\u0002H\u008a@"}, d2 = {"<anonymous>", "", "Lkotlinx/coroutines/CoroutineScope;"}, k = 3, mv = {1, 9, 0}, xi = 48)
    @DebugMetadata(c = "com.lumiyaviewer.lumiya.ui.report.UserReportFragment$onSubmitReport$1", f = "UserReportFragment.kt", i = {}, l = {129, 130}, m = "invokeSuspend", n = {}, s = {})
    static final class C01001 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super Unit>, Object> {
        final /* synthetic */ AbuseReportRequest $request;
        int label;
        final /* synthetic */ UserReportFragment this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        C01001(UserReportFragment this$0, AbuseReportRequest abuseReportRequest, Continuation<?> continuation) {
            super(2, (Continuation) continuation);
            this.this$0 = this$0;
            this.$request = abuseReportRequest;
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
            return (Continuation<Unit>) (Continuation<?>) new C01001(this.this$0, this.$request, continuation);
        }

        @Override // kotlin.jvm.functions.Function2
        public final Object invoke(CoroutineScope coroutineScope, Continuation<? super Unit> continuation) {
            return ((C01001) (Object) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        /* JADX WARN: Code duplicated, block: B:14:0x0058 A[RETURN] */
        /* JADX WARN: Code duplicated, block: B:15:0x0059  */
        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object $result) {
            C01001 c01001;
            AbuseReportResult result;
            Object coroutine_suspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch (this.label) {
                case 0:
                    ResultKt.throwOnFailure($result);
                    this.label = 1;
                    Object objSubmitReport = this.this$0.getAbuseReportService().submitReport(this.$request, this);
                    if (objSubmitReport == coroutine_suspended) {
                        return coroutine_suspended;
                    }
                    $result = objSubmitReport;
                    c01001 = this;
                    result = (AbuseReportResult) $result;
                    c01001.label = 2;
                    if (BuildersKt.withContext(Dispatchers.getMain(), new C00261(this.this$0, result, null), c01001) == coroutine_suspended) {
                        return coroutine_suspended;
                    }
                    return Unit.INSTANCE;
                case 1:
                    ResultKt.throwOnFailure($result);
                    c01001 = this;
                    result = (AbuseReportResult) $result;
                    c01001.label = 2;
                    if (BuildersKt.withContext(Dispatchers.getMain(), new C00261(this.this$0, result, null), c01001) == coroutine_suspended) {
                        return coroutine_suspended;
                    }
                    return Unit.INSTANCE;
                case 2:
                    ResultKt.throwOnFailure($result);
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }

        /* JADX INFO: renamed from: com.lumiyaviewer.lumiya.ui.report.UserReportFragment$onSubmitReport$1$1, reason: invalid class name and collision with other inner class name */
        /* JADX INFO: compiled from: UserReportFragment.kt */
        @Metadata(d1 = {"\u0000\n\n\u0000\n\u0002\u0010\u0002\n\u0002\u0018\u0002\u0010\u0000\u001a\u00020\u0001*\u00020\u0002H\u008a@"}, d2 = {"<anonymous>", "", "Lkotlinx/coroutines/CoroutineScope;"}, k = 3, mv = {1, 9, 0}, xi = 48)
        @DebugMetadata(c = "com.lumiyaviewer.lumiya.ui.report.UserReportFragment$onSubmitReport$1$1", f = "UserReportFragment.kt", i = {}, l = {}, m = "invokeSuspend", n = {}, s = {})
        static final class C00261 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super Unit>, Object> {
            final /* synthetic */ AbuseReportResult $result;
            int label;
            final /* synthetic */ UserReportFragment this$0;

            /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
            C00261(UserReportFragment userReportFragment, AbuseReportResult abuseReportResult, Continuation<?> continuation) {
                super(2, (Continuation) continuation);
                this.this$0 = userReportFragment;
                this.$result = abuseReportResult;
            }

            @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
            public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
                return (Continuation<Unit>) (Continuation<?>) new C00261(this.this$0, this.$result, continuation);
            }

            @Override // kotlin.jvm.functions.Function2
            public final Object invoke(CoroutineScope coroutineScope, Continuation<? super Unit> continuation) {
                return ((C00261) (Object) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
            }

            @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
            public final Object invokeSuspend(Object obj) {
                IntrinsicsKt.getCOROUTINE_SUSPENDED();
                switch (this.label) {
                    case 0:
                        ResultKt.throwOnFailure(obj);
                        if (this.this$0.isAdded()) {
                            AbuseReportResult abuseReportResult = this.$result;
                            if (abuseReportResult instanceof AbuseReportResult.Success) {
                                Toast.makeText(this.this$0.getContext(), ((AbuseReportResult.Success) this.$result).getMessage(), 0).show();
                            } else if (abuseReportResult instanceof AbuseReportResult.Failure) {
                                Toast.makeText(this.this$0.getContext(), "Report failed: " + ((AbuseReportResult.Failure) this.$result).getErrorState(), 1).show();
                            }
                        }
                        return Unit.INSTANCE;
                    default:
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
            }
        }
    }

    public final void onCancelReport() {
        this.copyrightWarningSeen = false;
        this.screenshotProvider.cleanupTemporaryFiles();
    }
}
