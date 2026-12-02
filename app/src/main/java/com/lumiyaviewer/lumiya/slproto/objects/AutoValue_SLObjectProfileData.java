package com.lumiyaviewer.lumiya.slproto.objects;

import com.google.common.base.Optional;
import com.lumiyaviewer.lumiya.render.tex.AutoValue_DrawableTextureParams;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: AutoValue_SLObjectProfileData.kt */
/* JADX INFO: loaded from: classes20.dex */
@Metadata(d1 = {"\u0000B\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0010\u0005\n\u0000\n\u0002\u0010\b\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0007\n\u0002\u0010\u0000\n\u0002\b\u000e\u0018\u00002\u00020\u0001B\u008f\u0001\u0012\b\u0010\u0002\u001a\u0004\u0018\u00010\u0003\u0012\f\u0010\u0004\u001a\b\u0012\u0004\u0012\u00020\u00060\u0005\u0012\f\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\u00060\u0005\u0012\b\u0010\b\u001a\u0004\u0018\u00010\u0003\u0012\u0006\u0010\t\u001a\u00020\n\u0012\b\u0010\u000b\u001a\u0004\u0018\u00010\u0006\u0012\u0006\u0010\f\u001a\u00020\n\u0012\u0006\u0010\r\u001a\u00020\u000e\u0012\u0006\u0010\u000f\u001a\u00020\u0010\u0012\u0006\u0010\u0011\u001a\u00020\n\u0012\u0006\u0010\u0012\u001a\u00020\n\u0012\f\u0010\u0013\u001a\b\u0012\u0004\u0012\u00020\u00060\u0005\u0012\b\u0010\u0014\u001a\u0004\u0018\u00010\u0015\u0012\u0006\u0010\u0016\u001a\u00020\n¢\u0006\u0002\u0010\u0017J\u000e\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\u00060\u0005H\u0016J\u0013\u0010\u001b\u001a\u00020\n2\b\u0010\u001c\u001a\u0004\u0018\u00010\u001dH\u0096\u0002J\u000e\u0010\u0013\u001a\b\u0012\u0004\u0012\u00020\u00060\u0005H\u0016J\b\u0010\u001e\u001a\u00020\u0010H\u0016J\b\u0010\u001f\u001a\u00020\nH\u0016J\b\u0010 \u001a\u00020\nH\u0016J\b\u0010!\u001a\u00020\nH\u0016J\b\u0010\"\u001a\u00020\nH\u0016J\b\u0010#\u001a\u00020\nH\u0016J\u000e\u0010\u0004\u001a\b\u0012\u0004\u0012\u00020\u00060\u0005H\u0016J\n\u0010$\u001a\u0004\u0018\u00010\u0003H\u0016J\n\u0010%\u001a\u0004\u0018\u00010\u0003H\u0016J\n\u0010&\u001a\u0004\u0018\u00010\u0015H\u0016J\b\u0010'\u001a\u00020\u0010H\u0016J\b\u0010(\u001a\u00020\u000eH\u0016J\b\u0010)\u001a\u00020\u0006H\u0016J\n\u0010*\u001a\u0004\u0018\u00010\u0006H\u0016R\u0014\u0010\u0018\u001a\b\u0012\u0004\u0012\u00020\u00060\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u0019\u001a\b\u0012\u0004\u0012\u00020\u00060\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0011\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0012\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0016\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u001a\u001a\b\u0012\u0004\u0012\u00020\u00060\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0002\u001a\u0004\u0018\u00010\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\b\u001a\u0004\u0018\u00010\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0014\u001a\u0004\u0018\u00010\u0015X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\u0010X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u000eX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u000b\u001a\u0004\u0018\u00010\u0006X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006+"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/objects/AutoValue_SLObjectProfileData;", "Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectProfileData;", "objectUUIDValue", "Ljava/util/UUID;", "name", "Lcom/google/common/base/Optional;", "", "description", "ownerUUIDValue", "isTouchableValue", "", "touchNameValue", "isPayableValue", "saleTypeValue", "", "salePriceValue", "", "isCopyableValue", "isDeadValue", "floatingText", "payInfoValue", "Lcom/lumiyaviewer/lumiya/slproto/objects/PayInfo;", "isModifiableValue", "(Ljava/util/UUID;Lcom/google/common/base/Optional;Lcom/google/common/base/Optional;Ljava/util/UUID;ZLjava/lang/String;ZBIZZLcom/google/common/base/Optional;Lcom/lumiyaviewer/lumiya/slproto/objects/PayInfo;Z)V", "descriptionValue", "floatingTextValue", "nameValue", "equals", "obj", "", "hashCode", "isCopyable", "isDead", "isModifiable", "isPayable", "isTouchable", "objectUUID", "ownerUUID", "payInfo", "salePrice", "saleType", "toString", "touchName", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class AutoValue_SLObjectProfileData extends SLObjectProfileData {

    /* JADX INFO: renamed from: descriptionValue, reason: from kotlin metadata and from toString */
    private final Optional<String> description;

    /* JADX INFO: renamed from: floatingTextValue, reason: from kotlin metadata and from toString */
    private final Optional<String> floatingText;

    /* JADX INFO: renamed from: isCopyableValue, reason: from kotlin metadata and from toString */
    private final boolean isCopyable;

    /* JADX INFO: renamed from: isDeadValue, reason: from kotlin metadata and from toString */
    private final boolean isDead;

    /* JADX INFO: renamed from: isModifiableValue, reason: from kotlin metadata and from toString */
    private final boolean isModifiable;

    /* JADX INFO: renamed from: isPayableValue, reason: from kotlin metadata and from toString */
    private final boolean isPayable;

    /* JADX INFO: renamed from: isTouchableValue, reason: from kotlin metadata and from toString */
    private final boolean isTouchable;

    /* JADX INFO: renamed from: nameValue, reason: from kotlin metadata and from toString */
    private final Optional<String> name;
    private final UUID objectUUIDValue;

    /* JADX INFO: renamed from: ownerUUIDValue, reason: from kotlin metadata and from toString */
    private final UUID ownerUUID;

    /* JADX INFO: renamed from: payInfoValue, reason: from kotlin metadata and from toString */
    private final PayInfo payInfo;

    /* JADX INFO: renamed from: salePriceValue, reason: from kotlin metadata and from toString */
    private final int salePrice;

    /* JADX INFO: renamed from: saleTypeValue, reason: from kotlin metadata and from toString */
    private final byte saleType;

    /* JADX INFO: renamed from: touchNameValue, reason: from kotlin metadata and from toString */
    private final String touchName;

    public AutoValue_SLObjectProfileData(UUID objectUUIDValue, Optional<String> name, Optional<String> description, UUID ownerUUIDValue, boolean isTouchableValue, String touchNameValue, boolean isPayableValue, byte saleTypeValue, int salePriceValue, boolean isCopyableValue, boolean isDeadValue, Optional<String> floatingText, PayInfo payInfoValue, boolean isModifiableValue) {
        Intrinsics.checkNotNullParameter(name, "name");
        Intrinsics.checkNotNullParameter(description, "description");
        Intrinsics.checkNotNullParameter(floatingText, "floatingText");
        this.objectUUIDValue = objectUUIDValue;
        this.ownerUUID = ownerUUIDValue;
        this.isTouchable = isTouchableValue;
        this.touchName = touchNameValue;
        this.isPayable = isPayableValue;
        this.saleType = saleTypeValue;
        this.salePrice = salePriceValue;
        this.isCopyable = isCopyableValue;
        this.isDead = isDeadValue;
        this.payInfo = payInfoValue;
        this.isModifiable = isModifiableValue;
        this.name = name;
        this.description = description;
        this.floatingText = floatingText;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.objects.SLObjectProfileData
    public Optional<String> description() {
        return this.description;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.objects.SLObjectProfileData
    public Optional<String> floatingText() {
        return this.floatingText;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.objects.SLObjectProfileData
    /* JADX INFO: renamed from: isCopyable, reason: from getter */
    public boolean getIsCopyable() {
        return this.isCopyable;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.objects.SLObjectProfileData
    /* JADX INFO: renamed from: isDead, reason: from getter */
    public boolean getIsDead() {
        return this.isDead;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.objects.SLObjectProfileData
    /* JADX INFO: renamed from: isModifiable, reason: from getter */
    public boolean getIsModifiable() {
        return this.isModifiable;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.objects.SLObjectProfileData
    /* JADX INFO: renamed from: isPayable, reason: from getter */
    public boolean getIsPayable() {
        return this.isPayable;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.objects.SLObjectProfileData
    /* JADX INFO: renamed from: isTouchable, reason: from getter */
    public boolean getIsTouchable() {
        return this.isTouchable;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.objects.SLObjectProfileData
    public Optional<String> name() {
        return this.name;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.objects.SLObjectProfileData
    /* JADX INFO: renamed from: objectUUID, reason: from getter */
    public UUID getObjectUUIDValue() {
        return this.objectUUIDValue;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.objects.SLObjectProfileData
    /* JADX INFO: renamed from: ownerUUID, reason: from getter */
    public UUID getOwnerUUID() {
        return this.ownerUUID;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.objects.SLObjectProfileData
    /* JADX INFO: renamed from: payInfo, reason: from getter */
    public PayInfo getPayInfo() {
        return this.payInfo;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.objects.SLObjectProfileData
    /* JADX INFO: renamed from: salePrice, reason: from getter */
    public int getSalePrice() {
        return this.salePrice;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.objects.SLObjectProfileData
    /* JADX INFO: renamed from: saleType, reason: from getter */
    public byte getSaleType() {
        return this.saleType;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.objects.SLObjectProfileData
    /* JADX INFO: renamed from: touchName, reason: from getter */
    public String getTouchName() {
        return this.touchName;
    }

    public boolean equals(Object obj) {
        if (obj == this) {
            return true;
        }
        if (obj instanceof SLObjectProfileData) {
            return Intrinsics.areEqual(this.objectUUIDValue, ((SLObjectProfileData) obj).getObjectUUIDValue()) && Intrinsics.areEqual(this.name, ((SLObjectProfileData) obj).name()) && Intrinsics.areEqual(this.description, ((SLObjectProfileData) obj).description()) && Intrinsics.areEqual(this.ownerUUID, ((SLObjectProfileData) obj).getOwnerUUID()) && this.isTouchable == ((SLObjectProfileData) obj).getIsTouchable() && Intrinsics.areEqual(this.touchName, ((SLObjectProfileData) obj).getTouchName()) && this.isPayable == ((SLObjectProfileData) obj).getIsPayable() && this.saleType == ((SLObjectProfileData) obj).getSaleType() && this.salePrice == ((SLObjectProfileData) obj).getSalePrice() && this.isCopyable == ((SLObjectProfileData) obj).getIsCopyable() && this.isDead == ((SLObjectProfileData) obj).getIsDead() && Intrinsics.areEqual(this.floatingText, ((SLObjectProfileData) obj).floatingText()) && Intrinsics.areEqual(this.payInfo, ((SLObjectProfileData) obj).getPayInfo()) && this.isModifiable == ((SLObjectProfileData) obj).getIsModifiable();
        }
        return false;
    }

    public int hashCode() {
        UUID uuid = this.objectUUIDValue;
        int h = (uuid != null ? uuid.hashCode() : 0) ^ AutoValue_DrawableTextureParams.HASH_SEED;
        int h2 = ((((h * AutoValue_DrawableTextureParams.HASH_SEED) ^ this.name.hashCode()) * AutoValue_DrawableTextureParams.HASH_SEED) ^ this.description.hashCode()) * AutoValue_DrawableTextureParams.HASH_SEED;
        UUID uuid2 = this.ownerUUID;
        int h3 = (((h2 ^ (uuid2 != null ? uuid2.hashCode() : 0)) * AutoValue_DrawableTextureParams.HASH_SEED) ^ (this.isTouchable ? 1231 : 1237)) * AutoValue_DrawableTextureParams.HASH_SEED;
        String str = this.touchName;
        int h4 = (((((((((((((h3 ^ (str != null ? str.hashCode() : 0)) * AutoValue_DrawableTextureParams.HASH_SEED) ^ (this.isPayable ? 1231 : 1237)) * AutoValue_DrawableTextureParams.HASH_SEED) ^ this.saleType) * AutoValue_DrawableTextureParams.HASH_SEED) ^ this.salePrice) * AutoValue_DrawableTextureParams.HASH_SEED) ^ (this.isCopyable ? 1231 : 1237)) * AutoValue_DrawableTextureParams.HASH_SEED) ^ (this.isDead ? 1231 : 1237)) * AutoValue_DrawableTextureParams.HASH_SEED) ^ this.floatingText.hashCode()) * AutoValue_DrawableTextureParams.HASH_SEED;
        PayInfo payInfo = this.payInfo;
        return ((h4 ^ (payInfo != null ? payInfo.hashCode() : 0)) * AutoValue_DrawableTextureParams.HASH_SEED) ^ (this.isModifiable ? 1231 : 1237);
    }

    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("SLObjectProfileData{objectUUID=").append(this.objectUUIDValue).append(", name=").append(this.name).append(", description=").append(this.description).append(", ownerUUID=").append(this.ownerUUID).append(", isTouchable=").append(this.isTouchable).append(", touchName=").append(this.touchName).append(", isPayable=").append(this.isPayable).append(", saleType=").append((int) this.saleType).append(", salePrice=").append(this.salePrice).append(", isCopyable=").append(this.isCopyable).append(", isDead=").append(this.isDead).append(", floatingText=");
        sb.append(this.floatingText).append(", payInfo=").append(this.payInfo).append(", isModifiable=").append(this.isModifiable).append('}');
        return sb.toString();
    }
}
