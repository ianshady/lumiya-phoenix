package com.lumiyaviewer.lumiya.dao;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteStatement;
import androidx.constraintlayout.core.motion.utils.TypedValues;
import com.lumiyaviewer.lumiya.ui.common.ChatterFragment;
import de.greenrobot.dao.AbstractDao;
import de.greenrobot.dao.Property;
import de.greenrobot.dao.internal.DaoConfig;
import java.util.Date;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ChatMessageDao.kt */
/* JADX INFO: loaded from: classes18.dex */
@Metadata(d1 = {"\u0000F\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0010\t\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\b\u0018\u0000 \u001d2\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00030\u0001:\u0002\u001d\u001eB\u000f\b\u0016\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006B\u0017\b\u0016\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0007\u001a\u00020\b¢\u0006\u0002\u0010\tJ\u0018\u0010\n\u001a\u00020\u000b2\u0006\u0010\f\u001a\u00020\r2\u0006\u0010\u000e\u001a\u00020\u0002H\u0014J\u0019\u0010\u000f\u001a\u0004\u0018\u00010\u00032\b\u0010\u000e\u001a\u0004\u0018\u00010\u0002H\u0014¢\u0006\u0002\u0010\u0010J\b\u0010\u0011\u001a\u00020\u0012H\u0014J \u0010\u0013\u001a\u00020\u000b2\u0006\u0010\u0014\u001a\u00020\u00152\u0006\u0010\u000e\u001a\u00020\u00022\u0006\u0010\u0016\u001a\u00020\u0017H\u0016J\u0018\u0010\u0013\u001a\u00020\u00022\u0006\u0010\u0014\u001a\u00020\u00152\u0006\u0010\u0016\u001a\u00020\u0017H\u0016J\u001f\u0010\u0018\u001a\u0004\u0018\u00010\u00032\u0006\u0010\u0014\u001a\u00020\u00152\u0006\u0010\u0016\u001a\u00020\u0017H\u0014¢\u0006\u0002\u0010\u0019J\u001d\u0010\u001a\u001a\u00020\u00032\u0006\u0010\u000e\u001a\u00020\u00022\u0006\u0010\u001b\u001a\u00020\u0003H\u0014¢\u0006\u0002\u0010\u001c¨\u0006\u001f"}, d2 = {"Lcom/lumiyaviewer/lumiya/dao/ChatMessageDao;", "Lde/greenrobot/dao/AbstractDao;", "Lcom/lumiyaviewer/lumiya/dao/ChatMessage;", "", "daoConfig", "Lde/greenrobot/dao/internal/DaoConfig;", "(Lde/greenrobot/dao/internal/DaoConfig;)V", "daoSession", "Lcom/lumiyaviewer/lumiya/dao/DaoSession;", "(Lde/greenrobot/dao/internal/DaoConfig;Lcom/lumiyaviewer/lumiya/dao/DaoSession;)V", "bindValues", "", "sqLiteStatement", "Landroid/database/sqlite/SQLiteStatement;", "chatMessage", "getKey", "(Lcom/lumiyaviewer/lumiya/dao/ChatMessage;)Ljava/lang/Long;", "isEntityUpdateable", "", "readEntity", "cursor", "Landroid/database/Cursor;", TypedValues.CycleType.S_WAVE_OFFSET, "", "readKey", "(Landroid/database/Cursor;I)Ljava/lang/Long;", "updateKeyAfterInsert", "rowId", "(Lcom/lumiyaviewer/lumiya/dao/ChatMessage;J)Ljava/lang/Long;", "Companion", "Properties", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class ChatMessageDao extends AbstractDao<ChatMessage, Long> {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    public static final String TABLENAME = "CHAT_MESSAGE";

    @JvmStatic
    public static final void createTable(SQLiteDatabase sQLiteDatabase, boolean z) {
        INSTANCE.createTable(sQLiteDatabase, z);
    }

    @JvmStatic
    public static final void dropTable(SQLiteDatabase sQLiteDatabase, boolean z) {
        INSTANCE.dropTable(sQLiteDatabase, z);
    }

    /* JADX INFO: compiled from: ChatMessageDao.kt */
    @Metadata(d1 = {"\u0000\u0014\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u001e\bÆ\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002R\u0010\u0010\u0003\u001a\u00020\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0005\u001a\u00020\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0006\u001a\u00020\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0007\u001a\u00020\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\b\u001a\u00020\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\t\u001a\u00020\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\n\u001a\u00020\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u000b\u001a\u00020\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\f\u001a\u00020\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\r\u001a\u00020\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u000e\u001a\u00020\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u000f\u001a\u00020\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0010\u001a\u00020\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0011\u001a\u00020\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0012\u001a\u00020\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0013\u001a\u00020\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0014\u001a\u00020\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0015\u001a\u00020\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0016\u001a\u00020\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0017\u001a\u00020\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0018\u001a\u00020\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0019\u001a\u00020\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u001a\u001a\u00020\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u001b\u001a\u00020\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u001c\u001a\u00020\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u001d\u001a\u00020\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u001e\u001a\u00020\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u001f\u001a\u00020\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010 \u001a\u00020\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010!\u001a\u00020\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\""}, d2 = {"Lcom/lumiyaviewer/lumiya/dao/ChatMessageDao$Properties;", "", "()V", "Accepted", "Lde/greenrobot/dao/Property;", "AssetType", "ChatChannel", "ChatterID", "DialogButtons", "DialogIgnored", "DialogSelectedOption", "EventState", "Id", "IsOffline", "ItemID", "ItemName", "MessageText", "MessageType", "NewBalance", "ObjectName", "OrigIMType", "OrigTimestamp", "QuestionMask", "SenderLegacyName", "SenderName", "SenderType", "SenderUUID", "SessionID", "SyncedToGoogleDrive", "TextBoxButtonIndex", "Timestamp", "TransactionAmount", "UserID", "ViewType", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Properties {
        public static final Properties INSTANCE = new Properties();
        public static final Property Id = new Property(0, Long.class, "id", true, "_id");
        public static final Property ChatterID = new Property(1, Long.TYPE, ChatterFragment.CHATTER_ID_KEY, false, "CHATTER_ID");
        public static final Property Timestamp = new Property(2, Date.class, "timestamp", false, "TIMESTAMP");
        public static final Property ViewType = new Property(3, Integer.TYPE, "viewType", false, "VIEW_TYPE");
        public static final Property OrigTimestamp = new Property(4, Date.class, "origTimestamp", false, "ORIG_TIMESTAMP");
        public static final Property IsOffline = new Property(5, Boolean.class, "isOffline", false, "IS_OFFLINE");
        public static final Property SenderUUID = new Property(6, UUID.class, "senderUUID", false, "SENDER_UUID");
        public static final Property SenderType = new Property(7, Integer.class, "senderType", false, "SENDER_TYPE");
        public static final Property SenderName = new Property(8, String.class, "senderName", false, "SENDER_NAME");
        public static final Property SenderLegacyName = new Property(9, String.class, "senderLegacyName", false, "SENDER_LEGACY_NAME");
        public static final Property MessageText = new Property(10, String.class, "messageText", false, "MESSAGE_TEXT");
        public static final Property MessageType = new Property(11, Integer.TYPE, "messageType", false, "MESSAGE_TYPE");
        public static final Property EventState = new Property(12, Integer.class, "eventState", false, "EVENT_STATE");
        public static final Property OrigIMType = new Property(13, Integer.class, "origIMType", false, "ORIG_IMTYPE");
        public static final Property SessionID = new Property(14, UUID.class, "sessionID", false, "SESSION_ID");
        public static final Property ItemID = new Property(15, UUID.class, "itemID", false, "ITEM_ID");
        public static final Property ItemName = new Property(16, String.class, "itemName", false, "ITEM_NAME");
        public static final Property AssetType = new Property(17, Integer.class, "assetType", false, "ASSET_TYPE");
        public static final Property TransactionAmount = new Property(18, Integer.class, "transactionAmount", false, "TRANSACTION_AMOUNT");
        public static final Property NewBalance = new Property(19, Integer.class, "newBalance", false, "NEW_BALANCE");
        public static final Property ChatChannel = new Property(20, Integer.class, "chatChannel", false, "CHAT_CHANNEL");
        public static final Property DialogIgnored = new Property(21, Boolean.class, "dialogIgnored", false, "DIALOG_IGNORED");
        public static final Property Accepted = new Property(22, Boolean.class, "accepted", false, "ACCEPTED");
        public static final Property UserID = new Property(23, UUID.class, "userID", false, "USER_ID");
        public static final Property ObjectName = new Property(24, String.class, "objectName", false, "OBJECT_NAME");
        public static final Property QuestionMask = new Property(25, Integer.class, "questionMask", false, "QUESTION_MASK");
        public static final Property DialogButtons = new Property(26, byte[].class, "dialogButtons", false, "DIALOG_BUTTONS");
        public static final Property DialogSelectedOption = new Property(27, String.class, "dialogSelectedOption", false, "DIALOG_SELECTED_OPTION");
        public static final Property TextBoxButtonIndex = new Property(28, Integer.class, "textBoxButtonIndex", false, "TEXT_BOX_BUTTON_INDEX");
        public static final Property SyncedToGoogleDrive = new Property(29, Boolean.TYPE, "syncedToGoogleDrive", false, "SYNCED_TO_GOOGLE_DRIVE");

        private Properties() {
        }
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public ChatMessageDao(DaoConfig daoConfig) {
        super(daoConfig);
        Intrinsics.checkNotNullParameter(daoConfig, "daoConfig");
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public ChatMessageDao(DaoConfig daoConfig, DaoSession daoSession) {
        super(daoConfig, daoSession);
        Intrinsics.checkNotNullParameter(daoConfig, "daoConfig");
        Intrinsics.checkNotNullParameter(daoSession, "daoSession");
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public void bindValues(SQLiteStatement sqLiteStatement, ChatMessage chatMessage) {
        Intrinsics.checkNotNullParameter(sqLiteStatement, "sqLiteStatement");
        Intrinsics.checkNotNullParameter(chatMessage, "chatMessage");
        sqLiteStatement.clearBindings();
        Long id = chatMessage.getIdOrNull();
        if (id != null) {
            sqLiteStatement.bindLong(1, id.longValue());
        }
        sqLiteStatement.bindLong(2, chatMessage.getChatterID());
        Date timestamp = chatMessage.getTimestamp();
        Intrinsics.checkNotNull(timestamp);
        sqLiteStatement.bindLong(3, timestamp.getTime());
        sqLiteStatement.bindLong(4, chatMessage.getViewType());
        Date origTimestamp = chatMessage.getOrigTimestamp();
        if (origTimestamp != null) {
            sqLiteStatement.bindLong(5, origTimestamp.getTime());
        }
        Boolean isOffline = chatMessage.getIsOffline();
        if (isOffline != null) {
            sqLiteStatement.bindLong(6, isOffline.booleanValue() ? 1L : 0L);
        }
        UUID senderUUID = chatMessage.getSenderUUID();
        if (senderUUID != null) {
            sqLiteStatement.bindString(7, senderUUID.toString());
        }
        Integer senderType = chatMessage.getSenderType();
        if (senderType != null) {
            sqLiteStatement.bindLong(8, senderType.intValue());
        }
        String senderName = chatMessage.getSenderName();
        if (senderName != null) {
            sqLiteStatement.bindString(9, senderName);
        }
        String senderLegacyName = chatMessage.getSenderLegacyName();
        if (senderLegacyName != null) {
            sqLiteStatement.bindString(10, senderLegacyName);
        }
        String messageText = chatMessage.getMessageText();
        if (messageText != null) {
            sqLiteStatement.bindString(11, messageText);
        }
        sqLiteStatement.bindLong(12, chatMessage.getMessageType());
        Integer eventState = chatMessage.getEventState();
        if (eventState != null) {
            sqLiteStatement.bindLong(13, eventState.intValue());
        }
        Integer origIMType = chatMessage.getOrigIMType();
        if (origIMType != null) {
            sqLiteStatement.bindLong(14, origIMType.intValue());
        }
        UUID sessionID = chatMessage.getSessionID();
        if (sessionID != null) {
            sqLiteStatement.bindString(15, sessionID.toString());
        }
        UUID itemID = chatMessage.getItemID();
        if (itemID != null) {
            sqLiteStatement.bindString(16, itemID.toString());
        }
        String itemName = chatMessage.getItemName();
        if (itemName != null) {
            sqLiteStatement.bindString(17, itemName);
        }
        Integer assetType = chatMessage.getAssetType();
        if (assetType != null) {
            sqLiteStatement.bindLong(18, assetType.intValue());
        }
        Integer transactionAmount = chatMessage.getTransactionAmount();
        if (transactionAmount != null) {
            sqLiteStatement.bindLong(19, transactionAmount.intValue());
        }
        Integer newBalance = chatMessage.getNewBalance();
        if (newBalance != null) {
            sqLiteStatement.bindLong(20, newBalance.intValue());
        }
        Integer chatChannel = chatMessage.getChatChannel();
        if (chatChannel != null) {
            sqLiteStatement.bindLong(21, chatChannel.intValue());
        }
        Boolean dialogIgnored = chatMessage.getDialogIgnored();
        if (dialogIgnored != null) {
            sqLiteStatement.bindLong(22, dialogIgnored.booleanValue() ? 1L : 0L);
        }
        Boolean accepted = chatMessage.getAccepted();
        if (accepted != null) {
            sqLiteStatement.bindLong(23, accepted.booleanValue() ? 1L : 0L);
        }
        UUID userID = chatMessage.getUserID();
        if (userID != null) {
            sqLiteStatement.bindString(24, userID.toString());
        }
        String objectName = chatMessage.getObjectName();
        if (objectName != null) {
            sqLiteStatement.bindString(25, objectName);
        }
        Integer questionMask = chatMessage.getQuestionMask();
        if (questionMask != null) {
            sqLiteStatement.bindLong(26, questionMask.intValue());
        }
        byte[] dialogButtons = chatMessage.getDialogButtons();
        if (dialogButtons != null) {
            sqLiteStatement.bindBlob(27, dialogButtons);
        }
        String dialogSelectedOption = chatMessage.getDialogSelectedOption();
        if (dialogSelectedOption != null) {
            sqLiteStatement.bindString(28, dialogSelectedOption);
        }
        Integer textBoxButtonIndex = chatMessage.getTextBoxButtonIndex();
        if (textBoxButtonIndex != null) {
            sqLiteStatement.bindLong(29, textBoxButtonIndex.intValue());
        }
        sqLiteStatement.bindLong(30, chatMessage.getSyncedToGoogleDrive() ? 1L : 0L);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public Long getKey(ChatMessage chatMessage) {
        if (chatMessage != null) {
            return chatMessage.getIdOrNull();
        }
        return null;
    }

    @Override // de.greenrobot.dao.AbstractDao
    protected boolean isEntityUpdateable() {
        return true;
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // de.greenrobot.dao.AbstractDao
    public ChatMessage readEntity(Cursor cursor, int offset) {
        Boolean isOffline;
        Boolean dialogIgnored;
        Boolean accepted;
        Intrinsics.checkNotNullParameter(cursor, "cursor");
        if (cursor.isNull(offset + 5)) {
            isOffline = null;
        } else {
            isOffline = Boolean.valueOf(cursor.getShort(offset + 5) != 0);
        }
        if (cursor.isNull(offset + 21)) {
            dialogIgnored = null;
        } else {
            dialogIgnored = Boolean.valueOf(cursor.getShort(offset + 21) != 0);
        }
        if (cursor.isNull(offset + 22)) {
            accepted = null;
        } else {
            accepted = Boolean.valueOf(cursor.getShort(offset + 22) != 0);
        }
        return new ChatMessage(cursor.isNull(offset + 0) ? null : Long.valueOf(cursor.getLong(offset + 0)), cursor.getLong(offset + 1), new Date(cursor.getLong(offset + 2)), cursor.getInt(offset + 3), cursor.isNull(offset + 4) ? null : new Date(cursor.getLong(offset + 4)), isOffline, cursor.isNull(offset + 6) ? null : UUID.fromString(cursor.getString(offset + 6)), cursor.isNull(offset + 7) ? null : Integer.valueOf(cursor.getInt(offset + 7)), cursor.isNull(offset + 8) ? null : cursor.getString(offset + 8), cursor.isNull(offset + 9) ? null : cursor.getString(offset + 9), cursor.isNull(offset + 10) ? null : cursor.getString(offset + 10), cursor.getInt(offset + 11), cursor.isNull(offset + 12) ? null : Integer.valueOf(cursor.getInt(offset + 12)), cursor.isNull(offset + 13) ? null : Integer.valueOf(cursor.getInt(offset + 13)), cursor.isNull(offset + 14) ? null : UUID.fromString(cursor.getString(offset + 14)), cursor.isNull(offset + 15) ? null : UUID.fromString(cursor.getString(offset + 15)), cursor.isNull(offset + 16) ? null : cursor.getString(offset + 16), cursor.isNull(offset + 17) ? null : Integer.valueOf(cursor.getInt(offset + 17)), cursor.isNull(offset + 18) ? null : Integer.valueOf(cursor.getInt(offset + 18)), cursor.isNull(offset + 19) ? null : Integer.valueOf(cursor.getInt(offset + 19)), cursor.isNull(offset + 20) ? null : Integer.valueOf(cursor.getInt(offset + 20)), dialogIgnored, accepted, cursor.isNull(offset + 23) ? null : UUID.fromString(cursor.getString(offset + 23)), cursor.isNull(offset + 24) ? null : cursor.getString(offset + 24), cursor.isNull(offset + 25) ? null : Integer.valueOf(cursor.getInt(offset + 25)), cursor.isNull(offset + 26) ? null : cursor.getBlob(offset + 26), cursor.isNull(offset + 27) ? null : cursor.getString(offset + 27), cursor.isNull(offset + 28) ? null : Integer.valueOf(cursor.getInt(offset + 28)), cursor.getShort(offset + 29) != 0);
    }

    @Override // de.greenrobot.dao.AbstractDao
    public void readEntity(Cursor cursor, ChatMessage chatMessage, int offset) {
        Boolean boolValueOf;
        Boolean boolValueOf2;
        Boolean boolValueOf3;
        Intrinsics.checkNotNullParameter(cursor, "cursor");
        Intrinsics.checkNotNullParameter(chatMessage, "chatMessage");
        chatMessage.setId(cursor.isNull(offset + 0) ? null : Long.valueOf(cursor.getLong(offset + 0)));
        chatMessage.setChatterID(cursor.getLong(offset + 1));
        chatMessage.setTimestamp(new Date(cursor.getLong(offset + 2)));
        chatMessage.setViewType(cursor.getInt(offset + 3));
        chatMessage.setOrigTimestamp(cursor.isNull(offset + 4) ? null : new Date(cursor.getLong(offset + 4)));
        if (cursor.isNull(offset + 5)) {
            boolValueOf = null;
        } else {
            boolValueOf = Boolean.valueOf(cursor.getShort(offset + 5) != 0);
        }
        chatMessage.setOffline(boolValueOf);
        chatMessage.setSenderUUID(cursor.isNull(offset + 6) ? null : UUID.fromString(cursor.getString(offset + 6)));
        chatMessage.setSenderType(cursor.isNull(offset + 7) ? null : Integer.valueOf(cursor.getInt(offset + 7)));
        chatMessage.setSenderName(cursor.isNull(offset + 8) ? null : cursor.getString(offset + 8));
        chatMessage.setSenderLegacyName(cursor.isNull(offset + 9) ? null : cursor.getString(offset + 9));
        chatMessage.setMessageText(cursor.isNull(offset + 10) ? null : cursor.getString(offset + 10));
        chatMessage.setMessageType(cursor.getInt(offset + 11));
        chatMessage.setEventState(cursor.isNull(offset + 12) ? null : Integer.valueOf(cursor.getInt(offset + 12)));
        chatMessage.setOrigIMType(cursor.isNull(offset + 13) ? null : Integer.valueOf(cursor.getInt(offset + 13)));
        chatMessage.setSessionID(cursor.isNull(offset + 14) ? null : UUID.fromString(cursor.getString(offset + 14)));
        chatMessage.setItemID(cursor.isNull(offset + 15) ? null : UUID.fromString(cursor.getString(offset + 15)));
        chatMessage.setItemName(cursor.isNull(offset + 16) ? null : cursor.getString(offset + 16));
        chatMessage.setAssetType(cursor.isNull(offset + 17) ? null : Integer.valueOf(cursor.getInt(offset + 17)));
        chatMessage.setTransactionAmount(cursor.isNull(offset + 18) ? null : Integer.valueOf(cursor.getInt(offset + 18)));
        chatMessage.setNewBalance(cursor.isNull(offset + 19) ? null : Integer.valueOf(cursor.getInt(offset + 19)));
        chatMessage.setChatChannel(cursor.isNull(offset + 20) ? null : Integer.valueOf(cursor.getInt(offset + 20)));
        if (cursor.isNull(offset + 21)) {
            boolValueOf2 = null;
        } else {
            boolValueOf2 = Boolean.valueOf(cursor.getShort(offset + 21) != 0);
        }
        chatMessage.setDialogIgnored(boolValueOf2);
        if (cursor.isNull(offset + 22)) {
            boolValueOf3 = null;
        } else {
            boolValueOf3 = Boolean.valueOf(cursor.getShort(offset + 22) != 0);
        }
        chatMessage.setAccepted(boolValueOf3);
        chatMessage.setUserID(cursor.isNull(offset + 23) ? null : UUID.fromString(cursor.getString(offset + 23)));
        chatMessage.setObjectName(cursor.isNull(offset + 24) ? null : cursor.getString(offset + 24));
        chatMessage.setQuestionMask(cursor.isNull(offset + 25) ? null : Integer.valueOf(cursor.getInt(offset + 25)));
        chatMessage.setDialogButtons(cursor.isNull(offset + 26) ? null : cursor.getBlob(offset + 26));
        chatMessage.setDialogSelectedOption(cursor.isNull(offset + 27) ? null : cursor.getString(offset + 27));
        chatMessage.setTextBoxButtonIndex(cursor.isNull(offset + 28) ? null : Integer.valueOf(cursor.getInt(offset + 28)));
        chatMessage.setSyncedToGoogleDrive(cursor.getShort(offset + 29) != 0);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Can't rename method to resolve collision */
    @Override // de.greenrobot.dao.AbstractDao
    public Long readKey(Cursor cursor, int offset) {
        Intrinsics.checkNotNullParameter(cursor, "cursor");
        if (cursor.isNull(offset + 0)) {
            return null;
        }
        return Long.valueOf(cursor.getLong(offset + 0));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public Long updateKeyAfterInsert(ChatMessage chatMessage, long rowId) {
        Intrinsics.checkNotNullParameter(chatMessage, "chatMessage");
        chatMessage.setId(Long.valueOf(rowId));
        return Long.valueOf(rowId);
    }

    /* JADX INFO: compiled from: ChatMessageDao.kt */
    @Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0003\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0018\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\nH\u0007J\u0018\u0010\u000b\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010\f\u001a\u00020\nH\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000¨\u0006\r"}, d2 = {"Lcom/lumiyaviewer/lumiya/dao/ChatMessageDao$Companion;", "", "()V", "TABLENAME", "", "createTable", "", "sqLiteDatabase", "Landroid/database/sqlite/SQLiteDatabase;", "ifNotExists", "", "dropTable", "ifExists", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final void createTable(SQLiteDatabase sqLiteDatabase, boolean ifNotExists) {
            Intrinsics.checkNotNullParameter(sqLiteDatabase, "sqLiteDatabase");
            String str = ifNotExists ? "IF NOT EXISTS " : "";
            sqLiteDatabase.execSQL("CREATE TABLE " + str + "'CHAT_MESSAGE' ('_id' INTEGER PRIMARY KEY ,'CHATTER_ID' INTEGER NOT NULL ,'TIMESTAMP' INTEGER NOT NULL ,'VIEW_TYPE' INTEGER NOT NULL ,'ORIG_TIMESTAMP' INTEGER,'IS_OFFLINE' INTEGER,'SENDER_UUID' TEXT,'SENDER_TYPE' INTEGER,'SENDER_NAME' TEXT,'SENDER_LEGACY_NAME' TEXT,'MESSAGE_TEXT' TEXT,'MESSAGE_TYPE' INTEGER NOT NULL ,'EVENT_STATE' INTEGER,'ORIG_IMTYPE' INTEGER,'SESSION_ID' TEXT,'ITEM_ID' TEXT,'ITEM_NAME' TEXT,'ASSET_TYPE' INTEGER,'TRANSACTION_AMOUNT' INTEGER,'NEW_BALANCE' INTEGER,'CHAT_CHANNEL' INTEGER,'DIALOG_IGNORED' INTEGER,'ACCEPTED' INTEGER,'USER_ID' TEXT,'OBJECT_NAME' TEXT,'QUESTION_MASK' INTEGER,'DIALOG_BUTTONS' BLOB,'DIALOG_SELECTED_OPTION' TEXT,'TEXT_BOX_BUTTON_INDEX' INTEGER,'SYNCED_TO_GOOGLE_DRIVE' INTEGER NOT NULL );");
            sqLiteDatabase.execSQL("CREATE INDEX " + str + "IDX_CHAT_MESSAGE_CHATTER_ID ON CHAT_MESSAGE (CHATTER_ID);");
            sqLiteDatabase.execSQL("CREATE INDEX " + str + "IDX_CHAT_MESSAGE__id_SYNCED_TO_GOOGLE_DRIVE ON CHAT_MESSAGE (_id,SYNCED_TO_GOOGLE_DRIVE);");
        }

        @JvmStatic
        public final void dropTable(SQLiteDatabase sqLiteDatabase, boolean ifExists) {
            Intrinsics.checkNotNullParameter(sqLiteDatabase, "sqLiteDatabase");
            String str = ifExists ? "IF EXISTS " : "";
            sqLiteDatabase.execSQL("DROP TABLE " + str + "'CHAT_MESSAGE'");
        }
    }
}
