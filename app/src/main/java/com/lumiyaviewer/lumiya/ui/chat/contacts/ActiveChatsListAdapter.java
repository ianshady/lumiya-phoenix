package com.lumiyaviewer.lumiya.ui.chat.contacts;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;
import com.google.common.collect.ImmutableList;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.react.Subscription;
import com.lumiyaviewer.lumiya.react.SubscriptionSingleDataPool;
import com.lumiyaviewer.lumiya.react.SubscriptionSingleKey;
import com.lumiyaviewer.lumiya.react.UIThreadExecutor;
import com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.manager.ChatterDisplayData;
import com.lumiyaviewer.lumiya.slproto.users.manager.ChatterListType;
import com.lumiyaviewer.lumiya.slproto.users.manager.CurrentLocationInfo;
import com.lumiyaviewer.lumiya.slproto.users.manager.UnreadMessageInfo;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.chat.ChatterDisplayInfo;
import com.lumiyaviewer.lumiya.ui.common.ChatterFragment;
import com.lumiyaviewer.lumiya.ui.common.DismissableAdapter;
import com.lumiyaviewer.lumiya.ui.common.SwipeDismissListViewTouchListener;
import com.lumiyaviewer.lumiya.voice.common.model.VoiceChatInfo;
import java.io.Closeable;
import java.io.IOException;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ActiveChatsListAdapter.kt */
/* JADX INFO: loaded from: classes14.dex */
@Metadata(d1 = {"\u0000¤\u0001\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\t\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0011\b\u0016\u0018\u0000 B2\u00020\u00012\u00020\u00022\u00020\u0003:\u0003BCDB\u0015\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007¢\u0006\u0002\u0010\bJ\b\u0010#\u001a\u00020$H\u0016J\u0010\u0010%\u001a\u00020$2\u0006\u0010&\u001a\u00020'H\u0016J\b\u0010(\u001a\u00020)H\u0016J\b\u0010*\u001a\u00020'H\u0016J\u0012\u0010+\u001a\u0004\u0018\u00010,2\u0006\u0010&\u001a\u00020'H\u0016J\u0010\u0010-\u001a\u00020.2\u0006\u0010&\u001a\u00020'H\u0016J\u0010\u0010/\u001a\u00020'2\u0006\u0010&\u001a\u00020'H\u0016J$\u00100\u001a\u0004\u0018\u0001012\u0006\u0010&\u001a\u00020'2\b\u00102\u001a\u0004\u0018\u0001012\u0006\u00103\u001a\u000204H\u0016J\b\u00105\u001a\u00020'H\u0016J\b\u00106\u001a\u00020$H\u0016J\b\u00107\u001a\u00020$H\u0016J\u0010\u00108\u001a\u00020$2\u0006\u0010&\u001a\u00020'H\u0016J\u0016\u00109\u001a\u00020)2\f\u0010:\u001a\b\u0012\u0004\u0012\u00020\u000f0\nH\u0002J\u0010\u0010;\u001a\u00020)2\u0006\u0010\u0010\u001a\u00020\u0011H\u0002J\u0010\u0010<\u001a\u00020)2\u0006\u0010&\u001a\u00020'H\u0016J\u0010\u0010=\u001a\u00020)2\u0006\u0010>\u001a\u00020\u001aH\u0002J\u0010\u0010?\u001a\u00020)2\u0006\u0010@\u001a\u00020\u001cH\u0002J\u0016\u0010A\u001a\u00020)2\f\u0010:\u001a\b\u0012\u0004\u0012\u00020\u000f0\nH\u0002R\u0016\u0010\t\u001a\n\u0012\u0006\b\u0001\u0012\u00020\u000b0\nX\u0082\u000e¢\u0006\u0002\n\u0000R \u0010\f\u001a\u0014\u0012\u0004\u0012\u00020\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u000f0\n0\rX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0010\u001a\u0004\u0018\u00010\u0011X\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\u0012\u001a\u000e\u0012\u0004\u0012\u00020\u0013\u0012\u0004\u0012\u00020\u00110\rX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0014\u001a\u00020\u0015X\u0082\u0004¢\u0006\u0002\n\u0000R\u0012\u0010\u0016\u001a\u00060\u0017R\u00020\u0000X\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u0018\u001a\u000e\u0012\u0004\u0012\u00020\u0019\u0012\u0004\u0012\u00020\u001a0\rX\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u001b\u001a\u000e\u0012\u0004\u0012\u00020\u0019\u0012\u0004\u0012\u00020\u001c0\rX\u0082\u0004¢\u0006\u0002\n\u0000R\u0016\u0010\u001d\u001a\n\u0012\u0006\b\u0001\u0012\u00020\u000b0\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001e\u001a\u00020\u001fX\u0082\u0004¢\u0006\u0002\n\u0000R \u0010 \u001a\u0014\u0012\u0004\u0012\u00020\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u000f0\n0\rX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010!\u001a\u00020\"X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006E"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/contacts/ActiveChatsListAdapter;", "Landroid/widget/BaseAdapter;", "Ljava/io/Closeable;", "Lcom/lumiyaviewer/lumiya/ui/common/DismissableAdapter;", "context", "Landroid/content/Context;", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "(Landroid/content/Context;Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;)V", "activeChatters", "Lcom/google/common/collect/ImmutableList;", "Lcom/lumiyaviewer/lumiya/ui/chat/ChatterDisplayInfo;", "activeChattersSubscription", "Lcom/lumiyaviewer/lumiya/react/Subscription;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/ChatterListType;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/ChatterDisplayData;", "currentLocationInfo", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/CurrentLocationInfo;", "currentLocationInfoSubscription", "Lcom/lumiyaviewer/lumiya/react/SubscriptionSingleKey;", "inflater", "Landroid/view/LayoutInflater;", "localChatItem", "Lcom/lumiyaviewer/lumiya/ui/chat/contacts/ActiveChatsListAdapter$LocalChatItem;", "localChatUnreadCountSubscription", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UnreadMessageInfo;", "localVoiceChatSubscription", "Lcom/lumiyaviewer/lumiya/voice/common/model/VoiceChatInfo;", "onlineFriends", "onlineFriendsHeader", "Lcom/lumiyaviewer/lumiya/ui/chat/contacts/ActiveChatsListAdapter$OnlineFriendsHeaderRow;", "onlineFriendsSubscription", "viewBuilder", "Lcom/lumiyaviewer/lumiya/ui/chat/contacts/ChatterItemViewBuilder;", "areAllItemsEnabled", "", "canDismiss", "i", "", "close", "", "getCount", "getItem", "", "getItemId", "", "getItemViewType", "getView", "Landroid/view/View;", "view", "viewGroup", "Landroid/view/ViewGroup;", "getViewTypeCount", "hasStableIds", "isEmpty", "isEnabled", "onActiveChatters", "immutableList", "onCurrentLocationInfo", "onDismiss", "onLocalChatUnreadCount", "unreadMessageInfo", "onLocalVoiceChat", "voiceChatInfo", "onOnlineFriends", "Companion", "LocalChatItem", "OnlineFriendsHeaderRow", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class ActiveChatsListAdapter extends BaseAdapter implements Closeable, DismissableAdapter {
    private static final int VIEW_TYPE_COUNT = 2;
    private static final int VIEW_TYPE_HEADER = 1;
    private static final int VIEW_TYPE_ROW = 0;
    private ImmutableList<? extends ChatterDisplayInfo> activeChatters;
    private final Subscription<ChatterListType, ImmutableList<ChatterDisplayData>> activeChattersSubscription;
    private final Context context;
    private CurrentLocationInfo currentLocationInfo;
    private final Subscription<SubscriptionSingleKey, CurrentLocationInfo> currentLocationInfoSubscription;
    private final LayoutInflater inflater;
    private final LocalChatItem localChatItem;
    private final Subscription<ChatterID, UnreadMessageInfo> localChatUnreadCountSubscription;
    private final Subscription<ChatterID, VoiceChatInfo> localVoiceChatSubscription;
    private ImmutableList<? extends ChatterDisplayInfo> onlineFriends;
    private final OnlineFriendsHeaderRow onlineFriendsHeader;
    private final Subscription<ChatterListType, ImmutableList<ChatterDisplayData>> onlineFriendsSubscription;
    private final UserManager userManager;
    private final ChatterItemViewBuilder viewBuilder;

    public ActiveChatsListAdapter(Context context, UserManager userManager) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        this.context = context;
        this.userManager = userManager;
        LayoutInflater layoutInflaterFrom = LayoutInflater.from(this.context);
        Intrinsics.checkNotNullExpressionValue(layoutInflaterFrom, "from(...)");
        this.inflater = layoutInflaterFrom;
        this.localChatItem = new LocalChatItem(this, ChatterID.INSTANCE.getLocalChatterID(this.userManager.getUserID()));
        this.viewBuilder = new ChatterItemViewBuilder();
        ImmutableList<? extends ChatterDisplayInfo> immutableListOf = ImmutableList.of();
        Intrinsics.checkNotNullExpressionValue(immutableListOf, "of(...)");
        this.activeChatters = immutableListOf;
        ImmutableList<? extends ChatterDisplayInfo> immutableListOf2 = ImmutableList.of();
        Intrinsics.checkNotNullExpressionValue(immutableListOf2, "of(...)");
        this.onlineFriends = immutableListOf2;
        this.onlineFriendsHeader = new OnlineFriendsHeaderRow();
        this.activeChattersSubscription = this.userManager.getChatterList().getChatterList().subscribe(ChatterListType.Active, UIThreadExecutor.INSTANCE.getInstance(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.ui.chat.contacts.ActiveChatsListAdapter$$ExternalSyntheticLambda0
            @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
            public final void onData(Object obj) {
                ActiveChatsListAdapter._init_$lambda$0(ActiveChatsListAdapter.this, (ImmutableList) obj);
            }
        });
        this.onlineFriendsSubscription = this.userManager.getChatterList().getChatterList().subscribe(ChatterListType.FriendsOnline, UIThreadExecutor.INSTANCE.getInstance(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.ui.chat.contacts.ActiveChatsListAdapter$$ExternalSyntheticLambda1
            @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
            public final void onData(Object obj) {
                ActiveChatsListAdapter._init_$lambda$1(ActiveChatsListAdapter.this, (ImmutableList) obj);
            }
        });
        Debug.Printf("currentLocationInfo subscribing", new Object[0]);
        this.currentLocationInfoSubscription = this.userManager.getCurrentLocationInfo().subscribe(SubscriptionSingleDataPool.INSTANCE.getSingleDataKey(), UIThreadExecutor.INSTANCE.getInstance(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.ui.chat.contacts.ActiveChatsListAdapter$$ExternalSyntheticLambda2
            @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
            public final void onData(Object obj) {
                ActiveChatsListAdapter._init_$lambda$2(ActiveChatsListAdapter.this, (CurrentLocationInfo) obj);
            }
        });
        this.localChatUnreadCountSubscription = this.userManager.getChatterList().getActiveChattersManager().getUnreadCounts().subscribe(this.localChatItem.getChatterID(this.userManager), UIThreadExecutor.INSTANCE.getInstance(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.ui.chat.contacts.ActiveChatsListAdapter$$ExternalSyntheticLambda3
            @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
            public final void onData(Object obj) {
                ActiveChatsListAdapter._init_$lambda$3(ActiveChatsListAdapter.this, (UnreadMessageInfo) obj);
            }
        });
        this.localVoiceChatSubscription = this.userManager.getVoiceChatInfo().subscribe(this.localChatItem.getChatterID(this.userManager), UIThreadExecutor.INSTANCE.getInstance(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.ui.chat.contacts.ActiveChatsListAdapter$$ExternalSyntheticLambda4
            @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
            public final void onData(Object obj) {
                ActiveChatsListAdapter._init_$lambda$4(ActiveChatsListAdapter.this, (VoiceChatInfo) obj);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void _init_$lambda$0(ActiveChatsListAdapter this$0, ImmutableList data) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(data, "data");
        this$0.onActiveChatters(data);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void _init_$lambda$1(ActiveChatsListAdapter this$0, ImmutableList data) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(data, "data");
        this$0.onOnlineFriends(data);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void _init_$lambda$2(ActiveChatsListAdapter this$0, CurrentLocationInfo data) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(data, "data");
        this$0.onCurrentLocationInfo(data);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void _init_$lambda$3(ActiveChatsListAdapter this$0, UnreadMessageInfo data) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(data, "data");
        this$0.onLocalChatUnreadCount(data);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void _init_$lambda$4(ActiveChatsListAdapter this$0, VoiceChatInfo data) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(data, "data");
        this$0.onLocalVoiceChat(data);
    }

    /* JADX INFO: compiled from: ActiveChatsListAdapter.kt */
    @Metadata(d1 = {"\u0000@\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0003\b\u0082\u0004\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J \u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\f2\u0006\u0010\r\u001a\u00020\u000e2\u0006\u0010\u000f\u001a\u00020\u0010H\u0016J\u0010\u0010\u0011\u001a\u00020\u00032\u0006\u0010\u000f\u001a\u00020\u0010H\u0016J\n\u0010\u0012\u001a\u0004\u0018\u00010\u0013H\u0016J\u0010\u0010\u0014\u001a\u00020\n2\b\u0010\u0005\u001a\u0004\u0018\u00010\u0006J\u0010\u0010\u0015\u001a\u00020\n2\b\u0010\u0007\u001a\u0004\u0018\u00010\bR\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0005\u001a\u0004\u0018\u00010\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0007\u001a\u0004\u0018\u00010\bX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u0016"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/contacts/ActiveChatsListAdapter$LocalChatItem;", "Lcom/lumiyaviewer/lumiya/ui/chat/ChatterDisplayInfo;", ChatterFragment.CHATTER_ID_KEY, "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "(Lcom/lumiyaviewer/lumiya/ui/chat/contacts/ActiveChatsListAdapter;Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;)V", "unreadMessageInfo", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UnreadMessageInfo;", "voiceChatInfo", "Lcom/lumiyaviewer/lumiya/voice/common/model/VoiceChatInfo;", "buildView", "", "context", "Landroid/content/Context;", "chatterItemViewBuilder", "Lcom/lumiyaviewer/lumiya/ui/chat/contacts/ChatterItemViewBuilder;", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "getChatterID", "getDisplayName", "", "setUnreadInfo", "setVoiceChatInfo", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private final class LocalChatItem implements ChatterDisplayInfo {
        private final ChatterID chatterID;
        final /* synthetic */ ActiveChatsListAdapter this$0;
        private UnreadMessageInfo unreadMessageInfo;
        private VoiceChatInfo voiceChatInfo;

        public LocalChatItem(ActiveChatsListAdapter this$0, ChatterID chatterID) {
            Intrinsics.checkNotNullParameter(chatterID, "chatterID");
            this.this$0 = this$0;
            this.chatterID = chatterID;
        }

        @Override // com.lumiyaviewer.lumiya.ui.chat.ChatterDisplayInfo
        public void buildView(Context context, ChatterItemViewBuilder chatterItemViewBuilder, UserManager userManager) {
            int unreadCount;
            SLChatEvent lastMessage;
            Intrinsics.checkNotNullParameter(context, "context");
            Intrinsics.checkNotNullParameter(chatterItemViewBuilder, "chatterItemViewBuilder");
            Intrinsics.checkNotNullParameter(userManager, "userManager");
            boolean z = false;
            StringBuilder sb = new StringBuilder(context.getString(R.string.local_chat_item_title));
            if (this.this$0.currentLocationInfo != null) {
                sb.append(": ");
                CurrentLocationInfo currentLocationInfo = this.this$0.currentLocationInfo;
                Intrinsics.checkNotNull(currentLocationInfo);
                int inChatRangeUsers = currentLocationInfo.getInChatRangeUsers();
                if (inChatRangeUsers != 0) {
                    sb.append(context.getString(R.string.someone_in_chat_range, Integer.valueOf(inChatRangeUsers)));
                } else {
                    sb.append(context.getString(R.string.no_one_in_chat_range));
                }
            }
            if (this.unreadMessageInfo != null) {
                UnreadMessageInfo unreadMessageInfo = this.unreadMessageInfo;
                Intrinsics.checkNotNull(unreadMessageInfo);
                unreadCount = unreadMessageInfo.getUnreadCount();
            } else {
                unreadCount = 0;
            }
            chatterItemViewBuilder.setUnreadCount(unreadCount);
            chatterItemViewBuilder.setLabel(sb.toString());
            chatterItemViewBuilder.setThumbnailDefaultIcon(R.attr.IconLocalChat);
            chatterItemViewBuilder.setThumbnailChatterID(this.chatterID, null);
            if (this.unreadMessageInfo != null) {
                UnreadMessageInfo unreadMessageInfo2 = this.unreadMessageInfo;
                Intrinsics.checkNotNull(unreadMessageInfo2);
                lastMessage = unreadMessageInfo2.getLastMessage();
            } else {
                lastMessage = null;
            }
            chatterItemViewBuilder.setLastMessage(lastMessage != null ? lastMessage.getPlainTextMessage(context, userManager, false).toString() : null);
            if (this.voiceChatInfo != null) {
                VoiceChatInfo voiceChatInfo = this.voiceChatInfo;
                Intrinsics.checkNotNull(voiceChatInfo);
                if (voiceChatInfo.getState() != VoiceChatInfo.VoiceChatState.None) {
                    z = true;
                }
            }
            chatterItemViewBuilder.setVoiceActive(z);
        }

        @Override // com.lumiyaviewer.lumiya.ui.chat.ChatterDisplayInfo
        public ChatterID getChatterID(UserManager userManager) {
            Intrinsics.checkNotNullParameter(userManager, "userManager");
            return this.chatterID;
        }

        @Override // com.lumiyaviewer.lumiya.ui.chat.ChatterDisplayInfo
        public String getDisplayName() {
            return this.this$0.context.getString(R.string.local_chat_item_title);
        }

        public final void setUnreadInfo(UnreadMessageInfo unreadMessageInfo) {
            this.unreadMessageInfo = unreadMessageInfo;
        }

        public final void setVoiceChatInfo(VoiceChatInfo voiceChatInfo) {
            this.voiceChatInfo = voiceChatInfo;
        }
    }

    /* JADX INFO: compiled from: ActiveChatsListAdapter.kt */
    @Metadata(d1 = {"\u0000,\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\b\u0002\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002J \u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\b2\b\u0010\t\u001a\u0004\u0018\u00010\u00062\u0006\u0010\n\u001a\u00020\u000bJ\u000e\u0010\f\u001a\u00020\r2\u0006\u0010\u0003\u001a\u00020\u0004R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u000e"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/contacts/ActiveChatsListAdapter$OnlineFriendsHeaderRow;", "", "()V", "isAnyoneOnline", "", "getView", "Landroid/view/View;", "layoutInflater", "Landroid/view/LayoutInflater;", "view", "viewGroup", "Landroid/view/ViewGroup;", "setAnyoneOnline", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final class OnlineFriendsHeaderRow {
        private boolean isAnyoneOnline;

        public final View getView(LayoutInflater layoutInflater, View view, ViewGroup viewGroup) {
            Intrinsics.checkNotNullParameter(layoutInflater, "layoutInflater");
            Intrinsics.checkNotNullParameter(viewGroup, "viewGroup");
            View view2 = null;
            int i = this.isAnyoneOnline ? R.id.list_header_title : R.id.list_header_small_title;
            int i2 = this.isAnyoneOnline ? R.layout.list_header : R.layout.list_header_small;
            if (view != null && view.getId() == i) {
                view2 = view;
            }
            if (view2 == null) {
                view2 = layoutInflater.inflate(i2, viewGroup, false);
            }
            Intrinsics.checkNotNull(view2);
            View viewFindViewById = view2.findViewById(i);
            Intrinsics.checkNotNull(viewFindViewById, "null cannot be cast to non-null type android.widget.TextView");
            ((TextView) viewFindViewById).setText(this.isAnyoneOnline ? R.string.friends_online_caption : R.string.no_friends_online_caption);
            return view2;
        }

        public final void setAnyoneOnline(boolean isAnyoneOnline) {
            this.isAnyoneOnline = isAnyoneOnline;
        }
    }

    @Override // android.widget.BaseAdapter, android.widget.ListAdapter
    public boolean areAllItemsEnabled() {
        return false;
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.DismissableAdapter
    public boolean canDismiss(int i) {
        return i > 0 && i <= this.activeChatters.size();
    }

    @Override // java.io.Closeable, java.lang.AutoCloseable
    public void close() throws IOException {
        this.activeChattersSubscription.unsubscribe();
        this.onlineFriendsSubscription.unsubscribe();
        this.currentLocationInfoSubscription.unsubscribe();
        this.localChatUnreadCountSubscription.unsubscribe();
        this.localVoiceChatSubscription.unsubscribe();
    }

    @Override // android.widget.Adapter
    public int getCount() {
        return this.activeChatters.size() + 1 + 1 + this.onlineFriends.size();
    }

    @Override // android.widget.Adapter
    public Object getItem(int i) {
        int size = this.activeChatters.size();
        if (i == 0) {
            return this.localChatItem;
        }
        if (i >= 1 && i <= size) {
            return this.activeChatters.get(i - 1);
        }
        if (i == size + 1) {
            return this.onlineFriendsHeader;
        }
        if (i > size + 1) {
            return this.onlineFriends.get((i - size) - 2);
        }
        return null;
    }

    @Override // android.widget.Adapter
    public long getItemId(int i) {
        return 0L;
    }

    @Override // android.widget.BaseAdapter, android.widget.Adapter
    public int getItemViewType(int i) {
        return i == this.activeChatters.size() + 1 ? 1 : 0;
    }

    @Override // android.widget.Adapter
    public View getView(int i, View view, ViewGroup viewGroup) {
        Intrinsics.checkNotNullParameter(viewGroup, "viewGroup");
        Object item = getItem(i);
        if (item == this.onlineFriendsHeader) {
            return this.onlineFriendsHeader.getView(this.inflater, view, viewGroup);
        }
        if (!(item instanceof ChatterDisplayInfo)) {
            return null;
        }
        this.viewBuilder.reset();
        ((ChatterDisplayInfo) item).buildView(this.context, this.viewBuilder, this.userManager);
        View view2 = this.viewBuilder.getView(this.inflater, view, viewGroup, true);
        if (view2 != null) {
            SwipeDismissListViewTouchListener.INSTANCE.restoreViewState(view2);
        }
        return view2;
    }

    @Override // android.widget.BaseAdapter, android.widget.Adapter
    public int getViewTypeCount() {
        return 2;
    }

    @Override // android.widget.BaseAdapter, android.widget.Adapter
    public boolean hasStableIds() {
        return false;
    }

    @Override // android.widget.BaseAdapter, android.widget.Adapter
    public boolean isEmpty() {
        return false;
    }

    @Override // android.widget.BaseAdapter, android.widget.ListAdapter
    public boolean isEnabled(int i) {
        return i != this.activeChatters.size() + 1;
    }

    private final void onActiveChatters(ImmutableList<ChatterDisplayData> immutableList) {
        this.activeChatters = immutableList;
        notifyDataSetChanged();
    }

    private final void onOnlineFriends(ImmutableList<ChatterDisplayData> immutableList) {
        this.onlineFriends = immutableList;
        this.onlineFriendsHeader.setAnyoneOnline(!immutableList.isEmpty());
        notifyDataSetChanged();
    }

    private final void onCurrentLocationInfo(CurrentLocationInfo currentLocationInfo) {
        this.currentLocationInfo = currentLocationInfo;
        Debug.Printf("currentLocationInfo updated: %s", currentLocationInfo.toString());
        notifyDataSetChanged();
    }

    private final void onLocalChatUnreadCount(UnreadMessageInfo unreadMessageInfo) {
        this.localChatItem.setUnreadInfo(unreadMessageInfo);
        notifyDataSetChanged();
    }

    private final void onLocalVoiceChat(VoiceChatInfo voiceChatInfo) {
        this.localChatItem.setVoiceChatInfo(voiceChatInfo);
        notifyDataSetChanged();
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.DismissableAdapter
    public void onDismiss(int i) {
        Object item = getItem(i);
        if (!(item instanceof ChatterDisplayInfo)) {
            return;
        }
        ChatterID chatterID = ((ChatterDisplayInfo) item).getChatterID(this.userManager);
        this.userManager.getChatterList().getActiveChattersManager().markChatterInactive(chatterID, false);
    }
}
