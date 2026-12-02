package com.lumiyaviewer.lumiya.slproto.users.manager.assets;

import com.lumiyaviewer.lumiya.render.tex.AutoValue_DrawableTextureParams;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: AutoValue_AssetKey.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\t\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0000\n\u0002\b\u0006\u0018\u00002\u00020\u0001BE\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\b\u0010\u0005\u001a\u0004\u0018\u00010\u0006\u0012\u0006\u0010\u0007\u001a\u00020\u0003\u0012\b\u0010\b\u001a\u0004\u0018\u00010\u0006\u0012\b\u0010\t\u001a\u0004\u0018\u00010\u0006\u0012\b\u0010\n\u001a\u0004\u0018\u00010\u0006¢\u0006\u0002\u0010\u000bJ\b\u0010\f\u001a\u00020\u0003H\u0016J\n\u0010\r\u001a\u0004\u0018\u00010\u0006H\u0016J\b\u0010\u000e\u001a\u00020\u0003H\u0016J\u0013\u0010\u000f\u001a\u00020\u00102\b\u0010\u0011\u001a\u0004\u0018\u00010\u0012H\u0096\u0002J\b\u0010\u0013\u001a\u00020\u0003H\u0016J\n\u0010\u0014\u001a\u0004\u0018\u00010\u0006H\u0016J\n\u0010\u0015\u001a\u0004\u0018\u00010\u0006H\u0016J\b\u0010\u0016\u001a\u00020\u0003H\u0016J\n\u0010\u0017\u001a\u0004\u0018\u00010\u0006H\u0016R\u000e\u0010\u0007\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0005\u001a\u0004\u0018\u00010\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\t\u001a\u0004\u0018\u00010\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\b\u001a\u0004\u0018\u00010\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\n\u001a\u0004\u0018\u00010\u0006X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0018"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/assets/AutoValue_AssetKey;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/assets/AssetKey;", "channelTypeValue", "", "sourceTypeValue", "assetUUIDValue", "Ljava/util/UUID;", "assetTypeValue", "ownerUUIDValue", "itemUUIDValue", "taskUUIDValue", "(IILjava/util/UUID;ILjava/util/UUID;Ljava/util/UUID;Ljava/util/UUID;)V", "assetType", "assetUUID", "channelType", "equals", "", "other", "", "hashCode", "itemUUID", "ownerUUID", "sourceType", "taskUUID", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class AutoValue_AssetKey extends AssetKey {
    private final int assetTypeValue;
    private final UUID assetUUIDValue;
    private final int channelTypeValue;
    private final UUID itemUUIDValue;
    private final UUID ownerUUIDValue;
    private final int sourceTypeValue;
    private final UUID taskUUIDValue;

    public AutoValue_AssetKey(int channelTypeValue, int sourceTypeValue, UUID assetUUIDValue, int assetTypeValue, UUID ownerUUIDValue, UUID itemUUIDValue, UUID taskUUIDValue) {
        this.channelTypeValue = channelTypeValue;
        this.sourceTypeValue = sourceTypeValue;
        this.assetUUIDValue = assetUUIDValue;
        this.assetTypeValue = assetTypeValue;
        this.ownerUUIDValue = ownerUUIDValue;
        this.itemUUIDValue = itemUUIDValue;
        this.taskUUIDValue = taskUUIDValue;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.users.manager.assets.AssetKey
    /* JADX INFO: renamed from: assetType, reason: from getter */
    public int getAssetTypeValue() {
        return this.assetTypeValue;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.users.manager.assets.AssetKey
    /* JADX INFO: renamed from: assetUUID, reason: from getter */
    public UUID getAssetUUIDValue() {
        return this.assetUUIDValue;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.users.manager.assets.AssetKey
    /* JADX INFO: renamed from: channelType, reason: from getter */
    public int getChannelTypeValue() {
        return this.channelTypeValue;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.users.manager.assets.AssetKey
    /* JADX INFO: renamed from: itemUUID, reason: from getter */
    public UUID getItemUUIDValue() {
        return this.itemUUIDValue;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.users.manager.assets.AssetKey
    /* JADX INFO: renamed from: ownerUUID, reason: from getter */
    public UUID getOwnerUUIDValue() {
        return this.ownerUUIDValue;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.users.manager.assets.AssetKey
    /* JADX INFO: renamed from: sourceType, reason: from getter */
    public int getSourceTypeValue() {
        return this.sourceTypeValue;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.users.manager.assets.AssetKey
    /* JADX INFO: renamed from: taskUUID, reason: from getter */
    public UUID getTaskUUIDValue() {
        return this.taskUUIDValue;
    }

    public boolean equals(Object other) {
        if (other == this) {
            return true;
        }
        if (other instanceof AssetKey) {
            return this.channelTypeValue == ((AssetKey) other).getChannelTypeValue() && this.sourceTypeValue == ((AssetKey) other).getSourceTypeValue() && Intrinsics.areEqual(this.assetUUIDValue, ((AssetKey) other).getAssetUUIDValue()) && this.assetTypeValue == ((AssetKey) other).getAssetTypeValue() && Intrinsics.areEqual(this.ownerUUIDValue, ((AssetKey) other).getOwnerUUIDValue()) && Intrinsics.areEqual(this.itemUUIDValue, ((AssetKey) other).getItemUUIDValue()) && Intrinsics.areEqual(this.taskUUIDValue, ((AssetKey) other).getTaskUUIDValue());
        }
        return false;
    }

    public int hashCode() {
        int result = this.channelTypeValue;
        int i = (((result ^ AutoValue_DrawableTextureParams.HASH_SEED) * AutoValue_DrawableTextureParams.HASH_SEED) ^ this.sourceTypeValue) * AutoValue_DrawableTextureParams.HASH_SEED;
        UUID uuid = this.assetUUIDValue;
        int result2 = i ^ (uuid != null ? uuid.hashCode() : 0);
        int i2 = ((result2 * AutoValue_DrawableTextureParams.HASH_SEED) ^ this.assetTypeValue) * AutoValue_DrawableTextureParams.HASH_SEED;
        UUID uuid2 = this.ownerUUIDValue;
        int result3 = i2 ^ (uuid2 != null ? uuid2.hashCode() : 0);
        int i3 = result3 * AutoValue_DrawableTextureParams.HASH_SEED;
        UUID uuid3 = this.itemUUIDValue;
        int result4 = i3 ^ (uuid3 != null ? uuid3.hashCode() : 0);
        int i4 = AutoValue_DrawableTextureParams.HASH_SEED * result4;
        UUID uuid4 = this.taskUUIDValue;
        int result5 = i4 ^ (uuid4 != null ? uuid4.hashCode() : 0);
        return result5;
    }
}
