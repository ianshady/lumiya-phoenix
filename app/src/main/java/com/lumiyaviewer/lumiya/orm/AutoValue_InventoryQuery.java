package com.lumiyaviewer.lumiya.orm;

import com.lumiyaviewer.lumiya.render.tex.AutoValue_DrawableTextureParams;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: AutoValue_InventoryQuery.kt */
/* JADX INFO: loaded from: classes8.dex */
@Metadata(d1 = {"\u0000.\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0010\b\n\u0002\b\u0004\n\u0002\u0010\u0000\n\u0002\b\u0003\b\u0000\u0018\u00002\u00020\u0001BA\u0012\b\u0010\u0002\u001a\u0004\u0018\u00010\u0003\u0012\b\u0010\u0004\u001a\u0004\u0018\u00010\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u0012\u0006\u0010\b\u001a\u00020\u0007\u0012\u0006\u0010\t\u001a\u00020\u0007\u0012\u0006\u0010\n\u001a\u00020\u000b\u0012\u0006\u0010\f\u001a\u00020\u000b¢\u0006\u0002\u0010\rJ\b\u0010\f\u001a\u00020\u000bH\u0016J\n\u0010\u0004\u001a\u0004\u0018\u00010\u0005H\u0016J\u0013\u0010\u000e\u001a\u00020\u00072\b\u0010\u000f\u001a\u0004\u0018\u00010\u0010H\u0096\u0002J\n\u0010\u0002\u001a\u0004\u0018\u00010\u0003H\u0016J\b\u0010\n\u001a\u00020\u000bH\u0016J\b\u0010\u0011\u001a\u00020\u000bH\u0016J\b\u0010\u0006\u001a\u00020\u0007H\u0016J\b\u0010\b\u001a\u00020\u0007H\u0016J\b\u0010\t\u001a\u00020\u0007H\u0016J\b\u0010\u0012\u001a\u00020\u0005H\u0016R\u000e\u0010\f\u001a\u00020\u000bX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0004\u001a\u0004\u0018\u00010\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0002\u001a\u0004\u0018\u00010\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u000bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0013"}, d2 = {"Lcom/lumiyaviewer/lumiya/orm/AutoValue_InventoryQuery;", "Lcom/lumiyaviewer/lumiya/orm/InventoryQuery;", "folderId", "Ljava/util/UUID;", "containsString", "", "includeFolders", "", "includeItems", "newestFirst", "folderType", "", "assetType", "(Ljava/util/UUID;Ljava/lang/String;ZZZII)V", "equals", "other", "", "hashCode", "toString", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class AutoValue_InventoryQuery extends InventoryQuery {
    private final int assetType;
    private final String containsString;
    private final UUID folderId;
    private final int folderType;
    private final boolean includeFolders;
    private final boolean includeItems;
    private final boolean newestFirst;

    public AutoValue_InventoryQuery(UUID folderId, String containsString, boolean includeFolders, boolean includeItems, boolean newestFirst, int folderType, int assetType) {
        this.folderId = folderId;
        this.containsString = containsString;
        this.includeFolders = includeFolders;
        this.includeItems = includeItems;
        this.newestFirst = newestFirst;
        this.folderType = folderType;
        this.assetType = assetType;
    }

    @Override // com.lumiyaviewer.lumiya.orm.InventoryQuery
    /* JADX INFO: renamed from: assetType, reason: from getter */
    public int getAssetType() {
        return this.assetType;
    }

    @Override // com.lumiyaviewer.lumiya.orm.InventoryQuery
    /* JADX INFO: renamed from: containsString, reason: from getter */
    public String getContainsString() {
        return this.containsString;
    }

    @Override // com.lumiyaviewer.lumiya.orm.InventoryQuery
    /* JADX INFO: renamed from: folderId, reason: from getter */
    public UUID getFolderId() {
        return this.folderId;
    }

    @Override // com.lumiyaviewer.lumiya.orm.InventoryQuery
    /* JADX INFO: renamed from: folderType, reason: from getter */
    public int getFolderType() {
        return this.folderType;
    }

    @Override // com.lumiyaviewer.lumiya.orm.InventoryQuery
    /* JADX INFO: renamed from: includeFolders, reason: from getter */
    public boolean getIncludeFolders() {
        return this.includeFolders;
    }

    @Override // com.lumiyaviewer.lumiya.orm.InventoryQuery
    /* JADX INFO: renamed from: includeItems, reason: from getter */
    public boolean getIncludeItems() {
        return this.includeItems;
    }

    @Override // com.lumiyaviewer.lumiya.orm.InventoryQuery
    /* JADX INFO: renamed from: newestFirst, reason: from getter */
    public boolean getNewestFirst() {
        return this.newestFirst;
    }

    public boolean equals(Object other) {
        if (other == this) {
            return true;
        }
        return (other instanceof InventoryQuery) && Intrinsics.areEqual(this.folderId, ((InventoryQuery) other).getFolderId()) && Intrinsics.areEqual(this.containsString, ((InventoryQuery) other).getContainsString()) && this.includeFolders == ((InventoryQuery) other).getIncludeFolders() && this.includeItems == ((InventoryQuery) other).getIncludeItems() && this.newestFirst == ((InventoryQuery) other).getNewestFirst() && this.folderType == ((InventoryQuery) other).getFolderType() && this.assetType == ((InventoryQuery) other).getAssetType();
    }

    public int hashCode() {
        UUID uuid = this.folderId;
        int h = (uuid != null ? uuid.hashCode() : 0) ^ AutoValue_DrawableTextureParams.HASH_SEED;
        int i = h * AutoValue_DrawableTextureParams.HASH_SEED;
        String str = this.containsString;
        int h2 = i ^ (str != null ? str.hashCode() : 0);
        return (AutoValue_DrawableTextureParams.HASH_SEED * ((((((((h2 * AutoValue_DrawableTextureParams.HASH_SEED) ^ (this.includeFolders ? 1231 : 1237)) * AutoValue_DrawableTextureParams.HASH_SEED) ^ (this.includeItems ? 1231 : 1237)) * AutoValue_DrawableTextureParams.HASH_SEED) ^ (this.newestFirst ? 1231 : 1237)) * AutoValue_DrawableTextureParams.HASH_SEED) ^ this.folderType)) ^ this.assetType;
    }

    public String toString() {
        return "InventoryQuery{folderId=" + this.folderId + ", containsString=" + this.containsString + ", includeFolders=" + this.includeFolders + ", includeItems=" + this.includeItems + ", newestFirst=" + this.newestFirst + ", folderType=" + this.folderType + ", assetType=" + this.assetType + '}';
    }
}
