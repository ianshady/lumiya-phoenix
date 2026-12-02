package com.firestorm.abusereport.models;

import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: Models.kt */
/* JADX INFO: loaded from: classes5.dex */
@Metadata(d1 = {"\u0000\u0016\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\b6\u0018\u00002\u00020\u0001:\u0002\u0003\u0004B\u0007\b\u0004¢\u0006\u0002\u0010\u0002\u0082\u0001\u0002\u0005\u0006¨\u0006\u0007"}, d2 = {"Lcom/firestorm/abusereport/models/AbuseReportResult;", "", "()V", "Failure", "Success", "Lcom/firestorm/abusereport/models/AbuseReportResult$Failure;", "Lcom/firestorm/abusereport/models/AbuseReportResult$Success;", "abuse-report"}, k = 1, mv = {1, 9, 0}, xi = 48)
public abstract class AbuseReportResult {
    public /* synthetic */ AbuseReportResult(DefaultConstructorMarker defaultConstructorMarker) {
        this();
    }

    /* JADX INFO: compiled from: Models.kt */
    @Metadata(d1 = {"\u0000,\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\b\f\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\b\u0086\b\u0018\u00002\u00020\u0001B!\u0012\b\b\u0002\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\b\b\u0002\u0010\u0006\u001a\u00020\u0003¢\u0006\u0002\u0010\u0007J\t\u0010\r\u001a\u00020\u0003HÆ\u0003J\t\u0010\u000e\u001a\u00020\u0005HÆ\u0003J\t\u0010\u000f\u001a\u00020\u0003HÆ\u0003J'\u0010\u0010\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00052\b\b\u0002\u0010\u0006\u001a\u00020\u0003HÆ\u0001J\u0013\u0010\u0011\u001a\u00020\u00122\b\u0010\u0013\u001a\u0004\u0018\u00010\u0014HÖ\u0003J\t\u0010\u0015\u001a\u00020\u0016HÖ\u0001J\t\u0010\u0017\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\b\u0010\tR\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\n\u0010\u000bR\u0011\u0010\u0006\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\f\u0010\t¨\u0006\u0018"}, d2 = {"Lcom/firestorm/abusereport/models/AbuseReportResult$Success;", "Lcom/firestorm/abusereport/models/AbuseReportResult;", "message", "", "method", "Lcom/firestorm/abusereport/models/DeliveryMethod;", "reportId", "(Ljava/lang/String;Lcom/firestorm/abusereport/models/DeliveryMethod;Ljava/lang/String;)V", "getMessage", "()Ljava/lang/String;", "getMethod", "()Lcom/firestorm/abusereport/models/DeliveryMethod;", "getReportId", "component1", "component2", "component3", "copy", "equals", "", "other", "", "hashCode", "", "toString", "abuse-report"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final /* data */ class Success extends AbuseReportResult {
        private final String message;
        private final DeliveryMethod method;
        private final String reportId;

        public static /* synthetic */ Success copy$default(Success success, String str, DeliveryMethod deliveryMethod, String str2, int i, Object obj) {
            if ((i & 1) != 0) {
                str = success.message;
            }
            if ((i & 2) != 0) {
                deliveryMethod = success.method;
            }
            if ((i & 4) != 0) {
                str2 = success.reportId;
            }
            return success.copy(str, deliveryMethod, str2);
        }

        /* JADX INFO: renamed from: component1, reason: from getter */
        public final String component1() {
            return this.message;
        }

        /* JADX INFO: renamed from: component2, reason: from getter */
        public final DeliveryMethod component2() {
            return this.method;
        }

        /* JADX INFO: renamed from: component3, reason: from getter */
        public final String component3() {
            return this.reportId;
        }

        public final Success copy(String message, DeliveryMethod method, String reportId) {
            Intrinsics.checkNotNullParameter(message, "message");
            Intrinsics.checkNotNullParameter(method, "method");
            Intrinsics.checkNotNullParameter(reportId, "reportId");
            return new Success(message, method, reportId);
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof Success)) {
                return false;
            }
            Success success = (Success) other;
            return Intrinsics.areEqual(this.message, success.message) && this.method == success.method && Intrinsics.areEqual(this.reportId, success.reportId);
        }

        public int hashCode() {
            return (((this.message.hashCode() * 31) + this.method.hashCode()) * 31) + this.reportId.hashCode();
        }

        public String toString() {
            return "Success(message=" + this.message + ", method=" + this.method + ", reportId=" + this.reportId + ')';
        }

        /* JADX WARN: Illegal instructions before constructor call */
        public /* synthetic */ Success(String str, DeliveryMethod deliveryMethod, String str2, int i, DefaultConstructorMarker defaultConstructorMarker) {
            this((i & 1) != 0 ? "Abuse report submitted successfully" : str, deliveryMethod, (i & 4) != 0 ? UUID.randomUUID().toString() : str2);
        }

        public final String getMessage() {
            return this.message;
        }

        public final DeliveryMethod getMethod() {
            return this.method;
        }

        public final String getReportId() {
            return this.reportId;
        }

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public Success(String message, DeliveryMethod method, String reportId) {
            super(null);
            Intrinsics.checkNotNullParameter(message, "message");
            Intrinsics.checkNotNullParameter(method, "method");
            Intrinsics.checkNotNullParameter(reportId, "reportId");
            this.message = message;
            this.method = method;
            this.reportId = reportId;
        }
    }

