package com.firestorm.abusereport.models;

import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: Models.kt */
/* JADX INFO: loaded from: classes5.dex */
@Metadata(d1 = {"\u0000\"\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0018\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\b\u0086\b\u0018\u00002\u00020\u0001BK\u0012\b\b\u0002\u0010\u0002\u001a\u00020\u0003\u0012\b\b\u0002\u0010\u0004\u001a\u00020\u0003\u0012\b\b\u0002\u0010\u0005\u001a\u00020\u0003\u0012\b\b\u0002\u0010\u0006\u001a\u00020\u0003\u0012\b\b\u0002\u0010\u0007\u001a\u00020\u0003\u0012\b\b\u0002\u0010\b\u001a\u00020\u0003\u0012\b\b\u0002\u0010\t\u001a\u00020\u0003¢\u0006\u0002\u0010\nJ\t\u0010\u0013\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0014\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0015\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0016\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0017\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0018\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0019\u001a\u00020\u0003HÆ\u0003JO\u0010\u001a\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u00032\b\b\u0002\u0010\u0006\u001a\u00020\u00032\b\b\u0002\u0010\u0007\u001a\u00020\u00032\b\b\u0002\u0010\b\u001a\u00020\u00032\b\b\u0002\u0010\t\u001a\u00020\u0003HÆ\u0001J\u0013\u0010\u001b\u001a\u00020\u001c2\b\u0010\u001d\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u001e\u001a\u00020\u001fHÖ\u0001J\t\u0010 \u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000b\u0010\fR\u0011\u0010\u0007\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\r\u0010\fR\u0011\u0010\u0006\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000e\u0010\fR\u0011\u0010\u0005\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000f\u0010\fR\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0010\u0010\fR\u0011\u0010\b\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0011\u0010\fR\u0011\u0010\t\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0012\u0010\f¨\u0006!"}, d2 = {"Lcom/firestorm/abusereport/models/AbuseReportEndpointConfig;", "", "abuseCategoriesUrl", "", "sendUserReportWithScreenshotUrl", "sendUserReportUrl", "legacyReportUrl", "agentId", "sessionId", "userDataDir", "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V", "getAbuseCategoriesUrl", "()Ljava/lang/String;", "getAgentId", "getLegacyReportUrl", "getSendUserReportUrl", "getSendUserReportWithScreenshotUrl", "getSessionId", "getUserDataDir", "component1", "component2", "component3", "component4", "component5", "component6", "component7", "copy", "equals", "", "other", "hashCode", "", "toString", "abuse-report"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final /* data */ class AbuseReportEndpointConfig {
    private final String abuseCategoriesUrl;
    private final String agentId;
    private final String legacyReportUrl;
    private final String sendUserReportUrl;
    private final String sendUserReportWithScreenshotUrl;
    private final String sessionId;
    private final String userDataDir;

    public AbuseReportEndpointConfig() {
        this(null, null, null, null, null, null, null, 127, null);
    }

    public static /* synthetic */ AbuseReportEndpointConfig copy$default(AbuseReportEndpointConfig abuseReportEndpointConfig, String str, String str2, String str3, String str4, String str5, String str6, String str7, int i, Object obj) {
        if ((i & 1) != 0) {
            str = abuseReportEndpointConfig.abuseCategoriesUrl;
        }
        if ((i & 2) != 0) {
            str2 = abuseReportEndpointConfig.sendUserReportWithScreenshotUrl;
        }
        String str8 = str2;
        if ((i & 4) != 0) {
            str3 = abuseReportEndpointConfig.sendUserReportUrl;
        }
        String str9 = str3;
        if ((i & 8) != 0) {
            str4 = abuseReportEndpointConfig.legacyReportUrl;
        }
        String str10 = str4;
        if ((i & 16) != 0) {
            str5 = abuseReportEndpointConfig.agentId;
        }
        String str11 = str5;
        if ((i & 32) != 0) {
            str6 = abuseReportEndpointConfig.sessionId;
        }
        String str12 = str6;
        if ((i & 64) != 0) {
            str7 = abuseReportEndpointConfig.userDataDir;
        }
        return abuseReportEndpointConfig.copy(str, str8, str9, str10, str11, str12, str7);
    }

    /* JADX INFO: renamed from: component1, reason: from getter */
    public final String component1() {
        return this.abuseCategoriesUrl;
    }

    /* JADX INFO: renamed from: component2, reason: from getter */
    public final String component2() {
        return this.sendUserReportWithScreenshotUrl;
    }

    /* JADX INFO: renamed from: component3, reason: from getter */
    public final String component3() {
        return this.sendUserReportUrl;
    }

    /* JADX INFO: renamed from: component4, reason: from getter */
    public final String component4() {
        return this.legacyReportUrl;
    }

    /* JADX INFO: renamed from: component5, reason: from getter */
    public final String component5() {
        return this.agentId;
    }

    /* JADX INFO: renamed from: component6, reason: from getter */
    public final String component6() {
        return this.sessionId;
    }

    /* JADX INFO: renamed from: component7, reason: from getter */
    public final String component7() {
        return this.userDataDir;
    }

    public final AbuseReportEndpointConfig copy(String abuseCategoriesUrl, String sendUserReportWithScreenshotUrl, String sendUserReportUrl, String legacyReportUrl, String agentId, String sessionId, String userDataDir) {
        Intrinsics.checkNotNullParameter(abuseCategoriesUrl, "abuseCategoriesUrl");
        Intrinsics.checkNotNullParameter(sendUserReportWithScreenshotUrl, "sendUserReportWithScreenshotUrl");
        Intrinsics.checkNotNullParameter(sendUserReportUrl, "sendUserReportUrl");
        Intrinsics.checkNotNullParameter(legacyReportUrl, "legacyReportUrl");
        Intrinsics.checkNotNullParameter(agentId, "agentId");
        Intrinsics.checkNotNullParameter(sessionId, "sessionId");
        Intrinsics.checkNotNullParameter(userDataDir, "userDataDir");
        return new AbuseReportEndpointConfig(abuseCategoriesUrl, sendUserReportWithScreenshotUrl, sendUserReportUrl, legacyReportUrl, agentId, sessionId, userDataDir);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof AbuseReportEndpointConfig)) {
            return false;
        }
        AbuseReportEndpointConfig abuseReportEndpointConfig = (AbuseReportEndpointConfig) other;
        return Intrinsics.areEqual(this.abuseCategoriesUrl, abuseReportEndpointConfig.abuseCategoriesUrl) && Intrinsics.areEqual(this.sendUserReportWithScreenshotUrl, abuseReportEndpointConfig.sendUserReportWithScreenshotUrl) && Intrinsics.areEqual(this.sendUserReportUrl, abuseReportEndpointConfig.sendUserReportUrl) && Intrinsics.areEqual(this.legacyReportUrl, abuseReportEndpointConfig.legacyReportUrl) && Intrinsics.areEqual(this.agentId, abuseReportEndpointConfig.agentId) && Intrinsics.areEqual(this.sessionId, abuseReportEndpointConfig.sessionId) && Intrinsics.areEqual(this.userDataDir, abuseReportEndpointConfig.userDataDir);
    }

    public int hashCode() {
        return (((((((((((this.abuseCategoriesUrl.hashCode() * 31) + this.sendUserReportWithScreenshotUrl.hashCode()) * 31) + this.sendUserReportUrl.hashCode()) * 31) + this.legacyReportUrl.hashCode()) * 31) + this.agentId.hashCode()) * 31) + this.sessionId.hashCode()) * 31) + this.userDataDir.hashCode();
    }

    public String toString() {
        return "AbuseReportEndpointConfig(abuseCategoriesUrl=" + this.abuseCategoriesUrl + ", sendUserReportWithScreenshotUrl=" + this.sendUserReportWithScreenshotUrl + ", sendUserReportUrl=" + this.sendUserReportUrl + ", legacyReportUrl=" + this.legacyReportUrl + ", agentId=" + this.agentId + ", sessionId=" + this.sessionId + ", userDataDir=" + this.userDataDir + ')';
    }

    public AbuseReportEndpointConfig(String abuseCategoriesUrl, String sendUserReportWithScreenshotUrl, String sendUserReportUrl, String legacyReportUrl, String agentId, String sessionId, String userDataDir) {
        Intrinsics.checkNotNullParameter(abuseCategoriesUrl, "abuseCategoriesUrl");
        Intrinsics.checkNotNullParameter(sendUserReportWithScreenshotUrl, "sendUserReportWithScreenshotUrl");
        Intrinsics.checkNotNullParameter(sendUserReportUrl, "sendUserReportUrl");
        Intrinsics.checkNotNullParameter(legacyReportUrl, "legacyReportUrl");
        Intrinsics.checkNotNullParameter(agentId, "agentId");
        Intrinsics.checkNotNullParameter(sessionId, "sessionId");
        Intrinsics.checkNotNullParameter(userDataDir, "userDataDir");
        this.abuseCategoriesUrl = abuseCategoriesUrl;
        this.sendUserReportWithScreenshotUrl = sendUserReportWithScreenshotUrl;
        this.sendUserReportUrl = sendUserReportUrl;
        this.legacyReportUrl = legacyReportUrl;
        this.agentId = agentId;
        this.sessionId = sessionId;
        this.userDataDir = userDataDir;
    }

    /* JADX WARN: Illegal instructions before constructor call */
    public /* synthetic */ AbuseReportEndpointConfig(String str, String str2, String str3, String str4, String str5, String str6, String str7, int i, DefaultConstructorMarker defaultConstructorMarker) {
        this((i & 1) != 0 ? "" : str, (i & 2) != 0 ? "" : str2, (i & 4) != 0 ? "" : str3, (i & 8) == 0 ? str4 : "", (i & 16) != 0 ? "00000000-0000-0000-0000-000000000000" : str5, (i & 32) != 0 ? "00000000-0000-0000-0000-000000000000" : str6, (i & 64) != 0 ? (System.getProperty("user.home") == null ? "." : System.getProperty("user.home")) : str7);
    }

    public final String getAbuseCategoriesUrl() {
        return this.abuseCategoriesUrl;
    }

    public final String getSendUserReportWithScreenshotUrl() {
        return this.sendUserReportWithScreenshotUrl;
    }

    public final String getSendUserReportUrl() {
        return this.sendUserReportUrl;
    }

    public final String getLegacyReportUrl() {
        return this.legacyReportUrl;
    }

    public final String getAgentId() {
        return this.agentId;
    }

    public final String getSessionId() {
        return this.sessionId;
    }

    public final String getUserDataDir() {
        return this.userDataDir;
    }
}
