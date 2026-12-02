package com.lumiyaviewer.lumiya.slproto.users;

import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.dao.DaoSession;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDException;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.concurrent.Executor;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: LLSDResponseCacher.kt */
/* JADX INFO: loaded from: classes13.dex */
@Metadata(d1 = {"\u0000,\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0010\u0012\n\u0002\b\u0003\b\u0016\u0018\u0000*\u0004\b\u0000\u0010\u00012\u000e\u0012\u0004\u0012\u0002H\u0001\u0012\u0004\u0012\u00020\u00030\u0002B\u001f\b\u0016\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u0012\u0006\u0010\b\u001a\u00020\t¢\u0006\u0002\u0010\nJ\u0012\u0010\u000b\u001a\u0004\u0018\u00010\u00032\u0006\u0010\f\u001a\u00020\rH\u0016J\u0012\u0010\u000e\u001a\u0004\u0018\u00010\r2\u0006\u0010\u000f\u001a\u00020\u0003H\u0016¨\u0006\u0010"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/LLSDResponseCacher;", "Key", "Lcom/lumiyaviewer/lumiya/slproto/users/ResponseCacher;", "Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDNode;", "daoSession", "Lcom/lumiyaviewer/lumiya/dao/DaoSession;", "executor", "Ljava/util/concurrent/Executor;", "str", "", "(Lcom/lumiyaviewer/lumiya/dao/DaoSession;Ljava/util/concurrent/Executor;Ljava/lang/String;)V", "loadCached", "bytes", "", "storeCached", "messagetype", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class LLSDResponseCacher<Key> extends ResponseCacher<Key, LLSDNode> {
    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public LLSDResponseCacher(DaoSession daoSession, Executor executor, String str) {
        super(daoSession, executor, str);
        Intrinsics.checkNotNullParameter(daoSession, "daoSession");
        Intrinsics.checkNotNullParameter(executor, "executor");
        Intrinsics.checkNotNullParameter(str, "str");
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.lumiyaviewer.lumiya.slproto.users.ResponseCacher
    public LLSDNode loadCached(byte[] bytes) {
        Intrinsics.checkNotNullParameter(bytes, "bytes");
        try {
            return LLSDNode.INSTANCE.fromBinary(new DataInputStream(new ByteArrayInputStream(bytes)));
        } catch (LLSDException e) {
            Debug.Warning(e);
            return null;
        }
    }

    @Override // com.lumiyaviewer.lumiya.slproto.users.ResponseCacher
    public byte[] storeCached(LLSDNode messagetype) {
        Intrinsics.checkNotNullParameter(messagetype, "messagetype");
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        DataOutputStream dataOutputStream = new DataOutputStream(byteArrayOutputStream);
        try {
            messagetype.toBinary(dataOutputStream);
            dataOutputStream.flush();
            return byteArrayOutputStream.toByteArray();
        } catch (IOException e) {
            Debug.Warning(e);
            return null;
        }
    }
}
