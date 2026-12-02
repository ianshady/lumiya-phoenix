package com.lumiyaviewer.lumiya.slproto.template;

import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: MessageTemplateSchema.kt */
/* JADX INFO: loaded from: classes17.dex */
@Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\f\n\u0002\u0010\u000b\n\u0002\b\u0004\b\u0086\b\u0018\u00002\u00020\u0001B\u001f\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\b\b\u0002\u0010\u0006\u001a\u00020\u0007¢\u0006\u0002\u0010\bJ\t\u0010\u000f\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0010\u001a\u00020\u0005HÆ\u0003J\t\u0010\u0011\u001a\u00020\u0007HÆ\u0003J'\u0010\u0012\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00052\b\b\u0002\u0010\u0006\u001a\u00020\u0007HÆ\u0001J\u0013\u0010\u0013\u001a\u00020\u00142\b\u0010\u0015\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u0016\u001a\u00020\u0007HÖ\u0001J\t\u0010\u0017\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\t\u0010\nR\u0011\u0010\u0006\u001a\u00020\u0007¢\u0006\b\n\u0000\u001a\u0004\b\u000b\u0010\fR\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\r\u0010\u000e¨\u0006\u0018"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/template/TemplateFieldSchema;", "", "name", "", "type", "Lcom/lumiyaviewer/lumiya/slproto/template/FieldType;", "size", "", "(Ljava/lang/String;Lcom/lumiyaviewer/lumiya/slproto/template/FieldType;I)V", "getName", "()Ljava/lang/String;", "getSize", "()I", "getType", "()Lcom/lumiyaviewer/lumiya/slproto/template/FieldType;", "component1", "component2", "component3", "copy", "equals", "", "other", "hashCode", "toString", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final /* data */ class TemplateFieldSchema {
    private final String name;
    private final int size;
    private final FieldType type;

    public static /* synthetic */ TemplateFieldSchema copy$default(TemplateFieldSchema templateFieldSchema, String str, FieldType fieldType, int i, int i2, Object obj) {
        if ((i2 & 1) != 0) {
            str = templateFieldSchema.name;
        }
        if ((i2 & 2) != 0) {
            fieldType = templateFieldSchema.type;
        }
        if ((i2 & 4) != 0) {
            i = templateFieldSchema.size;
        }
        return templateFieldSchema.copy(str, fieldType, i);
    }

    /* JADX INFO: renamed from: component1, reason: from getter */
    public final String component1() {
        return this.name;
    }

    /* JADX INFO: renamed from: component2, reason: from getter */
    public final FieldType component2() {
        return this.type;
    }

    /* JADX INFO: renamed from: component3, reason: from getter */
    public final int component3() {
        return this.size;
    }

    public final TemplateFieldSchema copy(String name, FieldType type, int size) {
        Intrinsics.checkNotNullParameter(name, "name");
        Intrinsics.checkNotNullParameter(type, "type");
        return new TemplateFieldSchema(name, type, size);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof TemplateFieldSchema)) {
            return false;
        }
        TemplateFieldSchema templateFieldSchema = (TemplateFieldSchema) other;
        return Intrinsics.areEqual(this.name, templateFieldSchema.name) && this.type == templateFieldSchema.type && this.size == templateFieldSchema.size;
    }

    public int hashCode() {
        return (((this.name.hashCode() * 31) + this.type.hashCode()) * 31) + Integer.hashCode(this.size);
    }

    public String toString() {
        return "TemplateFieldSchema(name=" + this.name + ", type=" + this.type + ", size=" + this.size + ')';
    }

    public TemplateFieldSchema(String name, FieldType type, int size) {
        Intrinsics.checkNotNullParameter(name, "name");
        Intrinsics.checkNotNullParameter(type, "type");
        this.name = name;
        this.type = type;
        this.size = size;
    }

    public /* synthetic */ TemplateFieldSchema(String str, FieldType fieldType, int i, int i2, DefaultConstructorMarker defaultConstructorMarker) {
        this(str, fieldType, (i2 & 4) != 0 ? 1 : i);
    }

    public final String getName() {
        return this.name;
    }

    public final FieldType getType() {
        return this.type;
    }

    public final int getSize() {
        return this.size;
    }
}
