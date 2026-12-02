package com.lumiyaviewer.lumiya.slproto.users.manager;

import com.lumiyaviewer.lumiya.render.tex.AutoValue_DrawableTextureParams;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: AutoValue_UnreadNotificationInfo_ObjectPopupMessage.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\u0018\u00002\u00020\u0001B\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003¢\u0006\u0002\u0010\u0005J\u0013\u0010\u0006\u001a\u00020\u00072\b\u0010\b\u001a\u0004\u0018\u00010\tH\u0096\u0002J\b\u0010\n\u001a\u00020\u000bH\u0016J\b\u0010\u0004\u001a\u00020\u0003H\u0016J\b\u0010\u0002\u001a\u00020\u0003H\u0016J\b\u0010\f\u001a\u00020\u0003H\u0016R\u000e\u0010\u0004\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\r"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/AutoValue_UnreadNotificationInfo_ObjectPopupMessage;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UnreadNotificationInfo$ObjectPopupMessage;", "objectName", "", "message", "(Ljava/lang/String;Ljava/lang/String;)V", "equals", "", "other", "", "hashCode", "", "toString", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class AutoValue_UnreadNotificationInfo_ObjectPopupMessage extends UnreadNotificationInfo.ObjectPopupMessage {
    private final String message;
    private final String objectName;

    public AutoValue_UnreadNotificationInfo_ObjectPopupMessage(String objectName, String message) {
        Intrinsics.checkNotNullParameter(objectName, "objectName");
        Intrinsics.checkNotNullParameter(message, "message");
        this.objectName = objectName;
        this.message = message;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.users.manager.UnreadNotificationInfo.ObjectPopupMessage
    /* JADX INFO: renamed from: message, reason: from getter */
    public String getMessage() {
        return this.message;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.users.manager.UnreadNotificationInfo.ObjectPopupMessage
    /* JADX INFO: renamed from: objectName, reason: from getter */
    public String getObjectName() {
        return this.objectName;
    }

    public boolean equals(Object other) {
        if (other == this) {
            return true;
        }
        if (other instanceof UnreadNotificationInfo.ObjectPopupMessage) {
            return Intrinsics.areEqual(this.objectName, ((UnreadNotificationInfo.ObjectPopupMessage) other).getObjectName()) && Intrinsics.areEqual(this.message, ((UnreadNotificationInfo.ObjectPopupMessage) other).getMessage());
        }
        return false;
    }

    public int hashCode() {
        int result = this.objectName.hashCode();
        return (AutoValue_DrawableTextureParams.HASH_SEED * result) ^ this.message.hashCode();
    }

    public String toString() {
        return "ObjectPopupMessage{objectName=" + this.objectName + ", message=" + this.message + '}';
    }
}
