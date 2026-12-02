package com.lumiyaviewer.lumiya.orm;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteStatement;
import android.os.Parcel;
import android.os.Parcelable;
import java.nio.ByteBuffer;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: InventoryEntryDBObject.kt */
/* JADX INFO: loaded from: classes8.dex */
@Metadata(d1 = {"\u0000h\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\t\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0005\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0014\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0011\n\u0002\b\u0006\b\u0016\u0018\u0000 <2\u00020\u00012\u00020\u0002:\u0001<B\u0007\b\u0016¢\u0006\u0002\u0010\u0003B\u000f\b\u0016\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006B\u0017\b\u0016\u0012\u0006\u0010\u0007\u001a\u00020\b\u0012\u0006\u0010\t\u001a\u00020\n¢\u0006\u0002\u0010\u000bB\u000f\b\u0014\u0012\u0006\u0010\f\u001a\u00020\r¢\u0006\u0002\u0010\u000eJ\u0010\u0010/\u001a\u0002002\u0006\u00101\u001a\u000202H\u0016J\b\u00103\u001a\u00020\u0012H\u0016J\b\u00104\u001a\u000205H\u0016J\u0013\u00106\u001a\b\u0012\u0004\u0012\u00020\u001807H\u0014¢\u0006\u0002\u00108J\b\u00109\u001a\u00020\u0018H\u0014J\u0010\u0010:\u001a\u0002002\u0006\u0010\u0004\u001a\u00020\u0005H\u0016J\u0018\u0010;\u001a\u0002002\u0006\u0010\f\u001a\u00020\r2\u0006\u0010\u001c\u001a\u00020\u0012H\u0016R\u0014\u0010\u000f\u001a\u0004\u0018\u00010\u00108\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0011\u001a\u00020\u00128\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0013\u001a\u0004\u0018\u00010\u00108\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0014\u001a\u00020\u00128\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0015\u001a\u00020\u00128\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0016\u001a\u0004\u0018\u00010\u00108\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0017\u001a\u0004\u0018\u00010\u00188\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0019\u001a\u00020\u00128\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u001a\u001a\u00020\u001b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u001c\u001a\u00020\u00128\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u001d\u001a\u00020\u00128\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u001e\u001a\u0004\u0018\u00010\u00108\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u001f\u001a\u00020\u00128\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010 \u001a\u00020\u001b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010!\u001a\u00020\u001b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\"\u001a\u0004\u0018\u00010\u00108\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010#\u001a\u0004\u0018\u00010\u00188\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010$\u001a\u00020\u00128\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010%\u001a\u00020\u00128\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010&\u001a\u0004\u0018\u00010\u00108\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010'\u001a\u0004\u0018\u00010\u00108\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010(\u001a\u00020\n8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010)\u001a\u00020\u00128\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010*\u001a\u00020\u00128\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010+\u001a\u0004\u0018\u00010\u00108\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010,\u001a\u00020\u00128\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010-\u001a\u0004\u0018\u00010\u00108\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010.\u001a\u00020\u00128\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006="}, d2 = {"Lcom/lumiyaviewer/lumiya/orm/InventoryEntryDBObject;", "Lcom/lumiyaviewer/lumiya/orm/DBObject;", "Landroid/os/Parcelable;", "()V", "cursor", "Landroid/database/Cursor;", "(Landroid/database/Cursor;)V", "sqLiteDatabase", "Landroid/database/sqlite/SQLiteDatabase;", "id", "", "(Landroid/database/sqlite/SQLiteDatabase;J)V", "parcel", "Landroid/os/Parcel;", "(Landroid/os/Parcel;)V", "agentUUID", "Ljava/util/UUID;", "assetType", "", "assetUUID", "baseMask", "creationDate", "creatorUUID", "description", "", "everyoneMask", "fetchFailed", "", "flags", "groupMask", "groupUUID", "invType", "isFolder", "isGroupOwned", "lastOwnerUUID", "name", "nextOwnerMask", "ownerMask", "ownerUUID", "parentUUID", "parent_id", "salePrice", "saleType", "sessionID", "typeDefault", "uuid", "version", "bindInsertOrUpdate", "", "sqLiteStatement", "Landroid/database/sqlite/SQLiteStatement;", "describeContents", "getContentValues", "Landroid/content/ContentValues;", "getFieldNames", "", "()[Ljava/lang/String;", "getTableName", "loadFromCursor", "writeToParcel", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class InventoryEntryDBObject extends DBObject implements Parcelable {
    private static final int BLOB_FIELD_SIZE = 125;
    public static final int insertUpdateParamCount = 18;
    public UUID agentUUID;
    public int assetType;
    public UUID assetUUID;
    public int baseMask;
    public int creationDate;
    public UUID creatorUUID;
    public String description;
    public int everyoneMask;
    public boolean fetchFailed;
    public int flags;
    public int groupMask;
    public UUID groupUUID;
    public int invType;
    public boolean isFolder;
    public boolean isGroupOwned;
    public UUID lastOwnerUUID;
    public String name;
    public int nextOwnerMask;
    public int ownerMask;
    public UUID ownerUUID;
    public UUID parentUUID;
    public long parent_id;
    public int salePrice;
    public int saleType;
    public UUID sessionID;
    public int typeDefault;
    public UUID uuid;
    public int version;

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    public static final String insertQuery = "INSERT INTO Entries (parent_id,uuid_high,uuid_low,parentUUID_high,parentUUID_low,name,isFolder,typeDefault,version,sessionID_high,sessionID_low,fetchFailed,description,flags,invType,assetType,creationDate,_blobField) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);";
    public static final String tableName = "Entries";
    public static final String updateQuery = "UPDATE Entries SET parent_id=?,uuid_high=?,uuid_low=?,parentUUID_high=?,parentUUID_low=?,name=?,isFolder=?,typeDefault=?,version=?,sessionID_high=?,sessionID_low=?,fetchFailed=?,description=?,flags=?,invType=?,assetType=?,creationDate=?,_blobField=?";
    private static final String[] fieldNames = {"_id", "parent_id", "uuid_high", "uuid_low", "parentUUID_high", "parentUUID_low", "name", "isFolder", "typeDefault", "version", "sessionID_high", "sessionID_low", "fetchFailed", "description", "flags", "invType", "assetType", "creationDate", "_blobField"};
    public static final Parcelable.Creator<InventoryEntryDBObject> CREATOR = new Parcelable.Creator<InventoryEntryDBObject>() { // from class: com.lumiyaviewer.lumiya.orm.InventoryEntryDBObject$Companion$CREATOR$1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public InventoryEntryDBObject createFromParcel(Parcel parcel) {
            Intrinsics.checkNotNullParameter(parcel, "parcel");
            return new InventoryEntryDBObject(parcel);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public InventoryEntryDBObject[] newArray(int size) {
            return new InventoryEntryDBObject[size];
        }
    };

    @JvmStatic
    public static final String[] getCreateTableStatements() {
        return INSTANCE.getCreateTableStatements();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static final String[] getFieldNamesArray() {
        return INSTANCE.getFieldNamesArray();
    }

    @JvmStatic
    public static Cursor query(SQLiteDatabase sQLiteDatabase, String str, String[] strArr, String str2) throws DBObject.DatabaseBindingException {
        return INSTANCE.query(sQLiteDatabase, str, strArr, str2);
    }

    @JvmStatic
    public static Cursor query(DBHandle dBHandle, String str, String[] strArr, String str2) throws DBObject.DatabaseBindingException {
        return INSTANCE.query(dBHandle, str, strArr, str2);
    }

    public InventoryEntryDBObject() {
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public InventoryEntryDBObject(Cursor cursor) {
        super(cursor);
        Intrinsics.checkNotNullParameter(cursor, "cursor");
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public InventoryEntryDBObject(SQLiteDatabase sqLiteDatabase, long id) throws DBObject.DatabaseBindingException {
        super(sqLiteDatabase, id);
        Intrinsics.checkNotNullParameter(sqLiteDatabase, "sqLiteDatabase");
    }

    protected InventoryEntryDBObject(Parcel parcel) {
        Intrinsics.checkNotNullParameter(parcel, "parcel");
        this._id = parcel.readLong();
        this.parent_id = parcel.readLong();
        this.uuid = new UUID(parcel.readLong(), parcel.readLong());
        this.agentUUID = new UUID(parcel.readLong(), parcel.readLong());
        this.parentUUID = new UUID(parcel.readLong(), parcel.readLong());
        this.name = parcel.readString();
        this.isFolder = parcel.readByte() != 0;
        this.typeDefault = parcel.readInt();
        this.version = parcel.readInt();
        this.sessionID = new UUID(parcel.readLong(), parcel.readLong());
        this.fetchFailed = parcel.readByte() != 0;
        this.description = parcel.readString();
        this.flags = parcel.readInt();
        this.invType = parcel.readInt();
        this.assetType = parcel.readInt();
        this.assetUUID = new UUID(parcel.readLong(), parcel.readLong());
        this.creationDate = parcel.readInt();
        this.creatorUUID = new UUID(parcel.readLong(), parcel.readLong());
        this.ownerUUID = new UUID(parcel.readLong(), parcel.readLong());
        this.groupUUID = new UUID(parcel.readLong(), parcel.readLong());
        this.lastOwnerUUID = new UUID(parcel.readLong(), parcel.readLong());
        this.isGroupOwned = parcel.readByte() != 0;
        this.baseMask = parcel.readInt();
        this.groupMask = parcel.readInt();
        this.ownerMask = parcel.readInt();
        this.nextOwnerMask = parcel.readInt();
        this.everyoneMask = parcel.readInt();
        this.saleType = parcel.readInt();
        this.salePrice = parcel.readInt();
    }

    @Override // com.lumiyaviewer.lumiya.orm.DBObject
    public void bindInsertOrUpdate(SQLiteStatement sqLiteStatement) {
        Intrinsics.checkNotNullParameter(sqLiteStatement, "sqLiteStatement");
        sqLiteStatement.bindLong(1, this.parent_id);
        if (this.uuid != null) {
            UUID uuid = this.uuid;
            Intrinsics.checkNotNull(uuid);
            sqLiteStatement.bindLong(2, uuid.getMostSignificantBits());
            UUID uuid2 = this.uuid;
            Intrinsics.checkNotNull(uuid2);
            sqLiteStatement.bindLong(3, uuid2.getLeastSignificantBits());
        } else {
            sqLiteStatement.bindLong(2, 0L);
            sqLiteStatement.bindLong(3, 0L);
        }
        if (this.parentUUID != null) {
            UUID uuid3 = this.parentUUID;
            Intrinsics.checkNotNull(uuid3);
            sqLiteStatement.bindLong(4, uuid3.getMostSignificantBits());
            UUID uuid4 = this.parentUUID;
            Intrinsics.checkNotNull(uuid4);
            sqLiteStatement.bindLong(5, uuid4.getLeastSignificantBits());
        } else {
            sqLiteStatement.bindLong(4, 0L);
            sqLiteStatement.bindLong(5, 0L);
        }
        if (this.name != null) {
            String str = this.name;
            Intrinsics.checkNotNull(str);
            sqLiteStatement.bindString(6, str);
        } else {
            sqLiteStatement.bindNull(6);
        }
        sqLiteStatement.bindLong(7, this.isFolder ? 1L : 0L);
        sqLiteStatement.bindLong(8, this.typeDefault);
        sqLiteStatement.bindLong(9, this.version);
        if (this.sessionID != null) {
            UUID uuid5 = this.sessionID;
            Intrinsics.checkNotNull(uuid5);
            sqLiteStatement.bindLong(10, uuid5.getMostSignificantBits());
            UUID uuid6 = this.sessionID;
            Intrinsics.checkNotNull(uuid6);
            sqLiteStatement.bindLong(11, uuid6.getLeastSignificantBits());
        } else {
            sqLiteStatement.bindLong(10, 0L);
            sqLiteStatement.bindLong(11, 0L);
        }
        sqLiteStatement.bindLong(12, this.fetchFailed ? 1L : 0L);
        if (this.description != null) {
            String str2 = this.description;
            Intrinsics.checkNotNull(str2);
            sqLiteStatement.bindString(13, str2);
        } else {
            sqLiteStatement.bindNull(13);
        }
        sqLiteStatement.bindLong(14, this.flags);
        sqLiteStatement.bindLong(15, this.invType);
        sqLiteStatement.bindLong(16, this.assetType);
        sqLiteStatement.bindLong(17, this.creationDate);
        ByteBuffer byteBufferWrap = ByteBuffer.wrap(new byte[125]);
        Companion companion = INSTANCE;
        Intrinsics.checkNotNull(byteBufferWrap);
        companion.putUuidToBuffer(byteBufferWrap, this.agentUUID);
        INSTANCE.putUuidToBuffer(byteBufferWrap, this.assetUUID);
        INSTANCE.putUuidToBuffer(byteBufferWrap, this.creatorUUID);
        INSTANCE.putUuidToBuffer(byteBufferWrap, this.ownerUUID);
        INSTANCE.putUuidToBuffer(byteBufferWrap, this.groupUUID);
        INSTANCE.putUuidToBuffer(byteBufferWrap, this.lastOwnerUUID);
        byteBufferWrap.put(this.isGroupOwned ? (byte) 1 : (byte) 0);
        byteBufferWrap.putInt(this.baseMask);
        byteBufferWrap.putInt(this.groupMask);
        byteBufferWrap.putInt(this.ownerMask);
        byteBufferWrap.putInt(this.nextOwnerMask);
        byteBufferWrap.putInt(this.everyoneMask);
        byteBufferWrap.putInt(this.saleType);
        byteBufferWrap.putInt(this.salePrice);
        sqLiteStatement.bindBlob(18, byteBufferWrap.array());
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // com.lumiyaviewer.lumiya.orm.DBObject
    public ContentValues getContentValues() {
        ContentValues contentValues = new ContentValues();
        contentValues.put("parent_id", Long.valueOf(this.parent_id));
        if (this.uuid != null) {
            UUID uuid = this.uuid;
            Intrinsics.checkNotNull(uuid);
            contentValues.put("uuid_high", Long.valueOf(uuid.getMostSignificantBits()));
            UUID uuid2 = this.uuid;
            Intrinsics.checkNotNull(uuid2);
            contentValues.put("uuid_low", Long.valueOf(uuid2.getLeastSignificantBits()));
        } else {
            contentValues.put("uuid_high", (Long) 0L);
            contentValues.put("uuid_low", (Long) 0L);
        }
        if (this.parentUUID != null) {
            UUID uuid3 = this.parentUUID;
            Intrinsics.checkNotNull(uuid3);
            contentValues.put("parentUUID_high", Long.valueOf(uuid3.getMostSignificantBits()));
            UUID uuid4 = this.parentUUID;
            Intrinsics.checkNotNull(uuid4);
            contentValues.put("parentUUID_low", Long.valueOf(uuid4.getLeastSignificantBits()));
        } else {
            contentValues.put("parentUUID_high", (Long) 0L);
            contentValues.put("parentUUID_low", (Long) 0L);
        }
        contentValues.put("name", this.name);
        contentValues.put("isFolder", Boolean.valueOf(this.isFolder));
        contentValues.put("typeDefault", Integer.valueOf(this.typeDefault));
        contentValues.put("version", Integer.valueOf(this.version));
        if (this.sessionID != null) {
            UUID uuid5 = this.sessionID;
            Intrinsics.checkNotNull(uuid5);
            contentValues.put("sessionID_high", Long.valueOf(uuid5.getMostSignificantBits()));
            UUID uuid6 = this.sessionID;
            Intrinsics.checkNotNull(uuid6);
            contentValues.put("sessionID_low", Long.valueOf(uuid6.getLeastSignificantBits()));
        } else {
            contentValues.put("sessionID_high", (Long) 0L);
            contentValues.put("sessionID_low", (Long) 0L);
        }
        contentValues.put("fetchFailed", Boolean.valueOf(this.fetchFailed));
        contentValues.put("description", this.description);
        contentValues.put("flags", Integer.valueOf(this.flags));
        contentValues.put("invType", Integer.valueOf(this.invType));
        contentValues.put("assetType", Integer.valueOf(this.assetType));
        contentValues.put("creationDate", Integer.valueOf(this.creationDate));
        ByteBuffer byteBufferWrap = ByteBuffer.wrap(new byte[125]);
        Companion companion = INSTANCE;
        Intrinsics.checkNotNull(byteBufferWrap);
        companion.putUuidToBuffer(byteBufferWrap, this.agentUUID);
        INSTANCE.putUuidToBuffer(byteBufferWrap, this.assetUUID);
        INSTANCE.putUuidToBuffer(byteBufferWrap, this.creatorUUID);
        INSTANCE.putUuidToBuffer(byteBufferWrap, this.ownerUUID);
        INSTANCE.putUuidToBuffer(byteBufferWrap, this.groupUUID);
        INSTANCE.putUuidToBuffer(byteBufferWrap, this.lastOwnerUUID);
        byteBufferWrap.put(this.isGroupOwned ? (byte) 1 : (byte) 0);
        byteBufferWrap.putInt(this.baseMask);
        byteBufferWrap.putInt(this.groupMask);
        byteBufferWrap.putInt(this.ownerMask);
        byteBufferWrap.putInt(this.nextOwnerMask);
        byteBufferWrap.putInt(this.everyoneMask);
        byteBufferWrap.putInt(this.saleType);
        byteBufferWrap.putInt(this.salePrice);
        contentValues.put("_blobField", byteBufferWrap.array());
        return contentValues;
    }

    @Override // com.lumiyaviewer.lumiya.orm.DBObject
    protected String[] getFieldNames() {
        return fieldNames;
    }

    @Override // com.lumiyaviewer.lumiya.orm.DBObject
    protected String getTableName() {
        return tableName;
    }

    @Override // com.lumiyaviewer.lumiya.orm.DBObject
    public void loadFromCursor(Cursor cursor) {
        boolean z;
        boolean z2;
        Intrinsics.checkNotNullParameter(cursor, "cursor");
        boolean z3 = false;
        this._id = cursor.getLong(0);
        this.parent_id = cursor.getLong(1);
        this.uuid = new UUID(cursor.getLong(2), cursor.getLong(3));
        this.parentUUID = new UUID(cursor.getLong(4), cursor.getLong(5));
        this.name = cursor.getString(6);
        if (cursor.getInt(7) == 0) {
            z = false;
        } else {
            z = true;
        }
        this.isFolder = z;
        this.typeDefault = cursor.getInt(8);
        this.version = cursor.getInt(9);
        this.sessionID = new UUID(cursor.getLong(10), cursor.getLong(11));
        if (cursor.getInt(12) == 0) {
            z2 = false;
        } else {
            z2 = true;
        }
        this.fetchFailed = z2;
        this.description = cursor.getString(13);
        this.flags = cursor.getInt(14);
        this.invType = cursor.getInt(15);
        this.assetType = cursor.getInt(16);
        this.creationDate = cursor.getInt(17);
        ByteBuffer wrap = ByteBuffer.wrap(cursor.getBlob(18));
        this.agentUUID = new UUID(wrap.getLong(), wrap.getLong());
        this.assetUUID = new UUID(wrap.getLong(), wrap.getLong());
        this.creatorUUID = new UUID(wrap.getLong(), wrap.getLong());
        this.ownerUUID = new UUID(wrap.getLong(), wrap.getLong());
        this.groupUUID = new UUID(wrap.getLong(), wrap.getLong());
        this.lastOwnerUUID = new UUID(wrap.getLong(), wrap.getLong());
        if (wrap.get() != 0) {
            z3 = true;
        }
        this.isGroupOwned = z3;
        this.baseMask = wrap.getInt();
        this.groupMask = wrap.getInt();
        this.ownerMask = wrap.getInt();
        this.nextOwnerMask = wrap.getInt();
        this.everyoneMask = wrap.getInt();
        this.saleType = wrap.getInt();
        this.salePrice = wrap.getInt();
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int flags) {
        Intrinsics.checkNotNullParameter(parcel, "parcel");
        parcel.writeLong(this._id);
        parcel.writeLong(this.parent_id);
        INSTANCE.writeUuidToParcel(parcel, this.uuid);
        INSTANCE.writeUuidToParcel(parcel, this.agentUUID);
        INSTANCE.writeUuidToParcel(parcel, this.parentUUID);
        parcel.writeString(this.name);
        parcel.writeByte(this.isFolder ? (byte) 1 : (byte) 0);
        parcel.writeInt(this.typeDefault);
        parcel.writeInt(this.version);
        INSTANCE.writeUuidToParcel(parcel, this.sessionID);
        parcel.writeByte(this.fetchFailed ? (byte) 1 : (byte) 0);
        parcel.writeString(this.description);
        parcel.writeInt(flags);
        parcel.writeInt(this.invType);
        parcel.writeInt(this.assetType);
        INSTANCE.writeUuidToParcel(parcel, this.assetUUID);
        parcel.writeInt(this.creationDate);
        INSTANCE.writeUuidToParcel(parcel, this.creatorUUID);
        INSTANCE.writeUuidToParcel(parcel, this.ownerUUID);
        INSTANCE.writeUuidToParcel(parcel, this.groupUUID);
        INSTANCE.writeUuidToParcel(parcel, this.lastOwnerUUID);
        parcel.writeByte(this.isGroupOwned ? (byte) 1 : (byte) 0);
        parcel.writeInt(this.baseMask);
        parcel.writeInt(this.groupMask);
        parcel.writeInt(this.ownerMask);
        parcel.writeInt(this.nextOwnerMask);
        parcel.writeInt(this.everyoneMask);
        parcel.writeInt(this.saleType);
        parcel.writeInt(this.salePrice);
    }

    /* JADX INFO: compiled from: InventoryEntryDBObject.kt */
    @Metadata(d1 = {"\u0000V\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0011\n\u0002\u0010\u000e\n\u0002\b\n\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0013\u0010\u0013\u001a\b\u0012\u0004\u0012\u00020\n0\tH\u0007¢\u0006\u0002\u0010\rJ\u001a\u0010\u0014\u001a\u00020\u00152\u0006\u0010\u0016\u001a\u00020\u00172\b\u0010\u0018\u001a\u0004\u0018\u00010\u0019H\u0002J;\u0010\u001a\u001a\u00020\u001b2\b\u0010\u001c\u001a\u0004\u0018\u00010\u001d2\b\u0010\u001e\u001a\u0004\u0018\u00010\n2\u000e\u0010\u001f\u001a\n\u0012\u0004\u0012\u00020\n\u0018\u00010\t2\b\u0010 \u001a\u0004\u0018\u00010\nH\u0007¢\u0006\u0002\u0010!J;\u0010\u001a\u001a\u00020\u001b2\b\u0010\"\u001a\u0004\u0018\u00010#2\b\u0010\u001e\u001a\u0004\u0018\u00010\n2\u000e\u0010\u001f\u001a\n\u0012\u0004\u0012\u00020\n\u0018\u00010\t2\b\u0010 \u001a\u0004\u0018\u00010\nH\u0007¢\u0006\u0002\u0010$J\u001a\u0010%\u001a\u00020\u00152\u0006\u0010&\u001a\u00020'2\b\u0010\u0018\u001a\u0004\u0018\u00010\u0019H\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u0016\u0010\u0005\u001a\b\u0012\u0004\u0012\u00020\u00070\u00068\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R$\u0010\b\u001a\b\u0012\u0004\u0012\u00020\n0\t8EX\u0085\u0004¢\u0006\u0010\n\u0002\u0010\u000e\u0012\u0004\b\u000b\u0010\u0002\u001a\u0004\b\f\u0010\rR\u0010\u0010\u000f\u001a\u00020\n8\u0006X\u0087D¢\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u0010\u0010\u0011\u001a\u00020\n8\u0006X\u0087D¢\u0006\u0002\n\u0000R\u0010\u0010\u0012\u001a\u00020\n8\u0006X\u0087D¢\u0006\u0002\n\u0000¨\u0006("}, d2 = {"Lcom/lumiyaviewer/lumiya/orm/InventoryEntryDBObject$Companion;", "", "()V", "BLOB_FIELD_SIZE", "", "CREATOR", "Landroid/os/Parcelable$Creator;", "Lcom/lumiyaviewer/lumiya/orm/InventoryEntryDBObject;", "fieldNames", "", "", "getFieldNamesArray$annotations", "getFieldNamesArray", "()[Ljava/lang/String;", "[Ljava/lang/String;", "insertQuery", "insertUpdateParamCount", "tableName", "updateQuery", "getCreateTableStatements", "putUuidToBuffer", "", "buffer", "Ljava/nio/ByteBuffer;", "uuid", "Ljava/util/UUID;", "query", "Landroid/database/Cursor;", "sqLiteDatabase", "Landroid/database/sqlite/SQLiteDatabase;", "str", "strArr", "str2", "(Landroid/database/sqlite/SQLiteDatabase;Ljava/lang/String;[Ljava/lang/String;Ljava/lang/String;)Landroid/database/Cursor;", "dbHandle", "Lcom/lumiyaviewer/lumiya/orm/DBHandle;", "(Lcom/lumiyaviewer/lumiya/orm/DBHandle;Ljava/lang/String;[Ljava/lang/String;Ljava/lang/String;)Landroid/database/Cursor;", "writeUuidToParcel", "parcel", "Landroid/os/Parcel;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        @JvmStatic
        protected static /* synthetic */ void getFieldNamesArray$annotations() {
        }

        private Companion() {
        }

        protected final String[] getFieldNamesArray() {
            return InventoryEntryDBObject.fieldNames;
        }

        @JvmStatic
        public final Cursor query(SQLiteDatabase sqLiteDatabase, String str, String[] strArr, String str2) throws DBObject.DatabaseBindingException {
            if (sqLiteDatabase == null) {
                throw new DBObject.DatabaseBindingException("Database not opened");
            }
            Cursor cursorQuery = sqLiteDatabase.query(InventoryEntryDBObject.tableName, InventoryEntryDBObject.getFieldNamesArray(), str, strArr, null, null, str2);
            Intrinsics.checkNotNullExpressionValue(cursorQuery, "query(...)");
            return cursorQuery;
        }

        @JvmStatic
        public final Cursor query(DBHandle dbHandle, String str, String[] strArr, String str2) throws DBObject.DatabaseBindingException {
            if (dbHandle == null) {
                throw new DBObject.DatabaseBindingException("Database not opened");
            }
            Cursor cursorQueryWithFactory = dbHandle.getSqliteDB().queryWithFactory(dbHandle, false, InventoryEntryDBObject.tableName, InventoryEntryDBObject.getFieldNamesArray(), str, strArr, null, null, str2, null);
            Intrinsics.checkNotNullExpressionValue(cursorQueryWithFactory, "queryWithFactory(...)");
            return cursorQueryWithFactory;
        }

        @JvmStatic
        public final String[] getCreateTableStatements() {
            return new String[]{"DROP TABLE IF EXISTS Entries;", "CREATE TABLE Entries (_id INTEGER PRIMARY KEY,parent_id BIGINT,uuid_high BIGINT,uuid_low BIGINT,parentUUID_high BIGINT,parentUUID_low BIGINT,name TEXT,isFolder BOOLEAN,typeDefault INTEGER,version INTEGER,sessionID_high BIGINT,sessionID_low BIGINT,fetchFailed BOOLEAN,description TEXT,flags INTEGER,invType INTEGER,assetType INTEGER,creationDate INTEGER,_blobField BLOB);", "CREATE INDEX Entries_parent_id ON Entries (parent_id);", "CREATE INDEX Entries_uuid ON Entries (uuid_high, uuid_low);"};
        }

        /* JADX INFO: Access modifiers changed from: private */
        public final void putUuidToBuffer(ByteBuffer buffer, UUID uuid) {
            if (uuid != null) {
                buffer.putLong(uuid.getMostSignificantBits());
                buffer.putLong(uuid.getLeastSignificantBits());
            } else {
                buffer.putLong(0L);
                buffer.putLong(0L);
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public final void writeUuidToParcel(Parcel parcel, UUID uuid) {
            if (uuid != null) {
                parcel.writeLong(uuid.getMostSignificantBits());
                parcel.writeLong(uuid.getLeastSignificantBits());
            } else {
                parcel.writeLong(0L);
                parcel.writeLong(0L);
            }
        }
    }
}
