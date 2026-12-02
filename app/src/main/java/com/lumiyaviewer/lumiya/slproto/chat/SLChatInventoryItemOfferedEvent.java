package com.lumiyaviewer.lumiya.slproto.chat;

import android.content.Context;
import com.lumiyaviewer.lumiya.dao.ChatMessage;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.SLMessage;
import com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent;
import com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatYesNoEvent;
import com.lumiyaviewer.lumiya.slproto.inventory.SLAssetType;
import com.lumiyaviewer.lumiya.slproto.inventory.SLInventory;
import com.lumiyaviewer.lumiya.slproto.messages.ImprovedInstantMessage;
import com.lumiyaviewer.lumiya.slproto.modules.SLModules;
import com.lumiyaviewer.lumiya.slproto.users.chatsrc.ChatMessageSource;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.inventory.InventoryActivity;
import com.lumiyaviewer.lumiya.ui.inventory.InventorySaveInfo;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SLChatInventoryItemOfferedEvent.kt */
/* JADX INFO: loaded from: classes12.dex */
@Metadata(d1 = {"\u0000d\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\b\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0005\b\u0016\u0018\u0000 .2\u00020\u0001:\u0001.B\u0017\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006B\u001f\b\u0016\u0012\u0006\u0010\u0007\u001a\u00020\b\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\t\u001a\u00020\n¢\u0006\u0002\u0010\u000bB;\b\u0016\u0012\u0006\u0010\u0007\u001a\u00020\b\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\t\u001a\u00020\n\u0012\b\u0010\f\u001a\u0004\u0018\u00010\r\u0012\b\u0010\u000e\u001a\u0004\u0018\u00010\u0005\u0012\u0006\u0010\u000f\u001a\u00020\u0010¢\u0006\u0002\u0010\u0011J\u0006\u0010\u0018\u001a\u00020\u0010J\b\u0010\u0019\u001a\u0004\u0018\u00010\u0005J\b\u0010\u001a\u001a\u0004\u0018\u00010\rJ\b\u0010\u001b\u001a\u00020\u001cH\u0014J\u0010\u0010\u001d\u001a\u00020\r2\u0006\u0010\u001e\u001a\u00020\u001fH\u0016J\u0010\u0010 \u001a\u00020\r2\u0006\u0010\u001e\u001a\u00020\u001fH\u0016J\u0010\u0010!\u001a\u00020\r2\u0006\u0010\u001e\u001a\u00020\u001fH\u0016J\u0018\u0010\"\u001a\u00020\r2\u0006\u0010\u001e\u001a\u00020\u001f2\u0006\u0010#\u001a\u00020$H\u0016J\u0010\u0010%\u001a\u00020\r2\u0006\u0010\u001e\u001a\u00020\u001fH\u0016J\u0010\u0010&\u001a\u00020\r2\u0006\u0010\u001e\u001a\u00020\u001fH\u0016J\u0010\u0010'\u001a\u00020(2\u0006\u0010#\u001a\u00020$H\u0014J\u0018\u0010)\u001a\u00020*2\u0006\u0010\u001e\u001a\u00020\u001f2\u0006\u0010#\u001a\u00020$H\u0016J \u0010+\u001a\u00020*2\u0006\u0010\u001e\u001a\u00020\u001f2\u0006\u0010#\u001a\u00020$2\b\u0010\u0004\u001a\u0004\u0018\u00010\u0005J\u0018\u0010,\u001a\u00020*2\u0006\u0010\u001e\u001a\u00020\u001f2\u0006\u0010#\u001a\u00020$H\u0016J\u0010\u0010-\u001a\u00020*2\u0006\u0010\u0002\u001a\u00020\u0003H\u0016R\u000e\u0010\u0012\u001a\u00020\u0010X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0013\u001a\u0004\u0018\u00010\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0014\u001a\u0004\u0018\u00010\rX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0015\u001a\u00020\u0016X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0017\u001a\u0004\u0018\u00010\u0005X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006/"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/chat/SLChatInventoryItemOfferedEvent;", "Lcom/lumiyaviewer/lumiya/slproto/chat/generic/SLChatYesNoEvent;", "chatMessage", "Lcom/lumiyaviewer/lumiya/dao/ChatMessage;", "uuid", "Ljava/util/UUID;", "(Lcom/lumiyaviewer/lumiya/dao/ChatMessage;Ljava/util/UUID;)V", "chatMessageSource", "Lcom/lumiyaviewer/lumiya/slproto/users/chatsrc/ChatMessageSource;", "improvedInstantMessage", "Lcom/lumiyaviewer/lumiya/slproto/messages/ImprovedInstantMessage;", "(Lcom/lumiyaviewer/lumiya/slproto/users/chatsrc/ChatMessageSource;Ljava/util/UUID;Lcom/lumiyaviewer/lumiya/slproto/messages/ImprovedInstantMessage;)V", "str", "", "uuid2", "sLAssetType", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLAssetType;", "(Lcom/lumiyaviewer/lumiya/slproto/users/chatsrc/ChatMessageSource;Ljava/util/UUID;Lcom/lumiyaviewer/lumiya/slproto/messages/ImprovedInstantMessage;Ljava/lang/String;Ljava/util/UUID;Lcom/lumiyaviewer/lumiya/slproto/inventory/SLAssetType;)V", "assetType", "itemID", "itemName", "origIMType", "", "sessionID", "getAssetType", "getItemID", "getItemName", "getMessageType", "Lcom/lumiyaviewer/lumiya/slproto/chat/generic/SLChatEvent$ChatMessageType;", "getNoButton", "context", "Landroid/content/Context;", "getNoMessage", "getQuestion", "getText", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "getYesButton", "getYesMessage", "isActionMessage", "", "onNoAction", "", "onOfferAccepted", "onYesAction", "serializeToDatabaseObject", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SLChatInventoryItemOfferedEvent extends SLChatYesNoEvent {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private final SLAssetType assetType;
    private final UUID itemID;
    private final String itemName;
    private final int origIMType;
    private final UUID sessionID;

    @JvmStatic
    protected static final SLAssetType extractAssetType(ImprovedInstantMessage improvedInstantMessage) {
        return INSTANCE.extractAssetType(improvedInstantMessage);
    }

    @JvmStatic
    protected static final UUID extractItemID(ImprovedInstantMessage improvedInstantMessage) {
        return INSTANCE.extractItemID(improvedInstantMessage);
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public SLChatInventoryItemOfferedEvent(ChatMessage chatMessage, UUID uuid) {
        super(chatMessage, uuid);
        Intrinsics.checkNotNullParameter(chatMessage, "chatMessage");
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        Integer origIMType = chatMessage.getOrigIMType();
        Intrinsics.checkNotNull(origIMType);
        this.origIMType = origIMType.intValue();
        this.sessionID = chatMessage.getSessionID();
        this.itemID = chatMessage.getItemID();
        this.itemName = chatMessage.getItemName();
        SLAssetType.Companion companion = SLAssetType.INSTANCE;
        Integer assetType = chatMessage.getAssetType();
        Intrinsics.checkNotNull(assetType);
        this.assetType = companion.getByType(assetType.intValue());
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public SLChatInventoryItemOfferedEvent(ChatMessageSource chatMessageSource, UUID uuid, ImprovedInstantMessage improvedInstantMessage) {
        super(chatMessageSource, uuid, improvedInstantMessage, SLMessage.INSTANCE.stringFromVariableUTF(improvedInstantMessage.MessageBlock_Field.Message));
        Intrinsics.checkNotNullParameter(chatMessageSource, "chatMessageSource");
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        Intrinsics.checkNotNullParameter(improvedInstantMessage, "improvedInstantMessage");
        this.itemName = SLMessage.INSTANCE.stringFromVariableUTF(improvedInstantMessage.MessageBlock_Field.Message);
        this.origIMType = improvedInstantMessage.MessageBlock_Field.Dialog;
        this.sessionID = improvedInstantMessage.MessageBlock_Field.ID;
        this.itemID = extractItemID(improvedInstantMessage);
        this.assetType = extractAssetType(improvedInstantMessage);
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public SLChatInventoryItemOfferedEvent(ChatMessageSource chatMessageSource, UUID uuid, ImprovedInstantMessage improvedInstantMessage, String str, UUID uuid2, SLAssetType sLAssetType) {
        super(chatMessageSource, uuid, improvedInstantMessage, str);
        Intrinsics.checkNotNullParameter(chatMessageSource, "chatMessageSource");
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        Intrinsics.checkNotNullParameter(improvedInstantMessage, "improvedInstantMessage");
        Intrinsics.checkNotNullParameter(sLAssetType, "sLAssetType");
        this.itemName = str;
        this.origIMType = improvedInstantMessage.MessageBlock_Field.Dialog;
        this.sessionID = improvedInstantMessage.MessageBlock_Field.ID;
        this.itemID = uuid2;
        this.assetType = sLAssetType;
    }

    public final SLAssetType getAssetType() {
        return this.assetType;
    }

    public final UUID getItemID() {
        return this.itemID;
    }

    public final String getItemName() {
        return this.itemName;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.chat.SLChatTextEvent, com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent
    protected SLChatEvent.ChatMessageType getMessageType() {
        return SLChatEvent.ChatMessageType.InventoryItemOffered;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatYesNoEvent
    public String getNoButton(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        String string = context.getString(R.string.inv_offer_no);
        Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
        return string;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatYesNoEvent
    public String getNoMessage(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        String string = context.getString(R.string.inv_offer_declined);
        Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
        return string;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatYesNoEvent
    public String getQuestion(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        String string = context.getString(R.string.inv_offer_question);
        Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
        return string;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.chat.SLChatTextEvent, com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent
    public String getText(Context context, UserManager userManager) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        String string = context.getString(R.string.chat_inventory_other_offer_format, this.itemName);
        Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
        return string;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatYesNoEvent
    public String getYesButton(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        String string = context.getString(R.string.inv_offer_yes);
        Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
        return string;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatYesNoEvent
    public String getYesMessage(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        String string = context.getString(R.string.inv_offer_accepted);
        Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
        return string;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.chat.SLChatTextEvent, com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent
    protected boolean isActionMessage(UserManager userManager) {
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        return true;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatYesNoEvent
    public void onNoAction(Context context, UserManager userManager) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        super.onNoAction(context, userManager);
        UUID sourceUUID = getSourceField().getUuid();
        SLAgentCircuit activeAgentCircuit = userManager.getActiveAgentCircuit();
        if (sourceUUID == null || activeAgentCircuit == null) {
            return;
        }
        int i = this.origIMType;
        UUID uuid = this.sessionID;
        Intrinsics.checkNotNull(uuid);
        activeAgentCircuit.AcceptInventoryOffer(i, false, sourceUUID, uuid, null);
        if (this.itemID != null) {
            SLModules modules = activeAgentCircuit.getModules();
            Intrinsics.checkNotNull(modules);
            modules.getInventory().DeleteInventoryItemRaw(this.itemID);
        }
    }

    public final void onOfferAccepted(Context context, UserManager userManager, UUID uuid) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        super.onYesAction(context, userManager);
        SLAgentCircuit activeAgentCircuit = userManager.getActiveAgentCircuit();
        if (activeAgentCircuit != null) {
            int i = this.origIMType;
            UUID sourceUUID = getSourceField().getUuid();
            Intrinsics.checkNotNull(sourceUUID);
            UUID uuid2 = this.sessionID;
            Intrinsics.checkNotNull(uuid2);
            activeAgentCircuit.AcceptInventoryOffer(i, true, sourceUUID, uuid2, uuid);
            if (this.itemID != null) {
                SLModules modules = activeAgentCircuit.getModules();
                Intrinsics.checkNotNull(modules);
                SLInventory inventory = modules.getInventory();
                UUID uuid3 = this.itemID;
                String str = this.itemName;
                Intrinsics.checkNotNull(uuid);
                inventory.MoveInventoryItemRaw(uuid3, str, uuid);
            }
        }
    }

    @Override // com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatYesNoEvent
    public void onYesAction(Context context, UserManager userManager) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        if (getDbMessage() != null) {
            InventoryActivity.Companion companion = InventoryActivity.INSTANCE;
            UUID agentUUID = getAgentUUIDField();
            InventorySaveInfo.InventorySaveType inventorySaveType = InventorySaveInfo.InventorySaveType.InventoryOffer;
            UUID uuid = this.itemID;
            String itemName = getItemName();
            if (itemName == null) {
                itemName = "";
            }
            context.startActivity(companion.makeSaveItemIntent(context, agentUUID, new InventorySaveInfo(inventorySaveType, uuid, itemName, null, this.assetType, getDbMessage().getId().longValue())));
        }
    }

    @Override // com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatYesNoEvent, com.lumiyaviewer.lumiya.slproto.chat.SLChatTextEvent, com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent
    public void serializeToDatabaseObject(ChatMessage chatMessage) {
        Intrinsics.checkNotNullParameter(chatMessage, "chatMessage");
        super.serializeToDatabaseObject(chatMessage);
        chatMessage.setOrigIMType(Integer.valueOf(this.origIMType));
        chatMessage.setSessionID(this.sessionID);
        chatMessage.setItemID(this.itemID);
        chatMessage.setItemName(this.itemName);
        chatMessage.setAssetType(Integer.valueOf(this.assetType.getTypeCode()));
    }

    /* JADX INFO: compiled from: SLChatInventoryItemOfferedEvent.kt */
    @Metadata(d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0010\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u0006H\u0005J\u0012\u0010\u0007\u001a\u0004\u0018\u00010\b2\u0006\u0010\u0005\u001a\u00020\u0006H\u0005¨\u0006\t"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/chat/SLChatInventoryItemOfferedEvent$Companion;", "", "()V", "extractAssetType", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLAssetType;", "improvedInstantMessage", "Lcom/lumiyaviewer/lumiya/slproto/messages/ImprovedInstantMessage;", "extractItemID", "Ljava/util/UUID;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        protected final SLAssetType extractAssetType(ImprovedInstantMessage improvedInstantMessage) {
            Intrinsics.checkNotNullParameter(improvedInstantMessage, "improvedInstantMessage");
            byte[] bArr = improvedInstantMessage.MessageBlock_Field.BinaryBucket;
            Intrinsics.checkNotNull(bArr);
            if (bArr.length >= 1) {
                SLAssetType.Companion companion = SLAssetType.INSTANCE;
                byte[] bArr2 = improvedInstantMessage.MessageBlock_Field.BinaryBucket;
                Intrinsics.checkNotNull(bArr2);
                return companion.getByType(bArr2[0]);
            }
            return SLAssetType.AT_UNKNOWN;
        }

        @JvmStatic
        protected final UUID extractItemID(ImprovedInstantMessage improvedInstantMessage) {
            Intrinsics.checkNotNullParameter(improvedInstantMessage, "improvedInstantMessage");
            byte[] bArr = improvedInstantMessage.MessageBlock_Field.BinaryBucket;
            Intrinsics.checkNotNull(bArr);
            if (bArr.length < 17) {
                return null;
            }
            ByteBuffer wrap = ByteBuffer.wrap(improvedInstantMessage.MessageBlock_Field.BinaryBucket);
            wrap.order(ByteOrder.BIG_ENDIAN);
            wrap.get();
            return new UUID(wrap.getLong(), wrap.getLong());
        }
    }
}
