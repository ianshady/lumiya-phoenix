package com.lumiyaviewer.lumiya.dao;

import java.util.Date;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;

/* JADX INFO: compiled from: MoneyTransaction.kt */
/* JADX INFO: loaded from: classes18.dex */
@Metadata(d1 = {"\u0000$\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\t\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0016\u0018\u00002\u00020\u0001B?\b\u0007\u0012\n\b\u0002\u0010\u0002\u001a\u0004\u0018\u00010\u0003\u0012\n\b\u0002\u0010\u0004\u001a\u0004\u0018\u00010\u0005\u0012\n\b\u0002\u0010\u0006\u001a\u0004\u0018\u00010\u0007\u0012\b\b\u0002\u0010\b\u001a\u00020\t\u0012\b\b\u0002\u0010\n\u001a\u00020\t¢\u0006\u0002\u0010\u000bR\u001c\u0010\u0006\u001a\u0004\u0018\u00010\u0007X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\f\u0010\r\"\u0004\b\u000e\u0010\u000fR\u001e\u0010\u0002\u001a\u0004\u0018\u00010\u0003X\u0086\u000e¢\u0006\u0010\n\u0002\u0010\u0014\u001a\u0004\b\u0010\u0010\u0011\"\u0004\b\u0012\u0010\u0013R\u001a\u0010\n\u001a\u00020\tX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0015\u0010\u0016\"\u0004\b\u0017\u0010\u0018R\u001c\u0010\u0004\u001a\u0004\u0018\u00010\u0005X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0019\u0010\u001a\"\u0004\b\u001b\u0010\u001cR\u001a\u0010\b\u001a\u00020\tX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u001d\u0010\u0016\"\u0004\b\u001e\u0010\u0018¨\u0006\u001f"}, d2 = {"Lcom/lumiyaviewer/lumiya/dao/MoneyTransaction;", "", "id", "", "timestamp", "Ljava/util/Date;", "agentUUID", "Ljava/util/UUID;", "transactionAmount", "", "newBalance", "(Ljava/lang/Long;Ljava/util/Date;Ljava/util/UUID;II)V", "getAgentUUID", "()Ljava/util/UUID;", "setAgentUUID", "(Ljava/util/UUID;)V", "getId", "()Ljava/lang/Long;", "setId", "(Ljava/lang/Long;)V", "Ljava/lang/Long;", "getNewBalance", "()I", "setNewBalance", "(I)V", "getTimestamp", "()Ljava/util/Date;", "setTimestamp", "(Ljava/util/Date;)V", "getTransactionAmount", "setTransactionAmount", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class MoneyTransaction {
    private UUID agentUUID;
    private Long id;
    private int newBalance;
    private Date timestamp;
    private int transactionAmount;

    public MoneyTransaction() {
        this(null, null, null, 0, 0, 31, null);
    }

    public MoneyTransaction(Long l) {
        this(l, null, null, 0, 0, 30, null);
    }

    public MoneyTransaction(Long l, Date date) {
        this(l, date, null, 0, 0, 28, null);
    }

    public MoneyTransaction(Long l, Date date, UUID uuid) {
        this(l, date, uuid, 0, 0, 24, null);
    }

    public MoneyTransaction(Long l, Date date, UUID uuid, int i) {
        this(l, date, uuid, i, 0, 16, null);
    }

    public MoneyTransaction(Long id, Date timestamp, UUID agentUUID, int transactionAmount, int newBalance) {
        this.id = id;
        this.timestamp = timestamp;
        this.agentUUID = agentUUID;
        this.transactionAmount = transactionAmount;
        this.newBalance = newBalance;
    }

    public /* synthetic */ MoneyTransaction(Long l, Date date, UUID uuid, int i, int i2, int i3, DefaultConstructorMarker defaultConstructorMarker) {
        this((i3 & 1) != 0 ? null : l, (i3 & 2) != 0 ? null : date, (i3 & 4) == 0 ? uuid : null, (i3 & 8) != 0 ? 0 : i, (i3 & 16) != 0 ? 0 : i2);
    }

    public final Long getId() {
        return this.id;
    }

    public final void setId(Long l) {
        this.id = l;
    }

    public final Date getTimestamp() {
        return this.timestamp;
    }

    public final void setTimestamp(Date date) {
        this.timestamp = date;
    }

    public final UUID getAgentUUID() {
        return this.agentUUID;
    }

    public final void setAgentUUID(UUID uuid) {
        this.agentUUID = uuid;
    }

    public final int getTransactionAmount() {
        return this.transactionAmount;
    }

    public final void setTransactionAmount(int i) {
        this.transactionAmount = i;
    }

    public final int getNewBalance() {
        return this.newBalance;
    }

    public final void setNewBalance(int i) {
        this.newBalance = i;
    }
}
