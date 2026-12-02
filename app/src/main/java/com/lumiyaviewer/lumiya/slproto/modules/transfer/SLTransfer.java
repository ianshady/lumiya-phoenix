package com.lumiyaviewer.lumiya.slproto.modules.transfer;

import androidx.core.app.NotificationCompat;
import com.lumiyaviewer.lumiya.slproto.messages.TransferInfo;
import com.lumiyaviewer.lumiya.slproto.messages.TransferPacket;
import com.lumiyaviewer.lumiya.slproto.messages.TransferRequest;
import com.lumiyaviewer.lumiya.slproto.users.manager.assets.AssetKey;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SLTransfer.kt */
/* JADX INFO: loaded from: classes13.dex */
@Metadata(d1 = {"\u0000`\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0003\n\u0002\u0010\b\n\u0002\b\u0004\n\u0002\u0010\u0012\n\u0002\b\u0005\n\u0002\u0010%\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0014\n\u0002\u0018\u0002\n\u0002\b\u0003\b\u0000\u0018\u0000 =2\u00020\u0001:\u0001=B'\b\u0010\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\u0006\u0010\u0007\u001a\u00020\b¢\u0006\u0002\u0010\tJ\u001d\u0010!\u001a\u00020\"2\u0006\u0010#\u001a\u00020$2\u0006\u0010%\u001a\u00020&H\u0000¢\u0006\u0002\b'J\u001d\u0010(\u001a\u00020\"2\u0006\u0010#\u001a\u00020$2\u0006\u0010)\u001a\u00020\u0018H\u0000¢\u0006\u0002\b*J\u0010\u0010+\u001a\u00020\"2\u0006\u0010#\u001a\u00020$H\u0002J\r\u0010,\u001a\u00020\fH\u0000¢\u0006\u0002\b-J\u000f\u0010.\u001a\u0004\u0018\u00010\u0003H\u0000¢\u0006\u0002\b/J\r\u00100\u001a\u00020\fH\u0000¢\u0006\u0002\b1J\u000f\u00102\u001a\u0004\u0018\u00010\u0011H\u0000¢\u0006\u0002\b3J\r\u00104\u001a\u00020\bH\u0000¢\u0006\u0002\b5J\r\u00106\u001a\u00020\fH\u0000¢\u0006\u0002\b7J\r\u00108\u001a\u00020\u0003H\u0000¢\u0006\u0002\b9J\r\u0010:\u001a\u00020;H\u0000¢\u0006\u0002\b<R\u000e\u0010\n\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\fX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\r\u001a\u0004\u0018\u00010\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\fX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0010\u001a\u0004\u0018\u00010\u0011X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0012\u001a\u0004\u0018\u00010\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0013\u001a\u00020\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0014\u001a\u0004\u0018\u00010\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0015\u001a\u00020\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u0016\u001a\u000e\u0012\u0004\u0012\u00020\f\u0012\u0004\u0012\u00020\u00180\u0017X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0019\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u001a\u001a\u00020\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001b\u001a\u00020\fX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u001c\u001a\u00020\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001d\u001a\u00020\u001eX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u001f\u001a\u0004\u0018\u00010\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010 \u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006>"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/transfer/SLTransfer;", "", "uuid", "Ljava/util/UUID;", "uuid2", "assetKey", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/assets/AssetKey;", "f", "", "(Ljava/util/UUID;Ljava/util/UUID;Lcom/lumiyaviewer/lumiya/slproto/users/manager/assets/AssetKey;F)V", "agentID", "assetType", "", "assetUUID", "channelType", "currentSize", "data", "", "itemUUID", "nextPacket", "ownerUUID", "priority", "queuedPackets", "", "Lcom/lumiyaviewer/lumiya/slproto/messages/TransferPacket;", "sessionID", "size", "sourceType", NotificationCompat.CATEGORY_STATUS, "statusKnown", "", "taskUUID", "transferUUID", "HandleTransferInfo", "", "sLTransferManager", "Lcom/lumiyaviewer/lumiya/slproto/modules/transfer/SLTransferManager;", "transferInfo", "Lcom/lumiyaviewer/lumiya/slproto/messages/TransferInfo;", "HandleTransferInfo$app_debug", "HandleTransferPacket", "transferPacket", "HandleTransferPacket$app_debug", "RunQueuedPackets", "getAssetType", "getAssetType$app_debug", "getAssetUUID", "getAssetUUID$app_debug", "getChannelType", "getChannelType$app_debug", "getData", "getData$app_debug", "getPriority", "getPriority$app_debug", "getStatus", "getStatus$app_debug", "getTransferUUID", "getTransferUUID$app_debug", "makeTransferRequest", "Lcom/lumiyaviewer/lumiya/slproto/messages/TransferRequest;", "makeTransferRequest$app_debug", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class SLTransfer {
    public static final int AT_ANIMATION = 20;
    public static final int AT_BODYPART = 13;
    public static final int AT_CALLINGCARD = 2;
    public static final int AT_CATEGORY = 8;
    public static final int AT_CLOTHING = 5;
    public static final int AT_GESTURE = 21;
    public static final int AT_IMAGE_JPEG = 19;
    public static final int AT_IMAGE_TGA = 18;
    public static final int AT_LANDMARK = 3;
    public static final int AT_LOST_AND_FOUND = 16;
    public static final int AT_LSL_BYTECODE = 11;
    public static final int AT_LSL_TEXT = 10;
    public static final int AT_NOTECARD = 7;
    public static final int AT_OBJECT = 6;
    public static final int AT_ROOT_CATEGORY = 9;
    public static final int AT_SCRIPT = 4;
    public static final int AT_SIMSTATE = 22;
    public static final int AT_SNAPSHOT_CATEGORY = 15;
    public static final int AT_SOUND = 1;
    public static final int AT_SOUND_WAV = 17;
    public static final int AT_TEXTURE = 0;
    public static final int AT_TEXTURE_TGA = 12;
    public static final int AT_TRASH = 14;
    public static final int LLTCT_ASSET = 2;
    public static final int LLTCT_MISC = 1;
    public static final int LLTCT_UNKNOWN = 0;
    public static final int LLTST_ASSET = 2;
    public static final int LLTST_FILE = 1;
    public static final int LLTST_SIM_ESTATE = 4;
    public static final int LLTST_SIM_INV_ITEM = 3;
    public static final int LLTST_UNKNOWN = 0;
    public static final int LLTS_ABORT = 3;
    public static final int LLTS_DONE = 1;
    public static final int LLTS_ERROR = -1;
    public static final int LLTS_INSUFFICIENT_PERMISSIONS = -3;
    public static final int LLTS_OK = 0;
    public static final int LLTS_SKIP = 2;
    public static final int LLTS_UNKNOWN_SOURCE = -2;
    public static final int LLTTT_FILE = 1;
    public static final int LLTTT_UNKNOWN = 0;
    public static final int LLTTT_VFILE = 2;
    private final UUID agentID;
    private final int assetType;
    private final UUID assetUUID;
    private final int channelType;
    private int currentSize;
    private byte[] data;
    private final UUID itemUUID;
    private int nextPacket;
    private final UUID ownerUUID;
    private final float priority;
    private final Map<Integer, TransferPacket> queuedPackets;
    private final UUID sessionID;
    private int size;
    private final int sourceType;
    private int status;
    private boolean statusKnown;
    private final UUID taskUUID;
    private final UUID transferUUID;

    public SLTransfer(UUID uuid, UUID uuid2, AssetKey assetKey, float f) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        Intrinsics.checkNotNullParameter(uuid2, "uuid2");
        Intrinsics.checkNotNullParameter(assetKey, "assetKey");
        this.queuedPackets = new ConcurrentHashMap();
        UUID uuidRandomUUID = UUID.randomUUID();
        Intrinsics.checkNotNullExpressionValue(uuidRandomUUID, "randomUUID(...)");
        this.transferUUID = uuidRandomUUID;
        this.status = -1;
        this.agentID = uuid;
        this.sessionID = uuid2;
        this.channelType = assetKey.getChannelTypeValue();
        this.sourceType = assetKey.getSourceTypeValue();
        this.priority = f;
        this.assetUUID = assetKey.getAssetUUIDValue();
        this.assetType = assetKey.getAssetTypeValue();
        this.ownerUUID = assetKey.getOwnerUUIDValue();
        this.itemUUID = assetKey.getItemUUIDValue();
        this.taskUUID = assetKey.getTaskUUIDValue();
    }

    private final void RunQueuedPackets(SLTransferManager sLTransferManager) {
        TransferPacket transferPacket;
        if (this.statusKnown && this.status == 0) {
            while (!this.queuedPackets.isEmpty() && (transferPacket = this.queuedPackets.get(Integer.valueOf(this.nextPacket))) != null) {
                this.queuedPackets.remove(Integer.valueOf(this.nextPacket));
                this.nextPacket++;
                byte[] bArr = transferPacket.TransferData_Field.Data;
                Intrinsics.checkNotNull(bArr);
                int length = bArr.length;
                byte[] bArr2 = transferPacket.TransferData_Field.Data;
                Intrinsics.checkNotNull(bArr2);
                byte[] bArr3 = this.data;
                Intrinsics.checkNotNull(bArr3);
                System.arraycopy(bArr2, 0, bArr3, this.currentSize, length);
                this.currentSize += length;
                if (transferPacket.TransferData_Field.Status != 0) {
                    this.status = transferPacket.TransferData_Field.Status;
                }
            }
        }
        if (!this.statusKnown || this.status == 0) {
            return;
        }
        sLTransferManager.EndTransfer$app_debug(this);
    }

    public final void HandleTransferInfo$app_debug(SLTransferManager sLTransferManager, TransferInfo transferInfo) {
        Intrinsics.checkNotNullParameter(sLTransferManager, "sLTransferManager");
        Intrinsics.checkNotNullParameter(transferInfo, "transferInfo");
        this.statusKnown = true;
        this.status = transferInfo.TransferInfoData_Field.Status;
        this.size = transferInfo.TransferInfoData_Field.Size;
        if (this.status == 0) {
            this.data = new byte[this.size];
        }
        RunQueuedPackets(sLTransferManager);
    }

    public final void HandleTransferPacket$app_debug(SLTransferManager sLTransferManager, TransferPacket transferPacket) {
        Intrinsics.checkNotNullParameter(sLTransferManager, "sLTransferManager");
        Intrinsics.checkNotNullParameter(transferPacket, "transferPacket");
        this.queuedPackets.put(Integer.valueOf(transferPacket.TransferData_Field.Packet), transferPacket);
        RunQueuedPackets(sLTransferManager);
    }

    /* JADX INFO: renamed from: getAssetType$app_debug, reason: from getter */
    public final int getAssetType() {
        return this.assetType;
    }

    /* JADX INFO: renamed from: getAssetUUID$app_debug, reason: from getter */
    public final UUID getAssetUUID() {
        return this.assetUUID;
    }

    /* JADX INFO: renamed from: getChannelType$app_debug, reason: from getter */
    public final int getChannelType() {
        return this.channelType;
    }

    /* JADX INFO: renamed from: getData$app_debug, reason: from getter */
    public final byte[] getData() {
        return this.data;
    }

    /* JADX INFO: renamed from: getPriority$app_debug, reason: from getter */
    public final float getPriority() {
        return this.priority;
    }

    /* JADX INFO: renamed from: getStatus$app_debug, reason: from getter */
    public final int getStatus() {
        return this.status;
    }

    /* JADX INFO: renamed from: getTransferUUID$app_debug, reason: from getter */
    public final UUID getTransferUUID() {
        return this.transferUUID;
    }

    public final TransferRequest makeTransferRequest$app_debug() {
        TransferRequest transferRequest = new TransferRequest();
        transferRequest.TransferInfo_Field.TransferID = this.transferUUID;
        transferRequest.TransferInfo_Field.ChannelType = this.channelType;
        transferRequest.TransferInfo_Field.SourceType = this.sourceType;
        transferRequest.TransferInfo_Field.Priority = this.priority;
        ByteBuffer allocate = ByteBuffer.allocate(1024);
        allocate.order(ByteOrder.BIG_ENDIAN);
        if (this.sourceType == 3) {
            allocate.putLong(this.agentID.getMostSignificantBits());
            allocate.putLong(this.agentID.getLeastSignificantBits());
            allocate.putLong(this.sessionID.getMostSignificantBits());
            allocate.putLong(this.sessionID.getLeastSignificantBits());
            UUID uuid = this.ownerUUID;
            Intrinsics.checkNotNull(uuid);
            allocate.putLong(uuid.getMostSignificantBits());
            UUID uuid2 = this.ownerUUID;
            Intrinsics.checkNotNull(uuid2);
            allocate.putLong(uuid2.getLeastSignificantBits());
            if (this.taskUUID != null) {
                allocate.putLong(this.taskUUID.getMostSignificantBits());
                allocate.putLong(this.taskUUID.getLeastSignificantBits());
            } else {
                allocate.putLong(0L);
                allocate.putLong(0L);
            }
            UUID uuid3 = this.itemUUID;
            Intrinsics.checkNotNull(uuid3);
            allocate.putLong(uuid3.getMostSignificantBits());
            UUID uuid4 = this.itemUUID;
            Intrinsics.checkNotNull(uuid4);
            allocate.putLong(uuid4.getLeastSignificantBits());
        }
        UUID uuid5 = this.assetUUID;
        Intrinsics.checkNotNull(uuid5);
        allocate.putLong(uuid5.getMostSignificantBits());
        UUID uuid6 = this.assetUUID;
        Intrinsics.checkNotNull(uuid6);
        allocate.putLong(uuid6.getLeastSignificantBits());
        allocate.order(ByteOrder.LITTLE_ENDIAN);
        allocate.putInt(this.assetType);
        allocate.flip();
        transferRequest.TransferInfo_Field.Params = new byte[allocate.limit()];
        byte[] bArr = transferRequest.TransferInfo_Field.Params;
        Intrinsics.checkNotNull(bArr);
        allocate.get(bArr, 0, allocate.limit());
        transferRequest.setReliable(true);
        return transferRequest;
    }
}
