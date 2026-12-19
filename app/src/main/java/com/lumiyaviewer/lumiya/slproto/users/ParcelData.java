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
    // BUILD 8.0-diag (web media, Phase 0): the parcel's WEB
    // media fields, previously dropped by this parse (the
    // mediaURL field above is the parcel MUSIC url -- the
    // LLSD "MusicURL" key; web media is the separate
    // "MediaURL" key with its MediaID texture). Consumed by
    // media.ParcelMediaState.
    private final UUID parcelMediaID;
    private final String parcelMediaURL;
    private final boolean parcelMediaAutoScale;
    private final String parcelMediaDesc;
    private final String parcelMediaType;
    private final int parcelMediaWidth;
    private final int parcelMediaHeight;
    private final boolean parcelMediaLoop;
    /* BUILD 9.69: EEP parcel fields, parsed
     * defensively (exact EQ key names unverified):
     * flat keys or a ParcelEnvironmentBlock map.
     * -1 / null = unknown. */
    private final int parcelEnvironmentVersion;
    private final Boolean regionAllowEnvironmentOverride;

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
        // BUILD 8.0-diag: parcel web media (see the fields).
        this.parcelMediaID = lLSDNode.keyExists("MediaID") ? lLSDNode.byKey("MediaID").asUUID() : null;
        this.parcelMediaURL = lLSDNode.keyExists("MediaURL") ? lLSDNode.byKey("MediaURL").asString() : "";
        this.parcelMediaAutoScale = llsdFlag(lLSDNode, "MediaAutoScale", true);
        this.parcelMediaDesc = lLSDNode.keyExists("MediaDesc") ? lLSDNode.byKey("MediaDesc").asString() : "";
        this.parcelMediaType = lLSDNode.keyExists("MediaType") ? lLSDNode.byKey("MediaType").asString() : "";
        this.parcelMediaWidth = lLSDNode.keyExists("MediaWidth") ? lLSDNode.byKey("MediaWidth").asInt() : 0;
        this.parcelMediaHeight = lLSDNode.keyExists("MediaHeight") ? lLSDNode.byKey("MediaHeight").asInt() : 0;
        this.parcelMediaLoop = llsdFlag(lLSDNode, "MediaLoop", false);
        this.parcelEnvironmentVersion = envInt(lLSDNode,
                "ParcelEnvironmentVersion");
        this.regionAllowEnvironmentOverride = envBool(
                lLSDNode, "RegionAllowEnvironmentOverride");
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

    private static LLSDNode envNode(LLSDNode node,
            String key) {
        try {
            if (node.keyExists(key)) {
                return node.byKey(key);
            }
            if (node.keyExists("ParcelEnvironmentBlock")) {
                LLSDNode block = node.byKey(
                        "ParcelEnvironmentBlock");
                if (block != null && block.keyExists(key)) {
                    return block.byKey(key);
                }
            }
        } catch (Exception e) {
            return null;
        }
        return null;
    }

    private static int envInt(LLSDNode node, String key) {
        LLSDNode value = envNode(node, key);
        if (value == null) {
            return -1;
        }
        try {
            return value.asInt();
        } catch (Exception e) {
            return -1;
        }
    }

    private static Boolean envBool(LLSDNode node,
            String key) {
        LLSDNode value = envNode(node, key);
        if (value == null) {
            return null;
        }
        try {
            return Boolean.valueOf(value.asBoolean());
        } catch (Exception e) {
            try {
                return Boolean.valueOf(value.asInt() != 0);
            } catch (Exception e2) {
                return null;
            }
        }
    }

    public final int getParcelEnvironmentVersion() {
        return this.parcelEnvironmentVersion;
    }

    public final Boolean getRegionAllowEnvironmentOverride() {
        return this.regionAllowEnvironmentOverride;
    }

    /** The parcel media flags arrive as LLSD booleans on
     *  some paths and integers on others (the UDP template
     *  types them S32); accept either. */
    private static boolean llsdFlag(LLSDNode node, String key, boolean fallback) {
        if (!node.keyExists(key)) {
            return fallback;
        }
        try {
            return node.byKey(key).asBoolean();
        } catch (Exception e) {
            try {
                return node.byKey(key).asInt() != 0;
            } catch (Exception e2) {
                return fallback;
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

    // BUILD 8.0-diag: parcel web-media accessors (the fields
    // above; getMediaURL stays the MUSIC url).
    public final UUID getParcelMediaID() {
        return this.parcelMediaID;
    }

    public final String getParcelMediaURL() {
        return this.parcelMediaURL;
    }

    public final boolean isParcelMediaAutoScale() {
        return this.parcelMediaAutoScale;
    }

    public final String getParcelMediaDesc() {
        return this.parcelMediaDesc;
    }

    public final String getParcelMediaType() {
        return this.parcelMediaType;
    }

    public final int getParcelMediaWidth() {
        return this.parcelMediaWidth;
    }

    public final int getParcelMediaHeight() {
        return this.parcelMediaHeight;
    }

    public final boolean isParcelMediaLoop() {
        return this.parcelMediaLoop;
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
