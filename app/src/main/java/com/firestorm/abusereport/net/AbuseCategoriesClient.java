package com.firestorm.abusereport.net;

import kotlin.text.KtTextDefaults;

import com.firestorm.abusereport.models.ReportCategory;
import com.google.common.logging.nano.Vr;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLConnection;
import java.util.ArrayList;
import java.util.List;
import kotlin.Metadata;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.DebugMetadata;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.io.TextStreamsKt;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Intrinsics;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.Charsets;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlinx.coroutines.BuildersKt;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.Dispatchers;

/* JADX INFO: compiled from: AbuseCategoriesClient.kt */
/* JADX INFO: loaded from: classes3.dex */
@Metadata(d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u000e\n\u0002\b\u0006\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002J&\u0010\b\u001a\b\u0012\u0004\u0012\u00020\u00050\u00042\u0006\u0010\t\u001a\u00020\n2\b\b\u0002\u0010\u000b\u001a\u00020\nH\u0086@¢\u0006\u0002\u0010\fJ\u001b\u0010\r\u001a\b\u0012\u0004\u0012\u00020\u00050\u00042\u0006\u0010\u000e\u001a\u00020\nH\u0000¢\u0006\u0002\b\u000fR\u0017\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u0004¢\u0006\b\n\u0000\u001a\u0004\b\u0006\u0010\u0007¨\u0006\u0010"}, d2 = {"Lcom/firestorm/abusereport/net/AbuseCategoriesClient;", "", "()V", "defaultCategories", "", "Lcom/firestorm/abusereport/models/ReportCategory;", "getDefaultCategories", "()Ljava/util/List;", "fetchCategories", "capUrl", "", "language", "(Ljava/lang/String;Ljava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "parseCategoriesJson", "json", "parseCategoriesJson$abuse_report", "abuse-report"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class AbuseCategoriesClient {
    private final List<ReportCategory> defaultCategories = CollectionsKt.listOf(new ReportCategory[]{new ReportCategory(0, "Select Category", null, 4, null), new ReportCategory(1, "Age Play / Underage", null, 4, null), new ReportCategory(2, "Assault", null, 4, null), new ReportCategory(3, "Broadcasting / Live Stream", null, 4, null), new ReportCategory(4, "Disclosure of Personal Info", null, 4, null), new ReportCategory(5, "Disturbing the Peace", null, 4, null), new ReportCategory(6, "Harassment", null, 4, null), new ReportCategory(7, "Indecency", null, 4, null), new ReportCategory(8, "Land Misuse", null, 4, null), new ReportCategory(37, "Permissions Exploit", null, 4, null), new ReportCategory(66, "IP / Content Removal", null, 4, null)});

    public final List<ReportCategory> getDefaultCategories() {
        return this.defaultCategories;
    }

    /* JADX INFO: renamed from: com.firestorm.abusereport.net.AbuseCategoriesClient$fetchCategories$2, reason: invalid class name */
    /* JADX INFO: compiled from: AbuseCategoriesClient.kt */
    @Metadata(d1 = {"\u0000\u000e\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\u0018\u0002\u0010\u0000\u001a\b\u0012\u0004\u0012\u00020\u00020\u0001*\u00020\u0003H\u008a@"}, d2 = {"<anonymous>", "", "Lcom/firestorm/abusereport/models/ReportCategory;", "Lkotlinx/coroutines/CoroutineScope;"}, k = 3, mv = {1, 9, 0}, xi = 48)
    @DebugMetadata(c = "com.firestorm.abusereport.net.AbuseCategoriesClient$fetchCategories$2", f = "AbuseCategoriesClient.kt", i = {}, l = {}, m = "invokeSuspend", n = {}, s = {})
    static final class AnonymousClass2 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super List<? extends ReportCategory>>, Object> {
        final /* synthetic */ String $capUrl;
        final /* synthetic */ String $language;
        int label;
        final /* synthetic */ AbuseCategoriesClient this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        AnonymousClass2(String str, AbuseCategoriesClient abuseCategoriesClient, String str2, Continuation<?> continuation) {
            super(2, (Continuation) continuation);
            this.$capUrl = str;
            this.this$0 = abuseCategoriesClient;
            this.$language = str2;
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
            return (Continuation<Unit>) (Continuation<?>) new AnonymousClass2(this.$capUrl, this.this$0, this.$language, continuation);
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
        public final Object invokeSuspend(Object obj) {
            IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch (this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    if (StringsKt.isBlank(this.$capUrl)) {
                        return this.this$0.getDefaultCategories();
                    }
                    String fullUrl = (Intrinsics.areEqual(this.$language, "default") || StringsKt.isBlank(this.$language)) ? this.$capUrl : this.$capUrl + "?lc=" + this.$language;
                    try {
                        URLConnection uRLConnectionOpenConnection = new URL(fullUrl).openConnection();
                        Intrinsics.checkNotNull(uRLConnectionOpenConnection, "null cannot be cast to non-null type java.net.HttpURLConnection");
                        HttpURLConnection conn = (HttpURLConnection) uRLConnectionOpenConnection;
                        conn.setRequestMethod("GET");
                        conn.setConnectTimeout(Vr.VREvent.EventType.LULLABY_MUTE);
                        conn.setReadTimeout(Vr.VREvent.EventType.EARTHVR_APP_STARTED);
                        if (conn.getResponseCode() == 200) {
                            InputStream inputStream = conn.getInputStream();
                            Intrinsics.checkNotNullExpressionValue(inputStream, "getInputStream(...)");
                            Reader inputStreamReader = new InputStreamReader(inputStream, Charsets.UTF_8);
                            String body = TextStreamsKt.readText(inputStreamReader instanceof BufferedReader ? (BufferedReader) inputStreamReader : new BufferedReader(inputStreamReader, 8192));
                            List<ReportCategory> categoriesJson$abuse_report = this.this$0.parseCategoriesJson$abuse_report(body);
                            if (!categoriesJson$abuse_report.isEmpty()) {
                                return categoriesJson$abuse_report;
                            }
                        }
                    } catch (Exception e) {
                    }
                    return this.this$0.getDefaultCategories();
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }
    }

    public static /* synthetic */ Object fetchCategories$default(AbuseCategoriesClient abuseCategoriesClient, String str, String str2, Continuation continuation, int i, Object obj) {
        if ((i & 2) != 0) {
            str2 = "en";
        }
        return abuseCategoriesClient.fetchCategories(str, str2, continuation);
    }

    public final Object fetchCategories(String capUrl, String language, Continuation<? super List<ReportCategory>> continuation) {
        return BuildersKt.withContext(Dispatchers.getIO(), (Function2) new AnonymousClass2(capUrl, this, language, null), (Continuation) continuation);
    }

    public final List<ReportCategory> parseCategoriesJson$abuse_report(String json) {
        Intrinsics.checkNotNullParameter(json, "json");
        List categories = new ArrayList();
        try {
            if (!KtTextDefaults.contains$default((CharSequence) json, (CharSequence) "categories", false, 2, (Object) null)) {
                return CollectionsKt.emptyList();
            }
            Regex objectRegex = new Regex("\\{[^}]*?\"category\"\\s*:\\s*(\\d+)[^}]*?\"name\"\\s*:\\s*\"([^\"]+)\"[^}]*?\\}");
            Iterable<MatchResult> matches = SequencesKt.asIterable(objectRegex.findAll(json, 0));
            for (MatchResult m : matches) {
                Integer intOrNull = StringsKt.toIntOrNull(m.getGroupValues().get(1));
                if (intOrNull != null) {
                    int catId = intOrNull.intValue();
                    String name = m.getGroupValues().get(2);
                    categories.add(new ReportCategory(catId, name, null, 4, null));
                }
            }
            return categories;
        } catch (Exception e) {
        }
        return categories;
    }
}
