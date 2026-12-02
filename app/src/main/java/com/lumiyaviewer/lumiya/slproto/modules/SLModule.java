package com.lumiyaviewer.lumiya.slproto.modules;

import com.lumiyaviewer.lumiya.eventbus.EventBus;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.SLCircuitInfo;
import com.lumiyaviewer.lumiya.slproto.SLGridConnection;
import com.lumiyaviewer.lumiya.slproto.SLMessage;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SLModule.kt */
/* JADX INFO: loaded from: classes20.dex */
@Metadata(d1 = {"\u0000:\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0016\u0018\u00002\u00020\u0001B\u000f\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\b\u0010\u001a\u001a\u00020\u001bH\u0016J\b\u0010\u001c\u001a\u00020\u001bH\u0016J\b\u0010\u001d\u001a\u00020\u001bH\u0016J\u000e\u0010\u001e\u001a\u00020\u001b2\u0006\u0010\u001f\u001a\u00020 J\u0006\u0010!\u001a\u00020\tR\u001a\u0010\u0002\u001a\u00020\u0003X\u0084.¢\u0006\u000e\n\u0000\u001a\u0004\b\u0005\u0010\u0006\"\u0004\b\u0007\u0010\u0004R\u001c\u0010\b\u001a\u00020\t8EX\u0084.¢\u0006\u000e\n\u0000\u001a\u0004\b\n\u0010\u000b\"\u0004\b\f\u0010\rR\u001a\u0010\u000e\u001a\u00020\u000fX\u0084\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0010\u0010\u0011\"\u0004\b\u0012\u0010\u0013R\u001c\u0010\u0014\u001a\u0004\u0018\u00010\u0015X\u0084\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0016\u0010\u0017\"\u0004\b\u0018\u0010\u0019¨\u0006\""}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/SLModule;", "", "agentCircuit", "Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;", "(Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;)V", "getAgentCircuit", "()Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;", "setAgentCircuit", "circuitInfo", "Lcom/lumiyaviewer/lumiya/slproto/SLCircuitInfo;", "getCircuitInfoField", "()Lcom/lumiyaviewer/lumiya/slproto/SLCircuitInfo;", "setCircuitInfo", "(Lcom/lumiyaviewer/lumiya/slproto/SLCircuitInfo;)V", "eventBus", "Lcom/lumiyaviewer/lumiya/eventbus/EventBus;", "getEventBus", "()Lcom/lumiyaviewer/lumiya/eventbus/EventBus;", "setEventBus", "(Lcom/lumiyaviewer/lumiya/eventbus/EventBus;)V", "gridConn", "Lcom/lumiyaviewer/lumiya/slproto/SLGridConnection;", "getGridConn", "()Lcom/lumiyaviewer/lumiya/slproto/SLGridConnection;", "setGridConn", "(Lcom/lumiyaviewer/lumiya/slproto/SLGridConnection;)V", "HandleCircuitReady", "", "HandleCloseCircuit", "HandleGlobalOptionsChange", "SendMessage", "message", "Lcom/lumiyaviewer/lumiya/slproto/SLMessage;", "getCircuitInfo", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SLModule {
    protected SLAgentCircuit agentCircuit;
    protected SLCircuitInfo circuitInfo;
    private EventBus eventBus;
    private SLGridConnection gridConn;

    protected final SLAgentCircuit getAgentCircuit() {
        SLAgentCircuit sLAgentCircuit = this.agentCircuit;
        if (sLAgentCircuit != null) {
            return sLAgentCircuit;
        }
        Intrinsics.throwUninitializedPropertyAccessException("agentCircuit");
        return null;
    }

    protected final void setAgentCircuit(SLAgentCircuit sLAgentCircuit) {
        Intrinsics.checkNotNullParameter(sLAgentCircuit, "<set-?>");
        this.agentCircuit = sLAgentCircuit;
    }

    protected final SLCircuitInfo getCircuitInfoField() {
        SLCircuitInfo sLCircuitInfo = this.circuitInfo;
        if (sLCircuitInfo != null) {
            return sLCircuitInfo;
        }
        Intrinsics.throwUninitializedPropertyAccessException("circuitInfo");
        return null;
    }

    protected final void setCircuitInfo(SLCircuitInfo sLCircuitInfo) {
        Intrinsics.checkNotNullParameter(sLCircuitInfo, "<set-?>");
        this.circuitInfo = sLCircuitInfo;
    }

    protected final EventBus getEventBus() {
        return this.eventBus;
    }

    protected final void setEventBus(EventBus eventBus) {
        Intrinsics.checkNotNullParameter(eventBus, "<set-?>");
        this.eventBus = eventBus;
    }

    protected final SLGridConnection getGridConn() {
        return this.gridConn;
    }

    protected final void setGridConn(SLGridConnection sLGridConnection) {
        this.gridConn = sLGridConnection;
    }

    public SLModule(SLAgentCircuit agentCircuit) {
        Intrinsics.checkNotNullParameter(agentCircuit, "agentCircuit");
        this.eventBus = EventBus.INSTANCE.getInstance();
        setAgentCircuit(agentCircuit);
        setCircuitInfo(agentCircuit.getCircuitInfo());
        this.gridConn = agentCircuit.getGridConnection();
        agentCircuit.RegisterMessageHandler(this);
    }

    public void HandleCircuitReady() {
    }

    public void HandleCloseCircuit() {
    }

    public void HandleGlobalOptionsChange() {
    }

    public final void SendMessage(SLMessage message) {
        Intrinsics.checkNotNullParameter(message, "message");
        getAgentCircuit().SendMessage(message);
    }

    public final SLCircuitInfo getCircuitInfo() {
        return getCircuitInfoField();
    }
}
