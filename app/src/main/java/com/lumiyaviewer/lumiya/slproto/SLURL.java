package com.lumiyaviewer.lumiya.slproto;

import android.content.Intent;
import android.net.Uri;
import android.os.Parcel;
import android.os.Parcelable;
import android.text.TextUtils;
import java.util.List;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: SLURL.kt */
/* JADX INFO: loaded from: classes20.dex */
@Metadata(d1 = {"\u00000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\b\n\u0002\b\t\n\u0002\u0010\u0002\n\u0002\b\u0003\b\u0016\u0018\u0000 \u00172\u00020\u0001:\u0001\u0017B\u000f\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004B\u000f\b\u0012\u0012\u0006\u0010\u0005\u001a\u00020\u0006¢\u0006\u0002\u0010\u0007J\b\u0010\u000e\u001a\u00020\u000bH\u0016J\b\u0010\u000f\u001a\u0004\u0018\u00010\tJ\u0006\u0010\u0010\u001a\u00020\u000bJ\u0006\u0010\u0011\u001a\u00020\u000bJ\u0006\u0010\u0012\u001a\u00020\u000bJ\u0006\u0010\u0013\u001a\u00020\tJ\u0018\u0010\u0014\u001a\u00020\u00152\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0016\u001a\u00020\u000bH\u0016R\u0010\u0010\b\u001a\u0004\u0018\u00010\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u000bX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u0018"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/SLURL;", "Landroid/os/Parcelable;", "intent", "Landroid/content/Intent;", "(Landroid/content/Intent;)V", "parcel", "Landroid/os/Parcel;", "(Landroid/os/Parcel;)V", "locationName", "", "locationX", "", "locationY", "locationZ", "describeContents", "getLocationName", "getLocationX", "getLocationY", "getLocationZ", "getLoginStartLocation", "writeToParcel", "", "i", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SLURL implements Parcelable {
    private String locationName;
    private int locationX;
    private int locationY;
    private int locationZ;
    public static final Parcelable.Creator<SLURL> CREATOR = new Parcelable.Creator<SLURL>() { // from class: com.lumiyaviewer.lumiya.slproto.SLURL$Companion$CREATOR$1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public SLURL createFromParcel(Parcel parcel) {
            Intrinsics.checkNotNullParameter(parcel, "parcel");
            return new SLURL(parcel, null);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public SLURL[] newArray(int i) {
            return new SLURL[i];
        }
    };

    public /* synthetic */ SLURL(Parcel parcel, DefaultConstructorMarker defaultConstructorMarker) {
        this(parcel);
    }

    public SLURL(Intent intent) throws Exception {
        Intrinsics.checkNotNullParameter(intent, "intent");
        this.locationX = 128;
        this.locationY = 128;
        Uri data = intent.getData();
        if (data != null && data.getScheme() != null && data.getHost() != null) {
            if (StringsKt.equals(data.getScheme(), "http", true) || StringsKt.equals(data.getScheme(), "https", true)) {
                List<String> pathSegments = data.getPathSegments();
                if ((StringsKt.equals(data.getHost(), "maps.secondlife.com", true) || StringsKt.equals(data.getHost(), "slurl.com", true) || StringsKt.equals(data.getHost(), "www.slurl.com", true)) && pathSegments != null && pathSegments.size() >= 2 && StringsKt.equals(pathSegments.get(0), "secondlife", true)) {
                    this.locationName = pathSegments.get(1);
                    if (Intrinsics.areEqual(this.locationName, "")) {
                        this.locationName = null;
                    } else {
                        if (pathSegments.size() >= 3) {
                            this.locationX = Integer.parseInt(pathSegments.get(2));
                        }
                        if (pathSegments.size() >= 4) {
                            this.locationY = Integer.parseInt(pathSegments.get(3));
                        }
                        if (pathSegments.size() >= 5) {
                            this.locationZ = Integer.parseInt(pathSegments.get(4));
                        }
                    }
                }
            } else if (StringsKt.equals(data.getScheme(), "secondlife", true)) {
                List<String> pathSegments2 = data.getPathSegments();
                if ((data.getHost() == null || Intrinsics.areEqual(data.getHost(), "")) && pathSegments2 != null && pathSegments2.size() >= 3 && StringsKt.equals(pathSegments2.get(0), "app", true) && (StringsKt.equals(pathSegments2.get(1), "teleport", true) || StringsKt.equals(pathSegments2.get(1), "region", true))) {
                    this.locationName = pathSegments2.get(2);
                    if (pathSegments2.size() >= 4) {
                        this.locationX = Integer.parseInt(pathSegments2.get(3));
                    }
                    if (pathSegments2.size() >= 5) {
                        this.locationY = Integer.parseInt(pathSegments2.get(4));
                    }
                    if (pathSegments2.size() >= 6) {
                        this.locationZ = Integer.parseInt(pathSegments2.get(5));
                    }
                } else if ((data.getHost() == null || Intrinsics.areEqual(data.getHost(), "")) && pathSegments2 != null && pathSegments2.size() >= 2 && StringsKt.equals(pathSegments2.get(0), "secondlife", true)) {
                    this.locationName = pathSegments2.get(1);
                    if (pathSegments2.size() >= 3) {
                        this.locationX = Integer.parseInt(pathSegments2.get(2));
                    }
                    if (pathSegments2.size() >= 4) {
                        this.locationY = Integer.parseInt(pathSegments2.get(3));
                    }
                    if (pathSegments2.size() >= 5) {
                        this.locationZ = Integer.parseInt(pathSegments2.get(4));
                    }
                } else {
                    this.locationName = data.getHost();
                    if (pathSegments2 != null) {
                        if (pathSegments2.size() >= 1) {
                            this.locationX = Integer.parseInt(pathSegments2.get(0));
                        }
                        if (pathSegments2.size() >= 2) {
                            this.locationY = Integer.parseInt(pathSegments2.get(1));
                        }
                        if (pathSegments2.size() >= 3) {
                            this.locationZ = Integer.parseInt(pathSegments2.get(2));
                        }
                    }
                }
            }
        }
        if (this.locationName == null) {
            throw new Exception("No SLURL data in the given intent");
        }
    }

    private SLURL(Parcel parcel) {
        this.locationX = 128;
        this.locationY = 128;
        this.locationName = parcel.readString();
        this.locationX = parcel.readInt();
        this.locationY = parcel.readInt();
        this.locationZ = parcel.readInt();
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    public final String getLocationName() {
        return this.locationName;
    }

    public final int getLocationX() {
        return this.locationX;
    }

    public final int getLocationY() {
        return this.locationY;
    }

    public final int getLocationZ() {
        return this.locationZ;
    }

    public final String getLoginStartLocation() {
        return "uri:" + TextUtils.htmlEncode(this.locationName) + "&amp;" + Integer.toString(this.locationX) + "&amp;" + Integer.toString(this.locationY) + "&amp;" + Integer.toString(this.locationZ);
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        Intrinsics.checkNotNullParameter(parcel, "parcel");
        parcel.writeString(this.locationName);
        parcel.writeInt(this.locationX);
        parcel.writeInt(this.locationY);
        parcel.writeInt(this.locationZ);
    }
}
