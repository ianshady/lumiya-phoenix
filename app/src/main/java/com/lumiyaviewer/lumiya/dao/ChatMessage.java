package com.lumiyaviewer.lumiya.dao;

import com.lumiyaviewer.lumiya.ui.common.ChatterFragment;
import com.lumiyaviewer.lumiya.utils.Identifiable;
import java.util.Date;
import java.util.UUID;
import kotlin.Metadata;

/* JADX INFO: compiled from: ChatMessage.kt */
/* JADX INFO: loaded from: classes18.dex */
@Metadata(d1 = {"\u0000B\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0010\t\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0012\n\u0002\u0010\u0012\n\u0002\bV\n\u0002\u0010\u0002\n\u0000\u0018\u00002\b\u0012\u0004\u0012\u00020\u00020\u0001B\u0007\b\u0016¢\u0006\u0002\u0010\u0003B\u0011\b\u0016\u0012\b\u0010\u0004\u001a\u0004\u0018\u00010\u0002¢\u0006\u0002\u0010\u0005B«\u0002\b\u0016\u0012\b\u0010\u0004\u001a\u0004\u0018\u00010\u0002\u0012\u0006\u0010\u0006\u001a\u00020\u0002\u0012\b\u0010\u0007\u001a\u0004\u0018\u00010\b\u0012\u0006\u0010\t\u001a\u00020\n\u0012\b\u0010\u000b\u001a\u0004\u0018\u00010\b\u0012\b\u0010\f\u001a\u0004\u0018\u00010\r\u0012\b\u0010\u000e\u001a\u0004\u0018\u00010\u000f\u0012\b\u0010\u0010\u001a\u0004\u0018\u00010\n\u0012\b\u0010\u0011\u001a\u0004\u0018\u00010\u0012\u0012\b\u0010\u0013\u001a\u0004\u0018\u00010\u0012\u0012\b\u0010\u0014\u001a\u0004\u0018\u00010\u0012\u0012\u0006\u0010\u0015\u001a\u00020\n\u0012\b\u0010\u0016\u001a\u0004\u0018\u00010\n\u0012\b\u0010\u0017\u001a\u0004\u0018\u00010\n\u0012\b\u0010\u0018\u001a\u0004\u0018\u00010\u000f\u0012\b\u0010\u0019\u001a\u0004\u0018\u00010\u000f\u0012\b\u0010\u001a\u001a\u0004\u0018\u00010\u0012\u0012\b\u0010\u001b\u001a\u0004\u0018\u00010\n\u0012\b\u0010\u001c\u001a\u0004\u0018\u00010\n\u0012\b\u0010\u001d\u001a\u0004\u0018\u00010\n\u0012\b\u0010\u001e\u001a\u0004\u0018\u00010\n\u0012\b\u0010\u001f\u001a\u0004\u0018\u00010\r\u0012\b\u0010 \u001a\u0004\u0018\u00010\r\u0012\b\u0010!\u001a\u0004\u0018\u00010\u000f\u0012\b\u0010\"\u001a\u0004\u0018\u00010\u0012\u0012\b\u0010#\u001a\u0004\u0018\u00010\n\u0012\b\u0010$\u001a\u0004\u0018\u00010%\u0012\b\u0010&\u001a\u0004\u0018\u00010\u0012\u0012\b\u0010'\u001a\u0004\u0018\u00010\n\u0012\u0006\u0010(\u001a\u00020\r¢\u0006\u0002\u0010)J\r\u0010x\u001a\u00020\u0002H\u0016¢\u0006\u0002\u0010yJ\r\u0010z\u001a\u0004\u0018\u00010\u0002¢\u0006\u0002\u0010yJ\u0015\u0010{\u001a\u00020|2\b\u0010\u0004\u001a\u0004\u0018\u00010\u0002¢\u0006\u0002\u0010\u0005R\u001e\u0010 \u001a\u0004\u0018\u00010\rX\u0086\u000e¢\u0006\u0010\n\u0002\u0010.\u001a\u0004\b*\u0010+\"\u0004\b,\u0010-R\u001e\u0010\u001b\u001a\u0004\u0018\u00010\nX\u0086\u000e¢\u0006\u0010\n\u0002\u00103\u001a\u0004\b/\u00100\"\u0004\b1\u00102R\u001e\u0010\u001e\u001a\u0004\u0018\u00010\nX\u0086\u000e¢\u0006\u0010\n\u0002\u00103\u001a\u0004\b4\u00100\"\u0004\b5\u00102R\u001a\u0010\u0006\u001a\u00020\u0002X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b6\u00107\"\u0004\b8\u00109R\u001c\u0010$\u001a\u0004\u0018\u00010%X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b:\u0010;\"\u0004\b<\u0010=R\u001e\u0010\u001f\u001a\u0004\u0018\u00010\rX\u0086\u000e¢\u0006\u0010\n\u0002\u0010.\u001a\u0004\b>\u0010+\"\u0004\b?\u0010-R\u001c\u0010&\u001a\u0004\u0018\u00010\u0012X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b@\u0010A\"\u0004\bB\u0010CR\u001e\u0010\u0016\u001a\u0004\u0018\u00010\nX\u0086\u000e¢\u0006\u0010\n\u0002\u00103\u001a\u0004\bD\u00100\"\u0004\bE\u00102R\u0012\u0010\u0004\u001a\u0004\u0018\u00010\u0002X\u0082\u000e¢\u0006\u0004\n\u0002\u0010FR\u001e\u0010\f\u001a\u0004\u0018\u00010\rX\u0086\u000e¢\u0006\u0010\n\u0002\u0010.\u001a\u0004\b\f\u0010+\"\u0004\bG\u0010-R\u001c\u0010\u0019\u001a\u0004\u0018\u00010\u000fX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\bH\u0010I\"\u0004\bJ\u0010KR\u001c\u0010\u001a\u001a\u0004\u0018\u00010\u0012X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\bL\u0010A\"\u0004\bM\u0010CR\u001c\u0010\u0014\u001a\u0004\u0018\u00010\u0012X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\bN\u0010A\"\u0004\bO\u0010CR\u001a\u0010\u0015\u001a\u00020\nX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\bP\u0010Q\"\u0004\bR\u0010SR\u001e\u0010\u001d\u001a\u0004\u0018\u00010\nX\u0086\u000e¢\u0006\u0010\n\u0002\u00103\u001a\u0004\bT\u00100\"\u0004\bU\u00102R\u001c\u0010\"\u001a\u0004\u0018\u00010\u0012X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\bV\u0010A\"\u0004\bW\u0010CR\u001e\u0010\u0017\u001a\u0004\u0018\u00010\nX\u0086\u000e¢\u0006\u0010\n\u0002\u00103\u001a\u0004\bX\u00100\"\u0004\bY\u00102R\u001c\u0010\u000b\u001a\u0004\u0018\u00010\bX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\bZ\u0010[\"\u0004\b\\\u0010]R\u001e\u0010#\u001a\u0004\u0018\u00010\nX\u0086\u000e¢\u0006\u0010\n\u0002\u00103\u001a\u0004\b^\u00100\"\u0004\b_\u00102R\u001c\u0010\u0013\u001a\u0004\u0018\u00010\u0012X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b`\u0010A\"\u0004\ba\u0010CR\u001c\u0010\u0011\u001a\u0004\u0018\u00010\u0012X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\bb\u0010A\"\u0004\bc\u0010CR\u001e\u0010\u0010\u001a\u0004\u0018\u00010\nX\u0086\u000e¢\u0006\u0010\n\u0002\u00103\u001a\u0004\bd\u00100\"\u0004\be\u00102R\u001c\u0010\u000e\u001a\u0004\u0018\u00010\u000fX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\bf\u0010I\"\u0004\bg\u0010KR\u001c\u0010\u0018\u001a\u0004\u0018\u00010\u000fX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\bh\u0010I\"\u0004\bi\u0010KR\u001a\u0010(\u001a\u00020\rX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\bj\u0010k\"\u0004\bl\u0010mR\u001e\u0010'\u001a\u0004\u0018\u00010\nX\u0086\u000e¢\u0006\u0010\n\u0002\u00103\u001a\u0004\bn\u00100\"\u0004\bo\u00102R\u001c\u0010\u0007\u001a\u0004\u0018\u00010\bX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\bp\u0010[\"\u0004\bq\u0010]R\u001e\u0010\u001c\u001a\u0004\u0018\u00010\nX\u0086\u000e¢\u0006\u0010\n\u0002\u00103\u001a\u0004\br\u00100\"\u0004\bs\u00102R\u001c\u0010!\u001a\u0004\u0018\u00010\u000fX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\bt\u0010I\"\u0004\bu\u0010KR\u001a\u0010\t\u001a\u00020\nX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\bv\u0010Q\"\u0004\bw\u0010S¨\u0006}"}, d2 = {"Lcom/lumiyaviewer/lumiya/dao/ChatMessage;", "Lcom/lumiyaviewer/lumiya/utils/Identifiable;", "", "()V", "id", "(Ljava/lang/Long;)V", ChatterFragment.CHATTER_ID_KEY, "timestamp", "Ljava/util/Date;", "viewType", "", "origTimestamp", "isOffline", "", "senderUUID", "Ljava/util/UUID;", "senderType", "senderName", "", "senderLegacyName", "messageText", "messageType", "eventState", "origIMType", "sessionID", "itemID", "itemName", "assetType", "transactionAmount", "newBalance", "chatChannel", "dialogIgnored", "accepted", "userID", "objectName", "questionMask", "dialogButtons", "", "dialogSelectedOption", "textBoxButtonIndex", "syncedToGoogleDrive", "(Ljava/lang/Long;JLjava/util/Date;ILjava/util/Date;Ljava/lang/Boolean;Ljava/util/UUID;Ljava/lang/Integer;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;ILjava/lang/Integer;Ljava/lang/Integer;Ljava/util/UUID;Ljava/util/UUID;Ljava/lang/String;Ljava/lang/Integer;Ljava/lang/Integer;Ljava/lang/Integer;Ljava/lang/Integer;Ljava/lang/Boolean;Ljava/lang/Boolean;Ljava/util/UUID;Ljava/lang/String;Ljava/lang/Integer;[BLjava/lang/String;Ljava/lang/Integer;Z)V", "getAccepted", "()Ljava/lang/Boolean;", "setAccepted", "(Ljava/lang/Boolean;)V", "Ljava/lang/Boolean;", "getAssetType", "()Ljava/lang/Integer;", "setAssetType", "(Ljava/lang/Integer;)V", "Ljava/lang/Integer;", "getChatChannel", "setChatChannel", "getChatterID", "()J", "setChatterID", "(J)V", "getDialogButtons", "()[B", "setDialogButtons", "([B)V", "getDialogIgnored", "setDialogIgnored", "getDialogSelectedOption", "()Ljava/lang/String;", "setDialogSelectedOption", "(Ljava/lang/String;)V", "getEventState", "setEventState", "Ljava/lang/Long;", "setOffline", "getItemID", "()Ljava/util/UUID;", "setItemID", "(Ljava/util/UUID;)V", "getItemName", "setItemName", "getMessageText", "setMessageText", "getMessageType", "()I", "setMessageType", "(I)V", "getNewBalance", "setNewBalance", "getObjectName", "setObjectName", "getOrigIMType", "setOrigIMType", "getOrigTimestamp", "()Ljava/util/Date;", "setOrigTimestamp", "(Ljava/util/Date;)V", "getQuestionMask", "setQuestionMask", "getSenderLegacyName", "setSenderLegacyName", "getSenderName", "setSenderName", "getSenderType", "setSenderType", "getSenderUUID", "setSenderUUID", "getSessionID", "setSessionID", "getSyncedToGoogleDrive", "()Z", "setSyncedToGoogleDrive", "(Z)V", "getTextBoxButtonIndex", "setTextBoxButtonIndex", "getTimestamp", "setTimestamp", "getTransactionAmount", "setTransactionAmount", "getUserID", "setUserID", "getViewType", "setViewType", "getId", "()Ljava/lang/Long;", "getIdOrNull", "setId", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class ChatMessage implements Identifiable<Long> {
    private Boolean accepted;
    private Integer assetType;
    private Integer chatChannel;
    private long chatterID;
    private byte[] dialogButtons;
    private Boolean dialogIgnored;
    private String dialogSelectedOption;
    private Integer eventState;
    private Long id;
    private Boolean isOffline;
    private UUID itemID;
    private String itemName;
    private String messageText;
    private int messageType;
    private Integer newBalance;
    private String objectName;
    private Integer origIMType;
    private Date origTimestamp;
    private Integer questionMask;
    private String senderLegacyName;
    private String senderName;
    private Integer senderType;
    private UUID senderUUID;
    private UUID sessionID;
    private boolean syncedToGoogleDrive;
    private Integer textBoxButtonIndex;
    private Date timestamp;
    private Integer transactionAmount;
    private UUID userID;
    private int viewType;

    public final Boolean getAccepted() {
        return this.accepted;
    }

    public final void setAccepted(Boolean bool) {
        this.accepted = bool;
    }

    public final Integer getAssetType() {
        return this.assetType;
    }

    public final void setAssetType(Integer num) {
        this.assetType = num;
    }

    public final Integer getChatChannel() {
        return this.chatChannel;
    }

    public final void setChatChannel(Integer num) {
        this.chatChannel = num;
    }

    public final long getChatterID() {
        return this.chatterID;
    }

    public final void setChatterID(long j) {
        this.chatterID = j;
    }

    public final byte[] getDialogButtons() {
        return this.dialogButtons;
    }

    public final void setDialogButtons(byte[] bArr) {
        this.dialogButtons = bArr;
    }

    public final Boolean getDialogIgnored() {
        return this.dialogIgnored;
    }

    public final void setDialogIgnored(Boolean bool) {
        this.dialogIgnored = bool;
    }

    public final String getDialogSelectedOption() {
        return this.dialogSelectedOption;
    }

    public final void setDialogSelectedOption(String str) {
        this.dialogSelectedOption = str;
    }

    public final Integer getEventState() {
        return this.eventState;
    }

    public final void setEventState(Integer num) {
        this.eventState = num;
    }

    /* JADX INFO: renamed from: isOffline, reason: from getter */
    public final Boolean getIsOffline() {
        return this.isOffline;
    }

    public final void setOffline(Boolean bool) {
        this.isOffline = bool;
    }

    public final UUID getItemID() {
        return this.itemID;
    }

    public final void setItemID(UUID uuid) {
        this.itemID = uuid;
    }

    public final String getItemName() {
        return this.itemName;
    }

    public final void setItemName(String str) {
        this.itemName = str;
    }

    public final String getMessageText() {
        return this.messageText;
    }

    public final void setMessageText(String str) {
        this.messageText = str;
    }

    public final int getMessageType() {
        return this.messageType;
    }

    public final void setMessageType(int i) {
        this.messageType = i;
    }

    public final Integer getNewBalance() {
        return this.newBalance;
    }

    public final void setNewBalance(Integer num) {
        this.newBalance = num;
    }

    public final String getObjectName() {
        return this.objectName;
    }

    public final void setObjectName(String str) {
        this.objectName = str;
    }

    public final Integer getOrigIMType() {
        return this.origIMType;
    }

    public final void setOrigIMType(Integer num) {
        this.origIMType = num;
    }

    public final Date getOrigTimestamp() {
        return this.origTimestamp;
    }

    public final void setOrigTimestamp(Date date) {
        this.origTimestamp = date;
    }

    public final Integer getQuestionMask() {
        return this.questionMask;
    }

    public final void setQuestionMask(Integer num) {
        this.questionMask = num;
    }

    public final String getSenderLegacyName() {
        return this.senderLegacyName;
    }

    public final void setSenderLegacyName(String str) {
        this.senderLegacyName = str;
    }

    public final String getSenderName() {
        return this.senderName;
    }

    public final void setSenderName(String str) {
        this.senderName = str;
    }

    public final Integer getSenderType() {
        return this.senderType;
    }

    public final void setSenderType(Integer num) {
        this.senderType = num;
    }

    public final UUID getSenderUUID() {
        return this.senderUUID;
    }

    public final void setSenderUUID(UUID uuid) {
        this.senderUUID = uuid;
    }

    public final UUID getSessionID() {
        return this.sessionID;
    }

    public final void setSessionID(UUID uuid) {
        this.sessionID = uuid;
    }

    public final boolean getSyncedToGoogleDrive() {
        return this.syncedToGoogleDrive;
    }

    public final void setSyncedToGoogleDrive(boolean z) {
        this.syncedToGoogleDrive = z;
    }

    public final Integer getTextBoxButtonIndex() {
        return this.textBoxButtonIndex;
    }

    public final void setTextBoxButtonIndex(Integer num) {
        this.textBoxButtonIndex = num;
    }

    public final Date getTimestamp() {
        return this.timestamp;
    }

    public final void setTimestamp(Date date) {
        this.timestamp = date;
    }

    public final Integer getTransactionAmount() {
        return this.transactionAmount;
    }

    public final void setTransactionAmount(Integer num) {
        this.transactionAmount = num;
    }

    public final UUID getUserID() {
        return this.userID;
    }

    public final void setUserID(UUID uuid) {
        this.userID = uuid;
    }

    public final int getViewType() {
        return this.viewType;
    }

    public final void setViewType(int i) {
        this.viewType = i;
    }

    public ChatMessage() {
    }

    public ChatMessage(Long id) {
        this.id = id;
    }

    public ChatMessage(Long id, long chatterID, Date timestamp, int viewType, Date origTimestamp, Boolean isOffline, UUID senderUUID, Integer senderType, String senderName, String senderLegacyName, String messageText, int messageType, Integer eventState, Integer origIMType, UUID sessionID, UUID itemID, String itemName, Integer assetType, Integer transactionAmount, Integer newBalance, Integer chatChannel, Boolean dialogIgnored, Boolean accepted, UUID userID, String objectName, Integer questionMask, byte[] dialogButtons, String dialogSelectedOption, Integer textBoxButtonIndex, boolean syncedToGoogleDrive) {
        this.id = id;
        this.chatterID = chatterID;
        this.timestamp = timestamp;
        this.viewType = viewType;
        this.origTimestamp = origTimestamp;
        this.isOffline = isOffline;
        this.senderUUID = senderUUID;
        this.senderType = senderType;
        this.senderName = senderName;
        this.senderLegacyName = senderLegacyName;
        this.messageText = messageText;
        this.messageType = messageType;
        this.eventState = eventState;
        this.origIMType = origIMType;
        this.sessionID = sessionID;
        this.itemID = itemID;
        this.itemName = itemName;
        this.assetType = assetType;
        this.transactionAmount = transactionAmount;
        this.newBalance = newBalance;
        this.chatChannel = chatChannel;
        this.dialogIgnored = dialogIgnored;
        this.accepted = accepted;
        this.userID = userID;
        this.objectName = objectName;
        this.questionMask = questionMask;
        this.dialogButtons = dialogButtons;
        this.dialogSelectedOption = dialogSelectedOption;
        this.textBoxButtonIndex = textBoxButtonIndex;
        this.syncedToGoogleDrive = syncedToGoogleDrive;
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.lumiyaviewer.lumiya.utils.Identifiable
    public Long getId() {
        Long l = this.id;
        return Long.valueOf(l != null ? l.longValue() : 0L);
    }

    public final Long getIdOrNull() {
        return this.id;
    }

    public final void setId(Long id) {
        this.id = id;
    }
}
