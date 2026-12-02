package com.lumiyaviewer.lumiya.slproto.template;

import java.util.List;
import kotlin.Metadata;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: MessageTemplateSchema.kt */
/* JADX INFO: loaded from: classes17.dex */
@Metadata(d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\b\u0016\b\u0086\b\u0018\u00002\u00020\u0001B=\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0003\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u0012\u0006\u0010\b\u001a\u00020\t\u0012\u000e\b\u0002\u0010\n\u001a\b\u0012\u0004\u0012\u00020\f0\u000b¢\u0006\u0002\u0010\rJ\t\u0010\u0017\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0018\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0019\u001a\u00020\u0003HÆ\u0003J\t\u0010\u001a\u001a\u00020\u0007HÆ\u0003J\t\u0010\u001b\u001a\u00020\tHÆ\u0003J\u000f\u0010\u001c\u001a\b\u0012\u0004\u0012\u00020\f0\u000bHÆ\u0003JK\u0010\u001d\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u00032\b\b\u0002\u0010\u0006\u001a\u00020\u00072\b\b\u0002\u0010\b\u001a\u00020\t2\u000e\b\u0002\u0010\n\u001a\b\u0012\u0004\u0012\u00020\f0\u000bHÆ\u0001J\u0013\u0010\u001e\u001a\u00020\t2\b\u0010\u001f\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010 \u001a\u00020\u0007HÖ\u0001J\t\u0010!\u001a\u00020\u0003HÖ\u0001R\u0017\u0010\n\u001a\b\u0012\u0004\u0012\u00020\f0\u000b¢\u0006\b\n\u0000\u001a\u0004\b\u000e\u0010\u000fR\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0010\u0010\u0011R\u0011\u0010\b\u001a\u00020\t¢\u0006\b\n\u0000\u001a\u0004\b\b\u0010\u0012R\u0011\u0010\u0006\u001a\u00020\u0007¢\u0006\b\n\u0000\u001a\u0004\b\u0013\u0010\u0014R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0015\u0010\u0011R\u0011\u0010\u0005\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0016\u0010\u0011¨\u0006\""}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/template/MessageTemplateSchema;", "", "name", "", "frequency", "rawNumber", "messageID", "", "isZeroCoded", "", "blocks", "", "Lcom/lumiyaviewer/lumiya/slproto/template/TemplateBlockSchema;", "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;IZLjava/util/List;)V", "getBlocks", "()Ljava/util/List;", "getFrequency", "()Ljava/lang/String;", "()Z", "getMessageID", "()I", "getName", "getRawNumber", "component1", "component2", "component3", "component4", "component5", "component6", "copy", "equals", "other", "hashCode", "toString", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final /* data */ class MessageTemplateSchema {
    private final List<TemplateBlockSchema> blocks;
    private final String frequency;
    private final boolean isZeroCoded;
    private final int messageID;
    private final String name;
    private final String rawNumber;

    /* JADX WARN: Multi-variable type inference failed */
    public static /* synthetic */ MessageTemplateSchema copy$default(MessageTemplateSchema messageTemplateSchema, String str, String str2, String str3, int i, boolean z, List list, int i2, Object obj) {
        if ((i2 & 1) != 0) {
            str = messageTemplateSchema.name;
        }
        if ((i2 & 2) != 0) {
            str2 = messageTemplateSchema.frequency;
        }
        String str4 = str2;
        if ((i2 & 4) != 0) {
            str3 = messageTemplateSchema.rawNumber;
        }
        String str5 = str3;
        if ((i2 & 8) != 0) {
            i = messageTemplateSchema.messageID;
        }
        int i3 = i;
        if ((i2 & 16) != 0) {
            z = messageTemplateSchema.isZeroCoded;
        }
        boolean z2 = z;
        if ((i2 & 32) != 0) {
            list = messageTemplateSchema.blocks;
        }
        return messageTemplateSchema.copy(str, str4, str5, i3, z2, list);
    }

    /* JADX INFO: renamed from: component1, reason: from getter */
    public final String component1() {
        return this.name;
    }

    /* JADX INFO: renamed from: component2, reason: from getter */
    public final String component2() {
        return this.frequency;
    }

    /* JADX INFO: renamed from: component3, reason: from getter */
    public final String component3() {
        return this.rawNumber;
    }

    /* JADX INFO: renamed from: component4, reason: from getter */
    public final int component4() {
        return this.messageID;
    }

    /* JADX INFO: renamed from: component5, reason: from getter */
    public final boolean component5() {
        return this.isZeroCoded;
    }

    public final List<TemplateBlockSchema> component6() {
        return this.blocks;
    }

    public final MessageTemplateSchema copy(String name, String frequency, String rawNumber, int messageID, boolean isZeroCoded, List<TemplateBlockSchema> blocks) {
        Intrinsics.checkNotNullParameter(name, "name");
        Intrinsics.checkNotNullParameter(frequency, "frequency");
        Intrinsics.checkNotNullParameter(rawNumber, "rawNumber");
        Intrinsics.checkNotNullParameter(blocks, "blocks");
        return new MessageTemplateSchema(name, frequency, rawNumber, messageID, isZeroCoded, blocks);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof MessageTemplateSchema)) {
            return false;
        }
        MessageTemplateSchema messageTemplateSchema = (MessageTemplateSchema) other;
        return Intrinsics.areEqual(this.name, messageTemplateSchema.name) && Intrinsics.areEqual(this.frequency, messageTemplateSchema.frequency) && Intrinsics.areEqual(this.rawNumber, messageTemplateSchema.rawNumber) && this.messageID == messageTemplateSchema.messageID && this.isZeroCoded == messageTemplateSchema.isZeroCoded && Intrinsics.areEqual(this.blocks, messageTemplateSchema.blocks);
    }

    public int hashCode() {
        return (((((((((this.name.hashCode() * 31) + this.frequency.hashCode()) * 31) + this.rawNumber.hashCode()) * 31) + Integer.hashCode(this.messageID)) * 31) + Boolean.hashCode(this.isZeroCoded)) * 31) + this.blocks.hashCode();
    }

    public String toString() {
        return "MessageTemplateSchema(name=" + this.name + ", frequency=" + this.frequency + ", rawNumber=" + this.rawNumber + ", messageID=" + this.messageID + ", isZeroCoded=" + this.isZeroCoded + ", blocks=" + this.blocks + ')';
    }

    public MessageTemplateSchema(String name, String frequency, String rawNumber, int messageID, boolean isZeroCoded, List<TemplateBlockSchema> blocks) {
        Intrinsics.checkNotNullParameter(name, "name");
        Intrinsics.checkNotNullParameter(frequency, "frequency");
        Intrinsics.checkNotNullParameter(rawNumber, "rawNumber");
        Intrinsics.checkNotNullParameter(blocks, "blocks");
        this.name = name;
        this.frequency = frequency;
        this.rawNumber = rawNumber;
        this.messageID = messageID;
        this.isZeroCoded = isZeroCoded;
        this.blocks = blocks;
    }

    /* JADX WARN: Illegal instructions before constructor call */
    public /* synthetic */ MessageTemplateSchema(String str, String str2, String str3, int i, boolean z, List list, int i2, DefaultConstructorMarker defaultConstructorMarker) {
        this(str, str2, str3, i, z, (i2 & 32) == 0 ? list : CollectionsKt.emptyList());
    }

    public final String getName() {
        return this.name;
    }

    public final String getFrequency() {
        return this.frequency;
    }

    public final String getRawNumber() {
        return this.rawNumber;
    }

    public final int getMessageID() {
        return this.messageID;
    }

    public final boolean isZeroCoded() {
        return this.isZeroCoded;
    }

    public final List<TemplateBlockSchema> getBlocks() {
        return this.blocks;
    }
}
