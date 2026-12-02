package com.firestorm.abusereport.models;

import java.util.Arrays;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: Models.kt */
/* JADX INFO: loaded from: classes5.dex */
@Metadata(d1 = {"\u0000:\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0012\n\u0000\n\u0002\u0010\u000b\n\u0002\b)\b\u0086\b\u0018\u00002\u00020\u0001B\u0085\u0001\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\b\b\u0002\u0010\u0004\u001a\u00020\u0005\u0012\b\b\u0002\u0010\u0006\u001a\u00020\u0007\u0012\b\b\u0002\u0010\b\u001a\u00020\t\u0012\u0006\u0010\n\u001a\u00020\u0005\u0012\u0006\u0010\u000b\u001a\u00020\u0005\u0012\b\b\u0002\u0010\f\u001a\u00020\u0005\u0012\b\b\u0002\u0010\r\u001a\u00020\u000e\u0012\b\b\u0002\u0010\u000f\u001a\u00020\u0003\u0012\n\b\u0002\u0010\u0010\u001a\u0004\u0018\u00010\u0005\u0012\n\b\u0002\u0010\u0011\u001a\u0004\u0018\u00010\u0012\u0012\b\b\u0002\u0010\u0013\u001a\u00020\u0014\u0012\b\b\u0002\u0010\u0015\u001a\u00020\u0005¢\u0006\u0002\u0010\u0016J\t\u0010+\u001a\u00020\u0003HÆ\u0003J\u000b\u0010,\u001a\u0004\u0018\u00010\u0005HÆ\u0003J\u000b\u0010-\u001a\u0004\u0018\u00010\u0012HÆ\u0003J\t\u0010.\u001a\u00020\u0014HÆ\u0003J\t\u0010/\u001a\u00020\u0005HÆ\u0003J\t\u00100\u001a\u00020\u0005HÆ\u0003J\t\u00101\u001a\u00020\u0007HÆ\u0003J\t\u00102\u001a\u00020\tHÆ\u0003J\t\u00103\u001a\u00020\u0005HÆ\u0003J\t\u00104\u001a\u00020\u0005HÆ\u0003J\t\u00105\u001a\u00020\u0005HÆ\u0003J\t\u00106\u001a\u00020\u000eHÆ\u0003J\t\u00107\u001a\u00020\u0003HÆ\u0003J\u008f\u0001\u00108\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00052\b\b\u0002\u0010\u0006\u001a\u00020\u00072\b\b\u0002\u0010\b\u001a\u00020\t2\b\b\u0002\u0010\n\u001a\u00020\u00052\b\b\u0002\u0010\u000b\u001a\u00020\u00052\b\b\u0002\u0010\f\u001a\u00020\u00052\b\b\u0002\u0010\r\u001a\u00020\u000e2\b\b\u0002\u0010\u000f\u001a\u00020\u00032\n\b\u0002\u0010\u0010\u001a\u0004\u0018\u00010\u00052\n\b\u0002\u0010\u0011\u001a\u0004\u0018\u00010\u00122\b\b\u0002\u0010\u0013\u001a\u00020\u00142\b\b\u0002\u0010\u0015\u001a\u00020\u0005HÆ\u0001J\u0013\u00109\u001a\u00020\u00142\b\u0010:\u001a\u0004\u0018\u00010\u0001H\u0096\u0002J\b\u0010;\u001a\u00020\u0003H\u0016J\t\u0010<\u001a\u00020\u0005HÖ\u0001R\u0011\u0010\u0006\u001a\u00020\u0007¢\u0006\b\n\u0000\u001a\u0004\b\u0017\u0010\u0018R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0019\u0010\u001aR\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u001b\u0010\u001cR\u0011\u0010\u000f\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u001d\u0010\u001aR\u0011\u0010\u0013\u001a\u00020\u0014¢\u0006\b\n\u0000\u001a\u0004\b\u001e\u0010\u001fR\u0011\u0010\u0015\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b \u0010\u001cR\u0011\u0010\u000b\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b!\u0010\u001cR\u0011\u0010\b\u001a\u00020\t¢\u0006\b\n\u0000\u001a\u0004\b\"\u0010#R\u0011\u0010\r\u001a\u00020\u000e¢\u0006\b\n\u0000\u001a\u0004\b$\u0010%R\u0013\u0010\u0011\u001a\u0004\u0018\u00010\u0012¢\u0006\b\n\u0000\u001a\u0004\b&\u0010'R\u0013\u0010\u0010\u001a\u0004\u0018\u00010\u0005¢\u0006\b\n\u0000\u001a\u0004\b(\u0010\u001cR\u0011\u0010\n\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b)\u0010\u001cR\u0011\u0010\f\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b*\u0010\u001c¨\u0006="}, d2 = {"Lcom/firestorm/abusereport/models/AbuseReportRequest;", "", "categoryId", "", "categoryName", "", "abuserTarget", "Lcom/firestorm/abusereport/models/AbuserTarget;", "location", "Lcom/firestorm/abusereport/models/ReportLocation;", "summary", "details", "versionString", "reportType", "Lcom/firestorm/abusereport/models/ReportType;", "checkFlags", "screenshotId", "screenshotBytes", "", "copyrightAcknowledged", "", "defaultDetailsText", "(ILjava/lang/String;Lcom/firestorm/abusereport/models/AbuserTarget;Lcom/firestorm/abusereport/models/ReportLocation;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Lcom/firestorm/abusereport/models/ReportType;ILjava/lang/String;[BZLjava/lang/String;)V", "getAbuserTarget", "()Lcom/firestorm/abusereport/models/AbuserTarget;", "getCategoryId", "()I", "getCategoryName", "()Ljava/lang/String;", "getCheckFlags", "getCopyrightAcknowledged", "()Z", "getDefaultDetailsText", "getDetails", "getLocation", "()Lcom/firestorm/abusereport/models/ReportLocation;", "getReportType", "()Lcom/firestorm/abusereport/models/ReportType;", "getScreenshotBytes", "()[B", "getScreenshotId", "getSummary", "getVersionString", "component1", "component10", "component11", "component12", "component13", "component2", "component3", "component4", "component5", "component6", "component7", "component8", "component9", "copy", "equals", "other", "hashCode", "toString", "abuse-report"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final /* data */ class AbuseReportRequest {
    private final AbuserTarget abuserTarget;
    private final int categoryId;
    private final String categoryName;
    private final int checkFlags;
    private final boolean copyrightAcknowledged;
    private final String defaultDetailsText;
    private final String details;
    private final ReportLocation location;
    private final ReportType reportType;
    private final byte[] screenshotBytes;
    private final String screenshotId;
    private final String summary;
    private final String versionString;

    /* JADX INFO: renamed from: component1, reason: from getter */
    public final int component1() {
        return this.categoryId;
    }

    /* JADX INFO: renamed from: component10, reason: from getter */
    public final String component10() {
        return this.screenshotId;
    }

    /* JADX INFO: renamed from: component11, reason: from getter */
    public final byte[] component11() {
        return this.screenshotBytes;
    }

    /* JADX INFO: renamed from: component12, reason: from getter */
    public final boolean component12() {
        return this.copyrightAcknowledged;
    }

    /* JADX INFO: renamed from: component13, reason: from getter */
    public final String component13() {
        return this.defaultDetailsText;
    }

    /* JADX INFO: renamed from: component2, reason: from getter */
    public final String component2() {
        return this.categoryName;
    }

    /* JADX INFO: renamed from: component3, reason: from getter */
    public final AbuserTarget component3() {
        return this.abuserTarget;
    }

    /* JADX INFO: renamed from: component4, reason: from getter */
    public final ReportLocation component4() {
        return this.location;
    }

    /* JADX INFO: renamed from: component5, reason: from getter */
    public final String component5() {
        return this.summary;
    }

    /* JADX INFO: renamed from: component6, reason: from getter */
    public final String component6() {
        return this.details;
    }

    /* JADX INFO: renamed from: component7, reason: from getter */
    public final String component7() {
        return this.versionString;
    }

    /* JADX INFO: renamed from: component8, reason: from getter */
    public final ReportType component8() {
        return this.reportType;
    }

    /* JADX INFO: renamed from: component9, reason: from getter */
    public final int component9() {
        return this.checkFlags;
    }

    public final AbuseReportRequest copy(int categoryId, String categoryName, AbuserTarget abuserTarget, ReportLocation location, String summary, String details, String versionString, ReportType reportType, int checkFlags, String screenshotId, byte[] screenshotBytes, boolean copyrightAcknowledged, String defaultDetailsText) {
        Intrinsics.checkNotNullParameter(categoryName, "categoryName");
        Intrinsics.checkNotNullParameter(abuserTarget, "abuserTarget");
        Intrinsics.checkNotNullParameter(location, "location");
        Intrinsics.checkNotNullParameter(summary, "summary");
        Intrinsics.checkNotNullParameter(details, "details");
        Intrinsics.checkNotNullParameter(versionString, "versionString");
        Intrinsics.checkNotNullParameter(reportType, "reportType");
        Intrinsics.checkNotNullParameter(defaultDetailsText, "defaultDetailsText");
        return new AbuseReportRequest(categoryId, categoryName, abuserTarget, location, summary, details, versionString, reportType, checkFlags, screenshotId, screenshotBytes, copyrightAcknowledged, defaultDetailsText);
    }

    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("AbuseReportRequest(categoryId=").append(this.categoryId).append(", categoryName=").append(this.categoryName).append(", abuserTarget=").append(this.abuserTarget).append(", location=").append(this.location).append(", summary=").append(this.summary).append(", details=").append(this.details).append(", versionString=").append(this.versionString).append(", reportType=").append(this.reportType).append(", checkFlags=").append(this.checkFlags).append(", screenshotId=").append(this.screenshotId).append(", screenshotBytes=").append(Arrays.toString(this.screenshotBytes)).append(", copyrightAcknowledged=");
        sb.append(this.copyrightAcknowledged).append(", defaultDetailsText=").append(this.defaultDetailsText).append(')');
        return sb.toString();
    }

    public AbuseReportRequest(int categoryId, String categoryName, AbuserTarget abuserTarget, ReportLocation location, String summary, String details, String versionString, ReportType reportType, int checkFlags, String screenshotId, byte[] screenshotBytes, boolean copyrightAcknowledged, String defaultDetailsText) {
        Intrinsics.checkNotNullParameter(categoryName, "categoryName");
        Intrinsics.checkNotNullParameter(abuserTarget, "abuserTarget");
        Intrinsics.checkNotNullParameter(location, "location");
        Intrinsics.checkNotNullParameter(summary, "summary");
        Intrinsics.checkNotNullParameter(details, "details");
        Intrinsics.checkNotNullParameter(versionString, "versionString");
        Intrinsics.checkNotNullParameter(reportType, "reportType");
        Intrinsics.checkNotNullParameter(defaultDetailsText, "defaultDetailsText");
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.abuserTarget = abuserTarget;
        this.location = location;
        this.summary = summary;
        this.details = details;
        this.versionString = versionString;
        this.reportType = reportType;
        this.checkFlags = checkFlags;
        this.screenshotId = screenshotId;
        this.screenshotBytes = screenshotBytes;
        this.copyrightAcknowledged = copyrightAcknowledged;
        this.defaultDetailsText = defaultDetailsText;
    }

    public /* synthetic */ AbuseReportRequest(int i, String str, AbuserTarget abuserTarget, ReportLocation reportLocation, String str2, String str3, String str4, ReportType reportType, int i2, String str5, byte[] bArr, boolean z, String str6, int i3, DefaultConstructorMarker defaultConstructorMarker) {
        this(i, (i3 & 2) != 0 ? "" : str, (i3 & 4) != 0 ? new AbuserTarget(null, null, null, null, null, null, 63, null) : abuserTarget, (i3 & 8) != 0 ? new ReportLocation(null, null, null, null, 15, null) : reportLocation, str2, str3, (i3 & 64) != 0 ? "" : str4, (i3 & 128) != 0 ? ReportType.COMPLAINT_REPORT : reportType, (i3 & 256) != 0 ? 0 : i2, (i3 & 512) != 0 ? null : str5, (i3 & 1024) != 0 ? null : bArr, (i3 & 2048) != 0 ? false : z, (i3 & 4096) != 0 ? "Please describe the issue in detail." : str6);
    }

    public final int getCategoryId() {
        return this.categoryId;
    }

    public final String getCategoryName() {
        return this.categoryName;
    }

    public final AbuserTarget getAbuserTarget() {
        return this.abuserTarget;
    }

    public final ReportLocation getLocation() {
        return this.location;
    }

    public final String getSummary() {
        return this.summary;
    }

    public final String getDetails() {
        return this.details;
    }

    public final String getVersionString() {
        return this.versionString;
    }

    public final ReportType getReportType() {
        return this.reportType;
    }

    public final int getCheckFlags() {
        return this.checkFlags;
    }

    public final String getScreenshotId() {
        return this.screenshotId;
    }

    public final byte[] getScreenshotBytes() {
        return this.screenshotBytes;
    }

    public final boolean getCopyrightAcknowledged() {
        return this.copyrightAcknowledged;
    }

    public final String getDefaultDetailsText() {
        return this.defaultDetailsText;
    }

    public boolean equals(Object other) {
        boolean zEquals;
        if (this == other) {
            return true;
        }
        if (!Intrinsics.areEqual(getClass(), other != null ? other.getClass() : null)) {
            return false;
        }
        Intrinsics.checkNotNull(other, "null cannot be cast to non-null type com.firestorm.abusereport.models.AbuseReportRequest");
        if (this.categoryId == ((AbuseReportRequest) other).categoryId && Intrinsics.areEqual(this.categoryName, ((AbuseReportRequest) other).categoryName) && Intrinsics.areEqual(this.abuserTarget, ((AbuseReportRequest) other).abuserTarget) && Intrinsics.areEqual(this.location, ((AbuseReportRequest) other).location) && Intrinsics.areEqual(this.summary, ((AbuseReportRequest) other).summary) && Intrinsics.areEqual(this.details, ((AbuseReportRequest) other).details) && Intrinsics.areEqual(this.versionString, ((AbuseReportRequest) other).versionString) && this.reportType == ((AbuseReportRequest) other).reportType && this.checkFlags == ((AbuseReportRequest) other).checkFlags && Intrinsics.areEqual(this.screenshotId, ((AbuseReportRequest) other).screenshotId)) {
            byte[] bArr = this.screenshotBytes;
            if (bArr != null) {
                byte[] bArr2 = ((AbuseReportRequest) other).screenshotBytes;
                if (bArr2 == null) {
                    bArr2 = new byte[0];
                }
                zEquals = Arrays.equals(bArr, bArr2);
            } else {
                zEquals = ((AbuseReportRequest) other).screenshotBytes == null;
            }
            if (zEquals && this.copyrightAcknowledged == ((AbuseReportRequest) other).copyrightAcknowledged && Intrinsics.areEqual(this.defaultDetailsText, ((AbuseReportRequest) other).defaultDetailsText)) {
                return true;
            }
        }
        return false;
    }

    public int hashCode() {
        int result = this.categoryId;
        int result2 = ((((((((((((((((result * 31) + this.categoryName.hashCode()) * 31) + this.abuserTarget.hashCode()) * 31) + this.location.hashCode()) * 31) + this.summary.hashCode()) * 31) + this.details.hashCode()) * 31) + this.versionString.hashCode()) * 31) + this.reportType.hashCode()) * 31) + this.checkFlags) * 31;
        String str = this.screenshotId;
        int result3 = (result2 + (str != null ? str.hashCode() : 0)) * 31;
        byte[] bArr = this.screenshotBytes;
        return ((((result3 + (bArr != null ? Arrays.hashCode(bArr) : 0)) * 31) + Boolean.hashCode(this.copyrightAcknowledged)) * 31) + this.defaultDetailsText.hashCode();
    }
}
