package com.lumiyaviewer.lumiya.orm;

import android.os.Bundle;
import android.os.Parcel;
import android.os.Parcelable;
import com.google.common.base.Joiner;
import com.google.common.base.Strings;
import com.google.common.collect.Iterables;
import com.lumiyaviewer.lumiya.slproto.inventory.SLAssetType;
import com.lumiyaviewer.lumiya.slproto.inventory.SLInventoryEntry;
import com.lumiyaviewer.lumiya.utils.UUIDPool;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.StringCompanionObject;

/* JADX INFO: compiled from: InventoryQuery.kt */
/* JADX INFO: loaded from: classes8.dex */
@Metadata(d1 = {"\u0000J\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\b&\u0018\u0000 \u001a2\u00020\u0001:\u0001\u001aB\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\u0003\u001a\u00020\u0004H&J\n\u0010\u0005\u001a\u0004\u0018\u00010\u0006H&J\b\u0010\u0007\u001a\u00020\u0004H\u0016J\n\u0010\b\u001a\u0004\u0018\u00010\tH&J\b\u0010\n\u001a\u00020\u0004H&J\b\u0010\u000b\u001a\u00020\fH&J\b\u0010\r\u001a\u00020\fH&J\b\u0010\u000e\u001a\u00020\fH&J\u001a\u0010\u000f\u001a\u00020\u00102\b\u0010\u0011\u001a\u0004\u0018\u00010\u00122\u0006\u0010\u0013\u001a\u00020\u0014H\u0007J\u0018\u0010\u0015\u001a\u00020\u00162\u0006\u0010\u0017\u001a\u00020\u00182\u0006\u0010\u0019\u001a\u00020\u0004H\u0016¨\u0006\u001b"}, d2 = {"Lcom/lumiyaviewer/lumiya/orm/InventoryQuery;", "Landroid/os/Parcelable;", "()V", "assetType", "", "containsString", "", "describeContents", "folderId", "Ljava/util/UUID;", "folderType", "includeFolders", "", "includeItems", "newestFirst", "query", "Lcom/lumiyaviewer/lumiya/orm/InventoryEntryList;", "parentEntry", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryEntry;", "inventoryDB", "Lcom/lumiyaviewer/lumiya/orm/InventoryDB;", "writeToParcel", "", "parcel", "Landroid/os/Parcel;", "flags", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public abstract class InventoryQuery implements Parcelable {
    private static final int ASSET_TYPE_ANY = -1;
    private static final int FOLDER_TYPE_ANY = -1;

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    public static final Parcelable.Creator<InventoryQuery> CREATOR = new Parcelable.Creator<InventoryQuery>() { // from class: com.lumiyaviewer.lumiya.orm.InventoryQuery$Companion$CREATOR$1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public InventoryQuery createFromParcel(Parcel parcel) {
            Intrinsics.checkNotNullParameter(parcel, "parcel");
            Bundle bundle = parcel.readBundle(getClass().getClassLoader());
            Intrinsics.checkNotNull(bundle);
            return InventoryQuery.INSTANCE.create(UUIDPool.INSTANCE.getUUID(bundle.getString("folderId")), bundle.getString("containsString"), bundle.getBoolean("includeFolders"), bundle.getBoolean("includeItems"), bundle.getBoolean("newestFirst"), bundle.getInt("assetType", -1));
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public InventoryQuery[] newArray(int size) {
            return new InventoryQuery[size];
        }
    };

    @JvmStatic
    public static final InventoryQuery create(UUID uuid, String str, boolean z, boolean z2, boolean z3, int i) {
        return INSTANCE.create(uuid, str, z, z2, z3, i);
    }

    @JvmStatic
    public static final InventoryQuery create(UUID uuid, String str, boolean z, boolean z2, boolean z3, SLAssetType sLAssetType) {
        return INSTANCE.create(uuid, str, z, z2, z3, sLAssetType);
    }

    @JvmStatic
    public static final InventoryQuery findFolderWithType(UUID uuid, int i) {
        return INSTANCE.findFolderWithType(uuid, i);
    }

    /* JADX INFO: renamed from: assetType */
    public abstract int getAssetType();

    /* JADX INFO: renamed from: containsString */
    public abstract String getContainsString();

    /* JADX INFO: renamed from: folderId */
    public abstract UUID getFolderId();

    /* JADX INFO: renamed from: folderType */
    public abstract int getFolderType();

    /* JADX INFO: renamed from: includeFolders */
    public abstract boolean getIncludeFolders();

    /* JADX INFO: renamed from: includeItems */
    public abstract boolean getIncludeItems();

    /* JADX INFO: renamed from: newestFirst */
    public abstract boolean getNewestFirst();

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    public final InventoryEntryList query(SLInventoryEntry parentEntry, InventoryDB inventoryDB) {
        Intrinsics.checkNotNullParameter(inventoryDB, "inventoryDB");
        ArrayList conditions = new ArrayList();
        ArrayList args = new ArrayList();
        if (parentEntry != null) {
            conditions.add("parent_id = ?");
            args.add(String.valueOf(parentEntry.get_id()));
        }
        String search = getContainsString();
        if (!Strings.isNullOrEmpty(search)) {
            conditions.add("name LIKE ?");
            args.add('%' + search + '%');
        }
        if (getIncludeFolders() && !getIncludeItems()) {
            StringCompanionObject stringCompanionObject = StringCompanionObject.INSTANCE;
            String str = String.format("(isFolder OR (invType == %d AND assetType == %d))", Arrays.copyOf(new Object[]{8, Integer.valueOf(SLAssetType.AT_LINK_FOLDER.getTypeCode())}, 2));
            Intrinsics.checkNotNullExpressionValue(str, "format(...)");
            conditions.add(str);
        } else if (getIncludeItems() && !getIncludeFolders()) {
            StringCompanionObject stringCompanionObject2 = StringCompanionObject.INSTANCE;
            String str2 = String.format("(NOT (isFolder OR (invType == %d AND assetType == %d)))", Arrays.copyOf(new Object[]{8, Integer.valueOf(SLAssetType.AT_LINK_FOLDER.getTypeCode())}, 2));
            Intrinsics.checkNotNullExpressionValue(str2, "format(...)");
            conditions.add(str2);
        }
        if (getFolderType() != -1) {
            conditions.add("(typeDefault = ?)");
            args.add(String.valueOf(getFolderType()));
            conditions.add("isFolder");
        }
        if (getAssetType() != -1) {
            StringCompanionObject stringCompanionObject3 = StringCompanionObject.INSTANCE;
            String str3 = String.format("(isFolder OR assetType == %d)", Arrays.copyOf(new Object[]{Integer.valueOf(getAssetType())}, 1));
            Intrinsics.checkNotNullExpressionValue(str3, "format(...)");
            conditions.add(str3);
        }
        String orderBy = "isFolder DESC, (isFolder AND (typeDefault >= 0)) DESC, (assetType == 25) DESC, " + (getNewestFirst() ? "creationDate DESC, name" : "name, creationDate DESC");
        return new InventoryEntryList(parentEntry != null ? parentEntry.name : null, parentEntry, SLInventoryEntry.INSTANCE.query(inventoryDB.getDb(), Joiner.on(" AND ").join(conditions), (String[]) Iterables.toArray(args, String.class), orderBy));
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int flags) {
        Intrinsics.checkNotNullParameter(parcel, "parcel");
        Bundle bundle = new Bundle();
        UUID id = getFolderId();
        if (id != null) {
            bundle.putString("folderId", id.toString());
        }
        bundle.putString("containsString", getContainsString());
        bundle.putBoolean("includeFolders", getIncludeFolders());
        bundle.putBoolean("includeItems", getIncludeItems());
        bundle.putBoolean("newestFirst", getNewestFirst());
        bundle.putInt("assetType", getAssetType());
        parcel.writeBundle(bundle);
    }

    /* JADX INFO: compiled from: InventoryQuery.kt */
    @Metadata(d1 = {"\u0000:\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0003\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J>\u0010\t\u001a\u00020\u00072\b\u0010\n\u001a\u0004\u0018\u00010\u000b2\b\u0010\f\u001a\u0004\u0018\u00010\r2\u0006\u0010\u000e\u001a\u00020\u000f2\u0006\u0010\u0010\u001a\u00020\u000f2\u0006\u0010\u0011\u001a\u00020\u000f2\b\u0010\u0012\u001a\u0004\u0018\u00010\u0013H\u0007J<\u0010\t\u001a\u00020\u00072\b\u0010\n\u001a\u0004\u0018\u00010\u000b2\b\u0010\f\u001a\u0004\u0018\u00010\r2\u0006\u0010\u000e\u001a\u00020\u000f2\u0006\u0010\u0010\u001a\u00020\u000f2\u0006\u0010\u0011\u001a\u00020\u000f2\u0006\u0010\u0012\u001a\u00020\u0004H\u0007J\u001a\u0010\u0014\u001a\u00020\u00072\b\u0010\n\u001a\u0004\u0018\u00010\u000b2\u0006\u0010\u0015\u001a\u00020\u0004H\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u0016\u0010\u0005\u001a\b\u0012\u0004\u0012\u00020\u00070\u00068\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000¨\u0006\u0016"}, d2 = {"Lcom/lumiyaviewer/lumiya/orm/InventoryQuery$Companion;", "", "()V", "ASSET_TYPE_ANY", "", "CREATOR", "Landroid/os/Parcelable$Creator;", "Lcom/lumiyaviewer/lumiya/orm/InventoryQuery;", "FOLDER_TYPE_ANY", "create", "uuid", "Ljava/util/UUID;", "str", "", "includeFolders", "", "includeItems", "newestFirst", "assetType", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLAssetType;", "findFolderWithType", "folderType", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final InventoryQuery create(UUID uuid, String str, boolean includeFolders, boolean includeItems, boolean newestFirst, int assetType) {
            return new AutoValue_InventoryQuery(uuid, str, includeFolders, includeItems, newestFirst, -1, assetType);
        }

        @JvmStatic
        public final InventoryQuery create(UUID uuid, String str, boolean includeFolders, boolean includeItems, boolean newestFirst, SLAssetType assetType) {
            return new AutoValue_InventoryQuery(uuid, str, includeFolders, includeItems, newestFirst, -1, assetType != null ? assetType.getTypeCode() : -1);
        }

        @JvmStatic
        public final InventoryQuery findFolderWithType(UUID uuid, int folderType) {
            return new AutoValue_InventoryQuery(uuid, null, true, false, false, folderType, -1);
        }
    }
}
