package com.firestorm.abusereport.models;

import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: Models.kt */
/* JADX INFO: loaded from: classes5.dex */
@Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0007\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\b6\u0018\u00002\u00020\u0001:\u0006\u0003\u0004\u0005\u0006\u0007\bB\u0007\b\u0004¢\u0006\u0002\u0010\u0002\u0082\u0001\u0006\t\n\u000b\f\r\u000e¨\u0006\u000f"}, d2 = {"Lcom/firestorm/abusereport/models/AbuseReportErrorState;", "", "()V", "CapabilityError", "CopyrightWarning", "NetworkError", "ScreenshotError", "UdpFailure", "ValidationError", "Lcom/firestorm/abusereport/models/AbuseReportErrorState$CapabilityError;", "Lcom/firestorm/abusereport/models/AbuseReportErrorState$CopyrightWarning;", "Lcom/firestorm/abusereport/models/AbuseReportErrorState$NetworkError;", "Lcom/firestorm/abusereport/models/AbuseReportErrorState$ScreenshotError;", "Lcom/firestorm/abusereport/models/AbuseReportErrorState$UdpFailure;", "Lcom/firestorm/abusereport/models/AbuseReportErrorState$ValidationError;", "abuse-report"}, k = 1, mv = {1, 9, 0}, xi = 48)
public abstract class AbuseReportErrorState {
    public /* synthetic */ AbuseReportErrorState(DefaultConstructorMarker defaultConstructorMarker) {
        this();
    }

    /* JADX INFO: compiled from: Models.kt */
    @Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\t\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\b\u0086\b\u0018\u00002\u00020\u0001B\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003¢\u0006\u0002\u0010\u0005J\t\u0010\t\u001a\u00020\u0003HÆ\u0003J\t\u0010\n\u001a\u00020\u0003HÆ\u0003J\u001d\u0010\u000b\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u0003HÆ\u0001J\u0013\u0010\f\u001a\u00020\r2\b\u0010\u000e\u001a\u0004\u0018\u00010\u000fHÖ\u0003J\t\u0010\u0010\u001a\u00020\u0011HÖ\u0001J\t\u0010\u0012\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0006\u0010\u0007R\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\b\u0010\u0007¨\u0006\u0013"}, d2 = {"Lcom/firestorm/abusereport/models/AbuseReportErrorState$ValidationError;", "Lcom/firestorm/abusereport/models/AbuseReportErrorState;", "field", "", "message", "(Ljava/lang/String;Ljava/lang/String;)V", "getField", "()Ljava/lang/String;", "getMessage", "component1", "component2", "copy", "equals", "", "other", "", "hashCode", "", "toString", "abuse-report"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final /* data */ class ValidationError extends AbuseReportErrorState {
        private final String field;
        private final String message;

        public static /* synthetic */ ValidationError copy$default(ValidationError validationError, String str, String str2, int i, Object obj) {
            if ((i & 1) != 0) {
                str = validationError.field;
            }
            if ((i & 2) != 0) {
                str2 = validationError.message;
            }
            return validationError.copy(str, str2);
        }

        /* JADX INFO: renamed from: component1, reason: from getter */
        public final String component1() {
            return this.field;
        }

        /* JADX INFO: renamed from: component2, reason: from getter */
        public final String component2() {
            return this.message;
        }

