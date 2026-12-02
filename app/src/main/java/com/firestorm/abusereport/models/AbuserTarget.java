package com.firestorm.abusereport.models;

import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: Models.kt */
/* JADX INFO: loaded from: classes5.dex */
@Metadata(d1 = {"\u0000\"\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0015\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\b\u0086\b\u0018\u00002\u00020\u0001BA\u0012\b\b\u0002\u0010\u0002\u001a\u00020\u0003\u0012\b\b\u0002\u0010\u0004\u001a\u00020\u0003\u0012\b\b\u0002\u0010\u0005\u001a\u00020\u0003\u0012\b\b\u0002\u0010\u0006\u001a\u00020\u0003\u0012\b\b\u0002\u0010\u0007\u001a\u00020\u0003\u0012\b\b\u0002\u0010\b\u001a\u00020\u0003¢\u0006\u0002\u0010\tJ\t\u0010\u0011\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0012\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0013\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0014\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0015\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0016\u001a\u00020\u0003HÆ\u0003JE\u0010\u0017\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u00032\b\b\u0002\u0010\u0006\u001a\u00020\u00032\b\b\u0002\u0010\u0007\u001a\u00020\u00032\b\b\u0002\u0010\b\u001a\u00020\u0003HÆ\u0001J\u0013\u0010\u0018\u001a\u00020\u00192\b\u0010\u001a\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u001b\u001a\u00020\u001cHÖ\u0001J\t\u0010\u001d\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\n\u0010\u000bR\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\f\u0010\u000bR\u0011\u0010\u0005\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\r\u0010\u000bR\u0011\u0010\u0006\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000e\u0010\u000bR\u0011\u0010\b\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000f\u0010\u000bR\u0011\u0010\u0007\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0010\u0010\u000b¨\u0006\u001e"}, d2 = {"Lcom/firestorm/abusereport/models/AbuserTarget;", "", "id", "", "name", "objectId", "objectName", "ownerName", "ownerId", "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V", "getId", "()Ljava/lang/String;", "getName", "getObjectId", "getObjectName", "getOwnerId", "getOwnerName", "component1", "component2", "component3", "component4", "component5", "component6", "copy", "equals", "", "other", "hashCode", "", "toString", "abuse-report"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final /* data */ class AbuserTarget {
    private final String id;
    private final String name;
    private final String objectId;
    private final String objectName;
    private final String ownerId;
    private final String ownerName;

    public AbuserTarget() {
        this(null, null, null, null, null, null, 63, null);
    }

    public static /* synthetic */ AbuserTarget copy$default(AbuserTarget abuserTarget, String str, String str2, String str3, String str4, String str5, String str6, int i, Object obj) {
        if ((i & 1) != 0) {
            str = abuserTarget.id;
        }
        if ((i & 2) != 0) {
            str2 = abuserTarget.name;
        }
        String str7 = str2;
        if ((i & 4) != 0) {
            str3 = abuserTarget.objectId;
        }
        String str8 = str3;
        if ((i & 8) != 0) {
            str4 = abuserTarget.objectName;
        }
        String str9 = str4;
        if ((i & 16) != 0) {
            str5 = abuserTarget.ownerName;
        }
        String str10 = str5;
        if ((i & 32) != 0) {
            str6 = abuserTarget.ownerId;
        }
        return abuserTarget.copy(str, str7, str8, str9, str10, str6);
    }

    /* JADX INFO: renamed from: component1, reason: from getter */
    public final String component1() {
        return this.id;
    }

    /* JADX INFO: renamed from: component2, reason: from getter */
    public final String component2() {
        return this.name;
    }

    /* JADX INFO: renamed from: component3, reason: from getter */
    public final String component3() {
        return this.objectId;
    }

    /* JADX INFO: renamed from: component4, reason: from getter */
    public final String component4() {
        return this.objectName;
    }

    /* JADX INFO: renamed from: component5, reason: from getter */
    public final String component5() {
        return this.ownerName;
    }

    /* JADX INFO: renamed from: component6, reason: from getter */
    public final String component6() {
        return this.ownerId;
    }

    public final AbuserTarget copy(String id, String name, String objectId, String objectName, String ownerName, String ownerId) {
        Intrinsics.checkNotNullParameter(id, "id");
        Intrinsics.checkNotNullParameter(name, "name");
        Intrinsics.checkNotNullParameter(objectId, "objectId");
        Intrinsics.checkNotNullParameter(objectName, "objectName");
        Intrinsics.checkNotNullParameter(ownerName, "ownerName");
        Intrinsics.checkNotNullParameter(ownerId, "ownerId");
        return new AbuserTarget(id, name, objectId, objectName, ownerName, ownerId);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof AbuserTarget)) {
            return false;
        }
        AbuserTarget abuserTarget = (AbuserTarget) other;
        return Intrinsics.areEqual(this.id, abuserTarget.id) && Intrinsics.areEqual(this.name, abuserTarget.name) && Intrinsics.areEqual(this.objectId, abuserTarget.objectId) && Intrinsics.areEqual(this.objectName, abuserTarget.objectName) && Intrinsics.areEqual(this.ownerName, abuserTarget.ownerName) && Intrinsics.areEqual(this.ownerId, abuserTarget.ownerId);
    }

    public int hashCode() {
        return (((((((((this.id.hashCode() * 31) + this.name.hashCode()) * 31) + this.objectId.hashCode()) * 31) + this.objectName.hashCode()) * 31) + this.ownerName.hashCode()) * 31) + this.ownerId.hashCode();
    }

    public String toString() {
        return "AbuserTarget(id=" + this.id + ", name=" + this.name + ", objectId=" + this.objectId + ", objectName=" + this.objectName + ", ownerName=" + this.ownerName + ", ownerId=" + this.ownerId + ')';
    }

    public AbuserTarget(String id, String name, String objectId, String objectName, String ownerName, String ownerId) {
        Intrinsics.checkNotNullParameter(id, "id");
        Intrinsics.checkNotNullParameter(name, "name");
        Intrinsics.checkNotNullParameter(objectId, "objectId");
        Intrinsics.checkNotNullParameter(objectName, "objectName");
        Intrinsics.checkNotNullParameter(ownerName, "ownerName");
        Intrinsics.checkNotNullParameter(ownerId, "ownerId");
        this.id = id;
        this.name = name;
        this.objectId = objectId;
        this.objectName = objectName;
        this.ownerName = ownerName;
        this.ownerId = ownerId;
    }

    public /* synthetic */ AbuserTarget(String str, String str2, String str3, String str4, String str5, String str6, int i, DefaultConstructorMarker defaultConstructorMarker) {
        this((i & 1) != 0 ? "" : str, (i & 2) != 0 ? "" : str2, (i & 4) != 0 ? "" : str3, (i & 8) != 0 ? "" : str4, (i & 16) != 0 ? "" : str5, (i & 32) != 0 ? "" : str6);
    }

    public final String getId() {
        return this.id;
    }

    public final String getName() {
        return this.name;
    }

    public final String getObjectId() {
        return this.objectId;
    }

    public final String getObjectName() {
        return this.objectName;
    }

    public final String getOwnerName() {
        return this.ownerName;
    }

    public final String getOwnerId() {
        return this.ownerId;
    }
}
