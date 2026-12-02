package com.lumiyaviewer.lumiya.slproto.users.manager;

import com.google.common.base.Optional;
import com.google.common.collect.ImmutableList;
import com.lumiyaviewer.lumiya.render.tex.AutoValue_DrawableTextureParams;
import com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.ui.common.ChatterFragment;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: AutoValue_UnreadNotificationInfo_UnreadMessageSource.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000:\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0000\n\u0002\b\u0003\u0018\u00002\u00020\u0001B1\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\f\u0010\u0004\u001a\b\u0012\u0004\u0012\u00020\u00060\u0005\u0012\f\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\t0\b\u0012\u0006\u0010\n\u001a\u00020\u000b¢\u0006\u0002\u0010\fJ\b\u0010\u0002\u001a\u00020\u0003H\u0016J\u000e\u0010\u0004\u001a\b\u0012\u0004\u0012\u00020\u00060\u0005H\u0016J\u0013\u0010\r\u001a\u00020\u000e2\b\u0010\u000f\u001a\u0004\u0018\u00010\u0010H\u0096\u0002J\b\u0010\u0011\u001a\u00020\u000bH\u0016J\b\u0010\u0012\u001a\u00020\u0006H\u0016J\u000e\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\t0\bH\u0016J\b\u0010\n\u001a\u00020\u000bH\u0016R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u0004\u001a\b\u0012\u0004\u0012\u00020\u00060\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\t0\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u000bX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0013"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/AutoValue_UnreadNotificationInfo_UnreadMessageSource;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UnreadNotificationInfo$UnreadMessageSource;", ChatterFragment.CHATTER_ID_KEY, "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "chatterName", "Lcom/google/common/base/Optional;", "", "unreadMessages", "Lcom/google/common/collect/ImmutableList;", "Lcom/lumiyaviewer/lumiya/slproto/chat/generic/SLChatEvent;", "unreadMessagesCount", "", "(Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;Lcom/google/common/base/Optional;Lcom/google/common/collect/ImmutableList;I)V", "equals", "", "other", "", "hashCode", "toString", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class AutoValue_UnreadNotificationInfo_UnreadMessageSource extends UnreadNotificationInfo.UnreadMessageSource {
    private final ChatterID chatterID;
    private final Optional<String> chatterName;
    private final ImmutableList<SLChatEvent> unreadMessages;
    private final int unreadMessagesCount;

    public AutoValue_UnreadNotificationInfo_UnreadMessageSource(ChatterID chatterID, Optional<String> chatterName, ImmutableList<SLChatEvent> unreadMessages, int unreadMessagesCount) {
        Intrinsics.checkNotNullParameter(chatterID, "chatterID");
        Intrinsics.checkNotNullParameter(chatterName, "chatterName");
        Intrinsics.checkNotNullParameter(unreadMessages, "unreadMessages");
        this.chatterID = chatterID;
        this.chatterName = chatterName;
        this.unreadMessages = unreadMessages;
        this.unreadMessagesCount = unreadMessagesCount;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.users.manager.UnreadNotificationInfo.UnreadMessageSource
    /* JADX INFO: renamed from: chatterID, reason: from getter */
    public ChatterID getChatterID() {
        return this.chatterID;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.users.manager.UnreadNotificationInfo.UnreadMessageSource
    public Optional<String> chatterName() {
        return this.chatterName;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.users.manager.UnreadNotificationInfo.UnreadMessageSource
    public ImmutableList<SLChatEvent> unreadMessages() {
        return this.unreadMessages;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.users.manager.UnreadNotificationInfo.UnreadMessageSource
    /* JADX INFO: renamed from: unreadMessagesCount, reason: from getter */
    public int getUnreadMessagesCount() {
        return this.unreadMessagesCount;
    }

    public boolean equals(Object other) {
        if (other == this) {
            return true;
        }
        if (other instanceof UnreadNotificationInfo.UnreadMessageSource) {
            return Intrinsics.areEqual(this.chatterID, ((UnreadNotificationInfo.UnreadMessageSource) other).getChatterID()) && Intrinsics.areEqual(this.chatterName, ((UnreadNotificationInfo.UnreadMessageSource) other).chatterName()) && Intrinsics.areEqual(this.unreadMessages, ((UnreadNotificationInfo.UnreadMessageSource) other).unreadMessages()) && this.unreadMessagesCount == ((UnreadNotificationInfo.UnreadMessageSource) other).getUnreadMessagesCount();
        }
        return false;
    }

    public int hashCode() {
        int result = this.chatterID.hashCode();
        return (AutoValue_DrawableTextureParams.HASH_SEED * ((((result * AutoValue_DrawableTextureParams.HASH_SEED) ^ this.chatterName.hashCode()) * AutoValue_DrawableTextureParams.HASH_SEED) ^ this.unreadMessages.hashCode())) ^ this.unreadMessagesCount;
    }

    public String toString() {
        return "UnreadMessageSource{chatterID=" + this.chatterID + ", chatterName=" + this.chatterName + ", unreadMessages=" + this.unreadMessages + ", unreadMessagesCount=" + this.unreadMessagesCount + '}';
    }
}
