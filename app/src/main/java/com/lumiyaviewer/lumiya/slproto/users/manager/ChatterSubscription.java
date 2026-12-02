package com.lumiyaviewer.lumiya.slproto.users.manager;

import com.lumiyaviewer.lumiya.react.Subscription;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.ui.common.ChatterFragment;
import com.lumiyaviewer.lumiya.voice.common.model.VoiceChatInfo;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ChatterSubscription.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000N\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\u000b\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\b\b\u0016\u0018\u00002\u00020\u0001B\u001f\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007¢\u0006\u0002\u0010\bJ\u0006\u0010\u001d\u001a\u00020\u001eJ\u0010\u0010\u001f\u001a\u00020\u001e2\b\u0010 \u001a\u0004\u0018\u00010\u0017J\u0010\u0010!\u001a\u00020\u001e2\b\u0010\"\u001a\u0004\u0018\u00010\u0019J\u000e\u0010#\u001a\u00020\u001e2\u0006\u0010$\u001a\u00020\u000bJ\b\u0010%\u001a\u00020\u001eH\u0016R\u000e\u0010\t\u001a\u00020\u0003X\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\n\u001a\u00020\u000bX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\f\u0010\r\"\u0004\b\u000e\u0010\u000fR\u001a\u0010\u0010\u001a\u00020\u0011X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0010\u0010\u0012\"\u0004\b\u0013\u0010\u0014R\u0014\u0010\u0015\u001a\b\u0012\u0004\u0012\u00020\u00170\u0016X\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0018\u001a\b\u0012\u0004\u0012\u00020\u00190\u0016X\u0082\u000e¢\u0006\u0002\n\u0000R\u001c\u0010\u001a\u001a\u0010\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\u0017\u0018\u00010\u001bX\u0082\u000e¢\u0006\u0002\n\u0000R\u001c\u0010\u001c\u001a\u0010\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\u0019\u0018\u00010\u001bX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006&"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/ChatterSubscription;", "", "sortedChatterList", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/SortedChatterList;", ChatterFragment.CHATTER_ID_KEY, "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "(Lcom/lumiyaviewer/lumiya/slproto/users/manager/SortedChatterList;Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;)V", "chatterList", "displayData", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/ChatterDisplayData;", "getDisplayData", "()Lcom/lumiyaviewer/lumiya/slproto/users/manager/ChatterDisplayData;", "setDisplayData", "(Lcom/lumiyaviewer/lumiya/slproto/users/manager/ChatterDisplayData;)V", "isValid", "", "()Z", "setValid", "(Z)V", "onUnreadCount", "Lcom/lumiyaviewer/lumiya/react/Subscription$OnData;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UnreadMessageInfo;", "onVoiceStatusChanged", "Lcom/lumiyaviewer/lumiya/voice/common/model/VoiceChatInfo;", "unreadCountSubscription", "Lcom/lumiyaviewer/lumiya/react/Subscription;", "voiceChatInfoSubscription", "dispose", "", "onUnreadCountChanged", "unreadMessageInfo", "onVoiceChatInfoChanged", "voiceChatInfo", "setChatterDisplayData", "chatterDisplayData", "unsubscribe", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class ChatterSubscription {
    private SortedChatterList chatterList;
    private ChatterDisplayData displayData;
    private boolean isValid;
    private Subscription.OnData<UnreadMessageInfo> onUnreadCount;
    private Subscription.OnData<VoiceChatInfo> onVoiceStatusChanged;
    private Subscription<ChatterID, UnreadMessageInfo> unreadCountSubscription;
    private Subscription<ChatterID, VoiceChatInfo> voiceChatInfoSubscription;

    public final ChatterDisplayData getDisplayData() {
        return this.displayData;
    }

    public final void setDisplayData(ChatterDisplayData chatterDisplayData) {
        Intrinsics.checkNotNullParameter(chatterDisplayData, "<set-?>");
        this.displayData = chatterDisplayData;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onVoiceStatusChanged$lambda$0(ChatterSubscription this$0, VoiceChatInfo voiceChatInfo) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.onVoiceChatInfoChanged(voiceChatInfo);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onUnreadCount$lambda$1(ChatterSubscription this$0, UnreadMessageInfo unreadMessageInfo) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.onUnreadCountChanged(unreadMessageInfo);
    }

    /* JADX INFO: renamed from: isValid, reason: from getter */
    public final boolean getIsValid() {
        return this.isValid;
    }

    public final void setValid(boolean z) {
        this.isValid = z;
    }

    public ChatterSubscription(SortedChatterList sortedChatterList, ChatterID chatterID, UserManager userManager) {
        Intrinsics.checkNotNullParameter(sortedChatterList, "sortedChatterList");
        Intrinsics.checkNotNullParameter(chatterID, "chatterID");
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        this.onVoiceStatusChanged = new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.ChatterSubscription$$ExternalSyntheticLambda0
            @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
            public final void onData(Object obj) {
                ChatterSubscription.onVoiceStatusChanged$lambda$0(ChatterSubscription.this, (VoiceChatInfo) obj);
            }
        };
        this.onUnreadCount = new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.ChatterSubscription$$ExternalSyntheticLambda1
            @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
            public final void onData(Object obj) {
                ChatterSubscription.onUnreadCount$lambda$1(ChatterSubscription.this, (UnreadMessageInfo) obj);
            }
        };
        this.isValid = true;
        this.chatterList = sortedChatterList;
        this.displayData = new ChatterDisplayData(chatterID, null, false, 0, null, Float.NaN, false);
        this.unreadCountSubscription = userManager.getChatterList().getActiveChattersManager().getUnreadCounts().subscribe(chatterID, this.onUnreadCount);
        this.voiceChatInfoSubscription = userManager.getVoiceChatInfo().subscribe(chatterID, this.onVoiceStatusChanged);
        sortedChatterList.addChatter(this.displayData);
    }

    public final void onUnreadCountChanged(UnreadMessageInfo unreadMessageInfo) {
        if (unreadMessageInfo != null) {
            setChatterDisplayData(this.displayData.withUnreadInfo(unreadMessageInfo));
        }
    }

    public final void onVoiceChatInfoChanged(VoiceChatInfo voiceChatInfo) {
        boolean z = (voiceChatInfo == null || voiceChatInfo.getState() == VoiceChatInfo.VoiceChatState.None) ? false : true;
        setChatterDisplayData(this.displayData.withVoiceActive(z));
    }

    public final void dispose() {
        unsubscribe();
        this.chatterList.removeChatter(this.displayData);
    }

    public final void setChatterDisplayData(ChatterDisplayData chatterDisplayData) {
        Intrinsics.checkNotNullParameter(chatterDisplayData, "chatterDisplayData");
        ChatterDisplayData oldDisplayData = this.displayData;
        this.displayData = chatterDisplayData;
        this.chatterList.replaceChatter(oldDisplayData, this.displayData);
    }

    public void unsubscribe() {
        Subscription<ChatterID, UnreadMessageInfo> subscription = this.unreadCountSubscription;
        if (subscription != null) {
            subscription.unsubscribe();
        }
        Subscription<ChatterID, VoiceChatInfo> subscription2 = this.voiceChatInfoSubscription;
        if (subscription2 != null) {
            subscription2.unsubscribe();
        }
    }
}
