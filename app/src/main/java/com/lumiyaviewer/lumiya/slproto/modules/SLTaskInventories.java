package com.lumiyaviewer.lumiya.slproto.modules;

import com.google.common.collect.ImmutableList;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.react.AsyncRequestHandler;
import com.lumiyaviewer.lumiya.react.RequestHandler;
import com.lumiyaviewer.lumiya.react.ResultHandler;
import com.lumiyaviewer.lumiya.react.SimpleRequestHandler;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.SLGridConnection;
import com.lumiyaviewer.lumiya.slproto.SLMessage;
import com.lumiyaviewer.lumiya.slproto.handler.SLMessageHandler;
import com.lumiyaviewer.lumiya.slproto.inventory.SLInventoryEntry;
import com.lumiyaviewer.lumiya.slproto.inventory.SLTaskInventory;
import com.lumiyaviewer.lumiya.slproto.messages.ReplyTaskInventory;
import com.lumiyaviewer.lumiya.slproto.messages.RequestTaskInventory;
import com.lumiyaviewer.lumiya.slproto.modules.xfer.ELLPath;
import com.lumiyaviewer.lumiya.slproto.modules.xfer.SLXfer;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.utils.SimpleStringParser;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: SLTaskInventories.kt */
/* JADX INFO: loaded from: classes20.dex */
@Metadata(d1 = {"\u0000T\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u0012\n\u0002\b\u0003\b\u0016\u0018\u0000 \u001d2\u00020\u00012\u00020\u0002:\u0001\u001dB\u000f\b\u0016\u0012\u0006\u0010\u0003\u001a\u00020\u0004¢\u0006\u0002\u0010\u0005J\b\u0010\u000e\u001a\u00020\u000fH\u0016J\u0010\u0010\u0010\u001a\u00020\u000f2\u0006\u0010\u0011\u001a\u00020\u0012H\u0007J\u000e\u0010\u0013\u001a\u00020\u000f2\u0006\u0010\u0014\u001a\u00020\bJ&\u0010\u0015\u001a\u00020\u000f2\b\u0010\u0016\u001a\u0004\u0018\u00010\u00172\b\u0010\u0018\u001a\u0004\u0018\u00010\u00192\b\u0010\u001a\u001a\u0004\u0018\u00010\u001bH\u0016J\u0012\u0010\u001c\u001a\u00020\u000b2\b\u0010\u001a\u001a\u0004\u0018\u00010\u001bH\u0002R\u0014\u0010\u0006\u001a\b\u0012\u0004\u0012\u00020\b0\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u001c\u0010\t\u001a\u0010\u0012\u0004\u0012\u00020\b\u0012\u0004\u0012\u00020\u000b\u0018\u00010\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\f\u001a\u0004\u0018\u00010\rX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u001e"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/SLTaskInventories;", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLModule;", "Lcom/lumiyaviewer/lumiya/slproto/modules/xfer/SLXfer$SLXferCompletionListener;", "sLAgentCircuit", "Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;", "(Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;)V", "requestHandler", "Lcom/lumiyaviewer/lumiya/react/RequestHandler;", "", "resultHandler", "Lcom/lumiyaviewer/lumiya/react/ResultHandler;", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLTaskInventory;", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "HandleCloseCircuit", "", "HandleReplyTaskInventory", "replyTaskInventory", "Lcom/lumiyaviewer/lumiya/slproto/messages/ReplyTaskInventory;", "RequestTaskInventory", "i", "onXferComplete", "obj", "", "str", "", "bArr", "", "parseTaskInventory", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SLTaskInventories extends SLModule implements SLXfer.SLXferCompletionListener {
    private static final String DELIM_ANY = " \t\n";
    private static final String DELIM_EOL = "\n";
    private final RequestHandler<Integer> requestHandler;
    private final ResultHandler<Integer, SLTaskInventory> resultHandler;
    private final UserManager userManager;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public SLTaskInventories(SLAgentCircuit sLAgentCircuit) {
        super(sLAgentCircuit);
        Intrinsics.checkNotNullParameter(sLAgentCircuit, "sLAgentCircuit");
        this.requestHandler = new AsyncRequestHandler(sLAgentCircuit, new SimpleRequestHandler<Integer>() { // from class: com.lumiyaviewer.lumiya.slproto.modules.SLTaskInventories.1
            @Override // com.lumiyaviewer.lumiya.react.RequestHandler
            public void onRequest(Integer num) {
                SLTaskInventories.this.RequestTaskInventory(num);
            }
        });
        this.userManager = UserManager.INSTANCE.getUserManager(sLAgentCircuit.getAgentUUID());
        if (this.userManager != null) {
            this.resultHandler = this.userManager.getObjectsManager().getTaskInventoryRequestSource().attachRequestHandler(this.requestHandler);
        } else {
            this.resultHandler = null;
        }
    }

    public final void RequestTaskInventory(int i) {
        Debug.Printf("taskID = %d", Integer.valueOf(i));
        RequestTaskInventory requestTaskInventory = new RequestTaskInventory();
        requestTaskInventory.AgentData_Field.AgentID = getCircuitInfoField().agentID;
        requestTaskInventory.AgentData_Field.SessionID = getCircuitInfoField().sessionID;
        requestTaskInventory.InventoryData_Field.LocalID = i;
        requestTaskInventory.setReliable(true);
        SendMessage(requestTaskInventory);
    }

    private final SLTaskInventory parseTaskInventory(byte[] bArr) {
        if (bArr == null) {
            return new SLTaskInventory();
        }
        try {
            ImmutableList.Builder builder = ImmutableList.builder();
            SimpleStringParser simpleStringParser = new SimpleStringParser(SLMessage.INSTANCE.stringFromVariableUTF(bArr), DELIM_ANY);
            while (!simpleStringParser.endOfString()) {
                String nextToken = simpleStringParser.nextToken(DELIM_ANY);
                Debug.Printf("TaskInventory: got token: '%s'", nextToken);
                if (StringsKt.equals(nextToken, "inv_object", true)) {
                    simpleStringParser.nextToken(DELIM_EOL);
                    simpleStringParser.expectToken("{", DELIM_EOL);
                    while (!simpleStringParser.nextToken(DELIM_EOL).equals("}")) {
                    }
                } else if (StringsKt.equals(nextToken, "inv_item", true)) {
                    simpleStringParser.getIntToken(DELIM_EOL);
                    builder.add(SLInventoryEntry.INSTANCE.parseString(simpleStringParser));
                }
            }
            ImmutableList immutableListBuild = builder.build();
            Intrinsics.checkNotNullExpressionValue(immutableListBuild, "build(...)");
            return new SLTaskInventory(immutableListBuild);
        } catch (SimpleStringParser.StringParsingException e) {
            Debug.Warning(e);
            return new SLTaskInventory();
        }
    }

    @Override // com.lumiyaviewer.lumiya.slproto.modules.SLModule
    public void HandleCloseCircuit() {
        if (this.userManager != null) {
            this.userManager.getObjectsManager().getTaskInventoryRequestSource().detachRequestHandler(this.requestHandler);
        }
        super.HandleCloseCircuit();
    }

    @SLMessageHandler
    public final void HandleReplyTaskInventory(ReplyTaskInventory replyTaskInventory) {
        Intrinsics.checkNotNullParameter(replyTaskInventory, "replyTaskInventory");
        String stringFromVariableOEM = SLMessage.INSTANCE.stringFromVariableOEM(replyTaskInventory.InventoryData_Field.Filename);
        Debug.Printf("taskID = %s, serial = %d, filename = '%s'", String.valueOf(replyTaskInventory.InventoryData_Field.TaskID), Integer.valueOf(replyTaskInventory.InventoryData_Field.Serial), stringFromVariableOEM);
        if (!Intrinsics.areEqual(stringFromVariableOEM, "")) {
            SLModules modules = getAgentCircuit().getModules();
            Intrinsics.checkNotNull(modules);
            modules.getXferManager().RequestXfer(stringFromVariableOEM, ELLPath.LL_PATH_CACHE, true, this, replyTaskInventory.InventoryData_Field.TaskID);
        } else if (this.resultHandler != null) {
            ResultHandler<Integer, SLTaskInventory> resultHandler = this.resultHandler;
            SLGridConnection gridConnection = getAgentCircuit().getGridConnection();
            Intrinsics.checkNotNull(gridConnection);
            resultHandler.onResultData(Integer.valueOf(gridConnection.parcelInfo.getObjectLocalID(replyTaskInventory.InventoryData_Field.TaskID)), new SLTaskInventory());
        }
    }

    @Override // com.lumiyaviewer.lumiya.slproto.modules.xfer.SLXfer.SLXferCompletionListener
    public void onXferComplete(Object obj, String str, byte[] bArr) {
        if (obj instanceof UUID) {
            Intrinsics.checkNotNull(bArr);
            Debug.Printf("onXferComplete with file = '%s', data length = %d", str, Integer.valueOf(bArr.length));
            SLTaskInventory parseTaskInventory = parseTaskInventory(bArr);
            Debug.Printf("task inventory count = %d", Integer.valueOf(parseTaskInventory.entries.size()));
            if (this.resultHandler != null) {
                ResultHandler<Integer, SLTaskInventory> resultHandler = this.resultHandler;
                SLGridConnection gridConnection = getAgentCircuit().getGridConnection();
                Intrinsics.checkNotNull(gridConnection);
                resultHandler.onResultData(Integer.valueOf(gridConnection.parcelInfo.getObjectLocalID((UUID) obj)), parseTaskInventory);
            }
        }
    }
}
