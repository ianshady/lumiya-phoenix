package com.lumiyaviewer.lumiya.slproto.template;

import java.util.List;
import kotlin.Metadata;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: MessageTemplateSchema.kt */
/* JADX INFO: loaded from: classes17.dex */
@Metadata(d1 = {"\u00000\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\b\u000f\n\u0002\u0010\u000b\n\u0002\b\u0004\b\u0086\b\u0018\u00002\u00020\u0001B/\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\b\b\u0002\u0010\u0006\u001a\u00020\u0007\u0012\u000e\b\u0002\u0010\b\u001a\b\u0012\u0004\u0012\u00020\n0\t¢\u0006\u0002\u0010\u000bJ\t\u0010\u0014\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0015\u001a\u00020\u0005HÆ\u0003J\t\u0010\u0016\u001a\u00020\u0007HÆ\u0003J\u000f\u0010\u0017\u001a\b\u0012\u0004\u0012\u00020\n0\tHÆ\u0003J7\u0010\u0018\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00052\b\b\u0002\u0010\u0006\u001a\u00020\u00072\u000e\b\u0002\u0010\b\u001a\b\u0012\u0004\u0012\u00020\n0\tHÆ\u0001J\u0013\u0010\u0019\u001a\u00020\u001a2\b\u0010\u001b\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u001c\u001a\u00020\u0007HÖ\u0001J\t\u0010\u001d\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0006\u001a\u00020\u0007¢\u0006\b\n\u0000\u001a\u0004\b\f\u0010\rR\u0017\u0010\b\u001a\b\u0012\u0004\u0012\u00020\n0\t¢\u0006\b\n\u0000\u001a\u0004\b\u000e\u0010\u000fR\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0010\u0010\u0011R\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u0012\u0010\u0013¨\u0006\u001e"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/template/TemplateBlockSchema;", "", "name", "", "repeatType", "Lcom/lumiyaviewer/lumiya/slproto/template/BlockRepeatType;", "count", "", "fields", "", "Lcom/lumiyaviewer/lumiya/slproto/template/TemplateFieldSchema;", "(Ljava/lang/String;Lcom/lumiyaviewer/lumiya/slproto/template/BlockRepeatType;ILjava/util/List;)V", "getCount", "()I", "getFields", "()Ljava/util/List;", "getName", "()Ljava/lang/String;", "getRepeatType", "()Lcom/lumiyaviewer/lumiya/slproto/template/BlockRepeatType;", "component1", "component2", "component3", "component4", "copy", "equals", "", "other", "hashCode", "toString", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final /* data */ class TemplateBlockSchema {
    private final int count;
    private final List<TemplateFieldSchema> fields;
    private final String name;
    private final BlockRepeatType repeatType;

    /* JADX WARN: Multi-variable type inference failed */
    public static /* synthetic */ TemplateBlockSchema copy$default(TemplateBlockSchema templateBlockSchema, String str, BlockRepeatType blockRepeatType, int i, List list, int i2, Object obj) {
        if ((i2 & 1) != 0) {
            str = templateBlockSchema.name;
        }
        if ((i2 & 2) != 0) {
            blockRepeatType = templateBlockSchema.repeatType;
        }
        if ((i2 & 4) != 0) {
            i = templateBlockSchema.count;
        }
        if ((i2 & 8) != 0) {
            list = templateBlockSchema.fields;
        }
        return templateBlockSchema.copy(str, blockRepeatType, i, list);
    }

    /* JADX INFO: renamed from: component1, reason: from getter */
    public final String component1() {
        return this.name;
    }

    /* JADX INFO: renamed from: component2, reason: from getter */
    public final BlockRepeatType component2() {
        return this.repeatType;
    }

    /* JADX INFO: renamed from: component3, reason: from getter */
    public final int component3() {
        return this.count;
    }

    public final List<TemplateFieldSchema> component4() {
        return this.fields;
    }

    public final TemplateBlockSchema copy(String name, BlockRepeatType repeatType, int count, List<TemplateFieldSchema> fields) {
        Intrinsics.checkNotNullParameter(name, "name");
        Intrinsics.checkNotNullParameter(repeatType, "repeatType");
        Intrinsics.checkNotNullParameter(fields, "fields");
        return new TemplateBlockSchema(name, repeatType, count, fields);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof TemplateBlockSchema)) {
            return false;
        }
        TemplateBlockSchema templateBlockSchema = (TemplateBlockSchema) other;
        return Intrinsics.areEqual(this.name, templateBlockSchema.name) && this.repeatType == templateBlockSchema.repeatType && this.count == templateBlockSchema.count && Intrinsics.areEqual(this.fields, templateBlockSchema.fields);
    }

    public int hashCode() {
        return (((((this.name.hashCode() * 31) + this.repeatType.hashCode()) * 31) + Integer.hashCode(this.count)) * 31) + this.fields.hashCode();
    }

    public String toString() {
        return "TemplateBlockSchema(name=" + this.name + ", repeatType=" + this.repeatType + ", count=" + this.count + ", fields=" + this.fields + ')';
    }

    public TemplateBlockSchema(String name, BlockRepeatType repeatType, int count, List<TemplateFieldSchema> fields) {
        Intrinsics.checkNotNullParameter(name, "name");
        Intrinsics.checkNotNullParameter(repeatType, "repeatType");
        Intrinsics.checkNotNullParameter(fields, "fields");
        this.name = name;
        this.repeatType = repeatType;
        this.count = count;
        this.fields = fields;
    }

    public /* synthetic */ TemplateBlockSchema(String str, BlockRepeatType blockRepeatType, int i, List list, int i2, DefaultConstructorMarker defaultConstructorMarker) {
        this(str, blockRepeatType, (i2 & 4) != 0 ? 1 : i, (i2 & 8) != 0 ? CollectionsKt.emptyList() : list);
    }

    public final String getName() {
        return this.name;
    }

    public final BlockRepeatType getRepeatType() {
        return this.repeatType;
    }

    public final int getCount() {
        return this.count;
    }

    public final List<TemplateFieldSchema> getFields() {
        return this.fields;
    }
}
