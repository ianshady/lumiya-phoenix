package com.lumiyaviewer.lumiya.ui.objects;

import android.content.Context;
import android.content.DialogInterface;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import androidx.appcompat.app.AlertDialog;
import com.google.common.collect.ImmutableList;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.modules.SLModules;
import com.lumiyaviewer.lumiya.slproto.modules.finance.SLFinancialInfo;
import com.lumiyaviewer.lumiya.slproto.objects.PayInfo;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectProfileData;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import java.util.Arrays;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.StringCompanionObject;

/* JADX INFO: compiled from: ObjectPayDialog.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\b\u0016\u0018\u0000 \u00032\u00020\u0001:\u0001\u0003B\u0005¢\u0006\u0002\u0010\u0002¨\u0006\u0004"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/objects/ObjectPayDialog;", "", "()V", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class ObjectPayDialog {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);

    @JvmStatic
    public static final void show(Context context, UserManager userManager, SLObjectProfileData sLObjectProfileData) {
        INSTANCE.show(context, userManager, sLObjectProfileData);
    }

    /* JADX INFO: compiled from: ObjectPayDialog.kt */
    @Metadata(d1 = {"\u0000H\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J8\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\f2\u0006\u0010\r\u001a\u00020\u000e2\u0006\u0010\u000f\u001a\u00020\u0010H\u0002J0\u0010\u0011\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u000b\u001a\u00020\f2\u0006\u0010\r\u001a\u00020\u000e2\u0006\u0010\u000f\u001a\u00020\u00102\u0006\u0010\u0012\u001a\u00020\u0013H\u0002J0\u0010\u0014\u001a\u00020\u00042\u0006\u0010\u000b\u001a\u00020\f2\u0006\u0010\r\u001a\u00020\u000e2\u0006\u0010\u0015\u001a\u00020\u00162\u0006\u0010\u000f\u001a\u00020\u00102\u0006\u0010\u0012\u001a\u00020\u0013H\u0002J \u0010\u0017\u001a\u00020\u00042\u0006\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\f2\u0006\u0010\r\u001a\u00020\u000eH\u0007¨\u0006\u0018"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/objects/ObjectPayDialog$Companion;", "", "()V", "onDialogShown", "", "alertDialog", "Landroidx/appcompat/app/AlertDialog;", "payInfo", "Lcom/lumiyaviewer/lumiya/slproto/objects/PayInfo;", "context", "Landroid/content/Context;", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "sLObjectProfileData", "Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectProfileData;", "dialogInterface", "Landroid/content/DialogInterface;", "onPayButtonClicked", "view", "Landroid/view/View;", "onPayPriceClicked", "i", "", "show", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        private final void onDialogShown(final AlertDialog alertDialog, PayInfo payInfo, Context context, final UserManager userManager, final SLObjectProfileData sLObjectProfileData, final DialogInterface dialogInterface) {
            View viewFindViewById = alertDialog.findViewById(R.id.object_pay_cancel);
            Intrinsics.checkNotNull(viewFindViewById);
            viewFindViewById.setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.objects.ObjectPayDialog$Companion$$ExternalSyntheticLambda0
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    ObjectPayDialog.Companion.onDialogShown$lambda$0(dialogInterface, view);
                }
            });
            int[] iArr = {R.id.object_pay_button1, R.id.object_pay_button2, R.id.object_pay_button3, R.id.object_pay_button4};
            ImmutableList<Integer> immutableListPayPrices = payInfo.payPrices();
            int i = 0;
            while (true) {
                int i2 = i;
                if (i2 >= iArr.length) {
                    break;
                }
                Integer intValue = (immutableListPayPrices == null || i2 > immutableListPayPrices.size()) ? -1 : immutableListPayPrices.get(i2);
                final Integer defaultPayPrice = (intValue != null && intValue.intValue() == -2) ? Integer.valueOf(payInfo.getDefaultPayPriceValue()) : intValue;
                Intrinsics.checkNotNull(defaultPayPrice);
                if (defaultPayPrice.intValue() <= 0) {
                    View viewFindViewById2 = alertDialog.findViewById(iArr[i2]);
                    Intrinsics.checkNotNull(viewFindViewById2);
                    viewFindViewById2.setVisibility(8);
                    View viewFindViewById3 = alertDialog.findViewById(iArr[i2]);
                    Intrinsics.checkNotNull(viewFindViewById3);
                    viewFindViewById3.setTag(R.id.object_pay_price_tag, 0);
                } else {
                    View viewFindViewById4 = alertDialog.findViewById(iArr[i2]);
                    Intrinsics.checkNotNull(viewFindViewById4, "null cannot be cast to non-null type android.widget.Button");
                    StringCompanionObject stringCompanionObject = StringCompanionObject.INSTANCE;
                    String string = context.getString(R.string.pay_button_format);
                    Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
                    String str = String.format(string, Arrays.copyOf(new Object[]{defaultPayPrice}, 1));
                    Intrinsics.checkNotNullExpressionValue(str, "format(...)");
                    ((Button) viewFindViewById4).setText(str);
                    View viewFindViewById5 = alertDialog.findViewById(iArr[i2]);
                    Intrinsics.checkNotNull(viewFindViewById5);
                    viewFindViewById5.setVisibility(0);
                    View viewFindViewById6 = alertDialog.findViewById(iArr[i2]);
                    Intrinsics.checkNotNull(viewFindViewById6);
                    viewFindViewById6.setTag(R.id.object_pay_price_tag, Integer.valueOf(defaultPayPrice.intValue()));
                    View viewFindViewById7 = alertDialog.findViewById(iArr[i2]);
                    Intrinsics.checkNotNull(viewFindViewById7);
                    viewFindViewById7.setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.objects.ObjectPayDialog$Companion$$ExternalSyntheticLambda1
                        @Override // android.view.View.OnClickListener
                        public final void onClick(View view) {
                            ObjectPayDialog.Companion.onDialogShown$lambda$1(userManager, sLObjectProfileData, defaultPayPrice, dialogInterface, view);
                        }
                    });
                }
                i = i2 + 1;
            }
            if (payInfo.getDefaultPayPriceValue() != -1) {
                View viewFindViewById8 = alertDialog.findViewById(R.id.object_pay_amount);
                Intrinsics.checkNotNull(viewFindViewById8, "null cannot be cast to non-null type android.widget.EditText");
                if (Intrinsics.areEqual(((EditText) viewFindViewById8).getText().toString(), "")) {
                    if (payInfo.getDefaultPayPriceValue() > 0) {
                        View viewFindViewById9 = alertDialog.findViewById(R.id.object_pay_amount);
                        Intrinsics.checkNotNull(viewFindViewById9, "null cannot be cast to non-null type android.widget.EditText");
                        ((EditText) viewFindViewById9).setText(context.getString(R.string.object_pay_amount_format, Integer.valueOf(payInfo.getDefaultPayPriceValue())));
                    } else {
                        View viewFindViewById10 = alertDialog.findViewById(R.id.object_pay_amount);
                        Intrinsics.checkNotNull(viewFindViewById10, "null cannot be cast to non-null type android.widget.EditText");
                        ((EditText) viewFindViewById10).setText("");
                    }
                }
                View viewFindViewById11 = alertDialog.findViewById(R.id.object_normal_pay_layout);
                Intrinsics.checkNotNull(viewFindViewById11);
                viewFindViewById11.setVisibility(0);
            } else {
                View viewFindViewById12 = alertDialog.findViewById(R.id.object_normal_pay_layout);
                Intrinsics.checkNotNull(viewFindViewById12);
                viewFindViewById12.setVisibility(8);
            }
            View viewFindViewById13 = alertDialog.findViewById(R.id.object_pay_button);
            Intrinsics.checkNotNull(viewFindViewById13);
            viewFindViewById13.setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.objects.ObjectPayDialog$Companion$$ExternalSyntheticLambda2
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    ObjectPayDialog.Companion.onDialogShown$lambda$2(alertDialog, userManager, sLObjectProfileData, dialogInterface, view);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void onDialogShown$lambda$0(DialogInterface dialogInterface, View it) {
            Intrinsics.checkNotNullParameter(dialogInterface, "$dialogInterface");
            dialogInterface.dismiss();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void onDialogShown$lambda$1(UserManager userManager, SLObjectProfileData sLObjectProfileData, Integer $defaultPayPrice, DialogInterface dialogInterface, View view) {
            Intrinsics.checkNotNullParameter(userManager, "$userManager");
            Intrinsics.checkNotNullParameter(sLObjectProfileData, "$sLObjectProfileData");
            Intrinsics.checkNotNullParameter(dialogInterface, "$dialogInterface");
            Companion companion = ObjectPayDialog.INSTANCE;
            Intrinsics.checkNotNull($defaultPayPrice);
            int iIntValue = $defaultPayPrice.intValue();
            Intrinsics.checkNotNull(view);
            companion.onPayPriceClicked(userManager, sLObjectProfileData, iIntValue, dialogInterface, view);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void onDialogShown$lambda$2(AlertDialog alertDialog, UserManager userManager, SLObjectProfileData sLObjectProfileData, DialogInterface dialogInterface, View view) {
            Intrinsics.checkNotNullParameter(alertDialog, "$alertDialog");
            Intrinsics.checkNotNullParameter(userManager, "$userManager");
            Intrinsics.checkNotNullParameter(sLObjectProfileData, "$sLObjectProfileData");
            Intrinsics.checkNotNullParameter(dialogInterface, "$dialogInterface");
            Companion companion = ObjectPayDialog.INSTANCE;
            Intrinsics.checkNotNull(view);
            companion.onPayButtonClicked(alertDialog, userManager, sLObjectProfileData, dialogInterface, view);
        }

        private final void onPayPriceClicked(UserManager userManager, SLObjectProfileData sLObjectProfileData, int i, DialogInterface dialogInterface, View view) {
            SLAgentCircuit activeAgentCircuit = userManager.getActiveAgentCircuit();
            if (activeAgentCircuit != null) {
                SLModules modules = activeAgentCircuit.getModules();
                Intrinsics.checkNotNull(modules);
                SLFinancialInfo financialInfo = modules.getFinancialInfo();
                UUID objectUUIDValue = sLObjectProfileData.getObjectUUIDValue();
                Intrinsics.checkNotNull(objectUUIDValue);
                financialInfo.DoPayObject(objectUUIDValue, i);
            }
            dialogInterface.dismiss();
        }

        private final void onPayButtonClicked(AlertDialog alertDialog, UserManager userManager, SLObjectProfileData sLObjectProfileData, DialogInterface dialogInterface, View view) {
            try {
                View viewFindViewById = alertDialog.findViewById(R.id.object_pay_amount);
                Intrinsics.checkNotNull(viewFindViewById, "null cannot be cast to non-null type android.widget.EditText");
                int parseInt = Integer.parseInt(((EditText) viewFindViewById).getText().toString());
                SLAgentCircuit activeAgentCircuit = userManager.getActiveAgentCircuit();
                if (activeAgentCircuit != null) {
                    SLModules modules = activeAgentCircuit.getModules();
                    Intrinsics.checkNotNull(modules);
                    SLFinancialInfo financialInfo = modules.getFinancialInfo();
                    UUID objectUUIDValue = sLObjectProfileData.getObjectUUIDValue();
                    Intrinsics.checkNotNull(objectUUIDValue);
                    financialInfo.DoPayObject(objectUUIDValue, parseInt);
                }
                dialogInterface.dismiss();
            } catch (Exception e) {
                Debug.Warning(e);
            }
        }

        @JvmStatic
        public final void show(final Context context, final UserManager userManager, final SLObjectProfileData sLObjectProfileData) {
            Intrinsics.checkNotNullParameter(context, "context");
            Intrinsics.checkNotNullParameter(userManager, "userManager");
            Intrinsics.checkNotNullParameter(sLObjectProfileData, "sLObjectProfileData");
            final PayInfo payInfo = sLObjectProfileData.getPayInfo();
            if (payInfo != null) {
                AlertDialog.Builder builder = new AlertDialog.Builder(context);
                builder.setTitle(context.getString(R.string.object_pay_dialog_caption, sLObjectProfileData.name().or(context.getString(R.string.name_loading_title))));
                builder.setCancelable(true);
                builder.setView(R.layout.object_pay_dialog);
                final AlertDialog create = builder.create();
                Intrinsics.checkNotNullExpressionValue(create, "create(...)");
                create.setOnShowListener(new DialogInterface.OnShowListener() { // from class: com.lumiyaviewer.lumiya.ui.objects.ObjectPayDialog$Companion$$ExternalSyntheticLambda3
                    @Override // android.content.DialogInterface.OnShowListener
                    public final void onShow(DialogInterface dialogInterface) {
                        ObjectPayDialog.Companion.show$lambda$3(create, payInfo, context, userManager, sLObjectProfileData, dialogInterface);
                    }
                });
                create.show();
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void show$lambda$3(AlertDialog create, PayInfo $payInfo, Context context, UserManager userManager, SLObjectProfileData sLObjectProfileData, DialogInterface dialogInterface) {
            Intrinsics.checkNotNullParameter(create, "$create");
            Intrinsics.checkNotNullParameter(context, "$context");
            Intrinsics.checkNotNullParameter(userManager, "$userManager");
            Intrinsics.checkNotNullParameter(sLObjectProfileData, "$sLObjectProfileData");
            Companion companion = ObjectPayDialog.INSTANCE;
            Intrinsics.checkNotNull(dialogInterface);
            companion.onDialogShown(create, $payInfo, context, userManager, sLObjectProfileData, dialogInterface);
        }
    }
}
