package com.lumiyaviewer.lumiya.ui.render;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.drawable.Drawable;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import androidx.core.content.ContextCompat;
import androidx.preference.PreferenceManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.tabs.TabLayout;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.UnmodifiableIterator;
import com.google.vr.cardboard.VrSettingsProviderContract;
import com.lumiyaviewer.lumiya.GlobalOptions;
import com.lumiyaviewer.lumiya.databinding.ChatPanelBinding;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.react.Subscription;
import com.lumiyaviewer.lumiya.react.UIThreadExecutor;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.manager.ActiveChattersManager;
import com.lumiyaviewer.lumiya.slproto.users.manager.ChatterDisplayData;
import com.lumiyaviewer.lumiya.slproto.users.manager.ChatterList;
import com.lumiyaviewer.lumiya.slproto.users.manager.ChatterListType;
import com.lumiyaviewer.lumiya.slproto.users.manager.UnreadMessageInfo;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.chat.ChatLayoutManager;
import com.lumiyaviewer.lumiya.ui.chat.ChatRecyclerAdapter;
import com.lumiyaviewer.lumiya.ui.common.ChatterFragment;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ChatPanelView.kt */
/* JADX INFO: loaded from: classes16.dex */
@Metadata(d1 = {"\u0000¨\u0001\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010\u0002\n\u0002\b\u0005\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\t\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010\u000e\n\u0002\u0018\u0002\n\u0000\n\u0002\b\b\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\b\u001a*\u0002*=\u0018\u0000 e2\u00020\u00012\u00020\u0002:\u0001eB/\b\u0007\u0012\u0006\u0010\u0003\u001a\u00020\u0004\u0012\n\b\u0002\u0010\u0005\u001a\u0004\u0018\u00010\u0006\u0012\b\b\u0002\u0010\u0007\u001a\u00020\b\u0012\b\b\u0002\u0010\t\u001a\u00020\b¢\u0006\u0002\u0010\nJ\u0010\u0010F\u001a\u00020\u00182\u0006\u0010G\u001a\u00020\fH\u0002J\u0010\u0010H\u001a\u00020\b2\u0006\u0010I\u001a\u00020\bH\u0002J\u0006\u0010J\u001a\u00020\u0018J\u0010\u0010K\u001a\u00020L2\u0006\u0010G\u001a\u00020\fH\u0002J\u0016\u0010M\u001a\u00020\u00182\f\u0010N\u001a\b\u0012\u0004\u0012\u00020\u00110\u0010H\u0002J\b\u0010O\u001a\u00020\u0018H\u0016J\b\u0010P\u001a\u00020\u0018H\u0016J\b\u0010Q\u001a\u00020\u0018H\u0016J\b\u0010R\u001a\u00020\u0018H\u0014J\b\u0010S\u001a\u00020\u0018H\u0002J\b\u0010T\u001a\u00020\u0018H\u0002J\b\u0010U\u001a\u00020\bH\u0002J\u0010\u0010V\u001a\u00020\u00182\u0006\u0010W\u001a\u00020\u001eH\u0002J\u0010\u0010X\u001a\u00020\u00182\u0006\u0010G\u001a\u00020\fH\u0002J\b\u0010Y\u001a\u00020\u0018H\u0002J\u001a\u0010Z\u001a\u00020\u001e2\b\u0010G\u001a\u0004\u0018\u00010\f2\u0006\u0010[\u001a\u00020\u001eH\u0002J\u000e\u0010\\\u001a\u00020\u00182\u0006\u0010]\u001a\u00020\u001eJ\u0010\u0010^\u001a\u00020\u00182\u0006\u0010_\u001a\u00020\u001eH\u0002J\u0010\u0010`\u001a\u00020\u00182\b\u0010D\u001a\u0004\u0018\u00010EJ\u0006\u0010a\u001a\u00020\u0018J\b\u0010b\u001a\u00020\u0018H\u0002J\b\u0010c\u001a\u00020\u0018H\u0002J\b\u0010d\u001a\u00020\u0018H\u0002R\u0010\u0010\u000b\u001a\u0004\u0018\u00010\fX\u0082\u000e¢\u0006\u0002\n\u0000R\"\u0010\r\u001a\u0016\u0012\u0004\u0012\u00020\u000f\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00110\u0010\u0018\u00010\u000eX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0012\u001a\u0004\u0018\u00010\u0013X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0014\u001a\u00020\u0015X\u0082\u0004¢\u0006\u0002\n\u0000R\"\u0010\u0016\u001a\n\u0012\u0004\u0012\u00020\u0018\u0018\u00010\u0017X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0019\u0010\u001a\"\u0004\b\u001b\u0010\u001cR\u000e\u0010\u001d\u001a\u00020\u001eX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001f\u001a\u00020 X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010!\u001a\u0004\u0018\u00010\"X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010#\u001a\u00020$X\u0082\u0004¢\u0006\u0002\n\u0000R\"\u0010%\u001a\n\u0012\u0004\u0012\u00020\u0018\u0018\u00010\u0017X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b&\u0010\u001a\"\u0004\b'\u0010\u001cR\u000e\u0010(\u001a\u00020\u001eX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010)\u001a\u00020*X\u0082\u0004¢\u0006\u0004\n\u0002\u0010+R\u000e\u0010,\u001a\u00020\u001eX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010-\u001a\u00020\u001eX\u0082\u000e¢\u0006\u0002\n\u0000R\u001b\u0010.\u001a\u00020/8BX\u0082\u0084\u0002¢\u0006\f\n\u0004\b2\u00103\u001a\u0004\b0\u00101R\u000e\u00104\u001a\u00020\u001eX\u0082\u000e¢\u0006\u0002\n\u0000R\u001e\u00105\u001a\u0012\u0012\u0004\u0012\u00020\f06j\b\u0012\u0004\u0012\u00020\f`7X\u0082\u0004¢\u0006\u0002\n\u0000R*\u00108\u001a\u001e\u0012\u0004\u0012\u00020\f\u0012\u0004\u0012\u00020:09j\u000e\u0012\u0004\u0012\u00020\f\u0012\u0004\u0012\u00020:`;X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010<\u001a\u00020=X\u0082\u0004¢\u0006\u0004\n\u0002\u0010>R\u0010\u0010?\u001a\u0004\u0018\u00010\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010@\u001a\u00020\u001eX\u0082\u000e¢\u0006\u0002\n\u0000R\u001b\u0010A\u001a\u00020/8BX\u0082\u0084\u0002¢\u0006\f\n\u0004\bC\u00103\u001a\u0004\bB\u00101R\u0010\u0010D\u001a\u0004\u0018\u00010EX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006f"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/render/ChatPanelView;", "Landroid/widget/FrameLayout;", "Lcom/lumiyaviewer/lumiya/ui/chat/ChatRecyclerAdapter$OnAdapterDataChanged;", "context", "Landroid/content/Context;", "attrs", "Landroid/util/AttributeSet;", "defStyleAttr", "", "defStyleRes", "(Landroid/content/Context;Landroid/util/AttributeSet;II)V", "activeChatterID", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "activeChattersSubscription", "Lcom/lumiyaviewer/lumiya/react/Subscription;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/ChatterListType;", "Lcom/google/common/collect/ImmutableList;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/ChatterDisplayData;", "adapter", "Lcom/lumiyaviewer/lumiya/ui/chat/ChatRecyclerAdapter;", "binding", "Lcom/lumiyaviewer/lumiya/databinding/ChatPanelBinding;", "closeListener", "Lkotlin/Function0;", "", "getCloseListener", "()Lkotlin/jvm/functions/Function0;", "setCloseListener", "(Lkotlin/jvm/functions/Function0;)V", "hasMoreItems", "", "lastTypingEventSent", "", "layoutManager", "Lcom/lumiyaviewer/lumiya/ui/chat/ChatLayoutManager;", "mHandler", "Landroid/os/Handler;", "moveToggleListener", "getMoveToggleListener", "setMoveToggleListener", "rebuildingTabs", "scrollListener", "com/lumiyaviewer/lumiya/ui/render/ChatPanelView$scrollListener$1", "Lcom/lumiyaviewer/lumiya/ui/render/ChatPanelView$scrollListener$1;", "scrollToBottomForceDown", "scrollToBottomNeeded", "scrollToBottomRunnable", "Ljava/lang/Runnable;", "getScrollToBottomRunnable", "()Ljava/lang/Runnable;", "scrollToBottomRunnable$delegate", "Lkotlin/Lazy;", "scrollToBottomRunnablePosted", "tabChatters", "Ljava/util/ArrayList;", "Lkotlin/collections/ArrayList;", "tabTitles", "Ljava/util/HashMap;", "", "Lkotlin/collections/HashMap;", "textWatcher", "com/lumiyaviewer/lumiya/ui/render/ChatPanelView$textWatcher$1", "Lcom/lumiyaviewer/lumiya/ui/render/ChatPanelView$textWatcher$1;", "typingNotifiedChatter", "updateRunnablePosted", "updateVisibleRangeRunnable", "getUpdateVisibleRangeRunnable", "updateVisibleRangeRunnable$delegate", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "closeConversation", ChatterFragment.CHATTER_ID_KEY, "dp", VrSettingsProviderContract.SETTING_VALUE_KEY, "hidePanel", "makeTabView", "Landroid/view/View;", "onActiveChatters", "list", "onAdapterDataAddedAtEnd", "onAdapterDataChanged", "onAdapterDataReloaded", "onDetachedFromWindow", "rebuildTabs", "refreshTabStyles", "resolveLabelColor", "scrollToBottom", "force", "selectChatter", "sendMessage", "sendTypingNotify", "start", "setAtTop", "atTop", "setTypingNotify", "typingNotify", "setUserManager", "showPanel", "updateHasMoreItems", "updateInputHint", "updateVisibleRange", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class ChatPanelView extends FrameLayout implements ChatRecyclerAdapter.OnAdapterDataChanged {
    private static final long TYPING_TIMEOUT_MS = 5000;
    private ChatterID activeChatterID;
    private Subscription<ChatterListType, ImmutableList<ChatterDisplayData>> activeChattersSubscription;
    public ChatRecyclerAdapter adapter;
    public final ChatPanelBinding binding;
    private Function0<Unit> closeListener;
    private boolean hasMoreItems;
    private long lastTypingEventSent;
    public ChatLayoutManager layoutManager;
    public final Handler mHandler;
    private Function0<Unit> moveToggleListener;
    /* BUILD 9.51 (item 5): Float/Dock toggle + drag grip,
     * built in code (no layout/binding change, deselect/
     * reset-skeleton precedent). The grip strip is GONE
     * while docked, so the docked header is exactly as
     * before; floating shows it above the header. Geometry
     * and state live in WorldViewActivity; this view only
     * reports the toggle and forwards grip touches. Content
     * (tab, adapter, scroll, input, typing) is never touched
     * by float/dock -- showPanel/hidePanel are not called. */
    private Function0<Unit> floatToggleListener;
    private View.OnTouchListener gripTouchListener;
    private Button floatToggleButton;
    private LinearLayout gripStrip;
    private boolean floating951;
    /* BUILD 9.54: chat window background transparency.
     * Slider opposite Float in the button row; opacity
     * applies to backgrounds only (card + top rows),
     * never text/controls, and persists in default
     * prefs across sessions. Floor 20% so the window
     * can never vanish entirely. */
    public static final String KEY_CHAT_OPACITY =
            "chat_window_opacity";
    private SeekBar opacitySeekBar;
    private float chatOpacity = 1.0f;
    private int baseCardColor;
    private boolean baseCardColorCaptured;
    private View headerRow954;
    private View buttonRow954;
    private boolean rebuildingTabs;
    private final RecyclerView.OnScrollListener scrollListener;
    public boolean scrollToBottomForceDown;
    public boolean scrollToBottomNeeded;

    /* JADX INFO: renamed from: scrollToBottomRunnable$delegate, reason: from kotlin metadata */
    private final Lazy scrollToBottomRunnable;
    public boolean scrollToBottomRunnablePosted;
    /* BUILD 9.49: per-tab unread counts + flash state for
     * the new-message tab indicator. */
    private final HashMap<ChatterID, Integer> tabUnread =
            new HashMap<>();
    private boolean unreadFlashPhase;
    private boolean unreadFlashPosted;
    private Subscription<ChatterID, UnreadMessageInfo>
            localUnreadSubscription;
    private final Runnable unreadFlashRunnable = new Runnable() {
        @Override
        public void run() {
            ChatPanelView.this.unreadFlashPhase =
                    !ChatPanelView.this.unreadFlashPhase;
            ChatPanelView.this.refreshTabStyles();
            if (ChatPanelView.this.hasUnreadUnselectedTab()
                    && ChatPanelView.this.getVisibility() == 0) {
                ChatPanelView.this.mHandler.postDelayed(this, 600L);
            } else {
                ChatPanelView.this.unreadFlashPosted = false;
                ChatPanelView.this.unreadFlashPhase = false;
                ChatPanelView.this.refreshTabStyles();
            }
        }
    };
    /* BUILD 9.96: per-chatter drafts. One shared input
     * meant a draft typed for an IM stayed in the box
     * when the panel reopened on local chat (or tabs
     * switched) and could be sent to the wrong target.
     * Drafts are saved per chatter and restored only
     * for that chatter; reopening returns to the last
     * tab once the active list arrives. */
    private final HashMap<ChatterID, String> drafts996 =
            new HashMap<>();
    private ChatterID lastChatterID996;
    private ChatterID pendingRestore996;
    private boolean restoringDraft996;

    private void saveDraft996(ChatterID owner) {
        if (owner == null || this.binding == null) {
            return;
        }
        String text = this.binding.chatPanelInput
                .getText().toString();
        if (text.length() == 0) {
            this.drafts996.remove(owner);
        } else {
            this.drafts996.put(owner, text);
        }
    }

    private void restoreDraft996(ChatterID owner) {
        String draft = owner == null ? null
                : this.drafts996.get(owner);
        this.restoringDraft996 = true;
        try {
            this.binding.chatPanelInput.setText(
                    draft == null ? "" : draft);
            this.binding.chatPanelInput.setSelection(
                    this.binding.chatPanelInput
                            .getText().length());
        } finally {
            this.restoringDraft996 = false;
        }
    }

    private final ArrayList<ChatterID> tabChatters;
    private final HashMap<ChatterID, String> tabTitles;
    private final TextWatcher textWatcher;
    private ChatterID typingNotifiedChatter;
    /* BUILD 9.171: clear who-is-typing label. */
    private com.lumiyaviewer.lumiya.ui.chat
            .TypingLabelView typingLabel9171;
    public boolean updateRunnablePosted;

    /* JADX INFO: renamed from: updateVisibleRangeRunnable$delegate, reason: from kotlin metadata */
    private final Lazy updateVisibleRangeRunnable;
    private UserManager userManager;

    /* JADX WARN: 'this' call moved to the top of the method (can break code semantics) */
    public ChatPanelView(Context context) {
        this(context, null, 0, 0, 14, null);
        Intrinsics.checkNotNullParameter(context, "context");
    }

    /* JADX WARN: 'this' call moved to the top of the method (can break code semantics) */
    public ChatPanelView(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0, 0, 12, null);
        Intrinsics.checkNotNullParameter(context, "context");
    }

    /* JADX WARN: 'this' call moved to the top of the method (can break code semantics) */
    public ChatPanelView(Context context, AttributeSet attributeSet, int i) {
        this(context, attributeSet, i, 0, 8, null);
        Intrinsics.checkNotNullParameter(context, "context");
    }

    public /* synthetic */ ChatPanelView(Context context, AttributeSet attributeSet, int i, int i2, int i3, DefaultConstructorMarker defaultConstructorMarker) {
        this(context, (i3 & 2) != 0 ? null : attributeSet, (i3 & 4) != 0 ? 0 : i, (i3 & 8) != 0 ? 0 : i2);
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    /* JADX WARN: Type inference failed for: r0v4, types: [com.lumiyaviewer.lumiya.ui.render.ChatPanelView$scrollListener$1] */
    /* JADX WARN: Type inference failed for: r0v5, types: [com.lumiyaviewer.lumiya.ui.render.ChatPanelView$textWatcher$1] */
    public ChatPanelView(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        Intrinsics.checkNotNullParameter(context, "context");
        this.tabChatters = new ArrayList<>();
        this.tabTitles = new HashMap<>();
        this.mHandler = new Handler(Looper.getMainLooper());
        this.scrollListener = new RecyclerView.OnScrollListener() { // from class: com.lumiyaviewer.lumiya.ui.render.ChatPanelView$scrollListener$1
            @Override // androidx.recyclerview.widget.RecyclerView.OnScrollListener
            public void onScrollStateChanged(RecyclerView recyclerView, int newState) {
                Intrinsics.checkNotNullParameter(recyclerView, "recyclerView");
                switch (newState) {
                    case 0:
                    case 1:
                        ChatPanelView.this.scrollToBottomNeeded = false;
                        break;
                }
            }

            @Override // androidx.recyclerview.widget.RecyclerView.OnScrollListener
            public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                Intrinsics.checkNotNullParameter(recyclerView, "recyclerView");
                ChatPanelView.this.updateVisibleRange();
            }
        };
        this.textWatcher = new TextWatcher() { // from class: com.lumiyaviewer.lumiya.ui.render.ChatPanelView$textWatcher$1
            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable editable) {
            }

            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence charSequence, int i, int i2, int i3) {
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence charSequence, int i, int i2, int i3) {
                if (ChatPanelView.this.restoringDraft996) {
                    return;
                }
                ChatPanelView.this.setTypingNotify((charSequence != null ? charSequence.length() : 0) != 0);
            }
        };
        LayoutInflater.from(context).inflate(R.layout.chat_panel, (ViewGroup) this, true);
        ChatPanelBinding chatPanelBindingBind = ChatPanelBinding.bind(getChildAt(0));
        Intrinsics.checkNotNullExpressionValue(chatPanelBindingBind, "bind(...)");
        this.binding = chatPanelBindingBind;
        ChatLayoutManager lm = new ChatLayoutManager(context, 1, false);
        lm.setStackFromEnd(true);
        this.layoutManager = lm;
        RecyclerView chatPanelLog = this.binding.chatPanelLog;
        Intrinsics.checkNotNullExpressionValue(chatPanelLog, "chatPanelLog");
        chatPanelLog.setHasFixedSize(true);
        chatPanelLog.setLayoutManager(lm);
        chatPanelLog.addOnScrollListener(this.scrollListener);
        this.binding.chatPanelSend.setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.render.ChatPanelView$$ExternalSyntheticLambda2
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                ChatPanelView._init_$lambda$0(ChatPanelView.this, view);
            }
        });
        this.binding.chatPanelScrollBottom.setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.render.ChatPanelView$$ExternalSyntheticLambda3
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                ChatPanelView._init_$lambda$1(ChatPanelView.this, view);
            }
        });
        this.binding.chatPanelClose.setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.render.ChatPanelView$$ExternalSyntheticLambda4
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                ChatPanelView._init_$lambda$2(ChatPanelView.this, view);
            }
        });
        this.binding.chatPanelMove.setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.render.ChatPanelView$$ExternalSyntheticLambda5
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                ChatPanelView._init_$lambda$3(ChatPanelView.this, view);
            }
        });
        /* BUILD 9.171: insert the who-is-typing
         * label above the input row (card -> column
         * -> [tabs, log, label, input]). */
        try {
            android.view.ViewGroup card9171 =
                    (android.view.ViewGroup) getChildAt(0);
            android.view.ViewGroup column9171 =
                    (android.view.ViewGroup)
                            card9171.getChildAt(0);
            this.typingLabel9171 =
                    new com.lumiyaviewer.lumiya.ui.chat
                            .TypingLabelView(context);
            column9171.addView(this.typingLabel9171,
                    Math.max(0,
                            column9171.getChildCount() - 1),
                    new android.view.ViewGroup
                            .LayoutParams(
                                    android.view.ViewGroup
                                            .LayoutParams
                                            .MATCH_PARENT,
                                    android.view.ViewGroup
                                            .LayoutParams
                                            .WRAP_CONTENT));
        } catch (Throwable ignored) {
        }
        this.binding.chatPanelInput.addTextChangedListener(this.textWatcher);
        this.binding.chatPanelInput.setOnKeyListener(new View.OnKeyListener() { // from class: com.lumiyaviewer.lumiya.ui.render.ChatPanelView$$ExternalSyntheticLambda6
            @Override // android.view.View.OnKeyListener
            public final boolean onKey(View view, int i, KeyEvent keyEvent) {
                return ChatPanelView._init_$lambda$4(ChatPanelView.this, view, i, keyEvent);
            }
        });
        this.binding.chatPanelInput.setOnEditorActionListener(new TextView.OnEditorActionListener() { // from class: com.lumiyaviewer.lumiya.ui.render.ChatPanelView$$ExternalSyntheticLambda7
            @Override // android.widget.TextView.OnEditorActionListener
            public final boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                return ChatPanelView._init_$lambda$5(ChatPanelView.this, textView, i, keyEvent);
            }
        });
        this.binding.chatPanelTabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() { // from class: com.lumiyaviewer.lumiya.ui.render.ChatPanelView.7
            @Override // com.google.android.material.tabs.TabLayout.BaseOnTabSelectedListener
            public void onTabSelected(TabLayout.Tab tab) {
                Intrinsics.checkNotNullParameter(tab, "tab");
                if (!ChatPanelView.this.rebuildingTabs) {
                    Object tag = tab.getTag();
                    ChatterID it = tag instanceof ChatterID ? (ChatterID) tag : null;
                    if (it != null) {
                        ChatPanelView.this.selectChatter(it);
                    }
                }
                ChatPanelView.this.refreshTabStyles();
            }

            @Override // com.google.android.material.tabs.TabLayout.BaseOnTabSelectedListener
            public void onTabUnselected(TabLayout.Tab tab) {
                Intrinsics.checkNotNullParameter(tab, "tab");
            }

            @Override // com.google.android.material.tabs.TabLayout.BaseOnTabSelectedListener
            public void onTabReselected(TabLayout.Tab tab) {
                Intrinsics.checkNotNullParameter(tab, "tab");
            }
        });
        this.updateVisibleRangeRunnable = LazyKt.lazy(new ChatPanelView$updateVisibleRangeRunnable$2(this));
        this.scrollToBottomRunnable = LazyKt.lazy(new ChatPanelView$scrollToBottomRunnable$2(this));
        installFloatControls951();
    }

    /* BUILD 9.51 (item 5): insert the grip strip above the
     * header row and the Float/Dock text button into the
     * header before the move button. Themed through the same
     * attrs as the neighbouring controls (?topBarBackground,
     * ?buttonShapeMoveControl, ?controlLabelColor), never
     * hard-coded colours, so every GUI theme carries it.
     * BUILD 9.52 (Nessa screenshot): the three window
     * buttons (Float / move / close) move into their own
     * slim row ABOVE the chat tabs at ~50% size -- 56dp
     * fab diameter to 28dp circles, Float a 48x28dp pill
     * -- and the tabs take the full-width row below at
     * 40dp, so the header does not balloon. Still
     * programmatic: no layout/resource change. */
    private final void installFloatControls951() {
        try {
            View card = getChildAt(0);
            if (!(card instanceof ViewGroup)) {
                return;
            }
            ViewGroup column = (ViewGroup) ((ViewGroup) card)
                    .getChildAt(0);
            if (column == null || column.getChildCount() == 0) {
                return;
            }
            View headerView = column.getChildAt(0);
            if (!(headerView instanceof ViewGroup)) {
                return;
            }
            ViewGroup header = (ViewGroup) headerView;
            // grip strip (floating only)
            LinearLayout grip = new LinearLayout(getContext());
            grip.setOrientation(LinearLayout.HORIZONTAL);
            grip.setGravity(Gravity.CENTER);
            TypedValue topBar = new TypedValue();
            if (getContext().getTheme().resolveAttribute(
                    R.attr.topBarBackground, topBar, true)
                    && topBar.resourceId != 0) {
                grip.setBackgroundResource(topBar.resourceId);
            }
            View pill = new View(getContext());
            GradientDrawable pillBg = new GradientDrawable();
            pillBg.setShape(GradientDrawable.RECTANGLE);
            pillBg.setCornerRadius(dp(3));
            pillBg.setColor(resolveLabelColor());
            pill.setBackground(pillBg);
            LinearLayout.LayoutParams pillLp =
                    new LinearLayout.LayoutParams(dp(56), dp(6));
            pill.setLayoutParams(pillLp);
            grip.addView(pill);
            grip.setContentDescription("Drag to move chat window");
            grip.setVisibility(View.GONE);
            grip.setOnTouchListener(new View.OnTouchListener() {
                @Override
                public boolean onTouch(View v,
                        android.view.MotionEvent event) {
                    View.OnTouchListener listener =
                            ChatPanelView.this.gripTouchListener;
                    return listener != null
                            && listener.onTouch(v, event);
                }
            });
            LinearLayout.LayoutParams gripLp =
                    new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, dp(30));
            grip.setLayoutParams(gripLp);
            column.addView(grip, 0);
            this.gripStrip = grip;
            // BUILD 9.52: slim window-button row above the
            // tab row (grip stays topmost while floating).
            LinearLayout buttonRow =
                    new LinearLayout(getContext());
            buttonRow.setOrientation(LinearLayout.HORIZONTAL);
            buttonRow.setGravity(Gravity.CENTER_VERTICAL);
            if (topBar.resourceId != 0) {
                buttonRow.setBackgroundResource(
                        topBar.resourceId);
            }
            buttonRow.setPadding(dp(4), dp(2), dp(4), dp(2));
            buttonRow.setLayoutParams(
                    new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT));
            column.addView(buttonRow,
                    column.indexOfChild(headerView));
            this.headerRow954 = headerView;
            this.buttonRow954 = buttonRow;
            // BUILD 9.54: transparency slider at the
            // opposite end of the row from Float/move/
            // close (left, weight-filled), themed label
            // colour, persisted opacity restored here.
            TextView opacityLabel = new TextView(getContext());
            opacityLabel.setText("\u25d1");
            opacityLabel.setTextSize(
                    TypedValue.COMPLEX_UNIT_DIP, 13.0f);
            opacityLabel.setTextColor(resolveLabelColor());
            opacityLabel.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams opacityLabelLp =
                    new LinearLayout.LayoutParams(dp(20), dp(28));
            opacityLabelLp.gravity = Gravity.CENTER_VERTICAL;
            opacityLabel.setLayoutParams(opacityLabelLp);
            buttonRow.addView(opacityLabel);
            SeekBar opacityBar = new SeekBar(getContext());
            opacityBar.setMax(100);
            opacityBar.setContentDescription(
                    "Chat window transparency");
            opacityBar.setFocusable(false);
            int labelColor = resolveLabelColor();
            opacityBar.setProgressTintList(
                    ColorStateList.valueOf(labelColor));
            opacityBar.setThumbTintList(
                    ColorStateList.valueOf(labelColor));
            // Build 9.55: half length -- bar and spacer
            // share the free width equally.
            LinearLayout.LayoutParams opacityLp =
                    new LinearLayout.LayoutParams(
                            0, dp(28), 0.5f);
            opacityLp.gravity = Gravity.CENTER_VERTICAL;
            opacityBar.setLayoutParams(opacityLp);
            this.chatOpacity = clampChatOpacity(
                    chatPrefs().getFloat(KEY_CHAT_OPACITY, 1.0f));
            opacityBar.setProgress(
                    chatOpacityProgress(this.chatOpacity));
            opacityBar.setOnSeekBarChangeListener(
                    new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar bar,
                        int progress, boolean fromUser) {
                    // Initial progress is set before this
                    // listener attaches, so every change
                    // here is a real adjustment: apply +
                    // persist (touch, keys, accessibility).
                    setChatOpacity(
                            chatOpacityFromProgress(progress),
                            true);
                }
                @Override
                public void onStartTrackingTouch(SeekBar bar) {
                }
                @Override
                public void onStopTrackingTouch(SeekBar bar) {
                }
            });
            buttonRow.addView(opacityBar);
            this.opacitySeekBar = opacityBar;
            View opacitySpacer = new View(getContext());
            opacitySpacer.setLayoutParams(
                    new LinearLayout.LayoutParams(
                            0, dp(28), 0.5f));
            buttonRow.addView(opacitySpacer);
            // Float/Dock toggle, first of the window
            // buttons at the right end of the row
            Button toggle = new Button(getContext());
            toggle.setText("Float");
            toggle.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 10.0f);
            toggle.setTextColor(resolveLabelColor());
            toggle.setAllCaps(false);
            TypedValue shape = new TypedValue();
            if (getContext().getTheme().resolveAttribute(
                    R.attr.buttonShapeMoveControl, shape, true)
                    && shape.resourceId != 0) {
                toggle.setBackgroundResource(shape.resourceId);
            }
            toggle.setPadding(dp(2), dp(2), dp(2), dp(2));
            toggle.setContentDescription("Float chat window");
            toggle.setFocusable(false);
            // BUILD 9.52: 48x28dp pill (was a 56dp circle).
            LinearLayout.LayoutParams toggleLp =
                    new LinearLayout.LayoutParams(dp(48), dp(28));
            toggleLp.gravity = Gravity.CENTER_VERTICAL;
            toggle.setLayoutParams(toggleLp);
            toggle.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Function0<Unit> listener =
                            ChatPanelView.this.floatToggleListener;
                    if (listener != null) {
                        listener.invoke();
                    }
                }
            });
            buttonRow.addView(toggle);
            this.floatToggleButton = toggle;
            // BUILD 9.52: move/close join the button row at
            // 28dp (half the 56dp fab diameter, padding
            // 14dp -> 7dp); the tab row below keeps the
            // full width at a slimmer 40dp.
            View[] windowButtons = {
                this.binding.chatPanelMove,
                this.binding.chatPanelClose};
            for (View windowButton : windowButtons) {
                header.removeView(windowButton);
                windowButton.setPadding(
                        dp(7), dp(7), dp(7), dp(7));
                LinearLayout.LayoutParams buttonLp =
                        new LinearLayout.LayoutParams(
                                dp(28), dp(28));
                buttonLp.gravity = Gravity.CENTER_VERTICAL;
                buttonLp.leftMargin = dp(4);
                windowButton.setLayoutParams(buttonLp);
                buttonRow.addView(windowButton);
            }
            applyChatOpacity();
            ViewGroup.LayoutParams tabsLp =
                    this.binding.chatPanelTabs.getLayoutParams();
            if (tabsLp != null) {
                tabsLp.height = dp(40);
                this.binding.chatPanelTabs
                        .setLayoutParams(tabsLp);
            }
        } catch (Throwable t) {
            // float controls are additive; the docked panel
            // must keep working if installation ever fails
            this.gripStrip = null;
            this.floatToggleButton = null;
        }
    }

    public final void setFloatToggleListener(
            Function0<Unit> function0) {
        this.floatToggleListener = function0;
    }

    public final void setGripTouchListener(
            View.OnTouchListener listener) {
        this.gripTouchListener = listener;
    }

    /* BUILD 9.51 (item 5): reflect floating state -- toggle
     * label/description swap, grip shown only while floating,
     * move (docked top/bottom) disabled while floating so the
     * saved prior docked state cannot change mid-float. */
    public final void setFloating(boolean floating) {
        this.floating951 = floating;
        if (this.gripStrip != null) {
            this.gripStrip.setVisibility(
                    floating ? View.VISIBLE : View.GONE);
        }
        if (this.floatToggleButton != null) {
            this.floatToggleButton.setText(
                    floating ? "Dock" : "Float");
            this.floatToggleButton.setContentDescription(floating
                    ? "Dock chat window" : "Float chat window");
        }
        this.binding.chatPanelMove.setEnabled(!floating);
        this.binding.chatPanelMove.setAlpha(floating ? 0.4f : 1.0f);
    }

    public final boolean isFloating951() {
        return this.floating951;
    }

    /* BUILD 9.54 pure seams, rig-proven in
     * Build954SeamsTest. Opacity floor 0.2: background
     * can go sheer but the window never disappears. */
    public static float clampChatOpacity(float opacity) {
        if (Float.isNaN(opacity)) {
            return 1.0f;
        }
        return Math.max(0.2f, Math.min(1.0f, opacity));
    }

    public static int chatOpacityProgress(float opacity) {
        return Math.round(clampChatOpacity(opacity) * 100.0f);
    }

    public static float chatOpacityFromProgress(int progress) {
        return clampChatOpacity(progress / 100.0f);
    }

    public static int chatOpacityAlpha(float opacity, int color) {
        int alpha = Math.round(Color.alpha(color)
                * clampChatOpacity(opacity));
        return Color.argb(alpha, Color.red(color),
                Color.green(color), Color.blue(color));
    }

    private SharedPreferences chatPrefs() {
        return PreferenceManager.getDefaultSharedPreferences(
                getContext().getApplicationContext());
    }

    public final float getChatOpacity() {
        return this.chatOpacity;
    }

    public final void setChatOpacity(float opacity,
            boolean persist) {
        this.chatOpacity = clampChatOpacity(opacity);
        if (this.opacitySeekBar != null
                && this.opacitySeekBar.getProgress()
                        != chatOpacityProgress(this.chatOpacity)) {
            this.opacitySeekBar.setProgress(
                    chatOpacityProgress(this.chatOpacity));
        }
        applyChatOpacity();
        if (persist) {
            chatPrefs().edit()
                    .putFloat(KEY_CHAT_OPACITY, this.chatOpacity)
                    .apply();
        }
    }

    /* Backgrounds only: card colour alpha + top-row
     * gradient drawable alpha. Text, tabs, bubbles and
     * controls keep full opacity; the panel view alpha
     * is never touched. */
    private void applyChatOpacity() {
        try {
            if (!this.baseCardColorCaptured) {
                this.baseCardColor = this.binding
                        .chatPanelCardView
                        .getCardBackgroundColor()
                        .getDefaultColor();
                this.baseCardColorCaptured = true;
            }
            this.binding.chatPanelCardView.setCardBackgroundColor(
                    chatOpacityAlpha(this.chatOpacity,
                            this.baseCardColor));
            int drawableAlpha = Math.round(
                    255.0f * this.chatOpacity);
            View[] rows = {this.gripStrip, this.buttonRow954,
                    this.headerRow954};
            for (View row : rows) {
                if (row != null && row.getBackground() != null) {
                    Drawable bg = row.getBackground().mutate();
                    bg.setAlpha(drawableAlpha);
                    row.setBackground(bg);
                }
            }
        } catch (Throwable t) {
            // transparency is additive; chat must keep
            // working if a theme drawable refuses alpha
        }
    }

    public final Function0<Unit> getCloseListener() {
        return this.closeListener;
    }

    public final void setCloseListener(Function0<Unit> function0) {
        this.closeListener = function0;
    }

    public final Function0<Unit> getMoveToggleListener() {
        return this.moveToggleListener;
    }

    public final void setMoveToggleListener(Function0<Unit> function0) {
        this.moveToggleListener = function0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void _init_$lambda$0(ChatPanelView this$0, View it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.sendMessage();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void _init_$lambda$1(ChatPanelView this$0, View it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.scrollToBottom(true);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void _init_$lambda$2(ChatPanelView this$0, View it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Function0<Unit> function0 = this$0.closeListener;
        if (function0 != null) {
            function0.invoke();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void _init_$lambda$3(ChatPanelView this$0, View it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Function0<Unit> function0 = this$0.moveToggleListener;
        if (function0 != null) {
            function0.invoke();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final boolean _init_$lambda$4(ChatPanelView this$0, View view, int keyCode, KeyEvent keyEvent) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        if (keyEvent.getAction() == 0 && keyCode == 66) {
            this$0.sendMessage();
            return true;
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final boolean _init_$lambda$5(ChatPanelView this$0, TextView textView, int actionId, KeyEvent keyEvent) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        if (actionId == 4) {
            this$0.sendMessage();
            return true;
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final Runnable getUpdateVisibleRangeRunnable() {
        return (Runnable) this.updateVisibleRangeRunnable.getValue();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final Runnable getScrollToBottomRunnable() {
        return (Runnable) this.scrollToBottomRunnable.getValue();
    }

    public final void setUserManager(UserManager userManager) {
        this.userManager = userManager;
    }

    public final void setAtTop(boolean atTop) {
        this.binding.chatPanelMove.setImageResource(atTop ? R.drawable.icon_material_arrow_down : R.drawable.icon_material_arrow_up);
        this.binding.chatPanelMove.setContentDescription(getContext().getString(atTop ? R.string.description_chat_panel_move_bottom : R.string.description_chat_panel_move_top));
    }

    public final void showPanel() {
        UserManager manager = this.userManager;
        if (manager == null) {
            return;
        }
        saveDraft996(this.activeChatterID);
        if (this.lastChatterID996 != null
                && this.lastChatterID996.getChatterType()
                        != ChatterID.ChatterType.Local) {
            this.pendingRestore996 = this.lastChatterID996;
        }
        setVisibility(0);
        /* BUILD 9.48: chat font size for the panel input;
         * rows rebind through selectChatter below and tab
         * titles are scaled in makeTabView. */
        GlobalOptions.applyChatFontScale(this.binding.chatPanelInput,
                16.0f,
                GlobalOptions.INSTANCE.getInstance().getChatFontScale());
        this.tabChatters.clear();
        this.tabTitles.clear();
        this.tabUnread.clear();
        ChatterID.ChatterIDLocal local = ChatterID.INSTANCE.getLocalChatterID(manager.getUserID());
        this.tabChatters.add(local);
        HashMap<ChatterID, String> map = this.tabTitles;
        String string = getContext().getString(R.string.description_chat);
        Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
        map.put(local, string);
        this.activeChatterID = null;
        selectChatter(local);
        rebuildTabs();
        if (this.localUnreadSubscription == null) {
            /* Local chat is not in the Active list; its unread
             * count comes from the same pool the contacts
             * list uses for its local row. */
            final ChatterID localId = local;
            this.localUnreadSubscription = manager.getChatterList()
                    .getActiveChattersManager().getUnreadCounts()
                    .subscribe(localId,
                            UIThreadExecutor.INSTANCE.getInstance(),
                            new Subscription.OnData() {
                                @Override
                                public final void onData(Object obj) {
                                    UnreadMessageInfo info =
                                            (UnreadMessageInfo) obj;
                                    ChatPanelView.this.tabUnread.put(
                                            localId, Integer.valueOf(
                                                    info != null
                                                            ? info.getUnreadCount()
                                                            : 0));
                                    ChatPanelView.this.refreshTabStyles();
                                    ChatPanelView.this.updateUnreadFlash();
                                }
                            });
        }
        if (this.activeChattersSubscription == null) {
            this.activeChattersSubscription = manager.getChatterList().getChatterList().subscribe(ChatterListType.Active, UIThreadExecutor.INSTANCE.getInstance(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.ui.render.ChatPanelView$$ExternalSyntheticLambda0
                @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
                public final void onData(Object obj) {
                    ChatPanelView.showPanel$lambda$6(ChatPanelView.this, (ImmutableList) obj);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void showPanel$lambda$6(ChatPanelView this$0, ImmutableList data) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(data, "data");
        this$0.onActiveChatters(data);
    }

    public final void hidePanel() {
        saveDraft996(this.activeChatterID);
        if (this.activeChatterID != null) {
            this.lastChatterID996 = this.activeChatterID;
        }
        this.pendingRestore996 = null;
        restoreDraft996(null);
        UserManager userManager;
        ChatterList chatterList;
        ActiveChattersManager activeChattersManager;
        setTypingNotify(false);
        ChatRecyclerAdapter chatRecyclerAdapter = this.adapter;
        if (chatRecyclerAdapter != null) {
            chatRecyclerAdapter.stopLoading();
        }
        this.adapter = null;
        this.binding.chatPanelLog.setAdapter(null);
        ChatterID active = this.activeChatterID;
        if (active != null && (userManager = this.userManager) != null && (chatterList = userManager.getChatterList()) != null && (activeChattersManager = chatterList.getActiveChattersManager()) != null) {
            activeChattersManager.removeDisplayedChatter(active);
        }
        this.activeChatterID = null;
        Subscription<ChatterListType, ImmutableList<ChatterDisplayData>> subscription = this.activeChattersSubscription;
        if (subscription != null) {
            subscription.unsubscribe();
        }
        this.activeChattersSubscription = null;
        Subscription<ChatterID, UnreadMessageInfo> localSub =
                this.localUnreadSubscription;
        if (localSub != null) {
            localSub.unsubscribe();
        }
        this.localUnreadSubscription = null;
        stopUnreadFlash();
        this.tabChatters.clear();
        this.tabTitles.clear();
        this.tabUnread.clear();
        this.binding.chatPanelTabs.removeAllTabs();
        setVisibility(8);
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onDetachedFromWindow() {
        saveDraft996(this.activeChatterID);
        if (this.activeChatterID != null) {
            this.lastChatterID996 = this.activeChatterID;
        }
        setTypingNotify(false);
        ChatRecyclerAdapter chatRecyclerAdapter = this.adapter;
        if (chatRecyclerAdapter != null) {
            chatRecyclerAdapter.stopLoading();
        }
        this.adapter = null;
        Subscription<ChatterListType, ImmutableList<ChatterDisplayData>> subscription = this.activeChattersSubscription;
        if (subscription != null) {
            subscription.unsubscribe();
        }
        this.activeChattersSubscription = null;
        Subscription<ChatterID, UnreadMessageInfo> localSub2 =
                this.localUnreadSubscription;
        if (localSub2 != null) {
            localSub2.unsubscribe();
        }
        this.localUnreadSubscription = null;
        stopUnreadFlash();
        super.onDetachedFromWindow();
    }

    private final void onActiveChatters(ImmutableList<ChatterDisplayData> list) {
        ChatterID local;
        if (getVisibility() != 0) {
            return;
        }
        boolean unreadChanged = false;
        ArrayList<ChatterID> desired = new ArrayList();
        HashMap titles = new HashMap();
        UnmodifiableIterator<ChatterDisplayData> it = list.iterator();
        while (it.hasNext()) {
            ChatterDisplayData data = it.next();
            ChatterID chatterID = data.getChatterID();
            Integer prevUnread = this.tabUnread.put(chatterID,
                    Integer.valueOf(data.getUnreadCount()));
            if (prevUnread == null
                    || prevUnread.intValue() != data.getUnreadCount()) {
                unreadChanged = true;
            }
            if (chatterID.getChatterType() != ChatterID.ChatterType.Local) {
                desired.add(chatterID);
                HashMap map = titles;
                String string = data.displayName;
                if (string == null) {
                    string = getContext().getString(R.string.name_loading_title);
                    Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
                }
                map.put(chatterID, string);
            }
        }
        boolean changed = false;
        Iterator<ChatterID> it2 = this.tabChatters.iterator();
        Intrinsics.checkNotNullExpressionValue(it2, "iterator(...)");
        while (it2.hasNext()) {
            ChatterID next = it2.next();
            Intrinsics.checkNotNullExpressionValue(next, "next(...)");
            ChatterID existing = next;
            if (existing.getChatterType() != ChatterID.ChatterType.Local && !desired.contains(existing)) {
                it2.remove();
                this.tabTitles.remove(existing);
                changed = true;
            }
        }
        for (ChatterID chatterID2 : desired) {
            if (!this.tabChatters.contains(chatterID2)) {
                this.tabChatters.add(chatterID2);
                changed = true;
            }
            String newTitle = (String) titles.get(chatterID2);
            if (newTitle != null && !Intrinsics.areEqual(this.tabTitles.get(chatterID2), newTitle)) {
                HashMap<ChatterID, String> map2 = this.tabTitles;
                Intrinsics.checkNotNull(chatterID2);
                map2.put(chatterID2, newTitle);
                changed = true;
            }
        }
        if (this.pendingRestore996 != null) {
            ChatterID pending = this.pendingRestore996;
            this.pendingRestore996 = null;
            if (this.tabChatters.contains(pending)) {
                selectChatter(pending);
                rebuildTabs();
                updateInputHint();
                updateUnreadFlash();
                return;
            }
        }
        if (!changed) {
            if (unreadChanged) {
                refreshTabStyles();
                updateUnreadFlash();
            }
            return;
        }
        if (this.activeChatterID != null && !CollectionsKt.contains(this.tabChatters, this.activeChatterID) && (local = (ChatterID) CollectionsKt.firstOrNull((List) this.tabChatters)) != null) {
            selectChatter(local);
        }
        rebuildTabs();
        updateInputHint();
        updateUnreadFlash();
    }

    private final void rebuildTabs() {
        this.rebuildingTabs = true;
        TabLayout chatPanelTabs = this.binding.chatPanelTabs;
        Intrinsics.checkNotNullExpressionValue(chatPanelTabs, "chatPanelTabs");
        chatPanelTabs.removeAllTabs();
        for (ChatterID chatterID : this.tabChatters) {
            TabLayout.Tab tab = chatPanelTabs.newTab();
            Intrinsics.checkNotNullExpressionValue(tab, "newTab(...)");
            tab.setTag(chatterID);
            Intrinsics.checkNotNull(chatterID);
            tab.setCustomView(makeTabView(chatterID));
            chatPanelTabs.addTab(tab, Intrinsics.areEqual(chatterID, this.activeChatterID));
        }
        this.rebuildingTabs = false;
        refreshTabStyles();
    }

    private final View makeTabView(final ChatterID chatterID) {
        boolean isLocal = chatterID.getChatterType() == ChatterID.ChatterType.Local;
        LinearLayout container = new LinearLayout(getContext());
        container.setOrientation(0);
        container.setGravity(16);
        container.setPadding(dp(12), 0, dp(isLocal ? 12 : 4), 0);
        TextView title = new TextView(getContext());
        title.setId(R.id.chat_panel_tab_title);
        GlobalOptions.applyChatFontScale(title, 14.0f,
                GlobalOptions.INSTANCE.getInstance().getChatFontScale());
        title.setText(this.tabTitles.get(chatterID));
        title.setSingleLine(true);
        title.setEllipsize(TextUtils.TruncateAt.END);
        title.setMaxWidth(dp(150));
        container.addView(title);
        if (!isLocal) {
            ImageButton close = new ImageButton(getContext());
            close.setId(R.id.chat_panel_tab_close);
            close.setImageResource(R.drawable.icon_material_close);
            close.setBackgroundResource(0);
            close.setPadding(dp(6), dp(6), dp(6), dp(6));
            close.setContentDescription(getContext().getString(R.string.description_close_conversation));
            int size = dp(30);
            close.setLayoutParams(new LinearLayout.LayoutParams(size, size));
            close.setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.render.ChatPanelView$$ExternalSyntheticLambda1
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    ChatPanelView.makeTabView$lambda$7(ChatPanelView.this, chatterID, view);
                }
            });
            container.addView(close);
        }
        return container;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void makeTabView$lambda$7(ChatPanelView this$0, ChatterID chatterID, View it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(chatterID, "$chatterID");
        this$0.closeConversation(chatterID);
    }

    /* BUILD 9.49: tab styles + new-message flash. An
     * unselected tab with unread messages flashes a
     * rounded accent-shade background (theme colorAccent)
     * with bold on-primary text, alternating with the
     * normal dim style every 600 ms (updateUnreadFlash);
     * selecting the tab clears it. */
    public final void refreshTabStyles() {
        TabLayout chatPanelTabs = this.binding.chatPanelTabs;
        Intrinsics.checkNotNullExpressionValue(chatPanelTabs, "chatPanelTabs");
        int base = resolveLabelColor();
        int dim = Color.argb(150, Color.red(base), Color.green(base), Color.blue(base));
        int accent = resolveThemeColor(R.attr.colorAccent, base);
        int onAccent = resolveThemeColor(R.attr.onPrimaryColor, base);
        int i = 0;
        int tabCount = chatPanelTabs.getTabCount();
        while (i < tabCount) {
            TabLayout.Tab tab = chatPanelTabs.getTabAt(i);
            if (tab != null) {
                View customView = tab.getCustomView();
                TextView title = customView != null ? (TextView) customView.findViewById(R.id.chat_panel_tab_title) : null;
                Object tag = tab.getTag();
                Integer unread = tag instanceof ChatterID
                        ? this.tabUnread.get((ChatterID) tag) : null;
                boolean hasUnread = unread != null
                        && unread.intValue() > 0
                        && i != chatPanelTabs.getSelectedTabPosition();
                if (customView != null) {
                    if (hasUnread && this.unreadFlashPhase) {
                        GradientDrawable bg = new GradientDrawable();
                        bg.setShape(GradientDrawable.RECTANGLE);
                        bg.setCornerRadius(dp(8));
                        bg.setColor(accent);
                        customView.setBackground(bg);
                    } else {
                        customView.setBackground(null);
                    }
                }
                if (title != null) {
                    title.setTypeface(null, hasUnread
                            ? Typeface.BOLD : Typeface.NORMAL);
                    title.setTextColor(hasUnread && this.unreadFlashPhase
                            ? onAccent
                            : (i == chatPanelTabs.getSelectedTabPosition()
                                    ? base : dim));
                }
            }
            i++;
        }
    }

    private final boolean hasUnreadUnselectedTab() {
        for (ChatterID id : this.tabChatters) {
            Integer unread = this.tabUnread.get(id);
            if (unread != null && unread.intValue() > 0
                    && !Intrinsics.areEqual(id, this.activeChatterID)) {
                return true;
            }
        }
        return false;
    }

    private final void updateUnreadFlash() {
        if (hasUnreadUnselectedTab() && getVisibility() == 0) {
            if (!this.unreadFlashPosted) {
                this.unreadFlashPosted = true;
                this.unreadFlashPhase = true;
                refreshTabStyles();
                this.mHandler.postDelayed(this.unreadFlashRunnable, 600L);
            }
        } else {
            stopUnreadFlash();
            refreshTabStyles();
        }
    }

    private final void stopUnreadFlash() {
        this.mHandler.removeCallbacks(this.unreadFlashRunnable);
        this.unreadFlashPosted = false;
        this.unreadFlashPhase = false;
    }

    private final int resolveThemeColor(int attr, int fallback) {
        TypedValue value = new TypedValue();
        if (getContext().getTheme().resolveAttribute(attr, value, true)) {
            if (value.resourceId != 0) {
                return ContextCompat.getColor(getContext(), value.resourceId);
            }
            return value.data;
        }
        return fallback;
    }

    private final int resolveLabelColor() {
        TypedValue value = new TypedValue();
        if (getContext().getTheme().resolveAttribute(R.attr.controlLabelColor, value, true)) {
            if (value.resourceId != 0) {
                return ContextCompat.getColor(getContext(), value.resourceId);
            }
            return value.data;
        }
        return -1;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void selectChatter(ChatterID chatterID) {
        if (Intrinsics.areEqual(chatterID, this.activeChatterID) && this.adapter != null) {
            return;
        }
        if (this.pendingRestore996 != null
                && !Intrinsics.areEqual(chatterID,
                        this.pendingRestore996)) {
            this.pendingRestore996 = null;
        }
        if (!Intrinsics.areEqual(chatterID,
                this.activeChatterID)) {
            saveDraft996(this.activeChatterID);
        }
        setTypingNotify(false);
        ChatRecyclerAdapter chatRecyclerAdapter = this.adapter;
        if (chatRecyclerAdapter != null) {
            chatRecyclerAdapter.stopLoading();
        }
        this.adapter = null;
        ChatterID previous = this.activeChatterID;
        UserManager manager = this.userManager;
        if (previous != null && manager != null) {
            manager.getChatterList().getActiveChattersManager().removeDisplayedChatter(previous);
        }
        this.activeChatterID = chatterID;
        this.tabUnread.put(chatterID, Integer.valueOf(0));
        this.scrollToBottomNeeded = false;
        this.hasMoreItems = false;
        this.binding.chatPanelScrollBottom.setVisibility(8);
        if (manager == null) {
            this.binding.chatPanelLog.setAdapter(null);
        } else {
            Context context = getContext();
            Intrinsics.checkNotNullExpressionValue(context, "getContext(...)");
            ChatRecyclerAdapter newAdapter = new ChatRecyclerAdapter(context, manager, chatterID);
            this.adapter = newAdapter;
            this.binding.chatPanelLog.setAdapter(newAdapter);
            newAdapter.startLoading(this);
            manager.getChatterList().getActiveChattersManager().addDisplayedChatter(chatterID);
        }
        this.binding.chatPanelTyping.setChatterID(chatterID);
        /* BUILD 9.171 */
        try {
            if (this.typingLabel9171 != null) {
                this.typingLabel9171.setChatterID(
                        chatterID);
            }
        } catch (Throwable ignored) {
        }
        restoreDraft996(chatterID);
        updateInputHint();
        updateVisibleRange();
        refreshTabStyles();
        updateUnreadFlash();
    }

    private final void closeConversation(ChatterID chatterID) {
        UserManager manager;
        ChatterID local;
        if (chatterID.getChatterType() == ChatterID.ChatterType.Local || (manager = this.userManager) == null) {
            return;
        }
        this.drafts996.remove(chatterID);
        if (Intrinsics.areEqual(this.lastChatterID996,
                chatterID)) {
            this.lastChatterID996 = null;
        }
        if (Intrinsics.areEqual(this.pendingRestore996,
                chatterID)) {
            this.pendingRestore996 = null;
        }
        if (Intrinsics.areEqual(this.activeChatterID,
                chatterID)) {
            restoreDraft996(null);
        }
        manager.getChatterList().getActiveChattersManager().markChatterInactive(chatterID, false);
        if (this.tabChatters.remove(chatterID)) {
            this.tabTitles.remove(chatterID);
            this.tabUnread.remove(chatterID);
            if (Intrinsics.areEqual(this.activeChatterID, chatterID) && (local = (ChatterID) CollectionsKt.firstOrNull((List) this.tabChatters)) != null) {
                selectChatter(local);
            }
            rebuildTabs();
        }
    }

    private final void updateInputHint() {
        String name;
        String hint;
        ChatterID chatterID = this.activeChatterID;
        if (chatterID == null) {
            name = null;
        } else {
            name = chatterID.getChatterType() == ChatterID.ChatterType.Local ? "local chat" : this.tabTitles.get(chatterID);
        }
        if (name != null) {
            hint = getContext().getString(R.string.chat_hint_message_format, name);
        } else {
            hint = getContext().getString(R.string.default_chat_hint_message);
        }
        Intrinsics.checkNotNull(hint);
        this.binding.chatPanelInput.setHint(hint);
        this.binding.chatPanelInput.setContentDescription(hint);
    }

    private final void sendMessage() {
        UserManager manager;
        SLAgentCircuit circuit;
        setTypingNotify(false);
        ChatterID chatterID = this.activeChatterID;
        if (chatterID == null) {
            return;
        }
        String text = this.binding.chatPanelInput.getText().toString();
        if ((text.length() == 0) || (manager = this.userManager) == null || (circuit = manager.getActiveAgentCircuit()) == null) {
            return;
        }
        circuit.SendChatMessage(chatterID, text);
        this.drafts996.remove(chatterID);
        this.binding.chatPanelInput.setText("");
        scrollToBottom(false);
    }

    private final boolean sendTypingNotify(ChatterID chatterID, boolean start) {
        UserManager manager;
        SLAgentCircuit circuit;
        /* BUILD 9.171: nearby-chat typing now
         * notifies (start/stop + typing animation);
         * group/conference typing is not routed by
         * the current protocol handling and stays
         * unsent rather than faked. */
        if (chatterID instanceof ChatterID.ChatterIDLocal) {
            try {
                UserManager localManager =
                        ((ChatterID.ChatterIDLocal)
                                chatterID).getUserManager();
                SLAgentCircuit localCircuit =
                        localManager == null ? null
                                : localManager
                                        .getActiveAgentCircuit();
                if (localCircuit == null) {
                    return false;
                }
                localCircuit.sendLocalTypingNotify9171(
                        start);
                return true;
            } catch (Throwable t) {
                return false;
            }
        }
        if (!(chatterID instanceof ChatterID.ChatterIDUser) || (manager = ((ChatterID.ChatterIDUser) chatterID).getUserManager()) == null || (circuit = manager.getActiveAgentCircuit()) == null) {
            return false;
        }
        circuit.sendTypingNotify(((ChatterID.ChatterIDUser) chatterID).getUuid(), start);
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void setTypingNotify(boolean typingNotify) {
        if (!typingNotify) {
            ChatterID notified = this.typingNotifiedChatter;
            if (notified != null) {
                sendTypingNotify(notified, false);
                this.typingNotifiedChatter = null;
                return;
            }
            return;
        }
        long now = System.currentTimeMillis();
        if (this.typingNotifiedChatter != null && Intrinsics.areEqual(this.typingNotifiedChatter, this.activeChatterID)) {
            if (now < this.lastTypingEventSent + TYPING_TIMEOUT_MS) {
                return;
            }
            this.lastTypingEventSent = now;
            sendTypingNotify(this.typingNotifiedChatter, true);
            return;
        }
        ChatterID notified2 = this.typingNotifiedChatter;
        if (notified2 != null) {
            sendTypingNotify(notified2, false);
            this.typingNotifiedChatter = null;
        }
        if (sendTypingNotify(this.activeChatterID, true)) {
            this.typingNotifiedChatter = this.activeChatterID;
            this.lastTypingEventSent = now;
        }
    }

    private final void scrollToBottom(boolean force) {
        if (this.adapter == null || this.scrollToBottomRunnablePosted) {
            return;
        }
        boolean z = true;
        this.scrollToBottomNeeded = true;
        this.scrollToBottomRunnablePosted = true;
        if (!this.scrollToBottomForceDown && !force) {
            z = false;
        }
        this.scrollToBottomForceDown = z;
        this.mHandler.post(getScrollToBottomRunnable());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void updateVisibleRange() {
        if (this.adapter == null || this.layoutManager == null || this.updateRunnablePosted) {
            return;
        }
        this.updateRunnablePosted = true;
        this.mHandler.post(getUpdateVisibleRangeRunnable());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void updateHasMoreItems() {
        ChatLayoutManager lm = this.layoutManager;
        ChatRecyclerAdapter currentAdapter = this.adapter;
        boolean more = false;
        if (lm != null && currentAdapter != null) {
            int itemCount = currentAdapter.getItemCount();
            int lastVisible = lm.findLastVisibleItemPosition();
            if (this.scrollToBottomNeeded) {
                lastVisible = itemCount - 1;
            }
            boolean zHasMoreItemsAtBottom = true;
            if (itemCount > 1 && lastVisible != -1) {
                if (lastVisible >= itemCount - 2) {
                    zHasMoreItemsAtBottom = currentAdapter.hasMoreItemsAtBottom();
                }
                more = zHasMoreItemsAtBottom;
            }
        }
        this.hasMoreItems = more;
        this.binding.chatPanelScrollBottom.setVisibility(more ? 0 : 8);
    }

    @Override // com.lumiyaviewer.lumiya.ui.chat.ChatRecyclerAdapter.OnAdapterDataChanged
    public void onAdapterDataAddedAtEnd() {
        ChatLayoutManager lm = this.layoutManager;
        if (lm != null) {
            if (!this.hasMoreItems || lm.isSmoothScrolling() || this.scrollToBottomNeeded) {
                scrollToBottom(false);
            }
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.chat.ChatRecyclerAdapter.OnAdapterDataChanged
    public void onAdapterDataChanged() {
        updateVisibleRange();
    }

    @Override // com.lumiyaviewer.lumiya.ui.chat.ChatRecyclerAdapter.OnAdapterDataChanged
    public void onAdapterDataReloaded() {
        this.scrollToBottomNeeded = false;
        updateVisibleRange();
    }

    private final int dp(int value) {
        return (int) TypedValue.applyDimension(1, value, getResources().getDisplayMetrics());
    }
}
