package com.lumiyaviewer.lumiya.slproto.objects;

import com.lumiyaviewer.lumiya.render.tex.AutoValue_DrawableTextureParams;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: AutoValue_SLObjectFilterInfo.kt */
/* JADX INFO: loaded from: classes20.dex */
@Metadata(d1 = {"\u00000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0010\u0007\n\u0002\b\u0003\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0006\u0018\u00002\u00020\u0001B-\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0005\u0012\u0006\u0010\u0007\u001a\u00020\u0005\u0012\u0006\u0010\b\u001a\u00020\t¢\u0006\u0002\u0010\nJ\u0013\u0010\u000b\u001a\u00020\u00052\b\u0010\f\u001a\u0004\u0018\u00010\rH\u0096\u0002J\b\u0010\u000e\u001a\u00020\u0003H\u0016J\b\u0010\u000f\u001a\u00020\u0010H\u0016J\b\u0010\u0011\u001a\u00020\tH\u0016J\b\u0010\u0012\u001a\u00020\u0005H\u0016J\b\u0010\u0013\u001a\u00020\u0005H\u0016J\b\u0010\u0014\u001a\u00020\u0005H\u0016J\b\u0010\u0015\u001a\u00020\u0003H\u0016R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\tX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0016"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/objects/AutoValue_SLObjectFilterInfo;", "Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectFilterInfo;", "filterTextValue", "", "showAttachmentsValue", "", "showNonDescriptiveValue", "showNonTouchableValue", "rangeValue", "", "(Ljava/lang/String;ZZZF)V", "equals", "other", "", "filterText", "hashCode", "", "range", "showAttachments", "showNonDescriptive", "showNonTouchable", "toString", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class AutoValue_SLObjectFilterInfo extends SLObjectFilterInfo {
    private final String filterTextValue;

    /* JADX INFO: renamed from: rangeValue, reason: from kotlin metadata and from toString */
    private final float range;

    /* JADX INFO: renamed from: showAttachmentsValue, reason: from kotlin metadata and from toString */
    private final boolean showAttachments;

    /* JADX INFO: renamed from: showNonDescriptiveValue, reason: from kotlin metadata and from toString */
    private final boolean showNonDescriptive;

    /* JADX INFO: renamed from: showNonTouchableValue, reason: from kotlin metadata and from toString */
    private final boolean showNonTouchable;

    public AutoValue_SLObjectFilterInfo(String filterTextValue, boolean showAttachmentsValue, boolean showNonDescriptiveValue, boolean showNonTouchableValue, float rangeValue) {
        Intrinsics.checkNotNullParameter(filterTextValue, "filterTextValue");
        this.filterTextValue = filterTextValue;
        this.showAttachments = showAttachmentsValue;
        this.showNonDescriptive = showNonDescriptiveValue;
        this.showNonTouchable = showNonTouchableValue;
        this.range = rangeValue;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.objects.SLObjectFilterInfo
    /* JADX INFO: renamed from: filterText, reason: from getter */
    public String getFilterTextValue() {
        return this.filterTextValue;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.objects.SLObjectFilterInfo
    /* JADX INFO: renamed from: range, reason: from getter */
    public float getRange() {
        return this.range;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.objects.SLObjectFilterInfo
    /* JADX INFO: renamed from: showAttachments, reason: from getter */
    public boolean getShowAttachments() {
        return this.showAttachments;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.objects.SLObjectFilterInfo
    /* JADX INFO: renamed from: showNonDescriptive, reason: from getter */
    public boolean getShowNonDescriptive() {
        return this.showNonDescriptive;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.objects.SLObjectFilterInfo
    /* JADX INFO: renamed from: showNonTouchable, reason: from getter */
    public boolean getShowNonTouchable() {
        return this.showNonTouchable;
    }

    public boolean equals(Object other) {
        if (other == this) {
            return true;
        }
        if (other instanceof SLObjectFilterInfo) {
            return Intrinsics.areEqual(this.filterTextValue, ((SLObjectFilterInfo) other).getFilterTextValue()) && this.showAttachments == ((SLObjectFilterInfo) other).getShowAttachments() && this.showNonDescriptive == ((SLObjectFilterInfo) other).getShowNonDescriptive() && this.showNonTouchable == ((SLObjectFilterInfo) other).getShowNonTouchable() && Float.floatToIntBits(this.range) == Float.floatToIntBits(((SLObjectFilterInfo) other).getRange());
        }
        return false;
    }

    public int hashCode() {
        int result = this.filterTextValue.hashCode() ^ AutoValue_DrawableTextureParams.HASH_SEED;
        return (AutoValue_DrawableTextureParams.HASH_SEED * ((((((result * AutoValue_DrawableTextureParams.HASH_SEED) ^ (this.showAttachments ? 1231 : 1237)) * AutoValue_DrawableTextureParams.HASH_SEED) ^ (this.showNonDescriptive ? 1231 : 1237)) * AutoValue_DrawableTextureParams.HASH_SEED) ^ (this.showNonTouchable ? 1231 : 1237))) ^ Float.floatToIntBits(this.range);
    }

    public String toString() {
        return "SLObjectFilterInfo{filterText=" + this.filterTextValue + ", showAttachments=" + this.showAttachments + ", showNonDescriptive=" + this.showNonDescriptive + ", showNonTouchable=" + this.showNonTouchable + ", range=" + this.range + '}';
    }
}
