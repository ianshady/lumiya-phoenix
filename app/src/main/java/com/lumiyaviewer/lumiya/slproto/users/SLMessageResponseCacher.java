package com.lumiyaviewer.lumiya.slproto.users;

import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.dao.DaoSession;
import com.lumiyaviewer.lumiya.slproto.SLMessage;
import com.lumiyaviewer.lumiya.slproto.messages.AvatarPropertiesReply;
import com.lumiyaviewer.lumiya.slproto.messages.SLMessageFactory;
import com.lumiyaviewer.lumiya.slproto.modules.AgentProfileOverlay;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.concurrent.Executor;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SLMessageResponseCacher.kt */
/* JADX INFO: loaded from: classes13.dex */
@Metadata(d1 = {"\u0000.\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0010\u0012\n\u0002\b\u0005\b\u0016\u0018\u0000*\u0004\b\u0000\u0010\u0001*\b\b\u0001\u0010\u0002*\u00020\u00032\u000e\u0012\u0004\u0012\u0002H\u0001\u0012\u0004\u0012\u0002H\u00020\u0004B\u001f\b\u0016\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\u0006\u0010\u0007\u001a\u00020\b\u0012\u0006\u0010\t\u001a\u00020\n¢\u0006\u0002\u0010\u000bJ\u0017\u0010\f\u001a\u0004\u0018\u00018\u00012\u0006\u0010\r\u001a\u00020\u000eH\u0014¢\u0006\u0002\u0010\u000fJ\u0015\u0010\u0010\u001a\u00020\u000e2\u0006\u0010\u0011\u001a\u00028\u0001H\u0014¢\u0006\u0002\u0010\u0012¨\u0006\u0013"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/SLMessageResponseCacher;", "Key", "MessageType", "Lcom/lumiyaviewer/lumiya/slproto/SLMessage;", "Lcom/lumiyaviewer/lumiya/slproto/users/ResponseCacher;", "daoSession", "Lcom/lumiyaviewer/lumiya/dao/DaoSession;", "executor", "Ljava/util/concurrent/Executor;", "str", "", "(Lcom/lumiyaviewer/lumiya/dao/DaoSession;Ljava/util/concurrent/Executor;Ljava/lang/String;)V", "loadCached", "bytes", "", "([B)Lcom/lumiyaviewer/lumiya/slproto/SLMessage;", "storeCached", "messagetype", "(Lcom/lumiyaviewer/lumiya/slproto/SLMessage;)[B", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SLMessageResponseCacher<Key, MessageType extends SLMessage> extends ResponseCacher<Key, MessageType> {
    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public SLMessageResponseCacher(DaoSession daoSession, Executor executor, String str) {
        super(daoSession, executor, str);
        Intrinsics.checkNotNullParameter(daoSession, "daoSession");
        Intrinsics.checkNotNullParameter(executor, "executor");
        Intrinsics.checkNotNullParameter(str, "str");
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.lumiyaviewer.lumiya.slproto.users.ResponseCacher
    public MessageType loadCached(byte[] bytes) {
        Intrinsics.checkNotNullParameter(bytes, "bytes");
        /* BUILD 9.63: APR1 rows; legacy packed rows fall
         * through to the old path below. */
        if (AgentProfileOverlay.hasMagic(bytes)) {
            return (MessageType) AgentProfileOverlay.fromCacheBytes(bytes);
        }
        ByteBuffer byteBufferOrder = ByteBuffer.wrap(bytes).order(ByteOrder.nativeOrder());
        SLMessage.Companion companion = SLMessage.INSTANCE;
        Intrinsics.checkNotNull(byteBufferOrder);
        int iDecodeMessageIDGeneric = companion.DecodeMessageIDGeneric(byteBufferOrder);
        MessageType messagetype = (MessageType) SLMessageFactory.CreateByID(iDecodeMessageIDGeneric);
        if (messagetype != null) {
            messagetype.UnpackPayload(byteBufferOrder);
            return messagetype;
        }
        Debug.Printf("Failed to create message for id 0x%x", Integer.valueOf(iDecodeMessageIDGeneric));
        return null;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.lumiyaviewer.lumiya.slproto.users.ResponseCacher
    public byte[] storeCached(MessageType messagetype) {
        Intrinsics.checkNotNullParameter(messagetype, "messagetype");
        if (messagetype instanceof AvatarPropertiesReply) {
            byte[] apr = AgentProfileOverlay.toCacheBytes(
                    (AvatarPropertiesReply) messagetype);
            if (apr != null) {
                return apr;
            }
        }
        byte[] bytes = new byte[messagetype.CalcPayloadSize()];
        ByteBuffer byteBufferOrder = ByteBuffer.wrap(bytes).order(ByteOrder.nativeOrder());
        Intrinsics.checkNotNullExpressionValue(byteBufferOrder, "order(...)");
        messagetype.PackPayload(byteBufferOrder);
        return bytes;
    }
}
