package com.lumiyaviewer.lumiya.slproto.messages;

import com.lumiyaviewer.lumiya.slproto.SLMessage;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: GroupActiveProposalItemReply.kt */
/* JADX INFO: loaded from: classes7.dex */
@Metadata(d1 = {"\u0000>\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\b\u0016\u0018\u00002\u00020\u0001:\u0003\u0014\u0015\u0016B\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\n\u001a\u00020\u000bH\u0016J\u0010\u0010\f\u001a\u00020\r2\u0006\u0010\u000e\u001a\u00020\u000fH\u0016J\u0010\u0010\u0010\u001a\u00020\r2\u0006\u0010\u0011\u001a\u00020\u0012H\u0016J\u0010\u0010\u0013\u001a\u00020\r2\u0006\u0010\u0011\u001a\u00020\u0012H\u0016R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0016\u0010\u0005\u001a\b\u0012\u0004\u0012\u00020\u00070\u00068\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0012\u0010\b\u001a\u00020\t8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0017"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/GroupActiveProposalItemReply;", "Lcom/lumiyaviewer/lumiya/slproto/SLMessage;", "()V", "AgentData_Field", "Lcom/lumiyaviewer/lumiya/slproto/messages/GroupActiveProposalItemReply$AgentData;", "ProposalData_Fields", "Ljava/util/ArrayList;", "Lcom/lumiyaviewer/lumiya/slproto/messages/GroupActiveProposalItemReply$ProposalData;", "TransactionData_Field", "Lcom/lumiyaviewer/lumiya/slproto/messages/GroupActiveProposalItemReply$TransactionData;", "CalcPayloadSize", "", "Handle", "", "messageHandler", "Lcom/lumiyaviewer/lumiya/slproto/messages/SLMessageHandler;", "PackPayload", "byteBuffer", "Ljava/nio/ByteBuffer;", "UnpackPayload", "AgentData", "ProposalData", "TransactionData", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class GroupActiveProposalItemReply extends SLMessage {
    public AgentData AgentData_Field = new AgentData();
    public final ArrayList<ProposalData> ProposalData_Fields = new ArrayList<>();
    public TransactionData TransactionData_Field = new TransactionData();

    /* JADX INFO: compiled from: GroupActiveProposalItemReply.kt */
    @Metadata(d1 = {"\u0000\u0014\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0014\u0010\u0003\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0005\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0006"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/GroupActiveProposalItemReply$AgentData;", "", "()V", "AgentID", "Ljava/util/UUID;", "GroupID", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class AgentData {
        public UUID AgentID;
        public UUID GroupID;
    }

    /* JADX INFO: compiled from: GroupActiveProposalItemReply.kt */
    @Metadata(d1 = {"\u00000\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0012\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0005\u001a\u0004\u0018\u00010\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0007\u001a\u00020\b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\t\u001a\u0004\u0018\u00010\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\n\u001a\u00020\u000b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\f\u001a\u0004\u0018\u00010\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\r\u001a\u0004\u0018\u00010\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u000e\u001a\u0004\u0018\u00010\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u000f\u001a\u0004\u0018\u00010\u00108\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0011\u001a\u0004\u0018\u00010\u00108\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0012"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/GroupActiveProposalItemReply$ProposalData;", "", "()V", "AlreadyVoted", "", "EndDateTime", "", "Majority", "", "ProposalText", "Quorum", "", "StartDateTime", "TerseDateID", "VoteCast", "VoteID", "Ljava/util/UUID;", "VoteInitiator", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class ProposalData {
        public boolean AlreadyVoted;
        public byte[] EndDateTime;
        public float Majority;
        public byte[] ProposalText;
        public int Quorum;
        public byte[] StartDateTime;
        public byte[] TerseDateID;
        public byte[] VoteCast;
        public UUID VoteID;
        public UUID VoteInitiator;
    }

    /* JADX INFO: compiled from: GroupActiveProposalItemReply.kt */
    @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0005\u001a\u0004\u0018\u00010\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/GroupActiveProposalItemReply$TransactionData;", "", "()V", "TotalNumItems", "", "TransactionID", "Ljava/util/UUID;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class TransactionData {
        public int TotalNumItems;
        public UUID TransactionID;
    }

    public GroupActiveProposalItemReply() {
        setZeroCoded(true);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public int CalcPayloadSize() {
        int i = 57;
        Iterator<ProposalData> it = this.ProposalData_Fields.iterator();
        Intrinsics.checkNotNullExpressionValue(it, "iterator(...)");
        while (true) {
            int i2 = i;
            if (!it.hasNext()) {
                return i2;
            }
            ProposalData next = it.next();
            Intrinsics.checkNotNullExpressionValue(next, "next(...)");
            ProposalData proposalData = next;
            byte[] bArr = proposalData.ProposalText;
            Intrinsics.checkNotNull(bArr);
            int length = bArr.length;
            byte[] bArr2 = proposalData.TerseDateID;
            Intrinsics.checkNotNull(bArr2);
            int length2 = length + bArr2.length + 33 + 1;
            byte[] bArr3 = proposalData.StartDateTime;
            Intrinsics.checkNotNull(bArr3);
            int length3 = length2 + bArr3.length + 1;
            byte[] bArr4 = proposalData.EndDateTime;
            Intrinsics.checkNotNull(bArr4);
            int length4 = length3 + bArr4.length + 1 + 1;
            byte[] bArr5 = proposalData.VoteCast;
            Intrinsics.checkNotNull(bArr5);
            i = length4 + bArr5.length + 4 + 4 + 1 + i2;
        }
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void Handle(SLMessageHandler messageHandler) {
        Intrinsics.checkNotNullParameter(messageHandler, "messageHandler");
        messageHandler.HandleGroupActiveProposalItemReply(this);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void PackPayload(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        byteBuffer.putShort((short) -1);
        byteBuffer.put((byte) 1);
        byteBuffer.put((byte) 104);
        packUUID(byteBuffer, this.AgentData_Field.AgentID);
        packUUID(byteBuffer, this.AgentData_Field.GroupID);
        packUUID(byteBuffer, this.TransactionData_Field.TransactionID);
        packInt(byteBuffer, this.TransactionData_Field.TotalNumItems);
        byteBuffer.put((byte) this.ProposalData_Fields.size());
        for (ProposalData proposalData : this.ProposalData_Fields) {
            packUUID(byteBuffer, proposalData.VoteID);
            packUUID(byteBuffer, proposalData.VoteInitiator);
            packVariable(byteBuffer, proposalData.TerseDateID, 1);
            packVariable(byteBuffer, proposalData.StartDateTime, 1);
            packVariable(byteBuffer, proposalData.EndDateTime, 1);
            packBoolean(byteBuffer, proposalData.AlreadyVoted);
            packVariable(byteBuffer, proposalData.VoteCast, 1);
            packFloat(byteBuffer, proposalData.Majority);
            packInt(byteBuffer, proposalData.Quorum);
            packVariable(byteBuffer, proposalData.ProposalText, 1);
        }
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void UnpackPayload(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        this.AgentData_Field.AgentID = unpackUUID(byteBuffer);
        this.AgentData_Field.GroupID = unpackUUID(byteBuffer);
        this.TransactionData_Field.TransactionID = unpackUUID(byteBuffer);
        this.TransactionData_Field.TotalNumItems = unpackInt(byteBuffer);
        int i = byteBuffer.get() & 255;
        for (int i2 = 0; i2 < i; i2++) {
            ProposalData proposalData = new ProposalData();
            proposalData.VoteID = unpackUUID(byteBuffer);
            proposalData.VoteInitiator = unpackUUID(byteBuffer);
            proposalData.TerseDateID = unpackVariable(byteBuffer, 1);
            proposalData.StartDateTime = unpackVariable(byteBuffer, 1);
            proposalData.EndDateTime = unpackVariable(byteBuffer, 1);
            proposalData.AlreadyVoted = unpackBoolean(byteBuffer);
            proposalData.VoteCast = unpackVariable(byteBuffer, 1);
            proposalData.Majority = unpackFloat(byteBuffer);
            proposalData.Quorum = unpackInt(byteBuffer);
            proposalData.ProposalText = unpackVariable(byteBuffer, 1);
            this.ProposalData_Fields.add(proposalData);
        }
    }
}
