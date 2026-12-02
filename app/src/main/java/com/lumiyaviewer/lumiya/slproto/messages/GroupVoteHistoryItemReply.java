package com.lumiyaviewer.lumiya.slproto.messages;

import com.lumiyaviewer.lumiya.slproto.SLMessage;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: GroupVoteHistoryItemReply.kt */
/* JADX INFO: loaded from: classes7.dex */
@Metadata(d1 = {"\u0000D\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0006\b\u0016\u0018\u00002\u00020\u0001:\u0004\u0016\u0017\u0018\u0019B\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\f\u001a\u00020\rH\u0016J\u0010\u0010\u000e\u001a\u00020\u000f2\u0006\u0010\u0010\u001a\u00020\u0011H\u0016J\u0010\u0010\u0012\u001a\u00020\u000f2\u0006\u0010\u0013\u001a\u00020\u0014H\u0016J\u0010\u0010\u0015\u001a\u00020\u000f2\u0006\u0010\u0013\u001a\u00020\u0014H\u0016R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0005\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0007\u001a\u00020\b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0016\u0010\t\u001a\b\u0012\u0004\u0012\u00020\u000b0\n8\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\u001a"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/GroupVoteHistoryItemReply;", "Lcom/lumiyaviewer/lumiya/slproto/SLMessage;", "()V", "AgentData_Field", "Lcom/lumiyaviewer/lumiya/slproto/messages/GroupVoteHistoryItemReply$AgentData;", "HistoryItemData_Field", "Lcom/lumiyaviewer/lumiya/slproto/messages/GroupVoteHistoryItemReply$HistoryItemData;", "TransactionData_Field", "Lcom/lumiyaviewer/lumiya/slproto/messages/GroupVoteHistoryItemReply$TransactionData;", "VoteItem_Fields", "Ljava/util/ArrayList;", "Lcom/lumiyaviewer/lumiya/slproto/messages/GroupVoteHistoryItemReply$VoteItem;", "CalcPayloadSize", "", "Handle", "", "messageHandler", "Lcom/lumiyaviewer/lumiya/slproto/messages/SLMessageHandler;", "PackPayload", "byteBuffer", "Ljava/nio/ByteBuffer;", "UnpackPayload", "AgentData", "HistoryItemData", "TransactionData", "VoteItem", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class GroupVoteHistoryItemReply extends SLMessage {
    public AgentData AgentData_Field = new AgentData();
    public HistoryItemData HistoryItemData_Field = new HistoryItemData();
    public TransactionData TransactionData_Field = new TransactionData();
    public final ArrayList<VoteItem> VoteItem_Fields = new ArrayList<>();

    /* JADX INFO: compiled from: GroupVoteHistoryItemReply.kt */
    @Metadata(d1 = {"\u0000\u0014\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0014\u0010\u0003\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0005\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0006"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/GroupVoteHistoryItemReply$AgentData;", "", "()V", "AgentID", "Ljava/util/UUID;", "GroupID", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class AgentData {
        public UUID AgentID;
        public UUID GroupID;
    }

    /* JADX INFO: compiled from: GroupVoteHistoryItemReply.kt */
    @Metadata(d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0012\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0004\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0014\u0010\u0003\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0005\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0007\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\b\u001a\u00020\t8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\n\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u000b\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\f\u001a\u0004\u0018\u00010\r8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u000e\u001a\u0004\u0018\u00010\r8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u000f\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0010\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0011"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/GroupVoteHistoryItemReply$HistoryItemData;", "", "()V", "EndDateTime", "", "Majority", "", "ProposalText", "Quorum", "", "StartDateTime", "TerseDateID", "VoteID", "Ljava/util/UUID;", "VoteInitiator", "VoteResult", "VoteType", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class HistoryItemData {
        public byte[] EndDateTime;
        public float Majority;
        public byte[] ProposalText;
        public int Quorum;
        public byte[] StartDateTime;
        public byte[] TerseDateID;
        public UUID VoteID;
        public UUID VoteInitiator;
        public byte[] VoteResult;
        public byte[] VoteType;
    }

    /* JADX INFO: compiled from: GroupVoteHistoryItemReply.kt */
    @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0005\u001a\u0004\u0018\u00010\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/GroupVoteHistoryItemReply$TransactionData;", "", "()V", "TotalNumItems", "", "TransactionID", "Ljava/util/UUID;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class TransactionData {
        public int TotalNumItems;
        public UUID TransactionID;
    }

    /* JADX INFO: compiled from: GroupVoteHistoryItemReply.kt */
    @Metadata(d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0012\n\u0000\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0014\u0010\u0003\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0005\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0007\u001a\u0004\u0018\u00010\b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\t"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/GroupVoteHistoryItemReply$VoteItem;", "", "()V", "CandidateID", "Ljava/util/UUID;", "NumVotes", "", "VoteCast", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class VoteItem {
        public UUID CandidateID;
        public int NumVotes;
        public byte[] VoteCast;
    }

    public GroupVoteHistoryItemReply() {
        setZeroCoded(true);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public int CalcPayloadSize() {
        byte[] bArr = this.HistoryItemData_Field.TerseDateID;
        Intrinsics.checkNotNull(bArr);
        int length = bArr.length + 17 + 1;
        byte[] bArr2 = this.HistoryItemData_Field.StartDateTime;
        Intrinsics.checkNotNull(bArr2);
        int length2 = length + bArr2.length + 1;
        byte[] bArr3 = this.HistoryItemData_Field.EndDateTime;
        Intrinsics.checkNotNull(bArr3);
        int length3 = length2 + bArr3.length + 16 + 1;
        byte[] bArr4 = this.HistoryItemData_Field.VoteType;
        Intrinsics.checkNotNull(bArr4);
        int length4 = length3 + bArr4.length + 1;
        byte[] bArr5 = this.HistoryItemData_Field.VoteResult;
        Intrinsics.checkNotNull(bArr5);
        int length5 = length4 + bArr5.length + 4 + 4 + 2;
        byte[] bArr6 = this.HistoryItemData_Field.ProposalText;
        Intrinsics.checkNotNull(bArr6);
        int length6 = length5 + bArr6.length + 56 + 1;
        Iterator<VoteItem> it = this.VoteItem_Fields.iterator();
        Intrinsics.checkNotNullExpressionValue(it, "iterator(...)");
        while (true) {
            int length7 = length6;
            if (!it.hasNext()) {
                return length7;
            }
            byte[] bArr7 = it.next().VoteCast;
            Intrinsics.checkNotNull(bArr7);
            length6 = bArr7.length + 17 + 4 + length7;
        }
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void Handle(SLMessageHandler messageHandler) {
        Intrinsics.checkNotNullParameter(messageHandler, "messageHandler");
        messageHandler.HandleGroupVoteHistoryItemReply(this);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void PackPayload(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        byteBuffer.putShort((short) -1);
        byteBuffer.put((byte) 1);
        byteBuffer.put((byte) 106);
        packUUID(byteBuffer, this.AgentData_Field.AgentID);
        packUUID(byteBuffer, this.AgentData_Field.GroupID);
        packUUID(byteBuffer, this.TransactionData_Field.TransactionID);
        packInt(byteBuffer, this.TransactionData_Field.TotalNumItems);
        packUUID(byteBuffer, this.HistoryItemData_Field.VoteID);
        packVariable(byteBuffer, this.HistoryItemData_Field.TerseDateID, 1);
        packVariable(byteBuffer, this.HistoryItemData_Field.StartDateTime, 1);
        packVariable(byteBuffer, this.HistoryItemData_Field.EndDateTime, 1);
        packUUID(byteBuffer, this.HistoryItemData_Field.VoteInitiator);
        packVariable(byteBuffer, this.HistoryItemData_Field.VoteType, 1);
        packVariable(byteBuffer, this.HistoryItemData_Field.VoteResult, 1);
        packFloat(byteBuffer, this.HistoryItemData_Field.Majority);
        packInt(byteBuffer, this.HistoryItemData_Field.Quorum);
        packVariable(byteBuffer, this.HistoryItemData_Field.ProposalText, 2);
        byteBuffer.put((byte) this.VoteItem_Fields.size());
        for (VoteItem voteItem : this.VoteItem_Fields) {
            packUUID(byteBuffer, voteItem.CandidateID);
            packVariable(byteBuffer, voteItem.VoteCast, 1);
            packInt(byteBuffer, voteItem.NumVotes);
        }
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void UnpackPayload(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        this.AgentData_Field.AgentID = unpackUUID(byteBuffer);
        this.AgentData_Field.GroupID = unpackUUID(byteBuffer);
        this.TransactionData_Field.TransactionID = unpackUUID(byteBuffer);
        this.TransactionData_Field.TotalNumItems = unpackInt(byteBuffer);
        this.HistoryItemData_Field.VoteID = unpackUUID(byteBuffer);
        this.HistoryItemData_Field.TerseDateID = unpackVariable(byteBuffer, 1);
        this.HistoryItemData_Field.StartDateTime = unpackVariable(byteBuffer, 1);
        this.HistoryItemData_Field.EndDateTime = unpackVariable(byteBuffer, 1);
        this.HistoryItemData_Field.VoteInitiator = unpackUUID(byteBuffer);
        this.HistoryItemData_Field.VoteType = unpackVariable(byteBuffer, 1);
        this.HistoryItemData_Field.VoteResult = unpackVariable(byteBuffer, 1);
        this.HistoryItemData_Field.Majority = unpackFloat(byteBuffer);
        this.HistoryItemData_Field.Quorum = unpackInt(byteBuffer);
        this.HistoryItemData_Field.ProposalText = unpackVariable(byteBuffer, 2);
        int i = byteBuffer.get() & 255;
        for (int i2 = 0; i2 < i; i2++) {
            VoteItem voteItem = new VoteItem();
            voteItem.CandidateID = unpackUUID(byteBuffer);
            voteItem.VoteCast = unpackVariable(byteBuffer, 1);
            voteItem.NumVotes = unpackInt(byteBuffer);
            this.VoteItem_Fields.add(voteItem);
        }
    }
}
