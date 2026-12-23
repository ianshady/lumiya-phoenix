package com.lumiyaviewer.lumiya.ui.render;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.content.Context;
import android.os.Handler;
import android.os.SystemClock;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.google.common.base.Strings;
import com.lumiyaviewer.lumiya.GlobalOptions;
import com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent;
import com.lumiyaviewer.lumiya.slproto.users.manager.ActiveChattersManager;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: FadingTextViewLog.kt */
/* JADX INFO: loaded from: classes16.dex */
@Metadata(d1 = {"\u0000T\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010%\n\u0002\u0010\t\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\b\u0000\u0018\u0000 \u001c2\u00020\u0001:\u0001\u001cB/\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\b\u0010\u0006\u001a\u0004\u0018\u00010\u0007\u0012\u0006\u0010\b\u001a\u00020\t\u0012\u0006\u0010\n\u001a\u00020\t¢\u0006\u0002\u0010\u000bJ\u0006\u0010\u0016\u001a\u00020\u0017J\u000e\u0010\u0018\u001a\u00020\u00172\u0006\u0010\u0019\u001a\u00020\u001aJ\u0006\u0010\u001b\u001a\u00020\u0017R\u000e\u0010\f\u001a\u00020\rX\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u000e\u001a\u000e\u0012\u0004\u0012\u00020\u0010\u0012\u0004\u0012\u00020\u00110\u000fX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0006\u001a\u0004\u0018\u00010\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\tX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\tX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0012\u001a\u00020\u0013X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0014\u001a\u00020\u0015X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u001d"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/render/FadingTextViewLog;", "", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "context", "Landroid/content/Context;", "chatsOverlayLayout", "Landroid/widget/LinearLayout;", "logTextColor", "", "logBackgroundColor", "(Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;Landroid/content/Context;Landroid/widget/LinearLayout;II)V", "RemoveStaleChatsTask", "Ljava/lang/Runnable;", "chatEventOverlays", "", "", "Lcom/lumiyaviewer/lumiya/ui/render/ChatEventOverlay;", "mHandler", "Landroid/os/Handler;", "removeStaleChatsPosted", "", "clearChatEvents", "", "handleChatEvent", "chatMessageEvent", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/ActiveChattersManager$ChatMessageEvent;", "postRemovingStaleChats", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class FadingTextViewLog {
    private static final long STALE_CHAT_TIMEOUT = 5000;
    private final Runnable RemoveStaleChatsTask;
    private final Map<Long, ChatEventOverlay> chatEventOverlays;
    private final LinearLayout chatsOverlayLayout;
    private final Context context;
    private final int logBackgroundColor;
    private final int logTextColor;
    private final Handler mHandler;
    private boolean removeStaleChatsPosted;
    /* BUILD 9.108: one bubble per message (see ChatBubbleDedup). */
    private final ChatBubbleDedup bubbleDedup = new ChatBubbleDedup();
    private final UserManager userManager;

    public FadingTextViewLog(UserManager userManager, Context context, LinearLayout chatsOverlayLayout, int logTextColor, int logBackgroundColor) {
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        Intrinsics.checkNotNullParameter(context, "context");
        this.userManager = userManager;
        this.context = context;
        this.chatsOverlayLayout = chatsOverlayLayout;
        this.logTextColor = logTextColor;
        this.logBackgroundColor = logBackgroundColor;
        this.mHandler = new Handler();
        this.chatEventOverlays = new LinkedHashMap();
        this.RemoveStaleChatsTask = new Runnable() { // from class: com.lumiyaviewer.lumiya.ui.render.FadingTextViewLog$RemoveStaleChatsTask$1
            @Override // java.lang.Runnable
            public void run() {
                FadingTextViewLog.this.removeStaleChatsPosted = false;
                final LinearLayout layout = FadingTextViewLog.this.chatsOverlayLayout;
                if (layout != null) {
                    long uptimeMillis = SystemClock.uptimeMillis();
                    Iterator it = FadingTextViewLog.this.chatEventOverlays.entrySet().iterator();
                    while (it.hasNext()) {
                        Map.Entry entry = (Map.Entry) it.next();
                        if (uptimeMillis < ((ChatEventOverlay) entry.getValue()).timestamp + 5000) {
                            break;
                        }
                        final TextView textView = ((ChatEventOverlay) entry.getValue()).textView;
                        textView.animate().alpha(0.0f).setDuration(1000L).setListener(new AnimatorListenerAdapter() { // from class: com.lumiyaviewer.lumiya.ui.render.FadingTextViewLog$RemoveStaleChatsTask$1$run$1
                            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                            public void onAnimationEnd(Animator animator) {
                                Intrinsics.checkNotNullParameter(animator, "animator");
                                layout.removeView(textView);
                            }
                        }).start();
                        it.remove();
                    }
                }
                FadingTextViewLog.this.postRemovingStaleChats();
            }
        };
    }

    public final void clearChatEvents() {
        LinearLayout linearLayout = this.chatsOverlayLayout;
        if (linearLayout != null) {
            linearLayout.removeAllViews();
        }
        this.chatEventOverlays.clear();
    }

    public final void handleChatEvent(ActiveChattersManager.ChatMessageEvent chatMessageEvent) {
        Intrinsics.checkNotNullParameter(chatMessageEvent, "chatMessageEvent");
        if (chatMessageEvent.getIsGroup() && !GlobalOptions.INSTANCE.getInstance().getShowGroupChatBubbles()) {
            return;
        }
        TextView textView = null;
        SLChatEvent loadFromDatabaseObject = SLChatEvent.INSTANCE.loadFromDatabaseObject(chatMessageEvent.getChatMessage(), this.userManager.getUserID());
        if (loadFromDatabaseObject != null) {
            CharSequence plainTextMessage = loadFromDatabaseObject.getPlainTextMessage(this.context, this.userManager, false);
            String charSequence = plainTextMessage.toString();
            if (Strings.isNullOrEmpty(charSequence)) {
                return;
            }
            // BUILD 9.104: keep the linkified spans (agent SLURLs
            // render as names, tappable to profile) instead of
            // flattening to a raw-URL string.
            CharSequence str;
            if (chatMessageEvent.getIsPrivate()) {
                android.text.SpannableStringBuilder sb = new android.text.SpannableStringBuilder("[IM] ");
                sb.append(plainTextMessage);
                str = sb;
            } else {
                str = plainTextMessage;
            }
            if (chatMessageEvent.getIsNewMessage()) {
                /* BUILD 9.108: duplicate delivery (same row ID, or
                 * same sender+text inside the window from a second
                 * DB row) shows one bubble; an already-shown ID
                 * reuses its overlay instead of orphaning it. */
                com.lumiyaviewer.lumiya.dao.ChatMessage cm =
                        chatMessageEvent.getChatMessage();
                long msgId = cm.getId() != null
                        ? cm.getId().longValue() : -1L;
                String sender = cm.getSenderUUID() != null
                        ? cm.getSenderUUID().toString()
                        : String.valueOf(cm.getSenderName());
                ChatEventOverlay existing =
                        this.chatEventOverlays.get(msgId);
                if (existing != null) {
                    textView = existing.textView;
                } else if (!this.bubbleDedup.tryAcquire(msgId,
                        sender, charSequence,
                        SystemClock.uptimeMillis())) {
                    return;
                }
                if (textView == null) {
                DisplayMetrics displayMetrics = this.context.getResources().getDisplayMetrics();
                int applyDimension = (int) TypedValue.applyDimension(1, 10.0f, displayMetrics);
                int applyDimension2 = (int) TypedValue.applyDimension(1, 5.0f, displayMetrics);
                int applyDimension3 = (int) TypedValue.applyDimension(1, 10.0f, displayMetrics);
                int applyDimension4 = (int) TypedValue.applyDimension(1, 5.0f, displayMetrics);
                LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
                layoutParams.setMargins(applyDimension, applyDimension2, applyDimension, applyDimension2);
                textView = new TextView(this.context);
                textView.setBackgroundColor(this.logBackgroundColor);
                textView.setTextColor(this.logTextColor);
                /* BUILD 9.48: chat-over-3D follows the chat
                 * font size setting (14sp base). */
                GlobalOptions.applyChatFontScale(textView, 14.0f,
                        GlobalOptions.INSTANCE.getInstance().getChatFontScale());
                textView.setLayoutParams(layoutParams);
                textView.setPadding(applyDimension3, applyDimension4, applyDimension3, applyDimension4);
                LinearLayout linearLayout = this.chatsOverlayLayout;
                if (linearLayout != null) {
                    linearLayout.addView(textView);
                }
                this.chatEventOverlays.put(chatMessageEvent.getChatMessage().getId(), new ChatEventOverlay(SystemClock.uptimeMillis(), textView));
                postRemovingStaleChats();
                }
            } else {
                ChatEventOverlay chatEventOverlay = this.chatEventOverlays.get(chatMessageEvent.getChatMessage().getId());
                if (chatEventOverlay != null) {
                    textView = chatEventOverlay.textView;
                }
            }
            if (textView != null) {
                boolean hasLinks = str instanceof android.text.Spanned
                        && ((android.text.Spanned) str).getSpans(0, str.length(),
                                android.text.style.ClickableSpan.class).length > 0;
                textView.setMovementMethod(hasLinks
                        ? com.lumiyaviewer.lumiya.ui.chat.SLURLLinkifier.INSTANCE.getMovementMethod()
                        : null);
                textView.setText(str, TextView.BufferType.SPANNABLE);
            }
        }
    }

    public final void postRemovingStaleChats() {
        if (this.removeStaleChatsPosted) {
            return;
        }
        Iterator<Map.Entry<Long, ChatEventOverlay>> it = this.chatEventOverlays.entrySet().iterator();
        if (!it.hasNext()) {
            return;
        }
        Map.Entry<Long, ChatEventOverlay> next = it.next();
        this.removeStaleChatsPosted = true;
        this.mHandler.postAtTime(this.RemoveStaleChatsTask, next.getValue().timestamp + STALE_CHAT_TIMEOUT);
    }
}
