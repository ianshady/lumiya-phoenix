package com.lumiyaviewer.lumiya.slproto.messages;

import com.lumiyaviewer.lumiya.slproto.SLMessage;
import java.nio.ByteBuffer;
import java.util.Iterator;
import kotlin.Metadata;
import kotlin.collections.IntIterator;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;

/* JADX INFO: compiled from: TestMessage.kt */
/* JADX INFO: loaded from: classes7.dex */
@Metadata(d1 = {"\u0000:\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0011\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\b\u0016\u0018\u00002\u00020\u0001:\u0002\u0013\u0014B\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\t\u001a\u00020\nH\u0016J\u0010\u0010\u000b\u001a\u00020\f2\u0006\u0010\r\u001a\u00020\u000eH\u0016J\u0010\u0010\u000f\u001a\u00020\f2\u0006\u0010\u0010\u001a\u00020\u0011H\u0016J\u0010\u0010\u0012\u001a\u00020\f2\u0006\u0010\u0010\u001a\u00020\u0011H\u0016R\u0018\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u00048\u0006X\u0087\u0004¢\u0006\u0004\n\u0002\u0010\u0006R\u0012\u0010\u0007\u001a\u00020\b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0015"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/TestMessage;", "Lcom/lumiyaviewer/lumiya/slproto/SLMessage;", "()V", "NeighborBlock_Fields", "", "Lcom/lumiyaviewer/lumiya/slproto/messages/TestMessage$NeighborBlock;", "[Lcom/lumiyaviewer/lumiya/slproto/messages/TestMessage$NeighborBlock;", "TestBlock1_Field", "Lcom/lumiyaviewer/lumiya/slproto/messages/TestMessage$TestBlock1;", "CalcPayloadSize", "", "Handle", "", "messageHandler", "Lcom/lumiyaviewer/lumiya/slproto/messages/SLMessageHandler;", "PackPayload", "byteBuffer", "Ljava/nio/ByteBuffer;", "UnpackPayload", "NeighborBlock", "TestBlock1", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class TestMessage extends SLMessage {
    public final NeighborBlock[] NeighborBlock_Fields;
    public TestBlock1 TestBlock1_Field;

    /* JADX INFO: compiled from: TestMessage.kt */
    @Metadata(d1 = {"\u0000\u0014\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0003\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0005\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0006\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/TestMessage$NeighborBlock;", "", "()V", "Test0", "", "Test1", "Test2", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class NeighborBlock {
        public int Test0;
        public int Test1;
        public int Test2;
    }

    /* JADX INFO: compiled from: TestMessage.kt */
    @Metadata(d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0005"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/TestMessage$TestBlock1;", "", "()V", "Test1", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class TestBlock1 {
        public int Test1;
    }

    public TestMessage() {
        NeighborBlock[] neighborBlockArr = new NeighborBlock[4];
        for (int i = 0; i < 4; i++) {
            neighborBlockArr[i] = new NeighborBlock();
        }
        this.NeighborBlock_Fields = neighborBlockArr;
        this.TestBlock1_Field = new TestBlock1();
        setZeroCoded(true);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public int CalcPayloadSize() {
        return 56;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void Handle(SLMessageHandler messageHandler) {
        Intrinsics.checkNotNullParameter(messageHandler, "messageHandler");
        messageHandler.HandleTestMessage(this);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void PackPayload(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        byteBuffer.putShort((short) -1);
        byteBuffer.put((byte) 0);
        byteBuffer.put((byte) 1);
        packInt(byteBuffer, this.TestBlock1_Field.Test1);
        Iterable $this$forEach$iv = RangesKt.until(0, 4);
        Iterator<Integer> it = $this$forEach$iv.iterator();
        while (it.hasNext()) {
            int element$iv = ((IntIterator) it).nextInt();
            packInt(byteBuffer, this.NeighborBlock_Fields[element$iv].Test0);
            packInt(byteBuffer, this.NeighborBlock_Fields[element$iv].Test1);
            packInt(byteBuffer, this.NeighborBlock_Fields[element$iv].Test2);
        }
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void UnpackPayload(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        this.TestBlock1_Field.Test1 = unpackInt(byteBuffer);
        Iterable $this$forEach$iv = RangesKt.until(0, 4);
        Iterator<Integer> it = $this$forEach$iv.iterator();
        while (it.hasNext()) {
            int element$iv = ((IntIterator) it).nextInt();
            this.NeighborBlock_Fields[element$iv].Test0 = unpackInt(byteBuffer);
            this.NeighborBlock_Fields[element$iv].Test1 = unpackInt(byteBuffer);
            this.NeighborBlock_Fields[element$iv].Test2 = unpackInt(byteBuffer);
        }
    }
}
