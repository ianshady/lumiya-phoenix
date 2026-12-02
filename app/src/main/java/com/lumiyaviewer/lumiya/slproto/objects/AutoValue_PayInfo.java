package com.lumiyaviewer.lumiya.slproto.objects;

import com.google.common.collect.ImmutableList;
import com.lumiyaviewer.lumiya.render.tex.AutoValue_DrawableTextureParams;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: AutoValue_PayInfo.kt */
/* JADX INFO: loaded from: classes20.dex */
@Metadata(d1 = {"\u0000,\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0000\u0018\u00002\u00020\u0001B\u001d\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u000e\u0010\u0004\u001a\n\u0012\u0004\u0012\u00020\u0003\u0018\u00010\u0005¢\u0006\u0002\u0010\u0006J\b\u0010\u0007\u001a\u00020\u0003H\u0016J\u0013\u0010\b\u001a\u00020\t2\b\u0010\n\u001a\u0004\u0018\u00010\u000bH\u0096\u0002J\b\u0010\f\u001a\u00020\u0003H\u0016J\u0010\u0010\r\u001a\n\u0012\u0004\u0012\u00020\u0003\u0018\u00010\u0005H\u0016J\b\u0010\u000e\u001a\u00020\u000fH\u0016R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u0016\u0010\u0004\u001a\n\u0012\u0004\u0012\u00020\u0003\u0018\u00010\u0005X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0010"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/objects/AutoValue_PayInfo;", "Lcom/lumiyaviewer/lumiya/slproto/objects/PayInfo;", "defaultPayPriceValue", "", "payPricesValue", "Lcom/google/common/collect/ImmutableList;", "(ILcom/google/common/collect/ImmutableList;)V", "defaultPayPrice", "equals", "", "obj", "", "hashCode", "payPrices", "toString", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class AutoValue_PayInfo extends PayInfo {
    private final int defaultPayPriceValue;

    /* JADX INFO: renamed from: payPricesValue, reason: from kotlin metadata and from toString */
    private final ImmutableList<Integer> payPrices;

    public AutoValue_PayInfo(int defaultPayPriceValue, ImmutableList<Integer> immutableList) {
        this.defaultPayPriceValue = defaultPayPriceValue;
        this.payPrices = immutableList;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.objects.PayInfo
    /* JADX INFO: renamed from: defaultPayPrice, reason: from getter */
    public int getDefaultPayPriceValue() {
        return this.defaultPayPriceValue;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.objects.PayInfo
    public ImmutableList<Integer> payPrices() {
        return this.payPrices;
    }

    public boolean equals(Object obj) {
        if (obj == this) {
            return true;
        }
        if (!(obj instanceof PayInfo) || this.defaultPayPriceValue != ((PayInfo) obj).getDefaultPayPriceValue()) {
            return false;
        }
        if (this.payPrices == null) {
            return ((PayInfo) obj).payPrices() == null;
        }
        return Intrinsics.areEqual(this.payPrices, ((PayInfo) obj).payPrices());
    }

    public int hashCode() {
        return (this.payPrices == null ? 0 : this.payPrices.hashCode()) ^ ((this.defaultPayPriceValue ^ AutoValue_DrawableTextureParams.HASH_SEED) * AutoValue_DrawableTextureParams.HASH_SEED);
    }

    public String toString() {
        return "PayInfo{defaultPayPrice=" + this.defaultPayPriceValue + ", payPrices=" + this.payPrices + '}';
    }
}
