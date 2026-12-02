package com.lumiyaviewer.lumiya.slproto.objects;

import com.google.common.base.Optional;
import com.google.common.base.Strings;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SLObjectProfileData.kt */
/* JADX INFO: loaded from: classes20.dex */
@Metadata(d1 = {"\u0000<\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0005\n\u0002\b\u0003\b&\u0018\u0000 \u00182\u00020\u0001:\u0001\u0018B\u0005¢\u0006\u0002\u0010\u0002J\u000e\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u0004H&J\u000e\u0010\u0006\u001a\b\u0012\u0004\u0012\u00020\u00050\u0004H&J\b\u0010\u0007\u001a\u00020\bH&J\b\u0010\t\u001a\u00020\bH&J\b\u0010\n\u001a\u00020\bH&J\b\u0010\u000b\u001a\u00020\bH&J\b\u0010\f\u001a\u00020\bH&J\u000e\u0010\r\u001a\b\u0012\u0004\u0012\u00020\u00050\u0004H&J\n\u0010\u000e\u001a\u0004\u0018\u00010\u000fH&J\n\u0010\u0010\u001a\u0004\u0018\u00010\u000fH&J\n\u0010\u0011\u001a\u0004\u0018\u00010\u0012H&J\b\u0010\u0013\u001a\u00020\u0014H&J\b\u0010\u0015\u001a\u00020\u0016H&J\n\u0010\u0017\u001a\u0004\u0018\u00010\u0005H&¨\u0006\u0019"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectProfileData;", "", "()V", "description", "Lcom/google/common/base/Optional;", "", "floatingText", "isCopyable", "", "isDead", "isModifiable", "isPayable", "isTouchable", "name", "objectUUID", "Ljava/util/UUID;", "ownerUUID", "payInfo", "Lcom/lumiyaviewer/lumiya/slproto/objects/PayInfo;", "salePrice", "", "saleType", "", "touchName", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public abstract class SLObjectProfileData {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);

    @JvmStatic
    public static final SLObjectProfileData create(SLObjectInfo sLObjectInfo) {
        return INSTANCE.create(sLObjectInfo);
    }

    public abstract Optional<String> description();

    public abstract Optional<String> floatingText();

    /* JADX INFO: renamed from: isCopyable */
    public abstract boolean getIsCopyable();

    /* JADX INFO: renamed from: isDead */
    public abstract boolean getIsDead();

    /* JADX INFO: renamed from: isModifiable */
    public abstract boolean getIsModifiable();

    /* JADX INFO: renamed from: isPayable */
    public abstract boolean getIsPayable();

    /* JADX INFO: renamed from: isTouchable */
    public abstract boolean getIsTouchable();

    public abstract Optional<String> name();

    /* JADX INFO: renamed from: objectUUID */
    public abstract UUID getObjectUUIDValue();

    /* JADX INFO: renamed from: ownerUUID */
    public abstract UUID getOwnerUUID();

    /* JADX INFO: renamed from: payInfo */
    public abstract PayInfo getPayInfo();

    /* JADX INFO: renamed from: salePrice */
    public abstract int getSalePrice();

    /* JADX INFO: renamed from: saleType */
    public abstract byte getSaleType();

    /* JADX INFO: renamed from: touchName */
    public abstract String getTouchName();

    /* JADX INFO: compiled from: SLObjectProfileData.kt */
    @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0010\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u0006H\u0007¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectProfileData$Companion;", "", "()V", "create", "Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectProfileData;", "sLObjectInfo", "Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectInfo;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final SLObjectProfileData create(SLObjectInfo sLObjectInfo) {
            Intrinsics.checkNotNullParameter(sLObjectInfo, "sLObjectInfo");
            HoverText hoverText = sLObjectInfo.getHoverText();
            UUID id = sLObjectInfo.getId();
            Optional optionalOf = sLObjectInfo.getNameKnown() ? Optional.of(Strings.nullToEmpty(sLObjectInfo.name)) : Optional.absent();
            Intrinsics.checkNotNull(optionalOf);
            Optional optionalFromNullable = Optional.fromNullable(sLObjectInfo.getDescription());
            Intrinsics.checkNotNullExpressionValue(optionalFromNullable, "fromNullable(...)");
            UUID ownerUUID = sLObjectInfo.getOwnerUUID();
            boolean zIsTouchable = sLObjectInfo.isTouchable();
            String touchName = sLObjectInfo.getTouchName();
            boolean zIsPayable = sLObjectInfo.isPayable();
            byte saleType = sLObjectInfo.getSaleType();
            int salePrice = sLObjectInfo.getSalePrice();
            boolean z = (sLObjectInfo.getUpdateFlags() & 8) != 0;
            boolean isDead = sLObjectInfo.getIsDead();
            Optional optionalFromNullable2 = Optional.fromNullable(hoverText != null ? Strings.emptyToNull(hoverText.getTextValue()) : null);
            Intrinsics.checkNotNullExpressionValue(optionalFromNullable2, "fromNullable(...)");
            return new AutoValue_SLObjectProfileData(id, optionalOf, optionalFromNullable, ownerUUID, zIsTouchable, touchName, zIsPayable, saleType, salePrice, z, isDead, optionalFromNullable2, sLObjectInfo.getPayInfo(), (sLObjectInfo.getUpdateFlags() & 4) != 0);
        }
    }
}
