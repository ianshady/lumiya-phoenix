package com.lumiyaviewer.lumiya.ui.chat;

import android.content.Context;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.chat.contacts.ChatterItemViewBuilder;
import kotlin.Metadata;

/* JADX INFO: compiled from: ChatterDisplayInfo.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u0000.\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\bf\u0018\u00002\u00020\u0001J \u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\tH&J\u0010\u0010\n\u001a\u00020\u000b2\u0006\u0010\b\u001a\u00020\tH&J\n\u0010\f\u001a\u0004\u0018\u00010\rH&¨\u0006\u000e"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/ChatterDisplayInfo;", "", "buildView", "", "context", "Landroid/content/Context;", "builder", "Lcom/lumiyaviewer/lumiya/ui/chat/contacts/ChatterItemViewBuilder;", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "getChatterID", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "getDisplayName", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public interface ChatterDisplayInfo {
    void buildView(Context context, ChatterItemViewBuilder builder, UserManager userManager);

    ChatterID getChatterID(UserManager userManager);

    String getDisplayName();
}
