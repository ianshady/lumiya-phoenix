package com.lumiyaviewer.lumiya.dao;

import android.content.Context;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.chat.ChatterDisplayInfo;
import com.lumiyaviewer.lumiya.ui.chat.contacts.ChatterItemViewBuilder;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: User.kt */
/* JADX INFO: loaded from: classes18.dex */
@Metadata(d1 = {"\u0000T\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\t\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u001a\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\u0018\u00002\u00020\u0001B\u0007\b\u0016¢\u0006\u0002\u0010\u0002B\u0011\b\u0016\u0012\b\u0010\u0003\u001a\u0004\u0018\u00010\u0004¢\u0006\u0002\u0010\u0005BO\b\u0016\u0012\b\u0010\u0003\u001a\u0004\u0018\u00010\u0004\u0012\b\u0010\u0006\u001a\u0004\u0018\u00010\u0007\u0012\b\u0010\b\u001a\u0004\u0018\u00010\t\u0012\b\u0010\n\u001a\u0004\u0018\u00010\t\u0012\u0006\u0010\u000b\u001a\u00020\f\u0012\u0006\u0010\r\u001a\u00020\f\u0012\u0006\u0010\u000e\u001a\u00020\u000f\u0012\u0006\u0010\u0010\u001a\u00020\u000f¢\u0006\u0002\u0010\u0011J \u0010)\u001a\u00020*2\u0006\u0010+\u001a\u00020,2\u0006\u0010-\u001a\u00020.2\u0006\u0010/\u001a\u000200H\u0016J\u0006\u00101\u001a\u00020\fJ\u0010\u00102\u001a\u0002032\u0006\u0010/\u001a\u000200H\u0016J\n\u00104\u001a\u0004\u0018\u00010\tH\u0016J\u0006\u00105\u001a\u00020\fJ\u0006\u00106\u001a\u00020\fJ\u0010\u00107\u001a\u00020*2\b\u0010\n\u001a\u0004\u0018\u00010\tR\u001c\u0010\u000b\u001a\u00020\f8GX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0012\u0010\u0013\"\u0004\b\u0014\u0010\u0015R\u0010\u0010\n\u001a\u0004\u0018\u00010\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u001e\u0010\u0003\u001a\u0004\u0018\u00010\u0004X\u0086\u000e¢\u0006\u0010\n\u0002\u0010\u0019\u001a\u0004\b\u0016\u0010\u0017\"\u0004\b\u0018\u0010\u0005R\u001a\u0010\r\u001a\u00020\fX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\r\u0010\u0013\"\u0004\b\u001a\u0010\u0015R\u001a\u0010\u000e\u001a\u00020\u000fX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u001b\u0010\u001c\"\u0004\b\u001d\u0010\u001eR\u001a\u0010\u0010\u001a\u00020\u000fX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u001f\u0010\u001c\"\u0004\b \u0010\u001eR\u001c\u0010\b\u001a\u0004\u0018\u00010\tX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b!\u0010\"\"\u0004\b#\u0010$R\u001c\u0010\u0006\u001a\u0004\u0018\u00010\u0007X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b%\u0010&\"\u0004\b'\u0010(¨\u00068"}, d2 = {"Lcom/lumiyaviewer/lumiya/dao/User;", "Lcom/lumiyaviewer/lumiya/ui/chat/ChatterDisplayInfo;", "()V", "id", "", "(Ljava/lang/Long;)V", "uuid", "Ljava/util/UUID;", "userName", "", "displayName", "badUUID", "", "isFriend", "rightsGiven", "", "rightsHas", "(Ljava/lang/Long;Ljava/util/UUID;Ljava/lang/String;Ljava/lang/String;ZZII)V", "getBadUUIDField", "()Z", "setBadUUID", "(Z)V", "getId", "()Ljava/lang/Long;", "setId", "Ljava/lang/Long;", "setFriend", "getRightsGiven", "()I", "setRightsGiven", "(I)V", "getRightsHas", "setRightsHas", "getUserName", "()Ljava/lang/String;", "setUserName", "(Ljava/lang/String;)V", "getUuid", "()Ljava/util/UUID;", "setUuid", "(Ljava/util/UUID;)V", "buildView", "", "context", "Landroid/content/Context;", "chatterItemViewBuilder", "Lcom/lumiyaviewer/lumiya/ui/chat/contacts/ChatterItemViewBuilder;", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "getBadUUID", "getChatterID", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "getDisplayName", "getIsFriend", "nameNeedsFetching", "setDisplayName", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class User implements ChatterDisplayInfo {
    private boolean badUUID;
    private String displayName;
    private Long id;
    private boolean isFriend;
    private int rightsGiven;
    private int rightsHas;
    private String userName;
    private UUID uuid;

    public final Long getId() {
        return this.id;
    }

    public final void setId(Long l) {
        this.id = l;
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

    public final boolean getBadUUIDField() {
        return this.badUUID;
    }

    public final void setBadUUID(boolean z) {
        this.badUUID = z;
    }

    public final boolean isFriend() {
        return this.isFriend;
    }

    public final void setFriend(boolean z) {
        this.isFriend = z;
    }

    public final int getRightsGiven() {
        return this.rightsGiven;
    }

    public final void setRightsGiven(int i) {
        this.rightsGiven = i;
    }

    public final int getRightsHas() {
        return this.rightsHas;
    }

    public final void setRightsHas(int i) {
        this.rightsHas = i;
    }

    public User() {
    }

    public User(Long id) {
        this.id = id;
    }

    public User(Long id, UUID uuid, String userName, String displayName, boolean badUUID, boolean isFriend, int rightsGiven, int rightsHas) {
        this.id = id;
        this.uuid = uuid;
        this.userName = userName;
        this.displayName = displayName;
        this.badUUID = badUUID;
        this.isFriend = isFriend;
        this.rightsGiven = rightsGiven;
        this.rightsHas = rightsHas;
    }

    @Override // com.lumiyaviewer.lumiya.ui.chat.ChatterDisplayInfo
    public void buildView(Context context, ChatterItemViewBuilder chatterItemViewBuilder, UserManager userManager) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(chatterItemViewBuilder, "chatterItemViewBuilder");
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        String str = this.displayName;
        if (str == null) {
            str = "";
        }
        chatterItemViewBuilder.setLabel(str);
        ChatterID chatterID = getChatterID(userManager);
        String str2 = this.displayName;
        chatterItemViewBuilder.setThumbnailChatterID(chatterID, str2 != null ? str2 : "");
    }

    public final boolean getBadUUID() {
        return this.badUUID;
    }

    @Override // com.lumiyaviewer.lumiya.ui.chat.ChatterDisplayInfo
    public ChatterID getChatterID(UserManager userManager) {
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        ChatterID.Companion companion = ChatterID.INSTANCE;
        UUID userID = userManager.getUserID();
        UUID uuid = this.uuid;
        Intrinsics.checkNotNull(uuid);
        return companion.getUserChatterID(userID, uuid);
    }

    @Override // com.lumiyaviewer.lumiya.ui.chat.ChatterDisplayInfo
    public String getDisplayName() {
        return this.displayName;
    }

    public final void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public final boolean getIsFriend() {
        return this.isFriend;
    }

    public final boolean nameNeedsFetching() {
        return (this.userName == null || this.displayName == null) && !this.badUUID;
    }
}
