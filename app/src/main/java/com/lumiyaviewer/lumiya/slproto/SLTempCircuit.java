package com.lumiyaviewer.lumiya.slproto;

import com.lumiyaviewer.lumiya.slproto.auth.SLAuthReply;
import com.lumiyaviewer.lumiya.slproto.messages.UseCircuitCode;
import java.io.IOException;
import java.util.LinkedList;
import java.util.List;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SLTempCircuit.kt */
/* JADX INFO: loaded from: classes20.dex */
@Metadata(d1 = {"\u00000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010!\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0006\b\u0016\u0018\u00002\u00020\u0001B\u001d\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007¢\u0006\u0002\u0010\bJ\u0010\u0010\f\u001a\u00020\r2\u0006\u0010\u000e\u001a\u00020\u000bH\u0016J\b\u0010\u000f\u001a\u00020\rH\u0016J\b\u0010\u0010\u001a\u00020\rH\u0016J\u0006\u0010\u0011\u001a\u00020\rJ\f\u0010\u0012\u001a\b\u0012\u0004\u0012\u00020\u000b0\nR\u0014\u0010\t\u001a\b\u0012\u0004\u0012\u00020\u000b0\nX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u0013"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/SLTempCircuit;", "Lcom/lumiyaviewer/lumiya/slproto/SLCircuit;", "gridConnection", "Lcom/lumiyaviewer/lumiya/slproto/SLGridConnection;", "circuitInfo", "Lcom/lumiyaviewer/lumiya/slproto/SLCircuitInfo;", "authReply", "Lcom/lumiyaviewer/lumiya/slproto/auth/SLAuthReply;", "(Lcom/lumiyaviewer/lumiya/slproto/SLGridConnection;Lcom/lumiyaviewer/lumiya/slproto/SLCircuitInfo;Lcom/lumiyaviewer/lumiya/slproto/auth/SLAuthReply;)V", "pendingMessages", "", "Lcom/lumiyaviewer/lumiya/slproto/SLMessage;", "DefaultMessageHandler", "", "message", "ProcessNetworkError", "ProcessTimeout", "SendUseCode", "getPendingMessages", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SLTempCircuit extends SLCircuit {
    private List<SLMessage> pendingMessages;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public SLTempCircuit(SLGridConnection gridConnection, SLCircuitInfo circuitInfo, SLAuthReply authReply) throws IOException {
        super(gridConnection, circuitInfo, authReply, null);
        Intrinsics.checkNotNullParameter(gridConnection, "gridConnection");
        Intrinsics.checkNotNullParameter(circuitInfo, "circuitInfo");
        Intrinsics.checkNotNullParameter(authReply, "authReply");
        this.pendingMessages = new LinkedList();
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLCircuit, com.lumiyaviewer.lumiya.slproto.messages.SLMessageHandler
    public void DefaultMessageHandler(SLMessage message) {
        Intrinsics.checkNotNullParameter(message, "message");
        this.pendingMessages.add(message);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLCircuit
    public void ProcessNetworkError() {
        getGridConn().removeTempCircuit(this);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLCircuit
    public void ProcessTimeout() {
        getGridConn().removeTempCircuit(this);
    }

    public final void SendUseCode() {
        UseCircuitCode useCircuitCode = new UseCircuitCode();
        useCircuitCode.CircuitCode_Field.Code = getCircuitInfo().circuitCode;
        useCircuitCode.CircuitCode_Field.SessionID = getCircuitInfo().sessionID;
        useCircuitCode.CircuitCode_Field.ID = getCircuitInfo().agentID;
        useCircuitCode.setReliable(true);
        SendMessage(useCircuitCode);
    }

    public final List<SLMessage> getPendingMessages() {
        return this.pendingMessages;
    }
}
