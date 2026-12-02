package com.lumiyaviewer.lumiya.ui.chat.contacts;

import android.content.Context;
import android.widget.ListAdapter;
import androidx.loader.app.LoaderManager;
import com.lumiyaviewer.lumiya.slproto.users.manager.ChatterListType;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.common.UserListFragment;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: NearbyUsersFragment.kt */
/* JADX INFO: loaded from: classes14.dex */
@Metadata(d1 = {"\u0000$\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002J \u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\nH\u0014¨\u0006\u000b"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/contacts/NearbyUsersFragment;", "Lcom/lumiyaviewer/lumiya/ui/common/UserListFragment;", "()V", "createListAdapter", "Landroid/widget/ListAdapter;", "context", "Landroid/content/Context;", "loaderManager", "Landroidx/loader/app/LoaderManager;", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class NearbyUsersFragment extends UserListFragment {
    @Override // com.lumiyaviewer.lumiya.ui.common.UserListFragment
    protected ListAdapter createListAdapter(Context context, LoaderManager loaderManager, UserManager userManager) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(loaderManager, "loaderManager");
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        ChatterListSubscriptionAdapter $this$createListAdapter_u24lambda_u240 = new ChatterListSubscriptionAdapter(context, userManager, ChatterListType.Nearby, null, 8, null);
        $this$createListAdapter_u24lambda_u240.setUserDistanceInline(false);
        return $this$createListAdapter_u24lambda_u240;
    }
}
