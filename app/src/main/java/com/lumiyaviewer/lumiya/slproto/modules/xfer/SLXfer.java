package com.lumiyaviewer.lumiya.slproto.modules.xfer;

import androidx.core.view.MotionEventCompat;
import androidx.core.view.ViewCompat;
import com.google.common.base.Ascii;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.slproto.SLMessage;
import com.lumiyaviewer.lumiya.slproto.messages.ConfirmXferPacket;
import com.lumiyaviewer.lumiya.slproto.messages.RequestXfer;
import com.lumiyaviewer.lumiya.slproto.messages.SendXferPacket;
import java.util.LinkedList;
import java.util.List;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SLXfer.kt */
/* JADX INFO: loaded from: classes20.dex */
@Metadata(d1 = {"\u0000Z\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\t\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0010!\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0012\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\b\b\u0016\u0018\u00002\u00020\u0001:\u0002$%B%\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u0012\u0006\u0010\b\u001a\u00020\t¢\u0006\u0002\u0010\nJ\u0016\u0010\u0015\u001a\u00020\u00162\u0006\u0010\u0017\u001a\u00020\u00182\u0006\u0010\u0019\u001a\u00020\u001aJ\u000e\u0010\u001b\u001a\u00020\u00162\u0006\u0010\u0017\u001a\u00020\u0018J\u0018\u0010\u001c\u001a\u00020\u00162\u0006\u0010\u001d\u001a\u00020\u001e2\b\u0010\u001f\u001a\u0004\u0018\u00010\u0001J\b\u0010 \u001a\u0004\u0018\u00010\u0013J\u0006\u0010!\u001a\u00020\u0005J\u0006\u0010\"\u001a\u00020\u0016J\u0006\u0010#\u001a\u00020\tR\u000e\u0010\b\u001a\u00020\tX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u000f\u001a\b\u0012\u0004\u0012\u00020\u00110\u0010X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0012\u001a\u0004\u0018\u00010\u0013X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0014\u001a\u00020\fX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006&"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/xfer/SLXfer;", "", "id", "", "fileName", "", "filePath", "Lcom/lumiyaviewer/lumiya/slproto/modules/xfer/ELLPath;", "deleteOnCompletion", "", "(JLjava/lang/String;Lcom/lumiyaviewer/lumiya/slproto/modules/xfer/ELLPath;Z)V", "expectedDataLen", "", "expectedPacketNum", "hasCompleted", "listeners", "", "Lcom/lumiyaviewer/lumiya/slproto/modules/xfer/SLXfer$XferListenerInvocation;", "receivedData", "", "receivedDataLen", "HandleDataPacket", "", "sLXferManager", "Lcom/lumiyaviewer/lumiya/slproto/modules/xfer/SLXferManager;", "sendXferPacket", "Lcom/lumiyaviewer/lumiya/slproto/messages/SendXferPacket;", "StartTransfer", "addListener", "sLXferCompletionListener", "Lcom/lumiyaviewer/lumiya/slproto/modules/xfer/SLXfer$SLXferCompletionListener;", "obj", "getData", "getFilename", "invokeListeners", "isCompleted", "SLXferCompletionListener", "XferListenerInvocation", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SLXfer {
    private final boolean deleteOnCompletion;
    private int expectedDataLen;
    private int expectedPacketNum;
    private final String fileName;
    private final ELLPath filePath;
    private boolean hasCompleted;
    private final long id;
    private List<XferListenerInvocation> listeners;
    private byte[] receivedData;
    private int receivedDataLen;

    /* JADX INFO: compiled from: SLXfer.kt */
    @Metadata(d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u0012\n\u0000\bf\u0018\u00002\u00020\u0001J&\u0010\u0002\u001a\u00020\u00032\b\u0010\u0004\u001a\u0004\u0018\u00010\u00012\b\u0010\u0005\u001a\u0004\u0018\u00010\u00062\b\u0010\u0007\u001a\u0004\u0018\u00010\bH&¨\u0006\t"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/xfer/SLXfer$SLXferCompletionListener;", "", "onXferComplete", "", "obj", "str", "", "bytes", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public interface SLXferCompletionListener {
        void onXferComplete(Object obj, String str, byte[] bytes);
    }

    public SLXfer(long id, String fileName, ELLPath filePath, boolean deleteOnCompletion) {
        Intrinsics.checkNotNullParameter(fileName, "fileName");
        Intrinsics.checkNotNullParameter(filePath, "filePath");
        this.id = id;
        this.fileName = fileName;
        this.filePath = filePath;
        this.deleteOnCompletion = deleteOnCompletion;
        this.listeners = new LinkedList();
    }

    /* JADX INFO: compiled from: SLXfer.kt */
    @Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u0012\n\u0000\b\u0002\u0018\u00002\u00020\u0001B\u0017\u0012\b\u0010\u0002\u001a\u0004\u0018\u00010\u0001\u0012\u0006\u0010\u0003\u001a\u00020\u0004¢\u0006\u0002\u0010\u0005J\u001a\u0010\u0006\u001a\u00020\u00072\b\u0010\b\u001a\u0004\u0018\u00010\t2\b\u0010\n\u001a\u0004\u0018\u00010\u000bR\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0002\u001a\u0004\u0018\u00010\u0001X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\f"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/xfer/SLXfer$XferListenerInvocation;", "", "tag", "listener", "Lcom/lumiyaviewer/lumiya/slproto/modules/xfer/SLXfer$SLXferCompletionListener;", "(Ljava/lang/Object;Lcom/lumiyaviewer/lumiya/slproto/modules/xfer/SLXfer$SLXferCompletionListener;)V", "invokeListener", "", "str", "", "bArr", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final class XferListenerInvocation {
        private final SLXferCompletionListener listener;
        private final Object tag;

        public XferListenerInvocation(Object tag, SLXferCompletionListener listener) {
            Intrinsics.checkNotNullParameter(listener, "listener");
            this.tag = tag;
            this.listener = listener;
        }

        public final void invokeListener(String str, byte[] bArr) {
            this.listener.onXferComplete(this.tag, str, bArr);
        }
    }

    public final void HandleDataPacket(SLXferManager sLXferManager, SendXferPacket sendXferPacket) {
        int length;
        Intrinsics.checkNotNullParameter(sLXferManager, "sLXferManager");
        Intrinsics.checkNotNullParameter(sendXferPacket, "sendXferPacket");
        int i = 4;
        byte[] data = sendXferPacket.DataPacket_Field.Data;
        Intrinsics.checkNotNull(data);
        Debug.Printf("XferPacket: packetNum %d (0x%x), dataLen %d", Integer.valueOf(sendXferPacket.XferID_Field.Packet), Integer.valueOf(sendXferPacket.XferID_Field.Packet), Integer.valueOf(data.length));
        int i2 = sendXferPacket.XferID_Field.Packet & Integer.MAX_VALUE;
        boolean z = (sendXferPacket.XferID_Field.Packet & Integer.MIN_VALUE) != 0;
        if (i2 == this.expectedPacketNum) {
            if (i2 != 0) {
                i = 0;
                length = data.length;
            } else {
                if (data.length < 4) {
                    return;
                }
                this.expectedDataLen = (data[0] & 255) | ((data[1] << 8) & MotionEventCompat.ACTION_POINTER_INDEX_MASK) | ((data[2] << 16) & 16711680) | ((data[3] << Ascii.CAN) & ViewCompat.MEASURED_STATE_MASK);
                Debug.Printf("XferPacket: expected data len = %d (0x%x)", Integer.valueOf(this.expectedDataLen), Integer.valueOf(this.expectedDataLen));
                this.receivedData = new byte[this.expectedDataLen];
                length = data.length - 4;
            }
            if (this.receivedDataLen + length > this.expectedDataLen) {
                return;
            }
            byte[] bArr = this.receivedData;
            Intrinsics.checkNotNull(bArr);
            System.arraycopy(data, i, bArr, this.receivedDataLen, length);
            this.receivedDataLen += length;
            this.expectedPacketNum++;
            if (z) {
                this.hasCompleted = true;
            }
        }
        if (i2 <= this.expectedPacketNum) {
            ConfirmXferPacket confirmXferPacket = new ConfirmXferPacket();
            confirmXferPacket.XferID_Field.ID = this.id;
            confirmXferPacket.XferID_Field.Packet = sendXferPacket.XferID_Field.Packet;
            confirmXferPacket.setReliable(true);
            sLXferManager.SendMessage(confirmXferPacket);
        }
    }

    public final void StartTransfer(SLXferManager sLXferManager) {
        Intrinsics.checkNotNullParameter(sLXferManager, "sLXferManager");
        RequestXfer requestXfer = new RequestXfer();
        requestXfer.XferID_Field.ID = this.id;
        requestXfer.XferID_Field.Filename = SLMessage.INSTANCE.stringToVariableOEM(this.fileName);
        requestXfer.XferID_Field.FilePath = this.filePath.getCode();
        requestXfer.XferID_Field.DeleteOnCompletion = this.deleteOnCompletion;
        requestXfer.XferID_Field.UseBigPackets = false;
        requestXfer.XferID_Field.VFileID = new UUID(0L, 0L);
        requestXfer.XferID_Field.VFileType = -1;
        requestXfer.setReliable(true);
        sLXferManager.SendMessage(requestXfer);
    }

    public final void addListener(SLXferCompletionListener sLXferCompletionListener, Object obj) {
        Intrinsics.checkNotNullParameter(sLXferCompletionListener, "sLXferCompletionListener");
        this.listeners.add(new XferListenerInvocation(obj, sLXferCompletionListener));
    }

    /* JADX INFO: renamed from: getData, reason: from getter */
    public final byte[] getReceivedData() {
        return this.receivedData;
    }

    /* JADX INFO: renamed from: getFilename, reason: from getter */
    public final String getFileName() {
        return this.fileName;
    }

    public final void invokeListeners() {
        for (XferListenerInvocation invocation : this.listeners) {
            invocation.invokeListener(this.fileName, this.receivedData);
        }
    }

    /* JADX INFO: renamed from: isCompleted, reason: from getter */
    public final boolean getHasCompleted() {
        return this.hasCompleted;
    }
}
