package com.firestorm.abusereport.models;

import kotlin.Metadata;
import kotlin.Triple;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: Models.kt */
/* JADX INFO: loaded from: classes5.dex */
@Metadata(d1 = {"\u0000.\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0010\u0007\n\u0002\b\u000e\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\b\u0086\b\u0018\u00002\u00020\u0001B?\u0012\b\b\u0002\u0010\u0002\u001a\u00020\u0003\u0012\b\b\u0002\u0010\u0004\u001a\u00020\u0003\u0012\u001a\b\u0002\u0010\u0005\u001a\u0014\u0012\u0004\u0012\u00020\u0007\u0012\u0004\u0012\u00020\u0007\u0012\u0004\u0012\u00020\u00070\u0006\u0012\b\b\u0002\u0010\b\u001a\u00020\u0003¢\u0006\u0002\u0010\tJ\t\u0010\u0010\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0011\u001a\u00020\u0003HÆ\u0003J\u001b\u0010\u0012\u001a\u0014\u0012\u0004\u0012\u00020\u0007\u0012\u0004\u0012\u00020\u0007\u0012\u0004\u0012\u00020\u00070\u0006HÆ\u0003J\t\u0010\u0013\u001a\u00020\u0003HÆ\u0003JC\u0010\u0014\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\u001a\b\u0002\u0010\u0005\u001a\u0014\u0012\u0004\u0012\u00020\u0007\u0012\u0004\u0012\u00020\u0007\u0012\u0004\u0012\u00020\u00070\u00062\b\b\u0002\u0010\b\u001a\u00020\u0003HÆ\u0001J\u0013\u0010\u0015\u001a\u00020\u00162\b\u0010\u0017\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u0018\u001a\u00020\u0019HÖ\u0001J\t\u0010\u001a\u001a\u00020\u0003HÖ\u0001R#\u0010\u0005\u001a\u0014\u0012\u0004\u0012\u00020\u0007\u0012\u0004\u0012\u00020\u0007\u0012\u0004\u0012\u00020\u00070\u0006¢\u0006\b\n\u0000\u001a\u0004\b\n\u0010\u000bR\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\f\u0010\rR\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000e\u0010\rR\u0011\u0010\b\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000f\u0010\r¨\u0006\u001b"}, d2 = {"Lcom/firestorm/abusereport/models/ReportLocation;", "", "regionName", "", "regionId", "position", "Lkotlin/Triple;", "", "slurl", "(Ljava/lang/String;Ljava/lang/String;Lkotlin/Triple;Ljava/lang/String;)V", "getPosition", "()Lkotlin/Triple;", "getRegionId", "()Ljava/lang/String;", "getRegionName", "getSlurl", "component1", "component2", "component3", "component4", "copy", "equals", "", "other", "hashCode", "", "toString", "abuse-report"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final /* data */ class ReportLocation {
    private final Triple<Float, Float, Float> position;
    private final String regionId;
    private final String regionName;
    private final String slurl;

    public ReportLocation() {
        this(null, null, null, null, 15, null);
    }

    /* JADX WARN: Multi-variable type inference failed */
    public static /* synthetic */ ReportLocation copy$default(ReportLocation reportLocation, String str, String str2, Triple triple, String str3, int i, Object obj) {
        if ((i & 1) != 0) {
            str = reportLocation.regionName;
        }
        if ((i & 2) != 0) {
            str2 = reportLocation.regionId;
        }
        if ((i & 4) != 0) {
            triple = reportLocation.position;
        }
        if ((i & 8) != 0) {
            str3 = reportLocation.slurl;
        }
        return reportLocation.copy(str, str2, triple, str3);
    }

    /* JADX INFO: renamed from: component1, reason: from getter */
    public final String component1() {
        return this.regionName;
    }

    /* JADX INFO: renamed from: component2, reason: from getter */
    public final String component2() {
        return this.regionId;
    }

    public final Triple<Float, Float, Float> component3() {
        return this.position;
    }

    /* JADX INFO: renamed from: component4, reason: from getter */
    public final String component4() {
        return this.slurl;
    }

    public final ReportLocation copy(String regionName, String regionId, Triple<Float, Float, Float> position, String slurl) {
        Intrinsics.checkNotNullParameter(regionName, "regionName");
        Intrinsics.checkNotNullParameter(regionId, "regionId");
        Intrinsics.checkNotNullParameter(position, "position");
        Intrinsics.checkNotNullParameter(slurl, "slurl");
        return new ReportLocation(regionName, regionId, position, slurl);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof ReportLocation)) {
            return false;
        }
        ReportLocation reportLocation = (ReportLocation) other;
        return Intrinsics.areEqual(this.regionName, reportLocation.regionName) && Intrinsics.areEqual(this.regionId, reportLocation.regionId) && Intrinsics.areEqual(this.position, reportLocation.position) && Intrinsics.areEqual(this.slurl, reportLocation.slurl);
    }

    public int hashCode() {
        return (((((this.regionName.hashCode() * 31) + this.regionId.hashCode()) * 31) + this.position.hashCode()) * 31) + this.slurl.hashCode();
    }

    public String toString() {
        return "ReportLocation(regionName=" + this.regionName + ", regionId=" + this.regionId + ", position=" + this.position + ", slurl=" + this.slurl + ')';
    }

    public ReportLocation(String regionName, String regionId, Triple<Float, Float, Float> position, String slurl) {
        Intrinsics.checkNotNullParameter(regionName, "regionName");
        Intrinsics.checkNotNullParameter(regionId, "regionId");
        Intrinsics.checkNotNullParameter(position, "position");
        Intrinsics.checkNotNullParameter(slurl, "slurl");
        this.regionName = regionName;
        this.regionId = regionId;
        this.position = position;
        this.slurl = slurl;
    }

    public /* synthetic */ ReportLocation(String str, String str2, Triple triple, String str3, int i, DefaultConstructorMarker defaultConstructorMarker) {
        this((i & 1) != 0 ? "Unknown" : str, (i & 2) != 0 ? "" : str2, (i & 4) != 0 ? new Triple(Float.valueOf(0.0f), Float.valueOf(0.0f), Float.valueOf(0.0f)) : triple, (i & 8) != 0 ? "" : str3);
    }

    public final String getRegionName() {
        return this.regionName;
    }

    public final String getRegionId() {
        return this.regionId;
    }

    public final Triple<Float, Float, Float> getPosition() {
        return this.position;
    }

    public final String getSlurl() {
        return this.slurl;
    }
}
