package com.lumiyaviewer.lumiya.ui.myava;

import android.content.Context;
import android.text.format.DateUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.lumiyaviewer.lumiya.dao.MoneyTransaction;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.ui.chat.ChatterPicView;
import com.lumiyaviewer.lumiya.ui.common.ChatterNameDisplayer;
import de.greenrobot.dao.query.LazyList;
import java.util.Calendar;
import java.util.Date;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: TransactionLogAdapter.kt */
/* JADX INFO: loaded from: classes9.dex */
@Metadata(d1 = {"\u0000P\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\t\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0006\b\u0016\u0018\u00002\f\u0012\b\u0012\u00060\u0002R\u00020\u00000\u0001:\u0002\u001e\u001fB!\u0012\u0006\u0010\u0003\u001a\u00020\u0004\u0012\b\u0010\u0005\u001a\u0004\u0018\u00010\u0006\u0012\b\u0010\u0007\u001a\u0004\u0018\u00010\b¢\u0006\u0002\u0010\tJ\b\u0010\u0010\u001a\u00020\u0011H\u0016J\u0010\u0010\u0012\u001a\u00020\u00132\u0006\u0010\u0014\u001a\u00020\u0011H\u0016J\u001c\u0010\u0015\u001a\u00020\u00162\n\u0010\u0017\u001a\u00060\u0002R\u00020\u00002\u0006\u0010\u0014\u001a\u00020\u0011H\u0016J\u001c\u0010\u0018\u001a\u00060\u0002R\u00020\u00002\u0006\u0010\u0019\u001a\u00020\u001a2\u0006\u0010\u0014\u001a\u00020\u0011H\u0016J\u0014\u0010\u001b\u001a\u00020\u00162\n\u0010\u0017\u001a\u00060\u0002R\u00020\u0000H\u0016J\u0018\u0010\u001c\u001a\u00020\u00162\u000e\u0010\u001d\u001a\n\u0012\u0004\u0012\u00020\r\u0018\u00010\fH\u0016R\u0010\u0010\n\u001a\u0004\u0018\u00010\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u0004¢\u0006\u0002\n\u0000R\u0016\u0010\u000b\u001a\n\u0012\u0004\u0012\u00020\r\u0018\u00010\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u000fX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0007\u001a\u0004\u0018\u00010\bX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006 "}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/myava/TransactionLogAdapter;", "Landroidx/recyclerview/widget/RecyclerView$Adapter;", "Lcom/lumiyaviewer/lumiya/ui/myava/TransactionLogAdapter$TransactionViewHolder;", "context", "Landroid/content/Context;", "uuid", "Ljava/util/UUID;", "onTransactionClickListener", "Lcom/lumiyaviewer/lumiya/ui/myava/TransactionLogAdapter$OnTransactionClickListener;", "(Landroid/content/Context;Ljava/util/UUID;Lcom/lumiyaviewer/lumiya/ui/myava/TransactionLogAdapter$OnTransactionClickListener;)V", "agentUUID", "data", "Lde/greenrobot/dao/query/LazyList;", "Lcom/lumiyaviewer/lumiya/dao/MoneyTransaction;", "inflater", "Landroid/view/LayoutInflater;", "getItemCount", "", "getItemId", "", "i", "onBindViewHolder", "", "transactionViewHolder", "onCreateViewHolder", "viewGroup", "Landroid/view/ViewGroup;", "onViewRecycled", "setData", "lazyList", "OnTransactionClickListener", "TransactionViewHolder", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class TransactionLogAdapter extends RecyclerView.Adapter<TransactionLogAdapter.TransactionViewHolder> {
    private final UUID agentUUID;
    private final Context context;
    private LazyList<MoneyTransaction> data;
    private final LayoutInflater inflater;
    private final OnTransactionClickListener onTransactionClickListener;

    /* JADX INFO: compiled from: TransactionLogAdapter.kt */
    @Metadata(d1 = {"\u0000\u0016\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\bf\u0018\u00002\u00020\u0001J\u0010\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u0005H&¨\u0006\u0006"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/myava/TransactionLogAdapter$OnTransactionClickListener;", "", "onTransactionClicked", "", "moneyTransaction", "Lcom/lumiyaviewer/lumiya/dao/MoneyTransaction;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public interface OnTransactionClickListener {
        void onTransactionClicked(MoneyTransaction moneyTransaction);
    }

    public TransactionLogAdapter(Context context, UUID uuid, OnTransactionClickListener onTransactionClickListener) {
        Intrinsics.checkNotNullParameter(context, "context");
        this.context = context;
        this.onTransactionClickListener = onTransactionClickListener;
        this.agentUUID = uuid;
        LayoutInflater layoutInflaterFrom = LayoutInflater.from(this.context);
        Intrinsics.checkNotNullExpressionValue(layoutInflaterFrom, "from(...)");
        this.inflater = layoutInflaterFrom;
        setHasStableIds(true);
    }

    /* JADX INFO: compiled from: TransactionLogAdapter.kt */
    @Metadata(d1 = {"\u0000D\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0007\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\u0002\n\u0002\b\u0003\b\u0086\u0004\u0018\u00002\u00020\u00012\u00020\u0002B\r\u0012\u0006\u0010\u0003\u001a\u00020\u0004¢\u0006\u0002\u0010\u0005J\u0010\u0010!\u001a\u00020\"2\u0006\u0010\u0013\u001a\u00020\u0014H\u0007J\u0010\u0010#\u001a\u00020\"2\u0006\u0010\u0003\u001a\u00020\u0004H\u0016J\u0006\u0010$\u001a\u00020\"R\u001a\u0010\u0006\u001a\u00020\u0007X\u0086.¢\u0006\u000e\n\u0000\u001a\u0004\b\b\u0010\t\"\u0004\b\n\u0010\u000bR\u000e\u0010\f\u001a\u00020\rX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u000fX\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u0010\u001a\u00020\u0007X\u0086.¢\u0006\u000e\n\u0000\u001a\u0004\b\u0011\u0010\t\"\u0004\b\u0012\u0010\u000bR\u0010\u0010\u0013\u001a\u0004\u0018\u00010\u0014X\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\u0015\u001a\u00020\u0007X\u0086.¢\u0006\u000e\n\u0000\u001a\u0004\b\u0016\u0010\t\"\u0004\b\u0017\u0010\u000bR\u001a\u0010\u0018\u001a\u00020\u0007X\u0086.¢\u0006\u000e\n\u0000\u001a\u0004\b\u0019\u0010\t\"\u0004\b\u001a\u0010\u000bR\u001a\u0010\u001b\u001a\u00020\u001cX\u0086.¢\u0006\u000e\n\u0000\u001a\u0004\b\u001d\u0010\u001e\"\u0004\b\u001f\u0010 ¨\u0006%"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/myava/TransactionLogAdapter$TransactionViewHolder;", "Landroidx/recyclerview/widget/RecyclerView$ViewHolder;", "Landroid/view/View$OnClickListener;", "view", "Landroid/view/View;", "(Lcom/lumiyaviewer/lumiya/ui/myava/TransactionLogAdapter;Landroid/view/View;)V", "amountTextView", "Landroid/widget/TextView;", "getAmountTextView", "()Landroid/widget/TextView;", "setAmountTextView", "(Landroid/widget/TextView;)V", "calendar", "Ljava/util/Calendar;", "chatterNameDisplayer", "Lcom/lumiyaviewer/lumiya/ui/common/ChatterNameDisplayer;", "finalBalanceTextView", "getFinalBalanceTextView", "setFinalBalanceTextView", "moneyTransaction", "Lcom/lumiyaviewer/lumiya/dao/MoneyTransaction;", "timestampTextView", "getTimestampTextView", "setTimestampTextView", "userName", "getUserName", "setUserName", "userPicView", "Lcom/lumiyaviewer/lumiya/ui/chat/ChatterPicView;", "getUserPicView", "()Lcom/lumiyaviewer/lumiya/ui/chat/ChatterPicView;", "setUserPicView", "(Lcom/lumiyaviewer/lumiya/ui/chat/ChatterPicView;)V", "bindToData", "", "onClick", "onRecycled", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public final class TransactionViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
        public TextView amountTextView;
        private Calendar calendar;
        private final ChatterNameDisplayer chatterNameDisplayer;
        public TextView finalBalanceTextView;
        private MoneyTransaction moneyTransaction;
        final /* synthetic */ TransactionLogAdapter this$0;
        public TextView timestampTextView;
        public TextView userName;
        public ChatterPicView userPicView;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public TransactionViewHolder(TransactionLogAdapter this$0, View view) {
            super(view);
            Intrinsics.checkNotNullParameter(view, "view");
            this.this$0 = this$0;
            this.chatterNameDisplayer = new ChatterNameDisplayer();
            View viewFindViewById = view.findViewById(R.id.user_name);
            Intrinsics.checkNotNullExpressionValue(viewFindViewById, "findViewById(...)");
            setUserName((TextView) viewFindViewById);
            View viewFindViewById2 = view.findViewById(R.id.userPicView);
            Intrinsics.checkNotNullExpressionValue(viewFindViewById2, "findViewById(...)");
            setUserPicView((ChatterPicView) viewFindViewById2);
            View viewFindViewById3 = view.findViewById(R.id.timeStampTextView);
            Intrinsics.checkNotNullExpressionValue(viewFindViewById3, "findViewById(...)");
            setTimestampTextView((TextView) viewFindViewById3);
            View viewFindViewById4 = view.findViewById(R.id.amountTextView);
            Intrinsics.checkNotNullExpressionValue(viewFindViewById4, "findViewById(...)");
            setAmountTextView((TextView) viewFindViewById4);
            View viewFindViewById5 = view.findViewById(R.id.finalBalanceTextView);
            Intrinsics.checkNotNullExpressionValue(viewFindViewById5, "findViewById(...)");
            setFinalBalanceTextView((TextView) viewFindViewById5);
            this.chatterNameDisplayer.bindViews(getUserName(), getUserPicView());
            view.setOnClickListener(this);
            Calendar calendar = Calendar.getInstance();
            Intrinsics.checkNotNullExpressionValue(calendar, "getInstance(...)");
            this.calendar = calendar;
        }

        public final TextView getAmountTextView() {
            TextView textView = this.amountTextView;
            if (textView != null) {
                return textView;
            }
            Intrinsics.throwUninitializedPropertyAccessException("amountTextView");
            return null;
        }

        public final void setAmountTextView(TextView textView) {
            Intrinsics.checkNotNullParameter(textView, "<set-?>");
            this.amountTextView = textView;
        }

        public final TextView getFinalBalanceTextView() {
            TextView textView = this.finalBalanceTextView;
            if (textView != null) {
                return textView;
            }
            Intrinsics.throwUninitializedPropertyAccessException("finalBalanceTextView");
            return null;
        }

        public final void setFinalBalanceTextView(TextView textView) {
            Intrinsics.checkNotNullParameter(textView, "<set-?>");
            this.finalBalanceTextView = textView;
        }

        public final TextView getTimestampTextView() {
            TextView textView = this.timestampTextView;
            if (textView != null) {
                return textView;
            }
            Intrinsics.throwUninitializedPropertyAccessException("timestampTextView");
            return null;
        }

        public final void setTimestampTextView(TextView textView) {
            Intrinsics.checkNotNullParameter(textView, "<set-?>");
            this.timestampTextView = textView;
        }

        public final TextView getUserName() {
            TextView textView = this.userName;
            if (textView != null) {
                return textView;
            }
            Intrinsics.throwUninitializedPropertyAccessException("userName");
            return null;
        }

        public final void setUserName(TextView textView) {
            Intrinsics.checkNotNullParameter(textView, "<set-?>");
            this.userName = textView;
        }

        public final ChatterPicView getUserPicView() {
            ChatterPicView chatterPicView = this.userPicView;
            if (chatterPicView != null) {
                return chatterPicView;
            }
            Intrinsics.throwUninitializedPropertyAccessException("userPicView");
            return null;
        }

        public final void setUserPicView(ChatterPicView chatterPicView) {
            Intrinsics.checkNotNullParameter(chatterPicView, "<set-?>");
            this.userPicView = chatterPicView;
        }

        public final void bindToData(MoneyTransaction moneyTransaction) {
            Intrinsics.checkNotNullParameter(moneyTransaction, "moneyTransaction");
            this.moneyTransaction = moneyTransaction;
            ChatterNameDisplayer chatterNameDisplayer = this.chatterNameDisplayer;
            ChatterID.Companion companion = ChatterID.INSTANCE;
            UUID uuid = this.this$0.agentUUID;
            Intrinsics.checkNotNull(uuid);
            chatterNameDisplayer.setChatterID(companion.getUserChatterID(uuid, moneyTransaction.getAgentUUID()));
            getAmountTextView().setText(this.this$0.context.getString(R.string.transaction_amount_format, Integer.valueOf(moneyTransaction.getTransactionAmount())));
            getFinalBalanceTextView().setText(this.this$0.context.getString(R.string.transaction_balance_amount, Integer.valueOf(moneyTransaction.getNewBalance())));
            Calendar calendar = this.calendar;
            Date timestamp = moneyTransaction.getTimestamp();
            Intrinsics.checkNotNull(timestamp);
            calendar.setTime(timestamp);
            getTimestampTextView().setText(DateUtils.getRelativeTimeSpanString(this.this$0.context, this.calendar.getTimeInMillis(), false));
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            MoneyTransaction transaction;
            Intrinsics.checkNotNullParameter(view, "view");
            OnTransactionClickListener listener = this.this$0.onTransactionClickListener;
            if (listener == null || (transaction = this.moneyTransaction) == null) {
                return;
            }
            listener.onTransactionClicked(transaction);
        }

        public final void onRecycled() {
            this.chatterNameDisplayer.setChatterID(null);
            this.moneyTransaction = null;
        }
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        LazyList<MoneyTransaction> lazyList = this.data;
        if (lazyList != null) {
            return lazyList.size();
        }
        return 0;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public long getItemId(int i) {
        LazyList<MoneyTransaction> lazyList = this.data;
        if (lazyList == null || i < 0 || i >= lazyList.size()) {
            return -1L;
        }
        Long id = lazyList.get(i).getId();
        Intrinsics.checkNotNull(id);
        return id.longValue();
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(TransactionViewHolder transactionViewHolder, int i) {
        Intrinsics.checkNotNullParameter(transactionViewHolder, "transactionViewHolder");
        LazyList<MoneyTransaction> lazyList = this.data;
        if (lazyList == null || i < 0 || i >= lazyList.size()) {
            return;
        }
        MoneyTransaction moneyTransaction = lazyList.get(i);
        Intrinsics.checkNotNullExpressionValue(moneyTransaction, "get(...)");
        transactionViewHolder.bindToData(moneyTransaction);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public TransactionViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        Intrinsics.checkNotNullParameter(viewGroup, "viewGroup");
        View viewInflate = this.inflater.inflate(R.layout.transaction_log_item, viewGroup, false);
        Intrinsics.checkNotNullExpressionValue(viewInflate, "inflate(...)");
        return new TransactionViewHolder(this, viewInflate);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onViewRecycled(TransactionViewHolder transactionViewHolder) {
        Intrinsics.checkNotNullParameter(transactionViewHolder, "transactionViewHolder");
        transactionViewHolder.onRecycled();
    }

    public void setData(LazyList<MoneyTransaction> lazyList) {
        this.data = lazyList;
        notifyDataSetChanged();
    }
}
