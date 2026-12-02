package com.lumiyaviewer.lumiya.ui.myava;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import androidx.fragment.app.FragmentActivity;
import androidx.recyclerview.widget.RecyclerView;
import com.lumiyaviewer.lumiya.dao.MoneyTransaction;
import com.lumiyaviewer.lumiya.databinding.TransactionLogBinding;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.react.SubscriptionData;
import com.lumiyaviewer.lumiya.react.SubscriptionSingleKey;
import com.lumiyaviewer.lumiya.react.UIThreadExecutor;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.chat.profiles.UserProfileFragment;
import com.lumiyaviewer.lumiya.ui.common.ActivityUtils;
import com.lumiyaviewer.lumiya.ui.common.DetailsActivity;
import com.lumiyaviewer.lumiya.ui.common.FragmentWithTitle;
import com.lumiyaviewer.lumiya.ui.common.LoadingLayout;
import com.lumiyaviewer.lumiya.ui.common.loadmon.LoadableMonitor;
import de.greenrobot.dao.query.LazyList;
import java.util.UUID;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: TransactionLogFragment.kt */
/* JADX INFO: loaded from: classes9.dex */
@Metadata(d1 = {"\u0000\u0084\u0001\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\b\b\u0016\u0018\u0000 52\u00020\u00012\u00020\u00022\u00020\u0003:\u00015B\u0005¢\u0006\u0002\u0010\u0004J\b\u0010\u001a\u001a\u00020\u001bH\u0002J\u0012\u0010\u001c\u001a\u00020\u001b2\b\u0010\u001d\u001a\u0004\u0018\u00010\u001eH\u0016J\u0018\u0010\u001f\u001a\u00020\u001b2\u0006\u0010 \u001a\u00020!2\u0006\u0010\"\u001a\u00020#H\u0016J$\u0010$\u001a\u00020%2\u0006\u0010&\u001a\u00020'2\b\u0010(\u001a\u0004\u0018\u00010)2\b\u0010\u001d\u001a\u0004\u0018\u00010\u001eH\u0016J\b\u0010*\u001a\u00020\u001bH\u0016J\b\u0010+\u001a\u00020\u001bH\u0016J\u0010\u0010,\u001a\u00020\u00192\u0006\u0010-\u001a\u00020.H\u0016J\b\u0010/\u001a\u00020\u001bH\u0016J\b\u00100\u001a\u00020\u001bH\u0016J\u0010\u00101\u001a\u00020\u001b2\u0006\u00102\u001a\u00020\u0011H\u0016J\b\u00103\u001a\u00020\u001bH\u0002J\b\u00104\u001a\u00020\u001bH\u0002R\u0010\u0010\u0005\u001a\u0004\u0018\u00010\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0007\u001a\u0004\u0018\u00010\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\fX\u0082\u0004¢\u0006\u0002\n\u0000R \u0010\r\u001a\u0014\u0012\u0004\u0012\u00020\u000f\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00110\u00100\u000eX\u0082\u0004¢\u0006\u0002\n\u0000R\u001b\u0010\u0012\u001a\u00020\u00138BX\u0082\u0084\u0002¢\u0006\f\n\u0004\b\u0016\u0010\u0017\u001a\u0004\b\u0014\u0010\u0015R\u000e\u0010\u0018\u001a\u00020\u0019X\u0082\u000e¢\u0006\u0002\n\u0000¨\u00066"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/myava/TransactionLogFragment;", "Lcom/lumiyaviewer/lumiya/ui/common/FragmentWithTitle;", "Lcom/lumiyaviewer/lumiya/ui/common/loadmon/LoadableMonitor$OnLoadableDataChangedListener;", "Lcom/lumiyaviewer/lumiya/ui/myava/TransactionLogAdapter$OnTransactionClickListener;", "()V", "adapter", "Lcom/lumiyaviewer/lumiya/ui/myava/TransactionLogAdapter;", "binding", "Lcom/lumiyaviewer/lumiya/databinding/TransactionLogBinding;", "loadableMonitor", "Lcom/lumiyaviewer/lumiya/ui/common/loadmon/LoadableMonitor;", "mHandler", "Landroid/os/Handler;", "moneyTransactions", "Lcom/lumiyaviewer/lumiya/react/SubscriptionData;", "Lcom/lumiyaviewer/lumiya/react/SubscriptionSingleKey;", "Lde/greenrobot/dao/query/LazyList;", "Lcom/lumiyaviewer/lumiya/dao/MoneyTransaction;", "scrollToBottomRunnable", "Ljava/lang/Runnable;", "getScrollToBottomRunnable", "()Ljava/lang/Runnable;", "scrollToBottomRunnable$delegate", "Lkotlin/Lazy;", "scrollToBottomRunnablePosted", "", "clearTransactionLog", "", "onCreate", "bundle", "Landroid/os/Bundle;", "onCreateOptionsMenu", "menu", "Landroid/view/Menu;", "menuInflater", "Landroid/view/MenuInflater;", "onCreateView", "Landroid/view/View;", "layoutInflater", "Landroid/view/LayoutInflater;", "viewGroup", "Landroid/view/ViewGroup;", "onDestroyView", "onLoadableDataChanged", "onOptionsItemSelected", "menuItem", "Landroid/view/MenuItem;", "onStart", "onStop", "onTransactionClicked", "moneyTransaction", "performClearTransactionLog", "scrollToBottom", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class TransactionLogFragment extends FragmentWithTitle implements LoadableMonitor.OnLoadableDataChangedListener, TransactionLogAdapter.OnTransactionClickListener {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private TransactionLogAdapter adapter;
    private TransactionLogBinding binding;
    private boolean scrollToBottomRunnablePosted;
    private final SubscriptionData<SubscriptionSingleKey, LazyList<MoneyTransaction>> moneyTransactions = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), null, null, 6, null);
    private final LoadableMonitor loadableMonitor = new LoadableMonitor(this.moneyTransactions).withDataChangedListener(this);
    private final Handler mHandler = new Handler(Looper.getMainLooper());

    /* JADX INFO: renamed from: scrollToBottomRunnable$delegate, reason: from kotlin metadata */
    private final Lazy scrollToBottomRunnable = LazyKt.lazy(new Function0<Runnable>() { // from class: com.lumiyaviewer.lumiya.ui.myava.TransactionLogFragment$scrollToBottomRunnable$2
        /* JADX WARN: Can't rename method to resolve collision */
        /* JADX WARN: Type inference failed for: r0v0, types: [com.lumiyaviewer.lumiya.ui.myava.TransactionLogFragment$scrollToBottomRunnable$2$1] */
        @Override // kotlin.jvm.functions.Function0
        public final Runnable invoke() {
            final TransactionLogFragment transactionLogFragment = TransactionLogFragment.this;
            return new Runnable() { // from class: com.lumiyaviewer.lumiya.ui.myava.TransactionLogFragment$scrollToBottomRunnable$2.1
                @Override // java.lang.Runnable
                public void run() {
                    int itemCount;
                    transactionLogFragment.scrollToBottomRunnablePosted = false;
                    TransactionLogBinding binding = transactionLogFragment.binding;
                    if (binding != null) {
                        RecyclerView transactionLogView = binding.transactionLogView;
                        Intrinsics.checkNotNullExpressionValue(transactionLogView, "transactionLogView");
                        if (transactionLogView.hasPendingAdapterUpdates()) {
                            transactionLogFragment.scrollToBottomRunnablePosted = true;
                            transactionLogFragment.mHandler.post(transactionLogFragment.getScrollToBottomRunnable());
                            return;
                        }
                        TransactionLogAdapter adapter = transactionLogFragment.adapter;
                        if (adapter == null || (itemCount = adapter.getItemCount()) <= 0) {
                            return;
                        }
                        transactionLogView.scrollToPosition(itemCount - 1);
                    }
                }
            };
        }
    });

    @JvmStatic
    public static Bundle makeSelection(UUID uuid) {
        return INSTANCE.makeSelection(uuid);
    }

    /* JADX INFO: compiled from: TransactionLogFragment.kt */
    @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0012\u0010\u0003\u001a\u00020\u00042\b\u0010\u0005\u001a\u0004\u0018\u00010\u0006H\u0007¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/myava/TransactionLogFragment$Companion;", "", "()V", "makeSelection", "Landroid/os/Bundle;", "uuid", "Ljava/util/UUID;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final Bundle makeSelection(UUID uuid) {
            Bundle bundle = new Bundle();
            ActivityUtils.setActiveAgentID(bundle, uuid);
            return bundle;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final Runnable getScrollToBottomRunnable() {
        return (Runnable) this.scrollToBottomRunnable.getValue();
    }

    private final void clearTransactionLog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        builder.setMessage(R.string.clear_transaction_log_message).setCancelable(true).setPositiveButton("Yes", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.myava.TransactionLogFragment$$ExternalSyntheticLambda0
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                TransactionLogFragment.clearTransactionLog$lambda$0(TransactionLogFragment.this, dialogInterface, i);
            }
        }).setNegativeButton("No", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.myava.TransactionLogFragment$$ExternalSyntheticLambda1
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                dialogInterface.cancel();
            }
        });
        builder.create().show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void clearTransactionLog$lambda$0(TransactionLogFragment this$0, DialogInterface dialogInterface, int i) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        dialogInterface.dismiss();
        this$0.performClearTransactionLog();
    }

    private final void performClearTransactionLog() {
        UserManager userManager = ActivityUtils.getUserManager(getArguments());
        if (userManager != null) {
            userManager.getBalanceManager().clearMoneyTransactions();
        }
    }

    private final void scrollToBottom() {
        if (this.scrollToBottomRunnablePosted) {
            return;
        }
        this.scrollToBottomRunnablePosted = true;
        this.mHandler.post(getScrollToBottomRunnable());
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.FragmentWithTitle, androidx.fragment.app.Fragment
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setHasOptionsMenu(true);
    }

    @Override // androidx.fragment.app.Fragment
    public void onCreateOptionsMenu(Menu menu, MenuInflater menuInflater) {
        Intrinsics.checkNotNullParameter(menu, "menu");
        Intrinsics.checkNotNullParameter(menuInflater, "menuInflater");
        super.onCreateOptionsMenu(menu, menuInflater);
        menuInflater.inflate(R.menu.transaction_log_menu, menu);
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        Intrinsics.checkNotNullParameter(layoutInflater, "layoutInflater");
        super.onCreateView(layoutInflater, viewGroup, bundle);
        TransactionLogBinding binding = TransactionLogBinding.inflate(layoutInflater, viewGroup, false);
        Intrinsics.checkNotNullExpressionValue(binding, "inflate(...)");
        this.binding = binding;
        Context contextRequireContext = requireContext();
        Intrinsics.checkNotNullExpressionValue(contextRequireContext, "requireContext(...)");
        this.adapter = new TransactionLogAdapter(contextRequireContext, ActivityUtils.getActiveAgentID(getArguments()), this);
        binding.transactionLogView.setAdapter(this.adapter);
        this.loadableMonitor.setLoadingLayout(binding.loadingLayout, null, getString(R.string.cannot_load_transaction_list));
        LoadingLayout root = binding.getRoot();
        Intrinsics.checkNotNullExpressionValue(root, "getRoot(...)");
        return root;
    }

    @Override // androidx.fragment.app.Fragment
    public void onDestroyView() {
        this.binding = null;
        super.onDestroyView();
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.loadmon.LoadableMonitor.OnLoadableDataChangedListener
    public void onLoadableDataChanged() {
        LazyList<MoneyTransaction> data = this.moneyTransactions.getData();
        if (data != null) {
            this.loadableMonitor.setEmptyMessage(data.isEmpty(), getString(R.string.no_transactions_per_session));
            TransactionLogAdapter adapter = this.adapter;
            if (adapter != null) {
                adapter.setData(data);
                scrollToBottom();
            }
        }
    }

    @Override // androidx.fragment.app.Fragment
    public boolean onOptionsItemSelected(MenuItem menuItem) {
        Intrinsics.checkNotNullParameter(menuItem, "menuItem");
        if (menuItem.getItemId() == R.id.item_clear_transaction_log) {
            clearTransactionLog();
            return true;
        }
        return super.onOptionsItemSelected(menuItem);
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.FragmentWithTitle, com.lumiyaviewer.lumiya.ui.common.StateAwareFragment, androidx.fragment.app.Fragment
    public void onStart() {
        super.onStart();
        UserManager userManager = ActivityUtils.getUserManager(getArguments());
        if (userManager != null) {
            this.moneyTransactions.subscribe(userManager.getBalanceManager().moneyTransactions(), SubscriptionSingleKey.Value);
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.StateAwareFragment, androidx.fragment.app.Fragment
    public void onStop() {
        this.loadableMonitor.unsubscribeAll();
        super.onStop();
    }

    @Override // com.lumiyaviewer.lumiya.ui.myava.TransactionLogAdapter.OnTransactionClickListener
    public void onTransactionClicked(MoneyTransaction moneyTransaction) {
        Intrinsics.checkNotNullParameter(moneyTransaction, "moneyTransaction");
        UUID activeAgentID = ActivityUtils.getActiveAgentID(getArguments());
        FragmentActivity activity = getActivity();
        if (activeAgentID != null && activity != null) {
            DetailsActivity.INSTANCE.showEmbeddedDetails(activity, UserProfileFragment.class, UserProfileFragment.INSTANCE.makeSelection(ChatterID.INSTANCE.getUserChatterID(activeAgentID, moneyTransaction.getAgentUUID())));
        }
    }
}
