package com.lumiyaviewer.lumiya.slproto;

import com.lumiyaviewer.lumiya.slproto.auth.SLAuthReply;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SLCircuitInfo.kt */
/* JADX INFO: loaded from: classes20.dex */
@Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\b\u0016\u0018\u00002\u00020\u0001B\u000f\b\u0000\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004R\u0010\u0010\u0005\u001a\u00020\u00068\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0007\u001a\u00020\b8\u0000X\u0081\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\t\u001a\u00020\u00068\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\n\u001a\u00020\u000b8\u0000X\u0081\u0004¢\u0006\u0002\n\u0000¨\u0006\f"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/SLCircuitInfo;", "", "authReply", "Lcom/lumiyaviewer/lumiya/slproto/auth/SLAuthReply;", "(Lcom/lumiyaviewer/lumiya/slproto/auth/SLAuthReply;)V", "agentID", "Ljava/util/UUID;", "circuitCode", "", "sessionID", "socketAddress", "Ljava/net/SocketAddress;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SLCircuitInfo {
    public final UUID agentID;
    public final int circuitCode;
    public final UUID sessionID;
    public final SocketAddress socketAddress;

    public SLCircuitInfo(SLAuthReply authReply) {
        Intrinsics.checkNotNullParameter(authReply, "authReply");
        UUID uuid = authReply.agentID;
        Intrinsics.checkNotNull(uuid);
        this.agentID = uuid;
        this.circuitCode = authReply.circuitCode;
        UUID uuid2 = authReply.sessionID;
        Intrinsics.checkNotNull(uuid2);
        this.sessionID = uuid2;
        this.socketAddress = new InetSocketAddress(authReply.simAddress, authReply.simPort);
    }
}
