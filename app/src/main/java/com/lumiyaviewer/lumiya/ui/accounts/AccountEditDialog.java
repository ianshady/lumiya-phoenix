package com.lumiyaviewer.lumiya.ui.accounts;

import android.content.Context;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.text.method.PasswordTransformationMethod;
import android.text.method.SingleLineTransformationMethod;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.SpinnerAdapter;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatDialog;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.slproto.auth.SLAuth;
import com.lumiyaviewer.lumiya.ui.grids.GridList;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: AccountEditDialog.kt */
/* JADX INFO: loaded from: classes16.dex */
@Metadata(d1 = {"\u0000X\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\r\n\u0000\n\u0002\u0010\b\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0007\b\u0000\u0018\u00002\u00020\u00012\u00020\u00022\u00020\u0003:\u0001#B\u0017\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\b\u0010\u0006\u001a\u0004\u0018\u00010\u0007¢\u0006\u0002\u0010\bJ\u0012\u0010\r\u001a\u00020\u000e2\b\u0010\u000f\u001a\u0004\u0018\u00010\u0010H\u0016J*\u0010\u0011\u001a\u00020\u000e2\b\u0010\u0012\u001a\u0004\u0018\u00010\u00132\u0006\u0010\u0014\u001a\u00020\u00152\u0006\u0010\u0016\u001a\u00020\u00152\u0006\u0010\u0017\u001a\u00020\u0015H\u0016J\u0010\u0010\u0018\u001a\u00020\u000e2\u0006\u0010\u0019\u001a\u00020\u001aH\u0016J\u0012\u0010\u001b\u001a\u00020\u000e2\b\u0010\u001c\u001a\u0004\u0018\u00010\u001dH\u0014J*\u0010\u001e\u001a\u00020\u000e2\b\u0010\u0012\u001a\u0004\u0018\u00010\u00132\u0006\u0010\u0014\u001a\u00020\u00152\u0006\u0010\u001f\u001a\u00020\u00152\u0006\u0010\u0016\u001a\u00020\u0015H\u0016J\b\u0010 \u001a\u00020\u000eH\u0002J\u0010\u0010!\u001a\u00020\u000e2\b\u0010\"\u001a\u0004\u0018\u00010\fR\u0010\u0010\u0006\u001a\u0004\u0018\u00010\u0007X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u000b\u001a\u0004\u0018\u00010\fX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006$"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/accounts/AccountEditDialog;", "Landroidx/appcompat/app/AppCompatDialog;", "Landroid/view/View$OnClickListener;", "Landroid/text/TextWatcher;", "context", "Landroid/content/Context;", "editAccount", "Lcom/lumiyaviewer/lumiya/ui/accounts/AccountList$AccountInfo;", "(Landroid/content/Context;Lcom/lumiyaviewer/lumiya/ui/accounts/AccountList$AccountInfo;)V", "gridList", "Lcom/lumiyaviewer/lumiya/ui/grids/GridList;", "onAccountEditResultListener", "Lcom/lumiyaviewer/lumiya/ui/accounts/AccountEditDialog$OnAccountEditResultListener;", "afterTextChanged", "", "editable", "Landroid/text/Editable;", "beforeTextChanged", "charSequence", "", "start", "", "count", "after", "onClick", "view", "Landroid/view/View;", "onCreate", "savedInstanceState", "Landroid/os/Bundle;", "onTextChanged", "before", "prepare", "setOnAccountEditResultListener", "listener", "OnAccountEditResultListener", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class AccountEditDialog extends AppCompatDialog implements View.OnClickListener, TextWatcher {
    private AccountList.AccountInfo editAccount;
    private final GridList gridList;
    private OnAccountEditResultListener onAccountEditResultListener;

    /* JADX INFO: compiled from: AccountEditDialog.kt */
    @Metadata(d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\bf\u0018\u00002\u00020\u0001J\b\u0010\u0002\u001a\u00020\u0003H&J\u0018\u0010\u0004\u001a\u00020\u00032\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\bH&¨\u0006\t"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/accounts/AccountEditDialog$OnAccountEditResultListener;", "", "onAccountEditCancelled", "", "onAccountEdited", "accountInfo", "Lcom/lumiyaviewer/lumiya/ui/accounts/AccountList$AccountInfo;", "isNew", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public interface OnAccountEditResultListener {
        void onAccountEditCancelled();

        void onAccountEdited(AccountList.AccountInfo accountInfo, boolean isNew);
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public AccountEditDialog(Context context, AccountList.AccountInfo editAccount) {
        super(context);
        Intrinsics.checkNotNullParameter(context, "context");
        this.editAccount = editAccount;
        this.gridList = new GridList(context);
    }

    private final void prepare() {
        this.gridList.loadGrids();
        AccountList.AccountInfo account = this.editAccount;
        if (account != null) {
            TextView textView = (TextView) findViewById(R.id.loginNameText);
            if (textView != null) {
                textView.setText(account.getLoginName());
            }
            Spinner spinner = (Spinner) findViewById(R.id.spinnerGrid);
            if (spinner != null) {
                spinner.setSelection(this.gridList.getGridIndex(account.getGridUUID()));
            }
            if (Intrinsics.areEqual(account.getPasswordHash(), "")) {
                View viewFindViewById = findViewById(R.id.loginPasswordText);
                if (viewFindViewById != null) {
                    viewFindViewById.setTag(null);
                }
                TextView textView2 = (TextView) findViewById(R.id.loginPasswordText);
                if (textView2 != null) {
                    textView2.setText("");
                }
                TextView textView3 = (TextView) findViewById(R.id.loginPasswordText);
                if (textView3 != null) {
                    textView3.setInputType(129);
                }
                EditText editText = (EditText) findViewById(R.id.loginPasswordText);
                if (editText != null) {
                    editText.setTransformationMethod(PasswordTransformationMethod.getInstance());
                }
            } else {
                View viewFindViewById2 = findViewById(R.id.loginPasswordText);
                if (viewFindViewById2 != null) {
                    viewFindViewById2.setTag(null);
                }
                TextView textView4 = (TextView) findViewById(R.id.loginPasswordText);
                if (textView4 != null) {
                    textView4.setText("(Saved password)");
                }
                TextView textView5 = (TextView) findViewById(R.id.loginPasswordText);
                if (textView5 != null) {
                    textView5.setInputType(1);
                }
                EditText editText2 = (EditText) findViewById(R.id.loginPasswordText);
                if (editText2 != null) {
                    editText2.setTransformationMethod(SingleLineTransformationMethod.getInstance());
                }
                View viewFindViewById3 = findViewById(R.id.loginPasswordText);
                if (viewFindViewById3 != null) {
                    viewFindViewById3.setTag(1);
                }
            }
            Button button = (Button) findViewById(R.id.okButton);
            if (button != null) {
                button.setText(R.string.save_changes);
            }
            setTitle(R.string.edit_account_dialog_title);
        } else {
            View viewFindViewById4 = findViewById(R.id.loginPasswordText);
            if (viewFindViewById4 != null) {
                viewFindViewById4.setTag(null);
            }
            TextView textView6 = (TextView) findViewById(R.id.loginNameText);
            if (textView6 != null) {
                textView6.setText("");
            }
            TextView textView7 = (TextView) findViewById(R.id.loginPasswordText);
            if (textView7 != null) {
                textView7.setText("");
            }
            TextView textView8 = (TextView) findViewById(R.id.loginPasswordText);
            if (textView8 != null) {
                textView8.setInputType(129);
            }
            EditText editText3 = (EditText) findViewById(R.id.loginPasswordText);
            if (editText3 != null) {
                editText3.setTransformationMethod(PasswordTransformationMethod.getInstance());
            }
            Spinner spinner2 = (Spinner) findViewById(R.id.spinnerGrid);
            if (spinner2 != null) {
                spinner2.setSelection(0);
            }
            Button button2 = (Button) findViewById(R.id.okButton);
            if (button2 != null) {
                button2.setText(R.string.add_new_account);
            }
            setTitle(R.string.new_account_dialog_title);
        }
        TextView textView9 = (TextView) findViewById(R.id.loginNameText);
        if (textView9 != null) {
            textView9.requestFocus();
        }
    }

    @Override // android.text.TextWatcher
    public void afterTextChanged(Editable editable) {
    }

    @Override // android.text.TextWatcher
    public void beforeTextChanged(CharSequence charSequence, int start, int count, int after) {
        TextView textView = (TextView) findViewById(R.id.loginPasswordText);
        if (textView != null && textView.getTag() != null) {
            textView.setTag(null);
            textView.setInputType(129);
            EditText editText = (EditText) findViewById(R.id.loginPasswordText);
            if (editText != null) {
                editText.setTransformationMethod(PasswordTransformationMethod.getInstance());
            }
            textView.setText("");
        }
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        String loginName;
        String password;
        boolean keepPassword;
        String passwordHash;
        boolean isNew;
        AccountList.AccountInfo resultAccount;
        CharSequence text;
        CharSequence text2;
        Intrinsics.checkNotNullParameter(view, "view");
        switch (view.getId()) {
            case R.id.cancelButton /* com.lumiyaviewer.lumiya.R.id.cancelButton */:
                dismiss();
                OnAccountEditResultListener onAccountEditResultListener = this.onAccountEditResultListener;
                if (onAccountEditResultListener != null) {
                    onAccountEditResultListener.onAccountEditCancelled();
                }
                break;
            case R.id.okButton /* com.lumiyaviewer.lumiya.R.id.okButton */:
                TextView textView = (TextView) findViewById(R.id.loginNameText);
                if (textView == null || (text2 = textView.getText()) == null || (loginName = text2.toString()) == null) {
                    loginName = "";
                }
                TextView textView2 = (TextView) findViewById(R.id.loginPasswordText);
                if (textView2 == null || (text = textView2.getText()) == null || (password = text.toString()) == null) {
                    password = "";
                }
                Spinner spinner = (Spinner) findViewById(R.id.spinnerGrid);
                Object selectedItem = spinner != null ? spinner.getSelectedItem() : null;
                UUID gridUUID = selectedItem instanceof GridList.GridInfo ? ((GridList.GridInfo) selectedItem).getGridUUID() : null;
                if (!Intrinsics.areEqual(loginName, "")) {
                    if (Intrinsics.areEqual(password, "(Saved password)")) {
                        keepPassword = true;
                        passwordHash = "";
                    } else {
                        boolean keepPassword2 = Intrinsics.areEqual(password, "");
                        if (keepPassword2) {
                            keepPassword = false;
                            passwordHash = "";
                        } else {
                            keepPassword = false;
                            passwordHash = SLAuth.INSTANCE.getPasswordHash(password);
                        }
                    }
                    dismiss();
                    OnAccountEditResultListener listener = this.onAccountEditResultListener;
                    if (listener != null) {
                        AccountList.AccountInfo existing = this.editAccount;
                        if (existing == null) {
                            isNew = true;
                            resultAccount = new AccountList.AccountInfo(loginName, passwordHash, gridUUID);
                        } else {
                            isNew = false;
                            existing.setLoginName(loginName);
                            existing.setGridUUID(gridUUID);
                            if (!keepPassword) {
                                existing.setPasswordHash(passwordHash);
                            }
                            resultAccount = existing;
                        }
                        listener.onAccountEdited(resultAccount, isNew);
                    }
                } else {
                    Toast.makeText(getContext(), getContext().getString(R.string.login_name_empty_error), 0).show();
                }
                break;
        }
    }

    @Override // androidx.appcompat.app.AppCompatDialog, androidx.activity.ComponentDialog, android.app.Dialog
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTitle(R.string.new_account_dialog_title);
        setContentView(R.layout.account_edit_dialog);
        View viewFindViewById = findViewById(R.id.okButton);
        if (viewFindViewById != null) {
            viewFindViewById.setOnClickListener(this);
        }
        View viewFindViewById2 = findViewById(R.id.cancelButton);
        if (viewFindViewById2 != null) {
            viewFindViewById2.setOnClickListener(this);
        }
        EditText editText = (EditText) findViewById(R.id.loginPasswordText);
        if (editText != null) {
            editText.addTextChangedListener(this);
        }
        Spinner spinner = (Spinner) findViewById(R.id.spinnerGrid);
        if (spinner != null) {
            Context context = getContext();
            Intrinsics.checkNotNullExpressionValue(context, "getContext(...)");
            spinner.setAdapter((SpinnerAdapter) new GridList.GridArrayAdapter(context, this.gridList.getGridList(null, false)));
        }
        prepare();
    }

    @Override // android.text.TextWatcher
    public void onTextChanged(CharSequence charSequence, int start, int before, int count) {
    }

    public final void setOnAccountEditResultListener(OnAccountEditResultListener listener) {
        this.onAccountEditResultListener = listener;
    }
}
