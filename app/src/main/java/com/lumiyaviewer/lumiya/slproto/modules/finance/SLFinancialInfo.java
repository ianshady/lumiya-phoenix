package com.lumiyaviewer.lumiya.slproto.modules.finance;

import com.google.common.logging.nano.Vr;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.dao.MoneyTransaction;
import com.lumiyaviewer.lumiya.dao.MoneyTransactionDao;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.SLMessage;
import com.lumiyaviewer.lumiya.slproto.events.SLBalanceChangedEvent;
import com.lumiyaviewer.lumiya.slproto.handler.SLMessageHandler;
import com.lumiyaviewer.lumiya.slproto.messages.EconomyData;
import com.lumiyaviewer.lumiya.slproto.messages.EconomyDataRequest;
import com.lumiyaviewer.lumiya.slproto.messages.MoneyBalanceReply;
import com.lumiyaviewer.lumiya.slproto.messages.MoneyBalanceRequest;
import com.lumiyaviewer.lumiya.slproto.messages.MoneyTransferRequest;
import com.lumiyaviewer.lumiya.slproto.modules.SLModule;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.utils.UUIDPool;
import java.util.Date;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SLFinancialInfo.kt */
/* JADX INFO: loaded from: classes13.dex */
@Metadata(d1 = {"\u0000^\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\n\b\u0016\u0018\u0000 *2\u00020\u0001:\u0001*B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u0006\u0010\u0011\u001a\u00020\u0012J\u0018\u0010\u0013\u001a\u00020\u00122\b\u0010\u0014\u001a\u0004\u0018\u00010\u00152\u0006\u0010\u0016\u001a\u00020\u0006J\"\u0010\u0017\u001a\u00020\u00122\b\u0010\u0014\u001a\u0004\u0018\u00010\u00152\u0006\u0010\u0016\u001a\u00020\u00062\b\u0010\u0018\u001a\u0004\u0018\u00010\u0019J\b\u0010\u001a\u001a\u00020\u0012H\u0016J\b\u0010\u001b\u001a\u00020\u0012H\u0016J\u0010\u0010\u001c\u001a\u00020\u00122\u0006\u0010\u001d\u001a\u00020\u001eH\u0007J\u0010\u0010\u001f\u001a\u00020\u00122\u0006\u0010 \u001a\u00020!H\u0007J \u0010\"\u001a\u00020\u00122\b\u0010\u0014\u001a\u0004\u0018\u00010\u00152\u0006\u0010\u0016\u001a\u00020\u00062\u0006\u0010#\u001a\u00020\u0006J\b\u0010$\u001a\u00020\u0012H\u0002J\u0006\u0010%\u001a\u00020\u0006J\u0006\u0010&\u001a\u00020\bJ\u0006\u0010'\u001a\u00020\u0006J\u0006\u0010(\u001a\u00020\u0012J\u0010\u0010)\u001a\u00020\u00122\u0006\u0010\u0016\u001a\u00020\u0006H\u0002R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u000b\u001a\u0004\u0018\u00010\fX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u000eX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u000f\u001a\u0004\u0018\u00010\u0010X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006+"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/finance/SLFinancialInfo;", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLModule;", "sLAgentCircuit", "Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;", "(Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;)V", "balance", "", "balanceKnown", "", "balanceLock", "", "moneyTransactionDao", "Lcom/lumiyaviewer/lumiya/dao/MoneyTransactionDao;", "uploadCost", "Ljava/util/concurrent/atomic/AtomicInteger;", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "AskForMoneyBalance", "", "DoPayObject", "uuid", "Ljava/util/UUID;", "i", "DoPayUser", "str", "", "HandleCircuitReady", "HandleCloseCircuit", "HandleEconomyData", "economyData", "Lcom/lumiyaviewer/lumiya/slproto/messages/EconomyData;", "HandleMoneyBalanceReply", "moneyBalanceReply", "Lcom/lumiyaviewer/lumiya/slproto/messages/MoneyBalanceReply;", "RecordChatEvent", "i2", "RequestEconomyData", "getBalance", "getBalanceKnown", "getUploadCost", "reset", "setKnownBalance", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SLFinancialInfo extends SLModule {
    private static final int DEFAULT_UPLOAD_COST = 10;
    private int balance;
    private boolean balanceKnown;
    private final Object balanceLock;
    private final MoneyTransactionDao moneyTransactionDao;
    private final AtomicInteger uploadCost;
    private final UserManager userManager;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public SLFinancialInfo(SLAgentCircuit sLAgentCircuit) {
        super(sLAgentCircuit);
        Intrinsics.checkNotNullParameter(sLAgentCircuit, "sLAgentCircuit");
        this.balanceLock = new Object();
        this.uploadCost = new AtomicInteger(10);
        this.userManager = UserManager.INSTANCE.getUserManager(sLAgentCircuit.getAgentUUID());
        if (this.userManager == null) {
            this.moneyTransactionDao = null;
        } else {
            this.moneyTransactionDao = this.userManager.getDaoSession().getMoneyTransactionDao();
            this.userManager.getBalanceManager().setFinancialInfo(this);
        }
    }

    private final void RequestEconomyData() {
        EconomyDataRequest economyDataRequest = new EconomyDataRequest();
        economyDataRequest.setReliable(true);
        SendMessage(economyDataRequest);
    }

    private final void setKnownBalance(int i) {
        synchronized (this.balanceLock) {
            this.balanceKnown = true;
            this.balance = i;
            Unit unit = Unit.INSTANCE;
        }
        if (this.userManager != null) {
            this.userManager.getBalanceManager().updateBalance(i);
        }
    }

    public final void AskForMoneyBalance() {
        MoneyBalanceRequest moneyBalanceRequest = new MoneyBalanceRequest();
        moneyBalanceRequest.AgentData_Field.AgentID = getCircuitInfoField().agentID;
        moneyBalanceRequest.AgentData_Field.SessionID = getCircuitInfoField().sessionID;
        moneyBalanceRequest.MoneyData_Field.TransactionID = new UUID(0L, 0L);
        moneyBalanceRequest.setReliable(true);
        SendMessage(moneyBalanceRequest);
    }

    public final void DoPayObject(UUID uuid, int i) {
        /* BUILD 9.201: @pay=n. */
        try {
            if (!getAgentCircuit().getModules().getRlvController()
                    .canPay9201()) {
                return;
            }
        } catch (Exception ignored) {
        }
        MoneyTransferRequest moneyTransferRequest = new MoneyTransferRequest();
        moneyTransferRequest.AgentData_Field.AgentID = getCircuitInfoField().agentID;
        moneyTransferRequest.AgentData_Field.SessionID = getCircuitInfoField().sessionID;
        moneyTransferRequest.MoneyData_Field.SourceID = getCircuitInfoField().agentID;
        moneyTransferRequest.MoneyData_Field.DestID = uuid;
        moneyTransferRequest.MoneyData_Field.Flags = 0;
        moneyTransferRequest.MoneyData_Field.Amount = i;
        moneyTransferRequest.MoneyData_Field.AggregatePermInventory = 0;
        moneyTransferRequest.MoneyData_Field.AggregatePermNextOwner = 0;
        moneyTransferRequest.MoneyData_Field.Description = SLMessage.INSTANCE.stringToVariableOEM("");
        moneyTransferRequest.MoneyData_Field.TransactionType = 5008;
        moneyTransferRequest.setReliable(true);
        SendMessage(moneyTransferRequest);
    }

    public final void DoPayUser(UUID uuid, int i, String str) {
        /* BUILD 9.201: @pay=n. */
        try {
            if (!getAgentCircuit().getModules().getRlvController()
                    .canPay9201()) {
                return;
            }
        } catch (Exception ignored) {
        }
        MoneyTransferRequest moneyTransferRequest = new MoneyTransferRequest();
        moneyTransferRequest.AgentData_Field.AgentID = getCircuitInfoField().agentID;
        moneyTransferRequest.AgentData_Field.SessionID = getCircuitInfoField().sessionID;
        moneyTransferRequest.MoneyData_Field.SourceID = getCircuitInfoField().agentID;
        moneyTransferRequest.MoneyData_Field.DestID = uuid;
        moneyTransferRequest.MoneyData_Field.Flags = 0;
        moneyTransferRequest.MoneyData_Field.Amount = i;
        moneyTransferRequest.MoneyData_Field.AggregatePermInventory = 0;
        moneyTransferRequest.MoneyData_Field.AggregatePermNextOwner = 0;
        moneyTransferRequest.MoneyData_Field.Description = SLMessage.INSTANCE.stringToVariableOEM(str);
        moneyTransferRequest.MoneyData_Field.TransactionType = Vr.VREvent.EventType.LULLABY_UNMUTE;
        moneyTransferRequest.setReliable(true);
        SendMessage(moneyTransferRequest);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.modules.SLModule
    public void HandleCircuitReady() {
        super.HandleCircuitReady();
        AskForMoneyBalance();
        RequestEconomyData();
    }

    @Override // com.lumiyaviewer.lumiya.slproto.modules.SLModule
    public void HandleCloseCircuit() {
        if (this.userManager != null) {
            this.userManager.getBalanceManager().clearFinancialInfo(this);
        }
        super.HandleCloseCircuit();
    }

    @SLMessageHandler
    public final void HandleEconomyData(EconomyData economyData) {
        Intrinsics.checkNotNullParameter(economyData, "economyData");
        this.uploadCost.set(economyData.Info_Field.PriceUpload);
        Debug.Printf("Upload: upload cost %d", Integer.valueOf(this.uploadCost.get()));
    }

    @SLMessageHandler
    public final void HandleMoneyBalanceReply(MoneyBalanceReply moneyBalanceReply) {
        int i;
        UUID uuid;
        UUID uuid2;
        UUID uuid3;
        Intrinsics.checkNotNullParameter(moneyBalanceReply, "moneyBalanceReply");
        SLBalanceChangedEvent sLBalanceChangedEvent = new SLBalanceChangedEvent(this.balanceKnown, this.balance, moneyBalanceReply.MoneyData_Field.MoneyBalance);
        setKnownBalance(moneyBalanceReply.MoneyData_Field.MoneyBalance);
        if (sLBalanceChangedEvent.oldBalanceValid && sLBalanceChangedEvent.oldBalance != sLBalanceChangedEvent.newBalance) {
            if (Intrinsics.areEqual(moneyBalanceReply.TransactionInfo_Field.SourceID, getCircuitInfoField().agentID)) {
                if (!moneyBalanceReply.TransactionInfo_Field.IsDestGroup) {
                    uuid3 = moneyBalanceReply.TransactionInfo_Field.DestID;
                } else {
                    uuid3 = null;
                }
                uuid = uuid3;
                i = -moneyBalanceReply.TransactionInfo_Field.Amount;
            } else if (Intrinsics.areEqual(moneyBalanceReply.TransactionInfo_Field.DestID, getCircuitInfoField().agentID)) {
                if (!moneyBalanceReply.TransactionInfo_Field.IsSourceGroup) {
                    uuid2 = moneyBalanceReply.TransactionInfo_Field.SourceID;
                } else {
                    uuid2 = null;
                }
                uuid = uuid2;
                i = moneyBalanceReply.TransactionInfo_Field.Amount;
            } else {
                i = sLBalanceChangedEvent.newBalance - sLBalanceChangedEvent.oldBalance;
                uuid = null;
            }
            getAgentCircuit().GenerateChatMoneyEvent((uuid == null || !Intrinsics.areEqual(uuid, UUIDPool.ZeroUUID)) ? uuid : null, i, sLBalanceChangedEvent.newBalance);
        }
        getEventBus().publish(sLBalanceChangedEvent);
    }

    public final void RecordChatEvent(UUID uuid, int i, int i2) {
        if (this.moneyTransactionDao != null) {
            this.moneyTransactionDao.insert(new MoneyTransaction(null, new Date(), uuid, i, i2));
            if (this.userManager != null) {
                this.userManager.getBalanceManager().updateMoneyTransactions();
            }
        }
    }

    public final int getBalance() {
        int i;
        synchronized (this.balanceLock) {
            i = this.balance;
        }
        return i;
    }

    public final boolean getBalanceKnown() {
        boolean z;
        synchronized (this.balanceLock) {
            z = this.balanceKnown;
        }
        return z;
    }

    public final int getUploadCost() {
        return this.uploadCost.get();
    }

    public final void reset() {
        synchronized (this.balanceLock) {
            this.balanceKnown = false;
            this.balance = 0;
            Unit unit = Unit.INSTANCE;
        }
    }
}
