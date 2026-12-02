package com.lumiyaviewer.lumiya.ui.chat;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.recyclerview.widget.RecyclerView;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.react.UIThreadExecutor;
import com.lumiyaviewer.lumiya.slproto.chat.generic.ChatEventViewHolder;
import com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.chatsrc.ChatMessageSource;
import com.lumiyaviewer.lumiya.slproto.users.manager.ChatMessageLoader;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.common.ChatterFragment;
import com.lumiyaviewer.lumiya.utils.wlist.ChunkedListLoader;
import java.lang.ref.WeakReference;
import java.util.concurrent.Executor;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ChatRecyclerAdapter.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u0000~\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\t\n\u0002\b\u0004\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0010\u0018\u00002\b\u0012\u0004\u0012\u00020\u00020\u00012\u00020\u00032\u00020\u0004:\u00029:B\u001d\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\u0006\u0010\u0007\u001a\u00020\b\u0012\u0006\u0010\t\u001a\u00020\n¢\u0006\u0002\u0010\u000bJ\b\u0010\u001d\u001a\u00020\u001eH\u0016J\u0010\u0010\u001f\u001a\u00020 2\u0006\u0010!\u001a\u00020\u001eH\u0016J\u0010\u0010\"\u001a\u00020\u001e2\u0006\u0010!\u001a\u00020\u001eH\u0016J\b\u0010#\u001a\u00020\u001cH\u0016J\u0006\u0010$\u001a\u00020%J\u0018\u0010&\u001a\u00020'2\u0006\u0010(\u001a\u00020\u00022\u0006\u0010!\u001a\u00020\u001eH\u0016J\u0018\u0010)\u001a\u00020\u00022\u0006\u0010*\u001a\u00020+2\u0006\u0010!\u001a\u00020\u001eH\u0016J\b\u0010,\u001a\u00020'H\u0016J\u0010\u0010-\u001a\u00020'2\u0006\u0010!\u001a\u00020\u001eH\u0016J\u0018\u0010.\u001a\u00020'2\u0006\u0010!\u001a\u00020\u001e2\u0006\u0010/\u001a\u00020\u001eH\u0016J\u0018\u00100\u001a\u00020'2\u0006\u0010!\u001a\u00020\u001e2\u0006\u0010/\u001a\u00020\u001eH\u0016J\b\u00101\u001a\u00020'H\u0016J\u0010\u00102\u001a\u00020'2\u0006\u0010(\u001a\u00020\u0002H\u0016J\u0006\u00103\u001a\u00020'J\u000e\u00104\u001a\u00020'2\u0006\u0010\u0017\u001a\u00020\u0018J\u0016\u00105\u001a\u00020'2\u0006\u0010!\u001a\u00020\u001e2\u0006\u0010/\u001a\u00020\u001eJ\u000e\u00106\u001a\u00020'2\u0006\u00107\u001a\u00020\u0016J\u0006\u00108\u001a\u00020'R\u0010\u0010\f\u001a\u0004\u0018\u00010\rX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u000fX\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u0010\u001a\u00020\u00118VX\u0096\u0004¢\u0006\u0006\u001a\u0004\b\u0012\u0010\u0013R\u0016\u0010\u0014\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\u00160\u0015X\u0082\u000e¢\u0006\u0002\n\u0000R\u0016\u0010\u0017\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\u00180\u0015X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0019\u001a\u00020\u001aX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u001b\u001a\u00020\u001cX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006;"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/ChatRecyclerAdapter;", "Landroidx/recyclerview/widget/RecyclerView$Adapter;", "Landroidx/recyclerview/widget/RecyclerView$ViewHolder;", "Lcom/lumiyaviewer/lumiya/utils/wlist/ChunkedListLoader$EventListener;", "Lcom/lumiyaviewer/lumiya/ui/chat/HasUserPicClickHandler;", "context", "Landroid/content/Context;", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", ChatterFragment.CHATTER_ID_KEY, "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "(Landroid/content/Context;Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;)V", "chatMessageLoader", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/ChatMessageLoader;", "inflater", "Landroid/view/LayoutInflater;", "listEventsExecutor", "Ljava/util/concurrent/Executor;", "getListEventsExecutor", "()Ljava/util/concurrent/Executor;", "onAdapterDataChangedListener", "Ljava/lang/ref/WeakReference;", "Lcom/lumiyaviewer/lumiya/ui/chat/ChatRecyclerAdapter$OnAdapterDataChanged;", "onUserPicClickedListener", "Lcom/lumiyaviewer/lumiya/ui/chat/ChatRecyclerAdapter$OnUserPicClickedListener;", "timestampUpdater", "Lcom/lumiyaviewer/lumiya/ui/chat/ChatEventTimestampUpdater;", "userPicClickListener", "Landroid/view/View$OnClickListener;", "getItemCount", "", "getItemId", "", "i", "getItemViewType", "getUserPicClickListener", "hasMoreItemsAtBottom", "", "onBindViewHolder", "", "viewHolder", "onCreateViewHolder", "viewGroup", "Landroid/view/ViewGroup;", "onListItemAddedAtEnd", "onListItemChanged", "onListItemsAdded", "i2", "onListItemsRemoved", "onListReloaded", "onViewRecycled", "restartAtBottom", "setOnUserPicClickedListener", "setVisibleRange", "startLoading", "onAdapterDataChanged", "stopLoading", "OnAdapterDataChanged", "OnUserPicClickedListener", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class ChatRecyclerAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> implements ChunkedListLoader.EventListener, HasUserPicClickHandler {
    private ChatMessageLoader chatMessageLoader;
    private final ChatterID chatterID;
    private final LayoutInflater inflater;
    private WeakReference<OnAdapterDataChanged> onAdapterDataChangedListener;
    private WeakReference<OnUserPicClickedListener> onUserPicClickedListener;
    private final ChatEventTimestampUpdater timestampUpdater;
    private final UserManager userManager;
    private final View.OnClickListener userPicClickListener;

    /* JADX INFO: compiled from: ChatRecyclerAdapter.kt */
    @Metadata(d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0003\bf\u0018\u00002\u00020\u0001J\b\u0010\u0002\u001a\u00020\u0003H&J\b\u0010\u0004\u001a\u00020\u0003H&J\b\u0010\u0005\u001a\u00020\u0003H&¨\u0006\u0006"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/ChatRecyclerAdapter$OnAdapterDataChanged;", "", "onAdapterDataAddedAtEnd", "", "onAdapterDataChanged", "onAdapterDataReloaded", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public interface OnAdapterDataChanged {
        void onAdapterDataAddedAtEnd();

        void onAdapterDataChanged();

        void onAdapterDataReloaded();
    }

    /* JADX INFO: compiled from: ChatRecyclerAdapter.kt */
    @Metadata(d1 = {"\u0000\u0016\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\bf\u0018\u00002\u00020\u0001J\u0010\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u0005H&¨\u0006\u0006"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/ChatRecyclerAdapter$OnUserPicClickedListener;", "", "onUserPicClicked", "", "chatMessageSource", "Lcom/lumiyaviewer/lumiya/slproto/users/chatsrc/ChatMessageSource;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public interface OnUserPicClickedListener {
        void onUserPicClicked(ChatMessageSource chatMessageSource);
    }

    public ChatRecyclerAdapter(Context context, UserManager userManager, ChatterID chatterID) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        Intrinsics.checkNotNullParameter(chatterID, "chatterID");
        this.userManager = userManager;
        this.chatterID = chatterID;
        LayoutInflater layoutInflaterFrom = LayoutInflater.from(context);
        Intrinsics.checkNotNullExpressionValue(layoutInflaterFrom, "from(...)");
        this.inflater = layoutInflaterFrom;
        this.timestampUpdater = new ChatEventTimestampUpdater(context);
        this.onAdapterDataChangedListener = new WeakReference<>(null);
        this.onUserPicClickedListener = new WeakReference<>(null);
        this.userPicClickListener = new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.ChatRecyclerAdapter$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                ChatRecyclerAdapter.userPicClickListener$lambda$0(ChatRecyclerAdapter.this, view);
            }
        };
        setHasStableIds(true);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void userPicClickListener$lambda$0(ChatRecyclerAdapter this$0, View view) {
        ChatMessageSource attachedMessageSource;
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        OnUserPicClickedListener onUserPicClickedListener = this$0.onUserPicClickedListener.get();
        if (onUserPicClickedListener != null && (view instanceof ChatterPicView) && (attachedMessageSource = ((ChatterPicView) view).getAttachedMessageSource()) != null) {
            onUserPicClickedListener.onUserPicClicked(attachedMessageSource);
        }
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        ChatMessageLoader chatMessageLoader = this.chatMessageLoader;
        if (chatMessageLoader != null) {
            return chatMessageLoader.size();
        }
        return 0;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public long getItemId(int i) {
        ChatMessageLoader chatMessageLoader = this.chatMessageLoader;
        if (chatMessageLoader != null) {
            return chatMessageLoader.get(i).getId().longValue();
        }
        return -1L;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemViewType(int i) {
        ChatMessageLoader chatMessageLoader = this.chatMessageLoader;
        if (chatMessageLoader != null) {
            return chatMessageLoader.get(i).getViewType();
        }
        return 0;
    }

    @Override // com.lumiyaviewer.lumiya.utils.wlist.ChunkedListLoader.EventListener
    public Executor getListEventsExecutor() {
        return UIThreadExecutor.INSTANCE.getSerialInstance();
    }

    @Override // com.lumiyaviewer.lumiya.ui.chat.HasUserPicClickHandler
    public View.OnClickListener getUserPicClickListener() {
        return this.userPicClickListener;
    }

    public final boolean hasMoreItemsAtBottom() {
        ChatMessageLoader chatMessageLoader = this.chatMessageLoader;
        if (chatMessageLoader != null) {
            return chatMessageLoader.getHasBelow();
        }
        return false;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(RecyclerView.ViewHolder viewHolder, int i) {
        SLChatEvent loadFromDatabaseObject;
        Intrinsics.checkNotNullParameter(viewHolder, "viewHolder");
        ChatMessageLoader chatMessageLoader = this.chatMessageLoader;
        if (chatMessageLoader == null || (loadFromDatabaseObject = SLChatEvent.INSTANCE.loadFromDatabaseObject(chatMessageLoader.get(i), this.userManager.getUserID())) == null || !(viewHolder instanceof ChatEventViewHolder)) {
            return;
        }
        loadFromDatabaseObject.bindViewHolder((ChatEventViewHolder) viewHolder, this.userManager, this.timestampUpdater);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        Intrinsics.checkNotNullParameter(viewGroup, "viewGroup");
        return SLChatEvent.INSTANCE.createViewHolder(this.inflater, i, viewGroup, this);
    }

    @Override // com.lumiyaviewer.lumiya.utils.wlist.ChunkedListLoader.EventListener
    public void onListItemAddedAtEnd() {
        OnAdapterDataChanged onAdapterDataChanged;
        if (this.chatMessageLoader == null || (onAdapterDataChanged = this.onAdapterDataChangedListener.get()) == null) {
            return;
        }
        onAdapterDataChanged.onAdapterDataAddedAtEnd();
    }

    @Override // com.lumiyaviewer.lumiya.utils.wlist.ChunkedListLoader.EventListener
    public void onListItemChanged(int i) {
        if (this.chatMessageLoader != null) {
            Debug.Printf("ChatView: item changed: position %d", Integer.valueOf(i));
            notifyItemChanged(i);
            OnAdapterDataChanged onAdapterDataChanged = this.onAdapterDataChangedListener.get();
            if (onAdapterDataChanged != null) {
                onAdapterDataChanged.onAdapterDataChanged();
            }
        }
    }

    @Override // com.lumiyaviewer.lumiya.utils.wlist.ChunkedListLoader.EventListener
    public void onListItemsAdded(int i, int i2) {
        ChatMessageLoader chatMessageLoader = this.chatMessageLoader;
        if (chatMessageLoader != null) {
            Debug.Printf("ChatView: items added: new size %d, position %d, count %d", Integer.valueOf(chatMessageLoader.size()), Integer.valueOf(i), Integer.valueOf(i2));
            notifyItemRangeInserted(i, i2);
            OnAdapterDataChanged onAdapterDataChanged = this.onAdapterDataChangedListener.get();
            if (onAdapterDataChanged != null) {
                onAdapterDataChanged.onAdapterDataChanged();
            }
        }
    }

    @Override // com.lumiyaviewer.lumiya.utils.wlist.ChunkedListLoader.EventListener
    public void onListItemsRemoved(int i, int i2) {
        ChatMessageLoader chatMessageLoader = this.chatMessageLoader;
        if (chatMessageLoader != null) {
            Debug.Printf("ChatView: items removed: new size %d, position %d, count %d", Integer.valueOf(chatMessageLoader.size()), Integer.valueOf(i), Integer.valueOf(i2));
            notifyItemRangeRemoved(i, i2);
            OnAdapterDataChanged onAdapterDataChanged = this.onAdapterDataChangedListener.get();
            if (onAdapterDataChanged != null) {
                onAdapterDataChanged.onAdapterDataChanged();
            }
        }
    }

    @Override // com.lumiyaviewer.lumiya.utils.wlist.ChunkedListLoader.EventListener
    public void onListReloaded() {
        if (this.chatMessageLoader != null) {
            Debug.Printf("ChatView: list cleared", new Object[0]);
            notifyDataSetChanged();
            OnAdapterDataChanged onAdapterDataChanged = this.onAdapterDataChangedListener.get();
            if (onAdapterDataChanged != null) {
                onAdapterDataChanged.onAdapterDataReloaded();
            }
        }
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onViewRecycled(RecyclerView.ViewHolder viewHolder) {
        Intrinsics.checkNotNullParameter(viewHolder, "viewHolder");
        if (viewHolder instanceof ChatEventViewHolder) {
            this.timestampUpdater.removeViewHolder((ChatEventViewHolder) viewHolder);
        }
    }

    public final void restartAtBottom() {
        ChatMessageLoader chatMessageLoader = this.chatMessageLoader;
        if (chatMessageLoader != null) {
            chatMessageLoader.reload();
        }
    }

    public final void setOnUserPicClickedListener(OnUserPicClickedListener onUserPicClickedListener) {
        Intrinsics.checkNotNullParameter(onUserPicClickedListener, "onUserPicClickedListener");
        this.onUserPicClickedListener = new WeakReference<>(onUserPicClickedListener);
    }

    public final void setVisibleRange(int i, int i2) {
        ChatMessageLoader chatMessageLoader = this.chatMessageLoader;
        if (chatMessageLoader != null) {
            Debug.Printf("ChatView: visible range from %d to %d", Integer.valueOf(i), Integer.valueOf(i2));
            chatMessageLoader.setVisibleRange(i, i2);
        }
    }

    public final void startLoading(OnAdapterDataChanged onAdapterDataChanged) {
        Intrinsics.checkNotNullParameter(onAdapterDataChanged, "onAdapterDataChanged");
        this.onAdapterDataChangedListener = new WeakReference<>(onAdapterDataChanged);
        this.chatMessageLoader = this.userManager.getChatterList().getActiveChattersManager().getMessageLoader(this.chatterID, this);
        notifyDataSetChanged();
    }

    public final void stopLoading() {
        ChatMessageLoader loader = this.chatMessageLoader;
        if (loader != null) {
            this.userManager.getChatterList().getActiveChattersManager().releaseMessageLoader(this.chatterID, loader);
        }
        this.chatMessageLoader = null;
        this.onAdapterDataChangedListener.clear();
        notifyDataSetChanged();
    }
}
