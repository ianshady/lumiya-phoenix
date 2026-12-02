package com.lumiyaviewer.lumiya.slproto.modules;

import androidx.core.view.InputDeviceCompat;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.SLMessage;
import com.lumiyaviewer.lumiya.slproto.events.SLTeleportResultEvent;
import com.lumiyaviewer.lumiya.slproto.handler.SLMessageHandler;
import com.lumiyaviewer.lumiya.slproto.messages.FindAgent;
import com.lumiyaviewer.lumiya.slproto.messages.MapBlockReply;
import com.lumiyaviewer.lumiya.slproto.messages.MapNameRequest;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: SLWorldMap.kt */
/* JADX INFO: loaded from: classes20.dex */
@Metadata(d1 = {"\u0000D\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0007\b\u0016\u0018\u00002\u00020\u0001B\u000f\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u0006\u0010\r\u001a\u00020\u000eJ\u0010\u0010\u000f\u001a\u00020\u000e2\u0006\u0010\u0010\u001a\u00020\u0011H\u0007J\u0010\u0010\u0012\u001a\u00020\u000e2\u0006\u0010\u0013\u001a\u00020\u0014H\u0007J\u000e\u0010\u0015\u001a\u00020\u00162\u0006\u0010\u0017\u001a\u00020\fJ&\u0010\u0018\u001a\u00020\u00162\u0006\u0010\u0019\u001a\u00020\u00062\u0006\u0010\u001a\u001a\u00020\b2\u0006\u0010\u001b\u001a\u00020\b2\u0006\u0010\u001c\u001a\u00020\bR\u0010\u0010\u0005\u001a\u0004\u0018\u00010\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u000b\u001a\u0004\u0018\u00010\fX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u001d"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/SLWorldMap;", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLModule;", "sLAgentCircuit", "Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;", "(Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;)V", "teleportTargetName", "", "teleportTargetX", "", "teleportTargetY", "teleportTargetZ", "teleportToAgentUUID", "Ljava/util/UUID;", "CancelPendingTeleports", "", "HandleFindAgent", "findAgent", "Lcom/lumiyaviewer/lumiya/slproto/messages/FindAgent;", "HandleMapBlockReply", "mapBlockReply", "Lcom/lumiyaviewer/lumiya/slproto/messages/MapBlockReply;", "TeleportToAgent", "", "uuid", "TeleportToRegionByName", "str", "i", "i2", "i3", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SLWorldMap extends SLModule {
    private String teleportTargetName;
    private int teleportTargetX;
    private int teleportTargetY;
    private int teleportTargetZ;
    private UUID teleportToAgentUUID;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public SLWorldMap(SLAgentCircuit sLAgentCircuit) {
        super(sLAgentCircuit);
        Intrinsics.checkNotNullParameter(sLAgentCircuit, "sLAgentCircuit");
    }

    public final void CancelPendingTeleports() {
        this.teleportToAgentUUID = null;
        this.teleportTargetName = null;
    }

    /* JADX WARN: Code duplicated, block: B:22:0x008f  */
    @SLMessageHandler
    public final void HandleFindAgent(FindAgent findAgent) {
        Intrinsics.checkNotNullParameter(findAgent, "findAgent");
        if (this.teleportToAgentUUID == null || !Intrinsics.areEqual(findAgent.AgentBlock_Field.Prey, this.teleportToAgentUUID)) {
            return;
        }
        Debug.Printf("FindAgent: hunter %s prey %s", String.valueOf(findAgent.AgentBlock_Field.Hunter), String.valueOf(findAgent.AgentBlock_Field.Prey));
        for (FindAgent.LocationBlock locationBlock : findAgent.LocationBlock_Fields) {
            Debug.Printf("FindAgent: GlobalX %f GlobalY %f", Double.valueOf(locationBlock.GlobalX), Double.valueOf(locationBlock.GlobalY));
        }
        if (findAgent.LocationBlock_Fields.size() > 0) {
            double d = findAgent.LocationBlock_Fields.get(0).GlobalX;
            double d2 = findAgent.LocationBlock_Fields.get(0).GlobalY;
            if (d == 0.0d) {
                if (!(d2 == 0.0d)) {
                    int floorX = (int) Math.floor(d);
                    int i = floorX & 255;
                    int floorY = (int) Math.floor(d2);
                    int floor2 = floorY & 255;
                    long j = (((long) (floorX & InputDeviceCompat.SOURCE_ANY)) << 32) | (((long) (floorY & InputDeviceCompat.SOURCE_ANY)) & 4294967295L);
                    Debug.Printf("Initiating teleport to regionHandle 0x%x x %d y %d", Long.valueOf(j), Integer.valueOf(i), Integer.valueOf(floor2));
                    getAgentCircuit().TeleportToRegion(j, i, floor2, 0);
                }
            } else {
                int floorX2 = (int) Math.floor(d);
                int i2 = floorX2 & 255;
                int floorY2 = (int) Math.floor(d2);
                int floor3 = floorY2 & 255;
                long j2 = (((long) (floorX2 & InputDeviceCompat.SOURCE_ANY)) << 32) | (((long) (floorY2 & InputDeviceCompat.SOURCE_ANY)) & 4294967295L);
                Debug.Printf("Initiating teleport to regionHandle 0x%x x %d y %d", Long.valueOf(j2), Integer.valueOf(i2), Integer.valueOf(floor3));
                getAgentCircuit().TeleportToRegion(j2, i2, floor3, 0);
            }
        }
        this.teleportToAgentUUID = null;
    }

    @SLMessageHandler
    public final void HandleMapBlockReply(MapBlockReply mapBlockReply) {
        Intrinsics.checkNotNullParameter(mapBlockReply, "mapBlockReply");
        boolean z = false;
        boolean z2 = false;
        for (MapBlockReply.Data data : mapBlockReply.Data_Fields) {
            String stringFromVariableOEM = SLMessage.INSTANCE.stringFromVariableOEM(data.Name);
            long j = (((long) (data.X * 256)) << 32) | (((long) (data.Y * 256)) & 4294967295L);
            if (this.teleportTargetName != null) {
                String str = this.teleportTargetName;
                Intrinsics.checkNotNull(str);
                if (StringsKt.equals(str, stringFromVariableOEM, true)) {
                    if (j != 0) {
                        Debug.Log("HandleMapBlockReply: regionName = '" + stringFromVariableOEM + "', X = " + data.X + " Y = " + data.Y);
                        getAgentCircuit().TeleportToRegion(j, this.teleportTargetX, this.teleportTargetY, this.teleportTargetZ);
                        this.teleportTargetName = null;
                        z2 = true;
                    } else {
                        z = true;
                    }
                }
            }
        }
        if (this.teleportTargetName == null || !z || z2) {
            return;
        }
        this.teleportTargetName = null;
        getEventBus().publish(new SLTeleportResultEvent(false, "Destination region not found."));
    }

    public final boolean TeleportToAgent(UUID uuid) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        SLModules modules = getAgentCircuit().getModules();
        Intrinsics.checkNotNull(modules);
        if (!modules.getRlvController().canTeleportToLocation()) {
            return false;
        }
        this.teleportToAgentUUID = uuid;
        FindAgent findAgent = new FindAgent();
        findAgent.AgentBlock_Field.Hunter = getCircuitInfoField().agentID;
        findAgent.AgentBlock_Field.Prey = uuid;
        try {
            FindAgent.AgentBlock agentBlock = findAgent.AgentBlock_Field;
            InetAddress byAddress = Inet4Address.getByAddress(new byte[]{0, 0, 0, 0});
            Intrinsics.checkNotNull(byAddress, "null cannot be cast to non-null type java.net.Inet4Address");
            agentBlock.SpaceIP = (Inet4Address) byAddress;
            findAgent.LocationBlock_Fields.add(new FindAgent.LocationBlock());
            findAgent.setReliable(true);
            SendMessage(findAgent);
            return true;
        } catch (UnknownHostException e) {
            return false;
        }
    }

    public final boolean TeleportToRegionByName(String str, int i, int i2, int i3) {
        Intrinsics.checkNotNullParameter(str, "str");
        SLModules modules = getAgentCircuit().getModules();
        Intrinsics.checkNotNull(modules);
        if (!modules.getRlvController().canTeleportToLocation()) {
            return false;
        }
        this.teleportTargetName = str;
        this.teleportTargetX = i;
        this.teleportTargetY = i2;
        this.teleportTargetZ = i3;
        MapNameRequest mapNameRequest = new MapNameRequest();
        mapNameRequest.AgentData_Field.AgentID = getCircuitInfoField().agentID;
        mapNameRequest.AgentData_Field.SessionID = getCircuitInfoField().sessionID;
        mapNameRequest.NameData_Field.Name = SLMessage.INSTANCE.stringToVariableOEM(str);
        mapNameRequest.setReliable(true);
        SendMessage(mapNameRequest);
        return true;
    }
}
