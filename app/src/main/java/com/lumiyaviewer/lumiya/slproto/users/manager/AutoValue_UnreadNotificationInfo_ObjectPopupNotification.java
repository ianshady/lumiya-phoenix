package com.lumiyaviewer.lumiya.slproto.users.manager;

import com.google.common.base.Optional;
import com.lumiyaviewer.lumiya.render.tex.AutoValue_DrawableTextureParams;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: AutoValue_UnreadNotificationInfo_ObjectPopupNotification.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u00002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\u0018\u00002\u00020\u0001B#\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\f\u0010\u0005\u001a\b\u0012\u0004\u0012\u00020\u00070\u0006¢\u0006\u0002\u0010\bJ\u0013\u0010\t\u001a\u00020\n2\b\u0010\u000b\u001a\u0004\u0018\u00010\fH\u0096\u0002J\b\u0010\u0002\u001a\u00020\u0003H\u0016J\b\u0010\r\u001a\u00020\u0003H\u0016J\u000e\u0010\u0005\u001a\b\u0012\u0004\u0012\u00020\u00070\u0006H\u0016J\b\u0010\u0004\u001a\u00020\u0003H\u0016J\b\u0010\u000e\u001a\u00020\u000fH\u0016R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u0005\u001a\b\u0012\u0004\u0012\u00020\u00070\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0010"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/AutoValue_UnreadNotificationInfo_ObjectPopupNotification;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UnreadNotificationInfo$ObjectPopupNotification;", "freshObjectPopupsCount", "", "objectPopupsCount", "lastObjectPopup", "Lcom/google/common/base/Optional;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UnreadNotificationInfo$ObjectPopupMessage;", "(IILcom/google/common/base/Optional;)V", "equals", "", "other", "", "hashCode", "toString", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class AutoValue_UnreadNotificationInfo_ObjectPopupNotification extends UnreadNotificationInfo.ObjectPopupNotification {
    private final int freshObjectPopupsCount;
    private final Optional<UnreadNotificationInfo.ObjectPopupMessage> lastObjectPopup;
    private final int objectPopupsCount;

    public AutoValue_UnreadNotificationInfo_ObjectPopupNotification(int freshObjectPopupsCount, int objectPopupsCount, Optional<UnreadNotificationInfo.ObjectPopupMessage> lastObjectPopup) {
        Intrinsics.checkNotNullParameter(lastObjectPopup, "lastObjectPopup");
        this.freshObjectPopupsCount = freshObjectPopupsCount;
        this.objectPopupsCount = objectPopupsCount;
        this.lastObjectPopup = lastObjectPopup;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.users.manager.UnreadNotificationInfo.ObjectPopupNotification
    /* JADX INFO: renamed from: freshObjectPopupsCount, reason: from getter */
    public int getFreshObjectPopupsCount() {
        return this.freshObjectPopupsCount;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.users.manager.UnreadNotificationInfo.ObjectPopupNotification
    public Optional<UnreadNotificationInfo.ObjectPopupMessage> lastObjectPopup() {
        return this.lastObjectPopup;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.users.manager.UnreadNotificationInfo.ObjectPopupNotification
    /* JADX INFO: renamed from: objectPopupsCount, reason: from getter */
    public int getObjectPopupsCount() {
        return this.objectPopupsCount;
    }

    public boolean equals(Object other) {
        if (other == this) {
            return true;
        }
        if (other instanceof UnreadNotificationInfo.ObjectPopupNotification) {
            return this.freshObjectPopupsCount == ((UnreadNotificationInfo.ObjectPopupNotification) other).getFreshObjectPopupsCount() && this.objectPopupsCount == ((UnreadNotificationInfo.ObjectPopupNotification) other).getObjectPopupsCount() && Intrinsics.areEqual(this.lastObjectPopup, ((UnreadNotificationInfo.ObjectPopupNotification) other).lastObjectPopup());
        }
        return false;
    }

    public int hashCode() {
        int result = this.freshObjectPopupsCount;
        return (AutoValue_DrawableTextureParams.HASH_SEED * ((result * AutoValue_DrawableTextureParams.HASH_SEED) ^ this.objectPopupsCount)) ^ this.lastObjectPopup.hashCode();
    }

    public String toString() {
        return "ObjectPopupNotification{freshObjectPopupsCount=" + this.freshObjectPopupsCount + ", objectPopupsCount=" + this.objectPopupsCount + ", lastObjectPopup=" + this.lastObjectPopup + '}';
    }
}
