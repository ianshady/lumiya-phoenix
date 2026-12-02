package com.lumiyaviewer.lumiya.slproto.chat.generic;

import android.animation.Animator;
import android.animation.AnimatorInflater;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Context;
import android.util.TypedValue;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ChatYesNoEventViewHolder.kt */
/* JADX INFO: loaded from: classes20.dex */
@Metadata(d1 = {"\u0000V\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\b\n\u0002\b\u0004\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0006\b\u0016\u0018\u00002\u00020\u00012\u00020\u0002B\u0019\u0012\u0006\u0010\u0003\u001a\u00020\u0004\u0012\n\u0010\u0005\u001a\u0006\u0012\u0002\b\u00030\u0006¢\u0006\u0002\u0010\u0007J\b\u0010!\u001a\u00020\"H\u0002J\u0006\u0010#\u001a\u00020\"J\u0006\u0010$\u001a\u00020\"J\u0010\u0010%\u001a\u00020\"2\u0006\u0010\u0003\u001a\u00020\u0004H\u0016J\u000e\u0010&\u001a\u00020\"2\u0006\u0010'\u001a\u00020 R\u0013\u0010\b\u001a\u0004\u0018\u00010\t¢\u0006\b\n\u0000\u001a\u0004\b\n\u0010\u000bR\u000e\u0010\f\u001a\u00020\rX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\rX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\rX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\rX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0011\u001a\u00020\u0012X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0013\u001a\u0004\u0018\u00010\u0014X\u0082\u000e¢\u0006\u0002\n\u0000R\u0013\u0010\u0015\u001a\u0004\u0018\u00010\u0016¢\u0006\b\n\u0000\u001a\u0004\b\u0017\u0010\u0018R\u0013\u0010\u0019\u001a\u0004\u0018\u00010\u001a¢\u0006\b\n\u0000\u001a\u0004\b\u001b\u0010\u001cR\u0013\u0010\u001d\u001a\u0004\u0018\u00010\u0016¢\u0006\b\n\u0000\u001a\u0004\b\u001e\u0010\u0018R\u0010\u0010\u001f\u001a\u0004\u0018\u00010 X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006("}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/chat/generic/ChatYesNoEventViewHolder;", "Lcom/lumiyaviewer/lumiya/slproto/chat/generic/ChatEventViewHolder;", "Landroid/view/View$OnClickListener;", "view", "Landroid/view/View;", "adapter", "Landroidx/recyclerview/widget/RecyclerView$Adapter;", "(Landroid/view/View;Landroidx/recyclerview/widget/RecyclerView$Adapter;)V", "cardView", "Landroidx/cardview/widget/CardView;", "getCardView", "()Landroidx/cardview/widget/CardView;", "cardViewDefaultBackground", "", "cardViewDefaultText", "cardViewDisabledBackground", "cardViewDisabledText", "cardViewFaded", "", "fadeAnimatorSet", "Landroid/animation/AnimatorSet;", "noButton", "Landroid/widget/Button;", "getNoButton", "()Landroid/widget/Button;", "questionMsg", "Landroid/widget/TextView;", "getQuestionMsg", "()Landroid/widget/TextView;", "yesButton", "getYesButton", "yesNoEvent", "Lcom/lumiyaviewer/lumiya/slproto/chat/generic/SLChatYesNoEvent;", "fadeCardView", "", "makeCardViewDisabled", "makeCardViewEnabled", "onClick", "setEvent", "chatYesNoEvent", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class ChatYesNoEventViewHolder extends ChatEventViewHolder implements View.OnClickListener {
    private final CardView cardView;
    private int cardViewDefaultBackground;
    private int cardViewDefaultText;
    private int cardViewDisabledBackground;
    private int cardViewDisabledText;
    private boolean cardViewFaded;
    private AnimatorSet fadeAnimatorSet;
    private final Button noButton;
    private final TextView questionMsg;
    private final Button yesButton;
    private SLChatYesNoEvent yesNoEvent;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public ChatYesNoEventViewHolder(View view, RecyclerView.Adapter<?> adapter) {
        super(view, adapter);
        Intrinsics.checkNotNullParameter(view, "view");
        Intrinsics.checkNotNullParameter(adapter, "adapter");
        this.cardView = (CardView) view.findViewById(R.id.chatMessageCardView);
        this.noButton = (Button) view.findViewById(R.id.buttonYesNoDecline);
        this.questionMsg = (TextView) view.findViewById(R.id.yesNoMessageTextView);
        this.yesButton = (Button) view.findViewById(R.id.buttonYesNoAccept);
        TypedValue typedValue = new TypedValue();
        view.getContext().getTheme().resolveAttribute(R.attr.CardViewDefaultBackground, typedValue, true);
        this.cardViewDefaultBackground = typedValue.data;
        view.getContext().getTheme().resolveAttribute(R.attr.CardViewDefaultText, typedValue, true);
        this.cardViewDefaultText = typedValue.data;
        view.getContext().getTheme().resolveAttribute(R.attr.CardViewDisabledBackground, typedValue, true);
        this.cardViewDisabledBackground = typedValue.data;
        view.getContext().getTheme().resolveAttribute(R.attr.CardViewDisabledText, typedValue, true);
        this.cardViewDisabledText = typedValue.data;
        Button button = this.yesButton;
        if (button != null) {
            button.setOnClickListener(this);
        }
        Button button2 = this.noButton;
        if (button2 != null) {
            button2.setOnClickListener(this);
        }
    }

    public final CardView getCardView() {
        return this.cardView;
    }

    public final Button getNoButton() {
        return this.noButton;
    }

    public final TextView getQuestionMsg() {
        return this.questionMsg;
    }

    public final Button getYesButton() {
        return this.yesButton;
    }

    private final void fadeCardView() {
        if (this.cardViewFaded) {
            return;
        }
        if (this.fadeAnimatorSet == null) {
            CardView cardView = this.cardView;
            Intrinsics.checkNotNull(cardView);
            Animator animatorLoadAnimator = AnimatorInflater.loadAnimator(cardView.getContext(), R.animator.cardview_background_fade);
            Intrinsics.checkNotNull(animatorLoadAnimator, "null cannot be cast to non-null type android.animation.ObjectAnimator");
            ObjectAnimator objectAnimator = (ObjectAnimator) animatorLoadAnimator;
            CardView cardView2 = this.cardView;
            Intrinsics.checkNotNull(cardView2);
            Animator animatorLoadAnimator2 = AnimatorInflater.loadAnimator(cardView2.getContext(), R.animator.cardview_text_unfade);
            Intrinsics.checkNotNull(animatorLoadAnimator2, "null cannot be cast to non-null type android.animation.ObjectAnimator");
            ObjectAnimator objectAnimator2 = (ObjectAnimator) animatorLoadAnimator2;
            ObjectAnimator clone = objectAnimator2.clone();
            Intrinsics.checkNotNullExpressionValue(clone, "clone(...)");
            objectAnimator.setTarget(this.cardView);
            objectAnimator2.setTarget(getTextView());
            clone.setTarget(this.questionMsg);
            this.fadeAnimatorSet = new AnimatorSet();
            AnimatorSet animatorSet = this.fadeAnimatorSet;
            Intrinsics.checkNotNull(animatorSet);
            animatorSet.playTogether(objectAnimator, objectAnimator2, clone);
        }
        AnimatorSet animatorSet2 = this.fadeAnimatorSet;
        Intrinsics.checkNotNull(animatorSet2);
        animatorSet2.start();
        this.cardViewFaded = true;
    }

    public final void makeCardViewDisabled() {
        if (this.cardViewFaded) {
            return;
        }
        CardView cardView = this.cardView;
        Intrinsics.checkNotNull(cardView);
        cardView.setCardBackgroundColor(this.cardViewDisabledBackground);
        TextView textView = this.questionMsg;
        Intrinsics.checkNotNull(textView);
        textView.setTextColor(this.cardViewDisabledText);
        TextView textView2 = getTextView();
        Intrinsics.checkNotNull(textView2);
        textView2.setTextColor(this.cardViewDisabledText);
    }

    public final void makeCardViewEnabled() {
        AnimatorSet animatorSet;
        if (this.cardViewFaded) {
            this.cardViewFaded = false;
            if (this.fadeAnimatorSet != null && (animatorSet = this.fadeAnimatorSet) != null) {
                animatorSet.cancel();
            }
        }
        CardView cardView = this.cardView;
        Intrinsics.checkNotNull(cardView);
        cardView.setCardBackgroundColor(this.cardViewDefaultBackground);
        TextView textView = this.questionMsg;
        Intrinsics.checkNotNull(textView);
        textView.setTextColor(this.cardViewDefaultText);
        TextView textView2 = getTextView();
        Intrinsics.checkNotNull(textView2);
        textView2.setTextColor(this.cardViewDefaultText);
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        Intrinsics.checkNotNullParameter(view, "view");
        switch (view.getId()) {
            case R.id.buttonYesNoAccept /* com.lumiyaviewer.lumiya.R.id.buttonYesNoAccept */:
                if (this.yesNoEvent != null) {
                    SLChatYesNoEvent sLChatYesNoEvent = this.yesNoEvent;
                    Intrinsics.checkNotNull(sLChatYesNoEvent);
                    if (sLChatYesNoEvent.getEventState() == SLChatYesNoEvent.EventState.EventNew) {
                        fadeCardView();
                        SLChatYesNoEvent sLChatYesNoEvent2 = this.yesNoEvent;
                        Intrinsics.checkNotNull(sLChatYesNoEvent2);
                        Context context = view.getContext();
                        Intrinsics.checkNotNullExpressionValue(context, "getContext(...)");
                        UserManager.Companion companion = UserManager.INSTANCE;
                        SLChatYesNoEvent sLChatYesNoEvent3 = this.yesNoEvent;
                        Intrinsics.checkNotNull(sLChatYesNoEvent3);
                        UserManager userManager = companion.getUserManager(sLChatYesNoEvent3.getAgentUUIDField());
                        Intrinsics.checkNotNull(userManager);
                        sLChatYesNoEvent2.onYesAction(context, userManager);
                    }
                }
                break;
            case R.id.buttonYesNoDecline /* com.lumiyaviewer.lumiya.R.id.buttonYesNoDecline */:
                if (this.yesNoEvent != null) {
                    SLChatYesNoEvent sLChatYesNoEvent4 = this.yesNoEvent;
                    Intrinsics.checkNotNull(sLChatYesNoEvent4);
                    if (sLChatYesNoEvent4.getEventState() == SLChatYesNoEvent.EventState.EventNew) {
                        fadeCardView();
                        SLChatYesNoEvent sLChatYesNoEvent5 = this.yesNoEvent;
                        Intrinsics.checkNotNull(sLChatYesNoEvent5);
                        Context context2 = view.getContext();
                        Intrinsics.checkNotNullExpressionValue(context2, "getContext(...)");
                        UserManager.Companion companion2 = UserManager.INSTANCE;
                        SLChatYesNoEvent sLChatYesNoEvent6 = this.yesNoEvent;
                        Intrinsics.checkNotNull(sLChatYesNoEvent6);
                        UserManager userManager2 = companion2.getUserManager(sLChatYesNoEvent6.getAgentUUIDField());
                        Intrinsics.checkNotNull(userManager2);
                        sLChatYesNoEvent5.onNoAction(context2, userManager2);
                    }
                }
                break;
        }
    }

    public final void setEvent(SLChatYesNoEvent chatYesNoEvent) {
        Intrinsics.checkNotNullParameter(chatYesNoEvent, "chatYesNoEvent");
        this.yesNoEvent = chatYesNoEvent;
    }
}
