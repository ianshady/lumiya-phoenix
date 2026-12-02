package com.lumiyaviewer.lumiya.ui.chat;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ScrollView;
import androidx.fragment.app.FragmentActivity;
import com.lumiyaviewer.lumiya.databinding.PayUserBinding;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.react.Subscription;
import com.lumiyaviewer.lumiya.react.SubscriptionData;
import com.lumiyaviewer.lumiya.react.SubscriptionSingleKey;
import com.lumiyaviewer.lumiya.react.UIThreadExecutor;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.modules.SLModules;
import com.lumiyaviewer.lumiya.slproto.modules.finance.SLFinancialInfo;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.chat.profiles.UserProfileFragment;
import com.lumiyaviewer.lumiya.ui.common.ChatterFragment;
import com.lumiyaviewer.lumiya.ui.common.ChatterNameDisplayer;
import com.lumiyaviewer.lumiya.ui.common.DetailsActivity;
import java.util.Arrays;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.StringCompanionObject;

/* JADX INFO: compiled from: PayUserFragment.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u0000V\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\b\u0004\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002J\u0010\u0010\u000b\u001a\u00020\f2\u0006\u0010\r\u001a\u00020\fH\u0014J$\u0010\u000e\u001a\u00020\u000f2\u0006\u0010\u0010\u001a\u00020\u00112\b\u0010\u0012\u001a\u0004\u0018\u00010\u00132\b\u0010\u0014\u001a\u0004\u0018\u00010\u0015H\u0016J\b\u0010\u0016\u001a\u00020\u0017H\u0016J\u0017\u0010\u0018\u001a\u00020\u00172\b\u0010\u0019\u001a\u0004\u0018\u00010\nH\u0002¢\u0006\u0002\u0010\u001aJ\u0006\u0010\u001b\u001a\u00020\u0017J\u0012\u0010\u001c\u001a\u00020\u00172\b\u0010\u001d\u001a\u0004\u0018\u00010\u001eH\u0014J\u0006\u0010\u001f\u001a\u00020\u0017J\u0018\u0010 \u001a\u00020\u00172\u0006\u0010!\u001a\u00020\n2\u0006\u0010\r\u001a\u00020\fH\u0002R\u0010\u0010\u0003\u001a\u0004\u0018\u00010\u0004X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u0007\u001a\u000e\u0012\u0004\u0012\u00020\t\u0012\u0004\u0012\u00020\n0\bX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\""}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/PayUserFragment;", "Lcom/lumiyaviewer/lumiya/ui/common/ChatterFragment;", "()V", "binding", "Lcom/lumiyaviewer/lumiya/databinding/PayUserBinding;", "chatterNameDisplayer", "Lcom/lumiyaviewer/lumiya/ui/common/ChatterNameDisplayer;", "myBalance", "Lcom/lumiyaviewer/lumiya/react/SubscriptionData;", "Lcom/lumiyaviewer/lumiya/react/SubscriptionSingleKey;", "", "decorateFragmentTitle", "", "str", "onCreateView", "Landroid/view/View;", "layoutInflater", "Landroid/view/LayoutInflater;", "viewGroup", "Landroid/view/ViewGroup;", "bundle", "Landroid/os/Bundle;", "onDestroyView", "", "onMyBalance", "num", "(Ljava/lang/Integer;)V", "onReceivingUserViewProfileClick", "onShowUser", ChatterFragment.CHATTER_ID_KEY, "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "onUserPayButton", "payUser", "i", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class PayUserFragment extends ChatterFragment {
    private PayUserBinding binding;
    private final ChatterNameDisplayer chatterNameDisplayer = new ChatterNameDisplayer();
    private final SubscriptionData<SubscriptionSingleKey, Integer> myBalance = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.ui.chat.PayUserFragment$$ExternalSyntheticLambda4
        @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
        public final void onData(Object obj) {
            PayUserFragment.myBalance$lambda$0(PayUserFragment.this, ((Integer) obj).intValue());
        }
    }, null, 4, null);

    /* JADX INFO: Access modifiers changed from: private */
    public static final void myBalance$lambda$0(PayUserFragment this$0, int num) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.onMyBalance(Integer.valueOf(num));
    }

    private final void onMyBalance(Integer num) {
        PayUserBinding binding = this.binding;
        if (binding != null) {
            if (num == null) {
                binding.paymentDetailsBalance.setVisibility(8);
            } else {
                binding.paymentDetailsBalance.setText(getString(R.string.object_balance_format, num));
                binding.paymentDetailsBalance.setVisibility(0);
            }
        }
    }

    private final void payUser(final int i, final String str) {
        final ChatterID chatterID = getChatterID();
        if (chatterID instanceof ChatterID.ChatterIDUser) {
            ChatterNameDisplayer chatterNameDisplayer = this.chatterNameDisplayer;
            Context contextRequireContext = requireContext();
            Intrinsics.checkNotNullExpressionValue(contextRequireContext, "requireContext(...)");
            String resolvedName = chatterNameDisplayer.getResolvedName(contextRequireContext);
            AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
            StringCompanionObject stringCompanionObject = StringCompanionObject.INSTANCE;
            String string = getString(R.string.user_pay_confirm);
            Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
            String str2 = String.format(string, Arrays.copyOf(new Object[]{resolvedName, Integer.valueOf(i)}, 2));
            Intrinsics.checkNotNullExpressionValue(str2, "format(...)");
            builder.setMessage(str2).setCancelable(false).setPositiveButton("Yes", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.PayUserFragment$$ExternalSyntheticLambda2
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i2) {
                    PayUserFragment.payUser$lambda$1(chatterID, i, str, PayUserFragment.this, dialogInterface, i2);
                }
            }).setNegativeButton("No", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.PayUserFragment$$ExternalSyntheticLambda3
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i2) {
                    dialogInterface.cancel();
                }
            });
            builder.create().show();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void payUser$lambda$1(ChatterID $chatterID, int $i, String str, PayUserFragment this$0, DialogInterface dialogInterface, int i) {
        SLAgentCircuit activeAgentCircuit;
        SLModules modules;
        SLFinancialInfo financialInfo;
        Intrinsics.checkNotNullParameter(str, "$str");
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        UserManager userManager = ((ChatterID.ChatterIDUser) $chatterID).getUserManager();
        if (userManager != null && (activeAgentCircuit = userManager.getActiveAgentCircuit()) != null && (modules = activeAgentCircuit.getModules()) != null && (financialInfo = modules.getFinancialInfo()) != null) {
            financialInfo.DoPayUser(((ChatterID.ChatterIDUser) $chatterID).getUuid(), $i, str);
        }
        dialogInterface.dismiss();
        FragmentActivity activity = this$0.getActivity();
        if (activity instanceof DetailsActivity) {
            ((DetailsActivity) activity).closeDetailsFragment(this$0);
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.ChatterFragment
    protected String decorateFragmentTitle(String str) {
        Intrinsics.checkNotNullParameter(str, "str");
        String string = getString(R.string.pay_user_title, str);
        Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
        return string;
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        Intrinsics.checkNotNullParameter(layoutInflater, "layoutInflater");
        PayUserBinding binding = PayUserBinding.inflate(layoutInflater, viewGroup, false);
        Intrinsics.checkNotNullExpressionValue(binding, "inflate(...)");
        this.binding = binding;
        this.chatterNameDisplayer.bindViews(binding.receivingUserName, binding.receivingUserPic);
        binding.receivingUserProfileButton.setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.PayUserFragment$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                PayUserFragment.onCreateView$lambda$3(PayUserFragment.this, view);
            }
        });
        binding.userPayButton.setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.PayUserFragment$$ExternalSyntheticLambda1
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                PayUserFragment.onCreateView$lambda$4(PayUserFragment.this, view);
            }
        });
        ScrollView root = binding.getRoot();
        Intrinsics.checkNotNullExpressionValue(root, "getRoot(...)");
        return root;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreateView$lambda$3(PayUserFragment this$0, View it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.onReceivingUserViewProfileClick();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreateView$lambda$4(PayUserFragment this$0, View it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.onUserPayButton();
    }

    @Override // androidx.fragment.app.Fragment
    public void onDestroyView() {
        this.chatterNameDisplayer.unbindViews();
        this.binding = null;
        super.onDestroyView();
    }

    public final void onReceivingUserViewProfileClick() {
        FragmentActivity activity = getActivity();
        if (getChatterID() != null && activity != null) {
            DetailsActivity.INSTANCE.showEmbeddedDetails(activity, UserProfileFragment.class, UserProfileFragment.INSTANCE.makeSelection(getChatterID()));
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.ChatterFragment
    protected void onShowUser(ChatterID chatterID) {
        this.chatterNameDisplayer.setChatterID(chatterID);
        if (chatterID == null) {
            this.myBalance.unsubscribe();
            return;
        }
        UserManager userManager = chatterID.getUserManager();
        if (userManager != null) {
            this.myBalance.subscribe(userManager.getBalanceManager().getBalance(), SubscriptionSingleKey.Value);
        }
    }

    public final void onUserPayButton() {
        PayUserBinding binding = this.binding;
        if (binding == null) {
            return;
        }
        try {
            payUser(Integer.parseInt(binding.payAmount.getText().toString()), binding.userPayMessage.getText().toString());
        } catch (Exception e) {
        }
    }
}
