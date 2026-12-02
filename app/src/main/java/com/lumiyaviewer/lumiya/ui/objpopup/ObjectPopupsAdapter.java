package com.lumiyaviewer.lumiya.ui.objpopup;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.recyclerview.widget.RecyclerView;
import com.lumiyaviewer.lumiya.slproto.chat.generic.ChatEventViewHolder;
import com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent;
import com.lumiyaviewer.lumiya.slproto.users.manager.SubscribableList;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.common.RecyclerSubscribableListAdapter;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ObjectPopupsAdapter.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000D\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\u0018\u00002\b\u0012\u0004\u0012\u00020\u00020\u0001B#\u0012\u0006\u0010\u0003\u001a\u00020\u0004\u0012\f\u0010\u0005\u001a\b\u0012\u0004\u0012\u00020\u00020\u0006\u0012\u0006\u0010\u0007\u001a\u00020\b¢\u0006\u0002\u0010\tJ\u0018\u0010\f\u001a\u00020\r2\u0006\u0010\u000e\u001a\u00020\u000f2\u0006\u0010\u0010\u001a\u00020\u0002H\u0014J\u0018\u0010\u0011\u001a\u00020\u000f2\u0006\u0010\u0012\u001a\u00020\u00132\u0006\u0010\u0014\u001a\u00020\u0015H\u0014J\u0010\u0010\u0016\u001a\u00020\u00152\u0006\u0010\u0010\u001a\u00020\u0002H\u0014R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u000bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0017"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/objpopup/ObjectPopupsAdapter;", "Lcom/lumiyaviewer/lumiya/ui/common/RecyclerSubscribableListAdapter;", "Lcom/lumiyaviewer/lumiya/slproto/chat/generic/SLChatEvent;", "context", "Landroid/content/Context;", "subscribableList", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/SubscribableList;", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "(Landroid/content/Context;Lcom/lumiyaviewer/lumiya/slproto/users/manager/SubscribableList;Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;)V", "layoutInflater", "Landroid/view/LayoutInflater;", "bindObjectViewHolder", "", "viewHolder", "Landroidx/recyclerview/widget/RecyclerView$ViewHolder;", "chatEvent", "createObjectViewHolder", "viewGroup", "Landroid/view/ViewGroup;", "i", "", "getObjectViewType", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class ObjectPopupsAdapter extends RecyclerSubscribableListAdapter<SLChatEvent> {
    private final Context context;
    private final LayoutInflater layoutInflater;
    private final UserManager userManager;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public ObjectPopupsAdapter(Context context, SubscribableList<SLChatEvent> subscribableList, UserManager userManager) {
        super(subscribableList);
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(subscribableList, "subscribableList");
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        this.context = context;
        this.userManager = userManager;
        LayoutInflater layoutInflaterFrom = LayoutInflater.from(this.context);
        Intrinsics.checkNotNullExpressionValue(layoutInflaterFrom, "from(...)");
        this.layoutInflater = layoutInflaterFrom;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.lumiyaviewer.lumiya.ui.common.RecyclerSubscribableListAdapter
    public void bindObjectViewHolder(RecyclerView.ViewHolder viewHolder, SLChatEvent chatEvent) {
        Intrinsics.checkNotNullParameter(viewHolder, "viewHolder");
        Intrinsics.checkNotNullParameter(chatEvent, "chatEvent");
        if (viewHolder instanceof ChatEventViewHolder) {
            chatEvent.bindViewHolder((ChatEventViewHolder) viewHolder, this.userManager, null);
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.RecyclerSubscribableListAdapter
    protected RecyclerView.ViewHolder createObjectViewHolder(ViewGroup viewGroup, int i) {
        Intrinsics.checkNotNullParameter(viewGroup, "viewGroup");
        return SLChatEvent.INSTANCE.createViewHolder(this.layoutInflater, i, viewGroup, this);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.lumiyaviewer.lumiya.ui.common.RecyclerSubscribableListAdapter
    public int getObjectViewType(SLChatEvent chatEvent) {
        Intrinsics.checkNotNullParameter(chatEvent, "chatEvent");
        return chatEvent.getViewType().ordinal();
    }
}
