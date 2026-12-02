package com.lumiyaviewer.lumiya.slproto.users.manager;

import com.lumiyaviewer.lumiya.dao.MoneyTransaction;
import com.lumiyaviewer.lumiya.dao.MoneyTransactionDao;
import com.lumiyaviewer.lumiya.react.AsyncRequestHandler;
import com.lumiyaviewer.lumiya.react.DisposeHandler;
import com.lumiyaviewer.lumiya.react.SimpleRequestHandler;
import com.lumiyaviewer.lumiya.react.Subscribable;
import com.lumiyaviewer.lumiya.react.SubscriptionPool;
import com.lumiyaviewer.lumiya.react.SubscriptionSingleKey;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.SLGridConnection;
import com.lumiyaviewer.lumiya.slproto.modules.finance.SLFinancialInfo;
import de.greenrobot.dao.query.LazyList;
import java.util.concurrent.atomic.AtomicReference;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: BalanceManager.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000V\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0006\b\u0016\u0018\u00002\u00020\u0001B\u000f\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u000e\u0010\u0015\u001a\u00020\u00162\u0006\u0010\u000b\u001a\u00020\rJ\u0006\u0010\u0017\u001a\u00020\u0016J\u0012\u0010\u0018\u001a\u000e\u0012\u0004\u0012\u00020\u0007\u0012\u0004\u0012\u00020\b0\u0019J\u0018\u0010\u001a\u001a\u0014\u0012\u0004\u0012\u00020\u0007\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00120\u00110\u0019J\u000e\u0010\u001b\u001a\u00020\u00162\u0006\u0010\u000b\u001a\u00020\rJ\u000e\u0010\u001c\u001a\u00020\u00162\u0006\u0010\u001d\u001a\u00020\bJ\u0006\u0010\u001e\u001a\u00020\u0016R\u001a\u0010\u0005\u001a\u000e\u0012\u0004\u0012\u00020\u0007\u0012\u0004\u0012\u00020\b0\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\t\u001a\b\u0012\u0004\u0012\u00020\u00070\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u000b\u001a\b\u0012\u0004\u0012\u00020\r0\fX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u000fX\u0082\u000e¢\u0006\u0002\n\u0000R \u0010\u0010\u001a\u0014\u0012\u0004\u0012\u00020\u0007\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00120\u00110\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0013\u001a\u00020\u0014X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082.¢\u0006\u0002\n\u0000¨\u0006\u001f"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/BalanceManager;", "", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "(Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;)V", "balancePool", "Lcom/lumiyaviewer/lumiya/react/SubscriptionPool;", "Lcom/lumiyaviewer/lumiya/react/SubscriptionSingleKey;", "", "balanceRequestHandler", "Lcom/lumiyaviewer/lumiya/react/SimpleRequestHandler;", "financialInfo", "Ljava/util/concurrent/atomic/AtomicReference;", "Lcom/lumiyaviewer/lumiya/slproto/modules/finance/SLFinancialInfo;", "moneyTransactionDao", "Lcom/lumiyaviewer/lumiya/dao/MoneyTransactionDao;", "moneyTransactionPool", "Lde/greenrobot/dao/query/LazyList;", "Lcom/lumiyaviewer/lumiya/dao/MoneyTransaction;", "requestBalanceRunnable", "Ljava/lang/Runnable;", "clearFinancialInfo", "", "clearMoneyTransactions", "getBalance", "Lcom/lumiyaviewer/lumiya/react/Subscribable;", "moneyTransactions", "setFinancialInfo", "updateBalance", "i", "updateMoneyTransactions", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class BalanceManager {
    private final SubscriptionPool<SubscriptionSingleKey, Integer> balancePool;
    private final SimpleRequestHandler<SubscriptionSingleKey> balanceRequestHandler;
    private final AtomicReference<SLFinancialInfo> financialInfo;
    private MoneyTransactionDao moneyTransactionDao;
    private final SubscriptionPool<SubscriptionSingleKey, LazyList<MoneyTransaction>> moneyTransactionPool;
    private final Runnable requestBalanceRunnable;
    private UserManager userManager;

    /* JADX INFO: Access modifiers changed from: private */
    public static final void requestBalanceRunnable$lambda$0(BalanceManager this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        SLFinancialInfo sLFinancialInfo = this$0.financialInfo.get();
        if (sLFinancialInfo != null) {
            sLFinancialInfo.AskForMoneyBalance();
        } else {
            this$0.balancePool.onResultError(SubscriptionSingleKey.Value, new SLGridConnection.NotConnectedException());
        }
    }

    public BalanceManager(UserManager userManager) {
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        this.financialInfo = new AtomicReference<>(null);
        this.moneyTransactionPool = new SubscriptionPool<>(null, 1, null);
        this.balanceRequestHandler = new SimpleRequestHandler<SubscriptionSingleKey>() { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.BalanceManager$balanceRequestHandler$1
            @Override // com.lumiyaviewer.lumiya.react.RequestHandler
            public void onRequest(SubscriptionSingleKey key) {
                Intrinsics.checkNotNullParameter(key, "key");
                SLFinancialInfo sLFinancialInfo = (SLFinancialInfo) BalanceManager.this.financialInfo.get();
                if (sLFinancialInfo == null) {
                    BalanceManager.this.balancePool.onResultError(SubscriptionSingleKey.Value, new SLGridConnection.NotConnectedException());
                    return;
                }
                if (sLFinancialInfo.getBalanceKnown()) {
                    BalanceManager.this.balancePool.onResultData(SubscriptionSingleKey.Value, Integer.valueOf(sLFinancialInfo.getBalance()));
                    return;
                }
                UserManager userManager2 = BalanceManager.this.userManager;
                if (userManager2 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("userManager");
                    userManager2 = null;
                }
                SLAgentCircuit activeAgentCircuit = userManager2.getActiveAgentCircuit();
                if (activeAgentCircuit != null) {
                    activeAgentCircuit.execute(BalanceManager.this.requestBalanceRunnable);
                } else {
                    BalanceManager.this.balancePool.onResultError(SubscriptionSingleKey.Value, new SLGridConnection.NotConnectedException());
                }
            }
        };
        this.requestBalanceRunnable = new Runnable() { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.BalanceManager$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                BalanceManager.requestBalanceRunnable$lambda$0(BalanceManager.this);
            }
        };
        this.balancePool = new SubscriptionPool<>(null, 1, null);
        this.userManager = userManager;
        this.moneyTransactionDao = userManager.getDaoSession().getMoneyTransactionDao();
        this.balancePool.attachRequestHandler(this.balanceRequestHandler);
        this.moneyTransactionPool.attachRequestHandler(new AsyncRequestHandler(userManager.getDatabaseExecutor(), new SimpleRequestHandler<SubscriptionSingleKey>() { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.BalanceManager.1
            @Override // com.lumiyaviewer.lumiya.react.RequestHandler
            public void onRequest(SubscriptionSingleKey key) {
                Intrinsics.checkNotNullParameter(key, "key");
                SubscriptionPool subscriptionPool = BalanceManager.this.moneyTransactionPool;
                LazyList<MoneyTransaction> lazyListListLazy = BalanceManager.this.moneyTransactionDao.queryBuilder().orderAsc(MoneyTransactionDao.Properties.Timestamp).listLazy();
                Intrinsics.checkNotNullExpressionValue(lazyListListLazy, "listLazy(...)");
                subscriptionPool.onResultData(key, lazyListListLazy);
            }
        }));
        this.moneyTransactionPool.setDisposeHandler(new DisposeHandler() { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.BalanceManager$$ExternalSyntheticLambda2
            @Override // com.lumiyaviewer.lumiya.react.DisposeHandler
            public final void onDispose(Object obj) {
                BalanceManager._init_$lambda$1((LazyList) obj);
            }
        }, userManager.getDatabaseExecutor());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void _init_$lambda$1(LazyList lazyList) {
        Intrinsics.checkNotNullParameter(lazyList, "lazyList");
        if (!lazyList.isClosed()) {
            lazyList.close();
        }
    }

    public final void clearFinancialInfo(SLFinancialInfo financialInfo) {
        Intrinsics.checkNotNullParameter(financialInfo, "financialInfo");
        BalanceManager$$ExternalSyntheticBackportWithForwarding0.m(this.financialInfo, financialInfo, null);
    }

    public final void clearMoneyTransactions() {
        UserManager userManager = this.userManager;
        if (userManager == null) {
            Intrinsics.throwUninitializedPropertyAccessException("userManager");
            userManager = null;
        }
        userManager.getDatabaseExecutor().execute(new Runnable() { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.BalanceManager$$ExternalSyntheticLambda3
            @Override // java.lang.Runnable
            public final void run() {
                BalanceManager.clearMoneyTransactions$lambda$2(BalanceManager.this);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void clearMoneyTransactions$lambda$2(BalanceManager this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.moneyTransactionDao.deleteAll();
        this$0.updateMoneyTransactions();
    }

    public final Subscribable<SubscriptionSingleKey, Integer> getBalance() {
        return this.balancePool;
    }

    public final Subscribable<SubscriptionSingleKey, LazyList<MoneyTransaction>> moneyTransactions() {
        return this.moneyTransactionPool;
    }

    public final void setFinancialInfo(SLFinancialInfo financialInfo) {
        Intrinsics.checkNotNullParameter(financialInfo, "financialInfo");
        this.financialInfo.set(financialInfo);
    }

    public final void updateBalance(int i) {
        this.balancePool.onResultData(SubscriptionSingleKey.Value, Integer.valueOf(i));
    }

    public final void updateMoneyTransactions() {
        this.moneyTransactionPool.requestUpdate(SubscriptionSingleKey.Value);
    }
}
