package com.lumiyaviewer.lumiya.slproto.users.manager;

import android.content.Context;
import com.google.common.base.Strings;
import com.google.common.primitives.Booleans;
import com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.ui.chat.ChatterDisplayInfo;
import com.lumiyaviewer.lumiya.ui.chat.contacts.ChatterItemViewBuilder;
import com.lumiyaviewer.lumiya.ui.common.ChatterFragment;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ChatterDisplayData.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000V\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0010\u000f\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u000f\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u000b\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0016\u0018\u00002\u00020\u00012\b\u0012\u0004\u0012\u00020\u00000\u0002BC\b\u0016\u0012\u0006\u0010\u0003\u001a\u00020\u0004\u0012\b\u0010\u0005\u001a\u0004\u0018\u00010\u0006\u0012\u0006\u0010\u0007\u001a\u00020\b\u0012\u0006\u0010\t\u001a\u00020\n\u0012\b\u0010\u000b\u001a\u0004\u0018\u00010\f\u0012\u0006\u0010\r\u001a\u00020\u000e\u0012\u0006\u0010\u000f\u001a\u00020\b¢\u0006\u0002\u0010\u0010J \u0010\u001d\u001a\u00020\u001e2\u0006\u0010\u001f\u001a\u00020 2\u0006\u0010!\u001a\u00020\"2\u0006\u0010#\u001a\u00020$H\u0016J\u0011\u0010%\u001a\u00020\n2\u0006\u0010&\u001a\u00020\u0000H\u0096\u0002J\u0010\u0010\u0011\u001a\u00020\u00042\u0006\u0010#\u001a\u00020$H\u0016J\n\u0010'\u001a\u0004\u0018\u00010\u0006H\u0016J\u0010\u0010(\u001a\u00020\u00002\b\u0010)\u001a\u0004\u0018\u00010\u0006J\u000e\u0010*\u001a\u00020\u00002\u0006\u0010+\u001a\u00020\u000eJ\u000e\u0010,\u001a\u00020\u00002\u0006\u0010-\u001a\u00020\bJ\u000e\u0010.\u001a\u00020\u00002\u0006\u0010/\u001a\u000200J\u000e\u00101\u001a\u00020\u00002\u0006\u0010-\u001a\u00020\bR\u001a\u0010\u0003\u001a\u00020\u0004X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0011\u0010\u0012\"\u0004\b\u0013\u0010\u0014R\u0014\u0010\u0005\u001a\u0004\u0018\u00010\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\r\u001a\u00020\u000eX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0015\u0010\u0016\"\u0004\b\u0017\u0010\u0018R\u001a\u0010\u0007\u001a\u00020\bX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0007\u0010\u0019\"\u0004\b\u001a\u0010\u001bR\u0010\u0010\u001c\u001a\u0004\u0018\u00010\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\bX\u0082\u000e¢\u0006\u0002\n\u0000¨\u00062"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/ChatterDisplayData;", "Lcom/lumiyaviewer/lumiya/ui/chat/ChatterDisplayInfo;", "", ChatterFragment.CHATTER_ID_KEY, "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "displayName", "", "isOnline", "", "unreadCount", "", "chatEvent", "Lcom/lumiyaviewer/lumiya/slproto/chat/generic/SLChatEvent;", "distanceToUser", "", "voiceActive", "(Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;Ljava/lang/String;ZILcom/lumiyaviewer/lumiya/slproto/chat/generic/SLChatEvent;FZ)V", "getChatterID", "()Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "setChatterID", "(Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;)V", "getDistanceToUser", "()F", "setDistanceToUser", "(F)V", "()Z", "setOnline", "(Z)V", "lastMessage", "buildView", "", "context", "Landroid/content/Context;", "chatterItemViewBuilder", "Lcom/lumiyaviewer/lumiya/ui/chat/contacts/ChatterItemViewBuilder;", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "compareTo", "other", "getDisplayName", "withDisplayName", "str", "withDistanceToUser", "f", "withOnlineStatus", "z", "withUnreadInfo", "unreadMessageInfo", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UnreadMessageInfo;", "withVoiceActive", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class ChatterDisplayData implements ChatterDisplayInfo, Comparable<ChatterDisplayData> {
    private ChatterID chatterID;
    public String displayName;
    private float distanceToUser;
    private boolean isOnline;
    private SLChatEvent lastMessage;
    private int unreadCount;
    private boolean voiceActive;

    public final ChatterID getChatterID() {
        return this.chatterID;
    }

    public final void setChatterID(ChatterID chatterID) {
        Intrinsics.checkNotNullParameter(chatterID, "<set-?>");
        this.chatterID = chatterID;
    }

    public final float getDistanceToUser() {
        return this.distanceToUser;
    }

    public final void setDistanceToUser(float f) {
        this.distanceToUser = f;
    }

    /* JADX INFO: renamed from: isOnline, reason: from getter */
    public final boolean getIsOnline() {
        return this.isOnline;
    }

    public final void setOnline(boolean z) {
        this.isOnline = z;
    }

    public ChatterDisplayData(ChatterID chatterID, String displayName, boolean isOnline, int unreadCount, SLChatEvent chatEvent, float distanceToUser, boolean voiceActive) {
        Intrinsics.checkNotNullParameter(chatterID, "chatterID");
        this.chatterID = chatterID;
        this.displayName = displayName;
        this.isOnline = isOnline;
        this.unreadCount = unreadCount;
        this.lastMessage = chatEvent;
        this.distanceToUser = distanceToUser;
        this.voiceActive = voiceActive;
    }

    @Override // com.lumiyaviewer.lumiya.ui.chat.ChatterDisplayInfo
    public void buildView(Context context, ChatterItemViewBuilder chatterItemViewBuilder, UserManager userManager) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(chatterItemViewBuilder, "chatterItemViewBuilder");
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        chatterItemViewBuilder.setLabel(this.displayName);
        chatterItemViewBuilder.setThumbnailChatterID(this.chatterID, this.displayName);
        chatterItemViewBuilder.setOnlineStatusIcon(this.isOnline, this.isOnline);
        chatterItemViewBuilder.setUnreadCount(this.unreadCount);
        chatterItemViewBuilder.setVoiceActive(this.voiceActive);
        SLChatEvent message = this.lastMessage;
        if (message != null) {
            chatterItemViewBuilder.setLastMessage(message.getPlainTextMessage(context, userManager, true).toString());
        } else {
            chatterItemViewBuilder.setLastMessage(null);
        }
        chatterItemViewBuilder.setDistance(this.distanceToUser);
    }

    @Override // java.lang.Comparable
    public int compareTo(ChatterDisplayData other) {
        Intrinsics.checkNotNullParameter(other, "other");
        int compare = Booleans.compare(Strings.isNullOrEmpty(this.displayName), Strings.isNullOrEmpty(other.displayName));
        if (compare != 0) {
            return compare;
        }
        String str = this.displayName;
        if (str == null) {
            str = "";
        }
        String str2 = other.displayName;
        int compareTo = str.compareTo(str2 != null ? str2 : "");
        return compareTo != 0 ? compareTo : this.chatterID.compareTo(other.chatterID);
    }

    @Override // com.lumiyaviewer.lumiya.ui.chat.ChatterDisplayInfo
    public ChatterID getChatterID(UserManager userManager) {
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        return this.chatterID;
    }

    @Override // com.lumiyaviewer.lumiya.ui.chat.ChatterDisplayInfo
    public String getDisplayName() {
        return this.displayName;
    }

    /* BUILD 9.49: unread count for the chat-panel tab
     * new-message flash (field already maintained by
     * withUnreadInfo; no behaviour change). */
    public final int getUnreadCount() {
        return this.unreadCount;
    }

    public final ChatterDisplayData withDisplayName(String str) {
        return new ChatterDisplayData(this.chatterID, str, this.isOnline, this.unreadCount, this.lastMessage, this.distanceToUser, this.voiceActive);
    }

    public final ChatterDisplayData withDistanceToUser(float f) {
        return new ChatterDisplayData(this.chatterID, this.displayName, this.isOnline, this.unreadCount, this.lastMessage, f, this.voiceActive);
    }

    public final ChatterDisplayData withOnlineStatus(boolean z) {
        return new ChatterDisplayData(this.chatterID, this.displayName, z, this.unreadCount, this.lastMessage, this.distanceToUser, this.voiceActive);
    }

    public final ChatterDisplayData withUnreadInfo(UnreadMessageInfo unreadMessageInfo) {
        Intrinsics.checkNotNullParameter(unreadMessageInfo, "unreadMessageInfo");
        return new ChatterDisplayData(this.chatterID, this.displayName, this.isOnline, unreadMessageInfo.getUnreadCount(), unreadMessageInfo.getLastMessage(), this.distanceToUser, this.voiceActive);
    }

    public final ChatterDisplayData withVoiceActive(boolean z) {
        return new ChatterDisplayData(this.chatterID, this.displayName, this.isOnline, this.unreadCount, this.lastMessage, this.distanceToUser, z);
    }
}
