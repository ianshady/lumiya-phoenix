package com.lumiyaviewer.lumiya.slproto.inventory;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;
import android.database.sqlite.SQLiteStatement;
import android.os.Parcel;
import android.os.Parcelable;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Table;
import com.lumiyaviewer.lumiya.orm.DBHandle;
import com.lumiyaviewer.lumiya.orm.DBObject;
import com.lumiyaviewer.lumiya.orm.InventoryEntryDBObject;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.slproto.assets.SLWearable;
import com.lumiyaviewer.lumiya.slproto.assets.SLWearableType;
import com.lumiyaviewer.lumiya.utils.SimpleStringParser;
import java.util.Objects;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SLInventoryEntry.kt */
/* JADX INFO: loaded from: classes17.dex */
@Metadata(d1 = {"\u0000x\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\t\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0002\b\u0005\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\b\u0016\u0018\u0000 -2\u00020\u0001:\u0001-B\u0007\b\u0016¢\u0006\u0002\u0010\u0002B\u000f\b\u0016\u0012\u0006\u0010\u0003\u001a\u00020\u0004¢\u0006\u0002\u0010\u0005B\u0017\b\u0016\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u0012\u0006\u0010\b\u001a\u00020\t¢\u0006\u0002\u0010\nB\u000f\b\u0012\u0012\u0006\u0010\u000b\u001a\u00020\f¢\u0006\u0002\u0010\rB\u0019\b\u0016\u0012\b\u0010\u000e\u001a\u0004\u0018\u00010\u000f\u0012\u0006\u0010\b\u001a\u00020\t¢\u0006\u0002\u0010\u0010J\u0006\u0010\u0011\u001a\u00020\u0012J\u0006\u0010\u0013\u001a\u00020\u0012J\u0006\u0010\u0014\u001a\u00020\u0015J\u0006\u0010\u0016\u001a\u00020\u0012J\u0006\u0010\u0017\u001a\u00020\u0012J\u0006\u0010\u0018\u001a\u00020\u0019J\u0006\u0010\u001a\u001a\u00020\u0019J\u0006\u0010\u001b\u001a\u00020\u0019J\u0006\u0010\u001c\u001a\u00020\u0019J\u0006\u0010\u001d\u001a\u00020\u0019J\u000e\u0010\u001e\u001a\u00020\u001f2\u0006\u0010\u0006\u001a\u00020\u0007J\u0018\u0010\u001e\u001a\u00020\u001f2\u0006\u0010 \u001a\u00020!2\u0006\u0010\"\u001a\u00020!H\u0016JB\u0010#\u001a\u0004\u0018\u00010$2\u0014\u0010%\u001a\u0010\u0012\u0004\u0012\u00020'\u0012\u0004\u0012\u00020\u0015\u0018\u00010&2\u001a\u0010(\u001a\u0016\u0012\u0004\u0012\u00020*\u0012\u0004\u0012\u00020'\u0012\u0004\u0012\u00020+\u0018\u00010)2\u0006\u0010,\u001a\u00020\u0019¨\u0006."}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryEntry;", "Lcom/lumiyaviewer/lumiya/orm/InventoryEntryDBObject;", "()V", "cursor", "Landroid/database/Cursor;", "(Landroid/database/Cursor;)V", "sQLiteDatabase", "Landroid/database/sqlite/SQLiteDatabase;", "j", "", "(Landroid/database/sqlite/SQLiteDatabase;J)V", "parcel", "Landroid/os/Parcel;", "(Landroid/os/Parcel;)V", "dBHandle", "Lcom/lumiyaviewer/lumiya/orm/DBHandle;", "(Lcom/lumiyaviewer/lumiya/orm/DBHandle;J)V", "getActionDescriptionResId", "", "getDrawableResource", "getReadableTextForLink", "", "getSubtypeDrawableResource", "getTypeDescriptionResId", "isAnimation", "", "isCopyable", "isFolderOrFolderLink", "isLink", "isWearable", "updateOrInsert", "", "sQLiteStatement", "Landroid/database/sqlite/SQLiteStatement;", "sQLiteStatement2", "whatIsItemWornOn", "", "immutableMap", "Lcom/google/common/collect/ImmutableMap;", "Ljava/util/UUID;", "table", "Lcom/google/common/collect/Table;", "Lcom/lumiyaviewer/lumiya/slproto/assets/SLWearableType;", "Lcom/lumiyaviewer/lumiya/slproto/assets/SLWearable;", "z", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SLInventoryEntry extends InventoryEntryDBObject {
    private static final String DELIM_ANY = " \t\n";
    private static final String DELIM_EOL = "\n";
    public static final int FT_ANIMATION = 20;
    public static final int FT_BASIC_ROOT = 52;
    public static final int FT_BODYPART = 13;
    public static final int FT_CALLINGCARD = 2;
    public static final int FT_CLOTHING = 5;
    public static final int FT_CURRENT_OUTFIT = 46;
    public static final int FT_ENSEMBLE_END = 45;
    public static final int FT_ENSEMBLE_START = 26;
    public static final int FT_FAVORITE = 23;
    public static final int FT_GESTURE = 21;
    public static final int FT_INBOX = 50;
    public static final int FT_LANDMARK = 3;
    public static final int FT_LOST_AND_FOUND = 16;
    public static final int FT_LSL_TEXT = 10;
    public static final int FT_MESH = 49;
    public static final int FT_MY_OUTFITS = 48;
    public static final int FT_NOTECARD = 7;
    public static final int FT_OBJECT = 6;
    public static final int FT_OUTBOX = 51;
    public static final int FT_OUTFIT = 47;
    public static final int FT_ROOT_INVENTORY = 8;
    public static final int FT_SNAPSHOT_CATEGORY = 15;
    public static final int FT_SOUND = 1;
    public static final int FT_TEXTURE = 0;
    public static final int FT_TRASH = 14;
    public static final int II_FLAGS_WEARABLES_MASK = 255;
    public static final int IT_ANIMATION = 19;
    public static final int IT_ATTACHMENT = 17;
    public static final int IT_BODYPART = 13;
    public static final int IT_CALLINGCARD = 2;
    public static final int IT_CATEGORY = 8;
    public static final int IT_CLOTHING = 5;
    public static final int IT_COUNT = 21;
    public static final int IT_GESTURE = 20;
    public static final int IT_LANDMARK = 3;
    public static final int IT_LOST_AND_FOUND = 16;
    public static final int IT_LSL = 10;
    public static final int IT_LSL_BYTECODE = 11;
    public static final int IT_NOTECARD = 7;
    public static final int IT_OBJECT = 6;
    public static final int IT_ROOT_CATEGORY = 9;
    public static final int IT_SCRIPT = 4;
    public static final int IT_SNAPSHOT = 15;
    public static final int IT_SOUND = 1;
    public static final int IT_TEXTURE = 0;
    public static final int IT_TEXTURE_TGA = 12;
    public static final int IT_TRASH = 14;
    public static final int IT_WEARABLE = 18;
    public static final int PERM_COPY = 32768;
    public static final int PERM_FULL = Integer.MAX_VALUE;
    public static final int PERM_MODIFY = 16384;
    public static final int PERM_TRANSFER = 8192;

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    public static final Parcelable.Creator<SLInventoryEntry> CREATOR = new Parcelable.Creator<SLInventoryEntry>() { // from class: com.lumiyaviewer.lumiya.slproto.inventory.SLInventoryEntry$Companion$CREATOR$1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public SLInventoryEntry createFromParcel(Parcel parcel) {
            Intrinsics.checkNotNullParameter(parcel, "parcel");
            return new SLInventoryEntry(parcel, (DefaultConstructorMarker) null);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public SLInventoryEntry[] newArray(int i) {
            return new SLInventoryEntry[i];
        }
    };

    public /* synthetic */ SLInventoryEntry(Parcel parcel, DefaultConstructorMarker defaultConstructorMarker) {
        this(parcel);
    }

    @JvmStatic
    public static final SLInventoryEntry find(SQLiteDatabase sQLiteDatabase, UUID uuid) {
        return INSTANCE.find(sQLiteDatabase, uuid);
    }

    @JvmStatic
    public static final SLInventoryEntry findOrCreate(SQLiteDatabase sQLiteDatabase, UUID uuid) throws DBObject.DatabaseBindingException {
        return INSTANCE.findOrCreate(sQLiteDatabase, uuid);
    }

    @JvmStatic
    public static final SLInventoryEntry findOrCreateForUpdate(SQLiteDatabase sQLiteDatabase, UUID uuid) throws DBObject.DatabaseBindingException {
        return INSTANCE.findOrCreateForUpdate(sQLiteDatabase, uuid);
    }

    @JvmStatic
    public static final SQLiteStatement getInsertStatement(SQLiteDatabase sQLiteDatabase) throws DBObject.DatabaseBindingException {
        return INSTANCE.getInsertStatement(sQLiteDatabase);
    }

    @JvmStatic
    public static final SQLiteStatement getUpdateStatement(SQLiteDatabase sQLiteDatabase) throws DBObject.DatabaseBindingException {
        return INSTANCE.getUpdateStatement(sQLiteDatabase);
    }

    @JvmStatic
    public static final SLInventoryEntry parseString(SimpleStringParser simpleStringParser) throws SimpleStringParser.StringParsingException {
        return INSTANCE.parseString(simpleStringParser);
    }

    @JvmStatic
    public static final Cursor query(SQLiteDatabase sQLiteDatabase, String str, String[] strArr, String str2) {
        return INSTANCE.query(sQLiteDatabase, str, strArr, str2);
    }

    @JvmStatic
    public static final Cursor query(DBHandle dBHandle, String str, String[] strArr, String str2) {
        return INSTANCE.query(dBHandle, str, strArr, str2);
    }

    public SLInventoryEntry() {
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public SLInventoryEntry(Cursor cursor) {
        super(cursor);
        Intrinsics.checkNotNullParameter(cursor, "cursor");
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public SLInventoryEntry(SQLiteDatabase sQLiteDatabase, long j) throws DBObject.DatabaseBindingException {
        super(sQLiteDatabase, j);
        Intrinsics.checkNotNullParameter(sQLiteDatabase, "sQLiteDatabase");
    }

    private SLInventoryEntry(Parcel parcel) {
        super(parcel);
    }

    /* JADX WARN: Illegal instructions before constructor call */
    public SLInventoryEntry(DBHandle dBHandle, long j) throws DBObject.DatabaseBindingException {
        super(Objects.requireNonNull(dBHandle != null ? dBHandle.getSqliteDB() : null), j);
    }

    public final int getActionDescriptionResId() {
        SLAssetType byType = SLAssetType.INSTANCE.getByType(this.assetType);
        if (byType != SLAssetType.AT_UNKNOWN) {
            return byType.getActionDescription();
        }
        switch (this.invType) {
            case 0:
            case 15:
                return this.assetType == SLAssetType.AT_TEXTURE.getTypeCode() ? R.string.asset_action_view : R.string.asset_action_rez;
            case 3:
                return R.string.asset_action_teleport;
            case 6:
                return R.string.asset_action_rez;
            case 7:
            case 10:
                return R.string.asset_action_edit;
            default:
                return -1;
        }
    }

    public final int getDrawableResource() {
        if (this.isFolder) {
            return R.drawable.inv_folder;
        }
        SLAssetType byType = SLAssetType.INSTANCE.getByType(this.assetType);
        if (!isLink() && byType != SLAssetType.AT_UNKNOWN) {
            return byType.getDrawableResource();
        }
        return INSTANCE.getDrawableResourceForType(this.invType);
    }

    public final String getReadableTextForLink() {
        return SLInventoryType.INSTANCE.getByType(this.invType).getReadableName() + ": " + this.name;
    }

    public final int getSubtypeDrawableResource() {
        if (!this.isFolder) {
            if (this.assetType == SLAssetType.AT_LINK.getTypeCode() || this.assetType == SLAssetType.AT_LINK_FOLDER.getTypeCode()) {
                return R.drawable.inv_link;
            }
            return -1;
        }
        switch (this.typeDefault) {
            case 0:
            case 15:
                return R.drawable.inv_image;
            case 1:
                return R.drawable.inv_sound;
            case 2:
                return R.drawable.inv_vcard;
            case 3:
            case 23:
                return R.drawable.inv_landmark;
            case 5:
            case 46:
            case 47:
            case 48:
                return R.drawable.inv_clothes;
            case 6:
            case 49:
                return R.drawable.inv_object;
            case 7:
                return R.drawable.inv_notecard;
            case 10:
                return R.drawable.inv_script;
            case 13:
                return R.drawable.inv_human;
            case 14:
                return R.drawable.inv_trash;
            case 16:
                return R.drawable.inv_recycle;
            case 20:
                return R.drawable.inv_animation;
            case 21:
                return R.drawable.inv_smile;
            default:
                return -1;
        }
    }

    public final int getTypeDescriptionResId() {
        SLAssetType byType = SLAssetType.INSTANCE.getByType(this.assetType);
        if (byType != SLAssetType.AT_UNKNOWN) {
            return byType.getTypeDescription();
        }
        switch (this.invType) {
            case 0:
                return R.string.asset_type_texture;
            case 1:
                return R.string.asset_type_sound;
            case 2:
                return R.string.asset_type_calling_card;
            case 3:
                return R.string.asset_type_landmark;
            case 4:
                return R.string.asset_type_script;
            case 5:
                return R.string.asset_type_clothing;
            case 6:
                return R.string.asset_type_object;
            case 7:
                return R.string.asset_type_notecard;
            case 8:
                return R.string.asset_type_folder;
            case 9:
                return R.string.asset_type_root_folder;
            case 10:
                return R.string.asset_type_lsl;
            case 11:
                return R.string.asset_type_lsl_bytecode;
            case 12:
                return R.string.asset_type_texture_tga;
            case 13:
                return R.string.asset_type_bodypart;
            case 14:
                return R.string.asset_type_trash;
            case 15:
                return R.string.asset_type_snapshot;
            case 16:
                return R.string.asset_type_lost_and_found;
            case 17:
                return R.string.asset_type_attachment;
            case 18:
                return R.string.asset_type_wearable;
            case 19:
                return R.string.asset_type_animation;
            case 20:
                return R.string.asset_type_gesture;
            default:
                return R.string.asset_type_unknown;
        }
    }

    public final boolean isAnimation() {
        if (this.assetType == SLAssetType.AT_ANIMATION.getTypeCode()) {
            return true;
        }
        return this.assetType == SLAssetType.AT_LINK.getTypeCode() && this.invType == 19;
    }

    public final boolean isCopyable() {
        return ((this.ownerMask & this.baseMask) & 32768) != 0;
    }

    public final boolean isFolderOrFolderLink() {
        return this.isFolder || this.assetType == SLAssetType.AT_LINK_FOLDER.getTypeCode();
    }

    public final boolean isLink() {
        return this.assetType == SLAssetType.AT_LINK.getTypeCode() || this.assetType == SLAssetType.AT_LINK_FOLDER.getTypeCode();
    }

    public final boolean isWearable() {
        if (this.assetType == SLAssetType.AT_BODYPART.getTypeCode() || this.assetType == SLAssetType.AT_CLOTHING.getTypeCode()) {
            return true;
        }
        return this.assetType == SLAssetType.AT_LINK.getTypeCode() && this.invType == SLInventoryType.IT_WEARABLE.getTypeCode();
    }

    public final void updateOrInsert(SQLiteDatabase sQLiteDatabase) throws DBObject.DatabaseBindingException {
        Intrinsics.checkNotNullParameter(sQLiteDatabase, "sQLiteDatabase");
        UUID uuid = this.uuid;
        Intrinsics.checkNotNull(uuid);
        String string = Long.toString(uuid.getLeastSignificantBits());
        Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
        UUID uuid2 = this.uuid;
        Intrinsics.checkNotNull(uuid2);
        String string2 = Long.toString(uuid2.getMostSignificantBits());
        Intrinsics.checkNotNullExpressionValue(string2, "toString(...)");
        super.updateOrInsert(sQLiteDatabase, "uuid_low = ? AND uuid_high = ?", new String[]{string, string2});
    }

    @Override // com.lumiyaviewer.lumiya.orm.DBObject
    public void updateOrInsert(SQLiteStatement sQLiteStatement, SQLiteStatement sQLiteStatement2) throws DBObject.DatabaseBindingException {
        Intrinsics.checkNotNullParameter(sQLiteStatement, "sQLiteStatement");
        Intrinsics.checkNotNullParameter(sQLiteStatement2, "sQLiteStatement2");
        UUID uuid = this.uuid;
        Intrinsics.checkNotNull(uuid);
        sQLiteStatement.bindLong(19, uuid.getMostSignificantBits());
        UUID uuid2 = this.uuid;
        Intrinsics.checkNotNull(uuid2);
        sQLiteStatement.bindLong(20, uuid2.getLeastSignificantBits());
        super.updateOrInsert(sQLiteStatement, sQLiteStatement2);
    }

    public final Object whatIsItemWornOn(ImmutableMap<UUID, String> immutableMap, Table<SLWearableType, UUID, SLWearable> table, boolean z) {
        if (this.assetType == SLAssetType.AT_LINK.getTypeCode()) {
            if (this.invType == SLInventoryType.IT_WEARABLE.getTypeCode()) {
                if (table != null) {
                    for (Table.Cell<SLWearableType, UUID, SLWearable> cell : table.cellSet()) {
                        SLWearableType sLWearableType = cell.getRowKey();
                        UUID uuid = cell.getColumnKey();
                        if (sLWearableType != null && uuid != null && (!z || sLWearableType.isBodyPart())) {
                            if (Intrinsics.areEqual(uuid, this.assetUUID)) {
                                return sLWearableType;
                            }
                            SLWearable sLWearable = cell.getValue();
                            if (sLWearable != null && Intrinsics.areEqual(sLWearable.getItemID(), this.assetUUID)) {
                                return sLWearableType;
                            }
                        }
                    }
                    return null;
                }
                return null;
            }
            if (immutableMap != null && !z && immutableMap.containsKey(this.assetUUID)) {
                return true;
            }
            return null;
        }
        if (this.assetType == SLAssetType.AT_BODYPART.getTypeCode() || this.assetType == SLAssetType.AT_CLOTHING.getTypeCode()) {
            SLWearableType byCode = SLWearableType.INSTANCE.getByCode(this.flags & 255);
            if (byCode != null && table != null) {
                if ((!z || byCode.isBodyPart()) && table.contains(byCode, this.assetUUID)) {
                    return byCode;
                }
                return null;
            }
            return null;
        }
        if (immutableMap != null && !z) {
            if (immutableMap.containsKey(this.uuid) || immutableMap.containsKey(this.assetUUID)) {
                return true;
            }
            return null;
        }
        return null;
    }

    /* JADX INFO: compiled from: SLInventoryEntry.kt */
    @Metadata(d1 = {"\u0000b\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b5\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0011\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u001a\u0010>\u001a\u0004\u0018\u00010\u00052\u0006\u0010?\u001a\u00020@2\u0006\u0010A\u001a\u00020BH\u0007J\u001c\u0010C\u001a\u00020\u00052\b\u0010?\u001a\u0004\u0018\u00010@2\b\u0010A\u001a\u0004\u0018\u00010BH\u0007J\u001c\u0010D\u001a\u00020\u00052\b\u0010?\u001a\u0004\u0018\u00010@2\b\u0010A\u001a\u0004\u0018\u00010BH\u0007J\u0010\u0010E\u001a\u00020\n2\u0006\u0010F\u001a\u00020\nH\u0002J\u0012\u0010G\u001a\u00020H2\b\u0010?\u001a\u0004\u0018\u00010@H\u0007J\u0012\u0010I\u001a\u00020H2\b\u0010?\u001a\u0004\u0018\u00010@H\u0007J\u0018\u0010J\u001a\u00020K2\u0006\u0010L\u001a\u00020M2\u0006\u0010N\u001a\u00020\u0005H\u0002J\u0018\u0010O\u001a\u00020K2\u0006\u0010L\u001a\u00020M2\u0006\u0010N\u001a\u00020\u0005H\u0002J\u0010\u0010P\u001a\u00020\u00052\u0006\u0010L\u001a\u00020MH\u0007J=\u0010Q\u001a\u0004\u0018\u00010R2\b\u0010?\u001a\u0004\u0018\u00010@2\b\u0010S\u001a\u0004\u0018\u00010\u00072\u000e\u0010T\u001a\n\u0012\u0004\u0012\u00020\u0007\u0018\u00010U2\b\u0010V\u001a\u0004\u0018\u00010\u0007H\u0007¢\u0006\u0002\u0010WJ=\u0010Q\u001a\u0004\u0018\u00010R2\b\u0010X\u001a\u0004\u0018\u00010Y2\b\u0010S\u001a\u0004\u0018\u00010\u00072\u000e\u0010T\u001a\n\u0012\u0004\u0012\u00020\u0007\u0018\u00010U2\b\u0010V\u001a\u0004\u0018\u00010\u0007H\u0007¢\u0006\u0002\u0010ZR\u0016\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\u0007X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\nX\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\nX\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\nX\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\nX\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\nX\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\nX\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\nX\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0011\u001a\u00020\nX\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0012\u001a\u00020\nX\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0013\u001a\u00020\nX\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0014\u001a\u00020\nX\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0015\u001a\u00020\nX\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0016\u001a\u00020\nX\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0017\u001a\u00020\nX\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0018\u001a\u00020\nX\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0019\u001a\u00020\nX\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u001a\u001a\u00020\nX\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u001b\u001a\u00020\nX\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u001c\u001a\u00020\nX\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u001d\u001a\u00020\nX\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u001e\u001a\u00020\nX\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u001f\u001a\u00020\nX\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010 \u001a\u00020\nX\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010!\u001a\u00020\nX\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\"\u001a\u00020\nX\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010#\u001a\u00020\nX\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010$\u001a\u00020\nX\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010%\u001a\u00020\nX\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010&\u001a\u00020\nX\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010'\u001a\u00020\nX\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010(\u001a\u00020\nX\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010)\u001a\u00020\nX\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010*\u001a\u00020\nX\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010+\u001a\u00020\nX\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010,\u001a\u00020\nX\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010-\u001a\u00020\nX\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010.\u001a\u00020\nX\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010/\u001a\u00020\nX\u0086T¢\u0006\u0002\n\u0000R\u000e\u00100\u001a\u00020\nX\u0086T¢\u0006\u0002\n\u0000R\u000e\u00101\u001a\u00020\nX\u0086T¢\u0006\u0002\n\u0000R\u000e\u00102\u001a\u00020\nX\u0086T¢\u0006\u0002\n\u0000R\u000e\u00103\u001a\u00020\nX\u0086T¢\u0006\u0002\n\u0000R\u000e\u00104\u001a\u00020\nX\u0086T¢\u0006\u0002\n\u0000R\u000e\u00105\u001a\u00020\nX\u0086T¢\u0006\u0002\n\u0000R\u000e\u00106\u001a\u00020\nX\u0086T¢\u0006\u0002\n\u0000R\u000e\u00107\u001a\u00020\nX\u0086T¢\u0006\u0002\n\u0000R\u000e\u00108\u001a\u00020\nX\u0086T¢\u0006\u0002\n\u0000R\u000e\u00109\u001a\u00020\nX\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010:\u001a\u00020\nX\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010;\u001a\u00020\nX\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010<\u001a\u00020\nX\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010=\u001a\u00020\nX\u0086T¢\u0006\u0002\n\u0000¨\u0006["}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryEntry$Companion;", "", "()V", "CREATOR", "Landroid/os/Parcelable$Creator;", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryEntry;", "DELIM_ANY", "", "DELIM_EOL", "FT_ANIMATION", "", "FT_BASIC_ROOT", "FT_BODYPART", "FT_CALLINGCARD", "FT_CLOTHING", "FT_CURRENT_OUTFIT", "FT_ENSEMBLE_END", "FT_ENSEMBLE_START", "FT_FAVORITE", "FT_GESTURE", "FT_INBOX", "FT_LANDMARK", "FT_LOST_AND_FOUND", "FT_LSL_TEXT", "FT_MESH", "FT_MY_OUTFITS", "FT_NOTECARD", "FT_OBJECT", "FT_OUTBOX", "FT_OUTFIT", "FT_ROOT_INVENTORY", "FT_SNAPSHOT_CATEGORY", "FT_SOUND", "FT_TEXTURE", "FT_TRASH", "II_FLAGS_WEARABLES_MASK", "IT_ANIMATION", "IT_ATTACHMENT", "IT_BODYPART", "IT_CALLINGCARD", "IT_CATEGORY", "IT_CLOTHING", "IT_COUNT", "IT_GESTURE", "IT_LANDMARK", "IT_LOST_AND_FOUND", "IT_LSL", "IT_LSL_BYTECODE", "IT_NOTECARD", "IT_OBJECT", "IT_ROOT_CATEGORY", "IT_SCRIPT", "IT_SNAPSHOT", "IT_SOUND", "IT_TEXTURE", "IT_TEXTURE_TGA", "IT_TRASH", "IT_WEARABLE", "PERM_COPY", "PERM_FULL", "PERM_MODIFY", "PERM_TRANSFER", "find", "sQLiteDatabase", "Landroid/database/sqlite/SQLiteDatabase;", "uuid", "Ljava/util/UUID;", "findOrCreate", "findOrCreateForUpdate", "getDrawableResourceForType", "i", "getInsertStatement", "Landroid/database/sqlite/SQLiteStatement;", "getUpdateStatement", "parsePermissions", "", "simpleStringParser", "Lcom/lumiyaviewer/lumiya/utils/SimpleStringParser;", "sLInventoryEntry", "parseSaleInfo", "parseString", "query", "Landroid/database/Cursor;", "str", "strArr", "", "str2", "(Landroid/database/sqlite/SQLiteDatabase;Ljava/lang/String;[Ljava/lang/String;Ljava/lang/String;)Landroid/database/Cursor;", "dBHandle", "Lcom/lumiyaviewer/lumiya/orm/DBHandle;", "(Lcom/lumiyaviewer/lumiya/orm/DBHandle;Ljava/lang/String;[Ljava/lang/String;Ljava/lang/String;)Landroid/database/Cursor;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final SLInventoryEntry find(SQLiteDatabase sQLiteDatabase, UUID uuid) {
            Intrinsics.checkNotNullParameter(sQLiteDatabase, "sQLiteDatabase");
            Intrinsics.checkNotNullParameter(uuid, "uuid");
            try {
                String str = InventoryEntryDBObject.tableName;
                InventoryEntryDBObject.Companion companion = InventoryEntryDBObject.INSTANCE;
                Cursor query = sQLiteDatabase.query(str, InventoryEntryDBObject.getFieldNamesArray(), "uuid_low = ? AND uuid_high = ?", new String[]{Long.toString(uuid.getLeastSignificantBits()), Long.toString(uuid.getMostSignificantBits())}, null, null, null);
                if (!query.moveToFirst()) {
                    query.close();
                    return null;
                }
                Intrinsics.checkNotNull(query);
                SLInventoryEntry sLInventoryEntry = new SLInventoryEntry(query);
                query.close();
                return sLInventoryEntry;
            } catch (SQLiteException e) {
                e.printStackTrace();
                return null;
            }
        }

        @JvmStatic
        public final SLInventoryEntry findOrCreate(SQLiteDatabase sQLiteDatabase, UUID uuid) throws DBObject.DatabaseBindingException {
            if (sQLiteDatabase == null) {
                throw new DBObject.DatabaseBindingException(SLInventoryEntry.class, "database is null");
            }
            if (uuid == null) {
                throw new DBObject.DatabaseBindingException(SLInventoryEntry.class, "folderUUID is null");
            }
            String str = InventoryEntryDBObject.tableName;
            InventoryEntryDBObject.Companion companion = InventoryEntryDBObject.INSTANCE;
            Cursor query = sQLiteDatabase.query(str, InventoryEntryDBObject.getFieldNamesArray(), "uuid_low = ? AND uuid_high = ?", new String[]{Long.toString(uuid.getLeastSignificantBits()), Long.toString(uuid.getMostSignificantBits())}, null, null, null);
            if (query.moveToFirst()) {
                Intrinsics.checkNotNull(query);
                SLInventoryEntry sLInventoryEntry = new SLInventoryEntry(query);
                query.close();
                return sLInventoryEntry;
            }
            query.close();
            SLInventoryEntry sLInventoryEntry2 = new SLInventoryEntry();
            sLInventoryEntry2.uuid = uuid;
            return sLInventoryEntry2;
        }

        @JvmStatic
        public final SLInventoryEntry findOrCreateForUpdate(SQLiteDatabase sQLiteDatabase, UUID uuid) throws DBObject.DatabaseBindingException {
            if (sQLiteDatabase == null) {
                throw new DBObject.DatabaseBindingException(SLInventoryEntry.class, "database is null");
            }
            if (uuid == null) {
                throw new DBObject.DatabaseBindingException(SLInventoryEntry.class, "folderUUID is null");
            }
            Cursor query = sQLiteDatabase.query(InventoryEntryDBObject.tableName, new String[]{"_id"}, "uuid_low = ? AND uuid_high = ?", new String[]{Long.toString(uuid.getLeastSignificantBits()), Long.toString(uuid.getMostSignificantBits())}, null, null, null);
            if (!query.moveToFirst()) {
                query.close();
                SLInventoryEntry sLInventoryEntry = new SLInventoryEntry();
                sLInventoryEntry.uuid = uuid;
                return sLInventoryEntry;
            }
            SLInventoryEntry sLInventoryEntry2 = new SLInventoryEntry();
            sLInventoryEntry2._id = query.getLong(0);
            sLInventoryEntry2.uuid = uuid;
            query.close();
            return sLInventoryEntry2;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public final int getDrawableResourceForType(int i) {
            switch (i) {
                case 0:
                case 12:
                case 15:
                    return R.drawable.inv_image;
                case 1:
                    return R.drawable.inv_sound;
                case 2:
                    return R.drawable.inv_vcard;
                case 3:
                    return R.drawable.inv_landmark;
                case 4:
                case 10:
                case 11:
                    return R.drawable.inv_script;
                case 5:
                case 17:
                case 18:
                    return R.drawable.inv_clothes;
                case 6:
                    return R.drawable.inv_object;
                case 7:
                    return R.drawable.inv_notecard;
                case 8:
                case 9:
                    return R.drawable.inv_folder;
                case 13:
                    return R.drawable.inv_human;
                case 14:
                    return R.drawable.inv_trash;
                case 16:
                    return R.drawable.inv_recycle;
                case 19:
                    return R.drawable.inv_animation;
                case 20:
                    return R.drawable.inv_smile;
                default:
                    return -1;
            }
        }

        @JvmStatic
        public final SQLiteStatement getInsertStatement(SQLiteDatabase sQLiteDatabase) throws DBObject.DatabaseBindingException {
            if (sQLiteDatabase == null) {
                throw new DBObject.DatabaseBindingException("Database is closed");
            }
            if (!sQLiteDatabase.isOpen()) {
                throw new DBObject.DatabaseBindingException("Database is closed");
            }
            try {
                SQLiteStatement sQLiteStatementCompileStatement = sQLiteDatabase.compileStatement(InventoryEntryDBObject.insertQuery);
                Intrinsics.checkNotNullExpressionValue(sQLiteStatementCompileStatement, "compileStatement(...)");
                return sQLiteStatementCompileStatement;
            } catch (SQLiteException e) {
                String message = e.getMessage();
                if (message == null) {
                    message = "";
                }
                DBObject.DatabaseBindingException databaseBindingException = new DBObject.DatabaseBindingException(message);
                databaseBindingException.initCause(e);
                throw databaseBindingException;
            }
        }

        @JvmStatic
        public final SQLiteStatement getUpdateStatement(SQLiteDatabase sQLiteDatabase) throws DBObject.DatabaseBindingException {
            if (sQLiteDatabase == null) {
                throw new DBObject.DatabaseBindingException("Database is closed");
            }
            if (!sQLiteDatabase.isOpen()) {
                throw new DBObject.DatabaseBindingException("Database is closed");
            }
            try {
                SQLiteStatement sQLiteStatementCompileStatement = sQLiteDatabase.compileStatement("UPDATE Entries SET parent_id=?,uuid_high=?,uuid_low=?,parentUUID_high=?,parentUUID_low=?,name=?,isFolder=?,typeDefault=?,version=?,sessionID_high=?,sessionID_low=?,fetchFailed=?,description=?,flags=?,invType=?,assetType=?,creationDate=?,_blobField=? WHERE uuid_high = ? AND uuid_low = ?");
                Intrinsics.checkNotNullExpressionValue(sQLiteStatementCompileStatement, "compileStatement(...)");
                return sQLiteStatementCompileStatement;
            } catch (SQLiteException e) {
                String message = e.getMessage();
                if (message == null) {
                    message = "";
                }
                DBObject.DatabaseBindingException databaseBindingException = new DBObject.DatabaseBindingException(message);
                databaseBindingException.initCause(e);
                throw databaseBindingException;
            }
        }

        /* JADX WARN: Failed to restore switch over string. Please report as a decompilation issue */
        private final void parsePermissions(SimpleStringParser simpleStringParser, SLInventoryEntry sLInventoryEntry) throws SimpleStringParser.StringParsingException {
            simpleStringParser.expectToken("{", SLInventoryEntry.DELIM_EOL);
            while (true) {
                String nextToken = simpleStringParser.nextToken(SLInventoryEntry.DELIM_ANY);
                if (!Intrinsics.areEqual(nextToken, "}")) {
                    switch (nextToken.hashCode()) {
                        case -2044672592:
                            if (!nextToken.equals("last_owner_id")) {
                                simpleStringParser.nextToken(SLInventoryEntry.DELIM_EOL);
                            } else {
                                sLInventoryEntry.lastOwnerUUID = UUID.fromString(simpleStringParser.nextToken(SLInventoryEntry.DELIM_EOL));
                            }
                            break;
                        case -1816636518:
                            if (!nextToken.equals("base_mask")) {
                                simpleStringParser.nextToken(SLInventoryEntry.DELIM_EOL);
                            } else {
                                sLInventoryEntry.baseMask = simpleStringParser.getHexToken(SLInventoryEntry.DELIM_EOL);
                            }
                            break;
                        case -1204664000:
                            if (!nextToken.equals("everyone_mask")) {
                                simpleStringParser.nextToken(SLInventoryEntry.DELIM_EOL);
                            } else {
                                sLInventoryEntry.everyoneMask = simpleStringParser.getHexToken(SLInventoryEntry.DELIM_EOL);
                            }
                            break;
                        case 506361563:
                            if (!nextToken.equals("group_id")) {
                                simpleStringParser.nextToken(SLInventoryEntry.DELIM_EOL);
                            } else {
                                sLInventoryEntry.groupUUID = UUID.fromString(simpleStringParser.nextToken(SLInventoryEntry.DELIM_EOL));
                            }
                            break;
                        case 557090040:
                            if (!nextToken.equals("owner_mask")) {
                                simpleStringParser.nextToken(SLInventoryEntry.DELIM_EOL);
                            } else {
                                sLInventoryEntry.ownerMask = simpleStringParser.getHexToken(SLInventoryEntry.DELIM_EOL);
                            }
                            break;
                        case 1282277548:
                            if (!nextToken.equals("group_mask")) {
                                simpleStringParser.nextToken(SLInventoryEntry.DELIM_EOL);
                            } else {
                                sLInventoryEntry.groupMask = simpleStringParser.getHexToken(SLInventoryEntry.DELIM_EOL);
                            }
                            break;
                        case 1379332622:
                            if (!nextToken.equals("creator_id")) {
                                simpleStringParser.nextToken(SLInventoryEntry.DELIM_EOL);
                            } else {
                                sLInventoryEntry.creatorUUID = UUID.fromString(simpleStringParser.nextToken(SLInventoryEntry.DELIM_EOL));
                            }
                            break;
                        case 1663147559:
                            if (!nextToken.equals("owner_id")) {
                                simpleStringParser.nextToken(SLInventoryEntry.DELIM_EOL);
                            } else {
                                sLInventoryEntry.ownerUUID = UUID.fromString(simpleStringParser.nextToken(SLInventoryEntry.DELIM_EOL));
                            }
                            break;
                        case 1690634692:
                            if (!nextToken.equals("next_owner_mask")) {
                                simpleStringParser.nextToken(SLInventoryEntry.DELIM_EOL);
                            } else {
                                sLInventoryEntry.nextOwnerMask = simpleStringParser.getHexToken(SLInventoryEntry.DELIM_EOL);
                            }
                            break;
                        default:
                            simpleStringParser.nextToken(SLInventoryEntry.DELIM_EOL);
                            break;
                    }
                } else {
                    return;
                }
            }
        }

        private final void parseSaleInfo(SimpleStringParser simpleStringParser, SLInventoryEntry sLInventoryEntry) throws SimpleStringParser.StringParsingException {
            simpleStringParser.expectToken("{", SLInventoryEntry.DELIM_EOL);
            while (true) {
                String nextToken = simpleStringParser.nextToken(SLInventoryEntry.DELIM_ANY);
                if (Intrinsics.areEqual(nextToken, "}")) {
                    return;
                }
                if (Intrinsics.areEqual(nextToken, "sale_type")) {
                    sLInventoryEntry.saleType = SLSaleType.INSTANCE.getByString(simpleStringParser.nextToken(SLInventoryEntry.DELIM_EOL)).getTypeCode();
                } else if (Intrinsics.areEqual(nextToken, "sale_price")) {
                    sLInventoryEntry.salePrice = simpleStringParser.getIntToken(SLInventoryEntry.DELIM_EOL);
                } else {
                    simpleStringParser.nextToken(SLInventoryEntry.DELIM_EOL);
                }
            }
        }

        /* JADX WARN: Failed to restore switch over string. Please report as a decompilation issue */
        @JvmStatic
        public final SLInventoryEntry parseString(SimpleStringParser simpleStringParser) throws SimpleStringParser.StringParsingException {
            Intrinsics.checkNotNullParameter(simpleStringParser, "simpleStringParser");
            SLInventoryEntry sLInventoryEntry = new SLInventoryEntry();
            simpleStringParser.expectToken("{", SLInventoryEntry.DELIM_EOL);
            while (true) {
                String nextToken = simpleStringParser.nextToken(SLInventoryEntry.DELIM_ANY);
                if (Intrinsics.areEqual(nextToken, "}")) {
                    return sLInventoryEntry;
                }
                switch (nextToken.hashCode()) {
                    case -373202742:
                        if (!nextToken.equals("asset_id")) {
                            simpleStringParser.nextToken(SLInventoryEntry.DELIM_EOL);
                        } else {
                            sLInventoryEntry.assetUUID = UUID.fromString(simpleStringParser.nextToken(SLInventoryEntry.DELIM_EOL));
                        }
                        break;
                    case -101289562:
                        if (!nextToken.equals("sale_info")) {
                            simpleStringParser.nextToken(SLInventoryEntry.DELIM_EOL);
                        } else {
                            simpleStringParser.nextToken(SLInventoryEntry.DELIM_EOL);
                            parseSaleInfo(simpleStringParser, sLInventoryEntry);
                        }
                        break;
                    case 3079825:
                        if (!nextToken.equals("desc")) {
                            simpleStringParser.nextToken(SLInventoryEntry.DELIM_EOL);
                        } else {
                            sLInventoryEntry.description = simpleStringParser.getPipeTerminatedString(SLInventoryEntry.DELIM_EOL);
                        }
                        break;
                    case 3373707:
                        if (!nextToken.equals("name")) {
                            simpleStringParser.nextToken(SLInventoryEntry.DELIM_EOL);
                        } else {
                            sLInventoryEntry.name = simpleStringParser.getPipeTerminatedString(SLInventoryEntry.DELIM_EOL);
                        }
                        break;
                    case 3575610:
                        if (!nextToken.equals("type")) {
                            simpleStringParser.nextToken(SLInventoryEntry.DELIM_EOL);
                        } else {
                            sLInventoryEntry.assetType = SLAssetType.INSTANCE.getByString(simpleStringParser.nextToken(SLInventoryEntry.DELIM_EOL)).getTypeCode();
                        }
                        break;
                    case 97513095:
                        if (!nextToken.equals("flags")) {
                            simpleStringParser.nextToken(SLInventoryEntry.DELIM_EOL);
                        } else {
                            sLInventoryEntry.flags = simpleStringParser.getHexToken(SLInventoryEntry.DELIM_EOL);
                        }
                        break;
                    case 622198472:
                        if (!nextToken.equals("inv_type")) {
                            simpleStringParser.nextToken(SLInventoryEntry.DELIM_EOL);
                        } else {
                            sLInventoryEntry.invType = SLInventoryType.INSTANCE.getByString(simpleStringParser.nextToken(SLInventoryEntry.DELIM_EOL)).getTypeCode();
                        }
                        break;
                    case 1133704324:
                        if (!nextToken.equals("permissions")) {
                            simpleStringParser.nextToken(SLInventoryEntry.DELIM_EOL);
                        } else {
                            simpleStringParser.nextToken(SLInventoryEntry.DELIM_EOL);
                            parsePermissions(simpleStringParser, sLInventoryEntry);
                        }
                        break;
                    case 1931848974:
                        if (!nextToken.equals("creation_date")) {
                            simpleStringParser.nextToken(SLInventoryEntry.DELIM_EOL);
                        } else {
                            sLInventoryEntry.creationDate = simpleStringParser.getIntToken(SLInventoryEntry.DELIM_EOL);
                        }
                        break;
                    case 2070327504:
                        if (!nextToken.equals("parent_id")) {
                            simpleStringParser.nextToken(SLInventoryEntry.DELIM_EOL);
                        } else {
                            sLInventoryEntry.parentUUID = UUID.fromString(simpleStringParser.nextToken(SLInventoryEntry.DELIM_EOL));
                        }
                        break;
                    case 2116204999:
                        if (!nextToken.equals("item_id")) {
                            simpleStringParser.nextToken(SLInventoryEntry.DELIM_EOL);
                        } else {
                            sLInventoryEntry.uuid = UUID.fromString(simpleStringParser.nextToken(SLInventoryEntry.DELIM_EOL));
                        }
                        break;
                    default:
                        simpleStringParser.nextToken(SLInventoryEntry.DELIM_EOL);
                        break;
                }
            }
        }

        @JvmStatic
        public final Cursor query(SQLiteDatabase sQLiteDatabase, String str, String[] strArr, String str2) {
            if (sQLiteDatabase == null) {
                return null;
            }
            try {
                return InventoryEntryDBObject.INSTANCE.query(sQLiteDatabase, str, strArr, str2);
            } catch (DBObject.DatabaseBindingException e) {
                e.printStackTrace();
                return null;
            }
        }

        @JvmStatic
        public final Cursor query(DBHandle dBHandle, String str, String[] strArr, String str2) {
            if (dBHandle == null) {
                return null;
            }
            try {
                return InventoryEntryDBObject.INSTANCE.query(dBHandle, str, strArr, str2);
            } catch (DBObject.DatabaseBindingException e) {
                e.printStackTrace();
                return null;
            }
        }
    }
}
