package com.lumiyaviewer.lumiya.slproto.users;

import com.lumiyaviewer.lumiya.slproto.llsd.LLSDException;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode;
import com.lumiyaviewer.lumiya.utils.UUIDPool;
import java.io.Serializable;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ParcelData.kt */
/* JADX INFO: loaded from: classes13.dex */
@Metadata(d1 = {"\u00004\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0018\n\u0002\b\r\b\u0016\u0018\u0000 \u001c2\u00020\u0001:\u0001\u001cB\u000f\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u0006\u0010\u0013\u001a\u00020\u0006J\u0006\u0010\u0014\u001a\u00020\bJ\u0006\u0010\u0015\u001a\u00020\bJ\u0006\u0010\u0016\u001a\u00020\bJ\b\u0010\u0017\u001a\u0004\u0018\u00010\u000eJ\u0006\u0010\u0018\u001a\u00020\u0010J\u0006\u0010\u0019\u001a\u00020\u0006J\b\u0010\u001a\u001a\u0004\u0018\u00010\u000eJ\u0006\u0010\u001b\u001a\u00020\nR\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\r\u001a\u0004\u0018\u00010\u000eX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\u0010X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0011\u001a\u00020\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0012\u001a\u0004\u0018\u00010\u000eX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u001d"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/ParcelData;", "Ljava/io/Serializable;", "lLSDNode", "Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDNode;", "(Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDNode;)V", "area", "", "description", "", "isGroupOwnedField", "", "mediaURL", "name", "ownerID", "Ljava/util/UUID;", "parcelBitmap", "", "parcelID", "snapshotUUID", "getArea", "getDescription", "getMediaURL", "getName", "getOwnerID", "getParcelBitmap", "getParcelID", "getSnapshotUUID", "isGroupOwned", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class ParcelData implements Serializable {
    private static final long serialVersionUID = 1;
    private final int area;
    private final String description;
    private final boolean isGroupOwnedField;
    private final String mediaURL;
    private final String name;
    private final UUID ownerID;
    private final boolean[] parcelBitmap;
    private final int parcelID;
    private final UUID snapshotUUID;

    public ParcelData(LLSDNode lLSDNode) throws LLSDException {
        boolean zAsBoolean;
        Intrinsics.checkNotNullParameter(lLSDNode, "lLSDNode");
        this.parcelBitmap = new boolean[4096];
        this.parcelID = lLSDNode.byKey("LocalID").asInt();
        this.name = lLSDNode.byKey("Name").asString();
        this.description = lLSDNode.byKey("Desc").asString();
        this.mediaURL = lLSDNode.byKey("MusicURL").asString();
        UUID asUUID = lLSDNode.byKey("SnapshotID").asUUID();
        if (asUUID != null && Intrinsics.areEqual(asUUID, UUIDPool.ZeroUUID)) {
            asUUID = null;
        }
        this.snapshotUUID = asUUID;
        this.ownerID = lLSDNode.keyExists("OwnerID") ? lLSDNode.byKey("OwnerID").asUUID() : null;
        if (lLSDNode.keyExists("IsGroupOwned")) {
            zAsBoolean = lLSDNode.byKey("IsGroupOwned").asBoolean();
        } else {
            zAsBoolean = false;
        }
        this.isGroupOwnedField = zAsBoolean;
        this.area = lLSDNode.keyExists("Area") ? lLSDNode.byKey("Area").asInt() : 0;
        byte[] bArrAsBinary = lLSDNode.byKey("Bitmap").asBinary();
        for (int i = 0; i < bArrAsBinary.length && i < 512; i++) {
            int i2 = bArrAsBinary[i];
            for (int i3 = 0; i3 < 8; i3++) {
                if ((i2 & 1) != 0) {
                    this.parcelBitmap[(i * 8) + i3] = true;
                }
                i2 >>= 1;
            }
        }
    }

    public final int getArea() {
        return this.area;
    }

    public final String getDescription() {
        return this.description;
    }

    public final String getMediaURL() {
        return this.mediaURL;
    }

    public final String getName() {
        return this.name;
    }

    public final UUID getOwnerID() {
        return this.ownerID;
    }

    public final boolean[] getParcelBitmap() {
        return this.parcelBitmap;
    }

    public final int getParcelID() {
        return this.parcelID;
    }

    public final UUID getSnapshotUUID() {
        return this.snapshotUUID;
    }

    /* JADX INFO: renamed from: isGroupOwned, reason: from getter */
    public final boolean getIsGroupOwnedField() {
        return this.isGroupOwnedField;
    }
}
