package com.lumiyaviewer.lumiya.slproto.users.manager;

import android.os.Parcel;
import android.os.Parcelable;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: AvatarPickKey.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000<\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0003\b\u0016\u0018\u0000 \u00152\u00020\u0001:\u0001\u0015B\u000f\b\u0014\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004B\u0017\b\u0016\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\u0006\u0010\u0007\u001a\u00020\u0006¢\u0006\u0002\u0010\bJ\b\u0010\t\u001a\u00020\nH\u0016J\u0013\u0010\u000b\u001a\u00020\f2\b\u0010\r\u001a\u0004\u0018\u00010\u000eH\u0096\u0002J\b\u0010\u000f\u001a\u00020\nH\u0016J\b\u0010\u0010\u001a\u00020\u0011H\u0016J\u0018\u0010\u0012\u001a\u00020\u00132\u0006\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0014\u001a\u00020\nH\u0016R\u0010\u0010\u0005\u001a\u00020\u00068\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0007\u001a\u00020\u00068\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\u0016"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/AvatarPickKey;", "Landroid/os/Parcelable;", "parcel", "Landroid/os/Parcel;", "(Landroid/os/Parcel;)V", "avatarID", "Ljava/util/UUID;", "pickID", "(Ljava/util/UUID;Ljava/util/UUID;)V", "describeContents", "", "equals", "", "other", "", "hashCode", "toString", "", "writeToParcel", "", "i", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class AvatarPickKey implements Parcelable {
    public final UUID avatarID;
    public final UUID pickID;
    public static final Parcelable.Creator<AvatarPickKey> CREATOR = new Parcelable.Creator<AvatarPickKey>() { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.AvatarPickKey$Companion$CREATOR$1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public AvatarPickKey createFromParcel(Parcel parcel) {
            Intrinsics.checkNotNullParameter(parcel, "parcel");
            return new AvatarPickKey(parcel);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public AvatarPickKey[] newArray(int i) {
            return new AvatarPickKey[i];
        }
    };

    protected AvatarPickKey(Parcel parcel) {
        Intrinsics.checkNotNullParameter(parcel, "parcel");
        UUID uuidFromString = UUID.fromString(parcel.readString());
        Intrinsics.checkNotNullExpressionValue(uuidFromString, "fromString(...)");
        this.avatarID = uuidFromString;
        UUID uuidFromString2 = UUID.fromString(parcel.readString());
        Intrinsics.checkNotNullExpressionValue(uuidFromString2, "fromString(...)");
        this.pickID = uuidFromString2;
    }

    public AvatarPickKey(UUID avatarID, UUID pickID) {
        Intrinsics.checkNotNullParameter(avatarID, "avatarID");
        Intrinsics.checkNotNullParameter(pickID, "pickID");
        this.avatarID = avatarID;
        this.pickID = pickID;
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || !Intrinsics.areEqual(getClass(), other.getClass())) {
            return false;
        }
        AvatarPickKey avatarPickKey = (AvatarPickKey) other;
        if (!Intrinsics.areEqual(this.avatarID, avatarPickKey.avatarID)) {
            return false;
        }
        return Intrinsics.areEqual(this.pickID, avatarPickKey.pickID);
    }

    public int hashCode() {
        return (this.avatarID.hashCode() * 31) + this.pickID.hashCode();
    }

    public String toString() {
        return "AvatarPicksKey{avatarID=" + this.avatarID + ", pickID=" + this.pickID + '}';
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        Intrinsics.checkNotNullParameter(parcel, "parcel");
        parcel.writeString(this.avatarID.toString());
        parcel.writeString(this.pickID.toString());
    }
}
