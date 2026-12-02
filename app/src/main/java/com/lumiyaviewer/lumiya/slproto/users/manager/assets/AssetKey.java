package com.lumiyaviewer.lumiya.slproto.users.manager.assets;

import com.google.common.base.Joiner;
import com.lumiyaviewer.lumiya.slproto.inventory.SLInventoryEntry;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: AssetKey.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u0000\"\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0010\u000e\n\u0002\b\u0002\b&\u0018\u0000 \u000e2\u00020\u0001:\u0001\u000eB\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\u0003\u001a\u00020\u0004H&J\n\u0010\u0005\u001a\u0004\u0018\u00010\u0006H&J\b\u0010\u0007\u001a\u00020\u0004H&J\n\u0010\b\u001a\u0004\u0018\u00010\u0006H&J\n\u0010\t\u001a\u0004\u0018\u00010\u0006H&J\b\u0010\n\u001a\u00020\u0004H&J\n\u0010\u000b\u001a\u0004\u0018\u00010\u0006H&J\b\u0010\f\u001a\u00020\rH\u0016¨\u0006\u000f"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/assets/AssetKey;", "", "()V", "assetType", "", "assetUUID", "Ljava/util/UUID;", "channelType", "itemUUID", "ownerUUID", "sourceType", "taskUUID", "toString", "", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public abstract class AssetKey {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final Joiner toStringJoiner;

    @JvmStatic
    public static final AssetKey createAssetKey(UUID uuid, UUID uuid2, UUID uuid3, int i) {
        return INSTANCE.createAssetKey(uuid, uuid2, uuid3, i);
    }

    @JvmStatic
    public static final AssetKey createInventoryKey(SLInventoryEntry sLInventoryEntry, UUID uuid) {
        return INSTANCE.createInventoryKey(sLInventoryEntry, uuid);
    }

    /* JADX INFO: renamed from: assetType */
    public abstract int getAssetTypeValue();

    /* JADX INFO: renamed from: assetUUID */
    public abstract UUID getAssetUUIDValue();

    /* JADX INFO: renamed from: channelType */
    public abstract int getChannelTypeValue();

    /* JADX INFO: renamed from: itemUUID */
    public abstract UUID getItemUUIDValue();

    /* JADX INFO: renamed from: ownerUUID */
    public abstract UUID getOwnerUUIDValue();

    /* JADX INFO: renamed from: sourceType */
    public abstract int getSourceTypeValue();

    /* JADX INFO: renamed from: taskUUID */
    public abstract UUID getTaskUUIDValue();

    public String toString() {
        String strJoin = toStringJoiner.join(Integer.valueOf(getChannelTypeValue()), Integer.valueOf(getSourceTypeValue()), getAssetUUIDValue(), Integer.valueOf(getAssetTypeValue()), getOwnerUUIDValue(), getItemUUIDValue(), getTaskUUIDValue());
        Intrinsics.checkNotNullExpressionValue(strJoin, "join(...)");
        return strJoin;
    }

    /* JADX INFO: compiled from: AssetKey.kt */
    @Metadata(d1 = {"\u0000.\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J,\u0010\u0005\u001a\u00020\u00062\b\u0010\u0007\u001a\u0004\u0018\u00010\b2\b\u0010\t\u001a\u0004\u0018\u00010\b2\u0006\u0010\n\u001a\u00020\b2\u0006\u0010\u000b\u001a\u00020\fH\u0007J\u001a\u0010\r\u001a\u00020\u00062\u0006\u0010\u000e\u001a\u00020\u000f2\b\u0010\u0007\u001a\u0004\u0018\u00010\bH\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0010"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/assets/AssetKey$Companion;", "", "()V", "toStringJoiner", "Lcom/google/common/base/Joiner;", "createAssetKey", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/assets/AssetKey;", "uuid", "Ljava/util/UUID;", "uuid2", "uuid3", "i", "", "createInventoryKey", "sLInventoryEntry", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryEntry;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final AssetKey createAssetKey(UUID uuid, UUID uuid2, UUID uuid3, int i) {
            Intrinsics.checkNotNullParameter(uuid3, "uuid3");
            return new AutoValue_AssetKey(2, 2, uuid3, i, uuid2, uuid, null);
        }

        @JvmStatic
        public final AssetKey createInventoryKey(SLInventoryEntry sLInventoryEntry, UUID uuid) {
            Intrinsics.checkNotNullParameter(sLInventoryEntry, "sLInventoryEntry");
            return new AutoValue_AssetKey(2, 3, sLInventoryEntry.assetUUID, sLInventoryEntry.assetType, sLInventoryEntry.ownerUUID, sLInventoryEntry.uuid, uuid);
        }
    }

    static {
        Joiner joinerUseForNull = Joiner.on(':').useForNull("null");
        Intrinsics.checkNotNullExpressionValue(joinerUseForNull, "useForNull(...)");
        toStringJoiner = joinerUseForNull;
    }
}
