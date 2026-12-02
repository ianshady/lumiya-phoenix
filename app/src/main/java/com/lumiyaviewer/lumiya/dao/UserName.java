package com.lumiyaviewer.lumiya.dao;

import com.google.common.base.Objects;
import com.google.common.base.Strings;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: UserName.kt */
/* JADX INFO: loaded from: classes18.dex */
@Metadata(d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u000f\u0018\u00002\u00020\u0001B5\b\u0007\u0012\n\b\u0002\u0010\u0002\u001a\u0004\u0018\u00010\u0003\u0012\n\b\u0002\u0010\u0004\u001a\u0004\u0018\u00010\u0005\u0012\n\b\u0002\u0010\u0006\u001a\u0004\u0018\u00010\u0005\u0012\b\b\u0002\u0010\u0007\u001a\u00020\b¢\u0006\u0002\u0010\tJ\u0006\u0010\u0014\u001a\u00020\bJ\u000e\u0010\u0015\u001a\u00020\b2\u0006\u0010\u0016\u001a\u00020\u0000R\u001c\u0010\u0006\u001a\u0004\u0018\u00010\u0005X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\n\u0010\u000b\"\u0004\b\f\u0010\rR\u0012\u0010\u0007\u001a\u00020\b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u001c\u0010\u0004\u001a\u0004\u0018\u00010\u0005X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u000e\u0010\u000b\"\u0004\b\u000f\u0010\rR\u001c\u0010\u0002\u001a\u0004\u0018\u00010\u0003X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0010\u0010\u0011\"\u0004\b\u0012\u0010\u0013¨\u0006\u0017"}, d2 = {"Lcom/lumiyaviewer/lumiya/dao/UserName;", "", "uuid", "Ljava/util/UUID;", "userName", "", "displayName", "isBadUUID", "", "(Ljava/util/UUID;Ljava/lang/String;Ljava/lang/String;Z)V", "getDisplayName", "()Ljava/lang/String;", "setDisplayName", "(Ljava/lang/String;)V", "getUserName", "setUserName", "getUuid", "()Ljava/util/UUID;", "setUuid", "(Ljava/util/UUID;)V", "isComplete", "mergeWith", "other", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class UserName {
    private String displayName;
    public boolean isBadUUID;
    private String userName;
    private UUID uuid;

    public UserName() {
        this(null, null, null, false, 15, null);
    }

    public UserName(UUID uuid) {
        this(uuid, null, null, false, 14, null);
    }

    public UserName(UUID uuid, String str) {
        this(uuid, str, null, false, 12, null);
    }

    public UserName(UUID uuid, String str, String str2) {
        this(uuid, str, str2, false, 8, null);
    }

    public UserName(UUID uuid, String userName, String displayName, boolean isBadUUID) {
        this.uuid = uuid;
        this.userName = userName;
        this.displayName = displayName;
        this.isBadUUID = isBadUUID;
    }

    public /* synthetic */ UserName(UUID uuid, String str, String str2, boolean z, int i, DefaultConstructorMarker defaultConstructorMarker) {
        this((i & 1) != 0 ? null : uuid, (i & 2) != 0 ? null : str, (i & 4) != 0 ? null : str2, (i & 8) != 0 ? false : z);
    }

    public final UUID getUuid() {
        return this.uuid;
    }

    public final void setUuid(UUID uuid) {
        this.uuid = uuid;
    }

    public final String getUserName() {
        return this.userName;
    }

    public final void setUserName(String str) {
        this.userName = str;
    }

    public final String getDisplayName() {
        return this.displayName;
    }

    public final void setDisplayName(String str) {
        this.displayName = str;
    }

    public final boolean isComplete() {
        if (this.isBadUUID) {
            return true;
        }
        if (Strings.isNullOrEmpty(this.userName)) {
            return false;
        }
        return !Strings.isNullOrEmpty(this.displayName);
    }

    public final boolean mergeWith(UserName other) {
        Intrinsics.checkNotNullParameter(other, "other");
        if (other.isBadUUID && !this.isBadUUID) {
            this.isBadUUID = true;
            return true;
        }
        if (this.isBadUUID) {
            return false;
        }
        boolean changed = false;
        if (!Strings.isNullOrEmpty(other.userName) && !Objects.equal(this.userName, other.userName)) {
            this.userName = other.userName;
            changed = true;
        }
        if (!Strings.isNullOrEmpty(other.displayName) && !Objects.equal(this.displayName, other.displayName)) {
            this.displayName = other.displayName;
            return true;
        }
        return changed;
    }
}