        public final ValidationError copy(String field, String message) {
            Intrinsics.checkNotNullParameter(field, "field");
            Intrinsics.checkNotNullParameter(message, "message");
            return new ValidationError(field, message);
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof ValidationError)) {
                return false;
            }
            ValidationError validationError = (ValidationError) other;
            return Intrinsics.areEqual(this.field, validationError.field) && Intrinsics.areEqual(this.message, validationError.message);
        }

        public int hashCode() {
            return (this.field.hashCode() * 31) + this.message.hashCode();
        }

        public String toString() {
            return "ValidationError(field=" + this.field + ", message=" + this.message + ')';
        }

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public ValidationError(String field, String message) {
            super(null);
            Intrinsics.checkNotNullParameter(field, "field");
            Intrinsics.checkNotNullParameter(message, "message");
            this.field = field;
            this.message = message;
        }

        public final String getField() {
            return this.field;
        }

        public final String getMessage() {
            return this.message;
        }
    }

    private AbuseReportErrorState() {
    }

    /* JADX INFO: compiled from: Models.kt */
    @Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\b\n\u0002\b\t\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0000\n\u0002\b\u0003\b\u0086\b\u0018\u00002\u00020\u0001B\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006J\t\u0010\u000b\u001a\u00020\u0003HÆ\u0003J\t\u0010\f\u001a\u00020\u0005HÆ\u0003J\u001d\u0010\r\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u0005HÆ\u0001J\u0013\u0010\u000e\u001a\u00020\u000f2\b\u0010\u0010\u001a\u0004\u0018\u00010\u0011HÖ\u0003J\t\u0010\u0012\u001a\u00020\u0005HÖ\u0001J\t\u0010\u0013\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u0007\u0010\bR\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\t\u0010\n¨\u0006\u0014"}, d2 = {"Lcom/firestorm/abusereport/models/AbuseReportErrorState$CopyrightWarning;", "Lcom/firestorm/abusereport/models/AbuseReportErrorState;", "message", "", "categoryId", "", "(Ljava/lang/String;I)V", "getCategoryId", "()I", "getMessage", "()Ljava/lang/String;", "component1", "component2", "copy", "equals", "", "other", "", "hashCode", "toString", "abuse-report"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final /* data */ class CopyrightWarning extends AbuseReportErrorState {
        private final int categoryId;
        private final String message;

        public static /* synthetic */ CopyrightWarning copy$default(CopyrightWarning copyrightWarning, String str, int i, int i2, Object obj) {
            if ((i2 & 1) != 0) {
                str = copyrightWarning.message;
            }
            if ((i2 & 2) != 0) {
                i = copyrightWarning.categoryId;
            }
            return copyrightWarning.copy(str, i);
        }

        /* JADX INFO: renamed from: component1, reason: from getter */
        public final String component1() {
            return this.message;
        }

        /* JADX INFO: renamed from: component2, reason: from getter */
        public final int component2() {
            return this.categoryId;
        }

        public final CopyrightWarning copy(String message, int categoryId) {
            Intrinsics.checkNotNullParameter(message, "message");
            return new CopyrightWarning(message, categoryId);
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof CopyrightWarning)) {
                return false;
            }
            CopyrightWarning copyrightWarning = (CopyrightWarning) other;
            return Intrinsics.areEqual(this.message, copyrightWarning.message) && this.categoryId == copyrightWarning.categoryId;
        }

        public int hashCode() {
            return (this.message.hashCode() * 31) + Integer.hashCode(this.categoryId);
        }

        public String toString() {
            return "CopyrightWarning(message=" + this.message + ", categoryId=" + this.categoryId + ')';
        }

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public CopyrightWarning(String message, int categoryId) {
            super(null);
            Intrinsics.checkNotNullParameter(message, "message");
            this.message = message;
            this.categoryId = categoryId;
        }

        public final int getCategoryId() {
            return this.categoryId;
        }

        public final String getMessage() {
            return this.message;
        }
    }

    /* JADX INFO: compiled from: Models.kt */
    @Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0002\b\t\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0000\n\u0002\b\u0003\b\u0086\b\u0018\u00002\u00020\u0001B\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006J\t\u0010\u000b\u001a\u00020\u0003HÆ\u0003J\t\u0010\f\u001a\u00020\u0005HÆ\u0003J\u001d\u0010\r\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u0005HÆ\u0001J\u0013\u0010\u000e\u001a\u00020\u000f2\b\u0010\u0010\u001a\u0004\u0018\u00010\u0011HÖ\u0003J\t\u0010\u0012\u001a\u00020\u0003HÖ\u0001J\t\u0010\u0013\u001a\u00020\u0005HÖ\u0001R\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u0007\u0010\bR\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\t\u0010\n¨\u0006\u0014"}, d2 = {"Lcom/firestorm/abusereport/models/AbuseReportErrorState$CapabilityError;", "Lcom/firestorm/abusereport/models/AbuseReportErrorState;", "statusCode", "", "message", "", "(ILjava/lang/String;)V", "getMessage", "()Ljava/lang/String;", "getStatusCode", "()I", "component1", "component2", "copy", "equals", "", "other", "", "hashCode", "toString", "abuse-report"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final /* data */ class CapabilityError extends AbuseReportErrorState {
        private final String message;
        private final int statusCode;

        public static /* synthetic */ CapabilityError copy$default(CapabilityError capabilityError, int i, String str, int i2, Object obj) {
            if ((i2 & 1) != 0) {
                i = capabilityError.statusCode;
            }
            if ((i2 & 2) != 0) {
                str = capabilityError.message;
            }
            return capabilityError.copy(i, str);
        }

        /* JADX INFO: renamed from: component1, reason: from getter */
        public final int component1() {
            return this.statusCode;
        }

        /* JADX INFO: renamed from: component2, reason: from getter */
        public final String component2() {
            return this.message;
        }

        public final CapabilityError copy(int statusCode, String message) {
            Intrinsics.checkNotNullParameter(message, "message");
            return new CapabilityError(statusCode, message);
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof CapabilityError)) {
                return false;
            }
            CapabilityError capabilityError = (CapabilityError) other;
            return this.statusCode == capabilityError.statusCode && Intrinsics.areEqual(this.message, capabilityError.message);
        }

        public int hashCode() {
            return (Integer.hashCode(this.statusCode) * 31) + this.message.hashCode();
        }

        public String toString() {
            return "CapabilityError(statusCode=" + this.statusCode + ", message=" + this.message + ')';
        }

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public CapabilityError(int statusCode, String message) {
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

    /* JADX INFO: compiled from: Models.kt */
    @Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0006\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\b\u0086\b\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\t\u0010\u0007\u001a\u00020\u0003HÆ\u0003J\u0013\u0010\b\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u0003HÆ\u0001J\u0013\u0010\t\u001a\u00020\n2\b\u0010\u000b\u001a\u0004\u0018\u00010\fHÖ\u0003J\t\u0010\r\u001a\u00020\u000eHÖ\u0001J\t\u0010\u000f\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0005\u0010\u0006¨\u0006\u0010"}, d2 = {"Lcom/firestorm/abusereport/models/AbuseReportErrorState$ScreenshotError;", "Lcom/firestorm/abusereport/models/AbuseReportErrorState;", "message", "", "(Ljava/lang/String;)V", "getMessage", "()Ljava/lang/String;", "component1", "copy", "equals", "", "other", "", "hashCode", "", "toString", "abuse-report"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final /* data */ class ScreenshotError extends AbuseReportErrorState {
        private final String message;

        public static /* synthetic */ ScreenshotError copy$default(ScreenshotError screenshotError, String str, int i, Object obj) {
            if ((i & 1) != 0) {
                str = screenshotError.message;
            }
            return screenshotError.copy(str);
        }

        /* JADX INFO: renamed from: component1, reason: from getter */
        public final String component1() {
            return this.message;
        }

        public final ScreenshotError copy(String message) {
            Intrinsics.checkNotNullParameter(message, "message");
            return new ScreenshotError(message);
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            return (other instanceof ScreenshotError) && Intrinsics.areEqual(this.message, ((ScreenshotError) other).message);
        }

        public int hashCode() {
            return this.message.hashCode();
        }

        public String toString() {
            return "ScreenshotError(message=" + this.message + ')';
        }

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public ScreenshotError(String message) {
            super(null);
            Intrinsics.checkNotNullParameter(message, "message");
            this.message = message;
        }

        public final String getMessage() {
            return this.message;
        }
    }

    /* JADX INFO: compiled from: Models.kt */
    @Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0006\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\b\u0086\b\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\t\u0010\u0007\u001a\u00020\u0003HÆ\u0003J\u0013\u0010\b\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u0003HÆ\u0001J\u0013\u0010\t\u001a\u00020\n2\b\u0010\u000b\u001a\u0004\u0018\u00010\fHÖ\u0003J\t\u0010\r\u001a\u00020\u000eHÖ\u0001J\t\u0010\u000f\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0005\u0010\u0006¨\u0006\u0010"}, d2 = {"Lcom/firestorm/abusereport/models/AbuseReportErrorState$UdpFailure;", "Lcom/firestorm/abusereport/models/AbuseReportErrorState;", "message", "", "(Ljava/lang/String;)V", "getMessage", "()Ljava/lang/String;", "component1", "copy", "equals", "", "other", "", "hashCode", "", "toString", "abuse-report"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final /* data */ class UdpFailure extends AbuseReportErrorState {
        private final String message;

        public static /* synthetic */ UdpFailure copy$default(UdpFailure udpFailure, String str, int i, Object obj) {
            if ((i & 1) != 0) {
                str = udpFailure.message;
            }
            return udpFailure.copy(str);
        }

        /* JADX INFO: renamed from: component1, reason: from getter */
        public final String component1() {
            return this.message;
        }

        public final UdpFailure copy(String message) {
            Intrinsics.checkNotNullParameter(message, "message");
            return new UdpFailure(message);
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            return (other instanceof UdpFailure) && Intrinsics.areEqual(this.message, ((UdpFailure) other).message);
        }

        public int hashCode() {
            return this.message.hashCode();
        }

        public String toString() {
            return "UdpFailure(message=" + this.message + ')';
        }

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public UdpFailure(String message) {
            super(null);
            Intrinsics.checkNotNullParameter(message, "message");
            this.message = message;
        }

        public final String getMessage() {
            return this.message;
        }
    }

    /* JADX INFO: compiled from: Models.kt */
    @Metadata(d1 = {"\u0000,\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u0003\n\u0002\b\t\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\b\u0086\b\u0018\u00002\u00020\u0001B\u0019\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\n\b\u0002\u0010\u0004\u001a\u0004\u0018\u00010\u0005¢\u0006\u0002\u0010\u0006J\t\u0010\u000b\u001a\u00020\u0003HÆ\u0003J\u000b\u0010\f\u001a\u0004\u0018\u00010\u0005HÆ\u0003J\u001f\u0010\r\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\n\b\u0002\u0010\u0004\u001a\u0004\u0018\u00010\u0005HÆ\u0001J\u0013\u0010\u000e\u001a\u00020\u000f2\b\u0010\u0010\u001a\u0004\u0018\u00010\u0011HÖ\u0003J\t\u0010\u0012\u001a\u00020\u0013HÖ\u0001J\t\u0010\u0014\u001a\u00020\u0003HÖ\u0001R\u0013\u0010\u0004\u001a\u0004\u0018\u00010\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u0007\u0010\bR\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\t\u0010\n¨\u0006\u0015"}, d2 = {"Lcom/firestorm/abusereport/models/AbuseReportErrorState$NetworkError;", "Lcom/firestorm/abusereport/models/AbuseReportErrorState;", "message", "", "cause", "", "(Ljava/lang/String;Ljava/lang/Throwable;)V", "getCause", "()Ljava/lang/Throwable;", "getMessage", "()Ljava/lang/String;", "component1", "component2", "copy", "equals", "", "other", "", "hashCode", "", "toString", "abuse-report"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final /* data */ class NetworkError extends AbuseReportErrorState {
        private final Throwable cause;
        private final String message;

        public static /* synthetic */ NetworkError copy$default(NetworkError networkError, String str, Throwable th, int i, Object obj) {
            if ((i & 1) != 0) {
                str = networkError.message;
            }
            if ((i & 2) != 0) {
                th = networkError.cause;
            }
            return networkError.copy(str, th);
        }

        /* JADX INFO: renamed from: component1, reason: from getter */
        public final String component1() {
            return this.message;
        }

        /* JADX INFO: renamed from: component2, reason: from getter */
        public final Throwable component2() {
            return this.cause;
        }

        public final NetworkError copy(String message, Throwable cause) {
            Intrinsics.checkNotNullParameter(message, "message");
            return new NetworkError(message, cause);
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof NetworkError)) {
                return false;
            }
            NetworkError networkError = (NetworkError) other;
            return Intrinsics.areEqual(this.message, networkError.message) && Intrinsics.areEqual(this.cause, networkError.cause);
        }

        public int hashCode() {
            return (this.message.hashCode() * 31) + (this.cause == null ? 0 : this.cause.hashCode());
        }

        public String toString() {
            return "NetworkError(message=" + this.message + ", cause=" + this.cause + ')';
        }

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public NetworkError(String message, Throwable cause) {
            super(null);
            Intrinsics.checkNotNullParameter(message, "message");
            this.message = message;
            this.cause = cause;
        }

        public /* synthetic */ NetworkError(String str, Throwable th, int i, DefaultConstructorMarker defaultConstructorMarker) {
            this(str, (i & 2) != 0 ? null : th);
        }

        public final Throwable getCause() {
            return this.cause;
        }

        public final String getMessage() {
            return this.message;
        }
    }
}