    private AbuseReportResult() {
    }

    /* JADX INFO: compiled from: Models.kt */
    @Metadata(d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0000\b\u0086\b\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\t\u0010\u0007\u001a\u00020\u0003HÆ\u0003J\u0013\u0010\b\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u0003HÆ\u0001J\u0013\u0010\t\u001a\u00020\n2\b\u0010\u000b\u001a\u0004\u0018\u00010\fHÖ\u0003J\t\u0010\r\u001a\u00020\u000eHÖ\u0001J\t\u0010\u000f\u001a\u00020\u0010HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0005\u0010\u0006¨\u0006\u0011"}, d2 = {"Lcom/firestorm/abusereport/models/AbuseReportResult$Failure;", "Lcom/firestorm/abusereport/models/AbuseReportResult;", "errorState", "Lcom/firestorm/abusereport/models/AbuseReportErrorState;", "(Lcom/firestorm/abusereport/models/AbuseReportErrorState;)V", "getErrorState", "()Lcom/firestorm/abusereport/models/AbuseReportErrorState;", "component1", "copy", "equals", "", "other", "", "hashCode", "", "toString", "", "abuse-report"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final /* data */ class Failure extends AbuseReportResult {
        private final AbuseReportErrorState errorState;

        public static /* synthetic */ Failure copy$default(Failure failure, AbuseReportErrorState abuseReportErrorState, int i, Object obj) {
            if ((i & 1) != 0) {
                abuseReportErrorState = failure.errorState;
            }
            return failure.copy(abuseReportErrorState);
        }

        /* JADX INFO: renamed from: component1, reason: from getter */
        public final AbuseReportErrorState component1() {
            return this.errorState;
        }

        public final Failure copy(AbuseReportErrorState errorState) {
            Intrinsics.checkNotNullParameter(errorState, "errorState");
            return new Failure(errorState);
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            return (other instanceof Failure) && Intrinsics.areEqual(this.errorState, ((Failure) other).errorState);
        }

        public int hashCode() {
            return this.errorState.hashCode();
        }

        public String toString() {
            return "Failure(errorState=" + this.errorState + ')';
        }

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public Failure(AbuseReportErrorState errorState) {
            super(null);
            Intrinsics.checkNotNullParameter(errorState, "errorState");
            this.errorState = errorState;
        }

        public final AbuseReportErrorState getErrorState() {
            return this.errorState;
        }
    }
}
