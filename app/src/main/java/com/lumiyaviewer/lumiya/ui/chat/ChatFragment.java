package com.lumiyaviewer.lumiya.ui.chat;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.core.app.ActivityCompat;
import com.lumiyaviewer.lumiya.GlobalOptions;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.FragmentActivity;
import androidx.recyclerview.widget.RecyclerView;
import com.google.common.base.Objects;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.react.Subscription;
import com.lumiyaviewer.lumiya.react.SubscriptionData;
import com.lumiyaviewer.lumiya.react.SubscriptionSingleKey;
import com.lumiyaviewer.lumiya.react.UIThreadExecutor;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.ChatterNameRetriever;
import com.lumiyaviewer.lumiya.slproto.users.ConferenceSessions;
import com.lumiyaviewer.lumiya.slproto.users.chatsrc.ChatMessageSource;
import com.lumiyaviewer.lumiya.slproto.users.chatsrc.ChatMessageSourceObject;
import com.lumiyaviewer.lumiya.slproto.users.manager.CurrentLocationInfo;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.common.ChatterFragment;
import com.lumiyaviewer.lumiya.ui.common.DetailsActivity;
import com.lumiyaviewer.lumiya.ui.common.UserFunctionsFragment;
import com.lumiyaviewer.lumiya.ui.objects.ObjectDetailsFragment;
import com.lumiyaviewer.lumiya.ui.render.CardboardActivity;
import com.lumiyaviewer.lumiya.ui.voice.VoiceStatusView;
import com.lumiyaviewer.lumiya.voice.common.model.VoiceChatInfo;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ChatFragment.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u0000ä\u0001\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\t\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\b\b\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0007\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0010\u0011\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u0015\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\b\u0011*\u0002\u001b'\u0018\u0000 u2\u00020\u00012\u00020\u00022\u00020\u00032\u00020\u00042\u00020\u0005:\u0001uB\u0005¢\u0006\u0002\u0010\u0006J\b\u00103\u001a\u000204H\u0002J\b\u00105\u001a\u000204H\u0002J\b\u00106\u001a\u000204H\u0016J\b\u00107\u001a\u000204H\u0016J\b\u00108\u001a\u000204H\u0016J\u0010\u00109\u001a\u0002042\b\u0010\t\u001a\u0004\u0018\u00010\fJ\u0010\u0010:\u001a\u0002042\u0006\u0010;\u001a\u00020<H\u0016J\u0010\u0010=\u001a\u0002042\u0006\u0010>\u001a\u00020?H\u0016J\u0012\u0010@\u001a\u0002042\b\u0010A\u001a\u0004\u0018\u00010BH\u0016J\u0018\u0010C\u001a\u0002042\u0006\u0010D\u001a\u00020E2\u0006\u0010F\u001a\u00020GH\u0016J$\u0010H\u001a\u00020?2\u0006\u0010I\u001a\u00020J2\b\u0010K\u001a\u0004\u0018\u00010L2\b\u0010A\u001a\u0004\u0018\u00010BH\u0016J\u0012\u0010M\u001a\u0002042\b\u0010N\u001a\u0004\u0018\u00010OH\u0016J \u0010P\u001a\u00020\u00112\u0006\u0010>\u001a\u00020?2\u0006\u0010Q\u001a\u00020R2\u0006\u0010S\u001a\u00020TH\u0016J\u0010\u0010U\u001a\u00020\u00112\u0006\u0010V\u001a\u00020\u000eH\u0016J\b\u0010W\u001a\u000204H\u0016J\u0010\u0010X\u001a\u0002042\u0006\u0010D\u001a\u00020EH\u0016J+\u0010Y\u001a\u0002042\u0006\u0010Q\u001a\u00020R2\f\u0010Z\u001a\b\u0012\u0004\u0012\u00020\\0[2\u0006\u0010]\u001a\u00020^H\u0016¢\u0006\u0002\u0010_J\b\u0010`\u001a\u000204H\u0016J\u0012\u0010a\u001a\u0002042\b\u0010b\u001a\u0004\u0018\u00010\u0019H\u0014J\u0010\u0010c\u001a\u0002042\u0006\u0010d\u001a\u00020eH\u0016J\u0010\u0010f\u001a\u0002042\b\u0010b\u001a\u0004\u0018\u00010\u0019J\u0010\u0010g\u001a\u0002042\b\u00100\u001a\u0004\u0018\u000101J\u0017\u0010h\u001a\u0002042\b\u0010i\u001a\u0004\u0018\u00010\u0011H\u0016¢\u0006\u0002\u0010jJ\u0010\u0010k\u001a\u0002042\u0006\u0010l\u001a\u00020\u0011H\u0002J\b\u0010m\u001a\u000204H\u0002J\u001a\u0010n\u001a\u00020\u00112\b\u0010b\u001a\u0004\u0018\u00010\u00192\u0006\u0010l\u001a\u00020\u0011H\u0002J\u000e\u0010o\u001a\u0002042\u0006\u0010p\u001a\u00020\u0011J\b\u0010q\u001a\u000204H\u0002J\u0006\u0010r\u001a\u000204J\u0006\u0010s\u001a\u000204J\b\u0010t\u001a\u000204H\u0002R\u0010\u0010\u0007\u001a\u0004\u0018\u00010\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\t\u001a\u000e\u0012\u0004\u0012\u00020\u000b\u0012\u0004\u0012\u00020\f0\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\r\u001a\u0004\u0018\u00010\u000eX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u000f\u001a\u0004\u0018\u00010\u000eX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\u0011X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0012\u001a\u00020\u0013X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0014\u001a\u0004\u0018\u00010\u0015X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0016\u001a\u00020\u0017X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0018\u001a\u0004\u0018\u00010\u0019X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u001a\u001a\u00020\u001bX\u0082\u0004¢\u0006\u0004\n\u0002\u0010\u001cR\u000e\u0010\u001d\u001a\u00020\u0011X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001e\u001a\u00020\u0011X\u0082\u000e¢\u0006\u0002\n\u0000R\u001b\u0010\u001f\u001a\u00020 8BX\u0082\u0084\u0002¢\u0006\f\n\u0004\b#\u0010$\u001a\u0004\b!\u0010\"R\u000e\u0010%\u001a\u00020\u0011X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010&\u001a\u00020'X\u0082\u0004¢\u0006\u0004\n\u0002\u0010(R\u0010\u0010)\u001a\u0004\u0018\u00010\u0019X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010*\u001a\u00020\u0011X\u0082\u000e¢\u0006\u0002\n\u0000R\u001b\u0010+\u001a\u00020 8BX\u0082\u0084\u0002¢\u0006\f\n\u0004\b-\u0010$\u001a\u0004\b,\u0010\"R\u001a\u0010.\u001a\u000e\u0012\u0004\u0012\u00020/\u0012\u0004\u0012\u00020\u00190\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u00100\u001a\u000e\u0012\u0004\u0012\u00020\u0019\u0012\u0004\u0012\u0002010\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u00102\u001a\u00020\u0011X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006v"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/ChatFragment;", "Lcom/lumiyaviewer/lumiya/ui/common/UserFunctionsFragment;", "Landroid/view/View$OnClickListener;", "Landroid/view/View$OnKeyListener;", "Lcom/lumiyaviewer/lumiya/ui/chat/ChatRecyclerAdapter$OnAdapterDataChanged;", "Lcom/lumiyaviewer/lumiya/ui/chat/ChatRecyclerAdapter$OnUserPicClickedListener;", "()V", "adapter", "Lcom/lumiyaviewer/lumiya/ui/chat/ChatRecyclerAdapter;", "agentCircuit", "Lcom/lumiyaviewer/lumiya/react/SubscriptionData;", "Ljava/util/UUID;", "Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;", "clearChatHistoryMenuItem", "Landroid/view/MenuItem;", "exportChatHistoryMenuItem", "hasMoreItems", "", "lastTypingEventSent", "", "layoutManager", "Lcom/lumiyaviewer/lumiya/ui/chat/ChatLayoutManager;", "mHandler", "Landroid/os/Handler;", "markDisplayedChatterID", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "scrollListener", "com/lumiyaviewer/lumiya/ui/chat/ChatFragment$scrollListener$1", "Lcom/lumiyaviewer/lumiya/ui/chat/ChatFragment$scrollListener$1;", "scrollToBottomForceDown", "scrollToBottomNeeded", "scrollToBottomRunnable", "Ljava/lang/Runnable;", "getScrollToBottomRunnable", "()Ljava/lang/Runnable;", "scrollToBottomRunnable$delegate", "Lkotlin/Lazy;", "scrollToBottomRunnablePosted", "textWatcher", "com/lumiyaviewer/lumiya/ui/chat/ChatFragment$textWatcher$1", "Lcom/lumiyaviewer/lumiya/ui/chat/ChatFragment$textWatcher$1;", "typingNotifiedChatter", "updateRunnablePosted", "updateVisibleRangeRunnable", "getUpdateVisibleRangeRunnable", "updateVisibleRangeRunnable$delegate", "voiceActiveChatter", "Lcom/lumiyaviewer/lumiya/react/SubscriptionSingleKey;", "voiceChatInfo", "Lcom/lumiyaviewer/lumiya/voice/common/model/VoiceChatInfo;", CardboardActivity.VR_MODE_TAG, "clearChatHistory", "", "exportChatHistory", "onAdapterDataAddedAtEnd", "onAdapterDataChanged", "onAdapterDataReloaded", "onAgentCircuit", "onChatterNameUpdated", "chatterNameRetriever", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterNameRetriever;", "onClick", "view", "Landroid/view/View;", "onCreate", "bundle", "Landroid/os/Bundle;", "onCreateOptionsMenu", "menu", "Landroid/view/Menu;", "menuInflater", "Landroid/view/MenuInflater;", "onCreateView", "layoutInflater", "Landroid/view/LayoutInflater;", "viewGroup", "Landroid/view/ViewGroup;", "onCurrentLocationChanged", "currentLocationInfo", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/CurrentLocationInfo;", "onKey", "i", "", "keyEvent", "Landroid/view/KeyEvent;", "onOptionsItemSelected", "menuItem", "onPause", "onPrepareOptionsMenu", "onRequestPermissionsResult", "strArr", "", "", "ints", "", "(I[Ljava/lang/String;[I)V", "onResume", "onShowUser", ChatterFragment.CHATTER_ID_KEY, "onUserPicClicked", "chatMessageSource", "Lcom/lumiyaviewer/lumiya/slproto/users/chatsrc/ChatMessageSource;", "onVoiceActiveChatter", "onVoiceChatInfo", "onVoiceLoginStatusChanged", "bool", "(Ljava/lang/Boolean;)V", "scrollToBottom", "z", "sendMessage", "sendTypingNotify", "setTypingNotify", "typingNotify", "updateChatHistoryExists", "updateHasMoreItems", "updateVisibleRange", "updateVrModeControls", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class ChatFragment extends UserFunctionsFragment implements View.OnClickListener, View.OnKeyListener, ChatRecyclerAdapter.OnAdapterDataChanged, ChatRecyclerAdapter.OnUserPicClickedListener {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final int PERMISSION_REQUEST_CODE = 500;
    private static final long typingTimeout = 5000;
    public ChatRecyclerAdapter adapter;
    private MenuItem clearChatHistoryMenuItem;
    private MenuItem exportChatHistoryMenuItem;
    private boolean hasMoreItems;
    private long lastTypingEventSent;
    public ChatLayoutManager layoutManager;
    private ChatterID markDisplayedChatterID;
    public boolean scrollToBottomForceDown;
    public boolean scrollToBottomNeeded;
    public boolean scrollToBottomRunnablePosted;
    private ChatterID typingNotifiedChatter;
    public boolean updateRunnablePosted;
    private boolean vrMode;
    private final SubscriptionData<UUID, SLAgentCircuit> agentCircuit = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.ui.chat.ChatFragment$$ExternalSyntheticLambda0
        @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
        public final void onData(Object obj) {
            ChatFragment.agentCircuit$lambda$0(ChatFragment.this, (SLAgentCircuit) obj);
        }
    }, null, 4, null);
    private final SubscriptionData<SubscriptionSingleKey, ChatterID> voiceActiveChatter = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.ui.chat.ChatFragment$$ExternalSyntheticLambda1
        @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
        public final void onData(Object obj) {
            ChatFragment.voiceActiveChatter$lambda$1(ChatFragment.this, (ChatterID) obj);
        }
    }, null, 4, null);
    private final SubscriptionData<ChatterID, VoiceChatInfo> voiceChatInfo = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.ui.chat.ChatFragment$$ExternalSyntheticLambda2
        @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
        public final void onData(Object obj) {
            ChatFragment.voiceChatInfo$lambda$2(ChatFragment.this, (VoiceChatInfo) obj);
        }
    }, null, 4, null);
    private final RecyclerView.OnScrollListener scrollListener = new RecyclerView.OnScrollListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.ChatFragment$scrollListener$1
        @Override // androidx.recyclerview.widget.RecyclerView.OnScrollListener
        public void onScrollStateChanged(RecyclerView recyclerView, int i) {
            Intrinsics.checkNotNullParameter(recyclerView, "recyclerView");
            switch (i) {
                case 0:
                case 1:
                    ChatFragment.this.scrollToBottomNeeded = false;
                    break;
            }
        }

        @Override // androidx.recyclerview.widget.RecyclerView.OnScrollListener
        public void onScrolled(RecyclerView recyclerView, int i, int i2) {
            Intrinsics.checkNotNullParameter(recyclerView, "recyclerView");
            ChatFragment.this.updateVisibleRange();
        }
    };
    public final Handler mHandler = new Handler(Looper.getMainLooper());

    /* JADX INFO: renamed from: updateVisibleRangeRunnable$delegate, reason: from kotlin metadata */
    private final Lazy updateVisibleRangeRunnable = LazyKt.lazy(new ChatFragment$updateVisibleRangeRunnable$2(this));

    /* JADX INFO: renamed from: scrollToBottomRunnable$delegate, reason: from kotlin metadata */
    private final Lazy scrollToBottomRunnable = LazyKt.lazy(new ChatFragment$scrollToBottomRunnable$2(this));
    /* BUILD 9.96: per-chatter drafts (see ChatPanelView).
     * The single input kept its text across target
     * changes, so an IM draft could be sent to local
     * chat after pause/reopen/tab switch. */
    private final java.util.HashMap<
            com.lumiyaviewer.lumiya.slproto.users.ChatterID,
            String> drafts996 = new java.util.HashMap<>();
    private com.lumiyaviewer.lumiya.slproto.users.ChatterID
            draftOwner996;
    private boolean restoringDraft996;

    private EditText input996() {
        View view = getView();
        return view == null ? null
                : (EditText) view.findViewById(
                        R.id.sendMessageText);
    }

    private void saveDraft996() {
        EditText input = input996();
        if (input == null || this.draftOwner996 == null) {
            return;
        }
        String text = input.getText().toString();
        if (text.length() == 0) {
            this.drafts996.remove(this.draftOwner996);
        } else {
            this.drafts996.put(this.draftOwner996, text);
        }
    }

    private void restoreDraft996(
            com.lumiyaviewer.lumiya.slproto.users.ChatterID
                    owner) {
        this.draftOwner996 = owner;
        EditText input = input996();
        if (input == null) {
            return;
        }
        String draft = owner == null ? null
                : this.drafts996.get(owner);
        this.restoringDraft996 = true;
        try {
            input.setText(draft == null ? "" : draft);
            input.setSelection(input.getText().length());
        } finally {
            this.restoringDraft996 = false;
        }
    }

    private final TextWatcher textWatcher = new TextWatcher() { // from class: com.lumiyaviewer.lumiya.ui.chat.ChatFragment$textWatcher$1
        @Override // android.text.TextWatcher
        public void afterTextChanged(Editable editable) {
        }

        @Override // android.text.TextWatcher
        public void beforeTextChanged(CharSequence charSequence, int i, int i2, int i3) {
        }

        @Override // android.text.TextWatcher
        public void onTextChanged(CharSequence charSequence, int i, int i2, int i3) {
            if (ChatFragment.this.restoringDraft996) {
                return;
            }
            if ((charSequence != null ? charSequence.length() : 0) == 0) {
                ChatFragment.this.setTypingNotify(false);
            } else {
                ChatFragment.this.setTypingNotify(true);
            }
        }
    };

    @JvmStatic
    public static Bundle makeSelection(ChatterID chatterID) {
        return INSTANCE.makeSelection(chatterID);
    }

    /* JADX INFO: compiled from: ChatFragment.kt */
    @Metadata(d1 = {"\u0000$\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\t\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0012\u0010\u0007\u001a\u00020\b2\b\u0010\t\u001a\u0004\u0018\u00010\nH\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082T¢\u0006\u0002\n\u0000¨\u0006\u000b"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/ChatFragment$Companion;", "", "()V", "PERMISSION_REQUEST_CODE", "", "typingTimeout", "", "makeSelection", "Landroid/os/Bundle;", ChatterFragment.CHATTER_ID_KEY, "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final Bundle makeSelection(ChatterID chatterID) {
            Bundle makeSelection = ChatterFragment.INSTANCE.makeSelection(chatterID);
            makeSelection.putParcelable(ChatterFragment.CHATTER_ID_KEY, chatterID);
            return makeSelection;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void agentCircuit$lambda$0(ChatFragment this$0, SLAgentCircuit obj) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(obj, "obj");
        this$0.onAgentCircuit(obj);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void voiceActiveChatter$lambda$1(ChatFragment this$0, ChatterID obj) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(obj, "obj");
        this$0.onVoiceActiveChatter(obj);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void voiceChatInfo$lambda$2(ChatFragment this$0, VoiceChatInfo obj) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(obj, "obj");
        this$0.onVoiceChatInfo(obj);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final Runnable getUpdateVisibleRangeRunnable() {
        return (Runnable) this.updateVisibleRangeRunnable.getValue();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final Runnable getScrollToBottomRunnable() {
        return (Runnable) this.scrollToBottomRunnable.getValue();
    }

    private final void clearChatHistory() {
        new AlertDialog.Builder(requireContext()).setMessage(R.string.clear_chat_history_confirm).setCancelable(true).setPositiveButton("Yes", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.ChatFragment$$ExternalSyntheticLambda3
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                ChatFragment.clearChatHistory$lambda$3(ChatFragment.this, dialogInterface, i);
            }
        }).setNegativeButton("No", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.ChatFragment$$ExternalSyntheticLambda4
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                dialogInterface.cancel();
            }
        }).create().show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void clearChatHistory$lambda$3(ChatFragment this$0, DialogInterface dialogInterface, int i) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        ChatterID chatterID = this$0.getChatterID();
        if (chatterID != null) {
            UserManager userManager = chatterID.getUserManager();
            if (userManager != null) {
                userManager.getChatterList().getActiveChattersManager().clearChatHistory(chatterID);
            }
            dialogInterface.dismiss();
        }
    }

    private final void exportChatHistory() {
        ChatterID chatterID = getChatterID();
        if (chatterID != null) {
            if (ContextCompat.checkSelfPermission(requireContext(), "android.permission.WRITE_EXTERNAL_STORAGE") != 0) {
                ActivityCompat.requestPermissions(requireActivity(), new String[]{"android.permission.WRITE_EXTERNAL_STORAGE"}, 500);
                return;
            }
            FragmentActivity fragmentActivityRequireActivity = requireActivity();
            Intrinsics.checkNotNullExpressionValue(fragmentActivityRequireActivity, "requireActivity(...)");
            new ExportChatHistoryTask(fragmentActivityRequireActivity).execute(chatterID);
        }
    }

    public final void onAgentCircuit(SLAgentCircuit agentCircuit) {
        View view = getView();
        if (view != null) {
            Debug.Printf("agentCircuit is now %s", agentCircuit != null ? "present" : "not present");
            view.findViewById(R.id.sendMessageButton).setVisibility((agentCircuit == null || this.vrMode) ? 8 : 0);
            view.findViewById(R.id.chat_speak_button).setVisibility((agentCircuit == null || !this.vrMode) ? 8 : 0);
        }
    }

    public final void onVoiceActiveChatter(ChatterID chatterID) {
        UserManager userManager = getUserManager();
        if (chatterID == null || userManager == null || !this.vrMode) {
            this.voiceChatInfo.unsubscribe();
        } else {
            this.voiceChatInfo.subscribe(userManager.getVoiceChatInfo(), chatterID);
        }
        updateVrModeControls();
    }

    public final void onVoiceChatInfo(VoiceChatInfo voiceChatInfo) {
        updateVrModeControls();
    }

    private final void scrollToBottom(boolean z) {
        if (getView() == null || this.scrollToBottomRunnablePosted) {
            return;
        }
        boolean z2 = true;
        this.scrollToBottomNeeded = true;
        this.scrollToBottomRunnablePosted = true;
        if (!this.scrollToBottomForceDown && !z) {
            z2 = false;
        }
        this.scrollToBottomForceDown = z2;
        this.mHandler.post(getScrollToBottomRunnable());
    }

    private final void sendMessage() {
        SLAgentCircuit activeAgentCircuit;
        setTypingNotify(false);
        View view = getView();
        ChatterID chatterID = getChatterID();
        if (chatterID == null || view == null) {
            return;
        }
        String charSequence = ((TextView) view.findViewById(R.id.sendMessageText)).getText().toString();
        if (Intrinsics.areEqual(charSequence, "")) {
            return;
        }
        UserManager userManager = getUserManager();
        if (userManager != null && (activeAgentCircuit = userManager.getActiveAgentCircuit()) != null) {
            activeAgentCircuit.SendChatMessage(chatterID, charSequence);
            this.drafts996.remove(chatterID);
            ((TextView) view.findViewById(R.id.sendMessageText)).setText("");
        }
        scrollToBottom(false);
    }

    private final boolean sendTypingNotify(ChatterID chatterID, boolean z) {
        UserManager userManager;
        SLAgentCircuit activeAgentCircuit;
        /* BUILD 9.171: nearby-chat typing notifies
         * (start/stop + typing animation). */
        if (chatterID instanceof ChatterID.ChatterIDLocal) {
            try {
                UserManager localManager =
                        chatterID.getUserManager();
                SLAgentCircuit localCircuit =
                        localManager == null ? null
                                : localManager
                                        .getActiveAgentCircuit();
                if (localCircuit == null) {
                    return false;
                }
                localCircuit.sendLocalTypingNotify9171(z);
                return true;
            } catch (Throwable t) {
                return false;
            }
        }
        if (!(chatterID instanceof ChatterID.ChatterIDUser) || (userManager = ((ChatterID.ChatterIDUser) chatterID).getUserManager()) == null || (activeAgentCircuit = userManager.getActiveAgentCircuit()) == null) {
            return false;
        }
        activeAgentCircuit.sendTypingNotify(((ChatterID.ChatterIDUser) chatterID).getUuid(), z);
        return true;
    }

    public final void setTypingNotify(boolean typingNotify) {
        if (!typingNotify) {
            ChatterID typingNotifiedChatter = this.typingNotifiedChatter;
            if (typingNotifiedChatter != null) {
                sendTypingNotify(typingNotifiedChatter, false);
                this.typingNotifiedChatter = null;
                return;
            }
            return;
        }
        long currentTimeMillis = System.currentTimeMillis();
        if (Objects.equal(getChatterID(), this.typingNotifiedChatter)) {
            ChatterID typingNotifiedChatter2 = this.typingNotifiedChatter;
            if (typingNotifiedChatter2 == null || currentTimeMillis < this.lastTypingEventSent + typingTimeout) {
                return;
            }
            this.lastTypingEventSent = currentTimeMillis;
            sendTypingNotify(typingNotifiedChatter2, true);
            return;
        }
        ChatterID typingNotifiedChatter3 = this.typingNotifiedChatter;
        if (typingNotifiedChatter3 != null) {
            sendTypingNotify(typingNotifiedChatter3, false);
            this.typingNotifiedChatter = null;
        }
        if (sendTypingNotify(getChatterID(), true)) {
            this.typingNotifiedChatter = getChatterID();
            this.lastTypingEventSent = currentTimeMillis;
        }
    }

    private final void updateChatHistoryExists() {
        ChatRecyclerAdapter it = this.adapter;
        boolean z = false;
        if (it != null && it.getItemCount() != 0) {
            z = true;
        }
        boolean z2 = z;
        Debug.Printf("ChatHistory: chat history exists %b", Boolean.valueOf(z2));
        MenuItem menuItem = this.clearChatHistoryMenuItem;
        if (menuItem != null) {
            menuItem.setVisible(z2);
        }
        MenuItem menuItem2 = this.exportChatHistoryMenuItem;
        if (menuItem2 == null) {
            return;
        }
        menuItem2.setVisible(z2);
    }

    public final void updateHasMoreItems() {
        View view = getView();
        if (view != null) {
            this.hasMoreItems = false;
            ChatLayoutManager layoutManager = this.layoutManager;
            ChatRecyclerAdapter adapter = this.adapter;
            if (layoutManager != null && adapter != null) {
                int itemCount = adapter.getItemCount();
                int findLastVisibleItemPosition = layoutManager.findLastVisibleItemPosition();
                if (this.scrollToBottomNeeded) {
                    findLastVisibleItemPosition = adapter.getItemCount() - 1;
                }
                if (itemCount > 1 && findLastVisibleItemPosition != -1) {
                    this.hasMoreItems = findLastVisibleItemPosition >= itemCount + (-2) ? adapter.hasMoreItemsAtBottom() : true;
                }
            }
            view.findViewById(R.id.scroll_to_bottom_btn).setVisibility(this.hasMoreItems ? 0 : 8);
        }
    }

    public final void updateVisibleRange() {
        if (this.adapter == null || this.layoutManager == null || getView() == null || this.updateRunnablePosted) {
            return;
        }
        this.updateRunnablePosted = true;
        this.mHandler.post(getUpdateVisibleRangeRunnable());
    }

    private final void updateVrModeControls() {
        boolean z;
        CurrentLocationInfo currentLocationInfoSnapshot;
        boolean z2 = true;
        View view = getView();
        if (view != null) {
            if (!this.vrMode) {
                view.findViewById(R.id.chat_vr_mode_controls).setVisibility(8);
                return;
            }
            view.findViewById(R.id.chat_vr_mode_controls).setVisibility(0);
            if (isVoiceLoggedIn()) {
                if (this.voiceActiveChatter.getData() != null) {
                    VoiceChatInfo data = this.voiceChatInfo.getData();
                    z = (data == null || data.getState() == VoiceChatInfo.VoiceChatState.None) ? false : true;
                } else {
                    z = false;
                }
                ChatterID chatterID = getChatterID();
                UserManager userManager = getUserManager();
                if (z || chatterID == null || userManager == null) {
                    z2 = false;
                } else if ((chatterID instanceof ChatterID.ChatterIDLocal) && ((currentLocationInfoSnapshot = userManager.getCurrentLocationInfoSnapshot()) == null || currentLocationInfoSnapshot.getParcelVoiceChannel() == null)) {
                    z2 = false;
                }
            } else {
                z = false;
                z2 = false;
            }
            view.findViewById(R.id.chat_speak_button).setVisibility(z ? 8 : 0);
            view.findViewById(R.id.chat_voice_call_button).setVisibility(z2 ? 0 : 8);
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.chat.ChatRecyclerAdapter.OnAdapterDataChanged
    public void onAdapterDataAddedAtEnd() {
        ChatLayoutManager layoutManager = this.layoutManager;
        if (layoutManager != null && (!this.hasMoreItems || layoutManager.isSmoothScrolling() || this.scrollToBottomNeeded)) {
            scrollToBottom(false);
        }
        updateChatHistoryExists();
    }

    @Override // com.lumiyaviewer.lumiya.ui.chat.ChatRecyclerAdapter.OnAdapterDataChanged
    public void onAdapterDataChanged() {
        updateVisibleRange();
        updateChatHistoryExists();
    }

    @Override // com.lumiyaviewer.lumiya.ui.chat.ChatRecyclerAdapter.OnAdapterDataChanged
    public void onAdapterDataReloaded() {
        this.scrollToBottomNeeded = false;
        updateVisibleRange();
        updateChatHistoryExists();
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.ChatterFragment, com.lumiyaviewer.lumiya.slproto.users.ChatterNameRetriever.OnChatterNameUpdated
    public void onChatterNameUpdated(ChatterNameRetriever chatterNameRetriever) {
        String messageHint;
        Intrinsics.checkNotNullParameter(chatterNameRetriever, "chatterNameRetriever");
        super.onChatterNameUpdated(chatterNameRetriever);
        View view = getView();
        if (view != null) {
            String resolvedName = getChatterID() instanceof ChatterID.ChatterIDLocal ? "local chat" : chatterNameRetriever.getResolvedName();
            if (resolvedName != null) {
                messageHint = getString(R.string.chat_hint_message_format, resolvedName);
            } else {
                messageHint = getString(R.string.default_chat_hint_message);
            }
            Intrinsics.checkNotNull(messageHint);
            EditText editText = (EditText) view.findViewById(R.id.sendMessageText);
            editText.setHint(messageHint);
            editText.setContentDescription(messageHint);
        }
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        Intrinsics.checkNotNullParameter(view, "view");
        switch (view.getId()) {
            case R.id.chat_speak_button /* com.lumiyaviewer.lumiya.R.id.chat_speak_button */:
                FragmentActivity activity = getActivity();
                ChatterID chatterID = getChatterID();
                if ((activity instanceof CardboardActivity) && chatterID != null) {
                    ((CardboardActivity) activity).startDictation(chatterID);
                    break;
                }
                break;
            case R.id.chat_voice_call_button /* com.lumiyaviewer.lumiya.R.id.chat_voice_call_button */:
                ChatterID chatterID2 = getChatterID();
                if (chatterID2 != null) {
                    handleStartVoice(chatterID2);
                }
                break;
            case R.id.scroll_to_bottom_btn /* com.lumiyaviewer.lumiya.R.id.scroll_to_bottom_btn */:
                scrollToBottom(true);
                break;
            case R.id.sendMessageButton /* com.lumiyaviewer.lumiya.R.id.sendMessageButton */:
                sendMessage();
                break;
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.UserFunctionsFragment, com.lumiyaviewer.lumiya.ui.common.FragmentWithTitle, androidx.fragment.app.Fragment
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setHasOptionsMenu(true);
        Bundle arguments = getArguments();
        if (arguments == null || !arguments.getBoolean(CardboardActivity.VR_MODE_TAG)) {
            return;
        }
        this.vrMode = true;
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.UserFunctionsFragment, androidx.fragment.app.Fragment
    public void onCreateOptionsMenu(Menu menu, MenuInflater menuInflater) {
        Intrinsics.checkNotNullParameter(menu, "menu");
        Intrinsics.checkNotNullParameter(menuInflater, "menuInflater");
        super.onCreateOptionsMenu(menu, menuInflater);
        menuInflater.inflate(R.menu.chat_history_menu, menu);
        this.exportChatHistoryMenuItem = menu.findItem(R.id.item_chat_history_export);
        this.clearChatHistoryMenuItem = menu.findItem(R.id.item_chat_history_clear);
        // BUILD 9.8-diag: conference items added programmatically
        // (resources frozen; ids cannot collide with 0x7f... ids,
        // the Reset Skeleton 970001 pattern). Visibility is set in
        // onPrepareOptionsMenu by chatter type.
        menu.add(Menu.NONE, 980001, 90, "Add person to chat…")
                .setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
        menu.add(Menu.NONE, 980002, 91, "Participants")
                .setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
        menu.add(Menu.NONE, 980003, 92, "Leave group chat")
                .setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
        updateChatHistoryExists();
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        Intrinsics.checkNotNullParameter(layoutInflater, "layoutInflater");
        super.onCreateView(layoutInflater, viewGroup, bundle);
        View inflate = layoutInflater.inflate(R.layout.chat, viewGroup, false);
        inflate.findViewById(R.id.scroll_to_bottom_btn).setOnClickListener(this);
        Intrinsics.checkNotNull(viewGroup);
        Context context = viewGroup.getContext();
        Intrinsics.checkNotNullExpressionValue(context, "getContext(...)");
        ChatLayoutManager layoutManager = new ChatLayoutManager(context, 1, false);
        this.layoutManager = layoutManager;
        layoutManager.setStackFromEnd(true);
        RecyclerView recyclerView = (RecyclerView) inflate.findViewById(R.id.chatLogView);
        /* BUILD 9.104: bottom line clipped until rotation.
         * The chat list height changes with keyboard/panel
         * resizes, so fixed-size was wrong; and a resize
         * left the last item half below the fold with no
         * re-scroll (rotation forced the relayout that
         * fixed it). Re-anchor to the bottom after any
         * height change when already at/near the bottom. */
        recyclerView.setHasFixedSize(false);
        recyclerView.addOnLayoutChangeListener(
                new View.OnLayoutChangeListener() {
            @Override public void onLayoutChange(View v, int left,
                    int top, int right, int bottom, int oldLeft,
                    int oldTop, int oldRight, int oldBottom) {
                if (bottom - top == oldBottom - oldTop
                        || oldBottom - oldTop == 0) {
                    return;
                }
                ChatRecyclerAdapter ad = ChatFragment.this.adapter;
                ChatLayoutManager lm = ChatFragment.this.layoutManager;
                if (ad == null || lm == null
                        || ad.getItemCount() == 0) {
                    return;
                }
                int last = ad.getItemCount() - 1;
                if (ChatFragment.this.scrollToBottomNeeded
                        || lm.findLastVisibleItemPosition() >= last - 1) {
                    final RecyclerView rv = (RecyclerView) v;
                    rv.post(new Runnable() {
                        @Override public void run() {
                            ChatRecyclerAdapter ad2 =
                                    ChatFragment.this.adapter;
                            if (ad2 != null
                                    && ad2.getItemCount() > 0) {
                                rv.scrollToPosition(
                                        ad2.getItemCount() - 1);
                            }
                        }
                    });
                }
            }
        });
        recyclerView.addOnScrollListener(this.scrollListener);
        recyclerView.setLayoutManager(layoutManager);
        inflate.findViewById(R.id.sendMessageButton).setOnClickListener(this);
        inflate.findViewById(R.id.chat_speak_button).setOnClickListener(this);
        inflate.findViewById(R.id.chat_voice_call_button).setOnClickListener(this);
        EditText editText = (EditText) inflate.findViewById(R.id.sendMessageText);
        editText.setOnKeyListener(this);
        editText.addTextChangedListener(this.textWatcher);
        /* BUILD 9.96: show only this chatter's draft. */
        this.restoringDraft996 = true;
        try {
            String draft996 = getChatterID() == null ? null
                    : this.drafts996.get(getChatterID());
            editText.setText(draft996 == null ? "" : draft996);
            editText.setSelection(editText.getText().length());
        } finally {
            this.restoringDraft996 = false;
        }
        this.draftOwner996 = getChatterID();
        editText.setVisibility(this.vrMode ? 8 : 0);
        inflate.findViewById(R.id.sendMessageButton).setVisibility(this.vrMode ? 8 : 0);
        inflate.findViewById(R.id.chat_vr_mode_controls).setVisibility(this.vrMode ? 0 : 8);
        Intrinsics.checkNotNull(inflate);
        return inflate;
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.UserFunctionsFragment
    public void onCurrentLocationChanged(CurrentLocationInfo currentLocationInfo) {
        super.onCurrentLocationChanged(currentLocationInfo);
        updateVrModeControls();
    }

    @Override // android.view.View.OnKeyListener
    public boolean onKey(View view, int i, KeyEvent keyEvent) {
        Intrinsics.checkNotNullParameter(view, "view");
        Intrinsics.checkNotNullParameter(keyEvent, "keyEvent");
        if (keyEvent.getAction() == 0 && i == 66) {
            sendMessage();
            return true;
        }
        if (view instanceof TextView) {
            CharSequence text = ((TextView) view).getText();
            Intrinsics.checkNotNullExpressionValue(text, "getText(...)");
            if (text.length() > 0) {
                setTypingNotify(true);
            } else {
                setTypingNotify(false);
            }
        }
        return false;
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.UserFunctionsFragment, androidx.fragment.app.Fragment
    public boolean onOptionsItemSelected(MenuItem menuItem) {
        Intrinsics.checkNotNullParameter(menuItem, "menuItem");
        // BUILD 9.8-diag conference menu items (programmatic ids).
        if (menuItem.getItemId() == 980001) {
            addPersonToChat();
            return true;
        }
        if (menuItem.getItemId() == 980002) {
            showConferenceParticipants();
            return true;
        }
        if (menuItem.getItemId() == 980003) {
            leaveConferenceChat();
            return true;
        }
        switch (menuItem.getItemId()) {
            case R.id.item_chat_history_clear /* com.lumiyaviewer.lumiya.R.id.item_chat_history_clear */:
                clearChatHistory();
                return true;
            case R.id.item_chat_history_export /* com.lumiyaviewer.lumiya.R.id.item_chat_history_export */:
                exportChatHistory();
                return true;
            default:
                return super.onOptionsItemSelected(menuItem);
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.StateAwareFragment, androidx.fragment.app.Fragment
    public void onPause() {
        saveDraft996();
        ChatterID markDisplayedChatterID = this.markDisplayedChatterID;
        if (markDisplayedChatterID != null) {
            UserManager userManager = markDisplayedChatterID.getUserManager();
            if (userManager != null) {
                userManager.getChatterList().getActiveChattersManager().removeDisplayedChatter(markDisplayedChatterID);
            }
            this.markDisplayedChatterID = null;
        }
        setTypingNotify(false);
        super.onPause();
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.UserFunctionsFragment, androidx.fragment.app.Fragment
    public void onPrepareOptionsMenu(Menu menu) {
        Intrinsics.checkNotNullParameter(menu, "menu");
        super.onPrepareOptionsMenu(menu);
        updateChatHistoryExists();
        // BUILD 9.8-diag: add-person from a 1:1 chat (starts a
        // conference) or from inside a conference (invite more);
        // participants/leave only inside a conference.
        ChatterID chatterID = getChatterID();
        boolean isUser = chatterID instanceof ChatterID.ChatterIDUser;
        boolean isConference = chatterID instanceof ChatterID.ChatterIDConference;
        MenuItem addPerson = menu.findItem(980001);
        if (addPerson != null) {
            addPerson.setVisible(isUser || isConference);
        }
        MenuItem participants = menu.findItem(980002);
        if (participants != null) {
            participants.setVisible(isConference);
        }
        MenuItem leave = menu.findItem(980003);
        if (leave != null) {
            leave.setVisible(isConference);
        }
    }

    // BUILD 9.8-diag conference actions.
    private final void addPersonToChat() {
        final ChatterID chatterID = getChatterID();
        if (chatterID == null || getActivity() == null) {
            return;
        }
        final UserManager userManager = chatterID.getUserManager();
        if (userManager == null) {
            return;
        }
        List<UUID> exclude = new ArrayList<>();
        if (chatterID instanceof ChatterID.ChatterIDUser) {
            exclude.add(((ChatterID.ChatterIDUser) chatterID).getUuid());
        } else if (chatterID instanceof ChatterID.ChatterIDConference) {
            exclude.addAll(ConferenceSessions.roster(userManager.getUserID(),
                    ((ChatterID.ChatterIDConference) chatterID).getUuid()));
        } else {
            return;
        }
        ConferencePicker.pickParticipants(requireContext(), userManager,
                "Add person to chat", exclude, new ConferencePicker.OnPicked() {
                    @Override
                    public void onPicked(List<UUID> selected) {
                        if (selected.isEmpty()) {
                            return;
                        }
                        SLAgentCircuit circuit = userManager.getActiveAgentCircuit();
                        if (circuit == null) {
                            Toast.makeText(requireContext(), "Not connected",
                                    Toast.LENGTH_SHORT).show();
                            return;
                        }
                        if (chatterID instanceof ChatterID.ChatterIDUser) {
                            // 1:1 + added people = new conference.
                            List<UUID> participants = new ArrayList<>();
                            participants.add(((ChatterID.ChatterIDUser) chatterID).getUuid());
                            participants.addAll(selected);
                            ConferencePicker.startAndOpen(requireActivity(),
                                    userManager, participants);
                        } else if (chatterID instanceof ChatterID.ChatterIDConference) {
                            circuit.inviteToConference(
                                    ((ChatterID.ChatterIDConference) chatterID).getUuid(),
                                    selected);
                            Toast.makeText(requireContext(), "Invitation sent",
                                    Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }

    private final void showConferenceParticipants() {
        ChatterID chatterID = getChatterID();
        if (!(chatterID instanceof ChatterID.ChatterIDConference)) {
            return;
        }
        UserManager userManager = chatterID.getUserManager();
        if (userManager == null) {
            return;
        }
        ConferencePicker.showParticipants(requireContext(), userManager,
                ((ChatterID.ChatterIDConference) chatterID).getUuid());
    }

    private final void leaveConferenceChat() {
        final ChatterID chatterID = getChatterID();
        if (!(chatterID instanceof ChatterID.ChatterIDConference)) {
            return;
        }
        new AlertDialog.Builder(requireContext())
                .setMessage("Leave this group chat?")
                .setCancelable(true)
                .setPositiveButton("Leave", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        UserManager userManager = chatterID.getUserManager();
                        SLAgentCircuit circuit = userManager != null
                                ? userManager.getActiveAgentCircuit() : null;
                        if (circuit != null) {
                            circuit.leaveConferenceChat(
                                    ((ChatterID.ChatterIDConference) chatterID).getUuid());
                        }
                        dialog.dismiss();
                    }
                })
                .setNegativeButton("Cancel", null)
                .create().show();
    }

    @Override // androidx.fragment.app.Fragment
    public void onRequestPermissionsResult(int i, String[] strArr, int[] ints) {
        Intrinsics.checkNotNullParameter(strArr, "strArr");
        Intrinsics.checkNotNullParameter(ints, "ints");
        if (i == 500) {
            if (!(ints.length == 0) && ints[0] == 0) {
                FragmentActivity fragmentActivityRequireActivity = requireActivity();
                Intrinsics.checkNotNullExpressionValue(fragmentActivityRequireActivity, "requireActivity(...)");
                new ExportChatHistoryTask(fragmentActivityRequireActivity).execute(getChatterID());
            }
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.StateAwareFragment, androidx.fragment.app.Fragment
    public void onResume() {
        UserManager userManager;
        super.onResume();
        /* BUILD 9.96: if the target changed while paused
         * (or saved view state restored another draft),
         * re-attribute before anything can be sent. */
        if (!Objects.equal(this.draftOwner996,
                getChatterID())) {
            saveDraft996();
            restoreDraft996(getChatterID());
        }
        /* BUILD 9.48: chat font size may have changed in
         * Settings (a separate activity, so no live event
         * reaches this fragment); rebind visible rows and
         * rescale the input on return. */
        if (this.adapter != null) {
            this.adapter.notifyDataSetChanged();
        }
        if (getView() != null) {
            GlobalOptions.applyChatFontScale(
                    (TextView) getView().findViewById(R.id.sendMessageText),
                    16.0f,
                    GlobalOptions.INSTANCE.getInstance().getChatFontScale());
        }
        this.markDisplayedChatterID = getChatterID();
        ChatterID markDisplayedChatterID = this.markDisplayedChatterID;
        if (markDisplayedChatterID != null && (userManager = markDisplayedChatterID.getUserManager()) != null) {
            userManager.getChatterList().getActiveChattersManager().addDisplayedChatter(markDisplayedChatterID);
        }
        updateVisibleRange();
        updateChatHistoryExists();
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.ChatterFragment
    protected void onShowUser(ChatterID chatterID) {
        if (!Objects.equal(this.draftOwner996, chatterID)) {
            saveDraft996();
            restoreDraft996(chatterID);
        }
        UserManager userManager;
        UserManager userManager2;
        Debug.Printf("ChatFragment: displaying for user %s", chatterID);
        if (!Objects.equal(this.markDisplayedChatterID, chatterID) && getFragmentVisible()) {
            ChatterID oldMarkDisplayedChatterID = this.markDisplayedChatterID;
            if (oldMarkDisplayedChatterID != null && (userManager2 = oldMarkDisplayedChatterID.getUserManager()) != null) {
                userManager2.getChatterList().getActiveChattersManager().removeDisplayedChatter(oldMarkDisplayedChatterID);
            }
            this.markDisplayedChatterID = chatterID;
            ChatterID newMarkDisplayedChatterID = this.markDisplayedChatterID;
            if (newMarkDisplayedChatterID != null && (userManager = newMarkDisplayedChatterID.getUserManager()) != null) {
                userManager.getChatterList().getActiveChattersManager().addDisplayedChatter(newMarkDisplayedChatterID);
            }
        }
        if (this.adapter != null) {
            ChatRecyclerAdapter chatRecyclerAdapter = this.adapter;
            Intrinsics.checkNotNull(chatRecyclerAdapter);
            chatRecyclerAdapter.stopLoading();
            this.adapter = null;
        }
        UserManager userManager3 = getUserManager();
        if (chatterID == null || userManager3 == null) {
            this.agentCircuit.unsubscribe();
            this.voiceActiveChatter.unsubscribe();
            this.voiceChatInfo.unsubscribe();
        } else {
            this.agentCircuit.subscribe(UserManager.INSTANCE.agentCircuits(), chatterID.getAgentUUID());
            Context contextRequireContext = requireContext();
            Intrinsics.checkNotNullExpressionValue(contextRequireContext, "requireContext(...)");
            ChatRecyclerAdapter adapter = new ChatRecyclerAdapter(contextRequireContext, userManager3, chatterID);
            this.adapter = adapter;
            adapter.setOnUserPicClickedListener(this);
            if (this.vrMode) {
                this.voiceActiveChatter.subscribe(userManager3.getVoiceActiveChatter(), SubscriptionSingleKey.Value);
            } else {
                this.voiceActiveChatter.unsubscribe();
            }
        }
        View view = getView();
        if (view != null) {
            RecyclerView recyclerView = (RecyclerView) view.findViewById(R.id.chatLogView);
            Debug.Printf("ChatFragment: setting adapter to %s", this.adapter);
            recyclerView.setAdapter(this.adapter);
            if (this.adapter != null) {
                ChatRecyclerAdapter chatRecyclerAdapter2 = this.adapter;
                Intrinsics.checkNotNull(chatRecyclerAdapter2);
                chatRecyclerAdapter2.startLoading(this);
            }
            TypingIndicatorView typingIndicatorView = (TypingIndicatorView) view.findViewById(R.id.typing_indicator);
            if (typingIndicatorView != null) {
                typingIndicatorView.setChatterID(chatterID);
            }
            /* BUILD 9.171: clear who-is-typing label
             * above the input row. */
            try {
                if (view instanceof android.view.ViewGroup) {
                    android.view.ViewGroup root9171 =
                            (android.view.ViewGroup) view;
                    TypingLabelView label9171 = null;
                    for (int i9171 = 0;
                            i9171 < root9171.getChildCount();
                            i9171++) {
                        if (root9171.getChildAt(i9171)
                                instanceof TypingLabelView) {
                            label9171 = (TypingLabelView)
                                    root9171.getChildAt(
                                            i9171);
                            break;
                        }
                    }
                    if (label9171 == null) {
                        label9171 = new TypingLabelView(
                                view.getContext());
                        root9171.addView(label9171,
                                Math.min(1,
                                        root9171
                                                .getChildCount()),
                                new android.view.ViewGroup
                                        .LayoutParams(
                                                android.view.ViewGroup
                                                        .LayoutParams
                                                        .MATCH_PARENT,
                                                android.view.ViewGroup
                                                        .LayoutParams
                                                        .WRAP_CONTENT));
                    }
                    label9171.setChatterID(chatterID);
                }
            } catch (Throwable ignored) {
            }
            VoiceStatusView voiceStatusView = (VoiceStatusView) view.findViewById(R.id.voice_status_view);
            if (voiceStatusView != null) {
                voiceStatusView.setChatterID(chatterID);
            }
            updateVisibleRange();
            updateChatHistoryExists();
            updateVrModeControls();
        }
        setTypingNotify(false);
    }

    @Override // com.lumiyaviewer.lumiya.ui.chat.ChatRecyclerAdapter.OnUserPicClickedListener
    public void onUserPicClicked(ChatMessageSource chatMessageSource) {
        SLAgentCircuit data;
        int objectLocalID;
        FragmentActivity activity;
        Intrinsics.checkNotNullParameter(chatMessageSource, "chatMessageSource");
        UserManager userManager = getUserManager();
        if (userManager != null) {
            if (chatMessageSource.getSourceType() == ChatMessageSource.ChatMessageSourceType.User || chatMessageSource.getSourceType() == ChatMessageSource.ChatMessageSourceType.Group) {
                handleUserViewProfile(chatMessageSource.getDefaultChatter(userManager.getUserID()));
                return;
            }
            if (chatMessageSource.getSourceType() != ChatMessageSource.ChatMessageSourceType.Object || !(chatMessageSource instanceof ChatMessageSourceObject) || (data = this.agentCircuit.getData()) == null || (objectLocalID = data.getGridConnection().parcelInfo.getObjectLocalID(((ChatMessageSourceObject) chatMessageSource).uuid)) == -1 || (activity = getActivity()) == null) {
                return;
            }
            DetailsActivity.INSTANCE.showEmbeddedDetails(activity, ObjectDetailsFragment.class, ObjectDetailsFragment.INSTANCE.makeSelection(userManager.getUserID(), objectLocalID));
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.UserFunctionsFragment
    public void onVoiceLoginStatusChanged(Boolean bool) {
        super.onVoiceLoginStatusChanged(bool);
        updateVrModeControls();
    }
}
